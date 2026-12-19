package com.valsagnapps.dndapp.ui.spells

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.SpellFilter
import com.valsagnapps.dndapp.ui.common.nameRes

/**
 * Clase and Nivel chips and the search icon, under which the list goes. The search field replaces the row; it
 * searches by name over what the chips leave.
 */
@Composable
internal fun SpellFilters(
    filter: SpellFilter,
    isSearching: Boolean,
    actions: SpellsActions,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth().heightIn(min = 56.dp), contentAlignment = Alignment.CenterStart) {
        if (isSearching) {
            SearchField(filter.query, actions)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClassFilterChip(filter.characterClass, actions.onClassChange)
                LevelFilterChip(filter.levels, actions)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = actions.onSearchOpen) {
                    Icon(painterResource(R.drawable.ic_search), stringResource(R.string.spell_search))
                }
            }
        }
    }
}

@Composable
private fun ClassFilterChip(
    selected: CharacterClass?,
    onClassChange: (CharacterClass?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        FilterChip(
            selected = selected != null,
            onClick = { expanded = true },
            label = {
                Text(selected?.let { stringResource(it.nameRes()) } ?: stringResource(R.string.spell_filter_class))
            },
            trailingIcon = { Icon(painterResource(R.drawable.ic_arrow_drop_down), contentDescription = null) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            (listOf(null) + CharacterClass.entries).forEach { characterClass ->
                DropdownMenuItem(
                    text = {
                        Text(
                            characterClass?.let { stringResource(it.nameRes()) }
                                ?: stringResource(R.string.spell_filter_all_classes),
                        )
                    },
                    onClick = {
                        expanded = false
                        onClassChange(characterClass)
                    },
                )
            }
        }
    }
}

/** Several levels at once: the menu stays open while they're checked. */
@Composable
private fun LevelFilterChip(levels: Set<Int>, actions: SpellsActions, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        FilterChip(
            selected = levels.isNotEmpty(),
            onClick = { expanded = true },
            label = { Text(levelsLabel(levels)) },
            trailingIcon = { Icon(painterResource(R.drawable.ic_arrow_drop_down), contentDescription = null) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            LevelMenuItems(levels, actions)
        }
    }
}

@Composable
private fun ColumnScope.LevelMenuItems(levels: Set<Int>, actions: SpellsActions) {
    DropdownMenuItem(
        text = { Text(stringResource(R.string.spell_filter_all_levels)) },
        onClick = actions.onClearLevels,
        leadingIcon = { Checkbox(checked = levels.isEmpty(), onCheckedChange = null) },
    )
    SpellFilter.LEVELS.forEach { level ->
        DropdownMenuItem(
            text = { Text(spellLevelName(level)) },
            onClick = { actions.onLevelToggle(level) },
            leadingIcon = { Checkbox(checked = level in levels, onCheckedChange = null) },
        )
    }
}

/** "Nivel" without a filter; "1st–3rd" for a run of levels; "Cantrips, 2nd" otherwise. */
@Composable
private fun levelsLabel(levels: Set<Int>): String {
    val sorted = levels.sorted()
    val names = sorted.map { spellLevelName(it) }
    return when {
        sorted.isEmpty() -> stringResource(R.string.spell_filter_level)
        sorted.size > 2 && sorted.last() - sorted.first() == sorted.size - 1 ->
            stringResource(R.string.spell_level_range, names.first(), names.last())
        else -> names.joinToString(", ")
    }
}

/** Takes the focus when it opens; the X closes it and clears the text. */
@Composable
private fun SearchField(query: String, actions: SpellsActions, modifier: Modifier = Modifier) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    OutlinedTextField(
        value = query,
        onValueChange = actions.onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .focusRequester(focusRequester),
        placeholder = { Text(stringResource(R.string.spell_search)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = actions.onSearchClose) {
                Icon(painterResource(R.drawable.ic_close), stringResource(R.string.spell_search_close))
            }
        },
        singleLine = true,
        shape = CircleShape,
    )
}
