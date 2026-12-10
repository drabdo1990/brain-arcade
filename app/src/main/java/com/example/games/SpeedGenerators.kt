package com.example.games

import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

enum class SpeedKind { ARROWS, FLASH, MATCH }

data class SpeedQuestion(
    val kind: SpeedKind,
    val items: List<String> = emptyList(),
    val hint: String? = null,
    val dots: List<Pair<Float, Float>> = emptyList(),
    val flashMs: Long = 0L,
    val options: List<String>,
    val answerIndex: Int,
    val timeMs: Long,
)

private fun speedTier(sk: Double): Int = when {
    sk < 4.0 -> 1
    sk < 8.0 -> 2
    else -> 3
}

object ArrowGenerator {
    private val all = listOf("←", "→", "↑", "↓")
    private val horizontal = listOf("←", "→")

    fun generate(sk: Double): SpeedQuestion {
        val target: String
        val items: List<String>
        when (speedTier(sk)) {
            1 -> {
                target = GameUtil.pick(horizontal)
                items = List(5) { target }
            }
            2 -> {
                target = GameUtil.pick(horizontal)
                val other = horizontal.first { it != target }
                val flank = if (GameUtil.rnd(0, 1) == 0) target else other
                items = List(5) { if (it == 2) target else flank }
            }
            else -> {
                target = GameUtil.pick(all)
                val others = all.filter { it != target }
                items = List(7) { if (it == 3) target else GameUtil.pick(others) }
            }
        }
        return SpeedQuestion(
            kind = SpeedKind.ARROWS,
            items = items,
            options = all,
            answerIndex = all.indexOf(target),
            timeMs = max(1000L, (3200.0 - sk * 160.0).toLong()),
        )
    }
}

object FlashGenerator {
    private fun distance(a: Pair<Float, Float>, b: Pair<Float, Float>): Double =
        hypot((a.first - b.first).toDouble(), (a.second - b.second).toDouble())

    private fun dots(count: Int): List<Pair<Float, Float>> {
        val lattice = buildList {
            for (x in 4..46) {
                for (y in 4..46) {
                    add(x / 50f to y / 50f)
                }
            }
        }
        repeat(30) {
            val chosen = mutableListOf<Pair<Float, Float>>()
            for (p in GameUtil.shuffle(lattice)) {
                if (chosen.all { distance(it, p) >= 0.125 }) {
                    chosen.add(p)
                    if (chosen.size == count) return chosen
                }
            }
        }
        val coords = listOf(0.08f, 0.36f, 0.64f, 0.92f)
        val fallback = mutableListOf<Pair<Float, Float>>()
        for (x in coords) {
            for (y in coords) {
                fallback.add(x to y)
            }
        }
        return GameUtil.shuffle(fallback).take(count)
    }

    fun generate(sk: Double): SpeedQuestion {
        val count = when (speedTier(sk)) {
            1 -> GameUtil.rnd(3, 5)
            2 -> GameUtil.rnd(5, 8)
            else -> GameUtil.rnd(7, 12)
        }
        val answer = count.toString()
        val pool = (max(1, count - 3)..count + 3).filter { it != count }
        val distractors = GameUtil.shuffle(pool).take(3).map { it.toString() }
        val options = GameUtil.shuffle(distractors + answer)
        return SpeedQuestion(
            kind = SpeedKind.FLASH,
            dots = dots(count),
            flashMs = max(350L, (1300.0 - sk * 70.0).toLong()),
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
        val syms = symbols(sk)
        val same = GameUtil.rnd(0, 1) == 0
        val current = if (same) {
            previous
        } else {
            GameUtil.pick(syms.filter { it != previous })
        }
        val isMatch = current == previous
        return SpeedQuestion(
            kind = SpeedKind.MATCH,
            items = listOf(current),
            hint = if (speedTier(sk) == 1) previous else null,
            options = listOf("match.yes", "match.no"),
            answerIndex = if (isMatch) 0 else 1,
            timeMs = max(900L, (3000.0 - sk * 150.0).toLong()),
        )
    }
}

object ReactionRules {
    fun waitMs(sk: Double): Long = GameUtil.rnd(1200, 3500).toLong()

    fun windowMs(sk: Double): Long = max(450L, (1500.0 - sk * 70.0).toLong())

    fun bonus(rtMs: Long, windowMs: Long): Int =
        ((1.0 - rtMs.toDouble() / windowMs.toDouble()) * 20.0).roundToInt().coerceIn(0, 20)
}
