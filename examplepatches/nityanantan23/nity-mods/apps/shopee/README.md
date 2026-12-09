# Shopee MY — in-app Morphe runner

Included in [Nity Mods](../../README.md), targeting **com.shopee.my 3.87.12 (38712)** only.

## Recommended selection

Use Morphe Expert mode and Recommended patches. This selects six patches:

- Nity rewards dashboard
- Direct Coins navigation
- Daily reward queue (Malaysia time)
- In-app reward runner
- In-app daily check-in
- In-app Farm harvest and watering

The legacy Accessibility engine and six legacy action selections are now disabled by default. They remain available individually. When the in-app runner is selected, the legacy runner stays idle. The recommended build adds no Accessibility service and requires no Accessibility grant or standalone assistant.

Tap the small NITY button inside Shopee (or long-press the launcher icon → Coin rewards), then Start in-app runner. Enable Automatic daily session for one attempt per Malaysian calendar day after your chosen time (default 09:00) when Shopee is visible and the phone is unlocked. While foreground, the due time is checked every 30 seconds; paused apps do not run. This is not silent locked-phone background claiming. STOP is attached to Shopee’s own window; leaving the app stops a session.

## Execution

Check-in runs first against the live Coins native views. The runner presses an available explicitly labelled check-in control once, or moves on when no such control is present. It does not reset the claimed state. Farm is opened through the live Coins entry.

Farm runs only in the visible `https://games.shopee.com.my/farm/` WebView. The bundled script locates the game’s Egret scene controls and dispatches their normal touch events, without screenshots, screen-coordinate templates, private reward API requests, balance edits or quota changes.

Coin-labelled seeds include “1 Coin OR item” options; the actual prize can therefore be an item. It handles a ready Harvest Now control, the highest available free coin-labelled seed with verified selection, and up to three own-plant watering actions. An action is not retried until the expected water state changes. Missing/ambiguous controls, sold-out seeds, unconfirmed selection, unknown dialogs, login or verification stop the session. Limits: 90 seconds and eight actions. Reward confirmations end the run.

Friend assistance and rainwater remain **legacy-only** for this release. Go rolls and Live automation remain pending: the inspected Go Play Now button returned Home, and Live repeatedly showed a network-connection error. The hosted game can change independently of the APK, so unknown structures stop instead of guessing.

## Optional Tap & Win

Select **In-app Tap & Win free taps** separately in Morphe. It is disabled by default. Review and join the actual Trip.com campaign manually first, then enable its joined-campaign switch in Coin rewards. Open its Tap & Win page in Shopee Prizes, tap NITY on that page, and select **Run free taps on the open campaign**. Return to that page if another screen is resumed.

This is an on-page session, separate from the daily check-in/Farm queue. It is bound to the inspected campaign identity and artwork, ending 12 December 2026 Malaysia time. It stops on campaign changes, existing unknown results, paid prompts, verification, exhaustion, missing counter confirmation or a 90-second limit. Each tap requires a counter decrease and a recognized prize result before another tap. It does not buy taps, browse shops, send shares or join new campaigns. Prizes can be tickets or vouchers instead of coins.

During adapter discovery after the user joined, five free taps produced a Golden Ticket, three **1 Shopee Coin** results and a Travel Insurance Voucher; remaining taps changed 8 → 3 and the wallet changed **12 → 15**. This discovery used the production JavaScript via the temporary diagnostic connection; the integrated runner subsequently used the remaining two free taps after a confirmed 3 → 2 initial tap. The last visible prize was a Golden Ticket. Shopee replaced the exhausted numeric counter with Free Tap / Get more tap; the runner stopped with counter unavailable and preserved that final result instead of following the offer. See verification.json.

Additional earning activities are listed in Coin rewards with their current support status. Candy, Bubble and Fruity involve gameplay; real purchase reviews and cashback require eligible purchases. [Official coin guide](https://help.shopee.com.my/portal/4/article/78479?previousPage=other+articles).

## Phone evidence and limits

On 8 December 2026, the diagnostic Farm adapter invoked the actual game’s ready Harvest control. Shopee displayed **5 Coins**, and the Coins balance increased **7 → 12**. This action used the same game-event mechanism as the production adapter, through the temporary diagnostic connection. That is separate from testing a second mature harvest through the integrated runner; no second ripe plant was available.

The integrated build installed in place with Morphe’s signing identity and retained the account. Android reported no enabled Accessibility services. Its native dashboard, manual start and Farm unavailable-seed state were observed. A verification puzzle was completed manually by the user.

Today’s check-in was already claimed, so an unclaimed-day check-in payout is **not verified**. The integrated runner selected and planted the available 1 Coin OR 1 Shed Item seed after excluding sold-out higher seeds. Shopee showed a Shed Item plant. A subsequent integrated run completed three watering actions, consuming water 75 → 0 and advancing plant stages. The eventual harvest reward is pending maturity. Watering limits/state changes, duplicate harvest prevention, origin/visibility guards and unknown dialogs are covered by 18 Farm JavaScript checks; the joined draw has 14 state checks; verification and custom Malaysia daily-time boundaries have 17 Java checks. Fixtures do not establish server reward credit.

See [verification](verification.json) for the final release test record. Original APK/XAPK files, signed app builds, account screenshots, tokens and signing keys are not distributed. Temporary WebView debugging used for discovery is absent from the production extension.

## Build

From the repository root, with JDK 25, Python 3.9+, Android platform 36 and build-tools 37.0.0:

```sh
python3 apps/shopee/scripts/build_mpp.py
node apps/shopee/tests/farm-runner.test.cjs
```

The build compiles both generated legacy Kotlin and the custom `app/nity/inapp/InAppPatches.kt`, then the Java extension and its bundled Farm and draw adapters. It uses pinned official Morphe Desktop 2.6.3 and Gson artifacts, and Kotlin 2.4.21 from Gradle 9.9.3. A Gradle wrapper is supplied by the Belanje project. No original APK is needed to compile a patch source.

`patches.json` records the selection manifest; the custom Kotlin is maintained alongside generated Kotlin. Do not regenerate the legacy Kotlin through an older Studio template: it would overwrite the changed defaults and daily dependency. Build this source using the supplied script.
