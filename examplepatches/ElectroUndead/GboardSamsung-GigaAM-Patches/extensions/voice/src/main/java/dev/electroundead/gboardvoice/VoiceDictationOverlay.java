package dev.electroundead.gboardvoice;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.transition.ChangeBounds;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import dev.electroundead.gboardvoice.tts.TtsBridge;

import java.util.ArrayList;
import java.util.List;

/**
 * Dynamic Gboard ASR dictation modal with SwiftKey-style one-handed docking/side rail,
 * live drag-to-resize handles, continuous size sliders, directional insert indicators,
 * and an embedded live customization editor.
 * Preserves the lightweight compact spacebar push-to-talk overlay unchanged.
 */
public final class VoiceDictationOverlay {
    private static final String TAG_MODAL = "gigaam_dictation_modal";
    private static final String TAG_TITLE = "gigaam_dictation_title";
    private static final String TAG_STATUS = "gigaam_dictation_status";
    private static final String TAG_TIMER = "gigaam_dictation_timer";
    private static final String TAG_PREVIEW = "gigaam_dictation_preview";
    private static final String TAG_PREVIEW_SCROLL = "gigaam_dictation_preview_scroll";
    private static final String TAG_LEVEL = "gigaam_dictation_level";
    private static final String TAG_WAVEFORM = "gigaam_dictation_waveform";
    private static final String TAG_INDICATOR = "gigaam_dictation_indicator";
    private static final String TAG_AURORA = "gigaam_dictation_aurora";
    private static final String TAG_PAUSE_BOX = "gigaam_dictation_pause_box";
    private static final String TAG_PAUSE_ICON = "gigaam_dictation_pause_icon";
    private static final String TAG_COPY_BTN = "gigaam_dictation_copy_btn";
    private static final String TAG_LANG_BTN = "gigaam_dictation_lang_btn";
    private static final String TAG_HEADER_LANG_PILL = "gigaam_dictation_header_lang_pill";
    private static final String TAG_LANG_SWITCHER_ROW = "gigaam_dictation_lang_row";
    private static final String TAG_PTT_HINT = "gigaam_dictation_ptt_hint";
    private static final class MainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static Handler mainHandler() {
        return MainHandlerHolder.INSTANCE;
    }

    private static boolean sStreamMode = false;
    private static boolean sLocalStreamSupported = false;
    private static boolean sDirectEditorInsert = false;
    private static boolean sPaused = false;
    private static long sElapsedMs = 0L;
    private static String sStatusText = "";
    private static String sTranscriptText = "";
    private static boolean sEditMode = false;
    private static boolean sPendingOpenLangSwitcher = false;
    private static VoicePanelEditorController sEditorController = null;
    private static PopupWindow sActivePopup = null;
    private static final List<PopupWindow> sTrackedPopups = new ArrayList<>();
    private static View sPopupHost = null;
    private static View.OnAttachStateChangeListener sHostDetachListener = null;
    private static View.OnLayoutChangeListener sHostLayoutListener = null;
    private static Runnable sPendingReattachRunnable = null;
    private static int sRenderedOrientation = Configuration.ORIENTATION_UNDEFINED;
    private static int sRenderedWidthPx = 0;

    // Live view references for 60fps in-place drag/slider resizing without recreating PopupWindow
    private static LinearLayout sLivePanelRow = null;
    private static View sLivePanelCard = null;
    private static LinearLayout sLivePanelInner = null;
    private static ScrollView sLivePreviewScroll = null;
    private static View sLiveWaveform = null;
    private static LinearLayout sLiveRow1 = null;
    private static LinearLayout sLiveRow2 = null;
    private static TextView sLiveStatusTv = null;
    private static int sLiveScreenW = 0;
    private static int sLiveBottomInset = 0;
    private static boolean sLiveLandscapeSplit = false;
    private static LinearLayout sLiveOuterSheet = null;
    private static FrameLayout sLivePreviewSlot = null;
    private static boolean sLiveWasEditMode = false;
    private static boolean sLiveWasLandscapeSplit = false;
    private static Runnable sUndoExpireRunnable = null;
    private static boolean sUndoBannerActive = false;
    private static boolean sDraggingHandle = false;
    private static long sOverlayMountedAtMs = 0L;

    private VoiceDictationOverlay() {}

    public static void show(InputMethodService ims) {
        show(ims, false, true, false, false);
    }

    public static void show(InputMethodService ims, boolean streamMode, boolean localStreamSupported) {
        show(ims, streamMode, localStreamSupported, false, false);
    }

    public static void show(InputMethodService ims, boolean streamMode, boolean localStreamSupported, boolean pushToTalk) {
        show(ims, streamMode, localStreamSupported,
                localStreamSupported && VoiceSettings.isDirectEditorInsert(ims), pushToTalk);
    }

    public static void show(
            InputMethodService ims,
            boolean streamMode,
            boolean localStreamSupported,
            boolean directEditorInsert,
            boolean pushToTalk) {
        if (ims == null) return;
        mainHandler().post(() -> {
            try {
                if (pushToTalk) {
                    sEditMode = false;
                    sEditorController = null;
                    dismissActivePopup();
                    Dialog window = ims.getWindow();
                    if (window == null || window.getWindow() == null) return;
                    View decorView = window.getWindow().getDecorView();
                    if (!(decorView instanceof ViewGroup)) return;
                    ViewGroup decor = (ViewGroup) decorView;
                    removeExistingModal(decor);
                    FrameLayout host = findBestFrameHost(decor);
                    if (host == null) return;
                    showCompactPushToTalk(ims, host, streamMode && localStreamSupported);
                    return;
                }

                sStreamMode = streamMode;
                sLocalStreamSupported = localStreamSupported;
                sDirectEditorInsert = directEditorInsert;
                sPaused = VoiceRuntime.isPaused();
                sElapsedMs = VoiceRuntime.getElapsedMs();
                sTranscriptText = "";
                clearUndoBannerState();
                if (!VoiceSettings.isPanelHintSeen(ims)) {
                    sStatusText = "Совет: тяните ручку для размера \u00b7 \u270e — редактор";
                    VoiceSettings.setPanelHintSeen(ims, true);
                } else {
                    sStatusText = !directEditorInsert ? "Слушаю…" : "Говорите…";
                }
                sEditMode = false;
                sEditorController = null;
                sOverlayMountedAtMs = SystemClock.uptimeMillis();
                sDraggingHandle = false;
                renderDynamicModal(ims, VoiceSettings.getPanelConfig(ims));
            } catch (Throwable ignored) {}
        });
    }

    public static void refreshLiveHeader(InputMethodService ims) {
        if (ims == null) return;
        mainHandler().post(() -> {
            try {
                View modal = findModal(ims);
                if (modal == null) return;
                String provider = VoiceSettings.getProvider(ims);
                View title = modal.findViewWithTag(TAG_TITLE);
                if (title instanceof TextView) {
                    ((TextView) title).setText(formatProviderShort(ims, provider) + " \u25be");
                }
                View headerLangPill = modal.findViewWithTag(TAG_HEADER_LANG_PILL);
                if (headerLangPill instanceof TextView) {
                    ((TextView) headerLangPill).setText(formatHeaderLangPillLabel(ims) + " \u25be");
                }
                View langBtn = modal.findViewWithTag(TAG_LANG_BTN);
                if (langBtn instanceof TextView) {
                    ((TextView) langBtn).setText(formatLanguageButtonLabel(ims));
                }
                View langRow = modal.findViewWithTag(TAG_LANG_SWITCHER_ROW);
                if (langRow instanceof LinearLayout) {
                    VoicePanelConfig cfg = VoiceSettings.getPanelConfig(ims);
                    VoicePanelTheme.Palette p = VoicePanelTheme.resolvePalette(ims, cfg);
                    String current = VoiceRuntime.getCurrentLanguageCodeForOverlay(ims);
                    LinearLayout row = (LinearLayout) langRow;
                    for (int i = 0; i < row.getChildCount(); i++) {
                        View child = row.getChildAt(i);
                        if (!(child instanceof TextView) || !(child.getTag() instanceof String)) continue;
                        String code = (String) child.getTag();
                        boolean active = code.equalsIgnoreCase(current)
                                || (VoiceSettings.GIGAAM_MULTI_LANG_AUTO.equals(code) && "авто".equals(current));
                        TextView chip = (TextView) child;
                        chip.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                        chip.setTextColor(active ? Color.WHITE : p.fgCol);
                        chip.setBackground(VoicePanelTheme.makeRipplePill(
                                ims, active ? p.accentFill : p.cardCol,
                                active ? p.accentFill : p.strokeCol, 1, 12, p.rippleCol));
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    private static void enterEditMode(InputMethodService ims) {
        enterEditMode(ims, VoicePanelEditorController.TAB_BUTTONS);
    }

    private static void enterEditMode(InputMethodService ims, int initialTab) {
        if (ims == null) return;
        if (sEditMode && sEditorController != null) {
            sEditorController.openTab(initialTab);
            return;
        }
        VoiceRuntime.setPausedFromOverlay(true);
        sPaused = true;
        sStatusText = "На паузе · Редактор панели";
        sEditMode = true;
        VoicePanelConfig current = VoiceSettings.getPanelConfig(ims);
        sEditorController = new VoicePanelEditorController(current, initialTab, new VoicePanelEditorController.Callbacks() {
            @Override
            public void onDraftChanged() {
                if (sEditMode && sEditorController != null) {
                    renderDynamicModal(ims, sEditorController.getDraft());
                }
            }

            @Override
            public void onLiveDimensionsChanged(VoicePanelConfig draft) {
                if (sEditMode && draft != null) {
                    applyLiveDimensionPreview(ims, draft, null);
                }
            }

            @Override
            public void onSave(VoicePanelConfig config) {
                VoiceSettings.setPanelConfig(ims, config);
                sEditMode = false;
                sEditorController = null;
                sStatusText = sPaused ? "На паузе" : "Слушаю…";
                renderDynamicModal(ims, VoiceSettings.getPanelConfig(ims));
                Toast.makeText(ims, "Панель диктовки сохранена", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancel() {
                sEditMode = false;
                sEditorController = null;
                sStatusText = sPaused ? "На паузе" : "Слушаю…";
                renderDynamicModal(ims, VoiceSettings.getPanelConfig(ims));
            }
        });
        renderDynamicModal(ims, sEditorController.getDraft());
    }

    private static void mutateActiveConfigAndRerender(InputMethodService ims, ConfigMutator mutator) {
        if (sEditMode && sEditorController != null) {
            mutator.mutate(sEditorController.getDraft());
            renderDynamicModal(ims, sEditorController.getDraft());
        } else {
            VoicePanelConfig cfg = VoiceSettings.getPanelConfig(ims);
            mutator.mutate(cfg);
            VoiceSettings.setPanelConfig(ims, cfg);
            renderDynamicModal(ims, cfg);
        }
    }

    private interface ConfigMutator {
        void mutate(VoicePanelConfig cfg);
    }

    private static void clearLiveRefs() {
        sLivePanelRow = null;
        sLivePanelCard = null;
        sLivePanelInner = null;
        sLivePreviewScroll = null;
        sLiveWaveform = null;
        sLiveRow1 = null;
        sLiveRow2 = null;
        sLiveStatusTv = null;
        sLiveScreenW = 0;
        sLiveBottomInset = 0;
        sLiveLandscapeSplit = false;
        sLiveOuterSheet = null;
        sLivePreviewSlot = null;
        sLiveWasEditMode = false;
        sLiveWasLandscapeSplit = false;
    }

    private static void applyLiveDimensionPreview(InputMethodService ims, VoicePanelConfig cfg, String statusOverride) {
        if (ims == null || cfg == null || sLivePanelCard == null) return;
        try {
            VoicePanelTheme.Palette p = VoicePanelTheme.resolvePalette(ims, cfg);
            VoicePanelTheme.Dimensions dim = VoicePanelTheme.resolveDimensions(cfg);

            // 1. Update panel width in-place (skip width override in landscape 2-column split)
            if (!sLiveLandscapeSplit && sLiveScreenW > 0) {
                ViewGroup.LayoutParams cardLp = sLivePanelCard.getLayoutParams();
                if (cardLp instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) cardLp;
                    int effPct = cfg.effectiveWidthPercent();
                    if (cfg.isOneHand()) {
                        int sideMargin = dp(ims, Math.min(p.sideMarginDp, 6));
                        lp.width = computeOneHandCardWidthPx(ims, sLiveScreenW, effPct, sideMargin);
                    } else if (effPct >= 99) {
                        int sideMargin = dp(ims, p.sideMarginDp);
                        lp.width = Math.max(dp(ims, 240), sLiveScreenW - sideMargin * 2);
                    } else {
                        lp.width = Math.max(dp(ims, 240), Math.round(sLiveScreenW * (effPct / 100f)));
                    }
                    sLivePanelCard.setLayoutParams(lp);
                }
            }

            // 2. Update vertical padding, preview, waveform, and row heights in-place
            if (sLivePanelInner != null) {
                applyPanelInnerPadding(ims, sLivePanelInner, cfg, p, dim, sLiveBottomInset, sLiveLandscapeSplit);
            }
            if (sLivePreviewScroll != null) {
                ViewGroup.LayoutParams plp = sLivePreviewScroll.getLayoutParams();
                if (plp != null) {
                    plp.height = dp(ims, dim.previewHeightDp);
                    sLivePreviewScroll.setLayoutParams(plp);
                }
            }
            if (sLiveWaveform != null) {
                ViewGroup.LayoutParams wlp = sLiveWaveform.getLayoutParams();
                if (wlp != null) {
                    wlp.height = dp(ims, sLiveWaveform instanceof VoicePanelIndicator.LiveIndicatorView
                            ? resolveIndicatorHeightDp(cfg, dim)
                            : dim.waveHeightDp);
                    sLiveWaveform.setLayoutParams(wlp);
                }
            }
            if (sLiveRow1 != null) {
                int r1h = dp(ims, dim.row1HeightDp);
                for (int i = 0; i < sLiveRow1.getChildCount(); i++) {
                    View child = sLiveRow1.getChildAt(i);
                    ViewGroup.LayoutParams clp = child.getLayoutParams();
                    if (clp != null) {
                        clp.height = r1h;
                        child.setLayoutParams(clp);
                    }
                }
            }
            if (sLiveRow2 != null) {
                int r2h = dp(ims, dim.row2HeightDp);
                for (int i = 0; i < sLiveRow2.getChildCount(); i++) {
                    View child = sLiveRow2.getChildAt(i);
                    ViewGroup.LayoutParams clp = child.getLayoutParams();
                    if (clp != null) {
                        clp.height = r2h;
                        child.setLayoutParams(clp);
                    }
                }
            }

            // 3. Update bottom lift offset in-place
            if (sLivePanelRow != null && !sLiveLandscapeSplit) {
                ViewGroup.LayoutParams rlp = sLivePanelRow.getLayoutParams();
                if (rlp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) rlp;
                    if (sEditMode) {
                        mlp.bottomMargin = dp(ims, Math.min(cfg.bottomOffsetDp, 28));
                    } else {
                        mlp.bottomMargin = dp(ims, p.bottomMarginDp + cfg.bottomOffsetDp) + sLiveBottomInset;
                    }
                    sLivePanelRow.setLayoutParams(mlp);
                }
            }

            // 4. Update live status readout so the user sees exact measurements while dragging
            if (sLiveStatusTv != null) {
                if (statusOverride != null) {
                    sLiveStatusTv.setText(statusOverride);
                } else if (sEditMode) {
                    sLiveStatusTv.setText("Ширина " + cfg.effectiveWidthPercent()
                            + "% · Высота " + cfg.heightScale
                            + "% · Отступ " + cfg.bottomOffsetDp + " dp");
                }
            }
        } catch (Throwable ignored) {}
    }

    private static int computeOneHandCardWidthPx(Context ctx, int screenW, int pct, int sideMarginPx) {
        int desired = Math.round(screenW * (pct / 100f)) - sideMarginPx;
        int minSideRailPx = dp(ctx, 50);
        int maxAllowed = Math.max(dp(ctx, 220), screenW - minSideRailPx - sideMarginPx);
        return Math.max(dp(ctx, 220), Math.min(maxAllowed, desired));
    }

    private static TransitionSet makeSmoothTransition(long boundsMs, long fadeInMs, long fadeOutMs) {
        TransitionSet set = new TransitionSet();
        set.setOrdering(TransitionSet.ORDERING_TOGETHER);
        PathInterpolator interp = new PathInterpolator(0.2f, 0f, 0f, 1f);
        ChangeBounds cb = new ChangeBounds();
        cb.setDuration(boundsMs);
        cb.setInterpolator(interp);
        Fade fadeOut = new Fade(Fade.OUT);
        fadeOut.setDuration(fadeOutMs);
        fadeOut.setInterpolator(interp);
        Fade fadeIn = new Fade(Fade.IN);
        fadeIn.setDuration(fadeInMs);
        fadeIn.setInterpolator(interp);
        set.addTransition(cb);
        set.addTransition(fadeOut);
        set.addTransition(fadeIn);
        return set;
    }

    private static ChangeBounds makeBoundsOnlyTransition(long boundsMs) {
        ChangeBounds cb = new ChangeBounds();
        cb.setDuration(boundsMs);
        cb.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        return cb;
    }

    private static LinearLayout buildPortraitPanelRow(
            InputMethodService ims,
            VoicePanelConfig cfg,
            VoicePanelTheme.Palette p,
            View panelCard,
            int screenWidthPx,
            int bottomInset,
            boolean sheetBackdropToBottom) {
        LinearLayout panelRow = new LinearLayout(ims);
        panelRow.setOrientation(LinearLayout.HORIZONTAL);
        panelRow.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        panelRow.setClickable(false);
        panelRow.setFocusable(false);

        int effPct = cfg.effectiveWidthPercent();
        if (sheetBackdropToBottom) {
            GradientDrawable sheetBg = new GradientDrawable();
            sheetBg.setColor(p.dark ? 0xFF101218 : 0xFFE9EDF5);
            float r = dp(ims, p.cornerDp);
            sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
            panelRow.setBackground(sheetBg);
            panelRow.setPadding(0, 0, 0, dp(ims, p.bottomMarginDp) + bottomInset);
        }
        if (cfg.isOneHand()) {
            int sideMargin = dp(ims, Math.min(p.sideMarginDp, 6));
            int cardW = computeOneHandCardWidthPx(ims, screenWidthPx, effPct, sideMargin);
            LinearLayout sideRail = buildOneHandSideRail(ims, cfg, p, sEditMode);
            LinearLayout.LayoutParams railLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            railLp.gravity = Gravity.CENTER_VERTICAL;

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    cardW, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (VoicePanelConfig.HAND_RIGHT.equals(cfg.handMode)) {
                cardLp.rightMargin = sideMargin;
                panelRow.addView(sideRail, railLp);
                panelRow.addView(panelCard, cardLp);
            } else {
                cardLp.leftMargin = sideMargin;
                panelRow.addView(panelCard, cardLp);
                panelRow.addView(sideRail, railLp);
            }
        } else if (effPct >= 99) {
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            int sideMargin = dp(ims, p.sideMarginDp);
            cardLp.leftMargin = sideMargin;
            cardLp.rightMargin = sideMargin;
            panelRow.addView(panelCard, cardLp);
        } else {
            int cardW = Math.max(dp(ims, 240), Math.round(screenWidthPx * (effPct / 100f)));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    cardW, ViewGroup.LayoutParams.WRAP_CONTENT);
            panelRow.addView(panelCard, cardLp);
        }
        return panelRow;
    }

    private static void renderDynamicModal(InputMethodService ims, VoicePanelConfig cfg) {
        Dialog window = ims.getWindow();
        if (window == null || window.getWindow() == null) return;
        View decorView = window.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        FrameLayout host = findBestFrameHost(decor);
        if (host == null) return;

        DisplayMetrics dm = ims.getResources().getDisplayMetrics();
        int currentOrientation = ims.getResources().getConfiguration().orientation;
        boolean canReusePopup = sActivePopup != null
                && sActivePopup.isShowing()
                && sPopupHost == host
                && sActivePopup.getContentView() instanceof FrameLayout
                && currentOrientation == sRenderedOrientation
                && Math.abs(dm.widthPixels - sRenderedWidthPx) <= dp(ims, 80);

        final int preservedBottomInset = canReusePopup ? sLiveBottomInset : 0;
        final FrameLayout modal;
        if (canReusePopup) {
            modal = (FrameLayout) sActivePopup.getContentView();
        } else {
            dismissActivePopup();
            removeExistingModal(decor);
            modal = new FrameLayout(ims);
            modal.setTag(TAG_MODAL);
            modal.setClickable(false);
            modal.setFocusable(false);
        }

        VoicePanelTheme.Palette p = VoicePanelTheme.resolvePalette(ims, cfg);

        LinearLayout outerSheet = new LinearLayout(ims);
        outerSheet.setOrientation(LinearLayout.VERTICAL);
        outerSheet.setClickable(sEditMode);
        outerSheet.setFocusable(false);

        boolean willUsePopup = host.getWindowToken() != null;
        int bottomInset = canReusePopup ? preservedBottomInset
                : (willUsePopup ? 0 : resolveBottomNavInset(ims, decor, host));

        DisplayMetrics realDm = new DisplayMetrics();
        WindowManager wm = (WindowManager) ims.getSystemService(Context.WINDOW_SERVICE);
        if (wm != null && wm.getDefaultDisplay() != null) {
            wm.getDefaultDisplay().getRealMetrics(realDm);
        }
        final int rawNavPx = getRawNavBarInsetPx(decor, host);
        final int realScreenH = realDm.heightPixels;
        float density = Math.max(1f, dm.density);
        int widthDp = Math.round(dm.widthPixels / density);
        int heightDp = Math.round(dm.heightPixels / density);
        boolean dmIncludesNav = rawNavPx > 0 && realScreenH > 0 && dm.heightPixels >= realScreenH - dp(ims, 4);
        int navInsetDpForEditor = dmIncludesNav ? Math.round(rawNavPx / density) : 0;
        int usableHeightDp = Math.max(280, heightDp - navInsetDpForEditor);
        boolean landscapeSplit = sEditMode && sEditorController != null
                && VoicePanelEditorController.isLandscapeSplitDimensions(
                currentOrientation == Configuration.ORIENTATION_LANDSCAPE, widthDp, heightDp);

        final VoicePanelTheme.Dimensions dim = VoicePanelTheme.resolveDimensions(cfg, usableHeightDp);

        sLiveScreenW = dm.widthPixels;
        sLiveBottomInset = bottomInset;
        sLiveLandscapeSplit = landscapeSplit;

        int targetMinHeightPx = (!sEditMode && !landscapeSplit && cfg.matchKeyboardHeight)
                ? findKeyboardHeightInHost(ims, host, dm.heightPixels)
                : 0;
        View panelCard = buildPanelCard(ims, cfg, p, dim, sEditMode,
                sEditMode ? 0 : bottomInset, landscapeSplit, targetMinHeightPx);
        sLivePanelCard = panelCard;

        int safeBottomOffsetDp = usableHeightDp < 460
                ? Math.min(cfg.bottomOffsetDp, 16)
                : cfg.bottomOffsetDp;
        boolean sheetBackdropToBottom = !sEditMode
                && cfg.bottomOffsetDp == 0
                && (cfg.isOneHand() || cfg.effectiveWidthPercent() < 99);

        boolean canReuseEditShell = canReusePopup
                && sEditMode
                && sLiveWasEditMode
                && sEditorController != null
                && sLiveOuterSheet != null
                && sLivePreviewSlot != null
                && sLiveOuterSheet.getParent() == modal
                && landscapeSplit == sLiveWasLandscapeSplit;
        if (canReuseEditShell) {
            GradientDrawable editScrim = new GradientDrawable();
            editScrim.setColor(p.dark ? 0xFF0E1117 : 0xFFE9EEF6);
            float sr = dp(ims, 16);
            editScrim.setCornerRadii(new float[]{sr, sr, sr, sr, 0, 0, 0, 0});
            sLiveOuterSheet.setBackground(editScrim);

            TransitionManager.endTransitions(sLiveOuterSheet);
            TransitionManager.beginDelayedTransition(sLiveOuterSheet, makeBoundsOnlyTransition(170L));

            sLivePreviewSlot.removeAllViews();
            if (landscapeSplit) {
                sLivePanelRow = null;
                FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardLp.gravity = Gravity.BOTTOM;
                int splitSideMargin = Math.min(dp(ims, p.sideMarginDp), dp(ims, 10));
                cardLp.leftMargin = splitSideMargin;
                cardLp.rightMargin = splitSideMargin;
                cardLp.bottomMargin = 0;
                sLivePreviewSlot.addView(panelCard, cardLp);
            } else {
                LinearLayout panelRow = buildPortraitPanelRow(
                        ims, cfg, p, panelCard, dm.widthPixels, bottomInset, false);
                sLivePanelRow = panelRow;
                FrameLayout.LayoutParams rowLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rowLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                rowLp.bottomMargin = dp(ims, Math.min(safeBottomOffsetDp, 24));
                sLivePreviewSlot.addView(panelRow, rowLp);
            }

            int bodyDp = VoicePanelEditorController.computeBodyHeightDp(
                    landscapeSplit, heightDp, sEditorController.isPickerOpen(), navInsetDpForEditor, cfg.heightScale);
            if (sEditorController.refreshInPlace(dp(ims, bodyDp))) {
                return;
            }
        }

        if (sEditMode) {
            GradientDrawable editScrim = new GradientDrawable();
            editScrim.setColor(p.dark ? 0xFF0E1117 : 0xFFE9EEF6);
            float sr = dp(ims, 16);
            editScrim.setCornerRadii(new float[]{sr, sr, sr, sr, 0, 0, 0, 0});
            outerSheet.setBackground(editScrim);
        }

        FrameLayout editPreviewSlot = null;
        if (landscapeSplit) {
            sLivePanelRow = null;
            outerSheet.setOrientation(LinearLayout.HORIZONTAL);
            outerSheet.setGravity(Gravity.BOTTOM);
            outerSheet.setPadding(dp(ims, 8), dp(ims, 4), dp(ims, 8), dp(ims, 6) + bottomInset);

            FrameLayout previewHolder = new FrameLayout(ims);
            FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.gravity = Gravity.BOTTOM;
            int splitSideMargin = Math.min(dp(ims, p.sideMarginDp), dp(ims, 10));
            cardLp.leftMargin = splitSideMargin;
            cardLp.rightMargin = splitSideMargin;
            cardLp.bottomMargin = 0;
            previewHolder.addView(panelCard, cardLp);
            editPreviewSlot = previewHolder;

            LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.05f);
            leftLp.rightMargin = dp(ims, 8);
            outerSheet.addView(previewHolder, leftLp);

            int landBodyDp = VoicePanelEditorController.computeBodyHeightDp(
                    true, heightDp, sEditorController.isPickerOpen(), navInsetDpForEditor, cfg.heightScale);
            View editorDock = sEditorController.buildEditorDock(ims, dp(ims, landBodyDp));
            LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.95f);
            outerSheet.addView(editorDock, rightLp);
        } else {
            if (sEditMode) {
                outerSheet.setPadding(0, dp(ims, 4), 0, 0);
            }

            LinearLayout panelRow = buildPortraitPanelRow(
                    ims, cfg, p, panelCard, dm.widthPixels, bottomInset, sheetBackdropToBottom);
            sLivePanelRow = panelRow;

            if (sEditMode) {
                FrameLayout previewSlot = new FrameLayout(ims);
                FrameLayout.LayoutParams rowLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rowLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                rowLp.bottomMargin = dp(ims, Math.min(safeBottomOffsetDp, 24));
                previewSlot.addView(panelRow, rowLp);
                editPreviewSlot = previewSlot;
                outerSheet.addView(previewSlot, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            } else {
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (sheetBackdropToBottom) {
                    rowLp.bottomMargin = 0;
                } else if (p.bottomMarginDp > 0 || safeBottomOffsetDp > 0) {
                    rowLp.bottomMargin = dp(ims, p.bottomMarginDp + safeBottomOffsetDp) + bottomInset;
                }
                outerSheet.addView(panelRow, rowLp);
            }

            if (sEditMode && sEditorController != null) {
                int portraitBodyDp = VoicePanelEditorController.computeBodyHeightDp(
                        false, heightDp, sEditorController.isPickerOpen(), navInsetDpForEditor, cfg.heightScale);
                View editorDock = sEditorController.buildEditorDock(ims, dp(ims, portraitBodyDp));
                LinearLayout.LayoutParams dockLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dockLp.topMargin = dp(ims, 8);
                dockLp.leftMargin = dp(ims, 6);
                dockLp.rightMargin = dp(ims, 6);
                dockLp.bottomMargin = dp(ims, 6) + bottomInset;
                outerSheet.addView(editorDock, dockLp);
            }
        }

        sLiveOuterSheet = outerSheet;
        sLivePreviewSlot = sEditMode ? editPreviewSlot : null;
        sLiveWasEditMode = sEditMode;
        sLiveWasLandscapeSplit = landscapeSplit;

        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        sheetLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;

        if (canReusePopup && sActivePopup != null) {
            TransitionManager.endTransitions(modal);
            TransitionManager.beginDelayedTransition(modal, makeSmoothTransition(190L, 150L, 90L));
            modal.removeAllViews();
            modal.addView(outerSheet, sheetLp);
            final PopupWindow activePopupRef = sActivePopup;
            if (rawNavPx > 0 && realScreenH > 0) {
                modal.post(() -> {
                    try {
                        if (sActivePopup != activePopupRef || !activePopupRef.isShowing()) return;
                        int[] modalLoc = new int[2];
                        modal.getLocationOnScreen(modalLoc);
                        int modalBottom = modalLoc[1] + modal.getHeight();
                        int safeBottom = realScreenH - rawNavPx;
                        if (modalBottom > safeBottom + dp(ims, 2)) {
                            int overlap = Math.min(rawNavPx, modalBottom - safeBottom);
                            applyDynamicBottomInset(ims, panelCard, outerSheet, cfg, p, dim, overlap);
                        }
                    } catch (Throwable ignored) {}
                });
            }
            return;
        }

        modal.addView(outerSheet, sheetLp);
        outerSheet.setAlpha(0f);
        outerSheet.setTranslationY(dp(ims, 20));
        outerSheet.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180L)
                .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f))
                .start();

        boolean shownInPopup = false;
        if (host.getWindowToken() != null) {
            try {
                PopupWindow popup = new PopupWindow(
                        modal,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        false);
                popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                popup.setTouchable(true);
                popup.setOutsideTouchable(false);
                popup.setClippingEnabled(false);
                popup.setAnimationStyle(0);
                popup.setElevation(dp(ims, 24));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    popup.setWindowLayoutType(WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG);
                }
                popup.showAtLocation(host, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                // Measure the actual screen position after layout: only add overlap padding if WindowManager
                // let the PopupWindow extend underneath the system nav bar (Android 11-17 edge-to-edge).
                if (rawNavPx > 0 && realScreenH > 0) {
                    modal.post(() -> {
                        try {
                            if (sActivePopup != popup || !popup.isShowing()) return;
                            int[] modalLoc = new int[2];
                            modal.getLocationOnScreen(modalLoc);
                            int modalBottom = modalLoc[1] + modal.getHeight();
                            int safeBottom = realScreenH - rawNavPx;
                            if (modalBottom > safeBottom + dp(ims, 2)) {
                                int overlap = Math.min(rawNavPx, modalBottom - safeBottom);
                                applyDynamicBottomInset(ims, panelCard, outerSheet, cfg, p, dim, overlap);
                            }
                        } catch (Throwable ignored) {}
                    });
                }
                // Re-entrancy guard: if any listener created another popup while we were building, dismiss it.
                if (sActivePopup != null && sActivePopup != popup) {
                    try { sActivePopup.dismiss(); } catch (Throwable ignored) {}
                }
                sActivePopup = popup;
                sTrackedPopups.add(popup);
                sPopupHost = host;
                sRenderedOrientation = currentOrientation;
                sRenderedWidthPx = dm.widthPixels;
                sHostDetachListener = new View.OnAttachStateChangeListener() {
                    @Override
                    public void onViewAttachedToWindow(View v) {}

                    @Override
                    public void onViewDetachedFromWindow(View v) {
                        boolean wasEdit = sEditMode;
                        VoicePanelEditorController savedEditor = sEditorController;
                        dismissActivePopup();
                        scheduleReattachOrCancel(ims, wasEdit, savedEditor, 260);
                    }
                };
                sHostLayoutListener = (v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                    int nowOrient = ims.getResources().getConfiguration().orientation;
                    int nowW = ims.getResources().getDisplayMetrics().widthPixels;
                    if (nowOrient != sRenderedOrientation || Math.abs(nowW - sRenderedWidthPx) > dp(ims, 80)) {
                        mainHandler().post(() -> {
                            if (!VoiceRuntime.isRecording() || sActivePopup == null || !sActivePopup.isShowing()) return;
                            VoicePanelConfig activeCfg = (sEditMode && sEditorController != null)
                                    ? sEditorController.getDraft()
                                    : VoiceSettings.getPanelConfig(ims);
                            renderDynamicModal(ims, activeCfg);
                        });
                    }
                };
                host.addOnAttachStateChangeListener(sHostDetachListener);
                host.addOnLayoutChangeListener(sHostLayoutListener);
                shownInPopup = true;
            } catch (Throwable ignored) {
                dismissActivePopup();
            }
        }

        if (!shownInPopup) {
            modal.setElevation(dp(ims, 24));
            modal.setOnApplyWindowInsetsListener((v, insets) -> {
                int dynInset = Math.max(
                        extractNavBottomInset(insets) - host.getPaddingBottom(),
                        resolveBottomNavInset(ims, decor, host));
                applyDynamicBottomInset(ims, panelCard, outerSheet, cfg, p, dim, Math.max(0, dynInset));
                return insets;
            });
            host.addView(modal, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            modal.bringToFront();
            modal.requestApplyInsets();
            modal.post(() -> {
                int postInset = resolveBottomNavInset(ims, decor, host);
                if (postInset > 0) {
                    applyDynamicBottomInset(ims, panelCard, outerSheet, cfg, p, dim, postInset);
                }
            });
        }
    }

    /**
     * SwiftKey-style floating side rail rendered in the empty strip opposite the docked
     * one-handed dictation panel: Expand to full width, Flip hand side, and Size controls.
     */
    private static LinearLayout buildOneHandSideRail(
            InputMethodService ims,
            VoicePanelConfig cfg,
            VoicePanelTheme.Palette p,
            boolean editPreview) {
        LinearLayout rail = new LinearLayout(ims);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setGravity(Gravity.CENTER);
        rail.setPadding(dp(ims, 4), dp(ims, 6), dp(ims, 4), dp(ims, 6));

        int btnSize = dp(ims, 38);
        int gap = dp(ims, 10);

        // 1. Expand to full width (SwiftKey diagonal arrows)
        FrameLayout expandBtn = makeSideRailButton(ims, p, btnSize, "На всю ширину");
        expandBtn.addView(new VoicePanelTheme.ExpandFullIconView(ims, p.fgCol),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        expandBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            mutateActiveConfigAndRerender(ims, c -> c.setHandMode(VoicePanelConfig.HAND_FULL));
        });
        LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(btnSize, btnSize);
        eLp.bottomMargin = gap;
        rail.addView(expandBtn, eLp);

        // 2. Flip hand side (SwiftKey directional arrow pointing into the empty space)
        boolean dockedRight = VoicePanelConfig.HAND_RIGHT.equals(cfg.handMode);
        FrameLayout flipBtn = makeSideRailButton(ims, p, btnSize,
                dockedRight ? "Перенести влево" : "Перенести вправо");
        flipBtn.addView(new VoicePanelTheme.FlipHandIconView(ims, p.accentFill, dockedRight),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        flipBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            mutateActiveConfigAndRerender(ims, VoicePanelConfig::toggleHandSide);
        });
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(btnSize, btnSize);
        fLp.bottomMargin = gap;
        rail.addView(flipBtn, fLp);

        // 3. Quick size & layout editor button (↕)
        FrameLayout resizeBtn = makeSideRailButton(ims, p, btnSize, "Размер и блоки");
        resizeBtn.addView(new VoicePanelTheme.ResizeArrowsIconView(ims, p.subCol),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        resizeBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (editPreview && sEditorController != null) {
                sEditorController.openTab(VoicePanelEditorController.TAB_BLOCKS);
            } else {
                enterEditMode(ims, VoicePanelEditorController.TAB_BLOCKS);
            }
        });
        rail.addView(resizeBtn, new LinearLayout.LayoutParams(btnSize, btnSize));

        return rail;
    }

    private static FrameLayout makeSideRailButton(
            InputMethodService ims,
            VoicePanelTheme.Palette p,
            int sizePx,
            String contentDesc) {
        FrameLayout btn = new FrameLayout(ims);
        btn.setContentDescription(contentDesc);
        btn.setClickable(true);
        btn.setFocusable(false);
        btn.setElevation(dp(ims, 6));
        btn.setBackground(VoicePanelTheme.makeRipplePill(ims, p.cardCol, p.strokeCol, 1, 13, p.rippleCol));
        btn.setMinimumWidth(sizePx);
        btn.setMinimumHeight(sizePx);
        return btn;
    }

    private static void applyPanelInnerPadding(
            InputMethodService ims,
            LinearLayout root,
            VoicePanelConfig cfg,
            VoicePanelTheme.Palette p,
            VoicePanelTheme.Dimensions dim,
            int internalBottomInset,
            boolean landscapeSplit) {
        int baseH = dp(ims, dim.padH);
        int extraGrabber = (cfg.isOneHand() && !landscapeSplit) ? dp(ims, 10) : 0;
        int padL = baseH + (VoicePanelConfig.HAND_RIGHT.equals(cfg.handMode) ? extraGrabber : 0);
        int padR = baseH + (VoicePanelConfig.HAND_LEFT.equals(cfg.handMode) ? extraGrabber : 0);
        int topPad = Math.max(dp(ims, 4), dp(ims, dim.padTop) - dp(ims, 4));
        int bottomPad = landscapeSplit
                ? dp(ims, 8)
                : (dp(ims, dim.padBottom)
                        + ((p.bottomMarginDp > 0 || cfg.bottomOffsetDp > 0 || sEditMode) ? 0 : internalBottomInset));
        root.setPadding(padL, topPad, padR, bottomPad);
    }

    private static void applyDynamicBottomInset(
            InputMethodService ims,
            View panelCard,
            LinearLayout outerSheet,
            VoicePanelConfig cfg,
            VoicePanelTheme.Palette p,
            VoicePanelTheme.Dimensions dim,
            int inset) {
        sLiveBottomInset = inset;
        if (sEditMode) {
            if (outerSheet.getOrientation() == LinearLayout.HORIZONTAL) {
                outerSheet.setPadding(dp(ims, 8), dp(ims, 4), dp(ims, 8), dp(ims, 6) + inset);
            } else if (outerSheet.getChildCount() >= 2) {
                View dock = outerSheet.getChildAt(1);
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) dock.getLayoutParams();
                lp.bottomMargin = dp(ims, 6) + inset;
                dock.setLayoutParams(lp);
            }
        } else if ((cfg.isOneHand() || cfg.effectiveWidthPercent() < 99) && cfg.bottomOffsetDp == 0 && sLivePanelRow != null) {
            sLivePanelRow.setPadding(0, 0, 0, dp(ims, p.bottomMarginDp) + inset);
        } else if (p.bottomMarginDp > 0 || cfg.bottomOffsetDp > 0) {
            View target = sLivePanelRow != null ? sLivePanelRow : panelCard;
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) target.getLayoutParams();
            lp.bottomMargin = dp(ims, p.bottomMarginDp + cfg.bottomOffsetDp) + inset;
            target.setLayoutParams(lp);
        } else if (sLivePanelInner != null) {
            applyPanelInnerPadding(ims, sLivePanelInner, cfg, p, dim, inset, sLiveLandscapeSplit);
        }
    }

    private static View buildPanelCard(
            InputMethodService ims,
            VoicePanelConfig cfg,
            VoicePanelTheme.Palette p,
            VoicePanelTheme.Dimensions dim,
            boolean editPreview,
            int internalBottomInset,
            boolean landscapeSplit,
            int targetMinHeightPx) {
        String provider = VoiceSettings.getProvider(ims);
        String engineName = formatProviderShort(ims, provider);
        DisplayMetrics cardDm = ims.getResources().getDisplayMetrics();
        int screenWidthDp = Math.round(cardDm.widthPixels / Math.max(1f, cardDm.density));
        int estCardWidthDp = landscapeSplit
                ? Math.round(screenWidthDp * 0.52f)
                : Math.round(screenWidthDp * (cfg.effectiveWidthPercent() / 100f));
        boolean narrow = estCardWidthDp <= 340;

        FrameLayout cardShell = new FrameLayout(ims);
        cardShell.setClickable(true);
        cardShell.setFocusable(false);
        if (targetMinHeightPx > 0) {
            cardShell.setMinimumHeight(targetMinHeightPx);
        }
        cardShell.setBackground(VoicePanelTheme.makePanelBackground(ims, p,
                landscapeSplit || cfg.isOneHand() || cfg.bottomOffsetDp > 0 || cfg.effectiveWidthPercent() < 99));
        cardShell.setClipToOutline(true);
        cardShell.setElevation(dp(ims, p.allCornersRounded || cfg.isOneHand() || cfg.bottomOffsetDp > 0 ? 16 : 12));

        // Optional Apple-Intelligence-style top aurora edge glow (INDICATOR_AURORA)
        if (VoicePanelConfig.INDICATOR_AURORA.equals(cfg.indicatorStyle)) {
            VoicePanelIndicator.AuroraEdgeView aurora = new VoicePanelIndicator.AuroraEdgeView(
                    ims, p.accentFill, p.dark, editPreview);
            aurora.setTag(TAG_AURORA);
            aurora.setPaused(sPaused && !editPreview);
            FrameLayout.LayoutParams auroraLp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, dp(ims, 34));
            auroraLp.gravity = Gravity.TOP;
            cardShell.addView(aurora, auroraLp);
        }

        LinearLayout root = new LinearLayout(ims);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setClickable(true);
        root.setFocusable(false);
        if (targetMinHeightPx > 0) {
            root.setMinimumHeight(targetMinHeightPx);
        }
        applyPanelInnerPadding(ims, root, cfg, p, dim, internalBottomInset, landscapeSplit);
        sLivePanelInner = root;

        // Fail-safe entry to editor on long-press of panel background (works even when top bar is hidden)
        if (!editPreview) {
            root.setOnLongClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                enterEditMode(ims);
                return true;
            });
        }

        // 0. Top drag-to-resize grabber bar (vertical live height resize)
        View topGrabber = buildTopHeightGrabber(ims, cfg, p);
        LinearLayout.LayoutParams grabLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ims, 14));
        grabLp.bottomMargin = dp(ims, 2);
        root.addView(topGrabber, grabLp);

        HorizontalScrollView langSwitcher = buildLanguageSwitcher(ims, p);
        HorizontalScrollView engineSwitcher = buildEngineSwitcher(ims, provider, p, langSwitcher);

        // 1. Optional Top bar (adaptive fit without HorizontalScrollView clipping)
        View topBarView = null;
        if (cfg.showTopBar) {
            LinearLayout topBar = new LinearLayout(ims);
            topBarView = topBar;
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout pillsRow = new LinearLayout(ims);
            pillsRow.setOrientation(LinearLayout.HORIZONTAL);
            pillsRow.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);

            DisplayMetrics dm = ims.getResources().getDisplayMetrics();
            float cfgFontScale = ims.getResources().getConfiguration().fontScale;
            float chromeScale = Math.max(0.95f, Math.min(1.06f, cfgFontScale > 0f ? cfgFontScale : 1.0f));
            boolean compactChrome = narrow || landscapeSplit || cfgFontScale > 1.1f;

            float basePillDp = (compactChrome ? 10.5f : 11.5f) * chromeScale;
            float timerDp = (compactChrome ? 11.5f : 12.5f) * chromeScale;
            int editSizeDp = (narrow || landscapeSplit) ? 28 : 30;
            int editSizePx = dp(ims, editSizeDp);

            int cardWpx;
            if (landscapeSplit) {
                cardWpx = Math.round(dm.widthPixels * 0.50f) - dp(ims, 36);
            } else if (cfg.isOneHand()) {
                cardWpx = computeOneHandCardWidthPx(ims, dm.widthPixels,
                        cfg.effectiveWidthPercent(), dp(ims, Math.min(p.sideMarginDp, 6)));
            } else if (cfg.effectiveWidthPercent() >= 99) {
                cardWpx = dm.widthPixels - dp(ims, p.sideMarginDp) * 2;
            } else {
                cardWpx = Math.max(dp(ims, 240),
                        Math.round(dm.widthPixels * (cfg.effectiveWidthPercent() / 100f)));
            }
            int cardInnerWpx = Math.max(dp(ims, 180), cardWpx - root.getPaddingLeft() - root.getPaddingRight());

            int timerReservePx = 0;
            if (cfg.showTimer) {
                Paint tPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                tPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
                tPaint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, timerDp, dm));
                timerReservePx = (int) Math.ceil(tPaint.measureText("00:00")) + dp(ims, 8);
            }
            int rightReservePx = editSizePx + dp(ims, 4) + editSizePx + dp(ims, 4) + timerReservePx;
            int availPillsPx = Math.max(dp(ims, 60), cardInnerWpx - rightReservePx);

            boolean isOffline = VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)
                    || VoiceSettings.PROVIDER_TINYASR.equals(provider);

            List<TextView> pillViews = new ArrayList<>(3);
            List<String> pillTexts = new ArrayList<>(3);

            TextView enginePill = new TextView(ims);
            enginePill.setTag(TAG_TITLE);
            String engineLabel = engineName + " \u25be";
            enginePill.setText(engineLabel);
            enginePill.setTextColor(p.fgCol);
            enginePill.setTypeface(Typeface.DEFAULT_BOLD);
            enginePill.setBackground(VoicePanelTheme.makeRipplePill(ims, p.cardCol, p.strokeCol, 1, 12, p.rippleCol));
            enginePill.setClickable(true);
            enginePill.setFocusable(false);
            enginePill.setOnClickListener(v -> {
                if (editPreview) return;
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                boolean opening = engineSwitcher.getVisibility() != View.VISIBLE;
                setSwitcherVisible(engineSwitcher, opening);
                boolean showLangWithEngine = opening && supportsInlineLangSwitcher(ims, provider);
                positionLangSwitcher(ims, langSwitcher, showLangWithEngine);
                setSwitcherVisible(langSwitcher, showLangWithEngine);
                enginePill.setText(engineName + (opening ? " \u25b4" : " \u25be"));
                View lpView = root.findViewWithTag(TAG_HEADER_LANG_PILL);
                if (lpView instanceof TextView) {
                    ((TextView) lpView).setText(formatHeaderLangPillLabel(ims) + (showLangWithEngine ? " \u25b4" : " \u25be"));
                }
            });
            enginePill.setOnLongClickListener(v -> {
                if (editPreview) return true;
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                VoiceRuntime.openSettingsFromOverlay();
                return true;
            });
            pillViews.add(enginePill);
            pillTexts.add(engineLabel);

            String[][] langChoices = VoiceRuntime.getLanguageChoicesForOverlay(ims);
            if (langChoices.length > 0) {
                TextView langPill = new TextView(ims);
                langPill.setTag(TAG_HEADER_LANG_PILL);
                String langPillBase = formatHeaderLangPillLabel(ims);
                String langPillLabel = langPillBase + " \u25be";
                langPill.setText(langPillLabel);
                langPill.setTextColor(p.accentFill);
                langPill.setTypeface(Typeface.DEFAULT_BOLD);
                langPill.setGravity(Gravity.CENTER);
                langPill.setMinWidth(dp(ims, 52));
                langPill.setBackground(VoicePanelTheme.makeRipplePill(ims, p.accentSoft, p.accentFill, 1, 12, p.rippleCol));
                langPill.setClickable(true);
                langPill.setFocusable(false);
                langPill.setOnClickListener(v -> {
                    if (editPreview) return;
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    boolean engineWasOpen = engineSwitcher.getVisibility() == View.VISIBLE;
                    setSwitcherVisible(engineSwitcher, false);
                    enginePill.setText(engineName + " \u25be");
                    boolean opening = engineWasOpen || langSwitcher.getVisibility() != View.VISIBLE;
                    positionLangSwitcher(ims, langSwitcher, false);
                    setSwitcherVisible(langSwitcher, opening);
                    langPill.setText(formatHeaderLangPillLabel(ims) + (opening ? " \u25b4" : " \u25be"));
                });
                pillViews.add(langPill);
                pillTexts.add(langPillLabel);
            }

            TextView modePill = new TextView(ims);
            String modeLabel = isOffline ? (sStreamMode ? "Стрим" : "По кнопке") : "Облако";
            modePill.setText(modeLabel);
            modePill.setTextColor(sLocalStreamSupported ? p.accentFill : p.subCol);
            modePill.setTypeface(Typeface.DEFAULT_BOLD);
            modePill.setBackground(VoicePanelTheme.makeRipplePill(
                    ims, p.cardCol, sLocalStreamSupported ? p.accentFill : p.strokeCol, 1, 12, p.rippleCol));
            if (isOffline && !editPreview) {
                modePill.setClickable(true);
                modePill.setFocusable(false);
                modePill.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.toggleDictationModeFromOverlay();
                });
            }
            pillViews.add(modePill);
            pillTexts.add(modeLabel);

            if (sLocalStreamSupported) {
                TextView targetPill = new TextView(ims);
                String targetLabel = VoicePanelConfig.formatInsertTargetLabel(sDirectEditorInsert);
                targetPill.setText(targetLabel);
                targetPill.setTextColor(sDirectEditorInsert ? p.accentFill : p.subCol);
                targetPill.setTypeface(Typeface.DEFAULT_BOLD);
                targetPill.setBackground(VoicePanelTheme.makeRipplePill(
                        ims, p.cardCol, sDirectEditorInsert ? p.accentFill : p.strokeCol, 1, 12, p.rippleCol));
                if (!editPreview) {
                    targetPill.setClickable(true);
                    targetPill.setFocusable(false);
                    targetPill.setOnClickListener(v -> {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        VoiceRuntime.toggleInsertTargetFromOverlay();
                    });
                }
                pillViews.add(targetPill);
                pillTexts.add(targetLabel);
            }

            int pillCount = pillViews.size();
            int pillPadH = dp(ims, compactChrome ? 6 : 8);
            int pillGap = dp(ims, compactChrome ? 4 : 5);
            int pillPadV = dp(ims, 5);
            int strokeBuffer = dp(ims, 2);

            Paint pMeasure = new Paint(Paint.ANTI_ALIAS_FLAG);
            pMeasure.setTypeface(Typeface.DEFAULT_BOLD);
            pMeasure.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, basePillDp, dm));
            float[] natTextWidths = new float[pillCount];
            float totalNatTextPx = 0f;
            for (int i = 0; i < pillCount; i++) {
                natTextWidths[i] = pMeasure.measureText(pillTexts.get(i));
                totalNatTextPx += natTextWidths[i];
            }
            float totalNaturalPx = totalNatTextPx
                    + pillCount * (pillPadH * 2 + strokeBuffer)
                    + (pillCount - 1) * pillGap;

            boolean useWeightedAutoSize = false;
            float resolvedPillDp = basePillDp;
            if (totalNaturalPx > availPillsPx) {
                pillPadH = dp(ims, 4);
                pillGap = dp(ims, 3);
                pillPadV = dp(ims, 4);
                int overhead = pillCount * (pillPadH * 2 + strokeBuffer) + (pillCount - 1) * pillGap;
                float availTextPx = availPillsPx - overhead;
                float candidateDp = (availTextPx > 0 && totalNatTextPx > 0)
                        ? Math.min(basePillDp, basePillDp * (availTextPx / totalNatTextPx))
                        : 0f;
                if (candidateDp >= 8.5f) {
                    resolvedPillDp = candidateDp;
                    // Guard against rounding overshoot
                    while (resolvedPillDp > 8.5f) {
                        pMeasure.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, resolvedPillDp, dm));
                        float sum = overhead;
                        for (int i = 0; i < pillCount; i++) {
                            sum += pMeasure.measureText(pillTexts.get(i));
                        }
                        if (sum <= availPillsPx) break;
                        resolvedPillDp -= 0.25f;
                    }
                } else {
                    useWeightedAutoSize = true;
                }
            }

            int maxAutoPx = Math.max(dp(ims, 8), Math.round(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, basePillDp, dm)));
            int minAutoPx = Math.max(1, dp(ims, 7));

            for (int i = 0; i < pillCount; i++) {
                TextView pill = pillViews.get(i);
                pill.setIncludeFontPadding(false);
                pill.setGravity(Gravity.CENTER);
                pill.setPadding(pillPadH, pillPadV, pillPadH, pillPadV);
                pill.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams plp;
                if (useWeightedAutoSize) {
                    float w = Math.max(1f, natTextWidths[i] + pillPadH * 2f);
                    applyActionButtonAutoSizePx(pill, maxAutoPx, minAutoPx);
                    plp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, w);
                } else {
                    pill.setSingleLine(true);
                    pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, resolvedPillDp);
                    plp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                }
                if (i < pillCount - 1) {
                    plp.rightMargin = pillGap;
                }
                pillsRow.addView(pill, plp);
            }

            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            rowLp.rightMargin = dp(ims, 4);
            topBar.addView(pillsRow, rowLp);

            if (cfg.showTimer) {
                TextView timerTv = new TextView(ims);
                timerTv.setTag(TAG_TIMER);
                timerTv.setText(formatTimerClock(sElapsedMs));
                timerTv.setSingleLine(true);
                timerTv.setIncludeFontPadding(false);
                timerTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, timerDp);
                timerTv.setTextColor(sPaused ? p.subCol : p.waveCol);
                timerTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                timerTv.setPadding(dp(ims, 3), 0, dp(ims, 3), 0);
                topBar.addView(timerTv, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }

            FrameLayout editBtn = new FrameLayout(ims);
            editBtn.setContentDescription("Настроить панель");
            editBtn.setClickable(true);
            editBtn.setFocusable(false);
            editBtn.setBackground(VoicePanelTheme.makeRipplePill(
                    ims,
                    editPreview ? p.accentFill : p.cardCol,
                    editPreview ? p.accentFill : p.strokeCol,
                    1, 10, p.rippleCol));
            editBtn.addView(new VoicePanelTheme.EditPencilIconView(ims, editPreview ? Color.WHITE : p.fgCol),
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            editBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (editPreview) {
                    sEditMode = false;
                    sEditorController = null;
                    sStatusText = sPaused ? "На паузе" : "Слушаю…";
                    renderDynamicModal(ims, VoiceSettings.getPanelConfig(ims));
                } else {
                    enterEditMode(ims);
                }
            });
            LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(editSizePx, editSizePx);
            editLp.rightMargin = dp(ims, 4);
            topBar.addView(editBtn, editLp);

            FrameLayout closeBtn = new FrameLayout(ims);
            closeBtn.setContentDescription("Закрыть диктовку");
            closeBtn.setClickable(true);
            closeBtn.setFocusable(false);
            closeBtn.setBackground(VoicePanelTheme.makeRipplePill(ims, Color.TRANSPARENT, Color.TRANSPARENT, 0, 15, p.rippleCol));
            closeBtn.addView(new VoicePanelTheme.CloseIconView(ims, p.subCol),
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            closeBtn.setOnClickListener(v -> {
                if (editPreview) return;
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                VoiceRuntime.cancelDictationFromOverlay();
            });
            topBar.addView(closeBtn, new LinearLayout.LayoutParams(editSizePx, editSizePx));

            root.addView(topBar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Body stack: keeps panel height 100% locked while engine/lang switchers float smoothly over the top
        FrameLayout bodyStack = new FrameLayout(ims);
        LinearLayout bodyCol = new LinearLayout(ims);
        bodyCol.setOrientation(LinearLayout.VERTICAL);

        // 2. Center: optional modal preview + optional status + waveform & pause circle
        VoiceOverlayGestureController.BusyCheck gestureBusyCheck = () ->
                sDraggingHandle
                        || engineSwitcher.getVisibility() == View.VISIBLE
                        || langSwitcher.getVisibility() == View.VISIBLE;
        VoiceOverlayGestureController.Listener gestureListener = (dir, actionId) ->
                dispatchGestureAction(ims, actionId, engineSwitcher, langSwitcher);
        boolean centerGesturesActive = !editPreview && cfg.gesturesEnabled && !cfg.isCustomGestureRectMode();
        boolean customRectPreview = editPreview && cfg.gesturesEnabled && cfg.isCustomGestureRectMode()
                && sEditorController != null
                && sEditorController.getActiveTab() == VoicePanelEditorController.TAB_GESTURES;
        boolean customRectLive = !editPreview && cfg.gesturesEnabled && cfg.isCustomGestureRectMode();
        boolean suppressCenterTapClick = centerGesturesActive
                && VoicePanelConfig.isActiveGestureAction(cfg.gestureTap);

        LinearLayout center = new LinearLayout(ims);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams centerLp = targetMinHeightPx > 0
                ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        centerLp.topMargin = dp(ims, dim.centerTopGap);
        centerLp.bottomMargin = dp(ims, dim.centerBottomGap);

        boolean showModalPreviewBox = !sDirectEditorInsert && !editPreview;
        sLivePreviewScroll = null;
        if (showModalPreviewBox) {
            ScrollView previewScroll = new ScrollView(ims);
            previewScroll.setTag(TAG_PREVIEW_SCROLL);
            previewScroll.setFillViewport(false);
            previewScroll.setVerticalScrollBarEnabled(true);
            GradientDrawable previewBg = new GradientDrawable();
            previewBg.setColor(p.previewBgCol);
            previewBg.setCornerRadius(dp(ims, 12));
            previewScroll.setBackground(previewBg);
            if (!sLocalStreamSupported && (sTranscriptText == null || sTranscriptText.isEmpty())) {
                previewScroll.setVisibility(View.GONE);
            }

            TextView preview = new TextView(ims);
            preview.setTag(TAG_PREVIEW);
            preview.setText(sTranscriptText == null ? "" : sTranscriptText);
            preview.setHint(sLocalStreamSupported
                    ? "Говорите… текст появится здесь"
                    : "Текст появится после «Паузы» или «Готово»");
            preview.setHintTextColor(p.subCol);
            preview.setTextColor(p.fgCol);
            preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            preview.setGravity(Gravity.START | Gravity.TOP);
            preview.setPadding(dp(ims, 10), dp(ims, 6), dp(ims, 10), dp(ims, 6));
            previewScroll.addView(preview, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(ims, dim.previewHeightDp));
            previewLp.bottomMargin = dp(ims, 6);
            center.addView(previewScroll, previewLp);
            sLivePreviewScroll = previewScroll;
        }

        sLiveStatusTv = null;
        if (cfg.showStatus) {
            TextView statusTv = new TextView(ims);
            statusTv.setTag(TAG_STATUS);
            String st = sStatusText;
            if (editPreview) {
                String dims = cfg.effectiveWidthPercent() + "%\u00d7" + cfg.heightScale + "%"
                        + (cfg.bottomOffsetDp > 0 ? " +" + cfg.bottomOffsetDp + "dp" : "");
                st = "Превью · " + dims + " · " + cfg.describeSummary();
            } else if (st == null || st.isEmpty()) {
                st = sPaused ? "На паузе" : (showModalPreviewBox ? "Слушаю…" : "Говорите…");
            }
            statusTv.setText(st);
            statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, editPreview ? 11 : (showModalPreviewBox ? 12 : 13));
            statusTv.setTextColor(editPreview ? p.accentFill : (showModalPreviewBox ? p.subCol : p.fgCol));
            statusTv.setGravity(Gravity.CENTER);
            statusTv.setSingleLine(true);
            statusTv.setEllipsize(TextUtils.TruncateAt.END);
            statusTv.setPadding(dp(ims, 8), 0, dp(ims, 8), 0);
            LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(ims, dim.statusHeightDp));
            stLp.bottomMargin = dp(ims, 6);
            center.addView(statusTv, stLp);
            sLiveStatusTv = statusTv;
        }

        if (VoicePanelConfig.INDICATOR_BUTTON.equals(cfg.indicatorStyle)) {
            FrameLayout pauseBtnBox = new FrameLayout(ims);
            pauseBtnBox.setTag(TAG_PAUSE_BOX);
            pauseBtnBox.setContentDescription(sPaused ? "Продолжить диктовку" : "Пауза диктовки");
            pauseBtnBox.setBackground(VoicePanelTheme.makeOvalRipple(
                    ims, sPaused ? p.accentFill : p.recCol, 0x44FFFFFF));
            pauseBtnBox.setClickable(!suppressCenterTapClick);
            pauseBtnBox.setFocusable(false);
            VoicePanelTheme.PausePlayIconView pauseIcon = new VoicePanelTheme.PausePlayIconView(ims, Color.WHITE);
            pauseIcon.setTag(TAG_PAUSE_ICON);
            pauseIcon.setPaused(sPaused);
            pauseBtnBox.addView(pauseIcon, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            if (!suppressCenterTapClick) {
                pauseBtnBox.setOnClickListener(v -> {
                    if (editPreview) return;
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.togglePauseFromOverlay();
                });
            }

            int pausePx = dp(ims, dim.pauseSizeDp);
            VoicePanelTheme.WaveformView waveformView = cfg.showWaveform
                    ? new VoicePanelTheme.WaveformView(ims, p.waveCol)
                    : null;
            if (waveformView != null) {
                waveformView.setTag(TAG_WAVEFORM);
            }
            sLiveWaveform = waveformView;

            if (VoicePanelConfig.PAUSE_POS_CENTER.equals(cfg.pausePosition)) {
                if (waveformView != null) {
                    LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                            dp(ims, dim.waveWidthDp + 24), dp(ims, Math.max(22, dim.waveHeightDp - 8)));
                    wlp.gravity = Gravity.CENTER_HORIZONTAL;
                    wlp.bottomMargin = dp(ims, 6);
                    center.addView(waveformView, wlp);
                }
                LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(pausePx, pausePx);
                plp.gravity = Gravity.CENTER_HORIZONTAL;
                center.addView(pauseBtnBox, plp);
            } else {
                LinearLayout waveRow = new LinearLayout(ims);
                waveRow.setOrientation(LinearLayout.HORIZONTAL);
                waveRow.setGravity(Gravity.CENTER_VERTICAL
                        | (waveformView != null ? Gravity.CENTER_HORIZONTAL
                        : (VoicePanelConfig.PAUSE_POS_LEFT.equals(cfg.pausePosition)
                        ? Gravity.START : Gravity.END)));

                if (VoicePanelConfig.PAUSE_POS_LEFT.equals(cfg.pausePosition)) {
                    LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(pausePx, pausePx);
                    if (waveformView != null) plp.rightMargin = dp(ims, narrow ? 10 : 14);
                    waveRow.addView(pauseBtnBox, plp);
                    if (waveformView != null) {
                        waveRow.addView(waveformView, new LinearLayout.LayoutParams(
                                dp(ims, dim.waveWidthDp), dp(ims, dim.waveHeightDp)));
                    }
                } else {
                    if (waveformView != null) {
                        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                                dp(ims, dim.waveWidthDp), dp(ims, dim.waveHeightDp));
                        wlp.rightMargin = dp(ims, narrow ? 10 : 14);
                        waveRow.addView(waveformView, wlp);
                    }
                    waveRow.addView(pauseBtnBox, new LinearLayout.LayoutParams(pausePx, pausePx));
                }
                center.addView(waveRow, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        } else {
            // Modern 60fps indicator: Live Capsule, shadcn Minimal Bar, or Aurora Wave
            VoicePanelIndicator.LiveIndicatorView indicator = new VoicePanelIndicator.LiveIndicatorView(
                    ims, cfg.indicatorStyle, p, cfg.showWaveform, sPaused && !editPreview, editPreview);
            indicator.setTag(TAG_INDICATOR);
            indicator.setContentDescription(sPaused ? "Продолжить диктовку" : "Пауза диктовки");
            indicator.setClickable(!suppressCenterTapClick);
            indicator.setFocusable(false);
            if (!suppressCenterTapClick) {
                indicator.setOnClickListener(v -> {
                    if (editPreview) return;
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.togglePauseFromOverlay();
                });
            }
            int indH = dp(ims, resolveIndicatorHeightDp(cfg, dim));
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, indH);
            center.addView(indicator, ilp);
            sLiveWaveform = indicator;
        }

        VoiceOverlayGestureController.GestureStageFrame liveGestureStage = null;
        if (centerGesturesActive) {
            liveGestureStage = new VoiceOverlayGestureController.GestureStageFrame(
                    ims, cfg, p, cardDm.density, gestureListener, gestureBusyCheck, sOverlayMountedAtMs);
            liveGestureStage.addView(center, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    targetMinHeightPx > 0
                            ? FrameLayout.LayoutParams.MATCH_PARENT
                            : FrameLayout.LayoutParams.WRAP_CONTENT));
            liveGestureStage.mountFeedbackPill();
            bodyCol.addView(liveGestureStage, centerLp);
        } else {
            bodyCol.addView(center, centerLp);
        }

        // 3. Dynamic Row 1 (tools bar)
        sLiveRow1 = null;
        if (cfg.showToolsRow && (!cfg.row1.isEmpty() || editPreview)) {
            LinearLayout row1View = buildActionRow(
                    ims, cfg, cfg.row1, 0, dim.row1HeightDp, Math.max(8, p.buttonCornerDp - 1), p,
                    editPreview, narrow, engineSwitcher, langSwitcher,
                    liveGestureStage, gestureBusyCheck, gestureListener);
            LinearLayout.LayoutParams r1Lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            r1Lp.bottomMargin = dp(ims, dim.rowGapDp);
            bodyCol.addView(row1View, r1Lp);
            sLiveRow1 = row1View;
        }

        // 4. Dynamic Row 2 (bottom bar)
        LinearLayout row2View = buildActionRow(
                ims, cfg, cfg.row2, 1, dim.row2HeightDp, p.buttonCornerDp, p,
                editPreview, narrow, engineSwitcher, langSwitcher,
                liveGestureStage, gestureBusyCheck, gestureListener);
        bodyCol.addView(row2View, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sLiveRow2 = row2View;

        bodyStack.addView(bodyCol, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                targetMinHeightPx > 0 ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout.LayoutParams switcherLp1 = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        switcherLp1.topMargin = dp(ims, 4);
        bodyStack.addView(engineSwitcher, switcherLp1);

        FrameLayout.LayoutParams switcherLp2 = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        switcherLp2.topMargin = dp(ims, 4);
        bodyStack.addView(langSwitcher, switcherLp2);

        if (!editPreview && sPendingOpenLangSwitcher) {
            sPendingOpenLangSwitcher = false;
            if (supportsInlineLangSwitcher(ims, provider)) {
                positionLangSwitcher(ims, langSwitcher, false);
                langSwitcher.setVisibility(View.VISIBLE);
            }
        }

        LinearLayout.LayoutParams bodyStackLp = targetMinHeightPx > 0
                ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        root.addView(bodyStack, bodyStackLp);

        cardShell.addView(root, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));

        // 4b. Custom gesture rectangle zone overlay (active live or in Editor -> Gestures tab)
        if (customRectLive || customRectPreview) {
            boolean rectEditBounds = customRectPreview && sEditorController != null
                    && sEditorController.isGestureEditBoundsMode();
            Runnable onRectEdited = customRectPreview ? () -> {
                cfg.clampGestureRect();
                cfg.markCustom();
            } : null;
            VoiceOverlayGestureController.CustomGestureRectOverlay rectOverlay =
                    new VoiceOverlayGestureController.CustomGestureRectOverlay(
                            ims,
                            cfg,
                            p,
                            cardDm.density,
                            rectEditBounds,
                            customRectLive ? gestureListener : null,
                            gestureBusyCheck,
                            onRectEdited,
                            sOverlayMountedAtMs);
            rectOverlay.setTopExclusionView(topBarView != null ? topBarView : topGrabber);
            cardShell.addView(rectOverlay, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        }

        // 5. Inner side-edge horizontal drag handle when in One-Hand mode
        if (cfg.isOneHand() && !landscapeSplit) {
            View edgeHandle = buildSideWidthGrabber(ims, cfg, p);
            FrameLayout.LayoutParams edgeLp = new FrameLayout.LayoutParams(dp(ims, 10), dp(ims, 56));
            edgeLp.gravity = Gravity.CENTER_VERTICAL
                    | (VoicePanelConfig.HAND_RIGHT.equals(cfg.handMode) ? Gravity.START : Gravity.END);
            cardShell.addView(edgeHandle, edgeLp);
        }

        return cardShell;
    }

    /** Sleek top pill grabber that resizes panel height live on vertical drag. */
    private static View buildTopHeightGrabber(
            InputMethodService ims,
            VoicePanelConfig cfg,
            VoicePanelTheme.Palette p) {
        FrameLayout zone = new FrameLayout(ims);
        zone.setContentDescription("Потяните для изменения высоты панели");
        zone.setClickable(true);
        zone.setFocusable(false);

        View pill = new View(ims);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(VoicePanelTheme.withAlpha(p.subCol, 0x77));
        pillBg.setCornerRadius(dp(ims, 3));
        pill.setBackground(pillBg);
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(dp(ims, 38), dp(ims, 4));
        pillLp.gravity = Gravity.CENTER;
        zone.addView(pill, pillLp);

        final float[] startRawY = new float[1];
        final int[] startScale = new int[1];
        final int[] latestScale = new int[1];
        final boolean[] moved = new boolean[1];
        final boolean[] committed = new boolean[1];
        final int stepPx = Math.max(2, dp(ims, 3));
        final int touchSlop = dp(ims, 5);

        zone.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    sDraggingHandle = true;
                    if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(true);
                    startRawY[0] = event.getRawY();
                    startScale[0] = cfg.heightScale;
                    latestScale[0] = cfg.heightScale;
                    moved[0] = false;
                    committed[0] = false;
                    pillBg.setColor(p.accentFill);
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    return true;

                case MotionEvent.ACTION_MOVE: {
                    if (committed[0]) return true;
                    float dy = startRawY[0] - event.getRawY(); // drag up = taller
                    if (!moved[0] && Math.abs(dy) < touchSlop) return true;
                    moved[0] = true;
                    int raw = startScale[0] + Math.round(dy / stepPx);
                    int next = Math.max(VoicePanelConfig.HEIGHT_SCALE_MIN,
                            Math.min(VoicePanelConfig.HEIGHT_SCALE_MAX, raw));
                    if (Math.abs(next - VoicePanelConfig.HEIGHT_SCALE_STANDARD) <= 2) {
                        next = VoicePanelConfig.HEIGHT_SCALE_STANDARD;
                    }
                    if (next != latestScale[0]) {
                        latestScale[0] = next;
                        VoicePanelConfig preview = cfg.copy();
                        preview.setHeightScale(next);
                        applyLiveDimensionPreview(ims, preview, "Высота: " + next + "%");
                    }
                    return true;
                }

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    sDraggingHandle = false;
                    pillBg.setColor(VoicePanelTheme.withAlpha(p.subCol, 0x77));
                    if (!committed[0] && moved[0] && latestScale[0] != startScale[0]) {
                        committed[0] = true;
                        moved[0] = false;
                        final int finalScale = latestScale[0];
                        mainHandler().post(() -> mutateActiveConfigAndRerender(ims, c -> {
                            c.setHeightScale(finalScale);
                            c.markCustom();
                        }));
                    } else {
                        committed[0] = true;
                        moved[0] = false;
                    }
                    return true;
                default:
                    return false;
            }
        });
        return zone;
    }

    /** Vertical inner-edge grabber in One-Hand mode: drag horizontally to resize width or expand to 100%. */
    private static View buildSideWidthGrabber(
            InputMethodService ims,
            VoicePanelConfig cfg,
            VoicePanelTheme.Palette p) {
        FrameLayout zone = new FrameLayout(ims);
        zone.setContentDescription("Потяните для изменения ширины панели");
        zone.setClickable(true);
        zone.setFocusable(false);

        View pill = new View(ims);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(VoicePanelTheme.withAlpha(p.subCol, 0x77));
        pillBg.setCornerRadius(dp(ims, 3));
        pill.setBackground(pillBg);
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(dp(ims, 3), dp(ims, 28));
        pillLp.gravity = Gravity.CENTER;
        zone.addView(pill, pillLp);

        final boolean dockedRight = VoicePanelConfig.HAND_RIGHT.equals(cfg.handMode);
        final float[] startRawX = new float[1];
        final int[] startPct = new int[1];
        final int[] latestPct = new int[1];
        final boolean[] moved = new boolean[1];
        final boolean[] committed = new boolean[1];
        final int touchSlop = dp(ims, 5);

        zone.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    sDraggingHandle = true;
                    if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(true);
                    startRawX[0] = event.getRawX();
                    startPct[0] = cfg.effectiveWidthPercent();
                    latestPct[0] = startPct[0];
                    moved[0] = false;
                    committed[0] = false;
                    pillBg.setColor(p.accentFill);
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    return true;

                case MotionEvent.ACTION_MOVE: {
                    if (committed[0]) return true;
                    float dx = dockedRight
                            ? (startRawX[0] - event.getRawX())
                            : (event.getRawX() - startRawX[0]);
                    if (!moved[0] && Math.abs(dx) < touchSlop) return true;
                    moved[0] = true;
                    int denom = Math.max(1, sLiveScreenW);
                    int next = Math.max(VoicePanelConfig.WIDTH_MIN,
                            Math.min(96, startPct[0] + Math.round((dx / (float) denom) * 100f)));
                    if (next != latestPct[0]) {
                        latestPct[0] = next;
                        VoicePanelConfig preview = cfg.copy();
                        if (next >= 92) {
                            preview.widthPercent = VoicePanelConfig.WIDTH_ONE_HAND_MAX;
                            applyLiveDimensionPreview(ims, preview, "Отпустите: на всю ширину");
                        } else {
                            preview.setWidthPercent(Math.min(next, VoicePanelConfig.WIDTH_ONE_HAND_MAX));
                            applyLiveDimensionPreview(ims, preview, "Ширина: " + preview.effectiveWidthPercent() + "%");
                        }
                    }
                    return true;
                }

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    sDraggingHandle = false;
                    pillBg.setColor(VoicePanelTheme.withAlpha(p.subCol, 0x77));
                    if (!committed[0] && moved[0] && latestPct[0] != startPct[0]) {
                        committed[0] = true;
                        moved[0] = false;
                        final int finalPct = latestPct[0];
                        if (finalPct >= 92) {
                            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                            mainHandler().post(() -> mutateActiveConfigAndRerender(ims, c -> c.setHandMode(VoicePanelConfig.HAND_FULL)));
                        } else {
                            mainHandler().post(() -> mutateActiveConfigAndRerender(ims, c -> {
                                c.setWidthPercent(Math.min(finalPct, VoicePanelConfig.WIDTH_ONE_HAND_MAX));
                                c.markCustom();
                            }));
                        }
                    } else {
                        committed[0] = true;
                        moved[0] = false;
                    }
                    return true;
                default:
                    return false;
            }
        });
        return zone;
    }

    private static LinearLayout buildActionRow(
            InputMethodService ims,
            VoicePanelConfig cfg,
            List<String> actions,
            int rowIndex,
            int heightDp,
            int cornerDp,
            VoicePanelTheme.Palette p,
            boolean editPreview,
            boolean narrow,
            HorizontalScrollView engineSwitcher,
            HorizontalScrollView langSwitcher,
            VoiceOverlayGestureController.GestureStageFrame liveGestureStage,
            VoiceOverlayGestureController.BusyCheck gestureBusyCheck,
            VoiceOverlayGestureController.Listener gestureListener) {
        LinearLayout row = new LinearLayout(ims);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        int count = actions.size();
        boolean showAddPlus = editPreview && count < VoicePanelConfig.MAX_ROW_ACTIONS;
        int totalSlots = count + (showAddPlus ? 1 : 0);
        boolean iconOnlyStyle = cfg != null && VoicePanelConfig.BUTTON_STYLE_ICONS.equals(cfg.buttonLabelStyle);
        int effHeightDp = iconOnlyStyle ? Math.max(34, heightDp - 6) : heightDp;
        boolean ultraTight = narrow && totalSlots >= 5;
        int gapDp = iconOnlyStyle ? 4 : (ultraTight ? 3 : ((narrow || totalSlots >= 5) ? 4 : 6));
        int baseSp = totalSlots >= 5 ? 10 : (rowIndex == 0 ? 11 : 12);
        int textSp = (narrow && totalSlots >= 4) ? Math.max(9, baseSp - 1) : baseSp;
        int effCornerDp = iconOnlyStyle
                ? Math.min(cornerDp, 14)
                : ((narrow && totalSlots >= 5)
                        ? Math.min(cornerDp, 11)
                        : (totalSlots >= 5 ? Math.min(cornerDp, 13) : cornerDp));

        for (int i = 0; i < count; i++) {
            final int idx = i;
            final String actionId = actions.get(i);
            VoicePanelConfig.ActionMeta meta = VoicePanelConfig.getActionMeta(actionId);

            boolean isSelected = editPreview
                    && sEditorController != null
                    && sEditorController.getSelectedRow() == rowIndex
                    && sEditorController.getSelectedIndex() == idx;

            boolean useIcon = shouldUseActionIcon(cfg, actionId, narrow, totalSlots);
            View btn = buildActionButton(
                    ims, cfg, actionId, meta, effCornerDp, textSp, p, isSelected, editPreview, narrow,
                    ultraTight, useIcon, rowIndex, idx, engineSwitcher, langSwitcher,
                    liveGestureStage, gestureBusyCheck, gestureListener);

            boolean useFixedCompact = !iconOnlyStyle && meta.compactIcon && totalSlots <= 4;
            int compactW = narrow ? (rowIndex == 0 ? 40 : 46) : (rowIndex == 0 ? 46 : 52);
            float weight;
            if (iconOnlyStyle) {
                weight = VoicePanelConfig.ACTION_DONE.equals(actionId) ? 1.35f : 1.0f;
            } else if (meta.compactIcon) {
                weight = 0.72f;
            } else if (useIcon) {
                weight = 0.85f;
            } else if (btn instanceof TextView) {
                CharSequence cs = ((TextView) btn).getText();
                weight = VoicePanelConfig.computeActionButtonWeight(
                        actionId, cs != null ? cs.toString() : meta.shortLabel, rowIndex == 0);
            } else {
                weight = 1f;
            }
            LinearLayout.LayoutParams lp = useFixedCompact
                    ? new LinearLayout.LayoutParams(dp(ims, compactW), dp(ims, effHeightDp))
                    : new LinearLayout.LayoutParams(0, dp(ims, effHeightDp), weight);
            if (i < count - 1 || showAddPlus) {
                lp.rightMargin = dp(ims, gapDp);
            }
            row.addView(btn, lp);
        }

        if (showAddPlus) {
            FrameLayout plusBtn = new FrameLayout(ims);
            plusBtn.setContentDescription("Добавить кнопку в ряд " + (rowIndex + 1));
            plusBtn.setClickable(true);
            plusBtn.setFocusable(false);
            plusBtn.setBackground(VoicePanelTheme.makeRipplePill(
                    ims, p.accentSoft, p.accentFill, 1, effCornerDp, p.rippleCol));
            plusBtn.addView(new VoicePanelTheme.PlusIconView(ims, p.accentFill),
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            plusBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (sEditorController != null) {
                    sEditorController.onPreviewAddClicked(rowIndex);
                }
            });
            LinearLayout.LayoutParams plusLp = count == 0
                    ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ims, effHeightDp))
                    : new LinearLayout.LayoutParams(dp(ims, (narrow && count >= 4) ? 28 : 34), dp(ims, effHeightDp));
            row.addView(plusBtn, plusLp);
        }

        return row;
    }

    private static View createActionIconView(Context ctx, String actionId, int fg) {
        if (VoicePanelConfig.ACTION_NEWLINE.equals(actionId)) return new VoicePanelTheme.EnterIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_BACKSPACE_WORD.equals(actionId)) return new VoicePanelTheme.BackspaceIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_COPY.equals(actionId)) return new VoicePanelTheme.CopyIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_PASTE.equals(actionId)) return new VoicePanelTheme.PasteIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_CLEAR.equals(actionId)) return new VoicePanelTheme.EraserIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_CLEAR_ALL.equals(actionId)) return new VoicePanelTheme.ClearIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_SELECT.equals(actionId)) return new VoicePanelTheme.SelectAllIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_SEND.equals(actionId)) return new VoicePanelTheme.SendIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_SETTINGS.equals(actionId)) return new VoicePanelTheme.SettingsGearIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_CANCEL.equals(actionId)) return new VoicePanelTheme.CloseIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_DONE.equals(actionId)) return new VoicePanelTheme.CheckIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_LANGUAGE.equals(actionId)) return new VoicePanelTheme.GlobeIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_ENGINE.equals(actionId)) return new VoicePanelTheme.EngineIconView(ctx, fg);
        if (VoicePanelConfig.ACTION_ONE_HAND.equals(actionId)) return new VoicePanelTheme.FlipHandIconView(ctx, fg, true);
        if (VoicePanelConfig.ACTION_INSERT_TARGET.equals(actionId)) return VoiceSettingsIcons.createIcon(ctx, VoiceSettingsIcons.ICON_TARGET, fg);
        if (VoicePanelConfig.ACTION_TTS_SPEAK.equals(actionId)) return VoiceSettingsIcons.createIcon(ctx, VoiceSettingsIcons.ICON_VOLUME, fg);
        return null;
    }

    private static boolean shouldUseActionIcon(
            VoicePanelConfig cfg, String actionId, boolean narrow, int totalSlots) {
        if (VoicePanelConfig.ACTION_NEWLINE.equals(actionId)
                || VoicePanelConfig.ACTION_BACKSPACE_WORD.equals(actionId)) {
            return true;
        }
        String style = cfg != null ? cfg.buttonLabelStyle : VoicePanelConfig.BUTTON_STYLE_AUTO;
        if (VoicePanelConfig.BUTTON_STYLE_ICONS.equals(style)) {
            return VoicePanelConfig.ACTION_COPY.equals(actionId)
                    || VoicePanelConfig.ACTION_PASTE.equals(actionId)
                    || VoicePanelConfig.ACTION_CLEAR.equals(actionId)
                    || VoicePanelConfig.ACTION_CLEAR_ALL.equals(actionId)
                    || VoicePanelConfig.ACTION_SELECT.equals(actionId)
                    || VoicePanelConfig.ACTION_SEND.equals(actionId)
                    || VoicePanelConfig.ACTION_SETTINGS.equals(actionId)
                    || VoicePanelConfig.ACTION_CANCEL.equals(actionId)
                    || VoicePanelConfig.ACTION_DONE.equals(actionId)
                    || VoicePanelConfig.ACTION_LANGUAGE.equals(actionId)
                    || VoicePanelConfig.ACTION_ENGINE.equals(actionId)
                    || VoicePanelConfig.ACTION_ONE_HAND.equals(actionId)
                    || VoicePanelConfig.ACTION_INSERT_TARGET.equals(actionId)
                    || VoicePanelConfig.ACTION_TTS_SPEAK.equals(actionId);
        }
        if (VoicePanelConfig.BUTTON_STYLE_AUTO.equals(style) && narrow && totalSlots >= 3) {
            return VoicePanelConfig.ACTION_COPY.equals(actionId)
                    || VoicePanelConfig.ACTION_PASTE.equals(actionId)
                    || VoicePanelConfig.ACTION_CLEAR.equals(actionId)
                    || VoicePanelConfig.ACTION_CLEAR_ALL.equals(actionId)
                    || VoicePanelConfig.ACTION_SELECT.equals(actionId)
                    || VoicePanelConfig.ACTION_SEND.equals(actionId)
                    || VoicePanelConfig.ACTION_SETTINGS.equals(actionId)
                    || VoicePanelConfig.ACTION_CANCEL.equals(actionId)
                    || VoicePanelConfig.ACTION_ONE_HAND.equals(actionId)
                    || VoicePanelConfig.ACTION_TTS_SPEAK.equals(actionId);
        }
        return false;
    }

    private static View buildActionButton(
            InputMethodService ims,
            VoicePanelConfig cfg,
            String actionId,
            VoicePanelConfig.ActionMeta meta,
            int cornerDp,
            int textSp,
            VoicePanelTheme.Palette p,
            boolean isSelected,
            boolean editPreview,
            boolean narrow,
            boolean ultraTight,
            boolean useIcon,
            int rowIndex,
            int idx,
            HorizontalScrollView engineSwitcher,
            HorizontalScrollView langSwitcher,
            VoiceOverlayGestureController.GestureStageFrame liveGestureStage,
            VoiceOverlayGestureController.BusyCheck gestureBusyCheck,
            VoiceOverlayGestureController.Listener gestureListener) {
        boolean primary = meta.primaryAccent;
        int fill = primary ? p.accentFill : p.cardCol;
        int stroke = isSelected ? p.accentFill : (primary ? p.accentFill : p.buttonStrokeCol);
        int strokeDp = isSelected ? 2 : 1;
        int fg = primary ? Color.WHITE : p.fgCol;

        View view;
        View iconView = useIcon ? createActionIconView(ims, actionId, fg) : null;
        if (iconView != null) {
            FrameLayout box = new FrameLayout(ims);
            box.setContentDescription(meta.label);
            box.setBackground(VoicePanelTheme.makeRipplePill(ims, fill, stroke, strokeDp, cornerDp, p.rippleCol));
            int pad = meta.compactIcon ? 0 : dp(ims, 6);
            box.setPadding(pad, pad, pad, pad);
            box.addView(iconView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            view = box;
        } else {
            FitTextView tv = new FitTextView(ims);
            String label = resolveDynamicButtonLabel(ims, cfg, actionId, meta);
            tv.setText(label);
            tv.setContentDescription(meta.label);
            int resolvedSp = VoicePanelConfig.ACTION_PUNCTUATION.equals(actionId)
                    ? Math.max(textSp + 4, 16)
                    : textSp;
            tv.setTextColor(fg);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setGravity(Gravity.CENTER);
            tv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            int padH = dp(ims, ultraTight ? 4 : (narrow ? 5 : 6));
            tv.setPadding(padH, 0, padH, 0);
            applyActionButtonAutoSize(tv, resolvedSp, ultraTight ? 6 : 7);
            tv.setBackground(VoicePanelTheme.makeRipplePill(ims, fill, stroke, strokeDp, cornerDp, p.rippleCol));
            if (VoicePanelConfig.ACTION_COPY.equals(actionId)) {
                tv.setTag(TAG_COPY_BTN);
            } else if (VoicePanelConfig.ACTION_LANGUAGE.equals(actionId)) {
                tv.setTag(TAG_LANG_BTN);
            }
            view = tv;
        }

        view.setClickable(true);
        view.setFocusable(false);

        if (editPreview) {
            view.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (sEditorController != null) {
                    sEditorController.onPreviewButtonClicked(rowIndex, idx);
                }
            });
            return view;
        }

        view.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            executeAction(ims, actionId, false, engineSwitcher, langSwitcher);
        });

        if (VoicePanelConfig.ACTION_SELECT.equals(actionId)
                || VoicePanelConfig.ACTION_CLEAR.equals(actionId)
                || VoicePanelConfig.ACTION_PUNCTUATION.equals(actionId)) {
            view.setOnLongClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                executeAction(ims, actionId, true, engineSwitcher, langSwitcher);
                return true;
            });
        }
        if (VoicePanelConfig.ACTION_DONE.equals(actionId) && liveGestureStage != null) {
            VoiceOverlayGestureController.attachDoneButtonSwipeLeft(
                    view,
                    cfg,
                    ims.getResources().getDisplayMetrics().density,
                    liveGestureStage,
                    gestureBusyCheck,
                    gestureListener);
        }
        return view;
    }

    private static int resolveIndicatorHeightDp(VoicePanelConfig cfg, VoicePanelTheme.Dimensions dim) {
        int base;
        if (VoicePanelConfig.PAUSE_SIZE_S.equals(cfg.pauseSize)) {
            base = 34;
        } else if (VoicePanelConfig.PAUSE_SIZE_L.equals(cfg.pauseSize)) {
            base = 50;
        } else {
            base = VoicePanelConfig.INDICATOR_CAPSULE.equals(cfg.indicatorStyle) ? 42 : 38;
        }
        float hScale = Math.max(VoicePanelConfig.HEIGHT_SCALE_MIN,
                Math.min(VoicePanelConfig.HEIGHT_SCALE_MAX, cfg.heightScale)) / 100f;
        return Math.max(28, Math.min(58, Math.round(base * (0.88f + 0.12f * hScale))));
    }

    private static void applyActionButtonAutoSize(TextView tv, int maxSp, int floorSp) {
        DisplayMetrics dm = tv.getResources().getDisplayMetrics();
        float cfgFontScale = tv.getResources().getConfiguration().fontScale;
        float cappedScale = Math.max(0.95f, Math.min(1.12f, cfgFontScale > 0f ? cfgFontScale : 1.0f));
        int maxPx = Math.max(1, Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, Math.max(floorSp, maxSp) * cappedScale, dm)));
        int minPx = Math.max(1, Math.min(maxPx, Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, Math.min(maxSp, floorSp), dm))));
        applyActionButtonAutoSizePx(tv, maxPx, minPx);
    }

    interface WidthMeasurer {
        float measure(float textSizePx);
    }

    /**
     * Binary-searches the largest text size in [minPx, maxPx] whose measured single-line width fits
     * within {@code availWidthPx}. Works identically on stock Roboto and wide custom serif/display
     * system fonts where Android's built-in autoSizeText fails under setSingleLine/WRAP_CONTENT.
     */
    static float computeFitTextSizePx(float availWidthPx, float minPx, float maxPx, WidthMeasurer measurer) {
        float lo = Math.max(1f, minPx);
        float hi = Math.max(lo, maxPx);
        if (availWidthPx <= 0f || measurer == null) return hi;
        if (measurer.measure(hi) <= availWidthPx) return hi;
        if (measurer.measure(lo) >= availWidthPx) return lo;
        for (int i = 0; i < 10; i++) {
            float mid = (lo + hi) * 0.5f;
            if (measurer.measure(mid) <= availWidthPx) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    /**
     * Single-line button label that always fits its measured width (including on wide custom serif
     * or display system fonts) without premature "..." ellipsis.
     */
    static final class FitTextView extends TextView {
        private float minSizePx;
        private float maxSizePx;

        FitTextView(Context ctx) {
            super(ctx);
            setIncludeFontPadding(false);
            setMaxLines(1);
            setHorizontallyScrolling(false);
            setEllipsize(TextUtils.TruncateAt.END);
        }

        void setFitRangePx(float minPx, float maxPx) {
            minSizePx = Math.max(1f, minPx);
            maxSizePx = Math.max(minSizePx, maxPx);
            if (getWidth() > 0) {
                refit(getText(), getWidth());
            } else {
                super.setTextSize(TypedValue.COMPLEX_UNIT_PX, maxSizePx);
            }
        }

        private void refit(CharSequence cs, int viewWidth) {
            if (viewWidth <= 0 || maxSizePx <= 0f) return;
            float avail = viewWidth - getTotalPaddingLeft() - getTotalPaddingRight() - 1f;
            if (avail <= 0f) return;
            final String text = cs != null ? cs.toString() : "";
            if (text.isEmpty()) return;
            final android.text.TextPaint tp = new android.text.TextPaint(getPaint());
            float best = computeFitTextSizePx(avail, minSizePx, maxSizePx, sizePx -> {
                tp.setTextSize(sizePx);
                return tp.measureText(text);
            });
            if (Math.abs(getTextSize() - best) > 0.25f) {
                super.setTextSize(TypedValue.COMPLEX_UNIT_PX, best);
            }
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int mode = MeasureSpec.getMode(widthMeasureSpec);
            int size = MeasureSpec.getSize(widthMeasureSpec);
            if (mode != MeasureSpec.UNSPECIFIED && size > 0 && maxSizePx > 0f) {
                refit(getText(), size);
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w != oldw && w > 0) refit(getText(), w);
        }

        @Override
        protected void onTextChanged(CharSequence text, int start, int lengthBefore, int lengthAfter) {
            super.onTextChanged(text, start, lengthBefore, lengthAfter);
            if (getWidth() > 0) refit(text, getWidth());
        }
    }

    private static void applyActionButtonAutoSizePx(TextView tv, int maxPx, int minPx) {
        int clampedMax = Math.max(1, maxPx);
        int clampedMin = Math.max(1, Math.min(clampedMax, minPx));
        if (tv instanceof FitTextView) {
            ((FitTextView) tv).setFitRangePx(clampedMin, clampedMax);
            return;
        }
        tv.setSingleLine(false);
        tv.setMaxLines(1);
        tv.setHorizontallyScrolling(false);
        tv.setIncludeFontPadding(false);
        if (Build.VERSION.SDK_INT >= 26 && clampedMax > clampedMin) {
            tv.setAutoSizeTextTypeUniformWithConfiguration(
                    clampedMin, clampedMax, 1, TypedValue.COMPLEX_UNIT_PX);
        } else {
            if (Build.VERSION.SDK_INT >= 26) {
                tv.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE);
            }
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, clampedMax);
        }
    }

    private static String resolveDynamicButtonLabel(
            Context ctx,
            VoicePanelConfig cfg,
            String actionId,
            VoicePanelConfig.ActionMeta meta) {
        if (VoicePanelConfig.ACTION_LANGUAGE.equals(actionId)) {
            return formatLanguageButtonLabel(ctx);
        }
        if (VoicePanelConfig.ACTION_INSERT_TARGET.equals(actionId)) {
            return VoicePanelConfig.formatInsertTargetLabel(sDirectEditorInsert);
        }
        if (VoicePanelConfig.ACTION_ONE_HAND.equals(actionId)) {
            if (VoicePanelConfig.HAND_RIGHT.equals(cfg.handMode)) return "1 рука \u2192";
            if (VoicePanelConfig.HAND_LEFT.equals(cfg.handMode)) return "\u2190 1 рука";
            return "1 рука";
        }
        return meta.shortLabel;
    }

    private static String formatLanguageButtonLabel(Context ctx) {
        if (VoiceSettings.PROVIDER_TINYASR.equals(VoiceSettings.getProvider(ctx))) {
            return VoiceSettings.formatTinyAsrLangShort(VoiceSettings.getTinyAsrLanguage(ctx));
        }
        String code = VoiceRuntime.getCurrentLanguageCodeForOverlay(ctx);
        return code.isEmpty() ? "Язык" : ("Язык: " + code);
    }

    private static void executeAction(
            InputMethodService ims,
            String actionId,
            boolean longPress,
            HorizontalScrollView engineSwitcher,
            HorizontalScrollView langSwitcher) {
        switch (actionId) {
            case VoicePanelConfig.ACTION_SELECT:
                VoiceRuntime.selectDictatedFromOverlay(longPress);
                break;
            case VoicePanelConfig.ACTION_COPY:
                VoiceRuntime.copyFromOverlay();
                break;
            case VoicePanelConfig.ACTION_PASTE:
                VoiceRuntime.pasteFromOverlay();
                break;
            case VoicePanelConfig.ACTION_CLEAR:
                VoiceRuntime.clearDictatedFromOverlay(longPress);
                break;
            case VoicePanelConfig.ACTION_CLEAR_ALL:
                VoiceRuntime.clearDictatedFromOverlay(true);
                break;
            case VoicePanelConfig.ACTION_LANGUAGE: {
                String[][] choices = VoiceRuntime.getLanguageChoicesForOverlay(ims);
                if (choices.length == 0) {
                    setStatus(ims, "Язык доступен для Multi v2 и TinyASR");
                } else {
                    boolean engineWasOpen = engineSwitcher != null && engineSwitcher.getVisibility() == View.VISIBLE;
                    setSwitcherVisible(engineSwitcher, false);
                    boolean opening = engineWasOpen || langSwitcher.getVisibility() != View.VISIBLE;
                    positionLangSwitcher(ims, langSwitcher, false);
                    setSwitcherVisible(langSwitcher, opening);
                }
                break;
            }
            case VoicePanelConfig.ACTION_ENGINE: {
                boolean opening = engineSwitcher.getVisibility() != View.VISIBLE;
                setSwitcherVisible(engineSwitcher, opening);
                boolean showLang = opening && supportsInlineLangSwitcher(ims, VoiceSettings.getProvider(ims));
                positionLangSwitcher(ims, langSwitcher, showLang);
                setSwitcherVisible(langSwitcher, showLang);
                break;
            }
            case VoicePanelConfig.ACTION_INSERT_TARGET:
                VoiceRuntime.toggleInsertTargetFromOverlay();
                break;
            case VoicePanelConfig.ACTION_ONE_HAND:
                mutateActiveConfigAndRerender(ims, c -> {
                    if (c.isOneHand()) {
                        c.setHandMode(VoicePanelConfig.HAND_FULL);
                    } else {
                        c.setHandMode(VoicePanelConfig.HAND_RIGHT);
                    }
                });
                break;
            case VoicePanelConfig.ACTION_NEWLINE:
                VoiceRuntime.insertNewlineFromOverlay();
                break;
            case VoicePanelConfig.ACTION_SEND:
                VoiceRuntime.sendEditorActionFromOverlay();
                break;
            case VoicePanelConfig.ACTION_PUNCTUATION:
                VoiceRuntime.insertPunctuationFromOverlay(longPress ? "," : ".");
                break;
            case VoicePanelConfig.ACTION_BACKSPACE_WORD:
                VoiceRuntime.deleteLastWordFromOverlay();
                break;
            case VoicePanelConfig.ACTION_CANCEL:
                VoiceRuntime.cancelDictationFromOverlay();
                break;
            case VoicePanelConfig.ACTION_DONE:
                VoiceRuntime.stopDictationFromOverlay();
                break;
            case VoicePanelConfig.ACTION_SETTINGS:
                VoiceRuntime.openSettingsFromOverlay();
                break;
            case VoicePanelConfig.ACTION_TTS_SPEAK:
                TtsBridge.speakOrStopFromOverlay(ims, sDirectEditorInsert, sTranscriptText);
                break;
            default:
                break;
        }
    }

    private static void dispatchGestureAction(
            InputMethodService ims,
            String gestureActionId,
            HorizontalScrollView engineSwitcher,
            HorizontalScrollView langSwitcher) {
        if (gestureActionId == null || VoicePanelConfig.GEST_NONE.equals(gestureActionId)) {
            return;
        }
        switch (gestureActionId) {
            case VoicePanelConfig.GEST_PAUSE:
                VoiceRuntime.togglePauseFromOverlay();
                break;
            case VoicePanelConfig.GEST_UNDO:
                VoiceRuntime.undoLastClearFromOverlay();
                break;
            case VoicePanelConfig.GEST_SWITCH_ENGINE:
                executeAction(ims, VoicePanelConfig.ACTION_ENGINE, false, engineSwitcher, langSwitcher);
                break;
            default:
                executeAction(ims, gestureActionId, false, engineSwitcher, langSwitcher);
                break;
        }
    }

    private static void setSwitcherVisible(HorizontalScrollView switcher, boolean show) {
        if (switcher == null) return;
        switcher.animate().cancel();
        if (show) {
            if (switcher.getVisibility() == View.VISIBLE && switcher.getAlpha() >= 0.99f) return;
            switcher.setAlpha(0f);
            switcher.setTranslationY(-dp(switcher.getContext(), 6));
            switcher.setVisibility(View.VISIBLE);
            switcher.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(140L)
                    .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f))
                    .start();
        } else {
            if (switcher.getVisibility() != View.VISIBLE) return;
            switcher.animate()
                    .alpha(0f)
                    .translationY(-dp(switcher.getContext(), 4))
                    .setDuration(110L)
                    .withEndAction(() -> {
                        switcher.setVisibility(View.GONE);
                        switcher.setAlpha(1f);
                        switcher.setTranslationY(0f);
                    })
                    .start();
        }
    }

    static boolean supportsInlineLangProvider(String provider, boolean isMultilingualVariant) {
        return VoiceSettings.PROVIDER_TINYASR.equals(provider)
                || (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider) && isMultilingualVariant);
    }

    private static boolean supportsInlineLangSwitcher(Context ctx, String provider) {
        if (ctx == null) return false;
        boolean isMulti = VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(ctx));
        return supportsInlineLangProvider(provider, isMulti)
                && VoiceRuntime.getLanguageChoicesForOverlay(ctx).length > 0;
    }

    private static void positionLangSwitcher(
            Context ctx, HorizontalScrollView langSwitcher, boolean belowEngineSwitcher) {
        if (langSwitcher == null) return;
        ViewGroup.LayoutParams lp = langSwitcher.getLayoutParams();
        if (lp instanceof FrameLayout.LayoutParams) {
            int wantTop = dp(ctx, belowEngineSwitcher ? 50 : 4);
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
            if (flp.topMargin != wantTop) {
                flp.topMargin = wantTop;
                langSwitcher.setLayoutParams(flp);
            }
        }
    }

    private static HorizontalScrollView buildEngineSwitcher(
            InputMethodService ims,
            String provider,
            VoicePanelTheme.Palette p,
            HorizontalScrollView langSwitcher) {
        HorizontalScrollView scroll = new HorizontalScrollView(ims);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setVisibility(View.GONE);
        scroll.setClickable(true);
        scroll.setElevation(dp(ims, 8));
        GradientDrawable drawerBg = new GradientDrawable();
        drawerBg.setColor(p.bgCol);
        drawerBg.setCornerRadius(dp(ims, 14));
        drawerBg.setStroke(dp(ims, 1), p.strokeCol);
        scroll.setBackground(drawerBg);
        LinearLayout row = new LinearLayout(ims);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ims, 8), dp(ims, 6), dp(ims, 8), dp(ims, 6));

        List<String[]> quickProviders = new ArrayList<>();
        if (VoiceFeatures.hasGigaAmEngine(ims)) {
            boolean isMulti = VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(ims));
            quickProviders.add(new String[]{VoiceSettings.PROVIDER_GIGAAM_DEV, isMulti ? "GigaAM v2" : "GigaAM"});
        }
        if (VoiceFeatures.hasTinyAsrEngine(ims)) {
            quickProviders.add(new String[]{VoiceSettings.PROVIDER_TINYASR, "TinyASR"});
        }
        quickProviders.add(new String[]{VoiceSettings.PROVIDER_ELEVENLABS, "ElevenLabs"});
        quickProviders.add(new String[]{VoiceSettings.PROVIDER_DEEPGRAM, "Deepgram"});
        quickProviders.add(new String[]{VoiceSettings.PROVIDER_GROQ, "Groq"});

        for (String[] item : quickProviders) {
            final String pid = item[0];
            boolean active = pid.equals(provider);
            TextView chip = new TextView(ims);
            chip.setText(item[1]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setTextColor(active ? Color.WHITE : p.fgCol);
            chip.setPadding(dp(ims, 10), dp(ims, 5), dp(ims, 10), dp(ims, 5));
            chip.setClickable(true);
            chip.setFocusable(false);
            chip.setBackground(VoicePanelTheme.makeRipplePill(
                    ims, active ? p.accentFill : p.cardCol, active ? p.accentFill : p.strokeCol, 1, 12, p.rippleCol));
            chip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                boolean isMulti = VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(ims));
                boolean hasLangStrip = supportsInlineLangProvider(pid, isMulti);
                if (active) {
                    if (hasLangStrip && langSwitcher != null
                            && VoiceRuntime.getLanguageChoicesForOverlay(ims).length > 0) {
                        boolean langAlreadyOpen = langSwitcher.getVisibility() == View.VISIBLE;
                        if (langAlreadyOpen) {
                            setSwitcherVisible(scroll, false);
                            setSwitcherVisible(langSwitcher, false);
                        } else {
                            positionLangSwitcher(ims, langSwitcher, true);
                            setSwitcherVisible(langSwitcher, true);
                        }
                    } else {
                        setSwitcherVisible(scroll, false);
                        setSwitcherVisible(langSwitcher, false);
                    }
                    return;
                }
                sPendingOpenLangSwitcher = hasLangStrip;
                scroll.setVisibility(View.GONE);
                if (langSwitcher != null) langSwitcher.setVisibility(View.GONE);
                VoiceRuntime.switchProviderFromOverlay(pid);
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = dp(ims, 6);
            row.addView(chip, clp);
        }

        TextView gearChip = new TextView(ims);
        gearChip.setText("Настройки");
        gearChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        gearChip.setTextColor(p.subCol);
        gearChip.setPadding(dp(ims, 9), dp(ims, 5), dp(ims, 9), dp(ims, 5));
        gearChip.setClickable(true);
        gearChip.setFocusable(false);
        gearChip.setBackground(VoicePanelTheme.makeRipplePill(ims, p.cardCol, p.strokeCol, 1, 12, p.rippleCol));
        gearChip.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            VoiceRuntime.openSettingsFromOverlay();
        });
        row.addView(gearChip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.addView(row, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private static HorizontalScrollView buildLanguageSwitcher(
            InputMethodService ims, VoicePanelTheme.Palette p) {
        HorizontalScrollView scroll = new HorizontalScrollView(ims);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setVisibility(View.GONE);
        scroll.setClickable(true);
        scroll.setElevation(dp(ims, 8));
        GradientDrawable drawerBg = new GradientDrawable();
        drawerBg.setColor(p.bgCol);
        drawerBg.setCornerRadius(dp(ims, 14));
        drawerBg.setStroke(dp(ims, 1), p.strokeCol);
        scroll.setBackground(drawerBg);
        LinearLayout row = new LinearLayout(ims);
        row.setTag(TAG_LANG_SWITCHER_ROW);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ims, 8), dp(ims, 6), dp(ims, 8), dp(ims, 6));

        String[][] choices = VoiceRuntime.getLanguageChoicesForOverlay(ims);
        String current = VoiceRuntime.getCurrentLanguageCodeForOverlay(ims);
        if (choices.length > 0) {
            TextView prefix = new TextView(ims);
            prefix.setText("Язык:");
            prefix.setTextColor(p.subCol);
            prefix.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            prefix.setTypeface(Typeface.DEFAULT_BOLD);
            prefix.setIncludeFontPadding(false);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            plp.rightMargin = dp(ims, 6);
            row.addView(prefix, plp);
        }
        for (int i = 0; i < choices.length; i++) {
            final String code = choices[i][0];
            String shortLabel = choices[i][1];
            boolean active = code.equalsIgnoreCase(current)
                    || (VoiceSettings.GIGAAM_MULTI_LANG_AUTO.equals(code) && "авто".equals(current));
            TextView chip = new TextView(ims);
            chip.setTag(code);
            chip.setText(shortLabel);
            chip.setContentDescription(choices[i][2]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setTextColor(active ? Color.WHITE : p.fgCol);
            chip.setPadding(dp(ims, 10), dp(ims, 5), dp(ims, 10), dp(ims, 5));
            chip.setClickable(true);
            chip.setFocusable(false);
            chip.setBackground(VoicePanelTheme.makeRipplePill(
                    ims, active ? p.accentFill : p.cardCol, active ? p.accentFill : p.strokeCol, 1, 12, p.rippleCol));
            chip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                scroll.setVisibility(View.GONE);
                VoiceRuntime.setLanguageFromOverlay(code);
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = dp(ims, 6);
            row.addView(chip, clp);
        }
        scroll.addView(row, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private static String formatHeaderLangPillLabel(Context ctx) {
        String provider = VoiceSettings.getProvider(ctx);
        if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            String lang = VoiceSettings.getTinyAsrLanguage(ctx);
            if (VoiceSettings.TINYASR_LANG_AUTO_VOICE.equalsIgnoreCase(lang)) {
                String detected = VoiceRuntime.getDetectedTinyAsrLang();
                if (detected != null && !detected.isEmpty()) {
                    return "Авто·" + detected.toUpperCase(java.util.Locale.US);
                }
                return "Авто";
            }
            if (VoiceSettings.TINYASR_LANG_AUTO_LAYOUT.equalsIgnoreCase(lang)) {
                return "Раскл.";
            }
            int dash = lang.indexOf('-');
            String base = dash > 0 ? lang.substring(0, dash) : lang;
            return base.toUpperCase(java.util.Locale.US);
        }
        String multi = VoiceModelManager.resolveMultilingualEffectiveLanguage(ctx);
        return (multi == null || multi.isEmpty()) ? "Авто" : multi.toUpperCase(java.util.Locale.US);
    }

    private static String formatProviderShort(Context ctx, String provider) {
        if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            return "TinyASR";
        } else if (VoiceSettings.PROVIDER_ELEVENLABS.equals(provider)) {
            return "ElevenLabs";
        } else if (VoiceSettings.PROVIDER_DEEPGRAM.equals(provider)) {
            return "Deepgram";
        } else if (VoiceSettings.PROVIDER_GROQ.equals(provider)) {
            return "Groq";
        }
        if (VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(ctx))) {
            return "GigaAM v2";
        }
        return "GigaAM";
    }

    private static void showCompactPushToTalk(InputMethodService ims, FrameLayout host, boolean showStreamPreview) {
        boolean dark = VoicePanelTheme.isDark(ims);
        int textPrimary = dark ? 0xFFF2F4F7 : 0xFF14161A;
        int textSecondary = dark ? 0xFF9EA4B0 : 0xFF667085;
        int cardColor = dark ? 0xFF1F2229 : 0xFFFFFFFF;
        int strokeColor = dark ? 0x995A9BFF : 0x805A9BFF;
        int previewBgColor = dark ? 0xFF282C35 : 0xFFF3F5F8;
        int accent = 0xFF5A9BFF;

        FrameLayout container = new FrameLayout(ims);
        container.setTag(TAG_MODAL);
        container.setClickable(false);
        container.setFocusable(false);

        LinearLayout card = new LinearLayout(ims);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setMinimumHeight(dp(ims, 44));
        card.setPadding(dp(ims, 14), dp(ims, 11), dp(ims, 14), dp(ims, 11));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(cardColor);
        cardBg.setCornerRadius(dp(ims, 18));
        cardBg.setStroke(Math.max(1, dp(ims, 1)), strokeColor);
        card.setBackground(cardBg);
        card.setClipToOutline(true);
        card.setElevation(dp(ims, 6));

        LinearLayout row = new LinearLayout(ims);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(ims);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(accent);
        dot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(ims, 9), dp(ims, 9));
        dotLp.rightMargin = dp(ims, 8);
        row.addView(dot, dotLp);

        TextView status = new TextView(ims);
        status.setTag(TAG_STATUS);
        status.setText("Слушаю… 0 с");
        status.setTextColor(textPrimary);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        status.setTypeface(Typeface.DEFAULT_BOLD);
        status.setSingleLine(true);
        row.addView(status, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        ProgressBar level = new ProgressBar(
                ims, null, android.R.attr.progressBarStyleHorizontal);
        level.setTag(TAG_LEVEL);
        level.setMax(100);
        level.setProgress(0);
        level.setProgressTintList(ColorStateList.valueOf(accent));
        level.setProgressBackgroundTintList(ColorStateList.valueOf(
                dark ? 0xFF2D313B : 0xFFE3E6EC));
        LinearLayout.LayoutParams levelLp = new LinearLayout.LayoutParams(0, dp(ims, 6), 1f);
        levelLp.leftMargin = dp(ims, 12);
        levelLp.rightMargin = dp(ims, 10);
        row.addView(level, levelLp);

        TextView hint = new TextView(ims);
        hint.setTag(TAG_PTT_HINT);
        hint.setText("Отпустите пробел");
        hint.setTextColor(textSecondary);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hint.setSingleLine(true);
        row.addView(hint, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        card.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        if (showStreamPreview) {
            ScrollView previewScroll = new ScrollView(ims);
            previewScroll.setTag(TAG_PREVIEW_SCROLL);
            previewScroll.setFillViewport(false);
            previewScroll.setVerticalScrollBarEnabled(false);
            GradientDrawable previewBg = new GradientDrawable();
            previewBg.setColor(previewBgColor);
            previewBg.setCornerRadius(dp(ims, 10));
            previewScroll.setBackground(previewBg);
            previewScroll.setVisibility(View.GONE);

            TextView preview = new TextView(ims);
            preview.setTag(TAG_PREVIEW);
            preview.setText("");
            preview.setTextColor(textPrimary);
            preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            preview.setSingleLine(true);
            preview.setEllipsize(TextUtils.TruncateAt.START);
            preview.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            preview.setPadding(dp(ims, 10), 0, dp(ims, 10), 0);
            previewScroll.addView(preview, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

            LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(ims, 28));
            previewLp.topMargin = dp(ims, 6);
            card.addView(previewScroll, previewLp);
        }

        int keyboardTopInHost = findKeyboardTopInHost(ims, host);
        int maxTop = Math.max(dp(ims, 4), host.getHeight() - dp(ims, 88));
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        cardLp.leftMargin = dp(ims, 6);
        cardLp.rightMargin = dp(ims, 6);
        cardLp.topMargin = Math.max(dp(ims, 2), Math.min(keyboardTopInHost + dp(ims, 2), maxTop));
        container.addView(card, cardLp);
        card.setAlpha(0f);
        card.setTranslationY(dp(ims, 10));
        card.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(140L)
                .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f))
                .start();

        host.addView(container, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
    }

    public static void updateLevel(InputMethodService ims, int level, long elapsedMs) {
        if (ims == null) return;
        mainHandler().post(() -> {
            try {
                if (!VoiceRuntime.isRecording() || VoiceRuntime.isPaused()) return;
                sElapsedMs = elapsedMs;
                View modal = findModal(ims);
                if (modal == null) return;

                int clamped = Math.max(0, Math.min(100, level));
                float norm = clamped / 100f;
                View wf = modal.findViewWithTag(TAG_WAVEFORM);
                if (wf instanceof VoicePanelTheme.WaveformView) {
                    ((VoicePanelTheme.WaveformView) wf).pushLevel(norm);
                }
                View ind = modal.findViewWithTag(TAG_INDICATOR);
                if (ind instanceof VoicePanelIndicator.LiveIndicatorView) {
                    ((VoicePanelIndicator.LiveIndicatorView) ind).pushLevel(norm);
                }
                View aurora = modal.findViewWithTag(TAG_AURORA);
                if (aurora instanceof VoicePanelIndicator.AuroraEdgeView) {
                    ((VoicePanelIndicator.AuroraEdgeView) aurora).pushEnergy(norm);
                }
                View bar = modal.findViewWithTag(TAG_LEVEL);
                if (bar instanceof ProgressBar) {
                    ((ProgressBar) bar).setProgress(clamped);
                }
                View timer = modal.findViewWithTag(TAG_TIMER);
                if (timer instanceof TextView) {
                    ((TextView) timer).setText(formatTimerClock(elapsedMs));
                } else if (bar != null) {
                    View status = modal.findViewWithTag(TAG_STATUS);
                    if (status instanceof TextView) {
                        ((TextView) status).setText("Слушаю… " + formatElapsed(elapsedMs));
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void setPaused(InputMethodService ims, boolean paused, long elapsedMs) {
        if (ims == null) return;
        mainHandler().post(() -> {
            try {
                sPaused = paused;
                sElapsedMs = elapsedMs;
                if (!sEditMode) {
                    sStatusText = paused ? "На паузе" : "Слушаю…";
                }
                View modal = findModal(ims);
                if (modal == null) return;

                VoicePanelConfig cfg = sEditMode && sEditorController != null
                        ? sEditorController.getDraft()
                        : VoiceSettings.getPanelConfig(ims);
                VoicePanelTheme.Palette p = VoicePanelTheme.resolvePalette(ims, cfg);

                View icon = modal.findViewWithTag(TAG_PAUSE_ICON);
                if (icon instanceof VoicePanelTheme.PausePlayIconView) {
                    ((VoicePanelTheme.PausePlayIconView) icon).setPaused(paused);
                }
                View ind = modal.findViewWithTag(TAG_INDICATOR);
                if (ind instanceof VoicePanelIndicator.LiveIndicatorView) {
                    ((VoicePanelIndicator.LiveIndicatorView) ind).setPaused(paused);
                    ind.setContentDescription(paused ? "Продолжить диктовку" : "Пауза диктовки");
                }
                View aurora = modal.findViewWithTag(TAG_AURORA);
                if (aurora instanceof VoicePanelIndicator.AuroraEdgeView) {
                    ((VoicePanelIndicator.AuroraEdgeView) aurora).setPaused(paused);
                }
                View box = modal.findViewWithTag(TAG_PAUSE_BOX);
                if (box != null) {
                    box.setBackground(VoicePanelTheme.makeOvalRipple(
                            ims, paused ? p.accentFill : p.recCol, 0x44FFFFFF));
                    box.setContentDescription(paused ? "Продолжить диктовку" : "Пауза диктовки");
                }
                View timer = modal.findViewWithTag(TAG_TIMER);
                if (timer instanceof TextView) {
                    ((TextView) timer).setText(formatTimerClock(elapsedMs));
                    ((TextView) timer).setTextColor(paused ? p.subCol : p.waveCol);
                }
                if (!sEditMode) {
                    View status = modal.findViewWithTag(TAG_STATUS);
                    if (status instanceof TextView) {
                        ((TextView) status).setText(paused ? "На паузе" : "Слушаю…");
                    }
                }
                View bar = modal.findViewWithTag(TAG_LEVEL);
                if (bar instanceof ProgressBar && paused) {
                    ((ProgressBar) bar).setProgress(0);
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void updateTranscript(InputMethodService ims, String text) {
        if (ims == null) return;
        mainHandler().post(() -> {
            try {
                sTranscriptText = text == null ? "" : text;
                View modal = findModal(ims);
                if (modal == null) return;
                View preview = modal.findViewWithTag(TAG_PREVIEW);
                View scrollView = modal.findViewWithTag(TAG_PREVIEW_SCROLL);
                if (preview instanceof TextView) {
                    if (scrollView != null) scrollView.setVisibility(View.VISIBLE);
                    TextView tv = (TextView) preview;
                    tv.setText(sTranscriptText);
                    tv.setVisibility(View.VISIBLE);
                    if (scrollView instanceof ScrollView) {
                        final ScrollView sv = (ScrollView) scrollView;
                        sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
                    }
                } else if (!sEditMode) {
                    View status = modal.findViewWithTag(TAG_STATUS);
                    if (status instanceof TextView && !sTranscriptText.isEmpty()) {
                        clearUndoBannerVisual(ims, (TextView) status);
                        sStatusText = sTranscriptText;
                        ((TextView) status).setText(sTranscriptText);
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void flashCopyFeedback(InputMethodService ims, String statusText) {
        if (ims == null) return;
        mainHandler().post(() -> {
            try {
                if (statusText != null) sStatusText = statusText;
                View modal = findModal(ims);
                if (modal == null) return;
                if (!sEditMode) {
                    View status = modal.findViewWithTag(TAG_STATUS);
                    if (status instanceof TextView && statusText != null) {
                        ((TextView) status).setText(statusText);
                    }
                }
                View copyBtn = modal.findViewWithTag(TAG_COPY_BTN);
                if (copyBtn instanceof TextView) {
                    final TextView tv = (TextView) copyBtn;
                    tv.setText("\u2713 Скопировано");
                    mainHandler().postDelayed(() -> {
                        try {
                            if (tv.isAttachedToWindow()) {
                                tv.setText("Копировать");
                            }
                        } catch (Throwable ignored) {}
                    }, 1500L);
                }
            } catch (Throwable ignored) {}
        });
    }

    private static void clearUndoBannerState() {
        sUndoBannerActive = false;
        if (sUndoExpireRunnable != null) {
            mainHandler().removeCallbacks(sUndoExpireRunnable);
            sUndoExpireRunnable = null;
        }
    }

    private static void clearUndoBannerVisual(InputMethodService ims, TextView statusTv) {
        if (!sUndoBannerActive && !statusTv.isClickable()) return;
        clearUndoBannerState();
        VoicePanelConfig cfg = VoiceSettings.getPanelConfig(ims);
        VoicePanelTheme.Palette p = VoicePanelTheme.resolvePalette(ims, cfg);
        statusTv.setClickable(false);
        statusTv.setOnClickListener(null);
        statusTv.setTypeface(Typeface.DEFAULT);
        statusTv.setTextColor(sDirectEditorInsert ? p.fgCol : p.subCol);
    }

    public static void showUndoStatus(InputMethodService ims, String message) {
        if (ims == null) return;
        mainHandler().post(() -> {
            try {
                View modal = findModal(ims);
                if (modal == null || sEditMode) return;
                View status = modal.findViewWithTag(TAG_STATUS);
                if (!(status instanceof TextView)) return;
                TextView statusTv = (TextView) status;
                clearUndoBannerState();
                VoicePanelConfig cfg = VoiceSettings.getPanelConfig(ims);
                VoicePanelTheme.Palette p = VoicePanelTheme.resolvePalette(ims, cfg);
                String undoText = message + " \u00b7 Вернуть \u21a9";
                sStatusText = undoText;
                sUndoBannerActive = true;
                statusTv.setText(undoText);
                statusTv.setTextColor(p.accentFill);
                statusTv.setTypeface(Typeface.DEFAULT_BOLD);
                statusTv.setClickable(true);
                statusTv.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    clearUndoBannerVisual(ims, statusTv);
                    VoiceRuntime.undoLastClearFromOverlay();
                });
                Runnable expire = () -> {
                    sUndoExpireRunnable = null;
                    if (!sUndoBannerActive) return;
                    sUndoBannerActive = false;
                    try {
                        View m = findModal(ims);
                        if (m == null || sEditMode) return;
                        View st = m.findViewWithTag(TAG_STATUS);
                        if (st instanceof TextView) {
                            TextView tv = (TextView) st;
                            tv.setClickable(false);
                            tv.setOnClickListener(null);
                            tv.setTypeface(Typeface.DEFAULT);
                            tv.setTextColor(sDirectEditorInsert ? p.fgCol : p.subCol);
                            tv.setText(sPaused ? "На паузе" : (sDirectEditorInsert ? "Говорите…" : "Слушаю…"));
                        }
                    } catch (Throwable ignored) {}
                };
                sUndoExpireRunnable = expire;
                mainHandler().postDelayed(expire, 5000L);
            } catch (Throwable ignored) {}
        });
    }

    public static void setStatus(InputMethodService ims, String text) {
        if (ims == null) return;
        mainHandler().post(() -> {
            try {
                if (text != null) sStatusText = text;
                View modal = findModal(ims);
                if (modal == null) return;
                if (!sEditMode) {
                    View status = modal.findViewWithTag(TAG_STATUS);
                    if (status instanceof TextView) {
                        clearUndoBannerVisual(ims, (TextView) status);
                        ((TextView) status).setText(text);
                    }
                }
                if (text != null && text.startsWith("Распознаю")) {
                    View pttHint = modal.findViewWithTag(TAG_PTT_HINT);
                    if (pttHint != null) {
                        pttHint.setVisibility(View.GONE);
                    }
                    View bar = modal.findViewWithTag(TAG_LEVEL);
                    if (bar instanceof ProgressBar) {
                        ProgressBar pb = (ProgressBar) bar;
                        pb.setIndeterminateTintList(ColorStateList.valueOf(0xFF5A9BFF));
                        pb.setIndeterminate(true);
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void dismiss(InputMethodService ims) {
        if (ims == null) return;
        mainHandler().post(() -> {
            try {
                sEditMode = false;
                sEditorController = null;
                dismissActivePopup();
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                removeExistingModal((ViewGroup) decorView);
            } catch (Throwable ignored) {}
        });
    }

    public static void reattachIfActive(InputMethodService ims) {
        if (ims == null) return;
        mainHandler().post(() -> {
            if (!VoiceRuntime.isRecording()) return;
            boolean wasEdit = sEditMode;
            VoicePanelEditorController savedEditor = sEditorController;
            scheduleReattachOrCancel(ims, wasEdit, savedEditor, 140);
        });
    }

    private static void scheduleReattachOrCancel(
            InputMethodService ims,
            boolean wasEdit,
            VoicePanelEditorController savedEditor,
            long delayMs) {
        cancelPendingReattach();
        Runnable task = () -> {
            sPendingReattachRunnable = null;
            if (!VoiceRuntime.isRecording()) return;
            try {
                Dialog w = ims.getWindow();
                View dv = (w != null && w.getWindow() != null) ? w.getWindow().getDecorView() : null;
                FrameLayout newHost = (dv instanceof ViewGroup) ? findBestFrameHost((ViewGroup) dv) : null;
                if (newHost != null && newHost.isAttachedToWindow()
                        && newHost.getWindowToken() != null && ims.isInputViewShown()) {
                    if (sActivePopup != null && sActivePopup.isShowing()) {
                        int nowOrient = ims.getResources().getConfiguration().orientation;
                        if (nowOrient == sRenderedOrientation) return;
                    }
                    if (wasEdit && savedEditor != null) {
                        sEditMode = true;
                        sEditorController = savedEditor;
                        renderDynamicModal(ims, savedEditor.getDraft());
                    } else {
                        renderDynamicModal(ims, VoiceSettings.getPanelConfig(ims));
                    }
                } else {
                    sEditMode = false;
                    sEditorController = null;
                    VoiceRuntime.cancelDictationFromOverlay();
                }
            } catch (Throwable ignored) {
                sEditMode = false;
                sEditorController = null;
            }
        };
        sPendingReattachRunnable = task;
        mainHandler().postDelayed(task, delayMs);
    }

    private static void cancelPendingReattach() {
        Runnable r = sPendingReattachRunnable;
        sPendingReattachRunnable = null;
        if (r != null) {
            mainHandler().removeCallbacks(r);
        }
    }

    private static void dismissActivePopup() {
        cancelPendingReattach();
        clearLiveRefs();
        try {
            if (sPopupHost != null && sHostDetachListener != null) {
                sPopupHost.removeOnAttachStateChangeListener(sHostDetachListener);
            }
            if (sPopupHost != null && sHostLayoutListener != null) {
                sPopupHost.removeOnLayoutChangeListener(sHostLayoutListener);
            }
        } catch (Throwable ignored) {}
        sPopupHost = null;
        sHostDetachListener = null;
        sHostLayoutListener = null;
        PopupWindow popup = sActivePopup;
        sActivePopup = null;
        if (popup != null) {
            try {
                if (popup.getContentView() instanceof ViewGroup) {
                    TransitionManager.endTransitions((ViewGroup) popup.getContentView());
                }
                if (popup.isShowing()) {
                    popup.dismiss();
                }
            } catch (Throwable ignored) {}
        }
        if (!sTrackedPopups.isEmpty()) {
            List<PopupWindow> copy = new ArrayList<>(sTrackedPopups);
            sTrackedPopups.clear();
            for (PopupWindow tracked : copy) {
                if (tracked == null || tracked == popup) continue;
                try {
                    if (tracked.isShowing()) {
                        tracked.dismiss();
                    }
                } catch (Throwable ignored) {}
            }
        }
    }

    private static View findModal(InputMethodService ims) {
        PopupWindow popup = sActivePopup;
        if (popup != null && popup.isShowing() && popup.getContentView() != null) {
            return popup.getContentView();
        }
        Dialog window = ims.getWindow();
        if (window == null || window.getWindow() == null) return null;
        View decorView = window.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return null;
        return ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
    }

    private static void removeExistingModal(ViewGroup decor) {
        View existing = decor.findViewWithTag(TAG_MODAL);
        if (existing != null && existing.getParent() instanceof ViewGroup) {
            ((ViewGroup) existing.getParent()).removeView(existing);
        }
    }

    private static String formatTimerClock(long elapsedMs) {
        long totalSec = Math.max(0L, elapsedMs / 1000L);
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return (min < 10L ? "0" : "") + min + ":" + (sec < 10L ? "0" : "") + sec;
    }

    private static String formatElapsed(long elapsedMs) {
        long totalSec = Math.max(0L, elapsedMs / 1000L);
        if (totalSec < 60L) return totalSec + " с";
        long rem = totalSec % 60L;
        return (totalSec / 60L) + ":" + (rem < 10L ? "0" : "") + rem;
    }

    private static int extractNavBottomInset(WindowInsets insets) {
        if (insets == null) return 0;
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                int nav = insets.getInsets(
                        WindowInsets.Type.navigationBars()
                                | WindowInsets.Type.tappableElement()
                                | WindowInsets.Type.displayCutout()).bottom;
                if (nav > 0) return nav;
                return insets.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()).bottom;
            }
            if (Build.VERSION.SDK_INT >= 23) {
                return insets.getSystemWindowInsetBottom();
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    private static int getRawNavBarInsetPx(ViewGroup decor, FrameLayout host) {
        int rawNav = 0;
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                if (decor != null) {
                    rawNav = Math.max(rawNav, extractNavBottomInset(decor.getRootWindowInsets()));
                }
                if (host != null) {
                    rawNav = Math.max(rawNav, extractNavBottomInset(host.getRootWindowInsets()));
                }
            }
        } catch (Throwable ignored) {}
        return rawNav;
    }

    private static int resolveBottomNavInset(InputMethodService ims, ViewGroup decor, FrameLayout host) {
        int hostPadBottom = host != null ? Math.max(0, host.getPaddingBottom()) : 0;
        int inset = 0;
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                if (decor != null) {
                    inset = Math.max(inset, extractNavBottomInset(decor.getRootWindowInsets()));
                }
                if (host != null) {
                    inset = Math.max(inset, extractNavBottomInset(host.getRootWindowInsets()));
                }
            }
        } catch (Throwable ignored) {}
        int effectiveInset = Math.max(0, inset - hostPadBottom);

        if (host != null && host.getHeight() > 0) {
            int[] hostLoc = new int[2];
            host.getLocationOnScreen(hostLoc);
            int hostInnerBottom = hostLoc[1] + host.getHeight() - hostPadBottom;
            int kbBottom = findPriorityViewBottom(host, new String[]{
                    "keyboard_body_view_holder",
                    "key_pos_space",
                    "keyboard_area",
                    "keyboard_holder"
            });
            if (kbBottom > 0) {
                int kbGap = hostInnerBottom - kbBottom;
                if (kbGap > 0 && kbGap <= dp(ims, 96)) {
                    effectiveInset = Math.max(effectiveInset, kbGap);
                }
            }
        }
        return effectiveInset;
    }

    private static int findPriorityViewBottom(View root, String[] namesInPriorityOrder) {
        for (String targetName : namesInPriorityOrder) {
            int found = findSingleNamedViewBottom(root, targetName);
            if (found > 0) return found;
        }
        return -1;
    }

    private static int findSingleNamedViewBottom(View root, String targetName) {
        if (root == null || !root.isShown() || root.getHeight() <= 0) return -1;
        int id = root.getId();
        if (id != View.NO_ID) {
            try {
                String entry = root.getResources().getResourceEntryName(id);
                if (targetName.equals(entry)) {
                    int[] loc = new int[2];
                    root.getLocationOnScreen(loc);
                    return loc[1] + root.getHeight();
                }
            } catch (Throwable ignored) {}
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                int found = findSingleNamedViewBottom(vg.getChildAt(i), targetName);
                if (found > 0) return found;
            }
        }
        return -1;
    }

    private static int findKeyboardHeightInHost(InputMethodService ims, FrameLayout host, int screenH) {
        if (host == null || host.getHeight() <= 0) return dp(ims, 290);
        int top = findKeyboardTopInHost(ims, host);
        int rawH = Math.max(0, host.getHeight() - top - host.getPaddingBottom());
        int minH = dp(ims, 180);
        int maxH = Math.max(minH, Math.round(screenH * 0.55f));
        return Math.max(minH, Math.min(maxH, rawH));
    }

    private static int findKeyboardTopInHost(InputMethodService ims, FrameLayout host) {
        int[] hostLoc = new int[2];
        host.getLocationOnScreen(hostLoc);
        int hostHeight = host.getHeight();

        int best = findNamedViewTop(host, hostLoc[1], hostHeight, new String[]{
                "keyboard_header_view_holder",
                "keyboard_area",
                "keyboard_holder",
                "key_pos_header_voice",
                "key_pos_header_access_points_menu"
        });
        if (best >= 0) return best;

        int minKeyTop = findMinPrefixViewTop(host, hostLoc[1], hostHeight, "key_pos_");
        if (minKeyTop >= 0) {
            return Math.max(0, minKeyTop - dp(ims, 48));
        }
        return Math.max(0, hostHeight - dp(ims, 290));
    }

    private static int findNamedViewTop(View root, int hostTopOnScreen, int hostHeight, String[] names) {
        if (root == null || !root.isShown() || root.getHeight() <= 0) return -1;
        int id = root.getId();
        if (id != View.NO_ID) {
            try {
                String entry = root.getResources().getResourceEntryName(id);
                for (String n : names) {
                    if (n.equals(entry)) {
                        int[] loc = new int[2];
                        root.getLocationOnScreen(loc);
                        int rel = loc[1] - hostTopOnScreen;
                        if (rel > dp(root.getContext(), 40) && rel < hostHeight - dp(root.getContext(), 40)) {
                            return rel;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                int found = findNamedViewTop(vg.getChildAt(i), hostTopOnScreen, hostHeight, names);
                if (found >= 0) return found;
            }
        }
        return -1;
    }

    private static int findMinPrefixViewTop(View root, int hostTopOnScreen, int hostHeight, String prefix) {
        if (root == null || !root.isShown() || root.getHeight() <= 0) return -1;
        int best = -1;
        int id = root.getId();
        if (id != View.NO_ID) {
            try {
                String entry = root.getResources().getResourceEntryName(id);
                if (entry != null && entry.startsWith(prefix)) {
                    int[] loc = new int[2];
                    root.getLocationOnScreen(loc);
                    int rel = loc[1] - hostTopOnScreen;
                    if (rel > dp(root.getContext(), 40) && rel < hostHeight - dp(root.getContext(), 20)) {
                        best = rel;
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                int childTop = findMinPrefixViewTop(vg.getChildAt(i), hostTopOnScreen, hostHeight, prefix);
                if (childTop >= 0 && (best < 0 || childTop < best)) {
                    best = childTop;
                }
            }
        }
        return best;
    }

    private static FrameLayout findBestFrameHost(ViewGroup root) {
        if (root == null) return null;
        View inputArea = root.findViewById(android.R.id.inputArea);
        if (inputArea instanceof FrameLayout) return (FrameLayout) inputArea;
        if (root instanceof FrameLayout) return (FrameLayout) root;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof FrameLayout) return (FrameLayout) child;
        }
        return null;
    }

    private static int dp(Context ctx, int value) {
        return VoicePanelTheme.dp(ctx, value);
    }
}
