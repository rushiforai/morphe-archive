package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.util.Log;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.LinkedHashSet;
import java.util.Set;

import kotlin.jvm.functions.Function0;

/**
 * Hooks of the settings patch: the "Extra features" row in Reddit's settings list and the screen lifecycle it needs.
 * The row and the page it opens never name the patch source.
 */
@SuppressWarnings("unused")
public final class TweakboxSettings {
    private static final String LOG_TAG = "Tweakbox";
    private static final String USER_SETTINGS_SCREEN =
            "com.reddit.screen.settings.usersettings.UserSettingsScreen";
    private static final String PREFIX = "tweakbox_reddit_settings_";

    private static WeakReference<Activity> settings = new WeakReference<>(null);

    private TweakboxSettings() {}

    /** Called by patch hook on {@code BaseScreen.onAttach(View)}. */
    public static void onScreenAttached(Object screen, View view) {
        if (screen == null || view == null) return;
        try {
            SignedOutSession.bindContext(view.getContext());
            ExtraFeatures.bind(view.getContext());
            if (Diagnostics.RECORDING) Diagnostics.event("screen attached");
            if (TweakboxNetwork.signedOutInstalled()) {
                SignedOutCommunity.attach(screen, view);
                SignedOutProfile.attach(screen, view);
            }
            // The filter sheets open their pickers and calendar over this Activity, whatever else is on.
            if (TweakboxNetwork.recoveryInstalled() && (ExtraFeatures.read(ExtraFeatures.FEED_FILTERS)
                    || ExtraFeatures.read(ExtraFeatures.COMMENT_FILTERS)
                    || ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES) || CommunityPages.enabled())) {
                FeedCalendar.bind(view);
            }
            if (USER_SETTINGS_SCREEN.equals(screen.getClass().getName())) {
                settings = new WeakReference<>(SignedOutEntry.findActivity(view.getContext()));
            }
        } catch (RuntimeException | LinkageError unavailable) {
            Log.w(LOG_TAG, "Could not follow a screen", unavailable);
        }
    }

    /** Called by patch hook on {@code BaseScreen.onDetach(View)}. */
    public static void onScreenDetached(Object screen, View view) {
        if (screen == null) return;
        try {
            if (Diagnostics.RECORDING) Diagnostics.event("screen detached");
            if (TweakboxNetwork.signedOutInstalled()) {
                SignedOutCommunity.detach(screen);
                SignedOutProfile.detach(screen);
            }
            if (USER_SETTINGS_SCREEN.equals(screen.getClass().getName())) {
                SettingsPage.dismiss();
            }
        } catch (RuntimeException | LinkageError unavailable) {
            Log.w(LOG_TAG, "Could not close extra features", unavailable);
        }
    }

    /** Called with the rows Reddit's settings list is built from. Adds ours without changing Reddit's set. */
    public static Set<Object> withEntry(Set<Object> rows) {
        try {
            Set<Object> all = new LinkedHashSet<>(rows);
            all.add(new SettingsEntry());
            return all;
        } catch (RuntimeException | LinkageError unavailable) {
            Log.w(LOG_TAG, "Could not add the extra features row", unavailable);
            return rows;
        }
    }

    /** Draws the row. Called from {@link SettingsEntry} with Reddit's composer. */
    static void drawEntry(Object composer) {
        android.content.Context context = settings.get();
        if (context == null) context = SignedOutSession.appContext();
        if (context == null) return;
        String title = context.getString(ChatSearchUi.resource(context, "string", PREFIX + "title"));
        RedditCompose.renderEntry(title, null, ENTRY_ICON, OPEN, composer);
    }

    private static final kotlin.jvm.functions.Function2<Object, Integer, Object> ENTRY_ICON = SettingsIcon.of("icon_tools");

    private static final Function0<Object> OPEN = () -> {
        try {
            if (Diagnostics.RECORDING) Diagnostics.event("settings entry action received");
            SettingsPage.show(settings.get());
        } catch (RuntimeException | LinkageError unavailable) {
            Log.w(LOG_TAG, "Could not open extra features", unavailable);
        }
        return RedditCompose.unit();
    };
}
