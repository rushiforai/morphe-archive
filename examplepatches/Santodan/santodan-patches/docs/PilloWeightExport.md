# Export Pillo weight history to JSON

**Pillo 0.6.31 (code 495)** is supported. Patch name:
**Pillo - Export weight history to JSON**. Independent of the weight import, local
backup, and hybrid notification patches; select any combination.

This is the counterpart to the **Import weight history from JSON** patch: it writes a
JSON file in the same interchange format, which the Simple Weight Tracker importer
(and the Pillo importer) reads.

## Use

1. Patch the original Pillo 0.6.31 app with **Pillo - Export weight history to JSON**
   and install with your signing key.
2. Open the weight tracker's reading-list screen (**Health > Weight**).
3. Tap the **Export** button that sits directly above the native **Log weight**
   button. It is the same native button, so the discount for an identical look is
   that it carries the native leading **+** glyph; only the label differs.
4. Choose **Kilograms (kg)** or **Pounds (lb)** — the unit your Simple Weight Tracker
   is set to — then pick a destination in the file picker (suggested name
   `pillo-weights-kg.json` / `pillo-weights-lb.json`).
5. A toast reports how many records were exported.

The export reads the **selected profile's** weight records only. Pillo stores weights
as epoch seconds and pounds; the file stores epoch milliseconds and the chosen unit,
sorted by date:

```json
{"weights":[{"date":1751583600000,"weight":75.5}]}
```

Pounds convert to kilograms with `kg = lb × 0.45359237` (rounded to three decimals);
timestamps are `seconds × 1000`. The file is written locally through the Storage
Access Framework; nothing is uploaded.

## Reviewed native contract

The merged runtime (`software.santodan.extension.weightexport.WeightExport627`, named
off the `pillo` prefix so the import patch's installed-hook check does not reject it)
uses two hooks on the weight reading-list screen:

1. **`ViewTrackerReadingListActivity.onCreate`** — the patch injects
   `invoke-static {this}, WeightExport627.attach(Activity)` at index 0. `attach`
   stores the host activity (for the profile and tracker-type lookups) and adds a
   headless `ExportFragment` that owns the `ACTION_CREATE_DOCUMENT` picker and result.
2. **The native "Log weight" FAB call** `Ls;->a(ZLjava/lang/String;Lkotlin/jvm/functions/Function0;Ls3/s;ZZLg3/q;II)V`
   inside `ViewTrakcerReadingListScreenKt.ViewTrackerReadingListContent$lambda$4` is
   redirected (via `Pillo627.redirect`) to `WeightExport627.logButton`. That method
   re-invokes the **same** `Ls;->a` component twice inside the app's
   `SpacedColumnKt.SpacedColumn-DzVHIIc`: an identical **Export** button on top and the
   original **Log weight** button below. Because it reuses the exact component, the
   styling is identical; its "+" leading glyph is baked into the component and is not a
   parameter, so it cannot be swapped without abandoning the native button. The modifier
   passed to `Ls;->a` must stay non-null (the component forwards it straight to
   `ModifiersKt.bouncyClickable`), so the native FAB modifier is reused for both buttons
   and the SpacedColumn, with the SpacedColumn's "modifier defaulted" bit cleared.

The button is added **only for the WEIGHT tracker** — the reading-list screen is shared
by every tracker, so `logButton` checks `getVm().getLoggableTrackerType()` on the host
and, for any other tracker, renders just the original button unchanged. On any error it
also falls back to the original render, so the native button can never be lost.

Reading reuses the exact contracts the weight importer proves on 0.6.27, reached by
reflection: `AppDatabaseManager.Companion.getInstance()` →
`getTrackerEventRepository()` →
`findTrackedEventsByUserProfileIdAndTrackerType(profileId, TrackerType.WEIGHT)`, awaited
through `FlowExtensionsKt.firstOnIO` (on 0.6.31 the library calls it wrapped, see
[Pillo631.md](Pillo631.md)) with a `Continuation` proxy. Each `TrackerEvent`
yields `getRecordedAtEpochSec()` and `getWeightRecord().getWeightLbs()`; the selected
profile comes from the activity's `userProfile` field via `getUserProfileId()`. The read
and file write run on a worker thread; the picker launch and toasts on the main thread.

The patch validates every reflected descriptor on the target before injecting (the
read path, the `userProfile` field, the VM tracker-type getter, the native FAB component
and the SpacedColumn), is pinned to 0.6.27, and fails safe (without mutating) if the
exporter is already installed.

## Verification status

Built and verified on the Pillo 0.6.27 emulator install: the patch's descriptor
validation passes; the bundle applies alongside the weight import patch; the redirect
lands (the FAB call now points to `WeightExport627->logButton`) and the merged DEX
contains `WeightExport627` and `ExportFragment`. **On device**, the weight reading-list
screen renders the identical **Export** button stacked above **Log weight** with no
overlap and no crash.

The end-to-end export (picking a unit, writing the file, and importing the result into
Simple Weight Tracker) still needs a device run to confirm the written values; the SWT
import side of the round trip is already device-confirmed.
