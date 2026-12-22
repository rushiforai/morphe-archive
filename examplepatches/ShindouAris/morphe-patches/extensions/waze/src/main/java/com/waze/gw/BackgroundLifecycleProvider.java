package com.waze.gw;

import android.app.Activity;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Tracks Waze UI activities across the process so API-started headless sessions
 * yield ownership as soon as the user opens Waze, while ignoring the translucent
 * Data API consent prompt ({@link ApiConsentActivity}).
 */
public final class BackgroundLifecycleProvider extends ContentProvider
        implements Application.ActivityLifecycleCallbacks {
    private static final String CONSENT_ACTIVITY = "com.waze.gw.ApiConsentActivity";

    private static final Set<Activity> activeActivities =
            Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Set<Activity> resumedActivities =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private static Application installedApp;
    private static BackgroundLifecycleProvider observer;

    public static synchronized void install(Context context) {
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        if (!(appContext instanceof Application)) return;
        Application application = (Application) appContext;
        if (installedApp == application) return;
        if (installedApp != null && observer != null) {
            installedApp.unregisterActivityLifecycleCallbacks(observer);
        }
        activeActivities.clear();
        resumedActivities.clear();
        installedApp = application;
        observer = new BackgroundLifecycleProvider();
        application.registerActivityLifecycleCallbacks(observer);
    }

    static synchronized boolean hasAnyUserActivity() {
        return !activeActivities.isEmpty();
    }

    static synchronized boolean hasForegroundUserActivity() {
        return !resumedActivities.isEmpty();
    }

    private static boolean isUserActivity(Activity activity) {
        return activity != null && !CONSENT_ACTIVITY.equals(activity.getClass().getName());
    }

    @Override
    public boolean onCreate() {
        install(getContext());
        return true;
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        if (!isUserActivity(activity)) return;
        synchronized (BackgroundLifecycleProvider.class) {
            activeActivities.add(activity);
        }
        BackgroundSession.onUserTakeover();
    }

    @Override
    public void onActivityStarted(Activity activity) {
        if (!isUserActivity(activity)) return;
        synchronized (BackgroundLifecycleProvider.class) {
            activeActivities.add(activity);
        }
        BackgroundSession.onUserTakeover();
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (!isUserActivity(activity)) return;
        synchronized (BackgroundLifecycleProvider.class) {
            activeActivities.add(activity);
            resumedActivities.add(activity);
        }
        BackgroundSession.onUserTakeover();
        BackgroundAudioGate.sync(activity);
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (!isUserActivity(activity)) return;
        synchronized (BackgroundLifecycleProvider.class) {
            resumedActivities.remove(activity);
        }
        BackgroundAudioGate.sync(activity);
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (!isUserActivity(activity)) return;
        synchronized (BackgroundLifecycleProvider.class) {
            activeActivities.remove(activity);
            resumedActivities.remove(activity);
        }
        BackgroundAudioGate.sync(activity);
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (!isUserActivity(activity)) return;
        synchronized (BackgroundLifecycleProvider.class) {
            activeActivities.remove(activity);
            resumedActivities.remove(activity);
        }
        BackgroundAudioGate.sync(activity);
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }
}
