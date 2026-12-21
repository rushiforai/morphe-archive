package com.hamondev.shevery.api;

import android.content.BroadcastReceiver;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Process;

/**
 * Native ContentProvider for the Shevery Privilege API ({@code <packageName>.shevery}).
 */
public class SheveryProvider extends ContentProvider {

    public static final String METHOD_SEND_BINDER = SheveryApiConstants.METHOD_SEND_BINDER;
    public static final String METHOD_GET_BINDER = SheveryApiConstants.METHOD_GET_BINDER;
    public static final String METHOD_REQUEST_BINDER = SheveryApiConstants.METHOD_REQUEST_BINDER;
    public static final String ACTION_BINDER_RECEIVED = SheveryApiConstants.ACTION_BINDER_RECEIVED;

    private static volatile boolean enableMultiProcess = false;
    private static volatile boolean isProviderProcess = false;
    private static volatile BroadcastReceiver multiProcessReceiver;

    public static void enableMultiProcessSupport(boolean isProviderProc) {
        isProviderProcess = isProviderProc;
        enableMultiProcess = true;
    }

    public static synchronized void requestBinderForNonProviderProcess(Context context) {
        if (isProviderProcess || context == null) {
            return;
        }
        if (multiProcessReceiver == null) {
            multiProcessReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    IBinder extracted = callOwnProvider(ctx);
                    if (extracted != null) {
                        SheveryClient.onBinderReceived(extracted, ctx.getPackageName());
                    }
                }
            };
            IntentFilter filter = new IntentFilter(ACTION_BINDER_RECEIVED);
            if (Build.VERSION.SDK_INT >= 33) {
                context.getApplicationContext().registerReceiver(multiProcessReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                context.getApplicationContext().registerReceiver(multiProcessReceiver, filter);
            }
        }
        if (SheveryClient.connectFast(context)) {
            return;
        }
        IBinder extracted = callOwnProvider(context);
        if (extracted != null) {
            SheveryClient.onBinderReceived(extracted, context.getPackageName());
        }
    }

    private static IBinder callOwnProvider(Context context) {
        final String pkg = context.getPackageName();
        final String authority = pkg + SheveryApiConstants.PROVIDER_SUFFIX;
        try {
            ProviderInfo providerInfo = context.getPackageManager().resolveContentProvider(authority, 0);
            if (providerInfo == null || !pkg.equals(providerInfo.packageName)) {
                return null;
            }
            Bundle reply = context.getContentResolver().call(
                    Uri.parse("content://" + authority),
                    METHOD_GET_BINDER,
                    null,
                    new Bundle()
            );
            return LegacyParcelCodec.extractBinderFromBundle(reply);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public void attachInfo(Context context, ProviderInfo info) {
        super.attachInfo(context, info);
        if (info.multiprocess) {
            throw new IllegalStateException("android:multiprocess must be false");
        }
        if (!info.exported) {
            throw new IllegalStateException("android:exported must be true");
        }
        isProviderProcess = true;
    }

    @Override
    public boolean onCreate() {
        final Context ctx = getContext();
        if (ctx != null && !SheveryApiConstants.MANAGER_APPLICATION_ID.equals(ctx.getPackageName())) {
            try {
                SheveryClient.connectFast(ctx);
            } catch (Throwable ignored) {
            }
        }
        return true;
    }

    public static boolean isTrustedCallingUid(int callingUid, int myUid) {
        return callingUid == 0 || callingUid == 2000 || callingUid == myUid;
    }

    private static void enforceCallingUid(int callingUid, int myUid) {
        if (!isTrustedCallingUid(callingUid, myUid)) {
            throw new SecurityException("Unauthorized binder delivery from uid=" + callingUid);
        }
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if (extras == null) {
            extras = new Bundle();
        }
        switch (method) {
            case METHOD_SEND_BINDER: {
                enforceCallingUid(Binder.getCallingUid(), Process.myUid());
                handleSendBinder(extras);
                return new Bundle();
            }
            case SheveryApiConstants.METHOD_SEND_USER_SERVICE: {
                enforceCallingUid(Binder.getCallingUid(), Process.myUid());
                return null;
            }
            case METHOD_GET_BINDER: {
                enforceCallingUid(Binder.getCallingUid(), Process.myUid());
                return buildBinderReply();
            }
            case METHOD_REQUEST_BINDER: {
                return buildBinderReply();
            }
            default:
                return null;
        }
    }

    private void handleSendBinder(Bundle extras) {
        if (SheveryClient.pingBinder()) {
            return;
        }
        IBinder receivedBinder = LegacyParcelCodec.extractBinderFromBundle(extras);
        Context ctx = getContext();
        if (receivedBinder != null && ctx != null) {
            SheveryClient.onBinderReceived(receivedBinder, ctx.getPackageName());
            if (enableMultiProcess) {
                Intent intent = new Intent(ACTION_BINDER_RECEIVED).setPackage(ctx.getPackageName());
                ctx.sendBroadcast(intent);
            }
        }
    }

    private Bundle buildBinderReply() {
        IBinder binder = SheveryClient.getBinder();
        if (binder == null || !binder.pingBinder()) {
            return null;
        }
        return LegacyParcelCodec.createLegacyBinderBundle(binder, null);
    }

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
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
