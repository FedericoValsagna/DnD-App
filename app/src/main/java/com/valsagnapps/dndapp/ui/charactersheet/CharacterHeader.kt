package com.valsagnapps.dndapp.ui.charactersheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.LifeStatus
import com.valsagnapps.dndapp.ui.theme.SheetType

/**
 * Replaces the top app bar, the same on every screen of the sheet: the name, the HP and the menu.
 * There's no back button: the system's back goes to the list.
 */
@Composable
internal fun CharacterHeader(
    state: CharacterSheetUiState.Content,
    editActions: SheetEditActions,
    combatActions: CombatActions,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier, color = MaterialTheme.colorScheme.surface) {
        // Edge to edge: the header goes below the status bar, as the top app bar did.
        Column(Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CharacterName(
                    name = state.character.name,
                    onEdit = { editActions.onStartEdit(SheetEditTarget.NAME) }.takeIf { state.isEditing },
                    modifier = Modifier.weight(1f),
                )
                ConditionIndicators(state.character, combatActions)
                HitPoints(state.character, onClick = combatActions.onOpenHitPoints)
                HeaderMenu(state, editActions, combatActions, onOpenSettings)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/** The name; tapping it opens the name dialog when [onEdit] is not null. */
@Composable
private fun CharacterName(name: String, onEdit: (() -> Unit)?, modifier: Modifier = Modifier) {
    Box(modifier) {
        Row(
            modifier = if (onEdit != null) Modifier.clickable(onClick = onEdit) else Modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = name,
                style = SheetType.characterName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (onEdit != null) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.edit_name),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Current and max HP, with the temporary ones beside them; tapping them opens the HP sheet. The heart is
 * empty at 0 HP. A dead character shows it instead, and isn't tapped: healing doesn't apply. An old server
 * without combat sends only the max.
 */
@Composable
private fun HitPoints(character: Character, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val current = character.currentHitPoints
    val max = character.maxHitPoints
    when {
        character.lifeStatus == LifeStatus.DEAD -> Text(
            text = stringResource(R.string.dead),
            style = SheetType.hpValue,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
        current == null || max == null -> Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_favorite),
                contentDescription = stringResource(R.string.max_hit_points),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(text = max?.toString() ?: stringResource(R.string.missing_value), style = SheetType.hpValue)
        }
        else -> Row(
            modifier = modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .clickable(onClickLabel = stringResource(R.string.hit_points_description), onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Green (tertiary) at the max, as in the short rest sheet.
            val full = current == max
            Icon(
                painter = painterResource(if (current > 0) R.drawable.ic_favorite else R.drawable.ic_favorite_border),
                contentDescription = null,
                tint = if (full) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.hit_points_value, current, max),
                style = SheetType.hpValue,
                color = if (full) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
            )
            if (character.temporaryHitPoints > 0) {
                Text(
                    text = stringResource(R.string.temporary_hit_points_value, character.temporaryHitPoints),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/**
 * Inspiration and exhaustion, only while active. Tapping the star uses the inspiration; tapping the moon opens the
 * exhaustion popup. Each one has a 48dp touch target.
 */
@Composable
private fun ConditionIndicators(character: Character, actions: CombatActions, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (character.inspiration) {
            IconButton(onClick = { actions.onInspirationChange(false) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = stringResource(R.string.use_inspiration),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (character.exhaustion > 0) {
            val description = stringResource(R.string.exhaustion_level, character.exhaustion)
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClickLabel = description, onClick = actions.onOpenExhaustion)
                    .semantics(mergeDescendants = true) { contentDescription = description }
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_bedtime),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = character.exhaustion.toString(),
                    style = SheetType.chipValue,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/** Inspiration, with a switch, and exhaustion, which opens the popup (also while dead: it's the way back). */
@Composable
private fun ColumnScope.ConditionMenuItems(inspiration: Boolean, actions: CombatActions, onClose: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(R.string.inspiration)) },
        trailingIcon = { Switch(checked = inspiration, onCheckedChange = null) },
        onClick = {
            onClose()
            actions.onInspirationChange(!inspiration)
        },
    )
    DropdownMenuItem(
        text = { Text(stringResource(R.string.exhaustion)) },
        onClick = {
            onClose()
            actions.onOpenExhaustion()
        },
    )
}

/**
 * Short and long rest (not while dead or dying: [canRest]), inspiration (with a switch), exhaustion (the popup,
 * also while dead: it's the way back from exhaustion 6), edit mode and, while editing, deleting the character. The
 * long rest applies right away, without confirmation.
 */
@Composable
private fun HeaderMenu(
    state: CharacterSheetUiState.Content,
    editActions: SheetEditActions,
    combatActions: CombatActions,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEditing = state.isEditing
    val canRest = state.character.canRest
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.sheet_menu),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (canRest) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.short_rest)) },
                    onClick = {
                        expanded = false
                        combatActions.onStartShortRest()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.long_rest)) },
                    onClick = {
                        expanded = false
                        combatActions.onLongRest()
                    },
                )
            }
            ConditionMenuItems(state.character.inspiration, combatActions, onClose = { expanded = false })
            DropdownMenuItem(
                text = { Text(stringResource(if (isEditing) R.string.finish_editing else R.string.edit_sheet)) },
                onClick = {
                    expanded = false
                    editActions.onToggleEditing()
                },
            )
            if (isEditing) {
                DropdownMenuItem(
                    text = {
                        Text(stringResource(R.string.delete_character), color = MaterialTheme.colorScheme.error)
                    },
                    onClick = {
                        expanded = false
                        editActions.onStartEdit(SheetEditTarget.DELETE_CHARACTER)
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.settings)) },
                onClick = {
                    expanded = false
                    onOpenSettings()
                },
            )
        }
    }
}
