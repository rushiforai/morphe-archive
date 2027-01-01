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
import app.smtgpm.patches.belote.shared.il2cpp.Arm64
import app.smtgpm.patches.belote.shared.il2cpp.Il2Cpp
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.util.zip.GZIPInputStream
import java.util.zip.ZipFile
import kotlin.system.measureTimeMillis

private const val BALATRO = "com.playstack.balatro.android"
private const val PLAY_SUFFIX = " (Play Store)"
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
    "com.gampark.belote" to listOf(
        Case("Disable rewarded videos", 0, dex = false, native = true, enabled = false),
        Case("Hide purchase promotions", 0, dex = false, native = true),
        Case("Skip first-run tutorial", 0, dex = false, native = true),
        Case("Speed up reward animations", 0, dex = false, native = true),
        Case("Rotate in both landscape directions", 0),
        Case("Keep the game connection in the background", 1, manifest = true),
        Case("MicroG support", 1, manifest = true, enabled = false),
        Case("Claim daily login automatically", 0, dex = false, native = true),
        Case("Claim completed quests automatically", 0, dex = false, native = true),
        Case("Remove full-screen ads", 0, dex = false, native = true),
        Case("Disable analytics and tracking", 1, dex = false, manifest = true, native = true),
    ),
    BALATRO to listOf(
        Case("In-game mods$PLAY_SUFFIX", 0, dex = false, enabled = false),
        Case("Skip intro animation$PLAY_SUFFIX", 0, dex = false, enabled = false),
        Case("Pokermon$PLAY_SUFFIX", 1, dex = false, enabled = false),
        Case("In-game mods", 0, dex = false),
        Case("Offline sandbox", 2, manifest = true),
        Case("Pokermon", 4, manifest = true, enabled = false),
        Case("Remove potential malicious code (AN1 or APKVision)", 1),
        Case("Skip intro animation", 0, dex = false),
    ),
    "com.gameduell.mobile.belote" to listOf(
        Case("Browse the tricks of the round", 2, native = true),
        Case("Claim rewards automatically", 2, native = true),
        tracking,
        Case("Keep the game connection in the background", 2, manifest = true),
        Case("MicroG support", 2, manifest = true),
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
    "exoty" to "com.gampark.belote",
    "playstore" to BALATRO,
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
            if (pkg == BALATRO && name.endsWith(PLAY_SUFFIX)) {
                val play = target.targets.single()
                check(play.isExperimental && play.version == "1.8" && play.versionCodes?.values?.single() == 47)
            } else {
                check(target.targets.any { !it.version.isNullOrBlank() && !it.isExperimental }) { "$name: no stable target" }
            }
            check(patch.default == case.enabled && patch.dependencies.size == case.dependencies) {
                "$pkg / $name: unexpected defaults or dependencies"
            }
            if (name == "Allow Doctolib assistant") {
                val option = patch.options.values.single()
                check(option.key == "allowedCertificates" && option.required)
                check(option.default.toString().matches(Regex("[a-f0-9]{64}")))
            } else if (name == "MicroG support") {
                val option = patch.options.values.single()
                check(option.key == "microGProvider" && option.required && option.default == "app.morphe")
                check(option.values?.values?.toSet() == setOf("app.morphe", "app.revanced"))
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

/** Verify the emitted ARM64 paths independently of the patcher's edit list. */
private fun verifyExotyBranches(apk: ZipFile, cases: List<Case>) {
    fun bytes(path: String) = apk.getInputStream(apk.getEntry(path)).use { it.readBytes() }
    val game = Il2Cpp(bytes(LIBRARY), bytes("assets/bin/Data/Managed/Metadata/global-metadata.dat"))
    fun branch(pc: Long, target: Long) = game.elf.word(pc) == Arm64.encodeB(pc, target)
    if (cases.any { it.name == "Hide purchase promotions" }) {
        val postGame = "GameLogic.Popup.PostGamePopupController"
        for (args in 1..2) check(game.elf.word(game.method(postGame, "OnShowPopup", args)) == 0xd65f03c0.toInt())
        for (widget in listOf("PromotionWidget", "StarterPackWidget", "SpecialPromotionWidget",
            "ProgressivePromotionWidget", "MiniProgressivePromotionWidget", "PiggyBankWidget")) {
            val type = "GameLogic.View.$widget"
            val refresh = if (widget == "PiggyBankWidget") "UpdateData" else "CheckPromotion"
            check(branch(game.method(type, refresh, 0), game.method(type, "Hide", 0)))
        }
    }
    if (cases.any { it.name == "Skip first-run tutorial" }) {
        val type = "GameLogic.Tutorial.TutorialController"
        val skip = game.method(type, "SkipTutorial", 0)
        val stub = game.method(type, "get_IsEligible", 0) + 8
        check(game.code(game.method(type, ".ctor", 0)).count { branch(it.first, stub) } == 1)
        check(game.elf.q(stub) == game.elf.q(skip))
        check(branch(stub + 8, game.method("UnityGameDK.Runtime.GameDKController", ".ctor", 0)))
    }
    if (cases.any { it.name == "Claim daily login automatically" }) {
        val manager = "Com.Exoty.WebService.DailyLogin.DailyLoginManager"
        val stub = game.method(manager, "TrackReceiveReward", 0) + 4
        check(game.code(game.method(manager, "OnLoad", 1)).count { branch(it.first, stub) } == 1)
        for (pc in listOf(stub + 4, stub + 12)) {
            check(Arm64.conditionalTarget(game.elf.word(pc), pc) == stub + 20)
        }
        check(branch(stub + 16, game.method(manager, "Receive", 0)))
        check(branch(stub + 20, game.method(manager, "PushDefaultNotification", 0)))
    }
    if (cases.any { it.name == "Claim completed quests automatically" }) {
        val manager = "Com.Exoty.WebService.Quest.QuestManager"
        val stub = game.method("GameLogic.Quest.QuestController", "TrackClaimQuest", 2) + 4
        val loop = game.code(game.method(manager, "CheckQuestComplete", 1))
        val site = loop.single { branch(it.first, stub) }.first
        check(Arm64.blTarget(game.elf.word(site - 4), site - 4) == game.method(manager, "OnComplete", 1))
        check(Arm64.blTarget(game.elf.word(stub + 12), stub + 12) == game.method(manager, "ClaimReward", 1))
        check(loop.any { it.first < site && branch(stub + 16, it.first) })
    }
}

private fun verifyOutput(input: File, output: File, cases: List<Case>, pkg: String) {
    ZipFile(input).use { before ->
        ZipFile(output).use { after ->
            if (pkg == "com.gampark.belote" && cases.any { it.native }) verifyExotyBranches(after, cases)
            val names = after.entries().asSequence().filterNot { it.isDirectory }.map { it.name }.toSet()
            val changes = names.filter { before.getEntry(it)?.crc != after.getEntry(it).crc }.toSet()
            check(MANIFEST in names && "classes.dex" in names)
            check(changes.isNotEmpty()) { "No changes" }
            check(names.none { "pokermon-cache/" in it || it.endsWith(".part") })
            fun text(path: String) = after.getInputStream(after.getEntry(path)).bufferedReader().use { it.readText() }
            val playStore = pkg == BALATRO && cases.any { it.name.endsWith(PLAY_SUFFIX) }
            if (playStore) {
                val protected = before.entries().asSequence().map { it.name }
                    .filter { it.endsWith(".dex") || it.endsWith(".so") || it == MANIFEST }.toSet()
                check(protected.all { it in names && it !in changes }) { "Play Store code or manifest changed" }
                check(changes.none { it.endsWith(".dex") || it.endsWith(".so") })
                check("Morphe: no offline warning" !in text(GAME))
            }
            val pokermon = cases.any { it.name.removeSuffix(PLAY_SUFFIX) == "Pokermon" }
            if (pokermon || cases.any { it.name.removeSuffix(PLAY_SUFFIX) == "In-game mods" }) {
                checkModScripts(after, output.parentFile, pokermon)
            }
            if (!pokermon) {
                check("assets/Mods/Pokermon/Pokermon.json" !in changes) { "Unexpected Pokermon installation" }
            }
            for (case in cases) {
                if (case.dex) check(changes.any { it.startsWith("classes") && it.endsWith(".dex") }) { "No DEX changes" }
                if (case.manifest) check(MANIFEST in changes) { "Unchanged manifest" }
                if (case.native) check(LIBRARY in changes) { "Unchanged Unity library" }
                when (case.name.removeSuffix(PLAY_SUFFIX)) {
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
                    "Pokermon" -> {
                        check("assets/Mods/Pokermon/Pokermon.json" in changes)
                        check("assets/Mods/Steamodded/version.lua" in changes)
                        check("assets/morphe-poke/main.lua" in changes)
                        check("morphe-pokermon.loading" in text(MAIN))
                        // The adapter always bypasses the splash. Only Skip intro changes menu timings.
                        val profile = text("assets/morphe-poke/game.lua")
                        if (playStore) {
                            check("Morphe: no offline warning" !in profile)
                            check("morphe-save:reload-mods" !in text(MAIN))
                        }
                        check("if true then -- Morphe: skip intro" in profile)
                        check((MENU_TIMING in profile) == (MENU_TIMING in text(GAME)))
                    }
                }
            }
        }
    }
}

private fun verifyMicroG(output: File, vendor: String) {
    ZipFile(output).use { apk ->
        val manifest = apk.getInputStream(apk.getEntry(MANIFEST)).use { it.readBytes() }
        fun contains(value: String) = listOf(Charsets.UTF_8, Charsets.UTF_16LE).any { value in manifest.toString(it) }
        val gms = "$vendor.android.gms"
        check(contains("$gms.SPOOFED_PACKAGE_NAME") && contains("$gms.SPOOFED_PACKAGE_SIGNATURE"))
        check(contains("app.revanced.MICROG_PACKAGE_NAME") == (vendor == "app.revanced"))
        val strings = apk.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*[.]dex")) }
            .flatMap { entry ->
                val bytes = apk.getInputStream(entry).use { it.readBytes() }
                DexBackedDexFile(null, java.nio.ByteBuffer.wrap(bytes)).stringReferences.asSequence().map { it.string }
            }.filter { it.startsWith("app.morphe") || it.startsWith("app.revanced") }.toSet()
        check(vendor in strings && gms in strings && strings.any { it.startsWith("$gms.") && it.endsWith(".START") })
        check(strings.none { it.endsWith(".android.gms") && it != gms })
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
                    if (pkg == "com.gampark.belote" && version.isExperimental && version.version == null) return@any true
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
        verifyOutput(input, output, cases, pkg)
        patches.singleOrNull { it.name == "MicroG support" }?.let {
            verifyMicroG(output, it.options["microGProvider"].value as String)
        }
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
            (pkg != BALATRO || it.name.endsWith(PLAY_SUFFIX) == (app == "playstore")) &&
                (filter.isBlank() || filter == app || filter == it.name || filter == "$app/${it.name}")
        }
        if (selected.isEmpty()) continue
        val groups = selected.map { listOf(it) }.toMutableList()
        if (fixtures.isNotEmpty() && selected.size > 1) {
            if (selected.any { it.enabled } && selected.any { !it.enabled }) groups += selected.filter { it.enabled }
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
                    val input = File(fixtures, "$app.apk")
                    exercise(input, pkg, patches, group)
                    if (group.singleOrNull()?.name == "MicroG support") {
                        val options = patches.single().options
                        check(options["microGProvider"].value == "app.morphe")
                        try {
                            options["microGProvider"] = "app.revanced"
                            exercise(input, pkg, patches, group)
                        } finally {
                            options["microGProvider"] = "app.morphe"
                        }
                    }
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
