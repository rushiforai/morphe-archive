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

@Suppress("unused")
val modloaderPatch = bytecodePatch(
    name = "Add mod loader",
    description = "Mod Loader (port of thelink2012's modloader). Put mods in folders under Android/data/com.rockstargames.gtasa/files/modloader/; manage them in Options, Mod Loader.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderLibrariesPatch, extractNativeLibsPatch)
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
 * are the ones the mods' READMEs suggest, so a patch replaces a copy installed by hand. No ini is shipped: each
 * plugin writes its own on the first start, and the user's edits to it survive a re-patch.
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
            "FastRenderQueue" to 0, "FrameLimiter" to -1, "PerformanceHint" to 0, "MaxFps" to 0, "PinThreads" to 0,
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
    name = "Speed up rendering",
    description = "Lock-free render queue and no redundant eglMakeCurrent. Benchmark: 41.7 to 68.8 FPS average.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, perfBoostPatch)
    execute { setPerfBoost("FastRenderQueue" to 1) }
}

@Suppress("unused")
val frameRatePatch = rawResourcePatch(
    name = "Unlock 60 FPS",
    description = "Stops the game from locking itself to 30 FPS after a few minutes under 50 FPS.",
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
    name = "Raise CPU clocks for late frames",
    description = "Asks Android (13+) to raise CPU clocks when frames run late.",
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
    name = "Show performance overlay",
    description = "RTSS-style overlay: FPS, frame time, lows, graph, CPU, RAM, battery, temperature. Edit PerfOverlay.ini to change it.",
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
    name = "Add benchmark mode",
    description = "At every start, flies the player from Grove Street to San Fierro and shows average FPS, 1% low and stutters. Results go to PerfOverlay/Benchmark.txt.",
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
    name = "Raise game limits",
    description = "Open Limit Adjuster: raises the game's pools to PC \"unlimited\" sizes, so big map and vehicle mods don't crash.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute { addMod("LimitAdjuster", "libIII.VC.SA.LimitAdjuster.so" to "libIII.VC.SA.LimitAdjuster.so") }
}

@Suppress("unused")
val cleoPatch = rawResourcePatch(
    name = "Add CLEO script support",
    description = "CLEO Android ported to 2.11: runs .csa and .csi scripts from modloader/CLEO/, with the swipe-down CLEO menu. Adds the car spawner and cheats menu scripts.",
    default = false,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute {
        addMod(
            "CLEO", "libCLEO.so" to "libCLEO.so",
            *listOf("gtasa.carspawn.csi", "gtasa.carspawn.fxt", "gtasa.cheats.csi", "gtasa.cheats.fxt").map { it to "cleo/$it" }.toTypedArray(),
        )
    }
}

@Suppress("unused")
val project2dfxPatch = rawResourcePatch(
    name = "Add distant lights",
    description = "Project2DFX: lamps and traffic lights visible to the horizon, longer view and draw distance. Costs FPS: the game and render threads are about 20% busier; lower the distances in SALodLights.ini for more FPS.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute { addMod("Project2DFX", "libSALodLights.so" to "libSALodLights.so", "SALodLights.dat" to "SALodLights.dat") }
}

@Suppress("unused")
val skygfxPatch = rawResourcePatch(
    name = "Add PS2 graphics",
    description = "SkyGFX: PS2 shaders, lighting, sun, colour filter and glow. Filter and glow need Effects on High.",
    default = true,
) {
    compatibleWith(GTASA_CLASSIC)
    dependsOn(modloaderPatch, modloaderLibrariesPatch)
    execute { addMod("SkyGFX", "libskygfx.so" to "libskygfx.so") }
}

@Suppress("unused")
val ps2TimecycPatch = rawResourcePatch(
    name = "Use PS2 weather colours",
    description = "PS2 1.03 time cycle (sky, light, fog, water colours) and seabed. Made for Add PS2 graphics.",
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
    name = "Add extra map props",
    description = "Project Props 4: thousands of props across the map. Downloads 90 MB while patching, so it needs internet. Needs Raise game limits.",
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
