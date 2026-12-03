package com.ic.platformer.ui.text

/**
 * Все тексты интерфейса
 * Константы это обычный текст, функции подставляют числа и названия.
 */
object Strings {
    const val APP_TITLE = "DEAD SIGNAL"
    const val APP_SUBTITLE = "IC Platformer"
    const val MENU_TAGLINE = "заражённый сигнал, баги и коммиты"
    const val MENU_HINT = "Кнопки: ◀ ▶ бег, ⬆ прыжок (держи у цепей: лезть), ⬇ вниз. Клавиатура: A D или стрелки, W или пробел прыжок, S вниз, J K Z удар, Esc пауза"

    const val HERO_BOY = "ЭЙЕ"
    const val HERO_BOY_WEAPON = "геральт"
    const val HERO_GIRL = "АЙВА"
    const val HERO_GIRL_WEAPON = "леголас"

    fun levelOpen(number: Int, name: String, stars: String) = "$number · $name   $stars"
    fun levelLocked(number: Int, name: String) = "$number · $name   (закрыт)"
    fun levelError(message: String) = "Ошибка в уровне: $message"

    const val PAUSE_TITLE = "ПАУЗА"
    const val WON_TITLE = "УРОВЕНЬ ПРОЙДЕН"
    const val DEAD_TITLE = "ВЫ ПОГИБЛИ"
    fun statsWon(commits: Int, total: Int, score: Int, seconds: Int) = "Коммиты $commits из $total\nОчки $score\nВремя $seconds с"
    fun statsDead(commits: Int, total: Int, score: Int) = "Коммиты $commits из $total\nОчки $score"

    const val BTN_RESUME = "Продолжить"
    const val BTN_RETRY = "Ещё раз"
    const val BTN_NEXT = "Дальше"
    const val BTN_MENU = "В меню"
    const val BTN_BACK = "Назад"
    const val BTN_RESULTS = "Результаты"
    const val BTN_TERMINAL = "ТЕРМИНАЛ"
    const val BTN_SPEEDRUN = "СПИДРАН"
    const val BTN_DEV_LAB = "DEV LAB (скрыто)"

    const val DESC_LEFT = "Влево"
    const val DESC_RIGHT = "Вправо"
    const val DESC_JUMP = "Прыжок"
    const val DESC_ATTACK = "Удар"
    const val DESC_PAUSE = "Пауза"
    const val DESC_DOWN = "Вниз"

    const val RESULTS_TITLE = "РЕЗУЛЬТАТЫ ИГР"
    const val RESULTS_LOCAL = "Лучшие результаты на этом телефоне"
    fun resultsRow(number: Int, name: String, stars: String, score: Int) = "$number · $name   $stars   очки $score"
    fun resultsNotPlayed(number: Int, name: String) = "$number · $name   ещё не пройден"

    const val SERVER_TITLE = "Результаты с сервера"
    const val SERVER_NAME_LABEL = "Имя игрока"
    const val BTN_REFRESH = "Обновить"
    const val SERVER_LOADING = "Загрузка…"
    const val SERVER_EMPTY = "На сервере для этого имени результатов нет"
    fun serverError(message: String) = "Не удалось загрузить: $message"
    fun serverRow(index: Int, result: String, date: String?) =
        "$index. очки $result" + (if (date != null) " · $date" else "")

    const val HISTORY_TITLE = "История попыток"
    const val HISTORY_EMPTY = "Попыток ещё нет: пройдите уровень"
    fun runRow(levelName: String, hero: String, won: Boolean, time: String, score: Int, damage: Int) =
        "$levelName · $hero · ${if (won) "победа" else "поражение"} · $time · очки $score · урон $damage"
    fun levelSummary(number: Int, name: String, bestTime: String, attempts: Int, wins: Int, deaths: Int, damage: Int) =
        "$number · $name   лучшее $bestTime   попыток $attempts (побед $wins, смертей $deaths)   урон всего $damage"
    const val NO_BEST_TIME = "нет"
    const val SPEEDRUN_SOON = "Скоро: сплиты по чекпоинтам, использованные способности, рекорды друзей и сервера"

    const val SOON = "СКОРО"
    const val TERMINAL_TITLE = "ТЕРМИНАЛ"
    const val SPEEDRUN_TITLE = "СПИДРАН"
    const val DEV_LAB_TITLE = "DEV LAB: DEBUG DIMENSION"
}
