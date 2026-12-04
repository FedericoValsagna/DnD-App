package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.Spellcasting

/**
 * Spent slots on the characters of [characters], for ViewModel tests. It only updates what was sent: the maximums
 * are the server's. It fails and waits as [characters] does.
 */
class FakeSpellcastingRepository(private val characters: FakeCharacterRepository) : SpellcastingRepository {
    /** Every call, as a readable line: "slots 1 3 2". */
    val calls = mutableListOf<String>()

    override suspend fun updateSpellSlotsUsed(id: String, level: Int, used: Int) =
        respond(id, "slots $id $level $used") { spellcasting ->
            spellcasting.copy(slots = spellcasting.slots.map { if (it.level == level) it.copy(used = used) else it })
        }

    override suspend fun updatePactSlotsUsed(id: String, used: Int) =
        respond(id, "pact $id $used") { it.copy(pactMagic = it.pactMagic?.copy(used = used)) }

    override suspend fun updateMysticArcanumUsed(id: String, level: Int, used: Boolean) =
        respond(id, "arcanum $id $level $used") { spellcasting ->
            spellcasting.copy(
                mysticArcanum = spellcasting.mysticArcanum.map { if (it.level == level) it.copy(used = used) else it },
            )
        }

    private suspend fun respond(
        id: String,
        call: String,
        change: (Spellcasting) -> Spellcasting,
    ): RepositoryResult<Character> {
        characters.gate?.await()
        characters.failWith?.let { return RepositoryResult.Failure(it) }
        calls += call
        val index = characters.characters.indexOfFirst { it.id == id }
        val character = characters.characters[index]
        val changed = character.copy(spellcasting = character.spellcasting?.let(change))
        return RepositoryResult.Success(changed.also { characters.characters[index] = it })
    }
}
