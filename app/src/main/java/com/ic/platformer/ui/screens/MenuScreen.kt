package com.ic.platformer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ic.platformer.R
import com.ic.platformer.data.LevelRepository
import com.ic.platformer.data.ScoreStorage
import com.ic.platformer.logic.HeroKind
import com.ic.platformer.ui.components.HeroCard
import com.ic.platformer.ui.components.MenuButton
import com.ic.platformer.ui.text.Strings
import com.ic.platformer.ui.theme.GameColors

@Composable
fun MenuScreen(
    onPlay: (levelIndex: Int, hero: HeroKind) -> Unit,
    onResults: () -> Unit,
    onTerminal: () -> Unit,
    onSpeedrun: () -> Unit,
    onDevLab: () -> Unit,
) {
    val context = LocalContext.current
    val storage = remember { ScoreStorage(context) }
    // Если файл уровня с ошибкой, меню всё равно откроется (список будет пустым)
    val levels = remember { runCatching { LevelRepository.loadAll(context) }.getOrDefault(emptyList()) }
    var hero by remember { mutableStateOf(HeroKind.fromName(storage.hero)) }
    var titleTaps by remember { mutableStateOf(0) }
    val unlocked = storage.unlockedLevels()

    Row(
        modifier = Modifier.fillMaxSize().background(GameColors.MenuBackground).padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Левая половина: название и выбор героя
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = Strings.APP_TITLE,
                color = GameColors.Acid, fontSize = 32.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace,
                modifier = Modifier.clickable { titleTaps++ },
            )
            Text(Strings.APP_SUBTITLE, color = GameColors.Magenta, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            Text(Strings.MENU_TAGLINE, color = GameColors.Accent, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(12.dp))
            Row {
                HeroCard(
                    sheet = ImageBitmap.imageResource(R.drawable.boy_idle),
                    name = Strings.HERO_BOY, weapon = Strings.HERO_BOY_WEAPON,
                    selected = hero == HeroKind.BOY,
                    onClick = { hero = HeroKind.BOY; storage.hero = HeroKind.BOY.prefix },
                )
                Spacer(Modifier.width(12.dp))
                HeroCard(
                    sheet = ImageBitmap.imageResource(R.drawable.girl_idle),
                    name = Strings.HERO_GIRL, weapon = Strings.HERO_GIRL_WEAPON,
                    selected = hero == HeroKind.GIRL,
                    onClick = { hero = HeroKind.GIRL; storage.hero = HeroKind.GIRL.prefix },
                )
            }
        }

        // Правая половина: уровни и разделы. Прокручивается, чтобы все кнопки были доступны на низких экранах
        Column(
            modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            levels.forEachIndexed { index, level ->
                val locked = index + 1 > unlocked
                val stars = storage.bestStars(index + 1)
                val label = if (locked) Strings.levelLocked(index + 1, level.name)
                else Strings.levelOpen(index + 1, level.name, "★".repeat(stars) + "☆".repeat(3 - stars))
                MenuButton(text = label, enabled = !locked, onClick = { onPlay(index, hero) })
            }
            MenuButton(text = Strings.BTN_TERMINAL, onClick = onTerminal)
            MenuButton(text = Strings.BTN_SPEEDRUN, onClick = onSpeedrun)
            MenuButton(text = Strings.BTN_RESULTS, onClick = onResults)
            if (titleTaps >= 5) MenuButton(text = Strings.BTN_DEV_LAB, onClick = onDevLab)
            Text(
                text = Strings.MENU_HINT,
                color = GameColors.TextDim, fontSize = 10.sp, fontFamily = FontFamily.Monospace,
                modifier = Modifier.width(300.dp).padding(top = 8.dp),
            )
        }
    }
}
