package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Process;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import app.morphe.extension.shared.Utils;

/**
 * Send to car's status, from its Settings row (0.1.6): the verdict first, with what the app found wrong
 * among the things it can check itself (MicroG-RE, its battery whitelist, Maps' push registration, the
 * network); the name phone Maps should list for this car (and what Maps last tried to send while that is
 * another name; whether an upload got through is not known), the last trip received (or one waiting in a
 * notification) and, from 0.1.7, the last push from Google with how late it came (SendToCarPush); what the user has
 * to check (BYD's Disable Autostart, the phone's account and car entry), which no app can read; then the
 * checks that passed, in one line. "Restart" restarts the app after a confirmation:
 * Maps registers for push and sends the vehicle info about 20 s after a start. The checks change no
 * setting; nothing is sent anywhere. The checks run off the main thread; the Settings row shows the last
 * result while it is recent. The switch above them (0.3.1) is {@link SendToCarStart}'s.
 */
final class SendToCarStatus {
    private static final String TAG = "MorpheSendToCar";
    static final String PREFERENCES = "morphe_send_to_car";
    private static final String KEY_TRIP_AT = "trip_at", KEY_TRIP_TYPE = "trip_type", KEY_TRIP_RESULT = "trip_result";
    /** When a sent trip last reached Maps' screen (its link expansion started), whatever came of it. */
    private static final String KEY_TRIP_SEEN_AT = "trip_seen_at";
    /**
     * A trip's results as stored: opened, Maps did not open it, the link (with its detail) failed, or Maps' screen
     * closed before the link was expanded.
     */
    static final String OPENED = "opened", MAPS_FAILED = "maps_failed", LINK_FAILED = "link:", SCREEN_CLOSED = "screen_closed";
    /**
     * A trip push later than the last trip by more than 5 s and under a day old: in a notification it waits for a tap;
     * one Maps started its screen for that has not reached the screen within 60 s did not open.
     */
    private static final long PENDING_AFTER_MS = 5_000, PENDING_FOR_MS = 24 * 3_600_000L, OPEN_WITHIN_MS = 60_000;
    static final String WHITELIST_COMMAND = "adb shell dumpsys deviceidle whitelist +" + MicroG.PACKAGE;
    /** One check 30 s after a start; a new check after 1 min; the row shows a check for 10 min. */
    private static final long REFRESH_AFTER_START_MS = 30_000, REFRESH_MS = 60_000, SHOWN_MS = 10 * 60_000;
    private static volatile Snapshot cached;
    /** When [cached] was read (SystemClock.elapsedRealtime); [stale] asks the next Settings visit for a new check. */
    private static volatile long cachedAt;
    private static volatile boolean stale, refreshing;
    /**
     * Main thread: the dialog on screen, and when a tap started opening one, so a second tap opens no
     * second dialog. A dialog Android removed with its activity no longer counts; an opening that never
     * finished counts for 10 s.
     */
    private static WeakReference<M3.Dialog> openDialog;
    private static WeakReference<Activity> openHost;
    private static long openingSince;
    private static final long OPENING_MS = 10_000;

    private SendToCarStatus() {
    }

    /** What the dialog shows. Plain fields, so the texts can be checked off the device. */
    static final class Snapshot {
        /** The checks threw: nothing below is known. */
        boolean checkFailed;
        boolean switchedOn = true;
        /** Where the feature switches are (the report screen's name), in each text language. */
        String switchPlaceThai, switchPlaceEnglish, switchPlaceSpanish;
        /** MicroG-RE's version name, null when it is not installed. */
        String microgVersion;
        boolean microgInstalled;
        /** Null: unreadable. */
        Boolean microgExempt;
        /**
         * The report server's MicroG-RE notice when it lists the installed MicroG-RE (MicroGNotice), else null; and
         * MicroG-RE's version as the notice reads it.
         */
        UpdateCheck.State microgNotice;
        String microgNoticeVersion;
        /** A BYD: after a restart Maps' MicroG-RE dialog offers Do it now (GmsCoreSupportPatch). */
        boolean byd;
        /** -1: unreadable. */
        long tokens = -1, tokenAgeS = -1;
        /** Null: unreadable. */
        String networkType;
        boolean networkValidated;
        /** The name phone Maps should list (the one chosen, else Maps' own), and whether it is Maps' own. */
        String carName;
        boolean mapsName;
        /** The last vehicle upload Maps built, 0 when none was seen. */
        long uploadAt;
        String uploadName;
        /** The last sent trip that reached Maps, 0 when none. */
        long tripAt;
        String tripType, tripResult;
        /** The last push from Google, 0 when none was seen; how late it was in seconds, -1 unknown. */
        long pushAt, pushDelayS = -1;
        /** The last trip push Maps' Send to car handler took, 0 when none; how Maps took it (SendToCarPush), or null. */
        long tripPushAt;
        String tripPushShown;
        /**
         * When a sent trip last reached Maps' screen, 0 when never; when this process started and when its last
         * MapsActivity was created (wall clock), 0 unknown.
         */
        long tripSeenAt, processStartAt, screenAt;
    }

    // Reading the state.

    static Snapshot compute(Context context) {
        Snapshot snapshot = new Snapshot();
        snapshot.switchedOn = SafeMode.on(context, SafeMode.SEND_TO_CAR);
        snapshot.switchPlaceThai = ReportPatch.reportPlace(context, AppLanguage.Language.THAI);
        snapshot.switchPlaceEnglish = ReportPatch.reportPlace(context, AppLanguage.Language.ENGLISH);
        snapshot.switchPlaceSpanish = ReportPatch.reportPlace(context, AppLanguage.Language.SPANISH);
        snapshot.byd = BydBatteryPatch.isByd();
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(MicroG.PACKAGE, 0);
            snapshot.microgInstalled = true;
            snapshot.microgVersion = info.versionName;
        } catch (PackageManager.NameNotFoundException | RuntimeException error) {
            snapshot.microgInstalled = false;
        }
        if (snapshot.microgInstalled) {
            Object exempt = ReportDiagnostics.batteryOptimizationExempt(context, MicroG.PACKAGE);
            snapshot.microgExempt = exempt instanceof Boolean ? (Boolean) exempt : null;
            String version = MicroGNotice.installedVersion(context);
            UpdateCheck.State update = version == null ? null : UpdateCheck.read(context);
            if (update != null && MicroGNotice.applies(update, version)) {
                snapshot.microgNotice = update;
                snapshot.microgNoticeVersion = version;
            }
        }
        long[] tokens = ReportDiagnostics.pushTokens(context);
        if (tokens != null) {
            snapshot.tokens = tokens[0];
            snapshot.tokenAgeS = tokens[1];
        }
        ReportDiagnostics.NetworkState network = ReportDiagnostics.readNetwork(context);
        if (network != null) {
            snapshot.networkType = network.type;
            snapshot.networkValidated = network.validated;
        }
        // With Send to car switched off, Maps sends its own name.
        String stored = snapshot.switchedOn ? CarName.storedName(context) : null;
        snapshot.mapsName = stored == null;
        snapshot.carName = stored != null ? stored : CarName.mapsName(context);
        snapshot.uploadAt = CarName.uploadAt(context);
        snapshot.uploadName = CarName.uploadName(context);
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            snapshot.tripAt = preferences.getLong(KEY_TRIP_AT, 0);
            snapshot.tripType = preferences.getString(KEY_TRIP_TYPE, null);
            snapshot.tripResult = preferences.getString(KEY_TRIP_RESULT, null);
            snapshot.pushAt = preferences.getLong(SendToCarPush.KEY_PUSH_AT, 0);
            snapshot.pushDelayS = preferences.getLong(SendToCarPush.KEY_PUSH_DELAY_S, -1);
            snapshot.tripPushAt = preferences.getLong(SendToCarPush.KEY_TRIP_PUSH_AT, 0);
            snapshot.tripPushShown = preferences.getString(SendToCarPush.KEY_TRIP_PUSH_SHOWN, null);
            snapshot.tripSeenAt = preferences.getLong(KEY_TRIP_SEEN_AT, 0);
            snapshot.processStartAt = System.currentTimeMillis() - (SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime());
            snapshot.screenAt = SendToCarPush.mapsCreatedAt();
        } catch (RuntimeException error) {
            snapshot.tripAt = 0;
            snapshot.pushAt = 0;
            snapshot.tripPushAt = 0;
        }
        return snapshot;
    }

    /** From SendToCarLinks: a sent trip reached Maps' intent processor, with how Maps opened it and the result. */
    static void recordTrip(Context context, String type, String result) {
        try {
            if (context == null) return;
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                    .putLong(KEY_TRIP_AT, System.currentTimeMillis())
                    .putString(KEY_TRIP_TYPE, type)
                    .putString(KEY_TRIP_RESULT, result)
                    .apply();
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "trip not recorded", error);
        }
        // The next Settings visit asks for a new check.
        stale = true;
    }

    /** From SendToCarLinks: a sent trip reached Maps' screen (its link is being expanded). */
    static void recordTripSeen(Context context) {
        try {
            if (context == null) return;
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                    .putLong(KEY_TRIP_SEEN_AT, System.currentTimeMillis()).apply();
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "trip not recorded", error);
        }
    }

    /** From the main process's start: one check about 30 s later, after Maps' first vehicle upload. */
    static void refreshAfterStart(Context context) {
        try {
            if (!SafeMode.included(SafeMode.SEND_TO_CAR)) return;
            Utils.runOnMainThreadDelayed(() -> refresh(context), REFRESH_AFTER_START_MS);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "status check not scheduled", error);
        }
    }

    /** One check at a time, off the main thread; the result is kept for the Settings row. */
    private static void refresh(Context context) {
        if (refreshing) return;
        refreshing = true;
        try {
            Utils.runOnBackgroundThread(() -> {
                try {
                    remember(compute(context));
                } catch (Throwable error) {
                    ReportLog.w(TAG, "status check failed", error);
                } finally {
                    refreshing = false;
                }
            });
        } catch (RuntimeException error) {
            refreshing = false;
            ReportLog.w(TAG, "status check not started", error);
        }
    }

    /**
     * The Settings row's status, before the car name: the last check while it is under 10 minutes old,
     * else "tap to check". A check older than a minute starts a new one for the next visit.
     */
    static String rowStatus(Context context, AppLanguage.Language language) {
        Snapshot snapshot = cached;
        boolean old = stale;
        long age = SystemClock.elapsedRealtime() - cachedAt;
        if (snapshot == null || old || age > REFRESH_MS) refresh(context);
        return statusText(!old && age <= SHOWN_MS ? snapshot : null, language);
    }

    private static void remember(Snapshot snapshot) {
        cachedAt = SystemClock.elapsedRealtime();
        cached = snapshot;
        stale = false;
    }

    // Texts. Plain Java from here on, so they can be checked off the device.

    /** The number of problems the app can see itself; the user's own checks are not counted. */
    static int problems(Snapshot snapshot) {
        if (snapshot.checkFailed) return 0;
        int problems = 0;
        if (!snapshot.microgInstalled) problems++;
        else if (Boolean.FALSE.equals(snapshot.microgExempt)) problems++;
        if (snapshot.microgInstalled && snapshot.microgNotice != null) problems++;
        if (snapshot.tokens == 0) problems++;
        if (snapshot.networkType != null && (isAbsent(snapshot.networkType) || !snapshot.networkValidated)) problems++;
        return problems;
    }

    /** The number of checks the app could not read (the dialog's "?" lines). */
    static int unknowns(Snapshot snapshot) {
        if (snapshot.checkFailed) return 0;
        int unknowns = 0;
        if (snapshot.microgInstalled && snapshot.microgExempt == null) unknowns++;
        if (snapshot.tokens < 0) unknowns++;
        if (snapshot.networkType == null) unknowns++;
        return unknowns;
    }

    /** The row's status, as the dialog's verdict: what to fix, else what could not be read, else no problem. */
    static String statusText(Snapshot snapshot, AppLanguage.Language language) {
        if (snapshot == null || snapshot.checkFailed) return language.choose("Tap to check", "แตะเพื่อเช็ค", "Toca para comprobar");
        int problems = problems(snapshot);
        if (problems > 0) return language.choose(problems + " to fix", "ต้องแก้ " + problems + " ข้อ", problems + " por corregir");
        int unknowns = unknowns(snapshot);
        if (unknowns > 0) return language.choose(unknowns + " could not be checked", "เช็คไม่ได้ " + unknowns + " ข้อ",
                unknowns + " sin comprobar");
        return language.choose("No problems found", "ไม่พบปัญหา", "Sin problemas");
    }

    private static boolean isAbsent(String networkType) {
        return "none".equals(networkType) || "blocked".equals(networkType);
    }

    /**
     * The dialog's text, one group per entry (the dialog puts an empty line between groups): the verdict with what
     * to fix or what could not be read, the car name and the last trip (with the verdict when nothing is wrong),
     * the user's own checks, then what passed in one line.
     */
    static List<String> lines(Snapshot s, AppLanguage.Language language, long nowMs, TimeZone zone) {
        List<String> lines = new ArrayList<>();
        if (s.checkFailed) {
            lines.add(language.choose("The check failed. Open this again.", "เช็คไม่สำเร็จ ลองเปิดใหม่อีกครั้ง",
                    "La comprobación falló. Vuelve a abrir esto."));
            lines.add(ownChecks(language));
            return lines;
        }
        List<String> fixes = new ArrayList<>(), unknown = new ArrayList<>(), passed = new ArrayList<>();
        if (!s.switchedOn) {
            String place = language.choose(s.switchPlaceEnglish, s.switchPlaceThai, s.switchPlaceSpanish);
            fixes.add(language.choose("Send to car is switched off. Its switch is in ", "Send to car ปิดอยู่ เปิดได้ที่สวิตช์ใน ",
                            "Enviar al coche está desactivado. Su interruptor está en ")
                    + (place == null ? language.choose("the report screen", "หน้ารายงานปัญหา", "la pantalla de informes") : place)
                    + language.choose(".", "", "."));
        }
        if (!s.microgInstalled) {
            fixes.add(language.choose("Morphe MicroG is not installed", "ยังไม่ได้ติดตั้ง Morphe MicroG",
                    "Morphe MicroG no está instalado"));
        } else {
            if (s.microgNotice != null) fixes.add(MicroGNotice.fixLine(s.microgNotice, s.microgNoticeVersion, language));
            else passed.add(("Morphe MicroG " + (s.microgVersion == null ? "" : s.microgVersion)).trim());
            if (s.microgExempt == null) {
                unknown.add(language.choose("Morphe MicroG's battery whitelist unreadable", "อ่าน whitelist แบตของ Morphe MicroG ไม่ได้",
                        "No se pudo leer la lista blanca de batería de Morphe MicroG"));
            } else if (s.microgExempt) {
                passed.add(language.choose("battery whitelist", "whitelist แบต", "lista blanca de batería"));
            } else if (s.byd) {
                fixes.add(language.choose("Morphe MicroG is not on the battery whitelist. Tap Restart, then tap Do it now when Maps asks about it.",
                        "Morphe MicroG ยังไม่อยู่ใน whitelist แบต กดเริ่มใหม่ แล้วกด ทำให้เลย เมื่อ Maps ถามเรื่อง Morphe MicroG",
                        "Morphe MicroG no está en la lista blanca de batería. Toca Reiniciar y luego Hacerlo ahora cuando Maps pregunte por ello."));
            } else {
                fixes.add(language.choose("Morphe MicroG is not on the battery whitelist. Run once over ADB:",
                        "Morphe MicroG ยังไม่อยู่ใน whitelist แบต สั่งครั้งเดียวผ่าน ADB:",
                        "Morphe MicroG no está en la lista blanca de batería. Ejecuta una vez por ADB:") + "\n  " + WHITELIST_COMMAND);
            }
        }
        if (s.tokens < 0) {
            unknown.add(language.choose("Push registration unreadable", "อ่านการลงทะเบียน push ไม่ได้",
                    "No se pudo leer el registro de push"));
        } else if (s.tokens == 0) {
            fixes.add(language.choose("Maps is not registered for push. In Morphe MicroG, turn on Cloud messaging and Device registration,"
                    + " allow Maps, then tap Restart.",
                    "Maps ยังไม่ได้ลงทะเบียน push ให้เปิด Cloud messaging และ Device registration ใน Morphe MicroG"
                    + " อนุญาต Maps แล้วกดเริ่มใหม่",
                    "Maps no está registrado para push. En Morphe MicroG, activa Cloud messaging y Device registration,"
                    + " permite Maps y toca Reiniciar."));
        } else {
            passed.add("push" + (s.tokenAgeS < 0 ? "" : " (" + age(s.tokenAgeS, language) + ")"));
        }
        if (s.networkType == null) {
            unknown.add(language.choose("Network unreadable", "อ่านเครือข่ายไม่ได้", "No se pudo leer la red"));
        } else if ("blocked".equals(s.networkType)) {
            fixes.add(language.choose("Android keeps this app off the network (battery or background restriction)",
                    "Android กันแอปนี้ไม่ให้ใช้เน็ต (จำกัดแบตหรือการทำงานเบื้องหลัง)",
                    "Android mantiene esta app sin red (restricción de batería o segundo plano)"));
        } else if ("none".equals(s.networkType)) {
            fixes.add(language.choose("No network", "ไม่มีเครือข่าย", "Sin red"));
        } else if (s.networkValidated) {
            passed.add(networkName(s.networkType, language));
        } else {
            fixes.add(language.choose("Network: " + networkName(s.networkType, language) + " without internet",
                    "เครือข่าย " + networkName(s.networkType, language) + " แต่ใช้อินเทอร์เน็ตไม่ได้",
                    "Red: " + networkName(s.networkType, language) + " sin internet"));
        }
        // The verdict first; with nothing to fix or to read again, the car name and the trip come right under it.
        StringBuilder top = new StringBuilder();
        if (!fixes.isEmpty()) top.append(language.choose(fixes.size() + " to fix", "ต้องแก้ " + fixes.size() + " ข้อ",
                fixes.size() + " por corregir"));
        else if (!unknown.isEmpty()) top.append(language.choose(unknown.size() + " could not be checked", "เช็คไม่ได้ " + unknown.size() + " ข้อ",
                unknown.size() + " sin comprobar"));
        else top.append(language.choose("No problems in what the app can check", "ไม่พบปัญหาจากที่แอปเช็คได้",
                "Sin problemas en lo que la app puede comprobar"));
        for (String fix : fixes) top.append("\n• ").append(fix);
        for (String item : unknown) top.append("\n? ").append(item);
        String car = carNameLine(s, language, nowMs, zone) + "\n" + tripLine(s, language, nowMs, zone);
        String push = pushLine(s, language, nowMs, zone);
        if (push != null) car += "\n" + push;
        if (fixes.isEmpty() && unknown.isEmpty()) {
            lines.add(top + "\n" + car);
        } else {
            lines.add(top.toString());
            lines.add(car);
        }
        lines.add(ownChecks(language));
        if (!passed.isEmpty()) {
            StringBuilder ok = new StringBuilder(language.choose("OK: ", "ผ่าน: ", "Correcto: "));
            for (int i = 0; i < passed.size(); i++) ok.append(i == 0 ? "" : " · ").append(passed.get(i));
            lines.add(ok.toString());
        }
        return lines;
    }

    // What no app can read: BYD's Disable Autostart, and the phone's account and car entry.
    private static String ownChecks(AppLanguage.Language language) {
        return language.choose("If trips do not arrive, check yourself:"
                + "\n• BYD Disable Autostart: Maps and Morphe MicroG OFF (BYD turns them back on after each install or update)"
                + "\n• Phone: the same Google account, and in Directions pick the car name above",
                "ถ้าทริปมาไม่ถึง เช็คเอง:"
                + "\n• BYD Disable Autostart: ปิดทั้ง Maps และ Morphe MicroG (BYD เปิดกลับทุกครั้งที่ลงหรืออัปเดตแอป)"
                + "\n• มือถือ: บัญชี Google เดียวกัน และเลือกรถชื่อด้านบนในหน้าเส้นทาง",
                "Si los viajes no llegan, comprueba tú:"
                + "\n• BYD Disable Autostart: Maps y Morphe MicroG desactivados (BYD los vuelve a activar tras cada instalación o actualización)"
                + "\n• Teléfono: la misma cuenta de Google y, en Indicaciones, elige el nombre del coche de arriba");
    }

    /** The name phone Maps should list; what Maps last tried to send only while that is not this name. */
    static String carNameLine(Snapshot s, AppLanguage.Language language, long nowMs, TimeZone zone) {
        String name = s.carName == null ? "Vehicle 1" : s.carName;
        StringBuilder line = new StringBuilder(language.choose("Car name on the phone: \"" + name + "\"",
                "ชื่อรถในมือถือ: \"" + name + "\"", "Nombre del coche en el teléfono: \"" + name + "\""));
        if (s.mapsName) line.append(language.choose(" (Maps' name)", " (ชื่อของ Maps)", " (nombre de Maps)"));
        if (s.uploadAt <= 0) {
            line.append(language.choose(". Maps has not tried to send it yet: keep Maps open for a minute or tap Restart.",
                    " · Maps ยังไม่ได้ลองส่งชื่อขึ้น เปิด Maps ค้างไว้สัก 1 นาที หรือกดเริ่มใหม่",
                    ". Maps aún no ha intentado enviarlo: mantén Maps abierto un minuto o toca Reiniciar."));
        } else if (s.uploadName != null && !s.uploadName.equals(name)) {
            line.append(language.choose(". Maps last tried to send \"" + s.uploadName + "\" at "
                            + clock(s.uploadAt, nowMs, zone, language) + "; the new name goes up after a restart.",
                    " · Maps ลองส่ง \"" + s.uploadName + "\" ล่าสุดเมื่อ " + clock(s.uploadAt, nowMs, zone, language) + " ชื่อใหม่จะส่งหลังเริ่มใหม่",
                    ". Maps intentó enviar por última vez \"" + s.uploadName + "\" a las "
                            + clock(s.uploadAt, nowMs, zone, language) + "; el nombre nuevo se envía tras reiniciar."));
        }
        return line.toString();
    }

    /**
     * The last trip that reached Maps and how it went; how Maps opened it stays in the report's log. A newer trip push,
     * within a day, comes first: one Maps only posted as a notification waits for a tap; one Maps started its screen
     * for that has not opened within 30 s did not open (Android may block a screen started from the background, and
     * Maps then counts the trip as shown until it restarts).
     */
    static String tripLine(Snapshot s, AppLanguage.Language language, long nowMs, TimeZone zone) {
        if (waitsInNotification(s, nowMs)) {
            return language.choose("Last trip: " + clock(s.tripPushAt, nowMs, zone, language)
                            + ", waiting in a notification: tap it or bring Maps to the front",
                    "ทริปล่าสุด: " + clock(s.tripPushAt, nowMs, zone, language) + " รออยู่ใน notification แตะเพื่อเปิด หรือเปิด Maps ขึ้นมา",
                    "Último viaje: " + clock(s.tripPushAt, nowMs, zone, language)
                            + ", esperando en una notificación: tócala o trae Maps al frente");
        }
        if (didNotOpen(s, nowMs)) {
            // Maps shows a saved trip again when its screen opens in a new process; once that has had 60 s and did
            // not, only a new send helps.
            boolean restarted = s.processStartAt > s.tripPushAt && s.screenAt > 0 && nowMs - s.screenAt >= OPEN_WITHIN_MS;
            return language.choose("Last trip: " + clock(s.tripPushAt, nowMs, zone, language) + ", arrived but did not open: "
                            + (restarted ? "send it again from the phone" : "tap Restart to show it"),
                    "ทริปล่าสุด: " + clock(s.tripPushAt, nowMs, zone, language) + " มาถึงแต่ไม่ขึ้น "
                            + (restarted ? "ส่งใหม่จากมือถือ" : "กดเริ่มใหม่เพื่อเปิด"),
                    "Último viaje: " + clock(s.tripPushAt, nowMs, zone, language) + ", llegó pero no se abrió: "
                            + (restarted ? "envíalo de nuevo desde el teléfono" : "toca Reiniciar para mostrarlo"));
        }
        if (s.tripAt <= 0) return language.choose("Last trip: none received yet", "ทริปล่าสุด: ยังไม่เคยได้รับ",
                "Último viaje: aún no se ha recibido ninguno");
        String result = s.tripResult == null ? "" : s.tripResult;
        String outcome;
        if (result.equals(OPENED)) outcome = language.choose("opened", "เปิดแล้ว", "abierto");
        else if (result.equals(MAPS_FAILED)) outcome = language.choose("Maps did not open it", "Maps เปิดไม่ได้", "Maps no lo abrió");
        else if (result.equals(SCREEN_CLOSED)) outcome = language.choose("not opened, Maps' screen closed first",
                "ไม่ได้เปิดเพราะปิดหน้า Maps ไปก่อน", "no se abrió porque la pantalla de Maps se cerró antes");
        else if (result.startsWith(LINK_FAILED)) outcome = linkProblem(result.substring(LINK_FAILED.length()).trim(), language);
        else outcome = language.choose("result unknown", "ไม่ทราบผล", "resultado desconocido");
        return language.choose("Last trip: " + clock(s.tripAt, nowMs, zone, language) + ", " + outcome,
                "ทริปล่าสุด: " + clock(s.tripAt, nowMs, zone, language) + " " + outcome,
                "Último viaje: " + clock(s.tripAt, nowMs, zone, language) + ", " + outcome);
    }

    /** A trip push Maps only posted as a notification, later than the last trip that reached Maps, within a day. */
    static boolean waitsInNotification(Snapshot s, long nowMs) {
        return newerTripPush(s, nowMs) && SendToCarPush.SHOWN_NOTIFICATION.equals(s.tripPushShown);
    }

    /**
     * A trip push Maps started its screen for, later than the last trip that reached Maps, and no sent trip reached
     * Maps' screen since it, 60 s on.
     */
    static boolean didNotOpen(Snapshot s, long nowMs) {
        return newerTripPush(s, nowMs) && SendToCarPush.SHOWN_NOW.equals(s.tripPushShown) && s.tripSeenAt < s.tripPushAt
                && nowMs - s.tripPushAt >= OPEN_WITHIN_MS;
    }

    private static boolean newerTripPush(Snapshot s, long nowMs) {
        return s.tripPushAt > 0 && s.tripPushAt > s.tripAt + PENDING_AFTER_MS && nowMs - s.tripPushAt < PENDING_FOR_MS;
    }

    /**
     * The last push from Google and how long after its sending it came, null when none was seen. It tells a push that
     * came late (a push connection that had died, or a car that was off) from one that never came.
     */
    static String pushLine(Snapshot s, AppLanguage.Language language, long nowMs, TimeZone zone) {
        if (s.pushAt <= 0) return null;
        String at = clock(s.pushAt, nowMs, zone, language);
        if (s.pushDelayS < 0) return language.choose("Last push from Google: " + at, "push ล่าสุดจาก Google: " + at,
                "Último push de Google: " + at);
        if (s.pushDelayS < 60) {
            return language.choose("Last push from Google: " + at + ", within a minute of sending",
                    "push ล่าสุดจาก Google: " + at + " มาถึงภายใน 1 นาที",
                    "Último push de Google: " + at + ", dentro del primer minuto tras el envío");
        }
        return language.choose("Last push from Google: " + at + ", " + age(s.pushDelayS, language) + " after sending",
                "push ล่าสุดจาก Google: " + at + " มาถึงหลังส่ง " + age(s.pushDelayS, language),
                "Último push de Google: " + at + ", " + age(s.pushDelayS, language) + " después del envío");
    }

    /** A failed link in plain words, the technical detail in brackets. */
    static String linkProblem(String detail, AppLanguage.Language language) {
        String reason;
        if (detail.contains("UnknownHost") || detail.contains("Connect") || detail.contains("Timeout") || detail.contains("SSL")) {
            reason = language.choose("not opened, no internet", "เปิดไม่ได้เพราะเน็ตใช้ไม่ได้",
                    "no se abrió, sin internet");
        } else if (detail.contains("to another site")) {
            reason = language.choose("not opened, the link led elsewhere", "เปิดไม่ได้เพราะลิงก์พาไปที่อื่น",
                    "no se abrió, el enlace llevaba a otro sitio");
        } else if (detail.contains("404")) {
            reason = language.choose("not opened, the link was not ready", "เปิดไม่ได้เพราะลิงก์ยังไม่พร้อม",
                    "no se abrió, el enlace aún no estaba listo");
        } else {
            reason = language.choose("the link did not open", "เปิดลิงก์ไม่ได้", "el enlace no se abrió");
        }
        return detail.isEmpty() ? reason : reason + " (" + detail + ")";
    }

    static String networkName(String type, AppLanguage.Language language) {
        switch (type) {
            case "wifi": return "Wi-Fi";
            case "cellular": return language.choose("mobile data", "เน็ตมือถือ", "datos móviles");
            case "ethernet": return "Ethernet";
            case "bluetooth": return "Bluetooth";
            case "vpn": return "VPN";
            default: return language.choose("other", "อื่น", "otra");
        }
    }

    /** "5 min", "3 h", "2 days" (Thai: "5 นาที", "3 ชม.", "2 วัน"). */
    static String age(long seconds, AppLanguage.Language language) {
        long minutes = Math.max(0, seconds) / 60;
        if (minutes < 120) return language.choose(minutes + " min", minutes + " นาที", minutes + " min");
        long hours = minutes / 60;
        if (hours < 48) return language.choose(hours + " h", hours + " ชม.", hours + " h");
        long days = hours / 24;
        return language.choose(days + " days", days + " วัน", days == 1 ? "1 día" : days + " días");
    }

    /** "13:36" today, else "8 Nov 13:36" (Thai month names on a Thai system), in the head unit's time zone. */
    static String clock(long millis, long nowMs, TimeZone zone, AppLanguage.Language language) {
        Locale locale = language.isThai() ? new Locale("th", "TH")
                : language.isSpanish() ? new Locale("es", "ES") : Locale.UK;
        SimpleDateFormat day = new SimpleDateFormat("yyyyMMdd", Locale.ROOT);
        day.setTimeZone(zone);
        boolean today = day.format(new Date(millis)).equals(day.format(new Date(nowMs)));
        SimpleDateFormat format = new SimpleDateFormat(today ? "HH:mm" : "d MMM HH:mm", locale);
        format.setTimeZone(zone);
        return format.format(new Date(millis));
    }

    // The dialog.

    /** The Settings row's action: the checks off the main thread, then the dialog on the activity. */
    static void show(Context context, View container) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the Send to car status: " + context);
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
                // Opening the status also asks MicroG-RE to check its push connection (SendToCarPush).
                SendToCarPush.nudge(host.getApplicationContext(), "status");
                Snapshot snapshot;
                try {
                    snapshot = compute(host);
                    remember(snapshot);
                } catch (Throwable error) {
                    ReportLog.w(TAG, "status check failed", error);
                    snapshot = new Snapshot();
                    snapshot.checkFailed = true;
                }
                Snapshot shown = snapshot;
                Utils.runOnMainThread(() -> showDialog(host, container, shown));
            });
        } catch (RuntimeException error) {
            openingSince = 0;
            ReportLog.w(TAG, "Send to car status not started", error);
        }
    }

    private static void showDialog(Activity host, View container, Snapshot snapshot) {
        openingSince = 0;
        try {
            if (host.isFinishing() || host.isDestroyed()) return;
            AppLanguage.Language language = UiDensityPatch.language(host);
            StringBuilder message = new StringBuilder();
            for (String line : lines(snapshot, language, System.currentTimeMillis(), TimeZone.getDefault())) {
                if (message.length() > 0) message.append("\n\n");
                message.append(line);
            }
            M3.Builder builder = new M3.Builder(host);
            M3.Dialog dialog = builder.setTitle(CarName.getSettingsTitle(host))
                    .setView(content(host, builder.getContext(), builder.colors(), message, snapshot.switchedOn, language))
                    .setPositiveButton(language.choose("Close", "ปิด", "Cerrar"), null)
                    .setNegativeButton(language.choose("Car name", "ชื่อรถ", "Nombre del coche"),
                            (shown, which) -> CarName.showEditor(host, container))
                    .setNeutralButton(language.choose("Restart…", "เริ่มใหม่…", "Reiniciar…"), (shown, which) -> confirmRestart(host))
                    .create();
            dialog.show();
            openDialog = new WeakReference<>(dialog);
            openHost = new WeakReference<>(host);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "Send to car status not shown", error);
        }
    }

    // The switch above the checks, which are longer than the dialog; without it while Send to car is switched off.
    private static View content(Activity host, Context themed, M3.Colors colors, CharSequence message, boolean switchedOn,
                                AppLanguage.Language language) {
        LinearLayout content = new LinearLayout(themed);
        content.setOrientation(LinearLayout.VERTICAL);
        if (switchedOn) {
            content.addView(SendToCarStart.switchRow(host, themed, colors, language));
            LinearLayout.LayoutParams line = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    Math.max(1, M3.px(themed, 1)));
            line.setMargins(M3.px(themed, 24), M3.px(themed, 8), M3.px(themed, 24), M3.px(themed, 16));
            content.addView(M3.divider(themed, colors), line);
        }
        // As the builder's own message.
        TextView checks = M3.text(themed, 16, colors.onSurfaceVariant, false);
        checks.setText(message);
        checks.setLineSpacing(0, 1.2f);
        checks.setPadding(M3.px(themed, 24), 0, M3.px(themed, 24), M3.px(themed, 8));
        content.addView(checks);
        return content;
    }

    private static void confirmRestart(Activity host) {
        try {
            if (host.isFinishing() || host.isDestroyed()) return;
            AppLanguage.Language language = UiDensityPatch.language(host);
            new M3.Builder(host)
                    .setTitle(CarName.getSettingsTitle(host))
                    .setMessage(language.choose("Restart the app now? It sends the car name and registers for push again within about 20 s."
                            + " Active navigation stops.",
                            "เริ่มแอปใหม่ตอนนี้ไหม แอปจะส่งชื่อรถและลงทะเบียน push ใหม่ในราว 20 วินาที การนำทางที่กำลังทำงานจะหยุด",
                            "¿Reiniciar la app ahora? Enviará el nombre del coche y se registrará para push de nuevo en unos"
                            + " 20 s. La navegación activa se detiene."))
                    .setPositiveButton(language.choose("Restart", "เริ่มใหม่", "Reiniciar"), (dialog, which) -> {
                        ReportLog.i(TAG, "restarting for Send to car");
                        Utils.restartApp(host);
                    })
                    .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                    .show();
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "restart not offered", error);
        }
    }
}
