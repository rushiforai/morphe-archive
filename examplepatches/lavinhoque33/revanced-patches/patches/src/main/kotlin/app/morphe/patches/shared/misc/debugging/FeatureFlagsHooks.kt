/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * Modified by lavin33, 2026-12-04
 * https://github.com/MorpheApp/morphe-patches/pull/2638
 * https://github.com/MorpheApp/morphe-patches/pull/4416
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.patches.shared.misc.debugging

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.parametersMatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.string
import app.morphe.patcher.util.cloneParameters
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.Utils.printInfo
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Feature flag hooks shared by YouTube and YouTube Music.
 * The extension class is app agnostic: it only needs the flag id and the value the app read.
 */
internal const val FEATURE_FLAGS_EXTENSION_CLASS = "Lapp/morphe/extension/shared/patches/EnableDebuggingPatch;"

private const val BOOLEAN_HOOK = "$FEATURE_FLAGS_EXTENSION_CLASS->isBooleanFeatureFlagEnabled(ZJ)Z"
internal const val DOUBLE_HOOK = "$FEATURE_FLAGS_EXTENSION_CLASS->isDoubleFeatureFlagEnabled(DJD)D"
internal const val LONG_HOOK = "$FEATURE_FLAGS_EXTENSION_CLASS->isLongFeatureFlagEnabled(JJJ)J"
private const val STRING_HOOK = "$FEATURE_FLAGS_EXTENSION_CLASS->isStringFeatureFlagEnabled" +
        "(Ljava/lang/String;JLjava/lang/String;)Ljava/lang/String;"
private const val BOOTSTRAP_HOOK = "$FEATURE_FLAGS_EXTENSION_CLASS->isBootstrapFeatureFlagEnabled(JI)J"

/**
 * Class of the experiment flag accessors. Its proto accessors parse flags with this string.
 */
internal object ExperimentFlagUtilFingerprint : Fingerprint(
    returnType = "L",
    filters = listOf(
        string("Unable to parse proto typed experiment flag: ")
    ),
    custom = { method, _ ->
        AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                (parametersMatch(
                    method.parameters,
                    listOf("L", "J", "[B")
                ) || parametersMatch(
                    method.parameters,
                    listOf("L", "J")
                ) || parametersMatch( // 21.35+
                    method.parameters,
                    listOf("J", "[B")
                ) || parametersMatch( // 21.41+ indexed store.
                    method.parameters,
                    listOf("I", "J", "[B")
                ))
    }
)

/**
 * Bootstrap store. Bit packed flags saved to disk and read on startup,
 * before the server config is loaded. Server flags are copied to it when a config is applied.
 */
internal object BootstrapStoreSerializeFingerprint : Fingerprint(
    filters = listOf(
        string("!serialize")
    )
)

/**
 * All bootstrap store reads use this method. The parameter is the packed flag id.
 */
internal object BootstrapStoreReadFingerprint : Fingerprint(
    classFingerprint = BootstrapStoreSerializeFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "J",
    parameters = listOf("I")
)

private fun MutableMethod.firstLongParameterRegister(): Int {
    // Parameter types can be CharSequence objects that are not Strings.
    val types = parameterTypes.map { it.toString() }
    val longIndex = types.indexOf("J")
    check(longIndex >= 0) { "Method has no long parameter: $this" }

    return p0Register +
            (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
            types.take(longIndex).sumOf { if (it == "J" || it == "D") 2 else 1 }
}

/**
 * @return If the accessor takes a default value after the flag.
 *         Accessors without one fall back to zero or an empty string.
 */
internal fun MutableMethod.hasDefaultValueParameter(): Boolean {
    val types = parameterTypes.map { it.toString() }

    return types.indexOf("J") < types.lastIndex
}

context(_: BytecodePatchContext)
internal fun overrideBooleanFeatureValue(method: MutableMethod) {
    method.cloneParameters().apply {
        val longParameter1 = firstLongParameterRegister()
        val longParameter2 = longParameter1 + 1

        findInstructionIndicesReversedOrThrow(Opcode.RETURN).forEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            addInstructionsAtControlFlowLabel(
                index,
                """ 
                    invoke-static { v$register, v$longParameter1, v$longParameter2 }, $BOOLEAN_HOOK
                    move-result v$register
                """
            )
        }
    }
}

/**
 * @param hasDefaultParameter If the accessor has a default value parameter
 *                            after the flag. Accessors without one default to zero.
 */
context(_: BytecodePatchContext)
internal fun overrideWideFeatureValue(
    method: MutableMethod,
    extensionMethod: String,
    hasDefaultParameter: Boolean = true
) {
    method.cloneParameters().apply {
        val longParameter = firstLongParameterRegister()
        val setDefaultValue = if (hasDefaultParameter) {
            "move-wide/from16 v4, v${longParameter + 2}"
        } else {
            "const-wide/16 v4, 0x0"
        }

        findInstructionIndicesReversedOrThrow(Opcode.RETURN_WIDE).forEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            addInstructionsAtControlFlowLabel(
                index,
                """
                    move-wide/from16 v0, v$register
                    move-wide/from16 v2, v$longParameter
                    $setDefaultValue
                    invoke-static/range { v0 .. v5 }, $extensionMethod
                    move-result-wide v$register
                """
            )
        }
    }
}

/**
 * @param hasDefaultParameter If the accessor has a default value parameter
 *                            after the flag. Accessors without one default to an empty string.
 */
context(_: BytecodePatchContext)
internal fun overrideStringFeatureValue(method: MutableMethod, hasDefaultParameter: Boolean = true) {
    method.cloneParameters().apply {
        val longParameter = firstLongParameterRegister()
        val setDefaultValue = if (hasDefaultParameter) {
            "move-object/from16 v3, v${longParameter + 2}"
        } else {
            "const-string v3, \"\""
        }

        findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            addInstructionsAtControlFlowLabel(
                index,
                """
                    move-object/from16 v0, v$register
                    move-wide/from16 v1, v$longParameter
                    $setDefaultValue
                    invoke-static/range { v0 .. v3 }, $STRING_HOOK
                    move-result-object v$register
                """
            )
        }
    }
}

context(_: BytecodePatchContext)
private fun overrideBootstrapFeatureValue(method: MutableMethod) {
    method.cloneParameters().apply {
        val flagParameter = p0Register + 1

        findInstructionIndicesReversedOrThrow(Opcode.RETURN_WIDE).forEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            addInstructionsAtControlFlowLabel(
                index,
                """
                    move-wide/from16 v0, v$register
                    move/from16 v2, v$flagParameter
                    invoke-static/range { v0 .. v2 }, $BOOTSTRAP_HOOK
                    move-result-wide v$register
                """
            )
        }
    }
}

/** Missing accessors must not disable the existing debugging hooks. */
context(_: BytecodePatchContext)
internal fun hookFlag(name: String, fingerprint: Fingerprint, hook: (MutableMethod) -> Unit): Boolean = try {
    // Resolve before changing the method, so a missing class or method is harmless.
    val method = fingerprint.method
    hook(method)
    printInfo("Feature flags: $name -> $method")
    true
} catch (exception: Exception) {
    printWarn("Feature flags: skipping $name: ${exception.message}")
    false
}

/** Hooks every bootstrap store read. */
context(_: BytecodePatchContext)
internal fun hookBootstrapFeatureFlags() {
    hookFlag("bootstrap", BootstrapStoreReadFingerprint) { overrideBootstrapFeatureValue(it) }
}
