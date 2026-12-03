package com.ic.platformer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ic.platformer.ui.theme.GameColors

/** Карточка героя с анимацией из спрайт-листа. Выбранная карточка получает цветную рамку. */
@Composable
fun HeroCard(sheet: ImageBitmap, name: String, weapon: String, selected: Boolean, onClick: () -> Unit) {
    val borderColor = if (selected) GameColors.Accent else GameColors.PanelBorder
    Column(
        modifier = Modifier
            .border(if (selected) 3.dp else 2.dp, borderColor, RoundedCornerShape(6.dp))
            .background(GameColors.Panel, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Лист idle: 5 колонок × 5 строк, 25 кадров
        GridSpriteAnimation(
            spriteSheet = sheet, columns = 5, rows = 5, totalFrames = 25,
            frameDurationMillis = 80, isPixelArt = true,
            modifier = Modifier.size(width = 66.dp, height = 140.dp),
        )
        Text(name, color = GameColors.TextMain, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Text(weapon, color = GameColors.TextDim, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
    }
}
