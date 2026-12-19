package org.classicbudget.patch;

import android.app.Notification;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.service.notification.StatusBarNotification;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RemoteViews;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The texts of a notification that profile rules read: titles (the title, the expanded title, and from other layouts
 * the conversation title and the senders) and four bodies in AlertProfile.BODIES order (text, bigText, textLines,
 * subText). Some apps keep the text elsewhere: a messaging layout (android.messages) or a layout of their own
 * (RemoteViews). That text only fills an empty body, so a notification read before reads exactly as before.
 */
final class NotificationFields {
    private NotificationFields() { }

    static final int LIMIT = 16384;

    static final class Texts {
        String[] titles;
        String[] bodies;
        /** Where the extra text came from: "", "messages" or "layout". */
        String extra = "";
    }

    static Texts read(Context context, Notification n) {
        Bundle b = n.extras;
        Texts t = new Texts();
        List<String> titles = new ArrayList<>();
        titles.add(value(b, Notification.EXTRA_TITLE));
        titles.add(value(b, Notification.EXTRA_TITLE_BIG));
        String[] bodies = {value(b, Notification.EXTRA_TEXT), value(b, Notification.EXTRA_BIG_TEXT), lines(b), value(b, Notification.EXTRA_SUB_TEXT)};

        List<String> senders = new ArrayList<>();
        String messages = messages(b, senders);
        if (!messages.isEmpty()) {
            addTitle(titles, value(b, "android.conversationTitle"));
            for (String s : senders) addTitle(titles, s);
            if (fill(bodies, messages)) t.extra = "messages";
        }
        // Before Android 7 every notification has a layout object (the standard one): only own layouts are read, from 7 on.
        if (t.extra.isEmpty() && Build.VERSION.SDK_INT >= 24 && !hasDigits(bodies)) {
            List<String> shown = layoutTexts(context, n);
            if (!shown.isEmpty()) {
                StringBuilder all = new StringBuilder();
                for (String s : shown) {
                    if (all.length() + s.length() + 1 > LIMIT) break;
                    all.append(s).append('\n');
                    if (s.length() <= 120 && s.indexOf('\n') < 0) addTitle(titles, s);
                }
                if (fill(bodies, all.toString().trim())) t.extra = "layout";
            }
        }
        t.titles = titles.toArray(new String[0]);
        t.bodies = bodies;
        return t;
    }

    /** The first empty body of bigText, text, textLines, subText gets the text. */
    private static boolean fill(String[] bodies, String text) {
        if (text.isEmpty()) return false;
        for (int k : new int[]{1, 0, 2, 3}) {
            if (bodies[k].isEmpty()) {
                bodies[k] = text;
                return true;
            }
        }
        return false;
    }

    private static void addTitle(List<String> titles, String title) {
        if (title == null) return;
        String clean = title.trim();
        if (clean.isEmpty() || clean.length() > 240 || titles.size() >= 16) return;
        for (String t : titles) if (t.equals(clean)) return;
        titles.add(clean);
    }

    private static boolean hasDigits(String[] bodies) {
        for (String body : bodies) for (int i = 0; i < body.length(); i++) if (Character.isDigit(body.charAt(i))) return true;
        return false;
    }

    static String value(Bundle b, String key) {
        Object v = b == null ? null : b.get(key);
        return v instanceof CharSequence && ((CharSequence) v).length() <= LIMIT ? v.toString() : "";
    }

    static String lines(Bundle b) {
        Object lines = b == null ? null : b.get(Notification.EXTRA_TEXT_LINES);
        if (!(lines instanceof CharSequence[])) return "";
        StringBuilder text = new StringBuilder();
        for (CharSequence line : (CharSequence[]) lines) {
            if (line == null) continue;
            if (text.length() + line.length() > LIMIT) return "";
            text.append(line).append('\n');
        }
        return text.toString();
    }

    /** Messaging layout: the texts, one per line, oldest first; the senders' names go to {@code senders}. */
    private static String messages(Bundle b, List<String> senders) {
        Object raw = b == null ? null : b.get("android.messages");
        if (!(raw instanceof Parcelable[])) return "";
        StringBuilder text = new StringBuilder();
        Parcelable[] items = (Parcelable[]) raw;
        for (int i = 0; i < items.length && i < 25; i++) {
            if (!(items[i] instanceof Bundle)) continue;
            Bundle m = (Bundle) items[i];
            String body = value(m, "text");
            if (!body.isEmpty() && text.length() + body.length() + 1 <= LIMIT) text.append(body).append('\n');
            String sender = value(m, "sender");
            if (sender.isEmpty() && Build.VERSION.SDK_INT >= 28) {
                try {
                    Object person = m.get("sender_person");
                    if (person instanceof android.app.Person && ((android.app.Person) person).getName() != null)
                        sender = ((android.app.Person) person).getName().toString();
                } catch (RuntimeException ignored) { }
            }
            if (!sender.isEmpty()) senders.add(sender);
        }
        return text.toString().trim();
    }

    /** The texts of the app's own layout (expanded first), as shown; empty when it has none or it cannot be drawn. */
    static List<String> layoutTexts(Context context, Notification n) {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) return drawn(context, n);
        // Views are drawn on the main thread; the manual check runs on its own thread.
        final List<String> out = new ArrayList<>();
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            try { out.addAll(drawn(context, n)); } finally { done.countDown(); }
        });
        try {
            if (!done.await(3, java.util.concurrent.TimeUnit.SECONDS)) return new ArrayList<>();
        } catch (InterruptedException stop) {
            Thread.currentThread().interrupt();
            return new ArrayList<>();
        }
        synchronized (out) { return new ArrayList<>(out); }
    }

    @SuppressWarnings("deprecation")
    private static List<String> drawn(Context context, Notification n) {
        List<String> out = new ArrayList<>();
        for (RemoteViews views : new RemoteViews[]{n.bigContentView, n.contentView}) {
            if (views == null) continue;
            try {
                View root = views.apply(context, null);
                collect(root, out);
            } catch (Throwable cannotDraw) {
                // Another app's layout: anything can go wrong; the standard fields stay.
            }
            if (!out.isEmpty()) break;
        }
        return out;
    }

    private static void collect(View view, List<String> out) {
        if (out.size() >= 40) return;
        if (view instanceof TextView && view.getVisibility() == View.VISIBLE) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.toString().trim().length() > 0 && text.length() <= 4000) out.add(text.toString().trim());
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), out);
        }
    }

    /** Every field of the notifications in the status bar from apps with a profile, for "Notification fields". */
    static String describe(Context context, StatusBarNotification[] events, java.util.Set<String> apps) {
        StringBuilder out = new StringBuilder();
        if (events == null) return out.toString();
        StatusBarNotification[] sorted = events.clone();
        Arrays.sort(sorted, (a, c) -> Long.compare(c.getPostTime(), a.getPostTime()));
        int shown = 0;
        for (StatusBarNotification e : sorted) {
            if (!apps.contains(e.getPackageName()) || shown >= 8) continue;
            shown++;
            Notification n = e.getNotification();
            out.append("=== ").append(e.getPackageName()).append(" · ")
                .append(new java.text.SimpleDateFormat("dd.MM HH:mm:ss", Locale.ROOT).format(new java.util.Date(e.getPostTime())))
                .append((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0 ? " · group summary" : "").append('\n');
            Bundle b = n.extras;
            if (b != null) {
                List<String> keys = new ArrayList<>(b.keySet());
                java.util.Collections.sort(keys);
                for (String key : keys) {
                    Object v;
                    try { v = b.get(key); } catch (RuntimeException unreadable) { v = "(unreadable)"; }
                    String shownValue = show(v, 0);
                    if (!shownValue.isEmpty()) out.append(key).append(" = ").append(shownValue).append('\n');
                }
            }
            out.append("custom layout: ").append(n.bigContentView != null ? "expanded " : "").append(n.contentView != null ? "collapsed" : "")
                .append(n.bigContentView == null && n.contentView == null ? "none" : "").append('\n');
            List<String> layout = layoutTexts(context, n);
            if (!layout.isEmpty()) out.append("layout texts: ").append(String.join(" | ", layout)).append('\n');
            try {
                Texts t = read(context, n);
                out.append("Plus reads · titles: ").append(String.join(" | ", t.titles)).append('\n');
                for (int k = 0; k < t.bodies.length; k++)
                    if (!t.bodies[k].isEmpty()) out.append("Plus reads · ").append(AlertProfile.BODIES[k + 1]).append(": ").append(t.bodies[k]).append('\n');
                if (!t.extra.isEmpty()) out.append("(extra text from: ").append(t.extra).append(")\n");
            } catch (RuntimeException failed) {
                out.append("Plus reads: error ").append(failed.getClass().getSimpleName()).append('\n');
            }
            out.append('\n');
        }
        return out.toString();
    }

    private static String show(Object v, int depth) {
        if (v == null) return "null";
        if (v instanceof CharSequence) return '"' + cut(v.toString()) + '"';
        if (v instanceof CharSequence[]) {
            List<String> parts = new ArrayList<>();
            for (CharSequence c : (CharSequence[]) v) parts.add(c == null ? "null" : '"' + cut(c.toString()) + '"');
            return "[" + String.join(", ", parts) + "]";
        }
        if (v instanceof Bundle) {
            if (depth > 2) return "{…}";
            Bundle b = (Bundle) v;
            List<String> parts = new ArrayList<>();
            for (String key : b.keySet()) {
                Object x;
                try { x = b.get(key); } catch (RuntimeException unreadable) { x = "(unreadable)"; }
                parts.add(key + "=" + show(x, depth + 1));
            }
            return "{" + String.join(", ", parts) + "}";
        }
        if (v instanceof Parcelable[]) {
            List<String> parts = new ArrayList<>();
            for (Parcelable p : (Parcelable[]) v) parts.add(depth > 2 ? "…" : show(p, depth + 1));
            return "[" + String.join(", ", parts) + "]";
        }
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        if (Build.VERSION.SDK_INT >= 28 && v instanceof android.app.Person)
            return "Person(" + (((android.app.Person) v).getName() == null ? "" : '"' + cut(((android.app.Person) v).getName().toString()) + '"') + ")";
        return v.getClass().getSimpleName();
    }

    private static String cut(String s) {
        return s.length() > 600 ? s.substring(0, 600) + "…" : s;
    }

    /**
     * Android 15 and later give notification listeners a placeholder instead of a notification it takes for a one-time
     * code: the app's name as the title and "Sensitive notification content hidden" (in the phone's language) as the
     * text. Only an app allowed RECEIVE_SENSITIVE_NOTIFICATIONS (adb appops) gets the real text.
     * Returns true (allowed or before Android 15), false (hidden), or null (unknown).
     */
    static Boolean sensitiveAllowed(Context context) {
        if (Build.VERSION.SDK_INT < 35) return Boolean.TRUE;
        try {
            android.app.AppOpsManager ops = (android.app.AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
            if (ops == null) return null;
            int mode = ops.unsafeCheckOpNoThrow("android:receive_sensitive_notifications", android.os.Process.myUid(), context.getPackageName());
            return mode == android.app.AppOpsManager.MODE_ALLOWED;
        } catch (RuntimeException unknownOp) {
            return null;
        }
    }

    /** The placeholder above, as far as it can be told: the title is the sending app's name and no text has a digit. */
    static boolean looksHidden(Context context, String pkg, String[] titles, String[] bodies) {
        if (Build.VERSION.SDK_INT < 35) return false;
        String placeholder = hiddenText();
        if (placeholder != null) for (String b : bodies) if (b != null && b.trim().equals(placeholder)) return true;
        if (Boolean.TRUE.equals(sensitiveAllowed(context)) || hasDigits(bodies)) return false;
        for (String t : titles) for (int i = 0; i < t.length(); i++) if (Character.isDigit(t.charAt(i))) return false;
        try {
            android.content.pm.PackageManager pm = context.getPackageManager();
            String label = String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0))).trim();
            return !label.isEmpty() && label.equalsIgnoreCase(titles[0].trim());
        } catch (Exception unknownApp) {
            return false;
        }
    }

    /** Android's own placeholder text for a hidden notification, in the phone's language; null if this Android has none. */
    static String hiddenText() {
        try {
            android.content.res.Resources system = android.content.res.Resources.getSystem();
            int id = system.getIdentifier("redacted_notification_message", "string", "android");
            return id == 0 ? null : system.getString(id).trim();
        } catch (RuntimeException none) {
            return null;
        }
    }

    /** The command that lets Plus read such notifications, for this phone's Plus package. */
    static String allowCommand(Context context) {
        return "adb shell cmd appops set --user 0 " + context.getPackageName() + " RECEIVE_SENSITIVE_NOTIFICATIONS allow";
    }

    /** For sharing: every digit becomes 0, so amounts, balances and account numbers do not leave the phone. */
    static String masked(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            out.append(Character.isDigit(c) ? '0' : c);
        }
        return out.toString();
    }
}
