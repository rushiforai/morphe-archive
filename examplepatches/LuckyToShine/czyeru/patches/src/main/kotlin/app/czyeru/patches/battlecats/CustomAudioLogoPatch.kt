package app.czyeru.patches.battlecats

import app.czyeru.patches.shared.Constants.COMPATIBILITY_BATTLE_CATS
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.rawResourcePatch
import java.io.File
import java.nio.ByteBuffer
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

private const val LOGO = "assets/logo.png"
private const val MAX_LOGO_BYTES = 4L * 1024 * 1024
private const val MAX_TRACK_BYTES = 16L * 1024 * 1024

private val PNG_MAGIC = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

/**
 * The OGG files inside this version. Sound_setting.tsv marks all of them as looping music, but no
 * file names the scene of each one, so they are listed by number. The game downloads other tracks.
 */
private val TRACKS = listOf(
    0, 34, 62, 164, 165, 166, 171, 172, 173, 174, 175, 176, 177, 178, 179, 180, 181, 182, 183,
    184, 185, 186, 187, 193, 195
)

@Suppress("unused")
val customAudioLogoPatch = rawResourcePatch(
    name = "Custom audio and logo",
    description = "Replaces the startup logo and the music files stored inside the app. " +
        "Music that the game downloads is not affected.",
    default = false
) {
    compatibleWith(COMPATIBILITY_BATTLE_CATS)

    val logoPath by filePathOption(
        key = "logo",
        default = null,
        title = "Logo",
        description = "PNG image with the same size as the original, 1024x768.",
        required = false,
        allowedExtensions = listOf("png"),
    )

    val trackPaths = TRACKS.map { number ->
        val name = "snd%03d".format(number)
        name to filePathOption(
            key = name,
            default = null,
            title = "$name.ogg",
            description = "OGG Vorbis music, 16 MiB at most. Where the game plays this track is unverified.",
            required = false,
            allowedExtensions = listOf("ogg"),
        )
    }

    execute {
        val logo = logoPath?.trim().orEmpty()
        if (logo.isNotEmpty()) replaceLogo(readChecked(logo, MAX_LOGO_BYTES), get(LOGO))

        trackPaths.forEach { (name, option) ->
            val path = option.value?.trim().orEmpty()
            if (path.isEmpty()) return@forEach
            val bytes = readChecked(path, MAX_TRACK_BYTES)
            if (!isOggVorbis(bytes)) {
                throw PatchException("$path is not OGG Vorbis. Try 'ffmpeg -i in.mp3 -vn -c:a libvorbis out.ogg'.")
            }
            existing(get("assets/$name.ogg")).writeBytes(bytes)
        }
    }
}

private fun readChecked(path: String, limit: Long): ByteArray {
    val file = File(path)
    if (!file.isFile) throw PatchException("File not found: $path")
    if (file.length() == 0L || file.length() > limit) {
        throw PatchException("$path must be between 1 byte and ${limit / (1024 * 1024)} MiB.")
    }
    return file.readBytes()
}

private fun existing(file: File): File =
    if (file.isFile) file else throw PatchException("${file.name} is missing. Patch the full .apks file.")

/** The first page holds one packet, which starts at byte 28 and names the codec. */
private fun isOggVorbis(b: ByteArray) =
    b.size > 35 && String(b, 0, 4, Charsets.ISO_8859_1) == "OggS" &&
        b[26].toInt() == 1 && b[28].toInt() == 1 &&
        String(b, 29, 6, Charsets.ISO_8859_1) == "vorbis"

/** Width and height, or null if this is not a PNG. */
private fun pngSize(b: ByteArray): Pair<Int, Int>? {
    if (b.size < 33 || !b.copyOf(8).contentEquals(PNG_MAGIC)) return null
    if (String(b, 12, 4, Charsets.ISO_8859_1) != "IHDR") return null
    val header = ByteBuffer.wrap(b)
    return header.getInt(16) to header.getInt(20)
}

/** The game stores this file encrypted, so the new picture must be stored the same way. */
private fun replaceLogo(picture: ByteArray, target: File) {
    val size = pngSize(picture) ?: throw PatchException("The logo is not a PNG image.")
    val key = MessageDigest.getInstance("MD5").digest("battlecats".toByteArray())
        .joinToString("") { "%02x".format(it) }.substring(0, 16)
    fun crypt(mode: Int, data: ByteArray): ByteArray = Cipher.getInstance("AES/ECB/PKCS5Padding").run {
        init(mode, SecretKeySpec(key.toByteArray(), "AES"))
        doFinal(data)
    }

    val original = try {
        pngSize(crypt(Cipher.DECRYPT_MODE, existing(target).readBytes()))
    } catch (e: java.security.GeneralSecurityException) {
        null
    } ?: throw PatchException("The original logo has an unknown format.")
    if (size != original) {
        throw PatchException("The logo must be ${original.first}x${original.second}, not ${size.first}x${size.second}.")
    }
    target.writeBytes(crypt(Cipher.ENCRYPT_MODE, picture))
}
