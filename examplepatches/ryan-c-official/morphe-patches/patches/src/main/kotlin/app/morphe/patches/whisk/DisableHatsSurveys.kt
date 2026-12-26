/*
 * Google Flow (com.google.android.apps.labs.whisk) - disable HATS surveys.
 *
 * The app ships Google's HATS (Hat Adaptive Survey System) plugin on channel
 * 'plugins.flutter.io/hats' (R8: Lhuc;, abstract — concrete subclass Lhud;).
 * The handler dispatches presentSurvey, requestSurvey, dismiss, cancelRequest,
 * cleanUnused. When Dart requests a survey, the plugin calls HatsService.presentSurvey
 * which renders a Google Play / Hat survey overlay activity
 * (com.google.android.libraries.surveys.internal.view.SurveyActivity).
 *
 * ANCHORING: the handler class is the only class that references the string
 * 'plugins.flutter.io/hats' (the channel name, used in onAttachedToEngine for
 * channel registration — NOT in onMethodCall itself). The channel name is a
 * Dart-side string, not obfuscated by R8.
 *
 * Stubbing onMethodCall to result.success(null) means:
 *   - no survey is ever presented or requested
 *   - the SurveyActivity is never launched
 *   - Dart receives null for every survey call and proceeds normally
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
private const val HATS_CHANNEL = "plugins.flutter.io/hats"

private fun Instruction.isHatsChannelString(): Boolean =
    opcode == Opcode.CONST_STRING &&
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == HATS_CHANNEL

/**
 * Locates the HATS handler: the only class that references the channel string
 * (in any method) AND has an onMethodCall method. Returns onMethodCall.
 */
private fun BytecodePatchContext.hatsHandler(): MutableMethod {
    var foundType: String? = null
    var count = 0

    classDefForEach { classDef: ClassDef ->
        if (count > 1) return@classDefForEach

        // Check if any method in this class references the channel string.
        val hasChannel = classDef.methods.any { method ->
            val impl = method.implementation ?: return@any false
            impl.instructions.any { it.isHatsChannelString() }
        }
        // Check if this class has onMethodCall.
        val hasOnMethodCall = classDef.methods.any { it.name == ON_METHOD_CALL }

        if (hasChannel && hasOnMethodCall) {
            foundType = classDef.type
            count++
        }
    }

    check(count == 1) {
        "expected exactly one HATS handler, found $count — unsupported build"
    }
    val type = foundType ?: error("unreachable")
    return mutableClassDefBy(type).methods.first {
        it.name == ON_METHOD_CALL
    }
}

private fun MutableMethod.stubSuccessNullSafe() {
    val total = instructions.size
    removeInstructions(0, total)
    val paramCount = parameterTypes.size
    val resultReg = if (paramCount >= 2) "p2" else "p1"
    addInstruction(0, "const/16 " + resultReg + ", 0x0")
    addInstruction(1, "invoke-interface/range {" + resultReg + " .. " + resultReg + "}, Lio/flutter/plugin/common/MethodChannel\$Result;->success(Ljava/lang/Object;)V")
    addInstruction(2, "return-void")
}

@Suppress("unused")
val disableHatsSurveys: Patch = bytecodePatch(
    name = "Disable HATS surveys",
    description = "Stubs the Google HATS (Hat Adaptive Survey System) plugin. No surveys are " +
        "ever presented or requested. The SurveyActivity is never launched.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        hatsHandler().stubSuccessNullSafe()
    }
}
