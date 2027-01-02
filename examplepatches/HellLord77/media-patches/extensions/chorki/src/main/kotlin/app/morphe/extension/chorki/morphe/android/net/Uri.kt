@file:JvmName("Uri")

package app.morphe.extension.chorki.morphe.android.net

import android.net.Uri

private fun parse(uri: Uri) = uri.host == "kms.chorki.net" && uri.pathSegments == listOf("v2", "key", uri.pathSegments.last())

@Suppress("unused")
fun parse(uriString: String): Uri {
    val uri = Uri.parse(uriString)
    if (!parse(uri)) return uri

    return Uri.parse("https://chorki.morphe-ott.workers.dev/${uri.pathSegments.last()}")
}
