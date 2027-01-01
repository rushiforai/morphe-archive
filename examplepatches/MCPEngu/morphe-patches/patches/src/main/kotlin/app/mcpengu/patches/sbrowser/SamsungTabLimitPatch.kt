package app.mcpengu.patches.sbrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import com.android.tools.smali.dexlib2.AccessFlags

private const val SAMSUNG_MEDIA_BRIDGE =
    "Lapp/mcpengu/extension/sbraccount/SamsungMediaBridge;"

/**
 * Matches MultiInstanceTabCountManager.getMaxTabCount() — the single static getter every
 * consumer of the global tab limit reads:
 *
 *  - SBrowserTabCreator (all five create* entry points) calls
 *    MultiInstanceTabCountManager.checkGlobalTabCountLimit(context), which does
 *    `getGlobalTabCount() >= getMaxTabCount()` and closes the OLDEST tab with the
 *    "Max tabs reached (99). Oldest tab closed." snackbar
 *    (string close_oldest_tab_when_reached_maximum_tab, formatted with the limit);
 *  - TabStateReader.getTabsCountExceedingMax drops saved tabs beyond the limit on
 *    session restore;
 *  - ClosedTabModelImpl trims the closed-tab list to the limit.
 *
 * Verified on 31.0.2.63: the limit is 99 (or the DebugSettings
 * pref_maximum_tab_count_limit override), set once in the manager's constructor.
 */
private val maxTabCountFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/multi_instance/MultiInstanceTabCountManager;",
    name = "getMaxTabCount",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "I",
    parameters = listOf()
)

/**
 * MediaHandler registers an AUDIO_BECOMING_NOISY BroadcastReceiver in its constructor — one
 * per tab. Android caps registered receivers at 1000 per process (ActivityManagerService
 * "Too many receivers, total of 1000"), which crashed the browser near the 930th tab once
 * the 99-tab limit was gone.
 */
private val mediaHandlerInitNoisyFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/media/MediaHandler;",
    name = "initBecomeNoisyReceiver",
    returnType = "V",
    parameters = listOf()
)

private val mediaHandlerRemoveObserversFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/media/MediaHandler;",
    name = "removeObservers",
    returnType = "V",
    parameters = listOf()
)

/**
 * Removes the 99-tab limit: Samsung Internet caps ALL tabs across every multi-instance
 * window at 99 and silently closes the oldest one with a "Max tabs reached (99). Oldest
 * tab closed." snackbar once the cap is hit.
 *
 * The patch replaces the body of {@code MultiInstanceTabCountManager.getMaxTabCount()}
 * (the single static getter every consumer reads) with {@code Integer.MAX_VALUE}, so
 * {@code getGlobalTabCount() >= getMaxTabCount()} is never true: new tabs are never
 * rejected, the oldest tab is never closed, the snackbar never shows, session restore
 * no longer drops tabs beyond the limit, and the closed-tab list is no longer trimmed
 * at 99. The LOCKED-tab limit (MAX_LOCK_TAB_COUNT = 19, a different feature) is left
 * untouched.
 */
@Suppress("unused")
val samsungUnlimitedTabsPatch = bytecodePatch(
    name = "Unlimited tabs",
    description =
        "Removes the 99-tab limit: Samsung Browser silently closes the oldest tab with " +
                "a \"Max tabs reached (99). Oldest tab closed.\" snackbar once 99 tabs are " +
                "open across all windows. This patch makes the tab limit unlimited, so new " +
                "tabs are never rejected and session restore no longer drops tabs.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        val method = maxTabCountFingerprint.match().method
        method.addInstructions(
            0,
            """
                const v0, 0x7fffffff
                return v0
            """.trimIndent()
        )

        // One shared AUDIO_BECOMING_NOISY receiver for all tabs instead of one per tab, so
        // 1000+ open tabs do not hit Android's per-process BroadcastReceiver limit.
        mediaHandlerInitNoisyFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_MEDIA_BRIDGE->registerNoisy(Ljava/lang/Object;)V
                return-void
            """.trimIndent()
        )
        mediaHandlerRemoveObserversFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_MEDIA_BRIDGE->beforeRemoveObservers(Ljava/lang/Object;)V
            """.trimIndent()
        )
    }
}
