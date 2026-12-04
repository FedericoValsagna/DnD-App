package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.data.remote.CharacterDto
import com.valsagnapps.dndapp.data.remote.SpellcastingApi
import com.valsagnapps.dndapp.data.remote.UpdateMysticArcanumRequest
import com.valsagnapps.dndapp.data.remote.UpdateSlotsUsedRequest

/** Records every request as (path, body) and answers with [response], as [FakeConditionApi]. */
class FakeSpellcastingApi : SpellcastingApi {
    var response: (id: String) -> CharacterDto = { error("not configured") }
    val requests = mutableListOf<Pair<String, Any>>()

    override suspend fun updateSpellSlots(id: String, level: Int, request: UpdateSlotsUsedRequest) =
        respond(id, "$id/spell-slots/$level", request)

    override suspend fun updatePactSlots(id: String, request: UpdateSlotsUsedRequest) =
        respond(id, "$id/pact-slots", request)

    override suspend fun updateMysticArcanum(id: String, level: Int, request: UpdateMysticArcanumRequest) =
        respond(id, "$id/mystic-arcanum/$level", request)

    private fun respond(id: String, path: String, request: Any): CharacterDto {
        requests += path to request
        return response(id)
    }
}
