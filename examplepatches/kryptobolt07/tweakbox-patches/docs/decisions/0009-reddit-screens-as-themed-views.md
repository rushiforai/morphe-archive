# 0009. Build new Reddit screens as Android Views themed with the app's own resources

- **Status:** `proposed`
- **Date:** `2026-12-09`
- **Scope:** `reddit`
- **Summary:** New Reddit screens (chat search, chat details) are Android Views in the extension, styled with the app's own theme, icons and text, with small Compose hooks only as entry points.
- **Related:** [chat search spec](../specs/reddit-chat-search/README.md), [chat details spec](../specs/reddit-chat-details.md), [ADR 0003](0003-reddit-tweaks-is-a-behaviour-reference.md)

## Context

The chat screens of Reddit 2026.49.0 are Jetpack Compose, and R8 renames Compose and the app's own design-system composables in every release. Chat search and chat details need whole new surfaces: a search screen with tabs and avatar rows, and a details screen with a header, quick actions and tabs. The user wants them to look native, with good motion. The proof of concept already hosts an Android View inside the conversation header through Compose's `AndroidView`, and draws with Reddit's resources looked up by name: `rdt_*` theme attributes, `icon_*` drawables and `TextAppearance.RedditBase.*`. Resource names survive R8, but class and method names do not.

## Options

### A. Android Views themed with the app's resources

The extension builds each surface from framework widgets. It takes colours, icons and type from the app's theme by resource name and loads avatars through a small bridge. **Pros:**

- Stable across app updates, because resource names don't change.
- Full control of motion: shared-element transitions, circular reveal and keyboard-synced insets.
- Testable in plain Java.

**Cons:** it can drift from the app's Compose components in small details such as ripple shape or exact spacing. **Cost:** a small UI kit in the extension (rows, tabs, search field, sheet scaffolding).

### B. Call the app's own composables

Hand-write calls to Reddit's Compose components (search bar, tab row, avatar, list rows) from patch smali. **Pros:** pixel-identical to the app. **Cons:**

- Each call needs fingerprints for obfuscated composables and their many parameters (`Composer`, change masks, default masks).
- The hooks would break on most updates and are hard to debug.
- Complex layouts are infeasible.

### C. Write our own Compose UI

Ship Compose code in the extension and render it in the app's runtime. **Cons:** the extension would compile against an unobfuscated Compose, while the app ships a renamed and shrunk one, so the classes don't link. This option is not viable.

## Decision

**Proposed: A.** Use small hooks into the app's composables only as entry points: the header action and the header tap. Every surface we open is themed Views. To keep the native feel, reuse resources rather than imitating them, and match the app's measurements on device, recording them in the spec. Accept or replace this ADR before the chat details screen is built.

## Consequences

- One reusable UI kit in `extensions/reddit/` serves chat search, chat details and later features (P5 saved search, F1 muting rules).
- Every surface must be checked in light, dark and AMOLED themes and at large font scale, because nothing is inherited from Compose.
- Avatars and media thumbnails need one image-loading bridge to the app's loader. It is found by anchors and must not be bundled as a second library.

## Revisit when

An app update makes the Compose header hooks unmaintainable, or a reliable way appears to call the app's design-system composables by anchor.
