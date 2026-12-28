package xyz.urro.motioncues;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Receives activity readings, and the reasons to subscribe to them again. */
public final class SampleReceiver extends BroadcastReceiver {
    static final String RENEW = "xyz.urro.motioncues.RENEW";

    @Override public void onReceive(Context context, Intent intent) {
        if (RENEW.equals(intent.getAction())) AutoStart.renew(goAsync());
        else if (Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction())) AutoStart.updated();
        else AutoStart.received(intent);
    }
}
