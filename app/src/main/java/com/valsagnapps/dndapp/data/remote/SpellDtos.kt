package com.valsagnapps.dndapp.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CastingTimeDto(val amount: Int, val unit: String)

/** An entry of `GET /api/v1/spells`: without the text. */
@Serializable
data class SpellSummaryDto(
    val id: String,
    val name: String,
    val level: Int,
    val school: String,
    val classes: List<String>,
    val castingTime: CastingTimeDto,
    val duration: String,
    val concentration: Boolean = false,
    val ritual: Boolean = false,
)

/** `GET /api/v1/spells/{id}`: [srdText] or [summary], never both. */
@Serializable
data class SpellDto(
    val id: String,
    val name: String,
    val level: Int,
    val school: String,
    val classes: List<String>,
    val castingTime: CastingTimeDto,
    val range: String,
    val components: List<String>,
    val material: String? = null,
    val duration: String,
    val concentration: Boolean = false,
    val ritual: Boolean = false,
    val srdText: String? = null,
    val summary: String? = null,
)
