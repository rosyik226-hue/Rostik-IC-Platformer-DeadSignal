package com.ic.platformer.data

data class RunRecord(
    val id: Long,
    val levelIndex: Int,        // номер уровня с нуля
    val hero: String,           // "boy" или "girl"
    val won: Boolean,
    val timeMs: Long,           // время попытки в миллисекундах
    val score: Int,
    val commits: Int,
    val commitsTotal: Int,
    val damageTaken: Int,       // сколько раз герой получил урон
    val hpLeft: Int,
    val createdAt: Long,        // время записи (мс от 1970 года)
)
