package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.domain.CastingTime
import com.valsagnapps.dndapp.domain.CastingTimeUnit
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellComponent
import com.valsagnapps.dndapp.domain.SpellDetail
import com.valsagnapps.dndapp.domain.SpellSchool
import kotlinx.coroutines.CompletableDeferred

/** The catalog from [spells], with a text per spell. [failWith] and [gate] work as in [FakeCharacterRepository]. */
class FakeSpellRepository(var spells: List<Spell> = sampleSpells) : SpellRepository {
    var failWith: RepositoryError? = null
    var gate: CompletableDeferred<Unit>? = null

    /** Every call, as a readable line: "list", "get FIREBALL". */
    val calls = mutableListOf<String>()

    override suspend fun listSpells(): RepositoryResult<List<Spell>> = respond("list") { spells }

    override suspend fun getSpell(id: String): RepositoryResult<SpellDetail> = respond("get $id") {
        val spell = spells.first { it.id == id }
        SpellDetail(
            spell = spell,
            range = "150 feet",
            components = listOf(SpellComponent.VERBAL, SpellComponent.SOMATIC),
            material = null,
            text = "Text of ${spell.name}.",
            isSrd = spell.id != "HEX",
        )
    }

    private suspend fun <T> respond(call: String, value: () -> T): RepositoryResult<T> {
        calls += call
        gate?.await()
        failWith?.let { return RepositoryResult.Failure(it) }
        return RepositoryResult.Success(value())
    }
}

fun sampleSpell(
    id: String,
    name: String,
    level: Int,
    classes: List<CharacterClass> = listOf(CharacterClass.WIZARD),
    unit: CastingTimeUnit = CastingTimeUnit.ACTION,
    concentration: Boolean = false,
    ritual: Boolean = false,
) = Spell(
    id = id,
    name = name,
    level = level,
    school = SpellSchool.EVOCATION,
    classes = classes,
    castingTime = CastingTime(1, unit),
    duration = "Instantaneous",
    concentration = concentration,
    ritual = ritual,
)

val sampleSpells = listOf(
    sampleSpell("FIRE_BOLT", "Fire Bolt", 0, listOf(CharacterClass.SORCERER, CharacterClass.WIZARD)),
    sampleSpell("BLESS", "Bless", 1, listOf(CharacterClass.CLERIC, CharacterClass.PALADIN), concentration = true),
    sampleSpell("HEX", "Hex", 1, listOf(CharacterClass.WARLOCK), CastingTimeUnit.BONUS_ACTION, concentration = true),
    sampleSpell("FIREBALL", "Fireball", 3, listOf(CharacterClass.SORCERER, CharacterClass.WIZARD)),
)
