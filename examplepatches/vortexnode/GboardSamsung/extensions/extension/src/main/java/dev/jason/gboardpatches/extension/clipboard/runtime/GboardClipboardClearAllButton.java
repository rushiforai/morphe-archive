package dev.jason.gboardpatches.extension.clipboard;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;

import dev.jason.gboardpatches.extension.toolbarroundchips.GboardToolbarRoundChipsRuntime;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.view.animation.AccelerateInterpolator;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Injects a native-styled "Clear all unpinned" trash button into Gboard's Clipboard header.
 * Deletes strictly unpinned items (item_type = 0), preserving all pinned items (item_type = 1).
 */
final class GboardClipboardClearAllButton {
    static final String BUTTON_TAG = "gboard_patches_clipboard_clear_all_btn";
    private static final int BUTTON_SIZE_DP = 38;
    private static final int ICON_PADDING_DP = 9;
    private static final Map<View, SelectionModeWatcher> WATCHERS = new WeakHashMap<>();

    private GboardClipboardClearAllButton() {
    }

    static void sync(
            View recycler,
            Context context,
            boolean enabled,
            GboardClipboardRuntimeSupport support) {
        if (recycler == null || context == null || support == null) {
            return;
        }
        try {
            ViewGroup root = findClipboardRoot(recycler);
            if (root == null) {
                return;
            }
            View existing = findTaggedView(root, BUTTON_TAG);
            if (!enabled) {
                if (existing != null && existing.getParent() instanceof ViewGroup parent) {
                    parent.removeView(existing);
                }
                return;
            }
            ViewGroup headerContainer = findHeaderButtonContainer(root, recycler);
            if (headerContainer == null) {
                return;
            }
            int iconColor = resolveHeaderIconColor(headerContainer, context);
            if (existing instanceof ImageButton button) {
                if (button.getDrawable() instanceof TrashIconDrawable icon) {
                    icon.setColor(iconColor);
                    button.invalidate();
                }
                applySiblingChipStyle(headerContainer, button, iconColor);
                if (button.getParent() != headerContainer) {
                    if (button.getParent() instanceof ViewGroup oldParent) {
                        oldParent.removeView(button);
                    }
                    attachButton(headerContainer, button);
                }
                button.setOnClickListener(v -> clearUnpinnedItems(context, recycler, support));
                ViewGroup headerScope = findHeaderScope(headerContainer, root, recycler);
                updateButtonVisibility(button, headerContainer, headerScope, recycler);
                installSelectionWatcher(button, headerContainer, headerScope, recycler);
                return;
            }
            ImageButton button = createButton(context, iconColor,
                    () -> clearUnpinnedItems(context, recycler, support));
            applySiblingChipStyle(headerContainer, button, iconColor);
            attachButton(headerContainer, button);
            ViewGroup headerScope = findHeaderScope(headerContainer, root, recycler);
            updateButtonVisibility(button, headerContainer, headerScope, recycler);
            installSelectionWatcher(button, headerContainer, headerScope, recycler);
        } catch (Throwable ignored) {
            // Never disrupt Gboard's stock clipboard layout.
        }
    }

    static void clearUnpinnedItems(
            Context context,
            View recycler,
            GboardClipboardRuntimeSupport support) {
        if (context == null || support == null) {
            return;
        }
        support.runSafely("clear unpinned clipboard items", () -> {
            ClassLoader classLoader = recycler != null
                    ? recycler.getClass().getClassLoader()
                    : context.getClassLoader();
            GboardClipboardRuntimeSupport.ReflectionHandles handles =
                    support.reflectionHandles(classLoader);
            Uri clipboardUri = support.createClipboardUri(handles, context);
            if (clipboardUri == null) {
                return;
            }
            List<Long> unpinnedIds = queryUnpinnedIds(context, clipboardUri, support);
            if (unpinnedIds.isEmpty()) {
                showToast(context, isRussian(context)
                        ? "Нет незакреплённых записей"
                        : "No unpinned items to clear");
                return;
            }
            handles.deleteClipsMethod.invoke(null, context, unpinnedIds);
            animateAndRefreshRecyclerAdapter(context, recycler, handles, support, unpinnedIds);
            int count = unpinnedIds.size();
            showToast(context, isRussian(context)
                    ? "Очищено записей: " + count
                    : "Cleared " + count + " unpinned item" + (count == 1 ? "" : "s"));
        });
    }

    static List<Long> queryUnpinnedIds(
            Context context,
            Uri clipboardUri,
            GboardClipboardRuntimeSupport support) {
        List<Long> ids = new ArrayList<>();
        Cursor cursor = null;
        try {
            cursor = support.queryCursor(
                    context,
                    clipboardUri,
                    new String[] { "_id" },
                    "item_type = ?",
                    new String[] { "0" },
                    null);
            if (cursor != null && !cursor.isClosed()) {
                int idColumn = cursor.getColumnIndex("_id");
                if (idColumn >= 0 && cursor.moveToFirst()) {
                    do {
                        ids.add(cursor.getLong(idColumn));
                    } while (cursor.moveToNext());
                }
            }
        } finally {
            support.closeQuietly(cursor);
        }
        return ids;
    }

    static void animateAndRefreshRecyclerAdapter(
            Context context,
            View recycler,
            GboardClipboardRuntimeSupport.ReflectionHandles handles,
            GboardClipboardRuntimeSupport support,
            List<Long> deletedIds) {
        if (recycler == null || handles == null) {
            return;
        }
        try {
            Object adapter = resolveClipboardAdapter(recycler, handles, support);
            if (adapter == null) {
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Clipboard", "clearAll: adapter not found for " + recycler.getClass().getName());
                return;
            }
            Set<Long> deletedIdSet = deletedIds == null
                    ? new HashSet<>()
                    : new HashSet<>(deletedIds);
            List<View> animatedViews = collectVisibleUnpinnedCardViews(
                    recycler, support, deletedIdSet);
            if (animatedViews.isEmpty() || !recycler.isAttachedToWindow()) {
                int removed = pruneDeletedItemsFromAdapter(adapter, handles, support, deletedIdSet);
                recycler.invalidate();
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Clipboard", "clearAll immediate pruned=" + removed + " animated=0");
                return;
            }
            AtomicBoolean committed = new AtomicBoolean(false);
            Runnable commitCleanup = () -> {
                if (!committed.compareAndSet(false, true)) {
                    return;
                }
                for (View v : animatedViews) {
                    v.animate().cancel();
                    v.setAlpha(1f);
                    v.setScaleX(1f);
                    v.setScaleY(1f);
                    v.setTranslationY(0f);
                }
                try {
                    int removed = pruneDeletedItemsFromAdapter(adapter, handles, support, deletedIdSet);
                    recycler.invalidate();
                    dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                            "Clipboard", "clearAll animated=" + animatedViews.size() + " pruned=" + removed);
                } catch (Throwable ignored) {
                    // Best-effort immediate UI refresh.
                }
            };
            float liftPx = -dpToPx(context, 10);
            AccelerateInterpolator interpolator = new AccelerateInterpolator(1.4f);
            int lastIndex = animatedViews.size() - 1;
            for (int i = 0; i < animatedViews.size(); i++) {
                View card = animatedViews.get(i);
                long delayMs = Math.min(i * 18L, 90L);
                android.view.ViewPropertyAnimator anim = card.animate()
                        .alpha(0f)
                        .scaleX(0.86f)
                        .scaleY(0.86f)
                        .translationY(liftPx)
                        .setStartDelay(delayMs)
                        .setDuration(180L)
                        .setInterpolator(interpolator);
                if (i == lastIndex) {
                    anim.setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            card.animate().setListener(null);
                            commitCleanup.run();
                        }

                        @Override
                        public void onAnimationCancel(Animator animation) {
                            card.animate().setListener(null);
                            commitCleanup.run();
                        }
                    });
                }
                anim.start();
            }
        } catch (Throwable failure) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "Clipboard", "clearAll UI refresh failed", failure);
        }
    }

    static Object resolveClipboardAdapter(
            View recycler,
            GboardClipboardRuntimeSupport.ReflectionHandles handles,
            GboardClipboardRuntimeSupport support) {
        Class<?> adapterClass = handles.adapterItemsField != null
                ? handles.adapterItemsField.getDeclaringClass()
                : (handles.adapterRefreshMethod != null
                        ? handles.adapterRefreshMethod.getDeclaringClass()
                        : null);
        if (support != null) {
            Object tracked = support.activeAdapter();
            if (tracked != null && (adapterClass == null || adapterClass.isInstance(tracked))) {
                return tracked;
            }
        }
        if (recycler != null && adapterClass != null) {
            for (Class<?> cls = recycler.getClass(); cls != null && cls != Object.class;
                    cls = cls.getSuperclass()) {
                for (java.lang.reflect.Field field : cls.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                        continue;
                    }
                    try {
                        field.setAccessible(true);
                        Object value = field.get(recycler);
                        if (value != null && adapterClass.isInstance(value)) {
                            return value;
                        }
                    } catch (Throwable ignored) {
                        // Continue scanning superclass fields.
                    }
                }
            }
        }
        if (recycler != null) {
            try {
                Method getAdapter = recycler.getClass().getMethod("getAdapter");
                return getAdapter.invoke(recycler);
            } catch (Throwable ignored) {
                // Obfuscated RecyclerView does not expose getAdapter by name.
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    static int pruneDeletedItemsFromAdapter(
            Object adapter,
            GboardClipboardRuntimeSupport.ReflectionHandles handles,
            GboardClipboardRuntimeSupport support,
            Set<Long> deletedIdSet) throws Throwable {
        if (adapter == null || handles == null) {
            return 0;
        }
        int removed = 0;
        if (handles.adapterItemsField != null
                && handles.adapterItemsField.getDeclaringClass().isInstance(adapter)) {
            List<Object> items = (List<Object>) handles.adapterItemsField.get(adapter);
            if (items != null && !items.isEmpty()) {
                for (int i = items.size() - 1; i >= 0; i--) {
                    Object item = items.get(i);
                    if (isDeletedUnpinnedItem(item, handles, support, deletedIdSet)) {
                        items.remove(i);
                        removed++;
                        if (handles.adapterNotifyItemRemovedMethod != null
                                && handles.adapterNotifyItemRemovedMethod.getDeclaringClass().isInstance(adapter)) {
                            try {
                                handles.adapterNotifyItemRemovedMethod.invoke(adapter, i);
                            } catch (Throwable ignored) {
                                // Fall through to full refresh below.
                            }
                        }
                    }
                }
                if (handles.adapterRecentCountField != null
                        && handles.adapterRecentCountField.getDeclaringClass().isInstance(adapter)) {
                    int remainingRecent = countRemainingRecentItems(items, handles, support);
                    handles.adapterRecentCountField.setInt(adapter, remainingRecent);
                }
            }
        }
        if (handles.adapterRefreshMethod != null
                && handles.adapterRefreshMethod.getDeclaringClass().isInstance(adapter)) {
            handles.adapterRefreshMethod.invoke(adapter);
        }
        return removed;
    }

    private static List<View> collectVisibleUnpinnedCardViews(
            View recycler,
            GboardClipboardRuntimeSupport support,
            Set<Long> deletedIdSet) {
        List<View> result = new ArrayList<>();
        if (!(recycler instanceof ViewGroup group) || support == null) {
            return result;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE
                    && containsDeletedUnpinnedBoundClip(child, support, deletedIdSet)) {
                result.add(child);
            }
        }
        return result;
    }

    private static boolean containsDeletedUnpinnedBoundClip(
            View view,
            GboardClipboardRuntimeSupport support,
            Set<Long> deletedIdSet) {
        if (view instanceof TextView tv) {
            GboardClipboardRuntimeSupport.BoundClipInfo info = support.boundClipInfo(tv);
            if (info != null && !info.pinned
                    && (deletedIdSet.isEmpty() || deletedIdSet.contains(info.clipId))) {
                return true;
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (containsDeletedUnpinnedBoundClip(group.getChildAt(i), support, deletedIdSet)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isDeletedUnpinnedItem(
            Object item,
            GboardClipboardRuntimeSupport.ReflectionHandles handles,
            GboardClipboardRuntimeSupport support,
            Set<Long> deletedIdSet) {
        if (item == null
                || item == handles.recentHeader
                || item == handles.pinnedHeader
                || item == handles.specialHeader) {
            return false;
        }
        try {
            if (support.isPinned(handles, item)) {
                return false;
            }
            long id = support.clipId(handles, item);
            if (deletedIdSet.contains(id)) {
                return true;
            }
            return deletedIdSet.isEmpty() && support.clipItemType(handles, item) == 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int countRemainingRecentItems(
            List<Object> items,
            GboardClipboardRuntimeSupport.ReflectionHandles handles,
            GboardClipboardRuntimeSupport support) {
        int count = 0;
        boolean inRecentSection = false;
        for (int i = 0; i < items.size(); i++) {
            Object item = items.get(i);
            if (item == handles.recentHeader) {
                inRecentSection = true;
                continue;
            }
            if (item == handles.pinnedHeader || item == handles.specialHeader) {
                if (inRecentSection) {
                    break;
                }
                continue;
            }
            if (!inRecentSection) {
                continue;
            }
            try {
                if (!support.isPinned(handles, item)) {
                    count++;
                }
            } catch (Throwable ignored) {
                // Skip non-clip entries.
            }
        }
        return count;
    }

    private static ImageButton createButton(Context context, int iconColor, Runnable onClick) {
        ImageButton button = new ImageButton(context);
        button.setTag(BUTTON_TAG);
        button.setContentDescription(isRussian(context)
                ? "Очистить незакреплённые записи"
                : "Clear unpinned clipboard items");
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int padPx = dpToPx(context, ICON_PADDING_DP);
        button.setPadding(padPx, padPx, padPx, padPx);

        TypedValue outValue = new TypedValue();
        if (context.getTheme() != null && context.getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless, outValue, true)) {
            button.setBackgroundResource(outValue.resourceId);
        } else {
            button.setBackgroundColor(Color.TRANSPARENT);
        }

        button.setImageDrawable(new TrashIconDrawable(iconColor));
        button.setOnClickListener(v -> onClick.run());
        return button;
    }

    static void applySiblingChipStyle(
            ViewGroup headerContainer, ImageButton button, int iconColor) {
        Context context = headerContainer.getContext();
        if (GboardToolbarRoundChipsRuntime.isToolbarChipsEnabled(context)) {
            int chipColor = GboardToolbarRoundChipsRuntime.resolveToolbarChipColor(headerContainer);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(chipColor);
            button.setBackground(circle);
            return;
        }
        TypedValue outValue = new TypedValue();
        if (context.getTheme() != null && context.getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless, outValue, true)) {
            button.setBackgroundResource(outValue.resourceId);
        } else {
            button.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    private static Drawable findSiblingChipBackground(ViewGroup headerContainer) {
        for (int i = headerContainer.getChildCount() - 1; i >= 0; i--) {
            View child = headerContainer.getChildAt(i);
            if (child == null || isOwnInjectedButton(child)
                    || child.getVisibility() != View.VISIBLE) {
                continue;
            }
            Drawable cloned = extractClonableBackground(child);
            if (cloned != null) {
                return cloned;
            }
        }
        return null;
    }

    private static Drawable extractClonableBackground(View view) {
        Drawable bg = view.getBackground();
        if (bg != null && !isTransparentColor(bg)) {
            Drawable.ConstantState state = bg.getConstantState();
            if (state != null) {
                return state.newDrawable(view.getResources()).mutate();
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                Drawable nested = extractClonableBackground(group.getChildAt(i));
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static boolean isTransparentColor(Drawable drawable) {
        return drawable instanceof ColorDrawable cd && Color.alpha(cd.getColor()) == 0;
    }

    private static View findReferenceSibling(ViewGroup headerContainer) {
        for (int i = headerContainer.getChildCount() - 1; i >= 0; i--) {
            View child = headerContainer.getChildAt(i);
            if (child != null && !isOwnInjectedButton(child)
                    && child.getVisibility() == View.VISIBLE && child.isClickable()) {
                return child;
            }
        }
        return null;
    }

    static void attachButton(ViewGroup headerContainer, ImageButton button) {
        int sizePx = dpToPx(headerContainer.getContext(), BUTTON_SIZE_DP);
        View sibling = findReferenceSibling(headerContainer);
        if (sibling != null) {
            int sw = sibling.getWidth();
            int sh = sibling.getHeight();
            if (sw > 0 && sh > 0 && Math.abs(sw - sh) <= dpToPx(headerContainer.getContext(), 6)) {
                sizePx = Math.min(sw, sh);
            } else if (sibling.getLayoutParams() != null
                    && sibling.getLayoutParams().width > 0
                    && sibling.getLayoutParams().height > 0
                    && Math.abs(sibling.getLayoutParams().width - sibling.getLayoutParams().height)
                    <= dpToPx(headerContainer.getContext(), 6)) {
                sizePx = Math.min(sibling.getLayoutParams().width, sibling.getLayoutParams().height);
            }
        }
        ViewGroup.LayoutParams params;
        if (headerContainer instanceof LinearLayout) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(sizePx, sizePx);
            lp.gravity = Gravity.CENTER_VERTICAL;
            int sideMargin = dpToPx(headerContainer.getContext(), 4);
            lp.setMarginStart(sideMargin);
            lp.setMarginEnd(sideMargin);
            params = lp;
        } else {
            params = new ViewGroup.LayoutParams(sizePx, sizePx);
        }
        int insertIndex = Math.max(0, headerContainer.getChildCount() - 1);
        headerContainer.addView(button, insertIndex, params);
    }

    static void updateButtonVisibility(
            View button, ViewGroup headerContainer, ViewGroup root) {
        updateButtonVisibility(button, headerContainer, root, null);
    }

    static void updateButtonVisibility(
            View button, ViewGroup headerContainer, ViewGroup headerScope, View recycler) {
        if (button == null || headerContainer == null) {
            return;
        }
        boolean selectionActive = isSelectionModeActive(headerContainer, headerScope, recycler);
        int desired = selectionActive ? View.GONE : View.VISIBLE;
        if (button.getVisibility() != desired) {
            button.setVisibility(desired);
        }
    }

    static boolean isSelectionModeActive(ViewGroup headerContainer, ViewGroup root) {
        return isSelectionModeActive(headerContainer, root, null);
    }

    static boolean isSelectionModeActive(
            ViewGroup headerContainer, ViewGroup headerScope, View recycler) {
        ViewGroup scanRoot = headerScope != null ? headerScope : headerContainer;
        if (scanRoot != null) {
            if (hasVisibleSelectionHeaderControl(scanRoot)) {
                return true;
            }
            if (hasSelectionCountHeaderText(scanRoot)) {
                return true;
            }
            if (isMasterSwitchHiddenInHeader(scanRoot)) {
                return true;
            }
        }
        View checkBoxRoot = recycler != null ? recycler : headerScope;
        return checkBoxRoot != null && hasVisibleSelectionCheckBox(checkBoxRoot);
    }

    static ViewGroup findHeaderScope(
            ViewGroup headerContainer, ViewGroup fallbackRoot, View recycler) {
        if (headerContainer == null) {
            return fallbackRoot;
        }
        ViewGroup best = headerContainer;
        View current = headerContainer;
        for (int depth = 0; depth < 3 && current != null; depth++) {
            if (current.getParent() instanceof ViewGroup parent) {
                if (recycler != null && containsView(parent, recycler)) {
                    break;
                }
                best = parent;
                Object tag = parent.getTag();
                if (tag instanceof String s && s.contains("keyboard-header-area")) {
                    return parent;
                }
                current = parent;
            } else {
                break;
            }
        }
        return best;
    }

    private static boolean isRecyclerView(View view) {
        return view != null && view.getClass().getName().contains("RecyclerView");
    }

    private static boolean isOwnInjectedButton(View view) {
        if (view == null) {
            return false;
        }
        Object tag = view.getTag();
        return BUTTON_TAG.equals(tag)
                || GboardClipboardSearchButton.BUTTON_TAG.equals(tag)
                || GboardClipboardBackspaceButton.BUTTON_TAG.equals(tag);
    }

    private static boolean hasSelectionCountHeaderText(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE
                || isOwnInjectedButton(view) || isRecyclerView(view)) {
            return false;
        }
        if (view instanceof TextView tv && !(view instanceof android.widget.CompoundButton)) {
            CharSequence cs = tv.getText();
            if (cs != null && cs.length() > 0) {
                String text = cs.toString().trim();
                String lower = text.toLowerCase(Locale.ROOT);
                if (lower.contains("выбрано") || lower.contains("selected")) {
                    return true;
                }
                if (text.length() <= 24) {
                    for (int i = 0; i < text.length(); i++) {
                        if (Character.isDigit(text.charAt(i))) {
                            return true;
                        }
                    }
                }
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasSelectionCountHeaderText(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isMasterSwitchHiddenInHeader(View view) {
        int[] counts = new int[2]; // [0] = total switches, [1] = visible switches
        countHeaderSwitches(view, counts);
        return counts[0] > 0 && counts[1] == 0;
    }

    private static void countHeaderSwitches(View view, int[] counts) {
        if (view == null || isOwnInjectedButton(view) || isRecyclerView(view)) {
            return;
        }
        if (view instanceof android.widget.CompoundButton && !(view instanceof CheckBox)) {
            counts[0]++;
            if (view.getVisibility() == View.VISIBLE) {
                counts[1]++;
            }
            return;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                countHeaderSwitches(group.getChildAt(i), counts);
            }
        }
    }

    private static boolean hasVisibleSelectionHeaderControl(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE
                || isOwnInjectedButton(view) || isRecyclerView(view)) {
            return false;
        }
        int id = view.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                String entryName = view.getResources().getResourceEntryName(id);
                if (entryName != null && isSelectionHeaderToken(entryName)) {
                    return true;
                }
            } catch (Resources.NotFoundException ignored) {
                // Ignore dynamic IDs.
            }
        }
        CharSequence desc = view.getContentDescription();
        if (desc != null && isSelectionDescription(desc.toString())) {
            return true;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasVisibleSelectionHeaderControl(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean isSelectionHeaderToken(String entryName) {
        String lower = entryName.toLowerCase(Locale.US);
        return lower.contains("delete")
                || lower.contains("trash")
                || lower.contains("pin_button")
                || lower.contains("unpin")
                || lower.contains("select_all")
                || lower.contains("selected_count")
                || lower.contains("multi_select");
    }

    static boolean isSelectionDescription(String description) {
        String lower = description.toLowerCase(Locale.ROOT);
        return lower.contains("delete")
                || lower.contains("удалить")
                || lower.contains("select all")
                || lower.contains("выбрать все")
                || lower.contains("выбрать всё")
                || lower.equals("pin")
                || lower.equals("unpin")
                || lower.equals("закрепить")
                || lower.equals("открепить");
    }

    private static boolean hasVisibleSelectionCheckBox(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE
                || isOwnInjectedButton(view)) {
            return false;
        }
        if (view instanceof CheckBox) {
            return true;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasVisibleSelectionCheckBox(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    static void installSelectionWatcher(
            ImageButton button, ViewGroup headerContainer, ViewGroup root) {
        installSelectionWatcher(button, headerContainer, root, null);
    }

    static void installSelectionWatcher(
            ImageButton button, ViewGroup headerContainer, ViewGroup headerScope, View recycler) {
        SelectionModeWatcher existing;
        synchronized (WATCHERS) {
            existing = WATCHERS.get(button);
        }
        if (existing != null) {
            existing.updateTargets(headerContainer, headerScope, recycler);
            return;
        }
        SelectionModeWatcher watcher = new SelectionModeWatcher(
                button, headerContainer, headerScope, recycler);
        synchronized (WATCHERS) {
            WATCHERS.put(button, watcher);
        }
        button.addOnAttachStateChangeListener(watcher);
        if (button.isAttachedToWindow()) {
            watcher.register();
        }
    }

    private static final class SelectionModeWatcher
            implements View.OnAttachStateChangeListener,
                    ViewTreeObserver.OnGlobalLayoutListener,
                    ViewTreeObserver.OnPreDrawListener {
        private final ImageButton button;
        private ViewGroup headerContainer;
        private ViewGroup root;
        private View recycler;
        private ViewTreeObserver observedTree;

        SelectionModeWatcher(
                ImageButton button,
                ViewGroup headerContainer,
                ViewGroup root,
                View recycler) {
            this.button = button;
            this.headerContainer = headerContainer;
            this.root = root;
            this.recycler = recycler;
        }

        void updateTargets(ViewGroup headerContainer, ViewGroup root, View recycler) {
            this.headerContainer = headerContainer;
            this.root = root;
            this.recycler = recycler;
            if (button.isAttachedToWindow()) {
                register();
            }
        }

        void register() {
            ViewTreeObserver vto = button.getViewTreeObserver();
            if (vto != null && vto.isAlive() && vto != observedTree) {
                unregister();
                vto.addOnGlobalLayoutListener(this);
                vto.addOnPreDrawListener(this);
                observedTree = vto;
            }
        }

        void unregister() {
            if (observedTree != null && observedTree.isAlive()) {
                try {
                    observedTree.removeOnGlobalLayoutListener(this);
                    observedTree.removeOnPreDrawListener(this);
                } catch (Throwable ignored) {
                    // Best-effort cleanup.
                }
            }
            observedTree = null;
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            register();
            updateButtonVisibility(button, headerContainer, root, recycler);
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            unregister();
        }

        @Override
        public void onGlobalLayout() {
            try {
                updateButtonVisibility(button, headerContainer, root, recycler);
            } catch (Throwable ignored) {
                // Never disrupt clipboard layout passes.
            }
        }

        @Override
        public boolean onPreDraw() {
            try {
                updateButtonVisibility(button, headerContainer, root, recycler);
            } catch (Throwable ignored) {
                // Never disrupt clipboard draw passes.
            }
            return true;
        }
    }

    static ViewGroup findClipboardRoot(View recycler) {
        View current = recycler;
        ViewGroup topCandidate = null;
        List<ViewGroup> ancestors = new ArrayList<>();
        for (int depth = 0; depth < 10 && current != null; depth++) {
            if (current.getParent() instanceof ViewGroup parent) {
                topCandidate = parent;
                ancestors.add(parent);
                current = parent;
            } else {
                break;
            }
        }
        for (ViewGroup parent : ancestors) {
            if (findNamedHeaderButtonContainer(parent, recycler) != null) {
                return parent;
            }
        }
        for (ViewGroup parent : ancestors) {
            if (findHorizontalHeaderGroup(parent, recycler) != null) {
                return parent;
            }
        }
        return topCandidate;
    }

    private static ViewGroup findNamedHeaderButtonContainer(ViewGroup root, View recycler) {
        View named = findViewByResourceNameHint(
                root,
                "key_pos_clipboard_icons",
                "clipboard_icons",
                "clipboard_header",
                "header_buttons",
                "edit_button");
        if (named instanceof ViewGroup vg && !containsView(vg, recycler)) {
            return vg;
        }
        if (named != null && named.getParent() instanceof ViewGroup parent && !containsView(parent, recycler)) {
            return parent;
        }
        return null;
    }

    static ViewGroup findHeaderButtonContainer(ViewGroup root, View recycler) {
        ViewGroup named = findNamedHeaderButtonContainer(root, recycler);
        if (named != null) {
            return named;
        }
        return findHorizontalHeaderGroup(root, recycler);
    }

    private static View findViewByResourceNameHint(View view, String... hints) {
        if (view == null) {
            return null;
        }
        int id = view.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                String entryName = view.getResources().getResourceEntryName(id);
                if (entryName != null) {
                    String lower = entryName.toLowerCase(Locale.US);
                    for (String hint : hints) {
                        if (lower.contains(hint)) {
                            return view;
                        }
                    }
                }
            } catch (Resources.NotFoundException ignored) {
                // Ignore dynamic IDs.
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findViewByResourceNameHint(group.getChildAt(i), hints);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    private static ViewGroup findHorizontalHeaderGroup(View view, View recycler) {
        if (!(view instanceof ViewGroup group) || containsView(group, recycler)) {
            if (view instanceof ViewGroup parent) {
                for (int i = 0; i < parent.getChildCount(); i++) {
                    ViewGroup match = findHorizontalHeaderGroup(parent.getChildAt(i), recycler);
                    if (match != null) {
                        return match;
                    }
                }
            }
            return null;
        }
        if (group instanceof LinearLayout linear
                && linear.getOrientation() == LinearLayout.HORIZONTAL
                && linear.getChildCount() >= 2
                && linear.getVisibility() == View.VISIBLE) {
            int clickableChildren = 0;
            for (int i = 0; i < linear.getChildCount(); i++) {
                View child = linear.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && child.isClickable()) {
                    clickableChildren++;
                }
            }
            if (clickableChildren >= 2) {
                return linear;
            }
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            ViewGroup match = findHorizontalHeaderGroup(group.getChildAt(i), recycler);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private static boolean containsView(ViewGroup container, View target) {
        if (container == null || target == null) {
            return false;
        }
        View current = target;
        while (current != null) {
            if (current == container) {
                return true;
            }
            if (current.getParent() instanceof View parent) {
                current = parent;
            } else {
                break;
            }
        }
        return false;
    }

    static View findTaggedView(View view, String tag) {
        if (view == null) {
            return null;
        }
        if (tag.equals(view.getTag())) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findTaggedView(group.getChildAt(i), tag);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    static int resolveHeaderIconColor(ViewGroup headerContainer, Context context) {
        for (int i = 0; i < headerContainer.getChildCount(); i++) {
            View child = headerContainer.getChildAt(i);
            if (isOwnInjectedButton(child)) {
                continue;
            }
            if (child instanceof ImageView imageView) {
                ColorStateList tint = imageView.getImageTintList();
                if (tint != null) {
                    return tint.getDefaultColor();
                }
            }
            if (child instanceof TextView textView) {
                return textView.getCurrentTextColor();
            }
        }
        int uiMode = context.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == android.content.res.Configuration.UI_MODE_NIGHT_YES
                ? 0xFFE3E3E3
                : 0xFF444746;
    }

    private static int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.max(1, Math.round(dp * density));
    }

    private static boolean isRussian(Context context) {
        Locale locale = context.getResources().getConfiguration().getLocales().isEmpty()
                ? Locale.getDefault()
                : context.getResources().getConfiguration().getLocales().get(0);
        return locale != null && "ru".equalsIgnoreCase(locale.getLanguage());
    }

    private static void showToast(Context context, String message) {
        try {
            Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // Toast is best-effort feedback.
        }
    }

    static final class TrashIconDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path lidPath = new Path();
        private final Path bodyPath = new Path();

        TrashIconDrawable(int color) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float w = b.width();
            float h = b.height();
            float s = Math.min(w, h);
            float ox = b.left + (w - s) * 0.5f;
            float oy = b.top + (h - s) * 0.5f;
            paint.setStrokeWidth(Math.max(1.5f, s * 0.085f));

            lidPath.reset();
            lidPath.moveTo(ox + s * 0.18f, oy + s * 0.25f);
            lidPath.lineTo(ox + s * 0.82f, oy + s * 0.25f);
            lidPath.moveTo(ox + s * 0.37f, oy + s * 0.25f);
            lidPath.lineTo(ox + s * 0.41f, oy + s * 0.14f);
            lidPath.lineTo(ox + s * 0.59f, oy + s * 0.14f);
            lidPath.lineTo(ox + s * 0.63f, oy + s * 0.25f);
            canvas.drawPath(lidPath, paint);

            bodyPath.reset();
            bodyPath.moveTo(ox + s * 0.26f, oy + s * 0.25f);
            bodyPath.lineTo(ox + s * 0.31f, oy + s * 0.84f);
            bodyPath.lineTo(ox + s * 0.69f, oy + s * 0.84f);
            bodyPath.lineTo(ox + s * 0.74f, oy + s * 0.25f);
            canvas.drawPath(bodyPath, paint);

            canvas.drawLine(ox + s * 0.43f, oy + s * 0.40f, ox + s * 0.44f, oy + s * 0.70f, paint);
            canvas.drawLine(ox + s * 0.57f, oy + s * 0.40f, ox + s * 0.56f, oy + s * 0.70f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
