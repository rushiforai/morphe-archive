package dev.jason.gboardpatches.extension.toprowswipe;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.util.*;
import dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderDragOverlay;
import dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderReorderAnimator;

final class GboardTopRowSwipeReorderDialog {
    static final class Item {
        final String id, title, subtitle;
        Item(String id, String title, String subtitle) {
            this.id = id != null ? id : ""; this.title = title != null ? title : ""; this.subtitle = subtitle != null ? subtitle : "";
        }
    }

    static final class GroupSection {
        final String id, label; final List<Item> items;
        GroupSection(String id, String label, List<Item> items) {
            this.id = id != null ? id : ""; this.label = label != null ? label : "";
            this.items = items != null ? Collections.unmodifiableList(new ArrayList<>(items)) : Collections.emptyList();
        }
    }

    interface SaveCallback { void onSave(List<String> reorderedIds); }
    interface GroupedSaveCallback { void onSave(Map<String, List<String>> reorderedIdsByGroup); }
    private GboardTopRowSwipeReorderDialog() {}

    static void show(Activity activity, String dialogTitle, String dialogMessage, String saveLabel,
            String cancelLabel, List<Item> items, SaveCallback saveCallback) {
        if (activity == null || activity.isFinishing() || items == null || items.isEmpty()) return;
        showControllerDialog(activity, dialogTitle, saveLabel, cancelLabel,
                new Controller(activity, dialogMessage, "", Collections.singletonList(new GroupSection("__single__", "", items)), "__single__"),
                c -> { if (saveCallback != null) saveCallback.onSave(c.currentIds()); });
    }

    static void showGrouped(Activity activity, String dialogTitle, String dialogMessage, String emptyGroupMessage,
            String saveLabel, String cancelLabel, List<GroupSection> sections, String initialGroupId, GroupedSaveCallback saveCallback) {
        if (activity == null || activity.isFinishing() || sections == null || sections.isEmpty()) return;
        showControllerDialog(activity, dialogTitle, saveLabel, cancelLabel,
                new Controller(activity, dialogMessage, emptyGroupMessage, sections, initialGroupId),
                c -> { if (saveCallback != null) saveCallback.onSave(c.allReorderedIdsByGroup()); });
    }

    private interface ControllerSave { void accept(Controller controller); }
    private static void showControllerDialog(Activity activity, String title, String saveLabel, String cancelLabel,
            Controller controller, ControllerSave onSave) {
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(title).setView(controller.buildContentView())
                .setPositiveButton(saveLabel, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeReorderDialog setPositiveButton", (d, w) -> onSave.accept(controller)))
                .setNegativeButton(cancelLabel, null).create();
        dialog.setOnDismissListener(GboardTopRowSwipeUiSafety.dismiss("GboardTopRowSwipeReorderDialog setOnDismissListener", ignored -> controller.release()));
        dialog.show();
    }

    private static final class Controller {
        private final Activity activity; private final String dialogMessage, emptyGroupMessage;
        private final List<GroupSection> groupSections;
        private final LinkedHashMap<String, ArrayList<Item>> itemsByGroup = new LinkedHashMap<>();
        private final ArrayList<RowBinding> rowBindings = new ArrayList<>();
        private final GboardSymbolFooterOrderReorderAnimator reorderAnimator = new GboardSymbolFooterOrderReorderAnimator();
        private final int touchSlop;
        private String selectedGroupId; private LinearLayout groupChipsContainer, listContainer;
        private ScrollView scrollView; private GboardSymbolFooterOrderDragOverlay dragOverlay; private RowBinding draggingRow;

        Controller(Activity activity, String dialogMessage, String emptyGroupMessage, List<GroupSection> sections, String initialGroupId) {
            this.activity = activity; this.dialogMessage = dialogMessage != null ? dialogMessage : "";
            this.emptyGroupMessage = emptyGroupMessage != null ? emptyGroupMessage : ""; this.groupSections = sections;
            for (GroupSection s : sections) itemsByGroup.put(s.id, new ArrayList<>(s.items));
            this.selectedGroupId = (initialGroupId != null && itemsByGroup.containsKey(initialGroupId)) ? initialGroupId : sections.get(0).id;
            this.touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        }

        private ArrayList<Item> activeItems() { ArrayList<Item> l = itemsByGroup.get(selectedGroupId); return l != null ? l : new ArrayList<>(); }

        View buildContentView() {
            LinearLayout wrapper = new LinearLayout(activity); wrapper.setOrientation(LinearLayout.VERTICAL);
            if (groupSections.size() > 1) {
                HorizontalScrollView chipsScroll = GboardTopRowUi.createChipBarScroll(activity, 8, 4);
                groupChipsContainer = new LinearLayout(activity); groupChipsContainer.setOrientation(LinearLayout.HORIZONTAL); groupChipsContainer.setGravity(Gravity.CENTER_VERTICAL);
                chipsScroll.addView(groupChipsContainer, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                LinearLayout.LayoutParams cp = GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cp.setMarginStart(dp(24)); cp.setMarginEnd(dp(24)); wrapper.addView(chipsScroll, cp);
                renderGroupChips();
            }
            scrollView = new ScrollView(activity); scrollView.setFillViewport(true); scrollView.setClipToPadding(false);
            LinearLayout content = new LinearLayout(activity); content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(24), dp(8), dp(24), dp(12));
            if (!dialogMessage.isEmpty()) {
                TextView msg = new TextView(activity); msg.setText(dialogMessage);
                msg.setTextColor(resolveColor(android.R.attr.textColorSecondary, 0xFF5F6B7A));
                msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); content.addView(msg);
            }
            listContainer = new LinearLayout(activity); listContainer.setOrientation(LinearLayout.VERTICAL);
            content.addView(listContainer, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(12)));
            renderRows(); scrollView.addView(content);
            wrapper.addView(scrollView, GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            return wrapper;
        }

        List<String> currentIds() { List<String> ids = new ArrayList<>(); for (Item item : activeItems()) ids.add(item.id); return ids; }

        Map<String, List<String>> allReorderedIdsByGroup() {
            Map<String, List<String>> result = new LinkedHashMap<>();
            for (Map.Entry<String, ArrayList<Item>> entry : itemsByGroup.entrySet()) {
                List<String> ids = new ArrayList<>(entry.getValue().size());
                for (Item item : entry.getValue()) ids.add(item.id);
                result.put(entry.getKey(), ids);
            }
            return result;
        }

        void release() { finishDrag(false); reorderAnimator.cancel(listContainer); }

        private void renderGroupChips() {
            if (groupChipsContainer == null) return;
            groupChipsContainer.removeAllViews();
            for (int i = 0; i < groupSections.size(); i++) {
                GroupSection s = groupSections.get(i);
                ArrayList<Item> groupItems = itemsByGroup.get(s.id);
                TextView chip = GboardTopRowUi.buildFilterChip(activity, s.label + " (" + (groupItems != null ? groupItems.size() : 0) + ")", s.id.equals(selectedGroupId), 14, 8, 13f);
                chip.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeReorderDialog setOnClickListener", view -> {
                    if (!s.id.equals(selectedGroupId)) {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        finishDrag(false); reorderAnimator.cancel(listContainer); selectedGroupId = s.id;
                        renderGroupChips(); renderRows(); if (scrollView != null) scrollView.scrollTo(0, 0);
                    }
                }));
                LinearLayout.LayoutParams lp = GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) lp.setMarginStart(dp(8));
                groupChipsContainer.addView(chip, lp);
            }
        }

        private void renderRows() {
            if (listContainer == null) return;
            listContainer.removeAllViews(); rowBindings.clear();
            ArrayList<Item> currentItems = activeItems();
            if (currentItems.isEmpty()) {
                TextView empty = new TextView(activity);
                empty.setText(emptyGroupMessage.isEmpty() ? "No actions in this group" : emptyGroupMessage);
                empty.setTextColor(resolveColor(android.R.attr.textColorSecondary, 0xFF5F6B7A));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f); empty.setGravity(Gravity.CENTER);
                empty.setPadding(dp(12), dp(24), dp(12), dp(24));
                listContainer.addView(empty, GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return;
            }
            boolean draggable = currentItems.size() > 1;
            for (int i = 0; i < currentItems.size(); i++) {
                RowBinding b = buildRow(i + 1, currentItems.get(i), draggable); rowBindings.add(b);
                listContainer.addView(b.root, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, i > 0 ? dp(8) : 0));
            }
        }

        private RowBinding buildRow(int pos, Item item, boolean draggable) {
            boolean night = GboardTopRowUi.isNight(activity);
            int secColor = resolveColor(android.R.attr.textColorSecondary, 0xFF5F6B7A);
            LinearLayout root = new LinearLayout(activity); root.setOrientation(LinearLayout.HORIZONTAL); root.setGravity(Gravity.CENTER_VERTICAL);
            root.setPadding(dp(14), dp(12), dp(12), dp(12));
            root.setBackground(GboardTopRowUi.roundedBox(night ? Color.parseColor("#FF1D2126") : Color.WHITE, night ? 0x26E2E2E6 : 0x1F44474E, dp(1), dp(16)));

            TextView indexView = new TextView(activity); indexView.setText("#" + pos); indexView.setTextColor(secColor);
            indexView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f); indexView.setTypeface(Typeface.DEFAULT_BOLD); indexView.setMinWidth(dp(28));
            root.addView(indexView, GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout col = new LinearLayout(activity); col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams colParams = GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f); colParams.setMarginStart(dp(8));
            root.addView(col, colParams);

            TextView titleView = new TextView(activity); titleView.setText(item.title);
            titleView.setTextColor(resolveColor(android.R.attr.textColorPrimary, 0xFF101828)); titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD); titleView.setSingleLine(true); titleView.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(titleView);

            if (!item.subtitle.isEmpty()) {
                TextView sub = new TextView(activity); sub.setText(item.subtitle); sub.setTextColor(secColor);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); sub.setSingleLine(true); sub.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(sub);
            }

            TextView handleView = new TextView(activity); handleView.setText("\u2630"); handleView.setGravity(Gravity.CENTER);
            handleView.setTextColor(secColor); handleView.setAlpha(draggable ? 1f : 0.35f); handleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            handleView.setTypeface(Typeface.DEFAULT_BOLD); handleView.setMinWidth(dp(36)); handleView.setMinHeight(dp(36));
            LinearLayout.LayoutParams hp = GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); hp.setMarginStart(dp(8));
            root.addView(handleView, hp);

            RowBinding binding = new RowBinding(root, indexView, item);
            if (draggable) handleView.setOnTouchListener(GboardTopRowSwipeUiSafety.touch("GboardTopRowSwipeReorderDialog setOnTouchListener", new HandleTouchListener(binding)));
            return binding;
        }

        private void startDrag(RowBinding rowBinding, float rawY) {
            if (rowBinding == null || listContainer == null || rowBinding.root.getParent() != listContainer) return;
            GboardSymbolFooterOrderDragOverlay overlay = GboardSymbolFooterOrderDragOverlay.attach(listContainer, rowBinding.root, rawY);
            if (overlay == null) return;
            draggingRow = rowBinding; dragOverlay = overlay; rowBinding.root.setAlpha(0f);
            listContainer.requestDisallowInterceptTouchEvent(true);
        }

        private void updateDrag(float rawY) {
            if (draggingRow == null || dragOverlay == null) return;
            dragOverlay.updateRawY(rawY); maybeMoveDraggedRow(); maybeAutoScroll(rawY);
        }

        private void finishDrag(boolean animateOverlay) {
            if (draggingRow == null) return;
            RowBinding finishedRow = draggingRow; GboardSymbolFooterOrderDragOverlay finishedOverlay = dragOverlay;
            draggingRow = null; dragOverlay = null;
            if (listContainer != null) listContainer.requestDisallowInterceptTouchEvent(false);
            Runnable endAction = () -> finishedRow.root.setAlpha(1f);
            if (!animateOverlay || finishedOverlay == null) { if (finishedOverlay != null) finishedOverlay.remove(); endAction.run(); return; }
            finishedOverlay.animateTo(finishedRow.root, endAction);
        }

        private void maybeMoveDraggedRow() {
            if (draggingRow == null || dragOverlay == null || listContainer == null) return;
            int idx = listContainer.indexOfChild(draggingRow.root);
            if (idx < 0) return;
            View next = idx < listContainer.getChildCount() - 1 ? listContainer.getChildAt(idx + 1) : null;
            if (next != null && dragOverlay.bottomInHost() > next.getTop() + next.getHeight() * 0.6f) { moveRowAcross(idx, idx + 1); return; }
            View prev = idx > 0 ? listContainer.getChildAt(idx - 1) : null;
            if (prev != null && dragOverlay.topInHost() < prev.getTop() + prev.getHeight() * 0.4f) moveRowAcross(idx, idx - 1);
        }

        private void moveRowAcross(int currentIndex, int siblingIndex) {
            ArrayList<Item> currentItems = activeItems();
            if (listContainer == null || currentIndex < 0 || siblingIndex < 0
                    || currentIndex >= listContainer.getChildCount() || siblingIndex >= listContainer.getChildCount()
                    || currentIndex >= currentItems.size() || siblingIndex >= currentItems.size()) return;
            View sibling = listContainer.getChildAt(siblingIndex);
            if (sibling == null) return;
            List<GboardSymbolFooterOrderReorderAnimator.RowPosition> prevPos = reorderAnimator.capture(listContainer, draggingRow != null ? draggingRow.root : null);
            listContainer.removeViewAt(siblingIndex); listContainer.addView(sibling, currentIndex);
            Collections.swap(currentItems, currentIndex, siblingIndex); Collections.swap(rowBindings, currentIndex, siblingIndex);
            for (int i = 0; i < listContainer.getChildCount(); i++) {
                View child = listContainer.getChildAt(i);
                if (child != null && child.getLayoutParams() instanceof LinearLayout.LayoutParams params) { params.topMargin = i > 0 ? dp(8) : 0; child.setLayoutParams(params); }
                if (i < rowBindings.size()) rowBindings.get(i).indexView.setText("#" + (i + 1));
            }
            reorderAnimator.animateToNewLayout(listContainer, prevPos, draggingRow != null ? draggingRow.root : null);
        }

        private void maybeAutoScroll(float rawY) {
            if (scrollView == null) return;
            int[] loc = new int[2]; scrollView.getLocationOnScreen(loc);
            int top = loc[1], bottom = top + scrollView.getHeight(), threshold = dp(56), step = dp(16);
            if (rawY < top + threshold) scrollView.smoothScrollBy(0, -step);
            else if (rawY > bottom - threshold) scrollView.smoothScrollBy(0, step);
        }

        private int resolveColor(int attr, int fallback) {
            TypedValue tv = new TypedValue();
            if (activity.getTheme().resolveAttribute(attr, tv, true)) {
                if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) return tv.data;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) try { return activity.getColor(tv.resourceId); } catch (Throwable ignored) { return fallback; }
            }
            return fallback;
        }

        private int dp(int value) { return GboardTopRowUi.dp(activity, value); }

        private final class HandleTouchListener implements View.OnTouchListener {
            private final RowBinding rowBinding; private float downRawX, downRawY;
            HandleTouchListener(RowBinding rowBinding) { this.rowBinding = rowBinding; }
            @Override public boolean onTouch(View view, MotionEvent event) {
                if (view == null || event == null) return false;
                return switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> {
                        downRawX = event.getRawX(); downRawY = event.getRawY();
                        if (draggingRow != null) yield false;
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        startDrag(rowBinding, downRawY); yield true;
                    }
                    case MotionEvent.ACTION_MOVE -> draggingRow == rowBinding
                            ? (updateDrag(event.getRawY()) == null ? true : true)
                            : (Math.abs(event.getRawX() - downRawX) <= touchSlop && Math.abs(event.getRawY() - downRawY) <= touchSlop);
                    case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        if (draggingRow == rowBinding) { finishDrag(true); yield true; }
                        yield false;
                    }
                    default -> false;
                };
            }
            private Object updateDrag(float rawY) { Controller.this.updateDrag(rawY); return null; }
        }
    }

    private static final class RowBinding {
        final LinearLayout root; final TextView indexView; final Item item;
        RowBinding(LinearLayout root, TextView indexView, Item item) { this.root = root; this.indexView = indexView; this.item = item; }
    }
}
