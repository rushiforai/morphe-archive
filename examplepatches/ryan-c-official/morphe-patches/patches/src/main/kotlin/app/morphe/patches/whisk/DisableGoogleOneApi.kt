/*
 * Google Flow (com.google.android.apps.labs.whisk) - disable Google One API.
 *
 * The Google One plugin (R8: Lhtw;) registers its Pigeon BasicMessageChannels in
 * onAttachedToEngine by calling Lkqg;->at(BinaryMessenger, Lhtd;)V, which wires
 * up 9 API methods (launch, launchWithUrl, launchWithPromoApiCta, launchWithG1Cta,
 * start, initAccount, getIntervention, getInterventions, recordInterventionImpression).
 *
 * Unlike a MethodChannel plugin, there is no onMethodCall to stub. Instead, stubbing
 * onAttachedToEngine to return-void prevents all Pigeon channel registration, so every
 * Google One API call from Dart receives a MissingPluginException (which the Dart side
 * handles gracefully — the calls are already optional/upsell paths).
 *
 * ANCHORING: the handler class is the only non-Activity class that references the
 * string 'flutter_googleone' (the legacy MethodChannel name used for activity result
 * callbacks). GoogleOneFlowActivity also references it, so it is explicitly excluded.
 *
 * This patch is complementary to "Remove Google One upsells" — apply both for a
 * complete kill: the Activity UI never renders AND the Dart-facing API returns nothing.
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

private const val ON_ATTACHED = "onAttachedToEngine"
private const val GOOGLE_ONE_CHANNEL = "flutter_googleone"
private const val GOOGLE_ONE_FLOW_ACTIVITY =
    "Lcom/google/android/flutter/plugins/googleone/GoogleOneFlowActivity;"

private fun Instruction.isGoogleOneChannelString(): Boolean =
    opcode == Opcode.CONST_STRING &&
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == GOOGLE_ONE_CHANNEL

/**
 * Locates the Google One plugin class: the only class (excluding GoogleOneFlowActivity)
 * that references the 'flutter_googleone' channel string. Returns its onAttachedToEngine.
 */
private fun BytecodePatchContext.googleOnePlugin(): MutableMethod {
    var foundType: String? = null
    var count = 0

    classDefForEach { classDef: ClassDef ->
        if (count > 1) return@classDefForEach
        // Exclude GoogleOneFlowActivity — it references the string for result callbacks.
        if (classDef.type == GOOGLE_ONE_FLOW_ACTIVITY) return@classDefForEach

        // Check if this class has onAttachedToEngine AND references the channel string.
        val hasChannel = classDef.methods.any { method ->
            val impl = method.implementation ?: return@any false
            impl.instructions.any { it.isGoogleOneChannelString() }
        }
        val hasOnAttached = classDef.methods.any { it.name == ON_ATTACHED }
        if (hasChannel && hasOnAttached) {
            foundType = classDef.type
            count++
        }
    }

    check(count == 1) {
        "expected exactly one Google One plugin class, found $count — unsupported build"
    }
    val type = foundType ?: error("unreachable")
    return mutableClassDefBy(type).methods.first {
        it.name == ON_ATTACHED && it.parameterTypes.size == 1
    }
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
val disableGoogleOneApi: Patch = bytecodePatch(
    name = "Disable Google One API",
    description = "Stubs the Google One plugin's onAttachedToEngine, preventing all 9 Pigeon " +
        "API channels from registering (launch, getInterventions, recordInterventionImpression, " +
        "etc.). Dart calls receive MissingPluginException and proceed gracefully. Complementary " +
        "to 'Remove Google One upsells' which kills the Activity UI.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        val method = googleOnePlugin()
        val total = method.instructions.size
        method.removeInstructions(0, total)
        method.clearTryBlocks()
        method.addInstruction(0, "return-void")
    }
}
