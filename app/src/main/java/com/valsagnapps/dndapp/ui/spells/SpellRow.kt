package com.valsagnapps.dndapp.ui.spells

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.ui.charactersheet.SectionLabel

/**
 * The spells of one level: its name and, on the right, the slots left as small dots that only inform (they're
 * spent in Slots). Cantrips don't have dots. Below, a box with a [SpellRow] per spell.
 */
@Composable
internal fun SpellLevel(
    level: Int,
    spells: List<Spell>,
    slots: SpellSlots?,
    onOpenSpell: (Spell) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(spellLevelName(level), Modifier.weight(1f))
            slots?.takeIf { level > 0 }?.let { SlotMiniDots(it) }
        }
        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainerHighest) {
            Column {
                spells.forEachIndexed { index, spell ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SpellRow(spell, onClick = { onOpenSpell(spell) })
                }
            }
        }
    }
}

/** 10dp dots: full in primary for the ones left, an outline for the spent ones. */
@Composable
private fun SlotMiniDots(slots: SpellSlots, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val description = stringResource(R.string.spell_level_slots, slots.remaining, slots.max)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(slots.max) { index ->
            Box(
                Modifier
                    .size(10.dp)
                    .border(1.5.dp, color, CircleShape)
                    .then(if (index < slots.remaining) Modifier.background(color, CircleShape) else Modifier),
            )
        }
    }
}

/** The name and short tags, from right to left: the casting time, C (concentration) and Rit (ritual). */
@Composable
internal fun SpellRow(spell: Spell, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(spell.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        SpellTags(spell)
    }
}

/** The tags of [spell], also in SpellSheet. */
@Composable
internal fun SpellTags(spell: Spell, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (spell.ritual) {
            SpellTag(stringResource(R.string.spell_tag_ritual), MaterialTheme.colorScheme.secondaryContainer)
        }
        if (spell.concentration) {
            SpellTag(stringResource(R.string.spell_tag_concentration), MaterialTheme.colorScheme.secondaryContainer)
        }
        SpellTag(
            text = spell.castingTime.tag(),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
private fun SpellTag(text: String, color: Color, modifier: Modifier = Modifier, border: Color? = null) {
    val shape = RoundedCornerShape(6.dp)
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .background(color, shape)
            .then(if (border != null) Modifier.border(1.dp, border, shape) else Modifier)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}
