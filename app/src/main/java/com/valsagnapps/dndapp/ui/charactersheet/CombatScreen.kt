package com.valsagnapps.dndapp.ui.charactersheet

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.LifeStatus
import com.valsagnapps.dndapp.ui.common.errorMessage

/**
 * Combate: AC and Initiative on top, and Spell DC and Spell Atk for casters (also in Slots). Below, the
 * actions by type with their uses, which scroll on their own; at 0 HP the death saves take their place,
 * with the stable or dead state. In edit mode AC can be tapped, and the hint goes at the foot, as in Personaje.
 */
@Composable
internal fun CombatScreen(
    state: CharacterSheetUiState.Content,
    editActions: SheetEditActions,
    combatActions: CombatActions,
    modifier: Modifier = Modifier,
) {
    val character = state.character
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCell(
                label = stringResource(R.string.armor_class),
                value = character.armorClass?.toString() ?: stringResource(R.string.missing_value),
                onClick = { editActions.onStartEdit(SheetEditTarget.ARMOR_CLASS) }
                    .takeIf { state.isEditing && character.armorClass != null },
                modifier = Modifier.weight(1f),
            )
            StatCell(
                label = stringResource(R.string.initiative_short),
                value = character.initiative?.let { stringResource(R.string.signed_value, it) }
                    ?: stringResource(R.string.missing_value),
                modifier = Modifier.weight(1f),
            )
            character.spellcasting?.let { SpellStatCells(it) }
        }
        if (character.lifeStatus == LifeStatus.CONSCIOUS) {
            CombatActionsList(
                character = character,
                enabled = !state.isSavingCombat,
                actions = combatActions,
                modifier = Modifier.weight(1f),
            )
        } else {
            NotConscious(character, enabled = !state.isSavingCombat, combatActions)
        }
        // A dialog shows its own error; this one is a death save's.
        state.combatError?.takeIf { state.combat == null }?.let {
            Text(
                text = stringResource(R.string.edit_save_error, errorMessage(it)),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (character.lifeStatus != LifeStatus.CONSCIOUS) {
            Spacer(Modifier.weight(1f))
        }
        if (state.isEditing) {
            CombatEditHint()
        }
    }
}

/**
 * At 0 HP: the death saves and the state (stable or dead, with the way back). Dead of exhaustion, there are no
 * death saves: the way back is lowering the exhaustion.
 */
@Composable
private fun ColumnScope.NotConscious(character: Character, enabled: Boolean, actions: CombatActions) {
    if (character.diedOfExhaustion) {
        LifeStatusBox(
            message = R.string.died_of_exhaustion_message,
            action = R.string.exhaustion to actions.onOpenExhaustion,
            modifier = Modifier.padding(top = 8.dp),
        )
        return
    }
    SectionLabel(stringResource(R.string.death_saves), Modifier.padding(top = 8.dp))
    DeathSavesBox(character.deathSaves, enabled = enabled, actions.onDeathSavesChange)
    when (character.lifeStatus) {
        LifeStatus.STABLE -> LifeStatusBox(R.string.stable_message, title = R.string.stable)
        LifeStatus.DEAD -> LifeStatusBox(R.string.dead_message, action = R.string.revive to actions.onStartRevive)
        LifeStatus.CONSCIOUS, LifeStatus.DYING -> Unit
    }
}

/**
 * Stable or dead: what it means and, for the dead, the way back ([action]: its label and what it does). Dead by
 * default.
 */
@Composable
private fun LifeStatusBox(
    @StringRes message: Int,
    modifier: Modifier = Modifier,
    @StringRes title: Int = R.string.dead,
    action: Pair<Int, () -> Unit>? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            action?.let { (label, onClick) ->
                Button(onClick = onClick) { Text(stringResource(label)) }
            }
        }
    }
}

@Composable
private fun CombatEditHint(modifier: Modifier = Modifier) {
    StripBox(MaterialTheme.colorScheme.secondaryContainer, modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                painter = painterResource(R.drawable.ic_edit),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.combat_edit_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}
