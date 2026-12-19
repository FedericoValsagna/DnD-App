package com.valsagnapps.dndapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

/** The spell catalog: fixed, it lives in the server's code. */
interface SpellApi {
    @GET("api/v1/spells")
    suspend fun listSpells(): List<SpellSummaryDto>

    @GET("api/v1/spells/{id}")
    suspend fun getSpell(@Path("id") id: String): SpellDto
}
