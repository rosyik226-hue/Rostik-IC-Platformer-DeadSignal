package com.ic.platformer.ui.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun JumpIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    PolygonIcon(polygons = SHAPES, modifier = modifier, color = color)
}

private val SHAPES = listOf(
        listOf(12f to 3f, 4.5f to 10.5f, 7f to 13f, 12f to 8f, 17f to 13f, 19.5f to 10.5f),
        listOf(12f to 11f, 4.5f to 18.5f, 7f to 21f, 12f to 16f, 17f to 21f, 19.5f to 18.5f),
)
