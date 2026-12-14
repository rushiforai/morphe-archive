package app.template.patches.brave.misc.promotions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.StringFilter
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.template.patches.shared.addInstructionChecked

// Since 1.101.63 these prefs are read through Chromium's wrapper (ChromeSharedPreferences.getInstance()
// .readInt / readBoolean) on the same SharedPreferences file; 1.100.62 called SharedPreferences directly.
private const val PREFS_MANAGER = "Lorg/chromium/base/shared_preferences/SharedPreferencesManager;"

/**
 * Overrides the value a method reads for [prefKey]: finds the `const-string prefKey` followed
 * closely by the SharedPreferencesManager [getter], and sets the getter's result register to
 * [value] right after its move-result.
 */
context(_: BytecodePatchContext)
private fun forcePrefRead(
    prefKey: String,
    getter: String,
    value: Int,
    definingClass: String? = null,
    strings: List<StringFilter>? = null,
) {
    val filters = listOf(
        string(prefKey),
        methodCall(
            definingClass = PREFS_MANAGER,
            name = getter,
            location = InstructionLocation.MatchAfterWithin(5),
        ),
    )
    // Fingerprint's StringFilter strings parameter is not nullable.
    val fingerprint = if (strings == null) {
        Fingerprint(definingClass = definingClass, filters = filters)
    } else {
        Fingerprint(definingClass = definingClass, strings = strings, filters = filters)
    }
    val moveResultIndex = fingerprint.instructionMatches[1].index + 1
    val method = fingerprint.method
    val register = method.getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
    // const/16 takes any 8-bit register; const/4 would fail above v15.
    method.addInstructionChecked(moveResultIndex + 1, "const/16 v$register, $value")
}

@Suppress("unused")
val hidePromotionalPromptsPatch = bytecodePatch(
    name = "Hide promotional prompts",
    description = "Hides the recurring default browser, rating and promo prompts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    execute {
        // ── 1. Default browser nag (system RoleManager dialog after 7 and 15 days) ─────────
        //  The startup check skips the whole nag when the stored day count is -1, which is
        //  Brave's own "never again" value.
        forcePrefRead(
            prefKey = "brave_default_timer_day",
            getter = "readInt",
            value = -1,
            strings = listOf(string("brave_default_app_open_counter", StringComparisonType.CONTAINS)),
        )

        // ── 2. "Rate Brave" startup dialog and Brave News feed card ────────────────────────
        //  Settings > Rate Brave opens the dialog directly and keeps working.
        //  The single parameter is matched as any object: R8 types it per build output
        //  (Context in the 1.98.60 arm64 AAB / Bravearm64Universal; an obfuscated
        //  ChromeTabbedActivity superclass in BraveMonox64, whose NTP layout field is typed
        //  ChromeTabbedActivity). qa_force_rate_dialog is referenced by this method only.
        Fingerprint(
            returnType = "Z",
            parameters = listOf("L"),
            strings = listOf(
                string("qa_force_rate_dialog", StringComparisonType.CONTAINS),
                string("next_rate_date", StringComparisonType.CONTAINS),
            ),
        ).method.returnEarly(false)

        // ── 3. Retention and Rewards promo notifications ───────────────────────────────────
        //  a(Context, Intent) only posts the notification; onReceive (tap handling) is kept.
        Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/notifications/retention/RetentionNotificationPublisher;",
            returnType = "V",
            parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
            strings = listOf(string("notification_type", StringComparisonType.CONTAINS)),
            custom = { method, _ -> method.name != "onReceive" },
        ).method.returnEarly()

        // ── 4. "Try the Brave Search widget" popup ─────────────────────────────────────────
        forcePrefRead(
            prefKey = "should_show_search_widget_promo",
            getter = "readBoolean",
            value = 0,
        )

        // ── 5. Brave VPN callout card in Settings ──────────────────────────────────────────
        forcePrefRead(
            prefKey = "brave_vpn_callout",
            getter = "readBoolean",
            value = 0,
            definingClass = "Lorg/chromium/chrome/browser/settings/BraveMainPreferencesBase;",
        )
    }
}
