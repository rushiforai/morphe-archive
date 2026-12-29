# Reddit patches for any version

Two patches carry no version restriction:

- **Reddit - Content filters (Experimental, any version)**
- **Reddit - Show flairs in home feed (Experimental, any version)** (installed automatically by the first)

They do the same as the exact-version patches. Select one variant, not both; selecting both is rejected.
Morphe's own "Show flairs in home feed" replaces the same code and cannot be combined with either variant.

As with the exact-version patches, an official Reddit patch that adds the Morphe settings menu must be
enabled and must run first. Without it the patch stops with an error naming the missing settings.
Morphe lists its Reddit patches for specific releases, so other releases need the
non-recommended-version setting (`-f` in the CLI).

## How it works

Almost every Reddit class, field and method name changes between releases. The patch and the injected
code are written with the reviewed 2026.52.0 names. While patching, `RedditResolver` finds the
corresponding name in the selected APK and never looks at the version number. It uses:

- Kotlin `toString()` labels such as `FeedPostSection(linkId=...)`, following the value back to its field;
- names Reddit keeps, such as `Link`, `SubredditFeedScreen` and the coroutine state classes;
- method shapes and calls, and which field each constructor parameter reaches.

Each contract must match exactly once. All names are resolved and all hooks are tried on copies first.
If anything is missing or ambiguous, the patch stops with
`Unsupported Reddit bytecode: could not identify ...` before it changes the app.
Four section types used only by diagnostics (gallery, action bar, preview text, image) are optional.

The names are written into `NativeNames.data()` in the extension, and every reflective lookup goes
through that class. Exact-version builds leave it empty and use the names as written.

Two designs of cached preview posts are supported and told apart by structure:

| Design | Seen in | Flairs |
| --- | --- | --- |
| Direct | 2026.37.0 to 2026.47.0 | Field of `PostPreviewFeedElement` |
| Layout object | 2026.52.0 | Inside a card or classic-post layout |

## Checked releases

`verifyRedditAnyVersion` works on the original DEX files in `Skills/inspection-evidence`:

| Release | Names | Hooks | Renamed copy | Damaged copies | Patched APK |
| --- | --- | --- | --- | --- | --- |
| 2026.52.0 | Identity; hooked code equals the exact-version patches | Yes | Yes | 166 refused | Yes |
| 2026.47.0 | Equal to 61 names reviewed earlier | Yes | Yes | 155 refused | Yes |
| 2026.46.0 | Resolved; no reviewed names to compare | Yes | Yes | Not run | No |
| 2026.45.0 | Equal to 43 names reviewed earlier | Yes | Yes | Not run | No |
| 2026.37.0 | Equal to 38 names reviewed earlier | Yes | Yes | Not run | No |

The renamed copy changes every obfuscated name and the class order. Damaged copies remove or duplicate
one contract at a time. The task also runs the injected flair code against stand-ins for both preview designs.

These are static and offline checks. The any-version builds have not been run on a device.

## Limits

- Releases other than those above are expected to work only while Reddit keeps the same structure.
  Renaming is handled; a redesigned feed, flair row, GraphQL call or preview layout is refused.
- If a future Reddit build stops generating readable `toString()` text, most models cannot be
  identified and the patch refuses it.
- A change of behavior behind an unchanged structure cannot be detected while patching.
- The optional diagnostic section types may be missing from the debug log on some releases.
- Start as guest is a separate patch with its own version handling.

## Updating

When a release is refused, the error names the first missing contract. Adjust that rule in
`RedditResolver` rather than adding names for the release, then add its DEX directory to
`verifyRedditAnyVersion`. A new native name used by the extension must go through `NativeNames` and be
resolved; the verifier scans the extension source and fails on an unmapped literal. When the
exact-version patches move to a new release, its names become the canonical ones: update them together
in the patch, the extension, `RedditResolver` and both verifiers.
