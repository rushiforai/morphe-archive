# Changelog

For the full feature list and the menu paths, see the [user guide](docs/USER_GUIDE.md). Build numbers below identify internal Android builds. Public Morphe bundles are published as GitHub releases.

Releases before v1.0.0 are in the [early history](docs/EARLY_HISTORY.md).

## [1.0.8](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8) (2027-01-02)

Stable release of everything in the v1.0.8 pre-releases (dev.1 to dev.9), plus three small fixes. **Update recommended for everyone**: entries changed or deleted while a sync was running could stay on the phone, with every sync method.

**Before you start**

- **Coming from 1.0.7?** Update before you use **Change sync method** or **Dropbox folder**: 1.0.7 erases payee and transfer rules, notification profiles and the bank connection on the phone when you do.
- **Did an entry stay on the phone although everything looked sent?** The fix works for new changes. To send an older entry again, edit it on the phone, for example its memo. If you deleted it, delete it on the other device too.
- **Check your skipped categories for Available → 0.** A checked category still keeps the money left in it, but its overspending is now covered. A category set to carry its debt to the next month keeps the debt.
- **Export a new settings backup** in **Plus settings**: it now includes goals, saved filters, Budgeting choices and bank options.

### Features

- **Budgeting**: groups fold, a tap on the month name shows the whole year, and a swipe changes the month. Every bulk operation lists its changes first and has **Undo**. Tap a red **Available** amount to cover it. Amounts save in the background, long names and large amounts fit, and **Available → 0** can cover only the overspending.
- **To review**: each card shows the category and the account the expense will get. **Skip older…** clears many old cards at once, with **Undo**. **Always ignore with the text…** keeps away adverts whose number changes every day.
- **Bank notifications**: payments that came while Android had closed the app are read afterwards, if their notifications are still in the status bar. **Learn from a notification** marks the amount, payee and account by itself. **Notification diagnostics** shows one row for each bank.
- **Refunds** get the category of the matching purchase instead of being proposed as income.
- **Enable Banking review** (EU only, preview): one window for each transaction, fewer questions about scheduled payments, and when one bank fails the others still download. Plus reminds you 7 days before a consent ends.
- **Scheduled transactions**: choose **Outflow** or **Inflow** instead of typing a minus, and change the account of an existing schedule.
- **Sync status** names the device whose file is damaged or missing and says what to do. Until now it showed a successful sync.
- **Reports** open transactions for editing, and the CSV export follows the region of the phone.
- **Plus settings** in four groups, one look for all windows, and clearer labels for screen readers.
- **App icon without a white frame**: a new patch, on by default.

### Bug Fixes

- **The counts in the menu** (new in this release): **To review** and **From bank** kept the old number after you had dealt with the cards. They are now right as soon as you come back.
- **Notifications without an account number** (new in this release): **Account and payee…** on the card now asks which account they are for and remembers it. Until now you had to choose it every time or look for it in **Payees and accounts**.
- **A direction read wrongly** (new in this release): when a notification was read as an expense but was an inflow, or the other way round, the corrected form was refused. Plus now asks once and saves it.
- **Sync, every method**: an entry changed or deleted during an upload was marked as sent, and other devices never got the change. This was in the original app.
- **Folder, Koofr and WebDAV**: an interrupted upload could stop sync for good. Sync now goes on by itself, also after the server asks for a pause (HTTP 429). WebDAV servers that tell upper and lower case apart open a budget made on the computer; this was checked with a test server, not with a real Nextcloud.
- **Device letters**: a failed check or an unreadable device file could silently give the phone a new letter. Plus now stops and asks.
- **Scheduled transactions** (Dropbox): one schedule without a category stopped the phone from entering all of them.
- **Duplicates**: a transfer or a scheduled payment that the bank booked up to five days later is now suggested with **Already in YNAB?**. A shop written in capitals by the bank no longer becomes a second payee.
- **Budgeting calculator**: 1000 × 1.085 gave 1090 instead of 1085.
- **Reports**: categories left out of a report could change after the budget was loaded again. Hidden categories show under their own name.
- **Bank import**: a card hold without a booking date blocked the whole bank, and a payment sent twice was proposed twice.
- **Notifications**: accounts masked with one star, payments without a title line and amounts without decimals are handled.
- **Android backup** no longer contains the WebDAV password or bank connections. Enter them again after a restore.
- **During a sync**, opening reports could close the app, and other Plus screens could freeze.

### Notes

Checked on Android 14 and 16 emulators with all patches on: the full set of checks of the pre-releases, two phones changing the same schedules, random input, and updates from 1.0.7, 1.0.8-dev.6 and 1.0.8-dev.9 on a copy of a real budget. On an Android 6.0 emulator: a fresh install opening the Plus screens. The pre-releases were also used on a real phone with a real budget. The round trip with YNAB 4 for Windows was not repeated for this version. The full list for each pre-release is in the [changelog](https://github.com/ysosrsss/classic-budget-plus-patches/blob/main/CHANGELOG.md).

## [1.0.8-dev.9](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8-dev.9) (2026-12-30)

A pre-release about **bank notifications**: fewer missed payments, fewer duplicates, and simpler screens. It does not change how the budget is saved or synced.

### Features

- **Payments that came while the app was closed in the background.** Some phones end apps to save the battery, and a payment that arrived then was missed. Plus now reads the notifications that are still in the status bar as soon as Android connects it again. A notification you had already swiped away cannot be read.
- **Learn from a notification** marks the amount, the payee and the account by itself, and a “+” before the amount selects income. Usually you only check it and tap **OK**. The window needs less scrolling.
- **Always ignore with the text…** on a **Not recognized** card: choose a part of the title or text, for example “You still have”, and adverts whose number changes every day stay away. Payments that a profile reads still arrive. **To review → Tools → Always ignored** lists and changes these texts.
- **Notification diagnostics** is easier to read: what works, one row for each bank, and the payments not recognized lately. It also shows since when notifications arrive without a break. The full report is under **Technical details** and in **Copy status**.

### Bug Fixes

- **A transfer could be added twice.** A top-up imported from one bank was not recognized when the other bank sent its notification two or more days later. A transfer not yet cleared on that account is now suggested with **Already in YNAB?** for up to five days.
- **A scheduled payment taken after a holiday** was not recognized either. An entry made by a schedule is now suggested for up to five days.
- **A bank app's empty notification**, repeated every second or two, no longer hides the last result in the diagnostics.

If payments are still missed, allow YNAB Plus to run in the background without battery limits in Android settings.

## [1.0.8-dev.8](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8-dev.8) (2026-12-26)

A pre-release about **Available → 0** in Budgeting and **WebDAV sync**.

**Check your skipped categories.** The list for **Available → 0** now works differently: a checked category still keeps the money left in it, but its overspending is covered. Until now nothing in a checked category changed. A category set to carry its debt to the next month keeps the debt, as before.

### Features

- **Available → 0 covers overspending in skipped categories.** Example: you put money aside every month for a bill that comes every three months. The category keeps its savings, and when the bill is higher, the app adds what is missing. To let a debt go on in a category, tap the category in the table and choose **When money runs out…**.
- **The list of skipped categories** marks the checked ones whose debt goes on. **ⓘ** in its title explains what the list does.
- **WebDAV servers that tell upper and lower case apart**, for example Nextcloud on Linux: a budget made on the computer now opens. Checked with a test server so far, not with a real Nextcloud. Try it on a copy of your budget first.

### Bug Fixes

- **Koofr and WebDAV: too many requests.** When the server asked for a pause (HTTP 429), sync stopped until you started it yourself. It now waits and goes on by itself. **Sync status** shows the time of the next attempt and **Try now**. After a refused download it no longer says that everything was sent.
- **Payment notifications with an amount without decimals**, such as “100 zł”, now appear under **Not recognized** when no profile reads them. Some advertisements with an amount can appear there too.
- **Clearer texts**, among them the two choices under **When money runs out…**.

## [1.0.8-dev.7](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8-dev.7) (2026-12-26)

A pre-release about **reliable sync**: an entry changed while a sync is running is no longer marked as sent, folder, Koofr and WebDAV sync recover after an interrupted upload, and opening a Plus screen during a sync no longer freezes or closes the app.

**Did an entry stay on the phone although everything looked sent?** The original app marked an entry as sent also when you changed it during the upload. This is fixed for new changes. To send an older one again, edit it on the phone, for example its memo. If you deleted it, delete it on the other device too.

### Features

- **App icon without a white frame** (new patch, on by default): the original icon fills the whole launcher tile on Android 8 and newer.
- **Missing changes are no longer silent**: when a file from another device is damaged or missing, **Sync status** says which device it is and what to do. Until now it showed a successful sync.
- **Report export** follows the region of the phone, so a Polish or German spreadsheet opens the file with separate columns and correct decimals.
- **Faster on large budgets**: totals after each incoming sync, the notification history and the trends report.

### Bug Fixes

- **Entries changed or deleted during an upload** were marked as sent, and other devices never got the change. This was in the original app, with every sync method.
- **Folder, Koofr and WebDAV**: after an interrupted upload and one more entry, sync stopped for good. It now goes on, also on a phone that is already stuck. A change of a few thousand entries at once was refused, and **Load the budget again** could fail after an interrupted sync.
- **During a sync**, opening reports could close the app, and Budgeting, **To review** and Plus settings could freeze. They now wait and say so.
- **Change sync method** and a change of the folder erased the passcode and three settings of the original app.
- **A conflict in a scheduled split or transfer** disappeared without a trace. It is now shown. After you resolve a conflict, the category balance is right at once.
- **Scheduled transactions** (Dropbox): one schedule without a category, or a split with such a part or with parts that do not add up, stopped the phone from entering all of them. YNAB on the computer allows such a schedule. The others are now entered, and the list says which one needs a correction.
- **Budgeting calculator** rounded the number you multiply or divide by to two decimals: 1000 × 1.085 gave 1090 instead of 1085.
- **Categories and payees left out of a report** were remembered by a row number. After the budget was loaded again, or in another budget, the report could silently leave out a different category.
- **Reports**: a custom range you cancel halfway no longer changes the report, and a group that a refund brought to zero stays on the list.
- **Hidden categories** show under their own name, with the group they came from, in reports, the bank review, conflicts and schedules.
- **Bank import**: a card hold or a cancelled payment without a booking date blocked the whole bank, a payment sent twice in one download was proposed twice, and a review opened days later showed a false difference. A booked hold no longer turns a reconciled entry back into a cleared one. **Adjust to the bank** now needs data downloaded today.
- **Notifications**: a payment message without its title line was not recognized, and of two payments with the same text that Plus could not read, for example the same ticket on two days, only one was kept. **Learn from a notification** could close the app after you left the screen.
- **One damaged bank name or notification profile** no longer blocks the others. With more than 200 names in **Payees and accounts** you can change or remove one again; the limit is now 500.
- **Hiding many categories** ended with “No room at the end of this list”.
- **Hide amounts** now also covers the overspending warning.
- **Export full app log** includes a crash that happened before a restart.
- **Your Koofr or WebDAV password** is no longer part of the Android backup. After a restore, enter it again.
- **Clearer texts**: correct names of buttons and screens, errors that say what to do, and report exports in Polish.

## [1.0.8-dev.6](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8-dev.6) (2026-12-25)

A pre-release about **speed and trust**: amounts in Budgeting save in the background, refunds from the bank are no longer proposed as income, and changing the sync method keeps your Plus settings.

**Coming from 1.0.8-dev.5?** Update before you use **Change sync method** or **Dropbox folder**: that version could erase rules, notification profiles and the bank connection on the phone when you did.

### Features

- **Faster saving in Budgeting**: saving an amount, **Zero month**, **Available → 0** and **Undo** no longer freeze the screen on a large budget. **Search transactions** opens faster too.
- **Fewer taps in the amount window**: the keyboard opens by itself, **✓** on it saves, and **Next ›** saves and goes to the next category.
- **Cover overspending**: tap a red **Available** amount to cover it from another category or from **To be budgeted**. The category menu has it too.
- **Skip older notifications**: when many cards wait in **To review**, skip those older than 7 days, before today or before a date you choose, with **Undo**. A newly imported profile asks only once whether it reads notifications correctly.
- **Scheduled transactions**: choose **Outflow** or **Inflow** instead of typing a minus, and change the account of an existing schedule. Plus no longer picks the first category for you.
- **Bank import**: when one bank fails, the others still download, and the screen names the bank and the reason. Plus reminds you 7 days before the consent ends and offers **Renew the consent**.
- **Settings backup** now includes category goals, saved filters, Budgeting choices and bank options. Export a new file: older ones do not have them.
- **One look for all windows**, including the questions, errors and calendar of the original app.
- **Recover a device letter**: works with your own Dropbox folder, a synced folder and Koofr, and offers old letters when all 26 are taken.

### Bug Fixes

- **Refunds from the bank** were prepared as income for this month. Plus now proposes the category of the matching purchase, or asks.
- **Change sync method** and **Dropbox folder** erased payee and transfer rules, the bank connection, notification profiles and Budgeting choices on the phone.
- **Unsent category changes** (name, note, order, hiding) were not counted: **Sync status** said that everything was sent, and changing the sync method could lose them.
- **Device letters**: a failed check, a conflicted copy or an unreadable device file could silently give the phone a new letter. Plus now stops and asks. With a synced folder, a phone interrupted while saving keeps its letter.
- **Amount window**: on Android 16 it could stay under the keyboard together with **Save**. With larger text, some suggestions were cut off.
- **Decimal comma** works in every amount field.
- **More than 32 saved conflicts** stopped the import of further changes.
- **A phone restored from an older backup** is told to load the budget again, with a button for it. **Sync now** could not help there.
- Entered data stays when you split the screen, windows stay open after a wrong entry, and warnings are easier to read in the light theme.

## [1.0.8-dev.5](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8-dev.5) (2026-12-23)

A pre-release about **Budgeting**: groups that fold, a quicker way to another month, amounts that are never cut off, and windows that show the result before you save.

### Features

- **Foldable groups**: tap a group to fold or unfold it, or the **Category** heading for all groups. The phone remembers your choice, and a folded group shows how many of its categories are overspent. The group menu opens with a long press.
- **Quicker month change**: tap the month name to see a whole year with **To be budgeted** and the number of overspent categories in each month. You can also swipe the table sideways.
- **Only cover overspending** in **Available → 0**: a checkbox that leaves positive balances in their categories. It is off at first, so the operation works as before. The phone remembers it once you apply the operation.
- **Every change listed before a bulk operation**: the window shows each category with its old and new amount, the categories you skip, and, for an earlier month, the effect on the current one. **Quick budget** shows the total of each method.
- **Edit a transaction from Budgeting and from report lists**: tap a transaction, then **Edit**. When you come back, the list and the budget are up to date.
- **Amount window**: it shows what will be available after saving and offers amounts based on earlier months. A tap on a positive **Available** amount opens it too.
- **Moving money** shows both categories before and after, and the category list shows what is available in each.
- **Category menu** in two groups, with the amounts of the month at the top.

### Bug Fixes

- **Large amounts in Budgeting** could lose their first digits or the minus sign. They now always fit, in a smaller size when needed.
- **Budget notes**: a message advised a **Refresh index** button that no longer exists. It now offers **Refresh now**.

## [1.0.8-dev.4](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8-dev.4) (2026-12-23)

A pre-release that makes **Budgeting** easier to read, lets you undo an operation on a whole month, and asks fewer needless questions in the bank review.

### Features

- **Undo in Budgeting**: after **Quick budget**, **Zero month** or **Available → 0**, a bar above the table offers **Undo** until you leave the screen. Amounts you changed later stay as they are.
- **Longer category names in Budgeting**: the amount columns take only the width they need, and a long name continues in a second, smaller line. The rows are as high as before.
- **Clearer bulk operations**: the window names the operation, shows the amounts before and after, and lists the categories to leave out by group.
- **Fewer questions about scheduled transactions**: in the bank review, a transfer near the day of a schedule used to wait under **To decide** even with another payee and another amount. Now it waits only when the amount is the same or close, the payee looks the same, or the payee is unknown. A schedule can still be chosen under **Save as**.
- **Reports start higher on the screen**, and the chosen view and period are filled in, so they stand out.

### Bug Fixes

- **Checkboxes in dark mode**: an empty checkbox on Plus screens was almost invisible. It now has a clear outline.
- **Month in the title**: some languages showed the wrong form of the month, for example “grudnia 2026” in Polish instead of “grudzień 2026”.
- **Dates and amounts**: transaction lists in reports show dates like the other screens, and the choices in the bank review show amounts with the currency.
- **Polish messages** for schedules that could not be saved, and shorter texts under **Devices** and the schedule list.

## [1.0.8-dev.3](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8-dev.3) (2026-12-22)

A pre-release that makes **To review**, the bank review and **Plus settings** simpler, and stops one shop from becoming two payees.

### Features

- **To review shows what will be saved**: each card has the category and the account the expense will get. **Account and payee…** is one short window, with **Only remember** when you do not want to add the expense yet.
- **Bank transactions in one window**: a new transaction shows its payee, category and account, and **Save as** replaces the two old menus. **Open in the form…** now opens the YNAB form before anything is saved, so a split, a memo or another payee no longer needs a saved entry first.
- **Plus settings in four groups**: bank transactions, **To review**, notification profiles and payee rules open with one tap. Nothing was removed.
- **Settled sync conflicts take one line**: tap one to compare both versions.
- **Back arrow** in the title bar of Plus screens.
- **Screen readers** read names, amounts and charts instead of internal labels. With amounts hidden, the amount is not read out.

### Bug Fixes

- **One shop, two payees**: “CORNER MARKET” from a bank and your “Corner Market” were saved as two payees. The payee you already have is now used. Existing duplicates stay as they are.
- **Wrong currency on the bank balance card**: in Polish the card said “zł” for every budget. It now shows the budget's own currency.
- **Lost “remember” choice**: in the bank review, the ticked option to remember a payee was forgotten when you then chose a category, a transfer or another entry. It is now kept.
- Dates look the same on all Plus screens, for example **22 Dec 2026**.

## [1.0.8-dev.2](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8-dev.2) (2026-12-22)

### Features

- **Refunds suggest the category of the purchase**: when a notification brings back exactly the amount you spent at the same payee in the last 180 days, **Add inflow** fills in the category of that purchase. Your own payee rule still comes first; without a matching purchase the suggestion works as before.

### Bug Fixes

- **Bank connections stay out of Android's backup**: a phone restored from a Google backup got the Enable Banking connections without the key they need. The budget and the other settings are backed up as before. After a restore, connect the bank and assign its accounts again.

## [1.0.8-dev.1](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.8-dev.1) (2026-12-19)

A pre-release that reads account numbers masked with a single star, as in Erste Bank Polska notifications.

### Bug Fixes

- **Accounts masked with one star**: a notification that names the account as `*1234` (one `*` or `•` before the last four digits) showed the account as **?**, so it could not be assigned to a YNAB account. Plus now reads it as `..1234`. The **Erste** profile in the catalog includes the account for this version (BLIK, account payments and incoming transfers); older versions keep importing the profile without it.

## [1.0.7](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7) (2026-12-18)

Stable release of everything in the v1.0.7 pre-releases (dev.1 to dev.12), plus one fix found in final testing. **Update recommended** if you use **To review** with **That's it**: a notification linked to an entry could be added a second time, and if you use two phones with schedules: a changed or ended schedule could lose the change.

### Features

- **Bank notifications Android hides.** Android 15 and later hide from Plus a notification they take for a one-time code; **To review** now shows such a payment with **Allow via Shizuku**, and **Notification profiles** has an **Android** card. **Notification fields** and **Notification diagnostics** (a checklist for each bank) show what Plus reads and why a payment was not added.
- **Notifications**: the amount is looked for in every field, **Not recognized** notifications are read again after a profile update, **Always ignored titles** can be undone, and a changed payee can be remembered as in the bank import.
- **Payees and accounts**: one place for payee rules, bank names (a name → payee or a transfer to one of your accounts, for every account or one), transfer rules and bank accounts, with cards in the Plus look.
- **Enable Banking review** (EU only, preview): several bank accounts in one YNAB account, **Compare from** a date, one YNAB entry for 2 or 3 bank transactions, category search, **Save and open in the form…**, your memo in the Bank/YNAB table, the purchase date for new transactions, and **From bank** opening at once with the last download. Downloads count against the bank's daily limit less (fixes HTTP 429 at many banks); the background download is once a day by default.
- **Sync conflicts**: choosing the version to keep now works in your own budget for plain transactions; the same schedule entered on two phones settles by itself.
- **Counts in app shortcuts**: **To review (2)**, **From bank (1)**.

### Bug Fixes

- **That's it leaves a trace in the budget** (new in this release): linking a notification to an entry with **That's it** puts the notification's marker in the entry's memo, so another phone does not offer it again. A card already linked, by you or by a bank import, no longer opens **Add Transaction** when tapped in **History**; it says which entry it is, with **Unlink**. **History** marks a transaction added from a notification **In YNAB** (was **Reviewed**) and hides **Add expense** on cards already in YNAB.
- **Schedule changes are no longer lost between two devices**: an end date, a new amount or a deletion made while another phone entered the due payment is merged; what cannot be merged is shown in **Changed on two devices**.
- **Balance check without false differences**: a schedule the bank has not shown yet (on its day, or up to 4 days over a weekend) and card holds not yet in YNAB are left out and named on the card; **Adjust to the bank** is not offered for a hold; a balance without a date counts from the day of the download.
- **Notification profiles**: updating a profile from the catalog no longer turns it off; a transfer rule to the paying account itself keeps the notification's name.
- **Enable Banking**: opening **From bank** during a download keeps the list; **Add again** for a deleted transaction works, also for transfers; **Always a transfer?** suggests the bank's name.

### Notes

Checked with all patches on: on Android 14 and 16 emulators, the full set of checks of the pre-releases (notifications, To review, bank review and balance card, sync conflicts, schedules changed on two devices, random UI input) and **That's it** with **Unlink**; an update in place from 1.0.6 on a copy of a real budget; on an Android 6.0 emulator, a fresh install opening the Plus screens. The pre-releases were also used daily on real phones with a real budget. The full list per pre-release is below.

## [1.0.7-dev.12](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.12) (2026-12-16)

A pre-release that stops false balance differences in **Bank transactions** when a schedule or a hold is still on its way.

### Bug Fixes

- **No false difference when a schedule and a hold meet**: on the day a schedule was due, a card payment still held by the bank and not yet in YNAB showed as a balance difference, with **Adjust to the bank** offered. Plus now leaves the schedule out first and then compares, so the account matches, and the card says how much of the holds is not in YNAB yet. The same applies next to a pending transaction imported from the bank.
- **Schedules due on a weekend or a holiday**: a scheduled entry the bank has not shown yet is now left out of the comparison for 4 days, not only on its own day, and the card names it with its date. After that it is listed under **In YNAB but not at the bank**, like any other entry.
- **An older download no longer raises an alarm**: when the bank gives no date for its balance, Plus now uses the day of the download. A purchase you enter today is not held against yesterday's balance.
- **Adjust to the bank is not offered for a hold**: when YNAB only lacks a payment the bank still holds, the difference stays visible, but the button is gone. The payment arrives from the bank once booked, and with an adjustment it would count twice.

## [1.0.7-dev.11](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.11) (2026-12-15)

A pre-release that keeps schedule changes when another device enters the due payment at the same time.

### Bug Fixes

- **Schedule changes are no longer lost between two devices**: if you set an end date, changed the amount or deleted a schedule while another phone, not yet synced, entered its due payment, each phone silently kept its own version, and the next payment could bring the old schedule back. Plus now combines the two: your change stays and the schedule moves to its next date; a deleted schedule stays deleted. If both devices changed the same thing differently, for example two different amounts, Plus does not guess: **Scheduled transactions** shows both versions, and the one you save on one phone goes to all devices. Splits and linked transfers work as before. It is enough for one of the phones to have this version, but update both so that either can show the notice.

## [1.0.7-dev.10](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.10) (2026-12-14)

A pre-release that keeps the purchase date of bank transactions and stops a false balance difference on the day a schedule is due.

### Bug Fixes

- **No false difference on a schedule's day**: YNAB 4 enters a due schedule in the morning, while the bank charges it later in the day and the bank data shows it later still. Until then the bank review showed a difference and offered **Adjust to the bank**, which would have counted the payment twice. A scheduled entry of the balance's day that the bank has not shown yet (not cleared, not matched) is now left out of the comparison and named on the card, for example “without the scheduled Spotify of 14.12, not shown by the bank yet”. For banks that give no date with their balance, the download day is used. Other entries of that day still count, and a schedule from an earlier day the bank still lacks is a real difference.
- **Purchase date for bank transactions**: a new transaction from the bank is entered with the day of the purchase when the bank gives it, not the later booking day. A pending transaction keeps its date when the bank books it. Entries you made yourself or from a notification keep their date as before. The transaction details show both dates when they differ.

## [1.0.7-dev.9](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.9) (2026-12-14)

A pre-release that lets you resolve sync conflicts in your budget and stops warning about a schedule entered on two devices.

### Features

- **Choose the version in Sync conflicts in every budget**: choosing a version, the values or the note to keep was limited to test budgets. It now works in your own budget for supported plain transactions (not cleared, not split or a transfer). Plus checks both versions again before it saves one new version, which syncs to your other devices and YNAB 4 desktop like any edit.

### Bug Fixes

- **Same scheduled transaction on two devices**: when two phones enter the same due schedule before they sync, YNAB 4 gives both the same transaction and the identical versions raised a conflict warning. Such a conflict now settles by itself and is listed under “Settled: the same scheduled transaction”. Only identical, uncleared and unapproved entries of the same schedule date count; any other difference still asks you.

## [1.0.7-dev.8](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.8) (2026-12-14)

A pre-release that reads waiting notifications again after a profile update and lets you undo “Always ignore”.

### Features

- **Not recognized read again**: notifications waiting in **To review** as “Not recognized” are read again with the current profiles each time you open **To review**. After you import or update a profile from the catalog, a notification it now recognizes becomes a normal card to enter, without **Create a rule**; a short message says how many.
- **Always ignored titles** in **To review → Tools**: the titles you chose to ignore always, with their app. Tap one to stop ignoring it; its new notifications show again (ones ignored before are not brought back).

## [1.0.7-dev.7](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.7) (2026-12-14)

A pre-release that opens a bank transaction in the YNAB form, shows your own memo in the bank review, and explains a balance that is a day behind.

### Features

- **Save and open in the form…** in a bank transaction's details (new and matched ones): saves that one transaction, then opens its entry in the original YNAB form for a memo, a split, another payee or category, or the form's payee rule. It is saved first, so the bank link is in place and nothing is entered twice; closing the form without changes keeps the entry as saved.
- **Memo** in the Bank/YNAB table: the memo you typed on the YNAB entry (or on its schedule), without Plus markers or the bank's own text. The row is shown only when there is one.

### Bug Fixes

- **Balance a day behind the bank**: when the bank's balance is dated earlier than YNAB entries (Revolut's balance of yesterday, a subscription entered today by its schedule and not charged yet), those entries are left out of the comparison and the card says so (“without 1 entry dated after the bank balance of 13.12”) instead of showing a difference. They are left out only when that brings YNAB nearer to the bank.
- **Payee rule dialog** (**Plus settings → Account suggestions → Payee rules**) has the Plus look: account and category are rows with search instead of Android drop-downs, and the title and buttons are no longer in the old style.

## [1.0.7-dev.6](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.6) (2026-12-13)

A pre-release for banks that refuse downloads with HTTP 429.

### Bug Fixes

- **Enable Banking: HTTP 429 after a few downloads a day.** Many banks allow only about four downloads a day without the customer present, and every download from Plus counted as one. **Download** and **Refresh from the bank** now tell the bank that you started them (the headers Enable Banking asks for: the app and the phone's network address, plus any the bank requires), so your own downloads are not limited that way. Background downloads stay without them, as Enable Banking requires. If a bank rejects the headers, Plus remembers it and asks that bank as before.
- **Background download is once a day by default** instead of on every open (at most every 15 minutes), leaving the bank's daily limit for your own downloads. A setting you chose stays. The HTTP 429 message now says to try again in a few hours.

## [1.0.7-dev.5](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.5) (2026-12-13)

A pre-release for several bank accounts in one YNAB account, a start date for the bank comparison, one entry typed for several bank transactions, and category search in the bank review.

### Features

- **Several bank accounts in one YNAB account** (for example a main account and a card account both kept as “Checking”): the account card compares YNAB with the **sum** of the bank balances (“Bank · booked · sum of 2 accounts”) instead of showing no balance. A move between those bank accounts (−500 on one, +500 on the other within 2 days) is skipped with “a move between your bank accounts … nothing to enter” instead of two lines to do.
- **Compare from**: when you assign a bank account, Plus asks from when to compare it with YNAB: **From today** (earlier transactions are already in YNAB), **From a date…**, or **The last 90 days**. Bank transactions and YNAB entries before that date stay out of the review and of **In YNAB but not at the bank**; the balance is still compared in full. Change it later in **⋯ → Compare from**.
- **One entry for several bank transactions**: when a YNAB entry was typed as the sum of 2 or 3 bank transactions (two 4.40 tickets as 8.80), they go to **To decide** as “One entry for 2 transactions?”. **Match together** links them all to that entry (amount, payee and category stay, the entry is marked cleared); **Separate transactions** keeps them apart. Plus never guesses when two different sets fit.
- **+ category** on a bank review card opens the category window with **Search categories**, with the payee's previous category starred at the top.

## [1.0.7-dev.4](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.4) (2026-12-12)

A pre-release for clearer payee rules and bank accounts, and bank names limited to one account.

### Features

- **Payee rules** use the same cards as **Payees and accounts**: what the payee is or contains → category · account. Tap a rule to edit it; **Remove** is in that window, and **Removed “…” · Undo** stays at the top of the list (the ✕ that removed a rule at once is gone). Removing a bank name in **Payees and accounts** can be undone the same way.
- **Bank accounts: one card per bank.** Each row is a bank account number → YNAB account, for example “…2506 → Checking · Notifications and Enable Banking”; the same number from a notification and from Enable Banking is one row. Then **No number in the alert** and **Add account number…**. The banks come from the profiles that are on and the Enable Banking connections.
- **Applies to** in **Bank name → payee**: payments from every account (the default) or from one account only. For example “Revolut” from your main account is a top-up of Revolut, while the Revolut plan fee paid from Revolut keeps its own payee.

### Bug Fixes

- **Notifications**: a transfer rule to the paying account itself (for example a Revolut fee paid from Revolut) made the payee the text “Transfer : Revolut”; the name from the notification is kept now, as in Enable Banking.

## [1.0.7-dev.3](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.3) (2026-12-12)

A pre-release for payees from notifications, one place for payees and accounts, a fix for catalog updates turning a profile off, and a consistent look.

### Features

- **Remember the payee from a notification.** When you change the payee in Add Transaction opened from **To review** and save, Plus asks **Remember the payee?**, as the Enable Banking import does. The rule matches every name containing a text, suggested without the store number (“Biedronka11” → “Biedronka”), so later shops of the chain get your payee at once.
- **Account and payee…** on a **To review** card has the same “containing” text instead of the exact name from the notification.
- **Notification diagnostics** starts with a checklist for each bank: access, notifications Android hides, the profile, the bank app, the last payment read and the account link, each with where to tap. Two or more unread notifications since the last payment warn that the bank may have changed its notifications.
- Receipt notes (**no rule for this title · kept in To review** and others) are shown in Polish with Polish screens.
- **Payees and accounts** (was **Accounts and payees**) is one place for everything that turns a bank name into a YNAB entry: **Payee rules**, **Bank names** (a name from the bank or a notification → payee or transfer), **Transfer rules** (tap to remove) and **Bank accounts** (notification and Enable Banking). Open it from **Notification profiles**, **Plus settings → Account suggestions → Payees and accounts…** or one button in the Enable Banking settings. Payee rules still work on their own.
- **See what happens next.** The **Bank name → payee** window (was **Payee in YNAB for this name?**) shows what the payee rule then fills in, for example “Then the payee rule fills in: category Groceries · account Checking”, or that the entry becomes a transfer.
- The remaining plain Android buttons (sync choice, WebDAV, Folder, payee rules, dialogs) use the Plus look; **Payees and accounts** explains an empty notification section.

### Bug Fixes

- **Notification profiles**: updating a profile from the catalog turned it off, so bank notifications stopped being caught until it was turned on again. A profile that was on now stays on (only the first transaction asks to confirm it); a new profile still starts off.
- **Account and payee…** on a **To review** card offers **Transfer to an account…** again.
- **Always a transfer?** suggests the bank's name, never a generic description such as “Card purchase”, “Transfer” or “Top-up”.


## [1.0.7-dev.2](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.2) (2026-12-11)

A pre-release for bank notifications Android hides from Plus, top-ups of your own accounts and a faster **From bank**.

### Features

- **Allow via Shizuku.** Android 15 and later hide from apps like Plus a notification they take for a one-time code; a card payment with a shop number can look like one. When that happens, **To review** shows the payment Android hid with **Allow via Shizuku**: one tap with [Shizuku](https://shizuku.rikka.app/) (or Shizuku Next) running, instead of the adb command. **Copy the command** stays for a computer or Termux.
- **Android card** in **Notification profiles**: notification access and notifications Android hides, each with its state and a way to undo it, through Shizuku or the Android settings.
- **Transfer to an account.** A payee rule can point to one of your accounts: **Transfer to an account…** in **Payee in YNAB for this name?** and in **Accounts and payees**. A notification or a bank line with that name (for example a top-up of another account) then becomes a transfer, with no category to choose.
- **Accounts and payees** uses the same cards and rows as the other Plus menus.
- **From bank opens at once.** The last download is kept on the phone (outside Android backup) and opens without waiting for the bank, with **Downloaded …**, **Refresh from the bank** and, after a newer background download, **Show newer data**. **Background download → Only on demand** (was **Off**) downloads only when you ask.
- **Counts in app shortcuts**: **To review (2)**, **From bank (1)**.
- **Keep deleted can be undone**: **⋯ → Already imported** shows it as **Kept deleted · tap to add again**.

### Bug Fixes

- **Notifications**: the amount is looked for in every field of an unknown notification, not only the first one.
- **Enable Banking**: opening **From bank** again during a download no longer throws away the downloaded list; the screen shows the progress instead of buttons.
- **Enable Banking**: **Add again** for a transaction deleted in YNAB was refused as "already in the register"; a deleted transfer comes back as a transfer.
- **Always a transfer?** no longer suggests a bare reference number, and does not ask when a payee rule already makes the transfer.

## [1.0.7-dev.1](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.7-dev.1) (2026-12-10)

A pre-release for a bank notification that was shown in full in the status bar, yet Plus saw only the app's name as its title and no amount, so the payment was not added.

### Features

- **Notification fields.** **To review → Tools → Notification fields** lists every field of the notifications now in the status bar from apps with a profile switched on, and what Plus reads from them. **Copy (digits hidden)** copies it with every digit turned into 0, so it can be shared to fix a profile without sharing amounts or account numbers.
- **More of a notification is read**: the messages and senders of chat-style notifications, and the text of a notification drawn with the app's own layout when its standard fields carry no amount.
- **Notifications hidden by Android.** Android 15 and later give notification-reading apps a placeholder instead of a notification it takes for a one-time code: the app's name as the title and "Sensitive notification content hidden" as the text. Plus now says so in **Recently skipped** instead of "no amount in the text", and the status at the top of **To review** shows the command that lets Plus read such notifications: `adb shell cmd appops set --user 0 <Plus package> RECEIVE_SENSITIVE_NOTIFICATIONS allow` (from a computer, or from the phone itself with wireless debugging).

### Bug Fixes

- **Enable Banking balance check**: when YNAB already has most of the bank's holds but not all, the account card compares with the available balance and shows what is really missing (for example one payment whose notification was not caught), instead of a large difference against the booked balance.

## [1.0.6](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6) (2026-12-10)

Stable release of everything in the v1.0.6 pre-releases (dev.1 to dev.9), plus one fix found in final testing. **Update recommended** if you use the optional **Sync: Koofr, WebDAV and Syncthing folder** patch: it removes deleted transactions that came back on another phone and fixes old sync conflicts that kept the yellow warning on.

### Features

- **App shortcuts.** A long press on the app icon offers **To review**, **From bank** and **New transaction**. Each one opens the budget first (and asks for the passcode, if you use one), then that screen. A shortcut is shown only when you use that feature, as in the menu on the left. New patch **App shortcuts**, on by default.
- **To review knows what is already in YNAB.** A notification whose payment is already in the budget (same account, same amount, dated from a day before to three days after) no longer waits to be added a second time. An entry imported from the bank closes it by itself; an entry made by hand is suggested with **Already in YNAB?**. The count in the Plus menu also drops right after a bank import.
- **Recently skipped notifications.** When a notification that looks like a payment is not added to **To review**, Plus keeps why (no matching rule, muted title, or no amount found). See **To review → Tools → Notification diagnostics**.
- **Enable Banking review** (EU only, preview): bank and YNAB side by side for each transaction, a balance check card per account, **Always a transfer?** rules for payments between your own accounts, remembering the payee from a matched entry, and a deleted import is asked about instead of hidden.
- **Payee right in the rule creator**, and **To review** shows the YNAB payee that **Add expense** will use.
- **Settings backup** now also includes payee assignments, notification profiles and account masks.
- **More sync conflicts can be settled** by choosing one whole version: splits whose parts changed and transfers whose accounts, date or cleared state changed.
- **One look for the Plus screens**: the same cards, rows and buttons, teal title bars with the app logo, and the same background in the gray dark style.

### Bug Fixes

- **Deleted transactions that came back ("ghosts")** with the optional **Sync: Koofr, WebDAV and Syncthing folder** patch in Plus up to 1.0.4. This version accepts such deletions and cleans up the old ones once per budget, including split lines. Nothing is sent to other devices.
- **Old sync conflicts no longer keep the yellow warning on** once a later sync settled them; a conflict whose transaction was edited again later is shown apart for comparison only.
- **Android 6.** **Notification profiles**, choosing an app for a new profile, the sync conflict review and the Enable Banking review no longer close with an error on Android 6.0.
- **Settings → Licenses** no longer closes the app, and two crashes of the original app (the split keypad, the account list opening without a budget) are fixed by the new **Original app crash fixes** patch.
- **Enable Banking:** no needless adjustment offer when YNAB already has the card holds; after **Always** in **Always a transfer?**, the other lines the rule turns into transfers are no longer ticked, so **Save all ready** still saves the lines you completed by hand.
- With **Budget amounts from the phone** turned off, the Plus menu no longer shows **Budgeting** (tapping it closed the app). Editing bank match rules no longer loses the shop-name rule.

### Notes

Checked with all patches on: on an Android 14 emulator, the **Always a transfer?** dialog through the bank review, an update in place from 1.0.5 on a copy of a real budget, the app shortcuts, and random UI input (monkey); on an Android 6.0 emulator, a fresh install opening the Plus screens. The pre-releases were also used daily on a real phone with a real budget. The full list per pre-release is in the [changelog](https://github.com/ysosrsss/classic-budget-plus-patches/blob/main/CHANGELOG.md).

## [1.0.6-dev.9](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.9) (2026-12-10)

### Features

- **App shortcuts.** A long press on the app icon offers **To review**, **From bank** and **New transaction**. Each one opens the budget first (and asks for the passcode, if you use one), then that screen; **Back** returns to the budget. Drag a shortcut onto the home screen to keep it as its own icon.
- The shortcuts follow the menu on the left: **To review** is there when the app has notification access or something is waiting, **From bank** once a bank is connected (it starts a download, like the menu row). **New transaction** is always there. The labels follow the budget's language.
- New patch **App shortcuts**, on by default.

### Notes

Checked on an Android 14 emulator with all patches on and a test budget opened through Folder sync: which shortcuts appear without and with notification access and a connected bank, To review after a cold start (the budget loads first), Back to the budget, the Add Transaction form, the bank review, the icons after an update in place, and no crash. The launcher decides where its menu opens; the order of the shortcuts stays the same.

Includes everything in [v1.0.6-dev.8](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.8) and earlier dev builds.

## [1.0.6-dev.8](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.8) (2026-12-10)

### Features

- **"Always a transfer" for an account pair.** After you make a new transfer by hand in the bank review (**Enable Banking**), Plus offers **Always a transfer?**. Saying yes keeps a rule for that pair of accounts and direction, so the next payment between them is prepared as a transfer by itself. When the other side of the transfer is waiting on the other account, the review asks you to save that one first instead of making a second transfer. Rules are listed under **Transfer rules** in the bank review, where a tap removes one, and are part of the settings backup.
- **Recently skipped notifications.** When a notification that looks like a payment is not added to **To review**, Plus now keeps why: the title and the reason (no matching rule, muted title, or no amount found). The last twelve are shown under **Recently skipped** in **To review → Tools → Notification diagnostics**, and **Check recent notifications** (also under **Tools**) reports new, already known and skipped notifications with the reason.
- **To review count drops after a bank import.** Notifications already covered by an entry imported from the bank close by themselves right after the import and when the app comes back to the front, so the count in the Plus menu is right without opening **To review** first.
- **More sync conflicts can be settled.** A split whose parts were added or removed on one device, and a transfer whose accounts, date or cleared state changed (or which one device turned into an ordinary expense), can now be settled by choosing one whole version. The review card lists each version in full.

### Bug Fixes

- **Settings → Licenses** no longer closes the app (it did since the Android 14 patch).
- Two crashes of the original app are fixed by the new **Original app crash fixes** patch: the split keypad, and the account list opening without a budget.
- A saved sync conflict whose transaction was later edited again on another device no longer keeps the yellow warning on; it is shown apart under **Changed since the conflict**, for comparison only. A conflict whose transaction was deleted later is settled.

### Notes

Checked on an Android 14 emulator with all patches on: transfer rules inside the app (the pair saved as one transfer, the other leg held back), the skip and transfer checks, the To review count after a bank import, conflict screens on real saved conflicts, and random UI input (monkey) on ten seeds without a crash.

Includes everything in [v1.0.6-dev.7](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.7) and earlier dev builds.

## [1.0.6-dev.7](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.7) (2026-12-08)

### Features

- **To review knows what is already in YNAB.** A notification whose payment is already in the budget no longer waits to be added a second time. Plus looks on the account the notification is assigned to (**Account and payee…**) for an entry with the same amount, dated from a day before to three days after the notification. Each entry counts for one notification only, so two payments of the same amount are not hidden by one entry.
- An entry imported from the bank (**Enable Banking**) closes the notification by itself; it moves to **History** marked **In YNAB**.
- An entry made by hand is only suggested: the card shows **Already in YNAB?** with the payee and the date, and **That's it** closes it. **Add expense** on such a card asks first (**That's it**, **Add anyway** or **Cancel**) instead of opening an empty form.

### Notes

Checked on an Android 14 emulator with all patches on: a bank entry closed its notification, a hand entry from the day before was suggested and **That's it** closed it, two notifications of the same amount with one entry left one card, the same amount on another account and an amount not in the budget stayed as before, and nothing was added to the budget.

Includes everything in [v1.0.6-dev.6](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.6) and earlier dev builds.

## [1.0.6-dev.6](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.6) (2026-12-08)

### Bug Fixes

- **Old sync conflicts no longer keep the yellow warning on.** A phone that had kept a deleted transaction alive before v1.0.6-dev.2 saved that as a conflict. Later syncs deleted the transaction, but the saved conflict stayed: the budget showed the yellow **Different versions of a transaction** warning and **Sync conflicts** showed the transaction as still there on this phone. Plus now checks each saved conflict against the transaction as it is now. When a later sync settled it (the transaction is deleted, as the other device wanted, or now has the other device's version), it is no longer shown or counted. The saved versions stay on the phone.

### Notes

Checked on an Android 14 emulator with the real conflict store and a copy of that case: v1.0.6-dev.5 still counts the settled conflicts, this version does not, and conflicts that are still open are counted as before. The app updates in place and opens the budget.

Includes everything in [v1.0.6-dev.5](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.5) and earlier dev builds.

## [1.0.6-dev.5](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.5) (2026-12-08)

### Features

- **Settings backup now includes payee assignments, notification profiles and account masks.** **Plus settings → Settings backup → Export settings…** also saves the notification and bank name → YNAB payee assignments, the notification profiles with their switches, and the notification account → YNAB account assignments. Enable Banking connections, notification examples and the list of recognized notifications are not saved. On import, the payee assignments from the file replace the current ones; profiles and account assignments from the file are added or updated, and the others stay. Checked on an Android 14 emulator: export, change, import, and a damaged file rejected without changes.
- **To review shows the YNAB payee.** When a name from the notification is assigned to a YNAB payee, the card in **To review** shows that payee (the one **Add expense** will use), with the name from the notification below it.
- **Enable Banking review: bank and YNAB side by side.** Tapping a transaction in the review shows a table instead of a block of text: date, amount, name, category and status from the bank next to the YNAB entry, with differences highlighted, why it matched, and one short sentence on what saving does. **Save** shows a short list (name, amount, date) instead of a paragraph per transaction.
- **Remember the payee from a match.** When a bank transaction matches an entry whose payee differs from the bank's name (for example an entry made from a notification), Plus offers to remember the bank's name for that payee, so the next payment without a notification gets it too. It is offered only for a real name of the other party, not for a payment type or a reference number, and not for transfers. The suggested text skips the owner company before a shop name (“JMP S.A. BIEDRONKA 3415” → “BIEDRONKA”).
- **Enable Banking review is easier to read.** The balance check is a card per account: the verdict on top (✓ matches, or the difference), YNAB and bank amounts in a table, and the reasons (entries still waiting, holds at the bank) in small print below. The three filters are one even bar with the counts. **+ payee** and **+ category** sit on one line.
- **A deleted import is asked about, not hidden.** If a bank transaction was imported before and its entry was later deleted in YNAB, it no longer disappears silently as already imported. It goes to **To decide** as deleted in YNAB, with **Add again** (with the old payee and category) or **Keep deleted**. Keep deleted is remembered, so a removed duplicate does not come back.
- **Shop names from card payments, per bank.** A notification profile can now say what to remove from a description used as the shop name (`remittancePayeeStrip` in `bankMatch`). For PKO this removes the country code that the bank glues to the shop (“…FILIA-MOLDAWSKAPL” → “…FILIA-MOLDAWSKA”). Older versions reject a profile with this field, so the catalog will get it only after this version is out.
- **One look for the Plus screens.** **Notification profiles**, **Plus settings**, **Sync status**, **Diagnostics** and **Enable Banking** use the same cards, rows with › and status labels (On, Off), and buttons: the main action filled, the others outlined. Their title bars are teal with the app logo, like the original screens. In the gray dark style every Plus screen has the same background, with cards one step lighter; the black (OLED) style stays black.

### Bug Fixes

- **Editing bank rules lost the shop-name rule.** Saving **Bank match rules** of a profile removed `remittancePayeeStrip`. The dialog now has a field for it.
- **Budgeting tile without its patch.** With **Budget amounts from the phone** turned off in Morphe, the Plus menu still showed **Budgeting**, and tapping it closed the app. The menu and **Sync status** now show only screens the installed build has.

### Notes

Checked on an Android 14 emulator: payee rules, the remember choice, notification and bank profile contracts (including the shop-name rule) and the bank import contracts with this bundle. Plus a smoke test on a real phone (Android 16) with a copy of a real budget in a local folder: budget, accounts, register, reports, search, scheduled transactions, payee rules, Plus settings, sync status and a saved transaction; then the Enable Banking review with a real bank connection (filters, details, deleted import asked again) and the Plus screens in the light, gray and black dark styles.

## [1.0.6-dev.4](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.4) (2026-12-07)

### Features

- **Payee right in the rule creator.** After **Save rule** in **Learn from a notification**, Plus asks which YNAB payee the name from the notification should become. The name comes already shortened, without the company form, the address and store numbers (for example “MOBILE-TRAFFIC-DATA SP. Z O. O. UL. …” → “MOBILE-TRAFFIC-DATA”). Choose the payee or skip. It is the same assignment as in **Notification profiles → Accounts and payees**, so it also applies to the bank import. Checked on an Android 14 emulator: the next notification opens **Add expense** with the chosen payee.

### Bug Fixes

- **Enable Banking offered a needless adjustment.** When YNAB already had the card holds and matched the bank's available balance exactly, the balance check still compared with the booked balance and offered **Adjust to the bank** for the amount of the holds. It now shows the balance as matching. The adjustment confirmation is no longer partly in Polish in the English interface.

## [1.0.6-dev.3](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.3) (2026-12-07)

### Bug Fixes

- **Sync could stop after dev.2.** If the phone had not yet downloaded a deletion when dev.2 cleaned it up, the next sync stopped at that file and stayed stopped. The cleanup now only uses deletions the phone has already downloaded; newer ones are applied as they arrive. A phone where dev.2 stopped the sync starts syncing again after this update.
- **Split transactions in the cleanup.** dev.2 deleted the deleted split itself but left its lines, so the category amounts stayed wrong. The lines are now deleted with it, and lines left by dev.2 are removed. The cleanup runs once more after this update.

### Notes

**Use this instead of dev.2.**

Checked on an Android 14 emulator against Dropbox: a normal and a split ghost cleaned up, an entry changed on another device left alone, a deletion applied while the phone was behind, sync resumed after dev.2, balances and categories correct.

## [1.0.6-dev.2](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.2) (2026-12-07)

### Bug Fixes

- **Deleted transactions that came back ("ghosts").** Plus up to 1.0.4 with the optional **Sync: Koofr, WebDAV and Syncthing folder** patch exported deletions that other Android phones ignored, so a transaction deleted on one phone stayed on another. This version accepts such a deletion when it arrives. It also cleans up the old ones by itself: once per budget, after the next budget scan (the **Reading budget files…** notification), it deletes on this phone the transactions that the same device had already deleted, and recalculates the account and category balances. Nothing is sent to other devices, because they already have these transactions deleted. A transaction last changed on a different device is never touched. Checked on an Android 14 emulator against Dropbox: 1.0.5 kept such a deletion, dev.2 removed it after the update and applied new ones as they arrived.

## [1.0.6-dev.1](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.6-dev.1) (2026-12-07)

### Bug Fixes

- **Android 6.** On Android 6.0, **Notification profiles**, choosing an app for a new profile, the sync conflict review and the Enable Banking review closed with an error. They now open and work as on newer Android. Checked on an Android 6.0 and an Android 14 emulator.

## [1.0.5](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.5) (2026-12-06)

### Features

- **Manage categories on the phone.** In **Plus → Budgeting**: rename a category, edit its note, hide it and show it again; add a category or a group; rename a group and edit its note. Changes sync to YNAB 4 for Windows like budget edits.
- **Budget notes ready much sooner.** The first scan of a large budget takes under a minute instead of tens of minutes.
- **Notification profiles selected by default.** Nothing is read until you allow Android notification access.
- **Profile catalog in the app** (**Notification profiles → Manage profiles… → Browse the profile catalog…**), and Plus offers to send a newly learnt layout to the catalog.
- **One notification, several payments** (for example the interest and the capital of a loan payment), and **Learn from a notification** can start from a notification that already came.
- **Scheduled transactions from notifications.** **Add expense** offers **Enter scheduled** for a matching scheduled transaction dated up to three days after or seven days before the notification; the budget is recalculated right away.
- **Enable Banking setup guide** (EU only, preview), and amounts in scheduled transactions and bank matching follow the Plus language.

### Bug Fixes

- **Deleted entries reappearing.** With the optional **Sync: Koofr, WebDAV and Syncthing folder** patch selected, a transaction deleted on the phone stayed on other Android phones of the budget (YNAB 4 for Windows deleted it correctly). Deletions are now exported in a form every device accepts. Without that patch (the default) nothing changes. A transaction that stayed on another phone has to be deleted there once.
- **Payee from a notification.** With location on in the transaction form, Add Transaction could replace the payee read from a notification with a nearby place's payee. The notification's payee now stays.

### Notes

Stable release of everything in the v1.0.5 pre-releases (dev.1 to dev.3). **Update recommended** if you use the optional **Sync: Koofr, WebDAV and Syncthing folder** patch: it fixes deleted entries that could come back on another Android phone.

## [1.0.5-dev.3](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.5-dev.3) (2026-12-06)

### Features

- **Manage categories on the phone.** In **Plus → Budgeting**, the category menu can rename a category, edit its note and hide it; a group header adds a category, renames the group or edits its note; the **Categories** button adds a group or a category and shows hidden categories again. Hidden categories use the same layout as YNAB 4 for Windows, and every change syncs like a budget edit. Checked phone → Dropbox → YNAB 4 for Windows on a budget copy.
- **Budget notes ready much sooner.** The first scan of a large budget no longer reads diffs that the budget file already covers: about 40 minutes for 2,200 files before, under a minute now. Note and category edits, which wait for this scan, are available within a minute of the first sync.
- **Notification profiles selected by default.** Nothing is read until you allow Android notification access.
- **Learn from a recent notification.** **Learn from a notification** can start from a notification that already came, including one a rule read only in part (the capital line next to the interest of a loan payment).
- Scheduled transactions and bank matching show amounts in the Plus language (-36,99 in Polish).

### Bug Fixes

- **Payee from a notification.** With location on, Add Transaction could replace the payee read from a notification with a nearby place's payee. The notification's payee now stays.
- **Deleted entries reappearing.** With the optional **Sync: Koofr, WebDAV and Syncthing folder** patch, a transaction deleted on the phone stayed on other Android phones of the budget. Deletions are now exported in a form every device accepts.

## [1.0.5-dev.2](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.5-dev.2) (2026-12-06)

### Features

- **One notification, several payments.** A loan payment notification that lists the interest and the capital on separate lines can now become two cards in **To review**: add a second rule that reads the other line (in **Learn from a notification**, the amount can be taken from a lower line that ends with a fixed text, such as "-1000,00 PLN KREDYT - SPŁATA RATY"). Each card is entered on its own; a balance line is never a card. **Try a sample** and **Received fields** show every payment read.
- **Scheduled transactions: wider window.** **Enter scheduled** is now offered from three days before to seven days after the scheduled date (before: three days either way), so a notification that arrives late still enters the scheduled transaction instead of adding a second one. Enable Banking matching keeps its three-day window.

### Bug Fixes

- **Budget balances after Enter scheduled.** In v1.0.5-dev.1, entering a scheduled transaction from a notification left its category's balance unchanged until the next save. The budget is now recalculated right away, as after a bank import.

## [1.0.5-dev.1](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.5-dev.1) (2026-12-06)

### Features

- **Profile catalog in the app.** **Notification profiles → Manage profiles… → Browse the profile catalog…** lists the profiles of the [public catalog](https://github.com/ysosrsss/classic-budget-patterns), banking apps installed on the phone first, and imports the one you pick. It starts switched off and asks you to confirm its first reading, like an imported file. The catalog is downloaded only when you tap the button. The PKO IKO profile now also reads the interest line of a loan payment notification.
- **Send a new layout to the catalog.** After you save a rule in **Learn from a notification**, Plus asks whether to send the profile to the catalog. **Show and send…** opens the same masked preview as **Share or save the profile…**; **Don't ask again** turns the question off.
- **Scheduled transactions from notifications.** When a notification on an assigned account has the same amount as a scheduled transaction of that account due within three days, **Add expense** offers **Enter scheduled**: the scheduled transaction is entered with the notification's date and the schedule moves to its next date, so the scheduler does not add it a second time. **Add as new** opens Add Transaction as before.
- **Enable Banking setup guide.** **Set up the connection** now starts with a step-by-step guide that shows which steps are done, opens the Enable Banking control panel and copies the return address. The bank import review uses the same cards as **To review**.

## [1.0.4](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.4) (2026-12-05)

### Features

- **Bank notifications become prefilled expenses (optional Notification profiles patch).** Open **Plus settings → Notification profiles → Manage profiles… → Learn from a notification…**, pick the app that notifies you, wait for its next notification, and press and hold the amount, the payee and, if you want, the card or account ending. Plus shows how it reads the notification before you save the rule. Notifications are read on the phone and nothing is sent anywhere.
- **To review inbox.** Recognized purchases wait in **To review**, which opens from the navigation drawer. **Add expense** opens the standard Add Transaction form with the amount, payee, date and account filled in. **Account and payee…** remembers which budget account a card ending belongs to and which payee name to use for a shop.
- **Notifications no rule recognizes.** A notification from a profiled app that shows an amount next to a currency but that no rule reads (for example a refund) also waits in **To review**. **Create a rule** opens the learn wizard on it, and the saved rule turns it into a normal card to enter; **Ignore** dismisses it once or always for that title. At most 20 are kept for 7 days.
- **Share profiles.** **Share or save the profile** shows exactly what will be shared first, with example amounts, shops and account numbers replaced. Send it by e-mail, through the GitHub form of the [profile catalog](https://github.com/ysosrsss/classic-budget-patterns), or with any app.
- **Bank import with Enable Banking (EU only, preview).** The same patch can download booked bank transactions through your own Enable Banking registration, match them to entries already in the budget, and enter matching scheduled transactions. Its screens and messages now follow the Plus language (English or Polish).
- **Device letters.** Recover the previous device letter of a reinstalled phone, with a confirmation when a phone of the same model may still use it.
- **Dark mode and OLED.** Plus dialogs set their dark colors directly; the Black (OLED) style covers lists, budget cards, the navigation drawer and menus. Search results stay readable in all themes.
- **Settings backup.** Export or import Plus preferences and payee rules in **Plus settings → Settings backup**. Sync credentials and device registrations stay on the phone.
- **Budgeting and scheduled transactions.** Budget category actions follow the Plus language, Quick Budget suggestions are more consistent, and recurring transactions can have an end date.
- **Fixes.** Dropbox uses TLS 1.3 when available and **Diagnostics** shows the TLS version. 0.00 card verification charges are ignored.

### Notes

Stable release of everything in the v1.0.4 pre-releases (dev.1 to dev.16).

Updating from v1.0.3: apply the recommended patches with the same signing key and install over your existing **YNAB Plus**; budgets and settings stay. The **Notification profiles** patch stays optional.

## [1.0.4-dev.16](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.4-dev.16) (2026-12-05)

### Features

- **Create a rule keeps the notification.** After **Create a rule** on a **Not recognized** card, the saved rule now turns that notification into a normal card in **To review** with **Add expense** or **Add inflow**. Before, the card disappeared and nothing was offered. The app picker of **Learn from a notification** has a search field and shows the 🔔 legend in full; the **Payee in YNAB** field of a payee rule suggests budget payees from the first letter; dialog buttons follow the Plus language.

## [1.0.4-dev.15](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.4-dev.15) (2026-12-05)

### Features

- **Enable Banking and bank import in English.** The bank import screens (Enable Banking setup, bank selection, consent, review and sync conflicts), their error messages and the "From the bank" drawer entry now follow the Plus language, English or Polish. Amounts use the decimal separator of that language. Bank import is still a preview for EU banks only.

## [1.0.4-dev.14](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.4-dev.14) (2026-12-04)

### Features

- **Notifications no rule recognizes.** With the **Notification profiles** patch, a notification from a profiled banking app that no rule reads (for example a refund or a new layout) now waits in **To review** when it shows an amount next to a currency. Tap **Create a rule** to open the learn wizard on that notification; once the rule is saved, the notifications it reads leave the list. Tap **Ignore** to dismiss it, or to always ignore notifications with that title from that app. Adverts, login notices and codes without an amount are not kept. At most 20 such notifications are kept for 7 days, on the phone only.

## [1.0.4-dev.13](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.4-dev.13) (2026-12-04)

### Features

- **Learn from a bank notification.** Turn on the optional **Notification profiles** patch, then open **Plus settings → Notification profiles → Manage profiles… → Learn from a notification…**. Pick the app that notifies you, wait for its next notification, and press and hold the amount, the payee and, if you want, the card or account ending. Plus shows how it reads the notification before you save the rule. Nothing is sent anywhere: notifications are read on the phone.
- **To review inbox.** Recognized purchases wait in **To review**, which opens from the navigation drawer. **Add expense** opens the standard Add Transaction form with the amount, payee, date and account filled in, so you only check it and pick a category. **Account and payee…** remembers which budget account a card ending belongs to and which payee name to use for a shop.
- **Share profiles.** **Share or save the profile** shows exactly what will be shared first: example amounts, shops and account numbers are replaced. Send it by e-mail, through the GitHub form of the [profile catalog](https://github.com/ysosrsss/classic-budget-patterns), or with any app. Someone with the same banking app can import it, and Plus asks them to confirm the first notification it reads.
- **Bank import with Enable Banking (EU only, Polish screens for now).** The same patch can download booked bank transactions through your own Enable Banking registration, match them to entries already in the budget, and enter matching scheduled transactions. This part is still a preview with Polish text only.
- **Fixes.** Dropbox connections use TLS 1.3 when available, and **Diagnostics** shows the TLS version. 0.00 card verification charges are ignored.

## [1.0.4-dev.5](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.4-dev.5) (2026-11-30)

### Features

- **Readable search results.** In All transactions, rows keep a readable background and text when you scroll, expand, or select them in OLED, gray, and light themes.
- **Clearer device letter recovery.** Plus resumes opening the budget after you choose a letter and confirms recovery after the budget opens. If opening fails after the registration is saved, Plus retries without asking you to choose the letter again.
- **Budgeting and scheduled transactions.** Budget category actions follow the Plus language, Quick Budget suggestions are more consistent, and recurring transactions can have an end date.

## [1.0.4-dev.2](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.4-dev.2) (2026-11-30)

### Features

- **Confirm a recently used device letter.** When a phone of the same model may still be using the letter, Plus shows when its registration last changed and asks you to choose between a new letter and recovery. Use a new letter if the previous installation may still sync. Plus checks the registration again before committing the recovery.

## [1.0.4-dev.1](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.4-dev.1) (2026-11-29)

### Features

- **Recover a device letter.** Plus keeps the previous device identifier and sync history. The opt-in recovery chooser prioritizes the same phone model and also lists other Android devices inactive for at least 60 days. Plus explains when a second YNAB installation blocks recovery and when Windows would ignore AA.
- **Dark dialogs and OLED.** Plus dialogs set their dark colors directly and give unselected radio buttons a clearer outline. The Black (OLED) dark style covers lists, budget cards, the navigation drawer and menus.
- **Back up Plus settings.** Export or import preferences and payee rules in Plus settings → Settings backup. Sections start collapsed. Sync credentials and device registrations stay on the phone.

## [1.0.3](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.3) (2026-11-28)

### Features

- **Better account suggestions.** With the default **Account suggestions** settings, a transaction entered by a scheduled transaction on your phone counted as your own entry. After choosing a payee you had not used on this phone, Plus then suggested the account of your latest entry with any payee, for example the account of a scheduled loan instalment. Now Plus suggests your own latest account for that payee first, then the account last used with that payee by anyone, as the original app does (accounts outside **My accounts** are still skipped). When a payee has no earlier transactions, the account already in the form stays. The original app clears it in that case.
- The default account of a new transaction also skips transactions entered by scheduled transactions.
- **Original** mode works exactly as before. Budgets, settings and sync are unchanged, and the same patches are recommended.

## [1.0.2](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.2) (2026-11-28)

### Features

- **Readable ⋮ menu.** **Open budget**, **Settings** and **Help** showed white text on a white background. The menu now has a dark background.
- **Readable dialogs.** Dialog buttons such as **Cancel**, and list rows such as **Reports → Last edited on**, were white on white. In dark mode dialogs now use Android's standard light dialog style, which Android darkens correctly, so both their buttons and their contents are readable.
- **Dark amount keypad.** The keys of the amount and passcode keypads stayed light grey with light-blue digits. They are now dark with a black grid.
- **Visible Remember rule box.** The empty **Remember rule** check box in a new transaction is now light grey instead of dark grey on a dark form.

### Notes

Dark mode fixes, mainly for recent Android 16 updates (Android 16 QPR, for example on Pixel phones) and Android 17. Light mode looks exactly as before.

v1.0.1 was withdrawn on the day of release: its dark dialog style made the text inside some dialogs (for example **Reports → Dates** and **Edit payee rule**) dark on dark. v1.0.2 replaces it. Budgets, settings and sync work as in v1.0.0, and the same patches are recommended.

## [1.0.0](https://github.com/ysosrsss/classic-budget-plus-patches/releases/tag/v1.0.0) (2026-11-23)

### Features

- **Payee rules.** **Remember rule** is aligned with the transaction fields. **Rule applied** replaces the added source rows. Hold the status to see which fields were filled or hide it in Plus settings. History-based suggestions still work.
- **Nearby payees.** Plus settings can request precise location. **Near You** continues to sort by distance and **Edit** gives access to **Forget Location**.
- **Dropbox.** The app makes it clearer that a custom location is a typed Dropbox path. The optional Syncthing route opens Android storage.
- **Updates.** Plus settings shows the Morphe bundle version. The refreshed MPP installs the usual **YNAB Plus** package with a single recommended installer.

### Notes

Preview refresh, build 150.
