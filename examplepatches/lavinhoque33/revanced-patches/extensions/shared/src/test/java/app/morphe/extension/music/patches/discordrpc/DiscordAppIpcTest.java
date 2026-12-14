/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.discordrpc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowBinder;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class DiscordAppIpcTest {
    @Test
    public void onlyDiscordUidCanDeliverFramesEvenWhenRuntimeBindsTheService() throws RemoteException {
        int discordUid = 12_345;
        int runtimeUid = 12_346;
        class Callback extends DiscordAppIpc.Callback {
            int messages;

            Callback() {
                super(discordUid);
            }

            @Override void onMessage(String frame) { messages++; }
            @Override void onClosed(int code, String reason) { throw new AssertionError("Unexpected close"); }
        }
        Callback callback = new Callback();
        try {
            ShadowBinder.setCallingUid(runtimeUid);
            assertThrows(SecurityException.class, () -> deliver(callback));
            assertEquals(0, callback.messages);

            ShadowBinder.setCallingUid(discordUid);
            deliver(callback);
            assertEquals(1, callback.messages);
        } finally {
            ShadowBinder.reset();
        }
    }

    private static void deliver(IBinder callback) throws RemoteException {
        Parcel request = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            request.writeInterfaceToken("com.discord.socialsdk.rpc.IDiscordRpcCallback");
            request.writeString("{\"evt\":\"READY\"}");
            callback.transact(IBinder.FIRST_CALL_TRANSACTION, request, reply, 0);
            reply.readException();
        } finally {
            request.recycle();
            reply.recycle();
        }
    }
}
