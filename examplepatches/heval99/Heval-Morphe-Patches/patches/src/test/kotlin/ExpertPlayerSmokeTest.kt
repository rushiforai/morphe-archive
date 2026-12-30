import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "app.expert.player"
private const val GMA = "Lcom/google/android/gms/ads/"
private const val AD_RUNNABLE = "Lio/flutter/plugins/googlemobileads/FlutterMobileAdsWrapper\$1;"
private const val PAIRIP_LICENSE = "Lcom/pairip/licensecheck/LicenseClient;"
private val GMA_FULL_SCREEN = listOf(
    "interstitial/InterstitialAd;", "admanager/AdManagerInterstitialAd;", "rewarded/RewardedAd;",
    "rewardedinterstitial/RewardedInterstitialAd;", "appopen/AppOpenAd;",
)

class ExpertPlayerSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `all patches of the app work together`() {
        val root = repoRoot()
        val apk = File(root, "apks/expertplayer/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "12.0.2",
            patchNames = setOf(
                "Disable ads",
                "Enable Premium",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // One patch run for all of them; every failing check is reported.
        assertAll(
            { checkAds(classes) },
            { checkPremium(classes) },
        )
    }

    /** Disable ads fails every plugin ad load and skips the PairIP license check. */
    private fun checkAds(classes: List<ClassDef>) {
        // Step 1: PairIP's license check returns at once when the build has it. The official
        // direct APK no longer ships com.pairip classes, so the patch skips the step and there is
        // nothing to assert here.
        val license = classes.firstOrNull { it.type == PAIRIP_LICENSE }
        if (license != null) {
            assertReturnsEarlyVoid(
                license.method("checkLicense", listOf("Landroid/content/Context;")),
                label = "LicenseClient.checkLicense(Context)",
            )
        }

        // Step 2: every google_mobile_ads plugin load reports NO_FILL to Dart.
        val loads = assertFlutterGmaPluginLoadsFail(classes)
        assertTrue(loads.isNotEmpty(), "no plugin load methods found")

        // Step 3: every GMA load entry point returns at once (backstop).
        assertAllReturnEarly(classes, "${GMA}BaseAdView;", "loadAd")
        assertAllReturnEarly(classes, "${GMA}admanager/AdManagerAdView;", "loadAd")
        assertAllReturnEarly(classes, "${GMA}AdLoader;", "loadAd", "loadAds")
        for (owner in GMA_FULL_SCREEN) assertAllReturnEarly(classes, GMA + owner, "load")

        // MobileAds.initialize still runs from the plugin's init thread, so the Dart init Future
        // completes through the SDK's own listener.
        val runnable = classes.firstOrNull { it.type == AD_RUNNABLE }
            ?: error("$AD_RUNNABLE not found in emitted dexes")
        val run = runnable.method("run", emptyList()).instructions()
        assertTrue(
            run.firstOrNull()?.opcode != Opcode.RETURN_VOID && run.any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "${GMA}MobileAds;" && ref.name == "initialize"
            },
            "FlutterMobileAdsWrapper\$1.run() must still call MobileAds.initialize",
        )
    }

    /** Enable Premium marks the RevenueCat entitlement active and injects one when none exists. */
    private fun checkPremium(classes: List<ClassDef>) {
        // The entitlement class is R8-renamed, so find it the way the patch does: by RevenueCat's
        // toString literal, then its only (String, Z isActive, ...) constructor.
        val entitlementInfo = classes.filter { cls ->
            cls.methods.any {
                it.name == "toString" && it.instructions().any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "EntitlementInfo(identifier='"
                }
            }
        }.singleOrNull() ?: error("RevenueCat EntitlementInfo class not found")
        val ctor = entitlementInfo.methods.filter {
            val parameters = it.parameterTypes.map { p -> p.toString() }
            it.name == "<init>" && parameters.size > 2 &&
                parameters[0] == "Ljava/lang/String;" && parameters[1] == "Z"
        }.singleOrNull() ?: error("RevenueCat EntitlementInfo constructor not found")

        // The first instruction overwrites the isActive argument (p2) with true.
        val first = ctor.instructions().firstOrNull()
        assertEquals(Opcode.CONST_4, first?.opcode, "isActive must be forced true before the constructor runs")
        // p0 = v(registers - ins), where ins counts `this` plus every parameter word.
        val ins = 1 + ctor.parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
        val p2 = ctor.implementation!!.registerCount - ins + 2
        assertEquals(p2, (first as OneRegisterInstruction).registerA, "the forced register must be p2 (isActive)")
        assertEquals(1, (first as NarrowLiteralInstruction).narrowLiteral, "isActive must be forced to 1")

        // A never-purchased account has no EntitlementInfo objects, so the patch also adds a
        // synthetic active entitlement into EntitlementInfos' all and active maps.
        val synthetic = entitlementInfo.methods.singleOrNull { it.name == "morpheSyntheticEntitlement" }
            ?: error("morpheSyntheticEntitlement helper was not added")
        assertTrue(
            synthetic.returnType == entitlementInfo.type &&
                synthetic.instructions().firstOrNull()?.opcode == Opcode.NEW_INSTANCE &&
                synthetic.instructions().any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    insn.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                        ref?.definingClass == entitlementInfo.type && ref.name == "<init>"
                },
            "morpheSyntheticEntitlement must construct and return an EntitlementInfo",
        )
        val withEntitlement = entitlementInfo.methods.singleOrNull { it.name == "morpheWithEntitlement" }
            ?: error("morpheWithEntitlement helper was not added")
        assertTrue(
            withEntitlement.parameterTypes.map { it.toString() } == listOf("Ljava/util/Map;", entitlementInfo.type) &&
                withEntitlement.returnType == "Ljava/util/Map;",
            "morpheWithEntitlement must copy the all map and add the synthetic entitlement",
        )
        val infosCtor = classes.flatMap { cls ->
            cls.methods.filter { method ->
                method.name == "<init>" && method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString() == "Ljava/util/Map;" &&
                    method.instructions().any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        insn.opcode == Opcode.INVOKE_STATIC &&
                            ref?.definingClass == entitlementInfo.type &&
                            ref.name == "morpheSyntheticEntitlement"
                    }
            }
        }.singleOrNull() ?: error("patched EntitlementInfos constructor not found")
        val infosInsns = infosCtor.instructions()
        assertTrue(
            infosInsns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                insn.opcode == Opcode.INVOKE_INTERFACE && ref?.definingClass == "Ljava/util/Map;" &&
                    ref.name == "put"
            } &&
                infosInsns.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    insn.opcode == Opcode.INVOKE_STATIC && ref?.name == "morpheWithEntitlement"
                } &&
                infosInsns.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    insn.opcode == Opcode.IPUT_OBJECT && ref?.definingClass == infosCtor.definingClass &&
                        ref?.type == "Ljava/util/Map;"
                },
            "EntitlementInfos constructor must add the synthetic entitlement to active and all maps",
        )
    }
}

