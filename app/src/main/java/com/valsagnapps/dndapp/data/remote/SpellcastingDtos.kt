package com.valsagnapps.dndapp.data.remote

import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.MysticArcanum
import com.valsagnapps.dndapp.domain.PactMagic
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.domain.Spellcasting
import com.valsagnapps.dndapp.domain.SpellcastingClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SpellcastingDto(
    val classes: List<SpellcastingClassDto> = emptyList(),
    val slots: List<SpellSlotsDto> = emptyList(),
    val pactMagic: PactMagicDto? = null,
    val mysticArcanum: List<MysticArcanumDto> = emptyList(),
    val recoveryResources: List<String> = emptyList(),
)

/** [characterClass] e.g. "WIZARD"; [ability] e.g. "INTELLIGENCE" (the app doesn't show it). */
@Serializable
data class SpellcastingClassDto(
    @SerialName("class") val characterClass: String,
    val ability: String? = null,
    val spellSaveDc: Int,
    val spellAttackBonus: Int,
)

@Serializable
data class SpellSlotsDto(val level: Int, val max: Int, val used: Int)

@Serializable
data class PactMagicDto(val slotLevel: Int, val max: Int, val used: Int)

@Serializable
data class MysticArcanumDto(val level: Int, val used: Boolean)

/** Used slots after spending or recovering (0 recovers them all). */
@Serializable
data class UpdateSlotsUsedRequest(val used: Int)

/** False recovers it. */
@Serializable
data class UpdateMysticArcanumRequest(val used: Boolean)

fun SpellcastingDto.toDomain() = Spellcasting(
    classes = classes.map {
        SpellcastingClass(
            characterClass = enumValueOrNull<CharacterClass>(it.characterClass),
            spellSaveDc = it.spellSaveDc,
            spellAttackBonus = it.spellAttackBonus,
        )
    },
    slots = slots.map { SpellSlots(it.level, it.max, it.used) },
    pactMagic = pactMagic?.let { PactMagic(it.slotLevel, it.max, it.used) },
    mysticArcanum = mysticArcanum.map { MysticArcanum(it.level, it.used) },
    recoveryResources = recoveryResources,
)
