# Hide RICOH Smart Integration — Ricoh Smart Device Connector

Target: `com.ricoh.smartdeviceconnector` 3.17.0.

RICOH Smart Integration (RSI) is Ricoh's cloud service for MFPs. The app shows it in three
places, all of which this patch removes:

- **Home screen tiles.** The function list on the home screen is built from the array returned by
  `ci1.p()` and `ci1.z()`, one entry per function (`ci1` is an enum of the 17 functions the app
  knows about). `SMART_INTEGRATION` is one of those entries. The patch inserts a small compaction
  loop after the array is sorted: it copies every entry except `ci1.v` (the RSI constant) into a
  `Arrays.copyOf` array. Because the loop runs after the sort, the remaining functions keep their
  order. This one choke point covers the home screen, the MFP top-menu lists, and every other view
  that iterates these arrays — including the RSI page itself, which can no longer be opened.
- **The sign-up suggestion in Settings → Other settings.** The `lw2` view model sets the
  "Use RICOH Smart Integration sign-up notification" row to `GONE` only when
  `MyApplication.q()` reports that the connected device has no RSI support, so the row still shows
  up on MFPs that do. The patch turns that support check into an unconditional jump, so the row is
  always hidden. Its checkbox is hidden with it.
- **Backup Settings / Restore Settings rows on the RSI page** are handled by the companion patch
  [Use file-based Backup / Restore](use-file-backup-restore.md), so nothing is lost if the page is
  still reached from an older shortcut.

Nothing else is touched: `ci1.values()` still contains the RSI entry, so anything that looks the
function up by name keeps working — it just never appears in a list.
