package e.e.a;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.RelativeLayout;

public final class LandscapeDivider extends View implements ViewTreeObserver.OnGlobalLayoutListener {
    private static final String TAG = "nicoid_landscape_divider";
    private static final String WIDTH = "panel_width_percent";
    private static final int VIDEO = 0x7f0801cf;
    private static final int CONTENT = 0x7f0801d0;
    private static final int PANEL = 0x7f0800ce;
    private final RelativeLayout root;
    private final View video, content, panel;
    private final SharedPreferences preferences;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF grip = new RectF();
    private final int accent;
    private final int[] location = new int[2];
    private ViewGroup.LayoutParams lastVideo, lastContent;
    private int nativeWidth, nativeContentWidth, nativeContentHeight;
    private int percent, pointer = -1, beforeDrag, startPanel;
    private long lastTap;
    private float downX;
    private boolean dragged;

    public static void install(View view) {
        if (!(view instanceof RelativeLayout) || view.findViewWithTag(TAG) != null) return;
        RelativeLayout root = (RelativeLayout) view;
        View video = root.findViewById(VIDEO);
        View panel = root.findViewById(PANEL);
        View content = root.findViewById(CONTENT);
        if (video == null || panel == null || content == null
                || video.getParent() != root || panel.getParent() != root) return;
        LandscapeDivider divider = new LandscapeDivider(root, video, content, panel);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(divider.dp(36), divider.dp(56));
        params.addRule(RelativeLayout.ALIGN_RIGHT, VIDEO);
        params.addRule(RelativeLayout.CENTER_VERTICAL);
        divider.setTranslationX(params.width / 2f);
        root.addView(divider, params);
    }

    private LandscapeDivider(RelativeLayout root, View video, View content, View panel) {
        super(root.getContext());
        this.root = root;
        this.video = video;
        this.content = content;
        this.panel = panel;
        preferences = getContext().getSharedPreferences(TAG, Context.MODE_PRIVATE);
        percent = preferences.getInt(WIDTH, 0);
        TypedValue tint = new TypedValue();
        accent = getContext().getTheme().resolveAttribute(0x7f03005e, tint, true)
                && tint.type >= TypedValue.TYPE_FIRST_COLOR_INT && tint.type <= TypedValue.TYPE_LAST_COLOR_INT
                ? tint.data : Color.WHITE;
        setTag(TAG);
        setContentDescription("横画面のパネル幅 / Landscape panel width");
        setFocusable(true);
        setClickable(true);
        setVisibility(GONE);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnGlobalLayoutListener(this);
    }

    @Override protected void onDetachedFromWindow() {
        getViewTreeObserver().removeGlobalOnLayoutListener(this);
        endDrag(false);
        super.onDetachedFromWindow();
    }

    private boolean isSplit() {
        ViewGroup.LayoutParams params = panel.getLayoutParams();
        return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE
                && root.getWidth() >= dp(360) && panel.getVisibility() == VISIBLE
                && video.getVisibility() == VISIBLE && content.getVisibility() == VISIBLE
                && params instanceof RelativeLayout.LayoutParams
                && ((RelativeLayout.LayoutParams) params).getRules()[RelativeLayout.RIGHT_OF] == VIDEO;
    }

    @Override public void onGlobalLayout() {
        ViewGroup.LayoutParams playerParams = video.getLayoutParams();
        ViewGroup.LayoutParams contentParams = content.getLayoutParams();
        if (playerParams != lastVideo) {
            lastVideo = playerParams;
            nativeWidth = playerParams.width;
        }
        if (contentParams != lastContent) {
            lastContent = contentParams;
            nativeContentWidth = contentParams.width;
            nativeContentHeight = contentParams.height;
        }
        if (!isSplit() || nativeWidth <= 0 || nativeWidth >= root.getWidth()) {
            if (pointer != -1) endDrag(false);
            lastTap = 0;
            if (getVisibility() != GONE) setVisibility(GONE);
            applyWidth(0);
            return;
        }
        applyWidth(percent);
        if (getVisibility() != VISIBLE) setVisibility(VISIBLE);
    }

    private int panelWidth(int value) {
        int total = root.getWidth();
        return Math.max(Math.max(dp(120), total / 5),
                Math.min(Math.min(total / 2, total - dp(220)), value));
    }

    private void applyWidth(int value) {
        if (lastVideo == null || lastContent == null) return;
        int width = value == 0 ? nativeWidth
                : root.getWidth() - panelWidth(Math.round(root.getWidth() * value / 100f));
        int contentWidth = nativeContentWidth;
        int contentHeight = nativeContentHeight;
        if (value != 0 && nativeContentWidth > 0 && nativeContentHeight > 0 && width > 0) {
            int availableHeight = lastVideo.height > 0 ? Math.min(lastVideo.height, root.getHeight()) : root.getHeight();
            float scale = Math.min(width / (float) nativeContentWidth,
                    availableHeight / (float) nativeContentHeight);
            contentWidth = Math.max(1, Math.round(nativeContentWidth * scale));
            contentHeight = Math.max(1, Math.round(nativeContentHeight * scale));
        }
        if (lastVideo.width != width) {
            lastVideo.width = width;
            video.setLayoutParams(lastVideo);
        }
        if (lastContent.width != contentWidth || lastContent.height != contentHeight) {
            lastContent.width = contentWidth;
            lastContent.height = contentHeight;
            content.setLayoutParams(lastContent);
        }
    }

    public static boolean route(Activity activity, MotionEvent event) {
        View view = activity.getWindow().getDecorView().findViewWithTag(TAG);
        return view instanceof LandscapeDivider && ((LandscapeDivider) view).touch(event);
    }

    private boolean touch(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            if (getVisibility() != VISIBLE || !isShown() || !isSplit()) return false;
            getLocationOnScreen(location);
            float x = event.getRawX(), y = event.getRawY();
            if (x < location[0] || x >= location[0] + getWidth()
                    || y < location[1] || y >= location[1] + getHeight()) {
                lastTap = 0;
                return false;
            }
            pointer = event.getPointerId(0);
            downX = x;
            startPanel = root.getWidth() - video.getWidth();
            beforeDrag = percent;
            dragged = false;
            setPressed(true);
            invalidate();
            return true;
        }
        if (pointer == -1) return false;
        if (action == MotionEvent.ACTION_MOVE && event.getPointerId(0) == pointer) {
            float delta = event.getRawX() - downX;
            if (dragged || Math.abs(delta) >= ViewConfiguration.get(getContext()).getScaledTouchSlop()) {
                dragged = true;
                percent = Math.round(100f * panelWidth(Math.round(startPanel - delta)) / root.getWidth());
                applyWidth(percent);
            }
        } else if (action == MotionEvent.ACTION_UP) {
            if (dragged) lastTap = 0;
            else if (lastTap != 0 && event.getEventTime() - lastTap <= ViewConfiguration.getDoubleTapTimeout()) {
                setPercent(0);
                lastTap = 0;
            } else lastTap = event.getEventTime();
            endDrag(true);
            if (!dragged) performClick();
        } else if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN) {
            // Keep consuming the cancelled stream until its terminal event.
            if (action == MotionEvent.ACTION_POINTER_DOWN) {
                percent = beforeDrag;
                applyWidth(percent);
                pointer = -2;
                lastTap = 0;
            } else endDrag(false);
        }
        return true;
    }

    private void endDrag(boolean save) {
        if (pointer == -1) return;
        if (pointer == -2 || !save) {
            percent = beforeDrag;
            applyWidth(percent);
        } else if (dragged) setPercent(percent);
        pointer = -1;
        setPressed(false);
        invalidate();
    }

    private void setPercent(int value) {
        percent = value;
        preferences.edit().putInt(WIDTH, value).apply();
        applyWidth(value);
    }

    private void step(int delta) {
        float width = root.getWidth();
        if (width <= 0) return;
        int current = Math.round(100f * (width - video.getWidth()) / width);
        setPercent(Math.round(100f * panelWidth(Math.round(width * (current + delta) / 100f)) / width));
    }

    @Override public boolean onKeyDown(int code, KeyEvent event) {
        if (code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT) {
            step(code == KeyEvent.KEYCODE_DPAD_LEFT ? 5 : -5);
            return true;
        }
        return super.onKeyDown(code, event);
    }

    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.SeekBar");
        info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
        info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
    }

    @Override public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                || action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
            step(action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? 5 : -5);
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float x = getWidth() / 2f, y = getHeight() / 2f;
        paint.setColor(isPressed() || isFocused() ? accent : 0xee33383e);
        grip.set(x - dp(6), y - dp(19), x + dp(6), y + dp(19));
        canvas.drawRoundRect(grip, dp(6), dp(6), paint);
        paint.setColor(isPressed() || isFocused()
                ? (Color.red(accent) * 299 + Color.green(accent) * 587 + Color.blue(accent) * 114 > 145000
                    ? Color.BLACK : Color.WHITE) : Color.WHITE);
        for (int i = -1; i <= 1; i++) canvas.drawCircle(x, y + i * dp(7), dp(1), paint);
    }
}
