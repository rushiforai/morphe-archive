package e.e.a;
import android.widget.FrameLayout;
abstract class NicoliveFloatingMini206 extends FrameLayout {
    NicoliveFloatingMini206() { super(null); }
    boolean dragged, scaled, edgeResize;
    float initialX, initialY, downX, downY;
    abstract void layoutAt(int width, float x, float y);
}
