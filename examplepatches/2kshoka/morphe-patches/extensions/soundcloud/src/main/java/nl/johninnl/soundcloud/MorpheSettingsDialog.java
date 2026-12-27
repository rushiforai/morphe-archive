package nl.johninnl.soundcloud;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Edge-to-edge theme-synced Patch settings sheet with swipe-to-dismiss header,
 * zero-jump centered dialogs, glass/standard sliders, smooth preset animations,
 * and live Visualizer / Liquid Glass editors.
 */
@SuppressWarnings("unused")
final class MorpheSettingsDialog {

    private static final int PAGE_MAIN = 0;
    private static final int PAGE_VISUALIZER = 1;
    private static final int PAGE_LIQUID_GLASS = 2;
    private static final int SLIDER_RESOLUTION = 1000;
    private static final int BACKDROP_MAX_ALPHA = 0x99;

    final Activity activity;
    final boolean dark;
    private final float density;
    final int accent;
    final int bgColor;
    final int cardColor;
    private final int cardStroke;
    final int ink;
    final int subInk;
    private final int dividerColor;

    private final Dialog dialog;
    private final FrameLayout backdrop;
    private final ColorDrawable backdropBg;
    private final LinearLayout sheet;
    private int sheetHeight;
    int bottomInsetPx;
    private final TextView titleView;
    private final TextView navBtn;
    private final FrameLayout bodyContainer;

    private int currentPage = PAGE_MAIN;
    private boolean dismissing;

    // Control bindings for smooth preset gliding
    private final HashMap<String, SliderBinding> sliderBindings = new HashMap<>();
    private final HashMap<String, SwitchBinding> switchBindings = new HashMap<>();
    private final HashMap<String, SelectorBinding> selectorBindings = new HashMap<>();

    // Visualizer editor state
    private ScrollView vizScroll;
    private LinearLayout vizList;
    private PreviewStageView previewView;
    private int previewMode;
    private float previewAngle = 45f;
    private float previewVolume = 0.6f;

    private LiquidGlassSettingsPage.PreviewHandle lgPreview;

    private final MorphePrefs.Listener prefListener = key -> {
        if (key == null) return;
        if (previewView != null && key.startsWith(VisualizerConfig.KEY_PREFIX)) {
            previewView.onConfigChanged();
        }
        if (lgPreview != null && key.startsWith(LiquidGlassConfig.KEY_PREFIX)) {
            lgPreview.onConfigChanged();
        }
    };

    static final class PresetEntry {
        final String name;
        final JSONObject data;
        final String builtinId; // non-null for built-in presets
        final String userKey;   // non-null for user presets

        PresetEntry(String name, JSONObject data, String builtinId, String userKey) {
            this.name = name;
            this.data = data;
            this.builtinId = builtinId;
            this.userKey = userKey;
        }
    }

    interface PresetCallbacks {
        void onApply(PresetEntry entry);
        void onCopy(PresetEntry entry);
        void onDelete(PresetEntry entry);
    }

    private static final class SliderBinding {
        final SeekBar bar;
        final TextView valTv;
        final float min;
        final float max;
        final float step;
        final float hardMin;
        final float hardMax;
        final String fmt;
        final float[] liveVal;
        final ObjectAnimator[] anim;

        SliderBinding(SeekBar bar, TextView valTv, float min, float max, float step,
                      float hardMin, float hardMax, String fmt, float[] liveVal, ObjectAnimator[] anim) {
            this.bar = bar;
            this.valTv = valTv;
            this.min = min;
            this.max = max;
            this.step = step;
            this.hardMin = hardMin;
            this.hardMax = hardMax;
            this.fmt = fmt;
            this.liveVal = liveVal;
            this.anim = anim;
        }

        void animateTo(float target) {
            float clamped = Math.max(hardMin, Math.min(hardMax, target));
            liveVal[0] = clamped;
            valTv.setText(String.format(Locale.ROOT, fmt, clamped));
            int targetProg = valueToProgress(clamped, min, max);
            if (anim[0] != null) anim[0].cancel();
            anim[0] = ObjectAnimator.ofInt(bar, "progress", bar.getProgress(), targetProg);
            anim[0].setDuration(260L);
            anim[0].setInterpolator(new DecelerateInterpolator(2.2f));
            anim[0].start();
        }
    }

    private static final class SwitchBinding {
        final Switch sw;
        final boolean[] suppress;

        SwitchBinding(Switch sw, boolean[] suppress) {
            this.sw = sw;
            this.suppress = suppress;
        }

        void setSilent(boolean checked) {
            if (sw.isChecked() == checked) return;
            suppress[0] = true;
            sw.setChecked(checked);
            suppress[0] = false;
        }
    }

    private static final class SelectorBinding {
        final int[] curSel;
        final String[] options;
        final TextView subTv;

        SelectorBinding(int[] curSel, String[] options, TextView subTv) {
            this.curSel = curSel;
            this.options = options;
            this.subTv = subTv;
        }

        void setSilent(int idx) {
            int safe = Math.max(0, Math.min(options.length - 1, idx));
            curSel[0] = safe;
            if (subTv != null) {
                subTv.setText(options[safe]);
                subTv.setVisibility(View.VISIBLE);
            }
        }
    }

    private MorpheSettingsDialog(Activity activity) {
        this.activity = activity;
        MorphePrefs.init(activity);
        this.dark = MorpheSettingsMenu.isDarkTheme(activity);
        this.density = activity.getResources().getDisplayMetrics().density;

        this.accent = MorpheSettingsMenu.resolveAccentColor(activity);
        this.bgColor = MorpheSettingsMenu.resolveSurfaceBg(activity, dark);
        this.cardColor = MorpheSettingsMenu.resolveCardBg(bgColor, dark);
        this.cardStroke = dark ? 0x1EFFFFFF : 0x14000000;
        this.ink = dark ? Color.WHITE : 0xFF141416;
        this.subInk = dark ? 0xFF9E9EA8 : 0xFF63636B;
        this.dividerColor = dark ? 0x16FFFFFF : 0x12000000;

        this.dialog = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.dialog.setCanceledOnTouchOutside(true);

        this.backdrop = new FrameLayout(activity);
        this.backdropBg = new ColorDrawable(Color.argb(0, 0, 0, 0));
        backdrop.setBackground(backdropBg);
        backdrop.setOnClickListener(v -> dismissAnimated());

        this.sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(bgColor);
        float r = dp(24);
        sheetBg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        sheet.setBackground(sheetBg);

        int screenH = activity.getResources().getDisplayMetrics().heightPixels;
        // ~1 header taller than before (95.5% capped beneath status bar once insets arrive)
        this.sheetHeight = Math.round(screenH * 0.955f);

        SwipeDismissHeader topBar = new SwipeDismissHeader(activity);
        topBar.setOrientation(LinearLayout.VERTICAL);
        topBar.setPadding(0, dp(10), 0, 0);

        View handle = new View(activity);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(dark ? 0x55FFFFFF : 0x33000000);
        handleBg.setCornerRadius(dp(2.5f));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(42), dp(5));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = dp(8);
        topBar.addView(handle, handleLp);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12), dp(2), dp(12), dp(10));

        this.navBtn = new TextView(activity);
        navBtn.setGravity(Gravity.CENTER);
        navBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        navBtn.setTextColor(ink);
        navBtn.setBackground(ripple());
        navBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            if (currentPage == PAGE_MAIN) dismissAnimated();
            else showPage(PAGE_MAIN, true);
        });
        header.addView(navBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));

        this.titleView = new TextView(activity);
        titleView.setTextColor(ink);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setPadding(dp(8), 0, dp(8), 0);
        header.addView(titleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        topBar.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sheet.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        this.bodyContainer = new FrameLayout(activity);
        sheet.addView(bodyContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, sheetHeight, Gravity.BOTTOM);
        backdrop.addView(sheet, sheetLp);

        // Edge-to-edge Window insets (no left/right/bottom gap!)
        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset = insets.getInsets(WindowInsets.Type.statusBars()).top;
            bottomInsetPx = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            int totalH = activity.getWindowManager().getCurrentWindowMetrics().getBounds().height();
            int desiredH = Math.max(dp(320), totalH - topInset - dp(6));
            if (sheetLp.height != desiredH || sheetLp.width != ViewGroup.LayoutParams.MATCH_PARENT) {
                sheetHeight = desiredH;
                sheetLp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                sheetLp.height = desiredH;
                sheetLp.setMargins(0, 0, 0, 0);
                sheet.setLayoutParams(sheetLp);
            }
            if (vizList != null) {
                vizList.setPadding(dp(14), 0, dp(14), dp(32) + bottomInsetPx);
            }
            return WindowInsets.CONSUMED;
        });

        dialog.setContentView(backdrop);
        applyEdgeToEdgeWindow(dialog.getWindow());

        dialog.setOnKeyListener((d, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                if (currentPage != PAGE_MAIN) {
                    showPage(PAGE_MAIN, true);
                } else {
                    dismissAnimated();
                }
                return true;
            }
            return false;
        });

        dialog.setOnDismissListener(d -> {
            MorphePrefs.removeListener(prefListener);
            stopAllPreviews();
        });

        MorphePrefs.addListener(prefListener);
        showPage(PAGE_MAIN, false);
    }

    private void applyEdgeToEdgeWindow(Window w) {
        if (w == null) return;
        Rect bounds = activity.getWindowManager().getCurrentWindowMetrics().getBounds();
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND
                | WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        w.setDecorFitsSystemWindows(false);
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.setNavigationBarContrastEnforced(false);
        w.setStatusBarContrastEnforced(false);
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        w.setLayout(bounds.width(), bounds.height());

        WindowManager.LayoutParams wlp = w.getAttributes();
        wlp.x = 0;
        wlp.y = 0;
        wlp.width = bounds.width();
        wlp.height = bounds.height();
        wlp.gravity = Gravity.TOP | Gravity.START;
        wlp.horizontalMargin = 0f;
        wlp.verticalMargin = 0f;
        wlp.setFitInsetsTypes(0);
        wlp.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        w.setAttributes(wlp);

        View decor = w.getDecorView();
        decor.setPadding(0, 0, 0, 0);
        View cur = backdrop;
        for (int i = 0; i < 6 && cur != null; i++) {
            cur.setPadding(0, 0, 0, 0);
            ViewGroup.LayoutParams lp = cur.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) lp).setMargins(0, 0, 0, 0);
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                cur.setLayoutParams(lp);
            }
            if (cur == decor) break;
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
    }

    static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        MorpheSettingsDialog instance = new MorpheSettingsDialog(activity);
        instance.sheet.setTranslationY(instance.sheetHeight);
        instance.backdropBg.setAlpha(0);
        instance.dialog.show();
        instance.applyEdgeToEdgeWindow(instance.dialog.getWindow());
        instance.sheet.post(() -> {
            instance.sheet.animate()
                    .translationY(0f)
                    .setDuration(290L)
                    .setInterpolator(new DecelerateInterpolator(2.4f))
                    .start();
            ObjectAnimator.ofInt(instance.backdropBg, "alpha", 0, BACKDROP_MAX_ALPHA)
                    .setDuration(240L)
                    .start();
        });
    }

    void clearBindings() {
        sliderBindings.clear();
        switchBindings.clear();
        selectorBindings.clear();
    }

    void animateSliderTo(String key, float value) {
        SliderBinding b = sliderBindings.get(key);
        if (b != null) b.animateTo(value);
    }

    void setSwitchSilent(String key, boolean checked) {
        SwitchBinding b = switchBindings.get(key);
        if (b != null) b.setSilent(checked);
    }

    private void setSelectorSilent(String key, int idx) {
        SelectorBinding b = selectorBindings.get(key);
        if (b != null) b.setSilent(idx);
    }

    private void stopAllPreviews() {
        if (previewView != null) {
            previewView.stopLoop();
            previewView = null;
        }
        if (lgPreview != null) {
            lgPreview.stop();
            lgPreview = null;
        }
    }

    private void dismissAnimated() {
        if (dismissing) return;
        dismissing = true;
        stopAllPreviews();
        int curAlpha = backdropBg.getAlpha();
        sheet.animate()
                .translationY(sheetHeight)
                .setDuration(230L)
                .setInterpolator(new DecelerateInterpolator(1.8f))
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (dialog.isShowing()) {
                            try {
                                dialog.dismiss();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                })
                .start();
        ObjectAnimator.ofInt(backdropBg, "alpha", curAlpha, 0)
                .setDuration(200L)
                .start();
    }

    private void showPage(int page, boolean animate) {
        int prevPage = currentPage;
        currentPage = page;
        stopAllPreviews();
        clearBindings();

        View newContent;
        if (page == PAGE_MAIN) {
            titleView.setText(s("morphe_settings_title", "Patch settings"));
            navBtn.setText("\u2715");
            newContent = buildMainPage();
        } else if (page == PAGE_LIQUID_GLASS) {
            titleView.setText(s("morphe_lg_title", "Liquid Glass"));
            navBtn.setText("\u2190");
            LiquidGlassSettingsPage.PreviewHandle[] holder = new LiquidGlassSettingsPage.PreviewHandle[1];
            newContent = LiquidGlassSettingsPage.build(this, holder);
            lgPreview = holder[0];
        } else {
            titleView.setText(s("morphe_viz_title", "Audio Visualizer"));
            navBtn.setText("\u2190");
            newContent = buildVisualizerPage();
        }

        if (!animate || bodyContainer.getChildCount() == 0) {
            bodyContainer.removeAllViews();
            bodyContainer.addView(newContent, matchParent());
            return;
        }

        final View oldView = bodyContainer.getChildAt(0);
        boolean forward = (page > prevPage);
        float shift = dp(36) * (forward ? 1f : -1f);

        newContent.setAlpha(0f);
        newContent.setTranslationX(shift);
        bodyContainer.addView(newContent, matchParent());

        oldView.animate()
                .alpha(0f)
                .translationX(-shift * 0.6f)
                .setDuration(170L)
                .setInterpolator(new DecelerateInterpolator(1.8f))
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        bodyContainer.removeView(oldView);
                    }
                })
                .start();

        newContent.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(230L)
                .setInterpolator(new DecelerateInterpolator(2.2f))
                .start();
    }

    // ── Swipe-to-dismiss Header Container ───────────────────────────────────

    private final class SwipeDismissHeader extends LinearLayout {
        private final int touchSlop;
        private VelocityTracker vt;
        private float downY;
        private boolean dragging;

        SwipeDismissHeader(Context context) {
            super(context);
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            if (dismissing) return true;
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downY = ev.getRawY();
                dragging = false;
                resetVt();
                vt = VelocityTracker.obtain();
                vt.addMovement(ev);
                return false;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                if (vt != null) vt.addMovement(ev);
                float dy = ev.getRawY() - downY;
                if (dy > touchSlop) {
                    dragging = true;
                    return true;
                }
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                resetVt();
            }
            return false;
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (dismissing) return true;
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downY = ev.getRawY();
                dragging = true;
                resetVt();
                vt = VelocityTracker.obtain();
                vt.addMovement(ev);
                return true;
            }
            if (vt != null) vt.addMovement(ev);
            if (action == MotionEvent.ACTION_MOVE && dragging) {
                float dy = Math.max(0f, ev.getRawY() - downY);
                sheet.setTranslationY(dy);
                float frac = Math.min(1f, dy / Math.max(1f, sheetHeight));
                backdropBg.setAlpha(Math.round(BACKDROP_MAX_ALPHA * (1f - frac)));
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                dragging = false;
                float dy = Math.max(0f, ev.getRawY() - downY);
                float vy = 0f;
                if (vt != null) {
                    vt.computeCurrentVelocity(1000);
                    vy = vt.getYVelocity();
                    resetVt();
                }
                if (dy > sheetHeight * 0.20f || vy > 900f * density) {
                    dismissAnimated();
                } else {
                    sheet.animate()
                            .translationY(0f)
                            .setDuration(230L)
                            .setInterpolator(new DecelerateInterpolator(2.2f))
                            .setListener(null)
                            .start();
                    ObjectAnimator.ofInt(backdropBg, "alpha", backdropBg.getAlpha(), BACKDROP_MAX_ALPHA)
                            .setDuration(200L)
                            .start();
                }
                return true;
            }
            return super.onTouchEvent(ev);
        }

        private void resetVt() {
            if (vt != null) {
                vt.recycle();
                vt = null;
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            resetVt();
            super.onDetachedFromWindow();
        }
    }

    // ── Main Menu Page (no status dot, vivid icons!) ────────────────────────

    private View buildMainPage() {
        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(4), dp(14), dp(28) + bottomInsetPx);

        LinearLayout patchesCard = makeCard();
        boolean showViz = MorpheSettingsRegistry.isVisualizerEnabled();
        boolean showLg = MorpheSettingsRegistry.isLiquidGlassEnabled();

        if (showViz) {
            addPatchEntryRow(
                    patchesCard,
                    new VisualizerBadgeView(activity, accent),
                    s("morphe_viz_title", "Audio Visualizer"),
                    s("morphe_viz_subtitle", "Shapes, colors, bloom, beat pulse & DSP"),
                    () -> showPage(PAGE_VISUALIZER, true),
                    showLg);
        }

        if (showLg) {
            addPatchEntryRow(
                    patchesCard,
                    new GlassBadgeView(activity, accent),
                    s("morphe_lg_title", "Liquid Glass"),
                    s("morphe_lg_subtitle", "Blur, refraction, dispersion & mini-player"),
                    () -> showPage(PAGE_LIQUID_GLASS, true),
                    false);
        }

        if (!showViz && !showLg) {
            addInfoRow(patchesCard,
                    s("morphe_settings_empty", "No configurable patches enabled in this build."));
        }
        content.addView(patchesCard);
        staggerAppear(patchesCard, 0);

        scroll.addView(content);
        return scroll;
    }

    private void addPatchEntryRow(LinearLayout card, View iconBadge, String title, String sub,
                                  Runnable onClick, boolean dividerAfter) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(13), dp(14), dp(13));
        row.setBackground(ripple());
        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            v.animate().scaleX(0.985f).scaleY(0.985f).setDuration(70L).withEndAction(() ->
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120L).start()).start();
            onClick.run();
        });

        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        iconLp.rightMargin = dp(13);
        row.addView(iconBadge, iconLp);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(activity);
        t.setText(title);
        t.setTextColor(ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t);
        if (sub != null && !sub.isEmpty()) {
            TextView st = new TextView(activity);
            st.setText(sub);
            st.setTextColor(subInk);
            st.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            st.setMaxLines(2);
            st.setEllipsize(TextUtils.TruncateAt.END);
            st.setPadding(0, dp(2), 0, 0);
            texts.addView(st);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arrow = new TextView(activity);
        arrow.setText("\u203A");
        arrow.setTextColor(subInk);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        arrow.setPadding(dp(8), 0, 0, 0);
        row.addView(arrow);

        card.addView(row);
        if (dividerAfter) addDivider(card);
    }

    private static final class VisualizerBadgeView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int accentColor;
        private final RectF bgRect = new RectF();
        private final float[] heights = {0.38f, 0.78f, 0.56f, 0.96f, 0.44f};

        VisualizerBadgeView(Context ctx, int accentColor) {
            super(ctx);
            this.accentColor = accentColor;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;

            bgRect.set(0f, 0f, w, h);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(WidgetPaletteExtractor.withAlpha(accentColor, 0x26));
            canvas.drawRoundRect(bgRect, w * 0.28f, h * 0.28f, paint);

            paint.setColor(accentColor);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(w * 0.08f);

            float padX = w * 0.22f;
            float spanX = w - padX * 2f;
            float step = spanX / (heights.length - 1);
            float maxBarH = h * 0.54f;
            float cy = h * 0.5f;

            for (int i = 0; i < heights.length; i++) {
                float x = padX + i * step;
                float half = (maxBarH * heights[i]) * 0.5f;
                canvas.drawLine(x, cy - half, x, cy + half, paint);
            }
        }
    }

    /** Crisp bright Liquid Glass droplet/prism badge matching VisualizerBadgeView's punch. */
    private static final class GlassBadgeView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint cutPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path dropPath = new Path();
        private final Path gleamLine = new Path();
        private final Path gleamCut = new Path();
        private final Path sparkle = new Path();
        private final RectF bgRect = new RectF();
        private final int accentColor;

        GlassBadgeView(Context ctx, int accentColor) {
            super(ctx);
            this.accentColor = accentColor;
            cutPaint.setStyle(Paint.Style.STROKE);
            cutPaint.setStrokeCap(Paint.Cap.ROUND);
            cutPaint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;

            float s = Math.min(w, h) / 100f;
            float ox = (w - 100f * s) * 0.5f;
            float oy = (h - 100f * s) * 0.5f;

            // Exact same container as VisualizerBadgeView
            bgRect.set(0f, 0f, w, h);
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(WidgetPaletteExtractor.withAlpha(accentColor, 0x26));
            canvas.drawRoundRect(bgRect, w * 0.28f, h * 0.28f, paint);

            // Clean plump droplet (matching visual weight of the 5 waveform bars)
            dropPath.reset();
            dropPath.moveTo(ox + 46f * s, oy + 21f * s);
            dropPath.cubicTo(ox + 50f * s, oy + 31f * s, ox + 67f * s, oy + 43f * s, ox + 67f * s, oy + 56f * s);
            dropPath.cubicTo(ox + 67f * s, oy + 68f * s, ox + 57.5f * s, oy + 77f * s, ox + 46f * s, oy + 77f * s);
            dropPath.cubicTo(ox + 34.5f * s, oy + 77f * s, ox + 25f * s, oy + 68f * s, ox + 25f * s, oy + 56f * s);
            dropPath.cubicTo(ox + 25f * s, oy + 43f * s, ox + 42f * s, oy + 31f * s, ox + 46f * s, oy + 21f * s);
            dropPath.close();

            // Carve a true transparent curved glass highlight inside the droplet
            gleamLine.reset();
            gleamLine.moveTo(ox + 33f * s, oy + 56f * s);
            gleamLine.cubicTo(ox + 33f * s, oy + 62.5f * s, ox + 37.5f * s, oy + 67.5f * s, ox + 44f * s, oy + 68.5f * s);
            cutPaint.setStrokeWidth(4.8f * s);
            gleamCut.reset();
            cutPaint.getFillPath(gleamLine, gleamCut);
            dropPath.op(gleamCut, Path.Op.DIFFERENCE);

            paint.setColor(accentColor);
            canvas.drawPath(dropPath, paint);

            // Small separated 4-point glass glint in top-right (monochrome accent)
            float sx = ox + 74f * s;
            float sy = oy + 29f * s;
            float sr = 10f * s;
            float si = sr * 0.30f;
            sparkle.reset();
            sparkle.moveTo(sx, sy - sr);
            sparkle.quadTo(sx + si, sy - si, sx + sr, sy);
            sparkle.quadTo(sx + si, sy + si, sx, sy + sr);
            sparkle.quadTo(sx - si, sy + si, sx - sr, sy);
            sparkle.quadTo(sx - si, sy - si, sx, sy - sr);
            sparkle.close();
            canvas.drawPath(sparkle, paint);
        }
    }

    // ── Visualizer Settings Page ────────────────────────────────────────────

    private View buildVisualizerPage() {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout previewCard = makeCard();
        LinearLayout.LayoutParams pCardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pCardLp.setMargins(dp(14), dp(2), dp(14), dp(8));

        LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setGravity(Gravity.CENTER_VERTICAL);
        chipRow.setPadding(dp(12), dp(10), dp(12), dp(4));

        TextView previewLabel = new TextView(activity);
        previewLabel.setText(s("morphe_viz_preview", "Preview"));
        previewLabel.setTextColor(subInk);
        previewLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        previewLabel.setTypeface(Typeface.DEFAULT_BOLD);
        chipRow.addView(previewLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String[] modes = {
                s("morphe_viz_preview_live", "Live"),
                s("morphe_viz_preview_line", "Line"),
                s("morphe_viz_preview_sine", "Sine")
        };
        LinearLayout lineControls = new LinearLayout(activity);
        lineControls.setOrientation(LinearLayout.VERTICAL);
        lineControls.setPadding(dp(12), 0, dp(12), dp(8));
        lineControls.setVisibility(previewMode == 1 ? View.VISIBLE : View.GONE);

        TextView[] chips = new TextView[modes.length];
        for (int i = 0; i < modes.length; i++) {
            final int idx = i;
            TextView chip = new TextView(activity);
            chip.setText(modes[i]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setPadding(dp(10), dp(4), dp(10), dp(4));
            chip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(60L).withEndAction(() ->
                        v.animate().scaleX(1f).scaleY(1f).setDuration(110L).start()).start();
                previewMode = idx;
                stylePreviewChips(chips);
                lineControls.setVisibility(idx == 1 ? View.VISIBLE : View.GONE);
                if (previewView != null) previewView.setMode(idx);
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.leftMargin = dp(4);
            chipRow.addView(chip, clp);
            chips[i] = chip;
        }
        stylePreviewChips(chips);
        previewCard.addView(chipRow);

        previewView = new PreviewStageView(activity);
        previewCard.addView(previewView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        addCompactSlider(lineControls, s("morphe_viz_preview_angle", "Angle"),
                -85f, 85f, 1f, previewAngle, "%.0f\u00B0", v -> {
                    previewAngle = v;
                    if (previewView != null) previewView.invalidate();
                });
        addCompactSlider(lineControls, s("morphe_viz_preview_volume", "Level"),
                0f, 100f, 1f, previewVolume * 100f, "%.0f%%", v -> {
                    previewVolume = v / 100f;
                    if (previewView != null) previewView.invalidate();
                });
        previewCard.addView(lineControls);

        root.addView(previewCard, pCardLp);

        vizScroll = new ScrollView(activity);
        vizList = new LinearLayout(activity);
        vizList.setOrientation(LinearLayout.VERTICAL);
        vizList.setPadding(dp(14), 0, dp(14), dp(32) + bottomInsetPx);
        vizScroll.addView(vizList);

        root.addView(vizScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        rebuildVisualizerSections(false, true, null);
        previewView.startLoop();
        return root;
    }

    private void stylePreviewChips(TextView[] chips) {
        for (int i = 0; i < chips.length; i++) {
            boolean sel = i == previewMode;
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(10));
            bg.setColor(sel ? accent : (dark ? 0x1AFFFFFF : 0x14000000));
            chips[i].setBackground(bg);
            chips[i].setTextColor(sel ? Color.WHITE : subInk);
        }
    }

    private void rebuildVisualizerSections(boolean preserveScroll, boolean animateCards,
                                           Map<String, Float> animateFrom) {
        if (vizList == null || vizScroll == null) return;
        final int savedY = preserveScroll ? vizScroll.getScrollY() : 0;
        vizList.removeAllViews();
        clearBindings();

        VisualizerConfig.Snapshot cfg = VisualizerConfig.get();
        int cardIdx = 0;

        LinearLayout genCard = makeCard();
        addSwitchRow(genCard, VisualizerConfig.K_ENABLED,
                s("morphe_viz_enable", "Enable visualizer"),
                s("morphe_viz_enable_sub", "Show realtime audio spectrum on the mini-player"),
                cfg.enabled,
                on -> {
                    MorphePrefs.putBoolean(VisualizerConfig.K_ENABLED, on);
                    if (previewView != null) previewView.onConfigChanged();
                },
                false);
        vizList.addView(genCard);
        if (animateCards) staggerAppear(genCard, cardIdx++);

        addSectionTitle(vizList, s("morphe_viz_section_presets", "Presets"));
        LinearLayout presetCard = makeCard();
        addNavRow(presetCard,
                s("morphe_viz_presets_browse", "Presets"),
                s("morphe_viz_presets_browse_sub", "Tap to apply, hold for options"),
                this::showPresetsDialog, true);
        addNavRow(presetCard,
                s("morphe_viz_preset_save", "Save current look"),
                null,
                this::showSavePresetDialog, true);
        addNavRow(presetCard,
                s("morphe_viz_preset_import", "Import JSON"),
                s("morphe_viz_preset_import_sub", "Paste preset JSON settings"),
                this::showImportPresetDialog, true);
        addNavRow(presetCard,
                s("morphe_viz_reset_defaults", "Reset to defaults"),
                null,
                () -> {
                    VisualizerConfig.restoreAllBuiltins();
                    applyVisualizerPresetSmooth(VisualizerConfig.buildPresetJson(VisualizerConfig.PRESET_SC_GLASS));
                    toast(s("morphe_viz_toast_reset", "Visualizer settings reset"));
                }, false);
        vizList.addView(presetCard);
        if (animateCards) staggerAppear(presetCard, cardIdx++);

        addSectionTitle(vizList, s("morphe_viz_section_appearance", "Appearance"));
        LinearLayout appCard = makeCard();

        String[] shapeNames = {
                s("morphe_viz_shape_square", "Square bars"),
                s("morphe_viz_shape_rounded", "Rounded bars"),
                s("morphe_viz_shape_lasers", "Lasers"),
                s("morphe_viz_shape_filled_wave", "Filled wave"),
                s("morphe_viz_shape_wave", "Wave"),
                s("morphe_viz_shape_circles", "Floating circles"),
        };
        addSelectorRow(appCard, VisualizerConfig.K_SHAPE_MODE,
                s("morphe_viz_shape", "Shape"),
                shapeNames, VisualizerConfig.engineToLocalUi(cfg.shapeMode),
                picked -> MorphePrefs.putInt(VisualizerConfig.K_SHAPE_MODE, VisualizerConfig.localUiToEngine(picked)),
                true);

        String[] dirs = {
                s("morphe_viz_dir_bottom_in", "Bottom inside"),
                s("morphe_viz_dir_top_in", "Top inside"),
                s("morphe_viz_dir_center", "Center"),
        };
        addSelectorRow(appCard, VisualizerConfig.K_RENDER_DIR,
                s("morphe_viz_direction", "Position"),
                dirs, cfg.renderDirection,
                picked -> MorphePrefs.putInt(VisualizerConfig.K_RENDER_DIR, picked),
                true);

        String[] colorNames = {
                s("morphe_viz_color_neon", "Neon (Cyan \u2192 Purple)"),
                s("morphe_viz_color_lava", "Lava (Red \u2192 Yellow)"),
                s("morphe_viz_color_sunset", "Sunset (Pink \u2192 Orange)"),
                s("morphe_viz_color_emerald", "Emerald (Green \u2192 Cyan)"),
                s("morphe_viz_color_white", "White"),
                s("morphe_viz_color_theme", "Theme accent"),
                s("morphe_viz_color_custom", "Custom HEX / gradient"),
                s("morphe_viz_color_cover", "Track cover colors"),
        };
        addSelectorRow(appCard, VisualizerConfig.K_COLOR_MODE,
                s("morphe_viz_color_scheme", "Color scheme"),
                colorNames, cfg.colorMode,
                picked -> {
                    MorphePrefs.putInt(VisualizerConfig.K_COLOR_MODE, picked);
                    rebuildVisualizerSections(true, false, null);
                }, true);

        if (cfg.colorMode == VisualizerConfig.COLOR_CUSTOM) {
            addNavRow(appCard,
                    s("morphe_viz_custom_hex", "Custom HEX colors"),
                    cfg.customHex,
                    () -> showTextDialog(
                            s("morphe_viz_custom_hex", "Custom HEX colors"),
                            s("morphe_viz_custom_hex_hint", "#FF007F or comma-separated colors"),
                            cfg.customHex,
                            val -> {
                                String cleaned = val.trim();
                                if (cleaned.isEmpty()) cleaned = VisualizerConfig.DEFAULT_CUSTOM_HEX;
                                MorphePrefs.putString(VisualizerConfig.K_CUSTOM_HEX, cleaned);
                                rebuildVisualizerSections(true, false, null);
                            }), true);
        }

        String[] orients = {
                s("morphe_viz_grad_horiz", "Horizontal"),
                s("morphe_viz_grad_vert", "Vertical"),
                s("morphe_viz_grad_level", "By volume level"),
        };
        addSelectorRow(appCard, VisualizerConfig.K_GRAD_ORIENT,
                s("morphe_viz_grad_orient", "Gradient direction"),
                orients, cfg.gradOrient,
                picked -> {
                    MorphePrefs.putInt(VisualizerConfig.K_GRAD_ORIENT, picked);
                    rebuildVisualizerSections(true, false, null);
                }, true);

        if (cfg.gradOrient != VisualizerConfig.GRAD_BY_LEVEL) {
            addSwitchRow(appCard, VisualizerConfig.K_ANIM_GRAD,
                    s("morphe_viz_grad_anim", "Animated gradient"),
                    null,
                    cfg.animatedGradient,
                    on -> {
                        MorphePrefs.putBoolean(VisualizerConfig.K_ANIM_GRAD, on);
                        rebuildVisualizerSections(true, false, null);
                    }, true);
            if (cfg.animatedGradient) {
                String[] animTypes = {
                        s("morphe_viz_grad_anim_shift", "Continuous shift"),
                        s("morphe_viz_grad_anim_pingpong", "Ping-pong"),
                        s("morphe_viz_grad_anim_rotate", "Rotation"),
                };
                addSelectorRow(appCard, VisualizerConfig.K_GRAD_ANIM_TYPE,
                        s("morphe_viz_grad_anim_type", "Animation type"),
                        animTypes, cfg.gradAnimType,
                        picked -> MorphePrefs.putInt(VisualizerConfig.K_GRAD_ANIM_TYPE, picked),
                        true);
                addSliderRow(appCard, VisualizerConfig.K_GRAD_SPEED,
                        s("morphe_viz_grad_speed", "Cycle duration"),
                        s("morphe_viz_grad_speed_sub", "Lower = faster"),
                        0.5f, 30f, 0.5f, 0.1f, 120f,
                        cfg.gradSpeed, "%.1f s",
                        v -> MorphePrefs.putFloat(VisualizerConfig.K_GRAD_SPEED, v), true);
            }
        }

        addSliderRow(appCard, VisualizerConfig.K_MAX_H_DP,
                s("morphe_viz_max_height", "Max height"),
                null,
                8f, 120f, 1f, 4f, 400f,
                cfg.maxHDp, "%.0f dp",
                v -> MorphePrefs.putFloat(VisualizerConfig.K_MAX_H_DP, v), true);
        addSliderRow(appCard, VisualizerConfig.K_OPACITY,
                s("morphe_viz_opacity", "Opacity"),
                null,
                5f, 100f, 1f, 5f, 100f,
                cfg.opacity * 100f, "%.0f%%",
                v -> MorphePrefs.putFloat(VisualizerConfig.K_OPACITY, v / 100f), false);
        vizList.addView(appCard);
        if (animateCards) staggerAppear(appCard, cardIdx++);

        addSectionTitle(vizList, s("morphe_viz_section_beat", "Beat pulse"));
        LinearLayout beatCard = makeCard();
        addSwitchRow(beatCard, VisualizerConfig.K_BEAT_PULSE,
                s("morphe_viz_beat_pulse", "Beat pulse"),
                s("morphe_viz_beat_pulse_sub", "Capsule flashes on rhythm hits"),
                cfg.beatPulse,
                on -> {
                    MorphePrefs.putBoolean(VisualizerConfig.K_BEAT_PULSE, on);
                    rebuildVisualizerSections(true, false, null);
                }, cfg.beatPulse);
        if (cfg.beatPulse) {
            String[] sources = {
                    s("morphe_viz_beat_bass", "Bass"),
                    s("morphe_viz_beat_kick", "Kick (35\u2013120 Hz)"),
                    s("morphe_viz_beat_snare", "Snare"),
                    s("morphe_viz_beat_hihat", "Hi-hat (7\u201316 kHz)"),
                    s("morphe_viz_beat_all", "Overall loudness"),
            };
            addSelectorRow(beatCard, VisualizerConfig.K_BEAT_SOURCE,
                    s("morphe_viz_beat_source", "Reacts to"),
                    sources, cfg.beatSource,
                    picked -> MorphePrefs.putInt(VisualizerConfig.K_BEAT_SOURCE, picked),
                    true);
            addSliderRow(beatCard, VisualizerConfig.K_BEAT_STRENGTH,
                    s("morphe_viz_beat_strength", "Pulse strength"),
                    null,
                    0f, 3.0f, 0.05f, 0f, 5.0f,
                    cfg.beatStrength, "%.2f",
                    v -> MorphePrefs.putFloat(VisualizerConfig.K_BEAT_STRENGTH, v), false);
        }
        vizList.addView(beatCard);
        if (animateCards) staggerAppear(beatCard, cardIdx++);

        addSectionTitle(vizList, s("morphe_viz_section_peaks", "Peak hold"));
        LinearLayout peakCard = makeCard();
        addSwitchRow(peakCard, VisualizerConfig.K_PEAK_HOLD,
                s("morphe_viz_peak_hold", "Show peaks"),
                s("morphe_viz_peak_hold_sub", "Floating markers on bars, contour line on waves"),
                cfg.peakHold,
                on -> {
                    MorphePrefs.putBoolean(VisualizerConfig.K_PEAK_HOLD, on);
                    rebuildVisualizerSections(true, false, null);
                }, cfg.peakHold);
        if (cfg.peakHold) {
            addSliderRow(peakCard, VisualizerConfig.K_PEAK_DROP,
                    s("morphe_viz_peak_drop", "Peak fall speed"),
                    null,
                    0.002f, 0.080f, 0.001f, 0f, 0.5f,
                    cfg.peakDrop, "%.3f",
                    v -> MorphePrefs.putFloat(VisualizerConfig.K_PEAK_DROP, v), false);
        }
        vizList.addView(peakCard);
        if (animateCards) staggerAppear(peakCard, cardIdx++);

        addSectionTitle(vizList, s("morphe_viz_section_bloom", "Glow (Bloom)"));
        LinearLayout bloomCard = makeCard();
        addSwitchRow(bloomCard, VisualizerConfig.K_BLOOM,
                s("morphe_viz_bloom", "Enable glow"),
                null,
                cfg.bloom,
                on -> {
                    MorphePrefs.putBoolean(VisualizerConfig.K_BLOOM, on);
                    rebuildVisualizerSections(true, false, null);
                }, cfg.bloom);
        if (cfg.bloom) {
            String[] bColors = {
                    s("morphe_viz_bloom_color_bars", "Bar / cover color"),
                    s("morphe_viz_bloom_color_white", "White"),
            };
            addSelectorRow(bloomCard, VisualizerConfig.K_BLOOM_WHITE,
                    s("morphe_viz_bloom_color", "Glow color"),
                    bColors, cfg.bloomWhite ? 1 : 0,
                    picked -> MorphePrefs.putBoolean(VisualizerConfig.K_BLOOM_WHITE, picked == 1),
                    true);
            addSliderRow(bloomCard, VisualizerConfig.K_BLOOM_RADIUS,
                    s("morphe_viz_bloom_radius", "Glow radius"),
                    null,
                    0f, 24f, 0.5f, 0f, 32f,
                    cfg.bloomRadius, "%.1f dp",
                    v -> MorphePrefs.putFloat(VisualizerConfig.K_BLOOM_RADIUS, v), true);
            addSliderRow(bloomCard, VisualizerConfig.K_BLOOM_ALPHA,
                    s("morphe_viz_bloom_alpha", "Glow intensity"),
                    null,
                    0f, 255f, 1f, 0f, 255f,
                    cfg.bloomAlpha, "%.0f",
                    v -> MorphePrefs.putInt(VisualizerConfig.K_BLOOM_ALPHA, Math.round(v)), false);
        }
        vizList.addView(bloomCard);
        if (animateCards) staggerAppear(bloomCard, cardIdx++);

        addSectionTitle(vizList, s("morphe_viz_section_dsp", "Audio processing"));
        LinearLayout dspCard = makeCard();
        addSliderRow(dspCard, VisualizerConfig.K_AUDIO_OFFSET_MS,
                s("morphe_viz_audio_offset", "Audio offset (latency)"),
                s("morphe_viz_audio_offset_sub", "Positive delays visualizer for Bluetooth headphones"),
                -200f, 500f, 5f, -500f, 1000f,
                cfg.audioOffsetMs, "%+.0f ms",
                v -> MorphePrefs.putFloat(VisualizerConfig.K_AUDIO_OFFSET_MS, v), true);
        addSliderRow(dspCard, VisualizerConfig.K_NUM_BARS,
                s("morphe_viz_num_bars", "Bar count"),
                s("morphe_viz_num_bars_sub", "Spectrum detail"),
                8f, 128f, 1f, 4f, RealtimeAudioAnalyzer.MAX_BARS,
                cfg.numBars, "%.0f",
                v -> MorphePrefs.putInt(VisualizerConfig.K_NUM_BARS, Math.round(v)), true);
        addSliderRow(dspCard, VisualizerConfig.K_SENSITIVITY,
                s("morphe_viz_sensitivity", "Sensitivity"),
                null,
                0.2f, 3.0f, 0.05f, 0.05f, 5.0f,
                cfg.sensitivity, "%.2f",
                v -> MorphePrefs.putFloat(VisualizerConfig.K_SENSITIVITY, v), true);
        addSliderRow(dspCard, VisualizerConfig.K_PREEMPHASIS,
                s("morphe_viz_preemphasis", "High-freq preemphasis"),
                s("morphe_viz_preemphasis_sub", "Boosts upper frequencies"),
                0f, 1.0f, 0.01f, 0f, 1.0f,
                cfg.preemphasis, "%.2f",
                v -> MorphePrefs.putFloat(VisualizerConfig.K_PREEMPHASIS, v), true);
        addSliderRow(dspCard, VisualizerConfig.K_TILT_MAX,
                s("morphe_viz_tilt_max", "Frequency tilt"),
                s("morphe_viz_tilt_max_sub", "Lower = more bass emphasis"),
                0f, 24f, 0.5f, -12f, 36f,
                cfg.tiltMax, "%.1f dB",
                v -> MorphePrefs.putFloat(VisualizerConfig.K_TILT_MAX, v), true);
        addSliderRow(dspCard, VisualizerConfig.K_MIN_DB,
                s("morphe_viz_min_db", "Dynamic floor"),
                s("morphe_viz_min_db_sub", "dB threshold for bar baseline"),
                -60f, -10f, 1f, -70f, -6f,
                cfg.minDb, "%.0f dB",
                v -> MorphePrefs.putFloat(VisualizerConfig.K_MIN_DB, v), true);
        addSliderRow(dspCard, VisualizerConfig.K_ATTACK_MS,
                s("morphe_viz_attack_ms", "Attack smoothing"),
                s("morphe_viz_attack_ms_sub", "Rise responsiveness"),
                5f, 200f, 5f, 5f, 300f,
                cfg.attackMs, "%.0f ms",
                v -> MorphePrefs.putFloat(VisualizerConfig.K_ATTACK_MS, v), true);
        addSliderRow(dspCard, VisualizerConfig.K_RELEASE_MS,
                s("morphe_viz_release_ms", "Release smoothing"),
                s("morphe_viz_release_ms_sub", "Fall decay time"),
                15f, 400f, 5f, 10f, 600f,
                cfg.releaseMs, "%.0f ms",
                v -> MorphePrefs.putFloat(VisualizerConfig.K_RELEASE_MS, v), true);
        addSwitchRow(dspCard, VisualizerConfig.K_SPATIAL_SMOOTH,
                s("morphe_viz_spatial_smooth", "Spatial smoothing"),
                s("morphe_viz_spatial_smooth_sub", "3-tap filter between adjacent points"),
                cfg.spatialSmooth,
                on -> MorphePrefs.putBoolean(VisualizerConfig.K_SPATIAL_SMOOTH, on), true);
        addSwitchRow(dspCard, VisualizerConfig.K_SILENCE_GATE,
                s("morphe_viz_silence_gate", "Silence gate"),
                s("morphe_viz_silence_gate_sub", "Smooth fade out during silence"),
                cfg.silenceGate,
                on -> MorphePrefs.putBoolean(VisualizerConfig.K_SILENCE_GATE, on), true);
        String[] idles = {
                s("morphe_viz_idle_off", "Off"),
                s("morphe_viz_idle_sine", "Sine wave"),
                s("morphe_viz_idle_pingpong", "Ping-pong"),
                s("morphe_viz_idle_line", "Underscores"),
        };
        addSelectorRow(dspCard, VisualizerConfig.K_IDLE_MODE,
                s("morphe_viz_idle", "Idle animation"),
                idles, cfg.idleMode,
                picked -> {
                    MorphePrefs.putInt(VisualizerConfig.K_IDLE_MODE, picked);
                    rebuildVisualizerSections(true, false, null);
                }, cfg.idleMode != 0);
        if (cfg.idleMode != 0) {
            addSliderRow(dspCard, VisualizerConfig.K_IDLE_SPEED,
                    s("morphe_viz_idle_speed", "Idle animation speed"),
                    null,
                    0.25f, 3.0f, 0.05f, 0.1f, 5.0f,
                    cfg.idleSpeed, "%.2f\u00D7",
                    v -> MorphePrefs.putFloat(VisualizerConfig.K_IDLE_SPEED, v), false);
        }
        vizList.addView(dspCard);
        if (animateCards) staggerAppear(dspCard, cardIdx);

        if (animateFrom != null) {
            for (Map.Entry<String, Float> e : animateFrom.entrySet()) {
                SliderBinding b = sliderBindings.get(e.getKey());
                if (b != null) {
                    float target = b.liveVal[0];
                    b.bar.setProgress(valueToProgress(e.getValue(), b.min, b.max));
                    b.animateTo(target);
                }
            }
        }

        if (preserveScroll) {
            vizScroll.post(() -> vizScroll.scrollTo(0, savedY));
        }
    }

    private void applyVisualizerPresetSmooth(JSONObject data) {
        VisualizerConfig.Snapshot before = VisualizerConfig.get();
        Map<String, Float> oldVals = new HashMap<>();
        for (Map.Entry<String, SliderBinding> e : sliderBindings.entrySet()) {
            oldVals.put(e.getKey(), e.getValue().liveVal[0]);
        }

        VisualizerConfig.applyPresetJson(data);
        VisualizerConfig.Snapshot after = VisualizerConfig.get();

        boolean structural =
                (before.colorMode == VisualizerConfig.COLOR_CUSTOM) != (after.colorMode == VisualizerConfig.COLOR_CUSTOM)
                        || (before.gradOrient != VisualizerConfig.GRAD_BY_LEVEL) != (after.gradOrient != VisualizerConfig.GRAD_BY_LEVEL)
                        || before.animatedGradient != after.animatedGradient
                        || before.beatPulse != after.beatPulse
                        || before.peakHold != after.peakHold
                        || before.bloom != after.bloom
                        || (before.idleMode != 0) != (after.idleMode != 0);

        if (structural) {
            rebuildVisualizerSections(true, false, oldVals);
        } else {
            setSelectorSilent(VisualizerConfig.K_SHAPE_MODE, VisualizerConfig.engineToLocalUi(after.shapeMode));
            setSelectorSilent(VisualizerConfig.K_RENDER_DIR, after.renderDirection);
            setSelectorSilent(VisualizerConfig.K_COLOR_MODE, after.colorMode);
            setSelectorSilent(VisualizerConfig.K_GRAD_ORIENT, after.gradOrient);
            setSelectorSilent(VisualizerConfig.K_GRAD_ANIM_TYPE, after.gradAnimType);
            setSelectorSilent(VisualizerConfig.K_BEAT_SOURCE, after.beatSource);
            setSelectorSilent(VisualizerConfig.K_BLOOM_WHITE, after.bloomWhite ? 1 : 0);
            setSelectorSilent(VisualizerConfig.K_IDLE_MODE, after.idleMode);

            setSwitchSilent(VisualizerConfig.K_ANIM_GRAD, after.animatedGradient);
            setSwitchSilent(VisualizerConfig.K_BEAT_PULSE, after.beatPulse);
            setSwitchSilent(VisualizerConfig.K_PEAK_HOLD, after.peakHold);
            setSwitchSilent(VisualizerConfig.K_BLOOM, after.bloom);
            setSwitchSilent(VisualizerConfig.K_SPATIAL_SMOOTH, after.spatialSmooth);
            setSwitchSilent(VisualizerConfig.K_SILENCE_GATE, after.silenceGate);

            animateSliderTo(VisualizerConfig.K_GRAD_SPEED, after.gradSpeed);
            animateSliderTo(VisualizerConfig.K_MAX_H_DP, after.maxHDp);
            animateSliderTo(VisualizerConfig.K_OPACITY, after.opacity * 100f);
            animateSliderTo(VisualizerConfig.K_BEAT_STRENGTH, after.beatStrength);
            animateSliderTo(VisualizerConfig.K_PEAK_DROP, after.peakDrop);
            animateSliderTo(VisualizerConfig.K_BLOOM_RADIUS, after.bloomRadius);
            animateSliderTo(VisualizerConfig.K_BLOOM_ALPHA, after.bloomAlpha);
            animateSliderTo(VisualizerConfig.K_AUDIO_OFFSET_MS, after.audioOffsetMs);
            animateSliderTo(VisualizerConfig.K_NUM_BARS, after.numBars);
            animateSliderTo(VisualizerConfig.K_SENSITIVITY, after.sensitivity);
            animateSliderTo(VisualizerConfig.K_PREEMPHASIS, after.preemphasis);
            animateSliderTo(VisualizerConfig.K_TILT_MAX, after.tiltMax);
            animateSliderTo(VisualizerConfig.K_MIN_DB, after.minDb);
            animateSliderTo(VisualizerConfig.K_ATTACK_MS, after.attackMs);
            animateSliderTo(VisualizerConfig.K_RELEASE_MS, after.releaseMs);
            animateSliderTo(VisualizerConfig.K_IDLE_SPEED, after.idleSpeed);
        }
        if (previewView != null) previewView.onConfigChanged();
    }

    // ── Visualizer Preset Dialogs (plain JSON) ──────────────────────────────

    private void showPresetsDialog() {
        Map<String, JSONObject> user = VisualizerConfig.loadUserPresets();
        List<PresetEntry> entries = new ArrayList<>();
        for (String id : VisualizerConfig.BUILTIN_IDS) {
            if (VisualizerConfig.isBuiltinHidden(id)) continue;
            entries.add(new PresetEntry(
                    VisualizerConfig.builtinDisplayName(activity, id),
                    VisualizerConfig.buildPresetJson(id),
                    id,
                    null));
        }
        for (Map.Entry<String, JSONObject> e : user.entrySet()) {
            entries.add(new PresetEntry(e.getKey(), e.getValue(), null, e.getKey()));
        }

        showPresetListDialog(
                s("morphe_viz_presets_browse", "Presets"),
                entries,
                new PresetCallbacks() {
                    @Override
                    public void onApply(PresetEntry entry) {
                        applyVisualizerPresetSmooth(entry.data);
                        toast(String.format(Locale.ROOT,
                                s("morphe_viz_toast_applied", "Applied preset: %1$s"), entry.name));
                    }

                    @Override
                    public void onCopy(PresetEntry entry) {
                        try {
                            copyToClipboard(VisualizerConfig.exportPresetJson(entry.name, entry.data));
                            toast(s("morphe_viz_toast_copied", "Preset JSON copied"));
                        } catch (Exception e) {
                            toast(s("morphe_viz_toast_error", "Error") + ": " + e.getMessage());
                        }
                    }

                    @Override
                    public void onDelete(PresetEntry entry) {
                        if (entry.builtinId != null) {
                            VisualizerConfig.hideBuiltinPreset(entry.builtinId);
                            toast(s("morphe_viz_toast_deleted", "Preset deleted"));
                            return;
                        }
                        if (entry.userKey == null) return;
                        Map<String, JSONObject> map = VisualizerConfig.loadUserPresets();
                        map.remove(entry.userKey);
                        VisualizerConfig.saveUserPresets(map);
                        toast(s("morphe_viz_toast_deleted", "Preset deleted"));
                    }
                });
    }

    private void showSavePresetDialog() {
        showTextDialog(
                s("morphe_viz_preset_save", "Save current look"),
                s("morphe_viz_preset_name_hint", "Preset name"),
                "",
                raw -> {
                    String name = raw.trim();
                    if (name.isEmpty()) return;
                    Map<String, JSONObject> map = VisualizerConfig.loadUserPresets();
                    map.put(name, VisualizerConfig.snapshotToPresetJson(VisualizerConfig.get()));
                    VisualizerConfig.saveUserPresets(map);
                    toast(s("morphe_viz_toast_saved", "Preset saved"));
                });
    }

    private void showImportPresetDialog() {
        String initial = "";
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = cm != null ? cm.getPrimaryClip() : null;
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence txt = clip.getItemAt(0).coerceToText(activity);
                if (txt != null && txt.toString().trim().startsWith("{")) {
                    initial = txt.toString().trim();
                }
            }
        } catch (Throwable ignored) {
        }
        showTextDialog(
                s("morphe_viz_preset_import", "Import JSON"),
                "{ \"name\": \"...\", \"settings\": { ... } }",
                initial,
                raw -> {
                    try {
                        VisualizerConfig.DecodedPreset dec = VisualizerConfig.parsePresetJson(raw);
                        Map<String, JSONObject> map = VisualizerConfig.loadUserPresets();
                        map.put(dec.name, dec.settings);
                        VisualizerConfig.saveUserPresets(map);
                        applyVisualizerPresetSmooth(dec.settings);
                        toast(String.format(Locale.ROOT,
                                s("morphe_viz_toast_applied", "Applied preset: %1$s"), dec.name));
                    } catch (Exception e) {
                        toast(s("morphe_viz_toast_import_fail", "Invalid preset JSON"));
                    }
                });
    }

    // ── Zero-Jump Centered Dialogs (no post-show background swap!) ───────────

    private Dialog createCenteredDialog(String title, View body, Runnable onPositive, String posLabel) {
        final Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        GradientDrawable card = new GradientDrawable();
        card.setColor(cardColor);
        card.setCornerRadius(dp(22));
        if (dark) card.setStroke(Math.max(1, dp(0.75f)), cardStroke);

        TextView titleTv = new TextView(activity);
        titleTv.setText(title);
        titleTv.setTextColor(ink);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setGravity(Gravity.CENTER);
        titleTv.setPadding(dp(20), dp(18), dp(20), dp(12));
        container.addView(titleTv);

        View topDiv = new View(activity);
        topDiv.setBackgroundColor(dividerColor);
        container.addView(topDiv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.75f))));

        container.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View botDiv = new View(activity);
        botDiv.setBackgroundColor(dividerColor);
        container.addView(botDiv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.75f))));

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancelBtn = new TextView(activity);
        cancelBtn.setText(android.R.string.cancel);
        cancelBtn.setTextColor(subInk);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        cancelBtn.setTypeface(Typeface.DEFAULT_BOLD);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
        cancelBtn.setBackground(ripple());
        cancelBtn.setOnClickListener(v -> d.dismiss());
        btnRow.addView(cancelBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (onPositive != null) {
            View vDiv = new View(activity);
            vDiv.setBackgroundColor(dividerColor);
            btnRow.addView(vDiv, new LinearLayout.LayoutParams(Math.max(1, dp(0.75f)), ViewGroup.LayoutParams.MATCH_PARENT));

            TextView okBtn = new TextView(activity);
            okBtn.setText(posLabel != null ? posLabel : activity.getString(android.R.string.ok));
            okBtn.setTextColor(accent);
            okBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            okBtn.setTypeface(Typeface.DEFAULT_BOLD);
            okBtn.setGravity(Gravity.CENTER);
            okBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
            okBtn.setBackground(ripple());
            okBtn.setOnClickListener(v -> {
                onPositive.run();
                d.dismiss();
            });
            btnRow.addView(okBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        container.addView(btnRow);

        d.setContentView(container);
        Window w = d.getWindow();
        if (w != null) {
            // Set rounded card BEFORE show() -> zero layout jump after opening!
            w.setBackgroundDrawable(card);
            int maxW = Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
            w.setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.CENTER);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setDimAmount(0.55f);
        }
        return d;
    }

    private void showSingleChoiceDialog(String title, String[] options, int selected, IntConsumer onPick) {
        ScrollView sv = new ScrollView(activity);
        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col);

        final Dialog[] holder = new Dialog[1];
        for (int i = 0; i < options.length; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(18), dp(13), dp(18), dp(13));
            row.setBackground(ripple());

            View radio = new View(activity);
            GradientDrawable rBg = new GradientDrawable();
            rBg.setShape(GradientDrawable.OVAL);
            if (i == selected) {
                rBg.setColor(accent);
                rBg.setStroke(dp(3), WidgetPaletteExtractor.withAlpha(accent, 0x44));
            } else {
                rBg.setColor(Color.TRANSPARENT);
                rBg.setStroke(dp(1.8f), dark ? 0x55FFFFFF : 0x44000000);
            }
            radio.setBackground(rBg);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(dp(16), dp(16));
            rlp.rightMargin = dp(14);
            row.addView(radio, rlp);

            TextView tv = new TextView(activity);
            tv.setText(options[i]);
            tv.setTextColor(i == selected ? accent : ink);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            if (i == selected) tv.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            row.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                if (holder[0] != null) holder[0].dismiss();
                onPick.accept(idx);
            });
            col.addView(row);
        }

        // Constrain height smoothly so long lists scroll instead of covering whole screen
        int maxListH = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.55f);
        FrameLayout wrap = new FrameLayout(activity) {
            @Override
            protected void onMeasure(int ws, int hs) {
                super.onMeasure(ws, MeasureSpec.makeMeasureSpec(maxListH, MeasureSpec.AT_MOST));
            }
        };
        wrap.addView(sv);

        holder[0] = createCenteredDialog(title, wrap, null, null);
        holder[0].show();
    }

    void showPresetListDialog(String title, List<PresetEntry> entries, PresetCallbacks cb) {
        ScrollView sv = new ScrollView(activity);
        final LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col);

        final Dialog[] holder = new Dialog[1];
        for (int i = 0; i < entries.size(); i++) {
            final PresetEntry entry = entries.get(i);
            final LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(20), dp(13), dp(20), dp(13));
            row.setBackground(ripple());

            TextView tv = new TextView(activity);
            tv.setText(entry.name);
            tv.setTextColor(ink);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            // Short tap -> apply immediately
            row.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                if (holder[0] != null) holder[0].dismiss();
                cb.onApply(entry);
            });

            // Long press -> open actions menu (Apply / Copy JSON / Delete)
            row.setOnLongClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                showPresetActionsDialog(entry, cb, () -> col.removeView(row), () -> {
                    if (holder[0] != null) holder[0].dismiss();
                });
                return true;
            });

            col.addView(row);
        }

        if (entries.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(s("morphe_viz_presets_empty", "No presets"));
            empty.setTextColor(subInk);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(20), dp(24), dp(20), dp(24));
            col.addView(empty);
        }

        int maxListH = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.55f);
        FrameLayout wrap = new FrameLayout(activity) {
            @Override
            protected void onMeasure(int ws, int hs) {
                super.onMeasure(ws, MeasureSpec.makeMeasureSpec(maxListH, MeasureSpec.AT_MOST));
            }
        };
        wrap.addView(sv);

        holder[0] = createCenteredDialog(title, wrap, null, null);
        holder[0].show();
    }

    private void showPresetActionsDialog(PresetEntry entry, PresetCallbacks cb,
                                         Runnable onDeletedUi, Runnable closeParent) {
        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);

        final Dialog[] holder = new Dialog[1];
        List<String> labels = new ArrayList<>();
        List<Runnable> runs = new ArrayList<>();

        labels.add(s("morphe_viz_preset_apply", "Apply"));
        runs.add(() -> {
            closeParent.run();
            cb.onApply(entry);
        });

        labels.add(s("morphe_viz_preset_copy", "Copy JSON"));
        runs.add(() -> cb.onCopy(entry));

        boolean hasDelete = entry.userKey != null || entry.builtinId != null;
        if (hasDelete) {
            labels.add(s("morphe_viz_preset_delete", "Delete"));
            runs.add(() -> {
                cb.onDelete(entry);
                onDeletedUi.run();
            });
        }

        for (int i = 0; i < labels.size(); i++) {
            final Runnable r = runs.get(i);
            TextView tv = new TextView(activity);
            tv.setText(labels.get(i));
            tv.setTextColor((hasDelete && i == labels.size() - 1) ? 0xFFFF4D4F : ink);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(20), dp(14), dp(20), dp(14));
            tv.setBackground(ripple());
            tv.setOnClickListener(v -> {
                if (holder[0] != null) holder[0].dismiss();
                r.run();
            });
            col.addView(tv);
        }

        holder[0] = createCenteredDialog(entry.name, col, null, null);
        holder[0].show();
    }

    void showTextDialog(String title, String hint, String initial, StringConsumer onDone) {
        final EditText edit = new EditText(activity);
        edit.setHint(hint);
        edit.setText(initial != null ? initial : "");
        edit.setMaxLines(6);
        edit.setTextColor(ink);
        edit.setHintTextColor(subInk);
        edit.setBackgroundTintList(ColorStateList.valueOf(accent));
        FrameLayout wrap = new FrameLayout(activity);
        wrap.setPadding(dp(20), dp(14), dp(20), dp(10));
        wrap.addView(edit);

        createCenteredDialog(title, wrap, () -> onDone.accept(edit.getText().toString()), null).show();
    }

    private void showNumberDialog(String title, float min, float max, String initial, FloatConsumer onDone) {
        final EditText edit = new EditText(activity);
        edit.setText(initial);
        edit.setSingleLine(true);
        edit.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL
                | InputType.TYPE_NUMBER_FLAG_SIGNED);
        edit.setTextColor(ink);
        edit.setBackgroundTintList(ColorStateList.valueOf(accent));
        edit.selectAll();
        FrameLayout wrap = new FrameLayout(activity);
        wrap.setPadding(dp(20), dp(14), dp(20), dp(10));
        wrap.addView(edit);

        createCenteredDialog(title, wrap, () -> {
            try {
                float val = Float.parseFloat(edit.getText().toString().trim().replace(',', '.'));
                if (!Float.isNaN(val) && !Float.isInfinite(val)) {
                    onDone.accept(Math.max(min, Math.min(max, val)));
                }
            } catch (NumberFormatException ignored) {
            }
        }, null).show();
    }

    // ── Shared UI Builders ──────────────────────────────────────────────────

    interface BoolConsumer {
        void accept(boolean value);
    }

    interface IntConsumer {
        void accept(int value);
    }

    interface FloatConsumer {
        void accept(float value);
    }

    interface StringConsumer {
        void accept(String value);
    }

    void staggerAppear(View v, int index) {
        v.setAlpha(0f);
        v.setTranslationY(dp(14));
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(Math.min(index, 6) * 35L)
                .setDuration(240L)
                .setInterpolator(new DecelerateInterpolator(2.2f))
                .start();
    }

    LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipChildren(false);
        card.setClipToPadding(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardColor);
        bg.setCornerRadius(dp(16));
        bg.setStroke(Math.max(1, dp(0.75f)), cardStroke);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(4);
        card.setLayoutParams(lp);
        return card;
    }

    void addSectionTitle(LinearLayout parent, String text) {
        TextView tv = new TextView(activity);
        tv.setText(text.toUpperCase(Locale.ROOT));
        tv.setTextColor(accent);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setLetterSpacing(0.05f);
        tv.setPadding(dp(12), dp(14), dp(12), dp(6));
        parent.addView(tv);
    }

    private void addDivider(LinearLayout card) {
        View v = new View(activity);
        v.setBackgroundColor(dividerColor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.75f)));
        lp.leftMargin = dp(16);
        lp.rightMargin = dp(16);
        card.addView(v, lp);
    }

    private void addInfoRow(LinearLayout card, String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(subInk);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.addView(tv);
    }

    TextView addNavRow(LinearLayout card, String title, String sub, Runnable onClick, boolean dividerAfter) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(13), dp(14), dp(13));
        row.setBackground(ripple());
        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            onClick.run();
        });

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(activity);
        t.setText(title);
        t.setTextColor(ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        texts.addView(t);
        TextView st = new TextView(activity);
        st.setTextColor(subInk);
        st.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        st.setMaxLines(2);
        st.setEllipsize(TextUtils.TruncateAt.END);
        st.setPadding(0, dp(2), 0, 0);
        if (sub != null && !sub.isEmpty()) {
            st.setText(sub);
            st.setVisibility(View.VISIBLE);
        } else {
            st.setVisibility(View.GONE);
        }
        texts.addView(st);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arrow = new TextView(activity);
        arrow.setText("\u203A");
        arrow.setTextColor(subInk);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        arrow.setPadding(dp(8), 0, dp(2), 0);
        row.addView(arrow);

        card.addView(row);
        if (dividerAfter) addDivider(card);
        return st;
    }

    void addSwitchRow(LinearLayout card, String prefKey, String title, String sub, boolean checked,
                      BoolConsumer onChange, boolean dividerAfter) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(11), dp(14), dp(11));
        row.setBackground(ripple());

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(activity);
        t.setText(title);
        t.setTextColor(ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        texts.addView(t);
        if (sub != null && !sub.isEmpty()) {
            TextView st = new TextView(activity);
            st.setText(sub);
            st.setTextColor(subInk);
            st.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            st.setPadding(0, dp(2), 0, 0);
            texts.addView(st);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final boolean[] suppress = {false};
        Switch sw = new Switch(activity);
        sw.setChecked(checked);
        sw.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{accent, dark ? 0xFFB0B0BA : 0xFFCCCCCC}));
        sw.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{WidgetPaletteExtractor.withAlpha(accent, 0x66), dark ? 0x33FFFFFF : 0x22000000}));
        sw.setOnCheckedChangeListener((b, on) -> {
            if (suppress[0]) return;
            b.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            onChange.accept(on);
        });
        row.setOnClickListener(v -> sw.toggle());
        row.addView(sw);

        if (prefKey != null) {
            switchBindings.put(prefKey, new SwitchBinding(sw, suppress));
        }
        card.addView(row);
        if (dividerAfter) addDivider(card);
    }

    private void addSelectorRow(LinearLayout card, String prefKey, String title, String[] options,
                                int selected, IntConsumer onPick, boolean dividerAfter) {
        final int[] curSel = {Math.max(0, Math.min(options.length - 1, selected))};
        final TextView[] subHolder = new TextView[1];
        subHolder[0] = addNavRow(card, title, options[curSel[0]], () ->
                showSingleChoiceDialog(title, options, curSel[0], which -> {
                    if (which != curSel[0]) {
                        curSel[0] = which;
                        if (subHolder[0] != null) {
                            subHolder[0].setText(options[which]);
                            subHolder[0].setVisibility(View.VISIBLE);
                            pulseView(subHolder[0]);
                        }
                        onPick.accept(which);
                    }
                }), dividerAfter);
        if (prefKey != null) {
            selectorBindings.put(prefKey, new SelectorBinding(curSel, options, subHolder[0]));
        }
    }

    void addSliderRow(LinearLayout card, String prefKey, String title, String sub,
                      float min, float max, float step, float hardMin, float hardMax,
                      float current, String fmt, FloatConsumer onChange, boolean dividerAfter) {
        final float[] liveVal = {current};
        final ObjectAnimator[] snapAnim = new ObjectAnimator[1];

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setClipChildren(false);
        box.setClipToPadding(false);
        box.setPadding(dp(16), dp(11), dp(16), dp(8));

        LinearLayout top = new LinearLayout(activity);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(activity);
        t.setText(title);
        t.setTextColor(ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        texts.addView(t);
        if (sub != null && !sub.isEmpty()) {
            TextView st = new TextView(activity);
            st.setText(sub);
            st.setTextColor(subInk);
            st.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            texts.addView(st);
        }
        top.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valTv = new TextView(activity);
        valTv.setText(String.format(Locale.ROOT, fmt, current));
        valTv.setTextColor(accent);
        valTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        valTv.setTypeface(Typeface.DEFAULT_BOLD);
        valTv.setPadding(dp(10), dp(4), dp(4), dp(4));
        top.addView(valTv);
        box.addView(top);

        final GlassThumbDrawable[] glassThumbHolder = new GlassThumbDrawable[1];
        final SeekBar bar = createSeekBar(min, max, current, glassThumbHolder);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (!fromUser) return;
                float raw = progressToValue(progress, min, max);
                float snapped = snapValue(raw, min, step, hardMin, hardMax);
                liveVal[0] = snapped;
                valTv.setText(String.format(Locale.ROOT, fmt, snapped));
                float emit = (step < 1f) ? Math.max(hardMin, Math.min(hardMax, raw)) : snapped;
                onChange.accept(emit);
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
                if (snapAnim[0] != null) {
                    snapAnim[0].cancel();
                    snapAnim[0] = null;
                }
                if (glassThumbHolder[0] != null) glassThumbHolder[0].animatePress(1f);
                sb.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                if (glassThumbHolder[0] != null) glassThumbHolder[0].animatePress(0f);
                float raw = progressToValue(sb.getProgress(), min, max);
                float snapped = snapValue(raw, min, step, hardMin, hardMax);
                int targetProgress = valueToProgress(snapped, min, max);
                liveVal[0] = snapped;
                valTv.setText(String.format(Locale.ROOT, fmt, snapped));
                onChange.accept(snapped);
                pulseView(valTv);
                snapAnim[0] = ObjectAnimator.ofInt(sb, "progress", sb.getProgress(), targetProgress);
                snapAnim[0].setDuration(170L);
                snapAnim[0].setInterpolator(new OvershootInterpolator(0.9f));
                snapAnim[0].start();
            }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(2);
        box.addView(bar, blp);

        valTv.setOnClickListener(v -> showNumberDialog(title, hardMin, hardMax,
                String.valueOf(liveVal[0]), newVal -> {
                    liveVal[0] = newVal;
                    valTv.setText(String.format(Locale.ROOT, fmt, newVal));
                    onChange.accept(newVal);
                    pulseView(valTv);
                    int target = valueToProgress(newVal, min, max);
                    if (snapAnim[0] != null) snapAnim[0].cancel();
                    snapAnim[0] = ObjectAnimator.ofInt(bar, "progress", bar.getProgress(), target);
                    snapAnim[0].setDuration(180L);
                    snapAnim[0].setInterpolator(new DecelerateInterpolator(2f));
                    snapAnim[0].start();
                }));

        if (prefKey != null) {
            sliderBindings.put(prefKey, new SliderBinding(
                    bar, valTv, min, max, step, hardMin, hardMax, fmt, liveVal, snapAnim));
        }
        card.addView(box);
        if (dividerAfter) addDivider(card);
    }

    private void addCompactSlider(LinearLayout parent, String label, float min, float max, float step,
                                  float current, String fmt, FloatConsumer onChange) {
        final ObjectAnimator[] snapAnim = new ObjectAnimator[1];
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClipChildren(false);
        row.setClipToPadding(false);
        row.setPadding(0, dp(2), 0, dp(2));

        TextView lbl = new TextView(activity);
        lbl.setText(label);
        lbl.setTextColor(subInk);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        row.addView(lbl, new LinearLayout.LayoutParams(dp(58), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView valTv = new TextView(activity);
        valTv.setText(String.format(Locale.ROOT, fmt, current));
        valTv.setTextColor(ink);
        valTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        valTv.setGravity(Gravity.END);

        final GlassThumbDrawable[] glassThumbHolder = new GlassThumbDrawable[1];
        SeekBar bar = createSeekBar(min, max, current, glassThumbHolder);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                if (!fromUser) return;
                float raw = progressToValue(p, min, max);
                valTv.setText(String.format(Locale.ROOT, fmt, raw));
                onChange.accept(raw);
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
                if (snapAnim[0] != null) snapAnim[0].cancel();
                if (glassThumbHolder[0] != null) glassThumbHolder[0].animatePress(1f);
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                if (glassThumbHolder[0] != null) glassThumbHolder[0].animatePress(0f);
                float raw = progressToValue(sb.getProgress(), min, max);
                float snapped = snapValue(raw, min, step, min, max);
                valTv.setText(String.format(Locale.ROOT, fmt, snapped));
                onChange.accept(snapped);
                snapAnim[0] = ObjectAnimator.ofInt(sb, "progress", sb.getProgress(), valueToProgress(snapped, min, max));
                snapAnim[0].setDuration(150L);
                snapAnim[0].setInterpolator(new OvershootInterpolator(0.8f));
                snapAnim[0].start();
            }
        });
        row.addView(bar, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(valTv, new LinearLayout.LayoutParams(dp(44), ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(row);
    }

    private SeekBar createSeekBar(float min, float max, float current, GlassThumbDrawable[] outGlass) {
        boolean useGlass = LiquidGlassConfig.get().glassSliders;
        SeekBar bar = new SeekBar(activity);
        bar.setMax(SLIDER_RESOLUTION);
        bar.setProgress(valueToProgress(current, min, max));
        bar.setSplitTrack(false);

        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(dark ? 0x26FFFFFF : 0x1E000000);
        trackBg.setCornerRadius(dp(3));

        GradientDrawable trackFill = new GradientDrawable();
        trackFill.setColors(new int[]{
                WidgetPaletteExtractor.withAlpha(accent, 0xCC),
                accent
        });
        trackFill.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
        trackFill.setCornerRadius(dp(3));

        LayerDrawable layers = new LayerDrawable(new Drawable[]{
                trackBg,
                new ClipDrawable(trackFill, Gravity.START, ClipDrawable.HORIZONTAL)
        });
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        int trackH = useGlass ? dp(6) : dp(4);
        layers.setLayerHeight(0, trackH);
        layers.setLayerGravity(0, Gravity.CENTER_VERTICAL);
        layers.setLayerHeight(1, trackH);
        layers.setLayerGravity(1, Gravity.CENTER_VERTICAL);
        bar.setProgressDrawable(layers);

        if (useGlass) {
            GlassThumbDrawable thumb = new GlassThumbDrawable(density, dark, accent);
            outGlass[0] = thumb;
            bar.setThumb(thumb);
            bar.setPadding(dp(18), dp(4), dp(18), dp(4));
        } else {
            outGlass[0] = null;
            GradientDrawable thumb = new GradientDrawable();
            thumb.setShape(GradientDrawable.OVAL);
            thumb.setColor(accent);
            thumb.setSize(dp(16), dp(16));
            thumb.setStroke(dp(2), cardColor);
            bar.setThumb(thumb);
            bar.setPadding(dp(10), dp(6), dp(10), dp(6));
        }
        return bar;
    }

    private static final class GlassThumbDrawable extends Drawable {
        private final float density;
        private final boolean dark;
        private final int accent;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chromaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF pill = new RectF();
        private final RectF fringe = new RectF();
        private float press;
        private ValueAnimator anim;

        GlassThumbDrawable(float density, boolean dark, int accent) {
            this.density = density;
            this.dark = dark;
            this.accent = accent;
            fillPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
            chromaPaint.setStyle(Paint.Style.STROKE);
            shadowPaint.setStyle(Paint.Style.FILL);
        }

        void animatePress(float target) {
            if (anim != null) anim.cancel();
            anim = ValueAnimator.ofFloat(press, target);
            anim.setDuration(target > press ? 160L : 220L);
            anim.setInterpolator(target > press ? new DecelerateInterpolator(2f) : new OvershootInterpolator(1.25f));
            anim.addUpdateListener(a -> {
                press = (Float) a.getAnimatedValue();
                invalidateSelf();
            });
            anim.start();
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.round(36f * density);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(28f * density);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float w = (26f + 8f * press) * density;
            float h = (16f + 6f * press) * density;
            pill.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f);
            float r = h * 0.5f;

            shadowPaint.setColor(Color.argb(Math.round((dark ? 72f : 44f) + 28f * press), 0, 0, 0));
            fringe.set(pill.left, pill.top + 1.4f * density, pill.right, pill.bottom + 2.2f * density);
            canvas.drawRoundRect(fringe, r, r, shadowPaint);

            if (dark) {
                int topA = Math.round(135f - 70f * press);
                int botA = Math.round(70f - 36f * press);
                fillPaint.setShader(new LinearGradient(pill.left, pill.top, pill.left, pill.bottom,
                        new int[]{Color.argb(topA, 255, 255, 255), Color.argb(botA, 210, 220, 240)},
                        null, Shader.TileMode.CLAMP));
            } else {
                int topA = Math.round(220f - 95f * press);
                int botA = Math.round(155f - 65f * press);
                fillPaint.setShader(new LinearGradient(pill.left, pill.top, pill.left, pill.bottom,
                        new int[]{Color.argb(topA, 255, 255, 255), Color.argb(botA, 232, 236, 248)},
                        null, Shader.TileMode.CLAMP));
            }
            canvas.drawRoundRect(pill, r, r, fillPaint);

            if (press > 0.02f) {
                float shift = 1.15f * density * press;
                chromaPaint.setStrokeWidth(1.0f * density);
                chromaPaint.setColor(Color.argb(Math.round(145f * press), 0, 220, 255));
                fringe.set(pill.left - shift, pill.top - shift * 0.4f, pill.right - shift, pill.bottom - shift * 0.4f);
                canvas.drawRoundRect(fringe, r, r, chromaPaint);

                chromaPaint.setColor(Color.argb(Math.round(135f * press), 255, 70, 155));
                fringe.set(pill.left + shift, pill.top + shift * 0.4f, pill.right + shift, pill.bottom + shift * 0.4f);
                canvas.drawRoundRect(fringe, r, r, chromaPaint);
            }

            rimPaint.setStrokeWidth((1.15f + 0.35f * press) * density);
            rimPaint.setShader(new LinearGradient(pill.left, pill.top, pill.right, pill.bottom,
                    new int[]{
                            Color.argb(dark ? 235 : 255, 255, 255, 255),
                            WidgetPaletteExtractor.withAlpha(accent, Math.round(55f + 95f * press)),
                            Color.argb(dark ? 150 : 120, 255, 255, 255)
                    },
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(pill, r, r, rimPaint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static float progressToValue(int progress, float min, float max) {
        return min + (progress / (float) SLIDER_RESOLUTION) * (max - min);
    }

    private static int valueToProgress(float value, float min, float max) {
        if (max <= min) return 0;
        float t = Math.max(0f, Math.min(1f, (value - min) / (max - min)));
        return Math.round(t * SLIDER_RESOLUTION);
    }

    private static float snapValue(float raw, float min, float step, float hardMin, float hardMax) {
        float snapped = min + Math.round((raw - min) / step) * step;
        return Math.max(hardMin, Math.min(hardMax, snapped));
    }

    private static void pulseView(View v) {
        v.animate().scaleX(1.12f).scaleY(1.12f).setDuration(80L).withEndAction(() ->
                v.animate().scaleX(1f).scaleY(1f).setDuration(130L)
                        .setInterpolator(new DecelerateInterpolator(2f)).start()).start();
    }

    private RippleDrawable ripple() {
        return new RippleDrawable(
                ColorStateList.valueOf(dark ? 0x22FFFFFF : 0x1A000000),
                null,
                new ColorDrawable(Color.WHITE));
    }

    private FrameLayout.LayoutParams matchParent() {
        return new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    void copyToClipboard(String text) {
        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Morphe Preset", text));
        }
    }

    void toast(String msg) {
        Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
    }

    String s(String key, String fallback) {
        return PatchStrings.get(activity, key, fallback);
    }

    int dp(float v) {
        return Math.round(v * density);
    }

    // ── Visualizer Live Preview Stage View ──────────────────────────────────

    private final class PreviewStageView extends View {
        private final MiniPlayerVisualizer viz = new MiniPlayerVisualizer();
        private final RectF pillRect = new RectF();
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path triPath = new Path();
        private final float[] buf = new float[RealtimeAudioAnalyzer.MAX_BARS];
        private boolean running;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!running || !isAttachedToWindow()) return;
                invalidate();
            }
        };

        PreviewStageView(Context ctx) {
            super(ctx);
            setWillNotDraw(false);
            viz.allowIdleWithoutPlayback = true;
        }

        void startLoop() {
            running = true;
            invalidate();
        }

        void stopLoop() {
            running = false;
            removeCallbacks(tick);
        }

        void setMode(int mode) {
            previewMode = mode;
            viz.allowIdleWithoutPlayback = (mode == 0);
            invalidate();
        }

        void onConfigChanged() {
            invalidate();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopLoop();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = dp(56) + dp(24);
            setMeasuredDimension(w, h);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            VisualizerConfig.Snapshot cfg = VisualizerConfig.get();
            float left = dp(14);
            float right = w - dp(14);
            float top = dp(12);
            float bottom = h - dp(12);
            float radius = (bottom - top) * 0.5f;
            pillRect.set(left, top, right, bottom);

            int pillBg = dark
                    ? VisualizerConfig.lerpColor(cardColor, Color.WHITE, 0.06f)
                    : 0xFFE5E5EC;
            p.reset();
            p.setAntiAlias(true);
            p.setStyle(Paint.Style.FILL);
            p.setColor(pillBg);
            canvas.drawRoundRect(pillRect, radius, radius, p);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f, dp(0.75f)));
            p.setColor(dark ? 0x22FFFFFF : 0x1A000000);
            canvas.drawRoundRect(pillRect, radius, radius, p);

            float[] signal = null;
            if (previewMode == 1) {
                fillLineSignal(cfg.numBars);
                signal = buf;
            } else if (previewMode == 2) {
                fillSineSignal(cfg.numBars);
                signal = buf;
            }

            boolean forceAnim = previewMode == 2
                    || (previewMode == 1 && cfg.animatedGradient && cfg.gradOrient != VisualizerConfig.GRAD_BY_LEVEL);
            boolean drawAgain = viz.draw(canvas, this, pillRect, radius, density, signal, forceAnim, false);

            float playCx = left + dp(28);
            float playCy = (top + bottom) * 0.5f;
            float playR = dp(14);
            p.reset();
            p.setAntiAlias(true);
            p.setColor(dark ? 0xCCFFFFFF : 0xCC161616);
            p.setStyle(Paint.Style.FILL);
            canvas.drawCircle(playCx, playCy, playR, p);
            p.setColor(dark ? 0xFF1A1A1D : Color.WHITE);
            triPath.reset();
            triPath.moveTo(playCx - dp(3.5f), playCy - dp(5.5f));
            triPath.lineTo(playCx + dp(5.5f), playCy);
            triPath.lineTo(playCx - dp(3.5f), playCy + dp(5.5f));
            triPath.close();
            canvas.drawPath(triPath, p);

            p.setColor(dark ? 0x55FFFFFF : 0x44000000);
            float barX = playCx + playR + dp(12);
            canvas.drawRoundRect(barX, playCy - dp(7), Math.min(right - dp(64), barX + dp(128)), playCy - dp(1.5f), dp(3), dp(3), p);
            p.setColor(dark ? 0x33FFFFFF : 0x26000000);
            canvas.drawRoundRect(barX, playCy + dp(2), Math.min(right - dp(96), barX + dp(84)), playCy + dp(6.5f), dp(2.5f), dp(2.5f), p);

            if (previewMode == 0 && !RealtimeAudioAnalyzer.isPlaying() && cfg.idleMode == 0) {
                p.setColor(subInk);
                p.setTextSize(12f * activity.getResources().getDisplayMetrics().scaledDensity);
                p.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText(s("morphe_viz_preview_idle_hint", "Play a track"),
                        right - dp(16), playCy + dp(4), p);
            }

            if (running) {
                removeCallbacks(tick);
                if (drawAgain || previewMode == 2) {
                    postOnAnimation(tick);
                } else {
                    postDelayed(tick, 220L);
                }
            }
        }

        private void fillLineSignal(int n) {
            double clampedDeg = Math.max(-89.9, Math.min(89.9, previewAngle));
            double tan = Math.tan(Math.toRadians(clampedDeg));
            double vol = previewVolume * 2.0;
            for (int i = 0; i < n; i++) {
                double t = n > 1 ? (double) i / (n - 1) : 0.5;
                double v = ((t - 0.5) * tan + 0.5) * vol;
                buf[i] = (float) Math.max(0.0, Math.min(1.0, v));
            }
        }

        private void fillSineSignal(int n) {
            double nowSec = System.nanoTime() / 1e9;
            for (int i = 0; i < n; i++) {
                double v = 0.5 + 0.45 * Math.sin(3.0 * nowSec + ((double) i / Math.max(1, n)) * 2.0 * Math.PI);
                buf[i] = (float) Math.max(0.0, Math.min(1.0, v));
            }
        }
    }
}