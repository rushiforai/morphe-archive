# WeMuslim

`com.fyxtech.muslim`, `COMPATIBILITY_WEMUSLIM`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Added 2026-10-14 on owner request (ads, analytics, upgrade banners); restored
2026-10-19 with a native-encryption bypass. Verified against com.fyxtech.muslim 3.5.4
(versionCode 149, apkcube bundle merged, arm64-v8a only, developer signer CN=athan O=yalla,
SHA-256 5d8c442d...ee0c; first written for 3.5.0). Premium membership is server-side
(protobuf membership state and privileges from the server) and is not faked. Disable ads
answers "has AUTHORITY_TYPE_NO_ADS" (that privilege only) in the single class implementing
the kept router interface IWalletExport, for its (AuthorityType)Z and StateFlow forms: every
ad placement, the splash ad and the feed ad units consult it. In 3.5.4 the (AuthorityType)Z
form has no local register, so it is cloned with the library's
cloneMutableAndPreserveParameters first. The open-page ad gate (the instance
(LocResourceOpenPageUiModel)Z that reads "ad_new_user_first_show_days", inline in 3.5.0,
through a static ()Z helper in 3.5.4) answers false, so the launcher never waits on the ad
platform. BaseAdView/AdLoader/InterstitialAd/AppOpenAd loads are no-ops. Rewarded ads (SSV,
the free path to make-up prayers, golds and point rewards) and MobileAds.initialize are
deliberately kept; AppLovin/Pangle/Unity/Meta are GMA mediation adapters only. Disable
telemetry: Firebase Analytics/Crashlytics manifest switches, the (String, Bundle) logEvent of
the measurement client FirebaseAnalytics holds (its field type; 3.5.4 inlines
FirebaseAnalytics.logEvent into the callers), AppMeasurementSdk logs, the concrete
AppsFlyerLib subclass (start/log*/init; setCustomerIdAndLogSession only where the SDK still
has it) and Adjust initSdk/trackEvent/trackAdRevenue. Hide premium banners:
InfoStreamUnit.hasMembershipInfo() answers false (home-feed membership card) and the Me
screen's VipCardView is kept GONE.

Re-signing used to kill the app: AthanEncryption.<clinit> loads libagora-ey.so, the native
library rejects the changed signing certificate, KvInitializer dies in a background thread
with NoClassDefFoundError, and the process exits. "Fix native encryption check" skips that
initializer and replaces every Java call to its String getters with the values dumped from
the developer-signed build through the JNI methods. The library is never loaded. The k27
PKCS#8 RSA private key for the Yami mini-program signature check is deliberately omitted;
its call site returns an empty key, so Yami fails closed. The core app (prayer times, Qibla,
Quran/Hadith, ad and telemetry hooks) does not use it.
Disable ads, Disable telemetry, Hide premium banners and Hide feed clutter depend on the
bypass patch. Hide feed clutter answers false from six InfoStreamUnit accessors (LoginGuide,
Nearby, PostInfo, Store, FirstRecharge, WatchAdWinRewards), so the feed builder drops those
server units without a gap; the Ad-Free buttons, Ask AI search, Me-screen rows and bottom
navigation tabs are not InfoStream units and stay (issue #93's remaining items).
Native anti-debug markers (TracerPid/frida in libagora-ey.so, ptrace in libapminsightb.so)
are SDK self-protection and are not touched; on the Java side the signing cert is only
reported (Facebook app events, the app's SecModel log), never enforced.
WeMuslimSmokeTest asserts every hook plus the bypass. The full Morphe build was
emulator-tested 2026-10-19: the app starts, the consent flow is accepted, the home screen
renders with all navigation, the Quran opens, there are no AndroidRuntime or libc fatal
errors, and the ad and telemetry SDKs log no activity. The Yami mini-program (the path whose
RSA key is deliberately empty) was not exercised; it fails closed.

2026-11-04: updated to version 3.5.5 (versionCode 151; Play arm64 split bundle merged, same
signer). Every patch applies unchanged: WeMuslimSmokeTest green and CLI without -f applied
them. AthanEncryption is called from 16 methods, as in 3.5.4, and only through getters
with a dumped value (the patch fails on any other), and k29/k30 still equal the Firebase
project_id/google_api_key resources. The other
dumped values are stored obfuscated in libagora-ey.so, but that library is byte-identical in
3.5.4 and 3.5.5 (arm64 SHA-256 0c51b2c3...a089, both Play builds), so the dumped values still
hold. Not run on the emulator.

2026-11-07 (#135, same 3.5.5 build, still the Play latest): Hide feed clutter also drops the
AdTower unit (WatchAdTowerRewardsViewHolder, the second "Claim Rewards by Watching Ads" card
that kept showing); new opt-in "Hide activity banners" drops ActivityBanner units (event and
promo banners such as "Lucky Egg Smash"); Hide premium banners also empties
GetMembershipDiscountPopupRes.getInfosList() (the membership discount / free-trial pop-up).
(The Egg and Rebates shortcuts: see 2026-11-11 below.) Smoke test only; the units are
server-driven and may be region-gated, so they were not seen on the emulator.

2026-11-11 (#135, same 3.5.5 build): Hide activity banners also forces
LocationResourceProto$LocationConf.hasHomePopupConf / hasNewHomePopupConf / hasHomeStickyConf /
hasNewHomeStickyConf to false. Small Function1 filters (invoke-virtual on those accessors) pick the
LocationResources for the home pop-up ("SMASH & WIN") and the floating sticky icon (Smash / GIFTS),
so both placements stay empty; the only other reader is LocResourceTrack (analytics; an unmatched
conf falls through without throwing). If R8 ever inlines locationConfCase_ checks into the filters,
this silently stops working: re-check the filters on every update. Smoke test, CLI without -f and
the patched bytecode verified; not run on the emulator (server-driven).

2026-11-11 (#135, same 3.5.5 build): new opt-in "Hide shortcut promotions" (extensions/wemuslim).
HomeStreamListView.setDiscoverData(List) (kept name; the only sink of the Home/Prayer shortcut
grid, also feeding the folder dialog) first passes its list through ShortcutFilter.filterDiscover,
which rebuilds DiscoverResourceUiModelWithFolder entries by reflection (kept names) without
entries whose ResourceUiModel.getJumpUrl() (also URL-encoded inside a deep link) points at
activity.wemuapp.com/...smash-egg... ("Egg"), h5.wemuapp.com/front/ota/... ("Rebates") or
*.trip.com ("Trip."), drops a folder whose own link matches or that is left empty, and collapses
a one-child folder like the app does; on any reflection failure the list is passed on unchanged.
The link patterns are static-only (from research, not from captured server data) until confirmed
on a device: the filter logs every grid entry at debug level (tag Morphe-WeMuslim; type, id,
host/path, never the query). Smoke test, unit tests and CLI without -f verified. Owner-approved
emulator run (morphe-test, logged out): the server sent no Egg/Rebates/Trip entries even to the
control, the grid showed the app's local default tiles and the filter logged nothing, so runtime is
inconclusive and the patterns stay static-only. The /front/ota/ rule would also hide any other page
under that path; if every server entry were dropped the app shows its local default grid.

2026-11-11 (#135, same 3.5.5 build): new opt-in "Hide Ummah tab". The data class AvailableModule
(hasUmmah, hasSocial; lk0 in 3.5.5, found by its toString text "AvailableModule(hasUmmah=") gets
const/4 p1, 0x0 at the start of its <init>(ZZ)V, so hasUmmah is always false: MainActivity skips
the Ummah page and MainBottomNavigationLayout hides its nav item (tabs are matched by type, not
index). Smoke test, CLI without -f and the patched bytecode verified; on the emulator (vs a control
with only the encryption fix) the patched build launches, the Ummah tab is gone, no crash.

2026-11-26 (#135, same 3.5.5 build): new opt-in "Hide Messages tab" and "Hide Me tab extras";
bytecode only (smoke test, CLI without -f, apkanalyzer of each changed method), runtime NOT_RUN.
Messages: the bottom-bar tab model (R8 name ecc; found by its type-to-string method returning
"home"/"worship"/"ummah"/"message"/"me") has its visible flag stored false for type 3 at the end of
<init>(I)V; the layout then numbers pages by visible tabs and ignores a hidden tab's select, and the
MainActivity pager builder (anchored by the string "messageTab") no longer adds the message page
(the ArrayList.add after that string is removed), so Me keeps its index (pages are looked up by type
string). The unread dot (msgMainTabRedDotView) is forced GONE in the count setter (inline smali)
and once in the layout's binding step (extensions/wemuslim ViewHider.gone right after the dot is
read; both Messages and Me extras patches merge extensions/wemuslim). The tab-click lambda's `list.size() > 5` check only rebuilds a list that is
too long, so a four-tab list never reaches it. Me extras: FriendsNumberView, MeMainBadgeCardView and
ImportantFuncView (kept custom views of me_fragment_main) are forced GONE like VipCardView (shared
forceViewGone; MeMainBadgeCardView's constructor reuses p0, so it is hidden through ViewHider.gone
right after its super call; whether anything is constrained to vBadgeCard was not checked); the settings row, the RecyclerView menu rows, login header, prayer reminder check and
FAQ stay. New opt-in "Hide Ad-Free button": DailyGoldsView (kept FrameLayout, @id/daily_golds_view in the
Home and Prayer layouts, no branch ever hides it) is forced GONE with the same forceViewGone helper;
cost: for paying members the crown, member-detail link and Giving Box claim chip go too (the Giving Box
stays reachable through the Me row). New opt-in "Hide Me tab rows" (#135, 2026-11-27, 3.5.5 static): the Me
tab's menu rows come from one list built in the Me view model constructor (found by its router paths
me/setting + miniapp/list + wallet/donation, one ArrayList.add per row; the list is only searched by row
type; the Me binding has no Messages row); every add to the list stored in the view model's ArrayList field
except the one after "me/setting" is removed, and the login / profile header container
(CollapsingMeasureHeightConstraintLayout, only used by me_fragment_main) is forced GONE with forceViewGone, which
also keeps the collapsed header (collapsedUserLoginContainer) from ever showing. The "Log in" prompt card
(cvLoginPrompt, re-shown by account-state code) is removed from its parent in MeFragmentMainBinding's constructor
through extensions/wemuslim ViewHider.remove. It also pulls in "Hide Me tab extras". It does NOT hide VipCardView
(only "Hide premium banners" does). Cost: the toolbar keeps a status bar + 44dp spacer. A "Me tab opens
Settings" variant was assessed and not built: Settings is an Activity, tab clicks and programmatic
selection (deep link, state restore) share one MainBottomNavigationLayout dispatch method, and the label
sits in the obfuscated tab model. NOT examined: the runtime.

2026-12-22: updated to version 3.6.0 (versionCode 153, Play arm64, same signer; libagora-ey.so is
byte-identical, so the dumped values still hold). R8 now renames the coroutine classes: Disable ads finds the
StateFlow<Boolean> privilege form by its (AuthorityType)Z transform and MutableStateFlow(value) by shape; the
new privilege-details form (ad-free hours) stays stock. Hide Messages tab also covers the new Ramadan tab model
(a subclass with its own fields) and finds the pager's add through the "messageTab" null check.
WeMuslimSmokeTest PASS, CLI 2.7.0 --validate without -f applied all 12, comparison reviewed. Runtime (default
patches + Hide Messages tab): launch, rotation, background, Home/Prayer/Ummah/Me each open their own page, no
ad seen, no crash; the re-signed stock build crashes in libagora-ey.so as expected. Ramadan bar NOT_RUN.

## Newer notes

2026-12-25 (3.6.0 / 153), KNOWN DEFECT, not fixed: Fix native encryption check puts its value behind the target of a switch
case in kv3.invoke() (R8 merged about twenty lambdas there), so that case uses an int as an object and Android may refuse the
class. The patch works around the app's own integrity check: out of scope, the owner decided on 25 December to leave it. Every
other WeMuslim patch depends on it, so none of them counts as verified on this version, whatever older notes say. The
2026-12-22 emulator run did not crash; WeMuslimSmokeTest ends as skipped, not as passed.

2026-12-25 (3.6.0 / 153), "Fix native encryption check" REMOVED (owner decision). It put a value behind a switch case in kv3.invoke()
(entry above), and it worked around the app's own check of its signature, which is out of scope: do not bring it back or replace it.
The other eleven patches no longer depend on it and are unchanged. CONSEQUENCE: a re-signed WeMuslim does not start. Seen on the emulator
the same day for stock re-signed and for the default patches alike: UnsatisfiedLinkError, JNI_OnLoad of libagora-ey.so.
Only an install that keeps the developer's signature (Root Mount) can be expected to work; that is NOT tested. WeMuslimSmokeTest
now ends as passed and checks that the Java side of the app's own check is left as it is. That is static evidence only.

2026-12-25, WITHDRAWN from the bundle until it is shown to work (owner decision). The source is in `withdrawn/wemuslim/`, not compiled;
`withdrawn/README.md` says what would bring it back and how. The paths in the notes above are the old ones.
