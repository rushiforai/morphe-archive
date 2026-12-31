# CBC Gem developer menu reference

For CBC Gem `11.56.0.253300`, opened by tapping the version number at the bottom of
Settings (requires the opt-in **Unlock the developer menu** patch). This is CBC's
internal QA/debug menu ("Easter Egg"); many labels are in French in the app itself.
Options marked ⚠ sign you out, wipe tokens/settings, switch servers, crash, or restart
the app. Verify this list when the supported CBC Gem version changes.

## Main screen

- **Api:** spinner switching the backend environment (URL + client keys). ⚠ Switching
  between production and non-production signs you out; restart to apply.
- **Chromecast:** spinner choosing the Cast receiver app (production vs dev receiver);
  restart to apply.
- **DAL:** spinner for the analytics/logging endpoint — PROD (`dal.data.cbc.ca`) or STAGING.
- **SAS:** spinner for the web environment — PROD (`cbc.ca`), QA, or DEV.
- Opens the sub-screens below: Endpoint Switch, B2C Tools/Settings, Session Tools,
  In App Update Tools, In App Messages, Feature Flags Tools, Options In-app Review,
  Design, Design Compose, Network Dispatcher, and the subscription Easter egg.
- **Reset Add Show to Favorites Tooltip Display Limit** — resets the "add to favourites"
  nudge tooltip's display counter, so it can nag again.
- **Enable No Nudge Tooltip Display Limit** (switch) — toggles the display-limit
  preference for nudge tooltips.
- **Enable Rotation** (switch) — lets the app rotate (same preference the
  *Allow screen rotation* patch forces on).
- **Analytics: Activer les logs** (switch) — does nothing in this version: its handler is
  an empty stub in `EasterEggViewModel` and no preference backs it, so it always reverts
  to off. Analytics upload runs regardless.
- **Disable AB testing** (switch) — opts the app out of A/B test assignments.
- **Enchaînement continu: Délai inactivité en minutes** — editable auto-chaining
  inactivity timeout (minutes) before "Are you still watching?" stops playback.
- **Logstash: Synchronisation des données interval (secondes)** — editable
  analytics-upload interval in seconds; applies immediately.
- **Access Token / Rc id / Visitor id (AppSetId) / Session id / Device id /
  Urban Airship Channel id** — each row shows the current value; tapping copies it to
  the clipboard.
- **TEST CRASH** — asks for a delay in seconds, waits, then crashes the app with a test
  exception. Debug builds only (inactive in this release build).
- **Clear Settings Cache** — ⚠ clears the cached app/remote configuration; the app
  refetches it next start.
- **Restart the App** — ⚠ confirms, then restarts the app (how you apply environment
  changes).

### Consent Management Platform (CMP) section

Shows `Disabled` or the current consent state: Subject to Consent, Publisher Privacy
Treatment, and Personalized Content values, plus the consent string (**Consent String**
copies it). **Update** re-reads the current values; **Reset** ⚠ wipes the stored consent
choice ("CMP Reset Complete").

<details>
<summary>Endpoint Switch (“Modifier les endpoints”)</summary>

One row per API call (20: Catalog Catchup/Category/Event Guide/Home/Section/Browse/Show/
Search/Collection/Live/Live Event/Settings, Profiling MyLineup/My favorites/Bookmarks/
In App Message/My account/My views/Playback Status, Subscription). Each **Mock** switch
answers that endpoint from canned data instead of the network (⚠ restart to apply); the
spinner under it picks which canned response, fetched live from a remote Postman mock
collection (no mock bodies are hardcoded in the APK).

</details>

<details>
<summary>B2C Tools/Settings</summary>

- **Raccourcir la vie des tokens B2C (24h-refresh/5min-access)** — shortens token
  lifetimes and ⚠ signs you out.
- **Remove Access and Refresh Token** — ⚠ deletes the stored access + refresh tokens.
- **Invalidate Access Token** — ⚠ overwrites the stored access token with a fake value.
- **Invalidate Refresh Token** — ⚠ overwrites both tokens with a fake value (bug in
  this version).
- **Refresh Access Token** — forces an access-token refresh using the stored refresh token.
- **Login User Member / Telus / Premium** — signs in with hardcoded CBC test accounts
  (only shown when logged out).
- **Logout \<email\>** — ⚠ signs out the current account (only shown when logged in).

</details>

<details>
<summary>Session Tools</summary>

One switch: **Short-Term Policy Lifespan** — makes the next sign-in issue short-lived
tokens (24h refresh / 5min access policies for password, token-exchange, and PKCE flows).
No restart or sign-out by itself; takes effect at next sign-in.

</details>

<details>
<summary>Feature Flags Tools</summary>

Each flag row shows a **Remote / Off / On** override selector (Remote clears the override,
back to Firebase Remote Config) and the current **Remote value**. Flags in this version:
`amazon_iap_enabled`, `compose_migration_enabled`, `is_cmp_enabled`, `is_rdi_enabled`,
`network_interceptor_enabled`, `offline_interceptor_enabled`,
`player_inactivity_auto_close_enabled`.

</details>

<details>
<summary>Subscription Easter egg</summary>

- **Test Multi-Subscription Screen** (under "New Features") — test plan list with real
  **Subscribe** buttons (⚠ real billing flow) and **Unsubscribe** (⚠ opens the Google
  Play or Amazon subscriptions page). The card also shows where the product list came from.
- **Subscription Selection Screen** — ⚠ opens the real subscription-selection flow.
- **Enable RDI Mode** (under "RDI Preview") — makes the subscription marketing screen
  show the French RDI version; ⚠ restarts the app.

</details>

<details>
<summary>In App Messages</summary>

Lists messages you have read. **Mark all as unread** ⚠ clears the whole read history;
per-message **Mark as unread** ⚠ makes that one message show again.

</details>

<details>
<summary>In App Update Tools</summary>

- **Display Mandatory update** — shows the fake full-screen forced update (version "9.9.9").
- **Display Modal update** — shows the dismissible modal/reminder variant.

</details>

<details>
<summary>Options In-app Review</summary>

Editable counters (total/session media viewed, player fatal errors this session, prompts
shown) and dates (last prompt try, install date with a clear button); editors persist
immediately. **Show app review dialog** runs the real rating-prompt eligibility check
(installed >5 days ago, media-viewing thresholds, <2 prompts shown) and launches Google
Play's review flow if eligible.

</details>

<details>
<summary>Network Dispatcher</summary>

Read-only HTTP inspector: recorded requests grouped by host; each event opens a detail
view with Request/Response tabs. The Request tab shows general info, headers,
Authorization, and the request body; the Response tab shows headers only — response
bodies are recorded but not displayed in this version. No clear, delay, or mocking
controls. Recording is off by default: the interceptor is only installed when the
`network_interceptor_enabled` feature flag is on at app startup — set it to **On** in
Feature Flags Tools, then restart the app, or this screen stays empty. It also only
covers the app's API client, not the player's media requests.

</details>

<details>
<summary>Design / Design Compose</summary>

Component galleries in the classic Views toolkit (Boutons, Couleurs, Typographie,
Ratings, Premium Tags, Lineup Cards, Modals, Badges, Lineups, Alerts, Text Inputs,
Page Header) and in Jetpack Compose (Layout, Colors, Typography, Icons, Buttons, Tags,
Badges, Rating, Cards, Search Card, Promo Banner, Settings, …). Sample UI only;
interactions fire toasts or demo dialogs and change no app state.

</details>
