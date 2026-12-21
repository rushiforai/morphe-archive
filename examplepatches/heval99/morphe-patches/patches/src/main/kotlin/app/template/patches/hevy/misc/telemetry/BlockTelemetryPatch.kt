// Ported from kveld9/kveld-morphe-patches (GPL-3.0), patches/hevy/HevyBlockTelemetryPatch.kt: the
// bytecode targets and the Sentry provider part of its manifest purge. Its permission stripping,
// WearOS service and Adjust receiver changes are not ported. getLegacyEvents now resolves an empty
// array (what the method itself returns on error) instead of null.
package app.template.patches.hevy.misc.telemetry

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HEVY
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// Push (Firebase Messaging) and purchases (RevenueCat) must keep working; nothing here touches them.

// React Native looks the bridge modules and their @ReactMethods up by name, so R8 keeps them;
// Adjust ships keep rules for its com.adjust.sdk classes.
private const val SENTRY_MODULE = "Lio/sentry/react/RNSentryModule;"
private const val ADJUST_PACKAGE_HANDLER = "Lcom/adjust/sdk/PackageHandler;"
private const val AMPLITUDE_MODULE = "Lcom/amplitude/reactnative/AmplitudeReactNativeModule;"
private const val PROMISE = "Lcom/facebook/react/bridge/Promise;"

// Sentry's auto-init is already off in the manifest (React Native starts it); these providers
// still run at process start. Their onCreate returns true at once, which leaves the same state as a
// disabled provider. This used to be a manifest edit, but any resource patch re-encodes the whole
// resource table, which renamed four long react-navigation drawable names (the header back icon)
// that React Native looks up by name. The manifest keeps these class names, so R8 does too.
internal val SENTRY_PROVIDERS = listOf(
    "Lio/sentry/android/core/SentryInitProvider;",
    "Lio/sentry/android/core/SentryPerformanceProvider;",
)

/**
 * Every concrete method [name] of [type] (all overloads, or only the one taking [parameters]);
 * throws when there is none.
 */
private fun BytecodePatchContext.methods(
    type: String,
    name: String,
    parameters: List<String>? = null,
): List<MutableMethod> =
    mutableClassDefBy(type).methods
        .filter { it.name == name && it.implementation != null }
        .filter { parameters == null || it.parameterTypes.map(CharSequence::toString) == parameters }
        .ifEmpty { throw PatchException("$type.$name(${parameters?.joinToString().orEmpty()}) not found") }

@Suppress("unused")
val blockTelemetryPatch = bytecodePatch(
    name = "Block telemetry & trackers",
    description = "Disables analytics, tracking and crash reporting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HEVY)

    execute {
        // 0. Sentry's content providers start nothing.
        SENTRY_PROVIDERS.forEach { type ->
            methods(type, "onCreate", emptyList()).forEach { it.returnEarly(true) }
        }

        // 1. Sentry: initNativeSdk(ReadableMap, Promise) resolves true, as it does after a
        // successful init, without calling SentryAndroid.init. Since 3.2.2 RNSentryModuleImpl is
        // renamed, so the bridge method that delegates to it (its only caller) is hooked instead.
        methods(SENTRY_MODULE, "initNativeSdk", listOf("Lcom/facebook/react/bridge/ReadableMap;", PROMISE)).forEach {
            it.addInstructionsChecked(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    invoke-interface {p2, v0}, $PROMISE->resolve(Ljava/lang/Object;)V
                    return-void
                """.trimIndent(),
            )
        }

        // 2. Adjust: nothing is queued and the queue is never sent.
        methods(ADJUST_PACKAGE_HANDLER, "addPackage").forEach { it.returnEarly() }
        methods(ADJUST_PACKAGE_HANDLER, "sendFirstPackage").forEach { it.returnEarly() }

        // 3. (Facebook app events: the SDK is gone from the app since 3.3.0, so nothing to flush.)

        // 4. Amplitude: the ad ID is never read and no ad ID reaches JS; the legacy-database
        // migration finds no events to upload.
        // Since 3.2.7 both ad-ID readers are inlined into the CachedInfo constructor, which skips
        // them when its "advertising ID enabled" flag (a boolean of the outer provider class, tested
        // by the first conditional branch after the read) is false: force that flag to 0.
        AmplitudeCachedInfoFingerprint.method.apply {
            val outer = parameterTypes.firstOrNull()?.toString()
                ?: throw PatchException("Amplitude CachedInfo constructor has no outer-class parameter")
            val instructions = implementation!!.instructions.toList()
            val flagIndex = instructions.indices.firstOrNull { i ->
                val insn = instructions[i]
                if (insn.opcode != Opcode.IGET_BOOLEAN) return@firstOrNull false
                val field = (insn as ReferenceInstruction).reference as FieldReference
                if (field.type != "Z" || field.definingClass != outer) return@firstOrNull false
                val branch = instructions.drop(i + 1).firstOrNull { it.opcode.name.lowercase().replace('_', '-').startsWith("if-") }
                    ?: return@firstOrNull false
                (branch as OneRegisterInstruction).registerA == (insn as TwoRegisterInstruction).registerA
            } ?: throw PatchException("Amplitude CachedInfo advertising-ID flag read not found")
            val flagRegister = (instructions[flagIndex] as TwoRegisterInstruction).registerA
            addInstructionsChecked(
                flagIndex + 1,
                "${if (flagRegister < 16) "const/4" else "const/16"} v$flagRegister, 0x0",
            )
        }
        methods(AMPLITUDE_MODULE, "getLegacyEvents", listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE)).forEach {
            it.addInstructionsChecked(
                0,
                """
                    new-instance v0, Lcom/facebook/react/bridge/WritableNativeArray;
                    invoke-direct {v0}, Lcom/facebook/react/bridge/WritableNativeArray;-><init>()V
                    invoke-interface {p3, v0}, $PROMISE->resolve(Ljava/lang/Object;)V
                    return-void
                """.trimIndent(),
            )
        }

        // 5. (Branch: the SDK is gone from the app since 3.6.0, so there is no tracking state to force.)
    }
}
