package io.github.wunderwungiel.patches.niagara.runtime;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import java.lang.reflect.Method;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import dalvik.system.PathClassLoader;

/**
 * Does what only the shell user may do. Shizuku runs this in a process of its own; see {@link ShizukuAccess}.
 *
 * <p>{@link #SEND_CHIPS} hands One UI Home a list of status bar chips. SystemUI normally supplies the list through
 * One UI's gesture service, which only accepts callers with STATUS_BAR_SERVICE. The shell user has it. The service
 * leaves everything alone that a call does not mention, so only the source of the chip list changes. One UI keeps
 * the list in memory until it restarts or SystemUI connects again.
 */
public final class ShellService extends Binder {
    static final String DESCRIPTOR = "io.github.wunderwungiel.patches.niagara.Shell";
    static final int SEND_CHIPS = IBinder.FIRST_CALL_TRANSACTION;
    /** Grants the package WRITE_SECURE_SETTINGS for good, as adb can. */
    static final int GRANT_SETTINGS = SEND_CHIPS + 1;
    /** Sent to the caller's chip source: the code of One UI's farewell and the binder that gets the other calls. */
    static final int ATTACH = IBinder.LAST_CALL_TRANSACTION;
    /** Shizuku sends this to stop the service. */
    private static final int DESTROY = 16777115;
    private static final long REPLY_TIMEOUT_MS = 3000;
    private static final String GESTURES = "com.android.systemui.shared.recents.ILauncherProxy";
    private static final String CHIPS = "com.android.systemui.shared.launcher.IOnGoingChipProxy";
    private static final String LISTENER = "com.android.systemui.shared.launcher.IOnGoingChipListener";
    private static final String CHIP = "com.android.systemui.shared.launcher.OnGoingChipInfo";

    public ShellService() {
    }

    @Override
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        if (code == DESTROY) {
            System.exit(0);
        }
        if (code != SEND_CHIPS && code != GRANT_SETTINGS) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(DESCRIPTOR);
        try {
            if (code == SEND_CHIPS) {
                readAndSend(data);
            } else {
                grantSettings(data.readString());
            }
            reply.writeNoException();
        } catch (Exception error) {
            reply.writeException(new IllegalStateException(error.toString()));
        }
        return true;
    }

    private static void grantSettings(String packageName) throws Exception {
        Process grant = new ProcessBuilder("pm", "grant", packageName, "android.permission.WRITE_SECURE_SETTINGS")
                .redirectErrorStream(true).start();
        grant.getOutputStream().close();
        int result = grant.waitFor();
        if (result != 0) {
            throw new IllegalStateException("pm grant ended with " + result);
        }
    }

    private static void readAndSend(Parcel data) throws Exception {
        String oneUiApk = data.readString();
        IBinder source = data.readStrongBinder();
        String[] names = new String[data.readInt()];
        Rect[] positions = new Rect[names.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = data.readString();
            positions[i] = Rect.CREATOR.createFromParcel(data);
        }
        send(oneUiApk, source, names, positions);
    }

    private static void send(String oneUiApk, IBinder source, String[] names, Rect[] positions) throws Exception {
        // One UI's own classes tell the transaction codes, so an update that changes them cannot misdirect a call.
        ClassLoader oneUi = new PathClassLoader(oneUiApk, ClassLoader.getSystemClassLoader().getParent());
        int initialize = code(oneUi, GESTURES, "onInitialize");
        int register = code(oneUi, CHIPS, "registerOnGoingChipListener");
        int unregister = code(oneUi, CHIPS, "unregisterOnGoingChipListener");
        int update = code(oneUi, LISTENER, "onOngoingChipInfoChanged");
        Class<?> chip = Class.forName(CHIP, false, oneUi);
        chip.getField("mPackageName");
        chip.getField("mRectPortrait");
        chip.getField("mRectLandscape");

        IBinder gestures = gestureService();
        BlockingQueue<IBinder> listeners = new LinkedBlockingQueue<>();
        Binder chips = new Binder() {
            @Override
            protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
                if (code == register) {
                    data.enforceInterface(CHIPS);
                    listeners.add(data.readStrongBinder());
                    return true;
                }
                return super.onTransact(code, data, reply, flags);
            }
        };
        // One UI keeps the source for longer than this process lives, so the source belongs to the caller.
        Parcel attach = Parcel.obtain();
        Parcel attached = Parcel.obtain();
        attach.writeInterfaceToken(DESCRIPTOR);
        attach.writeInt(unregister);
        attach.writeStrongBinder(chips);
        source.transact(ATTACH, attach, attached, 0);
        attached.readException();
        attach.recycle();
        attached.recycle();
        Bundle bundle = new Bundle();
        // Newer than the API this is compiled against.
        Bundle.class.getMethod("putBinder", String.class, IBinder.class).invoke(bundle, CHIPS, source);
        Parcel call = Parcel.obtain();
        call.writeInterfaceToken(GESTURES);
        call.writeInt(1);
        bundle.writeToParcel(call, 0);
        gestures.transact(initialize, call, null, IBinder.FLAG_ONEWAY);
        call.recycle();
        IBinder listener = listeners.poll(REPLY_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        if (listener == null) {
            throw new IllegalStateException("One UI did not ask for the list");
        }
        Parcel list = Parcel.obtain();
        list.writeInterfaceToken(LISTENER);
        list.writeInt(names.length);
        for (int i = 0; i < names.length; i++) {
            list.writeInt(1);
            list.writeString(names[i]);
            for (int orientation = 0; orientation < 2; orientation++) {
                list.writeInt(1);
                positions[i].writeToParcel(list, 0);
            }
        }
        listener.transact(update, list, null, IBinder.FLAG_ONEWAY);
        list.recycle();
    }

    private static int code(ClassLoader oneUi, String type, String method) throws ReflectiveOperationException {
        java.lang.reflect.Field field =
                Class.forName(type + "$Stub", false, oneUi).getDeclaredField("TRANSACTION_" + method);
        field.setAccessible(true);
        return field.getInt(null);
    }

    /** Returns the connection that SystemUI already has; the shell user cannot open one of its own. */
    private static IBinder gestureService() throws Exception {
        Object activities = Class.forName("android.app.ActivityManager").getMethod("getService").invoke(null);
        Method peek = Class.forName("android.app.IActivityManager")
                .getMethod("peekService", Intent.class, String.class, String.class);
        Intent intent = new Intent("android.intent.action.QUICKSTEP_SERVICE").setPackage(CloseToIcon.ONE_UI_HOME);
        IBinder service = (IBinder) peek.invoke(activities, intent, null, "com.android.shell");
        if (service == null || !GESTURES.equals(service.getInterfaceDescriptor())) {
            throw new IllegalStateException("One UI's gesture service is not available");
        }
        return service;
    }
}
