package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.graphics.PixelFormat;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@LooperMode(LooperMode.Mode.PAUSED)
public final class MiniChatEdgeBackRobolectricTest {
    private ActivityController<Activity> activityController;
    private Activity activity;
    private HostFrameLayout host;
    private TestWindowRoot root;

    @Before
    public void setUp() {
        activityController = Robolectric.buildActivity(Activity.class).setup();
        activity = activityController.get();
        root = new TestWindowRoot(activity);
        host = new HostFrameLayout(activity);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            400, 800, WindowManager.LayoutParams.TYPE_APPLICATION, 0,
            PixelFormat.TRANSLUCENT);
        root.addView(host, params);
        activity.setContentView(root);
        root.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 400, 800);
        host.layout(0, 0, 400, 800);
        MiniChatEdgeBack.resetForTest();
        MiniChatEdgeBack.setGestureAreaForTest(view -> new int[] { 24, 24, 24 });
    }

    @After
    public void tearDown() {
        MiniChatEdgeBack.resetForTest();
        if (activityController != null) activityController.pause().stop().destroy();
    }

    @Test
    public void edgeSwipeCancelsZaloGestureThenDispatchesOneBackOnRelease() {
        WindowManager.LayoutParams params = (WindowManager.LayoutParams) host.getLayoutParams();
        assertTrue("class=" + host.getClass().getName() + ", attached=" + host.isAttachedToWindow()
                + ", visibility=" + host.getVisibility() + ", type=" + params.type + ", flags=" + params.flags,
            MiniChatEdgeBack.isOpenChat(host));
        send(MotionEvent.ACTION_DOWN, 1, 220, 0);
        boolean held = send(MotionEvent.ACTION_MOVE, 60, 220, 20);
        assertTrue(held);
        assertEquals(1, host.cancelEvents);

        send(MotionEvent.ACTION_UP, 72, 220, 40);
        ShadowLooper.idleMainLooper();

        assertEquals(2, host.keyEvents.size());
        assertEquals(KeyEvent.ACTION_DOWN, host.keyEvents.get(0).getAction());
        assertEquals(KeyEvent.ACTION_UP, host.keyEvents.get(1).getAction());
        assertTrue(MiniChatEdgeBack.onKey(host,
            new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)));
        assertTrue(MiniChatEdgeBack.onKey(host,
            new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK)));
    }

    @Test
    public void edgeTapAndVerticalDragDoNotSendBack() {
        send(MotionEvent.ACTION_DOWN, 1, 220, 0);
        send(MotionEvent.ACTION_UP, 2, 221, 20);
        ShadowLooper.idleMainLooper();
        assertTrue(host.keyEvents.isEmpty());

        send(MotionEvent.ACTION_DOWN, 1, 220, 100);
        send(MotionEvent.ACTION_MOVE, 18, 300, 120);
        send(MotionEvent.ACTION_UP, 22, 380, 140);
        ShadowLooper.idleMainLooper();
        assertTrue(host.keyEvents.isEmpty());
        assertFalse(MiniChatEdgeBack.onKey(host,
            new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)));
    }

    private boolean send(int action, float x, float y, long eventTimeMs) {
        long downTime = 0;
        MotionEvent event = MotionEvent.obtain(downTime, eventTimeMs, action, x, y, 0);
        try {
            return MiniChatEdgeBack.onTouch(host, event);
        } finally {
            event.recycle();
        }
    }

    private static final class TestWindowRoot extends ViewGroup {
        TestWindowRoot(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(width, height);
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                child.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            }
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            for (int i = 0; i < getChildCount(); i++) {
                getChildAt(i).layout(0, 0, right - left, bottom - top);
            }
        }

        @Override
        protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
            return new WindowManager.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION, 0, PixelFormat.TRANSLUCENT);
        }

        @Override
        public ViewGroup.LayoutParams generateLayoutParams(AttributeSet attrs) {
            return generateDefaultLayoutParams();
        }

        @Override
        protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams params) {
            if (params instanceof WindowManager.LayoutParams) return params;
            return new WindowManager.LayoutParams(
                params.width, params.height, WindowManager.LayoutParams.TYPE_APPLICATION, 0,
                PixelFormat.TRANSLUCENT);
        }

        @Override
        protected boolean checkLayoutParams(ViewGroup.LayoutParams params) {
            return params instanceof WindowManager.LayoutParams;
        }
    }
}
