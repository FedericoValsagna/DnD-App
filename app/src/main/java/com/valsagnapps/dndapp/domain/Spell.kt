package com.valsagnapps.dndapp.domain

enum class SpellSchool {
    ABJURATION,
    CONJURATION,
    DIVINATION,
    ENCHANTMENT,
    EVOCATION,
    ILLUSION,
    NECROMANCY,
    TRANSMUTATION,
}

enum class SpellComponent { VERBAL, SOMATIC, MATERIAL }

enum class CastingTimeUnit { ACTION, BONUS_ACTION, REACTION, MINUTE, HOUR }

/** Null [unit] if the server sent one the app doesn't know. */
data class CastingTime(val amount: Int, val unit: CastingTimeUnit?)

/**
 * A spell of the catalog as the list shows it, without its text ([SpellDetail] has it). Null [school] and classes
 * left out if the server sent values the app doesn't know (other books).
 */
data class Spell(
    val id: String,
    val name: String,
    /** 0 is a cantrip. */
    val level: Int,
    val school: SpellSchool?,
    val classes: List<CharacterClass>,
    val castingTime: CastingTime,
    val duration: String,
    val concentration: Boolean = false,
    val ritual: Boolean = false,
)

/** Everything about a spell, for SpellSheet. */
data class SpellDetail(
    val spell: Spell,
    val range: String,
    val components: List<SpellComponent>,
    /** Only with [SpellComponent.MATERIAL]. */
    val material: String?,
    /** The SRD 5.1 text, or a summary of our own for the spells outside the SRD ([isSrd] false). */
    val text: String,
    val isSrd: Boolean,
)

/** What the Todos tab shows: a class (null, all), some levels (empty, all) and a piece of the name. */
data class SpellFilter(
    val characterClass: CharacterClass? = null,
    val levels: Set<Int> = emptySet(),
    val query: String = "",
) {
    fun apply(spells: List<Spell>): List<Spell> = spells.filter(::matches)

    fun matches(spell: Spell): Boolean = (characterClass == null || characterClass in spell.classes) &&
        (levels.isEmpty() || spell.level in levels) &&
        spell.name.contains(query.trim(), ignoreCase = true)

    companion object {
        /** Cantrips and the nine spell levels. */
        val LEVELS = 0..9
    }
}
