package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.backuprestore.BACKUP_RESTORE_FEATURE_MARKER
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.BACKUP_RESTORE_INIT_PROVIDER_AUTHORITY_SUFFIX
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.BACKUP_RESTORE_INIT_PROVIDER_CLASS
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.applyGboardBackupRestoreManifest
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.gboardBackupRestoreFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.gboardBackupRestoreManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.gboardDataBackupFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.parseTestXml
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import dev.jason.gboardpatches.patches.gboard.shared.testAndroidAttr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class GboardBackupRestorePatchContractTest {
    @Test
    fun `public patch is independent and enabled by default with one flag contribution`() {
        val patch = gboardBackupRestorePatch
        assertEquals("Backup & Restore", patch.name)
        assertTrue(patch.default)
        assertEquals(
            setOf(gboardPatchesSettingsPatch, gboardBackupRestoreFeatureMarkerPatch, gboardBackupRestoreManifestPatch, gboardDataBackupFlagValuePatch),
            patch.dependencies,
        )

        val feature = repoJson("patches/src/main/resources/gboard/gboard-port-product-catalog.json")
            .getAsJsonArray("features").map { it.asJsonObject }.single { it["feature_id"].asString == "backup_restore" }
        assertEquals("version-sensitive", feature["migration_scope"].asString)
        assertEquals(listOf("flag.reader"), feature.getAsJsonArray("target_family_ids").map { it.asString })
        assertEquals(BACKUP_RESTORE_FEATURE_MARKER, feature["feature_marker"].asString)
        val contributions = feature.getAsJsonArray("contributions").map { it.asJsonObject }
        assertEquals(listOf("backup_restore.resources", "backup_restore.flag"), contributions.map { it["contribution_id"].asString })
        assertEquals("resource_only", contributions[0]["anchor_family_id"].asString)
        assertTrue(contributions[0].getAsJsonArray("required_bindings").isEmpty && contributions[0].getAsJsonArray("runtime_calls").isEmpty)
        assertEquals("flag_bool_getter", contributions[1]["anchor_family_id"].asString)
        assertEquals(listOf("GBOARD_DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE"), contributions[1].getAsJsonArray("runtime_calls").map { it.asString })
    }

    @Test
    fun `manifest initializer is private default process and package derived`() {
        val document = parseTestXml("""<manifest xmlns:android="$ANDROID_NS" package="com.example.gboard"><application /></manifest>""")
        applyGboardBackupRestoreManifest(document)
        val providers = document.getElementsByTagName("provider")
        assertEquals(1, providers.length)
        val provider = providers.item(0) as Element
        assertEquals(BACKUP_RESTORE_INIT_PROVIDER_CLASS, provider.testAndroidAttr("name"))
        assertEquals("false", provider.testAndroidAttr("exported"))
        assertEquals(Int.MAX_VALUE.toString(), provider.testAndroidAttr("initOrder"))
        assertEquals("com.example.gboard$BACKUP_RESTORE_INIT_PROVIDER_AUTHORITY_SUFFIX", provider.testAndroidAttr("authorities"))
        assertFalse(provider.hasAttributeNS(ANDROID_NS, "process"))
        assertFalse(provider.hasAttribute("android:process"))
    }

    @Test
    fun `settings row order and text match the established settings surface`() {
        val registry = repoText("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesSettingsFeatureRegistry.java", false)
        val homepage = registry.indexOf("new GboardSettingsHomepageSettingsFeature()")
        val backup = registry.indexOf("new GboardBackupRestoreSettingsFeature(context)")
        val developer = registry.indexOf("new GboardDeveloperOptionsSettingsFeature(context)")
        assertTrue(homepage >= 0 && homepage < backup && backup < developer)

        val text = listOf(
            "extensions/extension/src/main/settings-text/values/gboard_settings_strings.xml",
            "extensions/extension/src/main/settings-text/values-b+zh+Hant/gboard_settings_strings.xml",
        ).joinToString("\n") { repoText(it, false) }
        listOf(
            ">Backup &amp; Restore</string>",
            ">Export or restore Patches settings &amp; Gboard data.</string>",
            ">備份與還原</string>",
            ">匯出或還原 Patches 設定與 Gboard 資料。</string>",
        ).forEach { assertTrue(text.contains(it)) }
    }
}
