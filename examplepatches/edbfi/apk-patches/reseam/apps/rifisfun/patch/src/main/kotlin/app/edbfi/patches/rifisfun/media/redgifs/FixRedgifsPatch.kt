// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.media.redgifs

import app.edbfi.extension.rifisfun.redgifs.bindings.RedgifsLookup
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.classTarget
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.types.MethodRef
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.fieldRef
import app.reseam.patch.dex.methodRef
import app.reseam.patch.dex.opcode
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo
import app.reseam.patch.replace

// R8 renamed rif's Redgifs lookup, its members, and OkHttp: these match on literals, types and calls.

private const val STRING_ARRAY = "[Ljava/lang/String;"

private fun MethodRef.isAddPins() = proto == "(Ljava/lang/String;$STRING_ARRAY)$definingClass"

/** Gets a token with rif's client credentials. Its class is the base of rif's Redgifs lookup. */
private val clientToken = method("rif Redgifs client-credentials token") {
    params()
    returns(Type.String)
    strings("https://api.redgifs.com/v2/oauth/client")
}
private val lookup = classTarget("rif Redgifs lookup") { klass(clientToken.owner).classDef }

/** The cached token unless it expired (it reads the time), else a new one. The token request is private. */
private val tokenGetter = method("rif Redgifs token getter") {
    inClass(lookup)
    flags(AccessFlags.PROTECTED)
    params()
    returns(Type.String)
    calls { owner("java.lang.System"); name("currentTimeMillis") }
}

/** Sends the lookup and tries again once with a new token when Redgifs rejects one (400, 401, 403). */
private val send = method("rif Redgifs lookup request") {
    inClass(lookup)
    flags(AccessFlags.VARARGS)
    calls(tokenGetter)
}
private val lastStatus = send.field("rif Redgifs lookup's last status") { owner(lookup.descriptor); type(Type.Int) }
private val newToken = send.field("rif Redgifs lookup's new-token flag") { owner(lookup.descriptor); type(Type.Boolean) }
private val issuedToken = clientToken.field("rif Redgifs new-token flag set by the token request") {
    owner(lookup.descriptor)
    type(Type.Boolean)
}

/** Adds the User-Agent header to the lookup's request builder. The token request sets one too, but takes no builder. */
private val userAgentHeader = method("rif Redgifs lookup User-Agent header") {
    inClass(lookup)
    paramCount(1)
    returns(Type.Void)
    strings("User-Agent")
}
private val stockUserAgent = userAgentHeader.points("rif stock User-Agent in the Redgifs lookup") {
    invokeStatic { params(); returns(Type.String) }
}.single()

/** The lookup's subclass builds the gif's API path from its ID. */
private val gifPath = method("rif Redgifs gif path") {
    flags(AccessFlags.STATIC)
    params(Type.String)
    returns(Type.String)
    strings("/v2/gifs/")
}

/** The class that builds rif's OkHttp clients; it also gives rif's User-Agent. */
private val clientFactory = classTarget("rif OkHttp client factory") { klass(stockUserAgent.callee().owner).classDef }

/**
 * The factory's certificate pinner, which adds each host's pins with OkHttp's `CertificatePinner.Builder.add(pattern,
 * vararg pins)`: the call that takes a String and a String array and returns its own builder.
 */
private val pinner = method("rif certificate pinner") {
    inClass(clientFactory)
    flags(AccessFlags.STATIC)
    params()
    callsMethod { isAddPins() }
}
private val addPins = pinner.points("rif adds a host's pins") {
    invokeVirtual { params(Type.String, STRING_ARRAY) }
    where { methodRef?.isAddPins() == true }
}

val fixRedgifs = patch(RifPatchStrings.fixRedgifs) {
    description(RifPatchStrings.fixRedgifsDescription)
    compatibleWith(rifIsFun)

    execute {
        // rif's Redgifs lookup takes temporary tokens: the getter learns of a rejection from the status the lookup
        // kept, and sets the new-token flag as rif's own token request does, so a rejected new token ends the lookup.
        val sendMethod = send.method
        check(sendMethod.instructions.any { it.opcode == Opcode.IPUT && it.fieldRef == lastStatus.ref } &&
            sendMethod.instructions.any { it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef == newToken.ref } &&
            clientToken.method.instructions.any { it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef == newToken.ref } &&
            issuedToken.ref == newToken.ref
        ) { "The Redgifs lookup no longer keeps the status and new-token flag the token getter uses." }
        tokenGetter.method
        // The lookup's User-Agent is rif's own, from its OkHttp client factory.
        stockUserAgent.instruction
        check(gifPath.method.classDef.superclass == lookup.descriptor) { "Expected rif's Redgifs gif path in a subclass of its lookup." }
        // rif pins api.redgifs.com to keys Redgifs no longer uses. Its host names are scrambled and decoded at run
        // time, so the builder's add filters every host's pins; nothing else in rif calls it.
        val adds = addPins.all
        check(adds.isNotEmpty()) { "Expected rif's certificate pinner to add pins." }
        val add = adds.first().callee("OkHttp CertificatePinner.Builder add")
        check(adds.all { it.instruction.methodRef == add.ref }) { "Expected rif's pinner to call one add method." }
        val callers = methods("callers of OkHttp's pin add") { calls(add) }.all
        check(callers.size == 1 && callers.single().descriptor == pinner.descriptor) {
            "Expected only rif's pinner to add certificate pins, found ${callers.map { it.descriptor }}."
        }

        tokenGetter.replace {
            val status = thisObject.field(lastStatus)
            whenTrue(status) { thisObject.set(newToken, bool(true)) }
            returnValue(RedgifsLookup.token(status))
        }
        // A temporary token is bound to the User-Agent it was issued to: the lookup sends that one, not Reddit's.
        stockUserAgent.redirectTo(RedgifsLookup.userAgent)
        // The API knows gif IDs only in lowercase; rif keeps the case of the link it took one from.
        gifPath.before { param(0).assign(RedgifsLookup.gifId(param(0))) }
        add.before { param(1).assign(RedgifsLookup.pins(param(0), param(1))) }
    }
}
