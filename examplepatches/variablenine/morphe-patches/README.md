# variablenine Patches

Add-on patches for [Morphe](https://morphe.software):

- **[Duet reminders](#duet-reminders)**, for YouTube and Reddit: your Claude Duet reminders inside
  the app, in a small tab at the edge of the screen that stays until you mark the reminder done.
- **[Profile archive](#profile-archive)**, for Reddit, off unless you switch it on: a person's
  profile filled with their posts and comments from the Arctic Shift archive, including what the
  profile hides and what was removed or deleted, each marked with what happened to it.

They are made to be used **together with the official Morphe patches**, not instead of them. This
bundle contains nothing else.

## Duet reminders

<p>
  <img src="docs/images/cue.png" alt="A reminder shown as a pill at the screen edge" width="220">
  <img src="docs/images/card.png" alt="The reminder card with Done, On it, Later and Drop it" width="220">
  <img src="docs/images/setup.png" alt="The setup guide" width="220">
</p>

### What it does

- Anything Claude Duet sends to your phone is kept as a reminder inside the app. Swiping the
  notification away no longer makes it disappear.
- A small still tab sits at the screen edge while something is waiting. When nothing is waiting,
  there is no tab.
- Now and then (when you open the app, when a reminder arrives, and every 15 minutes or so) the tab
  extends for a few seconds to show the top reminder and how long it has been waiting. Then it
  goes back to being a tab. It never blocks the screen and it hides during fullscreen video.
- Tap the tab for the card: **Done**, **On it** (it checks back in 20 minutes), **Later**
  (30 minutes, 2 hours, 12 hours) or **Drop it**. Done and Drop it can be undone for a few seconds.
- A reminder finished in YouTube is finished in Reddit too.
- **Quiet for 1 hour** is always one tap away, and everything about how often the tab speaks up is
  adjustable under Settings in the card.
- Everything about your reminders stays on your phone. Nothing is sent anywhere, and notifications
  from apps other than Claude Duet and Claude are never read.

## Install

1. Add this source to Morphe Manager:

   <a href="https://morphe.software/add-source?github=variablenine/morphe-patches">
     <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
   </a>

   or add the repository address by hand: `https://github.com/variablenine/morphe-patches`

   Keep the official Morphe source as well.
2. Switch Morphe Manager to **Expert mode** (in its settings). The simple mode patches from one
   source at a time, and you want two.
3. Patch YouTube. Leave the official patches as they are, open the **variablenine Patches** tab and
   make sure **Duet reminders** is on. Morphe will mention that several sources are selected. That
   is what you want.
4. Do the same for Reddit. **Profile archive** is in the same tab and is off. Switch it on there
   if you want it, after reading [what it sends where](#what-it-sends-where).
5. Install both.

Root "mount" installs are not supported, because the patches add components to the app, which a
mount install cannot do.

### First start of Duet reminders

Open one of the patched apps. A tab with a plus appears at the right edge. Tap it and follow the
three steps. Android needs them because it treats every app that was installed from a file as
"restricted" and greys out the notification access switch until you lift that for the app:

1. Open notification access and tap the switch for the app. Android says it is restricted. That
   is expected, and it is what makes the next step available.
2. Open the app's info page, tap the three dots at the top right, then **Allow restricted
   settings**.
3. Go back to notification access and switch it on.

The card has a button for each of those screens. **You only need to do this in one app.** The
other one picks the reminders up from it.

To see what a reminder looks like right away: tap the tab, then Settings, then **Sample reminder**.

### Good to know about Duet reminders

- The tab can be dragged up and down, and to the other edge of the screen.
- Reminders older than 36 hours stop asking for attention and move to "Older" under "Show all" in
  the card. The time can be changed, or set to never.
- Each Duet channel that sends you something gets its own switch under Settings, so a channel that
  only reports status can be turned off.
- The app that has notification access stays in memory in the background, the way every app with
  notification access does. If that bothers you, turn on "Listen only while this app is open". A
  notification that is swiped away while the app is closed is then missed.
- If reminders do not show up: check that notification access is still on (Settings in the card
  shows it), and that Duet's notifications are switched on in Android.

## Profile archive

For Reddit only, and **not selected unless you switch it on** when you patch.

Reddit lets people hide the posts and comments on their profile, all of them or community by
community. Posts and comments also go away because a moderator, a filter or Reddit took them down,
or because their author deleted them. [Arctic Shift](https://github.com/ArthurHeitmann/arctic_shift)
is a public archive that keeps a copy of what was public on Reddit. This patch puts those copies
back where they would have been:

- On a profile's **Posts** and **Comments** tabs, sorted by **New**, what the archive has is merged
  in among what Reddit lists, in order of time. A profile that hides everything shows what the
  archive has of it.
- Every row that comes from the archive starts with a note in square brackets that says what is
  known about it.

| The note | What it means |
|---|---|
| `[Not shown on profile]` | Reddit still has it and shows it by its link. It is only missing from the profile, which mostly is the person's own doing: the profile hidden, one community hidden, or everything in communities for adults hidden. |
| `[Deleted by author]` | The person deleted it. |
| `[Removed by moderators]` | Taken down by a moderator of the community, or by a bot that has a moderator's rights. |
| `[Removed by moderators, probably automatically]` | A post that was taken down within a minute of being posted. |
| `[Filtered by AutoModerator]` | Held back by the community's AutoModerator. |
| `[Removed by Reddit's filters]` | Taken down by Reddit's own filters, such as the spam filter. |
| `[Removed by Reddit]` | Taken down by Reddit itself: safety, legal demands, copyright. |
| `[Removed by moderators or a filter]` | Taken down, and not by its author. Reddit does not always say by whom, least of all for a comment. |
| `[Removed]` | Taken down for a reason this version of the patch does not know. |
| `[Removed or deleted]` | Reddit was asked and did not return it, and nothing recorded why. Mostly that is something removed or deleted. It can also be something Reddit does not hand out to your account. |
| `[From the archive]` | Reddit said nothing about it just then (it did not answer the question, or not in time), and the archive saw nothing happen to it. |
| `..., then deleted by author` | Taken down first and deleted by its author afterwards. |
| `..., per the archive` | Reddit said nothing about it just then. This is what the archive saw when it last looked, which can be long ago. |
| `..., per the archive's first look` | Reddit said nothing about it just then, and the archive looked only once, when it took the thing in. It was taken down by then. That may have been undone since, so it may be up. |

Where the note comes from: for everything it adds, the patch asks Reddit what it says about that
post or comment today, and puts that together with what the archive saw when it looked. Reddit's
word of today counts for more. Where the two do not settle it, the note says less instead of
guessing, and where Reddit gave no answer in the three seconds a page waits for it, the note says
that it rests on the archive. **By whom** is never a name: Reddit does not publish which moderator
removed something. A note is also no full history: the archive looks at a thing once or twice, and
what happened in between (taken down and put back, say) was seen by nobody.

### What to expect

- Only the lists sorted by **New** are filled. Hot, Top and the other orders are orders only Reddit
  can make, and so is a list of posts narrowed down to a flair.
- A row shows the title and the beginning of the text. For a post or comment that Reddit says is
  still up, they are Reddit's of today. For everything else they are the archive's, as they were
  when the archive looked. Opening the row takes you to Reddit's own page, which shows what Reddit
  shows today. For something removed or deleted that is not the text, and the app has no place
  where the rest of the archived text could be read.
- **Mature content is added only where your app shows mature content.** The patch asks the app
  itself, the way the app's own screens do: that is the switch "Show mature content (I'm over 18)"
  in the app's settings, and while you browse anonymously, what the app keeps for that. Where it
  is off, nothing mature comes from the archive: no post that was marked as mature when the
  archive looked, is marked so on Reddit today, or is in a community or on a profile for adults,
  no comment under such a post, and nothing of which nobody says either way. Because it is the
  app that answers, a patch that changes its answer is followed too: with Morphe's "Permanently
  disable NSFW content" switched on, this patch adds nothing mature.
- **What Reddit does not show to your account is left out.** The patch asks Reddit about every
  post it would add, and for a comment about the post it is under. If Reddit answers that it
  does not show that post to your account (by law, or because of your age), the post is left
  out, and so are the comments under it. Nothing is put in their place, and nothing is said,
  unless that leaves a page with nothing from the archive at all: then a short message says
  that Reddit keeps some archived posts or comments from your account.
- **Without Reddit's answer, less is added, and a short message says so.** Reddit may not answer
  about a post within the three seconds a page waits, or answer in a way this version of the
  patch does not understand. And after three of these questions in a row have failed, the patch
  does not ask them for ten minutes. In all these cases, with mature content off, nothing from
  the archive is added for that post: only Reddit knows how it is marked today, and marks are
  often set after the archive looked. With mature content on, what the archive knows as not
  mature is added, and everything else waits for the answer: only Reddit knows whether it keeps
  a mature post from your account. So in that one case (mature content on, no answer) something
  can be added that Reddit keeps from your account for another reason than its being mature.
- Communities that have gone private, were banned or were put under quarantine since the archive
  looked get no treatment of their own. What the archive has from them is added by the rules
  above, like anything else that Reddit no longer returns.
- To decide what to show you, the patch goes by no more than this: the switch, and what Reddit
  answers about each post. It does not know your age or your country, and does not try to. That
  Reddit says so when it keeps a post from an account was read from the app's code and has not
  been seen happen (see [State of testing](#state-of-testing)).
- Posts marked as mature or as a spoiler are shown with their title and that mark, without text and
  without picture. A post of which it is not known whether it is mature is shown the same way,
  without the mark. Pictures are only ever loaded from Reddit's own servers.
- **Your own profile is left alone.** The archive is never asked about an account that is signed in
  to the app on your phone. Where the patch cannot tell whether a profile is yours, it does not
  ask either.
- The patch has no switch inside the app. To be rid of it, patch Reddit again without it.
- The archive is run by one person in their spare time and paid for by donations. It is not
  complete and not always there:
  - new comments and posts reach it some hours after they were made (about five hours for comments,
    measured in December 2026), and something deleted before that never gets there;
  - its maintainer puts comments at 90 to 95 % complete since a change at Reddit in October 2026;
  - since 8 December 2026 it takes in nothing new that is marked as mature, after another change
    at Reddit (the maintainer's words, with no promise of a way around it);
  - Reddit has announced the end of the public data interface that such archives are fed from, for
    March 2027. What is in the archive by then should stay. Whether anything new will come in after
    that, its maintainer does not know yet.

  The archive is also busy. Asked in December 2026, it turned about every second question away
  within a second ("Timeout. Maybe slow down a bit") and answered the same question a moment
  later. So the patch asks again when that happens, a little later each time and up to eight
  times. That takes half a minute or so when every try is turned away, and no try begins later
  than three quarters of a minute after the first. Version 2.1.0 asked once, and left the
  archive alone for a minute or more after two questions without an answer, which is why it so
  often showed "no answer from Arctic Shift".

  A page that has posts or comments of Reddit's to show waits up to seven seconds for the
  archive. A page that has nothing else to show (a profile that hides everything, or a list past
  the end of Reddit's own) waits up to fifteen. If the archive has not answered by then, the page
  is shown without it and a short message says "Arctic Shift has not answered yet. A message
  follows." The patch goes on asking, and a second message says how that ended. If it says that
  the archive has answered, pull down to refresh: the answer is kept for three minutes and is put
  in at once. Where a page was shown without the archive at the top of a list, the list is
  Reddit's alone to its end. Further down, the list goes on with Reddit's rows and archived
  items may be missing there, or, where Reddit's own list has ended, it ends there.

  If the archive gives no answer in the end, the message says why: it is too busy, it has a
  problem, it cannot be reached, it asked for a break. After three searches in a row that ended
  without an answer the archive is left alone for half a minute, and for twice as long after each
  further one, up to five minutes. A break of up to half a minute that the archive itself asks
  for is waited out.

  The messages are short, and do not begin with the patch's name, because Android shows two
  lines of a message and cuts off the rest. Each was measured to fit in the space and the
  letters of Android's own layout. A phone whose maker changed that layout, or on which text
  is set larger, may still cut one short. The same message is not shown twice in half a minute,
  and none is shown while Reddit is not on the screen.
- Things that were never public were never archived: private communities, for one.

### Together with the official Morphe patches

The patch is meant to be applied together with the official Morphe patches. Every official patch
for Reddit (v2.5.0) was read for whether it meets this one, and the app was patched with all of
them at once (see [State of testing](#state-of-testing)). As far as reading and patching go, none
of them breaks it and it breaks none of them. Some act on the rows it adds as they do on
Reddit's own, and a few are worth knowing about:

- **Permanently disable NSFW content.** Followed: with it switched on, nothing mature is added
  (see [What to expect](#what-to-expect)).
- **Keyword filters.** They work on archived posts as on any other, and they read the note in
  square brackets as part of the title: a rule with a word such as "removed", "deleted" or
  "archive" hides those rows. They also go by the text Reddit has for a post today, which the row
  may not show. For a removed post that can be "[removed]", so such a row can be there at first
  and gone when the list is loaded again.
- **Flair filters.** The patch writes no flair. A flair filter reaches an archived post only
  after Reddit has returned that post to the app and the list is loaded again, and it never
  reaches a post that Reddit no longer returns.
- **Double-tap to upvote.** On a post that Reddit no longer returns a vote does nothing, by the
  button as by a double tap. The double tap still shows its arrow.
- **Start as guest**, and any time nobody is signed in: no profile counts as yours then, your own
  included, so the archive is asked about it like about any other.
- **Private browsing mode**, and the app's own anonymous browsing: neither stops the questions to
  the archive. Those never carried your account, and they always carry your network address (see
  [What it sends where](#what-it-sends-where)). Morphe's patch does nothing on Reddit 2026.40.0;
  on the versions where it does, it was not looked at.
- **Clone app.** The patch's own parts take the clone's name with them. In a clone that is
  installed next to the original app, the patch may not be able to read which accounts are
  signed in. A profile's Comments tab then gets archived rows only after its Posts tab, sorted
  by New, was loaded once: that is where the app says whose profile it is.
- **Search hidden profiles.** It works on the search inside a profile, once it is switched on in
  Morphe's settings, and reads nothing that this patch changes. The two do not meet.

Not looked at: the official patches' development branch, and patches from other sources.

### What it sends where

- **To Arctic Shift.** Every page of a profile's Posts or Comments tab that the app loads (when
  you open the tab, scroll on or refresh) asks `arctic-shift.photon-reddit.com` for that person's
  posts or comments. The same request is sent again when the archive turns it away as too busy,
  up to eight times, and up to three times when the archive is broken or cannot be reached. Once
  a page has been shown without the archive's answer, that goes on for up to three quarters of a
  minute, also when you have gone on to something else by then. It stops when you leave before
  the page is shown. A further search is made when what comes back leaves the page empty. For
  comments there can be one more request each time (sent up to three times), which names the
  posts those comments are under, to learn their titles and whether they are marked as mature.
  The archive, and the network service it sits behind (Cloudflare), get:
  - the name of the profile, and from the requests when you look at it and how far you scroll;
  - your network address;
  - the patch's fixed name for itself, `ProfileArchive/1 (patch for the Reddit Android app)`,
    which is the same for everybody and says nothing about your phone.

  Which posts that second request names depends on what the archive's own records lack, and not
  on your settings. How often the archive is asked can depend on them. When a page would come out
  with no rows at all, Reddit's own included, because everything the archive returned for it is
  left out for what it is (a run of mature posts with mature content off, say, or of posts that
  Reddit keeps from your account), the archive is asked for older things, up to three more times
  for a page. Somebody who reads the archive's logs closely could take a guess at that.

  They do not get your Reddit account: these requests are made apart from the app's own and carry
  nothing that says who is signed in. For the same reason your own profile is never looked up
  (see [What to expect](#what-to-expect)): its name together with your network address would say
  whose address that is. The archive publishes no privacy policy and says nothing about what it
  logs. It is not run by Reddit and not by the author of this patch. This is why the patch is off
  unless you switch it on.
- **To Reddit.** To learn what Reddit says today about what the archive returned, the app asks
  Reddit about those posts and comments by their ids, and for comments also about the posts they
  are under, with two questions the app itself uses elsewhere (`PostsByIds` and
  `LiveCommentsByIds`). They go through the app's own network code and so are made as you, like
  everything the app sends. They are requests of their own, and they ask for fewer details than
  the app does, so Reddit could tell them from the app's own. Reddit can in any case see that your
  app asked about things it had not listed.
- Reddit's User Agreement does not allow modified apps. That holds for every patched app, whatever
  the patch. No public report of Reddit acting against someone for using a patched copy of its own
  app was found when this was written (December 2026). That is not a promise.

### If patching says the patch was not applied

Before it changes anything, the patch looks at the app in front of it: whether the network code it
hooks into is what it expects, whether the app still reads a list the way the patch writes its
rows, and whether the app keeps its setting for mature content where the patch can ask for it. A
newer Reddit can differ. Patching then fails with a message that says what was found, instead of
producing an app that shows errors or shows somebody what they are not to see. Switch Profile
archive off, patch again, and look for an update of this bundle.

### State of testing

The patch was written for Reddit 2026.40.0, the newest version that the official Morphe patches
(v2.5.0) list without calling it experimental. All of the following was done on a computer:

- The pages the patch writes were read by that app's own code for reading Reddit's answers.
- The real app was patched with it: alone, together with the official patches as Morphe selects
  them, and together with every official patch for Reddit switched on. Every patch applied each
  time. In the patched app the patch's calls are where they belong, and the official "Permanently
  disable NSFW content" still has its say in the place where this patch asks the app.
- The piece of the app's settings code that the patch changes was run as changed: as this patch
  leaves it, and as it is when that official patch has changed it too (with a stand-in for the
  official patch's own switch, which needs a phone).

It was **not run on a phone** while it was written, and **no request was made to Reddit**.
Version 2.1.0 has since been used on one phone. What is known from that: the app starts and runs
with the patch, the patch's messages appear, the profile of one account was filled from the
archive, and most others showed "no answer from Arctic Shift" (see
[What to expect](#what-to-expect) for why, and for what was changed). Nothing else was reported,
so these still rest on reading the app's code, not on having seen them work:

- what Reddit's servers answer for a hidden profile;
- whether Reddit answers the patch's questions about single posts and comments at all, and what
  it answers about a post it keeps from an account. If it does not answer about posts, the patch
  adds nothing where mature content is off, and its message says so. Where mature content is on
  it adds what the archive knows as not mature, and its message says so on a page where it left
  something else out (see [What to expect](#what-to-expect)). That is on purpose, and it is the
  first thing to think of if the patch seems to do nothing;
- that the app can be asked for its setting for mature content on a phone the way it is in the
  tests. Where it cannot, the patch takes mature content to be off;
- that your own profile is recognised on a phone the way it is in the tests.

The other versions of Reddit that the official patches list:

| Reddit | What was tried | What came of it |
|---|---|---|
| 2026.49.0 | patched alone and together with the official patches; the patch's own checks of the app | Applies. The app asks its two questions by id in another form than the one the patch sends. |
| 2026.37.0 | patched alone; the patch's own checks of the app | Applies. The same difference. |
| 2026.24.0 | the same | Applies. The same difference, and this app does not itself ask the question `LiveCommentsByIds`. |
| 2026.10.0 | the same | Applies. The same two differences. The app's code for reading a row with a picture is not recognised, so the patch does not guard that kind of row there. |
| 2026.47.0, 2026.48.0 | nothing | The app files could not be had. |
| 2024.02.0 | nothing | Only one official patch lists it (Spoof signature). Not tried. |

On every version the patch sends its questions by id in the form that 2026.40.0 uses. Reddit has
to keep answering that form for 2026.40.0 itself to keep working. Whether it answers it to another
version of the app was not tried.

If something looks wrong, an [issue](https://github.com/variablenine/morphe-patches/issues) with
what you saw helps.

## Updates

Releases are published automatically. Morphe Manager looks for them when it starts and marks
YouTube and Reddit as having new patches when a release changes something for them. For that to
work an app has to have been patched with this source at least once.

A scheduled Claude task checks every new release of the official Morphe patches against this
bundle and publishes a fix by itself if one is needed. How that works is written down in
[docs/MAINTENANCE.md](docs/MAINTENANCE.md).

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v2.1.1](https://github.com/variablenine/morphe-patches/releases/tag/v2.1.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;3 patches total
<details open>
<summary>📦 YouTube&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `com.google.android.youtube`

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Duet reminders](#duet-reminders) | Keeps reminders from Claude Duet in a small tab at the edge of the screen until you mark them done. Meant to be used together with the official Morphe patches. Needs notification access, which the app asks for the first time it is opened. Does not work with root mount installs. |  |

</details>

<details open>
<summary>📦 Reddit&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.reddit.frontpage`

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Duet reminders](#duet-reminders) | Keeps reminders from Claude Duet in a small tab at the edge of the screen until you mark them done. Meant to be used together with the official Morphe patches. Needs notification access, which the app asks for the first time it is opened. Does not work with root mount installs. |  |
| [Profile archive](#profile-archive) | Fills the Posts and Comments tabs of a profile from the Arctic Shift archive: what the person keeps off their profile is shown, and so are removed and deleted posts and comments, each marked with what happened to it as far as that can be known. Every profile you look at, except your own, is looked up at arctic-shift.photon-reddit.com, a service not run by Reddit or by the authors of this patch: with every page of those tabs it is sent the profile's name, and it sees your network address. Not selected by default for that reason. |  |

</details>

<!-- PATCHES_END -->

## Building

```
./gradlew :extensions:nudge:testDebugUnitTest :extensions:archive:testDebugUnitTest :patches:test :patches:buildAndroid
scripts/compat-check.sh
```

With a Reddit app file at hand, `./gradlew :patches:test -Parchive.redditApk=<base.apk>` also applies
Profile archive to the real app and checks that the app has everything the patch relies on.

The bundle is written to `patches/build/libs/patches-<version>.mpp`. Building needs a GitHub token
with the `read:packages` scope, because the Morphe build tools are published on GitHub Packages
(see the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation)).

## History

Versions 1.x of this repository were a personal fork of the complete official patch set with a few
extras. That fork was retired with version 2.0.0. Its source is still in the git history.

## 📜 License

GNU General Public License v3.0, see [LICENSE](LICENSE) and [NOTICE](NOTICE). Built from the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template). This project is
not affiliated with or endorsed by Morphe, Anthropic, Reddit or Arctic Shift. "Claude" and "Claude
Duet" are names of Anthropic products and are used here only to say what the patches work with.
