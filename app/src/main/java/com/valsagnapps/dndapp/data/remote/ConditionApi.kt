package com.valsagnapps.dndapp.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.PUT
import retrofit2.http.Path

/** Exhaustion and inspiration. Each one returns the character with the effects applied by the server. */
interface ConditionApi {

    @PUT("api/v1/characters/{id}/exhaustion")
    suspend fun updateExhaustion(@Path("id") id: String, @Body request: UpdateExhaustionRequest): CharacterDto

    @PUT("api/v1/characters/{id}/inspiration")
    suspend fun updateInspiration(@Path("id") id: String, @Body request: UpdateInspirationRequest): CharacterDto
}

/** 0 to 6. */
@Serializable
data class UpdateExhaustionRequest(val exhaustion: Int)

/** False uses it. */
@Serializable
data class UpdateInspirationRequest(val inspiration: Boolean)
