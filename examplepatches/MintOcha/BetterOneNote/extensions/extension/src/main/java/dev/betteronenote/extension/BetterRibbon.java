package dev.betteronenote.extension;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public final class BetterRibbon implements BetterPageBridge.FormatListener, BetterPageBridge.SyncListener {
    private static final int MODE_HOME = 0;
    private static final int MODE_INSERT = 1;
    private static final int MODE_DRAW = 2;
    private static final int MODE_VIEW = 3;
    private static final int MODE_TABLE = 4;

    private static final String[] MODE_TITLES = {"Home", "Insert", "Draw", "View", "Table"};

    private static volatile BetterRibbon activeInstance;

    private final Activity activity;
    private final FrameLayout rootContent;
    private final ViewGroup toolbar;
    private final ViewGroup canvasLayout;
    private final View nativeTabs;
    private final View nativeRibbon;
    private final ViewGroup originalParent;
    private final ViewGroup.LayoutParams originalLayoutParams;
    private final int originalIndex;

    // 1. Centered Liquid Glass tab capsule + live Sync Status button inside OneNote's Top Toolbar
    private final LinearLayout topBarCluster;
    private final LinearLayout tabCapsule;
    private final Button[] tabButtons = new Button[MODE_TITLES.length];
    private final Button collapseBtn;
    private final Button toolbarSyncBtn;
    private ObjectAnimator syncSpinAnimator;

    // 2. Truly floating Liquid Glass tool pill overlaid at top-center of canvasLayout (ZERO solid gutter bar!)
    private final FrameLayout toolPillCard;
    private final FrameLayout hiddenNativeHost;
    private final HorizontalScrollView customToolScroll;

    private View boldBtn, italicBtn, underlineBtn, strikeBtn, bulletBtn, numberBtn, bordersBtn;
    private Button fontSizeBtn, fontColorBtn, highlightBtn;
    private View lastNativeAnchor;

    // Unlimited custom pens & highlighters + Eraser / Lasso / Shapes
    private final List<PenPresets.Preset> presets;
    private final List<Button> drawPresetBtns = new ArrayList<>();
    private Button eraserBtn, lassoBtn, shapesBtn;
    // >= 0: preset index, otherwise TOOL_ERASER / TOOL_LASSO / TOOL_SHAPES
    private int selectedDrawTool = 0;

    private PopupWindow activePopup;
    private int activeMode = MODE_HOME;
    private int lastTappedMode = -1;
    private long lastTapTime = 0L;
    private boolean collapsed;
    private boolean attached = false;

    // Dirty-state caches so onGlobalLayout does ZERO allocations or invalidations when unchanged
    private int cachedTabMode = -1;
    private boolean cachedTabInTable = false;
    private boolean cachedTabDark = false;
    private boolean cachedTabInitialized = false;
    private boolean cachedVisCollapsed = false;
    private boolean cachedVisDark = false;
    private boolean cachedVisInitialized = false;
    private int cachedThemeVersion = -1;
    private int cachedSyncState = -1;
    private boolean cachedSyncDark = false;
    private int cachedCanvasLeft = Integer.MIN_VALUE;
    private int cachedCanvasTop = Integer.MIN_VALUE;
    private int cachedCanvasW = -1;
    private int cachedPillW = -1;
    private boolean wasShowing = false;
    private boolean pillPositionDirty = true;

    public static boolean isDrawModeActive() {
        BetterRibbon r = activeInstance;
        return r != null && r.attached && r.activeMode == MODE_DRAW;
    }

    public static BetterRibbon tryCreate(Activity activity) {
        View content = activity.findViewById(android.R.id.content);
        View tb = byName(activity, "toolbar");
        View canvas = byName(activity, "canvasLayout");
        View tabs = byName(activity, "ribbontablayout");
        View ribbon = byName(activity, "tabletRibbon");
        if (!(content instanceof FrameLayout) || !(canvas instanceof ViewGroup) || tabs == null || ribbon == null || !(ribbon.getParent() instanceof ViewGroup)) {
            return null;
        }
        return new BetterRibbon(activity, (FrameLayout) content, tb instanceof ViewGroup ? (ViewGroup) tb : null, (ViewGroup) canvas, tabs, ribbon);
    }

    private BetterRibbon(Activity activity, FrameLayout rootContent, ViewGroup toolbar, ViewGroup canvasLayout, View nativeTabs, View nativeRibbon) {
        this.activity = activity;
        this.rootContent = rootContent;
        this.toolbar = toolbar;
        this.canvasLayout = canvasLayout;
        this.nativeTabs = nativeTabs;
        this.nativeRibbon = nativeRibbon;
        this.originalParent = (ViewGroup) nativeRibbon.getParent();
        this.originalLayoutParams = nativeRibbon.getLayoutParams();
        this.originalIndex = originalParent.indexOfChild(nativeRibbon);
        this.collapsed = BetterSettings.ribbonCollapsed();
        this.presets = PenPresets.load(activity);

        // --- 1. Centered Liquid Glass Tab Capsule (clean: Home | Insert | Draw | View | (Table) | ▴) ---
        this.topBarCluster = new LinearLayout(activity);
        this.topBarCluster.setTag(BetterChrome.TAG_CUSTOM_TOOLBAR_VIEW);
        this.topBarCluster.setOrientation(LinearLayout.HORIZONTAL);
        this.topBarCluster.setGravity(Gravity.CENTER_VERTICAL);

        this.tabCapsule = new LinearLayout(activity);
        this.tabCapsule.setOrientation(LinearLayout.HORIZONTAL);
        this.tabCapsule.setGravity(Gravity.CENTER_VERTICAL);
        this.tabCapsule.setPadding(dp(4), dp(3), dp(4), dp(3));
        this.tabCapsule.setElevation(dp(2));

        for (int i = 0; i < MODE_TITLES.length; i++) {
            final int idx = i;
            Button b = makeTabButton(MODE_TITLES[i]);
            b.setOnClickListener(v -> onModeClicked(idx));
            tabButtons[i] = b;
            tabCapsule.addView(b, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30)));
        }

        addMiniDivider(this.tabCapsule);

        this.collapseBtn = makeGlassIconBtn(
            "Collapse ribbon",
            collapsed ? GlassIcons.Kind.CHEVRON_DOWN : GlassIcons.Kind.CHEVRON_UP,
            15
        );
        this.collapseBtn.setOnClickListener(v -> {
            collapsed = !collapsed;
            BetterSettings.setRibbonCollapsed(collapsed);
            pillPositionDirty = true;
            updateToolVisibility();
            positionFloatingToolPill();
        });
        this.tabCapsule.addView(this.collapseBtn, new LinearLayout.LayoutParams(dp(30), dp(30)));

        this.topBarCluster.addView(this.tabCapsule, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));

        // Live Sync Status button placed cleanly to the left of Search in Toolbar
        this.toolbarSyncBtn = makeToolbarSyncBtn();
        this.toolbarSyncBtn.setTag(BetterChrome.TAG_CUSTOM_TOOLBAR_VIEW);
        this.toolbarSyncBtn.setOnClickListener(v -> {
            dismissPopup();
            activePopup = SyncStatusPopup.show(activity, v);
        });

        // --- 2. Truly Floating Liquid Glass Tool Pill (ZERO solid gutter bar behind it!) ---
        this.hiddenNativeHost = new FrameLayout(activity);
        this.hiddenNativeHost.setAlpha(0f);
        this.hiddenNativeHost.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        this.toolPillCard = new FrameLayout(activity);
        this.toolPillCard.setPadding(dp(10), dp(3), dp(10), dp(3));
        this.toolPillCard.setElevation(dp(8));

        this.customToolScroll = new HorizontalScrollView(activity);
        this.customToolScroll.setHorizontalScrollBarEnabled(false);
        this.customToolScroll.setFillViewport(false);
        this.customToolScroll.setClipChildren(false);
        this.customToolScroll.setClipToPadding(false);

        FrameLayout.LayoutParams customWrapLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        customWrapLp.gravity = Gravity.CENTER_VERTICAL;
        this.toolPillCard.addView(this.customToolScroll, customWrapLp);

        applyTheme();
        updateSyncIcon(BetterPageBridge.getSyncState());
        BetterPageBridge.addListener(this);
        BetterPageBridge.addSyncListener(this);
    }

    public void update() {
        BetterChrome.applyChrome(activity);

        boolean shouldShow = canvasLayout.getWidth() >= dp(360)
            && canvasLayout.isShown()
            && nativeRibbon.getVisibility() == View.VISIBLE;

        if (!shouldShow) {
            wasShowing = false;
            if (attached) {
                if (topBarCluster.getVisibility() != View.GONE) topBarCluster.setVisibility(View.GONE);
                if (toolbarSyncBtn.getVisibility() != View.GONE) toolbarSyncBtn.setVisibility(View.GONE);
                if (toolPillCard.getVisibility() != View.GONE) toolPillCard.setVisibility(View.GONE);
            }
            return;
        }

        if (!attached && nativeRibbon.getParent() == originalParent) {
            originalParent.removeView(nativeRibbon);
            hiddenNativeHost.addView(nativeRibbon, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            rootContent.addView(hiddenNativeHost, new FrameLayout.LayoutParams(1, 1));

            if (toolbar != null) {
                toolbar.addView(topBarCluster, makeToolbarParams(toolbar, ViewGroup.LayoutParams.WRAP_CONTENT, dp(36), Gravity.CENTER));
                toolbar.addView(toolbarSyncBtn, makeToolbarParams(toolbar, dp(42), dp(42), Gravity.END | Gravity.CENTER_VERTICAL));
            }
            rootContent.addView(toolPillCard, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)));
            attached = true;
            wasShowing = true;
            activeInstance = this;
            selectNativeTab(MODE_HOME);
            BetterPageBridge.refreshNativeSyncState(activity);
            rebuildToolRow(false);
            pillPositionDirty = true;
        }

        if (!attached) return;
        if (!wasShowing) {
            wasShowing = true;
            // Re-sync hidden native tab when returning to a page (OneNote's ribbon resets to Insert).
            selectNativeTab(activeMode <= MODE_VIEW ? activeMode : MODE_HOME);
            BetterPageBridge.refreshNativeSyncState(activity);
        }
        if (nativeTabs.getVisibility() != View.GONE) {
            nativeTabs.setVisibility(View.GONE);
        }
        if (topBarCluster.getVisibility() != View.VISIBLE) topBarCluster.setVisibility(View.VISIBLE);
        if (toolbarSyncBtn.getVisibility() != View.VISIBLE) toolbarSyncBtn.setVisibility(View.VISIBLE);
        int curThemeVer = BetterTheme.version();
        if (cachedThemeVersion != curThemeVer) {
            cachedThemeVersion = curThemeVer;
            cachedTabInitialized = false;
            cachedVisInitialized = false;
            cachedSyncState = -1;
            applyTheme();
            updateSyncIcon(BetterPageBridge.getSyncState());
            rebuildToolRow(false);
        }
        updateTabButtons();
        updateToolVisibility();
        positionFloatingToolPill();
    }

    private void positionFloatingToolPill() {
        if (!attached || collapsed || toolPillCard.getVisibility() != View.VISIBLE) return;
        int[] canvasLoc = new int[2];
        int[] rootLoc = new int[2];
        canvasLayout.getLocationInWindow(canvasLoc);
        rootContent.getLocationInWindow(rootLoc);

        int relLeft = canvasLoc[0] - rootLoc[0];
        int relTop = canvasLoc[1] - rootLoc[1];
        int canvasW = canvasLayout.getWidth();
        if (canvasW <= 0) return;

        if (!pillPositionDirty && relLeft == cachedCanvasLeft && relTop == cachedCanvasTop && canvasW == cachedCanvasW) {
            return;
        }
        cachedCanvasLeft = relLeft;
        cachedCanvasTop = relTop;
        cachedCanvasW = canvasW;
        pillPositionDirty = false;

        int maxW = Math.max(dp(260), canvasW - dp(24));
        toolPillCard.measure(
            View.MeasureSpec.makeMeasureSpec(maxW, View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec(dp(44), View.MeasureSpec.EXACTLY)
        );
        int pw = Math.min(toolPillCard.getMeasuredWidth(), maxW);
        ViewGroup.LayoutParams lp = toolPillCard.getLayoutParams();
        if (lp.width != pw || cachedPillW != pw) {
            lp.width = pw;
            cachedPillW = pw;
            toolPillCard.setLayoutParams(lp);
        }
        toolPillCard.setX(relLeft + (canvasW - pw) / 2f);
        toolPillCard.setY(relTop + dp(8));
    }

    private ViewGroup.LayoutParams makeToolbarParams(ViewGroup tb, int width, int height, int gravity) {
        try {
            Method gen = findMethodRecursive(tb.getClass(), "generateDefaultLayoutParams");
            if (gen != null) {
                gen.setAccessible(true);
                Object lpObj = gen.invoke(tb);
                if (lpObj instanceof ViewGroup.LayoutParams) {
                    ViewGroup.LayoutParams lp = (ViewGroup.LayoutParams) lpObj;
                    lp.width = width;
                    lp.height = height;
                    Class<?> cls = lp.getClass();
                    while (cls != null && cls != ViewGroup.MarginLayoutParams.class && cls != Object.class) {
                        for (Field f : cls.getDeclaredFields()) {
                            if (f.getType() == int.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                                f.setAccessible(true);
                                if (cls != lp.getClass() || "gravity".equals(f.getName())) {
                                    f.setInt(lp, gravity);
                                }
                            }
                        }
                        cls = cls.getSuperclass();
                    }
                    return lp;
                }
            }
        } catch (Throwable ignored) {}
        return new ViewGroup.LayoutParams(width, height);
    }

    private Button makeToolbarSyncBtn() {
        Button b = new Button(activity);
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFE6E6EE : 0xFF2A2A32;
        b.setAllCaps(false);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        b.setText("");
        styleFlatRipple(b, Color.TRANSPARENT, fg, 21, dp(10));
        return b;
    }

    private void updateSyncIcon(int state) {
        boolean dark = TablePopups.isDark(activity);
        BetterPageBridge.SyncSnapshot snap = BetterPageBridge.getSyncSnapshot(activity);
        toolbarSyncBtn.setTooltipText(snap.detail);
        toolbarSyncBtn.setContentDescription(snap.pillText);

        if (cachedSyncState == state && cachedSyncDark == dark) return;
        cachedSyncState = state;
        cachedSyncDark = dark;

        if (syncSpinAnimator != null) {
            syncSpinAnimator.cancel();
            syncSpinAnimator = null;
        }
        toolbarSyncBtn.setRotation(0f);

        Drawable d = FluentIcons.createSyncIcon(activity, state, 21, dark, BetterTheme.toolbarIcon(activity, dark));
        toolbarSyncBtn.setCompoundDrawablesRelative(d, null, null, null);

        // Only spin the Fluent circular sync arrows during active sync — NEVER rotate a cloud!
        if (state == BetterPageBridge.SYNC_ACTIVE) {
            syncSpinAnimator = ObjectAnimator.ofFloat(toolbarSyncBtn, View.ROTATION, 0f, 360f);
            syncSpinAnimator.setDuration(950L);
            syncSpinAnimator.setRepeatCount(ValueAnimator.INFINITE);
            syncSpinAnimator.setInterpolator(new LinearInterpolator());
            syncSpinAnimator.start();
        }
    }

    @Override
    public void onSyncStateChanged(int syncState) {
        updateSyncIcon(syncState);
    }

    private static Method findMethodRecursive(Class<?> cls, String name) {
        while (cls != null && cls != Object.class) {
            try {
                return cls.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    public void detach() {
        BetterPageBridge.removeListener(this);
        BetterPageBridge.removeSyncListener(this);
        if (syncSpinAnimator != null) {
            syncSpinAnimator.cancel();
            syncSpinAnimator = null;
        }
        if (activeInstance == this) activeInstance = null;
        dismissPopup();
        if (!attached) return;
        attached = false;
        nativeTabs.setVisibility(View.VISIBLE);
        if (topBarCluster.getParent() instanceof ViewGroup) {
            ((ViewGroup) topBarCluster.getParent()).removeView(topBarCluster);
        }
        if (toolbarSyncBtn.getParent() instanceof ViewGroup) {
            ((ViewGroup) toolbarSyncBtn.getParent()).removeView(toolbarSyncBtn);
        }
        hiddenNativeHost.removeView(nativeRibbon);
        rootContent.removeView(hiddenNativeHost);
        rootContent.removeView(toolPillCard);
        if (nativeRibbon.getParent() == null) {
            originalParent.addView(nativeRibbon, Math.min(originalIndex, originalParent.getChildCount()), originalLayoutParams);
        }
    }

    private void onModeClicked(int mode) {
        long now = SystemClock.uptimeMillis();
        boolean doubleTap = (lastTappedMode == mode) && (now - lastTapTime <= ViewConfiguration.getDoubleTapTimeout());
        lastTappedMode = doubleTap ? -1 : mode;
        lastTapTime = now;

        if (doubleTap) {
            collapsed = !collapsed;
            BetterSettings.setRibbonCollapsed(collapsed);
        } else if (collapsed) {
            collapsed = false;
            BetterSettings.setRibbonCollapsed(false);
        }

        int prevMode = activeMode;
        boolean changed = (prevMode != mode);
        activeMode = mode;

        if (prevMode == MODE_DRAW && mode != MODE_DRAW) {
            exitDrawModeCleanly();
        }

        if (mode <= MODE_VIEW) {
            selectNativeTab(mode);
        } else {
            selectNativeTab(MODE_HOME);
        }

        pillPositionDirty = true;
        updateTabButtons();
        rebuildToolRow(changed);
        updateToolVisibility();
        toolPillCard.post(this::positionFloatingToolPill);

        if (mode == MODE_DRAW) {
            toolPillCard.postDelayed(() -> {
                if (attached && activeMode == MODE_DRAW) activateDrawTool();
            }, 140L);
        }
    }

    private void exitDrawModeCleanly() {
        View stopBtn = byName(activity, "text_stopinking");
        if (stopBtn != null && stopBtn.isEnabled()) {
            stopBtn.performClick();
        }
        BetterPageBridge.exitInkMode();
    }

    // Replaced at patch time by TabletStudioPatch with the fingerprinted TabLayout$Tab.select() name
    private static String tabSelectMethodName() {
        return "select";
    }

    private void selectNativeTab(int tabIndex) {
        try {
            Method getTabAt = null;
            for (Method m : nativeTabs.getClass().getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == int.class && m.getReturnType().getName().contains("TabLayout$")) {
                    getTabAt = m;
                    break;
                }
            }
            if (getTabAt == null) return;
            Object tab = getTabAt.invoke(nativeTabs, tabIndex);
            if (tab == null) return;
            Method selectMethod = tab.getClass().getMethod(tabSelectMethodName());
            selectMethod.setAccessible(true);
            selectMethod.invoke(tab);
        } catch (Throwable ignored) {}
    }

    private static final int TOOL_ERASER = -1, TOOL_LASSO = -2, TOOL_SHAPES = -3;

    private void selectDrawTool(int tool) {
        selectedDrawTool = tool;
        activateDrawTool();
        refreshDrawSelection();
    }

    // Applies selectedDrawTool to the canvas; the native ink toolbar is only used for the shape picker UI.
    private void activateDrawTool() {
        int tool = selectedDrawTool;
        if (tool >= 0 && tool < presets.size()) {
            PenPresets.Preset pr = presets.get(tool);
            BetterPageBridge.applyCustomPenStyle(pr.isHighlighter, pr.argbColor, pr.sizeIdx);
        } else if (tool == TOOL_ERASER) {
            BetterPageBridge.selectInputTool("eraser");
        } else if (tool == TOOL_LASSO) {
            BetterPageBridge.selectInputTool("lasso");
        }
    }

    private void rebuildToolRow(boolean animate) {
        customToolScroll.removeAllViews();
        boldBtn = italicBtn = underlineBtn = strikeBtn = bulletBtn = numberBtn = bordersBtn = null;
        fontSizeBtn = fontColorBtn = highlightBtn = null;
        drawPresetBtns.clear();
        eraserBtn = lassoBtn = shapesBtn = null;

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClipChildren(false);
        row.setClipToPadding(false);

        if (activeMode == MODE_HOME) {
            Button fontBtn = makeNativeToolButton("Font", "ic_font_style", "Font", true);
            fontBtn.setOnClickListener(v -> {
                dismissPopup();
                activePopup = FontStylePopups.showFontPicker(activity, v);
            });
            row.addView(fontBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
            fontSizeBtn = makeNativeToolButton("Font size", "ic_font_size", "11", false);
            fontSizeBtn.setMinWidth(dp(38));
            fontSizeBtn.setOnClickListener(v -> {
                dismissPopup();
                activePopup = FontSizePopup.show(activity, v);
            });
            row.addView(fontSizeBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
            addDivider(row);
            boldBtn = addDirectTextBtn(row, "B", "Bold (Ctrl+B)", Typeface.BOLD, false, false, BetterPageBridge::toggleBold);
            italicBtn = addDirectTextBtn(row, "I", "Italic (Ctrl+I)", Typeface.ITALIC, false, false, BetterPageBridge::toggleItalic);
            underlineBtn = addDirectTextBtn(row, "U", "Underline (Ctrl+U)", Typeface.NORMAL, true, false, BetterPageBridge::toggleUnderline);
            strikeBtn = addDirectTextBtn(row, "S", "Strikethrough (Ctrl+Shift+X)", Typeface.NORMAL, false, true, BetterPageBridge::toggleStrikethrough);
            Button moreFmtBtn = makeNativeToolButton("More formatting", "ic_fluent_text_clear_formatting_24_regular", "Aₓ", false);
            moreFmtBtn.setOnClickListener(this::showMoreFormattingPopup);
            row.addView(moreFmtBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
            addDivider(row);
            fontColorBtn = addVectorNativeBtn(row, "Font color", "button_fontcolor", GlassIcons.Kind.FONT_COLOR);
            highlightBtn = addVectorNativeBtn(row, "Highlight", "button_highlight", GlassIcons.Kind.HIGHLIGHT);
            addDivider(row);
            bulletBtn = addDirectIconBtn(row, "Bulleted list (Ctrl+.)", "ic_fluent_text_bullet_list_ltr_24_regular", "•", BetterPageBridge::toggleBulletedList);
            numberBtn = addDirectIconBtn(row, "Numbered list (Ctrl+/)", "ic_fluent_text_number_list_ltr_24_regular", "1.", BetterPageBridge::toggleNumberedList);
            addDirectIconBtn(row, "Decrease indent", "ic_fluent_text_indent_decrease_24_regular", "⇤", BetterPageBridge::decreaseIndent);
            addDirectIconBtn(row, "Increase indent", "ic_fluent_text_indent_increase_24_regular", "⇥", BetterPageBridge::increaseIndent);
            Button alignBtn = makeNativeToolButton("Alignment", "ribbon_leftalign_unselected", "≡", false);
            alignBtn.setOnClickListener(this::showAlignmentPopup);
            row.addView(alignBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
            Button stylesBtn = makeNativeToolButton("Styles", "ic_paragraph_style", "Styles", true);
            stylesBtn.setOnClickListener(v -> {
                dismissPopup();
                activePopup = FontStylePopups.showStylesPicker(activity, v);
            });
            row.addView(stylesBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        } else if (activeMode == MODE_INSERT) {
            addVectorActionBtn(row, "Insert table", GlassIcons.Kind.TABLE, "Table", true, v -> {
                dismissPopup();
                activePopup = TablePopups.showInsertTablePicker(
                    activity,
                    v,
                    false,
                    () -> {
                        activeMode = MODE_TABLE;
                        pillPositionDirty = true;
                        updateTabButtons();
                        rebuildToolRow(true);
                        toolPillCard.post(this::positionFloatingToolPill);
                    },
                    () -> {
                        activeMode = MODE_TABLE;
                        pillPositionDirty = true;
                        updateTabButtons();
                        rebuildToolRow(true);
                        toolPillCard.post(this::positionFloatingToolPill);
                    }
                );
            });
            addDivider(row);
            addNativeBtn(row, "Pictures", "button_pictures", "ic_fluent_image_24_regular", "Pictures", true);
            addNativeBtn(row, "File", "button_file", "ic_fluent_attach_24_regular", "File", true);
            addNativeBtn(row, "Audio", "button_audio", "ic_fluent_mic_24_regular", "Audio", true);
            addDivider(row);
            addVectorActionBtn(row, "Insert date & time", GlassIcons.Kind.CALENDAR, "Date", true, v -> {
                if (!BetterPageBridge.insertDateTime()) {
                    Toast.makeText(activity, "Tap inside the page to place the cursor first", Toast.LENGTH_SHORT).show();
                }
            });
            addNativeBtn(row, "To-Do", "button_todotag", "ribbon_todo", "To-Do", true);
            addNativeBtn(row, "Tags", "button_tags", "ic_fluent_tag_24_regular", "Tags", true);
            addNativeBtn(row, "Link", "button_link", "ic_fluent_link_24_regular", "Link", true);
        } else if (activeMode == MODE_DRAW) {
            // Stop Drawing / Text Mode button (exits ink mode cleanly and returns to typing)
            addVectorActionBtn(row, "Stop drawing & type", GlassIcons.Kind.STOP_DRAW, "Type", true, v -> {
                exitDrawModeCleanly();
                activeMode = MODE_HOME;
                selectNativeTab(MODE_HOME);
                pillPositionDirty = true;
                updateTabButtons();
                rebuildToolRow(true);
                toolPillCard.post(this::positionFloatingToolPill);
            });
            addDivider(row);

            // Unlimited custom Pens & Highlighters inside a max-width horizontally scrollable tray.
            // Short tap selects (or edits when active); tap-and-hold drags to reorder smoothly.
            final int maxTrayW = dp(264);
            final HorizontalScrollView penTrayScroll = new HorizontalScrollView(activity) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    int mode = MeasureSpec.getMode(widthMeasureSpec);
                    int size = MeasureSpec.getSize(widthMeasureSpec);
                    int capped = (mode == MeasureSpec.UNSPECIFIED) ? maxTrayW : Math.min(size, maxTrayW);
                    super.onMeasure(MeasureSpec.makeMeasureSpec(capped, MeasureSpec.AT_MOST), heightMeasureSpec);
                }
            };
            penTrayScroll.setHorizontalScrollBarEnabled(false);
            penTrayScroll.setFillViewport(false);
            penTrayScroll.setClipChildren(false);
            penTrayScroll.setClipToPadding(false);

            final LinearLayout penTrayRow = new LinearLayout(activity);
            penTrayRow.setOrientation(LinearLayout.HORIZONTAL);
            penTrayRow.setGravity(Gravity.CENTER_VERTICAL);
            penTrayRow.setClipChildren(false);
            penTrayRow.setClipToPadding(false);

            final boolean[] draggingFlag = {false};
            final PenPresets.Preset[] draggingPreset = {null};
            final int[] dragStartIdx = {-1};
            final int[] dragCurrentIdx = {-1};
            final float[] dragRowStartX = {0f};

            for (int i = 0; i < presets.size(); i++) {
                final PenPresets.Preset pr = presets.get(i);
                GlassIcons.Kind kind = pr.isHighlighter ? GlassIcons.Kind.HIGHLIGHTER_TOOL : GlassIcons.Kind.PEN_TOOL;
                final Button b = makeColoredDrawBtn(pr.isHighlighter ? "Highlighter" : "Pen", kind, pr.argbColor);
                b.setOnClickListener(v -> {
                    if (draggingFlag[0]) return;
                    int idx = presets.indexOf(pr);
                    if (idx < 0) return;
                    if (selectedDrawTool == idx) {
                        dismissPopup();
                        activePopup = PenPresets.showEditor(
                            activity,
                            v,
                            pr,
                            presets.size() > 1,
                            idx > 0,
                            idx < presets.size() - 1,
                            new PenPresets.OnPresetSaved() {
                                @Override
                                public void onSaved(PenPresets.Preset updated, boolean deleted) {
                                    int cur = presets.indexOf(pr);
                                    if (cur < 0) return;
                                    if (deleted) {
                                        presets.remove(cur);
                                        if (selectedDrawTool >= presets.size()) selectedDrawTool = Math.max(0, presets.size() - 1);
                                    } else {
                                        presets.set(cur, updated);
                                    }
                                    PenPresets.save(activity, presets);
                                    pillPositionDirty = true;
                                    rebuildToolRow(false);
                                    toolPillCard.post(() -> positionFloatingToolPill());
                                    activateDrawTool();
                                }

                                @Override
                                public void onMove(int delta) {
                                    int cur = presets.indexOf(pr);
                                    int target = cur + delta;
                                    if (cur < 0 || target < 0 || target >= presets.size()) return;
                                    PenPresets.Preset moved = presets.remove(cur);
                                    presets.add(target, moved);
                                    selectedDrawTool = target;
                                    PenPresets.save(activity, presets);
                                    pillPositionDirty = true;
                                    rebuildToolRow(false);
                                    toolPillCard.post(() -> positionFloatingToolPill());
                                    activateDrawTool();
                                }
                            }
                        );
                    } else {
                        selectDrawTool(idx);
                    }
                });

                b.setOnLongClickListener(v -> {
                    if (presets.size() <= 1) return false;
                    int idx = presets.indexOf(pr);
                    if (idx < 0) return false;
                    dismissPopup();
                    draggingFlag[0] = true;
                    draggingPreset[0] = pr;
                    dragStartIdx[0] = idx;
                    dragCurrentIdx[0] = idx;
                    int[] rowLoc = new int[2];
                    penTrayRow.getLocationOnScreen(rowLoc);
                    dragRowStartX[0] = rowLoc[0];
                    penTrayScroll.requestDisallowInterceptTouchEvent(true);
                    customToolScroll.requestDisallowInterceptTouchEvent(true);
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    v.setZ(dp(8));
                    v.animate().scaleX(1.16f).scaleY(1.16f).alpha(0.92f).setDuration(90L).start();
                    return true;
                });

                b.setOnTouchListener((v, ev) -> {
                    if (!draggingFlag[0] || draggingPreset[0] != pr) {
                        return false;
                    }
                    int action = ev.getActionMasked();
                    int slotW = Math.max(1, dp(40));
                    if (action == MotionEvent.ACTION_MOVE) {
                        penTrayScroll.requestDisallowInterceptTouchEvent(true);
                        customToolScroll.requestDisallowInterceptTouchEvent(true);
                        float rawX = ev.getRawX();
                        int[] scrollLoc = new int[2];
                        penTrayScroll.getLocationOnScreen(scrollLoc);
                        int scrollW = penTrayScroll.getWidth();
                        int edge = dp(28);
                        if (rawX < scrollLoc[0] + edge) {
                            penTrayScroll.smoothScrollBy(-dp(18), 0);
                        } else if (rawX > scrollLoc[0] + scrollW - edge) {
                            penTrayScroll.smoothScrollBy(dp(18), 0);
                        }

                        int[] rowLoc = new int[2];
                        penTrayRow.getLocationOnScreen(rowLoc);
                        float xInRow = rawX - rowLoc[0];
                        int start = dragStartIdx[0];
                        float startCenter = (start + 0.5f) * slotW;
                        float minTx = -start * slotW;
                        float maxTx = (presets.size() - 1 - start) * slotW;
                        v.setTranslationX(Math.max(minTx, Math.min(maxTx, xInRow - startCenter)));

                        int targetIdx = Math.max(0, Math.min(presets.size() - 1, (int) (xInRow / slotW)));
                        if (targetIdx != dragCurrentIdx[0]) {
                            dragCurrentIdx[0] = targetIdx;
                            for (int j = 0; j < drawPresetBtns.size(); j++) {
                                if (j == start) continue;
                                float shift = 0f;
                                if (start < targetIdx && j > start && j <= targetIdx) {
                                    shift = -slotW;
                                } else if (start > targetIdx && j >= targetIdx && j < start) {
                                    shift = slotW;
                                }
                                drawPresetBtns.get(j).animate().translationX(shift).setDuration(110L).start();
                            }
                            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        }
                        return true;
                    }
                    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        int from = dragStartIdx[0];
                        int to = dragCurrentIdx[0];
                        draggingFlag[0] = false;
                        draggingPreset[0] = null;
                        dragStartIdx[0] = -1;
                        dragCurrentIdx[0] = -1;
                        penTrayScroll.requestDisallowInterceptTouchEvent(false);
                        customToolScroll.requestDisallowInterceptTouchEvent(false);
                        v.setZ(0f);

                        if (from >= 0 && to >= 0 && from != to && from < presets.size() && to < presets.size()) {
                            PenPresets.Preset moved = presets.remove(from);
                            presets.add(to, moved);
                            if (selectedDrawTool == from) {
                                selectedDrawTool = to;
                            } else if (from < selectedDrawTool && to >= selectedDrawTool) {
                                selectedDrawTool--;
                            } else if (from > selectedDrawTool && to <= selectedDrawTool) {
                                selectedDrawTool++;
                            }
                            PenPresets.save(activity, presets);
                            int savedScrollX = penTrayScroll.getScrollX();
                            rebuildToolRow(false);
                            toolPillCard.post(() -> {
                                positionFloatingToolPill();
                                // Keep scroll position stable if tray is still scrollable
                                View child = customToolScroll.getChildAt(0);
                                if (child instanceof ViewGroup) {
                                    ViewGroup vg = (ViewGroup) child;
                                    for (int k = 0; k < vg.getChildCount(); k++) {
                                        if (vg.getChildAt(k) instanceof HorizontalScrollView) {
                                            vg.getChildAt(k).scrollTo(savedScrollX, 0);
                                            break;
                                        }
                                    }
                                }
                            });
                        } else {
                            for (Button btn : drawPresetBtns) {
                                btn.animate().translationX(0f).setDuration(90L).start();
                            }
                            refreshDrawSelection();
                        }
                        return true;
                    }
                    return false;
                });

                drawPresetBtns.add(b);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(36), dp(32));
                dlp.setMargins(dp(2), 0, dp(2), 0);
                penTrayRow.addView(b, dlp);
            }
            penTrayScroll.addView(penTrayRow, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
            row.addView(penTrayScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

            Button addBtn = makeGlassIconBtn("Add pen or highlighter", GlassIcons.Kind.PLUS, 17);
            addBtn.setOnClickListener(v -> {
                dismissPopup();
                activePopup = PenPresets.showEditor(activity, v, null, false, false, false, (created, deleted) -> {
                    if (!deleted && created != null) {
                        presets.add(created);
                        PenPresets.save(activity, presets);
                        selectedDrawTool = presets.size() - 1;
                        pillPositionDirty = true;
                        rebuildToolRow(false);
                        toolPillCard.post(this::positionFloatingToolPill);
                        activateDrawTool();
                    }
                });
            });
            row.addView(addBtn, new LinearLayout.LayoutParams(dp(34), dp(32)));

            addDivider(row);

            boolean dark = TablePopups.isDark(activity);
            int accent = BetterTheme.accentBright(dark);

            eraserBtn = makeColoredDrawBtn("Eraser", GlassIcons.Kind.ERASER_TOOL, accent);
            eraserBtn.setOnClickListener(v -> selectDrawTool(TOOL_ERASER));
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(dp(36), dp(32));
            elp.setMargins(dp(2), 0, dp(2), 0);
            row.addView(eraserBtn, elp);

            lassoBtn = makeColoredDrawBtn("Lasso select", GlassIcons.Kind.LASSO_TOOL, accent);
            lassoBtn.setOnClickListener(v -> selectDrawTool(TOOL_LASSO));
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(dp(36), dp(32));
            llp.setMargins(dp(2), 0, dp(2), 0);
            row.addView(lassoBtn, llp);

            shapesBtn = makeColoredDrawBtn("Insert shape", GlassIcons.Kind.SHAPES_TOOL, accent);
            shapesBtn.setOnClickListener(v -> {
                selectDrawTool(TOOL_SHAPES);
                clickNative("insert_shape_tool");
            });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(36), dp(32));
            slp.setMargins(dp(2), 0, dp(2), 0);
            row.addView(shapesBtn, slp);

            refreshDrawSelection();
        } else if (activeMode == MODE_VIEW) {
            addNativeBtn(row, "Rule lines", "button_rulelines", "ic_fluent_grid_24_regular", "Lines", true);
            Button paperBtn = makeVectorToolButton("Page color", GlassIcons.Kind.SHADING, "Paper", true);
            paperBtn.setOnClickListener(v -> clickNative("button_pagecolor"));
            row.addView(paperBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
            addDivider(row);
            addVectorActionBtn(row, "Zoom out", GlassIcons.Kind.ZOOM_OUT, "", false, v -> BetterPageBridge.zoomOut());
            addVectorActionBtn(row, "Reset zoom to 100%", null, "100%", true, v -> BetterPageBridge.zoomToNormal());
            addVectorActionBtn(row, "Zoom in", GlassIcons.Kind.ZOOM_IN, "", false, v -> BetterPageBridge.zoomIn());
            addDivider(row);
            addVectorActionBtn(row, "New page", GlassIcons.Kind.NEW_PAGE, "New Page", true, v -> BetterPageBridge.newPage());
            addVectorActionBtn(row, "Share page as text", GlassIcons.Kind.SHARE_TEXT, "Share", true, v -> BetterPageBridge.sharePageAsPlainText());
        } else if (activeMode == MODE_TABLE) {
            addVectorActionBtn(row, "Insert row above", GlassIcons.Kind.ROW_ABOVE, "Above", true, v -> BetterPageBridge.insertRowAbove());
            addVectorActionBtn(row, "Insert row below", GlassIcons.Kind.ROW_BELOW, "Below", true, v -> BetterPageBridge.insertRowBelow());
            addVectorActionBtn(row, "Insert column left", GlassIcons.Kind.COL_LEFT, "Left", true, v -> BetterPageBridge.insertColLeft());
            addVectorActionBtn(row, "Insert column right", GlassIcons.Kind.COL_RIGHT, "Right", true, v -> BetterPageBridge.insertColRight());
            addDivider(row);
            addVectorActionBtn(row, "Delete row", GlassIcons.Kind.DEL_ROW, "Del Row", true, v -> BetterPageBridge.deleteRows());
            addVectorActionBtn(row, "Delete column", GlassIcons.Kind.DEL_COL, "Del Col", true, v -> BetterPageBridge.deleteCols());
            addDivider(row);
            addVectorActionBtn(row, "Cell shading", GlassIcons.Kind.SHADING, "Shading", true, v -> {
                dismissPopup();
                activePopup = TablePopups.showCellShadingPicker(activity, v, false);
            });
            bordersBtn = addVectorActionBtn(row, "Show/hide borders", GlassIcons.Kind.BORDERS, "Borders", true, v -> BetterPageBridge.toggleTableBorders());
            addDivider(row);
            addVectorActionBtn(row, "Delete table", GlassIcons.Kind.TRASH, "Delete", true, v -> {
                TablePopups.confirmDeleteTable(activity, () -> {
                    activeMode = MODE_HOME;
                    pillPositionDirty = true;
                    updateTabButtons();
                    rebuildToolRow(true);
                    toolPillCard.post(this::positionFloatingToolPill);
                });
            });
        }

        customToolScroll.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        refreshLiveStates();
        if (animate) playSubtleTransition();
    }

    private Button makeColoredDrawBtn(String tooltip, GlassIcons.Kind kind, int inkColor) {
        Button b = new Button(activity);
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFFFFFFF : 0xFF202028;
        b.setAllCaps(false);
        b.setTooltipText(tooltip);
        b.setContentDescription(tooltip);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        Drawable d = GlassIcons.create(activity, kind, 22, fg, inkColor);
        b.setCompoundDrawablesRelative(d, null, null, null);
        b.setText("");
        styleFlatRipple(b, Color.TRANSPARENT, fg, 12, dp(8));
        return b;
    }

    private void refreshDrawSelection() {
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFFFFFFF : 0xFF202028;
        int defaultAccent = BetterTheme.accentBright(dark);

        for (int i = 0; i < drawPresetBtns.size(); i++) {
            int ringColor = i < presets.size() ? presets.get(i).argbColor : defaultAccent;
            styleDrawSelection(drawPresetBtns.get(i), selectedDrawTool == i, ringColor, dark, fg);
        }
        styleDrawSelection(eraserBtn, selectedDrawTool == TOOL_ERASER, 0xFFF5A9C7, dark, fg);
        styleDrawSelection(lassoBtn, selectedDrawTool == TOOL_LASSO, defaultAccent, dark, fg);
        styleDrawSelection(shapesBtn, selectedDrawTool == TOOL_SHAPES, defaultAccent, dark, fg);
    }

    private void styleDrawSelection(Button b, boolean selected, int ringColor, boolean dark, int fg) {
        if (b == null) return;
        // Full 100% opacity always — crisp high contrast for every pen, never semi-transparent
        if (selected) {
            int fill = dark ? 0x3CFFFFFF : 0xFFFFFFFF;
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setCornerRadius(dp(12));
            gd.setColor(fill);
            gd.setStroke(Math.max(2, dp(2)), ringColor | 0xFF000000);
            b.setBackground(gd);
            b.setPadding(dp(7), 0, dp(7), 0);
            b.animate().scaleX(1.04f).scaleY(1.04f).translationY(0f).alpha(1f).setDuration(110L).start();
        } else {
            styleFlatRipple(b, Color.TRANSPARENT, fg, 12, dp(7));
            b.animate().scaleX(1f).scaleY(1f).translationY(0f).alpha(1f).setDuration(110L).start();
        }
    }

    private void playSubtleTransition() {
        toolPillCard.animate().cancel();
        toolPillCard.setAlpha(0.78f);
        toolPillCard.animate().alpha(1f).setDuration(130L).start();
    }

    private void updateTabButtons() {
        boolean inTable = BetterPageBridge.isInTable();
        boolean dark = TablePopups.isDark(activity);
        if (cachedTabInitialized && cachedTabMode == activeMode && cachedTabInTable == inTable && cachedTabDark == dark) {
            return;
        }
        cachedTabInitialized = true;
        cachedTabMode = activeMode;
        cachedTabInTable = inTable;
        cachedTabDark = dark;

        int idleFg = dark ? 0xFFC2C2CE : 0xFF4C4C58;
        int tableIdleFg = BetterTheme.accentBright(dark);
        int onAccent = BetterTheme.onAccent(dark);

        tabButtons[MODE_TABLE].setVisibility((inTable || activeMode == MODE_TABLE) ? View.VISIBLE : View.GONE);

        for (int i = 0; i < tabButtons.length; i++) {
            boolean selected = (i == activeMode);
            Button b = tabButtons[i];
            b.setSelected(selected);
            b.setTypeface(selected || i == MODE_TABLE ? Typeface.create("sans-serif-medium", Typeface.BOLD) : Typeface.create("sans-serif-medium", Typeface.NORMAL));

            if (selected) {
                b.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.ACTIVE_PILL, 15f));
                b.setTextColor(onAccent);
            } else {
                styleFlatRipple(b, Color.TRANSPARENT, i == MODE_TABLE ? tableIdleFg : idleFg, 15, dp(13));
            }
            b.setPadding(dp(13), 0, dp(13), 0);
        }
    }

    private void refreshLiveStates() {
        int flags = BetterPageBridge.getTextFormatFlags();
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFF2F2F8 : 0xFF1A1A20;

        applyToggleGlass(boldBtn, (flags & BetterPageBridge.FMT_BOLD) != 0, dark, fg, dp(10));
        applyToggleGlass(italicBtn, (flags & BetterPageBridge.FMT_ITALIC) != 0, dark, fg, dp(10));
        applyToggleGlass(underlineBtn, (flags & BetterPageBridge.FMT_UNDERLINE) != 0, dark, fg, dp(10));
        applyToggleGlass(strikeBtn, (flags & BetterPageBridge.FMT_STRIKETHROUGH) != 0, dark, fg, dp(10));
        applyToggleGlass(bulletBtn, (flags & BetterPageBridge.FMT_BULLET_LIST) != 0, dark, fg, dp(10));
        applyToggleGlass(numberBtn, (flags & BetterPageBridge.FMT_NUMBER_LIST) != 0, dark, fg, dp(10));
        applyToggleGlass(bordersBtn, BetterPageBridge.isTableBordersVisible(), dark, fg, dp(10));

        if (fontSizeBtn != null) {
            String fs = BetterPageBridge.getFontSize();
            if (fs != null && !fs.isEmpty()) {
                fontSizeBtn.setCompoundDrawablesRelative(null, null, null, null);
                fontSizeBtn.setText(fs);
                fontSizeBtn.setTextColor(fg);
            } else {
                Drawable d = loadIcon("ic_font_size", 18);
                if (d != null) {
                    d.setTint(fg);
                    fontSizeBtn.setCompoundDrawablesRelative(d, null, null, null);
                    fontSizeBtn.setText("");
                } else {
                    fontSizeBtn.setText("Size");
                }
            }
        }
        if (fontColorBtn != null) {
            int fc = BetterPageBridge.getFontColorArgb();
            int barColor = (fc == 0 || (dark && (fc & 0x00FFFFFF) == 0)) ? fg : (fc | 0xFF000000);
            Drawable d = GlassIcons.create(activity, GlassIcons.Kind.FONT_COLOR, 18, fg, barColor);
            fontColorBtn.setCompoundDrawablesRelative(d, null, null, null);
        }
        if (highlightBtn != null) {
            int hc = BetterPageBridge.getHighlightColorArgb();
            int barColor = hc != 0 ? (hc | 0xFF000000) : (dark ? 0x66FFFFFF : 0x55000000);
            Drawable d = GlassIcons.create(activity, GlassIcons.Kind.HIGHLIGHT, 18, fg, barColor);
            highlightBtn.setCompoundDrawablesRelative(d, null, null, null);
        }
    }

    private void applyToggleGlass(View v, boolean active, boolean dark, int idleFg, int padH) {
        if (v == null) return;
        if (active) {
            int onAccent = BetterTheme.onAccent(dark);
            v.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.ACTIVE_PILL, 11f));
            v.setPadding(padH, 0, padH, 0);
            if (v instanceof Button) {
                Button b = (Button) v;
                b.setTextColor(onAccent);
                Drawable[] ds = b.getCompoundDrawablesRelative();
                if (ds[0] != null) ds[0].setTint(onAccent);
            }
        } else {
            styleFlatRipple(v, Color.TRANSPARENT, idleFg, 11, padH);
        }
    }

    private void updateToolVisibility() {
        boolean dark = TablePopups.isDark(activity);
        int desiredVis = collapsed ? View.GONE : View.VISIBLE;
        if (toolPillCard.getVisibility() != desiredVis) {
            toolPillCard.setVisibility(desiredVis);
        }
        if (cachedVisInitialized && cachedVisCollapsed == collapsed && cachedVisDark == dark) {
            return;
        }
        cachedVisInitialized = true;
        cachedVisCollapsed = collapsed;
        cachedVisDark = dark;

        int fg = dark ? 0xFFC2C2CE : 0xFF4C4C58;
        Drawable chev = GlassIcons.create(
            activity,
            collapsed ? GlassIcons.Kind.CHEVRON_DOWN : GlassIcons.Kind.CHEVRON_UP,
            15,
            fg,
            BetterTheme.accentBright(dark)
        );
        collapseBtn.setCompoundDrawablesRelative(chev, null, null, null);
    }

    @Override
    public void onFormatStateChanged(boolean inTable, boolean tableBordersVisible, int tableCellArgb, int textFormatFlags) {
        if (!attached) return;
        if (!inTable && activeMode == MODE_TABLE) {
            activeMode = MODE_HOME;
            pillPositionDirty = true;
            rebuildToolRow(true);
            toolPillCard.post(this::positionFloatingToolPill);
        }
        updateTabButtons();
        refreshLiveStates();
    }

    // Hooked from PopupWindow.showAsDropDown in com.microsoft.office.onenote.ui.canvas.widgets.*
    public static void showAsDropDown(PopupWindow popup, View anchor) {
        showAsDropDown(popup, anchor, 0, 0, Gravity.TOP | Gravity.START);
    }

    public static void showAsDropDown(PopupWindow popup, View anchor, int xoff, int yoff) {
        showAsDropDown(popup, anchor, xoff, yoff, Gravity.TOP | Gravity.START);
    }

    public static void showAsDropDown(PopupWindow popup, View anchor, int xoff, int yoff, int gravity) {
        BetterRibbon ribbon = activeInstance;
        if (ribbon == null || !ribbon.attached || ribbon.toolPillCard.getVisibility() != View.VISIBLE) {
            popup.showAsDropDown(anchor, xoff, yoff, gravity);
            return;
        }
        try {
            BetterChrome.styleNativePopup(ribbon.activity, popup);
            View content = popup.getContentView();
            if (content != null) {
                View targetAnchor = (ribbon.lastNativeAnchor != null && ribbon.lastNativeAnchor.isShown())
                    ? ribbon.lastNativeAnchor : ribbon.toolPillCard;
                TablePopups.showAnchored(popup, content, targetAnchor, false);
                return;
            }
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "showAsDropDown failed", t);
        }
        popup.showAsDropDown(anchor, xoff, yoff, gravity);
    }

    private void showMoreFormattingPopup(View anchor) {
        dismissPopup();
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFF2F2F8 : 0xFF1A1A20;
        int flags = BetterPageBridge.getTextFormatFlags();

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(dp(8), dp(6), dp(8), dp(6));
        root.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
        root.setElevation(dp(12));

        Button sub = makeMoreFmtBtn("x₂  Subscript", (flags & BetterPageBridge.FMT_SUBSCRIPT) != 0, dark, fg, v -> {
            BetterPageBridge.toggleSubscript();
            dismissPopup();
        });
        sub.setTooltipText("Subscript (Ctrl+=)");
        Button sup = makeMoreFmtBtn("x²  Superscript", (flags & BetterPageBridge.FMT_SUPERSCRIPT) != 0, dark, fg, v -> {
            BetterPageBridge.toggleSuperscript();
            dismissPopup();
        });
        sup.setTooltipText("Superscript (Ctrl+Shift+=)");
        Button clear = makeMoreFmtBtn("Aₓ  Clear", false, dark, fg, v -> {
            BetterPageBridge.clearFormatting();
            dismissPopup();
        });
        clear.setTooltipText("Clear formatting (Ctrl+Shift+N)");

        root.addView(sub, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        addDivider(root);
        root.addView(sup, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        addDivider(root);
        root.addView(clear, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));

        PopupWindow popup = new PopupWindow(root, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(12));
        TablePopups.showAnchored(popup, root, anchor, false);
        activePopup = popup;
    }

    private Button makeMoreFmtBtn(String label, boolean active, boolean dark, int fg, View.OnClickListener listener) {
        Button b = new Button(activity);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(12.5f);
        b.setTypeface(Typeface.create("sans-serif-medium", active ? Typeface.BOLD : Typeface.NORMAL));
        b.setSingleLine(true);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        applyToggleGlass(b, active, dark, fg, dp(10));
        b.setOnClickListener(listener);
        return b;
    }

    private void showAlignmentPopup(View anchor) {
        dismissPopup();
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFF2F2F8 : 0xFF1A1A20;
        int flags = BetterPageBridge.getTextFormatFlags();

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(dp(8), dp(6), dp(8), dp(6));
        root.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
        root.setElevation(dp(12));

        Button left = makeMoreFmtBtn("Left", (flags & BetterPageBridge.FMT_LEFT) != 0, dark, fg, v -> {
            BetterPageBridge.alignLeft();
            dismissPopup();
        });
        Button center = makeMoreFmtBtn("Center", (flags & BetterPageBridge.FMT_CENTER) != 0, dark, fg, v -> {
            BetterPageBridge.alignCenter();
            dismissPopup();
        });
        Button right = makeMoreFmtBtn("Right", (flags & BetterPageBridge.FMT_RIGHT) != 0, dark, fg, v -> {
            BetterPageBridge.alignRight();
            dismissPopup();
        });

        root.addView(left, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        addDivider(root);
        root.addView(center, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        addDivider(root);
        root.addView(right, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));

        PopupWindow popup = new PopupWindow(root, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(12));
        TablePopups.showAnchored(popup, root, anchor, false);
        activePopup = popup;
    }

    private View addDirectIconBtn(LinearLayout row, String tooltip, String iconName, String fallback, Runnable action) {
        Button b = makeNativeToolButton(tooltip, iconName, fallback, false);
        b.setOnClickListener(v -> action.run());
        row.addView(b, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        return b;
    }

    private void applyTheme() {
        boolean dark = TablePopups.isDark(activity);
        tabCapsule.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.CAPSULE, 18f));
        toolPillCard.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.TOOL_BAR, 22f));
    }

    private void addNativeBtn(LinearLayout row, String tooltip, String viewName, String iconName, String label, boolean showLabel) {
        Button b = makeNativeToolButton(tooltip, iconName, label, showLabel);
        b.setOnClickListener(v -> {
            lastNativeAnchor = v;
            clickNative(viewName);
        });
        row.addView(b, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
    }

    private Button addVectorNativeBtn(LinearLayout row, String tooltip, String viewName, GlassIcons.Kind kind) {
        Button b = makeVectorToolButton(tooltip, kind, "", false);
        b.setOnClickListener(v -> {
            lastNativeAnchor = v;
            clickNative(viewName);
        });
        row.addView(b, new LinearLayout.LayoutParams(dp(36), dp(34)));
        return b;
    }

    private View addVectorActionBtn(LinearLayout row, String tooltip, GlassIcons.Kind kind, String label, boolean showLabel, View.OnClickListener listener) {
        Button b = makeVectorToolButton(tooltip, kind, label, showLabel);
        b.setOnClickListener(listener);
        row.addView(b, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        return b;
    }

    private View addDirectTextBtn(LinearLayout row, String glyph, String tooltip, int style, boolean underline, boolean strike, Runnable action) {
        Button b = new Button(activity);
        b.setText(glyph);
        b.setAllCaps(false);
        b.setTooltipText(tooltip);
        b.setContentDescription(tooltip);
        b.setTextSize(14f);
        b.setTypeface(style == Typeface.ITALIC ? Typeface.SERIF : Typeface.create("sans-serif-medium", style), style);
        if (underline) b.setPaintFlags(b.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        if (strike) b.setPaintFlags(b.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        boolean dark = TablePopups.isDark(activity);
        styleFlatRipple(b, Color.TRANSPARENT, dark ? 0xFFF2F2F8 : 0xFF1A1A20, 11, dp(10));
        b.setOnClickListener(v -> action.run());
        row.addView(b, new LinearLayout.LayoutParams(dp(34), dp(34)));
        return b;
    }

    private void addDivider(LinearLayout row) {
        View div = new View(activity);
        div.setBackgroundColor(TablePopups.isDark(activity) ? 0x24FFFFFF : 0x18000000);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(1), dp(20));
        lp.setMargins(dp(5), 0, dp(5), 0);
        row.addView(div, lp);
    }

    private void addMiniDivider(LinearLayout row) {
        View div = new View(activity);
        div.setBackgroundColor(TablePopups.isDark(activity) ? 0x26FFFFFF : 0x1A000000);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(1), dp(16));
        lp.setMargins(dp(4), 0, dp(2), 0);
        row.addView(div, lp);
    }

    private Button makeTabButton(String title) {
        Button b = new Button(activity);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(13f);
        b.setSingleLine(true);
        b.setEllipsize(TextUtils.TruncateAt.END);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        return b;
    }

    private Button makeNativeToolButton(String tooltip, String iconName, String label, boolean showLabel) {
        Button b = new Button(activity);
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFF2F2F8 : 0xFF1A1A20;
        b.setAllCaps(false);
        b.setTextSize(12.5f);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setSingleLine(true);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        b.setTooltipText(tooltip);
        b.setContentDescription(tooltip);
        Drawable d = iconName != null ? loadIcon(iconName, 18) : null;
        if (d != null) {
            d.setTint(fg);
            b.setCompoundDrawablesRelative(d, null, null, null);
            b.setCompoundDrawablePadding(showLabel ? dp(6) : 0);
            b.setText(showLabel ? label : "");
        } else {
            b.setText(label);
        }
        styleFlatRipple(b, Color.TRANSPARENT, fg, 11, dp(10));
        return b;
    }

    private Button makeVectorToolButton(String tooltip, GlassIcons.Kind kind, String label, boolean showLabel) {
        Button b = new Button(activity);
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFF2F2F8 : 0xFF1A1A20;
        int accent = BetterTheme.accentBright(dark);
        b.setAllCaps(false);
        b.setTextSize(12.5f);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setSingleLine(true);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        b.setTooltipText(tooltip);
        b.setContentDescription(tooltip);
        if (kind != null) {
            Drawable d = GlassIcons.create(activity, kind, 18, fg, accent);
            b.setCompoundDrawablesRelative(d, null, null, null);
            b.setCompoundDrawablePadding(showLabel && !label.isEmpty() ? dp(6) : 0);
            b.setText(showLabel ? label : "");
        } else {
            b.setText(label);
        }
        styleFlatRipple(b, Color.TRANSPARENT, fg, 11, dp(10));
        return b;
    }

    private Button makeGlassIconBtn(String tooltip, GlassIcons.Kind kind, int sizeDp) {
        Button b = new Button(activity);
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFE6E6EE : 0xFF3A3A44;
        int accent = BetterTheme.accentBright(dark);
        b.setAllCaps(false);
        b.setTooltipText(tooltip);
        b.setContentDescription(tooltip);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        Drawable d = GlassIcons.create(activity, kind, sizeDp, fg, accent);
        b.setCompoundDrawablesRelative(d, null, null, null);
        b.setText("");
        styleFlatRipple(b, Color.TRANSPARENT, fg, 15, dp(7));
        return b;
    }

    private void styleFlatRipple(View v, int bgColor, int fgColor, int cornerDp, int padH) {
        int ripple = TablePopups.isDark(activity) ? 0x2EFFFFFF : 0x1E000000;
        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.RECTANGLE);
        content.setCornerRadius(dp(cornerDp));
        content.setColor(bgColor);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(dp(cornerDp));
        mask.setColor(Color.WHITE);
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), content, mask));
        v.setPadding(padH, 0, padH, 0);
        if (v instanceof Button) {
            Button b = (Button) v;
            b.setTextColor(fgColor);
            Drawable[] ds = b.getCompoundDrawablesRelative();
            if (ds[0] != null) ds[0].setTint(fgColor);
        }
    }

    private Drawable loadIcon(String name, int sizeDp) {
        if (name == null) return null;
        int id = activity.getResources().getIdentifier(name, "drawable", activity.getPackageName());
        if (id == 0) return null;
        try {
            Drawable d = activity.getDrawable(id);
            if (d == null) return null;
            Drawable mut = d.mutate();
            int px = dp(sizeDp);
            mut.setBounds(0, 0, px, px);
            return mut;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void clickNative(String viewName) {
        View target = byName(activity, viewName);
        if (target != null) {
            target.performClick();
            return;
        }
        // Hidden native ribbon may be on another tab (OneNote defaults to Insert on page open);
        // select our active tab and retry once after the fragment transaction commits.
        selectNativeTab(activeMode <= MODE_VIEW ? activeMode : MODE_HOME);
        toolPillCard.post(() -> {
            View retried = byName(activity, viewName);
            if (retried != null) {
                retried.performClick();
            }
        });
    }

    private void dismissPopup() {
        if (activePopup != null) {
            try { activePopup.dismiss(); } catch (Throwable ignored) {}
            activePopup = null;
        }
    }

    private int dp(int v) {
        return TablePopups.dp(activity, v);
    }

    static View byName(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id != 0 ? activity.findViewById(id) : null;
    }
}
