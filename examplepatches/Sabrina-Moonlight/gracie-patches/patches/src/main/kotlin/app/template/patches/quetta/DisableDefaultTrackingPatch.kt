package app.template.patches.quetta

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Quetta Browser — privacy defaults + setup/help toggles off
 *
 * A) Lft;->a — shared const/4 default for crash/daily/analytics → 0
 * B) Lwn1;->b — crash-enable getBoolean default → 0 (welcome left check)
 * C) Lmdq;->b — yt-proxy blocked by default
 * D) Lrm5;->a — welcome analytics selected-state default → 0
 * E) Luc5;->u1 — Help improve shared const true → 0
 * F) Lx7o;->f — setup sheet shared const true → 0
 */
private val QUETTA_BROWSER = Compatibility(
    packageName = "net.quetta.browser",
    name = "Quetta Browser",
    description = "Chromium-based browser published by Quetta Networks Limited.",
    apkFileType = ApkFileType.APKS_REQUIRED,
    targets = listOf(AppTarget(version = "2.2.7", versionCode = 1560295)),
)


private val wn1PrefsInitFingerprint = Fingerprint(
    definingClass = "Lwn1;",
    name = "a",
    returnType = "Landroid/content/SharedPreferences;",
    parameters = listOf("Landroid/content/Context;"),
)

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

private val wn1CrashDefaultFingerprint = Fingerprint(
    definingClass = "Lwn1;",
    name = "b",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("cloak_report_crash_enable"),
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

private val rm5WelcomeFlagsFingerprint = Fingerprint(
    definingClass = "Lrm5;",
    name = "a",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("cloak_report_analytics_enable", "welcome"),
)

private val uc5HelpImproveFingerprint = Fingerprint(
    definingClass = "Luc5;",
    name = "u1",
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf(
        "cloak_report_analytics_enable",
        "cloak_report_daily_enable",
    ),
)

private val x7oSetupSheetFingerprint = Fingerprint(
    definingClass = "Lx7o;",
    name = "f",
    returnType = "Ldif;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ldif;",
        "Lorg/chromium/chrome/browser/tab/Tab;",
        "Lkbh;",
    ),
    strings = listOf(
        "cloak_report_analytics_enable",
        "cloak_block_yt_proxy",
    ),
)

private fun List<BuilderInstruction>.defaultValueIndexAfterKey(key: String): Int {
    val keyIndex = indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as StringReference).string == key
    }
    return if (keyIndex == -1) -1 else keyIndex + 1
}

private fun List<BuilderInstruction>.constTrueNearKey(key: String, window: Int = 12): Int {
    val keyIndex = indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as StringReference).string == key
    }
    if (keyIndex == -1) return -1
    val after = keyIndex + 1
    if (after < size && this[after].opcode == Opcode.CONST_4) {
        if ((this[after] as NarrowLiteralInstruction).narrowLiteral == 1) return after
    }
    val from = (keyIndex - window).coerceAtLeast(0)
    for (i in from until keyIndex) {
        if (this[i].opcode == Opcode.CONST_4 &&
            (this[i] as NarrowLiteralInstruction).narrowLiteral == 1
        ) {
            return i
        }
    }
    return -1
}

private fun List<BuilderInstruction>.firstConstTrueForRegister(register: Int): Int =
    indexOfFirst {
        it.opcode == Opcode.CONST_4 &&
            (it as OneRegisterInstruction).registerA == register &&
            (it as NarrowLiteralInstruction).narrowLiteral == 1
    }

@Suppress("unused")
val quettaDisableDefaultTrackingPatch = bytecodePatch(
    name = "Disable default tracking",
    description = "Turns off analytics, crash reports and related data sharing by default, " +
        "and keeps the Setup and Help improve switches off.",
    default = true,
) {
    compatibleWith(QUETTA_BROWSER)

    execute {

        // Every access to cloak SharedPreferences: force tracking keys false
        wn1PrefsInitFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            const-string v1, "cloak_preferences"
            invoke-virtual {p0, v1, v0}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v0
            invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v1
            const-string v2, "cloak_report_crash_enable"
            const/4 v3, 0x0
            invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
            const-string v2, "cloak_report_daily_enable"
            invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
            const-string v2, "cloak_report_analytics_enable"
            invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
            invoke-interface {v1}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
            sput-object v0, Lwn1;->a:Landroid/content/SharedPreferences;
            return-object v0
            """,
        )

        // Crash helper always false
        wn1CrashDefaultFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return v0
            """,
        )
        // A) Base report-flag defaults — shared const/4 after crash key
        ftReportFlagsFingerprint.method.apply {
            val defaultIndex = instructions.defaultValueIndexAfterKey("cloak_report_crash_enable")
            if (defaultIndex == -1) {
                throw PatchException("cloak_report_crash_enable key not found in Lft;->a")
            }
            val ins = instructions[defaultIndex]
            if (ins.opcode != Opcode.CONST_4) {
                throw PatchException("expected const/4 after cloak_report_crash_enable in Lft;->a")
            }
            val register = (ins as OneRegisterInstruction).registerA
            replaceInstruction(defaultIndex, "const/4 v$register, 0x0")
        }

        // B) wn1.b already force-returned false above

        // C) yt-proxy blocked by default
        mdqYtProxyGateFingerprint.method.apply {
            val defaultIndex = instructions.defaultValueIndexAfterKey("cloak_block_yt_proxy")
            if (defaultIndex == -1) {
                throw PatchException("cloak_block_yt_proxy key not found in Lmdq;->b")
            }
            val register = (instructions[defaultIndex] as OneRegisterInstruction).registerA
            replaceInstruction(defaultIndex, "const/4 v$register, 0x1")
        }

        // D) Welcome analytics selected view
        rm5WelcomeFlagsFingerprint.method.apply {
            val idx = instructions.constTrueNearKey("cloak_report_analytics_enable")
            if (idx == -1) {
                throw PatchException("const/4 true for cloak_report_analytics_enable not found in Lrm5;->a")
            }
            val register = (instructions[idx] as OneRegisterInstruction).registerA
            replaceInstruction(idx, "const/4 v$register, 0x0")
        }

        // E) Help improve Quetta page
        uc5HelpImproveFingerprint.method.apply {
            val idx = instructions.firstConstTrueForRegister(4)
            if (idx == -1) {
                throw PatchException("const/4 v4, 0x1 not found in Luc5;->u1")
            }
            replaceInstruction(idx, "const/4 v4, 0x0")
        }

        // F) Setup / services sheet
        x7oSetupSheetFingerprint.method.apply {
            val idx = instructions.firstConstTrueForRegister(11)
            if (idx == -1) {
                val near = instructions.constTrueNearKey("cloak_report_analytics_enable", 40)
                if (near == -1) {
                    throw PatchException("const/4 true default not found in Lx7o;->f")
                }
                val register = (instructions[near] as OneRegisterInstruction).registerA
                replaceInstruction(near, "const/4 v$register, 0x0")
            } else {
                replaceInstruction(idx, "const/4 v11, 0x0")
            }
        }
    }
}
