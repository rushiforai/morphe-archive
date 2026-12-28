# Comfort & Cleanup

> Reversible declutter layer for Google Photos. **v1.0.0** ships 7 Phenotype-backed declutter filters inside a Material 3 sheet (`Quiet Google Photos`); view-hook suppression for Google One upsells, print-store ads, and Memories categories lands in **v1.x**. Default: OFF.

## Problem

Stock Google Photos is monetised inside the timeline. The user sees, repeatedly and unprompted:

- Google One storage upsell banners and "You're almost out of space" interstitials,
- print-store / canvas / photo-book promotions inside Memories and the Create tab,
- backup nag cards ("Turn on backup", "Finish setting up backup", "Free up space") shown even when backup is already working,
- promotional education cards and OneGoogle subscriber rings in the account area,
- Memories categories the user never asked for (e.g. themed retrospectives, "then and now"), with no master control.

Morphe Google Photos offers a flag manager with curated presets, and the flag database can incidentally disable some of these surfaces — but flags are opaque, undocumented at the point of use, frequently A/B-tested, and toggling one can disable an unrelated feature. There is no plain-language, reversible, version-tolerant switch for "stop selling me things".

## User stories

1. As a paying Google One member, I want the storage upsell banners gone, because they urge me to buy the plan I already have.
2. As a user who finds printed photo books intrusive, I want print-store promotions removed from Memories and Create without disabling Memories entirely.
3. As a user whose backup works fine, I want the "finish setting up backup" nags to stop reappearing after every update.
4. As a bereaved user, I want to disable specific Memories categories (e.g. "one year ago" retrospectives) while keeping the rest.
5. As a cautious user, I want each clean-up switch to be independent, instantly reversible, and to survive a Google Photos update without turning into a blank screen or a broken tab.

## UX inside Morphe Settings

New section header **Comfort & Cleanup**, inserted after **Interface & Navigation**, before **Flags & Experiments** — it is a user-facing comfort feature, not an experiment.

| Row | Type | Plain-language label | Subtitle | Default |
|---|---|---|---|---|
| 1 | switch | **Quiet Google Photos** | Master switch for everything below | OFF |
| 2 | switch | **Hide storage upsells** | Removes Google One banners, quota interstitials and plan prompts | OFF |
| 3 | switch | **Hide print store** | Removes photo-book, canvas and print promotions | OFF |
| 4 | switch | **Hide backup nags** | Removes "turn on / finish backup" cards and education prompts | OFF |
| 5 | switch | **Hide account promos** | Removes promotional rings and OneGoogle offer cards | OFF |
| 6 | action | **Memories categories** | Choose which memory categories may appear at all | all categories ON |
| 7 | switch | **Keep empty-state artwork** | Retains illustrations when a section becomes empty | ON |
| 8 | action | **What was hidden** | Counts per surface since install; reset counter | — |

Rows 2–5 are children of the master switch and render greyed out and non-interactive while it is OFF. The master switch itself does not change any behaviour unless at least one child is ON; the subtitle says `No changes yet — pick what to hide` in that state.

Memories categories screen: a checkbox list of category names as the app displays them, grouped (`Trips`, `People & pets`, `Then and now`, `Themed`, `Collages & animations`, `Best of`), each with a plain description and the internal identifier shown in small text only when **Developer Mode** is ON. Unchecking a category removes it from the Memories feed and from its notification channel; it never deletes existing memories.

**What was hidden** is a diagnostic list, not a settings surface: per surface, how many views were suppressed, last suppression time, and a note that suppression is presentation-only.

## Data sources & implementation approach

Verified surfaces:

- `extensions/.../patches/flags/PhotoFlagsRegistry.java` — `CuratedFlag`, `FlagType`, `CURATED_VERSION`, `CATEGORY_TRIGGERS`, `applyCuratedDefaults`. Existing curated flag example relevant here: OneGoogle subscriber avatar ring (`45781251`). Flag writes go to `PhenotypeFlagManager.getPrefs(context)` (`com.google.android.apps.photos.phenotype`), which is where "hide account promos" lives.
- `extensions/.../patches/PhenotypeFlagManager.java` — `getPrefs`, `CUSTOM_FLAGS_KEY`, curated presets dialog, reset-all-overrides. Any flag this feature sets must be registered there so **Reset All Flag Overrides** can undo it.
- `extensions/.../settings/preference/LogBufferManager.java` — reuse as the counter sink for **What was hidden**.
- Patch-side resource helpers: `patches/src/main/kotlin/app/morphe/util/resource/StringResource.kt`, `ArrayResource.kt`, `CheckStringResources.kt`, and `misc/string/ReplaceStringPatch.kt` — the existing, tested way to anchor on strings rather than obfuscated ids.
- `MorpheSettingsScreen` building blocks (`createSectionHeader`, `createCardContainer`, `createSwitchPreferenceItem`, `createPreferenceItem`, `createMiniChip`).
- Preferences live in `morphe_settings` (`PREF_KEY_*` naming convention, as used by `PhotosOnlyBackupFilter` and `PhotosTimelineFilter`).

Approach, in ascending fingerprint risk:

1. **View suppression (primary).** Patch the construction/attach path of the promo surfaces so the view is created but never attached, or attached with zero height. Anchors are (a) resource names of the promo containers, resolved through `ResourceMappingPatch`, and (b) distinctive strings collected by `CheckStringResources` (e.g. upsell copy fragments, "Get more storage", print-product names). Returning early at attach time is cheaper and safer than suppressing data, because the rest of the screen keeps its layout.
2. **Interstitial suppression.** Quota/upsell dialogs are shown through a small number of internal entry points; gate those calls behind a boolean check so the dialog object is never constructed. This is a behaviour patch (return early), not a resource patch.
3. **Flag-backed surfaces.** Where a surface is genuinely flag-controlled (OneGoogle promos, some Memories experiments), set the flag through the existing `PhenotypeFlagManager` path and record it as a curated override so the standard reset works. Never invent a flag key; only use ones present in `PhotoFlagsRegistry` / the on-device flag dump.
4. **Memories categories.** Filter the category list at presentation time: the feed's category model is read, categories whose identifier is unchecked are dropped before the carousel is built. No server mutation, no notification subscription change beyond suppressing the local notification for that category.
5. **Counters.** Each suppression increments a counter in `LogBufferManager`-backed storage; the diagnostic screen reads it. Counters are local, resettable, and contain no content.

Fingerprint risk: **Low** for storage upsells, print store and backup nags (string/resource-anchored attach-time suppression, no data model touched). **Medium** for account promos (depends on flag semantics and can be neutralised by server-side experiments) and for Memories categories (presentation list shape changes between releases). Failures must degrade to "switch does nothing", never to a blank screen.

## Edge cases

- Promo rendered inside a WebView or a remote-rendered surface — cannot be suppressed by view hooks; must be detected and reported as `not suppressible on this version` rather than silently ignored.
- Localised builds: strings differ per locale. Anchoring must be on resource names first, with a locale-independent fallback; a locale-specific string anchor must never be the only anchor.
- Google Photos update renames the container or changes the layout — the switch becomes a no-op; the UI must show `inactive on this version` in **What was hidden** instead of claiming success.
- Promo occupying a grid slot: suppressing the view can leave a hole. Mitigation: suppress at the adapter level so the slot is not allocated.
- Dark theme and AMOLED (`AmoledDarkThemePatch`) — suppressed views must not leave themed placeholder backgrounds.
- Tablet/foldable layouts with a different container hierarchy.
- Server-side A/B: the user may be in a bucket with no promo at all; the switch must be harmless.
- Backup nags overlap with real backup failures — suppressing the nag must never suppress a genuine error message from Backup Health.
- Unchecking every Memories category leaves an empty Memories tab; the empty state must remain (hence **Keep empty-state artwork**).
- A category identifier seen on one account may not exist on another — unknown identifiers are preserved, never auto-enabled.

## Risks

- Over-suppression hiding a genuinely useful control (e.g. a real storage warning when the account is full) — mitigated by scoping to promotional copy and by leaving error/warning dialogs untouched, cross-checked with Backup Health's failure classes.
- Silent breakage after an app update leaving an empty section or a stuck skeleton loader — mitigated by attach-time (not data-time) suppression and by an explicit `inactive on this version` state.
- Flag-based suppression drifting when Google flips a server-side default — mitigated by preferring view suppression and treating flags as a secondary path, always registered as a curated override.
- Localisation anchor breakage — resource-name-first anchoring plus a test matrix over at least two locales.
- Counters growing unbounded or leaking content — counters are integers only, capped, cleared by **What was hidden → Reset**.
- Users attributing an unrelated regression to this feature — the diagnostic list names exactly which surfaces were touched, enabling fast triage.

## Acceptance criteria

- With the master switch OFF, zero views are suppressed, zero flags are written, and **What was hidden** shows all zeros.
- With only **Hide storage upsells** ON, the Google One banner and quota interstitial are absent on a fixture build, while the account storage page itself still opens and shows the real quota.
- With only **Hide print store** ON, print promotions are absent from Memories and Create, and the rest of Create (collages, animations, movies) still renders.
- With only **Hide backup nags** ON, the backup nag card is absent while a genuine backup failure notice produced by Backup Health still displays.
- Enabling a child switch without the master switch produces no behavioural change and the child row is non-interactive.
- Every suppression increments exactly one counter in **What was hidden**, and **Reset** returns all counters to zero.
- Unchecking a Memories category removes it from the feed and from its notification, while existing memories remain accessible by search.
- Unchecking all categories leaves a rendered empty state (no crash, no infinite spinner).
- On a fixture where the anchor cannot be resolved, the affected switch reports `inactive on this version` and the app renders stock behaviour.
- Turkish and German locale fixtures: upsell suppression still works, proving anchors are resource-based rather than copy-based.
- Toggling any switch takes effect without restarting the app at most one screen transition later, and all toggles survive process death.

## Shipped in v1.0.0 (7 reversible declutter filters)

`v1.0.0` ships **7 declutter toggles backed by registered Phenotype flags** inside a dedicated Material 3 dialog (`ComfortCleanupScreen`), using the same write path as the in-app Flag Manager (`PhenotypeFlagManager.getPrefs`):

| Toggle | Flag id | Surface |
|---|---|---|
| Quiet Memories Explore | `45763041` | Stacked Reels-style Explore card |
| Hide Photo Puzzle card | `45762615` | "Let's play" mini-game card |
| Hide Create-tab hero banner | `45754250` | Rotating hero banner |
| Hide Create suggestion chips | `45774010` | Quick-action pill row |
| Hide Made-For-You promo shelf | `45815129` | Made-For-You suggestion carousel in Create |
| Hide Google One avatar ring | `45531621` | Multi-color Google One subscriber ring |
| Hide Gemini blue aura ring | `45781251` | Blue gradient subscriber aura around avatar |

Each toggle writes `false` when on and *removes* the override when off (stock restored); **Reset All** clears all 7 overrides cleanly. No toggle is written until the user acts.

**What is hidden (shipped in `v1.9.0`; offline-tested only, not yet confirmed on a device).** A read-only view opened from the Comfort & Cleanup dialog (`ComfortHiddenReport`). Per surface it shows whether the filter is on and for how long, with a copy button. The start time is saved in `morphe_settings` (`morphe_comfort_hidden_since_<flag id>`) only when the user switches a filter on, is cleared when the filter is switched off or by **Reset All**, and is not part of a settings export. A filter that was already on before this version, or was set from the Flag Manager, shows `start time not recorded`. This is **not** the per-view counter planned above: the 7 filters work by setting a flag that Google Photos reads itself, so nothing in this bundle sees a card or banner being skipped and there is no number of removed views to show. The view says so.

**Deferred to v1.x (needs patch-time view hooks):** Google One storage upsell banners, print-store ads, backup nags, Memories categories, and the **What was hidden** per-view counter.

## Milestone

- **v1.0.0 (shipped)** — 7 independent, reversible Phenotype declutter filters in `Comfort & Cleanup` (`Quiet Google Photos`) with one-tap `Reset All`.
- **v1.x (planned)** — view-hook suppression for Google One storage upsells, print-store ads, backup nags, Memories categories, and the **What was hidden** per-view counter (a status-only **What is hidden** view shipped in `v1.9.0`).
- **v2.x (planned)** — suppression rules integrated with Automation actions.
