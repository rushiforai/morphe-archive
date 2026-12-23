package io.github.jordanwoodson.patches.twitch.lists

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.apps.STREAM_FILTER_DESCRIPTION
import io.github.jordanwoodson.patches.shared.apps.STREAM_FILTER_NAME
import io.github.jordanwoodson.patches.shared.apps.streamFilterSettings
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val LISTS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchLists;"

/**
 * Twitch draws its lists in many places, native and React Native, but all of them come from its GraphQL server as
 * JSON through one HTTP client. Hide streams takes the items out of those answers, so every list is filled without
 * them. OkHttp's names are shortened, so the extension's access to a response is written here.
 */
@Suppress("unused")
val hideStreamsPatch = bytecodePatch(name = STREAM_FILTER_NAME, description = STREAM_FILTER_DESCRIPTION) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        val match = HttpCallFingerprint.twitchMatch("HTTP call")
        val call = match.method
        val end = match.instructionMatches[2].index
        val response = call.getInstruction<OneRegisterInstruction>(end).registerA
        if (call.implementation!!.instructions.count { it.opcode == Opcode.RETURN_OBJECT } != 1) fail("a call has more than one result")
        call.requireNotBranchTarget(end, "HTTP call")
        call.addInstructions(end, """
            ${invokeStatic("$LISTS->filter(Ljava/lang/Object;)Ljava/lang/Object;", response)}
            move-result-object v$response
            check-cast v$response, ${call.returnType}
        """)
        fillResponseAccess(classDefBy(call.returnType))
        twitchSettings.add(*streamFilterSettings(
            "Covers Home, Browse and search from the next time a list loads. Following stays as it is."))
    }
}

private fun BytecodePatchContext.fillResponseAccess(response: ClassDef) {
    fun Method.code() = implementation?.instructions?.toList().orEmpty()
    fun fields(method: Method) = method.code().filter { it.opcode == Opcode.IGET_OBJECT }.map { (it as ReferenceInstruction).reference as FieldReference }
    fun created(method: Method) = method.code().filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }
    fun ClassDef.one(what: String, test: (Method) -> Boolean) = methods.filter(test).singleOrNull() ?: fail(what)
    fun Method.isConcrete() = !AccessFlags.ABSTRACT.isSet(accessFlags)

    // "Response{protocol=..., url=" + request.url: the last field of a response's own, then the request's address.
    val print = fields(response.one("a response's text") { it.name == "toString" })
    val request = print.lastOrNull { it.definingClass == response.type } ?: fail("a response's request")
    val address = print.singleOrNull { it.definingClass == request.type } ?: fail("a request's address")
    // close() closes the body.
    val body = fields(response.one("closing a response") { it.name == "close" }).singleOrNull() ?: fail("a response's body")
    val bodyClass = classDefBy(body.type)
    // peekBody makes a body from a copy: its type, length and buffer.
    val (copy, buffer, copying) = response.methods.firstNotNullOfOrNull { method ->
        val types = created(method).mapNotNull(::classDefByOrNull)
        val made = types.singleOrNull { it.superclass == body.type } ?: return@firstNotNullOfOrNull null
        types.singleOrNull { it !== made }?.let { Triple(made, it, method.code()) }
    } ?: fail("copying a response's body")
    // Twitch's build leaves the buffer's own empty constructor out and calls Object's, so take the one it calls.
    val start = copying.zipWithNext().singleOrNull { (create, _) ->
        create.opcode == Opcode.NEW_INSTANCE && ((create as ReferenceInstruction).reference as TypeReference).type == buffer.type
    }?.second?.takeIf { it.opcode == Opcode.INVOKE_DIRECT }?.let { (it as ReferenceInstruction).reference as MethodReference }
        ?.takeIf { it.name == "<init>" && it.parameterTypes.isEmpty() } ?: fail("creating a buffer")
    val constructor = copy.one("a body's parts") { it.name == "<init>" }
    val parts = constructor.parameterTypes.map(CharSequence::toString)
    if (parts.size != 3 || parts[1] != "J" || parts[2] !in buffer.interfaces) fail("a body's parts")
    val type = bodyClass.one("a body's type") { it.returnType == parts[0] && it.parameterTypes.isEmpty() }
    val bytes = bodyClass.one("a body's bytes") { it.returnType == "[B" && it.parameterTypes.isEmpty() }
    val write = buffer.one("filling a buffer") { it.name == "write" && it.parameterTypes.map(CharSequence::toString) == listOf("[B") && it.isConcrete() && !AccessFlags.BRIDGE.isSet(it.accessFlags) }
    // newBuilder(), whose build() gives a response back.
    val (newBuilder, build) = response.methods.filter { it.parameterTypes.isEmpty() && it.returnType.startsWith("L") && it.isConcrete() }
        .firstNotNullOfOrNull { method ->
            classDefByOrNull(method.returnType)?.methods?.singleOrNull { it.returnType == response.type && it.parameterTypes.isEmpty() && it.name != "<init>" }
                ?.takeIf { method.returnType != response.type }?.let { method to it }
        } ?: fail("changing a response")
    val builderBody = classDefBy(newBuilder.returnType).fields.singleOrNull { it.type == body.type } ?: fail("a changed response's body")

    bridge(LISTS, "url", """
        check-cast p0, ${response.type}
        iget-object p0, p0, $request
        iget-object p0, p0, $address
        invoke-virtual { p0 }, Ljava/lang/Object;->toString()Ljava/lang/String;
        move-result-object p0
        return-object p0
    """)
    bridge(LISTS, "type", """
        check-cast p0, ${response.type}
        iget-object p0, p0, $body
        invoke-virtual { p0 }, $type
        move-result-object p0
        return-object p0
    """)
    bridge(LISTS, "bytes", """
        check-cast p0, ${response.type}
        iget-object p0, p0, $body
        invoke-virtual { p0 }, $bytes
        move-result-object p0
        return-object p0
    """)
    // A body's parts are its type, its length as a long and the buffer, after the new body itself.
    bridge(LISTS, "with", """
        check-cast p0, ${response.type}
        check-cast p1, ${parts[0]}
        invoke-virtual { p0 }, $newBuilder
        move-result-object p0
        new-instance v4, ${buffer.type}
        invoke-direct { v4 }, $start
        invoke-virtual { v4, p2 }, $write
        array-length v0, p2
        int-to-long v2, v0
        move-object v1, p1
        new-instance v0, ${copy.type}
        invoke-direct/range { v0 .. v4 }, $constructor
        iput-object v0, p0, $builderBody
        invoke-virtual { p0 }, $build
        move-result-object p0
        return-object p0
    """, locals = 5)
    // For the probe, which makes a response of its own.
    Locators.record("twitch.lists.request", request.toString())
    Locators.record("twitch.lists.address", address.toString())
    Locators.record("twitch.lists.body", body.toString())
    Locators.record("twitch.lists.copied_body", copy.type)
    Locators.record("twitch.lists.buffer", buffer.type)
}

private fun fail(what: String): Nothing = throw PatchException("Twitch: $what changed")
