package dev.cliplink.patches

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class ClinkManifestPatchTest {
    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.trimIndent().toByteArray()))

    private val header = "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
    private val rateUs = "com.google.android.libraries.inputmethod.rateus.RateUsPreference"

    private fun settingsWithAnotherEntry() = parse(
        """
        <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
          <androidx.preference.PreferenceCategory>
            <$header android:key="about" android:title="About"/>
            <$rateUs android:key="rate" android:icon="@drawable/ic_rate"/>
            <$header android:key="sample_settings_entry" android:title="Patches">
              <intent android:action="android.intent.action.MAIN"
                      android:targetClass="example.extension.ExistingSettingsActivity"/>
            </$header>
          </androidx.preference.PreferenceCategory>
        </PreferenceScreen>
        """,
    )

    private fun settingsWithOnlyStockEntries() = parse(
        """
        <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
          <androidx.preference.PreferenceCategory>
            <$header android:key="about" android:title="About"/>
          </androidx.preference.PreferenceCategory>
        </PreferenceScreen>
        """,
    )

    private fun Document.byKey(key: String): List<Element> =
        documentElement.descendantElements().filter { it.androidAttribute("key") == key }

    @Test
    fun entryFollowsExistingPreferencesInTheLastCategory() {
        val doc = settingsWithAnotherEntry()
        applyClinkSettingsEntry(listOf(doc), Constants.GBOARD_PACKAGE_NAME)

        val existingEntry = doc.byKey("sample_settings_entry").single()
        var next = existingEntry.nextSibling
        while (next != null && next !is Element) next = next.nextSibling
        assertEquals("clink_entry", (next as Element).androidAttribute("key"))
    }

    @Test
    fun existingEntryIsNeverChanged() {
        val doc = settingsWithAnotherEntry()
        applyClinkSettingsEntry(listOf(doc), Constants.GBOARD_PACKAGE_NAME)

        val existingEntry = doc.byKey("sample_settings_entry").single()
        assertEquals("Patches", existingEntry.androidAttribute("title"))
        val intent = existingEntry.childElements("intent").single()
        assertEquals("android.intent.action.MAIN", intent.androidAttribute("action"))
        assertTrue(intent.androidAttribute("targetClass")!!.startsWith("example.extension."))
    }

    @Test
    fun entryExplicitlyOpensOurScreenInThePatchedPackage() {
        val doc = settingsWithAnotherEntry()
        val renamedPackage = "dev.cliplink.gboard.inputmethod.test"
        applyClinkSettingsEntry(listOf(doc), renamedPackage)

        val entry = doc.byKey("clink_entry").single()
        assertEquals("Gboard Clink Patches", entry.androidAttribute("title"))
        val intent = entry.childElements("intent").single()
        assertEquals(Constants.SETTINGS_ACTION, intent.androidAttribute("action"))
        assertEquals(renamedPackage, intent.androidAttribute("targetPackage"))
        assertEquals(Constants.SETTINGS_ACTIVITY_CLASS, intent.androidAttribute("targetClass"))
        assertEquals("@drawable/ic_rate", entry.androidAttribute("icon"))
    }

    @Test
    fun entryGoesToTheEndOfTheLastCategoryWithStockPreferences() {
        val doc = settingsWithOnlyStockEntries()
        applyClinkSettingsEntry(listOf(doc), Constants.GBOARD_PACKAGE_NAME)

        val category = doc.documentElement.childElements().last()
        assertEquals("clink_entry", category.childElements().last().androidAttribute("key"))
    }

    @Test
    fun runningTwiceGivesTheSameResult() {
        val doc = settingsWithAnotherEntry()
        applyClinkSettingsEntry(listOf(doc), Constants.GBOARD_PACKAGE_NAME)
        val once = doc.documentElement.descendantElements().size
        applyClinkSettingsEntry(listOf(doc), Constants.GBOARD_PACKAGE_NAME)

        assertEquals(1, doc.byKey("clink_entry").size)
        assertEquals(once, doc.documentElement.descendantElements().size)
    }

    private fun manifest() = parse(
        """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.inputmethod.latin">
          <application>
            <activity android:name="example.extension.ExistingSettingsActivity"
                      android:exported="false"/>
            <meta-data android:name="example.extension.feature.enabled" android:value="true"/>
          </application>
        </manifest>
        """,
    )

    @Test
    fun manifestGetsOneNonExportedActivityWithAnActionFilter() {
        val doc = manifest()
        applyClinkManifest(doc)
        applyClinkManifest(doc)

        val app = doc.documentElement.childElements("application").single()
        val ours = app.childElements("activity").filter {
            it.androidAttribute("name") == Constants.SETTINGS_ACTIVITY_CLASS
        }
        assertEquals(1, ours.size)
        assertEquals("Gboard Clink Patches", ours.single().androidAttribute("label"))
        assertEquals("false", ours.single().androidAttribute("exported"))
        assertEquals(1, ours.single().childElements("intent-filter").size)
        val actions = ours.single().childElements("intent-filter").single().childElements("action")
        assertEquals(Constants.SETTINGS_ACTION, actions.single().androidAttribute("name"))
    }

    @Test
    fun manifestKeepsComponentsOfOtherPatches() {
        val doc = manifest()
        applyClinkManifest(doc)

        val app = doc.documentElement.childElements("application").single()
        assertNotNull(app.childElements("activity").firstOrNull {
            it.androidAttribute("name") == "example.extension.ExistingSettingsActivity"
        })
        assertNotNull(app.childElements("meta-data").firstOrNull {
            it.androidAttribute("name") == "example.extension.feature.enabled"
        })
        // Two existing elements plus our settings activity, scan activity, pair activity, service,
        // provider, receiver, and marker.
        assertEquals(9, app.childElements().size)
    }

    @Test
    fun mediaProviderIsNotExportedAndGrantsUrisOnly() {
        val doc = manifest()
        applyClinkManifest(doc)
        applyClinkManifest(doc)

        val provider = component(doc, "provider", Constants.MEDIA_PROVIDER_CLASS)
        assertEquals(Constants.MEDIA_AUTHORITY, provider.androidAttribute("authorities"))
        assertEquals("false", provider.androidAttribute("exported"))
        assertEquals("true", provider.androidAttribute("grantUriPermissions"))
    }

    @Test
    fun pairActivityUsesATranslucentTheme() {
        val doc = manifest()
        applyClinkManifest(doc)

        val pair = component(doc, "activity", Constants.PAIR_ACTIVITY_CLASS)
        assertEquals("@android:style/Theme.Translucent.NoTitleBar", pair.androidAttribute("theme"))
    }

    private fun application(doc: Document) = doc.documentElement.childElements("application").single()

    private fun component(doc: Document, tag: String, name: String) =
        application(doc).childElements(tag).single { it.androidAttribute("name") == name }

    @Test
    fun serviceIsNotExportedAndUsesTheConnectedDeviceType() {
        val doc = manifest()
        applyClinkManifest(doc)

        val service = component(doc, "service", Constants.SERVICE_CLASS)
        assertEquals("false", service.androidAttribute("exported"))
        assertEquals("connectedDevice", service.androidAttribute("foregroundServiceType"))
    }

    @Test
    fun bootReceiverIsNotExportedAndListensToBootAndUpdate() {
        val doc = manifest()
        applyClinkManifest(doc)

        val receiver = component(doc, "receiver", Constants.BOOT_RECEIVER_CLASS)
        assertEquals("false", receiver.androidAttribute("exported"))
        val actions = receiver.childElements("intent-filter").single().childElements("action")
            .map { it.androidAttribute("name") }
        assertEquals(
            listOf("android.intent.action.BOOT_COMPLETED", "android.intent.action.MY_PACKAGE_REPLACED"),
            actions,
        )
    }

    @Test
    fun pairActivityOpensFromTheClinkLinkAndOnlyFromThatLink() {
        val doc = manifest()
        applyClinkManifest(doc)

        val pair = component(doc, "activity", Constants.PAIR_ACTIVITY_CLASS)
        assertEquals("true", pair.androidAttribute("exported"))
        val filter = pair.childElements("intent-filter").single()
        assertEquals(
            listOf("android.intent.action.VIEW"),
            filter.childElements("action").map { it.androidAttribute("name") },
        )
        assertTrue(
            filter.childElements("category").map { it.androidAttribute("name") }
                .contains("android.intent.category.BROWSABLE"),
        )
        val data = filter.childElements("data").single()
        assertEquals("clink", data.androidAttribute("scheme"))
        assertEquals("pair", data.androidAttribute("host"))
    }

    @Test
    fun permissionsAreAddedOnceAndExistingOnesAreKept() {
        val doc = parse(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="x">
              <uses-permission android:name="android.permission.INTERNET"/>
              <application/>
            </manifest>
            """,
        )
        applyClinkManifest(doc)
        applyClinkManifest(doc)

        val names = doc.documentElement.childElements("uses-permission").map { it.androidAttribute("name") }
        assertEquals(names.size, names.toSet().size)
        assertTrue(names.containsAll(Constants.PERMISSIONS))
        assertEquals(1, names.count { it == "android.permission.INTERNET" })
    }

    @Test
    fun scanActivityIsNonExportedAndHasNoIntentFilter() {
        val doc = manifest()
        applyClinkManifest(doc)
        applyClinkManifest(doc)

        val scan = component(doc, "activity", Constants.QR_SCAN_ACTIVITY_CLASS)
        assertEquals("false", scan.androidAttribute("exported"))
        assertEquals(0, scan.childElements("intent-filter").size)
    }

    @Test
    fun cameraPermissionReusesExistingSdk23DeclarationWithoutDuplicating() {
        val doc = parse(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.inputmethod.latin">
              <uses-permission-sdk-23 android:name="android.permission.CAMERA"/>
              <uses-feature android:name="android.hardware.camera.any" android:required="false"/>
              <application/>
            </manifest>
            """,
        )
        applyClinkManifest(doc)
        applyClinkManifest(doc)

        val allPermNames = (doc.documentElement.childElements("uses-permission") +
            doc.documentElement.childElements("uses-permission-sdk-23"))
            .map { it.androidAttribute("name") }
        assertEquals(1, allPermNames.count { it == "android.permission.CAMERA" })
        val features = doc.documentElement.childElements("uses-feature")
            .filter { it.androidAttribute("name") == Constants.CAMERA_FEATURE }
        assertEquals(1, features.size)
        assertEquals("false", features.single().androidAttribute("required"))
    }

    @Test
    fun cameraHardwareFeatureIsAddedAsOptionalAndNeverMadeMandatory() {
        val doc = manifest()
        applyClinkManifest(doc)
        applyClinkManifest(doc)

        val features = doc.documentElement.childElements("uses-feature")
            .filter { it.androidAttribute("name") == Constants.CAMERA_FEATURE }
        assertEquals(1, features.size)
        assertEquals("false", features.single().androidAttribute("required"))

        val mandatoryDoc = parse(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="x">
              <uses-feature android:name="android.hardware.camera.any" android:required="true"/>
              <application/>
            </manifest>
            """,
        )
        applyClinkManifest(mandatoryDoc)
        val updated = mandatoryDoc.documentElement.childElements("uses-feature")
            .single { it.androidAttribute("name") == Constants.CAMERA_FEATURE }
        assertEquals("false", updated.androidAttribute("required"))
    }

    @Test
    fun ourNamesUseOurOwnPrefix() {
        listOf(
            Constants.SETTINGS_ACTIVITY_CLASS,
            Constants.SETTINGS_ACTION,
            Constants.FEATURE_MARKER_NAME,
        ).forEach { assertTrue(it, it.startsWith("dev.cliplink.")) }
        assertEquals("clink_entry", Constants.SETTINGS_ENTRY_KEY)
    }
}
