// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.features.goldenplatinum

import app.reseam.patch.PatchRuntime
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val STRING_POOL = 0x0001
private const val START_NAMESPACE = 0x0100
private const val RESOURCE_MAP = 0x0180

/**
 * Puts the chunks of the compiled res/xml file [name] back in the order Android reads, once a namespace was declared in
 * it and the document closed.
 *
 * Reseam's `declare_namespace` (crates/apk/src/axml/edit.rs, still in 1.7.0) inserts the declaration at index 0 of the
 * document's events, so a file that didn't declare the prefix is written with its namespace chunk ahead of the string
 * pool, and Android refuses it ("Corrupt XML binary file"). Delete this once a pinned SDK writes it after the
 * resource map.
 */
internal fun PatchRuntime.moveNamespacesAfterPools(name: String) {
    val path = resources.paths("xml", name).distinct().singleOrNull() ?: error("Expected one compiled $name")
    val file = checkNotNull(files.read(path))
    val xml = ByteBuffer.wrap(file).order(ByteOrder.LITTLE_ENDIAN)
    fun type(chunk: Int) = xml.getShort(chunk).toInt()
    fun end(chunk: Int) = chunk + xml.getInt(chunk + 4)

    val start = xml.getShort(2).toInt()
    var pools = start
    while (type(pools) == START_NAMESPACE) pools = end(pools)
    if (pools == start) return
    var rest = pools
    for (pool in listOf(STRING_POOL, RESOURCE_MAP)) {
        check(type(rest) == pool) { "Unexpected chunk 0x%04x in $name".format(type(rest)) }
        rest = end(rest)
    }
    files.write(
        path,
        file.copyOfRange(0, start) + file.copyOfRange(pools, rest) + file.copyOfRange(start, pools) + file.copyOfRange(rest, file.size),
    )
}
