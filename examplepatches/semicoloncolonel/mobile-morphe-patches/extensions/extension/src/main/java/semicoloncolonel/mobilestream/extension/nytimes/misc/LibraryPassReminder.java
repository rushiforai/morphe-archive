package semicoloncolonel.mobilestream.extension.nytimes.misc;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Method;

/**
 * "Library pass reminder" for The New York Times (opt-in, off by default).
 *
 * The patron reads the NYT through a library pass that attaches to their NYT
 * account and lasts a set time (e.g. 72 hours), so it must be re-redeemed at
 * the library's EZproxy link. This shows a short dialog whose button opens
 * that redeem link in a browser, so the patron re-runs the proper redeem flow
 * in one tap instead of hunting for the URL.
 *
 * Primary trigger (status-based): on each foreground
 * ({@code BaseAppCompatActivity.onStart}) this reads the account's
 * {@code SubscriptionLevel} from NYT's own user-state holder, which the patch
 * records when it is built. The app itself calls that getter rarely (in 12.2.0
 * only from diagnostics and a few helpers), so waiting for the app to read it
 * left the reminder idle. It prompts
 * only when the level is {@code REGISTERED} — signed in, but with no active
 * subscription or entitlement, i.e. the pass has lapsed (or was never active).
 * It stays silent for {@code ANONYMOUS} (not signed in) and for any subscribed
 * level. This reads the app's real entitlement state, so it makes no assumption
 * about how long a given library's pass lasts.
 *
 * Fallback trigger (gateway): if the status read is unavailable, the patch also
 * calls {@link #onGatewayShown} from the paywall/meter card, which prompts when
 * the gateway appears (the app's own "no active entitlement" verdict).
 *
 * If the dialog is closed without tapping Renew pass, a notification with the
 * same link stays in the shade, so the reminder is not lost. It is removed once
 * it is tapped or the account has an active subscription again.
 *
 * This does NOT remove, suppress, or weaken the paywall, and never submits or
 * stores a code: it only opens the patron's saved link in a browser, and does
 * nothing when that link is blank.
 */
@SuppressWarnings("unused")
public final class LibraryPassReminder {
    private static final String TAG = "MSP-NYT-LIBPASS";
    private static final String PREFS = "msp_nyt_library_pass";
    private static final String KEY_LAST_SHOWN = "last_shown";
    // At most one reminder every three hours. Installing or updating the app
    // (for example, repatching it) starts the wait over.
    private static final long COOLDOWN_MS = 3L * 60L * 60L * 1000L;
    // Signed in, no active subscription or entitlement. See SubscriptionLevel:
    // ANONYMOUS / ANONYMOUSLY_SUBSCRIBED / REGISTERED /
    // REGISTERED_SUBSCRIBED_UNLINKED / REGISTERED_SUBSCRIBED_LINKED.
    private static final String REGISTERED = "REGISTERED";
    private static final String CHANNEL_ID = "msp_nyt_library_pass";
    private static final int NOTIFICATION_ID = 0x4C504153;
    private static final String TITLE = "NYTimes Library Pass";
    private static final String MESSAGE = "Your New York Times subscription through your library is not "
            + "active on this account. Renew your Library Pass to keep reading.";

    // The most recent SubscriptionLevel name, recorded by the patch from NYT's
    // user-state getter. Null until the app reads its level at least once.
    private static volatile String sLevel;

    // NYT's user-state holder (subauth.core.nytuser), recorded by the patch at
    // the end of its constructor, so the level can be read on demand.
    private static volatile Object sHolder;

    private LibraryPassReminder() {
    }

    /**
     * The library redeem URL. Overwritten by the patch with the value from the
     * "Library auth URL" option. Blank (the default) leaves the feature inert.
     */
    public static String renewUrl() {
        return "";
    }

    /** Injection point: the end of the user-state holder's constructor. */
    public static void recordHolder(Object holder) {
        if (holder != null) {
            sHolder = holder;
        }
    }

    /**
     * Returns holder's SubscriptionLevel. Overwritten by the patch with a call
     * to NYT's obfuscated getter, so this body only runs when it is missing.
     */
    public static Object readLevel(Object holder) {
        return null;
    }

    // The current level: read from the holder when it is known, otherwise the
    // last value the app's own getter returned.
    private static String currentLevel() {
        Object holder = sHolder;
        if (holder != null) {
            try {
                recordLevel(readLevel(holder));
            } catch (Throwable t) {
                Log.i(TAG, "Could not read the subscription level", t);
            }
        }
        return sLevel;
    }

    /** Injection point: NYT's user-state getter that returns SubscriptionLevel. */
    public static void recordLevel(Object level) {
        try {
            if (level != null) {
                sLevel = ((Enum<?>) level).name();
            }
        } catch (Throwable ignored) {
            // A different build could return a non-enum; leave the last value.
        }
    }

    private static volatile boolean sInstalled;

    /**
     * Injection point: Application.onCreate, for the NYT apps without a base
     * activity to hook (Games, Cooking). Checks each time an activity starts.
     */
    public static void install(Application app) {
        if (app == null || sInstalled) {
            return;
        }
        sInstalled = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityStarted(Activity activity) {
                maybeRemind(activity);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    /** Injection point: BaseAppCompatActivity.onStart. Status-based trigger. */
    public static void maybeRemind(Activity activity) {
        // Check after the activity settles, so a cold start has loaded the
        // account. Only when the account is signed in but has no active
        // entitlement.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            String level = currentLevel();
            Log.i(TAG, "Subscription level: " + level);
            if (REGISTERED.equals(level)) {
                prompt(activity);
            } else if (level != null) {
                cancelNotification(activity);
            }
        }, 1500L);
    }

    /** Injection point: GatewayFragmentCard.onActivityCreated. Fallback trigger. */
    public static void onGatewayShown(Object fragment) {
        // The gateway is the app's own "no active entitlement" verdict, so it
        // is enough on its own; but if the status read is working, keep to the
        // same REGISTERED rule so a subscribed user never sees it.
        String level = currentLevel();
        if (level != null && !REGISTERED.equals(level)) {
            return;
        }
        prompt(activityOf(fragment));
    }

    private static void prompt(Activity activity) {
        try {
            final String url = renewUrl();
            if (url == null || url.trim().isEmpty()) {
                return;
            }
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (!isOnline(activity)) {
                return;
            }

            final SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            final long now = System.currentTimeMillis();
            final long lastShown = prefs.getLong(KEY_LAST_SHOWN, 0L);
            if (lastShown > installedAt(activity) && now - lastShown < COOLDOWN_MS) {
                return;
            }
            prefs.edit().putLong(KEY_LAST_SHOWN, now).apply();

            final String target = url.trim();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                final boolean[] renewed = {false};
                AlertDialog dialog = new AlertDialog.Builder(activity)
                        .setTitle(TITLE)
                        .setMessage(MESSAGE)
                        .setPositiveButton("Renew pass", (d, which) -> {
                            renewed[0] = true;
                            cancelNotification(activity);
                            open(activity, target);
                        })
                        .setNegativeButton("Not now", null)
                        .setCancelable(true)
                        .setOnDismissListener(d -> {
                            if (!renewed[0]) {
                                postNotification(activity, target);
                            }
                        })
                        .create();
                // A stray tap outside should not lose the reminder.
                dialog.setCanceledOnTouchOutside(false);
                dialog.show();
            }, 1500L);
        } catch (Throwable t) {
            Log.i(TAG, "Library pass reminder skipped", t);
        }
    }

    // Leaves the reminder in the notification shade. Tapping it opens the
    // redeem link. Nothing happens if notifications are turned off for NYT.
    private static void postNotification(Context context, String url) {
        try {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) {
                return;
            }
            manager.createNotificationChannel(new NotificationChannel(
                    CHANNEL_ID, TITLE, NotificationManager.IMPORTANCE_DEFAULT));
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            PendingIntent tap = PendingIntent.getActivity(context, NOTIFICATION_ID, intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            Notification notification = new Notification.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_popup_reminder)
                    .setContentTitle(TITLE)
                    .setContentText("Tap to renew your Library Pass.")
                    .setStyle(new Notification.BigTextStyle().bigText(MESSAGE + " Tap to renew."))
                    .setContentIntent(tap)
                    .setAutoCancel(true)
                    .build();
            manager.notify(NOTIFICATION_ID, notification);
        } catch (Throwable t) {
            Log.i(TAG, "Could not post the reminder notification", t);
        }
    }

    private static void cancelNotification(Context context) {
        try {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.cancel(NOTIFICATION_ID);
            }
        } catch (Throwable ignored) {
        }
    }

    // When the app was last installed or updated. A reminder shown before then
    // does not count toward the wait.
    private static long installedAt(Context context) {
        try {
            return context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0)
                    .lastUpdateTime;
        } catch (Throwable t) {
            return 0L;
        }
    }

    private static Activity activityOf(Object fragment) {
        if (fragment == null) {
            return null;
        }
        try {
            Method getActivity = fragment.getClass().getMethod("getActivity");
            Object activity = getActivity.invoke(fragment);
            return (activity instanceof Activity) ? (Activity) activity : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean isOnline(Context context) {
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) {
                return true;
            }
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return capabilities != null
                    && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Throwable t) {
            return true;
        }
    }

    private static void open(Activity activity, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable t) {
            Log.i(TAG, "Could not open the renew URL", t);
        }
    }
}
