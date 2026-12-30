# Samsung Keyboard

`com.samsung.android.honeyboard`, `COMPATIBILITY_SAMSUNG_KEYBOARD`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

2026-11-13: new app, ported from bearinmindcat/morphe-patches (GPL-3.0) commit 5f79152
(v2.9.6), the ten Samsung Keyboard patches plus their dependency patches (system access,
Android 13 Java calls, language downloads, SPR icons, One UI member shims). Verified here on
5.9.40.75 (versionCode 594075300, APKMirror arm64-v8a nodpi build; signer CN=Samsung Cert,
O=Samsung Corporation, cert SHA-256 34df0e7a...900a42, accepted by the owner 2026-11-13):
every patch applies on the real matcher and SamsungKeyboardSmokeTest asserts the emitted
bytecode. Anchors are Android/Samsung framework calls (Settings, Context, sem* members,
SemCscFeature), the kept HoneyBoardService and ScpmReceiver classes, and log/error strings
the keyboard prints (e.g. "Tracker is not initialized, status : ", "getGifCp ",
"certification failed"), never R8 names. Runtime NOT_RUN. Risk: the extension's 47 stand-ins
for One UI classes and the sem* shims are version-specific (names and signatures this build
uses), so a newer keyboard can pass the patcher and still fail only at runtime on a non-One UI ROM.

2026-11-13: five feature patches added on 5.9.40.75 (Bigger clipboard history, Clipboard columns,
Swipe cursor control, One-handed keyboard, Restore key vibration). Anchors: the Clip entity
getters + ArrayList.get in the clipboard enforcer (cap = the int static it reads from another
class, set in that class's <clinit>), ClipboardViewModel.getColCount, the floating-feature keys
SEC_FLOATING_FEATURE_SIP_SUPPORT_CURSOR_CONTROL / ..._COMMON_CONFIG_ONEHAND_MODE_POLICY in one
<clinit> (first boolean store after each key forced true) and the "vib is off" gate (its flag
field's store in the same <clinit>). All FingerprintProbe OK-unique; SamsungKeyboardSmokeTest
asserts the emitted bytecode. Runtime NOT_RUN.

2026-11-13: two opt-in patches added on 5.9.40.75 (Toolbar item count, Autofill in any field).
Anchors: the toolbar cap is the public final ()I with a packed-switch and the literals 8/4/7,
cross-checked against the saved-toolbar loader ("loadUserSet" + "edit_toolbar": it holds a field
typed as the cap's class and calls the cap by name through an interface); every 7/8 constant in it
becomes the chosen count. The sibling ()I that also answers 8 is the page size of the hidden-items
grid (used as an index divisor with 4/8 columns), so it is left alone. Autofill: the
InlineSuggestionsResponse callback with the "Cursor is not at first position, skipping suggestions"
log; the CharSequence.length() result is zeroed before its if-lez. FingerprintProbe OK-unique.

2026-11-13: crash guard in "Enable non-One UI ROM support" (5.9.40.75): the sticker panel's "download more"
click (onClick(View) with the "samsungapps://CategoryList/0000005276" string, FingerprintProbe OK-unique) and any
other method building a samsungapps:// link get their try-less Context.startActivity moved to
SystemAccess.startActivitySafely (no Galaxy Store -> nothing opens instead of ActivityNotFoundException).

2026-11-14: Patch settings and the Swipe down to dismiss runtime switch added on 5.9.40.75. Anchors, all
FingerprintProbe OK-unique by kept class + name + descriptor: HoneyBoardSettingsFragment onCreateOptionsMenu /
onOptionsItemSelected ("Patch settings" overflow item), HoneyBoardLayout.onInterceptTouchEvent (swipe from the
strip: CandidateTableLayout / CandidateView / ... by class simple name) and HoneyBoardService.onCreate (service
fallback). The host's provider authority follows "Change package name" in either patch order. Swipe down to
dismiss is ON once the patch is selected (the patch is opt-in). SamsungKeyboardSmokeTest asserts the emitted
bytecode and the registry. Runtime NOT_RUN.

2026-11-14 (round 2, stage 1b): nine existing patches became Patch settings features on 5.9.40.75, keeping their
Manager names and defaults (the option now only sets which runtime choice starts on): Swipe cursor control,
One-handed keyboard, Restore key vibration (their forced flag stores in the features <clinit> go through a (Z)Z
value helper; restart), Autofill in any field (the CharSequence length goes through an (I)I helper), Always
incognito (row "Always use incognito mode", id samsungkeyboard.always_incognito; gate at index 0 of the incognito
check; there is no separate incognito toggle), No GIF tracking (gate at index 0 of the GIPHY pingback sender and
the Tenor register), Always use GIPHY and Show GIFs in every region (answers go through Gifs.giphyFirst /
noticeLanguage / gifRegion, which ask the switch; the CSC read is restart), and the three number patches as
choices of one switch per value (Bigger clipboard history 100/200/500/1000 via Choices.clipboardCap on the cap's
<clinit> store, restart; Clipboard columns 1-6 via Choices.clipboardColumns at the start of getColCount; Toolbar
item count 8-12 via Choices.toolbarItems on every int return of the cap, restart). The registry holds 24 features
(9 switches plus 15 choice entries; one more when the clipboard size option is not a preset). Accepted option
values stay as before: toolbar 8-12, clipboard columns 1-6, clipboard size any value >= 1 (a non-preset size gets
its own switch, id samsungkeyboard.clipboard_size_<n>, passed to Choices through the cap helper). "Normal"
(every switch of a choice off) is the keyboard's own value. The empty-list guard of the clipboard enforcer stays
ungated (it only avoids an IndexOutOfBounds).
Read-once flags and direct boot: the app is directBootAware, so a read-once flag whose class loads before the
first unlock (swipe cursor, one-handed, key vibration, GIF region, clipboard size) keeps its registered default
until the keyboard process restarts; the old always-on patches had no switch to ignore, so this is not a
regression. Re-patching: a choice the user saved on the Patch settings screen wins over a different Manager
option. Not converted, build time only: Disable telemetry, Stop remote updates, Remove internet permission,
Change package name, Change app name, Enable non-One UI ROM support.
SamsungKeyboardSmokeTest asserts every gate, helper and the registry. Runtime NOT_RUN.

2026-11-14 rule 12 (patcher 2.0.0 and 2.3.0 alike): Change app name decodes res/values/strings.xml, and the
patcher's decoder writes its 48 format="float" items (the *_fraction, dead_zone_*, grip_zone* values) back as
plain strings. Harmless: the keyboard reads all 48 with getString + parseFloat (or appends them as text), and
the text equals what stock getString returned.

2026-11-24 (owner delegated, audit): "Stop remote updates" (drops Samsung policy/blocklist pushes) and "Always use
GIPHY" (changes where typed GIF searches go) are now opt-in (default = false): they change behaviour, not only
privacy, and no runtime evidence exists. Non-One UI support, Change package name, Change app name and Disable
telemetry stay on. Runtime NOT_RUN.

2026-11-25 (GitHub #176): Change package name now carries, on its own, the fixes the renamed keyboard needs on any
ROM (shared patch renamedPackageFixesPatch, also a dependency of the non-One UI patch, so that one is unchanged):
the clipboard caller allow-list and the two provider Samsung-signer checks (found by their log strings), the
dialogs' window type and flags (Window.setType/setFlags through OneUi), the onCreate keyboardCreated hook and the
Resources.getIdentifier stock-package retry. Verified on 5.9.40.75 by the smoke test (rename alone, non-One UI
off; stock APK asserted to lack them) and a CLI patch without -f. Runtime NOT_RUN.

2026-11-30 (GitHub #199, empty clipboard on One UI 7): on a Galaxy phone the real semclipboard service exists, so
Services never created LocalClipboard and nothing fed the renamed keyboard's clipboard history (static analysis:
the keyboard's SemClipboardManager listener is empty, copies arrive only through inserts into its
RichcontentProvider, and Samsung's service fills the stock authority). The feed and the two self checks moved to
the extension's ClipboardHistory (plain Object subclass, so nothing loads the system's SemClipboardManager through
LocalClipboard on One UI); OneUi.keyboardCreated starts it under a non-stock package, LocalClipboard still starts
it off One UI (one feed per process). Smoke test asserts both calls. Translation (only English) comes from
com.samsung.android.intellivoiceservice, most likely refused to a re-signed app: not changed. Runtime NOT_RUN (no
One UI device).

2026-12-20: 17 patches added on 5.9.50.48 (595048400), each a Patch settings switch unless noted; smoke tests
(SamsungKeyboardHide/Look/ExtrasSmokeTest) and FingerprintProbe (22/22 OK-unique) PASS:
  - Hide group: Hide Galaxy AI (SEC_FLOATING_FEATURE_COMMON_DISABLE_NATIVE_AI reads, the "Galaxy Ai restriction is
    null" policy check, AI settings rows and toolbar buttons), Hide Translate and Hide Samsung Pass (toolbar
    registration "addBee : "), Hide store links ("getStoreName failed" sticker "+" test, CONTACT_US row), Hide
    Bitmoji (CscFeature_Sip_DisableToolbarAppList reads; 5.9.50.48 has no mojitok list check), Hide predictive
    text download prompt (NEED_TO_DOWNLOAD_SELECTED_LANGUAGES reads, non-Galaxy only), Hide tips (SmartTipLayout
    pop-up), Hide new badges (build-time layouts) and No contacts access (build-time, READ_CONTACTS removed).
    Settings rows go through the split row visibility checks (strings landscape_view_type/split_keyboard_land).
  - Look group: Frosted glass (HoneyBoardService onCreate/onComputeInsets), Faster backspace ("getRepeatInterval
    Time : "), Bigger size range (NORMAL/FLOATING/ONEHAND_HEIGHT tables, named tables only), Faster suggestion
    animations (SEC_FLOATING_FEATURE_SIP_CONFIG_CANDIDATE_DURATION_TYPE), Voice input without navigation bar
    button (honey_voice_guide_dialog_title guide check), and build-time Pure black theme (3 dark colours) and Key
    vibration length (settings_key_tap_feedback slider, custom_vibrate_duration_setting).
  - Keyboard Lab (off by default): the build-type flag reads in KeyboardDeveloperOptions.onCreate, its 7 test
    pages and the About pages' tap listener answer true while the switch is on, and the listener's
    use_developer_options read answers false so six taps reopen the Lab every time (stock ignores taps once
    unlocked and the main settings row stayed hidden on the emulator); the Galaxy apps QA server item is hidden.
    Not built: split keyboard on phones (device-class flag inside the mode logic), minimized SIP (flag
    never read), direct writing (needs an S Pen), emoji shortcut (hardware keyboard only, parked).
  CLI 2.7.0 without -f applied all 17 with Patch settings, non-One UI support and Change package name; the full
  comparison changed exactly the intended methods and resources (re-applied after the Lab re-entry step: the
  listener gains only the helper call). Runtime on morphe-test (x86_64, host GPU, renamed package): typing,
  Patch settings, Key vibration length (value saved), READ_CONTACTS gone, Keyboard Lab unlock, re-entry and
  switch-off, Pure black (0,0,0 vs 1,1,2 in a same-bundle control) and Hide Translate (button gone vs shown) PASS;
  Hide Samsung Pass / Galaxy AI not demonstrable (no such buttons off One UI); Frosted glass not shown on a plain
  background; Bigger size range NOT_RUN (the resize keyboard does not appear on the emulator). Not observed: Hide
  Bitmoji, tips, store links and the predictive prompt (need One UI apps, tips or Galaxy Store state), Faster
  backspace / suggestion animations (timing) and Voice input (no navigation bar keyboard button here).
  On by default: Hide predictive text download prompt and Hide new badges; the rest are opt-in.

2026-12-20: Bigger emoji history (the recent emoji store's cap of 40 goes through a Patch settings choice of
  80/120/200, default 120; 40 while none is chosen) and opt-in Hide space bar label (the space key's main label
  answers INVISIBLE while the switch is on). Smoke tests, the real probe, CLI without -f and the method
  comparisons pass. Runtime on morphe-test: with 40 seeded emojis, two new ones gave a saved list of 42 with the
  default size and 40 (oldest dropped) with the choice off. Hide space bar label not observed: with one language
  the stock space bar is already blank and language packs cannot be downloaded on the emulator; the label view's
  binding (KeyLabelViewBindingImpl -> getBindableVisible) calls getVisible() virtually, so the gate is reached.
  Known limit: choosing a smaller size later does not shrink a longer list (stock drops one entry per new emoji).

2026-12-22: SemStatusBarManager calls (toolbar panels) go through SystemAccess: a Galaxy phone refuses them to a
  re-signed keyboard and nothing caught that, so it crashed. Key sound and vibration switches: Android refuses
  the system setting to an ordinary app and the keyboard ignored it, so KeptSettings keeps the value. Toolbar item
  count and Key vibration length are anchored on log strings instead of R8 names. The icon conversion decodes all
  drawables in one request.

## Until 25 December 2026, from inside the entry

2026-12-10: updated to 5.9.50.48 (595048400; APKMirror arm64-v8a single APK, same signer,
  sha256 5e08de32...9814). Five anchors moved: the toolbar cap split into the bl.c.i() /
  uk.g.i() delegates (the loader clamps via Math.min), the inline-suggestions callback became
  nj0.i.i(Context, List), the sticker store link moved to CurationContentLayout.K (a duplicate
  in a31.l.c is also guarded), and the Tenor register code was removed, so "No GIF tracking"
  now covers GIPHY only. FingerprintProbe 17/17 OK-unique; SamsungKeyboardSmokeTest 1/0;
  CLI 2.1.1 without -f applied 19/19; independent bytecode verification PASS; runtime NOT_RUN.

## Newer notes

2026-12-25 (5.9.50.48): Always use GIPHY has nothing to change in this version, which only asks GIPHY. It writes a log line
and registers no switch.

2026-12-25 (5.9.50.48): Always use GIPHY REMOVED, with its extension code and switch: nothing to change in this version. The smoke test
fails when a choice of GIF providers comes back ("getGifCp "); the old patch is in the Git history before this date.

2026-12-25 (5.9.50.48, #281): Text editing buttons got thinner icons, names, and a page to order and hide the buttons.
  - Icons: Samsung's outline toolbar icons (ic_toolbar_clipboard, _translate, _resize) are 22 x 22 vectors at 22 dp with
    1.5 wide lines, round ends and 1.2 for details, tinted with rp_toolbar_enable_icon_color_light/dark. EditGlyph uses the
    same numbers (before: 1.8 on a 24 grid, about 1.65 dp, with square corners). The text_edit_panel_text_light/dark colours
    it already used have the same values (252528, FAFAFF). Select all is now a dashed frame around a box; it was a page with
    lines. Only the icons that show text (Select, Paste) are mirrored in a right-to-left language.
  - The icon of the toolbar item itself is still the app's textinput_qwerty_ic_select_all, a filled icon between outlined
    ones. No fitting outline icon was found in the app by name; our own one needs a resource patch or the item builder's
    constructor with an android.graphics.drawable.Icon.
  - Names: View.setTooltipText, which the app itself uses on the category tabs of its panels, with the app's own
    translated texts. Holding a button shows the name and does not run it. The two arrows act on touch and repeat while
    held, so they have no name on a long press (a mouse or S Pen hovering over them shows it). Start and end used to act on
    touch too; they now act on release like the others, so holding them can show the name.
  - Order: no order list exists in Patch settings, so this is a page row with its own preferences. The settings screen and the
    keyboard run in the same process (only the writing toolkit has its own). Close can be moved, not hidden.
  - Frosted glass: the switch now says that power saving and Reduce transparency and blur turn the blur off. Not bypassed: it is
    an accessibility choice, and Android itself then reports no blur (isCrossWindowBlurEnabled).
  - Not checked: how the names and the new icons look on a device, and any of it on One UI.

2026-12-26 (5.9.50.48, seen on the emulator): "Text editing buttons" opens a row of nine named buttons; select all, copy, paste,
start, end, left and right each do their thing, a long press shows the name, and an own order with a button hidden is what the
row shows. "Select" and Reset were not tried.

2026-12-26 (5.9.50.48): undo and redo buttons, Paste as plain text, Hide clipboard previews, Delete unpinned clips and Own
swipe gestures, all opt-in with their switches off. Anchors read with dexindex on 5e08de32...9814. Unit and smoke tests,
CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. On the emulator the keyboard opens and
closes with no choice made, and undo, redo, hidden previews (cards and strip), own swipes and clip expiry work. Not shown
there: picture cards, the difference of Paste as plain text (both need Samsung's clipboard) and swipe typing (language
data comes from Galaxy Store only).
  - Undo and Redo: two more buttons of the text editing row, hidden until ticked, also for a new user (without a saved order
    the two cannot be told apart). They call the keyboard's gesture executor ("GestureAction execute: ") with UNDO / REDO,
    which sends Ctrl+Z / Ctrl+Y. The keyboard itself does nothing while a word is still being composed (its spelling text is
    not empty) and in one input mode; an app without undo ignores the keys.
  - Paste as plain text: only the card for formatted clips can paste formatting; plain text cards always commit text. The
    card's `if-eqz` on its second value now sees 0, the way the keyboard takes outside the main text field. A clip that is
    only a picture keeps the stock way; of a clip with text and a picture only the text is pasted.
  - Hide clipboard previews: three places set a card's text and three load its picture (the card classes of plain text,
    formatted text and image; the one for a list of files shows neither). The text register also feeds the content
    description, so TalkBack gets the same words. The copy time with seconds tells cards apart. The suggestion strip does
    show copied text and pictures: SmartCandidateViewModel.getTextCandidate (label and content description) and
    getImageCandidateUri (null is handled by the image binding). The card's own expand button and the strip's "divide text"
    icon still show the text, on the user's tap. Stock writes the strip's text to its own verbose log; not changed.
  - Delete unpinned clips: at HoneyBoardService.onWindowShown behind its restore check, at most once a minute, on its own thread, through the
    keyboard's RichcontentProvider: query of `clipboard` (columns id, time_stamp, locked), delete with ?clip_id=N, which
    also removes the clip's folder with pictures. Pinning or copying again renews time_stamp. Stock has a count cap only.
    If the phone's clock was wrong when a clip was copied, its age is wrong too; a time in the future is never deleted.
  - Own swipe gestures: the list goes through the method that logs "createGestureDetectInfoList by custom gesture". Stock
    fills it from Samsung's Keys Cafe plug-in or, only while swipe typing is off, with two-finger left/right = undo/redo.
    A Keys Cafe list always wins; after Keys Cafe disconnects the keyboard has no gestures until it restarts (stock). The
    keyboard remembers a given list in a static flag, so the helper answers "not given" for ours and it is made again each
    time the view is built. One finger is left out (stock ignores it while swipe typing is on), and so are HEADER_TOGGLE
    (it can leave the toolbar hidden once the gesture is gone), voice, translation and writing assist (not on every phone).

**2026-12-26.** Rows renamed and moved (ids and Manager names unchanged): Hide tips and the predictive text prompt to Pop-ups and
banners; One-handed keyboard and Hide space bar label to Appearance; list "Hide buttons and links". Frosted glass sets plain
backgrounds to opacity 0, so the text editing row fell back to the phone's light or dark mode; it now takes the remembered colour from
Glass.ownColor. More pinned clips x Clipboard history size: a history made smaller than the pins keeps only the last copy (open).
Smoke tests PASS, runtime NOT_RUN.

2026-12-27 (5.9.50.48): Change case, Clipboard filters, Paste several clips, and the pin limit remark. Anchors read with dexindex on
5e08de32...9814. Emulator, clone build: the case button goes round and does nothing without a selection; All, Phone, Websites and Emails sort
right; two ticked clips are pasted in tick order, one per line; with all three off it looks like stock. After a reboot the keyboard works on the
password screen, and the filters are there after the unlock (Samsung ends the process itself then). Pictures filter not tried.
  - Change case: one more button of the text editing row, hidden until ticked. TextCase (Java) picks the next form; the text is
    written with commitText and selected again from getSurroundingText's offset, or the extracted text's. An app that tells neither
    keeps the new text without a selection; one that gives only a part of a long selection is left alone. Formatting inside the
    selection is lost. The rules of the letters follow the keyboard's language: HoneyBoardService.boardConfig$delegate (made public)
    -> the settings class's only Language getter (its Kotlin property "currentLang") -> Language.getLanguageCode. xg/a.b() is no
    source for it, it only returns the phone's locale.
  - Not a swipe action: the executor only knows the values of Samsung's OreoShakeAction, so ours would have to take over an
    unrelated one (HEADER_TOGGLE) and hook the executor as well.
  - Volume keys select text while the row's Select is on. The row's Paste writes a formatted copy as text while "Paste as plain text"
    is on; a copy without formatting, a picture or a file is still pasted by the app. The context menu action pasteAsPlainText was
    not used, because an app without it does nothing and does not say so.
  - Clipboard filters: ClipboardViewModel.getCategoryLayoutVisibility asks one flag (features class, 11 callers, all in the
    clipboard). True also means Samsung's sorter (ClipEntity.setExtraStr3 from its AI writer) and a history of 200; both places get
    Samsung's own answer back. The clip class reads its kinds from the sorter's note (bits 2 address, 4 phone, 8 website, 16 email,
    32 picture); our rules set them from the clip's text (first 2000 characters), so older clips are sorted too. The once-only
    database pass reads the field itself and stays off. A list of files is only under All. Numbers of 7 to 15 digits count as phone
    numbers unless they look like a date, an amount or a network address, so an order number can be among them.
  - Paste several clips: a button in the frame around the clipboard's bar, left of the number of ticked items, updated from the
    bar's two methods ("this selection is not exist: " and the "%d" counter). It commits through the same callback as a tap, then
    ends the selection like the pin buttons (mode 0, ticks off, refresh). Hardware keys do not reach the button.
  - Pinned clips x history size: the clean-up now compares with max(size, pinned + 20), so a history made smaller than the pins keeps
    20 other copies (was: only the last one).
