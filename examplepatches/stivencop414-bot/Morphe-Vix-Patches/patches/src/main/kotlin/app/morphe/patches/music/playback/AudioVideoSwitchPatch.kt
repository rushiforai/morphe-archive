package app.morphe.patches.music.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.music.aidj.aiDjBridgePatch
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addCatchAllToMoveException
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val AUDIO_VIDEO_SWITCH_VIEW =
    "Lcom/google/android/apps/youtube/music/player/audiovideoswitcher/ui/AudioVideoSwitcherToggleView;"

internal object MusicAllowExclusiveAudioPlaybackFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.CHECK_CAST,
        Opcode.IF_NEZ,
        Opcode.IGET_OBJECT,
        Opcode.CHECK_CAST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
    ),
)

internal object MusicExternalAudioRestrictionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L"), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        methodCall(
            smali = "Lj$/util/concurrent/ConcurrentHashMap;->keySet()Ljava/util/Set;",
            location = MatchAfterWithin(7),
        ),
        methodCall(
            smali = "Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;",
            location = MatchAfterWithin(2),
        ),
        methodCall(
            smali = "Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z",
            location = MatchAfterWithin(4),
        ),
        methodCall(
            smali = "Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z",
            location = MatchAfterWithin(6),
        ),
    ),
)

internal object MusicPlaybackModeStateEnumFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("ATV_PREFERRED_USER_TRIGGERED", "OMV_PREFERRED_USER_TRIGGERED"),
)

internal object MusicAudioVideoToggleFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "this", returnType = "Z", parameters = emptyList()),
        methodCall(returnType = { MusicPlaybackModeStateEnumFingerprint.originalClassDef.type }, parameters = emptyList()),
        methodCall(returnType = "V", parameters = { listOf(MusicPlaybackModeStateEnumFingerprint.originalClassDef.type) }),
        string("Failed to update user last selected audio"),
    ),
)

internal object MusicAudioVideoUnavailableFingerprint : Fingerprint(
    classFingerprint = MusicAudioVideoToggleFingerprint,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "av_switch_video_unavailable"),
    ),
)

internal object MusicAudioVideoSwitchSetAvailableFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(
            definingClass = AUDIO_VIDEO_SWITCH_VIEW,
            name = "setAlpha",
            parameters = listOf("F"),
            returnType = "V",
        ),
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = AUDIO_VIDEO_SWITCH_VIEW,
            type = "Z",
        ),
    ),
)

internal object MusicAudioVideoSwitchIconTintFingerprint : Fingerprint(
    definingClass = AUDIO_VIDEO_SWITCH_VIEW,
    returnType = "Landroid/content/res/ColorStateList;",
    parameters = listOf("Z"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            type = "Z",
        ),
    ),
)

@Suppress("unused")
val musicAudioVideoSwitchPatch = patch(
    name = "Enable audio/video switch and exclusive audio",
    description = "Enables switching between Song (audio) and Music Video without Premium paywalls " +
        "(including on free accounts where YouTube omits linked video counterparts), unlocks exclusive " +
        "audio-only playback, and prevents audio-only restriction aborts.",
    default = true,
) {
    category("Player")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch, aiDjBridgePatch)
    extendWith(::patchLabMusicAvSwitchDex)

    execute {
        // 1. Unlock exclusive audio playback & native audio-only preferences.
        MusicAllowExclusiveAudioPlaybackFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isAudioVideoSwitch()Z
                    move-result v0
                    if-eqz v0, :orig_exclusive
                    const/4 v0, 0x1
                    return v0
                    :orig_exclusive
                    nop
                """.trimIndent(),
            )
        }

        // 2. Prevent audio-only restriction aborts.
        MusicExternalAudioRestrictionFingerprint.let { match ->
            val moveResultIdx = match.instructionMatches[1].index
            val reg = (match.method.instructions.elementAt(moveResultIdx) as OneRegisterInstruction).registerA
            match.method.addInstructions(
                moveResultIdx + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->filterExternalAudioRestriction(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // 3. Keep the Song/Video toggle pill bright and active instead of dimmed on free accounts.
        MusicAudioVideoSwitchSetAvailableFingerprint.let { match ->
            val setAlphaIdx = match.instructionMatches.first().index
            val call = match.method.instructions.elementAt(setAlphaIdx) as FiveRegisterInstruction
            val alphaReg = call.registerD
            match.method.addInstructions(
                setAlphaIdx,
                """
                    invoke-static/range { v$alphaReg .. v$alphaReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->effectiveSwitchAlpha(F)F
                    move-result v$alphaReg
                """.trimIndent(),
            )
        }

        MusicAudioVideoSwitchIconTintFingerprint.let { match ->
            val igetIdx = match.instructionMatches.first().index
            val reg = (match.method.instructions.elementAt(igetIdx) as TwoRegisterInstruction).registerA
            match.method.addInstructions(
                igetIdx + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->effectiveSwitchAvailable(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // 4. Intercept both AudioVideoToggle (d) and AudioVideoUnavailable (c) to resolve and play
        //    the Song <-> Video counterpart on free accounts seamlessly.
        MusicAudioVideoToggleFingerprint.let { match ->
            val dispatcherCls = match.classDef
            val modeStateType = MusicPlaybackModeStateEnumFingerprint.originalClassDef.type
            val getStateRef = match.instructionMatches[1].methodReference
            val stateProviderType = getStateRef.definingClass
            val stateProviderField = dispatcherCls.fields.firstOrNull { it.type == stateProviderType }
                ?: throw PatchException("Missing state provider field of type $stateProviderType on ${dispatcherCls.type}")
            val contextField = dispatcherCls.fields.firstOrNull { it.type == "Landroid/content/Context;" }
                ?: throw PatchException("Missing Context field on ${dispatcherCls.type}")

            // Find the static isAudioMode(modeStateType)Z call right after getState() inside toggle method.
            val toggleInsns = match.method.instructions.toList()
            val getStateIdx = match.instructionMatches[1].index
            val isAudioRef = toggleInsns.drop(getStateIdx + 1).firstOrNull { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    insn.getReference<MethodReference>()?.let { mr ->
                        mr.definingClass == stateProviderType &&
                            mr.returnType == "Z" &&
                            mr.parameterTypes.size == 1 &&
                            mr.parameterTypes[0].toString() == modeStateType
                    } == true
            }?.getReference<MethodReference>()
                ?: throw PatchException("Could not find static isAudioMode($modeStateType)Z in ${dispatcherCls.type}")

            val helperName = "patchlab_tryAvSwitch"
            dispatcherCls.methods.add(
                ImmutableMethod(
                    dispatcherCls.type,
                    helperName,
                    listOf(ImmutableMethodParameter(dispatcherCls.type, null, null)),
                    "Z",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(6),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            :try_start
                            invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isAudioVideoSwitch()Z
                            move-result v0
                            if-eqz v0, :fallback
                            iget-object v0, p0, ${dispatcherCls.type}->${contextField.name}:Landroid/content/Context;
                            iget-object v1, p0, ${dispatcherCls.type}->${stateProviderField.name}:$stateProviderType
                            invoke-virtual { v1 }, $stateProviderType->${getStateRef.name}()$modeStateType
                            move-result-object v1
                            invoke-static { v1 }, $stateProviderType->${isAudioRef.name}($modeStateType)Z
                            move-result v4
                            const-string v1, ""
                            const-string v2, ""
                            const-string v3, ""
                            invoke-static { v0, v1, v2, v3, v4 }, $PATCHLAB_MUSIC_AVSWITCH_DESCRIPTOR->handleSwitchTap(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Z
                            move-result v0
                            return v0
                            :catch_all
                            move-exception v0
                            :fallback
                            const/4 v0, 0x0
                            return v0
                        """.trimIndent(),
                    )
                    addCatchAllToMoveException()
                },
            )

            // Hook AudioVideoToggleFingerprint (d)
            match.method.apply {
                requireLocalRegisters(1)
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, ${dispatcherCls.type}->$helperName(${dispatcherCls.type})Z
                        move-result v0
                        if-eqz v0, :stock_toggle
                        return-void
                        :stock_toggle
                        nop
                    """.trimIndent(),
                )
            }

            // Hook AudioVideoUnavailableFingerprint (c)
            MusicAudioVideoUnavailableFingerprint.method.apply {
                requireLocalRegisters(1)
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, ${dispatcherCls.type}->$helperName(${dispatcherCls.type})Z
                        move-result v0
                        if-eqz v0, :stock_unavail
                        return-void
                        :stock_unavail
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}
