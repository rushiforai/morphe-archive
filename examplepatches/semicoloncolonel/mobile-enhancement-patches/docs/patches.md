# What the patches do

Everything runs on the device, inside the patched app. The patches do not send data anywhere. [Supported apps](apps.md) lists which patches each app has, and [Known issues](known-issues.md) lists what does not work yet.

**Contents:** [Ads](#ads) · [Pop-ups and prompts](#pop-ups-and-prompts) · [AI features](#ai-features) · [Privacy](#privacy) · [Playback](#playback) · [Sign-in and startup](#sign-in-and-startup) · [Needed for the app to run](#needed-for-the-app-to-run) · [Extra features](#extra-features) · [Patches for any app](#patches-for-any-app)

## Ads

**Skip ads** removes the ads in videos and in the app. Ads that are part of a live broadcast still play, except on NBA.

<details>
<summary>What Skip ads removes in each app</summary>

- ABC News: ads in on-demand videos and the feeds, and the Taboola banner in articles.
- Al Jazeera: the ads in the feeds, articles, and live blogs, with no empty box left in their place, and the ads before videos.
- AMC+: stitched-in breaks, including the interactive true[X] and Brightline ads.
- AP News: ad and sponsored rows in the feed and articles, the sticky banner, "Sponsored by" rows, and ads before videos.
- Apple TV: ad interstitials in on-demand videos, and promos delivered the same way.
- BBC: World News & Stories: the ad sections in the feeds, the ads in articles and in other sections, and sponsored cards.
- CBS News: banner ads, ads in videos and recordings, and Taboola recommendations under articles.
- CNBC: banner and in-feed ads, the ad slots in articles, and the ad breaks in on-demand videos, which are skipped as each one starts. Ads in the live TV stream are part of the broadcast and still play.
- CNN: banner and sponsored-content ads, and ads in videos and clips. All Access streaming is not changed.
- C-SPAN Now: the pre-roll before archive and on-demand videos. Ads in the live channels are stitched into the stream and still play.
- ESPN: scheduled breaks and on-demand mid-rolls.
- Fawesome: the video ads before and during movies and shows, and its own promo videos.
- Fox Local: ads in on-demand videos, articles, and live blogs, the splash ad, and Taboola recommendations.
- Fox News: banner, feed, sponsored, and full-screen ads, and ad breaks in videos.
- Fox One: ads in on-demand videos. On live TV, the ad tracking and the limits on skipping ahead during breaks.
- HBO Max: the ads and the promos for other titles that are stitched into on-demand videos. They are cut from the main stream, so its full resolution and 5.1 audio are kept. When a title's ads cannot be matched safely, it plays unchanged. The Use the backup stream option, off by default, plays HBO Max's backup stream for those titles instead, which has no ads but has stereo audio and a resolution as low as 534p.
- Hulu: ads in on-demand videos. Live TV is not changed.
- Medscape: the banner, native, and full-screen ads. Each ad slot is told its ad failed, as it is when no ad is available. Not yet confirmed on a device.
- MLB: ads before on-demand videos (highlights and classic games). Live-game ads are covered by the Mask live ad breaks option, which is experimental and off by default.
- NBA: ads in videos, games, NBA TV, and article videos.
- NBC News: ads in videos, and display ads on the home and section pages.
- Netflix: the ad breaks in on-demand videos on ad-supported plans. Experimental and off by default, and not yet confirmed on a device.
- NewsBreak: ads in the feed, the app-open and full-screen ads, and the ads in articles and local-alert pages.
- NewsNation: the banner, native, and full-screen ads, Teads video ads in articles, Taboola recommendations, Nativo sponsored cards, and the pre-roll before videos. Ads in the live channels are not affected.
- NFL: ads in clips and highlights, including the clips on article pages. The banner ads on article pages are not affected.
- NPR: sponsor banners in the feed, the ad spaces in stories that open as web pages, and ads before videos. Sponsor credits read in podcasts and the live stream are part of the audio and still play.
- NYT Cooking: the ads in recipes and the app's feeds. The app's Google Ad Manager switch is turned off, so no ad is requested. Not yet confirmed by someone who sees ads.
- NYT Games: the banner ads, the sponsor logo on puzzle pages, and the full-screen ad before a game. The app's own ad switch is turned off, so no ad is requested. Not yet confirmed by someone who sees ads.
- Paramount+: ads in videos. Live sports breaks show Paramount's "Commercial in Progress" card.
- PBS: sponsor messages before and during videos.
- Plex: ads in on-demand titles, and pause ads. Live TV is not changed.
- Pluto TV: on-demand ads. Live breaks are covered by the Mask live ad breaks option.
- Prime Video: every ad break, including the ads that Amazon builds into the video stream. Titles play in the older player, so features of the newer one, such as X-Ray, are not available.
- Reuters: the ad slots in the feeds and in articles, including the "Advertisement" blocks, the Dianomi sponsored content in articles, and the ads in videos.
- South China Morning Post: the ads and their "Advertisement" boxes in the feeds and in articles.
- The Economist: the ads in the home and Play feeds, articles, Topics, The World in Brief, and videos, the in-edition ads and the full-page ad you swipe past in The Weekly edition, and sponsor branding. Not yet confirmed on an ad-supported account.
- The Athletic: the ads in feeds, articles, and live blogs, with their "Advertisement" slots, and the video ads before videos. In live blogs the ads are hidden but still load. The video ads are not yet confirmed by someone who sees them.
- The Business Times: the ad banners in articles, the promotional boxes between paragraphs, such as "The Business Times Insights," the Taboola "Recommendations" grid at the end of an article, and the full-screen ad shown on launch.
- The Daily Wire: the banner ads and their "Advertisement" slots, including the one pinned to the top of articles, and the pre-roll before videos. Members-only content stays locked.
- The New York Times: the ads in the Home feed, articles, sections, and slideshows, with no empty box left in their place.
- The Washington Post: the ads and their "Advertisement" slots in the section fronts and in articles. The ad rows are left out of the feed, so no blank space remains where they were. Subscriber articles stay locked.
- Truth Social: sponsored Truths, boosted posts (paid promotions marked "Boosted"), the other ads placed in the feeds, Google ads, the top banner ad, and the ad on a post's detail page.
- USA TODAY: the ads in the section fronts, articles, galleries, and videos, Taboola recommendations, and the ad-free upsells. It turns on the app's own ad-free mode, so premium articles stay locked and Settings may show you as ad-free.
- WebMD: the banner, native, and full-screen ads. Each ad slot is told its ad failed, as it is when no ad is available. Not yet confirmed on a device.
- Xumo Play: pre-roll and mid-roll ads in on-demand videos. Live breaks are covered by the Mask live ad breaks option, which is experimental and off by default.
- YouTube TV: ads inserted into on-demand videos and DVR recordings, and overlay and pause ads. With Mask live ad breaks, the ads YouTube TV inserts into live breaks are covered instead.

- Yahoo News: the Taboola ad rows in the feeds, the ad slots in articles, and the ads before videos. The video player is also told that you opt out of ads, so it stops sending your device ID.
- Yahoo Finance: the ads on Home, Markets, quote pages, and in news, including the Taboola stream ads, and the ads in videos. Each ad slot is told its ad failed, so it shows nothing. On quote pages, the ad slots above and below the chart and the ad cards in the News tab are removed, so they no longer flicker. The video player is also told that you opt out of ads, so it stops sending your device ID. Ads inside article web pages are hidden, and the space they held closes up.
</details>

**Block ads** (Checkout 51, DealNews, Flipp, JustWatch, Moviebase, Slickdeals, T-Mobile Play, and Visible) removes the ads and stops the ad networks from starting. On Checkout 51, it removes the full-screen ad shown on launch and the Google ads in the offer list, search, and highlights. On DealNews, it removes the ad banner from deal pages. On Slickdeals, it removes the ads in every feed and on deal pages, sponsored carousels, and deals marked Promoted. On Flipp, it removes the ad slots from the home feed, the ad among search results, and the ads at the top, middle, and bottom of a flyer. The flyers themselves are not affected. On the JustWatch phone app, the banner spaces and their "Remove Ads" links are removed too. On Visible, it also stops Madme, which shows ads over other apps, after calls, when you unlock the phone, and as notifications.

**Remove ads** (Bumble and Bumble For Friends) removes the Google banner, native, and full-screen ads. Each ad request returns no ad, as it does when none is available. It is off by default and not yet confirmed on a device.

**Mask live ad breaks** and **Mask ads** (Fandango at Home) cover ads that cannot be removed with a "We'll be right back!" screen and mute them until the break ends. Live ads are part of the broadcast, and Fandango streams a free title only after its ads play. Mask live ad breaks is an option of Skip ads on ABC News, MLB, Pluto TV, and Xumo Play, and its own patch on SiriusXM and YouTube TV. It is on by default on ABC News and Pluto TV, and experimental and off by default on the others. On ABC News, the cover counts down the break. On YouTube TV, it covers only the ads YouTube TV inserts into a live break. The commercials built into the channel's own broadcast are not covered and still play.

Each cover carries an experimental **Show it in your language** option, off by default, that shows the screen in your device's language when it is Arabic, Chinese, French, German, Greek, Italian, Korean, Portuguese, Russian, Spanish, Tagalog, or Vietnamese. Other languages show English. The translations come from a translation service, so some may read awkwardly. Please submit corrections or rewrites through [GitHub issues](https://github.com/semicoloncolonel/mobile-enhancement-patches/issues/new/choose). It has no effect on SiriusXM, whose Mask shows no cover.

On SiriusXM, Mask live ad breaks mutes the live talk, news, and sports channels during each commercial that SiriusXM labels as an ad, and the player shows "Ad - 🔇 Commercial break" in place of the advertiser's name. The sound comes back when the show returns. Its **Also mute promos and PSAs** option, off by default, also mutes SiriusXM's own channel promos and public service announcements, which SiriusXM does not label as ads. They show as "🔇 Announcement". Ads in podcasts are part of each episode's audio file, so they still play.

> [!TIP]
> To turn off the Mask live ad breaks option on Pluto TV without patching again, create a file named `slate_off` in `Android/data/tv.pluto.android/files`. A file named `pluto_slate_mode` that contains `black` or `mute` keeps only the cover or only the muting.

### Sponsored content

| Patch | App | What it does |
|-------|-----|--------------|
| Hide sponsored content | Plex | Removes sponsored titles from the rows on Home and Discover, the large sponsored card at the top of each screen, and promoted "Watch Now on" cards. The items are removed from the feed, so no empty space is left behind. |
| Hide sponsored listings | Amazon Shopping, Best Buy, CVS, Lowe's, Sam's Club, Target, The Home Depot, Walmart | Removes sponsored products from search results, and on Amazon, CVS, and Lowe's, from product pages. On Amazon, it also removes the cards and spaces those products leave empty. On Walmart and Sam's Club, it also turns off sponsored carousels, banners, and video. Best Buy's "Featured products" row and The Home Depot's home page still show sponsored products. |
| Hide sponsored products | BJ's Wholesale Club | Removes the sponsored products and banners from search, category, and product pages, and the partner offers after checkout. |
| Hide sponsored products | Costco | Removes the sponsored products and ad placements from the home page, search results, and category pages. The app no longer asks Costco's server for them, so no empty space is left behind. |
| Hide sponsored products | Walgreens | Turns off the sponsored product carousels, the ad banners, and the partner offers after checkout. |
| Hide sponsored titles | JustWatch | Removes sponsored title cards and the sponsored trailers before videos. |
| Hide card offers | Walmart | Removes the banners and prompts for the OnePay debit card, the OnePay and Capital One credit cards, and OnePay Later: on item pages, in the cart and checkout, on the thank-you page, in the wallet, and in the department chips. Paying with OnePay or a linked card is unchanged. |
| Strip affiliate links | Checkout 51 (off by default), DealNews, DealSeek, DrawNames, eBay, Flipp, RetailMeNot (off by default), Slickdeals | Opens each deal at the store's own page, without affiliate tags or click tracking. Links you share or copy from the app are cleaned the same way. When a deal site hides the store behind its own click tracker, as DealNews does, the app reads that one redirect without cookies, so the site still counts the click but the affiliate network is skipped. On DrawNames, only the gift finder redirect is read this way, and its other redirect already names the store. On Checkout 51 and RetailMeNot, cash back depends on the affiliate link, so this patch stops cash back. |

## Pop-ups and prompts

Hide prompts and pop-ups gathers an app's own prompts into one patch, with one option for each kind. Every option is on by default. Where it has a Rating prompt option, that option runs the same code as Hide rating prompt.

A promotion here is the app's own marketing: the buttons, banners, and pop-ups that ask you to subscribe, sign up, or turn on notifications. A paywall is different. It is the screen that blocks an article or video until you subscribe, and the promotion options do not remove it.

| Patch | App | What it hides |
|-------|-----|---------------|
| Hide rating prompt | Every app except Netflix, Settings Home, and the apps with Hide prompts and pop-ups, whose Rating prompt option does the same | Google Play's rate-this-app sheet. The app carries on as it does when Play decides not to show the sheet. Apps that rename Google's review code, such as Tubi and myAT&T, still show it. On Bumble, Bumble For Friends, and Hinge, which rename it, it is off by default and changes the renamed code instead. In apps that bundle the Apptentive feedback service, such as HBO Max, it also stops the "Enjoying the app?" prompt and the survey that follows it. |
| Hide donate button | AP News | The Donate link on Top Stories and the "Donate now" card on the account screen. Your account is not changed. |
| Hide prompts and pop-ups | Apple TV | **Rating prompt**: The "Enjoying Apple TV?" prompt that asks for a review. It also stops Google Play's rate-this-app sheet. |
| Hide prompts and pop-ups | CBS News | **Rating prompt**: Google Play's rate-this-app sheet. **Surveys**: Qualtrics surveys and the rate-the-app prompt they can lead to. |
| Hide prompts and pop-ups | RetailMeNot | **Rating prompt**: Google Play's rate-this-app sheet. **Surveys**: The in-app survey card. |
| Hide newsletter pop-ups | CNBC | The newsletter sign-up bars that slide in over articles and ask for your email address. |
| Hide premium promotions | CNBC | The "Premium Content" subscription card and its "Latest Episodes" heading on show pages, so a show's page starts with its free clips. The card to sign in with a TV provider stays. |
| Hide prompts and pop-ups | CNBC | **Rating prompt**: The Play Store rating request. It also stops Google Play's rate-this-app sheet. |
| Hide prompts and pop-ups | Kanopy | **Rating prompt**: The "Enjoying Kanopy?" dialog and the Play Store rating request, which appear after three plays and again every 120 days. It also stops Google Play's rate-this-app sheet. |
| Hide prompts and pop-ups | Movies Anywhere | **Rating prompt**: The Google Play rating request, which Movies Anywhere opens from an in-app message. **Marketing pop-ups**: In-app marketing messages. The prompt to re-link a retailer account still shows. |
| Hide subscriber-only buttons | Nikkei Asia | Hides the Listen and Translate buttons in articles unless you subscribe. Without a subscription, they only open a Subscribe Now prompt. Hide article paywall overlay removes the article paywall. |
| Hide article paywall overlay | Nikkei Asia | The "You've reached your free limit of articles" screen that blocks an article once your free articles run out. |
| Hide survey | Kanopy | The "Take Our Survey" row on the More tab. |
| Hide prompts and pop-ups | C-SPAN Now | **Rating prompt**: Google Play's rate-this-app sheet. **Promo banners**: C-SPAN's own program promos, such as the "America's Book Club" banner, above the video player and on the Watch tab. |
| Hide editor articles | DealSeek | The "From our editors" card on deal pages, which links to DealSeek's own articles about the product. |
| Hide prompts and pop-ups | Checkout 51 | **Rating prompt**: Google Play's rate-this-app sheet. **Pop-ups**: The "Want to see more offers?" sign-up sheet shown to guests, the welcome walkthrough after sign-up, the notification and Instant Offers prompts, the "turn on notifications" banner, the notice about location data shown before it asks for location again, Braze marketing messages, and the card in the offer list that asks you to rate the app. The country picker and the offline banner still show. |
| Show gas offers on OpenStreetMap | Checkout 51 | Google Maps rejects the map key in any patched copy of the app, so the gas maps are blank. This draws OpenStreetMap maps in their place. The gas tab shows a pin for each offer with its cash back, above a list of the offers, nearest first, with the price and cash back per gallon. Tap a pin or an offer to see its details and add it. The details screen shows the station on the map, with a Directions button that opens it in the maps app you choose. Map tiles come from OpenStreetMap's servers, which see your IP address and the area on screen, and are kept on the phone for seven days. |
| Hide prompts and pop-ups | DealNews | **Rating prompt**: Google Play's rate-this-app sheet. **Pop-ups**: The rating card and the walkthrough on first launch. The welcome screen that offers sign-in still appears once. |
| Hide prompts and pop-ups | The Daily Wire | **Rating prompt**: Google Play's rate-this-app sheet. **Promo banners**: The DailyWire+ "Now Streaming" promo card and the docked banner that promote the app's own streaming content. |
| Hide prompts and pop-ups | DealSeek | **Rating prompt**: Google Play's rate-this-app sheet. **Pop-ups**: The Trustpilot and Play Store review requests, the daily spin-the-wheel pop-up, and the survey that appears when you return from a deal. The app also stops downloading updates to its screens, so it stays on the version you patched. |
| Hide prompts and pop-ups | Koupon | **Rating prompt**: Google Play's rate-this-app sheet. **Pop-ups**: The app tour, the sign-up-for-points pop-ups, the notification prompt, the surveys, the rating card, and the tips on deal pages. |
| Hide prediction markets | Fox News | Kalshi and Polymarket market widgets in articles and live blogs. |
| Hide prediction markets | The Wall Street Journal | Polymarket odds in story cards. |
| Hide pop-ups and rating prompts | Fox Local | The rate-the-app prompt, the rating card in the feeds, and marketing pop-ups. |
| Hide betting | ESPN | Betting odds, My Bets, the ESPN BET section of the More tab, sportsbook promotions, and DraftKings account linking. |
| Hide betting odds | MLB | The betting-odds section on the scores sheet, its toggle, and its legal disclaimer. |
| Hide prompts and pop-ups | MLB | **Rating prompt**: Google Play's rate-this-app sheet. **Surveys and rating prompt**: The Qualtrics surveys and the Play Store rating pop-up they lead to. |
| Hide Premium upsell | Moviebase | The Premium screen that opens on its own at launch and after sign-in. Premium still opens from Settings and the app's buttons. |
| Hide upgrade prompts | Paramount+ | The plan-upgrade pop-ups Paramount+ shows on the home screen at launch. Other notices, such as the payment, price-change, and stream-limit messages, still show. Premium content stays locked. Not yet confirmed on a device. |
| Hide upsell messages | HBO Max | The pop-up messages that advertise a plan upgrade or an add-on. Messages about billing, price changes, consent, and notifications still show, and so do the upgrade prompts on titles your plan does not include. Not yet confirmed on a device. |
| Hide prompts and pop-ups | NBC News | **Rating prompt**: Google Play's rate-this-app sheet. **Surveys and rating prompt**: Iterate surveys and the rate-the-app prompt. |
| Hide prompts and pop-ups | Walgreens | **Rating prompt**: Google Play's rate-this-app sheet. **Surveys and rating prompt**: Medallia surveys and the rate-the-app dialog on the home screen. |
| Hide creator videos | Walmart | The "Featured in videos" sections from content creators on item pages and the video carousels on the home and membership pages. |
| Hide live listings | eBay | The eBay Live carousels and tiles of live-stream listings, and their auto-playing video previews, wherever they appear: on the Home tab, in recommendations and search, on vertical landing and item pages, and in promoted ads. Ordinary product videos still play. The Live Hub and links that open a stream directly are not changed. |
| Hide games | CNA | The "CNA Games" card of mini games that CNA places in the middle of a news article. The card is removed, so no empty space is left behind. |
| Hide prompts and pop-ups | Walmart | **Rating prompt**: Google Play's rate-this-app sheet. **Pop-ups**: Surveys and review requests after checkout, the "Give feedback" row, tooltips and coach marks, update nudges, sign-in and survey nudges, the notification prompt after install, and the full-screen event splash. You can still turn on notifications in Android's settings. **List deals banner**: The banner at the bottom of deal lists that links to more deals. The deals on your list items stay. |
| Hide prompts and pop-ups | Yahoo Finance | **Pop-ups**: The "Enjoying Yahoo Finance?" drawer and the review request after it, the feedback prompts on new screens, announcement sheets, tours and coach marks, tooltips, the widget prompt, and the beta program invitation. Privacy and consent screens still show. |
| Hide prompts and pop-ups | Yahoo News | **Pop-ups**: The "rate the app" screen, the banners and cards that ask you to turn on notifications, and the Ask Scout and You tab tooltips. |
| Hide Plus upsells | Yahoo Finance | The Yahoo Finance Plus banners, sheets, and cards, the "Upgrade to Yahoo Finance Premium" card and the "Premium perks" row on Account, the Coinbase "Trade Now" referral button, and the Coinbase referral links in articles. Features that need Plus stay locked and still show the paywall when tapped. |
| Hide prompts and pop-ups | Reuters | **Rating prompt**: Google Play's rate-this-app sheet. **Promotions**: The Subscribe buttons, the subscription offer on the sign-in card in Menu and Settings, the Subscription row in Settings, the Breakingviews promo banners, Braze marketing pop-ups, and the newsletter sign-ups, notification prompts, and topic cards in articles and feeds. The Sign in button stays, and breaking-news alerts still arrive. Hide paywall overlay removes the subscription paywall. |
| Hide paywall overlay | Reuters | The "Subscribe to Reuters News to continue reading" sheet that blocks an article once your free articles run out. |
| Hide reading streaks | Yahoo News | The reading level and day streak on Home and Profile, and the pop-ups that celebrate a new level or a longer streak. Yahoo still counts your reads on its server. |
| Customize bottom bar | Reuters (off by default) | Hides the bottom tabs you choose in its options: Markets, My News, or Media. Home and Menu always stay. Links to a hidden tab, such as the market rows in Menu, still open it. |
| Move Today section | Reuters (off by default) | Moves Today off the first page of Home, so the app opens on the first section in Your sections. Reorder your sections to choose where it opens. Its option puts Today on the last page, the default, or removes it. Today comes back only when you patch the app again. |
| Customize bottom bar | Yahoo News (off by default) | Hides the bottom tabs you choose in its options: Trending, Games, Notifications, or Search. Home always stays. |
| Show unreleased features | Yahoo News (off by default) | Turns on the features you choose in its options, which Yahoo has not released to everyone: Follow buttons with a Following feed, the Local news tab (it shows only after you allow the app to use your location), a Video tab, picture-in-picture that keeps playing while you move around the app, and Listen on articles. Listen reads articles with Yahoo Scout's AI voice, so it cannot be used with Disable AI; patching stops with a message if both are on. |
| Hide Walmart+ promotions | Walmart | Walmart+ sign-up banners and their slides in the home carousel, the early-access countdown, free-trial offers, splashes (including the benefit sheet that can open with the Services tab), the upgrade card on the Account tab, and the auto-playing membership video. Member benefits stay. The upgrade card is the slot Walmart uses for its next suggestion to members, so anything else it suggests there is hidden too. |
| Skip tutorials | Flipp | The sheet after setup, the spotlights on the search bar, the save button, and the Lists tab, and the tutorials in flyers, coupons, and the shopping list. |
| Hide sign-up prompts | Slickdeals | The sign-up flow on first launch, the notification prompt screen, the image tooltip, the "Log in / Sign up" nudges after a number of sessions, deal views, and searches, and the rating prompt. Prompts that answer something you tapped, such as voting on a deal, still appear. |
| Hide My Town intro | NewsBreak | The "Meet My Town" pop-up, the My Town tooltip, and the "new" badge on the tab. |
| Hide Premium upsells | NewsBreak | The "Ad-free Reading" banner and Upgrade button on the Me tab, the Premium button on profiles, the promo on Home, the bottom-bar badge, and the Premium offers in pop-ups and ad dialogs. If you pay for NewsBreak Premium, leave it off: the app stops refreshing your subscription status. |
| Hide prompts and pop-ups | NewsBreak | **Rating prompt**: The "How are we doing?" pop-up on the home screen and the Play Store rating request. It also stops Google Play's rate-this-app sheet. |
| Hide prompts and pop-ups | Newsweek | **Rating prompt**: Google Play's rate-this-app sheet. **Notification prompt**: The request for the notification permission that the app makes on its own, on the third screen you open after the welcome screens. A link in the app that asks you to turn on notifications still works. **Screenshot share sheet**: The share sheet that opens when you take a screenshot of an article. The app is no longer told about your screenshots. **Marketing pop-ups**: OneSignal in-app messages. Push notifications and the paywall are not affected. |
| Hide donate buttons | NPR | The Donate buttons in the top bar, on the live-station module on Home, on station pages, and on a live stream's detail sheet. |
| Hide Waze bar | NPR | Turns off the "Drive with Waze" bar by default. You can turn it back on in the app's settings. |
| Hide prompts and pop-ups | Recreation.gov | **Rating prompt**: The rate-the-app prompt after checkout. It also stops Google Play's rate-this-app sheet. |
| Hide follow upsell | Substack | The "Follow" upsell card shown under notes in the Notes feed. |
| Hide upsell pop-ups | The New York Times | The full-screen subscription takeover, the promo banner at the top, and the offer link next to the free trial's day count. |
| Hide upsells | Bumble, Bumble For Friends | Off by default. The cards and pop-ups that sell Premium, Premium+, Boost, Spotlight, SuperSwipe and credits, including flash sales, discounts, win-back offers, the scratch card game, and the premium nudges in chat. Safety, verification, moderation, block and report, photo blur, quota, purchase and subscription notices are kept. Paid features stay locked, and a paywall you open yourself may not show while this is on. Untested on a device. |
| Hide prompts and pop-ups | The Economist | **Update prompt**: The sheet that asks you to update the app. **Marketing pop-ups**: In-app marketing messages. Push notifications and the paywall are not affected. |
| Hide prompts and pop-ups | The Washington Post | **Rating prompt**: Google Play's rate-this-app sheet. **Marketing pop-ups**: In-app marketing messages, such as subscription offers, and the subscribe banner on the home page. |
| Hide next article peek | The Washington Post (off by default) | Hides the edge of the next article that shows on the right at the top of an article. Swiping between articles still works. |
| Hide prompts and pop-ups | The Wall Street Journal | **Rating prompt**: Google Play's rate-this-app sheet. **Marketing pop-ups**: In-app marketing messages, such as subscription offers. **Welcome pop-up and tips**: The welcome pop-up and the feature tips that follow it. **Cookie consent**: Answers the cookie pop-ups with I Do Not Agree. **Subscription offers**: The sale banner at the top of the sections and the Subscribe Now button on the profile. A patched app cannot complete a purchase. |
| Hide paywall overlay | The Wall Street Journal | The paywall that blocks an article, the subscribe screens and dialogs, and the paywall over videos. |
| Hide paywall sheet | The Washington Post 7.19.0 | The paywall sheet that slides up from the bottom of the screen. |
| Skip age check errors | The Washington Post 7.19.0 | The "Error on Google Services" dialog that closes the app at launch when Google Play cannot check your age, such as on a phone without the Play Store or with a copy that did not come from Google Play. microG cannot answer this check, because it is a Play Store service. An age result from Google Play still applies. |
| Hide stories | T-Mobile Play | The Storyteller stories and video clips in the feeds. |
| Disable update and review prompts | Truth Social | The Play Store update prompt and the rate-the-app prompt. A patched app cannot update from the Play Store. |
| Hide crypto and prediction markets | Truth Social | Truth Predict, the prediction market run with Crypto.com's US derivatives exchange, and Gems, the rewards that convert to Crypto.com's CRO token. |
| Hide Truth+ | Truth Social | The Truth+ button at the top of the home feeds, the Watch tab, the strip of live Truth+ streams, the live shows row, and the Truth+ banners in the feeds and the side menu. The "+" badges on subscribers' names stay. |
| Hide sign-in prompts | Tubi | The request to sign in when you pause or leave a title. |
| Hide update prompts | Tubi | The request to update the app, which Tubi shows from its own server settings or when Google Play has a newer version. A patched app cannot be updated through Google Play. |
| Hide prompts and pop-ups | USA TODAY | **Rating prompt**: The Play Store rating request. It also stops Google Play's rate-this-app sheet. |
| Hide subscription prompts | USA TODAY | The "Sale" bar pinned to the bottom of articles, the Subscribe links above Top Stories and in the article toolbar, and the subscription offers that pop up on launch, such as the $1 trial. Sign In stays. |
| Hide subscription prompts | South China Morning Post | The free-trial page in the first-run walkthrough and its "Are you sure?" pop-up, the Subscribe button in the article toolbar, the subscribe card at the end of a locked article, such as a Black Friday sale card, and the "Try for free" bar on SCMP Plus. A locked article still ends where it did, and the subscription page in the menu stays. |
| Hide prompts and pop-ups | Al Jazeera | **Rating prompt**: Google Play's rate-this-app sheet. **Promotions**: The "Enrich your Al Jazeera experience" sign-in tip above the tab bar, and the cards between stories that ask you to follow a topic, turn on notifications, or sign up for a newsletter. |
| Hide prompts and pop-ups | Watch Duty | **Update prompt**: The bar that asks you to update the app. **Rating prompt**: Google Play's rate-this-app sheet after a payment. **Donation pop-ups**: The monthly Support Us pop-up on the map and the donation banner on new wildfire pages. **Support menu**: The Support Our Mission section of the side menu, with its Membership and Donate links. Members keep the link to their membership. Member features stay locked to members. |
| Hide premium upsells | The Weather Channel | The Upgrade tab, the Premium cards in the forecast feed, the "Unlock 15-minute details" banner on Hourly, and the "Special offer" perks card on the Account page. Premium features, such as the locked allergy forecasts, stay locked. |
| Hide promotions | White House | The buttons you choose: "Text President Trump" and "Get in Touch". |
| Hide social feeds | White House | The feeds you choose: Truth Social, X, Instagram, Facebook, LinkedIn, TikTok, YouTube, or the Wire. A hidden feed's tab shows that it could not load. Hiding YouTube also empties the Live tab. |
| Hide membership upsell | YouTube TV | The "Add to membership" shelf on the home screen and in search results, which promotes paid add-on networks. The shelf is removed from the feed, so no empty space is left behind. |
| Hide prompts and promos | YouTube TV | The rate-the-app dialog, promo banners, the app tour, the highlights autoplay prompt, and the "Watch on YouTube" dialog. The last three are hidden only on a fresh install or after you clear the app's data. |

> [!NOTE]
> Push notifications and breaking-news alerts still arrive.
>
> The White House patches let you remove only the parts of the app you do not want. With every option turned on, almost nothing of the app is left.

## AI features

**Disable AI** turns off the app's AI assistant and AI features.

<details>
<summary>What Disable AI turns off in each app</summary>

- Amazon Shopping: the shopping assistant (Rufus, now "Alexa for shopping") in the tabs, search, and camera lens, and the assistant in Amazon Pay. Prompts on Amazon's web pages inside the app can still appear.
- Best Buy: the AI-written review summaries. Ask Blue, Best Buy's assistant, is not covered.
- CVS: AI search in the help center, which also stops the download of Google's on-device AI model, AI insights, AI summaries of visits, lab results, and claims, and proactive AI on pharmacy orders.
- Lowe's: Mylow, the assistant, with its button in the top bar, its store mode, and its dictation, the AI overview above search results, and the AI summary of reviews. Customer service chat is not affected.
- MGM+ (Disable MGM+ AI): the "MGM+ AI" assistant, its "Get Personalized Pick" and "Not sure what to watch?" prompts, and the AI-picks rows on Home.
- myAT&T: Andi, the assistant, and its Fusion AI features: chat history, voice to text, AI search suggestions, citations, and AI cards. The round Andi button and the "Ask Andi" card on Home are removed, and in-app chat with an agent stops too. Phone support is not affected.
- My Verizon: the assistant, its voice mode, and its floating button.
- NBA (Disable Ask NBA AI): the Ask NBA button on every screen and its tile on the Discover tab.
- NewsBreak (Disable NewsBreak AI): Nia, the AI chat in the toolbar, home channel, profile, and search, and Scout, the reading assistant in articles. Hide AI summaries, which is off by default, also hides the AI-written summary card on crime and local-alert pages. That card is the incident description, so the page keeps only its title and transcript.
- Prime Video: Alexa+, its chat button, and its companion mode.
- Sam's Club: the Sparky assistant and the AI features on item and search pages. A search that Walmart answers in its AI search view still opens there, because that is the only place its products show.
- Target: Ask Target, AI mode in search, the AI gift finder, the AI shopping list scanner, and AI replies in support chat. AI review summaries still show.
- The Economist: the AI article summaries and the tooltip that introduces them. The AI-narrated audio of articles still plays.
- The Home Depot: the Magic Apron assistant and its chat button on the store's web pages.
- The Washington Post: Ask The Post AI, its Ask tab, AI article summaries, and the questions under articles.
- T-Life: the T-Life AI assistant.
- Truth Social: the Ask Perplexity AI button on Discover.
- Walmart: the Sparky assistant and the AI features on item and search pages. Customer care chat falls back to the regular help pages. A search that Walmart answers in its AI search view still opens there, because that is the only place its products show.
- Xfinity: the Xfinity Assistant. Support steps that open it can stop working.

- Yahoo News: Ask Scout, Yahoo's AI answer engine, with its tab, button, prompts, and announcement, the AI "Key takeaways" on stories, and the AI comment summaries.
- Yahoo Finance: Yahoo Scout, with its chat, tab, search entry, and onboarding, Ask AI on selected text, Article Dig Deeper chat, the AI Analyst on quote pages, the AI insight cards, and the AI-written "Your daily brief" on Home.
</details>

## Privacy

**Block *app* analytics & tracking** stops each app's analytics, ad measurement, and marketing services. Each app has its own version of this patch, named for the app, such as Block Newsweek analytics & tracking, so it is not confused with the patches that work in any app, such as Hide device identifiers. NPS, MyTSA, FEMA, and National Forests & Grasslands share one, named Block government app analytics & tracking. Sign-in and playback are left alone, and so is crash reporting, except on Bumble, Bumble For Friends, Kanopy, Recreation.gov, T-Life, The Weather Channel, and Watch Duty. In every app except Apple TV, it also stops Firebase and Google Analytics, Meta app events and the Meta Pixel, Google Ads conversion tracking, Optimizely events, Bitmovin player analytics, and Mixpanel. In the same apps, the AppsFlyer, Adjust, and Kochava attribution SDKs do not start. Facebook sign-in and sharing keep working. Branch event uploads are blocked, but its link calls still go through, so a shared link opens at the item it points to. The patch is on by default, except on Apple TV, Bumble, Hinge, Newsweek, Nikkei Asia, Plex, Pluto TV, Recreation.gov, Reuters, Settings Home, T-Mobile Play, Xfinity, and Xumo Play, where it changes more of the app and is off by default.

**Options.** On CBS News, CNN, Fox Local, Fox News, MS NOW, NBC News, NPR, myAT&T, My Verizon, T-Life, The Weather Channel, and Visible, the app's analytics patch is on by default, and its options choose what it blocks. **Analytics and tracking services**, off by default, blocks the services above. **Opt out of data sale & sharing**, on by default on CBS News, CNN, Fox Local, Fox News, MS NOW, NBC News, and NPR: Sets the privacy choice to "do not sell or share" and sends ad partners the US Privacy opt-out signal. On Fox News, it also opts out of Nielsen measurement. On NPR, it chooses Reject All on the cookie banner of the npr.org pages inside the app and hides the banner. You can change it in the app's privacy settings, except on CBS News and CNN. On The Weather Channel, it is on by default and works differently: the app reads your "sale of data" and "sensitive data" choices as declined, whatever its privacy settings show. That stops the identity matching with LiveRamp, UID2, Optable, TransUnion, and IQVIA, which links your email address and advertising ID to ad profiles. **Session recording**, on by default on myAT&T, My Verizon, T-Life, and Visible: Stops Quantum Metric, which records what you do in the app with details such as your phone number, email, or login ID. **Location tracking**, on by default on T-Life and The Weather Channel. On T-Life, it stops Radar, which sends your location every 30 seconds while the app runs. Store check-in and location-based offers can be affected. On The Weather Channel, it stops the app from giving your location to mParticle, Hightouch, and MoEngage, and stops MoEngage's geofences. Forecasts, radar, and severe weather alerts for your location keep working. On DealSeek and Koupon, the patch stays off by default and has a **Behavioral tracking** option, off by default. On DealSeek, it stops the app from reporting the deals you view and click, which feeds personalized ranking and your viewed-deal history. It does not delete history already saved. On Koupon, it stops the app from recording the deals you open, and drops the personalized recommendations built from them. It does not delete history already saved.

<details>
<summary>What else it stops in each app</summary>

- ABC News: mParticle, comScore, Braze, and Datadog.
- Al Jazeera: Amplitude, Chartbeat, Conviva, and Brightcove's video analytics.
- Amazon Alexa: Amazon's Minerva metrics.
- AMC+: AppsFlyer, Braze, mParticle, Nielsen, New Relic, and NPAW/Youbora.
- AP News: Adjust, Branch, Amplitude, Segment, comScore, Parse.ly, LiveRamp, Iterable, Permutive, Quantcast, and AP's BlueConic customer-data platform.
- Apple TV: Apple's usage metrics, such as the pages you view and what you tap, play, and search for.
- BBC: World News & Stories: Firebase/Google Analytics, AppsFlyer, comScore, and Chartbeat.
- BJ's Wholesale Club: LogRocket session replay, mParticle, AppsFlyer, New Relic, Adobe Analytics, and Optimizely event logging.
- Bumble: AppsFlyer, Braze, Statsig event logging, Snowplow, logz.io log shipping, GIPHY analytics, and Sentry.
- Bumble For Friends: AppsFlyer, logz.io log shipping, GIPHY analytics, and Sentry.
- CBS News: Adobe Analytics, comScore, Nielsen, Mux, New Relic, Flurry, Kochava, and Moat.
- CNBC: Adobe, Amplitude, AppsFlyer, CleverTap, comScore, Kochava, Nielsen, and Airship analytics.
- CNN: Adobe, AppsFlyer, Chartbeat, comScore, and CNN's own data collection.
- Costco: Adobe Analytics, comScore, and Kochava.
- C-SPAN Now: the Facebook SDK, Firebase/Google Analytics, and the Privacy Sandbox on-device ad-retargeting call. OneSignal push is left alone.
- DealNews: Firebase Analytics and Google ad measurement.
- DealSeek: AppsFlyer, TikTok, and PostHog. The PostHog feature flags the app reads are left alone.
- Disney+: Braze, Conviva, and Nielsen. Disney's own analytics share servers with sign-in and playback, so they are not blocked.
- ESPN: Braze, New Relic, Conviva, Nielsen, comScore, Kochava, and Adobe Analytics.
- Fandango at Home: comScore, Kochava, Mux, and Adobe Analytics.
- Fox Local: AppsFlyer, comScore, Conviva, Mux, Nielsen, Datadog, LiveRamp, and Fox's own ad and app analytics. Braze, which sends the breaking-news alerts, is left alone.
- Fox News: Adobe, AppsFlyer, Chartbeat, comScore, Nielsen, and Fox's own ad telemetry and ad-ID graph.
- Fox One: AppsFlyer, Braze, Conviva, comScore, Adobe Analytics, Nielsen, Mux, Datadog, Segment, and Contentsquare session replay.
- HBO Max: Branch, Braze, comScore, AppsFlyer, and MediaMelon.
- Hinge: AppsFlyer and Split's event logging. Split's feature flags, and Hinge's own data collection, which shares servers with the app, are left alone.
- Hulu: AppsFlyer, Adobe Analytics, Conviva, and Nielsen.
- JustWatch: JustWatch's own event tracking, AppsFlyer, Adjust, and Singular.
- Kanopy: Mux, Mapbox map usage events, and Kanopy's Sentry crash reports, which include screenshots. Crashlytics is left alone.
- MGM+: Braze, Kochava, Segment, and Nielsen.
- Movies Anywhere: Braze, Conviva, and Sentry.
- Mint Mobile: Amplitude, Braze, Branch, and Optimizely, along with marketing notifications, in-app promotions, and referral links.
- MLB: comScore, Conviva, Adobe Analytics, and Branch.
- Moviebase: RevenueCat diagnostics. Purchases and list sync are left alone.
- MS NOW: Adobe, Kochava, Nielsen, comScore, Amplitude, Parse.ly, and Iterate.
- myAT&T: Dynatrace, Adobe and its in-app marketing messages, and Medallia surveys.
- My Verizon: Adobe and its in-app marketing messages, New Relic, and Qualtrics surveys.
- NBA: Braze, New Relic, Amplitude, Datadog, comScore, and Kochava.
- NBC News: Adobe, mParticle, Nielsen, comScore, Conviva, Moat, and Iterate.
- NewsBreak: AppsFlyer, Adjust, Branch, Amplitude, mParticle, Segment, Singular, Iterable, LiveRamp, and Amazon ad analytics. NewsBreak's own event log shares servers with its stories, so it is not blocked.
- NewsNation: comScore, Nielsen, Segment, and Adjust.
- Newsweek: the events the app sends to OneSignal, and the screens, articles, and subscription details it gives Mixpanel and Firebase. OneSignal push notifications and Viafoura comments are left alone. The app's own analytics setting is not changed.
- NHK WORLD-JAPAN: Adobe Analytics and Firebase Analytics.
- Nikkei Asia: Firebase Analytics, AppsFlyer, Nikkei's Atlas, and the Facebook SDK.
- South China Morning Post: AppsFlyer.
- NFL: Kochava, Adobe Analytics, Nielsen, Partnerize, and Amplitude. Analytics sent from the app's JavaScript are not covered.
- NPR: AppsFlyer, Adjust, Branch, mParticle, Segment, comScore, Iterable, Permutive, Quantcast, and Amazon ad analytics.
- NYT Cooking: AppsFlyer, Datadog, Iterate surveys, and Firebase Analytics.
- NYT Games: AppsFlyer, Datadog, Iterate surveys, and Firebase Analytics.
- NPS: Mapbox map usage reports.
- Paramount+: Braze, Conviva, Nielsen, comScore, Kochava, Adobe Analytics, New Relic, Tealium, and Branch.
- PBS: AppsFlyer and Mux.
- Peacock: Braze, Conviva, Nielsen, comScore, Adobe Analytics, New Relic, mParticle, and Branch.
- Plex: Kochava, Plex's own analytics, Plex's ad measurement, and Statsig event logging.
- Pluto TV: Kochava, comScore, Nielsen, Adobe Analytics, Conviva, New Relic, and Salesforce Marketing Cloud. The Blocking level option chooses what happens to Pluto's own playback tracking, which also saves your place. Relaxed, the default, leaves it on, so Continue Watching keeps working. Aggressive blocks it too, so Pluto TV does not remember where you stopped.
- Prime Video: Amazon's Minerva metrics.
- Recreation.gov: the Firebase events that carry your reservation numbers and payment type, Crashlytics and Firebase Sessions, and Mapbox usage reports. It also keeps your account ID from LaunchDarkly, the app's feature-flag service.
- RetailMeNot: AppsFlyer, Snowplow, Datadog, and Firebase Analytics.
- Reuters: Segment, Firebase/Google Analytics, Chartbeat, Datadog, AppsFlyer, AB Tasty's event tracking, and the Permutive page views that carry each article. Braze, which sends the breaking-news alerts, is left alone. MetaRouter and ActionIQ read their servers from remote config and are not covered.
- Sam's Club: Quantum Metric session replay.
- Shudder: mParticle, Braze, AppsFlyer, Amplitude, Conviva, and Google and Firebase Analytics.
- SiriusXM: Datadog, Mux, Branch, Salesforce Marketing Cloud and Personalization, and AdsWizz listening measurement.
- Slickdeals: AppsFlyer, Blueshift, Google Tag Manager, Amazon ad metrics, and Slickdeals' own event collectors.
- Starz: AppsFlyer, CleverTap, Leanplum, Braze, and Ethnio surveys.
- Substack: Sentry, the Facebook SDK, and AppsFlyer. It also removes the Facebook Privacy Sandbox "Fledge" module that enrolls the device in on-device ad-retargeting audiences. Substack's own product analytics share servers with its content, so they are not blocked.
- Sundance Now: AppsFlyer, Braze, New Relic, and Firebase Analytics.
- The Athletic: AppsFlyer, Datadog, Iterable, Iterate surveys, Chartbeat, comScore, and Firebase Analytics.
- The Daily Wire: Segment, comScore, Adjust, the Facebook SDK, and Firebase/Google Analytics. The app's ad-blocker report to Segment has nowhere to go.
- The New York Times: AppsFlyer, Chartbeat, comScore, Datadog, and Iterate surveys.
- theScore: theScore's own event tracking, Amplitude, AppsFlyer, Branch, comScore, Datadog, Segment, Airship analytics, and LiveRamp. Airship push notifications are left alone.
- The Wall Street Journal: Adobe Analytics, AppsFlyer, Braze, comScore, LiveRamp, Parse.ly, Permutive, and Snowplow.
- The Washington Post: AppsFlyer, Chartbeat, comScore, Permutive, Iterable, and Airship analytics.
- The Weather Channel: mParticle, Hightouch, MoEngage, AppsFlyer, comScore, Amplitude, and New Relic, plus the ad identity services LiveRamp, UID2, ID5, Optable, IQVIA (BlueCava), Criteo, Lotame, Mediawallah, and TrueData. Severe weather alerts are left alone.
- T-Life: Adobe, MoEngage and its marketing messages, Amplitude, Splunk, Luciq, and Branch.
- T-Mobile Play: the app's usage events and Apptentive surveys.
- Truth Social: Mixpanel, Adjust, and Firebase/Google Analytics. Truth Social's own requests are left alone.
- Tubi: Adjust, Branch, Braze, Nielsen, Conviva, NPAW/Youbora, Mux, and Tubi's own analytics. Recommendations may be less personalized.
- USA TODAY: mParticle, Adjust, comScore, Parse.ly, and LiveRamp. Airship, which delivers breaking-news alerts, is left alone.
- Visible: Tealium and Swrve, with its marketing notifications and in-app promotions.
- Watch Duty: PostHog and Sentry, including their in-app web code. Push alerts, sign-in, memberships, and maps are left alone.
- White House: the Firebase events that record what you read, watch, and search for, and the app's access to your advertising ID.
- Xfinity: Comcast's own event tracking, Datadog, Medallia surveys, and Branch.
- Xumo Play: Xumo's own viewing and impression beacons, Adobe Analytics, Braze, and Kochava.

- Yahoo News: Firebase/Google Analytics, AppsFlyer, Datadog, comScore, Yahoo's own analytics and ID sync, and Taboola and ad-verification beacons.
- Yahoo Finance: AppsFlyer, comScore, Chartbeat, Embrace, Google Analytics and Yahoo's server-side forwarding, and Yahoo's own beacons.
</details>

### App-specific privacy patches

| Patch | App | What it does |
|-------|-----|--------------|
| Block Advanced Security telemetry | Xfinity | Stops the uploads of the websites Advanced Security checked and your network changes. Threat filtering keeps working. |
| Block background network reports | myAT&T | Stops Ookla's background reports of your signal and location. The speed test you start still works. |
| Block installed-app scan | NewsBreak | Stops the app from checking which of about 500 other apps you have, including sportsbooks, prediction markets, period trackers, and payment apps, and sending that list to NewsBreak. |
| Block location tracking | Checkout 51 | Stops Foursquare's Movement SDK, which records the places you visit in the background and reports them with your user ID, gender, and birthday. Its background services and boot receivers are removed too. Checkout 51's own server still receives your location when you open the gas map, to find nearby stations. |
| Block telemetry | YouTube TV | Stops quality reports, interaction logging, view tracking, and ad measurement. Watch history, resume points, location checks, and DRM licenses are left alone. |
| Block TV discovery | T-Mobile Play | Stops Vizbee, which scans your home network for TVs. Sending video to a TV from the app stops working. |
| Disable Bugsnag | Amazon Alexa | Stops Alexa's Bugsnag crash, ANR, and error reports. Alexa runs as it does before crash reporting starts. |
| Hide typing and read status | Bumble | Off by default. Stops the app from telling your matches when you are typing and when you have read their messages, in both of its chat systems. A chat you have read may show as unread again. It does not show you whether they have read your messages, which stays a paid feature. Not yet confirmed on a device. |
| Incognito reading | The New York Times, The Washington Post, The Wall Street Journal | Stops the app from recording which articles you read and sending that record to the publisher. On The New York Times, it blocks NYT's own page-view and event trackers and the ad-targeting lookup that receives each article, and keeps opened articles out of Recently viewed. On The Washington Post, it blocks the reading-history service, the meter's log of the articles you read, and related-article suggestions, and the For You feed no longer receives your reading list. On The Wall Street Journal, it stops the per-article offer requests to Piano and leaves the article and your ID out of related-article suggestions. It includes the app's analytics patch. The article itself is still requested with your account, because the paywall needs it, and related-article suggestions become general ones. |
| Remove location access | RetailMeNot | Keeps the app from reading your location, even when location access is allowed. The app runs as it does when you deny location, and it does not show the permission request. |
| Remove microphone access | White House | Removes the microphone permission, which no feature uses. |
| Route traffic through a proxy | ABC News, Al Jazeera, AP News, BBC: World News & Stories, CBS News, CNBC, CNN, C-SPAN Now, Fox Local, Fox News, MS NOW, NBC News, NewsBreak, NewsNation, Newsweek, NHK WORLD-JAPAN, Nikkei Asia, NPR, Reuters, South China Morning Post, Substack, The Business Times, The Daily Wire, The Economist, The New York Times, theScore, The Wall Street Journal, The Washington Post, Truth Social, USA TODAY, White House, Yahoo Finance, Yahoo News | Sends the app's traffic through the proxy you set, such as Orbot for Tor or a SOCKS5 server from a VPN service. A SOCKS5 proxy that needs a login is entered as `socks5://user:password@host:port`, and the login is stored in the patched app. The app cannot connect while the proxy is off, and web pages inside the app do not use it. |
| Skip location on open | Recreation.gov | Stops the precise location check at every launch. Nearby search and permit check-in still use location. |

### Shared privacy patches

These patches are off by default. Hide device identifiers works on any app, so it is listed under [Patches for any app](#patches-for-any-app).

| Patch | Works on | What it does |
|-------|----------|--------------|
| Mask device identity | T-Life | Masks the identifiers T-Life reads from your phone. It is off by default, because T-Mobile's sign-in fraud check also reads them. **Masking level** chooses how far it goes:<br>**Relaxed**, the default: zeroes the advertising ID, which is what the app sees after you delete the ad ID in Android settings, and keeps your real Android ID. The sign-in fraud check still recognizes the device, so sign-in keeps working.<br>**Aggressive**: also gives the app a random Android ID. This hides more, but it can make T-Mobile require identity verification, such as uploading a photo of your ID, to sign in. The Widevine DRM ID is left alone either way, so playback works. |
| Disable auto-updates | Every app except CNBC, Costco, Kanopy, Mint Mobile, Plex, SiriusXM, T-Mobile Play, The Washington Post, Truth Social, White House, and YouTube TV | Stops the Play Store from replacing the patched app with the official one. To update, patch the newer version. It is always on with Tubi's Skip ads. |

## Playback

| Patch | App | What it does |
|-------|-----|--------------|
| Disable autoplay | Netflix | Stops preview trailers from playing while you browse, and stops the next episode from starting on its own. Its options turn off each one separately. |
| Disable video autoplay | Yahoo News | Videos play only when you tap them. The video rails stop moving to the next video, and image carousels stop turning on their own. |
| Auto-skip | Apple TV | Skips the parts you choose in its options: Apple's promos for other titles, which are on by default, and recaps and intros, which are off by default. Other buttons, such as Add, are left alone. Recaps and intros are recognized by their English button labels, "Skip Recap" and "Skip Intro". Each recap and intro is skipped once per title, so rewinding into one plays it. The app's button then shows "Watch Recap" or "Watch Intro" for a few seconds where the skipped part ends, and goes back to its start. |
| Disable up next | Apple TV | Lets the credits play full screen, instead of shrinking the video into a corner to show the next episode or a recommendation. |
| Enable picture-in-picture | Paramount+ | Offers picture-in-picture for on-demand and live content on devices that support it. Experimental. |
| Fix picture-in-picture | YouTube TV | Keeps the picture-in-picture window at the video's shape. Without it, the window can flicker between two sizes for several seconds after it shrinks. Needs Android 13 or later. |
| Change skip interval | YouTube TV (off by default) | Changes how far the skip buttons and double tap move. The default is 10 seconds, and you choose from 5 to 60 seconds in the patch options. It applies to the player, the mini player, picture-in-picture, and the notification controls. The skip button icons still show 15, but the button labels that TalkBack reads use the new interval. |
| Volume and brightness sliders | YouTube TV (off by default) | While the player is fullscreen, slide up and down to change the volume on the right side and the screen brightness on the left. All the way down is mute for volume and automatic for brightness. The brightness change applies only inside YouTube TV. |
| Press and hold to speed up | YouTube TV (off by default) | Hold your finger on the player to speed up playback, and let go to return to normal speed, or to the **Set playback speed** speed when that patch is on. The **Hold speed** option chooses the speed, from 1.25x to 3x. |
| Set playback speed | YouTube TV (off by default) | Plays videos at a speed you choose in the patch options, from 0.5x to 2x, since YouTube TV has no speed control in the app. |
| Disable live previews | YouTube TV (off by default) | Stops the live channel tiles in the guide and on the home screen from playing a preview, so a score is not spoiled before you choose to watch. The tiles show their still image, and tapping one opens the channel as usual. |
| Force highest quality | Paramount+, Pluto TV | Plays the highest quality your device and plan allow. It is on by default and stops the app from lowering the quality to match the measured connection speed. On Paramount+, its **Remove the server's limits** option, experimental and off by default, removes the resolution and bitrate limits that Paramount+ sets for each phone model, so titles can play above 1080p. 4K still needs a screen connection that meets the title's copy-protection requirement. Turn it off if videos buffer. |
| Force highest quality | Movies Anywhere (off by default) | Plays the highest quality your phone and plan allow. Its options: **Highest bitrate**, on by default, keeps each title at its highest bitrate, whatever the measured connection speed. **Full HD on phones**, on by default, plays the 1080p edition on a phone with Widevine L1. Without it, the app plays HD at most on any phone. **4K and HDR**, off by default, plays the 4K edition, in HDR10 or Dolby Vision when the screen supports them. It needs Full HD on phones. The app's server can still limit the quality for a title or plan. Experimental: turn it off if videos buffer or fail to play. |
| Force highest quality | Disney+ (off by default) | Plays up to the highest quality your plan allows. Disney+ limits phones to 720p, so the app signs in to Disney+ as an Android TV. The app keeps its phone layout, and downloads still work. If you add this patch to an app that is already signed in, clear the app's storage and sign in again. Your account may list the phone as a TV, and the Verts tab is not shown. Experimental: turn it off if videos fail to play. |
| Force highest quality | HBO Max (experimental, off by default) | Plays the resolution you choose in its options: 480p, 720p, 1080p, or 2160p. When a title does not have it, the closest lower one plays, or the lowest one when every rendition is higher. Its **Decode check** option, off by default, makes the app treat video as decodable so it can request higher renditions. **Size and frame rate** keeps the codec checks, and **All formats** is for a device that under-reports codec support. Forcing a quality the device cannot decode can make playback stutter or fail. HBO decides which resolutions it sends: 4K and HDR need the Premium plan, and the Standard plan stops at 1080p. Videos can buffer if your connection is too slow for the choice. |
| Force highest quality | ESPN (off by default) | Plays up to the highest quality your device and plan allow. ESPN asks for 720p at most on phones, so the patch asks for the highest resolution instead. It was tested with a TV provider sign-in. Turn it off if videos fail to play. |
| Force highest quality | Peacock (experimental, off by default) | Asks Peacock for 4K, and for HDR10 when your screen supports it, instead of HD and SDR. Titles without a 4K version still play in HD. The quality you get still depends on your connection, and 4K needs a screen connection that meets the title's copy-protection requirement. Turn it off if videos fail to play. |
| Force highest quality | MLB (off by default) | Plays the highest quality your device and plan allow, instead of lowering it to match the measured connection speed. The app's server still decides which renditions a stream has, and blackout and entitlement rules are unchanged. Turn it off if videos buffer. |
| Force highest quality | Viki (experimental, off by default) | Plays the highest quality your device and Viki Pass plan allow, instead of lowering it to match the measured connection speed. Viki's server still decides which renditions each title has for your device and plan, so this does not raise the quality above what your Viki Pass allows. Turn it off if videos buffer. |
| Hide player overlays | Apple TV | Hides the overlays you choose in its options: the rating card when a title starts, product placement notices, and photosensitivity and high-motion warnings. The warnings are shown by default. |
| Keep screen brightness | Netflix | Keeps the screen brightness you set. Without it, Netflix changes the brightness while a video plays. |
| Respect rotation lock | Netflix (off by default) | Keeps the player on one side of landscape while auto-rotate is off. Without it, Netflix turns the video upside down when you turn the phone over, even with rotation locked. With auto-rotate on, the player turns as before. |
| Highest quality | Tubi | Plays the highest-resolution version of each title and live channel, and keeps it at the highest bitrate Tubi sends. Most titles stop at 720p, and a few have 1080p. Tubi sends the app fewer renditions than its website, so some titles play below the resolution the website offers. Turn it off if videos buffer. |
| Keep playing in the background (experimental) | Disney+ (off by default) | Stops the app from closing the player when you leave it or turn off the screen. Android may still stop the app after a while, because it declares no media playback service. Not yet confirmed on a device. |
| Skip launch video | AMC+, Disney+, Paramount+, Pluto TV, Starz, White House | Opens the app without the intro video. |
| Skip lion intro | MGM+ | Opens the app without the lion video. |
| Skip pre-roll promo | Starz | Skips the app's own promo before a title. On MGM+, this is the Skip pre-roll promo option of Skip ads, which is experimental and off by default. |
| Start at high quality | YouTube TV | Starts recordings and on-demand videos at high quality, without the flicker of stepping up from a low one. They start at 1080p, or at the resolution you choose in the patch options. Live channels still start low, because the player picks their quality itself. A slow connection can take longer to start. The patch cannot go above what your plan includes. Choose 2160p only if you have the 4K Plus add-on: without it, videos start low and step up as if the patch were off. |

## Sign-in and startup

| Patch | App | What it does |
|-------|-----|--------------|
| Change app name | YouTube TV | Names the app "YT TV+" by default, so it is easy to tell apart from the official app. |
| Disable forced updates | Truth Social | Keeps the app open when Truth Social's server asks for a newer version. A patched app cannot update from the Play Store. |
| Disable Xfinity auto sign-in | Peacock | Stops automatic sign-in on an Xfinity home network. |
| Fix launch with DNS blockers | CNBC | Opens the app when a DNS blocker blocks OneTrust, the app's privacy consent service. Without it, the app stays on its splash screen. |
| GmsCore support | AP News, Bookclubs, Bumble, Bumble For Friends, Checkout 51, Flipp, JustWatch, Koupon, Medscape, MLB, Moviebase, NewsBreak, NYT Cooking, NYT Games, Slickdeals, Substack, The Athletic, The Daily Wire, WebMD, Yahoo Finance, Yahoo News, YouTube TV | Signs in with Google through MicroG instead of Google Play services. It uses MicroG 8 or newer by default. The MicroG version option switches to MicroG 7 or ReVanced GmsCore. On AP News, Bookclubs, Bumble, Bumble For Friends, Checkout 51, Flipp, JustWatch, Koupon, Medscape, MLB, NewsBreak, NYT Cooking, NYT Games, Slickdeals, Substack, The Athletic, The Daily Wire, WebMD, and Yahoo Finance it is off by default, because those apps also offer other sign-ins; with it on, push notifications come through MicroG too. On Yahoo News it is off by default and moves only push notifications and Firebase, because Yahoo sign-in does not use Google. |
| Remove social sign-in | CNN, HBO Max, MGM+, Starz, The New York Times, Tubi | Removes Google, Facebook, and Apple sign-in. Email, TV-provider, and subscriber sign-in keep working. An account created with Google or Facebook needs a password reset to sign in by email. |
| Skip ad personalization | AP News | Opts out of ad personalization and skips the Welcome screen that AP News shows on the first launch. The screen otherwise asks you to allow or opt out of personalized ads, and to accept, before you can read anything. Your choice is recorded as opted out, and you can change it later in the app's own privacy settings. |
| Skip cookies | BBC: World News & Stories | Answers the privacy screen that the app shows on the first launch, and after its data is cleared, with Reject all, so the screen does not appear. In Europe this rejects every advertising purpose and partner. In the U.S. it opts out of the sale and sharing of personal information and of targeted advertising. You can change the choice later under More > Settings > Privacy. |
| Skip cookies | Reuters | Answers the privacy choices banner that the app shows on the first launch, and after its data is cleared, with Reject all, so the banner does not appear. You can change the choice later under Menu > Support & Legal > Manage Your Privacy Choices. |
| Skip cookie settings | NHK WORLD-JAPAN | Answers the cookie screen with Decline when it opens, so it does not appear and analytics cookies stay off. The app then keeps your language, caption language, and playback speed, which it otherwise forgets each time it closes, so the Functional Cookies switch stays on. It also fixes the error "your request was not approved", which in 9.0.2 stops Accept and Decline from working. |
| Skip cookie settings | Al Jazeera | Answers the cookie banner with Reject all before it appears, then turns Functional cookies back on, so embedded posts, such as those from X, still load. You can change the choice later under Profile > Settings > Privacy Preferences. |
| Skip tracking notice | South China Morning Post | Skips the "We use app tracking" notice that the app shows on launch. The notice offers no choice, so tracking is not changed. Block South China Morning Post analytics & tracking turns the tracking off. |

## Needed for the app to run

| Patch | App | Why |
|-----|-----|-----|
| Bypass tamper protection | Netflix | Netflix closes a few seconds after it opens when it is not signed by Netflix, which includes every patched copy. A bundled native library stops that, so the app runs and plays without root. Every other Netflix patch needs it. |
| Disable Pairip license check | DealNews, DealSeek, Fetch Rewards, Fox One, Moviebase, National Forests & Grasslands, RetailMeNot, White House | Google's Pairip check blocks any copy not installed from the Play Store, which includes every patched app. |
| Disable signature check | CBS News | CBS News erases its data and closes when it is not signed by CBS. This also skips its block on rooted phones. |
| Fix media connection crash | NPR | NPR closes when Android Auto, the Google app, or another approved player connects with a signature the app does not expect. The connection is refused or allowed instead. |
| Rename shared permissions | Amazon Alexa, Prime Video | Lets Amazon Shopping and other Amazon apps install beside the patched app. |

## Extra features

**Show release times** (Apple TV) shows when an upcoming episode or title is released, in your time zone. The app shows only a day, such as "Coming This Wednesday", which can be the day after the release in your time zone. Episode tiles show the day and time, such as "Tue 4:00 PM PST", the badge on an episode's page says "Coming Tuesday at 4:00 PM PST", and the "Coming Soon" row under Information shows the full date and time. Its options choose 12-hour or 24-hour time, or the device's setting. Labels are in English.

**Browse hidden categories** (Netflix) adds a searchable list of the genre categories that Netflix has but does not show in its menus, such as the codes in netflix.com/browse/genre links. Tapping one opens it in the app. **Surprise me** opens a random one. Its options choose where they appear: a separate Hidden Categories app icon, a shortcut on the Netflix icon, or both, and a Surprise me shortcut. The list holds only categories that had titles when it was made, so the number of titles in each one can change.

**Remove bottom tabs** (Netflix) removes the Clips tab, the Games tab, or both from the bar at the bottom of the screen. Its options choose which.

**Dark mode** (Checkout 51, CNBC, DealSeek, RetailMeNot) lets Android darken the app while the phone is in dark mode. These apps have only a light theme, so Android picks the dark colors itself, and photos and videos keep their own colors.

**Save content for offline use** (FEMA) keeps the Prepare guides, disaster declarations, FAQ, and the images you have viewed readable without a connection. Long-press the app icon for **Save all**, which downloads every guide in English and Spanish (about 150 MB), or **Refresh**, which updates the saved pages. Saved content is replaced only after the new copy downloads completely.

**Enable developer menu** (Fox News) opens the hidden developer menu with a long-press on the Fox logo at the bottom of Settings. Reopen the app after you change a feature flag. Some of its settings point the app at test servers.

**Streaming titles only**, **Hide unavailable titles**, and **Hide watched titles** (JustWatch) change what the Watchlist shows, using JustWatch's own data for each title. Streaming titles only shows titles you can stream on a subscription or for free, and hides titles you can only rent or buy. Picking a Types filter in the app overrides it. Hide unavailable titles hides titles that are not on the services you picked in the service bar. With All picked, it hides titles that no service offers, except titles that are not released yet. Hide watched titles hides movies you marked as seen and shows you are caught up on. The Seen, Likes, and Dislikes tabs and your other lists are not changed, and the title count at the top of the Watchlist still includes hidden titles.

**Show hidden details** (Recreation.gov) shows details the app receives but does not display: the ticket-lottery application and award counts and the per-account limit (in a dialog you dismiss, since that screen has no text to add them to), when each ticket time slot stops selling, booking window rules, the deadline to confirm a lottery win, and when venue booking opens or closes. The lottery's results date is left out because the app already shows it.

**Load local subtitles** (Tubi) plays a title with a subtitle file from your phone, such as an English SRT file for a film that Tubi has no English subtitles for. Choose **Load subtitle file…** in the player's captions menu, or tap the captions button on a title without subtitles, and pick an SRT or WebVTT file. The title reloads where it was with the file's subtitles on, and they show as **Local file** in the captions menu beside Tubi's own languages. The file stays with that title until you load another one. It is not sent to a Chromecast. The file picker needs no storage permission. Tubi's player reads subtitles only over the network, so the app serves the file to itself on your phone.

**Hide content** (SiriusXM) hides the people, shows, podcasts, and channels you list. A person's own channels, shows, and page are hidden, along with every episode of a hidden show and the episodes that name them as a host or guest, such as "with Name", "featuring Name", or "Name joins". Episodes that only talk about someone stay. Its **Also hide mentions** option hides everything that mentions a name. Long-press the app icon and choose **Hidden names** to edit the list in the app. Saving restarts SiriusXM. The patch options set the list it starts with. A guest that SiriusXM does not name in the text is not hidden.

**Hide Howard tab** (SiriusXM) removes the Howard tab from the top of Discover.

**Disable screenshot detection** (Substack) stops the app from reacting when you take a screenshot. Substack registers Android's screenshot callback on its reader and other screens and then runs its own handler; with this on, a screenshot does nothing.

**Save videos** (Truth Social) adds a "Save video" row to the full-screen player's Playback Controls, and names the Save button "Save video" for a video in the media viewer. The video is saved at its original quality to Movies/Truth Social.

**Fix pictures shown as videos** (Truth Social) shows a post's picture as a picture. The app sometimes draws a picture in its video player, with a play button that does nothing, when a related post has a video. With this on, the picture opens in the image viewer.

**Show poll results** (Truth Social) adds each option's share of the votes to its label before you vote, such as "Yes · 62%". The server sends the counts, but the app shows them only after you vote. You can still vote.

**Show sensitive media** (Truth Social) shows the media in posts marked sensitive without blurring it first. Content warnings written by the author still show.

**Shopping list tools** (Walmart) improves the Lists screens. Its options choose which tools are on. **Open Lists first** opens the Lists tab instead of Reorder when you tap My Items. **Find item on linked items** shows the Find item button on items already linked to a product, so you can link a different one. **Stock status** shows under each item's name whether Walmart reports it in stock, out of stock, or not available. It never shows how many are left. **Sale end dates** makes the date a sale ends larger and bold. **Larger unit prices** makes the price per ounce, pound, or count larger and bold. **Hide the Shop tab** (off by default) removes Shop from the bottom bar, and the app opens on My Items. A link into Shop still opens it.

**In-store tools** (Walmart) adds a strip above the Shop in-store checklist. Its options choose which tools are on. **Shopping mode** adds a switch that keeps the screen on while the checklist is open and a switch that hides items you have found, and it makes the checkboxes larger. It changes how the list looks, never the list itself. **Running total** shows the estimated total before tax, split into what is still to find and what you have found. Items without a price are left out and counted. **Scan a barcode** adds a button that opens Walmart's barcode scanner.

**Price history** (Walmart, off by default) saves the prices you see in the app, on your phone only, and shows how they changed. Nothing is uploaded, and history starts when you install the patch. It keeps up to 30 prices for each of 128 items, and a price that has not changed is saved once a day. **Save prices from lists** saves the price of each item in your lists, and **Save prices from search** saves the price on each search and browse tile that shows that exact price. Each list item gets a Price history link that opens the item's prices with a chart, a favorite, and a target price. A Price history row in the list's settings opens every saved history, with search, sorting, a CSV export, and a backup you can restore.

**Unlock premium features** (The New York Times, NYT Games, The Weather Channel), **Unlock Premium** (Beta Maniac), and **Unlock local features** (Watch Duty) make the app treat you as a subscriber, so the screens it locks on the phone open. Content that the server sends only to subscribers, such as a full article or a puzzle, can still be withheld. They are off by default, and on Watch Duty its options choose which features to unlock.

## Patches for any app

These patches are not tied to an app, and Morphe Manager offers them for every app, including apps this project does not list. They are listed under the Universal category and are off by default. The first two look for the libraries they cover and patch whichever the app includes. An app that has none of them is left unchanged, so you can select them without knowing which libraries an app uses. The first three are experimental.

| Patch | What it does |
|-------|--------------|
| Hide marketing pop-ups | Hides the marketing pop-ups that apps show through Braze or Airship. Push notifications still arrive. With Braze, the app still decides what to do with each message, so messages it uses for its own features keep working, but none is shown. |
| Reject cookie consent | Answers the OneTrust or Sourcepoint cookie and privacy banner with "Reject all" before it is shown. The privacy settings screen still opens, and a choice you make there is kept. Sourcepoint only shows a message in regions its rules cover, such as the EU and UK. Sourcepoint has not been tested on a device. When an app's own cookie patch is also selected, such as Skip cookies or Skip cookie settings, that patch answers the banner instead. |
| Spoof signature | Makes the app see its original signature when it checks its own, so a self-check that closes a re-signed app passes. Servers still see the new signature. |
| Hide device identifiers | Hides details about your phone from the app. Its options choose which ones:<br>**Android ID and advertising ID**, on by default: gives the app a random Android ID and a zeroed advertising ID. The DRM ID is left alone, so playback works. On T-Life, only the advertising ID is zeroed, because T-Mobile's sign-in check reads the Android ID. In an app that renames Google's advertising ID code, the advertising ID is not hidden. On Truth Social, the Adjust ID the app sends to Truth Social's own server is also replaced with a random one.<br>**Carrier** and **Carrier name**: hides your carrier, or shows a name you choose. Carrier deals, such as League Pass with a phone plan, stop working.<br>**Report Wi-Fi connection**: shows mobile data as Wi-Fi, so Wi-Fi-only downloads and mobile quality limits do not apply. This can use a lot of data.<br>**VPN connection**: hides an active VPN from the app's checks on the phone. The app's servers can still detect a VPN from your IP address.<br>**Nearby Wi-Fi networks**, **Bluetooth scanning**, **Cell tower info**, and **Background location**: take away the signals that shopping apps use to tell that you are in a store. Store detection, in-store maps, kiosk check-in, smart-home setup, accessory pairing, and pickup check-in can stop working. In apps built with Expo, such as RetailMeNot, it denies background location to the app instead of removing the permission, because such an app can fail to start without it. |
