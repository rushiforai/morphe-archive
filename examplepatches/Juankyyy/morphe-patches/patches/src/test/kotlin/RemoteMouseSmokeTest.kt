import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.hungrybolo.remotemouseandroid"
private const val PAYWALL_STATE = "Lcom/hungrybolo/remotemouseandroid/purchase/paywall/PaywallScreenState;"
private const val ENTITLEMENTS = "Lcom/hungrybolo/remotemouseandroid/purchase/Entitlements;"
private const val GLOBAL_VARS = "Lcom/hungrybolo/remotemouseandroid/utils/GlobalVars;"
private const val UNLOCK_PRO = "Unlock PRO"
private const val REMOVE_ADS = "Remove ads"
private const val DISABLE_POPUPS = "Disable popups"
private val PATCH_NAMES = setOf(UNLOCK_PRO, REMOVE_ADS, DISABLE_POPUPS)

class RemoteMouseSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `bundle targets Remote Mouse 5_322 for all patches`() {
        val bundle = newestPatchBundle(repoRoot())
        assumeTrue(bundle != null, "skipping: no .mpp bundle yet, run ./gradlew :patches:buildAndroid first")

        val patches = loadAllPatches(bundle!!).filter { patch ->
            patch.compatibility.orEmpty().any { it.packageName == PKG }
        }
        for (name in PATCH_NAMES) {
            val patch = patches.singleOrNull { it.name == name }
                ?: error("Expected exactly one $name patch for $PKG")
            val compat = patch.compatibility.orEmpty().single { it.packageName == PKG }
            assertEquals("Remote Mouse", compat.name)
            assertEquals(listOf("5.322"), compat.targets.map { it.version }, name)
        }
    }

    @Test
    fun `Unlock PRO forces FULL_ACCESS and global entitlement flags`() {
        assertUnlockPro(patchRemoteMouse(setOf(UNLOCK_PRO)))
    }

    @Test
    fun `Remove ads disables banners and interstitials on its own`() {
        assertAdsDisabled(patchRemoteMouse(setOf(REMOVE_ADS)))
    }

    @Test
    fun `Disable popups suppresses the dialogs and update check on its own`() {
        assertPopupsDisabled(patchRemoteMouse(setOf(DISABLE_POPUPS)))
    }

    @Test
    fun `all three Remote Mouse patches work together`() {
        val classes = patchRemoteMouse(PATCH_NAMES)
        assertUnlockPro(classes)
        assertAdsDisabled(classes)
        assertPopupsDisabled(classes)
    }

    private fun patchRemoteMouse(patchNames: Set<String>): Map<String, ClassDef> {
        val root = repoRoot()
        val bundle = newestPatchBundle(root)
        assumeTrue(bundle != null, "skipping: no .mpp bundle yet, run ./gradlew :patches:buildAndroid first")
        // The APK lives in the gitignored apks/ directory (base.apk extracted from the APKM).
        // Skip rather than fail when absent, so the test suite stays green without copyrighted inputs.
        val apk = File(root, "apks/remotemouse/5.322/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        return applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            patchNames = patchNames,
            allPatches = loadAllPatches(bundle!!),
        ).associateBy { it.type }
    }

    private fun assertUnlockPro(byType: Map<String, ClassDef>) {
        // 1. Paywall UI gate -> FULL_ACCESS.
        val paywall = byType[PAYWALL_STATE] ?: error("$PAYWALL_STATE not found")
        val derive = paywall.method("derive", List(6) { "Z" })
        assertStartsWithSgetObject(derive, PAYWALL_STATE, "FULL_ACCESS", "PaywallScreenState.derive")

        // 2. Real feature flags -> all true.
        val entitlements = byType[ENTITLEMENTS] ?: error("$ENTITLEMENTS not found")
        val recompute = entitlements.method("recompute", emptyList())
        assertStartsWithConstTrue(recompute, "Entitlements.recompute")

        val sputBooleans = recompute.instructions()
            .filter { it.opcode == Opcode.SPUT_BOOLEAN }
            .map { ((it as ReferenceInstruction).reference as FieldReference).name }
            .toSet()
        assertTrue(
            "isRemoveAds" in sputBooleans && "isBuyMedia" in sputBooleans,
            "Entitlements.recompute must force GlobalVars flags; sput-boolean fields: $sputBooleans"
        )
        assertTrue(
            recompute.instructions().any { it.opcode == Opcode.RETURN_VOID },
            "Entitlements.recompute must contain return-void"
        )
        assertTrue(
            GLOBAL_VARS in recompute.instructions()
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass }
                .toSet(),
            "Entitlements.recompute must write to $GLOBAL_VARS"
        )
    }

    private fun assertAdsDisabled(byType: Map<String, ClassDef>) {
        val googleAd = byType.getValue("Lcom/hungrybolo/remotemouseandroid/functions/ads/GoogleAd;")
        val controller = byType.getValue("Lcom/hungrybolo/remotemouseandroid/functions/ads/AdController;")
        val bannerParameters = listOf("Landroid/content/Context;", "Landroid/view/ViewGroup;")

        assertStartsWithReturnVoid(googleAd.method("loadFullAd", emptyList()), "GoogleAd.loadFullAd")
        assertStartsWithReturnVoid(
            googleAd.method("displayInterstitial", emptyList()),
            "GoogleAd.displayInterstitial",
        )
        assertStartsWithReturnVoid(googleAd.method("onCreateAdd", bannerParameters), "GoogleAd.onCreateAdd")
        assertStartsWithReturnVoid(controller.method("loadFullAd", emptyList()), "AdController.loadFullAd")
        assertStartsWithReturnVoid(controller.method("onCreateAdd", bannerParameters), "AdController.onCreateAdd")
    }

    private fun assertPopupsDisabled(byType: Map<String, ClassDef>) {
        val whatsNew = byType.getValue("Lcom/hungrybolo/remotemouseandroid/dailog/WhatsNewDialog;")
        val rate = byType.getValue("Lcom/hungrybolo/remotemouseandroid/dailog/RateDialog;")
        val updater = byType.getValue("Lcom/hungrybolo/remotemouseandroid/network/AutoUpdater;")

        val shouldShow = whatsNew.method("shouldShow", emptyList())
        assertStartsWithConstFalse(shouldShow, "WhatsNewDialog.shouldShow")
        assertEquals(Opcode.RETURN, shouldShow.instructions().getOrNull(1)?.opcode, "WhatsNewDialog.shouldShow")
        assertStartsWithReturnVoid(
            rate.method("show", listOf("Landroidx/fragment/app/N;", "Ljava/lang/String;", "Z")),
            "RateDialog.show",
        )
        assertStartsWithReturnVoid(
            updater.method("checkUpdate", listOf("Ljava/lang/String;")),
            "AutoUpdater.checkUpdate",
        )
    }
}
