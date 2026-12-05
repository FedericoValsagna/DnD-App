package com.valsagnapps.dndapp.ui.spells

import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.Spell

/** Callbacks of the Spells screen ([SpellsViewModel]), grouped as the sheet's. */
class SpellsActions(
    /** Loads the catalog the first time, and retries after an error. */
    val onLoad: () -> Unit = {},
    val onClassChange: (CharacterClass?) -> Unit = {},
    val onLevelToggle: (Int) -> Unit = {},
    val onClearLevels: () -> Unit = {},
    val onSearchOpen: () -> Unit = {},
    val onQueryChange: (String) -> Unit = {},
    val onSearchClose: () -> Unit = {},
    /** Opens SpellSheet, and retries the text after an error. */
    val onOpenSpell: (Spell) -> Unit = {},
    val onDismissSpell: () -> Unit = {},
) {
    companion object {
        fun of(viewModel: SpellsViewModel) = SpellsActions(
            onLoad = viewModel::onLoad,
            onClassChange = viewModel::onClassChange,
            onLevelToggle = viewModel::onLevelToggle,
            onClearLevels = viewModel::onClearLevels,
            onSearchOpen = viewModel::onSearchOpen,
            onQueryChange = viewModel::onQueryChange,
            onSearchClose = viewModel::onSearchClose,
            onOpenSpell = viewModel::onOpenSpell,
            onDismissSpell = viewModel::onDismissSpell,
        )
    }
}
