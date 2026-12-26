/*
 * Google Flow (com.google.android.apps.labs.whisk) - disable push notifications.
 *
 * The app ships the Google Notifications Platform (Chime/GNP) push messaging plugin
 * on channel 'plugins.flutter.io/push_messaging' (R8: Lhst;) with a companion inbox
 * channel 'plugins.flutter.io/push_messaging_inbox'. The handler dispatches 30+ methods
 * including init, registerAccounts, registerActionConfig, registerDevicePayload,
 * getInboxNotifications, createLocalNotification, etc.
 *
 * ANCHORING: the handler is the only class whose onMethodCall references both
 * 'plugins.flutter.io/push_messaging' and 'plugins.flutter.io/push_messaging_inbox'.
 * These are Dart-side channel name strings, not obfuscated by R8.
 *
 * Stubbing onMethodCall to result.success(null) means:
 *   - no device payload registration
 *   - no action config registration
 *   - no inbox fetch
 *   - no local notification creation
 *   - the Dart side gets null (empty) for every push-related call
 *
 * The FCM/Chime receivers remain registered in the manifest but never receive
 * work because the plugin never initializes. No crash — the Dart side handles
 * MissingPluginException and null responses gracefully.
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

private val PUSH_CHANNELS = setOf(
    "plugins.flutter.io/push_messaging",
    "plugins.flutter.io/push_messaging_inbox",
)

private fun Instruction.isPushChannelString(): Boolean =
    opcode == Opcode.CONST_STRING &&
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string in PUSH_CHANNELS

private fun BytecodePatchContext.pushMessagingHandler(): MutableMethod {
    var foundType: String? = null
    var count = 0

    classDefForEach { classDef: ClassDef ->
        if (count > 1) return@classDefForEach

        val hasChannel = classDef.methods.any { method ->
            val impl = method.implementation ?: return@any false
            impl.instructions.filter { it.isPushChannelString() }
                .map { ((it as ReferenceInstruction).reference as StringReference).string }
                .toSet().size >= 2
        }
        val hasOnMethodCall = classDef.methods.any { it.name == ON_METHOD_CALL }

        if (hasChannel && hasOnMethodCall) {
            foundType = classDef.type
            count++
        }
    }

    check(count == 1) {
        "expected exactly one push messaging handler, found $count — unsupported build"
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
val disablePushNotifications: Patch = bytecodePatch(
    name = "Disable push notifications",
    description = "Stubs the Google Notifications Platform (Chime/GNP) push messaging plugin. " +
        "No device registration, no inbox fetch, no local notification creation. FCM/Chime " +
        "receivers remain in the manifest but never receive work. The Dart side handles null " +
        "responses gracefully.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        pushMessagingHandler().stubSuccessNullSafe()
    }
}
