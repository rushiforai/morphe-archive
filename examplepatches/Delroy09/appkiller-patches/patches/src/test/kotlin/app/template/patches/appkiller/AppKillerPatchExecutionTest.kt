package app.template.patches.appkiller

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipFile

class AppKillerPatchExecutionTest {
    @Test
    fun `v1_0_63 executes with Material You theme`(@TempDir temporaryDirectory: Path) {
        verifyVersion("1.0.63", "material_you", temporaryDirectory)
    }

    @Test
    fun `v1_0_63 executes with AMOLED theme`(@TempDir temporaryDirectory: Path) {
        verifyVersion("1.0.63", "amoled", temporaryDirectory)
    }

    @Test
    fun `v1_0_66 executes with Material You theme`(@TempDir temporaryDirectory: Path) {
        verifyVersion("1.0.66", "material_you", temporaryDirectory)
    }

    @Test
    fun `v1_0_66 executes with AMOLED theme`(@TempDir temporaryDirectory: Path) {
        verifyVersion("1.0.66", "amoled", temporaryDirectory)
    }

    private fun verifyVersion(version: String, themeMode: String, temporaryDirectory: Path) {
        val baseApk = resolveBaseApk(version, temporaryDirectory)
        assumeTrue(baseApk != null, "App Killer v$version fixture is not available.")

        val outputApk = temporaryDirectory.resolve("app-killer-$version-$themeMode-patched.apk").toFile()
        val patches = setOf(removeAdsPatch, darkModePatch, removeTrackingAndOfflinePatch)
        val themeOption = requireNotNull(darkModePatch.options["themeMode"]) {
            "Dark mode patch is missing themeMode option."
        }
        try {
            darkModePatch.options["themeMode"] = themeMode
            Patcher(
                PatcherConfig(
                    apkFile = requireNotNull(baseApk),
                    temporaryFilesPath = temporaryDirectory.resolve("patcher-$version-$themeMode").toFile(),
                ),
            ).use { patcher ->
                patcher += patches
                val results = runBlocking { patcher.invoke().toList() }

                assertEquals(patches.map { it.name }.toSet(), results.map { it.patch.name }.toSet())
                results.forEach { result ->
                    assertNull(result.exception, "Patch ${result.patch.name} failed on v$version ($themeMode).")
                }

                patcher.writeApk(outputApk)
            }
        } finally {
            themeOption.reset()
        }

        assertTrue(outputApk.isFile && outputApk.length() > 0, "Patcher did not write the output APK.")
        ZipFile(outputApk).use { apk ->
            assertNotNull(apk.getEntry("res/drawable/dark_ram_gauge.xml"), "Missing dark_ram_gauge.xml in output APK.")
            assertNotNull(
                apk.getEntry("res/drawable/ram_gauge_progress.xml"),
                "Missing ram_gauge_progress.xml in output APK.",
            )
        }

        verifyPatchedOutput(outputApk, version, themeMode, temporaryDirectory)
    }

    private fun verifyPatchedOutput(
        outputApk: File,
        version: String,
        themeMode: String,
        temporaryDirectory: Path,
    ) {
        var resourcesChecked = false
        var bytecodeChecked = false

        val checkResources = resourcePatch(name = "Verify resources") {
            execute {
                document("res/layout/activity_home.xml").use { home ->
                    assertEquals("true", home.documentElement.getAttribute("android:fitsSystemWindows"))
                    assertEquals("@color/dark_surface", home.documentElement.getAttribute("android:background"))

                    val cleanPhone = home.findById("rl_clean_phone")
                    assertEquals("gone", cleanPhone.getAttribute("android:visibility"))
                    assertZeroDp(cleanPhone.getAttribute("android:layout_width"), "rl_clean_phone layout_width")
                    assertZeroDp(cleanPhone.getAttribute("android:layout_height"), "rl_clean_phone layout_height")
                    assertFalse(cleanPhone.hasAttribute("android:onClick"))

                    val gaugePresent = home.findFirst { it.getAttribute("android:background") == "@drawable/dark_ram_gauge" }
                    assertNotNull(gaugePresent, "Expected @drawable/dark_ram_gauge in activity_home.xml.")
                }

                document("res/layout/activity_result.xml").use { result ->
                    listOf("cv_ad_container", "fl_ad_container").forEach { id ->
                        val container = result.findById(id)
                        assertEquals("gone", container.getAttribute("android:visibility"))
                        assertZeroDp(container.getAttribute("android:layout_width"), "$id layout_width")
                        assertZeroDp(container.getAttribute("android:layout_height"), "$id layout_height")
                    }
                }

                document("res/menu/toolbar_home.xml").use { menu ->
                    val rateItem = menu.findFirst {
                        it.tagName == "item" && it.getAttribute("android:id") == "@id/menu_rate_us"
                    } ?: error("Missing @id/menu_rate_us in toolbar_home.xml.")
                    assertEquals("false", rateItem.getAttribute("android:visible"))
                }

                document("res/values-v31/colors.xml").use { colors ->
                    val darkSurface = colors.findFirst {
                        it.tagName == "color" && it.getAttribute("name") == "dark_surface"
                    } ?: error("Missing dark_surface in res/values-v31/colors.xml.")
                    val expected = if (themeMode == "amoled") "#000000" else "@android:color/system_neutral1_900"
                    assertEquals(expected, darkSurface.textContent)
                }

                document("AndroidManifest.xml").use { manifest ->
                    val root = manifest.documentElement
                    val permissions = root.directChildren("uses-permission")
                        .map { it.getAttribute("android:name") }
                        .toSet()
                    assertFalse("android.permission.INTERNET" in permissions, "INTERNET permission should be removed.")
                    assertFalse("com.google.android.gms.permission.AD_ID" in permissions, "AD_ID permission should be removed.")
                    assertFalse(
                        permissions.any { it.startsWith("android.permission.ACCESS_ADSERVICES_") },
                        "ACCESS_ADSERVICES_* permissions should be removed.",
                    )
                    assertFalse(
                        "android.permission.ACCESS_WIFI_STATE" in permissions,
                        "ACCESS_WIFI_STATE permission should be removed.",
                    )
                    assertFalse("android.permission.READ_LOGS" in permissions, "READ_LOGS permission should be removed.")
                    assertFalse(
                        "com.amazon.privacypass.ATTEST" in permissions,
                        "com.amazon.privacypass.ATTEST permission should be removed.",
                    )
                    assertTrue(
                        "android.permission.ACCESS_NETWORK_STATE" in permissions,
                        "ACCESS_NETWORK_STATE must be preserved for ConnectivityManager callers.",
                    )
                    assertTrue(
                        "android.permission.QUERY_ALL_PACKAGES" in permissions,
                        "QUERY_ALL_PACKAGES must be preserved.",
                    )
                    assertTrue("com.android.vending.BILLING" in permissions, "BILLING permission must be preserved.")
                    assertTrue(
                        "com.android.vending.CHECK_LICENSE" in permissions,
                        "CHECK_LICENSE permission must be preserved (referenced by AppLovin q2.smali).",
                    )

                    val application = root.directChildren("application").single()
                    assertEquals("false", application.getAttribute("android:usesCleartextTraffic"))

                    val components = listOf("activity", "activity-alias", "service", "receiver", "provider")
                        .flatMap { tag -> application.directChildren(tag).map { it.getAttribute("android:name") } }
                    val forbiddenPrefixes = listOf(
                        "com.applovin.",
                        "com.bytedance.sdk.",
                        "com.unity3d.",
                        "com.vungle.ads.",
                        "com.mbridge.msdk.",
                        "com.google.android.gms.ads.",
                        "com.google.android.datatransport.",
                    )
                    forbiddenPrefixes.forEach { prefix ->
                        assertFalse(
                            components.any { it.startsWith(prefix) },
                            "Forbidden component with prefix $prefix remained in manifest on v$version.",
                        )
                    }

                    val expectedCore = listOf(
                        "com.killapps.closeapps.closerunningapps.CloseAppsService",
                        "com.killapps.closeapps.closerunningapps.main.SplashA",
                        "com.killapps.closeapps.closerunningapps.main.MainA",
                        "com.killapps.closeapps.closerunningapps.main.CloseRunningAppsA",
                        "com.killapps.closeapps.closerunningapps.main.AppManagerA",
                        "com.killapps.closeapps.closerunningapps.main.AppInfoA",
                        "com.killapps.closeapps.closerunningapps.main.WhiteListA",
                        "com.killapps.closeapps.closerunningapps.main.HelpA",
                        "com.killapps.closeapps.closerunningapps.main.ResultA",
                    )
                    expectedCore.forEach { componentName ->
                        assertTrue(componentName in components, "Core component $componentName missing on v$version.")
                    }
                    if (version == "1.0.66") {
                        assertTrue(
                            "com.killapps.closeapps.closerunningapps.main.LangA" in components,
                            "LangA missing on v1.0.66.",
                        )
                        assertTrue(
                            "androidx.appcompat.app.AppLocalesMetadataHolderService" in components,
                            "AppLocalesMetadataHolderService missing on v1.0.66.",
                        )
                    }

                    val startupProvider = application.directChildren("provider")
                        .single { it.getAttribute("android:name") == "androidx.startup.InitializationProvider" }
                    val startupInitializers = startupProvider.directChildren("meta-data")
                        .map { it.getAttribute("android:name") }
                        .toSet()
                    assertFalse(
                        "com.unity3d.services.core.configuration.AdsSdkInitializer" in startupInitializers,
                        "Unity AdsSdkInitializer must be removed from InitializationProvider.",
                    )
                    listOf(
                        "androidx.lifecycle.ProcessLifecycleInitializer",
                        "androidx.emoji2.text.EmojiCompatInitializer",
                        "androidx.work.WorkManagerInitializer",
                        "androidx.profileinstaller.ProfileInstallerInitializer",
                    ).forEach { initializer ->
                        assertTrue(initializer in startupInitializers, "AndroidX initializer $initializer missing.")
                    }

                    val appMetaData = application.directChildren("meta-data")
                        .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
                    assertEquals("true", appMetaData["firebase_analytics_collection_deactivated"])
                    assertEquals("false", appMetaData["firebase_analytics_collection_enabled"])
                    assertEquals("false", appMetaData["google_analytics_adid_collection_enabled"])
                    assertEquals("false", appMetaData["firebase_crashlytics_collection_enabled"])
                }

                resourcesChecked = true
            }
        }

        val checkBytecode = bytecodePatch(name = "Verify splash timeout") {
            execute {
                val splashFingerprint = Fingerprint(
                    definingClass = "Lcom/killapps/closeapps/closerunningapps/main/SplashA;",
                    returnType = "V",
                    parameters = emptyList(),
                    filters = listOf(
                        methodCall(definingClass = "Landroid/os/Handler;", name = "postDelayed"),
                        methodCall(definingClass = "Ljava/lang/System;", name = "currentTimeMillis"),
                    ),
                    custom = { method, _ ->
                        method.implementation?.instructions?.any { instruction ->
                            val reference = (instruction as? ReferenceInstruction)?.reference
                            reference is MethodReference && (
                                (reference.definingClass == "Lcom/google/android/ump/ConsentInformation;" &&
                                    reference.name == "requestConsentInfoUpdate") ||
                                    (reference.definingClass == "Lcom/wifi/adsdk/GoogleMobileAdsConsentManager;" &&
                                        reference.name == "gatherConsent")
                                )
                        } == true
                    },
                )
                val wideLiterals = splashFingerprint.method.implementation!!.instructions
                    .mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }
                assertFalse(0x19bcL in wideLiterals, "Original 0x19bc splash timeout should be replaced on v$version.")
                assertTrue(0x32L in wideLiterals, "Expected 0x32 splash timeout on v$version.")

                val adIdMethod = Fingerprint(
                    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;",
                    name = "getAdvertisingIdInfo",
                    returnType = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
                    parameters = listOf("Landroid/content/Context;"),
                ).method
                val firstString = adIdMethod.implementation!!.instructions
                    .take(5)
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? StringReference }
                    .firstOrNull()
                    ?.string
                assertEquals(
                    "00000000-0000-0000-0000-000000000000",
                    firstString,
                    "AdvertisingIdClient.getAdvertisingIdInfo should return zeroed ADID on v$version.",
                )

                bytecodeChecked = true
            }
        }

        Patcher(
            PatcherConfig(
                apkFile = outputApk,
                temporaryFilesPath = temporaryDirectory.resolve("verify-$version-$themeMode").toFile(),
            ),
        ).use { patcher ->
            patcher += setOf(checkResources, checkBytecode)
            val results = runBlocking { patcher.invoke().toList() }
            results.forEach { result ->
                assertNull(result.exception, "Verification patch ${result.patch.name} failed on v$version ($themeMode).")
            }
        }

        assertTrue(resourcesChecked, "Resource verification patch did not run on v$version ($themeMode).")
        assertTrue(bytecodeChecked, "Bytecode verification patch did not run on v$version ($themeMode).")
    }

    private fun resolveBaseApk(version: String, temporaryDirectory: Path): File? {
        val candidates = when (version) {
            "1.0.63" -> listOf("App_Killer_v1.0.63_bundle.apks")
            "1.0.66" -> listOf(
                "App Killer-1.0.66-split-apks/base.apk",
                "App Killer-1.0.66-split-apks.zip",
                "App_Killer_v1.0.66_bundle.apks",
            )
            else -> error("Unsupported test fixture version: $version")
        }

        for (relativePath in candidates) {
            val found = findInAncestors(relativePath) ?: continue
            if (found.name.endsWith(".apk")) {
                return found
            }
            val extracted = temporaryDirectory.resolve("base-$version.apk")
            ZipFile(found).use { archive ->
                val baseEntry = requireNotNull(archive.getEntry("base.apk")) {
                    "Fixture archive ${found.name} does not contain base.apk."
                }
                archive.getInputStream(baseEntry).use { input ->
                    Files.copy(input, extracted)
                }
            }
            return extracted.toFile()
        }
        return null
    }

    private fun findInAncestors(relativePath: String): File? {
        var directory: Path? = Path.of("").toAbsolutePath()
        while (directory != null) {
            val candidate = directory.resolve(relativePath).toFile()
            if (candidate.isFile) return candidate
            directory = directory.parent
        }
        return null
    }

    private fun assertZeroDp(value: String, label: String) {
        assertTrue(value == "0dp" || value == "0.0dp", "Expected $label to be 0dp/0.0dp, was '$value'.")
    }

    private fun Element.directChildren(tagName: String): List<Element> {
        val result = mutableListOf<Element>()
        val children = childNodes
        for (index in 0 until children.length) {
            val node = children.item(index) as? Element ?: continue
            if (node.tagName == tagName) result += node
        }
        return result
    }

    private fun org.w3c.dom.Document.findById(id: String): Element =
        findFirst {
            it.getAttribute("android:id") == "@id/$id" || it.getAttribute("android:id") == "@+id/$id"
        } ?: error("Element @id/$id not found.")

    private fun org.w3c.dom.Document.findFirst(predicate: (Element) -> Boolean): Element? {
        val elements = getElementsByTagName("*")
        for (index in 0 until elements.length) {
            val element = elements.item(index) as? Element ?: continue
            if (predicate(element)) return element
        }
        return null
    }
}
