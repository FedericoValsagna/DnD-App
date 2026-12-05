package com.valsagnapps.dndapp.ui.spells

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.CastingTime
import com.valsagnapps.dndapp.domain.CastingTimeUnit
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellSchool
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.ui.common.ErrorContent
import com.valsagnapps.dndapp.ui.common.LoadingContent
import com.valsagnapps.dndapp.ui.theme.DnDAppTheme

/**
 * Spells, for now only the Todos content: the whole catalog (every class, for Magic Initiate and the like) with
 * its filters, grouped by level with the character's slots ([slots]) as information. Tapping a spell opens
 * [SpellSheet]. The catalog loads when the screen is shown.
 */
@Composable
internal fun SpellsScreen(
    state: SpellsUiState,
    slots: List<SpellSlots>,
    actions: SpellsActions,
    modifier: Modifier = Modifier,
) {
    val onLoad by rememberUpdatedState(actions.onLoad)
    LaunchedEffect(Unit) { onLoad() }
    Column(modifier.fillMaxSize()) {
        SpellFilters(state.filter, state.isSearching, actions, Modifier.padding(horizontal = 16.dp))
        when (val catalog = state.catalog) {
            SpellCatalogState.Loading -> LoadingContent()
            is SpellCatalogState.Error -> ErrorContent(catalog.error, actions.onLoad)
            is SpellCatalogState.Loaded -> SpellList(state.visibleSpells, slots, actions.onOpenSpell)
        }
    }
    state.sheet?.let { SpellSheet(it, actions) }
}

@Composable
private fun SpellList(spells: List<Spell>, slots: List<SpellSlots>, onOpenSpell: (Spell) -> Unit) {
    if (spells.isEmpty()) {
        Text(
            text = stringResource(R.string.spell_list_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
        return
    }
    val levels = spells.groupBy { it.level }.toList()
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(levels, key = { (level, _) -> level }) { (level, levelSpells) ->
            SpellLevel(level, levelSpells, slots.find { it.level == level }, onOpenSpell)
        }
    }
}

private val previewSpells = listOf(
    Spell(
        "FIRE_BOLT",
        "Fire Bolt",
        0,
        SpellSchool.EVOCATION,
        listOf(CharacterClass.WIZARD),
        CastingTime(1, CastingTimeUnit.ACTION),
        "Instantaneous",
    ),
    Spell(
        "BLESS",
        "Bless",
        1,
        SpellSchool.ENCHANTMENT,
        listOf(CharacterClass.CLERIC, CharacterClass.PALADIN),
        CastingTime(1, CastingTimeUnit.ACTION),
        "Up to 1 minute",
        concentration = true,
    ),
    Spell(
        "DETECT_MAGIC",
        "Detect Magic",
        1,
        SpellSchool.DIVINATION,
        listOf(CharacterClass.WIZARD),
        CastingTime(1, CastingTimeUnit.ACTION),
        "Up to 10 minutes",
        concentration = true,
        ritual = true,
    ),
    Spell(
        "SHIELD",
        "Shield",
        1,
        SpellSchool.ABJURATION,
        listOf(CharacterClass.WIZARD),
        CastingTime(1, CastingTimeUnit.REACTION),
        "1 round",
    ),
)

@Preview(showBackground = true, heightDp = 600)
@Composable
private fun SpellsScreenPreview() {
    DnDAppTheme {
        SpellsScreen(
            state = SpellsUiState(catalog = SpellCatalogState.Loaded(previewSpells)),
            slots = listOf(SpellSlots(level = 1, max = 4, used = 1)),
            actions = SpellsActions(),
        )
    }
}
