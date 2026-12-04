# SmartLife Patches — implementation status & roadmap

Target analysed: **SmartLife 7.12.0** (versionCode 866, APKM, minSdk 24 / target 36),
package `com.tuya.smartlife`, signer `CN=www.tuya.com`
(SHA-256 `0fc361999cc0c35ba8aca57daa5593a20cf55727702ea85ad7b3228949f888fe`).

## How SmartLife feature gating works (the three stable handles)

R8 obfuscates method and helper-class names, but these are stable across versions
and are what the patches target:

1. **`res/values/bools.xml`** — ~300 `<bool>` feature flags. The app reads the local
   bool first (obfuscated `L.getBoolean`, via `hhl`/`ihl`) before any remote override.
   Flipping these is the most robust, lowest-risk mechanism.
2. **`assets/module_app.json`** — startup `pipeLine` list + `serviceMap`
   (interface → impl). Removing an entry stops a subsystem from starting / resolving.
3. **`assets/tab_config.json`, `assets/home_fragment_new.json`,
   `assets/personal_center_config_list.json`** — tab set, home card order, "me" tab rows.

## Build & verification status (2026-10-25)

Verified end-to-end on this machine: build (Gradle 9.8.1 / JDK 21) -> patch (Morphe
Desktop 1.19.0 CLI) -> install (Android 16 emulator). All 4 patches apply and the
bundle builds to `patches/build/libs/patches-1.0.0.mpp`.

- **Resource patches confirmed in the patched APK**: 13 AI/ads/telemetry bools flipped
  true -> false (e.g. `is_ai_assistant_support`, `is_admob_support`,
  `firebase_analytics_enable`); unrelated flags untouched (no over-reach).
- **Signature self-check**: the app ships a native integrity check
  (`com.thingclips.smart.security.watchdog`) that, after re-signing, showed
  "integrity check failed" and self-terminated after ~3.8s. The library-level
  getPackageInfo spoof did NOT defeat it (the check reads signatures via native code).
  A Parcel-level spoof (`PackageInfo.CREATOR` replacement + cache clear, in
  `extensions/smartlife/.../SignatureSpoof.java`) **does** defeat it: the app now
  launches and stays alive on the normal first-run privacy screen. Original cert
  extracted from the APK (SHA-256 matches `0fc3...88fe`).
- **module_app.json pipelines removed & verified**: 9 ad + 8 telemetry + 12 AI startup
  pipelines stripped from the patched APK (JSON intact, no `,,`/`[,`/`,]`); the app still
  launches to the privacy screen with no crash or ClassNotFound. (The 9 ad pipelines include
  `AttributionConfigPipeline`, which `Disable telemetry` also removes.)
- **AI bar bytecode gate: intentionally not added (redundant).** The bar's visibility
  method `B2()` reads `is_ai_assistant_support` through the LOCAL-only config path
  (`hhl.e`, not the remote-overridable `hhl.a`), so the flipped bool is authoritative. A
  bytecode gate on the obfuscated method would be more version-fragile, not less.
- **Not yet verified (needs the user)**: tapping through the privacy consent and
  logging in with a real Tuya account to confirm visually in the home UI that the AI
  bar / AI tab / ads are gone. The bool flips that drive these are confirmed in the
  APK, but the on-screen result is behind the login gate.

## Implemented now (resource layer — bools.xml)

| Patch | File | Flags set to false |
|-------|------|--------------------|
| Disable AI features | `ai/DisableAiPatch.kt` | `is_ai_assistant_support`, `is_ai_phone_support`, `support_ai`, `is_support_on_app_ai`, `is_aiAssistant_show_in_nav`, `is_aiAssistant_show_in_deeppull`, `ai_assistant_support_{action,greeting,inspiration}`, `support_ai_memory_manage`, `support_ble_gpt`, `batch_setting_xiaozhi`; + option: `support_agent_tab`, `assistant_tab` |
| Hide ads | `ad/HideAdsPatch.kt` | `is_admob_support`, `is_admob_banner_badge_enabled`, `is_marketing_advertising_support`; + options: ad pipelines (on), Home/Profile promotional entries (on), ad `serviceMap` entries (off, experimental) |
| Disable telemetry | `misc/telemetry/DisableTelemetryPatch.kt` | `firebase_analytics_enable`, `firebase_crash_enable`, `is_open_page_auto_track`; + option: tracking/attribution pipelines (on) |

Each is ON by default and reversible via Morphe patch options. Unknown flags on a
different app version are skipped with a warning (not a hard failure).

## Next increments (need a build→install→test loop)

These were scoped from the APK but are intentionally **not** written blind, because
they depend on matching obfuscated code and on an iterative build loop:

- **assets/module_app.json removal** — DONE & verified (assets ARE editable via `get()`):
  drop pipelines `AdvertisementManagerPipeline`, `PidAdvertisePipeline`,
  `ActivityAdPushManagerPipeline`, `StatPipeLine`/`StatUploadInitPipeline`,
  `LogUploadPipeLine`, `ApiEventPipleLine`, `AutoPageTrackerPipeLine`,
  `AttributionConfigPipeline`, `AiModelManagerPipeLine`, `AIRecommendSwitchPipeline`,
  `AITodoPipeline`, `ProactiveServiceStartPipeline`, `VoiceServicePipeline`; and the
  matching `serviceMap` impls (`AbsAdvertisementService`, `FirebaseAnalyticsService`,
  `AppsFlyerService`, `AbsActivityAdPushService`, `AbsMarketingBoothService`, …).
  Risk: removing a service an active screen resolves can crash on open → gate behind
  per-item options and test. The ad services are now behind the `Hide ads` option
  `removeAdServices` (off by default, **not yet verified on device**). Entries are matched
  on either the interface key or the impl value, and the whole pair is removed.
- **Asset JSON editing** (`shared/AssetJson.kt`): assets are parsed into a tree (once per
  patch per file) and written back minified, so only real array elements and pairs inside
  `serviceMap` objects are removed, whatever the whitespace. Home/Profile entries match a
  string element or an object element whose direct string member is the id. Expected
  entries that are not found, and files that are missing or cannot be parsed, are logged as
  warnings and skipped instead of failing the patch.
- **広告 UI config edits**: `Hide ads` removes `ThingMainPageMarketing` /
  `ThingMainPagePidBanner` / `ThingShoppingMall` from `home_fragment_new.json` and
  `personal_center_advertising` / `personal_center_welfare_banner` /
  `personal_center_mall` from `personal_center_config_list.json`. `tab_config.json`
  remains unchanged because it is not an ad-specific entry.
- **AI bar final gate** (bytecode): `com.thingclips.smart.ai.assistant.api.AIAssistantEnableService`
  impl `()Z` visibility methods → return false. Device-panel floating ball:
  `com.thingclips.smart.panel.common.ai.AIBarContainerMonitor` injection site.
- **Settings screen (2 entry points)** + extension module:
  - top of `com.thingclips.smart.personal.setting.plug.activity.SettingActivity`;
  - long-press on `com.thingclips.smart.personal.center.plug.cell.toolbar.setting.ToolbarSettingCell`.
  Needs `extensions/smartlife` to depend on `morphe-extensions-library` (BaseSettings /
  BooleanSetting), androidx-preference and hiddenapibypass, plus app-class stubs.
- **Disable force app update** (bytecode): the `Business` subclass issuing
  `thing.m.app.version.upgrade` and reading `force_update` / `upgradeType`.
- **Spoof signature**: DONE — custom Parcel-level spoof in `extensions/smartlife`
  (the library wrapper was insufficient against the native check).

## Building (required to verify)

The Morphe gradle plugin and `morphe-patches-library` are served from **GitHub Packages**,
which needs a token with the **`read:packages`** scope. The `gh` CLI token in this
environment does **not** have that scope, so the project cannot be built/verified here yet.

1. Create a GitHub PAT (classic) with `read:packages`.
2. Put it in `gradle.properties` (git-ignored) or env:
   ```
   gpr.user=Fuku856
   gpr.key=<PAT with read:packages>
   ```
   (or `GITHUB_ACTOR` / `GITHUB_TOKEN`).
3. `./gradlew :patches:buildAndroid` → `patches/build/libs/patches-*.mpp`.
4. Apply to SmartLife 7.12.0 APKM with Morphe Desktop/Manager and install to a device/emulator.

## Verification checklist

- Login with email/phone + password still works (needs the Spoof signature patch).
- Home AI bar, AI tab and device-panel floating ball are gone.
- No in-app ads / home banners / "me" tab ad rows.
- No forced-update dialog.
- App does not crash on launch; toggling each option OFF restores the feature.

## 2026-10-25 (increment 2): AI runtime toggle + in-app settings
- AI disable converted from baked bool-flip to a RUNTIME gate on usk.c (fingerprinted by log strings); toggled in-app. bool-flip + AI pipeline removal dropped so the toggle is authoritative.
- In-app "SmartLife Patches" screen (AlertDialog + Switch, framework only) in extensions/smartlife; app context captured in SignatureSpoof.attachBaseContext.
- Two entry points (both long-press): profile-tab settings button (ToolbarSettingCell.k) and the Settings-screen toolbar (SettingActivity.initToolbar).
- Verified: all 5 patches apply (fingerprints resolved), app launches with no crash/VerifyError. NOT verified (needs login): the screen actually opening and the toggle effect.
- Scope note: the runtime AI toggle covers the AI bar / B2-gated entries (via usk.c). The AI tab and sub-feature flags are not covered by this toggle v1. Ads/telemetry stay patch-time.
- Entry point #1 is a toolbar long-press, not a settings-list row: adding a real RecyclerView/Archer row is adapter surgery that needs login to verify placement.

## 2026-10-25 (increment 3): fixes from real-device test
- **Bug: toggles did not persist.** `SignatureSpoof.attachBaseContext` stored
  `base.getApplicationContext()`, which is still null during Application.attachBaseContext
  (the framework registers the Application only after it returns). The settings context was
  therefore null, so writes were silently dropped and reads always returned the default (ON).
  Fix: store the Application itself (`init(this)`), fall back to the Activity context when the
  screen opens and to `ActivityThread.currentApplication()`, write with `commit()`, and show a
  toast + revert the switch if a save ever fails (never silently drop a change).
- **New: "Hide home recommendations"** (runtime toggle, default ON): hooks
  `FindMoreDataSource.buildAllPitList` (the only builder of the home "おすすめ" cards) to return
  an empty list.
- Settings screen is now localized (Japanese when the device language is Japanese).

## 2026-11-30: Hide navigation tabs (#15)
- **Hook**: the app-shell navigation-bar builder (`np2.a(FragmentActivity)V` in 7.12.6),
  matched by the strings `"invalid tab config"` / `"no tab for single config"`. Every path that
  builds the home tabs goes through it (`np2.<init>` from `tab_config.json`, and `apg.d` for the
  whole-house / EAA / spatial tab sets), so its `List<TabConfig>` field (name taken from the
  code, not hard-coded) is replaced at method entry with
  `SmartLifeSettings.filterNavigationTabs(list)`.
- **Tabs** (`TabConfig.name`): `thing_smart_tab` = Explore (`intelligence_bridge.SmartTabGetter`),
  `thing_scene` = Smart, `mall` = Mall. Tabs are only removed from a list that has both Home
  (`thing_device`, or `light_room_page_index` in whole-house mode) and Profile (`thing_personal`,
  which hosts the settings entry), and those two are never removed. Counting entries is not
  enough: `debug` and a Mall tab that is off in the region build no tab, and with one built tab
  `apg.c` picks the single-tab shell without a bottom bar. EAA / spatial tab sets are left as
  they are. The cached `TabModule` from `op2.a` is not mutated (a copy is returned).
- Every builder match is hooked (R8 may duplicate it); a failure to read `TabConfig.name` at
  runtime is logged once (`SmartLifePatches` tag) and all tabs are shown.
- **Why no selection / restore hooks are needed** (unlike Gryphou's AppShellAdapter fix):
  `ThingFragmentTabHost.a(...)` tags each tab fragment with `String.valueOf(fragment.hashCode())`,
  so a restored process never maps an old fragment onto a different position; and a tab name
  that is no longer present (intent `tab` extra, deep link) resolves to -1, which `vp2.c(I)`
  clamps to 0 (Home).
- Runtime toggles `hide_nav_explore` / `hide_nav_smart` / `hide_nav_mall`, default off (shown).

## 2026-11-30: Liquid glass navigation bar (#16)
- Ported from the "Liquid Glass bottom bar" patch of
  [nich87-patches](https://github.com/Nich87/nich87-patches) (GPLv3, commit `ecf87ae`). No
  third-party library: framework `RenderNode` + `RenderEffect.createRuntimeShaderEffect` with
  AGSL `RuntimeShader`s (`GlassShaders`: downsample, 13-tap mip, regular surface, lens, lens
  content). Refraction needs Android 13 (API 33); below that `GlassDrawable` draws a translucent
  capsule. The Apple Music mini-player / Now Playing parts are not ported.
- **Layout** (`appshell_activity_multi_page_ex.xml`, same in 7.12.0 and 7.12.6):
  `ThingFragmentTabHost > FrameLayout > [@android:id/tabcontent (marginBottom = tab height),
  tab_divider, TabWidget @android:id/tabs]`. The content sat above the bar, so nothing was
  behind it to refract.
- **Patch**: a resource patch that renames the `@android:id/tabcontent` FrameLayout to
  `app.smartlife.extension.glass.GlassBackdropLayout` (a FrameLayout; `TabHost.setup()` still
  finds it by id), plus one bytecode hook on the unobfuscated
  `HomeThemeService.applyTheme(View, String, PropertyHolder, PropertyTransformer)`.
- **Home theme engine**: `hwk.a(view, name)` -> `attachToTheme` -> `applyTheme` registers named
  views with a `DrawObserver` that re-applies properties on every pre-draw: `home_tab_bar` gets
  the TabWidget height (`TabHeightTransformer`, 50dp) and background (`SkinTabTransformer`),
  `home_tab_divider` the divider, and `home_tab_content` a bottom margin equal to the bar height
  (`TabContentTransformer`). This fought the glass layout every frame (the first device builds
  froze, then the loop guard stopped with the bar at ~45dp, labels cut off and pages stopping
  above the bar). `LiquidGlass.skipTheme` makes `applyTheme` return early for those three names
  when liquid glass is on and the view belongs to the patched layout; other themed views (lists,
  icons, backgrounds) are unchanged. The content's bottom margin is also kept at 0 on every
  layout pass. The hook is optional: every match is hooked, and if an app version no longer
  has the method it is skipped with a warning instead of failing the patch.
- **AI entry** (only while "Hide AI assistant" is off; home and smart tabs): `z7k`
  (HeyEntryHostController) adds a FrameLayout `hometab_hey_entry_host` to `fl_main` with
  gravity bottom, elevation 12dp and a bottom margin of the TabWidget height (re-set by a
  layout listener on the TabWidget), so it overlapped the lifted capsule. `GlassLayout` sets
  that margin to the distance from `fl_main`'s bottom to the capsule top, stacking the entry on
  the capsule like Apple Music's mini player, and the page padding counts the entry too. The
  app also pads its registered "retreat target" lists by the entry height and re-sets that on
  every layout through an OnLayoutChangeListener stored as a tag under the host id; that
  listener is removed (the tag is kept so it is not added again) and those lists get the glass
  padding from 0 instead of on top of the app's. `unregisterRetreatTarget` clears the tag and a
  later `registerRetreatTarget` (leaving and re-entering the tab) adds a new listener and tag,
  so the removed listener is remembered per list and any other listener found under the tag is
  removed too.
- **Backdrop**: with the toggle on and API 33+, `GlassBackdropLayout.dispatchDraw` records its
  children into its own `RenderNode` and draws that node (the BlurView v3 `BlurTarget` technique,
  which is what nich87 read from Apple Music by reflection). With the toggle off it is a plain
  FrameLayout. On attach it finds the sibling TabWidget and installs the controller.
- **Floating capsule** (`GlassLayout`): the content's bottom margin is set to 0; the TabWidget
  gets gravity bottom|center with `clipToPadding=false`, a height of 64dp (about the Apple
  Music glass bar) or the tab views' natural height (each measured at its width with an
  unspecified height) + 8dp, whichever is larger, with the tab views centered vertically (the
  padding is enforced again if the app resets it), a bottom margin of the "bar bottom gap"
  setting (default 8dp) plus any part of
  the system navigation bar that overlaps the host (navigation-bar insets only; the system
  window inset also holds the keyboard, which would lift the capsule above it), and a width of
  `min(host - 2 x side gap, tabs x 96dp + 8dp)` (the "bar side gap" setting, default 16dp).
  The divider is hidden. Both gaps are sliders in the settings screen in the style of Morphe's
  `SeekBarPreference` (value above the slider, range at its ends, OK / Cancel / Reset). The
  tab views' natural height is measured again only when they change (other views, widths, or
  the sizes and visibility of their parts), and each tab is measured back to its laid-out size
  afterwards.
- **Loop guard**: every layout change requests another pass. A fight is told apart from
  progress by the value: if more than 20 passes in a row have to set something back to the
  value this class already set before (the app undid it), or more than 600 passes in a row
  change anything (a safety net), adjusting pauses for 2 seconds, a warning is logged, and a
  toast says once per process what kept changing (for example "page padding of RecyclerView
  ..."). Adjusting then resumes, so a rotation or a newly opened tab is still handled. A value
  that keeps moving, such as an animated entry height, does not count as a fight.
- **Page padding**: the visible tab pages get extra bottom padding equal to the overlap. Their
  view trees are walked at most every 500ms while the content size, the overlap and the pages
  (identity, visibility, height) stay the same, since a global layout fires for every layout
  in the window; a skipped walk runs once the interval has passed. Vertical scrollers
  (`ScrollView`, `AbsListView`, `NestedScrollView`, vertical `RecyclerView`, whose names R8 keeps)
  that reach the bottom get the padding with `clipToPadding=false`, so they scroll under the
  glass; a page whose root is itself such a scroller takes it directly, and a page with no
  such scroller (web tabs) gets it on its root instead. `canScrollVertically` is looked up on
  the public `RecyclerView$LayoutManager`, because R8 leaves package-private manager subclasses
  whose own methods cannot be invoked by reflection.
- **Really floating**: on edge-to-edge devices the home root (`InterceptFitSystemFrameLayout`,
  `fl_main`) pads its bottom by the system-bar inset, and `FamilyHomeActivity` adds a plain
  `View` with elevation 10000 at the bottom of `android.R.id.content`, sized to the inset, to
  cover that strip. An `InterceptFitSystemFrameLayout` ancestor whose bottom padding equals the
  navigation-bar inset gets it set to 0 (other ancestors are left alone, since their padding may
  just happen to match), and that cover view is made INVISIBLE (its layout is kept, since the app keeps
  resizing it), so the pages run under the navigation bar and the capsule floats above it.
  Both are undone again when the app reapplies them on an insets change.
- **Tab views** (`GlassTabItem`): `TabItemView` (layout `thing_tab_item_mixed`) is a 32dp icon
  with the 10dp label placed 32dp below the icon's top, about 45dp in all, which did not fit
  the bar. The icon is enlarged to 42dp, the label moved to 38dp, and the red dot's margins
  scaled with the icon. With "Show tab labels" (`liquid_glass_labels`, default on) off, the
  label is hidden and the icon centered; the hidden label still provides the tab colors.
- "Refraction" (`liquid_glass_refraction`, default on) off skips recording the backdrop and
  the AGSL passes, leaving the translucent capsule with the same layout and gestures.
- **Backdrop backgrounds**: the glass samples a second node that draws the backgrounds of
  `GlassBackdropLayout` and every ancestor (outermost first, in place) and then the recorded
  children, because the page gradient and window background are drawn outside the tab content;
  without them the glass refracted black. That node only refers to the children node, so it
  is recorded again only when its size or the backgrounds change. The backgrounds are checked
  on every pre-draw (which drawable, bounds, alpha, level, state, a plain color, and position),
  so a theme switch or a background image that loads later shows up in the glass even when the
  tab content is not redrawn.
- **Differences from nich87**: the tab views are the TabWidget's direct children, so the
  TabWidget is both the surface and the item container, and the lens draws only the children
  (drawing the TabWidget would draw the glass again). There is no `setItemIconTintList`; the
  lens ink is the selected tab label's current color (the app's theme color). `INavBar.c()` can
  reset the TabWidget background, so the glass is put back on pre-draw.
- **With "Hide navigation tabs" (#15)**: tabs are filtered before views are built, so the
  TabWidget just has 2 to 5 children. Nothing assumes a count: the capsule width, lens size and
  drag targets come from the visible children, and rebuilt tabs (`ThingFragmentTabHost.b()`
  clears them on a tab-set change) are bound again on the next pre-draw.
- Runtime toggle `liquid_glass_navigation` (default on). The settings rows are only shown when the
  patch is applied (see "Restructured in-app settings & applied-patch tracking" below). The patch
  is selected by default (it started off by default as experimental; changed on 2026-12-01 so it
  does not have to be picked on every patch).
- Not covered: the `AppShellActivity` variant (`appshell_activity_multi_page`, a
  NoScrollViewPager with `ll_narbar`), used by some app shells instead of `FamilyHomeActivity`.

## 2026-12-01: Restructured in-app settings & applied-patch tracking
- **Unified applied-patch marker** (`shared/settings/AppliedPatchesPatch.kt`): replaces Liquid
  Glass's `res/values/bools.xml` marker (`smartlife_patches_liquid_glass`) with a single
  bytecode constant marker (`SmartLifeSettings.appliedPatchesSpec()`, rewritten in `finalize`
  just like `ConfigOverrides.fixedSpec()`). Every runtime-configurable patch (`Hide AI assistant`,
  `Hide home recommendations`, `Hide Smart App tab`, `Hide scene recommendations`, `Hide
  navigation tabs`, `Liquid glass navigation bar`) calls `markPatchApplied(id)` after its hooks
  succeed.
- **Fix: `Hide AI assistant` skipped in Morphe**: previously `ConfigOverrides.lookup` always
  applied `AI_KEYS` whenever `configOverridePatch` was included (e.g. via `Hide ads` or
  `Disable telemetry`), hiding AI even if `Hide AI assistant` was unchecked. It now checks
  `SmartLifeSettings.isPatchApplied(PATCH_HIDE_AI)` first.
- **Settings screen** (`SmartLifeSettingsScreen`):
  - Only shows toggles/sections for patches that were actually applied; empty sections are
    omitted, and if no runtime-configurable patches are applied an empty-state note is shown.
  - Grouped into four sections: AI, Home, Smart, Navigation bar.
  - Liquid Glass child settings (refraction, labels, bottom/side gaps) are disabled and dimmed
    whenever the Liquid Glass master switch is off.
  - Toggle rows support full-row taps with ripple feedback. Every row still registers with the
    restart prompt's `ChangeTracker` (#30), so closing the screen after a change asks to restart.

## 2026-12-02: Hide AI Plus badge

Separate runtime toggle for the AI "Plus" badge next to the home "+" button, so the AI
assistant can stay while the badge goes. Analysed on 7.12.6 only.

- **What the badge is**: home menu item `home_menu_ai_plus`, registered with
  `HomeMenuService` (item `po`, view `AIPlusMenuView`; data source `mo`). It is a separate
  item from the "+" button (`homepage_add`, registered with `AbsHomeHubService`).
- **Visibility**: `mo.f()` returns VISIBLE only when `AIAssistantEnableServiceImpl.k0()` is
  true, and `mo.f()` is the only caller of `k0()`. `k0()` is the AND of:
  `n0()` (= `o0()` = PackConfig `is_ai_assistant_support`), `op.d(SHOW_HOME_PLUS)` (the
  `show_home_plus` key inside the PackConfig JSON string `ai_assistant_cfg`, not a boolean
  flag of its own), an entry-type check (`p55.a(ENTRY_TYPE_FIXED, "cTW8YSdhNf")`),
  `!pa30.k()`, and `AiQuotaDetail.getPointsSource() == "TRIAL"` (it is a trial upsell).
- **Why "Hide AI assistant" already hid it**: the `is_ai_assistant_support` term. For the same
  reason "AI hidden, Plus shown" is not possible; the settings screen greys out the Plus switch
  while the AI assistant is hidden.
- **`is_aiAssistant_show_in_nav` / `is_aiAssistant_show_in_deeppull`** are read only by
  `HomeMenuService`, for the legacy mini-app AI entry (`aiAssistant_router`) used when the AI
  assistant is off. They do not affect the badge.
- **Hook**: `AiPlusBadgeCheckFingerprint` (class `AIAssistantEnableServiceImpl`, `()Z`,
  `getPointsSource()` call followed by `"TRIAL"`) gets an early `return false` while
  `SmartLifeSettings.hideAiPlusBadge()` is on (key `hide_ai_plus_badge`, default hidden,
  applied-patch ID `hide_ai_plus_badge`). `ConfigOverrides` cannot do this: `show_home_plus`
  is a key inside a JSON string, and overriding `ai_assistant_cfg` would change every other
  AI sub-switch too.

## 2026-12-03: Redesigned settings screen

The settings screen moved from a small `AlertDialog` to a full-screen layout in the style of
Morphe's and recent Android settings screens. Everything is still built in code (no resources).

- **Window**: a `Dialog` with `Theme_Material[_Light]_NoActionBar`, full screen, drawn behind
  transparent system bars (insets applied as padding). Status/navigation bar icons follow the
  mode; on Android 7 in light mode the navigation bar gets a dark scrim, since it has no dark
  icons. Opens with a fade and slide; the back arrow, back key and (Android 13+) the
  `OnBackInvokedCallback` close it the same way.
- **Colors** (`SettingsPalette`): light/dark comes from the Activity's `uiMode` (the app's own
  dark-mode setting), as in `GlassDrawable`. Dark mode uses a black background, or the app's
  window background when it is a dark plain color; cards are a lighter shade of it. The accent
  is the theme's `colorAccent` when it is readable and saturated, else a fixed blue.
- **Layout**: top bar (back arrow, title that appears once the large title scrolls away),
  large title and summary, category headers in the accent color, rows on rounded cards with
  hairline dividers. Navigation bar settings use two cards: Liquid Glass with its sub-settings,
  and the tab toggles.
- **Switch** (`ModernSwitch`): a Material 3 style switch drawn in code, identical on every API
  level. The whole row is the control: it takes the tap and is exposed to accessibility as a
  checkable `Switch`.
- **Sliders**: inline instead of a separate dialog, with a value chip, the range under the
  track and "Reset" while the value differs from the default. The value is saved when the
  slider is let go (or immediately for keyboard/accessibility changes).
- **Restart**: a floating bar with a "Restart" button appears while a change is pending. Going
  back with a change still pending (`ChangeTracker`) keeps the screen open and asks first, in a
  dialog drawn in the same style (rounded card, "Later" text button, accent-filled "Restart"),
  not an `AlertDialog`. "Later" closes the screen; back only dismisses the prompt (taps outside
  it are ignored), so the screen cannot be left without a choice. If the prompt cannot be shown, the
  screen just closes.
- **Activity recreation**: the screen is a dialog of the Activity that opened it. An
  `ActivityLifecycleCallbacks` watcher dismisses the screen and the restart prompt when that
  Activity is destroyed (e.g. recreated by a dark-mode change), so the window does not leak, and
  shows a toast when a change is still waiting for a restart.
