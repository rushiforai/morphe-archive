package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

/** Wraps the HTTP engine that the app's Dart code receives, so Messages requests can be answered in Java. */
internal object BridgeEdits {
    const val builderType = "Lorg/chromium/net/CronetEngine\$Builder;"
    const val helperType = "Lio/github/wunderwungiel/patches/eduvulcan/runtime/WebMessages;"
    private const val engineType = "Lorg/chromium/net/CronetEngine;"
    const val widgetProviderType = "Lpl/edu/vulcan/widgets/MessagesWidgetProvider;"
    const val widgetCallbackType = "Lpl/edu/vulcan/component/WidgetsComponent\$getMessages\$1;"
    private const val widgetLifetimeType = "Lio/github/wunderwungiel/patches/eduvulcan/runtime/WidgetLifetime;"

    fun hook(lookup: (String) -> MutableClass) {
        val method = lookup(builderType).methods.singleOrNull { it.name == "build" && it.parameterTypes.isEmpty() && it.returnType == engineType }
            ?: throw failure()
        val body = method.implementation ?: throw failure()
        val instructions = body.instructions.toList()
        if (body.tryBlocks.isNotEmpty() ||
            instructions.map { it.opcode } != listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT) ||
            (instructions[0] as ReferenceInstruction).reference.toString() !=
            "$builderType->buildExperimental()Lorg/chromium/net/ExperimentalCronetEngine;") throw failure()
        val register = (instructions[1] as OneRegisterInstruction).registerA
        if (register > 15 || (instructions[2] as OneRegisterInstruction).registerA != register) throw failure()
        body.addInstruction(2, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, register, 0, 0, 0, 0,
            ImmutableMethodReference(helperType, "wrap", listOf(engineType), engineType)))
        body.addInstruction(3, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, register))
    }

    private fun failure() = PatchException("Unexpected eduVULCAN CronetEngine.Builder.build body.")

    /** The receiver's asynchronous Flutter work needs the broadcast's pending result until the original callback. */
    fun hookWidgetLifetime(lookup: (String) -> MutableClass) {
        val provider = lookup(widgetProviderType)
        val callback = lookup(widgetCallbackType)
        val receive = widgetBody(provider, "onReceive", listOf("Landroid/content/Context;", "Landroid/content/Intent;"), 8, 77)
        val constructor = widgetBody(callback, "<init>", listOf("Landroid/content/Context;", "I"), 3, 4)
        val error = widgetBody(callback, "error", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Object;"), 4, 7)
        val notImplemented = widgetBody(callback, "notImplemented", emptyList(), 2, 4)
        val success = widgetBody(callback, "success", listOf("Ljava/lang/Object;"), 8, 59)
        val receiveInstructions = receive.instructions.toList()
        val successInstructions = success.instructions.toList()
        if (receiveInstructions[1].opcode != Opcode.INVOKE_SUPER ||
            (receiveInstructions[1] as ReferenceInstruction).reference.toString() !=
            "Landroid/appwidget/AppWidgetProvider;->onReceive(Landroid/content/Context;Landroid/content/Intent;)V" ||
            receiveInstructions[75].opcode != Opcode.RETURN_VOID || receiveInstructions[76].opcode != Opcode.SPARSE_SWITCH_PAYLOAD ||
            constructor.instructions[2].opcode != Opcode.INVOKE_DIRECT || constructor.instructions[3].opcode != Opcode.RETURN_VOID ||
            error.instructions.last().opcode != Opcode.RETURN_VOID || notImplemented.instructions.last().opcode != Opcode.RETURN_VOID ||
            successInstructions[12].opcode != Opcode.RETURN_VOID || successInstructions[58].opcode != Opcode.RETURN_VOID ||
            successInstructions[56].opcode != Opcode.IGET_OBJECT ||
            (successInstructions[56] as ReferenceInstruction).reference.toString() != "$widgetCallbackType->\$context:Landroid/content/Context;" ||
            successInstructions[57].opcode != Opcode.INVOKE_VIRTUAL ||
            (successInstructions[57] as ReferenceInstruction).reference.toString() != "Landroid/content/Context;->sendBroadcast(Landroid/content/Intent;)V") {
            throw widgetFailure()
        }

        // Replace the return instruction so branches to it also execute the hook.
        hookReturn(receive, 75, "endDispatch")
        receive.addInstruction(0, widgetHook("begin", listOf("Landroid/content/BroadcastReceiver;", "Landroid/content/Intent;"), 5, 7))
        hookReturn(constructor, 3, "track", 0)
        error.addInstruction(0, widgetHook("complete", listOf("Ljava/lang/Object;"), 0))
        notImplemented.addInstruction(0, widgetHook("complete", listOf("Ljava/lang/Object;"), 1))
        // The successful callback overwrites p0 with its Context before sendBroadcast. Keep p0 in the now-dead v1.
        hookReturn(success, 58, "complete", 1)
        success.addInstruction(56, BuilderInstruction12x(Opcode.MOVE_OBJECT, 1, 6))
        hookReturn(success, 12, "complete", 6)
    }

    private fun widgetBody(type: MutableClass, name: String, parameters: List<String>, registers: Int, size: Int): MutableMethodImplementation {
        val method = type.methods.singleOrNull { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == "V" }
            ?: throw widgetFailure()
        val body = method.implementation ?: throw widgetFailure()
        if (body.registerCount != registers || body.instructions.size != size || body.tryBlocks.isNotEmpty()) throw widgetFailure()
        return body
    }

    private fun hookReturn(body: MutableMethodImplementation, index: Int, name: String, register: Int? = null) {
        val hook = if (register == null) widgetHook(name, emptyList()) else widgetHook(name, listOf("Ljava/lang/Object;"), register)
        body.replaceInstruction(index, hook)
        body.addInstruction(index + 1, BuilderInstruction10x(Opcode.RETURN_VOID))
    }

    private fun widgetHook(name: String, types: List<String>, first: Int? = null, second: Int? = null) =
        BuilderInstruction35c(Opcode.INVOKE_STATIC, types.size, first ?: 0, second ?: 0, 0, 0, 0,
            ImmutableMethodReference(widgetLifetimeType, name, types, "V"))

    private fun widgetFailure() = PatchException("Unexpected eduVULCAN Messages widget receiver or callback body.")
}
