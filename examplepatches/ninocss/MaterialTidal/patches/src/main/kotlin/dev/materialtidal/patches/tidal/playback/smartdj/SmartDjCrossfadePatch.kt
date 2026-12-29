package dev.materialtidal.patches.tidal.playback.smartdj

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.CROSSFADE_CONFIG_CLASS
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.MATERIAL_YOU_CONFIG_CLASS
import dev.materialtidal.patches.shared.SMART_DJ_BRIDGE_CLASS
import dev.materialtidal.patches.shared.SMART_DJ_CONFIG_CLASS
import dev.materialtidal.patches.tidal.playback.crossfade.CrossfadeRuntimeHookHelper
import dev.materialtidal.patches.tidal.playback.crossfade.replaceBridgeMethod

private val SMART_DJ_STYLE_CHOICES = mapOf(
    "Auto (Recommended)" to 0,
    "Club Bass-Swap" to 1,
    "Filter Sweep" to 2,
    "Echo-Out & Cut" to 3,
)

private val SMART_DJ_DURATION_CHOICES = mapOf(
    "4 seconds" to 4,
    "6 seconds" to 6,
    "8 seconds (Recommended)" to 8,
    "10 seconds" to 10,
    "12 seconds" to 12,
)

private val SMART_DJ_STEM_MODE_CHOICES = mapOf(
    "Off (Default)" to 0,
    "DSP Vocal Isolation (Zero Download)" to 1,
    "Local AI Stem Server (HTTP, DSP fallback)" to 2,
)

@Suppress("unused")
val smartDjCrossfadePatch = patch(
    name = "Smart DJ (AutoMix)",
    description = "DSP transitions with bass swaps, filter sweeps, Echo-Out, silence trimming, and optional BPM/key sync.",
    default = false,
) {
    category("Audio")
    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val mixStyleOption by intOption(
        key = "smartDjMixStyle",
        default = 0,
        values = SMART_DJ_STYLE_CHOICES,
        title = "Mix style",
        description = "Transition style; Auto picks Bass-Swap, Filter Sweep, or Echo-Out per pair.",
        required = true,
    )

    val baseDurationOption by intOption(
        key = "smartDjBaseDuration",
        default = 8,
        values = SMART_DJ_DURATION_CHOICES,
        title = "Base transition duration",
        description = "Target overlap length in seconds; Smart DJ adapts it dynamically.",
        required = true,
    )

    val bassSwapOption by booleanOption(
        key = "smartDjBassSwap",
        default = true,
        title = "Stage 1 · EQ Bass-Swap & filter DSP",
        description = "Real-time bass handoff, filter sweeps, Echo-Out, and soft-clip limiting per deck.",
        required = true,
    )

    val silenceTrimOption by booleanOption(
        key = "smartDjSilenceTrim",
        default = true,
        title = "Stage 1 · Silence & outro/intro trimming",
        description = "Analyze intro/outro energy to skip silence and overlap fade-outs.",
        required = true,
    )

    val preserveGaplessAlbumsOption by booleanOption(
        key = "smartDjPreserveGaplessAlbums",
        default = true,
        title = "Stage 1 · Keep albums gapless",
        description = "Keep consecutive tracks from the same album gapless without effects.",
        required = true,
    )

    val beatKeyEngineOption by booleanOption(
        key = "smartDjBeatKeyEngine",
        default = false,
        title = "Stage 2 (Optional) · BPM & Camelot Key analysis",
        description = "On-device BPM, beat phase, and Camelot (1A–12B) key detection.",
        required = true,
    )

    val tempoSyncOption by booleanOption(
        key = "smartDjTempoSync",
        default = false,
        title = "Stage 2 (Optional) · Smooth Tempo-Sync (±6%)",
        description = "Match incoming tempo up to ±6% while preserving pitch (requires BPM & Key).",
        required = true,
    )

    val stemModeOption by intOption(
        key = "smartDjStemIsolationMode",
        default = 0,
        values = SMART_DJ_STEM_MODE_CHOICES,
        title = "Stage 3 (Optional) · Vocal & stem blending",
        description = "Avoid vocal clashes via Mid/Side DSP ducking or a local AI stem server.",
        required = true,
    )

    val stemServerUrlOption by stringOption(
        key = "smartDjLocalStemServerUrl",
        default = "",
        title = "Stage 3 (Optional) · Local AI stem server URL",
        description = "Optional HTTP(S) endpoint for HTDemucs stem analysis (Local AI Stem Server mode).",
        required = false,
    )

    execute {
        val baseDuration = baseDurationOption ?: 8

        // 1. Mark Smart DJ installed & patch build-time defaults into SmartDjConfig.
        val myCfgClass = mutableClassDefBy(MATERIAL_YOU_CONFIG_CLASS)
        val isLegacyInstalled = myCfgClass.methods.single { it.name == "isCrossfadePatchInstalled" }
            .implementation?.instructions?.any { insn ->
                insn is NarrowLiteralInstruction && insn.narrowLiteral == 1
            } == true

        myCfgClass.methods.single { it.name == "isSmartDjPatchInstalled" }.returnEarly(true)
        mutableClassDefBy(SMART_DJ_CONFIG_CLASS).apply {
            methods.single { it.name == "defaultSmartDjEnabled" }.returnEarly(true)
            methods.single { it.name == "defaultMixStyle" }.returnEarly(mixStyleOption ?: 0)
            methods.single { it.name == "defaultBaseDurationSeconds" }.returnEarly(baseDuration)
            methods.single { it.name == "defaultBassSwapDspEnabled" }.returnEarly(bassSwapOption ?: true)
            methods.single { it.name == "defaultSilenceTrimEnabled" }.returnEarly(silenceTrimOption ?: true)
            methods.single { it.name == "defaultPreserveGaplessAlbums" }.returnEarly(preserveGaplessAlbumsOption ?: true)
            methods.single { it.name == "defaultBeatKeyEngineEnabled" }.returnEarly(beatKeyEngineOption ?: false)
            methods.single { it.name == "defaultTempoSyncEnabled" }.returnEarly(tempoSyncOption ?: false)
            methods.single { it.name == "defaultStemIsolationMode" }.returnEarly(stemModeOption ?: 0)
            methods.single { it.name == "defaultLocalStemServerUrl" }.returnEarly(stemServerUrlOption?.trim().orEmpty())
        }

        // If Legacy Crossfade is NOT installed (standalone mode), arm CrossfadeConfig default duration.
        if (!isLegacyInstalled) {
            mutableClassDefBy(CROSSFADE_CONFIG_CLASS)
                .methods.single { it.name == "getDefaultDurationSeconds" }
                .returnEarly(baseDuration)
        }

        // 2. Ensure shared dual-player Crossfade base hooks are installed (idempotent!).
        val resolved = CrossfadeRuntimeHookHelper.ensureBaseCrossfadeHooks()

        // 3. Hook DefaultAudioSink.setOutputBuffer(ByteBuffer)V for real-time per-deck PCM DSP.
        DefaultAudioSinkSetOutputBufferFingerprint.matchSingle().method.let { m ->
            val insns = m.instructions
            val putIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.IPUT_OBJECT &&
                    ((insn as ReferenceInstruction).reference as FieldReference).let { ref ->
                        ref.name == "outputBuffer" && ref.type == "Ljava/nio/ByteBuffer;"
                    }
            }
            if (putIdx < 0) {
                throw PatchException("Could not find outputBuffer iput-object in DefaultAudioSink.setOutputBuffer")
            }
            val putInsn = m.getInstruction(putIdx) as TwoRegisterInstruction
            val bufReg = putInsn.registerA
            val sinkReg = putInsn.registerB
            if (bufReg > 15 || sinkReg > 15) {
                throw PatchException("Unexpected high registers in DefaultAudioSink.setOutputBuffer (sink=v$sinkReg, buf=v$bufReg)")
            }
            m.addInstructions(
                putIdx,
                """
                    invoke-static { v$sinkReg, v$bufReg }, $SMART_DJ_BRIDGE_CLASS->processAudioSinkOutputBuffer(Ljava/lang/Object;Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;
                    move-result-object v$bufReg
                """.trimIndent(),
            )
        }

        // 4. Hook DefaultAudioSink.flush()V and release()V to reset deck DSP state cleanly.
        for (fp in listOf(DefaultAudioSinkFlushFingerprint, DefaultAudioSinkReleaseFingerprint)) {
            fp.matchSingle().method.let { m ->
                val p0 = m.p0Register
                m.addInstructions(
                    0,
                    "invoke-static/range { v$p0 .. v$p0 }, $SMART_DJ_BRIDGE_CLASS->onAudioSinkReset(Ljava/lang/Object;)V",
                )
            }
        }

        // 5. Hook canCrossfade(track)Z to kick off background pre-analysis for upcoming tracks.
        resolved.canCrossfadeMethod.let { m ->
            val p1Reg = m.p0Register + 1
            if (p1Reg > 15) {
                throw PatchException("Expected p1 <= 15 in ${m.definingClass}.${m.name}, got v$p1Reg")
            }
            m.addInstructions(
                0,
                """
                    iget-object v0, v$p1Reg, ${resolved.c5bTrackIdField}
                    invoke-static { v0 }, $SMART_DJ_BRIDGE_CLASS->onUpcomingTrackCandidate(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }

        // 6. Hook CrossfadeSession.<init> right before storing durationMs to apply dynamic blend length.
        resolved.sessionInitMethod.let { m ->
            val putDurIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.IPUT_WIDE &&
                    ((insn as ReferenceInstruction).reference as FieldReference) == resolved.sessionDurationField
            }
            if (putDurIdx < 0) {
                throw PatchException("Could not find ${resolved.sessionDurationField} iput-wide in ${m.definingClass}.<init>")
            }
            val putDurInsn = m.getInstruction(putDurIdx) as TwoRegisterInstruction
            val durReg = putDurInsn.registerA
            val trackReg = m.p0Register + 2
            if (durReg > 14 || trackReg > 15) {
                throw PatchException("Unexpected high registers in ${m.definingClass}.<init> (dur=v$durReg, track=v$trackReg)")
            }
            m.addInstructions(
                putDurIdx,
                """
                    invoke-static { v$durReg, v${durReg + 1}, v$trackReg }, $SMART_DJ_BRIDGE_CLASS->resolveSessionDurationMsObj(JLjava/lang/Object;)J
                    move-result-wide v$durReg
                """.trimIndent(),
            )
        }

        // 7. Hook CrossfadeController.stopSession(Z)V to clean up active DSP roles & tempo-sync.
        resolved.stopSessionMethod.let { m ->
            m.addInstructions(
                0,
                "invoke-static {}, $SMART_DJ_BRIDGE_CLASS->onCrossfadeEnded()V",
            )
        }

        // 8. Wire SmartDjTidalBridge native* methods (player wrapper unwrap, OAuth credentials, trackId).
        val bridgeClass = mutableClassDefBy(SMART_DJ_BRIDGE_CLASS)
        val wrapperClass = mutableClassDefBy(resolved.exoPlayerWrapperType)
        val wrapperExoField = wrapperClass.instanceFields.firstOrNull {
            it.type == "Landroidx/media3/exoplayer/ExoPlayer;"
        } ?: throw PatchException("Could not resolve ExoPlayer field on ${resolved.exoPlayerWrapperType}")

        replaceBridgeMethod(
            bridgeClass,
            "nativeExtractTrackId",
            """
                if-nez p0, :non_null
                const/4 v0, 0x0
                return-object v0
                :non_null
                check-cast p0, ${resolved.c5bType}
                iget-object v0, p0, ${resolved.c5bTrackIdField}
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeSetPlayerSpeed",
            """
                if-nez p0, :non_null
                return-void
                :non_null
                check-cast p0, ${resolved.exoPlayerWrapperType}
                iget-object v0, p0, $wrapperExoField
                if-nez v0, :has_exo
                return-void
                :has_exo
                invoke-interface { v0, p1 }, Landroidx/media3/common/Player;->setPlaybackSpeed(F)V
                return-void
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeSeekPlayer",
            """
                if-nez p0, :non_null
                return-void
                :non_null
                check-cast p0, ${resolved.exoPlayerWrapperType}
                iget-object v0, p0, $wrapperExoField
                if-nez v0, :has_exo
                return-void
                :has_exo
                invoke-interface { v0, p1, p2 }, Landroidx/media3/common/Player;->seekTo(J)V
                return-void
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeGetPlayerPositionMs",
            """
                if-nez p0, :non_null
                const-wide/16 v0, -0x1
                return-wide v0
                :non_null
                check-cast p0, ${resolved.exoPlayerWrapperType}
                iget-object v0, p0, $wrapperExoField
                if-nez v0, :has_exo
                const-wide/16 v0, -0x1
                return-wide v0
                :has_exo
                invoke-interface { v0 }, Landroidx/media3/common/Player;->getCurrentPosition()J
                move-result-wide v0
                return-wide v0
            """,
        )

        // Active track ID lookup (self-contained, zero dependency on WaveformSeekbarPatch)
        val audioPlayerClass = SmartDjAudioPlayerSwitchFingerprint.matchSingle().classDef
        val audioSingletonMethod = SmartDjAudioPlayerSingletonFingerprint.matchSingle().method
        val audioItdField = audioPlayerClass.fields.single { it.name == "l" }
        val itdClass = mutableClassDefBy(audioItdField.type)
        val itdGetPlayQueue = itdClass.methods.single { it.name == "getPlayQueue" }
        val playQueueClass = mutableClassDefBy(itdGetPlayQueue.returnType)
        val queueGetCurrentItem = playQueueClass.methods.single { it.name == "getCurrentItem" }
        val queueItemClass = mutableClassDefBy(queueGetCurrentItem.returnType)
        val itemGetMediaParent = queueItemClass.methods.single { it.name == "getMediaItemParent" }

        val invokeItdOp = if (AccessFlags.INTERFACE.isSet(itdClass.accessFlags)) "invoke-interface" else "invoke-virtual"
        val invokeQueueOp = if (AccessFlags.INTERFACE.isSet(playQueueClass.accessFlags)) "invoke-interface" else "invoke-virtual"
        val invokeItemOp = if (AccessFlags.INTERFACE.isSet(queueItemClass.accessFlags)) "invoke-interface" else "invoke-virtual"

        replaceBridgeMethod(
            bridgeClass,
            "nativeGetActiveTrackId",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                if-eqz v0, :none
                iget-object v0, v0, $audioItdField
                if-eqz v0, :none
                $invokeItdOp { v0 }, $itdGetPlayQueue
                move-result-object v0
                if-eqz v0, :none
                $invokeQueueOp { v0 }, $queueGetCurrentItem
                move-result-object v0
                if-eqz v0, :none
                $invokeItemOp { v0 }, $itemGetMediaParent
                move-result-object v0
                if-eqz v0, :none
                invoke-virtual { v0 }, Lcom/aspiro/wamp/model/MediaItemParent;->getMediaItem()Lcom/aspiro/wamp/model/MediaItem;
                move-result-object v0
                if-eqz v0, :none
                invoke-virtual { v0 }, Lcom/aspiro/wamp/model/MediaItem;->getIdAsString()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // OAuth credentials & country code lookup (self-contained, zero dependency on WaveformSeekbarPatch)
        val appGetDiMethod = mutableClassDefBy("Lcom/aspiro/wamp/App;").methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "applicationComponent"
                } == true
        } ?: throw PatchException("Could not resolve App.applicationComponent getter for Smart DJ auth")
        val appDiInterfaceType = appGetDiMethod.returnType

        val castCredsMethod = SmartDjCastCredentialsHelperFingerprint.matchSingle().method
        val hh4Type = castCredsMethod.parameterTypes[0].toString()
        val s81Type = castCredsMethod.returnType
        val s81UnwrapMethod = mutableClassDefBy(s81Type).methods.single {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                !it.name.startsWith("<") &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "Ljava/lang/Object;"
        }
        val hbaClass = classDefByOrNull { cd ->
            cd.interfaces.contains(appDiInterfaceType) &&
                cd.methods.any { m -> m.parameterTypes.isEmpty() && m.returnType == hh4Type } &&
                cd.methods.any { m ->
                    m.parameterTypes.isEmpty() &&
                        m.returnType.startsWith("L") &&
                        mutableClassDefByOrNull(m.returnType)?.methods?.any { it.name == "getSessionFromToken" } == true
                }
        } ?: throw PatchException("Could not resolve TIDAL DI component implementing $appDiInterfaceType for Smart DJ auth")
        val hbaType = hbaClass.type
        val hbaGetCredsMethod = hbaClass.methods.single {
            it.parameterTypes.isEmpty() && it.returnType == hh4Type
        }
        val hbaGetUserMgrMethod = hbaClass.methods.firstOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType.startsWith("L") &&
                mutableClassDefByOrNull(m.returnType)?.methods?.any { it.name == "getSessionFromToken" } == true
        } ?: throw PatchException("Could not resolve UserManager getter in $hbaType")
        val tfjGetSessionMethod = mutableClassDefBy(hbaGetUserMgrMethod.returnType).methods.single {
            it.parameterTypes.isEmpty() && it.returnType == "Lcom/tidal/android/user/session/data/Session;"
        }

        replaceBridgeMethod(
            bridgeClass,
            "nativeGetAccessToken",
            buildCredGetterSmali(appGetDiMethod, hbaType, hbaGetCredsMethod, castCredsMethod, s81UnwrapMethod, "g"),
        )
        replaceBridgeMethod(
            bridgeClass,
            "nativeGetClientToken",
            buildCredGetterSmali(appGetDiMethod, hbaType, hbaGetCredsMethod, castCredsMethod, s81UnwrapMethod, "a"),
        )
        replaceBridgeMethod(
            bridgeClass,
            "nativeGetCountryCode",
            """
                invoke-static {}, Lcom/aspiro/wamp/App${'$'}a;->a()Lcom/aspiro/wamp/App;
                move-result-object v0
                invoke-virtual { v0 }, $appGetDiMethod
                move-result-object v0
                check-cast v0, $hbaType
                invoke-virtual { v0 }, $hbaGetUserMgrMethod
                move-result-object v0
                if-eqz v0, :fallback
                invoke-interface { v0 }, $tfjGetSessionMethod
                move-result-object v0
                if-eqz v0, :fallback
                invoke-virtual { v0 }, Lcom/tidal/android/user/session/data/Session;->getCountryCode()Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :fallback
                return-object v0
                :fallback
                const-string v0, "US"
                return-object v0
            """,
        )
    }
}

private fun buildCredGetterSmali(
    appGetDiMethod: Any,
    hbaType: String,
    hbaGetCredsMethod: Any,
    castCredsMethod: Any,
    s81UnwrapMethod: Any,
    credFieldName: String,
): String = """
    invoke-static {}, Lcom/aspiro/wamp/App${'$'}a;->a()Lcom/aspiro/wamp/App;
    move-result-object v0
    invoke-virtual { v0 }, $appGetDiMethod
    move-result-object v0
    check-cast v0, $hbaType
    invoke-virtual { v0 }, $hbaGetCredsMethod
    move-result-object v0
    invoke-static { v0 }, $castCredsMethod
    move-result-object v0
    if-eqz v0, :no_creds
    invoke-virtual { v0 }, $s81UnwrapMethod
    move-result-object v0
    check-cast v0, Lcom/tidal/sdk/auth/model/Credentials;
    if-eqz v0, :no_creds
    iget-object v0, v0, Lcom/tidal/sdk/auth/model/Credentials;->$credFieldName:Ljava/lang/String;
    return-object v0
    :no_creds
    const/4 v0, 0x0
    return-object v0
"""
