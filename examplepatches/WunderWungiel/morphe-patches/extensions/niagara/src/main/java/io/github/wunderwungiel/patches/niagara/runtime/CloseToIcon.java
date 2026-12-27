package io.github.wunderwungiel.patches.niagara.runtime;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Build;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.os.RemoteException;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Makes One UI's closing animation end at the app's icon in Niagara.
 *
 * <p>One UI tells Niagara which app is closing but ignores the icon position it gets back. It does obey its list
 * of status bar chips, which gives a position per app. After a return to the home screen this collects the
 * positions of the visible icons and, if they changed, has {@link ShellService} send them as that list.
 * Without Shizuku nothing changes. All methods run on the main thread unless noted.
 */
public final class CloseToIcon {
    static final String ONE_UI_HOME = "com.sec.android.app.launcher";
    private static final String TAG = "NiagaraCloseToIcon";
    private static final String CONTRACT = "gesture_nav_contract_v1";
    /** Lets the home screen settle after it gains focus. */
    private static final long SETTLE_MS = 500;

    /** Each attempt starts a process, so give up when One UI keeps refusing. */
    private static final int MAX_FAILURES = 3;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> home = new WeakReference<>(null);
    /** True from a return home until the positions are read. Niagara then shows the list from the top. */
    private static boolean returned = true;
    private static boolean sending;
    private static int failures;
    /** Belongs to the One UI Home process, so a different one means that it restarted and lost the list. */
    private static IBinder oneUi;
    private static IBinder sentTo;
    /** Null if One UI does not have the list. */
    private static Map<String, Rect> sent;
    /** The source of the list that One UI has or is about to get. */
    private static ChipSource source;

    private CloseToIcon() {
    }

    /**
     * Keeps Niagara from covering the icon of the closing app with a copy, which it shows for 800 ms because One UI
     * never says that its animation is over. The copy stays in place when the list is scrolled in that time.
     *
     * <p>Both patches that hook the Home intent call this, in any order, so it also notes One UI's binder.
     */
    static void takeContract(Intent intent) {
        try {
            if (intent == null || !"samsung".equalsIgnoreCase(Build.MANUFACTURER)) {
                return;
            }
            Bundle closing = intent.getBundleExtra(CONTRACT);
            if (closing == null) {
                return;
            }
            intent.removeExtra(CONTRACT);
            Message callback = (Message) closing.getParcelable("android.intent.extra.REMOTE_CALLBACK");
            if (callback != null && callback.replyTo != null) {
                oneUi = callback.replyTo.getBinder();
            }
        } catch (Throwable error) {
            Log.w(TAG, "Cannot read the closing app", error);
        }
    }

    /** Called at the start of {@code HomeActivity.onNewIntent}. */
    public static void onHomeIntent(Activity activity, Intent intent) {
        takeContract(intent);
        try {
            if (intent == null || !intent.hasCategory(Intent.CATEGORY_HOME)) {
                return;
            }
            // With focus, Niagara was already the front app, and Home may open its search page instead.
            returned = !activity.hasWindowFocus();
        } catch (Throwable error) {
            Log.w(TAG, "Cannot read the Home intent", error);
        }
    }

    /** Called at the start of {@code HomeActivity.onWindowFocusChanged}. */
    public static void onHomeFocusChanged(Activity activity, boolean hasFocus) {
        try {
            HANDLER.removeCallbacks(REFRESH);
            if (hasFocus && returned && "samsung".equalsIgnoreCase(Build.MANUFACTURER)) {
                home = new WeakReference<>(activity);
                HANDLER.postDelayed(REFRESH, SETTLE_MS);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Cannot handle the focus change", error);
        }
    }

    private static final Runnable REFRESH = new Runnable() {
        @Override
        public void run() {
            try {
                Activity activity = home.get();
                if (activity == null || sending || failures >= MAX_FAILURES || !ShizukuAccess.isGranted(activity)) {
                    return;
                }
                returned = false;
                loadApps(activity.getApplicationContext());
            } catch (Throwable error) {
                Log.w(TAG, "Cannot use Shizuku", error);
            }
        }
    };

    /** Listing the apps takes a moment, so it happens on another thread. */
    private static void loadApps(final Context context) {
        new Thread(() -> {
            try {
                PackageManager packages = context.getPackageManager();
                List<ResolveInfo> apps = packages.queryIntentActivities(
                        new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
                String oneUiApk = packages.getApplicationInfo(ONE_UI_HOME, 0).sourceDir;
                HANDLER.post(() -> findIcons(apps, oneUiApk));
            } catch (Throwable error) {
                Log.w(TAG, "Cannot list the apps", error);
            }
        }, TAG).start();
    }

    private static void findIcons(List<ResolveInfo> apps, String oneUiApk) {
        Activity activity = home.get();
        if (activity == null || sending) {
            return;
        }
        if (!activity.hasWindowFocus()
                || activity.getResources().getConfiguration().orientation != Configuration.ORIENTATION_PORTRAIT) {
            returned = true;
            return;
        }
        try {
            IconFinder finder = new IconFinder(activity);
            Map<String, Rect> icons = new LinkedHashMap<>();
            for (ResolveInfo app : apps) {
                String name = app.activityInfo.packageName;
                if (!icons.containsKey(name)) {
                    Rect position = finder.find(new ComponentName(name, app.activityInfo.name));
                    if (position != null) {
                        icons.put(name, position);
                    }
                    if (finder.isScrolled()) {
                        break;
                    }
                }
            }
            // The user already opened the alphabet or the search page. The last positions still apply, because
            // Niagara goes back to the top of its list later; the next return home checks them again.
            if (icons.isEmpty() || finder.isScrolled()) {
                Log.i(TAG, "Kept the last positions: " + (icons.isEmpty() ? "no icons" : "list is scrolled"));
                return;
            }
            if (!icons.equals(sent) || oneUi != sentTo) {
                send(activity, icons, oneUiApk);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Cannot find the icons", error);
        }
    }

    private static void send(Context context, Map<String, Rect> icons, String oneUiApk) {
        IBinder target = oneUi;
        ChipSource chips = new ChipSource();
        source = chips;
        sent = null;
        sending = true;
        ShizukuAccess.call(context, ShellService.SEND_CHIPS, data -> {
            data.writeString(oneUiApk);
            data.writeStrongBinder(chips);
            data.writeInt(icons.size());
            for (Map.Entry<String, Rect> icon : icons.entrySet()) {
                data.writeString(icon.getKey());
                icon.getValue().writeToParcel(data, 0);
            }
        }, (success, reached) -> {
            sending = false;
            if (success) {
                sent = source == chips ? icons : null;
                sentTo = target;
                failures = 0;
                Log.i(TAG, "Sent " + icons.size() + " icon positions");
            } else if (reached) {
                failures++;
            }
        });
    }

    /**
     * Stands in for SystemUI as One UI's source of chips. One UI says goodbye to it when SystemUI connects again,
     * for example after a crash, and then uses SystemUI's list. The next return home sends the positions again.
     */
    private static final class ChipSource extends Binder {
        private int farewell;
        private IBinder service;

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == ShellService.ATTACH) {
                data.enforceInterface(ShellService.DESCRIPTOR);
                synchronized (this) {
                    farewell = data.readInt();
                    service = data.readStrongBinder();
                }
                reply.writeNoException();
                return true;
            }
            IBinder target;
            synchronized (this) {
                if (service == null || code < FIRST_CALL_TRANSACTION || code > LAST_CALL_TRANSACTION) {
                    return super.onTransact(code, data, reply, flags);
                }
                target = code == farewell ? null : service;
            }
            if (target == null) {
                HANDLER.post(() -> {
                    // A newer list also ends the previous source.
                    if (source == this) {
                        source = null;
                        sent = null;
                        Log.i(TAG, "One UI dropped the icon positions");
                    }
                });
                return true;
            }
            Parcel copy = Parcel.obtain();
            try {
                copy.appendFrom(data, 0, data.dataSize());
                return target.transact(code, copy, reply, flags);
            } finally {
                copy.recycle();
            }
        }
    }
}
