package com.valsagnapps.dndapp.ui.charactersheet

import com.valsagnapps.dndapp.data.ConditionRepository
import com.valsagnapps.dndapp.data.RepositoryResult
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Exhaustion and inspiration, on the same state as the ViewModel, apart from [SheetCombat] because of detekt's
 * function limit. They work in and out of edit mode. The exhaustion popup is [CombatDialog.Exhaustion], so it
 * closes with [SheetCombat.onDismiss] and shares its saving flag and error.
 */
class SheetConditions internal constructor(
    private val characterId: String,
    private val repository: ConditionRepository,
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<CharacterSheetUiState>,
) {
    /** From the moon in the header, the menu or the box of a character dead of exhaustion. */
    fun onOpenExhaustion() {
        val content = state.idle() ?: return
        state.value = content.copy(combat = CombatDialog.Exhaustion, combatError = null)
    }

    /** Saves each tap right away; the popup stays open to keep changing it. */
    fun onExhaustionChange(exhaustion: Int) {
        val content = state.value as? CharacterSheetUiState.Content ?: return
        if (content.isSavingCombat || exhaustion !in EXHAUSTION_RANGE) return
        save(content) { repository.updateExhaustion(characterId, exhaustion) }
    }

    /** From the switch in the menu, or false by tapping the star (using it). */
    fun onInspirationChange(inspiration: Boolean) {
        val content = state.idle() ?: return
        save(content) { repository.updateInspiration(characterId, inspiration) }
    }

    /** Keeps the dialog that was open: the exhaustion popup closes only with "Listo" or tapping outside. */
    private fun save(content: CharacterSheetUiState.Content, call: suspend () -> RepositoryResult<Character>) {
        state.value = content.copy(isSavingCombat = true, combatError = null)
        scope.launch {
            val result = call()
            state.update { current ->
                val open = current as? CharacterSheetUiState.Content ?: return@update current
                when (result) {
                    is RepositoryResult.Success ->
                        open.copy(character = result.value, isSavingCombat = false, combatError = null)
                    is RepositoryResult.Failure -> open.copy(isSavingCombat = false, combatError = result.error)
                }
            }
        }
    }

    private companion object {
        val EXHAUSTION_RANGE = CharacterRules.EXHAUSTION_RANGE
    }
}

/** The content, if nothing is being saved and no edit dialog is open. */
private fun MutableStateFlow<CharacterSheetUiState>.idle(): CharacterSheetUiState.Content? =
    (value as? CharacterSheetUiState.Content)?.takeIf { !it.isSavingCombat && !it.isSavingEdit && it.edit == null }
