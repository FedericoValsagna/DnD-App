package com.valsagnapps.dndapp.ui.charactersheet

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.valsagnapps.dndapp.domain.Ability
import com.valsagnapps.dndapp.domain.AbilityScore
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.ClassLevel
import com.valsagnapps.dndapp.domain.MysticArcanum
import com.valsagnapps.dndapp.domain.PactMagic
import com.valsagnapps.dndapp.domain.Recharge
import com.valsagnapps.dndapp.domain.Resource
import com.valsagnapps.dndapp.domain.SpellSlots
import com.valsagnapps.dndapp.domain.Spellcasting
import com.valsagnapps.dndapp.domain.SpellcastingClass
import com.valsagnapps.dndapp.domain.UsesDisplay
import com.valsagnapps.dndapp.ui.theme.DnDAppTheme

private val wizard = Character(
    id = "1",
    name = "Brenna",
    level = 17,
    proficiencyBonus = 6,
    abilities = Ability.entries.associateWith { AbilityScore(score = 10, modifier = 0) },
    classes = listOf(ClassLevel(CharacterClass.WIZARD, 17)),
    maxHitPoints = 104,
    currentHitPoints = 98,
    resources = listOf(Resource("ARCANE_RECOVERY", "Arcane Recovery", 1, 0, Recharge.LONG_REST, UsesDisplay.PIPS)),
    spellcasting = Spellcasting(
        classes = listOf(SpellcastingClass(CharacterClass.WIZARD, spellSaveDc = 18, spellAttackBonus = 10)),
        slots = listOf(4 to 1, 3 to 0, 3 to 2, 3 to 0, 2 to 1, 1 to 0, 1 to 1, 1 to 0, 1 to 0)
            .mapIndexed { index, (max, used) -> SpellSlots(index + 1, max, used) },
        recoveryResources = listOf("ARCANE_RECOVERY"),
    ),
)

private val warlock = wizard.copy(
    name = "Morwen",
    level = 13,
    classes = listOf(ClassLevel(CharacterClass.WARLOCK, 13)),
    resources = emptyList(),
    spellcasting = Spellcasting(
        classes = listOf(SpellcastingClass(CharacterClass.WARLOCK, spellSaveDc = 17, spellAttackBonus = 9)),
        pactMagic = PactMagic(slotLevel = 5, max = 3, used = 1),
        mysticArcanum = listOf(MysticArcanum(6, used = false), MysticArcanum(7, used = true)),
    ),
)

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun SlotsScreenPreview() {
    DnDAppTheme {
        CharacterSheetContent(
            uiState = CharacterSheetUiState.Content(wizard),
            onRetry = {},
            onSkillProficiencyChange = { _, _ -> },
            initialDestination = SheetDestination.SLOTS,
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun SlotsScreenWarlockPreview() {
    DnDAppTheme {
        CharacterSheetContent(
            uiState = CharacterSheetUiState.Content(warlock),
            onRetry = {},
            onSkillProficiencyChange = { _, _ -> },
            initialDestination = SheetDestination.SLOTS,
        )
    }
}
