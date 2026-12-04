package com.valsagnapps.dndapp.ui.charactersheet

import com.valsagnapps.dndapp.data.FakeCharacterRepository
import com.valsagnapps.dndapp.data.FakeCombatRepository
import com.valsagnapps.dndapp.data.FakeConditionRepository
import com.valsagnapps.dndapp.data.FakeSpellcastingRepository
import com.valsagnapps.dndapp.data.RepositoryError
import com.valsagnapps.dndapp.data.sampleCharacter
import com.valsagnapps.dndapp.domain.MysticArcanum
import com.valsagnapps.dndapp.domain.PactMagic
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.domain.Spellcasting
import com.valsagnapps.dndapp.ui.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class CharacterSheetSpellcastingTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val caster = sampleCharacter().copy(
        spellcasting = Spellcasting(
            classes = emptyList(),
            slots = listOf(SpellSlots(1, 4, 0), SpellSlots(2, 3, 1)),
            pactMagic = PactMagic(slotLevel = 5, max = 3, used = 0),
            mysticArcanum = listOf(MysticArcanum(6, used = false)),
        ),
    )
    private val repository = FakeCharacterRepository(listOf(caster))
    private val spellcastingRepository = FakeSpellcastingRepository(repository)

    // Lazy: the ViewModel loads on creation, which has to happen after the dispatcher rule.
    private val viewModel by lazy {
        CharacterSheetViewModel(
            "1",
            repository,
            FakeCombatRepository(repository),
            FakeConditionRepository(repository),
            spellcastingRepository,
        )
    }

    private val content get() = viewModel.uiState.value as CharacterSheetUiState.Content

    @Test
    fun `spending and recovering slots is saved right away`() {
        viewModel.spellcasting.onSpellSlotsUsedChange(level = 2, used = 2)
        viewModel.spellcasting.onPactSlotsUsedChange(1)
        viewModel.spellcasting.onMysticArcanumUsedChange(level = 6, used = true)

        assertEquals(listOf("slots 1 2 2", "pact 1 1", "arcanum 1 6 true"), spellcastingRepository.calls)
        val spellcasting = content.character.spellcasting!!
        assertEquals(2, spellcasting.slots[1].used)
        assertEquals(1, spellcasting.pactMagic!!.used)
        assertEquals(true, spellcasting.mysticArcanum.single().used)
    }

    @Test
    fun `out of range or missing levels are not sent`() {
        viewModel.spellcasting.onSpellSlotsUsedChange(level = 1, used = 5)
        viewModel.spellcasting.onSpellSlotsUsedChange(level = 1, used = -1)
        viewModel.spellcasting.onSpellSlotsUsedChange(level = 3, used = 1)
        viewModel.spellcasting.onPactSlotsUsedChange(4)
        viewModel.spellcasting.onMysticArcanumUsedChange(level = 7, used = true)

        assertEquals(emptyList<String>(), spellcastingRepository.calls)
    }

    @Test
    fun `a character without spellcasting sends nothing`() {
        repository.characters[0] = sampleCharacter()

        viewModel.spellcasting.onSpellSlotsUsedChange(level = 1, used = 1)
        viewModel.spellcasting.onPactSlotsUsedChange(1)
        viewModel.spellcasting.onMysticArcanumUsedChange(level = 6, used = true)

        assertEquals(emptyList<String>(), spellcastingRepository.calls)
    }

    @Test
    fun `a failed change shows the error and keeps the slots`() {
        content
        repository.failWith = RepositoryError.Network
        viewModel.spellcasting.onSpellSlotsUsedChange(level = 1, used = 1)

        assertEquals(0, content.character.spellcasting!!.slots[0].used)
        assertEquals(RepositoryError.Network, content.combatError)
        assertFalse(content.isSavingCombat)
    }

    @Test
    fun `nothing is sent while saving`() {
        content
        repository.gate = CompletableDeferred()
        viewModel.spellcasting.onSpellSlotsUsedChange(level = 1, used = 1)
        viewModel.spellcasting.onSpellSlotsUsedChange(level = 1, used = 2)
        repository.gate!!.complete(Unit)

        assertEquals(listOf("slots 1 1 1"), spellcastingRepository.calls)
    }
}
