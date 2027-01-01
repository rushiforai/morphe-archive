package me.toidicakhia.patches.gnav.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.referencesString
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

/**
 * Finds G Navigation's offline map ticket fetcher: `POST /v1/offline/ticket` with a
 * Bearer token that returns the ticket result interface (implemented by the success
 * ticket object) on success.
 */
internal object OfflineTicketFetcherFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("/v1/offline/ticket"),
    custom = { method, _ ->
        method.referencesString("Authorization") &&
            method.referencesString("Bearer ") &&
            method.returnType.startsWith("L") &&
            method.returnType != "Ljava/lang/String;"
    },
)

/**
 * Resolves the concrete ticket implementation class constructed by the fetcher on a
 * successful ticket response. Obfuscated names change between app releases, so the type
 * is derived from the method's `new-instance` instruction whose class implements the
 * fetcher's declared result interface and exposes a `(String)` constructor.
 */
internal fun resolveOfflineTicketImplementationType(method: MutableMethod): String {
    val returnType = method.returnType
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    val newInstanceTypes = insns.asSequence()
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
        .distinct()
        .toList()
    val candidates = newInstanceTypes.filter { type ->
        if (type == returnType) return@filter false
        if (!implementsType(type, returnType)) return@filter false
        classDefByOrNull(type)?.methods?.any { m ->
            m.name == "<init>" &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;"
        } == true
    }
    return candidates.singleOrNull() ?: throw PatchException(
        "Expected unique offline ticket implementation for $returnType in " +
            "${method.definingClass}->${method.name}, found $candidates",
    )
}

private fun implementsType(type: String, targetInterface: String): Boolean {
    var current = classDefByOrNull(type)
    var depth = 0
    while (current != null && depth++ < 32) {
        if (current.interfaces.contains(targetInterface) || current.superclass == targetInterface) return true
        val superclass = current.superclass ?: return false
        if (superclass == "Ljava/lang/Object;") return false
        current = classDefByOrNull(superclass)
    }
    return false
}

/**
 * Makes the offline map ticket fetcher return a local ticket immediately instead of
 * asking the server. G Navigation sends the ticket in the `X-GNav-Offline-Ticket`
 * header when downloading map regions from `tiles.gnavigation.men`, but the tile
 * server does not validate it, and requesting one from `/v1/offline/ticket` requires a
 * Premium account (HTTP 403 `PREMIUM_REQUIRED` for a free account).
 */
internal fun injectOfflineTicketBypass(method: MutableMethod, ticketType: String): Int {
    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (impl.registerCount < 2) {
        throw PatchException(
            "Expected at least 2 registers in ${method.definingClass}->${method.name}, found ${impl.registerCount}",
        )
    }
    val smali = """
        new-instance v0, $ticketType
        const-string v1, "gnav-offline"
        invoke-direct {v0, v1}, $ticketType-><init>(Ljava/lang/String;)V
        return-object v0
    """.trimIndent()
    method.addInstructions(0, smali)
    return 1
}

@Suppress("unused")
val gnavOfflineMapTicketPatch = patch(
    name = "Offline maps without Premium",
    description = "Lets G Navigation download offline map regions without a Premium account. The app asks " +
        "/v1/offline/ticket for a download ticket, which returns HTTP 403 PREMIUM_REQUIRED for a free account; " +
        "the patch returns a local ticket instead. The tile server does not validate the ticket value, so " +
        "offline region downloads and updates work as before.",
    default = true,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    execute {
        val method = OfflineTicketFetcherFingerprint.method
        val ticketType = resolveOfflineTicketImplementationType(method)
        val injected = injectOfflineTicketBypass(method, ticketType)
        if (injected != 1) {
            throw PatchException(
                "Offline ticket bypass expected 1 injection site in " +
                    "${method.definingClass}->${method.name}, found $injected",
            )
        }
    }
}
