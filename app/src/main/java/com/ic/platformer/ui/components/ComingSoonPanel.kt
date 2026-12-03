package com.ic.platformer.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ic.platformer.ui.text.Strings
import com.ic.platformer.ui.theme.GameColors

/**
 * Окно-заглушка: показывает, что будет в этом разделе, и пометку «СКОРО».
 * Нужно, чтобы все окна уже были в игре, а наполнялись по шагам плана.
 */
@Composable
fun ComingSoonPanel(title: String, lines: List<String>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(title, color = GameColors.TextMain, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Text(Strings.SOON, color = GameColors.Magenta, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        lines.forEach { line ->
            Text("• $line", color = GameColors.TextDim, fontSize = 13.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 6.dp))
        }
    }
}
