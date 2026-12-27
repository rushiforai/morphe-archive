package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** Connects the app's Java code to the Messages helper. */
internal object BridgeEdits {
    private const val RUNTIME_PACKAGE = "Lio/github/wunderwungiel/patches/eduvulcan/runtime"
    private const val ENGINE_TYPE = "Lorg/chromium/net/CronetEngine;"

    /** Tells the helper which activity is on screen. */
    fun hookStartup() = FlutterDisplayedFingerprint.method.addInstruction(
        0, "invoke-static { p0 }, $RUNTIME_PACKAGE/WebMessages;->start(Landroid/app/Activity;)V",
    )

    /** Wraps the HTTP engine that the app's Dart code receives, so Messages requests can be answered in Java. */
    fun hookEngine() {
        val result = BuildCronetEngineFingerprint.instructionMatches.last()
        val engine = result.getInstruction<OneRegisterInstruction>().registerA
        BuildCronetEngineFingerprint.method.addInstructions(
            result.index + 1,
            """
                invoke-static { v$engine }, $RUNTIME_PACKAGE/WebMessages;->wrap($ENGINE_TYPE)$ENGINE_TYPE
                move-result-object v$engine
            """,
        )
    }

    /** The receiver's asynchronous Flutter work needs the broadcast's pending result until the original callback. */
    fun hookWidgetLifetime() {
        WidgetReceiveFingerprint.method.apply {
            // Branches lead to the return, so the hook has to take their label.
            addInstructionsAtControlFlowLabel(
                WidgetReceiveFingerprint.instructionMatches.single().index,
                "invoke-static { }, $WIDGET_LIFETIME_TYPE->endDispatch()V",
            )
            addInstruction(
                0,
                "invoke-static { p0, p2 }, " +
                    "$WIDGET_LIFETIME_TYPE->begin(Landroid/content/BroadcastReceiver;Landroid/content/Intent;)V",
            )
        }
        WidgetCallbackConstructorFingerprint.method.addInstruction(
            WidgetCallbackConstructorFingerprint.instructionMatches.single().index,
            "invoke-static { p0 }, $WIDGET_LIFETIME_TYPE->track(Ljava/lang/Object;)V",
        )
        WidgetCallbackErrorFingerprint.method.addInstruction(0, complete("p0"))
        WidgetCallbackNotImplementedFingerprint.method.addInstruction(0, complete("p0"))

        val (noAnswer, messages, _, loadContext, sent) = WidgetCallbackSuccessFingerprint.instructionMatches
        // The register of the "messages" key is free from here on. It keeps `this`, which the context replaces.
        val callback = "v${messages.getInstruction<OneRegisterInstruction>().registerA}"
        WidgetCallbackSuccessFingerprint.method.apply {
            addInstruction(sent.index, complete(callback))
            addInstruction(loadContext.index, "move-object $callback, p0")
            // A null answer jumps to this return.
            addInstructionsAtControlFlowLabel(noAnswer.index, complete("p0"))
        }
    }

    private fun complete(callback: String) =
        "invoke-static { $callback }, $WIDGET_LIFETIME_TYPE->complete(Ljava/lang/Object;)V"

    private const val WIDGET_LIFETIME_TYPE = "$RUNTIME_PACKAGE/WidgetLifetime;"
}
