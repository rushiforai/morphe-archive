package com.theshoqanebi.morphi.agent;

import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

/**
 * Starts the agent. Android creates providers before the app's own code runs,
 * whatever that code is written in, so nothing in the app has to be changed.
 * It is not exported and offers no data.
 */
public final class AgentProvider extends ContentProvider {
    static final String TAG = "MorphiAgent";

    @Override
    public boolean onCreate() {
        // The agent must never be the reason the app does not start.
        try {
            Context context = getContext();
            if (context == null || Build.VERSION.SDK_INT < 29) return true;
            Context application = context.getApplicationContext();
            PairingPrompt prompt = new PairingPrompt();
            if (application instanceof Application) {
                ((Application) application).registerActivityLifecycleCallbacks(prompt);
            }
            Settings settings = Settings.read(context);
            Agent agent = new Agent(context, settings, settings.port, prompt, null);
            Thread thread = new Thread(agent, "morphi-agent");
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY);
            thread.start();
        } catch (Throwable e) {
            Log.e(TAG, "The agent could not start", e);
        }
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] p, String s, String[] a, String o) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String s, String[] a) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String s, String[] a) {
        return 0;
    }
}
