package androidx.viewpager.widget;

import android.content.Context;
import android.view.KeyEvent;
import android.view.ViewGroup;

/**
 * Test-only pager. Like the library's, it moves one page when it gets the left or right arrow key
 * with Alt held, after its children had their turn, and says it can scroll a way while a page
 * lies that way.
 */
public class ViewPager extends ViewGroup {
    private int count;
    private int current;

    public ViewPager(Context context) { super(context); }

    public void pages(int count) { this.count = count; }

    public int getCurrentItem() { return current; }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {}

    @Override public boolean canScrollHorizontally(int direction) {
        return direction < 0 ? current > 0 : direction > 0 && current < count - 1;
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (super.dispatchKeyEvent(event)) return true;
        if (event.getAction() != KeyEvent.ACTION_DOWN || !event.hasModifiers(KeyEvent.META_ALT_ON)) return false;
        if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT && current > 0) {
            current--;
            return true;
        }
        if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT && current < count - 1) {
            current++;
            return true;
        }
        return false;
    }
}
