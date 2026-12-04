package com.valsagnapps.dndapp.ui.charactersheet

import com.valsagnapps.dndapp.data.FakeCharacterRepository
import com.valsagnapps.dndapp.data.FakeCombatRepository
import com.valsagnapps.dndapp.data.FakeConditionRepository
import com.valsagnapps.dndapp.data.FakeSpellcastingRepository
import com.valsagnapps.dndapp.data.RepositoryError
import com.valsagnapps.dndapp.data.sampleCharacter
import com.valsagnapps.dndapp.domain.LifeStatus
import com.valsagnapps.dndapp.ui.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CharacterSheetConditionsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeCharacterRepository(listOf(sampleCharacter().copy(exhaustion = 2)))
    private val conditionRepository = FakeConditionRepository(repository)

    // Lazy: the ViewModel loads on creation, which has to happen after the dispatcher rule.
    private val viewModel by lazy {
        CharacterSheetViewModel(
            "1",
            repository,
            FakeCombatRepository(repository),
            conditionRepository,
            FakeSpellcastingRepository(repository),
        )
    }

    private val content get() = viewModel.uiState.value as CharacterSheetUiState.Content

    @Test
    fun `the exhaustion popup opens`() {
        viewModel.conditions.onOpenExhaustion()

        assertEquals(CombatDialog.Exhaustion, content.combat)
    }

    @Test
    fun `each change of the exhaustion is saved and the popup stays open`() {
        viewModel.conditions.onOpenExhaustion()
        viewModel.conditions.onExhaustionChange(3)
        viewModel.conditions.onExhaustionChange(1)

        assertEquals(listOf("exhaustion 1 3", "exhaustion 1 1"), conditionRepository.calls)
        assertEquals(1, content.character.exhaustion)
        assertEquals(CombatDialog.Exhaustion, content.combat)
    }

    @Test
    fun `the popup closes with the combat dismiss`() {
        viewModel.conditions.onOpenExhaustion()
        viewModel.combat.onDismiss()

        assertNull(content.combat)
    }

    @Test
    fun `exhaustion out of range is not sent`() {
        viewModel.conditions.onExhaustionChange(-1)
        viewModel.conditions.onExhaustionChange(7)

        assertEquals(emptyList<String>(), conditionRepository.calls)
    }

    @Test
    fun `a failed change keeps the popup open with the error`() {
        viewModel.conditions.onOpenExhaustion()
        repository.failWith = RepositoryError.Network
        viewModel.conditions.onExhaustionChange(3)

        assertEquals(2, content.character.exhaustion)
        assertEquals(RepositoryError.Network, content.combatError)
        assertEquals(CombatDialog.Exhaustion, content.combat)
    }

    @Test
    fun `nothing changes while saving`() {
        viewModel.conditions.onOpenExhaustion()
        repository.gate = CompletableDeferred()
        viewModel.conditions.onExhaustionChange(3)
        viewModel.conditions.onExhaustionChange(4)

        assertTrue(content.isSavingCombat)
        repository.gate!!.complete(Unit)
        assertEquals(listOf("exhaustion 1 3"), conditionRepository.calls)
    }

    @Test
    fun `inspiration is given and used`() {
        viewModel.conditions.onInspirationChange(true)
        assertEquals(true, content.character.inspiration)

        viewModel.conditions.onInspirationChange(false)
        assertEquals(false, content.character.inspiration)
        assertEquals(listOf("inspiration 1 true", "inspiration 1 false"), conditionRepository.calls)
    }

    @Test
    fun `a character dead of exhaustion isn't revived`() {
        viewModel.conditions.onExhaustionChange(6)
        assertEquals(LifeStatus.DEAD, content.character.lifeStatus)

        viewModel.combat.onStartRevive()

        assertNull(content.combat)
    }

    @Test
    fun `the max hit points edit starts from the base max`() {
        repository.characters[0] = repository.characters[0].copy(maxHitPoints = 22, baseMaxHitPoints = 44)
        viewModel.onToggleEditing()
        viewModel.onStartEdit(SheetEditTarget.MAX_HIT_POINTS)

        assertEquals(SheetEdit.MaxHitPoints("44"), content.edit)
    }
}
