package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.LifeStatus

/**
 * Exhaustion and inspiration on the characters of [characters], for ViewModel tests. The effects are left out
 * except death at 6: the real ones are the server's. It fails and waits as [characters] does.
 */
class FakeConditionRepository(private val characters: FakeCharacterRepository) : ConditionRepository {
    /** Every call, as a readable line: "exhaustion 1 2". */
    val calls = mutableListOf<String>()

    override suspend fun updateExhaustion(id: String, exhaustion: Int) =
        respond(id, "exhaustion $id $exhaustion") { character ->
            character.copy(
                exhaustion = exhaustion,
                lifeStatus = if (exhaustion == DEATH) LifeStatus.DEAD else LifeStatus.CONSCIOUS,
            )
        }

    override suspend fun updateInspiration(id: String, inspiration: Boolean) =
        respond(id, "inspiration $id $inspiration") { it.copy(inspiration = inspiration) }

    private suspend fun respond(
        id: String,
        call: String,
        change: (Character) -> Character,
    ): RepositoryResult<Character> {
        characters.gate?.await()
        characters.failWith?.let { return RepositoryResult.Failure(it) }
        calls += call
        val index = characters.characters.indexOfFirst { it.id == id }
        return RepositoryResult.Success(change(characters.characters[index]).also { characters.characters[index] = it })
    }

    private companion object {
        const val DEATH = 6
    }
}
