package app.morphe.patches.headunit

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

/*
 * Spotify: Canvas (the looping videos that replace the cover art) switched off for good, to save CPU on head units.
 *
 * How: Spotify reads its Canvas switches from remote config ("apps-music-libs-canvas:<flag>") when it builds its
 * Canvas properties. Right after each listed flag is read (const-string, invoke, move-result vX) the patch sets
 * vX to false, so Canvas never starts, whatever the server or the app's own setting says. Found by the flag names,
 * not by Spotify's obfuscated class names, so it should survive most updates.
 */

private val logger = Logger.getLogger("app.morphe.patches.headunit.SpotifyCanvasPatch")

private val spotifyCanvas = Compatibility(
    name = "Spotify",
    packageName = "com.spotify.music",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x1DB954,
    targets = listOf(AppTarget(version = "9.2.0.2053", minSdk = 24)),
)

// The main switch, plus the separate one for explicit tracks.
private val CANVAS_FLAGS = setOf(
    "apps-music-libs-canvas:canvas_enabled",
    "apps-music-libs-canvas:explicit_canvas_enabled",
)

@Suppress("unused")
val spotifyDisableCanvasPatch = bytecodePatch(
    name = "Disable Canvas",
    description = "Turns off Spotify's Canvas (looping videos instead of the cover art) for good. Saves CPU and " +
        "battery on head units and keeps the cover art steady.",
    default = true,
) {
    compatibleWith(spotifyCanvas)
    execute { disableCanvas() }
}

private fun BytecodePatchContext.disableCanvas() {
    val hits = mutableListOf<Pair<String, String>>()     // class, method
    classDefForEach { cd ->
        if (cd.type.startsWith("Lapp/morphe/")) return@classDefForEach
        cd.methods.forEach { m ->
            val ins = m.implementation?.instructions ?: return@forEach
            if (ins.any { (it as? ReferenceInstruction)?.reference.let { r -> r is StringReference && r.string in CANVAS_FLAGS } })
                hits += cd.type to (m.name + m.parameterTypes.joinToString("", "(", ")") + m.returnType)
        }
    }
    if (hits.isEmpty()) throw PatchException("Spotify's Canvas switches were not found (Spotify changed?)")

    var patched = 0
    hits.distinct().forEach { (type, sig) ->
        val method = mutableClassDefBy(type).methods.first { it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType == sig }
        // walk backwards so inserted lines don't shift the ones still to do
        val list = method.implementation!!.instructions.toList()
        for (i in list.indices.reversed()) {
            val s = ((list[i] as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
            if (s !in CANVAS_FLAGS) continue
            // the next move-result after the read is the flag's value
            val mr = (i + 1 until minOf(i + 6, list.size)).firstOrNull { list[it].opcode == Opcode.MOVE_RESULT } ?: continue
            val reg = (list[mr] as OneRegisterInstruction).registerA
            method.addInstruction(mr + 1, if (reg < 16) "const/4 v$reg, 0x0" else "const/16 v$reg, 0x0")
            patched++
            logger.info("Canvas flag $s forced off in $type")
        }
    }
    if (patched == 0) throw PatchException("Found Spotify's Canvas switches but couldn't change them")
}
