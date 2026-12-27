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
