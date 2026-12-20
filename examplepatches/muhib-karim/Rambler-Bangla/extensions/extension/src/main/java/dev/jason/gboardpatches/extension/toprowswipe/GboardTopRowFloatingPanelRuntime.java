package dev.jason.gboardpatches.extension.toprowswipe;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;

/** Floating custom-actions panel mounted inside the active IME window's inputArea. */
public final class GboardTopRowFloatingPanelRuntime {
    static final String PANEL_TAG = "gboard-custom-actions-panel", CARD_TAG = "gboard-custom-actions-card";
    static final String TITLE_VIEW_TAG = "gboard-custom-actions-title", GROUP_TABS_SCROLL_TAG = "gboard-custom-actions-group-scroll";
    static final String UNDO_BUTTON_TAG = "gboard-custom-actions-undo", PIN_BUTTON_TAG = "gboard-custom-actions-pin";
    static final String SETTINGS_BUTTON_TAG = "gboard-custom-actions-settings", CLOSE_BUTTON_TAG = "gboard-custom-actions-close";
    static final String GROUP_TAB_TAG_PREFIX = "gboard-custom-actions-group:", DEFAULT_GROUP_ID = "default";
    static final int COLUMNS_PER_ROW = 5;

    private static final Object LOCK = new Object();
    private static volatile PanelHost panelHost;
    private static volatile String lastSelectedGroupId = DEFAULT_GROUP_ID;
    private static volatile boolean panelMayBeAttached;
    private static long sessionGeneration;
    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static WeakReference<EditorInfo> activeEditor = new WeakReference<>(null);
    private static WeakReference<PanelController> activePanel = new WeakReference<>(null);

    public interface PanelHost {
        PanelState loadPanelState(Context context);
        void executeJavaScriptSlot(InputMethodService service, Context context, int slotIndex, SlotEntry slot);
        default void setPanelAutoClose(Context context, boolean autoClose) {}
        default void openSettings(Context context) {}
    }

    public static final class GroupEntry {
        public final String id, label;
        public GroupEntry(String id, String label) {
            this.id = nonBlankOr(id, DEFAULT_GROUP_ID).trim();
            this.label = label != null ? label.trim() : "";
        }
    }

    public static final class SlotEntry {
        public final int index, timeoutMs;
        public final String groupId, displayText, commitText, scriptText;
        public final boolean isJavaScript, autoUseAllInput;

        public SlotEntry(int index, String displayText, String commitText, boolean isJavaScript, String scriptText, int timeoutMs) {
            this(index, DEFAULT_GROUP_ID, displayText, commitText, isJavaScript, scriptText, timeoutMs, false);
        }
        public SlotEntry(int index, String groupId, String displayText, String commitText, boolean isJavaScript, String scriptText, int timeoutMs) {
            this(index, groupId, displayText, commitText, isJavaScript, scriptText, timeoutMs, false);
        }
        public SlotEntry(int index, String groupId, String displayText, String commitText,
                boolean isJavaScript, String scriptText, int timeoutMs, boolean autoUseAllInput) {
            this.index = index; this.groupId = nonBlankOr(groupId, DEFAULT_GROUP_ID).trim();
            this.displayText = displayText != null ? displayText : ""; this.commitText = commitText != null ? commitText : "";
            this.isJavaScript = isJavaScript; this.scriptText = scriptText != null ? scriptText : "";
            this.timeoutMs = timeoutMs; this.autoUseAllInput = isJavaScript && autoUseAllInput;
        }
    }

    public static final class PanelState {
        public final boolean enabled, autoClose; public final int columnsPerRow;
        public final List<GroupEntry> groups; public final List<SlotEntry> slots; public final String emptyGroupMessage;

        public PanelState(boolean enabled, boolean autoClose, List<SlotEntry> slots) {
            this(enabled, autoClose, COLUMNS_PER_ROW, Collections.emptyList(), slots, "");
        }
        public PanelState(boolean enabled, boolean autoClose, int columnsPerRow,
                List<GroupEntry> groups, List<SlotEntry> slots, String emptyGroupMessage) {
            this.enabled = enabled; this.autoClose = autoClose;
            this.columnsPerRow = Math.max(1, Math.min(10, columnsPerRow));
            this.groups = groups == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(groups));
            this.slots = slots == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(slots));
            this.emptyGroupMessage = emptyGroupMessage != null ? emptyGroupMessage : "";
        }
    }

    private GboardTopRowFloatingPanelRuntime() {}

    public static void setPanelHost(PanelHost host) { panelHost = host; }
    public static InputMethodService activeInputMethodService() { synchronized (LOCK) { return activeService.get(); } }
    static InputMethodService currentInputMethodService() { return activeInputMethodService(); }
    public static void onInputWindowHidden() { onSessionEnded(); }

    public static void refreshUndoButton() {
        runSafely(() -> {
            if (Looper.myLooper() == Looper.getMainLooper()) refreshUndoButtonNow();
            else postToMain(GboardTopRowFloatingPanelRuntime::refreshUndoButtonNow);
        });
    }

    private static void refreshUndoButtonNow() {
        PanelController current;
        synchronized (LOCK) { current = activePanel.get(); }
        if (current != null && current.isAttached()) current.updateUndoButtonVisibility();
    }

    public static void onInputViewStarted(Object receiver) {
        runSafely(() -> {
            long generation;
            synchronized (LOCK) {
                generation = ++sessionGeneration;
                if (receiver instanceof InputMethodService s) {
                    activeService = new WeakReference<>(s);
                    activeEditor = new WeakReference<>(s.getCurrentInputEditorInfo());
                } else {
                    activeService.clear();
                    activeEditor.clear();
                }
            }
            if (panelMayBeAttached) dismissForGeneration(generation);
        });
    }

    public static void onSessionEnded() {
        runSafely(() -> {
            long generation;
            synchronized (LOCK) { generation = ++sessionGeneration; activeService.clear(); activeEditor.clear(); }
            if (panelMayBeAttached) dismissForGeneration(generation);
            GboardScriptChoiceDialog.dismissActiveAndCancel();
        });
    }

    public static boolean isShowing() {
        PanelController current;
        synchronized (LOCK) { current = activePanel.get(); }
        return current != null && current.isAttached();
    }

    public static boolean toggle(Context context, String panelTitle, String closeCd) {
        return toggle(context, panelTitle, closeCd, "Pin", "Settings");
    }
    public static boolean toggle(Context context, String panelTitle, String closeCd, String pinCd, String settingsCd) {
        return toggle(context, panelTitle, closeCd, pinCd, settingsCd, "Undo");
    }
    public static boolean toggle(Context context, String panelTitle, String closeCd, String pinCd, String settingsCd, String undoCd) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            postToMain(() -> toggleNow(context, panelTitle, closeCd, pinCd, settingsCd, undoCd));
            return true;
        }
        return toggleNow(context, panelTitle, closeCd, pinCd, settingsCd, undoCd);
    }

    public static void dismiss() {
        if (Looper.myLooper() == Looper.getMainLooper()) dismissNow();
        else postToMain(GboardTopRowFloatingPanelRuntime::dismissNow);
    }

    static boolean toggleNow(Context context, String panelTitle, String closeCd, String pinCd, String settingsCd) {
        return toggleNow(context, panelTitle, closeCd, pinCd, settingsCd, "Undo");
    }

    static boolean toggleNow(Context context, String panelTitle, String closeCd, String pinCd, String settingsCd, String undoCd) {
        try {
            if (isShowing()) { dismissNow(); return true; }
            InputMethodService service; EditorInfo editor; long generation;
            synchronized (LOCK) { service = activeService.get(); editor = activeEditor.get(); generation = sessionGeneration; }
            if (service == null || editor == null || service.getCurrentInputEditorInfo() != editor) { dismissNow(); return false; }
            PanelHost hostBridge = panelHost;
            PanelState state = hostBridge != null ? hostBridge.loadPanelState(context != null ? context : service) : null;
            FrameLayout hostView = state != null && state.enabled && !state.slots.isEmpty() ? resolveInputAreaHost(service) : null;
            if (hostView == null) return false;
            dismissNow();
            removeTaggedChildren(hostView);
            PanelController controller = new PanelController(hostView, resolveKeyboardBounds(hostView), service, editor, generation, state,
                    nonBlankOr(panelTitle, "Snippets & Scripts"), nonBlankOr(closeCd, "Close"), nonBlankOr(pinCd, "Keep open"),
                    nonBlankOr(settingsCd, "Settings"), nonBlankOr(undoCd, "Undo"), hostBridge);
            panelMayBeAttached = true;
            controller.show();
            synchronized (LOCK) { activePanel = new WeakReference<>(controller); }
            return true;
        } catch (Throwable ignored) {
            dismissNow();
            return false;
        }
    }

    private static String nonBlankOr(String v, String fallback) { return v != null && !v.trim().isEmpty() ? v : fallback; }

    private static void dismissForGeneration(long expectedGen) {
        if (Looper.myLooper() == Looper.getMainLooper()) dismissIfGenerationMatches(expectedGen);
        else postToMain(() -> dismissIfGenerationMatches(expectedGen));
    }

    private static void dismissIfGenerationMatches(long expectedGen) {
        synchronized (LOCK) { if (sessionGeneration != expectedGen) return; }
        dismissNow();
    }

    private static void dismissNow() {
        PanelController current; InputMethodService service;
        synchronized (LOCK) { current = activePanel.get(); activePanel.clear(); service = activeService.get(); }
        if (current != null) current.close();
        if (panelMayBeAttached && service != null) removeTaggedChildren(resolveInputAreaHost(service));
        panelMayBeAttached = false;
    }

    static FrameLayout resolveInputAreaHost(InputMethodService service) {
        if (service == null) return null;
        try {
            Dialog d = service.getWindow(); Window w = d != null ? d.getWindow() : null; View decor = w != null ? w.getDecorView() : null;
            if (decor == null) return null;
            View area = decor.findViewById(android.R.id.inputArea);
            return area instanceof FrameLayout fl ? fl : (decor instanceof FrameLayout fl ? fl : null);
        } catch (Throwable ignored) { return null; }
    }

    private static void removeTaggedChildren(ViewGroup container) {
        if (container != null) for (int i = container.getChildCount() - 1; i >= 0; i--) {
            if (PANEL_TAG.equals(container.getChildAt(i).getTag())) container.removeViewAt(i);
        }
    }

    private static boolean isSessionStillValid(InputMethodService svc, EditorInfo editor, long gen) {
        synchronized (LOCK) { if (sessionGeneration != gen || activeService.get() != svc || activeEditor.get() != editor) return false; }
        return svc != null && svc.getCurrentInputEditorInfo() == editor;
    }

    private static void handleSlotClick(View clickedView, InputMethodService service, EditorInfo expectedEditor,
            long expectedGeneration, boolean autoCloseNow, SlotEntry slot, PanelHost hostBridge) {
        try {
            if (!isSessionStillValid(service, expectedEditor, expectedGeneration)) { dismissNow(); return; }
            if (clickedView != null) clickedView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (autoCloseNow) dismissNow();
            if (slot.isJavaScript) {
                hostBridge.executeJavaScriptSlot(service, clickedView != null ? clickedView.getContext() : service, slot.index, slot);
                return;
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic != null && !slot.commitText.isEmpty()) ic.commitText(slot.commitText, 1);
        } catch (Throwable ignored) { dismissNow(); }
    }

    static boolean isShortLabel(String label) { return label == null || label.isEmpty() || label.codePointCount(0, label.length()) <= 2; }

    static int computeCenteredScrollX(int chipLeft, int chipWidth, int viewportWidth, int contentWidth) {
        if (viewportWidth <= 0 || contentWidth <= viewportWidth) return 0;
        return Math.max(0, Math.min(contentWidth - viewportWidth, chipLeft + Math.max(0, chipWidth) / 2 - viewportWidth / 2));
    }

    static void resetForTests() {
        dismissNow();
        synchronized (LOCK) { sessionGeneration = 0L; activeService.clear(); activeEditor.clear(); activePanel.clear(); }
        lastSelectedGroupId = DEFAULT_GROUP_ID; panelHost = null;
    }

    private static void postToMain(Runnable action) {
        if (action == null) return;
        try { GboardTopRowUi.postToMain(() -> runSafely(action)); } catch (Throwable ignored) {}
    }

    private static void runSafely(Runnable action) { try { action.run(); } catch (Throwable ignored) {} }

    static PanelBounds resolveKeyboardBounds(FrameLayout host) {
        if (host == null || host.getHeight() <= 0 || host.getWidth() <= 0) return new PanelBounds(0, ViewGroup.LayoutParams.MATCH_PARENT);
        int[] hostLoc = new int[2], scratch = new int[2];
        host.getLocationOnScreen(hostLoc);
        Context ctx = host.getContext();
        int top = findKeyboardPanelTop(host, host, hostLoc[1], Math.round(host.getWidth() * 0.85f),
                GboardTopRowUi.dp(ctx, 160), GboardTopRowUi.dp(ctx, 48), scratch, Integer.MAX_VALUE, 0);
        if (top == Integer.MAX_VALUE) return new PanelBounds(0, ViewGroup.LayoutParams.MATCH_PARENT);
        int topInHost = Math.max(0, top - hostLoc[1]), height = host.getHeight() - topInHost;
        return height <= GboardTopRowUi.dp(ctx, 120) ? new PanelBounds(0, ViewGroup.LayoutParams.MATCH_PARENT) : new PanelBounds(topInHost, height);
    }

    private static int findKeyboardPanelTop(FrameLayout host, View cur, int hostScreenTop, int minW, int minH,
            int bottomTol, int[] scratch, int bestTop, int depth) {
        if (cur == null || depth > 16 || cur.getVisibility() != View.VISIBLE || !cur.isAttachedToWindow()) return bestTop;
        if (cur != host && !PANEL_TAG.equals(cur.getTag()) && cur.getWidth() >= minW && cur.getHeight() >= minH) {
            cur.getLocationOnScreen(scratch);
            if (scratch[1] >= hostScreenTop + host.getHeight() / 3
                    && scratch[1] + cur.getHeight() >= hostScreenTop + host.getHeight() - bottomTol) bestTop = Math.min(bestTop, scratch[1]);
        }
        if (cur instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                bestTop = findKeyboardPanelTop(host, group.getChildAt(i), hostScreenTop, minW, minH, bottomTol, scratch, bestTop, depth + 1);
            }
        }
        return bestTop;
    }

    static final class PanelBounds {
        final int topMarginPx, heightPx;
        PanelBounds(int topMarginPx, int heightPx) { this.topMarginPx = topMarginPx; this.heightPx = heightPx; }
    }

    private static final class PanelController {
        private final FrameLayout host, root, gridContainer; private final PanelBounds bounds;
        private final Context context; private final Palette palette; private final InputMethodService service;
        private final EditorInfo expectedEditor; private final long expectedGeneration; private final PanelState state;
        private final PanelHost hostBridge; private final LinearLayout groupTabsContainer;
        private final ImageView undoButton, pinButton; private HorizontalScrollView groupTabsScroll;
        private AdaptiveHeaderLayout headerLayout; private boolean autoClose; private String selectedGroupId; private Runnable pendingTabScroll;

        private PanelController(FrameLayout host, PanelBounds bounds, InputMethodService service, EditorInfo expectedEditor,
                long expectedGeneration, PanelState state, String panelTitle, String closeCd, String pinCd, String settingsCd, String undoCd, PanelHost hostBridge) {
            this.host = host; this.bounds = bounds; this.context = host.getContext(); this.palette = Palette.from(context);
            this.service = service; this.expectedEditor = expectedEditor; this.expectedGeneration = expectedGeneration;
            this.state = state; this.hostBridge = hostBridge; this.autoClose = state.autoClose;
            this.selectedGroupId = resolveInitialGroupId(state);

            root = new FrameLayout(context);
            root.setTag(PANEL_TAG); root.setBackgroundColor(palette.scrim); root.setClickable(true); root.setFocusable(false);
            root.setElevation(GboardTopRowUi.dp(context, 16));
            root.setOnClickListener(v -> runSafely(GboardTopRowFloatingPanelRuntime::dismissNow));

            LinearLayout card = new LinearLayout(context);
            card.setTag(CARD_TAG); card.setOrientation(LinearLayout.VERTICAL); card.setClickable(true);
            card.setBackground(GboardTopRowUi.roundedBox(palette.cardBackground, palette.cardStroke, GboardTopRowUi.dp(context, 1), GboardTopRowUi.dp(context, 18)));
            card.setPadding(GboardTopRowUi.dp(context, 10), GboardTopRowUi.dp(context, 8), GboardTopRowUi.dp(context, 10), GboardTopRowUi.dp(context, 10));
            card.setElevation(GboardTopRowUi.dp(context, 16));

            groupTabsContainer = new LinearLayout(context);
            groupTabsContainer.setOrientation(LinearLayout.HORIZONTAL); groupTabsContainer.setGravity(Gravity.CENTER_VERTICAL);
            undoButton = buildHeaderIconButton(undoCd, UNDO_BUTTON_TAG, GboardPatchesIcons.UNDO, palette.accent, v -> runSafely(() -> handleUndoClick(v)));
            updateUndoButtonVisibility();
            pinButton = buildHeaderIconButton(pinCd, PIN_BUTTON_TAG, 0, 0, v -> runSafely(() -> togglePin(v)));
            updatePinButtonVisual();

            card.addView(buildHeader(panelTitle, closeCd, settingsCd), GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            ScrollView scrollView = new ScrollView(context);
            scrollView.setVerticalScrollBarEnabled(false); scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            gridContainer = new FrameLayout(context);
            scrollView.addView(gridContainer, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            card.addView(scrollView, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, 0, GboardTopRowUi.dp(context, 6)));
            ((LinearLayout.LayoutParams) scrollView.getLayoutParams()).weight = 1f;

            renderGroupTabs();
            renderActiveGroupGrid();

            FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            int hM = GboardTopRowUi.dp(context, 10), vM = GboardTopRowUi.dp(context, 8);
            cardParams.setMargins(hM, vM, hM, vM);
            root.addView(card, cardParams);
        }

        private String resolveInitialGroupId(PanelState panelState) {
            if (panelState.groups.isEmpty()) return null;
            for (GroupEntry g : panelState.groups) if (g.id.equals(lastSelectedGroupId)) return g.id;
            return panelState.groups.get(0).id;
        }

        private LinearLayout buildHeader(String panelTitle, String closeCd, String settingsCd) {
            AdaptiveHeaderLayout header = new AdaptiveHeaderLayout(context);
            header.setOrientation(LinearLayout.HORIZONTAL); header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(GboardTopRowUi.dp(context, 2), 0, 0, 0);
            this.headerLayout = header;

            Drawable bolt = GboardPatchesIcons.create(GboardPatchesIcons.BOLT, palette.accent, context.getResources().getDisplayMetrics().density);
            if (bolt != null) {
                ImageView iv = new ImageView(context); iv.setImageDrawable(bolt); iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                LinearLayout.LayoutParams ip = GboardTopRowUi.lp(GboardTopRowUi.dp(context, 15), GboardTopRowUi.dp(context, 15));
                ip.setMarginEnd(GboardTopRowUi.dp(context, 4));
                header.addView(iv, ip);
            }
            TextView titleView = new TextView(context);
            titleView.setTag(TITLE_VIEW_TAG); titleView.setText(panelTitle); titleView.setTextColor(palette.headerText);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f); titleView.setTypeface(Typeface.DEFAULT_BOLD);
            titleView.setSingleLine(true); titleView.setEllipsize(TextUtils.TruncateAt.END);
            header.addView(titleView, GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            HorizontalScrollView tabsScroll = new HorizontalScrollView(context);
            tabsScroll.setTag(GROUP_TABS_SCROLL_TAG); tabsScroll.setHorizontalScrollBarEnabled(false);
            tabsScroll.setHorizontalFadingEdgeEnabled(true); tabsScroll.setFadingEdgeLength(GboardTopRowUi.dp(context, 14));
            tabsScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            tabsScroll.addView(groupTabsContainer, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams tabsParams = GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tabsParams.setMarginStart(GboardTopRowUi.dp(context, 6)); tabsParams.setMarginEnd(GboardTopRowUi.dp(context, 4));
            header.addView(tabsScroll, tabsParams);
            this.groupTabsScroll = tabsScroll;

            ImageView settingsBtn = buildHeaderIconButton(settingsCd, SETTINGS_BUTTON_TAG, GboardPatchesIcons.SETTINGS, palette.secondaryText,
                    v -> runSafely(() -> { v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); dismissNow(); runSafely(() -> hostBridge.openSettings(context)); }));
            ImageView closeBtn = buildHeaderIconButton(closeCd, CLOSE_BUTTON_TAG, GboardPatchesIcons.CLOSE, palette.secondaryText,
                    v -> runSafely(GboardTopRowFloatingPanelRuntime::dismissNow));

            int btnSize = GboardTopRowUi.dp(context, 30), gap = GboardTopRowUi.dp(context, 2);
            header.addView(undoButton, headerBtnLp(btnSize, 0, gap));
            header.addView(settingsBtn, headerBtnLp(btnSize, 0, 0));
            header.addView(pinButton, headerBtnLp(btnSize, gap, 0));
            header.addView(closeBtn, headerBtnLp(btnSize, gap, 0));
            header.bindAdaptiveTargets(titleView, tabsScroll, groupTabsContainer);
            return header;
        }

        private static LinearLayout.LayoutParams headerBtnLp(int size, int startMargin, int endMargin) {
            LinearLayout.LayoutParams lp = GboardTopRowUi.lp(size, size);
            lp.setMarginStart(startMargin); lp.setMarginEnd(endMargin);
            return lp;
        }

        private ImageView buildHeaderIconButton(String contentDesc, String tag, int iconId, int tint, View.OnClickListener listener) {
            ImageView b = new ImageView(context);
            b.setTag(tag); b.setScaleType(ImageView.ScaleType.CENTER_INSIDE); b.setContentDescription(contentDesc);
            int pad = GboardTopRowUi.dp(context, 6); b.setPadding(pad, pad, pad, pad);
            b.setBackground(GboardTopRowUi.ripplePill(Color.TRANSPARENT, Color.TRANSPARENT, 0, GboardTopRowUi.dp(context, 15), palette.ripple));
            if (iconId != 0) {
                Drawable d = GboardPatchesIcons.create(iconId, tint, context.getResources().getDisplayMetrics().density);
                if (d != null) b.setImageDrawable(d);
            }
            b.setOnClickListener(listener);
            return b;
        }

        private void handleUndoClick(View view) {
            if (view != null) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (isSessionStillValid(service, expectedEditor, expectedGeneration) && !GboardQuickJsFeature.isSensitiveOrIncognitoEditor(expectedEditor)) {
                GboardScriptUndoStack.tryUndo(service);
            }
            updateUndoButtonVisibility();
        }

        void updateUndoButtonVisibility() {
            boolean visible = isSessionStillValid(service, expectedEditor, expectedGeneration)
                    && !GboardQuickJsFeature.isSensitiveOrIncognitoEditor(expectedEditor) && GboardScriptUndoStack.canUndo(service);
            undoButton.setVisibility(visible ? View.VISIBLE : View.GONE);
        }

        private void togglePin(View view) {
            if (view != null) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            autoClose = !autoClose;
            updatePinButtonVisual();
            boolean newAutoClose = autoClose;
            runSafely(() -> hostBridge.setPanelAutoClose(context, newAutoClose));
        }

        private void updatePinButtonVisual() {
            boolean pinned = !autoClose;
            Drawable pinDrawable = GboardPatchesIcons.create(pinned ? GboardPatchesIcons.PIN_FILLED : GboardPatchesIcons.PIN_OUTLINED,
                    pinned ? palette.accent : palette.secondaryText, context.getResources().getDisplayMetrics().density);
            if (pinDrawable != null) pinButton.setImageDrawable(pinDrawable);
            pinButton.setBackground(GboardTopRowUi.ripplePill(pinned ? palette.jsBadgeBackground : Color.TRANSPARENT,
                    Color.TRANSPARENT, 0, GboardTopRowUi.dp(context, 15), palette.ripple));
        }

        private void renderGroupTabs() {
            groupTabsContainer.removeAllViews();
            if (state.groups.isEmpty() || (state.groups.size() == 1 && state.groups.get(0).label.isEmpty())) return;
            for (int i = 0; i < state.groups.size(); i++) {
                GroupEntry g = state.groups.get(i);
                boolean active = g.id.equals(selectedGroupId);
                TextView chip = new TextView(context);
                chip.setTag(GROUP_TAB_TAG_PREFIX + g.id); chip.setText(g.label.isEmpty() ? g.id : g.label);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f); chip.setTypeface(Typeface.DEFAULT_BOLD);
                chip.setSingleLine(true); chip.setGravity(Gravity.CENTER);
                chip.setTextColor(active ? palette.jsBadgeText : palette.secondaryText);
                chip.setPadding(GboardTopRowUi.dp(context, 9), GboardTopRowUi.dp(context, 4), GboardTopRowUi.dp(context, 9), GboardTopRowUi.dp(context, 4));
                chip.setBackground(GboardTopRowUi.ripplePill(active ? palette.jsBadgeBackground : palette.tileBackground,
                        active ? palette.jsTileStroke : palette.tileStroke, GboardTopRowUi.dp(context, 1), GboardTopRowUi.dp(context, 12), palette.ripple));
                chip.setOnClickListener(v -> runSafely(() -> {
                    if (!g.id.equals(selectedGroupId)) {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        selectedGroupId = g.id; lastSelectedGroupId = g.id;
                        renderGroupTabs(); renderActiveGroupGrid();
                    }
                }));
                LinearLayout.LayoutParams cp = GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) cp.setMarginStart(GboardTopRowUi.dp(context, 5));
                groupTabsContainer.addView(chip, cp);
            }
            if (headerLayout != null) headerLayout.requestLayout();
            scrollSelectedTabIntoView();
        }

        private void scrollSelectedTabIntoView() {
            if (groupTabsScroll == null || selectedGroupId == null) return;
            if (pendingTabScroll != null) { groupTabsScroll.removeCallbacks(pendingTabScroll); pendingTabScroll = null; }
            View activeChip = groupTabsContainer.findViewWithTag(GROUP_TAB_TAG_PREFIX + selectedGroupId);
            if (activeChip == null) return;
            pendingTabScroll = () -> runSafely(() -> {
                pendingTabScroll = null;
                if (activeChip.getParent() == groupTabsContainer && groupTabsScroll.getWidth() > 0) {
                    groupTabsScroll.smoothScrollTo(computeCenteredScrollX(activeChip.getLeft(), activeChip.getWidth(),
                            groupTabsScroll.getWidth(), groupTabsContainer.getWidth()), 0);
                }
            });
            groupTabsScroll.post(pendingTabScroll);
        }

        private void renderActiveGroupGrid() {
            gridContainer.removeAllViews();
            List<SlotEntry> visibleSlots = slotsForSelectedGroup();
            if (visibleSlots.isEmpty()) {
                TextView empty = new TextView(context);
                empty.setText(state.emptyGroupMessage.isEmpty() ? "No actions in this group" : state.emptyGroupMessage);
                empty.setTextColor(palette.secondaryText); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f); empty.setGravity(Gravity.CENTER);
                empty.setPadding(GboardTopRowUi.dp(context, 12), GboardTopRowUi.dp(context, 20), GboardTopRowUi.dp(context, 12), GboardTopRowUi.dp(context, 20));
                gridContainer.addView(empty, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return;
            }
            gridContainer.addView(buildSlotGrid(visibleSlots), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        private List<SlotEntry> slotsForSelectedGroup() {
            if (selectedGroupId == null || state.groups.size() <= 1) return state.slots;
            List<SlotEntry> filtered = new ArrayList<>();
            for (SlotEntry slot : state.slots) if (selectedGroupId.equals(slot.groupId)) filtered.add(slot);
            return filtered;
        }

        private LinearLayout buildSlotGrid(List<SlotEntry> visibleSlots) {
            LinearLayout grid = new LinearLayout(context);
            grid.setOrientation(LinearLayout.VERTICAL);
            int count = visibleSlots.size(), columns = state.columnsPerRow, gap = GboardTopRowUi.dp(context, columns >= 7 ? 4 : 6);
            for (int rowStart = 0; rowStart < count; rowStart += columns) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, rowStart > 0 ? gap : 0);
                for (int col = 0; col < columns; col++) {
                    int idx = rowStart + col;
                    LinearLayout.LayoutParams cellParams = GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (col > 0) cellParams.setMarginStart(gap);
                    if (idx < count) row.addView(buildSlotTile(visibleSlots.get(idx), columns), cellParams);
                    else { View spacer = new View(context); spacer.setVisibility(View.INVISIBLE); row.addView(spacer, cellParams); }
                }
                grid.addView(row, rowParams);
            }
            return grid;
        }

        private FrameLayout buildSlotTile(SlotEntry slot, int columns) {
            FrameLayout tile = new FrameLayout(context);
            tile.setMinimumHeight(GboardTopRowUi.dp(context, 46)); tile.setClickable(true); tile.setFocusable(false);
            tile.setBackground(GboardTopRowUi.ripplePill(slot.isJavaScript ? palette.jsTileBackground : palette.tileBackground,
                    slot.isJavaScript ? palette.jsTileStroke : palette.tileStroke, GboardTopRowUi.dp(context, 1), GboardTopRowUi.dp(context, 12), palette.ripple));
            int padH = GboardTopRowUi.dp(context, columns >= 7 ? 3 : 6);
            tile.setPadding(padH, GboardTopRowUi.dp(context, 4), padH, GboardTopRowUi.dp(context, 4));
            tile.setContentDescription(slot.displayText);

            TextView label = new TextView(context);
            label.setText(slot.displayText); label.setTextColor(palette.primaryText); label.setGravity(Gravity.CENTER);
            if (isShortLabel(slot.displayText)) {
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, columns >= 8 ? 15f : 18f);
                label.setSingleLine(true);
            } else {
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, columns <= 2 ? 13.5f : (columns >= 7 ? 10f : 11.5f));
                label.setMaxLines(2); label.setEllipsize(TextUtils.TruncateAt.END);
            }
            tile.addView(label, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));

            if (slot.isJavaScript) {
                TextView badge = new TextView(context);
                badge.setText("JS"); badge.setTextColor(palette.jsBadgeText); badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 7.5f);
                badge.setTypeface(Typeface.DEFAULT_BOLD); badge.setIncludeFontPadding(false);
                badge.setPadding(GboardTopRowUi.dp(context, 3), GboardTopRowUi.dp(context, 1), GboardTopRowUi.dp(context, 3), GboardTopRowUi.dp(context, 1));
                badge.setBackground(GboardTopRowUi.roundedBox(palette.jsBadgeBackground, Color.TRANSPARENT, 0, GboardTopRowUi.dp(context, 4)));
                tile.addView(badge, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END));
            }
            tile.setOnClickListener(view -> handleSlotClick(view, service, expectedEditor, expectedGeneration, autoClose, slot, hostBridge));
            return tile;
        }

        private void show() {
            FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, bounds.heightPx, Gravity.TOP);
            p.topMargin = bounds.topMarginPx;
            host.addView(root, p);
            root.bringToFront();
        }

        private boolean isAttached() { return root.getParent() != null; }

        private void close() {
            if (groupTabsScroll != null && pendingTabScroll != null) { groupTabsScroll.removeCallbacks(pendingTabScroll); pendingTabScroll = null; }
            ViewGroup parent = root.getParent() instanceof ViewGroup group ? group : host;
            if (parent != null) parent.removeView(root);
        }
    }

    private static final class AdaptiveHeaderLayout extends LinearLayout {
        private View titleView; private HorizontalScrollView tabsScroll; private LinearLayout tabsContainer;
        AdaptiveHeaderLayout(Context context) { super(context); }
        void bindAdaptiveTargets(View titleView, HorizontalScrollView tabsScroll, LinearLayout tabsContainer) {
            this.titleView = titleView; this.tabsScroll = tabsScroll; this.tabsContainer = tabsContainer;
        }

        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int totalWidth = MeasureSpec.getSize(widthMeasureSpec);
            if (titleView != null && tabsScroll != null && tabsContainer != null
                    && MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED && totalWidth > 0) {
                boolean hideTitle = false;
                if (tabsContainer.getChildCount() > 0) {
                    int unspec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                    tabsContainer.measure(unspec, unspec);
                    titleView.measure(unspec, unspec);
                    int titleNeeded = titleView.getMeasuredWidth();
                    if (titleView.getLayoutParams() instanceof MarginLayoutParams tlp) titleNeeded += tlp.getMarginStart() + tlp.getMarginEnd();
                    int fixedW = getPaddingStart() + getPaddingEnd();
                    for (int i = 0; i < getChildCount(); i++) {
                        View c = getChildAt(i);
                        if (c == titleView || c == tabsScroll || c.getVisibility() == View.GONE) continue;
                        ViewGroup.LayoutParams lp = c.getLayoutParams();
                        int w;
                        if (lp != null && lp.width > 0) w = lp.width; else { c.measure(unspec, unspec); w = c.getMeasuredWidth(); }
                        if (lp instanceof MarginLayoutParams mlp) w += mlp.getMarginStart() + mlp.getMarginEnd();
                        fixedW += w;
                    }
                    int margins = GboardTopRowUi.dp(getContext(), 6) + GboardTopRowUi.dp(getContext(), 4);
                    hideTitle = tabsContainer.getMeasuredWidth() > (totalWidth - fixedW - titleNeeded - margins);
                }
                int vis = hideTitle ? View.GONE : View.VISIBLE;
                if (titleView.getVisibility() != vis) titleView.setVisibility(vis);
                int desiredMargin = GboardTopRowUi.dp(getContext(), hideTitle ? 2 : 6);
                if (tabsScroll.getLayoutParams() instanceof MarginLayoutParams tlp && tlp.getMarginStart() != desiredMargin) tlp.setMarginStart(desiredMargin);
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }

    private static final class Palette {
        final int scrim, cardBackground, cardStroke, tileBackground, tileStroke, jsTileBackground, jsTileStroke;
        final int jsBadgeBackground, jsBadgeText, headerText, primaryText, secondaryText, accent, ripple;

        private Palette(int scrim, int cardBg, int cardStroke, int tileBg, int tileStroke, int jsTileBg, int jsTileStroke,
                int jsBadgeBg, int jsBadgeText, int headerText, int primaryText, int secondaryText, int accent, int ripple) {
            this.scrim = scrim; this.cardBackground = cardBg; this.cardStroke = cardStroke; this.tileBackground = tileBg;
            this.tileStroke = tileStroke; this.jsTileBackground = jsTileBg; this.jsTileStroke = jsTileStroke;
            this.jsBadgeBackground = jsBadgeBg; this.jsBadgeText = jsBadgeText; this.headerText = headerText;
            this.primaryText = primaryText; this.secondaryText = secondaryText; this.accent = accent; this.ripple = ripple;
        }

        static Palette from(Context context) {
            return GboardTopRowUi.isNight(context)
                    ? new Palette(0x66000000, 0xFF1F2227, 0xFF393E46, 0xFF2B3038, 0xFF3D434D, 0xFF24303F, 0xFF42628A,
                            0xFF395880, 0xFFD2E4FF, 0xFFE4E7EC, 0xFFF5F7FA, 0xFFAEB5BF, 0xFF8AB4F8, 0x33FFFFFF)
                    : new Palette(0x33000000, 0xFFF8F9FA, 0xFFDADCE0, 0xFFFFFFFF, 0xFFE0E3E7, 0xFFEEF4FD, 0xFFBBD3F8,
                            0xFFD2E3FC, 0xFF174EA6, 0xFF202124, 0xFF202124, 0xFF5F6368, 0xFF1A73E8, 0x22000000);
        }
    }
}
