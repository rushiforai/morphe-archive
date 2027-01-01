package app.voidhack.extension.applemusic.shared;

import android.graphics.Rect;
import android.view.View;

/** The compact player row provided by the glass extension to navigation. */
public interface CompactBottomBarRow {
    boolean active();
    float slideProgress();
    void slide(float offset);
    void updateColors();
    void layout(float progress);
    void refreshGlass();
    void updateTransition(View content);
    boolean hitButton(Rect hit, int touchX, int touchY);
    void restore();
    void release();
    boolean begin(View content, View left, View search);
}
