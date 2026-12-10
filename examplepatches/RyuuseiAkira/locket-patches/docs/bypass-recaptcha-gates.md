# Bypass remaining reCAPTCHA gates

**Patch name:** `Bypass remaining reCAPTCHA gates` · **Default:** `ON` · **In-App Settings:** `Restart` (under **WIDGETS & SYSTEM**)

Disables the remaining client-side Android reCAPTCHA Enterprise gates that fail signature attestation on re-signed Locket APKs.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`)

## How it works

Guards five Android reCAPTCHA Enterprise feature checks via `GuardWithRNFBConfig` keyed on `RNFBConfigModule["android_friending_recaptcha_enabled"]`, returning `false` when active so re-signed builds do not stall on broken attestation:

1. `androidFriendingRecaptchaEnabled` — adding or accepting friends
2. `androidGroupMembershipRecaptchaEnabled` — joining or leaving Group Chats
3. `androidUsernamesRecaptchaEnabled` — setting or changing your `@username`
4. `androidDataExportRecaptchaEnabled` — requesting an Account Data Export
5. `androidSignupRecaptchaEnabled` — account onboarding / signup verification

> Note: Location overlay reCAPTCHA (`androidLocationCaptionRecaptchaEnabled`) is handled separately by [Fix Weather & Location overlays](fix-weather-location-overlays.md). Server-enforced rate limits and backend verification remain controlled by Locket's servers.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
