# Architecture

## Layout

```
patches/      Morphe patches (Kotlin): fingerprints + bytecode/resource edits
extensions/   Runtime extension (Java), merged into the app as extension.mpe
.github/      Release, PR and app-version workflows
```

Each bytecode patch inserts a small `invoke-static` into an app method and delegates all
logic to the extension under `app.dan.extension`. The extension reads its own
SharedPreferences (`dan_patch_settings`), so every feature can be toggled at runtime from
the settings screen without re-patching.

## Design rules

- **Fail open.** Every extension hook catches `Throwable` and falls back to the app's
  original value. A broken hook must never crash the app or hide content by accident.
- **Hook public SDK or stable app APIs first.** Obfuscated (R8-renamed) classes are matched
  by method signature, never by name.
- **Register budget.** Inserted code only uses free locals (`registers - ins`). Where a
  method has none, the hook rewrites a parameter register in place. Parameters above `v15`
  are passed with `invoke-static/range`.
- **No server-side abuse.** Patches only change what this client renders or sends about
  its own user. Authentication, anti-fraud, payments and paid features are out of scope.

## Patches

| Patch | Hook point(s) | Mechanism |
|---|---|---|
| Hide ads | Google Ads `BaseAdView.loadAd`, `AdManagerAdView.loadAd`, `AdLoader.loadAds`, interstitial `load`, app ad-delivery gate | Early `return` / hide view when enabled |
| Skip Google Ads SDK initialization | `MobileAds.initialize` (both overloads) | Early `return` |
| Disable Firebase Performance Monitoring | Manifest | `firebase_performance_collection_deactivated` |
| Disable home feed video autoplay | Home feed autoplay scroll listener | Early `return` |
| Customize bottom navigation | Bottom navigation config constructor | Filters the tab list (Home is always kept) |
| Dark mode | Manifest themes + `AppCompatDelegate` | `forceDarkAllowed` on app themes, night mode set at startup |
| Patch settings in Account menu | Account menu section constructor and click handler | Inserts a menu item that opens the settings screen |
| Hide floating buttons | "Show entry point today?" checks used by the Home and Jobs screens | Returns `false`, so the app takes its own hide branch |
| Hide viewed ads | Ad detail pager, recommendation repository, page-append coroutine | Records opened ads; adds them to the API's `exclude_list_ids`; filters leftovers on the client and refills short pages |
| Remove telemetry | Analytics dispatcher, Tag Manager tag providers, Facebook logger, Firebase/Crashlytics collection switches, Airbridge options, manifest flags | Drops events at the client; collection flags default off until the app starts |

## Clean share links

Every call site of `Intent.putExtra(String, String|CharSequence)` and
`ClipData.newPlainText(...)` in app code (~400 sites) is rewritten from `invoke-virtual` to an
`invoke-static` extension method with the same registers. The helper only touches
`Intent.EXTRA_TEXT` and clipboard text:

- Chợ Tốt ad pages (`*.htm` on first-party hosts) lose the whole query and fragment.
- Other URLs lose known tracking parameters only (`utm_*`, `fbclid`, `gclid`, `af_*`, ...),
  so functional parameters and deep links keep working.
- Redirect links (`*.abr.ge`) and referral codes are left untouched.

Facebook's `ShareContent.Builder.setContentUrl(Uri)` is cleaned the same way.

## Viewed-ads storage

- `list_id → day` map, oldest first, capped at 5,000 entries and 30 days.
- Persisted as a flat binary file (12 bytes per entry, ~60 KB when full), loaded on a
  background thread and written at most every 5 seconds via write-to-temp-then-rename.
- About 350 KB of heap when full. Lookups never block the UI thread.
- Never leaves the device, except that the 200 most recent IDs are sent as
  `exclude_list_ids` to the recommendation endpoint the app already calls.

## Supporting a new app version

1. Patch the new APK with the current `.mpp` and confirm every fingerprint matches.
2. Re-check register counts of the hooked methods.
3. Test each patch on a device.
4. Add `AppTarget(version = "x.y.z")` to `Constants.kt` and commit as
   `bump: Support Cho Tot x.y.z`.
