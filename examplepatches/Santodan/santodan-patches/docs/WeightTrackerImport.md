# Import weights into Simple Weight Tracker

**Simple Weight Tracker 4.0.0 (code 392)** is supported. Patch name:
**Simple Weight Tracker - Import weights from JSON**. Independent of the premium
unlock patch; select either or both.

Simple Weight Tracker has no native import or export. This patch adds one, reading
the repo's SWT/Pillo interchange JSON and writing native `Weight` records through
the app's own Realm.

## Format

```json
{"weights":[{"date":1751583600000,"weight":75.5}]}
```

- `date` — epoch **milliseconds** (SWT's native `Weight.date`), numeric, between
  2000-01-01 and 2100-01-01.
- `weight` — **kilograms** (SWT's native `Weight.weight`), a positive finite number.

This is the same interchange format the Pillo **Import weight history from JSON**
patch consumes, so a JSON produced for one works for the other. (Pillo's own
`.pillo-backup.zip` is a different artifact — a full SQLite snapshot — and is not a
weights JSON; producing the JSON from Pillo is a separate step.)

## Use

1. Install the patched Simple Weight Tracker (premium and/or import patch) with your
   signing key.
2. Open the **Records** screen. A blue **Import weights** button is overlaid in the
   bottom-left corner.
3. Tap it, choose the weights JSON in the system file picker.
4. A toast reports how many records were imported and how many were skipped.

Entries whose exact timestamp already exists are skipped, so re-importing the same
file is safe. Duplicate timestamps within the file are collapsed. Imported records
have no note and can be edited or deleted with the app's normal controls. The file
is read locally; nothing is uploaded, and the patch embeds no data.

Limits: 4 MB and 50,000 entries. An invalid file is rejected (with a message)
before any record is written.

## Reviewed native contract

The runtime (`software.santodan.extension.swtweight.WeightTrackerImport`) is merged
into the app and injected at `RecordsActivity.onCreate`:

- The patch inserts `invoke-static {this}, WeightTrackerImport.attach(Activity)` at
  method entry. `attach` defers all UI work to a `decorView.post`, adds a headless
  `ImportFragment` (SAF `ACTION_OPEN_DOCUMENT` picker) and overlays the button with
  `addContentView`.
- Insertion uses the app's own Realm facade `Lio/realm/f;`, reached by reflection
  with the exact descriptors the app uses in its native save-weight handler
  `Le1/D;->e`: `q0()` (getDefaultInstance), `i()` (begin), `j0(Class)`
  (createObject), `e()` (commit), `a()` (cancel), and `K0(Class)` → `Lio/realm/n;`
  with `e(String, Long)` (equalTo) + `b()` (count) for the timestamp-exists check.
  Records are written with `Weight.setDate(Long)`, `setWeight(Float)`,
  `setNote(String)`. The import runs on the main thread, in one transaction, and
  closes the Realm instance; on any error the transaction is cancelled.

The patch validates every one of those descriptors on the target before injecting,
is pinned to 4.0.0 and the XAPK input, and fails (without mutating) if the importer
is already installed or the contracts differ.

## Verification status

Built and statically verified against the real input: the module compiles; the
patch's descriptor validation passes; the bundle applies to the original arm64 XAPK
alongside the premium patch; the merged DEX contains `WeightTrackerImport`,
`ImportFragment` and `ImportException`; and `attach(this)` is injected at
`RecordsActivity.onCreate` entry (the `this` register confirmed by the following
`invoke-super onCreate`). Delivered APK is signed.

**Device testing is still required** and has not been done: that the button renders
on the Records screen, the file picker opens, and the records actually land in Realm
and appear in the app. These are runtime behaviors (overlay view, SAF, obfuscated
Realm reflection) that static checks cannot confirm.
