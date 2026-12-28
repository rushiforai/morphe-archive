# v2.6.5-dev.11 — overflow menu ownership and playback-list entry

Private candidate based on the exact dev.10 MPP. dev.10 mandatory CI: all three workflows successful; physical acceptance of dev.10 not independently established here. No formal or development release publication.

## Implementation

- The real patched NicoidNicorepoActivity calls LocalPlaylists.menuOrFeed, then FollowFeed.appendSearch259. The search helper previously excluded custom rankings only, so shared-activity screens could expose a NicoRepo-only command.
- Use the existing TabRoutes228 screen discriminator for the menu and the click entry. Also reject the auxiliary followed-channel, creator-follower and creator-series routes not independently guaranteed by the generic discriminator. Null intent/activity is rejected. Remove the search item by its existing ID when the screen does not own it; retain the existing duplicate guard on the correct page.
- Add the existing queue launcher at order 0 before normal playlist-management actions, using its existing ID and click listener. Do not interfere with reorder or bulk-selection menus. Suppress the delayed generic queue insertion on playlist screens so it cannot relocate the existing item.
- Use the same localized playback-list title in the ordinary overflow item and the existing common dialog. No added icon, new tab, floating action or unrelated menu reordering.
- Only four reviewed helper definitions change. No new dependencies, playback sequencing changes, assets, storage schema or Patcher runtime API changes.

## Validation

- Pinned parent: `737c2118d616327f94638e9d4c936de37791e60e33ce2bcec608aaa06f54443b`.
- Candidate: `010953182d70835ac669013870832b8ef6ed765f3456d806a398425686e0dae4`, 11,444,868 bytes (+37).
- Independently reproduced with canonical cached compressor; byte-identical to reference-compressed MPP. 3,814 mutable classes unchanged in inventory; exactly 4 reviewed definitions changed; 3,104 stable helper classes byte-identical. Root DEX 038, 43 classes. Archive/CRC/DEX integrity and no JUnit in delivered payload pass. Seven Patcher canary unit tests pass.
- VerifyMenuCalls.java checks the actual applied DEX route from the Activity through menu assembly, predicate, existing listener and existing dialog. No UI screenshot or Android runtime behavior is inferred from static call wiring.
- Actual stock 6.49 load, fixture and apply: Patcher 2.9.0, 2.9.1, 2.9.2-dev.3 all pass; profile fixtures on 2.9.1 and 2.9.2-dev.3 pass. All three outputs byte-identical (16,003,236 bytes; +216 versus prior host candidate), SHA-256 `0011e710f82f76c25204fe0fa4f3fbf97b3c0602d3c06b30af6f68269a6b0a3d`. VerifyMenuCalls passes on each. Older host checks are not claimed locally for this build. The accompanying CI-only policy keeps the full matrix for this change and release gates, selects active stable/previous stable/preview for future verified new app-only revisions.

## Next implementation boundaries

The current queue dialog reads only ManualQueue119.pending. PlaylistQueueD6.Frame separately stores rows/at/key and nativeMove offers manual queue precedence before passing the frame back into the native foreground/popup cursor. TabQueueD7 and PlaylistTabD5 also own navigation across saved tabs. ManualQueue119.capture saves foreground C1/D1 and popup O/P source fields. Simply presenting the union of these lists with drag/delete operations would not update every authoritative cursor. Unify the session-specific sequence before exposing edits to automatic continuation; use stable occurrence identifiers for duplicate video IDs, preserve the source collection, explicit cursor/loop/shuffle and session ownership, and make the UI a projection of the same sequence. Do not special-case automatic modes or invent unconfirmed future order.

VideoRows191.bind is the common existing video row formatting entry; follow actual adapter coverage and playback owner lifecycle before implementing a row-height-neutral current item indication. LocalPlaylists.choose currently uses an AlertDialog item list; AccountLists.show uses a Spinner and separate memo input. Registration redesign needs shared search/list, fixed chrome and asynchronous success/failure semantics; preserve stable destination IDs, input and selected state, and don't change persistence or duplicate registration behavior without tests. These are not completed by this candidate.

This candidate does not claim the full UI overhaul, queue unification, library upgrades or physical performance audit are complete.
