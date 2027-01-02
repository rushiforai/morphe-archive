package org.classicbudget.patch;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import java.util.List;
import java.util.TreeSet;

/**
 * "Why did nothing arrive?" as a checklist: each link of the chain from the bank's notification to "To review",
 * per bank profile, with what to tap when a link is missing. Plus cannot post a test notification as the bank app
 * (Android does not allow it), so the list is built from what Plus has actually seen.
 */
final class ReceiptCheck {
    static final String OK = "✓ ", WARN = "⚠ ", INFO = "· ";

    private ReceiptCheck() { }

    /** One bank profile as the check sees it. */
    static final class Bank {
        String name = "", pkg = "";
        boolean on, inbox, installed, mapped, budgetOpen;
        String lastSeen = ""; // date of the newest payment read from this bank (kept 45 days), "" for none
        int unreadSince;      // notifications from this bank no rule read since lastSeen (waiting in "To review")
    }

    static String report(Context context, boolean granted, boolean connected) {
        return text(granted, connected, NotificationFields.sensitiveAllowed(context), banks(context));
    }

    static List<Bank> banks(Context context) {
        SharedPreferences profiles = context.getSharedPreferences("cb-alert-profiles-v1", Context.MODE_PRIVATE);
        TreeSet<String> pkgs = new TreeSet<>();
        for (String key : profiles.getAll().keySet()) if (key.startsWith("profile/")) pkgs.add(key.substring(8));
        BankImportStore store = null;
        try {
            store = BankImportStore.open(context);
        } catch (Exception noBudget) {
            // Without an open budget the account links cannot be checked; said per bank.
        }
        SharedPreferences merchant = MerchantStore.prefs(context);
        List<MerchantNames.Seen> seen = MerchantStore.list(context);
        java.util.ArrayList<Bank> banks = new java.util.ArrayList<>();
        for (String pkg : pkgs) {
            Bank b = new Bank();
            b.pkg = pkg;
            try {
                b.name = new AlertProfile(profiles.getString("profile/" + pkg, "")).name;
            } catch (Exception unreadable) {
                b.name = pkg;
            }
            b.on = profiles.getBoolean("on/" + pkg, false);
            b.inbox = profiles.getBoolean("inbox/" + pkg, false);
            try {
                context.getPackageManager().getPackageInfo(pkg, 0);
                b.installed = true;
            } catch (PackageManager.NameNotFoundException missing) {
                b.installed = false;
            }
            for (MerchantNames.Seen s : seen) if (pkg.equals(s.source) && s.date.compareTo(b.lastSeen) > 0) b.lastSeen = s.date;
            java.text.SimpleDateFormat day = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT);
            for (UnknownAlerts.Entry e : UnknownAlerts.list(context))
                if (pkg.equals(e.source) && day.format(new java.util.Date(e.at)).compareTo(b.lastSeen) >= 0) b.unreadSince++;
            b.budgetOpen = store != null;
            if (store != null) {
                try {
                    String prefix = "notification_account:" + pkg + ":" + EnableBankingCore.sha256Hex(store.key) + ":";
                    for (String key : merchant.getAll().keySet()) if (key.startsWith(prefix)) { b.mapped = true; break; }
                } catch (Exception noHash) {
                    b.budgetOpen = false;
                }
            }
            banks.add(b);
        }
        return banks;
    }

    /** One line of "recently skipped" for the screen: the notification's own title and, in plain words, what became of it. */
    static final class Skip {
        String title = "", what = "";
        boolean hidden;
        /** No amount in it (an advert, a card check): not a payment that could be missing, so it is only counted. */
        boolean noise;
    }

    /** From the stored note "title · why no rule read it · what happened" (AlertProfileListener.receive). */
    static Skip skip(String raw) {
        Skip s = new Skip();
        int end = raw.length();
        for (String mark : new String[] {" · rule ", " · rules ", " · more than ", " · " + AlertProfile.NO_RULE, " · content hidden by Android"}) {
            int at = raw.indexOf(mark);
            if (at >= 0 && at < end) end = at;
        }
        s.title = raw.substring(0, end).replace("(no title)", tr("(no title)", "(bez tytułu)"));
        s.hidden = raw.contains(" · content hidden by Android");
        if (s.hidden) s.what = tr("content hidden by Android", "treść ukryta przez Androida");
        else if (raw.endsWith("kept in To review")) s.what = tr("kept in To review", "zachowane w „Do przejrzenia”");
        else if (raw.endsWith("text muted") || raw.endsWith("title muted")) s.what = tr("ignored, as you asked", "zignorowane zgodnie z Twoim wyborem");
        else s.noise = true;
        return s;
    }

    /** The checklist from the facts alone (kept apart so the wording can be checked without a phone). */
    static String text(boolean granted, boolean connected, Boolean sensitiveAllowed, List<Bank> banks) {
        StringBuilder out = new StringBuilder();
        if (!granted) out.append(WARN).append(tr("Android has not given Plus notification access: Notification profiles → Android notification access.",
            "Android nie dał Plusowi dostępu do powiadomień: Profile powiadomień → Dostęp do powiadomień w Androidzie."));
        else if (!connected) out.append(WARN).append(tr("Access is on, but the listener is not connected yet. Turn the access off and on again, or restart the phone.",
            "Dostęp jest włączony, ale odbiornik jeszcze się nie połączył. Wyłącz i włącz dostęp albo uruchom telefon ponownie."));
        else out.append(OK).append(tr("Notification access is on and the listener is connected.", "Dostęp do powiadomień włączony, odbiornik połączony."));
        if (Boolean.FALSE.equals(sensitiveAllowed)) out.append('\n').append(WARN).append(tr(
            "Android may hide some bank notifications from Plus (it takes them for one-time codes): Tools → Allow via Shizuku.",
            "Android może ukrywać przed Plusem część powiadomień banku (bierze je za kody jednorazowe): Narzędzia → Zezwól przez Shizuku."));
        if (banks.isEmpty()) {
            out.append('\n').append(WARN).append(tr("No bank profile yet: Notification profiles → Browse the profile catalog.",
                "Brak profilu banku: Profile powiadomień → Przeglądaj katalog profili."));
            return out.toString();
        }
        for (Bank b : banks) {
            out.append("\n\n").append(b.name);
            if (!b.on || !b.inbox) {
                out.append('\n').append(WARN).append(tr("The profile is off: Notification profiles → ", "Profil jest wyłączony: Profile powiadomień → "))
                    .append(b.name).append(tr(" → turn it on.", " → włącz go."));
            } else {
                out.append('\n').append(OK).append(tr("Profile on.", "Profil włączony."));
            }
            if (!b.installed) out.append('\n').append(WARN).append(tr("The bank's app (", "Aplikacji banku (")).append(b.pkg)
                .append(tr(") is not on this phone, so its notifications cannot arrive.", ") nie ma na tym telefonie, więc jej powiadomienia nie przyjdą."));
            // Two or more payments-looking notifications no rule could read since the last good one: a new layout.
            if (b.on && b.unreadSince >= 2) out.append('\n').append(WARN)
                .append(tr("Not read since the last payment: ", "Nierozpoznane od ostatniej płatności: ")).append(b.unreadSince)
                .append(tr(". The bank may have changed how its notifications look: To review → Create a rule on one of them.",
                    ". Bank mógł zmienić wygląd powiadomień: Do przejrzenia → Utwórz regułę przy jednym z nich."));
            if (!b.lastSeen.isEmpty()) out.append('\n').append(OK).append(tr("Last payment read: ", "Ostatnia odczytana płatność: ")).append(b.lastSeen);
            else out.append('\n').append(INFO).append(tr("No payment read from this bank in the last 45 days. If you paid, check that the bank app shows notifications for payments.",
                "Brak odczytanych płatności z tego banku w ostatnich 45 dniach. Jeśli była płatność, sprawdź, czy aplikacja banku pokazuje powiadomienia o płatnościach."));
            if (!b.budgetOpen) out.append('\n').append(INFO).append(tr("Open a budget to check its account links.", "Otwórz budżet, żeby sprawdzić przypisanie kont."));
            else if (b.mapped) out.append('\n').append(OK).append(tr("Bank account linked to a YNAB account.", "Rachunek banku przypisany do konta YNAB."));
            else out.append('\n').append(INFO).append(tr("No account link: you choose the account in the form (Notification profiles → Payees and accounts).",
                "Bez przypisania konta: wybierzesz je w formularzu (Profile powiadomień → Płatnicy i konta)."));
        }
        return out.toString();
    }

    /**
     * The receipt notes are stored in English when a notification arrives (tests and bug reports read them); with
     * Polish screens they are shown in Polish, like the rest of the status.
     */
    static String shown(String raw) {
        if (raw == null || raw.isEmpty() || !PlusLang.polish()) return raw;
        String s = raw;
        s = s.replace("content hidden by Android (sensitive notification)", "treść ukryta przez Androida (powiadomienie wrażliwe)");
        s = s.replace("no rule for this title", "brak reguły dla tego tytułu");
        s = s.replace("kept in To review", "zachowane w Do przejrzenia");
        s = s.replace("no amount in the text", "brak kwoty w treści");
        s = s.replace("title muted", "tytuł wyciszony");
        s = s.replace("text muted", "zawiera ignorowany tekst");
        s = s.replace("(no title)", "(bez tytułu)");
        s = s.replaceAll("rules (\\d+) and (\\d+) read (\\S+) differently:", "reguły $1 i $2 różnie odczytały $3:");
        s = s.replaceAll("rule (\\d+) found no amount in \"([^\"]*)\"", "reguła $1 nie odczytała kwoty z „$2”");
        s = s.replaceAll("rule (\\d+) found no payment \\(amount 0\\)", "reguła $1: kwota 0");
        s = s.replaceAll("rule (\\d+) found no payee, memo or date", "reguła $1 nie znalazła płatnika, opisu ani daty");
        s = s.replaceAll("rule (\\d+) found no amount", "reguła $1 nie znalazła kwoty");
        s = s.replaceAll("rule (\\d+) read two amounts:", "reguła $1 odczytała dwie kwoty:");
        s = s.replaceAll("rule (\\d+) excludes \"([^\"]*)\"", "reguła $1 pomija powiadomienia ze słowem „$2”");
        s = s.replaceAll("more than (\\d+) payments", "więcej niż $1 operacje");
        s = s.replaceAll("rule (\\d+) found no payee", "reguła $1 nie znalazła płatnika");
        s = s.replaceAll(" · NEW(?=\\n|$)", " · nowe");
        s = s.replaceAll(" · KNOWN(?=\\n|$)", " · znane");
        s = s.replaceAll(" · SKIPPED(?=\\n|$)", " · pominięte");
        s = s.replaceAll(" · FAILED(?=\\n|$)", " · błąd zapisu");
        return s;
    }

    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
}
