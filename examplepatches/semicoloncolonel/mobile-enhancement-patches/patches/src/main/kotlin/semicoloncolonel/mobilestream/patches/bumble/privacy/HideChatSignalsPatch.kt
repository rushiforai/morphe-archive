package semicoloncolonel.mobilestream.patches.bumble.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import semicoloncolonel.mobilestream.patches.bumble.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Hide typing and read status (OPT-IN, default OFF).
//
// Bumble has two chat stacks, and the app sends both signals itself.
//
// Badoo protocol: each message is published on a bus with an enum naming it.
// SERVER_ means "sent to the server". The methods that publish
// SERVER_CHAT_IS_WRITING and SERVER_CHAT_MESSAGE_READ return an RxJava
// Completable. They are made to return one that has already completed, so
// nothing is published and the caller carries on as after a successful send.
// The enum's names survive R8, so the senders are found through them.
//
// GetStream: every request goes through one Moshi chat API class. Its
// sendEvent method (for "typing.start" and "typing.stop") and its markRead
// methods cancel the Retrofit call before it is enqueued, so it fails on the
// phone without leaving it. The request types keep their names.
//
// The other person's read status is a paid feature. This patch does not touch
// it. Only your own signals are held back.
// ─────────────────────────────────────────────────────────────────────────────

private val BADOO_SIGNALS = setOf("SERVER_CHAT_IS_WRITING", "SERVER_CHAT_MESSAGE_READ")

private const val STREAM_REQUESTS = "Lio/getstream/chat/android/client/api2/model/requests/"
private const val SEND_EVENT_REQUEST = "${STREAM_REQUESTS}SendEventRequest;"
private const val MARK_READ_REQUEST = "${STREAM_REQUESTS}MarkReadRequest;"

private fun Method.references() = implementation?.instructions?.mapNotNull {
    (it as? ReferenceInstruction)?.reference
} ?: emptyList()

private fun Method.uses(type: String) = references().filterIsInstance<TypeReference>().any { it.type == type }

private fun Method.localRegisters(): Int {
    val parameterRegisters = parameterTypes.sumOf {
        val width: Int = if (it.toString() == "J" || it.toString() == "D") 2 else 1
        width
    } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return (implementation?.registerCount ?: 0) - parameterRegisters
}

/** The static fields of the enum that hold the constants named in [BADOO_SIGNALS], with their names. */
private fun signalFieldsOf(classDef: ClassDef): Map<String, String> {
    if (classDef.superclass != "Ljava/lang/Enum;") return emptyMap()
    // R8 splits this long initializer into static helpers, so all of them are read.
    var name: String? = null
    val fields = mutableMapOf<String, String>()
    classDef.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) }.forEach { method ->
        method.implementation?.instructions?.forEach {
            val reference = (it as? ReferenceInstruction)?.reference
            if (reference is StringReference && reference.string in BADOO_SIGNALS) name = reference.string
            if (it.opcode == Opcode.SPUT_OBJECT && name != null) {
                val field = reference as FieldReference
                if (field.type == classDef.type) {
                    fields[field.toString()] = name!!
                    name = null
                }
            }
        }
    }
    return fields
}

/** An RxJava "just": one Object field, set by the constructor and handed to onSuccess. */
private fun ClassDef.isSingleValue(single: String): Boolean {
    if (superclass != single) return false
    val field = fields.filterNot { AccessFlags.STATIC.isSet(it.accessFlags) }.singleOrNull() ?: return false
    if (field.type != "Ljava/lang/Object;") return false
    if (methods.none { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(field.type) }) {
        return false
    }
    val subscribe = methods.singleOrNull { it.name != "<init>" && it.parameterTypes.size == 1 } ?: return false
    // onSubscribe with a shared disposable, then onSuccess with the field, and nothing else.
    return subscribe.implementation?.instructions?.map { it.opcode } == listOf(
        Opcode.SGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
        Opcode.RETURN_VOID,
    )
}

private class Sender(val type: String, val signature: String, val completable: String)

private fun BytecodePatchContext.holdBackBadooSignals() {
    // Field to constant name. A second enum uses the same names, with no sender.
    val signals = mutableMapOf<String, String>()
    classDefForEach { signals += signalFieldsOf(it) }
    if (signals.isEmpty()) throw PatchException("The Badoo chat message enum was not found")

    // A sender reads one of the constants, calls publish(bus, enum, body, Class),
    // and wraps the result in a Completable.
    val senders = mutableListOf<Sender>()
    val singles = mutableSetOf<String>()
    val found = mutableSetOf<String>()
    classDefForEach { classDef ->
        classDef.methods.forEach method@{ method ->
            val references = method.references()
            val signal = references.filterIsInstance<FieldReference>().map { it.toString() }
                .firstOrNull { it in signals } ?: return@method
            val enumType = signal.substringBefore("->")
            val calls = references.filterIsInstance<MethodReference>()
            val publishes = calls.any {
                it.parameterTypes.size == 4 && it.parameterTypes[1].toString() == enumType &&
                    it.parameterTypes[3].toString() == "Ljava/lang/Class;"
            }
            // The wrapper is the last object built, after the request body.
            val completable = references.filterIsInstance<TypeReference>().lastOrNull()?.type
            val wrapper = calls.lastOrNull {
                it.name == "<init>" && it.definingClass == completable && it.parameterTypes.size == 1
            }
            if (!publishes || wrapper == null) return@method
            senders += Sender(classDef.type, method.toString(), wrapper.definingClass)
            singles += wrapper.parameterTypes[0].toString()
            found += signals.getValue(signal)
        }
    }
    if (found != BADOO_SIGNALS) throw PatchException("No sender found for ${BADOO_SIGNALS - found}")
    val single = singles.singleOrNull() ?: throw PatchException("The chat senders disagree on a type: $singles")

    val values = mutableListOf<String>()
    classDefForEach { if (it.isSingleValue(single)) values += it.type }
    val just = values.singleOrNull() ?: throw PatchException("Expected one single-value $single, found $values")

    senders.forEach { sender ->
        val method = mutableClassDefBy(sender.type).methods.single { it.toString() == sender.signature }
        if (method.localRegisters() < 2) throw PatchException("${sender.signature} has too few registers")
        method.addInstructions(
            0,
            """
                new-instance v0, $just
                const/4 v1, 0x0
                invoke-direct { v0, v1 }, $just-><init>(Ljava/lang/Object;)V
                new-instance v1, ${sender.completable}
                invoke-direct { v1, v0 }, ${sender.completable}-><init>($single)V
                return-object v1
            """,
        )
    }
}

/** The index of the only return, and the register it returns. */
private fun MutableMethod.onlyReturn(): Pair<Int, Int> =
    instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index to (it.value as OneRegisterInstruction).registerA }
        .singleOrNull() ?: throw PatchException("$this does not have a single return")

private fun BytecodePatchContext.holdBackStreamSignals() {
    val apis = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.methods.any { it.uses(MARK_READ_REQUEST) } && classDef.methods.any { it.uses(SEND_EVENT_REQUEST) }) {
            apis += classDef.type
        }
    }
    val apiType = apis.singleOrNull() ?: throw PatchException("Expected one Stream chat API class, found $apis")
    val api = mutableClassDefBy(apiType)

    // markRead: cancel the call just before it is returned.
    val markReads = api.methods.filter { it.uses(MARK_READ_REQUEST) }
    val callType = markReads.first().returnType

    // sendEvent(type, channelType, channelId, data) also carries custom events,
    // so only a type that starts with "typing." is cancelled.
    val sendEvent = api.methods.singleOrNull {
        it.uses(SEND_EVENT_REQUEST) && it.parameterTypes.size == 4 && it.returnType == callType
    } ?: throw PatchException("No Stream sendEvent method in $apiType")
    if (sendEvent.localRegisters() < 2) throw PatchException("$sendEvent has too few registers")

    val calls = sendEvent.references().filterIsInstance<MethodReference>()
    val request = calls.single { it.definingClass == SEND_EVENT_REQUEST && it.name == "<init>" }
    val endpoint = calls.single { it.name == "sendEvent" }
    val endpointField = sendEvent.references().filterIsInstance<FieldReference>()
        .single { it.definingClass == apiType && it.type == endpoint.definingClass }
    // The adapter from a Retrofit call to the public Call type, as markRead uses it.
    val adapt = markReads.first().references().filterIsInstance<MethodReference>()
        .single { it.parameterTypes.map(CharSequence::toString) == listOf(endpoint.returnType) }

    markReads.forEach { method ->
        val (index, register) = method.onlyReturn()
        method.addInstruction(index, "invoke-interface { v$register }, $callType->cancel()V")
    }

    sendEvent.addInstructionsWithLabels(
        0,
        """
            const-string v0, "typing."
            invoke-virtual { p1, v0 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :send
            new-instance v0, $SEND_EVENT_REQUEST
            invoke-direct { v0, p4 }, $request
            iget-object v1, p0, $endpointField
            invoke-interface { v1, p2, p3, v0 }, $endpoint
            move-result-object v0
            invoke-virtual { v0 }, ${endpoint.returnType}->cancel()V
            invoke-static { v0 }, $adapt
            move-result-object v0
            return-object v0
        """,
        ExternalLabel("send", sendEvent.getInstruction(0)),
    )
}

@Suppress("unused")
val hideChatSignalsPatch = bytecodePatch(
    name = "Hide typing and read status",
    description = "Stops Bumble from telling your matches when you are typing and when you have read their " +
        "messages. A chat you have read may show as unread again. It does not show you whether they read yours. " +
        "Not yet confirmed on a device.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        holdBackBadooSignals()
        holdBackStreamSignals()
    }
}
