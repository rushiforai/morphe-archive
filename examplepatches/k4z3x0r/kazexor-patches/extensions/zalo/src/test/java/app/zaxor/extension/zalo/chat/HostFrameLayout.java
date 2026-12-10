package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

/** A named, recording host used to exercise the Mini Chat hooks under Robolectric. */
public final class HostFrameLayout extends FrameLayout {
    final List<KeyEvent> keyEvents = new ArrayList<>();
    int cancelEvents;

    public HostFrameLayout(Context context) {
        super(context);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        keyEvents.add(event);
        return true;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_CANCEL) cancelEvents++;
        return true;
    }
}
