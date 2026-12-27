/*
 * Google Flow (com.google.android.apps.labs.whisk) - disable crash reporting.
 *
 * The app ships a crash_info Flutter plugin on channel 'plugins.flutter.io/crash_info'
 * (R8: Lhrs;). The handler dispatches crashApp, crashAppDebug, and crashReportUrl.
 * While this is primarily a crash-triggering debug tool, it also feeds crash report
 * URLs back to Dart, which may route them into the telemetry pipeline.
 *
 * ANCHORING: the handler is the only class whose onMethodCall references the
 * string 'plugins.flutter.io/crash_info'. Not obfuscated.
 *
 * Stubbing to result.success(null) means crash report URLs return null and the
 * debug crash methods are no-ops. The app's UncaughtExceptionHandler (set in
 * WhiskApplication.onCreate) still catches crashes locally but the Flutter-side
 * crash_info path is dead.
 */
package app.morphe.patches.whisk

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val COMPATIBLE_PACKAGE = "com.google.android.apps.labs.whisk"
private const val ON_METHOD_CALL = "onMethodCall"
private const val CRASH_INFO_CHANNEL = "plugins.flutter.io/crash_info"

private fun Instruction.isCrashInfoChannelString(): Boolean =
    opcode == Opcode.CONST_STRING &&
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == CRASH_INFO_CHANNEL

private fun BytecodePatchContext.crashInfoHandler(): MutableMethod {
    var foundType: String? = null
    var count = 0

    classDefForEach { classDef: ClassDef ->
        if (count > 1) return@classDefForEach

        val hasChannel = classDef.methods.any { method ->
            val impl = method.implementation ?: return@any false
            impl.instructions.any { it.isCrashInfoChannelString() }
        }
        val hasOnMethodCall = classDef.methods.any { it.name == ON_METHOD_CALL }

        if (hasChannel && hasOnMethodCall) {
            foundType = classDef.type
            count++
        }
    }

    check(count == 1) {
        "expected exactly one crash_info handler, found $count — unsupported build"
    }
    val type = foundType ?: error("unreachable")
    return mutableClassDefBy(type).methods.first {
        it.name == ON_METHOD_CALL
    }
}

private fun MutableMethod.stubSuccessNullSafe() {
    // onMethodCall(MethodCall, Result) — p0=this, p1=MethodCall, p2=Result.
    // MethodChannel$Result.success(Object) takes two registers: the receiver (Result)
    // and the argument (null). const/16 + a single-register range is NOT enough — the
    // verifier rejects a 1-register invoke on a 2-arg method and the app crashes at load.
    // All target methods have >=2 locals, so v0/v1 are free. Copy the receiver into v0,
    // zero v1, and use invoke-interface/range {v0 .. v1}.
    val impl = implementation ?: error("onMethodCall has no implementation")
    val locals = impl.registerCount - parameterTypes.size - 1
    check(locals >= 2) { "expected >=2 free locals, found $locals (registers=${impl.registerCount}, params=${parameterTypes.size})" }
    removeInstructions(0, instructions.size)
    clearTryBlocks()
    addInstruction(0, "move-object/from16 v0, p2")
    addInstruction(1, "const/4 v1, 0x0")
    addInstruction(2, "invoke-interface/range {v0 .. v1}, Lio/flutter/plugin/common/MethodChannel\$Result;->success(Ljava/lang/Object;)V")
    addInstruction(3, "return-void")
}


private fun MutableMethod.clearTryBlocks() {
    val impl = this.implementation ?: return
    try {
        var cls: Class<*>? = impl::class.java
        while (cls != null) {
            try {
                val f = cls.getDeclaredField("tryBlocks")
                f.isAccessible = true
                (f.get(impl) as? MutableList<*>)?.clear()
                return
            } catch (nsf: NoSuchFieldException) {
                cls = cls.superclass
            }
        }
    } catch (e: Exception) {
        // best effort
    }
}

@Suppress("unused")
val disableCrashReporting: Patch = bytecodePatch(
    name = "Disable crash reporting",
    description = "Stubs the crash_info Flutter plugin (plugins.flutter.io/crash_info). " +
        "Crash report URLs return null and debug crash methods are no-ops. The app's " +
        "UncaughtExceptionHandler still catches crashes locally but the Flutter-side " +
        "crash_info path is dead.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        crashInfoHandler().stubSuccessNullSafe()
    }
}
