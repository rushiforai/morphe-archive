# Maintenance

How this repository is kept working without anyone watching it. Written for the scheduled Claude
task that looks after it, and readable by a person.

## What this repository is

A small, standalone Morphe patch bundle. It is **not** a fork of the official patches and must
never contain code copied from them. It holds four patches, all for Reddit:

| Patch | App | Package | What the patch does |
|---|---|---|---|
| `Profile archive` | Reddit | `com.reddit.frontpage` | merges the extension, adds a provider, adds one call to the app's network library, and one at the end of every constructor of the app's keeper of settings. Not selected by default. |
| `Thread archive` | Reddit | `com.reddit.frontpage` | the same extension and the same changes as `Profile archive`, each made once whichever of the two is chosen; switches on another part of the extension. Not selected by default. |
| `Subreddit archive` | Reddit | `com.reddit.frontpage` | the same extension and the same shared changes again; switches on a third part of the extension. Not selected by default. |
| `Markdown preview` | Reddit | `com.reddit.frontpage` | the same extension and the provider, none of the other shared changes; adds one call where Compose makes a text ready to be laid out, and calls in the app's code for writing a comment. Asks nobody anything. Not selected by default. |

All depend on the Reddit app itself, so an update of the app can break them, and so can a change
on the Morphe side. What they depend on, what can break them and how that shows is written down
under [Profile archive](#profile-archive) below, and for the preview under
[Markdown preview](#markdown-preview). The upstream check is for the Morphe side.

Until v2.1.1 the bundle also held `Duet reminders` for YouTube and Reddit. It was taken out because
it did not work; its code is in the history of the repository.

Layout:

- `patches/` the patches (Kotlin) and their tests, which patch a stand-in app built in code
- `extensions/archive/` everything that runs inside Reddit (Java, Android framework and the app's own OkHttp), with its tests
- `scripts/compat-check.sh` the check against the official bundle
- `docs/upstream-verified.json` the last official release this bundle was verified against

## Rules that must keep holding

1. **Unique names.** The extension file is `extensions/profilearchive.mpe`, the Java package is
   `app.variablenine.archive`, the Kotlin package is `app.variablenine.patches`. When two bundles
   contain a class or a file of the same name, the first one loaded silently wins.
2. **The `Compatibility` name stays exactly `Reddit`**, and no app versions are listed.
   Morphe Manager matches that name against the changelog to decide which app to flag.
3. **The provider authority is `<package name>.profilearchive`**, read from the manifest when the
   patch runs. The official Clone app patch renames the package and rewrites authorities that
   start with the old name; this form follows along in either order.
4. **The extension must avoid what the official patches rewrite in every class of an app:**
   no class extending `Activity` or `Application`, no `attachBaseContext`, no `Vibrator`, no
   `PackageManager.getPackageInfo`, no `versionCode`, no installer-source getters, no
   `Resources.updateConfiguration`, no string built by appending `getPackageName()`, no literal
   `com.google` or `com.google.android.gms`. No dependencies and no XML resources either.
5. **Nothing in the extension may crash or slow the host app.** Every callback catches its own
   failures. Nothing touches the disk before the first screen is shown. For Profile archive that
   also means: whatever goes wrong, the app gets Reddit's own answer, unchanged.
6. **No `morphe-signing.pub` in the repository unless the `MORPHE_SIGNING_KEY` secret holds the
   matching private key.** A published key with an unsigned bundle makes Morphe Manager refuse
   every release ("Key changed"). That is what silently broke updates of the 1.x fork.
7. Never force-push `main`, never rewrite or delete release commits or tags, never edit
   `patches-bundle.json`, `patches-list.json` or `CHANGELOG.md` by hand.
8. **Profile archive, Thread archive and Subreddit archive stay off by default**
   (`default = false`), and their descriptions keep saying where they send what. They tell a third
   party which profiles a person looks at, which posts a person reads, and which communities. That is for each person to switch on, not for an
   update to switch on for them.
9. **Profile archive shows nobody what their app would not show them.** What it adds keeps to the
   app's own answer about mature content and to Reddit's own answer about each post. Where one of
   the two is missing it adds less, never more. The rule is written out under
   [Who is shown what](#who-is-shown-what), and every part of it has a test that fails without it.

## How a release happens

- `main` is the only branch that matters. A push to `main` runs `.github/workflows/release.yml`:
  tests, then semantic-release, which reads the commit subjects since the last tag, and if any of
  them releases something builds the bundle, publishes the GitHub release and commits
  `CHANGELOG.md`, `patches-bundle.json`, `patches-list.json`, `README.md` and `gradle.properties`.
  `dev` is only kept identical to `main` by the release itself, for people who switched on
  pre-releases in Morphe Manager.
- Changes go through a pull request into `main` from a `claude/...` branch. `.github/workflows/ci.yml`
  runs on the pull request. Merge with a **merge commit**, never squash: the release notes are made
  from the individual commit subjects.
- The owner does not want to merge by hand. Whoever opens a pull request here also merges it once
  CI is green.

### Commit subjects decide whether an update is announced

Morphe Manager flags an app as "has new patches" only if the newest `CHANGELOG.md` entries contain
a bullet that names the app. The bullets are the commit subjects. So:

| Kind of change | Subject |
|---|---|
| for one patch | `fix(Reddit - Profile archive): Read the new form of a post's row` |
| for both patches, or for the bundle as a whole | `fix: Support official Morphe patches vX.Y.Z in Reddit` |
| nothing a user would notice | `chore: ...`, `docs: ...`, `ci: ...`, `test: ...`, `refactor: ...` (no release) |

`feat` gives a minor release, `fix`, `perf` and `bump` a patch release, a `!` after the type a
major one. `scripts/check-commit-subjects.py` enforces the naming in CI.
Never start a subject with "Add experimental support for": Morphe Manager skips such entries.
Do not use a `BREAKING CHANGE:` footer: everything after it, attribution lines included, ends up
in the release notes. The `!` is enough.

### A release run has to end green

The last thing a release does is copy `main` to `dev`. In 2.0.0 that step failed, after the release
itself had been published, because a `.gitattributes` file asked for line endings that the
committed `gradlew.bat` does not have, which made git see the file as changed. The file was
removed. Do not add line-ending rules back without also normalising the files they cover.
If a release run ends red, read which step failed before doing anything else: when the release was
published and only the copy to `dev` failed, `dev` is merely behind (Morphe Manager takes the
higher version of the two branches) and the next release run brings it up to date.

## The upstream check

Run whenever the official Morphe patches publish a new **stable** release (never for `-dev`
pre-releases). The scheduled task does this every day.

1. **Is there anything to do?** Compare the `version` in
   `https://raw.githubusercontent.com/MorpheApp/morphe-patches/main/patches-bundle.json` with
   `official_patches_version` in `docs/upstream-verified.json`. If they are equal, stop: nothing to do.
2. **Build and test what is on `main`:**
   `./gradlew :extensions:archive:testDebugUnitTest :patches:test :patches:buildAndroid`
   (the Morphe build tools come from the Gradle Plugin Portal and Maven Central; no token is
   needed).
3. **Run `scripts/compat-check.sh`**, with the real app if it can be had:
   `scripts/compat-check.sh --reddit <apk or apkm>`.
   Use the version the new official release recommends: the first non-experimental target of
   Reddit in the official `patches-list.json` (same raw URL, other file name).
   Unmodified app files have been found at
   `https://archive.org/download/sixstrings-apks/com.reddit.frontpage_<version>.apkm` and
   `https://d.apkpure.net/b/APK/<package>?versionCode=<code>`. Never commit an app file.
   Without an app file the script still compares patcher versions and file names; say in the
   report that the combined run was skipped.
   The script switches Profile archive, Thread archive and Subreddit archive on, so a Reddit version they no longer
   fit shows here as a failed patch, with the reason in `<work dir>/reddit.log`. With the Reddit
   app file at hand also run `./gradlew :patches:test -Parchive.redditApk=<base.apk>` (an `.apkm` is a zip
   archive with the `base.apk` inside). It checks more than patching itself does: see
   [Profile archive](#profile-archive).
4. **Read the official changelog** between the two versions
   (`https://raw.githubusercontent.com/MorpheApp/morphe-patches/main/CHANGELOG.md`) for anything
   that touches: the patcher or Gradle plugin version, manifest handling (Clone
   app, package names, authorities, queries), changes described as applying to "all classes", the
   add-on support, or new requirements for third-party bundles.
5. **If everything passes:** record it. Update `docs/upstream-verified.json` and commit it as
   `chore: Verify against official Morphe patches vX.Y.Z` (a `chore` does not release). Pull
   request, CI green, merge.
6. **If something fails:** fix it, then release.
   - *Patcher or plugin version changed:* set the same versions in `gradle/libs.versions.toml` and
     `settings.gradle.kts` as the official repository uses (the plugin's id and the patcher's
     Maven coordinates have changed before, so compare those lines too), adapt the code to API
     changes (`patches/src/main/kotlin` is all the code that calls the patcher), rebuild, rerun
     everything.
     A bundle built for a newer patcher than the user's Morphe Manager ships is unusable there, so
     do not move ahead of what the official stable release uses.
   - *A shared file or class name appeared:* rename ours.
   - *Our provider is missing or the authority did not follow a rename:* read what changed in
     the official manifest handling and adapt `ProfileArchivePatch.kt`.
   - *Other patches now rewrite more of our classes* (`scripts/dex-diff.py` prints what they
     did): read the official patch that does it and decide whether the rewritten call still
     behaves the same for us. If not, stop using the call they hook.
   - *Profile archive failed, or its test with the real app did:* see
     [Profile archive](#profile-archive). Use a subject that names it:
     `fix(Reddit - Profile archive): ...`.
   - Commit with a subject that names the app, for example
     `fix: Support official Morphe patches vX.Y.Z in Reddit`, plus the updated
     `docs/upstream-verified.json` in the same pull request. CI green, merge.
7. **Confirm the release.** After merging a releasing change, wait for the Release workflow, then
   check that `patches-bundle.json` on `main` carries the new version, that the release has the
   `.mpp` attached, and that the newest `CHANGELOG.md` entry has a bullet naming Reddit.

A run ends in exactly one of three ways: nothing to do; verified (or fixed and released), with the
version named; or blocked, with a pull request left open and a comment on it saying exactly what
changed upstream, what was tried and where it is stuck. An open pull request without such a comment
is a failed run. CI results do not always arrive as events: poll the pull request's checks until
they finish rather than waiting to be told.

## Profile archive

### How it works

- The patch adds one instruction at the start of `OkHttpClient.Builder.build()`, a call to
  `ClientHook.onClientBuild`. OkHttp keeps its own names inside Reddit, so this is found by name.
  Every network client the app builds gets one shared interceptor, first in line.
- The interceptor looks at the header `X-APOLLO-OPERATION-NAME`. For `SubmittedPostsFeedSdui` (the
  Posts tab of a profile) and `SubmittedComments` (the Comments tab) it lets Reddit answer, asks
  `arctic-shift.photon-reddit.com` for the same person's posts or comments, merges the two by time
  and hands the app the result (`net/Profile.java`). Everything else passes untouched.
- The archive is asked with `HttpURLConnection`, never through the app's client: that client adds
  the signed-in person's token and device ids to everything it sends. The requests carry a fixed
  `User-Agent` of the patch's own, because the platform's default one names the phone's model.
- For what the archive added, it asks Reddit what it says today, with the app's own questions
  `PostsByIds` and `LiveCommentsByIds` (their ids are constants in `gql/Posts.java` and
  `gql/Comments.java`), 35 things to a question, all questions of a page at the same time. The
  notes in front of the rows come from that (`gql/Fate.java`).
- For comments it also asks `PostsByIds` about the posts they are under, each post once: Reddit
  says of a post, and of nothing else, whether it keeps it from the person who asks and how it is
  marked today. And it asks the archive for those posts (`/api/posts/ids`, fields `id`, `title`,
  `over_18`) where a comment's own record lacks the title or the mark: the archive stores both
  with a comment only since about the middle of 2026.
- The app also asks `PostsByIds` for the posts of such a list, 35 at a time (`getRemoteLinks` in
  `RedditLinkRepository`), and drops a whole answer that has nothing in the place of a post or an
  `UnavailablePost` in it. Once the patch has put archived posts into a list, it takes those two
  out of such answers (`net/Hydration.java`). Anything else that is not a post the app passes
  over by itself: there it asks without the shells of deleted posts (`includeDeletedPosts` off),
  so those come back as the name of their kind alone, and what has no post in it is skipped
  where the answer is read. Asked with the shells, the app's code would fail on an entry that is
  neither a post nor such a shell ("Either postContentFragment or deletedPostFragment must be
  present"). It does ask with them for the page of a single post (`fetchRemoteLinks`, from a
  screen that allows deleted posts), and an answer about one post alone the patch leaves as it
  is. So the thing to look at again in a new version of the app is whether `getRemoteLinks`
  still asks without them.
- The patch changes a second piece of the app: the constructors of the object that keeps the
  account's settings (`com.reddit.account.repository.c` in 2026.40.0) hand each new object to
  `core/Viewer.keeper`, together with the name of its method that says whether mature content is
  shown (`j()` there: the account's own switch, and while browsing anonymously the switch the app
  stores as `nsfw_over18_enabled`). `Viewer.mature()` calls that method when a page is put
  together. The class and the method can have another name in any version of Reddit, so they are
  found by what the method does (`ViewerHook.kt`): the only thing in this patch that is matched
  by shape. Because the app's own method answers, a patch that changes its answer is followed
  without knowing about it. The official "Permanently disable NSFW content" does exactly that.

### What it holds itself to

Each of these is there for a reason that is easy to undo by accident.

- **The app's own call goes down its chain at most once**, with the app's own request for the
  list (for a later page with the cursor put back to Reddit's own). It does not go down at all
  once Reddit's list has ended, or with a cursor of the patch's that cannot be read: then the
  patch writes the answer itself. Everything else the patch asks is a request of its own.
- **A question to Reddit is a call of its own**: a copy of the app's call for the list
  (`Call.clone()`), run with `execute()` on one of the patch's threads. The reason is in the app:
  its last interceptor hands a request to Cronet and waits for the answer with no time limit, and
  gives the request up only when its call is cancelled. Sent down the chain of the app's own call,
  a question could hold the list up for as long as Reddit took, and the one way to end it would be
  to cancel the call the list depends on. A call of the patch's own is cancelled when the page can
  wait no longer. The copy carries the app's request for the list, so it arrives at the patch's
  interceptor like the app's own. The thread it runs on (`Profile.Worker`) carries the question to
  send in its place, and that is how the two are told apart.
- **Nothing a page waits for is without a limit**: 7 s for the archive where Reddit's page has a
  post or a comment on it, 15 s where it has none (the first page of a hidden profile, or a page
  past the end of Reddit's list: there is nothing to look at meanwhile), then 3 s for the
  questions to Reddit and for the archive's records of posts (`ARCHIVE_NS`, `ALONE_NS`,
  `DETAILS_NS` in `Profile.java`). A page that ends up without rows and is not the last is put
  together again from the next part of the archive, up to three more times, with 7 s for the
  archive each time. All of it ends at once when the app cancels its call, which it does when the
  person leaves the screen. An answer that is there is used, however late it is looked at.
- **The archive is asked again when it is too busy, and a search can outlive the page that began
  it** (`ArcticShift.Search`). Version 2.1.0 asked once and took every miss for "no answer", which
  is why it showed that message so often. Measured on 2026-12-12 with about a hundred requests
  of the kind the patch sends, the archive turned about every second one away within a second or
  so, with status 422 and `{"data":null,"error":"Timeout. Maybe slow down a bit"}`: whatever the
  account, the number of things asked for and the pace, in runs of up to twenty seconds. The same
  request sent again was answered, as a rule at the second try. Its own description says
  "Sometimes the database needs to warm up, so if you try again a second time, it might work."
  Why it does that is not known: its server's code is not public. So:
  - A search asks up to eight times, with 0.5, 1, 2, 3, 4, 4 and 4 s in between
    (`AGAIN_AFTER_MS`), and begins no try later than 45 s after it began. "Too busy" is status
    422 with those words (or with nothing that can be read), status 408, or the words under
    status 200. At most three of the tries may end with a broken archive (status 500 and up),
    with no connection, or with a 429. Status 400 is what the archive answers to a request it
    does not take (a number that is none got `"'limit' must be a number"`): that and every other
    status is not asked again, and neither is an answer that is no list. An answer of more than
    4 MB is asked for once more, 25 things instead of 100.
  - With a 429 the archive names the seconds to stay away (`X-RateLimit-Reset`: it sends that
    header with every answer, and only with a 429 does it mean "come back then"). Up to 30 s a
    search waits out itself. A longer rest ends it, and no search begins while more than 30 s of
    the rest are left (one that begins after that waits out what is left before it asks). More
    than ten minutes are not taken at the archive's word.
  - Two pages that want the same answer (the same kind of thing, the same name, from the same
    point of the list) wait for one search. When the last page that waits is cancelled by the
    app, the search is given up.
  - A page that runs out of time while the search is still asking is put together without the
    archive and says "... has not answered yet. A message follows." The search goes on. When it
    is over, a second message says how it ended ("... answered. Refresh u/NAME.", "... has
    nothing more by u/NAME.", or the reason and "Try again in a while."), unless a page is
    waiting for that same search again by then: that page shows the answer, or says itself why
    there is none. An answer that came when no page was waiting is kept for three minutes (four
    such answers at the most) and handed to the next page that asks the same, once.
  - The second question, about the posts that comments are under, is asked up to three times
    when the archive is too busy or broken (`ArcticShift.posts`).

  All of these numbers are there to be changed when the archive behaves differently. Measure
  first, with the requests the patch sends and a client name that says what is asking.

  The tests are `net/SearchTest` (a search by itself) and `net/ProfileTest` and `net/PostsTest`
  (a page around it). Where a test has something to do while a request is on its way, the
  stand-in for the archive keeps that request waiting until the test has done it
  (`FakeArchive.hold` and `release`). An answer that merely takes 300 ms is no substitute: the
  machine that runs the checks is slower than that now and then, and the checks of this change
  failed once because of it.
- **Whoever does not answer is left alone for a while.** The archive: after three searches in a
  row that ended without an answer (each has asked up to eight times by then), for half a
  minute, doubling up to five minutes (`ArcticShift.failed`). A search that was given up, or
  that ended because of a rest or of this pause, does not count. Any answer ends the count and
  the pause. A search that is on its way when the pause begins stops at its next try. Reddit's
  questions by id: after three in a row that were turned down, failed or late, for ten minutes,
  then one try, and on only if that one was answered (`Profile.Breaker`, one for posts and one
  for comments).
- **A message is short, and it is for somebody who is looking at the app** (`net/Messages.java`,
  `core/Notice.java`). Android shows no more than two lines of a toast of an app that targets
  Android 12 or later, and cuts off the rest. Its system interface lays the text out
  (`text_toast.xml`, the same in Android 14, 15 and 16): 16 dp of padding at either side, the
  app's icon of 24 dp and 10 dp after it, then the text at 14 sp. The layout names 300 dp as
  the most (`toast_width`), which would leave the text 234 dp. The kind of row that is written
  on takes no such limit, so in fact the window decides: one that is as wide as its content is
  laid out in 320 dp first on a phone, more on a tablet (`config_prefDialogWidth`, in
  `ViewRootImpl.measureHierarchy`), which leaves the text 254 dp. `MessagesTest` shows the row
  doing so with Android's own layout for a message that an app draws itself, which is written
  the same way. The smaller of the two, 234 dp, is what the messages are measured against: 35
  to 40 letters a line. The messages of 2.1.0 began with "Profile archive: ", and laid out like
  that only the two shortest of them were shown whole. Now a message is one or two short
  sentences without the patch's name, and the test lays every one of them out with Android's
  letters, in that width and in one a tenth narrower (most still fit where letters are a fifth
  wider). A new message belongs in that test. What a phone's maker changed about the layout,
  and text that is set larger, are not covered.

  The same message is not shown twice in half a minute, and another message is not held back
  by it. A message that is due while the app is not in front of the person, which the end of a
  search that outlived its page can be, is not shown: Android's number for the importance of
  the app's process has to be 100 ("foreground") or 200 ("visible").
- **The archive is never asked about the person's own profile** (`core/Own.java`). Its operator
  sees the name asked about and the network address of whoever asks, and for a person's own
  profile that pair says whose address it is. A profile is the person's own if its name is that of
  an account the app keeps with Android (`AccountManager`, the kinds of account that belong to the
  app's own package), or if the app's request for the posts says so: the variables
  `includePostPreviewPostRecoveryInfo` and `includePostPreviewNudgeCrossPostInfo` are true on
  one's own profile only. The request for comments does not say. Where the accounts cannot be
  read and the app has not said, the profile counts as the person's own. Decided where a list
  starts, and a "yes" is kept until the app is closed.
- **A row shows what Reddit says today where Reddit says the thing is up**: its title and text.
  Otherwise the archive's. The score and the person's own vote are Reddit's wherever Reddit
  returned the thing at all. A mark as mature or spoiler counts from either side. The site shown
  next to a link is read off the link's address, not taken from the name the archive stores for
  it.
- **A note that rests on the archive alone says so** (`..., per the archive`), and a removal the
  archive saw only at its one look says that too (`..., per the archive's first look`) and is not
  treated as a removal.
- **The questions by id ask for as little as they can.** Every optional part of the two questions
  is switched off, except the three that are read here: deleted posts, the reason a post is kept
  back, and the community a post is in. That is not how the app sends them. The answers stay
  small. It also means Reddit can tell these requests from the app's own. The README says so.

### Who is shown what

Rule 9, written out. `R` is a row from the archive. `X` is the post it is about: the post itself,
or for a comment the post it is under. Steps 1 to 4 are in `Profile.describe`, `Feed.withheld`,
`Feed.mature` and `Feed.answered` (`gql/Posts.java`, `gql/Comments.java`, `gql/Fate.java`), with
what counts as an answer also in `ListPage.byId` and `Profile.note`. Step 5 is in `Profile.merge`,
step 6 in `Profile.details`.

1. **Reddit is asked about `X`** by its id, for everybody and whatever their settings. If it
   answers with an `UnavailablePost`, `R` is not added. That is how Reddit says that it keeps a
   post from the person who asks.
2. **Whether `R` is mature** has three answers. *Yes* if anybody says so: the archive's record of
   `R`, the archive's record of `X`, Reddit's `isNsfw` for `X` today, or the `isNsfw` of the place
   Reddit names with `X` (its community, or the profile for a post on somebody's profile). One yes
   is enough, whoever else says no, because the marks were looked at at different times and are
   often set late. *No* only if somebody who can know says so: for a post Reddit returns today that
   is Reddit alone (`isNsfw` false), for a post Reddit does not return it is the archive. Otherwise
   *nobody said*, and that counts as mature. A record's mark is read as a yes in any form it comes
   in and as a no only as JSON's `false` (`Thing.mark`).
3. **Whether Reddit answered about `X`**: it was asked and what came back is understood. That is
   a `SubredditPost` or `ProfilePost`, the shell of a deleted post, or nothing for `X` in an answer
   that is otherwise complete. Anything else is no answer: an error, no answer in time, a
   question that was not sent because Reddit turned the last ones down, an answer that looks cut
   short (it holds the first ten or more of the posts asked about and none of the later ones, in
   fewer places than posts were asked about), a kind of answer no version of the app knows.

   Not everything in an answer says which post it is about. The question asks for the id of a
   post kind by kind, and of a kind it has no words for, all that comes back is the name of the
   kind. Two of those are known and mean that a post is gone, which is what a missing post counts
   as anyway: nothing at all in the place of a post, and a kind whose name starts with `Deleted`
   (`DeletedProfilePost`, the shell of a post that was deleted from somebody's profile, always
   comes this way). Anything else without an id that can be read may be a new way of saying no,
   and about any of the posts the answer does not name. Then there is no answer about any of
   those (`LookupAnswer.unplaced`).

   The same goes for an answer that says something about a post twice, or about a post that was
   not asked about: either may stand where the word about another post was expected, so there
   is no answer about the posts it does not name (`ListPage.byId`, `Profile.note`). Where the
   two things said about one post are not the same, neither is taken, and there is no answer
   about that post either.
4. **Where the app shows mature content**, `R` is left out if it is mature (or nobody said) *and*
   Reddit did not answer. **Where it does not**, `R` is left out if it is mature (or nobody said)
   *or* Reddit did not answer.
5. **A row that is left out leaves no trace** in the list. If rows were left out only for want of
   an answer, a message says so. If that leaves nothing of the archive's for a page, the page is
   put together as if the archive had not answered, and the archive is not asked for more for
   that page: its rows could not be shown anyway.
6. **Which posts the archive is asked about** in its second request depends on what its own
   records lack, never on the person's setting. How often the archive is asked can depend on it
   (a page that ends up empty is put together again from older things), and the README says so.

What the rule rests on, and what it cannot do:

- `Viewer.mature()` is the app's switch and nothing more. Reddit also keeps mature content from
  people because of their age, an age they have not shown, or the law where they are. Nothing in
  the app's code says that the switch knows of those. That is what step 1 is for, and why nothing
  mature is added without Reddit's answer (step 4).
- Where the app cannot be asked (the keeper never reported, its method is gone or fails),
  `Viewer.mature()` says no and the log (tag `ProfileArchive`) says `mature setting not read:`
  with the kind of failure (see "When it fails").
- A comment is judged by its post. Reddit's answer about a comment says nothing of this kind.
- Somebody who is shown mature content and gets no answer from Reddit is shown what the archive
  knows as not mature. If Reddit keeps such a post from them for another reason, it is shown all
  the same. The README says so.
- That Reddit answers with an `UnavailablePost` at all was read from the app (the question's
  text has the fragment, and the app throws away a whole answer that holds such a post). It has
  not been seen. See "Never seen".
- With the shell of a post that was deleted from somebody's profile Reddit names no profile. So
  whether that profile is one for adults is not learned, and such a post is judged by the mark
  the archive saw on the post itself.
- A community that has gone private, was banned or was put under quarantine since the archive
  looked is not treated differently. Whatever Reddit answers about its posts is weighed by the
  steps above like any other answer.
- A post of which nobody says whether it is mature is added only for somebody who is shown mature
  content, and is drawn like a mature one, without text and picture, and without the mark
  (`Posts.edge`).

The tests are `net/ProfileTest`, `net/PostsTest` and `gql/WhoIsShownWhatTest`, each also in a
variant that runs on the simulated Android. When this rule is changed, check the tests the way
they were checked when it was written: break the rule on purpose, one small way at a time (a
condition dropped, a yes ignored, a no assumed), and see that a test fails each time. A way of
breaking it that no test notices is a missing test.

### Next to the official patches

Every official patch for Reddit (v2.5.0) was read for how it could meet this one: the official
sources, and the app (2026.40.0) as it is after patching. Nothing was run on a phone for it.
Version 2.1.0 has since been used on one phone, by the owner; which other patches were applied
there was not recorded. What came of the reading:

- **Permanently disable NSFW content** changes the answer of the method that `Viewer.mature()`
  asks. That is why the patch asks the app and keeps no switch of its own: the first version did
  not ask, and added mature rows with that patch switched on.
- **The feed's filters** (Keyword filters, Flair filters, Content-type filter, Hide interactive
  posts, Show flairs in home feed) are calls at the start of one method that every list of feed
  elements goes through, the two lists of a profile included. They see the patch's rows as they
  see Reddit's. Keyword filters are regular expressions that ignore case. They are matched
  against the text of the title, which starts with the patch's note, and against the text of the
  `Link` the app builds from its own `PostsByIds` answer, which the row may not show. Flair
  filters know a post's flair from a flair element, which the patch does not write, or from that
  `Link`. Comments are not matched against keywords at all. Not traced: whether the list goes on
  loading when a keyword rule hides every row of a page, which on a hidden profile are all the
  patch's.
- **Double-tap to upvote** (off until somebody switches it on) sends the vote of the row's score
  bar. The app's vote handler stops when it has no `Link` for the post, as it does for the
  button, and the arrow is drawn all the same.
- **Clone app** renames the package and rewrites every provider authority that starts with the
  old name, after all patches have run, so the authority follows (rule 3). `Own` finds the app's
  kinds of account by the package they belong to. In a clone installed next to the original app,
  Android keeps the kind of account with the app that registered it first (read in Android's
  source, not tried on a phone). Then none belongs to the clone, the accounts are not read (the
  log says `accounts not read`), and a profile counts as somebody else's only once the app's
  request for its posts has said so: its Comments tab is filled only after its Posts tab, sorted
  by New, was loaded. That is the safe side.
- **Start as guest** lets the app run with nobody signed in. Then no account has the profile's
  name and the request for posts says "not one's own", so the archive is asked about any profile.
- **Private browsing mode** acts on Reddit 2026.43.0 to 2026.47.0 only, by its own description,
  and does nothing on 2026.40.0. The app's own anonymous browsing keeps the real accounts with
  Android, so `Own` still knows them. What the official patch does to them on the versions where
  it acts was not traced.
- **Nothing else meets it.** No official patch adds code to the app's OkHttp client or changes
  a request or an answer on its way (their own requests are made with `HttpURLConnection`). The
  ones that act on a list act later, on the elements the app has made from the answer. None
  rewrites calls in every class of the app in a way that reaches the extension (rule 4), and
  Spoof signature, Change installer source and Disable Play Store updates leave accounts,
  providers and the archive's connection alone. Override certificate pinning (off unless
  switched on) makes the whole app trust the certificate authorities a person has installed,
  and so the connection to the archive as well: that is what it is for. With all of them applied,
  `scripts/dex-diff.py` finds every class of the extension unchanged and both of the patch's
  calls in place.

At a new official release, the patches to read again for this are the ones that touch: the
method that says whether mature content is shown, the feed's element filters, accounts and
package names, and anything that adds an interceptor or changes `OkHttpClient.Builder.build()`.

### What it takes for granted, and what guards it

| What | Guarded by |
|---|---|
| The OkHttp classes, methods and fields the extension calls exist in the app | `OkHttpCheck.kt`, while patching: the patch refuses the app and names what is missing |
| The app still asks for the two lists under those names | `RowCheck.kt`, while patching |
| The app does not insist on a field in a row that the patch does not write | `RowCheck.kt`, while patching, as far as the app's reading code is recognised. What the patch writes is listed in `gql/Written.java`, and `WrittenTest` holds that list against the real output. |
| The reading code is still recognised; the other names the extension sends and looks for exist in the app; the ids of the two questions by id are still the app's | `ProfileArchiveRealAppTest`, only with an app file: `-Parchive.redditApk=<base.apk>` |
| The pages the patch writes are right in every other respect (types, the spelling of a time, numbers that fit) | The extension's tests, by what was learned from Reddit 2026.40.0. For a new version, see "Trying the app's own reading code" below. |
| Arctic Shift answers as it did | Nothing while patching or in a test. `shift/ArcticShift.java` takes an answer only if it is a list under `data`. "Too busy" is asked again, everything else ends the search, and the message names which kind of failure it was (see "When it fails"). Then the lists are Reddit's alone. How the archive answered on 2026-12-12 is under "What it holds itself to". |
| Reddit answers the two questions by id | Not known: see "Never seen". If Reddit turns them down or does not answer in time, the patch stops asking for ten minutes at a time. Without an answer about the posts it then adds nothing where mature content is off, and only what the archive knows as not mature where it is on. Where a row is left out that an answer could have brought, its message says "The archived posts are left out: Reddit did not answer." (or "Some archived ..." where other rows of the page were added). Where rows are added, their notes rest on the archive's word, and say so. |
| The app has one method that says whether mature content is shown, in a class whose constructors can be made to report | `ViewerHook.kt`, while patching: it looks for a method that takes nothing, returns yes or no, names the stored setting `nsfw_over18_enabled` and calls `AccountPreferences.getOver18()`. None, or more than one, or a class that cannot be changed safely (seven checks in `settingsKeeper()`, such as a constructor that catches errors or reuses the register of the new object): the patch refuses the app, and the message says which. |
| That method is the one the app's screens go by | Read from Reddit 2026.40.0. Found by the same shape in 2026.10.0, 2026.24.0, 2026.37.0 and 2026.49.0 (`b.j()`, `b.i()`, `c.j()`, `c.k()` of `com.reddit.account.repository`). Not checked while patching beyond the shape. `scripts/dex-diff.py --keeper` shows in a patched app which method is asked and whether another patch has changed it. |
| Reddit says `UnavailablePost` for a post it keeps from the person who asks, and names the `isNsfw` of a post's community or profile with it | Read from the text of the app's `PostsByIds` question in 2026.40.0. `ProfileArchiveRealAppTest` checks that the app still has the names. What the servers do: see "Never seen". |
| The app keeps its accounts with Android under their user names, and its request for posts says whether the profile is one's own | Read from Reddit 2026.40.0 (`RedditSession` is made from an account's name; the two variables are set where the app compares the profile's name with the session's). No check while patching. If either goes, `Own` errs on the side of not asking the archive. |

A refusal while patching is the intended way for this patch to fail: nothing is broken for anyone,
and the message says what was found. It is still a failure to fix, because people who had the
patch lose it with the next Reddit version.

### When it fails

- **"The OkHttp inside this version of Reddit differs ..." with a list of what was not found.** Read
  how the named class looks in the new app, adapt the extension (`net/Bodies.java`,
  `net/Responses.java`, `net/GqlRequest.java` are the places that touch OkHttp), and set `okhttp`
  in `gradle/libs.versions.toml` to the version the app contains, so that the extension is compiled
  against what it will run with.
- **"... it insists on X in a Y".** The app's code for reading a `Y` now wants a field `X`. Find
  that code in the app: it is the class whose static initialiser lists the field names given for
  `Y` in `Written.java`. Its type and a harmless value for `X` can be read off it. Write the field
  in `gql/Posts.java` or `gql/Comments.java`, add it to `Written.java` (`WrittenTest` fails until
  both agree), and try the result on the app's own reading code.
- **"... it no longer asks for a list named X".** The app loads that tab another way. This needs
  the full work again: the new question, its variables and the form of its answer. Until then
  there is nothing to release. Say so on the pull request.
- **"This version of Reddit does not keep its setting for mature content where ..."**, or
  **"... has more than one place that says whether mature content is shown (...)"**. The method
  `ViewerHook.kt` looks for is gone or no longer the only one of its shape. Find in the new app
  what the settings screen and the feeds ask before they show something mature (in 2026.40.0:
  `session.isIncognito() ? store("nsfw_over18_enabled") : accountPreferences.getOver18()`), and
  describe that in `saysWhetherMatureIsShown`. Do not make the patch pick one of several by
  guessing: the wrong one shows mature content to somebody who has it off, or hides it from
  everybody without a word.
- **"The part of this version of Reddit that keeps the setting for mature content (...) is built
  in a way this patch does not know: ..."** The method was found, and its class cannot be changed
  in the way that the top of `ViewerHook.kt` shows to be sound. The message ends with what was
  found, one of the seven checks in `settingsKeeper()`: nothing in the app makes the object, or
  one of its constructors has no code, catches errors, has a single register, has fewer registers
  than parameters, reuses the register of the object it makes, or never returns. Read the
  constructor in the new app and extend the change so that it is sound there too, with a case in
  `ProfileArchivePatchTest` that has the same form.
- **Nothing mature is ever added, on a phone where mature content is on.** The app could not be
  asked. The log (tag `ProfileArchive`) says `mature setting not read:` and the kind of failure,
  no more: `IllegalStateException` (no keeper has reported, or the app has thrown the last one
  away), `NoSuchMethodException` (the keeper has no method of that name that takes nothing and
  returns yes or no), or `InvocationTargetException` (the app's own method failed).
- **"The archived posts are left out: Reddit did not answer." (or comments) on every profile.**
  Reddit does not answer `PostsByIds` the way the patch sends it. Compare what the patch sends
  (`Posts.lookupVariables`, `Posts.lookupId`) with the app's own question, as for the "ids of the
  questions by id" below. Until that is fixed the patch adds nothing for people who have mature
  content off, which is what rule 9 asks for. For people who have it on, it adds what the archive
  knows as not mature, and a message comes only with a page on which something else was left
  out.
- **`ProfileArchiveRealAppTest`: "kinds whose reading code was not recognised".** The patch still
  applies, but it no longer guards that kind. Either the field names by which the code is found
  have changed (second part of the line in `Written.java`), or the app's build now puts such code
  together differently (`RowCheck.kt` describes the form it expects).
- **`ProfileArchiveRealAppTest`: "names the extension relies on and this app does not have".**
  Find out what took the name's place in the app, and where the extension uses the name.
- **`ProfileArchiveRealAppTest`: "ids of the questions by id".** The app asks `PostsByIds` or
  `LiveCommentsByIds` in another form than the patch sends. The patch sends the form of
  2026.40.0 whatever the app is, and Reddit has to keep answering that form for 2026.40.0 itself
  to keep working, so this is a warning, not an outage. Whether Reddit answers it to another
  version of the app has not been tried. Read the new id and the variables from the app's class
  for that question, compare them with `lookupVariables` and with what `Fate` and
  `Posts.withoutGaps` read from the answer, then change `lookupId`. Since rule 9 an answer about
  posts is what most of the patch depends on: see the entry above this one.
- **`ProfileArchiveRealAppTest` fails where it looks at the keeper of settings** ("constructors of
  the keeper of settings that do not report", or one of the lines of code it prints). The patch
  applied and the result is not what `ViewerHook.kt` promises. Do not release. The test prints
  each constructor's last instructions, which is where to start.
- **The archive is not asked about anybody** (no message, no archived rows, on every profile).
  `Own` takes every profile for the person's own: Android refused the list of accounts and the
  app's request for posts no longer carries the two variables. The log (tag `ProfileArchive`)
  then says `accounts not read` and the kind of failure. If only the Comments tab stays without
  archived rows until the Posts tab was loaded, the accounts are not read and the request for
  posts still says whose profile it is: that is expected in a clone installed next to the
  original app (see "Next to the official patches").
- **Arctic Shift changed or is gone.** Nothing shows while patching or in a test. People see a
  message on every profile, and its words say where to look (`Messages.reason`):
  - "Arctic Shift is too busy": eight tries in a row got the archive's "Timeout. Maybe slow down
    a bit". On 2026-12-12 the fourth try at the latest was answered. If this comes often, the
    archive is under more load than it was, or it has begun to mean those words: measure again,
    then change the waits (`AGAIN_AFTER_MS`), not the number of pages that ask.
  - "Arctic Shift has a problem": status 500 and up, three times. That includes the errors of
    the network service in front of the archive (Cloudflare).
  - "Arctic Shift cannot be reached": no connection, or none in 4 s, or no answer in 8 s, three
    times. (Android, as its sources of version 14 read, tries each address the archive's name
    has in turn, with 4 s for each, and sends a request once more by itself when a connection
    it had kept open turns out to be dead: `HttpEngine.recover` and `RouteSelector` in its copy
    of OkHttp. So one try can take longer than 4 s to fail there.) On one phone only, that is
    its network, or something on it that blocks the address.
  - "Arctic Shift refused the request": any other status. 400 means the archive no longer takes
    the request the way `ArcticShift.once` builds it, and its answer says what it objects to.
    403 means the archive or Cloudflare turns the patch's client away. 404 means the address
    is gone.
  - "Arctic Shift sent a bad answer": status 200 without a list under `data`, or more than
    4 MB even for 25 things.
  - "Arctic Shift asked for a break": status 429 with more than 30 s to wait.
  - "Arctic Shift keeps failing": three searches in a row ended in one of the ways above, and
    the archive is not asked for the time the message names.
  - "Arctic Shift has not answered yet. A message follows." is no failure: see "What it holds
    itself to".

  The archive's interface is described at
  `https://github.com/ArthurHeitmann/arctic_shift/blob/master/api/README.md`. Reddit has announced
  the end of its public data interface for March 2027, which is what the archive is fed from.

What was found in the versions the official patches listed in December 2026 (v2.5.0). The patch
applied to each of them:

| Reddit | Keeper of settings | Reading code | Names | Ids of the questions by id |
|---|---|---|---|---|
| 2026.10.0 | `b.j()` | not recognised for `ImageCell` | no `LiveCommentsByIds` | not the app's |
| 2026.24.0 | `b.i()` | recognised | no `LiveCommentsByIds` | not the app's |
| 2026.37.0 | `c.j()` | recognised | all | not the app's |
| 2026.40.0 | `c.j()` | recognised | all | the app's |
| 2026.49.0 | `c.k()` | recognised | all | not the app's |

2026.47.0 and 2026.48.0 could not be downloaded and were not tried. Neither was 2024.02.0, which
one official patch lists besides (Spoof signature). On 2026.49.0 the combined run with the
official patches was done as well (84 applied, none failed).

### Trying the app's own reading code

The strongest check short of a phone, and the way the row formats were worked out in the first
place. The extension's tests write the pages the patch produces to
`extensions/archive/build/archive-samples/` (`android/` written with Android's JSON code, `jvm/`
with the build's). The app's code that reads them can be run on a computer:

1. Convert the app's dex files to jars (dex2jar) and put them on a class path together with an
   `android.jar` and a JSON library. The jars needed repairs before a Java machine would load
   them: R8 lets a caller invoke a superclass constructor on an instance of a subclass, and dex2jar
   then writes `new Superclass`. Leave bytecode verification on.
2. Find the class that has the question's name as a text (`SubmittedPostsFeedSdui`,
   `SubmittedComments`). It is the app's object for that question. Its method without parameters
   that returns the adapter type gives the reader for the whole answer.
3. Hand that reader the `data` object of a sample page through the app's own JSON reader. A page
   the app would refuse throws, and the message names the field.

### Never seen

Written down so that a report from a phone can be placed. None of this could be checked when the
patch was written: there was no phone, and no request to Reddit was made. Version 2.1.0 has since
been used on one phone, by the owner: the patched app starts and runs, the patch's messages are
shown, and one profile was filled from the archive. That was not held against the points below
one by one, so they all stand.

- What Reddit answers for the Posts tab of a profile that hides its posts: a list with only the
  line "likes to keep their posts hidden", an empty list, or no feed at all (`"profileFeed": null`).
  The extension handles all three.
- What Reddit answers when asked by id for a post or comment that is removed, deleted, or kept off
  a profile, and whether it accepts the two questions in the form the extension sends them. The
  notes are built from the fields the app's own code reads for those questions.
- How the app's screen behaves with a page that holds only the "no posts" line and the mark that
  more pages follow. From the app's code this is expected to work.
- Whether rows without a full post behind them (removed, deleted) behave well when tapped.
- A question to Reddit as a copy of the app's call, through the app's real network code down to
  Cronet. The tests run it through a real OkHttp client and a stand-in for Reddit.
- Android handing the app's accounts to the extension. The tests use the simulated Android.
- What Reddit answers about a post it keeps from an account, and to whom it does that. The app's
  question asks for an `UnavailablePost` with a reason, and the app throws away a whole answer
  that holds one. That is all that is known.
- Whether Reddit marks the posts of a community for adults as mature one by one. The patch does
  not depend on it: it takes the community's own `isNsfw` as a yes, and for a post on somebody's
  profile that profile's.
- What Reddit puts where it has no post to return: nothing in its place, or no place at all. Both
  are read as "gone", with one exception: an answer that holds the first ten or more of the posts
  asked about and none of the later ones, in fewer places than posts were asked about, looks cut
  short, and nothing is concluded about the posts it lacks. And what it returns for a post that
  was deleted from somebody's profile: by the text of the app's question that is the name of the
  kind, `DeletedProfilePost`, without the post's id, because the question asks for the id only
  of the kinds it names.
- A kind of answer about a post that no version of the app knows. With an id it is read as no
  answer about that post. Without one it is read as no answer about every post that the same
  answer does not name (35 posts are asked about at a time).
- An answer that says something about a post twice, or about a post that was not asked about.
  Nothing in the app's code says that Reddit does either. Both are read as no answer about the
  posts that the same answer does not name, and two different things about one post as no
  answer about that post.
- The app's keeper of settings reporting to the extension on a phone, and answering. The changed
  constructor and the method were run on a computer's Java machine, taken from the patched app
  (converted with dex2jar, bytecode verification on): patched with this bundle alone, and with
  the official patches as well. The keeper reports, the account's switch and the one for
  anonymous browsing are followed, and where the official "Permanently disable NSFW content" has
  added its call to the method, what that call returns is what comes back. The official patch's
  own class was a stand-in there: its real one needs a phone.
- Whether the app's switch for mature content can be on for somebody Reddit keeps mature content
  from (somebody under age, or whose age Reddit has not checked where it has to). Rule 9 does not
  rest on the answer: nothing mature is added without Reddit's word about the post.
- How the archive answers a phone. What is written above about how often it is too busy was
  measured from one computer in a data centre, on one day.
- Whether the app's screen waits as long as a page can take. A page with nothing of Reddit's on
  it waits up to 15 s for the archive, and the further tries of an empty page come on top (they
  did in 2.1.0 as well). No limit was found in the network code of 2026.40.0 that would end the
  call earlier: the client that asks Reddit's questions sets no time for a whole call. What the
  screens above it do was not read.
- A message on a phone. The tests lay each one out with the simulated Android's letters in the
  space that Android's own layout leaves (see "What it holds itself to"). Whether a phone's
  maker changed that layout was not looked at.
- What Android says about the app's process when the app is in a split screen or in a small
  floating window. On that depends whether a message is shown there.

## Thread archive

The second patch built on the extension of Profile archive. Everything under "Profile archive"
about the interceptor, the keeper of settings, the archive client and the rules holds here too.
What is its own:

- **One extension, a switch per patch.** `core/Features.java` has one method per patch that says whether
  its part is on (`profilePatch()`, `threadPatch()`, `communityPatch()`), built to say no. Each patch, as the last
  thing it does, puts `const/4 v0, 1; return v0` in front of its method (`ProfileArchivePatch.kt`,
  `archivePatch()`). The interceptor asks before it hands a request to a part, so a part nobody
  chose does nothing and loads none of its classes. Each patch does all the shared changes itself
  and leaves alone what is there already, so either can be chosen alone, both together, and an
  app can be patched again. The extension is built without a shrinker, which is what keeps the
  two methods apart from their callers. `ProfileArchivePatchTest` checks the switches on the
  bundle as it is released, and the real-app test on the real app.
- **The requests.** `PostComments` (the comments of a post, and each further part of them) and
  `GetCommentByIdWithChildren` (one comment and what answers it). `net/PostPage.java` lets Reddit
  answer first, reads the answer with `gql/Forest.java`, asks the archive by id
  (`shift/Records.java`, at most 300 ids in one question) and waits up to 3 s for it. A question
  that takes longer is not given up: its answer is remembered for the next load. Whatever goes
  wrong, the app gets Reddit's answer as it was sent.
- **Which comment a gap is.** Reddit sends a gone comment that has answers as a `DeletedComment`
  without its id. The entry that answers it, the next one a step deeper, names what it answers
  (`parentId`), and that is the gap's id. A gap without such an entry stays as it is, and so does
  one whose id another entry already goes by.
- **What is written.** A gap becomes a whole `Comment`. It is written as not removed
  (`isRemoved: false`, no `removedByCategory`), because the app replaces the text of a comment that
  is marked as removed, whatever text came with it (`afa.a` in 2026.40.0); what became of it
  stands in front of the text instead. It is written with `isArchived: true`, which is how Reddit
  marks a comment too old to vote on or answer: the app then offers neither (`nq9.e` and
  `e0.java:343` in 2026.40.0). The app draws a comment from `content.richtext`, a JSON text
  inside the JSON, so the archive's markdown is turned into that form (`gql/RichText.java`).
  Everything else in Reddit's answer is handed on character for character (`gql/Splice.java`).
- **The text of a post that is gone.** The page of a post asks `PostsByIds` with one id (with more
  than one it is somebody else's question, and Profile archive's own questions go another way).
  `gql/PostText.java` takes the answer only if it is one post of a kind with a `content`, without
  text (none, or one of Reddit's placeholders), and either marked with `removedByCategory` or
  carrying a placeholder. It then replaces the value of `content` and nothing else: `markdown`,
  `richtext` (a JSON text inside the JSON, as for comments), `html`, `preview`, and
  `richtextMedia` as Reddit sent it. The post keeps `removedByCategory`, so the app's own notice
  that it was removed stays: in 2026.40.0 that notice is a section of its own (`td40`) and does
  not replace the text, which the mapper takes from `content` whatever the category
  (`GqlPostToLinkDomainModelMapper`). `PostsByIds` is not in the patch's list of requests the app
  must still make: without it the comments still work.
- **The author of a post.** `PostText` also reads `authorInfo` of that answer. `DeletedRedditor`
  on a post that has its text: the account is deleted, the archive is asked for the post, and
  `Forest.name` writes a `Redditor` with the archive's name and "deleted account" into
  `authorFlair`, the way it does for a comment. `UnavailableRedditor`: Reddit names the account
  itself, `Forest.mark` adds "suspended account", and the archive is not asked
  (`PostText.asks()`). Where the text is gone the author is left alone and the name stays in
  front of the text ("Posted by u/name"): Reddit shows no author for a post its author deleted,
  so `DeletedRedditor` says nothing about the account there. Which of the two forms Reddit's
  servers use for a post by a deleted account is not seen; the app's parser read both written
  answers (`thread-post-nameless.json`, `thread-post-suspended.json`) on 2026-12-19.
- **The earlier text of an edited post.** The same answer to `PostsByIds`, where the post has its
  text and an `editedAt`: `PostText` then reads it as `edited` and the archive is asked for the
  post by id. Its text is put below Reddit's in `content.richtext` (a line, a note in italics,
  the text), by the rule for an edited comment: only if the archive first looked
  (`retrieved_on`) before `editedAt`, and only if the words differ. `markdown`, `html` and
  `preview` stay Reddit's. Nothing is missing from such a post, so nothing is said when the
  archive is late, gives no answer or has no earlier text. The cost: every edited post that is
  opened is one question to the archive, and waits up to 3 s for it. The app's parser read such
  an answer (`thread-post-edited.json`) on 2026-12-19; on a phone it is not seen yet.
- **When the archive has nothing.** Comments are gone, the archive answered, and none of them
  is in it; or a post's text is gone and the archive has no text for it. `PostPage` then shows
  `Messages.nothingThere`, so that an empty place is not taken for a patch that does nothing. For
  the reason it asks `ArcticShift.behind()`: the age of the archive's newest comment
  (`/api/comments/search?limit=1&sort=desc&fields=created_utc`), asked on a thread of its own so
  that no page waits for it, at most every ten minutes, and only after such a page. An hour or
  more is said in the message.
  Why this exists: on 2026-12-19 the owner reported from a phone that comment sections were not
  filled, with a screenshot of r/news: two comments 5 and 6 hours old, author "[deleted]", text
  "Comment deleted by user". On that day the archive's own status service
  (`status.arctic-shift.photon-reddit.com/api`) reported its archiver as failed since 2026-12-18
  09:47 UTC, and the newest post and comment its API returned were from 2026-12-17 18:11 UTC, so
  it had nothing from the last 33 hours. When healthy it is minutes behind: its status page
  counts more than three minutes as late. Whether the patch fills such comments on a phone once
  the archive has them is still not seen.
  The screenshot is also the first sight of how Reddit sends a deleted comment: it keeps its
  place in the list, without author, and the app writes "Comment deleted by user", which is its
  text for `removedByCategory` `DELETED` on a comment without author (`afa.a`, `hn90.a`). That is
  the form `Forest` reads as `textless`, not the gap.
- **Not filled: `DeletedSubredditPost` and `DeletedProfilePost`.** The app asks for those only
  where it sets `includeDeletedPosts`, they carry no author and no content, and the app builds
  the post for them itself with its own "[Deleted]" (`mapDeletedPost`). Filling one means writing
  a whole `SubredditPost` in its place, some 25 fields the app insists on, with the archive's word
  for all of them. Not done, and in 2026.40.0 there is nothing to fill: the app never sets
  `includeDeletedPosts`. `PostsByIds` is built in two places (`data/remote/h.java` and
  `data/remote/g.java`); one passes the value of a parameter whose only caller
  (`RedditLinkRepository`, `getRemoteLinks`) passes false, the other leaves it out, and
  `HomeFeedPostsByIds` passes false. Without it the app asks for no field of such a post, so at
  most the bare `__typename` comes back, which the app cannot show at all ("Either
  postContentFragment or deletedPostFragment must be present"). A deleted post that the app
  shows with "[deleted]" where its text was is therefore the other form, a `SubredditPost`
  without text, which is filled. Checked by reading the decompiled app on 2026-12-19; look again
  when the app's version moves.
- **Guards.** `RowCheck.kt` checks the `thread` lines of `gql/Written.java` against the app while
  patching: the reading code of a comment, of its text, of its author (read in two goes) and of
  the author's flair, and of a post's content. `ForestTest` and `PostTextTest` hold those lines
  against what is really written.
- **Trying the app's own code.** As under "Trying the app's own reading code": `run.sh
  PostComments <file>` reads an answer with the app's parser. For this patch the app's mapper was
  run as well (the class `GqlCommentToCommentDomainModelMapper`), which showed what the app makes
  of each kind of entry: a filled gap arrives as a comment with its text, author and
  `archived=true`; an author written with an empty id is taken (a JSON null there becomes the
  word "null"). For a post, `PostPageTest` saves a filled answer (`thread-post-text.json`), which
  the app's parser read on 2026-12-19; the app's mapper for posts was read, not run.

Never seen, on top of the list above: what Reddit's servers send on the page of a removed or
deleted post to somebody who is neither its author nor a moderator (a post with a placeholder or
without text, which is filled, or a `Deleted...` note, which is not), and how the filled text
looks under the app's notice; what Reddit's servers send for a removed comment to somebody
who is neither its author nor a moderator (a gap, or a comment marked as removed with a
placeholder for its text: both are handled); whether every further part of the comments comes
without a word about the post (the mark for mature content is remembered per post for that
case); how the row for the author's flair looks with the patch's words in it; and whether a
comment written as archived looks different on screen from one that is not, beyond the missing
buttons.

**Comments that are gone and that nobody answered** (`net/Unlisted.java`). Reddit sends nothing
for those, so there is no id to ask the archive about. What is done instead, and why:

- **Never waited for.** `PostPage.merge` hands the app Reddit's answer at once. `Unlisted.look`
  takes note of what the answer lists and starts a job on `Profile.Pool` unless one is running for
  the post. What a job finds is kept per post for ten minutes (30 posts), a message says so, and
  `Forest.write(things, leaves, first)` puts it into the next answer for that post.
- **The archive is asked once per post**: `Records.under`, `/api/comments/search?link_id=…&limit=auto&sort=desc`,
  which hands out its newest 100 to 1000 comments (measured 2026-12-19: 100 results in 1.6 to
  1.8 s; one first try answered 422 and the repeat 200). Trouble there is not said and not kept:
  the next comments that are loaded ask again, within what `ArcticShift` allows.
- **Reddit decides what is gone.** A comment that is not in Reddit's list may just not be loaded.
  So Reddit is asked by id, with the same question as for a profile's comments
  (`LiveCommentsByIds`, through `Profile.askReddit`: a copy of the app's call, on a thread that
  carries the request to send; `PostPage.load` begins with `Profile.ours()` for that reason). A
  comment becomes a `Forest.Leaf` only if Reddit returns it as gone (`Fate.unlisted`), or leaves
  it out of an answer that is all there (`LookupAnswer.open`). One Reddit shows, or of a kind not
  known here, is left alone.
- **Which ones Reddit is asked about** (`Forest.missing`): first the ones that would have to be
  listed if Reddit showed them, because everything is listed under what they answered
  (`Forest.complete`: no line for more answers under it, and Reddit counts no more answers than
  are there; the post itself only at the start of its comments, with no further part to come).
  Then the ones whose parent is listed but may have more answers than are loaded. Oldest first,
  35 a question, two questions a load, 210 per post while it is kept. Nothing is asked twice.
- **Where they go** (`Forest.add`): behind the last entry under what they answered, in front of a
  line for more answers if there is one, with what of ours answers them right behind them. What
  answered the post goes in only at the start of its comments. Two groups can end at the same
  place, and then the deeper one is written first. The parent's `childCount` is left as Reddit
  sent it.
- **The switch** is `UNLISTED`. Off, `PostPage` does not read the request and nobody is asked.
  On, the archive learns of every post whose comments are opened, which the description says.

Not seen: what Reddit answers by id about a comment by somebody who blocked the person asking, or
whom that person blocked. If it leaves such a comment out, it is taken for gone and shown, which
it should not be. For a profile the same question has the same gap.

## Subreddit archive

The third patch on the same extension. Everything under "Profile archive" about the interceptor,
the keeper of settings, the archive client and the rules holds here too; its switch is
`communityPatch()` in `core/Features.java`, handled like the other two. What is its own:

- **The request.** `SubredditFeedSdui`, the list of posts of a community. `gql/Community.java`
  takes it only where the variable `sort` is `NEW`, `time` is not set and
  `feedContextInput.feedFilters` is absent or empty; everything else goes to Reddit untouched.
  The answer is `data.subredditV3.elements` with `edges` and `pageInfo.endCursor`. There is no
  `hasNextPage`: the app goes on for as long as there is a cursor (`ListPage.read(..., true)`).
  The rows are the same `FeedElementEdgeFragment` the profile's list of posts has, so
  `gql/Posts.java` writes them; the one difference is `detailsString`, which in a community's
  list is the author ("u/name"). The app compares it with `authorName` to decide between a row
  of a person and a row that names a community (`qvu.w()` in 2026.40.0).
- **The sign at the top of a profile.** Profile archive also takes `UserProfileDetails`
  (`net/ProfileHead.java`, `gql/ProfileHeader.java`): where `isProfileContentFiltered` is true
  it writes the sign behind `profileInfo.title`, or behind the user name where the title is
  blank, because the header shows the title and falls back to the name
  (`ProfileHeaderUiModelMapper` in 2026.40.0). Not for the person's own profile (`Own.is`), since
  the page on which a profile is edited may be filled from the same answer and a sign in the
  title could be saved to Reddit. The request is not in the patch's list of requests the app
  must still make: without it the lists still work. The app's parser read a marked answer
  (`profile-header-marked.json`) on 2026-12-19; on a phone it is not seen. Not done: a sign next
  to names elsewhere (comments, rows), which would mean asking Reddit about every author on a
  page.
- **The sign in a post's row.** `Fate.mark` is one emoji for what the note says. `Posts.java`
  writes it as `mediaDomain` of the `MetadataCell`, and the post's own address on Reddit
  (`Posts.place`, taken only from a path the archive stores) as `mediaPath`. Why there: the row's
  top line is drawn by the design system's credit bar (`qc6.X` in 2026.40.0), which takes its
  signs from `statusIndicators` and knows four of them (REMOVED, LOCKED, PINNED, REPORTED; the
  app's mapper `zuu` drops every other word). Nothing of the patch's own fits in there without
  changing the app's drawing code. The one free text in that line is the "domain"
  (`CreditBarDomain(displayName, destination)`), shown after the time when `mediaDomain` is not
  blank. A tap on it sends `OnClickPostLink` with `mediaPath`, the way a link post's site does,
  which is why the path is the post's own and never empty. Checked: the app's parser reads the
  rows (`posts-mixed-first-page.json`, `community-new.json`, 2026-12-19). Never seen: the line
  on a phone, and what the tap does for a post Reddit no longer returns.
- **It is the profile's page loader.** `net/Profile.java` runs it with a `Feed` that says
  `community()`: the archive is asked with `subreddit=` (`ArcticShift.community`), the waits are
  `communityNs` (3 s) for the first page and every later one, and the viewer's own name plays no
  part. `merge/Merger.java` and `merge/Cursor.java` are used unchanged.
- **Only what is gone is added.** The archive lists every post of the community, most of which
  Reddit lists too or leaves out for reasons of its own (a filter, a delay). `Feed.unwanted()`
  drops a post from the archive unless Reddit answered about it by id and `Fate` reads that answer
  as removed or deleted. No answer means no row.
- **Names.** `ArcticShift.isCommunityName`: 2 to 30 letters, digits and underscores, not starting
  with `u_` (a profile's own community is not a subreddit here).

- **The entry "Removed" of the sort menu** (`core/SortMenu.java`, `SortMenuHook.kt`). The app
  knows a fixed set of orders (`SortType`) and stops on one it does not know: the bar above the
  list has a `when` over them without a branch for anything else, and the menu looks every order
  up in a map. So the entry is no new order. It is a second entry for "New" with the label
  "Removed", made by the extension from the app's own entry for "New" when the menu is built, and
  the app goes on to load the list sorted by New. The patch adds two calls, each at the very start
  of a constructor: the menu's (in 2026.40.0 `thf0`, found as the one class with a constructor
  that takes a `Context`, an `ArrayList` and two entries) hands its list of entries to
  `SortMenu.opened`, and a choice's (`kwf0`, found by the words `SortSelection(sortOption=`) hands
  the chosen entry to `SortMenu.chosen`. An entry (`jwf0`) is found by the words
  `SortOption(iconAttrResId=`, and the extension makes one by its constructor
  `(Integer, int, Object, ?, Integer)`. The label is the app's own text `credit_bar_moderation_removed`
  (or two others that say "Removed"), looked up by name under the package the app's resources
  were built with, which stays the same when another patch renames the app. The picture is the
  theme attribute `rdt_icon_history_sort_hidden`, taken only if the screen's theme has a picture
  for it, because the menu stops the app on an attribute without one.
  What was chosen is kept for 20 s and used by the first page of a community's list that is asked
  for next (`SortMenu.firstPage`). The list is then known by the community's name and the
  `navigationSessionId` of the request, and stays "Removed" for as long as first pages with that
  pair are asked for. `Community(true)` reads such a page without Reddit's own posts and as the
  end of Reddit's list, which makes the rest the page loader's ordinary work after the end of a
  list: the archive alone, a hundred posts at a time, each asked of Reddit by id. Reddit is still
  asked for the first page, so that a community this person may not read stays closed.
  Only the menu that opens from the sort bar is changed. The app has a second one, the sheet
  "Feed options" (`SubredditFeedOptionsBottomSheetScreen`), whose entries are view ids handled in
  an if-chain; nothing is added there. If the menu is not found, or its constructor catches or
  has no registers to spare, the patch logs a warning and applies without the entry: both calls
  are added or neither.

Checked on 2026-12-19: the archive answered `/api/posts/search?subreddit=AskReddit&sort=desc&limit=100`
in 1.3 s with 100 posts of that community from 32 minutes, 17 of them with a
`removed_by_category`. `CommunityTest` saves a merged page (`community-new.json`), which the
app's parser read (`SubredditFeedSdui`, jvm variant).

Never seen: any answer of Reddit's servers to `SubredditFeedSdui`; whether `detailsString` of a
real row is the author as the app's code suggests; whether Reddit's own list ever contains a
removed post for somebody who is not a moderator (it would then stand there twice only if its
id differed, which the merge rules out); how a busy community's page of 100 archive posts sits
against Reddit's page of 25; how the messages read in a list somebody scrolls quickly; the sort
menu with the entry in it on a screen; whether the app loads the list again when "Removed" is
chosen while "New" is in force (its code reloads on every choice, as far as it was read); what
`navigationSessionId` is in a real request and when it changes; and which of the two sort menus a
phone shows.

## Markdown preview

`patches/.../preview/` and `extensions/archive/.../editor/`. It shares the extension file, the
provider and the settings page with the archive patches and nothing else: no request is made, the
network hook is not added, and none of the archive's parts is switched on by it
(`Features.preview()`).

### How it works

Reddit's box for writing a comment is drawn by Jetpack Compose, in two forms that are both in the
app (2026.40.0): the newer one in `com.reddit.reply.moderncomposer`, the older one in
`com.reddit.reply.composer.composables`. Neither can be handed styled text from outside, and
Compose's classes have other names in every build (`ssi0`, `psi0`, `ci2` in 2026.40.0). The app's
editor for posts (`com.reddit.rpl.extras.richtext.editor`) is a different thing and is not used
for comments. So the preview works one step below the box:

- **Where a text is made ready** (`EditorHook.kt`, `textLayouts`). Compose turns every text it
  draws into a `CharSequence` for Android in the constructor of one class (in its sources
  `AndroidParagraphIntrinsics`), stores it in a field and has it measured. The patch replaces the
  storing instruction by a call to `Preview.styled(CharSequence)`, followed by the instruction
  that takes the result and the storing instruction again, so that what is stored and measured
  is what came back. The class is found by its form: a constructor
  `(String, L, List, List, L, L)` that stores exactly one `CharSequence` in a field of its own
  class and afterwards makes a call whose first parameter is a `CharSequence` and which also
  takes a `TextPaint`. There has to be **exactly one** such constructor in the app.
- **Where the editor says which text is its own** (`editorPlaces`). In classes under
  `com/reddit/reply/` only: at the start of every static method that returns nothing, has exactly
  one parameter of Compose's value of a text field and hands it on to a static method outside
  `com/reddit/` (the field itself), a call to `Preview.value(Object)`; and behind every call
  there that returns Compose's state of a text field, a call to `Preview.state(Object)`. The two
  classes are found by the one class each that holds the text `TextFieldValue(text='` and
  `TextFieldState(selection=` (the beginnings of what they say of themselves in `toString`).
- **In the app** (`editor/Preview.java`), `styled` is called for every paragraph of text on every
  screen. It hands the text back untouched unless an editor was seen, the switch is on, and the
  text is letter for letter what that editor holds, which is read from the `toString()` of the
  value or the state it was told about (the value is read once, the state each time, since its
  text changes; the state is held weakly). Then `editor/Markdown.java` finds the signs and what
  they stand around, and Android spans are put on a copy (or on the text itself if Compose
  already made it one that takes spans). Not a letter is changed, so the positions Compose
  counts in stay right.

`Markdown.java` is plain Java with no Android in it. It follows CommonMark for emphasis (which
rows of `*` and `_` may open or close, the rule of three), code, headings with `#`, quotes and
escapes, and adds `~~`, `>!…!<`, `^`, and `r/…`, `u/…` and web addresses as links. It leaves out
what the README lists. Whatever it is given, it never throws and every piece it reports lies
inside the text (`MarkdownTest`, the last test tries 20,000 made-up texts).

### What it holds itself to

- Nothing here may break the drawing of text. `styled`, `value` and `state` catch everything and
  hand back what they were given; `styled` returns the very same object for every text that is
  not the editor's.
- The patch looks for all its places before it changes anything, and refuses an app in which
  there is not exactly one place of the first kind or none of the second. An app that is refused
  comes out as it went in.
- It adds no request and reads nothing but the text of the comment box.
- The text an editor was last told about stays known after the box is closed. A text somewhere
  else that is letter for letter the same and has markdown signs in it would be drawn styled.
  That was judged harmless next to the alternative of guessing when a box is closed.

### When it fails

- **"makes its text ready to be drawn differently … Places that fit: N"** while patching: Compose
  was changed (the constructor's parameters, or how it stores and measures). Read
  `AndroidParagraphIntrinsics` in the Compose version the app has, find the class in the app
  (it holds the field that `AndroidParagraph` reads its text from) and adjust `textLayouts`.
  With N above 1 the message names the classes.
- **"The editor for comments … is not built the way this patch was written for"**: the app's code
  for comments moved out of `com/reddit/reply/`, or no longer uses Compose's value or state, or
  Compose changed what those say of themselves. Search the app for `TextFieldValue(text='`.
- **Patched fine, nothing is drawn differently:** `Preview.value`/`state` are not reached, or the
  text they report is not the text that is laid out (a visual transformation that changes
  letters), or `toString` changed its form. `OnAndroidPreviewTest` shows the two forms that are
  understood.
- **Text drawn wrong anywhere else in the app:** switch "Markdown while writing a comment" off
  first. If that cures it, `styled` took a text for the editor's.

Checked: `MarkdownTest`, `OnAndroidPreviewTest` (the spans, on a simulated Android, with
stand-ins that say what Compose's classes say), `MarkdownPreviewPatchTest` (a stand-in app with
the three places among things that look like them), `ProfileArchiveRealAppTest` (the real app:
exactly one place of the first kind, and both forms of the editor), and
`scripts/compat-check.sh` (`dex-diff.py --preview`, after patching with both bundles).

Never seen: any of it on a phone. Whether Compose's text field draws spans that were put on its
text at that place the way a plain Android text view would (bold, size, colour and background
are drawn by Android's own layout, which is what Compose uses there, but nobody looked); whether
the cursor, the selection handles and the magnifier sit right on lines with a larger heading or
a quote's bar; how it behaves with an input method that underlines the word being composed; what
it costs while typing a long comment on a slow phone. The syntax was not compared with what
Reddit's servers make of the same text: Reddit's formatting page refuses automated readers.

## The switches in Morphe's settings

`core/Switches.java` holds what somebody switched off: one bit per switch, read once from a
SharedPreferences file of its own (`variablenine_archive`), everything on where nothing was
switched or nothing can be read. Each feature asks it where it starts:

| Switch | Asked in |
| --- | --- |
| `PROFILE`, `COMMUNITY_NEW`, `COMMUNITY_REMOVED` | `Profile.Plan.of`, for the first page of a list only. A list that was started goes on as it was started: its cursors are ours or Reddit's, and the other side would not understand them. |
| `PROFILE_MARK` | `ArchiveInterceptor` |
| `COMMENTS`, `EDITS`, `NAMES` | `Forest.limit`, right after reading: what is off is not looked for, so not asked about, and nothing is said about it. With all of a page's switches off, `ArchiveInterceptor` does not read the answer at all. |
| `UNLISTED` | `PostPage.merge`: off, the request is not read, nothing is noted and nobody is asked |
| `POST_TEXT`, `EDITS`, `NAMES` | `PostText.read`, the same way |
| `COMMUNITY_REMOVED` | `SortMenu.opened` as well: no entry |
| `ROW_SIGNS` | `Posts`, where `mediaDomain` is written |
| `MESSAGES` | `Notice.show` |
| `PREVIEW` | `Preview.styled`, for every text, after the cheap checks |

`Features` still says which patches were applied. A switch never turns on what was not patched in.

**The screen.** The settings screen is the official Morphe patches', a `PreferenceFragment` of
their extension (`app.morphe.extension.reddit.settings.preference.RedditPreferenceFragment`,
read in their v2.6.0). Its entries are written out in its `initialize()`: there is no list a
bundle could add itself to, and their settings are objects of their own `Setting` class, saved in
their own file. So:

- `SettingsHook.kt` adds one call to that `initialize()`: `SettingsScreen.add(Object)`, with the
  fragment. It stands in place of the call `isModernStyle()`, which follows again right after
  it: that is where their screen has all its entries and is about to give every page its top bar
  (`addSubPageToolbars`) and to mark what is new, so the page added here gets both. Where no such
  call is found, ours stands at every `return-void`. The fragment is handed over from the
  register it arrived in, with a range call so that the register may lie anywhere; a method that
  writes to that register anywhere is left alone.
- It is done in the patch's `finalize` block. Patches of all bundles run in the order of their
  names, so "Profile archive" runs before most official patches, and their extension, with that
  class in it, is merged only when the first of them runs. Finalize blocks run after every
  patch.
- Nothing depends on it. No screen (`NO_SCREEN`, logged as information) or a screen that is not
  as described (`UNKNOWN`, logged as a warning): the patch is applied without switches and
  everything is on. A renamed class in a later official release looks like no screen.
- `SettingsScreen` uses Android's preference classes only and calls nothing of theirs. Their
  screen has two forms. With pages (a root made of `PreferenceScreen`s, Reddit 2026.30.0 and
  later), ours is one more page, "Archive", with a heading for each applied patch ("Archive and
  preview" with the Markdown preview among them, "Markdown preview" with that patch alone); the
  page is made with a themed context because it opens as a window of its own. As one long list (headings
  only), everything goes under one heading, since a heading cannot stand under another. Which
  form it is, is read off the root: whether one of its entries is a `PreferenceScreen`.
- The rows are plain `SwitchPreference`s, not persistent, with keys that start with
  `variablenine_archive_`. Their fragment's code was read for what it does with rows it does not
  know: `updatePreferenceScreen` looks up a `Setting` by key and skips a row that has none; its
  listener hears only changes of their own file; search indexes any `SwitchPreference`; the row
  styling works on views. The marks for new settings store the keys they see, ours included, in
  their file. That is the one thing of ours that ends up there.
- Their export, import and reset go over their `Setting`s and do not know ours.

**A new switch** is an entry in `Switches.Switch` (the key is what it is saved under: never
change one, and no more than 32 fit), a row in `SettingsScreen.fill`, the question where the
feature starts, a line in the tables here and in the README, and a test that with it off nothing
is asked and nothing changed. `OnAndroidSettingsScreenTest` fails for a switch without a row.

Checked: the unit tests (`OnAndroidSettingsScreenTest` on a stand-in fragment in both forms, and
the tests named "switched off" next to each feature), the patch tests on a stand-in class, and
`scripts/compat-check.sh`, which looks for the call in the real fragment after patching the real
app with both bundles. Never seen: the rows on a phone, in either form; whether the page's
window looks like the official ones; a tap on a row as that screen delivers it.

## Local building

No token is needed: the Morphe Gradle plugin comes from the Gradle Plugin Portal and the patcher
from Maven Central (until patcher 2.8.2 both came from GitHub Packages, which refuses anonymous
downloads). The settings script looks in the local Maven repository first, so a version of the
build tools that is not published yet can be built from source and published there with
`./gradlew publishToMavenLocal`. The extension tests download the simulated Android runtime from
Maven Central; where that is rate limited, pass `-Parchive.robolectricRepo=<mirror URL>`.

## Things only the owner can do

- **Signing releases.** Run `./gradlew generateSigningKey`, commit `morphe-signing.pub`, and store
  the content of `morphe-signing.key` as the repository secret `MORPHE_SIGNING_KEY`. Both or
  neither (rule 6). Unsigned releases work fine.
- **Changing the model or the schedule of the scheduled task**, at claude.ai/code/routines.
