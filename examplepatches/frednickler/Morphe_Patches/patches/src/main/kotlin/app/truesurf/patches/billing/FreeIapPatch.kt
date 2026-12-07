package app.truesurf.patches.billing

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.util.returnEarly
import app.shared.extractNativeLibsPatch
import app.truesurf.patches.shared.Constants.COMPATIBILITY_TRUE_SURF
import app.truesurf.patches.shared.Constants.PACKAGE_NAME

/**
 * Path to True Surf's native C++ engine inside `split_config.arm64_v8a.apk` (or merged APK).
 */
internal const val TRUE_SURF_NATIVE_LIB = "lib/arm64-v8a/libtrueaxis.so"

/**
 * Single source of truth for True Surf's 3 ARM64 native binary patches in `libtrueaxis.so`,
 * shared by both Morphe's [trueSurfFreeIapPatch] and the local split-APK [app.truesurf.PatchRunner].
 *
 * ### Patched Sites (v1.2.32 ARM64)
 * 1. **`IAPManager::Update(float)` (`0x3f6238..0x3f6258`, 9 ARM64 instructions)**:
 *    Replaces the remote HTTP receipt-verification call with a direct call to
 *    `IAPManager::VerifyIAPPurchaseSuccess(this, productId, nullptr, 999_999 clams, 1 stormToken)`
 *    and branches straight to shared cleanup at `0x3f629c`:
 *    - `0x3f6238`: `mov  x0, x19`          (`E00313AA`) — `this` (`IAPManager*`)
 *    - `0x3f623c`: `mov  x1, x23`          (`E10317AA`) — `productId` (`[x19, #0xa0]`)
 *    - `0x3f6240`: `mov  x2, xzr`          (`E2031FAA`) — `expTimeStr = nullptr`
 *    - `0x3f6244`: `mov  w3, #0x423f`      (`E3478852`) — clams low 16 bits
 *    - `0x3f6248`: `movk w3, #0xf, lsl#16` (`E301A072`) — `w3 = 999,999` (`0x000F423F`)
 *    - `0x3f624c`: `mov  w4, #1`           (`24008052`) — `perfectStormTokens = 1`
 *    - `0x3f6250`: `bl   0x3f5918`         (`B2FDFF97`) — `IAPManager::VerifyIAPPurchaseSuccess` (PC-rel `-0x938`)
 *    - `0x3f6254`: `nop`                   (`1F2003D5`)
 *    - `0x3f6258`: `b    0x3f629c`         (`11000014`) — shared cleanup `str wzr, [x19, #0x88]` (PC-rel `+0x44`)
 * 2. **`PlayerProfile::IsSubscribedToPerfectStorm`**:
 *    Overwrites prologue with `mov w0, #1 ; ret` (`20008052 C0035FD6`).
 * 3. **`PlayerProfile::IsSubscribedToFrequentFlyer`**:
 *    Overwrites prologue with `mov w0, #1 ; ret` (`20008052 C0035FD6`).
 *
 * **Warning for future version updates:** Instruction #7 (`bl 0x3f5918`) and #9 (`b 0x3f629c`)
 * use PC-relative branch offsets. If `IAPManager::Update` or `VerifyIAPPurchaseSuccess` shift
 * relative to each other in a newer `libtrueaxis.so`, recompute both branch encodings.
 * See `apps/truesurf/README.md` for step-by-step instructions.
 */
internal val TRUE_SURF_NATIVE_ANCHORS: List<Pair<String, Pair<String, String>>> = listOf(
    "IAPManager::Update(float) @ 0x3f6238" to (
        "686A40F9E00314AAE10315AAE203162AE30317AAE4031F2AE503182AE80300F9B6720594" to
            "E00313AAE10317AAE2031FAAE3478852E301A07224008052B2FDFF971F2003D511000014"
        ),
    "PlayerProfile::IsSubscribedToPerfectStorm" to (
        "FD7BBEA9F30B00F9FD030091F30300AAA8EB099468CA41F9F30300AA09A14429" to
            "20008052C0035FD6FD030091F30300AAA8EB099468CA41F9F30300AA09A14429"
        ),
    "PlayerProfile::IsSubscribedToFrequentFlyer" to (
        "FD7BBEA9F30B00F9FD030091F30300AA6DEB099468BE41F9F30300AA09A14429" to
            "20008052C0035FD6FD030091F30300AA6DEB099468BE41F9F30300AA09A14429"
        ),
)

/**
 * **True Surf — Free IAP & Subscription Unlock**
 *
 * Combines two layers:
 * 1. **Java Billing Bridge (`GoogleBillingHelper`)**:
 *    - `IsStoreActive()` always returns `true`.
 *    - `billingOnPurchase`, `billingOnUpgrade`, and `billingRestoreOnePurchase` bypass Google Play
 *      and call `TrueaxisLib.billingPurchaseSuccess(productId, "morphe-token", "com.trueaxis.truesurf", 0)` directly.
 *    - `billingRestorePurchases` short-circuits to `TrueaxisLib.billingNothingToRestore()`.
 * 2. **Native C++ Verifier Bypass (`lib/arm64-v8a/libtrueaxis.so`)**:
 *    - Patches `IAPManager::Update` to bypass True Axis's remote receipt verification server and
 *      credit purchases + 999,999 clams + Perfect Storm tokens locally.
 *    - Forces `IsSubscribedToPerfectStorm` and `IsSubscribedToFrequentFlyer` to return `true`.
 */
@Suppress("unused")
val trueSurfFreeIapPatch = bytecodePatch(
    name = "Free IAP",
    description = "Unlocks all in-app purchases, Clams, Perfect Storm, and Frequent Flyer subscriptions for free.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TRUE_SURF)

    dependsOn(
        extractNativeLibsPatch,
        rawResourcePatch(
            name = "Free IAP Native Verifier Bypass",
            description = "Bypasses server verification and unlocks subscriptions in libtrueaxis.so so purchases complete instantly.",
            default = true
        ) {
            compatibleWith(COMPATIBILITY_TRUE_SURF)

            execute {
                val libFile = runCatching { get(TRUE_SURF_NATIVE_LIB, true) }.getOrNull()
                if (libFile != null && libFile.exists()) {
                    val bytes = libFile.readBytes()
                    var patchedAny = false
                    for ((label, patterns) in TRUE_SURF_NATIVE_ANCHORS) {
                        val (verifyHex, replaceHex) = patterns
                        val verifyBytes = hexBytes(verifyHex)
                        val replaceBytes = hexBytes(replaceHex)
                        val offset = indexOfBytes(bytes, verifyBytes)
                        if (offset != -1) {
                            replaceBytes.copyInto(bytes, offset)
                            patchedAny = true
                            println("[TrueSurf] Patched $label in $TRUE_SURF_NATIVE_LIB at 0x${offset.toString(16)}")
                        } else {
                            println("[TrueSurf] Warning: Pattern not found (or already patched) for $label")
                        }
                    }
                    if (patchedAny) {
                        libFile.writeBytes(bytes)
                    }
                }
            }
        }
    )

    execute {
        // Always report the billing store as initialized/active.
        IsStoreActiveFingerprint.method.returnEarly(true)

        // Short-circuit purchase, upgrade, and single-item restore straight to JNI success callback.
        val instantSuccessSmali = """
            const-string v0, "morphe-token"
            const-string v1, "$PACKAGE_NAME"
            const/4 v2, 0x0
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingPurchaseSuccess(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            return-void
        """.trimIndent()

        BillingOnPurchaseFingerprint.method.addInstructions(0, instantSuccessSmali)
        BillingOnUpgradeFingerprint.method.addInstructions(0, instantSuccessSmali)
        BillingRestoreOnePurchaseFingerprint.method.addInstructions(0, instantSuccessSmali)

        // Prevent bulk restore from failing when unauthenticated with Google Play.
        BillingRestorePurchasesFingerprint.method.addInstructions(
            0, """
            invoke-static {}, Lcom/trueaxis/cLib/TrueaxisLib;->billingNothingToRestore()V
            return-void
            """.trimIndent()
        )
    }
}

private fun hexBytes(hex: String): ByteArray {
    val clean = hex.replace(" ", "")
    return ByteArray(clean.length / 2) { clean.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
}

private fun indexOfBytes(haystack: ByteArray, needle: ByteArray): Int {
    for (i in 0..haystack.size - needle.size) {
        var match = true
        for (j in needle.indices) {
            if (haystack[i + j] != needle[j]) {
                match = false
                break
            }
        }
        if (match) return i
    }
    return -1
}
