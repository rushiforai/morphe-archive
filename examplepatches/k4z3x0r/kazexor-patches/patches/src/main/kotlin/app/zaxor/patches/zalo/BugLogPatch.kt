/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val LOCATION_PICKER_VIEW = "Lcom/zing/zalo/ui/picker/location/LocationPickerView;"
private const val OSM_PICKER = "Lapp/zaxor/extension/zalo/backup/OsmLocationPicker;"
private const val FRIEND_ALERTS = "Lapp/zaxor/extension/zalo/privacy/UnfriendDetector;"
private const val REQUEST_LIST_VIEW = "Lcom/zing/zalo/ui/zviews/RequestFriendView;"
private const val DEFAULT_FEEDBACK_ENDPOINT = "https://zaxor-feedback.k4z3x0r.workers.dev/v1/report"

/**
 * Zalo posts a friend request notification only when the push carries {@code notify=1}. The push
 * handler is the one place that reads that flag and then checks whether the request list is open.
 * Optional: a build that no longer matches keeps Zalo's own behaviour.
 */
private fun hookFriendRequestNotify() {
    val hits = mutableListOf<Pair<String, Method>>()
    classDefForEach { cls ->
        cls.methods.forEach { method ->
            if (notifyFlagIndex(method) != null) hits += cls.type to method
        }
    }
    val (type, method) = hits.singleOrNull() ?: run {
        java.util.logging.Logger.getLogger("KazeXor").warning("Friend request alert hook skipped: ${hits.size} matches.")
        return
    }
    val target = mutableClassDefBy(type).methods.single { MethodUtil.methodSignaturesMatch(it, method) }
    val gate = notifyFlagIndex(target)!!
    val register = (target.implementation!!.instructions.elementAt(gate - 1) as OneRegisterInstruction).registerA
    target.addInstructions(
        gate,
        """
            invoke-static/range {v$register .. v$register}, $FRIEND_ALERTS->friendRequestNotify(I)I
            move-result v$register
        """.trimIndent(),
    )
}

/** Index of the {@code if-ne} that follows {@code optInt("notify")} and precedes the request list screen. */
private fun notifyFlagIndex(method: Method): Int? {
    val code = method.implementation?.instructions?.toList() ?: return null
    return code.indices.firstOrNull { i ->
        i >= 4 && code[i].opcode == Opcode.IF_NE && code[i - 1].opcode == Opcode.MOVE_RESULT &&
            ((code[i - 2] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "optInt" &&
            (code.getOrNull(i + 1) as? ReferenceInstruction)?.reference.toString() == REQUEST_LIST_VIEW &&
            (i - 5..i - 3).any { j -> ((code.getOrNull(j) as? ReferenceInstruction)?.reference as? StringReference)?.string == "notify" }
    }
}

@Suppress("unused")
val bugLogPatch = patch(
    name = "Zalo Core & Aurora Hub",
    description = "[11 Features] • ARM64 ELF64 Native Signature Fix • Aurora v7.0 Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios & Undo • 1-Tap Safe Mode • Live Hook Health & Crash Flight Recorder • Opt-In Aurora Update Radar • Portable .kxprof Backup • Safe Category-Scoped Cache Sweeper • Chat Media Cache Breakdown • Optional Dev Tools Menu",
    default = true,
) {
    val feedbackEndpoint by stringOption(
        key = "feedbackEndpoint",
        default = DEFAULT_FEEDBACK_ENDPOINT,
        title = "Feedback gateway URL",
        description = "Cloudflare Worker endpoint for 1-tap bug reports & feedback.",
    )

    compatibleWith(ZALO_COMPATIBILITY)
    category("06 · Ads, Telemetry & System")

    dependsOn(nativeSignaturePatch, restoreDevToolsMenuPatch, chatMediaCacheBreakdownPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.BUG_LOG, selfReportedHook = true)
        // A dependency, so always applied with this patch; it only edits the native library, so it does not register itself.
        registerApplied(PatchId.NATIVE_SIGNATURE_FIX)

        // Install as early as possible in every process, right after the base context is attached,
        // so crashes during Application.onCreate are captured too. The bundle version in the log
        // header comes from ZaxorBuildInfo, baked by the shared settings code.
        val attach = mainApplicationAttachBaseContext()
        val superIndex = attachBaseContextSuperIndex(attach)
        attach.addInstructions(superIndex + 1, "invoke-static {p0}, $ZAXOR_LOG->install(Landroid/content/Context;)V")
        // install() logs this patch's breadcrumb itself; a crash in this method is still attributed.
        registerTouched(PatchId.BUG_LOG, attach)

        attachZaxorSettings("attachBugLog")

        // The OSM map's Send button delivers through this screen. Optional: without it only Copy link shows.
        mutableClassDefByOrNull(LOCATION_PICKER_VIEW)?.methods
            ?.single { it.name == "<init>" && it.parameterTypes.isEmpty() }
            ?.let { init ->
                app.zaxor.patches.shared.insertSafeReturnVoidHook(
                    init,
                    "invoke-static/range {p0 .. p0}, $OSM_PICKER->onPickerCreated(Ljava/lang/Object;)V",
                    "OSM location send",
                    0,
                )
            }

        hookFriendRequestNotify()

        val customEndpoint = feedbackEndpoint?.trim().orEmpty()
        if (customEndpoint.isNotEmpty() && customEndpoint != DEFAULT_FEEDBACK_ENDPOINT) {
            mutableClassDefBy(FEEDBACK_REPORTER)
                .methods.single { it.name == "endpoint" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }
                .returnEarly(customEndpoint)
        }
    }

    // Runs after every patch's execute block: bake which patches were applied, which Zalo methods
    // they modified, and their hook breadcrumbs.
    finalize {
        bakeBugLogRegistry()
    }
}
