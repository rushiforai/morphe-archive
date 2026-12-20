# STATUS - read together with docs/HANDOFF.md (section UPDATE v4)

Updated by Claude at the end of every stage. The user's tablet tests are the only proof that something works.
Repo version at this update: 1.24.7 plus stage 19 (CI sets the next number).

## Details page (tablet landscape)
- WORKS (user screenshots): TMDb hero image; horizontal episode row (5 episodes + "عرض الكل") with real
  episode pictures.
- Known problems, deferred: hero crop and fade, slow hero loading.
- Debug code is still there: DebugLog.java and DEBUG=true in DetailsHero, EpisodesRow, EpisodeStills.

## Next stages
1. Hero content: TMDb logo title, info line, chips, description, buttons in the home banner style.
   Proposed to the user, waiting for his go.
2. Seasons and episodes heading (new design to be discussed), then cast and similar titles.
3. Cleanup: debug panel and DEBUG flags, TMDb attribution.
4. Later: card details on home, other tablet pages, bottom navigation capsule, patch settings screen, themes.

## Home banner
- Built and seen by the user. Not reported: final look with 20dp side fades, portrait, rating/year/genre line.

## Not confirmed on the tablet yet (ask the user)
- hold-to-speed, lock redesign, speed panel, bottom row arrangement, quality popup
- player settings panel (last version), top bar collapse on the home page
- label rename to "تخطي المشاهد الجريئة" (check SHORT_AR[4] in PlayerSettingsMenu.java)

## Stage 10: hero content column - built, NOT confirmed
- DetailsContent.java, called from DetailsHero.onBind (tablet landscape): inside video_info_top_actions, one column:
  TMDb logo (Arabic, else English, else title text), rating/year/season, category chips, description (3 lines),
  white play pill + round watch-later + round download. Original views hidden or moved; views counter hidden.
- To check: logo, the three buttons and their states, text updates after changing episode, scrolling, portrait unchanged.

## Stage 11: details buttons order - built, NOT confirmed
- Stage 10 seen by the user: logo title works, the three buttons work.
- Order chosen by him (right to left). Row 1: play, favourite heart, watch later, download.
  Row 2: likes|dislikes capsule (like first), then trailer. Age rating and scissors hidden. Full story, no tap.

## Open items noted by the user (later)
- Home banner "شاهد الآن" button does nothing (broke with the redesign: it forwards to a detached view). Fix.
- Main download button should download the whole series in order (heavy, near the end).
- He keeps his own list of other button and design problems.
- Rule: every redesigned button must keep the app's original function and state.

## Stage 12: details column made fail-safe - built, NOT confirmed
- After stage 11 the heart, watch later, download and likes were gone from the page (only the play pill showed).
  Likely cause (not proven): the first build failed half way after taking the app's views out of their place.
- Now the column is added first, each part is moved in its own try/catch, and any error is written on the debug
  panel as "DetailsContent <part>: <error>". If the user still sees parts missing, read those lines first.
- Open a title again after installing (views taken by the old code are only restored by re-opening the page).

## Stage 13: heart and trailer could not be moved - built, NOT confirmed
- Debug panel after stage 12: heart and trailer failed with "already has a parent"; likes, download and watch later moved fine.
  Probable cause: those two views had an animation or layout transition, so removeView left them attached.
- detach() now stops animations and layout transitions first, then removes; if a view is still attached it throws
  with the parent's class name (read it on the debug panel).
- Open item: the "الأقسام" (categories) page showed a long message the user could not capture. Ask him to record
  the screen or take a screenshot at once, or read it out; check first whether it is the app's own error.

## Stage 14: login diagnostics (temporary) - built, NOT confirmed
- Login with Google spins for ever, also in the original 5.3.3 (user-tested; the patched app signed in fine earlier
  the same day, so it is not the patches or the signature). Happens on and off for years, also with new accounts;
  the Cinemana website login works. The app does not run with a VPN on (probably an IP check).
- How the app signs in (found in the APK): the Google account picker, then GoogleLogin.handleGoogleSigninResult
  POSTs to https://www.googleapis.com/oauth2/v4/token with the server auth code and a client id and secret taken
  from the Shabakaty server (ClientInformation). onResponse never checks the reply: an error reply gives an empty
  access token; onFailure calls onGoogleLoginFail. Nothing shows a message.
- LoginDebug.java + LoginDebugPatch.kt (default on, REMOVE later): toasts and panel lines "login 1: account chosen",
  "login 2: Google replied Response{protocol=..., code=...}" or "login 2: request failed <exception>".
- Reading: no "login 1" = the picker never returns; code=200 = Google accepted, look at the Shabakaty step next;
  code=400/401 = Google rejected the client id/secret or the code; "failed" = network.

## Stage 15: login diagnostics, second half - built, NOT confirmed
- Stage 14 result (user): "login 1: account chosen" and "login 2: Google replied code=200", then the circle
  spins for ever. So Google's token step is fine; the hang is in the Shabakaty part.
- Chain in the APK: UserNetworkManager.loginUsingGoogle -> getIdentityTokensUsingGoogle (account.shabakaty.com)
  -> onResponseLogin -> fetchUserInfoByToken (cinemana.shabakaty.com/api/info/userInfo) -> onResponseUserInfo.
  Errors: onErrorLogin calls loginResult(false), onErrorUserInfo similar.
- New messages: "login 3: Shabakaty token reply ..." / "login 3: ... error ...", "login 4: user info reply ..." / "error ...".
- Reading: nothing after login 2 = the token request hangs (no reply, no error); login 3 ok and no login 4 =
  the user info request hangs; an error line names the exception (timeout, HTTP code).

## Stage 16: login diagnostics, third part - built, NOT confirmed
- Stage 15 result (user): login 1 ok, login 2 Google code=200, login 3 Shabakaty token reply code=200
  (https://account.shabakaty.com/core/connect/g...). The line was cut in his copy, so login 4 is unknown.
- Theory: the token reply is 200 but its body cannot become a TokenResponse (null or missing fields), so
  onResponseLogin throws inside the Rx chain and the error is swallowed (RxJava "UndeliverableException"
  handler), which leaves the spinner on for ever.
- New messages: "login 3: ... body present / BODY EMPTY" and "login 3b: asking for user info, access token length N
  / NO ACCESS TOKEN". If 3b never shows, onResponseLogin threw before fetchUserInfoByToken.

## Stage 17: login diagnostics, copyable log + lost errors - built, NOT confirmed
- Stage 16 result (user): login 1, login 2 (code=200), login 3 (code=200, "body present"); no "login 3b" seen
  (he cannot copy the messages fast enough, so it may have been missed) and the spinner never stops.
- LoginDebug now keeps a log and copies the WHOLE log to the clipboard after every message: the user only
  has to paste it into the chat.
- New: hook on kv4 (RxJava UndeliverableException constructor, p1 = the lost error): "rx lost error: <exception> |
  <3 stack frames>". If onResponseLogin throws, this should name the exception and the line.
- Note: RxJava treats NullPointerException, IllegalState etc. as "bugs" and sends them to the thread's uncaught
  handler instead; if nothing shows here, look there next.

## Handoff to a new chat (15 December 2026)
- HANDOFF.md has a new section "UPDATE v5" at the top. Latest build steps: stage 11 (button order), 12 (fail-safe),
  13 (detach fix), 14-17 (login diagnostics). The user is testing stage 13 and 17 and will send the results.

## Stage 18: login, what happens after "login 4" - built, NOT confirmed
- Stage 17 result (user): login 1, 2 (Google 200), 3 (token reply 200, body present), 3b (access token length 1489),
  4 (user info reply 200); then nothing, no "rx lost error", circle spins for ever.
- APK reading: onResponseUserInfo -> UserManagement.saveAccountToDevice (returns NULL when getToken() is null, and
  then onResponseUserInfo silently returns) -> Completable that saves name, id, email, token ... on the device ->
  on completion loginResult(true) -> updateState(LOGGED_IN) -> UserManagement$loginResult$1.run tells the screen.
  The error consumer UserManagement$loginResult$2.accept(Throwable) is an EMPTY method (errors vanish).
- New messages: login 5 (saving, with "TOKEN IS NULL" or "token present" and only lengths of name/sub/email),
  5b (save failed), 6 (saved), 7 (loginResult(bool)), 7b (login state save failed), 8 (screen told), and
  "rx error: ..." for everything that passes through RxJavaPlugins.onError (xv3.b).
- Reading: 4 then nothing = saveAccountToDevice not reached; 5 with TOKEN IS NULL = the silent return;
  5 then 5b/rx error = the exception names the cause; 5 then 6 then 7, no 8 = login state save hangs or failed.

## Login problem: SOLVED (15 December 2026)
- Cause: a CLONE of the original Cinemana was installed next to the patched app. The clone owned the Android account type
  com.shabakaty, so Android refused the patched app: SecurityException "cannot explicitly add accounts of type com.shabakaty"
  (seen in the stage 18 log at step 5b). The app's Rx chain swallows that error, so the circle spun for ever.
- The user deleted the clone and sign-in worked at once. Not the patches, not the signature. GmsCore support stays.
- If a clone is installed again for comparing, sign-in will fail again while it is there.

## Stage 19: details rows, watch-later icon, flash fix, LoginDebug removed - built, NOT confirmed
- LoginDebug.java and LoginDebugPatch.kt are deleted (the stage 14-18 notes above are history). PATCHES.md, README.md and
  patches-list.json are regenerated by the release, they are not edited by hand.
- DetailsContent: both button rows are in one block of 440dp. Row 1: play pill (takes the free width), heart, watch later,
  download. Row 2: three capsules of 44dp: likes|dislikes, trailer (full label "مشاهدة الإعلان"), subscribe. The subscribe
  view moved here from the episodes heading and keeps its text, bell and state. If the app hides it (movies), the others share.
- Watch later: the app's view sits inside a circle and is centred by the circle (the plus was drawn at the top edge).
- Flash after like/dislike: a pre-draw listener hides the old views again before the frame is drawn.
- To check: old views flash after like/dislike, the plus (and the tick) centred, the three capsules fit and line up with row 1,
  subscribe text and colour for subscribed/not subscribed, a movie page (no subscribe), debug panel lines "DetailsContent ...".
- The "rx error NoSuchElementException r15.accept" lines come from the app's own details view model; LoginDebug only showed them.

## Stage 20: flash of old views, trailer label - built, NOT confirmed
- Stage 19 result (user screenshot): the old views still flash after like, dislike, watch later and download.
  The screenshot shows the app's ORIGINAL views: season/episode text in the middle of the screen, the old short story
  and the age-rating border over the episodes heading. So hiding them with GONE (the stage 19 guard) is not enough.
- DetailsContent.hideOldViews: each old view is now also 1x1 px, margins 0, alpha 0 (besides GONE). The constraints stay,
  so the views below do not move. The pre-draw guard is registered on the window observer taken when the column
  attaches (before: root.getViewTreeObserver(), which can be another observer after a re-attach).
- Trailer capsule: the word "مشاهدة" is cut, only "الإعلان" stays (TextWatcher, because the app sets the text again).
- To check: no flash after like, dislike, +, heart, download; nothing below moved; trailer label.
- If it still flashes: ask for a screen recording and log "DetailsContent ghost <name>" lines on the debug panel.

## Stage 21: subscribe slot - built, NOT confirmed
- User report: on tapping subscribe the button vanishes, the trailer capsule grows into its place, and a moment later
  subscribe comes back red (subscribed). Cause (from the code, not proven on the tablet): the row shares its width by
  weight, so when the app hides the view during the request the others take the space.
- DetailsContent.addSubscribe: the subscribe view sits in a FrameLayout slot (weight 1). The slot opens when the view is
  first VISIBLE and then stays, so nothing jumps. A movie (subscribe never shown) keeps the slot closed and the other
  capsules share the width. Column.keepSubscribeSlot runs in the pre-draw guard and in refresh().
- To check: tap subscribe and unsubscribe, the trailer capsule must not move; the subscribe slot may be empty for a moment
  while the app waits for the server; a movie page has no empty slot.

## Stage 22: backdrop behind the whole page - built, NOT confirmed
- Stages 20 and 21 confirmed by the user (flash gone, trailer label, subscribe slot).
- User's design wish: the cinematic picture starts at the top of the page and ends where it naturally ends (no fixed
  boundary, nothing cut), a soft fade at its bottom, and a dark side on the right so texts and buttons stay clear.
- How the old hero worked: the app's top bar (AppBarLayout) is set to 60% of the screen; the TMDb picture is scaled to the
  width and cropped to that height (about a third of it is lost), then a fade covers the lower 60% of the bar, so the picture
  is only clear in the top ~24% of the screen. The content is in a NestedScrollView with ScrollingViewBehavior and
  behavior_overlapTop=140dp, so its position follows the bar height: a taller bar would push the content off the screen.
- New: DetailsBackdrop.java. A layer (picture + side dark + bottom fade) is added at index 0 of video_info_root, behind the bar and
  the content. Height = width * picture ratio (16:9 gives about 90% of the screen), capped at the screen height. Bar height
  (60%) and content position are unchanged. The layer follows the content: translationY = appbar.getTop() - paddingTop - scrollY.
  The app's poster and its fade overlay are faded out once the picture is shown and held at alpha 0 by a pre-draw guard; the app bar
  background, elevation and state animator are cleared. A title without a TMDb picture keeps the app's poster.
- DetailsHero: pageColor() and load() are package-private now, and apply() calls DetailsBackdrop.apply() right after sizeHero().
  If it returns false the older overlay code runs. The older code stays for that fallback.
- Not tested: compiled only against small stubs here (no Android SDK). Debug panel lines start with "DetailsBackdrop".
- To check: picture from the top edge to a soft bottom, dark right side behind the texts and buttons, content did not move, scrolling moves
  the picture with the content, the collapsed top bar, a title without a TMDb picture, rotating to portrait (must stay the app's design).
- Next idea after this (user wants to compare): the picture fixed in place while the content scrolls over it.

## Stage 23: backdrop follows the content - built, NOT confirmed
- User report on stage 22: scrolling up, the picture leaves first while the title column and buttons stay; then a cut and stop;
  then both move together. His wish: picture and information rise at the same time from the first touch.
- Cause (from the code, not seen on the tablet): the layer was moved by appbar.getTop() - scrollY, but the content is positioned by
  AppBarLayout$ScrollingViewBehavior (bar bottom minus an overlap of 140dp that shrinks while the bar collapses; the collapsing bar
  also has the app's own scrollInterpolator). During the bar's collapse the picture and the content moved at different speeds.
- DetailsBackdrop.follow(): the layer now moves by the real position change of the page content
  (scroll view top + its child top - scrollY), measured against the position at rest. The old rule is the fallback until the rest
  position is known. One debug line "DetailsBackdrop follow: content moved X px, the old bar rule gave Y px" shows the difference once.
- To check: scroll up slowly and fast, scroll down again, the picture and the title column move together from the first touch,
  no cut, release and fling, another title, rotating to portrait (unchanged).
- If it still lags: the content itself is what waits, and then the top bar's collapse (scroll flags) is the thing to change.

## Stage 24: no top bars on the details page, one-to-one collapse, rest baseline - built, NOT confirmed
- Stage 23 result (user): the debug line said "content moved 207 px, old bar rule 0 px". That was measured at page open: the rest
  position had been captured BEFORE the top area was resized to 60%, so the picture was pushed 207 px down (black strip on top) and
  came back later. Now the baseline follows the content while the page is at rest (scrollY 0, top area open) and freezes when scrolling starts.
- The cut/stop when scrolling up a little: the collapsing top area has layout_scrollInterpolator = pathInterpolator(1,1,0.7,1)
  (res/anim video_info_poster_interpolator): it jumps almost to the end and then stalls while the finger keeps consuming scroll.
  With the area enlarged to 60% the stall is long. DetailsBars removes the interpolator (type search: a field of type Interpolator in the
  collapsing toolbar's layout params), so the area collapses one to one.
- Bars (user asked): two different bars exist. (1) The page's own video_info_toolbar (colorPrimary, alpha 0 -> solid while collapsing):
  hidden (GONE), held by a pre-draw guard. (2) The section bar main_app_bar (title and back arrow) belongs to the section root layouts
  (Home, Search, Categories, Profile: layout main_toolbar included in fragment_*_root), NOT to the details page. It is hidden only while
  a details page shows and restored when the page is left; if it was already hidden (Home patch) it is left alone.
  Tablet landscape only. Back arrow is gone with it: the system back gesture still works.
- To check: open a title from Home, from Search and from Categories (bars, then back: the section bar must return), no black strip at the top
  when the page opens, scroll up a little and down again (no stall), the picture moves with the title column.

## Stage 25: no top area on the details page, outside bars hidden - built, NOT confirmed
- User test of 1.25.2 (4 screenshots, opened from Search): scrolling up, a dark colour band grows from the middle of the page
  (its lower edge was at y=418, then y=270 in the screenshots), at the end the colour goes away but a strip stays at the top and
  everything that scrolls under it is cut at its lower edge (the logo was cut). The title + back arrow bar is still showing, so the
  bar that stage 24 tried to hide is not the one he sees. The user is fine with removing that bar completely.
- Cause (from the code and the screenshots, not seen on the tablet): the collapsing top area (video_info_appbar, 60% high) paints its
  content scrim while it shrinks, then stays pinned as a strip; the scroll view (ScrollingViewBehavior) is laid out BELOW it, so it cuts the content.
- DetailsFrame.apply (new): the scroll view's behaviour is set to null (found by what the field holds: a value whose class name ends with
  ScrollingViewBehavior), nested scrolling is off (the top area can no longer eat scroll distance), the scroll view gets a top padding
  = 60% of the screen height - 140dp (exactly where its top used to be) with clipToPadding=false, the top area is GONE (held by the pre-draw
  guard). If the behaviour field is not found nothing is changed and the old code path stays. Debug panel: "DetailsFrame: ...".
- DetailsBars rewritten: besides the page's own toolbar, every Toolbar / AppBarLayout of the window that is not the page (matched by class name
  ending in Toolbar or AppBarLayout, outermost one) is made INVISIBLE (not GONE, so the layout does not move) while a details page shows,
  re-checked every 15 frames, restored when the last details page is left. A shared counter handles page A -> page B. Debug panel line:
  "DetailsBars: bars hidden while this page shows: <class#id>" (shows which bar it was).
- DetailsBackdrop.follow(): when the page is flat the picture moves by -scrollY only (one to one). The older rules stay as the fallback.
- Compiled only against small stubs here (no Android SDK).
- To check: scroll up slowly: no dark band, nothing cut, picture and text rise together; the title/back arrow bar is gone (system back works);
  scroll to the end (episodes, cast), back to the top; leave the page: the section bar must come back; open another title from a
  similar-titles row; Home, Search, Categories, Profile as the starting point.
- If the bar is still showing: the panel line tells which bars were found; if there is no such line, the bar is not a Toolbar/AppBarLayout.

## Stage 26: hide the floating title and back arrow by position - built, NOT confirmed
- Stage 25 result (user): the page is "very nice and tidy", the colour band and the cut are gone. One thing left: the title and the back arrow
  float at the top and stay above everything (above the episodes) wherever he scrolls. He first asked to pin them (visible only at the top
  of the page), then said: if that is not possible, remove them. Removing was chosen.
- Why stage 25 did not hide them (not known for sure): the class based sweep (Toolbar / AppBarLayout, outside the page) is in place but the
  title and arrow still show, so they are not hidden by it. The details layout itself has no such view (only video_info_toolbar, alpha 0, hidden);
  the bar of the section (layout main_toolbar: AppBarLayout main_app_bar > Toolbar main_nav_toolbar, scrollFlags) is drawn after the page
  container, which is why it floats above the content.
- DetailsBars.Watcher.sweepTop (new): besides the class sweep, any visible TextView / ImageView outside the page, not inside a list (RecyclerView,
  ListView, ViewPager), at most 72dp high, that overlaps the top 100dp of the page (screen position of the page root) is made INVISIBLE, held by
  the pre-draw guard and swept again every 15 frames, restored when the last details page is left (shared HIDDEN list).
- Debug panel line (once): "DetailsBars: bars hidden while this page shows: <class#id(text)>". It names what was hidden, so if something else
  disappears or the title is still there, that line tells which view it is.
- Pinning (title visible only at the top of the page) was not built: if wanted, the same views could be moved by -scrollY like the picture.
- To check: open a title from Search, Home, Categories: no title, no arrow, at the top and while scrolling; leave the page: the section bar and
  everything else comes back; open another title from the similar row; system back gesture works.

## Stage 27: find the floating title and back arrow - built, NOT confirmed
- Stage 26 result (user, debug panel pasted): the title and the back arrow still float over the details page (they neither
  disappear nor stay pinned at the top). The panel showed DetailsHero, DetailsFrame, DetailsBars (one to one), EpisodesRow
  lines but NO "DetailsBars: bars hidden ..." line, so the class sweep and the position sweep found nothing (or the line was
  cleared when he tapped the panel to hide it; loggedBars was static, once per process).
- Page opened from a title without an IMDb link: "DetailsHero: tablet landscape, imdb=null kind=2".
- New: DetailsBars.dumpTop (once per page, after 25 frames): "TOP <view> y= h= alpha= in <parents>" for every TextView/ImageView
  that draws in the top 180dp of the screen, inside the page too. "bars hidden" is now reported once per page.
- DebugLog: keeps 80 lines, shows the last 14, long press on the panel copies all lines to the clipboard, tap hides.
- Next: read the TOP lines, find which view is the title / back arrow (class, id, parents) and hide or pin that exact view.

## Stage 28: hide the section bar by its id - built, NOT confirmed
- Stage 27 dump (user, opened from a title without IMDb link): two views draw over the details page:
  AppCompatTextView (the title) and an obfuscated image button class "ja" (the back arrow), both y=24..88dp, both in
  Toolbar#main_nav_toolbar < AppBarLayout#main_app_bar < CoordinatorLayout < FragmentContainerView#fragment_container
  < ConstraintLayout < ContentFrameLayout#content < FitWindowsLinearLayout#action_bar_root.
- The class based sweep (stages 25/26) had not hidden them although they are a Toolbar inside an AppBarLayout; the reason is
  not known (it logged nothing). Now DetailsBars.Watcher.sweepNamed finds every view with id main_app_bar in the window
  (not an ancestor of the page) and makes it INVISIBLE (the layout keeps its place), held by the pre-draw guard, restored
  when the last details page is left. Debug panel line: "DetailsBars: bars hidden while this page shows: AppBarLayout#main_app_bar".
- To check: no title and no arrow on the details page (top, scrolled, after scrolling back), the section bar is back after
  leaving the page (Search, Categories, Home, Profile), another title from a similar row, rotating to portrait.
- If an empty band is left at the top of the page, the bar's space has to be removed too (GONE would move the layout).

## Stage 30: episode cards - built, NOT confirmed
- Decisions (user, 16 December): the series name is removed from every card; "الحلقة N" (the app's episode title view) is the main
  text, big and bold, in the row with the download button (unchanged); the duration under it, clearer; the red play button is removed
  (tapping the card plays the episode: the card's own click listener runs the same action as the button, found in the binding x52);
  the row keeps the card size (card 5 is reached by scrolling); swipe between seasons is turned off on tablet landscape so the
  swipe belongs to the episodes (ViewPager2 video_info_seasons_view_pager.setUserInputEnabled(false); the season chips still switch).
- "عرض الكل" (the old vertical list) is left alone for now, by decision.
- Names in the item layout (swapped by meaning): video_info_episode_number = series name (12sp), video_info_episode_title = "الحلقة N".
- The red play button is the FIRST of the two unnamed picture overlays of the item (binding_4); the second is the "watched" mark.
- To check: cards show big "الحلقة N" + duration + download, no series name, no red button; tap plays the episode; the watched mark still
  shows on watched episodes; swipe on the row scrolls to card 5 and further; no season change by swiping; chips change season; debug
  panel line "EpisodesRow: season swipe off".

## Stage 31: tap on the picture plays again, episode title smaller - built, NOT confirmed
- User test of stage 30: the "الحلقة N" title is far too big (wanted 10 to 20% smaller); tapping the picture does nothing.
- Cause of the dead picture (my mistake in stage 30): I left out the app's play overlay (binding_4) believing the card's own click
  played the episode. Decoded from the item binding x52 (listeners): binding_4 (first unnamed SimpleDraweeView, fills the picture,
  elevation 12dp) -> lm0 id 2 -> c41.y0(video) = PLAY; the item root and binding_5 (second overlay) -> lm0 id 3 -> pk.a(video, poster)
  = open the episode's page. So: picture = play, text area below = the episode's page (likes etc.), which is what he wants.
- Now binding_4 stays in the card with alpha 0 (the red icon is hidden, the view still takes the tap). The text area needs no change:
  it is not clickable itself, so the tap reaches the item root. Title 20sp -> 17sp (15% smaller).
- To check: tap the picture of an unwatched and of a watched episode (plays); tap "الحلقة N" / the duration (opens the episode's page,
  likes visible); the download button still works; a watched episode: if the picture tap opens the page instead of playing, the second
  overlay (binding_5, id 3 = open page) is covering it: then it has to be made non-clickable.

## Stage 32: selection frame outside the picture, duration next to the title - built, NOT confirmed
- Stage 31 confirmed by the user: tap on the picture plays, tap on the info below opens the episode's data (what he wanted).
- The white frame he saw is the app's own "selected episode" view (video_info_episode_poster_selected_border, a white CardView, visible
  only for the selected episode). In stage 30 it was inside the rounded, clipped picture card, so the corners were cut and square.
- User wishes: the frame outside the picture, a real rounded frame around it, still white; the duration on the title's line
  ("الحلقة 3 • س و9 د"), any nicer idea welcome.
- Now: card = frame box (270x152dp) > [border view with its background replaced by a white rounded shape, radius picture+3dp, elevation 0]
  + [picture card inset by the ring, 3dp, picture corner radius 10dp]. The border view is still the app's own view, so the app's
  visibility logic keeps deciding which episode is framed. Row = title (max 150dp) + duration (13sp, grey, with a small dot drawn as its
  start compound drawable: it vanishes with the text) + spacer + download button; the separate duration line is gone, so the cards are shorter.
- To check: select an episode (open its data, come back): the white ring surrounds the picture with round corners, other cards show none;
  the picture is 6dp narrower and 6dp lower than the card; "الحلقة 3 • 1س 9د" on one line; long numbers do not push the download button out;
  tap on the picture still plays, tap on the line opens the data; episodes without duration show no dot.

## Stage 33: cast and related titles — implemented, NOT built or confirmed
- User chose the horizontal design after seeing the UI models. Tablet landscape only.
- New default patch DetailsSectionsPatch and extension DetailsSections. The actors recycler uses its existing adapter
  with a horizontal LinearLayoutManager: 7.5 actor cards across the available width, circular square portraits and a
  two-line name. "الكادر والطاقم" becomes "طاقم التمثيل", the redundant "الممثلين" label is hidden.
- APK evidence: res/Z0.xml uses a vertical GridLayoutManager with spanCount=4, and res/HT.xml / AH.xml use a fixed 64dp
  image height and a stretched width. t52.i reads ob4.v (staffImgThumb); StaffsInfoMapperImpl maps ob4.u to staffImg
  and ob4.w to staffImgMediumThumb. Choose the original URL, then medium, then existing thumbnail if absent.
  No added network API; original Fresco pipeline. FocusCrop at (0.5,0.32) reduces top-of-head cropping.
  Replace the chair placeholder with the app's profile drawable; don't replace actual images.
- Director and writer: original labels and flexboxes moved into two equally weighted columns on a single row.
  The comments button's constraint follows the new row; original staff profile links untouched; an empty column collapses.
- Related: original b35 binding and adapter, horizontal scroll; poster width matches HomeLayout's 5.5 cards
  (same screen-width formula, 16dp combined margin, original rounded poster/rating/title/year/category).
  fo3.a applies take(limit) to supplied lists: bypass that limit only for the details' related recycler and only when
  the supplied list exceeds it and horizontal setup succeeds. All supplied titles scroll in one row, no new data requests.
  The app's original "عرض الكل" button moves into the heading, original action unchanged; its own visibility remains.
- To check: scroll both rows; photos (face clear, no neck-only crop, placeholder); open an actor profile; credits with
  one/multiple/missing staff; tap related title and View All, navigate back; film/no cast; portrait unchanged.
  Debug messages start with DetailsSections. Full Gradle build unavailable here (distribution download blocked);
  only local source/script checks. CI + tablet test are required.

## Stage 33 build fix
- GitHub Actions failed at compileReleaseJavaWithJavac because LayoutTransition.cancel() is unavailable in the Android SDK.
  Removed that call and used the proven DetailsContent.detach() pattern (disable the layout transition; clear animations;
  cancel the view property animation; endViewTransition before and after removal). No design changes.
- CI must build again; tablet test remains unconfirmed.

## Stage 34: shared TMDb identity and progressive artwork — implemented, not tablet-confirmed
- Scope: tablet landscape details/episodes; Stage 33 cast and related sections unchanged.
- A single TmdbImages resolver uses the series identity on the page, not each selected episode's IMDb ID.
  Resolve IMDb series/movie matches or the parent show_id of an IMDb episode. If not found, search by exact
  normalized English/Arabic title and year (reject ambiguous matches). No hard-coded per-title mapping.
- Reuse the same canonical TMDb ID for backdrop and Arabic/English logo (one details request with appended images),
  and season stills (one request per season); coalesce concurrent requests, separate hero/logo workers from episode workers,
  cache successful mappings/data and bounded local image disk/memory cache. New cache namespace ignores Stage 32 misses;
  no week-long negative lookup cache. Failures leave the app image/text visible; subsequent bindings can retry artwork.
- Episode item binding x52.i verified in APK (29 registers) and uses a range invoke; catches reused cards as well as child
  attachment. Stale asynchronous callbacks are discarded by series/season/episode identity. Missing still uses the
  series backdrop when available, then the existing original card image. No click changes.
- Stable 96dp title area shows text immediately and swaps to logo in place. A muted image placeholder sits in the hero
  and episode cards only; no waiting for network before the page appears. Fixed 16:9 hero area and one initial pre-draw
  guard reduce flicker. Original poster URL is fallback on hero lookup/download failure.
- Offline fixture tests passed for stable identity, episode show_id mapping, exact title/year matching, ambiguity rejection
  and in-flight deduplication. Java resolver/card code checked against local API stubs (not a real Android compilation).
  CI and actual tablet/network tests still needed. Test Oops! I'm in Jail, Beauty and Mr. Romantic (episode 1 -> 2 -> 3),
  scroll/recycle cards, missing images, Arabic and English logos, a film and a second title, offline and cached revisit.
  New diagnostic lines start with TMDb34.

## After Stage 34: user feedback and agreed roadmap (not implemented)
- Tablet report: cast appears prematurely in the middle of the details page and shifts down after data arrives;
  image placeholders alone did not prevent the layout jump. The full expanding description is a suspected contributor,
  not yet a confirmed root cause. Next: stabilize the initial hero/actions/episodes/sections geometry.
- Proposed UX: default story to two readable lines, with a subtle fade toward the next line only when more text exists.
  Tap the story to expand/collapse; short stories have no fade or expansion affordance. Reserve the collapsed layout
  while the story arrives; only deliberate expansion may push the lower sections down. Preserve normal scrolling and
  existing actions. Verify delayed binding, episode changes, film/series navigation and both tablet orientations as applicable.
- Future separate stage, explicitly deferred until UI issues are resolved and user approves: Cloudflare Workers + KV
  for shared TMDb identity/metadata/artwork URL caching; fetch images directly from TMDb's image CDN. Keep the API
  credential server-side, use TTLs/revalidation, avoid persistently caching errors, and verify free-plan quotas and API terms
  before implementation. Do not mirror binary images into KV. Aim to remove the patch's persistent local artwork cache
  at that stage (small bounded in-memory cache remains an option). Never change or clear Cinemana's original app cache.

## Stage 35: stable information layout and expandable story
- Same tablet-landscape scope as Stage 34. No cache or TMDb request changes.
- APK evidence: kl1.i (offset 1856) sets jl1.N's ViewGroup visibility; jl1.N is the original
  hero/actions host. Stage 34 also returned before building the layout when media was absent.
  Stage 35 builds the UI on the first posted binding or pre-draw, without waiting for TMDb or
  an IMDb ID. The host is kept visible by the existing pre-draw guard; action buttons reserve
  their area while the model is unknown. The backdrop layer reserves its existing size even
  before identity is known. Metadata and category rows retain their collapsed allocation.
- CollapsibleStory measures the full wrapped text but reserves a constant 2.65-line slot.
  Two lines readable; the available part of line three fades using an alpha mask (not a solid
  dark rectangle over the hero). Tap to expand/collapse only for an overflowing story.
  Short/empty stories reserve the same height without a fade or tap affordance.
  Same-title rebinds retain expansion; a new title resets it.
- Known TV title: reserve the native episodes heading, 48dp season tab row and 266dp season
  page (existing 152dp card plus text/actions/margins and native View All or header room).
  Font-scale adjustments; movie restores native heights. A GONE season slot becomes
  INVISIBLE until the original binding shows it; no adapter or click replacement. While the
  title type is unknown, the lower sections are temporarily concealed (up to 1.4 seconds,
  fail open). Truly absent sections and later data availability may still affect lower rows.
- Verify with cold page load, cached revisit, short/long/empty plots, rapid episode/title
  change, tap-expand/tap-collapse, films vs series, native View All and cast/related scrolling.
  Full Android CI and tablet visual tests still required.
- Cloudflare Workers + KV deferred until explicitly approved; original Cinemana cache untouched.
- Local stub-based Java behavior tests passed for empty/short/two-line/overflow stories,
  fade only when collapsed, expansion/collapse, same-text rebind and reset, TV slot
  reservation/native visibility, movie restoration and unknown-title timeout. This is not
  Android rendering verification. Full Gradle build attempt was blocked downloading the distribution.

## Stage 36: native scroll routing and movie duration
- User confirmed Stage 35 works well on the tablet; artwork/logo fetching remains slow. Reported
  intermittent vertical scroll interruption, sometimes in one direction, cured by lifting the finger
  and starting a fresh gesture. Seen on more than one device/context. This is a suspected touch
  routing issue, not a proven crash; no relevant DebugLog line was reported.
- APK/source evidence: EpisodesRow installed a custom View.OnTouchListener that called
  requestDisallowInterceptTouchEvent(true) on DOWN, before knowing the gesture direction, toggled
  it during MOVE and did not release on UP/CANCEL. RecyclerView's own onInterceptTouchEvent /
  onTouchEvent already perform native touch arbitration. Remove the custom interception logic,
  disable nested scrolling on the horizontal episode RecyclerView (cast/related already did so)
  and on the internal season-pager RecyclerView when ViewPager2 user swipe is disabled. Keep all
  original episode taps, native horizontal flings and season-chip actions. No global touch hooks.
- DetailsFrame now remembers flattened scroll views individually via weak keys, so leaving one
  details page for another and returning does not lose that page's flattened state.
- Movie information now displays its actual runtime, compact hours/minutes (e.g. 1h 42m or
  1س 42د), never the native season-zero text. APK n15.i reads VideoModel.duration and delegates
  to gm4.d, whose duration arithmetic divides by 3600/60; the source value is seconds.
  Only TV shows show the original season/episode label (including real season-zero specials).
  Omit missing/invalid/zero movie durations instead of inventing a value. No new API requests.
- Local Java metadata tests passed: Arabic/English durations, invalid/missing values, movie vs TV,
  unknown identity. Actual touch performance still needs tablet/phone hardware verification.
- Test: vertical gestures starting from episode cards, cast, related, description, buttons and
  background, both directions, rapid alternating/fling gestures, horizontal rows and selection,
  navigating to another title and back. Film duration vs known runtime, series season/episode text.
- Deferred: the one-button season dropdown with episode-information selection/resume behavior
  (design discussed, requires native watching-history inspection); external Cloudflare Workers + KV
  cache still deferred. No cache or artwork changes in Stage 36.

## Stage 37: season dropdown, episode-information selection, votes and story
- Scope stays tablet landscape. Reuse the native episodes heading as a single 42dp rounded
  season button, 10dp top gap; remove the standalone Episodes label, collapse the native
  TabLayout to zero height without removing it or its pager mediator. Popup is scrollable,
  theme-relative, with checked selected season. Native season ViewPager2/card adapters remain.
- Confirmed on APK: l15.i (22 registers) reads k15.O LiveData -> tj.b (all episode models,
  distinct season strings) and k15.P -> current VideoModel. sz3.h creates season index+1.
  Patch the existing hero patch with a range-invoke hook at l15.i entry; refresh after original
  binding. Also capture jl1.g0 on the parent details binding. Unrepresentable season numbering
  (e.g. special season 0 or gaps) falls back to original native tabs instead of selecting a wrong page.
- Native q25.s is watched, q25.x is videoProgress (ms, confirmed VideoModel.p), available on the
  episode models when the original app has loaded history. Highest numbered reached episode:
  incomplete -> itself; complete -> next available episode; completed final -> final;
  no history -> first available episode. No extra requests, local history or playback changes.
  This is progression order, not watch timestamp order (no timestamp exposed here).
- Stage 37 attempted to use d15.l2(VideoModel) for episode information. This was incorrect:
  both the same-episode branch and the different-episode observer invoke o2 (play).
  See Stage 38 below for the corrected native name/duration information route.
  Automatic entry resume remains deferred.
- Votes <=10,000 stay exact, larger values retain existing K/M formatting. Story reserves a
  full three-line slot; 1–3 actual wrapped lines are readable without fade/tap. Four or more
  fade line three and toggle full text on tap. Original cache and artwork requests untouched.
- Local test fixtures passed (stub-based, NOT Android UI): native-like two-season binding/pager,
  partial history, finished->next, first episode, current-ID guard only (the different-ID fixture was incorrect; see Stage 38), movie restore, story 1/2/3 vs 4 lines and expand/collapse, vote threshold.
  Check real CI and tablet: single/multi-season, multi-digit season, rapid reselect, same episode
  must never launch player/quality dialog, status refresh, popup placement, scrolling, movies,
  short/long plots and exact 10,000. External cache remains deferred.


## Stage 38: season information only and scroll gesture arbitration
- User reported Stage 37 selected seasons launched the player, and the earlier intermittent
  vertical touch interruption returned. Confirmed in APK: x52 play route -> c32.y0 -> d15.l2
  calls o2 immediately for the same ID, or via d15$c.onChanged for a different ID.
  The native card text/root uses x52.d branch 3 -> pk.a -> c32.a(VideoModel,View).
  This sets the selected model, calls u15.q(false) to refresh information and notifies
  the adapter. Its z05 observer dismisses the native progress dialog, never invokes o2.
- Find the attached native season fragment through its episodes recycler and jl3.b, verify
  its parent is the current d15, then invoke c32.a; retain pager and resume policy.
  If no attached fragment is ready, switch the pager and retry up to six times (75 ms),
  cancelling on a new selection, navigation away, or changed live episode ID. No play fallback.
- Touch: verified that native RecyclerView intercepts DOWN while settling and can lock
  all ancestors prior to gesture direction being known. Add scoped NestedScrollView hooks
  only for flattened details views: observe direction, release/deny premature or vertical
  lock requests, keep true horizontal locks, stop a touched details row's settling fling
  on DOWN using verified package-private setScrollState(0). No global behavior change,
  no new child touch listener, no design/cache changes. The observed APK mechanism is
  plausible, but the user's intermittent touch issue is not proven resolved on hardware.
- Tests: Java fixture now accurately treats *both* d15.l2 branches as playback; verifies
  native info dispatch, consecutive selection, same ID, first, resume, completed->next,
  delayed attached fragment, and zero play calls. Touch fixtures cover settling,
  undecided/vertical/horizontal direction, next gesture and unrelated root. Stage 37
  vote/story regression fixtures retained. Gradle distribution unavailable in this environment;
  CI and actual tablet must verify app build and touch. Test vertical swipes in both directions,
  particularly directly after a horizontal fling in episodes/cast/related, and compare
  title/time vs poster clicks and switching seasons. Debug traces start Details38 / Season38.
- External cache and automatic entry resume still deferred.


## Stage 39: edge stretch and hidden header touch isolation
- User confirmed Stage 38 season switching is resolved. Remaining touch issue is more
  reproducible after scrolling to the final related titles area: a gesture toward the top
  can fail until reversing direction within the same gesture. Do not change season selection.
- The supported APK's NestedScrollView uses EdgeEffect.onPull/onAbsorb (legacy API),
  without modern stretch-distance handling. Its h() clears both edges in NEVER mode.
  In the flattened details scroll only, turn overscroll off and clear already-created
  native edge effects. Normal scroll range, fling and horizontal rows remain unchanged.
- Decompiled CoordinatorLayout.getTopSortedChildren/performIntercept: the native code
  enumerates all children including GONE ones; a hidden app bar still has its default
  HeaderBehavior and can intercept using stale bounds. Detach it fully, plus use the
  native CoordinatorLayout$f.b(Behavior) setter for the scroll behavior instead of a
  raw field write. Verify behaviorResolved remains true even when the field is already
  null, so the default does not get reattached. The existing hidden header and padding
  remain unchanged visually. Repeat the isolation on any details rebind.
- Both mechanisms exist in the APK; which caused the reported physical gesture fault
  remains unconfirmed. Fixture tests cover native setter/detach, resolved flags,
  edge mode/clear, rebind, and isolation from other screens, plus Stage 38 tests.
  Real Android CI and tablet testing still required. Specifically scroll down to the
  related section, stop, then try to scroll back up without first pushing further down;
  repeat on blank space and on poster cards. If it still fails, capture whether it
  occurs only over a row or also over non-row space. No artwork, cache or design edits.


## Stage 40: transparent status bar and banner actions
- Stage 39 user reports no touch interruption so far; no additional details-scroll or
  season changes. User requested status bar transparency across the entire app, a fix
  for the home banner Watch Now, and a rounded + button for the same watch-later list
  already available on the details page.
- Default Transparent status bar patch hooks CinemanaApplication.onCreate (24 registers;
  range invoke), registering activity lifecycle callbacks. Status color is transparent,
  no status contrast scrim on API 29+, and status/nav visibility and icon appearance
  are retained. Regular Cinemana windows extend layout behind the status bar while
  reserving a safe top content inset; the redesigned tablet home and landscape details
  display their artwork behind it instead. Native player/splash immersive modes and
  external SDK activity layout flags stay unchanged; their status color is transparent
  when the system bar is shown. Check settings/login/search/category screens and both
  orientations for top overlap, and player for unchanged fullscreen behavior.
- APK-confirmed watch route: m52.d(2,View) -> SliderView.g -> fu1$d.g -> vt1.P; fu1$d
  passes the supplied view's parent and vt1.P looks up VideoThumb there, then navigates
  with LAUNCH_PLAYER_ARG=true. The old redesign forwarded a detached button, whose
  parent was null. Use the attached overlay directly under the item root (not the new
  action-row button) and the current native binding/model. No custom player launch.
- Rounded translucent 48dp watch-later button next to Watch Now (tablet redesigned
  banner, portrait and landscape). Uses native vt1.c2 -> tu1.i (ox4 use cases) and native
  UserManagement login check; if logged out, use vt1.q(login_message), no request.
  For a logged-in user, construct a short-lived native mj(current VideoModel) and lx4$c,
  set the desired status then use its b() request, exactly like n15.d, and the native
  xk.b subscription. Native status q25.w == "1" means added. Confirm state on native
  success, roll back on error; guard duplicate clicks using stable nb; clear pending if
  a lifecycle-disposed request never calls back. A new m52.i post-binding hook updates
  the current item's button even when a recycled banner has the same title. No new
  list, API, persistent cache, account changes, or login bypass.
- Stub Java tests: attached watch source, detached rejection, logged-out flow, add/remove,
  failure rollback, recycled model and callback; status transparency/flag preservation,
  immersive preservation, normal inset -> artwork -> normal; Stage 38/39 regression
  fixtures. Script tested against isolated Stage 39 clone. Full Android/Gradle build and
  device sign-in/list confirmation still needed. External cache remains deferred.

## Stage 41: View All episodes (model 4)
- Landscape tablets only (smallest width >=600dp). The native f91 external-season
  bottom sheet keeps its original dialog navigation and adapter (d41), with 2-column
  vertical GridLayoutManager, native season label restyled as rounded dropdown, back
  control, series name, compact 16:9 stills, title and duration stacked, original
  download view, selection ring, native watched overlay and progress bar.
- c32.k captures the unfiltered u15.v -> tj.b list before the existing native season
  filter. The snapshot is short-lived, matched by episode ID and not stored to disk.
  f91.onViewCreated captures it and posts UI setup after native adapter creation.
  The dropdown changes m91.j; lj1.i observes that LiveData and fo3.a updates the
  native adapter. Season selection in this dialog does not start playback or dismiss.
- Reuses native x52 binding views and click listeners, not synthesized play actions.
  f91.a sends jt3(1,model) and closes the sheet; b32.onChanged routes to c32.a
  (information). f91.y0 sends jt3(2,model); b32 routes to d15.l2 (playback).
  f91 download callbacks are unchanged. Information result synchronizes the existing
  season pager without invoking play. TMDb stills retain the existing bounded image
  resolver, with series context copied from the details view.
- No new touch interception, cache persistence, or changes to phones/portrait.
  External cache proposal remains deferred. No changes to the Stage 40 banner.
- Static APK verification: both external-season layout variants, GridLayoutManager
  constructor / RecyclerView.setLayoutManager and t0, native result and adapter callbacks
  checked. Java fixture compiled modified card, selector and sheet implementation;
  fixture passed two columns, season switching, original download listener identity,
  tablet portrait and phone guard. Installer dry-run applies and repeat run is idempotent.
  Real tablet APK build and interactive test remain required; Gradle download blocked
  in authoring environment.
- Tablet checks: open View All on several seasons; check both columns scroll, tap
  episode text/time (return to details with correct episode, no playback), tap picture
  (player), try download, change season without leaving dialog, then select an episode
  from that season; verify selection frame, watched/progress and native back. Compare
  phone and portrait with Stage 40. Capture AllEpisodes41 debug lines if a problem occurs.

## Stage 42: View All episode image layer fix
- User confirms Stage 41 opens correctly with two columns and eight seasons, but
  every card shows the native series poster instead of the TMDb still or backdrop.
- Verified original item_video_info_episode (res/St1.xml) in Cinemana 5.3.3:
  poster elevation 8dp, progress 10dp, play and watched overlays 12dp.
  Stage 41 set the TMDb image elevation to 0dp in the grid. Its image was therefore
  drawn underneath the native poster even if the resolver returned the correct bitmap.
- Restore 9dp to the TMDb ImageView for both layouts. The original poster remains
  beneath as the last fallback, and progress/play/watched views remain above.
  The existing resolver prioritizes the episode still, then the series backdrop.
  No new fetching, cache, touch handling, native callbacks or season/layout changes.
- Verified APK layer ordering and installer application/idempotence in an isolated
  Stage 41 clone. Device verification: open View All with images, then change season
  and scroll; confirm distinct stills and backdrop fallback, image tap playback,
  text information and original download. No device or full Android build here.

## Stage 43: TMDb identity resolver
- User log repeatedly showed "resolve Oops! I'm in Jail -> no unambiguous match".
  The Stage 42 layer fix is unrelated: the shared resolver could not identify the
  TV series. The native image fallback is not proof of a successful TMDb lookup.
- User supplied https://www.themoviedb.org/tv/301874; cross-checked the 2025 series
  against https://creditsrolled.com/shows/oops-im-in-jail (its TMDb/IMDb links
  identify tv/301874 and tt38628094). Exact media guard: TV, verified IMDb ID OR
  exact normalized English/original title and 2025. This bypasses old identity
  entries, not the actual TMDb season, still, logo or backdrop requests.
- Generic resolver still tries IMDb first and validates exact title/year;
  searches custom localized titles and punctuation-free variants (max six
  searches); after exact match fails, checks official alternative_titles for
  at most four year-compatible candidates; rejects ambiguous matches. No
  popularity-only guessing. Normalizes accents and typographic punctuation.
- A bounded memory-only negative cache suppresses repeat failed lookups for
  120s (15s on incomplete/network failures). Still loader skips a second
  resolve on a failed identity. No new local image or persistent cache;
  existing still/backdrop/clear logo workflow unchanged.
- Tests: Java fixture compiled actual resolver and tested exact/curly title,
  IMDb, wrong year/type rejection, accent aliases, unrelated alias rejection,
  query fallback, direct resolution; installer applies and repeats cleanly.
  Live TMDb API and device not available in authoring environment; test actual
  stills on the tablet. Expected debug: verified TV identity -> 301874 once.

## Stage 44: generic TMDb identity resolution (no per-title overrides)
- User clarified the previously reported TV title was only an example. Removed
  its entire manual title/IMDb/TMDb mapping and diagnostic. No hardcoded title or
  media ID in the active resolver.
- General algorithm: native IMDb references first (/find also maps an episode
  IMDb ID to its series), then exact normalized title with movie/TV-specific year
  filter, then bounded localized/punctuation-free title queries. When necessary,
  use official alternative_titles AND translations, not popularity. Reject
  ambiguous or incomplete weak matches. For a distinctive unique verified title
  allow a one-year release discrepancy; later TV seasons can use the actual
  series air-date span and season count instead of treating the selected
  episode's year as the first-air year.
- Page and item models merge only when their series/title identity agrees, retain
  at most two native IMDb IDs and six title aliases, and use the native series
  ID as a cache namespace, never as a TMDb ID. Versioned identity keys force a
  fresh automatic lookup once; the existing image and response caches, size and
  expiry policies remain unchanged. Failed lookup throttling is memory-only.
- Tested the actual resolver against deterministic mock TMDb responses: TV
  episode IMDb -> show, movie, punctuation variant, localized translation,
  nearby year, duplicate title rejection, multi-season year, invalid span,
  no-match. Fixture IDs deliberately arbitrary; no live API or tablet test.
  Installer tested twice on isolated Stage 43 clone. Device test multiple
  films and series; verify the generic diagnostic includes [IMDb], [title/year
  filter], or other matching method and correct artwork.

## Stage 45: landscape tablet season download
- Replaces only the upper TV download control with a centered rounded RTL
  picker (two columns, all selected initially, select/deselect all, common
  quality and download selected). Movie/portrait and per-episode controls
  stay native; the redesigned single-episode quality sheet is deferred.
- Reads real episode models for the selected season; sorts by actual episode
  number and de-duplicates IDs. Fetches each episode's native metadata/qualities
  using an isolated native view model; calls the existing native quality
  callback and permission/download flow. No new network endpoints or media cache.
- Exact quality or highest available lower resolution; never a higher tier.
  If no acceptable quality is available, skip and report it in the final count.
- Native download status is checked before and after fetching each episode and polled
  until COMPLETED. Existing active downloads are observed instead of duplicated;
  existing completed episodes are skipped. A native error/pause/unknown state
  stops the remaining batch. The current transfer is not cancelled on stop.
- Keep the details page attached while the queue runs; leaving it stops pending
  transfers while the current native download continues. No persistent queue.
- Tested policy rules, compiled the Java implementation against Android API stubs,
  and tested installer repeat on an isolated Stage 44 clone.
  Real device transfer, UI and patched APK build still need verification.

## Stage 46: season download hotfix
- Stage 45 device log reported NoSuchMethodException before any download.
  A never-downloaded episode normally yields a null DAO result; the original
  reflective resolver rejected all null arguments, including ResultKt's
  throwOnFailure(Object). Accept null for reference parameters and treat a
  null status record as successful absence, for both immediate and resumed
  coroutine returns. Keep the strict native COMPLETED gate.
- Preserve the original 48dp circular hero action; render a crisp centered
  arrow and full-circle tap target without the extra nested background.
  Restore the native control for non-tablet-TV views.
- Move the quality selector beside the main download action in the footer.
  Bulk selection skips per-item footer recomputation and jumps native checkbox
  drawables to their final state. No layout animation on selection.
- Debug output now identifies preparation/native start/completion and names
  the failing reflective method when available, without dumping URLs or IDs.
- Tested the actual batch class using mock native API classes and Android
  stubs: immediate and suspended null results, metadata/quality, 1080->720,
  no next transfer until native COMPLETED, and the original quality hook
  ignored outside the batch. Installer applies/repeats on Stage 45.
  Native device downloads and real Android rendering remain unverified.

## Stage 47: season download background metadata
- Stage 46 device log confirmed a null record now reaches hydration, but native
  metadata fetching threw NetworkOnMainThreadException. Move native view model
  creation, metadata source, qualities source, native combine and Rx subscribe
  to a dedicated background worker. Do not change StrictMode or network APIs.
- Capture native repository references on the main thread; post success/error
  back to the main handler before modifying the batch, querying the next state,
  or invoking the original native quality/download callback.
- One cancellable request per episode. Timeout/stop invalidates callbacks,
  interrupts the worker when still pending and disposes late subscriptions.
  Native COMPLETED remains the only signal that advances an active transfer.
- Tested actual batch code with Android/native stubs rejecting repository and
  subscription calls on the test UI thread. Three sequential downloads, lower
  quality selection, main-thread native callback, timeout and late disposal
  passed. Installer applies and repeats on an isolated Stage 46 checkout.
  Actual device transfer and patched APK build are still untested.

### Stage 47 build follow-up
- GitHub Actions release log failed while resolving the settings/plugin
  classpath, before Java compilation: Kotlin stdlib, Guava and other Maven
  dependencies were searched only in Gradle Plugin Portal and Google Maven.
- Added Maven Central to pluginManagement.repositories. No dependency version,
  app feature or download behavior changes. Installer tested against Stage 47;
  rerun the GitHub release to verify remote dependency resolution.

## Stage 48: use the original episode download handler
- Stage 47 logs showed a synthetic native quality callback returned but the
  original Downloads list stayed empty. Device reports also confirmed a fixed
  quality menu excluded genuine 240p and 2160p choices.
- Replace the synthetic isolated VideoModel/IdleDownloadScope path with
  the exact original episode button handler d15.n2(VideoModel,DownloadButton).
  For a different selected episode this lets the real native u15 details
  pipeline finish, and d15 initializes the genuine scope/button callbacks.
  Match the native quality picker by expected episode ID and fragment, then
  select the closest permitted quality via the original callback after those
  initializers complete. Ordinary single downloads are not intercepted.
- Quality menu uses the first selected episode's real native transcode list
  (the hydrated current model or authenticated q15.a request on a worker).
  No hardcoded tiers. Selection refreshes when the first selected episode
  changes; each subsequent episode uses its own actual native quality list
  and exact-or-lower fallback.
- Wait for native DAO record before saying the episode is downloading; if no
  record appears in 30 seconds, report a start failure instead of pretending
  a transfer is in progress. Poll completion even when the user views Downloads.
  If the details page is detached when the next episode is due, retain the
  batch and pause new starts until the matching page is rebound/reopened.
  Native existing transfer continues. This is not a persistent background
  service; killing the app loses the remaining in-memory batch.
- Mock native API test: asynchronous actual handler, callback after scope
  initialization, absent record, completion gate, pause/resume, real six
  resolutions. Compiled against Android stubs; device and real APK build
  still required. Stage 47 build follow-up is the tested baseline.

## Stage 49: concurrent season downloads and progress
- Keep Stage 48's proven native episode handler and real quality lookup;
  only one native preparation/quality callback may be in flight at a time.
  Launch up to three selected episode transfers, with at least 3000 ms
  between native starts. Wait for native registration before the next start.
  Refill a freed slot without waiting for the other two to finish.
- Track independent native DAO records. The APK's DownloadItem.toString
  confirms fields t = progressBytes, y = sizeBytes, z = status.
  Show real per-episode bytes/percentage (unknown size stays unknown),
  completed count, and mean of per-episode percentages. No fake progress.
- Centered compact progress dialog opens immediately, can hide/reopen during
  the batch, and stays visible on completion. Waiting, countdown, native
  pending/retry, completed, cancellation and error states are distinct.
  Stop remaining cancels waiting jobs, not already preparing/native transfers.
- Preserve the selection layout, reserve fixed footer space and cap only the
  scrollable episode list. Add anchored rounded quality popup.
- Detached details page pauses new native starts; registered transfers
  continue and the queue resumes on return. No background service or
  changes to the original downloader. Future settings for quality, delay
  and concurrency remain deferred.
- Tested via native/Android stubs with virtual clock, exact 3 s spacing,
  three occupied slots, real byte fields, aggregate, hide/reopen, detached
  resume, stopping remaining, and completion. Device rendering and actual
  concurrent transfer remain to be verified.

## Stage 50: start gap on file progress and native pause/resume
- First episode invokes the Stage 48 native handler immediately. Start the
  configurable-in-future 5000 ms gap only after observing actual downloaded
  bytes (or new bytes after a resume), not the quality callback. Three batch
  transfer slots remain; registration/preparation is serialized.
- Device screenshots showed a transient DB ERROR while native download
  continued. Read FileDownloadList / FileDownloadServiceProxy running state
  and byte counters for the same native task ID. Continue polling on ERROR,
  WARN, UNKNOWN and DB polling errors. A sustained non-running error becomes
  retryable, not terminal. Confirm completion only from native COMPLETED.
- Row pause/resume and batch pause/resume buttons use the original
  ey0.d(int) pause and ey0.i(int) retry/resume on the existing pw0.r task ID.
  APK disassembly verifies native PauseDownloadBR uses that manager; ey0.i
  rejects running tasks and recreates the transfer with the original saved
  URL/path/task ID. Resolve the injected manager as in PauseDownloadBR, with
  vy0.a fallback. No clearing or deletion of downloaded files.
- Pause waiting jobs locally; a preparing/registration job pauses after the
  native ID appears. Resume waits for a free slot. Native pause confirmation
  is observed before claiming paused. Keep the progress dialog and original
  download list. Device testing still needed for native service behavior and
  tablet rendering; navigation restriction from Stage 49 remains.
- Virtual-clock native/Android mock test checks immediate first request,
  no second launch before actual bytes + 5s, three slots, persistent stale
  error overridden by live engine, same-ID single/all pause/resume, and no
  duplicate native request. Installer verified on Stage 49.

## Stage 51: compact original single-episode quality menu
- Tablet landscape only: compact 104dp scrollable list anchored above the
  individual episode arrow (below if more room). Same actual qualities as the
  original chooser, including 240p/2160p when available. No confirm button.
- The original wx1.a quality callback starts the download on selection;
  outside dismissal invokes the original cancel callback. If the anchor is
  unavailable, replay the original chooser. Movies and portrait unchanged.
- SeasonDownload.autoQuality remains first, so Stage 50 queue, controls and
  original download records are unchanged.
- Local Java mock tests: actual options, deferred initialization, selection,
  cancellation, duplicate guard, original fallback, and Stage 50 regression.
  Full Android build and tablet testing still needed.

## Stage 52: shared compact movie and episode quality menu
- Reuse Stage 51's exact Menu class, dimensions, colors, labels, scrolling,
  selection and dismissal. For native movie kind 1 and the d15 details
  fragment, accept only video_info_download; position above its visible
  DetailsContent circle when attached, otherwise above the native button.
- APK evidence: d15.u uses j2, constructs d15$b with the original button
  and calls he0.p; the initializer attaches the button through
  DownloadActionsHandlerScope.n (field u). The same IdleDownloadScope
  chooser and original wx1.a(Quality) callback are used.
- No change to episode menu, movie/episode download engine, batch precedence,
  portrait/phone behavior or other quality controls. Original fallback if
  anchor/qualities unavailable. Logs now use DownloadQuality52.
- Mock tests passed: movie and episode identical menu dimensions, native
  quality identity and immediate callback, 4K, full-circle anchor, cancellation,
  non-target and portrait fallback, Stage 51 and Stage 50 regression.
  Android APK build and real tablet UI/download verification remain necessary.

## Stage 53: landscape tablet categories grid
- User approved exactly four cards per row, two full visible rows (eight
  cards), vertical scroll for the rest. No other category redesign.
- Native APK: CategoriesFragment bx.onViewCreated sets adapter ax on mi1.M.
  FragmentCategoriesBindingImpl ni1.i calls fo3.c(RecyclerView, Integer(2))
  with v0/v1. The shared adapter uses native GridLayoutManager.P1 (span
  count; field X). Only that specific binding call is adjusted by the patch.
- Native category item res/OR.xml has CardView match width/wrap height,
  8dp margins and SimpleDraweeView 1.6 aspect ratio constrained to all four
  sides, plus the original label/gradient/click foreground. Calculate the
  card height from half the measured recycler viewport minus native padding
  and item margins. Disable only the image aspect ratio and set image height
  to match constraints so it fills the resized card. Preserve existing
  images, Fresco scale and gradient, labels, ordering and native clicks.
- Keep the original adapter, manager and vertical scroll. Apply to visible
  and newly attached cards, reflow on viewport changes; restore native span,
  card size and image aspect on rotation to portrait. Phones unchanged.
- Stub Java tests passed for four spans, two rows including margins, native
  click, viewport resize, new/recycled cards, landscape->portrait->landscape
  and small-screen gating. APK call/field/method signatures checked directly.
  Full Gradle build attempted but wrapper download failed (network unreachable).
  GitHub Actions and actual tablet rendering/scrolling still need verification.

## Selective rollback: Stage 53 categories
- Revert only the integrated category sidebar and all its later category-specific
  hooks (Stages 54–58). Restore the Stage 53 native categories grid byte-for-byte:
  four cards per row, two visible rows, original category screen and native scroll.
- Keep the global floating tablet navigation capsule from Stage 57. Remove only
  its integration with the discarded category sidebar and collapsing-bar hook;
  the same native global safe scroll insets remain.
- Keep Stage 55 automatic rolling process log and crash diagnostics from Stage 57.
- Preserve all other Stage 1–53 modifications. Full history is retained in Git.

## Stage 59: native category works grid — five columns
- User requested only smaller work posters by changing the native category
  results from the original span count to five columns on landscape tablets.
- Mark only ux (category movies/TV shows) recycler via its original binding
  t.M.N. Apply five using the existing GridLayoutManager.P1; retain the original
  span count for rotation. The one b35.i -> fo3.c call site passes five only for
  that marked recycler. No changes to native card layout, RecyclerView adapter,
  filtering, scrolling, touch, loading, pagination, or page navigation.
- Stage 53 category cards, floating capsule, and automatic log remain in place.
- Java stub tests for Stage 53 and Stage 59 passed. APK signatures checked.
  Full APK build and actual tablet layout remain to be verified.

## Stage 60: transparent system navigation bar
- Extend the existing Stage 40 system-bar lifecycle hook; no new hook or patch.
- Clear navigation bar color, legacy translucent navigation flag, divider
  (API 28+) and contrast enforcement (API 29+). Preserve system visibility and
  icon appearance. Do not force new edge-to-edge layout flags or change native
  insets, keyboard behavior, app floating capsule, categories or scrolling.
- Stage 59 categories and search are accepted by the user. Full device visual
  checks remain necessary: native window background may be visible through the
  transparent bar where the app does not already draw content behind it.

## Stage 61: compact account notifications
- User approved a compact full-width notification row, poster on the RTL
  start/right, large title, smaller season/episode and smallest date.
  No separate play button; the entire native row remains clickable.
- APK 5.3.3: item_notification (res/L9.xml and res/De1.xml) maps to j52
  binding. The constructor's original root is p2 at its sole return.
  j52.i binds VideoModel fields and attaches the existing root click listener;
  j52.d -> k13.a -> uo1.f uses the original VideoThumb tag to open details.
  Keep all those paths intact.
- Resize only native row constraints (60x90dp portrait poster, title 18sp,
  episode 14sp, date 12sp), rounded dark card, decorative play image GONE.
  Preserve all binding children, native image loading and native text values.
  No RecyclerView replacement, touch interception or custom navigation.
- Apply only on >=600dp smallest-width landscape; restore original geometry,
  text styles and decoration on rotation. Stage 60 system bars unchanged.
- APK binding/control-flow, JVM stub tests (layout, repeated layout, rotation
  and phone restore) and shell patch application verified; actual Android/CI
  compilation and device visual verification still required.

## Stage 62: account lists overview and gesture navigation edge
- Landscape tablets only: Account > Lists shows Favorites, Watch later and Watched
  as three vertical sections, each with its own native horizontal poster recycler.
  A single vertical ScrollView contains the three bounded sections.
- Each preview requests only the first page via an independent native by4 view model.
  No category-style reparenting, repeated network polling, full-catalog inflation,
  touch interception or change to the old View All pages. The native list menu
  is restored on portrait, and on setup failure. Native observers and requests
  are released when leaving the view.
- View All calls the original dy4 routes. Posters open native details, not the
  player. In watched and watch-later series the title is shown once and the
  season/episode code separately; films retain their native metadata.
  Counts below 10 are first-page counts; 10+ indicates at least one full page,
  as the original response does not expose a total.
- On API 30+ normal Cinemana activities in bottom gesture-navigation mode,
  request content layout behind the actual transparent system navigation bar.
  Preserve keyboard, native three-button layout, handle visibility and player
  immersion. The floating capsule and scroll clearance include only the actual
  overlapping gesture inset. Fixed native pages retain safe control padding.
- External cache and downloads redesign remain deferred. On-device checks:
  opening all three sections, native View All, long titles, rotation, independent
  horizontal and vertical scrolling, and the real gesture strip on Home,
  Categories, Account, Search and Details. Compare keyboard/player behavior.

## Stage 63: lists direction, memory preview and capsule inset fix
- Stage 62 device feedback: app language was Arabic but the new list hierarchy
  inherited LTR; title and See All were next to one another on the right and
  poster order started on the left. Resolve direction from the localized
  native Favorites string, explicitly apply it to the header, column, row and
  horizontal RecyclerView, place the weighted title at START, and use native
  localized see_all. Arabic starts on the right; English starts on the left.
- Keep up to three first pages (10 models each), only in process RAM, scoped
  to the current user ID and localized language. A successful cached page
  is eligible for immediate display for 10 minutes; always refresh using
  the original async view model, without hiding a successful preview
  on transient network errors. Successful empty lists can be cached too.
  Never save data or image bytes to disk or change the app's existing cache.
  If user identity cannot be verified, disable the preview cache.
- The Material navigation inset callback qx2.a in the source APK adds the
  system navigation inset to the native view padding. Stage 62 already
  compensates in the floating capsule's bottom margin, so this duplicated
  inset squeezed the icons and labels upward inside 56dp. Normalize only
  the styled tablet capsule's vertical padding; retain original horizontal
  padding, layout, tint, gesture margin and native touch routes. Restore the
  native vertical padding and request original insets on portrait.
- Verify on tablet in Arabic and English, first/repeated visit, list changes
  after View All, account switch, rotation, gesture/three-button mode and
  keyboard. No changes to the category layout, original cache, download or player.

## Stage 64: shared season queue independent of the details page
- User reproduced two Stage 50 restrictions: starting Gift while Sacred Jewel
  was downloading opened the first show's progress dialog, and waiting jobs
  required returning to its page. The old static active Batch and d15.n2
  details-fragment route were the causes.
- Replace the single active batch with insertion-ordered batches keyed by native
  series identity + season. Each season keeps its own selection, quality,
  dialog and pause/resume actions. A repeated tap on a queued season opens
  only that season's progress. Deduplicate episode IDs and check the original
  download DAO before submitting. A pending job holds no page/fragment/view.
- A single process-wide scheduler for season-batch jobs admits up to three
  occupied slots total; serialize preparation and native registration, preserve
  the five-second interval after actual bytes, fill freed slots in enqueue
  order across seasons without waiting for all earlier transfers to finish.
  Manual individual downloads are not scheduled by this cap. No redesign of
  the native Downloads screen or original downloader.
- APK: native q15.b (metadata) and q15.a (transcodes) return native f74 sources;
  use the same original service/auth mapping on a worker and f74.o combine.
  Verify native VideoModel.nb; convert TranscodeFile to Quality using its native
  constructor, and fill native Arabic subtitle links like u15.t. Use exact or
  lower quality. The native IdleDownloadScope constructor accepts a null
  Fragment; scope registration is intercepted only while constructing the
  exact queued model. Override f() only for those weakly tracked scopes with
  application context, call wx1.a after construction. Native m()/dv0.t still
  handles collection, metadata, subtitles and calls the original manager.
  Keep the native battery-optimization permission gate; request it via wt2.l
  from the picker if necessary, never bypass it. Recheck account/permission
  before a queued start. No synthetic URL downloader or new network endpoint.
- Wait for real native DB registration and completion; if the native callback
  returns but no record appears after 30 seconds, show uncertainty and retain
  the slot, rather than duplicate a possibly late transfer. Native pause/resume,
  real bytes and live task reconciliation retained. In-memory waiting queue
  survives leaving details and switching screens, NOT app process death/force
  stop. System background execution remains subject to Android.
- Diagnostics: 300-event dedicated Season64 ring in existing rolling
  Download/Cinemana-Morphe/Cinemana-Morphe-live.txt (updated every five seconds
  on the existing export worker). Includes batch ordinal, episode, states,
  slots, permission/account gate, metadata/quality result, scope construction,
  native dv0 coroutine step, ey0.c entry, native failure stack class/method,
  DB registration/state and first bytes, pause/resume, gap and missing-record
  warning. No IDs, download links, titles or account data in new events.
  Send the live file while the app is still running after reproduction.
- Java compilation using JVM Android/native fixtures (not Android SDK), actual
  SeasonDownload code tested for two/three independent batches, no manual
  interception, actual quality, global cap, byte-based delay, FIFO refill
  before first season completes, existing completed record, native context,
  native pause/resume same record, permission gate, completion and diagnostic
  privacy. APK hook signatures/registers inspected. Installer applied and
  repeated on isolated Stage 63 Git clone. No actual APK build or device test.
- Device test: add 4 episodes of one show at 240p, hide the dialog and leave
  its page; add several episodes of another show at a different quality,
  verify the correct picker/progress and three shared slots. Browse Home and
  Account > Downloads while new records arrive; check actual native list,
  video playback/subtitles after completion and pause/resume. Wait at least
  five seconds after failure then send the live file, without force stopping.
  No edits to original cache/categories/navigation/player or Stage 63 lists.

## Stage 65: Downloads redesign and collection management
- Stage 64 device log (17 Dec) confirmed all 8 episodes from two batches native
  DB COMPLETED and shared queue empty. Keep its queue and permission path.
- Native APK 5.3.3 inspection: pz0 creates ViewPager2 and two TabLayout tabs;
  bx0/ew0 own items/collections; o42/q42 bind the native rows. Root binding
  field is ViewDataBinding.v (no getRoot method in this obfuscated build).
  ew0.w1 prevents opening an empty group; the same native destination 7102
  with COLLECTION_ARG can accept the empty Parcelable. Restore real pager
  selection and the selected tab together after coming back.
- Tablet landscape (>=600dp): smaller bounded native rows with larger 192x108dp
  image, compact text/size/quality, rounded card, central white outlined play
  icon forwarding to native poster click; series group art 104x104dp, native
  four-image mosaic for custom groups, empty folder glyph. Three-icon vertical
  floating capsule at bottom start (RTL right / LTR left); native recycler
  can scroll beyond overlay. Original global capsule/system bars unchanged.
- Use native creation/rename/delete with original collections, and a new multi-
  select Add files in an open custom group. Query kw0.j / J off UI thread and
  verify native manager completed state before membership writes. J returns
  d50.a collection + d50.b actual items; exclude groups containing episodes.
  Update ONLY collectionID through existing kw0.r coroutine, remove sets zero;
  no video deletion except original explicit native delete command. Native
  collection membership currently supports one group per download, so adding
  an already-grouped movie moves it.
- Third tab lists the same Stage64 batches plus noncompleted individual native
  downloads (deduplicated by native episode ID), progress and pause/resume,
  cancel only not-yet-started Stage64 waiting jobs. Native individual deletion
  remains in original item menu. No change to scheduling limits for manual
  downloads. Queue is still process-memory for not-yet-registered season jobs.
- Register exact episode metadata from native qx0.h and fetch its actual TMDb
  season still at w300, asynchronously; older rows use existing conservative
  identity resolution. Store compressed <=48 KiB JPEG in separate files directory,
  capped near 64 MiB, bounded background queue and memory; no high-quality
  image download, no backdrop substitute, fallback to native poster when
  missing/offline. No change to original Cinemana cache. Artwork arriving after
  a recycled row is ignored by identity. A low-resolution preview may take
  time to arrive; files evicted under the cap may need refetching.
- Local: shell syntax, isolated main apply/commit/push/idempotent rerun; Java
  mock Android API compilation and Stage64 scheduler regression test; APK
  inspection. Not a real Gradle/Morphe patch build, not Android rendering or
  a device test. Verify CI build, then Items/Groups/Queue, empty group open and
  back, add/move/remove multiple films, file still plays after remove, group
  square images, tap episode still to play, offline still after restart,
  active and queued pause/resume, RTL/LTR and rotation. Send rolling live log;
  Downloads65 records bounded errors and membership/result events.

## Stage 66: Downloads tablet layout corrections
- Stage 65 device screenshot shows clipped floating capsule, blank native toolbar
  space, full-width action sheets, and size/quality aligned away from title.
- Position the capsule against the actual visible window/root intersection and
  stable bottom system inset, without reserving a side column. Keep 174dp scroll
  clearance. Collapse the unused native toolbar for Items/Queue, retain a compact
  create toolbar for Collections; 8dp list top padding. Restore portrait values.
- Compact anchored rounded action popup for item and group menus; preserve native
  vw0/tw0/ww0/xw0 and cw0/bw0 callbacks and Stage65 movie membership actions.
  Explicit start alignment for size/quality; play artwork unchanged.
- Local APK inspection and shell apply checks only; no Android SDK build or device
  rendering. Verify all three icons, top gap, menus and native actions, RTL/LTR,
  rotation and inside collections. Send live log if placement/menu fails.

## Stage 67: Downloads queue, collection navigation and local duration
- Stage 66 device: Items capsule visible; Queue shows a solid bottom band
  cutting off the third icon; selecting Items inside a collection returns to the
  collections list and sometimes the capsule disappears. Items have 8dp top and
  16dp native bottom margin: swap to 16dp top and 8dp between item cards.
- FloatingNavigation's scroll finder previously ignored ListView and short
  native lists. Mark only Downloads' own scroll containers as having their own
  clearance; restore any host fallback inset and do not double-pad the marked
  lists. Queue background is transparent, fills its existing parent, and its
  global action appears only while jobs exist. Clamp capsule to visible ancestor
  bounds as well as window/system bounds; leave the main capsule/system bars.
- Preserve pending destination on return from a collection and reconcile native
  tab/pager state after restoration, including retained roots. Reconciliation
  is throttled; transient selection errors no longer hide the entire capsule.
- Display actual duration from the local video via MediaMetadataRetriever on one
  bounded background worker, using native record path/fallback confirmed in
  CinemanaDownloadItem.b. Episode: S01E02 · 45m; movie: 2h 14m; size/quality
  below. Memory-only bounded cache, weak row references and recycled-row token;
  if unavailable, retain the episode number or omit the movie duration.
  No network request, original cache/database writes or media modifications.
- Verify on tablet: all three tabs including empty/live queue, scrolling to last
  row, back from collection and all three capsule destinations, movie/episode
  duration offline incl. recycled rows, rotation and RTL/LTR. Send Stage67
  capsule/tab/reconcile/duration or Navigation56 log lines if a problem persists.
  Local script + mocked Java checks only, not evidence of actual APK build/device.

### Stage 67a: Java build correction
- Stage 67 GitHub Actions failed before release at compileReleaseJavaWithJavac:
  DownloadDuration67 line 21 resolved the unqualified Entry in an anonymous
  LinkedHashMap subclass as java.util.Map.Entry, causing a name clash.
- Rename the private value type to DurationEntry and explicitly qualify it in
  removeEldestEntry's generic signature. No UI or runtime behavior change.
- Local Java stub compile and shell apply checks only; rerun CI and device tests.

### Stage 67b: native tab restore, RTL menus/metadata and queue cancellation
- Stage 67a built and user tested. Queue capsule now visible. Remaining:
  after group -> Items the highlight switches but collections content remains,
  the View details action reverses its icon, episode metadata order is LTR in
  Arabic, and native deletion of a paused episode leaves a ghost in the queue.
- APK ViewPager2 has setCurrentItem(I), but the non-animated setter is c(IZ);
  old reflective setCurrentItem(IZ) never existed. Invoke c first and then
  sync TabLayout.j. When idle, use the APK snap helper B and layout manager x/Z
  to detect a mismatched physical page and resync e before calling c. Keep
  Stage67 bounded restore check for lifecycle races.
- Popup uses a direction-aware horizontal row, distinct fixed-width icon and
  text views, including View details. Episode metadata uses separate LTR runs
  inside RTL paragraph, S/E at right then duration; normal LTR in English.
- Native pause menu is gx0.t (verified original bx0.j2); hook only that
  completed coroutine action, preserve native lx0 confirmation and kx0 resume
  for untracked jobs; for tracked requests resume through the shared scheduler.
- Cancel is offered for waiting, preparing, registering, active and paused
  season jobs, and manual registered downloads. Confirm deletion first.
  Unstarted jobs cancel locally; registration-in-flight waits for native
  task identity. Native cleanup uses az0.e, jw0.n, ey0.k (same as i44.j;
  FileDownloader.clear pauses the task), subtitle task IDs/paths and jw0.h
  (native qx0.c deletion). Verify identity and native record absence before
  releasing slot. No independent file deletion or original cache changes.
- Previously seen native records missing on successful polls for >=3s and
  with no running engine are terminal cancellations, not fresh requests.
  Failed DB queries are not deletions. In-flight registration cancellation
  with no observed record expires after 45s, without retrying; an exceptionally
  late native record may appear as a manual job and should be cancelled there.
  Avoid stale cached native snapshots after confirmed deletion.
- Device test: direct Items/Collections/Queue destinations from inside two
  kinds of collections; RTL/LTR menu and duration; queue cancellation waiting,
  active, paused, and manual; delete paused via Items then verify queue empties;
  cancel while registering, confirm next episode starts and no orphan subtitle.
  Send Stage67b logs (native cancellation, native record removed, cancel
  requested/expired, tab) if any fail. Java mock/Termux script checks only;
  actual APK/CI/device not locally verified.

### Stage 67c: collection view lifecycle and independent UI diagnostics
- Device v1.42.3: Downloads -> Collections -> any collection -> capsule Items
  -> capsule Collections shows original two-column geometry with new backgrounds,
  missing images/count/size. Actual modified APK confirms ew0.onViewCreated
  invokes listPage and q42.i invokes bindGroup. Both native collections layouts
  specify GridLayoutManager spanCount=2, while listView previously discarded
  detached roots and captured the manager only once. This is a plausible
  lifecycle cause, not proof of the device's exact failure.
- Install list state on onViewCreated even before attach, recheck on attach,
  layout and throttled visible pre-draw (no periodic background polling). Read
  live layout manager each time, preserve original spans/padding in portrait.
  Exact APK methods: RecyclerView.X() tests W > 0 (computing layout),
  GridLayoutManager.X is span count, P1(I) changes span count. Defer mutation
  during layout. Item/inside group capsule setup retries on attach.
- Restore group row constraints if measured/declared square geometry drifts;
  bounded repair attempts until stable. Native data stays authoritative: if a
  nonempty bound group has missing count/size, reuse the original quantity
  resource 0x7f100009 and gz0.a(). Restore visibility of artwork for nonempty
  groups; if native artwork adapter is present but empty, use the original
  fo3.a(recycler, group.u, 4, null) submission once until populated/reattached.
  No new image fetching, forced reload, database/cache changes or queue changes.
- Independent 120-line Downloads UI section in the existing automatic
  Download/Cinemana-Morphe/Cinemana-Morphe-live.txt: timestamp, requested/native/
  physical/settled tab, list attachment and identity, manager span changes,
  item counts, row and artwork dimensions, model/thumbnail counts, visibility
  and presence of metadata. No titles, paths, URLs or account data in new events.
- Test real device: repeat Collections -> group -> Items -> Collections (both
  series and custom movie group), then back, scroll, switch Queue, check portrait
  and RTL/LTR. If issue persists, keep app open at broken screen ~6 seconds and
  send live log plus screenshot (the dedicated Downloads UI section survives
  ordinary capsule/logcat noise). Local Java mock tests for detached initialization,
  replaced manager, span correction, portrait restore, geometry/metadata repair,
  diagnostic limit and Stage67/67b regression; actual APK build/device unverified.

### Stage 68: protect completed downloads on native service disconnect
- User reports an old native bug: already-completed episodes/movies sometimes
  show an error or active/red control after leaving Cinemana and returning;
  retry/resume or a fresh process can restore them. Device log showed completed
  records and an empty season queue, later native status-worker activity and
  pause requests for tasks not present. It did not capture the disconnect
  callback itself.
- Original 5.3.3 and actual patched v1.42.4 have the identical faulty path:
  FileDownloadConnectListener rd4.disconnected() launches sd4.t, which reads
  all records via kz0.b/lz0.b (SELECT * FROM Downloads), sets pw0.z to xc4.w
  (ERROR/-1), and persists each nonzero native task ID via uz0.i. There is no
  completed-state filter. CheckDownloadsStatusWorker subsequently selects
  failed/nonterminal records and changes them to PROGRESS/3 (xc4.u).
- Independent default-on Protect completed downloads bytecode patch in
  CompletedDownloadsPatch.kt. In sd4.t only, call the native pw0.c()Z
  COMPLETED predicate (xc4.y/-3) immediately before the ERROR assignment.
  True branches to the existing Iterator.hasNext loop; no state mutation
  or DAO write for that record. All other states, including paused, keep the
  original behavior. Existing registers and coroutine resume branches are
  preserved; specific original loop/field/register/branch checks fail closed.
- No edits to the native worker, files, cache, playback, download engine,
  permissions, existing patches, UI, queue, or cancellation path. All form
  factors. Does not forcibly mark pre-existing erroneous records complete;
  use existing native recovery once if needed. A download finishing
  concurrently with the disconnect snapshot is not guaranteed by this guard;
  do not broaden the fix without device evidence.
- Verify in Manager that Protect completed downloads is selected. Real device:
  confirm completed episodes and movies play offline after several app switches
  and periods in background; repeat with active and paused downloads, resume/
  cancel and a season queue. Genuine incomplete/failed transfers must retain
  their native states and controls. Send live log if a problem remains.
  Local APK bytecode inspection, control-flow fixture and script checks only;
  Morphe CI build and device verification pending.

- Stage 68 device follow-up: user repeated app background/foreground several
  times and did not reproduce the original completed-download status problem.
  New log showed background/foreground activity without the earlier error
  indicators; preliminary acceptance, continue observing in normal use.

### Stage 69: minimal full-width account page
- User approved the refined visual concept: preserve the original account
  content/order, full width (16dp side margins), dark neutral inset groups,
  modern single-color outline icons without colored backgrounds, compact
  native profile/QR/edit, share, Discover, logout, and unchanged navigation.
  The sole new entry is Morphe settings, between native Settings and Help.
  The actual preference screen/control design remains deferred; the new entry
  opens a localized informational dialog, not fake feature toggles.
- Inspected 5.3.3 fragment_profile variants res/DU.xml and res/aj1.xml,
  profile_item_layout res/mQ.xml, discover_more_apps_layout res/7U.xml and
  jg3.onViewCreated(View,Bundle), which has one return and receives the
  installed native hierarchy in p1. New independent default-on
  AccountLayoutPatch injects AccountLayout69.install at that return only.
- Existing native ConstraintLayout hierarchy and all native data binding,
  row/view identities, click handlers, authentication/guest availability,
  account edit, QR, notification/subscription/download/list/settings/help,
  share, Discover and logout routes stay native. Adjust existing margins,
  padding, minimum row height, background and icons. Group corners follow
  visible native rows; 1dp separation. Profile surface follows native avatar
  bounds. New row uses generated ID and validated parent/constraint chain;
  restore help's original anchor on failure. Discover retains native labels
  and CardView destination; its three decorative promo logos are replaced
  visually by one outline grid. No reparenting, network, storage, database,
  download engine, settings behavior or changes to existing patches.
- Native scrolling/navigation capsule and version label unchanged. RTL
  relative margins/compound drawables and direction-aware chevron, localized
  new entry (Arabic/English). Layout works on both tablet and phone with no
  artificial maximum width; actual orientation/font scaling testing pending.
  One local layout listener invalidates profile surface and updates group
  corners only when visibility changes. No polling.
- Test actual device: compare account page in Arabic/English, landscape/
  portrait, long username, signed-in/guest, logout/login/QR/edit, every
  original row and return, share/Discover, scroll to version/capsule, new
  Morphe dialog, rotation and repeated visits (no duplicate row). If error
  send screenshot and Account69 log. Local APK static checks, Java mock
  compile/lifecycle test (row order, native callback, localized dialog,
  visibility and idempotence), and isolated git script checks passed.
  These are not an Android/Morphe build or device result.

### Stage 70a: preserve artwork quality, bound local work, prepare shared cache
- User approved $0-only, no degradation of existing image quality/downloads.
  Source inspection found sequential Stage44 matching, 2 hero and 4 episode
  workers, unbounded episode queue, full-response SharedPreferences, and
  encoded image fallback to original. No actual timing measurements yet.
- Keep exact image URL sizes (w1280 backdrop, w500 logo, w780 still, native
  original-size fallback), decode/cache limits, original native placeholder,
  playback, download pipeline and Stage65 offline artwork files. Do not touch
  the native Cinemana cache. Avoid changing image quality while measuring.
- EpisodeStills cancels obsolete queued tasks on recycled/rebound cards,
  uses a per-request generation and 4 active/32 pending executor. Saturation
  preserves native poster and has at most two short attached-view retries.
  No cancellation of active native download tasks. Own metadata is pruned
  every minute at most, 8 MiB approximate soft target (6 MiB after trim),
  30-day identities and 7-day metadata retention. Details refresh every
  12h; seasons retain 3h refresh. Stale successful artwork metadata may be
  used up to 7 days after transient lookup error; not used for identity
  decisions. New bounded Stage70 metadata/image elapsed/size log messages
  omit titles, account data, URLs and credentials. All earlier hooks intact.
- Prepared optional TmdbRemote70 client and services/tmdb-cache Worker/D1
  schema, Node tests, manual GitHub Actions deploy workflow. ENDPOINT intentionally
  empty until owner sets up a Free account/valid API token and accepts terms.
  While empty, existing TMDb direct path remains active and old credential
  remains in the pre-existing source; no new credential added. Stage70b must
  verify the live Worker then set the public URL and remove the embedded key.
  No claim of deployment or capacity/latency measurement.
- Worker validates route/parameters, projects image refs and matching fields,
  caches verified IMDb/title-year fast paths and bundles details + season.
  Complicated cases use existing conservative Java matching on cached
  allowlisted lookup responses. Local-first; errors never require paid plan.
  Cap upstream misses 5,000/day and 240/minute; indexed cache, expiry, bounded
  six-hour cleanup, per-isolate coalescing (not global guarantee). URL/path
  validation, no binary image or account/token data storage. Worker Free cap
  100k req/day; D1 Free 5M rows read/100k written per day/500MB per DB.
  Actual usage, regional latency and TMDb terms must be verified; no
  provider is guaranteed free/available forever. See service README.
- Local tests: Java stub compile and actual bounded queue fixture, Node
  route/projection/identity/cache/budget fixtures, shell diff checks. Android
  build and device test pending. Test cold/warm pages, fast scrolling,
  backdrop/clear logo/episode images, offline downloaded episodes, stage68
  completed downloads, and Stage69 account layout. Send Stage70 timing log.

### Stage 70b: guarded activation of deployed free metadata cache
- Owner reported successful deployment after correcting the UTC compatibility
  date. Live /health returned 200, but initial lookup and bundles returned
  503. The owner verified the same GitHub secret (HTTP 200); an isolated
  free Cloudflare probe returned 200 with manual redirects in 58ms and an
  immediate redirect error using production options. The temporary probe
  was removed successfully. Worker now uses redirect=manual, rejects any
  3xx response and never forwards authorization across redirects. No new
  persistent service, paid resource or quota change.
- Activation script only commits after live health, known title identity,
  backdrop/logo, episode stills, repeated bundle consistency and direct lookup
  pass. Exact Stage70a file hashes and clean main required. Existing Worker
  compatibility date fix and release metadata preserved.
- Endpoint enabled, old embedded TMDb credential removed. Local-first metadata,
  stale artwork, image bytes/CDN sizing, Stage65 persistent offline artwork
  and native Cinemana fallback stay unchanged. A cache service outage means
  uncached optional TMDb artwork may temporarily fall back to native artwork;
  no direct embedded-key fallback. Lookup/bundle read ceilings allow for cold
  upstream fetches; warm response speed still needs real device measurement.
- Keep the account on Free; quotas cannot guarantee unlimited public demand.
  Before public release, verify TMDb licensing/attribution and old build/key
  rotation impact. Test cold/warm series, logo/backdrop/stills, offline
  completed episodes, active downloads and Stage68/69 regression. No claim
  that Morphe CI or Android device tests have been completed.

### Stage 71: repair account screen VerifyError
- Stage70b live server preflight and linking passed on the owner's Termux
  (all HTTP 200; initial bundle 1.417s, repeated 0.381s). User then reported
  account crashes. Two OEM Android 14 crash files show the same verifier
  rejection in jg3.onViewCreated, not a TMDb network or Java styling error.
- Original 5.3.3 method: 4 registers, p1=v2. invoke-super at code unit 5
  consumes View before move-result-object at unit 11 overwrites it. Final
  iget-object v2 is xv2, so old Stage69 return-time call is invalid.
  New injection at instruction index 3 directly after super and before
  binding access; guard exact register and opcode sequence. No new locals.
  Preserve native version postValue and all UI logic.
- Source inspection and original APK register fixture plus Git script tests.
  Android/Morphe build and device verification still required. Open account
  repeatedly, check original account actions and Morphe row, navigate away
  and return. Stage70b server/cache, download and playback untouched.

### Stage 72: subscription icon only
- User clarified that subscriptions follow series, not paid services.
  AccountLayout69 Symbol case 1 now draws a rounded television screen with
  two feet using the same outline stroke, color and dimensions. Only that
  symbol changed; native subscription action and all other icons untouched.
- Static diff and isolated Git script checks; visual device check pending.

### Stage 73: isolated artwork recovery and faster shared bundles
- Device log 07:09:33: 3 successful bundles (1036/1074/1246ms),
  one season lookup 653ms, 26 image transfers 100–787ms (mean 314ms).
  Revisited pages had no new transfer logs. Initial reported all-artwork
  outage was not captured. Found global 30s Android retry gate on ANY
  exception; removed it, not proof that it was the sole cause.
- Limit failure cooldown to the exact remote request (2s; explicit HTTP
  429 60s), monotonic clock, bounded 128 entries. Other titles and local
  cache remain usable. Stop repeated network lookups after a failed
  lookup within the same resolution; incomplete results are not cached
  as absent. Exact matching, TTLs, eviction, URLs and image decode
  dimensions remain unchanged.
- Visible backdrop/logo/episode requests retry transient failures at
  most twice (2.5s/6s), guarded by view attachment and generation.
  Keep native/previous usable artwork on retry, no perpetual request
  loop. Existing episode executor bounds remain. Stage73 diagnostic
  failure and local image timing events omit titles, URLs and secrets.
- Worker caches only complete verified bundles at the same edge for
  300s, using canonical validated queries. Partial responses and errors
  are never edge-cached; D1 remains authoritative. No additional
  service, paid resource, upstream allowance or schedule changes.
  Deploy existing free cache workflow on latest main to enable edge
  speedup; Android recovery works with the old Worker too.
- Playback, actual download pipeline, completed download protection,
  on-disk Stage65 offline artwork layout and all other patches untouched.
  Shared metadata resolver also handles optional download thumbnails
  but no media file downloads are routed through the Worker.
- Worker tests (8) passed including canonical warm hits with zero
  D1/upstream reads, partial recovery, old matching and quota guards.
  Static Java review and isolated git patch checks only; Android
  compile/device timing and real failure recovery pending.

### Stage 74: automatic free cache deployment
- Owner requested automatic deployment on server changes only. Existing
  deploy workflow now runs on main pushes that change server files (not
  Markdown) or the deploy workflow itself (including this setup commit).
  Android-only and release metadata pushes do not trigger deployment.
  Manual main dispatch retains explicit Free confirmation; no PR trigger.
- Reuse the existing environment, secrets, Free account, Worker, D1 ID,
  schema initialization, test gate, concurrency and standard runner.
  No new resources, plan changes or schedules. Public repository standard
  Actions runners are free; Cloudflare Free limits still apply. Existing
  environment protection rules may require owner approval if configured.
- No Android code, image sizes, download or cache logic changes. Local
  workflow structure and Git script tests; actual Actions run pending.

### Stage 75: restore native comments entry
- Owner confirmed Show Comments is hidden in both stock and modified APKs.
- Stock/modified kl1.i visibility binding is identical; its unique
  VideoModel.showComments read is replaced only in the detail binding's
  loaded-model branch with a temporary true value. Original model state,
  initial loading/null branch, text, layout anchor and native click remain.
- Verified selector 6 runs the native d15.n() navigation with VideoIDArg.
  No service endpoints, login/auth behavior, artwork, cache, downloads,
  other buttons or deployment workflow changed. Backend availability and
  Android build/device tests remain pending.

### Stage 75 follow-up: modern settings UI, native comments restored to hidden
- Owner confirmed comments are permanently disabled at the server, so the
  earlier Stage75 visibility override is removed exactly; no deletion of native
  classes, model fields, navigation or backend code.
- New default-on independently selectable Modern settings and subscriptions
  patch. Strict fragment and dialog call sites for Cinemana 5.3.3. Preserve
  native views/handlers and original option sets; use grouped surfaces, outline
  icons, larger row text, compact tablet label/value alignment, native chips and
  switches, subtitle preview, and a single-column form with native validation.
- Native selection/confirmation/color dialogs receive a rounded surface only;
  no custom dialogs, no substituted choices, no mock slider in place of actual
  selection controls. Larger 104x156dp tablet / 84x126dp phone subscription
  posters compared with the 60x90dp notifications; preserve original image URL,
  title/category, click path and adapter. Keep original layout if validation fails.
- No settings for login, staff, discover, player, other pages, downloads, artwork
  quality, local/shared cache, CI workflow or Cloudflare. Static inspection and
  local script tests only; Android compile and real device layout/function tests
  pending release. No Worker redeploy needed.

### Stage 76 — minimal interface polish
- Default-on independently selectable patch. Scope: original 5.3.3 four
  fragment overrides, SettingsActivity final return, native logout show call.
  Empty bell/TV/bookmark symbols are drawn within original image bounds;
  original empty visibility, text, layout, content descriptions and bindings
  remain. Error text/retry button appearance only, no status/progress changes.
- Settings toolbar adopts the Stage75 light/dark palette, retains native title,
  navigation icon and listeners. Native logout retains original prompt, confirm
  and cancel; rounded window surface retains original insets.
- Only advanced search filter headings and native MaterialButton corners;
  no main search change, no field replacement, no picker/slider change.
- No changes to previous patch code or release metadata, no new server work.
  Original APK static inspection and script tests performed; on-device verify
  RTL/LTR, dark/light, portrait/landscape, narrow screens, empty/populated/error
  states, retry action, filter clear/apply and native logout cancel/confirm.
  Android release build and installation remain pending.

### Stage 77 — modern menus and landscape filters
- New independent default-on Modern menus and landscape filters patch. Approved
  mockup 3: original year NumberPickers start-side, category/rating/staff in
  three rows opposite, apply button below. RTL/LTR naturally mirror. On suitable
  landscape tablets place existing children using verified ConstraintLayout
  anchors; no reparenting or replacements. Snapshot original layout parameters
  and backgrounds, restore for compact/portrait/large font or errors. Native
  scrollbar remains when height is insufficient; original picker/slider
  behavior, keyboard, validation and state unchanged.
- Scope remaining app settings/list confirmation dialogs (lb.t, sf4.invoke,
  ux4.invoke), category PowerSpinner popup, native detail-origin bottom list
  surface and handle, loading indicator tint only (notifications, subscriptions,
  list details, search and filter). No changes to global dialogs, download/cast
  bottom sheets, progress logic, animation implementation or navigation.
- Native Toast appearance only when Android exposes original toast view (API
  <30), scoped to known UI source call stack. Android 30+ system text toasts
  remain deliberately native; no custom toast, overlay or background work.
- Static checks: original landscape/portrait filter XML IDs, native dex hook
  signatures/registers/terminal dialog calls, both detail sheet constructors,
  popup and toast receiver registers, and 49 responsive geometry combinations.
  Script tested in local Git clone; CI build, patching, layout/keyboard,
  filter values, popup/dismiss, selection, login state, old patches and real
  Android device tests remain pending. No server redeploy required.

### Stage 77b — landscape filter activation and diagnostics
- APK v1.46.0 verified Stage77 bytecode invokes installed. Live logs showed
  no UI77 errors but could not prove visual appearance; initial filter gate
  silently rejected dimensions/structure. Do not claim exact cause without
  device measurements. Improve attach timing, root lookup, landscape/tablet
  qualification, and scoped native sheet width. 600dp minimum actual filter
  content; keep native layout on small/portrait/large-type devices. Restore
  original width/params if fallback or an exception.
- Log fixed UI77b events and dimensions only, including filter split applied,
  native mode, compact, verification/fallback, category popup, detail sheet,
  dialog and progress. No user data, network, cache, download paths or secrets.
  No change to native toast policy.
- Verify via release/build, landscape filter and existing controls, keyboard,
  rotate, then export live log while running. Source-only script test and
  geometry checks; cannot exercise Android runtime here. No server deploy.

### Stage 78 — persistent diagnostics and manual export
- Existing live report contained only the newest process startup, losing previous
  filter tests after restart. Preserve a separate rolling private journal
  (two 256 KiB files, 128-event bounded queue, background one-second flush).
  Keep the legacy live file and crash handler; capture a bounded last-fatal
  stack separately. Activity lifecycle, configuration, Stage77 hook entry,
  existing patch events, download queue/UI events, cache timings, and native
  warning/error categories and stack frames share timestamps and PID.
- Morphe settings now exports a uniquely named diagnostic report on demand
  to Downloads/Cinemana-Morphe. No upload, new permissions, server, cache,
  download behavior or UI redesign. Native raw SDK bodies excluded from new
  report, common credentials redacted; not a guarantee of anonymous data.
  Abrupt termination may lose the latest unflushed second; app data erasure
  removes history. Native OS restrictions still apply.
- Device/CI verification pending; test export after opening filters, then
  relaunch and export again. Confirm previous PID and UI77_HOOK/UI77b events.

### Stage 79 — accessible landscape filter styling
- Stage78 reports prove native hook and resource/constraint structure work:
  tablet 1155x680dp, scroll 1155x624dp, fontScale=1.25 triggered the old
  >1.2 fallback. Owner temporarily reduced font and confirmed split layout
  appeared, but visuals were insufficiently modern. Do not change system font.
- Size typography in sp and derive minimum field/label/row heights from scaled
  fonts; allow scroll on compact height. Only use native fallback when
  portrait/non-tablet or actual available width cannot accommodate the controls.
- Refine panel outlines, typography, rounded fields, header, blue apply button,
  slider tints/value/range and year wheel center highlight using reversible
  native visual properties. Keep the exact native picker, slider, category,
  text input, IDs, callbacks and selection. Native wheel still draws/scrolls
  its own items; this is a styled native approximation, not a custom wheel.
- Stage79 diagnostics record applied properties and measured font/row. Verify
  at original 125% font, RTL, portrait, slider values, clear/apply, keyboard,
  and sheet reopening. Source/static checks only; device CI pending.

### Stage 80 — filter apply button and year gesture travel
- Owner screenshot showed Stage79 filter split at enlarged font, with the
  original MaterialButton text clipped. Keep the native button and action;
  allocate at least 64dp or scaled text plus 30dp, remove native vertical
  insets only on the verified landscape filter button, and center the text
  with explicit safe vertical padding. Restore original properties on fallback.
- Reduce native NumberPicker measured height/selector travel from minimum
  180dp to 126dp (30% shorter), scaling upwards for large text to preserve
  three legible slots. Tune visual selection highlight accordingly. No private
  fling/scroller manipulation, listener changes, value limits or callback
  changes. Gestural feel is a device-test target, not a measured 30% FPS gain.
- Record actual button font/padding/height and wheel geometry in diagnostic
  report. Test at owner's 125% system font, apply/clear, picker movement and
  portrait fallback. No server, download, cache or unrelated UI changes.

### Stage 81 — artwork latency and verified identity reuse
- UI requests season=0 for identity/detail; visible episodes request their
  own season concurrently after verified identity is ready. The native
  download artwork method and its full-bundle default remain unchanged.
- Warm only the opened details page, using the shared single-flight; bound
  queues, cancel old hero/logo/card consumers on recycling or detach without
  interrupting a shared network request. Offscreen episode cards wait for
  visibility. Serve usable stale metadata for up to the existing 7-day
  limit while one background refresh per route runs; capped retries.
- Retain original TMDb CDN URLs and widths, decoder, Arabic/English logo
  order, memory/disk limits and existing local metadata cache. No image
  proxy, new paid resources, native download or matching changes.
- In the existing D1 cache, reuse only a verified IMDb-to-TMDb identity keyed
  by media type and IMDb ID, using the existing 30-day identity lifetime.
  Unverified/ambiguous results still follow the same original search rules.
  Free upstream budget and automatic deploy workflow are unchanged.
- Record actual display, metadata, image and decode timing in persistent
  diagnostics; route high-volume artwork logs away from the on-screen debug
  view to avoid unnecessary UI work. No extra user-visible controls.
- Tests: 10 Worker unit tests, Java syntax parsing, queue cancellation and
  unchanged download/decoder/matching/URL checks. Android build and device
  performance still need validation. The split can add a season request
  round trip on a completely cold title; measure hero and stills separately.

### Stage 82 — adaptive story height
- Keep the current native story source and story selection/rebind behavior.
- Empty and whitespace-only stories are GONE, including their parent margin;
  visibility is restored when a nonempty story arrives.
- One, two or three lines use the actual natural TextView height, including
  font scaling, wrapped Arabic/BiDi text and existing line spacing.
- More than three lines preserve the existing collapsed height, fade mask,
  tap to expand/collapse behavior and font/style. No unrelated view sizing
  or action changes. No new server requests, artwork or download changes.
- Test empty, whitespace, short and long stories, including changing from
  empty to nonempty and back, then confirm on the actual Android device.

### Stage 83 — continue watching (landscape tablets)

- Add a local, horizontal 16:9 Continue watching shelf after the existing
  home slider indicators, before API rows, only when native partial
  progress can be verified. No native home adapter/API changes.
- Observe the native player progress save (q10.v); retain only bounded
  recency keys (maximum 24 series/movie identities), scoped to the
  signed-in account hash. Reset on observed account change/logout.
  Positions, watched status and title/duration come from original Room
  DAOs; never write the native progress or download databases.
- No import of previous unscoped history: works appear after playback
  with this stage. No cross-device sync, no server or paid service.
- Home opens the exact native episode through vt1.P/native details
  fetch and player launch. Uses original native artwork (not a guaranteed
  TMDb episode still), and no copied media stream URL or quality.
- Existing details primary button only: native partial episode gets
  Continue watching; completed episode may use a verified consecutive
  next episode in native list; if missing/ambiguous, leave Watch now.
  Exact selection is delegated to native d15.l2, and direct episode
  controls, autoplay, downloads, cache, and details geometry are untouched.
- Compatibility: 5.3.3 native descriptors; Android patch/build and
  real playback, account change, scroll and download regression tests
  pending on device. Test both landscape orientations, completed movie,
  same/different episode, next season, relaunch, and fresh account.
- Local verification: compiled the new Java classes against minimal API
  stubs; pure policy tests passed (duration, watched, 95%, exact grouping
  and next-episode ranking). Original APK native save/DAO/navigation
  signatures checked. This is not an Android build or a device test.

### Stage 84 — unified settings foundation and working preferences

- Remove the additional account Morphe settings row; preserve the native
  account settings row and unchanged settings navigation. Minimal account
  patch depends on Modern settings and subscriptions to keep the unified
  entry available. No changes to share/discover, account actions or login.
- Add four grouped customization routes to the verified native settings
  list. Native General, Filter and Subtitles retain all original controls,
  values and callbacks. New routes use a separate scrollable settings dialog
  with a sidebar on wide landscape screens; compact screens use stacked
  navigation. This is a safe native-first foundation, not a complete theme engine.
- Local preferences in a separate morphe_settings84 file: swipe on/off by
  side, boost and automatic brightness, separate swipe sensitivity, edge
  margin, hold speed, initial season download quality, Arabic/English logo
  preference, and home Continue watching shelf visibility. Old behavior is
  the default; only installed corresponding feature patches respond.
- Do not auto-start downloads, modify queue concurrency or delay, write native
  preferences, progress or download databases, change artwork quality, matching
  or remote cache. Logo choice retains both languages and current CDN sizes.
  Shelf hiding does not erase progress/index or change the details action.
- Move existing diagnostics export to Advanced and add reset for this
  preference file only. No server changes. Repeat player gesture, hold release,
  actual quality confirmation, home shelf, native settings and account tests
  on device; Android build and device verification still pending.
- Deferred: full application themes/accent, adjustable layouts, runtime
  resource-patch switches, playback/individual download default quality,
  cache management, backup/import and queue persistence.
- Local verification: parsed all nine changed Java sources with JDK compiler
  parser; compiled and exercised preference defaults, bounded validation,
  update and reset against an in-memory SharedPreferences stub. These are
  not Android compilation or hardware tests.

### Stage 85 — appearance customization

- Add three routes to unified settings: appearance, interface, player.
  Current palette/default sizes remain unchanged. AMOLED, Graphite and Light
  recolor modernized surfaces (account, modern settings and menus/filters).
  Native app appearance remains controlled by native General; player and hero
  overlays remain dark for video/text contrast. Custom HEX accent preview,
  independent player accent, and reset use local Preferences84 storage.
- Font choices 90/100/110/115% are relative to the existing system font.
  Verified original r9.attachBaseContext delegates first then calls Activity
  with p1; a guarded context wrapper applies fontScale only to Cinemana.
  Never writes Settings.System, changes device configuration or calls
  Resources.updateConfiguration. At 100% original context returned untouched.
- Adjust patch-owned card radius, home posters and banner, landscape category
  works spans, floating navigation opacity/size and corresponding safe insets,
  story collapsed lines (2/3/5/full), episode cards and patch-owned fades.
  Empty and short story handling retained. Core playback/download controls
  stay native; optional player shortcuts can be hidden, native player/quality
  menus are selectable using existing verified fallbacks.
- Restart app to apply appearance; no changes to TMDb/cache/server, artwork
  sizes, download queue or playback logic. No paid service. No new patch count.
- Local Java syntax and default policy checks plus script apply checks;
  Android CI and real device tests required, especially font, dialogs,
  nondefault layouts and optional controls.

### Stage 86 — unified settings completion (safe scope)

- Native General, Filter and Subtitles remain unchanged and first. Consolidate
  seven customization sections into five: appearance, player, downloads,
  artwork/cache, advanced. Keep existing stored options and defaults; previous
  modern/native menu selections remain under compatibility, not duplicated.
- Expose native autoplay and preferred playback resolution using only exact
  verified native keys: APK 5.3.3 df3.a/ff3, CinemanaPlayerView.i/y and
  CinemanaPlayerControllerView.p/b. Native defaults are true/240p; the original
  player selects available resolution and remembers subsequent manual choices.
  Do not store/copy quality URLs, force playback, or add another autoplay engine.
- Add opt-in download quality highlight for existing landscape tablet
  individual movie/episode menu, and optional last manually confirmed quality
  memory shared with season picker. Preserve confirmation, original available
  quality checks and fallback, existing scheduler, native callbacks, queues,
  concurrency, transfer and completed-file protections. Preference save failure
  must never disrupt original download callback or scheduler.
- Hold-speed switch, floating navigation switch (native bar restored when off),
  optional detail hero TMDb backdrop/logo/episode stills with original poster/
  title fallback. Enable by default. Download artwork fetch unchanged. No
  change to CDN paths, resolution, matching or external cache.
- Local temporary image cache size and explicit clear limited to exact
  tmdb34_ SHA-256 files and patch bitmap memory; concurrent tasks may refill.
  Last opened detail title local artwork refresh: retain verified identity,
  expire only its detail and season response entries. Requires saved identity;
  reopen details; shared cache may remain stale until TTL. No remote deletion,
  no admin endpoint and no credentials. Native cache and downloaded files untouched.
- Validated, bounded versioned text backup of patch settings (including themes):
  clipboard export/paste import, all values validated before a single editor
  apply; native/account/progress/download/cache data excluded. Per-section and
  whole patch reset preserve other native settings. No new service or plan.
- Do not force automatic download start, modify player lock gesture semantics,
  rewrite native screens for full-app themes, or add speculative controls.
- Local verification: Java source parse, in-memory SharedPreferences tests of
  defaults, native key isolation, quality memory, backup roundtrip, invalid
  import atomicity and per-section reset; script apply/repeat checks. Android
  CI and on-device playback, download and UI verification still required.


## Stage 87 — app-wide semantic themes and settings UX (prepared; not device verified)
- User reports Stage86 themes affect patch settings only, and preview poor.
  LocalPlayr source reviewed for theme tokens, live previews, grouped controls,
  independent player accent and gesture-side swapping.
- Central Theme87 and ThemeTable87: Android 11+ scoped resource loader for
  original APK's backgroundTint, bigStone, cardBackgroundColor, colorAccent,
  colorAccentAlt, colorPrimary, colorPrimaryDark, colorPrimaryTransparent,
  grayContrast, primaryTextColor, secondaryTextColor and tabsBackground.
  Uses installed resource IDs/name validation, default and night configs,
  resource-resolution verification, safe provider clearing and diagnostic log.
  No system settings writes, no arbitrary view-tree recolor.
- Original, AMOLED, Graphite, Light, Dark, System; previous theme IDs stable.
  Custom accents use contrast correction for non-original palettes. Live
  settings mini-preview, circular swatches, HEX entry, grouped advanced
  sizing/player controls and independent player accent. Added gesture swap
  preference with default off and backup/reset support.
- Patch panels (download labels/chrome only, lists, notifications, episodes,
  continue watching, quality popup, floating navigation) use shared palette.
  Cinematic art/video overlay remains dark for readability. Explicit color
  literals and third-party UI may still need individual audit. Existing
  native views may need reopening, app restart recommended.
- Preserved native settings, image CDN/quality, TMDb cache, matching,
  download scheduler/transfer and all prior preference IDs/defaults.
  No server deploy, subscription or new cost.
- Local checks: parse 15 Java sources; Stage86 preference/backup tests;
  theme IDs and gesture swap roundtrip; generated resource table binary
  structure and 12 IDs in default/night configs. These are not Android
  runtime tests. Full CI build and device checks required, notably actual
  native ResourcesLoader resolution, contrast, theme switching/restart and
  all previous settings. Other candidate settings (default playback speed,
  redesigned subtitle preview, file-backed backup) deferred until safe hooks.


## Stage 88 — locale-safe theming, restart control and settings dialogs
- Stage87 report (API 34): Theme87 native 12 colors across new process;
  English after theme switch regardless of native Arabic selection.
  Original APK confirms native locale setup by uj2.a/b, df3.a, and
  AppCompat delegate aa.e. Stage87 override of uiMode with fresh Configuration
  could discard delegated app locale. No override for color modes anymore.
  Font-only delta carries explicit LocaleList and layout direction; if native
  base locale differs from exact ar/en stored preference, repair context
  only. Keep original native preferences and system locale untouched.
  Validate locale list and settings_txt across native color provider apply;
  clear provider on mismatch and log diagnostic.
- New SettingsDialog88 uses theme palette, scrollable custom surface,
  text/checked rows, cancel/select/confirm callbacks and input validation.
  All eight patch-owned AlertDialog builders migrated. Native verified
  General/subtitle/confirmation dialog hooks style title/message/buttons
  without changing their native listeners, picker or data.
- Accent propagation: explicit selected chip container, action/filter
  buttons with readable foreground, detail play icon, checked native
  navigation tint (verified px2 methods, preserve unchecked/disabled states
  and rollback on failure), patch switch track, dialog chrome and ripple.
  Hardcoded cinematic contrasts and third-party surfaces remain untouched.
- Restart88 compares UI preference snapshot and tracks any partial application
  to new activities. Offer Restart/Later once per dirty sequence; persistent
  in-session banner, cancellation leaves pending. Relaunch same-package
  launcher task (NEW_TASK | CLEAR_TASK); never force-stop, kill process or
  stop background service. Native locale and appearance applied on new
  activities; current UI preview updates immediately. Actual full-process
  relaunch is not forced: manual close/reopen remains fallback if necessary.
- Static audit: all 39 patch options have runtime source consumers. Existing
  preference schema, native playback settings, transfer logic, image quality,
  caching and server preserved. No need for server deploy.
- Local tests: Java syntax parse of 11 changed files; stub-backed preference,
  locale ordering / ar-en recovery, restart later/invalid package / successful
  task relaunch / partially-applied revert cases; download preference isolation
  and Stage86 backup tests. No Android SDK/emulator/device available; CI and
  real tablet verification still required, not a guarantee for every surface.

## Stage 89 — unified color identity and Material You

- Replaces free-form HEX and the separate player accent picker with a shared
  identity choice: Original and LocalPlayr's seven fixed swatches (Purple,
  Red, Blue, Teal, Gold, Pink, Cyan). Old non-preset RGB values safely resolve
  to Original; legacy player accent keys still parse in backups but no longer
  recolor the player independently. Existing theme-mode IDs are unchanged.
- Android 12+ optional Material You uses the OS wallpaper-generated accent
  family, with light/dark tone selection; falls back to Original if the Android
  system entries are absent. No system settings or wallpaper changes. It is
  not a conversion of the original application to Material3/Compose.
- Central role palette adds low-saturation brand tint to backgrounds, panels,
  lines, chips and selections; preserves neutral text, OLED pure-black base,
  and readable foreground colors. Patch preview and player accent share the
  policy. Native 5.3.3 overlay adds five verified gradientShade2–6 resources
  (original alpha stops preserved) to the existing semantic surface/primary
  map; Stage88 locale/color-resolution validation and safe restart retained.
- Verified TabLayout selected label/indicator for search, category works and
  seasons, native player SeekBar progress/thumb, profile/settings backgrounds,
  existing modern filters/menus, playback gesture, hold speed, and formerly
  fixed purple speed-ruler fills use the chosen identity. Preserve native
  callbacks, playback, download status/error colors, artwork quality, cache
  and server. Do not globally recolor arbitrary drawables, logos, raw white
  or black, third-party surfaces, subtitle colors or error/warning indicators.
- Theme preview applies immediately; original APK views require Stage88 task
  restart/reopen. Wallpaper-derived colors refresh on application of palette.
  Android 11+ native color overlay has its existing original-color fallback.
  Full native UI coverage and locale safety need on-device confirmation;
  no promise that every hardcoded native bitmap or SDK control is themed.
- Local Java syntax parse and stub JVM tests: preset validation, legacy
  import, dynamic tone/fallback, light/dark contrast, AMOLED black, existing
  backup/download preference isolation, resource table generation.
  These are not a full Android build or a real-device test.

## Stage 90 — account-style settings and editable seek choices

- Reuses AccountLayout69 outline drawable for the unified settings categories,
  navigation and chevrons, without icon backgrounds or Unicode category glyphs.
  Existing native rows, settings and actions remain in place.
- Player and gestures > Playback > Seek interval choices: add/remove seconds
  from 1 to 60, up to 12 distinct choices, with at least one retained. The
  sorted draft saves only on confirmation; cancel leaves preferences intact.
  Default list stays 5/10/15/20/25/30/45/60. The native General settings
  dialog selects the actual active interval; if its active value is removed
  from the custom list, keep it visible until a different interval is chosen.
- Verified original APK jb.Z constructs a List<Integer> then reads rb.l()
  (native seekPeriod); ib.onClick gets the selected list element and jb$a
  forwards it through ob to n24.m(int,...). Inject only a guarded replacement
  of the offered list before label generation, not the playback or database
  setter. No custom seek duration writes to native preferences.
- Two bounded masks stored atomically in existing patch preferences; backup,
  import validation and player section reset integrated. Other numeric lists
  unchanged (resolution availability, font, gesture speed/sensitivity).
- JVM stub tests passed: defaults, sorted add/remove, min/max, invalid
  import atomicity, current-value preservation, backup round-trip, native
  preference isolation, Stage86/89 regression. Java syntax checked; actual
  Android build and device UI/seek test still needed. No service changes.

## Stage 91 — synchronize native and modern player seek lists

- User's Stage90 v1.54.0 APK and screenshots confirm custom choices are stored
  but player seek submenu still uses original constants. APK disassembly proves
  jb.Z already uses SeekChoices90; ld3.invoke independently builds eight native
  rows via ed3.e. Replace only that verified block, with the existing bounded
  choice policy and direct player's context. Both native fallback and modern
  menu consume the same native rows. Retain user's chosen interval until
  changed; for 3/5/10 with active 15, show 3/5/10/15 until selecting another.
- Keep original labels, callbacks (ed3$e -> u10 -> n24.m), and selection
  persistence. CinemanaPlayerView.m uses q10.n() * 1000 for actual seeking.
  Mark selected row (stock ed3.e sets pl4.e=false unconditionally) via native
  q10.n(). No new seek or database implementation.
- Audit related options: all visible player/appearance/download/artwork
  preference paths have consumers; legacy PLAYER_ACCENT intentionally ignored
  since Stage89. Correct player menu/shortcut/HUD locale lookup to activity
  locales, not system defaults; clear menu keepalive on detach. Clarify seek
  editor help text and RTL range. Autoplay default and callbacks verified
  against original native getter; no change. No server/deployment required.
- Original and provided modified APK register/instruction checks passed,
  Java syntax checks and stub JVM tests passed; full patch/Android build and
  actual tablet tests still required. No download, quality, cache, or UI
  redesign changes.

## Stage 92 — modern subtitles and isolated player overlays

- Direct CC and player settings use a compact bottom-left, scrollable panel with
  native language/font-size choices, toggle, native informational note and
  From File callback. Selected row follows native parent label. Reuse existing
  modern menu styling and accent, radius, locale, original fallback. No
  hardcoded language choices or subtitle preference/renderer changes.
- Guard native A(I) at its setSeekString call. Separate non-touchable HUD uses
  native configured interval, local 1s burst accumulation, physical side,
  outward chevron transition, no circle; honor animation speed preference.
  Keep original A(I) animation and its playback start/end callbacks intact.
  Signed count represents requested seek increments (native player clamps
  actual position at media boundaries).
- Guard native B()/j() episode panel open/toggle. Hide overlapping stock
  controls and added shortcuts while native q10.D is true; restore saved
  presentation/interaction state on close or detach. Keep season selection,
  list and original episode actions; no changes to playback/download state.
- Original and user modified APK instruction/register checks and JVM visual
  burst tests passed; changed Java syntax parsed. CI compilation and physical
  device testing still needed. No service, cache, artwork, download, or
  theme engine changes.

## Stage 100: individual direct downloads, optional automatic quality, waiting queue
- See [DOWNLOAD_STAGE100.md](DOWNLOAD_STAGE100.md). Reuse Stage 98 native
  repository and scheduler for verified clicked episode arrows. Optional
  exact preferred quality without menu (off by default), and local waiting
  intents restored paused per authenticated account. Native record/file
  protection preserved; explicit resume, no long-press actions or new services.
  Source and local policy tests only; Android/device verification pending.

## Stage 101: native download states and subtitle download settings

- Shared native queue snapshot, real waiting labels, active-first presentation,
  and native-aware patch scheduling; recovered journal intents yield to
  exact native IDs without deleting files or tasks.
- Download subtitle language (all / Arabic / English) and separate subtitle
  completion notification switch; original default behavior retained.
- No playback, artwork, identity/theme, server, or build-workflow changes.
  Local policy and source syntax checks passed; Android verification pending.
  See [DOWNLOAD_STAGE101.md](DOWNLOAD_STAGE101.md).

## Stage 102: custom download wait and one-tap subtitle visibility

- Native subtitle switch reads real SubtitleView visibility and calls the
  original handler once, then refreshes asynchronously saved labels without
  replaying the command.
- Download queue interval switch and editable 1–60 second choices; default
  5s, disabled = no extra timer. Native readiness, slot cap, queue journal,
  direct downloads and downloaded subtitle preferences unchanged.
- Local JVM and regression checks passed; Android APK/device verification
  pending. See [DOWNLOAD_PLAYER_STAGE102.md](DOWNLOAD_PLAYER_STAGE102.md).

## Stage 103: tablet landscape queue dashboard

- Recycled split queue panels, live read-only native byte-rate/ETA estimates,
  grouped states, stale-data notice, dynamic batch controls and themed cancel.
- Existing transfers, queue journal, wait settings and subtitle policies are
  unchanged. See [DOWNLOAD_QUEUE_STAGE103.md](DOWNLOAD_QUEUE_STAGE103.md).

## Stage 104: fix queue-wide pause/resume action

- Stage 103 screenshot showed Pause all disabled with three active transfers
  and one waiting. Both button availability and bulk dispatch selected the
  inverse target (paused == pause). Use the same corrected predicate
  (paused != pause) in both locations: pause unpaused items, resume held items.
- Existing freshness, command cooldown, account/identity, pending/cancelling
  guards and per-item native calls remain unchanged. No layout, scheduler,
  data, playback, artwork, or theme changes. Local truth-table and patch
  application checks; on-device pause/resume confirmation still required.

## Stage 105: Astra identity

- Original name and icon stay intact. Theme-colored Astra/أسترا suffix only
  on exact native branded main toolbar titles, with a full-width capsule.
- Preserve raw native navigation title, other destination titles and Stage 95
  foreground visibility ownership. Existing hidden Home toolbar remains hidden.
- See [ASTRA_IDENTITY_STAGE105.md](ASTRA_IDENTITY_STAGE105.md). Settings,
  portrait/phone and TV support remain deferred; no service or other changes.

## Stage 106: Astra toolbar rounded to match the account cards

- Device screenshot of v1.59.0 confirms the Astra text/accent, but the bar's
  outline is rectangular. Match the profile panel's 16dp sides and 18dp
  preference-scaled radius with an explicit themed page-color gutter.
- Keep existing native branded-title scope, height, original logo and Stage 95
  visibility ownership. Restore native backgrounds, padding and tint on other
  titles. No playback, queue, images, settings, theme engine or service changes.
- See [ASTRA_TOOLBAR_STAGE106.md](ASTRA_TOOLBAR_STAGE106.md). Physical device
  validation of the corrected corners remains pending.
