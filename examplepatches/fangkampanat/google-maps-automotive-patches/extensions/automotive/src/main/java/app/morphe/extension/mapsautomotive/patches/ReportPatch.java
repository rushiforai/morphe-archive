package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.BuildConfig;
import app.morphe.extension.shared.Utils;

/**
 * The problem report: the report screen ({@link ReportActivity}, "Report" and the app's name in the
 * launcher) and its row in Maps' Settings, after BYD battery. The user builds a report of the app's own state and logs
 * ({@link ReportBuilder}), sees all of it, and only Send queues it for the developer's server
 * ({@link ReportUploader}). The screen lists queued and sent reports with their IDs and deletes them,
 * and holds the feature switches and safe mode ({@link SafeMode}). The server URL and app key are set
 * when the bundle is built; a build without them has no send button.
 * <p>
 * After a crash, a notification leads to the screen and the next start shows a toast once; the row
 * says so until a report with the crash is queued. No dialog opens over the map, because the app may
 * restart while driving. The main process also watches its main thread ({@link MainWatchdog}), keeps
 * its own logcat lines from the start ({@link StartLogcat}) and looks for native crashes in the crash
 * log ({@link NativeCrashes}).
 */
@SuppressWarnings("unused")
public final class ReportPatch {
    static final String TAG = "MorpheReport";
    static final String URL = BuildConfig.MAPS_CAR_REPORT_URL, KEY = BuildConfig.MAPS_CAR_REPORT_KEY;
    /** The public repository (Gradle property projectUrl), shown at the top of the report screen. */
    private static final String PROJECT_URL = BuildConfig.MAPS_CAR_PROJECT_URL;
    /** The launcher alias the patch adds for {@link ReportActivity}. */
    private static final String LAUNCHER_ENTRY = "app.morphe.extension.mapsautomotive.patches.ReportLauncher";
    private static final long CRASH_TOAST_DELAY_MS = 8000;
    private static final String[] REDACTION_KEYS = {"coordinates", "map_links", "url_queries", "send_to_car_extras",
            "emails", "vins", "ip_addresses", "long_ids"};
    /** The report screen's label from the manifest, read once. */
    private static volatile String reportName;
    /** The open report screen's refresh, which a status dialog over it keeps running. */
    private static Runnable screenRefresh;
    /** The open report ID dialog's refresh, which the screen hands to the uploader again when it resumes. Main thread. */
    private static Runnable statusRefresh;
    /** The screen these belong to. */
    private static WeakReference<Activity> screenHost;
    /** Switches changed on the screen and not yet applied, so a refresh keeps them. */
    private static final Map<String, Boolean> pendingSwitches = new HashMap<>();

    private ReportPatch() {
    }

    static boolean configured() {
        return URL.startsWith("https://") && !KEY.isEmpty();
    }

    /**
     * From Application.onCreate (CrashLogPatch), in the main process: the uploader, the native crash
     * check, the main thread watchdog, the start log, the network and boot line and the start notices.
     */
    static void onAppStart(Context context) {
        try {
            if (!context.getPackageName().equals(Application.getProcessName())) return;
            if (configured()) ReportUploader.start(context);
            Utils.runOnBackgroundThread(() -> {
                try {
                    NativeCrashes.check(context, true);
                } finally {
                    HudCluster.onCrashesChecked(context);
                }
            });
            Utils.runOnBackgroundThread(() -> ReportDiagnostics.logStart(context));
            SendToCarStatus.refreshAfterStart(context);
            SendToCarPush.install(context);
            UpdateCheck.start(context);
            MainWatchdog.start();
            StartLogcat.start(context);
            Utils.runOnBackgroundThread(() -> setLauncherEntry(context));
            new Handler(Looper.getMainLooper()).postDelayed(() -> showStartNotice(context), CRASH_TOAST_DELAY_MS);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "problem report not started", error);
        }
    }

    /**
     * The report's launcher entry, off in the manifest and turned on here, except on DiLink 5: its
     * launcher shows one entry per app, showed this one instead of the app (issue #3) and keeps
     * what it read at install, so the entry must be off from the install. Maps' Settings row and the
     * crash notification still open the report there. Set at each start, so a later build can change it.
     * On a background thread, so any error is caught: the entry then keeps its state.
     */
    private static void setLauncherEntry(Context context) {
        try {
            boolean on = !BydBatteryPatch.tsAdapterCar();
            PackageManager manager = context.getPackageManager();
            ComponentName entry = new ComponentName(context, LAUNCHER_ENTRY);
            int state = on ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
            if (manager.getComponentEnabledSetting(entry) == state) return;
            manager.setComponentEnabledSetting(entry, state, PackageManager.DONT_KILL_APP);
            ReportLog.i(TAG, "Report launcher entry " + (on ? "on" : "off (TS car adapter, one entry per app)"));
        } catch (Throwable error) {
            ReportLog.w(TAG, "launcher entry not set", error);
        }
    }

    /**
     * Where the report screen opens from, for texts that send the user there: its launcher entry ("Report"
     * and the app's name the patch was given), or Maps' Settings row where the entry is off or its label
     * cannot be read.
     */
    static String reportPlace(Context context, AppLanguage.Language language) {
        if (!BydBatteryPatch.tsAdapterCar()) {
            String name = reportName(context);
            if (name != null) return name;
        }
        return language.choose("Settings > Report a problem", "การตั้งค่า > รายงานปัญหา", "Ajustes > Informar de un problema");
    }

    /** The report screen's label in the manifest, the same as its launcher entry's; null when unreadable. */
    static String reportName(Context context) {
        String name = reportName;
        if (name != null) return name;
        try {
            PackageManager manager = context.getPackageManager();
            CharSequence label = manager.getActivityInfo(new ComponentName(context, ReportActivity.class), 0).loadLabel(manager);
            if (label == null || label.length() == 0) return null;
            name = label.toString();
            reportName = name;
            return name;
        } catch (Throwable error) {
            ReportLog.w(TAG, "report label unreadable", error);
            return null;
        }
    }

    // One toast per start: safe mode ended by an update, safe mode, or the last crash (once).
    private static void showStartNotice(Context context) {
        try {
            AppLanguage.Language language = UiDensityPatch.language(context);
            String text = null;
            if (SafeMode.takeClearedByUpdate(context)) {
                text = language.choose("Updated: safe mode ended and the extra features are back on.",
                        "อัปเดตแล้ว ออกจาก safe mode และเปิดฟีเจอร์เสริมอีกครั้ง",
                        "Actualizado: el modo seguro terminó y las funciones extra vuelven a estar activas.");
            } else if (SafeMode.automatic()) {
                ReportStore.takeCrashToast(context);
                ReportNotice.safeMode(context);
                text = language.choose("Safe mode: extra features are off. See " + reportPlace(context, language) + ".",
                        "อยู่ใน safe mode ฟีเจอร์เสริมปิดอยู่ ดูที่ " + reportPlace(context, language),
                        "Modo seguro: las funciones extra están desactivadas. Consulta " + reportPlace(context, language) + ".");
            } else if (ReportStore.takeCrashToast(context)) {
                text = language.choose("The app closed unexpectedly last time. Open " + reportPlace(context, language) + " to send a report.",
                        "แอปปิดตัวผิดปกติครั้งก่อน ส่งรายงานได้ที่ " + reportPlace(context, language),
                        "La app se cerró inesperadamente la última vez. Abre " + reportPlace(context, language) + " para enviar un informe.");
            }
            if (text != null) Toast.makeText(context, text, Toast.LENGTH_LONG).show();
        } catch (Throwable error) {
            ReportLog.w(TAG, "start notice not shown", error);
        }
    }

    // Settings row. The patch adds it to Maps' Settings list, before About & help.

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Report a problem", "รายงานปัญหา", "Informar de un problema");
    }

    /** Injection point: the row subtitle. */
    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = UiDensityPatch.language(context);
        try {
            if (ReportStore.pendingCrash(context) != null && configured()) {
                return language.choose("New crash · tap to send a report", "มี crash ใหม่ · แตะเพื่อส่งรายงาน",
                        "Bloqueo nuevo · toca para enviar un informe");
            }
            int off = SafeMode.switchedOff();
            if (off > 0) {
                return language.choose(off + (off == 1 ? " feature" : " features") + " off · tap to see",
                        "ปิดฟีเจอร์อยู่ " + off + " รายการ · แตะเพื่อดู",
                        off + (off == 1 ? " función desactivada · toca para ver" : " funciones desactivadas · toca para ver"));
            }
            if (!configured()) return language.choose("Sending not set up · features on/off", "ส่งไม่ได้ใน build นี้ · เปิด/ปิดฟีเจอร์",
                    "Envío no configurado · funciones activadas/desactivadas");
            int queued = ReportStore.queuedCount(context);
            if (queued > 0) {
                return language.choose(queued + " waiting to send", "รอส่ง " + queued + " รายงาน",
                        queued == 1 ? "1 informe esperando envío" : queued + " informes esperando envío");
            }
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "report state unreadable", error);
        }
        return language.choose("Send logs · features on/off", "ส่งบันทึก · เปิด/ปิดฟีเจอร์",
                "Enviar registros · funciones activadas/desactivadas");
    }

    /** Injection point: the row's click action, which opens the report screen. */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> ReportActivity.open(context);
    }

    /** From ReportActivity: builds the screen on it and returns its refresh. */
    static Runnable attachScreen(Activity host) {
        AppLanguage.Language language = UiDensityPatch.language(host);
        Views views = new Views(host);
        LinearLayout content = views.vertical();
        content.setPadding(0, views.px(8), 0, views.px(24));
        ScrollView root = new ScrollView(host);
        root.addView(content);
        host.setContentView(root);
        pendingSwitches.clear();
        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            if (!host.isFinishing() && !host.isDestroyed()) fillScreen(host, views, content, language, refresh[0]);
        };
        screenRefresh = refresh[0];
        screenHost = new WeakReference<>(host);
        // A native crash since the last check shows as a new crash.
        Context app = host.getApplicationContext();
        Utils.runOnBackgroundThread(() -> {
            NativeCrashes.check(app, false);
            host.runOnUiThread(refresh[0]);
        });
        return refresh[0];
    }

    /** The uploader's listener while the screen shows: the report ID dialog over it, if open, then the screen. */
    static Runnable onUploadChange(Runnable screen) {
        return () -> {
            Runnable status = statusRefresh;
            if (status != null) status.run();
            if (screen != null) screen.run();
        };
    }

    /** Fills the open report screen again, if there is one in this process (its update row after a check). Main thread. */
    static void refreshScreen() {
        Runnable refresh = screenRefresh;
        if (refresh != null) refresh.run();
    }

    /** Whether a switch on the open screen differs from its stored state and waits for its restart. Main thread. */
    static boolean switchesChanged() {
        for (Map.Entry<String, Boolean> pending : pendingSwitches.entrySet()) {
            if (pending.getValue() != (!SafeMode.automatic() && SafeMode.switchOn(pending.getKey()))) return true;
        }
        return false;
    }

    /** Only for the screen that attached last: a screen opened again can attach before the old one is destroyed. */
    static void detachScreen(Activity host) {
        if (screenHost == null || screenHost.get() != host) return;
        screenHost = null;
        screenRefresh = null;
        statusRefresh = null;
        pendingSwitches.clear();
    }

    // The screen: safe mode, a new report, the queued, sent, failed and expired ones, the update and GitHub rows, then
    // the switches (the long list last).
    private static void fillScreen(Activity host, Views views, LinearLayout content, AppLanguage.Language language, Runnable refresh) {
        content.removeAllViews();
        Context app = host.getApplicationContext();
        SafeMode.refresh(app);
        if (SafeMode.automatic()) {
            TextView safeMode = views.text(17, views.accent, true);
            safeMode.setText(language.choose("Safe mode: extra features are off", "Safe mode: ฟีเจอร์เสริมปิดอยู่",
                    "Modo seguro: las funciones extra están desactivadas"));
            safeMode.setPadding(views.px(24), views.px(8), views.px(24), 0);
            content.addView(safeMode);
            SimpleDateFormat local = localFormat(language);
            content.addView(views.paragraph(language.choose(
                    "The app crashed twice within 10 minutes (" + local.format(new Date(SafeMode.automaticSince()))
                    + "). Send a report below, then turn features back on under \"Extra features\".",
                    "แอปเด้ง 2 ครั้งภายใน 10 นาที (" + local.format(new Date(SafeMode.automaticSince()))
                    + ") ส่งรายงานด้านล่าง แล้วเปิดฟีเจอร์กลับที่ \"ฟีเจอร์เสริม\"",
                    "La app se cerró dos veces en 10 minutos (" + local.format(new Date(SafeMode.automaticSince()))
                    + "). Envía un informe abajo y vuelve a activar las funciones en \"Funciones extra\".")));
            content.addView(views.divider());
        }
        List<ReportStore.Entry> entries = ReportStore.entries(app);
        if (!configured()) {
            content.addView(views.paragraph(language.choose(
                    "This build has no report server, so reports cannot be sent. Report the problem on GitHub with the link below.",
                    "Build นี้ไม่ได้ตั้งค่าเซิร์ฟเวอร์รายงาน จึงส่งไม่ได้ แจ้งปัญหาที่ GitHub ตามลิงก์ด้านล่างแทน",
                    "Esta compilación no tiene servidor de informes, así que no se pueden enviar. Informa del problema en GitHub con el enlace de abajo.")));
        } else {
            int queued = 0;
            for (ReportStore.Entry entry : entries) if (ReportStore.QUEUED.equals(entry.state)) queued++;
            boolean full = queued >= ReportStore.MAX_QUEUED;
            boolean crash = ReportStore.pendingCrash(app) != null;
            TextView create = views.action(language.choose("New report" + (crash ? " (with the new crash)" : ""),
                    "สร้างรายงานใหม่" + (crash ? " (รวม crash ใหม่)" : ""),
                    "Informe nuevo" + (crash ? " (con el bloqueo nuevo)" : "")));
            create.setEnabled(!full);
            create.setAlpha(full ? 0.5f : 1f);
            create.setOnClickListener(view -> startReport(host));
            content.addView(create);
            content.addView(views.paragraph(language.choose(
                    "Sends the app's logs to the patch developer. You see everything first and can delete it any time.",
                    "ส่งบันทึกของแอปให้ผู้พัฒนาแพตช์ ดูทั้งหมดได้ก่อนส่ง ลบได้ทุกเมื่อ",
                    "Envía los registros de la app al desarrollador del parche. Verás todo antes de enviarlo y puedes borrarlo cuando quieras.")));
            if (full) {
                content.addView(views.paragraph(language.choose(
                        ReportStore.MAX_QUEUED + " reports are waiting already. Delete a waiting one first.",
                        "รอส่งครบ " + ReportStore.MAX_QUEUED + " รายงานแล้ว ลบรายงานที่รอส่งก่อน",
                        "Ya hay " + ReportStore.MAX_QUEUED + " informes esperando envío. Borra uno primero.")));
            }
        }
        for (ReportStore.Entry entry : entries) {
            LinearLayout row = views.horizontal();
            row.setMinimumHeight(views.px(56));
            row.setPadding(views.px(24), views.px(4), views.px(8), views.px(4));
            LinearLayout texts = views.vertical();
            TextView title = views.text(16, views.primary, ReportStore.SENT.equals(entry.state));
            title.setText(stateText(entry, language));
            TextView sub = views.text(13, views.secondary, false);
            sub.setText(entryDetails(entry, language));
            texts.addView(title);
            texts.addView(sub);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            if (ReportStore.SENT.equals(entry.state) && entry.id != null) {
                // The QR code of this report's conversation page (a GitHub issue for an entry without a token), also
                // after its status dialog was closed.
                Button qr = new Button(views.themed, null, android.R.attr.buttonBarButtonStyle);
                qr.setText(language.choose("QR code", "แสดง QR", "Código QR"));
                qr.setOnClickListener(view -> showReportQr(host, entry, language));
                row.addView(qr, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            Button delete = new Button(views.themed, null, android.R.attr.buttonBarButtonStyle);
            delete.setText(language.choose("Delete", "ลบ", "Borrar"));
            delete.setOnClickListener(view -> confirmDelete(host, entry, language, refresh));
            row.addView(delete, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            content.addView(row);
        }
        content.addView(views.divider());
        addUpdateRow(host, views, content, language);
        addGitHubRow(host, views, content, language);
        addFeatures(host, views, content, language);
    }

    // The project's link, with a button for the QR code of a new issue.
    private static void addGitHubRow(Activity host, Views views, LinearLayout content, AppLanguage.Language language) {
        LinearLayout row = views.horizontal();
        row.setMinimumHeight(views.px(56));
        row.setPadding(views.px(24), views.px(4), views.px(8), views.px(4));
        LinearLayout texts = views.vertical();
        TextView title = views.text(16, views.primary, false);
        title.setText(language.choose("Source code and issues", "ซอร์สโค้ดและแจ้งปัญหา", "Código fuente e incidencias"));
        TextView link = views.text(13, views.secondary, false);
        link.setText(PROJECT_URL.replaceFirst("^https://", ""));
        texts.addView(title);
        texts.addView(link);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button qr = new Button(views.themed, null, android.R.attr.buttonBarButtonStyle);
        qr.setText(language.choose("QR code", "แสดง QR", "Código QR"));
        qr.setOnClickListener(view -> showGitHub(host, null, Utils.getPatchesReleaseVersion(), appVersion(host), language));
        row.addView(qr, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOnClickListener(view -> showGitHub(host, null, Utils.getPatchesReleaseVersion(), appVersion(host), language));
        content.addView(row);
    }

    /** Whether a newer version is released (UpdateCheck): its status, and its dialog on a tap. */
    private static void addUpdateRow(Activity host, Views views, LinearLayout content, AppLanguage.Language language) {
        LinearLayout row = views.horizontal();
        row.setMinimumHeight(views.px(56));
        row.setPadding(views.px(24), views.px(4), views.px(24), views.px(4));
        LinearLayout texts = views.vertical();
        TextView title = views.text(16, views.primary, false);
        title.setText(UpdateCheck.getSettingsTitle(host));
        TextView status = views.text(13, views.secondary, false);
        status.setText(UpdateCheck.getSettingsSummary(host));
        texts.addView(title);
        texts.addView(status);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TypedValue ripple = new TypedValue();
        if (views.themed.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            row.setBackgroundResource(ripple.resourceId);
        }
        row.setOnClickListener(view -> UpdateCheck.show(host, null));
        content.addView(row);
    }

    /** "Patches 0.1.5 · Google Maps 26.11.300005.E", this build's: the report screen's subtitle. */
    static String versions(Context context, AppLanguage.Language language) {
        return versionLine(Utils.getPatchesReleaseVersion(), appVersion(context), language);
    }

    private static String versionLine(String patches, String maps, AppLanguage.Language language) {
        return language.choose("Patches ", "แพตช์ ", "Parches ") + patches + " · Google Maps " + maps;
    }

    private static String appVersion(Context context) {
        try {
            String name = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            if (name != null && !name.isEmpty()) return name;
        } catch (Throwable error) {
            ReportLog.w(TAG, "app version unreadable", error);
        }
        return "unknown";
    }

    /**
     * Fills a field of the problem form for a new issue (its id in .github/ISSUE_TEMPLATE/problem.yml) when the
     * value is known; true if it did.
     */
    private static boolean field(StringBuilder url, String id, String value) {
        if (value == null || value.isEmpty() || "unknown".equals(value)) return false;
        try {
            url.append('&').append(id).append('=').append(URLEncoder.encode(value, "UTF-8"));
            return true;
        } catch (UnsupportedEncodingException impossible) {
            return false; // every Android has UTF-8
        }
    }

    /** The report server refuses this version's reports (ReportUploader.updateBeforeReport): update to [target] first. */
    private static void showUpdateFirst(Activity host, String target, AppLanguage.Language language) {
        new M3.Builder(host)
                .setTitle(language.choose("Update first", "อัปเดตก่อน", "Actualiza primero"))
                .setMessage(language.choose("This version can no longer send reports. Update to " + target + " first, then send the report.",
                        "เวอร์ชันนี้ส่งรายงานไม่ได้แล้ว อัปเดตเป็น " + target + " ก่อน แล้วค่อยส่งรายงาน",
                        "Esta versión ya no puede enviar informes. Actualiza a " + target + " primero y luego envía el informe."))
                .setPositiveButton(language.choose("Update", "อัปเดต", "Actualizar"), (dialog, which) -> UpdateCheck.show(host, null))
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
    }

    /** A sent report's QR code: its conversation page, or a GitHub issue for an entry without a token. */
    private static void showReportQr(Activity host, ReportStore.Entry entry, AppLanguage.Language language) {
        if (entry.deleteToken != null && configured()) showConversation(host, entry, language);
        else showGitHub(host, entry.id, entry.patchesVersion, entry.appVersion, language);
    }

    /** The report's conversation page on the report server: the report ID and its token (the delete token). */
    static String conversationUrl(String server, String id, String token, AppLanguage.Language language) {
        try {
            return server + "/c/" + URLEncoder.encode(id, "UTF-8") + "?k=" + URLEncoder.encode(token, "UTF-8")
                    + "&l=" + language.code();
        } catch (UnsupportedEncodingException impossible) {
            return null; // every Android has UTF-8
        }
    }

    /**
     * The QR code of the report's conversation page, for a phone to scan: there the reporter writes to the developer
     * and reads the replies. No notification comes, so the text says to open the page again. A browser on this device
     * gets a button too.
     */
    private static void showConversation(Activity host, ReportStore.Entry entry, AppLanguage.Language language) {
        String url = conversationUrl(URL, entry.id, entry.deleteToken, language);
        QrCode code = url == null ? null : QrCode.encode(url);
        if (code == null) {
            showGitHub(host, entry.id, entry.patchesVersion, entry.appVersion, language);
            return;
        }
        M3.Builder builder = new M3.Builder(host).setTitle(language.choose("Talk to the developer", "คุยกับผู้พัฒนา",
                "Hablar con el desarrollador"));
        Views views = new Views(builder.getContext());
        int screen = Math.min(host.getResources().getDisplayMetrics().widthPixels, host.getResources().getDisplayMetrics().heightPixels);
        QrLayout layout = QrLayout.of(host, views, Math.min(views.px(280), screen / 2));
        LinearLayout content = layout.sideBySide ? views.horizontal() : views.vertical();
        content.setPadding(views.px(24), views.px(8), views.px(24), views.px(8));
        ImageView image = new ImageView(views.themed);
        image.setImageBitmap(qrBitmap(code, layout.qrSide));
        image.setContentDescription(language.choose("QR code of this report's conversation page",
                "QR code ของหน้าคุยเรื่องรายงานนี้", "Código QR de la página de conversación de este informe"));
        LinearLayout.LayoutParams imageLayout = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        imageLayout.gravity = Gravity.CENTER_HORIZONTAL;
        content.addView(image, imageLayout);
        String text = language.choose(
                "Scan it with your phone to open this report's conversation page. Write to the developer and read the"
                + " replies there. You get no notification when the developer replies, so keep the link or scan this code again.",
                "สแกนด้วยมือถือ เพื่อเปิดหน้าคุยเรื่องรายงานนี้ เขียนถึงผู้พัฒนาและอ่านคำตอบได้ที่นั่น"
                + " ไม่มีการแจ้งเตือนเมื่อมีคำตอบ เก็บลิงก์ไว้หรือสแกน QR นี้อีกครั้งเพื่อดู",
                "Escanea con tu teléfono para abrir la página de conversación de este informe. Escribe al desarrollador y lee"
                + " las respuestas allí. No recibirás avisos cuando responda, así que guarda el enlace o vuelve a escanear este código.")
                + "\n\n" + language.choose("Report ID ", "รหัสรายงาน ", "ID del informe ") + entry.id
                + "\n" + URL.replaceFirst("^https://", "");
        TextView message = views.text(15, views.secondary, false);
        message.setLineSpacing(0, 1.2f);
        message.setText(text);
        if (layout.sideBySide) {
            message.setPadding(views.px(24), 0, 0, 0);
            content.addView(message, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        } else {
            message.setPadding(0, views.px(12), 0, 0);
            content.addView(message);
        }
        ScrollView root = new ScrollView(views.themed);
        root.addView(content);
        builder.setView(root).setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null);
        Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        boolean browser = hasBrowser(host, view);
        if (browser) builder.setNeutralButton(language.choose("Open in browser", "เปิดในเบราว์เซอร์", "Abrir en el navegador"),
                (dialog, which) -> openLink(host, view, language));
        ReportLog.i(TAG, "conversation dialog: QR version " + code.version + ", mask " + code.mask
                + (browser ? ", browser" : ", no browser") + ", " + layout.describe(views));
        layout.apply(builder.show());
    }

    /**
     * The QR code of a new GitHub issue (the report ID and versions filled in where known), for a phone to
     * scan: the head unit may have no browser, and a phone has the user's GitHub sign-in. A browser on this
     * device gets a button too. Beside the text in landscape, so the dialog stays low on a wide screen.
     * For a report, patches and maps are the versions it was made with (null in entries from older builds).
     */
    private static void showGitHub(Activity host, String reportId, String patches, String maps, AppLanguage.Language language) {
        String form = PROJECT_URL + "/issues/new?template=problem.yml";
        StringBuilder filledForm = new StringBuilder(form);
        boolean idFilled = field(filledForm, "report-id", reportId);
        boolean bundleFilled = field(filledForm, "bundle", patches);
        boolean mapsFilled = field(filledForm, "maps", maps);
        String url = filledForm.toString();
        QrCode code = QrCode.encode(url);
        if (code == null) {
            url = form; // too long for a version 10 code
            code = QrCode.encode(url);
            idFilled = bundleFilled = mapsFilled = false;
        }
        // Both, or the text does not say "versions".
        boolean versionsFilled = bundleFilled && mapsFilled;
        M3.Builder builder = new M3.Builder(host).setTitle(language.choose("Report on GitHub", "แจ้งปัญหาที่ GitHub",
                "Informar en GitHub"));
        Views views = new Views(builder.getContext());
        int screen = Math.min(host.getResources().getDisplayMetrics().widthPixels, host.getResources().getDisplayMetrics().heightPixels);
        QrLayout layout = QrLayout.of(host, views, Math.min(views.px(280), screen / 2));
        boolean landscape = layout.sideBySide;
        LinearLayout content = landscape ? views.horizontal() : views.vertical();
        content.setPadding(views.px(24), views.px(8), views.px(24), views.px(8));
        if (code != null) {
            ImageView image = new ImageView(views.themed);
            image.setImageBitmap(qrBitmap(code, layout.qrSide));
            image.setContentDescription(language.choose("QR code of a new issue", "QR code ของ issue ใหม่",
                    "Código QR de una incidencia nueva"));
            LinearLayout.LayoutParams imageLayout = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            imageLayout.gravity = Gravity.CENTER_HORIZONTAL;
            content.addView(image, imageLayout);
        }
        boolean both = idFilled && versionsFilled;
        String scan;
        if (language.isThai()) {
            scan = "สแกนด้วยมือถือ เพื่อเปิด issue ใหม่ที่ GitHub" + (idFilled || versionsFilled ? " ซึ่งกรอก" + (idFilled ? "รหัสรายงาน" : "")
                    + (both ? "และ" : "") + (versionsFilled ? "เวอร์ชัน" : "") + "ไว้ให้แล้ว" : "");
        } else if (language.isSpanish()) {
            scan = "Escanéalo con tu teléfono para abrir una incidencia nueva en GitHub" + (both
                    ? " con el ID del informe y las versiones ya rellenados"
                    : idFilled ? " con el ID del informe ya rellenado"
                    : versionsFilled ? " con las versiones ya rellenadas" : "");
        } else {
            scan = "Scan it with your phone to open a new GitHub issue" + (idFilled || versionsFilled ? " with " + (idFilled ? "the report ID" : "")
                    + (both ? " and " : "") + (versionsFilled ? "the versions" : "") + " filled in" : "");
        }
        StringBuilder text = new StringBuilder(language.isThai() ? scan : scan + ".");
        if (reportId == null && configured()) {
            text.append(language.choose(" Send a report first if you can. A sent report's QR code fills in its ID too.",
                    " ส่งรายงานก่อนถ้าทำได้ QR ของรายงานที่ส่งแล้วจะกรอกรหัสให้ด้วย",
                    " Envía un informe primero si puedes. El código QR de un informe enviado también rellena su ID."));
        }
        text.append("\n\n");
        if (reportId != null) text.append(language.choose("Report ID ", "รหัสรายงาน ", "ID del informe ")).append(reportId).append('\n');
        if (reportId != null && patches == null && maps == null) {
            // An entry from a build before 0.1.5 stored no versions.
            text.append(language.choose(
                    "This report is from an earlier build, so the versions are not filled in. Enter the ones you had when the"
                    + " problem happened, or the current ones under the screen's title if it still happens.",
                    "รายงานนี้มาจาก build ก่อนหน้า จึงไม่ได้กรอกเวอร์ชันไว้ ใส่เวอร์ชันที่ใช้ตอนเกิดปัญหา"
                    + " หรือเวอร์ชันปัจจุบันใต้ชื่อหน้าจอถ้ายังเกิดอยู่",
                    "Este informe es de una compilación anterior, así que las versiones no están rellenadas. Escribe las que"
                    + " tenías cuando ocurrió el problema, o las actuales bajo el título de la pantalla si sigue ocurriendo."));
        } else {
            text.append(versionLine(patches != null ? patches : "unknown", maps != null ? maps : "unknown", language));
        }
        text.append("\n\n").append(PROJECT_URL.replaceFirst("^https://", ""));
        TextView message = views.text(15, views.secondary, false);
        message.setLineSpacing(0, 1.2f);
        message.setText(text);
        if (landscape) {
            message.setPadding(views.px(24), 0, 0, 0);
            content.addView(message, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        } else {
            message.setPadding(0, views.px(12), 0, 0);
            content.addView(message);
        }
        ScrollView root = new ScrollView(views.themed);
        root.addView(content);
        builder.setView(root).setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null);
        Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        boolean browser = hasBrowser(host, view);
        if (browser) builder.setNeutralButton(language.choose("Open in browser", "เปิดในเบราว์เซอร์", "Abrir en el navegador"),
                (dialog, which) -> openLink(host, view, language));
        ReportLog.i(TAG, "GitHub dialog: " + (code == null ? "no QR code" : "QR version " + code.version + ", mask " + code.mask)
                + ", filled:" + (idFilled ? " report-id" : "") + (bundleFilled ? " bundle" : "") + (mapsFilled ? " maps" : "")
                + (idFilled || bundleFilled || mapsFilled ? "" : " none") + (browser ? ", browser" : ", no browser")
                + ", " + layout.describe(views));
        layout.apply(builder.show());
    }

    static boolean hasBrowser(Context context, Intent view) {
        try {
            return view.resolveActivity(context.getPackageManager()) != null;
        } catch (RuntimeException error) {
            return false;
        }
    }

    /** From a dialog with a QR code of the same link. */
    static void openLink(Activity host, Intent view, AppLanguage.Language language) {
        openLink(host, view, language.choose("No browser opened it. Scan the QR code instead.",
                "เปิดเบราว์เซอร์ไม่ได้ ใช้ QR code แทน", "Ningún navegador lo abrió. Escanea el código QR en su lugar."));
    }

    /** [failed]: what to say when nothing opens the link. */
    static void openLink(Activity host, Intent view, String failed) {
        try {
            host.startActivity(view);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "link not opened", error);
            Toast.makeText(host, failed, Toast.LENGTH_LONG).show();
        }
    }

    // Black on white with the four-module quiet zone, whole pixels per module and no density scaling, so it stays sharp.
    static Bitmap qrBitmap(QrCode code, int maxSide) {
        int modules = code.size + 8, scale = Math.max(1, maxSide / modules), side = modules * scale;
        int[] pixels = new int[side * side];
        Arrays.fill(pixels, Color.WHITE);
        for (int y = 0; y < code.size; y++) {
            for (int x = 0; x < code.size; x++) {
                if (!code.isDark(x, y)) continue;
                int left = (x + 4) * scale;
                for (int row = (y + 4) * scale; row < (y + 5) * scale; row++) {
                    Arrays.fill(pixels, row * side + left, row * side + left + scale, Color.BLACK);
                }
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(pixels, side, side, Bitmap.Config.ARGB_8888);
        bitmap.setDensity(Bitmap.DENSITY_NONE);
        return bitmap;
    }

    /**
     * A QR dialog's width and layout, from the window's width rather than the screen's orientation: a half screen is
     * still "landscape", but Maps gives a dialog there only about 320 dp, which left the text beside the code a few
     * letters wide (before 0.1.8). The width is the window's less 16 dp a side, at most 672 dp (840 px at Maps Car's
     * 200 dpi, the dialog's width on the full screen), so a half screen gets the full-screen layout. The code sits beside
     * the text only when 280 dp of text fit next to it; else it goes above the text, no wider than the dialog's inside.
     */
    static final class QrLayout {
        final int width, qrSide;
        final boolean sideBySide;

        private QrLayout(int width, int qrSide, boolean sideBySide) {
            this.width = width;
            this.qrSide = qrSide;
            this.sideBySide = sideBySide;
        }

        /** For a code of at most [wantedQr] px. */
        static QrLayout of(Activity host, Views views, int wantedQr) {
            int window = 0;
            try {
                window = host.getWindow().getDecorView().getWidth();
            } catch (RuntimeException error) {
                ReportLog.w(TAG, "window width unreadable", error);
            }
            if (window <= 0) window = host.getResources().getDisplayMetrics().widthPixels;
            int width = Math.max(Math.min(window - views.px(32), views.px(672)), Math.min(window, views.px(280)));
            // 24 dp of padding a side, 24 dp between the code and the text, 280 dp of text.
            boolean side = width >= wantedQr + views.px(24 + 24 + 24 + 280);
            int qr = side ? wantedQr : Math.max(views.px(120), Math.min(wantedQr, width - views.px(48)));
            return new QrLayout(width, qr, side);
        }

        /** After show(): the dialog's window takes the width. */
        void apply(M3.Dialog dialog) {
            try {
                Window window = dialog.getWindow();
                if (window != null) window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            } catch (RuntimeException error) {
                ReportLog.w(TAG, "dialog width not set", error);
            }
        }

        /** For the log: "672 dp, side by side" and the like. */
        String describe(Views views) {
            return Math.round(width / (views.px(100) / 100f)) + " dp, " + (sideBySide ? "side by side" : "code above the text");
        }
    }

    // The feature switches. They apply when the app starts again, so the screen restarts it.
    private static void addFeatures(Activity host, Views views, LinearLayout content, AppLanguage.Language language) {
        content.addView(views.divider());
        TextView heading = views.text(17, views.primary, true);
        heading.setText(language.choose("Extra features", "ฟีเจอร์เสริม", "Funciones extra"));
        heading.setPadding(views.px(24), views.px(8), views.px(24), 0);
        content.addView(heading);
        content.addView(views.paragraph(SafeMode.automatic()
                ? language.choose("Safe mode has turned every feature off. Choose the ones to turn on, then restart the app. "
                + "Two more crashes within 10 minutes bring safe mode back.",
                "Safe mode ปิดทุกฟีเจอร์อยู่ เลือกฟีเจอร์ที่จะเปิด แล้วเริ่มแอปใหม่ ถ้าเด้งอีก 2 ครั้งใน 10 นาที safe mode จะกลับมา",
                "El modo seguro ha desactivado todas las funciones. Elige las que quieras activar y reinicia la app. "
                + "Dos bloqueos más en 10 minutos volverán a activar el modo seguro.")
                : language.choose("Turn off a feature you suspect, then restart the app below.",
                "ปิดฟีเจอร์ที่สงสัย แล้วกดเริ่มแอปใหม่ด้านล่าง",
                "Desactiva una función que sospeches y reinicia la app abajo.")));
        List<M3.Switch> switches = new ArrayList<>();
        for (String feature : SafeMode.FEATURES) {
            if (!SafeMode.included(feature)) continue;
            LinearLayout row = views.horizontal();
            row.setMinimumHeight(views.px(56));
            row.setPadding(views.px(24), views.px(4), views.px(16), views.px(4));
            LinearLayout texts = views.vertical();
            TextView title = views.text(16, views.primary, false);
            title.setText(featureName(feature, language));
            TextView sub = views.text(13, views.secondary, false);
            sub.setText(language.choose("Off: ", "ปิด: ", "Desactivada: ") + featureOff(feature, language));
            texts.addView(title);
            texts.addView(sub);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            M3.Switch toggle = views.toggle();
            toggle.setTag(feature);
            // In safe mode every feature is off, and the switches show that; the user turns on the ones to try.
            Boolean pending = pendingSwitches.get(feature);
            toggle.setChecked(pending != null ? pending : !SafeMode.automatic() && SafeMode.switchOn(feature));
            toggle.setOnCheckedChangeListener((button, checked) -> pendingSwitches.put(feature, checked));
            row.setOnClickListener(view -> toggle.toggle());
            row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            content.addView(row);
            switches.add(toggle);
        }
        TextView allOn = views.action(language.choose("Select all features", "เลือกเปิดทุกฟีเจอร์", "Seleccionar todas las funciones"));
        allOn.setOnClickListener(view -> {
            for (M3.Switch toggle : switches) toggle.setChecked(true);
        });
        content.addView(allOn);
        TextView restart = views.action(language.choose("Restart the app with these features", "เริ่มแอปใหม่ด้วยฟีเจอร์ที่เลือก",
                "Reiniciar la app con estas funciones"));
        restart.setOnClickListener(view -> {
            Map<String, Boolean> chosen = new HashMap<>();
            for (M3.Switch toggle : switches) chosen.put((String) toggle.getTag(), toggle.isChecked());
            new M3.Builder(host)
                    .setTitle(language.choose("Restart the app?", "เริ่มแอปใหม่?", "¿Reiniciar la app?"))
                    .setMessage(language.choose("The app closes and opens again with the chosen features. Active navigation stops.",
                            "แอปจะปิดแล้วเปิดใหม่ด้วยฟีเจอร์ที่เลือก การนำทางที่กำลังทำงานจะหยุด",
                            "La app se cerrará y abrirá de nuevo con las funciones elegidas. La navegación activa se detendrá."))
                    .setPositiveButton(language.choose("Restart", "เริ่มใหม่", "Reiniciar"), (dialog, which) -> {
                        if (SafeMode.apply(host.getApplicationContext(), chosen)) {
                            pendingSwitches.clear();
                            SafeMode.restartMaps(host);
                        } else {
                            message(host, language.choose("The switches could not be saved. Try again.",
                                    "บันทึกการตั้งค่าไม่ได้ ลองอีกครั้ง", "No se pudieron guardar los cambios. Inténtalo de nuevo."));
                        }
                    })
                    .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                    .show();
        });
        content.addView(restart);
    }

    private static String featureName(String feature, AppLanguage.Language language) {
        switch (feature) {
            case SafeMode.UI_DENSITY: return language.choose("Display size", "ขนาดการแสดงผล", "Tamaño de pantalla");
            case SafeMode.LANGUAGE: return language.choose("Language", "ภาษา", "Idioma");
            case SafeMode.DRIVER_SIDE: return language.choose("Driver side", "ฝั่งพวงมาลัย", "Lado del conductor");
            case SafeMode.COLOR_SCHEME: return language.choose("Day/night colors", "สีกลางวัน/กลางคืน", "Colores de día/noche");
            case SafeMode.CLUSTER_SATELLITE: return language.choose("Satellite on the cluster map", "ดาวเทียมบนแผนที่หน้าปัด",
                    "Satélite en el mapa del cuadro");
            case SafeMode.BUILDINGS_3D: return language.choose("3D buildings", "อาคาร 3 มิติ (3D buildings)", "Edificios 3D");
            case SafeMode.SPEED_LIMITS: return language.choose("Speed limits", "ป้ายจำกัดความเร็ว", "Límites de velocidad");
            case SafeMode.HOME_WORK: return language.choose("Home and Work shortcuts", "ปุ่มบ้านและที่ทำงาน",
                    "Accesos directos Casa y Trabajo");
            case SafeMode.SEARCH_CARD_COLLAPSED: return language.choose("Search card starts collapsed", "การ์ดค้นหาเริ่มแบบย่อ",
                    "Tarjeta de búsqueda contraída");
            case SafeMode.ZOOM_BUTTONS: return language.choose("Hide zoom buttons", "ซ่อนปุ่มซูม", "Ocultar botones de zoom");
            case SafeMode.VEHICLE_ICON: return language.choose("Vehicle icon", "ไอคอนรถ", "Icono de vehículo");
            case SafeMode.TRAFFIC_DELAY: return language.choose("Traffic delay and trip bar", "เวลาที่รถติดเพิ่มและแถบการเดินทาง",
                    "Retraso del tráfico y barra del viaje");
            case SafeMode.FLOATING_MAPS: return language.choose("Floating window", "หน้าต่างลอย", "Ventana flotante");
            case SafeMode.MUSIC_CARD: return language.choose("Music card", "การ์ดเพลง", "Tarjeta de música");
            case SafeMode.HUD_CLUSTER: return language.choose("HUD and instrument cluster", "HUD และหน้าปัดรถ",
                    "HUD y cuadro de instrumentos");
            case SafeMode.BYD_BATTERY: return language.choose("BYD battery", "แบตเตอรี่ BYD", "Batería BYD");
            case SafeMode.DC_CHARGING: return language.choose("DC charging times for this car", "เวลาชาร์จ DC ตามรถ",
                    "Tiempos de carga DC para este coche");
            case SafeMode.ARRIVAL_BAND: return language.choose("Steady battery on arrival", "เลขแบตตอนถึงไม่แกว่ง",
                    "Batería al llegar estable");
            case SafeMode.BATTERY_ICON: return language.choose("Battery icon", "ไอคอนแบตเตอรี่", "Icono de batería");
            case SafeMode.CHARGING_DETAILS: return language.choose("Charging networks and station details", "เครือข่ายและข้อมูลตู้ชาร์จ",
                    "Redes de carga y detalles de estaciones");
            case SafeMode.SEND_TO_CAR: return language.choose("Send to car", "ส่งไปยังรถ", "Enviar al coche");
            case SafeMode.MAPS_ACCOUNT: return language.choose("Google account switch", "เลือกบัญชี Google",
                    "Cambio de cuenta de Google");
            case SafeMode.LOCATION_LOCKOUT_DELAY: return language.choose("BYD location flicker fix", "แก้ตำแหน่งกะพริบของ BYD",
                    "Corrección del parpadeo de ubicación de BYD");
            case SafeMode.GPS_INTERVAL: return language.choose("BYD GPS interval", "ขอ GPS ทุก 500 ms บน BYD",
                    "Intervalo de GPS de BYD");
            case SafeMode.MOTION_SENSORS: return language.choose("BYD motion sensors", "เซนเซอร์การเคลื่อนที่ของ BYD",
                    "Sensores de movimiento de BYD");
            case SafeMode.WHEEL_SPEED: return language.choose("BYD speed for Maps", "ความเร็วรถ BYD ให้ Maps",
                    "Velocidad de BYD para Maps");
            case SafeMode.SMOOTH_ARROW: return language.choose("Smooth arrow", "ลูกศรไม่กระตุกถอยหลัง", "Flecha suave");
            case SafeMode.EVEN_MOTION: return language.choose("Even map motion", "แผนที่ขยับสม่ำเสมอ", "Movimiento uniforme del mapa");
            case SafeMode.STUCK_POSITION: return language.choose("Stuck position fix", "แก้ตำแหน่งค้างผิดที่",
                    "Corrección de posición atascada");
            case SafeMode.TUNNEL_ARROW: return language.choose("Tunnel arrow", "ลูกศรปกติในอุโมงค์", "Flecha en túneles");
            case SafeMode.TUNNEL_RHYTHM: return language.choose("Tunnel rhythm", "ตำแหน่งทุกวินาทีในอุโมงค์", "Ritmo en túneles");
            case SafeMode.PIPELINE_PRIORITY: return language.choose("Position priority", "ให้ตำแหน่งได้ CPU ก่อน",
                    "Prioridad de posición");
            case SafeMode.LOCATION_KEEPER: return language.choose("Location in the background", "ตำแหน่งเมื่อแอปอื่นบัง Maps",
                    "Ubicación en segundo plano");
            case SafeMode.BYD_NAVIGATION_VOLUME: return language.choose("BYD navigation volume and Voice volume",
                    "ระดับเสียงนำทางของ BYD และความดังเสียงนำทาง", "Volumen de navegación de BYD y Volumen de la voz");
            case SafeMode.NAVIGATION_SPEECH: return language.choose("Navigation speech (head unit voice)", "เสียงนำทางจากเครื่องในรถ (TTS)",
                    "Voz de navegación (voz de la unidad)");
            case SafeMode.TTS_WARMUP: return language.choose("Voice guidance warm-up (TTS)", "เตรียมเสียงนำทางล่วงหน้า (TTS)",
                    "Calentamiento de voz (TTS)");
            case SafeMode.WINDOW_REFRESH: return language.choose("Split-screen layout refresh", "ปรับเลย์เอาต์เมื่อแบ่งจอ",
                    "Actualizar diseño en pantalla dividida");
            default: return language.choose("Extra rows in Settings", "แถวเสริมใน Settings", "Filas extra en Ajustes");
        }
    }

    private static String featureOff(String feature, AppLanguage.Language language) {
        switch (feature) {
            case SafeMode.UI_DENSITY: return language.choose("the system density", "ใช้ขนาดของระบบ", "la densidad del sistema");
            case SafeMode.LANGUAGE: return language.choose("the system language", "ใช้ภาษาของระบบ", "el idioma del sistema");
            case SafeMode.DRIVER_SIDE: return language.choose("Maps picks the cards' side", "Maps เลือกฝั่งการ์ดเอง",
                    "Maps elige el lado de las tarjetas");
            case SafeMode.COLOR_SCHEME: return language.choose("Maps' colors", "ใช้สีของ Maps", "los colores de Maps");
            case SafeMode.CLUSTER_SATELLITE: return language.choose("no satellite on the cluster map", "แผนที่หน้าปัดไม่แสดงดาวเทียม",
                    "sin satélite en el mapa del cuadro");
            case SafeMode.BUILDINGS_3D: return language.choose("no 3D buildings in the map layers", "ชั้นแผนที่ไม่มีอาคาร 3 มิติ",
                    "sin edificios 3D en las capas del mapa");
            case SafeMode.SPEED_LIMITS: return language.choose("the speed limit shows only in guidance or where Google turns it on",
                    "ป้ายจำกัดความเร็วขึ้นเฉพาะตอนนำทาง หรือที่ Google เปิดให้",
                    "el límite de velocidad solo aparece en navegación o donde Google lo activa");
            case SafeMode.HOME_WORK: return language.choose("the icons under the search box are Maps' categories",
                    "ไอคอนใต้ช่องค้นหาเป็นหมวดของ Maps",
                    "los iconos bajo el buscador son las categorías de Maps");
            case SafeMode.SEARCH_CARD_COLLAPSED: return language.choose("the search card opens expanded", "การ์ดค้นหาเปิดแบบเต็ม",
                    "la tarjeta de búsqueda se abre expandida");
            case SafeMode.ZOOM_BUTTONS: return language.choose("the + and − zoom buttons show beside the map",
                    "ปุ่มซูม + และ − แสดงข้างแผนที่", "los botones + y − de zoom aparecen junto al mapa");
            case SafeMode.VEHICLE_ICON: return language.choose("the map always shows the arrow", "แผนที่ใช้ลูกศรเสมอ",
                    "el mapa siempre muestra la flecha");
            case SafeMode.TRAFFIC_DELAY: return language.choose("no (+N min) after the travel time, trip bar or waits on the route line",
                    "ไม่มี (+N นาที) หลังเวลาเดินทาง แถบการเดินทาง และสีจุดรอบนเส้นนำทาง",
                    "sin (+N min) tras el tiempo de viaje, barra del viaje ni esperas en la ruta");
            case SafeMode.FLOATING_MAPS: return language.choose("no Maps window when another app covers Maps",
                    "ไม่มีหน้าต่าง Maps เมื่อแอปอื่นบัง", "sin ventana de Maps cuando otra app cubre Maps");
            case SafeMode.MUSIC_CARD: return language.choose("no music card on the map", "ไม่มีการ์ดเพลงบนแผนที่",
                    "sin tarjeta de música en el mapa");
            case SafeMode.HUD_CLUSTER: return language.choose("no Maps guidance on the HUD and the instrument cluster",
                    "HUD และหน้าปัดรถไม่แสดงการนำทางของ Maps",
                    "sin indicaciones de Maps en el HUD y el cuadro de instrumentos");
            case SafeMode.BYD_BATTERY: return language.choose("no battery for Maps, no EV screens", "ไม่ส่งแบตเตอรี่ให้ Maps ไม่มีหน้าจอ EV",
                    "sin batería para Maps, sin pantallas EV");
            case SafeMode.DC_CHARGING: return language.choose("Maps times charging stops as before, no DC charge is learned",
                    "Maps คิดเวลาชาร์จแบบเดิม ไม่เรียนรู้การชาร์จ DC",
                    "Maps calcula las paradas de carga como antes; no aprende cargas DC");
            case SafeMode.ARRIVAL_BAND: return language.choose("the battery on arrival moves with every Maps estimate, as before",
                    "เลขแบตตอนถึงขยับตาม Maps ทุกครั้งเหมือนเดิม",
                    "la batería al llegar cambia con cada estimación de Maps, como antes");
            case SafeMode.BATTERY_ICON: return language.choose("the battery on arrival shows Maps' icon and the map shows no speed",
                    "แบตเมื่อไปถึงแสดงด้วยไอคอนของ Maps และไม่มีความเร็วบนแผนที่",
                    "la batería al llegar muestra el icono de Maps y el mapa no muestra velocidad");
            case SafeMode.CHARGING_DETAILS: return language.choose("charging stations show only what Google turns on for this car",
                    "ตู้ชาร์จแสดงเท่าที่ Google เปิดให้รถคันนี้",
                    "las estaciones de carga muestran solo lo que Google activa para este coche");
            case SafeMode.SEND_TO_CAR: return language.choose("trips from the phone do not arrive, and phone Maps shows Maps' car name",
                    "รับทริปจากมือถือไม่ได้ และมือถือเห็นชื่อรถของ Maps",
                    "los viajes del teléfono no llegan y Maps del teléfono muestra el nombre de coche de Maps");
            case SafeMode.MAPS_ACCOUNT: return language.choose("Maps uses the first account in Morphe MicroG",
                    "Maps ใช้บัญชีแรกใน Morphe MicroG", "Maps usa la primera cuenta en Morphe MicroG");
            case SafeMode.LOCATION_LOCKOUT_DELAY: return language.choose("the location lockout flashes when GPS drops",
                    "หน้าจอตำแหน่งปิดกะพริบเมื่อ GPS หลุด", "el bloqueo de ubicación parpadea cuando se pierde el GPS");
            case SafeMode.GPS_INTERVAL: return language.choose("Maps asks for GPS every 100 ms", "Maps ขอ GPS ทุก 100 ms",
                    "Maps pide GPS cada 100 ms");
            case SafeMode.MOTION_SENSORS: return language.choose("Maps uses none of the car's motion sensors",
                    "Maps ไม่ใช้เซนเซอร์การเคลื่อนที่ของรถ", "Maps no usa los sensores de movimiento del coche");
            case SafeMode.WHEEL_SPEED: return language.choose("Maps gets no speed from the car", "Maps ไม่ได้รับความเร็วจากรถ",
                    "Maps no recibe velocidad del coche");
            case SafeMode.SMOOTH_ARROW: return language.choose("the arrow may jump back when positions arrive late",
                    "ลูกศรอาจกระตุกถอยหลังเมื่อตำแหน่งมาช้า", "la flecha puede retroceder cuando llegan posiciones tarde");
            case SafeMode.EVEN_MOTION: return language.choose("the map may move less evenly", "แผนที่อาจขยับไม่สม่ำเสมอ",
                    "el mapa puede moverse de forma menos uniforme");
            case SafeMode.STUCK_POSITION: return language.choose("parked, the position may stay at an old place until Maps is reopened",
                    "ตอนจอด ตำแหน่งอาจค้างอยู่ที่เก่าจนกว่าจะเปิด Maps ใหม่",
                    "aparcado, la posición puede quedarse en un lugar antiguo hasta reabrir Maps");
            case SafeMode.TUNNEL_ARROW: return language.choose("in tunnels the arrow turns grey and Maps searches for GPS",
                    "ในอุโมงค์ลูกศรเป็นสีเทาและ Maps ค้นหา GPS",
                    "en túneles la flecha se vuelve gris y Maps busca GPS");
            case SafeMode.TUNNEL_RHYTHM: return language.choose("in tunnels the arrow moves every 1.5-2 s",
                    "ในอุโมงค์ลูกศรขยับทุก 1.5–2 วินาที", "en túneles la flecha se mueve cada 1,5–2 s");
            case SafeMode.PIPELINE_PRIORITY: return language.choose("the arrow may fall behind the car on a busy head unit",
                    "ลูกศรอาจช้ากว่ารถเมื่อเครื่องทำงานหนัก", "la flecha puede quedarse atrás en una unidad ocupada");
            case SafeMode.LOCATION_KEEPER: return language.choose("GPS may stop while another app covers Maps",
                    "GPS อาจหยุดเมื่อแอปอื่นบัง Maps", "el GPS puede detenerse mientras otra app cubre Maps");
            case SafeMode.BYD_NAVIGATION_VOLUME: return language.choose("voice guidance follows the media volume, at 100%",
                    "เสียงนำทางใช้ระดับเสียงเพลง และดัง 100%", "la voz de navegación sigue el volumen multimedia, al 100%");
            case SafeMode.NAVIGATION_SPEECH: return language.choose("without Google's online voice, street names may be missing",
                    "ถ้าเสียงออนไลน์ของ Google ใช้ไม่ได้ อาจไม่มีชื่อถนน",
                    "sin la voz en línea de Google pueden faltar nombres de calles");
            case SafeMode.TTS_WARMUP: return language.choose("the first prompt may use the canned voice",
                    "เสียงนำทางแรกอาจเป็นเสียงสำรอง", "el primer aviso puede usar la voz pregrabada");
            case SafeMode.WINDOW_REFRESH: return language.choose("cards may stay too large after a split-screen change",
                    "การ์ดอาจใหญ่เกินหลังแบ่งจอ",
                    "las tarjetas pueden quedar demasiado grandes tras cambiar a pantalla dividida");
            default: return language.choose("Maps' Settings without the extra rows", "Settings ของ Maps ไม่มีแถวเสริม",
                    "Ajustes de Maps sin las filas extra");
        }
    }

    private static String stateText(ReportStore.Entry entry, AppLanguage.Language language) {
        switch (entry.state) {
            case ReportStore.SENT:
                return language.choose("Sent · ", "ส่งแล้ว · ", "Enviado · ") + entry.id;
            case ReportStore.QUEUED:
                if (entry.error == null) return language.choose("Waiting to send", "รอส่ง", "Esperando envío");
                if ("network".equals(entry.error)) return language.choose("Waiting to send (no internet)", "รอส่ง (ไม่มีอินเทอร์เน็ต)",
                        "Esperando envío (sin internet)");
                return language.choose("Waiting to send (retried automatically · " + entry.error + ")",
                        "รอส่ง (ลองใหม่อัตโนมัติ · " + entry.error + ")",
                        "Esperando envío (reintento automático · " + entry.error + ")");
            case ReportStore.EXPIRED:
                return language.choose("Expired, not sent", "หมดอายุ ไม่ได้ส่ง", "Caducado, no enviado");
            default:
                if ("bad_key".equals(entry.error) || "schema_unsupported".equals(entry.error)) {
                    return language.choose("Not sent · update the app to send reports", "ส่งไม่ได้ · อัปเดตแอปเพื่อส่งรายงาน",
                            "No enviado · actualiza la app para enviar informes");
                }
                if ("too_large".equals(entry.error)) return language.choose("Not sent · too large, make a new report",
                        "ส่งไม่ได้ · ใหญ่เกิน สร้างรายงานใหม่", "No enviado · demasiado grande, crea un informe nuevo");
                return language.choose("Not sent (" + entry.error + ")", "ส่งไม่ได้ (" + entry.error + ")", "No enviado (" + entry.error + ")");
        }
    }

    // A time on this screen: "6 Nov 13:40", Thai month names in Thai. From the language in use, not the process's
    // default locale, which a configuration change in this process sets back to the system's.
    private static SimpleDateFormat localFormat(AppLanguage.Language language) {
        Locale locale = language.isThai() ? new Locale("th", "TH")
                : language.isSpanish() ? new Locale("es", "ES") : Locale.UK;
        return new SimpleDateFormat("d MMM HH:mm", locale);
    }

    private static String entryDetails(ReportStore.Entry entry, AppLanguage.Language language) {
        SimpleDateFormat local = localFormat(language);
        String text = language.choose("Made ", "สร้าง ", "Creado ") + local.format(new Date(entry.created));
        long expires = ReportBuilder.parseUtc(entry.expiresAt);
        if (ReportStore.SENT.equals(entry.state) && expires != Long.MAX_VALUE) {
            text += language.choose(" · deleted automatically ", " · ลบอัตโนมัติ ", " · se borra automáticamente ")
                    + local.format(new Date(expires));
        }
        return text;
    }

    private static void confirmDelete(Activity host, ReportStore.Entry entry, AppLanguage.Language language, Runnable refresh) {
        boolean sent = ReportStore.SENT.equals(entry.state);
        new M3.Builder(host)
                .setDestructive()
                .setTitle(language.choose("Delete the report?", "ลบรายงาน?", "¿Borrar el informe?"))
                .setMessage(sent
                        ? language.choose("Deletes report " + entry.id + " from the server and this list.",
                        "ลบรายงาน " + entry.id + " จากเซิร์ฟเวอร์และจากรายการนี้",
                        "Borra el informe " + entry.id + " del servidor y de esta lista.")
                        : language.choose("Deletes it from this device. It is not on the server.",
                        "ลบออกจากเครื่องนี้ รายงานนี้ไม่ได้อยู่บนเซิร์ฟเวอร์",
                        "Lo borra de este dispositivo. No está en el servidor."))
                .setPositiveButton(language.choose("Delete", "ลบ", "Borrar"), (dialog, which) ->
                        ReportUploader.delete(host.getApplicationContext(), entry, (deleted, error) -> {
                            if (!deleted && !host.isFinishing()) {
                                Toast.makeText(host, language.choose("Not deleted (" + error + "), try again later",
                                        "ลบไม่ได้ (" + error + ") ลองใหม่ภายหลัง",
                                        "No se borró (" + error + "), inténtalo más tarde"), Toast.LENGTH_LONG).show();
                            }
                            refresh.run();
                        }))
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
    }

    // Building, off the main thread, then the preview.
    private static void startReport(Activity host) {
        AppLanguage.Language language = UiDensityPatch.language(host);
        // The report screen is not Maps' window: the window state comes from the main process (ReportBuilder).
        ReportBuilder.Screen screen = new ReportBuilder.Screen();
        M3.Dialog progress = new M3.Builder(host)
                .setTitle(getSettingsTitle(host))
                .setMessage(language.choose("Collecting the report…", "กำลังรวบรวมข้อมูล…", "Recopilando el informe…"))
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
        Context app = host.getApplicationContext();
        Utils.runOnBackgroundThread(() -> {
            // The server first: a version it refuses gets "Update first" before the user writes anything.
            String update = ReportUploader.updateBeforeReport();
            ReportBuilder.Draft built = null;
            Throwable failure = null;
            if (update == null) {
                try {
                    built = ReportBuilder.build(app, screen);
                } catch (Throwable error) {
                    failure = error;
                }
            }
            ReportBuilder.Draft draft = built;
            Throwable error = failure;
            host.runOnUiThread(() -> {
                if (!progress.isShowing() || host.isFinishing() || host.isDestroyed()) return;
                progress.dismiss();
                if (update != null) {
                    showUpdateFirst(host, update, language);
                    return;
                }
                if (draft == null) {
                    ReportLog.w(TAG, "report not built", error);
                    message(host, language.choose("The report could not be made. Try again.", "สร้างรายงานไม่ได้ ลองอีกครั้ง",
                            "No se pudo crear el informe. Inténtalo de nuevo."));
                    return;
                }
                showPreview(host, draft, language);
            });
        });
    }

    private static void showPreview(Activity host, ReportBuilder.Draft draft, AppLanguage.Language language) {
        M3.Builder builder = new M3.Builder(host).setTitle(language.choose("Review the report", "ตรวจรายงานก่อนส่ง",
                "Revisar el informe"));
        Views views = new Views(builder.getContext());
        LinearLayout content = views.vertical();
        content.setPadding(0, views.px(4), 0, views.px(8));
        ScrollView root = new ScrollView(views.themed);
        root.addView(content);
        // The comment first: it is the one thing only the user can add. The container takes the first focus, so the
        // keyboard stays down until the box is tapped.
        content.setFocusableInTouchMode(true);
        EditText comment = new EditText(views.themed);
        // An outlined M3 field; the text 16 sp, as the screen's paragraphs.
        M3.field(comment, views.colors);
        comment.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        comment.setGravity(Gravity.TOP | Gravity.START);
        comment.setHint(language.choose("What happened, and when? (optional)",
                "อธิบายปัญหา (ไม่บังคับ) เช่น ทำอะไรอยู่ เกิดอะไรขึ้น ตอนกี่โมง",
                "¿Qué pasó y cuándo? (opcional)"));
        comment.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        comment.setMinLines(2);
        comment.setMaxLines(6);
        comment.setFilters(new InputFilter[]{new InputFilter.LengthFilter(ReportBuilder.MAX_COMMENT_CHARS)});
        LinearLayout.LayoutParams commentLayout = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        commentLayout.setMargins(views.px(24), views.px(8), views.px(24), views.px(4));
        content.addView(comment, commentLayout);

        TextView summary = views.paragraph("");
        summary.setText(summary(draft.report, language));
        summary.setTextColor(views.primary);
        content.addView(summary);

        JSONObject logs = draft.logs();
        JSONArray lines = logs == null ? new JSONArray() : logs.optJSONArray("lines");
        int count = lines == null ? 0 : lines.length(), dropped = logs == null ? 0 : logs.optInt("dropped");
        TextView logRow = views.action(language.choose(
                count + " log lines" + (dropped > 0 ? " (" + dropped + " older left out)" : "") + " · view",
                "บันทึก " + count + " บรรทัด" + (dropped > 0 ? " (ตัดที่เก่ากว่าออก " + dropped + ")" : "") + " · ดู",
                (count == 1 ? "1 línea de registro" : count + " líneas de registro")
                        + (dropped > 0 ? " (se omitieron " + dropped + (dropped == 1 ? " más antigua" : " más antiguas") + ")" : "")
                        + " · ver"));
        logRow.setOnClickListener(view -> showLines(host, language.choose("Logs to send", "บันทึกที่จะส่ง", "Registros que se enviarán"),
                strings(lines), language));
        content.addView(logRow);

        JSONObject mainLogcat = logs == null ? null : logs.optJSONObject("main_logcat");
        if (mainLogcat != null) {
            JSONArray systemLines = mainLogcat.optJSONArray("lines");
            int systemCount = systemLines == null ? 0 : systemLines.length();
            boolean now = "running".equals(mainLogcat.optString("source"));
            TextView systemRow = views.action(language.choose(
                    "App system log: " + systemCount + " lines" + (now ? " (now)" : " (from its last start)") + " · view",
                    "log ระบบของแอป " + systemCount + " บรรทัด" + (now ? " (ตอนนี้)" : " (ตอนเริ่มครั้งล่าสุด)") + " · ดู",
                    "Registro del sistema de la app: " + systemCount + (systemCount == 1 ? " línea" : " líneas")
                            + (now ? " (ahora)" : " (desde el último inicio)") + " · ver"));
            systemRow.setOnClickListener(view -> showLines(host, language.choose(
                            "App system log (warnings and errors)", "log ระบบของแอป (คำเตือนและข้อผิดพลาด)",
                            "Registro del sistema de la app (avisos y errores)"),
                    strings(systemLines), language));
            content.addView(systemRow);
        }

        JSONArray exits = draft.report.optJSONArray("exits");
        if (exits != null && exits.length() > 0) {
            int exitCount = exits.length();
            TextView exitRow = views.action(language.choose(
                    "Why the app closed: " + exitCount + " entries" + " · view",
                    "เหตุที่ปิดครั้งล่าสุด " + exitCount + " รายการ" + " · ดู",
                    "Por qué se cerró la app: " + exitCount + (exitCount == 1 ? " entrada" : " entradas") + " · ver"));
            exitRow.setOnClickListener(view -> showLines(host, language.choose("Why the app closed", "เหตุที่แอปปิด",
                    "Por qué se cerró la app"), exitLines(exits), language));
            content.addView(exitRow);
        }

        JSONArray crashes = draft.crashes();
        if (crashes == null || crashes.length() == 0) {
            content.addView(views.paragraph(language.choose("No crash files", "ไม่มีไฟล์ crash", "No hay archivos de bloqueo")));
        } else {
            for (int i = 0; i < crashes.length(); i++) {
                JSONObject crash = crashes.optJSONObject(i);
                if (crash == null) continue;
                String name = crash.optString("file_name");
                JSONArray logcat = crash.optJSONArray("logcat");
                int logcatLines = logcat == null ? 0 : logcat.length();
                TextView crashRow = views.action(language.choose(
                        "Crash file: " + name
                                + (logcatLines == 0 ? "" : " + " + logcatLines + " system log lines") + " · view",
                        "ไฟล์ crash: " + name
                                + (logcatLines == 0 ? "" : " + log ระบบ " + logcatLines + " บรรทัด") + " · ดู",
                        "Archivo de bloqueo: " + name
                                + (logcatLines == 0 ? "" : " + " + logcatLines + (logcatLines == 1 ? " línea" : " líneas")
                                + " del registro del sistema") + " · ver"));
                crashRow.setOnClickListener(view -> {
                    List<String> shown = new ArrayList<>(Arrays.asList(crash.optString("text").split("\n")));
                    if (logcatLines > 0) {
                        shown.add("");
                        shown.add(language.choose("--- this process's system log (warnings and errors) ---",
                                "--- log ระบบของ process นี้ (คำเตือนและข้อผิดพลาด) ---",
                                "--- registro del sistema de este proceso (avisos y errores) ---"));
                        shown.addAll(strings(logcat));
                    }
                    showLines(host, name, shown, language);
                });
                content.addView(crashRow);
            }
        }

        content.addView(views.paragraph(redactionText(draft.redactor.counts(), language)));

        content.addView(views.divider());
        content.addView(views.paragraph(consentText(host, language)));

        builder.setView(root)
                .setPositiveButton(language.choose("Send", "ส่ง", "Enviar"), null)
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .setNeutralButton(language.choose("View all data", "ดูข้อมูลทั้งหมด", "Ver todos los datos"), null);
        M3.Dialog dialog = builder.create();
        dialog.setOnShowListener(shown -> {
            // These buttons keep the preview open.
            dialog.getButton(M3.Dialog.BUTTON_NEUTRAL).setOnClickListener(view -> showLines(host, language.choose(
                            "Data to send (comment and consent added at Send)",
                            "ข้อมูลที่จะส่ง (ข้อความและการยินยอมเพิ่มตอนกดส่ง)",
                            "Datos que se enviarán (comentario y consentimiento se añaden al pulsar Enviar)"),
                    jsonLines(draft.report), language));
            Button send = dialog.getButton(M3.Dialog.BUTTON_POSITIVE);
            send.setOnClickListener(view -> send(host, dialog, send, draft, comment.getText().toString(), language));
        });
        dialog.show();
    }

    private static CharSequence summary(JSONObject report, AppLanguage.Language language) {
        SpannableStringBuilder text = new SpannableStringBuilder();
        JSONObject app = object(report, "app"), device = object(report, "device"), byd = report.optJSONObject("byd"),
                battery = object(report, "battery"), ui = object(report, "ui"), window = object(ui, "window");
        line(text, language.choose("App", "แอป", "App"),
                app.optString("version_name") + language.choose(" · patches ", " · แพตช์ ", " · parches ") + app.optString("patches_version"));
        line(text, language.choose("Device", "อุปกรณ์", "Dispositivo"), device.optString("manufacturer") + " " + device.optString("model")
                + " · Android " + device.optString("android_release"));
        line(text, language.choose("BYD car", "รถ BYD", "Coche BYD"), byd == null
                ? language.choose("not a BYD", "ไม่ใช่รถ BYD", "no es un BYD")
                : byd.isNull("model_id") ? language.choose("model id unreadable", "อ่านรหัสรุ่นไม่ได้", "no se pudo leer el id de modelo")
                : language.choose("model id ", "รหัสรุ่น ", "id de modelo ") + byd.optInt("model_id") + ("tested".equals(byd.optString("model_support"))
                ? language.choose(" · tested", " · ทดสอบแล้ว", " · probado") : "reported".equals(byd.optString("model_support"))
                ? language.choose(" · reported working", " · มีรายงานว่าใช้ได้", " · funciona según usuarios")
                : language.choose(" · untested", " · ยังไม่ได้ทดสอบ", " · sin probar")));
        String batteryText = report.isNull("battery") ? "–"
                : !battery.optBoolean("enabled") ? language.choose("off", "ปิด", "desactivado")
                : object(battery, "hybrid").optBoolean("on") ? language.choose("on · hybrid, levels only",
                "เปิด · รถไฮบริด แสดงเฉพาะระดับ", "activado · híbrido, solo niveles")
                : !battery.optBoolean("active") ? language.choose("on · no BYD vehicle system", "เปิด · ไม่พบระบบรถ BYD",
                "activado · sin sistema de vehículo BYD")
                : battery.isNull("soc") ? language.choose("on · waiting for data", "เปิด · รอข้อมูล", "activado · esperando datos")
                : String.format(Locale.ROOT, language.choose("on · battery %.0f%%", "เปิด · แบต %.0f%%", "activado · batería %.0f%%"),
                battery.optDouble("soc"));
        line(text, language.choose("BYD battery", "แบตเตอรี่ BYD", "Batería BYD"), batteryText);
        String screen = window.isNull("decor_width_px") ? "–" : window.optInt("decor_width_px") + "×" + window.optInt("decor_height_px");
        if (window.optBoolean("multi_window")) screen += language.choose(" · split screen", " · แบ่งจอ", " · pantalla dividida");
        if (!ui.isNull("density_applied_dpi")) screen += " · " + ui.optInt("density_applied_dpi") + " dpi";
        line(text, language.choose("Window", "หน้าจอ", "Ventana"), screen);
        JSONObject safeMode = object(report, "safe_mode"), features = object(safeMode, "features");
        StringBuilder off = new StringBuilder();
        for (Iterator<String> keys = features.keys(); keys.hasNext(); ) {
            String feature = keys.next();
            if (features.optBoolean(feature, true)) continue;
            if (off.length() > 0) off.append(", ");
            off.append(featureName(feature, language));
        }
        line(text, language.choose("Features off", "ฟีเจอร์ที่ปิด", "Funciones desactivadas"),
                (safeMode.optBoolean("automatic") ? "safe mode · " : "")
                + (off.length() == 0 ? language.choose("none", "ไม่มี", "ninguna") : off));
        return text;
    }

    private static String redactionText(Map<String, Integer> counts, AppLanguage.Language language) {
        StringBuilder text = new StringBuilder();
        for (String key : REDACTION_KEYS) {
            Integer count = counts.get(key);
            if (count == null || count == 0) continue;
            if (text.length() > 0) text.append(" · ");
            text.append(redactionName(key, language)).append(' ').append(count);
        }
        if (text.length() == 0) return language.choose(
                "No locations, map links, e-mail addresses, VINs, IP addresses or long ID numbers to remove.",
                "ไม่พบตำแหน่ง ลิงก์แผนที่ อีเมล VIN IP หรือเลขรหัสยาวที่ต้องลบ",
                "No hay ubicaciones, enlaces de mapas, direcciones de correo, VIN, direcciones IP ni números de ID largos que eliminar.");
        return language.choose("Removed on this device: ", "ลบออกบนเครื่องนี้แล้ว: ", "Eliminado en este dispositivo: ") + text;
    }

    private static String redactionName(String key, AppLanguage.Language language) {
        switch (key) {
            case "coordinates": return language.choose("coordinates", "พิกัด", "coordenadas");
            case "map_links": return language.choose("map links", "ลิงก์แผนที่", "enlaces de mapas");
            case "url_queries": return language.choose("URL queries", "ค่าใน URL", "consultas de URL");
            case "send_to_car_extras": return language.choose("Send to car data", "ข้อมูล Send to car", "datos de Enviar al coche");
            case "emails": return language.choose("e-mail addresses", "อีเมล", "direcciones de correo");
            case "vins": return "VIN";
            case "long_ids": return language.choose("long ID numbers", "เลขรหัสยาว", "números de ID largos");
            default: return "IP";
        }
    }

    /**
     * The consent text, version 13: version 12 plus the music apps that are open or played last and whether they play, and the
     * car's navigation and media volume. Version 12: version
     * 11 plus the fuel level and range and what the car runs on. Version 11: version
     * 10 plus the older MicroG-RE among the other apps. Version 10: version 9 plus the features Google turns on or off in Maps. Version 9: version 8 plus the setup state for Send to car (battery optimization of the app
     * and MicroG-RE, the push token count and the newest one's age, the network type and whether it reaches the
     * internet, the boot and sleep time). Version 8: version 7
     * (headlight state) plus the BYD battery's drive summaries and Maps'
     * battery-on-arrival forecasts. Version 6 dropped the app's name, which a patch option now sets: "the app", the
     * patch developer, Google Maps as the other app, and the report screen's actual name.
     */
    private static CharSequence consentText(Context context, AppLanguage.Language language) {
        SpannableStringBuilder text = new SpannableStringBuilder();
        String heading = language.choose("Send a problem report to the patch developer",
                "ส่งรายงานปัญหาให้ผู้พัฒนาแพตช์", "Enviar un informe de problema al desarrollador del parche");
        text.append(heading);
        text.setSpan(new StyleSpan(Typeface.BOLD), 0, heading.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.append('\n').append(language.choose(
                "Sent: app and patch versions, device and Android version, memory page size, the car platform (Android"
                + " Automotive, car SDKs, system libraries), BYD model id and head unit software version, BYD battery"
                + " with drive summaries (times, distance, speeds, energy, temperatures, climb), Maps' battery-on-arrival forecasts"
                + " (with the distance and time left), A/C state, battery current, voltage and power, and the car's split of the trip energy,"
                + " the fuel level and range, what the car runs on (electric, hybrid or fuel),"
                + " headlight and window state, the car's navigation and media volume, the extra features' settings, which Maps features Google turned on or off, other apps that may interfere (Google Maps, Google Play"
                + " services, the older MicroG-RE), which music apps are open, chosen for the card or played last and whether they play (no song names),"
                + " whether the app and Morphe MicroG are exempt from battery optimization, how many push tokens the app"
                + " holds and how old the newest is (not the tokens), the network type and whether it reaches the internet (no"
                + " Wi-Fi name or IP address), when the head unit booted and how long it slept, the app's own logs from the last 3 days at most, the warning and error lines the app's main"
                + " process wrote to the system log (Google's Maps code included, even without a crash), crash files (if"
                + " any) with the same lines from the crashed process, why the app's processes last closed (Android 11"
                + " and newer), and your"
                + " comment.\n"
                + "Locations, coordinates, map links, e-mail addresses, VINs, IP addresses and long ID numbers were removed"
                + " on this device before the preview above.\n"
                + "Used only to fix this app. Stored on Cloudflare (possibly outside Thailand) for 14 days, then deleted"
                + " automatically. Your IP address is not stored with the report.\n"
                + "Delete it any time in " + reportPlace(context, language) + ", or send the report ID through the project's"
                + " GitHub Issues.\n"
                + "Tap \"Send\" to agree.",
                "ข้อมูลที่ส่ง: รุ่นแอปและแพตช์ รุ่นอุปกรณ์และ Android ขนาด memory page ระบบรถของเครื่อง (Android Automotive,"
                + " SDK ของรถ, system library) รหัสรุ่นและเวอร์ชันซอฟต์แวร์ของรถ BYD สถานะ BYD battery พร้อมสรุปการขับ (เวลา ระยะทาง ความเร็ว พลังงาน อุณหภูมิ ทางขึ้นลง)"
                + " ค่าแบตเมื่อถึงที่ Maps ทำนายระหว่างนำทาง (พร้อมระยะทางและเวลาที่เหลือ) สถานะแอร์ กระแส แรงดันและกำลังไฟของแบต และสัดส่วนพลังงานของทริปจากรถ"
                + " ระดับน้ำมันและระยะที่วิ่งได้ด้วยน้ำมัน ชนิดพลังงานของรถ (ไฟฟ้า ไฮบริด หรือน้ำมัน)"
                + " ไฟหน้า หน้าจอ ระดับเสียงนำทางและเสียงเพลงของรถ"
                + " การตั้งค่าฟีเจอร์เสริม ฟีเจอร์ของ Maps ที่ Google เปิดหรือปิดไว้ แอปที่อาจรบกวน (Google Maps, Google Play services, MicroG-RE ตัวเก่า)"
                + " แอปเพลงที่เปิดอยู่ ที่เลือกไว้ให้การ์ด หรือที่เล่นล่าสุด และกำลังเล่นหรือไม่ (ไม่มีชื่อเพลง)"
                + " การยกเว้นการประหยัดแบตของแอปและ Morphe MicroG จำนวน push token ของแอปและอายุของอันล่าสุด (ไม่ส่งตัว token)"
                + " ประเภทเครือข่ายและการเข้าถึงอินเทอร์เน็ต (ไม่มีชื่อ Wi-Fi หรือ IP) เวลาบูตและเวลาที่เครื่องหลับ บันทึกการทำงานของแอป"
                + " ย้อนหลังไม่เกิน 3 วัน บรรทัดคำเตือนและข้อผิดพลาดใน log ระบบของ process หลักของแอป (รวมของโค้ด Maps"
                + " ของ Google แม้ไม่ crash) ไฟล์ crash (ถ้ามี) พร้อมบรรทัดแบบเดียวกันของ process ที่ crash เหตุที่ process ของแอป"
                + " ปิดครั้งล่าสุด (Android 11 ขึ้นไป) และข้อความที่คุณพิมพ์\n"
                + "ตำแหน่ง พิกัด ลิงก์แผนที่ อีเมล VIN IP และเลขรหัสยาว ถูกลบออกบนเครื่องนี้แล้วก่อนแสดงด้านบน\n"
                + "ใช้เพื่อแก้ปัญหาของแอปนี้เท่านั้น เก็บบน Cloudflare (อาจประมวลผลนอกประเทศไทย) 14 วันแล้วลบอัตโนมัติ"
                + " ไม่บันทึก IP ไว้กับรายงาน\n"
                + "ลบรายงานได้ทุกเมื่อที่ " + reportPlace(context, language) + " หรือแจ้งรหัสรายงานที่ GitHub Issues ของโปรเจกต์\n"
                + "กด \"ส่ง\" เพื่อยินยอม",
                "Se envía: versiones de la app y del parche, modelo del dispositivo y versión de Android, tamaño de página de"
                + " memoria, la plataforma del coche (Android Automotive, SDK del coche, bibliotecas del sistema), id del"
                + " modelo BYD y versión del software de la unidad, la batería BYD con resúmenes de conducción (tiempos,"
                + " distancia, velocidades, energía, temperaturas, subida), las previsiones de batería al llegar de Maps"
                + " (con la distancia y el tiempo restantes), estado del A/C, corriente, voltaje y potencia de la batería,"
                + " y el reparto del consumo del viaje en el coche, el nivel de combustible y la autonomía, el tipo de"
                + " energía del coche (eléctrico, híbrido o combustible), el estado de los faros y de la ventana de la app, el volumen de"
                + " navegación y multimedia del coche, los ajustes"
                + " de las funciones extra, qué funciones de Maps activó o desactivó Google, otras apps que puedan"
                + " interferir (Google Maps, Google Play services, el MicroG-RE anterior), qué apps de música están"
                + " abiertas, cuál elegiste para la tarjeta o cuál fue la última que sonó, y si están reproduciendo (sin nombres de canciones), si la app y Morphe MicroG están"
                + " exentos de la optimización de batería, cuántos tokens de push guarda la app y cuánto tiempo tiene el"
                + " más nuevo (no los tokens), el tipo de red y si llega a internet (sin nombre de Wi-Fi ni dirección IP),"
                + " cuándo arrancó la unidad y cuánto durmió, los registros de la app de los últimos 3 días como máximo,"
                + " las líneas de aviso y error que el proceso principal de la app escribió en el registro del sistema"
                + " (incluido el código de Maps de Google, aunque no haya bloqueo), archivos de bloqueo (si los hay) con"
                + " las mismas líneas del proceso bloqueado, por qué se cerraron por última vez los procesos de la app"
                + " (Android 11 y versiones posteriores), y tu comentario.\n"
                + "Las ubicaciones, coordenadas, enlaces de mapas, direcciones de correo, VIN, direcciones IP y números de"
                + " ID largos se eliminaron en este dispositivo antes de mostrar la vista previa de arriba.\n"
                + "El informe se usa solo para corregir esta app. Se guarda en Cloudflare (posiblemente fuera de Tailandia) 14 días"
                + " y luego se borra automáticamente. Tu dirección IP no se guarda con el informe.\n"
                + "Puedes borrarlo en cualquier momento en " + reportPlace(context, language) + ", o enviar el ID del"
                + " informe en los GitHub Issues del proyecto.\n"
                + "Toca \"Enviar\" para aceptar."));
        return text;
    }

    // Send: the final body off the main thread, then the queue and the status.
    private static void send(Activity host, M3.Dialog preview, Button button, ReportBuilder.Draft draft, String comment, AppLanguage.Language language) {
        button.setEnabled(false);
        Context app = host.getApplicationContext();
        Utils.runOnBackgroundThread(() -> {
            ReportStore.Entry queued = null;
            String problem;
            try {
                byte[] body = ReportBuilder.finish(draft, comment, language);
                if (body == null) {
                    problem = language.choose("The report is too large even without its logs. Shorten the comment and try again.",
                            "รายงานใหญ่เกินแม้ตัดบันทึกออกแล้ว ลดข้อความแล้วลองอีกครั้ง",
                            "El informe es demasiado grande incluso sin registros. Acorta el comentario e inténtalo de nuevo.");
                } else {
                    JSONObject appInfo = object(draft.report, "app");
                    queued = ReportStore.enqueue(app, body, draft.crash, text(appInfo, "patches_version"), text(appInfo, "version_name"));
                    problem = queued != null ? null : language.choose(
                            "The report could not be saved, or " + ReportStore.MAX_QUEUED + " reports are waiting already.",
                            "บันทึกรายงานไม่ได้ หรือรอส่งครบ " + ReportStore.MAX_QUEUED + " รายงานแล้ว",
                            "No se pudo guardar el informe o ya hay " + ReportStore.MAX_QUEUED + " informes esperando envío.");
                }
            } catch (JSONException | RuntimeException error) {
                ReportLog.w(TAG, "report not finished", error);
                problem = language.choose("The report could not be made. Try again.", "สร้างรายงานไม่ได้ ลองอีกครั้ง",
                        "No se pudo crear el informe. Inténtalo de nuevo.");
            }
            ReportStore.Entry entry = queued;
            String failure = problem;
            host.runOnUiThread(() -> {
                if (entry == null) {
                    button.setEnabled(true);
                    if (!host.isFinishing()) message(host, failure);
                    return;
                }
                ReportStore.markCrashSeen(app, draft.crash);
                ReportNotice.cancel(app);
                ReportLog.i(TAG, "report queued (" + entry.bytes + " bytes" + (draft.crash != null ? ", after a crash" : "") + ")");
                preview.dismiss();
                ReportUploader.kick();
                if (!host.isFinishing()) showStatus(host, entry.key, language);
            });
        });
    }

    // Sending, then the report ID in large text and a button for the QR code of its conversation page.
    private static void showStatus(Activity host, String key, AppLanguage.Language language) {
        M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
        Views views = new Views(builder.getContext());
        LinearLayout content = views.vertical();
        content.setPadding(views.px(24), views.px(8), views.px(24), views.px(8));
        TextView status = views.text(17, views.primary, false);
        TextView id = views.text(34, views.accent, true);
        id.setTextIsSelectable(true);
        id.setPadding(0, views.px(8), 0, views.px(8));
        TextView note = views.text(14, views.secondary, false);
        note.setLineSpacing(0, 1.2f);
        content.addView(status);
        content.addView(id);
        content.addView(note);
        builder.setView(content).setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null)
                .setNeutralButton(language.choose("QR code to talk", "QR สำหรับคุยกับผู้พัฒนา", "Código QR para hablar"), null);
        M3.Dialog dialog = builder.create();
        // Creates the buttons now, so the QR button is hidden or shown before the first frame.
        dialog.create();
        Context app = host.getApplicationContext();
        // The sent entry with its ID, for the QR button.
        ReportStore.Entry[] sentEntry = new ReportStore.Entry[1];
        Button qr = dialog.getButton(M3.Dialog.BUTTON_NEUTRAL);
        // Its own listener keeps the status open under the QR code.
        if (qr != null) qr.setOnClickListener(view -> {
            ReportStore.Entry shown = sentEntry[0];
            if (shown != null) showReportQr(host, shown, language);
        });
        Runnable refresh = () -> {
            ReportStore.Entry entry = null;
            for (ReportStore.Entry candidate : ReportStore.entries(app)) if (candidate.key.equals(key)) entry = candidate;
            boolean sent = entry != null && ReportStore.SENT.equals(entry.state);
            sentEntry[0] = sent && entry.id != null ? entry : null;
            id.setVisibility(sent ? View.VISIBLE : View.GONE);
            if (qr != null) qr.setVisibility(sentEntry[0] != null ? View.VISIBLE : View.GONE);
            if (entry == null) {
                status.setText(language.choose("The report was deleted.", "ลบรายงานแล้ว", "El informe se borró."));
                note.setText("");
            } else if (sent) {
                status.setText(language.choose("Sent · report ID", "ส่งแล้ว · รหัสรายงาน", "Enviado · ID del informe"));
                id.setText(entry.id);
                note.setText(entry.deleteToken != null
                        ? language.choose("To add details or read the developer's reply, tap QR code to talk and scan it with your phone."
                        + " The server deletes the report 14 days after its last message.",
                        "อยากเล่าเพิ่มหรืออ่านคำตอบของผู้พัฒนา กด QR สำหรับคุยกับผู้พัฒนา แล้วสแกนด้วยมือถือ"
                        + " รายงานลบอัตโนมัติ 14 วันหลังข้อความล่าสุด",
                        "Para añadir detalles o leer la respuesta del desarrollador, toca Código QR para hablar y escanéalo con"
                        + " tu teléfono. El servidor borra el informe 14 días después de su último mensaje.")
                        : language.choose("Tap QR code to talk and scan it with your phone to open a GitHub issue with this ID filled in."
                        + " The report is deleted automatically after 14 days.",
                        "กด QR สำหรับคุยกับผู้พัฒนา แล้วสแกนด้วยมือถือ จะได้ issue ที่ GitHub ที่กรอกรหัสนี้ไว้ให้"
                        + " รายงานลบอัตโนมัติใน 14 วัน",
                        "Toca Código QR para hablar y escanéalo con tu teléfono para abrir una incidencia en GitHub con este"
                        + " ID ya rellenado. El informe se borra automáticamente a los 14 días."));
            } else if (ReportStore.QUEUED.equals(entry.state)) {
                status.setText(entry.attempts == 0 ? language.choose("Sending…", "กำลังส่ง…", "Enviando…") : stateText(entry, language));
                note.setText(language.choose("The app sends it when it has internet while it is open. You can close this.",
                        "แอปส่งเองเมื่อมีอินเทอร์เน็ตขณะเปิดแอปอยู่ ปิดหน้าต่างนี้ได้",
                        "La app lo envía cuando tiene internet mientras está abierta. Puedes cerrar esto."));
            } else {
                status.setText(stateText(entry, language));
                note.setText("");
            }
        };
        // The screen below keeps refreshing too, and alone again once this closes. statusRefresh keeps this one
        // refreshing after the screen pauses and resumes (ReportActivity.onResume).
        Runnable screen = screenRefresh;
        dialog.setOnShowListener(shown -> {
            statusRefresh = refresh;
            // The listener first, so a send that ends in between still refreshes this.
            ReportUploader.setListener(onUploadChange(screen));
            refresh.run();
        });
        dialog.setOnDismissListener(dismissed -> {
            if (statusRefresh == refresh) statusRefresh = null;
            ReportUploader.setListener(screen);
        });
        refresh.run();
        dialog.show();
    }

    // A long text, one list row per line, so thousands of lines scroll smoothly.
    private static void showLines(Activity host, String title, List<String> lines, AppLanguage.Language language) {
        M3.Builder builder = new M3.Builder(host).setTitle(title);
        Views views = new Views(builder.getContext());
        ListView list = new ListView(views.themed);
        list.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return lines.size();
            }

            @Override
            public Object getItem(int position) {
                return lines.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView row = convertView instanceof TextView ? (TextView) convertView : views.text(12, views.primary, false);
                if (convertView == null) {
                    row.setTypeface(Typeface.MONOSPACE);
                    row.setPadding(views.px(16), views.px(2), views.px(16), views.px(2));
                }
                row.setText(lines.get(position));
                return row;
            }
        });
        builder.setView(list).setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null).show();
    }

    private static void message(Activity host, String text) {
        new M3.Builder(host).setTitle(getSettingsTitle(host)).setMessage(text)
                .setPositiveButton(UiDensityPatch.language(host).choose("OK", "ตกลง", "Aceptar"), null).show();
    }

    private static List<String> jsonLines(JSONObject report) {
        try {
            return Arrays.asList(report.toString(2).split("\n"));
        } catch (JSONException error) {
            return Arrays.asList(report.toString());
        }
    }

    private static List<String> strings(JSONArray array) {
        List<String> list = new ArrayList<>();
        if (array != null) for (int i = 0; i < array.length(); i++) list.add(array.optString(i));
        return list;
    }

    // One line per exit, then its description and an ANR's main thread, indented.
    private static List<String> exitLines(JSONArray exits) {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < exits.length(); i++) {
            JSONObject exit = exits.optJSONObject(i);
            if (exit == null) continue;
            list.add(exit.optString("at") + " " + exit.optString("process") + " " + exit.optString("reason")
                    + " · status " + exit.optInt("status") + " · importance " + exit.optInt("importance"));
            if (!exit.isNull("description")) list.add("  " + exit.optString("description"));
            for (String line : strings(exit.optJSONArray("trace"))) list.add("  " + line);
        }
        return list;
    }

    private static String text(JSONObject json, String name) {
        return json.isNull(name) ? null : json.optString(name, null);
    }

    private static JSONObject object(JSONObject parent, String name) {
        JSONObject value = parent == null ? null : parent.optJSONObject(name);
        return value != null ? value : new JSONObject();
    }

    private static void line(SpannableStringBuilder text, String label, String value) {
        int start = text.length();
        text.append(label).append(": ");
        text.setSpan(new StyleSpan(Typeface.BOLD), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.append(value).append('\n');
    }

    /**
     * Views in Material 3 (M3) and Maps' night or day colors, sized for a head unit at arm's length. [primary]
     * and [secondary] are the text colors, [accent] the scheme's primary.
     */
    static final class Views {
        final Context themed;
        final M3.Colors colors;
        final int primary, secondary, accent;

        Views(Context themed) {
            this.themed = themed;
            colors = M3.colors(themed);
            primary = colors.onSurface;
            secondary = colors.onSurfaceVariant;
            accent = colors.primary;
        }

        // [medium] is M3's medium weight (the old bold).
        TextView text(int sp, int color, boolean medium) {
            return M3.text(themed, sp, color, medium);
        }

        TextView paragraph(CharSequence value) {
            TextView view = text(15, secondary, false);
            view.setText(value);
            view.setLineSpacing(0, 1.2f);
            view.setPadding(px(24), px(8), px(24), px(4));
            return view;
        }

        /** A tappable line in the accent color, 48 dp high. */
        TextView action(String value) {
            TextView view = text(16, accent, true);
            view.setText(value);
            view.setMinHeight(px(48));
            view.setGravity(Gravity.CENTER_VERTICAL);
            view.setPadding(px(24), 0, px(24), 0);
            M3.selectable(view, colors);
            return view;
        }

        View divider() {
            View divider = M3.divider(themed, colors);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, px(1)));
            params.setMargins(0, px(8), 0, px(8));
            divider.setLayoutParams(params);
            return divider;
        }

        /** The M3 switch in these colors. */
        M3.Switch toggle() {
            return new M3.Switch(themed, colors);
        }

        LinearLayout vertical() {
            LinearLayout layout = new LinearLayout(themed);
            layout.setOrientation(LinearLayout.VERTICAL);
            return layout;
        }

        LinearLayout horizontal() {
            LinearLayout layout = new LinearLayout(themed);
            layout.setOrientation(LinearLayout.HORIZONTAL);
            layout.setGravity(Gravity.CENTER_VERTICAL);
            return layout;
        }

        int px(int dp) {
            return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, themed.getResources().getDisplayMetrics());
        }
    }
}
