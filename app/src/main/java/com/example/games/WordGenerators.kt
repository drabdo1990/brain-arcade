package com.example.games

import com.example.core.AppLang

enum class WordKind { LETTER, OPPOSITE, SYNONYM, ODD_WORD }

data class WordQuestion(
    val kind: WordKind,
    val prompt: String?,
    val emoji: String?,
    val tiles: List<String>,
    val options: List<String>,
    val answerIndex: Int,
)

private fun wordTier(sk: Double): Int = when {
    sk < 4 -> 1
    sk < 8 -> 2
    else -> 3
}

object MissingLetterGenerator {
    private val alphabetEn = "abcdefghijklmnopqrstuvwxyz".map { it.toString() }
    private val alphabetAr = listOf(
        "ا", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر", "ز", "س", "ش", "ص",
        "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "ه", "و", "ي",
    )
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

    fun generate(sk: Double, lang: AppLang): WordQuestion {
        val tier = wordTier(sk)
        val entry = GameUtil.pick(WordData.emojiWords(lang).filter { it.tier == tier })
        val chars = entry.word.map { it.toString() }
        val gap = if (tier == 1) GameUtil.rnd(1, chars.lastIndex) else GameUtil.rnd(0, chars.lastIndex)
        val answer = chars[gap]
        val tiles = chars.toMutableList().also { it[gap] = "_" }
        val words = WordData.allWords(lang)

        fun spells(word: String) = chars.toMutableList().also { it[gap] = word }.joinToString("")
        fun allowed(letter: String) = letter != answer && !words.contains(spells(letter))

        val alphabet = if (lang == AppLang.EN) alphabetEn else alphabetAr
        val groups = if (lang == AppLang.EN) lookGroupsEn else lookGroupsAr
        val own = groups.filter { answer in it }.flatten()
        val pool = if (tier == 1 || own.isEmpty()) {
            // No look-alikes exist for this letter: any letter is as plausible, so the answer is not the odd one out.
            GameUtil.shuffle(alphabet)
        } else {
            // Start inside the answer's own look-alike group so it is never the odd letter out.
            val rest = groups.filter { answer !in it }.flatten()
            GameUtil.shuffle(own) + GameUtil.shuffle(rest)
        }
        val picked = pool.distinct().filter(::allowed).take(3)
        val distractors = (picked + GameUtil.shuffle(alphabet).filter(::allowed))
            .distinct()
            .take(3)

        val options = GameUtil.shuffle(distractors + answer)
        return WordQuestion(WordKind.LETTER, null, entry.emoji, tiles, options, options.indexOf(answer))
    }
}

private fun wordDistractors(lang: AppLang, tier: Int, triple: WordTriple, answer: String, extra: String?): List<String> {
    val ds = mutableListOf<String>()
    if (extra != null) ds.add(extra)
    val banned = setOf(triple.word, triple.synonym, triple.opposite)
    for (other in GameUtil.shuffle(WordData.triples(lang).filter { it.tier == tier })) {
        if (ds.size >= 3) break
        if (other === triple) continue
        for (cand in listOf(other.word, other.synonym, other.opposite)) {
            if (ds.size >= 3) break
            if (cand !in banned && cand != answer && cand !in ds) ds.add(cand)
        }
    }
    return ds
}

object OppositeGenerator {
    fun generate(sk: Double, lang: AppLang): WordQuestion {
        val tier = wordTier(sk)
        val triple = GameUtil.pick(WordData.triples(lang).filter { it.tier == tier })
        val answer = triple.opposite
        val ds = wordDistractors(lang, tier, triple, answer, if (tier == 3) triple.synonym else null)
        val options = GameUtil.shuffle(listOf(answer) + ds)
        return WordQuestion(WordKind.OPPOSITE, triple.word, null, emptyList(), options, options.indexOf(answer))
    }
}

object SynonymGenerator {
    fun generate(sk: Double, lang: AppLang): WordQuestion {
        val tier = wordTier(sk)
        val triple = GameUtil.pick(WordData.triples(lang).filter { it.tier == tier })
        val answer = triple.synonym
        val ds = wordDistractors(lang, tier, triple, answer, if (tier == 3) triple.opposite else null)
        val options = GameUtil.shuffle(listOf(answer) + ds)
        return WordQuestion(WordKind.SYNONYM, triple.word, null, emptyList(), options, options.indexOf(answer))
    }
}

object OddWordGenerator {
    fun generate(sk: Double, lang: AppLang): WordQuestion {
        val tier = wordTier(sk)
        val cats = WordData.categories(lang).filter { it.tier == tier }
        val majority = GameUtil.pick(cats)
        val minority = GameUtil.pick(cats.filter { it.name != majority.name })
        val odd = GameUtil.pick(minority.words)
        val options = GameUtil.shuffle(GameUtil.shuffle(majority.words).take(3) + odd)
        return WordQuestion(WordKind.ODD_WORD, null, null, emptyList(), options, options.indexOf(odd))
    }
}
