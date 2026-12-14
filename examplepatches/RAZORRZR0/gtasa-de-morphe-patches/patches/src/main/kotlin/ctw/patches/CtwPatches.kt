package ctw.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import gtade.patches.BOOT_START
import gtade.patches.amlLibraryPatch
import gtade.patches.extractNativeLibsPatch
import gtade.patches.isBootStart
import gtade.patches.loadLibraryArg
import gtade.patches.refreshExtensionClasses

val GTA_CTW = Compatibility(
    name = "GTA: Chinatown Wars",
    packageName = "com.rockstargames.gtactw",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xC8102E,
    // The mods find the game's code by symbol names and the addresses of globals of this build.
    targets = listOf(AppTarget(version = "4.4.243")),
)

private const val GAME_NATIVE = "Lcom/rockstargames/oswrapper/GameNative;"
private const val MENU_INSTALL = "Lctw/menu/Menu;->install()V"
private const val HD_INSTALL = "Lctw/packs/Packs;->installHd()V"

/** Bytes of a file bundled in this patches file under src/main/resources/ctw/. */
private fun bundled(name: String): ByteArray =
    object {}.javaClass.getResourceAsStream("/ctw/$name")?.use { it.readBytes() }
        ?: throw PatchException("$name is missing from the patches file")

/** Adds an AML mod library; Boot copies it to Android/data/<game>/mods/ at the next start. */
private fun ResourcePatchContext.addMod(library: String) =
    get("assets/gtade/mods/$library", false).apply { parentFile.mkdirs() }.writeBytes(bundled(library))

private fun isInvoke(ins: BuilderInstruction, target: String): Boolean {
    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ins.opcode == Opcode.INVOKE_STATIC && "${ref.definingClass}->${ref.name}()V" == target
}

/**
 * Not listed on its own: the CTW patches depend on it. GameNative's static init loads libGame.so; right after that
 * gtade.boot.Boot.start() copies the bundled mods to Android/data/<game>/mods/ and loads AML, which loads them before
 * the game initialises, so their hooks are in place before any asset is read.
 */
internal val ctwLoaderPatch = bytecodePatch {
    compatibleWith(GTA_CTW)
    // extractNativeLibsPatch: Morphe Manager writes extractNativeLibs="false" when it merges a split APK, which
    // rejects the compressed libAML.so ("Failed to extract native libraries", issue #13)
    dependsOn(amlLibraryPatch, extractNativeLibsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        refreshExtensionClasses()
        val clinit = mutableClassDefBy(GAME_NATIVE).methods.first { it.name == "<clinit>" }
        val insns = clinit.instructions
        // An already patched APK has the calls these patches add; the menu patch adds its own again when selected.
        for (i in insns.indices.reversed()) {
            if (isBootStart(insns[i]) || isInvoke(insns[i], MENU_INSTALL) || isInvoke(insns[i], HD_INSTALL)) clinit.removeInstruction(i)
        }
        val game = insns.indices.filter { loadLibraryArg(insns, it) == "Game" }
        if (game.size != 1) throw PatchException("expected one loadLibrary(\"Game\") in GameNative.<clinit>, found ${game.size}")
        clinit.addInstruction(game[0] + 1, "invoke-static {}, $BOOT_START")
    }
}

private val cheatMenuLibraryPatch = rawResourcePatch {
    dependsOn(amlLibraryPatch)  // after its delete("assets/gtade/")
    execute { addMod("libctwmenu.so") }
}

@Suppress("unused")
val cheatMenuPatch = bytecodePatch(
    name = "CTW Menu",
    description = "A MOD button with a cheat menu: god mode, infinite ammo, never wanted, one-hit kills, money, weapons, vehicle spawner, nitro, time, weather, density, mission timer freeze and waypoint teleport.",
    default = true,
) {
    compatibleWith(GTA_CTW)
    dependsOn(ctwLoaderPatch, cheatMenuLibraryPatch)

    execute {
        val clinit = mutableClassDefBy(GAME_NATIVE).methods.first { it.name == "<clinit>" }
        val boot = clinit.instructions.indexOfFirst { isBootStart(it) }
        if (boot < 0) throw PatchException("mod loader call not found in GameNative.<clinit>")
        clinit.addInstruction(boot + 1, "invoke-static {}, $MENU_INSTALL")
    }
}

@Suppress("unused")
val packsPatch = rawResourcePatch(
    name = "CTW Packs",
    description = "Loads texture packs (DXT.bin, CTWHD.bin) and radio stations (radio/*.mp3, names.txt, logos) from Android/data/com.rockstargames.gtactw/files/. CTW Menu's Packs tab imports stations, converting PSP .AT3 files. No music included.",
    default = true,
) {
    compatibleWith(GTA_CTW)
    dependsOn(ctwLoaderPatch)
    execute {
        addMod("libctwpacks.so")
        // Station logos the Packs tab adds when it imports the GTA IV radio mod for the PSP version (logo sheets in the
        // game's ss_radio.png layout).
        for (part in 1..2) get("assets/ctw/radio/gta4-psp-part$part.png", false)
            .apply { parentFile.mkdirs() }.writeBytes(bundled("gta4-psp-part$part.png"))
    }
}

@Suppress("unused")
val hdDownloadPatch = bytecodePatch(
    name = "CTW Packs: HD textures",
    description = "Offers to download the HD texture pack (965 MB, AI-upscaled world and 2D art) when it is missing. Downloads resume.",
    default = true,
) {
    compatibleWith(GTA_CTW)
    dependsOn(ctwLoaderPatch, packsPatch)

    execute {
        val clinit = mutableClassDefBy(GAME_NATIVE).methods.first { it.name == "<clinit>" }
        val boot = clinit.instructions.indexOfFirst { isBootStart(it) }
        if (boot < 0) throw PatchException("mod loader call not found in GameNative.<clinit>")
        clinit.addInstruction(boot + 1, "invoke-static {}, $HD_INSTALL")
    }
}
