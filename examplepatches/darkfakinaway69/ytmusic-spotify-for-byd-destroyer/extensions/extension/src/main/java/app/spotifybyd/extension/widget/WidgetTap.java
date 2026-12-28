package app.spotifybyd.extension.widget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

/** A tap on a widget's button. Only this app can send it (not exported). */
public final class WidgetTap extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Uri what = intent.getData();
        if (what != null) MusicWidgets.tapped(context, what.getAuthority(), what.getQueryParameter("value"));
    }
}
