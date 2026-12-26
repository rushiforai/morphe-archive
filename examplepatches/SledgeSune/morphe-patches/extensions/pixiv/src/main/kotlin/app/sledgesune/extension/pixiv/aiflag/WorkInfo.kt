package app.sledgesune.extension.pixiv.aiflag

/**
 * The parts of a Pixiv work the AI flagger looks at.
 *
 * R8 hands the work's fields new one-letter names every release (illustAiType was `w` in 6.203.0 and is `x` in
 * 6.207.0, where `w` is the series), but the generated toString() keeps the real names. So everything is read
 * from that text and nothing by field name.
 */
class WorkInfo(
    /** Pixiv's own label: 0 not stated, 1 not AI, 2 AI-generated. */
    val aiType: Int,
    val userId: String,
    val userName: String,
    /** Tags and their translations. */
    val tags: List<String>
) {
    companion object {
        private val USER = Regex(""", user=PixivUser\(id=(\d+), name=(.*?), account=""", RegexOption.DOT_MATCHES_ALL)
        private val TAG = Regex("""PixivTag\(name=(.*?), translatedName=(.*?)\)(?=, PixivTag\(|$)""")

        /** Null when [text] is not a PixivIllust or PixivNovel. */
        fun parse(text: String): WorkInfo? {
            if (!text.startsWith("PixivIllust(") && !text.startsWith("PixivNovel(")) return null
            val user = USER.find(text)
            // The last one: the title, tags and caption before it are free text.
            val aiType = text.substringAfterLast("AiType=", "").takeWhile { it.isDigit() }.toIntOrNull() ?: 0
            val tags = text.substring(user?.range?.last ?: 0)
                .substringAfter(", tags=[", "").substringBefore("], caption=")
            return WorkInfo(
                aiType,
                user?.groupValues?.get(1).orEmpty(),
                user?.groupValues?.get(2).orEmpty(),
                TAG.findAll(tags).flatMap { listOf(it.groupValues[1], it.groupValues[2]) }
                    .filter { it.isNotEmpty() && it != "null" }.toList()
            )
        }
    }
}
