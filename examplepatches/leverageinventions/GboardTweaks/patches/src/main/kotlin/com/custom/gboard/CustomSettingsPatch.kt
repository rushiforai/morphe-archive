package com.custom.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
private const val CUSTOM_SETTINGS_HELPER =
    "Lcom/custom/gboard/extension/CustomSettingsHelper;"

private const val SETTINGS_ACTIVITY_FQCN =
    "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity"
private const val SETTINGS_ACTIVITY_CLASS =
    "Ldev/jason/gboardpatches/extension/settings/GboardPatchesSettingsActivity;"

private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val RATE_US_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.rateus.RateUsPreference"
private const val FOOTER_PREFERENCE_TAG =
    "com.android.settingslib.widget.FooterPreference"
private const val PREFERENCE_CATEGORY_TAG =
    "androidx.preference.PreferenceCategory"

private const val PATCHES_ENTRY_KEY = "gboard_patches_entry"
private const val CUSTOM_ENTRY_KEY = "gboard_custom_settings_entry"
private const val CUSTOM_ENTRY_TITLE = "Tweaks"
private const val CUSTOM_OPEN_ACTION = "com.custom.gboard.OPEN_CUSTOMIZATION"

private const val UNDO_MAX_CHUNK_FLAG_NAME = "undo_max_chunk"
private const val EMOJI_PICKER_COLUMNS_FLAG_NAME = "emoji_picker_columns"

private val GBOARD_SETTINGS_XML_PATHS = listOf(
    "res/xml/settings.xml",
    "res/xml/settings_legacy.xml",
)

private val customSettingsStartInputViewFingerprint = Fingerprint(
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
)

private val undoMaxChunkFlagFingerprint = Fingerprint(
    strings = listOf(UNDO_MAX_CHUNK_FLAG_NAME),
)

private val emojiPickerColumnsFlagFingerprint = Fingerprint(
    strings = listOf(EMOJI_PICKER_COLUMNS_FLAG_NAME),
)

private val customSettingsRootEntryResourcePatch = resourcePatch {
    finalize {
        for (xmlPath in GBOARD_SETTINGS_XML_PATHS) {
            runCatching {
                document(xmlPath).use { doc ->
                    val root = doc.documentElement ?: return@use
                    val allElements = collectElements(root)

                    if (allElements.any { it.getAttribute("android:key") == CUSTOM_ENTRY_KEY }) {
                        return@use
                    }

                    val directChildren = directChildElements(root)
                    val targetCategory = directChildren.lastOrNull { it.tagName == PREFERENCE_CATEGORY_TAG }
                    val footerPreference = directChildren.firstOrNull { it.tagName == FOOTER_PREFERENCE_TAG }
                    val patchesEntry = allElements.firstOrNull {
                        it.getAttribute("android:key") == PATCHES_ENTRY_KEY
                    }
                    val rateUsPreference = allElements.firstOrNull {
                        it.getAttribute("android:key") == RATE_US_PREFERENCE_TAG ||
                            it.tagName == RATE_US_PREFERENCE_TAG
                    }

                    // Always create a clean HeaderPreference (never clone RateUsPreference).
                    val customEntry = doc.createElement(HEADER_PREFERENCE_TAG)
                    customEntry.setAttribute("android:key", CUSTOM_ENTRY_KEY)
                    customEntry.setAttribute("android:title", CUSTOM_ENTRY_TITLE)
                    customEntry.setAttribute("android:persistent", "false")
                    customEntry.setAttribute("android:selectable", "true")

                    val entryIcon = resolvePreferencesIcon(allElements, patchesEntry, rateUsPreference)
                    if (entryIcon != null) {
                        customEntry.setAttribute("android:icon", entryIcon)
                    }

                    val intentElement = doc.createElement("intent")
                    intentElement.setAttribute("android:action", CUSTOM_OPEN_ACTION)
                    intentElement.setAttribute("android:targetPackage", GBOARD_PACKAGE)
                    intentElement.setAttribute("android:targetClass", SETTINGS_ACTIVITY_FQCN)
                    customEntry.appendChild(intentElement)

                    // Place right above Patches (or at the end of the settings list before Patches runs).
                    when {
                        patchesEntry != null && patchesEntry.parentNode != null -> {
                            patchesEntry.parentNode.insertBefore(customEntry, patchesEntry)
                        }
                        targetCategory != null -> {
                            targetCategory.appendChild(customEntry)
                        }
                        footerPreference != null -> {
                            root.insertBefore(customEntry, footerPreference)
                        }
                        else -> {
                            root.appendChild(customEntry)
                        }
                    }
                }
            }
        }
    }
}

private fun resolvePreferencesIcon(
    allElements: List<Element>,
    patchesEntry: Element?,
    rateUsPreference: Element?,
): String? {
    val headerPreferences = allElements.filter { element ->
        element.tagName == HEADER_PREFERENCE_TAG &&
            element.getAttribute("android:key") != PATCHES_ENTRY_KEY &&
            element.getAttribute("android:key") != CUSTOM_ENTRY_KEY &&
            element.getAttribute("android:icon").isNotBlank()
    }

    // Match Preferences by key, title, or simple fragment class name (avoiding ".preference." package paths).
    val byAttribute = headerPreferences.firstOrNull { element ->
        val key = element.getAttribute("android:key")
        val title = element.getAttribute("android:title")
        val fragmentSimpleName = element.getAttribute("android:fragment").substringAfterLast('.')
        val looksLikeLanguage = key.contains("language", ignoreCase = true) ||
            title.contains("language", ignoreCase = true) ||
            fragmentSimpleName.contains("language", ignoreCase = true)

        !looksLikeLanguage && (
            key.contains("preference", ignoreCase = true) ||
                title.contains("preference", ignoreCase = true) ||
                fragmentSimpleName.contains("preference", ignoreCase = true)
            )
    }?.getAttribute("android:icon")?.takeIf { it.isNotBlank() }

    if (byAttribute != null) {
        return byAttribute
    }

    // In Gboard's root settings.xml, Languages is index 0 and Preferences (sliders) is index 1.
    val byPosition = headerPreferences.getOrNull(1)
        ?.getAttribute("android:icon")
        ?.takeIf { it.isNotBlank() }

    if (byPosition != null) {
        return byPosition
    }

    return patchesEntry?.getAttribute("android:icon")?.takeIf { it.isNotBlank() }
        ?: rateUsPreference?.getAttribute("android:icon")?.takeIf { it.isNotBlank() }
}

private fun directChildElements(parent: Element): List<Element> {
    val result = mutableListOf<Element>()
    val children = parent.childNodes
    for (i in 0 until children.length) {
        val child = children.item(i)
        if (child is Element) {
            result.add(child)
        }
    }
    return result
}

private fun collectElements(root: Element): List<Element> {
    val result = mutableListOf<Element>()
    val stack = ArrayDeque<Element>()
    stack.add(root)
    while (stack.isNotEmpty()) {
        val current = stack.removeFirst()
        result.add(current)
        val children = current.childNodes
        for (i in 0 until children.length) {
            val child = children.item(i)
            if (child is Element) {
                stack.add(child)
            }
        }
    }
    return result
}

private fun BytecodePatchContext.registerAndHookNumericFlag(
    fingerprint: Fingerprint,
    flagName: String,
    registerHelperMethod: String,
    hookedGetterMethods: MutableSet<String>,
) {
    runCatching {
        val initMethod = fingerprint.method
        val instructions = initMethod.implementation?.instructions ?: return@runCatching

        val stringIndex = instructions.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? StringReference
            ref?.string == flagName
        }
        if (stringIndex < 0) {
            return@runCatching
        }

        // Locate the flag factory invocation right after the flag name literal (supports 2+ args, J or I).
        var invokeIndex = -1
        var factoryRef: MethodReference? = null
        var isIntFlag = false
        val searchLimit = minOf(stringIndex + 15, instructions.size - 1)
        for (i in (stringIndex + 1)..searchLimit) {
            val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
            if (ref != null &&
                ref.returnType.startsWith("L") &&
                ref.returnType != "Ljava/lang/String;" &&
                ref.parameterTypes.contains("Ljava/lang/String;") &&
                (ref.parameterTypes.contains("J") || ref.parameterTypes.contains("I"))
            ) {
                invokeIndex = i
                factoryRef = ref
                isIntFlag = ref.parameterTypes.contains("I") && !ref.parameterTypes.contains("J")
                break
            }
        }
        if (invokeIndex < 0 || factoryRef == null || invokeIndex + 1 >= instructions.size) {
            return@runCatching
        }

        val moveResult = instructions[invokeIndex + 1] as? OneRegisterInstruction ?: return@runCatching
        val flagReg = moveResult.registerA
        val resolvedHelperMethod = if (isIntFlag) "${registerHelperMethod}Int" else "${registerHelperMethod}Long"

        // Register the Flag object instance without touching any other register in <clinit>.
        initMethod.addInstructions(
            invokeIndex + 2,
            """
                invoke-static { v$flagReg }, $CUSTOM_SETTINGS_HELPER->$resolvedHelperMethod(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // Resolve the concrete Flag class and hook all 0-arg Object value getters on it.
        val flagReturnType = factoryRef.returnType
        val concreteFlagTypes = mutableSetOf<String>()
        val returnClassDef = runCatching { mutableClassDefBy(flagReturnType) }.getOrNull()
        if (returnClassDef != null &&
            (returnClassDef.accessFlags and (AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value)) == 0
        ) {
            concreteFlagTypes.add(flagReturnType)
        } else {
            val visited = mutableSetOf<String>()
            val queue = ArrayDeque<MethodReference>()
            queue.add(factoryRef)

            var depth = 0
            while (queue.isNotEmpty() && depth <= 2 && concreteFlagTypes.isEmpty()) {
                val levelSize = queue.size
                repeat(levelSize) {
                    val ref = queue.removeFirst()
                    val key = "${ref.definingClass}->${ref.name}${ref.parameterTypes}"
                    if (!visited.add(key)) return@repeat

                    val ownerClass = runCatching { mutableClassDefBy(ref.definingClass) }.getOrNull()
                        ?: return@repeat
                    val targetMethod = ownerClass.methods.firstOrNull { m ->
                        m.name == ref.name && m.parameterTypes == ref.parameterTypes
                    } ?: return@repeat

                    val body = targetMethod.implementation?.instructions ?: return@repeat
                    for (inst in body) {
                        when (inst.opcode) {
                            Opcode.NEW_INSTANCE -> {
                                val typeRef = (inst as? ReferenceInstruction)?.reference as? TypeReference
                                val candidateType = typeRef?.type ?: continue
                                val candidateClass = runCatching { mutableClassDefBy(candidateType) }.getOrNull()
                                    ?: continue
                                if (flagReturnType in candidateClass.interfaces ||
                                    candidateClass.superclass == flagReturnType
                                ) {
                                    concreteFlagTypes.add(candidateType)
                                }
                            }
                            Opcode.INVOKE_STATIC, Opcode.INVOKE_DIRECT, Opcode.INVOKE_VIRTUAL -> {
                                val nextRef = (inst as? ReferenceInstruction)?.reference as? MethodReference
                                    ?: continue
                                if (nextRef.definingClass == factoryRef.definingClass ||
                                    nextRef.returnType == flagReturnType
                                ) {
                                    queue.add(nextRef)
                                }
                            }
                            else -> {}
                        }
                    }
                }
                depth++
            }
        }

        for (flagType in concreteFlagTypes) {
            var currentType: String? = flagType
            while (currentType != null && currentType != "Ljava/lang/Object;") {
                val cls = runCatching { mutableClassDefBy(currentType) }.getOrNull() ?: break
                val getters = cls.methods.filter { method ->
                    (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        (method.accessFlags and AccessFlags.ABSTRACT.value) == 0 &&
                        (method.accessFlags and AccessFlags.SYNTHETIC.value) == 0 &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "Ljava/lang/Object;" &&
                        method.name != "toString" &&
                        method.name != "clone"
                }
                for (getter in getters) {
                    val impl = getter.implementation
                    val methodKey = "${cls.type}->${getter.name}"
                    if (impl != null && impl.registerCount >= 2 && hookedGetterMethods.add(methodKey)) {
                        getter.addInstructions(
                            0,
                            """
                                invoke-static { p0 }, $CUSTOM_SETTINGS_HELPER->getFlagOverride(Ljava/lang/Object;)Ljava/lang/Object;
                                move-result-object v0
                                if-eqz v0, :original_get
                                return-object v0
                                :original_get
                            """.trimIndent(),
                        )
                    }
                }
                currentType = cls.superclass
            }
        }
    }
}

@Suppress("unused")
val customSettingsPatch = bytecodePatch(
    name = "Customization Settings",
    description = "Adds a native Tweaks settings page in Gboard Settings for all custom patches.",
) {
    compatibleWith(Compatibility(name = "Gboard", packageName = GBOARD_PACKAGE))
    dependsOn(customSettingsRootEntryResourcePatch)
    extendWith("extensions/gboard-custom-actions.mpe")

    execute {
        // 1. Ensure CustomSettingsHelper initializes as soon as Gboard starts an input view.
        runCatching {
            customSettingsStartInputViewFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p0 }, $CUSTOM_SETTINGS_HELPER->ensureInitialized(Landroid/content/Context;)V
                """.trimIndent(),
            )
        }

        // 2. Register dynamic Flag overrides for undo_max_chunk and emoji_picker_columns.
        val hookedGetterMethods = mutableSetOf<String>()
        registerAndHookNumericFlag(
            fingerprint = undoMaxChunkFlagFingerprint,
            flagName = UNDO_MAX_CHUNK_FLAG_NAME,
            registerHelperMethod = "registerUndoMaxChunkFlag",
            hookedGetterMethods = hookedGetterMethods,
        )
        registerAndHookNumericFlag(
            fingerprint = emojiPickerColumnsFlagFingerprint,
            flagName = EMOJI_PICKER_COLUMNS_FLAG_NAME,
            registerHelperMethod = "registerEmojiPickerColumnsFlag",
            hookedGetterMethods = hookedGetterMethods,
        )
    }

    finalize {
        runCatching { mutableClassDefBy(SETTINGS_ACTIVITY_CLASS) }.getOrNull()?.let { settingsClass ->
            settingsClass.methods.firstOrNull { method ->
                method.name == "onCreate" &&
                    method.parameterTypes == listOf("Landroid/os/Bundle;")
            }?.let { onCreateMethod ->
                val instructions = onCreateMethod.implementation?.instructions ?: return@let
                val returnIndices = instructions.mapIndexedNotNull { index, instruction ->
                    if (instruction.opcode == Opcode.RETURN_VOID) index else null
                }.reversed()

                for (index in returnIndices) {
                    onCreateMethod.addInstructions(
                        index,
                        """
                            invoke-static {p0}, $CUSTOM_SETTINGS_HELPER->maybeAttachCustomSettingsPage(Landroid/app/Activity;)V
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}
