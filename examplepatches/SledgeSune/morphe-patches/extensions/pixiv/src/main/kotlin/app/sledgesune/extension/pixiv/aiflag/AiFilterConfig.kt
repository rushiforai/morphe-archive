// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.extension.pixiv.aiflag

import android.content.Context
import android.content.SharedPreferences

/** The AI flagger's settings. Reads are one volatile load; every change redraws what is on screen. */
object AiFilterConfig {
    // Same file and keys as Pixiv-Patched, so its settings carry over.
    private const val PREFS_NAME = "pixiv_ai_filter_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_HIDE_COMPLETELY = "hide_completely"
    private const val KEY_AUTO_BLOCK_ARTISTS = "auto_block_artists"
    private const val KEY_BLOCKED_USER_IDS = "blocked_user_ids"
    private const val KEY_TRUSTED_USER_IDS = "trusted_user_ids"
    private const val KEY_USER_NAMES = "user_names"
    private const val KEY_EXACT_BLOCKLIST = "exact_blocklist"
    private const val KEY_SUBSTRING_BLOCKLIST = "substring_blocklist"
    private const val KEY_WHITELIST = "whitelist"

    private val DEFAULT_EXACT_BLOCKLIST = setOf("AI", "AI Art", "AI illustration", "Generative AI")

    private val DEFAULT_SUBSTRING_BLOCKLIST = setOf(
        "AIイラスト", "AI生成", "AIart", "AI-generated", "NovelAI", "Stable Diffusion", "StableDiffusion",
        "Midjourney", "Nijijourney", "DALL-E", "Created with AI", "Flux", "AI绘画", "AI 그림"
    )

    private data class State(
        val enabled: Boolean,
        val hideCompletely: Boolean,
        val autoBlockArtists: Boolean,
        val flagged: Set<String>,
        val trusted: Set<String>,
        /** User id to artist name, for the settings page. */
        val names: Map<String, String>,
        val exact: Set<String>,
        val substring: Set<String>,
        val whitelist: Set<String>
    ) {
        val rules = AiRules(exact, substring, whitelist, flagged, trusted)
    }

    @Volatile
    private var state: State? = null

    /** True once the AI flagger patch itself is in the app; other patches share this code. */
    @Volatile
    private var installed = false

    /** Hook: jp.pxv.android.Pixiv.onCreate. */
    @JvmStatic
    fun install(context: Context) {
        installed = true
    }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun state(context: Context): State = state ?: synchronized(this) {
        state ?: prefs(context).run {
            fun set(key: String, default: Set<String> = emptySet()) = getStringSet(key, null)?.toSet() ?: default
            State(
                getBoolean(KEY_ENABLED, true),
                getBoolean(KEY_HIDE_COMPLETELY, false),
                getBoolean(KEY_AUTO_BLOCK_ARTISTS, true),
                set(KEY_BLOCKED_USER_IDS),
                set(KEY_TRUSTED_USER_IDS),
                set(KEY_USER_NAMES).associate { it.substringBefore(':') to it.substringAfter(':') },
                set(KEY_EXACT_BLOCKLIST, DEFAULT_EXACT_BLOCKLIST),
                set(KEY_SUBSTRING_BLOCKLIST, DEFAULT_SUBSTRING_BLOCKLIST),
                set(KEY_WHITELIST)
            )
        }.also { state = it }
    }

    private fun edit(context: Context, change: (State) -> State) {
        synchronized(this) {
            val old = state(context)
            val new = change(old)
            if (new == old) return
            state = new
            prefs(context).edit().apply {
                putBoolean(KEY_ENABLED, new.enabled)
                putBoolean(KEY_HIDE_COMPLETELY, new.hideCompletely)
                putBoolean(KEY_AUTO_BLOCK_ARTISTS, new.autoBlockArtists)
                // Only what changed, so untouched default tag lists can still grow in an update.
                if (new.flagged != old.flagged) putStringSet(KEY_BLOCKED_USER_IDS, new.flagged)
                if (new.trusted != old.trusted) putStringSet(KEY_TRUSTED_USER_IDS, new.trusted)
                if (new.names != old.names) putStringSet(KEY_USER_NAMES, new.names.mapTo(HashSet()) { "${it.key}:${it.value}" })
                if (new.exact != old.exact) putStringSet(KEY_EXACT_BLOCKLIST, new.exact)
                if (new.substring != old.substring) putStringSet(KEY_SUBSTRING_BLOCKLIST, new.substring)
                if (new.whitelist != old.whitelist) putStringSet(KEY_WHITELIST, new.whitelist)
            }.apply()
        }
        AiUiHelper.refresh()
    }

    /** Why [work] counts as AI, or null. Remembers the artist when Pixiv's own label says so. */
    fun check(context: Context, work: WorkInfo): AiVerdict? {
        if (!installed) return null
        val current = state(context)
        if (!current.enabled) return null
        val verdict = current.rules.verdict(work) ?: return null
        val flagged = work.userId in current.flagged
        // Only the label the artist set, not a tag: one odd tag must not flag everything they made.
        if (verdict.reason == AiReason.LABEL && current.autoBlockArtists && !flagged) {
            flagArtist(context, work.userId, work.userName)
        } else if (flagged && work.userName.isNotEmpty() && work.userId !in current.names) {
            // Artists saved by Pixiv-Patched have no name yet.
            edit(context) { it.copy(names = it.names + (work.userId to work.userName)) }
        }
        return verdict
    }

    fun getEnabled(context: Context): Boolean = state(context).enabled
    fun setEnabled(context: Context, value: Boolean) = edit(context) { it.copy(enabled = value) }

    @JvmStatic
    fun getHideCompletely(context: Context): Boolean = state(context).hideCompletely
    fun setHideCompletely(context: Context, value: Boolean) = edit(context) { it.copy(hideCompletely = value) }

    fun getAutoBlockArtists(context: Context): Boolean = state(context).autoBlockArtists
    fun setAutoBlockArtists(context: Context, value: Boolean) = edit(context) { it.copy(autoBlockArtists = value) }

    fun isFlagged(context: Context, userId: String): Boolean = userId in state(context).flagged
    fun isTrusted(context: Context, userId: String): Boolean = userId in state(context).trusted

    /** Id to name (empty when not known yet), sorted by name. */
    fun flaggedArtists(context: Context): List<Pair<String, String>> = named(state(context)) { flagged }
    fun trustedArtists(context: Context): List<Pair<String, String>> = named(state(context)) { trusted }

    private fun named(state: State, ids: State.() -> Set<String>): List<Pair<String, String>> =
        state.ids().map { it to state.names[it].orEmpty() }.sortedBy { it.second.lowercase() }

    fun flagArtist(context: Context, id: String, name: String) {
        if (id.isEmpty()) return
        edit(context) { it.copy(flagged = it.flagged + id, trusted = it.trusted - id, names = it.names + (id to name)) }
    }

    /** Never flags this artist again, not even for works with an AI label or tag. */
    fun trustArtist(context: Context, id: String, name: String) {
        if (id.isEmpty()) return
        edit(context) { it.copy(flagged = it.flagged - id, trusted = it.trusted + id, names = it.names + (id to name)) }
    }

    fun forgetArtist(context: Context, id: String) =
        edit(context) { it.copy(flagged = it.flagged - id, trusted = it.trusted - id, names = it.names - id) }

    fun clearFlaggedArtists(context: Context) =
        edit(context) { it.copy(flagged = emptySet(), names = it.names.filterKeys { id -> id in it.trusted }) }

    fun getExactBlocklist(context: Context): Set<String> = state(context).exact
    fun addExactBlocklistTag(context: Context, tag: String) = edit(context) { it.copy(exact = it.exact + tag.trim()) }
    fun removeExactBlocklistTag(context: Context, tag: String) = edit(context) { it.copy(exact = it.exact - tag) }

    fun getSubstringBlocklist(context: Context): Set<String> = state(context).substring
    fun addSubstringBlocklistTag(context: Context, tag: String) = edit(context) { it.copy(substring = it.substring + tag.trim()) }
    fun removeSubstringBlocklistTag(context: Context, tag: String) = edit(context) { it.copy(substring = it.substring - tag) }

    fun getWhitelist(context: Context): Set<String> = state(context).whitelist
    fun addWhitelistTag(context: Context, tag: String) = edit(context) { it.copy(whitelist = it.whitelist + tag.trim()) }
    fun removeWhitelistTag(context: Context, tag: String) = edit(context) { it.copy(whitelist = it.whitelist - tag) }

    fun resetDefaultTags(context: Context) = edit(context) {
        it.copy(exact = DEFAULT_EXACT_BLOCKLIST, substring = DEFAULT_SUBSTRING_BLOCKLIST, whitelist = emptySet())
    }
}
