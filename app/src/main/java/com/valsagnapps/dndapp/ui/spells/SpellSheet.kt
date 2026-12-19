package com.valsagnapps.dndapp.ui.spells

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellDetail
import com.valsagnapps.dndapp.ui.charactersheet.SectionLabel
import com.valsagnapps.dndapp.ui.charactersheet.spellLevelOrdinal
import com.valsagnapps.dndapp.ui.common.errorMessage
import com.valsagnapps.dndapp.ui.common.nameRes
import com.valsagnapps.dndapp.ui.theme.SheetType

/**
 * A spell's detail, from below: the name, level, school and classes, and the tags come from the list right away;
 * the four boxes and the text, once [SpellSheetState.detail] arrives.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SpellSheet(sheet: SpellSheetState, actions: SpellsActions, modifier: Modifier = Modifier) {
    ModalBottomSheet(
        onDismissRequest = actions.onDismissSpell,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SpellHeader(sheet.spell)
            val detail = sheet.detail
            when {
                detail != null -> SpellBody(detail)
                sheet.error != null -> {
                    Text(errorMessage(sheet.error), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { actions.onOpenSpell(sheet.spell) }) { Text(stringResource(R.string.retry)) }
                }
                else -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

/** "3rd level · Evocation · Sorcerer, Wizard", or "Evocation cantrip · Wizard". */
@Composable
private fun SpellHeader(spell: Spell) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(spell.name, style = SheetType.characterName, modifier = Modifier.weight(1f))
            SpellTags(spell)
        }
        val school = spell.school.displayName()
        val classes = spell.classes.map { stringResource(it.nameRes()) }.joinToString(", ")
        Text(
            text = if (spell.level == 0) {
                stringResource(R.string.spell_cantrip_line, school, classes)
            } else {
                stringResource(R.string.spell_level_line, spellLevelOrdinal(spell.level), school, classes)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The four boxes in two rows, the material and the text (with a note if it's our own summary). */
@Composable
private fun ColumnScope.SpellBody(detail: SpellDetail) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoBox(stringResource(R.string.casting_time), detail.spell.castingTime.displayName(), Modifier.weight(1f))
        InfoBox(stringResource(R.string.spell_range), detail.range, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoBox(stringResource(R.string.spell_duration), detail.spell.duration, Modifier.weight(1f))
        InfoBox(stringResource(R.string.spell_components), componentsSummary(detail.components), Modifier.weight(1f))
    }
    detail.material?.let {
        Text(
            text = stringResource(R.string.spell_material, it),
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Text(detail.text, style = MaterialTheme.typography.bodyMedium)
    if (!detail.isSrd) {
        Text(
            text = stringResource(R.string.spell_own_summary),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InfoBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            SectionLabel(label)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
