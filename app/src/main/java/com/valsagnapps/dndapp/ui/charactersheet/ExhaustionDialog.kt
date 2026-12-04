package com.valsagnapps.dndapp.ui.charactersheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.data.RepositoryError
import com.valsagnapps.dndapp.domain.CharacterRules
import com.valsagnapps.dndapp.ui.common.errorMessage
import com.valsagnapps.dndapp.ui.theme.DnDAppTheme
import com.valsagnapps.dndapp.ui.theme.SheetType

/**
 * A small popup with − level +, without explaining the levels. Each tap is saved right away (the level shown is
 * the character's); "Listo" or tapping outside closes it. 6 is death, worked out by the server.
 */
@Composable
internal fun ExhaustionDialog(
    exhaustion: Int,
    isSaving: Boolean,
    error: RepositoryError?,
    actions: CombatActions,
    modifier: Modifier = Modifier,
) {
    val range = CharacterRules.EXHAUSTION_RANGE
    AlertDialog(
        modifier = modifier,
        onDismissRequest = actions.onDismiss,
        title = { Text(stringResource(R.string.exhaustion)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = { actions.onExhaustionChange(exhaustion - 1) },
                        enabled = !isSaving && exhaustion > range.first,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(painterResource(R.drawable.ic_remove), stringResource(R.string.exhaustion_less))
                    }
                    Text(exhaustion.toString(), style = SheetType.statValue)
                    FilledTonalIconButton(
                        onClick = { actions.onExhaustionChange(exhaustion + 1) },
                        enabled = !isSaving && exhaustion < range.last,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(painterResource(R.drawable.ic_add), stringResource(R.string.exhaustion_more))
                    }
                }
                error?.let {
                    Text(
                        text = stringResource(R.string.edit_save_error, errorMessage(it)),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = actions.onDismiss, enabled = !isSaving) { Text(stringResource(R.string.done)) }
        },
    )
}

@Preview
@Composable
private fun ExhaustionDialogPreview() {
    DnDAppTheme {
        ExhaustionDialog(exhaustion = 2, isSaving = false, error = null, actions = CombatActions())
    }
}
