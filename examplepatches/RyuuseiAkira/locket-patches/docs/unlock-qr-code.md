# Unlock QR code & scanner

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["android_qr_code_config"]`:

1. **QR Profile Sheet & Camera Scanner (`androidQrCodeConfig`):** Returns `{ profileEnabled: true, scanningEnabled: true }`, enabling both Locket's 3D gyroscope-tilting QR profile card (`QrCodeSheetModal`, accessible from `ShareTopSection` / `FriendsSheetModal`) and live in-app camera QR friend scanning (`useQrCodeScanner`).
2. **Discovery Tooltips (`androidQrCodeDiscoveryTooltipsEnabled`):** Enables the contextual QR discovery tooltip for quick access.

## Notes

- Friend invite URLs encoded in the QR card use Locket's standard `https://locket.cam/...` profile links, so unpatched iOS and Android friends can scan your QR card with their native system camera as well.
- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Restart` required).
