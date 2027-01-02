# Using YNAB Plus

**YNAB Plus** is the app installed by the **Classic Budget Plus** Morphe bundle. Start with the [installation steps](../README.md#install-with-morphe). The blue **Plus** button on the budget screen opens the everyday tools, and **Plus settings** holds the options for this phone.

[Add a transaction](#add-a-transaction) · [Search and save filters](#search-and-save-filters) · [Payee rules and nearby payees](#payee-rules-and-nearby-payees) · [Budgeting](#budgeting) · [Scheduled transactions](#scheduled-transactions) · [Reports](#reports) · [Sync and budget copies](#sync-and-budget-copies) · [Bank notifications](#bank-notifications) · [Appearance and widgets](#appearance-and-widgets)

## Add a transaction

- Tap **Add Transaction** in the app, or add one of the **New transaction** widgets to your Android home screen. The 1×1 **+** and the wider 2×1 widget both open the full transaction form.
- To keep adding transactions after a save, set the category-balance message to appear above the add button in **Plus settings → Display**. You can use its original placement or turn it off there as well.
- Choose **Compact amount** under **Plus settings → Display → Transaction form** if you want to see the payee, category and account alongside the amount. The original layout remains the default.
- Search for a payee using part of any word, with or without accents.

## Search and save filters

1. Open **Plus → Search transactions**. Choose a field such as payee, account, category, memo, amount or check number. Combine it with a date range, amount, reconciliation or approval status, or flag.
2. Use **Saved filters → Needs a category** to find entries that need a category and **Unreconciled** to review entries that still need reconciliation. Use **Save current filter** to name a combination you use often. These filters are saved for this budget on this phone.
3. Tap an entry to review it or open it in the normal editor. Select entries to see their count and total. Choose **Change category** to preview and recategorize eligible entries together. Split entries, transfers, reconciled entries and other unsupported rows are skipped by the bulk action.

## Payee rules and nearby payees

- Open **Plus settings → Payee rules** to add a rule based on an exact payee name or a fragment. Set the account, the category, or both. Both lists have a search field. Rules are local to this phone. A payee whose name differs only in letter case, such as “CORNER MARKET” from a bank and “Corner Market” in the budget, is saved as the payee you already have.
- To create a rule as you go, choose the payee and the values you want and tick **Remember rule** in **Add Transaction**. After the transaction saves, Plus opens a rule for you to review. A rule saved this way goes to the top of the list.
- **Rule applied** appears when a saved rule filled a field. Press and hold the text to see which field or fields it filled. You can hide this status under **Plus settings → Account suggestions**.
- For each field, the first matching rule on the list that sets that field takes priority. For example, a rule that sets the account and another that sets the category can both apply to the same payee. If both set the category, the earlier rule takes priority.
- Without a rule for a field, Plus can use the usual transaction suggestions. In **Account suggestions**, choose separately how Plus suggests the default account and the account for a selected payee. **My accounts** and your device choices let you prefer your own accounts and entries in a shared budget. Transactions entered by scheduled transactions do not count as your entries. When a payee has no earlier transactions, the account already in the form stays.
- For nearby suggestions, turn on **Nearby payees (GPS)** in **Account suggestions** and grant precise location. In the payee picker, **Near You** orders saved locations by distance. Tap **Edit → Forget Location** to remove one. The original blue icon in the form lets you remove the current location from the new transaction before it is saved.
- Open **Plus settings → Payee places (GPS)** to manage saved locations. To move one, open it in Google Maps and share a new pin back to Plus, or enter coordinates and confirm.

[Example of Remember rule and Rule applied](screenshots/remember-payee-rule.png)

## Budgeting

Open **Plus → Budgeting**. Tap the month name to pick a month from the whole year, or swipe the table sideways. The table shows budgeted, spent and available amounts, with group totals. Tap a group to fold it, or the **Category** heading to fold them all. Tap a category's amounts or open its menu to make changes.

| Task | What to use |
| --- | --- |
| Assign money | Tap the budgeted amount. The window shows what will be available after saving, suggests amounts based on earlier months or scheduled transactions, and has a calculator. **✓** on the keyboard saves; **Next ›** saves and opens the next category. |
| Cover overspending | Tap a red **Available** amount, or use the category menu. Take the money from another category or from **To be budgeted**. |
| Reallocate money | Move an amount from one category to another. Review the resulting amounts before confirming. |
| Work on several categories | Use **Quick budget** to fill empty budgeted amounts. **Zero month** resets the budgeted amount. **Available → 0** adjusts the budgeted amount to bring the available balance to zero; with **Only cover overspending**, positive balances stay in their categories. The window lists every change before you apply it. Each bulk operation has its own list of skipped categories, which stay as they are. With **Available → 0** a skipped category keeps the money left in it, but its overspending is covered, unless its debt goes on to the next month (tap the category, then **When money runs out…**). Afterwards, **Undo** above the table brings the previous amounts back until you leave the screen; amounts you changed later stay. |
| Set a monthly target | In the category menu choose a goal. **Set aside each month** checks what you added this month. **Refill up to this amount** also counts the money carried into the month. The goal view shows what's still needed. |
| Review a category | View its transactions for the month and edit them, add a category note, or choose how overspending carries forward. |
| Manage categories | In the category menu, **Rename category**, **Category note** and **Hide category** work as on the desktop: a hidden category keeps its transactions and budget. Long-press a group to add a category, rename the group or edit its note. The **Categories** button adds a group or a category and lists **Hidden categories**; tap one to show it again. Changes sync like budget edits. [Category menu](screenshots/category-menu.png) · [Categories button](screenshots/categories-button.png) |
| See if a change synced | Open **Plus settings → Sync status**. The line at the bottom of **Budgeting** shows the state of the **budget notes**; tap it to refresh them. |

## Scheduled transactions

- Open **Plus → Scheduled transactions**. Search the list or tap an entry to edit it. Use **+ Schedule** for a regular transaction and **+ Transfer** for a simple scheduled transfer. Choose **Outflow** or **Inflow**, then set the amount, account, first date, frequency and memo as needed.
- Use **Upcoming** to preview recurring payments and balances over 30, 60 or 90 days. You can also enter the next occurrence in the register manually. A schedule without a category waits until you choose one; the list marks it, and the others are entered as usual. Correct a split or a transfer without a category, or a split whose parts do not add up, in YNAB on the computer. With WebDAV or a local folder, let YNAB 4 for Windows handle automatic posting.
- Two devices can change the same schedule before they sync. Plus combines different changes, for example an end date set on one phone and a payment entered on the other. If both changed the same thing differently, this screen shows both versions: open the schedule on one phone, check it and save it. Correct a split or a linked transfer in YNAB on the computer.

## Reports

Open **Plus → Reports**. Use the filters at the top to choose dates and, where available, categories, accounts, payees or the device that last edited an entry. Filters are saved per report. **More** can reset them and change report visibility or orientation.

- **Categories and Payees** show spending. Use the chart or ranked list and tap an amount to inspect the transactions. Search category groups, including hidden categories, or select all items in a group.
- **Spending Trends** shows monthly spending by group. Drag across the chart to change the selected month, or tap a segment to focus it and open its categories or transactions.
- **Income / expense** has a monthly chart and a table. Turn the phone sideways for the wider table or set rotation in **More**. Sort income sources alphabetically or by total.
- **Net worth** shows assets and debt over time for the selected accounts.
- **Upcoming**, **Devices**, **Budget analysis** and **Comparison** can be enabled in **More → Report visibility**. The comparison uses the same filters for both periods. The device report tracks which device last edited an entry.
- In supported reports, **More → Export** offers CSV or Print / PDF. The CSV file writes numbers and separates columns as spreadsheets expect in the region of your phone. Transaction lists have their own search and totals. **Hide amounts** is available in the reports and budgeting screens.

## Sync and budget copies

- For regular Dropbox use, choose **Default location** when linking your account. For an isolated copy or a separately stored budget, choose **A different Dropbox folder** and type the Dropbox path beginning with `/`, for example `/Budgets/Household`. It should contain `.ynabSettings.yroot`.
- To switch Dropbox folders after setup, use **Plus settings → Dropbox folder**. Send any pending changes first. YNAB Plus reloads the selected location and keeps the Dropbox sign-in.
- For a fallback, enable **Sync: Koofr, WebDAV and Syncthing folder** in Morphe. In the app, **Koofr** and **Other WebDAV** use server connections. When the server asks for a pause, sync waits and goes on by itself; **Sync status** shows the next attempt. **Folder (Syncthing)** selects a directory on your phone and Syncthing handles copying it. Use **Change sync method** for the switch and make sure the current connection has sent its changes. Try the full round trip with Windows on a separate budget copy before using a new provider for daily work.
- **Sync status** shows pending changes and conflicts. When a file from another device is damaged or missing, it names the device and says what to do. Open **Diagnostics** to capture a short recording or export the app log. Review logs before sharing them.
- **Sync status → Review conflicts** shows transactions edited on two devices at once. For a plain transaction that is not cleared you can choose the values or the note to keep. For most other conflicts (a cleared entry, a transfer, a split, an entry deleted on one device) **Choose a version** keeps one whole version. Plus saves one new version that syncs like any edit. When both devices entered the same scheduled transaction before syncing, the two versions are identical: it is listed as settled and needs nothing. Settled conflicts take one line each; tap one to compare both versions.
- **Devices** shows letters in use and the remaining slots. The optional **Recover a device letter (advanced)** patch lets you reuse a previous letter during registration. If the same-model registration changed in the last 60 days or has an unknown date, Plus asks for an extra confirmation. Choose the new letter if the previous installation may still sync this budget. It works with Dropbox, a synced folder and Koofr, not with other WebDAV servers. When all 26 letters are taken, it offers the letters of retired phones.
- **Restoring from an Android backup**: the restored app keeps the device letter of the old phone, but not the password of Koofr or another WebDAV server; enter it again. Use it only to replace that phone. Do not keep syncing the same budget from both phones: two devices with one letter can overwrite each other's changes. On an additional phone, install the app fresh and open the budget from the cloud.

[Example of a typed Dropbox path](screenshots/dropbox-folder.png)

## Bank notifications

In the **Notification profiles** patch (selected by default). Nothing is read until you allow notification access. Plus reads notifications from banking apps on the phone and turns recognized purchases into prefilled expenses. Nothing is sent anywhere.

1. Open **Plus settings → Notification profiles** and tap **Android notification access**. Allow it for YNAB Plus. On Android 13 and later you may first need **App info → ⋮ → Allow restricted settings**.
2. Tap **Learn from a notification…**, pick your banking app and wait for its next notification. Plus marks the amount, the payee and the card or account ending by itself. To change one, press and hold the right text, then tap **Amount**, **Payee** or **Account**. Plus shows how it reads the notification before you tap **Save rule**.
3. New purchases appear in **To review** in the navigation drawer. Each card shows the category and the account the expense will get. **Add expense** opens Add Transaction with the amount, payee, date and account filled in; a split is made there too. **Account and payee…** remembers which account a card ending belongs to, or which account notifications without a number are for, and which payee to use for every name containing a text, for example “Biedronka” for “Biedronka 11” and “Biedronka 12”. **Only remember** keeps these choices without adding the expense. If a payment was read as an expense but is an inflow, or the other way round, tap the amount in Add Transaction and change it; Plus asks once before it saves. When several cards wait, **Skip older…** at the top of the list skips the old ones at once; **Undo** brings them back. When you change the payee in Add Transaction and save, Plus asks **Always replace this name?** with the same text; the rule is shared with the Enable Banking import. **Notification profiles → Payees and accounts** (also **Plus settings → Payees and accounts**) gathers payee rules, bank names, transfer rules and bank accounts in one place; the **Bank name → payee** window shows what the payee rule fills in next, and **Applies to** limits a bank name to payments from one account. Bank accounts are shown as one card per bank: account number → YNAB account.

If the account has a scheduled transaction with the same amount, dated up to three days after or seven days before the notification, **Add expense** offers **Enter scheduled** instead of a second entry: the scheduled one is entered with the notification's date and the schedule moves on.

If the payment is already in the budget (an entry on the notification's account with the same amount, dated from a day before to three days after; an entry made by a schedule, or a transfer not yet cleared on that account, from five days before), the card does not wait to be added a second time. An entry imported from the bank, unless it is one of those older ones, closes it by itself and it moves to **History** marked **In YNAB**; an entry typed by hand is suggested with **Already in YNAB?**, and **That's it** closes the card and adds the notification's marker to that entry's memo, so another phone knows it too. A card linked this way, or closed by a bank import, has **Unlink** in **History**: the card comes back to **To review** and that entry is not suggested for it again. Tapping a card that is already in YNAB only says which entry it is. This needs the notification assigned to an account in **Account and payee…**.

One notification can carry several payments, for example the interest and the capital of a loan payment on separate lines. Give each line its own rule; each payment then gets its own card.

A notification from a profiled app that no rule reads, such as a refund, also waits in **To review** when it shows an amount next to a currency. **Create a rule** opens the wizard on it, and once the rule is saved the notification becomes a normal card to enter; **Ignore** dismisses it once, always for that title, or always for a text you choose, for example “You still have” in adverts whose number changes. **To review → Tools → Always ignored** lists these titles and texts; tap one to change it or to see its notifications again. A profile imported or updated later (for example from the catalog) reads these notifications again each time you open **To review**, so one that the new profile recognizes becomes a normal card without **Create a rule**. Plus keeps at most 20 of these for 7 days, on the phone only.

When a notification that looks like a payment does not reach **To review**, Plus keeps why: no matching rule, a muted title, or no amount found. **To review → Tools → Notification diagnostics** shows the ones with an amount under **Not recognized lately**, and **Check recent notifications** reports new, already known and skipped notifications with the reason.

**Notification diagnostics** shows whether notification access works and since when without a break, whether Android hides notifications that look like codes, and one row for each bank: its last payment, or what is wrong and where to tap. Two or more unrecognized notifications from a bank since its last payment are flagged: they can be adverts, or the bank may have changed its notification layout. The counters and the last twelve skipped notifications with the reason are under **Technical details**.

When Android ends the app in the background, notifications that are still in the status bar are read as soon as Android connects Plus again. Ones swiped away before that are lost, so allow YNAB Plus to run without battery limits if payments are missed.

**Browse the profile catalog** lists the profiles of the public catalog, banking apps on the phone first. **Import profile from file** and **Paste a shared profile** add profiles made by others; the first notification read with an imported profile asks you to confirm it. **Share or save the profile…** replaces example amounts, shops and numbers before sharing. You can send it to the [profile catalog](https://github.com/ysosrsss/classic-budget-patterns) by e-mail or through its GitHub form. After you save a new rule, Plus asks whether to send it.

[Learning a notification](screenshots/learn-notification.png) · [To review](screenshots/to-review.png)

The same patch includes a bank import through your own Enable Banking registration (EU banks only). Its screens follow the Plus language, English or Polish.

### Set up Enable Banking (EU banks)

You register your own application with Enable Banking, limited to your own accounts for personal use. Nobody else gets access, and the budget changes only after you review and save. **Plus settings → Bank transactions → Set up the connection** shows these steps with what is already done.

1. Create a free account at [enablebanking.com](https://enablebanking.com/cp/applications) and sign in to the control panel.
2. In Plus, section **1. This phone's key**: **Create key**, then **Copy public certificate**. The private key stays in the Android keystore.
3. In the control panel: **API applications** → add an application in the **Production** environment, choose **Generate outside the browser and import public certificate**, paste the certificate and set the **Redirect URL** to the return address Plus shows (**Copy the return address**).
4. Still in the panel: **Activate by linking accounts**: choose your bank and country and allow your own accounts. See [Enable Banking: linked accounts](https://enablebanking.com/docs/api/linked-accounts/).
5. In Plus, section **2**: paste the application ID (UUID) and tap **Save and check**.
6. Section **3. Banks → Add bank**: the same country and bank, and consent for the same accounts. Then tap the bank and assign each account to a budget account.

If a bank shows 0 accounts, check that the accounts are linked to the same application and country in the panel, then disconnect the bank in Plus and add it again.

If one bank cannot be reached, Plus still downloads the others and shows the reason. A consent has an end date: 7 days before it Plus reminds you and offers **Renew the consent**.

A refund gets the category of the matching purchase when Plus finds one. When it is not clear whether a payment is a refund or income, Plus asks.

In the review, tap a transaction. A new one shows the payee, category and account it will be saved with; one that matches an entry shows the bank and YNAB side by side, with differences highlighted. **Save as** changes how it is saved: a new entry, a transfer, a scheduled payment or an entry already in YNAB. A new transaction close to the day of a scheduled one waits under **To decide** when it may be that payment: the amount is the same or close, the payee looks the same, or the payee is unknown. A card purchase waits only when the amount is the same. When a bank transaction matches an entry whose payee differs from the bank's name, for example one entered from a notification, Plus offers to always replace the bank's name with your payee: the name, shortened (for example “JMP S.A. BIEDRONKA 3415” → “BIEDRONKA”), is saved as a payee rule on this phone, so a later payment without a notification gets the same payee. **Save** shows a short list and the same choice for all names at once. Payee rules stay on the phone; YNAB 4 on the computer keeps its own rename rules. The details also show the memo you typed on the YNAB entry, and **Open in the form…** opens a new transaction in the YNAB form before anything is saved, for a payee, a category, a memo or a split; it enters the budget only when you save the form. For a transaction already in YNAB, **Open the entry…** opens that entry.

For a payment between two of your own accounts, open the transaction, tap **Save as**, then **Transfer between accounts…**, and choose the other account. Plus then asks **Always a transfer?** with a text from the bank line (for example “Top-Up by *0312”): **Always** keeps a rule, so the next bank line on that account containing the text is prepared as the same transfer, in the same direction; **Only this time** keeps no rule. When the other side of the transfer is waiting on the other account, the review asks you to save that one first instead of making a second transfer. **Transfer rules** in the bank review lists the rules; tap one to remove it.

When you assign a bank account, Plus asks from when to compare it with YNAB: **From today** if the account is already up to date in YNAB, a date, or the last 90 days. Earlier bank transactions and YNAB entries stay out of the review; change it in **⋯ → Compare from**. Several bank accounts can feed one YNAB account (for example a main and a card account): the balance is then compared with their sum, and moves between them are skipped. An entry typed as the sum of two or three bank transactions is offered under **To decide** as **One entry for 2 transactions?**; **Match together** links them all to it.

New entries from the bank get the day of the purchase when the bank gives it, not the booking day; a pending transaction keeps its date once booked. On the day a schedule is due, YNAB enters it in the morning and the bank shows it later, after a weekend or a holiday even days later: for up to 4 days the balance card leaves that scheduled entry out and names it. Payments the bank still holds and YNAB does not have yet are named too. **Adjust to the bank** is not offered for them, because they arrive from the bank once booked.

If a bank transaction was imported before and its entry was later deleted in YNAB, it goes to **To decide** with **Add again** or **Keep deleted**; **Keep deleted** is remembered.

## Appearance and widgets

- **Plus settings → Settings backup** exports your Plus rules, profiles, goals, saved filters and choices to a file, for example before you move to a new phone.
- **Plus settings → Language** follows the phone, English or Polish for Plus screens. **Display** controls dark theme, transitions, the transaction layout and the message shown after saving a transaction.
- Turn on the optional daily overspending notice if you want a heads-up when opening a budget.
- Add the **Budget (Plus)** widget for current-month spending, overspent categories and upcoming payments. The widget respects the app's amount-hiding and PIN settings. The **New transaction** widgets open the editor directly.
- **App icon without a white frame** (selected by default in Morphe) makes the original icon fill the whole launcher tile on Android 8 and newer.
- **App shortcuts:** press and hold the app icon for **To review**, **From bank** and **New transaction** (Android 7.1 and later). Each opens the budget first, asking for the passcode if you use one; drag one to the home screen to keep it as its own icon. **To review** appears once the app has notification access or something is waiting, **From bank** once a bank is connected.
- To verify the refreshed public build, open **Plus settings** and check the bundle version in the header.
