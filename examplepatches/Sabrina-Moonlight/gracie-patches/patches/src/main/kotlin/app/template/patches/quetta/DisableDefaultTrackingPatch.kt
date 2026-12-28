package app.template.patches.quetta

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Quetta Browser — Disable default tracking
 *
 * From gracie-quetta-v15: Part 3/4 (confirmed in code) + Pending item 0.
 *
 * A) Lft;->a(Landroid/content/Context;)V  [base]
 *    Reads three SharedPreferences, all defaulting to `true`:
 *      cloak_report_crash_enable, cloak_report_daily_enable,
 *      cloak_report_analytics_enable
 *    All three share one `const/4 vX, 0x1` default-value instruction
 *    (same register, loaded once, reused for all three getBoolean calls).
 *    Flipping that single literal to 0x0 turns off, out of the box:
 *      - the Mixpanel ingress master switch (Ll25;->b)
 *      - the daily ping (Ll25;->e)
 *      - crash reporting, and with it Firebase Analytics (ft.java enables
 *        Firebase if either analytics or daily-ping is on)
 *    Nothing else in the method is touched — a user who already flipped
 *    the setting themselves keeps whatever they chose.
 *
 * B) Lmdq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/util/HashMap;Lvth;)V
 *    [split_chrome]
 *    The yt-proxy tunnel gate reads: wx4.a("cloak_block_yt_proxy", false)
 *    i.e. allowed by default. Flipping that default to 0x1 blocks it by
 *    default (relays player-list video through the server, forwarding
 *    cookies on fallback — see list Part 4).
 *
 * Both literals are located by pattern (string-key load, then the next
 * instruction) instead of a hardcoded instruction index, so the patch
 * keeps working if a future Quetta build reorders unrelated code without
 * changing this logic.
 *
 * NOT included here (left for the next patch): favicon via
 * f.quetta.net (cp9.java always builds the URL — no default to flip at
 * this call site), account sync/login, and the AdServices/QUERY_ALL_PACKAGES
 * manifest permissions.
 */

private val QUETTA_BROWSER = Compatibility(
    packageName = "net.quetta.browser",
    name = "Quetta Browser",
    description = "Chromium-based browser published by Quetta Networks Limited.",
    apkFileType = ApkFileType.APKS_REQUIRED,
    targets = listOf(AppTarget(version = "2.2.7", versionCode = 1560295)),
)

// ---------------------------------------------------------------------------
// Fingerprints
// ---------------------------------------------------------------------------

private val ftReportFlagsFingerprint = Fingerprint(
    definingClass = "Lft;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "cloak_report_crash_enable",
        "cloak_report_daily_enable",
        "cloak_report_analytics_enable",
    ),
)

private val mdqYtProxyGateFingerprint = Fingerprint(
    definingClass = "Lmdq;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/HashMap;",
        "Lvth;",
    ),
    strings = listOf("cloak_block_yt_proxy"),
)

// ---------------------------------------------------------------------------
// Helper: find the default-value literal right after a given key string
// ---------------------------------------------------------------------------

private fun List<BuilderInstruction>.defaultValueIndexAfterKey(
    key: String,
): Int {
    val keyIndex = indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as StringReference).string == key
    }
    return if (keyIndex == -1) -1 else keyIndex + 1
}

// ---------------------------------------------------------------------------
// Patch
// ---------------------------------------------------------------------------

@Suppress("unused")
val quettaDisableDefaultTrackingPatch = bytecodePatch(
    name = "Disable default tracking",
    description = "Flips the shipped defaults so Mixpanel analytics, the daily ping, " +
        "crash reporting and the yt-proxy tunnel are off/blocked out of the box. " +
        "Settings toggles are left in place; a user can still turn things back on.",
    default = true,
) {
    compatibleWith(QUETTA_BROWSER)

    execute {
        ftReportFlagsFingerprint.method.apply {
            val defaultIndex = instructions.defaultValueIndexAfterKey("cloak_report_crash_enable")
            if (defaultIndex == -1) {
                throw PatchException("cloak_report_crash_enable key not found in Lft;->a")
            }
            val register = (instructions[defaultIndex] as OneRegisterInstruction).registerA
            replaceInstruction(defaultIndex, "const/4 v$register, 0x0")
        }

        mdqYtProxyGateFingerprint.method.apply {
            val defaultIndex = instructions.defaultValueIndexAfterKey("cloak_block_yt_proxy")
            if (defaultIndex == -1) {
                throw PatchException("cloak_block_yt_proxy key not found in Lmdq;->b")
            }
            val register = (instructions[defaultIndex] as OneRegisterInstruction).registerA
            replaceInstruction(defaultIndex, "const/4 v$register, 0x1")
        }
    }
}
