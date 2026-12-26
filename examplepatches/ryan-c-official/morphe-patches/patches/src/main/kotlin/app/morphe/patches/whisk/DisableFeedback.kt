/*
 * Google Flow (com.google.android.apps.labs.whisk) - disable feedback channel.
 *
 * The app ships a feedback Flutter plugin on channel 'plugins.flutter.io/feedback'
 * (R8: Lhry;, with subclass Lhrz;). The handler dispatches log, screenshot,
 * categoryTag, colorTheme, productSpecificValues, and accountInUse. This feeds
 * Google's in-app feedback/product-quality pipeline.
 *
 * ANCHORING: the handler is the only class whose onMethodCall references the
 * string 'plugins.flutter.io/feedback'. Not obfuscated.
 *
 * Stubbing to result.success(null) means feedback log/screenshot calls return
 * null and the Dart side proceeds normally.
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
private const val FEEDBACK_CHANNEL = "plugins.flutter.io/feedback"

private fun Instruction.isFeedbackChannelString(): Boolean =
    opcode == Opcode.CONST_STRING &&
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == FEEDBACK_CHANNEL

private fun BytecodePatchContext.feedbackHandler(): MutableMethod {
    var foundType: String? = null
    var count = 0

    classDefForEach { classDef: ClassDef ->
        if (count > 1) return@classDefForEach

        val hasChannel = classDef.methods.any { method ->
            val impl = method.implementation ?: return@any false
            impl.instructions.any { it.isFeedbackChannelString() }
        }
        val hasOnMethodCall = classDef.methods.any { it.name == ON_METHOD_CALL }

        if (hasChannel && hasOnMethodCall) {
            foundType = classDef.type
            count++
        }
    }

    check(count == 1) {
        "expected exactly one feedback handler, found $count — unsupported build"
    }
    val type = foundType ?: error("unreachable")
    return mutableClassDefBy(type).methods.first {
        it.name == ON_METHOD_CALL
    }
}

/**
 * Stubs a void method to call result.success(null) using p-registers.
 * Uses const/16 to support methods with high .locals (p-registers may be >15).
 */
private fun MutableMethod.stubSuccessNullSafe() {
    val total = instructions.size
    removeInstructions(0, total)
    val paramCount = parameterTypes.size
    // onMethodCall(MethodCall, Result) — p0=this, p1=MethodCall, p2=Result
    val resultReg = if (paramCount >= 2) "p2" else "p1"
    addInstruction(0, "const/16 $resultReg, 0x0")
    addInstruction(1, "invoke-interface/range {$resultReg .. $resultReg}, Lio/flutter/plugin/common/MethodChannel\$Result;->success(Ljava/lang/Object;)V")
    addInstruction(2, "return-void")
}

@Suppress("unused")
val disableFeedback: Patch = bytecodePatch(
    name = "Disable feedback channel",
    description = "Stubs the feedback Flutter plugin (plugins.flutter.io/feedback). Feedback " +
        "log/screenshot calls return null. The Dart side proceeds normally.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        feedbackHandler().stubSuccessNullSafe()
    }
}
