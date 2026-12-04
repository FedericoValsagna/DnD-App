package com.valsagnapps.dndapp.ui.charactersheet

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.valsagnapps.dndapp.data.sampleCharacter
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.MysticArcanum
import com.valsagnapps.dndapp.domain.PactMagic
import com.valsagnapps.dndapp.domain.Recharge
import com.valsagnapps.dndapp.domain.Resource
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.domain.Spellcasting
import com.valsagnapps.dndapp.domain.SpellcastingClass
import com.valsagnapps.dndapp.domain.UsesDisplay
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = PHONE_SCREEN)
class SlotsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    // Sorcerer 5 / Warlock 11.
    private val caster = sampleCharacter(name = "Morwen").copy(
        resources = listOf(Resource("SORCERY_POINTS", "Sorcery Points", 5, 2, Recharge.LONG_REST, UsesDisplay.POOL)),
        spellcasting = Spellcasting(
            classes = listOf(
                SpellcastingClass(CharacterClass.SORCERER, spellSaveDc = 17, spellAttackBonus = 9),
                SpellcastingClass(CharacterClass.WARLOCK, spellSaveDc = 17, spellAttackBonus = 9),
            ),
            slots = listOf(SpellSlots(1, 4, 1), SpellSlots(2, 3, 0), SpellSlots(3, 2, 2)),
            pactMagic = PactMagic(slotLevel = 5, max = 3, used = 1),
            mysticArcanum = listOf(MysticArcanum(6, used = false)),
            recoveryResources = listOf("SORCERY_POINTS"),
        ),
    )

    private val calls = mutableListOf<String>()
    private val slotActions = SlotActions(
        onSpellSlotsUsedChange = { level, used -> calls += "slots $level $used" },
        onPactSlotsUsedChange = { calls += "pact $it" },
        onMysticArcanumUsedChange = { level, used -> calls += "arcanum $level $used" },
    )
    private val combatActions = CombatActions(onResourceUsedChange = { id, used -> calls += "$id $used" })

    @Test
    fun `shows the save dc, the attack, the slots of each level and the pact magic`() {
        show(CharacterSheetUiState.Content(caster))

        composeRule.onNodeWithText("17").assertIsDisplayed()
        composeRule.onNodeWithText("+9").assertIsDisplayed()
        composeRule.onNodeWithText("1ST").assertIsDisplayed()
        composeRule.onNodeWithText("3/4").assertIsDisplayed()
        composeRule.onNodeWithText("0/2").assertIsDisplayed()
        composeRule.onNodeWithText("PACT MAGIC · 5TH").assertIsDisplayed()
        composeRule.onNodeWithText("Spell de 6th").assertIsDisplayed()
        composeRule.onNodeWithText("3/5").assertIsDisplayed()
    }

    @Test
    fun `different save dcs and attacks of each class go one after the other`() {
        val classes = listOf(
            SpellcastingClass(CharacterClass.CLERIC, spellSaveDc = 14, spellAttackBonus = 6),
            SpellcastingClass(CharacterClass.SORCERER, spellSaveDc = 12, spellAttackBonus = 4),
        )
        show(CharacterSheetUiState.Content(caster.copy(spellcasting = caster.spellcasting!!.copy(classes = classes))))

        composeRule.onNodeWithText("14 / 12").assertIsDisplayed()
        composeRule.onNodeWithText("+6 / +4").assertIsDisplayed()
    }

    @Test
    fun `tapping an available dot spends it and a spent one recovers it`() {
        show(CharacterSheetUiState.Content(caster))

        composeRule.onNodeWithContentDescription("1st: slot 1 de 4").performClick()
        composeRule.onNodeWithContentDescription("1st: slot 4 de 4, gastado").performClick()
        composeRule.onNodeWithContentDescription("3rd: slot 2 de 2, gastado").performClick()

        assertEquals(listOf("slots 1 2", "slots 1 0", "slots 3 1"), calls)
    }

    @Test
    fun `pact slots, mystic arcanum and the recovery resource are tapped the same way`() {
        val withPips = caster.copy(
            resources = listOf(
                Resource("ARCANE_RECOVERY", "Arcane Recovery", 1, 0, Recharge.LONG_REST, UsesDisplay.PIPS),
            ),
            spellcasting = caster.spellcasting!!.copy(recoveryResources = listOf("ARCANE_RECOVERY")),
        )
        show(CharacterSheetUiState.Content(withPips))

        composeRule.onNodeWithContentDescription("Pact Magic: slot 1 de 3").performClick()
        composeRule.onNodeWithContentDescription("Spell de 6th: disponible").performClick()
        composeRule.onNodeWithContentDescription("Arcane Recovery: uso 1 de 1").performClick()

        assertEquals(listOf("pact 2", "arcanum 6 true", "ARCANE_RECOVERY 1"), calls)
    }

    @Test
    fun `a warlock alone has no slot grid`() {
        val warlock = caster.copy(spellcasting = caster.spellcasting!!.copy(slots = emptyList()))
        show(CharacterSheetUiState.Content(warlock))

        composeRule.onNodeWithText("SPELL SLOTS").assertDoesNotExist()
        composeRule.onNodeWithText("PACT MAGIC · 5TH").assertIsDisplayed()
    }

    @Test
    fun `the dots can't be tapped while saving`() {
        show(CharacterSheetUiState.Content(caster, isSavingCombat = true))

        composeRule.onNodeWithContentDescription("1st: slot 1 de 4").assertIsNotEnabled()
    }

    @Test
    fun `slots is in the bar only for characters that cast spells`() {
        show(CharacterSheetUiState.Content(sampleCharacter()), initialDestination = SheetDestination.COMBAT)
        composeRule.onNodeWithText("Slots").assertDoesNotExist()
    }

    @Test
    fun `combat shows the save dc and the attack of a caster`() {
        show(CharacterSheetUiState.Content(caster), initialDestination = SheetDestination.COMBAT)

        composeRule.onNodeWithText("Spell DC").assertIsDisplayed()
        composeRule.onNodeWithText("17").assertIsDisplayed()
        composeRule.onNodeWithText("Slots").performClick()
        composeRule.onNodeWithText("1ST").assertIsDisplayed()
    }

    private fun show(uiState: CharacterSheetUiState, initialDestination: SheetDestination = SheetDestination.SLOTS) {
        composeRule.setContent {
            CharacterSheetContent(
                uiState = uiState,
                onRetry = {},
                onSkillProficiencyChange = { _, _ -> },
                combatActions = combatActions,
                slotActions = slotActions,
                initialDestination = initialDestination,
            )
        }
    }
}
