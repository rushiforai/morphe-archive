package app.zaxor.patches

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import java.io.File
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Permanent cross-app Kotlin -> compiled `.mpe` DEX bridge verification test.
 *
 * Scans every Kotlin patch source under `patches/src/main/kotlin/` using a string-aware comment
 * stripper, expands Kotlin string templates while preserving JVM inner-class `$` separators, and
 * verifies every referenced `Lapp/zaxor/extension/...` and `Lorg/ungoogled/...` class, method
 * descriptor, static/virtual/direct polarity, public visibility, and field against that app's
 * compiled extension `.mpe` DEX bytecode.
 *
 * Prevents runtime `NoSuchMethodError` / `NoSuchFieldError` / `IllegalAccessError` /
 * `NoClassDefFoundError` regressions across all 36 apps (37 extension modules).
 */
class ExtensionBridgeVerificationTest {

    private data class MethodKey(val cls: String, val name: String, val proto: String)
    private data class FieldKey(val cls: String, val name: String, val type: String)
    private data class MemberMeta(val isStatic: Boolean, val isPublic: Boolean, val isPrivate: Boolean)

    private class ModuleIndex {
        val classes = mutableSetOf<String>()
        val superclasses = mutableMapOf<String, String?>()
        val interfaces = mutableMapOf<String, List<String>>()
        val methods = mutableMapOf<MethodKey, MemberMeta>()
        val fields = mutableMapOf<FieldKey, MemberMeta>()

        fun lookupMethod(cls: String, name: String, proto: String): MemberMeta? {
            val queue = ArrayDeque<String>()
            val visited = mutableSetOf<String>()
            queue.add(cls)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                if (!visited.add(cur)) continue
                methods[MethodKey(cur, name, proto)]?.let { return it }
                superclasses[cur]?.let { queue.add(it) }
                interfaces[cur]?.forEach { queue.add(it) }
            }
            return null
        }

        fun lookupField(cls: String, name: String, type: String): MemberMeta? {
            val queue = ArrayDeque<String>()
            val visited = mutableSetOf<String>()
            queue.add(cls)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                if (!visited.add(cur)) continue
                fields[FieldKey(cur, name, type)]?.let { return it }
                superclasses[cur]?.let { queue.add(it) }
                interfaces[cur]?.forEach { queue.add(it) }
            }
            return null
        }
    }

    private fun locateRepoRoot(): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "patches").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        error("Could not locate repository root from ${System.getProperty("user.dir")}")
    }

    private fun findBuiltMpeFiles(root: File): List<File> {
        val fromResources = File(root, "patches/build/resources/main/extensions")
            .takeIf { it.isDirectory }
            ?.listFiles { f -> f.isFile && f.extension == "mpe" }
            ?.sortedBy { it.name }
            .orEmpty()
        if (fromResources.size >= 37) return fromResources

        val fromExtensions = File(root, "extensions")
            .walkTopDown()
            .filter { it.isFile && it.extension == "mpe" && it.parentFile.name == "morphe" }
            .sortedBy { it.name }
            .toList()
        if (fromExtensions.size >= 37) return fromExtensions

        return File(root, "patches/build")
            .takeIf { it.isDirectory }
            ?.walkTopDown()
            ?.filter { it.isFile && it.extension == "mpe" }
            ?.sortedBy { it.name }
            ?.toList()
            .orEmpty()
    }

    private fun loadMpeModules(mpeFiles: List<File>): Map<String, ModuleIndex> {
        val modules = mutableMapOf<String, ModuleIndex>()
        for (mpe in mpeFiles) {
            val idx = ModuleIndex()
            val header = mpe.inputStream().use { inp -> ByteArray(4).also { inp.read(it) } }
            val isZip = header.size == 4 &&
                header[0] == 'P'.code.toByte() &&
                header[1] == 'K'.code.toByte() &&
                header[2] == 3.toByte() &&
                header[3] == 4.toByte()

            val dexFiles = if (isZip) {
                val extracted = mutableListOf<File>()
                ZipFile(mpe).use { zf ->
                    for (entry in zf.entries()) {
                        if (entry.name.endsWith(".dex")) {
                            val tmp = File.createTempFile("mpe_bridge_", ".dex")
                            tmp.deleteOnExit()
                            zf.getInputStream(entry).use { src -> tmp.outputStream().use { dst -> src.copyTo(dst) } }
                            extracted.add(tmp)
                        }
                    }
                }
                extracted
            } else {
                listOf(mpe)
            }

            try {
                for (dexFile in dexFiles) {
                    val dex = DexFileFactory.loadDexFile(dexFile, Opcodes.getDefault())
                    for (cls in dex.classes) {
                        val clsDesc = cls.type
                        idx.classes.add(clsDesc)
                        idx.superclasses[clsDesc] = cls.superclass
                        idx.interfaces[clsDesc] = cls.interfaces.toList()
                        for (m in cls.methods) {
                            val proto = "(" + m.parameterTypes.joinToString("") { it.toString() } + ")" + m.returnType
                            idx.methods[MethodKey(clsDesc, m.name, proto)] = MemberMeta(
                                isStatic = AccessFlags.STATIC.isSet(m.accessFlags),
                                isPublic = AccessFlags.PUBLIC.isSet(m.accessFlags),
                                isPrivate = AccessFlags.PRIVATE.isSet(m.accessFlags),
                            )
                        }
                        for (f in cls.fields) {
                            idx.fields[FieldKey(clsDesc, f.name, f.type)] = MemberMeta(
                                isStatic = AccessFlags.STATIC.isSet(f.accessFlags),
                                isPublic = AccessFlags.PUBLIC.isSet(f.accessFlags),
                                isPrivate = AccessFlags.PRIVATE.isSet(f.accessFlags),
                            )
                        }
                    }
                }
            } finally {
                if (isZip) dexFiles.forEach { it.delete() }
            }
            modules[mpe.name] = idx
        }
        return modules
    }

    /**
     * Strips Kotlin line and block comments while leaving single-line and raw triple-quoted string
     * literals completely intact, preventing corruption of URLs or glob patterns inside strings.
     */
    private fun stripKotlinComments(src: String): String {
        val out = StringBuilder(src.length)
        var i = 0
        val n = src.length
        while (i < n) {
            // Raw triple-quoted string literal
            if (i + 2 < n && src[i] == '"' && src[i + 1] == '"' && src[i + 2] == '"') {
                out.append("\"\"\"")
                i += 3
                while (i < n) {
                    if (i + 2 < n && src[i] == '"' && src[i + 1] == '"' && src[i + 2] == '"') {
                        out.append("\"\"\"")
                        i += 3
                        break
                    }
                    out.append(src[i++])
                }
                continue
            }
            // Normal string literal
            if (src[i] == '"') {
                out.append(src[i++])
                while (i < n) {
                    val ch = src[i++]
                    out.append(ch)
                    if (ch == '\\' && i < n) {
                        out.append(src[i++])
                    } else if (ch == '"') {
                        break
                    }
                }
                continue
            }
            // Line comment
            if (i + 1 < n && src[i] == '/' && src[i + 1] == '/') {
                i += 2
                while (i < n && src[i] != '\n') i++
                continue
            }
            // Block comment (supports Kotlin nested block comments)
            if (i + 1 < n && src[i] == '/' && src[i + 1] == '*') {
                var depth = 1
                i += 2
                while (i < n && depth > 0) {
                    if (i + 1 < n && src[i] == '/' && src[i + 1] == '*') {
                        depth++
                        i += 2
                    } else if (i + 1 < n && src[i] == '*' && src[i + 1] == '/') {
                        depth--
                        i += 2
                    } else {
                        if (src[i] == '\n') out.append('\n')
                        i++
                    }
                }
                continue
            }
            out.append(src[i++])
        }
        return out.toString()
    }

    private fun appModulesFor(app: String, allModules: Map<String, ModuleIndex>): List<ModuleIndex> {
        val names = when (app) {
            "maps" -> listOf("maps.mpe", "maps-car.mpe")
            else -> listOf("$app.mpe")
        }
        return names.mapNotNull { allModules[it] }.ifEmpty { allModules.values.toList() }
    }

    @Test
    fun `every Kotlin patch extension DEX bridge call and field matches compiled mpe bytecode`() {
        val root = locateRepoRoot()
        val mpeFiles = findBuiltMpeFiles(root)
        assertTrue(
            mpeFiles.size >= 37,
            "Expected >= 37 compiled extension .mpe files across all 36 apps (37 modules) before running :patches:test, found ${mpeFiles.size}: ${mpeFiles.map { it.name }}",
        )
        val modules = loadMpeModules(mpeFiles)
        val totalClasses = modules.values.sumOf { it.classes.size }
        val totalMethods = modules.values.sumOf { it.methods.size }
        assertTrue(
            totalClasses >= 100 && totalMethods >= 500,
            "Compiled .mpe index unexpectedly small: $totalClasses classes, $totalMethods methods",
        )

        val kotlinRoot = File(root, "patches/src/main/kotlin")
        val ktFiles = kotlinRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.sortedBy { it.path }.toList()

        val constRe = Regex("""(?:private\s+|internal\s+|public\s+)?(?:const\s+)?val\s+([A-Za-z0-9_]+)\s*(?::\s*String\s*)?=\s*"([^"\n]+)"""")
        val sharedConstRe = Regex("""(?:^|\n)\s*(?:internal\s+)?const\s+val\s+([A-Za-z0-9_]+)\s*=\s*"([^"\n]+)"""")
        val templateRe = Regex("""\$\{([A-Za-z0-9_.]+)\}|\$([A-Za-z0-9_]+)""")
        val sharedConstStems = setOf(
            "Constants", "ExtensionClasses", "MessengerConstants", "SpotifyConstants",
            "ThreadsConstants", "SoundCloudConstants", "NetflixConstants", "InstagramConstants",
            "LocketConstants", "TinderConstants", "PhotosConstants", "DiscordConstants",
            "FacebookConstants", "CapCutConstants",
            "GboardConstants", "WhatsAppConstants", "YouTubeTvConstants", "YouTubeKidsConstants",
            "YouTubeUnpluggedConstants", "YouTubeTvUnpluggedConstants", "YouTubeVrConstants",
            "TelegramConstants", "CandyCrushConstants", "SubwaySurfersConstants",
            "TikTokConstants", "TwitterConstants", "TwitchConstants", "LineConstants",
            "TruecallerConstants", "FacebookLiteConstants", "DuolingoConstants",
            "CamScannerConstants", "NetflixTvConstants", "PicsArtConstants", "Cloudflare1111Constants",
        )
        val dollarSentinel = "\u0001"

        val appConsts = mutableMapOf<String, MutableMap<String, String>>()
        val rawFileConsts = mutableMapOf<File, MutableMap<String, String>>()

        for (kf in ktFiles) {
            val text = stripKotlinComments(kf.readText())
            val relParts = kf.relativeTo(kotlinRoot).invariantSeparatorsPath.split("/")
            val app = relParts.getOrNull(3) ?: "root"
            val appMap = appConsts.getOrPut(app) { mutableMapOf() }
            val localMap = mutableMapOf<String, String>()
            for (m in constRe.findAll(text)) {
                val k = m.groupValues[1]
                val v = m.groupValues[2]
                localMap[k] = v
                if (kf.nameWithoutExtension in sharedConstStems) {
                    appMap[k] = v
                    appMap["${kf.nameWithoutExtension}.$k"] = v
                }
            }
            for (m in sharedConstRe.findAll(text)) {
                appMap[m.groupValues[1]] = m.groupValues[2]
            }
            rawFileConsts[kf] = localMap
        }

        fun resolveTemplates(input: String, localMap: Map<String, String>, appMap: Map<String, String>): String {
            var cur = input
                .replace("\${'$'}", dollarSentinel)
                .replace("\\$", dollarSentinel)
            repeat(4) {
                val next = templateRe.replace(cur) { mr ->
                    val expr = mr.groupValues[1].ifEmpty { mr.groupValues[2] }
                    localMap[expr] ?: appMap[expr] ?: mr.value
                }
                if (next == cur) return cur
                cur = next
            }
            return cur
        }

        for ((_, map) in appConsts) {
            repeat(3) {
                for (k in map.keys.toList()) {
                    map[k] = resolveTemplates(map.getValue(k), map, map)
                }
            }
        }

        // After resolveTemplates, escaped JVM inner-class '$' lives as dollarSentinel (\u0001).
        val invokeRe = Regex(
            """\b(invoke-(?:static|virtual|direct|interface|super)(?:/range)?)\s*\{[^}\n]*\},\s*(L(?:app/zaxor/extension|app/zaxor/aurora|org/ungoogled|patches/maps/gearslip|app/danielthemaniel|nl/johninnl|app/waze/elevenlabs)/[A-Za-z0-9_/\u0001$]+;)->([A-Za-z0-9_<>\u0001$]+)(\([^)\n]*\)(?:\[*[ZBCSIJFDV]|\[*L[^;\s",\n\\]+;))""",
        )
        val fieldRe = Regex(
            """\b(sget|sput|iget|iput)(?:-[a-z]+)?\s+[^,\n]+,\s*(?:[^,\n]+,\s*)?(L(?:app/zaxor/extension|app/zaxor/aurora|org/ungoogled|patches/maps/gearslip|app/danielthemaniel|nl/johninnl|app/waze/elevenlabs)/[A-Za-z0-9_/\u0001$]+;)->([A-Za-z0-9_\u0001$]+):(\[*[ZBCSIJFD]|\[*L[^;\s",\n\\]+;)""",
        )

        val issues = mutableListOf<String>()
        var checkedInvokes = 0
        var checkedFields = 0
        var dynamicSkipped = 0

        for (kf in ktFiles) {
            val relPath = kf.relativeTo(root).invariantSeparatorsPath
            val relParts = kf.relativeTo(kotlinRoot).invariantSeparatorsPath.split("/")
            val app = relParts.getOrNull(3) ?: "root"
            val appMap = appConsts[app].orEmpty()
            val rawLocal = rawFileConsts[kf].orEmpty()
            val localMap = rawLocal.mapValues { (_, v) -> resolveTemplates(v, rawLocal, appMap) }
            val appIndices = appModulesFor(app, modules)

            val expanded = resolveTemplates(stripKotlinComments(kf.readText()), localMap, appMap)

            for (m in invokeRe.findAll(expanded)) {
                val op = m.groupValues[1]
                val rawCls = m.groupValues[2]
                val rawName = m.groupValues[3]
                val rawProto = m.groupValues[4].replace(Regex("""\s+"""), "")
                // Unescaped '$' or '{' indicates a runtime-computed Kotlin template parameter (e.g. $methodName).
                if ('$' in rawCls || '$' in rawName || '$' in rawProto || '{' in rawProto) {
                    dynamicSkipped++
                    continue
                }
                val cls = rawCls.replace(dollarSentinel, "$")
                val name = rawName.replace(dollarSentinel, "$")
                val proto = rawProto.replace(dollarSentinel, "$")
                checkedInvokes++

                val ownerIdx = appIndices.firstOrNull { cls in it.classes }
                if (ownerIdx == null) {
                    issues.add("MISSING_CLASS $relPath (app=$app): $cls->$name$proto")
                    continue
                }
                val meta = ownerIdx.lookupMethod(cls, name, proto)
                if (meta == null) {
                    issues.add("MISSING_METHOD $relPath: $op $cls->$name$proto")
                } else {
                    if (op.startsWith("invoke-static") && !meta.isStatic) {
                        issues.add("STATIC_MISMATCH $relPath: $op targets non-static $cls->$name$proto")
                    } else if (!op.startsWith("invoke-static") && meta.isStatic) {
                        issues.add("INSTANCE_MISMATCH $relPath: $op targets static $cls->$name$proto")
                    }
                    if (op.startsWith("invoke-direct") && name != "<init>" && !meta.isPrivate) {
                        issues.add("DIRECT_MISMATCH $relPath: $op targets non-private non-ctor $cls->$name$proto")
                    }
                    if ((op.startsWith("invoke-virtual") || op.startsWith("invoke-interface")) &&
                        (name == "<init>" || meta.isPrivate)
                    ) {
                        issues.add("VIRTUAL_MISMATCH $relPath: $op targets private/ctor $cls->$name$proto")
                    }
                    if (!meta.isPublic) {
                        issues.add("NON_PUBLIC_BRIDGE $relPath: $op targets non-public $cls->$name$proto")
                    }
                }
            }

            for (m in fieldRe.findAll(expanded)) {
                val op = m.groupValues[1]
                val rawCls = m.groupValues[2]
                val rawName = m.groupValues[3]
                val rawType = m.groupValues[4]
                if ('$' in rawCls || '$' in rawName || '$' in rawType || '{' in rawType) {
                    dynamicSkipped++
                    continue
                }
                val cls = rawCls.replace(dollarSentinel, "$")
                val name = rawName.replace(dollarSentinel, "$")
                val ftype = rawType.replace(dollarSentinel, "$")
                checkedFields++

                val ownerIdx = appIndices.firstOrNull { cls in it.classes }
                if (ownerIdx == null) {
                    issues.add("MISSING_FIELD_CLASS $relPath (app=$app): $cls->$name:$ftype")
                    continue
                }
                val meta = ownerIdx.lookupField(cls, name, ftype)
                if (meta == null) {
                    issues.add("MISSING_FIELD $relPath: $op $cls->$name:$ftype")
                } else {
                    if ((op == "sget" || op == "sput") && !meta.isStatic) {
                        issues.add("FIELD_STATIC_MISMATCH $relPath: $op targets instance field $cls->$name:$ftype")
                    } else if ((op == "iget" || op == "iput") && meta.isStatic) {
                        issues.add("FIELD_INSTANCE_MISMATCH $relPath: $op targets static field $cls->$name:$ftype")
                    }
                    if (!meta.isPublic) {
                        issues.add("NON_PUBLIC_FIELD $relPath: $op targets non-public $cls->$name:$ftype")
                    }
                }
            }
        }

        assertTrue(
            checkedInvokes >= 1000,
            "Expected >= 1000 verified extension DEX bridge invocations across all 36 apps (37 extension modules), only checked $checkedInvokes",
        )
        assertTrue(
            dynamicSkipped <= 120,
            "Unexpectedly high dynamic/unresolved bridge references ($dynamicSkipped) — check template resolution",
        )
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} broken Kotlin -> .mpe DEX bridge reference(s) (checked $checkedInvokes invokes, $checkedFields fields, $dynamicSkipped dynamic):\n" +
                issues.joinToString("\n"),
        )
    }
}
