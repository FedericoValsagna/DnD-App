package com.valsagnapps.dndapp.ui.charactersheet

import com.valsagnapps.dndapp.data.sampleCharacter
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.Spellcasting
import com.valsagnapps.dndapp.domain.SpellcastingClass
import org.junit.Assert.assertEquals
import org.junit.Test

class SheetDestinationTest {

    @Test
    fun `a caster has Spells and Slots, in the order of the bar`() {
        val caster = sampleCharacter().copy(
            spellcasting = Spellcasting(classes = listOf(SpellcastingClass(CharacterClass.WIZARD, 13, 5))),
        )

        assertEquals(
            listOf(
                SheetDestination.COMBAT,
                SheetDestination.SPELLS,
                SheetDestination.SLOTS,
                SheetDestination.SKILLS,
                SheetDestination.CHARACTER,
            ),
            SheetDestination.visibleFor(caster),
        )
    }

    @Test
    fun `without spellcasting there are no Spells or Slots`() {
        assertEquals(
            listOf(SheetDestination.COMBAT, SheetDestination.SKILLS, SheetDestination.CHARACTER),
            SheetDestination.visibleFor(sampleCharacter()),
        )
    }
}
