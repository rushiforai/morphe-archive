package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.xml.XmlElement
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeFullscreenFilter;"

internal const val TABLET_WATCH_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeTabletWatchLayout;"

internal const val UNIFIED_MENUS_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeUnifiedMenusHelper;"

internal const val PLAYER_ASPECT_RATIO_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubePlayerAspectRatioHelper;"

internal const val FULLSCREEN_LAYOUT_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeFullscreenLayoutHelper;"

internal const val YOUTUBE_ADDON_SETTINGS_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeAddonSettings;"

internal const val YOUTUBE_MAIN_ACTIVITY_CLASS =
    "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;"

internal const val PIVOT_BAR_CLASS =
    "Lcom/google/android/libraries/youtube/rendering/ui/pivotbar/PivotBar;"

internal const val YOUTUBE_ADDON_PREFS_FILE = "morphe_addon_prefs.xml"
private const val YOUTUBE_ARRAYS_XML_PATH = "res/values/arrays.xml"

internal const val MORPHE_CATEGORY_TAG =
    "app.morphe.extension.shared.settings.preference.TitledPreferenceCategory"

internal const val MORPHE_SWITCH_TAG =
    "app.morphe.extension.shared.settings.preference.BooleanSettingPreference"

internal const val MORPHE_LIST_TAG =
    "app.morphe.extension.shared.settings.preference.CustomDialogListPreference"

internal const val MORPHE_SEEKBAR_TAG =
    "app.morphe.extension.shared.settings.preference.SeekBarPreference"

internal const val YOUTUBE_ADDON_RESET_PREF_TAG =
    "app.morphe.extension.youtube.patches.fullscreen.YouTubeAddonPreference"

internal const val YOUTUBE_GLASS_BLUR_PREF_TAG =
    "app.morphe.extension.youtube.patches.fullscreen.YouTubeGlassBlurPreference"

internal const val YOUTUBE_FULLSCREEN_LAYOUT_PREF_TAG =
    "app.morphe.extension.youtube.patches.fullscreen.YouTubeFullscreenLayoutPreference"

internal const val YOUTUBE_FULLSCREEN_LAYOUT_DIAG_PREF_TAG =
    "app.morphe.extension.youtube.patches.fullscreen.YouTubeFullscreenLayoutDiagnosticsPreference"

/**
 * YouTube compatibility targeting YouTube v21.49.127-SECONDARY and v21.49.124 alongside upstream Morphe targets.
 */
internal val COMPATIBILITY_YOUTUBE_ANY = Compatibility(
    name = "YouTube",
    packageName = "com.google.android.youtube",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF0033,
    signatures = COMPATIBILITY_YOUTUBE.signatures,
    targets = buildList {
        add(AppTarget(version = "21.49.127-SECONDARY", minSdk = 26))
        add(AppTarget(version = "21.49.124", minSdk = 26))
        COMPATIBILITY_YOUTUBE.targets.forEach { target ->
            if (target.version != "21.49.127-SECONDARY" && target.version != "21.49.124") {
                add(target)
            }
        }
        if (none { it.version == null }) {
            add(AppTarget(version = null, minSdk = 26))
        }
    }
)

internal object YtFullscreenMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = YOUTUBE_MAIN_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object YtFullscreenStatusBarBackgroundShowFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = "V",
        parameters = listOf(),
        filters = listOf(
            methodCall(smali = "Landroid/view/View;->bringToFront()V"),
            methodCall(smali = "Landroid/view/View;->getParent()Landroid/view/ViewParent;"),
            methodCall(smali = "Landroid/view/View;->bringToFront()V")
        )
    ),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(smali = "Landroid/view/View;->setVisibility(I)V"),
        methodCall(smali = "Landroid/view/View;->setBackgroundColor(I)V")
    )
)

private object YtPivotBarConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        string("com.google.android.apps.youtube.app.endpoint.flags")
    )
)

private object YtInitializeButtonsFingerprint : Fingerprint(
    classFingerprint = YtPivotBarConstructorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("FEvideo_picker")
    )
)

private object YtNavigationEnumFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    strings = listOf(
        "PIVOT_HOME",
        "TAB_SHORTS",
        "CREATION_TAB_LARGE",
        "PIVOT_SUBSCRIPTIONS",
        "TAB_ACTIVITY",
        "VIDEO_LIBRARY_WHITE",
        "INCOGNITO_CIRCLE"
    ),
    custom = { _, classDef ->
        !classDef.type.startsWith("Lapp/morphe")
    }
)

private object YtPivotBarSetSelectedFingerprint : Fingerprint(
    definingClass = PIVOT_BAR_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "Z"),
    filters = listOf(
        methodCall(name = "setSelected")
    )
)

private object YtMorphePreferenceFragmentInitializeFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/youtube/settings/preference/YouTubePreferenceFragment;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "sortPreferenceGroups")
    )
)

private object YtMorphePreferenceFragmentInitializeSimpleFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/youtube/settings/preference/YouTubePreferenceFragment;",
    name = "initialize",
    returnType = "V",
    parameters = listOf()
)

private object YtAbstractPreferenceFragmentInitializeFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/shared/settings/preference/AbstractPreferenceFragment;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "sortPreferenceGroups")
    )
)

internal fun hookPivotBarEnumTrackingIfNeeded() {
    YtNavigationEnumFingerprint.clearMatch()
    val navigationEnumClassName = YtNavigationEnumFingerprint.originalClassDef.type

    YtPivotBarConstructorFingerprint.clearMatch()
    YtInitializeButtonsFingerprint.clearMatch()
    YtInitializeButtonsFingerprint.method.apply {
        val instrs = implementation?.instructions?.toList() ?: return@apply
        val alreadyHooked = instrs.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
            ref != null && ref.definingClass == EXTENSION_CLASS && ref.name == "onNavigationEnumLoaded"
        }
        if (alreadyHooked) {
            return@apply
        }

        for (i in instrs.indices.reversed()) {
            if (i + 1 >= instrs.size || instrs[i + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
                continue
            }
            val insn = instrs[i]
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>() ?: continue
            val resultReg = (instrs[i + 1] as OneRegisterInstruction).registerA

            if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE)
                && ref.definingClass == navigationEnumClassName
                && ref.returnType == navigationEnumClassName
            ) {
                addInstruction(
                    i + 2,
                    "invoke-static/range { v$resultReg .. v$resultReg }, " +
                        "$EXTENSION_CLASS->onNavigationEnumLoaded(Ljava/lang/Enum;)V"
                )
            } else if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE)
                && ref.definingClass == PIVOT_BAR_CLASS
                && ref.returnType == "Landroid/view/View;"
            ) {
                val params = ref.parameterTypes
                val isImageResourceStyledTab = params.size == 4
                    && params[1].toString() == "Z"
                    && params[2].toString() == "I"
                val isStandardTab = params.firstOrNull()?.toString() == "Landroid/graphics/drawable/Drawable;"
                    || params.firstOrNull()?.toString() == "I"

                if (isImageResourceStyledTab) {
                    addInstruction(
                        i + 2,
                        "invoke-static/range { v$resultReg .. v$resultReg }, " +
                            "$EXTENSION_CLASS->onImageResourceTabLoaded(Landroid/view/View;)V"
                    )
                } else if (isStandardTab || params.isNotEmpty()) {
                    addInstruction(
                        i + 2,
                        "invoke-static/range { v$resultReg .. v$resultReg }, " +
                            "$EXTENSION_CLASS->onNavigationTabLoaded(Landroid/view/View;)V"
                    )
                }
            }
        }
    }
}

internal fun hookPivotBarTabSelectedIfNeeded() {
    YtPivotBarSetSelectedFingerprint.clearMatch()
    val match = YtPivotBarSetSelectedFingerprint.match()
    match.method.apply {
        val instrs = implementation?.instructions?.toList() ?: return@apply
        val alreadyHooked = instrs.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
            ref != null && ref.definingClass == EXTENSION_CLASS && ref.name == "onPivotTabSelected"
        }
        if (alreadyHooked) {
            return@apply
        }

        val index = match.instructionMatches.first().index
        val call = getInstruction<FiveRegisterInstruction>(index)
        val viewRegister = call.registerC
        val selectedRegister = call.registerD

        addInstruction(
            index + 1,
            "invoke-static { v$viewRegister, v$selectedRegister }, " +
                "$EXTENSION_CLASS->onPivotTabSelected(Landroid/view/View;Z)V"
        )
    }
}

/**
 * Hooks Morphe's AbstractPreferenceFragment / YouTubePreferenceFragment.initialize() once so add-on
 * Setting instances and SeekBarPreference configs are loaded before XML inflation, live refresh
 * listeners are attached, and any fallback placement runs synchronously before sortPreferenceGroups
 * and toolbar wiring.
 */
internal fun hookYouTubePreferenceFragmentIfNeeded() {
    val hookedMethods = mutableSetOf<String>()

    fun injectPrefInitHook(
        fingerprint: Fingerprint,
        withSortInflatedHook: Boolean
    ): Boolean {
        fingerprint.clearMatch()
        val match = runCatching { fingerprint.matchOrNull() }.getOrNull() ?: return false
        val methodKey = "${match.originalClassDef.type}->${match.method.name}${match.method.parameterTypes}"
        if (!hookedMethods.add(methodKey)) {
            return true
        }
        match.method.apply {
            val instrs = implementation?.instructions?.toList() ?: return@apply
            val alreadyHooked = instrs.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                ref != null
                    && ref.definingClass == YOUTUBE_ADDON_SETTINGS_CLASS
                    && ref.name == "onPreferenceFragmentInitialize"
            }
            if (alreadyHooked) {
                return@apply
            }

            if (withSortInflatedHook && match.instructionMatches.isNotEmpty()) {
                val sortIndex = match.instructionMatches.first().index
                // Insert higher index first so index 0 does not shift sortIndex.
                // Use zero-arg call at sortIndex because R8/D8 can overwrite p0 (e.g. with Resources)
                // before sortPreferenceGroups(), which fails ART bytecode verification if p0 is passed.
                addInstructionsAtControlFlowLabel(
                    sortIndex,
                    "invoke-static { }, " +
                        "$YOUTUBE_ADDON_SETTINGS_CLASS->onPreferenceFragmentInflated()V"
                )
            }
            addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$YOUTUBE_ADDON_SETTINGS_CLASS->onPreferenceFragmentInitialize(Landroid/preference/PreferenceFragment;)V"
            )
        }
        return true
    }

    // Try subclass first if sortPreferenceGroups lives there, otherwise hook AbstractPreferenceFragment.initialize()
    // where sortPreferenceGroups actually executes in morphe-extensions-library.
    val matchedWithSort = injectPrefInitHook(YtMorphePreferenceFragmentInitializeFingerprint, withSortInflatedHook = true)
    if (!matchedWithSort) {
        injectPrefInitHook(YtAbstractPreferenceFragmentInitializeFingerprint, withSortInflatedHook = true)
    }
    // Also ensure YouTubePreferenceFragment.initialize() registers SeekBars if it overrides initialize().
    injectPrefInitHook(YtMorphePreferenceFragmentInitializeSimpleFingerprint, withSortInflatedHook = false)
}

// =========================================================================
// Native Morphe Add-on Settings XML Declaration Helpers
// =========================================================================

private const val MAX_YT_XML_SCAN_NODES = 4096

internal fun XmlElement.findByKey(key: String): XmlElement? {
    val queue = ArrayDeque<XmlElement>()
    queue.addAll(children)
    var visited = 0
    while (queue.isNotEmpty() && visited < MAX_YT_XML_SCAN_NODES) {
        val element = queue.removeFirst()
        visited++
        val elementKey = element.attribute("android:key").orEmpty()
        if (elementKey == key || elementKey.startsWith("${key}_sort_by")) {
            return element
        }
        queue.addAll(element.children)
    }
    return null
}

private fun ensureYouTubeAddOnPrefsFile() {
    val addOnFile = resourceFile(YOUTUBE_ADDON_PREFS_FILE)
    if (!addOnFile.exists()) {
        addOnFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <morphe-add-on-preferences xmlns:android="http://schemas.android.com/apk/res/android">
            </morphe-add-on-preferences>
            """.trimIndent()
        )
    }
}

internal fun registerYouTubeAddonScreen(
    targetScreenKey: String,
    screenKey: String,
    title: String,
    summary: String,
    afterKey: String? = null,
    block: XmlElement.() -> Unit
) {
    ensureYouTubeAddOnPrefsFile()
    resourceXml(YOUTUBE_ADDON_PREFS_FILE).use { xml ->
        if (xml.root.findByKey(screenKey) != null) {
            return@use
        }
        xml.root.appendChild("screen") {
            setAttribute("key", targetScreenKey)
            if (afterKey != null) {
                setAttribute("after", afterKey)
            }
            appendChild("PreferenceScreen") {
                setAttribute("android:key", screenKey)
                setAttribute("android:title", title)
                setAttribute("android:summary", summary)
                block()
            }
        }
    }
}

internal fun registerYouTubeAddonPreferences(
    targetScreenKey: String,
    dedupeKey: String,
    afterKey: String? = null,
    block: XmlElement.() -> Unit
) {
    ensureYouTubeAddOnPrefsFile()
    resourceXml(YOUTUBE_ADDON_PREFS_FILE).use { xml ->
        if (xml.root.findByKey(dedupeKey) != null) {
            return@use
        }
        xml.root.appendChild("screen") {
            setAttribute("key", targetScreenKey)
            if (afterKey != null) {
                setAttribute("after", afterKey)
            }
            block()
        }
    }
}

internal fun XmlElement.appendCategory(
    key: String,
    title: String,
    block: XmlElement.() -> Unit
) {
    appendChild(MORPHE_CATEGORY_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        block()
    }
}

internal fun XmlElement.appendSwitch(
    key: String,
    title: String,
    summary: String
) {
    appendChild(MORPHE_SWITCH_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        setAttribute("android:summary", summary)
    }
}

internal fun XmlElement.appendList(
    key: String,
    title: String,
    entriesArray: String,
    entryValuesArray: String
) {
    appendChild(MORPHE_LIST_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        setAttribute("android:entries", "@array/$entriesArray")
        setAttribute("android:entryValues", "@array/$entryValuesArray")
    }
}

internal fun XmlElement.appendSeekBar(
    key: String,
    title: String,
    summary: String
) {
    appendChild(MORPHE_SEEKBAR_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        setAttribute("android:summary", summary)
    }
}

internal fun XmlElement.appendResetPreference(
    key: String,
    title: String,
    summary: String
) {
    appendChild(YOUTUBE_ADDON_RESET_PREF_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        setAttribute("android:summary", summary)
    }
}

internal fun registerYouTubeStringArrays(
    entriesName: String,
    entries: List<String>,
    valuesName: String,
    values: List<String>
) {
    val arraysFile = resourceFile(YOUTUBE_ARRAYS_XML_PATH)
    if (!arraysFile.exists()) {
        arraysFile.parentFile?.mkdirs()
        arraysFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
            </resources>
            """.trimIndent()
        )
    }

    resourceXml(YOUTUBE_ARRAYS_XML_PATH).use { xml ->
        appendStringArrayIfAbsent(xml.root, entriesName, entries)
        appendStringArrayIfAbsent(xml.root, valuesName, values)
    }
}

private fun appendStringArrayIfAbsent(
    resourcesRoot: XmlElement,
    name: String,
    items: List<String>
) {
    val exists = resourcesRoot.children.any { child ->
        child.tag == "string-array" && child.attribute("name") == name
    }
    if (exists) {
        return
    }
    resourcesRoot.appendChild("string-array") {
        setAttribute("name", name)
        items.forEach { item ->
            appendChild("item") {
                text = item
            }
        }
    }
}
