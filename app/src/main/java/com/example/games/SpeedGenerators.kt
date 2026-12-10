package com.example.games

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class SpeedKind { ARROWS, FLASH, MATCH }

data class SpeedQuestion(
    val kind: SpeedKind,
    val symbols: List<String>,
    val previous: String?,
    val dots: List<Pair<Float, Float>>,
    val flashMs: Long,
    val options: List<String>,
    val answerIndex: Int,
    val timeMs: Long,
)

private fun speedTier(sk: Double): Int = when {
    sk < 4 -> 1
    sk < 8 -> 2
    else -> 3
}

object ArrowGenerator {
    private val all = listOf("←", "→", "↑", "↓")
    private val horizontal = listOf("←", "→")

    fun generate(sk: Double): SpeedQuestion {
        val tier = speedTier(sk)
        val middle: String
        val symbols: List<String>
        when (tier) {
            1 -> {
                middle = GameUtil.pick(horizontal)
                symbols = List(5) { middle }
            }
            2 -> {
                middle = GameUtil.pick(horizontal)
                val opposite = horizontal.first { it != middle }
                val flanker = if (GameUtil.rnd(0, 1) == 0) middle else opposite
                symbols = List(5) { i -> if (i == 2) middle else flanker }
            }
            else -> {
                middle = GameUtil.pick(all)
                val flankers = all.filter { it != middle }
                symbols = List(7) { i -> if (i == 3) middle else GameUtil.pick(flankers) }
            }
        }
        return SpeedQuestion(
            kind = SpeedKind.ARROWS,
            symbols = symbols,
            previous = null,
            dots = emptyList(),
            flashMs = 0L,
            options = all,
            answerIndex = all.indexOf(middle),
            timeMs = max(1000L, (3200 - sk * 160).toLong()),
        )
    }
}

object FlashGenerator {
    private fun distance(a: Pair<Float, Float>, b: Pair<Float, Float>): Double {
        val dx = (a.first - b.first).toDouble()
        val dy = (a.second - b.second).toDouble()
        return sqrt(dx * dx + dy * dy)
    }

    private fun dots(count: Int): List<Pair<Float, Float>> {
        // A shuffled lattice with 0.02 steps: every accepted pair is at least 0.125 apart.
        val lattice = buildList {
            for (x in 4..46) for (y in 4..46) add(x / 50f to y / 50f)
        }
        repeat(30) {
            val picked = mutableListOf<Pair<Float, Float>>()
            for (p in GameUtil.shuffle(lattice)) {
                if (picked.all { distance(it, p) >= 0.125 }) picked.add(p)
                if (picked.size == count) return picked
            }
        }
        // Guaranteed fallback: 4 x 3 grid inside the same range.
        val grid = mutableListOf<Pair<Float, Float>>()
        for (x in listOf(0.08f, 0.36f, 0.64f, 0.92f)) {
            for (y in listOf(0.08f, 0.5f, 0.92f)) grid.add(x to y)
        }
        return GameUtil.shuffle(grid).take(count)
    }

    fun generate(sk: Double): SpeedQuestion {
        val count = when (speedTier(sk)) {
            1 -> GameUtil.rnd(3, 5)
            2 -> GameUtil.rnd(5, 8)
            else -> GameUtil.rnd(7, 12)
        }
        val answer = count.toString()
        val near = (max(1, count - 3)..(count + 3)).filter { it != count }
        val options = GameUtil.shuffle(GameUtil.shuffle(near).take(3).map { it.toString() } + answer)
        return SpeedQuestion(
            kind = SpeedKind.FLASH,
            symbols = emptyList(),
            previous = null,
            dots = dots(count),
            flashMs = max(350L, (1300 - sk * 70).toLong()),
            options = options,
            answerIndex = options.indexOf(answer),
            timeMs = 4000L,
        )
    }
}

object SpeedMatchGenerator {
    private val tier1 = listOf("●", "■", "▲")
    private val tier2 = listOf("●", "■", "▲", "◆", "★")
    private val tier3 = listOf("◆", "◇", "♦", "■", "□")

    private fun symbols(sk: Double): List<String> = when (speedTier(sk)) {
        1 -> tier1
        2 -> tier2
        else -> tier3
    }

    fun first(sk: Double): String = GameUtil.pick(symbols(sk))

    fun next(sk: Double, previous: String): SpeedQuestion {
        val set = symbols(sk)
        val match = GameUtil.rnd(0, 1) == 0
        val current = if (match) previous else GameUtil.pick(set.filter { it != previous })
        return SpeedQuestion(
            kind = SpeedKind.MATCH,
            symbols = listOf(current),
            previous = if (speedTier(sk) == 1) previous else null,
            dots = emptyList(),
            flashMs = 0L,
            options = listOf("match.yes", "match.no"),
            answerIndex = if (current == previous) 0 else 1,
            timeMs = max(900L, (3000 - sk * 150).toLong()),
        )
    }
}

object ReactionRules {
    fun waitMs(sk: Double): Long = GameUtil.rnd(1200, 3500).toLong()

    fun windowMs(sk: Double): Long = max(450L, (1500 - sk * 70).toLong())

    fun bonus(reactMs: Long, windowMs: Long): Int =
        (20.0 * (1.0 - reactMs.toDouble() / windowMs)).roundToInt().coerceIn(0, 20)
}
