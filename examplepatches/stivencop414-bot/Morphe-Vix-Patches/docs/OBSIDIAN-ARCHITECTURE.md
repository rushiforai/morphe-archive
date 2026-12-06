# PatchLab Obsidian Advanced Architecture

## Hybrid Layered Design
1. **Morphe Patch Layer (`patches/src/main/kotlin/app/morphe/patches/obsidian/`):** 1 core patch (`ObsidianCorePatch`) + 55 individually selectable feature patches across 18 packages. Every patch has explicit `dependsOn(...)` and writes its compile-time feature flag into `assets/patchlab/features.json`.
2. **Native Android DEX Extension (`extensions/obsidian/android/` -> `patchlab-obsidian-ext.dex`, 58,472 bytes):**
   - `PatchLabRuntime` — Activity lifecycle & WebView asset fallback hooks
   - `PatchLabBridge` — Restricted `@JavascriptInterface` (`window.PatchLabNative`)
   - `PatchLabPrefs` — Private `SharedPreferences` + compiled feature manifest reader
   - `PatchLabKeystore` — Hardware-backed Android Keystore `AES/GCM/NoPadding` secret store with `{SECRET:key}` native substitution
   - `PatchLabSecurity` — `BiometricPrompt`/device-credential UI lock, `FLAG_SECURE` Private Vault Mode, canonical path-traversal guard
   - `PatchLabHttpClient` — TLS-verified native HTTP/HTTPS + SSE streaming + cancellation + secret redaction
   - `PatchLabBackupCrypto` — Verified incremental/full ZIP backups + JCA `AES-256-GCM` / `PBKDF2WithHmacSHA256` (310,000 iterations)
   - `PatchLabLocalServer` — Loopback-only (`127.0.0.1`) authenticated MCP JSON-RPC 2.0 & Local REST API server
   - `PatchLabAndroidIntegration` — Native Floating Quick Note dialog, Enhanced Share Menu (`ACTION_SEND`), SAF folder picker, Live Activities notifications, Intent Automation
3. **TypeScript/CSS WebView Runtime (`extensions/obsidian/typescript/` -> `assets/public/patchlab/`):**
   - `patchlab.css` (6,872 B), `patchlab-preboot.js` (3,232 B), `patchlab-runtime.js` (128,538 B) injected deterministically into `assets/public/index.html` by Morphe resource patching.
