package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.BuildConfig;
import app.morphe.extension.shared.Utils;

/**
 * Update check (0.1.6): whether this project has released a newer version. It reads the latest release of
 * the bundle's GitHub repository (its version, date and notes) from GitHub's API. The request names the patches
 * version (User-Agent) and nothing about the car or the account; GitHub sees its network address as for any web
 * page. While "Check once a day" is on (the default), the main process checks about a minute after a start and then
 * once a day, when there is a network and safe mode is off; the dialog's "Check now" checks at any time. A newer
 * release posts one silent notification per version. From 0.1.8 each check also asks the report server which APK it
 * offers (GET /v1/apk: version, direct link, size; the owner sets it in the server's viewer). When that APK is newer
 * than this build, the dialog has "Download and install": ApkInstaller downloads it, checks that it is this app signed
 * with the key in Gradle property apkUpdateSigner, and Android installs it over this app after the user confirms.
 * A "-dev" APK is offered to test builds only. The server is not asked for the APK by a build without a server or
 * signer, or by an app signed with another key (Android would refuse the APK); the dialog then says to patch with Morphe Desktop, as the project page shows (its QR code). From
 * 0.2.2 each check (also "Check now") asks the report server which MicroG-RE versions break Maps
 * (GET /v1/microg, MicroGNotice) on every build with a server, and while "Check once a day" is on also between update
 * checks every 6 h or as soon as MicroG-RE's version changed. The state is a small JSON
 * file that the main process and the report screen's process both read and write, replaced atomically under a file
 * lock.
 */
@SuppressWarnings("unused")
public final class UpdateCheck {
    static final String TAG = "MorpheUpdate";
    /** The report screen shows the dialog when it is opened with this action (the notification). */
    static final String ACTION_SHOW = "app.morphe.extension.mapsautomotive.SHOW_UPDATE";
    /** The README's title on the project page, where the install steps start. */
    static final String PAGE_ANCHOR = "#google-maps-automotive-for-microg-re-on-byd-cars";
    /** A redirect is followed (once) only while it stays on GitHub's API. */
    static final String API_PREFIX = "https://api.github.com/";
    private static final String DIR = "morphe_update", STATE = "state.json", LOCK = "lock";
    /** The first automatic look about a minute after a start, then every 30 min, or 5 min while a due check waits for a network. */
    private static final long FIRST_DELAY_MS = 60_000, TICK_MS = 30 * 60_000L, NETWORK_WAIT_MS = 5 * 60_000L;
    /**
     * A check is due 20 h after GitHub's last answer (so a daily drive at the same hour checks), 1 h after a failure,
     * 20 h after a redirect off GitHub's API; "no internet" from the dialog does not delay it.
     */
    static final long DUE_MS = 20 * 60 * 60_000L, RETRY_MS = 60 * 60_000L;
    /** The row adds when GitHub last answered once that answer is this old. */
    static final long STALE_MS = 2 * 24 * 60 * 60_000L;
    /** Automatic looks that wait for Android to confirm the internet before checking anyway. */
    static final int MAX_VALIDATION_WAITS = 3;
    private static final int CONNECT_TIMEOUT_MS = 10_000, READ_TIMEOUT_MS = 15_000;
    static final int MAX_RESPONSE_BYTES = 512 * 1024, MAX_STATE_BYTES = 64 * 1024, MAX_NOTES = 1200;
    private static final String CHANNEL = "morphe_updates";
    private static final int NOTIFICATION_ID = 0x4D44;
    /** Why a check failed, as stored ("http <code>" for another answer). */
    static final String NETWORK = "network", NO_NETWORK = "no_network", RATE_LIMITED = "rate_limited", RESPONSE = "response",
            NO_PROJECT = "no_project", MOVED = "moved";
    private static final Pattern VERSION = Pattern.compile("[vV]?(\\d{1,5})\\.(\\d{1,5})\\.(\\d{1,5})(?:-dev\\.(\\d{1,5}))?");
    private static final Pattern PROJECT = Pattern.compile("https://github\\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)");
    /** Threads of this process; the file lock covers the other process. */
    private static final Object fileLock = new Object();
    private static final AtomicBoolean checking = new AtomicBoolean();
    /** Automatic looks in a row that waited for Android to confirm the internet (the ticks run one after another). */
    private static volatile int validationWaits;
    /** The checkbox's last value: each write stores this one, so writes landing out of order still end on it. */
    private static volatile boolean wantedAuto;
    /** The row's subtitle as this process last built or set it, so a later change finds it even after it went stale. */
    private static volatile String rowShown;
    /**
     * Main thread: the dialog on screen, and when a tap started opening one, so a second tap opens no second
     * dialog (as in SendToCarStatus).
     */
    private static WeakReference<M3.Dialog> openDialog;
    private static WeakReference<Activity> openHost;
    private static long openingSince;
    private static final long OPENING_MS = 10_000;
    /**
     * How long "Check now" waits for a running daily check (GitHub with one redirect, /v1/apk and /v1/microg, up to
     * 25 s each) before it shows what is stored.
     */
    private static final long BUSY_WAIT_MS = 100_000;

    private UpdateCheck() {
    }

    /** What the file holds. Plain fields and plain Java, so the texts can be checked off the device. */
    static final class State {
        /** "Check once a day". */
        boolean auto = true;
        /** GitHub's last answer (a release, unchanged, or none published), wall clock; 0: none yet. */
        long checkedAt;
        /** The last failed check, wall clock, and why; 0 and null once GitHub answers again. */
        long failedAt;
        String failure;
        /** The latest release: its tag, its version (the tag without "v"), when it was published and its notes. */
        String tag, latest, publishedAt, notes;
        /** GitHub answered that no release is published. */
        boolean noRelease;
        /** GitHub's ETag of the last answer: asked with it, GitHub answers 304 without a body while nothing changed. */
        String etag;
        /** The newest version a notification was posted for or the dialog showed as newer. */
        String notified;
        /** The APK the report server last offered: its patches version, direct link and size (null, 0: none). */
        String apkVersion, apkUrl;
        long apkSize;
        /**
         * The report server's MicroG-RE notice (MicroGNotice, GET /v1/microg): the bad versions (to: null up to now),
         * the version to use, a link, the notes and when the owner set it; all null: none.
         */
        String microgFrom, microgTo, microgUse, microgUrl, microgNoteTh, microgNoteEn, microgSetAt;
        /** The server's last answer about it and the last failure (wall clock, 0: none) and why. */
        long microgCheckedAt, microgFailedAt;
        String microgFailure;
        /** MicroG-RE's version at the last answer ("" when not installed or another build). */
        String microgAskedFor;
        /** The notice last shown (MicroGNotice.shownKey). */
        String microgShown;

        JSONObject toJson() throws JSONException {
            return new JSONObject().put("auto", auto).put("checked_at", checkedAt).put("failed_at", failedAt)
                    .putOpt("failure", failure).putOpt("tag", tag).putOpt("latest", latest)
                    .putOpt("published_at", publishedAt).putOpt("notes", notes)
                    .put("no_release", noRelease).putOpt("etag", etag).putOpt("notified", notified)
                    .putOpt("apk_version", apkVersion).putOpt("apk_url", apkUrl).put("apk_size", apkSize)
                    .putOpt("microg_from", microgFrom).putOpt("microg_to", microgTo).putOpt("microg_use", microgUse)
                    .putOpt("microg_url", microgUrl).putOpt("microg_note_th", microgNoteTh).putOpt("microg_note_en", microgNoteEn)
                    .putOpt("microg_set_at", microgSetAt).put("microg_checked_at", microgCheckedAt)
                    .put("microg_failed_at", microgFailedAt).putOpt("microg_failure", microgFailure)
                    .putOpt("microg_asked_for", microgAskedFor).putOpt("microg_shown", microgShown);
        }

        /**
         * The stored state. A file that cannot be read starts again with the daily check off: it may hold the user's
         * "off", and a network call stays off when that is not known.
         */
        static State parse(String text) {
            State state = new State();
            if (text == null || text.trim().isEmpty()) return unreadable();
            try {
                JSONObject json = new JSONObject(text);
                state.auto = json.optBoolean("auto", true);
                state.checkedAt = json.optLong("checked_at", 0);
                state.failedAt = json.optLong("failed_at", 0);
                state.failure = text(json, "failure");
                state.tag = text(json, "tag");
                state.latest = text(json, "latest");
                state.publishedAt = text(json, "published_at");
                state.notes = text(json, "notes");
                state.noRelease = json.optBoolean("no_release", false);
                state.etag = text(json, "etag");
                state.notified = text(json, "notified");
                state.apkVersion = text(json, "apk_version");
                state.apkUrl = text(json, "apk_url");
                state.apkSize = json.optLong("apk_size", 0);
                state.microgFrom = text(json, "microg_from");
                state.microgTo = text(json, "microg_to");
                state.microgUse = text(json, "microg_use");
                state.microgUrl = text(json, "microg_url");
                state.microgNoteTh = text(json, "microg_note_th");
                state.microgNoteEn = text(json, "microg_note_en");
                state.microgSetAt = text(json, "microg_set_at");
                state.microgCheckedAt = json.optLong("microg_checked_at", 0);
                state.microgFailedAt = json.optLong("microg_failed_at", 0);
                state.microgFailure = text(json, "microg_failure");
                state.microgAskedFor = text(json, "microg_asked_for");
                state.microgShown = text(json, "microg_shown");
            } catch (JSONException | RuntimeException error) {
                return unreadable();
            }
            return state;
        }

        static State unreadable() {
            State state = new State();
            state.auto = false;
            return state;
        }
    }

    /** GitHub's answer: the HTTP status (0: none, [failure] says why), the body of a 200, the ETag and a redirect's address. */
    static final class Response {
        int status;
        String body, etag, location, failure, detail;
    }

    // Plain Java from here to the file and network code, so it can be checked off the device.

    /** A string value; null when missing, JSON null or not a string (Android's optString gives "null" for JSON null). */
    static String text(JSONObject json, String key) {
        if (!json.has(key) || json.isNull(key)) return null;
        Object value = json.opt(key);
        return value instanceof String ? (String) value : null;
    }

    /** {major, minor, patch, dev}, dev Integer.MAX_VALUE for a release (after its development versions); null when not a version. */
    static int[] version(String text) {
        if (text == null) return null;
        Matcher matcher = VERSION.matcher(text.trim());
        if (!matcher.matches()) return null;
        try {
            return new int[]{Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)), matcher.group(4) == null ? Integer.MAX_VALUE : Integer.parseInt(matcher.group(4))};
        } catch (NumberFormatException error) {
            return null;
        }
    }

    /** Negative, 0 or positive as [a] is older than, the same as or newer than [b]; null when either is not a version. */
    static Integer compare(String a, String b) {
        int[] left = version(a), right = version(b);
        if (left == null || right == null) return null;
        for (int i = 0; i < 4; i++) if (left[i] != right[i]) return Integer.compare(left[i], right[i]);
        return 0;
    }

    /** Whether [latest] is past the version already notified or seen (any version when none was). */
    static boolean newerThanNotified(String latest, String notified) {
        if (latest == null) return false;
        if (notified == null) return true;
        Integer order = compare(latest, notified);
        return order == null ? !latest.equals(notified) : order > 0;
    }

    /** Whether a check that stored [s] posts a notification: a release newer than this build and than any notified. */
    static boolean shouldNotify(State s, String installed) {
        Integer order = s.latest == null ? null : compare(s.latest, installed);
        return order != null && order > 0 && newerThanNotified(s.latest, s.notified);
    }

    /** No network at all, or Android keeps this app off it. */
    static boolean offline(String networkType) {
        return "none".equals(networkType) || "blocked".equals(networkType);
    }

    /**
     * Whether a due automatic check waits for the next look: without a network, or while Android has not confirmed the
     * internet for the first MAX_VALIDATION_WAITS looks; an unreadable network state does not wait.
     */
    static boolean dailyWaits(boolean known, String networkType, boolean validated, int waits) {
        if (!known) return false;
        if (offline(networkType)) return true;
        return !validated && waits < MAX_VALIDATION_WAITS;
    }

    /** GitHub's API address of the latest release, from the bundle's project page; null for any other address. */
    static String apiUrl(String projectUrl) {
        if (projectUrl == null) return null;
        Matcher matcher = PROJECT.matcher(projectUrl.trim());
        if (!matcher.matches() || matcher.group(2).endsWith(".git")) return null;
        return API_PREFIX + "repos/" + matcher.group(1) + "/" + matcher.group(2) + "/releases/latest";
    }

    /** The APK the report server offers (GET /v1/apk): its patches version, direct link and size. Plain Java. */
    static final class Offer {
        final String version, url;
        final long size;

        Offer(String version, String url, long size) {
            this.version = version;
            this.url = url;
            this.size = size;
        }
    }

    /** The report server's answer to GET /v1/apk: the HTTP status (0: none, [failure] says why) and a 200's body. */
    static final class OfferResponse {
        int status;
        String body, failure;
    }

    /**
     * Whether this build asks the report server for an APK: a server and a signing key set when the bundle was built,
     * and this app not signed with another key (Android would refuse the APK; an unreadable signer still asks, and
     * Android decides).
     */
    static boolean asksServer(String serverUrl, String signer, Boolean sameSigner) {
        return serverUrl != null && !serverUrl.isEmpty() && signer != null && !signer.isEmpty()
                && !Boolean.FALSE.equals(sameSigner);
    }

    /**
     * The stored APK when this build can install it: the server is asked, and the APK is newer than [installed];
     * a test version ("-dev.") only for a test build.
     */
    static Offer installable(State s, String installed, boolean asks) {
        if (!asks || s.apkVersion == null || s.apkUrl == null || s.apkSize <= 0) return null;
        Integer order = compare(s.apkVersion, installed);
        if (order == null || order <= 0) return null;
        if (s.apkVersion.contains("-dev.") && (installed == null || !installed.contains("-dev."))) return null;
        return new Offer(s.apkVersion, s.apkUrl, s.apkSize);
    }

    /** Whether [offer] is [latest] or newer, so it is the update that the verdict names. */
    static boolean covers(Offer offer, String latest) {
        if (offer == null) return false;
        Integer order = compare(offer.version, latest);
        return order != null && order >= 0;
    }

    /** Applies the server's answer to [state]: 200 the APK, 204 none, anything else keeps what is stored. For the log. */
    static String applyOffer(State state, OfferResponse response) {
        if (response.status == 204) {
            state.apkVersion = state.apkUrl = null;
            state.apkSize = 0;
            return "no APK offered";
        }
        if (response.status == 200) {
            try {
                JSONObject json = new JSONObject(response.body == null ? "" : response.body);
                String version = text(json, "version"), url = text(json, "url");
                long size = json.optLong("size", 0);
                if (version(version) == null || url == null || !url.startsWith("https://") || size <= 0 || size > ApkInstaller.MAX_BYTES) {
                    throw new JSONException("not an offer");
                }
                state.apkVersion = version;
                state.apkUrl = url;
                state.apkSize = size;
                return "APK " + version + " offered (" + ApkInstaller.megabytes(size) + ")";
            } catch (JSONException | RuntimeException error) {
                return "APK offer unreadable";
            }
        }
        return "APK offer not read (" + (response.status > 0 ? "HTTP " + response.status : response.failure) + ")";
    }

    /** Whether this app's one signing certificate is the APK's (apkUpdateSigner); null when unreadable or none set. */
    static Boolean sameSigner(Context context) {
        String expected = BuildConfig.MAPS_CAR_APK_SIGNER;
        return expected == null || expected.isEmpty() ? null : sameSigner(context, expected);
    }

    static boolean asksServer(Boolean sameSigner) {
        return asksServer(ReportPatch.URL, BuildConfig.MAPS_CAR_APK_SIGNER, sameSigner);
    }

    /** Whether this app's one signing certificate has the SHA-256 [expected] (hex); null when it cannot be read. */
    private static Boolean sameSigner(Context context, String expected) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(),
                    PackageManager.GET_SIGNING_CERTIFICATES);
            SigningInfo signing = info.signingInfo;
            Signature[] signers = signing == null ? null : signing.getApkContentsSigners();
            if (signers == null || signers.length != 1) return null;
            return expected.equalsIgnoreCase(hex(MessageDigest.getInstance("SHA-256").digest(signers[0].toByteArray())));
        } catch (Exception error) {
            ReportLog.w(TAG, "own signing certificate unreadable", error);
            return null;
        }
    }

    static String hex(byte[] bytes) {
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) hex.append(Character.forDigit((b >> 4) & 0xf, 16)).append(Character.forDigit(b & 0xf, 16));
        return hex.toString();
    }

    /** The project page without "https://", as the dialog shows it. */
    static String shortPage(String projectUrl) {
        return projectUrl == null ? "" : projectUrl.replaceFirst("^https://", "");
    }

    /**
     * Whether an automatic check is due: never answered, GitHub's last answer 20 h ago or in the future (the clock
     * moved back), and no failure in the hour before (20 h after a redirect off GitHub's API; "no internet" from the
     * dialog does not count).
     */
    static boolean due(State state, long now) {
        if (state.failedAt > 0 && now >= state.failedAt && !NO_NETWORK.equals(state.failure)
                && now - state.failedAt < (MOVED.equals(state.failure) ? DUE_MS : RETRY_MS)) {
            return false;
        }
        return state.checkedAt <= 0 || state.checkedAt > now || now - state.checkedAt >= DUE_MS;
    }

    /** Applies GitHub's answer to [state] at [now]; returns what happened, for the log. */
    static String apply(State state, Response response, long now) {
        if (response.status == 200) {
            try {
                JSONObject release = new JSONObject(response.body == null ? "" : response.body);
                String tag = text(release, "tag_name");
                if (tag == null || tag.trim().isEmpty()) throw new JSONException("no tag_name");
                state.tag = tag.trim();
                state.latest = state.tag.startsWith("v") || state.tag.startsWith("V") ? state.tag.substring(1) : state.tag;
                state.publishedAt = text(release, "published_at");
                state.notes = cleanNotes(text(release, "body"));
                state.noRelease = false;
                state.etag = response.etag;
                answered(state, now);
                return "latest release " + state.tag + detail(response);
            } catch (JSONException | RuntimeException error) {
                state.failedAt = now;
                state.failure = RESPONSE;
                return "unreadable answer";
            }
        }
        if (response.status == 304) {
            if (state.latest == null && !state.noRelease) {
                // Nothing to keep: ask again without the ETag.
                state.etag = null;
                state.failedAt = now;
                state.failure = RESPONSE;
                return "unchanged, but nothing stored";
            }
            answered(state, now);
            return "unchanged" + (state.tag == null ? "" : " (" + state.tag + ")") + detail(response);
        }
        if (response.status == 404) {
            state.noRelease = true;
            state.tag = state.latest = state.publishedAt = state.notes = null;
            state.etag = response.etag;
            answered(state, now);
            return "no release published" + detail(response);
        }
        state.failedAt = now;
        if (response.status <= 0) state.failure = response.failure == null ? NETWORK : response.failure;
        else if (response.status == 403 || response.status == 429) state.failure = RATE_LIMITED;
        else if (response.status >= 300 && response.status < 400) state.failure = MOVED;
        else state.failure = "http " + response.status;
        return "failed, " + state.failure + (response.status > 0 ? " (" + response.status + ")" : "") + detail(response);
    }

    /** " (redirected)", " (UnknownHostException)" and the like, for the log; also on an answer, so a renamed project shows. */
    private static String detail(Response response) {
        return response.detail == null ? "" : " (" + response.detail + ")";
    }

    private static void answered(State state, long now) {
        state.checkedAt = now;
        state.failedAt = 0;
        state.failure = null;
    }

    /** A release's Markdown notes as plain text, at most MAX_NOTES characters; null when empty. */
    static String cleanNotes(String body) {
        if (body == null) return null;
        String text = body.replace("\r\n", "\n").replace('\r', '\n');
        text = text.replaceAll("(?s)<!--.*?-->", "");
        text = text.replaceAll("!\\[[^\\]]*]\\([^)]*\\)", "");
        text = text.replaceAll("\\[([^\\]]+)]\\([^)]*\\)", "$1");
        // [ \t], not \s: a blank line before a heading or an item stays. A heading needs a space ("#123" stays).
        text = text.replaceAll("(?m)^#{1,6}(?:[ \\t]+|$)", "");
        text = text.replaceAll("(?m)^[ \\t]*[-*+][ \\t]+", "• ");
        text = text.replace("**", "").replace("__", "").replace("`", "");
        text = text.replaceAll("[ \\t]+\\n", "\n").replaceAll("\\n{3,}", "\n\n").trim();
        if (text.length() > MAX_NOTES) {
            int cut = text.lastIndexOf('\n', MAX_NOTES);
            if (cut < MAX_NOTES / 2) cut = MAX_NOTES;
            if (Character.isHighSurrogate(text.charAt(cut - 1))) cut--;
            text = text.substring(0, cut).trim() + "\n…";
        }
        return text.isEmpty() ? null : text;
    }

    /** "6 Nov" this year, else "6 Nov 2025" (Gregorian years, Thai month names on a Thai system), in [zone]. */
    static String day(long millis, long nowMs, TimeZone zone, AppLanguage.Language language) {
        Locale locale = language.isThai() ? new Locale("th", "TH")
                : language.isSpanish() ? new Locale("es", "ES") : Locale.UK;
        SimpleDateFormat year = new SimpleDateFormat("yyyy", Locale.ROOT);
        year.setCalendar(new GregorianCalendar(zone, Locale.ROOT));
        boolean thisYear = year.format(new Date(millis)).equals(year.format(new Date(nowMs)));
        SimpleDateFormat out = new SimpleDateFormat(thisYear ? "d MMM" : "d MMM yyyy", locale);
        out.setCalendar(new GregorianCalendar(zone, locale));
        return out.format(new Date(millis));
    }

    /** A release's date from GitHub's ISO time as [day] shows it; null when unreadable. */
    static String releaseDate(String iso, long nowMs, TimeZone zone, AppLanguage.Language language) {
        if (iso == null) return null;
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
            in.setTimeZone(TimeZone.getTimeZone("UTC"));
            in.setLenient(false);
            return day(in.parse(iso).getTime(), nowMs, zone, language);
        } catch (ParseException | RuntimeException error) {
            return null;
        }
    }

    /**
     * The Settings row's and the report screen's status; when GitHub's last answer is over 2 days old (checks failing,
     * waiting for a network, switched off, or the car not used), its date.
     */
    static String rowStatus(State s, String installed, AppLanguage.Language language, long nowMs, TimeZone zone) {
        String status = baseStatus(s, installed, language);
        if (s.checkedAt > 0 && nowMs - s.checkedAt > STALE_MS) {
            status += language.choose(" · last checked ", " · ตรวจได้ล่าสุด ", " · última comprobación ")
                    + day(s.checkedAt, nowMs, zone, language);
        }
        return status;
    }

    private static String baseStatus(State s, String installed, AppLanguage.Language language) {
        Integer order = s.latest == null ? null : compare(s.latest, installed);
        if (order != null && order > 0) return language.choose(s.latest + " is available", "มีเวอร์ชันใหม่ " + s.latest,
                "La versión " + s.latest + " está disponible");
        if (order != null && order == 0) return language.choose("Up to date", "ล่าสุดแล้ว", "Al día");
        if (order != null) return language.choose("Newer than the latest release (" + s.latest + ")",
                "ใหม่กว่าเวอร์ชันที่ปล่อยล่าสุด (" + s.latest + ")", "Más nueva que la última versión (" + s.latest + ")");
        if (s.latest != null) return language.choose("Latest on GitHub: ", "ล่าสุดบน GitHub: ", "Última en GitHub: ") + s.latest;
        if (s.noRelease) return language.choose("No release yet", "ยังไม่มีเวอร์ชันที่ปล่อย", "Aún sin versión publicada");
        if (s.failedAt > 0) return language.choose("Check failed · tap for details", "ตรวจไม่สำเร็จ · แตะเพื่อดู",
                "Comprobación fallida · toca para ver");
        return s.auto ? language.choose("Checks once a day · tap for details", "ตรวจวันละครั้ง · แตะเพื่อดู",
                "Comprueba una vez al día · toca para ver")
                : language.choose("Automatic check off · tap for details", "ตรวจอัตโนมัติปิดอยู่ · แตะเพื่อดู",
                "Comprobación automática desactivada · toca para ver");
    }

    /**
     * The dialog's text, one group per entry (an empty line between groups): the verdict with the versions (and, for
     * a newer release, what to do), that release's notes, then the last check or failure, which joins the verdict's
     * group when there are no notes to keep apart.
     */
    static List<String> lines(State s, String installed, AppLanguage.Language language, long nowMs, TimeZone zone) {
        return lines(s, installed, language, nowMs, zone, false);
    }

    /**
     * As above; [asks]: whether this build asks the report server for an APK (asksServer). A newer release then says
     * to tap "Download and install", or that its APK is not ready yet; otherwise to patch with Morphe Desktop, as in
     * 0.1.7. An installable APK that the verdict does not name (a test build, or one GitHub has not released) gets
     * its own line.
     */
    static List<String> lines(State s, String installed, AppLanguage.Language language, long nowMs, TimeZone zone, boolean asks) {
        List<String> lines = new ArrayList<>();
        String have = installed == null ? "?" : installed;
        Offer offer = installable(s, installed, asks);
        boolean named = false;
        if (s.latest != null) {
            String date = releaseDate(s.publishedAt, nowMs, zone, language);
            String released = date == null ? "" : language.choose(" (released " + date + ")", " (ปล่อยเมื่อ " + date + ")",
                    " (publicada el " + date + ")");
            Integer order = compare(s.latest, installed);
            if (order != null && order > 0) {
                named = covers(offer, s.latest);
                lines.add(language.choose(s.latest + " is available · installed " + have,
                        "มีเวอร์ชันใหม่ " + s.latest + " · ติดตั้งอยู่ " + have,
                        "La versión " + s.latest + " está disponible · instalada " + have)
                        + released + "\n" + howToUpdate(s.latest, offer, asks, language));
                if (s.notes != null) lines.add(language.choose("What's new\n", "มีอะไรใหม่\n", "Novedades\n") + s.notes);
            } else if (order != null && order < 0) {
                // Newer than the release GitHub last answered with: a test build by its name, else a release this
                // check has not seen yet.
                boolean test = have.contains("-dev.");
                lines.add(test ? language.choose("Test build " + have + " · latest release " + s.latest,
                                "เวอร์ชันทดสอบ " + have + " · ล่าสุดที่ปล่อย " + s.latest,
                                "Compilación de prueba " + have + " · última versión " + s.latest)
                        : language.choose("Installed " + have + " · newer than the latest release (" + s.latest + ")",
                        "ติดตั้งอยู่ " + have + " · ใหม่กว่าที่ปล่อยล่าสุด (" + s.latest + ")",
                        "Instalada " + have + " · más nueva que la última versión (" + s.latest + ")"));
            } else if (order != null) {
                lines.add(language.choose("Up to date · " + have, "ล่าสุดแล้ว · " + have, "Al día · " + have));
            } else {
                // A tag that is not a version, or an installed version that cannot be read: both as they are.
                lines.add(language.choose("Installed " + have + " · latest on GitHub ",
                                "ติดตั้งอยู่ " + have + " · ล่าสุดบน GitHub ", "Instalada " + have + " · última en GitHub ") + s.latest + released);
            }
        } else if (s.noRelease) {
            lines.add(language.choose("No release on GitHub yet · installed " + have,
                    "ยังไม่มีเวอร์ชันที่ปล่อยบน GitHub · ติดตั้งอยู่ " + have,
                    "Aún no hay versión en GitHub · instalada " + have));
        } else {
            lines.add(language.choose("Not checked yet · installed " + have, "ยังไม่ได้ตรวจ · ติดตั้งอยู่ " + have,
                    "Aún sin comprobar · instalada " + have));
        }
        if (offer != null && !named) {
            lines.set(0, lines.get(0) + "\n" + language.choose(
                    offer.version + " is ready to install. Tap Download and install below; the app keeps its data.",
                    "พร้อมติดตั้ง " + offer.version + " แตะ \"โหลดและติดตั้ง\" ด้านล่าง ข้อมูลในแอปจะยังอยู่",
                    offer.version + " lista para instalar. Toca Descargar e instalar abajo; la app conserva sus datos."));
        }
        StringBuilder checks = new StringBuilder();
        if (s.checkedAt > 0) {
            checks.append(language.choose("Last checked: ", "ตรวจล่าสุด: ", "Última comprobación: "))
                    .append(SendToCarStatus.clock(s.checkedAt, nowMs, zone, language));
        }
        if (s.failedAt > 0) {
            if (checks.length() > 0) checks.append('\n');
            checks.append(language.choose("The last check failed (", "ตรวจครั้งล่าสุดไม่สำเร็จ (", "La última comprobación falló ("))
                    .append(SendToCarStatus.clock(s.failedAt, nowMs, zone, language))
                    .append("): ").append(failureText(s.failure, language));
        }
        if (checks.length() > 0) {
            // Its own group only under the notes; else right under the verdict.
            if (lines.size() > 1) lines.add(checks.toString());
            else lines.set(0, lines.get(0) + "\n" + checks);
        }
        return lines;
    }

    /**
     * What to do for the newer release [latest]: tap "Download and install" when [offer] is that version (or newer);
     * when the server is asked but has no such APK yet, wait or patch; else patch with Morphe Desktop (0.1.7's text).
     */
    static String howToUpdate(String latest, Offer offer, boolean asks, AppLanguage.Language language) {
        if (covers(offer, latest)) {
            return language.choose("To update: tap Download and install below. The app keeps its data.",
                    "อัปเดต: แตะ \"โหลดและติดตั้ง\" ด้านล่าง ข้อมูลในแอปจะยังอยู่",
                    "Para actualizar: toca Descargar e instalar abajo. La app conserva sus datos.");
        }
        if (asks) {
            return language.choose("The APK for " + latest + " is not ready yet. Check again later, or patch it with Morphe Desktop and install it over this one.",
                    "APK ของ " + latest + " ยังไม่พร้อม ลองตรวจใหม่ภายหลัง หรือ patch เองด้วย Morphe Desktop แล้วติดตั้งทับ",
                    "El APK de " + latest + " aún no está listo. Comprueba más tarde o parchéalo con Morphe Desktop e instálalo sobre este.");
        }
        return language.choose("To update: patch again with Morphe Desktop on a computer and install it over this one."
                        + " With the same keystore the app keeps its data.",
                "อัปเดต: patch ใหม่ด้วย Morphe Desktop บนคอม แล้วติดตั้งทับ ใช้ keystore เดิม ข้อมูลในแอปจะยังอยู่",
                "Para actualizar: vuelve a parchear con Morphe Desktop en un ordenador e instálalo sobre este."
                        + " Con el mismo keystore la app conserva sus datos.");
    }

    static String failureText(String failure, AppLanguage.Language language) {
        if (failure == null) return language.choose("unknown", "ไม่ทราบสาเหตุ", "desconocido");
        switch (failure) {
            case NETWORK: return language.choose("could not reach GitHub", "ต่อ GitHub ไม่ได้", "no se pudo conectar con GitHub");
            case NO_NETWORK: return language.choose("no network", "ไม่มีเครือข่าย", "sin red");
            case RATE_LIMITED: return language.choose("GitHub asked to wait, try again later", "GitHub ให้รอสักพัก ลองใหม่ภายหลัง",
                    "GitHub pidió esperar; inténtalo más tarde");
            case RESPONSE: return language.choose("GitHub's answer was unreadable", "อ่านคำตอบของ GitHub ไม่ได้",
                    "la respuesta de GitHub no se pudo leer");
            case NO_PROJECT: return language.choose("this build has no project link", "build นี้ไม่มีลิงก์โปรเจกต์",
                    "esta compilación no tiene enlace al proyecto");
            case MOVED: return language.choose("GitHub sent it elsewhere (the project may have moved)",
                    "GitHub ส่งต่อไปที่อื่น (โปรเจกต์อาจย้ายที่)",
                    "GitHub redirigió a otro sitio (el proyecto puede haberse mudado)");
            default:
                return failure.startsWith("http ") ? language.choose("GitHub answered ", "GitHub ตอบ ", "GitHub respondió ")
                        + failure.substring(5) : failure;
        }
    }

    /** The dialog's text: the lines, then where the QR code leads. */
    static String message(State s, String installed, AppLanguage.Language language, long nowMs, TimeZone zone, String projectUrl) {
        return message(s, installed, language, nowMs, zone, projectUrl, false);
    }

    /** As above, [asks] as for lines. The QR code always leads to the project page; the APK link is never shown. */
    static String message(State s, String installed, AppLanguage.Language language, long nowMs, TimeZone zone, String projectUrl, boolean asks) {
        StringBuilder text = new StringBuilder();
        for (String line : lines(s, installed, language, nowMs, zone, asks)) {
            if (text.length() > 0) text.append("\n\n");
            text.append(line);
        }
        text.append("\n\n").append(language.choose("Scan the QR code for the project page (install steps)",
                "สแกน QR เพื่อเปิดหน้าโปรเจกต์ (ขั้นตอนติดตั้ง)",
                "Escanea el código QR para abrir la página del proyecto (pasos de instalación)"));
        text.append('\n').append(shortPage(projectUrl));
        return text.toString();
    }

    // The file, shared by the main process and the report screen's process.

    private static File dir(Context context) {
        return new File(context.getFilesDir(), DIR);
    }

    static State read(Context context) {
        try {
            return read(dir(context));
        } catch (IOException | RuntimeException error) {
            ReportLog.w(TAG, "update state unreadable", error);
            return State.unreadable();
        }
    }

    /** The state in [dir]: the defaults when there is none. A replaced file is always whole, so no lock is needed. */
    static State read(File dir) throws IOException {
        File file = new File(dir, STATE);
        return file.exists() ? State.parse(readText(file)) : new State();
    }

    interface Change {
        void apply(State state);
    }

    static State update(Context context, Change change) {
        try {
            return update(dir(context), change);
        } catch (IOException | JSONException | RuntimeException error) {
            ReportLog.w(TAG, "update state not written", error);
            return null;
        }
    }

    /** Reads, changes and replaces the state under the lock (this process's threads, then the other process). */
    static State update(File dir, Change change) throws IOException, JSONException {
        synchronized (fileLock) {
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("no folder " + dir);
            try (RandomAccessFile lockFile = new RandomAccessFile(new File(dir, LOCK), "rw");
                 FileLock ignored = lockFile.getChannel().lock()) {
                State state = read(dir);
                change.apply(state);
                File file = new File(dir, STATE), temp = new File(dir, STATE + ".tmp");
                try (FileOutputStream out = new FileOutputStream(temp)) {
                    out.write(state.toJson().toString().getBytes(StandardCharsets.UTF_8));
                    out.getFD().sync();
                }
                // One rename that replaces the old file, so a reader sees the old file or the new one, never part.
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                return state;
            }
        }
    }

    /** The file's text; null when it is larger than MAX_STATE_BYTES. */
    private static String readText(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            byte[] bytes = readAll(in, MAX_STATE_BYTES);
            return bytes == null ? null : new String(bytes, StandardCharsets.UTF_8);
        }
    }

    /** At most [max] bytes; null when there are more. */
    static byte[] readAll(InputStream in, int max) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) > 0) {
            if (out.size() + read > max) return null;
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    // The request.

    /** GET [url] with GitHub's headers and, when given, the ETag; one redirect on GitHub's API is followed. Never throws. */
    static Response fetch(String url, String etag, String userAgent) {
        return fetch(url, etag, userAgent, API_PREFIX);
    }

    /** As above, following one redirect whose address starts with [redirectPrefix]. */
    static Response fetch(String url, String etag, String userAgent, String redirectPrefix) {
        Response response = fetchOnce(url, etag, userAgent);
        if (isRedirect(response.status) && response.location != null && response.location.startsWith(redirectPrefix)) {
            String from = response.location;
            response = fetchOnce(from, etag, userAgent);
            if (response.detail == null) response.detail = "redirected";
        }
        return response;
    }

    private static boolean isRedirect(int status) {
        return status == 301 || status == 302 || status == 307 || status == 308;
    }

    private static Response fetchOnce(String url, String etag, String userAgent) {
        Response response = new Response();
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
            connection.setRequestProperty("User-Agent", userAgent);
            if (etag != null) connection.setRequestProperty("If-None-Match", etag);
            int status = connection.getResponseCode();
            response.etag = connection.getHeaderField("ETag");
            response.location = connection.getHeaderField("Location");
            if (status == 200) {
                byte[] body;
                try (InputStream in = connection.getInputStream()) {
                    body = readAll(in, MAX_RESPONSE_BYTES);
                }
                if (body == null) {
                    response.failure = RESPONSE;
                    response.detail = "over " + MAX_RESPONSE_BYTES + " bytes";
                    return response;
                }
                response.body = new String(body, StandardCharsets.UTF_8);
            }
            response.status = status;
        } catch (IOException | RuntimeException error) {
            response.status = 0;
            response.failure = NETWORK;
            response.detail = error.getClass().getSimpleName();
        } finally {
            if (connection != null) connection.disconnect();
        }
        return response;
    }

    /** GET [server]/v1/apk with the app key (as reports are sent); no redirect is followed. Never throws. */
    static OfferResponse fetchOffer(String server, String key, String userAgent) {
        return fetchServer(server, "/v1/apk", key, userAgent);
    }

    /** GET [server][path] with the app key; no redirect is followed; a 200 body of at most 16 KB. Never throws. */
    static OfferResponse fetchServer(String server, String path, String key, String userAgent) {
        OfferResponse response = new OfferResponse();
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(server + path).openConnection();
            connection.setRequestMethod("GET");
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("X-MapsCar-Key", key);
            connection.setRequestProperty("User-Agent", userAgent);
            int status = connection.getResponseCode();
            if (status == 200) {
                byte[] body;
                try (InputStream in = connection.getInputStream()) {
                    body = readAll(in, 16 * 1024);
                }
                if (body == null) {
                    response.failure = "over 16 KB";
                    return response;
                }
                response.body = new String(body, StandardCharsets.UTF_8);
            }
            response.status = status;
        } catch (IOException | RuntimeException error) {
            response.status = 0;
            response.failure = error.getClass().getSimpleName();
        } finally {
            if (connection != null) connection.disconnect();
        }
        return response;
    }

    private static String installed() {
        try {
            return Utils.getPatchesReleaseVersion();
        } catch (RuntimeException error) {
            return null;
        }
    }

    static String installedVersion() {
        return installed();
    }

    /** One check now, off the main thread; the state after it (null when the file could not be written). */
    private static State check(Context context) {
        String api = apiUrl(BuildConfig.MAPS_CAR_PROJECT_URL);
        State before = read(context);
        Response response;
        if (api == null) {
            response = new Response();
            response.failure = NO_PROJECT;
        } else {
            String etag = before.latest != null || before.noRelease ? before.etag : null;
            response = fetch(api, etag, "MapsCar/" + installed());
        }
        OfferResponse offer = asksServer(sameSigner(context)) ? fetchOffer(ReportPatch.URL, ReportPatch.KEY, "MapsCar/" + installed()) : null;
        String microg = MicroGNotice.installedVersion(context);
        OfferResponse notice = MicroGNotice.asks() ? fetchServer(ReportPatch.URL, MicroGNotice.PATH, ReportPatch.KEY, "MapsCar/" + installed()) : null;
        long now = System.currentTimeMillis();
        String[] what = new String[3];
        State after = update(context, state -> {
            what[0] = apply(state, response, now);
            if (offer != null) what[1] = applyOffer(state, offer);
            if (notice != null) what[2] = MicroGNotice.apply(state, notice, microg, now);
        });
        String installed = installed();
        Integer order = after == null || after.latest == null ? null : compare(after.latest, installed);
        ReportLog.i(TAG, "Update check: " + what[0] + "; installed " + installed + (order == null ? "" : order > 0 ? ", a newer release"
                : order == 0 ? ", the latest" : ", newer than the release") + (what[1] == null ? "" : "; " + what[1])
                + (what[2] == null ? "" : "; " + what[2] + "; MicroG-RE " + (microg == null ? "none" : microg)));
        if (after != null) MicroGNotice.afterCheck(context, after);
        return after;
    }

    /** Between update checks: only the MicroG-RE notice (MicroGNotice), off the main thread. */
    private static void checkMicroG(Context context) {
        String microg = MicroGNotice.installedVersion(context);
        OfferResponse notice = fetchServer(ReportPatch.URL, MicroGNotice.PATH, ReportPatch.KEY, "MapsCar/" + installed());
        long now = System.currentTimeMillis();
        String[] what = new String[1];
        State after = update(context, state -> what[0] = MicroGNotice.apply(state, notice, microg, now));
        ReportLog.i(TAG, "MicroG-RE check: " + what[0] + "; MicroG-RE " + (microg == null ? "none" : microg));
        if (after != null) MicroGNotice.afterCheck(context, after);
    }

    /** A check from the dialog: none without a network; otherwise the request decides. */
    private static State checkNow(Context context) {
        ReportDiagnostics.NetworkState network = ReportDiagnostics.readNetwork(context);
        if (network != null && offline(network.type)) {
            long now = System.currentTimeMillis();
            ReportLog.i(TAG, "Update check: no network (" + network.type + ")");
            return update(context, state -> {
                state.failedAt = now;
                state.failure = NO_NETWORK;
            });
        }
        return check(context);
    }

    // Automatic checks, in the main process.

    /**
     * From the main process's start (ReportPatch.onAppStart): the first look about a minute later, then every
     * 30 min, or every 5 min while a due check waits for a network (the head unit often starts before its Wi-Fi).
     */
    static void start(Context context) {
        try {
            Context app = context.getApplicationContext();
            ApkInstaller.cleanUp(app);
            Utils.runOnMainThreadDelayed(() -> tick(app), FIRST_DELAY_MS);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "update check not scheduled", error);
        }
    }

    private static void tick(Context app) {
        try {
            Utils.runOnBackgroundThread(() -> {
                boolean waiting = false;
                try {
                    waiting = automatic(app);
                } catch (Throwable error) {
                    ReportLog.w(TAG, "automatic update check failed", error);
                } finally {
                    Utils.runOnMainThreadDelayed(() -> tick(app), waiting ? NETWORK_WAIT_MS : TICK_MS);
                }
            });
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "update checks stopped", error);
        }
    }

    /**
     * One automatic look; true when a due check waits for a network. Between update checks only the MicroG-RE notice
     * is asked for when it is due (MicroGNotice.due).
     */
    private static boolean automatic(Context app) {
        if (SafeMode.automatic()) return false;
        State state = read(app);
        if (!state.auto) return false;
        long now = System.currentTimeMillis();
        boolean updateDue = due(state, now);
        boolean noticeDue = !updateDue && MicroGNotice.asks() && MicroGNotice.due(state, MicroGNotice.installedVersion(app), now);
        if (!updateDue && !noticeDue) return false;
        ReportDiagnostics.NetworkState network = ReportDiagnostics.readNetwork(app);
        boolean known = network != null;
        if (dailyWaits(known, known ? network.type : null, known && network.validated, validationWaits)) {
            if (!offline(network.type)) validationWaits++;
            return true;
        }
        validationWaits = 0;
        if (!checking.compareAndSet(false, true)) return false;
        try {
            if (noticeDue) {
                checkMicroG(app);
            } else {
                State after = check(app);
                // Still "checking" while it notifies, so a dialog waiting for this check sees the notification first.
                if (after != null) notifyIfNewer(app, after);
            }
        } finally {
            checking.set(false);
        }
        return false;
    }

    /** One silent notification per newer version. */
    private static void notifyIfNewer(Context app, State state) {
        if (!shouldNotify(state, installed())) return;
        String latest = state.latest;
        if (!post(app, latest)) return;
        update(app, s -> {
            if (newerThanNotified(latest, s.notified)) s.notified = latest;
        });
        ReportLog.i(TAG, "Update notification for " + latest);
    }

    private static boolean post(Context context, String latest) {
        try {
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null) return false;
            AppLanguage.Language language = UiDensityPatch.language(context);
            // Low importance: no sound and no pop-up, because the car may be moving.
            NotificationChannel channel = new NotificationChannel(CHANNEL, language.choose("Patch updates", "อัปเดตแพตช์",
                    "Actualizaciones del parche"), NotificationManager.IMPORTANCE_LOW);
            manager.createNotificationChannel(channel);
            Intent open = new Intent(context, ReportActivity.class).setAction(ACTION_SHOW).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            PendingIntent tap = PendingIntent.getActivity(context, 1, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            String text = language.choose("Tap for what's new and how to update.", "แตะเพื่อดูว่ามีอะไรใหม่และวิธีอัปเดต",
                    "Toca para ver las novedades y cómo actualizar.");
            Notification notification = new Notification.Builder(context, CHANNEL)
                    .setSmallIcon(Icon.createWithResource("android", android.R.drawable.stat_sys_download_done))
                    .setContentTitle(language.choose("Patches " + latest + " are available", "มีแพตช์เวอร์ชันใหม่ " + latest,
                            "Hay una nueva versión del parche " + latest))
                    .setContentText(text)
                    .setStyle(new Notification.BigTextStyle().bigText(text))
                    .setContentIntent(tap)
                    .setAutoCancel(true)
                    .setOnlyAlertOnce(true)
                    .build();
            manager.notify(NOTIFICATION_ID, notification);
            return true;
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "update notification not posted", error);
            return false;
        }
    }

    /** The dialog showed [state]: a newer version counts as seen, so it gets no notification and an old one goes. */
    private static void seen(Context context, State state) {
        String latest = state.latest;
        Integer order = latest == null ? null : compare(latest, installed());
        if (order == null || order <= 0) return;
        try {
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) manager.cancel(NOTIFICATION_ID);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "update notification not removed", error);
        }
        if (!newerThanNotified(latest, state.notified)) return;
        try {
            // Under the lock, against what is stored then: a newer version notified meanwhile is kept.
            Utils.runOnBackgroundThread(() -> update(context, s -> {
                if (newerThanNotified(latest, s.notified)) s.notified = latest;
            }));
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "update not marked as seen", error);
        }
    }

    private static void setAuto(Context context, boolean on) {
        wantedAuto = on;
        try {
            Utils.runOnBackgroundThread(() -> {
                boolean[] stored = new boolean[1];
                if (update(context, state -> stored[0] = state.auto = wantedAuto) != null) {
                    ReportLog.i(TAG, "Update check once a day " + (stored[0] ? "on" : "off"));
                }
            });
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "update setting not saved", error);
        }
    }

    // The Settings row.

    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Updates", "อัปเดต", "Actualizaciones");
    }

    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = UiDensityPatch.language(context);
        try {
            String status = rowStatus(read(context), installed(), language, System.currentTimeMillis(), TimeZone.getDefault());
            rowShown = status;
            return status;
        } catch (Throwable error) {
            ReportLog.w(TAG, "update row status failed", error);
            return language.choose("Tap for details", "แตะเพื่อดู", "Toca para ver los detalles");
        }
    }

    public static Runnable getSettingsAction(Context context, View container) {
        return () -> show(context, container);
    }

    // The dialog.

    /** The Settings row's, the report screen's and the notification's action: the state off the main thread, then the dialog. */
    static void show(Context context, View container) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the update dialog: " + context);
            return;
        }
        // A dialog removed with its activity keeps isShowing(), so its activity must still be alive too.
        M3.Dialog open = openDialog == null ? null : openDialog.get();
        Activity owner = openHost == null ? null : openHost.get();
        if (open != null && open.isShowing() && owner != null && !owner.isFinishing() && !owner.isDestroyed()) return;
        long now = SystemClock.elapsedRealtime();
        if (openingSince != 0 && now - openingSince < OPENING_MS) return;
        openingSince = now;
        Activity host = activity;
        try {
            Utils.runOnBackgroundThread(() -> {
                State state = read(host);
                Boolean same = sameSigner(host);
                Utils.runOnMainThread(() -> showDialog(host, container, state, same, asksServer(same)));
            });
        } catch (RuntimeException error) {
            openingSince = 0;
            ReportLog.w(TAG, "update dialog not started", error);
        }
    }

    private static String rowNow(State state, AppLanguage.Language language) {
        return rowStatus(state, installed(), language, System.currentTimeMillis(), TimeZone.getDefault());
    }

    /** The dialog's "Download and install" line and the status line under it, and the APK they offer. */
    private static final class InstallRow {
        final Context context;
        final TextView action, status;
        M3.Dialog dialog;
        Offer offer;

        InstallRow(Context context, TextView action, TextView status) {
            this.context = context;
            this.action = action;
            this.status = status;
        }

        /**
         * Shows [offer] (null: hides the line). While an install runs, the line keeps the APK it shows (a "Check now"
         * meanwhile does not swap it) and this dialog follows the job's status, also when another dialog started it.
         */
        void bind(Offer offer, AppLanguage.Language language) {
            if (ApkInstaller.busy(context)) {
                if (this.offer == null && offer != null) label(offer, language);
                ApkInstaller.attach(context, this::show);
                return;
            }
            if (offer == null) {
                this.offer = null;
                action.setVisibility(View.GONE);
            } else {
                label(offer, language);
            }
            action.setEnabled(true);
            action.setAlpha(1f);
        }

        private void label(Offer offer, AppLanguage.Language language) {
            this.offer = offer;
            action.setVisibility(View.VISIBLE);
            action.setText(language.choose("Download and install ", "โหลดและติดตั้ง ", "Descargar e instalar ")
                    + offer.version + " (" + ApkInstaller.megabytes(offer.size) + ")");
        }

        /** The status line; while the job works the line cannot be tapped and a tap outside does not close the dialog. */
        void show(String text, boolean busy) {
            status.setText(text);
            status.setVisibility(text == null || text.isEmpty() ? View.GONE : View.VISIBLE);
            action.setEnabled(!busy);
            action.setAlpha(busy ? 0.5f : 1f);
            if (dialog != null) dialog.setCanceledOnTouchOutside(!busy);
        }
    }

    private static void showDialog(Activity host, View container, State state, Boolean sameSigner, boolean asks) {
        openingSince = 0;
        try {
            if (host.isFinishing() || host.isDestroyed()) return;
            AppLanguage.Language language = UiDensityPatch.language(host);
            String projectUrl = BuildConfig.MAPS_CAR_PROJECT_URL;
            String page = projectUrl + PAGE_ANCHOR;
            M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
            ReportPatch.Views views = new ReportPatch.Views(builder.getContext());
            int screen = Math.min(host.getResources().getDisplayMetrics().widthPixels, host.getResources().getDisplayMetrics().heightPixels);
            // From the window's width, not the orientation: a half screen is "landscape" too (ReportPatch.QrLayout).
            ReportPatch.QrLayout layout = ReportPatch.QrLayout.of(host, views, Math.min(views.px(240), screen / 2));
            boolean landscape = layout.sideBySide;
            LinearLayout content = views.vertical();
            content.setPadding(views.px(24), views.px(8), views.px(24), views.px(8));
            LinearLayout top = landscape ? views.horizontal() : views.vertical();
            top.setGravity(landscape ? Gravity.TOP : Gravity.CENTER_HORIZONTAL);
            QrCode code = QrCode.encode(page);
            if (code != null) {
                ImageView image = new ImageView(views.themed);
                image.setImageBitmap(ReportPatch.qrBitmap(code, layout.qrSide));
                image.setContentDescription(language.choose("QR code of the project page", "QR code ของหน้าโปรเจกต์",
                        "Código QR de la página del proyecto"));
                LinearLayout.LayoutParams imageLayout = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                imageLayout.gravity = landscape ? Gravity.TOP : Gravity.CENTER_HORIZONTAL;
                top.addView(image, imageLayout);
            }
            TextView message = views.text(15, views.secondary, false);
            message.setLineSpacing(0, 1.2f);
            message.setText(message(state, installed(), language, System.currentTimeMillis(), TimeZone.getDefault(), projectUrl, asks));
            // Under the text, beside the QR code when side by side.
            LinearLayout words = views.vertical();
            words.addView(message);
            TextView action = views.action("");
            action.setPadding(0, 0, 0, 0);
            TextView status = views.text(14, views.secondary, false);
            status.setLineSpacing(0, 1.2f);
            status.setTextIsSelectable(true);
            status.setVisibility(View.GONE);
            words.addView(action);
            words.addView(status);
            InstallRow install = new InstallRow(host, action, status);
            install.bind(installable(state, installed(), asks), language);
            action.setOnClickListener(view -> {
                Offer offer = install.offer;
                if (offer == null) return;
                ApkInstaller.start(host, offer, language, install::show);
            });
            if (landscape) {
                words.setPadding(code == null ? 0 : views.px(24), 0, 0, 0);
                top.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            } else {
                words.setPadding(0, views.px(12), 0, 0);
                top.addView(words);
            }
            content.addView(top);
            // A switch row (M3): the text, then the switch; the whole row turns it.
            LinearLayout autoRow = views.horizontal();
            autoRow.setMinimumHeight(views.px(56));
            M3.selectable(autoRow, views.colors);
            TextView autoText = views.text(16, views.primary, false);
            // The report server is asked for the APK (asks) or for the MicroG-RE notice (MicroGNotice), which every
            // build with a server asks.
            autoText.setText(asks || MicroGNotice.asks()
                    ? language.choose("Check once a day (contacts GitHub and the report server)",
                    "ตรวจอัตโนมัติวันละครั้ง (ติดต่อ GitHub และเซิร์ฟเวอร์รายงาน)",
                    "Comprobar una vez al día (contacta con GitHub y el servidor de informes)")
                    : language.choose("Check once a day (contacts GitHub)", "ตรวจอัตโนมัติวันละครั้ง (ติดต่อ GitHub)",
                    "Comprobar una vez al día (contacta con GitHub)"));
            autoText.setPadding(0, 0, views.px(16), 0);
            autoRow.addView(autoText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            M3.Switch auto = views.toggle();
            auto.setChecked(state.auto);
            auto.setClickable(false);
            auto.setFocusable(false);
            autoRow.addView(auto, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            autoRow.setOnClickListener(row -> auto.toggle());
            Context app = host.getApplicationContext();
            // What the dialog shows, for the Settings row's subtitle after a change.
            State[] shown = {state};
            // The row's text as this dialog last knew it: a dialog never replaces a text it did not see.
            String[] rowText = {rowBefore(state, language)};
            auto.setOnCheckedChangeListener((button, checked) -> {
                shown[0].auto = checked;
                setAuto(app, checked);
                String after = rowNow(shown[0], language);
                if (updateRow(host, container, rowText[0], after)) rowText[0] = after;
            });
            LinearLayout.LayoutParams autoLayout = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            autoLayout.topMargin = views.px(12);
            content.addView(autoRow, autoLayout);
            ScrollView root = new ScrollView(views.themed);
            root.addView(content);
            builder.setView(root)
                    .setPositiveButton(language.choose("Close", "ปิด", "Cerrar"), null)
                    // Its listener is set after show(), so the dialog stays open while it checks.
                    .setNeutralButton(language.choose("Check now", "ตรวจตอนนี้", "Comprobar ahora"), null);
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(page)).addCategory(Intent.CATEGORY_BROWSABLE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (ReportPatch.hasBrowser(host, view)) {
                builder.setNegativeButton(language.choose("Open in browser", "เปิดในเบราว์เซอร์", "Abrir en el navegador"),
                        (dialog, which) -> ReportPatch.openLink(host, view, language));
            }
            M3.Dialog dialog = builder.create();
            install.dialog = dialog;
            // Closing the dialog stops a download (an install Android already has goes on).
            dialog.setOnDismissListener(closed -> ApkInstaller.cancel());
            dialog.show();
            layout.apply(dialog);
            ReportLog.i(TAG, "Update dialog: " + (!asks ? "server not asked" : install.offer != null ? "APK " + install.offer.version + " to install"
                    : "no APK to install") + ", signer " + (sameSigner == null ? "unreadable or not set" : sameSigner ? "same" : "different")
                    + ", " + layout.describe(views));
            Button check = dialog.getButton(M3.Dialog.BUTTON_NEUTRAL);
            if (check != null) check.setOnClickListener(button -> checkFromDialog(host, container, dialog, message, check, shown, rowText, language, asks, install));
            openDialog = new WeakReference<>(dialog);
            openHost = new WeakReference<>(host);
            seen(app, state);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "update dialog not shown", error);
        }
    }

    /**
     * "Check now": a check off the main thread, then the dialog, the Settings row and the report screen show its
     * result. While a daily check runs, it waits for that one (up to 60 s) and shows what it stored.
     */
    private static void checkFromDialog(Activity host, View container, M3.Dialog dialog, TextView message, Button button,
                                        State[] shown, String[] rowText, AppLanguage.Language language, boolean asks, InstallRow install) {
        boolean own = checking.compareAndSet(false, true);
        button.setEnabled(false);
        button.setText(language.choose("Checking…", "กำลังตรวจ…", "Comprobando…"));
        Context app = host.getApplicationContext();
        try {
            Utils.runOnBackgroundThread(() -> {
                State after = null;
                try {
                    if (own) {
                        after = checkNow(app);
                    } else {
                        long until = SystemClock.elapsedRealtime() + BUSY_WAIT_MS;
                        while (checking.get() && SystemClock.elapsedRealtime() < until) Thread.sleep(250);
                    }
                } catch (Throwable error) {
                    ReportLog.w(TAG, "update check failed", error);
                } finally {
                    if (own) checking.set(false);
                }
                State result = after != null ? after : read(app);
                Utils.runOnMainThread(() -> showResult(host, container, dialog, message, button, shown, rowText, result, language, asks, install));
            });
        } catch (RuntimeException error) {
            if (own) checking.set(false);
            button.setEnabled(true);
            button.setText(language.choose("Check now", "ตรวจตอนนี้", "Comprobar ahora"));
            ReportLog.w(TAG, "update check not started", error);
        }
    }

    private static void showResult(Activity host, View container, M3.Dialog dialog, TextView message, Button button, State[] shown,
                                   String[] rowText, State result, AppLanguage.Language language, boolean asks, InstallRow install) {
        try {
            Context app = host.getApplicationContext();
            shown[0] = result;
            boolean alive = !host.isFinishing() && !host.isDestroyed();
            if (alive) {
                String after = rowNow(result, language);
                boolean set = updateRow(host, container, rowText[0], after);
                // The result was read after the check, so it is never older than a text another dialog set: the
                // row's latest text may be replaced too (the checkbox keeps to its own dialog's text).
                String latest = rowShown;
                if (!set && latest != null && !latest.equals(rowText[0])) set = updateRow(host, container, latest, after);
                if (set) rowText[0] = after;
            }
            // Also a report screen opened again while this check ran.
            ReportPatch.refreshScreen();
            // Seen only when the dialog still shows it; closed before (or its screen gone), a newer version gets its
            // notification now. A dialog removed with its activity still says isShowing(), hence [alive].
            if (!alive || !dialog.isShowing()) {
                Utils.runOnBackgroundThread(() -> notifyIfNewer(app, result));
                return;
            }
            message.setText(message(result, installed(), language, System.currentTimeMillis(), TimeZone.getDefault(),
                    BuildConfig.MAPS_CAR_PROJECT_URL, asks));
            install.bind(installable(result, installed(), asks), language);
            button.setEnabled(true);
            button.setText(language.choose("Check now", "ตรวจตอนนี้", "Comprobar ahora"));
            seen(app, result);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "update dialog not refreshed", error);
        }
    }

    /** What the row shows: the text it was built with in this process, else what [state] gives. */
    private static String rowBefore(State state, AppLanguage.Language language) {
        String built = rowShown;
        return built != null ? built : rowNow(state, language);
    }

    /**
     * Shows [after] in the Settings row's subtitle while it still shows [before] (Maps builds the row once per visit);
     * true when it did.
     */
    private static boolean updateRow(Activity host, View container, String before, String after) {
        try {
            if (before == null || before.equals(after) || host.isFinishing() || host.isDestroyed()) return false;
            TextView view = findText(container != null ? container : host.getWindow().getDecorView(), before);
            if (view == null) return false;
            view.setText(after);
            rowShown = after;
            return true;
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "update row not refreshed", error);
            return false;
        }
    }

    /** The first TextView under [view] showing exactly [text]. */
    private static TextView findText(View view, String text) {
        if (view instanceof TextView) {
            CharSequence shown = ((TextView) view).getText();
            return shown != null && text.contentEquals(shown) ? (TextView) view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = findText(group.getChildAt(index), text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
