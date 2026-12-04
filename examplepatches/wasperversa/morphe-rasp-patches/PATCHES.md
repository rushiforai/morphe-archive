# Patches

> Generated from `patches-list.json` — **v1.1.0** (`main`) · **8 patches** across **2 apps** · back to [README](README.md)

---

## Vi App (com.mventus.selfcare.activity)

**Supported versions:** `10.33.1` `10.35.0`

| Patch | Details |
|---|---|
| **Disable RASP** | Bypasses device security checks such as root, USB debugging, and modified environment detection, so the app can be used normally on any device. |

---

## YONO SBI (com.sbi.lotusintouch)

**Supported versions:** `experimental 2.30.02`

| Patch | Details |
|---|---|
| **Disable Bureau SDK native Frida check** | Fixes a false-positive Frida/hooking-detection block in YONO SBI caused by the bundled Bureau device-fingerprinting SDK's native hooking check, so the app can be used normally with instrumentation/debugging tools attached. |
| **Disable Bureau SDK native root check** | Fixes a false-positive root-detection block in YONO SBI caused by the bundled Bureau device-fingerprinting SDK's native root check, so the app can be used normally on a rooted device. |
| **Disable anti-tamper reaction crash** | Neutralizes a DexGuard-style anti-tamper "reaction" system injected into 28 unrelated classes across this app's dex shards, which deliberately crashes the app with a NullPointerException (via a reflective call made with a null receiver) when triggered by a signature/tamper mismatch. This is a separate crash-trigger mechanism from the signature check itself (see the signature-spoof patch) and fires even after that check is defeated. This patch folds the decoy method's body to a no-op; it does not touch login, payment, or any server-side validation. |
| **Disable developer-mode/USB-debugging detection** | Fixes a false-positive block in YONO SBI caused by the bundled Flutter plugin's developer-options and USB-debugging detection, so the app can be used normally with Developer Options or ADB enabled. |
| **Disable screenshot-blocking (FLAG_SECURE)** | Fixes a false-positive screenshot/screen-recording block in YONO SBI caused by the bundled Flutter no_screenshot plugin applying FLAG_SECURE app-wide, so screenshots work normally outside of NPCI's own mandated PIN-entry screen. |
| **Spoof signing certificate for re-signed builds** | Makes every in-scope read of this app's own signing certificate (SigningInfo.getSigningCertificateHistory()/getApkContentsSigners(), PackageManager.checkSignatures) report the genuine Play Store release's certificate instead of whatever is actually installed. This is needed because this APK must be re-signed with a different key to apply any patch at all, which would otherwise trip the app's build-tamper detection and crash it immediately on launch (a real, working anti-repackaging check, not a false positive) - this patch deliberately defeats that check so a legitimately re-signed/sideloaded build runs, for users who already know exactly which patched build they are running. It does not touch login, payment, or any server-side validation. |
| **[stub] Disable debugger-check decoy-reaction gate** | Forces the Bureau device-fingerprinting SDK's debugger-attached check to always take its real detection path (Debug.isDebuggerConnected()) instead of its decoy-reaction branch, by folding the gate that decides between them. [stub]: applies cleanly but not yet confirmed effective at runtime (requires an attached debugger to exercise) - disabled by default until verified. |

---
