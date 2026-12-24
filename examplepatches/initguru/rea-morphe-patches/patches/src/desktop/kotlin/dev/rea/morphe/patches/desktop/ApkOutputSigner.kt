package dev.rea.morphe.patches.desktop

import com.android.apksig.ApkSigner
import com.android.apksig.ApkSignerEngine
import com.android.apksig.ApkSignerEngine.InputJarEntryInstructions
import com.android.apksig.DefaultApkSignerEngine
import com.android.apksig.KeyConfig
import com.android.apksig.util.DataSink
import com.android.apksig.util.DataSource
import com.android.apksig.util.DataSources
import com.android.apksig.util.ReadableDataSink
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import java.nio.file.StandardOpenOption.READ
import java.nio.file.StandardOpenOption.WRITE
import java.security.KeyStore
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.Signature
import java.security.cert.X509Certificate

internal class InvalidKeyConfiguration : Exception()

internal class OutputSigningKey private constructor(
    private val privateKey: PrivateKey,
    private val leaf: X509Certificate,
) {
    val sha1 = digestHex("SHA-1", leaf.encoded)
    val sha256 = digestHex("SHA-256", leaf.encoded)

    fun sign(input: Path, output: Path, beforeForce: (FileChannel) -> Unit, afterForce: (FileChannel) -> Unit) {
        FileChannel.open(input, READ, NOFOLLOW_LINKS).use { source ->
            val limit = DesktopHost.admissionBudget.maxStagedBytes - source.size()
            FileChannel.open(output, setOf(CREATE_NEW, WRITE, NOFOLLOW_LINKS),
                TrustedStagingLocation.ownerFile).use { channel ->
                val engine = DefaultApkSignerEngine.Builder(listOf(DefaultApkSignerEngine.SignerConfig.Builder(
                    "rea-patch", KeyConfig.Jca(privateKey), listOf(leaf),
                ).build()), 26)
                    .setV1SigningEnabled(false)
                    .setV2SigningEnabled(true)
                    .setV3SigningEnabled(true)
                    .setOtherSignersSignaturesPreserved(false)
                    .build()
                // apksig's default JAR policy skips directories even with v1 disabled.
                val directoryPreservingEngine = object : ApkSignerEngine by engine {
                    override fun inputJarEntry(entryName: String): InputJarEntryInstructions =
                        if (entryName.endsWith('/')) InputJarEntryInstructions(InputJarEntryInstructions.OutputPolicy.OUTPUT)
                        else engine.inputJarEntry(entryName)
                }
                // The engine-based builder leaves v4 disabled.
                FileChannel.open(output, READ, NOFOLLOW_LINKS).use { reader ->
                    ApkSigner.Builder(directoryPreservingEngine)
                        .setInputApk(DataSources.asDataSource(source))
                        .setOutputApk(SigningSink(channel, reader, limit))
                        .setAlignmentPreserved(true)
                        .build().sign()
                }
                // The sink is unbuffered. Finish signing and force before this channel closes.
                beforeForce(channel)
                channel.force(true)
                afterForce(channel)
            }
        }
    }

    companion object {
        private const val PASSWORD_MAX_BYTES = 4096
        private const val KEY_MATCH_CHALLENGE_BYTES = 32

        fun load(keystore: Path, alias: String, passwordFile: Path?): OutputSigningKey {
            val password = password(passwordFile)
            try {
                val store = KeyStore.getInstance("PKCS12")
                val protection = KeyStore.PasswordProtection(password)
                val entry = try {
                    require(Files.isRegularFile(keystore))
                    Files.newInputStream(keystore).use { input ->
                        // JDK PKCS12 compatibility mode can otherwise transparently read JKS.
                        val buffered = input.buffered()
                        buffered.mark(1)
                        require(buffered.read() == 0x30) // PKCS#12 PFX is an ASN.1 SEQUENCE.
                        buffered.reset()
                        store.load(buffered, password)
                    }
                    require(store.entryInstanceOf(alias, KeyStore.PrivateKeyEntry::class.java))
                    store.getEntry(alias, protection) as KeyStore.PrivateKeyEntry
                } catch (_: Exception) {
                    throw InvalidKeyConfiguration()
                } finally {
                    protection.destroy()
                }
                val certificate = entry.certificate as? X509Certificate ?: throw InvalidKeyConfiguration()
                val key = entry.privateKey
                val signature = Signature.getInstance(when (key.algorithm) {
                    "RSA" -> "SHA256withRSA"
                    "EC" -> "SHA256withECDSA"
                    "DSA" -> "SHA256withDSA"
                    else -> throw InvalidKeyConfiguration()
                })
                val challenge = ByteArray(KEY_MATCH_CHALLENGE_BYTES).apply(SecureRandom()::nextBytes)
                signature.initSign(key)
                signature.update(challenge)
                val proof = signature.sign()
                signature.initVerify(certificate)
                signature.update(challenge)
                check(signature.verify(proof))
                return OutputSigningKey(key, certificate)
            } finally {
                password.fill('\u0000')
            }
        }

        private fun password(file: Path?): CharArray {
            if (file == null) return System.console()?.readPassword("Store password: ") ?: throw InvalidKeyConfiguration()
            val bytes = ByteArray(PASSWORD_MAX_BYTES + 1)
            return try {
                val length = StageDirectory.readPasswordFile(file, bytes)
                require(length in 1..PASSWORD_MAX_BYTES)
                var end = length
                if (bytes[end - 1] == '\n'.code.toByte()) {
                    end--
                    if (end > 0 && bytes[end - 1] == '\r'.code.toByte()) end--
                }
                require(end > 0)
                val decoded = Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes, 0, end))
                try {
                    require((0 until decoded.length).none { decoded[it].isISOControl() })
                    CharArray(decoded.length).also { decoded.get(it) }
                } finally {
                    decoded.array().fill('\u0000')
                }
            } catch (_: Exception) {
                throw InvalidKeyConfiguration()
            } finally {
                bytes.fill(0)
            }
        }
    }
}

internal class SigningSink(
    private val channel: FileChannel, reader: FileChannel, private val limit: Long,
) : ReadableDataSink {
    // apksig's file data source seeks its channel while feeding digest chunks.
    private val source = DataSources.asDataSource(reader)
    private var writePosition = 0L
    @Synchronized
    override fun size(): Long = writePosition
    override fun feed(offset: Long, size: Long, sink: DataSink) = source.feed(offset, size, sink)
    override fun getByteBuffer(offset: Long, size: Int): ByteBuffer = source.getByteBuffer(offset, size)
    override fun copyTo(offset: Long, size: Int, destination: ByteBuffer) = source.copyTo(offset, size, destination)
    override fun slice(offset: Long, size: Long): DataSource = source.slice(offset, size)
    override fun consume(bytes: ByteArray, offset: Int, length: Int) =
        consume(ByteBuffer.wrap(bytes, offset, length))
    @Synchronized
    override fun consume(buffer: ByteBuffer) {
        if (buffer.remaining() > limit - writePosition) throw IOException("signed stage budget exceeded")
        while (buffer.hasRemaining()) writePosition += channel.write(buffer, writePosition)
    }
}
