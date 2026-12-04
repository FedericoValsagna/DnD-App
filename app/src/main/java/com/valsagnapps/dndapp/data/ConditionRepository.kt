package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.domain.Character

/**
 * Exhaustion and inspiration, apart from [CombatRepository] because of detekt's function limit. The server applies
 * the effects of the exhaustion and returns the character as it is left.
 */
interface ConditionRepository {
    /** 0 to 6; 6 is death. */
    suspend fun updateExhaustion(id: String, exhaustion: Int): RepositoryResult<Character>

    /** False uses it. */
    suspend fun updateInspiration(id: String, inspiration: Boolean): RepositoryResult<Character>
}
