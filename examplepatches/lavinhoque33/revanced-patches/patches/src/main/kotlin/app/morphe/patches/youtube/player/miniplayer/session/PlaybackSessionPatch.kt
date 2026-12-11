/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 *
 * Ported from Morphe's "Continue watching on startup":
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5436
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.player.miniplayer.session

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.shared.misc.media.MediaSessionSetMetadataFingerprint
import app.morphe.patches.youtube.feed.cardlayout.VideoPlaybackIntentFingerprint
import app.morphe.patches.youtube.shared.YouTubeActivityOnCreateFingerprint
import app.morphe.patches.youtube.utils.auth.authHookPatch
import app.morphe.patches.youtube.utils.auth.watchedAccountHookInstalled
import app.morphe.patches.youtube.utils.commandrouter.commandRouterHookInstalled
import app.morphe.patches.youtube.utils.commandrouter.commandRouterHookPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.PLAYER_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.RESTORE_PLAYBACK_SESSION
import app.morphe.patches.youtube.utils.playertype.PlayerTypeEnumFingerprint
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.playservice.is_21_30_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_41_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.video.information.playerStatusHook
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.patches.youtube.video.information.videoTimeHook
import app.morphe.patches.youtube.video.playbackstart.PlaybackStartDescriptorToStringFingerprint
import app.morphe.patches.youtube.video.playbackstart.playbackStartDescriptorPatch
import app.morphe.patches.youtube.video.playbackstart.playbackStartVideoIdReference
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.getFreeRegisterProvider
import app.morphe.util.setExtensionIsPatchIncluded
import app.morphe.patches.youtube.player.fullscreen.openVideosFullscreenHookPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MUTATOR_KEY = "PLAYBACK_START_DESCRIPTOR_MUTATOR"
private const val EXTENSION_SESSION_CLASS = "$PLAYER_PATH/session/PlaybackSessionPatch;"
private const val PREPARE_DESCRIPTOR = "$EXTENSION_SESSION_CLASS->" +
        "prepareWatchDescriptor(Ljava/lang/Object;Ljava/util/Map;)Ljava/lang/Object;"
private const val EXTENSION_DESCRIPTOR_INTERFACE = $$"$$PLAYER_PATH/session/PlaybackSessionPatch$Descriptor;"

/**
 * Saves the watch session and opens it again, paused, in the miniplayer when the app starts.
 *
 * Needs the descriptor of YouTube 21.30+. Older versions only get a warning, with no setting.
 */
@Suppress("unused")
val playbackSessionPatch = bytecodePatch(
    RESTORE_PLAYBACK_SESSION.title,
    RESTORE_PLAYBACK_SESSION.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        versionCheckPatch,
        commandRouterHookPatch,
        authHookPatch,
        videoInformationPatch,
        playbackStartDescriptorPatch,
        playerTypeHookPatch,
        openVideosFullscreenHookPatch,
    )

    execute {
        if (!is_21_30_or_greater) {
            printWarn("Continue watching on startup requires YouTube 21.30 or newer.")
            return@execute
        }
        if (!commandRouterHookInstalled || !watchedAccountHookInstalled) {
            printWarn("Continue watching on startup is unavailable: the command router or the account is not hooked.")
            return@execute
        }

        // Everything that is required is looked up before anything is changed.
        val startPaused = PlaybackStartDescriptorStartPausedFingerprint.matchOrNull()
        val startPosition = PlaybackStartDescriptorStartPositionFingerprint.matchOrNull()
        val intent = VideoPlaybackIntentFingerprint.matchOrNull()
        val onCreate = YouTubeActivityOnCreateFingerprint.matchOrNull()
        val playerView = Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "V",
            parameters = listOf(PlayerTypeEnumFingerprint.originalClassDef.type),
            custom = { _, classDef ->
                if (is_21_41_or_greater) {
                    classDef.type == "Lcom/google/android/apps/youtube/app/player/YouTubePlayerViewNotForReflection;"
                } else {
                    classDef.endsWith("/YouTubePlayerOverlaysLayout;")
                }
            }
        ).matchOrNull()
        if (startPaused == null || startPosition == null || intent == null || onCreate == null) {
            printWarn("Continue watching on startup is unavailable: the playback start descriptor was not found.")
            return@execute
        }

        val descriptorType = PlaybackStartDescriptorToStringFingerprint.originalClassDef.type
        // The descriptor is what the app gets from a getter that returns the descriptor type, and the string key
        // of its mutator follows. Other patches insert before that string, and the fingerprints of some of them
        // match the descriptor and the string one after the other, so the code goes after the string.
        val (descriptorIndex, insertIndex) = intent.method.let { method ->
            val instructions = method.implementation!!.instructions.toList()
            val descriptor = instructions.indices.firstOrNull { index ->
                index > 0 && instructions[index].opcode == Opcode.MOVE_RESULT_OBJECT &&
                        instructions[index - 1].opcode == Opcode.INVOKE_VIRTUAL &&
                        method.getInstruction(index - 1).getReference<MethodReference>()
                            ?.returnType == descriptorType
            } ?: -1
            val string = if (descriptor < 0) -1 else instructions.indices.firstOrNull { index ->
                index > descriptor && instructions[index].opcode == Opcode.CONST_STRING &&
                        method.getInstruction(index).getReference<StringReference>()?.string == MUTATOR_KEY
            } ?: -1

            Pair(descriptor, string + 1)
        }
        if (descriptorIndex < 0 || insertIndex <= 0) {
            printWarn("Continue watching on startup is unavailable: the watch command descriptor was not found.")
            return@execute
        }

        PlaybackStartDescriptorToStringFingerprint.classDef.apply {
            interfaces.add(EXTENSION_DESCRIPTOR_INTERFACE)

            addBridge(
                "patch_sessionVideoId", listOf(), "Ljava/lang/String;", 2,
                """
                    invoke-virtual { p0 }, $playbackStartVideoIdReference
                    move-result-object v0
                    return-object v0
                """
            )
            addBridge(
                "patch_startSessionPaused", listOf(), "V", 1,
                """
                    invoke-virtual { p0 }, ${startPaused.method}
                    return-void
                """
            )
            addBridge(
                "patch_setSessionPosition", listOf("J"), "V", 3,
                """
                    invoke-virtual { p0, p1, p2 }, ${startPosition.method}
                    return-void
                """
            )
        }

        // The descriptor of the command is passed on only if the session lets it.
        intent.method.apply {
            val descriptor = getInstruction<OneRegisterInstruction>(descriptorIndex).registerA
            val context = getFreeRegisterProvider(insertIndex, 1, descriptor).getFreeRegister()

            addInstructionsAtControlFlowLabel(
                insertIndex,
                """
                    move-object/from16 v$context, p2
                    invoke-static { v$descriptor, v$context }, $PREPARE_DESCRIPTOR
                    move-result-object v$descriptor
                    if-nez v$descriptor, :session_continue
                    return-void
                    :session_continue
                    check-cast v$descriptor, $descriptorType
                """
            )
        }

        onCreate.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_SESSION_CLASS->" +
                    "initialize(Landroid/app/Activity;Landroid/os/Bundle;)V"
        )

        // Without the view of the watch player, a player that the previous task left behind is not told
        // from the player of this start, so the restore waits for it until it gives up.
        if (playerView != null) {
            playerView.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_SESSION_CLASS->observeWatchPlayer(Landroid/view/View;)V"
            )
        } else {
            printWarn("Continue watching on startup could not find the watch player view.")
        }

        // Expanding the miniplayer plays the restored video. Without the media session, play is left to the user.
        val mediaSession = MediaSessionSetMetadataFingerprint.matchOrNull()
        if (mediaSession != null) {
            mediaSession.method.apply {
                val index = mediaSession.instructionMatches.first().index
                val session = getInstruction<FiveRegisterInstruction>(index).registerC
                // After the call, as the patches that change the metadata expect the call at its index.
                addInstruction(
                    index + 1,
                    "invoke-static/range { v$session .. v$session }, " +
                            "$EXTENSION_SESSION_CLASS->attachMediaSession(Landroid/media/session/MediaSession;)V"
                )
            }
        } else {
            printWarn("Continue watching on startup could not find the media session: tap play after expanding.")
        }

        videoTimeHook(EXTENSION_SESSION_CLASS, "videoTimeChanged")
        playerStatusHook(EXTENSION_SESSION_CLASS, "onPlayerStatus")

        setExtensionIsPatchIncluded(EXTENSION_SESSION_CLASS)

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: PLAYER",
                "SETTINGS: MINIPLAYER_COMPONENTS",
                "SETTINGS: MINIPLAYER_RESTORE_SESSION"
            ),
            RESTORE_PLAYBACK_SESSION
        )
    }
}
