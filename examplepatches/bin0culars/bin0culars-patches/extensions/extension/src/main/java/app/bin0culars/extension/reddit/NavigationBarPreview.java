package app.bin0culars.extension.reddit;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.PathInterpolator;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class NavigationBarPreview extends View {

    private static final float VIEW_CORNER_DP = 16f;
    private static final float PHONE_VIRTUAL_HEIGHT_DP = 140f;
    private static final float PHONE_BOTTOM_MARGIN_DP = 12f;
    private static final float TABLET_MEASURED_HEIGHT_DP = 220f;
    private static final float TABLET_DEFAULT_RAIL_WIDTH_DP = 96f;
    private static final float TABLET_RAIL_GAP_DP = 12f;
    private static final float TABLET_TAB_HEIGHT_DP = 64f;
    private static final float TABLET_OUTER_GAP_DP = 16f;
    private static final float ICON_SIZE_DP = 24f;
    private static final float LABEL_BELOW_ICON_OFFSET_DP = 9f;
    private static final float LABEL_BELOW_TEXT_OFFSET_DP = 12f;
    private static final float LABEL_INLINE_GAP_DP = 6f;
    private static final float LABEL_HORIZONTAL_PAD_DP = 8f;
    private static final float BASE_LABEL_SP = 10f;
    private static final float PLAIN_CAPSULE_RADIUS_DP = 18f;
    private static final float LIGHT_PILL_ALPHA = 0.07f;
    private static final float DARK_PILL_ALPHA = 0.14f;
    private static final long PILL_ANIM_DURATION_MS = 320L;
    private static final PathInterpolator PILL_INTERPOLATOR =
            new PathInterpolator(0.2f, 0f, 0f, 1f);

    private static final class TabItem {
        final String name;
        String label;
        final Drawable outlineIcon;
        final Drawable fillIcon;
        final RectF rect = new RectF();
        String ellipsizedLabel = "";
        Typeface labelTypeface = Typeface.DEFAULT;

        TabItem(String name, String label, Drawable outlineIcon, Drawable fillIcon) {
            this.name = name;
            this.label = label;
            this.outlineIcon = outlineIcon;
            this.fillIcon = fillIcon;
        }
    }

    // Isolated so Android 8-13 never resolve RenderNode unless blur is active on Android 14+.
    private static final class BlurState {
        final RenderNode sourceNode = new RenderNode("bin0culars_preview_source");
        final RenderNode capsuleNode = new RenderNode("bin0culars_preview_capsule");
        final RenderNode buttonNode = new RenderNode("bin0culars_preview_button");
        float capsuleRadius = -1f;
        float buttonRadius = -1f;
        int sourceWidth;
        int sourceHeight;
    }

    private final Paint pagePaint = new Paint();
    private final Paint card1Paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint card2Paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint decorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint capsulePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dividerPaint = new Paint();
    private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackIconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint searchIconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint labelPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint.FontMetrics fontMetrics = new Paint.FontMetrics();

    private final Path viewClipPath = new Path();
    private final Path blurClipPath = new Path();
    private final RectF capsuleRect = new RectF();
    private final RectF searchButtonRect = new RectF();
    private final RectF pillRect = new RectF();
    private final RectF card1Rect = new RectF();
    private final RectF card2Rect = new RectF();
    private final RectF[] decorRects = new RectF[8];
    private final int[] decorColors = new int[8];
    private final RectF tempRect = new RectF();

    private final List<TabItem> tabs = new ArrayList<>();
    private final float touchSlop;

    private List<String> customTabs;
    private String selectedTab;
    private int selectedIndex = -1;

    private float density = 1f;
    private boolean isTablet;
    private boolean glassOn;
    private boolean themeDark;
    private boolean glassDark;
    private boolean highContrast;
    private boolean roundEnds;
    private boolean inlineLabel;
    private boolean searchInBar;
    private boolean hasSearchButton;
    private float labelTextSizePx;
    private int pageColor;
    private int selectedColor;
    private int unselectedColor;
    private float capsuleRadius;

    private float virtualWidth;
    private float virtualHeight;
    private float scale = 1f;
    private int desiredHeight;

    private ValueAnimator pillAnimator;
    private float animFraction = 1f;
    private float fromPillLeft;
    private float fromPillRight;
    private float drawnPillLeft;
    private float drawnPillRight;

    private BlurState blurState;
    private boolean sourceDirty = true;

    private float downX;
    private float downY;
    private boolean trackingTap;

    public NavigationBarPreview(Context context) {
        super(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        for (int i = 0; i < decorRects.length; i++) {
            decorRects[i] = new RectF();
        }
        String cd = NavigationBarEditorDialog.getString(context, "bin0culars_nav_bar_preview");
        setContentDescription(cd.isEmpty() ? "Preview of the navigation bar" : cd);
        setClickable(true);
        setFocusable(true);

        pagePaint.setStyle(Paint.Style.FILL);
        card1Paint.setStyle(Paint.Style.FILL);
        card2Paint.setStyle(Paint.Style.FILL);
        decorPaint.setStyle(Paint.Style.FILL);
        capsulePaint.setStyle(Paint.Style.FILL);
        dividerPaint.setStyle(Paint.Style.FILL);
        pillPaint.setStyle(Paint.Style.FILL);

        fallbackIconPaint.setStyle(Paint.Style.STROKE);
        fallbackIconPaint.setStrokeCap(Paint.Cap.ROUND);

        searchIconPaint.setStyle(Paint.Style.STROKE);
        searchIconPaint.setStrokeCap(Paint.Cap.ROUND);

        labelPaint.setTextAlign(Paint.Align.CENTER);

        loadState();
    }

    public static boolean isSupported() {
        return BinocularsMods.hasSetting("glass_navigation")
                || BinocularsMods.hasSetting("nav_bar_tabs")
                || BinocularsMods.hasSetting("navigation_label_size")
                || BinocularsMods.hasSetting("high_contrast_navigation_buttons");
    }

    void setTabs(List<String> names) {
        customTabs = names != null ? new ArrayList<>(names) : null;
        refresh();
    }

    public void refresh() {
        int prevMeasuredHeight = getMeasuredHeight();
        loadState();
        int width = getWidth();
        if (width > 0) {
            updateGeometry(width, getHeight());
            if (desiredHeight != prevMeasuredHeight) {
                requestLayout();
            }
        } else {
            requestLayout();
        }
        sourceDirty = true;
        invalidate();
    }

    private void loadState() {
        density = GlassNavPatch.getDensity();
        isTablet = GlassSearch.isTablet(getContext());
        glassOn = BinocularsMods.isEnabled("glass_navigation");
        themeDark = GlassNavPatch.isDarkTheme();
        glassDark = GlassNavPatch.glassIsDark();
        highContrast = BinocularsMods.isEnabled("high_contrast_navigation_buttons");
        roundEnds = BinocularsMods.isEnabled("glass_navigation_round");
        String labelMode = BinocularsMods.getChoice("glass_navigation_label_mode");
        inlineLabel = !isTablet && glassOn && "selected_inline".equals(labelMode);

        int sizePct = BinocularsMods.getInt("navigation_label_size");
        if (sizePct <= 0) {
            sizePct = 100;
        }
        labelTextSizePx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                BASE_LABEL_SP * sizePct / 100f,
                getResources().getDisplayMetrics());

        pageColor = dynamicColor(themeDark ? 0xFF0E1113 : 0xFFFFFFFF);
        pagePaint.setColor(pageColor);
        selectedColor = dynamicColor(themeDark ? 0xFFEEF1F3 : 0xFF181C1F);
        if (highContrast) {
            boolean hcDark = glassOn ? glassDark : themeDark;
            unselectedColor = hcDark ? Color.WHITE : Color.BLACK;
        } else {
            unselectedColor = dynamicColor(themeDark ? 0xFF8BA2AD : 0xFF5C6C74);
        }

        fallbackIconPaint.setStrokeWidth(2f * density);

        loadTabs();
        hasSearchButton = glassOn && GlassSearch.isSettingEnabled() && !searchInBar;
        if (!glassOn || isTablet || !GlassSlidingPill.enabled()) {
            cancelPillAnimator();
            animFraction = 1f;
        }
    }

    private void loadTabs() {
        List<String> source;
        if (customTabs != null) {
            source = new ArrayList<>(customTabs);
        } else {
            source = new ArrayList<>();
            List<String> removed = new ArrayList<>();
            NavigationBarEditorPatch.computeTabLists(source, removed);
        }
        searchInBar = source.contains("Search");
        int cap = NavigationBarEditorPatch.getMaxVisibleTabs(searchInBar);
        List<String> capped = NavigationBarEditorPatch.capVisibleTabs(source, cap);

        Context context = getContext();
        Map<String, Integer> offeredTabs = NavigationBarEditorPatch.getOfferedTabs();
        if (sameTabNames(capped)) {
            for (TabItem item : tabs) {
                item.label = resolveLabel(context, item.name, offeredTabs);
            }
        } else {
            tabs.clear();
            for (String name : capped) {
                String label = resolveLabel(context, name, offeredTabs);
                Drawable[] icons = loadTabIcons(context, name);
                tabs.add(new TabItem(name, label, icons[0], icons[1]));
            }
        }
        ensureSelectionValid();
    }

    private boolean sameTabNames(List<String> names) {
        if (names.size() != tabs.size()) {
            return false;
        }
        for (int i = 0, n = names.size(); i < n; i++) {
            if (!names.get(i).equals(tabs.get(i).name)) {
                return false;
            }
        }
        return true;
    }

    private void ensureSelectionValid() {
        selectedIndex = indexOfTab(selectedTab);
        if (selectedIndex >= 0) {
            return;
        }
        cancelPillAnimator();
        animFraction = 1f;
        drawnPillLeft = 0f;
        drawnPillRight = 0f;
        int homeIndex = indexOfTab("Home");
        if (homeIndex >= 0) {
            selectedIndex = homeIndex;
            selectedTab = tabs.get(homeIndex).name;
        } else if (!tabs.isEmpty()) {
            selectedIndex = 0;
            selectedTab = tabs.get(0).name;
        } else {
            selectedTab = null;
        }
    }

    private int indexOfTab(String name) {
        if (name == null) {
            return -1;
        }
        for (int i = 0, n = tabs.size(); i < n; i++) {
            if (name.equals(tabs.get(i).name)) {
                return i;
            }
        }
        return -1;
    }

    private static String resolveLabel(
            Context context, String name, Map<String, Integer> offeredTabs) {
        String label = NavigationShortcuts.getBarLabel(context, name);
        if (label == null) {
            Integer resId = offeredTabs.get(name);
            label = NavigationBarEditorDialog.getTabLabel(context, name, resId != null ? resId : 0);
        }
        return label != null && !label.isEmpty() ? label : name;
    }

    private static Drawable[] loadTabIcons(Context context, String tabName) {
        Drawable outline = null;
        Drawable fill = null;
        String base = resolveIconBaseName(tabName);
        if (base != null) {
            int outlineId = NavigationBarEditorDialog.appDrawable(context, "icon_" + base);
            if (outlineId != 0) {
                Drawable d = context.getDrawable(outlineId);
                if (d != null) {
                    outline = d.mutate();
                }
            }
            if (!"Post".equals(tabName)) {
                int fillId = NavigationBarEditorDialog.appDrawable(context, "icon_" + base + "_fill");
                if (fillId != 0) {
                    Drawable d = context.getDrawable(fillId);
                    if (d != null) {
                        fill = d.mutate();
                    }
                }
            }
        }
        if (fill == null) {
            fill = outline;
        }
        if (outline == null) {
            outline = fill;
        }
        return new Drawable[] {outline, fill};
    }

    private static String resolveIconBaseName(String tabName) {
        switch (tabName) {
            case "Home":
                return "home";
            case "Communities":
            case "MyCommunities":
                return "communities";
            case "Answers":
                return "answers";
            case "Post":
                return "add";
            case "Chat":
                return "chat";
            case "Inbox":
            case "UnifiedInbox":
                return "notifications";
            case "Games":
                return "play";
            case "Profile":
                return "user";
            case "Search":
                return "search";
            default:
                String shortcutIcon = NavigationShortcuts.getIconName(tabName);
                if (shortcutIcon == null) {
                    return null;
                }
                if ("rslash".equals(shortcutIcon)) {
                    return "community";
                }
                if ("modqueue".equals(shortcutIcon)) {
                    return "mod_queue";
                }
                if ("customfeed".equals(shortcutIcon)) {
                    return "custom_feed";
                }
                return shortcutIcon;
        }
    }

    private static int dynamicColor(int argb) {
        return (int) (DynamicColorsPatch.color(argb & 0xFFFFFFFFL) >>> 32);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int width = widthMode == MeasureSpec.UNSPECIFIED
                ? getResources().getDisplayMetrics().widthPixels
                : widthSize;
        computeDimensions(width);
        int measuredHeight = resolveSize(Math.max(1, desiredHeight), heightMeasureSpec);
        if (isTablet && virtualHeight > 0f) {
            scale = Math.min(1f, measuredHeight / virtualHeight);
            virtualWidth = scale > 0f ? width / scale : virtualWidth;
        }
        setMeasuredDimension(width, measuredHeight);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            updateGeometry(w, h);
            sourceDirty = true;
        }
    }

    private void computeDimensions(int viewWidth) {
        if (isTablet) {
            float railW = GlassNavPatch.railWidthPx > 0f
                    ? GlassNavPatch.railWidthPx
                    : TABLET_DEFAULT_RAIL_WIDTH_DP * density;
            float sideGap = TABLET_RAIL_GAP_DP * density;
            float capW = Math.max(0f, railW - 2f * sideGap);
            int n = tabs.size();
            float capH = n > 0
                    ? (n * TABLET_TAB_HEIGHT_DP + (n + 1) * TABLET_RAIL_GAP_DP) * density
                    : 2f * sideGap;
            float bottom = TABLET_OUTER_GAP_DP * density
                    + capH
                    + (hasSearchButton ? (TABLET_OUTER_GAP_DP * density + capW) : 0f);
            virtualHeight = bottom + TABLET_OUTER_GAP_DP * density;
            desiredHeight = Math.round(TABLET_MEASURED_HEIGHT_DP * density);
            scale = virtualHeight > 0f ? Math.min(1f, desiredHeight / virtualHeight) : 1f;
            virtualWidth = (viewWidth > 0 && scale > 0f) ? viewWidth / scale : railW;
        } else {
            float w = getResources().getDisplayMetrics().widthPixels;
            if (w <= 0f) {
                w = viewWidth > 0 ? viewWidth : 1080f;
            }
            virtualWidth = w;
            virtualHeight = PHONE_VIRTUAL_HEIGHT_DP * density;
            scale = viewWidth > 0 ? viewWidth / virtualWidth : 1f;
            desiredHeight = Math.round(virtualHeight * scale);
        }
    }

    private void updateGeometry(int viewWidth, int viewHeight) {
        computeDimensions(viewWidth);
        if (isTablet && viewHeight > 0 && virtualHeight > 0f) {
            scale = Math.min(1f, viewHeight / virtualHeight);
            virtualWidth = scale > 0f ? viewWidth / scale : virtualWidth;
        }
        float clipRadius = VIEW_CORNER_DP * density;
        viewClipPath.reset();
        tempRect.set(0f, 0f, viewWidth, viewHeight);
        viewClipPath.addRoundRect(tempRect, clipRadius, clipRadius, Path.Direction.CW);

        updateRects();
        updateFakeFeed();
    }

    private void updateRects() {
        if (isTablet) {
            updateTabletRects();
        } else {
            updatePhoneRects();
        }
        if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) {
            mirrorRectX(capsuleRect, virtualWidth);
            mirrorRectX(searchButtonRect, virtualWidth);
            for (TabItem item : tabs) {
                mirrorRectX(item.rect, virtualWidth);
            }
        }
        updateEllipsizedLabels();
    }

    private void updatePhoneRects() {
        int n = tabs.size();
        if (glassOn) {
            float capH = GlassNavPatch.capsuleHeightPx();
            float sideGap = GlassNavPatch.capsuleSideGapPx(virtualWidth);
            float left = sideGap;
            float capW = virtualWidth - 2f * sideGap;
            float bottom = virtualHeight - PHONE_BOTTOM_MARGIN_DP * density - GlassBlur.liftPx();
            float top = bottom - capH;
            if (hasSearchButton) {
                float diameter = capH;
                float reserve = diameter + GlassSearch.BUTTON_GAP_DP * density;
                boolean onLeft = GlassSearch.isButtonOnLeft();
                capW = Math.max(0f, capW - reserve);
                if (onLeft) {
                    left += reserve;
                }
                float btnLeft = onLeft ? sideGap : (virtualWidth - sideGap - diameter);
                searchButtonRect.set(btnLeft, top, btnLeft + diameter, bottom);
            } else {
                searchButtonRect.setEmpty();
            }
            capsuleRect.set(left, top, left + capW, bottom);
            capsuleRadius = roundEnds ? capH / 2f : PLAIN_CAPSULE_RADIUS_DP * density;
            if (n > 0 && capW > 0f) {
                if (inlineLabel && n >= 2 && selectedIndex >= 0) {
                    float unit = capW / (n + 1);
                    float x = left;
                    for (int i = 0; i < n; i++) {
                        float tw = i == selectedIndex ? (capW - unit * (n - 1)) : unit;
                        tabs.get(i).rect.set(x, top, x + tw, bottom);
                        x += tw;
                    }
                } else {
                    float tw = capW / n;
                    for (int i = 0; i < n; i++) {
                        float x = left + i * tw;
                        tabs.get(i).rect.set(x, top, x + tw, bottom);
                    }
                }
            }
        } else {
            searchButtonRect.setEmpty();
            float barTop = virtualHeight
                    - (GlassNavPatch.BAR_ROW_HEIGHT_DP + PHONE_BOTTOM_MARGIN_DP) * density;
            float rowBottom = virtualHeight - PHONE_BOTTOM_MARGIN_DP * density;
            capsuleRect.set(0f, barTop, virtualWidth, virtualHeight);
            capsuleRadius = 0f;
            if (n > 0) {
                float tw = virtualWidth / n;
                for (int i = 0; i < n; i++) {
                    float x = i * tw;
                    tabs.get(i).rect.set(x, barTop, x + tw, rowBottom);
                }
            }
        }
    }

    private void updateTabletRects() {
        float railW = GlassNavPatch.railWidthPx > 0f
                ? GlassNavPatch.railWidthPx
                : TABLET_DEFAULT_RAIL_WIDTH_DP * density;
        float sideGap = TABLET_RAIL_GAP_DP * density;
        float capW = Math.max(0f, railW - 2f * sideGap);
        int n = tabs.size();
        float capH = n > 0
                ? (n * TABLET_TAB_HEIGHT_DP + (n + 1) * TABLET_RAIL_GAP_DP) * density
                : 2f * sideGap;
        float capTop = TABLET_OUTER_GAP_DP * density;
        float capBottom = capTop + capH;

        if (glassOn) {
            capsuleRect.set(sideGap, capTop, sideGap + capW, capBottom);
            capsuleRadius = roundEnds ? capW / 2f : PLAIN_CAPSULE_RADIUS_DP * density;
            if (hasSearchButton) {
                float diameter = capW;
                float btnLeft = (railW - diameter) / 2f;
                float btnTop = capBottom + TABLET_OUTER_GAP_DP * density;
                searchButtonRect.set(btnLeft, btnTop, btnLeft + diameter, btnTop + diameter);
            } else {
                searchButtonRect.setEmpty();
            }
        } else {
            capsuleRect.set(0f, 0f, railW, virtualHeight);
            capsuleRadius = 0f;
            searchButtonRect.setEmpty();
        }

        float y = capTop + TABLET_RAIL_GAP_DP * density;
        float tabH = TABLET_TAB_HEIGHT_DP * density;
        for (int i = 0; i < n; i++) {
            tabs.get(i).rect.set(sideGap, y, sideGap + capW, y + tabH);
            y += tabH + TABLET_RAIL_GAP_DP * density;
        }
    }

    private static void mirrorRectX(RectF rect, float width) {
        if (!rect.isEmpty()) {
            rect.set(width - rect.right, rect.top, width - rect.left, rect.bottom);
        }
    }

    private void updateEllipsizedLabels() {
        labelPaint.setTextSize(labelTextSizePx);
        for (int i = 0, n = tabs.size(); i < n; i++) {
            TabItem item = tabs.get(i);
            boolean sel = i == selectedIndex;
            item.labelTypeface = sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
            labelPaint.setTypeface(item.labelTypeface);
            float maxW = item.rect.width() - LABEL_HORIZONTAL_PAD_DP * density;
            if (sel && inlineLabel) {
                maxW -= (ICON_SIZE_DP + LABEL_INLINE_GAP_DP) * density;
            }
            maxW = Math.max(0f, maxW);
            item.ellipsizedLabel = maxW > 0f
                    ? TextUtils.ellipsize(item.label, labelPaint, maxW, TextUtils.TruncateAt.END)
                            .toString()
                    : "";
        }
    }

    private void updateFakeFeed() {
        float pad = 10f * density;
        float gap = 8f * density;
        float extendBottom = virtualHeight + 16f * density;
        if (isTablet) {
            float midY = virtualHeight / 2f;
            card1Rect.set(pad, pad, virtualWidth - pad, midY - gap / 2f);
            card2Rect.set(pad, midY + gap / 2f, virtualWidth - pad, extendBottom);
        } else {
            float midX = virtualWidth / 2f;
            card1Rect.set(pad, pad, midX - gap / 2f, extendBottom);
            card2Rect.set(midX + gap / 2f, pad, virtualWidth - pad, extendBottom);
        }

        card1Paint.setShader(new LinearGradient(
                card1Rect.left, card1Rect.top, card1Rect.right, card1Rect.bottom,
                0xFF1D4ED8, 0xFF06B6D4, Shader.TileMode.CLAMP));
        card2Paint.setShader(new LinearGradient(
                card2Rect.left, card2Rect.top, card2Rect.right, card2Rect.bottom,
                0xFFE11D48, 0xFFF97316, Shader.TileMode.CLAMP));

        setupCardDecor(0, card1Rect, true);
        setupCardDecor(4, card2Rect, false);

        if (isTablet && getLayoutDirection() == LAYOUT_DIRECTION_RTL) {
            mirrorRectX(card1Rect, virtualWidth);
            mirrorRectX(card2Rect, virtualWidth);
            for (RectF r : decorRects) {
                mirrorRectX(r, virtualWidth);
            }
        }
    }

    private void setupCardDecor(int offset, RectF card, boolean lightPrimary) {
        int primary = lightPrimary ? 0xEBFFFFFF : 0xCC0F172A;
        int secondary = lightPrimary ? 0xB30F172A : 0xEBFFFFFF;
        float r = 16f * density;
        float cx = card.left + 30f * density;
        float cy = isTablet ? card.centerY() : (card.bottom - 58f * density);
        decorRects[offset].set(cx - r, cy - r, cx + r, cy + r);
        decorColors[offset] = primary;

        float lineStart = cx + r + 10f * density;
        float lineEnd = Math.min(card.right - 14f * density, lineStart + 110f * density);
        float yBase = isTablet ? (cy - 22f * density) : (card.bottom - 72f * density);
        float lineH = 8f * density;

        decorRects[offset + 1].set(lineStart, yBase, lineEnd, yBase + lineH);
        decorColors[offset + 1] = primary;

        decorRects[offset + 2].set(
                card.left + 14f * density,
                yBase + 18f * density,
                Math.min(card.right - 14f * density, card.left + 140f * density),
                yBase + 18f * density + lineH);
        decorColors[offset + 2] = secondary;

        decorRects[offset + 3].set(
                card.left + 14f * density,
                yBase + 36f * density,
                Math.min(card.right - 14f * density, card.left + 110f * density),
                yBase + 36f * density + lineH);
        decorColors[offset + 3] = primary;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int vw = getWidth();
        int vh = getHeight();
        if (vw <= 0 || vh <= 0 || scale <= 0f || virtualWidth <= 0f || virtualHeight <= 0f) {
            return;
        }
        canvas.save();
        try {
            canvas.clipPath(viewClipPath);
            canvas.scale(scale, scale);

            drawPageAndFeed(canvas);

            if (glassOn) {
                boolean doBlur = GlassBlur.blurActive() && canvas.isHardwareAccelerated();
                if (doBlur) {
                    ensureBlurSource();
                }
                drawGlassShape(canvas, capsuleRect, capsuleRadius, true, doBlur);
                if (!searchButtonRect.isEmpty()) {
                    drawGlassShape(
                            canvas,
                            searchButtonRect,
                            searchButtonRect.height() / 2f,
                            false,
                            doBlur);
                }
                drawSelectedPill(canvas);
            } else {
                drawPlainBar(canvas);
            }

            drawTabs(canvas);

            if (glassOn && !searchButtonRect.isEmpty()) {
                drawSearchMagnifier(canvas);
            }
        } finally {
            canvas.restore();
        }
    }

    private void drawPageAndFeed(Canvas canvas) {
        canvas.drawRect(0f, 0f, virtualWidth, virtualHeight, pagePaint);
        float cardRadius = 14f * density;
        canvas.drawRoundRect(card1Rect, cardRadius, cardRadius, card1Paint);
        canvas.drawRoundRect(card2Rect, cardRadius, cardRadius, card2Paint);
        float lineRadius = 4f * density;
        for (int i = 0; i < decorRects.length; i++) {
            RectF r = decorRects[i];
            if (r.isEmpty()) {
                continue;
            }
            decorPaint.setColor(decorColors[i]);
            if (i == 0 || i == 4) {
                canvas.drawOval(r, decorPaint);
            } else {
                canvas.drawRoundRect(r, lineRadius, lineRadius, decorPaint);
            }
        }
    }

    private void drawGlassShape(
            Canvas canvas, RectF rect, float radius, boolean isCapsule, boolean doBlur) {
        float w = rect.width();
        float h = rect.height();
        if (w <= 0f || h <= 0f) {
            return;
        }
        GlassStyle.drawShadow(canvas, rect.left, rect.top, w, h, radius);
        if (doBlur) {
            drawShapeBlur(canvas, rect, radius, isCapsule);
        }
        capsulePaint.setColor((int) (GlassNavPatch.getCapsuleColor() >>> 32));
        canvas.drawRoundRect(rect, radius, radius, capsulePaint);
        GlassShine.drawFinish(canvas, rect.left, rect.top, w, h, radius);
    }

    private void ensureBlurSource() {
        if (blurState == null) {
            blurState = new BlurState();
        }
        int sw = (int) Math.ceil(virtualWidth);
        int sh = (int) Math.ceil(virtualHeight);
        if (sw <= 0 || sh <= 0) {
            return;
        }
        if (!sourceDirty
                && blurState.sourceWidth == sw
                && blurState.sourceHeight == sh
                && blurState.sourceNode.hasDisplayList()) {
            return;
        }
        blurState.sourceNode.setPosition(0, 0, sw, sh);
        RecordingCanvas rec = blurState.sourceNode.beginRecording(sw, sh);
        try {
            drawPageAndFeed(rec);
        } finally {
            blurState.sourceNode.endRecording();
        }
        blurState.sourceWidth = sw;
        blurState.sourceHeight = sh;
        sourceDirty = false;
    }

    private void drawShapeBlur(Canvas canvas, RectF rect, float radius, boolean isCapsule) {
        if (blurState == null || !blurState.sourceNode.hasDisplayList()) {
            return;
        }
        RenderNode target = isCapsule ? blurState.capsuleNode : blurState.buttonNode;
        float prevRadius = isCapsule ? blurState.capsuleRadius : blurState.buttonRadius;
        float nextRadius = GlassBlur.recordBlurInto(
                target,
                prevRadius,
                rect.left,
                rect.top,
                rect.width(),
                rect.height(),
                radius,
                blurState.sourceNode);
        if (isCapsule) {
            blurState.capsuleRadius = nextRadius;
        } else {
            blurState.buttonRadius = nextRadius;
        }
        if (!target.hasDisplayList()) {
            return;
        }
        int m = GlassBlur.marginPx();
        canvas.save();
        try {
            blurClipPath.reset();
            blurClipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
            canvas.clipPath(blurClipPath);
            canvas.translate(rect.left - m, rect.top - m);
            canvas.drawRenderNode(target);
        } finally {
            canvas.restore();
        }
    }

    private void drawPlainBar(Canvas canvas) {
        int surface = DynamicColorsPatch.surfaceArgb(themeDark);
        capsulePaint.setColor(surface != 0 ? surface : pageColor);
        canvas.drawRect(capsuleRect, capsulePaint);
        if (!isTablet) {
            int lineAlpha = Math.round(255f * 0.12f);
            dividerPaint.setColor((selectedColor & 0x00FFFFFF) | (lineAlpha << 24));
            canvas.drawRect(0f, capsuleRect.top, virtualWidth, capsuleRect.top + 1f, dividerPaint);
        }
    }

    private void drawSelectedPill(Canvas canvas) {
        if (selectedIndex < 0 || selectedIndex >= tabs.size()) {
            return;
        }
        RectF tab = tabs.get(selectedIndex).rect;
        float inset = GlassPill.NAV_PILL_INSET_DP * density;
        float targetLeft = tab.left + inset;
        float targetRight = tab.right - inset;
        float pillTop = (isTablet ? tab.top : capsuleRect.top) + inset;
        float pillBottom = (isTablet ? tab.bottom : capsuleRect.bottom) - inset;
        float pillHeight = pillBottom - pillTop;
        if (targetRight <= targetLeft || pillHeight <= 0f) {
            return;
        }
        float left;
        float right;
        if (animFraction >= 1f || drawnPillRight <= drawnPillLeft) {
            left = targetLeft;
            right = targetRight;
        } else {
            left = fromPillLeft + (targetLeft - fromPillLeft) * animFraction;
            right = fromPillRight + (targetRight - fromPillRight) * animFraction;
        }
        drawnPillLeft = left;
        drawnPillRight = right;
        pillRect.set(left, pillTop, right, pillBottom);

        float pillWidth = right - left;
        float roundRadius = isTablet ? Math.min(pillWidth, pillHeight) / 2f : pillHeight / 2f;
        float radius = roundEnds
                ? roundRadius
                : (GlassPill.CAPSULE_CORNER_RADIUS_DP - GlassPill.NAV_PILL_INSET_DP) * density;

        int alpha = Math.round(255f * (glassDark ? DARK_PILL_ALPHA : LIGHT_PILL_ALPHA));
        pillPaint.setColor((alpha << 24) | (glassDark ? 0xFFFFFF : 0x000000));
        canvas.drawRoundRect(pillRect, radius, radius, pillPaint);
    }

    private void drawTabs(Canvas canvas) {
        float iconSize = ICON_SIZE_DP * density;
        float halfIcon = iconSize / 2f;
        boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;

        labelPaint.setTextSize(labelTextSizePx);

        for (int i = 0, n = tabs.size(); i < n; i++) {
            TabItem item = tabs.get(i);
            RectF r = item.rect;
            if (r.isEmpty()) {
                continue;
            }
            boolean selected = i == selectedIndex;
            int fg = selected ? selectedColor : unselectedColor;
            boolean showLabel = GlassNavPatch.showLabel(selected) && !item.ellipsizedLabel.isEmpty();
            float cx = r.centerX();
            float cy = r.centerY();
            Drawable icon = selected ? item.fillIcon : item.outlineIcon;

            if (showLabel && selected && inlineLabel) {
                labelPaint.setTypeface(item.labelTypeface);
                labelPaint.setColor(fg);
                labelPaint.getFontMetrics(fontMetrics);
                float labelW = labelPaint.measureText(item.ellipsizedLabel);
                float gap = LABEL_INLINE_GAP_DP * density;
                float totalW = iconSize + gap + labelW;
                float startX = cx - totalW / 2f;
                float iconLeft = rtl ? (startX + labelW + gap) : startX;
                float textCx = rtl ? (startX + labelW / 2f) : (startX + iconSize + gap + labelW / 2f);

                drawTabIcon(canvas, icon, iconLeft, cy - halfIcon, iconSize, fg);
                float baseline = cy - (fontMetrics.ascent + fontMetrics.descent) / 2f;
                canvas.drawText(item.ellipsizedLabel, textCx, baseline, labelPaint);
            } else if (showLabel) {
                float iconCy = cy - LABEL_BELOW_ICON_OFFSET_DP * density;
                float textCy = cy + LABEL_BELOW_TEXT_OFFSET_DP * density;
                drawTabIcon(canvas, icon, cx - halfIcon, iconCy - halfIcon, iconSize, fg);

                labelPaint.setTypeface(item.labelTypeface);
                labelPaint.setColor(fg);
                labelPaint.getFontMetrics(fontMetrics);
                float baseline = textCy - (fontMetrics.ascent + fontMetrics.descent) / 2f;
                canvas.drawText(item.ellipsizedLabel, cx, baseline, labelPaint);
            } else {
                drawTabIcon(canvas, icon, cx - halfIcon, cy - halfIcon, iconSize, fg);
            }
        }
    }

    private void drawTabIcon(
            Canvas canvas, Drawable icon, float left, float top, float size, int tint) {
        if (icon != null) {
            icon.setBounds(
                    Math.round(left),
                    Math.round(top),
                    Math.round(left + size),
                    Math.round(top + size));
            icon.setTint(tint);
            icon.draw(canvas);
        } else {
            float inset = 3f * density;
            float corner = 4f * density;
            tempRect.set(left + inset, top + inset, left + size - inset, top + size - inset);
            fallbackIconPaint.setColor(tint);
            canvas.drawRoundRect(tempRect, corner, corner, fallbackIconPaint);
        }
    }

    private void drawSearchMagnifier(Canvas canvas) {
        float cx = searchButtonRect.centerX();
        float cy = searchButtonRect.centerY();
        searchIconPaint.setColor(glassDark ? Color.WHITE : Color.BLACK);
        searchIconPaint.setStrokeWidth(2.0f * density);
        float lensRadius = 7.0f * density;
        float lensCx = cx - 2.0f * density;
        float lensCy = cy - 2.0f * density;
        canvas.drawCircle(lensCx, lensCy, lensRadius, searchIconPaint);
        float offset = lensRadius * 0.70710678f;
        canvas.drawLine(
                lensCx + offset,
                lensCy + offset,
                cx + 9.0f * density,
                cy + 9.0f * density,
                searchIconPaint);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                trackingTap = true;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (trackingTap) {
                    float dx = event.getX() - downX;
                    float dy = event.getY() - downY;
                    if (dx * dx + dy * dy > touchSlop * touchSlop) {
                        trackingTap = false;
                    }
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (trackingTap && scale > 0f) {
                    trackingTap = false;
                    handleTap(event.getX() / scale, event.getY() / scale);
                    performClick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                trackingTap = false;
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void handleTap(float vx, float vy) {
        for (int i = 0, n = tabs.size(); i < n; i++) {
            TabItem item = tabs.get(i);
            if (!item.rect.contains(vx, vy)) {
                continue;
            }
            if ("Post".equals(item.name) || i == selectedIndex) {
                return;
            }
            boolean animate = glassOn
                    && !isTablet
                    && GlassSlidingPill.enabled()
                    && drawnPillRight > drawnPillLeft
                    && animatorsEnabled();
            if (animate) {
                fromPillLeft = drawnPillLeft;
                fromPillRight = drawnPillRight;
            }
            selectedIndex = i;
            selectedTab = item.name;
            updateRects();
            if (animate) {
                startPillAnimator();
            } else {
                cancelPillAnimator();
                animFraction = 1f;
                invalidate();
            }
            return;
        }
    }

    private void startPillAnimator() {
        ValueAnimator anim = pillAnimator;
        if (anim == null) {
            anim = ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(PILL_ANIM_DURATION_MS);
            anim.setInterpolator(PILL_INTERPOLATOR);
            anim.addUpdateListener(a -> {
                animFraction = a.getAnimatedFraction();
                invalidate();
            });
            pillAnimator = anim;
        }
        anim.cancel();
        animFraction = 0f;
        anim.start();
    }

    private void cancelPillAnimator() {
        if (pillAnimator != null) {
            pillAnimator.cancel();
        }
    }

    private static boolean animatorsEnabled() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelPillAnimator();
        super.onDetachedFromWindow();
    }
}
