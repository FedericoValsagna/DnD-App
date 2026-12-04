package com.valsagnapps.dndapp.domain

/** A character as returned by the server, with the derived values it computes. */
data class Character(
    val id: String,
    val name: String,
    val level: Int,
    val proficiencyBonus: Int,
    val abilities: Map<Ability, AbilityScore>,
    val skills: Map<Skill, SkillValue> = emptyMap(),
    /** Null if the server didn't send it. */
    val passivePerception: Int? = null,
    /** In order: the first one is the starting class. Empty if the server didn't send them. */
    val classes: List<ClassLevel> = emptyList(),
    /** The current top: half of [baseMaxHitPoints] with exhaustion 4+. Null if the server didn't send it. */
    val maxHitPoints: Int? = null,
    /** The max the player loaded, which is what's edited. Null if the server didn't send it. */
    val baseMaxHitPoints: Int? = null,
    /** Grouped by die, from largest to smallest. */
    val hitDice: List<HitDice> = emptyList(),
    val savingThrows: Map<Ability, SavingThrow> = emptyMap(),
    /** Skills each class offers, in the order of [classes]. Empty if the server didn't send them. */
    val skillChoices: Map<CharacterClass, SkillChoice> = emptyMap(),
    /** Null if the server didn't send them. */
    val proficiencies: Proficiencies? = null,
    /**
     * Features gained by each class (and its subclass), sorted by level. Classes without features loaded on the
     * server have an empty list; the map is empty if the server didn't send them.
     */
    val features: Map<CharacterClass, List<ClassFeature>> = emptyMap(),
    /** Null if the server didn't send it (an old server): the sheet shows the max HP. */
    val currentHitPoints: Int? = null,
    val temporaryHitPoints: Int = 0,
    val lifeStatus: LifeStatus = LifeStatus.CONSCIOUS,
    val deathSaves: DeathSaves = DeathSaves(),
    /** Null if the server didn't send it. The override if there is one, or else the calculated one. */
    val armorClass: Int? = null,
    /** Loaded by hand: wins over the calculated AC. Null to use the calculated one. */
    val armorClassOverride: Int? = null,
    /** Null if the server didn't send it. */
    val initiative: Int? = null,
    /** With the class bonuses (Unarmored Movement, Fast Movement). Null if the server didn't send it. */
    val speed: Int? = null,
    /** Loaded by hand, without the class bonuses. Null if the server didn't send it. */
    val baseSpeed: Int? = null,
    /** Resources with uses, in the order of the classes. Empty if the server didn't send them. */
    val resources: List<Resource> = emptyList(),
    /** 0 to 6 ([CharacterRules.EXHAUSTION_RANGE]); the server applies its effects to the speed and the max HP. */
    val exhaustion: Int = 0,
    val inspiration: Boolean = false,
    /** Null if no class casts spells (yet), or if the server didn't send it: no Slots in the bar. */
    val spellcasting: Spellcasting? = null,
) {
    /** Exhaustion 6 kills: the server says DEAD, and the way back is lowering the exhaustion, not reviving. */
    val diedOfExhaustion: Boolean
        get() = exhaustion >= CharacterRules.EXHAUSTION_RANGE.last

    /** Proficiency in each skill; skills the server didn't send count as [Proficiency.NONE]. */
    val skillProficiencies: Map<Skill, Proficiency>
        get() = Skill.entries.associateWith { skills[it]?.proficiency ?: Proficiency.NONE }

    /** Skills suggested by some class. Classes that allow any skill don't count: they'd mark them all. */
    val classSkills: Set<Skill>
        get() = skillChoices.values.filterNot { it.isAnySkill }.flatMap { it.options }.toSet()
}

data class AbilityScore(val score: Int, val modifier: Int)

data class SkillValue(val proficiency: Proficiency, val bonus: Int)

/** One per level of the classes with that [die] (10 is d10); [used] are spent in short rests. */
data class HitDice(val die: Int, val count: Int, val used: Int = 0) {
    val remaining: Int get() = count - used
}

data class SavingThrow(val proficiency: Proficiency, val bonus: Int)
