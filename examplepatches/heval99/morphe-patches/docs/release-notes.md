# Release notes

Every release gets its notes from `.github/scripts/generate_release_notes.py`. semantic-release runs it
(the `generateNotesCmd` in `.releaserc`), and the same Markdown goes to four places:

- `CHANGELOG.md`, which is what Morphe Manager reads and shows for the bundle,
- the `description` field of `patches-bundle.json`,
- the release commit message,
- the GitHub release.

No AI or online service is involved. The same commits and patch lists always give the same notes.

## Where the content comes from

| Source | Gives |
|---|---|
| `patches-list.json` at the previous release and at this one | new and removed apps, added and removed patches (with their descriptions), "now on/off by default", and every compatibility change, per patch. A build-only update shows build numbers. When only some patches of an app support a version, the notes say so. |
| Commits in the range (`feat`, `fix`, `perf`) | one line each under the app named by the scope. `feat` becomes **Improved**, `fix` **Fixed**, `perf` **Performance**. `fix(<app>): updated to version X` gives no line, because the version lines already show it. A commit for several apps is split up, see below. |
| Commit trailers (below) | a reworded line, another category, highlights, required actions |
| `BREAKING CHANGE:` footer | **Important** at the top (see Trailers for why `!` alone is not enough) |
| `.github/release-notes.json` | known issues, plus corrections to commits that are already pushed |

**Range.** A stable release covers everything since the previous stable release, so the notes of all
its dev pre-releases are merged. A dev pre-release covers everything since the previous release on
either channel (stable releases are merged back into dev). CI passes semantic-release's
`lastRelease`, which follows these rules. The preview picks the same tag itself.

**Commits for several apps.** A commit whose scope is no app is listed under the apps it names:

- a subject that ends in the apps, such as `narrower bar in FotMob and Truecaller`, goes to both;
- each `- <App>: <change>` item in the body goes to that app (`- FotMob and Truecaller: ...` to
  both). An item that only describes a new patch, or uses developer words, is left out;
- `update 15 apps to their latest verified versions` or `add X for A and B` gives no line when the
  apps' own lines already say everything in it.

**Developer words.** A fix whose subject talks about opcodes, registers, classes and the like, and
that has no `Release-note:`, is shown as one "Internal fixes" line per app, or under Internal
improvements when it is for no app. Write a `Release-note:` to say what users notice.

**Merged (stable) notes.** Only the two ends of the range count for apps, patches and versions, so
in-between version bumps don't show. Some commit lines are dropped because another line already says
the same thing:

- a commit together with the revert of it in the same range. A re-landed change (`Reapply "X"`,
  or `Revert "Revert "X""`) counts as X, so X is shown once;
- lines about a patch or app that was added and removed again within the range;
- a `feat` that only names patches added in this release and says nothing their **Added** lines
  (patch name and description) don't already say. One extra word and filler such as "add a switch
  to" are allowed. A `feat` that also says something else, such as "add Hide inbox cards and a
  faster contact search", stays;
- fixes to a patch that is new in this release: for users the patch is new, so a fix made to it
  before the release is part of it;
- a commit that only turns patches on or off by default, which the **Changed** line already says;
- a commit that a later one in the range replaces (`Release-replaces:` below), for example a first
  fix that did not hold;
- a line whose every word another line of the same app and category also has.

A commit with a `Release-note:` trailer (or a `note` in `.github/release-notes.json`) stays, with one
exception: in a stable release, a note that only names patches which first came with one of its
pre-releases is dropped, as stable users get those patches for the first time. Use a note when a
dropped line carried something users need to know. The log lists every commit without a line and why.

`add X` for a patch the previous release already had is written as `Updated X`.

## Layout

Sections only appear when they have content, in this order:

1. Version heading, and for dev a one-line pre-release notice
2. The counts: new patches, changed apps, supported apps and what was removed. They count like the
   README: an app is a package name, and a patch counts once per app. An app with a new patch and a
   new version is in both groups of the breakdown, but counts as one changed app
3. "Needs Morphe Manager X or newer", from the newest `BREAKING CHANGE:` footer that says so, in
   this release or any earlier one
4. **Important**: breaking changes and required actions
5. **Highlights**: every `Release-highlight:`, and in a release that changes 10 or more apps also a
   few lines made from the lists: new apps, the first shared improvement, the patches that came to
   the most apps, and the apps with the most new patches
6. **New apps**: supported version, then one line per patch
7. **Shared changes**: universal patches and shared code (`gms`, `controls`, `signature`, ...). Lines
   of one category about the same thing are joined: "Patch settings has a new look" and "Patch
   settings is much shorter" become one line, followed by the further sentences of both
8. One block per changed app: `### App · version`, a **Supported version:** line if it changed,
   then lines like `- **Sofascore - New patch:** ...`, in the order New patch, New, Improved,
   Fixed, Changed, Performance, Deprecated, Removed. A new patch always comes with its description
   from `patches-list.json`. **Compatibility updates** follows: apps whose only change is a new
   version
9. **Removed apps**, **Other changes** (no or unknown scope), **Known issues**
10. **Internal improvements**: `feat`/`fix` with a scope like `ci`, `release`, `build` or `docs`
11. **Credits** (only when old `Ported-from:` trailers are in the range)
12. **Download and verify**: bundle, `SHA256SUMS.txt`, compare link, attestation command

The Markdown stays inside what Morphe Manager renders. Its parser shows headings as plain text, and
bullets with `**bold**`, `` `code` `` and links. It does not render tables, HTML such as `<details>`, or
nested lists. Each `###` heading becomes a card.

On an app's own page, and for its update badge, Manager ignores the heading a bullet sits under. It
only counts bullets whose bold label is the app's name, or whose label part before ` - ` is (letters
and digits are compared, so case and punctuation don't matter). Bullets without a bold label also
count when they name the app in their text. That is why every app line repeats its app, although
the heading above it says it too:

- in an app block: `- **Sofascore - New patch:** Hide gambling warning pop-up — ...`,
- in New apps and Compatibility updates: `- **Sofascore:** ...`.

The other way round, a bullet whose bold label is not an app (`**Fixed:**`) is left out of every
app's page, while one without a bold label is shown on all of them, under a general heading. So
lines in Important, Shared changes and Other changes have a plain label (`- Fixed: ...`). The
highlights made from the lists use a bold label (`**New in 4 apps:**`) on purpose: an app's own page
already has the change itself. Manager shows an app's page only when a line there is the app's own.

The name is the app's display name from `patches-list.json` (the bundle's `Compatibility` name),
which is the name Manager matches. Two limitations:

- If two packages share a display name, the headings add the package (`### Brave (com.x) · 1.0`) and
  the list bullets read `- **Brave - com.x:** ...`. Manager still files those under the name. App
  block lines use `**Brave - New patch:**`, so Manager shows them for both packages: it tells apps
  apart only by name here.
- One package can have two apps: AdGuard's phone and TV apps share `com.adguard.android`. They get
  their own blocks and versions, but count as one app.
- A display name that itself contains ` - ` would break the match. No app's name does today. The
  test `test_every_app_label_is_one_manager_files_under_that_app` checks the rule with a copy of
  Manager's matching.

The section is not called "Updated app support": Manager sorts a card with that title above every
other card, including Important.

Known issues are plain lines (`**Sofascore:** ...`), not bullets. Manager only counts bullets
toward an app's update badge, and an open issue repeats in every release, so a bullet would mark the
app as changed each time.

`@name` and `@org/team` in commit text, trailers, known issues and patch descriptions are put in
backticks, so the GitHub release does not notify anyone. E-mail addresses are left alone.

## Trailers

Trailers are optional. Put them anywhere in the commit body as `Key: value` lines. Without them, the
notes use the commit subject.

| Trailer | Effect |
|---|---|
| `Release-note: <text>` | Use this text instead of the subject. Write it for users. |
| `Release-note: none` | Leave the commit out of the notes. |
| `Release-category: <name>` | One of `Added`, `Improved`, `Fixed`, `Changed`, `Performance`, `Deprecated`, `Removed`, `Compatibility`. `Internal` moves the line to Internal improvements. `none` drops it. |
| `Release-highlight: <text>` | Add a line under Highlights. The normal line still appears. |
| `Release-replaces: <sha>` | Leave out the line of an earlier commit in the same release that this one supersedes. Several SHAs are allowed. |
| `Action-required: <text>` | Add a line under Important, for example "Repatch Sofascore from the original APK". |
| `BREAKING CHANGE: <text>` | Add a line under Important and give the release a major version. |

A breaking change needs that exact footer. semantic-release here uses its default (angular) commit
parser. That parser does not read `feat!:` as a feat, and it ignores `BREAKING-CHANGE:`, so neither
makes a major release. The notes follow semantic-release: `!` alone gives a normal line, not a
Breaking one. The Release step logs `... has '!' or BREAKING-CHANGE but no 'BREAKING CHANGE:' footer`
for such a commit.

Example:

```
fix(samsungkeyboard): make Stop remote updates and Always use GIPHY opt-in

Release-note: Stop remote updates and Always use GIPHY are now off by default.
Release-category: Changed
```

## `.github/release-notes.json`

`dev` can't be force-pushed, so a commit that is already pushed can't get a trailer later. Put the
correction here, keyed by at least 7 characters of the commit SHA. Known issues also live here: one
is listed in every release from `since` up to the one before `resolved`. Both fields are optional.

```json
{
  "known_issues": [
    {"app": "Sofascore", "text": "Spoof signature needs a fresh install.", "since": "3.3.0-dev.2"},
    {"text": "An old problem.", "since": "3.0.0", "resolved": "3.2.0"}
  ],
  "commits": {
    "b4aa1424": {"note": "Spoof signature is now on by default.", "category": "Changed"},
    "8c4b6ba9": {"note": "none"}
  }
}
```

A commit entry may set `note`, `category`, `highlight`, `action`, `scope` and `credits` (a list;
`[]` drops that commit's old `Ported-from:` credit). Only list known issues
that someone has confirmed, and set `resolved` to the release that fixes the issue.

If the file is not valid JSON, it is ignored and the Release step logs why. A bad entry (a known
issue without `text`, or a `commits` key shorter than 7 characters or with a value that is not an
object) is logged and skipped on its own, and the rest of the file still applies.

## Preview locally

The preview never builds, never pushes and never changes tracked files:

```
python -I .github/scripts/generate_release_notes.py --preview --to v3.3.0-dev.3
python -I .github/scripts/generate_release_notes.py --preview --from v3.1.0 --to v3.2.0 --channel stable --output ../notes.md
```

Write `--output` files outside the repository, so they can't be committed by mistake.

A preview of an old tag maps commit scopes to apps with today's patch folders, so the old notes can
differ slightly from the ones that were published. Everything else (lists, commits, config) comes
from that tag.

- `--to` is a tag or ref. For a tag, the version, date and new `patches-list.json` come from that tag.
- `--from` is optional. Without it, the previous release is picked by the channel rules above.
- `--channel` is optional. The default is `dev` for a pre-release version or a preview of untagged
  work, and `stable` otherwise.
- `--output` also writes the notes to a file.
- `--check` exits 1 when the notes do not agree with the patch lists and commits (see Check).

Previewing unreleased work at `HEAD`: the tracked `patches-list.json` is still the one from the last
release. Build a list with `./gradlew generatePatchesList` (it rewrites the tracked file, so restore
it with `git checkout -- patches-list.json`) and pass a copy with `--new-list`. Pass `--version` to
name the release.

Tests: `python -m unittest discover -s .github/scripts/tests`. The snapshot files in
`.github/scripts/tests/snapshots/` show whole notes. After an intended layout change, rewrite them
with `UPDATE_SNAPSHOTS=1` and review the diff.

## Check

After writing the notes, the script reads the Markdown back and compares it with `patches-list.json`
at both ends and with the commits. It reads the lists on its own, so a mistake in the generator does
not hide itself.

| | What | Effect |
|---|---|---|
| **Error** | a wrong count or version; an app, patch, changed default, version change or commit that is missing; anything claimed that is not in the lists; full notes that could not be written or checked | the release stops |
| **Warning** | a new patch without a description, a very long line, an issue link no commit names, a fix that needs a `Release-note:` in plain words | logged only |

Both show up on the workflow run. An error stops semantic-release before it commits, tags or publishes
anything: fix the cause and push again.

A commit is checked per app: its text has to be under every app it is for, so the same line under
another app does not hide a missing one. A reason to leave it out counts for that app only.

semantic-release makes the notes a second time after it pushed the release commit. That run prints
the notes from the commit, so the GitHub release gets exactly the text that was checked and is in
`CHANGELOG.md`. It compares them with the released patch list once more, but only reports an error,
as stopping would leave half a release.

The tests make the notes of fixed past releases again and fail on any error, so most mistakes show up
before the Release step.

## When something goes wrong

If the full notes fail, the script logs `[release-notes] full notes failed (...)` in the Release step
and prints a plain list of the commits instead, or just the heading and the download link if that
fails too. That is an error as described above, except for a first release, which has no earlier list
to compare with. Every run logs the range it used, for example
`[release-notes] range: v3.2.0..HEAD (stable)`.
