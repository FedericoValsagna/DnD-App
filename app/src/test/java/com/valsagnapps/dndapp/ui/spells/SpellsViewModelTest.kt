package com.valsagnapps.dndapp.ui.spells

import com.valsagnapps.dndapp.data.FakeSpellRepository
import com.valsagnapps.dndapp.data.RepositoryError
import com.valsagnapps.dndapp.data.sampleSpells
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.ui.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SpellsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSpellRepository()
    private val viewModel by lazy { SpellsViewModel(repository) }
    private val state get() = viewModel.uiState.value

    @Test
    fun `doesn't load the catalog until the screen is shown`() {
        assertEquals(SpellCatalogState.Loading, state.catalog)
        assertEquals(emptyList<String>(), repository.calls)
    }

    @Test
    fun `loads the catalog once`() {
        viewModel.onLoad()
        viewModel.onLoad()

        assertEquals(SpellCatalogState.Loaded(sampleSpells), state.catalog)
        assertEquals(listOf("list"), repository.calls)
    }

    @Test
    fun `doesn't ask again while the catalog is on its way`() {
        repository.gate = CompletableDeferred()
        viewModel.onLoad()
        viewModel.onLoad()

        assertEquals(SpellCatalogState.Loading, state.catalog)
        assertEquals(listOf("list"), repository.calls)
    }

    @Test
    fun `shows the error and retries`() {
        repository.failWith = RepositoryError.Network
        viewModel.onLoad()
        assertEquals(SpellCatalogState.Error(RepositoryError.Network), state.catalog)

        repository.failWith = null
        viewModel.onLoad()
        assertEquals(SpellCatalogState.Loaded(sampleSpells), state.catalog)
    }

    @Test
    fun `filters by class and levels`() {
        viewModel.onLoad()
        viewModel.onClassChange(CharacterClass.WIZARD)
        viewModel.onLevelToggle(3)

        assertEquals(listOf("Fireball"), state.visibleSpells.map { it.name })

        viewModel.onLevelToggle(3)
        viewModel.onClassChange(null)
        assertEquals(sampleSpells, state.visibleSpells)
    }

    @Test
    fun `clears the levels`() {
        viewModel.onLevelToggle(0)
        viewModel.onLevelToggle(1)
        viewModel.onClearLevels()

        assertEquals(emptySet<Int>(), state.filter.levels)
    }

    @Test
    fun `closing the search clears the text but keeps the filters`() {
        viewModel.onLoad()
        viewModel.onClassChange(CharacterClass.WIZARD)
        viewModel.onSearchOpen()
        viewModel.onQueryChange("ball")
        assertTrue(state.isSearching)
        assertEquals(listOf("Fireball"), state.visibleSpells.map { it.name })

        viewModel.onSearchClose()

        assertFalse(state.isSearching)
        assertEquals("", state.filter.query)
        assertEquals(CharacterClass.WIZARD, state.filter.characterClass)
    }

    @Test
    fun `opening a spell shows it and loads its text`() {
        val fireball = sampleSpells.last()
        repository.gate = CompletableDeferred()
        viewModel.onOpenSpell(fireball)
        assertEquals(SpellSheetState(fireball), state.sheet)

        repository.gate?.complete(Unit)

        assertEquals("Text of Fireball.", state.sheet?.detail?.text)
        assertEquals(listOf("get FIREBALL"), repository.calls)
    }

    @Test
    fun `a failed text shows the error in the sheet`() {
        repository.failWith = RepositoryError.Network
        viewModel.onOpenSpell(sampleSpells.last())

        assertEquals(RepositoryError.Network, state.sheet?.error)
        assertNull(state.sheet?.detail)
    }

    @Test
    fun `a text that arrives after closing the sheet is dropped`() {
        repository.gate = CompletableDeferred()
        viewModel.onOpenSpell(sampleSpells.last())
        viewModel.onDismissSpell()

        repository.gate?.complete(Unit)

        assertNull(state.sheet)
    }
}
