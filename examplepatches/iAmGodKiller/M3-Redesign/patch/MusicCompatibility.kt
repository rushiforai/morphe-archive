package app.morphe.patches.music.layout.miniplayer.m3navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.xml.XmlElement
import app.morphe.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val MUSIC_ADDON_PREFS_FILE = "morphe_addon_prefs.xml"
private const val MUSIC_ARRAYS_XML_PATH = "res/values/arrays.xml"

internal const val MORPHE_MUSIC_CATEGORY_TAG =
    "app.morphe.extension.shared.settings.preference.TitledPreferenceCategory"

internal const val MORPHE_MUSIC_SWITCH_TAG =
    "app.morphe.extension.shared.settings.preference.BooleanSettingPreference"

internal const val MORPHE_MUSIC_LIST_TAG =
    "app.morphe.extension.shared.settings.preference.CustomDialogListPreference"

internal const val MORPHE_MUSIC_SEEKBAR_TAG =
    "app.morphe.extension.shared.settings.preference.SeekBarPreference"

internal const val MUSIC_ADDON_RESET_PREF_TAG =
    "app.morphe.extension.music.patches.miniplayer.MusicAddonPreference"

internal const val M3_DUAL_SLIDER_PREF_TAG =
    "app.morphe.extension.music.patches.miniplayer.M3NavigationPreference"

internal const val MUSIC_ADDON_PREFERENCE_CLASS =
    "Lapp/morphe/extension/music/patches/miniplayer/MusicAddonPreference;"

/**
 * Shared YouTube Music compatibility target across all M3-Redesign YouTube Music patches.
 * Targets YouTube Music v9.49.51 along with all official Morphe YouTube Music targets.
 */
internal val COMPATIBILITY_YOUTUBE_MUSIC_ANY = Compatibility(
    name = "YouTube Music",
    packageName = "com.google.android.apps.youtube.music",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF0000,
    signatures = COMPATIBILITY_YOUTUBE_MUSIC.signatures,
    targets = buildList {
        add(
            AppTarget(
                version = "9.49.51",
                minSdk = 26
            )
        )
        COMPATIBILITY_YOUTUBE_MUSIC.targets
            .filter { it.version != null && it.version != "9.49.51" }
            .forEach { add(it) }
    }
)

/**
 * Shared player/miniplayer UI attachment point used by standalone YouTube Music patches.
 */
internal object MusicPlayerAttachFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "mini_player_play_pause_replay_button"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "findViewById",
            location = MatchAfterWithin(12)
        ),
        string("sharedToggleMenuItemMutations")
    )
)

private object MusicMorphePreferenceFragmentInitializeFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/music/settings/preference/MusicPreferenceFragment;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "sortPreferenceGroups")
    )
)

/**
 * Hooks the shared miniplayer constructor before the play/pause findViewById call,
 * passing the parent View register to the given static extension callback.
 */
internal fun hookMusicPlayerAttach(extensionClass: String, methodName: String) {
    MusicPlayerAttachFingerprint.let { match ->
        match.clearMatch()
        match.method.apply {
            val findViewByIdIndex = match.instructionMatches[1].index
            val parentViewRegister = getInstruction<FiveRegisterInstruction>(findViewByIdIndex).registerC

            addInstruction(
                findViewByIdIndex,
                "invoke-static/range { v$parentViewRegister .. v$parentViewRegister }, " +
                    "$extensionClass->$methodName(Landroid/view/View;)V"
            )
        }
    }
}

/**
 * Hooks Morphe's MusicPreferenceFragment.initialize() once so add-on Setting instances and
 * SeekBarPreference configs are registered before XML inflation, live refresh listeners are
 * attached, and any fallback placement runs synchronously before sortPreferenceGroups and
 * toolbar wiring.
 */
internal fun hookMusicPreferenceFragmentIfNeeded() {
    MusicMorphePreferenceFragmentInitializeFingerprint.clearMatch()
    val match = runCatching { MusicMorphePreferenceFragmentInitializeFingerprint.matchOrNull() }
        .getOrNull() ?: return

    match.method.apply {
        val instrs = implementation?.instructions?.toList() ?: return@apply
        val alreadyHooked = instrs.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
            ref != null
                && ref.definingClass == MUSIC_ADDON_PREFERENCE_CLASS
                && ref.name == "onPreferenceFragmentInitialize"
        }
        if (alreadyHooked) {
            return@apply
        }

        val sortIndex = match.instructionMatches.first().index
        // Insert higher index first so index 0 does not shift sortIndex.
        addInstruction(
            sortIndex,
            "invoke-static/range { p0 .. p0 }, " +
                "$MUSIC_ADDON_PREFERENCE_CLASS->onPreferenceFragmentInflated(Landroid/preference/PreferenceFragment;)V"
        )
        addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, " +
                "$MUSIC_ADDON_PREFERENCE_CLASS->onPreferenceFragmentInitialize(Landroid/preference/PreferenceFragment;)V"
        )
    }
}

internal fun isFrameworkType(type: String): Boolean =
    type.startsWith("Ljava/") ||
        type.startsWith("Ljavax/") ||
        type.startsWith("Landroid/") ||
        type.startsWith("Landroidx/") ||
        type.startsWith("Lkotlin/") ||
        type.startsWith("Lkotlinx/") ||
        type.startsWith("Ldalvik/")

// =========================================================================
// Native Morphe Add-on Settings XML Declaration Helpers
// =========================================================================

private const val MAX_XML_SCAN_NODES = 4096

internal fun XmlElement.findMusicElementByKey(key: String): XmlElement? {
    val queue = ArrayDeque<XmlElement>()
    queue.addAll(children)
    var visited = 0
    while (queue.isNotEmpty() && visited < MAX_XML_SCAN_NODES) {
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

private fun ensureMusicAddOnPrefsFile() {
    val addOnFile = resourceFile(MUSIC_ADDON_PREFS_FILE)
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

internal fun registerMusicAddonScreen(
    targetScreenKey: String,
    screenKey: String,
    title: String,
    summary: String,
    afterKey: String? = null,
    block: XmlElement.() -> Unit
) {
    ensureMusicAddOnPrefsFile()
    resourceXml(MUSIC_ADDON_PREFS_FILE).use { xml ->
        if (xml.root.findMusicElementByKey(screenKey) != null) {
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

internal fun XmlElement.appendMusicCategory(
    key: String,
    title: String,
    block: XmlElement.() -> Unit
) {
    appendChild(MORPHE_MUSIC_CATEGORY_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        block()
    }
}

internal fun XmlElement.appendMusicSwitch(
    key: String,
    title: String,
    summary: String
) {
    appendChild(MORPHE_MUSIC_SWITCH_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        setAttribute("android:summary", summary)
    }
}

internal fun XmlElement.appendMusicList(
    key: String,
    title: String,
    entriesArray: String,
    entryValuesArray: String
) {
    appendChild(MORPHE_MUSIC_LIST_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        setAttribute("android:entries", "@array/$entriesArray")
        setAttribute("android:entryValues", "@array/$entryValuesArray")
    }
}

internal fun XmlElement.appendMusicSeekBar(
    key: String,
    title: String,
    summary: String
) {
    appendChild(MORPHE_MUSIC_SEEKBAR_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        setAttribute("android:summary", summary)
    }
}

internal fun XmlElement.appendMusicDualSlider(
    key: String,
    title: String
) {
    appendChild(M3_DUAL_SLIDER_PREF_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
    }
}

internal fun XmlElement.appendMusicResetPreference(
    key: String,
    title: String,
    summary: String
) {
    appendChild(MUSIC_ADDON_RESET_PREF_TAG) {
        setAttribute("android:key", key)
        setAttribute("android:title", title)
        setAttribute("android:summary", summary)
    }
}

internal fun registerMusicStringArrays(
    entriesName: String,
    entries: List<String>,
    valuesName: String,
    values: List<String>
) {
    val arraysFile = resourceFile(MUSIC_ARRAYS_XML_PATH)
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

    resourceXml(MUSIC_ARRAYS_XML_PATH).use { xml ->
        appendMusicStringArrayIfAbsent(xml.root, entriesName, entries)
        appendMusicStringArrayIfAbsent(xml.root, valuesName, values)
    }
}

private fun appendMusicStringArrayIfAbsent(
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
