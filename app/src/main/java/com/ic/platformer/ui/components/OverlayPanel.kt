package com.ic.platformer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ic.platformer.ui.theme.GameColors

/** Затемнение с панелью по центру. Нажатия не проходят к игре под ним (clickable перехватывает их). */
@Composable
fun OverlayPanel(title: String, stars: String, stats: String, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(GameColors.Dim).clickable(enabled = true, onClick = { }),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .width(320.dp)
                .background(GameColors.Panel, RoundedCornerShape(6.dp))
                .border(2.dp, GameColors.PanelBorder, RoundedCornerShape(6.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, color = GameColors.TextMain, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            if (stars.isNotEmpty()) Text(stars, color = GameColors.Gold, fontSize = 28.sp)
            if (stats.isNotEmpty()) Text(
                stats, color = GameColors.TextDim, fontSize = 14.sp, fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp),
            )
            content()
        }
    }
}
