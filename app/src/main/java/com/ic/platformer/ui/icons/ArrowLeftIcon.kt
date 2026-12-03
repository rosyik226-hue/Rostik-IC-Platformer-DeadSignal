package com.ic.platformer.ui.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun ArrowLeftIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    PolygonIcon(polygons = SHAPES, modifier = modifier, color = color)
}

private val SHAPES = listOf(
        listOf(15.5f to 4f, 7.5f to 12f, 15.5f to 20f, 18f to 17.5f, 12.5f to 12f, 18f to 6.5f),
)
