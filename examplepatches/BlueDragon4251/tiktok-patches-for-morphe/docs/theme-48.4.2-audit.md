# TikTok 48.4.2 theme checks

The reference run used a Galaxy A56, Android 17, TikTok 48.4.2 (2024804020), BlueIT 1.2.3-dev.484234 and Arctic Blue. TikTok's own appearance was Light with device sync off. Keep these settings for the first comparison. Do not mask failures by switching TikTok to Dark.

## Observations on the reference build

| Area | What to check on a new build |
| --- | --- |
| Home, For You and STEM | Author, date, translated captions and descriptions nearly disappear over black. Check both bright and dark frames, also the action counts and bottom tab labels. |
| Following and Friends | The lower tab labels stay dark. Friends has a dark title and search icon over the video. A newsletter prompt was white. |
| Community | White gutters surround the two-column tiles. Captions, upper tabs, status icons and bottom navigation have very low contrast. Confirm after leaving and returning. |
| Comments | The entire sheet, sorting popup, composer, and bottom inset are white. The close button and contributor names almost disappear. Check native comment bodies as well as TextViews. |
| Share | On the dark sheet the title, close and search icons, recipient names and hint are nearly black. Dismiss without choosing any destination. |
| Search | The suggestions header and feedback menu are white. The back icon, placeholder and suggestions are too dark. Check before and after the keyboard closes. |
| Inbox | The status area and header are white and the title is almost white. White corners show behind the bottom navigation. Inspect the overview without opening messages. |
| Profile and drawer | A full-width white header shows through the drawer. Counters, actions, grid icons and drawer labels are too dark. Compare before and after opening settings. |
| Offline videos | The automatic adjustment prompt is white. Playback uses a separate activity with dark captions and author metadata. |
| Activity center and keyword filters | These screens stayed light in SparkActivity. Check system icon contrast independently of the embedded page. |
| Content preferences, Data Saver, Playback | The list or card stays white, the back icon and title stay dark over a dark bar. Check the curved card ends. |
| Display | The section label and device-sync row are white, the light and dark option labels barely visible. Preserve both preview illustrations and the chosen setting. |
| Notifications and in-app notifications | Check the white areas above the header and just above Android navigation. The cards themselves already followed the theme. |
| Text size preview | The back arrow and the size slider have low contrast. Leave the slider unchanged. |

## Controls and limits

The main settings list, Language, Accessibility, BlueIT settings, Interface and the theme picker already had themed surfaces. Verify them again after the update. Keep video content, avatars, unread counts, the create button and switch states unchanged. Retest Default to check restoration.

Do not infer a visual pass from a successful patch run or a palette test. The original review did not inspect private messages, histories, payment and security screens, contact import, account switching, the camera, or live sessions. No screen captures, chats or user identifiers are required in test reports.

## Physical comparison with 1.2.3-dev.484238

The update preserved the account and theme. The same 37 BlueIT patches and Morphe's Disable Play Store updates were selected. The crash buffer did not record a new TikTok failure during the 100-second sample after launch.

- Improved on the device: author, publication date, hashtags and descriptions in For You and STEM, bottom tab labels, profile header and counters, profile drawer text, share title and recipients, search suggestions and the back arrow.
- Still visible: dark tab icons on profile and inbox, dark profile grid icons, inconsistent top feed tabs and secondary overlays, white gutters in Community, white inbox header and bottom corners, white comment panel, white search header, white feedback sheet, and white notification insets. Check both regular and shopping comment panels.
- Regressions: the search heading and content preference row labels became light over a white backing. Verify the background and foreground together after initial load and a second navigation.
- Extra baseline findings: the BlueIT single-choice dialogs for Startup feed and Download quality used a white platform window. The filename editor and theme picker had the correct palette. The profile avatar prompt was white.

## Physical comparison with 1.2.3-dev.484241

The device was updated in place using the same 38 selections. Morphe reported 20 warnings including a patcher compatibility warning. TikTok was still on Light and the BlueIT palette remained active. ADB recorded one stable process after launch and zero new TikTok crash lines over the first 100 seconds. This is a short observation, not a long-term stability result.

| Screen | Confirmed on the Galaxy A56 | Still visible on this build |
| --- | --- | --- |
| For You | White author, date, descriptions, hashtags, action counts and bottom labels on light and dark scenes. | The translation action and a LIVE preview badge stayed dark. The upper tabs were partly black on first launch, then white after returning from another tab. |
| Profile and drawer | Dark full-width header, readable counts and menu items, visible grid controls and four bottom icons. | A small drop-down indicator near the account name is dark. |
| Inbox overview | Dark status area and header with readable text and icons. | The four corners behind the rounded bottom bar are white. Pale text on cyan prompts lacks contrast. No messages were opened. |
| Community | Status icons and lower navigation are readable. | White gutters between tiles. Near-black captions, author names and upper tabs on dark surfaces. |
| Comments | Body text remained readable in two regular videos. | White sheet including the composer and system navigation. Almost invisible names, close button and input hint. |
| Share | Dark panel with readable title, names and action labels. | Search and close icons are too dark. No recipient was chosen. |
| Search | The suggestions header stayed dark with a readable title, with and without the keyboard and after dismissing the menu. | The hint and LIVE recommendations were dark on dark. The feedback menu stayed white. No query or report was sent. |
| Content preferences | All eight rows are readable on dark surfaces, including after returning from the keyword screen. | The separate keyword filter page remained light. |
| Notifications and in-app notifications | Both the top and bottom white strips disappeared on both pages. | No white edges observed on re-entry. |
| Playback, Data Saver, Display | The main cards and labels now follow the theme. Both native appearance previews are intact. | Narrow white rounded caps above and below Playback and Data Saver, and below Display. |
| BlueIT Startup feed and Download quality | Both dialogs are dark with readable choices. | A left radio and a second right checkbox show the same selection. |

[Build and Android emulator checks](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52303862518) passed all ten jobs. The 39 isolated applications cover 37 BlueIT patches and two Morphe extras. The manager profile used 38 patches and the other combination used 39. Each emulator passed 38 automated function checks and 27 flag checks. These checks do not verify every feature visually.

## Physical comparison with 1.2.3-dev.484242

[Source revision](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/99c8e1ec4c00b105c1a02ee5aace0a16bf98e9bb) and [automated checks](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52307024148) correspond to the final device pass. All ten jobs succeeded. Both Android emulator profiles passed installation, start, UI, 38 automated function checks and 27 feature-flag checks. The API 35 profile also passed the upgrade from 46.7.3. All 37 BlueIT patches and two additional Morphe patches applied individually with their dependencies.

Morphe installed the same 37 BlueIT patches plus Disable Play Store updates on the Galaxy A56, using the stored TikTok 48.4.2 APK. Morphe reported 20 warnings including the patcher-version mismatch. The update preserved the account, Arctic Blue appearance and TikTok Light with device sync disabled. No uninstall or app-data reset was needed. One TikTok process remained up after launch with no new crash-buffer entries during the 100-second sample. Menu navigation continued after that sample.

### Confirmed improvements on the phone

- Inbox shows a dark header and a rectangular navigation bar with no white corners. Message rows remain rounded. The bar is excluded from row styling.
- Playback and Data Saver have no white strips above or below the cards. Display has no white strip below the sync option. Its two preview illustrations remain intact.
- Startup feed and Download quality show dark single-choice lists without duplicate checkboxes. Both selections remained unchanged.
- The profile header, counters, drawer, bottom icons and labels, search suggestions heading, all eight Content preferences rows and Notification edges stayed themed. Content preferences also survived returning from the embedded keyword page.
- Author, date, descriptions, hashtags and action counts were readable on the sampled videos. A few secondary labels and controls still had insufficient contrast.

### Reproduced on 484242

| Area | Remaining issue | Reproduction |
| --- | --- | --- |
| Comments | White sheet including composer and bottom inset. Names, close control and hint almost disappear. | Open comments from a regular For You video and wait for the list. The synthetic hierarchy test passes but does not demonstrate that the live sheet was styled. |
| Community | White gutters and dark labels on dark tile footers. Upper tabs are almost invisible. | From Home select Community and let both columns load. |
| Activity center and keyword filters | Both embedded pages remain light including header and system areas. | Inspect the Activity center landing page or go to Content preferences and open the keyword filter. Do not open any history. |
| Search | The placeholder and LIVE suggestions are near black. | Open search and dismiss the keyboard without submitting. |
| Feed | Upper tabs are partly black at cold start and improve after leaving and returning. Very bright video backgrounds still wash out upper controls. Some disclosure labels have low contrast. | Compare cold start to the same video after visiting Inbox. Check a bright scene as well as a dark scene. |
| Share and Inbox | Search and close icons in Share remain dark. A light-on-cyan Inbox prompt is hard to read. | Open the share panel without picking a recipient. Check the Inbox overview only. |

The feedback sheet, translation action, in-app notification subpage, offline player and transient prompts were not all reproduced again on this final pass. Use the earlier observations as retest targets. Default restoration was checked in automated tests only. No private conversation, history, account security or payment flow was opened. No screenshot or personal data is included in this report.

## Physical comparison with 1.2.3-dev.484245

The test kept Arctic Blue, TikTok Light, the original package name and the same 38-patch selection. The comment sheet, author labels, composer and navigation area were dark. The last row of Content preferences, keyword filters and the notification insets also matched the theme. The close glyph, outline buttons and the separate sorting popup still needed work. Community, the Friends header, the Activity center landing page and several secondary labels remained low contrast. Manager reported 20 warnings, including a patcher version mismatch.

## Physical comparison with 1.2.3-dev.484248

The [candidate build](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52316161993) used Morphe Patcher 2.9.1. All 37 BlueIT patches and Disable Play Store updates applied as an update on the same device. The cold start and first 100 seconds produced no new matching crash log entries. The version warning disappeared. The remaining 19 warnings were diagnostics sent through standard output under the Manager's bundled OpenJDK runtime.

| Surface | Observed on the device |
| --- | --- |
| Friends and Home | The Friends heading, navigation inset and main description are legible. The Friends search icon, inline translation action, spoken captions and pale repost label can still lack contrast. |
| Comments and sharing | The close glyph, reaction outlines, sort rows and both share controls are visible. Thin white arcs remain at the corners of the sort popup. |
| Community and profile | Community gutters are dark, titles and counters are visible. Individual preview corners still show white pixels. Own-profile view counts are readable. |
| Search | The placeholder and feedback sheet are legible. The LIVE renderer also recolored the panel behind its labels, causing very low contrast. |
| Messaging | The composer hint, timestamps, read status and shared-video bylines are legible. The Inbox invitation action is still pale on cyan. |
| Activity center | The embedded landing page and the native advertising history header and content are light. The native subpage has distinct WebKit and RecyclerView bodies. |

Both emulator profiles passed install, launch, UI, 38 function checks and 27 feature-flag checks. API 35 also passed the upgrade from 46.7.3. Static linkage checks covered 110 targets and 295 calls with no missing references. These checks cover installation, dispatch and configuration. They do not prove every server-dependent behavior or every visual state.

## Physical comparison with 1.2.3-dev.484249

The [candidate build](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52319262791) passed all ten jobs after one retry for an HTTP 403 while downloading a tool. On the A56 the same 38 patches installed in place. Manager reported zero warnings. The native contract diagnostics appeared at INFO, and the 100-second cold start observation recorded no matching crash entries.

- The Activity center settings page and the native advertising activity page including the embedded empty state were dark. The WebKit landing page stayed white even after returning from both subpages. The separate link list was identified using layout metadata and was not checked visually.
- The Friends title, video translation action and spoken captions were readable. The magnifier stayed dark. Closing Search could leave a white strip under the navigation bar.
- LIVE recommendations had a readable heading and lower rows. Two gradient rows at the top still lost contrast. The invitation label on cyan also remained pale.

## Physical comparison with 1.2.3-dev.484250

The [candidate build](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52321875637) passed all ten jobs, with 39 unique successful isolated patch applications across six groups. The device installed 38 patches with zero warnings. No matching crash appeared during the first 100 seconds after opening TikTok.

The invitation text and the navigation inset after leaving Search were fixed. A remaining light edge and halo affected the first two promoted LIVE rows. The Friends title was legible but the search icon stayed dark. The Activity center landing page remained white after the delayed checks and after returning from the dark ad activity page. The next comparison needs to distinguish detecting the WebKit container from actually styling it.

## Physical comparison with 1.2.3-dev.484251

The [candidate build](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52324433032) passed all ten jobs. The two Android profiles each passed 38 function checks and 27 feature-flag checks. All 39 isolated applications passed. On the A56 the update applied 38 patches with zero warnings and the process stayed up without matching crash records for the first 100 seconds.

- The Activity center overview stayed white on first launch. A numeric diagnostic confirmed that the dark palette and the WebKit container were both available, but the launch marker was missing. Returning from the ad activity tab positively identified the menu and turned the whole surface dark, including both system insets. It stayed dark across a trip to the Activity center settings. Both native destinations were dark on their own.
- The Friends magnifier and title were white. Author, caption, action counts and bottom tabs were legible. The small content disclosure beneath the caption was still dark.
- The top two promoted LIVE rows were legible without the white edge. The navigation inset stayed dark after closing Search.

## Physical comparison with 1.2.3-dev.484252

The A56 installed TikTok 48.4.2 in place with all 37 BlueIT patches and Morphe's Disable Play Store updates. Manager showed no warnings. The app opened and played a video. No process restart or new TikTok crash entry appeared during the first 100 seconds after launch.

- The first direct navigation from the profile drawer opened a dark Activity center without visiting a subpage first. Closing it and reopening it from the drawer produced the same result. All seven labels, the title and the back and settings icons were legible. The row icons remain dimmer than the labels.
- Activity center settings and the default empty ad activity tab both showed dark headers, content and bottom insets. The main page remained dark on both returns. No setting was changed.
- The temporary numeric milestone log was removed. The launch marker now survives an intervening pause. The regression tests check a pressed menu cell, neighboring cells and restoration of the video disclosure when returning to the default preset.
- The device owner confirmed that the other personal history pages were dark. The separate Ad reviews tab was the exception. A direct visual check reproduced a white page from the tab strip down to the navigation inset. Both web tabs use the same container ID. Selecting only the first matching node can miss the second page.

The [candidate build](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52326883667) passed all ten jobs including the API 35 upgrade and API 37 installation. The disclosure correction passed its automated scope and restoration check. The same disclosure did not appear during the initial physical comparison.

## Physical comparison with 1.2.3-dev.484253

[Candidate 484253](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52328827195) was installed over 484252 on the A56. The selected profile contained 37 BlueIT patches and one Morphe patch. Manager reported zero warnings. Video playback started, the process ID remained stable and no new TikTok crash lines appeared during the first 100 seconds.

- Activity center opened dark on the first attempt. Ad history and Ad reviews both rendered the empty state with a dark background, light headings and muted secondary text. The test switched from history to reviews, back to history and back to reviews. The white page below the tabs no longer appeared on either visit. Returning to the main menu retained the dark theme. The other personal history pages were not reopened during this comparison.
- Friends retained a white title and search icon over bright and dark scenes. The caption and author remained legible across two video changes. The specific AI disclosure from 484251 did not recur, so its physical verification remains open.
- A short-lived story notification over the profile showed nearly black text on a dark background. The regular profile header was readable again when the notification disappeared. The transient banner was absent from the retained layout samples. Distinguish it from the persistent profile and chat headers before applying a correction.
