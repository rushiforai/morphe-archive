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
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.xml.XmlElement
import app.morphe.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

internal const val MUSIC_ADDON_PREFS_FILE = "morphe_addon_prefs.xml"
internal const val MUSIC_ADDON_PREFERENCE_TAG =
    "app.morphe.extension.music.patches.miniplayer.MusicAddonPreference"

internal val MUSIC_PREF_XML_PATHS = arrayOf(
    "res/xml/morphe_prefs.xml",
    "res/xml/morphe_prefs_icons.xml",
    "res/xml/morphe_prefs_icons_bold.xml"
)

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

internal fun isFrameworkType(type: String): Boolean =
    type.startsWith("Ljava/") ||
        type.startsWith("Ljavax/") ||
        type.startsWith("Landroid/") ||
        type.startsWith("Landroidx/") ||
        type.startsWith("Lkotlin/") ||
        type.startsWith("Lkotlinx/") ||
        type.startsWith("Ldalvik/")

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

internal fun XmlElement.findMusicScreenContaining(token: String): XmlElement? {
    val needle = token.lowercase()
    val queue = ArrayDeque<XmlElement>()
    queue.addAll(children)
    var visited = 0
    var fallback: XmlElement? = null
    while (queue.isNotEmpty() && visited < MAX_XML_SCAN_NODES) {
        val element = queue.removeFirst()
        visited++
        val elementKey = element.attribute("android:key").orEmpty().lowercase()
        if (element.children.isNotEmpty() && elementKey.contains(needle)) {
            if (elementKey.contains("screen")) {
                return element
            }
            if (fallback == null) {
                fallback = element
            }
        }
        queue.addAll(element.children)
    }
    return fallback
}

internal fun registerMusicAddonPreference(
    targetScreenKey: String,
    preferenceKey: String,
    title: String
) {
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

    resourceXml(MUSIC_ADDON_PREFS_FILE).use { xml ->
        if (xml.root.findMusicElementByKey(preferenceKey) != null) {
            return@use
        }
        val existingScreen = xml.root.children.firstOrNull { child ->
            child.attribute("key") == targetScreenKey && child.attribute("after") == null
        }
        if (existingScreen != null) {
            existingScreen.appendChild(MUSIC_ADDON_PREFERENCE_TAG) {
                setAttribute("android:key", preferenceKey)
                setAttribute("android:title", title)
                setAttribute("android:selectable", "true")
            }
        } else {
            xml.root.appendChild("screen") {
                setAttribute("key", targetScreenKey)
                appendChild(MUSIC_ADDON_PREFERENCE_TAG) {
                    setAttribute("android:key", preferenceKey)
                    setAttribute("android:title", title)
                    setAttribute("android:selectable", "true")
                }
            }
        }
    }
}

internal fun injectMusicAddonPreferenceIntoPrefs(
    targetScreenKeys: List<String>,
    fallbackToken: String,
    preferenceKey: String,
    title: String
) {
    MUSIC_PREF_XML_PATHS.forEach { prefPath ->
        resourceXmlOrNull(prefPath)?.use { xml ->
            val rootNode = xml.root
            if (rootNode.findMusicElementByKey(preferenceKey) != null) {
                return@use
            }
            var target: XmlElement? = null
            for (screenKey in targetScreenKeys) {
                target = rootNode.findMusicElementByKey(screenKey)
                if (target != null) break
            }
            if (target == null) {
                target = rootNode.findMusicScreenContaining(fallbackToken)
            }
            val dest = target ?: rootNode
            dest.appendChild(MUSIC_ADDON_PREFERENCE_TAG) {
                setAttribute("android:key", preferenceKey)
                setAttribute("android:title", title)
                setAttribute("android:selectable", "true")
            }
        }
    }
}
