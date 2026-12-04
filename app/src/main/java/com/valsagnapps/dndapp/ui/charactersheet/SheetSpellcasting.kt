package com.valsagnapps.dndapp.ui.charactersheet

import com.valsagnapps.dndapp.data.RepositoryResult
import com.valsagnapps.dndapp.data.SpellcastingRepository
import com.valsagnapps.dndapp.domain.Character
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Spending and recovering slots from Slots, on the same state as the ViewModel, apart from [SheetCombat] because of
 * detekt's function limit. Each tap is saved right away, in and out of edit mode, with the combat saving flag and
 * error. Out of range does nothing: the server would refuse it.
 */
class SheetSpellcasting internal constructor(
    private val characterId: String,
    private val repository: SpellcastingRepository,
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<CharacterSheetUiState>,
) {
    fun onSpellSlotsUsedChange(level: Int, used: Int) {
        val content = state.idle() ?: return
        val slots = content.character.spellcasting?.slots?.find { it.level == level } ?: return
        if (used in 0..slots.max) save(content) { repository.updateSpellSlotsUsed(characterId, level, used) }
    }

    fun onPactSlotsUsedChange(used: Int) {
        val content = state.idle() ?: return
        val pactMagic = content.character.spellcasting?.pactMagic ?: return
        if (used in 0..pactMagic.max) save(content) { repository.updatePactSlotsUsed(characterId, used) }
    }

    fun onMysticArcanumUsedChange(level: Int, used: Boolean) {
        val content = state.idle() ?: return
        if (content.character.spellcasting?.mysticArcanum.orEmpty().any { it.level == level }) {
            save(content) { repository.updateMysticArcanumUsed(characterId, level, used) }
        }
    }

    private fun save(content: CharacterSheetUiState.Content, call: suspend () -> RepositoryResult<Character>) {
        state.value = content.copy(isSavingCombat = true, combatError = null)
        scope.launch {
            val result = call()
            state.update { current ->
                when (result) {
                    is RepositoryResult.Success -> current.withCharacter(result.value)
                    is RepositoryResult.Failure ->
                        (current as? CharacterSheetUiState.Content)
                            ?.copy(isSavingCombat = false, combatError = result.error) ?: current
                }
            }
        }
    }
}

/** The content, if nothing is being saved and no dialog is open. */
private fun MutableStateFlow<CharacterSheetUiState>.idle(): CharacterSheetUiState.Content? =
    (value as? CharacterSheetUiState.Content)?.takeIf {
        !it.isSavingCombat && !it.isSavingEdit && it.edit == null && it.combat == null
    }
