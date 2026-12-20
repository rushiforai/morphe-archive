package dev.jason.gboardpatches.patches.gboard.features.packagerename

import app.morphe.patcher.patch.*
import app.morphe.patcher.resource.PublicXmlManager
import dev.jason.gboardpatches.patches.gboard.features.about.*
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.*
import dev.jason.gboardpatches.patches.gboard.features.lanftp.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_DEFAULT_PATCHED_PACKAGE_NAME
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PACKAGE_NAME
import java.io.StringWriter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.*
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import org.w3c.dom.*

private val PACKAGE_NAME_REGEX = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")
internal const val MAX_GBOARD_PACKAGE_NAME_LENGTH = 255
internal const val MAX_GBOARD_APP_DISPLAY_NAME_CODE_POINTS = 40
private const val APP_DISPLAY_NAME_RESOURCE = "gboard_patches_app_display_name"
private const val APP_DISPLAY_NAME_RESOURCE_REF = "@string/$APP_DISPLAY_NAME_RESOURCE"
internal const val APP_DISPLAY_NAME_RESOURCE_PATH = "res/values/strings.xml"
internal const val GBOARD_PACKAGE_IDENTITY_META_DATA_NAME = "dev.jason.gboardpatches.package_identity"
private const val DOUBLE_PREFIX = "dev.jason.dev.jason.com.google.android.inputmethod.latin"
private const val REQUIRED_SPLITS_METADATA = "com.android.vending.splits.required"

internal fun isValidGboardPackageName(value: String?): Boolean =
    !value.isNullOrEmpty() && value.length <= MAX_GBOARD_PACKAGE_NAME_LENGTH && PACKAGE_NAME_REGEX.matches(value)

internal fun isValidGboardAppDisplayName(value: String?): Boolean =
    !value.isNullOrEmpty() && value == value.trim() && value.codePointCount(0, value.length) <= MAX_GBOARD_APP_DISPLAY_NAME_CODE_POINTS &&
        value.first() !in setOf('@', '?') && value.none { it.isISOControl() || it == '\u2028' || it == '\u2029' }

internal fun gboardPackageRenameResourcePatch(targetPackage: () -> String) = resourcePatch(
    description = "將套件名稱改成可共存安裝的自訂值，選官方套件名稱時不改；改名時僅支援單一 APK 產物，不可搭配原套件名稱的 split APK。",
) { finalize { applyManifestPackageOverride(targetPackage()) } }

context(context: ResourcePatchContext)
private fun applyManifestPackageOverride(targetPackage: String) = with(context) {
    document("AndroidManifest.xml").use { manifest ->
        document(GBOARD_SETTINGS_XML_PATHS[0]).use { s1 ->
            document(GBOARD_SETTINGS_XML_PATHS[1]).use { s2 ->
                val settings = listOf(s1, s2)
                if (get(ABOUT_XML).isFile) document(ABOUT_XML).use { applyGboardPackageRename(manifest, settings, targetPackage, it) }
                else applyGboardPackageRename(manifest, settings, targetPackage)
            }
        }
    }
}

internal data class GboardPackageRenameMapping(
    val elementName: String, val namespaceUri: String?, val attributeName: String, val originalValue: String, val renamedValue: String,
) {
    val qualifiedAttributeName: String get() = if (namespaceUri == null) attributeName else "android:$attributeName"
}

internal enum class GboardPackageRenameResult { RENAMED, ALREADY_RENAMED, KEPT_OFFICIAL }

context(context: ResourcePatchContext)
internal fun applyGboardApplicationDisplayName(displayName: String) = with(context) {
    decode("res/values*/*.xml")
    val target = this[APP_DISPLAY_NAME_RESOURCE_PATH, false]
    check(target.isFile) { "Missing existing default string resources at $APP_DISPLAY_NAME_RESOURCE_PATH" }
    val builder = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder()
    val labelResources = builder.parse(target)
    val otherResources = this["res", false].listFiles().orEmpty().asSequence()
        .filter { it.isDirectory && (it.name == "values" || it.name.startsWith("values-")) }
        .flatMap { it.listFiles().orEmpty().asSequence() }
        .filter { it.isFile && it.extension == "xml" && it.absoluteFile != target.absoluteFile }
        .sortedBy { it.path }.map { builder.parse(it) }.toList()
    PublicXmlManager(this["res/values/public.xml"]).use { publicIds ->
        document("AndroidManifest.xml").use { manifest ->
            applyGboardApplicationDisplayName(manifest, displayName, labelResources, otherResources, publicIds)
            val writer = StringWriter()
            TransformerFactory.newInstance().newTransformer().apply { setOutputProperty(OutputKeys.ENCODING, "utf-8") }
                .transform(DOMSource(labelResources), StreamResult(writer))
            check(target.parentFile.isDirectory || target.parentFile.mkdirs()) { "Could not create default display-name resource directory" }
            target.writeText(writer.toString(), Charsets.UTF_8)
        }
    }
}

internal fun applyGboardApplicationDisplayName(
    manifestDocument: Document, displayName: String, labelResourceDocument: Document,
    otherValueResourceDocuments: List<Document>, publicIds: PublicXmlManager,
) {
    applyGboardApplicationDisplayName(manifestDocument, displayName, labelResourceDocument, otherValueResourceDocuments)
    publicIds.createPublicId("string", APP_DISPLAY_NAME_RESOURCE)
}

internal fun applyGboardApplicationDisplayName(
    manifestDocument: Document, displayName: String, labelResourceDocument: Document,
    otherValueResourceDocuments: List<Document> = emptyList(),
) {
    require(isValidGboardAppDisplayName(displayName)) { "Invalid Gboard app display name" }
    val applications = manifestDocument.documentElement.childElements("application").toList()
    check(applications.size == 1) { "Expected exactly one application element, found ${applications.size}" }
    val label = applications.single().androidAttr("label") ?: error("Gboard application is missing android:label")
    val resources = labelResourceDocument.documentElement
    check(resources.tagName == "resources") { "Expected default display-name resources root" }
    val existing = displayNameResourceEntries(labelResourceDocument)
    check(existing.size <= 1) { "Duplicate default display-name resources" }
    check(otherValueResourceDocuments.all { displayNameResourceEntries(it).isEmpty() }) { "Display-name resource collides outside default values/strings.xml" }
    if (label.value == APP_DISPLAY_NAME_RESOURCE_REF) {
        check(existing.size == 1) { "Display-name resource reference has no unique definition" }
        val e = existing.single()
        check(e.tagName == "string" && e.getAttribute("translatable") == "false" && e.getAttribute("formatted") == "false" &&
            e.childElements().none() && e.textContent.startsWith('"') && e.textContent.endsWith('"')) { "Existing display-name resource is not patch-owned" }
    } else check(existing.isEmpty()) { "Display-name resource name is already occupied" }
    val entry = existing.singleOrNull() ?: labelResourceDocument.createElement("string").apply {
        setAttribute("name", APP_DISPLAY_NAME_RESOURCE); setAttribute("translatable", "false"); setAttribute("formatted", "false")
        resources.appendChild(this)
    }
    entry.textContent = encodeAndroidDisplayName(displayName)
    label.value = APP_DISPLAY_NAME_RESOURCE_REF
}

private fun displayNameResourceEntries(document: Document): List<Element> {
    val root = document.documentElement
    check(root.tagName == "resources") { "Expected values resource document" }
    return root.childElements().filter { it.tagName != "public" && it.getAttribute("name") == APP_DISPLAY_NAME_RESOURCE }.toList()
}

private fun encodeAndroidDisplayName(value: String): String = buildString {
    append('"'); value.forEach { append(when (it) { '\\' -> "\\\\"; '"' -> "\\\""; '\'' -> "\\'"; else -> it }) }; append('"')
}

internal fun gboardPackageRenameMappings(targetPackage: String): List<GboardPackageRenameMapping> {
    fun a(el: String, attr: String, prefix: String, suffix: String) =
        GboardPackageRenameMapping(el, ANDROID_NS, attr, "$prefix$GBOARD_PACKAGE_NAME$suffix", "$prefix$targetPackage$suffix")
    return listOf(
        GboardPackageRenameMapping("manifest", null, "package", GBOARD_PACKAGE_NAME, targetPackage),
        a("permission", "name", "", ".pixelbundle.RECEIVER"),
        a("permission", "name", "", ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"),
        a("meta-data", "name", "com.google.android.gms.phenotype.registration.binarypb:", ""),
        a("meta-data", "name", "com.google.android.gms.phenotype.registration.xml:", ""),
        a("provider", "authorities", "", ""),
        a("data", "host", "deeplink.", ""),
        a("provider", "authorities", "", ".clipboard_content"),
        a("provider", "authorities", "", ".inputactionprovider"),
        a("provider", "authorities", "", ".swissarmyknifefileprovider"),
        a("provider", "authorities", "", ".androidx-startup"),
        a("provider", "authorities", "", ".fileprovider"),
        a("receiver", "permission", "", ".pixelbundle.RECEIVER"),
        a("provider", "authorities", "", ".tracing"),
        a("provider", "authorities", "", ".wdb"),
        a("provider", "authorities", "", ".mlkitinitprovider"),
    )
}

internal val GBOARD_PACKAGE_RENAME_MAPPINGS = gboardPackageRenameMappings(GBOARD_DEFAULT_PATCHED_PACKAGE_NAME)

internal fun applyGboardPackageRename(
    manifestDocument: Document, settingsDocuments: List<Document>,
    targetPackage: String = GBOARD_DEFAULT_PATCHED_PACKAGE_NAME, aboutDocument: Document? = null,
): GboardPackageRenameResult {
    require(isValidGboardPackageName(targetPackage)) { "Invalid target package name '$targetPackage'" }
    val rootPkg = manifestDocument.documentElement.getAttribute("package")
    if (targetPackage == GBOARD_PACKAGE_NAME) {
        check(rootPkg == GBOARD_PACKAGE_NAME) { "Unexpected Gboard manifest package '$rootPkg'; expected '$GBOARD_PACKAGE_NAME'" }
        return GboardPackageRenameResult.KEPT_OFFICIAL
    }
    val renameMappings = gboardPackageRenameMappings(targetPackage)
    val state = when (rootPkg) {
        GBOARD_PACKAGE_NAME -> PackageState.ORIGINAL
        targetPackage -> PackageState.RENAMED
        else -> error("Unexpected Gboard manifest package '$rootPkg'; expected '$GBOARD_PACKAGE_NAME' or '$targetPackage'")
    }
    require(settingsDocuments.size == GBOARD_SETTINGS_XML_PATHS.size) { "Expected both Gboard settings documents" }
    val allAttrs = manifestDocument.getElementsByTagName("*").elements()
        .flatMap { el -> (0 until el.attributes.length).asSequence().map { el to el.attributes.item(it) } }.toList()
    allAttrs.firstOrNull { (_, a) -> a.nodeValue.contains(DOUBLE_PREFIX) || a.nodeValue.contains("$targetPackage.$targetPackage") }
        ?.let { (el, a) -> error("Double-prefixed package value at ${el.localName()} ${a.nodeName}: ${a.nodeValue}") }
    val manifestElements = manifestDocument.getElementsByTagName("*").elements().toList()
    val selectedAttrs = renameMappings.map { map ->
        val els = manifestElements.filter { it.localName() == map.elementName }
        val orig = els.mapNotNull { e -> e.attr(map)?.takeIf { it.value == map.originalValue } }
        val ren = els.mapNotNull { e -> e.attr(map)?.takeIf { it.value == map.renamedValue } }
        val exp = if (state == PackageState.ORIGINAL) orig else ren; val opp = if (state == PackageState.ORIGINAL) ren else orig
        check(exp.size == 1 && opp.isEmpty()) {
            "Expected exactly one ${state.label} ${map.elementName} ${map.qualifiedAttributeName} mapping from '${map.originalValue}' to '${map.renamedValue}', found original=${orig.size}, renamed=${ren.size}"
        }
        exp.single()
    }
    val expectedPkg = if (state == PackageState.ORIGINAL) GBOARD_PACKAGE_NAME else targetPackage
    val settingsAuth = validateProvider(manifestElements, GBOARD_PATCHES_SETTINGS_PROVIDER_CLASS, GBOARD_PATCHES_SETTINGS_PROVIDER_AUTHORITY_SUFFIX, expectedPkg, "Gboard patches settings provider")
    val ftpAuth = validateProvider(manifestElements, LAN_FTP_STATUS_PROVIDER_CLASS, LAN_FTP_STATUS_PROVIDER_AUTHORITY_SUFFIX, expectedPkg, "LAN FTP status provider")
    val backupAuth = validateProvider(manifestElements, BACKUP_RESTORE_INIT_PROVIDER_CLASS, BACKUP_RESTORE_INIT_PROVIDER_AUTHORITY_SUFFIX, expectedPkg, "backup & restore init provider")
    val settingsTargetPkgs = validateSettingsIntents(settingsDocuments, expectedPkg, settingsAuth != null)
    val aboutTargetPkg = validateAboutTargetPackage(aboutDocument, expectedPkg)
    val allowed = selectedAttrs + listOfNotNull(settingsAuth, ftpAuth, backupAuth)
    allAttrs.firstOrNull { (_, a) -> a.nodeValue.contains(GBOARD_PACKAGE_NAME) && allowed.none { it === a } }?.let { (el, a) ->
        error("Unexpected package-derived manifest value at ${el.localName()} ${a.nodeName}: ${a.nodeValue}")
    }
    if (state == PackageState.RENAMED) {
        applyGboardPackageIdentity(manifestDocument, targetPackage)
        return GboardPackageRenameResult.ALREADY_RENAMED
    }
    val root = manifestDocument.documentElement
    listOf("requiredSplitTypes", "splitTypes").forEach { root.androidAttr(it)?.let(root::removeAttributeNode) }
    manifestElements.filter { it.localName() == "meta-data" && it.androidAttr("name")?.value == REQUIRED_SPLITS_METADATA }.forEach { it.parentNode.removeChild(it) }
    selectedAttrs.zip(renameMappings).forEach { (attr, map) -> attr.value = map.renamedValue }
    settingsAuth?.value = targetPackage + GBOARD_PATCHES_SETTINGS_PROVIDER_AUTHORITY_SUFFIX
    ftpAuth?.value = targetPackage + LAN_FTP_STATUS_PROVIDER_AUTHORITY_SUFFIX
    backupAuth?.value = targetPackage + BACKUP_RESTORE_INIT_PROVIDER_AUTHORITY_SUFFIX
    settingsTargetPkgs.forEach { it.value = targetPackage }
    aboutTargetPkg?.value = targetPackage
    applyGboardPackageIdentity(manifestDocument, targetPackage)
    return GboardPackageRenameResult.RENAMED
}

internal fun gboardPackageIdentity(packageName: String): String = "sha256:" + sha256Hex(packageName)

private fun applyGboardPackageIdentity(manifestDocument: Document, targetPackage: String) {
    val app = manifestDocument.documentElement.childElements("application").singleOrNull() ?: error("Expected exactly one application element in AndroidManifest.xml")
    val entries = app.childElements("meta-data").filter { it.androidAttr("name")?.value == GBOARD_PACKAGE_IDENTITY_META_DATA_NAME }.toList()
    check(entries.size <= 1) { "Expected at most one $GBOARD_PACKAGE_IDENTITY_META_DATA_NAME meta-data entry" }
    val id = gboardPackageIdentity(targetPackage)
    val existing = entries.singleOrNull() ?: manifestDocument.createElement("meta-data").also {
        it.setAttributeNS(ANDROID_NS, "android:name", GBOARD_PACKAGE_IDENTITY_META_DATA_NAME)
        it.setAttributeNS(ANDROID_NS, "android:value", id); app.appendChild(it); return
    }
    existing.androidAttr("value")?.let { it.value = id } ?: existing.setAttributeNS(ANDROID_NS, "android:value", id)
}

private fun validateProvider(els: List<Element>, providerClass: String, suffix: String, expectedPkg: String, label: String): Attr? {
    val providers = els.filter { it.localName() == "provider" && it.androidAttr("name")?.value == providerClass }
    check(providers.size <= 1) { "Expected at most one $label, found ${providers.size}" }
    val auth = providers.singleOrNull()?.androidAttr("authorities")
    check(providers.isEmpty() || auth != null) { "Provider $label is missing android:authorities" }
    if (auth != null) check(auth.value == expectedPkg + suffix) { "Unexpected $label authority '${auth.value}'; expected '${expectedPkg + suffix}'" }
    return auth
}

private fun validateSettingsIntents(settingsDocs: List<Document>, expectedPkg: String, hasProvider: Boolean): List<Attr> {
    val targetPkgs = settingsDocs.map { doc ->
        val intents = doc.getElementsByTagName("*").elements().filter {
            it.localName() == "intent" && it.androidAttr("targetClass")?.value == GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS
        }.toList()
        check(intents.size <= 1) { "Expected at most one Gboard patches settings intent, found ${intents.size}" }
        intents.singleOrNull()?.let { intent ->
            val pkg = intent.androidAttr("targetPackage") ?: error("Gboard patches settings intent is missing android:targetPackage")
            check(pkg.value == expectedPkg) { "Unexpected Gboard patches settings targetPackage '${pkg.value}'; expected '$expectedPkg'" }
            pkg
        }
    }
    val presentCount = targetPkgs.count { it != null }
    check((!hasProvider && presentCount == 0) || (hasProvider && settingsDocs.isNotEmpty() && presentCount == settingsDocs.size)) {
        "Partial Gboard patches settings identity: provider=$hasProvider, settingsIntents=$presentCount/${settingsDocs.size}"
    }
    return targetPkgs.filterNotNull()
}

private fun validateAboutTargetPackage(aboutDoc: Document?, expectedPkg: String): Attr? {
    aboutDoc ?: return null
    val intents = aboutDoc.getElementsByTagName("*").elements().filter {
        it.localName() == "intent" && it.androidAttr("targetClass")?.value == ABOUT_APP_UPDATES_TARGET_CLASS
    }.toList()
    check(intents.size <= 1) { "Expected at most one About app auto-updates intent, found ${intents.size}" }
    val attr = intents.singleOrNull()?.androidAttr("targetPackage") ?: return null
    check(attr.value == expectedPkg) { "Unexpected About app auto-updates targetPackage '${attr.value}'; expected '$expectedPkg'" }
    return attr
}

private fun Element.attr(map: GboardPackageRenameMapping): Attr? = (0 until attributes.length).asSequence().mapNotNull { attributes.item(it) as? Attr }.firstOrNull { a ->
    if (map.namespaceUri == null) a.namespaceURI == null && a.nodeName == map.attributeName
    else (a.namespaceURI == map.namespaceUri && a.localName == map.attributeName) || a.nodeName == "android:${map.attributeName}"
}

private fun Element.androidAttr(localName: String): Attr? = (0 until attributes.length).asSequence().mapNotNull { attributes.item(it) as? Attr }.firstOrNull { a ->
    (a.namespaceURI == ANDROID_NS && a.localName == localName) || a.nodeName == "android:$localName"
}

private fun Element.localName(): String = localName ?: tagName.substringAfter(':')
private enum class PackageState(val label: String) { ORIGINAL("original"), RENAMED("renamed") }
