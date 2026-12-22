package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

private const val PATCH = "Disable crash reporting"
private const val HANDLER_WRAPPER = "Lcom/cloudflare/app/domain/bugreporting/UncaughtExceptionHandlerWrapper;"
private const val ZENDESK_SERVICE = "Lcom/cloudflare/app/domain/bugreporting/zendesk/ZendeskService;"

@Suppress("unused")
val disableCrashReportingPatch = patch(
    name = PATCH,
    description = "Skips the Crashlytics block in the uncaught exception wrapper and no-ops the Zendesk support entry points.",
    default = true,
) {
    compatibleWith(WARP_COMPATIBILITY)

    execute {
        val wrapperClass = mutableClassDefBy(HANDLER_WRAPPER)
        val handler = wrapperClass.methods.firstOrNull {
            it.name == "uncaughtException" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 2
        } ?: throw PatchException("$PATCH: UncaughtExceptionHandlerWrapper.uncaughtException not found")

        // The delegate call starts at the original cond_69 label (field d).
        val instructions = handler.implementation!!.instructions
        val delegateIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("->d:Ljava/lang/Thread\$UncaughtExceptionHandler;")
        }
        if (delegateIndex < 0) {
            throw PatchException("$PATCH: delegate handler field load not found")
        }
        handler.addInstructions(
            0,
            "goto :cond_69",
            ExternalLabel("cond_69", delegateIndex),
        )

        val zendeskClass = mutableClassDefBy(ZENDESK_SERVICE)
        val entryPoints = zendeskClass.methods.filter { method ->
            method.returnType == "V" && (
                (method.name == "c" && method.parameterTypes.size == 1 &&
                    method.parameterTypes[0] == "Landroid/content/Context;") ||
                    (method.name == "b" && method.parameterTypes.size == 2 &&
                        method.parameterTypes[0] == "Landroid/content/Context;" &&
                        method.parameterTypes[1] == "Lzendesk/configurations/Configuration;")
                )
        }
        if (entryPoints.isEmpty()) {
            throw PatchException("$PATCH: ZendeskService entry points not found")
        }
        for (method in entryPoints) {
            method.addInstructions(0, "return-void")
        }
    }
}
