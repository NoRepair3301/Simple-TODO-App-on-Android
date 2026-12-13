package com.apep.todone.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),   // checkboxes
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),      // notification-style cards
    large = RoundedCornerShape(30.dp),       // pill buttons
    extraLarge = RoundedCornerShape(30.dp),
)
