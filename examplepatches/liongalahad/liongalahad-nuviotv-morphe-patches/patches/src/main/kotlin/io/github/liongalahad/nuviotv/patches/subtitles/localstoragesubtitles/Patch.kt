package io.github.liongalahad.nuviotv.patches.subtitles.localstoragesubtitles

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.liongalahad.nuviotv.patches.shared.Constants.NUVIO_COMPATIBILITY
import io.github.liongalahad.nuviotv.patches.shared.updates.patchedAppUpdatesPatch
import io.github.liongalahad.nuviotv.patches.settings.hub.settingsUiPatch
import org.w3c.dom.Element

private const val RUNTIME =
    "Lio/github/liongalahad/nuviotv/extension/subtitles/localstoragesubtitles/LocalSubtitleRuntime;"
private const val REFRESH_STATE =
    "Lio/github/liongalahad/nuviotv/extension/subtitles/localstoragesubtitles/LocalSubtitleRefreshState;"
private const val INIT_PROVIDER =
    "io.github.liongalahad.nuviotv.extension.subtitles.localstoragesubtitles.LocalSubtitleInitProvider"
private const val PICKER_ACTIVITY =
    "io.github.liongalahad.nuviotv.extension.subtitles.localstoragesubtitles.LocalSubtitlePickerActivity"
private const val SETTINGS_METADATA =
    "io.github.liongalahad.nuviotv.settings.provider.local_storage_subtitles"
private const val SETTINGS_CATEGORY =
    "io.github.liongalahad.nuviotv.extension.subtitles.localstoragesubtitles.LocalSubtitleSettingsCategory"

private val localSubtitleResources = resourcePatch {
    compatibleWith(NUVIO_COMPATIBILITY)
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = document.getElementsByTagName("application").item(0) as Element
            val queries = document.getElementsByTagName("queries").item(0) as? Element
                ?: document.createElement("queries").also { manifest.insertBefore(it, application) }
            listOf("android.intent.action.OPEN_DOCUMENT", "android.intent.action.GET_CONTENT").forEach { action ->
                queries.appendChild(document.createElement("intent").apply {
                    appendChild(document.createElement("action").apply { setAttribute("android:name", action) })
                    appendChild(document.createElement("category").apply {
                        setAttribute("android:name", "android.intent.category.OPENABLE")
                    })
                    appendChild(document.createElement("data").apply { setAttribute("android:mimeType", "*/*") })
                })
            }

            application.appendChild(document.createElement("provider").apply {
                setAttribute("android:name", INIT_PROVIDER)
                setAttribute("android:authorities", "com.nuvio.tv.morphe.local-subtitles.init")
                setAttribute("android:exported", "false")
                setAttribute("android:initOrder", "90")
            })
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", PICKER_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            })
            application.appendChild(document.createElement("meta-data").apply {
                setAttribute("android:name", SETTINGS_METADATA)
                setAttribute("android:value", SETTINGS_CATEGORY)
            })
        }
    }
}

private fun MethodReference.descriptor(): String = buildString {
    append(definingClass).append("->").append(name).append('(')
    parameterTypes.forEach { append(it) }
    append(')').append(returnType)
}

private fun receiverRegister(instruction: Any): Int = when (instruction) {
    is FiveRegisterInstruction -> instruction.registerC
    is RegisterRangeInstruction -> instruction.startRegister
    else -> error("Unsupported invoke register format")
}

private fun argumentRegister(instruction: Any, argumentIndex: Int): Int = when (instruction) {
    is FiveRegisterInstruction -> listOf(
        instruction.registerC,
        instruction.registerD,
        instruction.registerE,
        instruction.registerF,
        instruction.registerG
    )[argumentIndex]
    is RegisterRangeInstruction -> instruction.startRegister + argumentIndex
    else -> error("Unsupported invoke register format")
}

@Suppress("unused")
val localstoragesubtitlesPatch = bytecodePatch(
    name = "Allow Importing Subs from Local Storage",
    description = "Imports device subtitle files into Nuvio's ExoPlayer subtitle menu without rebuilding active playback.",
    default = false
) {
    compatibleWith(NUVIO_COMPATIBILITY)
    dependsOn(patchedAppUpdatesPatch, settingsUiPatch, localSubtitleResources)
    extendWith("extensions/nuviotv.mpe")

    execute {
        listOf(
            SubtitleControlRowFingerprint,
            SubtitleOverlayFingerprint,
            SubtitleMediaSourceFingerprint,
            SubtitleLanguageRailFingerprint,
            SubtitleOptionBuilderFingerprint,
            SubtitleInitialFocusFingerprint,
            PlayerEventDispatcherFingerprint,
            RememberAddonSubtitleFingerprint,
            RememberInternalSubtitleFingerprint,
            RememberDisabledSubtitleFingerprint,
            SelectAddonSubtitleFingerprint,
            SelectInternalSubtitleFingerprint,
            PreferredSubtitleSelectionFingerprint,
            SidecarEligibilityFingerprint,
            RestoreTrackPreferencesFingerprint,
            PersistTrackPreferencesFingerprint,
            LoadTrackPreferencesFingerprint,
            SubtitleConfigurationFingerprint,
            SubtitleTextDownloaderFingerprint
        ).forEach { it.matchAll(1..1) }

        val selectMethod = SelectAddonSubtitleFingerprint.method
        val controllerType = selectMethod.parameterTypes.first().toString()
        val engineCandidates = selectMethod.implementation!!.instructions.mapNotNull { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@mapNotNull null
            reference.takeIf {
                it.returnType == "Z" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(controllerType)
            }
        }
        val engineCandidateGroups = engineCandidates.groupBy(MethodReference::descriptor)
            .entries.sortedByDescending { it.value.size }
        check(engineCandidateGroups.size >= 2 && engineCandidateGroups[0].value.size > engineCandidateGroups[1].value.size) {
            "Unable to distinguish Nuvio's repeated active-engine helper"
        }
        val isUsingMpvReference = engineCandidateGroups.first().value.first()

        val preferenceFields = PersistTrackPreferencesFingerprint.method.implementation!!.instructions
            .mapNotNull { instruction ->
                (instruction as? ReferenceInstruction)?.reference as? FieldReference
            }
            .filter { it.definingClass == controllerType }
        val controllerStringFields = preferenceFields
            .filter { it.type == "Ljava/lang/String;" }
            .distinctBy { "${it.definingClass}->${it.name}:${it.type}" }
        check(controllerStringFields.size >= 2) {
            "Unable to identify Nuvio's content identity field"
        }
        val contentIdField = controllerStringFields.first()

        val episodeIdentityFields = LoadTrackPreferencesFingerprint.method.implementation!!.instructions
            .mapNotNull { instruction ->
                (instruction as? ReferenceInstruction)?.reference as? FieldReference
            }
            .filter { it.definingClass == controllerType && it.type == "Ljava/lang/Integer;" }
            .distinctBy { "${it.definingClass}->${it.name}:${it.type}" }
        check(episodeIdentityFields.size == 2) {
            "Unable to identify Nuvio's season and episode identity fields"
        }
        val seasonField = episodeIdentityFields[0]
        val episodeField = episodeIdentityFields[1]

        fun FieldReference.descriptor() = "$definingClass->$name:$type"

        PlayerEventDispatcherFingerprint.method.apply {
            check(implementation!!.registerCount - parameterTypes.size >= 4) {
                "Player event dispatcher has fewer than four safe local scratch registers"
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $RUNTIME->shouldSuppressTransientDismiss(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_local_dispatch_continue
                    return-void
                    :morphe_local_dispatch_continue
                    nop
                    invoke-static/range { p0 .. p0 }, $RUNTIME->observeController(Ljava/lang/Object;)V
                    move-object/from16 v3, p0
                    iget-object v0, v3, ${contentIdField.descriptor()}
                    iget-object v1, v3, ${seasonField.descriptor()}
                    iget-object v2, v3, ${episodeField.descriptor()}
                    invoke-static { v0, v1, v2 }, $RUNTIME->observeContentIdentity(Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;)V
                    invoke-static/range { p0 .. p0 }, ${isUsingMpvReference.descriptor()}
                    move-result v0
                    invoke-static { v0 }, $RUNTIME->setMpvActive(Z)V
                """
            )
        }

        SubtitleMediaSourceFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p2 .. p2 }, $RUNTIME->observeMediaUri(Ljava/lang/String;)V"
        )

        SubtitleControlRowFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val subtitleLabel = instructions.indexOfFirst { (it as? WideLiteralInstruction)?.wideLiteral == SUBTITLE_CONTROL_LABEL }
            val audioLabel = instructions.indexOfFirst { (it as? WideLiteralInstruction)?.wideLiteral == AUDIO_CONTROL_LABEL }
            val captionIcon = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Filled.ClosedCaption"
            }
            check(captionIcon in 0 until subtitleLabel && subtitleLabel < audioLabel) { "Unexpected subtitle controls layout" }
            val subtitleVisibility = instructions.withIndex().take(captionIcon).single { (_, instruction) ->
                instruction.opcode == Opcode.IF_EQZ &&
                    (instruction as BuilderOffsetInstruction).target.location.index in (subtitleLabel + 1) until audioLabel
            }
            val visibilityRegister = (subtitleVisibility.value as OneRegisterInstruction).registerA
            addInstructions(
                subtitleVisibility.index,
                """
                    invoke-static/range { v$visibilityRegister .. v$visibilityRegister }, $RUNTIME->shouldShowSubtitleControl(Z)Z
                    move-result v$visibilityRegister
                """
            )
        }

        SubtitleOverlayFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val composer = parameterTypes[18].toString()
            val restartGroupCall = instructions.withIndex().first { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.returnType == composer && reference.parameterTypes.map(CharSequence::toString) == listOf("I")
            }
            val addonSessionCopy = instructions.withIndex().first { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@first false
                reference.definingClass == SUBTITLE && reference.name == "copy\$default"
            }
            val addonSessionRefreshBranch = instructions.take(addonSessionCopy.index).withIndex()
                .last { (_, instruction) -> instruction.opcode == Opcode.IF_NEZ }
            val addonSessionChangedRegister =
                (addonSessionRefreshBranch.value as OneRegisterInstruction).registerA
            check(addonSessionChangedRegister <= 15) {
                "Addon session refresh register cannot be encoded safely"
            }
            addInstructions(
                addonSessionRefreshBranch.index,
                """
                    invoke-static { v$addonSessionChangedRegister }, $RUNTIME->refreshSessionAddonList(Z)Z
                    move-result v$addonSessionChangedRegister
                """
            )
            addInstructions(restartGroupCall.index + 1, "invoke-static {}, $REFRESH_STATE->observeForCompose()V")
            addInstructions(
                0,
                """
                    invoke-static/range { p11 .. p11 }, $RUNTIME->setMpvActive(Z)V
                    invoke-static/range { p3 .. p3 }, $RUNTIME->mergeSubtitles(Ljava/util/List;)Ljava/util/List;
                    move-result-object p3
                    invoke-static/range { p13 .. p16 }, $RUNTIME->wrapSelection(Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function0;)Lkotlin/jvm/functions/Function1;
                    move-result-object p13
                """
            )
        }

        SubtitleLanguageRailFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val languageItemConstructor = instructions.withIndex()
                .first { (_, instruction) ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@first false
                    reference.name == "<init>" &&
                        reference.returnType == "V" &&
                        reference.parameterTypes.map(CharSequence::toString) == listOf(
                            "Ljava/lang/String;", "Ljava/lang/String;", "I"
                        )
                }
            val itemKey = argumentRegister(languageItemConstructor.value, 1)
            val itemLabel = argumentRegister(languageItemConstructor.value, 2)
            val itemCount = argumentRegister(languageItemConstructor.value, 3)
            check(listOf(itemKey, itemLabel, itemCount).all { it <= 15 }) {
                "Subtitle language item registers cannot be encoded safely"
            }

            val languageListPlus = instructions.withIndex()
                .drop(languageItemConstructor.index + 1)
                .first { (_, instruction) ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@first false
                    reference.name == "plus" &&
                        reference.returnType == "Ljava/util/List;" &&
                        reference.parameterTypes.map(CharSequence::toString) == listOf(
                            "Ljava/util/Collection;", "Ljava/lang/Iterable;"
                        )
                }
            val languageListRegister =
                (instructions[languageListPlus.index + 1] as? OneRegisterInstruction)?.registerA
                    ?: error("Subtitle language list call has no object result")
            check(languageListRegister <= 15) {
                "Subtitle language list register cannot be encoded safely"
            }

            // Insert from the highest original instruction index down so lower-index injections
            // cannot displace a later target.
            addInstructions(
                languageListPlus.index + 2,
                """
                    invoke-static { v$languageListRegister }, $RUNTIME->prioritizeLanguageRail(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$languageListRegister
                """
            )

            addInstructions(
                languageItemConstructor.index,
                """
                    invoke-static { v$itemLabel, v$itemKey }, $RUNTIME->rewriteLanguageLabel(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$itemLabel
                    invoke-static { v$itemKey, v$itemCount }, $RUNTIME->adjustLanguageCount(Ljava/lang/String;I)I
                    move-result v$itemCount
                """
            )
            val preferredLanguageCheck = instructions.withIndex().single { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Ljava/util/Set;" && reference.name == "contains"
            }
            val preferredSet = argumentRegister(preferredLanguageCheck.value, 0)
            val candidateKey = argumentRegister(preferredLanguageCheck.value, 1)
            replaceInstruction(preferredLanguageCheck.index,
                "invoke-static { v$preferredSet, v$candidateKey }, $RUNTIME->isPreferredOrLocalLanguage(Ljava/util/Set;Ljava/lang/Object;)Z"
            )
        }

        SubtitleOptionBuilderFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val optionConstructor = instructions.withIndex()
                .single { (_, instruction) ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@single false
                    reference.name == "<init>" &&
                        reference.returnType == "V" &&
                        reference.parameterTypes.size == 9 &&
                        reference.parameterTypes[5].toString() == "Z" &&
                        reference.parameterTypes[7].toString() == SUBTITLE
                }
            val titleRegister = argumentRegister(optionConstructor.value, 3)
            val metaRegister = argumentRegister(optionConstructor.value, 5)
            val selectedRegister = argumentRegister(optionConstructor.value, 6)
            val optionSubtitleRegister = argumentRegister(optionConstructor.value, 8)
            check(
                listOf(
                    titleRegister,
                    metaRegister,
                    selectedRegister,
                    optionSubtitleRegister
                ).all { it <= 15 }
            ) {
                "Subtitle option registers cannot be encoded safely"
            }

            addInstructions(
                optionConstructor.index,
                """
                    invoke-static { v$titleRegister, v$optionSubtitleRegister }, $RUNTIME->rewriteOptionTitle(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                    move-result-object v$titleRegister
                    invoke-static { v$metaRegister, v$optionSubtitleRegister }, $RUNTIME->rewriteOptionMeta(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                    move-result-object v$metaRegister
                    invoke-static { v$selectedRegister, v$optionSubtitleRegister }, $RUNTIME->selectableOptionState(ZLjava/lang/Object;)Z
                    move-result v$selectedRegister
                """
            )
        }

        SubtitleInitialFocusFingerprint.method.apply {
            val stringFields = implementation!!.instructions.mapNotNull { instruction ->
                (instruction as? ReferenceInstruction)?.reference as? FieldReference
            }.filter {
                it.definingClass == definingClass && it.type == "Ljava/lang/String;"
            }.distinctBy { "${it.definingClass}->${it.name}:${it.type}" }
            check(stringFields.size == 2) {
                "Unable to identify Nuvio's subtitle overlay focus fields"
            }
            check(implementation!!.registerCount - parameterTypes.size - 1 >= 2) {
                "Subtitle focus restore has fewer than two safe local scratch registers"
            }
            addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v1, p0
                    iget-object v0, v1, ${stringFields[0].descriptor()}
                    invoke-static { v0 }, $RUNTIME->preferLanguageRailFocus(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :morphe_local_focus_continue
                    const/4 v0, 0x0
                    iput-object v0, v1, ${stringFields[1].descriptor()}
                    :morphe_local_focus_continue
                    nop
                """
            )
        }

        SubtitleConfigurationFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val getLangCall = instructions.withIndex().single { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@single false
                reference.definingClass == SUBTITLE && reference.name == "getLang"
            }
            val languageRegister = (instructions[getLangCall.index + 1] as? OneRegisterInstruction)?.registerA
                ?: error("Subtitle configuration language call has no object result")
            val subtitleRegister = receiverRegister(getLangCall.value)
            check(languageRegister <= 15 && subtitleRegister <= 15) {
                "Subtitle configuration registers cannot be encoded safely"
            }
            addInstructions(
                getLangCall.index + 2,
                """
                    invoke-static { v$languageRegister, v$subtitleRegister }, $RUNTIME->playbackLanguage(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                    move-result-object v$languageRegister
                """
            )
        }

        // Nuvio's supported-format sidecar path preserves the playing media source, but its
        // loader accepts HTTP URLs only. Supply exact patch-owned private files before OkHttp.
        SubtitleTextDownloaderFingerprint.method.apply {
            check(implementation!!.registerCount > parameterTypes.size) {
                "Subtitle text downloader has no safe local scratch register"
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $RUNTIME->localSubtitleText(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :morphe_local_subtitle_download_continue
                    return-object v0
                    :morphe_local_subtitle_download_continue
                    nop
                """
            )
        }

        RememberAddonSubtitleFingerprint.method.apply {
            check(implementation!!.registerCount - parameterTypes.size >= 5) {
                "Remember-addon method has fewer than five safe local scratch registers"
            }
            addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v4, p0
                    iget-object v0, v4, ${contentIdField.descriptor()}
                    iget-object v1, v4, ${seasonField.descriptor()}
                    iget-object v2, v4, ${episodeField.descriptor()}
                    move-object/from16 v3, p1
                    invoke-static { v0, v1, v2, v3 }, $RUNTIME->rememberImportedSelection(Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_local_remember_continue
                    return-void
                    :morphe_local_remember_continue
                    nop
                """
            )
        }

        listOf(
            RememberInternalSubtitleFingerprint.method,
            RememberDisabledSubtitleFingerprint.method
        ).forEach { method ->
            check(method.implementation!!.registerCount - method.parameterTypes.size >= 4) {
                "Remember non-addon method has fewer than four safe local scratch registers"
            }
            method.addInstructions(
                0,
                """
                    move-object/from16 v3, p0
                    iget-object v0, v3, ${contentIdField.descriptor()}
                    iget-object v1, v3, ${seasonField.descriptor()}
                    iget-object v2, v3, ${episodeField.descriptor()}
                    invoke-static { v0, v1, v2 }, $RUNTIME->clearImportedSelection(Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;)V
                """
            )
        }

        RestoreTrackPreferencesFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val disabledTrace = instructions.withIndex().single { (_, instruction) ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                    "restore-subtitle-disabled"
            }.index
            val subtitleRead = (0 until disabledTrace).last { index ->
                val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                reference != null && reference.parameterTypes.isEmpty() && reference.returnType.startsWith("L") &&
                    instructions[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    instructions[index + 2].opcode == Opcode.IF_NEZ &&
                    ((instructions[index + 3] as? ReferenceInstruction)?.reference as? FieldReference)
                        ?.definingClass == "Lkotlin/Unit;"
            }
            val subtitleType = ((instructions[subtitleRead] as ReferenceInstruction).reference as MethodReference).returnType
            val subtitleRegister = (instructions[subtitleRead + 1] as OneRegisterInstruction).registerA
            check(subtitleRegister <= 15) { "Persisted subtitle register cannot be encoded safely" }
            addInstructions(
                subtitleRead + 2,
                """
                    invoke-static { v$subtitleRegister }, $RUNTIME->skipNativeSubtitlePreference(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$subtitleRegister
                    check-cast v$subtitleRegister, $subtitleType
                """
            )

            check(implementation!!.registerCount - parameterTypes.size >= 5) {
                "Track-preference restore has fewer than five safe local scratch registers"
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, ${isUsingMpvReference.descriptor()}
                    move-result v0
                    invoke-static { v0 }, $RUNTIME->setMpvActive(Z)V
                    move-object/from16 v4, p0
                    iget-object v0, v4, ${contentIdField.descriptor()}
                    iget-object v1, v4, ${seasonField.descriptor()}
                    iget-object v2, v4, ${episodeField.descriptor()}
                    invoke-static { v4, v0, v1, v2 }, $RUNTIME->restoredSubtitle(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;)Ljava/lang/Object;
                    move-result-object v3
                    if-eqz v3, :morphe_local_restore_continue
                    check-cast v3, $SUBTITLE
                    move-object/from16 v0, p0
                    invoke-static { v0, v3 }, ${selectMethod.descriptor()}
                    :morphe_local_restore_continue
                    nop
                """
            )
        }

        // Explicit choices release the guard in the remember hooks. Reconciliation and
        // automatic selection cannot replace a local track while its sidecar is settling.
        listOf(
            SelectInternalSubtitleFingerprint.method,
            PreferredSubtitleSelectionFingerprint.method
        ).forEach { method ->
            check(method.implementation!!.registerCount > method.parameterTypes.size) {
                "Subtitle selection method has no safe local scratch register"
            }
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $RUNTIME->shouldBlockNuvioSubtitleSelection()Z
                    move-result v0
                    if-eqz v0, :morphe_local_native_selection_continue
                    return-void
                    :morphe_local_native_selection_continue
                    nop
                """
            )
        }

        // Imported formats use the Media3 sidecar. Native ASS/SSA add-ons still use libass
        // when requested, but a local ASS/SSA file can attach without reloading the video.
        SidecarEligibilityFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p1 }, $RUNTIME->isImportedSubtitle(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :morphe_local_sidecar_continue
                const/4 v0, 0x1
                return v0
                :morphe_local_sidecar_continue
                nop
            """
        )

        selectMethod.apply {
            check(implementation!!.registerCount > parameterTypes.size) {
                "Select-addon method has no safe local scratch register"
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $RUNTIME->rejectImportedSubtitleForMpv(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_local_select_continue
                    return-void
                    :morphe_local_select_continue
                    nop
                """
            )
        }
    }
}
