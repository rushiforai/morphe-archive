package dev.betteronenote.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceGroup;
import android.preference.SwitchPreference;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SuppressWarnings("unused")
public final class BetterWorkspace implements Application.ActivityLifecycleCallbacks {
    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> topActivity = new WeakReference<>(null);
    private static final WeakHashMap<Activity, Host> hosts = new WeakHashMap<>();
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final String PICKER_TAG = "betteronenote_banner_picker";
    private static final int REQ_PICK_BANNER = 0x424E;
    private static volatile Runnable pendingBannerRefresh;

    private static final class Host implements ViewTreeObserver.OnGlobalLayoutListener {
        final Activity activity;
        BetterRibbon ribbon;
        View observedRoot;

        Host(Activity activity) {
            this.activity = activity;
        }

        void attachObserver() {
            View root = activity.findViewById(android.R.id.content);
            if (root != null && observedRoot != root) {
                if (observedRoot != null) {
                    observedRoot.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }
                observedRoot = root;
                root.getViewTreeObserver().addOnGlobalLayoutListener(this);
            }
        }

        @Override
        public void onGlobalLayout() {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (!isTabletSized(activity)) {
                if (ribbon != null) {
                    ribbon.detach();
                    ribbon = null;
                }
                return;
            }
            if (ribbon == null) {
                ribbon = BetterRibbon.tryCreate(activity);
            }
            if (ribbon != null) {
                ribbon.update();
            } else {
                BetterChrome.applyChrome(activity);
            }
        }

        void destroy() {
            if (observedRoot != null) {
                observedRoot.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                observedRoot = null;
            }
            if (ribbon != null) {
                ribbon.detach();
                ribbon = null;
            }
        }
    }

    private BetterWorkspace() {}

    // Hooked from ONMApplication.attachBaseContext(Context)
    public static void init(Application app) {
        if (initialized || app == null) return;
        initialized = true;
        BetterSettings.init(app);
        app.registerActivityLifecycleCallbacks(new BetterWorkspace());
    }

    public static Activity getTopActivity() {
        Activity a = topActivity.get();
        return (a != null && !a.isFinishing() && !a.isDestroyed()) ? a : null;
    }

    private static boolean isTabletSized(Activity activity) {
        return activity.getResources().getConfiguration().smallestScreenWidthDp >= 560;
    }

    private static boolean isNavigationActivity(Activity activity) {
        String name = activity.getClass().getName();
        return name.contains("ONMNavigationActivity");
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        if (!isNavigationActivity(activity)) return;
        BetterSettings.init(activity);
        Host h = new Host(activity);
        hosts.put(activity, h);
    }

    @Override
    public void onActivityStarted(Activity activity) {
        Host h = hosts.get(activity);
        if (h != null) h.attachObserver();
    }

    @Override
    public void onActivityResumed(Activity activity) {
        topActivity = new WeakReference<>(activity);
        if (activity instanceof PreferenceActivity && activity.getClass().getName().endsWith("ONMSettingActivity")) {
            injectNativeSettings((PreferenceActivity) activity);
        }
        Host h = hosts.get(activity);
        if (h != null) {
            h.attachObserver();
            h.onGlobalLayout();
        }
    }

    @SuppressWarnings("deprecation")
    private static void injectNativeSettings(PreferenceActivity act) {
        try {
            BetterSettings.init(act);
            Preference target = act.findPreference("general_settings");
            if (!(target instanceof PreferenceGroup)) {
                target = act.findPreference("category_general");
            }
            if (!(target instanceof PreferenceGroup)) {
                target = act.getPreferenceScreen();
            }
            if (!(target instanceof PreferenceGroup)) return;
            PreferenceGroup group = (PreferenceGroup) target;

            if (group.findPreference("setting_appearance_theme") == null) {
                ThemedPreference appearancePref = new ThemedPreference(act);
                appearancePref.setKey("setting_appearance_theme");
                appearancePref.setPersistent(false);
                appearancePref.setTitle("Appearance, accent & top bar");
                appearancePref.setSummary(buildAppearanceSummary());
                appearancePref.setOnPreferenceClickListener(pref -> {
                    showAppearanceDialog(act, appearancePref);
                    return true;
                });
                group.addPreference(appearancePref);
            }

            if (group.findPreference("setting_liquid_glass") == null) {
                SwitchPreference glass = new ThemedSwitchPreference(act);
                glass.setKey("setting_liquid_glass");
                glass.setPersistent(false);
                glass.setTitle("Liquid Glass surfaces");
                glass.setSummary("Frosted translucent pills and popovers (off for flat matte)");
                glass.setChecked(BetterTheme.isLiquidGlass());
                glass.setOnPreferenceChangeListener((pref, newVal) -> {
                    BetterTheme.setLiquidGlass(Boolean.TRUE.equals(newVal));
                    return true;
                });
                group.addPreference(glass);
            }

            if (group.findPreference("setting_stylus_only_drawing") == null) {
                SwitchPreference stylus = new ThemedSwitchPreference(act);
                stylus.setKey("setting_stylus_only_drawing");
                stylus.setPersistent(false);
                stylus.setTitle("Draw with stylus only");
                stylus.setSummary("Use finger to pan and scroll while drawing");
                stylus.setChecked(BetterSettings.stylusOnly());
                stylus.setOnPreferenceChangeListener((pref, newVal) -> {
                    boolean enabled = Boolean.TRUE.equals(newVal);
                    BetterSettings.setStylusOnly(enabled);
                    return true;
                });
                group.addPreference(stylus);
            }

            if (group.findPreference("setting_sharper_pdf_printouts") == null) {
                SwitchPreference pdf = new ThemedSwitchPreference(act);
                pdf.setKey("setting_sharper_pdf_printouts");
                pdf.setPersistent(false);
                pdf.setTitle("High-resolution PDF printouts");
                pdf.setSummary("Render inserted PDF pages at sharper resolution");
                pdf.setChecked(BetterSettings.sharperPrintouts());
                pdf.setOnPreferenceChangeListener((pref, newVal) -> {
                    boolean enabled = Boolean.TRUE.equals(newVal);
                    BetterSettings.setSharperPrintouts(enabled);
                    return true;
                });
                group.addPreference(pdf);
            }
        } catch (Throwable ignored) {}
    }

    private static String buildAppearanceSummary() {
        return "Accent: " + BetterTheme.describeAccent(BetterTheme.baseAccent())
            + " · Top bar: " + BetterTheme.headerStyleLabel();
    }

    @SuppressWarnings("deprecation")
    private static void launchBannerImagePicker(Activity act, Runnable onSaved) {
        pendingBannerRefresh = onSaved;
        try {
            FragmentManager fm = act.getFragmentManager();
            Fragment existing = fm.findFragmentByTag(PICKER_TAG);
            BannerPickerFragment frag;
            if (existing instanceof BannerPickerFragment) {
                frag = (BannerPickerFragment) existing;
            } else {
                frag = new BannerPickerFragment();
                fm.beginTransaction().add(frag, PICKER_TAG).commitAllowingStateLoss();
                fm.executePendingTransactions();
            }
            frag.openPicker();
        } catch (Throwable t) {
            Toast.makeText(act, "Couldn't open image picker", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressWarnings("deprecation")
    public static final class BannerPickerFragment extends Fragment {
        public BannerPickerFragment() {}

        void openPicker() {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, REQ_PICK_BANNER);
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode != REQ_PICK_BANNER || resultCode != Activity.RESULT_OK || data == null) return;
            final Uri uri = data.getData();
            final Activity act = getActivity();
            if (uri == null || act == null) return;
            final Context appCtx = act.getApplicationContext();
            IO_EXEC.execute(() -> {
                boolean ok = BetterTheme.saveBannerFromUri(appCtx, uri);
                MAIN.post(() -> {
                    if (ok) {
                        Runnable cb = pendingBannerRefresh;
                        if (cb != null) cb.run();
                    } else if (!act.isFinishing()) {
                        Toast.makeText(act, "Failed to load selected image", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
    }

    @SuppressWarnings("deprecation")
    private static void showAppearanceDialog(Activity act, Preference pref) {
        boolean dark = BetterTheme.isDark(act);
        int fg = BetterTheme.textPrimary(dark);
        int muted = BetterTheme.textSecondary(dark);
        int chipBg = dark ? 0x26FFFFFF : 0x12000000;
        int chipBorder = dark ? 0x33FFFFFF : 0x22000000;

        int pad = TablePopups.dp(act, 18);
        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setBackground(new LiquidGlassDrawable(act, dark, LiquidGlassDrawable.Variant.POPUP, 20f));

        ScrollView scroll = new ScrollView(act);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(act);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(act);
        title.setText("Appearance & Top Bar");
        title.setTextColor(fg);
        title.setTextSize(17.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        body.addView(title, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 10)));

        // --- Live Top Bar Preview Strip ---
        FrameLayout previewStrip = new FrameLayout(act);
        previewStrip.setClipToOutline(true);
        GradientDrawable clipOutline = new GradientDrawable();
        clipOutline.setCornerRadius(TablePopups.dp(act, 12));
        previewStrip.setBackground(clipOutline);
        LinearLayout previewInner = new LinearLayout(act);
        previewInner.setOrientation(LinearLayout.HORIZONTAL);
        previewInner.setGravity(Gravity.CENTER_VERTICAL);
        previewInner.setPadding(TablePopups.dp(act, 12), 0, TablePopups.dp(act, 12), 0);

        TextView previewTitle = new TextView(act);
        previewTitle.setText("≡   Recent Pages");
        previewTitle.setTextSize(13f);
        previewTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        previewInner.addView(previewTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView previewPill = new TextView(act);
        previewPill.setText("Home");
        previewPill.setTextSize(11.5f);
        previewPill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        previewPill.setPadding(TablePopups.dp(act, 12), TablePopups.dp(act, 4), TablePopups.dp(act, 12), TablePopups.dp(act, 4));
        previewInner.addView(previewPill, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        previewStrip.addView(previewInner, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, TablePopups.dp(act, 48)));
        body.addView(previewStrip, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, TablePopups.dp(act, 48), 0, 0, 0, TablePopups.dp(act, 14)));

        final int[] selectedAccent = {BetterTheme.baseAccent()};
        final int[] selectedHeaderMode = {BetterTheme.headerStyle()};
        final int[] selectedHeaderColor = {BetterTheme.headerSolidColor()};
        final int[] selectedPosY = {BetterSettings.bannerPosY()};
        final int[] selectedScrim = {BetterSettings.bannerScrim()};

        // --- Section 1: Top Bar Background Mode ---
        TextView barLabel = makeSectionLabel(act, "Top Bar Background", muted);
        body.addView(barLabel, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 6)));

        LinearLayout modeRow = new LinearLayout(act);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        final Button[] modeBtns = new Button[3];
        for (int i = 0; i < 3; i++) {
            Button mb = TablePopups.chipButton(act, BetterTheme.HEADER_STYLE_LABELS[i], fg, chipBg, chipBorder);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, TablePopups.dp(act, 34), 1f);
            if (i > 0) mlp.setMarginStart(TablePopups.dp(act, 6));
            modeRow.addView(mb, mlp);
            modeBtns[i] = mb;
        }
        body.addView(modeRow, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 10)));

        // --- Mode Sub-panel A: Solid Top Bar Color (compact Hue/Sat/Val + HEX, zero clipping) ---
        LinearLayout solidPanel = new LinearLayout(act);
        solidPanel.setOrientation(LinearLayout.VERTICAL);
        body.addView(solidPanel, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 10)));

        // --- Mode Sub-panel B: Custom Banner Image ---
        LinearLayout imagePanel = new LinearLayout(act);
        imagePanel.setOrientation(LinearLayout.VERTICAL);

        LinearLayout imgBtnRow = new LinearLayout(act);
        imgBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button pickImgBtn = TablePopups.chipButton(act, "Choose Image", Color.WHITE, BetterTheme.accent(dark), BetterTheme.accent(dark));
        Button cropImgBtn = TablePopups.chipButton(act, "Crop", fg, chipBg, chipBorder);
        Button matchAccentBtn = TablePopups.chipButton(act, "Match Accent", fg, chipBg, chipBorder);
        Button clearImgBtn = TablePopups.chipButton(act, "Remove", fg, chipBg, chipBorder);

        LinearLayout.LayoutParams pickLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(act, 34));
        pickLp.setMarginEnd(TablePopups.dp(act, 6));
        imgBtnRow.addView(pickImgBtn, pickLp);
        imgBtnRow.addView(cropImgBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(act, 34)));
        imagePanel.addView(imgBtnRow, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 6)));

        LinearLayout imgSecondaryRow = new LinearLayout(act);
        imgSecondaryRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams matchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(act, 34));
        matchLp.setMarginEnd(TablePopups.dp(act, 6));
        imgSecondaryRow.addView(matchAccentBtn, matchLp);
        imgSecondaryRow.addView(clearImgBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(act, 34)));
        imagePanel.addView(imgSecondaryRow, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 10)));

        TextView posLbl = makeSectionLabel(act, "Vertical Position (" + selectedPosY[0] + "%)", muted);
        imagePanel.addView(posLbl);
        SeekBar posSeek = new SeekBar(act);
        posSeek.setMax(100);
        posSeek.setProgress(selectedPosY[0]);
        imagePanel.addView(posSeek, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 6)));

        TextView scrimLbl = makeSectionLabel(act, "Dim Overlay (" + selectedScrim[0] + "%)", muted);
        imagePanel.addView(scrimLbl);
        SeekBar scrimSeek = new SeekBar(act);
        scrimSeek.setMax(65);
        scrimSeek.setProgress(selectedScrim[0]);
        imagePanel.addView(scrimSeek, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 6)));

        body.addView(imagePanel, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 10)));

        // --- Section 2: Accent & Tint Color (compact Hue/Sat/Val + HEX, zero clipping) ---
        TextView accentLabel = makeSectionLabel(act, "Accent & Tint Color", muted);
        body.addView(accentLabel, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, TablePopups.dp(act, 2), 0, TablePopups.dp(act, 6)));

        LinearLayout accentPanel = new LinearLayout(act);
        accentPanel.setOrientation(LinearLayout.VERTICAL);
        body.addView(accentPanel, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 14)));

        // --- Footer actions ---
        LinearLayout actions = new LinearLayout(act);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        Button resetBtn = TablePopups.chipButton(act, "Reset", fg, chipBg, chipBorder);
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(act, 36));
        resetLp.setMarginEnd(TablePopups.dp(act, 8));
        actions.addView(resetBtn, resetLp);

        Button applyBtn = TablePopups.chipButton(act, "Apply", BetterTheme.onAccent(dark), BetterTheme.accent(dark), BetterTheme.accent(dark));
        applyBtn.setTypeface(Typeface.DEFAULT_BOLD);
        actions.addView(applyBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(act, 36)));
        body.addView(actions, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final ColorControl[] solidCtrl = {null};
        final ColorControl[] accentCtrl = {null};

        final Runnable refreshAll = () -> {
            int acc = selectedAccent[0];
            int onAcc = BetterTheme.isColorLight(acc) ? 0xFF141418 : Color.WHITE;

            for (int i = 0; i < modeBtns.length; i++) {
                boolean active = (i == selectedHeaderMode[0]);
                modeBtns[i].setTextColor(active ? onAcc : fg);
                modeBtns[i].setBackground(TablePopups.roundedBox(
                    active ? acc : chipBg,
                    active ? acc : chipBorder,
                    TablePopups.dp(act, 10),
                    TablePopups.dp(act, 1)
                ));
            }
            solidPanel.setVisibility(selectedHeaderMode[0] == BetterTheme.HEADER_SOLID ? View.VISIBLE : View.GONE);
            imagePanel.setVisibility(selectedHeaderMode[0] == BetterTheme.HEADER_IMAGE ? View.VISIBLE : View.GONE);

            boolean hasImg = BetterTheme.getBannerBitmap(act) != null;
            cropImgBtn.setVisibility(hasImg ? View.VISIBLE : View.GONE);
            imgSecondaryRow.setVisibility(hasImg ? View.VISIBLE : View.GONE);

            if (selectedHeaderMode[0] == BetterTheme.HEADER_IMAGE && hasImg) {
                BetterTheme.BannerDrawable bd = new BetterTheme.BannerDrawable(
                    BetterTheme.getBannerBitmap(act), selectedPosY[0], selectedScrim[0], 0
                );
                previewStrip.setBackground(bd);
                previewTitle.setTextColor(Color.WHITE);
            } else {
                int barBg = (selectedHeaderMode[0] == BetterTheme.HEADER_SOLID)
                    ? selectedHeaderColor[0]
                    : (dark ? BetterTheme.DARK_HEADER : BetterTheme.LIGHT_HEADER);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(barBg);
                bg.setCornerRadius(TablePopups.dp(act, 12));
                bg.setStroke(TablePopups.dp(act, 1), chipBorder);
                previewStrip.setBackground(bg);
                previewTitle.setTextColor(BetterTheme.isColorLight(barBg) ? 0xFF1C1C22 : Color.WHITE);
            }
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(acc);
            pillBg.setCornerRadius(TablePopups.dp(act, 12));
            previewPill.setBackground(pillBg);
            previewPill.setTextColor(onAcc);

            applyBtn.setBackground(TablePopups.roundedBox(acc, acc, TablePopups.dp(act, 10), TablePopups.dp(act, 1)));
            applyBtn.setTextColor(onAcc);
            pickImgBtn.setBackground(TablePopups.roundedBox(acc, acc, TablePopups.dp(act, 10), TablePopups.dp(act, 1)));
            pickImgBtn.setTextColor(onAcc);
        };

        solidCtrl[0] = buildCompactColorPicker(act, solidPanel, dark, fg, muted, chipBg, chipBorder, selectedHeaderColor, refreshAll);
        accentCtrl[0] = buildCompactColorPicker(act, accentPanel, dark, fg, muted, chipBg, chipBorder, selectedAccent, refreshAll);

        for (int i = 0; i < modeBtns.length; i++) {
            final int modeIdx = i;
            modeBtns[i].setOnClickListener(v -> {
                selectedHeaderMode[0] = modeIdx;
                refreshAll.run();
            });
        }

        posSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                selectedPosY[0] = progress;
                posLbl.setText("Vertical Position (" + progress + "%)");
                refreshAll.run();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        scrimSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                selectedScrim[0] = progress;
                scrimLbl.setText("Dim Overlay (" + progress + "%)");
                refreshAll.run();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        pickImgBtn.setOnClickListener(v -> launchBannerImagePicker(act, () -> {
            selectedHeaderMode[0] = BetterTheme.HEADER_IMAGE;
            refreshAll.run();
            pref.setSummary(buildAppearanceSummary());
            BannerCropDialog.show(act, () -> {
                refreshAll.run();
                pref.setSummary(buildAppearanceSummary());
            });
        }));

        cropImgBtn.setOnClickListener(v -> BannerCropDialog.show(act, () -> {
            selectedHeaderMode[0] = BetterTheme.HEADER_IMAGE;
            refreshAll.run();
            pref.setSummary(buildAppearanceSummary());
        }));

        matchAccentBtn.setOnClickListener(v -> {
            int vib = BetterTheme.bannerVibrantAccent();
            selectedAccent[0] = vib;
            if (accentCtrl[0] != null) accentCtrl[0].setColor(vib);
            refreshAll.run();
        });

        clearImgBtn.setOnClickListener(v -> {
            BetterTheme.clearBanner(act);
            selectedHeaderMode[0] = BetterTheme.HEADER_ADAPTIVE;
            refreshAll.run();
            pref.setSummary(buildAppearanceSummary());
        });

        refreshAll.run();

        AlertDialog dialog = new AlertDialog.Builder(act)
            .setView(root)
            .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        resetBtn.setOnClickListener(v -> {
            BetterTheme.clearBanner(act);
            BetterTheme.setHeaderStyle(BetterTheme.HEADER_ADAPTIVE);
            BetterTheme.setHeaderSolidColor(BetterTheme.DEFAULT_ACCENT);
            BetterTheme.setBaseAccent(BetterTheme.DEFAULT_ACCENT);
            BetterTheme.updateBannerTuning(50, 22);
            pref.setSummary(buildAppearanceSummary());
            dialog.dismiss();
        });

        applyBtn.setOnClickListener(v -> {
            BetterTheme.setBaseAccent(selectedAccent[0]);
            BetterTheme.setHeaderSolidColor(selectedHeaderColor[0]);
            int finalMode = selectedHeaderMode[0];
            if (finalMode == BetterTheme.HEADER_IMAGE && BetterTheme.getBannerBitmap(act) == null) {
                finalMode = BetterTheme.HEADER_ADAPTIVE;
            }
            BetterTheme.setHeaderStyle(finalMode);
            BetterTheme.updateBannerTuning(selectedPosY[0], selectedScrim[0]);
            pref.setSummary(buildAppearanceSummary());
            dialog.dismiss();
        });

        dialog.show();
    }

    private interface ColorControl {
        void setColor(int argb);
    }

    /**
     * Compact, zero-clipping HSV color picker: Hue rainbow slider + Saturation + Brightness + HEX input.
     */
    private static ColorControl buildCompactColorPicker(
        Activity act,
        LinearLayout parent,
        boolean dark,
        int fg,
        int muted,
        int chipBg,
        int chipBorder,
        int[] holder,
        Runnable onChanged
    ) {
        final float[] hsv = new float[3];
        Color.colorToHSV(holder[0], hsv);
        final boolean[] updating = {false};

        // Preview dot + #RRGGBB hex input
        LinearLayout topRow = new LinearLayout(act);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        View previewDot = new View(act);
        int dotPx = TablePopups.dp(act, 30);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dotPx, dotPx);
        dotLp.setMarginEnd(TablePopups.dp(act, 10));
        topRow.addView(previewDot, dotLp);

        EditText hexInput = makeHexEdit(act, fg, muted, chipBg, chipBorder, holder[0]);
        topRow.addView(hexInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        parent.addView(topRow, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 8)));

        // Hue rainbow bar
        SeekBar hueBar = new SeekBar(act);
        hueBar.setMax(360);
        hueBar.setProgress(Math.round(hsv[0]));
        GradientDrawable hueTrack = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000}
        );
        hueTrack.setCornerRadius(TablePopups.dp(act, 6));
        hueBar.setProgressDrawable(hueTrack);
        parent.addView(hueBar, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, TablePopups.dp(act, 28), 0, 0, 0, TablePopups.dp(act, 6)));

        // Saturation + Brightness compact row
        LinearLayout svRow = new LinearLayout(act);
        svRow.setOrientation(LinearLayout.HORIZONTAL);
        svRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout satCol = new LinearLayout(act);
        satCol.setOrientation(LinearLayout.VERTICAL);
        satCol.addView(makeMiniLabel(act, "Saturation", muted));
        SeekBar satBar = new SeekBar(act);
        satBar.setMax(100);
        satBar.setProgress(Math.round(hsv[1] * 100f));
        satCol.addView(satBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout valCol = new LinearLayout(act);
        valCol.setOrientation(LinearLayout.VERTICAL);
        valCol.addView(makeMiniLabel(act, "Brightness", muted));
        SeekBar valBar = new SeekBar(act);
        valBar.setMax(100);
        valBar.setProgress(Math.round(hsv[2] * 100f));
        valCol.addView(valBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams satLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        satLp.setMarginEnd(TablePopups.dp(act, 8));
        svRow.addView(satCol, satLp);
        svRow.addView(valCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        parent.addView(svRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Runnable updateDot = () -> {
            GradientDrawable pBg = new GradientDrawable();
            pBg.setShape(GradientDrawable.OVAL);
            pBg.setColor(holder[0]);
            pBg.setStroke(TablePopups.dp(act, 2), dark ? 0x66FFFFFF : 0x33000000);
            previewDot.setBackground(pBg);
        };
        updateDot.run();

        final Runnable applyFromSliders = () -> {
            if (updating[0]) return;
            updating[0] = true;
            hsv[0] = hueBar.getProgress();
            hsv[1] = satBar.getProgress() / 100f;
            hsv[2] = valBar.getProgress() / 100f;
            holder[0] = Color.HSVToColor(0xFF, hsv);
            hexInput.setText(String.format(Locale.US, "#%06X", holder[0] & 0x00FFFFFF));
            hexInput.setSelection(hexInput.getText().length());
            updateDot.run();
            updating[0] = false;
            onChanged.run();
        };

        SeekBar.OnSeekBarChangeListener sliderListener = new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean fromUser) { if (fromUser) applyFromSliders.run(); }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        };
        hueBar.setOnSeekBarChangeListener(sliderListener);
        satBar.setOnSeekBarChangeListener(sliderListener);
        valBar.setOnSeekBarChangeListener(sliderListener);

        hexInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (updating[0] || s == null) return;
                String raw = s.toString().trim();
                if (!raw.startsWith("#")) raw = "#" + raw;
                if (raw.length() == 7) {
                    try {
                        int parsed = Color.parseColor(raw) | 0xFF000000;
                        updating[0] = true;
                        holder[0] = parsed;
                        Color.colorToHSV(parsed, hsv);
                        hueBar.setProgress(Math.round(hsv[0]));
                        satBar.setProgress(Math.round(hsv[1] * 100f));
                        valBar.setProgress(Math.round(hsv[2] * 100f));
                        updateDot.run();
                        updating[0] = false;
                        onChanged.run();
                    } catch (IllegalArgumentException ignored) {}
                }
            }
        });

        return argb -> {
            updating[0] = true;
            holder[0] = argb | 0xFF000000;
            Color.colorToHSV(holder[0], hsv);
            hueBar.setProgress(Math.round(hsv[0]));
            satBar.setProgress(Math.round(hsv[1] * 100f));
            valBar.setProgress(Math.round(hsv[2] * 100f));
            hexInput.setText(String.format(Locale.US, "#%06X", holder[0] & 0x00FFFFFF));
            hexInput.setSelection(hexInput.getText().length());
            updateDot.run();
            updating[0] = false;
        };
    }

    private static TextView makeSectionLabel(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(12f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return tv;
    }

    private static TextView makeMiniLabel(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(11f);
        return tv;
    }

    private static EditText makeHexEdit(Context ctx, int fg, int muted, int chipBg, int chipBorder, int initialColor) {
        EditText et = new EditText(ctx);
        et.setSingleLine(true);
        et.setTextColor(fg);
        et.setHintTextColor(muted);
        et.setHint("#7719AA");
        et.setTextSize(13.5f);
        et.setTypeface(Typeface.MONOSPACE);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        et.setText(String.format(Locale.US, "#%06X", initialColor & 0x00FFFFFF));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(chipBg);
        bg.setCornerRadius(TablePopups.dp(ctx, 10));
        bg.setStroke(TablePopups.dp(ctx, 1), chipBorder);
        et.setBackground(bg);
        et.setPadding(TablePopups.dp(ctx, 10), TablePopups.dp(ctx, 7), TablePopups.dp(ctx, 10), TablePopups.dp(ctx, 7));
        return et;
    }

    @SuppressWarnings("deprecation")
    private static void applyPreferenceTextTheme(Context ctx, View view) {
        boolean dark = BetterTheme.isDark(ctx);
        view.setBackground(makeRowBackground(dark));
        int titleColor = BetterTheme.textPrimary(dark);
        int summaryColor = BetterTheme.textSecondary(dark);
        View title = view.findViewById(android.R.id.title);
        if (title instanceof TextView) {
            ((TextView) title).setTextColor(titleColor);
        }
        View summary = view.findViewById(android.R.id.summary);
        if (summary instanceof TextView) {
            ((TextView) summary).setTextColor(summaryColor);
        }
    }

    /**
     * Neutral row feedback matching OneNote's native list_item_background. Deliberately ignores
     * activated/checked states: OneNote's Settings ListView uses single-choice mode and the
     * framework preference layout paints those states with the purple accent fill.
     */
    private static StateListDrawable makeRowBackground(boolean dark) {
        int pressed = dark ? 0x29FFFFFF : 0x29000000;
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(pressed));
        sl.addState(new int[]{android.R.attr.state_focused}, new ColorDrawable(pressed));
        sl.addState(new int[]{android.R.attr.state_selected}, new ColorDrawable(pressed));
        sl.addState(new int[0], new ColorDrawable(Color.TRANSPARENT));
        return sl;
    }

    @SuppressWarnings("deprecation")
    private static final class ThemedPreference extends Preference {
        ThemedPreference(Context context) {
            super(context);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            applyPreferenceTextTheme(getContext(), view);
        }
    }

    @SuppressWarnings("deprecation")
    private static final class ThemedSwitchPreference extends SwitchPreference {
        ThemedSwitchPreference(Context context) {
            super(context);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            applyPreferenceTextTheme(getContext(), view);
        }
    }

    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (topActivity.get() == activity) {
            topActivity = new WeakReference<>(null);
        }
        BetterChrome.onActivityDestroyed(activity);
        Host h = hosts.remove(activity);
        if (h != null) h.destroy();
    }
}
