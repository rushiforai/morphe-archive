// patches/src/test/kotlin/app/zaxor/patches/zalo/ZaloExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, bitmask uniqueness, Issue #6 guard & non-root check for Zalo X0R

package app.zaxor.patches.zalo

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ZaloExtensionSyncTest {

    @Test
    fun `Zalo extension and patches are strictly non-root and never reference zrtc_peer_start_record_audio`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/zalo/src/main/java")
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo")

        val forbiddenTokens = listOf(
            "su -c",
            "/system/bin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"",
            "libmagisk",
            "XposedBridge",
            // Issue #6 permanent regression guard: native ZRTC audio recording hook removed for call-audio integrity.
            "zrtc_peer_start_record_audio",
        )

        val javaFiles = extRoot.walkTopDown().filter { it.isFile && it.extension == "java" }.toList()
        val ktFiles = patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(javaFiles.size >= 80, "Expected >= 80 Zalo Java extension files, found ${javaFiles.size}")
        assertTrue(ktFiles.size >= 100, "Expected >= 100 Zalo Kotlin patch files, found ${ktFiles.size}")

        // String-literal-aware comment stripper (preserves URLs inside string literals).
        val tokenRe = Regex(
            "\"\"\"[\\s\\S]*?\"\"\"|\"(?:\\\\.|[^\"\\\\\\n])*\"|'(?:\\\\.|[^'\\\\\\n])*'|/\\*[\\s\\S]*?\\*/|//[^\\n]*",
        )

        for (file in javaFiles + ktFiles) {
            val code = tokenRe.replace(file.readText()) { m ->
                val tok = m.value
                when {
                    tok.startsWith("//") -> ""
                    tok.startsWith("/*") -> " "
                    else -> tok
                }
            }
            for (token in forbiddenTokens) {
                assertFalse(
                    code.contains(token),
                    "Forbidden token '$token' found in ${file.name}",
                )
            }
        }
    }

    @Test
    fun `Zalo Patch enum ids are unique kebab-case and ZaxorSettingsPage feature bitmasks have zero collisions`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchEnumFile = File(repoRoot, "extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/Patch.java")
        val patchText = patchEnumFile.readText()

        val idReAll = Regex("""^\s+[A-Z0-9_]+\(\s*"([^"]+)"[,)]""", RegexOption.MULTILINE)
        val kebabRe = Regex("""^[a-z0-9-]+$""")
        val ids = idReAll.findAll(patchText).map { it.groupValues[1] }.toList()
        assertTrue(ids.size >= 120, "Expected >= 120 Zalo Patch enum constants, found ${ids.size}")
        for (id in ids) {
            assertTrue(kebabRe.matches(id), "Non-kebab-case Patch id in Patch.java: '$id'")
        }
        assertTrue(ids.size == ids.toSet().size, "Duplicate Patch kebab-case id detected in Patch.java")

        val settingsFile = File(repoRoot, "extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorSettingsPage.java")
        val settingsText = settingsFile.readText()

        val featureLineRe = Regex("""^\s*static\s+final\s+long\s+(FEATURE[23]?_[A-Z0-9_]+)\s*=\s*([^;]+);""", RegexOption.MULTILINE)
        val validMaskRe = Regex("""^1L(?:\s*<<\s*(\d+))?$""")

        val seenMask1 = mutableMapOf<Int, String>()
        val seenMask2 = mutableMapOf<Int, String>()
        val seenMask3 = mutableMapOf<Int, String>()
        for (m in featureLineRe.findAll(settingsText)) {
            val name = m.groupValues[1]
            val expr = m.groupValues[2].trim()
            val vm = validMaskRe.matchEntire(expr)
            assertTrue(vm != null, "Malformed bitmask expression for $name: '$expr' (expected 1L or 1L << N)")
            val shift = vm.groupValues[1].ifEmpty { "0" }.toInt()
            assertTrue(shift in 0..62, "Bit shift out of signed 64-bit range for $name: $shift")
            val targetMap = when {
                name.startsWith("FEATURE3_") -> seenMask3
                name.startsWith("FEATURE2_") -> seenMask2
                else -> seenMask1
            }
            val prev = targetMap.put(shift, name)
            assertTrue(prev == null, "Bit collision at shift $shift between $prev and $name")
        }
        assertTrue(seenMask1.size >= 40, "Expected >= 40 FEATURE_* bitmask constants, found ${seenMask1.size}")
        assertTrue(seenMask2.size >= 20, "Expected >= 20 FEATURE2_* bitmask constants, found ${seenMask2.size}")
        assertTrue(seenMask3.size >= 4, "Expected >= 4 FEATURE3_* bitmask constants, found ${seenMask3.size}")
    }

    @Test
    fun `WallCommentGooglePhotosPatch covers all 4 surfaces and never passes clobbered p0 or p1 at RETURN_VOID`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchFile = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo/WallCommentGooglePhotosPatch.kt")
        val src = patchFile.readText()
        assertTrue(
            src.contains("->rememberCommentRoot(") &&
                src.contains("->rememberDetailRoot(") &&
                src.contains("->rememberImageCommentRoot(") &&
                src.contains("->rememberStatusComposer("),
            "WallCommentGooglePhotosPatch must capture host/root at entry for QuickCommentView, FeedDetailsView, ImageCommentView, and UpdateStatusView (#20)",
        )
        assertTrue(
            src.contains("invoke-static {}, \$WALL_COMMENT_PHOTO_PICKER->\$exitZeroArgMethod()V") &&
                src.contains("\"attachPending\"") &&
                src.contains("\"attachPendingDetail\"") &&
                src.contains("\"attachPendingImageComment\"") &&
                src.contains("\"attachPendingStatusComposer\""),
            "WallCommentGooglePhotosPatch must invoke 0-arg attachPending*() at every RETURN_VOID to prevent D8 p0/p1 VerifyError (Issue #22)",
        )
        assertFalse(
            src.contains("attachToQuickCommentView(") ||
                src.contains("attachToCommentSurface(") ||
                src.contains("attachToStatusComposer("),
            "WallCommentGooglePhotosPatch must not invoke attachTo*(p0, p1) directly at RETURN_VOID",
        )
    }

    @Test
    fun `DriveBackupMicroGPatch forces legacy microG token path and guards Play Services availability (#27)`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val drivePatch = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo/DriveBackupMicroGPatch.kt").readText()
        assertTrue(
            drivePatch.contains("GMS_TOKEN_API_MIN_VERSION") &&
                drivePatch.contains("overwriteCleanMethodBody(pathCheckMethod, \"const/4 v0, 0x0\\nreturn v0\")"),
            "DriveBackupMicroGPatch must force GoogleAuthUtil GMS path check (17895000) to return false so getToken/clearToken always bind microG-RE",
        )
        assertTrue(
            drivePatch.contains("GMS_AUTH_AVAILABILITY_MIN_VERSION") && drivePatch.contains("->ensureMicroGAvailable(Landroid/content/Context;)Z"),
            "DriveBackupMicroGPatch must guard GoogleAuthUtil.ensurePlayServicesAvailable (8400000) with ZaloMicroGSupport.ensureMicroGAvailable",
        )
        assertTrue(
            drivePatch.contains("->interceptSyncActivityResult(Ljava/lang/Object;IILandroid/content/Intent;)Z"),
            "DriveBackupMicroGPatch must intercept SyncGoogleAccountBaseView.onActivityResult so microG OAuth consent RESULT_OK without authAccount extra recovers cleanly (#27)",
        )
        val extrasSrc = File(repoRoot, "extensions/zalo/src/main/java/app/zaxor/extension/zalo/extras/ZaxorExtras.java").readText()
        assertTrue(
            extrasSrc.contains("ZaxorPrefs.bool(context, ZaxorPrefs.RESTORE_GOOGLE_DRIVE_BACKUP, true)"),
            "ZaxorExtras.isRestoreGoogleDriveBackupEnabled must default to true so Drive backup UI is available out of the box (#27)",
        )
    }

    @Test
    fun `Zalo Recommended defaults bundle all safe runtime features and reserve default-false strictly for opt-in packaging, static, hardware, or experimental patches`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo")
        val allowedOptInVars = setOf(
            "amoledThemePatch",
            "changeAppNamePatch",
            "changePhotosPickerPackagePatch",
            "clonePackagePatch",
            "fixVideoCallVolumePatch",
            "labAudio",
            "labMaps",
            "accessibleShareActionsPatch",
            "compactBirthdayCardsPatch",
            "quietReactionPickerPatch",
            "readableChatResumePatch",
            "readableMentionJumpPatch",
            "readablePhotoSelectionCountPatch",
        )
        val patchDeclRe = Regex("""val\s+(\w+)\s*=\s*patch\s*\(([\s\S]*?)\)\s*\{""")
        val nameRe = Regex("""name\s*=\s*"([^"]+)"""")
        val defaultRe = Regex("""default\s*=\s*(true|false)""")
        var totalNamed = 0
        val foundOff = mutableSetOf<String>()
        patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { f ->
            val src = f.readText()
            for (m in patchDeclRe.findAll(src)) {
                val varName = m.groupValues[1]
                val header = m.groupValues[2]
                if (!nameRe.containsMatchIn(header)) continue
                totalNamed++
                val isDefaultOn = defaultRe.find(header)?.groupValues?.get(1) != "false"
                if (!isDefaultOn) {
                    foundOff += varName
                }
            }
        }
        val research = File(patchesRoot, "ZaloResearchLab.kt")
        val declarations = patchDeclRe.findAll(research.readText()).map { it.groupValues[1] }.toList()
        assertTrue(declarations == listOf("floatingCallWindowPatch", "glassRimPatch", "labAlerts", "labInbox", "labDrafts", "labArchive", "labOA", "labNetwork", "labComposer", "labColors", "labAudio", "labProfile", "labOcr", "labMaps"), "Unexpected Zalo research declarations")
        val expected = 85
        assertTrue(totalNamed == expected, "Expected $expected Zalo patches, found $totalNamed")
        assertTrue(
            foundOff == allowedOptInVars,
            "Zalo default=false patches drifted! Expected $allowedOptInVars, found $foundOff",
        )
    }

    @Test
    fun `RecalledMessageVaultPatch has zero hardcoded R8 descriptors and is wired into Ghost Mode flagship suite`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchSrc = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo/RecalledMessageVaultPatch.kt").readText()
        for (forbiddenPin in listOf("Lh04;", "Lz04;", "Lkh7;", "Lsy3;", "Lk4c;")) {
            assertFalse(patchSrc.contains(forbiddenPin), "Hardcoded R8 descriptor '$forbiddenPin' found in RecalledMessageVaultPatch.kt")
        }
        assertTrue(patchSrc.contains("->shouldKeepIncomingRecall("), "Missing single recall hook")
        assertTrue(patchSrc.contains("->interceptDeferredDeleteBatch("), "Missing deferred batch delete hook")
        assertTrue(
            patchSrc.contains("\"drawBubbleFooterText\"") && patchSrc.contains("\"drawMediaPillFooterText\""),
            "Missing in-place ChatRow bubble & media-pill badge hooks",
        )
        val suitesSrc = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloFlagshipSuites.kt").readText()
        assertTrue(suitesSrc.contains("recalledMessageVaultPatch"), "recalledMessageVaultPatch must be bundled in ZaloFlagshipSuites.kt")
    }

    @Test
    fun `MapsMicroG 16KB preflight, Full-Bleed Liquid Glass, and GPU Video Call Beauty hooks stay synced`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val mapsPatch = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo/GoogleMapsMicroGPatch.kt").readText()
        val mapsExt = File(repoRoot, "extensions/zalo/src/main/java/app/zaxor/extension/zalo/backup/MapsMicroG.java").readText()
        assertTrue(mapsPatch.contains("attachGoogleMapsMicroG"), "GoogleMapsMicroGPatch must attach its live settings toggle")
        assertTrue(
            mapsExt.contains("isElfAlignmentCompatibleWithPageSize") && mapsExt.contains("verifyNativeMapsBackendReady"),
            "MapsMicroG must preflight 16KB ELF alignment and LibraryLoader before redirecting to MicroG Dynamite",
        )

        val glassPatch = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo/LiquidGlassNavigationBarPatch.kt").readText()
        val glassExt = File(repoRoot, "extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/LiquidGlassNav.java").readText()
        val glassSettings = File(repoRoot, "extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorSettingsPage.java").readText()
        assertTrue(glassPatch.contains("->pagerTop(Landroid/view/View;II)I"), "LiquidGlassNavigationBarPatch must hook MainTabFrameLayout.onLayout")
        assertTrue(
            glassExt.contains("ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_FULL_BLEED, true)") &&
                glassSettings.contains("ZaxorPrefs.rawBool(context, ZaxorPrefs.LIQUID_GLASS_FULL_BLEED, true)"),
            "Full-Bleed must use the same enabled fallback in runtime and Settings",
        )

        val videoPatch = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo/EnhanceVideoCallsPatch.kt").readText()
        assertTrue(
            videoPatch.contains("Lorg/webrtc/GlShader;") &&
                videoPatch.contains("->rewriteFragmentShader(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;") &&
                videoPatch.contains("->beginUseProgram(Ljava/lang/Object;)V") &&
                videoPatch.contains("->onUseProgram(I)V") &&
                videoPatch.contains("->onReleaseShader(Ljava/lang/Object;)V"),
            "EnhanceVideoCallsPatch must wire per-GlShader EGLContext-safe beauty hooks (#104/#105)",
        )

        val rcPatch = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloRemoteConfigPatch.kt").readText()
        for (forbiddenPin in listOf("Lvpl;", "Llrl;", "Lmql;", "Lavj;")) {
            assertFalse(rcPatch.contains(forbiddenPin), "Hardcoded R8 descriptor '$forbiddenPin' found in ZaloRemoteConfigPatch.kt")
        }
        assertTrue(
            rcPatch.contains("->filterInt(Ljava/lang/String;I)I") &&
                rcPatch.contains("->filterMqlInt(Ljava/lang/String;I)I") &&
                rcPatch.contains("->filterBool(Ljava/lang/String;Z)Z") &&
                rcPatch.contains("->filterLong(Ljava/lang/String;J)J") &&
                rcPatch.contains("->filterJson(Ljava/lang/String;Lorg/json/JSONObject;)Lorg/json/JSONObject;") &&
                rcPatch.contains("->filterLegacyBool(Ljava/lang/String;Z)Z") &&
                rcPatch.contains("->filterLegacyInt(Ljava/lang/String;I)I"),
            "ZaloRemoteConfigPatch must bind all 7 central Remote Config & Legacy Prefs DEX bridges",
        )
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/zalo").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        return null
    }
}
