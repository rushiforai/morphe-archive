package util

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import java.io.ByteArrayInputStream
import java.io.File
import java.lang.ref.WeakReference
import java.lang.reflect.Modifier
import java.net.URLClassLoader
import java.nio.ByteBuffer
import java.util.jar.JarFile
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

/**
 * Prints per-fingerprint match health for a decompiled app / APK / dex set.
 *
 * Usage: <bundle.mpp> <apk|apks|xapk|dir-with-dex> [--markdown]
 *
 * Columns:
 *  - fingerprint: Fingerprint.toString() summary
 *  - matches: number of methods matched (0, 1, 2+)
 *  - renamed: whether the fingerprint anchors on an R8-renamed class or method
 *    name (single/two-character package/class segments or method names)
 *  - anchor: stable class name / strings / behavioural(or other)
 *
 * This runs from the test classpath and is never included in the shipped patch
 * JAR. It exists so docs anchor tables can be generated instead of hand-written.
 */
object FingerprintHealth {
    private val RENAMED_CLASS = Regex("""L(?:[a-z0-9]{1,2}/)+[a-z0-9]{1,2};""")
    private val RENAMED_METHOD = Regex("""[a-z0-9]{1,2}""")
    private var matchErrors = 0
    private var firstMatchError: String? = null

    @JvmStatic
    fun main(args: Array<String>) {
        require(args.size >= 2) {
            "Usage: FingerprintHealth <bundle.mpp> <apk|apks|xapk|dir-with-dex> [--markdown]"
        }
        val bundle = File(args[0])
        val target = File(args[1])
        val markdown = "--markdown" in args.drop(2)
        require(bundle.isFile) { "Bundle not found: $bundle" }
        require(target.exists()) { "Target not found: $target" }

        // Loading patches initialises top-level patch vals; forcing every patch
        // class/helper class to initialise also constructs fingerprints referenced
        // only from inside execute lambdas (e.g. *Fingerprints.kt helper vals).
        val patches = loadPatchesFromJar(setOf(bundle))
        val keepAlive = initialiseAllPatchClasses(bundle)
        val fingerprints = fingerprintsFromRegistry()
            .ifEmpty { error("No fingerprints were registered after loading ${patches.size} patches") }
        val classes = loadClasses(target)
        if (classes.isEmpty()) error("No dex classes found in $target")

        val rows = fingerprints.map { fp ->
            var count = 0
            for (classDef in classes) {
                for (method in classDef.methods) {
                    if (matches(fp, method, classDef)) count++
                }
            }
            HealthRow(fp, count)
        }
        // Keep the bundle classloader alive while all fingerprint lambdas are used.
        keepAlive.close()
        val sortedRows = rows.sortedWith(compareByDescending<HealthRow> { it.matches == 0 }
            .thenByDescending { it.matches > 1 }
            .thenByDescending { it.renamedAnchor }
            .thenBy { it.summary })

        val zero = rows.count { it.matches == 0 }
        val one = rows.count { it.matches == 1 }
        val multi = rows.count { it.matches > 1 }
        val renamed = rows.count { it.renamedAnchor }
        val seen = mutableMapOf<String, Int>()
        fun label(row: HealthRow): String {
            val n = seen.merge(row.summary, 1, Int::plus)!!
            return if (n == 1) row.summary else "${row.summary} (#$n)"
        }
        if (markdown) {
            println("| Fingerprint | Matches | Renamed-name anchor | Anchor kind |")
            println("|---|---:|---|---|")
            sortedRows.forEach { row ->
                println("| `${label(row).replace("|", "\\|")}` | ${row.matches} | ${if (row.renamedAnchor) "yes" else "no"} | ${row.anchorKind} |")
            }
            println()
            println("Totals: ${rows.size} fingerprints — 0 matches: $zero, 1 match: $one, 2+ matches: $multi, renamed-name anchors: $renamed")
        } else {
            println(String.format("%-4s %-5s %-8s %s", "MATCH", "RENAMED", "KIND", "FINGERPRINT"))
            sortedRows.forEach { row ->
                println(String.format("%-4d %-5s %-8s %s", row.matches, if (row.renamedAnchor) "yes" else "no", row.anchorKind, label(row)))
            }
            println("Totals: ${rows.size} fingerprints — 0 matches: $zero, 1 match: $one, 2+ matches: $multi, renamed-name anchors: $renamed")
        }
        if (matchErrors > 0) {
            System.err.println("fingerprint-health: $matchErrors checks threw (first: $firstMatchError)")
        }
    }

    private fun matches(fp: Fingerprint, method: Method, classDef: ClassDef): Boolean =
        try {
            // matchOrNull caches its successful match in Fingerprint._matchOrNull;
            // clear it before each probe so the count is per-method, not sticky.
            fp.clearMatch()
            fp.matchOrNull(method, classDef) != null
        } catch (t: Throwable) {
            matchErrors++
            if (firstMatchError == null) firstMatchError = "${t.javaClass.simpleName}: ${t.message}"
            false
        }

    private fun initialiseAllPatchClasses(bundle: File): URLClassLoader {
        val classNames = JarFile(bundle).use { jar ->
            jar.entries().asSequence()
                .filter {
                    !it.isDirectory &&
                        it.name.endsWith(".class") &&
                        it.name.startsWith("app/template/patches/") &&
                        '$' !in it.name
                }
                .map { it.name.removeSuffix(".class").replace('/', '.') }
                .toList()
        }
        val loader = URLClassLoader(
            arrayOf(bundle.toURI().toURL()),
            FingerprintHealth::class.java.classLoader,
        )
        var failures = 0
        var firstFailure: String? = null
        classNames.forEach { name ->
            try {
                Class.forName(name, true, loader)
            } catch (t: Throwable) {
                failures++
                if (firstFailure == null) firstFailure = "$name: ${t.javaClass.simpleName}: ${t.message}"
            }
        }
        if (failures > 0) {
            System.err.println("fingerprint-health: $failures patch class(es) failed to initialise (first: $firstFailure)")
        }
        return loader
    }

    private fun fingerprintsFromRegistry(): List<Fingerprint> {
        val field = Fingerprint::class.java.declaredFields
            .firstOrNull { Modifier.isStatic(it.modifiers) && it.type == List::class.java }
            ?: error("Fingerprint registry field not found")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val refs = field.get(null) as List<WeakReference<Fingerprint>>
        return refs.mapNotNull { it.get() }.distinctBy { System.identityHashCode(it) }
    }

    private fun loadClasses(target: File): List<ClassDef> {
        val dexBlobs = mutableListOf<ByteArray>()
        if (target.isDirectory) {
            target.walkTopDown().filter { it.isFile && it.extension.equals("dex", true) }
                .forEach { dexBlobs += it.readBytes() }
            if (dexBlobs.isEmpty()) {
                error("Directory $target has no .dex files (pass an APK or a directory of extracted dex files)")
            }
        } else {
            val ext = target.extension.lowercase()
            if (ext == "dex") {
                dexBlobs += target.readBytes()
            } else {
                collectFromZip(target, dexBlobs, depth = 0)
            }
        }
        return dexBlobs.flatMap { bytes ->
            DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(bytes)).classes.toList()
        }
    }

    private fun collectFromZip(file: File, out: MutableList<ByteArray>, depth: Int) {
        if (depth > 3) return
        ZipFile(file).use { zip ->
            zip.entries().asSequence().forEach { entry ->
                if (entry.isDirectory) return@forEach
                val name = entry.name
                when {
                    Regex("""classes\d*\.dex""").matches(name.substringAfterLast('/')) -> {
                        zip.getInputStream(entry).use { out += it.readBytes() }
                    }
                    name.endsWith(".apk") || name.endsWith(".apks") || name.endsWith(".apkm") -> {
                        val bytes = zip.getInputStream(entry).use { it.readBytes() }
                        collectFromZipStream(bytes, out, depth + 1)
                    }
                }
            }
        }
    }

    private fun collectFromZipStream(bytes: ByteArray, out: MutableList<ByteArray>, depth: Int) {
        if (depth > 3) return
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            generatedSequence<Pair<String, ByteArray>> {
                while (true) {
                    val entry = zis.nextEntry ?: break
                    if (entry.isDirectory) continue
                    val data = zis.readBytes()
                    yield(entry.name to data)
                }
            }.toList().forEach { (name, data) ->
                when {
                    Regex("""classes\d*\.dex""").matches(name.substringAfterLast('/')) -> out += data
                    name.endsWith(".apk") || name.endsWith(".apks") || name.endsWith(".apkm") ->
                        collectFromZipStream(data, out, depth + 1)
                }
            }
        }
    }

    private fun <T> generatedSequence(block: suspend kotlin.sequences.SequenceScope<T>.() -> Unit): Sequence<T> =
        sequence(block)

    private data class HealthRow(val fp: Fingerprint, val matches: Int) {
        private fun getter(name: String): Any? =
            Fingerprint::class.java.methods.firstOrNull {
                it.name == name && it.parameterCount == 0
            }?.invoke(fp)

        val definingClass: String? = getter("getDefiningClass") as? String
        val methodName: String? = getter("getName") as? String
        private val strings: List<*> = (getter("getStrings") as? List<*>) ?: emptyList<Any>()
        private val stringFilters: List<*> = (getter("getStringFilters") as? List<*>) ?: emptyList<Any>()
        private val filters: List<*> = (getter("getFilters") as? List<*>) ?: emptyList<Any>()

        val summary: String = run {
            val raw = fp.toString()
            val text = if ('@' in raw) fp.javaClass.simpleName else raw
            text.replace(Regex("\\s+"), " ").take(160)
        }
        val renamedAnchor: Boolean =
            (definingClass != null && RENAMED_CLASS.matches(definingClass)) ||
                (methodName != null && RENAMED_METHOD.matches(methodName))

        val anchorKind: String = when {
            renamedAnchor -> "renamed-name"
            definingClass != null -> "class-name"
            strings.isNotEmpty() || stringFilters.isNotEmpty() -> "strings"
            filters.isNotEmpty() -> "filters"
            else -> "behavioural/other"
        }
    }
}
