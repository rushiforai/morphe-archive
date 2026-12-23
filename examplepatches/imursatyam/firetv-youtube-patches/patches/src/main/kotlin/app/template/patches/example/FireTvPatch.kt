package app.template.patches.example

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COMPAT
import java.math.BigInteger
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.Signature
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object ArgsFp : Fingerprint(
    definingClass = "Ldev/cobalt/app/MainActivity;",
    name = "b0",
    returnType = "[Ljava/lang/String;",
    parameters = listOf()
)

private const val HOST = "www.youtube.com"
private const val CA_NAME = "FireTV Local Patch CA"

// Minimal DER encoding, enough for two certificates.
private fun tlv(tag: Int, vararg parts: ByteArray): ByteArray {
    val body = parts.fold(ByteArray(0)) { a, b -> a + b }
    val n = body.size
    val length = when {
        n < 128 -> byteArrayOf(n.toByte())
        n < 256 -> byteArrayOf(0x81.toByte(), n.toByte())
        else -> byteArrayOf(0x82.toByte(), (n shr 8).toByte(), n.toByte())
    }
    return byteArrayOf(tag.toByte()) + length + body
}

private fun bytes(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }
private fun seq(vararg p: ByteArray) = tlv(0x30, *p)
private fun int(v: BigInteger) = tlv(0x02, v.toByteArray())
private fun name(cn: String) =
    tlv(0x31, seq(tlv(0x06, bytes(0x55, 0x04, 0x03)), tlv(0x0c, cn.toByteArray())))

private fun extension(id: Int, critical: Boolean, value: ByteArray): ByteArray {
    val oid = tlv(0x06, bytes(0x55, 0x1d, id))
    val octets = tlv(0x04, value)
    return if (critical) seq(oid, bytes(0x01, 0x01, 0xff), octets) else seq(oid, octets)
}

private fun certificate(
    subject: String, keys: KeyPair, signer: PrivateKey, vararg extensions: ByteArray
): ByteArray {
    val format = SimpleDateFormat("yyMMddHHmmss'Z'", Locale.US)
    format.timeZone = TimeZone.getTimeZone("UTC")
    fun time(offsetDays: Long) = tlv(
        0x17, format.format(Date(System.currentTimeMillis() + offsetDays * 86_400_000L)).toByteArray()
    )
    val algorithm = seq(
        tlv(0x06, bytes(0x2a, 0x86, 0x48, 0x86, 0xf7, 0x0d, 0x01, 0x01, 0x0b)),
        tlv(0x05)
    )
    val tbs = seq(
        tlv(0xa0, int(BigInteger.valueOf(2))),
        int(BigInteger(63, SecureRandom()).add(BigInteger.ONE)),
        algorithm,
        seq(name(CA_NAME)),
        seq(time(-2), time(if (subject == HOST) 388 else 800)),
        seq(name(subject)),
        keys.public.encoded,
        tlv(0xa3, seq(*extensions))
    )
    val signature = Signature.getInstance("SHA256withRSA").run {
        initSign(signer)
        update(tbs)
        sign()
    }
    return seq(tbs, algorithm, tlv(0x03, bytes(0), signature))
}

// File name OpenSSL-style trust folders use: first four digest bytes, little endian.
private fun hashName(algorithm: String, data: ByteArray): String {
    val d = MessageDigest.getInstance(algorithm).digest(data)
    return (3 downTo 0).joinToString("") { "%02x".format(d[it].toInt() and 0xff) }
}

private val certificatePatch = rawResourcePatch {
    execute {
        val generator = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }
        val caKeys = generator.generateKeyPair()
        val leafKeys = generator.generateKeyPair()

        val ca = certificate(
            CA_NAME, caKeys, caKeys.private,
            extension(0x13, true, seq(bytes(0x01, 0x01, 0xff))),
            extension(0x0f, true, bytes(0x03, 0x02, 0x01, 0x06))
        )
        val leaf = certificate(
            HOST, leafKeys, caKeys.private,
            extension(0x13, false, seq()),
            extension(0x0f, true, bytes(0x03, 0x02, 0x05, 0xa0)),
            extension(0x25, false, seq(tlv(0x06, bytes(0x2b, 0x06, 0x01, 0x05, 0x05, 0x07, 0x03, 0x01)))),
            extension(0x11, false, seq(tlv(0x82, HOST.toByteArray())))
        )

        val pem = "-----BEGIN CERTIFICATE-----\n" +
            java.util.Base64.getMimeEncoder(64, "\n".toByteArray()).encodeToString(ca) +
            "\n-----END CERTIFICATE-----\n"
        listOf(
            hashName("SHA-1", name(CA_NAME.lowercase(Locale.US))),
            hashName("MD5", seq(name(CA_NAME)))
        ).forEach { get("assets/app/cobalt/content/ssl/certs/$it.0").writeText(pem) }

        // The CA private key is never saved.
        get("assets/ftab").mkdirs()
        get("assets/ftab/ca.der").writeBytes(ca)
        get("assets/ftab/leaf.der").writeBytes(leaf)
        get("assets/ftab/key.der").writeBytes(leafKeys.private.encoded)
    }
}

@Suppress("unused")
val fireTvPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes YouTube ads in the Fire TV app using an on-device filter.",
    default = true
) {
    compatibleWith(COMPAT)
    dependsOn(certificatePatch)
    extendWith("extensions/extension.mpe")
    execute {
        ArgsFp.method.addInstructions(
            2,
            "invoke-static {p0, v0}, Lapp/template/extension/FireTvPatch;->onArgs(Landroid/content/Context;[Ljava/lang/String;)[Ljava/lang/String;\nmove-result-object v0"
        )
    }
}
