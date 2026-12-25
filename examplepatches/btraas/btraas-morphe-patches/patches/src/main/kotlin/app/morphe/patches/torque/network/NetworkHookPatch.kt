package app.morphe.patches.torque.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.torque.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torque.misc.extension.torqueExtensionPatch
import app.morphe.patches.torque.shared.invokeRegisters
import app.morphe.patches.torque.shared.methodReference
import app.morphe.patches.torque.shared.staticInvokeOpcode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import java.util.logging.Logger

private const val NETWORK_CLASS = "$EXTENSION_PACKAGE/Network;"

/** A network call of the app, and the method of the extension that checks it, then makes it. */
private class NetworkCall(
    val definingClass: String,
    val name: String,
    val parameters: String,
    val returnType: String,
    val minimumCalls: Int,
) {
    val replacement = "$NETWORK_CLASS->$name($definingClass$parameters)$returnType"

    fun matches(instruction: Instruction) = instruction.methodReference()?.let {
        it.definingClass == definingClass && it.name == name && it.returnType == returnType &&
                it.parameterTypes.joinToString("") == parameters
    } == true
}

/** Every way the app connects. Found with apktool; minimumCalls guards against a changed app. */
private val NETWORK_CALLS = listOf(
    NetworkCall("Ljava/net/URL;", "openConnection", "", "Ljava/net/URLConnection;", 5),
    NetworkCall("Ljava/net/URL;", "openConnection", "Ljava/net/Proxy;", "Ljava/net/URLConnection;", 1),
    NetworkCall(
        "Lorg/apache/http/client/HttpClient;", "execute",
        "Lorg/apache/http/client/methods/HttpUriRequest;", "Lorg/apache/http/HttpResponse;", 5
    ),
    NetworkCall("Ljava/net/Socket;", "connect", "Ljava/net/SocketAddress;", "V", 1),
    NetworkCall("Ljava/net/Socket;", "connect", "Ljava/net/SocketAddress;I", "V", 1),
    NetworkCall("Ljava/net/DatagramSocket;", "send", "Ljava/net/DatagramPacket;", "V", 1),
    NetworkCall("Landroid/webkit/WebView;", "loadUrl", "Ljava/lang/String;", "V", 1),
)

/** new Socket(host, port) connects in its constructor. */
private fun Instruction.isConnectingSocketConstructor() = opcode == Opcode.INVOKE_DIRECT && methodReference()?.let {
    it.definingClass == "Ljava/net/Socket;" && it.name == "<init>" &&
            it.parameterTypes.joinToString("") == "Ljava/lang/String;I"
} == true

/**
 * Sends every network call of the app through the extension, which blocks what the network
 * patches do not allow. Changes nothing on its own.
 */
internal val networkHookPatch = bytecodePatch {
    dependsOn(torqueExtensionPatch)

    execute {
        val callers = mutableListOf<Method>()
        classDefForEach { classDef ->
            // The extension makes the calls it checks.
            if (classDef.type.startsWith("$EXTENSION_PACKAGE/")) return@classDefForEach
            classDef.methods.filterTo(callers) { method ->
                method.implementation?.instructions?.any { instruction ->
                    instruction.isConnectingSocketConstructor() || NETWORK_CALLS.any { it.matches(instruction) }
                } == true
            }
        }

        val replaced = NETWORK_CALLS.associateWith { 0 }.toMutableMap()
        var socketConstructors = 0

        callers.forEach { caller ->
            mutableClassDefBy(caller.definingClass).methods.single {
                it.name == caller.name && it.returnType == caller.returnType &&
                        it.parameterTypes.map(CharSequence::toString) == caller.parameterTypes.map(CharSequence::toString)
            }.apply {
                val instructions = implementation!!.instructions
                for (index in instructions.indices.reversed()) {
                    val instruction = instructions[index]

                    if (instruction.isConnectingSocketConstructor()) {
                        val call = instruction as FiveRegisterInstruction
                        val (socket, host, port) = Triple(call.registerC, call.registerD, call.registerE)
                        replaceInstruction(index, "invoke-direct { v$socket }, Ljava/net/Socket;-><init>()V")
                        addInstruction(
                            index + 1,
                            "invoke-static { v$socket, v$host, v$port }, " +
                                    "$NETWORK_CLASS->connect(Ljava/net/Socket;Ljava/lang/String;I)V"
                        )
                        socketConstructors++
                        continue
                    }

                    val call = NETWORK_CALLS.firstOrNull { it.matches(instruction) } ?: continue
                    replaceInstruction(
                        index,
                        "${instruction.staticInvokeOpcode()} { ${instruction.invokeRegisters()} }, ${call.replacement}"
                    )
                    replaced[call] = replaced.getValue(call) + 1
                }
            }
        }

        replaced.forEach { (call, count) ->
            check(count >= call.minimumCalls) {
                "Expected at least ${call.minimumCalls} calls to ${call.definingClass}->${call.name}, found $count"
            }
        }
        check(socketConstructors >= 1) { "No new Socket(host, port)" }

        Logger.getLogger(this::class.java.name).info(
            "Network calls checked: " + replaced.entries.joinToString { "${it.key.name}=${it.value}" } +
                    ", Socket(host, port)=$socketConstructors"
        )
    }
}
