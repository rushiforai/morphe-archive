/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-13.
 */

package app.morphe.extension.shared.runtime;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;

/** One lookup for the chosen package, never an inventory or a launch request. */
public final class MusicTargetProtocol {
    public static final String SERVICE = RuntimeProtocol.PACKAGE + ".MusicTargetService";
    public static final String MUSIC_HOST = "music.youtube.com";
    public static final String WATCH_URL = "https://" + MUSIC_HOST + "/watch?v=";

    private static final String DESCRIPTOR = RuntimeProtocol.PACKAGE + ".IMusicTarget";
    private static final int LOOKUP = IBinder.FIRST_CALL_TRANSACTION;
    private static final int VERSION = 1;
    private static final int MAX_URI_LENGTH = 4096;
    private static final int MAX_PARCEL_SIZE = 10 * 1024;
    private static final Pattern PACKAGE_NAME = Pattern.compile("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+");
    private static final Pattern WATCH_LINK = Pattern.compile(Pattern.quote(WATCH_URL) + "[A-Za-z0-9_-]{11}");

    private MusicTargetProtocol() {}

    public static boolean isTargetPackage(String packageName) {
        return packageName != null && packageName.length() <= 255 && !RuntimeProtocol.YOUTUBE.equals(packageName)
                && PACKAGE_NAME.matcher(packageName).matches();
    }

    public static boolean isMusicLink(String url) {
        if (url == null || url.length() > MAX_URI_LENGTH) return false;

        try {
            URI uri = new URI(url);
            return ("https".equals(uri.getScheme()) || "vnd.youtube.music".equals(uri.getScheme()))
                    && MUSIC_HOST.equals(uri.getRawAuthority());
        } catch (URISyntaxException invalid) {
            return false;
        }
    }

    public static boolean isWatchLink(String url) {
        return url != null && WATCH_LINK.matcher(url).matches();
    }

    public static final class Target {
        private static final int LAUNCHER = 1;
        private static final int ORIGINAL_LINK = 2;
        private static final int WATCH_LINK = 3;

        public final ComponentName launcher;
        private final int route;

        private Target(ComponentName launcher, int route) {
            this.launcher = launcher;
            this.route = route;
        }

        public boolean handlesLink() {
            return route != LAUNCHER;
        }

        public boolean useWatchLink() {
            return route == WATCH_LINK;
        }
    }

    /** Null if the package has no accessible launcher or the endpoint is unavailable. */
    public static Target lookup(IBinder service, String packageName, String original, String watch)
            throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            data.writeInt(VERSION);
            data.writeString(packageName);
            data.writeString(original);
            data.writeString(watch);
            if (!service.transact(LOOKUP, data, reply, 0)) return null;

            reply.readException();
            String launcher = reply.readString();
            if (launcher == null) return null;

            int route = reply.readInt();
            if (route < Target.LAUNCHER || route > Target.WATCH_LINK || reply.dataAvail() != 0) return null;
            return new Target(new ComponentName(packageName, launcher), route);
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static final class Endpoint extends Binder {
        private final Context context;

        public Endpoint(Context context) {
            this.context = context;
        }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != LOOKUP) return super.onTransact(code, data, reply, flags);
            if (reply == null || (flags & FLAG_ONEWAY) != 0 || data.dataSize() > MAX_PARCEL_SIZE) return false;

            data.enforceInterface(DESCRIPTOR);
            if (data.readInt() != VERSION || !RuntimeProtocol.caller(context, RuntimeProtocol.YOUTUBE)) return false;

            String packageName = data.readString();
            String original = data.readString();
            String watch = data.readString();
            if (data.dataAvail() != 0 || !validRequest(packageName, original, watch)) return false;

            Target target;
            long identity = Binder.clearCallingIdentity();
            try {
                target = find(context.getPackageManager(), packageName, original, watch);
            } finally {
                Binder.restoreCallingIdentity(identity);
            }

            reply.writeNoException();
            reply.writeString(target == null ? null : target.launcher.getClassName());
            if (target != null) reply.writeInt(target.route);
            return true;
        }
    }

    static boolean validRequest(String packageName, String original, String watch) {
        return isTargetPackage(packageName) && (original == null ? watch == null : isMusicLink(original))
                && (watch == null || isWatchLink(watch));
    }

    /** Used in YouTube first, and by Runtime with its launcher visibility if the package is hidden there. */
    public static Target find(PackageManager manager, String packageName, String original, String watch) {
        Intent launchIntent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        launchIntent.setPackage(packageName);
        ActivityInfo launcher = findAccessibleActivity(manager, launchIntent, 0);
        if (launcher == null) return null;

        int route = Target.LAUNCHER;
        if (handlesLink(manager, packageName, original)) {
            route = Target.ORIGINAL_LINK;
        } else if (handlesLink(manager, packageName, watch)) {
            route = Target.WATCH_LINK;
        }
        return new Target(new ComponentName(packageName, launcher.name), route);
    }

    private static boolean handlesLink(PackageManager manager, String packageName, String url) {
        if (url == null) return false;

        Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        viewIntent.setPackage(packageName);
        return findAccessibleActivity(manager, viewIntent, PackageManager.MATCH_DEFAULT_ONLY) != null;
    }

    private static ActivityInfo findAccessibleActivity(PackageManager manager, Intent intent, int flags) {
        for (ResolveInfo resolved : manager.queryIntentActivities(intent, flags)) {
            ActivityInfo activity = resolved.activityInfo;
            if (activity == null || !intent.getPackage().equals(activity.packageName) || !activity.exported
                    || (activity.applicationInfo.flags & ApplicationInfo.FLAG_SUSPENDED) != 0) continue;

            if (activity.permission == null
                    || manager.checkPermission(activity.permission, RuntimeProtocol.YOUTUBE)
                    == PackageManager.PERMISSION_GRANTED) {
                return activity;
            }
        }
        return null;
    }
}
