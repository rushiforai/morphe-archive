/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.player.transcript

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.video.information.PlayerInitFingerprint
import app.morphe.patches.youtube.video.playbackstart.PlaybackStartDescriptorToStringFingerprint
import app.morphe.patches.youtube.video.videoid.hookVideoIdSource
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val STAGE = "Lapp/morphe/extension/youtube/shared/ForegroundPlaylist\$Stage;"
private const val DESCRIPTOR = "Lapp/morphe/extension/youtube/shared/ForegroundPlaylist\$Descriptor;"
private const val STRING = "Ljava/lang/String;"

/**
 * VideoStageEvent's local model getter first dereferences the playback session. That session also owns
 * the accepted PlaybackStartDescriptor, even for cached playback without a new player request.
 */
context(context: BytecodePatchContext)
internal fun hookForegroundPlaylist(): Boolean {
    val controller = PlayerInitFingerprint.classDefOrNull ?: return false
    val descriptor = PlaybackStartDescriptorToStringFingerprint.matchOrNull() ?: return false
    val instructions = descriptor.method.implementation?.instructions ?: return false
    if (instructions.none {
            it.getReference<StringReference>()?.string?.contains("VideoId:%s\n  PlaylistId:%s") == true
        }) return false

    val getters = instructions.mapNotNull { instruction ->
        instruction.getReference<MethodReference>()?.takeIf {
            instruction.opcode == Opcode.INVOKE_VIRTUAL && it.definingClass == descriptor.classDef.type &&
                    it.parameterTypes.isEmpty() && it.returnType == STRING
        }
    }
    if (getters.size != 2) return false

    return hookVideoIdSource("$FOREGROUND_PLAYLIST->onVisible(Ljava/lang/Object;)V") { model ->
        val stage = Fingerprint(
            name = "<init>",
            parameters = listOf(controller.type),
            custom = { _, owner -> model.definingClass in owner.interfaces }
        ).matchOrNull() ?: return@hookVideoIdSource false
        val constructor = stage.method.implementation?.instructions ?: return@hookVideoIdSource false
        if (constructor.lastOrNull()?.opcode != Opcode.RETURN_VOID) return@hookVideoIdSource false

        val reader = stage.classDef.methods.singleOrNull {
            it.name == model.name && it.parameterTypes.isEmpty() && it.returnType == model.returnType
        } ?: return@hookVideoIdSource false
        val first = reader.implementation?.instructions?.firstOrNull() ?: return@hookVideoIdSource false
        if (first.opcode != Opcode.INVOKE_DIRECT) return@hookVideoIdSource false
        val session = first.getReference<MethodReference>() ?: return@hookVideoIdSource false
        if (session.definingClass != stage.classDef.type || session.parameterTypes.isNotEmpty()) {
            return@hookVideoIdSource false
        }
        val sessionClass = context.classDefByOrNull(session.returnType) ?: return@hookVideoIdSource false
        if (!AccessFlags.INTERFACE.isSet(sessionClass.accessFlags)) return@hookVideoIdSource false
        val start = sessionClass.methods.singleOrNull {
            it.parameterTypes.isEmpty() && it.returnType == descriptor.classDef.type
        } ?: return@hookVideoIdSource false

        descriptor.classDef.interfaces.add(DESCRIPTOR)
        listOf("patch_watchVideoId", "patch_watchPlaylistId").forEachIndexed { index, name ->
            descriptor.classDef.addBridge(name, emptyList(), STRING, 2, """
                invoke-virtual {p0}, ${getters[index]}
                move-result-object v0
                return-object v0
            """)
        }
        stage.classDef.interfaces.add(STAGE)
        stage.classDef.addBridge("patch_watchDescriptor", emptyList(), "Ljava/lang/Object;", 2, """
            invoke-direct {p0}, $session
            move-result-object v0
            if-eqz v0, :done
            invoke-interface {v0}, $start
            move-result-object v0
            :done
            return-object v0
        """)
        stage.method.addInstruction(
            constructor.lastIndex,
            "invoke-static/range {p0 .. p0}, $FOREGROUND_PLAYLIST->onCreated($STAGE)V"
        )
        true
    }
}
