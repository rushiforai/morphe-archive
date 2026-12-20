package dev.jason.gboardpatches.extension.lanftp.android;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

public final class LanFtpStatusProvider extends ContentProvider {
    public static final String AUTHORITY_SUFFIX = ".lan_ftp_status";
    private static final String PROGRESS_PATH = "progress";
    public static final String METHOD_GET_STATUS = "get_status";
    public static final String METHOD_KICK_SESSION = "kick_session";
    public static final String KEY_ACTIVE = "active", KEY_STATUS = "status", KEY_ENDPOINT = "endpoint",
            KEY_CLIENT_COUNT = "client_count", KEY_CLIENTS = "clients", KEY_TRANSFER_COUNT = "transfer_count",
            KEY_RESUME_SUPPORTED = "resume_supported", KEY_SUCCESS = "success",
            KEY_PASSWORD_REVISION = "password_revision", KEY_STARTUP_FAILED = "startup_failed";

    public static Uri contentUri(Context context) {
        if (context == null) throw new IllegalArgumentException("Context is required");
        return Uri.parse("content://" + context.getPackageName() + AUTHORITY_SUFFIX);
    }

    public static Uri progressUri(Context context) {
        return contentUri(context).buildUpon().appendPath(PROGRESS_PATH).build();
    }

    public static boolean isProgressUri(Uri uri) {
        return uri != null && PROGRESS_PATH.equals(uri.getLastPathSegment());
    }

    @Override public boolean onCreate() { return true; }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        try {
            return handleCall(method, arg, extras);
        } catch (Throwable throwable) {
            if (METHOD_GET_STATUS.equals(method)) return toBundle(LanFtpRuntimeStatus.unavailable());
            if (METHOD_KICK_SESSION.equals(method)) {
                Bundle res = new Bundle();
                res.putBoolean(KEY_SUCCESS, false);
                return res;
            }
            return null;
        }
    }

    private Bundle handleCall(String method, String arg, Bundle extras) {
        if (METHOD_KICK_SESSION.equals(method)) {
            Bundle res = new Bundle();
            res.putBoolean(KEY_SUCCESS, LanFtpService.kickSession(arg));
            return res;
        }
        if (!METHOD_GET_STATUS.equals(method)) return null;
        LanFtpRuntimeStatus published = LanFtpRuntimeRegistry.snapshot();
        LanFtpRuntimeStatus runtime = runtimeForServiceState(published, LanFtpService.isServiceCreated());
        if (runtime != published) LanFtpRuntimeRegistry.publish(runtime);
        return toBundle(runtime);
    }

    static LanFtpRuntimeStatus runtimeForServiceState(LanFtpRuntimeStatus runtime, boolean serviceCreated) {
        LanFtpRuntimeStatus safe = runtime == null ? LanFtpRuntimeStatus.stopped() : runtime;
        if (serviceCreated || safe.startupFailed) return safe;
        if (safe.active || "Starting".equals(safe.status) || "Stopping".equals(safe.status)) {
            return LanFtpRuntimeStatus.stopped();
        }
        return safe;
    }

    static Bundle toBundle(LanFtpRuntimeStatus s) {
        Bundle b = new Bundle();
        b.putBoolean(KEY_ACTIVE, s.active);
        b.putBoolean(KEY_STARTUP_FAILED, s.startupFailed);
        b.putString(KEY_STATUS, s.status);
        b.putString(KEY_ENDPOINT, s.endpoint);
        b.putInt(KEY_CLIENT_COUNT, s.clientCount());
        b.putInt(KEY_TRANSFER_COUNT, s.transferCount);
        b.putBoolean(KEY_RESUME_SUPPORTED, s.resumeSupported);
        b.putLong(KEY_PASSWORD_REVISION, s.passwordRevision);
        b.putParcelableArrayList(KEY_CLIENTS, LanFtpSessionBundleCodec.encode(s.clients));
        return b;
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] sa, String so) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] sa) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] sa) { return 0; }
}
