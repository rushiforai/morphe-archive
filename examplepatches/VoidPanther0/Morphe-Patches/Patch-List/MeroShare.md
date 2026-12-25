# MeroShare

- Package: `com.meroshare.app` (Google Play ID is the same)
- Analyzed version: 2.0.5 (205)
- minSdk 21, targetSdk 35
- Distribution: XAPK (base + config splits)
- High-security: yes (CDSC MeroShare finance/share-trading app). Re-signed or patched clients may trigger server-side checks, session issues, or account lockout; verify on a throwaway account.

## Patches

| Patch | Target | Hook | Status |
|---|---|---|---|
| Bypass certificate pinning | `Lokhttp3/CertificatePinner;->check(Ljava/lang/String;Ljava/util/List;)V` | `returnEarly()` (void) | implemented |

## Not implemented (no confirmed app-side gate)

| Candidate | Why deferred |
|---|---|
| Root detection bypass | Root/emulator strings found in SDKs (OneSignal/Firebase Crashlytics), but no confirmed `com.meroshare` login/block gate. |
| Emulator detection bypass | `isEmulator` evidence is Crashlytics telemetry, not an app-side block. |

## Not patchable / unconfirmed

| Candidate | Why |
|---|---|
| Server-side attestation / device checks | Not client-side; a patched client may still be rejected. |
| Custom signature/tamper enforcement | Package/signing API strings present in SDK context, but no confirmed app-side enforcement path. |

## Notes

- The patch is client-side only and covers OkHttp `CertificatePinner.check`. It does not bypass server-side TLS, attestation, or account-security checks.
- No root/emulator bypass is included because no app-side enforcement was confirmed in `com.meroshare` code.
