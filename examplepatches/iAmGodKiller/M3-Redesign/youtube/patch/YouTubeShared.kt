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
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.string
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

internal const val SLEEP_TIMER_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeSleepTimerHelper;"

internal const val UNIFIED_MENUS_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeUnifiedMenusHelper;"

internal const val YOUTUBE_MAIN_ACTIVITY_CLASS =
    "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;"

internal const val PIVOT_BAR_CLASS =
    "Lcom/google/android/libraries/youtube/rendering/ui/pivotbar/PivotBar;"

internal const val YOUTUBE_ADDON_PREFS_FILE = "morphe_addon_prefs.xml"

internal const val YOUTUBE_ADDON_PREFERENCE_TAG =
    "app.morphe.extension.youtube.patches.fullscreen.YouTubeAddonPreference"

internal const val YOUTUBE_GLASS_BLUR_PREFERENCE_TAG =
    "app.morphe.extension.youtube.patches.fullscreen.YouTubeGlassBlurPreference"

internal val YOUTUBE_PREF_XML_PATHS = arrayOf(
    "res/xml/morphe_prefs.xml",
    "res/xml/morphe_prefs_icons.xml",
    "res/xml/morphe_prefs_icons_bold.xml"
)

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

// =========================================================================
// Shared Morphe Settings XML Registration & Submenu Injection Helpers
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

internal fun XmlElement.findByKeyContains(vararg fragments: String): XmlElement? {
    val queue = ArrayDeque<XmlElement>()
    queue.addAll(children)
    var visited = 0
    while (queue.isNotEmpty() && visited < MAX_YT_XML_SCAN_NODES) {
        val element = queue.removeFirst()
        visited++
        val elementKey = element.attribute("android:key").orEmpty().lowercase()
        if (elementKey.isNotEmpty() && fragments.all { elementKey.contains(it) }) {
            return element
        }
        queue.addAll(element.children)
    }
    return null
}

internal fun XmlElement.findParentOfKey(key: String): XmlElement? {
    val queue = ArrayDeque<Pair<XmlElement, XmlElement>>()
    children.forEach { queue.addLast(this to it) }
    var visited = 0
    while (queue.isNotEmpty() && visited < MAX_YT_XML_SCAN_NODES) {
        val (parent, element) = queue.removeFirst()
        visited++
        val elementKey = element.attribute("android:key").orEmpty()
        if (elementKey == key || elementKey.startsWith("${key}_sort_by")) {
            return parent
        }
        element.children.forEach { child -> queue.addLast(element to child) }
    }
    return null
}

internal fun XmlElement.findParentOfKeyContains(vararg fragments: String): XmlElement? {
    val queue = ArrayDeque<Pair<XmlElement, XmlElement>>()
    children.forEach { queue.addLast(this to it) }
    var visited = 0
    while (queue.isNotEmpty() && visited < MAX_YT_XML_SCAN_NODES) {
        val (parent, element) = queue.removeFirst()
        visited++
        val elementKey = element.attribute("android:key").orEmpty().lowercase()
        if (elementKey.isNotEmpty() && fragments.all { elementKey.contains(it) }) {
            return parent
        }
        element.children.forEach { child -> queue.addLast(element to child) }
    }
    return null
}

internal fun registerYouTubeAddonPreference(
    targetScreenKey: String,
    preferenceKey: String,
    title: String,
    preferenceTag: String = YOUTUBE_ADDON_PREFERENCE_TAG
) {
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

    resourceXml(YOUTUBE_ADDON_PREFS_FILE).use { xml ->
        if (xml.root.findByKey(preferenceKey) != null) {
            return@use
        }
        val existingScreen = xml.root.children.firstOrNull { child ->
            child.attribute("key") == targetScreenKey && child.attribute("after") == null
        }
        if (existingScreen != null) {
            existingScreen.appendChild(preferenceTag) {
                setAttribute("android:key", preferenceKey)
                setAttribute("android:title", title)
                setAttribute("android:selectable", "true")
            }
        } else {
            xml.root.appendChild("screen") {
                setAttribute("key", targetScreenKey)
                appendChild(preferenceTag) {
                    setAttribute("android:key", preferenceKey)
                    setAttribute("android:title", title)
                    setAttribute("android:selectable", "true")
                }
            }
        }
    }
}

internal fun injectYouTubeAddonPreferenceIntoPrefs(
    targetScreenKeys: Array<String>,
    preferenceKey: String,
    title: String,
    preferenceTag: String = YOUTUBE_ADDON_PREFERENCE_TAG
) {
    YOUTUBE_PREF_XML_PATHS.forEach { prefPath ->
        resourceXmlOrNull(prefPath)?.use { xml ->
            val rootNode = xml.root
            if (rootNode.findByKey(preferenceKey) != null) {
                return@use
            }
            var targetGroup: XmlElement? = null
            for (screenKey in targetScreenKeys) {
                val found = rootNode.findByKey(screenKey)
                if (found != null) {
                    targetGroup = found
                    break
                }
            }
            (targetGroup ?: rootNode).appendChild(preferenceTag) {
                setAttribute("android:key", preferenceKey)
                setAttribute("android:title", title)
                setAttribute("android:selectable", "true")
            }
        }
    }
}

/**
 * Places the Glass navigation bar blur preference directly inside Morphe's official
 * Glass navigation bar PreferenceScreen (never at root when a glass screen or glass
 * navigation bar preference exists).
 */
internal fun injectYouTubeGlassBlurPreferenceIntoPrefs(
    preferenceKey: String,
    title: String
) {
    YOUTUBE_PREF_XML_PATHS.forEach { prefPath ->
        resourceXmlOrNull(prefPath)?.use { xml ->
            val rootNode = xml.root
            if (rootNode.findByKey(preferenceKey) != null) {
                return@use
            }
            val targetGroup =
                rootNode.findByKey("morphe_navigation_bar_glass_screen")
                    ?: rootNode.findByKey("morphe_glass_navigation_bar_screen")
                    ?: rootNode.findByKeyContains("glass", "screen")
                    ?: rootNode.findParentOfKey("morphe_navigation_bar_glass_opacity")
                    ?: rootNode.findParentOfKey("morphe_navigation_bar_glass_rim_opacity")
                    ?: rootNode.findParentOfKeyContains("glass", "opacity")
                    ?: rootNode.findParentOfKeyContains("glass", "rim")
                    ?: rootNode.findParentOfKey("morphe_navigation_bar_glass")
                    ?: rootNode.findByKey("morphe_navigation_screen")
                    ?: rootNode.findByKey("morphe_nav_bar_screen")
                    ?: rootNode

            targetGroup.appendChild(YOUTUBE_GLASS_BLUR_PREFERENCE_TAG) {
                setAttribute("android:key", preferenceKey)
                setAttribute("android:title", title)
                setAttribute("android:selectable", "true")
            }
        }
    }
}
