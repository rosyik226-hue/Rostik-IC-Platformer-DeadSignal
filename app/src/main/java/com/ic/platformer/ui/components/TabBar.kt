package com.ic.platformer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ic.platformer.ui.theme.GameColors

/** Строка вкладок (как в терминале: КАРТА, ИНВЕНТАРЬ, ПРОКАЧКА...). Активная вкладка подсвечена. */
@Composable
fun TabBar(titles: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().background(GameColors.Panel)) {
        titles.forEachIndexed { index, title ->
            val active = index == selected
            Text(
                text = title,
                color = if (active) GameColors.Accent else GameColors.TextDim,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                fontFamily = FontFamily.Monospace, fontSize = 13.sp,
                modifier = Modifier
                    .clickable { onSelect(index) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}
