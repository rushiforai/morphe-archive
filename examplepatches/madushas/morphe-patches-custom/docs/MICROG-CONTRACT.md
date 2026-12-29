# MicroG-RE / GmsCore manifest contract

`GmsCoreSupportPatch.kt` rewrites manifests and injects spoofing metadata that a
MicroG-RE (or GmsCore fork) build must understand. MicroG renames permissions and
provider authorities between releases, so the contract is checked mechanically.

## Last verified

| Date | MicroG-RE | Package | Version code | Result |
|---|---|---|---|---|
| 2026-12-28 | 8.0.1 | `app.morphe.android.gms` | `255070354` | PASS — `scripts/check-microg-contract` |
| 2026-12-19 | 7.5.0 | `app.revanced.android.gms` | `255070329` | PASS — `scripts/check-microg-contract` |

Earlier local notes recorded 7.3.1; the default vendor switched to `app.morphe.android.gms`
for MicroG 8.0+. The 2026-12-28 run used the public `microg-8.0.1-icon-arm64-v8a.apk`
release and confirmed the 8.0.1 manifest/DEX names in this contract (also checked while
diagnosing Kimi Google Sign-In). Re-run `scripts/check-microg-contract` against a newer
MicroG-RE APK fixture whenever that fixture is updated.

## Checked names (default vendor `app.morphe.android.gms`, group `app.morphe`)

Manifest permission declarations expected by the patch:

- `app.morphe.android.providers.gsf.permission.READ_GSERVICES` (vendor-group GSF twin)
- `app.morphe.gms.EXTENDED_ACCESS` (dangerous permission gating account reads)
- `android.permission.FAKE_PACKAGE_SIGNATURE` (MicroG-RE 7.5.0+; older MicroG used
  `org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE` — the patch requests both)
- `com.google.android.providers.gsf.permission.READ_GSERVICES` remains as a literal
  because GServicesProvider reads that literal name from the caller's manifest.

Dex strings / metadata keys MicroG reads from the patched app:

- `app.morphe.android.gms.SPOOFED_PACKAGE_NAME`
- `app.morphe.android.gms.SPOOFED_PACKAGE_SIGNATURE`
- generic `.android.gms.SPOOFED_PACKAGE_NAME` / `.android.gms.SPOOFED_PACKAGE_SIGNATURE`
- `app.morphe.gms.EXTENDED_ACCESS`
- `MICROG_PACKAGE_NAME` family (`MICROG_PACKAGE_NAME`); MicroG-RE 7.5.0 does not expose
  the exact `app.revanced.MICROG_PACKAGE_NAME` literal, only `*_MICROG_PACKAGE_NAME`
  fragments, so the exact key is reported as a NOTE and the injection is kept for
  compatibility.

Provider authorities the patch's `GMS_AUTHORITIES` rewrite produces and MicroG
declares:

- `app.morphe.android.gms.fileprovider`
- `app.morphe.android.gms.auth.accounts`
- `app.morphe.android.gms.chimera`
- `app.morphe.android.gms.fonts`
- `app.morphe.android.gms.phenotype`
- `app.morphe.android.gsf.gservices`
- `app.morphe.android.gsf.subscribedfeeds`
- `app.morphe.settings`

## Running the check

```bash
scripts/check-microg-contract path/to/microg.apk
```

The fixture APK stays local/private and is never committed. If a new MicroG-RE
release fails the check, update the patch assumptions (or the checker and this
document together) with a changelog note.
