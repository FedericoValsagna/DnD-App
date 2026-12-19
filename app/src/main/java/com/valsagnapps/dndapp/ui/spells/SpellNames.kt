package com.valsagnapps.dndapp.ui.spells

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.CastingTime
import com.valsagnapps.dndapp.domain.CastingTimeUnit
import com.valsagnapps.dndapp.domain.SpellComponent
import com.valsagnapps.dndapp.domain.SpellSchool
import com.valsagnapps.dndapp.ui.charactersheet.spellLevelOrdinal

@Composable
internal fun SpellSchool?.displayName(): String = stringResource(
    when (this) {
        SpellSchool.ABJURATION -> R.string.school_abjuration
        SpellSchool.CONJURATION -> R.string.school_conjuration
        SpellSchool.DIVINATION -> R.string.school_divination
        SpellSchool.ENCHANTMENT -> R.string.school_enchantment
        SpellSchool.EVOCATION -> R.string.school_evocation
        SpellSchool.ILLUSION -> R.string.school_illusion
        SpellSchool.NECROMANCY -> R.string.school_necromancy
        SpellSchool.TRANSMUTATION -> R.string.school_transmutation
        null -> R.string.missing_value
    },
)

/** "Cantrips" for 0, "1st" to "9th" for the rest: the title of a level and the options of the Nivel filter. */
@Composable
internal fun spellLevelName(level: Int): String =
    if (level == 0) stringResource(R.string.spell_level_cantrips) else spellLevelOrdinal(level)

/** The time tag of a row: A, BA, R, or how long it takes (1m, 10m, 1h). */
@Composable
internal fun CastingTime.tag(): String = when (unit) {
    CastingTimeUnit.ACTION -> stringResource(R.string.spell_tag_action)
    CastingTimeUnit.BONUS_ACTION -> stringResource(R.string.spell_tag_bonus_action)
    CastingTimeUnit.REACTION -> stringResource(R.string.spell_tag_reaction)
    CastingTimeUnit.MINUTE -> stringResource(R.string.spell_tag_minutes, amount)
    CastingTimeUnit.HOUR -> stringResource(R.string.spell_tag_hours, amount)
    null -> stringResource(R.string.missing_value)
}

/** "1 action", "10 minutes", as the book says it. */
@Composable
internal fun CastingTime.displayName(): String = when (unit) {
    CastingTimeUnit.ACTION -> pluralStringResource(R.plurals.casting_time_actions, amount, amount)
    CastingTimeUnit.BONUS_ACTION -> pluralStringResource(R.plurals.casting_time_bonus_actions, amount, amount)
    CastingTimeUnit.REACTION -> pluralStringResource(R.plurals.casting_time_reactions, amount, amount)
    CastingTimeUnit.MINUTE -> pluralStringResource(R.plurals.casting_time_minutes, amount, amount)
    CastingTimeUnit.HOUR -> pluralStringResource(R.plurals.casting_time_hours, amount, amount)
    null -> stringResource(R.string.missing_value)
}

/** "V, S, M". */
@Composable
internal fun componentsSummary(components: List<SpellComponent>): String = components.map {
    stringResource(
        when (it) {
            SpellComponent.VERBAL -> R.string.component_verbal
            SpellComponent.SOMATIC -> R.string.component_somatic
            SpellComponent.MATERIAL -> R.string.component_material
        },
    )
}.joinToString(", ").ifEmpty { stringResource(R.string.missing_value) }
