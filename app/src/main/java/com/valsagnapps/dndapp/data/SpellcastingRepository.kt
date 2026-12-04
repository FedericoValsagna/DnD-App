package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.domain.Character

/**
 * Spent spell slots, pact slots and Mystic Arcanum, apart from the other repositories because of detekt's function
 * limit. The app sends how many are spent after the tap; the server checks the maximum.
 */
interface SpellcastingRepository {
    suspend fun updateSpellSlotsUsed(id: String, level: Int, used: Int): RepositoryResult<Character>

    suspend fun updatePactSlotsUsed(id: String, used: Int): RepositoryResult<Character>

    /** False recovers it. */
    suspend fun updateMysticArcanumUsed(id: String, level: Int, used: Boolean): RepositoryResult<Character>
}
