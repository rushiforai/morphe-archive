/*
 * [INPUT]: App 設定頁的 LinearLayout 與播放偏好更新回呼
 * [OUTPUT]: 雙官方字幕入口列
 * [POS]: 在原廠 Fragment 上方預留空間並開啟共用設定視窗
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

final class DualSubsSettingsEntry {
    private static final String TAG = "neko_dual_subs_settings";

    private DualSubsSettingsEntry() {}

    static void attach(View content, Runnable onChange) {
        if (!(content instanceof LinearLayout) || !(content.getParent() instanceof FrameLayout)) {
            DualSubsLog.w("Unexpected settings layout");
            return;
        }
        LinearLayout body = (LinearLayout) content;
        FrameLayout parent = (FrameLayout) body.getParent();
        if (parent.findViewWithTag(TAG) != null || body.getChildCount() == 0) {
            return;
        }
        View primary = body.getChildAt(0);
        LinearLayout.LayoutParams bounds = (LinearLayout.LayoutParams) primary.getLayoutParams();
        int originalTop = bounds.topMargin;
        DualSubsDialogs dialogs = new DualSubsDialogs();
        Button entry = DualSubsDialogs.makeEntry(body.getContext(), TAG, "雙官方字幕 / Dual Official Subtitles");
        entry.setOnClickListener(view -> dialogs.showSettings(view.getContext(),
                new DualSubsPrefs(view.getContext()), onChange));

        // The host switches between horizontal and vertical layouts. Keep the row a sibling.
        FrameLayout.LayoutParams row = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        ViewTreeObserver.OnGlobalLayoutListener align = () -> {
            int[] safe = DualSubsOverlayViews.readSafeInsets(parent);
            int top = body.getTop() + body.getPaddingTop() + originalTop;
            // Edge-to-edge settings put the toolbar clearance on the fragment itself.
            View fragment = primary instanceof FrameLayout ? ((FrameLayout) primary).getChildAt(0) : null;
            int toolbar = originalTop == 0 && fragment != null ? fragment.getPaddingTop() : 0;
            int inset = Math.max(0, safe[1] - top - toolbar);
            int reserved = originalTop + entry.getMeasuredHeight() + inset;
            if (bounds.topMargin != reserved) {
                bounds.topMargin = reserved;
                primary.setLayoutParams(bounds);
            }
            int rowTop = top + inset + toolbar;
            if (row.topMargin != rowTop || row.leftMargin != safe[0] || row.rightMargin != safe[2]) {
                row.topMargin = rowTop;
                row.leftMargin = safe[0];
                row.rightMargin = safe[2];
                entry.setLayoutParams(row);
            }
        };
        entry.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                entry.getViewTreeObserver().addOnGlobalLayoutListener(align);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                entry.getViewTreeObserver().removeOnGlobalLayoutListener(align);
                dialogs.dismiss();
            }
        });
        parent.addView(entry, parent.indexOfChild(body) + 1, row);
    }
}
