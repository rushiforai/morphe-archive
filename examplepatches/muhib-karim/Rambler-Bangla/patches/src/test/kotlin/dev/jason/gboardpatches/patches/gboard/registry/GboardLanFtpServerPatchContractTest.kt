package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.lanftp.LAN_FTP_FEATURE_MARKER
import dev.jason.gboardpatches.patches.gboard.features.lanftp.gboardLanFtpFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.lanftp.gboardLanFtpManifestPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardLanFtpServerPatchContractTest {
    @Test
    fun `public patch has exact identity dependencies and target compatibility`() {
        val patch = gboardLanFtpServerPatch
        assertGboardPublicPatch(patch, "FTP Server", listOf(gboardPatchesSettingsPatch, gboardLanFtpFeatureMarkerPatch, gboardLanFtpManifestPatch), LAN_FTP_DESCRIPTION, emptyOptions = true)
        assertTrue(patch.dependencies.none { it === gboardWebClipboardPatch || it.name == "Web Clipboard" })
    }

    @Test
    fun `product catalog classifies FTP as version neutral with no bindings or public dependency`() {
        val feature = repoJson("patches/src/main/resources/gboard/gboard-port-product-catalog.json")
            .getAsJsonArray("features").map { it.asJsonObject }.single { it["feature_id"].asString == "lan_ftp_server" }
        assertEquals("FTP Server", feature["public_patch_name"].asString)
        assertEquals(LAN_FTP_FEATURE_MARKER, feature["feature_marker"].asString)
        assertEquals("version-neutral-extension", feature["migration_scope"].asString)
        assertTrue(feature.getAsJsonArray("target_family_ids").isEmpty)
        assertFalse(feature.has("depends_on_feature_ids"))
        val contrib = feature.getAsJsonArray("contributions").single().asJsonObject
        assertEquals("resource_only", contrib["anchor_family_id"].asString)
        assertEquals("resource", contrib["phase"].asString)
        assertTrue(contrib.getAsJsonArray("required_bindings").isEmpty && contrib.getAsJsonArray("runtime_calls").isEmpty)

        val bindings = repoJson("patches/src/main/resources/gboard/gboard-version-bindings.json").getAsJsonObject("bindings")
        assertTrue(bindings.keySet().none { it.contains("lan_ftp") })
    }

    @Test
    fun `published inventory contains exactly one FTP patch`() {
        assertPublishedInventoryRow("FTP Server", LAN_FTP_DESCRIPTION)
    }

    private companion object {
        const val LAN_FTP_DESCRIPTION =
            "新增區域網路 FTP 伺服器，支援檔案瀏覽、傳輸與下載續傳\nAdd a LAN FTP server with file browsing, transfers, and download resume."
    }
}
