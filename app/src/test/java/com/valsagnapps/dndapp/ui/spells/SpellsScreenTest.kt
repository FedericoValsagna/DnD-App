package com.valsagnapps.dndapp.ui.spells

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.data.RepositoryError
import com.valsagnapps.dndapp.data.sampleSpells
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.SpellComponent
import com.valsagnapps.dndapp.domain.SpellDetail
import com.valsagnapps.dndapp.domain.SpellFilter
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.ui.charactersheet.PHONE_SCREEN
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = PHONE_SCREEN)
class SpellsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val calls = mutableListOf<String>()
    private val actions = SpellsActions(
        onLoad = { calls += "load" },
        onClassChange = { calls += "class $it" },
        onLevelToggle = { calls += "level $it" },
        onSearchOpen = { calls += "search" },
        onQueryChange = { calls += "query $it" },
        onSearchClose = { calls += "close search" },
        onOpenSpell = { calls += "open ${it.id}" },
    )
    private val loaded = SpellsUiState(catalog = SpellCatalogState.Loaded(sampleSpells))

    private fun setContent(state: SpellsUiState, slots: List<SpellSlots> = emptyList()) {
        composeRule.setContent { SpellsScreen(state, slots, actions) }
    }

    @Test
    fun `loads the catalog when shown`() {
        setContent(SpellsUiState())

        assertEquals(listOf("load"), calls)
    }

    @Test
    fun `groups the spells by level with their tags and the slots left`() {
        setContent(loaded, slots = listOf(SpellSlots(level = 1, max = 4, used = 1)))

        composeRule.onNodeWithText("CANTRIPS").assertIsDisplayed()
        composeRule.onNodeWithText("1ST").assertIsDisplayed()
        composeRule.onNodeWithText("3RD").assertIsDisplayed()
        composeRule.onNodeWithText("Hex").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.spell_tag_bonus_action)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(context.getString(R.string.spell_level_slots, 3, 4))
            .assertIsDisplayed()
    }

    @Test
    fun `tapping a spell opens it`() {
        setContent(loaded)

        composeRule.onNodeWithText("Fireball").performClick()

        assertEquals(listOf("load", "open FIREBALL"), calls)
    }

    @Test
    fun `the class menu filters by one class`() {
        setContent(loaded)

        composeRule.onNodeWithText(context.getString(R.string.spell_filter_class)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.class_wizard)).performClick()

        assertEquals("class ${CharacterClass.WIZARD}", calls.last())
    }

    @Test
    fun `the chips show the chosen class and a run of levels`() {
        setContent(loaded.copy(filter = SpellFilter(CharacterClass.CLERIC, levels = setOf(1, 2, 3))))

        composeRule.onNodeWithText(context.getString(R.string.class_cleric)).assertIsDisplayed()
        composeRule.onNodeWithText("1st–3rd").assertIsDisplayed()
    }

    @Test
    fun `the level menu toggles levels`() {
        setContent(loaded)

        composeRule.onNodeWithText(context.getString(R.string.spell_filter_level)).performClick()
        composeRule.onNodeWithText("2nd").performClick()

        assertEquals("level 2", calls.last())
    }

    @Test
    fun `searches by name and closes the search`() {
        setContent(loaded.copy(isSearching = true))

        composeRule.onNodeWithText(context.getString(R.string.spell_search)).performTextInput("fire")
        composeRule.onNodeWithContentDescription(context.getString(R.string.spell_search_close)).performClick()

        assertEquals(listOf("load", "query fire", "close search"), calls)
    }

    @Test
    fun `says when nothing matches`() {
        setContent(loaded.copy(filter = SpellFilter(query = "zzz")))

        composeRule.onNodeWithText(context.getString(R.string.spell_list_empty)).assertIsDisplayed()
    }

    @Test
    fun `shows the error with a retry`() {
        setContent(SpellsUiState(catalog = SpellCatalogState.Error(RepositoryError.Network)))

        composeRule.onNodeWithText(context.getString(R.string.retry)).performClick()

        assertEquals(listOf("load", "load"), calls)
    }

    @Test
    fun `the sheet shows the spell's detail`() {
        val fireball = sampleSpells.last()
        val detail = SpellDetail(
            spell = fireball,
            range = "150 feet",
            components = listOf(SpellComponent.VERBAL, SpellComponent.SOMATIC, SpellComponent.MATERIAL),
            material = "A tiny ball of bat guano and sulfur.",
            text = "A bright streak flashes.",
            isSrd = true,
        )
        setContent(loaded.copy(sheet = SpellSheetState(fireball, detail)))

        composeRule.onNodeWithText("3rd level · Evocation · Sorcerer, Wizard").assertIsDisplayed()
        composeRule.onNodeWithText("1 action").assertIsDisplayed()
        composeRule.onNodeWithText("150 feet").assertIsDisplayed()
        composeRule.onNodeWithText("V, S, M").assertIsDisplayed()
        composeRule.onNodeWithText("M: A tiny ball of bat guano and sulfur.").assertIsDisplayed()
        composeRule.onNodeWithText("A bright streak flashes.").assertIsDisplayed()
    }

    @Test
    fun `the sheet of a spell outside the SRD says it's a summary`() {
        val hex = sampleSpells.first { it.id == "HEX" }
        val detail = SpellDetail(hex, "90 feet", listOf(SpellComponent.VERBAL), null, "Curse a creature.", false)
        setContent(loaded.copy(sheet = SpellSheetState(hex, detail)))

        composeRule.onNodeWithText(context.getString(R.string.spell_own_summary)).assertIsDisplayed()
    }

    @Test
    fun `the sheet retries a failed text`() {
        val hex = sampleSpells.first { it.id == "HEX" }
        setContent(loaded.copy(sheet = SpellSheetState(hex, error = RepositoryError.Network)))

        composeRule.onNodeWithText(context.getString(R.string.retry)).performClick()

        assertEquals("open HEX", calls.last())
    }
}
