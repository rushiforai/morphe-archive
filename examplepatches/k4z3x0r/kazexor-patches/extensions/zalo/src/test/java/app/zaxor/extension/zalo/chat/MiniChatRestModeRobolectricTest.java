package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewManager;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.util.concurrent.TimeUnit;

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
public final class MiniChatRestModeRobolectricTest {
    private ActivityController<Activity> activityController;
    private Activity activity;
    private OverlayRoot root;
    private OverlayWindowManager windowManager;
    private HostFrameLayout host;
    private ChatHead bubble;
    private View touchProxy;
    private FakeSnapshotSource snapshots;

    @Before
    public void setUp() {
        MiniChatRestMode.resetForTest();
        activityController = Robolectric.buildActivity(Activity.class).setup();
        activity = activityController.get();
        root = new OverlayRoot(activity);
        activity.setContentView(root);
        windowManager = new OverlayWindowManager(root);

        host = new HostFrameLayout(activity);
        bubble = new ChatHead(activity);
        FrameLayout.LayoutParams bubbleParams = new FrameLayout.LayoutParams(64, 64);
        bubbleParams.leftMargin = 100;
        bubbleParams.topMargin = 100;
        host.addView(bubble, bubbleParams);

        touchProxy = new View(activity);
        snapshots = new FakeSnapshotSource();
        MiniChatRestMode.setSnapshotSourceForTest(snapshots);

        WindowManager.LayoutParams hostParams = params(400, 800, 0, 0,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            0.65f);
        ChatHeadAction.safeAddOverlayView(windowManager, host, hostParams);
        WindowManager.LayoutParams proxyParams = params(64, 64, 100, 100,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            1.0f);
        ChatHeadAction.safeAddOverlayView(windowManager, touchProxy, proxyParams);
        layoutAndDraw();
    }

    @After
    public void tearDown() {
        MiniChatRestMode.resetForTest();
        MiniChatRestMode.setSnapshotSourceForTest(null);
        if (windowManager != null) {
            if (host != null && host.getParent() != null) ChatHeadAction.safeRemoveOverlayView(windowManager, host);
            if (touchProxy != null && touchProxy.getParent() != null) ChatHeadAction.safeRemoveOverlayView(windowManager, touchProxy);
        }
        if (activityController != null) activityController.pause().stop().destroy();
    }

    @Test
    public void restingBubbleUsesPixelCopyAndWakesWhenItChanges() {
        ShadowLooper.idleMainLooper(MiniChatRestMode.IDLE_MS, TimeUnit.MILLISECONDS);
        ShadowLooper.idleMainLooper(MiniChatRestMode.HANDOVER_MS + 25, TimeUnit.MILLISECONDS);

        assertEquals(1, snapshots.captureCount);
        assertTrue(MiniChatRestMode.isRestingForTest());
        assertEquals(0.0f, ((WindowManager.LayoutParams) host.getLayoutParams()).alpha, 0.001f);
        assertTrue(touchProxy.getBackground() instanceof MiniChatRestMode.SnapshotDrawable);

        bubble.setAlpha(0.8f);
        host.getViewTreeObserver().dispatchOnPreDraw();

        assertFalse(MiniChatRestMode.isRestingForTest());
        assertTrue(((WindowManager.LayoutParams) host.getLayoutParams()).alpha > 0.0f);
        ShadowLooper.idleMainLooper(MiniChatRestMode.HANDOVER_MS, TimeUnit.MILLISECONDS);
        assertNull(touchProxy.getBackground());
    }

    private void layoutAndDraw() {
        root.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 400, 800);
        Bitmap frame = Bitmap.createBitmap(400, 800, Bitmap.Config.ARGB_8888);
        try {
            root.draw(new Canvas(frame));
        } finally {
            frame.recycle();
        }
    }

    private static WindowManager.LayoutParams params(int width, int height, int x, int y,
            int flags, float alpha) {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            width, height, ChatHeadAction.TYPE_APPLICATION_OVERLAY, flags, PixelFormat.TRANSLUCENT);
        params.x = x;
        params.y = y;
        params.alpha = alpha;
        return params;
    }

    private static final class FakeSnapshotSource implements MiniChatRestMode.SnapshotSource {
        int captureCount;
        Rect lastRect;

        @Override
        public void capture(View host, Rect rect, MiniChatRestMode.SnapshotCallback callback) {
            captureCount++;
            lastRect = new Rect(rect);
            callback.onSnapshot(Bitmap.createBitmap(rect.width(), rect.height(), Bitmap.Config.ARGB_8888));
        }
    }

    private static final class OverlayWindowManager implements ViewManager {
        private final OverlayRoot root;

        OverlayWindowManager(OverlayRoot root) {
            this.root = root;
        }

        @Override
        public void addView(View view, ViewGroup.LayoutParams params) {
            root.addView(view, params);
        }

        @Override
        public void updateViewLayout(View view, ViewGroup.LayoutParams params) {
            view.setLayoutParams(params);
            layoutRoot();
        }

        @Override
        public void removeView(View view) {
            root.removeView(view);
        }

        private void layoutRoot() {
            root.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 400, 800);
        }
    }

    private static final class OverlayRoot extends ViewGroup {
        OverlayRoot(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int parentWidth = MeasureSpec.getSize(widthMeasureSpec);
            int parentHeight = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(parentWidth, parentHeight);
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                WindowManager.LayoutParams lp = (WindowManager.LayoutParams) child.getLayoutParams();
                int width = lp.width == LayoutParams.MATCH_PARENT ? parentWidth : lp.width;
                int height = lp.height == LayoutParams.MATCH_PARENT ? parentHeight : lp.height;
                child.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            }
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                WindowManager.LayoutParams lp = (WindowManager.LayoutParams) child.getLayoutParams();
                child.layout(lp.x, lp.y, lp.x + child.getMeasuredWidth(), lp.y + child.getMeasuredHeight());
            }
        }

        @Override
        protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
            return new WindowManager.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT,
                ChatHeadAction.TYPE_APPLICATION_OVERLAY, 0, PixelFormat.TRANSLUCENT);
        }

        @Override
        public ViewGroup.LayoutParams generateLayoutParams(AttributeSet attrs) {
            return generateDefaultLayoutParams();
        }

        @Override
        protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams params) {
            if (params instanceof WindowManager.LayoutParams) return params;
            return new WindowManager.LayoutParams(
                params.width, params.height, ChatHeadAction.TYPE_APPLICATION_OVERLAY, 0,
                PixelFormat.TRANSLUCENT);
        }

        @Override
        protected boolean checkLayoutParams(ViewGroup.LayoutParams params) {
            return params instanceof WindowManager.LayoutParams;
        }
    }
}
