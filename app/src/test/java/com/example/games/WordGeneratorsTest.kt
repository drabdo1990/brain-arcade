package com.example.games

import com.example.core.AppLang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordGeneratorsTest {

    private val levels = (1..14).map { it.toDouble() }
    private val iterationsPerLevel = 200

    private fun tierOf(sk: Double): Int = when {
        sk < 4.0 -> 1
        sk < 8.0 -> 2
        else -> 3
    }

    private fun triples(lang: AppLang) = WordData.triples(lang)
    private fun emojiWords(lang: AppLang) = WordData.emojiWords(lang)
    private fun categories(lang: AppLang) = WordData.categories(lang)

    private val lookGroupsEn = listOf(
        listOf("b", "d", "p", "q"),
        listOf("m", "n", "u"),
        listOf("i", "l", "t", "j"),
        listOf("c", "e", "o", "a"),
        listOf("g", "q", "y"),
        listOf("f", "t"),
        listOf("v", "w"),
    )
    private val lookGroupsAr = listOf(
        listOf("ب", "ت", "ث", "ن", "ي"),
        listOf("ج", "ح", "خ"),
        listOf("د", "ذ"),
        listOf("ر", "ز"),
        listOf("س", "ش"),
        listOf("ص", "ض"),
        listOf("ط", "ظ"),
        listOf("ع", "غ"),
        listOf("ف", "ق"),
        listOf("ة", "ه", "ت"),
        listOf("أ", "إ", "ا"),
        listOf("ى", "ي"),
    )

    private fun checkOptions(q: WordQuestion, context: String) {
        assertEquals("Option count $context", 4, q.options.size)
        assertEquals("Duplicate options $context: ${q.options}", 4, q.options.toSet().size)
        assertTrue("answerIndex ${q.answerIndex} out of range $context", q.answerIndex in 0..3)
        assertTrue("Answer ${q.options[q.answerIndex]} not in options $context", q.options[q.answerIndex] in q.options)
    }

    @Test
    fun dataHygiene() {
        for (lang in AppLang.entries) {
            val ts = triples(lang)
            assertTrue("$lang: too few triples (${ts.size})", ts.size >= 36)
            val tokens = ts.flatMap { listOf(it.word, it.synonym, it.opposite) }
            assertEquals("$lang: a word appears in two triples", tokens.size, tokens.toSet().size)
            assertTrue("$lang: triple with invalid tier", ts.all { it.tier in 1..3 })

            val emoji = emojiWords(lang)
            assertTrue("$lang: too few emoji words (${emoji.size})", emoji.size >= 36)
            assertEquals("$lang: duplicate emoji word", emoji.size, emoji.map { it.word }.toSet().size)
            assertTrue("$lang: emoji word with invalid tier", emoji.all { it.tier in 1..3 })

            val cats = categories(lang)
            assertTrue("$lang: too few categories (${cats.size})", cats.size >= 12)
            assertEquals("$lang: duplicate category name", cats.size, cats.map { it.name }.toSet().size)
            assertTrue("$lang: category with fewer than 5 words", cats.all { it.words.size >= 5 })
            assertTrue("$lang: category with invalid tier", cats.all { it.tier in 1..3 })
            val catWords = cats.flatMap { it.words }
            assertEquals("$lang: a word is in two categories", catWords.size, catWords.toSet().size)

            for (tier in 1..3) {
                assertTrue("$lang: tier $tier has no triple", ts.any { it.tier == tier })
                assertTrue("$lang: tier $tier has no emoji word", emoji.any { it.tier == tier })
                assertTrue("$lang: tier $tier has no category", cats.any { it.tier == tier })
            }
        }
    }

    @Test
    fun missingLetter_wordReconstructionAndNoAlternativeWord() {
        for (lang in AppLang.entries) {
            val all = WordData.allWords(lang)
            for (sk in levels) {
                repeat(iterationsPerLevel) {
                    val tier = tierOf(sk)
                    val context = "[$lang @$sk]"
                    val q = MissingLetterGenerator.generate(sk, lang)

                    assertEquals("kind $context", WordKind.LETTER, q.kind)
                    assertNull("prompt must be null $context", q.prompt)
                    assertNotNull("emoji must be set $context", q.emoji)
                    checkOptions(q, context)

                    val answer = q.options[q.answerIndex]
                    assertEquals("exactly one gap $context: ${q.tiles}", 1, q.tiles.count { it == "_" })
                    val source = q.tiles.joinToString("").replace("_", answer)

                    val entry = emojiWords(lang).firstOrNull { it.word == source }
                    assertNotNull("tiles do not rebuild an EmojiWord $context: ${q.tiles}", entry)
                    entry!!
                    assertEquals("tier mismatch $context for '$source'", tier, entry.tier)
                    assertEquals("emoji mismatch $context", entry.emoji, q.emoji)
                    assertEquals("tile count mismatch $context", entry.word.length, q.tiles.size)
                    if (tier == 1) {
                        assertFalse("tier 1 blanks the first letter $context: ${q.tiles}", q.tiles[0] == "_")
                    }

                    for (distractor in q.options) {
                        if (distractor == answer) continue
                        val spelled = q.tiles.joinToString("").replace("_", distractor)
                        assertFalse(
                            "distractor '$distractor' spells another word '$spelled' $context",
                            all.contains(spelled),
                        )
                    }
                }
            }
        }
    }

    @Test
    fun missingLetter_tier2And3AlwaysOffersALookAlike() {
        for (lang in AppLang.entries) {
            val groups = if (lang == AppLang.EN) lookGroupsEn else lookGroupsAr
            for (sk in levels.filter { it >= 4.0 }) {
                repeat(iterationsPerLevel) {
                    val q = MissingLetterGenerator.generate(sk, lang)
                    val answer = q.options[q.answerIndex]
                    val answerGroups = groups.filter { answer in it }
                    if (answerGroups.isEmpty()) return@repeat
                    assertTrue(
                        "no look-alike distractor for '$answer' @$sk [$lang]: ${q.options}",
                        q.options.any { it != answer && answerGroups.any { g -> it in g } },
                    )
                }
            }
        }
    }

    private fun checkWordPair(q: WordQuestion, lang: AppLang, sk: Double, synonym: Boolean) {
        val context = "[$lang @$sk ${if (synonym) "synonym" else "opposite"}]"
        assertEquals(if (synonym) WordKind.SYNONYM else WordKind.OPPOSITE, q.kind)
        assertNull("emoji must be null $context", q.emoji)
        assertTrue("tiles must be empty $context", q.tiles.isEmpty())
        checkOptions(q, context)

        val prompt = q.prompt
        assertNotNull("prompt must be set $context", prompt)
        val triple = triples(lang).firstOrNull { it.word == prompt }
        assertNotNull("prompt '$prompt' is not a triple word $context", triple)
        triple!!

        assertEquals("tier mismatch $context", tierOf(sk), triple.tier)
        val expected = if (synonym) triple.synonym else triple.opposite
        assertEquals("answer mismatch $context", expected, q.options[q.answerIndex])
        assertFalse("answer must not equal the prompt $context", q.options[q.answerIndex] == prompt)

        val tier = tierOf(sk)
        val tierWords = triples(lang)
            .filter { it.tier == tier }
            .flatMap { listOf(it.word, it.synonym, it.opposite) }
            .toSet()
        val trap = if (tier == 3) (if (synonym) triple.opposite else triple.synonym) else null
        for ((i, option) in q.options.withIndex()) {
            assertTrue("option '$option' is not from tier $tier $context", option in tierWords)
            if (i == q.answerIndex || option == trap) continue
            assertNotEquals("distractor is the prompt's synonym $context", triple.synonym, option)
            assertNotEquals("distractor is the prompt's opposite $context", triple.opposite, option)
            assertNotEquals("distractor is the prompt $context", triple.word, option)
        }

        if (tier == 3) {
            val extra = if (synonym) triple.opposite else triple.synonym
            assertTrue("tier 3 must include '$extra' as a distractor $context", extra in q.options)
        }
    }

    @Test
    fun oppositeGenerator_answerIsOppositeNeverPrompt() {
        for (lang in AppLang.entries) for (sk in levels) {
            repeat(iterationsPerLevel) { checkWordPair(OppositeGenerator.generate(sk, lang), lang, sk, synonym = false) }
        }
    }

    @Test
    fun synonymGenerator_answerIsSynonymNeverPrompt() {
        for (lang in AppLang.entries) for (sk in levels) {
            repeat(iterationsPerLevel) { checkWordPair(SynonymGenerator.generate(sk, lang), lang, sk, synonym = true) }
        }
    }

    @Test
    fun oddWordGenerator_exactlyOneOutsideMajorityCategory() {
        for (lang in AppLang.entries) {
            val cats = categories(lang)
            for (sk in levels) {
                repeat(iterationsPerLevel) {
                    val context = "[$lang @$sk]"
                    val q = OddWordGenerator.generate(sk, lang)

                    assertEquals("kind $context", WordKind.ODD_WORD, q.kind)
                    assertNull("prompt must be null $context", q.prompt)
                    assertNull("emoji must be null $context", q.emoji)
                    assertTrue("tiles must be empty $context", q.tiles.isEmpty())
                    checkOptions(q, context)

                    val matched = q.options.map { word ->
                        val hits = cats.filter { word in it.words }
                        assertEquals("word '$word' is not in exactly one category $context", 1, hits.size)
                        hits.single()
                    }
                    assertEquals("options must span two categories $context", 2, matched.map { it.name }.toSet().size)
                    val counts = matched.groupingBy { it.name }.eachCount()
                    assertEquals("expected a 3:1 split $context: ${q.options}", listOf(1, 3), counts.values.sorted())

                    val answerCat = matched[q.answerIndex]
                    assertEquals(
                        "answer must be the odd word $context: ${q.options}",
                        1,
                        counts.getValue(answerCat.name),
                    )
                    assertTrue("all categories must match tier $context", matched.all { it.tier == tierOf(sk) })
                }
            }
        }
    }
}
