package app.southstar21.extension.instagram.liquidglass;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The full screen editor of the navigation bar's look, one for the glass and one for the
 * Expressive bars ({@link GarageKind}). The real bar stands on a stage at the top, drawn from a
 * draft of the look; under it a row of icons picks what to change. Nothing is stored until Apply.
 */
final class Garage {
    static final int STAGE_DP = 200, RADIUS_DP = 26, SIDE_DP = 16;
    private static final int TOP_ROW_DP = 56, ACTION_DP = 52;

    final GarageKind kind;
    final Activity activity;
    final float density;
    final Fluid.Palette pal;
    final int accent;
    final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable onClose;
    private Runnable onClosing;
    private final RectF origin;

    /** The look being built, and the one on the bar; by setting key, switches as 0 or 1. */
    final Map<String, Integer> draft;
    Map<String, Integer> saved;
    private NavbarStyle draftStyle, savedStyle;

    private Dialog dialog;
    /** The window: the garage, and over it the welcome note the first time. */
    FrameLayout frame, root;
    private LinearLayout column;
    int insetLeft, insetTop, insetRight, insetBottom;
    boolean closing;

    FrameLayout stage;
    private FrameLayout zoomLayer;
    /** The draft's bar, and the bar as it is over its left part while comparing. */
    NavbarPreview preview;
    NavbarPreview yourBar;
    FrameLayout yourBarClip;
    private GarageCompare compare;
    private View compareButton, themeButton;

    final List<GarageItem.Category> categories;
    private LinearLayout categoryRow;
    private int category = -1;
    ScrollView scroll;
    private FrameLayout body;
    /** Bring what's on the page in line with the draft. */
    final List<Runnable> refreshers = new ArrayList<>();
    private View actionBar;
    private boolean actionShown;
    /** A finger is down: nothing on the page may move under it. */
    boolean touching;

    final GarageControls controls = new GarageControls(this);
    final GarageLooks looks = new GarageLooks(this);
    final GarageSheets sheets = new GarageSheets(this);
    final GarageWelcome welcomeNote = new GarageWelcome(this);

    private Garage(GarageKind kind, Activity activity, View from, Runnable onClose) {
        this.kind = kind;
        this.activity = activity;
        this.onClose = onClose;
        density = activity.getResources().getDisplayMetrics().density;
        pal = Fluid.Palette.of(activity);
        accent = pal.accent;
        if (from != null && from.isAttachedToWindow()) {
            int[] at = new int[2];
            from.getLocationOnScreen(at);
            origin = new RectF(at[0], at[1], at[0] + from.getWidth(), at[1] + from.getHeight());
        } else {
            origin = null;
        }
        saved = kind.stored();
        draft = new HashMap<>(saved);
        categories = kind.expressive ? GarageItem.expressive() : GarageItem.glass();
    }

    // region Opening

    /** Opens the garage for {@code focus}, on it; with none, for the bar as it is now. */
    static void open(Activity activity, View from, Runnable onClose, Setting focus) {
        GarageKind kind = focus == null ? GarageKind.now()
                : GarageKind.expressiveSettings().contains(focus) ? GarageKind.EXPRESSIVE : GarageKind.GLASS;
        Garage garage = new Garage(kind, activity, from, onClose);
        garage.show();
        if (focus != null) garage.reveal(focus);
    }

    /**
     * Opens the garage out of {@code from}, the card that shows the bar.
     *
     * @param onClosing runs as it starts to close, e.g. to bring the page under it up to date
     */
    static void openFrom(Activity activity, View from, Runnable onClosing) {
        Garage garage = new Garage(GarageKind.now(), activity, from, null);
        garage.onClosing = onClosing;
        garage.show();
    }

    /** Opens the glass garage with a build in it as the draft, e.g. a community theme to try. */
    static void openWithBuild(Activity activity, String name, String code, Runnable onClose) {
        Map<String, Integer> values;
        try {
            values = BuildCode.decode(code);
        } catch (BuildCode.BadCode e) {
            // Say why rather than do nothing at all.
            android.widget.Toast.makeText(activity, e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            if (onClose != null) onClose.run();
            return;
        }
        Garage garage = new Garage(GarageKind.GLASS, activity, null, onClose);
        garage.show();
        garage.handler.postDelayed(() -> garage.looks.load(name, garage.loadable(values)), 420);
    }

    private void reveal(Setting setting) {
        for (int c = 0; c < categories.size(); c++) {
            for (GarageItem item : categories.get(c).items) {
                if (item.setting != setting || !item.isShown(this)) continue;
                showCategory(c, false);
                handler.postDelayed(() -> controls.flash(item), 500);
                return;
            }
        }
    }

    // endregion

    // region The draft

    /** The draft's look, for the stage. */
    NavbarStyle draftStyle() {
        if (draftStyle == null) draftStyle = kind.style(draft);
        return draftStyle;
    }

    /** The bar as it is. */
    NavbarStyle savedStyle() {
        if (savedStyle == null) savedStyle = kind.style(saved);
        return savedStyle;
    }

    int value(Setting setting) {
        Integer v = draft.get(setting.key);
        return v != null ? v : 0;
    }

    void set(Setting setting, int value) {
        Integer old = draft.get(setting.key);
        if (old != null && old == value) return;
        draft.put(setting.key, value);
        changed();
    }

    void setAll(Map<String, Integer> values) {
        // A look leaves the Custom color alone.
        String customKey = kind.colors().customKey();
        Integer custom = draft.get(customKey);
        draft.clear();
        draft.putAll(values);
        if (custom != null && !values.containsKey(customKey)) draft.put(customKey, custom);
        changed();
    }

    /** {@code values} over the draft: what a code leaves out stays as it is. */
    Map<String, Integer> loadable(Map<String, Integer> values) {
        Map<String, Integer> merged = new HashMap<>(draft);
        merged.putAll(kind.known(values));
        return merged;
    }

    private boolean refreshPending;
    private final Choreographer.FrameCallback refreshFrame = t -> {
        refreshPending = false;
        refresh();
    };

    /** The draft changed: the page follows on the next frame, once however many changes come. */
    void changed() {
        draftStyle = null;
        preview.studioChanged();
        if (refreshPending) return;
        refreshPending = true;
        Choreographer.getInstance().postFrameCallback(refreshFrame);
    }

    int changes() {
        return kind.changes(draft, saved);
    }

    String format(Setting setting, int v) {
        if (setting instanceof IntSetting) {
            String unit = ((IntSetting) setting).unit;
            return v + ("%".equals(unit) ? "%" : " " + app.southstar21.extension.instagram.menu.SettingsMenu.unitWord(unit));
        }
        if (setting instanceof ChoiceSetting) {
            String[] labels = ((ChoiceSetting) setting).labels;
            return Tr.t(labels[Math.max(0, Math.min(labels.length - 1, v))]);
        }
        return Tr.t(v != 0 ? "On" : "Off");
    }

    void refresh() {
        for (Runnable r : new ArrayList<>(refreshers)) r.run();
        fitCategories();
        boolean changed = changes() > 0;
        showActions(changed);
        if (!changed && compare.on()) compare.set(false);
        fade(compareButton, changed);
    }

    // endregion

    // region Window

    private void show() {
        dialog = new Dialog(activity, pal.dark ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar) {
            @Override
            public void onBackPressed() {
                if (welcomeNote.welcome != null) welcomeNote.dismissWelcome();
                else requestClose();
            }

            // A touch anywhere but the value being typed finishes typing it.
            @Override
            public boolean dispatchTouchEvent(MotionEvent ev) {
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) touching = true;
                View typing = getCurrentFocus();
                if (action == MotionEvent.ACTION_DOWN && typing instanceof EditText) {
                    int[] at = new int[2];
                    typing.getLocationOnScreen(at);
                    float x = ev.getRawX(), y = ev.getRawY();
                    if (x < at[0] || x > at[0] + typing.getWidth() || y < at[1] || y > at[1] + typing.getHeight()) {
                        typing.clearFocus();
                    }
                }
                boolean handled = super.dispatchTouchEvent(ev);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    touching = false;
                    // What waited for the finger to go: a line about a setting that hides another.
                    if (!closing) refresh();
                }
                return handled;
            }
        };
        root = new FrameLayout(activity);
        root.setBackgroundColor(pal.bg);
        // Holds focus itself, so a typed value letting go of it doesn't hand it to the next one.
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);
        // Focused out of touch mode (a hardware key), Android would grey the whole page.
        root.setDefaultFocusHighlightEnabled(false);

        column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(header(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(TOP_ROW_DP)));
        int tall = activity.getResources().getDisplayMetrics().heightPixels;
        LinearLayout.LayoutParams stageLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.min(dp(STAGE_DP), Math.max(dp(140), Math.round(tall * 0.3f))));
        stageLp.setMargins(dp(SIDE_DP), dp(4), dp(SIDE_DP), 0);
        column.addView(stage(), stageLp);
        column.addView(categories(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll = new ScrollView(activity) {
            @Override
            protected float getBottomFadingEdgeStrength() {
                // It would fade above the room left for Apply, in the middle of the settings.
                return 0f;
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setClipToPadding(false);
        // The settings go away under the icons softly.
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(dp(16));
        body = new FrameLayout(activity);
        scroll.addView(body, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        actionBar = actions();
        root.addView(actionBar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            applyInsets(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        frame = new FrameLayout(activity);
        frame.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        Fluid.mirrorText(frame);
        dialog.setContentView(Dims.inMenuDirection(frame));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setWindowAnimations(0);
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | (pal.dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
            // Typing a value: the settings end above the keyboard, the stage stays where it is.
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        dialog.setOnDismissListener(d -> {
            uncoverMenu();
            Choreographer.getInstance().removeFrameCallback(refreshFrame);
            handler.removeCallbacksAndMessages(null);
            if (onClose != null) onClose.run();
        });
        showCategory(0, false);
        refresh();
        root.setAlpha(0f);
        dialog.show();
        root.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                root.getViewTreeObserver().removeOnPreDrawListener(this);
                animateOpen(true, () -> {
                    // Grown over the whole screen: the stages under it pause.
                    if (!closing && covered == null) covered = NavbarPreview.cover(root);
                    handler.postDelayed(welcomeNote::maybeWelcome, 450);
                });
                return true;
            }
        });
    }

    private void applyInsets(int left, int top, int right, int bottom) {
        insetLeft = left;
        insetTop = top;
        insetRight = right;
        insetBottom = bottom;
        column.setPadding(left, top, right, 0);
        boolean keyboard = bottom > dp(160);
        // Up with the keyboard, the buttons would only be over the value being typed.
        actionBar.setVisibility(keyboard ? View.INVISIBLE : View.VISIBLE);
        actionBar.setPadding(left + dp(SIDE_DP), dp(8), right + dp(SIDE_DP), bottom + dp(14));
        scroll.setPadding(0, 0, 0, bottom + dp(keyboard ? 12 : ACTION_DP + 14 + 24));
    }

    /** Grows the garage out of the card that opened it, or shrinks it back in. */
    private void animateOpen(boolean open, Runnable end) {
        float w = root.getWidth(), h = root.getHeight();
        RectF from = new RectF();
        if (origin != null && w > 0) {
            int[] at = new int[2];
            ((View) root.getParent()).getLocationOnScreen(at);
            from.set(origin);
            from.offset(-at[0], -at[1]);
        } else {
            from.set(w * 0.1f, h * 0.3f, w * 0.9f, h * 0.6f);
        }
        ValueAnimator animator = ValueAnimator.ofFloat(open ? 0f : 1f, open ? 1f : 0f);
        animator.setDuration(open ? 480 : 380);
        animator.setInterpolator(open ? Motion.SPRING : Motion.EASE);
        animator.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            float left = from.left + (0 - from.left) * f, top = from.top + (0 - from.top) * f;
            float right = from.right + (w - from.right) * f, bottom = from.bottom + (h - from.bottom) * f;
            float scale = (right - left) / w;
            float clipH = (bottom - top) / Math.max(0.01f, scale);
            float radius = (20 * density + 18 * density * Math.min(1f, f)) * (f > 0.9f ? Math.max(0f, (1f - f) / 0.1f) : 1f);
            root.setPivotX(0);
            root.setPivotY(0);
            root.setScaleX(scale);
            root.setScaleY(scale);
            root.setTranslationX(left);
            root.setTranslationY(top);
            root.setAlpha(Math.min(1f, Math.max(0f, f / 0.2f)));
            boolean full = f >= 1f;
            root.setClipToOutline(!full);
            int clip = Math.round(Math.min(h, clipH));
            float r = radius / Math.max(0.01f, scale);
            root.setOutlineProvider(full ? ViewOutlineProvider.BACKGROUND : new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), clip, r);
                }
            });
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (end != null) end.run();
            }
        });
        animator.start();
    }

    private void close() {
        if (closing) return;
        closing = true;
        preview.carryOut();
        // What's under the garage shows again as it shrinks away.
        uncoverMenu();
        if (onClosing != null) onClosing.run();
        setFocus(null);
        animateOpen(false, () -> {
            if (dialog.isShowing()) dialog.dismiss();
        });
    }

    /** The stages under the garage, paused while it covers them (see NavbarPreview#cover). */
    private Object covered;

    private void uncoverMenu() {
        if (covered == null) return;
        NavbarPreview.uncover(covered);
        covered = null;
    }

    /** Closes, first asking what to do with changes that aren't on the bar yet. */
    private void requestClose() {
        if (changes() == 0) {
            close();
            return;
        }
        LinearLayout card = sheets.open("Apply your changes?", false);
        card.addView(sheets.words("They aren't on your bar yet."));
        TextView apply = Fluid.cardButton(activity, pal, "Apply", true, () -> {
            sheets.close();
            apply();
            close();
        });
        LinearLayout.LayoutParams applyLp = sheets.below(18);
        applyLp.height = dp(ACTION_DP);
        card.addView(apply, applyLp);
        TextView discard = Fluid.cardButton(activity, pal, "Discard", false, () -> {
            sheets.close();
            close();
        });
        discard.setTextColor(pal.danger);
        card.addView(sheets.pair(discard, Fluid.cardButton(activity, pal, "Keep editing", false, sheets::close)), sheets.below(10));
    }

    // endregion

    // region Top and stage

    private View header() {
        FrameLayout row = new FrameLayout(activity);
        row.setPadding(dp(14), 0, dp(14), 0);
        row.addView(Fluid.roundButton(activity, pal, Fluid.Icon.BACK,
                        Tr.f("Back to %s", Tr.t(LiquidGlassNavBarPatch.SETTINGS.title)), this::requestClose),
                new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));
        TextView title = Fluid.text(activity, kind.title, 19, pal.text, Fluid.BOLD);
        title.setSingleLine(true);
        title.setGravity(Gravity.CENTER);
        // The welcome note again, for anyone who skipped it.
        title.setContentDescription(Tr.f("%s. Shows what's in it.", Tr.t(kind.title)));
        title.setOnClickListener(v -> {
            if (welcomeNote.welcome == null) welcomeNote.showWelcome();
        });
        Fluid.press(title);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44),
                Gravity.CENTER);
        titleLp.setMargins(dp(52), 0, dp(52), 0);
        row.addView(title, titleLp);
        FrameLayout share = new FrameLayout(activity);
        Fluid.floatingDisc(activity, pal, share);
        share.addView(new GarageGlyph(activity, "share", pal.icon), new FrameLayout.LayoutParams(dp(21), dp(21), Gravity.CENTER));
        share.setContentDescription(Tr.t("Share this look"));
        share.setOnClickListener(v -> {
            tick(v);
            looks.shareDraft();
        });
        Fluid.press(share, 0.9f, 0.84f);
        row.addView(share, new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.END | Gravity.CENTER_VERTICAL));
        return row;
    }

    /** What the bar stands on: the silk, and for the glass one with something to blur and bend. */
    void picture(java.util.function.Consumer<Bitmap> then) {
        if (kind.expressive) new StylePicture().get(then);
        else StylePicture.detailed(then);
    }

    private static Bitmap plain(int color) {
        Bitmap one = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888);
        one.eraseColor(color);
        return one;
    }

    private View stage() {
        stage = new FrameLayout(activity);
        stage.setClipToOutline(true);
        stage.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), RADIUS_DP * density);
            }
        });
        Bitmap now = kind.expressive ? StylePicture.last() : StylePicture.detailedNow();
        if (now == null) now = StylePicture.last();
        preview = NavbarPreview.garage(activity, this::draftStyle,
                now != null ? now : plain(pal.dark ? SystemColors.PREVIEW_DARK : 0xFFE3E5EC));
        // The stage has its own corners.
        preview.setClipToOutline(false);
        Bitmap first = now;
        picture(bitmap -> {
            if (bitmap != first && !closing) preview.setPicture(bitmap);
        });
        // Zooms for a close-up. Touches on it reach your bar too, so a press shows on both.
        zoomLayer = new FrameLayout(activity) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent e) {
                if (compare.on()) {
                    MotionEvent copy = MotionEvent.obtain(e);
                    yourBar.dispatchTouchEvent(copy);
                    copy.recycle();
                }
                return super.dispatchTouchEvent(e);
            }
        };
        FrameLayout.LayoutParams full = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        zoomLayer.addView(preview, full);
        yourBar = NavbarPreview.twinOf(activity, preview, this::savedStyle);
        yourBar.setClipToOutline(false);
        yourBar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        yourBarClip = new FrameLayout(activity) {
            private final android.graphics.Matrix toLayer = new android.graphics.Matrix();
            private final float[] at = new float[2];

            @Override
            protected void dispatchDraw(Canvas canvas) {
                // The line is on the stage; this is inside the zoomed layer.
                zoomLayer.getMatrix().invert(toLayer);
                at[0] = compare.lineX();
                at[1] = 0f;
                toLayer.mapPoints(at);
                int save = canvas.save();
                canvas.clipRect(0f, 0f, at[0], getHeight());
                super.dispatchDraw(canvas);
                canvas.restoreToCount(save);
            }

            @Override
            public boolean dispatchTouchEvent(MotionEvent e) {
                // The stage under it takes the touch; the zoom layer hands your bar a copy.
                return false;
            }
        };
        yourBarClip.addView(yourBar, new FrameLayout.LayoutParams(full));
        yourBarClip.setVisibility(View.GONE);
        zoomLayer.addView(yourBarClip, new FrameLayout.LayoutParams(full));
        stage.addView(zoomLayer, new FrameLayout.LayoutParams(full));
        preview.garageTheme(pal.dark);
        compare = new GarageCompare(this);
        stage.addView(compare, new FrameLayout.LayoutParams(full));

        LinearLayout tools = new LinearLayout(activity);
        compareButton = stageButton(new GarageGlyph(activity, "compare", Color.WHITE), v -> compare.set(!compare.on()));
        compareButton.setContentDescription(Tr.t("Compare with your bar"));
        compareButton.setVisibility(View.GONE);
        tools.addView(compareButton);
        ImageView moon = new ImageView(activity);
        moon.setImageDrawable(new GarageGlyph.HalfMoon(Color.WHITE));
        moon.setRotation(pal.dark ? 0f : 180f);
        themeButton = stageButton(moon, v -> setTheme(!preview.isDark()));
        tools.addView(themeButton);
        nameThemeButton();
        FrameLayout.LayoutParams toolsLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        toolsLp.setMargins(0, dp(6), 0, 0);
        toolsLp.setMarginEnd(dp(6));
        stage.addView(tools, toolsLp);
        return stage;
    }

    /** A small dark disc on the picture, 44dp to the finger. */
    private View stageButton(View icon, View.OnClickListener action) {
        FrameLayout b = new FrameLayout(activity);
        View disc = new View(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0x73000000);
        disc.setBackground(bg);
        b.addView(disc, new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.CENTER));
        b.addView(icon, new FrameLayout.LayoutParams(dp(19), dp(19), Gravity.CENTER));
        b.setOnClickListener(v -> {
            tick(v);
            action.onClick(v);
        });
        Fluid.press(b, 0.9f, 0.9f);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        return b;
    }

    private void nameThemeButton() {
        themeButton.setContentDescription(Tr.t(preview.isDark() ? "Bar in dark mode. Switches to light."
                : "Bar in light mode. Switches to dark."));
    }

    private void setTheme(boolean dark) {
        if (preview.isDark() == dark) return;
        preview.garageTheme(dark);
        ((ViewGroup) themeButton).getChildAt(1).animate().rotation(dark ? 0f : 180f).setDuration(420)
                .setInterpolator(Motion.SPRING).start();
        nameThemeButton();
    }

    private static void fade(View view, boolean shown) {
        if (shown == (view.getVisibility() == View.VISIBLE)) return;
        view.setVisibility(shown ? View.VISIBLE : View.GONE);
        if (!shown) return;
        view.setAlpha(0f);
        view.animate().alpha(1f).setDuration(Motion.SHORT).start();
    }

    // endregion

    // region What the stage does while a setting is touched

    private GarageItem focus;
    private final Runnable unfocus = () -> setFocus(null);
    private int hops;
    private final Runnable hop = new Runnable() {
        @Override
        public void run() {
            // Between two tabs with one in the middle, so there's some way to go.
            preview.selectTab(preview.demoTab(hops++ % 2 == 0 ? 3 : 1));
            handler.postDelayed(this, 950);
        }
    };

    void setFocus(GarageItem item) {
        handler.removeCallbacks(unfocus);
        if (item == focus) return;
        focus = item;
        int act = item == null ? GarageItem.PLAIN : item.act;
        if (item != null && item.dark != null) setTheme(item.dark);
        preview.garageGlide(act == GarageItem.PRESS);
        handler.removeCallbacks(hop);
        if (act == GarageItem.HOP) handler.postDelayed(hop, 250);
        zoom(act == GarageItem.LEFT_END ? -1 : act == GarageItem.RIGHT_END ? 1 : 0);
    }

    /** Let go of: the stage goes on for a moment. */
    void releaseFocus() {
        handler.removeCallbacks(unfocus);
        handler.postDelayed(unfocus, focus != null && focus.act >= GarageItem.PRESS ? 3000 : 1500);
    }

    private int zoomOn;

    /** Zooms in on one end of the bar ({@code side} -1 left, 1 right), where glass bends the most; 0 back out. */
    private void zoom(int side) {
        if (side == zoomOn) return;
        zoomOn = side;
        float s = 1f, tx = 0f, ty = 0f;
        if (side != 0 && preview.getWidth() > 0) {
            NavbarStyle look = draftStyle();
            float w = preview.getWidth(), h = preview.getHeight();
            float bar = look.heightDp * density, edge = Math.max(look.sideMarginDp * density, (w - 520 * density) / 2f);
            s = Math.max(1.3f, Math.min(2.4f, (h - 24 * density) / bar));
            // The end's tip a little in from the stage's edge, the bar centered top to bottom.
            tx = side > 0 ? (w - 18 * density) - (w - edge) * s : 18 * density - edge * s;
            ty = h / 2f - (h - look.bottomGapDp * density - bar / 2f) * s;
        }
        zoomLayer.setPivotX(0f);
        zoomLayer.setPivotY(0f);
        zoomLayer.animate().cancel();
        zoomLayer.animate().scaleX(s).scaleY(s).translationX(tx).translationY(ty)
                .setDuration(Motion.LONG).setInterpolator(Motion.EASE)
                .setUpdateListener(a -> yourBarClip.invalidate()).start();
    }

    // endregion

    // region Categories

    private View categories() {
        android.widget.HorizontalScrollView strip = new android.widget.HorizontalScrollView(activity);
        strip.setHorizontalScrollBarEnabled(false);
        strip.setOverScrollMode(View.OVER_SCROLL_NEVER);
        strip.setFillViewport(true);
        categoryRow = new LinearLayout(activity);
        categoryRow.setPadding(dp(8), dp(12), dp(8), dp(8));
        for (int i = 0; i < categories.size(); i++) {
            GarageItem.Category c = categories.get(i);
            int index = i;
            GarageTab tab = new GarageTab(this, Tr.t(c.name), c.icon);
            tab.setOnClickListener(v -> {
                if (index == category) return;
                tick(v);
                showCategory(index, true);
            });
            categoryRow.addView(tab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        strip.addView(categoryRow, new android.widget.HorizontalScrollView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return strip;
    }

    /** Only the categories with something in them for this bar. */
    private void fitCategories() {
        for (int i = 0; i < categories.size(); i++) {
            boolean any = categories.get(i).items.isEmpty();
            for (GarageItem item : categories.get(i).items) any |= item.isShown(this);
            int visible = any ? View.VISIBLE : View.GONE;
            View tab = categoryRow.getChildAt(i);
            if (tab.getVisibility() != visible) tab.setVisibility(visible);
            // A look loaded with another bar took the open category's settings away.
            if (!any && i == category) handler.post(() -> showCategory(0, true));
        }
    }

    void showCategory(int index, boolean animate) {
        category = index;
        setFocus(null);
        for (int i = 0; i < categoryRow.getChildCount(); i++) ((GarageTab) categoryRow.getChildAt(i)).choose(i == index, animate);
        rebuild(animate);
        scroll.scrollTo(0, 0);
        View tab = categoryRow.getChildAt(index);
        categoryRow.post(() -> ((android.widget.HorizontalScrollView) categoryRow.getParent())
                .requestChildRectangleOnScreen(categoryRow, new android.graphics.Rect(tab.getLeft(), 0, tab.getRight(), 1), !animate));
    }

    /** Builds the open category again, e.g. after a look was saved. */
    void rebuild(boolean animate) {
        refreshers.clear();
        body.removeAllViews();
        GarageItem.Category open = categories.get(category);
        View view = open.items.isEmpty() ? looks.page() : controls.page(open);
        body.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        for (Runnable r : refreshers) r.run();
        if (!animate) return;
        view.setAlpha(0f);
        view.setTranslationY(dp(10));
        view.animate().alpha(1f).translationY(0f).setDuration(Motion.BASE).setInterpolator(Motion.EASE).start();
    }

    /** Whether the looks are open. */
    boolean onLooks() {
        return categories.get(category).items.isEmpty();
    }

    // endregion

    // region Apply

    /** Discard and Apply, up from below while the draft isn't what's on the bar. */
    private View actions() {
        FrameLayout holder = new FrameLayout(activity);
        holder.setClipToPadding(false);
        holder.setClipChildren(false);
        // The settings fade out under it.
        holder.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{pal.bg, pal.bg, pal.bg, pal.bg & 0x00FFFFFF}));
        LinearLayout row = new LinearLayout(activity);
        TextView discard = Fluid.button(activity, pal, "Discard", false, this::discard);
        row.addView(discard, new LinearLayout.LayoutParams(0, dp(ACTION_DP), 1f));
        TextView apply = Fluid.button(activity, pal, "Apply", true, this::apply);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(ACTION_DP), 1.6f);
        lp.setMarginStart(dp(10));
        row.addView(apply, lp);
        holder.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        holder.setAlpha(0f);
        holder.setTranslationY(dp(90));
        return holder;
    }

    private void showActions(boolean shown) {
        if (shown == actionShown) return;
        actionShown = shown;
        actionBar.setImportantForAccessibility(shown ? View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
                : View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        actionBar.animate().translationY(shown ? 0f : actionBar.getHeight() + dp(20)).alpha(shown ? 1f : 0f)
                .setDuration(shown ? 380 : 220).setInterpolator(shown ? Motion.SPRING : Motion.EASE).start();
    }

    /** Back to what's on the bar, with a few seconds to change one's mind. */
    private void discard() {
        Map<String, Integer> before = new HashMap<>(draft);
        setAll(saved);
        toast("Back to your bar", () -> setAll(before));
    }

    /** Stores the draft on the bar, with a few seconds to undo it. */
    void apply() {
        if (changes() == 0) return;
        Map<String, Integer> before = saved;
        kind.store(draft);
        setSaved(new HashMap<>(draft));
        root.performHapticFeedback(Build.VERSION.SDK_INT >= 30
                ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.CLOCK_TICK);
        toast(kind.note() != null ? "Applied, for when it's your bar" : "Applied to your bar", () -> {
            kind.store(before);
            setSaved(before);
        });
    }

    private void setSaved(Map<String, Integer> values) {
        saved = values;
        savedStyle = null;
        yourBar.studioChanged();
        refresh();
    }

    private View toast;

    void toast(String message, Runnable undo) {
        if (toast != null) root.removeView(toast);
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(Fluid.card(activity, pal, 24));
        bar.setPaddingRelative(dp(18), dp(4), dp(6), dp(4));
        bar.setElevation(dp(10));
        bar.addView(Fluid.text(activity, message, 15, pal.text, Fluid.REGULAR),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView back = Fluid.text(activity, "Undo", 15, pal.accentInk, Fluid.BOLD);
        back.setPadding(dp(14), dp(13), dp(14), dp(13));
        Fluid.press(back);
        bar.addView(back);
        // At the bottom, or over the buttons while they're there.
        toast = bar;
        raiseToast(bar);
        Runnable hide = () -> {
            if (toast != bar) return;
            bar.animate().translationY(dp(40)).alpha(0f).setDuration(200).withEndAction(() -> root.removeView(bar)).start();
            toast = null;
        };
        back.setOnClickListener(v -> {
            undo.run();
            hide.run();
        });
        // Said out loud for TalkBack, and up as long as the user asked Android to keep such notes.
        bar.announceForAccessibility(Tr.t(message));
        long showFor = 4000;
        android.view.accessibility.AccessibilityManager a11y = (android.view.accessibility.AccessibilityManager)
                activity.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE);
        if (a11y != null && Build.VERSION.SDK_INT >= 29) {
            showFor = a11y.getRecommendedTimeoutMillis(4000,
                    android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
                            | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS);
        }
        handler.postDelayed(hide, showFor);
    }

    private void raiseToast(View bar) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        int lift = changes() > 0 ? ACTION_DP + 14 + 12 : 14;
        lp.setMargins(dp(SIDE_DP) + insetLeft, 0, dp(SIDE_DP) + insetRight, insetBottom + dp(lift));
        root.addView(bar, lp);
        bar.setTranslationY(dp(60));
        bar.animate().translationY(0f).setDuration(380).setInterpolator(Motion.SPRING).start();
    }

    // endregion

    void hideKeyboard(View view) {
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    static Drawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    static void tick(View view) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    int dp(float value) {
        return Dims.dp(density, value);
    }
}
