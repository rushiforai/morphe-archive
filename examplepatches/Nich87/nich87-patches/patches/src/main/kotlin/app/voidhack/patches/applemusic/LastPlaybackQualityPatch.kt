package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LAST_QUALITY = "Lapp/voidhack/extension/applemusic/quality/LastPlaybackQuality;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val PLAYER = "Lcom/apple/android/music/playback/player/MediaPlayer;"
private const val QUEUE_ITEM = "Lcom/apple/android/music/playback/model/PlayerQueueItem;"
private const val MEDIA_ITEM = "Lcom/apple/android/music/playback/model/PlayerMediaItem;"

private object PlaybackVariantEvent : Fingerprint(
    name = "onPlaybackAudioVariantChanged",
    parameters = listOf(PLAYER, "I", "J", PLAYBACK_FORMAT, PLAYBACK_FORMAT),
    returnType = "V",
    custom = { _, owner -> owner.type.startsWith("Lcom/apple/android/music/player/") },
)

private object PlayerBadgeFormat : Fingerprint(
    parameters = listOf(BUNDLE),
    returnType = "V",
    strings = listOf(
        "com.apple.android.music.playback.playbackstate.PLAYBACK_STATE_EXTRA_AUDIO_VARIANT",
        "com.apple.android.music.playback.metadata.METADATA_KEY_AUDIO_FLAVOR",
    ),
)

internal fun BytecodePatchContext.restoreLastPlaybackQuality() {
    val events = PlaybackVariantEvent.classDef
    val event = PlaybackVariantEvent.method
    // The period in the callback can belong to an adjacent item during a transition.
    events.addQualityHelperMethod(
        "voidhackRememberQuality", event.parameterTypes.map { it.toString() }, "V", 14,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, """
            if-eqz p5, :done
            invoke-interface {p0}, $PLAYER->getCurrentItem()$QUEUE_ITEM
            move-result-object v0
            if-eqz v0, :done
            invoke-interface {v0}, $QUEUE_ITEM->getPlaybackQueueId()J
            move-result-wide v1
            cmp-long v3, v1, p2
            if-eqz v3, :item
            const-wide/16 v3, 0
            cmp-long v5, p2, v3
            if-nez v5, :done
            # Unprotected sample streams report period zero. Use the active renderer
            # only when it agrees on every field that determines the badge.
            invoke-interface {p0}, $PLAYER->getCurrentPlaybackFormat()$PLAYBACK_FORMAT
            move-result-object v3
            if-eqz v3, :done
            invoke-virtual {v3}, $PLAYBACK_FORMAT->getSampleRate()I
            move-result v4
            invoke-virtual {p5}, $PLAYBACK_FORMAT->getSampleRate()I
            move-result v5
            if-ne v4, v5, :done
            invoke-virtual {v3}, $PLAYBACK_FORMAT->getCodecMimeType()Ljava/lang/String;
            move-result-object v4
            invoke-virtual {p5}, $PLAYBACK_FORMAT->getCodecMimeType()Ljava/lang/String;
            move-result-object v5
            invoke-static {v4, v5}, Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v4
            if-eqz v4, :done
            invoke-virtual {v3}, $PLAYBACK_FORMAT->getAudioGroupId()Ljava/lang/String;
            move-result-object v4
            invoke-virtual {p5}, $PLAYBACK_FORMAT->getAudioGroupId()Ljava/lang/String;
            move-result-object v5
            invoke-static {v4, v5}, Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v4
            if-eqz v4, :done
            move-object p5, v3
            :item
            invoke-interface {v0}, $QUEUE_ITEM->getItem()$MEDIA_ITEM
            move-result-object v3
            if-eqz v3, :done
            move-wide v0, v1
            invoke-interface {v3}, $MEDIA_ITEM->getSubscriptionStoreId()Ljava/lang/String;
            move-result-object v2
            if-nez v2, :format
            invoke-interface {v3}, $MEDIA_ITEM->getPersistentId()J
            move-result-wide v3
            invoke-static {v3, v4}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
            move-result-object v2
            :format
            move v3, p1
            invoke-virtual {p5}, $PLAYBACK_FORMAT->getBitDepth()I
            move-result v4
            invoke-virtual {p5}, $PLAYBACK_FORMAT->getSampleRate()I
            move-result v5
            invoke-virtual {p5}, $PLAYBACK_FORMAT->getCodecMimeType()Ljava/lang/String;
            move-result-object v6
            invoke-virtual {p5}, $PLAYBACK_FORMAT->getAudioGroupId()Ljava/lang/String;
            move-result-object v7
            invoke-static/range {v0 .. v7}, $LAST_QUALITY->remember(JLjava/lang/String;IIILjava/lang/String;Ljava/lang/String;)V
            :done
            return-void
        """,
    )
    event.addInstruction(0, "invoke-static/range {p1 .. p6}, ${events.type}->voidhackRememberQuality(${PLAYER}IJ${PLAYBACK_FORMAT}$PLAYBACK_FORMAT)V")

    val fragment = PlayerBadgeFormat.classDef
    val bind = PlayerBadgeFormat.method
    val references = bind.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference }
    val browser = references.filterIsInstance<MethodReference>().single { it.name == "getMediaBrowser" }
    val extras = references.filterIsInstance<FieldReference>().distinct().single { it.type == BUNDLE }
    val metadata = references.filterIsInstance<MethodReference>().distinct().single {
        it.parameterTypes.isEmpty() && it.returnType == extras.definingClass
    }
    fragment.addQualityHelperMethod("voidhackBadgeExtras", listOf(BUNDLE), BUNDLE, 4, AccessFlags.PRIVATE.value, """
        invoke-interface {p0}, $browser
        move-result-object v0
        if-eqz v0, :native
        invoke-virtual {v0}, ${metadata.definingClass}->isPlaying()Z
        move-result v1
        if-nez v1, :native
        invoke-virtual {v0}, $metadata
        move-result-object v0
        if-eqz v0, :native
        iget-object v0, v0, $extras
        invoke-static {p1, v0}, $LAST_QUALITY->forBadge($BUNDLE$BUNDLE)$BUNDLE
        move-result-object p1
        :native
        return-object p1
    """)
    bind.addInstructions(0, """
        invoke-direct/range {p0 .. p1}, ${fragment.type}->voidhackBadgeExtras($BUNDLE)$BUNDLE
        move-result-object p1
    """)
}
