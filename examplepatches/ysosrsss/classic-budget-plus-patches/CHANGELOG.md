# Changelog

For the full feature list and the menu paths, see the [user guide](docs/USER_GUIDE.md). Build numbers below identify internal Android builds. Public Morphe bundles are published as GitHub releases.

Releases before v1.0.0 are in the [early history](docs/EARLY_HISTORY.md).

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
