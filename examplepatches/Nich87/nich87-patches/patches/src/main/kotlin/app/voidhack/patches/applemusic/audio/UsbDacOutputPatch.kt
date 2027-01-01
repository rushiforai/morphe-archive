package app.voidhack.patches.applemusic.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicQualityExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import app.voidhack.patches.applemusic.shared.thirdPartyLicensesPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val FADE_CONTROL = "Lcom/apple/android/music/playback/player/PlayerAudioFadeControl;"
private const val AUDIO_FADE = "Lcom/google/android/exoplayer2/AudioFadeControl;"
private const val FADE_PHASE = "Lcom/google/android/exoplayer2/AudioFadeControl\$FadePhase;"

private val usbDacResources = resourcePatch {
    execute {
        // Bundle userspace USB Audio Class native driver (libvoidhack_usb_audio.so) for every ABI in the APK.
        listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86").forEach { abi ->
            if (listApkEntries("lib/$abi/").isNotEmpty()) {
                val resPath = "/applemusic/usb-audio/jni/$abi/libvoidhack_usb_audio.so"
                checkNotNull(UsbSinkConfigure::class.java.getResourceAsStream(resPath)) {
                    "Missing bundled USB audio native library $resPath."
                }.use { input ->
                    get("lib/$abi/libvoidhack_usb_audio.so", false).outputStream().use { input.copyTo(it) }
                }
            }
        }

        // Bundle MIT attribution notice for adapted decent-usb-audio-driver components.
        val noticePath = "/applemusic/quality/notices/LICENSE-DecentUsbAudio.txt"
        checkNotNull(UsbSinkConfigure::class.java.getResourceAsStream(noticePath)) {
            "Missing bundled notice $noticePath."
        }.use { input ->
            get("assets/voidhack/quality/LICENSE-DecentUsbAudio.txt", false).outputStream().use { input.copyTo(it) }
        }
    }
}

private object UsbSinkConfigure : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "configure",
    parameters = listOf("I", "I", "I", "I", "[I", "I", "I"),
    returnType = "V",
)

private object UsbSinkFlush : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "flush",
    parameters = emptyList(),
    returnType = "V",
)

private object UsbSinkHandleBuffer : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "handleBuffer",
    parameters = listOf("Ljava/nio/ByteBuffer;", "J"),
    returnType = "Z",
)

private object UsbSinkGetCurrentPositionUs : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "getCurrentPositionUs",
    parameters = listOf("Z"),
    returnType = "J",
)

private object UsbSinkHasPendingData : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "hasPendingData",
    parameters = emptyList(),
    returnType = "Z",
)

private object UsbSinkIsEnded : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "isEnded",
    parameters = emptyList(),
    returnType = "Z",
)

private object UsbSinkPlayToEndOfStream : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "playToEndOfStream",
    parameters = emptyList(),
    returnType = "V",
)

private object UsbSinkPlay : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "play",
    parameters = emptyList(),
    returnType = "V",
)

private object UsbSinkPause : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "pause",
    parameters = emptyList(),
    returnType = "V",
)

private object UsbSinkReset : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "reset",
    parameters = emptyList(),
    returnType = "V",
)

private object UsbNoisyReceiverOnReceive : Fingerprint(
    definingClass = NOISY_RECEIVER,
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
)

private object UsbNoisyReceiverRegister : Fingerprint(
    definingClass = NOISY_RECEIVER,
    name = "register",
    parameters = emptyList(),
    returnType = "V",
)

private object UsbNoisyReceiverUnregister : Fingerprint(
    definingClass = NOISY_RECEIVER,
    name = "unregister",
    parameters = emptyList(),
    returnType = "V",
)

private object UsbSinkWriteNonBlockingV21 : Fingerprint(
    definingClass = DEFAULT_AUDIO_SINK,
    name = "writeNonBlockingV21",
    parameters = listOf("Landroid/media/AudioTrack;", "Ljava/nio/ByteBuffer;", "I"),
    returnType = "I",
)

private object UsbSinkConfigCreateAudioTrackV21 : Fingerprint(
    definingClass = SINK_CONFIG,
    name = "createAudioTrackV21",
    parameters = listOf("Z", EXO_AUDIO_ATTRS, "I"),
    returnType = "Landroid/media/AudioTrack;",
)

private object FadeControlIsCrossFadeEnabled : Fingerprint(
    definingClass = FADE_CONTROL,
    name = "isCrossFadeEnabled",
    parameters = emptyList(),
    returnType = "Z",
)

private object UpdateFadeInPeriod : Fingerprint(
    definingClass = EXO_INTERNAL,
    name = "maybeUpdateFadeInPeriod",
    parameters = emptyList(),
    returnType = "V",
)

private object FadeControlDoCrossFade : Fingerprint(
    definingClass = FADE_CONTROL,
    name = "doCrossFade",
    parameters = listOf(MEDIA_PERIOD_HOLDER, MEDIA_PERIOD_HOLDER, "J"),
    returnType = "V",
)

private object FadeControlReset : Fingerprint(
    definingClass = FADE_CONTROL,
    name = "reset",
    parameters = emptyList(),
    returnType = "V",
)

@Suppress("unused")
val usbDacOutputPatch = appleMusicBytecodePatch(
    name = "USB DAC bit-perfect output",
    description = "Adds bit-perfect USB DAC output to bypass Android resampling and mixing via Android 14+ USB exclusive/native-rate mixer modes or an experimental userspace USB Direct driver with DAC hardware volume. Configured from the Now Playing audio quality sheet.",
    default = false,
) {
    category("Audio & Playback")
    dependsOn(appleMusicQualityExtension)

    dependsOn(audioQualityBasePatch, usbDacResources, thirdPartyLicensesPatch)
    compatibleWith(appleMusicCompatibility)

    execute {
        enableSettingsEntry("usbDacLicense")
        enableAudioQualityFeature("usbDacOutput")

        // 1. Track DefaultAudioSink format and flushes for USB Direct playback.
        UsbSinkConfigure.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p3}, $USB_DIRECT_ENGINE->onSinkConfigure(Ljava/lang/Object;III)V",
        )
        UsbSinkFlush.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $USB_DIRECT_ENGINE->onSinkFlush(Ljava/lang/Object;)V",
        )

        // 2. Android 14+ USB Exclusive Bit-Perfect AudioTrack creation, lossless integer PCM write,
        //    and thread-safe live reconfiguration inside DefaultAudioSink.
        val configClass = UsbSinkConfigCreateAudioTrackV21.classDef
        val createTrackMethod = UsbSinkConfigCreateAudioTrackV21.method
        // Snapshot the input precision on the actual configuration, including a pending one.
        val sourceBits = ImmutableField(SINK_CONFIG, "voidhackSourceBits", "I", AccessFlags.PRIVATE.value, null, null, null)
            .toMutable()
        configClass.instanceFields.add(sourceBits)
        configClass.addQualityHelperMethod("voidhackBindSourceBits", listOf(DEFAULT_AUDIO_SINK), "V", 3,
            AccessFlags.PUBLIC.value, """
                iget v0, p0, $SINK_CONFIG->outputEncoding:I
                invoke-static {p1, v0}, $QUALITY_MONITOR->getSourceBitDepth(Ljava/lang/Object;I)I
                move-result v0
                iput v0, p0, $sourceBits
                return-void
            """)
        val configure = UsbSinkConfigure.method
        val assignments = configure.instructions.indices.filter { index ->
            val ins = configure.instructions[index]
            val field = (ins as? ReferenceInstruction)?.reference as? FieldReference
            ins.opcode == Opcode.IPUT_OBJECT && field?.type == SINK_CONFIG &&
                field.name in listOf("configuration", "pendingConfiguration")
        }
        check(assignments.size == 2) { "Expected both sink configuration assignments." }
        for (index in assignments.asReversed()) {
            val put = configure.instructions[index] as TwoRegisterInstruction
            configure.addInstruction(index + 1,
                "invoke-virtual {v${put.registerA}, v${put.registerB}}, $SINK_CONFIG->voidhackBindSourceBits($DEFAULT_AUDIO_SINK)V")
        }
        configClass.addQualityHelperMethod(
            name = "voidhackTryCreateBitPerfectTrack",
            parameters = listOf("Z", EXO_AUDIO_ATTRS, "I"),
            returnType = "Landroid/media/AudioTrack;",
            registers = 12,
            accessFlags = AccessFlags.PRIVATE.value,
            body = """
                move-object/from16 v7, p0
                iget-boolean v6, v7, $SINK_CONFIG->isInputPcm:Z
                if-eqz v6, :non_pcm_fallback
                if-nez p1, :fallback
                move-object/from16 v6, p2
                if-eqz v6, :fallback
                invoke-virtual {v6}, $EXO_AUDIO_ATTRS->getAudioAttributesV21()Landroid/media/AudioAttributes;
                move-result-object v0
                iget v1, v7, $SINK_CONFIG->outputSampleRate:I
                iget v2, v7, $SINK_CONFIG->outputChannelConfig:I
                iget v3, v7, $SINK_CONFIG->outputEncoding:I
                iget v4, v7, $SINK_CONFIG->bufferSize:I
                move/from16 v5, p3
                iget v6, v7, $sourceBits
                invoke-static/range {v0 .. v6}, $QUALITY_BIT_PERFECT->tryCreateBitPerfectAudioTrack(Landroid/media/AudioAttributes;IIIIII)Landroid/media/AudioTrack;
                move-result-object v0
                return-object v0
                :non_pcm_fallback
                invoke-static {}, $QUALITY_BIT_PERFECT->onNonPcmTrackOpening()V
                :fallback
                const/4 v0, 0x0
                return-object v0
            """,
        )
        createTrackMethod.addInstructionsWithLabels(
            0,
            """
                invoke-direct/range {p0 .. p3}, $SINK_CONFIG->voidhackTryCreateBitPerfectTrack(Z${EXO_AUDIO_ATTRS}I)Landroid/media/AudioTrack;
                move-result-object v0
                if-nez v0, :voidhack_return_bp
                goto :voidhack_native_track
                :voidhack_return_bp
                return-object v0
            """,
            ExternalLabel("voidhack_native_track", createTrackMethod.getInstruction(0)),
        )

        UsbSinkWriteNonBlockingV21.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $QUALITY_BIT_PERFECT->writeNonBlocking(Landroid/media/AudioTrack;Ljava/nio/ByteBuffer;I)I
                move-result v0
                return v0
            """,
        )

        val sinkClass = UsbSinkHandleBuffer.classDef
        sinkClass.addQualityHelperMethod(
            name = "voidhackHandleDirectOrReconfigure",
            parameters = listOf("Ljava/nio/ByteBuffer;", "J"),
            returnType = "I",
            registers = 9,
            accessFlags = AccessFlags.PRIVATE.value,
            body = """
                iget-object v0, p0, $DEFAULT_AUDIO_SINK->inputBuffer:Ljava/nio/ByteBuffer;
                if-nez v0, :check_usb_direct
                iget-object v0, p0, $DEFAULT_AUDIO_SINK->pendingConfiguration:$SINK_CONFIG
                if-nez v0, :check_usb_direct
                iget-object v0, p0, $DEFAULT_AUDIO_SINK->configuration:$SINK_CONFIG
                if-eqz v0, :check_usb_direct
                iget-boolean v1, v0, $SINK_CONFIG->isInputPcm:Z
                if-eqz v1, :check_usb_direct
                invoke-static {}, $QUALITY_BIT_PERFECT->consumeReconfigureRequest()Z
                move-result v0
                if-eqz v0, :check_usb_direct
                const/4 v0, 0x1
                iput-boolean v0, p0, $DEFAULT_AUDIO_SINK->audioTrackReconfiguring:Z
                invoke-virtual {p0}, $DEFAULT_AUDIO_SINK->flush()V
                :check_usb_direct
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                move-wide/from16 v2, p2
                invoke-static/range {v0 .. v3}, $USB_DIRECT_ENGINE->tryHandleBuffer(Ljava/lang/Object;Ljava/nio/ByteBuffer;J)I
                move-result v0
                return v0
            """,
        )
        val handleBufferMethod = UsbSinkHandleBuffer.method
        handleBufferMethod.addInstructionsWithLabels(
            0,
            """
                invoke-direct/range {p0 .. p3}, $DEFAULT_AUDIO_SINK->voidhackHandleDirectOrReconfigure(Ljava/nio/ByteBuffer;J)I
                move-result v0
                if-ltz v0, :voidhack_native_handle_buffer
                if-eqz v0, :voidhack_hb_false
                const/4 v0, 0x1
                return v0
                :voidhack_hb_false
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("voidhack_native_handle_buffer", handleBufferMethod.getInstruction(0)),
        )

        // 3. Userspace USB Direct lifecycle, playback clock, EOS, and AUDIO_BECOMING_NOISY suppression.
        val getPosMethod = UsbSinkGetCurrentPositionUs.method
        getPosMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $USB_DIRECT_ENGINE->isActiveForSink(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :voidhack_native_pos
                invoke-static {p0, p1}, $USB_DIRECT_ENGINE->getCurrentPositionUs(Ljava/lang/Object;Z)J
                move-result-wide v0
                return-wide v0
            """,
            ExternalLabel("voidhack_native_pos", getPosMethod.getInstruction(0)),
        )

        val hasPendingMethod = UsbSinkHasPendingData.method
        hasPendingMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $USB_DIRECT_ENGINE->tryHasPendingData(Ljava/lang/Object;)I
                move-result v0
                if-ltz v0, :voidhack_native_pending
                if-eqz v0, :voidhack_pending_false
                const/4 v0, 0x1
                return v0
                :voidhack_pending_false
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("voidhack_native_pending", hasPendingMethod.getInstruction(0)),
        )

        val isEndedMethod = UsbSinkIsEnded.method
        isEndedMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $USB_DIRECT_ENGINE->tryIsEnded(Ljava/lang/Object;)I
                move-result v0
                if-ltz v0, :voidhack_native_ended
                if-eqz v0, :voidhack_ended_false
                const/4 v0, 0x1
                return v0
                :voidhack_ended_false
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("voidhack_native_ended", isEndedMethod.getInstruction(0)),
        )

        val playToEosMethod = UsbSinkPlayToEndOfStream.method
        playToEosMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $USB_DIRECT_ENGINE->tryPlayToEndOfStream(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :voidhack_native_eos
                return-void
            """,
            ExternalLabel("voidhack_native_eos", playToEosMethod.getInstruction(0)),
        )

        UsbSinkPlay.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $USB_DIRECT_ENGINE->onSinkPlay(Ljava/lang/Object;)V",
        )

        UsbSinkPause.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $USB_DIRECT_ENGINE->onSinkPause(Ljava/lang/Object;)V",
        )

        UsbSinkReset.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $USB_DIRECT_ENGINE->onSinkReset(Ljava/lang/Object;)V",
        )

        UsbNoisyReceiverRegister.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $USB_DIRECT_ENGINE->onNoisyReceiverRegistered(Landroid/content/BroadcastReceiver;)V",
        )
        UsbNoisyReceiverUnregister.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $USB_DIRECT_ENGINE->onNoisyReceiverUnregistered(Landroid/content/BroadcastReceiver;)V",
        )

        val noisyClass = UsbNoisyReceiverOnReceive.classDef
        val noisyReceiveMethod = UsbNoisyReceiverOnReceive.method
        val nativeOnReceiveName = "voidhackNativeOnReceive"
        noisyReceiveMethod.name = nativeOnReceiveName
        noisyClass.addQualityHelperMethod(
            name = "onReceive",
            parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
            returnType = "V",
            registers = 4,
            accessFlags = AccessFlags.PUBLIC.value,
            body = """
                invoke-static {}, $USB_DIRECT_ENGINE->shouldSuppressBecomingNoisy()Z
                move-result v0
                if-eqz v0, :native
                return-void
                :native
                invoke-virtual {p0, p1, p2}, $NOISY_RECEIVER->$nativeOnReceiveName(Landroid/content/Context;Landroid/content/Intent;)V
                return-void
            """,
        )

        // 4. Suppress dual-renderer Apple Music Crossfade / AutoMix ONLY while USB Direct or
        //    Android 14+ USB Bit-Perfect is actively engaged, keeping gapless replaceStream()
        //    and non-USB crossfade intact and completing any in-flight crossfade cleanly.
        val fadeClass = FadeControlIsCrossFadeEnabled.classDef
        val handleMessageCall = FadeControlReset.method.instructions.first { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "handleMessage" &&
                ref.parameterTypes == listOf("I", "Ljava/lang/Object;") &&
                ref.returnType == "V"
        }
        val handleMessageMethod = (handleMessageCall as ReferenceInstruction).reference as MethodReference
        val invokeHandleMessage = if (handleMessageCall.opcode == Opcode.INVOKE_INTERFACE) {
            "invoke-interface"
        } else {
            "invoke-virtual"
        }

        fadeClass.addSuppressedFadeHelpers(invokeHandleMessage, handleMessageMethod.toString())

        val nativeIsCrossFadeEnabled = FadeControlIsCrossFadeEnabled.method
        val nativeIsCrossFadeEnabledName = "voidhackNativeIsCrossFadeEnabled"
        nativeIsCrossFadeEnabled.name = nativeIsCrossFadeEnabledName
        fadeClass.addQualityHelperMethod(
            name = "isCrossFadeEnabled",
            parameters = emptyList(),
            returnType = "Z",
            registers = 4,
            accessFlags = AccessFlags.PUBLIC.value,
            body = """
                invoke-virtual {p0}, $FADE_CONTROL->$nativeIsCrossFadeEnabledName()Z
                move-result v0
                if-eqz v0, :return_false
                iget-object v1, p0, $FADE_CONTROL->fadePhase:$FADE_PHASE
                sget-object v2, $FADE_PHASE->IDLE:$FADE_PHASE
                if-ne v1, v2, :return_true
                invoke-static {}, $QUALITY_MONITOR->shouldSuppressCrossFade()Z
                move-result v1
                if-eqz v1, :return_true
                :return_false
                const/4 v0, 0x0
                return v0
                :return_true
                const/4 v0, 0x1
                return v0
            """,
        )

        // The getter is also used by ExoMediaPlayer and PlayerTrackSelector. Only the playback
        // thread may reset renderers. Non-idle phases must reach doCrossFade and Exo's release.
        val update = UpdateFadeInPeriod.method
        val enabledIndex = update.instructions.indices.single {
            val ref = (update.instructions[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == AUDIO_FADE && ref.name == "isCrossFadeEnabled"
        }
        val control = (update.instructions[enabledIndex] as FiveRegisterInstruction).registerC
        update.replaceInstruction(
            enabledIndex,
            "invoke-static {v$control}, $FADE_CONTROL->voidhackCheckPlaybackFade($AUDIO_FADE)Z",
        )

        val nativeDoCrossFade = FadeControlDoCrossFade.method
        val nativeDoCrossFadeName = "voidhackNativeDoCrossFade"
        nativeDoCrossFade.name = nativeDoCrossFadeName
        fadeClass.addQualityHelperMethod(
            name = "doCrossFade",
            parameters = listOf(MEDIA_PERIOD_HOLDER, MEDIA_PERIOD_HOLDER, "J"),
            returnType = "V",
            registers = 6,
            accessFlags = AccessFlags.PUBLIC.value,
            body = """
                invoke-static {}, $QUALITY_MONITOR->shouldSuppressCrossFade()Z
                move-result v0
                if-eqz v0, :native
                invoke-direct {p0, p1, p2}, $FADE_CONTROL->voidhackCompleteSuppressedCrossFade(${MEDIA_PERIOD_HOLDER}${MEDIA_PERIOD_HOLDER})V
                return-void
                :native
                invoke-virtual/range {p0 .. p4}, $FADE_CONTROL->$nativeDoCrossFadeName(${MEDIA_PERIOD_HOLDER}${MEDIA_PERIOD_HOLDER}J)V
                return-void
            """,
        )
    }
}

internal fun MutableClass.addSuppressedFadeHelpers(invokeHandleMessage: String, handleMessageMethod: String) {
    addQualityHelperMethod(
        name = "voidhackCheckPlaybackFade",
        parameters = listOf(AUDIO_FADE),
        returnType = "Z",
        registers = 3,
        accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        body = """
            invoke-interface {p0}, $AUDIO_FADE->isCrossFadeEnabled()Z
            move-result v0
            if-nez v0, :done
            instance-of v1, p0, $FADE_CONTROL
            if-eqz v1, :done
            check-cast p0, $FADE_CONTROL
            invoke-direct {p0}, $FADE_CONTROL->voidhackCancelPendingPreFade()V
            :done
            return v0
        """,
    )

    addGuardedFadeMethod(
        name = "voidhackRestoreRendererVolumes",
        parameters = emptyList(),
        registers = 7,
        body = """
            iget-object v0, p0, $FADE_CONTROL->renderers:[$EXO_RENDERER
            if-eqz v0, :done
            array-length v1, v0
            const/4 v2, 0x0
            const/high16 v3, 0x3f800000
            invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;
            move-result-object v3
            :loop
            if-ge v2, v1, :done
            aget-object v4, v0, v2
            if-eqz v4, :next
            invoke-interface {v4}, $EXO_RENDERER->getTrackType()I
            move-result v5
            const/4 v4, 0x1
            if-ne v5, v4, :next
            aget-object v4, v0, v2
            invoke-interface {v4}, $EXO_RENDERER->getState()I
            move-result v5
            if-eqz v5, :next
            const/4 v5, 0x2
            $invokeHandleMessage {v4, v5, v3}, $handleMessageMethod
            goto :next
            move-exception v5
            :next
            add-int/lit8 v2, v2, 0x1
            goto :loop
            :done
            return-void
        """,
    )

    // Exo also polls when crossfade is off. Only a pending pre-fade needs a route query here.
    addGuardedFadeMethod(
        name = "voidhackCancelPendingPreFade",
        parameters = emptyList(),
        registers = 3,
        body = """
            iget-object v0, p0, $FADE_CONTROL->fadePhase:$FADE_PHASE
            sget-object v1, $FADE_PHASE->IDLE:$FADE_PHASE
            if-ne v0, v1, :done
            iget-boolean v0, p0, $FADE_CONTROL->transitionDataAvailable:Z
            if-nez v0, :check_route
            iget-boolean v0, p0, $FADE_CONTROL->isComputeTransitionJobExecuted:Z
            if-eqz v0, :done
            :check_route
            invoke-static {}, $QUALITY_MONITOR->shouldSuppressCrossFade()Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $FADE_CONTROL->reset()V
            goto :restore
            move-exception v0
            :restore
            invoke-direct {p0}, $FADE_CONTROL->voidhackRestoreRendererVolumes()V
            :done
            return-void
        """,
    )

    addGuardedFadeMethod(
        name = "voidhackCompleteSuppressedCrossFade",
        parameters = listOf(MEDIA_PERIOD_HOLDER, MEDIA_PERIOD_HOLDER),
        registers = 8,
        body = """
            iget-object v0, p0, $FADE_CONTROL->fadePhase:$FADE_PHASE
            sget-object v1, $FADE_PHASE->IDLE:$FADE_PHASE
            if-eq v0, v1, :done
            iget-object v0, p0, $FADE_CONTROL->renderers:[$EXO_RENDERER
            const/4 v1, 0x2
            if-eqz v0, :update_state
            array-length v2, v0
            if-eqz p1, :fade_in
            invoke-virtual {p1}, $MEDIA_PERIOD_HOLDER->getRendererIdx()I
            move-result v3
            if-ltz v3, :fade_in
            if-ge v3, v2, :fade_in
            aget-object v3, v0, v3
            if-eqz v3, :fade_in
            const/4 v4, 0x0
            invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;
            move-result-object v4
            $invokeHandleMessage {v3, v1, v4}, $handleMessageMethod
            goto :fade_in
            move-exception v4
            :fade_in
            if-eqz p2, :update_state
            invoke-virtual {p2}, $MEDIA_PERIOD_HOLDER->getRendererIdx()I
            move-result v3
            if-ltz v3, :update_state
            if-ge v3, v2, :update_state
            aget-object v3, v0, v3
            if-eqz v3, :update_state
            const/high16 v4, 0x3f800000
            invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;
            move-result-object v4
            $invokeHandleMessage {v3, v1, v4}, $handleMessageMethod
            goto :update_state
            move-exception v4
            :update_state
            const/high16 v0, 0x3f800000
            iput v0, p0, $FADE_CONTROL->fadeInLevel:F
            const/4 v0, 0x0
            iput v0, p0, $FADE_CONTROL->fadeOutLevel:F
            sget-object v0, $FADE_PHASE->COMPLETED:$FADE_PHASE
            iput-object v0, p0, $FADE_CONTROL->fadePhase:$FADE_PHASE
            :done
            return-void
        """,
    )
}

private fun MutableClass.addGuardedFadeMethod(name: String, parameters: List<String>, registers: Int, body: String) {
    addQualityHelperMethod(name, parameters, "V", registers, AccessFlags.PRIVATE.value, body)
    // Inline smali returns only instructions. Attach a real DEX handler to each guarded
    // reset/volume call so a renderer exception cannot prevent COMPLETED from being set.
    val impl = methods.single { it.name == name }.implementation!!
    val code = impl.instructions
    for (handler in code.indices.filter { code[it].opcode == Opcode.MOVE_EXCEPTION }) {
        val call = handler - 2
        val target = (code[call] as ReferenceInstruction).reference as MethodReference
        check(code[handler - 1].opcode == Opcode.GOTO && target.name in listOf("reset", "handleMessage"))
        impl.addCatch("Ljava/lang/Exception;", impl.newLabelForIndex(call),
            impl.newLabelForIndex(call + 1), impl.newLabelForIndex(handler))
    }
}
