package com.valsagnapps.dndapp.ui.charactersheet

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.valsagnapps.dndapp.R
import com.valsagnapps.dndapp.domain.Character

/**
 * The sheet's screens, in the bottom bar: combat on the left, out of combat on the right (five at most). Spells
 * and Slots show only for characters that cast spells ([visibleFor]).
 */
enum class SheetDestination(@param:StringRes val labelRes: Int, @param:DrawableRes val iconRes: Int) {
    COMBAT(R.string.combat, R.drawable.ic_combat),
    SPELLS(R.string.spells, R.drawable.ic_spells),
    SLOTS(R.string.slots, R.drawable.ic_slots),
    SKILLS(R.string.skills, R.drawable.ic_search),
    CHARACTER(R.string.character, R.drawable.ic_person),
    ;

    companion object {
        /** The destinations of [character]'s bar: without spellcasting, no Spells or Slots. */
        fun visibleFor(character: Character): List<SheetDestination> =
            entries.filter { (it != SPELLS && it != SLOTS) || character.spellcasting != null }
    }
}

@Composable
internal fun SheetBottomNav(
    destinations: List<SheetDestination>,
    selected: SheetDestination,
    onSelect: (SheetDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ShortNavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
            destinations.forEach { destination ->
                ShortNavigationBarItem(
                    selected = destination == selected,
                    onClick = { onSelect(destination) },
                    icon = { Icon(painterResource(destination.iconRes), contentDescription = null) },
                    label = { Text(stringResource(destination.labelRes)) },
                    colors = ShortNavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        selectedIndicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}
