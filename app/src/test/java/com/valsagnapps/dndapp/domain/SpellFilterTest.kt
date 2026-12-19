package com.valsagnapps.dndapp.domain

import com.valsagnapps.dndapp.data.sampleSpells
import org.junit.Assert.assertEquals
import org.junit.Test

class SpellFilterTest {

    private fun names(filter: SpellFilter) = filter.apply(sampleSpells).map { it.name }

    @Test
    fun `without filters shows every spell in order`() {
        assertEquals(listOf("Fire Bolt", "Bless", "Hex", "Fireball"), names(SpellFilter()))
    }

    @Test
    fun `filters by class`() {
        assertEquals(listOf("Fire Bolt", "Fireball"), names(SpellFilter(characterClass = CharacterClass.WIZARD)))
    }

    @Test
    fun `filters by several levels`() {
        assertEquals(listOf("Fire Bolt", "Fireball"), names(SpellFilter(levels = setOf(0, 3))))
    }

    @Test
    fun `searches by a piece of the name, ignoring case and spaces around`() {
        assertEquals(listOf("Fire Bolt", "Fireball"), names(SpellFilter(query = " FIRE ")))
    }

    @Test
    fun `combines the filters`() {
        val filter = SpellFilter(characterClass = CharacterClass.WIZARD, levels = setOf(3), query = "ball")

        assertEquals(listOf("Fireball"), names(filter))
    }
}
