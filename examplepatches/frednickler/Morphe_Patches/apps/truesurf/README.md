# True Surf (`com.trueaxis.truesurf`)

| Property | Value |
|---|---|
| **Package Name** | `com.trueaxis.truesurf` |
| **Current Target Version** | `1.2.32` |
| **Distribution Format** | Split APK bundle (APKMirror `.apkm`) |
| **Engine / Architecture** | Custom C++ True Axis engine (`lib/arm64-v8a/libtrueaxis.so`) + Java IAP bridge (`GoogleBillingHelper`) |
| **Patch Source Root** | `patches/src/main/kotlin/app/truesurf/` |
| **Local APK Drop Folder** | `apps/truesurf/apks/` *(gitignored)* |

---

## 1. Quick Start (Local Patching)

1. Drop the original unpatched `.apkm` bundle into `apps/truesurf/apks/`.
2. Run the one-command patch + align + sign script (add `--install` to push directly to a connected device via ADB):
   ```bash
   ./scripts/patch-app.sh truesurf --install
   ```
   Or pass a bundle from any path:
   ```bash
   ./scripts/patch-app.sh truesurf --input /path/to/com.trueaxis.truesurf_1.2.32.apkm --install
   ```
3. Signed split APKs (including the patched `base.apk` and `split_config.arm64_v8a.apk`) are output to `apps/truesurf/output/signed/`.

---

## 2. Technical Architecture & Patch Breakdown

True Surf validates purchases across **two layers**: a Java Google Play Billing wrapper (`GoogleBillingHelper`) and a native C++ engine (`libtrueaxis.so`) that normally sends the purchase token to True Axis's backend before crediting clams/boards/subscriptions.

### 2.1 Layer 1 — Java Billing Bridge (`billing/FreeIapPatch.kt` + `billing/Fingerprints.kt`)
Hooks five methods in `com.trueaxis.googleIAP.GoogleBillingHelper`:

| Method | Patched Behavior |
|---|---|
| `IsStoreActive()Z` | Returns `true` early so the in-game store is always enabled. |
| `billingOnPurchase(String sku, int type)V` | Skips Play Billing and calls `TrueaxisLib.billingPurchaseSuccess(p1, "morphe-token", "com.trueaxis.truesurf", 0)`. |
| `billingOnUpgrade(String newSku, String oldSku)V` | Immediately invokes `TrueaxisLib.billingPurchaseSuccess(...)` for the target SKU. |
| `billingRestoreOnePurchase(String sku)V` | Immediately invokes `TrueaxisLib.billingPurchaseSuccess(...)`. |
| `billingRestorePurchases(int type)V` | Calls `TrueaxisLib.billingNothingToRestore()` and returns cleanly. |

---

### 2.2 Layer 2 — Native C++ Engine (`lib/arm64-v8a/libtrueaxis.so`)
Defined once in `TRUE_SURF_NATIVE_ANCHORS` (`FreeIapPatch.kt`) and shared by both the Morphe `rawResourcePatch` and the local `PatchRunner`:

#### Site 1: `IAPManager::Update(float)` (`0x3f6238..0x3f6258`, 9 ARM64 instructions)
Replaces the HTTP server-verification dispatch with a direct in-process call to `IAPManager::VerifyIAPPurchaseSuccess`, then jumps directly to shared cleanup at `0x3f629c`:

```asm
0x3f6238: mov  x0, x19          ; E00313AA — this (IAPManager*)
0x3f623c: mov  x1, x23          ; E10317AA — productId ([x19, #0xa0])
0x3f6240: mov  x2, xzr          ; E2031FAA — expTimeStr = nullptr
0x3f6244: mov  w3, #0x423f      ; E3478852 — clams low 16 bits
0x3f6248: movk w3, #0xf, lsl#16 ; E301A072 — w3 = 999,999 (0x000F423F)
0x3f624c: mov  w4, #1           ; 24008052 — perfectStormTokens = 1
0x3f6250: bl   0x3f5918         ; B2FDFF97 — IAPManager::VerifyIAPPurchaseSuccess (PC-rel -0x938)
0x3f6254: nop                   ; 1F2003D5
0x3f6258: b    0x3f629c         ; 11000014 — shared cleanup str wzr, [x19, #0x88] (PC-rel +0x44)
```

#### Site 2: `PlayerProfile::IsSubscribedToPerfectStorm`
Overwrites the first two instructions of the function prologue with:
```asm
mov w0, #1    ; 20008052
ret           ; C0035FD6
```

#### Site 3: `PlayerProfile::IsSubscribedToFrequentFlyer`
Overwrites the first two instructions of the function prologue with:
```asm
mov w0, #1    ; 20008052
ret           ; C0035FD6
```

---

## 3. Updating for a New App Version (Checklist)

When True Axis releases a new version (e.g., `1.2.33`):

1. **Download the new `.apkm`** into `apps/truesurf/apks/`.
2. **Verify all 3 native ARM64 anchors**:
   ```bash
   python3 scripts/verify-anchors.py truesurf apps/truesurf/apks/<new_bundle>.apkm
   ```
   - If all 3 report `OK`, skip straight to step 4!
3. **If any anchor reports `BROKEN`** (common when `libtrueaxis.so` is recompiled):
   - Extract `lib/arm64-v8a/libtrueaxis.so` from `split_config.arm64_v8a.apk`.
   - Open in Ghidra / Rizin / IDA (`libtrueaxis.so` typically retains C++ mangled symbols — search for `IAPManager::Update`, `IAPManager::VerifyIAPPurchaseSuccess`, `IsSubscribedToPerfectStorm`, and `IsSubscribedToFrequentFlyer`).
   - **Important PC-relative branch recalculation for `IAPManager::Update`**:
     - Let `A_bl` be the file offset of the 7th instruction (`bl VerifyIAPPurchaseSuccess`) and `T_verify` be the offset of `VerifyIAPPurchaseSuccess`:
       $$\text{imm26} = \frac{T_{\text{verify}} - A_{\text{bl}}}{4} \ \& \ \text{0x03FFFFFF}, \quad \text{word} = \text{0x94000000} \mid \text{imm26}$$
     - Let `A_b` be the file offset of the 9th instruction (`b cleanup`) and `T_clean` be the offset of shared cleanup (`str wzr, [x19, #0x88]`):
       $$\text{imm26} = \frac{T_{\text{clean}} - A_{\text{b}}}{4} \ \& \ \text{0x03FFFFFF}, \quad \text{word} = \text{0x14000000} \mid \text{imm26}$$
     - Encode both 32-bit words in **little-endian** hex and update `TRUE_SURF_NATIVE_ANCHORS` in `patches/src/main/kotlin/app/truesurf/patches/billing/FreeIapPatch.kt`.
   - For `IsSubscribedToPerfectStorm` and `IsSubscribedToFrequentFlyer`, copy the first 32 bytes of each function as the find-pattern, and replace only the first 8 bytes with `20008052C0035FD6`.
   - Re-run `verify-anchors.py` until all 3 report `OK`.
4. **Patch, sign, and test on device**:
   ```bash
   ./scripts/patch-app.sh truesurf --install
   ```
   Verify:
   - Store opens (`IsStoreActive == true`)
   - Purchasing any pack credits clams/item immediately without Google Play dialog
   - Perfect Storm and Frequent Flyer show as active subscriptions
5. **Bump `TARGET_VERSION`** in `patches/src/main/kotlin/app/truesurf/patches/shared/Constants.kt`, run `./gradlew generatePatchesList`, and commit with `bump(truesurf): update target support to vX.Y.Z`.
