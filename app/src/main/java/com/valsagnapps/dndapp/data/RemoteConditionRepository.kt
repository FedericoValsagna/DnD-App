package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.data.remote.ConditionApi
import com.valsagnapps.dndapp.data.remote.UpdateExhaustionRequest
import com.valsagnapps.dndapp.data.remote.UpdateInspirationRequest
import com.valsagnapps.dndapp.data.remote.toDomain
import com.valsagnapps.dndapp.domain.Character
import kotlinx.serialization.json.Json

/** @param logFailure receives every exception turned into a [RepositoryError], as in [RemoteCharacterRepository]. */
class RemoteConditionRepository(private val api: ConditionApi, json: Json, logFailure: (Throwable) -> Unit = {}) :
    ConditionRepository {

    private val call = RemoteCall(json, logFailure)

    override suspend fun updateExhaustion(id: String, exhaustion: Int): RepositoryResult<Character> =
        call { api.updateExhaustion(id, UpdateExhaustionRequest(exhaustion)).toDomain() }

    override suspend fun updateInspiration(id: String, inspiration: Boolean): RepositoryResult<Character> =
        call { api.updateInspiration(id, UpdateInspirationRequest(inspiration)).toDomain() }
}
