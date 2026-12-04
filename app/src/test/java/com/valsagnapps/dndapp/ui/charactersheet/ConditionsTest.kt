package com.valsagnapps.dndapp.ui.charactersheet

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.data.sampleCharacter
import com.valsagnapps.dndapp.domain.LifeStatus
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Inspiration and exhaustion: the header indicators, the menu, the popup and death by exhaustion. */
@RunWith(AndroidJUnit4::class)
class ConditionsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val tordek = sampleCharacter(name = "Tordek").copy(currentHitPoints = 30)
    private val calls = mutableListOf<String>()
    private val actions = CombatActions(
        onOpenExhaustion = { calls += "open exhaustion" },
        onExhaustionChange = { calls += "exhaustion $it" },
        onInspirationChange = { calls += "inspiration $it" },
        onDismiss = { calls += "dismiss" },
        onStartRevive = { calls += "revive" },
    )

    @Test
    fun `without inspiration nor exhaustion the header shows no indicators`() {
        show(CharacterSheetUiState.Content(tordek))

        composeRule.onAllNodesWithContentDescription(context.getString(R.string.use_inspiration)).assertCountEquals(0)
        composeRule.onAllNodesWithText("Exhaustion", substring = true).assertCountEquals(0)
    }

    @Test
    fun `tapping the star uses the inspiration`() {
        show(CharacterSheetUiState.Content(tordek.copy(inspiration = true)))

        composeRule.onNodeWithContentDescription(context.getString(R.string.use_inspiration)).performClick()

        assertEquals(listOf("inspiration false"), calls)
    }

    @Test
    fun `the moon shows the exhaustion and opens the popup`() {
        show(CharacterSheetUiState.Content(tordek.copy(exhaustion = 2)))

        composeRule.onNodeWithContentDescription(context.getString(R.string.exhaustion_level, 2)).performClick()

        assertEquals(listOf("open exhaustion"), calls)
    }

    @Test
    fun `the menu toggles the inspiration and opens the exhaustion`() {
        show(CharacterSheetUiState.Content(tordek))

        openMenu()
        composeRule.onNodeWithText(context.getString(R.string.inspiration)).performClick()
        openMenu()
        composeRule.onNodeWithText(context.getString(R.string.exhaustion)).performClick()

        assertEquals(listOf("inspiration true", "open exhaustion"), calls)
    }

    @Test
    fun `the popup shows the level and changes it by one`() {
        show(CharacterSheetUiState.Content(tordek.copy(exhaustion = 2), combat = CombatDialog.Exhaustion))

        composeRule.onNode(hasText("2") and hasAnyAncestor(isDialog())).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(context.getString(R.string.exhaustion_more)).performClick()
        composeRule.onNodeWithContentDescription(context.getString(R.string.exhaustion_less)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.done)).performClick()

        assertEquals(listOf("exhaustion 3", "exhaustion 1", "dismiss"), calls)
    }

    @Test
    fun `the popup can't go below 0`() {
        show(CharacterSheetUiState.Content(tordek, combat = CombatDialog.Exhaustion))
        composeRule.onNodeWithContentDescription(context.getString(R.string.exhaustion_less)).assertIsNotEnabled()
    }

    @Test
    fun `the popup can't go above 6`() {
        val dead = tordek.copy(exhaustion = 6, lifeStatus = LifeStatus.DEAD)
        show(CharacterSheetUiState.Content(dead, combat = CombatDialog.Exhaustion))

        composeRule.onNodeWithContentDescription(context.getString(R.string.exhaustion_more)).assertIsNotEnabled()
    }

    @Test
    fun `a character dead of exhaustion goes back by lowering it, without death saves nor reviving`() {
        show(CharacterSheetUiState.Content(tordek.copy(exhaustion = 6, lifeStatus = LifeStatus.DEAD)))

        composeRule.onNodeWithText(context.getString(R.string.died_of_exhaustion_message)).assertIsDisplayed()
        composeRule.onAllNodesWithText(context.getString(R.string.death_saves)).assertCountEquals(0)
        composeRule.onAllNodesWithText(context.getString(R.string.revive)).assertCountEquals(0)
        composeRule.onNodeWithText(context.getString(R.string.exhaustion)).performClick()

        assertEquals(listOf("open exhaustion"), calls)
    }

    private fun openMenu() =
        composeRule.onNodeWithContentDescription(context.getString(R.string.sheet_menu)).performClick()

    private fun show(uiState: CharacterSheetUiState) {
        composeRule.setContent {
            CharacterSheetContent(
                uiState = uiState,
                onRetry = {},
                onSkillProficiencyChange = { _, _ -> },
                combatActions = actions,
            )
        }
    }
}
