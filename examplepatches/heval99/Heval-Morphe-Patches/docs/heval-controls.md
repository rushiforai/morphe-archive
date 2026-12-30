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
- [Smart Launcher features](#smart-launcher-features)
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
| `StatsText` (core) | Lays out match statistics as aligned plain text for "Copy match statistics" (Sofascore, FotMob). |
| `InitProvider` | A non-exported ContentProvider that starts the engine and the crash guard before `Application.onCreate`. |
| `ui.HevalControlsActivity`, `ui.Views`, `ui.Palette`, `ui.Diagnostics` | The settings screen, with every view built in code. |
| `ui.ListPicker`, `ui.OptionImageLoader`, `ui.ImageRefresh` | The picker of a list setting, and the loader and cache of its option images (see [List settings](#list-settings-pickers)). |
| `ui.Profiles`, `ui.CalmMode` | Saved profiles, and the Calm mode decision (see Calm mode below). |

The look (2026-12-23): a large title that moves into the bar on scroll, rows as separate rounded tiles
(`ui.Segments`), a coloured icon circle per category, one search box style (`ui.SearchBox`) and a
52 x 32 dp switch with a check mark. On Android 12+ `ui.Palette` tints the surfaces from the wallpaper
(the light page background only half as strong), except in the AMOLED theme.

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
| `o.<id>` | A list feature's seen options (string set of `key TAB label`, at most 2000). |
| `g.<id>` | The groups of those options (string set of `key TAB group`), for lists shown as a tree. |
| `_paused` | The global pause. |
| `_safe_mode` | Safe mode. |
| `_theme` | The theme: `system`, `light`, `dark` or `amoled`. |

Writes use `commit()`, so a restart or a crash cannot lose them. Crash-guard records are separate
`AtomicFile`s in `filesDir/heval_controls/`.

## Adding Heval Controls to an app

**Selected in Manager or not.** Manager's simple mode installs the preselected patches and nothing else, so a patch
that is not preselected cannot be found there. A patch whose switches all start off (or whose lists start empty) is
therefore `default = true`: the app stays stock and the row can be found (Truecaller since #254; Sofascore, FotMob,
Flashscore, 365Scores and Samsung Keyboard since 2026-12-27). A patch with a switch that starts on, or that is
applied at patch time, changes the app as soon as it is selected and stays `default = false` unless everyone wants it.
Never turn such a switch's own start value off to get around this: users who have it on would lose it silently.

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

The usual rules still apply:

- Gate only concrete methods (`implementation != null`).
- Use `.method`, not `methodOrNull`, for mandatory anchors.
- Gate every overload that matters.
- Use stable anchors.

## Truecaller features

Truecaller 26.42.5 (2026-11-03). The switches defaulted on then, newer opt-in ones start off; its Manager patch keeps its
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
| `truecaller.group_calls_{person, person_day, none}` | Group calls (3 values of one choice; off = stock) | yes | the factory that returns the call log's grouper and the one call to the grouper (2026-12-26, 26.49.9); no effect while the classic call log is on |
| `truecaller.hide_in_recents` | Hide in recent apps (off) | no | `RecentsPreview`, registered first in `TruecallerApp.onCreate`; Android 13 or newer (2026-12-26) |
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
| `truecaller.floating_navigation_bar` | Floating navigation bar | yes | one `install` call right after the bottom bar is created; off by default; drawn solid, without blur, before Android 12 |
| `truecaller.hide_inbox_categories` | Hide inbox categories | no | the Messages tab list builder skips the Categories tiles while Recents is not empty; off by default |
| `truecaller.hide_important_senders` | Hide important senders | no | LazyColumn item skip |
| `truecaller.hide_surveys` | Hide surveys | no | survey eligibility check at index 0 (answers false; covers details view, block and after-call surveys, 2026-11-18) |
| `truecaller.hide_inbox_cards` | Hide inbox cards (off) | no | carousel skip in the Messages inbox builder |
| `truecaller.tap_call_history_to_call` | Tap call history to call (off) | no | ItemClick case of the call log event dispatcher (gate before the selection branch) |
| `truecaller.call_log_exact_time` | Show the time on older calls (off) | no | the new call log row builder's one time text call goes through a helper (extension `CallLogTime`) |
| `truecaller.block_patterns` | Block number patterns (words row, empty) | no | the return of the blocking engine's number series step (extension `BlockPatterns`) |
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

**Block number patterns** (#259, 2026-12-24). The user types patterns separated by commas: `#` is one digit, `*` any number
of digits, spaces, dashes, dots, slashes and brackets are ignored. At most 50 patterns count, each needs at least three fixed
digits, and an entry with anything else in it is skipped, so `*` alone never blocks everyone.
- A pattern that starts with `+` (or `00`) is compared with the number in international form; a number that arrived without a
  country code is completed with the phone's own country (SIM, else network).
- A pattern without `+` is national: it is compared with a number that arrived without a country code, and with numbers of the
  phone's own country, with and without the trunk digit (`0140*` matches +33 1 40 12 34 56 on a French SIM, never a foreign
  number). Without a known country only the number as it arrived counts. Numbers of up to six digits are compared as they are.
- Order: hidden numbers, exact block and allow rules, contacts, top spammers and countries come first, as in Truecaller. An
  allowed number or a contact ends the check, so a pattern never blocks one. Truecaller treats every caller as a contact while
  it has no Contacts permission, so patterns then block nothing.
- The patterns stay in Patch settings and are never written to Truecaller's block list, which syncs to its server. The match
  has no rule id and no label. Unblocking a number inside Truecaller does not remove a pattern (adding a contact or an allow
  rule does the same job).
- Calls only: Truecaller decides on messages with exact rules. Its newer blocking engine (`featureBlockingModuleRevamp`, off by
  default, switched by the server) does not use the series step, so with it on the patterns do nothing.

**Show the time on older calls** (2026-12-24): rows of the new call log show the time today and "Yesterday", the weekday or the
date before that; the switch adds the time in the phone's 12 or 24-hour format ("Yesterday, 14:05"). The classic call log is stock.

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
| `sofascore.hide_main_tab_{favorites, feed, fantasy, games, featured}` (5) | Hide main tabs | off | yes | the main screen's bottom tab list (`MAIN_TAB_NAMES` enum; the sport tab has no switch; Manager patch default on) |
| `sofascore.hide_match_chat` | Hide match chat | on (Manager patch, default off) | no | the chat button's motion helper at index 0 and its visibility sets (`hideChatButton`), match and league pages |
| `sofascore.turn_off_video_autoplay` | Turn off video autoplay | off (Manager patch, default on) | no | the embedded player's load-or-cue helper: its autoPlay argument goes through a `(Z)Z` value helper that answers false while on, so the video is cued, not loaded |
| `sofascore.hide_promo_<id>` (5 Remote Config keys since 2026-12-14) | Hide promo sections | off | yes | Remote Config boolean getter (`hidePromoSection`); world_cup, nba, sfl, utr, sevilla_marseille, afcon_tab, popular_players and world_cup_calendar removed 2026-12-14 (event over or already covered by Block marketing notifications / Hide main tabs) |
| `sofascore.hide_betting_content` | Hide betting content | on | no | its forced values |
| `sofascore.hide_gambling_popup` | Hide gambling warning pop-up | off (Manager patch, default on) | no | the Spanish responsible-gambling dialog's show method (static void(Context), index 0, `hevalReturnEarly`); opt-in because it is a regulatory notice (2026-11-26, issue #189) |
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
| `sofascore.low_memory_mode` | Low memory mode | off (Manager patch, default on) | yes | the app's one weak phone check (static (Context)Z with "DEV_MODE_SIMULATE_LOW_RAM", index 0, `hevalReturnEarly` true); 22 methods ask it (2026-12-27) |
| `sofascore.hidden_countries` (list) | Hide countries | off | yes | SportCategoriesResponse.getCategories (`filterCategories`), CategoriesForDateResponse.getCategories (`filterCategoryWrappers`), SearchResponse.getResults (`filterSearchResults`), the sportLiveEvents and getIndexedEventsPage request returns (`filterEventList`), the categoryScheduledEvents request return (`filterCategoryEvents`), seeds by `CountryFilter.init` at the end of ReleaseApp.onCreate |
| `sofascore.hidden_countries_only`, `sofascore.hidden_countries_sport` (list) | Only show picked countries, Hide countries in one sport (rows of the Hide countries patch) | off, empty | yes | the same sites; `CountryPicks`, see "Countries" |
| `sofascore.hidden_competitions` (list) | Hide competitions | off | yes | the same shared sites minus the leagues list, plus UniqueTournamentGroupResponse.getUniqueTournaments (`filterUniqueTournaments`); icons by `CompetitionFilter.init` (called from `CountryFilter.init`) |
| `sofascore.quick_hide` | Hide countries or Hide competitions (no patch of its own) | off | no | LeagueActivity onCreateOptionsMenu and its (UniqueTournament)V method (index 0 gates, chained with Spoiler-free's: `addLeagueItems`, `onLeague`); the Leagues tab's country row binder start, not gated (`onCountryRow`, reads the switch on every bind) (2026-11-23) |
| `sofascore.spoiler_free` | Spoiler-free mode | on | no | EventActivity and LeagueActivity onCreateOptionsMenu (`addMatchItem`, `addCompetitionItem`) and their (Event)V / (UniqueTournament)V methods (`onMatch`, `onCompetition`), and the tab builder's Event (`onHeadData`, read in Java, 2026-11-23); master of the seven rows below |
| `sofascore.spoiler_notifications` | Spoiler-free mode | on | no | FCMListenerService.onMessageReceived (`blocksPush`; the full-time push passes unless `spoiler_keep_final`); since 2026-12-26 also the matches of a marked competition that the app has shown (`EventCompetitions`) |
| `sofascore.spoiler_lists` | Spoiler-free mode | on | no | the match card of team and competition pages (`maskFeaturedMatch`, 2026-12-26); the team calendar's days and the match on Never Miss cards (`listScore`: scores and winner code, 2026-12-26); EventListScoreTextView.setText (`scoreText`), the match row binder's start (`markRow`); read in Java: the search row binder's return (`maskSearchScore`, 2026-11-23) |
| `sofascore.spoiler_widget` | Spoiler-free mode | on | no | the widget row builder's return (`maskWidgetRow`) |
| `sofascore.spoiler_match_page` | Spoiler-free mode | on | no | the shared text (`sharesNoScore`, 2026-12-26); read in Java (2026-11-29: also the Details module adder's list, `DetailModules.filterModules` drops the momentum, form, aggregate, shootout, summary, best-player and graph modules of a hidden page; they return after the page is reopened): every match header setEvent start (`onHeader`), the header base's setResultView (`onResultView`), setFootballGoals (gate, `hidesHeaderGoals`), the Details module base's setVisibility (`moduleVisibility`), the period score tables' and points graph's binds (`maskModule`), the share header bind (`maskShareHeader`) (2026-11-22); the tab builder (`filterTabs`), navigateToTab (`blocksTab`), the incidents adapter fill (`incidents`), the period groupings (`clearIfHidden`) and the share modal's incident reads (`shareIncidents`) (2026-11-23) |
| `sofascore.spoiler_standings` | Spoiler-free mode | on | no | `StandingsResponse.getStandings` and `CupTreesResponse.getCupTrees` returns (`SpoilerStandings.standings` / `cupTrees`): a table or knockout tree is dropped while a marked match of its competition is live, and after full time only with `spoiler_keep_final`; Calm mode |
| `sofascore.spoiler_keep_final` | Spoiler-free mode | off | no | no gate of its own: read by the shared decision `SpoilerFree.hidesScore` (lists, Compose rows, widget, match page) and the push rule; off = a marked match shows its score (and its full-time push) once its status is `finished` (2026-11-22) |
| `sofascore.spoiler_events` (list) | Spoiler-free mode | off | no | read by every spoiler hook; filled by the match page item |
| `sofascore.spoiler_competitions` (list) | Spoiler-free mode | off | no | read by every spoiler hook; filled by the competition page item |
| `sofascore.keep_screen_on` | Keep screen on | off | no | EventActivity `onResume()V` and `onPause()V` (index 0, `ScreenCalm.keepScreenOn` / `releaseScreen`) |
| `sofascore.clean_share_links` | Clean shared links | on | no | the image share helper's text argument (`ShareLinks.cleanShareText`), the four `appendQueryParameter` calls of the highlight link builder (`ShareLinks.appendQueryParameter`) |
| `sofascore.disable_screenshot_prompt` | Disable screenshot prompt | on | no | every `SharedPreferences.getBoolean` read of `PREF_SCREENSHOT_DO_NOT_SHOW_AGAIN` (`ScreenCalm.screenshotPromptHidden`) |
| `sofascore.open_links_in_browser` | Open links in browser | off | no | the static `(Context, String)V` Custom Tabs opener (gate after the stock data-sharing opt-out early return, `ExternalLinks.open`: the default browser by package like the stock fallback, never the chooser or Sofascore; stock code when it answers false) (2026-12-01) |
| `sofascore.time_24_hour` | 24-hour time | off | no | every app call to `DateFormat.is24HourFormat(Context)` goes to `HourFormat.is24HourFormat`, which answers true while on (2026-12-01) |
| `sofascore.start_sport_{football, basketball, tennis, ice_hockey, volleyball, handball, baseball, american_football, cricket, motorsport, rugby, mma, esports}` (13, one "Start sport" choice) | Start sport | off (Normal) | yes | `StartSport.take()` runs at the top of the home sport getter (the one static (Context)String holding `PREF_HOME_SPORT_V2`); the first answer per process goes into the getter's static String cache (the one the stock code reads first and the sport setter writes), so the main screen opens that sport on a cold start (seeded only while the cache is still null: a sport from a notification, deep link or restored state wins, and once the process is alive the cache holds the user's last sport) and later user changes work as stock. The sport row follows the database (`sport_order.isSelected`), which the app fills at start only when it is empty; `StartSport.selected` makes it store the start sport there too (2026-12-26). A choice hidden by Hide sports gets no answer. Static only, runtime NOT_RUN (2026-12-01) |
| `sofascore.date_order_{day, month, year}` (3, one "Date order" choice) | Date order | off (Normal) | yes | the app's one date skeleton lookup (static (String, Locale)String around `DateFormat.getBestDateTimePattern`) gets `DateOrder.locale(locale)`: en-GB, en-US or sv-SE order while a choice is on, so skeleton dates ("MMMd", "yMMdd") change order. "Year first" (sv-SE) only changes numeric dates that include a year; text-month dates and dates without a year look like Day first (CLDR reasoning, not tested). Dates built from literal SimpleDateFormat patterns (80 call sites) are not covered; month and day names stay in the phone's language. Static only, runtime NOT_RUN (2026-12-01) |
| `sofascore.competition_tab_{details, matches, standings, knockout, stats}` (5, one "Default competition tab" choice) | Default competition tab | off (Normal) | no | LeagueActivity.onCreate index 0 (`PageTabs.onCreate`: notes a page created without saved state) and the season observer (the onChanged holding "initialTab", "basketball", "football") where the initialTab extra turned out null: `PageTabs.competitionTab` answers the chosen tab once for a fresh page, and it is used only when the page's tab list has it (the adapter's own indexOf); otherwise the stock sport default (Details for football and basketball, Matches otherwise). Deep links with a tab and restored pages stay stock. Static only, runtime NOT_RUN (2026-12-18) |
| `sofascore.team_tab_{matches, standings, squad, top_players, statistics, media}` (6, one "Default team tab" choice) | Default team tab | off (Normal) | no | TeamActivity.onCreate index 0 (`PageTabs.onCreate`) and right after it stores the INITIAL_TAB extra in its field: with no extra, `PageTabs.teamTab` writes the chosen tab into the field only (the register keeps the extra for the stock Player stats check); the page selects it when the head flags arrive if the team has the tab, else stays on its first tab as stock. Details is the stock first tab, so it is not offered. Static only, runtime NOT_RUN (2026-12-18) |
| `sofascore.hide_trending_matches` | Hide trending matches | on | yes | the date page's loader of its popular matches answers null before the request is sent; the page leaves the Trending matches block out, as after a failed request. Pinned leagues then come first, in the order of Sofascore's own Leagues > Pinned > Reorder |
| `sofascore.hide_team_logos`, `sofascore.hide_row_{bell, live_stream, crowdsourcing}` (4) | Simpler match rows | off | yes | the Compose match rows leave a missing part out themselves: `MatchRows.logo` nulls the logo parameter of both team line constructors (EventTeamLine, CricketTeamLine), `liveStream` / `crowdsourcing` filter every read of those icons in the row drawing code, `bell` nulls the row end where it is drawn, only when it is the Bell type (won/drawn/lost marks stay; the row model itself may not lack an end). The older view rows (player and manager lists) keep theirs. Logos and bell seen on the emulator; no match with either small icon came up, so those two are static only |
| `sofascore.hide_card_{compare_teams, team_form, head_to_head, featured_players, community_corner, tennis_ranking, offer_banners}` (7) | Hide match cards | off | no | the Details module adder's list (`DetailModules.filterModules`, the same hook as Hide TV channels), by module enum name: COMPARE_TEAMS, COMPARE_TROPHIES, TENNIS_COMPARE, MMA_COMPARISON_INFO / TEAM_FORM, MMA_PREMATCH_FORM / PREMATCH_H2H / FEATURED_PLAYERS / EDITOR_COMMUNITY_CORNER / TENNIS_RANKING / NBA_BANNER, PROMOTION_BANNER, TORNEO_BANNER, OFFERS_BANNER; a renamed module is kept, a switch is registered only while the enum has one of its names; read when the page builds its modules. What each module shows is read from its name, not seen on screen. Static only, runtime NOT_RUN (2026-12-18) |
| `sofascore.hide_{competition, team, player}_tab_*` (21) | Hide X on competition / team / player pages | off | no | the page adapter's "set the tabs" method (one for all pages) starts with `PageTabs.visibleTabs`, which drops the hidden tabs when the list is of one of the three pages' tab enums; Details is never offered, and a list that would end up empty stays whole (2026-12-23) |
| `sofascore.player_tab_{statistics, matches, career_statistics, media, fantasy}` (5, one "Default player tab" choice) | Default player tab | off (Normal) | no | PlayerActivity.onCreate index 0 (`PageTabs.onCreate`) and right after it stores the SELECT_TAB extra in its field: with no extra, `PageTabs.playerTab` writes the chosen tab into the field; the profile observer selects it once if the player has the tab. A page opened from Fantasy still ends on Fantasy (stock selects it afterwards). Details is the stock first tab, so it is not offered (2026-12-23) |
| `sofascore.favorites_tab_{teams, competitions, athletes}` (3, one "Default Favorites tab" choice) | Default Favorites tab | off (Normal) | no | FavoritesRootFragment's view setup: index 0 notes the saved state (`PageTabs.onFavoritesView`); after the page callback is registered, `PageTabs.favoritesTab` answers the chosen tab for a view without saved state, and the adapter's own lookup and `setCurrentItem(int, false)` select it. A tab the app asks for (Ticket Tracker) is applied later and wins (2026-12-23) |
| `sofascore.hide_competition_card_{player_of_the_season, team_of_the_week, top_performances, player_updates, popular_players, featured_match, previous_winners, goat_vote, contributors}` (9) | Hide competition cards | off | no | LeagueDetailsFragment's one (List, state)ArrayList card builder (`CompetitionCards.filter`), by card enum name; the header, footer and unknown cards always stay, a switch is registered only while the enum has one of its names. Promotion banners have no switch: Block marketing notifications already hides those views (2026-12-23) |
| `sofascore.hide_inbox_tips` | Hide inbox tips | on (Manager patch, default off) | no | the coroutine that saves the app's own inbox messages (the `invokeSuspend` with "app_session" and `InboxMessageType.LOCAL_WELCOME`) returns Unit at once; tips already in the inbox stay, messages from Sofascore's server are not touched (2026-12-23) |
| `sofascore.hide_feed_{shorts, influencers}` (2) | Hide shorts and influencer videos | on (Manager patch, default off) | no | the Never Miss feed's group method: `FeedVideos.group` answers null for SHORTS_GROUP / INFLUENCER_VIDEO_GROUP right before the stock null test, so the place gets the next normal post and the group is not requested; the feed already keeps both kinds out of its normal posts (2026-12-23) |
| `sofascore.hide_news_words` (words) | Hide news with chosen words | empty (Manager patch, default on) | no, next refresh | index 0 of the news card builder (`NewsWords.hidden`, `NameRules.matches` on the headline and the text): null, which all its callers leave out (2026-12-27) |
| `sofascore.hide_finished` | Hide finished matches | off | yes | four of the eight calls of the app's day check (static (Event, day)Z), the ones whose day is a field of a page view model built from "ARG_TIMESTAMP": pinned leagues, an opened country, the popular matches, the list by time. They call `hevalShowsMatch` beside it: stock answer first, then `MatchFilter.keeps`; the pinned leagues' one calls `hevalShowsPinnedMatch` (`MatchFilter.keepsPinned`: finished matches only, the types do not apply to leagues the user pinned). Only on today's date and only status `finished`; cancelled and postponed matches stay (2026-12-24) |
| `sofascore.kickoff_hours` | Only show matches between two times (two times) | off (patch) / empty | yes | `MatchFilter.keepsPinned` (2026-12-26, 26.12.14); live matches and matches without a known state or start stay |
| `sofascore.copy_statistics` | Copy match statistics | off (patch and switch) | no | the statistics adapter keeps the shown rows, `EventActivity`'s menu gets the entry (2026-12-26, 26.12.14); no entry for MMA |
| `sofascore.hide_{women, youth, friendlies, lower}` (4, "Hide competition types") | Hide competition types | off | yes | the same calls but the pinned leagues' on every date, plus the sportLiveEvents request return (`MatchFilter.filterLive`). Women: gender tag (F without M or X), else competition gender, else team genders, else name. Youth: level tag or an age in the competition name, else that name, else two teams with an age (U19); college is not youth. Friendlies: tournament type FRIENDLY or a whole word in the name or slug. Lower leagues: by name, see "Sports and kinds". Mixed stays. Decided per match, no list of competitions. Favourites, search, team and league pages are stock (2026-12-24) |
| `sofascore.quiet_hours` (hours) | Quiet hours | empty | no | NotificationCompat.Builder.build start (`Alerts.quiet` sets the builder's own silent flag, so every notification of the app still arrives, without sound, vibration or pop-up) and the push receiver's `PREF_NOTIFICATION_TTS` read (`Alerts.speaks`) (2026-12-24) |
| `sofascore.alert_channels` | Separate red card and penalty alerts | off | no | the push receiver's one `NotificationSetting.getChannelId()` (`Alerts.channelFor`): "redcard" and "penalty" get a channel of their own, created on the first alert with the importance and sound of the stock one. The channels stay in Android's settings after the switch is turned off (2026-12-24) |
| `sofascore.delay_alerts_{30s, 1m, 2m, 3m, 5m}` (5, one "Delay alerts" choice) | Delay alerts | off (Normal) | no | the start of the push receiver's `onMessageReceived` (`DelayedAlerts.holds`): a push that opens a match is held as a whole and handed to the same method again later, so spoilers, quiet hours, channel, reading aloud and the update of an earlier alert are decided when it is shown. An inexact while-idle alarm plus a timer wake Firebase's own manifest receiver; `ReleaseApp.onCreate` asks again after a reboot (`init`), and the read-aloud service is started through `startSpeech`. Not exact: later than chosen while the phone sleeps (2026-12-25) |
| `sofascore.full_standings` | Full standings details | off | no | the Compose standings: the "is the difference in this sport's full table" test (`StandingsDetails.showsDifference`, football, futsal and minifootball), the row layout's isWide (`showsLogos`, full table only) and the cells' font scale check (`cellScale`, lets the text shrink to a narrow cell). Read when the table is built: reopen the page (2026-12-25) |
| `sofascore.copy_match` | Copy match details | off | no | EventActivity onCreateOptionsMenu and its (Event)V method (index 0 gates, chained with Spoiler-free's: `CopyMatch.addItem`, `onMatch`); no score before kick-off or while Spoiler-free hides it (2026-12-24) |
| `sofascore.calendar_tv` | Add TV channels to calendar entries | off (Manager patch, default on) | no | the TV block's setter setTvChannelsListData (index 0, `CalendarTv.remember`) and the calendar button right after its end time (`CalendarTv.addChannels`), the place "Add the stadium to calendar entries" uses too (2026-12-27) |
| `sofascore.lineup_hide_{ratings, events}` (2, "Hide in line-ups") | Hide in line-ups | off | no | football only: the arguments of the constructor calls that build a player on the pitch, a player in the list and his rating chip (`Lineups.rating`, `event`, `icons`). The age, value, height and rating breakdown overlays the user can pick stay (2026-12-24) |
| `sofascore.sheet_hide_{heatmap, rating, shotmap, compare}` (4, "Hide player sheet sections") | Hide player sheet sections | off | no | the constructor of the player sheet's state (`PlayerSheet.keep` on its section list; one lazy item per section, no separators). The class names are read from the generated toString texts at patch time. A sheet that would be empty stays whole (2026-12-24) |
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
countries, Sports, Match page, Competition, team and player pages (2026-12-18, renamed 2026-12-23), Never Miss (2026-12-23), Bottom tabs, Pop-ups and banners, Betting and promotions, Look and feel.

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
labels are "category · name" ("England · Premier League"). The picker is a tree since 2026-12-24 (owner
request): sport, then kind, then the competitions; see "Sports and kinds" under List settings. `SofascoreKinds`
reads Sofascore's own fields (gender, competition type, tournament type, the teams' national flag).
A whole kind can be picked ("All women's competitions", key `@football/women`), which also hides
competitions nobody has seen yet. A date-feed row only has ids, so it goes only when every id's kind is
already known. Entries seen before this version stay under "Not sorted yet" until a list shows them again. Both list patches depend on one unnamed hook patch (`sofascoreListFiltersPatch` in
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
competitions a day and a list keeps at most 2000 seen options (500 until 2026-12-24), which would leave no room for the ones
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
a marked event (pushes carry no competition id; since 2026-12-26 the event id is looked up among the matches the app has shown, so a marked
competition blocks those too, and a match never shown still alerts);
match lists blank every EventListScoreTextView cell of a marked match's row (scores, period scores,
aggregate, penalties, status) also on later updates, while the kickoff time cell stays; the widget
empties a marked match's score cells and shows its kickoff time as the status. Only the display
changes: the Event objects, sorting, the Live tab, live updates and stored favourites are stock.
Not covered: the match page header and tabs, search, favourites' match views, the chat, the goals in the graphs, shot maps and
statistics of Never Miss cards and the texts of their posts, team form, standings, the winner colour of team names, Wear, notifications the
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
  graph (not traced, goal markers may remain), Standings and Knockout (finished results only), featured players, the
  volleyball collapsed score while scrolling, chat message text, team form (finished matches only, so
  it matters only with Keep final scores hidden), standings form, basic event data and feed cards,
  favourites outside the Compose rows and the winner colour of team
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
| `fotmob.hide_onboarding_sheets` | Hide onboarding sheets | on | no | prompt queue observer: `PromptQueue.skips(tag)` before the prompt call, a skipped prompt answers the `HAS_NOT_TAKEN_TURN` enum constant; tags `WearOnboardingBottomSheet`, `video-onboarding`, `onboarding-dialog`, `card-offer` (2026-12-01), `pass-map-intro` (2026-12-24) |
| `fotmob.hide_notification_permission_prompt` | Hide notification permission prompt | off | no | the queue prompt that requests POST_NOTIFICATIONS answers `HAS_NOT_TAKEN_TURN` at once (gate at index 0 on p0); notifications then need the permission granted by hand (2026-12-01) |
| `fotmob.use_system_font` | Use system font | off | yes | font flag store (value helper), Typeface loader (index 0), `SystemFontPatch` (create, composeFamily, theme overlay) |
| `fotmob.disable_animations` | Turn off animations | off | yes | `AnimationSpeed` (getFloat redirect, ValueAnimator scale, transitions) |
| `fotmob.faster_animations` | Faster animations | off | yes | `AnimationSpeed` (half the system animator scale) |
| `fotmob.slower_live_refresh` | Slower live refresh | off | no | match page ticker limit 15 -> 30 (value helper) |
| `fotmob.hidden_countries` (list) | Hide countries | off | yes | LiveMatchesAndLeagueRank.<init> (`filterLiveMatches`), LeagueConverter.convert returns (`filterLeagues`), Suggestion constructors' league/team/match stores (`filterLeagueSuggestions`, `filterTeamSuggestions`, `filterMatchSuggestions`) |
| `fotmob.hidden_countries_only` | Only show picked countries (row of the Hide countries patch) | off | yes | the same sites; `CountryPicks`, see "Countries" |
| `fotmob.hidden_competitions` (list) | Hide competitions | off | yes | the same shared sites (`fotMobListFiltersPatch`); logos and seeds by `CompetitionFilter.init` (called from `CountryFilter.init`) |
| `fotmob.hide_women` / `hide_youth` / `hide_reserves` / `hide_friendlies` / `hide_lower` (checklist) | Hide competition types | off (patch and switches) | yes | the same shared sites; `CompetitionRules` (2026-12-24, 245) |
| `fotmob.hide_names` (words) | Hide competitions by name | off | yes | the same shared sites; the user's own words (`NameRules.matches`), also against the name on screen (2026-12-24, 245) |
| `fotmob.hide_finished` | Hide finished matches | off | yes | the match list site only (`filterLiveMatches`, 2026-12-24, 245) |
| `fotmob.spoiler_free` | Spoiler-free mode | on | no | PushMessagingService.onMessageReceived (index 0, `SpoilerFree.blocksPush`), the menu/activity_match_facts_v2 and menu/league_info builders (index 0, `addMatchItem` / `addCompetitionItem`); widget row via `SpoilerFree.hidesScoreInWidget` / `status`; the score rows via `SpoilerFree.hidesScoreInLists` (match page header: `hidesScoreOnMatchPage`, live-update notification: `hidesScoreInNotifications`) |
| `fotmob.spoiler_matches` (list) | Spoiler-free mode | - | no | marked on the match page; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_competitions` (list) | Spoiler-free mode | - | no | marked on the competition page; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_notifications` | Spoiler-free mode | on | no | what gets hidden: the push drop and the ongoing live-update notification; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_lists` | Spoiler-free mode | on | no | what gets hidden: the score rows in the match lists; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_match_page` | Spoiler-free mode | on | no | what gets hidden: the score at the top of the match page; needs `fotmob.spoiler_free` |
| `fotmob.spoiler_widget` | Spoiler-free mode | on | no | what gets hidden: the score in the live score widget and the team widget (`SpoilerFree.maskScoreInTeamWidget` on the OngoingMatchUiModel score strings, 2026-12-01, 243); needs `fotmob.spoiler_free` |
| `fotmob.spoiler_keep_final` | Spoiler-free mode | off | no | keeps finished marked matches hidden until un-marked; not in Calm mode (2026-11-22); needs `fotmob.spoiler_free` |
| `fotmob.hide_match_tab_ltc` / `_lineup` / `_table` / `_stats` / `_playoff` / `_h2h` | Hide match tabs | off (patch and switches) | no | `MatchTabs.add` replaces the tab's `ArrayList.add(descriptor)` in the match page tab list builder (one-for-one, registers: list, descriptor, the builder's Match, the key string), so the tab is left out; Facts and Odds have no switch (Odds: "Hide betting content"); a switch that is not registered reads as off (2026-12-01, 243) |
| `fotmob.hide_league_tab_*` (`knockout`, `fixtures`, `news`, `player_stats`, `team_stats`, `transfers`, `seasons`, `totw4`), `fotmob.hide_team_tab_*` (`news`, `matches`, `table`, `stats`, `squad`, `trophies`, `transfers`), `fotmob.hide_player_tab_*` (`matches`, `stats`, `history`) | Hide league, team and player tabs | off (patch and switches) | no, next page | the finished tab list of the page passes through `PageTabs.hideLeague` / `hideTeam` / `hidePlayer`; Table, Overview and Profile have no switch and a list never ends up empty (2026-12-23, 245; runtime NOT_RUN) |
| `fotmob.league_tab_*`, `fotmob.team_tab_*`, `fotmob.player_tab_*` (the same keys, plus `league_tab_table`) | Default league, team and player tabs | off (patch and options) | no, next page | one choice per page: `PageTabs.leagueStart` answers the league page's lookup of the asked-for tab when it was opened without one; `openTeam` / `openPlayer` move the pager once when the tabs arrive; links and notifications keep FotMob's tab (2026-12-23, 245; runtime NOT_RUN) |
| `fotmob.keep_screen_on_match` | Keep screen on in matches | off | no | `KeepScreenOn.onResumed` from `ActivityHooks`: `FLAG_KEEP_SCREEN_ON` on MatchActivity's window while on, cleared again when off; the tablet/foldable two-pane match view inside MainActivity is not covered (2026-12-01) |
| `fotmob.copy_match` | Copy match details | off (patch and switch) | no | first instruction of the row menu builder (`CopyMatch.addRowItem`) and of the match page's menu builder (`addPageItem`); 2026-12-24, 245 |
| `fotmob.calendar_tv` | Add TV channels to calendar entries | off (Manager patch, default on) | no | end of the TvSchedules constructor (`CalendarTv.remember`) and the one calendar entry builder, right after its end time (`CalendarTv.addChannels`); 2026-12-27, 246 |
| `fotmob.copy_statistics` | Copy match statistics | off (patch and switch) | no | the coroutine that builds the Stats rows (`CopyStatistics.keep`) and the match page's menu builder (2026-12-26, 246) |
| `fotmob.lineup_hide_ratings` / `lineup_hide_events` (checklist) | Hide in line-ups | off (patch and switches) | no, next draw | what the line-up drawing code reads (`LineUps`): two rating and two best-player reads, the team rating, the substitution list, and the event getter; 2026-12-24, 245 |
| `fotmob.quiet_hours` (hours) | Quiet hours | off | no | the answer of `DB_ALERTS_MUTED` in the push dispatcher (one read) and the live update worker (two reads) goes through `QuietAlerts.muted` / `mutedLive`; 2026-12-24, 245 |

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
live-update worker): a marked match counts as not started there, so they show the kickoff time. The
fixture row (competition and team pages, head-to-head list, two-legged tie sheet) draws its score from the finished and in-progress checks, so
until 2026-12-24 it still showed the score; those two checks, its red cards and the
won/drawn/lost colour are covered since then. So are, with "Keep final scores hidden", the score and
the bold winner of the team-vs-team row, and the aggregate in the match page header. Also since
2026-12-24 (246): red cards in the match rows, the form lines ("Last 5" on the team page, the Facts form
card) with their colour, who won a knockout tie in both brackets and the tie sheet (bold, struck through,
aggregate), the scores of match suggestions in search, and the previous match in the large team widget.
Not covered: the next round's box in a bracket, which names the team that went through; the
win/draw/loss totals of the head-to-head list; the match list of a player page; the shot map. Since 2026-12-01 (243, batch C-I) the match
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
UNCOVERED: a widget model cached before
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

Hidden countries (2026-11-03) keys are FotMob's league country codes (FIFA three-letter codes; `INT` national-team and `INT-2` club competitions, which match lists and search both call `INT`: `CountryData` in `extensions/fotmob` tells them apart by league id from the bundled big leagues (`res/raw/leagues_with_transfers`; 246 has no `available_leagues` any more), the last leagues list (saved in `heval_fotmob_countries`) and every leagues list loaded; while a league is unknown, a raw `INT` is hidden only when both are picked). Favourite leagues and favourite teams' matches always stay (FotMob's `FAVORITE_LEAGUES_JSON` / `FAVORITE_TEAMS_JSON`, re-read when they change). The picker is seeded with 217 FIFA codes plus the two International groups by `CountryFilter.init` from `ActivityHooks.register`, and the leagues list reports what it sees. The Leagues tab never goes empty (if every league would be hidden, the full list stays). The onboarding league picker uses the same leagues list, so it is filtered too; search filters leagues, teams (by league id) and matches, not players or referees; the widget and notifications are not filtered.

AMOLED black (2026-11-09, `fotmob.amoled_black`, default on once the patch is in, restart required) is a
runtime switch. The resource step (`amoledOverlayResourcePatch`) checks that the ten attributes of the night
`Base.Theme.FotMob.DayNight` still reference their stock grays (`nero_black`, `chinese_black`, `raisin_black`,
`dark_charcoal`) and adds a style `HevalAmoledOverlay` to `res/values/styles.xml` with the same ten
attributes at AMOLED values (`#0a0a0a` cards and Material surfaces, `#000000` bottom bar, `#141414` card
headers and unselected chips, `#121212` bottom sheets). `ActivityHooks.onActivityCreated` calls
`AmoledBlack.applyTheme`, which applies that style to the activity's theme when the switch is on and the
screen is in dark mode. The night theme itself and the shared colors are not edited, so the light theme is
untouched and the switch can turn the look off again. Not run on a device.

Hidden competitions (2026-11-03) keys are league ids ("47" is the Premier League); a stage or group league of the match lists (`ParentId` > 0, e.g. a qualification round) is keyed by its parent, as FotMob's own `League` picks a league's primary id, so all stages of a competition hide together (a league picked by its own id goes too, and search names a stage's league by the parent the match lists linked it to). Labels are "country · name" ("England · Premier League", "International (clubs) · Champions League"; the country part is the Hidden countries picker's name), so a kind lists its competitions country by country, the best football country first. Both list patches depend on one unnamed hook patch (`fotMobListFiltersPatch` in `fotmob/countries/ListFilterHooks.kt`) that edits every site once; `CountryFilter` holds the hooks, and each feature patch only rewrites its `patched()` getter (`CountryFilter.patched`, `CompetitionFilter.patched`) to true, so a hook skips the list whose patch is not in. A league goes when its country or its competition is picked; favourite leagues and favourite teams' matches still win. Filtered: match lists, the Leagues tab and onboarding's league picker (never emptied) and search (league hits by id, teams and matches by their `leagueId`). Options: the app's bundled big leagues (`res/raw/leagues_with_transfers`, 29 leagues; the full `available_leagues` file is gone in 246) are the in-memory seed, registered on a background thread by `CompetitionFilter.init`; the match lists (each league once per process, `CountryFilter.offerCompetitions`), the leagues list and search report the competitions the seed does not already name the same way (at most 2,000 are saved). Not filtered: league/team/match pages, the widget and notifications.

Competition types, own words and finished matches (2026-12-24) run in the same hooks, after the picked countries
and competitions; favourite leagues and favourite teams' matches win over them too, and the Leagues tab is never
emptied. Women's competitions are found by FotMob's own marks, then by name: the leagues list marks the league
(`League` label `,female:`), while the match list parser writes the league's gender on the teams (`Team` label
`, gender=`) and leaves the league's mark false; search has names only. Youth and reserve competitions have no
mark, so `NameRules` reads the English name of the competition and of its parent. Finished matches: only matches
whose start is on the phone's current day and that were played to an end (cancelled, aborted and postponed ones
stay); a competition without a match left is dropped. The filtered holder (`LiveMatchesAndLeagueRank`) is built and
read only by the match list's view model, so match pages, the widget, the live notification and alerts are not
touched. FotMob knows favourite matches in another place, so a single followed match is not kept.

Quiet hours (2026-12-24) answer for FotMob's own "mute all alerts" setting where an alert is decided, so FotMob drops
the alert itself and nothing arrives later; sync messages still work. The live match notification stops at the start
of the quiet hours, as it does when alerts are muted; since muted alerts end its worker for good, `QuietAlerts.mutedLive`
books FotMob's own wake-up for the end of the quiet hours.

Copy match details (2026-12-24) reads the app's `Match` when the entry is tapped and writes it with `MatchText.copy`:
names as in FotMob's own shared texts, score, competition, start, stadium when known and the web link. No score
before kick-off (FotMob's own started rule) and none where Spoiler-free hides it (the lists switch for the row menu,
the match page switch for the page).

Hide in line-ups (2026-12-24) leaves the models alone, so the player sheet, the statistics and the season ratings stay.
The team of the week is drawn by the same code and keeps its ratings (`LineupFilter.TOTW`). The substitution minutes in
the list of substitutes stay.

Turn off animations wins when both animation switches are on; it also registers first (Faster animations registers in
`finalize`), so the row shows it (2026-12-26). Use system font keeps the stock theme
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
| `flashscore.hide_news_words` | Hide news with chosen words (words) | News | empty (Manager patch, default on) | no, next refresh | `NewsWords.keep` where a section of a news page is made, on the articles of the trending and related blocks and on the match page's news; `NameRules.matches` on the title (2026-12-27) |
| `flashscore.hide_tv_listings` | Hide TV listings | Match page | on (Manager patch, default off) | yes | remote-config DETAIL_BROADCASTING_ENABLE (the match page's broadcasting listings) |
| `flashscore.hide_team_logos` | Hide team logos | Lists | on (Manager patch, default off) | yes | remote-config PARTICIPANT_LOGO_ENABLED, read by the ImageLoaderView participant image loader (2026-12-18) |
| `flashscore.keep_screen_on` | Keep screen on | Display | off (Manager patch, default on) | no | `ScreenOn` at the start of EventListActivity.onResume (adds FLAG_KEEP_SCREEN_ON) and onPause (always clears it) (2026-12-18) |
| `flashscore.clean_share_links` | Clean shared links | News | on (Manager patch, default on) | no | the news share's EXTRA_TEXT putExtra goes through `ShareLinks.putExtra`; the app link (OneLink, share experiment A/B) and its "get the app" line are removed and the article URL loses its utm_* parameters; unexpected text stays unchanged (2026-12-18) |
| `flashscore.amoled_black` | AMOLED black | Display | off (Manager patch, default off) | n/a | build-time only: a read-only "Applied at patch time" row, no switch |
| `flashscore.spoiler_free` | Spoiler-free mode | Scores and spoilers | on | yes | master switch: the long-press dialog on match list rows |
| `flashscore.spoiler_notifications` | Hide alerts for marked matches | Scores and spoilers | on | no | `isValid` of HandlerEventDuel/NoDuel/Report answers false for a marked event id |
| `flashscore.spoiler_lists` | Hide scores in match lists | Scores and spoilers | on | no | the duel row binder: `SpoilerFree.unmaskRow` first, `maskRow` before the return |
| `flashscore.spoiler_match_page` | Hide scores on match pages | Scores and spoilers | on | no | the match page tabs' `onCreateView` returns go through `SpoilerFree.tabView`; the four header fillers call `SpoilerFree.onHeader` before each return |
| `flashscore.spoiler_standings` | Hide standings during marked matches | Scores and spoilers | on | no | the three standings screens' `onCreateView` returns go through `SpoilerFree.standingsView` (stage or season of a marked match that is not over) |
| `flashscore.spoiler_keep_final` | Keep final scores hidden | Scores and spoilers | on | no | read by SpoilerFree only: finished marked matches stay hidden (rows, match page, standings) |
| `flashscore.spoiler_events` | Marked matches (list) | Scores and spoilers | empty | no | the marked event ids; remove one or clear the list to show scores again |
| `flashscore.hide_competitions` | Hide competitions | Match filters | off (Manager patch, default on) | yes | the "Hide this competition" row-dialog entry and `CompetitionFilter.filterEvents` in the event filter (`"FILTER_EVENTS: "` method) |
| `flashscore.hidden_competitions` | Hidden competitions (list) | Match filters | empty | no | competition template ids labelled "prefix · league name", picked here by sport and type or from a match |
| `flashscore.hide_finished` | Hide finished matches | Match filters | off (Manager patch, default on) | yes | `ListRules` through the two list hooks below (2026-12-24, like every row down to the end of this table) |
| `flashscore.start_times` | Only show matches between two times (two times) | Match filters | empty (Manager patch, default on) | yes | `ListRules` through the two list hooks (2026-12-26); live and unknown matches stay, a list where nothing fits stays complete |
| `flashscore.hide_women`, `.hide_youth`, `.hide_reserves`, `.hide_friendlies`, `.hide_lower` | Women's, Youth, Reserves, Friendlies, Lower leagues (checklist "Hide competition types") | Match filters | off (one Manager patch, default on) | yes | `ListRules` with `NameRules` on the competition's name |
| `flashscore.hidden_countries` (list), `.hidden_countries_only`, `.hidden_countries_sport` (list) | Hide countries, Only show picked countries, Hide countries in one sport | Match filters | empty, off (one Manager patch, default on) | yes | `CountryFilter` through the two list hooks; see "Countries" |
| `flashscore.hide_names` | Hide competitions by name (words) | Match filters | empty (Manager patch, default on) | yes | `ListRules` with `NameRules.matches` |
| `flashscore.quiet_hours` | Quiet hours (two times) | Notifications | empty (Manager patch, default on) | no | the one method that shows the app's own alerts returns at entry; the "may this alert be spoken" check answers false |
| `flashscore.alert_channels` | Separate alert types | Notifications | off (Manager patch, default on) | yes | `AlertChannels`: the match alert builder's channel id, and the end of `App.onCreate` |
| `flashscore.time_12_hour` | 12-hour time | Display | off (Manager patch, default on) | yes | `ClockText.time` at the start of the two time formatters |
| `flashscore.date_order_day`, `_month`, `_year` | Date order (choice; options as in Sofascore) | Display | off, "Normal" is stock (one Manager patch, default on) | yes | `ClockText.shortDate` / `longDate` at the start of the two day-and-month and the two full-date formatters |
| `flashscore.copy_match` | Copy match details | Lists | off (Manager patch, default on) | yes | `MatchActions.COPY` in the row's long-press dialog |
| `flashscore.calendar` | Add to calendar | Lists | off (Manager patch, default on) | yes | `MatchActions.CALENDAR` in the same dialog, for matches that have not started |
| `flashscore.lineup_hide_ratings` | Hide line-up ratings | Match page | off (Manager patch, default on) | no | `LineupRatings.filter` where the line-up models read a rating |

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
with the long press. The dialog offers "Hide score and alerts" or "Show score" while lists, match page and alerts are all hidden for that
match, else "Mark as spoiler-free" or "Remove the spoiler-free mark"; a competition hidden with its whole group shows "Competition
hidden with its group" (2026-12-26);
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
checked and removed. The list is read on every list rebuild, so a new pick needs no restart; the switch does (2026-12-26), because the app chooses its older or newer lists when it starts or changes sport. But the lists cache
their filtered events until they reload and no safe refresh trigger was found, so the dialog says the
change applies when the list reloads. R8 names (event entity, event model, league holder, league and its
id/template/name fields, the filter's type field) are resolved at patch time into stub accessors. Not
covered: team and competition pages, the Compose lists, search, the widget and notifications. Run on a
device: NOT_RUN.

List filters (2026-12-24, 26.12.2, `flashscore/competitions/EventFilterHooks.kt` and `ListFilterPatches.kt`, `ListRules` in
`extensions/flashscore`). Hide competitions had one hook, the event filter, but the main screen's list of competitions is
built from the unfiltered events, so a hidden competition kept its row there. A second hook in that builder (the only
method with "LeagueListDataProvider: build on UI thread") now filters its fresh copy of the events for Hide competitions,
Hide finished matches, Hide competition types and Hide competitions by name. An empty list would take the whole screen
content away, "All competitions" included, so a list that would lose everything first gets its finished matches back and
then stays as it is. The three new rules leave Favourites, a competition's own page and team pages alone (the filter's
type, its "one competition" flag and its tab). "Finished" is a known result (Finished, Retired, Walkover, After extra
time, After penalties, Awarded) of a match that started today, local time: postponed, cancelled and abandoned matches have
the same stage type in the app and stay. The app has no field for women's, youth or reserve competitions, so the types go
by the name in the app's language ("COUNTRY · Competition"), and for mixed competitions such as friendlies by both teams'
names (never for reserves). While one of these rules, or a long-press entry, is on, the app uses its older match lists
(`SpoilerFree.legacyListsWanted`), because the newer ones pass neither hook.

Copy match details and Add to calendar (2026-12-24, `MatchActionPatches.kt`, `MatchActions`) are two more entries of the
row's long-press dialog. The text is the shared `MatchText` form; the score is left out for a match without one and for
every marked match. The link is the one the app's share button builds. The calendar entry opens the calendar app's "new
event" screen (two hours, no permission).

12-hour time and Date order (2026-12-24, `misc/clock/ClockPatches.kt`, `ClockText`): the app writes `20:45`, `31.12.` and
`31.12.2026` by hand and ignores the phone's settings, once for its View screens and once for its Compose screens. The
formatters are found by the `java.time` getters they call. Texts that reach the app ready-made from the server stay.

Quiet hours (2026-12-24, `misc/notifications/QuietHoursPatch.kt`) drops the app's own alerts and their voice between the
two times. Audio commentary, casting and background work are not alerts and stay. A push that Android shows by itself
never reaches the app, so it still arrives. Separate alert types (`SeparateAlertTypesPatch.kt`) gives goals, red cards,
starts, ends and line-ups a notification channel each, copied from the app's own match channel; sounds are picked in
Android's notification settings. Alerts in the voice channel, other alert types and a match channel the user turned off
stay as they are. Turning the switch off removes the channels at the next start.

Hide line-up ratings (2026-12-24, `lineup/HideLineupRatingsPatch.kt`) hands the line-up models no rating, which the app
already handles for competitions without ratings: no badge in the list, on the pitch and for substitutes, and a grey dash
where the pitch shows season averages. The Statistics and player pages keep their ratings. All of 2026-12-24: smoke-tested;
on the emulator too, except real alerts.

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
| `scores365.spoiler_notifications` | Spoiler-free mode | on | no | the notification handler (`blocksNotification`, surface 0) and, since 2026-12-26, the app's own in-app alert banner (`blocksInAppAlert`) |
| `scores365.spoiler_lists` | Spoiler-free mode | on | no | the row score formatter (`rowScoreText`, surface 1); since 2026-12-25 also a row's red cards and its flashing last goal, card or VAR check (`SpoilerScores`) |
| `scores365.spoiler_match_header` | Spoiler-free mode | on | no | the match page: the ScoreBoxView header (`afterScoreBox`, surface 2) and, since 2026-12-25, the tabs, the Details cards and the live tracker (`SpoilerTabs`), the summary pop-up and the stories button |
| `scores365.spoiler_status` | Spoiler-free mode | on | no | the status text of rows and the header (surface 3) |
| `scores365.spoiler_winner` | Spoiler-free mode | on | no | winner hints of rows and the header (surface 4); since 2026-12-25 every read of the winner, the qualified team and the result line (`SpoilerScores`) |
| `scores365.spoiler_other` | Spoiler-free mode | on | no | every read of GameObj's score getters outside GameObj, the row formatter and ScoreBoxView, and the video highlight cards (`SpoilerScores`, surface 5; 2026-12-25) |
| `scores365.spoiler_standings` | Spoiler-free mode | on | no | TableObj.getCompetitionTable() (`SpoilerTables.rows`, surface 6; 2026-12-25) |
| `scores365.spoiler_keep_final` | Spoiler-free mode | off | no | read by SpoilerFree only: finished marked matches stay hidden too (2026-12-25) |
| `scores365.spoiler_events`, `scores365.spoiler_competitions` | Spoiler-free mode | empty lists | no | the marked game and competition ids; remove one to show its scores again (2026-12-25). Competitions are named by Hide competitions, else by the competition page (2026-12-26) |

| `scores365.hidden_competitions` (list) | Hide competitions | off | no | `GamesObj.getGames()` and `getCompetitions()` (`ListFilters.filterGames` / `filterCompetitions`) |
| `scores365.hidden_countries` (list) | Hide countries | off | no | the same two getters and `getCountries()` |
| `scores365.hidden_countries_only`, `scores365.hidden_countries_sport` (list) | Only show picked countries, Hide countries in one sport (rows of the Hide countries patch) | off, empty | no | the same three getters; `CountryPicks`, see "Countries" |
| `scores365.hide_women`, `scores365.hide_youth`, `scores365.hide_reserves`, `scores365.hide_friendlies`, `scores365.hide_lower` | Hide competition types | off (patch and switches) | no, next list | the same two getters; women's by `CompetitionObj.isFemale()`, the others by the competition's name (`NameRules`) (2026-12-24, 15.0.4; seen on the emulator) |
| `scores365.hide_names` (words) | Hide competitions by name | off | no, next list | the same two getters; `NameRules.matches` on the competition's name (2026-12-24, 15.0.4; seen on the emulator) |
| `scores365.hide_finished` | Hide finished matches | off (patch and switch) | no, next list | `FinishedMatches.filter` in the two All Scores row builders (2026-12-24, 15.0.4; seen on the emulator) |
| `scores365.copy_match` | Copy match details | off (patch and switch) | no, next match update | `MatchCopy.update` from the match page's bell method (2026-12-24, 15.0.4; seen on the emulator) |
| `scores365.hide_match_tab_*` (`lineups`, `player_statistics`, `statistics`, `standings`, `play_by_play`, `point_by_point`, `head_2_head`, `highlights`, `news`, `buzz`, `sendbird`, `trends`) | Hide match tabs | off (patch and switches) | no, next match | `MatchTabs.hide` on the tab groups before they become pages; `MatchTabs.isHidden` stops a card's link to a hidden tab. Details has no switch; odds and props follow the app's betting setting (2026-12-23, 15.0.4; runtime NOT_RUN) |
| `scores365.match_tab_*` (the same keys) | Default match tab | off (patch and options) | no, next match | one choice: `MatchTabs.start` after the first build of the match page; links to a tab, notifications, restored pages and matches Spoiler-free hides keep Details or the asked-for tab (2026-12-23, 15.0.4; runtime NOT_RUN) |
| `scores365.hide_competition_card_*` (`featured_match`, `top_players`, `top_teams`, `transfers`, `team_of_the_week`, `newcomers`, `videos`, `news`, `standings`) | Hide competition cards | off (patch and switches) | no, next page | `CompetitionCards.hide` on the competition page's card map before it is sorted (2026-12-23, 15.0.4; runtime NOT_RUN) |

Hidden competitions and countries (2026-11-09, owner request: 365Scores lacked what Sofascore and
FotMob have). Both lists are read at run time, so a change needs no restart. Keys are competition
ids (`GameObj.getCompetitionID()`, the key of the `competitions` map) and country ids
(`CompetitionObj.getCid()`); labels are "country · name" and the country name, learned from the
responses the app loads (`filterCompetitions` reports every competition and country of a response
once). The shared hook patch (unnamed, `scores365ListFiltersPatch` in `scores365/lists`) makes the
two getters of the parsed response return a view (`Listing`): listing it leaves out the games of a hidden
competition or country, and the competition, while looking a game up by its id and the updates the app
writes into it go to the response itself: the app's daily check of the followed matches unfollows every match
it cannot find there. The hooks pass the response and the map in two registers (the stock getters read the map
into the register of the response; until 2026-12-23 the hooks sat behind that read, so nothing was hidden and
the pickers stayed empty). Because the getters belong to the shared response type, a hidden competition
is also gone from the match lists of team and competition pages. Not filtered: standings, news,
search results, widgets and notifications. Emulator, 2026-12-23: the picker fills, a hidden cup leaves All
scores and the star on its match survives the daily check.

Competition types and names (2026-12-24) are more `ListFilters.Rules` of the same two getters, so they reach and
leave out the same lists as the picks above. The rules are read once per list, and "nothing to hide" returns the
stock map. `isFemale()` is the app's own mark, so women's tennis tours count as women's.

Hide finished matches (2026-12-24) works on All Scores only: today's matches that are over, not postponed or
cancelled ones and not other days. My Scores is left alone on purpose, because it lists followed teams. The filter
sits where the page turns the matches of one competition into rows, not in the response. A half expanded popular
competition keeps its stock list when nothing in its short list would be left but it has more matches; the "All
competitions" headers and their counts stay stock.

Copy match details (2026-12-24): the method that adds the follow bell runs only for matches that are not finished, so
the hook is in the method that shows or removes the bell, which runs after every update. It runs before the stock
code and again after the bell was added (adding it empties the group). The score is left out before kick-off and
while Spoiler-free mode hides the match; the button does not need Spoiler-free mode.

`SpoilerFree.isSurfaceOn(surface)` reads the surface's switch through `HevalSettings.isEnabled`, which
is off while the master is off. Since 2026-12-25 the marks are the two Patch settings lists; older marks in the
extension's own preference file (`morphe_spoiler_free`) are moved over once, and that file now only keeps the
teams, competition and kickoff of marked matches for the standings rule. AMOLED black (`scores365.amoled_black`, build-time only) is shown as a read-only row for the same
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
Typing & gestures, Toolbar, GIFs, Privacy, Pop-ups and banners, Appearance.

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
| `samsungkeyboard.gifs_every_region` | Show GIFs in every region | on | yes | the CSC `SemCscFeature.getString` answer for the GIF board (`Gifs.gifRegion`) |
| `samsungkeyboard.clipboard_size_<100\|200\|500\|1000>` | Bigger clipboard history | the Manager option (200) | yes | the cap's `sput` in its `<clinit>` (a `(I)I` helper in the cap's class passes the Manager's non-preset size to `Choices.clipboardCap(II)I`; 0 for a preset) |
| `samsungkeyboard.clipboard_columns_<1..6>` | Clipboard columns | the Manager option (3) | no | start of `ClipboardViewModel.getColCount` (`Choices.clipboardColumns`, -1 means stock) |
| `samsungkeyboard.toolbar_items_<8..12>` | Toolbar item count | the Manager option (8) | yes | every int return of the toolbar cap (`Choices.toolbarItems`; only a 7 or 8 is replaced, the 4 of the small modes stays) |
| `samsungkeyboard.volume_cursor` | Volume keys move the cursor (opt-in) | on | no | index 0 of `HoneyBoardService.onKeyDown` / `onKeyUp` (`VolumeCursor.down` / `up`; true for a volume key press that moved the cursor or was at an edge of the text, its repeats and its release; in an empty field the keys change the volume) |
| `samsungkeyboard.pinned_clips_<50\|100>` | More pinned clips (opt-in) | the Manager option (50) | no | the constant 20 in the clipboard panel's two pin actions and in `restoreClipList` (`(I)I` helper `morpheHevalPinLimit` in the class with the history size), and the finished message (`morpheHevalPinMessage`) |
| `samsungkeyboard.text_editing` | Text editing buttons (opt-in) | on | yes | the toolbar's item list, in the constructor that fills it (`TextEditingBee.add`), the shortcut item test of the toolbar's layout (`TextEditingBee.accepted`), index 0 of `HoneyBoardService.onWindowHidden` (`TextEditing.hide`) |
| `samsungkeyboard.text_editing_page` | (page row of Text editing buttons) | - | no | "Text editing buttons and their order" (`TextEditingPage`); `EditOrder` is read each time the row opens |
| `samsungkeyboard.paste_plain` | Paste as plain text | off | no | tapping a formatted item in the clipboard panel (2026-12-26), and Paste of the text editing row when the copy has formatting (`PlainPaste.forButton`, 2026-12-27); pictures and the swipe action are unchanged |
| `samsungkeyboard.hide_clip_previews` | Hide clipboard previews | off | no | text and picture of clipboard items, and the copy on the suggestion strip (2026-12-26) |
| `samsungkeyboard.clip_expiry_<1\|24\|168\|720>` | Delete unpinned clips (choice "Delete unpinned items after", in hours) | off | no | `onWindowShown` of the keyboard, behind the check for a running restore (2026-12-26) |
| `samsungkeyboard.swipe_gestures` | Own swipe gestures (row "Swipes with two or three fingers") | off | yes | swipes with two or three fingers over the keys (2026-12-26) |
| `samsungkeyboard.clip_filters` | Clipboard filters | off | yes | the keyboard's one question whether its clipboard has filters (`ClipFilters.on`), the reader of a clip's kinds (`sort`), the two lists of chips (`chips`) (2026-12-27) |
| `samsungkeyboard.paste_several` | Paste several clips | off | no | the bar over the clipboard, where it shows its buttons and where it counts the ticked items (`ClipPaste.update`) (2026-12-27) |
| `samsungkeyboard.swipe_gestures_page` | (page row of Own swipe gestures) | - | no | "Swipes and their actions"; stored in its own file `heval_swipe_gestures`, so not part of profiles or a backup |

Text editing buttons (2026-12-26 and 27): Undo, Redo and Change case start hidden; a button missing from a saved order comes back at its own place.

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
restarts, because the engine only starts after unlock. Clipboard filters ask again until the settings can be read. Seen on the
emulator (2026-12-27): the keyboard ends its own process at the first unlock, so everything is read again then. This is not a regression against the old always-on patches. The
CSC read for GIFs and the toolbar cap are also treated as restart-required. The clipboard enforcer's empty-list guard
(an `ArrayList.isEmpty()` check before `get(0)`, which only avoids an exception) is not behind a switch.

**Volume keys.** The keys keep changing the volume while the keyboard is hidden, while sound is playing
(`AudioManager.isMusicActive`) and while the phone rings or is in a call (any mode but `MODE_NORMAL`). The decision is made
once per press, so the repeats and the release of one press never split between cursor and volume. An arrow is not sent at
the edge of the text, where the app would move its focus out of the field. While Select is on in the text editing row, the keys select
text like the row's arrows (`TextEditing.isSelecting`).

**Pinned clips** (row "Pinned items"). Lowering the history size later does not unpin anything: the clean-up then compares with
the number of pinned items plus 20 instead of the smaller size (`PinnedClips.room`), so there are always 20 places for other
copies. With the stock sizes that is the keyboard's own number. The limit is `min(choice, history size - 20)` and never below the stock 20, so 20 places stay free for new
clips. With a clipboard history of 40 items the limit therefore stays 20; "Bigger clipboard history" makes room. The number
in the keyboard's message is fixed in each translation, so the helper replaces it, in the digits that language uses. The
clipboard clean-up's empty-list guard and this comparison are one shared dependency of this patch, "Bigger clipboard history" and
"Clipboard filters", without a switch.

**Clipboard filters.** The chips are Samsung's own, which it shows only on phones for China. All, Phone numbers, Websites, Emails
and Images; Addresses is left out, because our rules (`ClipFilters.kinds`) do not find any. Images stays last, where the keyboard
looks for it. What wins: a phone that has Samsung's filters keeps them and the switch does nothing there. "Clipboard history size"
alone decides about the size: Samsung ties 200 items to the filters, the patch does not. Samsung counts pinned items per filter,
so with filters more than the pin limit can be pinned in all. The answer is read once per process, so the switch needs a restart.

**Paste several clips.** The button is only there while items are being ticked (hold one). It always writes plain text, whatever
"Paste as plain text" says, in the order in which the items were ticked; "All" adds the rest as they are in the list.

**Text editing buttons (#281).** `TextEditingBee` is a normal Java class of the extension that the patch finishes: it gets
the keyboard's own base class for toolbar items (the one of the item `kbd_adjust_size`), a constructor, the item's info
(icon and name) and `create`. The patch fails when the base class leaves another method open. The item is put into the
toolbar's list directly, because the registration method drops ids that are not in Samsung's default order. Its action
opens a pop-up over the toolbar (`TextEditing`): close, start, left, right, end, select (holds Shift for the arrows), select
all, copy, paste, and hidden at first undo, redo and change case (small letters, Capitals At Each Word, ALL CAPITALS, by the rules of the
keyboard's language). The pop-up is never focusable and closes with the keyboard. While the switch is off the item is neither
added nor accepted. The [page row](#page-rows) "Text editing buttons and their order" ticks and moves the buttons. It keeps its own value
(preferences `heval_text_editing`, key `buttons`: the ids in order, a hidden one with `-` in front), so it is not part of
profiles or the backup. `EditOrder.parse` skips what it does not know, puts a missing button back at its usual place and never
hides Close. A held button shows its name (Android's tooltip, as on the keyboard's own category tabs); only the two arrows
repeat instead (`EditButton.repeats`).

**Re-patching.** A choice the user saved on the Patch settings screen wins over a different Manager option: the option
only sets the registered default, and the saved choice is kept.

**Always incognito.** It does not cover the clipboard or recent emojis. The only incognito row is "Always use incognito mode" (samsungkeyboard.always_incognito): the
keyboard's own incognito check answers yes.

Build time only, not shown on the screen (nothing to switch): Disable telemetry, Stop remote updates, Remove internet
permission, Change package name, Change app name and Enable non-One UI ROM support (manifest, resource and
wholesale-return edits; see [What cannot be toggled at runtime](#what-cannot-be-toggled-at-runtime)). Not run on a device.

## Smart Launcher features

Smart Launcher 6.6 build 031 (2026-12-25; seen on the emulator 2026-12-26, see the app note). The entry point is a "Patch settings" row after "Version
info", the last row of the main settings list (`smartlauncher/controls/SmartLauncherControls.kt`). The list builder is the
only void method that loads `string/version_info`; the new row uses the same row constructor, position field and list, with
the id 0x5EE7. `PrefMenuActivity`'s click handler asks `SettingsEntry.handles(activity, id)` first. The mount host is
`TeamInfoActivity`.

| Feature id | Patch | Default | Restart | Gated sites |
|---|---|---|---|---|
| `smartlauncher.menu_while_locked` | App menu while locked | off | no | `LockedMenu.staysLocked` in the home and drawer long press handlers, `LockedMenu.keep` in the app menu's two list setters |
| `smartlauncher.lock_on_screen_off` | Lock home screen editing again | off | no | `HomeLock`, started from `App.onCreate`: a screen-off receiver that exists only while the switch is on |
| `smartlauncher.lock_after_*` (`1`, `5`, `15`, `30` minutes) | Lock home screen editing again | off | no | the same class; one choice, "Lock editing again after" |

`HomeLock` writes the app's own lock setting (`PreventChanges`) and nothing else. The gates, the drag checks that stay stock
and the limits are in `docs/app-notes/smartlauncher.md`.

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
| `static void reportOptionGroup(String listId, String key, String group)` | The option's group, one or two levels (`football/women`). A list with any group is shown as a tree (`OptionTree`). Persisted under `g.<id>` like the options. |
| `static void setOptionGroupProvider(String listId, HevalSettings.OptionGroupProvider provider)` | Names, icons and order of the groups, and the text of the row that picks a whole group (null: no such row). In memory only, like the icons. |
| `static String groupKey(String group)` | The key a picked whole group has in the list (`@football/women`). The app's filter has to check it itself. |
| `static String optionImageUrl(String listId, String key)` | The picker's image lookup: the provider's URL, trimmed, or null when the provider has no images, answers null, or answers anything but `https://<host>...` of at most 512 printable-ASCII chars. Never throws. |

For the settings screen (also public): `setHidden(String, Set<String>)`, `setHidden(String, String,
boolean)`, `clearHidden(String)`, `pickedHidden(String)` (the picks ignoring pause and safe mode)
and `options(String)` (seeds, then persisted and pending seen options, whose labels win, plus every
picked key, labelled by its key when nothing names it, so a pick can always be undone).

Rules and limits:

- Keys are any non-empty string up to 100 characters without a tab or line break (use a stable
  key such as a country code or the app's own id, not the label). Labels are trimmed, have tabs and
  line breaks replaced and are cut to 120 characters; an empty label becomes the key.
- At most 500 picks and 2000 persisted options per list; further new options are dropped. Unknown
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
button. Tapping it shows the picker in place of the main screen: the app bar with the name, the
description, the "N hidden" summary (a polite live region), a note when pause, safe mode or a
dependency keeps the picks from applying, a search field (case- and accent-insensitive, on the
label and the key), "Clear all" (it turns into "Undo clear" until the next change) and a
checklist: the picks from when it was opened first, then the rest, both alphabetical (locale collation), football by ranking
(see "Sports and kinds"). Every tap is saved at once. Each checklist row is one
48 dp+ focus stop, announced as a checkbox with its label and "Hidden" or "Shown". Back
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

### Sports and kinds (2026-12-24)

"Hide competitions" of Sofascore, FotMob, Flashscore and 365Scores is a tree (`ui/OptionTree`): sport, kind,
competition. Core `CompetitionKinds` has the kinds (national leagues, lower leagues, national cups, continental and world,
national teams, women, youth, reserves and amateurs, friendlies; a tour or game such as ATP is a kind of its own),
their names and order, and the rules: the app's own fields first, then region and name; women, youth and friendlies
win. Core `CompetitionGroups` keeps what each list said about a competition. A small class per app reads its models
and names its sport icons:

| App | Sport | Kind from | Notes |
|---|---|---|---|
| Sofascore | category's sport | gender, both type fields, the teams' national flag, region, name | |
| FotMob | none (football only, the kinds are the top level) | country code (INT / INT-2), female mark, name | a match list writes INT for clubs too, so the leagues list's code wins |
| Flashscore | the match's own sport enum (`CompetitionFilter.eventSport`; the number a league id starts with is the region) | header prefix in the app's language, name | the app has no field for it; the lists offer competitions only while "Hide competitions" is on |
| 365Scores | `getSid()` | `isFemale()`, `isCompetitorTypeNational()`, the country's `isInternational()` / `isCountryNotReal()`, name | no icon in the app for seven of the sports |

Order (2026-12-24): football goes by ranking, continent by continent, so the smallest countries are at the end: Europe by
UEFA's country coefficients (17 December 2026), the others by the FIFA men's ranking (25 November 2026), countries in neither
after them. The order is that of the codes in `Continents.CODES`; refresh it now and then. The country is read from the label
("England · Premier League", `Continents.place`). It applies to competitions and to "Hide countries"; other sports stay
alphabetical. An open football kind with more than 15 competitions from several continents folds by continent
(`OptionTree.add`); that level is only for looking, picks and group keys do not know it.

A picked whole kind (`@football/women`, `@women` in FotMob) also hides competitions nobody has seen yet. A list
that names a competition only by id keeps it until another list has said its kind.

**Lower leagues** is a kind and the switch `<app>.hide_lower` of "Hide competition types". No app has a field for the
division (Sofascore's `getNumberOfDivisions` counts groups, FotMob's `sortLevel` is only an order), so
`CompetitionKinds.isLowerLeague` goes by name: names that mean a lower league anywhere (`LOWER_PARTS`, `LOWER_WORDS`) and
names that mean one in some country (`LOWER_IN`, English country names; the phone's language is translated first). A cup is
never one, and an unknown name stays. To add a league, add its name there and a case to `CompetitionKindsTest`.

### Countries (2026-12-24)

"Hide countries" of the same four apps is a tree too: continent, country. Core `Continents` has the continents, the rows
that pick one whole (`@africa`) and the ISO code of a country's name in English or the phone's language; a small class per
app turns its keys into a continent (`SofascoreCountries`, `FotMobCountries`, `Scores365Countries`, Flashscore's
`CountryFilter`). Core `CountryPicks`, read once per list, answers whether a country goes:

| Setting | Id | Meaning |
|---|---|---|
| Hide countries | `<app>.hidden_countries` | the picked countries and continents go |
| Only show picked countries | `<app>.hidden_countries_only` | the other way to use the list: only the picks stay. International competitions and tours stay unless picked in the normal list, a search hides nothing, and without a pick everything shows. The core finds the switch by its id (`HevalSettings.isOnly`) |
| Hide countries in one sport | `<app>.hidden_countries_sport` | key `basketball:US`, group `basketball/north-america`; not in FotMob, which only has football |

Flashscore has no country ids: the first part of a competition's header names the country in the app's language, so the key
is the ISO code of that name (the lower case name when there is none), and the pickers start with every ISO country (in one sport: for football, basketball, ice hockey, handball and
volleyball). They have to: the app passes the hooks only once something is picked (`SpoilerFree.legacyListsWanted`).
Tours ("ATP - SINGLES") are not offered there.

365Scores also filters the country rows of "All scores" (`ListFilters.filterCountries` on `GamesObj.getCountries()`): a row goes when
all its competitions are hidden, or without any, when it is picked. That response holds the games of the first country only, and the
app drops a response without games (`GameCollection.plus`), so hiding that country emptied the page: the check asks
`ListFilters.noGames` now, which looks at the unfiltered games. The rows that belong to a list (`_only`, `_sport`) follow it in
Patch settings (`HevalGroup.filed`).

**One list per way (2026-12-26).** Both ways used to share the saved picks, so turning on "Only show picked countries" made
201 hidden countries the only ones shown. Now each way has its own. `l.<list>` is always the list in use, so the hooks, older
bundles and older backups read it as before and nothing is migrated; `x.<list>` keeps the picks of the other way. Changing
`<list>_only` swaps the two in one write (`HevalSettings.applyChoices`). A settings text carries the kept picks as
`l<TAB><list>.other<TAB>key`, which older bundles skip; a text without such lines leaves them alone, and one that turns the list
around puts the current picks aside. The switch has no row of its own: the list's page has "Hide picked" and "Only show picked"
at the top, and its row is named after the way in use. Tests: `TurnedAroundListTest`.

**Tick boxes in long lists (2026-12-27).** Android's scroll handle takes every touch in a 48 dp strip along the edge while it is enabled,
also when it is faded out, so a tap on a tick box did nothing. `ListPicker.PickList` turns it on only while the list scrolls and for
1.5 s after, and gives it the outer 24 dp.

**What wins.** The filters add up: a match goes as soon as one of them hides it. Which competitions, types and countries a
favourite or pinned league is exempt from differs per app and is in that app's section. Nothing picked never hides anything.

**Section and order.** All four apps have the filters in "Match filters", in the order competitions, types, names, countries,
one sport, finished, times (`HevalGroup.FILTER_ROWS`). Sections follow `HevalGroup.BY_CATEGORY`. Neither depends on which
patches are in. Ids and Manager patch names did not change.

**Show hidden matches for now (2026-12-27).** A switch below the match filters, shown once a filter is set up. It turns every
setting of the "Match filters" section off (`HevalSettings.setShowingHidden`), so lists, types, countries, names, finished
matches and times all let everything through, in all four apps without a hook of their own. Not touched: spoiler lists, quiet
hours, and the switches of the section that only add a menu entry (`HIDE_MENUS`; a new one belongs in there). Nothing is saved:
it ends with the switch, with "Hide them again" in the notice, or with the process. Sofascore, FotMob and Flashscore ask
for a restart, as for any change of these filters; a restart from Patch settings keeps it on
(a start within the next 20 seconds, `RESTART_WINDOW_MS`), any later start does not. Flashscore's long-press entry goes by the saved picks meanwhile, so a
competition can be taken out of the list while it shows. Tests: `ShowHiddenTest`.

**What an import or a profile changes (2026-12-27).** Import, "Apply" of a profile and "Go back to" list the changes first, one
line per row ("Hide countries: 3 hidden → 12 hidden"), at most 30 (`SettingsTransfer.differences`; `changes` counts the same
lines). When nothing differs they say so instead of asking.

### Hours and words (2026-12-24)

Two list settings whose entries the user makes up instead of picking them from the app. Both are stored as an ordinary
list, so profiles, backups, "Recently changed" and resets treat them like one. Neither needs an `OptionProvider`.

| Kind | Row | Stored | Read with |
|---|---|---|---|
| `HevalFeatureKind.HOURS` | two time dialogs, "22:00 to 07:00" or "Off" | one entry `HH:MM-HH:MM`; an end before the start is the next day | `QuietHours.active(id)` |
| `HevalFeatureKind.WORDS` | a text field, entries split at commas | one entry per word, 50 at most, 60 characters each | `NameRules.matches(id, name)` or `HevalSettings.getHidden(id)` |

```kotlin
internal val QUIET_HOURS = HevalListFeature(
    id = "<app>.quiet_hours",
    kind = HevalFeatureKind.HOURS,
    // title, description, category as for any list
)
```

`QuietHours.active` answers false (stock) without a valid range and on any failure, the start minute counts and the end
minute does not. `NameRules.matches` looks for whole words: "cup" does not match "Cupertino".

**Shared by the sports apps**, so that the same setting means the same in each:

- `NameRules.isWomen/isYouth/isReserve/isFriendly(name)`: competitions by name, for apps without a field of their own. An app with
  such a field (365Scores' `isFemale()`) reads that first. The names are localised by the app, so the lists hold the
  common words of the big leagues' languages and miss others; the description must say it goes by name.
- `MatchText.copy(context, home, away, score, competition, startMillis, venue, url)`: the text of "Copy match details".
  Lines without a value are left out. The caller passes no score before kick-off or while Spoiler-free hides the match.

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

**Home** (since 2026-12-19): search, notices (safe mode, engine failure, a pending restart, the pause),
one row per category (`Groups`, `SettingsLayout`), then "Pause all patches", "Theme of this screen",
"Profiles and backup", "Help and diagnostics" and "About". A category row says how many of its settings are on
(`SettingsLayout.Page.onCount`). An app with few settings shows them all on Home, without search. Search
(`SettingsSearch`) looks at names, descriptions, sections and option names. Since 2026-12-23 the results are the
settings themselves, grouped by place, so they can be changed right there; the heading above them opens their category,
and Back returns to the results.

**Recently changed** (`ui/History.java`, 2026-12-24): the last 12 changed settings as working rows, newest first, on a
screen of their own. Its Home row shows once something was changed, and not in an app that lists everything on Home.
Every change made on this screen counts (a tap, a list picker, a profile, a reset), but not one made inside the app
(such as "Hide competition" on a match row): the screen compares
`HevalSettings.savedChoices()` with what it last saw.

**Category pages** end in "Reset this page" while one of their settings is not on its default (2026-12-24). A single
switch has no reset of its own: one tap already is one.

**Category pages** list the settings in titled sections. A row has an icon (the feature's `icon` key,
else its category's: `ui/Icons.java`, drawn in code), a name, a description cut at two lines (a circled
"i" button opens the full text while it is cut: `ui/RowInfo.java`, issue #274) and a status line only
when there is something to say. Switches that share a `choice` title in one category are one row with a
picker ("Normal" plus one entry per switch; picking one turns the others off, and so does applying an
older profile or import: `HevalSettings.applyChoices`). A list row opens its
[picker](#list-settings-pickers); a list named "Marked …" counts "marked", the others "hidden".

**Off / On drawings** (2026-12-23, issue #275): a setting that changes the look always has the "i" button, and its
dialog shows the screen with the setting off and on. `ui/PreviewScene.java` names those settings by the id's part
after the app, so one drawing serves every app with that option; `ui/Preview.java` draws them in code in the screen's
colours, without words. Add a scene only for a major visual change a sentence explains badly.

**Checklists** (2026-12-23): three or more hide switches of one kind and one section share a `checklist` title and each
name a short `label`. They are shown as one row ("Hide team page tabs: Media, Squad") that opens a list to tick; the
switches, ids, hooks and saved choices stay as they were. The title starts with "Hide ". When an option does more than
hide its item, the label says so ("Assistant, turns off Call Assistant"). An `icon` of `app:<drawable name>` puts the
app's own icon (drawn in one colour, so not a full-colour picture) in front of an option, in checklists and in choices (`ui/OptionIcons.java`); `HevalControlsTest`
checks that the drawables exist. The row's "i" button shows the picture or drawing of the first option that has one. A
choice dialog leaves out descriptions that are one sentence ending in the option's name ("Starts the app on Tennis.").

**Off / On pictures** (2026-12-23, issue #275): for hide options a real picture replaces the drawing, Off above On. The
option's patch depends on `previewPicturesPatch("<app>", "<name>")`, which copies four files from
`patches/src/main/resources/previews/<app>/` to `assets/heval_previews/`: `<name>_{light,dark}_{off,on}.webp`, 640 px wide.
`<name>` is the id's part after the app, or its start up to an underscore when options share a picture (`hide_main_tab`).
`ui/PreviewPictures.java` finds them; without pictures the drawing or only the text shows. Take them on the emulator with
one switch changed, use made-up teams and leave out club, league sponsor and betting logos.

**Restart** (2026-12-23): Home has a notice and every other screen except the pickers and app pages a bar
at the bottom while changes wait for a restart. "Restart now" starts the launcher activity in a fresh
process and also ends the app's other processes; an app without a launcher icon (Samsung Keyboard)
comes back on Patch settings.

**Settings that need another one** (`Requirements`, 2026-12-23): a switch is shown as it works, so it is off and
dimmed while something it needs is off, and its saved choice comes back when that goes on. Turning it on also
turns on what it needs, and a message says so. It is set in below the switch it needs when both are in one section.

**Undo** (2026-12-23): after a reset, a profile, an import or Calm mode a bar offers "Undo" until the next change.
It puts back the stored choices exactly (`HevalSettings.savedChoices` / `restoreChoices`), so a setting that was on its
default stays on it.

**Row states:** nothing when a switch simply works; "Restart to apply"; "Needs X" (its dependency is
off; not on a row that is set in below X); "Needs a patch that isn't in this app" (its dependency was not selected when patching; a tap says
the same); failed; and "Fixed when the app was patched". Paused and safe mode dim the rows and show their
notice on the category page too.

**Accessibility:**

- Each row is one focus stop, announced as a switch with its state (`setStateDescription` on
  API 30+). A list row is announced as a button with its "N hidden" state; picker rows as
  checkboxes. A row's info button (shown while its description is cut or it has a drawing) is a separate
  button, "Full description of <name>".
- Headings are marked on API 28+.
- Touch targets are at least 48 dp.
- Changes are announced.
- The root ignores touches while it is obscured (tapjacking) and says so in a toast.

**Layout and system UI:**

- Edge-to-edge insets include the display cutout.
- The light or dark system bar icons follow the palette.
- Back goes up one screen through `OnBackInvokedCallback` on API 33+, with `onBackPressed` below that.
- The layout direction follows the locale. The host's `supportsRtl` still decides whether RTL
  applies. Version and number values are forced left to right.

**Diagnostics** contain versions, the device model, flags and feature states (list settings as
counts only). Failures appear as an exception class and frame only. The report has no account data,
app content or identifiers.
The clipboard copy is marked sensitive.

**Profiles, export and import** (2026-11-09). The "Profiles and backup" page ("Settings management" before 2026-12-23)
has "Save as a profile" (a name of 1 to
40 characters, at most 20 profiles, kept in their own `heval_profiles` file so a reset never removes
them; an existing name asks before it is replaced), one row per saved profile that says how many settings differ from now (Apply; Replace or Delete after a
question), "Back up" (file, clipboard or share) and "Restore" (file or clipboard, with a
confirmation that says what changes). App pages (`Feature.page`, e.g. the Navigation bar page) keep their
own values; the reset and profile texts name them. The text is
`hevalcontrols-settings:1` followed by one line per choice (`f TAB id TAB 1|0` for a switch,
`l TAB id TAB key` for each picked key of a list), written by `SettingsTransfer.export` and read by
`SettingsTransfer.parse`; it holds choices only, not the pause, safe mode, theme or the options a
picker has seen. Importing is forgiving: records for features this app does not have, of the wrong
kind or with a bad value are skipped and counted, text without the header is rejected, and a list
missing from the text is imported as empty (the text is a snapshot; the confirmation counts the filled lists
this empties). A profile or import is applied
in one write (`HevalSettings.applyChoices`). Covered by `SettingsTransferTest`; the screen part has
not run on a device.

**Earlier settings** (2026-12-24): before the first change in an hour, and before every reset, profile, import, Calm
mode or "Go back", the screen keeps the choices as they were, as
the same settings text, in the private file `heval_history`; the last five are kept and "Profiles and backup" offers them
under "Earlier settings", with Undo. What survives:

| | Earlier settings, profiles | "Back up" to a file |
|---|---|---|
| Update, or a newly patched build installed over the old one | yes | yes |
| "Reset to defaults" | yes | yes |
| "Clear data", uninstall (also to switch between a stock and a patched signature) | **no** | yes |
| New phone | no promise: Android's own backup is off in FotMob, 365Scores and Samsung Keyboard, and limited to one file of the app's in Flashscore (cloud) and Truecaller | yes |

The page says so. Nothing is written outside the app without the user picking a place, so there is no automatic copy
that survives an uninstall.

**Calm mode** (2026-11-09) is a one-tap row at the top of the "Profiles and backup" page, shown when the registry has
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
  `spoiler_status`, `spoiler_winner`; plus `spoiler_other` and `spoiler_standings` since 2026-12-25. Not `spoiler_keep_final`.
- Flashscore (5, plus `spoiler_match_page` and `spoiler_standings` since 2026-12-15): `hide_betting`, `spoiler_free`, `spoiler_notifications`, `spoiler_lists` and, since 2026-11-23,
  `block_marketing_notifications` (a promotional push is noise, like Sofascore's).

Truecaller has no Calm switches. Not run on a device.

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
- An optional ninth field is the kind (2026-11-03): `list` marks a list setting, `hours` and
  `words` (2026-12-24) are lists the user fills in; empty, missing or any other value is a switch. The encoder writes it only for lists, so a registry of switches
  encodes byte-for-byte as before and stays version 1. A list record is always default off; one
  with buildTimeOnly `1` is skipped as malformed.
- A page row (2026-12-17) has the kind `page` and a thirteenth field, the fully qualified class in
  the app's extension that builds the page (fields ten to twelve are written as usual). A page
  record without a valid class, or with buildTimeOnly `1`, is skipped.

## Page rows

A page row (`HevalPageFeature`, kind `PAGE`) opens a settings page that the app's own extension
builds, for settings that are not on/off switches (for example the floating bar's "Navigation bar"
page with sliders and a live preview, Truecaller and FotMob, #260). The class named by `page` must
have `public static View create(Activity activity, Runnable close, Runnable restart)`. A page can also
offer the same method with a last `int[]`: it then gets the screen's colours (background, surface,
surface variant, text, secondary, accent, on accent, outline; only append to that order), so it looks
like the rest of the screen. The settings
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
| Patch-side tests | `.\gradlew :patches:buildAndroid :patches:test --tests "HevalControls*"` | `HevalControlsTest` covers the encoder against both fixtures, that switch records keep eight fields, feature and list validation, the manifest components, the gate helpers and that the Truecaller host is available on every installer (Root Mount included). `HevalControlsPatcherTest` runs a test-only host, a switch and a list feature through the real patcher on `apks/nativecamera/base.apk` (skipped without it); the six app smoke tests assert the factory override and the per-app mount host. |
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
  added by us would be removed) and translations.
- **Quiet hours** follow the phone's clock and time zone at the moment an alert arrives. What happens to that alert
  (dropped or silent) is up to the app's hook, and its description has to say which.
- **Dialogs** (a name, a question, a time, a choice) close when the screen rotates; nothing is changed then.

## Credits

The engine rules, init provider, crash guard, view helpers, settings screen structure and patch
gate shape are based on [SysAdminDoc/HushMessenger](https://github.com/SysAdminDoc/HushMessenger)
(GPL-3.0) at `5ae3ddf`. They were modified on 2026-10-14. Each ported or adapted file carries a
header that says what was taken and what changed, and the repository `NOTICE` has the entry.
