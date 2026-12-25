package app.morphe.extension.shared.patches.privacy

import android.net.Uri
import android.util.Base64
import java.util.UUID

/**
 * The address of a clean copy: which share it belongs to and the photo it is made from. Carrying
 * both keeps it working when Photos is restarted before the other app reads it.
 */
internal data class CleanShareUri(val share: String, val original: Uri) {
    /** One share: the same photo gets the same address wherever the share names it. */
    class Session(packageName: String) {
        private val authority = packageName + AUTHORITY_SUFFIX
        private val share = UUID.randomUUID().toString()
        private val addresses = LinkedHashMap<Uri, Uri>()

        /** The addresses handed out so far. */
        val made: Collection<Uri>
            get() = addresses.values

        /** Null for an address that needs no clean copy: a link, or one that is clean already. */
        fun cleanOf(uri: Uri): Uri? =
            if (uri.scheme != CONTENT || uri.authority == authority) {
                null
            } else {
                addresses.getOrPut(uri) {
                    Uri.Builder()
                        .scheme(CONTENT)
                        .authority(authority)
                        .appendPath(share)
                        .appendPath(Base64.encodeToString(uri.toString().toByteArray(), FLAGS))
                        .build()
                }
            }
    }

    companion object {
        // Starts with a dot after the package name, so the package rename covers it.
        const val AUTHORITY_SUFFIX = ".cleanshare"
        private const val CONTENT = "content"
        private const val FLAGS = Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP

        /** Null when [uri] is not an address a [Session] made. */
        fun parse(uri: Uri): CleanShareUri? =
            runCatching {
                    val (share, original) = uri.pathSegments
                    CleanShareUri(
                        UUID.fromString(share).toString(),
                        Uri.parse(String(Base64.decode(original, FLAGS))),
                    )
                }
                .getOrNull()
                ?.takeIf { it.original.scheme == CONTENT && uri.pathSegments.size == 2 }
    }
}
