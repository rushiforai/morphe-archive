/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Integrates unmodified southstar21-patches Liquid Glass with Melo's extra Glass menus & screens.
 * See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */

package app.crimera.patches.instagram.misc.navigation

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SS21_EXTENSION_CLASS =
    "Lapp/southstar21/extension/instagram/liquidglass/LiquidGlassNavBarPatch;"
private const val MELO_GLASS_EXTENSION_CLASS =
    "$PATCHES_DESCRIPTOR/navigation/GlassNavigationBar;"

private object Ss21IsIncludedFingerprint : Fingerprint(
    definingClass = SS21_EXTENSION_CLASS,
    name = "isIncluded",
    returnType = "Z",
)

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

private object ClipsViewerFragmentOnViewCreatedFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = listOf("ClipsViewerFragment.onCreate:clipsViewerViewPager"),
    ),
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private fun MethodReference.isMarginSetter() =
    returnType == "V" && parameterTypes.map { it.toString() } == listOf("Landroid/view/View;", "I")

private object NavigationGapFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I"),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList() ?: emptyList()
        val calls = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        calls.any { it.definingClass == "Landroid/app/Activity;" && it.name == "findViewById" } &&
            instructions.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
                    ?.let { it.definingClass == "Landroidx/fragment/app/Fragment;" && it.name == "mView" } == true
            } &&
            calls.filter { it.isMarginSetter() }
                .groupingBy { it.definingClass + "->" + it.name }
                .eachCount().values.any { it >= 3 }
    },
)

private var tabBarScrollBehaviorId = -1L

private object TabBarScrollBehaviorFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("Landroid/app/Activity;", "Z"),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) && tabBarScrollBehaviorId != -1L &&
            method.implementation?.instructions?.any {
                (it as? WideLiteralInstruction)?.wideLiteral == tabBarScrollBehaviorId
            } == true
    },
)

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
        description = "Uses unmodified southstar21 Liquid Glass navigation bar, headers, Reels, chats, and Glass Garage/Studio, plus Melo's extra Glass menus and screens. Enable in Meloneko settings > Appearance.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(settingsPatch)

        execute {
            enableSettings("glassNavigationBar")

            // Mark southstar21's LiquidGlassNavBarPatch as included.
            Ss21IsIncludedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )

            // 1. SurfaceView -> TextureView redirect for live blur behind videos.
            runCatching { UseSurfaceViewFingerprint.method }.getOrNull()?.apply {
                val returns = instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN }
                    .map { it.index }
                if (returns.isNotEmpty()) {
                    returns.asReversed().forEach { index ->
                        val register = (instructions[index] as OneRegisterInstruction).registerA
                        replaceInstruction(
                            index,
                            "invoke-static { v$register }, $SS21_EXTENSION_CLASS->useSurfaceView(Z)Z",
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

            // 2. Reels viewer lifecycle hook for southstar21's ReelsBlur.
            runCatching { ClipsViewerFragmentOnViewCreatedFingerprint.method }.getOrNull()?.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, $SS21_EXTENSION_CLASS->onReelsViewerCreated(Landroid/view/View;)V",
            )

            // 3. Seek bar config reads hook for southstar21's ReelSeekBarConfig.
            try {
                hookSs21SeekBarReads(SEEK_KEY_LOADS)
            } catch (_: Throwable) {
            }

            // 4. Navigation gap margin hook for full-screen Reels stability.
            runCatching { NavigationGapFingerprint.method }.getOrNull()?.apply {
                val calls = instructions.withIndex().filter { (_, instruction) ->
                    instruction.opcode == Opcode.INVOKE_STATIC &&
                        ((instruction as ReferenceInstruction).reference as MethodReference).isMarginSetter()
                }.map { it.index }
                calls.asReversed().forEach { index ->
                    val call = instructions[index] as FiveRegisterInstruction
                    addInstructions(
                        index + 1,
                        """
                            invoke-static { }, $SS21_EXTENSION_CLASS->navigationGapMargin()I
                            move-result v${call.registerD}
                        """.trimIndent(),
                    )
                    addInstructions(
                        index,
                        """
                            invoke-static { v${call.registerC}, v${call.registerD} }, $SS21_EXTENSION_CLASS->navigationGap(Landroid/view/View;I)I
                            move-result v${call.registerD}
                        """.trimIndent(),
                    )
                }
            }

            // 5. Disable Instagram's server-side collapsing tab bar scroll behavior while floating.
            runCatching {
                tabBarScrollBehaviorId = resourceId(ResourceType.ID, "tab_bar_scroll_behavior")
                TabBarScrollBehaviorFingerprint.method
            }.getOrNull()?.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $SS21_EXTENSION_CLASS->instagramTabBarScrolls()Z
                    move-result v0
                    if-nez v0, :instagram_scrolls
                    const/4 v0, 0x0
                    return-object v0
                    :instagram_scrolls
                    nop
                """.trimIndent(),
            )

            // 6. Melo extra: CDS DialogFragment bottom sheets (e.g. Account Switcher).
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
                                "invoke-static { p0 }, $MELO_GLASS_EXTENSION_CLASS->onCdsBottomSheetStart(Ljava/lang/Object;)V",
                            )
                        }
                    }
            }
        }
    }
