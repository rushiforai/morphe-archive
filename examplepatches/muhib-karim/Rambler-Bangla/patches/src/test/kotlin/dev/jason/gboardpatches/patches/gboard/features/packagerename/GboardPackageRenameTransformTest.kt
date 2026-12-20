package dev.jason.gboardpatches.patches.gboard.features.packagerename

import app.morphe.patcher.resource.PublicXmlManager
import dev.jason.gboardpatches.patches.gboard.features.about.ABOUT_APP_UPDATES_TARGET_CLASS
import dev.jason.gboardpatches.patches.gboard.features.about.applyGboardAboutPagePatch
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.BACKUP_RESTORE_INIT_PROVIDER_AUTHORITY_SUFFIX
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.BACKUP_RESTORE_INIT_PROVIDER_CLASS
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.applyGboardBackupRestoreManifest
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PACKAGE_NAME
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.w3c.dom.Attr
import org.w3c.dom.Document
import org.w3c.dom.Element

class GboardPackageRenameTransformTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun `application display name uses a dedicated resource and preserves component labels`() {
        val manifest = loadManifest()
        val application = manifest.xmlElementsByTag("application").single()
        val componentLabelsBefore = componentLabels(manifest)
        val latinIme = manifest.xmlElementsByTag("service").single { it.testAndroidAttr("name") == "com.android.inputmethod.latin.LatinIME" }
        val launcher = manifest.xmlElementsByTag("activity").single { it.testAndroidAttr("name") == "com.google.android.libraries.inputmethod.launcher.LauncherActivity" }
        assertEquals("@string/ime_name", application.testAndroidAttr("label"))
        assertEquals(null, latinIme.testAndroidAttr("label"))
        assertEquals(null, launcher.testAndroidAttr("label"))
        applyGboardApplicationDisplayName(manifest, "Gboard Dev", displayNameResources())
        assertEquals("@string/gboard_patches_app_display_name", application.testAndroidAttr("label"))
        assertEquals(componentLabelsBefore, componentLabels(manifest))
    }

    @Test
    fun `application display name uses a resource in namespace unaware cli documents`() {
        val manifest = parseTestXml(testFixtureBytes(MANIFEST_FIXTURE), namespaceAware = false)
        val application = manifest.xmlElementsByTag("application").single()
        applyGboardApplicationDisplayName(manifest, "Gboard Dev", displayNameResources())
        assertEquals("@string/gboard_patches_app_display_name", application.testAndroidAttr("label"))
        assertEquals(1, application.attributes.asNodeList().count { it.nodeName == "android:label" || (it.namespaceURI == ANDROID_NS && it.localName == "label") })
        assertFalse(serializeTestXml(manifest).contains("android:label=\"@string/ime_name\""))
    }

    @Test
    fun `application display name accepts safe unicode and rejects unsafe values`() {
        listOf("Gboard Dev", "Jason 鍵盤", "Keyboard 🚀", "x".repeat(MAX_GBOARD_APP_DISPLAY_NAME_CODE_POINTS)).forEach { assertTrue(it, isValidGboardAppDisplayName(it)) }
        listOf(null, "", " ", " Gboard Dev", "Gboard Dev ", "@string/ime_name", "?attr/appName", "Gboard\nDev", "Gboard\u0000Dev", "Gboard\u2028Dev", "x".repeat(MAX_GBOARD_APP_DISPLAY_NAME_CODE_POINTS + 1))
            .forEach { assertFalse(it, isValidGboardAppDisplayName(it)) }
    }

    @Test
    fun `application display name requires exactly one application element`() {
        val manifest = loadManifest().apply { documentElement.appendChild(createElement("application")) }
        val before = serializeTestXml(manifest)
        assertThrows(IllegalStateException::class.java) { applyGboardApplicationDisplayName(manifest, "Gboard Dev", displayNameResources()) }
        assertEquals(before, serializeTestXml(manifest))
    }

    @Test
    fun `display name is a default-only string without changing native or locale values`() {
        val manifest = loadManifest(); val resources = displayNameResources()
        val locales = listOf("<resources><string name=\"ime_name\">原生鍵盤</string></resources>", "<resources><string name=\"ime_name\">Native keyboard</string></resources>").map { parseTestXml(it) }
        val beforeLocales = locales.map(::serializeTestXml)
        applyGboardApplicationDisplayName(manifest, "GboardWu", resources, locales)
        val entry = resources.xmlElementsByTag("string").single { it.getAttribute("name") == "gboard_patches_app_display_name" }
        assertEquals("\"GboardWu\"", entry.textContent); assertEquals("false", entry.getAttribute("translatable")); assertEquals("false", entry.getAttribute("formatted"))
        assertEquals("Original name", resources.xmlElementsByTag("string").single { it.getAttribute("name") == "ime_name" }.textContent)
        assertEquals(beforeLocales, locales.map(::serializeTestXml))
        assertEquals("@string/gboard_patches_app_display_name", manifest.xmlElementsByTag("application").single().testAndroidAttr("label"))
    }

    @Test
    fun `display name resource is idempotent and can update its owned value`() {
        val manifest = loadManifest(); val resources = displayNameResources()
        applyGboardApplicationDisplayName(manifest, "GboardWu", resources)
        val once = listOf(serializeTestXml(manifest), serializeTestXml(resources))
        applyGboardApplicationDisplayName(manifest, "GboardWu", resources)
        assertEquals(once, listOf(serializeTestXml(manifest), serializeTestXml(resources)))
        applyGboardApplicationDisplayName(manifest, "鍵盤 🚀", resources)
        val entries = resources.xmlElementsByTag("string").filter { it.getAttribute("name") == "gboard_patches_app_display_name" }
        assertEquals(1, entries.size); assertEquals("\"鍵盤 🚀\"", entries.single().textContent)
    }

    @Test
    fun `display name preserves literal Android punctuation spaces and Unicode through XML`() {
        val manifest = loadManifest(); val resources = displayNameResources()
        applyGboardApplicationDisplayName(manifest, "Jason's <&> \"鍵盤\" \\  100% 🚀", resources)
        val entry = parseTestXml(serializeTestXml(resources)).xmlElementsByTag("string").single { it.getAttribute("name") == "gboard_patches_app_display_name" }
        assertEquals("\"Jason\\'s <&> \\\"鍵盤\\\" \\\\  100% 🚀\"", entry.textContent); assertEquals("false", entry.getAttribute("formatted"))
    }

    @Test fun `an occupied default display-name resource is rejected before either DOM changes`() =
        assertDisplayNameRejected(loadManifest(), parseTestXml("""<resources><string name="gboard_patches_app_display_name">Foreign</string></resources>"""))

    @Test
    fun `duplicate display-name definitions are rejected before either DOM changes`() {
        val manifest = loadManifest(); val resources = displayNameResources()
        applyGboardApplicationDisplayName(manifest, "GboardWu", resources)
        resources.documentElement.appendChild(resources.xmlElementsByTag("string").single { it.getAttribute("name") == "gboard_patches_app_display_name" }.cloneNode(true))
        assertDisplayNameRejected(manifest, resources)
    }

    @Test
    fun `localized or other-file display-name values cannot shadow the selected name`() {
        listOf(
            """<resources><string name="gboard_patches_app_display_name">Localized</string></resources>""",
            """<resources><item type="string" name="gboard_patches_app_display_name">@string/ime_name</item></resources>""",
        ).forEach { assertDisplayNameRejected(loadManifest(), displayNameResources(), listOf(parseTestXml(it))) }
    }

    @Test
    fun `patch-owned display-name reference requires its unique correctly marked definition`() {
        val missingManifest = loadManifest().also { it.xmlElementsByTag("application").single().setAttributeNS(ANDROID_NS, "android:label", "@string/gboard_patches_app_display_name") }
        assertDisplayNameRejected(missingManifest, displayNameResources())
        listOf("formatted", "translatable").forEach { attr ->
            val manifest = loadManifest(); val resources = displayNameResources()
            applyGboardApplicationDisplayName(manifest, "GboardWu", resources)
            resources.xmlElementsByTag("string").single { it.getAttribute("name") == "gboard_patches_app_display_name" }.setAttribute(attr, "true")
            assertDisplayNameRejected(manifest, resources)
        }
    }

    @Test fun `malformed default resource root is rejected before manifest changes`() = assertDisplayNameRejected(loadManifest(), parseTestXml("<not-resources/>"))

    @Test
    fun `public resource ID metadata is not mistaken for a localized value`() {
        val manifest = loadManifest(); val resources = displayNameResources()
        val publicIds = parseTestXml("""<resources><public type="string" name="gboard_patches_app_display_name" id="0x7f140001"/></resources>""")
        val beforePublic = serializeTestXml(publicIds)
        applyGboardApplicationDisplayName(manifest, "GboardWu", resources, listOf(publicIds))
        assertEquals(beforePublic, serializeTestXml(publicIds))
        assertEquals(1, resources.xmlElementsByTag("string").count { it.getAttribute("name") == "gboard_patches_app_display_name" })
    }

    @Test
    fun `production display-name seam registers one allocated public string ID persistently`() {
        val publicFile = temporaryFolder.newFile("public.xml").apply {
            writeText("<resources package=\"com.google.android.inputmethod.latin\" id=\"0x7f\"><public type=\"string\" name=\"ime_name\" id=\"0x7f140000\"/><public type=\"string\" name=\"other_name\" id=\"0x7f140010\"/><public type=\"drawable\" name=\"existing_icon\" id=\"0x7f080003\"/></resources>")
        }
        val manifest = loadManifest(); val resources = displayNameResources()
        val originalIds = PublicXmlManager(publicFile).use { publicIds ->
            publicIds.getDefinedIds().toMap().also { repeat(2) { applyGboardApplicationDisplayName(manifest, "GboardWu", resources, emptyList(), publicIds) } }
        }
        PublicXmlManager(publicFile).use { persisted ->
            assertTrue("Production must register the new string before resource encoding", persisted.idExists("string", "gboard_patches_app_display_name"))
            val ids = persisted.getDefinedIds(); val newKey = "string" to "gboard_patches_app_display_name"
            assertEquals(originalIds, ids.filterKeys { it != newKey }); assertEquals(originalIds.size + 1, ids.size)
            assertEquals(0x7f140011, ids.getValue(newKey)); assertEquals(ids.size, ids.values.toSet().size)
        }
    }

    @Test
    fun `production display-name values path is encoded by ARSC as string resources`() {
        val typeParser = Class.forName("com.reandroid.arsc.coder.xml.XmlEncodeUtil").getMethod("getTypeFromValuesXml", File::class.java)
        assertEquals("The real ARSC encoder selects its type from the production filename", "string", typeParser.invoke(null, File(APP_DISPLAY_NAME_RESOURCE_PATH)))
    }

    @Test
    fun `mapping inventory is the exact sixteen target attributes`() {
        val actual = GBOARD_PACKAGE_RENAME_MAPPINGS.map { listOf(it.elementName, it.qualifiedAttributeName, it.originalValue, it.renamedValue) }
        assertEquals(EXPECTED_MAPPINGS, actual); assertEquals(16, actual.size)
    }

    @Test
    fun `stock target transforms every selected attribute exactly once`() {
        val manifest = loadManifest(); val originalComponents = componentNames(manifest)
        assertEquals(GboardPackageRenameResult.RENAMED, applyGboardPackageRename(manifest, loadSettingsDocuments()))
        assertEquals(FINAL_PACKAGE, manifest.documentElement.getAttribute("package"))
        GBOARD_PACKAGE_RENAME_MAPPINGS.forEach { m -> assertEquals(0, mappingAttributes(manifest, m, m.originalValue).size); assertEquals(1, mappingAttributes(manifest, m, m.renamedValue).size) }
        assertFalse(serializeTestXml(manifest).contains(DOUBLE_PREFIX))
        assertEquals(originalComponents, componentNames(manifest)); assertEquals("com.android.inputmethod.latin", originalPackageName(manifest))
    }

    @Test
    fun `custom target package renames every selected attribute`() {
        val custom = "com.example.keyboard"; val manifest = loadManifest()
        assertEquals(GboardPackageRenameResult.RENAMED, applyGboardPackageRename(manifest, loadSettingsDocuments(), custom))
        assertEquals(custom, manifest.documentElement.getAttribute("package"))
        gboardPackageRenameMappings(custom).forEach { m -> assertEquals(0, mappingAttributes(manifest, m, m.originalValue).size); assertEquals(1, mappingAttributes(manifest, m, m.renamedValue).size) }
        assertFalse(serializeTestXml(manifest).contains(FINAL_PACKAGE))
    }

    @Test
    fun `custom target package is idempotent and rejects a different renamed root`() {
        val custom = "com.touchtype.swiftkey"; val manifest = loadManifest(); val settings = loadSettingsDocuments()
        applyGboardPackageRename(manifest, settings, custom)
        assertEquals(GboardPackageRenameResult.ALREADY_RENAMED, applyGboardPackageRename(manifest, settings, custom))
        val ex = assertThrows(IllegalStateException::class.java) { applyGboardPackageRename(manifest, settings, "com.example.other") }
        assertTrue(ex.message.orEmpty().contains("Unexpected Gboard manifest package"))
    }

    @Test
    fun `target package validation accepts android package names only`() {
        listOf("com.example.keyboard", "com.touchtype.swiftkey", "a.b", "My.App_1.x9", "com.google.android.inputmethod.latin").forEach { assertTrue(it, isValidGboardPackageName(it)) }
        listOf(null, "", "single", "1com.example", "com..example", "com.example.", ".com.example", "com.exa mple", "com.example-app", "com.1example", "a." + "b".repeat(300))
            .forEach { assertFalse(it.toString(), isValidGboardPackageName(it)) }
    }

    @Test
    fun `official target package keeps the manifest and settings untouched`() {
        val manifest = loadManifest(); val settings = loadSettingsDocuments()
        val before = serializeTestXml(manifest); val settingsBefore = settings.map(::serializeTestXml)
        assertEquals(GboardPackageRenameResult.KEPT_OFFICIAL, applyGboardPackageRename(manifest, settings, GBOARD_PACKAGE_NAME))
        assertEquals(before, serializeTestXml(manifest)); assertEquals(settingsBefore, settings.map(::serializeTestXml))
        assertTrue(packageIdentityValues(manifest).isEmpty())
        assertEquals(GboardPackageRenameResult.KEPT_OFFICIAL, applyGboardPackageRename(manifest, settings, GBOARD_PACKAGE_NAME))
    }

    @Test
    fun `official target package rejects an already renamed manifest`() {
        val manifest = loadManifest(); val settings = loadSettingsDocuments()
        applyGboardPackageRename(manifest, settings)
        val renamed = serializeTestXml(manifest)
        val ex = assertThrows(IllegalStateException::class.java) { applyGboardPackageRename(manifest, settings, GBOARD_PACKAGE_NAME) }
        assertTrue(ex.message.orEmpty().contains("Unexpected Gboard manifest package"))
        assertEquals(renamed, serializeTestXml(manifest))
    }

    @Test
    fun `package identity uses the same prefixed sha256 as the runtime`() {
        assertEquals("sha256:f7be8452dc6a8d37e01288672407a2ec20b33d0b559b110d1d231d84c405f467", gboardPackageIdentity(FINAL_PACKAGE))
        assertEquals("sha256:376535488ad8c71fc204404de019921ca7cda644bb8d249ff939b77917db0c2a", gboardPackageIdentity("com.example.keyboard"))
        assertEquals("dev.jason.gboardpatches.package_identity", GBOARD_PACKAGE_IDENTITY_META_DATA_NAME)
    }

    @Test
    fun `rename writes exactly one identity for the final package`() {
        listOf(FINAL_PACKAGE, "com.example.keyboard").forEach { target ->
            val manifest = loadManifest(); val settings = loadSettingsDocuments()
            assertTrue(packageIdentityValues(manifest).isEmpty())
            applyGboardPackageRename(manifest, settings, target)
            assertEquals(listOf(gboardPackageIdentity(target)), packageIdentityValues(manifest))
            assertEquals(GboardPackageRenameResult.ALREADY_RENAMED, applyGboardPackageRename(manifest, settings, target))
            assertEquals(listOf(gboardPackageIdentity(target)), packageIdentityValues(manifest))
            assertFalse(packageIdentityValues(manifest).single().contains(target))
        }
    }

    @Test
    fun `identity is a direct child of application`() {
        val manifest = loadManifest().also { applyGboardPackageRename(it, loadSettingsDocuments(), "com.example.keyboard") }
        val identity = manifest.xmlElementsByTag("meta-data").single { it.testAndroidAttr("name") == GBOARD_PACKAGE_IDENTITY_META_DATA_NAME }
        assertEquals("application", (identity.parentNode as Element).tagName)
    }

    @Test
    fun `standalone package rename removes required split markers but retains split inventory`() {
        val manifest = loadManifest(); val root = manifest.documentElement
        assertTrue(root.hasAttributeNS(ANDROID_NS, "requiredSplitTypes") && root.hasAttributeNS(ANDROID_NS, "splitTypes"))
        assertEquals("true", manifest.xmlElementsByTag("meta-data").single { it.testAndroidAttr("name") == "com.android.vending.splits.required" }.testAndroidAttr("value"))
        assertEquals("@xml/splits0", manifest.xmlElementsByTag("meta-data").single { it.testAndroidAttr("name") == "com.android.vending.splits" }.testAndroidAttr("resource"))
        applyGboardPackageRename(manifest, loadSettingsDocuments())
        assertFalse(root.hasAttributeNS(ANDROID_NS, "requiredSplitTypes") || root.hasAttributeNS(ANDROID_NS, "splitTypes"))
        assertTrue(manifest.xmlElementsByTag("meta-data").none { it.testAndroidAttr("name") == "com.android.vending.splits.required" })
        assertEquals("@xml/splits0", manifest.xmlElementsByTag("meta-data").single { it.testAndroidAttr("name") == "com.android.vending.splits" }.testAndroidAttr("resource"))
    }

    @Test
    fun `stock target component inventory is pinned and preserved`() {
        val manifest = loadManifest(); val before = componentNames(manifest)
        assertEquals(mapOf("activity" to 30, "service" to 22, "receiver" to 12, "provider" to 9), before.mapValues { it.value.size })
        assertEquals(0, manifest.getElementsByTagName("activity-alias").length)
        assertTrue(before.values.flatten().none { it.startsWith(".") || it.contains(SOURCE_PACKAGE) })
        applyGboardPackageRename(manifest, loadSettingsDocuments())
        assertEquals(before, componentNames(manifest))
        assertEquals(0, manifest.getElementsByTagName("activity-alias").length)
    }

    @Test
    fun `declared permissions receiver permission and nine authorities stay paired and exact`() {
        val manifest = loadManifest().also { applyGboardPackageRename(it, loadSettingsDocuments()) }
        val declared = androidAttributeValues(manifest, "permission", "name")
        assertEquals(setOf("$FINAL_PACKAGE.pixelbundle.RECEIVER", "$FINAL_PACKAGE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"), declared.toSet())
        val receiverPerms = androidAttributeValues(manifest, "receiver", "permission")
        val renamedPerm = "$FINAL_PACKAGE.pixelbundle.RECEIVER"
        assertEquals(1, receiverPerms.count { it == renamedPerm })
        assertFalse(receiverPerms.contains("$SOURCE_PACKAGE.pixelbundle.RECEIVER"))
        assertTrue(renamedPerm in declared)
        assertEquals(
            setOf("", ".clipboard_content", ".inputactionprovider", ".swissarmyknifefileprovider", ".androidx-startup", ".fileprovider", ".tracing", ".wdb", ".mlkitinitprovider")
                .map { "$FINAL_PACKAGE$it" }.toSet(),
            androidAttributeValues(manifest, "provider", "authorities").toSet(),
        )
    }

    @Test
    fun `second application is an exact semantic no-op`() {
        val manifest = loadManifest(); val settings = loadSettingsDocuments()
        applyGboardPackageRename(manifest, settings)
        val before = (listOf(manifest) + settings).map(::serializeTestXml)
        assertEquals(GboardPackageRenameResult.ALREADY_RENAMED, applyGboardPackageRename(manifest, settings))
        assertEquals(before, (listOf(manifest) + settings).map(::serializeTestXml))
        assertFalse(before.any { it.contains(DOUBLE_PREFIX) })
    }

    @Test fun `mismatched root fails before any manifest or settings mutation`() =
        assertRenameFailsWithoutMutation(loadManifest().also { it.documentElement.setAttribute("package", "example.unexpected") }, loadSettingsDocuments())

    @Test
    fun `transform requires both production settings documents`() {
        val manifest = loadManifest(); val before = serializeTestXml(manifest)
        assertThrows(IllegalArgumentException::class.java) { applyGboardPackageRename(manifest, emptyList()) }
        assertEquals(before, serializeTestXml(manifest))
    }

    @Test fun `mixed source and renamed mappings fail before mutation`() {
        val manifest = loadManifest(); val m = GBOARD_PACKAGE_RENAME_MAPPINGS.single { it.originalValue == "$SOURCE_PACKAGE.fileprovider" }
        mappingAttributes(manifest, m, m.originalValue).single().value = m.renamedValue; assertRenameFailsWithoutMutation(manifest, loadSettingsDocuments())
    }

    @Test fun `double prefixed mapping fails before mutation`() {
        val manifest = loadManifest(); val m = GBOARD_PACKAGE_RENAME_MAPPINGS.single { it.originalValue == "$SOURCE_PACKAGE.tracing" }
        mappingAttributes(manifest, m, m.originalValue).single().value = "$DOUBLE_PREFIX.tracing"; assertRenameFailsWithoutMutation(manifest, loadSettingsDocuments())
    }

    @Test fun `missing selected mapping fails before mutation`() {
        val manifest = loadManifest(); val m = GBOARD_PACKAGE_RENAME_MAPPINGS.single { it.originalValue == "$SOURCE_PACKAGE.wdb" }
        val attr = mappingAttributes(manifest, m, m.originalValue).single(); attr.ownerElement.removeAttributeNode(attr); assertRenameFailsWithoutMutation(manifest, loadSettingsDocuments())
    }

    @Test fun `duplicate selected mapping fails before mutation`() {
        val manifest = loadManifest(); val m = GBOARD_PACKAGE_RENAME_MAPPINGS.single { it.originalValue == "$SOURCE_PACKAGE.mlkitinitprovider" }
        val provider = mappingAttributes(manifest, m, m.originalValue).single().ownerElement; provider.parentNode.appendChild(provider.cloneNode(true)); assertRenameFailsWithoutMutation(manifest, loadSettingsDocuments())
    }

    @Test fun `already renamed root rejects partial official derived values`() {
        val manifest = loadManifest(); val settings = loadSettingsDocuments(); applyGboardPackageRename(manifest, settings)
        val m = GBOARD_PACKAGE_RENAME_MAPPINGS.single { it.renamedValue == "$FINAL_PACKAGE.clipboard_content" }
        mappingAttributes(manifest, m, m.renamedValue).single().value = m.originalValue; assertRenameFailsWithoutMutation(manifest, settings)
    }

    @Test fun `android attributes work with namespace aware alternate prefix`() {
        val manifest = parseTestXml(testFixtureText(MANIFEST_FIXTURE).replace("xmlns:android=", "xmlns:a=").replace("android:", "a:"))
        applyGboardPackageRename(manifest, loadSettingsDocuments()); assertEquals(FINAL_PACKAGE, manifest.documentElement.getAttribute("package"))
        GBOARD_PACKAGE_RENAME_MAPPINGS.forEach { assertEquals(1, mappingAttributes(manifest, it, it.renamedValue).size) }
    }

    @Test fun `literal android prefixed attributes work without namespace awareness`() {
        val manifest = parseTestXml(testFixtureText(MANIFEST_FIXTURE), namespaceAware = false)
        applyGboardPackageRename(manifest, loadSettingsDocuments()); assertEquals(FINAL_PACKAGE, manifest.documentElement.getAttribute("package"))
        GBOARD_PACKAGE_RENAME_MAPPINGS.forEach { assertEquals(1, mappingAttributes(manifest, it, it.renamedValue).size) }
    }

    @Test
    fun `resource package literals are intentionally retained`() {
        val retainedBefore = testFixtureBytes(RETAINED_LITERALS_FIXTURE)
        applyGboardPackageRename(loadManifest(), loadSettingsDocuments())
        val retainedAfter = testFixtureBytes(RETAINED_LITERALS_FIXTURE)
        assertTrue(retainedBefore.contentEquals(retainedAfter))
        assertEquals(
            listOf(SOURCE_PACKAGE, "market://details?id=$SOURCE_PACKAGE", "http://play.google.com/store/apps/details?id=$SOURCE_PACKAGE", SOURCE_PACKAGE),
            parseTestXml(retainedAfter).xmlElementsByTag("literal").map { it.textContent.trim() },
        )
    }

    @Test
    fun `package rename alone does not inject settings components or entries`() {
        val manifest = loadManifest(); val settings = loadSettingsDocuments()
        val componentsBefore = componentNames(manifest); val settingsBefore = settings.map(::serializeTestXml)
        applyGboardPackageRename(manifest, settings)
        assertEquals(componentsBefore, componentNames(manifest)); assertEquals(settingsBefore, settings.map(::serializeTestXml))
        assertTrue(manifest.xmlElementsByTag("provider").none { it.testAndroidAttr("name") == SETTINGS_PROVIDER_CLASS })
    }

    @Test
    fun `partial injected settings identity fails before mutation`() {
        val manifest = loadManifest(); val settings = loadSettingsDocuments(); applyGboardPatchesSettings(manifest, settings)
        val legacyIntent = settings.last().xmlElementsByTag("intent").single { it.testAndroidAttr("targetClass") == SETTINGS_ACTIVITY_CLASS }
        legacyIntent.parentNode.removeChild(legacyIntent); assertRenameFailsWithoutMutation(manifest, settings)
    }

    @Test
    fun `package rename then settings finalize uses only final identity`() {
        val manifest = loadManifest(); val settings = loadSettingsDocuments()
        applyGboardPackageRename(manifest, settings); applyGboardPatchesSettings(manifest, settings)
        val beforeSecond = (listOf(manifest) + settings).map(::serializeTestXml)
        assertEquals(GboardPackageRenameResult.ALREADY_RENAMED, applyGboardPackageRename(manifest, settings))
        assertEquals(beforeSecond, (listOf(manifest) + settings).map(::serializeTestXml))
        assertFinalSettingsIdentity(manifest, settings)
    }

    @Test
    fun `settings finalize then package rename uses only final identity`() {
        val manifest = loadManifest(); val settings = loadSettingsDocuments()
        applyGboardPatchesSettings(manifest, settings); applyGboardPackageRename(manifest, settings)
        assertFinalSettingsIdentity(manifest, settings)
    }

    @Test
    fun `package rename never rewrites extension component class names`() {
        val manifest = loadManifest()
        val service = manifest.createElement("service").apply { setAttributeNS(ANDROID_NS, "android:name", "dev.jason.gboardpatches.extension.webclipboard.ClipboardSyncService") }
        manifest.xmlElementsByTag("application").single().appendChild(service)
        applyGboardPackageRename(manifest, loadSettingsDocuments())
        assertEquals("dev.jason.gboardpatches.extension.webclipboard.ClipboardSyncService", service.testAndroidAttr("name"))
    }

    @Test
    fun `backup restore init provider authority follows final package in either finalize order`() {
        for (backupFirst in listOf(true, false)) {
            val manifest = loadManifest(); val settings = loadSettingsDocuments()
            if (backupFirst) { applyGboardBackupRestoreManifest(manifest); assertEquals(GboardPackageRenameResult.RENAMED, applyGboardPackageRename(manifest, settings)) }
            else { assertEquals(GboardPackageRenameResult.RENAMED, applyGboardPackageRename(manifest, settings)); applyGboardBackupRestoreManifest(manifest) }
            val provider = manifest.xmlElementsByTag("provider").single { it.testAndroidAttr("name") == BACKUP_RESTORE_INIT_PROVIDER_CLASS }
            assertEquals("$FINAL_PACKAGE$BACKUP_RESTORE_INIT_PROVIDER_AUTHORITY_SUFFIX", provider.testAndroidAttr("authorities"))
            assertEquals(GboardPackageRenameResult.ALREADY_RENAMED, applyGboardPackageRename(manifest, settings))
        }
        val tampered = loadManifest().also { applyGboardBackupRestoreManifest(it) }
        tampered.xmlElementsByTag("provider").single { it.testAndroidAttr("name") == BACKUP_RESTORE_INIT_PROVIDER_CLASS }
            .setAttributeNS(ANDROID_NS, "android:authorities", "com.example.wrong$BACKUP_RESTORE_INIT_PROVIDER_AUTHORITY_SUFFIX")
        val beforeTampered = serializeTestXml(tampered)
        assertThrows(IllegalStateException::class.java) { applyGboardPackageRename(tampered, loadSettingsDocuments()) }
        assertEquals(beforeTampered, serializeTestXml(tampered))
    }

    @Test
    fun `about page app auto-updates targetPackage follows final package in either finalize order`() {
        val target = "com.aidev2024.ramblerbangla"
        for (aboutFirst in listOf(true, false)) {
            val manifest = loadManifest(); val settings = loadSettingsDocuments(); val about = parseTestXml(ABOUT_FIXTURE_XML)
            if (aboutFirst) { applyGboardAboutPagePatch(about, SOURCE_PACKAGE, includeAppUpdates = true); assertEquals(GboardPackageRenameResult.RENAMED, applyGboardPackageRename(manifest, settings, target, about)) }
            else { assertEquals(GboardPackageRenameResult.RENAMED, applyGboardPackageRename(manifest, settings, target, about)); applyGboardAboutPagePatch(about, manifest.documentElement.getAttribute("package"), includeAppUpdates = true) }
            assertEquals(target, about.xmlElementsByTag("intent").single { it.testAndroidAttr("targetClass") == ABOUT_APP_UPDATES_TARGET_CLASS }.testAndroidAttr("targetPackage"))
            assertEquals(GboardPackageRenameResult.ALREADY_RENAMED, applyGboardPackageRename(manifest, settings, target, about))
        }
        val badManifest = loadManifest(); val badAbout = parseTestXml(ABOUT_FIXTURE_XML).also { applyGboardAboutPagePatch(it, "com.example.wrong", includeAppUpdates = true) }
        val snapshot = serializeTestXml(badManifest)
        assertThrows(IllegalStateException::class.java) { applyGboardPackageRename(badManifest, loadSettingsDocuments(), target, badAbout) }
        assertEquals(snapshot, serializeTestXml(badManifest))
    }

    @Test
    fun `patches settings always enforces exported false on settings activity`() {
        val manifest = loadManifest()
        manifest.xmlElementsByTag("application").single().appendChild(manifest.createElement("activity").apply {
            setAttributeNS(ANDROID_NS, "android:name", SETTINGS_ACTIVITY_CLASS); setAttributeNS(ANDROID_NS, "android:exported", "true")
        })
        applyGboardPatchesSettings(manifest, loadSettingsDocuments())
        assertEquals("false", manifest.xmlElementsByTag("activity").single { it.testAndroidAttr("name") == SETTINGS_ACTIVITY_CLASS }.testAndroidAttr("exported"))
    }

    private fun displayNameResources(): Document = parseTestXml("<resources><string name=\"ime_name\">Original name</string></resources>")

    private fun assertDisplayNameRejected(manifest: Document, resources: Document, others: List<Document> = emptyList()) {
        val docs = listOf(manifest, resources) + others; val before = docs.map(::serializeTestXml)
        assertThrows(IllegalStateException::class.java) { applyGboardApplicationDisplayName(manifest, "GboardWu", resources, others) }
        assertEquals(before, docs.map(::serializeTestXml))
    }

    private fun assertRenameFailsWithoutMutation(manifest: Document, settings: List<Document>) {
        val docs = listOf(manifest) + settings; val before = docs.map(::serializeTestXml)
        assertThrows(IllegalStateException::class.java) { applyGboardPackageRename(manifest, settings) }
        assertEquals(before, docs.map(::serializeTestXml))
    }

    private fun assertFinalSettingsIdentity(manifest: Document, settings: List<Document>) {
        assertEquals(FINAL_PACKAGE, manifest.documentElement.getAttribute("package"))
        assertFalse(serializeTestXml(manifest).contains(DOUBLE_PREFIX))
        val providers = manifest.xmlElementsByTag("provider").filter { it.testAndroidAttr("name") == SETTINGS_PROVIDER_CLASS }
        assertEquals(1, providers.size); assertEquals("$FINAL_PACKAGE.gboard_patches", providers.single().testAndroidAttr("authorities"))
        settings.forEach { doc ->
            val intents = doc.xmlElementsByTag("intent").filter { it.testAndroidAttr("targetClass") == SETTINGS_ACTIVITY_CLASS }
            assertEquals(1, intents.size); assertEquals(FINAL_PACKAGE, intents.single().testAndroidAttr("targetPackage"))
            val xml = serializeTestXml(doc)
            assertFalse(xml.contains("targetPackage=\"$SOURCE_PACKAGE\"") || xml.contains(DOUBLE_PREFIX))
        }
        val components = componentNames(manifest)
        assertEquals(mapOf("activity" to 31, "service" to 22, "receiver" to 12, "provider" to 10), components.mapValues { it.value.size })
        assertTrue(SETTINGS_ACTIVITY_CLASS in components.values.flatten() && SETTINGS_PROVIDER_CLASS in components.values.flatten())
    }

    private fun loadManifest() = parseTestXml(testFixtureBytes(MANIFEST_FIXTURE))
    private fun loadSettingsDocuments() = listOf(SETTINGS_FIXTURE, SETTINGS_LEGACY_FIXTURE).map { parseTestXml(testFixtureBytes(it)) }
    private fun packageIdentityValues(manifest: Document) = manifest.xmlElementsByTag("meta-data").filter { it.testAndroidAttr("name") == GBOARD_PACKAGE_IDENTITY_META_DATA_NAME }.map { it.testAndroidAttr("value").orEmpty() }
    private fun componentNames(doc: Document) = COMPONENT_TAGS.associateWith { tag -> doc.xmlElementsByTag(tag).map { checkNotNull(it.testAndroidAttr("name")) { "Missing android:name on $tag" } } }
    private fun componentLabels(doc: Document) = COMPONENT_TAGS.flatMap { tag -> doc.xmlElementsByTag(tag).map { (tag to checkNotNull(it.testAndroidAttr("name"))) to it.testAndroidAttr("label") } }.toMap()
    private fun originalPackageName(doc: Document) = checkNotNull(doc.xmlElementsByTag("original-package").single().let { it.getAttribute("android:name").ifBlank { it.getAttributeNS(ANDROID_NS, "name") }.takeIf(String::isNotBlank) })
    private fun androidAttributeValues(doc: Document, el: String, attr: String) = doc.xmlElementsByTag(el).mapNotNull { it.testAndroidAttr(attr) }

    private fun mappingAttributes(doc: Document, m: GboardPackageRenameMapping, value: String): List<Attr> = doc.xmlElementsByTag(m.elementName).mapNotNull { el ->
        el.attributes.asNodeList().firstOrNull { attr ->
            val ok = if (m.namespaceUri == null) attr.nodeName == m.attributeName
            else (attr.namespaceURI == m.namespaceUri && attr.localName == m.attributeName) || attr.nodeName == "android:${m.attributeName}"
            ok && attr.nodeValue == value
        } as? Attr
    }

    private companion object {
        const val SOURCE_PACKAGE = "com.google.android.inputmethod.latin"
        const val FINAL_PACKAGE = "dev.jason.com.google.android.inputmethod.latin"
        const val DOUBLE_PREFIX = "dev.jason.dev.jason.com.google.android.inputmethod.latin"
        const val SETTINGS_ACTIVITY_CLASS = "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity"
        const val SETTINGS_PROVIDER_CLASS = "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsProvider"
        const val MANIFEST_FIXTURE = "/gboard/18.5.3/packagerename/AndroidManifest.xml"
        const val SETTINGS_FIXTURE = "/gboard/18.5.3/packagerename/settings.xml"
        const val SETTINGS_LEGACY_FIXTURE = "/gboard/18.5.3/packagerename/settings_legacy.xml"
        const val RETAINED_LITERALS_FIXTURE = "/gboard/18.5.3/packagerename/retained-resource-literals.xml"
        val ABOUT_FIXTURE_XML = """<?xml version="1.0" encoding="utf-8"?><PreferenceScreen android:title="@string/APKTOOL_RENAMED_0x7f140b39" android:key="@string/APKTOOL_RENAMED_0x7f140a69" xmlns:android="http://schemas.android.com/apk/res/android"><com.google.android.libraries.inputmethod.settings.widget.ExtendedPreference android:persistent="false" android:focusable="false" android:maxLines="100" android:title="@string/APKTOOL_RENAMED_0x7f140b3a" android:selectable="false" android:key="@string/APKTOOL_RENAMED_0x7f140b30" /></PreferenceScreen>"""
        val COMPONENT_TAGS = listOf("activity", "service", "receiver", "provider")
        val EXPECTED_MAPPINGS = listOf(
            listOf("manifest", "package", SOURCE_PACKAGE, FINAL_PACKAGE),
            listOf("permission", "android:name", "$SOURCE_PACKAGE.pixelbundle.RECEIVER", "$FINAL_PACKAGE.pixelbundle.RECEIVER"),
            listOf("permission", "android:name", "$SOURCE_PACKAGE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", "$FINAL_PACKAGE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"),
            listOf("meta-data", "android:name", "com.google.android.gms.phenotype.registration.binarypb:$SOURCE_PACKAGE", "com.google.android.gms.phenotype.registration.binarypb:$FINAL_PACKAGE"),
            listOf("meta-data", "android:name", "com.google.android.gms.phenotype.registration.xml:$SOURCE_PACKAGE", "com.google.android.gms.phenotype.registration.xml:$FINAL_PACKAGE"),
            listOf("provider", "android:authorities", SOURCE_PACKAGE, FINAL_PACKAGE),
            listOf("data", "android:host", "deeplink.$SOURCE_PACKAGE", "deeplink.$FINAL_PACKAGE"),
            listOf("provider", "android:authorities", "$SOURCE_PACKAGE.clipboard_content", "$FINAL_PACKAGE.clipboard_content"),
            listOf("provider", "android:authorities", "$SOURCE_PACKAGE.inputactionprovider", "$FINAL_PACKAGE.inputactionprovider"),
            listOf("provider", "android:authorities", "$SOURCE_PACKAGE.swissarmyknifefileprovider", "$FINAL_PACKAGE.swissarmyknifefileprovider"),
            listOf("provider", "android:authorities", "$SOURCE_PACKAGE.androidx-startup", "$FINAL_PACKAGE.androidx-startup"),
            listOf("provider", "android:authorities", "$SOURCE_PACKAGE.fileprovider", "$FINAL_PACKAGE.fileprovider"),
            listOf("receiver", "android:permission", "$SOURCE_PACKAGE.pixelbundle.RECEIVER", "$FINAL_PACKAGE.pixelbundle.RECEIVER"),
            listOf("provider", "android:authorities", "$SOURCE_PACKAGE.tracing", "$FINAL_PACKAGE.tracing"),
            listOf("provider", "android:authorities", "$SOURCE_PACKAGE.wdb", "$FINAL_PACKAGE.wdb"),
            listOf("provider", "android:authorities", "$SOURCE_PACKAGE.mlkitinitprovider", "$FINAL_PACKAGE.mlkitinitprovider"),
        )
    }
}
