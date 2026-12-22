package verify

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.ezorith.patches.bing.settings.morpheSettingsPatch
import app.ezorith.patches.bing.wallpaper.alwaysShowTodaysImagePatch
import app.ezorith.patches.bing.wallpaper.centerWallpaperPatch
import app.ezorith.patches.bing.wallpaper.removeWallpaperWatermarkPatch
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.exitProcess

/**
 * Local check, not part of the patches bundle: applies the patch to a real Bing APK
 * with the Morphe patcher and writes the patched (unsigned) base APK.
 *
 * Usage: ./gradlew :patches:verifyPatch -Papk=<base.apk> -Pout=<patched.apk>
 */
fun main(args: Array<String>) {
    val apk = File(args[0])
    val out = File(args[1])
    val work = File(out.parentFile, "morphe-work").apply { deleteRecursively(); mkdirs() }

    var failed = false
    Patcher(PatcherConfig(apk, work)).use { patcher ->
        patcher += setOf(removeWallpaperWatermarkPatch, centerWallpaperPatch, alwaysShowTodaysImagePatch, morpheSettingsPatch)
        runBlocking {
            patcher().collect { result ->
                val error = result.exception
                if (error == null) {
                    println("OK: ${result.patch.name}")
                } else {
                    failed = true
                    println("FAILED: ${result.patch.name}")
                    error.printStackTrace(System.out)
                }
            }
        }
        if (!failed) {
            patcher.writeApk(out)
            println("Wrote ${out.absolutePath}")
        }
    }
    exitProcess(if (failed) 1 else 0)
}
