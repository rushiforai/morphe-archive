package app.pebblepatches.extension.udisc;

import static app.pebblepatches.extension.udisc.UDiscPebbleProtocol.*;

import android.content.Context;
import android.app.Application;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import app.pebblepatches.extension.pebble.PebbleDictionary;
import app.pebblepatches.extension.pebble.PebbleKitClient;

/**
 * Connects UDisc's watch scorecard sync to the UDisc Pebble watchapp.
 * <p>
 * Public static methods are called from bytecode added by the "Pebble support" patch.
 * State is only touched on the bridge thread.
 */
@SuppressWarnings("unused")
public final class PebbleBridge {
    private static final String TAG = "PebbleBridge";
    private static final String PREFERENCES = "pebble_bridge";
    private static final String PREF_LAST_OPENED_SCORECARD = "last_opened_scorecard";
    // How long a started watchapp gets to contact the phone before it counts as not installed.
    private static final long WATCHAPP_RESPONSE_TIMEOUT_MS = 20_000;
    private static final long NO_ID = Long.MIN_VALUE;

    private static Context context;
    private static Handler bridgeHandler;
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static volatile UDiscWatchManager manager;

    private static ScorecardEncoder.Round round;
    private static String roundJson;
    private static int currentHolePosition = -1;
    private static boolean watchAppOpen;

    private static PebbleDictionary pendingSend;
    private static boolean sendInFlight;
    private static String lastSentKey;

    private PebbleBridge() {
    }

    /**
     * Called at the start of {@code UDiscApplication.onCreate()}.
     */
    public static void onApplicationCreate(Context application) {
        context = application;
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        bridgeHandler = new Handler(thread.getLooper());

        // Dependency injection happens later in onCreate, so look up the manager afterwards.
        mainHandler.post(() -> {
            if (PebbleKitClient.findPebbleApp(application) == null) {
                Log.i(TAG, "No Pebble app installed; bridge inactive");
                return;
            }
            UDiscWatchManager found = UDiscWatchManager.fromApplication(application);
            if (found == null) return;
            WatchappPrompt.init((Application) application.getApplicationContext(),
                    application.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE));
            try {
                found.start();
                manager = found;
                Log.i(TAG, "Pebble bridge started");
            } catch (ReflectiveOperationException | RuntimeException e) {
                Log.e(TAG, "Failed to start watch scorecard sync", e);
            }
        });
    }

    /**
     * Called by UDisc's "is a Wear OS watch connected" check, which the bridge makes true by registering
     * as a Wear OS watch. Returns true to report no Wear OS watch, so UDisc doesn't offer to install its
     * Wear OS app. A real Wear OS app that UDisc detected keeps its prompts.
     */
    public static boolean hideWearOsWatch(boolean wearOsAppDetected) {
        return manager != null && !wearOsAppDetected;
    }

    /**
     * Called with every scorecard UDisc sends to its watch apps, after the UDisc Pro check.
     */
    public static void onScorecard(Object scorecardMessage) {
        if (manager == null || bridgeHandler == null) return;
        String json;
        try {
            json = manager.scorecardToJson(scorecardMessage);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.e(TAG, "Failed to serialize scorecard", e);
            return;
        }
        bridgeHandler.post(() -> handleScorecard(json));
    }

    /**
     * Called when the current hole changes on the phone.
     */
    public static void onPhoneHoleChanged(int holeIndex) {
        if (manager == null || bridgeHandler == null) return;
        bridgeHandler.post(() -> {
            if (round == null) return;
            int position = round.holePositionOf(holeIndex);
            Log.d(TAG, "Phone hole changed: index " + holeIndex + ", position " + position);
            if (position < 0 || position == currentHolePosition) return;
            currentHolePosition = position;
            sendRound(false);
        });
    }

    static void onWatchAppOpened() {
        WatchappPrompt.markWatchappSeen();
        if (bridgeHandler == null) return;
        bridgeHandler.post(() -> {
            watchAppOpen = true;
            sendRound(true);
        });
    }

    static void onWatchAppClosed() {
        if (bridgeHandler == null) return;
        bridgeHandler.post(() -> watchAppOpen = false);
    }

    /**
     * @return true if the message was understood.
     */
    static boolean onWatchMessage(PebbleDictionary data) {
        WatchappPrompt.markWatchappSeen();
        if (manager == null || bridgeHandler == null) return false;
        int type = (int) data.getNumber(KEY_MSG_TYPE, -1);
        int position = (int) data.getNumber(KEY_PLAYER, -1);
        long playerId = data.getNumber(KEY_PLAYER_ID, NO_ID);
        long roundId = data.getNumber(KEY_ROUND_ID, NO_ID);
        int hole = (int) data.getNumber(KEY_HOLE, -1);
        int score = (int) data.getNumber(KEY_SCORE, -1);

        bridgeHandler.post(() -> {
            watchAppOpen = true;
            if (type == MSG_REQUEST_SCORECARD) {
                sendRound(true);
                return;
            }
            if (round == null || hole < 0 || hole >= round.holeIndexes.length) return;
            if (roundId != NO_ID && roundId != round.id()) {
                Log.i(TAG, "Ignoring a change for another round");
                return;
            }
            int holeIndex = round.holeIndexes[hole];
            int player = playerId == NO_ID ? position : round.playerPositionOf((int) playerId);

            if (type == MSG_SET_SCORE && player >= 0 && player < round.entryIds.length && score >= 0) {
                String entryId = round.entryIds[player];
                onMain(() -> manager.updateScore(entryId, holeIndex, score));
            } else if (type == MSG_CHANGE_HOLE) {
                currentHolePosition = hole;
                onMain(() -> manager.updateHole(holeIndex, false));
            } else if (type == MSG_FINISH_ON_PHONE) {
                onMain(() -> manager.updateHole(holeIndex, true));
            }
        });
        return type == MSG_SET_SCORE || type == MSG_CHANGE_HOLE
                || type == MSG_REQUEST_SCORECARD || type == MSG_FINISH_ON_PHONE;
    }

    private static void handleScorecard(String json) {
        ScorecardEncoder.Round newRound;
        try {
            newRound = ScorecardEncoder.encode(new JSONObject(json));
        } catch (JSONException e) {
            Log.e(TAG, "Unexpected scorecard JSON", e);
            return;
        }

        Log.d(TAG, newRound == null ? "Scorecard: no active round"
                : "Scorecard " + newRound.scorecardId + ": " + newRound.holeIndexes.length + " holes, "
                + newRound.entryIds.length + " players");

        ScorecardEncoder.Round previousRound = round;
        boolean roundChanged = previousRound == null || newRound == null
                || !previousRound.scorecardId.equals(newRound.scorecardId);
        round = newRound;
        roundJson = newRound == null ? null : json;
        if (roundChanged) {
            currentHolePosition = newRound == null ? -1 : newRound.firstUnscoredHolePosition;
        }

        if (newRound != null && roundChanged) {
            openWatchAppForNewRound(newRound.scorecardId);
        } else if (newRound == null && previousRound != null) {
            if (watchAppOpen) {
                queueSend(new PebbleDictionary().putUInt8(KEY_MSG_TYPE, MSG_NO_ROUND), null);
            }
            PebbleKitClient.getInstance(context).stopApp(WATCHAPP_UUID, null);
        }

        sendRound(false);
    }

    private static void openWatchAppForNewRound(String scorecardId) {
        if (!isAutoOpenEnabled()) return;
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        // Only once per round, so restarting UDisc during a round doesn't reopen the watchapp.
        if (scorecardId.equals(preferences.getString(PREF_LAST_OPENED_SCORECARD, null))) return;
        preferences.edit().putString(PREF_LAST_OPENED_SCORECARD, scorecardId).apply();
        PebbleKitClient.getInstance(context).startApp(WATCHAPP_UUID,
                results -> bridgeHandler.post(() -> checkWatchappInstalled(results)));
    }

    /**
     * Prompts to install the watchapp if a connected watch couldn't start it, or started it but it never
     * contacted the phone.
     */
    private static void checkWatchappInstalled(Bundle resultsByWatch) {
        if (resultsByWatch == null) {
            Log.d(TAG, "Start watchapp: Pebble app not reachable");
            return;
        }
        boolean started = false;
        boolean failedOnConnectedWatch = false;
        StringBuilder log = new StringBuilder("Start watchapp results:");
        for (String watchId : resultsByWatch.keySet()) {
            Bundle result = resultsByWatch.getBundle(watchId);
            String type = result == null ? null : result.getString(PebbleKitClient.KEY_RESULT_TYPE);
            log.append(' ').append(type);
            if (PebbleKitClient.RESULT_SUCCESS.equals(type)) {
                started = true;
            } else if (!PebbleKitClient.RESULT_WATCH_NOT_CONNECTED.equals(type)) {
                failedOnConnectedWatch = true;
            }
        }
        Log.d(TAG, resultsByWatch.isEmpty() ? "Start watchapp: no watch connected" : log.toString());
        if (WatchappPrompt.isWatchappSeen()) return;
        if (started) {
            bridgeHandler.postDelayed(() -> {
                if (!WatchappPrompt.isWatchappSeen()) WatchappPrompt.show();
            }, WATCHAPP_RESPONSE_TIMEOUT_MS);
        } else if (failedOnConnectedWatch) {
            WatchappPrompt.show();
        }
    }

    /**
     * Whether to open the watchapp when a round starts. The patch replaces this with its option value.
     */
    private static boolean isAutoOpenEnabled() {
        return true;
    }

    private static void sendRound(boolean force) {
        if (!watchAppOpen) return;
        if (round == null) {
            queueSend(new PebbleDictionary().putUInt8(KEY_MSG_TYPE, MSG_NO_ROUND), null);
            return;
        }
        String key = roundJson + "#" + currentHolePosition;
        if (!force && key.equals(lastSentKey)) return;
        queueSend(round.dictionary.copy().putUInt8(KEY_CURRENT_HOLE, Math.max(currentHolePosition, 0)), key);
    }

    private static void queueSend(PebbleDictionary dictionary, String key) {
        // Every message is a full snapshot (round and current hole), so only the latest pending one matters.
        pendingSend = dictionary;
        if (key != null) lastSentKey = key;
        sendNext();
    }

    private static void sendNext() {
        if (sendInFlight || pendingSend == null) return;
        PebbleDictionary dictionary = pendingSend;
        pendingSend = null;
        sendInFlight = true;
        PebbleKitClient.getInstance(context).sendData(WATCHAPP_UUID, dictionary, results ->
                bridgeHandler.post(() -> {
                    sendInFlight = false;
                    if (!PebbleKitClient.anySuccess(results)) {
                        Log.i(TAG, "Watch did not accept the message: " + results);
                        // Resend the full round next time instead of skipping it as unchanged.
                        lastSentKey = null;
                    }
                    sendNext();
                }));
    }

    private interface ManagerCall {
        void run() throws Exception;
    }

    private static void onMain(ManagerCall call) {
        mainHandler.post(() -> {
            try {
                call.run();
            } catch (Exception e) {
                Log.e(TAG, "Failed to update UDisc from the watch", e);
            }
        });
    }
}
