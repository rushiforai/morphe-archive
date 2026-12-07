# Changelog

For the full feature list and the menu paths, see the [user guide](docs/USER_GUIDE.md). Build numbers below identify internal Android builds. Public Morphe bundles are published as GitHub releases.

## v1.0.5 — 6 December 2026

Stable release of everything in the v1.0.5 pre-releases (dev.1 to dev.3). **Update recommended** if you use the optional **Sync: Koofr, WebDAV and Syncthing folder** patch: it fixes deleted entries that could come back on another Android phone.

- **Fix: deleted entries reappearing.** With the optional **Sync: Koofr, WebDAV and Syncthing folder** patch selected, a transaction deleted on the phone stayed on other Android phones of the budget (YNAB 4 for Windows deleted it correctly). Deletions are now exported in a form every device accepts. Without that patch (the default) nothing changes. A transaction that stayed on another phone has to be deleted there once.
- **Fix: payee from a notification.** With location on in the transaction form, Add Transaction could replace the payee read from a notification with a nearby place's payee. The notification's payee now stays.
- **Manage categories on the phone.** In **Plus → Budgeting**: rename a category, edit its note, hide it and show it again; add a category or a group; rename a group and edit its note. Changes sync to YNAB 4 for Windows like budget edits.
- **Budget notes ready much sooner.** The first scan of a large budget takes under a minute instead of tens of minutes.
- **Notification profiles selected by default.** Nothing is read until you allow Android notification access.
- **Profile catalog in the app** (**Notification profiles → Manage profiles… → Browse the profile catalog…**), and Plus offers to send a newly learnt layout to the catalog.
- **One notification, several payments** (for example the interest and the capital of a loan payment), and **Learn from a notification** can start from a notification that already came.
- **Scheduled transactions from notifications.** **Add expense** offers **Enter scheduled** for a matching scheduled transaction dated up to three days after or seven days before the notification; the budget is recalculated right away.
- **Enable Banking setup guide** (EU only, preview), and amounts in scheduled transactions and bank matching follow the Plus language.

## v1.0.5-dev.3 — 6 December 2026

- **Manage categories on the phone.** In **Plus → Budgeting**, the category menu can rename a category, edit its note and hide it; a group header adds a category, renames the group or edits its note; the **Categories** button adds a group or a category and shows hidden categories again. Hidden categories use the same layout as YNAB 4 for Windows, and every change syncs like a budget edit. Checked phone → Dropbox → YNAB 4 for Windows on a budget copy.
- **Budget notes ready much sooner.** The first scan of a large budget no longer reads diffs that the budget file already covers: about 40 minutes for 2,200 files before, under a minute now. Note and category edits, which wait for this scan, are available within a minute of the first sync.
- **Notification profiles selected by default.** Nothing is read until you allow Android notification access.
- **Learn from a recent notification.** **Learn from a notification** can start from a notification that already came, including one a rule read only in part (the capital line next to the interest of a loan payment).
- **Fix: payee from a notification.** With location on, Add Transaction could replace the payee read from a notification with a nearby place's payee. The notification's payee now stays.
- **Fix: deleted entries reappearing.** With the optional **Sync: Koofr, WebDAV and Syncthing folder** patch, a transaction deleted on the phone stayed on other Android phones of the budget. Deletions are now exported in a form every device accepts.
- Scheduled transactions and bank matching show amounts in the Plus language (-36,99 in Polish).

## v1.0.5-dev.2 — 6 December 2026

- **One notification, several payments.** A loan payment notification that lists the interest and the capital on separate lines can now become two cards in **To review**: add a second rule that reads the other line (in **Learn from a notification**, the amount can be taken from a lower line that ends with a fixed text, such as "-1000,00 PLN KREDYT - SPŁATA RATY"). Each card is entered on its own; a balance line is never a card. **Try a sample** and **Received fields** show every payment read.
- **Scheduled transactions: wider window.** **Enter scheduled** is now offered from three days before to seven days after the scheduled date (before: three days either way), so a notification that arrives late still enters the scheduled transaction instead of adding a second one. Enable Banking matching keeps its three-day window.
- **Fix: budget balances after Enter scheduled.** In v1.0.5-dev.1, entering a scheduled transaction from a notification left its category's balance unchanged until the next save. The budget is now recalculated right away, as after a bank import.

## v1.0.5-dev.1 — 6 December 2026

- **Profile catalog in the app.** **Notification profiles → Manage profiles… → Browse the profile catalog…** lists the profiles of the [public catalog](https://github.com/ysosrsss/classic-budget-patterns), banking apps installed on the phone first, and imports the one you pick. It starts switched off and asks you to confirm its first reading, like an imported file. The catalog is downloaded only when you tap the button. The PKO IKO profile now also reads the interest line of a loan payment notification.
- **Send a new layout to the catalog.** After you save a rule in **Learn from a notification**, Plus asks whether to send the profile to the catalog. **Show and send…** opens the same masked preview as **Share or save the profile…**; **Don't ask again** turns the question off.
- **Scheduled transactions from notifications.** When a notification on an assigned account has the same amount as a scheduled transaction of that account due within three days, **Add expense** offers **Enter scheduled**: the scheduled transaction is entered with the notification's date and the schedule moves to its next date, so the scheduler does not add it a second time. **Add as new** opens Add Transaction as before.
- **Enable Banking setup guide.** **Set up the connection** now starts with a step-by-step guide that shows which steps are done, opens the Enable Banking control panel and copies the return address. The bank import review uses the same cards as **To review**.

## v1.0.4 — 5 December 2026

Stable release of everything in the v1.0.4 pre-releases (dev.1 to dev.16).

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

Updating from v1.0.3: apply the recommended patches with the same signing key and install over your existing **YNAB Plus**; budgets and settings stay. The **Notification profiles** patch stays optional.

## v1.0.4-dev.16 — 5 December 2026

- **Create a rule keeps the notification.** After **Create a rule** on a **Not recognized** card, the saved rule now turns that notification into a normal card in **To review** with **Add expense** or **Add inflow**. Before, the card disappeared and nothing was offered. The app picker of **Learn from a notification** has a search field and shows the 🔔 legend in full; the **Payee in YNAB** field of a payee rule suggests budget payees from the first letter; dialog buttons follow the Plus language.

## v1.0.4-dev.15 — 5 December 2026

- **Enable Banking and bank import in English.** The bank import screens (Enable Banking setup, bank selection, consent, review and sync conflicts), their error messages and the "From the bank" drawer entry now follow the Plus language, English or Polish. Amounts use the decimal separator of that language. Bank import is still a preview for EU banks only.

## v1.0.4-dev.14 — 4 December 2026

- **Notifications no rule recognizes.** With the **Notification profiles** patch, a notification from a profiled banking app that no rule reads (for example a refund or a new layout) now waits in **To review** when it shows an amount next to a currency. Tap **Create a rule** to open the learn wizard on that notification; once the rule is saved, the notifications it reads leave the list. Tap **Ignore** to dismiss it, or to always ignore notifications with that title from that app. Adverts, login notices and codes without an amount are not kept. At most 20 such notifications are kept for 7 days, on the phone only.

## v1.0.4-dev.13 — 4 December 2026

- **Learn from a bank notification.** Turn on the optional **Notification profiles** patch, then open **Plus settings → Notification profiles → Manage profiles… → Learn from a notification…**. Pick the app that notifies you, wait for its next notification, and press and hold the amount, the payee and, if you want, the card or account ending. Plus shows how it reads the notification before you save the rule. Nothing is sent anywhere: notifications are read on the phone.
- **To review inbox.** Recognized purchases wait in **To review**, which opens from the navigation drawer. **Add expense** opens the standard Add Transaction form with the amount, payee, date and account filled in, so you only check it and pick a category. **Account and payee…** remembers which budget account a card ending belongs to and which payee name to use for a shop.
- **Share profiles.** **Share or save the profile** shows exactly what will be shared first: example amounts, shops and account numbers are replaced. Send it by e-mail, through the GitHub form of the [profile catalog](https://github.com/ysosrsss/classic-budget-patterns), or with any app. Someone with the same banking app can import it, and Plus asks them to confirm the first notification it reads.
- **Bank import with Enable Banking (EU only, Polish screens for now).** The same patch can download booked bank transactions through your own Enable Banking registration, match them to entries already in the budget, and enter matching scheduled transactions. This part is still a preview with Polish text only.
- **Fixes.** Dropbox connections use TLS 1.3 when available, and **Diagnostics** shows the TLS version. 0.00 card verification charges are ignored.

## v1.0.4-dev.5 — 30 November 2026

- **Readable search results.** In All transactions, rows keep a readable background and text when you scroll, expand, or select them in OLED, gray, and light themes.
- **Clearer device letter recovery.** Plus resumes opening the budget after you choose a letter and confirms recovery after the budget opens. If opening fails after the registration is saved, Plus retries without asking you to choose the letter again.
- **Budgeting and scheduled transactions.** Budget category actions follow the Plus language, Quick Budget suggestions are more consistent, and recurring transactions can have an end date.

## v1.0.4-dev.2 — 30 November 2026

- **Confirm a recently used device letter.** When a phone of the same model may still be using the letter, Plus shows when its registration last changed and asks you to choose between a new letter and recovery. Use a new letter if the previous installation may still sync. Plus checks the registration again before committing the recovery.

## v1.0.4-dev.1 — 29 November 2026

- **Recover a device letter.** Plus keeps the previous device identifier and sync history. The opt-in recovery chooser prioritizes the same phone model and also lists other Android devices inactive for at least 60 days. Plus explains when a second YNAB installation blocks recovery and when Windows would ignore AA.
- **Dark dialogs and OLED.** Plus dialogs set their dark colors directly and give unselected radio buttons a clearer outline. The Black (OLED) dark style covers lists, budget cards, the navigation drawer and menus.
- **Back up Plus settings.** Export or import preferences and payee rules in Plus settings → Settings backup. Sections start collapsed. Sync credentials and device registrations stay on the phone.

## v1.0.3 — 28 November 2026

- **Better account suggestions.** With the default **Account suggestions** settings, a transaction entered by a scheduled transaction on your phone counted as your own entry. After choosing a payee you had not used on this phone, Plus then suggested the account of your latest entry with any payee, for example the account of a scheduled loan instalment. Now Plus suggests your own latest account for that payee first, then the account last used with that payee by anyone, as the original app does (accounts outside **My accounts** are still skipped). When a payee has no earlier transactions, the account already in the form stays. The original app clears it in that case.
- The default account of a new transaction also skips transactions entered by scheduled transactions.
- **Original** mode works exactly as before. Budgets, settings and sync are unchanged, and the same patches are recommended.

## v1.0.2 — 28 November 2026

Dark mode fixes, mainly for recent Android 16 updates (Android 16 QPR, for example on Pixel phones) and Android 17. Light mode looks exactly as before.

- **Readable ⋮ menu.** **Open budget**, **Settings** and **Help** showed white text on a white background. The menu now has a dark background.
- **Readable dialogs.** Dialog buttons such as **Cancel**, and list rows such as **Reports → Last edited on**, were white on white. In dark mode dialogs now use Android's standard light dialog style, which Android darkens correctly, so both their buttons and their contents are readable.
- **Dark amount keypad.** The keys of the amount and passcode keypads stayed light grey with light-blue digits. They are now dark with a black grid.
- **Visible Remember rule box.** The empty **Remember rule** check box in a new transaction is now light grey instead of dark grey on a dark form.

v1.0.1 was withdrawn on the day of release: its dark dialog style made the text inside some dialogs (for example **Reports → Dates** and **Edit payee rule**) dark on dark. v1.0.2 replaces it. Budgets, settings and sync work as in v1.0.0, and the same patches are recommended.

## v1.0.0 preview refresh — 23 November 2026, build 150

- **Payee rules.** **Remember rule** is aligned with the transaction fields. **Rule applied** replaces the added source rows. Hold the status to see which fields were filled or hide it in Plus settings. History-based suggestions still work.
- **Nearby payees.** Plus settings can request precise location. **Near You** continues to sort by distance and **Edit** gives access to **Forget Location**.
- **Dropbox.** The app makes it clearer that a custom location is a typed Dropbox path. The optional Syncthing route opens Android storage.
- **Updates.** Plus settings shows the Morphe bundle version. The refreshed MPP installs the usual **YNAB Plus** package with a single recommended installer.

## First public preview — November 2026, build 142

- Install YNAB Plus beside the original app from Morphe. Android compatibility and Dropbox TLS/IPv4 fixes are included. Start budget loading without the old two-second splash delay.
- Use Dropbox's usual location or type a separate Dropbox folder. Koofr, WebDAV, a local folder for Syncthing and device-letter recovery are optional.
- Open the full transaction form from the 1×1 or 2×1 widget. Choose a compact amount layout and keep the Add Transaction button visible after a save. Search payees by any word without needing accents.
- Search the whole register, save filters, use the Uncategorized and Unreconciled shortcuts, review counts and totals, and change categories for eligible entries in bulk.
- Suggest accounts from your own entries and accounts. Create payee rules directly in settings or when saving a transaction. Review and move saved payee locations.
- Edit budgeted amounts, move money between categories, add monthly category notes, set two kinds of monthly goals, and use quick-budget actions with exclusions.
- Manage scheduled payments and simple scheduled transfers. Preview upcoming entries and enter the next occurrence from the phone.
- Browse spending, trends, income and expenses, net worth, device activity, upcoming entries, budget analysis and period comparisons. Filter, drill into transactions, and export supported views to CSV or PDF.
- Set the language, dark theme and transitions. Hide amounts, use the home-screen budget summary and enable the optional overspending alert. Review ongoing sync and export diagnostic logs.

## Before the first public release

| Milestone | What reached the app |
| --- | --- |
| Community repairs and early Android patch | Dropbox connectivity fixes, a Summary layout adjustment and control of the old transition jump. |
| Initial sync experiments | Separate test installs and isolated budget copies for Dropbox, WebDAV/Koofr and Android folder sync. |
| Early Plus tools | Saved account preferences, payee rules, spending reports, localized settings, dark theme, budget widget and upcoming payments. |
| First Morphe bundles | Direct install from the original APK, Android 14 compatibility, payee search, optional alternative sync, searchable report filters and hidden categories. |
| Budget and reports | Scheduled edits, landscape reporting and exports, budget notes and amounts, quick budget, status while syncing, interactive trends and period comparisons. |
| Daily use | A single Plus menu, production and isolated lab editions, rules saved from transactions, all-register search, device-letter management, transaction widgets, GPS locations, diagnostics and conflict review. |
| Public preview | Saved transaction filters and bulk categories, category goals and money moves, Dropbox folder selector in the app, and one recommended production installer. |
