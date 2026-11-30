# Bakaláři Ad-Blocking Patch — cz.bakalari.mobile

Binary-patched APK for Bakaláři OnLine v4.3.2 that disables sponsored ad pop-ups by redirecting ad-serving CDN domains to `localhost`.

## How the Patch Works

`cz.bakalari.mobile` is a Flutter application, so ad request URLs are stored as string constants inside `libapp.so` (arm64-v8a). Replacing only the domain-name portion of each URL with `localhost` followed by null bytes keeps the total string length unchanged, so the Flutter AOT snapshot offsets stay valid while every ad request resolves to `localhost` and fails silently.

### Patched Domains

| Domain | Offset | Purpose |
|--------|--------|---------|
| `campaign.bakalari.cz` | `0x0007d02a` | Ad banner API |
| `campaign-dev.bakalari.cz` | `0x0023e3c6` | Dev ad API |
| `netglade.cz` | `0x00079dd6` | Ad network |
| `netglade.cz` | `0x001b0c70` | Ad network domain reference |

### Patch Details

| Offset | Domain | Replacement |
|--------|--------|-------------|
| `0x0007d02a` | `campaign.bakalari.cz` | `localhost` + null bytes (same length) |
| `0x0023e3c6` | `campaign-dev.bakalari.cz` | `localhost` + null bytes (same length) |
| `0x00079dd6` | `netglade.cz` | `localhost` + null bytes (same length) |
| `0x001b0c70` | `netglade.cz` | `localhost` + null bytes (same length) |

## Patched APK

**File:** `cz.bakalari.mobile_4.3.2_patched_v3.apk`

| Check | Result |
|-------|--------|
| Size | ~49.7 MB |
| Signature (v2/v3) | ✅ Valid |
| Zip alignment | ✅ Verified |
| Patched CDN URLs | ✅ All 4 replaced with `localhost` |
| App runs without crashing | ✅ Verified on Android 17 (API 37) |

## Installation

```bash
# Uninstall original first (signature mismatch)
adb uninstall cz.bakalari.mobile

# Install patched APK
adb install cz.bakalari.mobile_4.3.2_patched_v3.apk
```

## Files in This Repository

| File | Purpose |
|------|---------|
| `README.md` | This documentation |
| `cancel_ads.js` | Frida script for runtime ad blocking |
| `patch_apk.py` | Python script to patch `libapp.so` |
| `repack_apk.py` | Script to repack patched `.so` into the APK |
| `repack_and_sign.sh` | Full patch / repack / sign pipeline |

## Manual Patching

```bash
# 1. Extract libapp.so from the original APK
# 2. Patch it
python3 patch_apk.py lib/arm64-v8a/libapp.so libapp.so.patched

# 3. Repack into the APK
python3 repack_apk.py cz.bakalari.mobile_4.3.2.apk libapp.so.patched cz.bakalari.mobile_4.3.2_patched.apk

# Or run the full pipeline
./repack_and_sign.sh cz.bakalari.mobile_4.3.2.apk libapp.so.patched cz.bakalari.mobile_4.3.2_patched.apk
```

---

**Bottom line:** The patched APK `cz.bakalari.mobile_4.3.2_patched_v3.apk` installs, runs without crashing, and blocks sponsored ad pop-ups by redirecting ad CDN URLs to `localhost`.
