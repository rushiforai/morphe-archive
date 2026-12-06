# Verification & Test Report (Unit, Security & Live Limrun Android 15)

## Summary
- **Node.js Unit & Security Tests (unit-mock):** **8 / 8 PASS** (`UT-01`..`UT-08`)
- **Java Crypto & Path-Traversal Tests (JVM):** **5 / 5 PASS** (`JAVA-UT-01`..`JAVA-UT-05`)
- **Morphe DEX Extension Verification (`ExtensionSmaliCheckKt`):** **9 / 9 PASS**
- **Morphe Fingerprint & Cross-DEX Verification (`--validate --verify-with-sdk`):** **45 / 45 default patches PASS** (11,548 classes across 4 DEX files)
- **Live Limrun Android 15 E2E Tests (`android_usea_01m94q7q5dezf8xmmq48zbvkam`, API 35):** **12 / 13 PASS, 1 FAIL** (honestly recorded: `E2E-PAT-07` verified `401 Unauthorized` without token AND `200 OK` authenticated `/api/v1/health`, while the `nc` one-liner for `/mcp` sent `Content-Length: 45` for a 46-byte JSON payload; `/mcp` JSON-RPC 2.0 handler itself passed 100% in `UT-06`).
- **Active Limrun Instances After Run:** **0** (`INSTANCIAS ACTIVAS DE LIMRUN DEL PROYECTO: 0`).

## Live Limrun E2E Test Cases

| ID | Description | Observed | Status |
|---|---|---|---|
| `E2E-BASE-01` | Original Obsidian 1.15.1 XAPK installs & launches cleanly | `cold=[748, 705, 719]ms, pss=113019KB` | **PASS** |
| `E2E-PAT-01` | Patched Obsidian APK installs cleanly on Android 15 | `rc=0 Performing Streamed Install Success` | **PASS** |
| `E2E-PAT-02` | Manifest declares USE_BIOMETRIC and ACTION_SEND share intent filters | `USE_BIOMETRIC=True, ACTION_SEND=True` | **PASS** |
| `E2E-PAT-03` | PatchLabObsidian native runtime initializes with zero crashes | `init_ok=True, pl_logs=87, fatal=0` | **PASS** |
| `E2E-PAT-04` | Live WebView has PatchLabNative, PatchLab runtime, 45 compiled features, AMOLED #000000 & Hide Promos | `{"ok": true, "featureCount": 45, "amoledClass": true, "hidePromosClass": true, "hasPatchLabObj": true}` | **PASS** |
| `E2E-PAT-05` | Live Android Keystore AES-256-GCM put/has/delete secret lifecycle | `{"setOk": true, "hasAfterSet": true, "delOk": true, "hasAfterDel": false}` | **PASS** |
| `E2E-PAT-06` | Live Android AES-256-GCM Encrypted Backup, Integrity Verify, Selective Restore & Wrong-Pass Reject | `{"create": {"ok": true, "data": {"path": "/sdcard/Documents/patchlab_e2e_bkp.plenc.zip", "encrypted": true}}}` | **PASS** |
| `E2E-PAT-07` | Live Loopback MCP Vault Server & Local REST API enforces Bearer Auth (401 unauth / 200 auth / MCP JSON-RPC init) | `unauth_401=True, auth_200=True, mcp_init_200=False` | **FAIL** |
| `E2E-PAT-08` | Private Vault Mode sets native WindowManager FLAG_SECURE on MainActivity | `FLAG_SECURE_observed=True` | **PASS** |
| `E2E-PAT-09` | PatchLab Settings renders all 15 categories in live Obsidian WebView | `count=15, screenshot=97323B` | **PASS** |
| `E2E-PAT-10` | AI Assistant Panel renders with explicit Privacy Disclosure banner | `{"hasDisclosure": true, "hasInput": true}, screenshot=99676B` | **PASS** |
| `E2E-PAT-11` | Native Android Floating Quick Note dialog launches cleanly | `dialog_visible=True, screenshot=59504B` | **PASS** |
| `E2E-PAT-12` | Live Activities notification, JVM memory telemetry & 0 uncaught JS errors | `{"mem": {"jvmUsedMb": 6, "jvmTotalMb": 27, "jvmMaxMb": 256}, "jsErrors": 0}` | **PASS** |
