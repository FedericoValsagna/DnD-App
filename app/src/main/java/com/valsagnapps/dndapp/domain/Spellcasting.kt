package com.valsagnapps.dndapp.domain

/**
 * What the character can cast, worked out by the server: null if no class casts spells (yet). The player marks
 * what's spent; spells aren't cast from the app.
 */
data class Spellcasting(
    /** One per caster class, in the order of the classes: with multiclass the ability can differ. */
    val classes: List<SpellcastingClass>,
    /** Only the levels it has, from 1 up. Empty for a single-class Warlock. */
    val slots: List<SpellSlots> = emptyList(),
    /** Null if it isn't a Warlock. */
    val pactMagic: PactMagic? = null,
    val mysticArcanum: List<MysticArcanum> = emptyList(),
    /** Ids of the resources that recover slots (Arcane Recovery, Sorcery Points): they're in the resources. */
    val recoveryResources: List<String> = emptyList(),
)

/** Null [characterClass] if the server sent one the app doesn't know. */
data class SpellcastingClass(val characterClass: CharacterClass?, val spellSaveDc: Int, val spellAttackBonus: Int)

/** The slots of one spell [level] (1 to 9). */
data class SpellSlots(val level: Int, val max: Int, val used: Int) {
    val remaining: Int get() = max - used
}

/** The Warlock's slots: all of [slotLevel], recovered on a short rest. */
data class PactMagic(val slotLevel: Int, val max: Int, val used: Int) {
    val remaining: Int get() = max - used
}

/** A Mystic Arcanum spell of [level] (6 to 9): cast once per long rest, without a slot. */
data class MysticArcanum(val level: Int, val used: Boolean)
