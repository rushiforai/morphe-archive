package com.theshoqanebi.morphi.agent;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

/** While Data Explorer is bound to it, Android does not freeze the agent. */
public final class KeepAliveService extends Service {
    @Override
    public IBinder onBind(Intent intent) {
        WokenAgent.setBound(true);
        return new Binder();
    }

    @Override
    public boolean onUnbind(Intent intent) {
        WokenAgent.setBound(false);
        return false;
    }
}
