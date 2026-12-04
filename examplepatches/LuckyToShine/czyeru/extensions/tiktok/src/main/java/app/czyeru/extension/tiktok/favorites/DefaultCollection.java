package app.czyeru.extension.tiktok.favorites;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.SignedInUser;
import app.czyeru.extension.tiktok.privacy.CollectionRequests;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/** The collection new favorites also go to, chosen per account by holding its card. */
@SuppressWarnings("unused")
public final class DefaultCollection {
    private static final String PREFERENCES_NAME = "czyeru_default_collection";

    private DefaultCollection() {
    }

    public static boolean enabled() {
        return SettingsStatus.defaultCollectionEnabled && Settings.DEFAULT_COLLECTION.get();
    }

    private static SharedPreferences preferences() {
        Context context = Utils.getContext();
        return context == null ? null : context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    /** The chosen collection of this account, or null. */
    private static JSONObject chosen(String uid) {
        SharedPreferences preferences = preferences();
        String text = preferences == null || uid == null ? null : preferences.getString(uid, null);
        try {
            return text == null ? null : new JSONObject(text);
        } catch (Throwable broken) {
            return null;
        }
    }

    public static boolean isChosen(String id) {
        JSONObject chosen = chosen(SignedInUser.id());
        return chosen != null && chosen.optString("id").equals(id);
    }

    /** Chooses a collection, or none with a null id. */
    public static void choose(String id, String name, int type) {
        String uid = SignedInUser.id();
        SharedPreferences preferences = preferences();
        if (uid == null || preferences == null) {
            return;
        }
        try {
            if (id == null) {
                preferences.edit().remove(uid).apply();
            } else {
                preferences.edit().putString(uid, new JSONObject()
                        .put("id", id).put("name", name).put("type", type).toString()).apply();
            }
        } catch (Throwable throwable) {
            Logger.printException(() -> "Choose default collection failed", throwable);
        }
    }

    /**
     * Start of AwemeCollectionAgent's request method. TikTok calls the success callback with false
     * once the server has accepted the favorite, for a retry too.
     */
    public static Object wrapSuccess(Object agent, String aid, boolean collect, Object params,
                                     Object onError, Object onSuccess) {
        try {
            if (!collect || aid == null || aid.isEmpty() || !enabled()) {
                return onSuccess;
            }
            String uid = SignedInUser.id();
            JSONObject chosen = chosen(uid);
            if (chosen == null) {
                return onSuccess;
            }
            return FavoritesRetryPatch.proxy(onSuccess, args -> {
                if (Boolean.FALSE.equals(args[1])) {
                    Utils.runOnBackgroundThread(() -> add(uid, chosen, aid));
                }
            });
        } catch (Throwable throwable) {
            Logger.printException(() -> "Default collection failed", throwable);
            return onSuccess;
        }
    }

    private static void add(String uid, JSONObject chosen, String aid) {
        String name = chosen.optString("name");
        try {
            CollectionRequests.add(uid, chosen.optString("id"), chosen.optInt("type"), aid);
            AlreadySaved.saved(uid, chosen.optString("id"), aid);
            Utils.showToastShort("Also saved to " + name);
        } catch (Throwable failure) {
            Logger.printException(() -> "Could not save to the default collection", failure);
            Utils.showToastLong("Saved to Favorites, but not to " + name);
        }
    }
}
