package com.valsagnapps.dndapp.data.remote

import com.valsagnapps.dndapp.domain.CastingTime
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellComponent
import com.valsagnapps.dndapp.domain.SpellDetail

fun SpellSummaryDto.toDomain() = Spell(
    id = id,
    name = name,
    level = level,
    school = enumValueOrNull(school),
    classes = classes.mapNotNull { enumValueOrNull<CharacterClass>(it) },
    castingTime = castingTime.toDomain(),
    duration = duration,
    concentration = concentration,
    ritual = ritual,
)

fun SpellDto.toDomain() = SpellDetail(
    spell = Spell(
        id = id,
        name = name,
        level = level,
        school = enumValueOrNull(school),
        classes = classes.mapNotNull { enumValueOrNull<CharacterClass>(it) },
        castingTime = castingTime.toDomain(),
        duration = duration,
        concentration = concentration,
        ritual = ritual,
    ),
    range = range,
    components = components.mapNotNull { enumValueOrNull<SpellComponent>(it) },
    material = material,
    text = srdText ?: summary.orEmpty(),
    isSrd = srdText != null,
)

private fun CastingTimeDto.toDomain() = CastingTime(amount, enumValueOrNull(unit))
