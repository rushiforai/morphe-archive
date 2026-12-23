package app.morphe.extension.pinedrama.comment;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.graphics.Rect;
import android.os.Build;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {23, 35}, qualifiers = "mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class CommentBlockTouchTargetTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private boolean originalSetting;

    @Before public void enable() {
        originalSetting = Settings.BLOCK_FROM_COMMENT.get();
        Settings.BLOCK_FROM_COMMENT.save(true);
    }
    @After public void restore() { Settings.BLOCK_FROM_COMMENT.save(originalSetting); }

    /**
     * The control Block from comment took over reaches 48 x 48 dp where the row has room, and
     * the heart beside it keeps its own taps.
     */
    @Test public void theBlockControlReachesFortyEightDpBesideTheHeart() {
        try (Row f = new Row()) {
            f.blockHalo();
            f.tap(390, 150); // 10dp above the 24dp-high control.
            f.tap(390, 193); // 9dp below it.
            assertEquals(2, f.blocks);
            assertEquals(0, f.likes);
            f.tap(340, 150); // Above the heart: nobody's.
            assertEquals(0, f.likes);
            f.tap(340, 170); // The heart itself.
            assertEquals(1, f.likes);
            assertEquals(2, f.blocks);
            f.tap(430, 170); // A 48dp-wide control has nothing to add beside it.
            assertEquals(2, f.blocks);
            if (Build.VERSION.SDK_INT >= 29) {
                assertEquals(1, f.row.getTouchDelegate().getTouchDelegateInfo().getRegionCount());
            }
        }
    }

    /** As on the S25: about 40 x 24 dp, the heart flush on its left, so the 8dp goes to the right. */
    @Test public void aNarrowBlockControlGrowsWhereTheRowHasRoom() {
        try (Row f = new Row()) {
            f.narrowBlock();
            f.blockHalo();
            assertEquals("the control itself is 40dp wide", 40, f.other.getWidth());
            f.tap(414, 170);
            assertEquals("6dp right of the control", 1, f.blocks);
            f.tap(418, 170);
            assertEquals("past 48dp across", 1, f.blocks);
            f.tap(390, 149);
            assertEquals("11dp above it", 2, f.blocks);
            f.tap(390, 197);
            assertEquals("past 48dp down", 2, f.blocks);
            if (Build.VERSION.SDK_INT >= 29) {
                var info = f.row.getTouchDelegate().getTouchDelegateInfo();
                Rect reach = null;
                for (int i = 0; i < info.getRegionCount(); i++) {
                    if (info.getRegionAt(i).contains(390, 150)) reach = info.getRegionAt(i).getBounds();
                }
                assertEquals("48 x 48 in all", new Rect(368, 148, 416, 196), reach);
            }
        }
    }

    /** The next comment's text right below the control: the height it lacks all goes above it. */
    @Test public void aShortfallOneSideCannotTakeGoesToTheOther() {
        try (Row f = new Row()) {
            f.narrowBlock();
            TextView below = new TextView(f.activity);
            below.setText("next comment");
            f.add(f.row, below, 368, 184, 40, 16);
            f.layout();
            f.blockHalo();
            f.tap(390, 139);
            assertEquals("21dp above it", 1, f.blocks);
            f.tap(390, 135);
            assertEquals("past 48dp up", 1, f.blocks);
            f.tap(390, 190);
            assertEquals("the text below stays the text's", 1, f.blocks);
        }
    }

    /** On the S22 a zero-height container sits right under the controls; it takes no room. */
    @Test public void anEmptyViewBelowTheControlTakesNoRoom() {
        try (Row f = new Row()) {
            View empty = new View(f.activity);
            f.add(f.row, empty, 0, 184, 480, 0);
            f.layout();
            f.blockHalo();
            f.tap(390, 193);
            assertEquals("9dp below it, past the empty view", 1, f.blocks);
        }
    }

    @Test public void theBlockHaloFollowsItsSwitchAndLeavesWithTheControl() {
        try (Row f = new Row()) {
            Settings.BLOCK_FROM_COMMENT.save(false);
            f.blockHalo();
            f.tap(390, 150);
            assertEquals("switch off", 0, f.blocks);
            Settings.BLOCK_FROM_COMMENT.save(true);
            CommentBlockTouchTarget.onCellBound(f.row);
            idle();
            f.tap(390, 150);
            assertEquals(1, f.blocks);
            CommentBlockTouchTarget.detachBlockHalo(f.other);
            f.tap(390, 150);
            assertEquals("handed back to PineDrama", 1, f.blocks);
            assertNull("the row kept a delegate with nothing to extend", f.row.getTouchDelegate());
        }
    }

    private static void idle() { shadowOf(Looper.getMainLooper()).idle(); }

    private static final class Row implements AutoCloseable {
        final ActivityController<Activity> owner = Robolectric.buildActivity(Activity.class).setup().visible();
        final Activity activity = owner.get();
        final FrameLayout row = new FrameLayout(activity), actionsRow = new FrameLayout(activity);
        final View like = new View(activity), other = new View(activity);
        int likes, blocks;
        long time;
        Row() {
            add(row, actionsRow, 320,160,96,24);
            add(actionsRow, like,0,0,48,24);
            add(actionsRow, other,48,0,48,24);
            mount();
            layout();
            bind();
        }
        void bind() {
            like.setOnTouchListener((v, e) -> {
                if (e.getActionMasked() == MotionEvent.ACTION_UP) likes++;
                return true;
            });
            CommentBlockTouchTarget.onCellBound(row);
            idle();
        }
        /** As on the S25: 40dp wide, 368..408 in the row, the heart flush on its left. */
        void narrowBlock() {
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) other.getLayoutParams();
            params.width = 40;
            other.setLayoutParams(params);
            layout();
        }
        void blockHalo() {
            other.setOnTouchListener((v, e) -> {
                if (e.getActionMasked() == MotionEvent.ACTION_UP) blocks++;
                return true;
            });
            CommentBlockTouchTarget.attachBlockHalo(other);
            CommentBlockTouchTarget.onCellBound(row);
            idle();
        }
        void add(ViewGroup parent, View view, int x, int y, int w, int h) {
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(w,h);
            params.gravity = android.view.Gravity.TOP | android.view.Gravity.LEFT;
            params.leftMargin=x; params.topMargin=y;
            parent.addView(view,params);
        }
        void mount() {
            if (row.getParent() instanceof ViewGroup) ((ViewGroup) row.getParent()).removeView(row);
            FrameLayout content = new FrameLayout(activity);
            add(content, row, 0, 0, 480, 240);
            activity.setContentView(content);
        }
        void layout() {
            row.measure(View.MeasureSpec.makeMeasureSpec(480,View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(240,View.MeasureSpec.EXACTLY));
            row.layout(0,0,480,240);
        }
        void tap(float x,float y) { event(MotionEvent.ACTION_DOWN,x,y,0); event(MotionEvent.ACTION_UP,x,y,30); idle(); }
        void event(int action,float x,float y,int delay) {
            if (action == MotionEvent.ACTION_DOWN) time=SystemClock.uptimeMillis();
            MotionEvent e=MotionEvent.obtain(time,time+delay,action,x,y,0);
            try { row.dispatchTouchEvent(e); } finally { e.recycle(); }
        }
        @Override public void close() { owner.close(); }
    }
}
