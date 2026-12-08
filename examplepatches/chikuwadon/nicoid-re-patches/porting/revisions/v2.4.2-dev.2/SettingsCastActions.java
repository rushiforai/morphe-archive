package e.e.a;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;

import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.SessionManager;
import com.google.android.gms.cast.framework.SessionManagerListener;

public final class SettingsCastActions implements Application.ActivityLifecycleCallbacks,
        SessionManagerListener<CastSession>, Preference.OnPreferenceClickListener {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String SENDER = "com.sauzask.nicoid.NicoidChormecastSenderService";
    private final PreferenceActivity activity;
    private final SessionManager sessions;

    private SettingsCastActions(PreferenceActivity activity, SessionManager sessions) {
        this.activity = activity;
        this.sessions = sessions;
    }

    public static void bindConnect(final PreferenceActivity activity, Preference connect) {
        connect.setIntent(null);
        connect.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override public boolean onPreferenceClick(Preference preference) {
                return PlayerActions281.castButton(activity).performClick();
            }
        });
    }

    public static boolean isActionUnavailable(Object item) {
        if (!(item instanceof Preference)) return false;
        Preference preference = (Preference) item;
        String key = preference.getKey();
        if ("nicoid_logout".equals(key)) {
            return !v0.a(PreferenceManager.getDefaultSharedPreferences(preference.getContext()));
        }
        if ("google_cast_disconnect".equals(key)) {
            try {
                CastContext cast = CastContext.getSharedInstance(preference.getContext());
                return cast == null || !isConnected(cast.getSessionManager());
            } catch (RuntimeException | LinkageError unavailable) {
                return true;
            }
        }
        return false;
    }

    public static void bindRow(View row, Object item) {
        boolean unavailable = isActionUnavailable(item);
        row.setAlpha(unavailable ? 0.5f : 1f);
        if (unavailable) row.setEnabled(false);
    }

    public static void refreshLogout(PreferenceActivity activity) {
        Preference logout = activity.findPreference("nicoid_logout");
        if (logout != null) {
            logout.setEnabled(v0.a(PreferenceManager.getDefaultSharedPreferences(activity)));
        }
    }

    public static void resume(PreferenceActivity activity) {
        refreshLogout(activity);
        Preference disconnect = activity.findPreference("google_cast_disconnect");
        if (disconnect == null) return;
        disconnect.setEnabled(false);
        disconnect.setOnPreferenceClickListener(null);
        try {
            CastContext cast = CastContext.getSharedInstance(activity);
            if (cast == null) return;
            SettingsCastActions actions = new SettingsCastActions(activity, cast.getSessionManager());
            actions.refresh();
            actions.sessions.addSessionManagerListener(actions, CastSession.class);
            activity.getApplication().registerActivityLifecycleCallbacks(actions);
            disconnect.setOnPreferenceClickListener(actions);
        } catch (RuntimeException | LinkageError unavailable) {
            Log.w("NicoidCast", "Cast session state unavailable", unavailable);
        }
    }

    public static void postSearchTimeout(Runnable timeout) {
        MAIN.postDelayed(timeout, 8000);
    }

    public static void cancelSearchTimeout(Runnable timeout) {
        MAIN.removeCallbacks(timeout);
    }

    private boolean connected() {
        return isConnected(sessions);
    }

    private static boolean isConnected(SessionManager sessions) {
        if (sessions == null) return false;
        CastSession current = sessions.getCurrentCastSession();
        return current != null && current.isConnected();
    }

    private void refresh() {
        setEnabled(connected());
    }

    private void setEnabled(boolean enabled) {
        Preference disconnect = activity.findPreference("google_cast_disconnect");
        if (disconnect != null) disconnect.setEnabled(enabled);
    }

    @Override public boolean onPreferenceClick(Preference preference) {
        try {
            if (connected()) {
                android.content.Intent sender = new android.content.Intent().setClassName(activity, SENDER);
                setEnabled(false);
                if (!activity.stopService(sender)) sessions.endCurrentSession(true);
            }
        } catch (RuntimeException | LinkageError unavailable) {
            Log.w("NicoidCast", "Cast disconnect failed", unavailable);
            refresh();
        }
        return true;
    }

    @Override public void onSessionStarting(CastSession session) { setEnabled(false); }
    @Override public void onSessionStarted(CastSession session, String id) { refresh(); }
    @Override public void onSessionStartFailed(CastSession session, int error) { setEnabled(false); }
    @Override public void onSessionEnding(CastSession session) { setEnabled(false); }
    @Override public void onSessionEnded(CastSession session, int error) { setEnabled(false); }
    @Override public void onSessionResuming(CastSession session, String id) { setEnabled(false); }
    @Override public void onSessionResumed(CastSession session, boolean suspended) { refresh(); }
    @Override public void onSessionResumeFailed(CastSession session, int error) { setEnabled(false); }
    @Override public void onSessionSuspended(CastSession session, int reason) { setEnabled(false); }

    @Override public void onActivityPaused(Activity paused) {
        if (paused != activity) return;
        activity.getApplication().unregisterActivityLifecycleCallbacks(this);
        sessions.removeSessionManagerListener(this, CastSession.class);
    }

    @Override public void onActivityCreated(Activity other, Bundle state) {}
    @Override public void onActivityStarted(Activity other) {}
    @Override public void onActivityResumed(Activity other) {}
    @Override public void onActivityStopped(Activity other) {}
    @Override public void onActivitySaveInstanceState(Activity other, Bundle state) {}
    @Override public void onActivityDestroyed(Activity other) {}
}
