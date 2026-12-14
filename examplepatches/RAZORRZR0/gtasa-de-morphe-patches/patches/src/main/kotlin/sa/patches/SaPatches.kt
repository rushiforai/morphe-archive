package sa.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.booleanOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import gtade.patches.extractNativeLibsPatch
import gtade.patches.loadLibraryArg
import gtade.patches.refreshExtensionClasses

// Classic GTA: San Andreas 2.11 (not the Definitive Edition): its own engine in libGame.so, which exports ~22,000 C++
// symbols. The mods find the game's code by those names and by instruction patterns, never by address.
val GTASA_CLASSIC = Compatibility(
    name = "GTA: SA (classic)",
    packageName = "com.rockstargames.gtasa",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1B1B1B,
    targets = listOf(AppTarget(version = "2.11.311")),
)

private const val GAME_NATIVE = "Lcom/rockstargames/oswrapper/GameNative;"
private const val START_MODLOADER = "Lgtade/boot/Boot;->startModloader()V"

// Boot copies assets/gtade/files/ to Android/data/com.rockstargames.gtasa/files/, where the mod loader reads its mods.
private const val MODS = "assets/gtade/files/modloader"
private const val PERF_OVERLAY = "$MODS/PerfOverlay"
private const val PERF_BOOST = "$MODS/PerfBoost"
private const val PROJECT_PROPS = "$MODS/Project Props 4"

// gtade.boot.Boot.SET_BY_PATCH: on lines with it, a re-patch writes the patch's value over the user's.
private const val SET_BY_PATCH = "; set by the patch"

/** Bytes of a file bundled in this patches file under src/main/resources/sa/ (native/sa/build.sh). */
private fun bundled(name: String): ByteArray =
    object {}.javaClass.getResourceAsStream("/sa/$name")?.use { it.readBytes() }
        ?: throw PatchException("$name is missing from the patches file")

private fun isStartModloader(ins: BuilderInstruction): Boolean {
    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ins.opcode == Opcode.INVOKE_STATIC && "${ref.definingClass}->${ref.name}()V" == START_MODLOADER
}

private val modloaderLibrariesPatch = rawResourcePatch {
    execute {
        // Re-patching an installed patched game: drop the previous selection's files (see the DE amlLibraryPatch).
        delete("assets/gtade/")
        for (lib in String(bundled("modloader/libs.list"), Charsets.UTF_8).lines().filter { it.isNotBlank() })
            get("lib/arm64-v8a/$lib", false).writeBytes(bundled("modloader/$lib"))
    }
}

/** All files access: with it granted (Settings, Apps, the game), the mods live in GTASA/modloader/ in internal storage. */
private val allFilesAccessPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val name = "android.permission.MANAGE_EXTERNAL_STORAGE"
            val perms = doc.getElementsByTagName("uses-permission")
            if ((0 until perms.length).none { (perms.item(it) as org.w3c.dom.Element).getAttribute("android:name") == name })
                manifest.insertBefore(doc.createElement("uses-permission").apply { setAttribute("android:name", name) }, manifest.firstChild)
        }
    }
}

@Suppress("unused")
val modloaderPatch = bytecodePatch(
    name = "Mod Loader",
    description = "Loads mods from folders in GTASA/modloader/ in internal storage (asks for All files access) or Android/data/com.rockstargames.gtasa/files/modloader/. Manage them in Options, Mod Loader.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderLibrariesPatch, extractNativeLibsPatch, allFilesAccessPatch)
    extendWith("extensions/extension.mpe")

    execute {
        refreshExtensionClasses()
        val clinit = mutableClassDefBy(GAME_NATIVE).methods.first { it.name == "<clinit>" }
        val insns = clinit.instructions
        // An APK patched before (this call) or by modloader-android's tools/patch_apk.sh (loadLibrary("modloader")).
        for (i in insns.indices.reversed()) {
            if (isStartModloader(insns[i]) || loadLibraryArg(insns, i) == "modloader") clinit.removeInstruction(i)
        }
        val game = insns.indices.filter { loadLibraryArg(insns, it) == "Game" }
        if (game.size != 1) throw PatchException("expected one loadLibrary(\"Game\") in GameNative.<clinit>, found ${game.size}")
        // Right after the game's library: the mods are synced, then the loader hooks the game before it starts.
        clinit.addInstruction(game[0] + 1, "invoke-static {}, $START_MODLOADER")
    }
}

/**
 * Installs a mod into modloader/[folder]/: each pair is (name there, name in the patches file). The folder names
 * are the ones the mods' READMEs suggest, so a patch replaces a copy installed by hand. Most ship no ini: the plugin
 * writes its own on the first start. A shipped ini keeps the user's edits on a re-patch except keys the patch sets.
 */
private fun ResourcePatchContext.addMod(folder: String, vararg files: Pair<String, String>) {
    for ((name, res) in files) get("$MODS/$folder/$name", false).apply { parentFile.mkdirs() }.writeBytes(bundled(res))
}

/** Sets each key in [path] (an ini) to its value, marked so a later re-patch sets it again. */
private fun ResourcePatchContext.setIni(path: String, vararg values: Pair<String, Any>) {
    val file = get(path, false)
    var ini = file.readText()
    for ((key, value) in values) {
        val line = Regex("(?m)^$key *=.*$")
        if (!line.containsMatchIn(ini)) throw PatchException("${file.name} has no $key")
        ini = ini.replace(line, "$key = $value $SET_BY_PATCH")
    }
    file.writeText(ini)
}
private fun ResourcePatchContext.setPerfOverlay(vararg values: Pair<String, Any>) = setIni("$PERF_OVERLAY/PerfOverlay.ini", *values)
private fun ResourcePatchContext.setPerfBoost(vararg values: Pair<String, Any>) = setIni("$PERF_BOOST/PerfBoost.ini", *values)

/**
 * PerfBoost (sa211/git/PerfBoost-Android) carries the engine and system tweaks, PerfOverlay (sa211/git/PerfOverlay-Android)
 * the overlay and the benchmark. Each is installed when a patch below needs it, with everything off, and each patch
 * turns its own part on.
 */
private val perfBoostPatch = rawResourcePatch {
    dependsOn(modloaderLibrariesPatch)  // after its delete("assets/gtade/")
    execute {
        get("$PERF_BOOST/libPerfBoost.so", false).apply { parentFile.mkdirs() }.writeBytes(bundled("libPerfBoost.so"))
        get("$PERF_BOOST/PerfBoost.ini", false).writeBytes(bundled("PerfBoost.ini"))
        setPerfBoost(
            "FastRenderQueue" to 0, "LockFreeQueue" to 0, "FastIm3D" to 0, "ReflectionsEvery" to 1,
            "FrameLimiter" to -1, "PerformanceHint" to 0, "MaxFps" to 0, "PinThreads" to 0,
        )
    }
}

private val perfOverlayPatch = rawResourcePatch {
    dependsOn(modloaderLibrariesPatch)  // after its delete("assets/gtade/")
    execute {
        get("$PERF_OVERLAY/libPerfOverlay.so", false).apply { parentFile.mkdirs() }.writeBytes(bundled("libPerfOverlay.so"))
        get("$PERF_OVERLAY/PerfOverlay.ini", false).writeBytes(bundled("PerfOverlay.ini"))
        setPerfOverlay("ShowOverlay" to 0, "Benchmark" to 0)
    }
}

@Suppress("unused")
val fastRenderQueuePatch = rawResourcePatch(
    name = "PerfBoost: Fast rendering",
    description = "Lock-free render queue, bulk RwIm3D drawing, car reflections every second frame. Benchmark: 41.7 to 68.8 FPS average.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, perfBoostPatch)
    execute { setPerfBoost("FastRenderQueue" to 1, "LockFreeQueue" to 1, "FastIm3D" to 1, "ReflectionsEvery" to 2) }
}

@Suppress("unused")
val frameRatePatch = rawResourcePatch(
    name = "PerfBoost: 60 FPS",
    description = "Stops the game dropping to 30 FPS after a few minutes under 50 FPS.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, perfBoostPatch)
    val limit by intOption(
        key = "frameLimiter",
        default = 0,
        values = mapOf("Off: up to 60 FPS" to 0, "On: 30 FPS, cooler and longer battery" to 1, "The game decides" to -1),
        title = "Frame limiter",
        description = "Off: up to 60 FPS. On: 30 FPS. The game decides: as unpatched.",
    )
    execute { setPerfBoost("FrameLimiter" to (limit ?: 0)) }
}

@Suppress("unused")
val performanceHintPatch = rawResourcePatch(
    name = "PerfBoost: CPU boost",
    description = "Asks Android 13+ to raise CPU clocks when frames run late.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, perfBoostPatch)
    val target by intOption(
        key = "targetFps",
        default = 60,
        values = mapOf("60 FPS" to 60, "45 FPS" to 45, "30 FPS" to 30),
        title = "Target frame rate",
        description = "The frame rate to hold.",
    )
    execute { setPerfBoost("PerformanceHint" to 1, "TargetFps" to (target ?: 60)) }
}

@Suppress("unused")
val overlayPatch = rawResourcePatch(
    name = "PerfOverlay",
    description = "RTSS-style overlay: FPS, frame time, lows, graph, CPU, GPU, RAM, battery and temperatures. Settings in PerfOverlay.ini.",
    default = false,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, perfOverlayPatch)
    val position by intOption(
        key = "position",
        default = 0,
        values = mapOf("Top left, next to the radar" to 0, "Top right" to 1, "Bottom left" to 2, "Bottom right" to 3),
        title = "Position",
        description = "The corner of the screen the overlay sits in.",
    )
    val scale by stringOption(
        key = "scale",
        default = "1.0",
        values = mapOf("Small" to "0.75", "Normal" to "1.0", "Large" to "1.5"),
        title = "Text size",
        description = "Size of the overlay's text.",
    )
    val graph by booleanOption(
        key = "graph",
        default = true,
        title = "Frame time graph",
        description = "A bar per frame, so stutters show as spikes.",
    )
    val system by booleanOption(
        key = "system",
        default = true,
        title = "CPU, RAM, battery and temperature",
        description = "Off shows only FPS, frame time and lows.",
    )
    execute {
        val sys = if (system != false) 1 else 0
        setPerfOverlay(
            "ShowOverlay" to 1, "Position" to (position ?: 0), "OffsetX" to (if ((position ?: 0) == 0) 0.16 else 0.01),
            "Scale" to (scale ?: "1.0"), "ShowGraph" to (if (graph != false) 1 else 0),
            "ShowCpu" to sys, "ShowCpuFreq" to sys, "ShowGpu" to sys, "ShowTemps" to sys, "ShowRam" to sys, "ShowBattery" to sys,
        )
    }
}

@Suppress("unused")
val benchmarkPatch = rawResourcePatch(
    name = "PerfOverlay: Benchmark",
    description = "At every start, flies from Grove Street to San Fierro and shows average FPS, 1% low and stutters. Saved to PerfOverlay/Benchmark.txt.",
    default = false,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, perfOverlayPatch)
    val speed by intOption(
        key = "speed",
        default = 40,
        values = mapOf("Driving: 40 m/s, 144 km/h" to 40, "Fast: 80 m/s" to 80, "Walking pace: 10 m/s" to 10),
        title = "Speed",
        description = "Faster tests streaming harder.",
    )
    val delay by intOption(
        key = "delay",
        default = 15,
        title = "Start delay",
        description = "Seconds before the flight starts.",
        validator = { v: Int? -> v != null && v in 1..600 },
    )
    execute { setPerfOverlay("Benchmark" to 1, "BenchmarkSpeed" to (speed ?: 40), "BenchmarkDelay" to (delay ?: 15)) }
}

@Suppress("unused")
val limitAdjusterPatch = rawResourcePatch(
    name = "Limit Adjuster",
    description = "Open Limit Adjuster: PC \"unlimited\" pool sizes, so big map and vehicle mods don't crash.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute { addMod("LimitAdjuster", "libIII.VC.SA.LimitAdjuster.so" to "libIII.VC.SA.LimitAdjuster.so") }
}

@Suppress("unused")
val cleoPatch = rawResourcePatch(
    name = "CLEO",
    description = "CLEO Android for 2.11 with CLEO 4, CLEO 5 and CLEO+ opcodes: runs .csa, .csi and PC .cs scripts from modloader/CLEO/. Swipe down for the script menu. Includes 14 ported SA scripts: cheats, car spawn, jetpack, flying, mission selector and more.",
    default = false,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute {
        addMod(
            "CLEO", "libCLEO.so" to "libCLEO.so",
            *listOf(
                "gtasa.car_balance.csi", "gtasa.car_boost.csi", "gtasa.car_spawn.csi", "gtasa.car_spawn.fxt",
                "gtasa.cheats.csi", "gtasa.cheats.fxt", "gtasa.fight_master.csi",
                "gtasa.first_person_driving.csi", "gtasa.first_person_driving.fxt", "gtasa.flying.csi",
                "gtasa.invincibility.csi", "gtasa.jetpack.csi", "gtasa.mission_selector.csi", "gtasa.mission_selector.fxt",
                "gtasa.openhouses.csi", "gtasa.passenger.csi", "gtasa.passenger.fxt", "gtasa.regen.csi", "gtasa.stats.csi",
            ).map { it to "cleo/$it" }.toTypedArray(),
        )
    }
}

@Suppress("unused")
val realTrafficFixPatch = rawResourcePatch(
    name = "Real Traffic Fix",
    description = "Traffic with real physics: slows for cars, walls and slopes ahead, speeds up on free roads, honks less and keeps slow vehicles in the slow lane.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute { addMod("RealTrafficFix", "libRealTrafficFix.so" to "libRealTrafficFix.so") }
}

@Suppress("unused")
val project2dfxPatch = rawResourcePatch(
    name = "Project2DFX",
    description = "Lamps and traffic lights visible to the horizon and a longer draw distance. Costs about 20% CPU; lower the distances in SALodLights.ini for more FPS.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute { addMod("Project2DFX", "libSALodLights.so" to "libSALodLights.so", "SALodLights.dat" to "SALodLights.dat") }
}

@Suppress("unused")
val skygfxPatch = rawResourcePatch(
    name = "SkyGFX",
    description = "PS2 shaders, lighting, sun, colour filter and glow (filter and glow need Effects on High). Settings in SkyGFX/skygfx.ini.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    val shadows by booleanOption(
        key = "experimentalShadows",
        default = false,
        title = "Experimental shadows",
        description = "Real-time sun and moon shadows, and street lamps that light the world and cast shadows. Heavy on the GPU: lower FPS, more heat and battery drain, and a hot phone throttles. Needs OpenGL ES 3.",
    )
    execute {
        addMod("SkyGFX", "libskygfx.so" to "libskygfx.so", "skygfx.ini" to "skygfx.ini")
        setIni("$MODS/SkyGFX/skygfx.ini", "Shadows" to (if (shadows == true) 1 else 0))
    }
}

@Suppress("unused")
val pcLoadingScreenPatch = rawResourcePatch(
    name = "PC Loading Screen",
    description = "PC-style loading screens: the game's pictures in a random order, crossfading.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute { addMod("PCLoadingScreen", "libPCLoadingScreen.so" to "libPCLoadingScreen.so") }
}

@Suppress("unused")
val ps2TimecycPatch = rawResourcePatch(
    name = "PS2 Timecyc",
    description = "PS2 1.03 time cycle (sky, light, fog and water colours) and seabed. Made for SkyGFX.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute {
        addMod("PS2Timecyc", "timecyc.dat" to "PS2Timecyc/timecyc.dat", "data/maps/leveldes/seabed.ipl" to "PS2Timecyc/seabed.ipl")
    }
}

@Suppress("unused")
val projectPropsPatch = rawResourcePatch(
    name = "Project Props",
    description = "Project Props 4: thousands of props across the map. Downloads 90 MB while patching (needs internet). Needs Limit Adjuster.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch, limitAdjusterPatch)
    execute {
        addMod("Project Props 4", "libProjectProps.so" to "libProjectProps.so")
        for (line in String(bundled("ProjectProps.list"), Charsets.UTF_8).lines().filter { it.isNotBlank() }) {
            val (blob, rel) = line.split(' ', limit = 2)
            get("$PROJECT_PROPS/$rel", false).apply { parentFile.mkdirs() }
                .writeBytes(gtade.patches.ProjectPropsData.modFile(rel, blob))
        }
    }
}
