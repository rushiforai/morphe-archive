package dev.syrup.tekelsilen.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.webkit.WebView;

import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Remembers whether this week's gift of the gift wheel has been claimed.
 *
 * <p>The wheel is part of the Vodafone Happy website, which asks its server for the state of the wheel
 * each time it opens. The home screen can't ask by itself, since the site signs in with a token that
 * the app gives it only when it opens. So the answers the site gets are recorded here, and the home
 * screen shows the last one.
 */
final class WheelStatus {
    private static final String TAG = "TekelSilen";

    enum State { READY, CLAIMED }

    static final String PREFERENCES = "tekel_silen_wheel";
    private static final String STATE = "state";
    private static final String CHECKED = "checked";

    /** The wheel can be spun once every 7 days, so a claimed gift says nothing after that. */
    private static final long WEEK_MS = 7L * 24 * 60 * 60 * 1000;

    /** What the site answers when the wheel can be spun. */
    private static final String ELIGIBLE = "Eligible";
    /** The answers that the site itself takes to mean that the wheel has been spun. */
    private static final List<String> SPUN = Arrays.asList("ERR003", "ERR035", "ERR036");

    private static final long POLL_MS = 1000;
    private static final long WATCH_MS = 30 * 60 * 1000;

    /** Keeps the last answer about the wheel (game 1) in {@code window.tekelSilenWheel}. */
    static final String WATCH = ""
            + "var open = XMLHttpRequest.prototype.open;"
            + "XMLHttpRequest.prototype.open = function (method, url) {"
            + "  var address = String(url), request = null;"
            + "  if (address.indexOf('gameId=1') >= 0) {"
            + "    if (address.indexOf('/getSquatMarketingProductStatus') >= 0) request = 'status';"
            + "    else if (address.indexOf('/getSquatMarketingProduct') >= 0) request = 'spin';"
            + "  }"
            + "  if (request) this.addEventListener('load', function () {"
            + "    var body;"
            + "    try { body = JSON.parse(this.responseText); } catch (e) { return; }"
            + "    window.tekelSilenWheel = { request: request, status: this.status, code: body.resultCode || null,"
            + "      message: body.resultMessage || null, data: !!body.data };"
            + "  });"
            + "  return open.apply(this, arguments);"
            + "};";

    private static final String TAKE = "(function () {"
            + "var answer = window.tekelSilenWheel; window.tekelSilenWheel = null;"
            + "return answer ? JSON.stringify(answer) : null; })()";

    private static final Map<WebView, Boolean> WATCHED = Collections.synchronizedMap(new WeakHashMap<>());

    private WheelStatus() {}

    /** The last known state, or null when it isn't known. */
    static State get(Context context) {
        SharedPreferences preferences = preferences(context);
        String state = preferences.getString(STATE, null);
        if (state == null) return null;
        State known;
        try {
            known = State.valueOf(state);
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (known == State.CLAIMED && System.currentTimeMillis() - preferences.getLong(CHECKED, 0) > WEEK_MS)
            return null;
        return known;
    }

    static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    /** Picks up the answers that the page gets, while it is open. */
    static void watch(WebView view) {
        if (WATCHED.put(view, true) != null) return;
        long until = System.currentTimeMillis() + WATCH_MS;
        Runnable poll = new Runnable() {
            @Override
            public void run() {
                // Pages open on top of the web screen, so it is gone once it is no longer attached.
                if (!view.isAttachedToWindow() || System.currentTimeMillis() > until) {
                    WATCHED.remove(view);
                    return;
                }
                view.evaluateJavascript(TAKE, value -> record(view.getContext(), value));
                view.postDelayed(this, POLL_MS);
            }
        };
        view.postDelayed(poll, POLL_MS);
    }

    private static void record(Context context, String value) {
        if (value == null || "null".equals(value)) return;
        try {
            // The value is the JSON of the string that the script returns.
            JSONObject answer = new JSONObject((String) new JSONTokener(value).nextValue());
            State state = stateOf(answer);
            if (state == null) return;
            preferences(context).edit()
                    .putString(STATE, state.name())
                    .putLong(CHECKED, System.currentTimeMillis())
                    .apply();
        } catch (JSONException | ClassCastException e) {
            Log.w(TAG, "Unexpected answer about the gift wheel: " + value, e);
        }
    }

    private static State stateOf(JSONObject answer) {
        int status = answer.optInt("status");
        if ("spin".equals(answer.optString("request")))
            return status >= 200 && status < 300 && answer.optBoolean("data") ? State.CLAIMED : null;
        if (SPUN.contains(answer.optString("code"))) return State.CLAIMED;
        if (ELIGIBLE.equals(answer.optString("message"))) return State.READY;
        return null;
    }
}
