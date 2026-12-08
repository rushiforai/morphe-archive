# Privacy, Redaction & Non-Root Diagnostics Policy

## Core Privacy Guarantees
1. **Local-First Until User Action**: Diagnostics are assembled strictly on-device in memory and never transmitted automatically. Nothing leaves the device unless the user explicitly taps **Open GitHub Issue**, **Send via Email**, **Copy Report**, or **Share**.
2. **Full Editable Preview & Opt-In Toggles**: Users see the exact plain-text / Markdown payload inside an editable `EditText` before sharing and can independently toggle off:
   - App, bundle & device metadata
   - Active patch count & non-sensitive flags
   - Redacted last error excerpt (default **OFF** / explicit opt-in)
3. **100% Non-Root Diagnostics**: `AuroraDiagnosticReport` never executes `su`, never requests root/Magisk/LSPosed/Shizuku, never spawns shell commands, and never reads unrestricted system `logcat` or other apps' private data.
4. **Android 13–18 Clipboard Privacy**: Diagnostic copies automatically attach `android.content.extra.IS_SENSITIVE = true` (`Build.VERSION.SDK_INT >= 33`) so sensitive diagnostic snippets are masked in the Android clipboard overlay.

## Automated PII & Secret Redaction (`AuroraRedactor.java`)
All crash excerpts and user-submitted report fields pass through `AuroraRedactor` (100% pure Java, unit-tested in `AuroraDesignSystemTest.supportCenterRedactorAndDiagnosticReportPrivacyInvariants`) covering **16 sensitive data classes**:

1. HTTP auth/session headers (`Authorization:`, `Proxy-Authorization:`, `Cookie:`, `Set-Cookie:`, `X-Auth-Token:`, `X-Api-Key:`, `X-CSRF-Token:`, `X-IG-WWW-Claim:`, `X-FB-LSD:`, `X-Discord-Token:`)
2. Inline `Bearer` / `Basic` / `OAuth` / `Bot` / `Token` credentials
3. JWTs (`eyJ... . eyJ... . ...`)
4. Meta / Facebook / Instagram tokens (`EAA...`, `IGQ...`)
5. Discord user & MFA tokens
6. GitHub personal access tokens (`ghp_`, `gho_`, `ghu_`, `ghs_`, `ghr_`, `github_pat_`)
7. Cloud, AI & bot API keys (AWS access keys, Google API keys, `sk-` keys, Slack `xox*`, Telegram bot tokens)
8. Sensitive URL query/fragment parameters (`access_token=`, `refresh_token=`, `id_token=`, `token=`, `auth=`, `session=`, `api_key=`, `sig=`, `secret=`, `password=`, `cookie=`, `csrftoken=`, `client_secret=`)
9. JSON key-value secrets (`"password"`, `"session_id"`, `"token"`, `"private_key"`, `"authorization"`, etc.)
10. Device/account key-value identifiers (`imei`, `meid`, `imsi`, `iccid`, `serial`, `android_id`, `advertising_id`, `ad_id`, `gaid`, `device_id`, `fcm_token`)
11. Email addresses (`[REDACTED_EMAIL]`)
12. International and formatted phone numbers (`[REDACTED_PHONE]`, tuned to never corrupt dotted app versions like `457.0.0.55.73`)
13. Standalone 14–18 digit numeric hardware/IMEI IDs (`[REDACTED_ID]`)
14. UUIDs and Advertising IDs (`[REDACTED_UUID]`)
15. User-scoped filesystem paths (`/data/user/<id>/`, `/storage/emulated/<id>/`, `/Users/<name>`, `C:\Users\<name>`)
16. Contextual IPv4 addresses in URLs, socket logs, and `ip:`/`host:` fields (`[REDACTED_IP]`)
