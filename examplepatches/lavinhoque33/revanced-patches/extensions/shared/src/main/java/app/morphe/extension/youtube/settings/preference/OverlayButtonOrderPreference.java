/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.shared.utils.Utils.dipToPixels;

import android.content.ClipData;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.preference.Preference;
import android.util.AttributeSet;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.youtube.patches.overlaybutton.OverlayButton;
import app.morphe.extension.youtube.patches.overlaybutton.OverlayButtonOrder;
import app.morphe.extension.youtube.patches.overlaybutton.OverlayButtonsLayout;
import app.morphe.extension.youtube.patches.utils.PatchStatus;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ScrollableOverlayButtonsContainer;

/** The preview projects enabled controls from the full saved order, including hidden slots. */
@SuppressWarnings({"unused", "deprecation"})
public class OverlayButtonOrderPreference extends Preference {
    public OverlayButtonOrderPreference(Context context, AttributeSet attrs, int style, int resource) {
        super(context, attrs, style, resource);
        init();
    }

    public OverlayButtonOrderPreference(Context context, AttributeSet attrs, int style) {
        super(context, attrs, style);
        init();
    }

    public OverlayButtonOrderPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public OverlayButtonOrderPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        setPersistent(false);
        updateSummary();
    }

    public void updateSummary() {
        setSummary(str(OverlayButtonsLayout.fixedLayout()
                ? "revanced_overlay_buttons_order_legacy" : "revanced_overlay_buttons_order_summary"));
    }

    // The shared bottom layout has some slots even when their individual hooks were not patched in.
    private boolean included(OverlayButton button) {
        if (ResourceUtils.getIdentifier(button.getViewIdName(), ResourceType.ID, getContext()) == 0) return false;
        return switch (button) {
            case GEMINI -> PatchStatus.Gemini();
            case VOT -> PatchStatus.VoiceOverTranslation();
            case GOOGLE_VOT -> PatchStatus.GoogleVoiceOverTranslation();
            case VIDEO_QUALITY -> findPreferenceInHierarchy(Settings.OVERLAY_BUTTON_VIDEO_QUALITY.key) != null;
            case FULLSCREEN_VIDEO_SCALE, FULLSCREEN_VIDEO_ALIGNMENT ->
                    findPreferenceInHierarchy(Settings.FULLSCREEN_VIDEO_SCALE_BUTTON.key) != null;
            default -> true;
        };
    }

    static boolean enabled(OverlayButton button) {
        return switch (button) {
            case DEARROW -> Settings.DEARROW_VOTE_BUTTON.get();
            case SB_VOTE -> Settings.SB_ENABLED.get() && Settings.SB_VOTING_BUTTON.get();
            case SB_CREATE -> Settings.SB_ENABLED.get() && Settings.SB_CREATE_NEW_SEGMENT.get();
            case VIDEO_DELAY -> Settings.VIDEO_DELAY_OVERLAY_BUTTON.get();
            case WATCH_LATER -> Settings.SAVE_TO_WATCH_LATER_BUTTON.get();
            case RELOAD -> Settings.RELOAD_VIDEO.get();
            case PIP -> Settings.PIP_OVERLAY_BUTTON.get() && Settings.PIP_OVERLAY_BUTTON.isAvailable();
            case GEMINI -> Settings.OVERLAY_BUTTON_GEMINI.get();
            case VOT -> Settings.VOT_ENABLED.get();
            case GOOGLE_VOT -> Settings.GOOGLE_VOT_ENABLED.get();
            case SPEED_DIALOG -> Settings.OVERLAY_BUTTON_SPEED_DIALOG.get();
            case VIDEO_QUALITY -> Settings.OVERLAY_BUTTON_VIDEO_QUALITY.get();
            case COPY_VIDEO_URL -> Settings.OVERLAY_BUTTON_COPY_VIDEO_URL.get();
            case COPY_VIDEO_URL_TIMESTAMP -> Settings.OVERLAY_BUTTON_COPY_VIDEO_URL_TIMESTAMP.get();
            case GHOST_PLAY -> Settings.GHOST_PLAY_ENABLED.get() && Settings.GHOST_PLAY_PLAYER_BUTTON.get();
            case LOOP_SEGMENT -> Settings.OVERLAY_BUTTON_LOOP_SEGMENT.get();
            case MUTE_VOLUME -> Settings.OVERLAY_BUTTON_MUTE_VOLUME.get();
            case WHITELIST -> Settings.OVERLAY_BUTTON_WHITELIST.get();
            case PLAY_ALL -> Settings.OVERLAY_BUTTON_PLAY_ALL.get();
            case ALWAYS_REPEAT -> Settings.OVERLAY_BUTTON_ALWAYS_REPEAT.get();
            case EXTERNAL_DOWNLOAD -> Settings.OVERLAY_BUTTON_EXTERNAL_DOWNLOADER.get();
            case FULLSCREEN_VIDEO_SCALE -> Settings.FULLSCREEN_VIDEO_SCALE_BUTTON.get();
            case FULLSCREEN_VIDEO_ALIGNMENT -> Settings.FULLSCREEN_VIDEO_ALIGNMENT_BUTTON.get();
        };
    }

    @Override
    protected void onClick() {
        List<OverlayButton> build = new ArrayList<>();
        for (OverlayButton button : OverlayButton.defaultOrder()) {
            if (included(button)) build.add(button);
        }
        var pending = new PendingOrder(build);
        boolean fixed = pending.fixed;
        var preview = new Preview(getContext(), pending, fixed);
        String title = getTitle() == null ? "" : getTitle().toString();
        var dialog = CustomDialog.create(getContext(), title, null, null, null,
                () -> {
                    if (pending.save()) OverlayButtonsLayout.refreshButtonOrder();
                }, null, fixed ? null : str("revanced_settings_reset"), () -> {
                    pending.reset();
                    preview.render();
                }, false);
        ScrollView content = new ScrollView(getContext());
        content.addView(preview);
        dialog.second.addView(content, dialog.second.getChildCount() - 1,
                new LinearLayout.LayoutParams(-1, -2, 1));
        dialog.first.show();
    }

    static final class PendingOrder {
        private final List<OverlayButton> defaultOrder;
        final List<OverlayButton> buttons;
        int topCount;

        final boolean fixed = OverlayButtonsLayout.fixedLayout();

        PendingOrder(List<OverlayButton> defaultOrder) {
            this.defaultOrder = List.copyOf(defaultOrder);
            String saved = OverlayButtonOrder.effectiveOrder(Settings.OVERLAY_BUTTONS_ORDER.get(), fixed);
            var rows = OverlayButtonOrder.rows(saved, defaultOrder);
            buttons = rows.buttons();
            topCount = rows.topCount();
        }

        void reset() {
            buttons.clear();
            buttons.addAll(defaultOrder);
            topCount = OverlayButtonOrder.rows("", defaultOrder).topCount();
        }

        List<OverlayButton> visible(boolean top) {
            var row = new ArrayList<OverlayButton>();
            for (int i = top ? 0 : topCount; i < (top ? topCount : buttons.size()); i++) {
                OverlayButton button = buttons.get(i);
                if (enabled(button)) row.add(button);
            }
            return row;
        }

        // Anchor the drop to a real button rather than treating hidden controls as visible slots.
        boolean move(OverlayButton button, boolean top, @Nullable OverlayButton before) {
            int from = buttons.indexOf(button);
            int target = before == null ? (top ? topCount : buttons.size()) : buttons.indexOf(before);
            if (from < 0 || target < 0 || button == before) return false;
            if (from < target) target--;
            if (from == target && top == (from < topCount)) return false;
            if (from < topCount) topCount--;
            if (top) topCount++;
            buttons.remove(from);
            buttons.add(target, button);
            return true;
        }

        boolean save() {
            if (fixed) return false;
            String serialized = new OverlayButtonOrder.Rows(buttons, topCount).encode(defaultOrder);
            if (serialized.equals(Settings.OVERLAY_BUTTONS_ORDER.get())) return false;
            Settings.OVERLAY_BUTTONS_ORDER.save(serialized);
            return true;
        }
    }

    static final class Preview extends LinearLayout {
        private final PendingOrder pending;
        private final boolean fixed;
        private final Row top;
        private final Row bottom;
        private final TextView instructions;
        private final int size = dipToPixels(48);

        Preview(Context context, PendingOrder pending, boolean fixed) {
            super(context);
            this.pending = pending;
            this.fixed = fixed;
            setOrientation(VERTICAL);
            instructions = new TextView(context);
            instructions.setTextColor(BaseThemeUtils.getAppForegroundColor());
            instructions.setPadding(0, 0, 0, dipToPixels(12));
            addView(instructions);

            LinearLayout player = new LinearLayout(context);
            player.setOrientation(VERTICAL);
            GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xe51b202c, 0xb4384559, 0xe51b202c});
            glass.setCornerRadius(dipToPixels(16));
            player.setBackground(glass);
            int inset = dipToPixels(8);
            player.setPadding(inset, inset, inset, inset);
            addView(player, -1, -2);
            top = new Row(player, true);
            ImageView play = new ImageView(context);
            play.setImageResource(android.R.drawable.ic_media_play);
            play.setColorFilter(Color.WHITE);
            play.setAlpha(0.7f);
            player.addView(play, -1, dipToPixels(36));
            View progress = new View(context);
            progress.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{0xffff365e, 0x99ffffff, 0x55ffffff}));
            player.addView(progress, -1, dipToPixels(2));
            bottom = new Row(player, false);
            render();
        }

        @Override
        protected void onConfigurationChanged(Configuration config) {
            super.onConfigurationChanged(config);
            render();
        }

        void render() {
            top.render();
            bottom.render();
            boolean empty = top.icons.getChildCount() == 0 && bottom.icons.getChildCount() == 0;
            instructions.setText(str(fixed ? "revanced_overlay_buttons_order_legacy"
                    : empty ? "revanced_overlay_buttons_order_empty" : "revanced_overlay_buttons_order_instructions"));
        }

        /** Draw the insertion marker without shifting any touch targets during a drag. */
        private final class DropTarget extends HorizontalScrollView {
            private final Paint marker = new Paint();
            int insertion = -1;

            DropTarget(Context context) {
                super(context);
                marker.setColor(Color.WHITE);
                marker.setStrokeWidth(dipToPixels(2));
            }

            void mark(int index) {
                if (index == insertion) return;
                insertion = index;
                invalidate();
            }

            @Override
            protected void dispatchDraw(Canvas canvas) {
                super.dispatchDraw(canvas);
                if (insertion < 0) return;
                View row = getChildAt(0);
                float x = row.getLayoutDirection() == LAYOUT_DIRECTION_RTL
                        ? row.getRight() - insertion * size : row.getLeft() + insertion * size;
                int inset = dipToPixels(2);
                x = Math.max(getScrollX() + inset, Math.min(x, getScrollX() + getWidth() - inset));
                canvas.drawLine(x, size / 4f, x, size * 0.75f, marker);
            }
        }

        private final class Row implements View.OnDragListener, Runnable {
            final boolean above;
            final TextView caption = new TextView(getContext());
            final DropTarget scroll = new DropTarget(getContext());
            final LinearLayout icons = new LinearLayout(getContext());
            int step;
            float lastX;

            Row(LinearLayout player, boolean above) {
                this.above = above;
                caption.setTextSize(12);
                caption.setPadding(dipToPixels(8), dipToPixels(4), 0, 0);
                player.addView(caption);
                // YouTube forces the bottom controls to LTR, including in RTL locales.
                if (!above) scroll.setLayoutDirection(LAYOUT_DIRECTION_LTR);
                scroll.setHorizontalScrollBarEnabled(true);
                scroll.setScrollbarFadingEnabled(false);
                scroll.addView(icons);
                player.addView(scroll, -1, size);
                if (!fixed) scroll.setOnDragListener(this);
            }

            void render() {
                icons.removeAllViews();
                var visible = pending.visible(above);
                int orientation = getResources().getConfiguration().orientation;
                int limit = ScrollableOverlayButtonsContainer.limit(above, orientation);
                int capacity = fixed && above ? visible.size()
                        : OverlayButtonsLayout.previewCapacity(getResources(), above, visible);
                String label = str(above ? "revanced_overlay_order_top" : "revanced_overlay_order_bottom");
                boolean overflow = visible.size() > capacity;
                if (overflow) {
                    label += " · " + (limit == 0 ? str("revanced_overlay_buttons_order_hidden")
                            : str("revanced_overlay_buttons_order_overflow", capacity));
                }
                caption.setText(label);
                caption.setTextColor(overflow ? 0xffffca80 : Color.WHITE);
                for (OverlayButton button : visible) {
                    View icon = createIcon(button);
                    icon.setTag(button);
                    icon.setContentDescription(str(button.getLabelKey()));
                    if (!fixed) bind(icon, button);
                    icons.addView(icon, size, size);
                }
            }

            private void bind(View icon, OverlayButton button) {
                icon.setOnClickListener(view -> {
                    pending.move(button, !above, null);
                    Preview.this.render();
                    (above ? bottom : top).reveal(button);
                });
                icon.setOnLongClickListener(view -> view.startDragAndDrop(
                        ClipData.newPlainText("overlay_button", button.getKey()),
                        new View.DragShadowBuilder(view), button, 0));
                icon.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                    @Override
                    public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                        super.onInitializeAccessibilityNodeInfo(host, info);
                        int index = icons.indexOfChild(host);
                        if (index > 0) info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
                        if (index + 1 < icons.getChildCount()) {
                            info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
                        }
                    }

                    @Override
                    public boolean performAccessibilityAction(View host, int action, Bundle args) {
                        int index = icons.indexOfChild(host);
                        if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD && index > 0) {
                            return drop(button, index - 1);
                        }
                        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                                && index + 1 < icons.getChildCount()) {
                            return drop(button, index + 2);
                        }
                        return super.performAccessibilityAction(host, action, args);
                    }
                });
            }

            private void reveal(OverlayButton button) {
                View icon = icons.findViewWithTag(button);
                if (icon != null) icon.post(() -> icon.requestRectangleOnScreen(
                        new android.graphics.Rect(0, 0, size, size), true));
            }

            private boolean drop(OverlayButton button, int index) {
                View source = icons.findViewWithTag(button);
                if (source != null) {
                    int from = icons.indexOfChild(source);
                    if (index == from || index == from + 1) return true;
                }
                View next = icons.getChildAt(index);
                if (pending.move(button, above, next == null ? null : (OverlayButton) next.getTag())) {
                    Preview.this.render();
                    reveal(button);
                }
                return true;
            }

            @Override
            public boolean onDrag(View view, DragEvent event) {
                if (!(event.getLocalState() instanceof OverlayButton button)) return false;
                switch (event.getAction()) {
                    case DragEvent.ACTION_DRAG_ENTERED -> scroll.setBackgroundColor(0x44ffffff);
                    case DragEvent.ACTION_DRAG_LOCATION -> {
                        lastX = event.getX();
                        scroll.mark(indexAt(lastX));
                        int next = OverlayButtonDragMath.edgeScrollStep(lastX, scroll.getWidth(),
                                size / 2, dipToPixels(8));
                        if (next == 0) scroll.removeCallbacks(this);
                        if (step == 0 && next != 0) scroll.postOnAnimation(this);
                        step = next;
                    }
                    case DragEvent.ACTION_DROP -> {
                        stop();
                        return drop(button, indexAt(event.getX()));
                    }
                    case DragEvent.ACTION_DRAG_EXITED, DragEvent.ACTION_DRAG_ENDED -> stop();
                }
                return true;
            }

            private int indexAt(float pointerX) {
                float x = pointerX + scroll.getScrollX() - icons.getLeft();
                if (icons.getLayoutDirection() == LAYOUT_DIRECTION_RTL) x = icons.getWidth() - x;
                return OverlayButtonDragMath.insertionIndex(x, size, icons.getChildCount());
            }

            private void stop() {
                step = 0;
                scroll.mark(-1);
                scroll.removeCallbacks(this);
                scroll.setBackgroundColor(Color.TRANSPARENT);
            }

            @Override
            public void run() {
                if (step != 0 && scroll.canScrollHorizontally(step)) {
                    scroll.scrollBy(step, 0);
                    scroll.mark(indexAt(lastX));
                    scroll.postOnAnimation(this);
                } else {
                    step = 0;
                }
            }
        }

        private View createIcon(OverlayButton button) {
            Drawable drawable = loadIcon(button.getIconName());
            if (drawable == null) {
                TextView text = new TextView(getContext());
                text.setText(button == OverlayButton.VIDEO_QUALITY
                        ? "HD" : str(button.getLabelKey()).substring(0, 1));
                text.setTextColor(Color.WHITE);
                text.setTypeface(Typeface.DEFAULT_BOLD);
                text.setGravity(Gravity.CENTER);
                return text;
            }
            ImageView image = new ImageView(getContext());
            int inset = size / 4;
            image.setPadding(inset, inset, inset, inset);
            image.setImageDrawable(drawable);
            image.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
            return image;
        }

        @Nullable
        private Drawable loadIcon(@Nullable String iconName) {
            if (iconName == null) return null;
            int id = ResourceUtils.getIdentifier(iconName, ResourceType.DRAWABLE, getContext());
            if (id == 0) return null;
            try {
                Drawable drawable = getContext().getDrawable(id);
                return drawable == null ? null : drawable.mutate();
            } catch (Exception ex) {
                Logger.printDebug(() -> "Could not load overlay button icon: " + iconName, ex);
                return null;
            }
        }
    }
}
