package e.e.a;
import android.widget.FrameLayout;
abstract class NicolivePlayerFrame extends FrameLayout {
    NicolivePlayerFrame() { super(null); }
    NicoliveService owner;
    boolean dragging, pinched, resizing;
    int originX, originY;
    float downX, downY;
}
