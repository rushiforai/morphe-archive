# Zalo 26.12.02 ARM64 (261202903) — source-only checkpoint

Pinned stock base SHA-256: `2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444`.

- Historical catalog: 85 named selections for 26.12.01.
- Source candidate: 36 named selections explicitly declare the experimental
  ARM64 target; the remaining 49 do not declare it. The `dev.71` catalog
  snapshot on which this work is based contains 13 experimental selections.
- `python engineering/zalo-901-preview/catalog.py --check` now cross-checks
  actual Kotlin target declarations against the preview allowlist and walks
  the preview dependency graph. This does not execute Morphe or validate APK
  output. Source-only scope: no build, MPP export, release, or device install.

Both Glass selections are present in the source preview. The search change
preserves native contact-tab controls; no typed contact-result recovery has
been demonstrated. Do not widen compatibility based on metadata or port code
that bypasses signing, cryptographic protections or access controls.

## Video Call Speaker Volume Fix

The two `40010` literals appear as `#00009c4a` in `dexdump`. The stock
static no-argument upgrade routine in `classes6.dex` (`0x1bed4c`) checks
EARPIECE at `0x1bedb2`, invokes the helper with SPEAKER at `0x1bedce` and
converts the integer at `0x1bede6`; the other occurrence belongs to the
in-call button path. The route readers/setter are in `classes3.dex`
(`0x24d73c`, `0x24d7c0`, `0x24d9c4`); connect is in `classes7.dex` at
`0x029d38` and teardown in `classes3.dex` at `0x6c7484`. The Kotlin patch
resolves structure, not those addresses or obfuscated names.

The opt-in workaround retries only when the current handle still matches
the trigger and speaker is still selected. On-device acceptance covers call
replacement/end, switching to earpiece, wired/Bluetooth, voice-only,
video upgrade and stock routing without the patch. Handle matching is a
guard, not proof of native peer lifetime. The separate wristwatch routing
selection is unchanged. Added a pinned-input hook-readback fixture; it was
not executed in this source-only batch.

## Non-Root Fast Push Accelerator & Keep-Alive

Targeted scan across all seven stock DEX files found one match for each
hook. In `classes.dex`, FCM receiver `0x37a894` takes `RemoteMessage`,
reconnect scheduler `0x186680` takes `Context,int` and passes the delay into
`Calendar.add` with field 14 (milliseconds), and the reconnect checker
`0x186528` is on the same socket class with one static singleton field.
`MainApplication.attachBaseContext` begins at `0x16d4dc` with the superclass
call. The manifest declares Zalo's FCM service for `MESSAGING_EVENT`.

Keep the original feature and separate, off-by-default Keep-Alive settings;
the injected service remains non-exported. The source candidate uses the
existing structural fingerprints and no longer depends on the signing
intervention. A pinned-input fixture covers the three inserted calls,
resolved socket bindings and service declaration; it has not run.
Device acceptance still needs repeated FCM, offline/online reconnect,
service start/stop and omitted-patch control cases. No delivery-latency
improvement has been measured. The old `x8s.b` warning already has a
configuration-locale fallback; it does not establish a Fast Push crash.

## Custom & Per-Contact Notification Ringtones

On the pinned stock base, the notification compat constructor
(`classes2.dex` `0x5ba3c8`) takes the parent of the notification model and
calls the platform builder factory at code-unit offset `0x2b`. In
`classes3.dex` the model writes `EXTRA_KEY_TYPE` and `EXTRA_KEY_SUB_TYPE`
from distinct fields (`0x59b968`, code-unit offsets `0x26` and `0x2d`).
The getter at `0x59b2f8` reads the type, while `0x59b2e0` reads the subtype.
This invalidates the old frequency heuristic for the conversation ID.
The binding now resolves both getters structurally, applies per-contact
sound only for direct/group message types, and does not unmute a silent
stock channel. Added unrun regression tests for those rules.

The global ringtone data source (`classes5.dex` `0x4c6db4`), one-shot
data source (`classes4.dex` `0x441090`), and channel factory
(`classes2.dex` `0x2330fc`) were observed. Chat Info presenter and click
anchors are in `classes5.dex` at `0x6d7130` and `0x29c10c`; the v2 row mapper
is at `0x24883c` and list append at `0x234b68` (code-unit offset `0x4c2`).
The existing native menu still returns the row list into the same register
shape (`0x6c62cc`); the click routine reads the thread ID at `0x6c6934`.
The menu item moved to a new class with a matching constructor and `NORMAL`
enum (`classes4.dex`, `0x4b0430`). The Kotlin hook now derives the ID
getter, row/item fields and constructor types instead of relying on
names from the old APK. The pinned 26.12.01 stock input has the equivalent
menu/model contracts with its own names. Removed the signing dependency
from this feature's path without changing signing code.

Added a pinned-input fixture for the menu and ringtone binding. Static
source and APK observations do not establish successful Morphe application
or actual playback; fixtures are unrun. On a device, test global tones, two
distinct contact tones, silence, locked chats, calls, and both menu entries.

## Shared Wave V lifecycle — selection isolation

The existing lifecycle sweep is shared by nine components. Previously it
could enable an omitted component from a restored preference; the unfriend /
leave guard could even run by default when a sibling alone was selected.
Each patch now bakes its own applied flag and each runtime predicate
requires that flag as well as its preference. The relationship guard is
opt-in in the UI and runtime. The unrun Robolectric fixture covers restored
preferences without selected components. This is source preparation for
all parent suites using the shared sweep, not an additional preview target.

On stock 261202903, the action strings `str_contact_menu_unfriend` and
`context_menu_item_leave_group` exist in Vietnamese and English. This
does not establish that the old Activity text sweep reaches the native
popover and all Chat Info variants, or preserves native touch handling.
Keep the unfriend/leave selection off the preview allowlist until those
paths are resolved and a confirmation cannot act on a recycled row.

## Adaptive Launcher Icon Studio

The pinned stock manifest has one MAIN/LAUNCHER category on `SplashActivity`,
which targets `ZaloLauncherActivity` and carries `android.app.shortcuts`.
The application has both icon attributes. The stock resource table contains
the original and round icons, one `splash_window_background` XML, the
compat `ThemeDefault.Splash` icon, and the v31 platform splash styles.

The DEX scan found the badge suffix write at `classes.dex` `0x2e6c10`
(register 11) and the shortcut alias constructor at `classes5.dex`
`0x91322c` (alias in register 2). The notification template/builder
(`classes2.dex` `0x31501c`) has one Notification field and five registers;
its compat constructor (`0x5ba3c8`) reads the same builder's int color
immediately before `setColor`. Kept the existing structural selectors
and removed the signing dependency without changing signing code.

The fixture checks a sole enabled original alias, preset aliases, label
inheritance and stock launcher-category removal. It has not run. Device
acceptance includes switching back to the original icon, pinned shortcut,
badge, cold splash, user-provided assets and omitted-patch behavior.

## Chat history export and Entity Studio — partial port

The new base has candidate store entry points in `classes.dex`: single
message resolver `0x2cec38`, default store getter `0x18a27c`, and bounded
list reader `0x2cf778`. In `classes3.dex` the text send path `0x2b5f30`
stores its text into the builder at code-unit offset `0x7c`, and builder
`0x278d00` forwards that field to the message. This confirms the text
binding but not the sender, timestamp, cached media, or visibility of
every returned record. The list reader has a persistent fallback as well
as an in-memory path; successful matching alone does not prove its records
are equivalent to what the host currently shows. Do not enable either
selection for 261202903 yet.

Both explicit export actions and Entity Studio now bind authorization to
the account that opened the prompt. Recheck the same account before reads
and again before publishing a result or writing a file. Keep old lock
checks for non-authorized requests; do not transfer an authenticated
result to a replacement Activity. These checks detect a changed account
at guarded points, not an atomic account-switch barrier. No host data or
lock state was changed. Unit test for null, switched and matching account
identities added but not run under the source-only constraint.

## Inbox Privacy Declutter & Compact Layout

On the pinned preview DEX, `NormalMsgModuleView` has a single multi-branch
preview binder (`classes5.dex` `0x7338d0`) and one separate title binder
(`0x733d84`). The unread binder (`0x734160`) uses one visibility setter;
normal and common highlight predicates (`0x731d14`, `0x7362d8`) have a
free local at entry. The compact row constructor (`0x736374`) still uses
8.5 dp and the same structural field/setter pattern. The long-press
menu binding was already checked for the ringtone suite.

The Media and Business branches share the 16-register producer in
`classes.dex` at `0x2cd568`. Their guard sites are separate; the Media
counter call and Business cached-row lookup use the intact final parameter.
The runtime refresh previously called legacy names. Now the suite binds
the `REBUILD_TAB_MSG_ITEM` scheduler (`0x1a58b4`) and public static companion
forwarder (`0x1a5890`) on the box producer's owner. The old pinned base
has the corresponding producer/scheduler/forwarder shape as well.
Removed the signing dependency without changing protections.

Added an unrun fixture for row hook order, both box guards, and the bound
refresh owner. Device acceptance includes row recycling, restoring each
toggle, and exercising both boxes independently; it has not run.

## Inbox Filter Chips & Work Labels — partial static audit

The local DEX reader found one public final `ArrayList -> List` method with
`LatestMention`, `ArrayList.add` and literal 45: `classes.dex` `0x2cbf0c`.
It has three object returns. At code-unit offset `0x209` the producer
constructs the common inbox row type with the integer discriminator 45 for
an empty-state row. A cast to that common type is therefore insufficient to
identify real conversations. The mention path at `0x145` explicitly tests
the conversation subclass before reading conversation-specific data.

The subclass constructor is in `classes3.dex` at `0x298650`; it stores the
`Conversation` parameter. The ID getter at `0x2985d8` directly reads that
object's string ID, and the time getters at `0x298610` and `0x298630` both
forward to the same `Conversation` long getter. The boolean getter at
`0x2984a8` delegates to a keyed store, so its name alone does not establish
that it is the unread predicate. The current `InboxFilter` also names the
old row class and guesses timestamp fields. Do not carry those assumptions
into the preview target, or classify an empty-state row as a conversation.

At this audit point, both selections remained off the preview allowlist.
Local filters still need checked metadata and acceptance for system rows,
personal/group/OA and unread/pinned/stranger cases. The work-label
configuration override is separate from local chips and tags and is not
part of the preview. No new selection was enabled by this audit.

### Row identity preparation

Added source binding for the `instance-of` conversation subclass, its
constructor's public model field, and the direct string ID getter. The
legacy fallback is unchanged when a unique structural binding cannot be
found. Filtering retains unknown rows and live native placeholders, and
does not reorder a result containing an unclassified row. A structurally
bound nonlegacy row uses stock order and has no unread/pin/stranger
classification; only group-ID and explicit tag matching are eligible with
that partial identity. The source does not force the Work Labels flags.

Acceptance: with chips off, the independent chips filter leaves the stock
list and order alone. With groups or a tag selected, retain stock system
rows and filter only identified conversations. For a missing or ambiguous
binding or missing row ID, do not discard unknown rows. Verify on both
pinned APK inputs before enabling preview. The written unit case checks
the classification guard; it has not run under the source-only scope.

## Conversation Notification Groups and Quiet Hours

Moved the two existing opt-in controls into notification settings when
selected independently. Their preferences and hour boundaries are unchanged.
They use the existing notification dispatcher and bound subtype getter
audited for Recents Shield and Per-Contact Ringtones, after the stock account
gate. No Hidden Lab or signing intervention is needed. If also selected
with Hidden Lab, the two controls are shown only once.

Grouping preserves existing groups, skips missing model/account, hidden or
locked conversations, and checks that the active account has not changed
before and after rebuilding. It skips full redaction so a conversation key
is not added to a fully redacted notification. This is not an atomic
account-switch guarantee. Scheduled privacy retains the existing exemptions
for active calls, alarms and foreground services.

Acceptance: try two visible chats and an existing native group; switch
accounts while notifications are pending; check a hidden chat, a locked
chat, an incoming call and a notification missing its model. Set a window
straddling midnight and check start/end boundaries; disable each control
separately. The new type predicate unit case and existing patcher fixtures
were not run in the source-only batch.

## Typed search profile reader — partial fix

The search filter previously required a wrapper containing a `ContactProfile`
reference; a result supplied directly as `ContactProfile` was treated as
unreadable and discarded with the hidden-chat shield active. The source now
reads an exact profile object using the same patch-bound ID and name fields
as wrapped results, and applies the same lock check. Static and non-string
fields are rejected. Unrecognized rows and wrappers with conflicting
profiles remain excluded while the shield is on. The host list is not
modified, and disabling the filters preserves the stock result list.

The existing DEX evidence identifies the typed contact model constructors,
but does not establish which row shapes the failing query returned. Added
unrun unit cases for mixed direct/wrapped rows, rejection of locked rows,
and static or wrong-type fields. Reproduce on stock and with the filter on
and off before calling the reported missing-contacts bug fixed. Neither
search-related suite gained a new compatibility target in this change.

## EXIF Scrubber, CCCD Mosaic & Local .kxv Vault

Read-only scan of both pinned stock bases (SHA-256 checked) found one
static builder with the eight expected parameters and original/HD enum
fields on each input. In `classes5.dex` the preview code item is
`0x5740e0` and the stable one is `0x5991d8`. Both use 24 registers with
nine incoming words. The source image string in `v17` supplies the suffix
lookup at code-unit `0x2b` and is copied into `v8` on the branch paths
(`0x66`, `0x83`, `0x87`), reaching the upload descriptor constructor at
`0xc1`. The extension rewrites only that parameter, without a scratch
register or modifications to the quality-selection branches.

The EXIF selection now exposes both existing local studios without
requiring the separate app-lock selection. Vault access still requires its
own PIN; encryption and unlocking code were not modified. No primary
item count is shown on the tile before unlock. No signing intervention is
required by this source target.

Acceptance: send a JPEG with test GPS/camera metadata, orientation and
capture time through normal and original/HD paths. Verify that the source
file is unchanged, the optional capture-time switch only retains the date,
and EXIF-off sends the original. Unsupported files and failures keep
the existing best-effort fallback; the patch does not guarantee metadata
removal in those cases. Test Mosaic/CCCD on a synthetic image and verify
that an incorrect or decoy PIN cannot open the primary vault. No device,
Morphe or Java fixture was run for this source preview.

## Pro Camera & 1080p Video Capture

The camera JSON hook now distinguishes the static parameter from the
instance receiver and verifies the destination register width before
writing the returned string. This does not change the camera mode or JSON
policy. The video configuration helper now validates all target fields
needed for the selected mode before its first write; an absent or
incompatible preset no longer leaves resolution, bitrate and frame rate
partially overwritten. Added a regression case for a missing preset.

Read-only DEX inspection found the same JPEG value flow on both pinned
inputs: `classes2.dex` code item `0x20ac48` (preview), `0x20cfac` (stable).
At instruction offsets `0xc7`–`0xcc`, `Number.intValue` is followed by a
result in register 14, narrowed and boxed in that register; the boxed
value reaches the `JPEG_QUALITY` option. The static photo JSON parser
is in `classes.dex` at `0x183074` (preview) / `0x182260` (stable). The
preview parser reads the chat, feed and story sections and top-level
`jpegQuality`.

In `classes.dex` the video JSON parser is at `0x372808` / `0x372394`;
it stores resolution, bitrate, bitrateBlend, frameRate, profile and
preset in distinct instance fields before calling the stock clamp.
The clamp symbol changed between versions. The hook now finds the
unique clamp call and derives the fields from their JSON keys, argument
registers, returned values and stores. The no-argument float resolution
getter and six-string constructor retain their anchors. In `classes4.dex`
the encoder at `0x8537f8` / `0x84bc20` retains the max-size string and
bitrate, preset and max-size native setter calls. No signing change is
required. The selection target is experimental and source-only.

On device, check all options off, JPEG High/Pro, normal video vs. video
quality override, and a separate Skip Re-Encode test on supported
hardware. No output resolution, frame rate, timing or device behavior
was measured, and the written regression cases were not run.

## Wall and comment photo picker — source preparation

The old picker used global per-surface "latest" host references when an
external picker result arrived after opening another composer. It now
binds the request to the original activity, live anchor, binding and
signed-in account. A recreated picker fragment has no valid request and
discards the result. Recheck the same destination after asynchronous copy
and remove newly copied files if that destination is gone. No URI
authority, read-grant or file validation rules were relaxed.

This does not prove delivery into a still-attached composer whose target
changes without rebinding. Test normal selection, cancel, detaching or
recycling the composer, activity recreation, changing account and turning
the switch off during import. The source test covers the binding/account
predicate only and was not run. The bundled original-photo selection also
forces separate subscription/configuration predicates; that override
is not part of this port. Neither that selection nor Metered Network
Photo Rules was enabled on 261202903.

## Video Call Beauty — Camera1 mirror preparation

The existing mirror path treated unknown facing as front and retained
facing after camera teardown. The source now defaults to stock matrices.
It installs facing tracking only when Camera1 start and stop sites and
the camera-info field can be resolved together. It records the owner
after the preview-start invocation; stopping an old session cannot
clear its replacement's state. If no binding is installed the studio
does not show a mirror switch. This does not establish Camera2 or
concurrent-capture routing.

The unit case for unknown facing, current teardown and stale teardown
was authored but not run. Test front/rear switching, restarting calls,
missing bindings, and both hardware and software encoder paths on the
actual APK. This change does not alter native rollout flags or mark the
Beauty/Rotation/Volume/HUD suite compatible with 261202903.

## Conversation long-press — stale custom item guard

Custom rows are tracked by item object, contributor, menu generation,
conversation row and signed-in account. A stale custom action is consumed
without dispatch; native items are left in the original handler. Clearing
the pending item before the callback prevents re-entrancy. Tracking holds
weak view/model references and stops adding custom rows when the bounded
table is full.

Added unrun cases for re-entry, recycled row with the same ID, account
switch, and native pass-through. Validate that the stock menu adapter
delivers the same item object back to the click handler on both APKs;
this source change does not establish that runtime contract. No native
read/pin/mute/hide/delete behavior was changed. Bulk selection and mute
on joining a new group are not implemented by this guard.

## Group mute policy — account safety preparation

The existing @All rule no longer reads or writes a shared anonymous
preference bucket when the account is not hydrated. Its legacy settings
row captures the account that created it and rejects changes on account
switch; the newer right-menu callback still receives only the group ID
and needs an independent origin binding. The runtime override now respects
master pause and checks the account again before suppressing an alert.

This is not new-group auto-mute. The existing pipeline acts on a group
that is already muted; it is not evidence of a membership transition.
Do not infer membership from a newly delivered notification or an inbox
row after initial sync. A separate verified event identifying the active
user, group and successful new join is required before changing any mute
state. Added unrun tests for account scoping and override precedence.

On 261202903, the stock `JoinGroupSuccess` event can be emitted both for
an immediate join and for a pending approval. In `classes5.dex`, the
producer at `0x3d0900` reads `isPendingList` and stores membership state
before emitting the event. In `classes3.dex`, the consumer at `0x339fd0`
branches on that state before opening the chat. Neither branch proves the
account was not already a member. No auto-mute hook was added.

## Inbox row tag badges — independent of filter tabs

For issue #404, the row badge toggle stays visible whenever the tag feature
is included. Disabling the filter bar or tag-management toggle leaves the
row badge preference alone. The row renderer uses only the badge preference,
applied flag and master pause, keeps the existing biometric-redaction branch,
and resolves displayed assignments from an identified account. It checks the
account again before decorating the preview.

This is a shared source fix. The full Glass Inbox Filter Chips, Tags & Work
Labels selection is still not declared for 261202903. No build, patched
output or device run was performed. QA must test both toggles independently,
account changes, locked and untagged chats, and recycled inbox rows.

## Voice notes and message menu — source preparation

On the pinned preview base, the normal message menu builder is in
`classes5.dex` at `0x6c77b4`; its two object returns are outside try
ranges, and the native menu item has the `(int, String, int)` constructor.
The old combined tap fingerprint did not match. The preview callback
(`classes4.dex` at `0x394278`, code units `0x1c`–`0x29`) reads the item ID,
current message and label, calls the separate dispatcher (`classes5.dex`
at `0x6ca440`), then applies the native keep-open or dismiss decision. The
source adds a structurally matched dispatcher entry hook, outside the
stock try ranges. It uses the actual receiver, item ID and message
parameters; unconsumed actions resume at the original first instruction.
The old inline callback route remains first choice on stable.

Stock playback prepare and start candidates are in `classes5.dex` at
`0x51627c` and `0x516608`. On preview, the two MediaRecorder configuration
consumers and the metadata JSON builder are in `classes3.dex` at
`0x499d28`, `0x3ecf64`, and `0x2bc280`. Checked the same shape on stock
26.12.01 at `classes4.dex` `0x4b9a88`, `0x3c841c`, and `classes3.dex`
`0x28c834`: each relevant result register goes directly to the expected
MediaRecorder setter or integer JSON put. The patch now enforces that
relationship before inserting an override. This is not a live PCM path.

Voice tool and DSP suites remain off the preview allowlist: the shared
runtime still uses legacy field fallbacks to identify the chat and message
type. Prove those identities and the selected local file before enabling
edit, save or transcription. Verify native reply/copy/delete, a replaced
message/menu, normal and non-voice playback, switch-off, and both recorder
modes. No Gradle, Morphe or device test was run.

On preview, `classes3.dex` at `0x281fe8` has a concrete `getType()` that
returns the message's integer field; the menu session has one field of
the native `Conversation` type. The message-local path getter at
`0x2827f0` is called by the stock forwarding path at `0x28df4c`.
It has multiple media-dependent branches, so this does not establish
which path a downloaded voice note takes or whether it exists.

The new dispatcher consumes a custom action only once, and invokes its
contributor only if the message object, chat-session object and signed-in
account still match the menu build. A rebuild discards the old scope.
Native IDs still go through the stock action dispatcher. The legacy
dispatcher is unchanged. Added an unrun test for mismatched identities.
On device, also verify native dismissal and that ordinary and floating
chat menus pass the same message and session objects on build and tap;
these are not established by the source change. Preview selection count
was unchanged by the dispatcher-only change.

### Studio Voice Notes enabled in experimental source

On the same pinned stock build, the predicate at `classes3.dex`
`0x27e9b8` compares the integer returned by the message-type getter with
`6`. The stock storage counters at `classes.dex` `0x23c628` take the true
branch into the counter reported as `voice`. The same predicate leads
from the native local-path getter at `classes3.dex` `0x2827f0`
(code unit `0xc3`) into the helper at `0x2839d0`; that helper constructs
the destination using the message's chat and `MessageId`. The preview
menu uses the structurally resolved getter, no legacy path field fallback
and no extension-only file-type guessing when the message type is unknown.
The local result must still be a valid file; a not-yet-downloaded note
does not authorize a network fetch.

The Studio Voice Notes selection now declares the experimental target.
Removed its legacy signing dependencies without changing signature code.
Save and transcription refuse paused, locked or protected contexts and
recheck the menu account before asynchronous work. This step did not
enable the separate DSP selection. Verify actual native menu reachability, playback speeds, both
recording modes, no changes to non-voice playback, export of the selected
synthetic note, account/lock changes and offline recognition on device.
Morphe application, Java/Kotlin compilation and device tests are not run.

### Voice Copy DSP enabled in experimental source

This reuses the same selected-message menu and local-path contract as
Studio Voice Notes. The DSP selection now bakes an independent applied
flag so the editor and its setting do not depend on the optional diagnostic
manifest. It keeps the stock voice-tool and voice quality dependencies,
but no longer pulls in legacy diagnostics or signing changes. The editor
uses the active session's chat on the preview dispatcher and rechecks
account, foreground window, lock and toggle before decode, encode and
export. The original source file is not changed.

The public selection edits downloaded copies, not live microphone PCM.
The optional pre-send integration remains owned by the separate Send
Confirmation patch, which is not enabled on preview. QA must exercise
selecting DSP without diagnostics, omitting DSP with restored preferences,
switching accounts and chat lock while the editor is open, and playing and
saving a synthetic edited copy. Java/Kotlin and device tests are not run.

### Highlighted Chat Filter enabled in experimental source

The standalone selection uses the audited inbox list producer, row callback,
long-press menu and stock refresh anchors documented above. It requires
the conversation subclass and ID getter to resolve uniquely. The same list
hook is shared with optional Inbox Filter Chips, and duplicate installation
is prevented. Without Chips, the extra tab-classification logic is not run.
The standalone settings use the existing account-specific marks and groups
without depending on the Hidden Lab, reminders or Work Labels.

Unknown, locked and stock system rows are preserved; the result retains the
host order and an empty mark group leaves the original list intact. Toggle
and group changes request a native refresh. Tests for unknown rows and empty
groups were added but not run. The full Chips & Work Labels selection is
still not enabled on the new APK. Morphe application, Java/Kotlin and device
tests remain NOT_RUN.

### OA and zStyle — profile visit popup prepared, full suite still pending

The profile visit promo configuration reader in `classes4.dex` at
`0x610020` on preview (`0x60d9ac` on stock 26.12.01) writes a boolean
between the enable and action-name keys. The corresponding presentation
callback at `0x4bc348` (`0x4d1878` on stable) loads it immediately before
an `if-eqz` that skips the promo branch. The source now filters the local
boolean at that read, leaving the stock value intact when the patch is
off or the context is not initialized. The separate read in the coroutine
that records the last promo time does not use that flag as a branch input
and is not modified. The component no longer installs a broad remote
configuration capability solely for this popup.

The Personal tab has the exact `tab_me_promote_ba` row tag in its list
producer (`classes5.dex` `0x703460`). The profile shortcut tag
`profile_quick_access_zstyle` occurs in an analytics map in a different
constructor (`0x4ac68c`); this alone does not identify the shortcut's
render or binding path. Issue #401 is not closed by the popup change.

For OA, the stock `ContactProfile` constructor (`classes.dex` `0x375118`)
still checks the OA predicate before reading `"menu"`. The matching
notification routine at `0x256b04` now has a fifth argument. Its entry
and the profile flag do not establish the complete row/profile identity
or native mute state used by the current extension. No OA filter was
enabled by that audit. The broader OA and zStyle suite is not in the preview allowlist.

### Local OA List and Timed Chat Mute enabled in experimental source

The standalone selection reuses the audited inbox list and notification
dispatcher on 261202903, and the native long-press menu for choosing a
mute deadline. It does not call the OA early-processing hook with its
shifted argument frame or write to the native mute repository. Explicit
OA IDs are editable per account. Only identified, unlocked conversation
rows and visible direct/group message notifications are eligible; calls,
system notifications, missing model IDs and changed accounts retain stock
behavior. A blocked ID alone is not a statement that the profile is an OA.

The dispatch wrapper skips only the posting invocation, then restores
the original notification register for subsequent host bookkeeping.
A deadline equal to or earlier than now never suppresses a message.
If installed alongside the Lab, its duplicate toggles and legacy local
notification lookups are skipped. Test the exact OA notification types
and mixed dispatch paths on-device; unrecognized notification types
remain unchanged. Updated the pinned fixture and added source tests for
exact list matching and timeout boundaries; these tests are NOT_RUN.

### Wristwatch Video Speaker Routing enabled in experimental source

This opt-in selection uses the existing audited video-call lifecycle and
host route setter. The pinned base manifest already declares Bluetooth
connect and modify audio settings; the patch neither adds nor requests
permissions. The old watch helper tried to reflect a no-argument video
predicate even though the current predicate takes the originating peer
handle. The new branch uses that existing handle check and requests the
native speaker route only on the first retry for a recognized active
watch, with no other external routes, after rechecking the call and host
Bluetooth route. It does not hold or clear a separate Android route.

The independent settings binding defaults off and requires Android 12+.
The Lab and call recorder are no longer dependencies. Verify real watch
classification and native route acceptance on device; the log records
a request, not success. Cover unselected/restored preferences, end and
replacement, video upgrade, unknown Bluetooth class, wired/other devices,
and denied permission. Java test, Morphe application and device QA: NOT_RUN.

### Search result handling with no locked chats

On the pinned base, the list field order in each of the four matched model
constructors agrees with its `toString` reads: local `classes3.dex`
`0x40798c`, remote `0x4d7424`, phone/email `0x2de7f8`, and message
`0x43bcac`. In local producer `0x4e2344` the typed rows include a
single-profile wrapper (constructor `0x4e1570`) and wrappers whose two
profile fields alias the same constructor parameter (`0x4fd6c4`,
`0x4fd964`, `0x4fc824`). The phone/email producer `0x4f9b3c` passes rows
with the same alias pattern (`0x4d76a8`). This proves specific row
contracts, not every row type or the reporter's actual query results.

The extension no longer rejects unknown result shapes merely because
the search shield is on when every local chat-lock bucket is empty.
Nonempty or malformed buckets retain the existing unknown-row rejection;
OA blocking still runs independently. This addresses a source-level
false suppression case, but does not establish the root cause of the
reported APK's missing contacts. No new preview target was declared.
Java tests and on-device reproduction remain NOT_RUN.

### Isolate long-press slide policy per popover

The shared menu hook now supplies the same menu receiver to both the
append stage and the subsequent popover-config read. The decision no
longer comes from a process-wide last-menu flag; it is consumed for that
receiver only. Null lists reset that menu, and a stock false is never
promoted. The original native actions, dispatch and eligibility remain
unchanged. The interleaved-menu regression is authored but not run;
Morphe application, device QA and the requested new bulk actions remain
outstanding. No new preview selection was declared.

### Notification quick-read: account and delivery guards

The pinned 261202903 manifest lists `ZaloReceiver` as enabled and not
exported. The decoration and custom-action entry now require that
receiver configuration at runtime. A quick-read action must match the
current account and only operate on visible direct/group message alerts
eligible in the same local process session. The notification marker is
an opaque token, not an account ID. Untagged, locked, call and system
notifications are excluded. A missing session after process death
requires a fresh eligible notification.

Removed the local unconditional notification cancellation: an old
account action or failed/async native invocation must not look like
successful mark-read. This does not migrate the old native use-case
binding or the promo and stranger components. Issue #398 also reports
regular and floating chat behavior, which this change does not cover.
The new Java test was authored but not run. Preview count is unchanged.

### Passcode relock: receiver confined to the main process

The shared extension no longer assumes an unknown process name is the
main process. It registers the screen-off receiver on the main looper
and records registration only after it succeeds. The Android 28 and
33 APIs are isolated behind their API checks. This does not change the
stock authentication checks, timeout values, or in-call exception.
The 261202903 resource arrays, lock-state binding and lifecycle still
need to be verified independently before enabling this selection. The
process-name test is authored but not run. Preview count is unchanged.

### Conversation tints: bind each rendered chat to its account

The shared chat-root binding now remembers its originating account.
Per-chat rendering rejects an unattached row, an unknown account, and a
stale nested chat without falling back to an enclosing chat. Unknown
roots keep the native/independent global style. The same owner lookup
also backs the draft shelf, so stale roots cannot expose another
account's slots. Test normal and floating chat, account switch, locked
chat and view replacement. The regression was authored but not run.
The existing caption/bubble anchors alone do not prove sender, fill or
chat-lifecycle bindings. The full selection remains unlisted on preview.

### Inbox filter UI follows proven row capabilities

The structural row binding can distinguish groups and explicit tag
assignments but does not establish unread, stranger or OA status.
When only that binding is present, the dock, swipe order and settings
offer supported modes. Unsupported saved defaults fall back to All at
runtime; preferences are not reset by that fallback. The visibility
picker changes only modes it can display. Existing complete legacy
classification keeps its choices. Unit regression added, not run.
The native Work Labels flag override is unchanged and this does not
enable the full suite on 261202903.

### Smart Media & Cache Auto-Purge enabled in experimental source

The existing feature is a manual internal-cache review, not a background
purge. It needs only the shared Settings/startup binding already used by
the preview selections. The pinned Settings route reads `itemPrivacy` at
`classes5.dex` `0x78e86c` and checks the returned view before injection.
The review uses `Context.getCacheDir()`, not obfuscated media storage.
The independent applied stub replaces the optional diagnostics lookup;
neither signing nor diagnostics is a dependency. Cleanup remains opt-in
and requires a confirmed preview, unchanged files, and the same account
and retention setting. Device and Morphe verification remain NOT_RUN.

### Preview dependency closure

The catalog check now reads targets for both public selections and
internal dependencies. The entire reachable graph must explicitly
declare the audited preview target; a failing check names its dependency
path. Four prerequisites that already participate in preview selections
now declare that target: browser queries, the Fast Notifications
manifest, the ringtone provider manifest, and the shared Chat Info
rows used in the ringtone section. No code path, manifest content, or
new public selection changed. This is a source-catalog integrity check,
not proof of Morphe execution or behavior on a device.

### Wall comment picker: reject a rebound presenter

An external import now captures the exact comment presenter as well as
the existing view, activity, binding, and account. On result and again
after copying, a different presenter on the same visible view rejects
delivery. The delivery invokes only the captured presenter. A recycled
post within the same presenter is still not ruled out; the status
composer continues using host identity. Test with synthetic comments
before porting. The regression was authored but not run; the named
photo suite is not added to the preview catalog.

### Confirm relationship actions against the original click listener

The shared lifecycle wrapper no longer replaces touch handling or
allows a second tap to trigger a destructive action after a dialog
failure. It only wraps a readable stock click listener, keeping
keyboard/accessibility clicks on the same path. A pending confirmation
requires the same label view, parent, window, row tag, installed listener
and account before invoking the captured listener directly. Detaching
does not overwrite a newer stock listener. A host that mutates the same
listener and row in place is not yet verified, and hidden listener
reflection may be unavailable. The stock popover and Chat Info
coverage is unproven, so the preview count stays unchanged.

### OCR result delivery stays in the originating window

OCR no longer resolves an arbitrary foreground Activity when a worker
finishes. The originating Activity, window token and account must still
match before showing a result or using its custom copy, entity or Lens
actions. Paused, locked or secure contexts reject the action. Image
viewer work also checks the precise selected item and local path.
This does not establish the APK's viewer fields or recognition engine
bindings, nor does it port Media Inspector. The new account regression
is authored but not run; the preview count stays unchanged.

### Media Inspector rejects stale reports

The live badge clears its previous report before starting a refresh,
reads the item after the host page handler, and only publishes a report
for the same generation, item, path, account, and resumed window.
Detaching an old root cannot delete the binding for a replacement root.
Message-menu reports and the report copy button also require the
originating valid context. The item/generation regression is authored
but not run; the shared viewer anchors have not been verified on the
new APK, and no additional selection is enabled.

### Stock inbox multi-select verified in 261202903 DEX

The local DEX reader checked all seven extracted members against the
pinned APK bytes. In `classes5.dex`, `TabMsgContextMenuView` constructor
`0x711f24` binds its lazy `k2` item to factory case 7. That case
(`0x53a52c`, code unit `0x2e`) reads `multiple_select` and constructs
stock action ID 15. The list builder `0x7119d4` reads the same lazy item
at `0x74`. The inbox dispatcher `0x436e8c` routes packed-switch case 15
to `0x49`, enters stock selection mode, and forwards the original row
ID. The stock selection method at `0x70a6d8` finds the ID in its adapter,
checks row eligibility and only then toggles membership in the selection.
This verifies the existing native path, not availability for every row
or the requested bottom bar behavior on device. No duplicate row or
eligibility override was added.

The shared popover hook now checks that the receiver register survives
until it reads the slide policy. On the pinned method at `0x6c62cc`,
the receiver is v11 and stays intact until the popover config call
at `0x1f`. The pinned readback fixture now also checks for the stock
inbox item and its resource after application. It has not been run.

### Bubble Glass and WebRTC follow-up

Bubble Glass has its own runtime switch. Chat attach now registers its
observer before trying optional glass chrome, so a chrome setup exception
cannot skip initial bubble registration. Extended the live-settings
regression to keep Bubble Glass on while switching the dock on and off.
This test was authored but not run; issue #404 is not resolved by source
inspection, and its separate chat-label request is not covered.

The pinned APK retains `GlShader` constructor, use and release in
`classes6.dex` (`0x5f93b0`, `0x5f9548`, `0x5f94c0`), hardware texture draw
in `encodeTexture` (`0x5fcce8`), and matrix upload in `YuvConverter.convert`
(`0x602244`). The latter is called by `SurfaceTextureHelper.textureToYUV`:
that call alone does not establish exclusive use for outgoing camera
frames. Camera1 preview start and stop anchors exist (`0x5f41b0` and
`0x5f439c`); no Camera2 binding was established. The shared shader
constructor also has multiple producers. Do not enable the full Beauty /
Rotation / Volume / HUD suite based only on these anchors.

### Notification keyword rules use the stock account gate

Both SHA-256-pinned APKs have exactly one poster matching the five
notification anchors: `classes.dex` at `0x330a20` (26.12.01) and `0x33010c`
(26.12.02). On both, the mismatch path returns before the accepted clock at
code unit `0x67`; the clock is outside stock try ranges and writes `v18:v19`.
The keyword hook runs on the accepted path before history/cooldown, reuses
the clock result's local, and restores the original calls on the allow path.
This avoids evaluating keyword Radar on the stock account rejection path.
It is not an atomic account-switch guarantee after stock acceptance.

The keyword component now declares the experimental target without a
signing dependency. The public suite still includes the separate @All
notification and native Chat Info bindings and is not promoted. Extended
the pinned branch/readback fixture; Morphe execution and runtime tests
are NOT_RUN.

### @All mute: verify the holder consumer and group ID on both APKs

In the pinned stable APK, the notification entry and native gate are
`classes.dex` `0x254cfc` and `0x2549a8`; in preview they are `0x256b04`
and `0x256740`. The preview entry receives a fifth completion-callback
argument. The holder consumer preserves the same `getClass`, virtual
chat-head check and result sequence after the holder is constructed.
The patch now checks which registers those calls actually read before
borrowing their overwritten locals. The native rejection branch calls
cleanup and then jumps to the terminal return (`0x101` → `0x15c` on
stable, `0x12c` → `0x18e` on preview). The source refuses a different
rejection shape.

The legacy group menu (`classes5.dex` `0x29d83c` / `0x298ddc`) and v2
builder (`0x29c7c4` / `0x297d58`) resolve the same conversation model and
ID fields on each APK. The v2 getter (`0x24f0c0` / `0x248818`) returns the
actual field value, rather than relying on a no-argument string return
type alone. The preview renderer also distinguishes the title field
from the subtitle it renders; the existing subtitle write was not
changed. The public suite remains off preview: the v2 integer action
must be bound to the original row before an old menu can be trusted
after a rebind or account switch. No Morphe execution or device tests ran.

### @All mute and keyword rules enabled in experimental source

The native v2 model is converted to the same ChatInfo option model used
by the shared list/click hooks (`classes5.dex` mapper `0x24f0e4` on stable
and `0x24883c` on preview). The old v2 handler sees only the option ID:
the preview base handler reads it from the option at `0x248c04` and
passes it into the integer dispatcher. Replaced both private menu
injectors with the existing shared ChatInfo native row bridge, which
receives the actual option object before that dispatch.

The shared bridge applies origin checks only to features that opt in.
An @All row is bound to its exact native option, presenter, conversation
object, group ID and account. Rebuilding the same row slot replaces the
old binding. Click consumes the binding once, rejects stale rows, and
checks the original account again before writing. This is not an atomic
account-switch barrier. Other row features keep their current behavior.

In the pinned preview notification entry, the original gate takes the
completion callback in `v5` and its rejection paths call the callback's
no-argument method (`classes.dex` `0x256740`, code units `0x2c`, `0x79`,
`0x8d`). A custom rejection forwards that callback when present and
then reaches stock cleanup. The stable gate has no callback argument.
The public selection now declares the experimental target, with no
signing dependency. Added source tests for stale origins and pinned
hook readback; these, Morphe application and device QA are NOT_RUN.

### Passcode Relock Grace Timer enabled in experimental source

Both pinned APK resource tables define the two passcode arrays only in
the default and English configurations. Each has five labels and the
same stock values `0, 5000, 10000, 15000, 30000`. The source appends the
existing four options without changing stock entries.

The stock relock methods are in `classes.dex` at `0x1bd7d4` (stable) /
`0x1bf0c0` (preview). On both, the disabled-passcode branch at `0x04`
goes straight to the terminal return; the default grace read at `0x39`
uses the same value and key. The in-call checks and lock-arming block at
`0x191`–`0x1bf` retain their shape. All nine referenced method/field
definitions are public static. The native passcode prompt writer uses
the `needToShowPassCodeScreen` key and forwards its input flag. The
installer runs after the superclass attach in `MainApplication`
(`0x16c734` / `0x16d4dc`), and the screen-off receiver remains confined
to the main process. No stock authentication or signing instructions
are changed. This does not enable the separate biometric app/chat lock
selection. Added pinned source fixtures for both APK inputs; Morphe,
Java/Kotlin compilation and device tests are NOT_RUN.

### Biometric chat lock: bind grace and authorization to their origin

On the SHA-256-pinned stable and preview inputs, the sole ChatView method
with the `View, Bundle` frame is in `classes5.dex` at `0x6a3f08` /
`0x67d504`. Its first instruction invokes the same superclass method
with the original three parameters. On both inputs the presenter getter
(`0x2c91a8` / `0x2c3230`) reads the conversation ID directly on its
successful path; the unbound path throws. The biometric injection now
also checks that the root-view parameter is intact at insertion.

Per-chat grace is keyed by account and conversation, not by conversation
alone. Foreign or unknown-account lookups cannot borrow that grace.
A successful chat prompt rechecks the original dialog, window token,
root, account and current conversation before applying grace or removing
the shielding dialog. Chat Info uses the shared origin-bound row and
rechecks it after authentication. Removing a stored chat lock explicitly
authenticates and clears only that account's lock; a stale request never
toggles a different account's setting. No native authorization or
signing instructions change. Added unrun unit cases for the grace key.

The separate biometric selection stays off preview: ordinary ChatView
and a single active-root check do not establish that simultaneous
regular/floating roots stay shielded, or that a root with no bound
conversation identity remains covered. The device-credential fallback
and the locked-notification integration still need end-to-end QA.

### Biometric Recents guard tracks attached roots separately

Preview `ZaloBubbleActivity.onCreate` (`classes3.dex` `0x659804`) hands
the concrete `ChatView` class to the stock view navigator at code units
`0x171`–`0x175`. `MainTabView` reaches a separate navigation call
(`classes.dex` `0x37f258`, code unit `0x33e`). These are static calls on
the pinned APK, not evidence that every floating surface uses that path.

The Recents guard no longer relies only on the most recently hooked
ChatView. It tracks registered roots with weak references, considers
every attached visible root of the activity, and excludes a detached
root without clearing its siblings. If a visible root has no resolved
conversation yet, the Recents decision stays conservative when any
lock bucket is populated or malformed. A shown lock dialog also keeps
Recents protection active even when the activity content is invisible.
Added an unrun unit case for the unresolved-identity branch.

This is a Recents change, not per-window foreground masking. The
foreground dialog still follows one active chat and the biometric
selection has not been enabled for preview. Verify switch, detach and
reopen across ordinary and floating chat on the device before promotion.

### Contacts search: preserve typed input contracts and separate preference errors

The four model constructors directly store their original list arguments
into the receiver, in the same field order as `toString`. In `classes3.dex`
the stable/preview code offsets are local `0x3b8194` / `0x40798c`, remote
`0x482e88` / `0x4d7424`, phone/email `0x2ad110` / `0x2de7f8`, and messages
`0x3e9e30` / `0x43bcac`. The constructor hook now checks the actual argument
register and receiver, and refuses a clobbered argument. For compact message
results, the one matching click handler on each base (`0x36de04` /
`0x3b3bd0`) passes the third field in its typed chain to `OWNER_UID`.

The runtime reads optional OA preferences from a single type-checked
snapshot. A malformed optional OA value no longer throws before the
filter can determine whether there are any chat locks, and non-string
entries are not treated as contact IDs. Before returning the filtered
list it rechecks the active account. A changed account discards a
shielded result or keeps the stock result for an OA-only filter, rather
than applying another account's filtering decision. The protected path
continues to reject unidentified results when lock entries may exist.

Added unit cases for malformed OA settings and account transitions.
These checks were not run, and the reporter's query is still not
reproduced. No new preview selection, build, Morphe application or
device run resulted from this change.

### New-group auto-mute: trace the direct join and native mute handoff

On stock 261202903, `classes3.dex` `0x3615fc` constructs a per-request
collector with discriminator `2` immediately before collecting the
join flow. The collector in `classes5.dex` at `0x3d0900` uses separate
switch arms for `0` and `1`; discriminator `2` reaches the default
join-result path. It observes `isPendingList` before emitting the lobby
result. In the lobby UI (`classes5.dex` `0x80fd08`), state `0` shows Join,
state `1` shows Joined, and state `2` displays the separate pending
control. The lobby's initial state can come from a member lookup
(`classes3.dex` `0x3c656c`); a missing entry alone does not prove membership
was absent or that a later result is a new membership.

The inbox action at `classes5.dex` `0x436e8c` units `0x221`–`0x22e`
is **Unmute**, not Mute. Its use case (`classes4.dex` `0x4fc6e8`)
attaches collector case 14 (`0x45455c` units `0x34a`–`0x37e`).
On the stock success variant that collector calls the local removal
use case (`classes.dex` `0x2fbbbc`), which removes the entry from the
mute-settings map and updates storage on its enabled branch. Do not
bind this action to automatic muting.

Mute is a separate path. Inbox action 6 opens `MuteSettingBottomSheet`
(`classes5.dex` `0x710900`). That sheet emits a typed confirmation
with the chosen duration, including `MUTE_NO_LIMIT`; emitting that
confirmation is **not** an acknowledgement. Stock `MessagesView`
handles it at `0x70e2a8`, units `0x96`–`0xc6`: it builds a
`MuteSettingItem` using the native converter (`0x90ee40`) and calls the
distinct set-use-case (`classes3.dex` `0x1d151c`). This returns a cold
flow that the stock inbox collects. Its on-each handler (`0x1cfc18`,
units `0x948`–`0x992`) gates the local update on the stock success result
type; the inbox observer at `classes5.dex` `0x45762c` independently
distinguishes success and error types. Use these stock contracts if
integrating a scoped writer. Do not simulate a bottom sheet result or
drive the unmute path. The add/update use case (`classes4.dex` `0x1fb420`)
puts a `MuteSettingItem` into the local map at code unit `0x52`.
The synchronized lookup (`classes.dex` `0x2dc73c`) returns that map
entry by thread ID. The boolean helper (`0x2dc658`) tests entry presence
only; it does not establish effective mute, persisted state, or a
revision for changes since join. Do not use its `false` result as proof
that it is safe to override a user's setting. An account-scoped
manual-setting generation and a safe join-to-writer binding are still
unverified.

Added a source-only policy for a one-shot, bounded request that requires
known nonmembership, matching account/group, confirmed membership, and
unchanged known native mute state. Pending, cancelled, replayed, stale,
or already-muted requests cannot authorize a new mute. The policy is
not wired to a stock hook and does not expose a switch or write settings.
Added unrun unit cases. This does not implement delayed approvals or
joins from other entry points, and no preview selection was added.

### Inbox popover: match the requested labels to stock actions

Confirmed `classes5.dex` matches the pinned APK member byte for byte.
The base item factory (`0x342f88`) reads the stock string and icon
resources and passes the corresponding action ID to the item constructor:
Read (1), Unread (2), notifications on/off (5/6), Hide/Lock (7),
and Delete (8). The Delete item explicitly uses `DESTRUCTIVE` at
code unit `0x18f`. The inbox factory (`0x53a52c`) provides Pin/Unpin
(9/10) and multi-select (15). These are stock roles, not new hooks.

The inbox builder (`0x7119d4`) conditionally delegates to helpers
for these items; it does not always emit the same list. In the inbox
dispatcher (`0x436e8c`), action 1 builds a one-row list and uses the
stock read path (`0x70d28c`, which also records `mark_as_read`);
9/10 dispatch the same pin coroutine with separate inputs. Action 8
reaches a distinct deletion helper. That call is not evidence that a
confirmation is shown in every mode. Keep stock row eligibility and
PIN handling intact. Still unverified: confirmation before removal,
selection across row types, bulk actions, pinned order and visual behavior.

### Liquid Glass style selection preserves independent dock settings

The style picker previously applied two separate preference updates and
rewrote gesture and tab-label settings even though these are independent
from the optical preset. It now stores the selected renderer and its five
optical values together without changing the dock switch, gestures, or
tab labels. Settings and the renderer use the same normalized style
reader, so a legacy value of the wrong type or an unknown style falls
back to Liquid Glass. The style picker and related toggles no longer read
those preferences with unchecked casts. Valid saved values, including
an explicit dock disable, are retained.

Added Robolectric regressions for both style transitions and malformed
stored styles. They are not run in this source-only batch. This does not
prove the dock renders on the new APK or change the preview target count.

### Voice mode: keep optional accessibility out of host window creation

The 26.12.02 report has a truncated `VoiceModeAccessibility.attachToActivity`
resume stack, not the exception header. In current source, window access
occurred before the accessibility scanner's guarded body. The callback
now reads the window once, observes only existing decor, skips a finishing
or destroyed Activity, and contains window lookup failures. A voice panel
already in the decor remains eligible for TalkBack labels and enlarged
touch targets. No language preference or stock Activity behavior is changed.
Added unrun resume regressions for lookup failure and existing decor.
The original report has not been reproduced; the preview count is unchanged.

### Classic Search Glass preserves native tab layout

The classic tab skin used to set the native tab container to a fixed
36dp while active, even if the host supplied a larger row for tab labels
and touch targets. The glass overlay now follows native sizing without
changing that container's layout parameters. The existing simulated
classic-tab test checks host height with the skin installed, as well
as after restoring and reapplying it. This test was authored but not
run. This change only addresses tab layout; it does not alter contact
query providers or prove the reported missing contact results are fixed.

### Relationship confirmation ignores lookalike captions and stale callbacks

The view sweep previously used substring matching for destructive
captions, so even an ordinary clickable label that mentioned an action
could be wrapped. Comparison now requires a whole known caption. A
queued callback also verifies it is still the installed listener before
running or forwarding the original action. A native replacement remains
installed. Added unrun regressions for ordinary sentences and a delayed
callback after rebind. This does not establish stock menu coverage or
add a compatibility declaration for this selection.

### Relationship guard: Group Tab and search use adapter dispatch

On the SHA-256-pinned 261202903 base, the resource table defines
`context_menu_item_leave_group` as `Rời nhóm` / `Leave group` and
`str_contact_menu_unfriend` as `Xóa bạn` / `Unfriend`. These captions
match the guard, but the event routes differ:

- Group Tab builds a `SimpleAdapter` and passes a separate item
  callback to the host menu (`classes5.dex` `0x7022ac`, units
  `0xf3`–`0x129`). The callback (`classes3.dex` `0x1d5970`, unit
  `0x27f`) branches on the resource-backed action ID, not the caption.
  The community alternative uses the same action ID with a different
  label. This dispatch is not demonstrated to be a row
  `View.OnClickListener`; wrapping a text view is not sufficient.
- Search detail also handles Leave by adapter index and action ID
  (`classes5.dex` `0x4ee180` units `0x9d`–`0x107`). This branch builds
  a stock Yes/No confirmation with the original profile/group ID.
  Preserve that confirmation; do not add a duplicate or invoke the
  stock destructive callback independently.
- The contact popover factory (`classes5.dex` `0x33ee50`, units
  `0xaa`–`0xbe`) builds Unfriend as a `DESTRUCTIVE` item with action
  107. `ContactTabZaloView` passes itself as the native menu callback
  at `0x8c4e68` unit `0x37`. Its typed dispatcher (`0x8c4244`)
  switches on 107 both for tracking (`0x32` → `0x3c`) and for the
  action (`0x64` → `0xfb`). This branch publishes an event wrapping
  the original contact row (`0x103`–`0x10b`); the code does not
  establish the final removal or confirmation UI. A patch should
  guard the typed action and original row, not infer click ownership
  from the label. The selection stays off preview pending this
  binding and coverage of the other group entry points.

### Inbox Delete: preserve the stock confirmation for ordinary and bulk rows

On the pinned 261202903 base, the ordinary action-8 path
(`classes5.dex` `0x436e8c`, units `0x170`–`0x174`) requests dialog
13 through the host view. `MessagesView`'s dialog factory (`0x7093fc`,
units `0x0d`–`0x0f`) routes that ID to `0x1ea`, builds a one-row map
from the current row, then calls the stock builder at `0x1fa`.
The same factory's action 32 (`0x2a`–`0x31`) calls the builder with
the inbox selection map, not an independently reconstructed list.
The builder (`0x709b9c`, units `0xe5`–`0x10b`) wires distinct Delete
and Cancel callbacks and selects a title for a single contact,
single conversation, or multiple selected rows. This is static
confirmation that those paths request the stock dialog, not proof
that all row types or the visible bottom bar behave as requested.

A different row subtype at `0x163` takes a separate cleanup path
without calling dialog 13 at that dispatch site. Its direct target
(`classes.dex` `0x292ae4`) clears maps and schedules a local task
whose observed case 2 reaches a calendar-event DAO
(`classes3.dex` `0x2358d8` → `classes.dex` `0x253784`). Do not treat
that path as ordinary conversation deletion or assume it has the
same confirmation semantics. Device QA still needs separate regular
contact, group, special-row and bulk cases; cancel must leave
everything intact, and confirm must affect only the selected rows.

### Conversation tint and contrast recover independently

The shared bubble compositor now reads the two stored options with
separate typed fallbacks. An invalid tint entry no longer discards a
valid contrast setting; a malformed contrast restores its default
strength without dropping a valid per-chat tint. Before returning
that color the hook also rereads the conversation ID, so a presenter
reused for another conversation cannot apply the earlier color.
Added an unrun regression for restored wrong-type values. The broader
Lab and presenter dependencies still prevent enabling this selection
on 261202903; the change does not expand the preview catalog.

### Chat root identity no longer installs reminders

Extracted the existing presenter/ID binding and `Studio.chat` observer
into an internal dependency. It uses the same pinned stable/preview
`ChatView.onViewCreated` and presenter getter already described in the
biometric audit, and requires the original root parameter to survive
the superclass call. Selecting the observer alone does not register
a receiver, attach reminder UI, or edit the composer. The reminder
patch depends on it and continues to provide its own composer hook.
`Conversation Tints and Bubble Contrast` is still off preview: the
other Lab and renderer dependencies have not migrated in this step.

### Conversation Tints has standalone controls and menu registration

The existing selection now depends on the bubble renderer and the
shared chat-root identity observer instead of installing all of Hidden
Lab and Local Message Reminders. It installs the shared conversation
menu and enables only its two existing settings keys. The settings page
adds a dedicated section; selecting Lab separately does not duplicate
those controls. Legacy builds that independently select Lab, renderer
and reminders can still use the original controls.

The source dependency check confirms there is no Lab or reminder
dependency in this selection. The renderer is still on the stable
target, so the named selection remains off preview pending renderer
verification. Build, Morphe and device checks are NOT_RUN.

### Conversation Tints and Bubble Contrast: preview renderer bindings

Compared the pinned stable `261201901` base (`ed05c24e…b5fa6b20`) and
preview `261202903` base above. Stable/preview code-item offsets in
`classes5.dex` are `0x6bbb48` / `0x69517c` for caption and `0x6e42fc` /
`0x6bd930` for bubble. Each has one matching draw call. Caption unit
`0x40` uses layout `v3` and canvas `v13` with live receiver `v12`.
The same caption flag controls applying tertiary text color before draw
and restoring the prior color afterwards. Bubble unit `0x50` uses
drawable `v0` and canvas `v7` with live receiver `v6`; both bounds branches
join there. The patch now rejects writes to the live receiver/canvas
before either hook.

In `classes3.dex`, the sender predicate at stable `0x250b74` / preview
`0x27d7f0` compares the message sender against the current user ID using
`String.equals`. Drawable `draw(Canvas)` at `classes5.dex` stable
`0x2742dc` / preview `0x26ed8c` sets `FILL`, loads each of the two fill
fields directly into the register used by `Paint.setColor`, and draws the
main path and optional top region before entering the `STROKE` branch.
In both versions all three public non-final geometry getters are on
`ChatRow`, with no override on `ChatRowHasCaption` or `ChatRowText`.
Only `ChatRowText` receives the new overrides.

The standalone selection and renderer now declare preview compatibility.
The renderer does not install a protection patch. Chat Screen Glass
sets its preference default and adds view-root hooks; it does not replace
these two draw calls. When both selections are present, the existing
compositor supplies the glass draw path; no second bubble draw hook is
added. Glass alone is not proof that the bubble renderer is selected.
Added pinned-input hook and reflected-binding readback coverage;
compilation, that fixture, Morphe application and device QA remain
NOT_RUN for this batch.
