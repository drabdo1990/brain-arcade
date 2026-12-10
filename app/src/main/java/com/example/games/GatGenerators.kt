package com.example.games

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

/* ---------- 9. Compare Clash (المقارنة الكمية) ---------- */
data class CompareCheck(
    val isNei: Boolean = false,
    val aVal: Double = 0.0,
    val bVal: Double = 0.0,
    val sample1: Pair<Double, Double>? = null,
    val sample2: Pair<Double, Double>? = null,
)

data class CompareQuestion(
    val aText: String? = null,
    val bText: String? = null,
    val aKey: String? = null,
    val bKey: String? = null,
    val givenKey: String? = null,
    val givenVars: Map<String, Any> = emptyMap(),
    val answerIndex: Int,
    val tipKey: String,
    val tipVars: Map<String, Any> = emptyMap(),
    val check: CompareCheck,
)

object CompareGenerator {
    internal fun cmpIdx(a: Double, b: Double): Int = when {
        abs(a - b) < 1e-9 -> 2
        a > b -> 0
        else -> 1
    }

    fun generate(sk: Double): CompareQuestion {
        val kind = when {
            sk < 4.0 -> GameUtil.pick(listOf("mul", "half", "sum"))
            sk < 7.0 -> GameUtil.pick(listOf("frac", "dec", "pct"))
            sk < 10.0 -> GameUtil.pick(listOf("root", "pow", "nei_alg"))
            else -> GameUtil.pick(listOf("bigpow", "nei_trap", "alg_bound", "rect_trap"))
        }

        return when (kind) {
            "mul" -> {
                val x = GameUtil.rnd(4, 9)
                val y = GameUtil.rnd(4, 9)
                val prod = x * y
                val delta = GameUtil.pick(listOf(-4, -2, -1, 0, 0, 1, 2, 4))
                val b = prod + delta
                CompareQuestion(
                    aText = "$x × $y",
                    bText = "$b",
                    answerIndex = cmpIdx(prod.toDouble(), b.toDouble()),
                    tipKey = "compare.tip.mul",
                    tipVars = mapOf("x" to x, "y" to y, "p" to prod),
                    check = CompareCheck(aVal = prod.toDouble(), bVal = b.toDouble()),
                )
            }

            "half" -> {
                val half = GameUtil.rnd(8, 30)
                val whole = half * 2
                val delta = GameUtil.pick(listOf(-3, -1, 0, 0, 1, 3))
                val b = half + delta
                CompareQuestion(
                    aText = "$whole ÷ 2",
                    bText = "$b",
                    answerIndex = cmpIdx(half.toDouble(), b.toDouble()),
                    tipKey = "compare.tip.half",
                    tipVars = mapOf("w" to whole, "h" to half),
                    check = CompareCheck(aVal = half.toDouble(), bVal = b.toDouble()),
                )
            }

            "sum" -> {
                val x = GameUtil.rnd(12, 35)
                val y = GameUtil.rnd(12, 35)
                val s = x + y
                val delta = GameUtil.pick(listOf(-3, -1, 0, 0, 1, 3))
                val b = s + delta
                CompareQuestion(
                    aText = "$x + $y",
                    bText = "$b",
                    answerIndex = cmpIdx(s.toDouble(), b.toDouble()),
                    tipKey = "compare.tip.sum",
                    tipVars = mapOf("x" to x, "y" to y, "p" to s),
                    check = CompareCheck(aVal = s.toDouble(), bVal = b.toDouble()),
                )
            }

            "frac" -> {
                val pairs = listOf(
                    intArrayOf(3, 4, 5, 7),
                    intArrayOf(2, 3, 5, 8),
                    intArrayOf(4, 5, 7, 9),
                    intArrayOf(3, 5, 6, 10),
                    intArrayOf(5, 6, 4, 5),
                    intArrayOf(7, 8, 6, 7),
                    intArrayOf(2, 5, 4, 10),
                    intArrayOf(3, 8, 2, 5),
                )
                val p = GameUtil.pick(pairs)
                val n1 = p[0]
                val d1 = p[1]
                val n2 = p[2]
                val d2 = p[3]
                val aVal = n1.toDouble() / d1.toDouble()
                val bVal = n2.toDouble() / d2.toDouble()
                CompareQuestion(
                    aText = "$n1/$d1",
                    bText = "$n2/$d2",
                    answerIndex = cmpIdx(aVal, bVal),
                    tipKey = "compare.tip.cross",
                    tipVars = mapOf("n1" to n1, "d2" to d2, "L" to (n1 * d2), "n2" to n2, "d1" to d1, "R" to (n2 * d1)),
                    check = CompareCheck(aVal = aVal, bVal = bVal),
                )
            }

            "dec" -> {
                data class DecCase(val n: Int, val d: Int, val dec: Double, val pct: Int)
                val cases = listOf(
                    DecCase(1, 4, 0.25, 25),
                    DecCase(3, 4, 0.7, 75),
                    DecCase(1, 5, 0.22, 20),
                    DecCase(2, 5, 0.4, 40),
                    DecCase(3, 5, 0.55, 60),
                    DecCase(1, 2, 0.48, 50),
                    DecCase(4, 5, 0.8, 80),
                )
                val c = GameUtil.pick(cases)
                val aVal = c.n.toDouble() / c.d.toDouble()
                val bVal = c.dec
                CompareQuestion(
                    aText = "${c.n}/${c.d}",
                    bText = "${c.dec}",
                    answerIndex = cmpIdx(aVal, bVal),
                    tipKey = "compare.tip.dec",
                    tipVars = mapOf("n" to c.n, "d" to c.d, "pct" to c.pct),
                    check = CompareCheck(aVal = aVal, bVal = bVal),
                )
            }

            "pct" -> {
                data class PctCase(val p1: Int, val n1: Int, val p2: Int, val n2: Int)
                val cases = listOf(
                    PctCase(20, 60, 30, 40),
                    PctCase(25, 80, 10, 180),
                    PctCase(50, 36, 25, 80),
                    PctCase(10, 150, 30, 50),
                    PctCase(40, 50, 25, 72),
                )
                val c = GameUtil.pick(cases)
                val v1 = (c.p1 * c.n1) / 100
                val v2 = (c.p2 * c.n2) / 100
                CompareQuestion(
                    aText = "${c.p1}% × ${c.n1}",
                    bText = "${c.p2}% × ${c.n2}",
                    answerIndex = cmpIdx(v1.toDouble(), v2.toDouble()),
                    tipKey = "compare.tip.pct",
                    tipVars = mapOf("v1" to v1, "v2" to v2),
                    check = CompareCheck(aVal = v1.toDouble(), bVal = v2.toDouble()),
                )
            }

            "root" -> {
                val cases = listOf(
                    intArrayOf(50, 7),
                    intArrayOf(48, 7),
                    intArrayOf(64, 8),
                    intArrayOf(80, 9),
                    intArrayOf(37, 6),
                    intArrayOf(100, 10),
                    intArrayOf(27, 5),
                )
                val c = GameUtil.pick(cases)
                val rad = c[0]
                val k = c[1]
                val kSq = k * k
                val aVal = kotlin.math.sqrt(rad.toDouble())
                val bVal = k.toDouble()
                CompareQuestion(
                    aText = "√$rad",
                    bText = "$k",
                    answerIndex = cmpIdx(aVal, bVal),
                    tipKey = "compare.tip.squareBoth",
                    tipVars = mapOf("a" to rad, "b" to kSq),
                    check = CompareCheck(aVal = aVal, bVal = bVal),
                )
            }

            "pow" -> {
                if (Random.nextBoolean()) {
                    val b = GameUtil.pick(listOf(2, 3, 4, 5))
                    val isEven = Random.nextBoolean()
                    val e1 = if (isEven) 2 else 3
                    val e2 = if (isEven) 3 else 2
                    val v1 = (-b.toDouble()).pow(e1.toDouble())
                    val v2 = (-b.toDouble()).pow(e2.toDouble())
                    CompareQuestion(
                        aText = "(-$b)^$e1",
                        bText = "(-$b)^$e2",
                        answerIndex = cmpIdx(v1, v2),
                        tipKey = "compare.tip.evenOddPow",
                        check = CompareCheck(aVal = v1, bVal = v2),
                    )
                } else {
                    val cases = listOf(
                        intArrayOf(2, 5, 30),
                        intArrayOf(3, 3, 27),
                        intArrayOf(2, 6, 60),
                        intArrayOf(5, 2, 24),
                        intArrayOf(4, 3, 64),
                    )
                    val c = GameUtil.pick(cases)
                    val base = c[0]
                    val exp = c[1]
                    val rhs = c[2]
                    val v = base.toDouble().pow(exp.toDouble()).roundToInt()
                    CompareQuestion(
                        aText = "$base^$exp",
                        bText = "$rhs",
                        answerIndex = cmpIdx(v.toDouble(), rhs.toDouble()),
                        tipKey = "compare.tip.powVal",
                        tipVars = mapOf("b" to base, "e" to exp, "v" to v),
                        check = CompareCheck(aVal = v.toDouble(), bVal = rhs.toDouble()),
                    )
                }
            }

            "nei_alg" -> {
                if (Random.nextBoolean()) {
                    CompareQuestion(
                        aText = "x²",
                        bText = "x",
                        answerIndex = 3,
                        tipKey = "compare.tip.try01",
                        check = CompareCheck(
                            isNei = true,
                            sample1 = 4.0 to 2.0,
                            sample2 = 0.25 to 0.5,
                        ),
                    )
                } else {
                    val c = GameUtil.rnd(3, 9)
                    CompareQuestion(
                        aText = "2x",
                        bText = "x + $c",
                        answerIndex = 3,
                        tipKey = "compare.tip.tryPlug",
                        tipVars = mapOf("a" to 1, "c" to (c + 2)),
                        check = CompareCheck(
                            isNei = true,
                            sample1 = 2.0 to (1.0 + c),
                            sample2 = (2.0 * (c + 2)) to ((c + 2.0) + c),
                        ),
                    )
                }
            }

            "bigpow" -> {
                data class BigPowCase(
                    val aExpr: String,
                    val bExpr: String,
                    val lhsBase: Int,
                    val rhsBase: Int,
                    val lhsStep: String,
                    val rhsStep: String,
                )
                val cases = listOf(
                    BigPowCase("2^30", "3^20", 8, 9, "2^30 = (2³)^10 = 8^10", "3^20 = (3²)^10 = 9^10"),
                    BigPowCase("3^20", "2^30", 9, 8, "3^20 = (3²)^10 = 9^10", "2^30 = (2³)^10 = 8^10"),
                    BigPowCase("2^40", "3^20", 16, 9, "2^40 = (2⁴)^10 = 16^10", "3^20 = (3²)^10 = 9^10"),
                    BigPowCase("5^20", "3^30", 25, 27, "5^20 = (5²)^10 = 25^10", "3^30 = (3³)^10 = 27^10"),
                    BigPowCase("4^15", "2^30", 8, 8, "4^15 = (2²)^15 = 2^30", "2^30"),
                )
                val c = GameUtil.pick(cases)
                CompareQuestion(
                    aText = c.aExpr,
                    bText = c.bExpr,
                    answerIndex = cmpIdx(c.lhsBase.toDouble(), c.rhsBase.toDouble()),
                    tipKey = "compare.tip.sameExp",
                    tipVars = mapOf("lhs" to c.lhsStep, "rhs" to c.rhsStep),
                    check = CompareCheck(aVal = c.lhsBase.toDouble(), bVal = c.rhsBase.toDouble()),
                )
            }

            "alg_bound" -> {
                if (Random.nextBoolean()) {
                    CompareQuestion(
                        aText = "x²",
                        bText = "x",
                        givenKey = "compare.given.gt1",
                        answerIndex = 0,
                        tipKey = "compare.tip.gt1",
                        check = CompareCheck(aVal = 4.0, bVal = 2.0),
                    )
                } else {
                    CompareQuestion(
                        aText = "x",
                        bText = "x²",
                        givenKey = "compare.given.bt01",
                        answerIndex = 0,
                        tipKey = "compare.tip.bt01",
                        check = CompareCheck(aVal = 0.5, bVal = 0.25),
                    )
                }
            }

            "rect_trap" -> {
                val p = GameUtil.pick(listOf(20, 24, 28, 32))
                val maxA = (p / 4) * (p / 4)
                val minA = 1 * (p / 2 - 1)
                val b = (minA + maxA) / 2
                CompareQuestion(
                    aKey = "compare.val.area",
                    bText = "$b",
                    givenKey = "compare.given.perim",
                    givenVars = mapOf("p" to p),
                    answerIndex = 3,
                    tipKey = "compare.tip.rectArea",
                    tipVars = mapOf("p" to p),
                    check = CompareCheck(
                        isNei = true,
                        sample1 = maxA.toDouble() to b.toDouble(),
                        sample2 = minA.toDouble() to b.toDouble(),
                    ),
                )
            }

            else -> {
                CompareQuestion(
                    aText = "a²",
                    bText = "b²",
                    givenKey = "compare.given.agtb",
                    answerIndex = 3,
                    tipKey = "compare.tip.negSq",
                    check = CompareCheck(
                        isNei = true,
                        sample1 = 9.0 to 4.0,
                        sample2 = 1.0 to 4.0,
                    ),
                )
            }
        }
    }
}

/* ---------- 10. Ratio Rush (سباق النسب) ---------- */
data class RatioQuestion(
    val promptKey: String,
    val promptVars: Map<String, Any>,
    val barFraction: Float?,
    val answer: String,
    val suffix: String,
    val options: List<String>,
    val tipKey: String,
    val tipVars: Map<String, Any>,
    val expectedInt: Int,
) {
    val answerIndex: Int get() = options.indexOf(answer)
}

object RatioGenerator {
    private fun makeOpts(ans: Int, step: Int, suffix: String = ""): List<String> =
        GameUtil.numOpts(ans, step).map { "$it$suffix" }

    fun generate(sk: Double): RatioQuestion {
        val kind = when {
            sk < 4.0 -> GameUtil.pick(listOf("pctOf", "avg3"))
            sk < 7.0 -> GameUtil.pick(listOf("discount", "split", "whatPct"))
            sk < 10.0 -> GameUtil.pick(listOf("prop", "missingAvg", "revPct"))
            else -> GameUtil.pick(listOf("succPct", "invProp", "ratioDiff"))
        }

        return when (kind) {
            "pctOf" -> {
                val p = GameUtil.pick(listOf(10, 20, 25, 50, 75))
                val k = GameUtil.rnd(2, 12)
                val w = k * 20
                val ans = (p * w) / 100
                val opts = makeOpts(ans, maxOf(2, w / 20))
                RatioQuestion(
                    promptKey = "ratio.q.pctOf",
                    promptVars = mapOf("p" to p, "w" to w),
                    barFraction = p / 100f,
                    answer = "$ans",
                    suffix = "",
                    options = opts,
                    tipKey = "ratio.tip.pctOf",
                    tipVars = mapOf("p" to p, "w" to w, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "avg3" -> {
                val mid = GameUtil.rnd(6, 25)
                val step = GameUtil.rnd(2, 6)
                val a = mid - step
                val b = mid
                val c = mid + step
                val sum = a + b + c
                val opts = makeOpts(mid, step)
                RatioQuestion(
                    promptKey = "ratio.q.avg3",
                    promptVars = mapOf("a" to a, "b" to b, "c" to c),
                    barFraction = null,
                    answer = "$mid",
                    suffix = "",
                    options = opts,
                    tipKey = "ratio.tip.avg3",
                    tipVars = mapOf("sum" to sum, "ans" to mid),
                    expectedInt = mid,
                )
            }

            "discount" -> {
                val p = GameUtil.pick(listOf(10, 20, 25, 50))
                val w = GameUtil.rnd(2, 10) * 20
                val off = (p * w) / 100
                val ans = w - off
                val opts = makeOpts(ans, maxOf(4, off / 2))
                RatioQuestion(
                    promptKey = "ratio.q.discount",
                    promptVars = mapOf("w" to w, "p" to p),
                    barFraction = (100 - p) / 100f,
                    answer = "$ans",
                    suffix = "",
                    options = opts,
                    tipKey = "ratio.tip.discount",
                    tipVars = mapOf("p" to p, "w" to w, "off" to off, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "split" -> {
                val ratios = listOf(1 to 2, 1 to 3, 2 to 3, 3 to 5, 1 to 4)
                val (a, b) = GameUtil.pick(ratios)
                val sum = a + b
                val unit = GameUtil.rnd(3, 12)
                val tot = sum * unit
                val ans = a * unit
                val opts = makeOpts(ans, unit)
                RatioQuestion(
                    promptKey = "ratio.q.split",
                    promptVars = mapOf("tot" to tot, "a" to a, "b" to b),
                    barFraction = a.toFloat() / sum.toFloat(),
                    answer = "$ans",
                    suffix = "",
                    options = opts,
                    tipKey = "ratio.tip.split",
                    tipVars = mapOf("a" to a, "b" to b, "sum" to sum, "unit" to unit, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "whatPct" -> {
                val p = GameUtil.pick(listOf(10, 20, 25, 40, 50, 75, 80))
                val w = GameUtil.rnd(2, 8) * 20
                val part = (p * w) / 100
                val opts = makeOpts(p, 10, "%")
                RatioQuestion(
                    promptKey = "ratio.q.whatPct",
                    promptVars = mapOf("part" to part, "w" to w),
                    barFraction = p / 100f,
                    answer = "$p%",
                    suffix = "%",
                    options = opts,
                    tipKey = "ratio.tip.whatPct",
                    tipVars = mapOf("part" to part, "w" to w, "p" to p),
                    expectedInt = p,
                )
            }

            "prop" -> {
                val a = GameUtil.rnd(2, 6)
                val k = GameUtil.rnd(3, 10)
                val b = a * k
                var c: Int
                do {
                    c = GameUtil.rnd(3, 9)
                } while (c == a)
                val ans = c * k
                val opts = makeOpts(ans, k)
                RatioQuestion(
                    promptKey = "ratio.q.prop",
                    promptVars = mapOf("a" to a, "b" to b, "c" to c),
                    barFraction = null,
                    answer = "$ans",
                    suffix = "",
                    options = opts,
                    tipKey = "ratio.tip.prop",
                    tipVars = mapOf("a" to a, "b" to b, "k" to k, "c" to c, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "missingAvg" -> {
                val m = GameUtil.rnd(10, 25)
                val a = m - GameUtil.rnd(2, 7)
                val b = m + GameUtil.rnd(1, 5)
                val sum3 = 3 * m
                val sum2 = a + b
                val ans = sum3 - sum2
                val opts = makeOpts(ans, 3)
                RatioQuestion(
                    promptKey = "ratio.q.missingAvg",
                    promptVars = mapOf("a" to a, "b" to b, "m" to m),
                    barFraction = null,
                    answer = "$ans",
                    suffix = "",
                    options = opts,
                    tipKey = "ratio.tip.missingAvg",
                    tipVars = mapOf("m" to m, "sum3" to sum3, "sum2" to sum2, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "revPct" -> {
                val pairs = listOf(10 to 10, 20 to 5, 25 to 4, 50 to 2)
                val (p, mult) = GameUtil.pick(pairs)
                val part = GameUtil.rnd(4, 18)
                val ans = part * mult
                val opts = makeOpts(ans, part)
                RatioQuestion(
                    promptKey = "ratio.q.revPct",
                    promptVars = mapOf("p" to p, "part" to part),
                    barFraction = p / 100f,
                    answer = "$ans",
                    suffix = "",
                    options = opts,
                    tipKey = "ratio.tip.revPct",
                    tipVars = mapOf("p" to p, "mult" to mult, "part" to part, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "succPct" -> {
                val p = GameUtil.pick(listOf(10, 20, 30, 40, 50))
                val net = -(p * p) / 100
                val afterUp = 100 + p
                val afterDown = 100 + net
                val distractors = linkedSetOf(
                    "$net%",
                    "0%",
                    "+${(p * p) / 100}%",
                    "-${p}%",
                    "-${2 * p}%",
                ).take(4)
                val opts = GameUtil.shuffle(distractors.toList())
                RatioQuestion(
                    promptKey = "ratio.q.succPct",
                    promptVars = mapOf("p" to p),
                    barFraction = afterDown / 100f,
                    answer = "$net%",
                    suffix = "%",
                    options = opts,
                    tipKey = "ratio.tip.succPct",
                    tipVars = mapOf("p" to p, "afterUp" to afterUp, "afterDown" to afterDown, "net" to net),
                    expectedInt = net,
                )
            }

            "invProp" -> {
                val cases = listOf(
                    intArrayOf(4, 6, 8),
                    intArrayOf(3, 8, 6),
                    intArrayOf(6, 10, 12),
                    intArrayOf(5, 12, 10),
                    intArrayOf(4, 9, 6),
                    intArrayOf(8, 6, 12),
                )
                val c = GameUtil.pick(cases)
                val w1 = c[0]
                val d1 = c[1]
                val w2 = c[2]
                val prod = w1 * d1
                val ans = prod / w2
                val opts = makeOpts(ans, 2)
                RatioQuestion(
                    promptKey = "ratio.q.invProp",
                    promptVars = mapOf("w1" to w1, "d1" to d1, "w2" to w2),
                    barFraction = null,
                    answer = "$ans",
                    suffix = "",
                    options = opts,
                    tipKey = "ratio.tip.invProp",
                    tipVars = mapOf("w1" to w1, "d1" to d1, "prod" to prod, "w2" to w2, "ans" to ans),
                    expectedInt = ans,
                )
            }

            else -> {
                val ratios = listOf(2 to 5, 3 to 7, 1 to 4, 2 to 7, 3 to 8)
                val (a, b) = GameUtil.pick(ratios)
                val d = b - a
                val unit = GameUtil.rnd(3, 10)
                val diff = d * unit
                val ans = a * unit
                val opts = makeOpts(ans, unit)
                RatioQuestion(
                    promptKey = "ratio.q.ratioDiff",
                    promptVars = mapOf("a" to a, "b" to b, "diff" to diff),
                    barFraction = a.toFloat() / (a + b).toFloat(),
                    answer = "$ans",
                    suffix = "",
                    options = opts,
                    tipKey = "ratio.tip.ratioDiff",
                    tipVars = mapOf("a" to a, "b" to b, "d" to d, "unit" to unit, "ans" to ans),
                    expectedInt = ans,
                )
            }
        }
    }
}

/* ---------- 11. Shape Sense (حس الأشكال) ---------- */
enum class GeoKind {
    RECT_AREA,
    RECT_PERIM,
    LINE_ANG,
    TRI_ANG,
    RIGHT_TRI,
    GRID_FRAC,
    EXT_ANG,
    ISO_ANG,
    PAR_ANG,
    FRAME,
    PYTH,
    INSCRIBED_TRI,
    CIRCLE_SQ,
}

data class GeoQuestion(
    val kind: GeoKind,
    val params: Map<String, Int>,
    val promptKey: String,
    val promptVars: Map<String, Any>,
    val answer: String,
    val options: List<String>,
    val tipKey: String,
    val tipVars: Map<String, Any>,
    val expectedDisplay: String,
) {
    val answerIndex: Int get() = options.indexOf(answer)
}

object GeoGenerator {
    private fun makeOpts(ans: Int, step: Int, suffix: String = ""): List<String> =
        GameUtil.numOpts(ans, step).map { "$it$suffix" }

    fun generate(sk: Double): GeoQuestion {
        val kind = when {
            sk < 4.0 -> GameUtil.pick(listOf(GeoKind.RECT_AREA, GeoKind.RECT_PERIM, GeoKind.LINE_ANG))
            sk < 7.0 -> GameUtil.pick(listOf(GeoKind.TRI_ANG, GeoKind.RIGHT_TRI, GeoKind.GRID_FRAC))
            sk < 10.0 -> GameUtil.pick(listOf(GeoKind.EXT_ANG, GeoKind.ISO_ANG, GeoKind.PAR_ANG, GeoKind.FRAME))
            else -> GameUtil.pick(listOf(GeoKind.PYTH, GeoKind.INSCRIBED_TRI, GeoKind.CIRCLE_SQ))
        }

        return when (kind) {
            GeoKind.RECT_AREA -> {
                val w = GameUtil.rnd(4, 12)
                val h = GameUtil.rnd(3, 9)
                val ans = w * h
                GeoQuestion(
                    kind = kind,
                    params = mapOf("w" to w, "h" to h),
                    promptKey = "geo.q.rectArea",
                    promptVars = mapOf("w" to w, "h" to h),
                    answer = "$ans",
                    options = makeOpts(ans, maxOf(2, w)),
                    tipKey = "geo.tip.rectArea",
                    tipVars = mapOf("w" to w, "h" to h, "ans" to ans),
                    expectedDisplay = "$ans",
                )
            }

            GeoKind.RECT_PERIM -> {
                val w = GameUtil.rnd(4, 12)
                val h = GameUtil.rnd(3, 9)
                val ans = 2 * (w + h)
                GeoQuestion(
                    kind = kind,
                    params = mapOf("w" to w, "h" to h),
                    promptKey = "geo.q.rectPerim",
                    promptVars = mapOf("w" to w, "h" to h),
                    answer = "$ans",
                    options = makeOpts(ans, 4),
                    tipKey = "geo.tip.rectPerim",
                    tipVars = mapOf("w" to w, "h" to h, "sum" to (w + h), "ans" to ans),
                    expectedDisplay = "$ans",
                )
            }

            GeoKind.LINE_ANG -> {
                val a = GameUtil.rnd(4, 14) * 10
                val ans = 180 - a
                GeoQuestion(
                    kind = kind,
                    params = mapOf("a" to a),
                    promptKey = "geo.q.lineAng",
                    promptVars = mapOf("a" to a),
                    answer = "${ans}°",
                    options = makeOpts(ans, 10, "°"),
                    tipKey = "geo.tip.lineAng",
                    tipVars = mapOf("a" to a, "ans" to ans),
                    expectedDisplay = "${ans}°",
                )
            }

            GeoKind.TRI_ANG -> {
                val a = GameUtil.rnd(4, 8) * 10
                val b = GameUtil.rnd(3, 7) * 10
                val ans = 180 - (a + b)
                GeoQuestion(
                    kind = kind,
                    params = mapOf("a" to a, "b" to b),
                    promptKey = "geo.q.triAng",
                    promptVars = mapOf("a" to a, "b" to b),
                    answer = "${ans}°",
                    options = makeOpts(ans, 10, "°"),
                    tipKey = "geo.tip.triAng",
                    tipVars = mapOf("a" to a, "b" to b, "sum" to (a + b), "ans" to ans),
                    expectedDisplay = "${ans}°",
                )
            }

            GeoKind.RIGHT_TRI -> {
                val a = GameUtil.rnd(2, 6) * 2
                val b = GameUtil.rnd(3, 9)
                val ans = (a * b) / 2
                GeoQuestion(
                    kind = kind,
                    params = mapOf("a" to a, "b" to b),
                    promptKey = "geo.q.rightTri",
                    promptVars = mapOf("a" to a, "b" to b),
                    answer = "$ans",
                    options = makeOpts(ans, a),
                    tipKey = "geo.tip.rightTri",
                    tipVars = mapOf("a" to a, "b" to b, "prod" to (a * b), "ans" to ans),
                    expectedDisplay = "$ans",
                )
            }

            GeoKind.GRID_FRAC -> {
                data class GridCase(val rows: Int, val cols: Int, val shaded: Int, val pct: Int)
                val cases = listOf(
                    GridCase(2, 2, 1, 25),
                    GridCase(2, 2, 3, 75),
                    GridCase(2, 4, 2, 25),
                    GridCase(2, 4, 4, 50),
                    GridCase(2, 4, 6, 75),
                    GridCase(2, 5, 2, 20),
                    GridCase(2, 5, 4, 40),
                    GridCase(2, 5, 6, 60),
                    GridCase(2, 5, 8, 80),
                )
                val c = GameUtil.pick(cases)
                val total = c.rows * c.cols
                GeoQuestion(
                    kind = kind,
                    params = mapOf("rows" to c.rows, "cols" to c.cols, "shaded" to c.shaded),
                    promptKey = "geo.q.gridFrac",
                    promptVars = mapOf("shaded" to c.shaded, "total" to total),
                    answer = "${c.pct}%",
                    options = makeOpts(c.pct, 15, "%"),
                    tipKey = "geo.tip.gridFrac",
                    tipVars = mapOf("shaded" to c.shaded, "total" to total, "ans" to c.pct),
                    expectedDisplay = "${c.pct}%",
                )
            }

            GeoKind.EXT_ANG -> {
                val a = GameUtil.rnd(4, 7) * 10
                val b = GameUtil.rnd(3, 6) * 10
                val ans = a + b
                GeoQuestion(
                    kind = kind,
                    params = mapOf("a" to a, "b" to b),
                    promptKey = "geo.q.extAng",
                    promptVars = mapOf("a" to a, "b" to b),
                    answer = "${ans}°",
                    options = makeOpts(ans, 10, "°"),
                    tipKey = "geo.tip.extAng",
                    tipVars = mapOf("a" to a, "b" to b, "ans" to ans),
                    expectedDisplay = "${ans}°",
                )
            }

            GeoKind.ISO_ANG -> {
                val v = GameUtil.pick(listOf(40, 50, 60, 70, 80, 100))
                val ans = (180 - v) / 2
                GeoQuestion(
                    kind = kind,
                    params = mapOf("v" to v),
                    promptKey = "geo.q.isoAng",
                    promptVars = mapOf("v" to v),
                    answer = "${ans}°",
                    options = makeOpts(ans, 10, "°"),
                    tipKey = "geo.tip.isoAng",
                    tipVars = mapOf("v" to v, "rem" to (180 - v), "ans" to ans),
                    expectedDisplay = "${ans}°",
                )
            }

            GeoKind.PAR_ANG -> {
                val a = GameUtil.pick(listOf(50, 60, 65, 70, 75, 110, 120, 130))
                val isAlt = Random.nextBoolean()
                val ans = if (isAlt) a else 180 - a
                GeoQuestion(
                    kind = kind,
                    params = mapOf("a" to a, "isAlt" to (if (isAlt) 1 else 0)),
                    promptKey = if (isAlt) "geo.q.parAlt" else "geo.q.parCo",
                    promptVars = mapOf("a" to a),
                    answer = "${ans}°",
                    options = makeOpts(ans, 15, "°"),
                    tipKey = if (isAlt) "geo.tip.parAlt" else "geo.tip.parCo",
                    tipVars = mapOf("a" to a, "ans" to ans),
                    expectedDisplay = "${ans}°",
                )
            }

            GeoKind.FRAME -> {
                val W = GameUtil.rnd(7, 11)
                val H = GameUtil.rnd(6, 9)
                val w = GameUtil.rnd(2, 4)
                val h = GameUtil.rnd(2, 4)
                val big = W * H
                val small = w * h
                val ans = big - small
                GeoQuestion(
                    kind = kind,
                    params = mapOf("W" to W, "H" to H, "w" to w, "h" to h),
                    promptKey = "geo.q.frame",
                    promptVars = mapOf("W" to W, "H" to H, "w" to w, "h" to h),
                    answer = "$ans",
                    options = makeOpts(ans, small),
                    tipKey = "geo.tip.frame",
                    tipVars = mapOf("W" to W, "H" to H, "w" to w, "h" to h, "big" to big, "small" to small, "ans" to ans),
                    expectedDisplay = "$ans",
                )
            }

            GeoKind.PYTH -> {
                val triples = listOf(
                    intArrayOf(3, 4, 5),
                    intArrayOf(6, 8, 10),
                    intArrayOf(5, 12, 13),
                    intArrayOf(8, 15, 17),
                    intArrayOf(9, 12, 15),
                )
                val t = GameUtil.pick(triples)
                val a = t[0]
                val b = t[1]
                val c = t[2]
                GeoQuestion(
                    kind = kind,
                    params = mapOf("a" to a, "b" to b, "c" to c),
                    promptKey = "geo.q.pyth",
                    promptVars = mapOf("a" to a, "b" to b),
                    answer = "$c",
                    options = makeOpts(c, 2),
                    tipKey = "geo.tip.pyth",
                    tipVars = mapOf("a" to a, "b" to b, "a2" to (a * a), "b2" to (b * b), "c2" to (c * c), "ans" to c),
                    expectedDisplay = "$c",
                )
            }

            GeoKind.INSCRIBED_TRI -> {
                val w = GameUtil.rnd(3, 7) * 2
                val h = GameUtil.rnd(4, 9)
                val rectArea = w * h
                val ans = rectArea / 2
                GeoQuestion(
                    kind = kind,
                    params = mapOf("w" to w, "h" to h),
                    promptKey = "geo.q.inscribedTri",
                    promptVars = mapOf("w" to w, "h" to h),
                    answer = "$ans",
                    options = makeOpts(ans, w),
                    tipKey = "geo.tip.inscribedTri",
                    tipVars = mapOf("w" to w, "h" to h, "area" to rectArea, "ans" to ans),
                    expectedDisplay = "$ans",
                )
            }

            GeoKind.CIRCLE_SQ -> {
                val r = GameUtil.rnd(2, 7)
                val s = r * 2
                val r2 = r * r
                val ans = "${r2}π"
                val opts = GameUtil.shuffle(
                    linkedSetOf(
                        "${r2}π",
                        "${s * s}π",
                        "${s}π",
                        "${r}π",
                        "${2 * r2}π",
                    ).take(4).toList()
                )
                GeoQuestion(
                    kind = kind,
                    params = mapOf("s" to s, "r" to r),
                    promptKey = "geo.q.circleSq",
                    promptVars = mapOf("s" to s),
                    answer = ans,
                    options = opts,
                    tipKey = "geo.tip.circleSq",
                    tipVars = mapOf("s" to s, "r" to r, "ans" to r2),
                    expectedDisplay = ans,
                )
            }
        }
    }
}

/* ---------- 12. Power Trick (حيل القوى) ---------- */
data class PowerCheck(
    val type: String,
    val expected: String,
    val base: Int = 0,
    val exp: Int = 0,
    val mod: Int = 0,
    val divisor: Int = 0,
)

data class PowerQuestion(
    val expr: String,
    val promptKey: String,
    val promptVars: Map<String, Any>,
    val answer: String,
    val options: List<String>,
    val tipKey: String,
    val tipVars: Map<String, Any>,
    val check: PowerCheck,
) {
    val answerIndex: Int get() = options.indexOf(answer)
}

object PowerGenerator {
    private fun makeOpts(ans: Int, step: Int): List<String> =
        GameUtil.numOpts(ans, step).map { "$it" }

    private fun powOpts(base: Int, exp: Int): List<String> {
        val set = linkedSetOf("$base^$exp")
        for (d in listOf(1, -1, 2, -2, 3, -3, exp)) {
            if (set.size >= 4) break
            val e = exp + d
            if (e > 0) set.add("$base^$e")
        }
        var extra = 1
        while (set.size < 4) {
            set.add("$base^${exp + extra + 3}")
            extra++
        }
        return GameUtil.shuffle(set.toList())
    }

    fun generate(sk: Double): PowerQuestion {
        val kind = when {
            sk < 4.0 -> GameUtil.pick(listOf("sq", "sqrt", "sq_sum"))
            sk < 7.0 -> GameUtil.pick(listOf("exp_law", "div"))
            sk < 10.0 -> GameUtil.pick(listOf("diff_sq", "add_pow", "root_simp"))
            else -> GameUtil.pick(listOf("units", "factor_pow", "mod_rem", "sq_id"))
        }

        return when (kind) {
            "sq" -> {
                val n = GameUtil.rnd(4, 15)
                val ans = n * n
                PowerQuestion(
                    expr = "${n}²",
                    promptKey = "power.q.eval",
                    promptVars = emptyMap(),
                    answer = "$ans",
                    options = makeOpts(ans, n),
                    tipKey = "power.tip.sq",
                    tipVars = mapOf("n" to n, "ans" to ans),
                    check = PowerCheck(type = "int", expected = "$ans"),
                )
            }

            "sqrt" -> {
                val n = GameUtil.rnd(4, 15)
                val sq = n * n
                PowerQuestion(
                    expr = "√$sq",
                    promptKey = "power.q.eval",
                    promptVars = emptyMap(),
                    answer = "$n",
                    options = makeOpts(n, 2),
                    tipKey = "power.tip.sqrt",
                    tipVars = mapOf("sq" to sq, "n" to n),
                    check = PowerCheck(type = "int", expected = "$n"),
                )
            }

            "sq_sum" -> {
                if (Random.nextBoolean()) {
                    val a = GameUtil.rnd(2, 7)
                    val b = GameUtil.rnd(2, 7)
                    val ans = a * a + b * b
                    PowerQuestion(
                        expr = "${a}² + ${b}²",
                        promptKey = "power.q.eval",
                        promptVars = emptyMap(),
                        answer = "$ans",
                        options = makeOpts(ans, maxOf(2, a + b)),
                        tipKey = "power.tip.sqSum",
                        tipVars = mapOf("a" to a, "b" to b, "a2" to (a * a), "b2" to (b * b), "ans" to ans),
                        check = PowerCheck(type = "int", expected = "$ans"),
                    )
                } else {
                    val a = GameUtil.rnd(2, 9)
                    val b = GameUtil.rnd(2, 9)
                    val a2 = a * a
                    val b2 = b * b
                    val ans = a + b
                    PowerQuestion(
                        expr = "√$a2 + √$b2",
                        promptKey = "power.q.eval",
                        promptVars = emptyMap(),
                        answer = "$ans",
                        options = makeOpts(ans, 2),
                        tipKey = "power.tip.sqrtSum",
                        tipVars = mapOf("a2" to a2, "b2" to b2, "a" to a, "b" to b, "ans" to ans),
                        check = PowerCheck(type = "int", expected = "$ans"),
                    )
                }
            }

            "exp_law" -> {
                val base = GameUtil.pick(listOf(2, 3, 5, 7, 10))
                if (Random.nextBoolean()) {
                    val a = GameUtil.rnd(2, 6)
                    val b = GameUtil.rnd(2, 6)
                    val e = a + b
                    val ans = "$base^$e"
                    PowerQuestion(
                        expr = "$base^$a × $base^$b",
                        promptKey = "power.q.simplify",
                        promptVars = emptyMap(),
                        answer = ans,
                        options = powOpts(base, e),
                        tipKey = "power.tip.expMul",
                        tipVars = mapOf("b" to base, "a" to a, "c" to b, "e" to e),
                        check = PowerCheck(type = "pow", expected = ans, base = base, exp = e),
                    )
                } else {
                    val b = GameUtil.rnd(2, 5)
                    val e = GameUtil.rnd(2, 6)
                    val a = b + e
                    val ans = "$base^$e"
                    PowerQuestion(
                        expr = "$base^$a ÷ $base^$b",
                        promptKey = "power.q.simplify",
                        promptVars = emptyMap(),
                        answer = ans,
                        options = powOpts(base, e),
                        tipKey = "power.tip.expDiv",
                        tipVars = mapOf("b" to base, "a" to a, "c" to b, "e" to e),
                        check = PowerCheck(type = "pow", expected = ans, base = base, exp = e),
                    )
                }
            }

            "div" -> {
                val d = GameUtil.pick(listOf(3, 4, 9))
                val k = GameUtil.rnd(18, 85)
                val good = k * d
                val wrongs = mutableSetOf<Int>()
                var offset = 1
                while (wrongs.size < 3) {
                    val cand = good + offset
                    if (cand % d != 0) wrongs.add(cand)
                    offset = if (offset > 0) -offset else -offset + 1
                }
                val opts = GameUtil.shuffle((listOf(good) + wrongs).map { "$it" })
                val digitSum = good.toString().sumOf { it.digitToInt() }
                val tipKey = when (d) {
                    3 -> "power.tip.div3"
                    9 -> "power.tip.div9"
                    else -> "power.tip.div4"
                }
                PowerQuestion(
                    expr = "÷ $d",
                    promptKey = "power.q.div",
                    promptVars = mapOf("d" to d),
                    answer = "$good",
                    options = opts,
                    tipKey = tipKey,
                    tipVars = mapOf("ans" to good, "dsum" to digitSum, "last2" to (good % 100)),
                    check = PowerCheck(type = "div", expected = "$good", divisor = d),
                )
            }

            "diff_sq" -> {
                val pairs = listOf(
                    15 to 14,
                    21 to 19,
                    25 to 24,
                    31 to 29,
                    50 to 49,
                    13 to 7,
                    17 to 13,
                )
                val (a, b) = GameUtil.pick(pairs)
                val ans = (a - b) * (a + b)
                PowerQuestion(
                    expr = "${a}² − ${b}²",
                    promptKey = "power.q.eval",
                    promptVars = emptyMap(),
                    answer = "$ans",
                    options = makeOpts(ans, maxOf(4, a - b + 2)),
                    tipKey = "power.tip.diffSq",
                    tipVars = mapOf("a" to a, "b" to b, "diff" to (a - b), "sum" to (a + b), "ans" to ans),
                    check = PowerCheck(type = "int", expected = "$ans"),
                )
            }

            "add_pow" -> {
                val n = GameUtil.rnd(3, 9)
                val e = n + 1
                val ans = "2^$e"
                val opts = GameUtil.shuffle(
                    linkedSetOf(
                        "2^$e",
                        "2^${2 * n}",
                        "4^$n",
                        "2^$n",
                        "2^${n + 2}",
                    ).take(4).toList()
                )
                PowerQuestion(
                    expr = "2^$n + 2^$n",
                    promptKey = "power.q.simplify",
                    promptVars = emptyMap(),
                    answer = ans,
                    options = opts,
                    tipKey = "power.tip.addPow",
                    tipVars = mapOf("n" to n, "e" to e),
                    check = PowerCheck(type = "pow", expected = ans, base = 2, exp = e),
                )
            }

            "root_simp" -> {
                if (Random.nextBoolean()) {
                    val m = GameUtil.pick(listOf(2, 3, 5))
                    val k = GameUtil.rnd(3, 8)
                    val rad = m * k * k
                    PowerQuestion(
                        expr = "√$rad ÷ √$m",
                        promptKey = "power.q.eval",
                        promptVars = emptyMap(),
                        answer = "$k",
                        options = makeOpts(k, 2),
                        tipKey = "power.tip.rootDiv",
                        tipVars = mapOf("rad" to rad, "m" to m, "k2" to (k * k), "ans" to k),
                        check = PowerCheck(type = "int", expected = "$k"),
                    )
                } else {
                    val a = GameUtil.rnd(3, 7)
                    val b = GameUtil.rnd(2, 6)
                    val a2 = a * a
                    val b2 = b * b
                    val ans = a * b
                    PowerQuestion(
                        expr = "√($a2 × $b2)",
                        promptKey = "power.q.eval",
                        promptVars = emptyMap(),
                        answer = "$ans",
                        options = makeOpts(ans, a),
                        tipKey = "power.tip.rootMul",
                        tipVars = mapOf("a2" to a2, "b2" to b2, "a" to a, "b" to b, "ans" to ans),
                        check = PowerCheck(type = "int", expected = "$ans"),
                    )
                }
            }

            "units" -> {
                data class UnitsCase(val base: Int, val exp: Int, val cycleLen: Int, val rem: Int, val digit: Int)
                val cases = listOf(
                    UnitsCase(2, 13, 4, 1, 2),
                    UnitsCase(2, 14, 4, 2, 4),
                    UnitsCase(2, 15, 4, 3, 8),
                    UnitsCase(2, 16, 4, 4, 6),
                    UnitsCase(3, 13, 4, 1, 3),
                    UnitsCase(3, 14, 4, 2, 9),
                    UnitsCase(3, 15, 4, 3, 7),
                    UnitsCase(7, 10, 4, 2, 9),
                    UnitsCase(5, 23, 1, 1, 5),
                    UnitsCase(6, 19, 1, 1, 6),
                )
                val c = GameUtil.pick(cases)
                val opts = GameUtil.shuffle(
                    linkedSetOf(c.digit, (c.digit + 2) % 10, (c.digit + 4) % 10, (c.digit + 6) % 10)
                        .map { "$it" }
                )
                PowerQuestion(
                    expr = "${c.base}^${c.exp}",
                    promptKey = "power.q.units",
                    promptVars = emptyMap(),
                    answer = "${c.digit}",
                    options = opts,
                    tipKey = "power.tip.units",
                    tipVars = mapOf("b" to c.base, "e" to c.exp, "cyc" to c.cycleLen, "rem" to c.rem, "ans" to c.digit),
                    check = PowerCheck(type = "units", expected = "${c.digit}", base = c.base, exp = c.exp),
                )
            }

            "factor_pow" -> {
                if (Random.nextBoolean()) {
                    val n = GameUtil.rnd(4, 9)
                    val k = GameUtil.rnd(1, 2)
                    val e = 1 + k
                    val ans = (1 shl e)
                    PowerQuestion(
                        expr = "(2^$n + 2^$n) ÷ 2^${n - k}",
                        promptKey = "power.q.eval",
                        promptVars = emptyMap(),
                        answer = "$ans",
                        options = GameUtil.shuffle(listOf("2", "4", "8", "16")),
                        tipKey = "power.tip.factor2",
                        tipVars = mapOf("n" to n, "n1" to (n + 1), "nk" to (n - k), "e" to e, "ans" to ans),
                        check = PowerCheck(type = "int", expected = "$ans"),
                    )
                } else {
                    val n = GameUtil.rnd(4, 8)
                    val ans = 9
                    PowerQuestion(
                        expr = "(3^$n + 3^$n + 3^$n) ÷ 3^${n - 1}",
                        promptKey = "power.q.eval",
                        promptVars = emptyMap(),
                        answer = "$ans",
                        options = GameUtil.shuffle(listOf("3", "6", "9", "27")),
                        tipKey = "power.tip.factor3",
                        tipVars = mapOf("n" to n, "n1" to (n + 1), "nk" to (n - 1), "e" to 2, "ans" to ans),
                        check = PowerCheck(type = "int", expected = "$ans"),
                    )
                }
            }

            "mod_rem" -> {
                if (Random.nextBoolean()) {
                    data class ModPowCase(val b: Int, val e: Int, val m: Int, val r: Int, val ans: Int)
                    val cases = listOf(
                        ModPowCase(11, 8, 10, 1, 1),
                        ModPowCase(9, 6, 8, 1, 1),
                        ModPowCase(7, 9, 6, 1, 1),
                        ModPowCase(6, 5, 5, 1, 1),
                        ModPowCase(8, 4, 7, 1, 1),
                        ModPowCase(9, 5, 10, 9, 9),
                    )
                    val c = GameUtil.pick(cases)
                    val opts = GameUtil.shuffle(
                        (linkedSetOf(c.ans, 0, (c.ans + 1) % c.m, (c.ans + 2) % c.m, c.m - 1) + (0 until c.m))
                            .take(4)
                            .map { "$it" }
                    )
                    PowerQuestion(
                        expr = "${c.b}^${c.e} mod ${c.m}",
                        promptKey = "power.q.mod",
                        promptVars = mapOf("m" to c.m),
                        answer = "${c.ans}",
                        options = opts,
                        tipKey = "power.tip.modPow",
                        tipVars = mapOf("b" to c.b, "e" to c.e, "m" to c.m, "r" to c.r, "ans" to c.ans),
                        check = PowerCheck(type = "mod", expected = "${c.ans}", base = c.b, exp = c.e, mod = c.m),
                    )
                } else {
                    val m = GameUtil.pick(listOf(5, 7, 9, 10))
                    val ra = GameUtil.rnd(1, minOf(4, m - 1))
                    val rb = GameUtil.rnd(1, minOf(4, m - 1))
                    val a = m * GameUtil.rnd(3, 7) + ra
                    val b = m * GameUtil.rnd(3, 7) + rb
                    val ans = (ra * rb) % m
                    val opts = GameUtil.shuffle(
                        linkedSetOf(ans, (ans + 1) % m, (ans + 2) % m, (ans + 3) % m, 0)
                            .take(4)
                            .map { "$it" }
                    )
                    PowerQuestion(
                        expr = "($a × $b) mod $m",
                        promptKey = "power.q.mod",
                        promptVars = mapOf("m" to m),
                        answer = "$ans",
                        options = opts,
                        tipKey = "power.tip.mulMod",
                        tipVars = mapOf("a" to a, "b" to b, "m" to m, "ra" to ra, "rb" to rb, "prod" to (ra * rb), "ans" to ans),
                        check = PowerCheck(type = "int", expected = "$ans"),
                    )
                }
            }

            else -> {
                val pairs = listOf(
                    7 to 3,
                    6 to 4,
                    8 to 2,
                    12 to 8,
                    15 to 5,
                    17 to 3,
                )
                val (a, b) = GameUtil.pick(pairs)
                val s = a + b
                val ans = s * s
                PowerQuestion(
                    expr = "${a}² + 2×$a×$b + ${b}²",
                    promptKey = "power.q.eval",
                    promptVars = emptyMap(),
                    answer = "$ans",
                    options = makeOpts(ans, 20),
                    tipKey = "power.tip.sqId",
                    tipVars = mapOf("a" to a, "b" to b, "s" to s, "ans" to ans),
                    check = PowerCheck(type = "int", expected = "$ans"),
                )
            }
        }
    }
}
