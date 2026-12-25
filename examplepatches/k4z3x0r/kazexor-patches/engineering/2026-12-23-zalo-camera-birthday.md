# Zalo 26.12.01 · inbox birthday decorations and camera controls

Independent observations on modified 261201901 sample `00d400e7…`. Discovery 68 and 69 isolate the two inbox readers `5f321f3e63ce69d77fab` (fixed birthday banner) and `cf37cac7a6c1e406c461` (recycled conversation badge). Suppress only a selected value of 1. Leave Contacts, birthday privacy, reminders, gifts, server data and unrelated banner types alone. The existing hide-entire-hub option may already suppress these elements.

Discovery 70 distinguishes the MediaItem binding `e4245c93d920330ef6cd` from the click writer. Request the static tile before first use, without changing the stored flag. Discovery 71 matches `825fc9d756a780acd54a` in the camera preview controller. Its reader allows a chat input mode alongside the existing mode. The view removed on the false path is the `btn_cam_gallery` bound in onFinishInflate. Keep native permission checks, picker, click listeners and other conditions. No permission added or photo accessed by the extension.

All four controls use hidden Lab selection, opt-in preferences and master pause. Test independently on re-entry, including disabled, paused and missing patch, denied media access, reused inbox rows and unchanged reminder settings. Focused Java compilation, 131 JVM and 101 Robolectric tests passed. Clean APK and device checks pending. Rollback by disabling each option and reopening the affected screen, or using the preceding development bundle.

## Persistence test follow-up

`d2f2cc88` passed local T0, Gradle test (T1) and Android bundle/API checks (T2), CI 51396209519 and CodeQL 51396209450. Release 51396209565 failed on the SmartCallShield history size after a fixed 200 ms delay (one failure among 856 Zalo tests). A shared test-only queue marker now synchronizes call shield, recording index and library scans. The full backup fixture waits for both writers instead of sleeping 300 ms. No changes to encryption, production behavior or assertions. All 14 tests in the three affected classes passed three times locally, 42 executions total. Real-device persistence, a clean APK and Morphe validation remain outstanding.
