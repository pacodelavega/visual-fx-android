/*
 * Wear Compose Material 3 (Expressive) screen skeleton for the wearos skill.
 *
 * Adapted from the official android/wear-os-samples ComposeStarter
 * (Copyright The Android Open Source Project, Apache-2.0); patterns cross-checked
 * against the production-app digest in references/wear-ui-patterns.md.
 *
 * Dependencies (versions frozen by the host project — never bump silently):
 *   androidx.wear.compose:compose-material3
 *   androidx.wear.compose:compose-foundation
 *   androidx.wear.compose:compose-ui-tooling   (previews)
 *
 * Forbidden here: androidx.compose.material3.*, androidx.wear.compose.material.* (M2.5),
 * com.google.android.horologist.*, LazyColumn, ScalingLazyColumn, TextField, DropdownMenu.
 *
 * Re-verify exact signatures with ./gradlew compileDebugKotlin after adapting:
 * the Expressive API surface moves between compose-material3 releases.
 */
package com.example.wear.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TitleCard
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales

// --- Root: exactly one AppScaffold per Activity; it owns the global TimeText. ---
// In the Activity: setContent { WearAppTheme { AppScaffold { HomeScreen(...) } } }
// Theme: MaterialTheme(colorScheme = dynamicColorScheme(context) ?: darkWearColorScheme,
//                      typography = projectTypography) — pure black background, tokens only.

@Composable
fun HomeScreen(
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    var notificationsEnabled by remember { mutableStateOf(true) }

    // ScreenScaffold auto-manages ScrollIndicator (from scrollState) and the EdgeButton slot.
    ScreenScaffold(
        modifier = modifier,
        scrollState = listState,
        edgeButton = {
            // Primary action lives in the edge slot — never a floating button.
            EdgeButton(
                onClick = onConfirm,
                buttonSize = EdgeButtonSize.Medium,
            ) {
                Text("Done")
            }
        },
    ) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding, // includes EdgeButton spacing from ScreenScaffold
        ) {
            item {
                ListHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                ) {
                    // Centered header; typography comes from MaterialTheme tokens.
                    Text(text = "Settings", textAlign = TextAlign.Center)
                }
            }
            item {
                TitleCard(
                    title = { Text("Reminders") },
                    onClick = { /* single tap target */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                ) {
                    // Max 2 lines of content; ellipsize instead of clipping.
                    Text("Daily at 08:00", maxLines = 2)
                }
            }
            item {
                SwitchButton(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    label = { Text("Alerts") },
                )
            }
            item {
                Button(
                    label = { Text("Details") },
                    onClick = { /* navigate */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                )
            }
        }
    }
}

// Check the smallest supported viewport and a larger one, including increased font scales.
@WearPreviewDevices
@WearPreviewFontScales
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        AppScaffold {
            HomeScreen(onConfirm = {})
        }
    }
}
