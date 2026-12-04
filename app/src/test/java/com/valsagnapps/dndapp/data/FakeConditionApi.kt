package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.data.remote.CharacterDto
import com.valsagnapps.dndapp.data.remote.ConditionApi
import com.valsagnapps.dndapp.data.remote.UpdateExhaustionRequest
import com.valsagnapps.dndapp.data.remote.UpdateInspirationRequest

/** Records every request as (id, body) and answers with [response], as [FakeCombatApi]. */
class FakeConditionApi : ConditionApi {
    var response: (id: String) -> CharacterDto = { error("not configured") }
    val requests = mutableListOf<Pair<String, Any>>()

    override suspend fun updateExhaustion(id: String, request: UpdateExhaustionRequest) = respond(id, request)

    override suspend fun updateInspiration(id: String, request: UpdateInspirationRequest) = respond(id, request)

    private fun respond(id: String, request: Any): CharacterDto {
        requests += id to request
        return response(id)
    }
}
