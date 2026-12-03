package com.ic.platformer.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ic.platformer.ui.theme.GameColors

/** Кнопка внутри всплывающей панели (пауза, итог уровня). */
@Composable
fun PanelButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GameColors.ButtonFill, contentColor = GameColors.TextMain),
        modifier = Modifier.width(260.dp).padding(vertical = 2.dp),
    ) { Text(text, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold) }
}
