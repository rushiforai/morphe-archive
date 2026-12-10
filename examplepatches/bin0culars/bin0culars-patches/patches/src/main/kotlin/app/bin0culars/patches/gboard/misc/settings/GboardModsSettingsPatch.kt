package app.bin0culars.patches.gboard.misc.settings

import app.bin0culars.patches.gboard.misc.packagename.changePackageNamePatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.UUID

private const val MODS_EXTENSION_CLASS = "Lapp/bin0culars/extension/gboard/settings/GboardMods;"
private const val FLAGS_EXTENSION_CLASS = "Lapp/bin0culars/extension/gboard/flags/GboardFlags;"
private const val ACTIVITY_CLASS_NAME = "app.bin0culars.extension.gboard.settings.GboardModsActivity"

private val BINOCULARS_ICON_XML = """
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="24dp"
        android:height="24dp"
        android:viewportWidth="24"
        android:viewportHeight="24"
        android:tint="?android:attr/colorControlNormal">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M5,4H9L10,9H14L15,4H19L21.5,16A4,4 0 0,1 13.5,16V12.5H10.5V16A4,4 0 0,1 2.5,16L5,4Z" />
    </vector>
""".trimIndent()

private fun encodeFlag(flag: GboardFlagOverride): String {
    val typedValue = when (val value = flag.value) {
        is Boolean -> "b:${if (value) "1" else "0"}"

        is Long -> "l:$value"

        is Double -> "d:$value"

        is String -> "s:$value"

        is GboardSliderValue -> {
            val typeChar = when (value.type) {
                GboardSliderType.STRING -> 's'
                GboardSliderType.LONG -> 'l'
                GboardSliderType.DOUBLE -> 'd'
            }
            "v$typeChar:${value.scale}"
        }

        else -> throw PatchException("Unsupported flag value type for '${flag.name}'")
    }
    return "${flag.name}=$typedValue"
}

private fun MutableMethod.hookFlagOverride(nameParamOffset: Int) {
    val lastIndex = instructions.lastIndex
    val returnInstruction = getInstruction<OneRegisterInstruction>(lastIndex)
    if (returnInstruction.opcode != Opcode.RETURN_OBJECT) {
        throw PatchException("Expected return-object at end of $name, found ${returnInstruction.opcode}")
    }
    val flagRegister = returnInstruction.registerA
    val nameRegister = p0Register + nameParamOffset
    addInstructions(
        lastIndex,
        "invoke-static { v$flagRegister, v$nameRegister }, $FLAGS_EXTENSION_CLASS->applyOverride(Ljava/lang/Object;Ljava/lang/String;)V",
    )
}

private fun MutableMethod.hookResourceFlagOverride() {
    val expectedParams = listOf("Ljava/lang/Class;", "Ljava/lang/String;")
    val invokeIndex = instructions.indexOfFirst { instr ->
        if (instr.opcode != Opcode.INVOKE_DIRECT || instr !is FiveRegisterInstruction) {
            return@indexOfFirst false
        }
        val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
        ref.parameterTypes.map { it.toString() } == expectedParams
    }
    if (invokeIndex == -1) {
        throw PatchException("Could not find flag creation invoke in $name")
    }

    val moveResultIndex = invokeIndex + 1
    val moveResult = instructions.getOrNull(moveResultIndex)
    if (moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT || moveResult !is OneRegisterInstruction) {
        throw PatchException("Expected move-result-object after flag creation invoke in $name")
    }

    val flagRegister = moveResult.registerA
    val nameRegister = getInstruction<FiveRegisterInstruction>(invokeIndex).registerE
    addInstructions(
        moveResultIndex + 1,
        "invoke-static { v$flagRegister, v$nameRegister }, $FLAGS_EXTENSION_CLASS->applyOverride(Ljava/lang/Object;Ljava/lang/String;)V",
    )
}

@Suppress("unused")
val gboardModsSettingsPatch =
    patch(
        description = "Adds the bin0culars mods settings to Gboard.",
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(changePackageNamePatch)

        extendWith("extensions/gboard.mpe")

        execute {
            registeredSettings.clear()

            CreateFlagFingerprint.method.hookFlagOverride(nameParamOffset = 2)
            ResourceFlagFingerprint.method.hookResourceFlagOverride()

            val signatureStringIndex = SignatureCheckFingerprint.instructionMatches.first().index
            SignatureCheckFingerprint.method.apply {
                val expectedParams = listOf("Landroid/content/Context;", "Ljava/lang/String;")
                val invokeIndex = (signatureStringIndex - 1 downTo 0).firstOrNull { index ->
                    val instr = instructions[index]
                    if (instr.opcode != Opcode.INVOKE_STATIC && instr.opcode != Opcode.INVOKE_STATIC_RANGE) {
                        return@firstOrNull false
                    }
                    val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
                    ref.returnType == "Z" && ref.parameterTypes.map { it.toString() } == expectedParams
                } ?: throw PatchException("Could not find signature check invoke before string in $name")

                val moveResultIndex = invokeIndex + 1
                val moveResult = instructions.getOrNull(moveResultIndex)
                if (moveResult?.opcode != Opcode.MOVE_RESULT || moveResult !is OneRegisterInstruction) {
                    throw PatchException("Expected move-result after signature check invoke in $name")
                }
                addInstructions(
                    moveResultIndex + 1,
                    "const/4 v${moveResult.registerA}, 0x1",
                )
            }

            val iconFile = resourceFile("res/drawable/bin0culars_gboard_ic_mods.xml", false)
            iconFile.parentFile?.mkdirs()
            iconFile.writeText(BINOCULARS_ICON_XML)

            resourceXml("res/values/strings.xml").use { strings ->
                val baseStrings = listOf(
                    "bin0culars_gboard_mods_title" to "bin0culars mods",
                    "bin0culars_gboard_restart_hint" to "Restart Gboard to apply your changes.",
                    "bin0culars_gboard_restart" to "Restart",
                    "bin0culars_gboard_text_empty" to "Not set",
                    "bin0culars_gboard_text_save" to "Save",
                    "bin0culars_gboard_text_cancel" to "Cancel",
                    "bin0culars_gboard_text_clear" to "Clear",
                    "bin0culars_gboard_search_hint" to "Search settings",
                    "bin0culars_gboard_search_no_results" to "No settings match your search",
                    "bin0culars_gboard_search_clear" to "Clear search",
                )
                for ((name, value) in baseStrings) {
                    strings.root.appendChild("string") {
                        setAttribute("name", name)
                        text = value
                    }
                }
            }

            val openModsAction = "app.bin0culars.gboard.OPEN_MODS." + UUID.randomUUID().toString().replace("-", "")

            resourceXml("AndroidManifest.xml").use { manifest ->
                val application = manifest.root.children.firstOrNull { it.tag == "application" }
                    ?: throw PatchException("Could not find application element in AndroidManifest.xml")

                val alreadyAdded = application.children.any {
                    it.tag == "activity" && it.attribute("android:name") == ACTIVITY_CLASS_NAME
                }
                if (!alreadyAdded) {
                    application.appendChild("activity") {
                        setAttribute("android:name", ACTIVITY_CLASS_NAME)
                        setAttribute("android:exported", "true")
                        setAttribute("android:label", "@string/bin0culars_gboard_mods_title")
                        setAttribute("android:theme", "@android:style/Theme.DeviceDefault.DayNight")
                        appendChild("intent-filter") {
                            appendChild("action") {
                                setAttribute("android:name", openModsAction)
                            }
                            appendChild("category") {
                                setAttribute("android:name", "android.intent.category.DEFAULT")
                            }
                        }
                    }
                }
            }

            resourceXml("res/xml/settings.xml").use { settings ->
                val firstCategory = settings.root.children.firstOrNull {
                    it.tag == "androidx.preference.PreferenceCategory"
                } ?: throw PatchException("Could not find PreferenceCategory in res/xml/settings.xml")

                firstCategory.appendChild("com.google.android.libraries.inputmethod.settings.widget.HeaderPreference") {
                    setAttribute("android:key", "bin0culars_mods")
                    setAttribute("android:persistent", "false")
                    setAttribute("android:title", "@string/bin0culars_gboard_mods_title")
                    setAttribute("android:icon", "@drawable/bin0culars_gboard_ic_mods")
                    appendChild("intent") {
                        setAttribute("android:action", openModsAction)
                    }
                }
            }
        }

        finalize {
            val orderedSettings = registeredSettings.sortedWith(compareBy({ it.order }, { it.title }))

            resourceXml("res/values/strings.xml").use { strings ->
                for (setting in orderedSettings) {
                    strings.root.appendChild("string") {
                        setAttribute("name", "bin0culars_gboard_${setting.key}_title")
                        text = setting.title
                    }
                    strings.root.appendChild("string") {
                        setAttribute("name", "bin0culars_gboard_${setting.key}_summary")
                        text = setting.summary
                    }
                    if (setting.aiHint.isNotEmpty()) {
                        strings.root.appendChild("string") {
                            setAttribute("name", "bin0culars_gboard_${setting.key}_ai_hint")
                            text = setting.aiHint
                        }
                    }
                    if (setting.textPref != null) {
                        strings.root.appendChild("string") {
                            setAttribute("name", "bin0culars_gboard_${setting.key}_text_title")
                            text = setting.textTitle
                        }
                        strings.root.appendChild("string") {
                            setAttribute("name", "bin0culars_gboard_${setting.key}_text_hint")
                            text = setting.textHint
                        }
                    }
                    if (setting.slider != null) {
                        strings.root.appendChild("string") {
                            setAttribute("name", "bin0culars_gboard_${setting.key}_slider_format")
                            setAttribute("formatted", "false")
                            text = setting.slider.format
                        }
                    }
                }

                val usedSections = orderedSettings.map { it.section }.distinct()
                for (section in usedSections) {
                    strings.root.appendChild("string") {
                        setAttribute("name", "bin0culars_gboard_section_${section.id}")
                        text = section.title
                    }
                    strings.root.appendChild("string") {
                        setAttribute("name", "bin0culars_gboard_section_${section.id}_summary")
                        text = section.summary
                    }
                }
            }

            val encoded = orderedSettings.joinToString("\n") { setting ->
                val defaultFlag = if (setting.default) "1" else "0"
                val flags = setting.flags.joinToString(";", transform = ::encodeFlag)
                val textPref = setting.textPref.orEmpty()
                val slider = setting.slider?.let { "${it.min},${it.max},${it.step},${it.default}" }.orEmpty()
                "${setting.key}|${setting.section.id}|$defaultFlag|$flags|$textPref|$slider"
            }

            val escaped = encoded
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")

            Fingerprint(definingClass = MODS_EXTENSION_CLASS, name = "registryData").method.addInstructions(
                0,
                """
                    const-string v0, "$escaped"
                    return-object v0
                """,
            )
        }
    }
