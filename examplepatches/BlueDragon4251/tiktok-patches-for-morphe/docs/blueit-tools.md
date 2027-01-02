# BlueIT tools

All six tools are available in [BlueIT 1.5.1](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/releases/tag/v1.5.1).
Refresh the source in Morphe Manager or import `patches-1.5.1.mpp` before patching TikTok.

## Getting started

1. Select the patches you want in Morphe. The patcher includes BlueIT Service as a dependency.
2. In TikTok, open **BlueIT Service → BlueIT tools**, check the tools you want and tap **Save**.
   Unselected patches are absent from this menu. Each tool starts off, including on an upgrade.
3. Drag the **BI** shortcut away from the video or text you are reading. Tap it for actions.
   On a recognized series it can show the part number, such as **P3**.
4. To keep the shortcut hidden, enable **Hide floating shortcut**. You can reopen **Manage**
   from BlueIT tools to change preferences or restore the shortcut.

## Sharing and identity

**Smart share history** shows the last confirmed send and the number of distinct recipients
for the current video in the BI menu. The share sheet shows the previous send time on recognized
recipients. **Again?** asks you to confirm a repeat. Choosing a recipient or cancelling does
not count as a send. TikTok must report success for the same recipient object, account and video.
An ambiguous result or a handoff to another app creates no entry. The local index uses hashed
identifiers and timestamps. It holds up to 1,000 entries and expires them after 30 days.

**Account guard** shows a color and alias on recognized share, comment and publishing controls.
Set them separately for each signed-in account in **Share history & account guard**. A confirmation
tap reveals the original control for five seconds. Only the user's tap on the original control
can act. The guard recognizes specific native layouts and English or German labels. Unrecognized
controls, keyboard shortcuts and accessibility actions may bypass the prompt. Always check
the account before publishing.

## Watching videos

**In-video search** uses timed captions. On a playing feed video, open **Search this video's
subtitles**. If a track needs downloading, pick its language to fetch it from TikTok. Search
a word or phrase and tap a result to start two seconds before it. The optional replay repeats
the matched passage once. No timed captions, an expired track or an unsupported player can make
search unavailable. Caption text stays in memory. The loader only accepts first-party HTTPS
tracks, rejects redirects and limits a selected track to 1 MiB across its candidate URLs.

**Automatic part finder** compares numbered public posts by the same creator. It uses shared
title words or matching playlist metadata. Tap **Find other parts** or the part number to open
a match. The index keeps up to 384 posts in memory and only uses posts TikTok has already
loaded. A missing part may appear after you view more of the creator's posts. Results are
suggestions. The tool does not crawl profiles or automatically open another video.

## Comments

**Comment update tracker** records a baseline on the first visible visit to a video's
comments. On a later visit, cyan marks visible comments and replies posted since the previous
visit. Older comments loaded by scrolling stay unmarked. Open **New comments & saved discussions**
while the comments are visible and tap a row to save its root thread. Purple marks a saved
thread. A new visible reply to a saved thread also triggers a local notice. There is no
background polling of TikTok. **Saved discussions** lets you reopen a video or remove a
bookmark. TikTok controls whether the link deep-links to the exact thread.

The tracker keeps up to 300 visit timestamps and 100 thread bookmarks per account.
It stores identifiers and times. Short snippets for choosing a visible thread live only in memory.

## Editing the interface

**Interactive theme editor** lets you tap a native label or panel and select it or its
parent. Edit the background, opacity, text color or corner radius and check the preview.
**Automatic contrast** chooses a readable foreground. Text contrast below 4.5 to 1 gets
a warning. Use **Pick in 5 seconds** to open a transient menu first.

Rules target an activity, window and view hierarchy. Repeated rows of the same layout can
share one rule. Photos, videos, editable fields, web content and BlueIT controls are excluded.
Some custom-drawn or Compose elements have no separately selectable native view. Layout IDs
may change between TikTok versions. Use **Undo last change** or remove the affected rule.
Up to 48 rules can be copied as JSON. Import validates the rules before asking to replace
the existing set. Exported JSON contains layout selectors and styles.

## Local data and checks

Disabling a tool stops its operation. **Clear local data** asks for confirmation before
removing a selected category for all local accounts. Theme rules are device-wide.
The separate share history reset preserves the account guard aliases and preferences.

See the [acceptance results for v1.5.1-dev.12](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/53010235232).

The acceptance workflow builds the Android bundle, checks all six default-off catalog entries,
tests individual patch applications, validates every required native binding, and runs an offline
settings probe on disposable emulators. The probe checks each switch in isolation. Real sends,
account changes and publishing are outside those tests.
