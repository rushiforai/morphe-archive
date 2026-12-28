/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.util.zip.GZIPInputStream
import java.util.zip.ZipFile
import kotlin.system.measureTimeMillis

private const val BALATRO = "com.playstack.balatro.android"
private const val LIBRARY = "lib/arm64-v8a/libil2cpp.so"
private const val MANIFEST = "AndroidManifest.xml"
private const val MENU_TIMING = "change_context == 'game' and 1.2 or 0.05) -- Morphe: skip intro"
private const val GAME = "assets/game.lua"
private const val MAIN = "assets/main.lua"

private data class Case(
    val name: String,
    val dependencies: Int,
    val dex: Boolean = true,
    val manifest: Boolean = false,
    val native: Boolean = false,
    val enabled: Boolean = true,
)

private val cards = listOf(
    Case("Disable analytics and crash reports", 1, manifest = true),
    Case("Remove ads", 0),
)
private val tracking = Case("Disable analytics and tracking", 2, manifest = true)
private val catalog = mapOf(
    BALATRO to listOf(
        Case("In-game mods", 0, dex = false),
        Case("Offline sandbox", 2, manifest = true),
        Case("Pokermon (experimental)", 4, manifest = true, enabled = false),
        Case("Remove potential malicious code (AN1 or APKVision)", 1),
        Case("Skip intro animation", 0, dex = false),
    ),
    "com.gameduell.mobile.belote" to listOf(
        Case("Browse the tricks of the round", 2, native = true),
        Case("Claim rewards automatically", 2, native = true),
        tracking,
        Case("Keep the game connection in the background", 2, manifest = true),
        Case("MicroG-RE support", 2, manifest = true),
        Case("Remove full-screen ads", 2, native = true),
        Case("Rotate in both landscape directions", 1),
        Case("Show win rates at the table", 2, native = true),
        Case("Speed up the game", 2, native = true),
    ),
    "com.eryodsoft.android.cards.coinche.lite" to cards,
    "com.eryodsoft.android.cards.tarot.lite" to cards,
    "com.lemonde.androidapp" to listOf(
        Case("Add link to read full article under paywalls", 0),
        tracking,
        Case("Disable cookie notice", 0),
        Case("Remove ads", 1),
    ),
    "com.mg.android" to listOf(
        tracking,
        Case("Hide Go Premium promotions", 0),
        Case("Remove ads", 2, manifest = true),
        Case("Skip welcome pages", 0),
    ),
    "fr.doctolib.www" to listOf(
        Case("Allow Doctolib assistant", 1, manifest = true),
        Case("Disable AI features", 1),
        tracking,
        Case("Disable over-the-air updates", 0, dex = false, manifest = true),
        Case("Log network requests", 1, enabled = false),
        Case("Refuse cookies and consent", 0),
    ),
)

private val apps = mapOf(
    "an1" to BALATRO,
    "apkvision" to BALATRO,
    "belote" to "com.gameduell.mobile.belote",
    "coinche" to "com.eryodsoft.android.cards.coinche.lite",
    "tarot" to "com.eryodsoft.android.cards.tarot.lite",
    "monde" to "com.lemonde.androidapp",
    "weather" to "com.mg.android",
    "doctolib" to "fr.doctolib.www",
)

private fun checkBundle(bundle: File): Map<Pair<String, String>, Patch> {
    ZipFile(bundle).use { zip ->
        fun classes(path: String) = zip.getInputStream(requireNotNull(zip.getEntry(path)) { path }).use { stream ->
            DexBackedDexFile(null, java.nio.ByteBuffer.wrap(stream.readBytes())).classes.map { it.type }.toSet()
        }
        check(classes("classes.dex").any { it.startsWith("Lapp/smtgpm/patches/") })
        val extension = classes("extensions/extension.mpe")
        for (name in listOf(
            "belote/DisableTrackingPatch", "belote/KeepConnectionPatch", "belote/KeepConnectionService",
            "doctolib/AiSwitches", "doctolib/AvailabilityService", "doctolib/ConsentRefusal",
            "doctolib/NetworkHooks", "doctolib/ReactNativeStubs", "lemonde/ArchiveLink",
            "lemonde/FeedFilter", "shared/WebBlocker",
        )) {
            check("Lapp/smtgpm/extension/$name;" in extension) { "Missing extension $name" }
        }
        for (resource in listOf("belote/targets.txt", "balatro/last-hand.png")) {
            check((zip.getEntry(resource)?.size ?: 0) > 0) { "Missing $resource" }
        }
        GZIPInputStream(zip.getInputStream(zip.getEntry("balatro/pokermon.plan.gz"))).use {
            check(it.readNBytes(4).decodeToString() == "PKM1")
            it.copyTo(java.io.OutputStream.nullOutputStream()) // Validate the gzip trailer too.
        }
    }
    val index = mutableMapOf<Pair<String, String>, Patch>()
    val patches = loadPatchesFromJar(setOf(bundle))
    for (patch in patches) {
        val name = requireNotNull(patch.name)
        check(!patch.description.isNullOrBlank() && !patch.compatibility.isNullOrEmpty()) { name }
        for (target in patch.compatibility.orEmpty()) {
            val pkg = requireNotNull(target.packageName)
            check(index.put(pkg to name, patch) == null) { "Duplicate $pkg / $name" }
            val case = catalog[pkg]?.singleOrNull { it.name == name } ?: error("Untested patch: $pkg / $name")
            check(target.targets.any { !it.version.isNullOrBlank() && !it.isExperimental }) { "$name: no stable target" }
            check(patch.default == case.enabled && patch.dependencies.size == case.dependencies) {
                "$pkg / $name: unexpected defaults or dependencies"
            }
            if (name == "Allow Doctolib assistant") {
                val option = patch.options.values.single()
                check(option.key == "allowedCertificates" && option.required)
                check(option.default.toString().matches(Regex("[a-f0-9]{64}")))
            } else check(patch.options.values.isEmpty()) { "$name: unexpected options" }
        }
    }
    check(catalog.keys == apps.values.toSet())
    for ((pkg, cases) in catalog) {
        for (case in cases) check(pkg to case.name in index) { "Missing $pkg / ${case.name}" }
    }
    println("PASS compiled catalog: ${patches.size} patches, ${catalog.size} packages")
    return index
}

// Copy only the Lua files required for behavior checks into the disposable test directory.
private fun checkModScripts(apk: ZipFile, directory: File, pokermon: Boolean) {
    val root = if (pokermon) "morphe-poke/" else ""
    val scripts = mutableListOf("${root}game", "${root}card", "${root}functions/UI_definitions")
    scripts += "${root}functions/common_events"
    if (pokermon) scripts += listOf("Mods/Pokermon/config", "Mods/Pokermon/pokeui", "Mods/Pokermon/pokemon/pokejokers_01")
    for (script in scripts) {
        val target = directory.resolve(script.substringAfterLast('/') + ".lua")
        apk.getInputStream(requireNotNull(apk.getEntry("assets/$script.lua"))).use { input ->
            target.outputStream().use { input.copyTo(it) }
        }
    }
    val lua = System.getenv("LUA") ?: listOf("lua5.4", "lua5.3", "texlua", "lua").firstOrNull { name ->
        System.getenv("PATH").split(File.pathSeparator).any { File(it, name).canExecute() }
    } ?: error("Install Lua or set LUA to your interpreter")
    val process = ProcessBuilder(
        lua, "src/test/lua/balatro/apk.lua", directory.absolutePath, if (pokermon) "pokermon" else "base",
    ).inheritIO().start()
    check(process.waitFor() == 0) { "Patched Lua checks failed" }
}

private fun verifyOutput(input: File, output: File, cases: List<Case>) {
    ZipFile(input).use { before ->
        ZipFile(output).use { after ->
            val names = after.entries().asSequence().filterNot { it.isDirectory }.map { it.name }.toSet()
            val changes = names.filter { before.getEntry(it)?.crc != after.getEntry(it).crc }.toSet()
            check(MANIFEST in names && "classes.dex" in names)
            check(changes.isNotEmpty()) { "No changes" }
            check(names.none { "pokermon-cache/" in it || it.endsWith(".part") })
            fun text(path: String) = after.getInputStream(after.getEntry(path)).bufferedReader().use { it.readText() }
            val pokermon = cases.any { it.name == "Pokermon (experimental)" }
            if (pokermon || cases.any { it.name == "In-game mods" }) {
                checkModScripts(after, output.parentFile, pokermon)
            }
            if (!pokermon) {
                check("assets/Mods/Pokermon/Pokermon.json" !in changes) { "Unexpected Pokermon installation" }
            }
            for (case in cases) {
                if (case.dex) check(changes.any { it.startsWith("classes") && it.endsWith(".dex") }) { "No DEX changes" }
                if (case.manifest) check(MANIFEST in changes) { "Unchanged manifest" }
                if (case.native) check(LIBRARY in changes) { "Unchanged Unity library" }
                when (case.name) {
                    "Speed up the game" -> check("assets/aa/settings.json" in changes)
                    "Skip intro animation" -> check(MENU_TIMING in text(GAME))
                    "In-game mods" -> {
                        check("assets/morphe-last-hand.png" in changes)
                        check("G.UIDEF.morphe_mods" in text(MAIN))
                    }
                    "Offline sandbox" -> check("Morphe: no offline warning" in text(GAME))
                    "Remove potential malicious code (AN1 or APKVision)" -> {
                        val libs = setOf("love", "mpg123", "openal").map { "lib/arm64-v8a/lib$it.so" }
                        check(names.filter { it.endsWith(".so") }.toSet() == libs.toSet())
                        check("assets/AVConfig.json" !in names)
                    }
                    "Pokermon (experimental)" -> {
                        check("assets/Mods/Pokermon/Pokermon.json" in changes)
                        check("assets/Mods/Steamodded/version.lua" in changes)
                        check("assets/morphe-poke/main.lua" in changes)
                        check("morphe-pokermon.loading" in text(MAIN))
                        // The adapter always bypasses the splash. Only Skip intro changes menu timings.
                        val profile = text("assets/morphe-poke/game.lua")
                        check("if true then -- Morphe: skip intro" in profile)
                        check((MENU_TIMING in profile) == (MENU_TIMING in text(GAME)))
                    }
                }
            }
        }
    }
}

private fun exercise(input: File, pkg: String, patches: Set<Patch>, cases: List<Case>) {
    val temp = Files.createTempDirectory("patch-test").toFile()
    try {
        val output = temp.resolve("result.apk")
        Patcher(PatcherConfig(input, temp.resolve("work"), validate = true)).use { patcher ->
            val metadata = patcher.context.packageMetadata
            check(metadata.packageName == pkg) { "Expected $pkg, got ${metadata.packageName}" }
            for (patch in patches) {
                val target = patch.compatibility!!.single { it.packageName == pkg }
                check(target.targets.any { version ->
                    version.version != null && version.version == metadata.versionName &&
                        version.versionCodes?.values?.any { it.toString() == metadata.versionCode } != false
                }) { "Unsupported $pkg ${metadata.versionName} build ${metadata.versionCode}" }
            }
            patcher += patches
            val completed = mutableSetOf<Patch>()
            runBlocking {
                patcher().collect {
                    it.exception?.let { error -> throw error }
                    completed += it.patch
                }
            }
            check(completed.containsAll(patches)) { "Missing results: ${patches - completed}" }
            input.copyTo(output)
            patcher.get().applyTo(output)
        }
        verifyOutput(input, output, cases)
    } finally {
        temp.deleteRecursively()
    }
}

fun main(args: Array<String>) {
    val (bundle, filter, fixtures) = args
    java.util.logging.Logger.getLogger("").level = java.util.logging.Level.WARNING
    val index = checkBundle(File(bundle))
    val failures = mutableListOf<String>()
    var count = 0
    for ((app, pkg) in apps) {
        val selected = catalog.getValue(pkg).filter {
            filter.isBlank() || filter == app || filter == it.name || filter == "$app/${it.name}"
        }
        if (selected.isEmpty()) continue
        val groups = selected.map { listOf(it) }.toMutableList()
        if (fixtures.isNotEmpty() && selected.size > 1) {
            if (selected.any { !it.enabled }) groups += selected.filter { it.enabled }
            groups += selected
        }
        for (group in groups) {
            val label = "$app/" + when {
                group.size == 1 -> group.single().name
                group.size < selected.size -> "defaults"
                else -> "combined"
            }
            count++
            if (fixtures.isEmpty()) {
                println("PASS catalog $label")
                continue
            }
            try {
                val elapsed = measureTimeMillis {
                    val patches = group.map { index.getValue(pkg to it.name) }.toSet()
                    exercise(File(fixtures, "$app.apk"), pkg, patches, group)
                }
                println("PASS $label (${elapsed}ms)")
            } catch (e: Exception) {
                System.err.println("FAIL $label: $e")
                e.printStackTrace()
                failures += label
            }
        }
    }
    check(count > 0) { "No patches match '$filter'" }
    check(failures.isEmpty()) { "Failed: $failures" }
    if (fixtures.isNotEmpty()) println("PASS $count APK checks")
}
