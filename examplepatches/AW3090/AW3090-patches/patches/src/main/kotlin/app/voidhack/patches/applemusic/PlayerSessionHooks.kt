package app.voidhack.patches.applemusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc

private const val EXT = "Lapp/voidhack/extension/applemusic/canvas/CanvasController;"
private const val TARGET = "Landroid/media/session/MediaSession;->setMetadata(Landroid/media/MediaMetadata;)V"
private const val ARGS = "Landroid/media/session/MediaSession;Landroid/media/MediaMetadata;"

// MediaSession and lifecycle hooks shared by Spotify Canvas and the swipe gestures.
internal val playerSessionHooks = bytecodePatch {
    extendWith("extensions/extension.mpe")
    dependsOn(appleMusicSettingsPatch, appleMusicLibraryBindings)

    execute {
        var hooks = 0
        val targets = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { c ->
            val uses = c.methods.any { m ->
                m.implementation?.instructions?.any {
                    (it as? ReferenceInstruction)?.reference.toString() == TARGET
                } == true
            }
            if (uses && !c.type.startsWith("Lapp/")) targets += c
        }
        targets.forEach { c ->
            mutableClassDefBy(c).methods.forEach { m ->
                m.implementation?.instructions?.toList()?.forEachIndexed { i, ins ->
                    if ((ins as? ReferenceInstruction)?.reference.toString() != TARGET) return@forEachIndexed
                    val call = when (ins) {
                        is Instruction35c -> "invoke-static {v${ins.registerC}, v${ins.registerD}}"
                        is Instruction3rc -> "invoke-static/range {v${ins.startRegister} .. v${ins.startRegister + 1}}"
                        else -> return@forEachIndexed
                    }
                    m.replaceInstruction(i, "$call, $EXT->setMetadata($ARGS)V")
                    hooks++
                }
            }
        }
        check(hooks > 0) { "No MediaSession.setMetadata call found" }
        mutableClassDefBy("Lcom/apple/android/music/AppleMusicApplication;")
            .methods.first { it.name == "onCreate" }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $EXT->init(Landroid/app/Application;)V")
    }
}
