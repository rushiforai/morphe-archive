/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.fixes

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BASE_ACTIVITY = "Lcom/laurencedawson/reddit_sync/ui/activities/BaseActivity;"
private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val SDK_INT = "Landroid/os/Build\$VERSION;->SDK_INT:I"
private const val API_30 = 30

/** The install-source read needs Android 11, hence the branch to each site's fallback. */
@Suppress("unused")
val fixInstallSourcePatch = patch(
    name = "Fix install source lookup",
    description = "Avoids the startup and Sync Ultra settings crash on Android 10 and older, where the install-source check needs Android 11.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val report = InstallSourceReportFingerprint.method
        val reportCode = report.implementation!!.instructions
        // The guarded block starts at the activity lookup inside the report.
        val reportStart = reportCode.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.getReference<MethodReference>()
                ?.let { it.definingClass == BASE_ACTIVITY && it.parameterTypes.isEmpty() &&
                        it.returnType == "Landroid/app/Activity;" } == true
        }
        // The report's last map write is its own "None specified" fallback handler.
        val reportFallback = reportCode.indexOfLast { instruction ->
            val reference = instruction.getReference<MethodReference>()
            reference?.definingClass == "Ljava/util/HashMap;" && reference.name == "put"
        }
        report.addInstructions(reportStart, """
            sget t0, $SDK_INT
            const/16 t1, $API_30
            if-lt t0, t1, :no_install_source
        """, ExternalLabel("no_install_source", report.getInstruction(reportFallback)))

        val status = UltraStatusFingerprint.method
        val statusCode = status.implementation!!.instructions
        // The guarded block starts at the fragment activity lookup on the settings screen.
        val statusStart = statusCode.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.getReference<MethodReference>()
                ?.let { it.definingClass == FRAGMENT && it.parameterTypes.isEmpty() &&
                        it.returnType == "Landroidx/fragment/app/FragmentActivity;" } == true
        }
        val statusFallback = statusCode.indexOfFirst { instruction ->
            instruction.getReference<StringReference>()?.string == "None specified"
        }
        status.addInstructions(statusStart, """
            sget t0, $SDK_INT
            const/16 t1, $API_30
            if-lt t0, t1, :none_specified
        """, ExternalLabel("none_specified", status.getInstruction(statusFallback)))
    }
}
