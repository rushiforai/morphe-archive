package app.hushmessenger.patches

import app.hushmessenger.patches.controls.activeProfile
import app.hushmessenger.patches.controls.controlProfiles
import app.hushmessenger.patches.controls.hookId
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import java.lang.ref.SoftReference
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.ZipFile
import kotlin.io.path.nameWithoutExtension
import kotlin.test.assertEquals
import org.junit.jupiter.api.Assumptions.assumeTrue

/** Every supported build's stock APK by version code, from the folder HUSH_NATIVE_FIXTURES names. */
internal fun stockApksByCode(): Map<Int, Path> {
    val root = System.getenv("HUSH_NATIVE_FIXTURES")
    assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
    val apks = Files.list(Path.of(root!!)).use { files -> files.filter { it.toString().endsWith(".apk") }.toList() }
        .associateBy { it.nameWithoutExtension.substringAfterLast('-').toInt() }.toSortedMap()
    assertEquals(MessengerTarget.VERSION_CODES.sorted(), apks.keys.toList(), "stock APKs in $root")
    return apks
}

/**
 * One stock APK for each distinct profile. 591 has 23 builds and most repeat another's code under a new version code, so
 * the lowest code stands for the builds that share its hooks. Each code's own record is checked in CompatProfileTest.
 */
internal fun stockApksByProfile(): List<Path> =
    stockApksByCode().entries.distinctBy { controlProfiles.getValue(it.key) }.map { it.value }

/** The methods the active profile records under [key], found in [apk]'s classes by their ids. */
internal fun recordedHooks(apk: Path, key: String): List<Method> {
    val byType = StockFixtureCache.classesByType(apk)
    return activeProfile.hooks.getValue(key).map { id ->
        byType.getValue(id.substringBefore("->")).methods.single { it.hookId() == id }
    }
}

/**
 * Caches parsed stock APK DEX files across native replay tests, keyed by the SHA-256 of the APK's
 * root `classes*.dex` entries. Each stock APK is hashed once per `(path, size, mtime)` and its
 * immutable dexlib2 structures are reused across tests (and evicted automatically under heap pressure).
 */
internal object StockFixtureCache {
    private const val MAX_CACHED_APKS = 4

    private data class FileStamp(val path: Path, val size: Long, val lastModifiedMillis: Long)

    private class CachedApk(
        val dexFiles: List<DexBackedDexFile>,
        val classes: List<ClassDef>,
        val classesByType: Map<String, ClassDef>,
    )

    private val stampToHash = ConcurrentHashMap<FileStamp, String>()
    private val cacheLock = Any()
    private val dexCache = object : LinkedHashMap<String, SoftReference<CachedApk>>(8, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, SoftReference<CachedApk>>?): Boolean =
            size > MAX_CACHED_APKS
    }

    /** Returns the hex SHA-256 digest of all root `.dex` entries in [apk], cached by file metadata. */
    internal fun dexHash(apk: Path): String {
        val normalized = apk.toAbsolutePath().normalize()
        val stamp = FileStamp(normalized, Files.size(normalized), Files.getLastModifiedTime(normalized).toMillis())
        return stampToHash.computeIfAbsent(stamp) { computeDexHash(normalized) }
    }

    /** Returns an unmodifiable list of the APK's parsed [DexBackedDexFile]s. */
    internal fun dexFiles(apk: Path): List<DexBackedDexFile> = load(apk).dexFiles

    /** Returns an unmodifiable list of all [ClassDef]s across all root DEX entries in [apk]. */
    internal fun classes(apk: Path): List<ClassDef> = load(apk).classes

    /** Returns an unmodifiable map from descriptor to [ClassDef] for [apk]. */
    internal fun classesByType(apk: Path): Map<String, ClassDef> = load(apk).classesByType

    private fun load(apk: Path): CachedApk {
        val hash = dexHash(apk)
        synchronized(cacheLock) {
            dexCache[hash]?.get()?.let { return it }
        }
        val container = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
        val dexes = Collections.unmodifiableList(container.dexEntryNames.map { container.getEntry(it)!!.dexFile })
        val classes = Collections.unmodifiableList(dexes.flatMap { it.classes })
        val byType = Collections.unmodifiableMap(classes.associateBy { it.type })
        val loaded = CachedApk(dexes, classes, byType)
        synchronized(cacheLock) {
            dexCache[hash]?.get()?.let { return it }
            dexCache[hash] = SoftReference(loaded)
        }
        return loaded
    }

    private fun computeDexHash(apk: Path): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        ZipFile(apk.toFile()).use { zip ->
            val dexEntries = zip.entries().asSequence()
                .filter { !it.isDirectory && !it.name.contains('/') && it.name.endsWith(".dex") }
                .sortedBy { it.name }
                .toList()
            for (entry in dexEntries) {
                digest.update(entry.name.toByteArray(Charsets.UTF_8))
                digest.update(0)
                zip.getInputStream(entry).use { input ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        digest.update(buffer, 0, read)
                    }
                }
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
