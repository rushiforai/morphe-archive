package dev.electroundead.gboardvoice;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.transition.ChangeBounds;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * Live 4-tab editor controller embedded directly inside the dictation overlay.
 * Supports SwiftKey-style one-hand docking, continuous width/height/bottom-offset sliders
 * with real-time in-place preview updates, two-row action customization, and eyes-free gestures.
 */
final class VoicePanelEditorController {
    static final int TAB_BUTTONS = 0;
    static final int TAB_BLOCKS = 1;
    static final int TAB_STYLE = 2;
    static final int TAB_GESTURES = 3;

    private static final int PICKER_NONE = 0;
    private static final int PICKER_ADD = 1;
    private static final int PICKER_REPLACE = 2;

    interface Callbacks {
        void onDraftChanged();
        void onLiveDimensionsChanged(VoicePanelConfig draft);
        void onSave(VoicePanelConfig config);
        void onCancel();
    }

    private VoicePanelConfig draft;
    private final Callbacks callbacks;
    private int activeTab = TAB_BUTTONS;
    private int selectedRow = -1;
    private int selectedIndex = -1;
    private int pickerMode = PICKER_NONE;
    private int pickerTargetRow = 0;
    private int expandedGestureSlot = -1;
    private boolean gestureEditBoundsMode = true;
    private int savedScrollY = 0;
    private boolean suppressScrollCapture = false;
    private Context liveCtx;
    private LinearLayout liveDock;
    private TextView[] liveTabs;
    private TextView liveResetBtn;
    private TextView liveCancelBtn;
    private TextView liveSaveBtn;
    private View liveTopFade;
    private View liveBottomFade;
    private FrameLayout liveScrollHost;
    private ScrollView liveBodyScroll;
    private LinearLayout liveBody;
    private int liveBodyHeightPx;

    VoicePanelEditorController(VoicePanelConfig initial, Callbacks callbacks) {
        this(initial, TAB_BUTTONS, callbacks);
    }

    VoicePanelEditorController(VoicePanelConfig initial, int initialTab, Callbacks callbacks) {
        this.draft = initial == null ? VoicePanelConfig.defaultConfig() : initial.copy();
        this.activeTab = (initialTab >= TAB_BUTTONS && initialTab <= TAB_GESTURES) ? initialTab : TAB_BUTTONS;
        this.callbacks = callbacks;
    }

    void openTab(int tab) {
        if (tab < TAB_BUTTONS || tab > TAB_GESTURES) return;
        switchTabInPlace(tab);
    }

    int getActiveTab() {
        return activeTab;
    }

    boolean isGestureEditBoundsMode() {
        return gestureEditBoundsMode;
    }

    void setGestureEditBoundsMode(boolean editing) {
        if (this.gestureEditBoundsMode != editing) {
            this.gestureEditBoundsMode = editing;
            callbacks.onDraftChanged();
        }
    }

    private void switchTabInPlace(int tabIdx) {
        if (tabIdx == activeTab && liveBody != null) return;
        activeTab = tabIdx;
        savedScrollY = 0;
        if (tabIdx != TAB_BUTTONS) {
            pickerMode = PICKER_NONE;
        }
        if (tabIdx != TAB_GESTURES) {
            expandedGestureSlot = -1;
        }
        if (liveBody != null && liveScrollHost != null && liveCtx != null && liveTabs != null) {
            VoicePanelTheme.Palette p = VoicePanelTheme.resolvePalette(liveCtx, draft);
            for (int i = 0; i < liveTabs.length; i++) {
                TextView tab = liveTabs[i];
                if (tab == null) continue;
                boolean active = (activeTab == i);
                tab.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                tab.setTextColor(active ? Color.WHITE : p.fgCol);
                tab.setBackground(VoicePanelTheme.makeRipplePill(
                        liveCtx,
                        active ? p.accentFill : p.editorCardCol,
                        active ? p.accentFill : p.editorStrokeCol,
                        1, 10, p.rippleCol));
            }
            TransitionSet set = new TransitionSet();
            set.setOrdering(TransitionSet.ORDERING_TOGETHER);
            PathInterpolator interp = new PathInterpolator(0.2f, 0f, 0f, 1f);
            ChangeBounds cb = new ChangeBounds();
            cb.setDuration(150L);
            cb.setInterpolator(interp);
            Fade fadeOut = new Fade(Fade.OUT);
            fadeOut.setDuration(80L);
            fadeOut.setInterpolator(interp);
            Fade fadeIn = new Fade(Fade.IN);
            fadeIn.setDuration(140L);
            fadeIn.setInterpolator(interp);
            set.addTransition(cb);
            set.addTransition(fadeOut);
            set.addTransition(fadeIn);
            TransitionManager.endTransitions(liveScrollHost);
            TransitionManager.beginDelayedTransition(liveScrollHost, set);

            liveBody.removeAllViews();
            if (activeTab == TAB_BUTTONS) {
                buildButtonsTab(liveCtx, liveBody, p);
            } else if (activeTab == TAB_BLOCKS) {
                buildBlocksTab(liveCtx, liveBody, p);
            } else if (activeTab == TAB_STYLE) {
                buildStyleTab(liveCtx, liveBody, p);
            } else {
                buildGesturesTab(liveCtx, liveBody, p);
            }
            if (liveBodyScroll != null) {
                liveBodyScroll.scrollTo(0, 0);
            }
            if (liveTopFade != null) {
                liveTopFade.setVisibility(View.INVISIBLE);
            }
            return;
        }
        callbacks.onDraftChanged();
    }

    VoicePanelConfig getDraft() {
        return draft;
    }

    int getSelectedRow() {
        return selectedRow;
    }

    int getSelectedIndex() {
        return selectedIndex;
    }

    void onPreviewButtonClicked(int rowIndex, int index) {
        List<String> row = draft.getRow(rowIndex);
        if (index < 0 || index >= row.size()) return;
        if (activeTab != TAB_BUTTONS) savedScrollY = 0;
        activeTab = TAB_BUTTONS;
        pickerMode = PICKER_NONE;
        if (selectedRow == rowIndex && selectedIndex == index) {
            selectedRow = -1;
            selectedIndex = -1;
        } else {
            selectedRow = rowIndex;
            selectedIndex = index;
        }
        callbacks.onDraftChanged();
    }

    void onPreviewAddClicked(int rowIndex) {
        if (activeTab != TAB_BUTTONS) savedScrollY = 0;
        activeTab = TAB_BUTTONS;
        selectedRow = -1;
        selectedIndex = -1;
        pickerMode = PICKER_ADD;
        pickerTargetRow = rowIndex;
        callbacks.onDraftChanged();
    }

    boolean isPickerOpen() {
        return pickerMode != PICKER_NONE;
    }

    static boolean isLandscapeSplitDimensions(boolean landscapeOrientation, int widthDp, int heightDp) {
        return (landscapeOrientation || widthDp > heightDp) && widthDp >= 540 && heightDp < 540;
    }

    static int computeBodyHeightDp(boolean landscapeSplit, int screenHeightDp, boolean pickerOpen) {
        return computeBodyHeightDp(landscapeSplit, screenHeightDp, pickerOpen, 0, VoicePanelConfig.HEIGHT_SCALE_STANDARD);
    }

    static int computeBodyHeightDp(
            boolean landscapeSplit,
            int screenHeightDp,
            boolean pickerOpen,
            int bottomInsetDp,
            int heightScale) {
        int usableH = Math.max(280, screenHeightDp - Math.max(0, bottomInsetDp));
        if (landscapeSplit) {
            int available = Math.max(112, usableH - 174);
            return Math.min(184, available);
        }
        int desired = pickerOpen ? 232 : 226;
        int extraPreviewDp = Math.max(0, Math.round((heightScale - 100) * 0.9f));
        int budget = usableH - (420 + extraPreviewDp);
        if (screenHeightDp > 0 && budget < desired) {
            return Math.max(116, Math.min(desired, budget));
        }
        return desired;
    }

    View buildEditorDock(Context ctx) {
        return buildEditorDock(ctx, 0);
    }

    View buildEditorDock(Context ctx, int bodyHeightPxOverride) {
        VoicePanelTheme.Palette p = VoicePanelTheme.resolvePalette(ctx, draft);
        int dp = VoicePanelTheme.dp(ctx, 1);

        LinearLayout dock = new LinearLayout(ctx);
        dock.setOrientation(LinearLayout.VERTICAL);
        dock.setClickable(true);
        dock.setFocusable(false);
        dock.setPadding(VoicePanelTheme.dp(ctx, 10), VoicePanelTheme.dp(ctx, 8),
                VoicePanelTheme.dp(ctx, 10), VoicePanelTheme.dp(ctx, 8));

        GradientDrawable dockBg = new GradientDrawable();
        dockBg.setColor(p.editorBgCol);
        dockBg.setCornerRadius(VoicePanelTheme.dp(ctx, 14));
        dockBg.setStroke(dp, p.editorStrokeCol);
        dock.setBackground(dockBg);

        // 1. Tab bar: [Кнопки] [Блоки] [Стиль] [Жесты]
        liveCtx = ctx;
        LinearLayout tabRow = new LinearLayout(ctx);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setGravity(Gravity.CENTER_VERTICAL);
        String[] tabLabels = {"Кнопки", "Блоки", "Стиль", "Жесты"};
        liveTabs = new TextView[tabLabels.length];
        for (int i = 0; i < tabLabels.length; i++) {
            final int tabIdx = i;
            boolean active = (activeTab == i);
            TextView tab = new TextView(ctx);
            liveTabs[i] = tab;
            tab.setText(tabLabels[i]);
            tab.setContentDescription("Вкладка " + tabLabels[i]);
            tab.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tab.setTextColor(active ? Color.WHITE : p.fgCol);
            tab.setGravity(Gravity.CENTER);
            tab.setMaxLines(1);
            tab.setHorizontallyScrolling(false);
            tab.setEllipsize(TextUtils.TruncateAt.END);
            tab.setPadding(VoicePanelTheme.dp(ctx, 4), VoicePanelTheme.dp(ctx, 7),
                    VoicePanelTheme.dp(ctx, 4), VoicePanelTheme.dp(ctx, 7));
            applyChipAutoSize(tab, 8, 11);
            tab.setClickable(true);
            tab.setFocusable(false);
            tab.setBackground(VoicePanelTheme.makeRipplePill(
                    ctx,
                    active ? p.accentFill : p.editorCardCol,
                    active ? p.accentFill : p.editorStrokeCol,
                    1, 10, p.rippleCol));
            tab.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                switchTabInPlace(tabIdx);
            });
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < tabLabels.length - 1) tlp.rightMargin = VoicePanelTheme.dp(ctx, 5);
            tabRow.addView(tab, tlp);
        }
        LinearLayout.LayoutParams tabRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tabRowLp.bottomMargin = VoicePanelTheme.dp(ctx, 8);
        dock.addView(tabRow, tabRowLp);

        // 2. Scrollable tab body with soft bottom fade so sliders never appear sheared
        FrameLayout scrollHost = new FrameLayout(ctx);
        ScrollView bodyScroll = new ScrollView(ctx);
        bodyScroll.setVerticalScrollBarEnabled(true);
        bodyScroll.setVerticalFadingEdgeEnabled(true);
        bodyScroll.setFadingEdgeLength(VoicePanelTheme.dp(ctx, 12));
        bodyScroll.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);
        bodyScroll.setClipToPadding(true);
        bodyScroll.setFillViewport(false);
        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, VoicePanelTheme.dp(ctx, 2), VoicePanelTheme.dp(ctx, 2), VoicePanelTheme.dp(ctx, 12));

        if (activeTab == TAB_BUTTONS) {
            buildButtonsTab(ctx, body, p);
        } else if (activeTab == TAB_BLOCKS) {
            buildBlocksTab(ctx, body, p);
        } else if (activeTab == TAB_STYLE) {
            buildStyleTab(ctx, body, p);
        } else {
            buildGesturesTab(ctx, body, p);
        }
        bodyScroll.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final int targetScrollY = savedScrollY;
        bodyScroll.post(() -> bodyScroll.scrollTo(0, targetScrollY));

        scrollHost.addView(bodyScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        liveScrollHost = scrollHost;
        liveBodyScroll = bodyScroll;
        liveBody = body;

        int fadeBase = p.editorBgCol;
        int fadeTransparent = fadeBase & 0x00FFFFFF;
        View topFade = new View(ctx);
        topFade.setClickable(false);
        topFade.setFocusable(false);
        topFade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{fadeBase, fadeTransparent}));
        topFade.setVisibility(targetScrollY > 0 ? View.VISIBLE : View.INVISIBLE);
        FrameLayout.LayoutParams topFadeLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, VoicePanelTheme.dp(ctx, 10));
        topFadeLp.gravity = Gravity.TOP;
        scrollHost.addView(topFade, topFadeLp);

        View bottomFade = new View(ctx);
        bottomFade.setClickable(false);
        bottomFade.setFocusable(false);
        bottomFade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{fadeTransparent, fadeBase}));
        FrameLayout.LayoutParams fadeLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, VoicePanelTheme.dp(ctx, 14));
        fadeLp.gravity = Gravity.BOTTOM;
        scrollHost.addView(bottomFade, fadeLp);

        bodyScroll.getViewTreeObserver().addOnScrollChangedListener(() -> {
            if (!suppressScrollCapture) {
                int sy = bodyScroll.getScrollY();
                savedScrollY = sy;
                topFade.setVisibility(sy > 0 ? View.VISIBLE : View.INVISIBLE);
            }
        });

        int maxBodyH = bodyHeightPxOverride > 0
                ? bodyHeightPxOverride
                : VoicePanelTheme.dp(ctx, pickerMode != PICKER_NONE ? 232 : 226);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, maxBodyH);
        bodyLp.bottomMargin = VoicePanelTheme.dp(ctx, 8);
        dock.addView(scrollHost, bodyLp);

        // 3. Footer: [Сброс] [Отмена] [Сохранить]
        LinearLayout footer = new LinearLayout(ctx);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);

        TextView resetBtn = makeFooterBtn(ctx, "Сброс", p.editorCardCol, p.editorStrokeCol, p.fgCol, p.rippleCol);
        resetBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            draft = VoicePanelConfig.defaultConfig();
            selectedRow = -1;
            selectedIndex = -1;
            pickerMode = PICKER_NONE;
            expandedGestureSlot = -1;
            gestureEditBoundsMode = true;
            callbacks.onDraftChanged();
        });
        LinearLayout.LayoutParams f1 = new LinearLayout.LayoutParams(0, VoicePanelTheme.dp(ctx, 36), 0.85f);
        f1.rightMargin = VoicePanelTheme.dp(ctx, 6);
        footer.addView(resetBtn, f1);

        TextView cancelBtn = makeFooterBtn(ctx, "Отмена", p.editorCardCol, p.editorStrokeCol, p.fgCol, p.rippleCol);
        cancelBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            callbacks.onCancel();
        });
        LinearLayout.LayoutParams f2 = new LinearLayout.LayoutParams(0, VoicePanelTheme.dp(ctx, 36), 0.9f);
        f2.rightMargin = VoicePanelTheme.dp(ctx, 6);
        footer.addView(cancelBtn, f2);

        TextView saveBtn = makeFooterBtn(ctx, "\u2713 Сохранить", p.accentFill, p.accentFill, Color.WHITE, p.rippleCol);
        saveBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            callbacks.onSave(draft.copy());
        });
        footer.addView(saveBtn, new LinearLayout.LayoutParams(0, VoicePanelTheme.dp(ctx, 36), 1.25f));

        dock.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        liveDock = dock;
        liveResetBtn = resetBtn;
        liveCancelBtn = cancelBtn;
        liveSaveBtn = saveBtn;
        liveTopFade = topFade;
        liveBottomFade = bottomFade;
        liveBodyHeightPx = maxBodyH;
        return dock;
    }

    boolean refreshInPlace(int newBodyHeightPx) {
        if (liveDock == null || liveBody == null || liveScrollHost == null
                || liveBodyScroll == null || liveCtx == null || liveTabs == null) {
            return false;
        }
        final int curScrollY = liveBodyScroll.getScrollY();
        savedScrollY = curScrollY;
        suppressScrollCapture = true;

        VoicePanelTheme.Palette p = VoicePanelTheme.resolvePalette(liveCtx, draft);
        int dp = VoicePanelTheme.dp(liveCtx, 1);

        GradientDrawable dockBg = new GradientDrawable();
        dockBg.setColor(p.editorBgCol);
        dockBg.setCornerRadius(VoicePanelTheme.dp(liveCtx, 14));
        dockBg.setStroke(dp, p.editorStrokeCol);
        liveDock.setBackground(dockBg);

        if (liveTopFade != null) {
            int fadeBase = p.editorBgCol;
            int fadeTransparent = fadeBase & 0x00FFFFFF;
            liveTopFade.setBackground(new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{fadeBase, fadeTransparent}));
            liveTopFade.setVisibility(curScrollY > 0 ? View.VISIBLE : View.INVISIBLE);
        }
        if (liveBottomFade != null) {
            int fadeBase = p.editorBgCol;
            int fadeTransparent = fadeBase & 0x00FFFFFF;
            liveBottomFade.setBackground(new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{fadeTransparent, fadeBase}));
        }

        for (int i = 0; i < liveTabs.length; i++) {
            TextView tab = liveTabs[i];
            if (tab == null) continue;
            boolean active = (activeTab == i);
            tab.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tab.setTextColor(active ? Color.WHITE : p.fgCol);
            tab.setBackground(VoicePanelTheme.makeRipplePill(
                    liveCtx,
                    active ? p.accentFill : p.editorCardCol,
                    active ? p.accentFill : p.editorStrokeCol,
                    1, 10, p.rippleCol));
        }

        if (liveResetBtn != null) {
            liveResetBtn.setTextColor(p.fgCol);
            liveResetBtn.setBackground(VoicePanelTheme.makeRipplePill(
                    liveCtx, p.editorCardCol, p.editorStrokeCol, 1, 10, p.rippleCol));
        }
        if (liveCancelBtn != null) {
            liveCancelBtn.setTextColor(p.fgCol);
            liveCancelBtn.setBackground(VoicePanelTheme.makeRipplePill(
                    liveCtx, p.editorCardCol, p.editorStrokeCol, 1, 10, p.rippleCol));
        }
        if (liveSaveBtn != null) {
            liveSaveBtn.setTextColor(Color.WHITE);
            liveSaveBtn.setBackground(VoicePanelTheme.makeRipplePill(
                    liveCtx, p.accentFill, p.accentFill, 1, 10, p.rippleCol));
        }

        int targetBodyH = newBodyHeightPx > 0
                ? newBodyHeightPx
                : VoicePanelTheme.dp(liveCtx, pickerMode != PICKER_NONE ? 232 : 226);
        if (targetBodyH != liveBodyHeightPx) {
            ViewGroup.LayoutParams slp = liveScrollHost.getLayoutParams();
            if (slp != null) {
                slp.height = targetBodyH;
                liveScrollHost.setLayoutParams(slp);
            }
            liveBodyHeightPx = targetBodyH;
        }

        liveBody.removeAllViews();
        if (activeTab == TAB_BUTTONS) {
            buildButtonsTab(liveCtx, liveBody, p);
        } else if (activeTab == TAB_BLOCKS) {
            buildBlocksTab(liveCtx, liveBody, p);
        } else if (activeTab == TAB_STYLE) {
            buildStyleTab(liveCtx, liveBody, p);
        } else {
            buildGesturesTab(liveCtx, liveBody, p);
        }

        final ScrollView scrollRef = liveBodyScroll;
        scrollRef.scrollTo(0, curScrollY);
        scrollRef.post(() -> {
            if (liveBodyScroll == scrollRef) {
                scrollRef.scrollTo(0, curScrollY);
                savedScrollY = scrollRef.getScrollY();
            }
            suppressScrollCapture = false;
        });
        return true;
    }

    private void buildButtonsTab(Context ctx, LinearLayout body, VoicePanelTheme.Palette p) {
        if (!draft.showToolsRow) {
            TextView hiddenBanner = new TextView(ctx);
            hiddenBanner.setText("Ряд инструментов скрыт: нажмите, чтобы вернуть");
            hiddenBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            hiddenBanner.setTextColor(p.accentFill);
            hiddenBanner.setGravity(Gravity.CENTER);
            hiddenBanner.setPadding(VoicePanelTheme.dp(ctx, 8), VoicePanelTheme.dp(ctx, 6),
                    VoicePanelTheme.dp(ctx, 8), VoicePanelTheme.dp(ctx, 6));
            hiddenBanner.setClickable(true);
            hiddenBanner.setBackground(VoicePanelTheme.makeRipplePill(
                    ctx, p.accentSoft, p.accentFill, 1, 8, p.rippleCol));
            hiddenBanner.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                draft.showToolsRow = true;
                draft.markCustom();
                callbacks.onDraftChanged();
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.bottomMargin = VoicePanelTheme.dp(ctx, 6);
            body.addView(hiddenBanner, blp);
        }

        if (selectedRow >= 0) {
            List<String> selList = draft.getRow(selectedRow);
            if (selectedIndex < 0 || selectedIndex >= selList.size()) {
                selectedRow = -1;
                selectedIndex = -1;
            }
        }

        if (selectedRow >= 0 && selectedIndex >= 0) {
            List<String> row = draft.getRow(selectedRow);
            String actionId = row.get(selectedIndex);
            VoicePanelConfig.ActionMeta meta = VoicePanelConfig.getActionMeta(actionId);

            TextView selTitle = makeSectionLabel(ctx,
                    "Выбрано («Ряд " + (selectedRow + 1) + "»): " + meta.label, p.fgCol);
            body.addView(selTitle);

            LinearLayout ctrlRow = new LinearLayout(ctx);
            ctrlRow.setOrientation(LinearLayout.HORIZONTAL);
            ctrlRow.setGravity(Gravity.CENTER_VERTICAL);

            boolean canLeft = selectedIndex > 0;
            boolean canRight = selectedIndex < row.size() - 1;
            boolean canRemove = !(selectedRow == 1 && row.size() <= 1);

            TextView leftBtn = makeSmallControl(ctx, "\u2190", canLeft, false, p);
            if (Build.VERSION.SDK_INT >= 26) {
                leftBtn.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE);
            }
            leftBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            leftBtn.setContentDescription("Сдвинуть влево");
            leftBtn.setOnClickListener(v -> {
                if (!canLeft) return;
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                selectedIndex = draft.moveAction(selectedRow, selectedIndex, -1);
                callbacks.onDraftChanged();
            });
            addWithMargin(ctrlRow, leftBtn, 0, VoicePanelTheme.dp(ctx, 34), 0.7f, 6, ctx);

            TextView rightBtn = makeSmallControl(ctx, "\u2192", canRight, false, p);
            if (Build.VERSION.SDK_INT >= 26) {
                rightBtn.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE);
            }
            rightBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            rightBtn.setContentDescription("Сдвинуть вправо");
            rightBtn.setOnClickListener(v -> {
                if (!canRight) return;
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                selectedIndex = draft.moveAction(selectedRow, selectedIndex, 1);
                callbacks.onDraftChanged();
            });
            addWithMargin(ctrlRow, rightBtn, 0, VoicePanelTheme.dp(ctx, 34), 0.7f, 6, ctx);

            TextView replaceBtn = makeSmallControl(ctx, "Заменить", true, pickerMode == PICKER_REPLACE, p);
            replaceBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (pickerMode == PICKER_REPLACE) {
                    pickerMode = PICKER_NONE;
                } else {
                    pickerMode = PICKER_REPLACE;
                    pickerTargetRow = selectedRow;
                }
                callbacks.onDraftChanged();
            });
            addWithMargin(ctrlRow, replaceBtn, 0, VoicePanelTheme.dp(ctx, 34), 1.4f, 6, ctx);

            TextView delBtn = makeSmallControl(ctx, "\u2715 Удалить", canRemove, false, p);
            delBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (!canRemove) {
                    Toast.makeText(ctx, "В нижнем ряду должна остаться хотя бы одна кнопка", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (draft.removeAction(selectedRow, selectedIndex)) {
                    selectedRow = -1;
                    selectedIndex = -1;
                    pickerMode = PICKER_NONE;
                    callbacks.onDraftChanged();
                }
            });
            addWithMargin(ctrlRow, delBtn, 0, VoicePanelTheme.dp(ctx, 34), 1.2f, 0, ctx);

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = VoicePanelTheme.dp(ctx, 8);
            body.addView(ctrlRow, clp);
        } else {
            TextView hint = new TextView(ctx);
            hint.setText("Нажмите на кнопку на превью, чтобы двигать или заменить её, либо добавьте новую:");
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            hint.setTextColor(p.subCol);
            hint.setPadding(VoicePanelTheme.dp(ctx, 2), 0, VoicePanelTheme.dp(ctx, 2), VoicePanelTheme.dp(ctx, 6));
            body.addView(hint);
        }

        LinearLayout quickAdd = new LinearLayout(ctx);
        quickAdd.setOrientation(LinearLayout.HORIZONTAL);
        boolean canAddR1 = draft.row1.size() < VoicePanelConfig.MAX_ROW_ACTIONS;
        boolean canAddR2 = draft.row2.size() < VoicePanelConfig.MAX_ROW_ACTIONS;

        TextView addR1 = makeSmallControl(ctx, "+ В ряд 1 (" + draft.row1.size() + "/6)",
                canAddR1, pickerMode == PICKER_ADD && pickerTargetRow == 0, p);
        addR1.setOnClickListener(v -> {
            if (!canAddR1) return;
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            draft.showToolsRow = true;
            selectedRow = -1;
            selectedIndex = -1;
            pickerMode = (pickerMode == PICKER_ADD && pickerTargetRow == 0) ? PICKER_NONE : PICKER_ADD;
            pickerTargetRow = 0;
            callbacks.onDraftChanged();
        });
        addWithMargin(quickAdd, addR1, 0, VoicePanelTheme.dp(ctx, 32), 1f, 6, ctx);

        TextView addR2 = makeSmallControl(ctx, "+ В ряд 2 (" + draft.row2.size() + "/6)",
                canAddR2, pickerMode == PICKER_ADD && pickerTargetRow == 1, p);
        addR2.setOnClickListener(v -> {
            if (!canAddR2) return;
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            selectedRow = -1;
            selectedIndex = -1;
            pickerMode = (pickerMode == PICKER_ADD && pickerTargetRow == 1) ? PICKER_NONE : PICKER_ADD;
            pickerTargetRow = 1;
            callbacks.onDraftChanged();
        });
        addWithMargin(quickAdd, addR2, 0, VoicePanelTheme.dp(ctx, 32), 1f, 0, ctx);

        LinearLayout.LayoutParams qalp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qalp.bottomMargin = VoicePanelTheme.dp(ctx, 6);
        body.addView(quickAdd, qalp);

        if (pickerMode != PICKER_NONE) {
            String title = pickerMode == PICKER_ADD
                    ? "Выберите кнопку для ряда " + (pickerTargetRow + 1) + ":"
                    : "Выберите замену:";
            body.addView(makeSectionLabel(ctx, title, p.fgCol));

            List<String> targetRow = draft.getRow(pickerTargetRow);
            int cols = 3;
            VoicePanelConfig.ActionMeta[] actions = VoicePanelConfig.ALL_ACTIONS;
            for (int i = 0; i < actions.length; i += cols) {
                LinearLayout gridRow = new LinearLayout(ctx);
                gridRow.setOrientation(LinearLayout.HORIZONTAL);
                for (int c = 0; c < cols; c++) {
                    int idx = i + c;
                    if (idx >= actions.length) {
                        gridRow.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
                        continue;
                    }
                    final VoicePanelConfig.ActionMeta meta = actions[idx];
                    boolean alreadyInRow = targetRow.contains(meta.id);
                    View chip = buildPickerChip(ctx, meta, alreadyInRow, p);
                    chip.setOnClickListener(v -> {
                        if (alreadyInRow) return;
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        boolean changed;
                        if (pickerMode == PICKER_ADD) {
                            changed = draft.addAction(pickerTargetRow, meta.id);
                            if (changed) {
                                selectedRow = pickerTargetRow;
                                selectedIndex = draft.getRow(pickerTargetRow).size() - 1;
                            }
                        } else {
                            changed = draft.replaceAction(selectedRow, selectedIndex, meta.id);
                        }
                        if (changed) {
                            pickerMode = PICKER_NONE;
                            callbacks.onDraftChanged();
                        }
                    });
                    addWithMargin(gridRow, chip, 0, VoicePanelTheme.dp(ctx, 34), 1f, c < cols - 1 ? 5 : 0, ctx);
                }
                LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                glp.bottomMargin = VoicePanelTheme.dp(ctx, 5);
                body.addView(gridRow, glp);
            }
        }
    }

    static String pickerChipText(VoicePanelConfig.ActionMeta meta, boolean alreadyInRow) {
        String base;
        if (VoicePanelConfig.ACTION_NEWLINE.equals(meta.id)) {
            base = "Перенос";
        } else if (VoicePanelConfig.ACTION_BACKSPACE_WORD.equals(meta.id)) {
            base = "Слово";
        } else if (VoicePanelConfig.ACTION_PUNCTUATION.equals(meta.id)) {
            base = "Знаки . ,";
        } else {
            base = meta.shortLabel;
        }
        return alreadyInRow ? "\u2713 " + base : base;
    }

    private View buildPickerChip(Context ctx, VoicePanelConfig.ActionMeta meta,
                                 boolean alreadyInRow, VoicePanelTheme.Palette p) {
        int fg = alreadyInRow ? p.subCol : p.fgCol;
        boolean hasVectorIcon = VoicePanelConfig.ACTION_NEWLINE.equals(meta.id)
                || VoicePanelConfig.ACTION_BACKSPACE_WORD.equals(meta.id);
        if (hasVectorIcon) {
            LinearLayout box = new LinearLayout(ctx);
            box.setOrientation(LinearLayout.HORIZONTAL);
            box.setGravity(Gravity.CENTER);
            box.setContentDescription("Библиотека: " + meta.label);
            box.setAlpha(alreadyInRow ? 0.55f : 1f);
            box.setPadding(VoicePanelTheme.dp(ctx, 4), VoicePanelTheme.dp(ctx, 4),
                    VoicePanelTheme.dp(ctx, 4), VoicePanelTheme.dp(ctx, 4));
            box.setClickable(!alreadyInRow);
            box.setFocusable(false);
            box.setBackground(VoicePanelTheme.makeRipplePill(
                    ctx,
                    alreadyInRow ? p.previewBgCol : p.editorCardCol,
                    p.editorStrokeCol, 1, 8, p.rippleCol));

            if (alreadyInRow) {
                TextView check = new TextView(ctx);
                check.setText("\u2713");
                check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                check.setTextColor(fg);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.rightMargin = VoicePanelTheme.dp(ctx, 3);
                box.addView(check, clp);
            }

            View iconView = VoicePanelConfig.ACTION_NEWLINE.equals(meta.id)
                    ? new VoicePanelTheme.EnterIconView(ctx, fg)
                    : new VoicePanelTheme.BackspaceIconView(ctx, fg);
            int iconW = VoicePanelConfig.ACTION_NEWLINE.equals(meta.id) ? 16 : 18;
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                    VoicePanelTheme.dp(ctx, iconW), VoicePanelTheme.dp(ctx, 13));
            ilp.rightMargin = VoicePanelTheme.dp(ctx, 4);
            box.addView(iconView, ilp);

            TextView lbl = new TextView(ctx);
            lbl.setText(pickerChipText(meta, false));
            lbl.setMaxLines(1);
            lbl.setHorizontallyScrolling(false);
            lbl.setEllipsize(TextUtils.TruncateAt.END);
            lbl.setTypeface(alreadyInRow ? Typeface.DEFAULT : Typeface.DEFAULT_BOLD);
            lbl.setTextColor(fg);
            applyChipAutoSize(lbl, 7, 11);
            box.addView(lbl, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return box;
        }

        TextView chip = new TextView(ctx);
        chip.setText(pickerChipText(meta, alreadyInRow));
        chip.setContentDescription("Библиотека: " + meta.label);
        chip.setMaxLines(1);
        chip.setHorizontallyScrolling(false);
        chip.setEllipsize(TextUtils.TruncateAt.END);
        chip.setGravity(Gravity.CENTER);
        chip.setTypeface(alreadyInRow ? Typeface.DEFAULT : Typeface.DEFAULT_BOLD);
        chip.setTextColor(fg);
        chip.setAlpha(alreadyInRow ? 0.55f : 1f);
        chip.setPadding(VoicePanelTheme.dp(ctx, 4), VoicePanelTheme.dp(ctx, 6),
                VoicePanelTheme.dp(ctx, 4), VoicePanelTheme.dp(ctx, 6));
        applyChipAutoSize(chip, 7, 11);
        chip.setClickable(!alreadyInRow);
        chip.setFocusable(false);
        chip.setBackground(VoicePanelTheme.makeRipplePill(
                ctx,
                alreadyInRow ? p.previewBgCol : p.editorCardCol,
                p.editorStrokeCol, 1, 8, p.rippleCol));
        return chip;
    }

    private void buildBlocksTab(Context ctx, LinearLayout body, VoicePanelTheme.Palette p) {
        TextView dragHint = new TextView(ctx);
        dragHint.setText("Можно тянуть верхнюю ручку панели вверх/вниз или внутренний край в режиме одной руки");
        dragHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        dragHint.setTextColor(p.subCol);
        dragHint.setPadding(VoicePanelTheme.dp(ctx, 2), 0, VoicePanelTheme.dp(ctx, 2), VoicePanelTheme.dp(ctx, 6));
        body.addView(dragHint);

        // 1. SwiftKey-style Hand Mode
        body.addView(makeSectionLabel(ctx, "Режим одной руки", p.subCol));
        body.addView(makeSegmentedRow(ctx,
                VoicePanelConfig.HAND_MODE_IDS,
                new String[]{"Полная", "Левая", "Правая"},
                draft.handMode,
                p,
                val -> {
                    draft.setHandMode(val);
                    callbacks.onDraftChanged();
                }));

        // 2. Continuous Width slider
        final int maxWidth = draft.isOneHand() ? VoicePanelConfig.WIDTH_ONE_HAND_MAX : VoicePanelConfig.WIDTH_MAX;
        final int curWidth = draft.effectiveWidthPercent();
        body.addView(makeSliderRow(
                ctx,
                "Ширина панели",
                "Ползунок ширины панели",
                VoicePanelConfig.WIDTH_MIN,
                maxWidth,
                curWidth,
                "%",
                p,
                val -> {
                    draft.setWidthPercent(val);
                    callbacks.onLiveDimensionsChanged(draft);
                },
                () -> {
                    draft.markCustom();
                    callbacks.onDraftChanged();
                }));

        // 3. Continuous Height slider + quick chips
        body.addView(makeSliderRow(
                ctx,
                "Высота панели",
                "Ползунок высоты панели",
                VoicePanelConfig.HEIGHT_SCALE_MIN,
                VoicePanelConfig.HEIGHT_SCALE_MAX,
                draft.heightScale,
                "%",
                p,
                val -> {
                    draft.setHeightScale(val);
                    callbacks.onLiveDimensionsChanged(draft);
                },
                () -> {
                    draft.markCustom();
                    callbacks.onDraftChanged();
                }));

        body.addView(makeSegmentedRow(ctx,
                VoicePanelConfig.HEIGHT_IDS,
                new String[]{"Компактная", "Стандартная", "Высокая"},
                draft.heightPreset,
                p,
                val -> {
                    draft.applyHeightPreset(val);
                    draft.markCustom();
                    callbacks.onDraftChanged();
                }));

        // 4. Continuous Bottom Lift slider
        body.addView(makeSliderRow(
                ctx,
                "Отступ снизу",
                "Ползунок отступа снизу",
                VoicePanelConfig.BOTTOM_OFFSET_MIN,
                VoicePanelConfig.BOTTOM_OFFSET_MAX,
                draft.bottomOffsetDp,
                " dp",
                p,
                val -> {
                    draft.setBottomOffsetDp(val);
                    callbacks.onLiveDimensionsChanged(draft);
                },
                () -> {
                    draft.markCustom();
                    callbacks.onDraftChanged();
                }));

        // 5. Recording indicator style & size (synchronized with SwiftKey Reborn)
        body.addView(makeSectionLabel(ctx, "Индикатор записи", p.subCol));
        body.addView(makeSegmentedRow(ctx,
                VoicePanelConfig.INDICATOR_IDS,
                new String[]{"Капсула", "Строка", "Кромка", "Кнопка"},
                draft.indicatorStyle,
                p,
                val -> {
                    draft.indicatorStyle = val;
                    draft.markCustom();
                    callbacks.onDraftChanged();
                }));

        body.addView(makeSectionLabel(ctx,
                VoicePanelConfig.INDICATOR_BUTTON.equals(draft.indicatorStyle)
                        ? "Кнопка паузы: размер"
                        : "Размер индикатора",
                p.subCol));
        body.addView(makeSegmentedRow(ctx,
                VoicePanelConfig.PAUSE_SIZE_IDS,
                new String[]{"S", "M", "L"},
                draft.pauseSize,
                p,
                val -> {
                    draft.pauseSize = val;
                    draft.markCustom();
                    callbacks.onDraftChanged();
                }));

        if (VoicePanelConfig.INDICATOR_BUTTON.equals(draft.indicatorStyle)) {
            body.addView(makeSectionLabel(ctx, "Кнопка паузы: позиция", p.subCol));
            body.addView(makeSegmentedRow(ctx,
                    VoicePanelConfig.PAUSE_POS_IDS,
                    new String[]{"Слева", "По центру", "Справа"},
                    draft.pausePosition,
                    p,
                    val -> {
                        draft.pausePosition = val;
                        draft.markCustom();
                        callbacks.onDraftChanged();
                    }));
        }

        // 6. Block toggles
        body.addView(makeSectionLabel(ctx, "Видимые блоки", p.subCol));

        LinearLayout tRow1 = new LinearLayout(ctx);
        tRow1.setOrientation(LinearLayout.HORIZONTAL);
        addToggleChip(ctx, tRow1, "Верхняя строка", draft.showTopBar, p, 5, () -> {
            draft.showTopBar = !draft.showTopBar;
            draft.markCustom();
            callbacks.onDraftChanged();
        });
        addToggleChip(ctx, tRow1, "Статус", draft.showStatus, p, 5, () -> {
            draft.showStatus = !draft.showStatus;
            draft.markCustom();
            callbacks.onDraftChanged();
        });
        addToggleChip(ctx, tRow1, "Волна", draft.showWaveform, p, 0, () -> {
            draft.showWaveform = !draft.showWaveform;
            draft.markCustom();
            callbacks.onDraftChanged();
        });
        LinearLayout.LayoutParams r1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r1Lp.bottomMargin = VoicePanelTheme.dp(ctx, 5);
        body.addView(tRow1, r1Lp);

        LinearLayout tRow2 = new LinearLayout(ctx);
        tRow2.setOrientation(LinearLayout.HORIZONTAL);
        addToggleChip(ctx, tRow2, "Таймер", draft.showTimer, p, 5, () -> {
            draft.showTimer = !draft.showTimer;
            draft.markCustom();
            callbacks.onDraftChanged();
        });
        addToggleChip(ctx, tRow2, "Ряд инструментов", draft.showToolsRow, p, 5, () -> {
            draft.showToolsRow = !draft.showToolsRow;
            draft.markCustom();
            callbacks.onDraftChanged();
        });
        addToggleChip(ctx, tRow2, "По высоте клав.", draft.matchKeyboardHeight, p, 0, () -> {
            draft.matchKeyboardHeight = !draft.matchKeyboardHeight;
            draft.markCustom();
            callbacks.onDraftChanged();
        });
        LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2Lp.bottomMargin = VoicePanelTheme.dp(ctx, 4);
        body.addView(tRow2, r2Lp);

        if (!draft.showTopBar) {
            TextView tip = new TextView(ctx);
            tip.setText("Верхняя строка скрыта: для возврата в редактор удерживайте фон панели.");
            tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            tip.setTextColor(p.subCol);
            tip.setPadding(VoicePanelTheme.dp(ctx, 2), VoicePanelTheme.dp(ctx, 2), 0, 0);
            body.addView(tip);
        }
    }

    private interface IntCallback {
        void onValue(int value);
    }

    private View makeSliderRow(
            Context ctx,
            String title,
            String contentDesc,
            int minVal,
            int maxVal,
            int currentVal,
            String unit,
            VoicePanelTheme.Palette p,
            IntCallback onLive,
            Runnable onCommit) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView lbl = new TextView(ctx);
        lbl.setText(title);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        lbl.setTypeface(Typeface.DEFAULT_BOLD);
        lbl.setTextColor(p.subCol);
        lbl.setMaxLines(1);
        lbl.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lblLp.rightMargin = VoicePanelTheme.dp(ctx, 8);
        header.addView(lbl, lblLp);

        final TextView valTv = new TextView(ctx);
        valTv.setText(currentVal + unit);
        valTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        valTv.setTypeface(Typeface.DEFAULT_BOLD);
        valTv.setTextColor(p.accentFill);
        header.addView(valTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int span = Math.max(1, maxVal - minVal);
        SeekBar sb = new SeekBar(ctx);
        sb.setContentDescription(contentDesc);
        sb.setMax(span);
        sb.setProgress(Math.max(0, Math.min(span, currentVal - minVal)));
        sb.setThumbTintList(ColorStateList.valueOf(p.accentFill));
        sb.setProgressTintList(ColorStateList.valueOf(p.accentFill));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(p.editorStrokeCol));
        sb.setPadding(VoicePanelTheme.dp(ctx, 6), VoicePanelTheme.dp(ctx, 4),
                VoicePanelTheme.dp(ctx, 6), VoicePanelTheme.dp(ctx, 4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = minVal + progress;
                valTv.setText(v + unit);
                if (fromUser) {
                    onLive.onValue(v);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                seekBar.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                onCommit.run();
            }
        });
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, VoicePanelTheme.dp(ctx, 30));
        sbLp.bottomMargin = VoicePanelTheme.dp(ctx, 4);
        box.addView(sb, sbLp);
        return box;
    }

    private void buildStyleTab(Context ctx, LinearLayout body, VoicePanelTheme.Palette p) {
        body.addView(makeSectionLabel(ctx, "Стартовые пресеты", p.subCol));
        for (int row = 0; row < 2; row++) {
            LinearLayout prRow = new LinearLayout(ctx);
            prRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 2; col++) {
                final String presetId = VoicePanelConfig.PRESET_IDS[row * 2 + col];
                boolean active = presetId.equals(draft.presetId);
                TextView btn = new TextView(ctx);
                btn.setText(VoicePanelConfig.getPresetLabel(presetId));
                btn.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                btn.setTextColor(active ? Color.WHITE : p.fgCol);
                btn.setGravity(Gravity.CENTER);
                btn.setMaxLines(1);
                btn.setHorizontallyScrolling(false);
                btn.setEllipsize(TextUtils.TruncateAt.END);
                applyChipAutoSize(btn, 8, 12);
                btn.setClickable(true);
                btn.setFocusable(false);
                btn.setBackground(VoicePanelTheme.makeRipplePill(
                        ctx,
                        active ? p.accentFill : p.editorCardCol,
                        active ? p.accentFill : p.editorStrokeCol,
                        1, 9, p.rippleCol));
                btn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoicePanelConfig next = VoicePanelConfig.fromPreset(presetId);
                    next.copyGesturesFrom(draft);
                    draft = next;
                    selectedRow = -1;
                    selectedIndex = -1;
                    pickerMode = PICKER_NONE;
                    callbacks.onDraftChanged();
                });
                addWithMargin(prRow, btn, 0, VoicePanelTheme.dp(ctx, 32), 1f, col == 0 ? 6 : 0, ctx);
            }
            LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            prLp.bottomMargin = VoicePanelTheme.dp(ctx, 6);
            body.addView(prRow, prLp);
        }

        body.addView(makeSectionLabel(ctx, "Стиль поверхности", p.subCol));
        body.addView(makeSegmentedRow(ctx,
                VoicePanelConfig.SURFACE_IDS,
                new String[]{"Карточка", "Жидкое стекло", "Капсула"},
                draft.surfaceStyle,
                p,
                val -> {
                    draft.surfaceStyle = val;
                    draft.markCustom();
                    callbacks.onDraftChanged();
                }));

        body.addView(makeSectionLabel(ctx, "Вид кнопок", p.subCol));
        body.addView(makeSegmentedRow(ctx,
                VoicePanelConfig.BUTTON_STYLE_IDS,
                new String[]{"Авто", "Текст", "Иконки"},
                draft.buttonLabelStyle,
                p,
                val -> {
                    draft.buttonLabelStyle = val;
                    draft.markCustom();
                    callbacks.onDraftChanged();
                }));

        body.addView(makeSectionLabel(ctx, "Акцентный цвет", p.subCol));
        for (int row = 0; row < 2; row++) {
            LinearLayout acRow = new LinearLayout(ctx);
            acRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 3; col++) {
                final String accentId = VoicePanelConfig.ACCENT_IDS[row * 3 + col];
                boolean active = accentId.equals(draft.accentColor);

                LinearLayout chip = new LinearLayout(ctx);
                chip.setOrientation(LinearLayout.HORIZONTAL);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(VoicePanelTheme.dp(ctx, 6), VoicePanelTheme.dp(ctx, 5),
                        VoicePanelTheme.dp(ctx, 6), VoicePanelTheme.dp(ctx, 5));
                chip.setClickable(true);
                chip.setFocusable(false);
                chip.setBackground(VoicePanelTheme.makeRipplePill(
                        ctx,
                        active ? p.accentSoft : p.editorCardCol,
                        active ? p.accentFill : p.editorStrokeCol,
                        active ? 2 : 1, 9, p.rippleCol));

                View dot = new View(ctx);
                GradientDrawable dotBg = new GradientDrawable();
                dotBg.setShape(GradientDrawable.OVAL);
                dotBg.setColor(VoicePanelTheme.accentSwatchColor(accentId));
                dot.setBackground(dotBg);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        VoicePanelTheme.dp(ctx, 10), VoicePanelTheme.dp(ctx, 10));
                dlp.rightMargin = VoicePanelTheme.dp(ctx, 5);
                chip.addView(dot, dlp);

                TextView lbl = new TextView(ctx);
                lbl.setText(VoicePanelConfig.getAccentLabel(accentId));
                lbl.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                lbl.setTextColor(p.fgCol);
                lbl.setMaxLines(1);
                lbl.setHorizontallyScrolling(false);
                lbl.setEllipsize(TextUtils.TruncateAt.END);
                applyChipAutoSize(lbl, 7, 11);
                chip.addView(lbl);

                chip.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    draft.accentColor = accentId;
                    draft.markCustom();
                    callbacks.onDraftChanged();
                });
                addWithMargin(acRow, chip, 0, VoicePanelTheme.dp(ctx, 32), 1f, col < 2 ? 5 : 0, ctx);
            }
            LinearLayout.LayoutParams acLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            acLp.bottomMargin = VoicePanelTheme.dp(ctx, 5);
            body.addView(acRow, acLp);
        }
    }

    private void buildGesturesTab(Context ctx, LinearLayout body, VoicePanelTheme.Palette p) {
        // Master toggle row
        LinearLayout masterRow = new LinearLayout(ctx);
        masterRow.setOrientation(LinearLayout.HORIZONTAL);
        masterRow.setGravity(Gravity.CENTER_VERTICAL);
        masterRow.setPadding(VoicePanelTheme.dp(ctx, 10), VoicePanelTheme.dp(ctx, 7),
                VoicePanelTheme.dp(ctx, 10), VoicePanelTheme.dp(ctx, 7));
        masterRow.setClickable(true);
        masterRow.setFocusable(false);
        masterRow.setBackground(VoicePanelTheme.makeRipplePill(
                ctx,
                draft.gesturesEnabled ? p.accentFill : p.editorCardCol,
                draft.gesturesEnabled ? p.accentFill : p.editorStrokeCol,
                1, 10, p.rippleCol));

        TextView masterTv = new TextView(ctx);
        masterTv.setText(draft.gesturesEnabled
                ? "\u2713  Жесты на панели: Вкл"
                : "Жесты на панели: Выкл");
        masterTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        masterTv.setTypeface(Typeface.DEFAULT_BOLD);
        masterTv.setTextColor(draft.gesturesEnabled ? Color.WHITE : p.fgCol);
        masterRow.addView(masterTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        masterRow.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            draft.gesturesEnabled = !draft.gesturesEnabled;
            expandedGestureSlot = -1;
            callbacks.onDraftChanged();
        });
        LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, VoicePanelTheme.dp(ctx, 34));
        mrLp.bottomMargin = VoicePanelTheme.dp(ctx, 6);
        body.addView(masterRow, mrLp);

        if (!draft.gesturesEnabled) return;

        // Area mode selector: Center + from Done button | Custom rectangle
        body.addView(makeSectionLabel(ctx, "Область жестов", p.subCol));
        body.addView(makeSegmentedRow(ctx,
                new String[]{VoicePanelConfig.GEST_AREA_CENTER, VoicePanelConfig.GEST_AREA_RECT},
                new String[]{"Центр + от Готово", "Своя зона"},
                draft.gestureAreaMode,
                p,
                val -> {
                    draft.gestureAreaMode = VoicePanelConfig.sanitizeGestureAreaMode(val);
                    expandedGestureSlot = -1;
                    callbacks.onDraftChanged();
                }));

        if (VoicePanelConfig.GEST_AREA_RECT.equals(draft.gestureAreaMode)) {
            LinearLayout rectTools = new LinearLayout(ctx);
            rectTools.setOrientation(LinearLayout.HORIZONTAL);
            rectTools.setGravity(Gravity.CENTER_VERTICAL);

            TextView borderChip = makeSmallControl(ctx,
                    draft.gestureRectShowBorder ? "Рамка: Видимая" : "Рамка: Скрыта",
                    true, draft.gestureRectShowBorder, p);
            borderChip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                draft.gestureRectShowBorder = !draft.gestureRectShowBorder;
                callbacks.onDraftChanged();
            });
            addWithMargin(rectTools, borderChip, 0, VoicePanelTheme.dp(ctx, 31), 1f, 6, ctx);

            TextView editBoundsChip = makeSmallControl(ctx,
                    gestureEditBoundsMode ? "Тест жестов" : "Двигать зону",
                    true, gestureEditBoundsMode, p);
            editBoundsChip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                gestureEditBoundsMode = !gestureEditBoundsMode;
                callbacks.onDraftChanged();
            });
            addWithMargin(rectTools, editBoundsChip, 0, VoicePanelTheme.dp(ctx, 31), 1f, 0, ctx);

            LinearLayout.LayoutParams rtLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rtLp.bottomMargin = VoicePanelTheme.dp(ctx, 5);
            body.addView(rectTools, rtLp);
        }

        TextView hint = new TextView(ctx);
        hint.setText(VoicePanelConfig.GEST_AREA_RECT.equals(draft.gestureAreaMode)
                ? "На превью выше перетащите зону за середину или потяните правый нижний угол. В диктовке рамку можно скрыть; если «Тап» выключен, клики по кнопкам под зоной проходят свободно."
                : "Проведите по центру панели (по волне) или влево прямо от кнопки «Готово». Верните палец назад — отмена. Можно проверить прямо на превью выше.");
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        hint.setTextColor(p.subCol);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.bottomMargin = VoicePanelTheme.dp(ctx, 7);
        body.addView(hint, hLp);

        final String[] slotTitles = {
                "\u2190  Свайп влево",
                "\u2192  Свайп вправо",
                "\u2191  Свайп вверх",
                "\u2193  Свайп вниз",
                VoicePanelConfig.GEST_AREA_RECT.equals(draft.gestureAreaMode)
                        ? "\u25cf  Тап в зоне"
                        : "\u25cf  Тап по центру",
                "\u25c9  Долгий тап"
        };
        final String[] slotValues = {
                draft.gestureSwipeLeft,
                draft.gestureSwipeRight,
                draft.gestureSwipeUp,
                draft.gestureSwipeDown,
                draft.gestureTap,
                draft.gestureLongPress
        };

        for (int s = 0; s < slotTitles.length; s++) {
            final int slotIndex = s;
            final String curAction = slotValues[s];
            final boolean isOpen = expandedGestureSlot == s;
            final boolean active = VoicePanelConfig.isActiveGestureAction(curAction);

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(VoicePanelTheme.dp(ctx, 10), VoicePanelTheme.dp(ctx, 6),
                    VoicePanelTheme.dp(ctx, 10), VoicePanelTheme.dp(ctx, 6));
            row.setClickable(true);
            row.setFocusable(false);
            row.setBackground(VoicePanelTheme.makeRipplePill(
                    ctx, p.editorCardCol, isOpen ? p.accentFill : p.editorStrokeCol, 1, 10, p.rippleCol));

            TextView titleTv = new TextView(ctx);
            titleTv.setText(slotTitles[s]);
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            titleTv.setTypeface(Typeface.DEFAULT_BOLD);
            titleTv.setTextColor(p.fgCol);
            titleTv.setSingleLine(true);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView valBadge = new TextView(ctx);
            valBadge.setText(VoicePanelConfig.getGestureActionLabel(curAction)
                    + (isOpen ? " \u25b4" : " \u25be"));
            valBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            valBadge.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            valBadge.setTextColor(active ? p.accentFill : p.subCol);
            valBadge.setSingleLine(true);
            valBadge.setEllipsize(TextUtils.TruncateAt.END);
            valBadge.setPadding(VoicePanelTheme.dp(ctx, 6), 0, 0, 0);
            row.addView(valBadge, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            row.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                expandedGestureSlot = (expandedGestureSlot == slotIndex) ? -1 : slotIndex;
                refreshInPlace(liveBodyHeightPx);
            });

            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, VoicePanelTheme.dp(ctx, 34));
            rLp.bottomMargin = VoicePanelTheme.dp(ctx, isOpen ? 4 : 5);
            body.addView(row, rLp);

            if (isOpen) {
                LinearLayout pickerBox = new LinearLayout(ctx);
                pickerBox.setOrientation(LinearLayout.VERTICAL);
                pickerBox.setPadding(VoicePanelTheme.dp(ctx, 6), VoicePanelTheme.dp(ctx, 6),
                        VoicePanelTheme.dp(ctx, 6), VoicePanelTheme.dp(ctx, 2));
                GradientDrawable pBg = new GradientDrawable();
                pBg.setColor(p.editorBgCol);
                pBg.setCornerRadius(VoicePanelTheme.dp(ctx, 10));
                pBg.setStroke(VoicePanelTheme.dp(ctx, 1), p.editorStrokeCol);
                pickerBox.setBackground(pBg);

                List<String> actions = VoicePanelConfig.ALL_GESTURE_ACTIONS;
                for (int i = 0; i < actions.size(); i += 2) {
                    LinearLayout gridRow = new LinearLayout(ctx);
                    gridRow.setOrientation(LinearLayout.HORIZONTAL);
                    for (int c = 0; c < 2; c++) {
                        int idx = i + c;
                        if (idx < actions.size()) {
                            final String actId = actions.get(idx);
                            boolean sel = actId.equals(curAction);
                            TextView opt = new TextView(ctx);
                            opt.setText(VoicePanelConfig.getGestureActionLabel(actId));
                            opt.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                            opt.setTextColor(sel ? Color.WHITE : p.fgCol);
                            opt.setGravity(Gravity.CENTER);
                            opt.setMaxLines(1);
                            opt.setHorizontallyScrolling(false);
                            opt.setEllipsize(TextUtils.TruncateAt.END);
                            opt.setPadding(VoicePanelTheme.dp(ctx, 4), 0, VoicePanelTheme.dp(ctx, 4), 0);
                            applyChipAutoSize(opt, 7, 10);
                            opt.setClickable(true);
                            opt.setFocusable(false);
                            opt.setBackground(VoicePanelTheme.makeRipplePill(
                                    ctx,
                                    sel ? p.accentFill : p.editorCardCol,
                                    sel ? p.accentFill : p.editorStrokeCol,
                                    1, 8, p.rippleCol));
                            opt.setOnClickListener(v -> {
                                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                setGestureSlot(draft, slotIndex, actId);
                                expandedGestureSlot = -1;
                                callbacks.onDraftChanged();
                            });
                            addWithMargin(gridRow, opt, 0, VoicePanelTheme.dp(ctx, 30), 1f, c == 0 ? 5 : 0, ctx);
                        } else {
                            gridRow.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
                        }
                    }
                    LinearLayout.LayoutParams gLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    gLp.bottomMargin = VoicePanelTheme.dp(ctx, 4);
                    pickerBox.addView(gridRow, gLp);
                }

                LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pLp.bottomMargin = VoicePanelTheme.dp(ctx, 6);
                body.addView(pickerBox, pLp);
            }
        }

        TextView resetGestBtn = makeSmallControl(ctx, "Сбросить жесты по умолчанию", true, false, p);
        resetGestBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            draft.resetGesturesToDefault();
            expandedGestureSlot = -1;
            gestureEditBoundsMode = true;
            callbacks.onDraftChanged();
        });
        LinearLayout.LayoutParams rgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, VoicePanelTheme.dp(ctx, 32));
        rgLp.topMargin = VoicePanelTheme.dp(ctx, 3);
        body.addView(resetGestBtn, rgLp);
    }

    private static void setGestureSlot(VoicePanelConfig cfg, int slotIndex, String actId) {
        String safe = VoicePanelConfig.sanitizeGestureAction(actId, VoicePanelConfig.GEST_NONE);
        switch (slotIndex) {
            case 0: cfg.gestureSwipeLeft = safe; break;
            case 1: cfg.gestureSwipeRight = safe; break;
            case 2: cfg.gestureSwipeUp = safe; break;
            case 3: cfg.gestureSwipeDown = safe; break;
            case 4: cfg.gestureTap = safe; break;
            case 5: cfg.gestureLongPress = safe; break;
            default: break;
        }
    }

    private interface StringCallback {
        void onSelect(String value);
    }

    private View makeSegmentedRow(Context ctx, String[] ids, String[] labels, String current,
                                  VoicePanelTheme.Palette p, StringCallback cb) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < ids.length; i++) {
            final String id = ids[i];
            boolean active = id.equals(current);
            TextView tv = new TextView(ctx);
            tv.setText(labels[i]);
            tv.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tv.setTextColor(active ? Color.WHITE : p.fgCol);
            tv.setGravity(Gravity.CENTER);
            tv.setMaxLines(1);
            tv.setHorizontallyScrolling(false);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setPadding(VoicePanelTheme.dp(ctx, 3), 0, VoicePanelTheme.dp(ctx, 3), 0);
            applyChipAutoSize(tv, 7, 11);
            tv.setClickable(true);
            tv.setFocusable(false);
            tv.setBackground(VoicePanelTheme.makeRipplePill(
                    ctx,
                    active ? p.accentFill : p.editorCardCol,
                    active ? p.accentFill : p.editorStrokeCol,
                    1, 9, p.rippleCol));
            tv.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                cb.onSelect(id);
            });
            addWithMargin(row, tv, 0, VoicePanelTheme.dp(ctx, 30), 1f, i < ids.length - 1 ? 5 : 0, ctx);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = VoicePanelTheme.dp(ctx, 7);
        row.setLayoutParams(lp);
        return row;
    }

    private void addToggleChip(Context ctx, LinearLayout row, String label, boolean on,
                               VoicePanelTheme.Palette p, int rightMarginDp, Runnable onToggle) {
        TextView tv = new TextView(ctx);
        tv.setText((on ? "\u2713 " : "") + label);
        tv.setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        tv.setTextColor(on ? p.accentFill : p.subCol);
        tv.setGravity(Gravity.CENTER);
        tv.setMaxLines(1);
        tv.setHorizontallyScrolling(false);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(VoicePanelTheme.dp(ctx, 4), 0, VoicePanelTheme.dp(ctx, 4), 0);
        applyChipAutoSize(tv, 7, 11);
        tv.setClickable(true);
        tv.setFocusable(false);
        tv.setBackground(VoicePanelTheme.makeRipplePill(
                ctx,
                on ? p.accentSoft : p.editorCardCol,
                on ? p.accentFill : p.editorStrokeCol,
                1, 9, p.rippleCol));
        tv.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            onToggle.run();
        });
        addWithMargin(row, tv, 0, VoicePanelTheme.dp(ctx, 30), 1f, rightMarginDp, ctx);
    }

    private TextView makeSectionLabel(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(color);
        tv.setPadding(VoicePanelTheme.dp(ctx, 2), VoicePanelTheme.dp(ctx, 2),
                VoicePanelTheme.dp(ctx, 2), VoicePanelTheme.dp(ctx, 4));
        return tv;
    }

    private TextView makeSmallControl(Context ctx, String text, boolean enabled, boolean highlighted,
                                      VoicePanelTheme.Palette p) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(highlighted ? Color.WHITE : (enabled ? p.fgCol : p.subCol));
        tv.setAlpha(enabled ? 1f : 0.45f);
        tv.setGravity(Gravity.CENTER);
        tv.setMaxLines(1);
        tv.setHorizontallyScrolling(false);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(VoicePanelTheme.dp(ctx, 4), 0, VoicePanelTheme.dp(ctx, 4), 0);
        applyChipAutoSize(tv, 8, 11);
        tv.setClickable(true);
        tv.setFocusable(false);
        tv.setBackground(VoicePanelTheme.makeRipplePill(
                ctx,
                highlighted ? p.accentFill : p.editorCardCol,
                highlighted ? p.accentFill : p.editorStrokeCol,
                1, 8, p.rippleCol));
        return tv;
    }

    private TextView makeFooterBtn(Context ctx, String text, int fill, int stroke, int fg, int ripple) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(fg);
        tv.setGravity(Gravity.CENTER);
        tv.setMaxLines(1);
        tv.setHorizontallyScrolling(false);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(VoicePanelTheme.dp(ctx, 4), 0, VoicePanelTheme.dp(ctx, 4), 0);
        applyChipAutoSize(tv, 8, 12);
        tv.setClickable(true);
        tv.setFocusable(false);
        tv.setBackground(VoicePanelTheme.makeRipplePill(ctx, fill, stroke, 1, 10, ripple));
        return tv;
    }

    private static void applyChipAutoSize(TextView tv, int minSp, int maxSp) {
        android.util.DisplayMetrics dm = tv.getResources().getDisplayMetrics();
        float cfgFontScale = tv.getResources().getConfiguration().fontScale;
        float cappedScale = Math.max(0.95f, Math.min(1.12f, cfgFontScale > 0f ? cfgFontScale : 1.0f));
        int maxPx = Math.max(1, Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, Math.max(minSp, maxSp) * cappedScale, dm)));
        int minPx = Math.max(1, Math.min(maxPx, Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, Math.min(minSp, maxSp), dm))));
        tv.setSingleLine(false);
        tv.setMaxLines(1);
        tv.setHorizontallyScrolling(false);
        tv.setIncludeFontPadding(false);
        if (Build.VERSION.SDK_INT >= 26 && maxPx > minPx) {
            tv.setAutoSizeTextTypeUniformWithConfiguration(
                    minPx, maxPx, 1, TypedValue.COMPLEX_UNIT_PX);
        } else {
            if (Build.VERSION.SDK_INT >= 26) {
                tv.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE);
            }
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, maxPx);
        }
    }

    private void addWithMargin(LinearLayout parent, View child, int width, int height,
                               float weight, int rightMarginDp, Context ctx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height, weight);
        if (rightMarginDp > 0) lp.rightMargin = VoicePanelTheme.dp(ctx, rightMarginDp);
        parent.addView(child, lp);
    }
}
