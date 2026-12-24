/*
 * Original work Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * Modified for DarkBytePatches structure.
 */
package app.darkbyte.patches.shared.misc.pairip

import java.io.InputStream

internal fun inputStreamFromBundledResource(directory: String, name: String): InputStream? {
    val path = "$directory/$name".trimStart('/')
    return object {}.javaClass.classLoader?.getResourceAsStream(path)
}
