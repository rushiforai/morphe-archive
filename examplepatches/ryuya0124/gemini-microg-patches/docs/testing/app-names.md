# Google and Gemini display names (issue #19)

Use the same patch bundle on the two original APKs. Morphe Manager exposes the options via the gear on each patch in Expert mode. Simple mode keeps the Morphe suffix.

| APK | Patch | Home screen | Gemini task in Recents |
| --- | --- | --- | --- |
| Google | Google and Gemini names | googleName | geminiName |
| Gemini | Gemini launcher name | geminiName | Set on Google |

Each option uses the nameStyle preset (morphe or original) unless a nonblank override is supplied. Clear saved overrides to restore the original labels. The Google host and the Gemini launcher are patched independently. They do not synchronize their settings. Package names and icon choices are independent of the display names.

## Regression procedure

1. Patch both APKs with defaults. Confirm Google (Morphe) and Gemini (Morphe) on the launcher. Start Gemini and read the task description after the Google host takes over.
2. Repeat with Original and empty overrides. With the desktop patcher add `-e "Google and Gemini names" -OnameStyle=original` or `-e "Gemini launcher name" -OnameStyle=original`, respectively. Run `node scripts/verify-original-labels.mjs input.apk output.apk` with aapt2 on PATH for each input. Compare every application, activity and alias label including absent labels. The extra Google launcher must inherit or copy SearchActivity's source label. Keep resource references so the system can select the translation.
3. Repeat with original plus `"-OgoogleName=検索 & News" "-OgeminiName=星空 Gemini"` on Google, and `"-OgeminiName=星空 Gemini"` on Gemini. Check the two launcher names, the host MainActivity label and the task description. Reopen Gemini to detect a stale hardcoded task name.
4. On new versions, check both name patches appear as enabled in Morphe Manager. Test simple mode, the Original dropdown, and custom text. Keep icon and launcher visibility options unchanged.

## v0.3.34-dev.1

- Original and custom builds passed on 11 Google APK inputs (10 versions) and 7 Gemini inputs (4 versions). Original matched all source manifest labels. Custom builds contained the requested text and no Morphe label suffix.
- Android 12, Google 17.86.10.ve.arm64 and Gemini 444. The package manager returned the expected launcher names and the running Gemini task and activity reported Gemini (Morphe), Gemini, and 星空 Gemini for the three cases.
- Morphe Manager 2.13.0-dev.1 on the same emulator patched Gemini 444 with defaults, Google with Original, and Gemini with the custom name SkyGemini.
- The Pixel launcher's app menu can show the Google host name even when Android reports the requested Gemini task name. Samsung One UI was not tested in this run. This was a display-name check without an account.
