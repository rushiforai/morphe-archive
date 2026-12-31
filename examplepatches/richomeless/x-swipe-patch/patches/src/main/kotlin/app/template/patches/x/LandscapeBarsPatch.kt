package app.template.patches.x

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LANDSCAPE_BARS_CLASS =
    "Lapp/template/extension/xswipe/LandscapeBars;"

/**
 * The video viewer's top bar proper, matched structurally so one patch serves
 * X 12.53.0-prod.01 and 12.54.3-prod.01. It composes in both orientations.
 * Its 9th parameter (p8) is the orientation provider it already invokes and
 * compares against the HORIZONTAL orientation enum for padding, and it calls
 * the immersive chrome layer with the "hide system bars" flag hardcoded to
 * false (registers v0..v8, flag in v0, changed-mask in v7).
 *
 * Obfuscated names per version (verified in both dex sets; the predicate
 * below matches exactly one method in each):
 * - 12.53: com.x.video.tab.topbar.e.a, 23 parameters, chrome call
 *   com.x.ui.immersive.chrome.b.d; parameters 13/16/21 are
 *   Lcom/x/subscriptions/m0;, Lcom/x/video/tab/h2; and
 *   Lkotlinx/coroutines/flow/e3; (StateFlow).
 * - 12.54: com.x.video.tab.topbar.h.a, 24 parameters (one extra boolean
 *   before the Composer; p8 is still the orientation provider), chrome call
 *   com.x.ui.immersive.chrome.l3.e; parameters 13/16/21 are
 *   Lcom/x/subscriptions/t0;, Lcom/x/video/tab/y2; and
 *   Lkotlinx/coroutines/flow/g3; (StateFlow).
 * Anchors that did not move: chrome/w0 (STANDARD/VERTICAL_ENGAGEMENT_BAR) at
 * parameter 3 and video/tab/clip/g (IconOnly/Labeled) at parameter 4.
 */
private fun isLandscapeTopBar(parameterTypes: List<String>, returnType: String): Boolean {
    if (returnType != "V" || parameterTypes.size !in 23..24) return false
    val function0 = "Lkotlin/jvm/functions/Function0;"
    val function1 = "Lkotlin/jvm/functions/Function1;"
    return parameterTypes[0] == function0 &&
        parameterTypes[1] == function0 &&
        parameterTypes[2] == "Lcom/x/ui/immersive/chrome/w0;" &&
        parameterTypes[3] == "Lcom/x/video/tab/clip/g;" &&
        parameterTypes[4] == function0 &&
        parameterTypes[5] == "Z" &&
        parameterTypes[6] == function0 &&
        parameterTypes[7] == function1 &&
        parameterTypes.subList(8, 12).all { it == function0 } &&
        parameterTypes[13] == "Landroidx/compose/ui/Modifier;" &&
        parameterTypes[14] == "Z" &&
        parameterTypes.subList(16, 20) == listOf(function0, function0, function1, function0) &&
        parameterTypes[20].startsWith("Lkotlinx/coroutines/flow/") &&
        (parameterTypes.size == 23 || parameterTypes[21] == "Z") &&
        parameterTypes[parameterTypes.lastIndex - 1] == "Landroidx/compose/runtime/Composer;" &&
        parameterTypes.last() == "I"
}

/** The immersive chrome call, by shape: b.d in 12.53, l3.e in 12.54. */
private fun isImmersiveChromeCall(reference: MethodReference): Boolean =
    reference.returnType.toString() == "V" &&
        reference.parameterTypes.map { it.toString() } == listOf(
            "Z",
            "Lcom/x/ui/immersive/chrome/v0;",
            "Lkotlin/jvm/functions/Function0;",
            "Landroidx/compose/ui/Modifier;",
            "Lkotlin/jvm/functions/Function1;",
            "Landroidx/compose/runtime/internal/g;",
            "Landroidx/compose/runtime/Composer;",
            "I",
            "I",
        )

@Suppress("unused")
val landscapeBarsPatch = bytecodePatch(
    name = "Hide bars in landscape fullscreen",
    description = "In landscape fullscreen, the status bar and navigation bar hide with the video controls, so the video fills the whole screen. Portrait is unchanged.",
    default = true
) {
    category("Video & audio")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        val matches = mutableListOf<Triple<String, String, List<String>>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val parameterTypes = method.parameterTypes.map { it.toString() }
                if (isLandscapeTopBar(parameterTypes, method.returnType.toString())) {
                    matches += Triple(classDef.type, method.name, parameterTypes)
                }
            }
        }
        check(matches.size == 1) {
            "Hide bars in landscape fullscreen: expected one video top bar, found ${matches.size}"
        }
        val (topBarClass, topBarName, topBarParameters) = matches.single()

        mutableClassDefBy(topBarClass).methods.single { method ->
            method.name == topBarName &&
                method.parameterTypes.map { it.toString() } == topBarParameters
        }.apply {
            val instructions = implementation!!.instructions.toList()
            val invoke = instructions.indexOfFirst {
                (it.opcode == Opcode.INVOKE_STATIC ||
                    it.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    isImmersiveChromeCall(
                        (it as ReferenceInstruction).reference as MethodReference
                    )
            }
            check(invoke >= 0) { "Immersive chrome call not found in video top bar" }
            val flagRegister = when (val instruction = instructions[invoke]) {
                is FiveRegisterInstruction -> instruction.registerC
                is RegisterRangeInstruction -> instruction.startRegister
                else -> error("Unexpected chrome call instruction: $instruction")
            }
            // The changed-mask is the 8th argument of the chrome call.
            val maskRegister = flagRegister + 7
            // Replace the hardcoded false flag with "viewer is horizontal",
            // read from the orientation provider (9th parameter, p8). X's own
            // DisposableEffect then hides status+navigation bars with the
            // controls in landscape and restores them on exit or rotate-back;
            // portrait gets false, exactly like stock. Clearing the low
            // changed-mask bits stops Compose keeping the stale constant
            // across rotation instead of re-evaluating the flag.
            addInstructions(
                invoke,
                """
                    move-object/from16 v$flagRegister, p8
                    invoke-static { v$flagRegister }, $LANDSCAPE_BARS_CLASS->isHorizontal(Ljava/lang/Object;)Z
                    move-result v$flagRegister
                    and-int/lit8 v$maskRegister, v$maskRegister, -0x7
                """
            )
        }
    }
}
