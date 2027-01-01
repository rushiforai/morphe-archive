package app.mcpengu.extension.sbraccount;

import android.content.ComponentName;
import android.content.Context;
import android.os.Binder;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.util.Log;

/**
 * Talks to the system Samsung Account app's RequestService (com.osp.app.signin) exactly the way
 * stock SamsungAccountService does, with raw binder transacts (same opcodes as p258u8.c):
 *   transact 1 = registerCallback(clientId, clientSecret, packageName, ISACallback binder) -> registrationCode
 *   transact 3 = requestToken(requestId=123, bundle, registrationCode) -> boolean
 * The SA app answers on our ISACallback binder, transact 1: onReceiveAccessToken(reqId, ok, bundle)
 * with bundle keys cc / access_token / api_server_url / userId.
 *
 * Probe result decides:
 *  - registrationCode empty -> SA app rejected caller (signature binding) -> AIDL path impossible
 *  - token received with tokLen>40 (JWT) -> wire it into the engine as the v2/v3 bearer
 */
public final class SaAidlProbe {
    private static final String TAG = "app.mcpengu.sbr.CloudSync";
    private static final String DESCRIPTOR_SERVICE = "com.msc.sa.aidl.ISAService";
    private static final String DESCRIPTOR_CALLBACK = "com.msc.sa.aidl.ISACallback";

    public interface Result { void onResult(String summary); }

    public static void probe(Context ctx, final Result result) {
        try {
            Intent intent = new Intent();
            intent.setClassName("com.osp.app.signin", "com.msc.sa.service.RequestService");
            final Handler main = new Handler(Looper.getMainLooper());
            ServiceConnection sc = new ServiceConnection() {
                @Override public void onServiceConnected(ComponentName name, IBinder service) {
                    String summary;
                    try {
                        Binder callbackBinder = new BaseCallback();
                        String registrationCode = registerCallback(service,
                                "4oe3617251",
                                "129BA16A406063B2E69A6F8DAB843EBA",
                                "com.sec.android.app.sbrowser", callbackBinder);
                        if (registrationCode == null || registrationCode.length() == 0) {
                            summary = "SA AIDL probe: registration REJECTED (empty code) -> caller signature binding, AIDL path impossible";
                            result.onResult(summary);
                            ctx.unbindService(this);
                            return;
                        }
                        Log.i(TAG, "SA AIDL probe: registration ok, codeLen=" + registrationCode.length());
                        synchronized (BaseCallback.class) {
                            BaseCallback.sDone = false;
                            BaseCallback.sSummary = null;
                        }
                        Bundle req = new Bundle();
                        req.putStringArray("additional", new String[]{
                                "cc", "access_token", "api_server_url", "userId"});
                        boolean sent = requestToken(service, req, registrationCode);
                        if (!sent) {
                            summary = "SA AIDL probe: requestToken returned false";
                            result.onResult(summary);
                            ctx.unbindService(this);
                            return;
                        }
                        // wait up to 8 s for the async callback
                        long deadline = android.os.SystemClock.uptimeMillis() + 8000L;
                        synchronized (BaseCallback.class) {
                            while (!BaseCallback.sDone && android.os.SystemClock.uptimeMillis() < deadline) {
                                BaseCallback.class.wait(500L);
                            }
                            summary = BaseCallback.sSummary != null
                                    ? BaseCallback.sSummary
                                    : "SA AIDL probe: no callback within 8s";
                        }
                        result.onResult(summary);
                        ctx.unbindService(this);
                    } catch (Throwable t) {
                        result.onResult("SA AIDL probe failed: " + t);
                    }
                }
                @Override public void onServiceDisconnected(ComponentName name) { }
            };
            if (!ctx.bindService(intent, sc, Context.BIND_AUTO_CREATE)) {
                result.onResult("SA AIDL probe: bindService failed (cannot reach com.osp.app.signin)");
            }
        } catch (Throwable t) {
            result.onResult("SA AIDL probe exception: " + t);
        }
    }

    /** p258u8.c.y0 — transact 1 */
    private static String registerCallback(IBinder service, String clientId, String clientSecret,
                                           String packageName, Binder callback) {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR_SERVICE);
            data.writeString(clientId);
            data.writeString(clientSecret);
            data.writeString(packageName);
            data.writeStrongBinder(callback);
            service.transact(1, data, reply, 0);
            reply.readException();
            return reply.readString();
        } catch (Throwable t) {
            Log.w(TAG, "registerCallback transact failed", t);
            return null;
        } finally {
            data.recycle(); reply.recycle();
        }
    }

    /** p258u8.c.z0 — transact 3 */
    private static boolean requestToken(IBinder service, Bundle bundle, String registrationCode) {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR_SERVICE);
            data.writeInt(123);
            data.writeString(registrationCode);
            data.writeInt(1);
            bundle.writeToParcel(data, 0);
            service.transact(3, data, reply, 0);
            reply.readException();
            return reply.readInt() != 0;
        } catch (Throwable t) {
            Log.w(TAG, "requestToken transact failed", t);
            return false;
        } finally {
            data.recycle(); reply.recycle();
        }
    }

    /** p258u8.a — minimal ISACallback binder stub; only transact 1 (onReceiveAccessToken). */
    private static final class BaseCallback extends Binder implements android.os.IInterface {
        static boolean sDone = false;
        static String sSummary = null;
        BaseCallback() { attachInterface(this, DESCRIPTOR_CALLBACK); }
        @Override
        public IBinder asBinder() { return this; }
        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
            if (code == 1) {
                try {
                    data.enforceInterface(DESCRIPTOR_CALLBACK);
                    int reqId = data.readInt();
                    boolean ok = data.readInt() != 0;
                    Bundle bundle = data.readBundle();
                    if (ok && bundle != null) {
                        String token = bundle.getString("access_token");
                        String userId = bundle.getString("userId");
                        String cc = bundle.getString("cc");
                        int tokLen = token != null ? token.length() : -1;
                        int dots = 0;
                        if (token != null) for (char c : token.toCharArray()) if (c == '.') dots++;
                        synchronized (BaseCallback.class) {
                            sSummary = "SA AIDL probe SUCCESS: cc=" + cc + " userIdLen="
                                    + (userId != null ? userId.length() : -1)
                                    + " tokLen=" + tokLen + " tokDots=" + dots
                                    + " jwt=" + (dots == 2);
                            sDone = true;
                            BaseCallback.class.notifyAll();
                        }
                        reply.writeNoException();
                        return true;
                    }
                    String err = bundle != null ? bundle.getString("error_code") : null;
                    synchronized (BaseCallback.class) {
                        sSummary = "SA AIDL probe: onReceiveAccessToken ok=false error=" + err;
                        sDone = true;
                        BaseCallback.class.notifyAll();
                    }
                    reply.writeNoException();
                    return true;
                } catch (Throwable t) {
                    synchronized (BaseCallback.class) {
                        sSummary = "SA AIDL probe callback exception: " + t;
                        sDone = true;
                        BaseCallback.class.notifyAll();
                    }
                    return true;
                }
            }
            try {
                return super.onTransact(code, data, reply, flags);
            } catch (android.os.RemoteException re) {
                return false;
            }
        }
    }
}
