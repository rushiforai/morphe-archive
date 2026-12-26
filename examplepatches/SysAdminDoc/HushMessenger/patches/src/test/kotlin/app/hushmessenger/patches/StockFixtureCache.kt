package app.hushmessenger.patches

import app.hushmessenger.patches.controls.activeProfile
import app.hushmessenger.patches.controls.controlProfiles
import app.hushmessenger.patches.controls.findControls
import app.hushmessenger.patches.controls.hookId
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import java.lang.ref.SoftReference
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.Collections
import java.util.IdentityHashMap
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
    /**
     * Builds besides the ones standing for a profile, kept for the calls a test makes on one build in a row. The tests that
     * go through all 23 visit each once, in the same order, so a longer list never hits again and only fills the heap: with
     * four, a 2 GB nativeTest fork ran short and G1 cleared every soft reference here, the profile builds and their walks
     * included, and three later tests walked all six builds again.
     */
    private const val MAX_CACHED_APKS = 1

    private data class FileStamp(val path: Path, val size: Long, val lastModifiedMillis: Long)

    private class CachedApk(
        val dexFiles: List<DexBackedDexFile>,
        val classes: List<ClassDef>,
        val classesByType: Map<String, ClassDef>,
    ) {
        /** What findControls found here under each profile it ran with, as [stockControls] hands it out again. */
        val controls = IdentityHashMap<Any, ControlsRun>()
    }

    private val stampToHash = ConcurrentHashMap<FileStamp, String>()
    private val cacheLock = Any()
    private val dexCache = object : LinkedHashMap<String, SoftReference<CachedApk>>(8, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, SoftReference<CachedApk>>?): Boolean =
            size > MAX_CACHED_APKS
    }

    /**
     * The build standing for each profile ([stockApksByProfile]). The native tests that walk a build per profile go through
     * all six in turn, which the list above never held, so each walk parsed its build again and lost its controls.
     * Every build has dex bytes of its own (the version code is in them), so no two share a parse.
     */
    private val profileBuilds = HashMap<String, SoftReference<CachedApk>>()

    private fun standsForProfile(apk: Path): Boolean {
        val code = apk.nameWithoutExtension.substringAfterLast('-').toIntOrNull() ?: return false
        val profile = controlProfiles[code] ?: return false
        return controlProfiles.filterValues { it == profile }.keys.min() == code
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

    /**
     * findControls over [classes], walked once per build and active profile when [classes] is a cached build's list. A
     * walk leaves its build's recipes, routes and getter names in the patch's top-level vars, which validation and
     * injection read next, so a call that reuses a walk sets those back to what it left. Other classes are walked each time.
     */
    internal fun controls(classes: List<ClassDef>): Map<String, List<Method>> {
        val cached = synchronized(cacheLock) {
            (profileBuilds.values + dexCache.values).firstNotNullOfOrNull { ref -> ref.get()?.takeIf { it.classes === classes } }
        } ?: return findControls(classes)
        return synchronized(cached.controls) { ControlsMemo.controls(cached.controls, activeProfile, classes) }
    }

    private fun load(apk: Path): CachedApk {
        val hash = dexHash(apk)
        val cache = if (standsForProfile(apk)) profileBuilds else dexCache
        synchronized(cacheLock) {
            cache[hash]?.get()?.let { return it }
        }
        val container = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
        val dexes = Collections.unmodifiableList(container.dexEntryNames.map { container.getEntry(it)!!.dexFile })
        val classes = Collections.unmodifiableList(dexes.flatMap { it.classes })
        val byType = Collections.unmodifiableMap(classes.associateBy { it.type })
        val loaded = CachedApk(dexes, classes, byType)
        synchronized(cacheLock) {
            cache[hash]?.get()?.let { return it }
            cache[hash] = SoftReference(loaded)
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

/**
 * findControls over a stock build's classes as [StockFixtureCache.classes] gave them, walked once per build and active
 * profile: seven native tests walk every profile's build, about 25 s a walk, and each found the same.
 */
internal fun stockControls(classes: List<ClassDef>): Map<String, List<Method>> = StockFixtureCache.controls(classes)

/** What one walk found, and the value it left in every top-level var of the patch. */
internal class ControlsRun(val found: Map<String, List<Method>>, val left: Map<Field, Any?>)

/** Walks once per key of the [runs] it's given and, when the key comes back, puts back the vars any walk has changed. */
internal object ControlsMemo {
    /** Every var some walk changed, which a reused walk sets back. One that no walk touches, like activeProfile, stays. */
    private val walkVars = LinkedHashSet<Field>()

    @Synchronized fun controls(runs: MutableMap<Any, ControlsRun>, key: Any, classes: Iterable<ClassDef>): Map<String, List<Method>> {
        runs[key]?.let { run ->
            for (field in walkVars) field.set(null, run.left[field])
            return run.found.copied()
        }
        val before = patchVars.associateWith { it.get(null) }
        val found = findControls(classes)
        val left = patchVars.associateWith { it.get(null) }
        patchVars.filterTo(walkVars) { before[it] != left[it] }
        runs[key] = ControlsRun(found.copied(), left)
        return found
    }

    private fun Map<String, List<Method>>.copied(): Map<String, List<Method>> = mapValues { it.value.toMutableList() }
}

/** Every Kotlin file's `Kt` class in the patch, where its top-level vals and vars live as static fields. */
internal val patchKtClasses: List<Class<*>> by lazy {
    val anchor = Class.forName("app.hushmessenger.patches.controls.ControlHooksKt")
    val root = Path.of(anchor.protectionDomain.codeSource.location.toURI())
    val names = if (Files.isDirectory(root)) {
        Files.walk(root).use { paths -> paths.map { root.relativize(it).toString().replace('\\', '/') }.toList() }
    } else {
        ZipFile(root.toFile()).use { zip -> zip.entries().asSequence().map { it.name }.toList() }
    }
    names.filter { it.startsWith("app/hushmessenger/patches/") && it.endsWith("Kt.class") }.sorted()
        .map { Class.forName(it.removeSuffix(".class").replace('/', '.'), false, anchor.classLoader) }
}

/** Every top-level var in the patch's classes: a Kotlin file's `var` is a static field of its `Kt` class, a `val` a final one. */
internal val patchVars: List<Field> by lazy {
    patchKtClasses.flatMap { cls -> cls.declaredFields.filter { Modifier.isStatic(it.modifiers) && !Modifier.isFinal(it.modifiers) && !it.isSynthetic } }
        .onEach { it.isAccessible = true }
}
