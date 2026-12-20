package io.github.sabopura.violatv.fix;

import android.app.ActivityManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/**
 * Feature H4 (the notification check). Twitch's notifications reach the phone in steps, and ViolaTV, a re-signed app
 * of its own, can lose them at each: Google Play services carry them, Google must accept the app's registration
 * (Firebase Installations, then an FCM token; see PushNotifications), Android must allow them, Twitch's "Live Now"
 * kind must be on, and battery limits must not stop the app in the background. The check reads each step from the
 * phone, says what stops the notifications, and opens the Android setting that turns it back on. It changes nothing.
 * It also lists Twitch's kinds of notifications (Android channels), as Twitch sorts them by the category its server
 * sends (ctv.b): a following channel going live is "Live Now", a channel the viewer doesn't follow is "Recommended
 * Content", a promotion is "Marketing". Turning one off in Android drops just that kind, so the unwanted ones can
 * go while the rest stay, with nothing in Twitch's code changed.
 */
public final class NotificationCheck {
    static final int FEATURE = Features.CORE_NOTIFICATION_CHECK;
    /** How a line went, worst first; the settings colour it as the health list colours its states (red, yellow, green, grey). */
    public static final int BAD = 0, WARN = 1, GOOD = 2, NOTE = 3;
    /** What a tap on a line opens: nothing, the app's notifications in Android, one kind of them, the app's info page, a problem report, the 1-tap unrestricted battery prompt. */
    public static final int NONE = 0, APP_NOTIFICATIONS = 1, CHANNEL = 2, APP_DETAILS = 3, REPORT = 4, UNRESTRICT_BATTERY = 5;
    /** Firebase Installations' record of the app (PersistedInstallation's Status: REGISTERED, REGISTER_ERROR). */
    static final int REGISTERED = 3, REGISTER_ERROR = 4;
    static final String GOOGLE_SERVICES = "com.google.android.gms";
    /** Where Firebase Messaging keeps its token ("<subtype>|T|<sender>|*"), and the record of Firebase Installations. */
    static final String TOKENS = "com.google.android.gms.appid";
    static final String INSTALLATION = "PersistedInstallation.";
    /** The record is a few hundred bytes; anything far larger is not Firebase's. */
    static final int MOST_BYTES = 64 * 1024;
    /** The id of Twitch's "Live Now" kind of notification (tsv.LIVE_CHANNEL_ID_2), 30.3.0 to 32.2.0. */
    static final String LIVE = "a_live_notification_channel";
    /** Twitch's kinds for channels the viewer doesn't follow, and for its promotions (tsv). */
    static final String RECOMMENDED = "d_recommended_content_notification_channel", MARKETING = "e_marketing_notification_channel";
    /** Twitch names each kind "<letter>_<what>_notification_channel" ("h_other_notifs_channel"), after a version number that is 0 (none) on 32.2.0. */
    static final java.util.regex.Pattern KIND = java.util.regex.Pattern.compile("[0-9]*([a-z]_[a-z_]+_(notification|notifs)_channel)");
    static int sdk = Build.VERSION.SDK_INT;

    private NotificationCheck() {
    }

    /** One line of the check: how it went, its name, what it found, and what a tap opens ([channel] for CHANNEL). */
    public static final class Line {
        public final int state;
        public final String title;
        public final String detail;
        public final int fix;
        public final String channel;

        Line(int state, String title, String detail, int fix, String channel) {
            this.state = state;
            this.title = title;
            this.detail = detail;
            this.fix = fix;
            this.channel = channel;
        }
    }

    /** One of Twitch's kinds of notifications: its Android channel's id, Twitch's name and words for it, and its importance. */
    static final class Kind {
        final String id;
        final String name;
        final String about;
        final int importance;

        Kind(String id, String name, String about, int importance) {
            this.id = id;
            this.name = name;
            this.about = about;
            this.importance = importance;
        }

        /** The id without its version number, as tsv names it; null for a channel that isn't one of Twitch's kinds. */
        String kind() {
            java.util.regex.Matcher name = KIND.matcher(id);
            return name.matches() ? name.group(1) : null;
        }
    }

    /** What the check read from the phone. */
    static final class Phone {
        boolean googleServices;
        /** Firebase Installations' status of the app, or -1 when it recorded none. */
        int installation = -1;
        boolean token;
        /** Whether the patch that lets Google accept a re-signed app is in. */
        boolean pushFix;
        boolean allowed;
        /** The importance of Twitch's "Live Now" kind, or -1 before Twitch made it. */
        int live = -1;
        /** Its channel's id, as Android knows it. */
        String liveId = LIVE;
        /** Twitch's kinds of notifications, in Twitch's order (the letter each id starts with; Android lists them in none). */
        final List<Kind> kinds = new ArrayList<>();
        boolean restricted;
        boolean optimized;
        boolean quiet;
    }

    /**
     * The check's lines for this phone, in the language shown; [pushFix] says whether the push notification fix is in.
     * When the phone can't be read, one line says so and the feature stops for this start.
     */
    public static List<Line> lines(Context context, boolean pushFix, boolean japanese) {
        try {
            return said(read(context, pushFix), japanese);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            List<Line> none = new ArrayList<>();
            none.add(new Line(NOTE, japanese ? "通知の診断" : "Notification check",
                    japanese ? "この端末の状態を読めませんでした。" : "Couldn't read this phone's state.", NONE, null));
            return none;
        }
    }

    /** The worst state among [lines] (a grey note only when every line is one): what the dot on the settings' first page shows. */
    public static int worst(List<Line> lines) {
        int worst = NOTE;
        for (Line line : lines) if (line.state < worst) worst = line.state;
        return worst;
    }

    /** The line under "Notifications" on the settings' first page. */
    public static String summary(List<Line> lines, boolean japanese) {
        int problems = 0;
        int good = 0;
        Line first = null;
        for (Line line : lines) {
            if (line.state == GOOD) good++;
            if (line.state > WARN) continue;
            if (first == null) first = line;
            problems++;
        }
        // Only notes, none good: the phone couldn't be read, which is no all-clear.
        if (first == null && good == 0 && !lines.isEmpty()) return lines.get(0).detail;
        if (first == null) return japanese ? "この端末で Twitch の通知を止めているものはありません。" : "Nothing on this phone stops Twitch's notifications.";
        return japanese ? problems + " つが通知を止めています：" + first.title
                : problems + (problems == 1 ? " thing stops" : " things stop") + " notifications: " + first.title;
    }

    static Phone read(Context context, boolean pushFix) {
        Phone phone = new Phone();
        phone.pushFix = pushFix;
        phone.googleServices = installed(context.getPackageManager(), GOOGLE_SERVICES);
        phone.installation = installation(context.getNoBackupFilesDir(), context.getFilesDir());
        phone.token = token(context.getSharedPreferences(TOKENS, Context.MODE_PRIVATE).getAll());
        NotificationManager notifications = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        phone.allowed = notifications.areNotificationsEnabled();
        for (NotificationChannel channel : notifications.getNotificationChannels()) {
            CharSequence name = channel.getName();
            Kind kind = new Kind(channel.getId(), name == null ? channel.getId() : name.toString(), channel.getDescription(), channel.getImportance());
            if (kind.kind() == null) continue;
            phone.kinds.add(kind);
            if (LIVE.equals(kind.kind())) {
                phone.live = kind.importance;
                phone.liveId = kind.id;
            }
        }
        phone.quiet = notifications.getCurrentInterruptionFilter() > NotificationManager.INTERRUPTION_FILTER_ALL;
        PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        phone.optimized = !power.isIgnoringBatteryOptimizations(context.getPackageName());
        phone.restricted = sdk >= Build.VERSION_CODES.P && ((ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE)).isBackgroundRestricted();
        return phone;
    }

    /**
     * Twitch's kinds of notifications on this phone, each a line to its Android switch: green while on, grey while off;
     * one line saying so before Twitch made them (it does after it starts). Empty when the phone can't be read (the feature then stops for this start).
     */
    public static List<Line> kinds(Context context, boolean japanese) {
        try {
            return kinds(read(context, false), japanese);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return new ArrayList<>();
        }
    }

    static List<Line> kinds(Phone phone, boolean japanese) {
        List<Line> lines = new ArrayList<>();
        phone.kinds.sort((one, other) -> one.kind().compareTo(other.kind()));
        if (phone.kinds.isEmpty()) {
            lines.add(new Line(NOTE, japanese ? "まだありません" : "None yet", japanese ? "Twitch がまだ通知の種類を作っていません。Twitch を一度開いてから、もう一度見てください。"
                    : "Twitch hasn't set up its kinds of notifications yet. Open Twitch once, then look again.", NONE, null));
        }
        for (Kind kind : phone.kinds) {
            String note = RECOMMENDED.equals(kind.kind())
                    ? (japanese ? "フォローしていないチャンネルを Twitch が選んで知らせます。オフにしても、フォロー中のチャンネルからの通知は届きます。"
                        : "Channels you don't follow, picked by Twitch. Turned off, what comes from channels you follow still arrives.")
                    : MARKETING.equals(kind.kind())
                    ? (japanese ? "Twitch の宣伝と注目の紹介です。フォロー中のチャンネルからの通知ではありません。"
                        : "Twitch's promotions and featured picks, not news from a channel you follow.")
                    : null;
            String about = kind.about == null || kind.about.isEmpty() ? note : note == null ? kind.about : kind.about + "\n" + note;
            String state = kind.importance == NotificationManager.IMPORTANCE_NONE ? (japanese ? "オフ" : "Off") : (japanese ? "オン" : "On");
            lines.add(new Line(kind.importance == NotificationManager.IMPORTANCE_NONE ? NOTE : GOOD, kind.name,
                    about == null ? state : state + " · " + about, CHANNEL, kind.id));
        }
        return lines;
    }

    /** Whether [line] is a kind most viewers don't want and is on: from channels they don't follow, or a promotion. */
    public static boolean unwanted(Line line) {
        if (line.channel == null || line.state != GOOD) return false;
        String kind = new Kind(line.channel, "", null, 0).kind();
        return RECOMMENDED.equals(kind) || MARKETING.equals(kind);
    }

    static boolean installed(PackageManager packages, String name) {
        try {
            return packages.getApplicationInfo(name, 0).enabled;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        }
    }

    /** The best status Firebase Installations recorded in [folders] (REGISTERED over the rest), or -1 for none. */
    static int installation(File... folders) {
        int best = -1;
        for (File folder : folders) {
            File[] files = folder == null ? null : folder.listFiles();
            for (File file : files == null ? new File[0] : files) {
                String name = file.getName();
                if (!name.startsWith(INSTALLATION) || !name.endsWith(".json")) continue;
                int status = status(file);
                if (status == REGISTERED || best != REGISTERED && status > best) best = status;
            }
        }
        return best;
    }

    /** The Status in one record of Firebase Installations, or -1 when it can't be read. */
    static int status(File record) {
        if (record.length() > MOST_BYTES) return -1;
        try {
            return new JSONObject(new String(Files.readAllBytes(record.toPath()), StandardCharsets.UTF_8)).optInt("Status", -1);
        } catch (IOException | JSONException unreadable) {
            return -1;
        }
    }

    /** Whether Firebase Messaging keeps a token: a "…|T|…" entry with a value. */
    static boolean token(Map<String, ?> kept) {
        for (Map.Entry<String, ?> entry : kept.entrySet()) {
            if (entry.getKey() != null && entry.getKey().contains("|T|") && entry.getValue() != null && !String.valueOf(entry.getValue()).isEmpty()) return true;
        }
        return false;
    }

    /** What the settings say of [phone]: each step, in the order a notification takes them. */
    static List<Line> said(Phone phone, boolean japanese) {
        List<Line> lines = new ArrayList<>();
        String google = japanese ? "Google Play 開発者サービス" : "Google Play services";
        if (!phone.googleServices) {
            lines.add(new Line(BAD, google, japanese ? "この端末にはありません。Twitch の通知は Google を通って届くため、届きません。"
                    : "Not on this phone. Twitch's notifications come through Google, so none can arrive.", NONE, null));
        } else {
            lines.add(new Line(GOOD, google, japanese ? "入っています。" : "Installed.", NONE, null));
            lines.add(registration(phone, japanese));
        }
        lines.add(phone.allowed
                ? new Line(GOOD, japanese ? "通知の許可" : "Notification permission", japanese ? "Android が ViolaTV の通知を出します。" : "Android shows ViolaTV's notifications.", NONE, null)
                : new Line(BAD, japanese ? "通知の許可" : "Notification permission", japanese ? "Android が ViolaTV の通知を出しません。押して許可してください。"
                        : "Android doesn't show ViolaTV's notifications. Tap to allow them.", APP_NOTIFICATIONS, null));
        String live = japanese ? "Twitch の「ライブ配信中」" : "Twitch's “Live Now”";
        if (phone.live == NotificationManager.IMPORTANCE_NONE) {
            lines.add(new Line(BAD, live, japanese ? "オフです。フォロー中のチャンネルが配信を始めても知らされません。押してオンにしてください。"
                    : "Off: you aren't told when a channel you follow goes live. Tap to turn it on.", CHANNEL, phone.liveId));
        } else if (phone.live < 0) {
            lines.add(new Line(NOTE, live, japanese ? "Twitch がまだ通知の種類を作っていません。Twitch を一度開いてから、もう一度見てください。"
                    : "Twitch hasn't set up its kinds of notifications yet. Open Twitch once, then look again.", NONE, null));
        } else {
            lines.add(new Line(GOOD, live, japanese ? "オンです。" : "On.", CHANNEL, phone.liveId));
        }
        lines.add(battery(phone, japanese));
        if (phone.quiet) {
            lines.add(new Line(NOTE, japanese ? "おやすみモード" : "Do Not Disturb", japanese ? "オンです。通知は音なしで届くか、届きません。"
                    : "On: notifications come without a sound, or not at all.", NONE, null));
        }
        return lines;
    }

    /** Whether Google accepted the app: a token means it did; a refusal says why, by whether the push fix is in. */
    static Line registration(Phone phone, boolean japanese) {
        String title = japanese ? "Google への登録" : "Registered with Google";
        if (phone.token) {
            return new Line(GOOD, title, japanese ? "登録済みです。Google が Twitch の通知をこのアプリに届けられます。"
                    : "Done: Google can deliver Twitch's notifications to this app.", NONE, null);
        }
        if (phone.installation == REGISTER_ERROR) {
            // Without the push fix (left out when it doesn't fit this Twitch version) Google refuses every re-signed app.
            return new Line(BAD, title, phone.pushFix
                    ? (japanese ? "Google が断りました。アプリを再起動するともう一度試します。続くときは、押して報告してください。"
                        : "Google refused it. Restarting the app tries again; if it stays so, tap to report it.")
                    : (japanese ? "Google が断りました。このアプリは公式のアプリと署名が違い、それを直す「プッシュ通知」がこの版の Twitch で外れたためです。押して報告してください。"
                        : "Google refused this app: it is signed differently from the official app, and the fix for that (“Push notifications”) is left out on this Twitch version. Tap to report it."),
                    REPORT, null);
        }
        return new Line(WARN, title, japanese ? "まだです。アプリは起動して少しすると自分で登録します。続くときは、アプリを再起動してください。"
                : "Not yet. The app registers by itself shortly after it starts; if this stays, restart the app.", NONE, null);
    }

    /** Whether battery limits let the app get notifications in the background. */
    static Line battery(Phone phone, boolean japanese) {
        String title = japanese ? "電池" : "Battery";
        if (phone.restricted) {
            return new Line(BAD, title, japanese
                    ? "制限されています。Android が裏で ViolaTV を止めるので通知が届きません。押して電池の使い方を「制限なし」にし、それでも止まるときは端末の「バッテリー > バックグラウンドでの使用を制限（スリープ状態のアプリ）」に入っていないかも確かめてください。"
                    : "Restricted: Android stops ViolaTV in the background, so notifications don't arrive. Tap to set battery use to Unrestricted; if notifications still stop, also check Device care > Battery > Background usage limits (Sleeping apps).",
                    APP_DETAILS, null);
        }
        if (phone.optimized) {
            return new Line(NOTE, title, japanese
                    ? "最適化されています。端末が眠っているあいだ、通知が少し遅れることがあります。押すとその場で電池の「制限なし」を許可できます（それでも止まるときは、端末の「バッテリー > バックグラウンドでの使用を制限（スリープ状態のアプリ）」に入っていないかも確かめてください）。"
                    : "Optimized: while the phone sleeps, notifications may arrive a little late. Tap to allow unrestricted battery use in one step (if notifications still stop, also check Device care > Battery > Background usage limits (Sleeping apps)).",
                    UNRESTRICT_BATTERY, null);
        }
        return new Line(GOOD, title, japanese ? "制限なしです。" : "Unrestricted.", APP_DETAILS, null);
    }

    /** Opens the Android setting [line] points to; false when it points to none here (nothing, or a report). */
    public static boolean open(Context context, Line line) {
        try {
            Intent page = page(context.getPackageName(), line);
            if (page == null) return false;
            try {
                context.startActivity(page);
            } catch (android.content.ActivityNotFoundException | SecurityException missing) {
                if (line.fix == APP_DETAILS) throw missing;
                // A phone without that page (or blocking a 1-tap prompt) still has the app's info page, which leads to the rest.
                context.startActivity(page(context.getPackageName(), new Line(line.state, line.title, line.detail, APP_DETAILS, null)));
            }
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** The Android page of [line]'s fix for the app [app], or null for none. */
    static Intent page(String app, Line line) {
        // One call per extra: each Intent call stands alone, so a test's stub Intent (whose calls return null) builds it too.
        Intent page;
        switch (line.fix) {
            case APP_NOTIFICATIONS:
                page = new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                break;
            case CHANNEL:
                page = new Intent(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS);
                page.putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, line.channel);
                break;
            case APP_DETAILS:
                return new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", app, null));
            case UNRESTRICT_BATTERY:
                return new Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.fromParts("package", app, null));
            default:
                return null;
        }
        page.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, app);
        return page;
    }
}
