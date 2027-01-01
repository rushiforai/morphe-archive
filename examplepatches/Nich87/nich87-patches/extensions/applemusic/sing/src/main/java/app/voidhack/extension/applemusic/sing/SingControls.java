package app.voidhack.extension.applemusic.sing;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import app.voidhack.extension.applemusic.sing.SingPanelState.Panel;

import java.util.concurrent.ConcurrentHashMap;

public final class SingControls {
    private static final String BUTTON_TAG = "app.voidhack.sing.controls";
    private static final int PLAYER_PLATTER = 0x2effffff;
    private static final int PLAYER_FOREGROUND = 0xf0ffffff;
    private static final int SHEET_SURFACE = 0xf0262528;
    private static int lastActiveMix = -100;
    private static final ConcurrentHashMap<String, Integer> RESOURCE_IDS = new ConcurrentHashMap<>();
    private static final SingPanelState<Control> PANEL_STATE = new SingPanelState<>();
    private static boolean preparationFailed;

    private SingControls() {}

    public interface PlayerControls {
        void voidhackShowControls();
        void voidhackResumeControlsFade();
    }

    public static void attach(View root) {
        attach(root, null);
    }

    public static void attach(View root, PlayerControls playerControls) {
        if (!(root instanceof ViewGroup container)) return;
        Context context = root.getContext();
        if (root.findViewWithTag(BUTTON_TAG) != null) return;
        int icon = resource(context, "drawable", "ic_nowplaying_vocal");
        View controls = root.findViewById(resource(context, "id", "controls"));
        if (controls == null) controls = root.findViewById(resource(context, "id", "player_controls"));
        if (icon == 0 || controls == null || controls.getVisibility() == View.GONE) return;

        int slotId = resource(context, "id", "voidhack_sing_slot");
        View existing = slotId != 0 ? root.findViewById(slotId) : null;
        FrameLayout slot;
        boolean addToContainer;
        if (existing instanceof FrameLayout existingSlot) {
            slot = existingSlot;
            addToContainer = false;
        } else {
            int layout = resource(context, "layout", "voidhack_sing_slot");
            if (layout == 0) return;
            slot = (FrameLayout) LayoutInflater.from(context).inflate(layout, container, false);
            addToContainer = true;
        }
        View nativeVocal = root.findViewById(resource(context, "id", "vocal_ctrl"));
        View loading = root.findViewById(resource(context, "id", "loading_progress"));
        Control control = new Control(slot, controls, nativeVocal, loading, icon, playerControls);
        slot.setTag(control);
        if (addToContainer) {
            container.addView(slot);
        } else if (slot.isAttachedToWindow()) {
            control.onViewAttachedToWindow(slot);
        }
    }

    public static boolean isMixerOpen(View root) {
        if (root == null) return false;
        View button = root.findViewWithTag(BUTTON_TAG);
        return button != null && button.getParent() instanceof View slot
                && slot.getTag() instanceof Control control
                && (SingPlayback.isPreparing() || control.keepsControlsVisible());
    }

    private static final class Control implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener {
        private final FrameLayout slot;
        private final View controls;
        private final View nativeVocal;
        private final View loading;
        private final PlayerControls playerControls;
        private final Context context;
        private final SingSliderLayout layout;
        private final SingMixSlider button;
        private final int platter;
        private final int foreground;
        private final Runnable refreshPanel = this::refreshPanel;
        private boolean observingPreparation;
        private PopupWindow popup;
        private Panel panel;
        private boolean buttonSynced;
        private int lastMix;

        Control(FrameLayout slot, View controls, View nativeVocal, View loading, int icon,
                PlayerControls playerControls) {
            this.slot = slot;
            this.controls = controls;
            this.nativeVocal = nativeVocal;
            this.loading = loading;
            this.playerControls = playerControls;
            context = slot.getContext();
            platter = color(context, "player_vibrant_tertiary", PLAYER_PLATTER);
            foreground = color(context, "player_vibrant_primary", PLAYER_FOREGROUND);

            ViewGroup.LayoutParams bounds = slot.getLayoutParams();
            ViewGroup.MarginLayoutParams margins = bounds instanceof ViewGroup.MarginLayoutParams ml ? ml : null;
            layout = SingSliderLayout.fromSlot(bounds.width, bounds.height,
                    slot.getPaddingStart(), slot.getPaddingTop(), slot.getPaddingEnd(), slot.getPaddingBottom(),
                    margins == null ? 0 : margins.getMarginEnd(), margins == null ? 0 : margins.bottomMargin,
                    slot.getResources().getDisplayMetrics().density,
                    slot.getResources().getConfiguration().smallestScreenWidthDp >= 600);
            button = new SingMixSlider(context, icon, platter, foreground, layout);
            button.setTag(BUTTON_TAG);
            button.setContentDescription(text(context, "title"));
            button.setOnClickListener(view -> {
                Panel mode = currentPanel();
                mode = PANEL_STATE.onTap(this, mode, mode == Panel.SETUP && SingPlayback.hasInstalledModel(context));
                switch (mode) {
                    case MIX -> setMix(SingPlayback.mix() == 0 ? lastActiveMix : 0);
                    case PREPARING -> prepareModel();
                    default -> openPanel(mode);
                }
            });
            button.setOnMixChanged(this::setMix);
            button.setOnTrackingChanged(tracking -> {
                if (playerControls == null) return;
                if (tracking) playerControls.voidhackShowControls();
                else if (!keepsControlsVisible()) playerControls.voidhackResumeControlsFade();
            });

            // Keep the track's bottom end fixed while the child grows. Empty space in
            // this non-clickable slot passes touches through to the player underneath.
            slot.setPadding(0, 0, 0, 0);
            if (margins != null) {
                if (margins.getMarginEnd() != layout.adjustedMarginEnd) margins.setMarginEnd(layout.adjustedMarginEnd);
                margins.bottomMargin = layout.adjustedMarginBottom;
            }
            bounds.width = layout.slotWidth;
            bounds.height = layout.slotHeight;
            slot.setLayoutParams(bounds);
            slot.addView(button, new FrameLayout.LayoutParams(layout.restingViewWidth, layout.restingViewHeight,
                    Gravity.BOTTOM | Gravity.END));
            slot.addOnAttachStateChangeListener(this);
            syncButton();
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            slot.getViewTreeObserver().addOnPreDrawListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            PANEL_STATE.cancelActivation(this);
            slot.getViewTreeObserver().removeOnPreDrawListener(this);
            closePanel(false);
        }

        private boolean isControlVisible() {
            return isControlVisible(nativeVocal == null ? controls.getAlpha() : nativeVocal.getAlpha());
        }

        private boolean isControlVisible(float alpha) {
            return controls.isShown() && controls.getAlpha() > 0.01f && alpha > 0.01f
                    && (nativeVocal == null || nativeVocal.getVisibility() != View.VISIBLE)
                    && (loading == null || loading.getVisibility() != View.VISIBLE);
        }

        @Override
        public boolean onPreDraw() {
            float alpha = nativeVocal == null ? controls.getAlpha() : nativeVocal.getAlpha();
            boolean visible = isControlVisible(alpha);
            int visibility = visible ? View.VISIBLE : View.INVISIBLE;
            if (slot.getVisibility() != visibility) slot.setVisibility(visibility);
            if (slot.getAlpha() != alpha) slot.setAlpha(alpha);
            if (!visible) {
                PANEL_STATE.cancelActivation(this);
                if (popup != null) closePanel();
            }
            syncButton();
            return true;
        }

        private void syncButton() {
            int mix = SingPlayback.mix();
            boolean available = SingPlayback.isReady() && SingPlayback.streamSupported();
            button.sync(available, mix);
            if (!buttonSynced || mix != lastMix) {
                button.setStateDescription(mixLabel(mix));
                lastMix = mix;
                buttonSynced = true;
            }
        }

        private void setMix(int mix) {
            SingPlayback.setMix(mix);
            if (mix != 0) lastActiveMix = mix;
            syncButton();
        }

        private Panel currentPanel() {
            return SingPanelState.current(SingPlayback.isReady(), SingPlayback.streamSupported(),
                    SingPlayback.isPreparing(), preparationFailed);
        }

        private void refreshPanel() {
            Panel next = currentPanel();
            boolean visible = slot.isAttachedToWindow() && isControlVisible();
            if (!visible) PANEL_STATE.cancelActivation(this);
            boolean activate = visible && PANEL_STATE.consumeActivation(this, next);
            if (next == Panel.MIX) {
                closePanel();
                if (activate && SingPlayback.mix() == 0) setMix(lastActiveMix);
            } else if (popup != null) {
                if (!visible) closePanel();
                else if (next != panel) openPanel(next);
                else slot.postDelayed(refreshPanel, 400);
            }
        }

        private boolean keepsControlsVisible() {
            return button.isTracking() || (panel == Panel.PREPARING && popup != null && popup.isShowing());
        }

        private void openPanel(Panel mode) {
            closePanel(false);
            if (!slot.isAttachedToWindow() || slot.getVisibility() != View.VISIBLE) return;
            View root = slot.getRootView();
            int gap = dp(context, 8);
            int[] location = new int[2];
            button.getLocationInWindow(location);
            int maxHeight = Math.max(dp(context, 72), location[1] + layout.topInset - gap);
            View content = statusContent(mode);
            content.measure(View.MeasureSpec.makeMeasureSpec(root.getWidth(), View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST));
            int width = content.getMeasuredWidth();
            int height = content.getMeasuredHeight();
            if (width == 0 || height == 0) return;

            PopupWindow window = new PopupWindow(content, width, height, true);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setOutsideTouchable(true);
            window.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);
            window.setAnimationStyle(0);
            window.setOnDismissListener(() -> {
                if (popup == window) {
                    if (mode == Panel.PREPARING) PANEL_STATE.cancelActivation(this);
                    releasePanel(true);
                }
            });
            panel = mode;
            popup = window;
            boolean rtl = button.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int offset = -height - button.getHeight() + layout.topInset - gap;
            window.showAsDropDown(button, rtl ? layout.endInset : -layout.endInset, offset, Gravity.END);
            if ((mode == Panel.PREPARING) && playerControls != null) {
                playerControls.voidhackShowControls();
            }
            syncButton();

            content.setPivotX(rtl ? layout.restingSize / 2f : width - layout.restingSize / 2f);
            content.setPivotY(height);
            content.setScaleY(0.91f);
            content.setAlpha(0f);
            content.animate().alpha(1f).scaleY(1f).setDuration(160)
                    .setInterpolator(new DecelerateInterpolator()).start();
            slot.postDelayed(refreshPanel, 400);
        }

        private void closePanel() {
            closePanel(true);
        }

        private void closePanel(boolean resumeFade) {
            PopupWindow open = popup;
            if (open == null) return;
            releasePanel(resumeFade);
            open.dismiss();
        }

        private void releasePanel(boolean resumeFade) {
            boolean heldFade = panel == Panel.PREPARING;
            popup = null;
            panel = null;
            slot.removeCallbacks(refreshPanel);
            if (heldFade && resumeFade && playerControls != null && !SingPlayback.isPreparing()) {
                playerControls.voidhackResumeControlsFade();
            }
            syncButton();
        }

        private View statusContent(Panel mode) {
            int inset = dp(context, 16);
            int width = Math.min(dp(context, 248), Math.max(dp(context, 148),
                    slot.getRootView().getWidth() - dp(context, 56)));
            LinearLayout body = new LinearLayout(context);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(inset, inset, inset, inset);
            body.setMinimumWidth(width);
            body.setBackground(rounded(SHEET_SURFACE, dp(context, 20)));

            TextView title = label(text(context, "title"), 16, foreground);
            title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
            body.addView(title);

            String message = switch (mode) {
                case PREPARING -> "preparing";
                case ERROR -> "failed";
                case FORMAT -> "format";
                default -> "setup";
            };
            TextView details = label(text(context, message), 14, 0xc9ffffff);
            details.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            LinearLayout.LayoutParams detailPlacement = new LinearLayout.LayoutParams(width - inset * 2, -2);
            detailPlacement.topMargin = dp(context, 6);
            body.addView(details, detailPlacement);

            if (mode == Panel.PREPARING) {
                ProgressBar progress = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
                progress.setIndeterminate(true);
                progress.setIndeterminateTintList(ColorStateList.valueOf(foreground));
                LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-1, dp(context, 14));
                placement.topMargin = dp(context, 8);
                body.addView(progress, placement);
            } else if (mode != Panel.FORMAT) {
                TextView prepare = action(text(context, "download"), 15);
                prepare.setBackground(ripple(platter, dp(context, 12)));
                LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-1, -2);
                placement.topMargin = dp(context, 12);
                body.addView(prepare, placement);
                prepare.setOnClickListener(view -> prepareModel());
            }

            ScrollView scroll = new ScrollView(context);
            scroll.setFillViewport(true);
            scroll.setVerticalScrollBarEnabled(false);
            scroll.addView(body, new ScrollView.LayoutParams(width, -2));
            return scroll;
        }

        private void prepareModel() {
            if (panel != Panel.PREPARING || popup == null || !popup.isShowing()) {
                if (playerControls != null) playerControls.voidhackShowControls();
                openPanel(Panel.PREPARING);
            }
            if (observingPreparation) return;
            observingPreparation = true;
            preparationFailed = false;
            SingPlayback.prepare(context, error -> {
                observingPreparation = false;
                preparationFailed = error != null;
                if (preparationFailed) PANEL_STATE.cancelActivation(this);
                slot.removeCallbacks(refreshPanel);
                refreshPanel();
                if (slot.isAttachedToWindow() && playerControls != null && !keepsControlsVisible()) {
                    playerControls.voidhackResumeControlsFade();
                }
            });
        }

        private TextView action(String title, int size) {
            TextView action = label(title, size, foreground);
            action.setGravity(Gravity.CENTER);
            action.setMinHeight(dp(context, 48));
            action.setTypeface(action.getTypeface(), android.graphics.Typeface.BOLD);
            action.setFocusable(true);
            action.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host,
                        android.view.accessibility.AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(android.widget.Button.class.getName());
                }
            });
            return action;
        }

        private TextView label(String title, int size, int color) {
            TextView view = new TextView(context);
            view.setText(title);
            view.setTextSize(size);
            view.setTextColor(color);
            return view;
        }

        private String mixLabel(int mix) {
            if (mix == 0) return text(context, "original");
            return text(context, mix < 0 ? "reduce_vocals" : "reduce_backing", Math.abs(mix));
        }
    }

    private static RippleDrawable ripple(int color, int radius) {
        return new RippleDrawable(ColorStateList.valueOf(0x24ffffff), rounded(color, radius), null);
    }

    private static GradientDrawable rounded(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius);
        return background;
    }

    private static int dp(Context context, int size) {
        return Math.round(size * context.getResources().getDisplayMetrics().density);
    }

    private static int resource(Context context, String type, String name) {
        String key = type + "/" + name;
        Integer cached = RESOURCE_IDS.get(key);
        if (cached != null) return cached;
        int id = context.getResources().getIdentifier(name, type, context.getPackageName());
        if (id != 0) RESOURCE_IDS.put(key, id);
        return id;
    }

    private static int color(Context context, String name, int fallback) {
        int id = resource(context, "color", name);
        return id != 0 ? context.getColor(id) : fallback;
    }

    private static String text(Context context, String name, Object... args) {
        return context.getString(resource(context, "string", "voidhack_sing_" + name), args);
    }
}
