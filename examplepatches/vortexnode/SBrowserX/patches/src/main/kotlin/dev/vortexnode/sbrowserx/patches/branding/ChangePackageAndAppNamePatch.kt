package dev.vortexnode.sbrowserx.patches.branding

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.vortexnode.sbrowserx.shared.Constants.ANDROID_NS
import dev.vortexnode.sbrowserx.shared.Constants.COMPATIBILITY_SBROWSER
import dev.vortexnode.sbrowserx.shared.Constants.SBROWSER_DEFAULT_APP_NAME
import dev.vortexnode.sbrowserx.shared.Constants.SBROWSER_DEFAULT_PATCHED_PACKAGE_NAME
import dev.vortexnode.sbrowserx.shared.Constants.SBROWSER_PACKAGE_NAME
import org.w3c.dom.Element

private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private const val LEGACY_BROWSER_PREFIX = "com.sec.android.app.browser"
private const val SBROWSER_PROVIDER_CLASS =
    "Lcom/sec/android/app/sbrowser/sites/provider/SBrowserProvider;"

private val EXACT_AUTHORITY_SUFFIXES = setOf(
    "aiSummary",
    "aiOnDeviceOptionsProvider",
    "androidx-startup",
    "recentDownloadSearch",
    "recentWebsiteSearch",
    "webPushNotification",
    "notificationsearchkeywords",
    "searchindexables",
    "ManageAppDataProvider",
    "browser",
    "migration",
    "operatorbookmarks",
    "ChromeBrowserProvider",
    "BrowserProviderProxy",
    "card",
    "sfinder.searchprovider",
    "bnrDocuments",
    "sbrowser2",
    "FileProvider",
    "DownloadFileProvider",
    "mediahistory",
    "quickaccesspinned",
    "searchengine",
    "mostvisited",
    "sitessearchkeywords",
    "settingsearchkeywords",
    "scloud.quickaccess.sync",
    "scloud.quickaccess.sync2",
    "backup",
    "backup2",
    "scloud.sync",
    "provider.DumpProvider",
    "account",
    "handoffData",
    "sync.setting.provider",
    "PageContentProvider",
    "CapsuleProvider",
    "provider.routines.v3",
    "mlkitinitprovider",
    "widget",
    "widget2",
)

private const val ICON_SBROWSERX = "sbrowserx"
private const val ICON_ORIGINAL = "original"
private const val ICON_ONEGLASS = "oneglass"

internal object SBrowserPackageRenameTarget {
    @Volatile
    var packageName: String? = null

    @Volatile
    var appName: String = SBROWSER_DEFAULT_APP_NAME

    @Volatile
    var selectedIcon: String = ICON_SBROWSERX
}

internal val changePackageAndAppNameResourcePatch = resourcePatch(
    description = "Allows changing the app name and package name so the modified browser can be installed alongside the original Samsung Internet.",
) {
    finalize {
        val newPackage = SBrowserPackageRenameTarget.packageName ?: SBROWSER_DEFAULT_PATCHED_PACKAGE_NAME
        val newAppName = SBrowserPackageRenameTarget.appName

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
                ?: error("AndroidManifest.xml is missing root <manifest> element")

            val application = root.getElementsByTagName("application").item(0) as? Element
                ?: error("AndroidManifest.xml is missing <application> element")

            if (newPackage != SBROWSER_PACKAGE_NAME) {
                root.setAttribute("package", newPackage)
                rewriteManifestForClone(root, application, SBROWSER_PACKAGE_NAME, newPackage)
            }

            setAndroidLabel(application, newAppName)
            rewriteAppLabels(root, newAppName)

            if (SBrowserPackageRenameTarget.selectedIcon == ICON_ONEGLASS) {
                application.setAttributeNS(ANDROID_NS, "android:icon", "@drawable/internet_foreground")
                if (application.hasAttributeNS(ANDROID_NS, "roundIcon") || application.hasAttribute("android:roundIcon")) {
                    application.setAttributeNS(ANDROID_NS, "android:roundIcon", "@drawable/internet_foreground")
                }
                for (tag in listOf("activity", "activity-alias")) {
                    val nodes = application.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val ic = el.getAttributeNS(ANDROID_NS, "icon").ifEmpty { el.getAttribute("android:icon") }
                        if (ic.contains("sbrowser_icon") || ic.contains("sbrowser_beta_icon")) {
                            el.setAttributeNS(ANDROID_NS, "android:icon", "@drawable/internet_foreground")
                        }
                        val ric = el.getAttributeNS(ANDROID_NS, "roundIcon").ifEmpty { el.getAttribute("android:roundIcon") }
                        if (ric.contains("sbrowser_icon") || ric.contains("sbrowser_beta_icon")) {
                            el.setAttributeNS(ANDROID_NS, "android:roundIcon", "@drawable/internet_foreground")
                        }
                    }
                }
            }
        }

        // Also update app_name & app_name_internet in res/values*/strings.xml so Share sheet,
        // package managers, and One UI salescode aliases never fall back to "Samsung Browser".
        val resDir = get("res")
        if (newPackage != SBROWSER_PACKAGE_NAME) {
            val pkgUtf8 = SBROWSER_PACKAGE_NAME.toByteArray(Charsets.UTF_8)
            val pkgUtf16 = SBROWSER_PACKAGE_NAME.toByteArray(Charsets.UTF_16LE)
            val candidateRelPaths = linkedSetOf(
                // AAPT2 path-shortened launcher shortcuts XML in Samsung Internet 31.0.2.41 / 31.0.2.62
                "res/HUM.xml",
                "res/xml/launchershortcuts.xml",
            )
            if (resDir.exists() && resDir.isDirectory) {
                resDir.listFiles()?.forEach { entry ->
                    if (entry.isFile && entry.name.endsWith(".xml")) {
                        candidateRelPaths.add("res/${entry.name}")
                    } else if (entry.isDirectory && (entry.name == "xml" || entry.name.startsWith("xml-"))) {
                        entry.listFiles()?.forEach { xmlFile ->
                            if (xmlFile.isFile && xmlFile.name.endsWith(".xml")) {
                                candidateRelPaths.add("res/${entry.name}/${xmlFile.name}")
                            }
                        }
                    }
                }
            }
            for (relPath in candidateRelPaths) {
                // Always request via ResourceContext.get(relPath) so Morphe extracts it lazily and tracks edits for repacking.
                val xmlFile = get(relPath)
                if (!xmlFile.exists() || !xmlFile.isFile) continue
                val bytes = xmlFile.readBytes()
                val isBinaryAxml = bytes.size >= 36 &&
                    bytes[0] == 0x03.toByte() && bytes[1] == 0x00.toByte() &&
                    bytes[2] == 0x08.toByte() && bytes[3] == 0x00.toByte()
                val shouldInspect = xmlFile.name.contains("shortcut", ignoreCase = true) ||
                    containsBytes(bytes, pkgUtf8) || containsBytes(bytes, pkgUtf16)
                if (!shouldInspect) continue
                if (isBinaryAxml) {
                    try {
                        patchBinaryXmlPackageStrings(xmlFile, bytes, SBROWSER_PACKAGE_NAME, newPackage)
                    } catch (_: Throwable) {}
                    continue
                }
                try {
                    document(relPath).use { doc ->
                        val nodes = doc.getElementsByTagName("*")
                        for (i in 0 until nodes.length) {
                            val el = nodes.item(i) as? Element ?: continue
                            val tp = getAndroidAttr(el, "targetPackage")
                            if (tp == SBROWSER_PACKAGE_NAME) {
                                setAndroidAttr(el, "targetPackage", newPackage)
                            }
                            val ssa = getAndroidAttr(el, "searchSuggestAuthority")
                            if (ssa.startsWith("$SBROWSER_PACKAGE_NAME.") &&
                                EXACT_AUTHORITY_SUFFIXES.contains(ssa.removePrefix("$SBROWSER_PACKAGE_NAME."))
                            ) {
                                setAndroidAttr(el, "searchSuggestAuthority", newPackage + ssa.removePrefix(SBROWSER_PACKAGE_NAME))
                            }
                            if (el.tagName == "extras-attr" &&
                                getAndroidAttr(el, "name") == "packageName" &&
                                getAndroidAttr(el, "value") == SBROWSER_PACKAGE_NAME
                            ) {
                                setAndroidAttr(el, "value", newPackage)
                            }
                        }
                    }
                } catch (_: Throwable) {}
            }
        }

        if (resDir.exists() && resDir.isDirectory) {
            resDir.listFiles()?.forEach { valuesDir ->
                if (valuesDir.isDirectory && (valuesDir.name == "values" || valuesDir.name.startsWith("values-"))) {
                    val stringsFile = java.io.File(valuesDir, "strings.xml")
                    if (stringsFile.exists() && stringsFile.isFile) {
                        val content = stringsFile.readText(Charsets.UTF_8)
                        if (content.contains("name=\"app_name\"") || content.contains("name=\"app_name_internet\"")) {
                            val escaped = escapeXmlText(newAppName)
                            val updated = content
                                .replace(Regex("""(<string\s+name="app_name"[^>]*>)[^<]*(</string>)""")) { m -> m.groupValues[1] + escaped + m.groupValues[2] }
                                .replace(Regex("""(<string\s+name="app_name_internet"[^>]*>)[^<]*(</string>)""")) { m -> m.groupValues[1] + escaped + m.groupValues[2] }
                            if (updated != content) {
                                stringsFile.writeText(updated, Charsets.UTF_8)
                            }
                        }
                    }
                }
            }
        }

        val arscFile = get("resources.arsc")
        if (arscFile.exists() && arscFile.isFile) {
            patchResourcesArscAppName(arscFile, newAppName)
        }

        // Apply selected launcher icon across all densities + monochrome theme
        val selectedIcon = SBrowserPackageRenameTarget.selectedIcon
        if (selectedIcon == ICON_SBROWSERX || selectedIcon == ICON_ONEGLASS) {
            val iconDir = if (selectedIcon == ICON_ONEGLASS) "sbrowserx/icon_oneglass" else "sbrowserx/icon"
            val densities = if (selectedIcon == ICON_ONEGLASS) {
                listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
            } else {
                listOf("mdpi", "xhdpi", "xxhdpi")
            }
            val iconClassLoader = SBrowserPackageRenameTarget::class.java.classLoader
            for (density in densities) {
                for (fileName in listOf("internet_foreground.webp", "internet_color_theme.webp")) {
                    val targetFile = get("res/drawable-$density/$fileName")
                    if (targetFile.exists()) {
                        iconClassLoader.getResourceAsStream("$iconDir/drawable-$density/$fileName")?.use { input ->
                            targetFile.outputStream().use { output -> input.copyTo(output) }
                        }
                    }
                }
            }
            if (selectedIcon == ICON_ONEGLASS) {
                // Convert <adaptive-icon> XMLs to plain <bitmap> referencing @drawable/internet_foreground
                // without deleting any file from resources.arsc, so Android renders the transparent PNG/WebP
                // directly over the wallpaper at 100% scale with no black adaptive mask.
                for (mipmapXmlPath in listOf(
                    "res/mipmap-anydpi-v26/sbrowser_icon.xml",
                    "res/mipmap-anydpi/sbrowser_icon.xml",
                    "res/mipmap-anydpi-v26/sbrowser_beta_icon.xml",
                    "res/mipmap-anydpi/sbrowser_beta_icon.xml",
                )) {
                    val xmlFile = get(mipmapXmlPath)
                    if (xmlFile.exists()) {
                        document(mipmapXmlPath).use { doc ->
                            val root = doc.documentElement
                            if (root != null) {
                                val bitmapEl = doc.createElement("bitmap")
                                bitmapEl.setAttribute("xmlns:android", ANDROID_NS)
                                bitmapEl.setAttributeNS(ANDROID_NS, "android:src", "@drawable/internet_foreground")
                                doc.replaceChild(bitmapEl, root)
                            }
                        }
                    }
                }
            }
            if (selectedIcon == ICON_ONEGLASS && resDir.exists() && resDir.isDirectory) {
                val transparentShape = """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#00000000" />
</shape>
""".trimIndent()
                resDir.listFiles()?.forEach { dir ->
                    if (dir.isDirectory && (dir.name.startsWith("drawable") || dir.name.startsWith("mipmap"))) {
                        val bgXml = java.io.File(dir, "internet_background.xml")
                        if (bgXml.exists()) {
                            bgXml.writeText(transparentShape, Charsets.UTF_8)
                        }
                        val bgWebp = java.io.File(dir, "internet_background.webp")
                        if (bgWebp.exists()) {
                            iconClassLoader.getResourceAsStream("$iconDir/transparent_bg.webp")?.use { input ->
                                bgWebp.outputStream().use { output -> input.copyTo(output) }
                            }
                        }
                        val bgPng = java.io.File(dir, "internet_background.png")
                        if (bgPng.exists()) {
                            iconClassLoader.getResourceAsStream("$iconDir/transparent_bg.png")?.use { input ->
                                bgPng.outputStream().use { output -> input.copyTo(output) }
                            }
                        }
                    }
                    if (dir.isDirectory && (dir.name == "values" || dir.name.startsWith("values-"))) {
                        val colorsFile = java.io.File(dir, "colors.xml")
                        if (colorsFile.exists() && colorsFile.isFile) {
                            val content = colorsFile.readText(Charsets.UTF_8)
                            if (content.contains("internet_background") || content.contains("ic_launcher_background")) {
                                val updated = content
                                    .replace(Regex("""(<color\s+name="internet_background[^"]*"[^>]*>)[^<]*(</color>)""")) { m -> m.groupValues[1] + "#00000000" + m.groupValues[2] }
                                    .replace(Regex("""(<color\s+name="ic_launcher_background[^"]*"[^>]*>)[^<]*(</color>)""")) { m -> m.groupValues[1] + "#00000000" + m.groupValues[2] }
                                if (updated != content) {
                                    colorsFile.writeText(updated, Charsets.UTF_8)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val changePackageAndAppNamePatch = bytecodePatch(
    name = "Change package and app name",
    description = "Changes the package name, custom permissions, provider authorities, internal content:// URIs, UriMatcher rules, app display name, and launcher icon (SBrowserX X logo, original Samsung Internet, or OneGlass by Eatos) so SBrowserX runs cleanly alongside stock Samsung Internet.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBROWSER)

    dependsOn(changePackageAndAppNameResourcePatch)

    val targetPackageName = stringOption(
        key = "package_name",
        default = SBROWSER_DEFAULT_PATCHED_PACKAGE_NAME,
        values = linkedMapOf(
            SBROWSER_DEFAULT_PATCHED_PACKAGE_NAME to SBROWSER_DEFAULT_PATCHED_PACKAGE_NAME,
            SBROWSER_PACKAGE_NAME to SBROWSER_PACKAGE_NAME,
        ),
        title = "Package name",
        description = "Custom Android package name for the patched browser.",
        required = true,
    ) { value ->
        value != null && PACKAGE_NAME_REGEX.matches(value.trim())
    }

    val targetAppName = stringOption(
        key = "app_name",
        default = SBROWSER_DEFAULT_APP_NAME,
        values = linkedMapOf(
            SBROWSER_DEFAULT_APP_NAME to SBROWSER_DEFAULT_APP_NAME,
            "Samsung Internet" to "Samsung Internet",
        ),
        title = "App name",
        description = "Custom launcher display name for the patched browser.",
        required = true,
    ) { value ->
        !value.isNullOrBlank()
    }

    val targetAppIcon = stringOption(
        key = "app_icon",
        default = ICON_SBROWSERX,
        values = linkedMapOf(
            "SBrowserX (X logo)" to ICON_SBROWSERX,
            "Original Samsung Internet" to ICON_ORIGINAL,
            "OneGlass (Eatos)" to ICON_ONEGLASS,
        ),
        title = "App icon",
        description = "Choose between the SBrowserX icon with the X logo (default), the original Samsung Internet icon, or the OneGlass icon by Eatos.",
        required = true,
    ) { value ->
        val trimmed = value?.trim()
        trimmed == ICON_SBROWSERX || trimmed == ICON_ORIGINAL || trimmed == ICON_ONEGLASS
    }

    execute {
        val newPackage = checkNotNull(targetPackageName.value).trim()
        val newAppName = checkNotNull(targetAppName.value).trim()
        val selectedIcon = checkNotNull(targetAppIcon.value).trim()
        require(PACKAGE_NAME_REGEX.matches(newPackage)) {
            "Invalid package name: '$newPackage'"
        }
        require(newAppName.isNotEmpty()) {
            "App name cannot be blank"
        }

        SBrowserPackageRenameTarget.packageName = newPackage
        SBrowserPackageRenameTarget.appName = newAppName
        SBrowserPackageRenameTarget.selectedIcon = selectedIcon

        if (newPackage == SBROWSER_PACKAGE_NAME) return@execute

        val classesToPatch = mutableListOf<String>()
        classDefForEach { classDef ->
            val skipExactPkg = classDef.type == "Lcom/osp/app/signin/sasdk/browser/BrowserUtil;"
            val hasCandidate = classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
                        val str = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                        str != null && rewriteCloneString(str, newPackage, !skipExactPkg) != str
                    } else {
                        false
                    }
                } == true
            }
            if (hasCandidate) {
                classesToPatch.add(classDef.type)
            }
        }

        for (classType in classesToPatch) {
            val skipExactPkg = classType == "Lcom/osp/app/signin/sasdk/browser/BrowserUtil;"
            val mutableClass = mutableClassDefBy(classType)
            for (method in mutableClass.methods) {
                val impl = method.implementation ?: continue
                val instructions = impl.instructions
                for (index in instructions.indices) {
                    val insn = instructions[index]
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? StringReference ?: continue
                    val original = ref.string
                    val updated = rewriteCloneString(original, newPackage, !skipExactPkg)
                    if (updated != original) {
                        val reg = (insn as OneRegisterInstruction).registerA
                        method.replaceInstruction(index, "const-string v$reg, \"${escapeSmali(updated)}\"")
                    }
                }
            }
        }
    }
}

private fun rewriteCloneString(
    value: String,
    newPkg: String,
    rewriteExactPkg: Boolean,
): String {
    val oldPkg = SBROWSER_PACKAGE_NAME
    return when {
        rewriteExactPkg && value == oldPkg -> newPkg

        value.startsWith("content://$oldPkg/") ||
            value.startsWith("content://$oldPkg.") ||
            value == "content://$oldPkg" ->
            "content://$newPkg" + value.removePrefix("content://$oldPkg")

        value.startsWith("/data/data/$oldPkg") ->
            "/data/data/$newPkg" + value.removePrefix("/data/data/$oldPkg")

        value == "${oldPkg}_preferences.xml" ->
            "${newPkg}_preferences.xml"

        value.startsWith("$oldPkg.permission.") ||
            value.startsWith("$oldPkg.operatorbookmarks.permission.") ||
            value == "$oldPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" ->
            newPkg + value.removePrefix(oldPkg)

        value.startsWith("$LEGACY_BROWSER_PREFIX.permission.") ->
            "$newPkg.legacy" + value.removePrefix(LEGACY_BROWSER_PREFIX)

        value == "$oldPkg.webapp.WebappManager.ACTION_START_WEBAPP" ->
            "$newPkg.webapp.WebappManager.ACTION_START_WEBAPP"

        value.startsWith("$oldPkg.") && EXACT_AUTHORITY_SUFFIXES.contains(value.removePrefix("$oldPkg.")) ->
            newPkg + value.removePrefix(oldPkg)

        else -> value
    }
}

private fun escapeSmali(input: String): String =
    input.replace("\\", "\\\\").replace("\"", "\\\"")

private fun escapeXmlText(input: String): String =
    input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "\\'")

private fun setAndroidLabel(el: Element, value: String) {
    try {
        el.removeAttributeNS(ANDROID_NS, "label")
    } catch (_: Throwable) {}
    try {
        el.removeAttribute("android:label")
    } catch (_: Throwable) {}
    el.setAttributeNS(ANDROID_NS, "android:label", value)
}

private fun containsBytes(haystack: ByteArray, needle: ByteArray): Boolean {
    if (needle.isEmpty() || haystack.size < needle.size) return false
    outer@ for (i in 0..haystack.size - needle.size) {
        for (j in needle.indices) {
            if (haystack[i + j] != needle[j]) continue@outer
        }
        return true
    }
    return false
}

private fun setAndroidAttr(el: Element, localName: String, value: String) {
    try {
        el.removeAttributeNS(ANDROID_NS, localName)
    } catch (_: Throwable) {}
    try {
        el.removeAttribute("android:$localName")
    } catch (_: Throwable) {}
    el.setAttributeNS(ANDROID_NS, "android:$localName", value)
}

private fun getAndroidAttr(el: Element, localName: String): String {
    val nsVal = el.getAttributeNS(ANDROID_NS, localName)
    if (!nsVal.isNullOrEmpty()) return nsVal
    return el.getAttribute("android:$localName")
}

private fun rewriteAppLabels(root: Element, newAppName: String) {
    val mainActivities = setOf(
        "com.sec.android.app.sbrowser.SBrowserLauncherActivity",
        "com.sec.android.app.sbrowser.SBrowserMainActivity",
        "com.sec.android.app.sbrowser.SBrowserMainActivity2",
        "com.sec.android.app.sbrowser.SBrowserMainActivity3",
        "com.sec.android.app.sbrowser.SBrowserMainActivity4",
        "com.sec.android.app.sbrowser.SBrowserMainActivity5",
    )
    val allElements = root.getElementsByTagName("*")
    for (i in 0 until allElements.length) {
        val el = allElements.item(i) as? Element ?: continue
        val label = getAndroidAttr(el, "label")
        if (label == "@string/app_name" ||
            label == "@string/app_name_internet" ||
            label == "@0x7f140152" ||
            label == "@0x7f140156"
        ) {
            setAndroidLabel(el, newAppName)
        }
        val actName = getAndroidAttr(el, "name")
        if (el.tagName == "activity" && mainActivities.contains(actName)) {
            setAndroidLabel(el, newAppName)
            val filters = el.getElementsByTagName("intent-filter")
            for (j in 0 until filters.length) {
                val inf = filters.item(j) as? Element ?: continue
                setAndroidLabel(inf, newAppName)
            }
        }
    }
}

private fun rewriteManifestForClone(
    root: Element,
    application: Element,
    oldPkg: String,
    newPkg: String,
) {
    val declaredPermRemap = mutableMapOf<String, String>()
    val permissionNodes = root.getElementsByTagName("permission")
    for (i in 0 until permissionNodes.length) {
        val el = permissionNodes.item(i) as? Element ?: continue
        val permName = el.getAttributeNS(ANDROID_NS, "name")
        if (permName.isEmpty()) continue
        val renamed = when {
            permName.startsWith("$oldPkg.") -> newPkg + permName.removePrefix(oldPkg)
            permName.startsWith("$LEGACY_BROWSER_PREFIX.") ->
                "$newPkg.legacy" + permName.removePrefix(LEGACY_BROWSER_PREFIX)
            else -> "$newPkg.$permName"
        }
        declaredPermRemap[permName] = renamed
        el.setAttributeNS(ANDROID_NS, "android:name", renamed)
    }

    val allElements = root.getElementsByTagName("*")
    for (i in 0 until allElements.length) {
        val el = allElements.item(i) as? Element ?: continue
        when (el.tagName) {
            "uses-permission" -> remapAttrIfPresent(el, "name", declaredPermRemap)
            "activity", "activity-alias", "service", "receiver" ->
                remapAttrIfPresent(el, "permission", declaredPermRemap)
            "provider" -> {
                remapAttrIfPresent(el, "permission", declaredPermRemap)
                remapAttrIfPresent(el, "readPermission", declaredPermRemap)
                remapAttrIfPresent(el, "writePermission", declaredPermRemap)
            }
        }
    }

    val appProviders = application.getElementsByTagName("provider")
    for (i in 0 until appProviders.length) {
        val el = appProviders.item(i) as? Element ?: continue
        val authorities = el.getAttributeNS(ANDROID_NS, "authorities")
        if (authorities.isEmpty()) continue
        val updated = authorities
            .split(";")
            .joinToString(";") { part ->
                val trimmed = part.trim()
                when {
                    trimmed.isEmpty() -> trimmed
                    trimmed == oldPkg || trimmed.startsWith("$oldPkg.") ->
                        newPkg + trimmed.removePrefix(oldPkg)
                    trimmed.startsWith("$newPkg.") -> trimmed
                    else -> "$newPkg.$trimmed"
                }
            }
        el.setAttributeNS(ANDROID_NS, "android:authorities", updated)
    }

    // Also rewrite <meta-data>, <queries><package>, and taskAffinity referencing oldPkg
    val manifestAll = root.getElementsByTagName("*")
    for (i in 0 until manifestAll.length) {
        val el = manifestAll.item(i) as? Element ?: continue
        when (el.tagName) {
            "meta-data" -> {
                val v = el.getAttributeNS(ANDROID_NS, "value")
                if (v.isNotEmpty()) {
                    val updated = when {
                        v == oldPkg -> newPkg
                        v.startsWith("content://$oldPkg/") || v.startsWith("content://$oldPkg.") || v == "content://$oldPkg" ->
                            "content://$newPkg" + v.removePrefix("content://$oldPkg")
                        v.startsWith("$oldPkg.") && EXACT_AUTHORITY_SUFFIXES.contains(v.removePrefix("$oldPkg.")) ->
                            newPkg + v.removePrefix(oldPkg)
                        else -> v
                    }
                    if (updated != v) {
                        el.setAttributeNS(ANDROID_NS, "android:value", updated)
                    }
                }
            }
            "package" -> {
                if (el.getAttributeNS(ANDROID_NS, "name") == oldPkg) {
                    el.setAttributeNS(ANDROID_NS, "android:name", newPkg)
                }
            }
            "activity", "activity-alias" -> {
                val actName = getAndroidAttr(el, "name")
                if (actName == "com.sec.android.app.sbrowser.appshortcut.LauncherShortcutActivity") {
                    setAndroidAttr(el, "exported", "true")
                }
                val aff = el.getAttributeNS(ANDROID_NS, "taskAffinity")
                if (aff == oldPkg || aff.startsWith("$oldPkg.")) {
                    el.setAttributeNS(ANDROID_NS, "android:taskAffinity", newPkg + aff.removePrefix(oldPkg))
                }
            }
            "action" -> {
                val act = getAndroidAttr(el, "name")
                if (act == "$oldPkg.webapp.WebappManager.ACTION_START_WEBAPP") {
                    setAndroidAttr(el, "name", "$newPkg.webapp.WebappManager.ACTION_START_WEBAPP")
                }
            }
        }
    }
}

private fun remapAttrIfPresent(
    el: Element,
    attrLocalName: String,
    remap: Map<String, String>,
) {
    val current = el.getAttributeNS(ANDROID_NS, attrLocalName)
    val updated = remap[current]
    if (updated != null) {
        el.setAttributeNS(ANDROID_NS, "android:$attrLocalName", updated)
    }
}

private fun patchResourcesArscAppName(arscFile: java.io.File, newAppName: String) {
    val data = arscFile.readBytes()
    if (data.size < 40) return
    val buf = java.nio.ByteBuffer.wrap(data).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    val tableType = buf.getShort(0).toInt() and 0xFFFF
    val tableHdrSize = buf.getShort(2).toInt() and 0xFFFF
    if (tableType != 0x0002 || tableHdrSize < 12) return

    val spOff = tableHdrSize
    val spType = buf.getShort(spOff).toInt() and 0xFFFF
    val spHdrSize = buf.getShort(spOff + 2).toInt() and 0xFFFF
    val spChunkSize = buf.getInt(spOff + 4)
    if (spType != 0x0001 || spHdrSize < 28) return

    val strCount = buf.getInt(spOff + 8)
    val styleCount = buf.getInt(spOff + 12)
    val flags = buf.getInt(spOff + 16)
    val stringsStart = buf.getInt(spOff + 20)
    val stylesStart = buf.getInt(spOff + 24)
    val isUtf8 = (flags and 0x100) != 0

    val newStrBytes = if (isUtf8) {
        val u8 = newAppName.toByteArray(Charsets.UTF_8)
        val u16Len = newAppName.length
        val out = java.io.ByteArrayOutputStream()
        if (u16Len >= 0x80) {
            out.write(0x80 or ((u16Len shr 8) and 0x7F))
            out.write(u16Len and 0xFF)
        } else {
            out.write(u16Len)
        }
        if (u8.size >= 0x80) {
            out.write(0x80 or ((u8.size shr 8) and 0x7F))
            out.write(u8.size and 0xFF)
        } else {
            out.write(u8.size)
        }
        out.write(u8)
        out.write(0)
        out.toByteArray()
    } else {
        val u16 = newAppName.toByteArray(Charsets.UTF_16LE)
        val out = java.io.ByteArrayOutputStream()
        val len = newAppName.length
        out.write(len and 0xFF)
        out.write((len shr 8) and 0xFF)
        out.write(u16)
        out.write(0)
        out.write(0)
        out.toByteArray()
    }

    val oldStrEnd = if (stylesStart != 0) (spOff + stylesStart) else (spOff + spChunkSize)
    val oldStrDataLen = oldStrEnd - (spOff + stringsStart)
    val pad = (4 - ((oldStrDataLen + newStrBytes.size) % 4)) % 4
    val newStrBytesPadded = newStrBytes + ByteArray(pad)
    val newStrIdx = strCount

    val strOffsEnd = spOff + 28 + strCount * 4
    val styleOffsEnd = spOff + stringsStart

    val newStringsStart = stringsStart + 4
    val newStylesStart = if (stylesStart != 0) (stylesStart + 4 + newStrBytesPadded.size) else 0
    val newSpChunkSize = spChunkSize + 4 + newStrBytesPadded.size

    val out = java.io.ByteArrayOutputStream(data.size + 4 + newStrBytesPadded.size)
    out.write(data, 0, tableHdrSize)

    val spHdr = java.nio.ByteBuffer.allocate(28).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    spHdr.putShort(spType.toShort())
    spHdr.putShort(spHdrSize.toShort())
    spHdr.putInt(newSpChunkSize)
    spHdr.putInt(strCount + 1)
    spHdr.putInt(styleCount)
    spHdr.putInt(flags)
    spHdr.putInt(newStringsStart)
    spHdr.putInt(newStylesStart)
    out.write(spHdr.array())

    out.write(data, spOff + 28, strOffsEnd - (spOff + 28))
    val newOffBuf = java.nio.ByteBuffer.allocate(4).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    newOffBuf.putInt(oldStrDataLen)
    out.write(newOffBuf.array())
    if (styleOffsEnd > strOffsEnd) {
        out.write(data, strOffsEnd, styleOffsEnd - strOffsEnd)
    }
    out.write(data, spOff + stringsStart, oldStrDataLen)
    out.write(newStrBytesPadded)
    if (stylesStart != 0) {
        out.write(data, spOff + stylesStart, (spOff + spChunkSize) - (spOff + stylesStart))
    }

    val pkgOff = out.size()
    out.write(data, spOff + spChunkSize, data.size - (spOff + spChunkSize))

    val patched = out.toByteArray()
    val pBuf = java.nio.ByteBuffer.wrap(patched).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    pBuf.putInt(4, patched.size)

    // Patch string/app_name (0x0152) and string/app_name_internet (0x0156) across all locales
    if (pkgOff + 8 <= patched.size) {
        val pType = pBuf.getShort(pkgOff).toInt() and 0xFFFF
        val pHdrSize = pBuf.getShort(pkgOff + 2).toInt() and 0xFFFF
        val pChunkSize = pBuf.getInt(pkgOff + 4)
        if (pType == 0x0200) {
            var pos = pkgOff + pHdrSize
            val pkgEnd = pkgOff + pChunkSize
            while (pos + 8 <= pkgEnd && pos + 8 <= patched.size) {
                val cType = pBuf.getShort(pos).toInt() and 0xFFFF
                val cHdr = pBuf.getShort(pos + 2).toInt() and 0xFFFF
                val cSize = pBuf.getInt(pos + 4)
                if (cSize <= 0) break
                if (cType == 0x0201 && pos + 20 <= patched.size) {
                    val typeId = patched[pos + 8].toInt() and 0xFF
                    val entryCount = pBuf.getInt(pos + 12)
                    val entriesStart = pBuf.getInt(pos + 16)
                    if (typeId == 0x14) {
                        val offsetsBase = pos + cHdr
                        for (eid in intArrayOf(0x0152, 0x0156)) {
                            if (eid < entryCount && offsetsBase + eid * 4 + 4 <= patched.size) {
                                val eoff = pBuf.getInt(offsetsBase + eid * 4)
                                if (eoff != -1) {
                                    val ep = pos + entriesStart + eoff
                                    if (ep + 16 <= patched.size) {
                                        val eflags = pBuf.getShort(ep + 2).toInt() and 0xFFFF
                                        if ((eflags and 1) == 0) {
                                            val valType = patched[ep + 8 + 3].toInt() and 0xFF
                                            if (valType == 3) {
                                                pBuf.putInt(ep + 8 + 4, newStrIdx)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                pos += cSize
            }
        }
    }

    arscFile.writeBytes(patched)
}

private fun patchBinaryXmlPackageStrings(
    xmlFile: java.io.File,
    data: ByteArray,
    oldPkg: String,
    newPkg: String,
) {
    if (data.size < 36) return
    val buf = java.nio.ByteBuffer.wrap(data).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    val fType = buf.getShort(0).toInt() and 0xFFFF
    val fHdr = buf.getShort(2).toInt() and 0xFFFF
    if (fType != 0x0003 || fHdr < 8 || fHdr + 28 > data.size) return

    val spOff = fHdr
    val spType = buf.getShort(spOff).toInt() and 0xFFFF
    val spHdr = buf.getShort(spOff + 2).toInt() and 0xFFFF
    val spSize = buf.getInt(spOff + 4)
    if (spType != 0x0001 || spHdr < 28 || spOff + spSize > data.size) return

    val strCount = buf.getInt(spOff + 8)
    val styleCount = buf.getInt(spOff + 12)
    val flags = buf.getInt(spOff + 16)
    val strStart = buf.getInt(spOff + 20)
    val styleStart = buf.getInt(spOff + 24)
    val isUtf8 = (flags and 0x100) != 0
    if (strCount <= 0 || spOff + 28 + strCount * 4 > data.size) return

    val base = spOff + strStart
    val strings = ArrayList<String>(strCount)
    for (i in 0 until strCount) {
        val off = buf.getInt(spOff + 28 + i * 4)
        var p = base + off
        if (p < base || p >= data.size) return
        val s = if (isUtf8) {
            val b1 = data[p++].toInt() and 0xFF
            if ((b1 and 0x80) != 0) p++
            var u8Len = data[p++].toInt() and 0xFF
            if ((u8Len and 0x80) != 0) {
                u8Len = ((u8Len and 0x7F) shl 8) or (data[p++].toInt() and 0xFF)
            }
            if (p + u8Len > data.size) return
            String(data, p, u8Len, Charsets.UTF_8)
        } else {
            var u16Len = buf.getShort(p).toInt() and 0xFFFF
            p += 2
            if ((u16Len and 0x8000) != 0) {
                u16Len = ((u16Len and 0x7FFF) shl 16) or (buf.getShort(p).toInt() and 0xFFFF)
                p += 2
            }
            if (p + u16Len * 2 > data.size) return
            String(data, p, u16Len * 2, Charsets.UTF_16LE)
        }
        strings.add(s)
    }

    var changed = false
    val newStrings = ArrayList<String>(strCount)
    for (s in strings) {
        val updated = when {
            s == oldPkg -> newPkg
            s == "$oldPkg.webapp.WebappManager.ACTION_START_WEBAPP" ->
                "$newPkg.webapp.WebappManager.ACTION_START_WEBAPP"
            s.startsWith("$oldPkg.") && EXACT_AUTHORITY_SUFFIXES.contains(s.removePrefix("$oldPkg.")) ->
                newPkg + s.removePrefix(oldPkg)
            else -> s
        }
        if (updated != s) changed = true
        newStrings.add(updated)
    }
    if (!changed) return

    val strBuf = java.io.ByteArrayOutputStream()
    val newOffsets = IntArray(strCount)
    for (i in 0 until strCount) {
        newOffsets[i] = strBuf.size()
        val s = newStrings[i]
        if (isUtf8) {
            val u8 = s.toByteArray(Charsets.UTF_8)
            val u16Len = s.length
            if (u16Len >= 0x80) {
                strBuf.write(0x80 or ((u16Len shr 8) and 0x7F))
                strBuf.write(u16Len and 0xFF)
            } else {
                strBuf.write(u16Len)
            }
            if (u8.size >= 0x80) {
                strBuf.write(0x80 or ((u8.size shr 8) and 0x7F))
                strBuf.write(u8.size and 0xFF)
            } else {
                strBuf.write(u8.size)
            }
            strBuf.write(u8)
            strBuf.write(0)
        } else {
            val u16 = s.toByteArray(Charsets.UTF_16LE)
            val u16Len = s.length
            if (u16Len >= 0x8000) {
                val hi = 0x8000 or ((u16Len shr 16) and 0x7FFF)
                val lo = u16Len and 0xFFFF
                strBuf.write(hi and 0xFF); strBuf.write((hi shr 8) and 0xFF)
                strBuf.write(lo and 0xFF); strBuf.write((lo shr 8) and 0xFF)
            } else {
                strBuf.write(u16Len and 0xFF); strBuf.write((u16Len shr 8) and 0xFF)
            }
            strBuf.write(u16)
            strBuf.write(0); strBuf.write(0)
        }
    }
    while (strBuf.size() % 4 != 0) {
        strBuf.write(0)
    }
    val newStrBytes = strBuf.toByteArray()
    val oldStrEnd = if (styleStart != 0) (spOff + styleStart) else (spOff + spSize)
    val oldStrLen = oldStrEnd - base
    val delta = newStrBytes.size - oldStrLen
    val newSpSize = spSize + delta
    val newStyleStart = if (styleStart != 0) (styleStart + delta) else 0

    val out = java.io.ByteArrayOutputStream(data.size + delta)
    val fHdrBuf = java.nio.ByteBuffer.allocate(8).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    fHdrBuf.putShort(fType.toShort())
    fHdrBuf.putShort(fHdr.toShort())
    fHdrBuf.putInt(data.size + delta)
    out.write(fHdrBuf.array())
    if (spOff > 8) out.write(data, 8, spOff - 8)

    val spHdrBuf = java.nio.ByteBuffer.allocate(28).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    spHdrBuf.putShort(spType.toShort())
    spHdrBuf.putShort(spHdr.toShort())
    spHdrBuf.putInt(newSpSize)
    spHdrBuf.putInt(strCount)
    spHdrBuf.putInt(styleCount)
    spHdrBuf.putInt(flags)
    spHdrBuf.putInt(strStart)
    spHdrBuf.putInt(newStyleStart)
    out.write(spHdrBuf.array())

    val offBuf = java.nio.ByteBuffer.allocate(strCount * 4).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    for (off in newOffsets) offBuf.putInt(off)
    out.write(offBuf.array())

    val styleOffStart = spOff + 28 + strCount * 4
    if (base > styleOffStart) {
        out.write(data, styleOffStart, base - styleOffStart)
    }
    out.write(newStrBytes)
    if (oldStrEnd < data.size) {
        out.write(data, oldStrEnd, data.size - oldStrEnd)
    }
    xmlFile.writeBytes(out.toByteArray())
}
