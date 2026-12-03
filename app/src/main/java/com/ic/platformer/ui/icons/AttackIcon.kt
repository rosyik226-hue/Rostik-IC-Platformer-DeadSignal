package com.ic.platformer.ui.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun AttackIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    PolygonIcon(polygons = SHAPES, modifier = modifier, color = color)
}

private val SHAPES = listOf(
        listOf(21f to 3f, 21f to 8f, 11f to 18f, 8f to 15f, 18f to 5f, 19.5f to 3f),
        listOf(6.5f to 14f, 10f to 17.5f, 8.5f to 19f, 5f to 15.5f),
        listOf(5.5f to 19f, 4f to 20.5f, 3.5f to 20f, 5f to 18.5f),
        listOf(3f to 21f, 5.5f to 19.5f, 4.5f to 18.5f),
)
