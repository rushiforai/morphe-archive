/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3579
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-10-15.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.layout.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.FORCE_SYSTEM_FONT
import app.morphe.patches.youtube.utils.playservice.is_21_32_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_45_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/ForceSystemFontPatch;"
private const val TYPEFACE = "Landroid/graphics/Typeface;"

@Suppress("unused")
val forceSystemFontPatch = bytecodePatch(
    name = FORCE_SYSTEM_FONT.title,
    description = FORCE_SYSTEM_FONT.summary,
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        versionCheckPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: GENERAL",
                "SETTINGS: FORCE_SYSTEM_FONT"
            ),
            FORCE_SYSTEM_FONT
        )

        // Typeface registry does not exist before 21.32.
        if (is_21_32_or_greater) {
            hookTypefaceRegistry()
        }

        FontResourceLoaderFingerprint.method.apply {
            val callbackSuccessMethod = Fingerprint(
                definingClass = parameterTypes[4].toString(),
                returnType = "V",
                parameters = listOf("Landroid/graphics/Typeface;"),
                custom = { method, _ ->
                    !AccessFlags.ABSTRACT.isSet(method.accessFlags)
                }
            ).originalMethod

            val resourceHook = "$EXTENSION_CLASS->getSystemTypeface(Landroid/content/Context;II)$TYPEFACE"
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1, p3 }, $resourceHook
                    move-result-object v0
                    if-eqz v0, :original
                    if-eqz p4, :callback_done
                    invoke-virtual { p4, v0 }, $callbackSuccessMethod
                    :callback_done
                    return-object v0
                """,
                ExternalLabel("original", getInstruction(0))
            )
        }

        val enumHook = "$EXTENSION_CLASS->getSystemTypeface(Ljava/lang/Enum;I)$TYPEFACE"
        FontEnumTypefaceFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p2 }, $enumHook
                    move-result-object v0
                    if-eqz v0, :original
                    return-object v0
                """,
                ExternalLabel("original", getInstruction(0))
            )
        }
    }
}

private fun BytecodePatchContext.hookTypefaceRegistry() {
    val fingerprint = TypefaceRegistryFingerprint
    val registry = fingerprint.methodOrNull
    val familyName = registry?.getInstruction<Instruction>(fingerprint.instructionMatches.last().index)
        ?.getReference<MethodReference>()
    val locals = registry?.implementation?.registerCount?.minus(6) ?: 0
    if (registry == null || familyName == null || locals !in 1..10) {
        printWarn("Force system font: typeface registry not supported; keeping its original fonts.")
        return
    }

    val registryHook = "$EXTENSION_CLASS->getRegistryTypeface(Ljava/lang/String;IILjava/lang/String;)$TYPEFACE"
    registry.addInstructionsWithLabels(
        0,
        """
            invoke-static { p2 }, $familyName
            move-result-object v0
            invoke-static { v0, p3, p4, p5 }, $registryHook
            move-result-object v0
            if-eqz v0, :original
            return-object v0
        """,
        ExternalLabel("original", registry.getInstruction(0))
    )

    val ready = Fingerprint(
        definingClass = registry.definingClass,
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = "Z",
        parameters = listOf("Landroid/content/Context;", "I")
    ).methodOrNull

    // This registry method has no free local. The family parameter dies at the first stock reset of that register.
    val readyCode = ready?.implementation?.instructions
    val familyRegister = ready?.implementation?.registerCount?.minus(1) ?: -1
    val resetIndex = readyCode?.indexOfFirst {
        it.opcode == Opcode.CONST_4 && (it as OneRegisterInstruction).registerA == familyRegister &&
                (it as NarrowLiteralInstruction).narrowLiteral == 0
    } ?: -1
    if (ready == null || resetIndex < 0 || familyRegister !in 0..15) {
        if (is_21_45_or_greater) {
            printWarn("Force system font: typeface readiness hook not found; keeping stock font load timing.")
        }
        return
    }

    // Formatted text queries readiness before choosing between an immediate span and an asynchronous font load.
    val readyHook = "$EXTENSION_CLASS->isRegistryTypefaceAvailable(Ljava/lang/String;)Z"
    ready.addInstructionsWithLabels(
        resetIndex,
        """
            invoke-static { p2 }, $familyName
            move-result-object p2
            invoke-static { p2 }, $readyHook
            move-result p2
            if-eqz p2, :original
            return p2
        """,
        ExternalLabel("original", ready.getInstruction(resetIndex))
    )
}
