package org.classicbudget.patch;

import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.SystemClock;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.json.JSONException;

/** Capture is filtered by sender before looking inside Android extras. Samples only live in RAM. */
public final class AlertProfileListener extends NotificationListenerService {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    static final String STORE = "cb-alert-profiles-v1";
    static boolean connected;
    private static volatile AlertProfileListener active;
    private static final Map<String,Sample> samples = new HashMap<>();
    private final android.os.Handler expiry = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable expire = new Runnable() {
        @Override public void run() {
            long now = SystemClock.elapsedRealtime();
            long next = Long.MAX_VALUE;
            java.util.Iterator<Sample> it = samples.values().iterator();
            while (it.hasNext()) {
                long remaining = it.next().at + 300000 - now;
                if (remaining <= 0) it.remove();
                else next = Math.min(next,remaining);
            }
            if (next != Long.MAX_VALUE) expiry.postDelayed(this,next);
        }
    };
    private static String requested = "";
    private static long deadline;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences(STORE,0); }

    static final class Sample {
        final String[] titles, bodies;
        /** The first payment read (wizard hints); all of them in hits. */
        final AlertProfile.Hit hit;
        final List<AlertProfile.Hit> hits;
        final long at = SystemClock.elapsedRealtime();
        Sample(String[] titles, String[] bodies, List<AlertProfile.Hit> hits) {
            this.titles = titles;
            this.bodies = bodies;
            this.hits = hits;
            this.hit = hits.isEmpty() ? null : hits.get(0);
        }
    }

    static void request(String pkg) {
        requested = pkg;
        deadline = SystemClock.elapsedRealtime() + 300000;
    }

    static Sample sample(String pkg) {
        Sample item = samples.get(pkg);
        if (item != null && SystemClock.elapsedRealtime() - item.at >= 300000) {
            samples.remove(pkg);
            return null;
        }
        return item;
    }

    /** Apps with a notification in the status bar now (newest first): the wizard offers them first. */
    static List<String> notifying() {
        List<String> out = new ArrayList<>();
        AlertProfileListener service = active;
        if (service == null) return out;
        try {
            StatusBarNotification[] shown = service.getActiveNotifications();
            if (shown == null) return out;
            java.util.Arrays.sort(shown, (a, b) -> Long.compare(b.getPostTime(), a.getPostTime()));
            for (StatusBarNotification n : shown) {
                String pkg = n.getPackageName();
                if (!out.contains(pkg) && !pkg.equals(service.getPackageName()) && !pkg.equals("android")) out.add(pkg);
            }
        } catch (RuntimeException unavailable) {
            // The listener can be disconnected at any moment: offer the installed apps only.
        }
        return out;
    }

    static void clear(String pkg) {
        samples.remove(pkg);
        if (requested.equals(pkg)) requested = "";
    }

    public void onListenerConnected() {
        active = this;
        connected = true;
        try {
            catchUp();
        } catch (RuntimeException unavailable) {
            // Android refused the list: "Check recent notifications" and the bank import remain.
        }
    }

    private static final long CATCH_UP_MILLIS = 24L * 60 * 60 * 1000;

    /**
     * Android can end the app in the background (OnePlus does); a payment that came meanwhile was never delivered, although
     * its notification still waits in the status bar (29.12.2026). After a break everything newer than the last notification
     * Plus handled is read now, oldest first. Older ones were handled already: a card the person ignored must not come back.
     */
    private void catchUp() {
        SharedPreferences store = MerchantStore.prefs(this);
        long last = store.getLong("last_received", 0);
        int before = store.getInt("profile_received_NEW", 0);
        StatusBarNotification[] shown = last == 0 ? null : getActiveNotifications();
        if (shown != null) {
            java.util.Arrays.sort(shown, (a, b) -> Long.compare(a.getPostTime(), b.getPostTime()));
            long since = Math.max(last, System.currentTimeMillis() - CATCH_UP_MILLIS);
            for (StatusBarNotification n : shown) if (n.getPostTime() > since) receive(n, true);
        }
        MerchantStore.connected(this, store.getInt("profile_received_NEW", 0) - before);
    }

    public void onListenerDisconnected() { reset(); }
    public void onDestroy() { expiry.removeCallbacks(expire); reset(); super.onDestroy(); }

    private static void reset() {
        active = null;
        connected = false;
        samples.clear();
        requested = "";
    }

    static String rescan() {
        AlertProfileListener service = active;
        if (service == null) return tr("The listener is not connected.", "Odbiornik nie jest połączony.");
        int saved = 0;
        int checked = 0;
        int known = 0;
        StringBuilder skipped = new StringBuilder();
        try {
            StatusBarNotification[] events = service.getActiveNotifications();
            if (events != null) for (StatusBarNotification event : events) {
                if (event.getPostTime() < System.currentTimeMillis() - 1800000L) continue;
                MerchantStore.Record result;
                String why;
                synchronized (service) {
                    service.last = "";
                    result = service.receive(event,false);
                    why = service.last;
                }
                if (result != null) checked++;
                if (result == MerchantStore.Record.NEW) saved++;
                if (result == MerchantStore.Record.KNOWN) known++;
                if (!why.isEmpty()) skipped.append("\n· ").append(why);
            }
        } catch (RuntimeException unavailable) { return tr("Android did not share the notifications.", "Android nie udostępnił powiadomień."); }
        // "Known": already in To review, in History or found in the budget.
        String report = tr("Checked ", "Sprawdzono ") + checked + tr(" · new ", " · nowe ") + saved
            + tr(" · known ", " · znane ") + known + tr(" · skipped ", " · pominięte ") + (checked - saved - known) + skipped;
        MerchantStore.rescanReceipt(service,report);
        return report;
    }

    /** "Notification fields": every field of the notifications in the status bar from apps with a profile switched on. */
    static String fields() {
        AlertProfileListener service = active;
        if (service == null) return tr("The listener is not connected.", "Odbiornik nie jest połączony.");
        try {
            SharedPreferences store = prefs(service);
            java.util.Set<String> apps = new java.util.HashSet<>();
            for (String key : store.getAll().keySet())
                if (key.startsWith("on/") && store.getBoolean(key, false)) apps.add(key.substring(3));
            String text = NotificationFields.describe(service, service.getActiveNotifications(), apps);
            return text.isEmpty() ? tr("No notification from a bank app with a profile switched on is in the status bar.",
                "W pasku nie ma powiadomienia z aplikacji banku z włączonym profilem.") : text;
        } catch (RuntimeException unavailable) {
            return tr("Android did not share the notifications.", "Android nie udostępnił powiadomień.");
        }
    }

    /** Why the notification of the last manual check was skipped ("" when it was read). */
    private String last = "";

    public void onNotificationPosted(StatusBarNotification event) {
        receive(event,true);
    }

    private MerchantStore.Record receive(StatusBarNotification event, boolean automatic) {
        String pkg = event.getPackageName();
        SharedPreferences store = prefs(this);
        boolean on = store.getBoolean("on/" + pkg,false);
        // "Naucz z powiadomienia" asks for one notification of an app that may have no profile yet (RAM only, 5 min).
        boolean wanted = automatic && requested.equals(pkg) && SystemClock.elapsedRealtime() < deadline;
        if (!on && !wanted) return null;
        try {
            Notification n = event.getNotification();
            if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0 || n.extras == null) return null;
            NotificationFields.Texts read = NotificationFields.read(this,n);
            String[] titles = read.titles;
            String[] bodies = read.bodies;
            String text = store.getString("profile/" + pkg,"");
            AlertProfile profile = text.isEmpty() ? null : new AlertProfile(text);
            // One notification may hold two payments (loan interest and capital): each becomes its own entry.
            List<AlertProfile.Hit> hits = profile == null ? new ArrayList<>() : profile.readAll(titles,bodies);
            MerchantStore.Record result = MerchantStore.Record.SKIPPED;
            if (on && profile != null && store.getBoolean("inbox/" + pkg,false)) {
                result = MerchantStore.recordAll(this,pkg,event.getKey(),event.getPostTime(),hits);
                String why = "";
                boolean changed = !hits.isEmpty(), blank = false;
                if (hits.isEmpty()) {
                    // Not read by any rule (a refund, a declined payment, a new layout): offer it in "To review" to learn a rule from it.
                    UnknownAlerts.Entry unknown = UnknownAlerts.from(pkg,event.getPostTime(),event.getKey(),titles,bodies);
                    boolean kept = UnknownAlerts.record(this,unknown);
                    // Said on the status screen, so a payment that did not arrive can be explained afterwards.
                    String title = AlertProfile.clean(titles[0].isEmpty() ? titles[1] : titles[0]);
                    boolean hidden = unknown == null && NotificationFields.looksHidden(this,pkg,titles,bodies);
                    changed = kept;
                    // A bank app's empty notification, posted again every second or two while the app works (IKO, 30.12: 33 000
                    // of them): no title and no amount, so there is nothing to report. Noting each one hid the last real result.
                    blank = title.isEmpty() && unknown == null && !hidden && profile.skipped.equals(AlertProfile.NO_RULE);
                    why = (title.isEmpty() ? "(no title)" : title.length() > 80 ? title.substring(0,80) + "…" : title)
                        + " · " + (hidden ? "content hidden by Android (sensitive notification)" : profile.skipped + " · " + (unknown == null ? "no amount in the text"
                        : kept ? "kept in To review" : UnknownAlerts.isMutedText(this,unknown) ? "text muted" : "title muted"));
                    // Only what looks like a payment: the app's other notifications (status, offers) would push it out.
                    if (automatic && (hidden || unknown != null || !profile.skipped.equals(AlertProfile.NO_RULE)))
                        MerchantStore.skip(this,event.getPostTime(),why);
                    if (automatic && hidden) ShizukuGrant.hiddenSeen(this,pkg);
                }
                // Read: kept too, so a rule for its other lines (loan capital next to interest) can be learnt now.
                else UnknownAlerts.recordRead(this,UnknownAlerts.from(pkg,event.getPostTime(),event.getKey(),titles,bodies),event.getKey(),hits);
                if (changed) AppShortcuts.refresh(this); // the count in the "To review" shortcut
                if (automatic && !blank) MerchantStore.receipt(this,event.getPostTime(),result,
                    profile.name + " · " + result.name() + (why.isEmpty() ? "" : "\n" + why),rules(hits));
                else if (!automatic) last = result == MerchantStore.Record.SKIPPED ? why : "";
            }
            if (!automatic) return result;
            boolean full = requested.equals(pkg) && SystemClock.elapsedRealtime() < deadline;
            if (full) requested = "";
            Sample previous = sample(pkg);
            if (full || previous == null || previous.titles == null) {
                samples.put(pkg,new Sample(full ? titles : null,full ? bodies : null,hits));
                expiry.removeCallbacks(expire);
                expire.run();
            }
            return result;
        } catch (JSONException | RuntimeException malformed) {
            return MerchantStore.Record.FAILED;
        }
    }

    /** Rule numbers for the receipt: "0" none, "3", or "3+8" for a notification with two payments. */
    static String rules(List<AlertProfile.Hit> hits) {
        if (hits.isEmpty()) return "0";
        StringBuilder out = new StringBuilder();
        for (AlertProfile.Hit h : hits) {
            if (out.length() > 0) out.append('+');
            out.append(h.rule + 1);
        }
        return out.toString();
    }
}
