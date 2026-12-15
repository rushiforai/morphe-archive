package app.zdrgon.patches.setgame.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import java.io.File
import java.security.MessageDigest
import java.util.logging.Logger
import org.w3c.dom.Element

internal const val SET_BUNDLE_SIZE = 9_767_384

internal class BundleSite(
    val offset: Int,
    val stock: ByteArray,
    val patched: ByteArray,
    val label: String,
)

internal fun hexBytes(hex: String): ByteArray =
    hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

internal fun applyBundleEdits(
    bundleFile: File,
    sites: List<BundleSite>,
    patchLabel: String,
    logger: Logger,
) {
    val bytes = bundleFile.readBytes()

    if (bytes.size != SET_BUNDLE_SIZE) {
        throw PatchException(
            "SET $patchLabel: index.android.bundle is ${bytes.size} bytes, " +
                "expected $SET_BUNDLE_SIZE (2.19.3); refusing to patch a different build."
        )
    }

    val storedDigest = bytes.copyOfRange(bytes.size - 20, bytes.size)
    val contentDigest = MessageDigest.getInstance("SHA-1")
        .digest(bytes.copyOfRange(0, bytes.size - 20))
    if (!storedDigest.contentEquals(contentDigest)) {
        throw PatchException(
            "SET $patchLabel: bundle trailer SHA-1 does not match its content; " +
                "this is not the stock 2.19.3 bundle."
        )
    }

    var flipped = 0
    for (site in sites) {
        val current = bytes.copyOfRange(site.offset, site.offset + site.stock.size)
        when {
            current.contentEquals(site.stock) -> {
                site.patched.copyInto(bytes, site.offset)
                flipped++
            }
            current.contentEquals(site.patched) -> {

            }
            else -> throw PatchException(
                "SET $patchLabel: ${site.label} at 0x${site.offset.toString(16)} holds " +
                    "unexpected bytes; expected the stock 2.19.3 build. Refusing to patch."
            )
        }
    }

    val newDigest = MessageDigest.getInstance("SHA-1")
        .digest(bytes.copyOfRange(0, bytes.size - 20))
    newDigest.copyInto(bytes, bytes.size - 20)

    bundleFile.writeBytes(bytes)
    logger.info("SET $patchLabel: $flipped bundle edit(s) applied, trailer SHA-1 refreshed.")
}

@Suppress("unused")
val disableExpoOtaPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            var flipped = 0
            val metas = doc.getElementsByTagName("meta-data")
            for (i in 0 until metas.length) {
                val element = metas.item(i) as Element
                if (element.getAttribute("android:name") ==
                    "expo.modules.updates.EXPO_UPDATES_CHECK_ON_LAUNCH"
                ) {
                    if (element.getAttribute("android:value") != "ALWAYS") {
                        throw PatchException(
                            "SET: EXPO_UPDATES_CHECK_ON_LAUNCH is " +
                                "'${element.getAttribute("android:value")}', expected 'ALWAYS' " +
                                "(stock 2.19.3); refusing to patch."
                        )
                    }
                    element.setAttribute("android:value", "NEVER")
                    flipped++
                }
            }
            if (flipped != 1) {
                throw PatchException(
                    "SET: flipped $flipped of 1 Expo Updates meta-data entries; " +
                        "refusing to ship with OTA able to restore the stock bundle."
                )
            }
        }
    }
}
