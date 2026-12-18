/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Ported from southstar21-patches (https://github.com/southstar21dev/southstar21-patches)
 * for Melo. See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */

package app.crimera.patches.instagram.misc.navigation

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val GLASS_EXTENSION_CLASS = "$PATCHES_DESCRIPTOR/navigation/GlassNavigationBar;"

/**
 * The video player's "play in a SurfaceView" check (IgGrootPlayer). Over a SurfaceView the glass
 * cannot capture live pixels, so Liquid Glass redirects it to Instagram's TextureView path when
 * Blur behind videos is enabled.
 */
private object UseSurfaceViewFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                ?.name == "getEnforceTextureView"
        } == true
    },
)

/**
 * Meta/Instagram CDS DialogFragment bottom sheets ({@code FoaCdsContainer}, e.g. Account Switcher)
 * run inside a separate Dialog window outside {@code bottom_sheet_container}.
 */
private object IgCdsBottomSheetDialogFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/app/Dialog;",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("onCreateDialog() is not supported for CDS full screen."),
)

@Suppress("unused")
val glassNavigationBarPatch =
    patch(
        name = "Glass navigation bar",
        description = "Turns the bottom tab bar into a floating iOS 26 style Liquid Glass pill with live blur, edge refraction, header blur, Reels frosted strip, and glass sheets. Enable in Melo settings > Appearance.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(settingsPatch)

        execute {
            enableSettings("glassNavigationBar")

            runCatching { UseSurfaceViewFingerprint.method }.getOrNull()?.apply {
                val returns = instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN }
                    .map { it.index }
                if (returns.isNotEmpty()) {
                    returns.asReversed().forEach { index ->
                        val register = (instructions[index] as OneRegisterInstruction).registerA
                        replaceInstruction(
                            index,
                            "invoke-static { v$register }, $GLASS_EXTENSION_CLASS->useSurfaceView(Z)Z",
                        )
                        addInstructions(
                            index + 1,
                            """
                                move-result v$register
                                return v$register
                            """.trimIndent(),
                        )
                    }
                }
            }
            runCatching { IgCdsBottomSheetDialogFingerprint.classDefOrNull }.getOrNull()?.let { cdsClass ->
                mutableClassDefBy(cdsClass.type).methods
                    .firstOrNull { it.name == "onStart" && it.parameters.isEmpty() && it.returnType == "V" }
                    ?.apply {
                        val returns = instructions.withIndex()
                            .filter { it.value.opcode == Opcode.RETURN_VOID }
                            .map { it.index }
                        returns.asReversed().forEach { index ->
                            addInstructions(
                                index,
                                "invoke-static { p0 }, $GLASS_EXTENSION_CLASS->onCdsBottomSheetStart(Ljava/lang/Object;)V",
                            )
                        }
                    }
            }
        }
    }
