# Messenger 591.1.0.72.94 · 348119500

## Acquisition on 2026-12-23 UTC

The physical 22081212G ran Android 15, API 35, arm64-v8a with root. Device storage and the installer record were not exposed by the observation API. Play opened to search. Observation cannot enter a query, navigate to a listing or install an update. No update was attempted and the release track is unknown. The signed base manifest names https://play.google.com/store as its distribution source. The installed process was running four seconds after launch. No inbox screenshots, accounts, app data or messages were collected.

The package manager pull returned base and the executorch feature. The two archives passed ZIP CRC checks and apksigner verification including SourceStamp. The signer fingerprints for API 33+ and 24–32 and then the source stamp are in [metadata](messenger-591/metadata.json). Both have minSdk 28. The feature inherits target 37 and contains a packed native payload in assets/executorch. No other required split was declared. See [checksums](messenger-591/SHA256SUMS.txt). Originals and inventories stay outside Git under `%LOCALAPPDATA%/kazexor/work/apks/com.facebook.orca/591.1.0.72.94-348119500`.

## Scope and evidence

KZX indexed 18 DEX files, 183456 classes, 619779 methods and 2557184 call edges with zero decode errors. The base contains 14 direct native libraries. The map shows 566 activities, 14 aliases, 23 providers, 86 receivers and 118 services. The messaging package includes backup, chat heads and thread storage. The wider map includes calling, camera, maps, wearable and payment modules. The local survey.txt records class and string samples. Discovery messenger591 covered 34 areas at inventory depth. Historical comparison was skipped because the 590.0.0.61.199 stock file recorded under TEMP/mres was unavailable. Its version code was 348023597, also min 28 and target 37. No method-level change or old fingerprint compatibility is inferred.

Issue #383 reports empty friend search on 590. Disabling suggestions did not reliably restore it. Leave search, suggestions and message processing untouched. WRITE_CONTACTS has seven DEX matches, ACCESS_FINE_LOCATION has 35 and the Google advertising ID permission has none. Each has exactly one direct manifest declaration. The opt-in resource patches use these declarations and require the matching read or coarse capability to remain. They do not promise that a host flow requiring both permissions still works. Advertising ID opt-out and contact writes scored 12 each, approximate location and separate installation 11 each in discovery.

The experimental clone needs a merged APK. It remaps 24 authority strings across 23 providers including a semicolon pair, and all seven declared signature permissions including two shared Meta names. It leaves queries providers untouched. Test login, cross-app sharing, notifications, attachment URIs and friend lookup before use. Package-specific strings in DEX and packed native code may still refer to stock. Never install over the original.

## Verification boundary

The local [matrix](messenger-591/ManifestMatrix.java) ran with JDK 21 against an XML projection of the installed binary manifest produced from kzx axml.events. All 16 selections passed with clone first and last. This checks the Java edits before resource compilation. For each selection compare the rebuilt manifest and package-manager permission inventory to stock. Absence from logs alone is insufficient. Verify contact reads and friend lookup on a test account, location fallback, advertising ID permission on API 33+, and coexistence on a registered device. No stable catalog entries are claimed before bundle export. See kzx task status for current gates.

## Static verification on 2026-12-23 UTC

The provider assertion in `MessengerManifestTest` picked the first `provider` in document order. It now selects by parent; 3 of 3 tests pass. Base and executorch hashes matched `SHA256SUMS.txt`. Morphe 2.7.0-dev.5 merged both and applied all four patches with no failures. The output passes `zipalign -c -P 16 4` and apksigner (Morphe certificate).

Compared with the stock base manifest after undoing the clone rename: WRITE_CONTACTS, ACCESS_FINE_LOCATION and AD_ID are removed; split and source stamp metadata are removed by the merge; one authority list lost a space; task affinities gain the clone prefix. 23 provider authorities are renamed and the queries provider is unchanged. Executorch assets are present. Not installed or run.

## Device run on 2026-12-24 UTC (22081212G, Android 15, root)

Clone `com.facebook.orca.x0r` installed and reached the login screen with no crash. Provider lookups for `com.facebook.orca.ClientMessagePushDedupInfoProvider` and `com.facebook.appmanager.attribution` failed in the clone, and Instagram phone-id providers refused the clone as caller.

In-place build (contacts, location and AD_ID patches, no clone) installed over stock with `adb install -r` because the device has the LSPosed corepatch module; user data was kept, the inbox loaded and no FATAL EXCEPTION appeared. Package manager shows ACCESS_COARSE_LOCATION and READ_CONTACTS requested, with FINE_LOCATION, WRITE_CONTACTS and AD_ID gone. Contact reads, location fallback and calls were not exercised.

## Wave 1 manifest patches (2026-12-24 UTC)

Added Allow Landscape, Remove QuickSnap Entry Points, Disable Audience Network, Stop Install Referrer, Stop Nearby Scans and Spoof Version, with unit tests (7 of 7 pass). The first five patched the merged 591 APK with no failures and the manifest diff matched intent: 40 portrait locks removed, ACCESS_LOCAL_NETWORK, BLUETOOTH (maxSdk 30) and the install referrer permission removed, referrer and QuickSnap components disabled. Spoof Version was applied in an earlier run but is not in the final diff run.

Limits found on the device (in-place install, app started, no FATAL EXCEPTION): `StartScreenActivity` now has an unspecified manifest orientation but still requests portrait in code, so Allow Landscape needs a DEX hook on `Activity.setRequestedOrientation` to finish the job. The QuickSnap widget providers were already disabled in stock; only the reinstall receiver changed. BLUETOOTH_ADMIN is declared as `uses-permission-sdk-23` and is left alone. The `InstallReferrerFetchJobIntentService` warning also appears without the patch. Rotation could not be exercised on this device because the launcher is portrait-only and the shell rotation setting did not take effect.

## Wave 2 first DEX hooks (2026-12-24 UTC)

Three bytecode patches, found through kzx string and type queries on the stock APK and applied by structure so obfuscated names do not matter:

- Disable Typing Indicator: `TypingIndicatorComposerTextWatcherImplementation` keeps its name. Its only `(CharSequence,int,int,int)V` method schedules the typing send, so it now returns first.
- Hide Read Receipts: `ThreadViewDisableAutoMarkReadParamsMetadata` carries a boolean read by one method outside its own class (`LX/1uQ;->A1l(Bundle)V` in 591). The patch removes the null check, the flag read and the comparison so the path that sets the disable flag always runs. Fails closed unless exactly one site matches the expected layout.
- Allow Landscape (now manifest plus code): every `setRequestedOrientation` call, virtual or super, is replaced with `nop`, including the one in `FbFragmentActivity.A11`. Without the super case `StartScreenActivity` kept requesting portrait.

Device check on the rooted 22081212G: the patched build installs in place, starts with no FATAL EXCEPTION, `StartScreenActivity` now requests UNSPECIFIED and the display went to ROTATION_90 with Messenger in front. Not exercised: that others stop seeing typing, and that chats stay unread on open. Both need a second account, and opening a real chat would change the account's read state.

## Wave 2 inbox hooks (2026-12-24 UTC)

The inbox is built from plugin item suppliers whose class names are not obfuscated. Added Hide Inbox Subtabs, Hide Inbox Promotions (growth prompts and marketplace quick promotion) and Hide Stories Tray. Subtabs and promotions make the single zero-argument `ImmutableList` method return an empty list. The stories tray patch makes the one `(FbUserSession, ?)Z` visibility check in `FriendsInboxUnitItemSupplierImplementation` return false. Each patch fails closed unless exactly one method matches.

Device check (in-place install, rooted 22081212G): no FATAL EXCEPTION, and the stories and notes row at the top of the inbox is gone in a before and after screenshot. Subtabs and promotion cards were not visible on this account before patching, so those two are verified only as applied and not crashing. The earlier read-receipt patch is still not verified with a second account.

## Hide Facebook Button (2026-12-24 UTC)

`FacebookButtonTabButtonImplementation` keeps its name. Its single `(FbUserSession, ?, BulkActionsConfig)Z` method decides whether the top-bar Facebook button shows; the patch makes it return false. Device check: the button is gone from the chat list header, the compose button stays, no FATAL EXCEPTION.

Bottom tabs were investigated and not patched. The tab list reaches `NavigationConfig(ImmutableList, boolean, boolean)` from a lambda switch (`LX/7Ux;->A08` in 591) that reads the layout from mobile config or preferences, and the list elements are `TabTag` objects with no named subclass found. Filtering needs the tab identity, which is not located yet. The compose and Quicksnap toolbar plugin classes only expose constructors, so their visibility logic is elsewhere.

## Bottom tab bar survey (2026-12-24 UTC)

No patch. On the device the bar is five buttons (`android.widget.Button`, content description "<label>, Tab N/5": Chats, People, Meta AI, Notifications, Menu) inside plain `ViewGroup`s, with no named tab bar class. Ruled out:

- `NavigationConfig` (the `navigation.tabbar` model): the list built from server tab ids in `LX/6XM;->A00` only parses ids and falls back to `kotlin.collections.EmptyList`, so it does not drive the Messenger bar.
- `BadgableGlyphView`: used by the title bar, not the bottom tabs.
- `LX/gcs`, `LX/O5t`: a click-surface enum and a Meta AI entry point enum.
- Resource names are stripped (`name removed`), so the label format string cannot be traced by name.

Leads not followed: `onTabBarInsetsChanged(TabBarInsets)` with its callers `LX/SfI` and `LX/3IN`, and the `$floatingTabHeight` captured variable in classes10.dex, which should sit in the floating bar's component code. A runtime hook that hides a tab's view after layout would work without locating the data model, but needs a small extension module and a way to tell the tabs apart.

## Messenger Hide Tab Bar (2026-12-24 UTC)

Opt-in patch + new extension `extensions/messenger` (`MessengerTabBar`). `MessengerApplication.onCreate()V` gets a call that registers activity lifecycle callbacks; on resume (and on every global layout) the view with id `0x7f0b08f6` is set to GONE. Hides the whole bar; individual tabs cannot be addressed.

Correction to the survey above: the "compose_bottom_tab_bar / 0x7f0b0345" view seen in `dumpsys activity top` belonged to another app (FPT Play) that was in front at the time; `0x7f0b0345` in Messenger is a call-control button id. The Messenger bar container is the plain `ViewGroup` `0x7f0b08f6` (bounds 0,2494-1220,2664), found with `uiautomator dump`.

Verified on 22081212G (Android 15) by screenshot: bar gone, no crash (FATAL EXCEPTION count 0). Id is pinned to 591.1.0.72.94 (resource names are stripped); other builds find no view and hide nothing. A gap or leftover inset at the bottom was not seen. Not tested: tablet/landscape, call screen.

## Messenger Settings Screen (2026-12-24 UTC)

New opt-in patch `Messenger Settings Screen` (extension `MessengerSettings` + `MessengerSettingsActivity`). It adds a second launcher icon, "Messenger Patches", with six switches (typing indicator, tab bar, stories row, Facebook button, inbox subtabs, inbox promotions), all default on. Values live in `SharedPreferences` `kzx_messenger_patches`; the app process loads them in `MessengerApplication.onCreate` via `MessengerSettings.init`.

Runtime switch method: `MutableMethod.guard(hook, body)` injects `invoke-static {}, MessengerSettings->hook()Z; move-result v0; if-eqz v0, :kzx_continue; <body>` at index 0 and needs one free local register (the patch fails otherwise). Typing, stories, Facebook button and both inbox suppliers use it; the tab bar extension checks the switch on each layout pass. The patches that depend on it declare `dependsOn(messengerSettingsPatch)`.

Not switchable at runtime (baked at patch time): Allow Landscape (manifest edit), Hide Read Receipts (instructions replaced by `nop`), permission and manifest patches.

Device check on 22081212G: all 16 patches applied, no crash; turning stories and the Facebook button off in the screen brought both back after reopening Messenger while the tab bar stayed hidden. Typing and inbox switches were not exercised.

### Landscape and read receipts as switches (2026-12-24 UTC)

- Allow Landscape: the manifest portrait lock stays removed; each `setRequestedOrientation(I)` call now gets its argument rewritten in place (`invoke-static/range {vN .. vN}, MessengerSettings->orientation(I)I; move-result vN`) so the original call, including `invoke-super`, still runs. The switch returns UNSPECIFIED (-1) while on. A first version replaced the call with a static helper that called `activity.setRequestedOrientation`; that recursed through `FbFragmentActivity` (StackOverflow on start), hence the argument rewrite.
- Hide Read Receipts: the null check and comparison stay; an `invoke-static {flag, target}, MessengerSettings->readFlag(II)I; move-result flag` is inserted after the flag read, returning the compared value (so the comparison falls through to the "disable auto mark read" path) while the switch is on. Registers must be <= 15 or the patch fails.
- Device: landscape off keeps Messenger portrait with the device rotated; on gives ROTATION_90 and UNSPECIFIED. No FATAL EXCEPTION. The read receipt switch was applied and starts cleanly but its effect was not observed (needs a second account).

## Messenger Appear Offline (2026-12-24 UTC)

Opt-in patch with a runtime switch ("Hiện offline", default on). Two hooks, both found by structure, not by obfuscated name, each required to match exactly once:

- The foreground-state encoder (`LX/laL;->AgM(Boolean,Integer,String,List,List)[B`, located by its error string "Failed to serialize foreground state with subscription to thrift payload"): `p1` (`inForegroundApp` of the thrift struct `LX/le8`) is forced to `Boolean.FALSE` while the switch is on.
- The MQTT connect payload writer (`LX/len;->Gqo(LX/lXC;)V`, the only class with fields `makeUserAvailableInForeground` and `isInitiallyForeground`): both fields are set to `Boolean.FALSE` before the struct is written.

Device (22081212G): patch applied, app starts, inbox loads, no FATAL EXCEPTION. Not verified: whether the server now shows the account as inactive. That needs a second account looking at it. Messenger may still show "active" from other paths (for example recent message activity); the in-app Active Status setting is untouched. Risk: delayed push or message delivery when the server thinks the app is in the background.

## Messenger Block Telemetry Services (2026-12-24 UTC)

Manifest-only opt-in patch. Disables five components found by name in the stock manifest: `analytics2.fabric.onefabric.OneFabricUploadAlarmReceiver`, `analytics2.fabric.onefabric.FFAlarmUploadJobService`, `common.errorreporting.memory.service.jobschedulercompat.fbsvc.DumperUploadService`, `messaging.notify.logging.MessagesSystemTrayLogService`, `messenger.app.MessengerInstacrashLoopBugReportService`. Verified `android:enabled=false` on all five in the patched manifest; the app ran 40 s on the device with no crash.

What it does NOT do: the main Graph logging path (`https://graph.facebook.com/logging_client_events`, request dispatch `LX/1fa;->A0B`, thrift uploader behind `PrivacyControlledUploader`) is obfuscated and in-process; no hook was written for it. Falco/analytics uploads that go through `FFJobService` or the HTTP stack are still sent. Not measured: actual traffic before and after (would need a packet capture). Queued logs stay on the device.

Leads for a stronger version: `PrivacyControlledUploader` already carries the app's own "Upload is skipped due to privacy control." exception (`A02`, never read); its delegating `Gnm(LX/4rZ;LX/4PW;LX/4rY;)V` is the upload entry; `Lcom/facebook/acra/BatchUploader;->uploadReports([File)V` is the crash-report upload.

## Messenger Plain Search Bar (2026-12-24 UTC)

Opt-in patch with a runtime switch ("Ô tìm kiếm không có Meta AI", default on). Found from a runtime probe: the chat list search bar is a Litho item whose clickable host carries the view tag `search_bar_button_tag` (`LX/2ix` in 591; component `render` also holds the string `search_bar_tag`). The hint text is the single String field of that component (`A0A`, set by the caller, server-driven: "Ask Meta AI or search"); when it is null or empty `render` falls back to a default string resource ("Tìm kiếm"). The patch inserts `MessengerSettings->searchHint(String)String` after each of the two reads of that field (hint text and accessibility description); it returns null while the switch is on. A `final` field is not written, only the read value is replaced.

Found by structure: the class whose `render` contains `search_bar_tag`, with exactly one non-static String field read exactly twice (other components with the same tag are skipped); exactly one such class is required.

Device: hint shows "Tìm kiếm", the bar still opens search, no crash. Not removed: Meta AI in search results, the Meta AI chat contact, AI summaries (those plugin classes expose no methods).
