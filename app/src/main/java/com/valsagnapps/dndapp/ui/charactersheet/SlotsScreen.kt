package com.valsagnapps.dndapp.ui.charactersheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.domain.Spellcasting
import com.valsagnapps.dndapp.domain.UsesDisplay
import com.valsagnapps.dndapp.ui.common.errorMessage

private const val SLOT_COLUMNS = 3

/** Callbacks of Slots ([SheetSpellcasting]), grouped as [CombatActions]. */
class SlotActions(
    /** The used slots of a level after tapping one of its dots. */
    val onSpellSlotsUsedChange: (level: Int, used: Int) -> Unit = { _, _ -> },
    val onPactSlotsUsedChange: (Int) -> Unit = {},
    val onMysticArcanumUsedChange: (level: Int, used: Boolean) -> Unit = { _, _ -> },
)

/**
 * Slots, without scroll: Spell DC and Spell Atk on top (also in Combate, on purpose), a [SlotTile] per level in a
 * 3-column grid that fills the screen, the Pact Magic strip, Mystic Arcanum and, at the foot, the resources that
 * recover slots (Arcane Recovery, Sorcery Points). Tapping a dot spends or recovers it right away.
 */
@Composable
internal fun SlotsScreen(
    state: CharacterSheetUiState.Content,
    slotActions: SlotActions,
    combatActions: CombatActions,
    modifier: Modifier = Modifier,
) {
    val character = state.character
    val spellcasting = character.spellcasting ?: return
    val enabled = !state.isSavingCombat
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { SpellStatCells(spellcasting) }
        if (spellcasting.slots.isNotEmpty()) {
            SectionLabel(stringResource(R.string.spell_slots))
            SlotGrid(spellcasting.slots, enabled, slotActions.onSpellSlotsUsedChange, Modifier.weight(1f))
        }
        spellcasting.pactMagic?.let { PactStrip(it, enabled, slotActions.onPactSlotsUsedChange) }
        if (spellcasting.mysticArcanum.isNotEmpty()) {
            MysticArcanumSection(spellcasting.mysticArcanum, enabled, slotActions.onMysticArcanumUsedChange)
        }
        if (spellcasting.slots.isEmpty()) Spacer(Modifier.weight(1f))
        RecoveryResources(character, enabled, combatActions)
        state.combatError?.takeIf { state.combat == null }?.let {
            Text(
                text = stringResource(R.string.edit_save_error, errorMessage(it)),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * Spell DC and Spell Atk in two cells. With multiclass each caster class has its own: the different values go
 * one after the other, in the order of the classes ("14 / 17").
 */
@Composable
internal fun RowScope.SpellStatCells(spellcasting: Spellcasting) {
    StatCell(
        label = stringResource(R.string.spell_save_dc),
        value = spellcasting.classes.map { it.spellSaveDc.toString() }.distinct().joinToString(" / "),
        modifier = Modifier.weight(1f),
    )
    StatCell(
        label = stringResource(R.string.spell_attack_short),
        value = spellcasting.classes.map { stringResource(R.string.signed_value, it.spellAttackBonus) }
            .distinct()
            .joinToString(" / "),
        modifier = Modifier.weight(1f),
    )
}

/** Rows of 3 tiles of the same height, stretched to fill [modifier]'s height. */
@Composable
private fun SlotGrid(
    slots: List<SpellSlots>,
    enabled: Boolean,
    onUsedChange: (level: Int, used: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        slots.chunked(SLOT_COLUMNS).forEach { row ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { level ->
                    SlotTile(
                        slots = level,
                        enabled = enabled,
                        onUsedChange = { onUsedChange(level.level, it) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                repeat(SLOT_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** The resources that recover slots, one strip each: points that can be tapped, or what's left of a pool. */
@Composable
private fun RecoveryResources(character: Character, enabled: Boolean, actions: CombatActions) {
    character.spellcasting?.recoveryResources.orEmpty()
        .mapNotNull { id -> character.resources.find { it.id == id } }
        .forEach { resource ->
            StripBox(MaterialTheme.colorScheme.surfaceContainerHighest) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel(resource.name, Modifier.weight(1f))
                    when (resource.display) {
                        UsesDisplay.PIPS -> UsePips(resource, enabled, {
                            actions.onResourceUsedChange(resource.id, it)
                        })
                        UsesDisplay.POOL ->
                            ValueChip(stringResource(R.string.slot_count, resource.remaining, resource.max))
                    }
                }
            }
        }
}
