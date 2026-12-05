package app.hagiahaya.patches.pepper.api

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * `RealCall.execute()` of OkHttp, which R8 obfuscated, except for the names of the methods of
 * `okhttp3.Call`. RealCall is created with `RealCall(client, originalRequest, forWebSocket)`.
 */
internal object RealCallExecuteFingerprint : Fingerprint(
    name = "execute",
    parameters = listOf(),
    filters = listOf(
        string("Already Executed"),
    ),
)

/**
 * `RealCall(client, originalRequest, forWebSocket)`. Not unique across the whole app, so always
 * match it within the class [RealCallExecuteFingerprint] already found, with [match].
 */
internal object RealCallConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("L", "L", "Z"),
    filters = listOf(
        // The client field, the first object field the constructor sets.
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT_OBJECT),
        // The originalRequest field, the second.
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT_OBJECT),
    ),
)

/**
 * `Request(Builder builder)` of OkHttp. Not unique across the whole app, so always match it
 * within the request class, with [match].
 */
internal object RequestFromBuilderConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("L"),
)

/**
 * `Response(request, protocol, message, code, handshake, headers, body, ...)` of OkHttp. The
 * shape of the parameters (a string, then an int, then three fields of the response type itself,
 * then two longs) is distinctive on its own, but is always matched within the response class,
 * with [match], to stay safe if that changes.
 */
internal object ResponseConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(
        "L", "L", "Ljava/lang/String;", "I", "L", "L", "L", "L", "L", "L", "L", "J", "J", "L", "L",
    ),
    filters = listOf(
        // The code field, the only int field the constructor sets.
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT, type = "I"),
        // The handshake field, the first object field set after it.
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT_OBJECT),
        // The headers field, the second.
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT_OBJECT),
        // The body field, the third.
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT_OBJECT),
    ),
)

/**
 * Constructor kotlinx.serialization creates the responses of the REST API with:
 * `ApiSuccessRepresentation(seenFields, data, additionalData, messages, marker)`.
 */
internal object ApiSuccessDeserializationConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/pepper/network/apirepresentation/ApiSuccessRepresentation;",
    name = "<init>",
    // The seen fields, the data, the additional data, the messages and the serialization marker.
    parameters = listOf("I", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/util/List;", "L"),
)
