package com.valsagnapps.dndapp.ui.spells

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.valsagnapps.dndapp.data.RepositoryError
import com.valsagnapps.dndapp.data.RepositoryResult
import com.valsagnapps.dndapp.data.SpellRepository
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellDetail
import com.valsagnapps.dndapp.domain.SpellFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SpellCatalogState {
    data object Loading : SpellCatalogState

    data class Error(val error: RepositoryError) : SpellCatalogState

    data class Loaded(val spells: List<Spell>) : SpellCatalogState
}

/** The open SpellSheet: the spell from the list right away, and its [detail] once it arrives. */
data class SpellSheetState(val spell: Spell, val detail: SpellDetail? = null, val error: RepositoryError? = null)

data class SpellsUiState(
    val catalog: SpellCatalogState = SpellCatalogState.Loading,
    val filter: SpellFilter = SpellFilter(),
    /** The search field replaces the filter chips. */
    val isSearching: Boolean = false,
    val sheet: SpellSheetState? = null,
) {
    /** What the filter leaves of the catalog, in its order (level and name). */
    val visibleSpells: List<Spell>
        get() = (catalog as? SpellCatalogState.Loaded)?.spells?.let(filter::apply).orEmpty()
}

/**
 * The Spells screen: the whole catalog, filtered in the app. The catalog isn't per character, so it lives apart
 * from [com.valsagnapps.dndapp.ui.charactersheet.CharacterSheetViewModel]. It loads the first time the screen is
 * shown ([onLoad]), not with the sheet: most characters never open it.
 */
class SpellsViewModel(private val repository: SpellRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SpellsUiState())
    val uiState: StateFlow<SpellsUiState> = _uiState.asStateFlow()

    private var loading: Job? = null

    /** Loads the catalog unless it's there or on its way. Also retries after an error. */
    fun onLoad() {
        if (_uiState.value.catalog is SpellCatalogState.Loaded || loading?.isActive == true) return
        _uiState.update { it.copy(catalog = SpellCatalogState.Loading) }
        loading = viewModelScope.launch {
            val catalog = when (val result = repository.listSpells()) {
                is RepositoryResult.Success -> SpellCatalogState.Loaded(result.value)
                is RepositoryResult.Failure -> SpellCatalogState.Error(result.error)
            }
            _uiState.update { it.copy(catalog = catalog) }
        }
    }

    /** Null shows every class. */
    fun onClassChange(characterClass: CharacterClass?) = updateFilter { it.copy(characterClass = characterClass) }

    /** Adds or removes a level (0 is cantrips). */
    fun onLevelToggle(level: Int) = updateFilter {
        it.copy(levels = if (level in it.levels) it.levels - level else it.levels + level)
    }

    fun onClearLevels() = updateFilter { it.copy(levels = emptySet()) }

    fun onSearchOpen() = _uiState.update { it.copy(isSearching = true) }

    fun onQueryChange(query: String) = updateFilter { it.copy(query = query) }

    /** Closing the search clears the text; the class and the levels stay. */
    fun onSearchClose() = _uiState.update { it.copy(isSearching = false, filter = it.filter.copy(query = "")) }

    /** Opens SpellSheet and asks for the text. Also retries after an error. */
    fun onOpenSpell(spell: Spell) {
        _uiState.update { it.copy(sheet = SpellSheetState(spell)) }
        viewModelScope.launch {
            val result = repository.getSpell(spell.id)
            _uiState.update { current ->
                // The user may have closed it or opened another one meanwhile.
                val sheet = current.sheet?.takeIf { it.spell.id == spell.id } ?: return@update current
                current.copy(
                    sheet = when (result) {
                        is RepositoryResult.Success -> sheet.copy(detail = result.value, error = null)
                        is RepositoryResult.Failure -> sheet.copy(error = result.error)
                    },
                )
            }
        }
    }

    fun onDismissSpell() = _uiState.update { it.copy(sheet = null) }

    private fun updateFilter(change: (SpellFilter) -> SpellFilter) =
        _uiState.update { it.copy(filter = change(it.filter)) }
}
