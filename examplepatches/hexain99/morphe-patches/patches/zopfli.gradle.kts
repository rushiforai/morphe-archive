import com.googlecode.pngtastic.core.processing.zopfli.Options
import com.googlecode.pngtastic.core.processing.zopfli.Zopfli
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.CRC32
import java.util.zip.Inflater
import java.util.zip.InflaterInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

// A script plugin gets no version catalog accessors, so the versions are here.
buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        // Zopfli, and the zip writer that takes what it wrote, recompress the patches file.
        classpath("com.github.depsypher:pngtastic:1.8")
        classpath("org.apache.commons:commons-compress:1.28.0")
    }
}

tasks.named<Jar>("jar") {
    // After the Morphe plugin has written the index of the patch classes into the patches file.
    // buildAndroid adds classes.dex and signs the file afterwards, so that entry keeps zlib's
    // compression.
    doLast { recompressArchive(archiveFile.get().asFile) }
}

/**
 * Rewrites the zip [archive] with every entry deflated by Zopfli, which writes the same format in
 * fewer bytes than zlib, or stored when deflating does not shrink it, as with a library that is
 * already compressed. Entries keep their order, names, and times. Each deflated entry is inflated
 * again and compared before the archive is replaced.
 */
fun recompressArchive(archive: File) {
    val zopfli = Zopfli(8 shl 20)
    val options = Options(Options.OutputFormat.DEFLATE, Options.BlockSplitting.FIRST, 15)
    val rewritten = File(archive.parentFile, "${archive.name}.zopfli")
    ZipFile(archive).use { source ->
        ZipArchiveOutputStream(rewritten).use { output ->
            for (entry in source.entries()) {
                val content = source.getInputStream(entry).use { it.readBytes() }
                val deflated = ByteArrayOutputStream().also { if (content.isNotEmpty()) zopfli.compress(options, content, it) }.toByteArray()
                val stored = content.isEmpty() || deflated.size >= content.size
                if (!stored && !inflate(deflated).contentEquals(content)) {
                    throw GradleException("Zopfli wrote ${entry.name} of ${archive.name} so that it does not inflate to what it was")
                }
                val rewrittenEntry = ZipArchiveEntry(entry.name).apply {
                    method = if (stored) ZipEntry.STORED else ZipEntry.DEFLATED
                    size = content.size.toLong()
                    compressedSize = if (stored) content.size.toLong() else deflated.size.toLong()
                    crc = CRC32().apply { update(content) }.value
                    time = entry.time
                }
                output.addRawArchiveEntry(rewrittenEntry, ByteArrayInputStream(if (stored) content else deflated))
            }
        }
    }
    Files.move(rewritten.toPath(), archive.toPath(), StandardCopyOption.REPLACE_EXISTING)
}

fun inflate(deflated: ByteArray): ByteArray {
    val inflater = Inflater(true)
    try {
        return InflaterInputStream(ByteArrayInputStream(deflated), inflater).readBytes()
    } finally {
        inflater.end()
    }
}
