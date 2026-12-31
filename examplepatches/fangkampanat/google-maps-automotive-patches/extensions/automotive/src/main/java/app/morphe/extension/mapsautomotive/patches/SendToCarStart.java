package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import app.morphe.extension.shared.Utils;

/**
 * Send to car: navigation to a trip sent from the phone starts by itself (0.3.1; a switch in Send to car's dialog, on
 * by default, no restart).
 * <p>
 * Maps opens a sent place or route with Start waiting for a tap. Home and Work open the same page with Maps' own timer:
 * Start fills for 10 s, then navigation starts. With the switch on, a newly sent trip's page gets that timer. The patch
 * calls here twice: with the page Maps made for a link's answer and the intent it came with ({@link #opening}), then as
 * that page opens, on the main thread, with its own flag for the timer ({@link #timer}).
 * <p>
 * Every other page keeps Maps' own flag: with the switch off, while Maps is navigating, for a trip Maps shows again at a
 * later start, and for several stops or a list of results (other page classes, which never ask here). Maps itself does
 * not start a route that needs a charge, arrives low, or ends at a charging station.
 */
@SuppressWarnings("unused")
public final class SendToCarStart {
    private static final String TAG = "MorpheSendToCar";
    /** In Send to car's own file ({@link SendToCarStatus#PREFERENCES}). */
    private static final String KEY_START = "start_by_itself";
    /** Maps' values for a sent trip it has not shown before; RESHOW is one from an earlier start, NONE no sent trip. */
    private static final Set<String> NEW_TRIPS = new HashSet<>(Arrays.asList("NOTIFICATION_TAP",
            "FIRST_SHOW_ON_ACTIVITY_RESUME", "FIRST_SHOW_ACTIVITY_IN_FOREGROUND", "FIRST_SHOW_ACTIVITY_IN_BACKGROUND",
            "FIRST_SHOW_AFTER_RESTART"));
    /**
     * What became of the last sent trip's timer, for the report: asked for, or why not. {@link #NOT_ASKED}: another kind
     * of page (several stops, a list of results), or the page did not open.
     */
    static final String STARTS = "timer", OFF = "off", NAVIGATING = "navigating", SHOWN_AGAIN = "shown_again",
            MAPS_TIMER = "maps_timer", NOT_ASKED = "not_asked", FAILED = "failed";

    /** The page of a sent trip that is about to open. */
    private static final class Opening {
        final WeakReference<Object> processor, page;
        final String type;

        Opening(Object processor, Object page, String type) {
            this.processor = new WeakReference<>(processor);
            this.page = new WeakReference<>(page);
            this.type = type;
        }
    }

    private static volatile Opening opening;
    private static volatile String last, lastType;
    private static volatile long lastAt;

    private SendToCarStart() {
    }

    /** The owner's choice; on until turned off, off when unreadable. */
    static boolean chosen(Context context) {
        try {
            return context != null && prefs(context).getBoolean(KEY_START, true);
        } catch (RuntimeException error) {
            return false;
        }
    }

    private static void choose(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_START, value).apply();
        ReportLog.i(TAG, "sent trips start by themselves -> " + (value ? "on" : "off"));
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(SendToCarStatus.PREFERENCES, Context.MODE_PRIVATE);
    }

    /**
     * Injection point: Maps has the server's answer for a link and made [page] for it, which it posts to the main thread
     * next. Remembers a sent trip's page for {@link #timer}; any other link forgets the one before.
     */
    public static void opening(Object processor, Intent intent, Object page) {
        try {
            opening = null;
            if (page == null || intent == null || !SafeMode.on(SafeMode.SEND_TO_CAR)
                    || !intent.hasExtra(SendToCarLinks.SEND_TO_CAR_EXTRA)) return;
            String type = SendToCarLinks.intentType(intent.getStringExtra(SendToCarLinks.SEND_TO_CAR_EXTRA));
            if ("NONE".equals(type)) return;
            note(NOT_ASKED, type);
            opening = new Opening(processor, page, type);
        } catch (Throwable error) {
            // Maps' own page, without the timer.
            ReportLog.w(TAG, "sent trip's page not noted", error);
        }
    }

    /**
     * Injection point: [page] opens now, on the main thread. [own] is Maps' flag for it: true opens the page with the timer on
     * Start (Home and Work), false with Start waiting for a tap. Returns the flag to open it with.
     */
    public static boolean timer(Object page, boolean own) {
        try {
            Opening now = opening;
            if (now == null || now.page.get() != page) return own;
            opening = null;
            String result = own ? MAPS_TIMER : decide(now);
            note(result, now.type);
            ReportLog.i(TAG, "sent trip (" + now.type + "): " + text(result));
            return own || STARTS.equals(result);
        } catch (Throwable error) {
            ReportLog.w(TAG, "sent trip's timer left to Maps", error);
            return own;
        }
    }

    private static String decide(Opening now) {
        if (!chosen(Utils.getContext())) return OFF;
        if (!NEW_TRIPS.contains(now.type)) return SHOWN_AGAIN;
        Object processor = now.processor.get();
        if (!(processor instanceof SendToCarLinks.Target)) return FAILED;
        try {
            return ((SendToCarLinks.Target) processor).morpheNavigating() ? NAVIGATING : STARTS;
        } catch (Throwable error) {
            // Without an answer a drive could be running: Start waits for a tap.
            ReportLog.w(TAG, "not known whether Maps is navigating", error);
            return FAILED;
        }
    }

    private static void note(String result, String type) {
        lastAt = SystemClock.elapsedRealtime();
        lastType = type;
        last = result;
    }

    private static String text(String result) {
        switch (result) {
            case STARTS: return "Start counts down 10 s, then navigation starts";
            case OFF: return "Start waits for a tap (switched off)";
            case NAVIGATING: return "Start waits for a tap (Maps is navigating)";
            case SHOWN_AGAIN: return "Start waits for a tap (shown again)";
            case MAPS_TIMER: return "Start counts down (Maps' own)";
            default: return "Start waits for a tap";
        }
    }

    /** The dialog's row: a title, what it does and a switch; the whole row is the touch target. */
    static View switchRow(Activity host, Context themed, M3.Colors colors, AppLanguage.Language language) {
        LinearLayout row = new LinearLayout(themed);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3.px(themed, 64));
        row.setPadding(M3.px(themed, 24), M3.px(themed, 8), M3.px(themed, 24), M3.px(themed, 8));
        M3.selectable(row, colors);
        LinearLayout texts = new LinearLayout(themed);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = M3.text(themed, 18, colors.onSurface, false);
        title.setText(language.choose("Start navigation automatically", "เริ่มนำทางเอง", "Iniciar navegación automáticamente"));
        texts.addView(title);
        TextView status = M3.text(themed, 14, colors.onSurfaceVariant, false);
        status.setLineSpacing(0, 1.2f);
        status.setText(language.choose("Starts 10 seconds after a place sent from the phone opens. Close it first if you don't want to go yet.",
                "เริ่มหลังสถานที่ที่ส่งจากมือถือเปิดขึ้น 10 วินาที ปิดหน้านั้นก่อนถ้ายังไม่ไป",
                "Se inicia 10 segundos después de abrir un lugar enviado desde el teléfono. Ciérralo primero si aún no quieres ir."));
        texts.addView(status);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        M3.Switch toggle = new M3.Switch(themed, colors);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        toggle.setChecked(chosen(host));
        row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOnClickListener(view -> {
            boolean value = !chosen(host);
            choose(host, value);
            toggle.setChecked(value);
            ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
        });
        return row;
    }

    /** For the problem report (main process). */
    static JSONObject report(Context context) throws JSONException {
        String result = last, type = lastType;
        long at = lastAt;
        return new JSONObject()
                .put("start_by_itself", chosen(context))
                .put("start_chosen", prefs(context).contains(KEY_START))
                .put("last_start", result != null ? result : JSONObject.NULL)
                .put("last_start_type", type != null ? type : JSONObject.NULL)
                .put("last_start_age_s", at != 0 ? (SystemClock.elapsedRealtime() - at) / 1000 : JSONObject.NULL);
    }
}
