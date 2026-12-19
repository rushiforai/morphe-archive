/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3566
 * https://github.com/MorpheApp/morphe-patches/pull/3754
 * Adapted from https://github.com/itolkien/morphe-universal-captions
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.general.autocaptions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.playservice.is_20_21_or_greater
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/AutoTranslateCaptionsPatch;"
private const val EXTENSION_CAPTION_TRACK_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/AutoTranslateCaptionsPatch$CaptionTrackInterface;"
private const val PREFERRED_CAPTION_TRACK_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/PreferredCaptionLanguagePatch$CaptionTrackInterface;"
private const val CAPTION_AUDIO_METADATA =
    "Lapp/morphe/extension/youtube/patches/CaptionAudioMetadata;"
private const val CAPTION_AUDIO_GROUP =
    $$"Lapp/morphe/extension/youtube/patches/CaptionAudioMetadata$AudioGroup;"
private const val CAPTION_METADATA =
    $$"Lapp/morphe/extension/youtube/patches/CaptionAudioMetadata$Caption;"

internal val autoTranslateCaptionsPatch = bytecodePatch(
    description = "Adds an option to add more auto-translate languages and sort the languages by name."
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        preferredCaptionLanguagePatch
    )

    execute {
        if (!is_20_21_or_greater) return@execute

        addPreference(arrayOf("PREFERENCE_SCREEN: GENERAL", "SETTINGS: AUTO_TRANSLATE_ADDITIONAL_LANGUAGES"))

        val labelField = CaptionTrackBuilderBuildFingerprint.instructionMatches[0]
            .fieldReference
        val urlField = CaptionTracksManagerAutoTranslateTracksFingerprint.instructionMatches[0]
            .fieldReference

        val setLanguageCodeMethod = CaptionTrackBuilderSetterFingerprint("Null languageCode").method
        val setUrlMethod = CaptionTrackBuilderSetterFingerprint("Null url").method
        val setVssIdMethod = CaptionTrackBuilderSetterFingerprint("Null vssId").method

        val captionTrackType = CaptionTrackBuilderBuildFingerprint.method.returnType

        // Add interface and helper methods to allow extension code to call obfuscated code.
        mutableClassDefBy(captionTrackType).apply {
            interfaces.add(EXTENSION_CAPTION_TRACK_INTERFACE)

            // 20.x tracks are an abstract class, and the url field is in the subclass.
            addHelperMethod(
                "patch_getUrl",
                "Ljava/lang/String;",
                smali = """
                    move-object v0, p0
                    check-cast v0, ${urlField.definingClass}
                    iget-object v0, v0, $urlField
                    return-object v0
                """
            )

            addHelperMethod(
                "patch_copyTranslation",
                EXTENSION_CAPTION_TRACK_INTERFACE,
                listOf(
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/lang/CharSequence;"
                ),
                smali = """
                    new-instance v0, ${CaptionTrackBuilderBuildFingerprint.classDef.type}
                    invoke-direct { v0, p0 }, ${CaptionTrackBuilderCopyConstructorFingerprint.method}
                    invoke-virtual { v0, p1 }, $setLanguageCodeMethod
                    invoke-virtual { v0, p2 }, $setUrlMethod
                    invoke-virtual { v0, p3 }, $setVssIdMethod
                    iput-object p4, v0, $labelField
                    invoke-virtual { v0 }, ${CaptionTrackBuilderBuildFingerprint.method}
                    move-result-object v0
                    return-object v0
                """
            )
        }

        hookCaptionAudioMetadata(captionTrackType, setLanguageCodeMethod, setUrlMethod)

        val directTracks = CaptionTracksManagerDirectTracksFingerprint.method
        val autoTracks = CaptionTracksManagerAutoTranslateTracksFingerprint.method
        // Added by the preferred caption language patch.
        val translationSource = "${directTracks.definingClass}->patch_getTranslationSource()" +
                CaptionTrackBuilderBuildFingerprint.method.returnType
        // Keep both original getters intact. The adapter calls them once and cannot call itself.
        CaptionTracksManagerDirectTracksFingerprint.classDef.addHelperMethod(
            "patch_getAutoTranslateTracks", "Ljava/util/List;", freeRegisters = 3,
            smali = """
                invoke-virtual { p0 }, $autoTracks
                move-result-object v0
                invoke-virtual { p0 }, $directTracks
                move-result-object v1
                invoke-virtual { p0 }, $translationSource
                move-result-object v2
                invoke-static { v0, v1, v2 }, $EXTENSION_CLASS->restoreTranslationTracks(Ljava/util/List;Ljava/util/List;$PREFERRED_CAPTION_TRACK_INTERFACE)Ljava/util/List;
                move-result-object v0
                return-object v0
            """
        )

        val adapter = "${directTracks.definingClass}->patch_getAutoTranslateTracks()Ljava/util/List;"
        // Route the UI getter and the existing preferred-language interface getter through it.
        AutoTranslateTracksCallFingerprint(autoTracks).matchAllMethodIndicesForEach { index ->
            val register = getInstruction(index).registersUsed[0]
            replaceInstruction(index, "invoke-virtual/range { v$register .. v$register }, $adapter")
        }

        // Reuse YouTube's localized option factory and preserve its remaining native checks.
        CaptionTracksManagerTranslationCountFingerprint.apply {
            val countMatch = instructionMatches[1]
            val count = countMatch.getInstruction<OneRegisterInstruction>().registerA
            val result = instructionMatches.last().getInstruction<OneRegisterInstruction>().registerA
            val source = method.findFreeRegister(countMatch.index + 1, count, result)
            method.addInstructions(
                countMatch.index + 1,
                """
                    invoke-virtual/range { p0 .. p0 }, $translationSource
                    move-result-object v$source
                    invoke-static { v$count, v$result, v$source }, $EXTENSION_CLASS->getTranslationCount(ILjava/util/List;$PREFERRED_CAPTION_TRACK_INTERFACE)I
                    move-result v$count
                """
            )
        }

        CaptionTracksManagerAutoTranslateTracksFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA

                addInstructionsAtControlFlowLabel(
                    index,
                    """
                        invoke-static { v$register }, $EXTENSION_CLASS->addTranslationLanguages(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$register
                    """
                )
            }
        }
    }
}

/** Reads the video-wide catalogue before any native track or request can copy or rebuild a caption. */
context(context: BytecodePatchContext)
private fun hookCaptionAudioMetadata(
    captionTrackType: String,
    languageSetter: MethodReference,
    urlSetter: MethodReference,
) {
    val source = CaptionTracksManagerTranslationSourceFingerprint
    val metadata = source.instructionMatches[0].fieldReference
    val metadataType = metadata.type
    val selectedAudio = source.instructionMatches[1].fieldReference
    val captionTracks = source.instructionMatches[10].fieldReference
    val convert = source.instructionMatches[12].methodReference
    val nativeCaptionType = convert.parameterTypes.single().toString()
    val audioTrackType = selectedAudio.type
    val audioTracks = CaptionTracksManagerAudioListFingerprint(metadataType, selectedAudio)
        .instructionMatches[0].fieldReference

    context.mutableClassDefBy(audioTrackType).apply {
        interfaces.add(CAPTION_AUDIO_GROUP)
        val audioId = instanceFields.single { it.type == "Ljava/lang/String;" }
        val defaultSource = CaptionTracksManagerDefaultSourceFingerprint(captionTrackType).originalMethod
        val defaultFields = defaultSource.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == audioTrackType }
            .distinct()
        val hasDefaultCaption = defaultFields.single { it.type == "Z" }
        val defaultCaptionIndex = defaultFields.single { it.type == "I" }

        addHelperMethod(
            "patch_getAudioId", "Ljava/lang/String;",
            smali = """
                iget-object v0, p0, $audioId
                return-object v0
            """
        )
        addHelperMethod(
            "patch_getDefaultCaptionIndex", "I",
            smali = """
                iget-boolean v0, p0, $hasDefaultCaption
                if-eqz v0, :absent
                iget v0, p0, $defaultCaptionIndex
                return v0
                :absent
                const/4 v0, -0x1
                return v0
            """
        )
    }

    val manager = source.originalClassDef
    val builderType = CaptionTrackBuilderBuildFingerprint.classDef.type
    val toBuilder = manager.methods.single {
        it.returnType == builderType && it.parameterTypes == listOf(nativeCaptionType)
    }
    fun fieldBeforeSetter(setter: MethodReference, owner: String = nativeCaptionType): FieldReference =
        toBuilder.implementation!!.instructions.zipWithNext().firstNotNullOf { (load, call) ->
            val method = (call as? ReferenceInstruction)?.reference
            val field = (load as? ReferenceInstruction)?.reference as? FieldReference
            field?.takeIf { it.definingClass == owner && method == setter }
        }

    context.mutableClassDefBy(nativeCaptionType).apply {
        interfaces.add(CAPTION_METADATA)
        fun addCaptionGetter(name: String, field: FieldReference) = addHelperMethod(
            name, field.type,
            smali = """
                iget-object v0, p0, $field
                return-object v0
            """
        )
        addCaptionGetter("patch_getCaptionLanguage", fieldBeforeSetter(languageSetter))
        addCaptionGetter("patch_getCaptionUrl", fieldBeforeSetter(urlSetter))
    }

    // Both the subtitle manager and the native menu can independently create a caption catalogue.
    val videoIdSetter = CaptionTrackBuilderSetterFingerprint("Null videoId").method
    val videoId = fieldBeforeSetter(videoIdSetter, manager.type)
    val mutableManager = source.classDef
    val constructor = mutableManager.methods.single { it.name == "<init>" && metadataType in it.parameterTypes }
    val returns = constructor.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID)
    val bridge = "patch_recordCaptionAudioMetadata"
    mutableManager.addHelperMethod(
        bridge, "V", freeRegisters = 3,
        smali = """
            iget-object v0, p0, $videoId
            iget-object v1, p0, $metadata
            iget-object v2, v1, $captionTracks
            iget-object v1, v1, $audioTracks
            invoke-static { v0, v1, v2 }, $CAPTION_AUDIO_METADATA->remember(Ljava/lang/String;Ljava/util/List;Ljava/util/List;)V
            return-void
        """
    )
    returns.forEach { index ->
        constructor.addInstructionsAtControlFlowLabel(
            index, "invoke-virtual/range { p0 .. p0 }, ${manager.type}->$bridge()V"
        )
    }
}
