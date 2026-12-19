package app.pebblepatches.extension.udisc;

import android.util.Log;

import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.UUID;

/**
 * Calls UDisc's WatchScorecardManager through reflection.
 * <p>
 * The manager's method names are obfuscated and change between versions, but the interface and
 * the message classes keep their names. Methods are therefore found by their parameter types,
 * which are unique on the interface.
 */
final class UDiscWatchManager {
    private static final String TAG = "PebbleBridge";

    private static final String MANAGER_CLASS = "com.udisc.android.data.wearables.sync.WatchScorecardManager";
    private static final String PLATFORM_CLASS = MANAGER_CLASS + "$WatchPlatform";
    private static final String SCORE_UPDATE_CLASS = "com.udisc.udiscwearlibrary.ScoreUpdate";
    private static final String HOLE_UPDATE_CLASS = "com.udisc.udiscwearlibrary.HoleUpdate";
    static final String SCORECARD_MESSAGE_CLASS = "com.udisc.udiscwearlibrary.ScorecardMessage";

    // Wear OS is used as the platform because its sends fail quietly when no Wear OS watch exists.
    private static final String PLATFORM_NAME = "WearOs";

    private final Object manager;
    private final Object platform;
    private final Class<?> scoreUpdateClass;
    private final Class<?> holeUpdateClass;
    private final Method start;
    private final Method updateScore;
    private final Method updateHole;
    private final Gson gson = new Gson();

    private UDiscWatchManager(Object manager) throws ReflectiveOperationException {
        ClassLoader loader = manager.getClass().getClassLoader();
        Class<?> managerClass = Class.forName(MANAGER_CLASS, false, loader);
        Class<?> platformClass = Class.forName(PLATFORM_CLASS, false, loader);
        scoreUpdateClass = Class.forName(SCORE_UPDATE_CLASS, false, loader);
        holeUpdateClass = Class.forName(HOLE_UPDATE_CLASS, false, loader);

        this.manager = manager;
        platform = enumValue(platformClass, PLATFORM_NAME);
        start = findMethod(managerClass, platformClass);
        updateScore = findMethod(managerClass, scoreUpdateClass, platformClass);
        updateHole = findMethod(managerClass, holeUpdateClass);
    }

    /**
     * Finds the injected manager on the Application object, or null if it isn't available yet.
     */
    static UDiscWatchManager fromApplication(Object application) {
        try {
            for (Class<?> c = application.getClass(); c != null; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    if (!field.getType().getName().equals(MANAGER_CLASS)) continue;
                    field.setAccessible(true);
                    Object manager = field.get(application);
                    return manager == null ? null : new UDiscWatchManager(manager);
                }
            }
            Log.e(TAG, "WatchScorecardManager field not found");
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.e(TAG, "WatchScorecardManager is not compatible", e);
        }
        return null;
    }

    /**
     * Registers the watch platform, which makes UDisc observe the active scorecard.
     */
    void start() throws ReflectiveOperationException {
        start.invoke(manager, platform);
    }

    /**
     * Serializes a ScorecardMessage(Ext) the same way UDisc does for its Wear OS app.
     */
    String scorecardToJson(Object scorecardMessage) throws ReflectiveOperationException {
        Class<?> messageClass = Class.forName(SCORECARD_MESSAGE_CLASS, false, scorecardMessage.getClass().getClassLoader());
        return gson.toJson(scorecardMessage, messageClass);
    }

    // Messages are built as JSON and converted by UDisc's Gson, like its Wear OS service does.
    // Only Gson methods that UDisc itself calls are used, as R8 may have removed the others.

    void updateScore(String entryId, int holeIndex, int score) throws ReflectiveOperationException, JSONException {
        JSONObject json = new JSONObject()
                .put("entryId", entryId)
                .put("holeIndex", holeIndex)
                .put("score", score)
                .put("pageUpdateOnly", false)
                .put("showFinalReviewPage", false)
                .put("isRequestingActiveScorecard", false)
                .put("randomUUID", UUID.randomUUID().toString());
        updateScore.invoke(manager, gson.fromJson(json.toString(), scoreUpdateClass), platform);
    }

    void updateHole(int holeIndex, boolean showFinalReviewPage) throws ReflectiveOperationException, JSONException {
        JSONObject json = new JSONObject()
                .put("holeIndex", holeIndex)
                .put("showFinalReviewPage", showFinalReviewPage)
                .put("uuid", UUID.randomUUID().toString());
        updateHole.invoke(manager, gson.fromJson(json.toString(), holeUpdateClass));
    }

    private static Method findMethod(Class<?> owner, Class<?>... parameterTypes) throws NoSuchMethodException {
        Method found = null;
        for (Method method : owner.getMethods()) {
            if (!Arrays.equals(method.getParameterTypes(), parameterTypes)) continue;
            if (found != null) {
                throw new NoSuchMethodException("Ambiguous method " + Arrays.toString(parameterTypes));
            }
            found = method;
        }
        if (found == null) throw new NoSuchMethodException(Arrays.toString(parameterTypes));
        return found;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> enumClass, String name) {
        return Enum.valueOf((Class) enumClass, name);
    }
}
