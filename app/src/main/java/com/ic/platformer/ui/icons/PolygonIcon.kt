package com.ic.platformer.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

@Composable
fun PolygonIcon(polygons: List<List<Pair<Float, Float>>>, modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier) {
        for (points in polygons) {
            val path = Path()
            points.forEachIndexed { index, (x, y) ->
                val px = x / 24f * size.width
                val py = y / 24f * size.height
                if (index == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color)
        }
    }
}
