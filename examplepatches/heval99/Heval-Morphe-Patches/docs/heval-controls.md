# Patch settings (Heval Controls framework)

Patch settings is an in-app settings screen for patched apps. The user can switch supported
patch features on or off at runtime without patching again. A choice is a saved preference that
the patched code reads, so a change takes effect at once, or after a restart for features read
only at startup.

Users see the name "Patch settings": the Manager patch, the screen title, the Settings row and
every message on screen. The code keeps the internal framework name Heval Controls
(`hevalcontrols` packages and module paths, `HevalSettings`, `HevalControlsActivity`,
`hevalControlsPatch`, the `heval_controls` SharedPreferences file, the
`<package>.hevalcontrols` provider authority and the `HevalControls` log tag), so saved choices
and existing installs are unaffected.

2026-11-03: renamed in the UI from "Heval Controls" to "Patch settings" at the owner's request.
Feature ids, preference keys and the registry format did not change. Manager selections keyed on
the old patch name reset to the default (on).

Status (2026-11-03): Truecaller 26.42.5 ships it. Its "Patch settings" patch (default on) adds a
"Patch settings" row below Help on the main Settings screen, and 20 converted Truecaller patches
are runtime switches (`truecaller/controls/TruecallerControls.kt` and the patches that use
`truecallerControls.featurePatch`), plus five profile menu switches from "Hide profile menu items"
(list in [Truecaller features](#truecaller-features)). Sofascore
26.10.19 ships it too: a "Patch settings" row after Preferences on its Settings screen, with
switches for sports, match tabs, pop-ups, promo sections, animation speed, widget refresh and
three converted patches
(`sofascore/controls/SofascoreControls.kt`; list in [Sofascore features](#sofascore-features)). LinkedIn
4.1.1261 was the first app (an in-app entry row in
the home nav panel and runtime features). It was removed on 2026-10-15 after the test account was
banned, so the LinkedIn names below are examples only. The design study, with alternatives and the
HushMessenger analysis, is kept outside the repo; this page is the developer guide.

## Contents

- [Architecture](#architecture)
- [How a feature answers at runtime](#how-a-feature-answers-at-runtime)
- [Adding Heval Controls to an app](#adding-heval-controls-to-an-app)
- [Feature hook example](#feature-hook-example)
- [Truecaller features](#truecaller-features)
- [Sofascore features](#sofascore-features)
- [FotMob features](#fotmob-features)
- [Flashscore features](#flashscore-features)
- [Samsung Keyboard features](#samsung-keyboard-features)
- [App-specific Java helpers](#app-specific-java-helpers)
- [List settings (pickers)](#list-settings-pickers)
- [What cannot be toggled at runtime](#what-cannot-be-toggled-at-runtime)
- [Crash guard and safe mode](#crash-guard-and-safe-mode)
- [Settings screen](#settings-screen)
- [Registry format](#registry-format)
- [Testing](#testing)
- [Known limits and next steps](#known-limits-and-next-steps)
- [Credits](#credits)

## Architecture

| Part | Path | Role |
|---|---|---|
| Extension | `extensions/hevalcontrols/` | Builds `extensions/hevalcontrols.mpe`: the init provider and the settings screen, plus the bundled core. |
| Core library | `extensions/hevalcontrols/core/` | Plain Android library (not an extension, because it is nested; the settings plugin includes it but does not turn it into an extension). Holds the engine, the registry codec and the crash-guard logic, with JVM unit tests. |
| Patch helpers | `patches/src/main/kotlin/app/template/patches/shared/hevalcontrols/` | `hevalControlsPatch(...)` (the host patch), `featurePatch(...)`, `HevalFeature`, the registry encoder and the gate helpers. |

Java classes (package `app.template.extension.hevalcontrols`):

| Class | Purpose |
|---|---|
| `HevalSettings` (core) | The engine. `isEnabled(String)` is the hot path that every hook calls. |
| `Registry`, `RegistryCodec`, `Feature` (core) | Hold the feature list that the patch writes at patch time, and decode it. |
| `CrashGuard` (core) | Counts quick crashes at startup and turns on safe mode. |
| `OptionIcons` (core) | Builds emoji flags for list pickers (see [List settings](#list-settings-pickers)). |
| `PrefsStore`, `Store`, `AppContext` (core) | Store choices in SharedPreferences, and provide the context and process helpers. |
| `InitProvider` | A non-exported ContentProvider that starts the engine and the crash guard before `Application.onCreate`. |
| `ui.HevalControlsActivity`, `ui.Views`, `ui.Palette`, `ui.Diagnostics` | The settings screen, with every view built in code. |
| `ui.ListPicker`, `ui.OptionImageLoader`, `ui.ImageRefresh` | The picker of a list setting, and the loader and cache of its option images (see [List settings](#list-settings-pickers)). |
| `ui.Profiles`, `ui.CalmMode` | Saved profiles, and the Calm mode decision (see Calm mode below). |

The extension is pure Java (minSdk 23, no androidx, no kotlin-stdlib, no resources). An `.mpe`
is a single dex file. Its resources and manifest are discarded, so every string and colour lives
in code, and the patch adds the manifest entries.

There is only one copy of the core in the app. Only the host patch calls
`extendWith("extensions/hevalcontrols.mpe")`. An app-specific extension must depend on
`:extensions:hevalcontrols:core` with `compileOnly`, never `implementation`. The patcher merges
duplicate classes with "first copy wins", so a second copy built from a different revision would
be silently ignored.

## How a feature answers at runtime

`HevalSettings.isEnabled("<id>")` returns `true` only when the patched behaviour should run.
`false` always means stock behaviour. The rules, in order:

1. **Before the engine has started** (no context yet, for example inside
   `Application.attachBaseContext`): it returns the feature's registered default, and does not
   cache that answer. The engine starts in `InitProvider.onCreate`. If a hook runs first, the
   engine starts lazily through `ActivityThread.currentApplication()`.
   **Before the first unlock** (2026-11-14): a direct-boot-aware host (Samsung Keyboard's
   `HoneyBoardService`) can run before credential-encrypted storage exists. While
   `UserManager.isUserUnlocked()` is false (API 24+, checked at most once a second), `init` publishes
   nothing and every answer is the registered default; the engine starts on the first call after
   unlock. Before this, a hook running on the lock screen saved a failed snapshot and every
   switch stayed at stock until the process died. Unlocked processes are unchanged. Two
   consequences: until the first unlock the user's saved choices are not read (the defaults apply
   on the lock-screen keyboard), and a process that started locked does not arm the crash guard
   (the next, unlocked process does).
2. **Engine failure** (the settings could not be read), **global pause** or **safe mode**: it
   returns `false` for every feature.
3. **Unknown id**, an unsupported registry, or a **dependency** that is off, missing or cyclic:
   it returns `false`.
4. Otherwise it returns the user's saved choice, or the registered default.
5. **Any exception**: it returns `false`.

"Fail-open" here means the app keeps working and falls back to stock behaviour. It never means
that a modification is forced on.

The hot path does no file IO and no allocation. It reads one `volatile` reference to an
immutable snapshot, then does one `HashMap` lookup. The snapshot is rebuilt on every change by a
SharedPreferences listener. That listener is held strongly, because SharedPreferences keeps its
listeners in a `WeakHashMap`.

Storage is the private SharedPreferences file `heval_controls`, with these keys:

| Key | Holds |
|---|---|
| `f.<id>` | A feature choice (boolean). |
| `l.<id>` | A list feature's picked keys (string set; missing or empty = stock). See [List settings](#list-settings-pickers). |
| `o.<id>` | A list feature's seen options (string set of `key TAB label`, at most 500). |
| `_paused` | The global pause. |
| `_safe_mode` | Safe mode. |
| `_theme` | The theme: `system`, `light`, `dark` or `amoled`. |

Writes use `commit()`, so a restart or a crash cannot lose them. Crash-guard records are separate
`AtomicFile`s in `filesDir/heval_controls/`.

## Adding Heval Controls to an app

1. **Create the host**, once per app, in `patches/.../<app>/controls/<App>Controls.kt`. The
   example uses LinkedIn names (the real file also passes its entry-point patch, see step 3).

   ```kotlin
   package app.template.patches.linkedin.controls

   import app.template.patches.shared.Constants.COMPATIBILITY_LINKEDIN
   import app.template.patches.shared.hevalcontrols.hevalControlsPatch

   internal val linkedInControls = hevalControlsPatch(COMPATIBILITY_LINKEDIN)

   // Expose the host patch, so Manager lists "Patch settings".
   @Suppress("unused")
   val linkedInHevalControlsPatch = linkedInControls.patch
   ```

   The host patch adds the provider and the activity to the manifest, merges the `.mpe`, and in
   `finalize` writes the registry, the bundle version and the patched app version into
   `Registry`. It is available on every installer, Root Mount included (see
   [Known limits](#known-limits-and-next-steps) for what a mount install loses).

2. **Write each feature as its own named patch** with `featurePatch`. That patch depends on the
   host, runs your edits, and registers the feature only after every edit has succeeded:

   ```kotlin
   @Suppress("unused")
   val hidePromotedPostsPatch = linkedInControls.featurePatch(
       HevalFeature(
           id = "linkedin.hide_promoted",
           name = "Hide promoted posts",
           description = "Removes promoted posts from the feed.",
           category = "Feed",
           default = true,              // keep today's behaviour for converted patches
       ),
   ) {
       // Validate every hook site first, then edit.
       val method = PromotedVisibleFingerprint.method
       method.hevalReturnEarly("linkedin.hide_promoted", false)
   }
   ```

   Every row is listed under a home category of the screen (Screens and content, Privacy, ...). The
   patch takes it from the section title (`category`) through `HevalGroup.BY_CATEGORY`, or from the
   feature's own `group`. A section title missing from that table makes "Patch settings" fail at patch
   time, so add a new title there (or set `group`) when you introduce it; "Feed" above would need
   `"Feed" to HevalGroup.CONTENT`.

   Patches that cannot be switched at runtime can still be listed. Register them with
   `buildTimeOnly = true`, and they show as "Applied at patch time".

   A feature patch `dependsOn` the host, so selecting any converted patch also applies "Patch
   settings". The host is selected by default; deselecting it in Manager while a converted patch
   is selected still applies it. It also means a broken host anchor (for Truecaller, the Settings
   entry point) makes every converted patch fail loudly, not only the host.

3. **Add an entry point.** This is per app. A menu-row hook calls
   `HevalControlsActivity.canOpen(Context)` and, when it returns true,
   `HevalControlsActivity.open(Context)` (or starts the activity by class name). The activity is
   `exported="false"`, so only the app itself can open it. Pass the unnamed entry-point patch to the
   host, `hevalControlsPatch(COMPATIBILITY_X, dependencies = setOf(entryPatch))`, so the entry is
   always part of "Patch settings". Truecaller's entry (`truecaller/controls/TruecallerControls.kt`
   and `HevalControlsEntry` in `extensions/truecaller`) adds a row styled like Help right after it
   on the main Settings screen.
   When the activity is not registered (Root Mount), pass the app's stock non-exported host with
   `mountHost = "com.example.app.SomeStockActivity"`. The patch validates that activity (not
   exported, no filter, opaque theme, standard launch mode) and adds an `instantiateActivity`
   override to the manifest's `AppComponentFactory`; `canOpen` then returns true once that factory
   has armed the hook (API 28+, factory present in the manifest) and the host still resolves through
   `PackageManager`, and `open` starts the host with the private action. Without a host, or on
   API 26/27, the entry must stay hidden. If starting the screen fails, it logs and shows a short
   toast.

4. **Smoke test.** Assert that the extension classes are in the emitted dex, that the
   `Registry.encoded()` string equals `HevalRegistryCodec.encode(...)` of the expected features,
   and that each gated method starts with the gate. Also assert the provider (authority
   `<package>.hevalcontrols`, `exported=false`, `initOrder=1000`) and the activity
   (`exported=false`) in the decoded manifest. `HevalControlsPatcherTest.kt` shows all of these
   assertions.

Feature ids must match `^[a-z][a-z0-9_.]{0,63}$`. Use the form `<app>.<feature>`. Never rename a
shipped id: it names the user's saved choice.

## Feature hook example

`addHevalGate` inserts the gate: while the feature is on, the patched path runs, and the original
code after it is the stock path. `addHevalStockPath` is the inverse, for code the patch generated
itself (a helper method that exists only in the patched app): while the feature is off, the given
stock path runs and must end with a return, throw or goto; while it is on, execution falls into the
original (patched) code. Truecaller's Hide Blocking tab, Show caller number in call log and Fix T9
contact search use it at index 0 of their own helpers. The `hevalReturnEarly` and
`hevalReturnNull` helpers wrap `addHevalGate` for the three common shapes:

| Helper | Method shape | Patched path |
|---|---|---|
| `hevalReturnEarly(id)` | `void` | Returns at once (`return-void`). |
| `hevalReturnEarly(id, value)` | `boolean` | Returns `value`. |
| `hevalReturnNull(id)` | Returns an object | Returns `null`. |

For example, `isPromotedVisible()Z` with `hevalReturnEarly("linkedin.hide_promoted", false)`
becomes:

```smali
.method public final isPromotedVisible()Z
    .registers 3
    const-string v0, "linkedin.hide_promoted"
    invoke-static/range {v0 .. v0}, Lapp/template/extension/hevalcontrols/HevalSettings;->isEnabled(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :heval_stock
    const/4 v0, 0x0
    return v0
    :heval_stock
    # original body, untouched
    iget-boolean v0, p0, Lcom/linkedin/...;->a:Z
    return v0
.end method
```

How the scratch register is chosen:

- At index 0 the gate uses `v0`, because nothing is live at method entry. The method must have at
  least one local register.
- At another index, pass `register =`, or the helper uses morphe-patches-library's
  `findFreeRegister`.
- The helper refuses parameter registers, and it refuses to insert before a `move-result`.
- The invoke is `/range`, so registers above v15 work.

Any other edit can use `addHevalGate` with your own patched path:

```kotlin
method.addHevalGate("app.feature", index = 0) { v -> "return-void" }

// A generated helper whose body is the patched behaviour: while off, return the stock answer.
helper.addHevalStockPath("app.feature") { v -> "return-void" }
```

Two more shapes keep a stock path where the original patch removed or overwrote code:

- `addHevalSkip(id, index, target)` jumps from `index` to `target` while the feature is on
  (`if-nez` on the isEnabled result) and falls through to the original code while it is off. Use it
  instead of removing an instruction (Disable call button haptics keeps each haptic dispatch and
  jumps over it) or instead of an unconditional `goto` (the LazyColumn item skips of Hide frequently
  called contacts and Hide important senders). The scratch register comes from `findFreeRegister`,
  so pick an `index` whose own code already reaches `target`.
- `MutableClass.addHevalValueHelper(id, name, type) { v -> ... }` adds a static `(T)T` helper (`Z`,
  `I` or `F`) that returns its argument unchanged while the feature is off, and
  `MutableMethod.filterThroughHevalHelper(index, register, helper)` passes a register through it
  (`invoke-static/range`, `move-result`). Use it where the patch forced or changed a value in place
  (`const/4 vX, 0x0` before a branch or a store, `neg-float`): the site needs no free register.

```smali
# Restore classic call log: the "featureFavouriteContacts" result before the swipe guard
invoke-virtual {v1}, Lgj9;->a()Z
move-result v1
invoke-static/range {v1 .. v1}, Lz78;->morpheClassicCallLogSwipe(Z)Z   # false while on, v1 while off
move-result v1
if-nez v1, :cond_43
```

The usual rules still apply (AGENTS.md):

- Gate only concrete methods (`implementation != null`).
- Use `.method`, not `methodOrNull`, for mandatory anchors.
- Gate every overload that matters.
- Use stable anchors.

## Truecaller features

Truecaller 26.42.5 (2026-11-03). Every converted switch defaults on; its Manager patch keeps its
name, description and default. The switches marked "off" (the profile menu rows, Hide inbox cards, Tap call history to call, and since
2026-11-23 Swap call answer and decline buttons) start off. A shipped id is never renamed.

Default review (owner 2026-11-23, "update recommended default settings"; quick-hide actions must be off by
default): `truecaller.swap_call_buttons` now registers off, because swapped buttons nobody asked for can cost a
declined or answered call (its Manager default was already off). A registered-default change only reaches users
with no saved choice for that switch; "Reset all to defaults" applies it, and a choice saved earlier stays.

| Feature id | Patch | Restart | Gated sites |
|---|---|---|---|
| `truecaller.hide_promotions` | Hide promotions | yes | toggle overrides, referral context gate at index 0 (answers false), FeedbackItemView.DisplaySource shouldShowShare / shouldShowInviteFriends at index 0 (answer false, 2026-11-16) |
| `truecaller.disable_nags` | Disable nags | no | toggle overrides, the caller ID banner check, and the three cooldown reads of the missed-call and Do Not Disturb call-log promo cards (extension `NagPromos`); description: hides default app, permission, survey and profile reminders and the call log promo cards |
| `truecaller.disable_who_viewed_me` | Disable Who viewed me (off) | no | toggle override |
| `truecaller.disable_auto_launch` | Disable auto-launch | no | toggle override |
| `truecaller.disable_update_prompts` | Disable update prompts | no | gates at index 0 |
| `truecaller.hide_assistant_tab` | Hide Assistant tab | yes | gate at index 0 (answers false) |
| `truecaller.hide_scam_feed` | Hide Scam feed | yes | gate at index 0 (answers false) |
| `truecaller.hide_blocking_tab` | Hide Blocking tab | yes | its tabs helper (stock path) |
| `truecaller.hide_family_button` | Hide family button | yes | toggle override |
| `truecaller.show_caller_number` | Show caller number in call log | no | its subtitle helper (stock path) |
| `truecaller.fix_t9_search` | Fix T9 contact search | yes | its refresh helper (stock path) |
| `truecaller.hide_after_call_contacts` | Hide after-call screen for contacts | no | toggle overrides, the seven phonebook config getters, and the saved-contact tests of the after-call rules also accept a number Android's contacts lookup finds (needs the Contacts permission), plus an entry hook in the after-call rules that answers false for a saved contact (missed calls only with the next switch); the two `*PbMissed` config getters answer DO_NOTHING only with the next switch too |
| `truecaller.hide_after_call_missed_contacts` | Also hide after-call for missed calls from contacts (off by default; depends on `truecaller.hide_after_call_contacts`) | no | read by the entry hook of the after-call rules and by the two `*PbMissed` config getters (default-dialer full-screen path) |
| `truecaller.hide_business_media` | Hide business media | no | toggle overrides, screen entry gate, media helper |
| `truecaller.hide_messages_tab` | Hide Messages tab | yes | its tabs helper, default tab getter, selectTab, bar helper |
| `truecaller.hide_premium_tab` | Hide Premium tab | yes | its tabs helper, Settings `isPremiumItemVisible` store (value helper) |
| `truecaller.hide_you_tab` | Hide You tab | yes | the tab assembler's You tab switch (index 0, answers false), so the search bar avatar and the profile screen return |
| `truecaller.restore_classic_call_log` | Restore classic call log | yes | toggle override, swipe guard (value helper) |
| `truecaller.hide_call_log_filters` | Hide call log filters | yes | filter row composable and filter setter (index 0) |
| `truecaller.hide_frequent_contacts` | Hide frequently called contacts | no | LazyColumn item skip |
| `truecaller.floating_navigation_bar` | Floating navigation bar | yes | one `install` call right after the bottom bar is created; off by default, needs Android 12L+ |
| `truecaller.hide_inbox_categories` | Hide inbox categories | no | the Messages tab list builder skips the Categories tiles while Recents is not empty; off by default |
| `truecaller.hide_important_senders` | Hide important senders | no | LazyColumn item skip |
| `truecaller.hide_surveys` | Hide surveys | no | survey eligibility check at index 0 (answers false; covers details view, block and after-call surveys, 2026-11-18) |
| `truecaller.hide_inbox_cards` | Hide inbox cards (off) | no | carousel skip in the Messages inbox builder |
| `truecaller.tap_call_history_to_call` | Tap call history to call (off) | no | ItemClick case of the call log event dispatcher (gate before the selection branch) |
| `truecaller.disable_call_button_haptics` | Disable call button haptics | no | haptic dispatch skips, drag progress (value helper) |
| `truecaller.swap_call_buttons` | Swap call answer and decline buttons (off) | no | offsets and call style check (value helpers), notification layouts |
| `truecaller.hide_profile_premium_banner` | Hide profile menu items (off) | no | row state renderers (Enabled -> Disabled helper) |
| `truecaller.hide_profile_fraud_insurance` | Hide profile menu items (off) | no | MenuItemUiState isVisible store (row helper), empty-group drop |
| `truecaller.hide_profile_watch` | Hide profile menu items (off) | no | MenuItemUiState isVisible store (row helper), empty-group drop |
| `truecaller.hide_profile_invite` | Hide profile menu items (off) | no | MenuItemUiState isVisible store (row helper), empty-group drop |
| `truecaller.hide_profile_connect` | Hide profile menu items (off) | no | MenuItemUiState isVisible store (row helper), empty-group drop |
| `truecaller.hide_profile_help` | Hide profile menu items (off) | no | MenuItemUiState isVisible store (row helper), empty-group drop |

The six profile menu switches (#120, Fraud insurance #252) come from one opt-in patch, "Hide profile menu items", and
start off, so the menu (the screen the profile picture opens) is stock until the user hides a row.
The menu builds its rows each time it opens, so a change shows the next time it opens. Each row
switch makes the row's MenuItemUiState invisible, which the menu already filters out; while any of
them is on, a section left without rows is dropped so no divider is left behind. The Premium banner
switch makes the banner's row state (titled "Premium member" or "Upgrade to Premium") the Disabled
state, which draws nothing. The Settings screen's Wear OS row is still "Hide Wear OS settings".

Added 2026-11-08 (Truecaller 26.43.5, smoke test only): Hide promotions also makes the per-context
referral gate answer false, so no referral entry point shows (most of its keys are read from
server-written SharedPreferences, which toggle overrides cannot reach). Disable nags also covers the
invalid-profile reminder ("featureInvalidProfileNotification"). Disable Who viewed me is opt-in and
starts off: it reads "featureWhoViewedMe" as off, which stops the app reporting your views of other
profiles and removes the feature; "No profile view notifications" only silences the notification.

Added 2026-11-26 (Truecaller 26.45.5, smoke test and CLI only; no new switch): Disable nags also hides the
Settings banner "Set Truecaller as your default caller ID app" (#166) by making the banner picker's
default caller ID check answer false, so the other banners show as stock; Hide promotions also reads
"featureVerifiedBusinessAwareness" and "featureBizPriorityCallAwareness" as off, which removes the
"Introducing Verified Business Caller ID" announcement sheet and its call log card (#153).

Hide inbox cards (#150, 2026-11-12, Truecaller 26.44.6, smoke test and CLI only) is opt-in and
starts off, category Promotions & nags, no restart. The Messages inbox is a Compose list whose
builder emits the fraud onboarding, override category and "filtering messages" banners, then one
card carousel (BannerItem objects of 11 types), then the sync state and mark-all-as-read banners
and the conversations. The carousel sits behind an `ArrayList.isEmpty()` check on the banner list
filtered by the current filter and `isCleared()`; `addHevalSkip` before that `if-nez` jumps over
the carousel (spacer, item keyed 1111111, spacer) while the switch is on, so nothing else in the
inbox changes. The patch pins exactly one item helper call inside the skipped block and checks
that it takes the boxed key, so a build that adds another item to the carousel fails the patch.
Every card type goes with it: the notification-permission, passcode-lock, urgent-message,
update-app and advanced-block cards, the Inbox cleaner cards (OTP, offer, spam, fraud) and the
low-spam-protection warnings. None of the 11 types is a default-SMS-app or core-permission
prompt, but the notification-permission card and the spam protection warnings are hidden too.
The switch is read each time the list rebuilds. `skipLazyListItem` is not used because the item
key is an Integer.

Tap call history to call (#158, 2026-11-14, Truecaller 26.44.6, smoke test and CLI only) is opt-in
and starts off, category Call log & search, no restart. The revamped call log sends every row event
(ItemClick, LongClick, DeleteClick, PrimaryActionClick, AvatarClick) to one R8-merged Function1
dispatcher. In its ItemClick case the view model's selection check (true ends the case) runs
before the profile is opened by building ViewProfile. Before the `if-eqz` on that result, the patch
adds: stay on the stock branch when selecting; otherwise, while the switch is on, call the view
model's `(String id, boolean video)` call method with `(id, false)` (the one the call button
uses, so the SIM choice and the voicemail callback report are the same) and jump to the branch's
selection path, so ViewProfile is not built. A row without an entry or number does nothing, as in stock.

Hide call log filters is marked restart because its row is a composable: an open call log screen
keeps the row it composed until the screen composes it again. Swap call answer and decline buttons
also has a resource part. It cannot be switched in place, so the patch adds swapped copies of the
notification layouts (`<name>_heval_swapped`) and leaves the stock ones untouched. The notification
class asks `SwapCallButtons.layout(int)` in `extensions/truecaller` for each layout id: the copy's
id (found by name at runtime, because the patcher assigns new resource ids when it encodes) while
the feature is on, the stock id while it is off.

Not converted: Disable ads, Disable telemetry, Disable contact upload, Enable Premium, GmsCore
support, Spoof signature, Hide Wear OS settings and Use SMS for verification codes.

## Sofascore features

Sofascore 26.10.19 (2026-11-03). Unlike Truecaller, most Sofascore patches hold several
switches: each switch is registered only when its anchor exists in the app. Switches marked
"off" start off, so the app is stock until the user turns them on.

| Feature id | Patch | Default | Restart | Gated sites |
|---|---|---|---|---|
| `sofascore.hide_sport_<slug>` (25, `-` as `_`) | Hide sports | off | yes | sport_order queries (`filterSportOrders`, `filterSportNames`), home sport getter (`visibleSport`) |
| `sofascore.hide_ai_insights` | Hide AI insights | on | no | EventHeadFlags `getAiInsights` (flag and not switch) |
| `sofascore.hide_tab_<tab>` (commentary, crowdsourcing, media, graphs, standings, cup_tree, matches) | Hide match tabs | off | no | EventHeadFlags getters, the match page tab check (`isEventTabHidden`) |
| `sofascore.hide_modal_{match_of_the_week, remove_ads, promotion, weekly_challenge, survey, propose_follow}` (one switch per pop-up, six in all) | Hide promo pop-ups | on | no | modal queue enqueue and evaluator (`hideModal`); all six are Calm |
| `sofascore.hide_main_tab_{favorites, feed, fantasy, games, featured}` (5) | Hide main tabs | off | yes | the main screen's bottom tab list (`MAIN_TAB_NAMES` enum; the sport tab has no switch; Manager patch default off) |
| `sofascore.hide_match_chat` | Hide match chat | on (Manager patch, default off) | no | the chat button's motion helper at index 0 and its visibility sets (`hideChatButton`), match and league pages |
| `sofascore.turn_off_video_autoplay` | Turn off video autoplay | off (Manager patch, default off) | no | the embedded player's load-or-cue helper: its autoPlay argument goes through a `(Z)Z` value helper that answers false while on, so the video is cued, not loaded |
| `sofascore.hide_promo_<id>` (5 Remote Config keys since 2026-12-14) | Hide promo sections | off | yes | Remote Config boolean getter (`hidePromoSection`); world_cup, nba, sfl, utr, sevilla_marseille, afcon_tab, popular_players and world_cup_calendar removed 2026-12-14 (event over or already covered by Block marketing notifications / Hide main tabs) |
| `sofascore.hide_betting_content` | Hide betting content | on | no | its forced values |
| `sofascore.hide_gambling_popup` | Hide gambling warning pop-up | off (Manager patch, default off) | no | the Spanish responsible-gambling dialog's show method (static void(Context), index 0, `hevalReturnEarly`); opt-in because it is a regulatory notice (2026-11-26, issue #189) |
| `sofascore.block_marketing_notifications` | Block marketing notifications | on | no | its dismiss, keep-gone and in-app message sites |
| `sofascore.block_promo_alerts` | Block marketing notifications | on (Calm) | no | FCMListenerService.onMessageReceived at index 0 (`PromoAlerts.blocksPush`: the "notification" JSON's `open.target` is subscriptions, survey, ticket-selection, weekly-challenge-leaderboard, fantasy-competition(-create), sofascore-season, featured-tournament, historical-season or pots-*; data-only messages pass; chained with Spoiler-free's gate), EventAiInsightsAlarmReceiver.onReceive (the local Pro offer reminder, `hevalReturnEarly`); it also blocks fantasy, weekly challenge and ticket alerts, which some users may want; depends on "Block marketing notifications" (2026-11-29) |
| `sofascore.hide_tv_channels` | Hide TV channels | off | no | the Details module adder's list (`DetailModules.filterModules`, drops TV_CHANNELS; read when the page builds) and the quick link builder's entries (`filterQuickLinks`, drops TV_SCHEDULE) (2026-11-29) |
| `sofascore.hide_predictions` | Hide predictions and challenges | off | no | the same two hooks (PREDICTIONS module, PICKEM quick link); WeeklyAlarmReceiver.onReceive returns, the WeeklyChallengeWorker "notifications on" check answers false (2026-11-29) |
| `sofascore.skip_tips` | Skip tips | on (Calm) | no | every `SharedPreferences.getBoolean` read of PREF_SHOW_LEAGUES_TOOLTIP, PREF_SHOW_WEEKLY_STREAK_TOOLTIP and TENNIS_SWITCHER_TOOLTIP_SHOWN (`tipWanted`, answers false; despite its name the tennis key means "tooltip pending": default true, true posts the tooltip and the app then writes false); the "got it" writes are left alone (2026-11-29) |
| `sofascore.hide_promo_air_cash` | Hide promo sections | off | yes | The text key air_cash_promotion (`hidePromoText`: getString answers "") (2026-11-29; its afcon_tab, popular_players and world_cup_calendar siblings were removed 2026-12-14) |
| `sofascore.hide_popup_{translate, sign_in}` | Hide promo sections | on (Calm) | yes | chat_translate_showDialog (false leaves the chat translate prompt to admins) and social_sign_in_prompt_countries (empty: no country shows the sign-in prompt) through the same Remote Config gates (2026-11-29) |
| `sofascore.disable_rating_prompts` | Disable rating prompts | on | no | its forced value |
| `sofascore.animations_off` | Animation speed | off | yes | `AnimationSpeed.init` first in ReleaseApp.onCreate, every app call to `Settings.Global.getFloat` (`AnimationSpeed.getFloat`) |
| `sofascore.animations_fast` | Animation speed | off | yes | the same sites |
| `sofascore.slower_widget_refresh` | Slower widget refresh | off | yes | widget refresh interval, in minutes (`widgetRefreshMinutes`) |
| `sofascore.hidden_countries` (list) | Hide countries | off | yes | SportCategoriesResponse.getCategories (`filterCategories`), CategoriesForDateResponse.getCategories (`filterCategoryWrappers`), SearchResponse.getResults (`filterSearchResults`), the sportLiveEvents and getIndexedEventsPage request returns (`filterEventList`), the categoryScheduledEvents request return (`filterCategoryEvents`), seeds by `CountryFilter.init` at the end of ReleaseApp.onCreate |
| `sofascore.hidden_competitions` (list) | Hide competitions | off | yes | the same shared sites minus the leagues list, plus UniqueTournamentGroupResponse.getUniqueTournaments (`filterUniqueTournaments`); icons by `CompetitionFilter.init` (called from `CountryFilter.init`) |
| `sofascore.quick_hide` | Hide countries or Hide competitions (no patch of its own) | off | no | LeagueActivity onCreateOptionsMenu and its (UniqueTournament)V method (index 0 gates, chained with Spoiler-free's: `addLeagueItems`, `onLeague`); the Leagues tab's country row binder start, not gated (`onCountryRow`, reads the switch on every bind) (2026-11-23) |
| `sofascore.spoiler_free` | Spoiler-free mode | on | no | EventActivity and LeagueActivity onCreateOptionsMenu (`addMatchItem`, `addCompetitionItem`) and their (Event)V / (UniqueTournament)V methods (`onMatch`, `onCompetition`), and the tab builder's Event (`onHeadData`, read in Java, 2026-11-23); master of the seven rows below |
| `sofascore.spoiler_notifications` | Spoiler-free mode | on | no | FCMListenerService.onMessageReceived (`blocksPush`; the full-time push passes unless `spoiler_keep_final`) |
| `sofascore.spoiler_lists` | Spoiler-free mode | on | no | EventListScoreTextView.setText (`scoreText`), the match row binder's start (`markRow`); read in Java: the search row binder's return (`maskSearchScore`, 2026-11-23) |
| `sofascore.spoiler_widget` | Spoiler-free mode | on | no | the widget row builder's return (`maskWidgetRow`) |
| `sofascore.spoiler_match_page` | Spoiler-free mode | on | no | read in Java (2026-11-29: also the Details module adder's list, `DetailModules.filterModules` drops the momentum, form, aggregate, shootout, summary, best-player and graph modules of a hidden page; they return after the page is reopened): every match header setEvent start (`onHeader`), the header base's setResultView (`onResultView`), setFootballGoals (gate, `hidesHeaderGoals`), the Details module base's setVisibility (`moduleVisibility`), the period score tables' and points graph's binds (`maskModule`), the share header bind (`maskShareHeader`) (2026-11-22); the tab builder (`filterTabs`), navigateToTab (`blocksTab`), the incidents adapter fill (`incidents`), the period groupings (`clearIfHidden`) and the share modal's incident reads (`shareIncidents`) (2026-11-23) |
| `sofascore.spoiler_standings` | Spoiler-free mode | on | no | `StandingsResponse.getStandings` and `CupTreesResponse.getCupTrees` returns (`SpoilerStandings.standings` / `cupTrees`): a table or knockout tree is dropped while a marked match of its competition is live, and after full time only with `spoiler_keep_final`; Calm mode |
| `sofascore.spoiler_keep_final` | Spoiler-free mode | off | no | no gate of its own: read by the shared decision `SpoilerFree.hidesScore` (lists, Compose rows, widget, match page) and the push rule; off = a marked match shows its score (and its full-time push) once its status is `finished` (2026-11-22) |
| `sofascore.spoiler_events` (list) | Spoiler-free mode | off | no | read by every spoiler hook; filled by the match page item |
| `sofascore.spoiler_competitions` (list) | Spoiler-free mode | off | no | read by every spoiler hook; filled by the competition page item |
| `sofascore.keep_screen_on` | Keep screen on | off | no | EventActivity `onResume()V` and `onPause()V` (index 0, `ScreenCalm.keepScreenOn` / `releaseScreen`) |
| `sofascore.clean_share_links` | Clean shared links | on | no | the image share helper's text argument (`ShareLinks.cleanShareText`), the four `appendQueryParameter` calls of the highlight link builder (`ShareLinks.appendQueryParameter`) |
| `sofascore.disable_screenshot_prompt` | Disable screenshot prompt | on | no | every `SharedPreferences.getBoolean` read of `PREF_SCREENSHOT_DO_NOT_SHOW_AGAIN` (`ScreenCalm.screenshotPromptHidden`) |
| `sofascore.open_links_in_browser` | Open links in browser | off | no | the static `(Context, String)V` Custom Tabs opener (gate after the stock data-sharing opt-out early return, `ExternalLinks.open`: the default browser by package like the stock fallback, never the chooser or Sofascore; stock code when it answers false) (2026-12-01) |
| `sofascore.time_24_hour` | 24-hour time | off | no | every app call to `DateFormat.is24HourFormat(Context)` goes to `HourFormat.is24HourFormat`, which answers true while on (2026-12-01) |
| `sofascore.start_sport_{football, basketball, tennis, ice_hockey, volleyball, handball, baseball, american_football, cricket, motorsport, rugby, mma, esports}` (13, one "Start sport" choice) | Start sport | off (Normal) | yes | `StartSport.take()` runs at the top of the home sport getter (the one static (Context)String holding `PREF_HOME_SPORT_V2`); the first answer per process goes into the getter's static String cache (the one the stock code reads first and the sport setter writes), so the main screen opens that sport on a cold start (seeded only while the cache is still null: a sport from a notification, deep link or restored state wins, and once the process is alive the cache holds the user's last sport) and later user changes work as stock. The sport chip row selection (`sport_order.isSelected`) is not runtime-checked. A choice hidden by Hide sports gets no answer. Static only, runtime NOT_RUN (2026-12-01) |
| `sofascore.date_order_{day, month, year}` (3, one "Date order" choice) | Date order | off (Normal) | yes | the app's one date skeleton lookup (static (String, Locale)String around `DateFormat.getBestDateTimePattern`) gets `DateOrder.locale(locale)`: en-GB, en-US or sv-SE order while a choice is on, so skeleton dates ("MMMd", "yMMdd") change order. "Year first" (sv-SE) only changes numeric dates that include a year; text-month dates and dates without a year look like Day first (CLDR reasoning, not tested). Dates built from literal SimpleDateFormat patterns (80 call sites) are not covered; month and day names stay in the phone's language. Static only, runtime NOT_RUN (2026-12-01) |
| `sofascore.competition_tab_{details, matches, standings, knockout, stats}` (5, one "Default competition tab" choice) | Default competition tab | off (Normal) | no | LeagueActivity.onCreate index 0 (`PageTabs.onCreate`: notes a page created without saved state) and the season observer (the onChanged holding "initialTab", "basketball", "football") where the initialTab extra turned out null: `PageTabs.competitionTab` answers the chosen tab once for a fresh page, and it is used only when the page's tab list has it (the adapter's own indexOf); otherwise the stock sport default (Details for football and basketball, Matches otherwise). Deep links with a tab and restored pages stay stock. Static only, runtime NOT_RUN (2026-12-18) |
| `sofascore.team_tab_{matches, standings, squad, top_players, statistics, media}` (6, one "Default team tab" choice) | Default team tab | off (Normal) | no | TeamActivity.onCreate index 0 (`PageTabs.onCreate`) and right after it stores the INITIAL_TAB extra in its field: with no extra, `PageTabs.teamTab` writes the chosen tab into the field only (the register keeps the extra for the stock Player stats check); the page selects it when the head flags arrive if the team has the tab, else stays on its first tab as stock. Details is the stock first tab, so it is not offered. Static only, runtime NOT_RUN (2026-12-18) |
| `sofascore.hide_card_{compare_teams, team_form, head_to_head, featured_players, community_corner, tennis_ranking, offer_banners}` (7) | Hide match cards | off | no | the Details module adder's list (`DetailModules.filterModules`, the same hook as Hide TV channels), by module enum name: COMPARE_TEAMS, COMPARE_TROPHIES, TENNIS_COMPARE, MMA_COMPARISON_INFO / TEAM_FORM, MMA_PREMATCH_FORM / PREMATCH_H2H / FEATURED_PLAYERS / EDITOR_COMMUNITY_CORNER / TENNIS_RANKING / NBA_BANNER, PROMOTION_BANNER, TORNEO_BANNER, OFFERS_BANNER; a renamed module is kept, a switch is registered only while the enum has one of its names; read when the page builds its modules. What each module shows is read from its name, not seen on screen. Static only, runtime NOT_RUN (2026-12-18) |
| `sofascore.compact_match_lists` | Compact match lists | off | build-time only | `res/layout/list_event_row.xml` (read-only "Applied at patch time" row) |
| `sofascore.glass_navigation_bar` | Glass navigation bar | on (Manager patch, default off) | no | the bottom pill's and round first-tab button's background colour (`tint`): a dark grey surface (dark theme or AMOLED black) gets 90% opacity, light and saturated colours stay stock (2026-11-29) |
| `sofascore.glass_navigation_bar_blur` | Frosted glass | off (needs Glass navigation bar) | no | opt-in (2026-12-18; CLI apply without -f + whole-APK comparison PASS 2026-12-18 (frozen smoke bundle fa1777c2); emulator 2026-12-18 (bundle 75d844a3): light-theme blur visible (button-area std 19 vs 2.8 tint-only), aligned within 1 px, follows scrolling and day-page swipes, no failure report; dark theme one screenshot (aligned ~1 px), the emulator died on the theme toggle (emulator fault)): the pill's and button's shadow call goes through `FrostedGlass`; on Android 12L+ a 10 dp blur (saturation 1.5) of the ViewPager2 page is drawn under a clearly translucent grey surface (35% dark, 40% light; the first look, 62%/72% over 24 dp, was nearly flat on the emulator); until the blur is recorded the opaque stock colour is painted under the surface; below 12L, off or after a failure the tint-only look stays. Registered only when every anchor resolves exactly once |

Comfort batch (2026-11-12, Sofascore 26.11.03, smoke test and CLI run only, not run on a device).
Keep screen on adds `FLAG_KEEP_SCREEN_ON` to the match page's window in `onResume` while the switch is
on and always clears it in `onPause`, so a change applies the next time the page resumes. Clean shared
links rewrites the tracking short links the app adds to shared images (`https://app.sofascore.com/nixz/<id>`,
with or without a leading space) to `https://www.sofascore.com`, and skips the four `utm_*` parameters the
app appends to highlight links; every other text and link, the fantasy invite link included, is returned
untouched (`ShareLinkCleaner`, pure Java, covered by `ShareLinkCleanerTest`; the link must not follow a word
character or one of `/.:?&=#%+-`, and the id is letters, digits, `_` and `-` only, so punctuation after the
link stays). A cleaned link points to the plain Sofascore homepage and no longer carries the match target the
tracking link had. Disable screenshot prompt
answers true to the app's "do not show again" preference at all its reads (the match page and league
page `onStart`, which then never register the screenshot callback, and the callback itself), so the
button's own write is untouched and the switch can turn the prompt back on; the registration happens in
`onStart`, so a change applies the next time a page starts. Compact match lists is an opt-in resource
patch: it checks, then lowers the dp values of the one match row layout (root `minHeight` 56 to 44 and
`paddingVertical` 4 to 2, the first team name's top margin 6 to 3, the second team name's top margin 4 to 2
and bottom margins 6 to 3, the action area height 48 to 40, which shrinks the bell button's touch area to
40 dp, below the usual 48 dp target) and fails if any stock value differs; the time
column, the 72 dp guideline and the action area width are checked and left alone.

AMOLED black (2026-11-09, `sofascore.amoled_black`, build-time only) is an opt-in resource patch (the night values of
`surface_1` and `surface_P`); the Patch settings screen shows it as a read-only "Applied at patch time" row
(titled "Pure black dark theme" since 2026-11-11; the Manager patch is still "AMOLED black").
Sofascore reads its dark colors by name, so a runtime switch is not possible: a second set of the same colors would have
to be chosen at run time, while resource qualifiers (night, v31) are chosen by Android. The patcher's resource API can
add files under a new qualifier (the "Accent colours" patch writes `values-night-v31` entries and `res/color-v31`
colour state lists, 2026-12-01), but that only gives a fixed set per configuration, not a switch.

"Accent colours" (2026-12-01) is a plain `resourcePatch` with options (`scheme`, `customColour`), default off, with no
Patch settings row and no registry entry: like AMOLED black it is build-time only, and its choice (a club, Material You
or a colour) is baked into the colour resources, so there is nothing for a runtime row to switch.

"Material You backgrounds" (2026-12-02) is the same kind of patch (plain `resourcePatch`, default off, one option
`darkStyle`, no Patch settings row, build-time only): it maps the surface colours to the system neutral palette on Android
12+. Light mode keeps the stock lightness. Dark mode has two looks (2026-12-05): "Tinted page" (default: page and toolbar
`system_neutral1_900`, cards and page-selector pills `system_neutral2_800`, sheets `system_neutral2_700`) or "Black page" (page stays
`#000000`, cards `neutral1_900`, toolbar and sheets `neutral1_800`, stock lightness). It combines with "Accent colours"
and is refused together with "AMOLED black", because both set the dark surfaces.

Sofascore row titles changed on 2026-11-11 (ids and Manager patch names unchanged): "Hidden countries" and
"Hidden competitions" are "Hide countries" and "Hide competitions", "Turn off animations" is "No animations",
"Hide goal alerts" is "Hide alerts for marked matches"; the sections are Scores and spoilers, Leagues and
countries, Sports, Match page, Competition and team pages (2026-12-18), Bottom tabs, Pop-ups and banners, Betting and promotions, Look and feel.

Hidden countries (2026-11-03) keys are the categories' `alpha2` codes (Sofascore's own, e.g. EN
England, SX Scotland, WA Wales, NX Northern Ireland, XK Kosovo); categories without one (World,
Europe, International, tennis tours) are `slug:<slug>`. The picker is seeded with the app's own
country list (234 entries in 26.10.19, read from its `<clinit>` at patch time into
`CountryFilter.seeds()`), and every category the filters see is reported with its name, also while
nothing is picked. Filtered: the leagues list (never emptied), the date feed's country rows,
search (events, competitions, teams, players; managers, referees, venues, sports and stages stay),
the Live tab and the chronological view (a new EventListResponse). Not filtered: the live counts map
(`LiveCategoriesResponse`, category id -> count, no country), pinned leagues fetched by their own
tournament requests, team/player/tournament pages, the widget and notifications. Favourites are not
exempt: a hidden country wins.

Hidden competitions (2026-11-03) keys are UniqueTournament ids ("17" is the Premier League) and the
labels are "category · name" ("England · Premier League"), so the alphabetical picker groups them by
country. Both list patches depend on one unnamed hook patch (`sofascoreListFiltersPatch` in
`sofascore/countries/ListFilterHooks.kt`) that edits every site once; `CountryFilter` in
`extensions/sofascore` holds the hooks, and each feature patch only rewrites its `patched()` getter
(`CountryFilter.patched`, `CompetitionFilter.patched`) to true, so a hook skips the list whose patch is
not in. Filtered: the Live tab, the chronological view and an expanded country of the date feed (the
`categoryScheduledEvents` request, `api/v1/category/{cid}/scheduled-events/{date}`; events by
`tournament.uniqueTournament.id`), a date-feed country row when every id in its
`uniqueTournamentIds` is hidden (the row's match count stays stock), search (competition results and
events) and a country's competitions in Leagues (`UniqueTournamentGroupResponse.getUniqueTournaments`,
which may become empty: the app skips an empty group). Options are reported from Leagues, expanded
countries and search only, not from the Live tab or the chronological view: those carry hundreds of
competitions a day and a list keeps at most 500 seen options, which would leave no room for the ones
the user looks for. A picked competition is reported wherever it is filtered, so its label stays
saved. Not filtered: pinned/favourite leagues fetched by their own requests, team/player/tournament
pages, the widget and notifications. No static seed: Sofascore has no bundled competition list (one
could be baked at patch time only from a hand-made list, which would go stale).

Hide from pages (2026-11-23, owner request; `sofascore/countries/QuickHideHooks.kt`, `QuickHide` in
`extensions/sofascore`) is a switch, off by default because a mistaken tap would hide an entry. It is
registered by the shared list hooks, so it is listed whenever Hide countries or Hide competitions is in
(no dependency, so one list is enough), and each action is offered only while its list's patch is in
(`CountryFilter.patched()`, `CompetitionFilter.patched()`). A competition's page gets two overflow items,
"Hide this competition" and "Hide country: <name>" (shown only while the entry is not hidden yet), and a
country row of the Leagues tab gets a long press. Each asks "Hide <name>? You can undo it in Patch
settings.", then saves the key with `HevalSettings.setHidden` (the lists' own keys: the UniqueTournament
id, the category's alpha2 or `slug:<slug>`), reports the label to the picker and shows "Hidden. Refresh or
restart to update lists"; the competition page then closes. Un-hiding is the normal picker. Not covered:
the Matches tab's country headers (their Compose row model has no category id) and the competition rows
inside an expanded country of the Leagues tab (a holder shared by several row kinds). Static analysis
only; not run on a device.

A hidden sport never empties the sport list: if every sport is hidden, the filter returns the full
list, and a hidden home sport falls back to the first visible one.

Animation speed (2026-11-03) is a three-way choice made of two switches, because the registry only
has on/off switches: "Turn off animations" (scale 0, no activity transitions) wins over "Faster
animations" (the system animator scale times 0.5), and with both off every hook passes the system
value through. `extensions/sofascore` `AnimationSpeed` scales only the "animator_duration_scale"
key in the redirected `getFloat` calls (Compose's motion scale, Material indicators, Lottie), sets
ValueAnimator's duration scale through the hidden `setDurationScale` (reflection; a blocked call is
logged once under the `HevalControls` tag and the getFloat part still works) and keeps it set when
the framework resets it (a duration-scale listener on API 33+, and before each activity is created).
Slower widget refresh changes the widget work's repeat interval from 30 minutes to one hour; the
app enqueues it with the UPDATE policy from the widget receiver's onEnabled/onUpdate, so a change
applies at the widget's next update.

Spoiler-free mode (2026-11-08, Sofascore 26.10.26, phase 1) lets the user mark a match on its match
page or a competition on its page ("Spoiler-free: on/off" in the overflow menu; `SpoilerFree` in
`extensions/sofascore`). The marks are the two lists (event ids, UniqueTournament ids), which depend
on the master switch, so the user can un-mark entries in Patch settings. Each surface has its own
switch (on by default, depending on the master), so the user picks what is hidden and turning one
off restores stock for that surface only: notifications drops a push whose "notification" JSON opens
a marked event (pushes carry no competition id, so a marked competition does not block pushes);
match lists blank every EventListScoreTextView cell of a marked match's row (scores, period scores,
aggregate, penalties, status) also on later updates, while the kickoff time cell stays; the widget
empties a marked match's score cells and shows its kickoff time as the status. Only the display
changes: the Event objects, sorting, the Live tab, live updates and stored favourites are stock.
Not covered: the match page header and tabs, search, favourites' and featured match views, the chat
and share card, team form, standings, the winner colour of team names, Wear, notifications the
system shows on its own while the app is in the background, and old finished marks (they stay
until the user un-marks them).

Full time (owner 2026-11-22, Sofascore 26.11.09, smoke test and CLI run only, not run on a device):
the list rows, the Compose rows and the widget ask one decision, `SpoilerFree.hidesScore`, which hides
a marked match only while `Event.getStatusType()` is not `finished` (an unknown status hides), so the
score shows again at the next redraw after full time; `sofascore.spoiler_keep_final` (off) keeps
finished marked matches hidden until un-marked.

Phase 2 (2026-11-22, Sofascore 26.11.09, smoke test and CLI run only, not run on a device; which
screen each hook reaches is read from the code):
- Pushes: a marked match's alerts are dropped except the full-time result (`icon` "finish") while
  `sofascore.spoiler_keep_final` is off; a push without a readable icon is dropped. Alerts stored
  before the match was marked can still reappear stacked under a later allowed one.
- Match page (`sofascore.spoiler_match_page`): the header's result view (score, live minute, period
  scores), the football goal scorers and the tennis/volleyball collapsed scores are INVISIBLE while
  the match is live and marked (kickoff date stays before the start); the Details tab's period score
  tables (generic, darts, cricket) and period points graph are GONE; the share modal's match header is
  GONE. Full time shows them again at the next match update.
- Not covered: the Incidents list, baseball and ice hockey period tables, football momentum,
  statistics, lineups, commentary, featured players, the volleyball collapsed score while scrolling,
  chat messages, and the rest listed above.

Phase 3 (2026-11-23, Sofascore 26.11.09, smoke test and CLI run only, not run on a device; which
screen each hook reaches is read from the code):
- One page decision, `SpoilerFree.pageHides(Context)`: the Context is unwrapped to its Activity and
  the match noted for that page decides with the match page rule (`sofascore.spoiler_match_page` on,
  `hidesScore`, not `notstarted`). The tab builder notes the match itself (`onHeadData`, master
  switch), because it can run before the observer that calls `onMatch`.
- Tabs (`sofascore.spoiler_match_page`): a hidden page drops Commentary, AI insights, Overs,
  Scorecard, Games, Lineups, Box score, Statistics, MMA statistics, Play-by-play, Graphs and Media
  (`filterTabs`, by enum constant name). Details, the prematch tabs, odds, Standings, Knockout,
  Matches and Contribute stay. navigateToTab answers "not navigated" for a dropped tab (`blocksTab`).
  The tabs come back at the next refresh of the match head after full time, not at once (inferred).
- Incidents (same switch), for the sports whose Details tab uses the incidents adapter and its
  subclasses (football, basketball, ice hockey and the adapter's other users): the adapter gets an
  empty list for a hidden page (`incidents`; goals, cards, period rows and the running score), and
  the basketball/ice hockey period grouping clears its input (`clearIfHidden`). The share card's incident rows come from a new empty list too
  (`shareIncidents`, the modal's match read through its only ()Event method).
- Search results (`sofascore.spoiler_lists`): the score of a hidden match is INVISIBLE
  (`maskSearchScore`, before the row binder returns).
- Timing gap: tabs and incidents change only at the app's next delivery of head data or incidents,
  so marking a match on its open page, or a kick-off while the page is open, applies then, not at once.
  Un-marking a match whose page is open: its tabs and incidents come back only when the page is
  reopened (the swipe refresh is disabled in the tab builder).
- The match page row now reads "Hides the score, tabs and goals of a marked match's page until full
  time." (same id; the Manager name and description are unchanged).
- Not covered: the esports Details game rows (an adapter filled through the adapter base's list
  setter from EsportsGamesResponse) and the other Details adapters built in EventDetailsFragment for
  tennis, volleyball, darts, table tennis, badminton, aussie rules and others (26.11.09: k17, zrh,
  bei, ot5; not traced), baseball and ice hockey period tables, the Details tab's football momentum
  graph (not traced, goal markers may remain), Standings and Knockout (finished results only), featured players and featured match views, the
  volleyball collapsed score while scrolling, chat message text, team form (finished matches only, so
  it matters only with Keep final scores hidden), standings form, basic event data and feed cards,
  favourites outside the Compose rows, the ongoing match notification and the winner colour of team
  names.

Not converted: Disable ads,
Enable Premium, Disable telemetry, Disable Facebook SDK, GmsCore support and Spoof signature.

## FotMob features

FotMob 240.17974.20261023 (2026-11-03). The "Patch settings" row sits after Support on FotMob's
Settings screen (`fotmob/controls/FotMobControls.kt`, `HevalControlsEntry` in `extensions/fotmob`).
Every switch defaults on once its patch is selected; the Manager names, descriptions and defaults
did not change for the converted patches.

| Feature id | Patch | Manager default | Restart | Gated sites |
|---|---|---|---|---|
| `fotmob.hide_betting_content` | Hide betting content | off | no | odds gate (index 0); since 2026-11-29 also the Remote Config key `betting_insight_enabled` (false, through `RemoteConfigRules`) |
| `fotmob.disable_rating_prompts` | Disable rating prompts | on | no | RatingAppMessage producer (index 0) |
| `fotmob.disable_plus_promo_popup` | Disable FotMob+ promo popup | on | no | PlusPromoConfig readers (cast nulled); since 2026-12-14 also Remote Config `fotmobplus_show_expire_sheet` forced false (`RemoteConfigRules`, resubscribe sheet) |
| `fotmob.disable_update_prompts` | Disable update prompts | on | no | the `app_update_android` Remote Config reader answers null (index 0), 2026-11-29 |
| `fotmob.hide_promo_cards` | Hide promo cards | on (Calm mode) | no | CardOffer producer: the CardOffer result is nulled before its null check, so the stock fallback runs (2026-11-29) |
| `fotmob.hide_settings_rows` | Hide social and advertising rows | on | no | `SettingsRows.onResumed` from `ActivityHooks`: rows `layout_social` and `layout_advertise_with_us` GONE (2026-11-29) |
| `fotmob.disable_live_match_notification` | Disable live match notification | off | no | Remote Config key `android_enable_live_update_notifications` forced false (`RemoteConfigRules`, 2026-11-29) |
| `fotmob.open_articles_in_browser` | Open articles in browser | off | no | the `Context.startActivity` of the HtmlWrapperActivity launcher goes to `ExternalArticles.start`: external http(s) `url` extras open in the browser, anything else (and no browser) stays in the app (2026-11-29) |
| `fotmob.hide_cookie_banners` | Hide cookie banners | off | no | the article WebViews' `setWebViewClient` (HtmlWrapperActivity and, since 2026-11-29, SimpleHtmlWrapperActivity) |
| `fotmob.hide_main_tab_news` / `_leagues` / `_following` | Hide main tabs | off (patch and switches) | no | `MainTabs.onResumed` from `ActivityHooks`: bottom bar and (243+) navigation rail menu items `navigation_news` / `navigation_leagues` / `navigation_favorites` invisible (Matches and More cannot be hidden); a requested or selected hidden tab falls back to Matches (`MainTabs.prepareIntent(Activity, Intent)` at index 0 of MainActivity's `(Intent)V` method that names `tab_number` and `matches_time`, and `MainTabs.prepareOnCreate` right after `super.onCreate`; 242 had one `(Z)V` method for both) (2026-12-01) |
| `fotmob.start_on_following` / `start_on_leagues` / `start_on_news` | Start tab (choice: Following / Leagues / News, Normal = Matches) | off | no | `MainTabs.prepareOnCreate`: a fresh ACTION_MAIN start without a `tab_number` extra opens tab 3 / 2 / 1, unless that tab is hidden (then Matches). Following keeps the id of the 2026-12-01 "Start on Following" switch (2026-12-14) |
| `fotmob.hide_facts_*` (`highlights`, `stories`, `insights`, `player_of_the_match`, `preview_articles`, `review_article`, `poll`, `stadium`, `referee`, `tv`, `related_news`) | Hide match facts cards | off | no | Facts tab builder (`MatchFactsBuilderFingerprint`): `MatchFactsCards.<card>(value)` after each card read (null or an empty list while on); insights and referee at the point where their two sources meet; after Spoiler-free's own pass-through (2026-12-14) |
| `fotmob.hide_predictor_promos` | Hide Predictor promos | on (Calm mode) | no | the match page reader of Remote Config `predictor_onboarding` (`hevalNullConfigObject`): null, so the poll card has no Predictor link (2026-12-14) |
| `fotmob.hide_onboarding_sheets` | Hide onboarding sheets | on | no | prompt queue observer: `PromptQueue.skips(tag)` before the prompt call, a skipped prompt answers the `HAS_NOT_TAKEN_TURN` enum constant; tags `WearOnboardingBottomSheet`, `video-onboarding`, `onboarding-dialog`, `card-offer` (2026-12-01) |
| `fotmob.hide_notification_permission_prompt` | Hide notification permission prompt | off | no | the queue prompt that requests POST_NOTIFICATIONS answers `HAS_NOT_TAKEN_TURN` at once (gate at index 0 on p0); notifications then need the permission granted by hand (2026-12-01) |
| `fotmob.use_system_font` | Use system font | off | yes | font flag store (value helper), Typeface loader (index 0), `SystemFontPatch` (create, composeFamily, theme overlay) |
| `fotmob.disable_animations` | Turn off animations | off | yes | `AnimationSpeed` (getFloat redirect, ValueAnimator scale, transitions) |
| `fotmob.faster_animations` | Faster animations | off | yes | `AnimationSpeed` (half the system animator scale) |
| `fotmob.slower_live_refresh` | Slower live refresh | off | no | match page ticker limit 15 -> 30 (value helper) |
| `fotmob.hidden_countries` (list) | Hide countries | off | yes | LiveMatchesAndLeagueRank.<init> (`filterLiveMatches`), LeagueConverter.convert returns (`filterLeagues`), Suggestion constructors' league/team/match stores (`filterLeagueSuggestions`, `filterTeamSuggestions`, `filterMatchSuggestions`) |
| `fotmob.hidden_competitions` (list) | Hide competitions | off | yes | the same shared sites (`fotMobListFiltersPatch`); logos and seeds by `CompetitionFilter.init` (called from `CountryFilter.init`) |
| `fotmob.spoiler_free` | Spoiler-free mode | on | no | PushMessagingService.onMessageReceived (index 0, `SpoilerFree.blocksPush`), the menu/activity_match_facts_v2 and menu/league_info builders (index 0, `addMatchItem` / `addCompetitionItem`); widget row via `SpoilerFree.hidesScoreInWidget` / `status`; the score rows via `SpoilerFree.hidesScoreInLists` (match page header: `hidesScoreOnMatchPage`, live-update notification: `hidesScoreInNotifications`) |
| `fotmob.spoiler_matches` (list) | Spoiler-free mode | - | no | marked on the match page; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_competitions` (list) | Spoiler-free mode | - | no | marked on the competition page; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_notifications` | Spoiler-free mode | on | no | what gets hidden: the push drop and the ongoing live-update notification; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_lists` | Spoiler-free mode | on | no | what gets hidden: the score rows in the match lists; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_match_page` | Spoiler-free mode | on | no | what gets hidden: the score at the top of the match page; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_widget` | Spoiler-free mode | on | no | what gets hidden: the score in the live score widget and the team widget (`SpoilerFree.maskScoreInTeamWidget` on the OngoingMatchUiModel score strings, 2026-12-01, 243); needs `fotmob.spoiler_free` |
| `fotmob.spoiler_keep_final` | Spoiler-free mode | off | no | keeps finished marked matches hidden until un-marked; not in Calm mode (2026-11-22); needs `fotmob.spoiler_free` |
| `fotmob.hide_match_tab_ltc` / `_lineup` / `_table` / `_stats` / `_playoff` / `_h2h` | Hide match tabs | off (patch and switches) | no | `MatchTabs.add` replaces the tab's `ArrayList.add(descriptor)` in the match page tab list builder (one-for-one, registers: list, descriptor, the builder's Match, the key string), so the tab is left out; Facts and Odds have no switch (Odds: "Hide betting content"); a switch that is not registered reads as off (2026-12-01, 243) |
| `fotmob.keep_screen_on_match` | Keep screen on in matches | off | no | `KeepScreenOn.onResumed` from `ActivityHooks`: `FLAG_KEEP_SCREEN_ON` on MatchActivity's window while on, cleared again when off; the tablet/foldable two-pane match view inside MainActivity is not covered (2026-12-01) |

The Remote Config switches (2026-11-29) share one hook (`fotmob/remoteconfig`): the static (String, boolean)
getter asks `RemoteConfigOverrides.get(key)` first, which answers a forced value only while the key's switch
is on and registered. "Disable ads" forces `show_house_ads` false at patch time, without a switch.

Each surface has its own switch (all default on except `fotmob.spoiler_keep_final`; all off while `fotmob.spoiler_free` is off), so the
user chooses in Patch settings what marked matches hide; every hook asks its own surface.

Spoiler-free mode (2026-11-08, phase 1; smoke-tested on 241.18134, not run on a device). The user marks a
match ("Spoiler-free: on/off" in the match page's overflow menu, keyed by FotMob's match id from the
`PARAM_MATCHID` extra) or a competition (the same item on the competition page, keyed by the
`leagueId` extra, like Hidden competitions). The marks are the two lists above; both depend on the
switch, so turning it off restores stock everywhere, and marks can be removed in Patch settings. A
match counts as marked when its id is marked or its league id or parent league id is a marked
competition. Covered: match push notifications (the FCM message's `m`, `lid`, `plid`; the push is
dropped before FotMob handles it) and the home-screen live score widget (kickoff time instead of the
score, empty status label) and the six methods that format the live score and ask `Match` whether it
has started (the live row, the fixture row, the match page header, two view-holder methods and the
live-update worker): a marked match counts as not started there, so they show the kickoff time. Not
covered yet: score-drawing methods that never ask whether the match started (the team form line,
the holder-based builders, the shared string helper), the match page tabs (events, stats, momentum),
the league and team widgets, search, head-to-head, brackets, the bold winner in the live
row and the widget's bold winner after a penalty shootout. Since 2026-12-01 (243, batch C-I) the match
page tab list leaves the Commentary, Lineup, Stats, Table and Playoff tabs out while the match page
switch hides a marked live match's score (they come back when the match is over; Facts and H2H stay;
the Facts tab is still open), and the league table's live overlay (the live score and result colour on
a team's line) is dropped for a hidden match (the lists switch). The status text ("FT", the minute) is
not hooked: for a live match it holds the minute and no score, which Spoiler-free keeps. UNCOVERED
surface: the league table's own points, goal difference, position and position-change indicator
(`"\nposition difference "`) are not touched, and the live table may fold the running result into
them, so a table can still tell the score. Batch C-II (2026-12-01, 243, no new switch): the Facts tab of a
started marked match with hidden score takes FotMob's pre-match card path (no events and penalties cards with
the running score, no top stats, top rated or player of the match) and drops the highlight clips, stories,
review article, odds item, related news and betting insight cards (match page switch; `SpoilerFree.factsCard`,
`factsList`, the builder's one started check); the team widget shows "?" for both scores (widget switch); the
league bracket node shows "?" in both score boxes when any leg of the tie is hidden (lists switch). Still
UNCOVERED: the Compose bracket, the bracket winner colouring (PlayOffMatchups q/r), the large team widget layout
(z9e.s: the previous finished match, a leak only with "Keep final scores hidden" on), a widget model cached before
the match was marked (unverified), the pvp and preview cards that newly appear on the pre-match path and
ga8.a0(Match) (not checked for in-play text), lineup markers (goals, cards, assists)
outside the hidden Lineup tab, the event share text, team-vs-team rows; the share-lineup menu item needs no
hook (only for expected lineups, and the sheet gets teams and match id only). The tabs are left out only once the match has started: a
match that is not played (NotStarted, Postponed, KickOffDelayed, Cancelled) keeps every
tab (`SpoilerRules.hidesTabs`; a match stopped mid-game, ToBeFinished, counts as started). An unreadable
match status keeps the tabs (fail-open), unlike the score surfaces, which hide. Un-marking a match while its page is open does not bring the tabs
back until the data changes or the page is reopened. The
live-update worker still shows an ongoing notification for a marked match, with kickoff time instead
of the score. Marks of finished matches stay until the user removes them (at most 500 per list).

Hidden countries (2026-11-03) keys are FotMob's league country codes (FIFA three-letter codes; `INT` national-team and `INT-2` club competitions, which match lists and search both call `INT`: `CountryData` in `extensions/fotmob` tells them apart by league id from the bundled `res/raw/available_leagues`, the last leagues list (saved in `heval_fotmob_countries`) and every leagues list loaded; while a league is unknown, a raw `INT` is hidden only when both are picked). Favourite leagues and favourite teams' matches always stay (FotMob's `FAVORITE_LEAGUES_JSON` / `FAVORITE_TEAMS_JSON`, re-read when they change). The picker is seeded with 217 FIFA codes plus the two International groups by `CountryFilter.init` from `ActivityHooks.register`, and the leagues list reports what it sees. The Leagues tab never goes empty (if every league would be hidden, the full list stays). The onboarding league picker uses the same leagues list, so it is filtered too; search filters leagues, teams (by league id) and matches, not players or referees; the widget and notifications are not filtered.

AMOLED black (2026-11-09, `fotmob.amoled_black`, default on once the patch is in, restart required) is a
runtime switch. The resource step (`amoledOverlayResourcePatch`) checks that the ten attributes of the night
`Base.Theme.FotMob.DayNight` still reference their stock grays (`nero_black`, `chinese_black`, `raisin_black`,
`dark_charcoal`) and adds a style `HevalAmoledOverlay` to `res/values/styles.xml` with the same ten
attributes at AMOLED values (`#0a0a0a` cards and Material surfaces, `#000000` bottom bar, `#141414` card
headers and unselected chips, `#121212` bottom sheets). `ActivityHooks.onActivityCreated` calls
`AmoledBlack.applyTheme`, which applies that style to the activity's theme when the switch is on and the
screen is in dark mode. The night theme itself and the shared colors are not edited, so the light theme is
untouched and the switch can turn the look off again. Not run on a device.

Hidden competitions (2026-11-03) keys are league ids ("47" is the Premier League); a stage or group league of the match lists (`ParentId` > 0, e.g. a qualification round) is keyed by its parent, as FotMob's own `League` picks a league's primary id, so all stages of a competition hide together (a league picked by its own id goes too, and search names a stage's league by the parent the match lists linked it to). Labels are "country · name" ("England · Premier League", "International (clubs) · Champions League"; the country part is the Hidden countries picker's name), so the alphabetical picker groups competitions by country. Both list patches depend on one unnamed hook patch (`fotMobListFiltersPatch` in `fotmob/countries/ListFilterHooks.kt`) that edits every site once; `CountryFilter` holds the hooks, and each feature patch only rewrites its `patched()` getter (`CountryFilter.patched`, `CompetitionFilter.patched`) to true, so a hook skips the list whose patch is not in. A league goes when its country or its competition is picked; favourite leagues and favourite teams' matches still win. Filtered: match lists, the Leagues tab and onboarding's league picker (never emptied) and search (league hits by id, teams and matches by their `leagueId`). Options: the app's bundled `res/raw/available_leagues` (388 leagues) is the in-memory seed, registered on a background thread by `CompetitionFilter.init`; the leagues list and search report only competitions the seed does not already name the same way, so the 500 saved options are spent on new ones, and match lists never report (hundreds of competitions a day). Not filtered: league/team/match pages, the widget and notifications.

Turn off animations wins when both animation switches are on. Use system font keeps the stock theme
resources: its resource part only adds the `HevalSystemFontOverlay` styles, and
`ActivityHooks.onActivityCreated` applies them to each new screen while the switch is on. The
activity hooks are registered from `FotMobApp.onCreate`. Not converted: Disable ads, Disable
telemetry, Enable FotMob+, GmsCore support and Spoof signature.

## Flashscore features

Flashscore 26.11.6 (2026-11-14, stage A1; smoke-tested and CLI-patched, not run on a device). The
"Patch settings" row is added by `flashscore/controls/FlashscoreControlsRowPatch.kt`. Every switch is on
once its patch is selected unless the table says off; the Manager names and descriptions did not change.

Default review (owner 2026-11-23, "update recommended default settings"; quick-hide actions must be off by
default): `flashscore.hide_competitions` now registers off (its Manager default was already off), so a long press
on a match row shows no "Hide this competition" until the user turns the switch on; the list
`flashscore.hidden_competitions` depends on it and stays inactive meanwhile, and its row text says "needs
Hide competitions on". `flashscore.hide_match_polls` keeps its registered default (on) but its Manager default
is now off. `flashscore.block_marketing_notifications` keeps its registered default (on), its Manager default is
now on and it joins Calm mode. A registered-default change only reaches users with no saved choice for that
switch; "Reset all to defaults" applies it, and a choice saved earlier stays.

| Feature id | Name | Category | Default | Restart | Gated sites |
|---|---|---|---|---|---|
| `flashscore.animations_off` | Turn off animations | Display | off | yes | `AnimationSpeed` (animator scale and transitions) |
| `flashscore.animations_fast` | Faster animations | Display | off | yes | `AnimationSpeed` (half the animator scale) |
| `flashscore.block_marketing_notifications` | Block marketing notifications | Notifications | on (Manager patch, default on; Calm) | no | the push handler drops promotional "INFO" pushes |
| `flashscore.hide_betting` | Hide betting content | Betting and promotions | on | yes | remote-config odds and GAMBLE_RESPONSIBLY keys, the ODDS tab filter, the isAgeVerified stores, the sponsored and bonus strip constructors |
| `flashscore.hide_match_polls` | Hide match polls | Match page | on (Manager patch, default off) | yes | remote-config MATCH_POLL_ENABLED (the MATCH_POLL zone of the match page) |
| `flashscore.hide_news` | Hide news | News | on | yes | remote-config MATCH_LIST_FS_NEWS, FLASHSCORE_NEWS_ENABLED (news in league match lists), NEWS_ENABLED (NEWS tab on team pages), MATCH_REPORTS_ENABLED, MATCH_PREVIEWS_ENABLED and BREAKING_NEWS |
| `flashscore.hide_tv_listings` | Hide TV listings | Match page | on (Manager patch, default off) | yes | remote-config DETAIL_BROADCASTING_ENABLE (the match page's broadcasting listings) |
| `flashscore.hide_team_logos` | Hide team logos | Lists | on (Manager patch, default off) | yes | remote-config PARTICIPANT_LOGO_ENABLED, read by the ImageLoaderView participant image loader (2026-12-18) |
| `flashscore.keep_screen_on` | Keep screen on | Display | off (Manager patch, default off) | no | `ScreenOn` at the start of EventListActivity.onResume (adds FLAG_KEEP_SCREEN_ON) and onPause (always clears it) (2026-12-18) |
| `flashscore.clean_share_links` | Clean shared links | News | on (Manager patch, default off) | no | the news share's EXTRA_TEXT putExtra goes through `ShareLinks.putExtra`; the app link (OneLink, share experiment A/B) and its "get the app" line are removed and the article URL loses its utm_* parameters; unexpected text stays unchanged (2026-12-18) |
| `flashscore.amoled_black` | AMOLED black | Display | off (Manager patch, default off) | n/a | build-time only: a read-only "Applied at patch time" row, no switch |
| `flashscore.spoiler_free` | Spoiler-free mode | Scores and spoilers | on | no | master switch: the long-press dialog on match list rows |
| `flashscore.spoiler_notifications` | Hide alerts for marked matches | Scores and spoilers | on | no | `isValid` of HandlerEventDuel/NoDuel/Report answers false for a marked event id |
| `flashscore.spoiler_lists` | Hide scores in match lists | Scores and spoilers | on | no | the duel row binder: `SpoilerFree.unmaskRow` first, `maskRow` before the return |
| `flashscore.spoiler_match_page` | Hide scores on match pages | Scores and spoilers | on | no | the match page tabs' `onCreateView` returns go through `SpoilerFree.tabView`; the four header fillers call `SpoilerFree.onHeader` before each return |
| `flashscore.spoiler_standings` | Hide standings during marked matches | Scores and spoilers | on | no | the three standings screens' `onCreateView` returns go through `SpoilerFree.standingsView` (stage or season of a marked match that is not over) |
| `flashscore.spoiler_keep_final` | Keep final scores hidden | Scores and spoilers | on | no | read by SpoilerFree only: finished marked matches stay hidden (rows, match page, standings) |
| `flashscore.spoiler_events` | Marked matches (list) | Scores and spoilers | empty | no | the marked event ids; remove one or clear the list to show scores again |
| `flashscore.hide_competitions` | Hide competitions | Leagues and countries | off (Manager patch, default off) | no | the "Hide this competition" row-dialog entry and `CompetitionFilter.filterEvents` in the event filter (`"FILTER_EVENTS: "` method) |
| `flashscore.hidden_competitions` | Hidden competitions (list) | Leagues and countries | empty | no | competition template ids labelled "prefix · league name"; remove one or clear the list to show its matches again |

The three remote-config switches (betting, polls, news) share one gated helper chain on the config value
class: with the switch off the helper takes the stock path, so the app sees the server value. Only the
keys traced to a visible element are gated; BREAKING_NEWS, NEWS_INFO_BOX_ENABLED and PREMIUM_OFFERS are not.

AMOLED black (2026-11-14, `flashscore.amoled_black`, build-time only) is an opt-in resource patch like Sofascore's and
365Scores': it rewrites eleven night values of `res/values-night/colors.xml` to `#000000` (background_primary,
_dualTone, _secondary, _dialog, _highlight, _input, _base, navigationHeader_primary, modalContent_primary, and the
tab_bg and event_info_background_non_live night entries, which referenced background_supportBlack). Light values,
borders_*, dividers_*, highlights_* and the elevated `#0f2d37`/`#213d46` fills are untouched. Two colors that followed the recolored ones are a border and a divider and get a night entry with the stock shade: `participant_logo_border` (`#0f2d37`) and `fs_support_1` (`#001e28`). It is not a runtime switch
because the Compose screens resolve colors through R8-renamed token classes; the Patch settings screen shows a
read-only row. Run on a device: NOT_RUN.

Spoiler-free mode (2026-11-14, stage B1, `flashscore/spoiler/SpoilerFreeModePatch.kt`, `SpoilerFree` in
`extensions/flashscore`) follows Sofascore's and FotMob's: the same name, category, master switch with
per-surface switches that depend on it, and a "Marked matches" list kept on the phone. Flashscore has no
overflow menu on the list rows, so marking is a long press on a match row (stock sets no long-click
listener there; the listener is only installed while the master switch is on, and after the switch is
turned off it is removed on the row's next bind). A long-clickable view takes the whole touch, so where the
row root has no click listener of its own (the bare binder path; the wrapper path sets one), the patch also
adds a click listener that hands the tap to the list's item click (`AbsListView.performItemClick`, else the
parent's click), so a tap still opens the match; it never replaces an existing listener and is taken back
with the long press. The dialog offers "Hide score and alerts" or "Show score" for that match;
the action list is built in one place so a later "Hide this competition" entry (stage B2) can be added.
When the list holds 500 matches, marking another one shows a toast that the list is full and can be
trimmed or cleared in Patch settings. For a marked match the row first shows a dash in the two score
cells, empties the penalties, sets, part and stage (FT/AET/Pen) cells and hides the winner indicators and
the win/lose icon; then, each step on its own so a later failure never leaves the score visible, it hides
the extra row (aggregate or "Penalties 5-4") and the red-card counts, gives both names the binder's
no-winner text appearance and puts back the plain row background (no goal highlight). The stage-time
cell (kick-off time or live minute) is left. The binder calls `unmaskRow` before the stock code, which
undoes the last mask, so recycled rows stay stock. R8 names (the row's EventModel and its event-id field,
the highlighter view, the no-winner style) are resolved at patch time and written into stub accessors in
`SpoilerFree`; the kept getters and fields it calls by reflection are checked to be public. Not covered
yet: the odds row, the live minute, the match page header and tabs, the Compose match rows on team and
competition pages, score updates made outside the row binder, and FCM notifications that the system
shows by itself. Run on a device: NOT_RUN.

Hide competitions (2026-11-14, stage B2, `flashscore/competitions/HideCompetitionsPatch.kt`,
`CompetitionFilter` in `extensions/flashscore`; the switch registers off since 2026-11-23) follows Sofascore's and FotMob's: the same Manager name
and default (off), the same category, and a list the user edits or clears in Patch settings. Unlike
those, the user picks a competition from a match row: the long-press dialog (now the unnamed
`flashscoreMatchRowPatch` in `spoiler/MatchRowHooks.kt`, shared by both patches, so either works
alone) offers "Hide this competition" or "Show this competition" while the switch is on, next to the
spoiler-free entry when that switch is on too. The filter is the app's event filter (the only method
with the string "FILTER_EVENTS: ", 26.11.6 `nz4.s()`), which every match list (Today/Live, Favourites,
sports, custom) reads its events through; right after it casts its list filter out of a field, before
it sorts, `CompetitionFilter.filterEvents(filter, list)` removes the events of hidden competitions from
the fresh list, so a league's header goes with them. The hook is not placed before each return because
the method overwrites p0 (the filter) on one path; the cast point is the one site where the list and
the filter are both live and that every return passes. The Favourites list (filter type named
`FILTER_MYFS`) is never filtered, so starred matches stay there; FotMob keeps favourites too, Sofascore
does not. The key is the league's template id (the id Flashscore keeps pinned leagues under, e.g.
`1_8bP2bXmH`; the app's own LeagueRowModel calls it tournamentTemplateId, next to the season's
tournamentId and the stage's tournamentStageId), which stays the same across seasons and stages, so
another "Africa Cup of Nations" header that stays visible should be a different competition
template (for example the finals rather than the qualification; not checked on a device). The picker label is the header's
prefix and name ("AFRICA · Africa Cup of Nations - Qualification", feed keys NAME_PART_1 and
NAME_PART_2; the feed's NAME is empty for list leagues, which is why the first emulator run saved the
key as its label; a hidden league's label is re-reported once per process when its matches are
filtered, which corrects such entries). The league id (`<sportId>;<header>`,
whose header can name a stage) is only the fallback when an event has no template id, and both forms are
checked and removed. The list is read on every list rebuild, so no restart is needed, but the lists cache
their filtered events until they reload and no safe refresh trigger was found, so the dialog says the
change applies when the list reloads. R8 names (event entity, event model, league holder, league and its
id/template/name fields, the filter's type field) are resolved at patch time into stub accessors. Not
covered: team and competition pages, the Compose lists, search, the widget and notifications. Run on a
device: NOT_RUN.

## 365Scores features

365Scores 15.0.0 (2026-11-09). The entry point is a "Patch settings" row at the end of the Settings
page (`scores365/controls/Scores365Controls.kt`): the page's list builder (found by the strings
"Change Server" and "SETTINGS_CATEGORY_NOTIFICATIONS") gets one more row of the page's own row
class, built like the dev-only "Change Server" row (same constructor and icon attribute) with the
id 0x5EE7, and the row click handler (found by its `BolaoWebActivity` class constant) asks
`SettingsEntry.handles(requireContext(), id)` first and returns when it answers true. The hook gets
its Context from `Fragment.requireContext()` on p0, so the patch refuses to apply when p0 is
overwritten before the hook.

| Feature id | Patch | Default | Restart | Gated sites |
|---|---|---|---|---|
| `scores365.spoiler_free` | Spoiler-free mode | on | no | master; the match and competition toggles (`addMatchToggle`, `addCompetitionToggle`) are shown only while it is on |
| `scores365.spoiler_notifications` | Spoiler-free mode | on | no | the notification handler (`blocksNotification`, surface 0) |
| `scores365.spoiler_lists` | Spoiler-free mode | on | no | the row score formatter (`rowScoreText`, surface 1) |
| `scores365.spoiler_match_header` | Spoiler-free mode | on | no | the ScoreBoxView header (`afterScoreBox`, surface 2) |
| `scores365.spoiler_status` | Spoiler-free mode | on | no | the status text of rows and the header (surface 3) |
| `scores365.spoiler_winner` | Spoiler-free mode | on | no | winner hints of rows and the header (surface 4) |

| `scores365.hidden_competitions` (list) | Hide competitions | off | no | `GamesObj.getGames()` and `getCompetitions()` (`ListFilters.filterGames` / `filterCompetitions`) |
| `scores365.hidden_countries` (list) | Hide countries | off | no | the same two getters |

Hidden competitions and countries (2026-11-09, owner request: 365Scores lacked what Sofascore and
FotMob have). Both lists are read at run time, so a change needs no restart. Keys are competition
ids (`GameObj.getCompetitionID()`, the key of the `competitions` map) and country ids
(`CompetitionObj.getCid()`); labels are "country · name" and the country name, learned from the
responses the app loads (`filterCompetitions` reports every competition and country of a response
once). The shared hook patch (unnamed, `scores365ListFiltersPatch` in `scores365/lists`) makes the
two getters of the parsed response return a filtered copy: a game of a hidden competition or of a
hidden country is left out, and so is the competition; the response itself is unchanged, so paging
and updates keep working. Because the getters belong to the shared response type, a hidden competition
is also gone from the match lists of team and competition pages. Not filtered: standings, news,
search results, widgets and notifications. Not run on a device.

`SpoilerFree.isSurfaceOn(surface)` reads the surface's switch through `HevalSettings.isEnabled`, which
is off while the master is off. The marked matches and competitions are still kept in the
extension's own preference file (`morphe_spoiler_free`), so 365Scores has no "Marked matches" list
picker yet. AMOLED black (`scores365.amoled_black`, build-time only) is shown as a read-only row for the same
reason as on Sofascore: the app picks its dark colors by name in code and layouts and its themes have only three
attributes. Not converted: Disable ads, Enable Premium, Disable update prompts, GmsCore support and
Spoof signature.

## Samsung Keyboard features

Samsung Keyboard 5.9.40.75 (2026-11-14). The entry point is a "Patch settings" item in the overflow
menu of the keyboard's settings screens (`samsungkeyboard/controls/SamsungKeyboardControls.kt`):
`HoneyBoardSettingsFragment.onCreateOptionsMenu` adds the item (`HevalControlsEntry.addItem`, order
1000, skipped when `HevalControlsActivity` is not installed) and `onOptionsItemSelected` asks
`HevalControlsEntry.handles` first. Both hooks pass `Fragment.getContext()`. The fragment backs every
settings page, so the item shows in each page's menu. Under "Change package name" the host's
provider moves with the other authorities (`app.heval.honeyboard.hevalcontrols`). Categories: Clipboard,
Typing & gestures, Toolbar, Privacy, Appearance.

| Feature id | Patch | Default | Restart | Gated sites |
|---|---|---|---|---|
| `samsungkeyboard.swipe_dismiss` | Swipe down to dismiss | on | no | `HoneyBoardLayout.onInterceptTouchEvent` (`SwipeDismiss.intercept`): a downward swipe that starts on the suggestion strip or toolbar hides the keyboard |

Stage 1b (2026-11-14) converted the other feature and privacy patches (24 registry features in all: 9 switches and
15 choice entries). The Manager patch names, descriptions and defaults did not change; a converted patch's runtime
switch starts on (its effect equals the patch's old effect), so applying a patch behaves as before until the user
changes it. A patch option (clipboard size, columns, toolbar items) now only decides which choice starts on. The
accepted option values are the same as before: Toolbar items 8, 9, 10, 11 or 12; Clipboard columns 1 to 6; Clipboard
history size any number of 1 or more (the presets 100, 200, 500 and 1000 are listed in Manager, and any other number
gets its own switch `samsungkeyboard.clipboard_size_<n>` sorted in with the presets, so one more registry entry).

| Feature id | Patch | Default | Restart | Gated sites |
|---|---|---|---|---|
| `samsungkeyboard.swipe_cursor` | Swipe cursor control | on | yes | the cursor-control flag store in the features `<clinit>` (`(Z)Z` value helper `morpheHevalSwipeCursor`) |
| `samsungkeyboard.one_handed` | One-handed keyboard | on | yes | the one-handed flag store in the same `<clinit>` (`morpheHevalOneHanded`) |
| `samsungkeyboard.key_vibration` | Restore key vibration | on | yes | the vibration flag store in the same `<clinit>` (`morpheHevalKeyVibration`) |
| `samsungkeyboard.autofill_any_field` | Autofill in any field | on | no | the `CharSequence.length()` result before its `if-lez` (`(I)I` helper `morpheHevalAutofillLength`, returns 0 while on) |
| `samsungkeyboard.always_incognito` | Always incognito (row "Always use incognito mode") | on | no | index 0 of the keyboard's incognito check (`hevalReturnEarly(id, true)`) |
| `samsungkeyboard.no_gif_tracking` | No GIF tracking | on | no | index 0 of the GIPHY pingback sender and of the Tenor register (gate, then return nothing) |
| `samsungkeyboard.always_giphy` | Always use GIPHY | on | no | every int return of the provider choice (`Gifs.giphyFirst`) and the language of the notices (`Gifs.noticeLanguage`) |
| `samsungkeyboard.gifs_every_region` | Show GIFs in every region | on | yes | the CSC `SemCscFeature.getString` answer for the GIF board (`Gifs.gifRegion`) |
| `samsungkeyboard.clipboard_size_<100\|200\|500\|1000>` | Bigger clipboard history | the Manager option (200) | yes | the cap's `sput` in its `<clinit>` (a `(I)I` helper in the cap's class passes the Manager's non-preset size to `Choices.clipboardCap(II)I`; 0 for a preset) |
| `samsungkeyboard.clipboard_columns_<1..6>` | Clipboard columns | the Manager option (3) | no | start of `ClipboardViewModel.getColCount` (`Choices.clipboardColumns`, -1 means stock) |
| `samsungkeyboard.toolbar_items_<8..12>` | Toolbar item count | the Manager option (8) | yes | every int return of the toolbar cap (`Choices.toolbarItems`; only a 7 or 8 is replaced, the 4 of the small modes stays) |

**Number choices.** The registry has only on/off switches, so a number is a choice group (see
[Settings screen](#settings-screen)): one switch per value, all in one category and sharing a `choice` title
(Clipboard history size, Clipboard columns, Toolbar items in the top row). The screen shows one row whose dialog
offers "Normal" plus one entry per value. "Normal" (every switch off) is the keyboard's own value, which is not the
same as the patch's old default (stock keeps its own 7/8 toolbar items and its own clipboard cap). The Manager option
decides which switch starts on. `Choices` in `extensions/samsungkeyboard` (`controls` package) asks each switch in
turn and returns the first value that is on, or the keyboard's own value; its ids and values must match the lists in
`features/FeaturePatches.kt` (the smoke test checks the registry); the one id it cannot list, a non-preset clipboard
size, is handed in by the patch. A saved "Normal" survives, because picking it writes
every switch off.

**Read-once flags and direct boot.** The three floating-feature flags and the clipboard cap are stored by static
initializers, once per process, so those features are marked restart-required and their gates are evaluated when the
class loads. The app is directBootAware: a read-once flag whose class loads before the first unlock (swipe cursor,
one-handed, key vibration, GIF region, clipboard size) keeps its registered default until the keyboard process
restarts, because the engine only starts after unlock. This is not a regression against the old always-on patches. The
CSC read for GIFs and the toolbar cap are also treated as restart-required. The clipboard enforcer's empty-list guard
(an `ArrayList.isEmpty()` check before `get(0)`, which only avoids an exception) is not behind a switch.

**Re-patching.** A choice the user saved on the Patch settings screen wins over a different Manager option: the option
only sets the registered default, and the saved choice is kept.

**Always incognito.** The only incognito row is "Always use incognito mode" (samsungkeyboard.always_incognito): the
keyboard's own incognito check answers yes.

Build time only, not shown on the screen (nothing to switch): Disable telemetry, Stop remote updates, Remove internet
permission, Change package name, Change app name and Enable non-One UI ROM support (manifest, resource and
wholesale-return edits; see [What cannot be toggled at runtime](#what-cannot-be-toggled-at-runtime)). Not run on a device.

## App-specific Java helpers

When a feature needs logic (list filtering, URL rewriting, reflection), put it in a per-app
extension. Read switches through `HevalSettings` with `compileOnly` access to the core. (The
LinkedIn extension so far only needs `compileOnly(project(":extensions:linkedin:stub"))` for
LinkedIn's own classes.) For example:

```kotlin
// extensions/<app>/build.gradle.kts
dependencies { compileOnly(project(":extensions:hevalcontrols:core")) }
```

```java
public static List<Object> filterFeed(List<Object> items) {
    if (!HevalSettings.isEnabled("linkedin.hide_promoted")) return items;   // stock
    try {
        // ... filter ...
    } catch (Throwable failure) {
        HevalSettings.reportFailure("linkedin.hide_promoted", failure);    // class + frame only
        return items;                                                       // stock on error
    }
}
```

`reportFailure` keeps only the exception class and the first `app.template.extension` frame,
never the message. The screen then shows the feature as "Failed, using stock behaviour" for the
rest of the process.

## List settings (pickers)

Added 2026-11-03 for "Hidden countries" in Sofascore and FotMob. A list setting is not a switch: the
user picks items to hide from a checklist, and the app extension asks whether a key is hidden. The
app-side hooks live in the per-app extensions; the framework only stores the picks, offers the
options and draws the picker.

**Declare** it with `HevalListFeature` and register it like a switch, through `featurePatch` or
`host.register` from a patch that already edited the hook sites:

```kotlin
internal val HIDDEN_COUNTRIES = HevalListFeature(
    id = "sofascore.hidden_countries",          // permanent: names the saved picks
    name = "Hidden countries",
    description = "Leagues and matches from the countries you pick are hidden.",
    category = "Leagues",
    restartRequired = false,                    // true when the app reads the list once per process
    dependencies = emptyList(),                 // switches that must be on for the list to apply
)

val hideCountriesPatch = sofascoreControls.featurePatch(HIDDEN_COUNTRIES) { /* hook sites */ }
```

`HevalListFeature(...)` is `HevalFeature(kind = HevalFeatureKind.LIST, default = false)`. A list
can never be on by default (an empty list is the default and is stock) or build-time-only; the
`HevalFeature` constructor rejects both.

**Read** it from the app extension (`compileOnly(project(":extensions:hevalcontrols:core"))`):

| Java API (`HevalSettings`) | What it does |
|---|---|
| `static Set<String> getHidden(String listId)` | The keys to hide right now. Immutable, shared, never null: one volatile read and one map lookup, no IO, no allocation. Empty before the engine starts, on engine failure, pause, safe mode, an unknown or switch id, or a dependency that is off. A change replaces the set, so don't cache it. |
| `static boolean isHidden(String listId, String key)` | `getHidden(listId).contains(key)`; false for a null key. Never throws. |
| `static boolean isEnabled(String listId)` | True while the effective list is non-empty, so a smali gate can skip the filter cheaply. |
| `static void registerOptions(String listId, Map<String,String> keyToLabel)` | Static seed options (a bundled list), in memory for this process only, merged across calls. Call it from code that runs at process start so the picker has them. |
| `static void reportOptionsSeen(String listId, String key, String label)` | The app showed this option; the picker will offer it. Persisted under `o.<id>`, written in a background batch about 1.5 s after the first new option. A known key with the same label costs two map lookups and no IO. |
| `static void reportOptionsSeen(String listId, Map<String,String> keyToLabel)` | The same for several options. |
| `static void setOptionIconProvider(String listId, HevalSettings.OptionIconProvider provider)` | Optional per-option icon (null removes it): `provider.iconFor(key)` returns a short text such as an emoji flag, or null. In memory for this process only, like the seeds; icons are never saved and never decide what is hidden. Register it with the seeds. A provider that implements `HevalSettings.OptionImageProvider` (which extends `OptionIconProvider`) also answers `imageUrlFor(key)`: an https image the picker swaps in for the text icon once loaded. |
| `static String optionImageUrl(String listId, String key)` | The picker's image lookup: the provider's URL, trimmed, or null when the provider has no images, answers null, or answers anything but `https://<host>...` of at most 512 printable-ASCII chars. Never throws. |

For the settings screen (also public): `setHidden(String, Set<String>)`, `setHidden(String, String,
boolean)`, `clearHidden(String)`, `pickedHidden(String)` (the picks ignoring pause and safe mode)
and `options(String)` (seeds, then persisted and pending seen options, whose labels win, plus every
picked key, labelled by its key when nothing names it, so a pick can always be undone).

Rules and limits:

- Keys are any non-empty string up to 100 characters without a tab or line break (use a stable
  key such as a country code or the app's own id, not the label). Labels are trimmed, have tabs and
  line breaks replaced and are cut to 120 characters; an empty label becomes the key.
- At most 500 picks and 500 persisted options per list; further new options are dropped. Unknown
  and switch ids are ignored by every call.
- "Reset all to defaults" empties every list; the seen options stay (they are not a choice).
- A restart-required list counts as pending when its effective picks differ from the process
  start, not only when it turns on or off.
- The app should never let the list hide everything it needs (Sofascore's sports filter keeps the
  full list when every item is hidden); that rule belongs in the app extension.

Example (app extension):

```java
public static List<Country> filterCountries(List<Country> countries) {
    if (!HevalSettings.isEnabled("sofascore.hidden_countries")) {
        for (Country c : countries) HevalSettings.reportOptionsSeen("sofascore.hidden_countries", c.alpha2, c.name);
        return countries;                                         // stock
    }
    Set<String> hidden = HevalSettings.getHidden("sofascore.hidden_countries");
    List<Country> kept = new ArrayList<>(countries.size());
    for (Country c : countries) {
        HevalSettings.reportOptionsSeen("sofascore.hidden_countries", c.alpha2, c.name);
        if (!hidden.contains(c.alpha2)) kept.add(c);
    }
    return kept.isEmpty() ? countries : kept;
}
```

**Screen.** A list row shows the name, the description and a state line ("None hidden", "3
hidden", "3 hidden (paused)", "3 hidden, restart required") with an "Edit" hint; it is spoken as a
button. Tapping it shows the picker in place of the main screen: the name and a "Done" button, the
description, the "N hidden" summary (a polite live region), a note when pause, safe mode or a
dependency keeps the picks from applying, a search field (case- and accent-insensitive, on the
label and the key), "Clear all" (it turns into "Undo clear" until the next change) and an
alphabetical checklist (locale collation). Every tap is saved at once. Each checklist row is one
48 dp+ focus stop, announced as a checkbox with its label and "Hidden" or "Shown". Back or Done
returns to the main screen; the open picker and its search survive rotation and theme changes.
With no options yet it says "Nothing to pick yet. Items appear here after the app has shown them."

**Icons** (2026-11-03, for country flags): when the list has an icon provider, each row draws its
icon in a fixed-width column before the label (a row without one keeps the column empty, so labels
line up; a list without any icons looks as before). Sorting and search use only the label and the
key, and the row is spoken by its label, never the icon. `HevalSettings.optionIcon(listId, key)`
is the picker's lookup: it drops a blank, multi-line or over-32-character answer and a provider
that throws. `OptionIcons` (core) builds the emoji: `countryFlag("DE")` (regional-indicator pair,
only for two letters A-Z), `subdivisionFlag("gbeng")` and the `ENGLAND`, `SCOTLAND`, `WALES`,
globe and trophy constants. Sofascore maps its alpha2 keys (EN, SX = Scotland, WA, NX = United
Kingdom, TU = Tuvalu, SW = Sint Maarten) and region slugs in `extensions/sofascore` `CountryIcons`;
FotMob maps its FIFA codes through a FIFA -> ISO table in `extensions/fotmob` `CountryIcons` (ANT,
Netherlands Antilles, has no flag). Both are checked by `CountryIconsTest`
(`:extensions:<app>:testDebugUnitTest`). A font without a flag shows the two letters instead.

**Images** (2026-11-03): a provider that implements `HevalSettings.OptionImageProvider` also names
an image per option, from the app's own image server (the same picture the app shows), and the
picker uses the emoji as the instant and offline fallback. `HevalSettings.optionImageUrl(listId,
key)` keeps only `https://<host>...` URLs of at most 512 printable-ASCII chars and never throws. A
separate interface, not a default method, so a provider without images needs no change whatever the
extensions' desugaring. `ui.OptionImageLoader` draws a row's text icon at once and loads the image
off the main thread: a pool of 3 background-priority daemon threads that takes the newest request
first (rows on screen before the ones scrolled past), `HttpURLConnection` with a mobile browser
User-Agent, 5 s connect and read timeouts, only a 200 answer over https, at most 256 KB. Redirects
are followed by hand (2026-11-25): at most 3, and each `Location` must resolve to an https URL
before it is requested, so an http hop is never contacted (`ImageRefresh.redirectTarget`). `BitmapFactory` decodes it with `inSampleSize` and the result is scaled to fit the
32 dp column (an `ImageView` over the text icon in the same `FrameLayout`, so rows stay aligned).
Cache: an `LruCache` of 4 MB of bitmaps, plus PNGs in `getCacheDir()/heval_icons/<sha1(url)>.png`
(5 MB at most, the oldest written go first; a file older than 30 days is fetched again and kept if
that fails in any way, a timeout or an exception included, `ImageRefresh.refreshOrStale`; covered by
`ImageRefreshTest`). The image view is tagged with its URL, so a recycled row never gets the image of the
option it showed before. A failure keeps the emoji, silently, and is not retried until the picker
opens again. The image is not focusable or spoken; the row is still read by its label. Sofascore:
`https://img.sofascore.com/api/v1/country/{alpha2}/flag` for every two-letter key (slug keys have
none); its competitions picker uses `https://img.sofascore.com/api/v1/unique-tournament/{id}/image`
over the country's flag (from the category seen with the competition in this process) or a trophy
(`CompetitionIcons`, checked by `CompetitionFilterTest`). FotMob: `https://images.fotmob.com/image_resources/logo/teamlogo/{code lower case}.png` for
every country code, ANT included (INT and INT-2 have none); its competitions picker uses
`https://images.fotmob.com/image_resources/logo/leaguelogo/{id}.png` over the flag of the league's
country (`CountryData`) or a trophy (`CompetitionIcons`, checked by `CompetitionFilterTest`). Both are checked by `CountryIconsTest`,
and `assertOptionIconsWired(..., images = true)` in the smoke tests checks the provider implements
`OptionImageProvider` and `ListPicker` calls `optionImageUrl` and `OptionImageLoader.bind`.

**Diagnostics** list a list feature as `<id>: <state>, list, picked=N, hidden_now=N, options=N`:
counts only, never keys or labels.

## What cannot be toggled at runtime

A runtime switch needs a code path where both the stock and the patched behaviour still exist.
These cannot have one:

- **Manifest edits.** Removed or added permissions, `<meta-data>` (Firebase or analytics
  deactivation), `<queries>`, package renames, removed providers or receivers. The app's own
  components could in principle be enabled or disabled with
  `PackageManager.setComponentEnabledSetting`, which applies after a restart. Removed permissions
  and meta-data cannot.
- **Resource edits.** XML defaults, layouts, strings, drawables.
- **Signature and identity.** "Spoof signature", "GmsCore support" (string rewrites across the
  dex), package names.
- **Structural bytecode changes.** Superclass swaps, deleted classes or methods, a wholesale
  `returnEarly` on methods without a stock path, or rewrites of hundreds of call sites, where
  each gate costs a call.
- **Process-start decisions.** SDK initialisation in `Application.onCreate`, dependency
  injection graphs, caches. Register these with `restartRequired = true`. The screen then shows
  a "Restart" badge and a "Restart now" bar.
- **Native libraries** and anything decided server-side.

Register these with `buildTimeOnly = true` if they should appear on the screen.

## Crash guard and safe mode

The crash guard is based on HushMessenger's `CrashGuard`:

- **Start record.** Every main-process start writes a record, `"<pid> <wall ms>"`.
- **Quick crash.** At the next start, the previous run counts as a quick crash in two cases:
  - On Android 11+: the exit history (`getHistoricalProcessExitReasons`) reports a Java crash,
    a native crash or an ANR within 60 s of the start.
  - On Android 10 and older: our uncaught-exception handler appended ` crashed` within 60 s.
- **Safe mode.** After three quick crashes in a row, safe mode turns on (`_safe_mode`, written
  with `commit()`), and every runtime feature answers stock. The process shows a toast.
- **Reset.** A process that stays alive for 60 s resets the streak.

The screen shows a safe-mode banner with two buttons:

- **Resume** turns safe mode off.
- **Resume paused** turns the global pause on first, so the user can switch features back on one
  at a time.

The limits are stated in the UI, too. Safe mode cannot help when:

- the crash comes from a patch-time change;
- the crash happens before `InitProvider` runs (for example in `attachBaseContext`);
- it is a native crash on Android 10 or older;
- the app was installed with Root Mount: `InitProvider` is not registered there, so the crash
  guard is never armed and no start records are written. A safe mode saved earlier is still
  honoured by the lazily started engine. Opening the screen through the mount host does not change
  this: the factory hook deliberately does not arm the guard.

## Settings screen

`HevalControlsActivity` is a framework `Activity` with views built in code.

**Main screen, from top to bottom:**

1. **Header**, then an information card: the app version, "patched for", the bundle version,
   the feature counts and the runtime status.
2. **Banners**: safe mode, engine failure, unreadable registry, and pending restarts with a
   "Restart now" button.
3. **Master switch**: "Pause all patches".
4. **Feature rows**, one collapsible section per category (2026-11-09: an icon and a chevron on the
   header; 2026-11-11: the header reads "N of M on", in accent when something is on; when the screen
   has a search field (8+ features) a section starts collapsed unless one of its rows is on; a
   category whose name contains "spoiler" is listed first; core `Sections.java`). An enabled row has
   a 4 dp accent bar at its start and a bold accent "On"; descriptions are 14sp, cut at two lines
   (the spoken description keeps the full text). While a description is cut (2026-12-18, issue
   #274), a circled "i" button beside the row's switch or action opens a dialog with the feature
   name, the full description, what it needs and its restart or patch-time note; a tap elsewhere
   on the row is unchanged, the button hides when the text fits, and rotation dismisses the dialog
   (`ui/RowInfo.java`, `RowInfoTest`). A search field above the sections (shown from 8
   features on) filters rows by name, description or category. Each row has an icon (the
   feature's `icon` key, else its category's: `ui/Icons.java`, drawn in code, no resources), a
   name, a description, a state line and, for restart-required features, a "Restart" badge. A
   list feature's row opens its picker (see [List settings](#list-settings-pickers)). Switches
   that share a `choice` title in one category (2026-11-09) are one row with a picker dialog
   ("Normal" plus one entry per switch; picking one turns its switch on and the others off): the
   animation-speed pairs of Sofascore, FotMob and Flashscore. The switches, ids and hooks are
   unchanged. In the registry the optional tenth field is the icon key and the eleventh the
   choice title (earlier optional fields are written empty when a later one is present).
5. **Appearance**: a theme cycle (System, Light, Dark, AMOLED black).
6. **Diagnostics**: "Copy diagnostics".
7. **App**: "Restart app", and "Reset all to defaults" with an inline confirmation.

**Row states:** On, Off, Off (paused / safe mode / needs X), Restart required, Unsupported (a
dependency that is not in this APK), Failed, and Applied at patch time.

**Accessibility:**

- Each row is one focus stop, announced as a switch with its state (`setStateDescription` on
  API 30+). A list row is announced as a button with its "N hidden" state; picker rows as
  checkboxes. A row's info button (shown only while its description is cut) is a separate
  button, "Full description of <name>".
- Headings are marked on API 28+.
- Touch targets are at least 48 dp.
- Changes are announced.
- The root ignores touches while it is obscured (tapjacking).

**Layout and system UI:**

- Edge-to-edge insets include the display cutout.
- The light or dark system bar icons follow the palette.
- Back closes the reset confirmation through `OnBackInvokedCallback` on API 33+, with
  `onBackPressed` below that.
- The layout direction follows the locale. The host's `supportsRtl` still decides whether RTL
  applies.

**Diagnostics** contain versions, the device model, flags and feature states (list settings as
counts only). Failures appear as an exception class and frame only. The report has no account data,
app content or identifiers.
The clipboard copy is marked sensitive.

**Profiles, export and import** (2026-11-09). A "Profiles" section above Appearance: "Save current
settings as a profile" (a name of 1 to 40 characters, at most 20 profiles, kept in their own
`heval_profiles` file so "Reset all to defaults" never removes them), one row per saved profile
(Apply or Delete), "Copy settings", "Share settings" and "Import settings from the clipboard"
(with a confirmation that says how many settings it applies). The text is
`hevalcontrols-settings:1` followed by one line per choice (`f TAB id TAB 1|0` for a switch,
`l TAB id TAB key` for each picked key of a list), written by `SettingsTransfer.export` and read by
`SettingsTransfer.parse`; it holds choices only, not the pause, safe mode, theme or the options a
picker has seen. Importing is forgiving: records for features this app does not have, of the wrong
kind or with a bad value are skipped and counted, text without the header is rejected, and a list
missing from the text is imported as empty (the text is a snapshot). A profile or import is applied
in one write (`HevalSettings.applyChoices`). Covered by `SettingsTransferTest`; the screen part has
not run on a device.

**Calm mode** (2026-11-09) is a one-tap row at the top of the Profiles section, shown when the registry has
at least one switch with the `calm` flag (`HevalFeature(calm = true)`, the twelfth registry field, `1`). It
first saves the current choices as the profile "Before Calm mode" (replacing an older one), then turns every
calm switch on in one write; nothing else changes, so turning it off is applying that profile. Since
2026-11-25 (`ui.CalmMode`, covered by `CalmModeTest`) Calm is applied only after that profile is saved: when
there are already 20 profiles and none is called "Before Calm mode", or the save fails, nothing changes and
the screen says why (delete a profile to free a slot). When every calm switch is already on (by the saved
choice, ignoring pause and safe mode), a tap saves and writes nothing and only confirms, so a repeated tap
never replaces the baseline with a state that is already calm. If some calm switches were turned off by
hand after Calm, a new tap counts as a new activation and saves that state as the baseline. The flag is set
on (checked against the code 2026-11-23):

- FotMob (9, plus `hide_predictor_promos` since 2026-12-14): `spoiler_free`, `spoiler_notifications`, `spoiler_lists`, `spoiler_match_page`, `spoiler_widget`,
  `hide_betting_content`, `disable_rating_prompts`, `disable_plus_promo_popup`, `hide_promo_cards` (2026-11-29).
  Not `spoiler_keep_final`.
- Sofascore (14, plus `spoiler_standings` since 2026-12-15): `spoiler_free`, `spoiler_notifications`, `spoiler_lists`, `spoiler_widget`,
  `spoiler_match_page`, `hide_betting_content`, `disable_rating_prompts`, `block_marketing_notifications` and the
  six `hide_modal_*` pop-up switches. Not `spoiler_keep_final`.
- 365Scores (6): `spoiler_free`, `spoiler_notifications`, `spoiler_lists`, `spoiler_match_header`,
  `spoiler_status`, `spoiler_winner`.
- Flashscore (5, plus `spoiler_match_page` and `spoiler_standings` since 2026-12-15): `hide_betting`, `spoiler_free`, `spoiler_notifications`, `spoiler_lists` and, since 2026-11-23,
  `block_marketing_notifications` (a promotional push is noise, like Sofascore's).

Truecaller has no Calm switches. Not run on a device.

**Extension points** (not built yet): none open at the moment; a launcher shortcut and translations
remain on the list below.

## Registry format

The host patch writes the registry string into `Registry.encoded()` with a `const-string/jumbo`
instruction. It does not use `returnEarly(String)`, because that emits unescaped smali and breaks
on tabs and line feeds.

Version 1 looks like this:

```
hevalcontrols-registry:1
<id> TAB <name> TAB <description> TAB <category> TAB <default 0|1> TAB <restart 0|1> TAB <buildTimeOnly 0|1> TAB <dep,dep>
```

Rules:

- Text fields escape `\`, tab, LF and CR as `\\`, `\t`, `\n` and `\r`.
- The decoder skips malformed or duplicate records, drops invalid dependency ids, ignores
  trailing fields (so appending a field stays version 1), and never throws.
- A different header version gives an empty, unsupported registry. Every hook then answers
  stock, and the screen asks for a repatch.
- An optional ninth field is the kind (2026-11-03): `list` marks a list setting; empty, missing or
  any other value is a switch. The encoder writes it only for lists, so a registry of switches
  encodes byte-for-byte as before and stays version 1. A list record is always default off; one
  with buildTimeOnly `1` is skipped as malformed.
- A page row (2026-12-17) has the kind `page` and a thirteenth field, the fully qualified class in
  the app's extension that builds the page (fields ten to twelve are written as usual). A page
  record without a valid class, or with buildTimeOnly `1`, is skipped.

## Page rows

A page row (`HevalPageFeature`, kind `PAGE`) opens a settings page that the app's own extension
builds, for settings that are not on/off switches (for example the floating bar's "Navigation bar"
page with sliders and a live preview, Truecaller and FotMob, #260). The class named by `page` must
have `public static View create(Activity activity, Runnable close, Runnable restart)`. The settings
screen loads it from the app's class loader (the name comes from the patch-time registry, never from
an intent) and shows the view in place of the main screen; back or `close` returns, `restart`
restarts the app. A page row is never on, is not saved, exported or imported, and is not part of
profiles or Calm mode: the page keeps its own values (the Navigation bar page uses the app's
`heval_navigation_bar` preferences) and shows its own restart note. Dependencies work as for any row:
one missing from the APK makes the row Unsupported. The registering patch should `classDefBy` the
page class so a missing class fails at patch time.

The fixture `extensions/hevalcontrols/core/src/test/resources/registry-v1.txt` pins the format on
both sides (switches only, unchanged since version 1), and `registry-v1-lists.txt` pins a registry
with lists, `registry-v1-pages.txt` one with a page row. The Kotlin encoder test and the Java decoder
test both read them.

## Testing

| What | Command | What it covers |
|---|---|---|
| Core JVM unit tests | `.\gradlew :extensions:hevalcontrols:core:testDebugUnitTest` | Registry decode and versioning, defaults, toggle and persistence on a fake store, pause, safe mode, fail-open, dependencies, restart-pending, unknown ids, crash-guard counting and resume. `HevalSettingsListTest`: list picks, pause, safe mode, dependencies, reset, seen options (persistence, bounds, background batch) and seeds. |
| Patch-side tests | `.claude\tools\run.ps1 resource_guard.py gradle -- :patches:buildAndroid :patches:test --tests "HevalControls*"` | `HevalControlsTest` covers the encoder against both fixtures, that switch records keep eight fields, feature and list validation, the manifest components, the gate helpers and that the Truecaller host is available on every installer (Root Mount included). `HevalControlsPatcherTest` runs a test-only host, a switch and a list feature through the real patcher on `apks/nativecamera/base.apk` (skipped without it); the six app smoke tests assert the factory override and the per-app mount host. |
| UI JVM unit tests | `.\gradlew :extensions:hevalcontrols:testDebugUnitTest` | `CalmModeTest`: Calm is not applied when the profile store is full or the backup fails, and a repeated tap keeps the first baseline. `ImageRefreshTest`: a failing refresh keeps the stale image, redirects only to https. |
| Lint | `.\gradlew :extensions:hevalcontrols:core:lintRelease :extensions:hevalcontrols:lintRelease` | Checks API levels against minSdk 23. |

CI (`release.yml`, step "Test") runs both `:extensions:hevalcontrols:core:testDebugUnitTest` and
`:extensions:hevalcontrols:testDebugUnitTest`, together with `:patches:test` (the HevalControls
patch-side tests; the APK-based ones skip there) and the other extension tests. Lint is not run in CI.

## Known limits and next steps

- **Other processes.** A secondary process starts the engine lazily and reads the choices once.
  The change listener does not reach across processes, so a change applies there after a
  restart. The crash guard runs in the main process only.
- **Root Mount** keeps the stock manifest, so `InitProvider` and `HevalControlsActivity` are not
  registered (the patch still adds them; mount ignores them). The patched dex runs, so the
  features work: the first hook starts the engine lazily through
  `ActivityThread.currentApplication()`, answering the registered defaults until the Application
  exists and the saved choices after that. The screen is reachable on API 28+ through the app's
  stock non-exported host (`mountHost` in `hevalControlsPatch`): the factory override swaps the
  host's class name for the screen only when the private action matches. Apps without an
  `AppComponentFactory`, and Sofascore on API 26/27, keep the row hidden. What is still lost: the
  crash guard and the safe-mode toast (`InitProvider` never runs); the engine itself stays lazy.
  Because the feature patches depend on the host, the host stays available on Root Mount;
  making it unavailable would remove every converted patch there.
- **Restart-required features are informational.** `isEnabled` returns the current choice. The
  screen counts differences from the process start.
- **Hook failures** are kept in memory only, for the current process.
- **Not built yet:** a launcher shortcut (LinkedIn replaces its own dynamic shortcuts, so one
  added by us would be removed), a search over the settings screen, import and export, and
  translations. Saved profiles (`ui.Profiles`) and Calm mode are built; see above.
- **RTL:** in an RTL layout, LTR values such as "4.1.1261 (216900)" in the information card are
  reordered by bidi ("(216900) 4.1.1261"); they should be forced LTR.

## Credits

The engine rules, init provider, crash guard, view helpers, settings screen structure and patch
gate shape are based on [SysAdminDoc/HushMessenger](https://github.com/SysAdminDoc/HushMessenger)
(GPL-3.0) at `5ae3ddf`. They were modified on 2026-10-14. Each ported or adapted file carries a
header that says what was taken and what changed, and the repository `NOTICE` has the entry.
