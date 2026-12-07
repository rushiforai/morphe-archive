package e.e.a;
import android.widget.FrameLayout;
public final class VideoMiniPlayer {
    abstract static class Gestures {
        FrameLayout panel;
        int initialLeft, initialTop, width;
        float downX, downY;
        abstract void commitTranslation();
    }
}
