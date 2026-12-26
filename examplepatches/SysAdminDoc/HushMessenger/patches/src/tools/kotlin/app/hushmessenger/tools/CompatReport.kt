package app.hushmessenger.tools

import app.hushmessenger.patches.coexist.CLONE_PATCH_NAME
import app.hushmessenger.patches.coexist.expectedCloneSitesFor
import app.hushmessenger.patches.coexist.fbnsSignersRead
import app.hushmessenger.patches.coexist.findCloneSites
import app.hushmessenger.patches.coexist.linkLaunchSites
import app.hushmessenger.patches.coexist.renameSharedPermissions
import app.hushmessenger.patches.coexist.requireLinkPackage
import app.hushmessenger.patches.controls.APP_COMPONENT_FACTORY
import app.hushmessenger.patches.controls.FDS_COLORS
import app.hushmessenger.patches.controls.INSTANTIATE_ACTIVITY
import app.hushmessenger.patches.controls.INSTANTIATE_APPLICATION
import app.hushmessenger.patches.controls.FACTORY_TYPE
import app.hushmessenger.patches.controls.LEGACY_DRAWER_ADD
import app.hushmessenger.patches.controls.LEGACY_KEY_CACHE
import app.hushmessenger.patches.controls.LEGACY_SECTION
import app.hushmessenger.patches.controls.SETTINGS
import app.hushmessenger.patches.controls.controlHooks
import app.hushmessenger.patches.controls.controlTitles
import app.hushmessenger.patches.controls.findControls
import app.hushmessenger.patches.controls.hasNativeBubbleActivity
import app.hushmessenger.patches.controls.hookId
import app.hushmessenger.patches.controls.isFdsColorsShape
import app.hushmessenger.patches.controls.isTokenColorMethod
import app.hushmessenger.patches.controls.likeSnippetInit
import app.hushmessenger.patches.controls.materialYouColorCalls
import app.hushmessenger.patches.controls.materialYouSurfaces
import app.hushmessenger.patches.controls.menuFolderCastIndex
import app.hushmessenger.patches.controls.menuFolderItemType
import app.hushmessenger.patches.controls.prepareLegacyDrawer
import app.hushmessenger.patches.controls.validateFactory
import app.hushmessenger.patches.controls.validateMenuDrawerAdd
import app.hushmessenger.patches.controls.validateMenuSettingsAdd
import app.hushmessenger.patches.controls.validateMenuSettingsBind
import app.hushmessenger.patches.controls.validateScreenHosts
import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import java.io.File
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.Path
import java.util.TreeMap
import java.util.TreeSet
import java.util.zip.ZipException
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Document
import org.w3c.dom.Element
import kotlin.io.path.writeText

internal const val PACKAGE = "com.facebook.orca"
private const val FACEBOOK_SIGNER = "e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1"
private const val META_SIGNER = "911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27"
private const val CLONE = CLONE_PATCH_NAME
private const val RESTORE_TRUST = "Restore screens on re-signed builds"

/**
 * The patches with profile hooks that controlPatch doesn't make, by name, so the report can name the patch a hook
 * belongs to. A hook neither these nor a control patch claims is checked under its own name.
 */
private val OTHER_PATCHES = linkedMapOf(
    "View stories anonymously" to listOf("anonymous_stories", "instant_seen"),
    "Save any story" to listOf("save_stories"),
    "Slide chats in and out" to listOf("chat_animation", "chat_fragment", "chat_inbox", "chat_legacy"),
    "Bold and italic text" to listOf("text_style"),
    "Open settings from menu" to listOf("menu_settings"),
    "Keep chat pop-ups" to listOf("chat_channel_keep", "chat_channel_raise"),
    "Fix videos in chat heads" to listOf("chat_head_video", "groot_texture_view"),
)

/** Every patch that reads hooks from the profile, by name, with the hooks it reads. */
internal fun profilePatches(): Map<String, List<String>> {
    val patches = LinkedHashMap<String, List<String>>()
    controlHooks.forEach { (key, hooks) -> patches[controlTitles[key] ?: key] = hooks.toList() }
    val claimed = patches.values.flatten().toMutableSet()
    OTHER_PATCHES.forEach { (name, hooks) -> hooks.filter { it !in claimed }.ifEmpty { null }?.let { patches[name] = it; claimed += it } }
    CONTROL_KEYS.filter { it !in claimed }.forEach { patches[it] = listOf(it) }
    return patches
}

/** aapt2 or apksigner from the newest build-tools of the Android SDK, or null. */
internal fun findTool(name: String): File? {
    val sdk = System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT")
        ?: File(System.getProperty("user.home"), "AppData/Local/Android/Sdk").takeIf { it.isDirectory }?.path ?: return null
    val versions = File(sdk, "build-tools").listFiles()?.filter { it.isDirectory }.orEmpty()
    val windows = System.getProperty("os.name", "").lowercase().contains("win")
    // As text, 9.0.0 outranks 36.1.0 and 37.0.0-rc1 outranks 37.0.0, so sort by the numbers.
    for (dir in versions.sortedByDescending { versionKey(it.name) }) {
        for (extension in if (windows) listOf(".exe", ".bat", "") else listOf("")) {
            File(dir, name + extension).takeIf { it.isFile }?.let { return it }
        }
    }
    return null
}

/** A sort key where 36.1.0 outranks 9.0.0 and a final build outranks its release candidates. */
internal fun versionKey(name: String): String =
    Regex("\\d+|[^\\d.]+").findAll(name).joinToString("") { part ->
        if (part.value[0].isDigit()) "%012d.".format(part.value.take(12).toLong()) else part.value
    } + "~"

private fun run(vararg command: String): Pair<Int, String>? = runCatching {
    val process = ProcessBuilder(*command).redirectErrorStream(true).start()
    val output = process.inputStream.readAllBytes().toString(Charsets.UTF_8)
    process.waitFor() to output
}.getOrNull()

internal class ApkInfo(val packageName: String?, val versionName: String?, val versionCode: String?)

/** The package, version name and version code aapt2 reads from [apk], or null without aapt2. */
internal fun apkInfo(apk: File): ApkInfo? {
    val aapt2 = findTool("aapt2") ?: return null
    val (_, output) = run(aapt2.path, "dump", "badging", apk.absolutePath) ?: return null
    fun value(regex: String) = Regex(regex).find(output)?.groupValues?.get(1)
    return ApkInfo(value("package:\\s+name='([^']+)'"), value("versionName='([^']+)'"), value("versionCode='([^']+)'"))
}

/** The SHA-256 of [apk]'s signing certificate as apksigner prints it, or null. */
internal fun signerFingerprint(apk: File, out: (String) -> Unit): String? {
    val tool = findTool("apksigner") ?: return null
    // apksigner.bat through cmd splits an APKMirror name like "(213,240dpi)" at the comma, so run its jar.
    val jar = File(tool.parentFile, "lib/apksigner.jar")
    val command = when {
        tool.name.endsWith(".bat") && jar.isFile ->
            arrayOf(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-jar", jar.path, "verify", "--print-certs", apk.absolutePath)
        tool.name.endsWith(".bat") -> arrayOf("cmd", "/c", tool.path, "verify", "--print-certs", apk.absolutePath)
        else -> arrayOf(tool.path, "verify", "--print-certs", apk.absolutePath)
    }
    val (exit, output) = run(*command) ?: run {
        out("[WARN] apksigner couldn't run, so the signer line is skipped")
        return null
    }
    if (exit != 0) return null
    return Regex("certificate sha-256 digest:\\s+([0-9a-f]+)").find(output.lowercase())?.groupValues?.get(1)
}

/** The ABIs [apk] has native libraries for. */
internal fun abis(apk: File): Set<String> = try {
    ZipFile(apk).use { zip ->
        zip.entries().asSequence().map { it.name }.filter { it.startsWith("lib/") && it.endsWith(".so") }
            .mapNotNull { it.split('/').takeIf { parts -> parts.size >= 3 }?.get(1) }.toSortedSet()
    }
} catch (damaged: ZipException) {
    throw Unreadable("$apk: isn't a readable APK (${damaged.message})")
}

/** [apk]'s manifest as [xmlTreeDocument] reads aapt2's dump of it, or null without aapt2 or a manifest it can dump. */
internal fun manifestOf(apk: File): Document? {
    val aapt2 = findTool("aapt2") ?: return null
    val (exit, output) = run(aapt2.path, "dump", "xmltree", apk.absolutePath, "--file", "AndroidManifest.xml") ?: return null
    return if (exit == 0) xmlTreeDocument(output) else null
}

/**
 * aapt2's `dump xmltree` of a manifest as the DOM the patches read: elements by tag, attributes and elements of a
 * declared namespace as <prefix>:<name> (android:name, amazon:enable-feature), values as aapt2 prints them (strings
 * unquoted, references as @0x..., flags as 0x...). Null when the dump has no manifest element at its root.
 */
internal fun xmlTreeDocument(dump: String): Document? {
    val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
    val open = ArrayDeque<Pair<Int, Element>>()
    val prefixes = mutableMapOf("http://schemas.android.com/apk/res/android" to "android")
    val namespace = Regex("^\\s*N: ([\\w.-]+)=(\\S+)")
    val element = Regex("^(\\s*)E: (?:(\\w+://[^\\s\"=()]+):)?([\\w.-]+) \\(line=")
    val attribute = Regex("^\\s*A: (?:(\\w+://[^\\s\"=()]+):)?([\\w.-]+)(?:\\(0x[0-9a-f]+\\))?=(\"((?:[^\"\\\\]|\\\\.)*)\"|\\S+)")
    fun qualified(uri: String, name: String) = if (uri.isEmpty()) name else "${prefixes[uri] ?: uri.substringAfterLast('/')}:$name"
    for (line in dump.lines()) {
        namespace.find(line)?.let { prefixes[it.groupValues[2]] = it.groupValues[1] }
        val tag = element.find(line)
        if (tag != null) {
            val depth = tag.groupValues[1].length
            while (open.isNotEmpty() && open.last().first >= depth) open.removeLast()
            val created = document.createElement(qualified(tag.groupValues[2], tag.groupValues[3]))
            (open.lastOrNull()?.second ?: document).appendChild(created)
            open.addLast(depth to created)
            continue
        }
        val match = attribute.find(line) ?: continue
        val owner = open.lastOrNull()?.second ?: continue
        val value = if (match.groupValues[3].startsWith("\"")) match.groupValues[4].replace("\\\"", "\"") else match.groupValues[3]
        owner.setAttribute(qualified(match.groupValues[1], match.groupValues[2]), value)
    }
    return document.takeIf { it.documentElement?.tagName == "manifest" }
}

/** What [check] refuses with, as one line, or nothing when it passes. */
private fun refusal(check: () -> Unit): List<String> = try {
    check()
    emptyList()
} catch (refused: Exception) {
    listOf(refused.message?.lineSequence()?.firstOrNull() ?: refused.javaClass.simpleName)
}

private fun Method.code() = implementation?.instructions?.toList().orEmpty()

private fun MethodReference.parameters() = parameterTypes.map(CharSequence::toString)

/**
 * What Restore screens on re-signed builds finds before it edits: the signer lookup with its PackageInfo field and
 * signer list constructor, FBNS's package check and the Threads and Instagram link launchers, each by the shape its
 * fingerprint matches, then the patch's own checks on each. The id of the signer lookup goes in [found].
 */
internal fun restoreTrustProblems(classes: List<ClassDef>, classOf: (String) -> ClassDef?, found: MutableList<String>): List<String> {
    val problems = mutableListOf<String>()
    val methods = classes.asSequence().flatMap { it.methods }
    fun refs(method: Method) = method.code().mapNotNull { (it as? ReferenceInstruction)?.reference }
    val signer = methods.firstOrNull { method ->
        method.parameterTypes.isEmpty() && refs(method).let { refs ->
            refs.any { it is MethodReference && it.definingClass == "Landroid/content/pm/SigningInfo;" && it.name == "getApkContentsSigners" } &&
                refs.any { it is MethodReference && it.definingClass == "Landroid/content/pm/SigningInfo;" && it.name == "getSigningCertificateHistory" } &&
                refs.any { it is FieldReference && it.definingClass == "Landroid/content/pm/PackageInfo;" && it.name == "signatures" }
        }
    }
    if (signer == null) problems += "No method found matching the signer lookup pattern" else {
        found += signer.hookId()
        val infoFields = classOf(signer.definingClass)?.fields?.toList().orEmpty()
            .filter { it.type == "Landroid/content/pm/PackageInfo;" && !AccessFlags.STATIC.isSet(it.accessFlags) }
        if (infoFields.size != 1) problems += "Expected 1 PackageInfo instance field on ${signer.definingClass}, found ${infoFields.size}"
        if (classOf(signer.returnType)?.methods?.toList().orEmpty().none { it.name == "<init>" && it.parameters() == listOf("Ljava/util/List;", "Z", "Z") })
            problems += "${signer.returnType} has no (List, boolean, boolean) constructor"
    }
    // The fingerprint's filters match in order: the read, then the tag after it, then the hash failure.
    val checks = methods.filter { method ->
        method.returnType == "V" && method.implementation != null && refs(method).fold(0) { step, ref ->
            when {
                step == 0 && ref is FieldReference && ref.definingClass == "Landroid/content/pm/PackageInfo;" && ref.name == "signatures" -> 1
                step == 1 && ref is StringReference && ref.string == "PackageInfoUtil" -> 2
                step == 2 && ref is StringReference && ref.string == "Failed to create SHA-256 hash" -> 3
                else -> step
            }
        } == 3
    }.toList()
    if (checks.size != 1) problems += "expected one FBNS package check, found ${checks.size}"
    else problems += refusal { checks.single().fbnsSignersRead() }
    for ((app, pkg, tag) in listOf(Triple("Threads", "com.instagram.barcelona", "ThreadsLinkLauncher"),
        Triple("Instagram", "com.instagram.android", "InstagramLinkLauncher"))) {
        val launchers = methods.filter { method ->
            method.returnType == "V" && method.parameters() == listOf("Landroid/content/Context;", "Landroid/net/Uri;") &&
                refs(method).any { it is StringReference && it.string == tag }
        }.toList()
        if (launchers.size != 1) {
            problems += "expected one $app link launcher, found ${launchers.size}"
            continue
        }
        problems += refusal {
            launchers.single().requireLinkPackage(app, pkg, tag, classOf)
            MutableMethod(launchers.single()).linkLaunchSites(app)
        }
    }
    return problems
}

/**
 * What Material You theme finds by shape when it patches: one DarkColorScheme and one LightColorScheme token resolver,
 * one dark mode check called by FDSColors' (Context, ?, ?)I resolvers, FDSColors' int returns, and the constants and
 * calls routes 3 and 4 rewrite. The patch skips its FDS half when it can't find it, so this is where a build that
 * resolves only part of it fails. What it found goes in [targets], counts last, as verify_patch_heap.py reads them.
 */
internal fun materialYouProblems(classes: List<ClassDef>, targets: MutableList<String>): List<String> {
    val problems = mutableListOf<String>()
    val editable = TreeSet<String>()
    var surfaces = 0
    var colorCalls = 0
    val calls = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_STATIC_RANGE, Opcode.INVOKE_VIRTUAL_RANGE)
    for (cls in classes) for (method in cls.methods) for (instruction in method.code()) {
        if ((instruction.opcode == Opcode.CONST || instruction.opcode == Opcode.CONST_HIGH16) &&
            (instruction as? NarrowLiteralInstruction)?.narrowLiteral?.let { it in materialYouSurfaces } == true) {
            surfaces++
            editable += cls.type
        }
        if (instruction.opcode in calls && (instruction as? ReferenceInstruction)?.reference?.toString()?.let { it in materialYouColorCalls } == true) {
            colorCalls++
            editable += cls.type
        }
    }
    fun onlyOne(candidates: List<Method>, what: String): Method? = candidates.singleOrNull() ?: null.also {
        problems += "expected one $what, found ${candidates.size}" +
            if (candidates.isEmpty()) "" else ": " + candidates.joinToString(", ") { it.hookId() }
    }
    fun hookBeforeReturn(method: Method) {
        if (method.code().any { it.opcode == Opcode.RETURN }) targets += method.hookId() else problems += "${method.hookId()} has no return to hook"
    }
    val byType = classes.associateBy { it.type }
    for ((type, name) in listOf("Lcom/facebook/mig/scheme/schemes/DarkColorScheme;" to "DarkColorScheme",
        "Lcom/facebook/mig/scheme/schemes/LightColorScheme;" to "LightColorScheme")) {
        val scheme = byType[type]
        if (scheme == null) {
            problems += "no $type"
            continue
        }
        onlyOne(scheme.methods.filter(::isTokenColorMethod), "$name token resolver")?.let {
            hookBeforeReturn(it)
            editable += scheme.type
        }
    }
    // 584 dropped FDSColors' name, so the patch falls back to its shape.
    val shapes = classes.filter(::isFdsColorsShape)
    val fds = byType[FDS_COLORS] ?: shapes.singleOrNull()
    if (fds == null) problems += "no $FDS_COLORS, and ${shapes.size} classes shaped like it" else {
        val ints = fds.methods.filter { it.returnType == "I" && it.implementation != null }
        val intReturns = ints.sumOf { method -> method.code().count { it.opcode == Opcode.RETURN } }
        val resolvers = ints.filter { it.parameterTypes.size == 3 && it.parameterTypes[0] == "Landroid/content/Context;" }
        fun checksIn(method: Method) = method.code().filter { it.opcode == Opcode.INVOKE_STATIC }
            .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
            .filter { it.returnType == "Z" && it.parameters() == listOf("Landroid/content/Context;") }
        // Only static calls count, as in the patch, which reads the check from the first resolver.
        val checks = resolvers.flatMap(::checksIn).associateByTo(TreeMap<String, MethodReference>()) { it.toString() }
        when {
            resolvers.isEmpty() -> problems += "no FDSColors (Context, ?, ?)I resolver"
            checks.size != 1 -> problems += "expected one (Context)Z dark mode check in FDSColors' resolvers, found ${checks.size}" +
                if (checks.isEmpty()) "" else ": " + checks.keys.joinToString(", ")
            checksIn(resolvers.first()).isEmpty() -> problems += "${resolvers.first().hookId()}, where the patch looks, doesn't call ${checks.firstKey()}"
            else -> {
                val call = checks.firstEntry().value
                val candidates = byType[call.definingClass]?.methods?.toList().orEmpty().filter {
                    it.name == call.name && it.returnType == "Z" && it.parameters() == listOf("Landroid/content/Context;") && it.implementation != null
                }
                onlyOne(candidates, "dark mode check $call")?.let {
                    hookBeforeReturn(it)
                    editable += it.definingClass
                }
            }
        }
        if (intReturns == 0) problems += "FDSColors has no int return to hook" else {
            targets += "$intReturns FDSColors int returns"
            editable += fds.type
        }
    }
    if (surfaces == 0) problems += "no dark surface constants for route 3" else targets += "$surfaces dark surface constants"
    if (colorCalls == 0) problems += "no Color.parseColor or Context.getColor calls for route 4"
    else targets += "$colorCalls Color.parseColor and Context.getColor calls"
    targets += "${editable.size} Material You editable classes"
    return problems
}

/** A public static stand-in for one of the extension's methods, answering null, for the checks a stock APK has no extension for. */
private fun extensionStub(id: String): Method {
    val parameters = Regex("\\[*(?:L[^;]+;|[ZBSCIJFD])").findAll(id.substringAfter('(').substringBefore(')')).map { it.value }.toList()
    val code = listOf(ImmutableInstruction11n(Opcode.CONST_4, 0, 0), ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))
    return ImmutableMethod(id.substringBefore("->"), id.substringAfter("->").substringBefore('('),
        parameters.map { ImmutableMethodParameter(it, null, null) }, id.substringAfter(')'),
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
        ImmutableMethodImplementation(parameters.size + 1, code, null, null))
}

/** The extension's Settings class as the legacy drawer's preflight reads it, with its three methods as stand-ins. */
private val extensionStandIn: ClassDef by lazy {
    ImmutableClassDef(SETTINGS, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", null, null, null, null,
        listOf(LEGACY_SECTION, LEGACY_KEY_CACHE, LEGACY_DRAWER_ADD).map(::extensionStub))
}

/** LegacyDrawer.kt's prepareLegacyDrawer on Messenger's [refresh] and [add], against the extension's stand-ins. */
internal fun legacyDrawerProblems(refresh: Method, add: Method, classOf: (String) -> ClassDef?): List<String> =
    refusal { prepareLegacyDrawer(refresh, add, extensionStandIn, classOf) }

/** What Open settings from menu checks in Messenger before it edits: its five menu methods, then the legacy drawer. */
internal fun menuSettingsProblems(methods: List<Method>, classOf: (String) -> ClassDef?): List<String> {
    var refresh: Method? = null
    var add: Method? = null
    val shapes = refusal {
        add = methods.single { it.returnType == "Ljava/util/ArrayList;" }
        val bind = methods.single { it.returnType == "V" && it.parameterTypes.size == 2 }
        val drawer = methods.single { it.returnType == "V" && it.parameters() == listOf("Ljava/util/List;") }
        val click = methods.single { it.name == "onClick" }
        refresh = methods.single { it.returnType == "V" && it.parameterTypes.isEmpty() }
        add!!.validateMenuSettingsAdd()
        bind.validateMenuSettingsBind()
        drawer.validateMenuDrawerAdd()
        click.menuFolderCastIndex(add!!.menuFolderItemType())
    }
    return shapes.ifEmpty { legacyDrawerProblems(refresh!!, add!!, classOf) }
}

/** A release's builds for the RESULT line: "591.1.0.72.94 (version code 348119478 or ...)". */
private fun supported(builds: Collection<BuildRecord>): String = builds.groupBy { it.version }.toSortedMap()
    .entries.joinToString(" or ") { (version, records) -> "$version (version code ${records.joinToString(" or ") { it.code }})" }

/** How a patch's controls differ from the recorded build. */
private fun differences(expected: BuildRecord, found: BuildRecord, keys: List<String>): List<String> = buildList {
    for (key in keys) {
        val want = expected.hooks[key].orEmpty()
        val got = found.hooks[key].orEmpty()
        if (want != got) add("$key: expected ${want.size} hooks ${want.sorted()}, found ${got.size} ${got.sorted()}")
    }
    for ((name, controls) in FIELDS) {
        if (controls.none { it in keys }) continue
        if (expected.fields[name] != found.fields[name]) add("$name: expected ${expected.fields[name]}, found ${found.fields[name]}")
    }
}

/** Python 3 from PATH: the py launcher first on Windows, then python3 or python. */
private fun python(): List<String> {
    val windows = System.getProperty("os.name", "").lowercase().contains("win")
    for (name in if (windows) listOf("py", "python3", "python") else listOf("python3", "python")) {
        for (dir in System.getenv("PATH").orEmpty().split(File.pathSeparator).filter { it.isNotBlank() }) {
            val exe = try { Path.of(dir.trim(), if (windows) "$name.exe" else name) } catch (bad: InvalidPathException) { continue }
            // WindowsApps holds the Store's python stubs, which open the Store instead of running a script.
            if (!Files.isRegularFile(exe) || windows && exe.toString().lowercase().contains("\\windowsapps\\")) continue
            return if (name == "py") listOf(exe.toString(), "-3") else listOf(exe.toString())
        }
    }
    throw Unreadable("verify_compat_patch.py needs Python 3. Put the py launcher, python3 or python on PATH")
}

/**
 * Discovery isn't patch application: --save writes a record only after Desktop applied and rebuilt every default patch
 * of [bundle] on [apk] (scripts/verify_compat_patch.py). The bundle names the patches, so a new one needs no list here.
 */
internal fun verifyPatch(apk: File, apkHash: String, desktop: Path, bundle: Path, root: Path): Boolean {
    val aapt2 = findTool("aapt2") ?: throw Unreadable("Android Build Tools aapt2 is required to validate the rebuilt APK")
    val names = loadPatchesFromJar(setOf(bundle.toFile())).filter { it.default }.mapNotNull { it.name }.toSortedSet()
    val command = python() + listOf(root.resolve("scripts/verify_compat_patch.py").toString(), "--apk", apk.absolutePath,
        "--apk-sha256", apkHash, "--desktop", desktop.toAbsolutePath().toString(), "--bundle", bundle.toAbsolutePath().toString(),
        "--java", Path.of(System.getProperty("java.home"), "bin", "java").toString(), "--aapt2", aapt2.path) +
        names.flatMap { listOf("--enable", it) }
    return ProcessBuilder(command).inheritIO().start().waitFor() == 0
}

/** Where --save writes the record, and the Desktop and bundle that must patch the APK first. */
internal class SaveTo(val dir: Path, val desktop: Path?, val bundle: Path?)

/**
 * report <apk>: whether every patch can patch [apk], read through the patches' own finders and checks, against the
 * build's record in [root]/scripts/profiles or, for a build with none, that every control resolves. With [save] it
 * writes the record of a build every check passed and Desktop patched. Exit 0 compatible, 1 not, 2 unreadable.
 */
internal fun report(apk: File, root: Path, save: SaveTo?, out: (String) -> Unit, err: (String) -> Unit,
    verify: (File, String, Path, Path) -> Boolean = { file, hash, desktop, bundle -> verifyPatch(file, hash, desktop, bundle, root) },
    load: (File) -> List<ClassDef> = ::loadDex, controls: ControlWalk = ::findControls): Int {
    if (!apk.isFile) {
        err("File not found: $apk")
        return 2
    }
    val builds = records(root.resolve("scripts/profiles")).mapValuesTo(TreeMap<String, BuildRecord>()) { it.value.second }
    val info = apkInfo(apk)
    val abis = abis(apk)
    val signer = signerFingerprint(apk, out)
    out("Package:      ${info?.packageName ?: "(aapt2 unavailable)"}")
    out("Version:      ${info?.versionName ?: "(aapt2 unavailable)"} (${info?.versionCode ?: "(aapt2 unavailable)"})")
    out("ABI:          ${abis.ifEmpty { setOf("(none)") }.joinToString(", ")}")
    out("Signer:       ${signer ?: "(apksigner unavailable)"}")
    out("")

    var anyFail = false
    // Failed checks that aren't about the recorded profile; a new build with any of these isn't recorded.
    val blockers = mutableListOf<String>()
    if (info != null && info.packageName != PACKAGE) {
        out("[FAIL] Package name: expected $PACKAGE, got ${info.packageName}")
        blockers += "Package name"
        anyFail = true
    }
    val code = info?.versionCode
    val expected = code?.let { builds[it] }
    if (info != null && expected == null && save != null && code != null) {
        // --save is how a new build gets its record, so the missing one is what this run writes.
        out("[INFO] Version code: $code has no recorded build in scripts/profiles yet, so --save records it")
    } else if (info != null && expected == null) {
        out("[FAIL] Version code: " + (if (code == null) "aapt2 couldn't read it" else "$code has no recorded build in scripts/profiles"))
        anyFail = true
    } else if (expected != null && expected.version != info?.versionName) {
        out("[FAIL] Version name: expected ${expected.version}, got ${info?.versionName}")
        anyFail = true
    }
    val stockSigner = signer == FACEBOOK_SIGNER || signer == META_SIGNER
    if (signer != null && !stockSigner) out("[WARN] Signer: $signer is not the stock Facebook or Meta certificate")
    // A record pins the APK's hash, so it may only ever describe the stock file from Meta.
    if (save != null && !stockSigner) {
        out("[FAIL] Signer: ${if (signer == null) "apksigner couldn't read it" else "not stock"}, and --save records only an APK signed by Facebook or Meta")
        blockers += "Signer"
        anyFail = true
    }

    out("Loading DEX classes...")
    val classes = load(apk)
    out("Loaded ${classes.size} classes from ${apk.name}")
    out("")
    val byType = HashMap<String, ClassDef>(classes.size * 2).apply { classes.forEach { put(it.type, it) } }
    val classOf = { type: String -> byType[type] }
    val discovery = discover(classes, code, controls = controls)
    val found = BuildRecord().apply {
        version = info?.versionName.orEmpty()
        this.code = code.orEmpty()
        sha256 = sha256(apk)
        hooks.putAll(discovery.hooks)
        fields.putAll(discovery.fields)
        dexSites.putAll(discovery.dexSites)
    }
    val problems = unresolved(found, builds.values)
    out("Discovered ${found.hooks.values.sumOf { it.size }} hooks across ${CONTROL_KEYS.size} feature keys")
    out("")
    val manifest = manifestOf(apk)

    fun verdict(name: String, failures: List<String>, blocks: Boolean = true, passed: List<String> = emptyList()) {
        if (failures.isEmpty()) {
            out("[PASS] $name")
            passed.forEach { out("       $it") }
            return
        }
        out("[FAIL] $name")
        failures.forEach { out("       $it") }
        if (blocks) blockers += name
        anyFail = true
    }
    fun withManifest(check: (Document) -> Unit): List<String> =
        if (manifest == null) listOf("aapt2 couldn't read AndroidManifest.xml") else refusal { check(manifest) }

    verdict(PERMISSION_LOADS, buildList {
        when {
            expected == null -> problems.filter { PERMISSION_LOADS in it.controls }.forEach { add(it.detail) }
            found.dexSites.size != expected.dexSites.size -> add("expected ${expected.dexSites.size} permission loads, found ${found.dexSites.size}")
            found.dexSites != expected.dexSites -> add("permission instruction sites differ from the tested build")
        }
        // The patch renames the manifest's copy, so it gets one of its own.
        addAll(withManifest { (it.cloneNode(true) as Document).renameSharedPermissions() })
    })
    verdict("Settings on Root Mount installs", buildList {
        val factory = byType[FACTORY_TYPE]
        val activity = factory?.methods?.firstOrNull { it.hookId() == INSTANTIATE_ACTIVITY }
        val application = factory?.methods?.firstOrNull { it.hookId() == INSTANTIATE_APPLICATION }
        if (factory == null) add("no $APP_COMPONENT_FACTORY")
        else if (activity == null || application == null) add("$APP_COMPONENT_FACTORY has no instantiateActivity or instantiateApplication")
        else addAll(refusal { validateFactory(MutableMethod(activity), MutableMethod(application)) })
        addAll(withManifest { document ->
            val applications = document.getElementsByTagName("application")
            check(applications.length == 1) { "expected one application element, found ${applications.length}" }
            (applications.item(0) as Element).validateScreenHosts()
        })
    })
    val signerLookup = mutableListOf<String>()
    restoreTrustProblems(classes, classOf, signerLookup).let { failures ->
        verdict(if (failures.isEmpty()) "$RESTORE_TRUST (${signerLookup.single()})" else RESTORE_TRUST, failures)
    }
    val cloneSites = findCloneSites(classes)
    verdict(CLONE, buildList {
        if (expected != null) {
            val want = runCatching { expectedCloneSitesFor(code!!) }.getOrNull()
            if (want == null) add("CloneInstallPatch.kt has no clone sites for $code")
            else if (cloneSites != want) add("clone sites differ from CloneInstallPatch.kt's for $code: found ${cloneSites.sorted()}")
        } else if (cloneSites.isEmpty()) add("no clone sites")
    }, passed = cloneSites.sorted())
    val targets = mutableListOf<String>()
    verdict("Material You theme", materialYouProblems(classes, targets), passed = targets)
    // Use system emoji's chat list Like is optional: the switch applies without it, so a miss only warns.
    likeSnippetInit(classOf)?.let { out("[PASS] Use system emoji: chat list Like"); out("       $it") }
        ?: out("[WARN] Use system emoji: the chat list snippet changed, so a Like there can still show as a box until Messenger's emoji font loads")

    // Each patch's hooks: against the recorded build, or for a new build, that they resolve.
    val patches = profilePatches()
    for ((name, keys) in patches) {
        val failures = mutableListOf<String>()
        if ("bubble_mode" in keys) {
            if (manifest?.hasNativeBubbleActivity() != true) failures += "native bubble activity is not a direct enabled embedded/resizable activity"
            if ("nativeBubbleRoutes" !in found.fields) failures += "native notification/conversation/long-lived shortcut routes are missing"
        }
        if ("menu_settings" in keys) {
            val methods = found.hooks["menu_settings"].orEmpty().mapNotNull { id ->
                classOf(id.substringBefore("->"))?.methods?.firstOrNull { it.hookId() == id }
            }
            failures += menuSettingsProblems(methods, classOf)
        }
        if (failures.isNotEmpty()) blockers += name
        keys.forEach { key -> discovery.unproved[key]?.let { failures += "$key: validateHook refuses ${it.joinToString(", ")}" } }
        if (expected != null) failures += differences(expected, found, keys)
        else problems.filter { problem -> problem.controls.any { it in keys } }.forEach { failures += it.toString() }
        verdict(name, failures, blocks = false)
    }

    // Even re-recording a known build requires current patch application evidence.
    if (save != null && problems.isEmpty() && blockers.isEmpty()) {
        if (save.desktop == null || save.bundle == null || !verify(apk, found.sha256, save.desktop, save.bundle)) {
            out("PROFILE: not written. --save requires a successful Desktop run; supply <profiles dir> <desktop.jar> <bundle.mpp>.")
            StringBuilder().also { printKotlin(found, builds.values, root, it) }.lineSequence().toList().dropLast(1).forEach(out)
            return 1
        }
    }

    out("")
    val sameAsRecord = expected != null && expected.sameControls(found) && expected.dexSites == found.dexSites
    when {
        problems.isNotEmpty() -> {
            out("PROFILE: not written. These controls did not resolve:")
            problems.forEach { out("       $it") }
            anyFail = true
        }
        save == null && sameAsRecord -> out("PROFILE: matches scripts/profiles/${found.code}.txt" +
            if (expected!!.sha256 == found.sha256) "" else " (from a different APK file than the recorded one)")
        expected != null && !sameAsRecord -> {
            out("PROFILE: differs from scripts/profiles/${found.code}.txt; see the failures above.")
            anyFail = true
        }
        blockers.isNotEmpty() -> out("PROFILE: not written. Every control resolved, but these checks failed: ${blockers.joinToString(", ")}.")
        save == null -> out("PROFILE: every control resolved. Run again with --save to record this build.")
        found.code.isEmpty() -> {
            out("PROFILE: not written. aapt2 couldn't read the version code.")
            anyFail = true
        }
        !found.code.matches(Regex("\\d{1,10}")) -> {
            // The code names the record file, so only a plain number may reach the path.
            out("PROFILE: not written. The version code ${found.code} isn't a plain number.")
            anyFail = true
        }
        else -> {
            val record = save.dir.resolve("${found.code}.txt")
            if (Files.exists(record) && BuildRecord.read(record).lines() != found.lines()) {
                out("PROFILE: not written. $record records a different APK with this version code;")
                out("         delete it first to replace it.")
                anyFail = true
            } else {
                Files.createDirectories(save.dir)
                record.writeText(found.text())
                out("PROFILE: wrote $record")
                out("")
                StringBuilder().also { printKotlin(found, builds.values.filter { it.code != found.code }, root, it) }
                    .lineSequence().toList().dropLast(1).forEach(out)
            }
        }
    }
    out("")
    if (anyFail) {
        out("RESULT: FAIL - one or more patches are incompatible with this APK.")
        if (builds.isNotEmpty()) out("Use an unmodified Messenger ${supported(builds.values)}.")
        return 1
    }
    out("RESULT: PASS - all ${patches.size + 5} patches are compatible.")
    return 0
}
