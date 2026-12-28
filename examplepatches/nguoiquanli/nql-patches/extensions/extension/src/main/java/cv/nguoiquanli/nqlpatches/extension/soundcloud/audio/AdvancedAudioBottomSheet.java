package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import cv.nguoiquanli.nqlpatches.extension.soundcloud.MorpheSettingsMenu;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cv.nguoiquanli.nqlpatches.extension.soundcloud.PatchStrings;

/**
 * Edge-to-edge AMOLED Bottom Sheet for Advanced Audio Settings.
 */
public final class AdvancedAudioBottomSheet {
    private Runnable closePage;
    private android.widget.Toolbar pageToolbar;

    public AdvancedAudioBottomSheet(Activity host, Runnable close) {
        this(host,null,null,null);
        closePage=close;
    }
    public View buildPage(android.widget.Toolbar toolbar) {
        pageToolbar=toolbar;
        display();
        return sheetRoot;
    }
    public void back() { requestClose(); }
    public void destroyPage() {
        rollback();
        AudioProfileStore.setAbBypass(false);
        AbLoopController.removeUiListener(abLoopListener);
        FftSpectrumTap.setVisualizerVisible(false);
    }


    private final int ACCENT;
    private final int ACCENT_TEXT;
    private static WeakReference<Dialog> currentDialog = new WeakReference<>(null);

    static void show(Activity activity) {
        show(activity, null, null, null);
    }

    static void show(Activity activity, Object targetUrnObj, String targetUrnStr, String targetTitle) {
        Dialog prev = currentDialog.get();
        if (prev != null && prev.isShowing()) {
            prev.cancel();
            return;
        }
        new AdvancedAudioBottomSheet(activity, targetUrnObj, targetUrnStr, targetTitle).display();
    }

    private final Activity activity;
    private final Context app;
    private final boolean dark;
    private final float density;

    private final int bgSurface;
    private final int bgCard;
    private final int cardStroke;
    private final int bgButton;
    private final int btnStroke;
    private final int textPrimary;
    private final int textSecondary;

    // Cached frequently formatted labels
    private final String dbUnit;
    private final String linkedLabel;
    private final String unlinkedLabel;
    private final String centerLabel;
    private final String offLabel;
    private final String secFmt;

    private Dialog dialog;
    private FrameLayout sheetRoot;
    private TabPagerContainer tabPager;

    private final TextView[] tabButtons = new TextView[3];
    private final View[] tabPages = new View[3];
    private View tabIndicator;
    private FloatingTabPillView tabPillInner;
    private int activeTab = 0;
    private float currentLensPos = 0f;
    private ValueAnimator lensSettleAnim;

    private AbHoldButton abHoldButton;
    private TextView saveTrackButton;

    // Tab 1 controls
    private PresetCarouselView presetCarousel;
    private EqualizerGraphView eqGraph;
    private Switch adjacentSwitch;
    private SleekSliderView preampSlider;
    private SleekSliderView bassBoostSlider;
    private Switch compSwitch;
    private RotaryKnobView compThreshKnob;
    private RotaryKnobView compRatioKnob;
    private RotaryKnobView compMakeupKnob;
    private Switch limiterSwitch;
    private SleekSliderView limiterCeilingSlider;

    // Tab 2 controls
    private SpeedPitchDualSliderView speedPitchView;
    private TextView linkButton;
    private SleekSliderView balanceSlider;
    private SleekSliderView widthSlider;
    private Switch monoSwitch;
    private SleekSliderView reverbSlider;
    private SleekSliderView roomSizeSlider;
    private RoomVisualizer3DView roomVisualizer;

    // Tab 3 controls
    private SleekSliderView crossfadeSlider;
    private SleekSliderView manualCrossfadeSlider;
    private Switch seamlessTransitionSwitch;
    private Switch skipSilenceSwitch;
    private Switch loudnessSwitch;
    private SleekSliderView lufsSlider;

    private Switch abLoopSwitch;
    private TextView abPointAChip;
    private TextView abPointBChip;
    private Switch abLoopOnlySwitch;
    private SleekSliderView abCrossfadeSlider;
    private SleekSliderView abPassesSlider;
    private LinearLayout abPointsRow;
    private View abLoopOnlyRow;

    private Switch enhanceMasterSwitch;
    private SleekSliderView enhanceIntensitySlider;
    private Switch exciterSwitch;
    private Switch transientSwitch;
    private Switch midSideSwitch;
    private Switch softKneeSwitch;
    private View exciterRow;
    private View transientRow;
    private View midSideRow;
    private View softKneeRow;

    private final Object targetUrnObj;
    private final String targetUrnStr;
    private final String targetTrackTitle;
    private boolean isRemoteTrack;
    private AudioSettingsSnapshot draftSettings;
    private AudioSettingsSnapshot before;
    private String editingUrn;
    private boolean committed, trackOnly, removeProfile, asking;
    private boolean vi() { return "vi".equals(activity.getResources().getConfiguration().locale.getLanguage()); }
    private boolean sameTrack() {
        return isRemoteTrack || android.text.TextUtils.equals(editingUrn,AudioProfileStore.getCurrentTrackUrn());
    }
    private void rollback() {
        if (!committed && !isRemoteTrack && sameTrack() && !before.equals(getEditingSettings()))
            AudioProfileStore.updateLiveSettings(before,true);
    }
    private void commitChanges() {
        if (!sameTrack()) { dismissAnimated(); return; }
        AudioSettingsSnapshot next = getEditingSettings();
        if (removeProfile) AudioProfileStore.clearProfileForTrack(editingUrn);
        else if (trackOnly) {
            if (!AudioProfileStore.saveProfileForTrack(editingUrn,next)) {
                toast(s("morphe_audio_play_track_first","Play a track first"));
                return;
            }
        } else AudioProfileStore.saveSettingsAsGlobal(next);
        committed=true;
        dismissAnimated();
    }
    private void requestClose() {
        if (asking || committed || activity.isFinishing() || activity.isDestroyed()) return;
        if (!sameTrack() || (!removeProfile && before.equals(getEditingSettings()) && !scopeChanged())) {
            dismissAnimated();
            return;
        }
        asking=true;
        sheetRoot.animate().cancel();
        sheetRoot.setTranslationY(0);
        AlertDialog prompt = new AlertDialog.Builder(activity, dark ? android.R.style.Theme_Material_Dialog_Alert :
                android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(vi()?"Lưu thay đổi âm thanh?":"Save audio changes?")
                .setPositiveButton(vi()?"Lưu":"Save",(d,i)->commitChanges())
                .setNegativeButton(vi()?"Bỏ qua":"Discard",(d,i)->dismissAnimated())
                .create();
        prompt.setOnDismissListener(d -> asking=false);
        prompt.show();
        prompt.getWindow().setBackgroundDrawable(rounded(bgSurface,20));
        prompt.getButton(-1).setTextColor(ACCENT);
        prompt.getButton(-2).setTextColor(textPrimary);
    }
    private boolean scopeChanged() {
        return trackOnly != (isRemoteTrack || AudioProfileStore.hasProfileForTrack(editingUrn));
    }

    private final AbLoopController.UiListener abLoopListener = (s, dur) -> {
        if (!isRemoteTrack && abLoopSwitch != null) syncAbLoopUi(s);
    };

    private boolean syncingUi;

    private AdvancedAudioBottomSheet(Activity activity, Object targetUrnObj, String targetUrnStr, String targetTitle) {
        this.activity = activity;
        this.app = activity.getApplicationContext();
        PatchStrings.init(activity);
        this.dark = MorpheSettingsMenu.isDarkTheme(activity);
        ACCENT = MorpheSettingsMenu.resolveAccentColor(activity);
        ACCENT_TEXT = ACCENT;
        this.density = activity.getResources().getDisplayMetrics().density;

        this.bgSurface = MorpheSettingsMenu.resolveSurfaceBg(activity, dark);
        this.bgCard = MorpheSettingsMenu.resolveCardBg(bgSurface, dark);
        int ink = dark ? Color.WHITE : Color.BLACK;
        this.cardStroke = blendArgb(bgCard, ink, .07f);
        this.bgButton = blendArgb(bgCard, ink, .06f);
        this.btnStroke = blendArgb(bgButton, ink, .09f);
        this.textPrimary = dark ? 0xFFFFFFFF : 0xFF16161A;
        this.textSecondary = dark ? 0x9EFFFFFF : 0x9916161A;

        this.dbUnit = s("morphe_audio_db_unit", "dB");
        this.linkedLabel = s("morphe_audio_linked", "Linked");
        this.unlinkedLabel = s("morphe_audio_unlinked", "Unlinked");
        this.centerLabel = s("morphe_audio_center", "Center");
        this.offLabel = s("morphe_audio_off", "Off");
        this.secFmt = s("morphe_audio_sec_fmt", "%1$d s");

        this.targetUrnObj = targetUrnObj;
        this.targetUrnStr = (targetUrnStr != null && !targetUrnStr.isEmpty()) ? targetUrnStr : null;
        this.targetTrackTitle = targetTitle;
        String playingUrn = AudioProfileStore.getCurrentTrackUrn();
        editingUrn = this.targetUrnStr == null ? playingUrn : this.targetUrnStr;
        this.isRemoteTrack = this.targetUrnStr != null && !this.targetUrnStr.equals(playingUrn);
        this.draftSettings = this.isRemoteTrack
                ? AudioProfileStore.getProfileForTrackOrDefault(this.targetUrnStr)
                : null;
        before = getEditingSettings();
        trackOnly = isRemoteTrack || AudioProfileStore.hasProfileForTrack(editingUrn);
    }

    private AudioSettingsSnapshot getEditingSettings() {
        return isRemoteTrack ? draftSettings : AudioProfileStore.getActiveSettings();
    }

    private void applyEditingSettings(AudioSettingsSnapshot next, boolean speedOrPitchChanged) {
        if (isRemoteTrack) {
            draftSettings = next;
        } else {
            AudioProfileStore.updateLiveSettings(next, speedOrPitchChanged);
        }
    }

    private String s(String resName, String english) {
        return PatchStrings.get(activity, resName, english);
    }

    private String sf(String resName, String englishFmt, Object... args) {
        return PatchStrings.fmt(activity, resName, englishFmt, args);
    }

    private void display() {
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        boolean tablet = dm.widthPixels > dp(620);
        int sheetWidth = tablet ? dp(540) : ViewGroup.LayoutParams.MATCH_PARENT;
        int maxSheetHeight = (int) (dm.heightPixels * 0.88f);

        sheetRoot = new FrameLayout(activity);
        GradientDrawable rootBg = new GradientDrawable();
        rootBg.setColor(bgSurface);
        float rTop = closePage==null ? dp(22) : 0;
        rootBg.setCornerRadii(new float[]{rTop, rTop, rTop, rTop, 0f, 0f, 0f, 0f});
        sheetRoot.setBackground(rootBg);
        sheetRoot.setClipToOutline(true);

        tabPager = new TabPagerContainer(activity);
        tabPages[0] = wrapScroll(buildEqualizerTab(), false);
        tabPages[1] = wrapScroll(buildSpeedPitchTab(), true);
        tabPages[2] = wrapScroll(buildSettingsTab(), false);
        for (int i = 0; i < 3; i++) {
            tabPages[i].setVisibility(i == 0 ? View.VISIBLE : View.GONE);
            tabPager.addView(tabPages[i], new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        sheetRoot.addView(tabPager, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout headerOverlay = closePage==null ? new DraggableHeaderLayout(activity) : new LinearLayout(activity);
        headerOverlay.setClipChildren(false);
        headerOverlay.setClipToPadding(false);
        headerOverlay.setOrientation(LinearLayout.VERTICAL);
        headerOverlay.setPadding(dp(14), dp(8), dp(14), dp(14));

        int baseRgb = bgSurface & 0x00FFFFFF;
        headerOverlay.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{
                        bgSurface,
                        baseRgb | 0xF5000000,
                        baseRgb | 0xCC000000,
                        baseRgb
                }
        ));

        View dragPill = new View(activity);
        dragPill.setBackground(rounded(dark ? 0x52FFFFFF : 0x38000000, 3));
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(dp(42), dp(4));
        pillLp.gravity = Gravity.CENTER_HORIZONTAL;
        pillLp.bottomMargin = dp(10);
        if (closePage==null) headerOverlay.addView(dragPill, pillLp);

        headerOverlay.addView(buildTopBar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams tabPillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tabPillLp.topMargin = dp(10);
        headerOverlay.addView(buildFloatingTabPill(), tabPillLp);

        sheetRoot.addView(headerOverlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        if (closePage!=null) {
            syncUiFromSnapshot(getEditingSettings(), true);
            animateToTab(0,false);
            AbLoopController.addUiListener(abLoopListener);
            return;
        }
        FrameLayout outer = new FrameLayout(activity);
        outer.addView(sheetRoot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, maxSheetHeight));

        dialog = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar) {
            @Override public void cancel() { requestClose(); }
        };
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(outer);
        dialog.setCanceledOnTouchOutside(true);

        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.getDecorView().setPadding(0, 0, 0, 0);
            win.setGravity(Gravity.BOTTOM);
            win.setLayout(sheetWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
            win.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            win.setDimAmount(0.66f);
            if (dark) {
                win.setNavigationBarColor(bgSurface);
            }
        }

        final Application application = activity.getApplication();
        final Application.ActivityLifecycleCallbacks closer = new DismissWithActivity(activity, dialog);
        if (application != null) application.registerActivityLifecycleCallbacks(closer);

        dialog.setOnDismissListener(d -> {
            rollback();
            if (lensSettleAnim != null) lensSettleAnim.cancel();
            AudioProfileStore.setAbBypass(false);
            AbLoopController.removeUiListener(abLoopListener);
            FftSpectrumTap.setVisualizerVisible(false);
            if (application != null) application.unregisterActivityLifecycleCallbacks(closer);
            if (currentDialog.get() == dialog) currentDialog.clear();
        });

        syncUiFromSnapshot(getEditingSettings(), true);
        animateToTab(0, false);

        currentDialog = new WeakReference<>(dialog);
        if (!isRemoteTrack) AbLoopController.addUiListener(abLoopListener);
        dialog.show();

        sheetRoot.setTranslationY(dp(260));
        sheetRoot.setAlpha(0f);
        sheetRoot.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(240L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private View buildTopBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        CircleVectorButton closeBtn = new CircleVectorButton(activity, false, textPrimary, bgButton, btnStroke);
        closeBtn.setContentDescription("Close");
        closeBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            requestClose();
        });
        if (closePage==null) bar.addView(closeBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        bar.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        saveTrackButton = makeText(s("morphe_audio_save_for_track", "Save for Track"), 12, textPrimary, true);
        saveTrackButton.setGravity(Gravity.CENTER);
        saveTrackButton.setPadding(dp(14), dp(8), dp(14), dp(8));
        saveTrackButton.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (editingUrn==null || editingUrn.isEmpty()) {
                toast(s("morphe_audio_play_track_first","Play a track first"));
                return;
            }
            removeProfile=false;
            trackOnly=!trackOnly;
            refreshHeaderStatus();
        });
        saveTrackButton.setOnLongClickListener(v -> {
            String saveKey = isRemoteTrack ? targetUrnStr : AudioProfileStore.getCurrentTrackUrn();
            if (!AudioProfileStore.hasProfileForTrack(saveKey)) return false;
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            confirmAction(
                    s("morphe_audio_remove_track_title", "Remove track profile?"),
                    s("morphe_audio_remove_track_msg",
                            "This track will revert to your global audio settings."),
                    () -> {
                        removeProfile=true;
                        trackOnly=false;
                        applyEditingSettings(AudioProfileStore.getProfileForTrackOrDefault(null),true);
                        syncUiFromSnapshot(getEditingSettings(), true);
                        refreshHeaderStatus();
                    }
            );
            return true;
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        saveLp.rightMargin = dp(8);
        bar.addView(saveTrackButton, saveLp);

        abHoldButton = new AbHoldButton(activity);
        if (isRemoteTrack) abHoldButton.setVisibility(View.GONE);
        bar.addView(abHoldButton, new LinearLayout.LayoutParams(dp(44), dp(36)));

        bar.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        CircleVectorButton globalBtn = new CircleVectorButton(activity, true, Color.WHITE, ACCENT, blendArgb(ACCENT, Color.WHITE, .2f));
        globalBtn.setContentDescription(vi()?"Lưu":"Save");
        globalBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            commitChanges();
        });
        if (pageToolbar!=null) {
            FrameLayout action = new FrameLayout(activity);
            action.setMinimumWidth(dp(48));
            action.setMinimumHeight(dp(48));
            action.addView(globalBtn,new FrameLayout.LayoutParams(dp(36),dp(36),Gravity.CENTER));
            action.setOnClickListener(v->commitChanges());
            pageToolbar.getMenu().add(globalBtn.getContentDescription()).setActionView(action)
                    .setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_ALWAYS);
        } else bar.addView(globalBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        return bar;
    }

    private View buildFloatingTabPill() {
        FrameLayout outerPill = new FrameLayout(activity);
        outerPill.setClipChildren(false);
        outerPill.setClipToPadding(false);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(dark ? 0xF20D0D11 : 0xF2FFFFFF);
        pillBg.setCornerRadius(dp(22));
        pillBg.setStroke(dp(1), dark ? 0x26FFFFFF : 0x1A000000);
        outerPill.setBackground(pillBg);
        outerPill.setPadding(dp(4), dp(4), dp(4), dp(4));

        tabPillInner = new FloatingTabPillView(activity);
        tabPillInner.setClipChildren(false);
        tabPillInner.setClipToPadding(false);
        outerPill.addView(tabPillInner, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(34)));

        tabIndicator = new View(activity);
        GradientDrawable indBg = new GradientDrawable();
        indBg.setColor(blendArgb(bgCard, ACCENT, .12f));
        indBg.setCornerRadius(dp(18));
        indBg.setStroke(dp(1), ((ACCENT & 0xffffff) | 0xB8000000));
        tabIndicator.setBackground(indBg);
        tabPillInner.addView(tabIndicator, new FrameLayout.LayoutParams(dp(90), dp(34)));

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[] titles = new String[]{
                s("morphe_audio_tab_eq", "Equalizer"),
                s("morphe_audio_tab_speed", "Speed & Pitch"),
                s("morphe_audio_tab_settings", "Settings")
        };
        for (int i = 0; i < 3; i++) {
            TextView tv = makeText(titles[i], 12.5f, textSecondary, true);
            tv.setSingleLine(true);
            tv.setGravity(Gravity.CENTER);
            tabButtons[i] = tv;
            row.addView(tv, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        tabPillInner.addView(row, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        tabPillInner.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if ((r - l) != (or - ol)) {
                applyVisualTabProgress(currentLensPos, false, 1.0f, 1.0f);
            }
        });

        return outerPill;
    }

    private void applyVisualTabProgress(float posF, boolean updatePages, float lensScaleX, float lensScaleY) {
        currentLensPos = posF;
        float clampedLens = Math.max(-0.20f, Math.min(2.20f, posF));

        if (tabPillInner != null && tabPillInner.getWidth() > 0) {
            int cellW = tabPillInner.getWidth() / 3;
            ViewGroup.LayoutParams lp = tabIndicator.getLayoutParams();
            if (lp.width != cellW) {
                lp.width = cellW;
                tabIndicator.setLayoutParams(lp);
            }
            tabIndicator.setTranslationX(clampedLens * cellW);
            tabIndicator.setScaleX(lensScaleX);
            tabIndicator.setScaleY(lensScaleY);
        }

        for (int i = 0; i < 3; i++) {
            float closeness = Math.max(0f, 1f - Math.abs(i - clampedLens));
            tabButtons[i].setTextColor(blendArgb(textSecondary, ACCENT_TEXT, closeness));
            float s = 0.97f + 0.07f * closeness;
            tabButtons[i].setScaleX(s);
            tabButtons[i].setScaleY(s);
        }

        if (updatePages && tabPager != null && tabPager.getWidth() > 0) {
            int pagerW = tabPager.getWidth();
            for (int i = 0; i < 3; i++) {
                float dist = i - posF;
                if (Math.abs(dist) < 0.999f) {
                    if (tabPages[i].getVisibility() != View.VISIBLE) {
                        tabPages[i].setVisibility(View.VISIBLE);
                    }
                    tabPages[i].setTranslationX(dist * pagerW);
                } else {
                    if (tabPages[i].getVisibility() != View.GONE) {
                        tabPages[i].setVisibility(View.GONE);
                    }
                    tabPages[i].setTranslationX(0f);
                }
            }
        }
    }

    private void animateToTab(final int target, boolean animate) {
        final int safeTarget = Math.max(0, Math.min(2, target));
        if (lensSettleAnim != null) {
            lensSettleAnim.cancel();
            lensSettleAnim = null;
        }
        activeTab = safeTarget;
        eqGraph.setSpectrumActive(safeTarget == 0);

        if (!animate || tabPillInner == null || tabPillInner.getWidth() <= 0
                || tabPager == null || tabPager.getWidth() <= 0
                || Math.abs(currentLensPos - safeTarget) < 0.002f) {
            applyVisualTabProgress(safeTarget, true, 1.0f, 1.0f);
            finalizeTabPages(safeTarget);
            return;
        }

        final float startPos = currentLensPos;
        final float startScaleX = tabIndicator.getScaleX();
        final float startScaleY = tabIndicator.getScaleY();
        final DecelerateInterpolator pageInterp = new DecelerateInterpolator(1.35f);
        final OvershootInterpolator lensInterp = new OvershootInterpolator(0.85f);

        lensSettleAnim = ValueAnimator.ofFloat(0f, 1f);
        lensSettleAnim.setDuration(240L);
        lensSettleAnim.addUpdateListener(anim -> {
            float t = (Float) anim.getAnimatedValue();
            float pLens = lensInterp.getInterpolation(t);
            float pPage = pageInterp.getInterpolation(t);

            float lensPos = startPos + (safeTarget - startPos) * pLens;
            float pagePos = startPos + (safeTarget - startPos) * pPage;

            float stretch = (float) Math.sin(t * Math.PI);
            float sx = (startScaleX + (1.0f - startScaleX) * t) + 0.09f * stretch;
            float sy = (startScaleY + (1.0f - startScaleY) * t) - 0.07f * stretch;

            currentLensPos = lensPos;
            float clampedLens = Math.max(-0.12f, Math.min(2.12f, lensPos));
            int cellW = tabPillInner.getWidth() / 3;
            tabIndicator.setTranslationX(clampedLens * cellW);
            tabIndicator.setScaleX(sx);
            tabIndicator.setScaleY(sy);

            for (int i = 0; i < 3; i++) {
                float closeness = Math.max(0f, 1f - Math.abs(i - clampedLens));
                tabButtons[i].setTextColor(blendArgb(textSecondary, ACCENT_TEXT, closeness));
                float s = 0.97f + 0.07f * closeness;
                tabButtons[i].setScaleX(s);
                tabButtons[i].setScaleY(s);
            }

            int pagerW = tabPager.getWidth();
            for (int i = 0; i < 3; i++) {
                float dist = i - pagePos;
                if (Math.abs(dist) < 0.999f) {
                    if (tabPages[i].getVisibility() != View.VISIBLE) {
                        tabPages[i].setVisibility(View.VISIBLE);
                    }
                    tabPages[i].setTranslationX(dist * pagerW);
                } else {
                    if (tabPages[i].getVisibility() != View.GONE) {
                        tabPages[i].setVisibility(View.GONE);
                    }
                    tabPages[i].setTranslationX(0f);
                }
            }
        });
        lensSettleAnim.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (!cancelled) {
                    applyVisualTabProgress(safeTarget, true, 1.0f, 1.0f);
                    finalizeTabPages(safeTarget);
                }
            }
        });
        lensSettleAnim.start();
    }

    private void finalizeTabPages(int target) {
        for (int i = 0; i < 3; i++) {
            tabPages[i].setTranslationX(0f);
            tabPages[i].setVisibility(i == target ? View.VISIBLE : View.GONE);
        }
    }

    private static int blendArgb(int c0, int c1, float t) {
        float c = Math.max(0f, Math.min(1f, t));
        int a = Math.round(Color.alpha(c0) + (Color.alpha(c1) - Color.alpha(c0)) * c);
        int r = Math.round(Color.red(c0) + (Color.red(c1) - Color.red(c0)) * c);
        int g = Math.round(Color.green(c0) + (Color.green(c1) - Color.green(c0)) * c);
        int b = Math.round(Color.blue(c0) + (Color.blue(c1) - Color.blue(c0)) * c);
        return Color.argb(a, r, g, b);
    }

    private void addRemoteTrackBanner(LinearLayout col) {
        if (!isRemoteTrack) return;
        TextView banner = makeText(
                targetTrackTitle != null && !targetTrackTitle.isEmpty() ? targetTrackTitle : targetUrnStr,
                12, ACCENT_TEXT, true);
        banner.setSingleLine(true);
        banner.setEllipsize(android.text.TextUtils.TruncateAt.END);
        banner.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable bg = rounded(blendArgb(bgCard, ACCENT, .12f), 12);
        bg.setStroke(dp(1), ((ACCENT & 0xffffff) | 0xB8000000));
        banner.setBackground(bg);
        col.addView(banner, cardParams());
    }

    // ---------------- Tab 1: Equalizer ----------------

    private View buildEqualizerTab() {
        LinearLayout col = makeTabContainer();
        addRemoteTrackBanner(col);

        LinearLayout carouselCard = makeCard();
        presetCarousel = new PresetCarouselView(activity, dark, bgCard);
        presetCarousel.setListener(new PresetCarouselView.Listener() {
            @Override
            public void onPresetCentered(AudioProfileStore.EqPreset preset) {
                if (syncingUi || preset == null) return;
                if (isRemoteTrack) {
                    AudioSettingsSnapshot.Builder b = draftSettings.toBuilder();
                    System.arraycopy(preset.bandsDb, 0, b.eqBandsDb, 0, AudioSettingsSnapshot.NUM_BANDS);
                    b.preampDb = preset.preampDb;
                    b.bassBoostDb = preset.bassBoostDb;
                    b.compressorEnabled = preset.compressorEnabled;
                    b.compThresholdDb = preset.compThresholdDb;
                    b.compRatio = preset.compRatio;
                    b.compMakeupDb = preset.compMakeupDb;
                    b.limiterEnabled = preset.limiterEnabled;
                    b.limiterCeilingDb = preset.limiterCeilingDb;
                    b.selectedPresetId = preset.id;
                    draftSettings = b.build();
                    syncUiFromSnapshot(draftSettings, false);
                } else {
                    AudioSettingsSnapshot next = AudioProfileStore.applyPreset(preset);
                    syncUiFromSnapshot(next, false);
                }
            }

            @Override
            public void onDeletePresetRequested(AudioProfileStore.EqPreset preset) {
                String dispName = AudioProfileStore.getPresetDisplayName(activity, preset);
                confirmAction(
                        s("morphe_audio_preset_delete_title", "Delete preset?"),
                        sf("morphe_audio_preset_delete_msg", "Delete \"%1$s\"?", dispName),
                        () -> {
                            AudioProfileStore.deletePresetById(preset.id);
                            presetCarousel.setPresets(AudioProfileStore.getPresets(),
                                    getEditingSettings().selectedPresetId);
                        }
                );
            }

            @Override
            public void onAddPresetRequested() {
                promptAddPreset();
            }
        });
        carouselCard.addView(presetCarousel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(carouselCard, cardParams());

        LinearLayout eqCard = makeCard();
        eqGraph = new EqualizerGraphView(activity, dark);
        eqGraph.setListener(bands -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.eqBandsDb = bands;
            b.selectedPresetId = "";
            AudioSettingsSnapshot next = b.build();
            applyEditingSettings(next, false);
            presetCarousel.setPresetMatched(isFlatEq(next));
        });
        eqCard.addView(eqGraph, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout eqFooter = new LinearLayout(activity);
        eqFooter.setOrientation(LinearLayout.HORIZONTAL);
        eqFooter.setGravity(Gravity.CENTER_VERTICAL);
        eqFooter.setPadding(dp(4), dp(8), dp(4), 0);

        adjacentSwitch = makeStyledSwitch();
        adjacentSwitch.setOnCheckedChangeListener((btn, checked) -> {
            if (syncingUi) return;
            btn.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            eqGraph.setAdjacentBands(checked);
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.adjacentBands = checked;
            applyEditingSettings(b.build(), false);
        });
        eqFooter.addView(makeText(s("morphe_audio_adjacent_bands", "Adjacent Bands"), 13, textPrimary, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        eqFooter.addView(adjacentSwitch);

        TextView resetEqBtn = makeText(s("morphe_audio_flat_btn", "Flat"), 12, ACCENT_TEXT, true);
        resetEqBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        resetEqBtn.setBackground(rounded(blendArgb(bgCard, ACCENT, .12f), 12));
        resetEqBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.eqBandsDb = new float[AudioSettingsSnapshot.NUM_BANDS];
            b.selectedPresetId = isFlatEq(b.build()) ? "flat" : "";
            AudioSettingsSnapshot next = b.build();
            applyEditingSettings(next, false);
            syncUiFromSnapshot(next, isFlatEq(next));
        });
        LinearLayout.LayoutParams flatLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flatLp.leftMargin = dp(10);
        eqFooter.addView(resetEqBtn, flatLp);

        eqCard.addView(eqFooter, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(eqCard, cardParams());

        LinearLayout toneCard = makeCard();
        preampSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_preamp", "Preamp"), -12f, 12f, 0.5f, 0f, true,
                v -> String.format(Locale.ROOT, (v >= 0 ? "+%.1f " : "%.1f ") + dbUnit, v));
        preampSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.preampDb = val;
            b.selectedPresetId = "";
            AudioSettingsSnapshot next = b.build();
            applyEditingSettings(next, false);
            presetCarousel.setPresetMatched(isFlatEq(next));
        });
        toneCard.addView(preampSlider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        bassBoostSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_bass_boost", "Bass Boost"), 0f, 12f, 0.5f, 0f, false,
                v -> String.format(Locale.ROOT, "+%.1f " + dbUnit, v));
        bassBoostSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.bassBoostDb = val;
            b.selectedPresetId = "";
            AudioSettingsSnapshot next = b.build();
            applyEditingSettings(next, false);
            presetCarousel.setPresetMatched(isFlatEq(next));
        });
        toneCard.addView(bassBoostSlider, sliderLp(6));
        col.addView(toneCard, cardParams());

        LinearLayout compCard = makeCard();
        compSwitch = makeStyledSwitch();
        compCard.addView(makeSwitchRow(s("morphe_audio_compressor", "Compressor"), null, compSwitch, checked -> {
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.compressorEnabled = checked;
            applyEditingSettings(b.build(), false);
            updateCompressorEnabledUi(checked);
        }));

        LinearLayout knobsRow = new LinearLayout(activity);
        knobsRow.setOrientation(LinearLayout.HORIZONTAL);
        knobsRow.setGravity(Gravity.CENTER);
        knobsRow.setPadding(0, dp(8), 0, 0);

        compThreshKnob = new RotaryKnobView(activity, dark,
                s("morphe_audio_threshold", "Threshold"), dbUnit, -40f, 0f, 0.5f, -18f);
        compThreshKnob.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.compThresholdDb = val;
            applyEditingSettings(b.build(), false);
        });

        compRatioKnob = new RotaryKnobView(activity, dark,
                s("morphe_audio_ratio", "Ratio"), ":1", 1f, 20f, 0.5f, 3f);
        compRatioKnob.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.compRatio = val;
            applyEditingSettings(b.build(), false);
        });

        compMakeupKnob = new RotaryKnobView(activity, dark,
                s("morphe_audio_makeup_gain", "Makeup Gain"), dbUnit, 0f, 24f, 0.5f, 0f);
        compMakeupKnob.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.compMakeupDb = val;
            applyEditingSettings(b.build(), false);
        });

        knobsRow.addView(compThreshKnob, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        knobsRow.addView(compRatioKnob, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        knobsRow.addView(compMakeupKnob, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        compCard.addView(knobsRow);
        col.addView(compCard, cardParams());

        LinearLayout limCard = makeCard();
        limiterSwitch = makeStyledSwitch();
        limCard.addView(makeSwitchRow(s("morphe_audio_limiter", "Limiter"), null, limiterSwitch, checked -> {
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.limiterEnabled = checked;
            applyEditingSettings(b.build(), false);
            limiterCeilingSlider.setEnabled(checked);
        }));
        limiterCeilingSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_ceiling", "Ceiling"), -12f, -0.1f, 0.1f, -0.3f, false,
                v -> String.format(Locale.ROOT, "%.1f " + dbUnit, v));
        limiterCeilingSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.limiterCeilingDb = val;
            applyEditingSettings(b.build(), false);
        });
        limCard.addView(limiterCeilingSlider, sliderLp(4));
        col.addView(limCard, cardParams());

        return col;
    }

    // ---------------- Tab 2: Speed & Pitch ----------------

    private View buildSpeedPitchTab() {
        LinearLayout col = makeTabContainer();
        addRemoteTrackBanner(col);

        LinearLayout splitCard = makeCard();
        LinearLayout splitRow = new LinearLayout(activity);
        splitRow.setOrientation(LinearLayout.HORIZONTAL);
        splitRow.setGravity(Gravity.TOP);

        LinearLayout leftPane = new LinearLayout(activity);
        leftPane.setOrientation(LinearLayout.VERTICAL);
        leftPane.setGravity(Gravity.CENTER_HORIZONTAL);
        leftPane.setPadding(0, 0, dp(8), 0);

        speedPitchView = new SpeedPitchDualSliderView(activity, dark);
        speedPitchView.setListener((spd, pit) -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.speed = spd;
            b.pitch = pit;
            applyEditingSettings(b.build(), true);
        });
        leftPane.addView(speedPitchView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        linkButton = makeText(s("morphe_audio_link", "Link"), 12, textPrimary, true);
        linkButton.setGravity(Gravity.CENTER);
        linkButton.setPadding(dp(8), dp(7), dp(8), dp(7));
        linkButton.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            AudioSettingsSnapshot cur = getEditingSettings();
            boolean nextLink = !cur.speedPitchLinked;
            AudioSettingsSnapshot.Builder b = cur.toBuilder();
            b.speedPitchLinked = nextLink;
            if (nextLink) b.pitch = cur.speed;
            applyEditingSettings(b.build(), true);
            speedPitchView.setLinkedAnimated(nextLink);
            refreshLinkButton(nextLink);
        });
        LinearLayout.LayoutParams linkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
        linkLp.topMargin = dp(8);
        leftPane.addView(linkButton, linkLp);

        splitRow.addView(leftPane, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 0.36f));

        View divider = new View(activity);
        divider.setBackgroundColor(dark ? 0x1AFFFFFF : 0x16000000);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                dp(1), ViewGroup.LayoutParams.MATCH_PARENT);
        divLp.leftMargin = dp(2);
        divLp.rightMargin = dp(10);
        splitRow.addView(divider, divLp);

        LinearLayout rightPane = new LinearLayout(activity);
        rightPane.setOrientation(LinearLayout.VERTICAL);

        final String leftPctFmt = s("morphe_audio_left_pct", "Left %1$d%%");
        final String rightPctFmt = s("morphe_audio_right_pct", "Right %1$d%%");
        balanceSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_balance", "Balance"), -1f, 1f, 0.02f, 0f, true, v -> {
            int pct = Math.round(v * 100f);
            if (pct == 0) return centerLabel;
            return String.format(Locale.ROOT, pct < 0 ? leftPctFmt : rightPctFmt, Math.abs(pct));
        });
        balanceSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.balance = val;
            AudioSettingsSnapshot next = b.build();
            applyEditingSettings(next, false);
            updateRoomVisualizer(next);
        });
        rightPane.addView(balanceSlider, sliderLp(0));

        widthSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_stereo_width", "Stereo Width"), 0f, 2f, 0.02f, 1f, false,
                v -> Math.round(v * 100f) + "%");
        widthSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.stereoWidth = val;
            AudioSettingsSnapshot next = b.build();
            applyEditingSettings(next, false);
            updateRoomVisualizer(next);
        });
        rightPane.addView(widthSlider, sliderLp(4));

        monoSwitch = makeStyledSwitch();
        LinearLayout monoRow = makeSwitchRow(s("morphe_audio_mono", "Mono"), null, monoSwitch, checked -> {
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.mono = checked;
            AudioSettingsSnapshot next = b.build();
            applyEditingSettings(next, false);
            updateRoomVisualizer(next);
        });
        monoRow.setPadding(dp(2), dp(4), 0, dp(4));
        rightPane.addView(monoRow);

        reverbSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_reverb", "Reverb"), 0f, 1f, 0.01f, 0f, false,
                v -> Math.round(v * 100f) + "%");
        reverbSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.reverbWet = val;
            AudioSettingsSnapshot next = b.build();
            applyEditingSettings(next, false);
            roomSizeSlider.setEnabled(val > 0.005f);
            updateRoomVisualizer(next);
        });
        rightPane.addView(reverbSlider, sliderLp(4));

        roomSizeSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_room_size", "Room Size"), 0f, 1f, 0.01f, 0.5f, false,
                v -> Math.round(v * 100f) + "%");
        roomSizeSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.roomSize = val;
            AudioSettingsSnapshot next = b.build();
            applyEditingSettings(next, false);
            updateRoomVisualizer(next);
        });
        rightPane.addView(roomSizeSlider, sliderLp(4));

        roomVisualizer = new RoomVisualizer3DView(activity, dark);
        LinearLayout.LayoutParams roomLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        roomLp.topMargin = dp(8);
        rightPane.addView(roomVisualizer, roomLp);

        splitRow.addView(rightPane, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 0.64f));

        splitCard.addView(splitRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        col.addView(splitCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        return col;
    }

    // ---------------- Tab 3: Settings ----------------

    private View buildSettingsTab() {
        LinearLayout col = makeTabContainer();
        addRemoteTrackBanner(col);

        LinearLayout cfCard = makeCard();
        crossfadeSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_crossfade", "Crossfade"), 0f, 15f, 1f, 0f, false,
                v -> {
                    int sec = Math.round(v);
                    if (sec == 0) return offLabel;
                    return String.format(Locale.ROOT, secFmt, sec);
                });
        crossfadeSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.crossfadeSeconds = Math.round(val);
            applyEditingSettings(b.build(), false);
        });
        cfCard.addView(crossfadeSlider);
        manualCrossfadeSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_manual_crossfade", "Manual Skip Crossfade"), 0f, 5f, 0.5f, 0f, false,
                v -> v < 0.05f ? offLabel : String.format(Locale.ROOT, "%.1f s", v));
        manualCrossfadeSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.manualCrossfadeSeconds = val;
            applyEditingSettings(b.build(), false);
        });
        cfCard.addView(manualCrossfadeSlider, sliderLp(6));

        seamlessTransitionSwitch = makeStyledSwitch();
        cfCard.addView(makeSwitchRow(
                s("morphe_audio_seamless_transition", "Seamless Transitioning Between Songs"),
                s("morphe_audio_seamless_transition_sub", "Pre-buffers next track, removes gaps & matches loudness"),
                seamlessTransitionSwitch, checked -> {
                    AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
                    b.seamlessTransitionEnabled = checked;
                    applyEditingSettings(b.build(), false);
                }));
        col.addView(cfCard, cardParams());

        LinearLayout silCard = makeCard();
        skipSilenceSwitch = makeStyledSwitch();
        silCard.addView(makeSwitchRow(
                s("morphe_audio_skip_silence", "Skip Silence"),
                s("morphe_audio_skip_silence_sub", "Gently skips long dead-air gaps (< -58 dB, > 1.2s)"),
                skipSilenceSwitch, checked -> {
                    AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
                    b.skipSilenceEnabled = checked;
                    applyEditingSettings(b.build(), false);
                }));
        col.addView(silCard, cardParams());

        LinearLayout normCard = makeCard();
        loudnessSwitch = makeStyledSwitch();
        normCard.addView(makeSwitchRow(
                s("morphe_audio_loudness_norm", "Loudness Normalization"),
                null, loudnessSwitch, checked -> {
                    AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
                    b.loudnessNormEnabled = checked;
                    applyEditingSettings(b.build(), false);
                    lufsSlider.setEnabled(checked);
                }));
        lufsSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_target_lufs", "Target LUFS"), -24f, -6f, 0.5f, -14f, false,
                v -> String.format(Locale.ROOT, "%.1f LUFS", v));
        lufsSlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.targetLufs = val;
            applyEditingSettings(b.build(), false);
        });
        normCard.addView(lufsSlider, sliderLp(6));
        col.addView(normCard, cardParams());

        // ---- Card: A-B Loop (saved per-track only, never globally) ----
        LinearLayout abCard = makeCard();
        abLoopSwitch = makeStyledSwitch();
        abCard.addView(makeSwitchRow(
                s("morphe_audio_ab_loop", "A-B Loop"),
                s("morphe_audio_ab_loop_sub", "Saved per track only (not global)"),
                abLoopSwitch, checked -> {
                    if (isRemoteTrack) {
                        AudioSettingsSnapshot.Builder b = draftSettings.toBuilder();
                        b.abLoopEnabled = checked;
                        draftSettings = b.build();
                        syncAbLoopUi(draftSettings);
                    } else {
                        AbLoopController.setEnabled(checked);
                    }
                }));

        abPointsRow = new LinearLayout(activity);
        abPointsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams aprLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aprLp.topMargin = dp(8);
        aprLp.bottomMargin = dp(6);

        abPointAChip = makeAbPointChip("A", true);
        abPointBChip = makeAbPointChip("B", false);

        LinearLayout.LayoutParams lpA = new LinearLayout.LayoutParams(0, dp(40), 1f);
        lpA.rightMargin = dp(5);
        LinearLayout.LayoutParams lpB = new LinearLayout.LayoutParams(0, dp(40), 1f);
        lpB.leftMargin = dp(5);
        abPointsRow.addView(abPointAChip, lpA);
        abPointsRow.addView(abPointBChip, lpB);
        abCard.addView(abPointsRow, aprLp);

        abLoopOnlySwitch = makeStyledSwitch();
abLoopOnlyRow = makeSwitchRow(
        s("morphe_audio_ab_only", "Play only A–B"),
        s("morphe_audio_ab_only_sub", "Skip the rest of the track and dim it on waveform"),
        abLoopOnlySwitch, checked -> {
            if (isRemoteTrack) {
                AudioSettingsSnapshot.Builder b = draftSettings.toBuilder();
                b.abLoopOnly = checked;
                if (checked && b.abPasses == 0) b.abPasses = 1;
                draftSettings = b.build();
                syncAbLoopUi(draftSettings);
            } else {
                AbLoopController.setLoopOnly(checked);
            }
        });
abCard.addView(abLoopOnlyRow);

        abCrossfadeSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_ab_crossfade", "Loop Crossfade"), 0f, 5f, 0.5f, 0f, false,
                v -> v < 0.05f ? offLabel : String.format(Locale.ROOT, "%.1f s", v));
        abCrossfadeSlider.setListener(val -> {
            if (syncingUi) return;
            if (isRemoteTrack) {
                AudioSettingsSnapshot.Builder b = draftSettings.toBuilder();
                b.abCrossfadeSec = val;
                draftSettings = b.build();
            } else {
                AbLoopController.setCrossfadeSec(val);
            }
        });
        abCard.addView(abCrossfadeSlider, sliderLp(6));

        final String skipLabel = s("morphe_audio_ab_skip", "Skip");
        abPassesSlider = new SleekSliderView(activity, dark,
                s("morphe_audio_ab_passes", "Passes"), 0f, 21f, 1f, 21f, false, v -> {
            int iv = Math.round(v);
            if (iv == 0) return skipLabel;
            if (iv >= 21) return "∞";
            return iv + "×";
        });
        abPassesSlider.setListener(val -> {
            if (syncingUi) return;
            int iv = Math.round(val);
            AudioSettingsSnapshot cur = getEditingSettings();
            if (cur.abLoopOnly && iv == 0) {
                iv = 1;
                abPassesSlider.setValue(1f);
            }
            int mapped = iv >= 21 ? AudioSettingsSnapshot.AB_PASSES_INFINITE : iv;
            if (isRemoteTrack) {
                AudioSettingsSnapshot.Builder b = draftSettings.toBuilder();
                b.abPasses = mapped;
                draftSettings = b.build();
            } else {
                AbLoopController.setPasses(mapped);
            }
        });
        abCard.addView(abPassesSlider, sliderLp(6));
        col.addView(abCard, cardParams());

        LinearLayout enhCard = makeCard();
        enhanceMasterSwitch = makeStyledSwitch();
        enhCard.addView(makeSwitchRow(
                s("morphe_audio_enhancement", "Audio Enhancement"),
                null, enhanceMasterSwitch, checked -> {
                    AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
                    b.enhancementEnabled = checked;
                    applyEditingSettings(b.build(), false);
                    updateEnhancementEnabledUi(checked);
                }));

        enhanceIntensitySlider = new SleekSliderView(activity, dark,
                s("morphe_audio_intensity", "Intensity"), 0f, 1f, 0.01f, 0.5f, false,
                v -> Math.round(v * 100f) + "%");
        enhanceIntensitySlider.setListener(val -> {
            if (syncingUi) return;
            AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
            b.enhancementIntensity = val;
            applyEditingSettings(b.build(), false);
        });
        enhCard.addView(enhanceIntensitySlider, sliderLp(6));

        exciterSwitch = makeStyledSwitch();
        exciterRow = makeSwitchRow(
                s("morphe_audio_exciter", "1. Harmonic Exciter"),
                s("morphe_audio_exciter_sub", "High-frequency harmonic generation"),
                exciterSwitch, checked -> {
                    AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
                    b.exciterEnabled = checked;
                    applyEditingSettings(b.build(), false);
                });
        enhCard.addView(exciterRow);

        transientSwitch = makeStyledSwitch();
        transientRow = makeSwitchRow(
                s("morphe_audio_transient", "2. Transient Shaper"),
                s("morphe_audio_transient_sub", "Attack and transient punch shaping"),
                transientSwitch, checked -> {
                    AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
                    b.transientShaperEnabled = checked;
                    applyEditingSettings(b.build(), false);
                });
        enhCard.addView(transientRow);

        midSideSwitch = makeStyledSwitch();
        midSideRow = makeSwitchRow(
                s("morphe_audio_mid_side", "3. Mid/Side Processing"),
                s("morphe_audio_mid_side_sub", "Stereo widening with mono bass anchor"),
                midSideSwitch, checked -> {
                    AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
                    b.midSideEnabled = checked;
                    applyEditingSettings(b.build(), false);
                });
        enhCard.addView(midSideRow);

        softKneeSwitch = makeStyledSwitch();
        softKneeRow = makeSwitchRow(
                s("morphe_audio_soft_knee", "4. Soft-Knee Limiter"),
                s("morphe_audio_soft_knee_sub", "Final soft-knee peak protection"),
                softKneeSwitch, checked -> {
                    AudioSettingsSnapshot.Builder b = getEditingSettings().toBuilder();
                    b.softKneeLimiterEnabled = checked;
                    applyEditingSettings(b.build(), false);
                });
        enhCard.addView(softKneeRow);
        col.addView(enhCard, cardParams());

        TextView resetAllBtn = makeText(s("morphe_audio_reset_all", "Reset All"), 14, 0xFFFF5252, true);
        resetAllBtn.setGravity(Gravity.CENTER);
        resetAllBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable resetBg = rounded(dark ? 0x1CFF5252 : 0x14FF5252, 14);
        resetBg.setStroke(dp(1), 0x55FF5252);
        resetAllBtn.setBackground(resetBg);
        resetAllBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            confirmAction(
                    s("morphe_audio_reset_title", "Reset all settings?"),
                    s("morphe_audio_reset_msg",
                            "All EQ, Speed & Pitch, Effects, and Global profile settings will revert to defaults."),
                    () -> {
                        AudioSettingsSnapshot def = AudioSettingsSnapshot.defaults();
                        applyEditingSettings(def,true);
                        syncUiFromSnapshot(def, true);
                        toast(s("morphe_audio_reset_toast", "All settings reset"));
                    }
            );
        });
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resetLp.topMargin = dp(4);
        resetLp.bottomMargin = dp(12);
        col.addView(resetAllBtn, resetLp);

        return col;
    }

    // ---------------- UI Sync Helpers ----------------

    private void syncUiFromSnapshot(AudioSettingsSnapshot s, boolean rebuildCarousel) {
        if (s == null) return;
        syncingUi = true;
        try {
            boolean flat = isFlatEq(s);
            boolean matched = (s.selectedPresetId != null && !s.selectedPresetId.isEmpty()) || flat;
            if (rebuildCarousel) {
                String presetToCenter = (s.selectedPresetId != null && !s.selectedPresetId.isEmpty())
                        ? s.selectedPresetId
                        : (flat ? "flat" : "");
                presetCarousel.setPresets(AudioProfileStore.getPresets(), presetToCenter);
            }
            presetCarousel.setPresetMatched(matched);

            eqGraph.setAdjacentBands(s.adjacentBands);
            eqGraph.setBands(s.eqBandsDb);
            adjacentSwitch.setChecked(s.adjacentBands);
            preampSlider.setValue(s.preampDb);
            bassBoostSlider.setValue(s.bassBoostDb);

            compSwitch.setChecked(s.compressorEnabled);
            compThreshKnob.setValue(s.compThresholdDb);
            compRatioKnob.setValue(s.compRatio);
            compMakeupKnob.setValue(s.compMakeupDb);
            updateCompressorEnabledUi(s.compressorEnabled);

            limiterSwitch.setChecked(s.limiterEnabled);
            limiterCeilingSlider.setValue(s.limiterCeilingDb);
            limiterCeilingSlider.setEnabled(s.limiterEnabled);

            speedPitchView.setState(s.speed, s.pitch, s.speedPitchLinked);
            refreshLinkButton(s.speedPitchLinked);

            balanceSlider.setValue(s.balance);
            widthSlider.setValue(s.stereoWidth);
            monoSwitch.setChecked(s.mono);
            reverbSlider.setValue(s.reverbWet);
            roomSizeSlider.setValue(s.roomSize);
            roomSizeSlider.setEnabled(s.reverbWet > 0.005f);
            updateRoomVisualizer(s);

            crossfadeSlider.setValue(s.crossfadeSeconds);
            manualCrossfadeSlider.setValue(s.manualCrossfadeSeconds);
            seamlessTransitionSwitch.setChecked(s.seamlessTransitionEnabled);
            skipSilenceSwitch.setChecked(s.skipSilenceEnabled);
            loudnessSwitch.setChecked(s.loudnessNormEnabled);
            lufsSlider.setValue(s.targetLufs);
            lufsSlider.setEnabled(s.loudnessNormEnabled);
            syncAbLoopUi(s);

            enhanceMasterSwitch.setChecked(s.enhancementEnabled);
            enhanceIntensitySlider.setValue(s.enhancementIntensity);
            exciterSwitch.setChecked(s.exciterEnabled);
            transientSwitch.setChecked(s.transientShaperEnabled);
            midSideSwitch.setChecked(s.midSideEnabled);
            softKneeSwitch.setChecked(s.softKneeLimiterEnabled);
            updateEnhancementEnabledUi(s.enhancementEnabled);

            refreshHeaderStatus();
        } finally {
            syncingUi = false;
        }
    }

    private static boolean isFlatEq(AudioSettingsSnapshot s) {
        if (Math.abs(s.preampDb) > 0.05f || s.bassBoostDb > 0.05f) return false;
        for (float v : s.eqBandsDb) {
            if (Math.abs(v) > 0.05f) return false;
        }
        return true;
    }

    private void updateRoomVisualizer(AudioSettingsSnapshot s) {
        if (roomVisualizer != null && s != null) {
            roomVisualizer.updateState(s.roomSize, s.reverbWet, s.stereoWidth, s.balance, s.mono);
        }
    }

    private void refreshHeaderStatus() {
        boolean hasTrack = trackOnly;
        saveTrackButton.setText(removeProfile ? (vi()?"Xóa hồ sơ":"Remove profile") :
                trackOnly ? (vi()?"Bài này":"This track") : (vi()?"Tất cả bài":"All tracks"));
        GradientDrawable saveBg = rounded(hasTrack ? (blendArgb(bgCard, ACCENT, .12f)) : bgButton, 18);
        saveBg.setStroke(dp(1), hasTrack ? ((ACCENT & 0xffffff) | 0xB8000000) : btnStroke);
        saveTrackButton.setBackground(saveBg);
        saveTrackButton.setTextColor(hasTrack ? ACCENT_TEXT : textPrimary);
        if (abHoldButton != null) {
            abHoldButton.invalidate();
        }
    }

    private void refreshLinkButton(boolean linked) {
        linkButton.setText(linked ? linkedLabel : unlinkedLabel);
        GradientDrawable bg = rounded(linked ? (blendArgb(bgCard, ACCENT, .12f)) : bgButton, 16);
        bg.setStroke(dp(1), linked ? ((ACCENT & 0xffffff) | 0xB8000000) : btnStroke);
        linkButton.setBackground(bg);
        linkButton.setTextColor(linked ? ACCENT_TEXT : textPrimary);
    }

    private void updateCompressorEnabledUi(boolean enabled) {
        compThreshKnob.setEnabled(enabled);
        compRatioKnob.setEnabled(enabled);
        compMakeupKnob.setEnabled(enabled);
    }

    private void updateEnhancementEnabledUi(boolean enabled) {
        enhanceIntensitySlider.setEnabled(enabled);
        float rowAlpha = enabled ? 1.0f : 0.40f;
        exciterSwitch.setEnabled(enabled);
        transientSwitch.setEnabled(enabled);
        midSideSwitch.setEnabled(enabled);
        softKneeSwitch.setEnabled(enabled);
        if (exciterRow != null) exciterRow.setAlpha(rowAlpha);
        if (transientRow != null) transientRow.setAlpha(rowAlpha);
        if (midSideRow != null) midSideRow.setAlpha(rowAlpha);
        if (softKneeRow != null) softKneeRow.setAlpha(rowAlpha);
    }

    // ---------------- Interactive Lens Tab Pill ----------------

    private final class FloatingTabPillView extends FrameLayout {
        private final float touchSlop;
        private VelocityTracker vt;
        private float downX, downY;
        private float startLensPos;
        private boolean grabInsideLens;
        private boolean draggingLens;
        private int lastTickTab;

        FloatingTabPillView(Context context) {
            super(context);
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            setHapticFeedbackEnabled(true);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            return true;
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int w = Math.max(1, getWidth());
            float cellW = w / 3f;

            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (lensSettleAnim != null) {
                        lensSettleAnim.cancel();
                        lensSettleAnim = null;
                    }
                    downX = ev.getX();
                    downY = ev.getY();
                    startLensPos = currentLensPos;
                    draggingLens = false;
                    float lensCenterPx = (startLensPos + 0.5f) * cellW;
                    grabInsideLens = Math.abs(downX - lensCenterPx) <= cellW * 0.62f;
                    lastTickTab = Math.max(0, Math.min(2, Math.round(currentLensPos)));
                    initVt(ev);
                    return true;

                case MotionEvent.ACTION_MOVE:
                    initVt(ev);
                    vt.addMovement(ev);
                    float dx = ev.getX() - downX;
                    float dy = ev.getY() - downY;

                    if (!draggingLens && Math.abs(dx) > touchSlop * 0.65f && Math.abs(dx) >= Math.abs(dy)) {
                        draggingLens = true;
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    }

                    if (draggingLens) {
                        float rawPos = grabInsideLens
                                ? (startLensPos + dx / cellW)
                                : ((ev.getX() / cellW) - 0.5f);
                        float elasticPos = rawPos;
                        if (rawPos < 0f) elasticPos = rawPos * 0.25f;
                        else if (rawPos > 2f) elasticPos = 2f + (rawPos - 2f) * 0.25f;

                        applyVisualTabProgress(elasticPos, true, 1.10f, 1.16f);

                        int nearest = Math.max(0, Math.min(2, Math.round(elasticPos)));
                        if (nearest != lastTickTab) {
                            lastTickTab = nearest;
                            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        }
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                    if (draggingLens) {
                        vt.computeCurrentVelocity(1000);
                        float vx = vt.getXVelocity();
                        recycleVt();
                        draggingLens = false;
                        float bias = vx > 420f * density ? 0.36f : (vx < -420f * density ? -0.36f : 0f);
                        int target = Math.max(0, Math.min(2, Math.round(currentLensPos + bias)));
                        animateToTab(target, true);
                    } else {
                        recycleVt();
                        int tapped = Math.max(0, Math.min(2, (int) (ev.getX() / Math.max(1f, cellW))));
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        animateToTab(tapped, true);
                    }
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    recycleVt();
                    if (draggingLens) {
                        draggingLens = false;
                        int target = Math.max(0, Math.min(2, Math.round(currentLensPos)));
                        animateToTab(target, true);
                    }
                    return true;

                default:
                    return true;
            }
        }

        private void initVt(MotionEvent ev) {
            if (vt == null) {
                vt = VelocityTracker.obtain();
                vt.addMovement(ev);
            }
        }

        private void recycleVt() {
            if (vt != null) {
                vt.recycle();
                vt = null;
            }
        }
    }

    // ---------------- Draggable Header ----------------

    private final class DraggableHeaderLayout extends LinearLayout {
        private final float touchSlop;
        private VelocityTracker vt;
        private float downRawY;
        private boolean dragging;

        DraggableHeaderLayout(Context context) {
            super(context);
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downRawY = ev.getRawY();
                    dragging = false;
                    initVt(ev);
                    return false;
                case MotionEvent.ACTION_MOVE:
                    float dy = ev.getRawY() - downRawY;
                    if (!dragging && dy > touchSlop) {
                        dragging = true;
                        return true;
                    }
                    return false;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    recycleVt();
                    dragging = false;
                    return false;
                default:
                    return false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            initVt(ev);
            vt.addMovement(ev);
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downRawY = ev.getRawY();
                    dragging = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dy = ev.getRawY() - downRawY;
                    if (!dragging && dy > touchSlop) {
                        dragging = true;
                    }
                    if (dragging) {
                        sheetRoot.setTranslationY(Math.max(0f, dy));
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    vt.computeCurrentVelocity(1000);
                    float vy = vt.getYVelocity();
                    recycleVt();
                    float dyEnd = ev.getRawY() - downRawY;
                    if (dragging && ev.getActionMasked() == MotionEvent.ACTION_UP
                            && (dyEnd > dp(90) || vy > 650f * density)) {
                        requestClose();
                    } else if (dragging) {
                        sheetRoot.animate().translationY(0f).setDuration(200L)
                                .setInterpolator(new OvershootInterpolator(0.75f)).start();
                    }
                    dragging = false;
                    return true;
                default:
                    return super.onTouchEvent(ev);
            }
        }

        private void initVt(MotionEvent ev) {
            if (vt == null) {
                vt = VelocityTracker.obtain();
                vt.addMovement(ev);
            }
        }

        private void recycleVt() {
            if (vt != null) {
                vt.recycle();
                vt = null;
            }
        }
    }

    // ---------------- Crisp Vector Top Bar Buttons ----------------

    private final class CircleVectorButton extends View {
        private final boolean isCheck;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path checkPath = new Path();

        CircleVectorButton(Context context, boolean isCheck, int iconColor, int bgColor, int strokeColor) {
            super(context);
            this.isCheck = isCheck;
            bgPaint.setStyle(Paint.Style.FILL);
            bgPaint.setColor(bgColor);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(1.0f * density);
            borderPaint.setColor(strokeColor);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);
            iconPaint.setStrokeWidth((isCheck ? 2.35f : 2.0f) * density);
            iconPaint.setColor(iconColor);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    animate().scaleX(0.90f).scaleY(0.90f).setDuration(80L).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    animate().scaleX(1.0f).scaleY(1.0f).setDuration(140L)
                            .setInterpolator(new OvershootInterpolator(1.2f)).start();
                    break;
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float rBg = Math.min(cx, cy) - 0.5f * density;
            canvas.drawCircle(cx, cy, rBg, bgPaint);
            canvas.drawCircle(cx, cy, rBg, borderPaint);

            if (isCheck) {
                float s = 14f * density;
                checkPath.reset();
                checkPath.moveTo(cx - 0.36f * s, cy + 0.03f * s);
                checkPath.lineTo(cx - 0.08f * s, cy + 0.30f * s);
                checkPath.lineTo(cx + 0.38f * s, cy - 0.25f * s);
                canvas.drawPath(checkPath, iconPaint);
            } else {
                float d = 4.9f * density;
                canvas.drawLine(cx - d, cy - d, cx + d, cy + d, iconPaint);
                canvas.drawLine(cx - d, cy + d, cx + d, cy - d, iconPaint);
            }
        }
    }

    // ---------------- A/B Hold Button ----------------

    private final class AbHoldButton extends View {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF boxRect = new RectF();
        private final RectF iconRect = new RectF();
        private final RectF leftHalfRect = new RectF();
        private boolean origActive;

        AbHoldButton(Context context) {
            super(context);
            bgPaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(1.1f * density);
            iconStrokePaint.setStyle(Paint.Style.STROKE);
            iconStrokePaint.setStrokeWidth(1.5f * density);
            iconFillPaint.setStyle(Paint.Style.FILL);
            setHapticFeedbackEnabled(true);
            setContentDescription("A/B Original hold");
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            boxRect.set(0.5f * density, 0.5f * density, w - 0.5f * density, h - 0.5f * density);
            float rad = h * 0.5f;

            bgPaint.setColor(origActive ? ACCENT : bgButton);
            borderPaint.setColor(origActive ? ACCENT : btnStroke);
            canvas.drawRoundRect(boxRect, rad, rad, bgPaint);
            canvas.drawRoundRect(boxRect, rad, rad, borderPaint);

            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float iw = 16f * density;
            float ih = 13f * density;
            iconRect.set(cx - iw * 0.5f, cy - ih * 0.5f, cx + iw * 0.5f, cy + ih * 0.5f);

            int fg = origActive ? Color.WHITE : textPrimary;
            iconStrokePaint.setColor(fg);
            iconFillPaint.setColor(fg);

            canvas.save();
            canvas.clipRect(iconRect.left, iconRect.top, cx, iconRect.bottom);
            leftHalfRect.set(iconRect);
            canvas.drawRoundRect(leftHalfRect, 2.5f * density, 2.5f * density, iconFillPaint);
            canvas.restore();

            canvas.drawRoundRect(iconRect, 2.5f * density, 2.5f * density, iconStrokePaint);
            canvas.drawLine(cx, iconRect.top - 2.2f * density, cx, iconRect.bottom + 2.2f * density, iconStrokePaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    origActive = true;
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    AudioProfileStore.setAbBypass(true);
                    invalidate();
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (origActive) {
                        origActive = false;
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        AudioProfileStore.setAbBypass(false);
                        invalidate();
                    }
                    return true;

                default:
                    return true;
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            if (origActive) {
                origActive = false;
                AudioProfileStore.setAbBypass(false);
            }
            super.onDetachedFromWindow();
        }
    }

    // ---------------- Swipeable Tab Pager ----------------

    private final class TabPagerContainer extends FrameLayout {
        private final float touchSlop;
        private final Rect tmpRect = new Rect();
        private final int[] tmpLoc = new int[2];

        private VelocityTracker velocityTracker;
        private float downX, downY, dragStartX;
        private boolean blockSwipe;
        private boolean dragging;

        TabPagerContainer(Context context) {
            super(context);
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                dragging = false;
                downX = ev.getX();
                downY = ev.getY();
                blockSwipe = isNearInteractiveControl(tabPages[activeTab], ev.getRawX(), ev.getRawY());
                return false;
            }
            if (blockSwipe) return false;

            if (action == MotionEvent.ACTION_MOVE) {
                float dx = ev.getX() - downX;
                float dy = ev.getY() - downY;
                if (Math.abs(dx) > touchSlop * 1.4f && Math.abs(dx) > Math.abs(dy) * 1.35f) {
                    if ((dx > 0 && activeTab > 0) || (dx < 0 && activeTab < 2)) {
                        if (lensSettleAnim != null) {
                            lensSettleAnim.cancel();
                            lensSettleAnim = null;
                        }
                        dragging = true;
                        dragStartX = ev.getX();
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                        initVelocity(ev);
                        return true;
                    }
                }
            }
            return false;
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (!dragging) return super.onTouchEvent(ev);
            initVelocity(ev);
            velocityTracker.addMovement(ev);

            int w = Math.max(1, getWidth());
            float dx = ev.getX() - dragStartX;
            if ((activeTab == 0 && dx > 0) || (activeTab == 2 && dx < 0)) {
                dx *= 0.25f;
            }

            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_MOVE: {
                    float posF = activeTab - (dx / w);
                    float stretch = Math.min(1f, Math.abs(dx) / (w * 0.5f));
                    applyVisualTabProgress(posF, true, 1.0f + 0.08f * stretch, 1.0f - 0.06f * stretch);
                    return true;
                }

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    velocityTracker.computeCurrentVelocity(1000);
                    float vx = velocityTracker.getXVelocity();
                    recycleVelocity();
                    dragging = false;

                    int target = activeTab;
                    if (ev.getActionMasked() == MotionEvent.ACTION_UP) {
                        if (dx > w * 0.22f || vx > 500f * density) target = Math.max(0, activeTab - 1);
                        else if (dx < -w * 0.22f || vx < -500f * density) target = Math.min(2, activeTab + 1);
                    }
                    if (target != activeTab) {
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    }
                    animateToTab(target, true);
                    return true;
                }
                default:
                    return true;
            }
        }

        private boolean isNearInteractiveControl(View root, float rawX, float rawY) {
            if (root == null || root.getVisibility() != View.VISIBLE) return false;

            boolean isInteractive = (root instanceof EqualizerGraphView)
                    || (root instanceof PresetCarouselView)
                    || (root instanceof SpeedPitchDualSliderView)
                    || (root instanceof SleekSliderView)
                    || (root instanceof RotaryKnobView)
                    || (root instanceof Switch);

            if (isInteractive) {
                root.getLocationOnScreen(tmpLoc);
                int pad = dp(14);
                tmpRect.set(
                        tmpLoc[0] - pad,
                        tmpLoc[1] - pad,
                        tmpLoc[0] + root.getWidth() + pad,
                        tmpLoc[1] + root.getHeight() + pad
                );
                if (tmpRect.contains(Math.round(rawX), Math.round(rawY))) {
                    return true;
                }
            }

            if (root instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) root;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    if (isNearInteractiveControl(vg.getChildAt(i), rawX, rawY)) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void initVelocity(MotionEvent ev) {
            if (velocityTracker == null) {
                velocityTracker = VelocityTracker.obtain();
                velocityTracker.addMovement(ev);
            }
        }

        private void recycleVelocity() {
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
        }
    }

    // ---------------- Dialogs & Animations ----------------

    private void promptAddPreset() {
        final EditText input = new EditText(activity);
        input.setHint(s("morphe_audio_preset_name_hint", "Preset name"));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setSingleLine(true);
        input.setTextColor(dark ? Color.WHITE : Color.BLACK);
        input.setHintTextColor(dark ? 0x88FFFFFF : 0x88000000);

        FrameLayout wrap = new FrameLayout(activity);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(20);
        lp.rightMargin = dp(20);
        lp.topMargin = dp(8);
        wrap.addView(input, lp);

        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        AlertDialog dlg = new AlertDialog.Builder(activity, theme)
                .setTitle(s("morphe_audio_preset_new_title", "New EQ Preset"))
                .setView(wrap)
                .setNegativeButton(s("morphe_audio_btn_cancel", "Cancel"), null)
                .setPositiveButton(s("morphe_audio_btn_save", "Save"), (d, w) -> {
                    String name = input.getText() != null ? input.getText().toString().trim() : "";
                    if (name.isEmpty()) {
                        toast(s("morphe_audio_preset_enter_name", "Enter a preset name"));
                        return;
                    }
                    AudioProfileStore.EqPreset created = AudioProfileStore.addPresetFromCurrent(name);
                    if (created != null) {
                        presetCarousel.setPresets(AudioProfileStore.getPresets(), created.id);
                    }
                })
                .create();
        dlg.setOnShowListener(di -> styleAlertButtons(dlg));
        dlg.show();
    }

    private void confirmAction(String title, String message, Runnable onConfirm) {
        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        AlertDialog dlg = new AlertDialog.Builder(activity, theme)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(s("morphe_audio_btn_cancel", "Cancel"), null)
                .setPositiveButton(s("morphe_audio_btn_confirm", "Confirm"), (d, w) -> onConfirm.run())
                .create();
        dlg.setOnShowListener(di -> styleAlertButtons(dlg));
        dlg.show();
    }

    private void styleAlertButtons(AlertDialog dlg) {
        if (!dark) return;
        if (dlg.getButton(AlertDialog.BUTTON_POSITIVE) != null) {
            dlg.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(0xFFFFFFFF);
        }
        if (dlg.getButton(AlertDialog.BUTTON_NEGATIVE) != null) {
            dlg.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(0xCCFFFFFF);
        }
    }

    private void dismissAnimated() {
        if (closePage!=null) { closePage.run(); return; }
        if (dialog == null || !dialog.isShowing()) return;
        sheetRoot.animate()
                .translationY(dp(280))
                .alpha(0f)
                .setDuration(180L)
                .withEndAction(() -> {
                    if (dialog != null && dialog.isShowing()) dialog.dismiss();
                })
                .start();
    }

    // ---------------- View Helpers ----------------

    private Switch makeStyledSwitch() {
        Switch sw = new Switch(activity);
        int[][] states = {{android.R.attr.state_checked}, {}};
        sw.setThumbTintList(new ColorStateList(states, new int[]{ACCENT, dark ? 0xFFBBBBCC : 0xFFFFFFFF}));
        sw.setTrackTintList(new ColorStateList(states, new int[]{((ACCENT & 0xffffff) | 0x77000000), dark ? 0x33FFFFFF : 0x33000000}));
        return sw;
    }

    private ScrollView wrapScroll(View child, boolean fillViewport) {
        ScrollView sv = new ScrollView(activity);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.setVerticalScrollBarEnabled(false);
        sv.setFillViewport(fillViewport);
        sv.setClipToPadding(false);
        sv.setPadding(0, dp(112), 0, dp(4));
        sv.addView(child, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                fillViewport ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    private LinearLayout makeTabContainer() {
        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(14), dp(8), dp(14), dp(14));
        return col;
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable d = new GradientDrawable();
        d.setColor(bgCard);
        d.setCornerRadius(dp(16));
        d.setStroke(dp(1), cardStroke);
        card.setBackground(d);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        return card;
    }

    private LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        return lp;
    }

    private LinearLayout.LayoutParams sliderLp(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topDp);
        return lp;
    }

    private interface ToggleCallback {
        void onChanged(boolean checked);
    }

    private LinearLayout makeSwitchRow(String title, String subtitle, Switch sw, ToggleCallback cb) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(6), dp(2), dp(4));

        LinearLayout txtCol = new LinearLayout(activity);
        txtCol.setOrientation(LinearLayout.VERTICAL);
        txtCol.addView(makeText(title, 13, textPrimary, true));
        if (subtitle != null && !subtitle.isEmpty()) {
            txtCol.addView(makeText(subtitle, 11, textSecondary, false));
        }
        row.addView(txtCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        sw.setOnCheckedChangeListener((btn, checked) -> {
            if (syncingUi) return;
            btn.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            cb.onChanged(checked);
        });
        row.addView(sw);
        return row;
    }

    private TextView makeText(String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private int dp(float v) {
        return (int) (v * density + 0.5f);
    }

    private void toast(String msg) {
        Toast.makeText(app, msg, Toast.LENGTH_SHORT).show();
    }

    private static boolean isDarkTheme(Context context) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.colorBackground, tv, true)
                && tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            int c = tv.data;
            double lum = 0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c);
            return lum < 128;
        }
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static final class DismissWithActivity implements Application.ActivityLifecycleCallbacks {
        private final WeakReference<Activity> target;
        private final WeakReference<Dialog> dialog;

        DismissWithActivity(Activity activity, Dialog dialog) {
            this.target = new WeakReference<>(activity);
            this.dialog = new WeakReference<>(dialog);
        }

        @Override public void onActivityDestroyed(Activity a) {
            if (target.get() != a) return;
            Dialog d = dialog.get();
            if (d != null && d.isShowing()) d.dismiss();
        }

        @Override public void onActivityCreated(Activity a, Bundle b) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityResumed(Activity a) {}
        @Override public void onActivityPaused(Activity a) {}
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    }

    private TextView makeAbPointChip(String label, boolean isA) {
        TextView tv = makeText(label + "  --:--.--", 12.5f, textPrimary, true);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(8), dp(8), dp(8), dp(8));
        GradientDrawable bg = rounded(bgButton, 12);
        bg.setStroke(dp(1), btnStroke);
        tv.setBackground(bg);
        tv.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            openAbPointEditor(isA);
        });
        tv.setOnLongClickListener(v -> {
            if (isRemoteTrack) return false;
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            long now = getCurrentPlaybackMs();
            if (isA) AbLoopController.setPointA(now);
            else AbLoopController.setPointB(now);
            return true;
        });
        return tv;
    }

    private void syncAbLoopUi(AudioSettingsSnapshot s) {
        if (s == null || abLoopSwitch == null) return;
        boolean prev = syncingUi;
        syncingUi = true;
        try {
            abLoopSwitch.setChecked(s.abLoopEnabled);
            abPointAChip.setText("A  " + (s.abPointAMs >= 0L ? formatAbTime(s.abPointAMs) : "--:--.--"));
            abPointBChip.setText("B  " + (s.abPointBMs >= 0L ? formatAbTime(s.abPointBMs) : "--:--.--"));

            GradientDrawable bgA = rounded(s.abPointAMs >= 0L ? (blendArgb(bgCard, ACCENT, .12f)) : bgButton, 12);
            bgA.setStroke(dp(1), s.abPointAMs >= 0L ? ((ACCENT & 0xffffff) | 0xB8000000) : btnStroke);
            abPointAChip.setBackground(bgA);
            abPointAChip.setTextColor(s.abPointAMs >= 0L ? ACCENT_TEXT : textPrimary);

            GradientDrawable bgB = rounded(s.abPointBMs >= 0L ? (blendArgb(bgCard, ACCENT, .12f)) : bgButton, 12);
            bgB.setStroke(dp(1), s.abPointBMs >= 0L ? ((ACCENT & 0xffffff) | 0xB8000000) : btnStroke);
            abPointBChip.setBackground(bgB);
            abPointBChip.setTextColor(s.abPointBMs >= 0L ? ACCENT_TEXT : textPrimary);

            abLoopOnlySwitch.setChecked(s.abLoopOnly);
            abCrossfadeSlider.setValue(s.abCrossfadeSec);
            int sliderPasses = s.abPasses == AudioSettingsSnapshot.AB_PASSES_INFINITE ? 21 : s.abPasses;
            abPassesSlider.setValue(sliderPasses);
            boolean on = s.abLoopEnabled;
            float rowAlpha = on ? 1.0f : 0.40f;
            if (abPointsRow != null) abPointsRow.setAlpha(rowAlpha);
            if (abLoopOnlyRow != null) abLoopOnlyRow.setAlpha(rowAlpha);
            abPointAChip.setEnabled(on);
            abPointBChip.setEnabled(on);
            abLoopOnlySwitch.setEnabled(on);
            abCrossfadeSlider.setEnabled(on);
            abPassesSlider.setEnabled(on);
        } finally {
            syncingUi = prev;
        }
    }

    private long getCurrentPlaybackMs() {
        Object base = PlaybackBridge.getActiveBaseExo();
        if (base == null) return 0L;
        Object exo = PlaybackBridge.getExoPlayerFromBase(base);
        return exo != null ? Math.max(0L, PlaybackBridge.getExoPosition(exo)) : 0L;
    }

    private void openAbPointEditor(boolean isA) {
        AudioSettingsSnapshot cur = getEditingSettings();
        long existing = isA ? cur.abPointAMs : cur.abPointBMs;

        final EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setHint("0:00.00");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_CLASS_NUMBER);
        input.setTextColor(dark ? Color.WHITE : Color.BLACK);
        input.setHintTextColor(dark ? 0x88FFFFFF : 0x88000000);
        input.setText(existing >= 0L ? formatAbTime(existing)
                : formatAbTime(isRemoteTrack ? 0L : getCurrentPlaybackMs()));
        input.setSelection(input.getText().length());

        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(20), dp(12), dp(20), dp(4));
        wrap.addView(input);

        TextView nowBtn = makeText(s("morphe_audio_ab_set_now", "Set current position"), 12.5f, ACCENT_TEXT, true);
        nowBtn.setPadding(0, dp(10), 0, dp(4));
        nowBtn.setOnClickListener(v -> {
            input.setText(formatAbTime(getCurrentPlaybackMs()));
            input.setSelection(input.getText().length());
        });
        if (!isRemoteTrack) wrap.addView(nowBtn);

        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        String title = isA
                ? s("morphe_audio_ab_edit_a", "Point A (mm:ss.cc)")
                : s("morphe_audio_ab_edit_b", "Point B (mm:ss.cc)");

        AlertDialog dlg = new AlertDialog.Builder(activity, theme)
                .setTitle(title)
                .setView(wrap)
                .setNeutralButton(s("morphe_audio_ab_clear", "Clear"), (d, w) -> {
                    if (isRemoteTrack) setDraftAbPoint(isA, -1L);
                    else if (isA) AbLoopController.clearPointA();
                    else AbLoopController.clearPointB();
                })
                .setNegativeButton(s("morphe_audio_btn_cancel", "Cancel"), null)
                .setPositiveButton(s("morphe_audio_btn_save", "Save"), (d, w) -> {
                    long parsed = parseAbTimeMs(input.getText() != null ? input.getText().toString() : "");
                    if (parsed < 0L) {
                        toast(s("morphe_audio_ab_invalid_time", "Invalid time format (use mm:ss.cc)"));
                        return;
                    }
                    if (isRemoteTrack) setDraftAbPoint(isA, parsed);
                    else if (isA) AbLoopController.setPointA(parsed);
                    else AbLoopController.setPointB(parsed);
                })
                .create();
        dlg.setOnShowListener(di -> {
            styleAlertButtons(dlg);
            if (dark && dlg.getButton(AlertDialog.BUTTON_NEUTRAL) != null) {
                dlg.getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(((ACCENT & 0xffffff) | 0xFF000000));
            }
        });
        dlg.show();
    }

    private void setDraftAbPoint(boolean isA, long ms) {
        AudioSettingsSnapshot.Builder b = draftSettings.toBuilder();
        if (isA) b.abPointAMs = ms;
        else b.abPointBMs = ms;
        draftSettings = b.build();
        syncAbLoopUi(draftSettings);
    }

    private static String formatAbTime(long ms) {
        long clamped = Math.max(0L, ms);
        long mins = clamped / 60_000L;
        long secs = (clamped % 60_000L) / 1000L;
        long cs = (clamped % 1000L) / 10L;
        return String.format(Locale.US, "%d:%02d.%02d", mins, secs, cs);
    }

    private static long parseAbTimeMs(String raw) {
        if (raw == null) return -1L;
        String t = raw.trim().replace(',', '.');
        if (t.isEmpty()) return -1L;
        try {
            if (t.contains(":")) {
                String[] parts = t.split(":");
                if (parts.length != 2) return -1L;
                long mins = Long.parseLong(parts[0].trim());
                double secs = Double.parseDouble(parts[1].trim());
                if (mins < 0 || secs < 0) return -1L;
                return Math.round((mins * 60.0 + secs) * 1000.0);
            }
            double secs = Double.parseDouble(t);
            return secs < 0 ? -1L : Math.round(secs * 1000.0);
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    static void download(Activity activity,Object urn,String title) {
        AdvancedAudioBottomSheet sheet=new AdvancedAudioBottomSheet(activity,urn,urn.toString(),title);
        android.content.SharedPreferences prefs=activity.getSharedPreferences("nql_soundcloud",0);
        String fmt=prefs.getString("saveFormat","");
        if (fmt.isEmpty()) sheet.downloadOptions(-1);
        else sheet.startDownload(new AudioExportEngine.Options(fmt.equals("Original")?null:AudioExportEngine.Format.valueOf(fmt),
                prefs.getInt("saveDepth",16),prefs.getInt("saveRate",320)));
    }

    public static void configure(Activity host,int preset) {
        new AdvancedAudioBottomSheet(host,null,null,null).downloadOptions(preset);
    }
    private void startDownload(AudioExportEngine.Options options) {
                    AudioExportEngine.TrackSnapshot snap = AudioExportEngine.captureForTargetTrack(
                            targetUrnObj,targetTrackTitle,AudioSettingsSnapshot.defaults());
                    AudioExportEngine.verifyTrackReadyAsync(activity,snap,new AudioExportEngine.PrepareCallback(){
                        public void onReady(AudioExportEngine.TrackSnapshot track,AudioExportEngine.PreparedSource source) {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            toast(vi() ? "Đã bắt đầu tải tệp" : "Download started");
                            if (options.format == null) AudioExportEngine.runOriginalExport(activity,track,source);
                            else AudioExportEngine.runConvertedExport(activity,track,source,options);
                        }
                        public void onError(String message) { toast(message); }
                    });
    }
    private void downloadOptions(int preset) {
        final AudioExportEngine.Format[] selFormat = {null};
        final int[] selBitDepth = {16};
        final int[] selBitrate = {320};

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(12), dp(18), dp(8));

        // Format selector
        root.addView(makeDialogSectionLabel(s("morphe_audio_export_format", "Format")));
        LinearLayout fmtRow = makeChipRow();
        TextView[] fmtChips = new TextView[4];
        AudioExportEngine.Format[] fmts = {null, AudioExportEngine.Format.WAV, AudioExportEngine.Format.FLAC, AudioExportEngine.Format.MP3};
        if (preset>=0) {
            selFormat[0]=fmts[preset];
            android.content.SharedPreferences settings=activity.getSharedPreferences("nql_soundcloud",0);
            selBitDepth[0]=settings.getInt("saveDepth",16);
            selBitrate[0]=settings.getInt("saveRate",320);
        }
        String[] fmtLabels = {vi()?"Bản gốc":"Original", "WAV", "FLAC", "MP3"};

        // Bit depth section (WAV: 16/24/32f, FLAC: 16/24)
        TextView depthLabel = makeDialogSectionLabel(s("morphe_audio_export_bit_depth", "Bit Depth"));
        LinearLayout.LayoutParams formatParams = new LinearLayout.LayoutParams(-1,-2);
        formatParams.topMargin = dp(10);
        root.addView(fmtRow,formatParams);
        root.addView(depthLabel);
        LinearLayout depthRow = makeChipRow();
        root.addView(depthRow);
        TextView[] depthChips = new TextView[3];
        int[] depths = {16, 24, 32};
        String[] depthLabels = {"16-bit", "24-bit", "32-bit Float"};

        // MP3 bitrate section
        TextView brLabel = makeDialogSectionLabel(s("morphe_audio_export_bitrate", "MP3 Bitrate"));
        root.addView(brLabel);
        LinearLayout brRow = makeChipRow();
        root.addView(brRow);
        TextView[] brChips = new TextView[4];
        int[] rates = {128, 192, 256, 320};

        Runnable refreshStyles = () -> {
            for (int i = 0; i < 4; i++) styleExportChip(fmtChips[i], selFormat[0] == fmts[i]);
            boolean showDepth = selFormat[0] != null && selFormat[0] != AudioExportEngine.Format.MP3;
            depthLabel.setVisibility(showDepth ? View.VISIBLE : View.GONE);
            depthRow.setVisibility(showDepth ? View.VISIBLE : View.GONE);
            if (selFormat[0] == AudioExportEngine.Format.FLAC && selBitDepth[0] == 32) {
                selBitDepth[0] = 24;
            }
            depthChips[2].setVisibility(selFormat[0] == AudioExportEngine.Format.WAV ? View.VISIBLE : View.GONE);
            for (int i = 0; i < 3; i++) styleExportChip(depthChips[i], selBitDepth[0] == depths[i]);

            boolean showBr = selFormat[0] == AudioExportEngine.Format.MP3;
            brLabel.setVisibility(showBr ? View.VISIBLE : View.GONE);
            brRow.setVisibility(showBr ? View.VISIBLE : View.GONE);
            for (int i = 0; i < 4; i++) styleExportChip(brChips[i], selBitrate[0] == rates[i]);
        };

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            fmtChips[i] = makeExportChip(fmtLabels[i], v -> {
                selFormat[0] = fmts[idx];
                refreshStyles.run();
            });
            if (i == 0) root.addView(fmtChips[i],1,new LinearLayout.LayoutParams(-1,-2));
            else fmtRow.addView(fmtChips[i], chipLp(i == 1 ? 0 : dp(6)));
        }
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            depthChips[i] = makeExportChip(depthLabels[i], v -> {
                selBitDepth[0] = depths[idx];
                refreshStyles.run();
            });
            depthRow.addView(depthChips[i], chipLp(i == 0 ? 0 : dp(6)));
        }
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            brChips[i] = makeExportChip(rates[i] + "k", v -> {
                selBitrate[0] = rates[idx];
                refreshStyles.run();
            });
            brRow.addView(brChips[i], chipLp(i == 0 ? 0 : dp(5)));
        }
        refreshStyles.run();

        Dialog dlg = new Dialog(activity,android.R.style.Theme_Material_Dialog);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        root.addView(makeText(vi()?"Tải tệp":"Download file",20,textPrimary,true),0);
        LinearLayout actions=makeChipRow();
        LinearLayout.LayoutParams actionsLp=new LinearLayout.LayoutParams(-1,-2);
        actionsLp.setMargins(0,dp(22),0,dp(10));
        root.addView(actions,actionsLp);
        TextView cancel=makeExportChip(vi()?"Hủy":"Cancel",v->dlg.dismiss());
        styleExportChip(cancel,false);
        actions.addView(cancel,chipLp(0));
        TextView save=makeExportChip(vi()?"Lưu":"Save",v->{
                    dlg.dismiss();
                    AudioExportEngine.Options options = new AudioExportEngine.Options(
                            selFormat[0],selBitDepth[0],selBitrate[0]);
                    if (preset>=0) {
                        activity.getSharedPreferences("nql_soundcloud",0).edit()
                            .putString("saveFormat",options.format==null?"Original":options.format.name())
                            .putInt("saveDepth",options.bitDepth).putInt("saveRate",options.mp3BitrateKbps).apply();
                        activity.recreate();
                    } else startDownload(options);
        });
        styleExportChip(save,true);
        actions.addView(save,chipLp(dp(12)));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(root);
        dlg.setContentView(scroll);
        dlg.setCanceledOnTouchOutside(true);
        Window win = dlg.getWindow();
        win.setBackgroundDrawable(rounded(bgSurface,22));
        dlg.show();
        int width=activity.getResources().getDisplayMetrics().widthPixels;
        win.setLayout(Math.min(dp(440),width-dp(36)),ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private TextView makeDialogSectionLabel(String title) {
        TextView tv = makeText(title, 12.5f, textPrimary, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        lp.bottomMargin = dp(6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private LinearLayout makeChipRow() {
        LinearLayout r = new LinearLayout(activity);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }

    private TextView makeExportChip(String label, View.OnClickListener l) {
        TextView tv = makeText(label, 12f, textPrimary, true);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(4),dp(10),dp(4),dp(10));
        tv.setMinHeight(dp(46));
        tv.setOnClickListener(l);
        return tv;
    }

    private LinearLayout.LayoutParams chipLp(int leftMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = leftMarginPx;
        return lp;
    }

    private void styleExportChip(TextView chip, boolean selected) {
        GradientDrawable bg = rounded(selected ? ACCENT : bgButton, 12);
        bg.setStroke(dp(1), selected ? ((ACCENT & 0xffffff) | 0xB8000000) : btnStroke);
        chip.setBackground(bg);
        chip.setSelected(selected);
        chip.setTextColor(selected ? (Color.luminance(ACCENT)>.18 ? Color.BLACK : Color.WHITE) : textPrimary);
    }
}
