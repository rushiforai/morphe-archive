package app.template.patches.x

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/* Disabled 2026-12-24 at user decision: timeline shifts down when the status bar
   returns after throw-dismissing a single-video post, and no root-cause fix
   was found yet. Hidden from the Morphe list; kept for revival when a
   root-cause solution exists.

/**
 * The video viewer's top bar (X 12.53.0-prod.01). It calls the immersive chrome
 * layer `com.x.ui.immersive.chrome.b.d(boolean, ...)` with the "hide system bars"
 * flag hardcoded to false — the photo viewer passes true at its top layer, which
 * is why photos hide the status/navigation bars with the controls and restore
 * them on exit, and videos do not.
 */
private object ViewerTopBarFingerprint : Fingerprint(
    definingClass = "Lcom/x/video/tab/de;",
    name = "I",
    returnType = "V",
    parameters = listOf(
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlinx/coroutines/flow/n2;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lcom/x/media/playback/timedisplay/f;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;",
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;",
        "Landroidx/compose/ui/Modifier;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
)

/**
 * The viewer's top bar proper. de.I above returns early unless orientation
 * is VERTICAL, so in landscape it never composes and bars never hide there.
 * This top bar composes in both orientations (it reads e1.HORIZONTAL for
 * padding), with the same hardcoded false flag — flip it too.
 */
private object TopBarFingerprint : Fingerprint(
    definingClass = "Lcom/x/video/tab/topbar/e;",
    name = "a",
    returnType = "V",
    parameters = listOf(
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lcom/x/ui/immersive/chrome/w0;",
        "Lcom/x/video/tab/clip/g;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lcom/x/subscriptions/m0;",
        "Landroidx/compose/ui/Modifier;",
        "Z",
        "Lcom/x/video/tab/h2;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlinx/coroutines/flow/e3;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
)

private const val BARS_CLASS = "Lapp/template/extension/xswipe/ViewerBars;"

/**
 * FeedDismissed event (swipe/back exit). Created at the dismiss decision, i.e.
 * at the start of the throw flight — hooking its constructor lets us restore
 * the bars then, masked by the animation like the photo viewer, instead of
 * after landing when the returning inset visibly shifts the timeline down.
 */
private object FeedDismissedFingerprint : Fingerprint(
    definingClass = "Lcom/x/video/tab/s8;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lcom/x/video/tab/c2;"),
)

/**
 * Nested-scroll pull connection (X 12.53). Its fling handler k0 runs the
 * release decision synchronously (the merged tray handler sets the pull
 * state's dismissing flag and launches the throw flight), then returns.
 * Hooking only k0's returns — p0 is the connection itself, type-stable on
 * every path, 6 registers — lets us restore the bars at the decision,
 * masked by the whole flight. (dev.12 hooked returns inside the merged
 * tray handler instead, where p0 changes type per tag, and crashed.)
 */
private object PullReleaseFingerprint : Fingerprint(
    definingClass = "Lcom/x/video/tab/w3;",
    name = "k0",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("J", "Lkotlin/coroutines/Continuation;"),
)

/**
 * Merged release handler. The only places in the app that set the pull
 * state's dismissing flag (v3.g) to true are two sites in this method —
 * the throw decision, before the flight coroutine launches. Inserting a
 * no-arg invoke-static right after each setValue restores the bars at the
 * decision itself. No registers are read or written and no return paths
 * are touched (dev.12 hooked every return here and crashed).
 */
private object PullDecisionFingerprint : Fingerprint(
    definingClass = "Lcom/x/ui/common/media/editor/captions/tray/i;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

private object ViewerBarsAppFingerprint : Fingerprint(
    definingClass = "Lcom/x/android/XApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val viewerStatusBarPatch = bytecodePatch(
    name = "Hide status bar with video controls",
    description = "In the video viewer, the status bar hides when the controls hide and returns when they show, like the photo viewer.",
    default = true
) {
    category("Video & audio")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        ViewerBarsAppFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $BARS_CLASS->install(Landroid/app/Application;)V"
        )

        PullDecisionFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val insertAt = mutableListOf<Int>()
            instructions.forEachIndexed { index, instruction ->
                val isDismissingField = instruction.opcode == Opcode.IGET_OBJECT &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).let { ref ->
                        ref.definingClass == "Lcom/x/video/tab/v3;" && ref.name == "g"
                    }
                if (isDismissingField) {
                    // Next invoke is a2.setValue(Boolean.TRUE) — insert after it.
                    val setValue = (index + 1 until minOf(index + 5, instructions.size))
                        .firstOrNull { j ->
                            instructions[j].opcode == Opcode.INVOKE_VIRTUAL &&
                                ((instructions[j] as ReferenceInstruction).reference as MethodReference).let { ref ->
                                    ref.definingClass == "Landroidx/compose/runtime/a2;" &&
                                        ref.name == "setValue"
                                }
                        }
                    if (setValue != null) insertAt.add(setValue + 1)
                }
            }
            check(insertAt.isNotEmpty()) { "Dismiss decision sites not found" }
            insertAt.reversed().forEach { index ->
                addInstructions(index, "invoke-static {}, $BARS_CLASS->showBarsEarly()V")
            }
        }

        PullReleaseFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            // Insert before every return, last first so indices stay valid.
            instructions.indices.reversed()
                .filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
                .forEach { index ->
                    addInstructions(
                        index,
                        "invoke-static/range {p0 .. p0}, $BARS_CLASS->onPullRelease(Ljava/lang/Object;)V"
                    )
                }
        }

        FeedDismissedFingerprint.method.apply {
            val last = implementation!!.instructions.toList().lastIndex
            addInstructions(last, "invoke-static {}, $BARS_CLASS->showBarsEarly()V")
        }

        listOf(ViewerTopBarFingerprint, TopBarFingerprint).forEach { fingerprint ->
            fingerprint.method.apply {
                val instructions = implementation!!.instructions.toList()
                val invoke = instructions.indexOfFirst {
                    (it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                            ref.definingClass == "Lcom/x/ui/immersive/chrome/b;" && ref.name == "d"
                        }
                }
                check(invoke >= 0) { "Immersive chrome call not found in video top bar" }
                val flagRegister = when (val instruction = instructions[invoke]) {
                    is FiveRegisterInstruction -> instruction.registerC
                    is RegisterRangeInstruction -> instruction.startRegister
                    else -> error("Unexpected chrome call instruction: $instruction")
                }
                // Flip "hide system bars" to true, exactly like the photo viewer.
                // X's own DisposableEffect then hides the bars with the controls and
                // restores them when the viewer leaves composition.
                addInstructions(invoke, "const/4 v$flagRegister, 0x1")
            }
        }
    }
}
*/
