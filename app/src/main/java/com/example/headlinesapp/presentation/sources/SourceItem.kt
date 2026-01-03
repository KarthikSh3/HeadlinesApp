package com.example.headlinesapp.presentation.sources

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.headlinesapp.data.remote.Source
import com.example.headlinesapp.ui.theme.Dimens

/**
 * A selectable row item representing a news source.
 * Allows users to toggle their preference via the row click or the checkbox.
 *
 * @param source The news source data (containing name, id, etc.).
 * @param isSelected Whether this source is currently selected by the user.
 * @param onCheckedChange Callback triggered when the selection state is toggled.
 */
@Composable
fun SourceItem(
    source: Source,
    isSelected: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Make the entire row clickable for better target sizing
            .clickable { onCheckedChange(!isSelected) }
            .padding(Dimens.x4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Source Name
        Text(
            text = source.name,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        // Selection Toggle
        Checkbox(
            checked = isSelected,
            onCheckedChange = onCheckedChange // Synced with row click
        )
    }
}
