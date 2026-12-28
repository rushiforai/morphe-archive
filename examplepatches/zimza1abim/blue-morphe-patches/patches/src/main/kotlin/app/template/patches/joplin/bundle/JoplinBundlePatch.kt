package app.template.patches.joplin.bundle

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.joplin.joplinCompatibility
import app.template.patches.shared.loadAdapter
import app.template.patches.shared.sha256Hex
import java.security.MessageDigest
import java.util.Properties

private const val ADAPTERS = "joplin/adapters"
private const val BUNDLE = "assets/index.android.bundle"

/** Text of scripts/joplin/source/morpheFeatures.ts: this, then `name=0;` for each feature. */
private const val FEATURES = "morphe-features:"
private const val FEATURES_LENGTH = 64

/** A Hermes file ends with the SHA-1 of everything before it. */
private const val HASH_SIZE = 20

private fun properties(name: String) = Properties().apply {
    val stream = object {}.javaClass.classLoader.getResourceAsStream("$ADAPTERS/$name.properties")
        ?: error("Missing Joplin adapter metadata: $name")
    stream.use { load(it) }
}

private val adapters = properties("index").getProperty("versions").split(',').map(::properties)

private val versions = adapters.map { it.getProperty("version") }

/** Features in Joplin's JavaScript need a prebuilt bundle, one per release. */
internal val joplinBundleCompatibility = joplinCompatibility(versions)

/** For features kept on the newest release only. */
internal val joplinNewestBundleCompatibility = joplinCompatibility(
    listOf(versions.maxWith(compareBy({ part(it, 0) }, { part(it, 1) }, { part(it, 2) }))),
)

private fun part(version: String, index: Int) = version.split('.')[index].toInt()

/**
 * Replaces Joplin's JavaScript with the build that carries every optional feature, all off.
 * The patches that depend on it each turn on their own, so one adapter serves any selection.
 */
internal val joplinBundlePatch = resourcePatch {
    execute {
        val target = get(BUNDLE)
        val original = target.readBytes()
        val hash = sha256Hex(original)
        val adapter = adapters.singleOrNull { it.getProperty("originalSha256") == hash }
            ?: throw PatchException("No adapter for this Joplin bundle ($hash). Supported: " +
                versions.joinToString() +
                ". The font patch does not need one and can be used alone.")
        target.writeBytes(loadAdapter(ADAPTERS, adapter.getProperty("version"), adapter, original))
    }
}

internal fun ResourcePatchContext.enableFeature(name: String) {
    val target = get(BUNDLE)
    val bytes = target.readBytes()
    val content = bytes.size - HASH_SIZE
    fun hash() = MessageDigest.getInstance("SHA-1").apply { update(bytes, 0, content) }.digest()
    if (!hash().contentEquals(bytes.copyOfRange(content, bytes.size))) throw PatchException("Unexpected Joplin bundle ending")

    var enabled = 0
    var at = bytes.indexOf(FEATURES.toByteArray(), 0, content)
    while (at >= 0) {
        val off = "$name=0;".toByteArray()
        val flag = bytes.indexOf(off, at, minOf(content, at + FEATURES_LENGTH))
        if (flag >= 0) {
            bytes[flag + off.size - 2] = '1'.code.toByte()
            enabled++
        }
        at = bytes.indexOf(FEATURES.toByteArray(), at + 1, content)
    }
    if (enabled == 0) throw PatchException("Joplin feature switch not found: $name")
    hash().copyInto(bytes, content)
    target.writeBytes(bytes)
}

private fun ByteArray.indexOf(pattern: ByteArray, from: Int, to: Int): Int {
    for (start in from..to - pattern.size) {
        var matched = 0
        while (matched < pattern.size && this[start + matched] == pattern[matched]) matched++
        if (matched == pattern.size) return start
    }
    return -1
}
