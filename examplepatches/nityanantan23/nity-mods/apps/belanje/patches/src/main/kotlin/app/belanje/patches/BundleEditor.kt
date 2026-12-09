package app.belanje.patches

import java.io.DataInputStream
import java.security.MessageDigest
import java.util.zip.GZIPInputStream

internal object BundleEditor {
    private fun digest(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes)
    fun patch(original: ByteArray): ByteArray {
        val resource = javaClass.getResourceAsStream("/belanje/nity-ui.delta.gz")
            ?: error("Nity Mods UI delta is missing")
        DataInputStream(GZIPInputStream(resource)).use { input ->
            val magic=ByteArray(8).also(input::readFully)
            require(magic.contentEquals(byteArrayOf(78,73,84,89,68,50,0,0)))
            val baseHash=ByteArray(32).also(input::readFully)
            val targetHash=ByteArray(32).also(input::readFully)
            require(digest(original).contentEquals(baseHash)) {
                "Nity Mods requires the exact original Belanje 5.7.0 (151) bundle."
            }
            val size=input.readInt()
            require(size in 1..32_000_000)
            val result=ByteArray(size)
            var position=0
            repeat(input.readInt()) {
                when(input.readUnsignedByte()) {
                    0 -> {
                        val source=input.readInt();val length=input.readInt()
                        require(source>=0 && length>=0 && source+length<=original.size && position+length<=size)
                        original.copyInto(result,position,source,source+length);position+=length
                    }
                    1 -> {
                        val length=input.readInt()
                        require(length>=0 && position+length<=size)
                        input.readFully(result,position,length);position+=length
                    }
                    else -> error("Invalid delta operation")
                }
            }
            require(position==size)
            repeat(input.readInt()) {
                val offset=input.readInt();val length=input.readInt()
                require(offset>=0 && length>=0 && offset+length<=size)
                input.readFully(result,offset,length)
            }
            require(digest(result).contentEquals(targetHash)) { "Nity Mods UI delta failed verification" }
            return result
        }
    }
}
