package io.github.jordanwoodson.patches.rumble.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.rumble.player.PLAYER_SERVICE
import io.github.jordanwoodson.patches.shared.compose.parameters

internal const val EXO_PLAYER = "Landroidx/media3/exoplayer/ExoPlayer;"

/**
 * The player service's Player.Listener: onPlaybackStateChanged(int) checks IDLE (1) and ENDED (4), and
 * onIsPlayingChanged(boolean) is the other method taking one boolean.
 */
internal fun BytecodePatchContext.playerServiceListener(): ClassDef {
    val listeners = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(PLAYER_SERVICE.removeSuffix(";") + "$")) return@classDefForEach
        val checksStates = classDef.methods.any { method ->
            val literals = method.implementation?.instructions?.mapNotNull {
                (it as? NarrowLiteralInstruction)?.narrowLiteral
            }.orEmpty()
            method.parameters() == listOf("I") && method.returnType == "V" && 1 in literals && 4 in literals
        }
        val playing = classDef.methods.count { it.parameters() == listOf("Z") && it.returnType == "V" }
        if (checksStates && playing == 1) listeners += classDef
    }
    return listeners.singleOrNull()
        ?: throw PatchException("Rumble: expected one player service listener, found ${listeners.size}")
}

/** Media3's Player interface, which ExoPlayer extends. */
internal fun BytecodePatchContext.media3Player(): String = classDefBy(EXO_PLAYER).interfaces.singleOrNull()
    ?: throw PatchException("Rumble: ExoPlayer doesn't extend exactly one interface")

/**
 * The name of Media3's Player.getPlayWhenReady(): the one ()Z call in BasePlayer.isPlaying(), which is
 * getPlaybackState() == STATE_READY (3) && getPlayWhenReady() && getPlaybackSuppressionReason() == NONE.
 */
internal fun BytecodePatchContext.playWhenReadyGetter(player: String): String {
    val names = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (player !in classDef.interfaces) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.parameterTypes.isNotEmpty() || method.returnType != "Z") return@forEach
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            val calls = code.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            if (calls.size == 3 && calls.all { it.definingClass == player && it.parameterTypes.isEmpty() } &&
                calls.map { it.returnType }.sorted() == listOf("I", "I", "Z") &&
                code.any { it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 3 }
            ) {
                names += calls.single { it.returnType == "Z" }.name
            }
        }
    }
    return names.singleOrNull() ?: throw PatchException("Rumble: expected one Media3 getPlayWhenReady(), found $names")
}
