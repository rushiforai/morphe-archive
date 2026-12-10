/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.jar.Manifest

// Shared plumbing behind Zaxor Settings. Every patch with a settings row calls
// attachZaxorSettings, so whatever the page always needs (the bundle version, the update checker)
// is set up here, once per patching run, however many patches are selected.

private const val MAIN_APPLICATION = "Lcom/zing/zalo/MainApplication;"
private const val UPDATE_CHECKER_INSTALL = "$UPDATE_CHECKER->install(Landroid/content/Context;)V"
private const val ZALO_ENV_TRACKING = "$ZALO_ENV->ensureActivityTracking(Landroid/content/Context;)V"
private const val ZAXOR_LOG_INSTALL = "$ZAXOR_LOG->install(Landroid/content/Context;)V"

internal object ZaloSettingsFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/SettingV2View;",
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/widget/LinearLayout;", "Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "setting_v2_view", type = "I"),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
        fieldAccess(opcode = Opcode.SGET, name = "itemPrivacy", type = "I"),
    ),
)

/** Adds the Zaxor Settings entry for the feature behind [methodName] to Zalo's settings screen. */
internal fun attachZaxorSettings(methodName: String) {
    installZaxorCore()
    check(ZaloSettingsFingerprint.matchAll(1..1).size == 1)
    val settings = ZaloSettingsFingerprint.method
    if (settings.implementation!!.instructions.any {
        (it as? ReferenceInstruction)?.reference?.toString() ==
            "$ZAXOR_SETTINGS->$methodName(Landroid/view/View;Landroid/view/View;)V"
    }) return
    val privacyIndex = settings.implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.SGET &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "itemPrivacy"
    }
    check(privacyIndex >= 0)
    val lookup = settings.getInstruction<FiveRegisterInstruction>(privacyIndex + 1)
    check(lookup.opcode == Opcode.INVOKE_STATIC && lookup.registerCount == 2)
    val privacy = settings.getInstruction<OneRegisterInstruction>(privacyIndex + 2)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 2).opcode == Opcode.MOVE_RESULT_OBJECT)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 3).opcode == Opcode.CHECK_CAST)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 4).opcode == Opcode.IF_EQZ)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 4).registerA == privacy.registerA)
    settings.addInstructions(privacyIndex + 5, "invoke-static {v${lookup.registerC}, v${privacy.registerA}}, $ZAXOR_SETTINGS->$methodName(Landroid/view/View;Landroid/view/View;)V")
    // Shared by every patch with a settings row, so attributed to shared code rather than one patch.
    registerTouched(PatchId.CORE, settings)
}

/**
 * Once per patching run (the injected call doubles as the marker): bakes the bundle version into
 * `ZaxorBuildInfo.version()`, starts the update checker from `MainApplication.attachBaseContext` and
 * adds the browser `<queries>` the page's links need.
 */
private fun installZaxorCore() {
    val attach = mainApplicationAttachBaseContext()
    if (attach.implementation!!.instructions.any {
        (it as? ReferenceInstruction)?.reference?.toString() == UPDATE_CHECKER_INSTALL
    }) return

    bakeStringStub(ZAXOR_BUILD_INFO, "version", zaxorBundleVersion())
    // The page's GitHub/report links and the update dialog open pages through Browser.open.
    // Done here rather than as a dependsOn of every settings-row patch; idempotent like browserQueriesPatch.
    addBrowserQueries()

    // Right after the super call; after the bug log's install when that is already there, so
    // anything the checker logs at startup goes straight to the log file.
    var index = attachBaseContextSuperIndex(attach) + 1
    if ((attach.implementation!!.instructions.getOrNull(index) as? ReferenceInstruction)?.reference?.toString() == ZAXOR_LOG_INSTALL) {
        index++
    }
    attach.addInstructions(
        index,
        """
            invoke-static {p0}, $ZALO_ENV_TRACKING
            invoke-static {p0}, $UPDATE_CHECKER_INSTALL
        """.trimIndent(),
    )
    registerTouched(PatchId.CORE, attach)
}

/**
 * Verifies none of [watchedRegs] are overwritten by any narrow or 64-bit wide destination register
 * write across [insns] (catches both `setsRegister` on `r` and `setsWideRegister` on `r - 1`).
 */
internal fun assertRegistersNotWritten(
    insns: List<Instruction>,
    watchedRegs: IntArray,
    contextLabel: String,
) {
    for (insn in insns) {
        val writesNarrow = insn.opcode.setsRegister()
        val writesWide = insn.opcode.setsWideRegister()
        if (!writesNarrow && !writesWide) continue
        if (insn !is OneRegisterInstruction) continue
        val dst = insn.registerA
        for (watched in watchedRegs) {
            if (dst == watched || (writesWide && dst + 1 == watched)) {
                error("$contextLabel overwrites parameter register v$watched via ${insn.opcode} v$dst")
            }
        }
    }
}

/** `MainApplication.attachBaseContext(Context)`, where Zaxor's startup hooks go. */
internal fun mainApplicationAttachBaseContext(): MutableMethod =
    mutableClassDefBy(MAIN_APPLICATION).methods.single {
        it.name == "attachBaseContext" && it.parameterTypes == listOf("Landroid/content/Context;") && it.returnType == "V"
    }

/** Index of the `invoke-super ...attachBaseContext` call in [attach]. */
internal fun attachBaseContextSuperIndex(attach: MutableMethod): Int {
    val superIndex = attach.implementation!!.instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_SUPER &&
            ((instruction as ReferenceInstruction).reference as? MethodReference)?.name == "attachBaseContext"
    }
    check(superIndex >= 0) { "MainApplication.attachBaseContext super call not found" }
    return superIndex
}

/** Reads the bundle version from this patch bundle's own jar manifest. */
private fun zaxorBundleVersion(): String = runCatching {
    val loader = ZaxorCoreMarker::class.java.classLoader
    loader.getResources("META-INF/MANIFEST.MF").toList().firstNotNullOfOrNull { url ->
        url.openStream().use { stream ->
            Manifest(stream).mainAttributes.takeIf {
                val name = it.getValue("Name")
                name == "KazeXor Patches" || name == "Zaxor Patches"
            }?.getValue("Version")
        }
    }
}.getOrNull() ?: "unknown"

private object ZaxorCoreMarker
