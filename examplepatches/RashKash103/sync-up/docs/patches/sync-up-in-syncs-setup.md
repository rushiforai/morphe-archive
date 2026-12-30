---
patch: Sync Up in Sync's setup
settings:
  - key: sync_up_kofi
    where: Sync's setup > Sync Up
capture:
  setup-navigation:
    open: feed
    settings: {show___onboarding: true}
    wait: 6
    then: ["tap: Next", "tap: Accept", "tap: Next"]
    crop: [0, 0.03, 1, 0.9]
  setup-style:
    open: feed
    settings: {show___onboarding: true}
    wait: 6
    then: ["tap: Next", "tap: Accept", "tap: Next", "tap: Next"]
    crop: [0, 0.03, 1, 0.9]
  setup-menus:
    open: feed
    settings: {show___onboarding: true}
    wait: 6
    then: ["tap: Next", "tap: Accept", "tap: Next", "tap: Next", "tap: Next", "tap: Next"]
    crop: [0, 0.03, 1, 0.9]
  setup-media-badges:
    open: feed
    settings: {show___onboarding: true}
    wait: 6
    then: ["tap: Next", "tap: Accept", "tap: Next", "tap: Next", "tap: Next", "tap: Next", "tap: Next"]
    crop: [0, 0.03, 1, 0.9]
  setup-settings:
    open: feed
    settings: {show___onboarding: true}
    wait: 6
    then: ["tap: Next", "tap: Accept", "tap: Next", "tap: Next", "tap: Next", "tap: Next", "tap: Next", "tap: Next"]
    crop: [0, 0.03, 1, 0.9]
  setup-mature:
    open: feed
    settings: {show___onboarding: true}
    wait: 6
    then: ["tap: Next", "tap: Accept", "tap: Next", "tap: Next", "tap: Next", "tap: Next", "tap: Next", "tap: Next", "tap: Next"]
    crop: [0, 0.03, 1, 0.9]
  setup-sync-up:
    open: feed
    settings: {show___onboarding: true}
    wait: 6
    then: [input tap 1076 1822, input tap 1076 1822, input tap 1076 1822, input tap 1076 1822, input tap 1076 1822, input tap 1076 1822, input tap 1076 1822, input tap 1076 1822, input tap 1076 1822, input
        tap 1076 1822]
    crop: [0, 0.03, 1, 0.9]
pictures:
  - {shot: setup-navigation.webp, caption: "Navigation type, with Floating"}
  - {shot: setup-style.webp, caption: "Style"}
  - {shot: setup-menus.webp, caption: "Menus"}
  - {shot: setup-media-badges.webp, caption: "Media badges"}
  - {shot: setup-settings.webp, caption: "Sync's Settings page, with a few of Sync Up's"}
  - {shot: setup-mature.webp, caption: "Mature content"}
  - {shot: setup-sync-up.webp, caption: "Sync Up"}
---
Adds pages to Sync's own setup, drawn as Sync's own and marked *Sync Up*, so the main choices
these patches offer can be made on the first start.

## What it changes

- **New pages.** The setup, shown on the first start and from *Start setup* after signing in,
  gains:
    - **Style**, with a picture of each style.
    - **Menus**, sheets or dropdowns.
    - **Media badges.**
    - **Mature content.**
    - **Sync Up**: who made it, where it lives, the version, and Ko-fi.
- ***Navigation type* gains *Floating***, with a picture of the floating bar.
- **Sync's *Settings* page** keeps its flair and awards switches and gains a few common Sync Up
  ones, in place of Crashlytics, which reports to a project nobody reads.
- ***Restore purchases* is taken away.**
- **Only what is in the build.** A page is offered only where its setting is in the build.
- **The same pictures in settings.** The Style settings page shows the picture of the chosen
  style above the choice.

<!-- settings -->
