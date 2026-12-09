// patches/src/test/kotlin/app/zaxor/patches/maps/MapsExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, non-root & bridge verification for Google Maps patch suite

package app.zaxor.patches.maps

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MapsExtensionSyncTest {

    @Test
    fun `Maps extension and patches are strictly non-root and free of shell exec or DRM bypasses`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/maps/src/main/java")
        val carExtRoot = File(repoRoot, "extensions/maps-car/src/main/java")
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps")

        val forbiddenTokens = listOf(
            "su -c",
            "/system/bin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"",
            "libmagisk",
            "XposedBridge",
        )

        val javaFiles = extRoot.walkTopDown().filter { it.isFile && it.extension == "java" }.toList() +
            carExtRoot.walkTopDown().filter { it.isFile && it.extension == "java" }.toList()
        val ktFiles = patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(javaFiles.size >= 50, "Expected >= 50 Maps + Maps-Car Java extension files, found ${javaFiles.size}")
        assertTrue(ktFiles.size >= 90, "Expected >= 90 Maps Kotlin patch files, found ${ktFiles.size}")

        for (file in javaFiles + ktFiles) {
            val content = file.readText()
            for (token in forbiddenTokens) {
                assertFalse(
                    content.contains(token),
                    "Forbidden root/exec token '$token' found in ${file.name}",
                )
            }
        }
    }

    @Test
    fun `every Wave C and core DEX bridge method exists in Maps Java extension`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val extRoot = File(repoRoot, "extensions/maps/src/main/java/app/zaxor/extension/maps")
        val uiRoot = File(repoRoot, "extensions/maps/src/main/java/org/ungoogled/ui")

        val expectedMapsBridges = mapOf(
            "ZaxorMapsPrefs.java" to listOf(
                "compassRadarPatched()",
                "cockpitNightVisionPatched()",
                "gpxWaypointImporterPatched()",
                "drivingProfilesPatched()",
                "appLockPatched()",
                "installerSpoofPatched()",
                "nightDashboardDimmerPatched()",
                "navThermalGovernorPatched()",
                "batterySaverGpsNoticePatched()",
                "offlineTripNotesPatched()",
                "highContrastTurnCardsPatched()",
            ),
            "MapsWaveVController.java" to listOf(
                "resolveNightHudAlpha(boolean",
                "resolvePacedRefreshHz(boolean",
                "evaluateGpsAccuracyNotice(boolean",
                "addNoteToList(",
                "computeContrastRatio(int",
                "onActivityResume(Activity",
            ),
            "MapsAppLock.java" to listOf("onResume(Activity", "onActivityResult(Activity", "BiometricPrompt"),
            "MapsVirtualLocation.java" to listOf("getLastKnownLocation(LocationManager", "transform(Location", "TRANSFORMED_FIXES"),
            "MapsInstallerSpoof.java" to listOf("getInstallerPackageName(PackageManager", "getInstallSourceInfo(PackageManager"),
            "MapsScreenComfort.java" to listOf("dimmerColorForMode(int", "evaluateTunnelDark(float", "apply(Activity"),
            "MapsCompassRadar.java" to listOf("cardinalLabel(float", "bearingDegrees(double", "distanceMeters(double", "showDialog("),
            "MapsGpxImporter.java" to listOf("parseWaypoints(String", "showImportDialog("),
        )
        for ((rel, sigs) in expectedMapsBridges) {
            val f = File(extRoot, rel)
            assertTrue(f.isFile, "Missing Maps extension file: $rel")
            val text = f.readText()
            for (s in sigs) {
                assertTrue(text.contains(s), "Missing '$s' in $rel")
            }
        }

        val resText = File(uiRoot, "Res.java").readText()
        assertTrue(resText.contains("resolve(Context"), "Res.java missing dynamic resolve helper")
        assertTrue(resText.contains("applySystemBarAppearance(Activity"), "Res.java missing light/dark system bar helper")

        // Dynamically verify every markZaxorPatched("...") call across all Maps Kotlin patches maps to
        // a declared *Patched() marker method in ZaxorMapsPrefs.java.
        val prefsText = File(extRoot, "ZaxorMapsPrefs.java").readText()
        val declaredMarkers = Regex("""public\s+static\s+boolean\s+([A-Za-z0-9_]+Patched)\s*\(\s*\)""")
            .findAll(prefsText)
            .map { it.groupValues[1] }
            .toSet()
        assertTrue(declaredMarkers.size >= 65, "Expected >= 65 *Patched() markers in ZaxorMapsPrefs.java, found ${declaredMarkers.size}")

        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps")
        val callRe = Regex("""markZaxorPatched\s*\(\s*"([^"]+)"\s*\)""")
        val missingMarkers = mutableListOf<String>()
        var checkedCalls = 0
        for (kt in patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }) {
            for (m in callRe.findAll(kt.readText())) {
                val marker = m.groupValues[1]
                checkedCalls++
                if (marker !in declaredMarkers) {
                    missingMarkers.add("${kt.name} -> $marker")
                }
            }
        }
        assertTrue(checkedCalls >= 40, "Expected >= 40 markZaxorPatched(...) calls in Maps patches, found $checkedCalls")
        assertTrue(missingMarkers.isEmpty(), "Undeclared ZaxorMapsPrefs markers: $missingMarkers")
    }

    @Test
    fun `Issue 28 regression guards stay intact for HideExploreFeedPatch and HideAdsPatch`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val exploreKt = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps/home/HideExploreFeedPatch.kt").readText()
        assertTrue(exploreKt.contains("\"HIDDEN\""), "HideExploreFeedPatch must resolve the HIDDEN enum constant from <clinit>")
        assertFalse(
            exploreKt.contains("sget-object v\$stateReg, \${stateField.definingClass}->\${stateField.name}:\${stateField.type}"),
            "HideExploreFeedPatch must not re-read Lagwx.a (EXPANDED) instead of HIDDEN",
        )

        val hideAdsKt = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps/search/ads/HideAdsPatch.kt").readText()
        assertTrue(hideAdsKt.contains("unifiedRowsGetter"), "HideAdsPatch must filter unified search rows getter (N() -> List<Lchov;>)")
        assertTrue(hideAdsKt.contains("sponsoredAdsBuilder"), "HideAdsPatch must short-circuit sponsored ads list builder (ar -> List<Lcfuj;>)")
        assertTrue(hideAdsKt.contains("placemarkIsAdMethod"), "HideAdsPatch must bind resolved placemark isAd predicate into SearchAds")

        val searchAdsJava = File(repoRoot, "extensions/maps/src/main/java/org/ungoogled/ui/SearchAds.java").readText()
        assertTrue(searchAdsJava.contains("f.getType() == int.class"), "SearchAds must guard int oneof field `c` against boolean Looi.c")
        assertTrue(searchAdsJava.contains("placemarkIsAdMethod()"), "SearchAds must expose patch-bound placemarkIsAdMethod()")

        // Maps 26.49 ART dex2oat VerifyError regression guards (Lcog;->a & Lrio;->k):
        val offlineKt = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps/offline/BetterOfflineMapsPatch.kt").readText()
        assertTrue(offlineKt.contains("cmpAliasesFlag"), "BetterOfflineMapsPatch must detect cmpg-double operand/dest aliasing (26.49 cog.a)")
        assertTrue(offlineKt.contains("gateInsertAt"), "BetterOfflineMapsPatch must insert gate after if-lez when cmpg-double aliases flag")

        val watermarkKt = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps/ui/HideMapWatermarkPatch.kt").readText()
        assertTrue(watermarkKt.contains("pushPendingWatermarkView"), "HideMapWatermarkPatch must capture watermarkView at index 0 before D8 clobbers p0")
        assertTrue(watermarkKt.contains("applyPendingWatermarkVisibility"), "HideMapWatermarkPatch must invoke 0-arg exit helper at return-void")
        val tweaksJava = File(repoRoot, "extensions/maps/src/main/java/app/zaxor/extension/maps/MapsMapUiTweaks.java").readText()
        assertTrue(tweaksJava.contains("pushPendingWatermarkView(android.view.View"), "MapsMapUiTweaks missing pushPendingWatermarkView")
        assertTrue(tweaksJava.contains("applyPendingWatermarkVisibility()"), "MapsMapUiTweaks missing applyPendingWatermarkVisibility")
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/maps").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        return null
    }
}
