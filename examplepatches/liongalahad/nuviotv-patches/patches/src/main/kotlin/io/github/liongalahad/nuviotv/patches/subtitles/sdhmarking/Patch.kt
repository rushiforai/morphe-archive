package io.github.liongalahad.nuviotv.patches.subtitles.sdhmarking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import io.github.liongalahad.nuviotv.patches.settings.hub.settingsUiPatch
import io.github.liongalahad.nuviotv.patches.shared.Constants.NUVIO_COMPATIBILITY
import io.github.liongalahad.nuviotv.patches.shared.updates.patchedAppUpdatesPatch
import org.w3c.dom.Element

private const val MARKER =
    "Lio/github/liongalahad/nuviotv/extension/subtitles/sdhmarking/SdhSubtitleMarker;"
private const val CATEGORY_METADATA =
    "io.github.liongalahad.nuviotv.settings.provider.mark_sdh_subtitles"
private const val CATEGORY_PROVIDER =
    "io.github.liongalahad.nuviotv.extension.subtitles.sdhmarking.SdhMarkingSettingsCategory"

private val sdhMarkingResourcePatch = resourcePatch {
    compatibleWith(NUVIO_COMPATIBILITY)
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            listOf(CATEGORY_METADATA).forEach { metadataName ->
                val alreadyPresent = (0 until application.getElementsByTagName("meta-data").length).any { index ->
                    (application.getElementsByTagName("meta-data").item(index) as? Element)
                        ?.getAttribute("android:name") == metadataName
                }
                if (!alreadyPresent) {
                    application.appendChild(document.createElement("meta-data").apply {
                        setAttribute("android:name", metadataName)
                        setAttribute("android:value", CATEGORY_PROVIDER)
                    })
                }
            }
        }
    }
}

@Suppress("unused")
val sdhmarkingPatch = bytecodePatch(
    name = "Mark SDH Subtitles",
    description = "Marks explicitly labelled SDH tracks and detected English SDH subtitle files.",
    default = false
) {
    compatibleWith(NUVIO_COMPATIBILITY)
    dependsOn(patchedAppUpdatesPatch, settingsUiPatch, sdhMarkingResourcePatch)
    extendWith("extensions/nuviotv.mpe")

    execute {
        listOf(
            TrackInfoConstructorFingerprint,
            SubtitleOptionBuilderFingerprint
        ).forEach {
            it.matchAll(1..1)
        }
        SubtitleOptionContentFingerprint.matchAll(1..1)

        // Display-only name transformation for embedded Media3 and MPV track models.
        TrackInfoConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2, p2, p3, p4 }, $MARKER->markTitle(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """
        )

        SubtitleOptionBuilderFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val optionConstructor = instructions.withIndex().single { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@single false
                reference.definingClass == returnType && reference.name == "<init>" &&
                    reference.parameterTypes.size == 9 && reference.parameterTypes[7].toString() == SUBTITLE
            }
            val registers = optionConstructor.value as? RegisterRangeInstruction
                ?: error("Expected a ranged subtitle option initializer")
            val titleRegister = registers.startRegister + 3
            val subtitleRegister = registers.startRegister + 8
            check(titleRegister <= 15 && subtitleRegister <= 15) {
                "Addon title registers cannot be encoded safely: title=v$titleRegister subtitle=v$subtitleRegister"
            }
            addInstructions(
                optionConstructor.index,
                """
                    invoke-static { v$titleRegister, v$subtitleRegister }, $MARKER->markAddonTitle(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                    move-result-object v$titleRegister
                """
            )
        }

        // Keep focus and scroll state stable. Only the text drawn by this row is refreshed.
        SubtitleOptionContentFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val optionFieldGroups = instructions.withIndex().mapNotNull { (index, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    ?: return@mapNotNull null
                if (instruction.opcode != Opcode.IGET_OBJECT && instruction.opcode != Opcode.IGET_BOOLEAN) {
                    return@mapNotNull null
                }
                Triple(index, instruction, reference)
            }.distinctBy { "${it.third.definingClass}->${it.third.name}:${it.third.type}" }
                .groupBy { it.third.definingClass }
            val optionFields = optionFieldGroups.getValue(SubtitleOptionBuilderFingerprint.method.returnType)
            check(optionFields.map { it.third.type } == listOf(
                "Z", "Ljava/lang/String;", SUBTITLE, "Ljava/lang/String;", "Ljava/lang/String;"
            )) { "Unexpected fields in subtitle row" }
            val subtitleField = optionFields[2].third
            val titleAccess = optionFields[3]
            val titleInstruction = titleAccess.second as TwoRegisterInstruction
            val titleRegister = titleInstruction.registerA
            val optionRegister = titleInstruction.registerB
            val nextInstruction = instructions[titleAccess.first + 1]
            check(nextInstruction.opcode == Opcode.SGET_OBJECT) { "Subtitle row has no scratch register after title read" }
            val subtitleRegister = (nextInstruction as OneRegisterInstruction).registerA
            check(listOf(titleRegister, optionRegister, subtitleRegister).distinct().size == 3 &&
                listOf(titleRegister, optionRegister, subtitleRegister).all { it <= 15 }) {
                "Subtitle row registers cannot be encoded safely"
            }

            addInstructions(
                titleAccess.first + 1,
                """
                    iget-object v$subtitleRegister, v$optionRegister, ${subtitleField.definingClass}->${subtitleField.name}:${subtitleField.type}
                    invoke-static { v$titleRegister, v$subtitleRegister }, $MARKER->renderAddonTitle(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                    move-result-object v$titleRegister
                """
            )
        }
    }
}
