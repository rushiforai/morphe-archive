package dev.jason.gboardpatches.extension.websearch;

import android.content.*;
import android.net.Uri;
import android.os.*;
import android.util.Log;

public final class GboardFloatingWebSearchLauncher {
    private static final String TAG = "GboardPatches", SERVICE_DESCRIPTOR = "android.support.customtabs.ICustomTabsService",
            CALLBACK_DESCRIPTOR = "android.support.customtabs.ICustomTabsCallback",
            EXTRA_SESSION = "android.support.customtabs.extra.SESSION", EXTRA_TITLE_VISIBILITY = "android.support.customtabs.extra.TITLE_VISIBILITY",
            EXTRA_ENABLE_INSTANT_APPS = "android.support.customtabs.extra.EXTRA_ENABLE_INSTANT_APPS",
            EXTRA_INITIAL_ACTIVITY_HEIGHT_PX = "androidx.browser.customtabs.extra.INITIAL_ACTIVITY_HEIGHT_PX",
            EXTRA_ACTIVITY_HEIGHT_RESIZE_BEHAVIOR = "androidx.browser.customtabs.extra.ACTIVITY_HEIGHT_RESIZE_BEHAVIOR";
    private static final long CONNECTION_TIMEOUT_MS = 2_500L;
    private static final int TRANSACTION_WARMUP = 2, TRANSACTION_NEW_SESSION = 3, CALLBACK_EXTRA_WITH_RESULT = 7,
            CALLBACK_GET_INTERFACE_VERSION = 16_777_215, CALLBACK_INTERFACE_VERSION = 1;

    private GboardFloatingWebSearchLauncher() {}

    public static boolean open(Context context, GboardFloatingWebSearchSettingsSnapshot settings) {
        try {
            if (context == null || settings == null || !settings.isEnabled()) return false;
            Context app = context.getApplicationContext(), launchCtx = app != null ? app : context;
            for (String pkg : GboardCustomTabsProviderResolver.launchCandidates(launchCtx, settings.getBrowserProvider(), settings.getStartPageUrl())) {
                if (new OneShotLaunch(launchCtx, pkg, settings).bind()) return true;
            }
            return openRegularBrowser(launchCtx, settings);
        } catch (Throwable f) { logFailure("Unable to prepare browser launch", f); return openRegularBrowser(context, settings); }
    }

    static int initialHeightPx(Context ctx, GboardFloatingWebSearchSettingsSnapshot s) {
        return Math.max(1, Math.round(ctx.getResources().getDisplayMetrics().heightPixels * s.getInitialHeightPercent() / 100.0f));
    }

    private static boolean openRegularBrowser(Context ctx, GboardFloatingWebSearchSettingsSnapshot s) {
        try {
            if (ctx == null || s == null) return false;
            Uri uri = Uri.parse(s.getStartPageUrl()); String sel = s.getBrowserProvider();
            return (!GboardFloatingWebSearchSettings.BROWSER_SYSTEM_DEFAULT.equals(sel) && startViewIntent(ctx, uri, sel, null))
                    || startViewIntent(ctx, uri, null, null);
        } catch (Throwable f) { logFailure("Unable to prepare regular browser launch", f); return false; }
    }

    private static boolean launchCustomTab(Context ctx, String pkg, GboardFloatingWebSearchSettingsSnapshot s, IBinder binder) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(s.getStartPageUrl())).setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        Bundle b = new Bundle(); b.putBinder(EXTRA_SESSION, binder);
        i.putExtras(b).putExtra(EXTRA_TITLE_VISIBILITY, 1).putExtra(EXTRA_ENABLE_INSTANT_APPS, true)
                .putExtra(EXTRA_INITIAL_ACTIVITY_HEIGHT_PX, initialHeightPx(ctx, s)).putExtra(EXTRA_ACTIVITY_HEIGHT_RESIZE_BEHAVIOR, 0);
        return startViewIntent(ctx, i.getData(), pkg, i);
    }

    private static boolean startViewIntent(Context ctx, Uri uri, String pkg, Intent prepared) {
        Intent i = prepared != null ? prepared : new Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (prepared == null && pkg != null) i.setPackage(pkg);
        try { ctx.startActivity(i); return true; } catch (Throwable f) { logFailure("Unable to launch browser package=" + pkg, f); return false; }
    }

    private static boolean transactService(IBinder svc, int code, IBinder cb) {
        Parcel d = Parcel.obtain(), r = Parcel.obtain();
        try {
            d.writeInterfaceToken(SERVICE_DESCRIPTOR);
            if (cb != null) d.writeStrongBinder(cb); else d.writeLong(0L);
            if (!svc.transact(code, d, r, 0)) return false;
            r.readException(); return r.readInt() != 0;
        } catch (Throwable ignored) { return false; } finally { r.recycle(); d.recycle(); }
    }

    private static void logFailure(String msg, Throwable f) { try { Log.w(TAG, msg, f); } catch (Throwable ignored) {} }

    private static final class OneShotLaunch implements ServiceConnection {
        private final Context context; private final String providerPackage; private final GboardFloatingWebSearchSettingsSnapshot settings;
        private final Handler mainHandler = new Handler(Looper.getMainLooper()); private final Runnable timeout = this::fallback;
        private final IBinder sessionCallback = new SessionCallbackBinder(); private boolean bound, finished;

        OneShotLaunch(Context ctx, String pkg, GboardFloatingWebSearchSettingsSnapshot s) { context = ctx; providerPackage = pkg; settings = s; }

        boolean bind() {
            try {
                if (providerPackage == null) return false;
                bound = context.bindService(new Intent(GboardCustomTabsProviderResolver.CUSTOM_TABS_SERVICE_ACTION).setPackage(providerPackage), this, Context.BIND_AUTO_CREATE);
                if (!bound) return false;
                if (!mainHandler.postDelayed(timeout, CONNECTION_TIMEOUT_MS)) { complete(); return false; }
                return true;
            } catch (Throwable f) { logFailure("Unable to bind Custom Tabs provider=" + providerPackage, f); complete(); return false; }
        }

        @Override public void onServiceConnected(ComponentName name, IBinder service) {
            try {
                if (isFinished()) return;
                transactService(service, TRANSACTION_WARMUP, null);
                if (!transactService(service, TRANSACTION_NEW_SESSION, sessionCallback) || !launchCustomTab(context, providerPackage, settings, sessionCallback)) { fallback(); return; }
                complete();
            } catch (Throwable f) { logFailure("Unable to launch Custom Tab provider=" + providerPackage, f); fallback(); }
        }

        @Override public void onServiceDisconnected(ComponentName name) {
            try { fallback(); } catch (Throwable f) { logFailure("Custom Tabs disconnect fallback failed", f); complete(); }
        }

        private void fallback() {
            if (!complete()) return;
            try { openRegularBrowser(context, settings); } catch (Throwable f) { logFailure("Regular browser fallback failed", f); }
        }

        private synchronized boolean isFinished() { return finished; }

        private boolean complete() {
            boolean unbind; synchronized (this) { if (finished) return false; finished = true; unbind = bound; bound = false; }
            try { mainHandler.removeCallbacks(timeout); } catch (Throwable f) { logFailure("Unable to remove Custom Tabs timeout", f); }
            if (unbind) try { context.unbindService(this); } catch (Throwable f) { logFailure("Unable to unbind Custom Tabs provider=" + providerPackage, f); }
            return true;
        }
    }

    private static final class SessionCallbackBinder extends Binder {
        @Override protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == INTERFACE_TRANSACTION) { if (reply != null) reply.writeString(CALLBACK_DESCRIPTOR); return true; }
            if (code == CALLBACK_GET_INTERFACE_VERSION) { if (reply != null) { reply.writeNoException(); reply.writeInt(CALLBACK_INTERFACE_VERSION); } return true; }
            if (code >= 2 && code <= 12) {
                data.enforceInterface(CALLBACK_DESCRIPTOR);
                if (reply != null) { reply.writeNoException(); if (code == CALLBACK_EXTRA_WITH_RESULT) reply.writeInt(0); }
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    }
}
