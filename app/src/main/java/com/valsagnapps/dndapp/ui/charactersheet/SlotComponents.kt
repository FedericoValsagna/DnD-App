package com.valsagnapps.dndapp.ui.charactersheet

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.MysticArcanum
import com.valsagnapps.dndapp.domain.PactMagic
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.ui.theme.SheetType

private const val DISABLED_ALPHA = 0.38f
private const val ONE_SLOT = 1
private const val TWO_SLOTS = 2
private const val THREE_SLOTS = 3

/** Half the distance between the centers of two neighbouring dots (42dp). */
private val DOT_HALF_STEP = 21.dp

/** Vertical half step of the triangle of 3: 42dp × sin 60°, so that it's equilateral. */
private val TRIANGLE_HALF_HEIGHT = 18.dp

/** "1st", "2nd", ... for a spell level from 1 to 9. */
@Composable
internal fun spellLevelOrdinal(level: Int): String =
    stringArrayResource(R.array.spell_level_ordinals).getOrElse(level - 1) { level.toString() }

/**
 * The slots of one level: the level and how many are left on top, and a big dot per slot, available first. The
 * shape depends on how many there are: 1; 2 in a row; 3 in an equilateral triangle; 4 in a 2 × 2 square.
 */
@Composable
internal fun SlotTile(
    slots: SpellSlots,
    enabled: Boolean,
    onUsedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = spellLevelOrdinal(slots.level)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Column(Modifier.padding(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SectionLabel(label)
                Text(
                    text = stringResource(R.string.slot_count, slots.remaining, slots.max),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                slotDotOffsets(slots.max).forEachIndexed { index, (x, y) ->
                    SlotDotAt(label, index, slots.max, slots.used, enabled, onUsedChange, Modifier.offset(x, y))
                }
            }
        }
    }
}

/** Where each dot goes, from the center of the tile, in reading order. A level never has more than 4 slots. */
private fun slotDotOffsets(count: Int): List<Pair<Dp, Dp>> = when (count) {
    ONE_SLOT -> listOf(0.dp to 0.dp)
    TWO_SLOTS -> listOf(-DOT_HALF_STEP to 0.dp, DOT_HALF_STEP to 0.dp)
    THREE_SLOTS -> listOf(
        0.dp to -TRIANGLE_HALF_HEIGHT,
        -DOT_HALF_STEP to TRIANGLE_HALF_HEIGHT,
        DOT_HALF_STEP to TRIANGLE_HALF_HEIGHT,
    )
    else -> listOf(
        -DOT_HALF_STEP to -DOT_HALF_STEP,
        DOT_HALF_STEP to -DOT_HALF_STEP,
        -DOT_HALF_STEP to DOT_HALF_STEP,
        DOT_HALF_STEP to DOT_HALF_STEP,
    )
}

/**
 * The dot [index] of [max] slots, [used] of them spent: the available ones go first. Tapping an available one
 * spends it and a spent one recovers it ([onUsedChange] gets the used slots after the tap).
 */
@Composable
private fun SlotDotAt(
    label: String,
    index: Int,
    max: Int,
    used: Int,
    enabled: Boolean,
    onUsedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val available = index < max - used
    SlotDot(
        available = available,
        enabled = enabled,
        description = stringResource(
            if (available) R.string.slot_dot else R.string.slot_dot_spent,
            label,
            index + 1,
            max,
        ),
        onToggle = { onUsedChange(if (available) used + 1 else used - 1) },
        modifier = modifier,
    )
}

/** A 24dp dot inside a 40dp touch area: full is available, an outline is spent. */
@Composable
internal fun SlotDot(
    available: Boolean,
    enabled: Boolean,
    description: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .size(40.dp)
            .toggleable(
                value = available,
                interactionSource = null,
                indication = ripple(bounded = false, radius = 20.dp),
                enabled = enabled,
                onValueChange = { onToggle() },
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(24.dp)
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .border(2.dp, color, CircleShape)
                .then(if (available) Modifier.background(color, CircleShape) else Modifier),
        )
    }
}

/** The Warlock's slots in a low strip: their level, the "Short rest" chip and the dots in a row. */
@Composable
internal fun PactStrip(
    pactMagic: PactMagic,
    enabled: Boolean,
    onUsedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(R.string.pact_magic_level, spellLevelOrdinal(pactMagic.slotLevel))
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionLabel(label)
                RestChip(R.drawable.ic_refresh, stringResource(R.string.short_rest_chip))
            }
            repeat(pactMagic.max) { index ->
                SlotDotAt(
                    label = stringResource(R.string.pact_magic),
                    index = index,
                    max = pactMagic.max,
                    used = pactMagic.used,
                    enabled = enabled,
                    onUsedChange = onUsedChange,
                )
            }
        }
    }
}

/** Mystic Arcanum: the "Long rest" chip and a row per spell level with one dot, used once per long rest. */
@Composable
internal fun MysticArcanumSection(
    arcanum: List<MysticArcanum>,
    enabled: Boolean,
    onUsedChange: (level: Int, used: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(R.string.mystic_arcanum), Modifier.weight(1f))
            RestChip(R.drawable.ic_bedtime, stringResource(R.string.long_rest_chip))
        }
        arcanum.forEach { spell ->
            val name = stringResource(R.string.mystic_arcanum_spell, spellLevelOrdinal(spell.level))
            Row(Modifier.height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = spell.level.toString(),
                    style = SheetType.chipValue,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                        .padding(top = 6.dp),
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                )
                SlotDot(
                    available = !spell.used,
                    enabled = enabled,
                    description = stringResource(
                        if (spell.used) R.string.mystic_arcanum_used else R.string.mystic_arcanum_available,
                        name,
                    ),
                    onToggle = { onUsedChange(spell.level, !spell.used) },
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/** When something comes back: an icon and the rest, on the secondary container. */
@Composable
private fun RestChip(@DrawableRes icon: Int, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}
