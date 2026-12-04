import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.soosu.notialarm"
private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val APP_PREFERENCE = "Lcom/soosu/notialarm/data/local/AppPreference;"
private const val PREMIUM_KEY = "is_premium_user"
private const val CONSENT_MANAGER = "Lcom/soosu/nextgen/admobnative/AdmobConsentManager;"

class NotialarmSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun com.android.tools.smali.dexlib2.iface.Method.hasString(value: String) = instructions().any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    }

    @Test
    fun `license check is skipped, premium unlocked, telemetry and ads disabled`() {
        val root = repoRoot()
        val apk = File(root, "apks/notialarm/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "1.3.44",
            patchNames = setOf("Disable license check", "Enable Premium", "Disable telemetry", "Disable ads"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        val diagnostics = "emitted classes=${classes.size}"

        // 1. PairIP license check: no VM shield, so checkLicense returns at once.
        val licenseClient = byType[LICENSE_CLIENT] ?: error("$LICENSE_CLIENT not found in emitted dexes")
        assertReturnsEarlyVoid(
            licenseClient.method("checkLicense", listOf("Landroid/content/Context;")),
            label = "LicenseClient.checkLicense(Context)",
            diagnostics = diagnostics,
        )

        // 2. Premium: the local SharedPreferences getter answers true. The stock method reads the
        // "is_premium_user" key with a false default; the patched one returns true before it.
        val appPreference = byType[APP_PREFERENCE] ?: error("$APP_PREFERENCE not found in emitted dexes")
        val premium = appPreference.method("isPremiumUser", emptyList())
        assertForcedBoolean(premium, true, "AppPreference.isPremiumUser()", diagnostics)

        val stock = patchedApkClasses(apk).first { it.type == APP_PREFERENCE }
            .method("isPremiumUser", emptyList())
        assertTrue(
            stock.hasString(PREMIUM_KEY),
            "the stock AppPreference.isPremiumUser() does not read \"$PREMIUM_KEY\"",
        )

        // 3. Disable telemetry: Analytics (deactivated TRUE, ad id FALSE, register-matched), the
        // Crashlytics arbiter getter, Sessions and Performance are forced off.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = true)

        // 4. Disable ads: the consent answer reads false (ad gate fails closed, SDK never initialized) and
        // the suspend gatherConsent hands back a boxed Boolean.FALSE at once, ahead of the stock body
        // (the instance-of continuation check), so the UMP form is not shown.
        val consent = byType[CONSENT_MANAGER] ?: error("$CONSENT_MANAGER not found in emitted dexes")
        assertForcedBoolean(
            consent.method("getCanRequestAds", emptyList()),
            false,
            "AdmobConsentManager.getCanRequestAds()",
            diagnostics,
        )
        val gather = consent.method(
            "gatherConsent",
            listOf("Landroid/app/Activity;", "Z", "J", "Lkotlin/coroutines/Continuation;"),
        )
        val gatherInsns = gather.instructions()
        val sget = gatherInsns[0] as? ReferenceInstruction
        val ret = gatherInsns[1] as? OneRegisterInstruction
        assertTrue(
            gatherInsns[0].opcode == Opcode.SGET_OBJECT &&
                sget?.reference.toString() == "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;" &&
                gatherInsns[1].opcode == Opcode.RETURN_OBJECT &&
                (gatherInsns[0] as OneRegisterInstruction).registerA == ret?.registerA,
            "gatherConsent does not start with sget-object Boolean.FALSE; return-object (same register): " +
                gatherInsns.take(2).map { it.opcode },
        )
        assertTrue(
            gatherInsns[2].opcode == Opcode.INSTANCE_OF,
            "the stock gatherConsent body (instance-of continuation check) should follow the hook: " +
                gatherInsns.take(4).map { it.opcode },
        )
        val stockGather = patchedApkClasses(apk).first { it.type == CONSENT_MANAGER }
            .method("gatherConsent", listOf("Landroid/app/Activity;", "Z", "J", "Lkotlin/coroutines/Continuation;"))
        assertTrue(
            stockGather.instructions()[0].opcode == Opcode.INSTANCE_OF,
            "the stock gatherConsent no longer starts with the instance-of continuation check",
        )
    }
}
