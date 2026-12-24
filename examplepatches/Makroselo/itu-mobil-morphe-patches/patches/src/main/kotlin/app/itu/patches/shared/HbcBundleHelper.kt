package app.itu.patches.shared

import java.io.File
import java.security.MessageDigest

object HbcBundleHelper {
    fun updateSha1Footer(bytes: ByteArray) {
        require(bytes.size > 20) { "Invalid HBC bundle size: ${bytes.size}" }
        val md = MessageDigest.getInstance("SHA-1")
        md.update(bytes, 0, bytes.size - 20)
        val digest = md.digest()
        System.arraycopy(digest, 0, bytes, bytes.size - 20, 20)
    }

    fun indexOfBytes(haystack: ByteArray, needle: ByteArray, startIndex: Int = 0): Int {
        outer@ for (i in startIndex..(haystack.size - needle.size)) {
            for (j in needle.indices) {
                if (haystack[i + j] != needle[j]) continue@outer
            }
            return i
        }
        return -1
    }

    fun patchBundleInPlace(bundleFile: File, transform: (ByteArray) -> Unit) {
        val bytes = bundleFile.readBytes()
        transform(bytes)
        updateSha1Footer(bytes)
        bundleFile.writeBytes(bytes)
    }
}
