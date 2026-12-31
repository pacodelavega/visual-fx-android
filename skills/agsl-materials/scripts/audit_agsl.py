#!/usr/bin/env python3
"""Static safety and performance auditor for Jetpack Compose AGSL shaders and motion sensors.

Usage:
    python audit_agsl.py <path-to-src-or-file> [--strict]
"""

from __future__ import annotations

import argparse
import re
import sys
from dataclasses import dataclass
from pathlib import Path

API_33_GUARD_RE = re.compile(
    r"(Build\.VERSION\.SDK_INT\s*>=\s*(?:Build\.VERSION_CODES\.TIRAMISU|33)|@RequiresApi\(\s*(?:Build\.VERSION_CODES\.TIRAMISU|33)\s*\))"
)
RUNTIME_SHADER_RE = re.compile(r"\bRuntimeShader\s*\(")
RENDER_EFFECT_RE = re.compile(r"\bcreateRuntimeShaderEffect\s*\(")
CACHE_GUARD_RE = re.compile(r"\b(remember|drawWithCache)\b")
REGISTER_SENSOR_RE = re.compile(r"\bregisterListener\s*\(")
UNREGISTER_SENSOR_RE = re.compile(r"\bunregisterListener\s*\(")
ON_PAUSE_RE = re.compile(r"\b(ON_PAUSE|onPause|DisposableEffect|onDispose)\b")
WEAR_IMPORT_RE = re.compile(r"\bandroidx\.wear\.compose\b")
AMBIENT_RE = re.compile(r"\b(isAmbient|AmbientAware|AmbientState)\b")

# AGSL static checks (inside .agsl files or triple-quoted Kotlin strings containing half4 main)
TRIPLE_STRING_RE = re.compile(r'"""(.*?)"""', re.DOTALL)
AGSL_MAIN_RE = re.compile(r"\b(?:half4|vec4|float4)\s+main\s*\(")
FOR_LOOP_RE = re.compile(r"\bfor\s*\([^;]*;[^;]*<\s*([a-zA-Z_]\w*)\s*;")
GLSL_FORBIDDEN_RE = re.compile(r"\b(discard|dFdx|dFdy|fwidth|gl_FragCoord|texture2D)\b")
EVAL_UV_SUSPECT_RE = re.compile(r"\.eval\(\s*uv\b")


@dataclass
class Finding:
    severity: str  # ERROR | WARN
    path: Path
    line: int
    code: str
    message: str


def line_of_offset(text: str, offset: int) -> int:
    return text.count("\n", 0, offset) + 1


def audit_agsl_snippet(path: Path, snippet: str, base_line: int) -> list[Finding]:
    findings: list[Finding] = []
    for m in re.finditer(r"\b\d+(?:\.\d+)?[hH]\b", snippet):
        findings.append(
            Finding(
                "ERROR",
                path,
                base_line + line_of_offset(snippet, m.start()) - 1,
                "AGSL_HALF_LITERAL",
                "Android RuntimeShader rejects the h suffix. Use half(value) instead.",
            )
        )
    for m in GLSL_FORBIDDEN_RE.finditer(snippet):
        findings.append(
            Finding(
                "ERROR",
                path,
                base_line + line_of_offset(snippet, m.start()) - 1,
                "AGSL_UNSUPPORTED_GLSL",
                f"Unsupported GLSL symbol '{m.group(1)}' in AGSL shader.",
            )
        )
    for m in FOR_LOOP_RE.finditer(snippet):
        bound = m.group(1)
        if not bound.isupper():
            findings.append(
                Finding(
                    "WARN",
                    path,
                    base_line + line_of_offset(snippet, m.start()) - 1,
                    "AGSL_DYNAMIC_LOOP",
                    f"Loop bound '{bound}' looks dynamic; prefer fixed small constant bounds in mobile AGSL.",
                )
            )
    for m in EVAL_UV_SUSPECT_RE.finditer(snippet):
        findings.append(
            Finding(
                "WARN",
                path,
                base_line + line_of_offset(snippet, m.start()) - 1,
                "AGSL_EVAL_UV",
                "`.eval(uv)` detected: AGSL shader.eval() takes pixel coordinates (fragCoord), not 0..1 UVs.",
            )
        )
    if "vec4 main" in snippet or "float4 main" in snippet:
        findings.append(
            Finding(
                "WARN",
                path,
                base_line,
                "AGSL_PRECISION",
                "Prefer `half4 main(float2 fragCoord)` over `vec4`/`float4` for mobile GPU register efficiency.",
            )
        )
    return findings


def audit_kotlin_file(path: Path, text: str) -> list[Finding]:
    findings: list[Finding] = []

    shader_matches = list(RUNTIME_SHADER_RE.finditer(text)) + list(RENDER_EFFECT_RE.finditer(text))
    if shader_matches:
        if not API_33_GUARD_RE.search(text):
            findings.append(
                Finding(
                    "ERROR",
                    path,
                    line_of_offset(text, shader_matches[0].start()),
                    "MISSING_API_33_GUARD",
                    "RuntimeShader / createRuntimeShaderEffect used without API 33 (TIRAMISU) guard or @RequiresApi(33).",
                )
            )
        if not CACHE_GUARD_RE.search(text):
            findings.append(
                Finding(
                    "WARN",
                    path,
                    line_of_offset(text, shader_matches[0].start()),
                    "UNCACHED_SHADER",
                    "RuntimeShader appears without remember or drawWithCache; verify it is not allocated per recomposition.",
                )
            )

    sensor_match = REGISTER_SENSOR_RE.search(text)
    if sensor_match:
        if not UNREGISTER_SENSOR_RE.search(text):
            findings.append(
                Finding(
                    "ERROR",
                    path,
                    line_of_offset(text, sensor_match.start()),
                    "SENSOR_LEAK",
                    "SensorManager.registerListener() found without matching unregisterListener() in the same file.",
                )
            )
        if not ON_PAUSE_RE.search(text):
            findings.append(
                Finding(
                    "WARN",
                    path,
                    line_of_offset(text, sensor_match.start()),
                    "SENSOR_LIFECYCLE",
                    "Sensor registration should be bound to Lifecycle ON_RESUME/ON_PAUSE or DisposableEffect.",
                )
            )

    if WEAR_IMPORT_RE.search(text) and (shader_matches or sensor_match):
        if not AMBIENT_RE.search(text):
            findings.append(
                Finding(
                    "WARN",
                    path,
                    1,
                    "WEAR_AMBIENT_CHECK",
                    "Wear Compose file uses shaders or sensors without referencing Ambient state; ensure effects shut down in Ambient Mode.",
                )
            )

    for m in TRIPLE_STRING_RE.finditer(text):
        body = m.group(1)
        if AGSL_MAIN_RE.search(body):
            base_line = line_of_offset(text, m.start(1))
            findings.extend(audit_agsl_snippet(path, body, base_line))

    return findings


def iter_target_files(root: Path) -> list[Path]:
    if root.is_file():
        return [root]
    files: list[Path] = []
    for ext in ("*.kt", "*.agsl"):
        for p in root.rglob(ext):
            if any(part in {"build", ".gradle", ".git"} for part in p.parts):
                continue
            files.append(p)
    return sorted(files)


def main() -> int:
    parser = argparse.ArgumentParser(description="Audit Compose AGSL shaders and sensor lifecycle safety.")
    parser.add_argument("target", type=Path, help="Kotlin/AGSL file or source directory to scan")
    parser.add_argument("--strict", action="store_true", help="Exit non-zero on warnings as well as errors")
    args = parser.parse_args()

    if not args.target.exists():
        print(f"[ERROR] Path does not exist: {args.target}", file=sys.stderr)
        return 2

    files = iter_target_files(args.target)
    if not files or any(path.suffix not in (".agsl", ".kt") for path in files):
        print("[ERROR] No Kotlin or AGSL sources found.", file=sys.stderr)
        return 2
    all_findings: list[Finding] = []
    for path in files:
        try:
            text = path.read_text(encoding="utf-8")
        except (OSError, UnicodeDecodeError) as error:
            print(f"[ERROR] Cannot read {path}: {error}", file=sys.stderr)
            return 2
        if path.suffix == ".agsl":
            all_findings.extend(audit_agsl_snippet(path, text, 1))
        elif path.suffix == ".kt":
            all_findings.extend(audit_kotlin_file(path, text))

    errors = [f for f in all_findings if f.severity == "ERROR"]
    warnings = [f for f in all_findings if f.severity == "WARN"]

    for f in all_findings:
        print(f"[{f.severity}] {f.path}:{f.line} ({f.code}) {f.message}")

    print(f"Scanned {len(files)} file(s): {len(errors)} error(s), {len(warnings)} warning(s).")
    if errors or (args.strict and warnings):
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
