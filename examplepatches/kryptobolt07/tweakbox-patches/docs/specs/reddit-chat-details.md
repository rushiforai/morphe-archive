# Reddit — Expanded Chat Details

- **Status:** `retired`
- **Updated:** `2026-12-15`
- **Verified:** `2026.49.0`
- **App:** `com.reddit.frontpage`
- **Summary:** Retired. Replaced Reddit's chat settings page with a page of its own: header, actions, Reddit's options, and the chat's members, media, links and pins. The user removed it after trying it; Reddit's own page is back.
- **Patch(es):** none (the `Expanded chat details` patch was removed)
- **Extension:** none
- **Compatibility:** `COMPATIBILITY_REDDIT`
- **Decisions:** [ADR 0009](../decisions/0009-reddit-screens-as-themed-views.md) (themed Views)

---

# Part A — Product

## Summary

Opening a chat's name showed a richer settings page in place of Reddit's. It shipped in `v1.1.0-dev.11` as blocks inside Reddit's page and in `v1.1.0-dev.12` as a full replacement. After using it on the phone the user asked to remove it: it did not look good enough next to Reddit's own screens. Chat search is unaffected and is still reached from the chat's search button.

## Why it was retired

- A second design for a page Reddit already draws well has to match Reddit everywhere it shows, and both versions fell short.
- Most of its value (media, links and pins of one chat) is already in room search.

If this comes back, start from an [interaction contract](../templates/spec.md) and mock-ups the user has approved before any code.

---

# Part B — Implementation

The code was removed. It lives in git history up to commit `721ada7`: `ChatDetailsPatch.kt` hooked the start of both page bodies and built Reddit's own page events found by their printed names, and the views were `ChatDetails*.java`.

## Dead ends

- **Blocks added into Reddit's own page (`@v2026.49.0`)** — Mute appeared twice, the sections looked bolted on, and their tabs left space for a fourth. Replaced by a full page body.
- `@v2026.49.0` A full-screen details page between the chat and Reddit's settings (the first version of this spec, never built) would have hidden Reddit's rows one tap deeper and needed its own mute, profile and navigation. The user asked to extend the existing page.
- **A full page body in place of Reddit's (`@v2026.49.0`)** — Worked technically: one check at the start of each body drew our page, and every action went through Reddit's own events. The user still found it worse looking than Reddit's page and removed the feature.
