package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.data.remote.SpellcastingApi
import com.valsagnapps.dndapp.data.remote.UpdateMysticArcanumRequest
import com.valsagnapps.dndapp.data.remote.UpdateSlotsUsedRequest
import com.valsagnapps.dndapp.data.remote.toDomain
import com.valsagnapps.dndapp.domain.Character
import kotlinx.serialization.json.Json

/** @param logFailure receives every exception turned into a [RepositoryError], as in [RemoteCharacterRepository]. */
class RemoteSpellcastingRepository(
    private val api: SpellcastingApi,
    json: Json,
    logFailure: (Throwable) -> Unit = {},
) : SpellcastingRepository {

    private val call = RemoteCall(json, logFailure)

    override suspend fun updateSpellSlotsUsed(id: String, level: Int, used: Int): RepositoryResult<Character> =
        call { api.updateSpellSlots(id, level, UpdateSlotsUsedRequest(used)).toDomain() }

    override suspend fun updatePactSlotsUsed(id: String, used: Int): RepositoryResult<Character> =
        call { api.updatePactSlots(id, UpdateSlotsUsedRequest(used)).toDomain() }

    override suspend fun updateMysticArcanumUsed(id: String, level: Int, used: Boolean): RepositoryResult<Character> =
        call { api.updateMysticArcanum(id, level, UpdateMysticArcanumRequest(used)).toDomain() }
}
