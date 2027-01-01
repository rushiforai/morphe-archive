/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.balatro.misc.an1.removeRepackPatch
import app.smtgpm.patches.balatro.misc.sandbox.sandboxPatch
import app.smtgpm.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO_PLAY
import app.smtgpm.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO_REPACK
import java.io.File

private const val SDL = "Lorg/libsdl/app/SDLActivity;"

// Android LÖVE needs a fresh process when switching profiles. Only intercept our local reload command.
private val reloadModsPatch = bytecodePatch {
    execute {
        val open = mutableClassDefBy(SDL).methods.single {
            it.name == "openURL" && it.returnType == "I" && it.parameterTypes == listOf("Ljava/lang/String;")
        }
        open.addInstructions(
            0,
            """
            const-string v0, "morphe-save:reload-mods"
            invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :original
            sget-object v0, $SDL->mSingleton:$SDL
            invoke-virtual {v0}, Landroid/app/Activity;->getComponentName()Landroid/content/ComponentName;
            move-result-object v1
            invoke-static {v1}, Landroid/content/Intent;->makeRestartActivityTask(Landroid/content/ComponentName;)Landroid/content/Intent;
            move-result-object v1
            invoke-virtual {v0, v1}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
            invoke-static {}, Landroid/os/Process;->myPid()I
            move-result v0
            invoke-static {v0}, Landroid/os/Process;->killProcess(I)V
            const/4 v0, 0x0
            return v0
            :original
            nop
            """.trimIndent(),
        )
    }
}

private fun File.ensureWritableDirectory(): Boolean =
    (isDirectory || mkdirs()) && canWrite()

@Suppress("unused")
val pokermonPatch = createPokermonPatch(playStore = false)

@Suppress("unused")
val playPokermonPatch = createPokermonPatch(playStore = true)

private fun createPokermonPatch(playStore: Boolean) = rawResourcePatch(
    name = if (playStore) "Pokermon (Play Store)" else "Pokermon",
    description = "Downloads and verifies Pokermon and Steamodded from GitHub (55 MB) for the in-game Mods catalog.",
    default = false,
) {
    compatibleWith(if (playStore) COMPATIBILITY_BALATRO_PLAY else COMPATIBILITY_BALATRO_REPACK)
    if (playStore) {
        dependsOn(playModsPatch)
    } else {
        dependsOn(removeRepackPatch, sandboxPatch, modsPatch, reloadModsPatch)
    }

    // Skip intro may execute after this patch. Compile both profiles from the final Lua files.
    finalize {
        // Manager shares fileWorkspace across patch runs, but clears its temporary directory.
        // On desktop the default workspace is temporary, so prefer the user's cache there.
        val desktopCache = if (System.getProperty("java.vm.name") != "Dalvik") {
            System.getProperty("user.home")?.let { File(it, ".cache/morphe/balatro") }
        } else null
        val cache = desktopCache?.takeIf { it.ensureWritableDirectory() }
            ?: fileWorkspace.resolve("pokermon-cache").takeIf { it.ensureWritableDirectory() }
            ?: throw PatchException("Cannot write Pokermon downloads to the patch workspace. Check available storage.")
        val main = get("assets/main.lua")
        val assets = main.parentFile
        val original = main.readBytes()
        for (source in pokermonSources) source.install(cache, assets.resolve("Mods"))
        PokermonPlan(assets, playStore).apply { name ->
            if (name == "main.lua") original else get("assets/$name").readBytes()
        }
    }
}
