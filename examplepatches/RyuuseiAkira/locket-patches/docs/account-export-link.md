# Account export & copy link

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["android_user_data_export_enabled"]`:

1. **Account Data Export (`androidUserDataExportEnabled`):** Unlocks the hidden **Privacy & Data** / **Export Account Data** workflow inside `AccountManagement` (`PrivacyAndDataSheet` and `AccountDataExportSheet`).
2. **1-Tap Copy Profile Link (`androidCopyLinkEnabled`):** Enables the direct **Copy Link** action inside `ShareTopSection` and `ShareBottomSection` so you can copy your invite link without opening the Android share sheet.

## Notes

- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Restart` required).
