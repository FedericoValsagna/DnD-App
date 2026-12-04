package com.valsagnapps.dndapp.ui.charactersheet

import com.valsagnapps.dndapp.domain.CombatAction
import com.valsagnapps.dndapp.domain.DeathSaves

/** Callbacks of the combat actions ([SheetCombat]), grouped as [SheetEditActions]. */
class CombatActions(
    /** Tapping the HP in the header. */
    val onOpenHitPoints: () -> Unit = {},
    val onStartRevive: () -> Unit = {},
    val onInput: (CombatInput) -> Unit = {},
    val onConfirm: () -> Unit = {},
    val onDismiss: () -> Unit = {},
    /** The whole counters after tapping a point. */
    val onDeathSavesChange: (DeathSaves) -> Unit = {},
    /** Tapping a row of Combate. */
    val onOpenAction: (CombatAction) -> Unit = {},
    /** The used uses of a resource (by id) after tapping one of its points. */
    val onResourceUsedChange: (String, Int) -> Unit = { _, _ -> },
    /** From the header menu: the short rest opens its sheet; the long rest applies right away. */
    val onStartShortRest: () -> Unit = {},
    val onLongRest: () -> Unit = {},
    /** Exhaustion and inspiration ([SheetConditions]). */
    val onOpenExhaustion: () -> Unit = {},
    val onExhaustionChange: (Int) -> Unit = {},
    val onInspirationChange: (Boolean) -> Unit = {},
)
