package app.hushmessenger.tools

import app.hushmessenger.patches.coexist.permissionLoads
import app.hushmessenger.patches.controls.BASE_PROFILE
import app.hushmessenger.patches.controls.COMMUNITY_INBOX
import app.hushmessenger.patches.controls.CommunityInboxContract
import app.hushmessenger.patches.controls.ControlProfile
import app.hushmessenger.patches.controls.HIDDEN_CHAT_LIST
import app.hushmessenger.patches.controls.HIDDEN_CHAT_ROW
import app.hushmessenger.patches.controls.INBOX_REFRESH_HOOK
import app.hushmessenger.patches.controls.PIN_LIST
import app.hushmessenger.patches.controls.activeProfile
import app.hushmessenger.patches.controls.controlHooks
import app.hushmessenger.patches.controls.controlProfileFor
import app.hushmessenger.patches.controls.emojiFontHolder
import app.hushmessenger.patches.controls.findCommunityInbox
import app.hushmessenger.patches.controls.findControls
import app.hushmessenger.patches.controls.findNativeBubbleRoutes
import app.hushmessenger.patches.controls.hiddenChatNames
import app.hushmessenger.patches.controls.hiddenRowBuilder
import app.hushmessenger.patches.controls.hookId
import app.hushmessenger.patches.controls.pluginGates
import app.hushmessenger.patches.controls.resetDiscovery
import app.hushmessenger.patches.controls.resolveInboxRefresh
import app.hushmessenger.patches.controls.validateHook
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.TreeMap
import java.util.TreeSet
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readLines
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.system.exitProcess

/**
 * A build's record, scripts/profiles/<version code>.txt: its version, SHA-256, hooks, the other values ControlProfile
 * pins, and the permission loads, one value per line ("hook <control> <method>", "<field> <value>", "dexSite <site>
 * <name>"). The Python scripts read their version and checksum tables from the same files.
 */
internal class BuildRecord {
    var version = ""
    var code = ""
    var sha256 = ""
    val hooks = TreeMap<String, Set<String>>()
    val fields = mutableMapOf<String, String>()
    val dexSites = TreeMap<String, String>()

    fun sameControls(other: BuildRecord) = hooks == other.hooks && fields == other.fields

    fun lines(): List<String> = buildList {
        add("# Messenger $version ($code), written by CompatTool. Record the APK again instead of editing this.")
        add("version $version")
        add("code $code")
        add("sha256 $sha256")
        hooks.forEach { (key, ids) -> ids.sorted().forEach { add("hook $key $it") } }
        for (name in FIELDS.keys) fields[name]?.let { add("$name $it") }
        dexSites.forEach { (site, name) -> add("dexSite $site $name") }
    }

    fun text() = lines().joinToString("\n") + "\n"

    companion object {
        fun read(file: Path): BuildRecord = BuildRecord().apply {
            for (line in file.readLines()) {
                if (line.isBlank() || line.startsWith("#")) continue
                val parts = line.split(" ", limit = 3)
                val needs = if (parts[0] == "hook" || parts[0] == "dexSite") 3 else 2
                if (parts.size < needs) throw Unreadable("$file: malformed line $line")
                when (parts[0]) {
                    "version" -> version = parts[1]
                    "code" -> code = parts[1]
                    "sha256" -> sha256 = parts[1]
                    "hook" -> hooks[parts[1]] = hooks[parts[1]].orEmpty().toSortedSet() + parts[2]
                    "dexSite" -> dexSites[parts[1]] = parts[2]
                    else -> {
                        if (parts[0] !in FIELDS) throw Unreadable("$file: unknown line $line")
                        fields[parts[0]] = line.substring(parts[0].length + 1)
                    }
                }
            }
        }
    }
}

/** A damaged APK or record. That isn't an incompatible build, so the tool names the file and exits 2. */
internal class Unreadable(message: String) : IOException(message)

/** A value that didn't resolve: what it is, the controls that need it, and why. */
internal data class Problem(val label: String, val controls: Set<String>, val detail: String) {
    override fun toString() = "$label: $detail"
}

/**
 * ControlProfile's values besides the hooks, in constructor order, and the controls whose validators pin each one.
 * The @ suggestion hook checks its sections' disabled marker against the plugin gates' sentinel.
 */
internal val FIELDS: Map<String, Set<String>> by lazy {
    linkedMapOf(
        "pluginSentinel" to pluginGates.keys + "ai_mentions",
        "preferenceGetter" to setOf("browser", "people_jewel"),
        "peopleKey" to setOf("people_jewel"),
        "peopleFlagCheck" to setOf("people_jewel"),
        "subtabsSupplier" to setOf("subtabs"),
        "browserPreferenceKey" to setOf("browser"),
        "browserPreferenceIndex" to setOf("browser"),
        "bubbleCapabilityGetter" to setOf("bubble_mode"),
        "bubbleRolloutGetter" to setOf("bubble_mode"),
        "nativeBubbleRoutes" to setOf("bubbles", "bubble_mode"),
        "nativeCommunityInbox" to setOf(COMMUNITY_INBOX),
    )
}
private val NUMBER_FIELDS = setOf("browserPreferenceIndex")
internal const val PERMISSION_LOADS = "Install beside Meta apps"

/**
 * Controls whose hook count follows how Redex inlined one flag read, so it differs between releases and between
 * builds of one release. A new release needs only one hook or more for them. 591 reads the redrawn icon set's flag in
 * 14 methods on four of its mappings and 15 on the other two (#386).
 */
private val RELEASE_HOOK_COUNTS = setOf("chat_preview", "emoji_drawer", "font_roboto", "inbox_search_bar", "keep_old_icons", "pinned_chats")

/** The Kotlin constant InstallBesideMetaAppsPatch.kt writes each shared name as. */
private val DEX_NAME_CONSTANTS = mapOf(
    "com.facebook.permission.prod.FB_APP_COMMUNICATION" to "APP_COMMUNICATION",
    "com.facebook.receiver.permission.ACCESS" to "RECEIVER_ACCESS",
    "com.facebook.permission.%s.FB_APP_COMMUNICATION" to "APP_COMMUNICATION_FORMAT",
)

/** Every hook a profile records or a control patch declares, sorted. */
internal val CONTROL_KEYS: Set<String> by lazy { (BASE_PROFILE.hooks.keys + controlHooks.values.flatten()).toSortedSet() }

/**
 * The hooks controlPatch proves with validateHook before its first edit. The others (anonymous stories, menu settings,
 * text style, the community inbox and the rest) prove theirs on their own path when they patch.
 */
private val PROVED_BY_VALIDATE_HOOK: Set<String> by lazy { controlHooks.filterKeys { it != COMMUNITY_INBOX }.values.flatten().toSet() }

/** What a stock APK's classes give the patches: hooks they find and prove, the pinned values, the permission loads. */
internal class Discovery(
    val hooks: Map<String, Set<String>>,
    val fields: Map<String, String>,
    val dexSites: Map<String, String>,
    /** Controls whose found methods failed validateHook, with the methods. Those record no hook. */
    val unproved: Map<String, Set<String>>,
)

/** What the patch proves about [hook]'s [method] before its first edit: validateHook, then what controlPatch resolves first. */
internal fun proves(hook: String, method: Method, classOf: (String) -> ClassDef?): Boolean = runCatching {
    // validateHook edits nothing, so a wrapper of a plain dexlib2 method reads the same.
    (method as? MutableMethod ?: MutableMethod(method)).validateHook(hook)
    when (hook) {
        INBOX_REFRESH_HOOK, PIN_LIST -> resolveInboxRefresh(method, classOf)
        HIDDEN_CHAT_LIST -> { resolveInboxRefresh(method, classOf); checkNotNull(hiddenChatNames(classOf)) }
        HIDDEN_CHAT_ROW -> checkNotNull(method.hiddenRowBuilder(classOf))
        "emoji_typeface" -> method.emojiFontHolder(classOf)
    }
}.isSuccess

/**
 * The hooks (and with [withFields] the pinned values and permission loads) the patches' own finders and validateHook
 * resolve in [classes] for the build [code], the way the patch resolves them: the build's profile is active while the
 * finders run. Discovery's run state is cleared before and after, so builds can follow each other in one JVM. The
 * native tests hand in [controls] to reuse a build's walk of findControls.
 */
internal fun discover(classes: List<ClassDef>, code: String?, withFields: Boolean = true, controls: ControlWalk = ::findControls): Discovery {
    resetDiscovery()
    try {
        activeProfile = controlProfileFor(code)
        val community = findCommunityInbox(classes)
        val found = controls(classes, community)
        val byType = HashMap<String, ClassDef>(classes.size * 2).apply { classes.forEach { put(it.type, it) } }
        val classOf = { type: String -> byType[type] }
        val hooks = TreeMap<String, Set<String>>()
        val unproved = TreeMap<String, Set<String>>()
        for ((key, methods) in found) {
            if (methods.isEmpty()) continue
            val ids = methods.map { it.hookId() }.toSortedSet()
            if (key in PROVED_BY_VALIDATE_HOOK && !methods.all { proves(key, it, classOf) }) unproved[key] = ids else hooks[key] = ids
        }
        if (!withFields) return Discovery(hooks, emptyMap(), emptyMap(), unproved)
        val fields = discoverFields(classes, found, hooks, community?.identity, classOf)
        return Discovery(hooks, fields, permissionLoads(classes).toSortedMap(), unproved)
    } finally {
        resetDiscovery()
    }
}

/**
 * The hooks of [key] the patches' finder resolves in [classes] and validateHook takes, as CompatTool records them:
 * empty when the finder finds none or validateHook refuses any. The patch tests use it on their own fixtures.
 */
internal fun recordableHooks(classes: List<ClassDef>, key: String): Set<String> {
    val byType = classes.associateBy { it.type }
    val methods = findControls(classes)[key].orEmpty()
    if (methods.isEmpty() || key in PROVED_BY_VALIDATE_HOOK && !methods.all { proves(key, it, byType::get) }) return emptySet()
    return methods.map { it.hookId() }.toSortedSet()
}

private fun Method.code() = implementation?.instructions?.toList().orEmpty()

private fun Method.refsOf(vararg opcodes: Opcode): List<String> =
    code().filter { it.opcode in opcodes }.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }

/**
 * The values each build's profile pins besides its hooks. Each is read off the hook methods as candidates, and a value
 * counts only when it is the one candidate the patch's own validateHook accepts on every method of its controls, with
 * a profile that holds the found hooks and that value active.
 */
private fun discoverFields(
    classes: List<ClassDef>,
    found: Map<String, List<Method>>,
    hooks: Map<String, Set<String>>,
    communityIdentity: String?,
    classOf: (String) -> ClassDef?,
): Map<String, String> {
    val fields = mutableMapOf<String, String>()
    fun accepted(keys: Collection<String>, values: Map<String, String>): Boolean {
        val methods = keys.flatMap { key -> found[key].orEmpty().map { key to it } }
        if (methods.isEmpty()) return false
        activeProfile = profileOf(hooks, fields + values)
        return methods.all { (key, method) -> proves(key, method, classOf) }
    }
    fun <T> onlyOne(candidates: Iterable<T>, accepts: (T) -> Boolean): T? = candidates.distinct().filter(accepts).singleOrNull()

    val gates = pluginGates.keys.filter { found[it].orEmpty().isNotEmpty() }
    onlyOne(gates.flatMap { key -> found.getValue(key).flatMap { it.refsOf(Opcode.SGET_OBJECT) } }) { accepted(gates, mapOf("pluginSentinel" to it)) }
        ?.let { fields["pluginSentinel"] = it }
    found["browser"].orEmpty().singleOrNull()?.let { browser ->
        val code = browser.code()
        val reads = code.indices.filter { code[it].opcode == Opcode.SGET_OBJECT && it + 1 < code.size }.map { at ->
            mapOf("browserPreferenceIndex" to "$at", "browserPreferenceKey" to (code[at] as ReferenceInstruction).reference.toString(),
                "preferenceGetter" to ((code[at + 1] as? ReferenceInstruction)?.reference?.toString() ?: ""))
        }
        onlyOne(reads) { accepted(listOf("browser"), it) }?.let { fields.putAll(it) }
    }
    if ("preferenceGetter" in fields) found["people_jewel"].orEmpty().singleOrNull()?.let { jewel ->
        val pairs = jewel.refsOf(Opcode.SGET_OBJECT).flatMap { key ->
            jewel.refsOf(Opcode.INVOKE_STATIC).map { check -> mapOf("peopleKey" to key, "peopleFlagCheck" to check) }
        }
        onlyOne(pairs) { accepted(listOf("people_jewel"), it) }?.let { fields.putAll(it) }
    }
    found["subtabs"].orEmpty().singleOrNull()?.let { subtabs ->
        onlyOne(subtabs.refsOf(Opcode.IGET_OBJECT)) { accepted(listOf("subtabs"), mapOf("subtabsSupplier" to it)) }
            ?.let { fields["subtabsSupplier"] = it }
    }
    found["bubble_mode"].orEmpty().singleOrNull()?.let { mode ->
        val calls = mode.refsOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_STATIC, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_DIRECT)
        val pairs = calls.flatMap { capability -> calls.map { rollout -> mapOf("bubbleCapabilityGetter" to capability, "bubbleRolloutGetter" to rollout) } }
        onlyOne(pairs) { accepted(listOf("bubble_mode"), it) }?.let { fields.putAll(it) }
        findNativeBubbleRoutes(classes, mode.hookId())?.let { fields["nativeBubbleRoutes"] = it }
    }
    communityIdentity?.let { fields["nativeCommunityInbox"] = it }
    return fields
}

/** A profile with [hooks] and the pinned values in [fields], the ones missing left empty. */
private fun profileOf(hooks: Map<String, Set<String>>, fields: Map<String, String>) = ControlProfile(
    hooks = hooks,
    pluginSentinel = fields["pluginSentinel"].orEmpty(),
    preferenceGetter = fields["preferenceGetter"].orEmpty(),
    peopleKey = fields["peopleKey"].orEmpty(),
    peopleFlagCheck = fields["peopleFlagCheck"].orEmpty(),
    subtabsSupplier = fields["subtabsSupplier"].orEmpty(),
    browserPreferenceKey = fields["browserPreferenceKey"].orEmpty(),
    browserPreferenceIndex = fields["browserPreferenceIndex"]?.toIntOrNull() ?: -1,
    bubbleCapabilityGetter = fields["bubbleCapabilityGetter"].orEmpty(),
    bubbleRolloutGetter = fields["bubbleRolloutGetter"].orEmpty(),
    nativeBubbleRoutes = fields["nativeBubbleRoutes"].orEmpty(),
    nativeCommunityInbox = fields["nativeCommunityInbox"].orEmpty(),
)

/** findControls, or for the native tests a walk they share between builds' runs. */
internal typealias ControlWalk = (List<ClassDef>, CommunityInboxContract?) -> Map<String, List<Method>>

/** The root classes*.dex of [apk], the ones the patcher reads. */
internal fun loadDex(apk: File): List<ClassDef> = try {
    val container = DexFileFactory.loadDexContainer(apk, Opcodes.forApi(35))
    container.dexEntryNames.filter { it.matches(Regex("classes[0-9]*\\.dex")) }.flatMap { container.getEntry(it)!!.dexFile.classes }
} catch (damaged: Exception) {
    val why = damaged.message?.lineSequence()?.firstOrNull().orEmpty()
    throw Unreadable("$apk: can't read its dex files (${damaged.javaClass.simpleName}${if (why.isEmpty()) "" else ": $why"})")
}

internal fun sha256(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buffer = ByteArray(1 shl 16)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}

private const val KOTLIN_WIDTH = 120

internal fun kotlinString(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$") + "\""

/** The ControlProfile declaration for ControlProfiles.kt, wrapped like the hand-written ones. */
internal fun kotlinProfile(build: BuildRecord): String {
    val out = StringBuilder("internal val PROFILE_${build.code} = ControlProfile(\n    hooks = mapOf(\n")
    build.hooks.forEach { (key, ids) ->
        val quoted = ids.sorted().map(::kotlinString)
        val head = "        ${kotlinString(key)} to setOf("
        val line = head + quoted.joinToString(", ") + "),"
        if (quoted.size == 1 || line.length <= KOTLIN_WIDTH) {
            out.append(line).append('\n')
            return@forEach
        }
        out.append(head).append('\n')
        var row = StringBuilder("           ")
        for (id in quoted) {
            if (row.length > 11 && row.length + id.length + 2 > KOTLIN_WIDTH) {
                out.append(row).append('\n')
                row = StringBuilder("           ")
            }
            row.append(' ').append(id).append(',')
        }
        out.append(row).append("\n        ),\n")
    }
    out.append("    ),\n")
    for (name in FIELDS.keys) {
        val value = build.fields[name] ?: throw Unreadable("record ${build.code} has no $name")
        out.append("    ").append(name).append(" = ").append(if (name in NUMBER_FIELDS) value else kotlinString(value)).append(",\n")
    }
    return out.append(")\n").toString()
}

/** The permission load sites for InstallBesideMetaAppsPatch.kt. */
internal fun kotlinDexSites(build: BuildRecord): String {
    val out = StringBuilder("internal val expectedDexSites${build.code} = mapOf(\n")
    build.dexSites.forEach { (site, name) -> out.append("    ").append(kotlinString(site)).append(" to ").append(DEX_NAME_CONSTANTS[name]).append(",\n") }
    return out.append(")\n").toString()
}

/** Version code to record, for every record in [dir]. */
internal fun records(dir: Path): TreeMap<String, Pair<Path, BuildRecord>> {
    val builds = TreeMap<String, Pair<Path, BuildRecord>>()
    if (!Files.isDirectory(dir)) return builds
    for (file in dir.listDirectoryEntries("*.txt").sorted()) BuildRecord.read(file).let { builds[it.code] = file to it }
    return builds
}

/**
 * Why a discovered build can't be written. Every recorded build has the same number of hooks per control and the same
 * permission loads by name, so a new build must too. An empty list means every control resolved.
 */
internal fun unresolved(found: BuildRecord, recorded: Collection<BuildRecord>): List<Problem> {
    val problems = mutableListOf<Problem>()
    // Builds of one release share every other count. A new release is held to any recorded build's counts, except
    // where the count follows Redex's inlining of one flag read, which needs only one hook or more in any build.
    val shape = recorded.firstOrNull { it.version == found.version } ?: recorded.firstOrNull()
    for (key in CONTROL_KEYS) {
        val count = found.hooks[key].orEmpty().size
        val expected = if (shape == null) maxOf(count, 1) else shape.hooks[key].orEmpty().size
        if (key in RELEASE_HOOK_COUNTS && count >= 1) continue
        if (count != expected) problems += Problem(key, setOf(key), "expected $expected hooks, found $count")
    }
    for ((name, controls) in FIELDS) {
        if (name in found.fields) continue
        problems += Problem(if (controls.size > 2) "plugin gates" else controls.sorted().joinToString(", "), controls, "$name not found")
    }
    if (shape != null && found.dexSites.values.sorted() != shape.dexSites.values.sorted()) {
        problems += Problem(PERMISSION_LOADS, setOf(PERMISSION_LOADS),
            "expected ${shape.dexSites.size} permission loads, found ${found.dexSites.size}")
    }
    return problems
}

private const val PATCH_SOURCES = "patches/src/main/kotlin/app/hushmessenger/patches/"
private const val CONTROL_PROFILES = "controls/ControlProfiles.kt"

/** Whether the patch source [file] (under PATCH_SOURCES in [root]) matches [regex]; false when it can't be read. */
private fun patchSourceHas(root: Path, file: String, regex: String): Boolean =
    runCatching { Regex(regex).containsMatchIn(root.resolve(PATCH_SOURCES + file).readText()) }.getOrDefault(false)

/**
 * The Kotlin a new build needs, reusing a recorded build's profile or sites when they're identical. Only what the
 * patch sources don't already declare is printed, so a build listed for days doesn't read as a missing one.
 */
internal fun printKotlin(build: BuildRecord, others: Collection<BuildRecord>, root: Path, out: StringBuilder) {
    val sameControls = others.filter { it.sameControls(build) }.map { it.code }
    val sameSites = others.filter { it.dexSites == build.dexSites }.map { it.code }
    val code = "\\b" + Regex.escape(build.code) + "\\b"
    val listed = patchSourceHas(root, "MessengerTarget.kt", "(?s)val VERSIONS\\b.*?$code.*?val VERSION_CODES") &&
        patchSourceHas(root, "MessengerTarget.kt", "$code to SupportedAbi\\.")
    val controlsMapped = patchSourceHas(root, CONTROL_PROFILES, "$code to PROFILE_")
    val sitesMapped = patchSourceHas(root, "coexist/InstallBesideMetaAppsPatch.kt", "$code to expectedDexSites")
    if (listed && controlsMapped && sitesMapped) {
        out.append("// ${build.code} is already declared: MessengerTarget.kt lists it, and controlProfiles and expectedDexSitesByBuild map it. Nothing to add.\n")
        return
    }
    if (!listed) out.append("// MessengerTarget.kt: list ${build.code} under \"${build.version}\" in VERSIONS, with its ABI in ABIS.\n")
    if (!controlsMapped && sameControls.isEmpty()) {
        out.append("// ControlProfiles.kt: add this profile and map ${build.code} to it in controlProfiles.\n\n").append(kotlinProfile(build))
    } else if (!controlsMapped) {
        out.append("// ControlProfiles.kt: the controls match build ${sameControls.joinToString(", ")}. Map ${build.code} to the same profile in controlProfiles.\n")
    }
    if (!sitesMapped) out.append('\n')
    if (!sitesMapped && sameSites.isEmpty()) {
        out.append("// InstallBesideMetaAppsPatch.kt: add these sites and map ${build.code} to them in expectedDexSitesByBuild.\n\n").append(kotlinDexSites(build))
    } else if (!sitesMapped) {
        out.append("// InstallBesideMetaAppsPatch.kt: the permission loads match build ${sameSites.joinToString(", ")}. Map ${build.code} to the same sites in expectedDexSitesByBuild.\n")
    }
}

/** kotlin <record>: the Kotlin for a recorded build, or the controls that keep it from resolving. */
internal fun kotlinFor(record: Path, profiles: Path, root: Path, out: StringBuilder): Int {
    val build = BuildRecord.read(record)
    val others = records(profiles).values.map { it.second }.filter { it.code != build.code }
    val problems = unresolved(build, others)
    if (problems.isNotEmpty()) {
        out.append("No profile generated. These controls did not resolve:\n")
        for (problem in problems) out.append("       ").append(problem).append('\n')
        return 1
    }
    printKotlin(build, others, root, out)
    return 0
}

/** ControlProfiles.kt's PROFILE_<code> mapping: build code to the code its profile is named after. */
private fun profileFamilies(kotlin: String): TreeMap<String, String> =
    Regex("(?m)^\\s*(\\d+) to PROFILE_(\\d+),$").findAll(kotlin).associateTo(TreeMap()) { it.groupValues[1] to it.groupValues[2] }

/** [kotlin] with each PROFILE_<code> declaration replaced by [profiles]' text for that code, or null when one is missing. */
internal fun replaceProfiles(kotlin: String, profiles: Map<String, String>, err: (String) -> Unit): String? {
    var text = kotlin
    for ((profile, declaration) in profiles) {
        val head = "internal val PROFILE_$profile = ControlProfile(\n"
        val start = text.indexOf(head)
        val end = if (start < 0) -1 else text.indexOf("\n)\n", start)
        if (end < 0) {
            err("$CONTROL_PROFILES has no PROFILE_$profile declaration to replace")
            return null
        }
        text = text.substring(0, start) + declaration + text.substring(end + 3)
    }
    return text
}

/** The stock APKs in [dir] by SHA-256. */
internal fun apksByHash(dir: Path): Map<String, File> =
    dir.listDirectoryEntries("*.apk").sorted().associate { sha256(it.toFile()) to it.toFile() }

/**
 * record-control: [keys]' hooks in every recorded build, read from the stock APKs in [apks] (by SHA-256, matched to
 * each record's) through the patches' own finders and validateHook, and written into each record and each profile
 * in ControlProfiles.kt. A build that finds nothing, or a profile whose builds resolve to different methods, writes
 * nothing at all. Several controls share one search of each build.
 */
internal fun recordControl(keys: List<String>, apks: Map<String, File>, root: Path, out: (String) -> Unit, err: (String) -> Unit,
    search: (File, String) -> Discovery = { apk, code -> discover(loadDex(apk), code, withFields = false) }): Int {
    for (key in keys) if (key !in CONTROL_KEYS) {
        err("$key isn't a control. Name it in its controlPatch in MessengerControlsPatch.kt and give findControls its finder first.")
        return 2
    }
    val builds = records(root.resolve("scripts/profiles"))
    val missing = builds.values.filter { it.second.sha256 !in apks }.map { it.second.code }
    if (missing.isNotEmpty()) {
        err("No stock APK has the recorded SHA-256 of build ${missing.joinToString(", ")}")
        return 2
    }
    val source = root.resolve(PATCH_SOURCES + CONTROL_PROFILES)
    val original = source.readText()
    val crlf = "\r\n" in original
    val kotlin = original.replace("\r\n", "\n")
    val families = profileFamilies(kotlin)
    if (families.keys != builds.keys) {
        err("$CONTROL_PROFILES maps builds ${families.keys}, but scripts/profiles records ${builds.keys}")
        return 2
    }

    // Control, then build, then the hook ids found there.
    val found = TreeMap<String, TreeMap<String, Set<String>>>()
    for ((code, entry) in builds) {
        val discovery = search(apks.getValue(entry.second.sha256), code)
        for (key in keys) {
            val ids = discovery.hooks[key].orEmpty()
            val refused = discovery.unproved[key]?.let { " (found ${it.joinToString(", ")}, but validateHook refuses it)" }.orEmpty()
            out((if (keys.size > 1) "$key " else "") + "$code: " + (if (ids.isEmpty()) "nothing found$refused" else ids.joinToString(", ")))
            found.getOrPut(key) { TreeMap() }[code] = ids
        }
    }
    val problems = mutableListOf<String>()
    val profiles = families.values.toSortedSet()
    for (key in keys) {
        val byBuild = found.getValue(key)
        byBuild.forEach { (code, ids) -> if (ids.isEmpty()) problems += "$code has no $key hook" }
        for (profile in profiles) {
            val served = families.filterValues { it == profile }.keys.toList()
            if (served.map { byBuild[it] }.distinct().size > 1) {
                problems += "PROFILE_$profile serves ${served.joinToString(", ")}, which don't resolve to the same $key methods"
            }
        }
    }
    if (problems.isNotEmpty()) {
        out("")
        out("Nothing written:")
        for (problem in problems) out("       $problem")
        return 1
    }
    for ((code, entry) in builds) {
        val (file, build) = entry
        for (key in keys) build.hooks[key] = found.getValue(key).getValue(code)
        file.writeText(build.text())
    }
    val text = replaceProfiles(kotlin, profiles.associateWith { kotlinProfile(builds.getValue(it).second) }, err) ?: return 2
    source.writeText(if (crlf) text.replace("\n", "\r\n") else text)
    out("")
    out("Wrote ${keys.joinToString(", ")} into ${builds.size} records and ${profiles.size} profiles in $CONTROL_PROFILES.")
    return 0
}

/**
 * record: every recorded build again from its stock APK in [apks], hooks, pinned values and permission loads, through
 * the patches' own finders and validateHook. The records go to [outDir]/profiles and ControlProfiles.kt with every
 * PROFILE block rewritten to [outDir], so they can be compared with the committed ones; [only] limits it to those
 * codes. Exits 1 when a build differs from its record, a profile's builds disagree, or a block isn't in the source.
 */
internal fun recordProfiles(apks: Map<String, File>, outDir: Path, root: Path, only: Set<String>, out: (String) -> Unit, err: (String) -> Unit,
    search: (File, String) -> Discovery = { apk, code -> discover(loadDex(apk), code) }): Int {
    val builds = records(root.resolve("scripts/profiles")).filterKeys { only.isEmpty() || it in only }
    val missing = builds.values.filter { it.second.sha256 !in apks }.map { it.second.code }
    if (missing.isNotEmpty()) {
        err("No stock APK has the recorded SHA-256 of build ${missing.joinToString(", ")}")
        return 2
    }
    val profilesOut = outDir.resolve("profiles").also { Files.createDirectories(it) }
    var failed = false
    val written = TreeMap<String, BuildRecord>()
    for ((code, entry) in builds) {
        val recorded = entry.second
        val started = System.nanoTime()
        val discovery = search(apks.getValue(recorded.sha256), code)
        val build = BuildRecord().apply {
            version = recorded.version
            this.code = recorded.code
            sha256 = recorded.sha256
            hooks.putAll(discovery.hooks)
            fields.putAll(discovery.fields)
            dexSites.putAll(discovery.dexSites)
        }
        written[code] = build
        profilesOut.resolve("$code.txt").writeText(build.text())
        val seconds = (System.nanoTime() - started) / 1_000_000_000
        if (build.lines() == recorded.lines()) {
            out("$code: same as its record (${seconds}s)")
            continue
        }
        failed = true
        out("$code: differs from its record (${seconds}s)")
        (recorded.lines() - build.lines().toSet()).forEach { out("       recorded only: $it") }
        (build.lines() - recorded.lines().toSet()).forEach { out("       found only:    $it") }
        discovery.unproved.forEach { (key, ids) -> out("       validateHook refuses $key: ${ids.joinToString(", ")}") }
        unresolved(build, builds.values.map { it.second }.filter { it.code != code }).forEach { out("       $it") }
    }
    val kotlin = root.resolve(PATCH_SOURCES + CONTROL_PROFILES).readText().replace("\r\n", "\n")
    val families = profileFamilies(kotlin).filterKeys { it in written }
    for (profile in families.values.toSortedSet()) {
        val served = families.filterValues { it == profile }.keys
        val split = served.filter { !written.getValue(it).sameControls(written[profile] ?: written.getValue(served.first())) }
        if (split.isNotEmpty()) {
            failed = true
            out("PROFILE_$profile serves ${served.joinToString(", ")}, but ${split.joinToString(", ")} resolve to other controls")
        }
    }
    val declarations = families.values.toSortedSet().filter { it in written }.associateWith { kotlinProfile(written.getValue(it)) }
    val text = replaceProfiles(kotlin, declarations, err) ?: return 2
    outDir.resolve("ControlProfiles.kt").writeText(text)
    if (text != kotlin) {
        failed = true
        out("ControlProfiles.kt: the profiles written from the APKs differ from $CONTROL_PROFILES")
    } else out("ControlProfiles.kt: every profile written from the APKs is the one in $CONTROL_PROFILES")
    val sites = root.resolve(PATCH_SOURCES + "coexist/InstallBesideMetaAppsPatch.kt").readText().replace("\r\n", "\n")
    for ((code, build) in written) {
        val block = kotlinDexSites(build).substringAfter(" = mapOf(\n")
        if (block !in sites) {
            failed = true
            out("$code: its permission loads aren't one of InstallBesideMetaAppsPatch.kt's expectedDexSites maps")
        }
    }
    out("Wrote ${written.size} records and ControlProfiles.kt to $outDir.")
    return if (failed) 1 else 0
}

/**
 * Writes scripts/profiles and the profiles in ControlProfiles.kt from the stock APKs through the patches' own finders
 * and validateHook, and checks one APK against every patch (report). Run it through Gradle (`:patches:recordControl`,
 * `:patches:recordProfiles`, `:patches:profileKotlin`, `:patches:compatReport`), which passes the repository root.
 *
 *   record-control <control>[,<control>...] <stock APK dir> <repository root>
 *   record <stock APK dir> <output dir> <repository root> [<version code>...]
 *   kotlin <record.txt> <repository root>
 *   report <apk> <repository root> [--save <profiles dir> [<desktop.jar> <bundle.mpp>]]
 */
object CompatTool {
    /**
     * Runs one command, writing to [out] and [err], and returns its exit code: 0 done, 1 incompatible, 2 refused or unreadable.
     * The native tests hand report a [load] and a [controls] that reuse their cached builds and walks.
     */
    internal fun run(args: List<String>, out: (String) -> Unit, err: (String) -> Unit, load: (File) -> List<ClassDef> = ::loadDex,
        controls: ControlWalk = ::findControls): Int = try {
        when {
            args.size == 4 && args[0] == "record-control" ->
                recordControl(args[1].split(',').filter { it.isNotBlank() }, apksByHash(Path.of(args[2])), Path.of(args[3]), out, err)
            args.size >= 4 && args[0] == "record" ->
                recordProfiles(apksByHash(Path.of(args[1])), Path.of(args[2]), Path.of(args[3]), args.drop(4).toSet(), out, err)
            args.size == 3 && args[0] == "kotlin" -> {
                val text = StringBuilder()
                kotlinFor(Path.of(args[1]), Path.of(args[2]).resolve("scripts/profiles"), Path.of(args[2]), text).also {
                    text.lineSequence().toList().dropLast(1).forEach(out)
                }
            }
            args.size in setOf(3, 5, 7) && args[0] == "report" && (args.size == 3 || args[3] == "--save") ->
                report(File(args[1]), Path.of(args[2]), if (args.size == 3) null else
                    SaveTo(Path.of(args[4]), args.getOrNull(5)?.let(Path::of), args.getOrNull(6)?.let(Path::of)), out, err,
                    load = load, controls = controls)
            else -> {
                err("Usage: CompatTool record-control <control>[,<control>...] <stock APK dir> <repository root>")
                err("       CompatTool record <stock APK dir> <output dir> <repository root> [<version code>...]")
                err("       CompatTool kotlin <record.txt> <repository root>")
                err("       CompatTool report <apk> <repository root> [--save <profiles dir> [<desktop.jar> <bundle.mpp>]]")
                2
            }
        }
    } catch (unreadable: Unreadable) {
        err(unreadable.message.orEmpty())
        2
    }

    @JvmStatic fun main(args: Array<String>) {
        val exit = run(args.toList(), { println(it) }, { System.err.println(it) })
        System.out.flush()
        exitProcess(exit)
    }
}
