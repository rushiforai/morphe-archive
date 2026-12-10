// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/HistoryFeedAndReactionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated History feed, timestamps, Monthly Rewind, Catch Up & reactions patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (RewindScheduleJsonCodec dynamic monthly schedule unlock concept)

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.guardBooleanReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.hermes.FeedAndSocialRewriter
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Native Firebase Remote Config helper (`Lcom/locket/Locket/G;->b()Z` in 1.247.1) that reads
 * `"android_catch_up_enabled"` for the home-screen widget PendingIntent builder (`Lyf/l;->a`),
 * widget updater (`d0;->A`), and `MainActivity` intent handler.
 */
private val nativeCatchUpEnabledFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("android_catch_up_enabled"),
)

/**
 * Consolidated History feed, exact timestamps, Monthly Rewind 24/7, Catch Up deck, and History
 * reactions patch.
 *
 * Combines:
 * 1. Fix reactions in History (`PatchFeatureId.FIX_HISTORY_REACTIONS`): includes `from_memory: true`
 *    in History reaction payloads and optionally keeps emoji rain animations visible even when
 *    Android system animations are disabled (`keepReactionAnimations`).
 * 2. Exact timestamps (`PatchFeatureId.EXACT_TIMESTAMPS`): replaces fuzzy relative labels ("2h",
 *    "3d", "just now") with compact exact clock times & dates (`12h`/`24h`) across History, Catch Up,
 *    and chat, with optional per-bubble chat timestamps (`use24Hour`, `alwaysShowInChat`; defaults OFF).
 * 3. Monthly Rewind 24/7 (`PatchFeatureId.MONTHLY_REWIND_247`): unlocks Locket's Monthly Rewind
 *    video recap generator and Journal banner every day of the month.
 * 4. Unlock Catch Up deck (`PatchFeatureId.UNLOCK_CATCH_UP`): enables native widget
 *    `locket://widget?type=catchup` launch URI, JS Catch Up swipe deck & skeleton dismiss, Settings
 *    `"Catch-Up Preview"` row on release builds, and optional always-open widget tap (`alwaysOpenFromWidget`;
 *    defaults OFF).
 * 5. Double-tap to quick-react (`PatchFeatureId.DOUBLE_TAP_QUICK_REACT`, default OFF, `ToggleMode.LIVE`):
 *    double-tap any History photo or video to instantly send your chosen reaction emoji (`defaultDoubleTapEmoji`),
 *    coordinating cleanly with `VideoPlaybackControl` single-tap play/pause and speaker mute taps.
 */
@Suppress("unused")
val historyFeedAndReactionsPatch = patch(
    name = "History feed, timestamps & reactions",
    description = "Fixes History reactions (from_memory: true) and keeps emoji rain animations visible, unlocks Monthly Rewind 24/7, enables exact clock timestamps across History/Catch Up/chat (defaults OFF), unlocks the hidden Catch Up swipe deck and Settings preview (defaults OFF), and adds live Double-Tap to Quick-React on History moments (defaults OFF). [Toggle in Settings: Live / Restart / Patch-time for reactions]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val keepReactionAnimations by booleanOption(
        key = "keepReactionAnimations",
        default = true,
        title = "Keep reaction animations",
        description = "Keeps emoji rain visible even when Android system animations are disabled.",
        required = false,
    )

    val use24Hour by booleanOption(
        key = "use24Hour",
        default = false,
        title = "24-hour clock",
        description = "Format exact timestamps using 24-hour time (14:32) instead of 12-hour AM/PM (can be changed in Akira Patches settings).",
        required = false,
    )

    val alwaysShowInChat by booleanOption(
        key = "alwaysShowInChat",
        default = false,
        title = "Always show chat timestamps",
        description = "Show a timestamp on every direct-message bubble instead of hiding timestamps between closely spaced messages.",
        required = false,
    )

    val alwaysOpenFromWidget by booleanOption(
        key = "alwaysOpenFromWidget",
        default = false,
        title = "Always open Catch Up on widget tap",
        description = "Opens the Catch Up swipe deck on every home-screen widget tap, even when there are no new unread friend moments.",
        required = false,
    )

    val defaultDoubleTapEmoji by stringOption(
        key = "defaultDoubleTapEmoji",
        default = "❤️",
        title = "Double-tap reaction emoji",
        description = "Default emoji sent when double-tapping a History moment (enable Double-tap to quick-react in Akira Patches settings).",
        required = false,
    ) { value -> value == null || FeedAndSocialRewriter.isValidSingleEmoji(value) }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FIX_HISTORY_REACTIONS)
        markFeatureAppliedInMainApplication(PatchFeatureId.EXACT_TIMESTAMPS)
        markFeatureAppliedInMainApplication(PatchFeatureId.MONTHLY_REWIND_247)
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_CATCH_UP)
        markFeatureAppliedInMainApplication(PatchFeatureId.DOUBLE_TAP_QUICK_REACT)

        val resolved24h = use24Hour ?: false
        val resolvedAlwaysChat = alwaysShowInChat ?: false
        val alwaysOpen = alwaysOpenFromWidget ?: false
        val resolvedDoubleTapEmoji = defaultDoubleTapEmoji
            ?.trim()
            ?.takeIf { FeedAndSocialRewriter.isValidSingleEmoji(it) }
            ?: "❤️"

        applyPatchDefaultInMainApplication(PatchOptionId.TIMESTAMPS_24_HOUR, resolved24h.toString())
        applyPatchDefaultInMainApplication(
            PatchOptionId.TIMESTAMPS_ALWAYS_IN_CHAT,
            resolvedAlwaysChat.toString(),
        )
        applyPatchDefaultInMainApplication(PatchOptionId.CATCH_UP_ALWAYS_OPEN, alwaysOpen.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.DOUBLE_TAP_REACT_EMOJI, resolvedDoubleTapEmoji)

        // Hook native widget/MainActivity Remote Config gate so widget taps attach locket://widget?type=catchup.
        nativeCatchUpEnabledFingerprint.method.guardBooleanReturnEarly(
            PatchFeatureId.UNLOCK_CATCH_UP,
            true,
        )

        val mutations = mutableListOf<HermesMutation>(
            HermesMutation.FixHistoryReactionPayload(),
        )
        if (keepReactionAnimations ?: true) {
            mutations.add(HermesMutation.KeepReactionAnimations)
        }
        mutations.add(
            HermesMutation.ExactTimestamps(
                configKey = "createdAtString",
                use24Hour = resolved24h,
                alwaysShowInChat = resolvedAlwaysChat,
                hour12ValueKey = "hour12",
                alwaysShowInChatValueKey = "showsTimestamp",
            ),
        )
        mutations.add(
            HermesMutation.UnlockMonthlyRewind247(
                configKey = "widget_rewind_monthly_schedule",
            ),
        )
        mutations.add(
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCatchUpEnabled",
                configKey = "android_catch_up_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
        mutations.add(
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCatchUpSkeletonDismissEnabled",
                configKey = "android_catch_up_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
        mutations.add(
            HermesMutation.UnlockCatchUpPreview(
                configKey = "android_catch_up_enabled",
            ),
        )
        mutations.add(
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isCatchUpAlwaysOpenDebugActive",
                configKey = "android_catch_up_debug_always_open",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
        mutations.add(HermesMutation.CommandChannel)
        mutations.add(
            HermesMutation.DoubleTapQuickReact(
                configKey = "doubleTap",
                emojiKey = "reactionEmoji",
            ),
        )

        queueBundleMutations(
            "History feed, timestamps & reactions",
            *mutations.toTypedArray(),
        )
    }
}
