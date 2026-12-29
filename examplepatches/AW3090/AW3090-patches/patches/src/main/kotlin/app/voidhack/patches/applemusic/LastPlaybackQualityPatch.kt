package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

internal const val BADGE_STATE = "Lapp/voidhack/extension/applemusic/quality/AudioQualityController\$BadgeState;"
private const val BADGE_BINDING = "Lapp/voidhack/extension/applemusic/quality/AudioQualityController\$BadgeBinding;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val QUEUE_ITEM = "Lcom/apple/android/music/playback/model/PlayerQueueItem;"
private const val MEDIA_ITEM = "Lcom/apple/android/music/playback/model/PlayerMediaItem;"

private object PlayerBadgeFormat : Fingerprint(
    parameters = listOf(BUNDLE),
    returnType = "V",
    strings = listOf(
        "com.apple.android.music.playback.playbackstate.PLAYBACK_STATE_EXTRA_AUDIO_VARIANT",
        "com.apple.android.music.playback.metadata.METADATA_KEY_AUDIO_FLAVOR",
    ),
)

internal fun BytecodePatchContext.restoreLastPlaybackQuality(stateType: String): FieldReference {
    reportQualityItem()
    observePlayingFormat()
    val fragment = PlayerBadgeFormat.classDef
    val bind = PlayerBadgeFormat.method
    val references = bind.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference }
    val browser = references.filterIsInstance<MethodReference>().single { it.name == "getMediaBrowser" }
    val extras = references.filterIsInstance<FieldReference>().distinct().single { it.type == BUNDLE }
    val metadata = references.filterIsInstance<MethodReference>().distinct().single {
        it.parameterTypes.isEmpty() && it.returnType == extras.definingClass
    }
    val state = references.filterIsInstance<FieldReference>().distinct().single { it.type == stateType }
    val session = fragment.methods.filter { it.implementation != null }.flatMap { method ->
        method.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .zipWithNext().filter { (source, target) ->
                source.definingClass == metadata.definingClass && source.returnType == BUNDLE &&
                    source.parameterTypes.isEmpty() && target == bind
            }.map { it.first }
    }.distinct().single()
    val badge = ImmutableField(
        stateType, "voidhackBadgeState", BADGE_STATE, AccessFlags.PUBLIC.value, null, null, null,
    ).toMutable()
    mutableClassDefBy(stateType).instanceFields.add(badge)
    fragment.interfaces.add(BADGE_BINDING)
    fragment.addQualityHelperMethod("voidhackRefreshQuality", emptyList(), "V", 2, AccessFlags.PUBLIC.value, """
        invoke-interface {p0}, $browser
        move-result-object v0
        if-eqz v0, :done
        invoke-virtual {v0}, $session
        move-result-object v0
        if-eqz v0, :done
        invoke-virtual {p0, v0}, $bind
        :done
        return-void
    """)
    fragment.addQualityHelperMethod("voidhackBadgeExtras", listOf(BUNDLE), BUNDLE, 6, AccessFlags.PRIVATE.value, """
        invoke-static {p0}, $QUALITY_CONTROLLER->badgeState($BADGE_BINDING)$BADGE_STATE
        move-result-object v1
        iget-object v3, p0, $state
        iput-object v1, v3, $badge
        const/4 v0, 0
        const/4 v2, 0
        invoke-interface {p0}, $browser
        move-result-object v3
        if-eqz v3, :bind
        invoke-virtual {v3}, ${metadata.definingClass}->isPlaying()Z
        move-result v2
        if-nez v2, :metadata
        invoke-virtual {v3}, ${metadata.definingClass}->getPlayWhenReady()Z
        move-result v2
        :metadata
        invoke-virtual {v3}, $metadata
        move-result-object v3
        if-eqz v3, :bind
        iget-object v0, v3, $extras
        :bind
        invoke-static {p1, v0, v1, v2}, $QUALITY_CONTROLLER->forBadge($BUNDLE$BUNDLE${BADGE_STATE}Z)$BUNDLE
        move-result-object p1
        return-object p1
    """)
    bind.addInstructions(0, """
        invoke-direct/range {p0 .. p1}, ${fragment.type}->voidhackBadgeExtras($BUNDLE)$BUNDLE
        move-result-object p1
    """)
    return badge
}

private fun BytecodePatchContext.observePlayingFormat() {
    val exo = mutableClassDefBy(EXO_PLAYER)
    val period = ImmutableField(
        EXO_PLAYER, "voidhackFormatPeriod", "J", AccessFlags.PRIVATE.value, null, null, null,
    ).toMutable()
    exo.instanceFields.add(period)
    val observe = "invoke-direct/range {p0 .. p0}, $EXO_PLAYER->voidhackObserveQuality()V"
    exo.addQualityHelperMethod("voidhackRecordPeriod", listOf("Ljava/lang/Object;"), "V", 4, AccessFlags.PRIVATE.value, """
        iget-wide v0, p0, $EXO_PLAYER->playbackQueueId:J
        invoke-static {p1, v0, v1}, $QUALITY_CONTROLLER->eventQueue(Ljava/lang/Object;J)J
        move-result-wide v0
        iput-wide v0, p0, $period
        return-void
    """)
    exo.addQualityHelperMethod("voidhackObserveQuality", emptyList(), "V", 13, AccessFlags.PRIVATE.value, """
        iget-boolean v0, p0, $EXO_PLAYER->playWhenReady:Z
        if-eqz v0, :done
        iget v0, p0, $EXO_PLAYER->playbackState:I
        const/4 v1, 0x3
        if-ne v0, v1, :done
        invoke-virtual {p0}, $EXO_PLAYER->getCurrentItem()$QUEUE_ITEM
        move-result-object v9
        if-eqz v9, :done
        invoke-interface {v9}, $QUEUE_ITEM->getPlaybackQueueId()J
        move-result-wide v0
        iget-wide v2, p0, $EXO_PLAYER->playbackQueueId:J
        cmp-long v4, v0, v2
        if-nez v4, :done
        invoke-interface {v9}, $QUEUE_ITEM->getItem()$MEDIA_ITEM
        move-result-object v9
        if-eqz v9, :done
        invoke-interface {v9}, $MEDIA_ITEM->getSubscriptionStoreId()Ljava/lang/String;
        move-result-object v2
        if-nez v2, :format
        invoke-interface {v9}, $MEDIA_ITEM->getPersistentId()J
        move-result-wide v3
        invoke-static {v3, v4}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
        move-result-object v2
        :format
        iget-wide v3, p0, $period
        cmp-long v5, v0, v3
        if-nez v5, :done
        invoke-virtual {p0}, $EXO_PLAYER->getCurrentPlaybackFormat()$PLAYBACK_FORMAT
        move-result-object v11
        if-eqz v11, :done
        invoke-virtual {v11}, $PLAYBACK_FORMAT->getCodecMimeType()Ljava/lang/String;
        move-result-object v8
        const/4 v5, -1
        invoke-static {v8}, $QUALITY_CONTROLLER->isAacCodec(Ljava/lang/String;)Z
        move-result v10
        if-eqz v10, :report
        invoke-interface {v9}, $MEDIA_ITEM->getDownloadMediaAssetType()I
        move-result v10
        const/4 v6, 2
        if-ne v10, v6, :report
        invoke-interface {v9}, $MEDIA_ITEM->getDownloadMediaAssetVariant()I
        move-result v5
        :report
        invoke-virtual {v11}, $PLAYBACK_FORMAT->getBitDepth()I
        move-result v6
        invoke-virtual {v11}, $PLAYBACK_FORMAT->getSampleRate()I
        move-result v7
        invoke-virtual {v11}, $PLAYBACK_FORMAT->getAudioGroupId()Ljava/lang/String;
        move-result-object v9
        invoke-static/range {v0 .. v9}, $QUALITY_CONTROLLER->onRenderer(JLjava/lang/String;JIIILjava/lang/String;Ljava/lang/String;)V
        :done
        return-void
    """)
    val input = exo.methods.single {
        it.name == "onAudioInputFormatChanged" && it.parameterTypes == listOf("Ljava/lang/Object;", EXO_FORMAT)
    }
    input.addInstructions(input.instructions.lastIndex, """
        invoke-direct {p0, p1}, $EXO_PLAYER->voidhackRecordPeriod(Ljava/lang/Object;)V
        $observe
    """)
    val changed = exo.methods.single { it.name == "onPlayerStateChanged" && it.parameterTypes == listOf("Z", "I") }
    val stateWrite = changed.instructions.indexOfLast { instruction ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == Opcode.IPUT && field?.definingClass == EXO_PLAYER && field.name == "playbackState"
    }
    check(stateWrite >= 0) { "Missing player state update" }
    changed.addInstruction(stateWrite + 1, observe)
    exo.methods.single { it.name == "onFilledFirstDecodedBuffer" && it.parameterTypes.isEmpty() }
        .addInstruction(0, observe)
    val transition = exo.methods.single { it.name == "onPositionDiscontinuity" && it.parameterTypes == listOf("I") }
    transition.addInstruction(transition.instructions.lastIndex, observe)
}
