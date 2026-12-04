// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.tenor

import app.edbfi.extension.syncforreddit.tenor.bindings.TenorImages
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo

private const val CLIENT = "okhttp3.OkHttpClient"
private const val BUILDER = "okhttp3.OkHttpClient\$Builder"

// Glide's client, which loads every preview: Sync builds it once, with DNS over HTTPS when that setting is on.
private val imageClient = method("Sync image client") {
    // Its interceptors share the source file; only the helper itself sets up DNS over HTTPS.
    inClass(klass("Sync OkHttp helper") {
        sourceFile("OkHttpHelper.java")
        strings("https://dns.google/dns-query")
    })
    flags(AccessFlags.PUBLIC or AccessFlags.STATIC)
    params()
    returns(CLIENT)
    calls { owner(BUILDER); name("build"); params(); returns(CLIENT) }
}

private val imageClientBuild = imageClient.points("Build the image client") {
    invokeVirtual { owner(BUILDER); name("build"); params(); returns(CLIENT) }
}.single()

val fixTenorPreviews = patch(SyncPatchStrings.fixTenorPreviews) {
    description(SyncPatchStrings.fixTenorPreviewsDescription)
    compatibleWith(syncForReddit)

    execute {
        imageClientBuild.index

        // Both branches of the DNS-over-HTTPS setting land on this call. The redirect replaces it in place, so they
        // still reach the interceptor.
        imageClientBuild.redirectTo(TenorImages.build)
    }
}
