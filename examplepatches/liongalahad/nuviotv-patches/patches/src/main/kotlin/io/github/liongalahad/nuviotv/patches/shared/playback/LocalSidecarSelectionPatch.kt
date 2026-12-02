package io.github.liongalahad.nuviotv.patches.shared.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.liongalahad.nuviotv.patches.settings.hub.settingsUiPatch
import io.github.liongalahad.nuviotv.patches.shared.Constants.NUVIO_COMPATIBILITY

private const val PREFERRED_NONE = "AUTO_SUB stop: preferred=none"
private const val NO_FORCED_MATCH = "AUTO_SUB stop: forced subtitles requested but no forced match found"
private const val ADDON_ALREADY_SELECTED = "AUTO_SUB stop: matching addon already selected (primary match)"
private const val INTERNAL_PICK = "AUTO_SUB pick internal index="
private const val SECONDARY_WAIT = "AUTO_SUB defer: internal match is secondary target pos="
private const val NO_ADDON_MATCH = "AUTO_SUB no addon match for targets="
private const val DISABLE_NON_FORCED = "AUTO_SUB forced: disabling non-forced subtitle while addons load"
private const val SUBTITLE = "Lcom/nuvio/tv/domain/model/Subtitle;"
private const val STATE_FLOW = "Lkotlinx/coroutines/flow/MutableStateFlow;"
private const val LIST = "Ljava/util/List;"
private const val RUNTIME =
    "Lio/github/liongalahad/nuviotv/extension/shared/playback/LocalSidecarSelection;"

private object NativeSubtitleSelectionFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "AUTO_SUB stop: user explicitly selected current subtitle",
        PREFERRED_NONE, NO_FORCED_MATCH, ADDON_ALREADY_SELECTED,
        INTERNAL_PICK, SECONDARY_WAIT, NO_ADDON_MATCH
    ),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 1
    }
)

/** Intervenes only after the native normal-mode language selection exhausts its choices. */
internal val localSidecarSelectionPatch = bytecodePatch {
    compatibleWith(NUVIO_COMPATIBILITY)
    dependsOn(settingsUiPatch)
    execute {
        NativeSubtitleSelectionFingerprint.matchAll(1..1)
        NativeSubtitleSelectionFingerprint.method.apply {
            val controller = parameterTypes.single().toString()
            val instructions = implementation!!.instructions
            fun stringIndex(label: String) = instructions.withIndex().single { (_, instruction) ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == label
            }.index
            fun methodAt(index: Int) =
                (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            fun fieldAt(index: Int) =
                (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference

            val flagsIndex = stringIndex(PREFERRED_NONE) - 1
            val chosenFlag = checkNotNull(fieldAt(flagsIndex))
            check(instructions[flagsIndex].opcode == Opcode.IPUT_BOOLEAN &&
                chosenFlag.definingClass == controller && chosenFlag.type == "Z")

            val pickIndex = stringIndex(INTERNAL_PICK)
            val selector = (pickIndex + 1..minOf(pickIndex + 12, instructions.lastIndex))
                .mapNotNull(::methodAt).single {
                    it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(controller, "I")
                }

            val secondaryIndex = stringIndex(SECONDARY_WAIT)
            val addonLoadingBranch = instructions[secondaryIndex - 2]
            check(instructions[secondaryIndex - 1].opcode == Opcode.NEW_INSTANCE &&
                addonLoadingBranch.opcode == Opcode.IF_EQZ)
            val addonLoadingRegister = (addonLoadingBranch as OneRegisterInstruction).registerA

            val selectedAddonRegister = (stringIndex(NO_FORCED_MATCH) + 1 until stringIndex(ADDON_ALREADY_SELECTED))
                .filter { index ->
                    methodAt(index)?.let {
                        it.definingClass == SUBTITLE && it.name == "getLang" && it.parameterTypes.isEmpty()
                    } == true
                }.map { index ->
                    when (val instruction = instructions[index]) {
                        is FiveRegisterInstruction -> instruction.registerC
                        is RegisterRangeInstruction -> instruction.startRegister
                        else -> error("No receiver register on selected add-on subtitle getter")
                    }
                }.distinct().single()

            // Use the same native state and track snapshot as the language selector. The
            // player APK relocates Media3's collection types, so its published ABI differs.
            val stateFlow = instructions.indices.mapNotNull(::fieldAt).distinct().single {
                it.definingClass == controller && it.type == STATE_FLOW
            }
            val firstTrackLookup = instructions.indices.first { methodAt(it)?.name == "getOrNull" }
            val trackList = checkNotNull(fieldAt(firstTrackLookup - 1))
            val selectedTrack = checkNotNull(fieldAt(firstTrackLookup - 3))
            val playerState = trackList.definingClass
            check(trackList.type == LIST && selectedTrack.type == "I" &&
                selectedTrack.definingClass == playerState &&
                instructions[firstTrackLookup - 2].opcode == Opcode.IF_LTZ)

            val forcedField = checkNotNull(fieldAt(stringIndex(DISABLE_NON_FORCED) - 3))
            val trackInfo = forcedField.definingClass
            check(forcedField.type == "Z")
            val internalLookup = instructions.indices.first { index ->
                index > firstTrackLookup && methodAt(index)?.let {
                    it.definingClass == LIST && it.name == "get"
                } == true
            }
            // The first regular track lookup reads language, label and ID consecutively
            // for the native language matcher.
            val language = checkNotNull(fieldAt(internalLookup + 4))
            val trackId = checkNotNull(fieldAt(internalLookup + 6))
            check(language.definingClass == trackInfo && trackId.definingClass == trackInfo &&
                language.type == "Ljava/lang/String;" && trackId.type == language.type)

            val noMatch = stringIndex(NO_ADDON_MATCH)
            val log = (noMatch + 1..minOf(noMatch + 9, instructions.lastIndex)).first { index ->
                methodAt(index)?.let { it.definingClass == "Landroid/util/Log;" && it.name == "d" } == true
            }
            check(instructions[log + 1].opcode == Opcode.RETURN_VOID)
            // The normal no-match branch's final statement is a log. Keep all native early
            // returns and try again naturally if add-on loading has not completed.
            addInstructionsWithLabels(log + 1, """
                move/from16 v1, v$addonLoadingRegister
                if-nez v1, :morphe_no_sidecar_fallback
                move-object/from16 v1, v$selectedAddonRegister
                if-nez v1, :morphe_no_sidecar_fallback
                move-object/from16 v4, p0
                iget-object v1, v4, $stateFlow
                invoke-interface { v1 }, $STATE_FLOW->getValue()Ljava/lang/Object;
                move-result-object v1
                check-cast v1, $playerState
                iget v3, v1, $selectedTrack
                if-gez v3, :morphe_no_sidecar_fallback
                iget-object v1, v1, $trackList
                invoke-interface { v1 }, $LIST->size()I
                move-result v3
                const/4 v2, 0x1
                if-ne v3, v2, :morphe_no_sidecar_fallback
                const/4 v2, 0x0
                invoke-interface { v1, v2 }, $LIST->get(I)Ljava/lang/Object;
                move-result-object v1
                check-cast v1, $trackInfo
                iget-boolean v3, v1, $forcedField
                if-nez v3, :morphe_no_sidecar_fallback
                iget-object v3, v1, $trackId
                iget-object v1, v1, $language
                invoke-static { v3, v1 }, $RUNTIME->isUntaggedSidecar(Ljava/lang/String;Ljava/lang/String;)Z
                move-result v3
                if-eqz v3, :morphe_no_sidecar_fallback
                const/4 v3, 0x1
                iput-boolean v3, v4, $chosenFlag
                const/4 v1, 0x0
                invoke-static { v4, v1 }, $selector
                :morphe_no_sidecar_fallback
                nop
            """)
        }
    }
}
