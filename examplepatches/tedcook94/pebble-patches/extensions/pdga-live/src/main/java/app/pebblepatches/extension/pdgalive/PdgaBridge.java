package app.pebblepatches.extension.pdgalive;

import static app.pebblepatches.extension.pdgalive.PdgaPebbleProtocol.*;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.getcapacitor.JSObject;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import app.pebblepatches.extension.pebble.PebbleDictionary;
import app.pebblepatches.extension.pebble.PebbleKitClient;

/**
 * Passes the scorecard, hole notes and messages from the web app to the watchapp, and the watch's
 * changes back. State is only touched on the main thread.
 */
final class PdgaBridge {
    static final String TAG = "PebbleBridge";
    private static final String PREFERENCES = "pebble_bridge";
    private static final String PREF_LAST_OPENED_ROUND = "last_opened_round";
    private static final String PREF_LAST_EMERGENCY = "last_emergency";
    private static final int MESSAGE_FLAG_EMERGENCY = 2;
    private static final long RESEND_DELAY_MS = 3000;
    private static final int MAX_RESENDS = 5;
    // What the watch with the least memory can hold, until the watch says otherwise.
    private static final int DEFAULT_TEXT_LIMIT = 400;

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static Context context;
    private static PebblePatchesPlugin plugin;
    private static JSONObject round;
    private static JSONArray messages = new JSONArray();
    private static JSONArray conflicts = new JSONArray();
    /**
     * Assumed at first, because the watchapp may still be open from before PDGA Live restarted. Sending to a
     * closed watchapp fails, which corrects it.
     */
    private static boolean watchAppOpen = true;
    /** Round that this process already tried to open the watchapp for. */
    private static int openedForRound;

    /** Latest unsent message of each type. Each one is a full snapshot, so older ones don't matter. */
    private static final Map<Integer, PebbleDictionary> pending = new LinkedHashMap<>();
    private static final Map<Integer, String> lastSent = new HashMap<>();
    private static boolean sendInFlight;
    private static int textLimit = DEFAULT_TEXT_LIMIT;
    private static int failedSends;

    private PdgaBridge() {
    }

    static void attach(PebblePatchesPlugin newPlugin) {
        Context application = newPlugin.getContext().getApplicationContext();
        mainHandler.post(() -> {
            context = application;
            plugin = newPlugin;
        });
    }

    static void detach(PebblePatchesPlugin oldPlugin) {
        mainHandler.post(() -> {
            if (plugin != oldPlugin) return;
            plugin = null;
            round = null;
            RoundService.stop(context);
            if (watchAppOpen) queue(MSG_APP_CLOSED, type(MSG_APP_CLOSED), "");
        });
    }

    static boolean hasRound() {
        return round != null;
    }

    static void onState(JSONObject state) {
        mainHandler.post(() -> handleState(state));
    }

    static void onWatchAppOpened(Context serviceContext) {
        context = serviceContext.getApplicationContext();
        watchAppOpen = true;
        sendAll();
    }

    static void onWatchAppClosed() {
        watchAppOpen = false;
        pending.clear();
    }

    /**
     * @return false if the message couldn't be handled, so that the watch keeps it and tries again.
     */
    static boolean onWatchMessage(Context serviceContext, PebbleDictionary data) {
        context = serviceContext.getApplicationContext();
        watchAppOpen = true;
        int type = (int) data.getNumber(KEY_MSG_TYPE, -1);
        if (type == MSG_REQUEST_SCORECARD) {
            textLimit = (int) data.getNumber(KEY_TEXT_LIMIT, DEFAULT_TEXT_LIMIT);
            sendAll();
            return true;
        }
        if (plugin == null) {
            queue(MSG_APP_CLOSED, type(MSG_APP_CLOSED), "");
            return false;
        }
        int roundId = (int) data.getNumber(KEY_ROUND_ID, 0);
        if (round == null || round.optInt("id") != roundId) return false;

        JSObject message = new JSObject();
        message.put("type", type);
        message.put("roundId", roundId);
        message.put("playerId", data.getNumber(KEY_PLAYER_ID, -1));
        message.put("hole", data.getNumber(KEY_HOLE, -1));
        message.put("score", data.getNumber(KEY_SCORE, -1));
        plugin.sendWatchMessage(message);
        return true;
    }

    private static void handleState(JSONObject state) {
        JSONObject previousRound = round;
        round = state.optJSONObject("round");
        JSONArray newMessages = state.optJSONArray("messages");
        messages = newMessages == null ? new JSONArray() : newMessages;
        JSONArray newConflicts = state.optJSONArray("conflicts");
        conflicts = newConflicts == null ? new JSONArray() : newConflicts;

        if (round != null) {
            RoundService.start(context);
            openForNewRound(round.optInt("id"));
        } else if (previousRound != null) {
            RoundService.stop(context);
            if (plugin != null) plugin.updatePageVisibility();
            if (state.optBoolean("finished")) PebbleKitClient.getInstance(context).stopApp(WATCHAPP_UUID, null);
        }
        openForEmergency();
        sendChanges();
    }

    // Only once per round, so restarting PDGA Live during a round doesn't reopen the watchapp.
    private static void openForNewRound(int roundId) {
        if (!isAutoOpenEnabled() || openedForRound == roundId) return;
        openedForRound = roundId;
        if (preferences().getInt(PREF_LAST_OPENED_ROUND, 0) == roundId) return;
        PebbleKitClient.getInstance(context).startApp(WATCHAPP_UUID, results -> {
            boolean opened = PebbleKitClient.anySuccess(results);
            Log.d(TAG, "Start watchapp: " + opened);
            if (opened) preferences().edit().putInt(PREF_LAST_OPENED_ROUND, roundId).apply();
        });
    }

    private static void openForEmergency() {
        int newest = 0;
        for (int i = 0; i < messages.length(); i++) {
            JSONObject message = messages.optJSONObject(i);
            if (message != null && (message.optInt("flags") & MESSAGE_FLAG_EMERGENCY) != 0) {
                newest = Math.max(newest, message.optInt("id"));
            }
        }
        if (newest <= preferences().getInt(PREF_LAST_EMERGENCY, 0)) return;
        preferences().edit().putInt(PREF_LAST_EMERGENCY, newest).apply();
        PebbleKitClient.getInstance(context).startApp(WATCHAPP_UUID, null);
    }

    /**
     * Whether to open the watchapp when a round starts. The patch replaces this with its option value.
     */
    private static boolean isAutoOpenEnabled() {
        return true;
    }

    private static SharedPreferences preferences() {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static void sendAll() {
        lastSent.clear();
        failedSends = 0;
        sendChanges();
    }

    private static void sendChanges() {
        if (!watchAppOpen) return;
        if (plugin == null) {
            queue(MSG_APP_CLOSED, type(MSG_APP_CLOSED), "");
            return;
        }
        try {
            if (round == null) {
                pending.remove(MSG_SCORECARD);
                pending.remove(MSG_HOLE_NOTES);
                pending.remove(MSG_CONFLICTS);
                lastSent.remove(MSG_SCORECARD);
                lastSent.remove(MSG_CONFLICTS);
                queue(MSG_NO_ROUND, type(MSG_NO_ROUND), "");
            } else {
                pending.remove(MSG_NO_ROUND);
                lastSent.remove(MSG_NO_ROUND);
                String notes = round.getString("notes");
                String notesKey = round.getInt("id") + "#" + round.getInt("currentHole") + "#" + notes;
                queue(MSG_SCORECARD, StateEncoder.scorecard(round), round.toString());
                queue(MSG_HOLE_NOTES, StateEncoder.holeNotes(round, textLimit), notesKey);
                int roundId = round.getInt("id");
                queue(MSG_CONFLICTS, StateEncoder.conflicts(roundId, conflicts, textLimit), roundId + "#" + conflicts);
            }
            queue(MSG_MESSAGES, StateEncoder.messages(messages, textLimit), messages.toString());
        } catch (JSONException e) {
            Log.e(TAG, "Unexpected state", e);
        }
    }

    private static PebbleDictionary type(int type) {
        return new PebbleDictionary().putUInt8(KEY_MSG_TYPE, type);
    }

    private static void queue(int type, PebbleDictionary dictionary, String key) {
        // The watchapp learns about a closed app only by its next request, so always repeat that one.
        if (type != MSG_APP_CLOSED && key.equals(lastSent.get(type))) return;
        lastSent.put(type, key);
        pending.put(type, dictionary);
        sendNext();
    }

    private static void sendNext() {
        if (sendInFlight || pending.isEmpty()) return;
        Iterator<Map.Entry<Integer, PebbleDictionary>> iterator = pending.entrySet().iterator();
        Map.Entry<Integer, PebbleDictionary> next = iterator.next();
        int type = next.getKey();
        PebbleDictionary dictionary = next.getValue();
        iterator.remove();
        sendInFlight = true;
        PebbleKitClient.getInstance(context).sendData(WATCHAPP_UUID, dictionary, results ->
                mainHandler.post(() -> {
                    sendInFlight = false;
                    if (PebbleKitClient.anySuccess(results)) {
                        failedSends = 0;
                    } else {
                        Log.i(TAG, "Watch did not accept message type " + type + ": " + results);
                        lastSent.remove(type);
                        if (++failedSends <= MAX_RESENDS) {
                            mainHandler.postDelayed(PdgaBridge::sendChanges, RESEND_DELAY_MS);
                        } else {
                            // Waits for the watchapp to open or send something.
                            onWatchAppClosed();
                        }
                    }
                    sendNext();
                }));
    }
}
