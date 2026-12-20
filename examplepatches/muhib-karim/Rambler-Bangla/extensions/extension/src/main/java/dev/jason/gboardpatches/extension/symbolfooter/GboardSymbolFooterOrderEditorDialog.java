package dev.jason.gboardpatches.extension.symbolfooter;

import android.app.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.util.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class GboardSymbolFooterOrderEditorDialog {
    private static final String TAG = "GboardPatches";
    interface LabelResolver { String labelFor(String tabType); }
    interface SaveCallback { void onSave(List<String> reorderedVisibleOrder); }

    private GboardSymbolFooterOrderEditorDialog() {}

    static boolean show(Activity activity, List<String> currentOrder, LabelResolver labelResolver,
            SaveCallback saveCallback, Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        Controller controller = null;
        try {
            controller = new Controller(activity, currentOrder, labelResolver);
            Controller finalController = controller;
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setTitle("Reorder tabs").setView(controller.buildContentView())
                    .setPositiveButton("Save", (d, w) -> {
                        if (saveCallback == null) return;
                        try { saveCallback.onSave(finalController.currentOrder()); }
                        catch (Throwable t) { Log.w(TAG, "Failed to save expression footer reorder result", t); }
                    })
                    .setNegativeButton("Cancel", null).create();
            dialog.setOnDismissListener(ignored -> {
                try { finalController.release(); } catch (Throwable t) { Log.w(TAG, "Failed to dismiss expression footer reorder dialog", t); }
                finally { if (onDismiss != null) onDismiss.run(); }
            });
            dialog.show(); return true;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to show expression footer reorder dialog", t);
            if (controller != null) controller.release(); return false;
        }
    }

    private static final class Controller {
        private final Activity activity;
        private final LabelResolver labelResolver;
        private final ArrayList<String> currentOrder = new ArrayList<>();
        private final GboardSymbolFooterOrderReorderAnimator reorderAnimator;
        private final int touchSlop;
        private ScrollView scrollView; private LinearLayout listContainer;
        private GboardSymbolFooterOrderDragOverlay dragOverlay; private View draggingRow;

        Controller(Activity activity, List<String> currentOrder, LabelResolver labelResolver) {
            this.activity = activity; this.labelResolver = labelResolver;
            if (currentOrder != null) this.currentOrder.addAll(currentOrder);
            this.reorderAnimator = new GboardSymbolFooterOrderReorderAnimator(activity);
            this.touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        }

        View buildContentView() {
            scrollView = new ScrollView(activity); scrollView.setFillViewport(true); scrollView.setClipToPadding(false);
            LinearLayout content = new LinearLayout(activity); content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(24), dp(8), dp(24), 0);
            content.addView(styledText("Drag the handle to move tabs.", 14f, false,
                    resolveColor(android.R.attr.textColorSecondary, 0xFF5F6B7A)));
            listContainer = new LinearLayout(activity); listContainer.setOrientation(LinearLayout.VERTICAL);
            content.addView(listContainer, topMarginLp(ViewGroup.LayoutParams.MATCH_PARENT, 16));
            renderRows(); scrollView.addView(content); return scrollView;
        }

        List<String> currentOrder() { return new ArrayList<>(currentOrder); }

        void release() {
            try { finishDrag(false); reorderAnimator.cancel(listContainer); }
            catch (Throwable t) { Log.w(TAG, "Failed to release expression footer reorder controller", t); }
        }

        private void renderRows() {
            if (listContainer == null) return;
            listContainer.removeAllViews();
            for (int i = 0; i < currentOrder.size(); i++) {
                listContainer.addView(buildRow(currentOrder.get(i)), topMarginLp(ViewGroup.LayoutParams.MATCH_PARENT, i > 0 ? 10 : 0));
            }
        }

        private View buildRow(String tabType) {
            LinearLayout root = new LinearLayout(activity); root.setOrientation(LinearLayout.HORIZONTAL);
            root.setGravity(Gravity.CENTER_VERTICAL); root.setPadding(dp(14), dp(14), dp(14), dp(14));
            boolean night = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            GradientDrawable bg = new GradientDrawable(); bg.setColor(night ? Color.parseColor("#FF161B22") : Color.WHITE);
            bg.setCornerRadius(dp(18)); bg.setStroke(dp(1), night ? 0x33FFFFFF : 0x140F172A); root.setBackground(bg);

            TextView title = styledText(labelResolver != null ? labelResolver.labelFor(tabType) : tabType,
                    16f, true, resolveColor(android.R.attr.textColorPrimary, 0xFF101828));
            root.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView handle = styledText("\u2630", 18f, true, resolveColor(android.R.attr.textColorSecondary, 0xFF5F6B7A));
            handle.setGravity(Gravity.CENTER); handle.setMinWidth(dp(36)); handle.setMinHeight(dp(40));
            LinearLayout.LayoutParams hp = topMarginLp(ViewGroup.LayoutParams.WRAP_CONTENT, 0); hp.setMarginStart(dp(12));
            root.addView(handle, hp); handle.setOnTouchListener(new HandleTouchListener(root));
            return root;
        }

        private TextView styledText(String text, float sp, boolean bold, int color) {
            TextView tv = new TextView(activity); tv.setText(text); tv.setTextColor(color);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
            return tv;
        }

        private void startDrag(View row, float rawY) {
            try {
                if (row == null || listContainer == null || row.getParent() != listContainer) return;
                GboardSymbolFooterOrderDragOverlay overlay = GboardSymbolFooterOrderDragOverlay.attach(listContainer, row, rawY);
                if (overlay == null) return;
                draggingRow = row; dragOverlay = overlay; row.setAlpha(0f); listContainer.requestDisallowInterceptTouchEvent(true);
            } catch (Throwable t) { Log.w(TAG, "Failed to start expression footer drag", t); finishDrag(false); }
        }

        private void updateDrag(float rawY) {
            try {
                if (draggingRow == null || dragOverlay == null) return;
                dragOverlay.updateRawY(rawY);
                int cur = listContainer.indexOfChild(draggingRow);
                if (cur >= 0) {
                    View next = cur < listContainer.getChildCount() - 1 ? listContainer.getChildAt(cur + 1) : null;
                    View prev = cur > 0 ? listContainer.getChildAt(cur - 1) : null;
                    if (next != null && dragOverlay.bottomInHost() > next.getTop() + next.getHeight() * 0.6f) moveRowAcross(cur, cur + 1);
                    else if (prev != null && dragOverlay.topInHost() < prev.getTop() + prev.getHeight() * 0.4f) moveRowAcross(cur, cur - 1);
                }
                if (scrollView != null) {
                    int[] loc = new int[2]; scrollView.getLocationOnScreen(loc); int thr = dp(56), step = dp(16);
                    if (rawY < loc[1] + thr) scrollView.smoothScrollBy(0, -step);
                    else if (rawY > loc[1] + scrollView.getHeight() - thr) scrollView.smoothScrollBy(0, step);
                }
            } catch (Throwable t) { Log.w(TAG, "Failed to update expression footer drag", t); finishDrag(false); }
        }

        private void finishDrag(boolean animate) {
            try {
                if (draggingRow == null) return;
                View row = draggingRow; GboardSymbolFooterOrderDragOverlay overlay = dragOverlay; draggingRow = null; dragOverlay = null;
                if (listContainer != null) listContainer.requestDisallowInterceptTouchEvent(false);
                Runnable end = () -> row.setAlpha(1f);
                if (!animate || overlay == null) { if (overlay != null) overlay.remove(); end.run(); } else overlay.animateTo(row, end);
            } catch (Throwable t) { Log.w(TAG, "Failed to finish expression footer drag", t); }
        }

        private void moveRowAcross(int cur, int siblingIdx) {
            try {
                if (listContainer == null || cur < 0 || siblingIdx < 0 || cur >= listContainer.getChildCount()
                        || siblingIdx >= listContainer.getChildCount()) return;
                View sibling = listContainer.getChildAt(siblingIdx); if (sibling == null) return;
                List<GboardSymbolFooterOrderReorderAnimator.RowPosition> prev = reorderAnimator.capture(listContainer, draggingRow);
                listContainer.removeViewAt(siblingIdx); listContainer.addView(sibling, cur); Collections.swap(currentOrder, cur, siblingIdx);
                for (int i = 0; i < listContainer.getChildCount(); i++) {
                    View c = listContainer.getChildAt(i);
                    if (c != null && c.getLayoutParams() instanceof LinearLayout.LayoutParams lp) { lp.topMargin = i > 0 ? dp(10) : 0; c.setLayoutParams(lp); }
                }
                reorderAnimator.animateToNewLayout(listContainer, prev, draggingRow);
            } catch (Throwable t) { Log.w(TAG, "Failed to move expression footer row", t); }
        }

        private int resolveColor(int attr, int fallback) {
            TypedValue tv = new TypedValue();
            if (activity.getTheme().resolveAttribute(attr, tv, true)) {
                if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) return tv.data;
                try { return activity.getColor(tv.resourceId); } catch (Throwable ignored) { return fallback; }
            }
            return fallback;
        }

        private LinearLayout.LayoutParams topMarginLp(int w, int topDp) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (topDp > 0) lp.topMargin = dp(topDp); return lp;
        }
        private int dp(int v) { return Math.round(v * activity.getResources().getDisplayMetrics().density); }

        private final class HandleTouchListener implements View.OnTouchListener {
            private final View row; private float downX, downY;
            HandleTouchListener(View row) { this.row = row; }
            @Override public boolean onTouch(View view, MotionEvent e) {
                if (view == null || e == null) return false;
                try {
                    switch (e.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downX = e.getRawX(); downY = e.getRawY(); if (draggingRow != null) return false;
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); startDrag(row, downY); return true;
                        case MotionEvent.ACTION_MOVE:
                            if (draggingRow == row) { updateDrag(e.getRawY()); return true; }
                            return Math.abs(e.getRawX() - downX) <= touchSlop && Math.abs(e.getRawY() - downY) <= touchSlop;
                        case MotionEvent.ACTION_UP: case MotionEvent.ACTION_CANCEL:
                            if (draggingRow == row) { finishDrag(true); return true; } return false;
                        default: return false;
                    }
                } catch (Throwable t) { Log.w(TAG, "Expression footer drag gesture failed", t); if (draggingRow == row) finishDrag(false); return false; }
            }
        }
    }
}
