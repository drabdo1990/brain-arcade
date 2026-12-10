package com.example.games

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

class SpeedGeneratorsTest {

    private val levels = (1..14).map { it.toDouble() }
    private val iterationsPerLevel = 200
    private val arrows = listOf("←", "→", "↑", "↓")

    private fun tierOf(sk: Double): Int = when {
        sk < 4.0 -> 1
        sk < 8.0 -> 2
        else -> 3
    }

    private fun distance(a: Pair<Float, Float>, b: Pair<Float, Float>): Double {
        val dx = (a.first - b.first).toDouble()
        val dy = (a.second - b.second).toDouble()
        return sqrt(dx * dx + dy * dy)
    }

    @Test
    fun arrowGenerator_middleArrowIsTheAnswer() {
        for (sk in levels) {
            repeat(iterationsPerLevel) {
                val context = "[arrows @$sk]"
                val tier = tierOf(sk)
                val q = ArrowGenerator.generate(sk)

                assertEquals("kind $context", SpeedKind.ARROWS, q.kind)
                assertEquals("options $context", arrows, q.options)
                assertTrue("answerIndex $context", q.answerIndex in 0..3)
                assertEquals("row length $context", if (tier == 3) 7 else 5, q.symbols.size)
                assertTrue("unknown arrow $context: ${q.symbols}", q.symbols.all { it in arrows })
                val middle = q.symbols[q.symbols.size / 2]
                assertEquals("answer is not the middle arrow $context: ${q.symbols}", middle, q.options[q.answerIndex])

                assertEquals("timeMs $context", max(1000L, (3200 - sk * 160).toLong()), q.timeMs)
                assertEquals("flashMs $context", 0L, q.flashMs)
                assertTrue("dots must be empty $context", q.dots.isEmpty())
                assertNull("previous must be null $context", q.previous)

                if (tier == 1) {
                    assertEquals("tier 1 arrows must be identical $context", 1, q.symbols.toSet().size)
                    assertTrue("tier 1 is horizontal only $context", middle == "←" || middle == "→")
                }
                if (tier == 2) {
                    assertTrue("tier 2 is horizontal only $context: ${q.symbols}", q.symbols.all { it == "←" || it == "→" })
                    val flanker = q.symbols.first()
                    val opposite = if (middle == "←") "→" else "←"
                    assertTrue(
                        "tier 2 flanker is neither the middle nor its opposite $context",
                        flanker == middle || flanker == opposite,
                    )
                }
                if (tier == 3) {
                    q.symbols.forEachIndexed { i, arrow ->
                        if (i != 3) assertTrue("tier 3 flanker equals the middle $context: ${q.symbols}", arrow != middle)
                    }
                }
            }
        }
    }

    @Test
    fun flashGenerator_countDotsOptionsAndTiming() {
        for (sk in levels) {
            repeat(iterationsPerLevel) {
                val context = "[flash @$sk]"
                val tier = tierOf(sk)
                val q = FlashGenerator.generate(sk)

                assertEquals("kind $context", SpeedKind.FLASH, q.kind)
                assertTrue("symbols must be empty $context", q.symbols.isEmpty())
                assertNull("previous must be null $context", q.previous)
                assertEquals("timeMs $context", 4000L, q.timeMs)

                val count = q.dots.size
                val expectedRange = when (tier) {
                    1 -> 3..5
                    2 -> 5..8
                    else -> 7..12
                }
                assertTrue("dot count $count not in $expectedRange $context", count in expectedRange)

                val answer = q.options[q.answerIndex].toInt()
                assertEquals("dot count must equal the answer $context", count, answer)

                assertEquals("options count $context", 4, q.options.size)
                assertEquals("options must be distinct $context: ${q.options}", 4, q.options.toSet().size)
                for (option in q.options) {
                    val n = option.toInt()
                    assertTrue("option $n must be >= 1 $context", n >= 1)
                    assertTrue("option $n is more than 3 away from $answer $context", abs(n - answer) <= 3)
                }

                val flashMs = q.flashMs
                assertEquals("flashMs $context", max(350L, (1300 - sk * 70).toLong()), flashMs)
                assertTrue("flashMs $flashMs out of 350..1300 $context", flashMs in 350L..1300L)

                for ((x, y) in q.dots) {
                    assertTrue("x $x out of range $context", x.toDouble() in 0.08 - 1e-6..0.92 + 1e-6)
                    assertTrue("y $y out of range $context", y.toDouble() in 0.08 - 1e-6..0.92 + 1e-6)
                }
                for (i in q.dots.indices) {
                    for (j in i + 1 until q.dots.size) {
                        val d = distance(q.dots[i], q.dots[j])
                        assertTrue("dots $i and $j are only $d apart $context", d >= 0.12)
                    }
                }
            }
        }
    }

    @Test
    fun speedMatch_symbolsHintAnswerAndMatchRate() {
        val tier1 = listOf("●", "■", "▲")
        val tier2 = listOf("●", "■", "▲", "◆", "★")
        val tier3 = listOf("◆", "◇", "♦", "■", "□")
        var matches = 0
        var calls = 0

        for (sk in levels) {
            val set = when (tierOf(sk)) {
                1 -> tier1
                2 -> tier2
                else -> tier3
            }
            repeat(iterationsPerLevel) {
                val context = "[match @$sk]"
                val previous = SpeedMatchGenerator.first(sk)
                assertTrue("first symbol '$previous' not in tier set $context", previous in set)

                val q = SpeedMatchGenerator.next(sk, previous)
                assertEquals("kind $context", SpeedKind.MATCH, q.kind)
                assertEquals("symbols size $context", 1, q.symbols.size)
                val symbol = q.symbols[0]
                assertTrue("symbol '$symbol' not in tier set $context", symbol in set)
                assertEquals("options $context", listOf("match.yes", "match.no"), q.options)
                assertEquals(
                    "answerIndex must be 0 exactly on a match $context",
                    if (symbol == previous) 0 else 1,
                    q.answerIndex,
                )
                if (tierOf(sk) == 1) {
                    assertEquals("tier 1 must show the previous hint $context", previous, q.previous)
                } else {
                    assertNull("only tier 1 shows the hint $context", q.previous)
                }
                assertEquals("timeMs $context", max(900L, (3000 - sk * 150).toLong()), q.timeMs)
                assertEquals("flashMs $context", 0L, q.flashMs)
                assertTrue("dots must be empty $context", q.dots.isEmpty())

                calls++
                if (symbol == previous) matches++
            }
        }

        assertTrue("too few calls: $calls", calls >= 2000)
        val rate = matches.toDouble() / calls
        assertTrue("match rate $rate outside 0.40..0.60 over $calls calls", rate in 0.40..0.60)
    }

    @Test
    fun reactionRules_waitWindowAndBonus() {
        for (sk in levels) {
            repeat(iterationsPerLevel) {
                val wait = ReactionRules.waitMs(sk)
                assertTrue("waitMs $wait out of 1200..3500 @$sk", wait in 1200L..3500L)
            }

            val window = ReactionRules.windowMs(sk)
            assertEquals("windowMs @$sk", max(450L, (1500 - sk * 70).toLong()), window)
            assertTrue("windowMs below 450 @$sk", window >= 450)

            assertEquals("bonus at 0 ms @$sk", 20, ReactionRules.bonus(0, window))
            assertEquals("bonus at window @$sk", 0, ReactionRules.bonus(window, window))
            assertEquals("bonus past window @$sk", 0, ReactionRules.bonus(window + 500, window))

            var previousBonus = 21
            for (ms in 0..window) {
                val b = ReactionRules.bonus(ms, window)
                assertTrue("bonus $b out of 0..20 at $ms ms @$sk", b in 0..20)
                assertTrue("bonus increased from $previousBonus to $b at $ms ms @$sk", b <= previousBonus)
                previousBonus = b
            }
            assertEquals("bonus must reach 0 by the window @$sk", 0, previousBonus)
        }
    }
}
