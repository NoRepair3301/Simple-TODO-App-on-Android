package com.apep.todone.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Palette taken from the Figma design (dark first).
val Black = Color(0xFF000000)
val White = Color(0xFFFFFFFF)
val Blue = Color(0xFF205EE5)
val BlueContainer = Color(0xFF1A2A4A)
val BlueOnContainer = Color(0xFF94B4FB)
val GreyLight = Color(0xFFD9D9D9)
val GreySilver = Color(0xFFC2C2C2)
val GreySlate = Color(0xFF646F82)
val GreyDark = Color(0xFF3C3C3C)
val GreyDivider = Color(0xFF2A2A2A)
val SurfaceDark = Color(0xFF141414)
val ErrorRed = Color(0xFFFF3B30)

/** Extra colours that Material 3's colour roles do not cover. */
@Immutable
data class ToDoneColors(
    /** Digital clock / timer digits. */
    val clockDigits: Color,
    /** "Important" star. */
    val star: Color,
    /** Timer / auto-complete icon. */
    val timerIcon: Color,
    /** Auto-delete icon when active. */
    val autoDelete: Color,
    /** Pager indicator dot that is not selected. */
    val indicatorInactive: Color,
    /** Translucent card used for notification-style surfaces. */
    val translucentCard: Color,
    /** Text of a finished task. */
    val doneText: Color,
    /** Secondary hint text. */
    val subtleText: Color,
    /** Break / relax state of the focus timer. */
    val relax: Color,
)

val DarkToDoneColors = ToDoneColors(
    clockDigits = Color(0xFF1E78D6),
    star = Color(0xFFFFEB00),
    timerIcon = Color(0xFF1E90FF),
    autoDelete = Color(0xFFFF2020),
    indicatorInactive = Color(0xFF2D3764),
    translucentCard = GreyLight.copy(alpha = 0.14f),
    doneText = GreyDark,
    subtleText = GreySlate,
    relax = Color(0xFF2ECC71),
)

val LightToDoneColors = ToDoneColors(
    clockDigits = Color(0xFF1565C0),
    star = Color(0xFFF9A825),
    timerIcon = Color(0xFF1E90FF),
    autoDelete = Color(0xFFD32F2F),
    indicatorInactive = Color(0xFFB8C4E6),
    translucentCard = Color(0xFF000000).copy(alpha = 0.06f),
    doneText = Color(0xFFB0B0B0),
    subtleText = GreySlate,
    relax = Color(0xFF1B8E4B),
)
