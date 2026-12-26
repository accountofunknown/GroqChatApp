package com.example.groqchat

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Strict LPU Precision shape split:
 * - Tappable actions (buttons, pills, chips) use LpuPillShape (9999dp / CircleShape).
 * - Content containers (cards, code blocks, composer) use 10dp rectangles.
 * - Inline badges and segmented sub-controls use 5dp.
 */
val LpuPillShape = CircleShape
val LpuBadgeShape = RoundedCornerShape(5.dp)
val LpuCardShape = RoundedCornerShape(10.dp)
val LpuSheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

val LpuShapes = Shapes(
    extraSmall = RoundedCornerShape(5.dp),
    small = RoundedCornerShape(5.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)
