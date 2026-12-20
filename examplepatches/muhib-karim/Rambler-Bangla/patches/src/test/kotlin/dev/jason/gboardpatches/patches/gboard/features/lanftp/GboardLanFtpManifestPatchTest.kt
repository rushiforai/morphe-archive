package dev.jason.gboardpatches.patches.gboard.features.lanftp

import dev.jason.gboardpatches.patches.gboard.features.packagerename.applyGboardPackageRename
import dev.jason.gboardpatches.patches.gboard.shared.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

class GboardLanFtpManifestPatchTest {
    @Test
    fun `manifest injects the private process service provider and selected-only tile surface`() {
        val manifest = parseTestXml(MINIMAL_MANIFEST)
        repeat(2) { applyGboardLanFtpManifest(manifest) }

        assertEquals(EXPECTED_PERMISSIONS, manifest.xmlElementsByTag("uses-permission").map { it.testAndroidAttr("name") }.toSet())
        val app = manifest.xmlElementsByTag("application").single()
        assertEquals("@xml/gboard_patches_lan_ftp_backup_rules", app.testAndroidAttr("fullBackupContent"))
        assertEquals("@xml/gboard_patches_lan_ftp_data_extraction_rules", app.testAndroidAttr("dataExtractionRules"))

        val ftpService = component(manifest, "service", LAN_FTP_SERVICE_CLASS)
        assertEquals("false", ftpService.testAndroidAttr("exported"))
        assertEquals("connectedDevice", ftpService.testAndroidAttr("foregroundServiceType"))
        assertEquals(LAN_FTP_PROCESS, ftpService.testAndroidAttr("process"))
        assertEquals(null, ftpService.testAndroidAttr("isolatedProcess"))

        val provider = component(manifest, "provider", LAN_FTP_STATUS_PROVIDER_CLASS)
        assertEquals("$SOURCE_PACKAGE$LAN_FTP_STATUS_PROVIDER_AUTHORITY_SUFFIX", provider.testAndroidAttr("authorities"))
        assertEquals("false", provider.testAndroidAttr("exported"))
        assertEquals(LAN_FTP_PROCESS, provider.testAndroidAttr("process"))

        val tile = component(manifest, "service", LAN_FTP_TILE_SERVICE_CLASS)
        assertEquals("true", tile.testAndroidAttr("exported"))
        assertEquals("FTP Server", tile.testAndroidAttr("label"))
        assertEquals("@drawable/ic_lan_ftp_tile", tile.testAndroidAttr("icon"))
        assertEquals("android.permission.BIND_QUICK_SETTINGS_TILE", tile.testAndroidAttr("permission"))
        assertEquals(null, tile.testAndroidAttr("process"))
        assertEquals(listOf("android.service.quicksettings.action.QS_TILE"), tile.xmlChildElements("action").map { it.testAndroidAttr("name") })
        assertEquals(setOf("android.service.quicksettings.ACTIVE_TILE", "android.service.quicksettings.TOGGLEABLE_TILE", "dev.jason.gboardpatches.tile.NAVIGATION_PATH"), tile.xmlChildElements("meta-data").map { it.testAndroidAttr("name") }.toSet())
        assertEquals(
            "dev.jason.gboardpatches.extension.lanftp.settings.GboardLanFtpSettingsFeature",
            tile.xmlChildElements("meta-data").single { it.testAndroidAttr("name") == "dev.jason.gboardpatches.tile.NAVIGATION_PATH" }.testAndroidAttr("value"),
        )

        val tilePrefs = component(manifest, "activity", TILE_PREFERENCES_ACTIVITY_CLASS)
        assertEquals("true", tilePrefs.testAndroidAttr("exported"))
        assertEquals(listOf("android.service.quicksettings.action.QS_TILE_PREFERENCES"), tilePrefs.xmlChildElements("action").map { it.testAndroidAttr("name") })
        assertEquals(listOf("android.intent.category.DEFAULT"), tilePrefs.xmlChildElements("category").map { it.testAndroidAttr("name") })
        assertTrue(manifest.xmlElementsByTag("receiver").isEmpty())
    }

    @Test
    fun `provider authority follows final package when FTP is applied before package rename`() {
        val manifest = parseTestXml(testFixtureBytes(MANIFEST_FIXTURE))
        applyGboardLanFtpManifest(manifest)
        applyGboardPackageRename(manifest, settingsFixtures())
        assertFinalProviderAuthority(manifest)
    }

    @Test
    fun `provider authority follows final package when package rename is applied before FTP`() {
        val manifest = parseTestXml(testFixtureBytes(MANIFEST_FIXTURE))
        applyGboardPackageRename(manifest, settingsFixtures())
        applyGboardLanFtpManifest(manifest)
        assertFinalProviderAuthority(manifest)
    }

    @Test
    fun `backup resources exclude the dedicated FTP preference file`() {
        for (name in listOf("gboard_patches_lan_ftp_backup_rules.xml", "gboard_patches_lan_ftp_data_extraction_rules.xml")) {
            val resource = checkNotNull(javaClass.classLoader.getResource("lan-ftp-res/xml/$name")) { "Missing backup resource $name" }.readText()
            listOf("domain=\"sharedpref\"", "path=\"lan_ftp_settings.xml\"", "path=\"rambler_enhancements_prefs.xml\"", "path=\"gboard_web_clipboard.xml\"", "path=\"gboard_top_row_swipe_settings.xml\"")
                .forEach { assertTrue(resource.contains(it)) }
        }
    }

    @Test
    fun `existing identical backup policies are accepted idempotently`() {
        val manifest = parseTestXml(MINIMAL_MANIFEST_WITH_FTP_BACKUP_POLICIES)
        repeat(2) { applyGboardLanFtpManifest(manifest) }
        val app = manifest.xmlElementsByTag("application").single()
        assertEquals("@xml/gboard_patches_lan_ftp_backup_rules", app.testAndroidAttr("fullBackupContent"))
        assertEquals("@xml/gboard_patches_lan_ftp_data_extraction_rules", app.testAndroidAttr("dataExtractionRules"))
    }

    @Test
    fun `foreign backup policies fail fast instead of being overwritten`() {
        for ((attr, value) in listOf("fullBackupContent" to "@xml/stock_backup_rules", "dataExtractionRules" to "@xml/stock_data_extraction_rules")) {
            val manifest = parseTestXml("<manifest xmlns:android=\"$ANDROID_NS\" package=\"$SOURCE_PACKAGE\"><application android:$attr=\"$value\" /></manifest>")
            val failure = assertThrows(IllegalStateException::class.java) { applyGboardLanFtpManifest(manifest) }
            assertTrue(failure.message.orEmpty().contains(attr))
            assertEquals(value, manifest.xmlElementsByTag("application").single().testAndroidAttr(attr))
        }
    }

    private fun assertFinalProviderAuthority(manifest: Document) {
        val providers = manifest.xmlElementsByTag("provider").filter { it.testAndroidAttr("name") == LAN_FTP_STATUS_PROVIDER_CLASS }
        assertEquals(1, providers.size)
        assertEquals(FINAL_PACKAGE, manifest.documentElement.getAttribute("package"))
        assertEquals("$FINAL_PACKAGE$LAN_FTP_STATUS_PROVIDER_AUTHORITY_SUFFIX", providers.single().testAndroidAttr("authorities"))
    }

    private fun component(doc: Document, tag: String, className: String): Element =
        doc.xmlElementsByTag(tag).single { it.testAndroidAttr("name") == className }

    private fun settingsFixtures(): List<Document> = listOf(parseTestXml(testFixtureBytes(SETTINGS_FIXTURE)), parseTestXml(testFixtureBytes(SETTINGS_LEGACY_FIXTURE)))

    private companion object {
        const val SOURCE_PACKAGE = "com.google.android.inputmethod.latin"
        const val FINAL_PACKAGE = "dev.jason.com.google.android.inputmethod.latin"
        const val MANIFEST_FIXTURE = "/gboard/18.5.3/packagerename/AndroidManifest.xml"
        const val SETTINGS_FIXTURE = "/gboard/18.5.3/packagerename/settings.xml"
        const val SETTINGS_LEGACY_FIXTURE = "/gboard/18.5.3/packagerename/settings_legacy.xml"
        const val MINIMAL_MANIFEST = "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" package=\"$SOURCE_PACKAGE\"><application /></manifest>"
        const val MINIMAL_MANIFEST_WITH_FTP_BACKUP_POLICIES =
            "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" package=\"$SOURCE_PACKAGE\"><application android:fullBackupContent=\"@xml/gboard_patches_lan_ftp_backup_rules\" android:dataExtractionRules=\"@xml/gboard_patches_lan_ftp_data_extraction_rules\" /></manifest>"
        val EXPECTED_PERMISSIONS = setOf(
            "android.permission.ACCESS_LOCAL_NETWORK", "android.permission.ACCESS_NETWORK_STATE",
            "android.permission.ACCESS_WIFI_STATE", "android.permission.CHANGE_NETWORK_STATE",
            "android.permission.FOREGROUND_SERVICE", "android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE",
            "android.permission.INTERNET", "android.permission.MANAGE_EXTERNAL_STORAGE",
            "android.permission.POST_NOTIFICATIONS", "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
            "android.permission.WAKE_LOCK",
        )
    }
}
