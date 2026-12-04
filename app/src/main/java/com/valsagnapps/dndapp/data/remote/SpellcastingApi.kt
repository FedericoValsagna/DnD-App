package com.valsagnapps.dndapp.data.remote

import retrofit2.http.Body
import retrofit2.http.PUT
import retrofit2.http.Path

/** Spent slots, pact slots and Mystic Arcanum. Each one returns the character as the server leaves it. */
interface SpellcastingApi {

    @PUT("api/v1/characters/{id}/spell-slots/{level}")
    suspend fun updateSpellSlots(
        @Path("id") id: String,
        @Path("level") level: Int,
        @Body request: UpdateSlotsUsedRequest,
    ): CharacterDto

    @PUT("api/v1/characters/{id}/pact-slots")
    suspend fun updatePactSlots(@Path("id") id: String, @Body request: UpdateSlotsUsedRequest): CharacterDto

    @PUT("api/v1/characters/{id}/mystic-arcanum/{level}")
    suspend fun updateMysticArcanum(
        @Path("id") id: String,
        @Path("level") level: Int,
        @Body request: UpdateMysticArcanumRequest,
    ): CharacterDto
}
