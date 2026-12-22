package app.template.patches.onedm

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.patching.addOptionMarker
import java.security.MessageDigest

/** Mark each card separately; the session marker says whether the input is a prior output. */
internal fun BytecodePatchContext.onedmOptionGuard(card: String, vararg options: String): String? {
    val prefix = "gin1dm21${card}Options"
    val digest = MessageDigest.getInstance("SHA-256")
        .digest(options.joinToString("\u0000").toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }
    val expected = prefix + digest
    val markers = classDefByOrNull(BROWSER_APP)?.methods?.filter { it.name.startsWith(prefix) }
        ?.map { it.name }?.toList()
        ?: throw PatchException("1DM option guard anchor missing; patch the stock APKM.")
    idmCurrentSelections.add(expected)
    if (idmAlreadyPatched) {
        if (markers != listOf(expected))
            throw PatchException("1DM patch selection or options changed, or earlier patch state is unknown; patch the stock APKM instead.")
        return null
    }
    if (markers.isNotEmpty())
        throw PatchException("1DM marker exists without its session marker; patch the stock APKM instead.")
    return expected
}

internal fun BytecodePatchContext.onedmAddOptionMarker(marker: String?) = addOptionMarker(BROWSER_APP, marker)
