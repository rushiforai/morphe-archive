package app.morphe.patches.murderhill.billing

import app.morphe.patcher.patch.RawResourcePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.all.misc.hex.hexPatch
import app.morphe.patches.shared.Constants

private const val LIB = "lib/armeabi-v7a/libil2cpp.so"

@Suppress("unused")
val murderhillNativeIapPatch: RawResourcePatch = rawResourcePatch(
    name = "Murderhill Native IAP Verification Bypass",
    description = "Bypasses client-side receipt verification and confirmation failures in Murderhill's native engine, allowing free store purchases to validate and confirm immediately. Uses pattern matching to work across ARM32/ARM64 and game updates.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MURDERHILL)

    dependsOn(
        hexPatch {
            // 1. ValidatePurchaseIfPossible - ARM32: STMFD+MOV -> MOV R0,#1; BX LR
            "30 48 2D E9 01 40 A0 E1".asPatternTo(
                "01 00 A0 E3 1E FF 2F E1"
            ).inFile(LIB)

            // 2. CanCrossPlatformValidate - ARM32: STMFD+LDR -> MOV R0,#0; BX LR
            "30 48 2D E9 C4 50 9F E5".asPatternTo(
                "00 00 A0 E3 1E FF 2F E1"
            ).inFile(LIB)

            // 3. ValidatePurchase - ARM32: STMFD+LDR -> MOV R0,#1; BX LR
            "F0 4B 2D E9 88 42 9F E5".asPatternTo(
                "01 00 A0 E3 1E FF 2F E1"
            ).inFile(LIB)

            // 4. DirectBypassInProcessPurchase - ARM32: BL + MOV -> MOV R0,#1; B skip
            "2E 2B 00 EB 00 10 A0 E1".asPatternTo(
                "01 00 A0 E3 05 00 00 EA"
            ).inFile(LIB)

            // 5. OnConfirmationFailed - ARM32: STMFD -> B OnPurchaseConfirmed
            "F0 4F 2D E9 04 D0 4D E2".asPatternTo(
                "2C 01 00 EA 04 D0 4D E2"
            ).inFile(LIB)

            // 6. OnPurchaseFailed - ARM32: STMFD -> B OnPurchaseConfirmed
            "F0 4F 2D E9 04 D0 4D E2".asPatternTo(
                "60 FB FF EA 04 D0 4D E2"
            ).inFile(LIB)

            // ARM64 patterns (for devices running ARM64 version)
            // 1. ValidatePurchaseIfPossible - ARM64: SUB SP, SP, #0x20; STR... -> MOV W0, #1; RET
            "FD 7B BF A9 F4 4F 01 A9 FD 03 00 91".asPatternTo(
                "20 00 80 52 C0 03 5F D6"
            ).inFile(LIB)

            // 2. CanCrossPlatformValidate - ARM64 -> MOV W0, #0; RET
            "FD 7B BF A9 F4 4F 01 A9 F3 03 00 AA".asPatternTo(
                "00 00 80 52 C0 03 5F D6"
            ).inFile(LIB)

            // 3. ValidatePurchase - ARM64 -> MOV W0, #1; RET
            "FD 7B BF A9 F4 4F 01 A9 F3 03 00 AA".asPatternTo(
                "20 00 80 52 C0 03 5F D6"
            ).inFile(LIB)

            // 4. DirectBypassInProcessPurchase - ARM64: BL -> MOV W0, #1; B
            "94 00 00 00 F4 03 00 AA".asPatternTo(
                "20 00 80 52 14 00 00 14"
            ).inFile(LIB)

            // 5. OnConfirmationFailed - ARM64: BL -> B
            "94 00 00 00 F0 4F 2D E9".asPatternTo(
                "14 00 00 14 F0 4F 2D E9"
            ).inFile(LIB)

            // 6. OnPurchaseFailed - ARM64: BL -> B
            "94 00 00 00 F0 4F 2D E9".asPatternTo(
                "14 00 00 14 F0 4F 2D E9"
            ).inFile(LIB)
        }
    )
}
