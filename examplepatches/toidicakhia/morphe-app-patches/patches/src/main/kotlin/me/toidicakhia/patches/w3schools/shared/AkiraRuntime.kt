// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/shared/AkiraRuntime.kt
package me.toidicakhia.patches.w3schools.shared

internal data class AkiraChoiceSpec(
    val label: String,
    val value: String,
)

internal data class AkiraSubOptionSpec(
    val key: String,
    val title: String,
    val defaultBoolean: Boolean? = null,
    val defaultValue: String? = null,
    val choices: List<AkiraChoiceSpec> = emptyList(),
)

internal data class AkiraToggleSpec(
    val key: String,
    val title: String,
    val description: String,
    val category: String,
    val defaultEnabled: Boolean = true,
    val requiresReload: Boolean = false,
    val subOptions: List<AkiraSubOptionSpec> = emptyList(),
)

internal object AkiraRuntime {
    const val STORAGE_KEY = "w3s-akira-patches"
    const val HELPER_GLOBAL = "__w3sAkira"
    const val BOOTSTRAP_MARKER = "globalThis.$HELPER_GLOBAL??="

    const val KEY_UNLIMITED_ENERGY = "unlimitedEnergy"
    const val KEY_UNLOCK_CURRICULUM = "unlockCurriculum"
    const val KEY_COPY_CODE_BUTTON = "copyCodeButton"
    const val KEY_QUIZ_STUDY_HELPER = "quizStudyHelper"
    const val KEY_BYPASS_FORCED_UPDATES = "bypassForcedUpdates"
    const val KEY_HIDE_UPGRADE_PROMPTS = "hideUpgradePrompts"
    const val KEY_SKIP_ONBOARDING_TOURS = "skipOnboardingTours"
    const val KEY_UNLOCK_ADVENT_CALENDAR = "unlockAdventCalendar"
    const val KEY_ENABLE_DEV_TOOLS = "enableDevTools"
    const val KEY_FAST_STARTUP = "fastStartup"
    const val KEY_DISABLE_PUSH_PROMPTS = "disablePushPrompts"
    const val KEY_AMOLED_DARK_THEME = "amoledDarkTheme"
    const val KEY_ENABLE_PINCH_ZOOM = "enablePinchZoom"
    const val KEY_INSTANT_DIALOGUE = "instantDialogue"
    const val KEY_FOCUS_NAVIGATION = "focusNavigation"
    const val KEY_MUTE_DUEL_MUSIC = "muteDuelMusic"
    const val KEY_REMEMBER_LESSON_POSITION = "rememberLessonPosition"
    const val KEY_CUSTOM_TEXT_SIZE = "customTextSize"
    const val KEY_SKIP_COMPLETION_SCREENS = "skipCompletionScreens"
    const val KEY_REDUCE_MOTION = "reduceMotion"
    const val KEY_CUSTOM_FONT = "customFont"
    const val KEY_DEFAULT_START_TAB = "defaultStartTab"
    const val KEY_CLEAN_TOP_BAR = "cleanTopBar"
    const val KEY_CODE_THEME = "codeTheme"

    const val SUBKEY_AMOLED_PALETTE = "amoledDarkTheme.palette"
    const val SUBKEY_FOCUS_NAV_CLASH = "focusNav.clash"
    const val SUBKEY_FOCUS_NAV_LEAGUE = "focusNav.league"
    const val SUBKEY_FOCUS_NAV_CERTS = "focusNav.certs"
    const val SUBKEY_PINCH_ZOOM_MAX_SCALE = "enablePinchZoom.maxScale"
    const val SUBKEY_CUSTOM_TEXT_SCALE = "customTextSize.scale"
    const val SUBKEY_CUSTOM_FONT_UI = "customFont.ui"
    const val SUBKEY_CUSTOM_FONT_CODE = "customFont.code"
    const val SUBKEY_DEFAULT_START_TAB_ROUTE = "defaultStartTab.route"
    const val SUBKEY_CLEAN_TOP_BAR_XP = "cleanTopBar.hideXp"
    const val SUBKEY_CLEAN_TOP_BAR_STREAK = "cleanTopBar.hideStreak"
    const val SUBKEY_CLEAN_TOP_BAR_ENERGY = "cleanTopBar.hideEnergy"
    const val SUBKEY_CODE_THEME_PALETTE = "codeTheme.palette"
    const val SUBKEY_CODE_THEME_SIZE = "codeTheme.fontSize"
    const val SUBKEY_REDUCE_MOTION_MAP_SNAP = "reduceMotion.instantMapSnap"
    const val SUBKEY_SKIP_ONBOARDING_LEAGUE = "skipOnboardingTours.skipLeagueWelcome"
    const val SUBKEY_DEV_TOOLS_MAP_DEBUG = "enableDevTools.mapDebug"

    fun jsEscape(value: String): String = buildString(value.length + 8) {
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                '<' -> append("\\u003c")
                '\u2028' -> append("\\u2028")
                '\u2029' -> append("\\u2029")
                else -> append(ch)
            }
        }
    }

    /**
     * One-shot bootstrap script injected at the head of the Turbopack runtime chunk (`turbopack-*.js`).
     * Exposes `globalThis.__w3sAkira` with an O(1) in-memory cache (`g` for booleans, `v` for string
     * sub-options) and React `useSyncExternalStore` subscription hooks (`sub`/`snap`), followed by any
     * registered pre-React bootstrap snippets.
     */
    fun bootstrapScript(
        startEnabled: Boolean = true,
        snippets: Collection<String> = emptyList(),
    ): String {
        val defMaster = if (startEnabled) "!0" else "!1"
        val base = "($BOOTSTRAP_MARKER(()=>{" +
            "let k=\"$STORAGE_KEY\",d=$defMaster,c=null,l=new Set," +
            "R=()=>{if(c)return c;try{let v=JSON.parse(localStorage.getItem(k)||\"{}\");return c=v&&\"object\"==typeof v&&!Array.isArray(v)?v:{}}catch{return c={}}}," +
            "N=()=>{l.forEach(f=>{try{f()}catch{}})}," +
            "S=o=>{c=o&&\"object\"==typeof o&&!Array.isArray(o)?{...o}:{};try{localStorage.setItem(k,JSON.stringify(c))}catch{}N()};" +
            "try{globalThis.addEventListener?.(\"storage\",e=>{e?.key===k&&(c=null,N())})}catch{}" +
            "return{" +
            "g:(p,f=!0)=>{let o=R();return!1===(void 0===o.__enabled?d:o.__enabled)?!1:\"boolean\"==typeof o[p]?o[p]:f}," +
            "v:(p,f)=>{let o=R();return\"string\"==typeof o[p]?o[p]:f}," +
            "s:S,r:()=>S({}),snap:R,sub:f=>(l.add(f),()=>l.delete(f)),def:()=>d" +
            "}" +
            "})());"
        if (snippets.isEmpty()) return base
        return buildString(base.length + snippets.sumOf { it.length + 16 }) {
            append(base)
            for (snippet in snippets) {
                append("try{")
                append(snippet)
                append("}catch{}")
            }
        }
    }

    /**
     * Compact O(1) boolean call-site expression with safe fallback if evaluated before bootstrap.
     */
    fun enabledExpr(key: String, defaultEnabled: Boolean = true): String {
        val defJs = if (defaultEnabled) "!0" else "!1"
        return "(globalThis.$HELPER_GLOBAL?.g(\"${jsEscape(key)}\",$defJs)??$defJs)"
    }

    /**
     * Compact O(1) string sub-option expression with safe fallback if evaluated before bootstrap.
     */
    fun stringExpr(key: String, defaultValue: String): String {
        val escapedDef = jsEscape(defaultValue)
        return "(globalThis.$HELPER_GLOBAL?.v(\"${jsEscape(key)}\",\"$escapedDef\")??\"$escapedDef\")"
    }
}
