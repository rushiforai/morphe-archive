# Issue 19 · visual options

Request: AMOLED black in the patched Google and Gemini apps, hide the Google feed, and optionally restore original app names. Source: https://github.com/ryuya0124/gemini-microg-patches/issues/19

## Current source findings

- `googleAppManifestPatch` in `src/main/kotlin/app/morphe/patches/google/microg/GmsCoreSupportPatch.kt` currently writes `Google (Morphe)` and `Gemini (Morphe)` into the app, activity, and activity-alias labels.
- `geminiStandalonePatch` in `src/main/kotlin/app/morphe/patches/google/gemini/GeminiTargetPackagePatch.kt` currently writes `Gemini (Morphe)` into the app and pre-existing activity and alias labels.
- `googleIconPatch` and `geminiIconPatch` already demonstrate Morphe `stringOption` choices. Their choices concern icons and do not change labels or themes.
- No existing AMOLED color or feed visibility patch was found in these patch modules. The Discover sign-in repair is separate from feed visibility.

## Acceptance checks before a preview

1. Provide a per-app label choice. Preserve the source manifest label when the original name is selected, including Google activity aliases and the Gemini entry shown in Recents. Keep the current names as the default.
2. Offer a Google feed visibility choice with the existing feed visible by default. Hide only the feed surface or navigation entry. Confirm that Google Search, Gemini entry, and account access still work.
3. Offer a per-app AMOLED black choice with the original appearance as default. Cover main surfaces, dialogs, sheets, system bars, and content loading. Confirm both light and dark system themes, readability, and contrast.
4. Test each change on every supported Google and Gemini APK version and in Morphe Manager. Do not release or reply to the issue before testing.

The implementation and emulator validation are still pending.
