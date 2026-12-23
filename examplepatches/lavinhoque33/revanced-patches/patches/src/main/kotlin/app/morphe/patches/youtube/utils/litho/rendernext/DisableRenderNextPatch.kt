/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.utils.litho.rendernext

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.youtube.utils.compatibility.Constants.YOUTUBE_PACKAGE_NAME
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.playservice.is_20_29_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_30_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_35_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_46_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.addFreeRegisters
import app.morphe.util.findFreeRegister
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.insertLiteralOverride
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/DisableRenderNextPatch;"

/**
 * RenderNext (ElementsView) is a Google UI library alternative to Litho, enabled by some A/B tests.
 * Older versions can use Litho for elements without CSS. From 21.49 the renderer must be chosen by YouTube.
 */
val disableRenderNextPatch = bytecodePatch(
    description = "Disables RenderNext, so the app is rendered with Litho.",
) {
    dependsOn(
        sharedExtensionPatch,
        versionCheckPatch,
    )

    execute {
        // The Litho filter dependency is shared with YouTube Music in this project.
        if (packageMetadata.packageName != YOUTUBE_PACKAGE_NAME) return@execute

        // A component template can supply CSS that is absent from both the element and its config.
        // On 21.49+ even suppressing runtime metadata does not prevent this. Keep both stock checks
        // and the Home route: Litho resolves styles before any component filter can hide the item.
        if (is_21_49_or_greater) return@execute

        // Do not provide ElementsServices to the section list, required to convert Litho components.
        // The flag is inlined in 21.30+, so it's overridden only where the section list uses it.
        (if (is_21_30_or_greater) {
            RenderNextPresentContextFeatureFlagFingerprint
        } else {
            RenderNextFeatureFlagFingerprint
        }).matchOrNull()?.let {
            it.method.insertLiteralOverride(
                it.instructionMatches.first().index,
                false
            )
        } ?: return@execute

        // Do not present elements with RenderNext, even if the server enables it.
        // An element is RenderNext if the enablement check of its proto
        // or the RenderNext field of its config is true.
        // The elements styled with CSS keep the check, as Litho cannot style them, and they are
        // presented with RenderNext as the stock app does. The other elements are checked as an empty
        // element, so they are never RenderNext. Some versions, such as 20.51 and 21.45, pass the bytes
        // of the element to the check, the others a proto reader created from the bytes.
        val enablementCheckMethod = RenderNextEnablementCheckFingerprint.method
        val checksBytes = enablementCheckMethod.parameterTypes.first() == "[B"
        (if (checksBytes) {
            getRenderNextEnablementCheckBytesCallerFingerprint(enablementCheckMethod)
        } else {
            getRenderNextEnablementCheckCallerFingerprint(enablementCheckMethod)
        }).matchAll().forEach {
            it.method.apply {
                val index = it.instructionMatches.first().index
                val register = if (checksBytes) {
                    getInstruction<FiveRegisterInstruction>(index).registerC
                } else {
                    getInstruction<TwoRegisterInstruction>(index).registerB
                }

                addInstructions(
                    index,
                    """
                        invoke-static { v$register }, $EXTENSION_CLASS->getRenderNextCheckElement([B)[B
                        move-result-object v$register
                    """
                )
            }
        }

        val configRenderNextField = getRenderNextConfigFieldFingerprint(enablementCheckMethod)
            .instructionMatches.first().fieldReference

        // Preserve the server's choice for CSS elements on the config path too (Morphe 8d12c51a6).
        val configType = configRenderNextField.definingClass
        val check = "$EXTENSION_CLASS->isRenderNextConfigEnabled(ZLjava/lang/Object;)Z"
        getRenderNextConfigFieldReadFingerprint(configRenderNextField).matchAll().forEach {
            it.method.apply {
                val read = it.instructionMatches.first().index
                val flag = getInstruction<TwoRegisterInstruction>(read).registerA
                val config = indexOfFirstInstructionReversedOrThrow(read) {
                    opcode == Opcode.IGET_OBJECT && getReference<FieldReference>()?.type == configType
                }
                val element = getInstruction<TwoRegisterInstruction>(config).registerB
                // The compiler may reuse the element register for the config or the flag.
                val written = implementation!!.instructions.subList(config, read + 1)
                    .filter { instruction -> instruction.opcode.setsRegister() }
                    .map { instruction -> (instruction as OneRegisterInstruction).registerA }
                var target = this
                var offset = 0
                val kept = if (element !in written) element else try {
                    findFreeRegister(config, written)
                } catch (noRegister: IllegalArgumentException) {
                    // On 20.05 all registers are live. Keep the original parameter slots intact.
                    val extra = implementation!!.registerCount
                    if (extra >= 16) throw noRegister
                    val (expanded, prefix) = addFreeRegisters(1)
                    target = expanded
                    offset = prefix
                    extra
                }
                require(kept < 16) { "RenderNext element register must fit invoke-static" }
                target.addInstructions(
                    read + offset + 1,
                    """
                        invoke-static { v$flag, v$kept }, $check
                        move-result v$flag
                    """
                )
                if (kept != element) {
                    target.addInstruction(config + offset, "move-object/from16 v$kept, v$element")
                }
            }
        }

        if (is_20_29_or_greater) {
            // Do not convert Litho components to RenderNext.
            RenderNextTemplateCheckFingerprint.method.returnEarly(false)
        }

        if (is_21_35_or_greater) {
            // Do not open the Home with the page fragment, which renders the whole page with RenderNext
            // if the server sends it as an element. The Home is opened with the browse fragment instead.
            PageFragmentRouteFingerprint.let {
                it.method.insertLiteralOverride(
                    it.instructionMatches[1].index,
                    false
                )
            }
        }

        if (is_21_46_or_greater) {
            // Do not send the Elements runtime metadata with the requests. With it, the server sends
            // elements materialized by the app from a component template, which can style them with
            // CSS that Litho cannot style.
            ElementsRuntimeMetadataFingerprint.let {
                it.method.insertLiteralOverride(
                    it.instructionMatches.first().index,
                    false
                )
            }
        }
    }
}
