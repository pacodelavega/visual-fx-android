package com.example.visualfx.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Resolve localized strings and persisted values at the route boundary.
data class SettingOption(val id: String, val label: String, val checked: Boolean)

// Use as a destination. If a parent owns the scaffold, apply its insets once.
// Pass sideBySide only when the available window fits both columns without a hinge.
@Composable
fun AdaptiveSettings(
    title: String,
    summary: String,
    options: List<SettingOption>,
    sideBySide: Boolean,
    onCheckedChange: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { insets ->
        Box(
            modifier = Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets),
            contentAlignment = Alignment.TopCenter,
        ) {
            val width = if (sideBySide) 1040.dp else 600.dp
            Row(
                modifier = Modifier.widthIn(max = width).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                if (sideBySide) {
                    LazyColumn(
                        modifier = Modifier.weight(0.38f),
                        contentPadding = PaddingValues(24.dp),
                    ) {
                        item { SettingsHeading(title, summary) }
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(0.62f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!sideBySide) {
                        item { SettingsHeading(title, summary) }
                    }
                    items(options, key = { it.id }) { option ->
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .toggleable(
                                        value = option.checked,
                                        role = Role.Switch,
                                        onValueChange = { onCheckedChange(option.id, it) },
                                    )
                                    .heightIn(min = 64.dp)
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(option.label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                Switch(checked = option.checked, onCheckedChange = null)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHeading(title: String, summary: String) {
    Column(
        modifier = Modifier.padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text = summary,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
