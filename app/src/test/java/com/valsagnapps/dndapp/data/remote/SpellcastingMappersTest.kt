package com.valsagnapps.dndapp.data.remote

import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.MysticArcanum
import com.valsagnapps.dndapp.domain.PactMagic
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.domain.Spellcasting
import com.valsagnapps.dndapp.domain.SpellcastingClass
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpellcastingMappersTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun character(fields: String) = json.decodeFromString<CharacterDto>(
        """{"id":"1","name":"Morwen","level":16,"proficiencyBonus":5,"abilities":{}$fields}""",
    ).toDomain()

    @Test
    fun `maps the spellcasting the server sends`() {
        val character = character(
            """
                ,"spellcasting":{
                  "classes":[{"class":"SORCERER","ability":"CHARISMA","spellSaveDc":17,"spellAttackBonus":9},
                             {"class":"ARTIFICER","ability":"INTELLIGENCE","spellSaveDc":13,"spellAttackBonus":5}],
                  "slots":[{"level":1,"max":4,"used":1},{"level":2,"max":3,"used":0}],
                  "pactMagic":{"slotLevel":5,"max":3,"used":2},
                  "mysticArcanum":[{"level":6,"used":true}],
                  "recoveryResources":["SORCERY_POINTS"]}
            """,
        )

        assertEquals(
            Spellcasting(
                classes = listOf(
                    SpellcastingClass(CharacterClass.SORCERER, spellSaveDc = 17, spellAttackBonus = 9),
                    SpellcastingClass(null, spellSaveDc = 13, spellAttackBonus = 5),
                ),
                slots = listOf(SpellSlots(1, 4, 1), SpellSlots(2, 3, 0)),
                pactMagic = PactMagic(slotLevel = 5, max = 3, used = 2),
                mysticArcanum = listOf(MysticArcanum(6, used = true)),
                recoveryResources = listOf("SORCERY_POINTS"),
            ),
            character.spellcasting,
        )
        assertEquals(3, character.spellcasting!!.slots.first().remaining)
        assertEquals(1, character.spellcasting!!.pactMagic!!.remaining)
    }

    @Test
    fun `no spellcasting, null or missing, is null`() {
        assertNull(character(""","spellcasting":null""").spellcasting)
        assertNull(character("").spellcasting)
    }
}
