package com.valsagnapps.dndapp.data.remote

import com.valsagnapps.dndapp.domain.CastingTime
import com.valsagnapps.dndapp.domain.CastingTimeUnit
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.SpellComponent
import com.valsagnapps.dndapp.domain.SpellSchool
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpellMappersTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `reads an entry of the list as the server sends it`() {
        val dto = json.decodeFromString<List<SpellSummaryDto>>(
            """
            [{ "id": "HEX", "name": "Hex", "level": 1, "school": "ENCHANTMENT", "classes": ["WARLOCK"],
               "castingTime": { "amount": 1, "unit": "BONUS_ACTION" }, "duration": "Up to 1 hour",
               "concentration": true, "ritual": false, "source": "PHB" }]
            """,
        ).single()

        val spell = dto.toDomain()

        assertEquals("Hex", spell.name)
        assertEquals(SpellSchool.ENCHANTMENT, spell.school)
        assertEquals(listOf(CharacterClass.WARLOCK), spell.classes)
        assertEquals(CastingTime(1, CastingTimeUnit.BONUS_ACTION), spell.castingTime)
        assertTrue(spell.concentration)
    }

    @Test
    fun `reads the detail with the SRD text`() {
        val detail = json.decodeFromString<SpellDto>(
            """
            { "id": "FIREBALL", "name": "Fireball", "level": 3, "school": "EVOCATION",
              "classes": ["SORCERER", "WIZARD"], "castingTime": { "amount": 1, "unit": "ACTION" },
              "range": "150 feet", "components": ["VERBAL", "SOMATIC", "MATERIAL"],
              "material": "A tiny ball of bat guano and sulfur.", "duration": "Instantaneous",
              "concentration": false, "ritual": false, "srdText": "A bright streak...", "summary": null,
              "source": "PHB" }
            """,
        ).toDomain()

        assertEquals("150 feet", detail.range)
        assertEquals(listOf(SpellComponent.VERBAL, SpellComponent.SOMATIC, SpellComponent.MATERIAL), detail.components)
        assertEquals("A tiny ball of bat guano and sulfur.", detail.material)
        assertEquals("A bright streak...", detail.text)
        assertTrue(detail.isSrd)
    }

    @Test
    fun `a spell outside the SRD shows its summary`() {
        val detail = SpellDto(
            id = "HEX",
            name = "Hex",
            level = 1,
            school = "ENCHANTMENT",
            classes = listOf("WARLOCK"),
            castingTime = CastingTimeDto(1, "BONUS_ACTION"),
            range = "90 feet",
            components = listOf("VERBAL"),
            duration = "Up to 1 hour",
            summary = "Curse a creature.",
        ).toDomain()

        assertEquals("Curse a creature.", detail.text)
        assertFalse(detail.isSrd)
    }

    @Test
    fun `ignores values it doesn't know`() {
        val spell = SpellSummaryDto(
            id = "X",
            name = "X",
            level = 1,
            school = "CHRONURGY",
            classes = listOf("ARTIFICER", "WIZARD"),
            castingTime = CastingTimeDto(1, "DAY"),
            duration = "1 day",
        ).toDomain()

        assertNull(spell.school)
        assertEquals(listOf(CharacterClass.WIZARD), spell.classes)
        assertNull(spell.castingTime.unit)
    }
}
