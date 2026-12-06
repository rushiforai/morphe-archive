/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.media.inline;

import android.content.pm.ApplicationInfo;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.TextView;

public final class InlineMediaHost {
    private InlineMediaHost() {}

    public static FrameLayout row(TextView text) {
        ViewParent existing = text.getParent();
        if (existing instanceof Host) return (Host) existing;
        if (!(existing instanceof ViewGroup) || existing == find(text)) return null;
        ViewGroup parent = (ViewGroup) existing;
        int index = parent.indexOfChild(text);
        ViewGroup.LayoutParams params = text.getLayoutParams();
        if (index < 0 || params == null) return null;
        Host host = new Host(text);
        parent.removeViewAt(index);
        parent.addView(host, index, params);
        host.addView(text, new FrameLayout.LayoutParams(params.width, params.height));
        return host;
    }

    private static final class Host extends FrameLayout {
        Host(TextView text) {
            super(text.getContext());
            setClipChildren(true);
            setClipToPadding(true);
        }

        @Override public boolean dispatchTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                    && (getContext().getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                int flags = 0;
                if (getChildCount() > 1) {
                    View player = getChildAt(1);
                    if (player.getAlpha() > 0f) flags |= 1;
                    flags |= hit(player, event) ? 2 : 0;
                    int wrapperId = getResources().getIdentifier("control_wrapper", "id", getContext().getPackageName());
                    View wrapper = player.findViewById(wrapperId);
                    if (wrapper != null && hit(wrapper, event)) flags |= 4;
                    for (String name : new String[]{"back", "controls", "volume"}) {
                        int id = getResources().getIdentifier(name, "id", getContext().getPackageName());
                        View control = player.findViewById(id);
                        if (control != null && control.isClickable() && hit(control, event)) flags |= 8;
                    }
                }
                View text = getChildAt(0);
                if (text instanceof TextView)
                    InlineMediaTrace.event(text, null, null, "host_touch_down", flags);
            }
            return super.dispatchTouchEvent(event);
        }

        private static boolean hit(View view, MotionEvent event) {
            Rect rect = new Rect();
            return view.isShown() && view.getGlobalVisibleRect(rect)
                    && rect.contains((int) event.getRawX(), (int) event.getRawY());
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            View text = getChildAt(0);
            int width = getPaddingLeft() + getPaddingRight();
            int height = getPaddingTop() + getPaddingBottom();
            int state = 0;
            if (text != null && text.getVisibility() != GONE) {
                measureChildWithMargins(text, widthSpec, 0, heightSpec, 0);
                FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) text.getLayoutParams();
                width += text.getMeasuredWidth() + params.leftMargin + params.rightMargin;
                height += text.getMeasuredHeight() + params.topMargin + params.bottomMargin;
                state = text.getMeasuredState();
            }
            setMeasuredDimension(resolveSizeAndState(width, widthSpec, state),
                    resolveSizeAndState(height, heightSpec, state << MEASURED_HEIGHT_STATE_SHIFT));
            int childWidth = MeasureSpec.makeMeasureSpec(getMeasuredWidth(), MeasureSpec.EXACTLY);
            int childHeight = MeasureSpec.makeMeasureSpec(getMeasuredHeight(), MeasureSpec.EXACTLY);
            for (int i = 1; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() != GONE)
                    measureChildWithMargins(child, childWidth, 0, childHeight, 0);
            }
        }
    }

    public static ViewGroup find(TextView text) {
        for (ViewParent parent = text.getParent(); parent instanceof View;
             parent = parent.getParent()) {
            for (Class<?> type = parent.getClass(); type != null; type = type.getSuperclass()) {
                String name = type.getName();
                if ("androidx.recyclerview.widget.RecyclerView".equals(name)
                        || "android.widget.ScrollView".equals(name)
                        || "android.widget.AbsListView".equals(name))
                    return (ViewGroup) parent;
            }
        }
        return text.getRootView() instanceof ViewGroup ? (ViewGroup) text.getRootView() : null;
    }
}
