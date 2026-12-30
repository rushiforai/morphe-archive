import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.funnmedia.waterminder"

class WaterminderSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `WaterMinder 5_10_10 patches apply`() = verifyWaterminderPatches(is512 = false)

    @Test
    fun `WaterMinder 5_12 patches apply`() = verifyWaterminderPatches(is512 = true)

    private fun verifyWaterminderPatches(is512: Boolean) {
        val root = repoRoot()
        val bundle = newestPatchBundle(root)
        assumeTrue(bundle != null, "skipping: no .mpp bundle yet, run ./gradlew :patches:buildAndroid first")
        // The APK lives in the gitignored apks/ directory (base.apk extracted from the XAPK).
        // Skip rather than fail when absent, so the test suite stays green without copyrighted inputs.
        val apkPath = if (is512) "apks/waterminder/5.12/base.apk" else "apks/waterminder/base.apk"
        val apk = File(root, apkPath)
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val patchNames = setOf("Unlock Premium", "Update check off by default")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            patchNames = if (is512) patchNames else patchNames + "Remove license check",
            allPatches = loadAllPatches(bundle!!),
        )
        val byType = classes.associateBy { it.type }

        if (!is512) {
            val licenseClient = byType.getValue("Lcom/pairip/licensecheck/LicenseClient;")
            assertStartsWithReturnVoid(
                licenseClient.method("checkLicense", listOf("Landroid/content/Context;")),
                "LicenseClient.checkLicense"
            )
            val entitlementInfo = byType.getValue("Lcom/revenuecat/purchases/EntitlementInfo;")
            assertStartsWithConstTrue(
                entitlementInfo.method("isActive", emptyList()),
                "EntitlementInfo.isActive"
            )
        }

        // 2. Superwall subscription -> active.
        val subscriptionStatus = byType["Lcom/superwall/sdk/models/entitlements/SubscriptionStatus;"]
            ?: error("SubscriptionStatus not found")
        assertStartsWithConstTrue(
            subscriptionStatus.method("isActive", emptyList()),
            "SubscriptionStatus.isActive"
        )

        // 3. App feature gates -> not premium.
        val featureTypes = if (is512) listOf("Ltw9;", "Llo2;", "Lw57;") else listOf("Lbk8;", "Lle2;", "Lq56;")
        for (type in featureTypes) {
            val cls = byType[type] ?: error("$type not found")
            assertStartsWithConstFalse(
                cls.method("isPremiumFeature", emptyList()),
                "$type.isPremiumFeature"
            )
        }

        // 4. Purchase state -> purchased.
        val purchaseState = byType.getValue(if (is512) "Lu1j;" else "Lnu7;")
        assertStartsWithConstTrue(
            if (is512) purchaseState.method("t", listOf("Lr59;")) else purchaseState.method("a", listOf("Lyv7;")),
            "purchase state"
        )

        // 5. Update check default -> off, toggle still functional.
        assertUpdateCheckDefaultOff(byType, is512)
    }
}

private const val UPDATE_CHECK_KEY = "check_inAppUpdate_enabled"

/** Index of `const-string key` in the method, or null. */
private fun ClassDef.keyIndex(methodName: String, params: List<String>, key: String): Int? {
    val m = try {
        method(methodName, params)
    } catch (e: IllegalStateException) {
        return null
    }
    val insns = m.instructions()
    for (i in insns.indices) {
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? StringReference ?: continue
        if (ref.string == key) return i
    }
    return null
}

private fun const4LiteralAt(cls: ClassDef, methodName: String, params: List<String>, idx: Int): Int? {
    val insn = cls.method(methodName, params).instructions().getOrNull(idx) ?: return null
    if (insn.opcode != Opcode.CONST_4) return null
    return (insn as? NarrowLiteralInstruction)?.narrowLiteral
}

/** Verifies the update-check default flip in the 3 patched methods. */
private fun assertUpdateCheckDefaultOff(byType: Map<String, ClassDef>, is512: Boolean) {
    // 1. Toggle init: default right after the key is now 0.
    val toggle = byType.getValue(if (is512) "Lyl;" else "Lrk;")
    val toggleKey = toggle.keyIndex("<init>", emptyList(), UPDATE_CHECK_KEY)
        ?: error("update-check key not found in ${toggle.type}.<init>")
    assertTrue(
        const4LiteralAt(toggle, "<init>", emptyList(), toggleKey + 1) == 0,
        "${toggle.type}.<init> toggle default must be const/4 0x0"
    )

    // 2-3. MainActivity readers: zero the right register and preserve its original value when needed.
    val main = byType["Lcom/funnmedia/waterminder/screen/activity/MainActivity;"]
        ?: error("MainActivity not found")
    for ((name, params, restore) in listOf(
        Triple("onCreate", listOf("Landroid/os/Bundle;"), true),
        Triple("onResume", emptyList(), is512)
    )) {
        val insns = main.method(name, params).instructions()
        val keyIdx = main.keyIndex(name, params, UPDATE_CHECK_KEY)
            ?: error("MainActivity.$name update-check key not found")
        val callIdx = (keyIdx + 2..keyIdx + 3).single { i ->
            val ref = (insns.getOrNull(i) as? ReferenceInstruction)?.reference as? MethodReference
            if (is512) ref?.definingClass == "Lnk1;" && ref.name == "D"
            else ref?.definingClass == "Lfy1;" && ref.name == "C"
        }
        val call = insns[callIdx] as FiveRegisterInstruction
        val defaultReg = if (is512) call.registerD else call.registerE
        assertTrue(
            const4LiteralAt(main, name, params, callIdx - 1) == 0 &&
                (insns[callIdx - 1] as OneRegisterInstruction).registerA == defaultReg,
            "MainActivity.$name must zero the register passed as the update-check default"
        )
        if (restore) {
            // [const0, INVOKE, MOVE_RESULT, const1, ...].
            assertTrue(
                insns.getOrNull(callIdx + 1)?.opcode == Opcode.MOVE_RESULT,
                "MainActivity.$name MOVE_RESULT must directly follow the preference read"
            )
            assertTrue(
                const4LiteralAt(main, name, params, callIdx + 2) == 1 &&
                    (insns[callIdx + 2] as OneRegisterInstruction).registerA == defaultReg,
                "MainActivity.$name must restore the shared register after MOVE_RESULT"
            )
        }
    }
}
