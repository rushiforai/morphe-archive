package app.morphe.extension.shared.patches.flags

import android.content.SharedPreferences

/** The curated Google Photos flags Morphe overrides, grouped by the tool they unlock. */
object PhotoFlagsRegistry {
    const val CURATED_VERSION = 2

    private const val PRESETS_LOADED_KEY = "_presets_loaded"
    private const val DEFAULT_TRIGGER_DESCRIPTION =
        "Controls features and parameters in this subsystem"

    private const val GEMINI = "🤖 Gemini & Ask Photos Search"
    private const val EDITOR = "🪄 AI Photo & Video Editor Tools"
    private const val MOTION = "🎞️ Create Tab: Motion & Animation"
    private const val NAVIGATION = "🧭 Modern Navigation & Filters"
    private const val CREATE = "🎬 Create Tab & Reels Remix Hub"
    private const val MEMORIES = "✨ Memories: Explore & Games"
    private const val AVATAR = "⭕ OneGoogle: Subscriber Avatar Rings"

    private val CATEGORY_TRIGGERS =
        linkedMapOf(
            GEMINI to
                "⚡ Triggers: Natural language photo search, conversational query engine & Gemini sparkle",
            EDITOR to
                "⚡ Triggers: Magic Editor lasso selection, AI Enhance V2 & Bluejay AI backend",
            MOTION to
                "⚡ Triggers: Animation tool card, burst loop generator & motion photo stabilizer pill",
            NAVIGATION to
                "⚡ Triggers: \"On this device\" media filter pill & local photo isolation",
            CREATE to
                "⚡ Triggers: Modern AuraTab storefront, video remix recipes & Reels-style preview cards",
            MEMORIES to
                "⚡ Triggers: Stacked Memories Explore (Video Lane) feed & Photo Puzzle mini-game card",
            AVATAR to "⚡ Triggers: Modern Blue Gemini Aura subscriber ring around avatar",
        )

    @JvmField
    val CURATED_FLAGS: List<CuratedFlag> =
        listOf(
            flag(
                "3013",
                GEMINI,
                FlagCopy(
                    "Gemini Search UI & Sparkle Indicator",
                    "Enables modern Gemini AI search interface and interactive sparkle highlights (1 = Modern fluid expand).",
                    "Gemini UI & Sparkle Physics",
                ),
                FlagDefault.Number(1L),
            ),
            flag(
                "45724258",
                GEMINI,
                FlagCopy(
                    "Ask Photos AI Natural Language Search",
                    "Ask natural conversational questions to find specific photos and memories.",
                    "Ask Photos AI Search",
                ),
                FlagDefault.On,
            ),
            flag(
                "45683689",
                EDITOR,
                FlagCopy(
                    "AI Enhance V2",
                    "Multi-stage neural network image enhancement for exposure, HDR, and detail.",
                    "AI Neural Photo Enhance",
                ),
                FlagDefault.On,
            ),
            flag(
                "45705305",
                EDITOR,
                FlagCopy(
                    "Magic Editor Gesture Lasso Selection",
                    "Circle-to-select and tap-to-select object recognition inside Magic Editor.",
                    "Magic Editor Object Lasso",
                ),
                FlagDefault.On,
            ),
            flag(
                "45753336",
                EDITOR,
                FlagCopy(
                    "Bluejay AI Model V3",
                    "Forces Bluejay AI model version 3 backend with caching for video generation.",
                    "Bluejay V3 Backend",
                ),
                FlagDefault.On,
            ),
            flag(
                "4311",
                MOTION,
                FlagCopy(
                    "Motion Photo Stabilizer & Floating Pill",
                    "Controls floating playback pill and motion video stabilization in viewer.",
                    "Motion Photo Playback Pill",
                ),
                FlagDefault.On,
            ),
            flag(
                "45694311",
                MOTION,
                FlagCopy(
                    "Motion Photo Frame Extractor",
                    "Extracts stabilized frames from motion photos for animated GIF loops.",
                    "Tool 7: Animation Card",
                ),
                FlagDefault.On,
            ),
            flag(
                "45753590",
                NAVIGATION,
                FlagCopy(
                    "On This Device Filter Pill",
                    "Adds top-bar filter button to isolate and display only photos physically stored on the device.",
                    "Local Media Filter",
                ),
                FlagDefault.On,
            ),
            flag(
                "45754248",
                CREATE,
                FlagCopy(
                    "Create Tab Master Switch",
                    "Enables the modern AuraTab Create tab on the bottom navigation bar.",
                    "AuraTab Bottom Bar",
                ),
                FlagDefault.On,
            ),
            flag(
                "45754250",
                CREATE,
                FlagCopy(
                    "Storefront Hero Banner",
                    "Displays dynamic top hero banner and interactive creation cards.",
                    "Hero Banner",
                ),
                FlagDefault.On,
            ),
            flag(
                "45774010",
                CREATE,
                FlagCopy(
                    "Storefront Suggestion Chips",
                    "Top quick-action suggestion pills for fast creation shortcuts.",
                    "Suggestion Chips",
                ),
                FlagDefault.On,
            ),
            flag(
                "45778870",
                CREATE,
                FlagCopy(
                    "Category Filter Chips",
                    "Filter creation templates by category (Video remix, Moods, etc.).",
                    "Category Chips",
                ),
                FlagDefault.On,
            ),
            flag(
                "45812600",
                CREATE,
                FlagCopy(
                    "Create Tab Tools Grid Layout",
                    "Modern grid layout for creation tools module.",
                    "Tools Grid Layout",
                ),
                FlagDefault.On,
            ),
            flag(
                "45815512",
                CREATE,
                FlagCopy(
                    "AuraTab Storefront Master Hub",
                    "Main storefront orchestrator for creative modules and tools.",
                    "Storefront Hub",
                ),
                FlagDefault.On,
            ),
            flag(
                "45815129",
                CREATE,
                FlagCopy(
                    "Made For You Carousel & Suggestions",
                    "Displays the Made For You carousel and smart suggestions.",
                    "Made For You Shelf",
                ),
                FlagDefault.On,
            ),
            flag(
                "45815130",
                CREATE,
                FlagCopy(
                    "Remix Creations & Generation Controls",
                    "Master toggle for video and photo remix generative controls.",
                    "Remix Generator",
                ),
                FlagDefault.On,
            ),
            flag(
                "45815131",
                CREATE,
                FlagCopy(
                    "Tools Module & Saved Creations Shelf",
                    "Enables tools module and saved creations shelf.",
                    "Saved Creations Shelf",
                ),
                FlagDefault.On,
            ),
            flag(
                "45852461",
                CREATE,
                FlagCopy(
                    "Remix Your Videos Section",
                    "Enables the 'Remix your videos' shelf with short-form templates.",
                    "Video Remix Shelf",
                ),
                FlagDefault.On,
            ),
            flag(
                "45852493",
                CREATE,
                FlagCopy(
                    "Remix Your Photos Section",
                    "Enables the 'Remix your photos' shelf with image restyling.",
                    "Photo Remix Shelf",
                ),
                FlagDefault.On,
            ),
            flag(
                "45856154",
                CREATE,
                FlagCopy(
                    "Reels-Style Vertical Card Layout",
                    "Vertical 9:16 short-form Reels-style cards for video remix previews.",
                    "Reels Cards Layout",
                ),
                FlagDefault.On,
            ),
            flag(
                "45856155",
                CREATE,
                FlagCopy(
                    "Video Preview Auto-Loop Player",
                    "Auto-playing looped video previews inside creation cards.",
                    "Video Loop Player",
                ),
                FlagDefault.On,
            ),
            flag(
                "45850306",
                CREATE,
                FlagCopy(
                    "Video Remix Preset: Background Swap",
                    "Neural video background replacement templates (Villa, Sunset).",
                    "Background Swap",
                ),
                FlagDefault.On,
            ),
            flag(
                "45850307",
                CREATE,
                FlagCopy(
                    "Video Remix Preset: Outfit & Style",
                    "Outfit try-on and generative style transfer templates.",
                    "Outfit Transfer",
                ),
                FlagDefault.On,
            ),
            flag(
                "45763041",
                MEMORIES,
                FlagCopy(
                    "Memories Explore (Video Lane)",
                    "Adds the stacked 'Explore' card in the Memories carousel for a personalized Reels-style swipeable feed of your videos (requires 50+ backed-up videos after sync).",
                    "Video Lane Explore Tile",
                ),
                FlagDefault.On,
                sinceVersion = 2,
            ),
            flag(
                "45762615",
                MEMORIES,
                FlagCopy(
                    "Memories Photo Puzzle (Kuma)",
                    "Adds the interactive 'Photo Puzzle — Let's play' mini-game card to the Memories carousel.",
                    "Photo Puzzle Game Card",
                ),
                FlagDefault.On,
                sinceVersion = 2,
            ),
            flag(
                "45781251",
                AVATAR,
                FlagCopy(
                    "Google One Blue Aura Ring (Gemini Style)",
                    "Enables the modern blue gradient aura ring for Google One instead of the classic 4-color multi-color ring.",
                    "Google One Blue Ring",
                ),
                FlagDefault.On,
            ),
        )

    @JvmField val FLAG_MAP: Map<String, CuratedFlag> = CURATED_FLAGS.associateBy { it.key }

    enum class FlagType {
        BOOLEAN,
        LONG,
        STRING,
        FLOAT,
    }

    /** A curated flag's value; each case fixes the flag's [FlagType]. */
    sealed interface FlagDefault {
        data object On : FlagDefault

        data class Number(val value: Long) : FlagDefault
    }

    /** The user-facing text of a flag. */
    data class FlagCopy(val title: String, val description: String, val triggerTarget: String)

    class CuratedFlag
    internal constructor(
        @JvmField val key: String,
        @JvmField val category: String,
        copy: FlagCopy,
        val default: FlagDefault,
        @JvmField val sinceVersion: Int,
    ) {
        @JvmField val title: String = copy.title
        @JvmField val description: String = copy.description
        @JvmField val triggerTarget: String = copy.triggerTarget

        @JvmField
        val type: FlagType =
            when (default) {
                FlagDefault.On -> FlagType.BOOLEAN
                is FlagDefault.Number -> FlagType.LONG
            }

        /** The boxed value Java callers read and write to SharedPreferences. */
        @JvmField
        val defaultValue: Any =
            when (default) {
                FlagDefault.On -> true
                is FlagDefault.Number -> default.value
            }
    }

    @JvmStatic
    fun getCategoryTriggerDescription(category: String?): String =
        CATEGORY_TRIGGERS[category] ?: DEFAULT_TRIGGER_DESCRIPTION

    @JvmStatic fun getCategories(): List<String> = CURATED_FLAGS.map { it.category }.distinct()

    @JvmStatic
    fun getFlagsForCategory(category: String?): List<CuratedFlag> = CURATED_FLAGS.filter {
        it.category == category
    }

    @JvmStatic
    fun applyCuratedDefaults(prefs: SharedPreferences) {
        val edit = prefs.edit()
        CURATED_FLAGS.forEach { putDefault(edit, it) }
        edit.putBoolean(PRESETS_LOADED_KEY, true)
        edit.commit()
    }

    /** Writes the defaults of flags added after [lastSeededVersion]; returns how many. */
    @JvmStatic
    fun applyCuratedDefaultsSince(prefs: SharedPreferences, lastSeededVersion: Int): Int {
        val added = CURATED_FLAGS.filter { it.sinceVersion > lastSeededVersion }
        if (added.isNotEmpty()) {
            val edit = prefs.edit()
            added.forEach { putDefault(edit, it) }
            edit.commit()
        }
        return added.size
    }

    private fun flag(
        key: String,
        category: String,
        copy: FlagCopy,
        default: FlagDefault,
        sinceVersion: Int = 1,
    ) = CuratedFlag(key, category, copy, default, sinceVersion)

    private fun putDefault(edit: SharedPreferences.Editor, flag: CuratedFlag) {
        when (val default = flag.default) {
            FlagDefault.On -> edit.putBoolean(flag.key, true)
            is FlagDefault.Number -> edit.putLong(flag.key, default.value)
        }
    }
}
