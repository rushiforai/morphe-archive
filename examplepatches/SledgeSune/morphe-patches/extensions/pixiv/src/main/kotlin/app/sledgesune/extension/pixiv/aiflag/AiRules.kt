package app.sledgesune.extension.pixiv.aiflag

enum class AiReason { LABEL, TAG, ARTIST }

/** Why a work is flagged; [tag] is the matching tag for [AiReason.TAG]. */
class AiVerdict(val reason: AiReason, val tag: String = "")

/** Decides whether a work is AI. Plain data in, plain data out, so it can be unit tested. */
class AiRules(
    exact: Set<String>,
    keywords: Set<String>,
    whitelist: Set<String>,
    private val flaggedArtists: Set<String>,
    private val trustedArtists: Set<String>
) {
    private val exact = exact.mapTo(HashSet()) { it.lowercase() }
    private val keywords = keywords.map { it.lowercase() }
    private val whitelist = whitelist.mapTo(HashSet()) { it.lowercase() }

    fun verdict(work: WorkInfo): AiVerdict? {
        if (work.userId in trustedArtists) return null
        if (work.tags.any { it.lowercase() in whitelist }) return null
        if (work.aiType == 2) return AiVerdict(AiReason.LABEL)
        work.tags.firstOrNull(::matches)?.let { return AiVerdict(AiReason.TAG, it) }
        return if (work.userId in flaggedArtists) AiVerdict(AiReason.ARTIST) else null
    }

    private fun matches(tag: String): Boolean {
        val text = tag.lowercase()
        if (text in exact) return true
        return keywords.any { containsWord(text, it) } && !DENIAL.containsMatchIn(text)
    }

    /** A Latin keyword must not start inside another word: "Influx" is not "Flux", "SAIイラスト" is not "AIイラスト". */
    private fun containsWord(text: String, keyword: String): Boolean {
        if (keyword.isEmpty()) return false
        var at = text.indexOf(keyword)
        while (at >= 0) {
            if (keyword[0] !in 'a'..'z' || at == 0 || text[at - 1] !in 'a'..'z') return true
            at = text.indexOf(keyword, at + 1)
        }
        return false
    }

    private companion object {
        /** Tags that say the work is NOT AI, such as "AI生成ではありません" or "not AI-generated". */
        val DENIAL = Regex(
            "不使用|未使用|使用していない|使ってない|不是|禁止|反対|[非反无無]ai|では?(な|ありません)|じゃ(な|ありません)" +
                "|아님|아닙|금지|(^|[^a-z])(no|not|non|anti|without)[ _-]*ai"
        )
    }
}
