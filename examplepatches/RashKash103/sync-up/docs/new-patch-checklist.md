# New patch checklist

Go through this for every new patch, and for any change that adds a setting, a screen, a stored
value, or something shown to the reader. Each item is here because missing it has already shipped
a bug once. The reasons behind each are in [CLAUDE.md](../CLAUDE.md); this page is the list.

Tick an item off only once you have checked it, not when you believe it holds.

## Before writing it

- [ ] **It is a Sync for Reddit patch.** Anything for another client belongs in
  [Patcheddit](https://github.com/wchill/patcheddit).
- [ ] **Fingerprints are written against the real APK**, read with androguard, never guessed.
  Fingerprint strings equal a whole string of the method, not part of one.
- [ ] **A fingerprint matches on something inside the method, not on its shape alone.** Other
  bundles loaded beside this one wrap methods, moving the body into a private
  `morpheOriginal_<name>_0` and leaving a three-line stub under the old name. A match on
  signature and class alone finds the stub when that runs first. A string or instruction the
  body holds follows it, and leave `accessFlags` out, since the moved body is `private`.
- [ ] **It has a category**, one of the eight already in use, numbered as the others are.
- [ ] **No text option's description says `folder`, `image`, `mipmap`, `drawable`, `file path`,
  or `separated by commas`, and no key says `icon`, `header`, or `color`**, unless that is the
  editor wanted. The manager picks a folder picker, a file picker, a list, or a colour picker from
  those words.
- [ ] **Its description is one or two sentences** saying what it does. The detail goes in the
  README, below `PATCHES_END`.

## Writing it

- [ ] **A setting that changes a colour of the theme is folded into `gb.i.s()`.** Sync redraws
  a screen only when that summary of its theme changes, so a colour left out of it changes
  nothing until the screen is rebuilt, which reads as the setting not saving.
- [ ] **Every extension class the app calls into or builds is public**, with a public
  no-argument constructor where the system or Sync builds it. The patch checks this and fails
  rather than crashing on a device.
- [ ] **Every injected call is checked with `requireExtensionMethods(...)`.** The descriptor must
  be the one the extension declares, not the type of the register.
- [ ] **The register count is checked before borrowing one**, and nothing reads a parameter
  register after Sync may have reused it.
- [ ] **Nothing names okio.** It is in the app under another name.
- [ ] **No toasts.** Use `Logger.printInfo`, not `printException`.
- [ ] **A weak map keyed by a view, a screen, or a window is a `ScreenMap`**, and a
      `SyncUpSettings.whenChanged` listener that holds a view passes the view as its owner.
      Otherwise a value that leads back to its key keeps the screen in memory for good.
- [ ] **Nothing keeps the screen drawing or the phone awake.** A pre-draw listener only writes to
  a view what the view does not already have, `setClipToOutline` and an icon's tint included,
  finds resource ids through `Ids`, and does nothing where its feature is off. A timer that
  repeats stops when its feature is off and when its screen is left. Check with
  `dumpsys gfxinfo <pkg>` before and after twenty untouched seconds: the frame count must not
  move.
- [ ] **`./gradlew :extensions:syncforreddit:lintRelease` passes.** The app runs from API 23, and
  only lint catches a call that does not exist there.

## Anything private

Private means a key, a password, a passphrase, a certificate, a token, an account name, or the
address of anything the reader runs or typed in themselves.

- [ ] **It is never stored in Sync's own settings files.** Register it in `PrivateSettings`,
  saying which file it lives in and whether it is a `SECRET`, a `SERVER`, or `REPEATS` another
  key. That keeps it out of every backup, takes it out of logs and reports, and hides it on the
  screen while a recording runs.
- [ ] **The patch depends on `privateSettingsPatch`.**
- [ ] **A restore that loses it says so.** If nothing already alerts when it is missing, add an
  entry to `RestoredWithout.KEPT`.
- [ ] **It is hidden while the screen is being recorded.** Settings rows are covered already.
  Anything else that shows it, such as a custom list, a dialog, or a field, goes through
  `OnScreen.text`, and a dialog that edits it asks `OnScreen.refuseEditing` first.
- [ ] **Its dialogs and messages are hidden too.** Activities and Sync's sheets are watched
  already. A dialog the patch builds is shown with `OnScreen.show(builder)`, or
  `OnScreen.shown(dialog)` where it is created first. A toast or one of Sync's notices
  (`gb.p.d`) built from anything other than fixed words passes it through `OnScreen.said`,
  because the system draws those and nothing can hide them once shown.
- [ ] **`uv run test/check_private_settings.py` passes.** It fails on a private-looking key that
  is not registered, on a file that shows a private value without `OnScreen`, on a dialog not
  shown through `OnScreen`, and on a message built from a value without `OnScreen.said`.
- [ ] **Anything private that is not a stored setting**, such as a value read from a server, is
  never logged as it is. If it can reach a log, `Scrub` recognises its shape, and
  `ReportScrubTest` has a planted value for it.
- [ ] **Nothing about the reader goes into a report.** `Diagnostics` lists every field by name.

## Settings

- [ ] **Its rows are in a category of their own**, never inside one of Sync's. Sync hides whole
  categories in tablet mode.
- [ ] **It is gathered and searchable**: `GatheredSettings.gather` or `page`, and `searchOn` for a
  screen of its own.
- [ ] **A row for one of Sync's own settings declares no `android:defaultValue`**, or upgrading
  changes behaviour.
- [ ] **A key never changes type**, or old backups stop restoring.
- [ ] **A row is on the screen the reader means, found by a string on it.** A screen's file is not
  always named after its title: *Settings > Comments* is `cat_comment_view_customization.xml`.
- [ ] **A setting of ours that looks like one of Sync's sheets is built from that sheet's own
  layouts**, not drawn to resemble it. See `UsersPage`.
- [ ] **Icons go through `drawableNamed`.** Most of the app's drawables are stubs that take a
  screen down.
- [ ] **If it needs setting up, it has a help page** in `docs/help/`, opened with `Help.show`.
- [ ] **If it can go wrong, its area's list in `Problems` covers it.**

## Testing it

- [ ] `./gradlew buildAndroid` passes.
- [ ] **It is applied to a real APK.** Count `Applied:` against the patches on by default, and
  check there is no `FAILED`.
- [ ] `uv run test/check_extension_calls.py <patched.apk>` resolves every call.
- [ ] `uv run test/test_request_parsing.py` passes.
- [ ] **It is used on a device**, in phone and tablet mode, and in light and dark themes.
- [ ] **Anything sized to a comment is tried in dual pane and in a thread opened on its own on a
  tablet.** Sync sizes a comment's text from the whole screen, so anything that takes its width
  from that figure needs `commentColumnPatch`.
- [ ] **Backup, then Restore**, both to the end, if it touches the settings. The written file is
  valid JSON, holds the new keys, and holds no secret.
- [ ] **A screen recording is started and its screens are opened.** Nothing private shows.
- [ ] **If it changes recording itself**, `test/device/recording_across_screens.sh` is run and
  `test/device/check_recording_evidence.py` passes on what it kept.
- [ ] **What the dex holds is checked** for a leftover diagnostic, or a stale bundle.

## Shipping it

- [ ] **It has a page in `docs/patches/<slug>.md`**, in the format of the others: what it does,
  *What it changes* as short bullets, `<!-- settings -->`, and *Limits*. Every row it adds is
  named in the front matter, by `key:` or `screen:`, with a `where:` path the reader taps;
  rows reached from anywhere but Settings are drawn under *Elsewhere in Sync* by themselves.
- [ ] **`docs/settings-list.json` is read again from a patched build** whenever a row is added,
  renamed, or moved: `uv run docs/site/settings_from_apk.py <patched APK> <stock Sync>`.
- [ ] **`uv run test/check_docs.py` passes**, with every setting described. It fails on a page
  naming a row that no longer exists and on a path naming the wrong screen of Sync's.
- [ ] **The README's *What the patches do* section describes it**, under its category's heading.
- [ ] **What was learnt goes in [CLAUDE.md](../CLAUDE.md)**, so it is not found out again.
- [ ] **A setting a style locks (`StyleLocks.declare`) cannot be changed while locked.** Tap the
  locked row on a device: nothing may open. A row with its own tap handler (`Preference.A0`) asks
  `StyleLocks.locked(key)` at the top of the handler, as the font's and the icon set's do; turning
  the row off alone does not stop that handler, which is how both shipped pressable. Then lift the
  lock and tap again: it must open.
- [ ] **It is tested in every released style** (Stock, Glass, and Expressive), light and dark, if it draws
  anything. A new thing drawn works in every style, dressed by each style that dresses what is
  around it, unless it is a feature of one style alone. See
  [Every change, in every style](styles.md#every-change-in-every-style).
- [ ] **A new font follows [fonts.md](fonts.md)**: its license and reserved name checked, its
  overhang measured, `normalize_fonts.py` run, its family added **at the end** of `IDS` and
  `Fonts.FAMILIES` (its number) and wherever it reads best in `ORDER` and `FontPicker` (where it
  is shown), and `test/check_fonts.py` passing.
- [ ] **A new icon set or replaced icon follows [icon-sets.md](icon-sets.md)**: its license file
  read, every concept covered, filled where Sync fills it.
- [ ] **If it changes what the Glass style draws, or how, [styles.md](styles.md) says so**: a new
  surface under *What a style has to cover*, a new trap under *Traps*. That guide is what the
  next style is built from.
- [ ] **If it adds a screen, a dialog, a sheet, or a menu, back has been tried on it as a
  gesture**, held and let go and completed, with *Swipe to dismiss* on and off. A dialog that
  listens for the back key is handed one as the gesture completes; a screen that handles back
  in `onKeyUp` is found by the predictive back patch. Neither has to be registered, but both have
  to be seen working.
- [ ] **A set of buttons a reader chooses is chosen in `ButtonsEditor`**, with a switch and a
  handle each, never as a numbered row per place. If the set replaces settings an older build
  reads, those go on being written from the new list, with a note of what was written, so a
  backup restores either way (see *Sets of buttons* in CLAUDE.md).
- [ ] **A resource patch reads the files it needs by name, never by listing a folder.** The
  patcher decodes resources as they are asked for, so `res/xml` holds only what some patch has
  already touched: listing it found 37 files and missed the screen being looked for.
- [ ] **If it adds a page to Sync's setup, its fields are made in `setup()`, not where they are
  declared**: Sync's constructor calls `setup()` before a subclass's initializers run.
- [ ] **Every list of three or more in text it shows has the Oxford comma.**
- [ ] **Everything it shows uses US spelling**: *color*, *behavior*, *gray*, *-ize*.
- [ ] **Commits are semantic.** A diagnostic goes on `chore:` or `build(Needs bump):` and is
  deleted before the release that would ship it.
- [ ] **Generated files are not edited by hand**: `CHANGELOG.md`, `patches-list.json`,
  `patches-bundle.json`, and the patch list in `README.md`.
