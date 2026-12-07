/*
 * Copyright (C) 2026 Morphe
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (GPL-3.0-only), files
 * patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/GmsCoreSupport.kt and
 * patches/src/main/kotlin/app/morphe/patches/shared/misc/analytics/DisableAnalyticsCollectionPatch.kt,
 * reduced to the parts this bundle needs: the GmsCore spoofed-signature metadata.
 */
package app.fyfix.patches.shared.misc.gms

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.fyfix.internal.misc.signature.stockSigningCertificate
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.security.MessageDigest

private const val GMS_CORE_PACKAGE_NAME = "app.revanced.android.gms"

/**
 * Adds `<meta-data>` entries under `<application>` describing the original
 * package name and signing certificate, which GmsCore reads to accept the
 * patched app.
 */
internal fun Document.putApplicationMetaData(name: String, value: String) {
    val application = getElementsByTagName("application").item(0) as? Element ?: return
    val declared = application.childNodesSequence().filterIsInstance<Element>().firstOrNull {
        it.tagName == "meta-data" && it.getAttribute("android:name") == name
    }
    val metadata = declared ?: createElement("meta-data").also {
        it.setAttribute("android:name", name)
        application.appendChild(it)
    }
    metadata.removeAttribute("android:resource")
    metadata.setAttribute("android:value", value)
}

private fun Node.childNodesSequence(): Sequence<Node> =
    (0 until childNodes.length).asSequence().map { childNodes.item(it) }

internal val gmsCoreSpoofedSignaturePatch = patch {
    execute {
        val certificateSha1 = MessageDigest.getInstance("SHA-1")
            .digest(packageMetadata.stockSigningCertificate().encoded)
            .joinToString("") { "%02x".format(it) }

        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData(
                "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_SIGNATURE",
                certificateSha1,
            )
            document.putApplicationMetaData(
                "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_NAME",
                packageMetadata.packageName,
            )
        }
    }
}
