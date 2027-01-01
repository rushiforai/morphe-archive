package app.flip.emergency;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.role.RoleManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-app Patch Settings screen for Morphe Google Voice patches.
 * Pure programmatic Android SDK UI (zero XML resources) so it merges cleanly without resource ID conflicts.
 */
public class PatchSettingsActivity extends Activity {
    private static final String TAG = "MorphePatchSettingsUI";
    private static final int REQ_CALL_PHONE = 9201;
    private static final int REQ_SHIZUKU = 9202;
    private static final int REQ_ROLE_DIALER = 9203;
    private static final int REQ_NOTIFICATIONS = 9204;
    private static final int REQ_RECORD_AUDIO = 9205;
    private static final int REQ_READ_CONTACTS = 9206;
    private static final int REQ_STORAGE = 9207;
    private static final int REQ_ALL_PERMS = 9208;
    private static final int REQ_OTHER_CALL_PERMS = 9209;

    private static final String LEGACY_GMS_PKG = "app.revanced.android.gms";
    private static final String MICROG_DOWNLOAD_URL = "https://morphe.software/microg";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger microGProbeGen = new AtomicInteger(0);
    private final AtomicInteger microGDozeProbeGen = new AtomicInteger(0);
    private final AtomicInteger watchdogProbeGen = new AtomicInteger(0);
    private final AtomicInteger hyperOsProbeGen = new AtomicInteger(0);
    private boolean darkMode;
    private boolean suppressListeners;

    // Theme palette
    private int colorBg;
    private int colorCard;
    private int colorCardStroke;
    private int colorSubCard;
    private int colorTextPrimary;
    private int colorTextSecondary;
    private int colorAccent;
    private int colorAccentOn;
    private int colorTonalBg;
    private int colorTonalText;
    private int colorOkBg;
    private int colorOkText;
    private int colorWarnBg;
    private int colorWarnText;
    private int colorDangerBg;
    private int colorDangerText;
    private int colorDivider;
    private int colorInputBg;

    // Live UI references updated on refresh()
    private TextView tvEmergencyActiveBadge;
    private Switch swEmergencyMaster;
    private Switch swEmergencyTier1;
    private Switch swEmergencyTier2;
    private Switch swEmergencyTier3;
    private TextView tvTestNumberStatus;
    private EditText etTestNumber;
    private TextView tvEmergencyLast;

    private TextView tvRelMicroGBadge;
    private TextView tvRelVoiceDozeBadge;
    private TextView tvRelMicroGDozeBadge;
    private TextView tvRelShizukuBadge;
    private TextView tvRelWatchdogBadge;
    private TextView tvRelHyperOsBadge;
    private LinearLayout boxMicroGWarning;
    private TextView tvMicroGWarningText;
    private Button btnMicroGWarnPrimary;
    private Button btnMicroGWarnSecondary;
    private TextView tvLegacyWarning;
    private LinearLayout boxStockVoiceWarning;
    private Button btnRelSetup;
    private Switch swRelWatchdog;
    private Switch swRelAutoReapply;
    private Button btnRelRevert;
    private Button btnRelCleanupLegacy;
    private TextView tvRelLast;

    private Switch swCallRecord;

    private Switch swDebugLog;
    private TextView tvDebugLogStatus;

    private Button btnPermGrantAll;
    private TextView tvPermAuditSummary;
    private TextView tvPermDialerBadge;
    private Button btnPermDialer;
    private TextView tvPermCallBadge;
    private Button btnPermCall;
    private TextView tvPermNotifBadge;
    private Button btnPermNotif;
    private TextView tvPermMicBadge;
    private Button btnPermMic;
    private TextView tvPermOtherBadge;
    private Button btnPermOther;
    private TextView tvPermShizukuBadge;
    private Button btnPermShizuku;
    private TextView tvPermMicroGBadge;
    private Button btnPermMicroG;

    private static final class PermissionRow {
        final LinearLayout view;
        final TextView badge;
        final Button button;

        PermissionRow(LinearLayout view, TextView badge, Button button) {
            this.view = view;
            this.badge = badge;
            this.button = button;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EmergencyCallHandler.init(this);
        initPalette();
        if (getWindow() != null) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }
        View root = buildRootLayout();
        setContentView(root);
        configureSystemBars();
        root.post(this::configureSystemBars);
        if (Build.VERSION.SDK_INT >= 20) {
            root.requestApplyInsets();
        }
        refreshAll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAll();
        mainHandler.postDelayed(this::refreshAll, 500);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        refreshAll();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        refreshAll();
    }

    private void initPalette() {
        darkMode = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        if (darkMode) {
            colorBg = 0xFF121316;
            colorCard = 0xFF1E2025;
            colorCardStroke = 0xFF2E323A;
            colorSubCard = 0xFF17191E;
            colorTextPrimary = 0xFFE8EAED;
            colorTextSecondary = 0xFF9AA0A6;
            colorAccent = 0xFF8AB4F8;
            colorAccentOn = 0xFF062E6F;
            colorTonalBg = 0xFF283448;
            colorTonalText = 0xFFA8C7FA;
            colorOkBg = 0xFF193726;
            colorOkText = 0xFF81C995;
            colorWarnBg = 0xFF3E2D16;
            colorWarnText = 0xFFFDD663;
            colorDangerBg = 0xFF3F1D21;
            colorDangerText = 0xFFF28B82;
            colorDivider = 0xFF2C2F36;
            colorInputBg = 0xFF16181D;
        } else {
            colorBg = 0xFFF5F6FA;
            colorCard = 0xFFFFFFFF;
            colorCardStroke = 0xFFE0E3EB;
            colorSubCard = 0xFFF7F9FC;
            colorTextPrimary = 0xFF1F1F1F;
            colorTextSecondary = 0xFF5F6368;
            colorAccent = 0xFF1A73E8;
            colorAccentOn = 0xFFFFFFFF;
            colorTonalBg = 0xFFE8F0FE;
            colorTonalText = 0xFF174EA6;
            colorOkBg = 0xFFE6F4EA;
            colorOkText = 0xFF137333;
            colorWarnBg = 0xFFFEF7E0;
            colorWarnText = 0xFFB06000;
            colorDangerBg = 0xFFFCE8E6;
            colorDangerText = 0xFFC5221F;
            colorDivider = 0xFFE8EAED;
            colorInputBg = 0xFFF1F3F4;
        }
    }

    @SuppressWarnings("deprecation")
    private void configureSystemBars() {
        try {
            Window window = getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            if (decor == null) return;
            if (Build.VERSION.SDK_INT >= 21 && Build.VERSION.SDK_INT < 35) {
                window.setStatusBarColor(colorBg);
                window.setNavigationBarColor(colorBg);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = decor.getWindowInsetsController();
                if (controller != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(darkMode ? 0 : mask, mask);
                }
            } else if (Build.VERSION.SDK_INT >= 23 && !darkMode) {
                int flags = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable t) {
            Log.w(TAG, "configureSystemBars skipped: " + t.getMessage());
        }
    }

    private View buildRootLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(colorBg);
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Header bar
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(colorBg);
        final int headerPadH = dp(12);
        final int headerPadTop = dp(12);
        final int headerPadBottom = dp(10);
        header.setPadding(headerPadH, headerPadTop, headerPadH, headerPadBottom);

        TextView backBtn = new TextView(this);
        backBtn.setText("\u2190");
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        backBtn.setTextColor(colorTextPrimary);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setPadding(dp(10), dp(6), dp(14), dp(6));
        backBtn.setOnClickListener(v -> finish());
        header.addView(backBtn);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(this);
        title.setText("Patch settings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setTextColor(colorTextPrimary);
        titleCol.addView(title);

        String ver = getAppVersionName(getPackageName());
        TextView subtitle = new TextView(this);
        subtitle.setText(getPackageName() + (ver != null ? (" \u2022 v" + ver) : ""));
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        subtitle.setTextColor(colorTextSecondary);
        titleCol.addView(subtitle);

        header.addView(titleCol);
        root.addView(header);
        root.addView(buildDivider());

        // Scrollable body
        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setFillViewport(true);

        final LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        final int contentPadH = dp(14);
        final int contentPadTop = dp(14);
        final int contentPadBottom = dp(24);
        content.setPadding(contentPadH, contentPadTop, contentPadH, contentPadBottom);

        content.addView(buildReliabilityCard());
        content.addView(buildEmergencyCard());
        content.addView(buildCallsCard());
        content.addView(buildDebugCard());
        content.addView(buildPermissionsCard());
        content.addView(buildFooterActions());

        scroll.addView(content);
        root.addView(scroll);

        if (Build.VERSION.SDK_INT >= 20) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                int top = getSystemTopInset(insets);
                int bottom = PatchSettings.getSystemBottomInset(insets);
                header.setPadding(headerPadH, headerPadTop + top, headerPadH, headerPadBottom);
                content.setPadding(contentPadH, contentPadTop, contentPadH, contentPadBottom + bottom);
                return insets;
            });
        }

        return root;
    }

    // region Section cards.

    private View buildEmergencyCard() {
        LinearLayout card = createCard("911 Emergency Call Override");
        if (!PatchSettings.isEmergencyPatchInstalled(this)) {
            card.addView(createNote("Default phone app patch is not installed in this build."));
            return card;
        }

        // Prominent always-on status header
        LinearLayout statusRow = new LinearLayout(this);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);
        statusRow.setPadding(0, dp(2), 0, dp(8));

        TextView statusTitle = new TextView(this);
        statusTitle.setText("Emergency call protection");
        statusTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        statusTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        statusTitle.setTextColor(colorTextPrimary);
        statusTitle.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        statusRow.addView(statusTitle);

        tvEmergencyActiveBadge = new TextView(this);
        tvEmergencyActiveBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tvEmergencyActiveBadge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvEmergencyActiveBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        styleBadge(tvEmergencyActiveBadge, "ALWAYS ON", true);
        statusRow.addView(tvEmergencyActiveBadge);
        card.addView(statusRow);

        // Escalation chain summary box (all 4 tiers clearly explained, Tier 4 highlighted)
        LinearLayout chainBox = new LinearLayout(this);
        chainBox.setOrientation(LinearLayout.VERTICAL);
        chainBox.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable chainBg = new GradientDrawable();
        chainBg.setColor(colorSubCard);
        chainBg.setCornerRadius(dp(12));
        chainBg.setStroke(dp(1), colorCardStroke);
        chainBox.setBackground(chainBg);

        LinearLayout.LayoutParams chainLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chainLp.bottomMargin = dp(8);
        chainBox.setLayoutParams(chainLp);

        addTierInfoLine(chainBox, "Tier 1 \u2014 Direct carrier call",
                "TelecomManager.placeCall() using Default Phone App + Phone permission.", false);
        addTierInfoLine(chainBox, "Tier 2 \u2014 Shizuku privileged call",
                "Automatic backup via Shizuku CALL_PRIVILEGED / CALL_EMERGENCY.", false);
        addTierInfoLine(chainBox, "Tier 3 \u2014 Shizuku 5\u00d7 power SOS",
                "Real emergency numbers only (never triggers for custom test numbers).", false);

        // Prominent Tier 4 highlight box
        LinearLayout tier4Box = new LinearLayout(this);
        tier4Box.setOrientation(LinearLayout.VERTICAL);
        tier4Box.setPadding(dp(10), dp(8), dp(10), dp(8));
        GradientDrawable t4Bg = new GradientDrawable();
        t4Bg.setColor(colorOkBg);
        t4Bg.setCornerRadius(dp(10));
        tier4Box.setBackground(t4Bg);
        LinearLayout.LayoutParams t4Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        t4Lp.topMargin = dp(6);
        tier4Box.setLayoutParams(t4Lp);

        TextView t4Title = new TextView(this);
        t4Title.setText("Tier 4 \u2014 Stock system Phone / Emergency dialer (ALWAYS ACTIVE)");
        t4Title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        t4Title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t4Title.setTextColor(colorOkText);
        tier4Box.addView(t4Title);

        TextView t4Desc = new TextView(this);
        t4Desc.setText("Always enabled as the final fallback \u2014 works without Shizuku and after reboot so 911 can never loop back into Voice.");
        t4Desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        t4Desc.setTextColor(colorOkText);
        t4Desc.setPadding(0, dp(2), 0, 0);
        tier4Box.addView(t4Desc);

        chainBox.addView(tier4Box);
        card.addView(chainBox);

        // Optional Developer Testing Controls (ONLY shown when Developer: Emergency tier controls patch is included)
        if (PatchSettings.isEmergencyDevControlsInstalled(this)) {
            card.addView(buildDivider());

            TextView devBanner = new TextView(this);
            devBanner.setText("DEVELOPER TESTING CONTROLS \u2014 Keep all tiers ON for normal daily use.");
            devBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            devBanner.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            devBanner.setTextColor(colorWarnText);
            devBanner.setPadding(dp(10), dp(7), dp(10), dp(7));
            GradientDrawable warnBg = new GradientDrawable();
            warnBg.setColor(colorWarnBg);
            warnBg.setCornerRadius(dp(10));
            devBanner.setBackground(warnBg);
            LinearLayout.LayoutParams dbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dbLp.topMargin = dp(4);
            dbLp.bottomMargin = dp(4);
            devBanner.setLayoutParams(dbLp);
            card.addView(devBanner);

            swEmergencyMaster = addSwitchRow(card,
                    "Emergency override enabled (dev)",
                    "Master switch unlocked by the Developer testing patch. Tier 4 still opens the stock dialer safely if off.",
                    (btn, checked) -> {
                        if (suppressListeners) return;
                        PatchSettings.setEmergencyEnabled(this, checked);
                        updateEmergencySubStates();
                        refreshEmergencyBadge();
                    });

            swEmergencyTier1 = addSwitchRow(card,
                    "Tier 1: Direct carrier call (dev)",
                    "TelecomManager.placeCall() using Default Phone App + CALL_PHONE.",
                    (btn, checked) -> {
                        if (suppressListeners) return;
                        PatchSettings.setEmergencyTier1Enabled(this, checked);
                        refreshEmergencyBadge();
                        if (checked) checkTier1PermissionsPrompt();
                    });

            swEmergencyTier2 = addSwitchRow(card,
                    "Tier 2: Shizuku privileged call (dev)",
                    "Shizuku CALL_PRIVILEGED / CALL_EMERGENCY.",
                    (btn, checked) -> {
                        if (suppressListeners) return;
                        PatchSettings.setEmergencyTier2Enabled(this, checked);
                        refreshEmergencyBadge();
                        if (checked) checkShizukuPrompt("Tier 2 Shizuku emergency backup");
                    });

            swEmergencyTier3 = addSwitchRow(card,
                    "Tier 3: Shizuku 5\u00d7 power SOS (dev)",
                    "Real emergency numbers only. Never triggers for custom test numbers.",
                    (btn, checked) -> {
                        if (suppressListeners) return;
                        PatchSettings.setEmergencyTier3Enabled(this, checked);
                        refreshEmergencyBadge();
                        if (checked) checkShizukuPrompt("Tier 3 Emergency SOS backup");
                    });
        }

        card.addView(buildDivider());

        // Live test emergency number editor
        TextView testTitle = new TextView(this);
        testTitle.setText("Test emergency number");
        testTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        testTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        testTitle.setTextColor(colorTextPrimary);
        testTitle.setPadding(0, dp(8), 0, dp(2));
        card.addView(testTitle);

        tvTestNumberStatus = new TextView(this);
        tvTestNumberStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tvTestNumberStatus.setTextColor(colorTextSecondary);
        tvTestNumberStatus.setPadding(0, 0, 0, dp(8));
        card.addView(tvTestNumberStatus);

        etTestNumber = new EditText(this);
        etTestNumber.setHint("e.g. 18005550199 (blank = off)");
        etTestNumber.setInputType(InputType.TYPE_CLASS_PHONE);
        etTestNumber.setSingleLine(true);
        etTestNumber.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        etTestNumber.setTextColor(colorTextPrimary);
        etTestNumber.setHintTextColor(colorTextSecondary);
        etTestNumber.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(colorInputBg);
        inputBg.setCornerRadius(dp(10));
        inputBg.setStroke(dp(1), colorCardStroke);
        etTestNumber.setBackground(inputBg);
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        etLp.bottomMargin = dp(8);
        etTestNumber.setLayoutParams(etLp);
        card.addView(etTestNumber);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button saveBtn = createActionButton("Save test number", true);
        saveBtn.setOnClickListener(v -> onSaveTestNumber());
        Button clearBtn = createActionButton("Clear", false);
        clearBtn.setOnClickListener(v -> onClearTestNumber());

        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        b1.rightMargin = dp(8);
        saveBtn.setLayoutParams(b1);
        clearBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        btnRow.addView(saveBtn);
        btnRow.addView(clearBtn);
        card.addView(btnRow);

        card.addView(createNote("Dialing your test number routes through Tiers 1 \u2192 2 \u2192 4 (never 5\u00d7 power SOS) so you can safely verify carrier handoff without repatching."));

        tvEmergencyLast = createStatusLine();
        card.addView(tvEmergencyLast);

        return card;
    }

    private void addTierInfoLine(LinearLayout parent, String title, String subtitle, boolean isLast) {
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setTextColor(colorTextPrimary);
        parent.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        s.setTextColor(colorTextSecondary);
        s.setPadding(0, dp(1), 0, isLast ? 0 : dp(6));
        parent.addView(s);
    }

    private View buildReliabilityCard() {
        LinearLayout card = createCard("Call Reliability & Morphe MicroG 8");

        // Compact live health summary box
        LinearLayout healthBox = new LinearLayout(this);
        healthBox.setOrientation(LinearLayout.VERTICAL);
        healthBox.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(colorSubCard);
        hBg.setCornerRadius(dp(12));
        hBg.setStroke(dp(1), colorCardStroke);
        healthBox.setBackground(hBg);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.bottomMargin = dp(8);
        healthBox.setLayoutParams(hLp);

        tvRelMicroGBadge = addHealthRow(healthBox, "Morphe MicroG 8");
        tvRelVoiceDozeBadge = addHealthRow(healthBox, "Patched Voice Doze / FSI");
        tvRelMicroGDozeBadge = addHealthRow(healthBox, "MicroG 8 Doze");
        tvRelShizukuBadge = addHealthRow(healthBox, "Shizuku");
        tvRelWatchdogBadge = addHealthRow(healthBox, "Native Watchdog");
        if (PatchSettings.isXiaomiDevice()) {
            tvRelHyperOsBadge = addHealthRow(healthBox, "HyperOS Freezer / FCM");
        }
        card.addView(healthBox);

        // Dynamic MicroG 8 warning box (outdated < 8.0.2 or stopped/unreachable)
        boxMicroGWarning = new LinearLayout(this);
        boxMicroGWarning.setOrientation(LinearLayout.VERTICAL);
        boxMicroGWarning.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams mgwLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mgwLp.bottomMargin = dp(8);
        boxMicroGWarning.setLayoutParams(mgwLp);

        tvMicroGWarningText = new TextView(this);
        tvMicroGWarningText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        boxMicroGWarning.addView(tvMicroGWarningText);

        LinearLayout mgBtnRow = new LinearLayout(this);
        mgBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mgbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mgbLp.topMargin = dp(6);
        mgBtnRow.setLayoutParams(mgbLp);

        btnMicroGWarnPrimary = createStyledButton("Morphe MicroG App Info", colorCard, colorDangerText);
        LinearLayout.LayoutParams mgiLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        mgiLp.rightMargin = dp(8);
        btnMicroGWarnPrimary.setLayoutParams(mgiLp);

        btnMicroGWarnSecondary = createStyledButton("Open MicroG", colorCard, colorTextPrimary);
        btnMicroGWarnSecondary.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        btnMicroGWarnSecondary.setOnClickListener(v -> openMicroG());

        mgBtnRow.addView(btnMicroGWarnPrimary);
        mgBtnRow.addView(btnMicroGWarnSecondary);
        boxMicroGWarning.addView(mgBtnRow);
        boxMicroGWarning.setVisibility(View.GONE);
        card.addView(boxMicroGWarning);

        tvLegacyWarning = new TextView(this);
        tvLegacyWarning.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tvLegacyWarning.setTextColor(colorWarnText);
        tvLegacyWarning.setPadding(dp(10), dp(8), dp(10), dp(8));
        GradientDrawable warnBg = new GradientDrawable();
        warnBg.setColor(colorWarnBg);
        warnBg.setCornerRadius(dp(10));
        tvLegacyWarning.setBackground(warnBg);
        LinearLayout.LayoutParams lwLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lwLp.bottomMargin = dp(8);
        tvLegacyWarning.setLayoutParams(lwLp);
        tvLegacyWarning.setVisibility(View.GONE);
        card.addView(tvLegacyWarning);

        boxStockVoiceWarning = new LinearLayout(this);
        boxStockVoiceWarning.setOrientation(LinearLayout.VERTICAL);
        boxStockVoiceWarning.setPadding(dp(10), dp(8), dp(10), dp(8));
        GradientDrawable svWarnBg = new GradientDrawable();
        svWarnBg.setColor(colorWarnBg);
        svWarnBg.setCornerRadius(dp(10));
        boxStockVoiceWarning.setBackground(svWarnBg);
        LinearLayout.LayoutParams svwLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        svwLp.bottomMargin = dp(8);
        boxStockVoiceWarning.setLayoutParams(svwLp);

        TextView tvStockVoiceWarn = new TextView(this);
        tvStockVoiceWarn.setText("Stock Google Voice (" + CallReliabilityManager.STOCK_VOICE_PKG
                + ") is also installed. Both apps appear as 'Voice' with the same icon \u2014 if Stock Voice is "
                + "still signed in without permissions, it can post missed-call / missing-permission notifications "
                + "that look like Patched Voice. Sign out of or uninstall Stock Voice once Patched Voice ringing is verified.");
        tvStockVoiceWarn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tvStockVoiceWarn.setTextColor(colorWarnText);
        boxStockVoiceWarning.addView(tvStockVoiceWarn);

        Button btnStockVoiceInfo = createStyledButton("Stock Voice App Info", colorCard, colorWarnText);
        LinearLayout.LayoutParams sviLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sviLp.topMargin = dp(6);
        btnStockVoiceInfo.setLayoutParams(sviLp);
        btnStockVoiceInfo.setOnClickListener(v -> openAppDetails(CallReliabilityManager.STOCK_VOICE_PKG));
        boxStockVoiceWarning.addView(btnStockVoiceInfo);
        boxStockVoiceWarning.setVisibility(View.GONE);
        card.addView(boxStockVoiceWarning);

        btnRelSetup = createActionButton("One-tap Call Reliability Setup (Shizuku)", true);
        LinearLayout.LayoutParams setupLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        setupLp.bottomMargin = dp(6);
        btnRelSetup.setLayoutParams(setupLp);
        btnRelSetup.setOnClickListener(v -> runOneTapReliabilitySetup());
        card.addView(btnRelSetup);

        card.addView(buildDivider());

        swRelWatchdog = addSwitchRow(card,
                "Native Force-Stop Watchdog (Shizuku)",
                "Zero-polling UID-2000 watcher on Force Stop, am_kill, and am_proc_died. Auto-revives Patched Voice (with WatchdogWakeReceiver fallback) if force-stopped/swiped away, revives Morphe MicroG 8 if its :persistent push process dies, and keeps a persistent rolling log.",
                (btn, checked) -> {
                    if (suppressListeners) return;
                    if (checked && (!ShizukuBridge.isRunning(this) || !ShizukuBridge.isAuthorized(this))) {
                        suppressListeners = true;
                        swRelWatchdog.setChecked(false);
                        suppressListeners = false;
                        checkShizukuPrompt("Native Force-Stop Watchdog");
                        return;
                    }
                    PatchSettings.setNativeWatchdogEnabled(this, checked);
                    final Context app = getApplicationContext();
                    runReliabilityBackgroundOp(
                            checked ? "Starting Native Watchdog..." : "Stopping Native Watchdog...",
                            () -> checked
                                    ? CallReliabilityManager.startWatchdogViaShizuku(app)
                                    : CallReliabilityManager.stopWatchdogViaShizuku(app),
                            null);
                });

        card.addView(buildDivider());

        swRelAutoReapply = addSwitchRow(card,
                "Auto-reapply drifted exemptions on open",
                "Zero background polling. After running One-tap Setup, passively checks on app open/Shizuku connect and silently re-applies any exemptions reset by updates or OEM sync.",
                (btn, checked) -> {
                    if (suppressListeners) return;
                    PatchSettings.setReliabilityAutoReapplyEnabled(this, checked);
                    refreshReliabilitySection();
                });

        tvRelLast = createStatusLine();
        card.addView(tvRelLast);

        LinearLayout twoBtnRow = new LinearLayout(this);
        twoBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.topMargin = dp(8);
        twoBtnRow.setLayoutParams(trLp);

        Button btnVoiceInfo = createActionButton("Patched Voice App Info", false);
        LinearLayout.LayoutParams viLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        viLp.rightMargin = dp(8);
        btnVoiceInfo.setLayoutParams(viLp);
        btnVoiceInfo.setOnClickListener(v -> openAppDetails(getPackageName()));

        Button btnMicroGInfo = createActionButton("Morphe MicroG App Info", false);
        btnMicroGInfo.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        btnMicroGInfo.setOnClickListener(v -> openAppDetails(PatchSettings.getGmsPackage(this)));

        twoBtnRow.addView(btnVoiceInfo);
        twoBtnRow.addView(btnMicroGInfo);
        card.addView(twoBtnRow);

        Button btnWatchdogLog = createActionButton("View Watchdog Log & Package State", false);
        LinearLayout.LayoutParams wlLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlLp.topMargin = dp(8);
        btnWatchdogLog.setLayoutParams(wlLp);
        btnWatchdogLog.setOnClickListener(v -> showWatchdogDiagnosticsDialog());
        card.addView(btnWatchdogLog);

        btnRelRevert = createActionButton("Revert all reliability exemptions", false);
        LinearLayout.LayoutParams revLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        revLp.topMargin = dp(8);
        btnRelRevert.setLayoutParams(revLp);
        btnRelRevert.setOnClickListener(v -> confirmRevertExemptions());
        card.addView(btnRelRevert);

        btnRelCleanupLegacy = createDangerButton("Clean up old v1.0.11 / MicroG 7 exemptions");
        LinearLayout.LayoutParams cleanLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cleanLp.topMargin = dp(8);
        btnRelCleanupLegacy.setLayoutParams(cleanLp);
        btnRelCleanupLegacy.setOnClickListener(v -> confirmCleanupLegacyExemptions());
        card.addView(btnRelCleanupLegacy);

        card.addView(createNote(buildReliabilityTipNote()));

        return card;
    }

    private String buildReliabilityTipNote() {
        StringBuilder sb = new StringBuilder();
        sb.append("One-tap Setup exempts both Patched Voice and Morphe MicroG 8 from Doze/standby limits, clears the 'Check your settings' banner, restores any leftover v1.0.15/16 Stock Voice mutes, and starts the zero-polling Native Watchdog.");
        if (PatchSettings.isXiaomiDevice()) {
            sb.append("\n\nXiaomi / HyperOS: Open App Info for both Patched Voice and Morphe MicroG 8, confirm Background autostart is ON and Battery is set to No restrictions, and lock Patched Voice in Recents.");
        } else if (PatchSettings.isSamsungDevice()) {
            sb.append("\n\nSamsung One UI: Keep both Patched Voice and Morphe MicroG 8 out of Sleeping / Deep sleeping apps (Settings \u2192 Battery \u2192 Background usage limits) and set Battery to Unrestricted.");
        }
        sb.append("\n\nStock Google Voice: Once native Patched Voice ringing is verified, you can sign out of or uninstall Stock Google Voice so 100% of calls ring and record in Patched Voice.");
        return sb.toString();
    }

    private TextView addHealthRow(LinearLayout parent, String label) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(3), 0, dp(3));

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tvLabel.setTextColor(colorTextPrimary);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(tvLabel);

        TextView badge = new TextView(this);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        badge.setPadding(dp(8), dp(2), dp(8), dp(2));
        row.addView(badge);

        parent.addView(row);
        return badge;
    }

    private View buildCallsCard() {
        LinearLayout card = createCard("Calls");
        if (!PatchSettings.isCallRecordPatchInstalled(this)) {
            card.addView(createNote("Call recording patch is not installed in this build."));
            return card;
        }

        swCallRecord = addSwitchRow(card,
                "Automatic call recording",
                "Records both sides of Wi-Fi / mobile data Patched Voice calls to Recordings/Voice calls as .m4a.",
                (btn, checked) -> {
                    if (suppressListeners) return;
                    PatchSettings.setCallRecordEnabled(this, checked);
                    if (checked) {
                        checkCallRecordPermissionsPrompt();
                    }
                });

        return card;
    }

    private View buildDebugCard() {
        LinearLayout card = createCard("Troubleshooting & Debug Log");
        if (!PatchSettings.isDebugLogPatchInstalled(this)) {
            card.addView(createNote("Debug log patch is not installed in this build."));
            return card;
        }

        swDebugLog = addSwitchRow(card,
                "Debug log capture",
                "Live-captures logs to Downloads/morphe-voice-logcat-<time>.txt. With Shizuku authorized (auto-upgrades after cold start), captures unified Voice, MorpheReliability, MorpheWatchdog, Morphe MicroG 8 GCM (McsService / GmsGcmTrigger), HyperOS Greeze/Autostart, and full crash stack traces.",
                (btn, checked) -> {
                    if (suppressListeners) return;
                    setDebugLogEnabled(checked);
                });

        tvDebugLogStatus = createStatusLine();
        card.addView(tvDebugLogStatus);

        return card;
    }

    private View buildPermissionsCard() {
        LinearLayout card = createCard("Permissions & System Status");

        btnPermGrantAll = createActionButton("Grant all permissions (Shizuku)", true);
        LinearLayout.LayoutParams grantAllLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        grantAllLp.bottomMargin = dp(8);
        btnPermGrantAll.setLayoutParams(grantAllLp);
        btnPermGrantAll.setOnClickListener(v -> runGrantAllPermissionsViaShizuku());
        card.addView(btnPermGrantAll);

        tvPermAuditSummary = new TextView(this);
        tvPermAuditSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tvPermAuditSummary.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams auditLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        auditLp.bottomMargin = dp(6);
        tvPermAuditSummary.setLayoutParams(auditLp);
        card.addView(tvPermAuditSummary);

        PermissionRow r1 = createPermissionRow("Default phone app", "Request");
        tvPermDialerBadge = r1.badge;
        btnPermDialer = r1.button;
        btnPermDialer.setOnClickListener(v -> requestDefaultDialer());
        card.addView(r1.view);
        card.addView(buildDivider());

        PermissionRow r2 = createPermissionRow("Phone permissions (Call / State / Numbers)", "Grant");
        tvPermCallBadge = r2.badge;
        btnPermCall = r2.button;
        btnPermCall.setOnClickListener(v -> requestPhoneGroupPermissions());
        card.addView(r2.view);
        card.addView(buildDivider());

        if (Build.VERSION.SDK_INT >= 33) {
            PermissionRow rNotif = createPermissionRow("Notifications (POST_NOTIFICATIONS)", "Grant");
            tvPermNotifBadge = rNotif.badge;
            btnPermNotif = rNotif.button;
            btnPermNotif.setOnClickListener(v -> requestNotificationsPermission());
            card.addView(rNotif.view);
            card.addView(buildDivider());
        }

        PermissionRow rMic = createPermissionRow("Microphone (RECORD_AUDIO)", "Grant");
        tvPermMicBadge = rMic.badge;
        btnPermMic = rMic.button;
        btnPermMic.setOnClickListener(v -> requestRecordAudioPermission());
        card.addView(rMic.view);
        card.addView(buildDivider());

        PermissionRow rOther = createPermissionRow("Other Voice permissions (Call log / Contacts / BT)", "Grant");
        tvPermOtherBadge = rOther.badge;
        btnPermOther = rOther.button;
        btnPermOther.setOnClickListener(v -> requestOtherCallPermissions());
        card.addView(rOther.view);
        card.addView(buildDivider());

        PermissionRow r4 = createPermissionRow("Shizuku", "Authorize");
        tvPermShizukuBadge = r4.badge;
        btnPermShizuku = r4.button;
        btnPermShizuku.setOnClickListener(v -> handleShizukuAction());
        card.addView(r4.view);
        card.addView(buildDivider());

        PermissionRow r5 = createPermissionRow("Morphe MicroG 8", "Open");
        tvPermMicroGBadge = r5.badge;
        btnPermMicroG = r5.button;
        btnPermMicroG.setOnClickListener(v -> openMicroG());
        card.addView(r5.view);

        return card;
    }

    private View buildFooterActions() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        wrap.setLayoutParams(lp);

        Button resetBtn = createActionButton("Reset patch settings to defaults", false);
        resetBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        resetBtn.setOnClickListener(v -> confirmResetDefaults());
        wrap.addView(resetBtn);

        TextView tip = new TextView(this);
        tip.setText("Tip: You can also open Patch settings anytime by long-pressing the Voice icon on your home screen.");
        tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tip.setTextColor(colorTextSecondary);
        tip.setGravity(Gravity.CENTER);
        tip.setPadding(dp(8), dp(12), dp(8), dp(4));
        wrap.addView(tip);

        return wrap;
    }

    // endregion

    // region Refresh & toggle permission prompts.

    private void refreshAll() {
        suppressListeners = true;
        try {
            if (tvEmergencyActiveBadge != null) {
                if (swEmergencyMaster != null) {
                    swEmergencyMaster.setChecked(PatchSettings.isEmergencyEnabled(this));
                    swEmergencyTier1.setChecked(PatchSettings.isEmergencyTier1Enabled(this));
                    swEmergencyTier2.setChecked(PatchSettings.isEmergencyTier2Enabled(this));
                    swEmergencyTier3.setChecked(PatchSettings.isEmergencyTier3Enabled(this));
                    updateEmergencySubStates();
                }
                refreshEmergencyBadge();

                String testNum = PatchSettings.getEffectiveTestNumber(this);
                if (testNum.isEmpty()) {
                    tvTestNumberStatus.setText("Current: Not set (normal 911/emergency behavior)");
                } else {
                    tvTestNumberStatus.setText("Active test number: " + testNum);
                }
                if (etTestNumber != null && !etTestNumber.hasFocus()) {
                    etTestNumber.setText(testNum);
                }

                String lastE = PatchSettings.getLastEmergencyStatus(this);
                long lastETime = PatchSettings.getLastEmergencyTime(this);
                if (lastE.isEmpty()) {
                    tvEmergencyLast.setText("Last emergency/test attempt: none recorded yet");
                } else {
                    tvEmergencyLast.setText("Last attempt (" + formatTime(lastETime) + "): " + lastE);
                }
            }

            refreshReliabilitySection();

            if (swCallRecord != null) {
                swCallRecord.setChecked(PatchSettings.isCallRecordEnabled(this));
            }

            refreshDebugLogStatus();
            refreshPermissionStatuses();
        } finally {
            suppressListeners = false;
        }
    }

    private void refreshEmergencyBadge() {
        if (tvEmergencyActiveBadge == null) return;
        boolean allOn = PatchSettings.isEmergencyEnabled(this)
                && PatchSettings.isEmergencyTier1Enabled(this)
                && PatchSettings.isEmergencyTier2Enabled(this)
                && PatchSettings.isEmergencyTier3Enabled(this);
        if (allOn) {
            styleBadge(tvEmergencyActiveBadge, "ALWAYS ON", true);
        } else {
            styleBadge(tvEmergencyActiveBadge, "DEV OVERRIDE", false);
        }
    }

    private void updateEmergencySubStates() {
        if (swEmergencyMaster == null) return;
        boolean on = swEmergencyMaster.isChecked();
        swEmergencyTier1.setEnabled(on);
        swEmergencyTier2.setEnabled(on);
        swEmergencyTier3.setEnabled(on);
        float alpha = on ? 1.0f : 0.45f;
        swEmergencyTier1.setAlpha(alpha);
        swEmergencyTier2.setAlpha(alpha);
        swEmergencyTier3.setAlpha(alpha);
    }

    private void refreshReliabilitySection() {
        if (tvRelMicroGBadge == null) return;

        final Context app = getApplicationContext();
        final String gmsPkg = PatchSettings.getGmsPackage(this);
        final String gmsVer = CallReliabilityManager.getAppVersionName(this, gmsPkg);
        final boolean gmsInstalled = gmsVer != null;
        final boolean gmsRecommended = gmsInstalled
                && CallReliabilityManager.isVersionAtLeast(gmsVer, 8, 0, 2);

        final boolean shizukuRun = ShizukuBridge.isRunning(this);
        final boolean shizukuAuth = shizukuRun && ShizukuBridge.isAuthorized(this);

        // 1. Morphe MicroG 8 version + reachability probe
        if (!gmsInstalled) {
            microGProbeGen.incrementAndGet();
            styleDangerBadge(tvRelMicroGBadge, "Missing");
            showMicroGMissingWarning();
        } else {
            if (gmsRecommended) {
                styleBadge(tvRelMicroGBadge, "v" + gmsVer, true);
                hideMicroGWarning();
            } else {
                styleBadge(tvRelMicroGBadge, "v" + gmsVer + " (Update!)", false);
                showMicroGOutdatedWarning(gmsVer);
            }
            final int probeId = microGProbeGen.incrementAndGet();
            Thread probeThread = new Thread(() -> {
                final boolean reachable = CallReliabilityManager.isMicroGReachable(app);
                mainHandler.post(() -> {
                    if (probeId != microGProbeGen.get() || isActivityGone()) {
                        return;
                    }
                    if (!reachable) {
                        styleDangerBadge(tvRelMicroGBadge, "Stopped / blocked");
                        if (tvPermMicroGBadge != null) {
                            styleDangerBadge(tvPermMicroGBadge, "Stopped / blocked");
                        }
                        showMicroGBlockedWarning();
                    } else if (!gmsRecommended) {
                        styleBadge(tvRelMicroGBadge, "v" + gmsVer + " (Update!)", false);
                        if (tvPermMicroGBadge != null) {
                            styleBadge(tvPermMicroGBadge, "v" + gmsVer + " (Update!)", false);
                        }
                        showMicroGOutdatedWarning(gmsVer);
                    } else {
                        styleBadge(tvRelMicroGBadge, "v" + gmsVer, true);
                        if (tvPermMicroGBadge != null) {
                            styleBadge(tvPermMicroGBadge, "v" + gmsVer, true);
                        }
                        hideMicroGWarning();
                    }
                });
            }, "MorpheMicroGProbe");
            probeThread.setDaemon(true);
            probeThread.start();
        }

        // Legacy MicroG 7 warning & cleanup button visibility
        boolean legacyInstalled = CallReliabilityManager.getAppVersionName(this, LEGACY_GMS_PKG) != null;
        if (tvLegacyWarning != null) {
            if (legacyInstalled) {
                tvLegacyWarning.setVisibility(View.VISIBLE);
                tvLegacyWarning.setText("Legacy MicroG 7 (" + LEGACY_GMS_PKG + ") is still installed. "
                        + "This build uses Morphe MicroG 8 (" + gmsPkg + "). Use the cleanup button below to revert old MicroG 7 exemptions.");
            } else {
                tvLegacyWarning.setVisibility(View.GONE);
            }
        }
        if (btnRelCleanupLegacy != null) {
            btnRelCleanupLegacy.setVisibility(
                    (legacyInstalled || PatchSettings.isXiaomiDevice()) ? View.VISIBLE : View.GONE);
        }

        if (boxStockVoiceWarning != null) {
            boolean stockVoiceInstalled =
                    CallReliabilityManager.getAppVersionName(this, CallReliabilityManager.STOCK_VOICE_PKG) != null;
            boxStockVoiceWarning.setVisibility(stockVoiceInstalled ? View.VISIBLE : View.GONE);
        }

        // 2. Patched Voice Doze / FSI
        boolean voiceDozeOk = CallReliabilityManager.isSelfIgnoringBatteryOptimizations(this);
        boolean voiceFsiOk = CallReliabilityManager.canUseFullScreenIntent(this);
        if (voiceDozeOk && voiceFsiOk) {
            styleBadge(tvRelVoiceDozeBadge, "Exempt", true);
        } else if (voiceDozeOk) {
            styleBadge(tvRelVoiceDozeBadge, "FSI restricted", false);
        } else if (voiceFsiOk) {
            styleBadge(tvRelVoiceDozeBadge, "Needs setup", false);
        } else {
            styleBadge(tvRelVoiceDozeBadge, "Needs setup", false);
        }

        // 3. Morphe MicroG 8 Doze
        if (!gmsInstalled) {
            microGDozeProbeGen.incrementAndGet();
            styleDangerBadge(tvRelMicroGDozeBadge, "Missing");
        } else if (!shizukuAuth) {
            microGDozeProbeGen.incrementAndGet();
            styleNeutralBadge(tvRelMicroGDozeBadge, "Needs Shizuku");
        } else {
            final int gdProbeId = microGDozeProbeGen.incrementAndGet();
            Thread gdThread = new Thread(() -> {
                final boolean exempt = CallReliabilityManager.isPackageInDozeWhitelistViaShizuku(app, gmsPkg);
                mainHandler.post(() -> {
                    if (gdProbeId != microGDozeProbeGen.get() || isActivityGone()) {
                        return;
                    }
                    styleBadge(tvRelMicroGDozeBadge, exempt ? "Exempt" : "Needs setup", exempt);
                });
            }, "MorpheMicroGDozeProbe");
            gdThread.setDaemon(true);
            gdThread.start();
        }

        // 4. Shizuku
        if (shizukuAuth) {
            styleBadge(tvRelShizukuBadge, "Authorized", true);
        } else if (shizukuRun) {
            styleBadge(tvRelShizukuBadge, "Needs auth", false);
        } else {
            styleBadge(tvRelShizukuBadge, "Not running", false);
        }

        // 5. Native Watchdog
        boolean watchdogOn = PatchSettings.isNativeWatchdogEnabled(this);
        if (tvRelWatchdogBadge != null) {
            if (!watchdogOn) {
                watchdogProbeGen.incrementAndGet();
                styleNeutralBadge(tvRelWatchdogBadge, "Off");
            } else if (!shizukuAuth) {
                watchdogProbeGen.incrementAndGet();
                styleBadge(tvRelWatchdogBadge, "Waiting on Shizuku", false);
            } else {
                final int wdProbeId = watchdogProbeGen.incrementAndGet();
                Thread wdThread = new Thread(() -> {
                    final String pid = CallReliabilityManager.ensureWatchdogRunningAndGetPidViaShizuku(app);
                    mainHandler.post(() -> {
                        if (wdProbeId != watchdogProbeGen.get() || isActivityGone()) {
                            return;
                        }
                        if (pid != null) {
                            styleBadge(tvRelWatchdogBadge, "Active (PID " + pid + ")", true);
                        } else {
                            styleBadge(tvRelWatchdogBadge, "Stopped", false);
                        }
                    });
                }, "MorpheWatchdogProbe");
                wdThread.setDaemon(true);
                wdThread.start();
            }
        }

        // 6. HyperOS Freezer / FCM (Xiaomi devices only)
        if (tvRelHyperOsBadge != null) {
            final int hosProbeId = hyperOsProbeGen.incrementAndGet();
            Thread hosThread = new Thread(() -> {
                final CallReliabilityManager.HyperOsStatus status = CallReliabilityManager.getHyperOsStatus(app);
                mainHandler.post(() -> {
                    if (hosProbeId != hyperOsProbeGen.get() || isActivityGone()) {
                        return;
                    }
                    if (status.isProtected()) {
                        styleBadge(tvRelHyperOsBadge, "Protected", true);
                    } else {
                        styleBadge(tvRelHyperOsBadge, "Needs setup", false);
                    }
                });
            }, "MorpheHyperOsProbe");
            hosThread.setDaemon(true);
            hosThread.start();
        }

        if (swRelWatchdog != null) {
            swRelWatchdog.setChecked(watchdogOn);
        }
        boolean setupApplied = PatchSettings.isReliabilitySetupApplied(this);
        if (swRelAutoReapply != null) {
            swRelAutoReapply.setChecked(setupApplied && PatchSettings.isReliabilityAutoReapplyEnabled(this));
            swRelAutoReapply.setEnabled(setupApplied);
            swRelAutoReapply.setAlpha(setupApplied ? 1.0f : 0.45f);
        }
        if (tvRelLast != null) {
            String last = PatchSettings.getLastReliabilityStatus(this);
            long t = PatchSettings.getLastReliabilityTime(this);
            if (last.isEmpty()) {
                tvRelLast.setText("Last status: run One-tap Setup above to apply exemptions");
            } else {
                tvRelLast.setText("Last event (" + formatTime(t) + "): " + last);
            }
        }
    }

    private void showMicroGOutdatedWarning(String gmsVer) {
        if (boxMicroGWarning == null || tvMicroGWarningText == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorWarnBg);
        bg.setCornerRadius(dp(10));
        boxMicroGWarning.setBackground(bg);
        tvMicroGWarningText.setTextColor(colorWarnText);
        tvMicroGWarningText.setText("Morphe MicroG " + gmsVer + " is outdated. Update to v"
                + CallReliabilityManager.MIN_RECOMMENDED_MICROG
                + "+ to fix McsService foreground crashes, Xiaomi HyperOS GCM reliability, and Voice GMS services.");
        if (btnMicroGWarnPrimary != null) {
            btnMicroGWarnPrimary.setText("Download " + CallReliabilityManager.MIN_RECOMMENDED_MICROG);
            btnMicroGWarnPrimary.setTextColor(colorWarnText);
            btnMicroGWarnPrimary.setOnClickListener(v -> openUrl(CallReliabilityManager.MICROG_RELEASES_URL));
        }
        if (btnMicroGWarnSecondary != null) {
            btnMicroGWarnSecondary.setText("Open MicroG");
            btnMicroGWarnSecondary.setOnClickListener(v -> openMicroG());
        }
        boxMicroGWarning.setVisibility(View.VISIBLE);
    }

    private void showMicroGBlockedWarning() {
        if (boxMicroGWarning == null || tvMicroGWarningText == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorDangerBg);
        bg.setCornerRadius(dp(10));
        boxMicroGWarning.setBackground(bg);
        tvMicroGWarningText.setTextColor(colorDangerText);
        tvMicroGWarningText.setText("Morphe MicroG 8 is installed but not responding in the background. "
                + "Open Morphe MicroG App Info and enable Background autostart + Battery: No restrictions, "
                + "otherwise Patched Voice will miss calls or show 'Network issue'.");
        if (btnMicroGWarnPrimary != null) {
            btnMicroGWarnPrimary.setText("MicroG App Info");
            btnMicroGWarnPrimary.setTextColor(colorDangerText);
            btnMicroGWarnPrimary.setOnClickListener(v -> openAppDetails(PatchSettings.getGmsPackage(this)));
        }
        if (btnMicroGWarnSecondary != null) {
            btnMicroGWarnSecondary.setText("Open MicroG");
            btnMicroGWarnSecondary.setOnClickListener(v -> openMicroG());
        }
        boxMicroGWarning.setVisibility(View.VISIBLE);
    }

    private void showMicroGMissingWarning() {
        if (boxMicroGWarning == null || tvMicroGWarningText == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorDangerBg);
        bg.setCornerRadius(dp(10));
        boxMicroGWarning.setBackground(bg);
        tvMicroGWarningText.setTextColor(colorDangerText);
        tvMicroGWarningText.setText("Morphe MicroG 8 is not installed. Install v"
                + CallReliabilityManager.MIN_RECOMMENDED_MICROG
                + "+ so Patched Voice can sign in and receive incoming calls.");
        if (btnMicroGWarnPrimary != null) {
            btnMicroGWarnPrimary.setText("Download " + CallReliabilityManager.MIN_RECOMMENDED_MICROG);
            btnMicroGWarnPrimary.setTextColor(colorDangerText);
            btnMicroGWarnPrimary.setOnClickListener(v -> openUrl(CallReliabilityManager.MICROG_RELEASES_URL));
        }
        if (btnMicroGWarnSecondary != null) {
            btnMicroGWarnSecondary.setText("Morphe site");
            btnMicroGWarnSecondary.setOnClickListener(v -> openUrl(MICROG_DOWNLOAD_URL));
        }
        boxMicroGWarning.setVisibility(View.VISIBLE);
    }

    private void hideMicroGWarning() {
        if (boxMicroGWarning != null) {
            boxMicroGWarning.setVisibility(View.GONE);
        }
    }

    private boolean isActivityGone() {
        return isFinishing() || (Build.VERSION.SDK_INT >= 17 && isDestroyed());
    }

    private void checkCallRecordPermissionsPrompt() {
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            new AlertDialog.Builder(this)
                    .setTitle("Allow Microphone permission")
                    .setMessage("Automatic call recording needs Microphone permission to record your voice during VoIP calls.")
                    .setPositiveButton("Allow", (d, w) -> requestRecordAudioPermission())
                    .setNegativeButton("Later", null)
                    .show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 23 && Build.VERSION.SDK_INT < 29
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            new AlertDialog.Builder(this)
                    .setTitle("Allow Storage permission")
                    .setMessage("Android 9 and older need Storage permission to save recorded calls.")
                    .setPositiveButton("Allow", (d, w) -> requestPermissions(
                            new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_STORAGE))
                    .setNegativeButton("Later", null)
                    .show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            new AlertDialog.Builder(this)
                    .setTitle("Allow Contacts (optional)")
                    .setMessage("Granting Contacts permission lets saved recordings include the caller's contact name instead of only their phone number.")
                    .setPositiveButton("Allow", (d, w) -> requestPermissions(
                            new String[]{Manifest.permission.READ_CONTACTS}, REQ_READ_CONTACTS))
                    .setNegativeButton("Skip", null)
                    .show();
        }
    }

    private void checkTier1PermissionsPrompt() {
        List<String> missingPhone = CallReliabilityManager.getMissingPhoneGroupPermissions(this);
        if (Build.VERSION.SDK_INT >= 23 && !missingPhone.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Allow Phone permissions")
                    .setMessage("Tier 1 direct emergency placement and incoming calls need all Phone permissions (calling, phone state, and phone numbers).")
                    .setPositiveButton("Allow", (d, w) -> requestPhoneGroupPermissions())
                    .setNegativeButton("Later", null)
                    .show();
            return;
        }
        if (!isDefaultDialer()) {
            new AlertDialog.Builder(this)
                    .setTitle("Set as default phone app")
                    .setMessage("Tier 1 direct emergency placement requires Voice to be set as the default phone app.")
                    .setPositiveButton("Set default", (d, w) -> requestDefaultDialer())
                    .setNegativeButton("Later", null)
                    .show();
        }
    }

    private void checkShizukuPrompt(String featureName) {
        if (ShizukuBridge.isRunning(this)) {
            if (!ShizukuBridge.isAuthorized(this)) {
                new AlertDialog.Builder(this)
                        .setTitle("Authorize Shizuku")
                        .setMessage(featureName + " requires Shizuku authorization. Shizuku is running \u2014 authorize Voice now?")
                        .setPositiveButton("Authorize", (d, w) -> ShizukuBridge.requestPermission(this, REQ_SHIZUKU))
                        .setNegativeButton("Later", null)
                        .show();
            }
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Shizuku is not running")
                .setMessage(featureName + " uses Shizuku to run. Open Shizuku and start the service, then authorize Voice.")
                .setPositiveButton("Open Shizuku", (d, w) -> handleShizukuAction())
                .setNegativeButton("Later", null)
                .show();
    }

    // endregion

    // region Feature actions.

    private void refreshDebugLogStatus() {
        if (swDebugLog == null || tvDebugLogStatus == null) return;
        Bundle status = callVoiceLog("status", null);
        if (status == null) {
            tvDebugLogStatus.setText("Debug log provider unavailable.");
            return;
        }
        boolean en = status.getBoolean("enabled", false);
        boolean run = status.getBoolean("running", false);
        String fileName = status.getString("fileName", "");
        String mode = status.getString("captureMode", "own-uid");
        boolean prev = suppressListeners;
        suppressListeners = true;
        swDebugLog.setChecked(en);
        suppressListeners = prev;

        if (run && fileName != null && !fileName.isEmpty()) {
            tvDebugLogStatus.setText("Recording live (" + mode + ") \u2192 Downloads/" + fileName);
            tvDebugLogStatus.setTextColor(colorOkText);
        } else if (en) {
            tvDebugLogStatus.setText("Enabled (starting log capture...)");
            tvDebugLogStatus.setTextColor(colorAccent);
        } else if (fileName != null && !fileName.isEmpty()) {
            tvDebugLogStatus.setText("Off \u2022 Last saved: Downloads/" + fileName);
            tvDebugLogStatus.setTextColor(colorTextSecondary);
        } else {
            tvDebugLogStatus.setText("Off \u2022 Zero logs written");
            tvDebugLogStatus.setTextColor(colorTextSecondary);
        }
    }

    private void setDebugLogEnabled(boolean enable) {
        Bundle res = callVoiceLog("setEnabled", enable ? "true" : "false");
        if (res == null) {
            Toast.makeText(this, "Could not reach Debug log provider", Toast.LENGTH_SHORT).show();
            return;
        }
        String fileName = res.getString("fileName", "");
        Toast.makeText(this,
                enable
                        ? ("Debug log started: Downloads/" + fileName)
                        : "Debug log stopped and flushed",
                Toast.LENGTH_SHORT).show();
        refreshDebugLogStatus();
    }

    private Bundle callVoiceLog(String method, String arg) {
        try {
            return getContentResolver().call(
                    Uri.parse("content://" + getPackageName() + ".voicelog"),
                    method, arg, null);
        } catch (Throwable t) {
            Log.w(TAG, "VoiceLog IPC failed: " + t.getMessage());
            return null;
        }
    }

    private void onSaveTestNumber() {
        String raw = etTestNumber.getText() == null ? "" : etTestNumber.getText().toString();
        String cleaned = PatchSettings.cleanDialString(raw);
        if (cleaned.isEmpty()) {
            onClearTestNumber();
            return;
        }
        if (EmergencyCallHandler.isRealEmergencyNumber(this, cleaned)) {
            Toast.makeText(this, "That is already a real emergency number \u2014 enter a non-emergency test number.", Toast.LENGTH_LONG).show();
            return;
        }
        PatchSettings.setTestNumber(this, cleaned);
        etTestNumber.clearFocus();
        Toast.makeText(this, "Test emergency number set to " + cleaned, Toast.LENGTH_SHORT).show();
        refreshAll();
    }

    private void onClearTestNumber() {
        PatchSettings.setTestNumber(this, "");
        if (etTestNumber != null) {
            etTestNumber.setText("");
            etTestNumber.clearFocus();
        }
        Toast.makeText(this, "Test emergency number cleared", Toast.LENGTH_SHORT).show();
        refreshAll();
    }

    private interface ReliabilityOp {
        CallReliabilityManager.OpResult run();
    }

    private void runReliabilityBackgroundOp(String progressText, ReliabilityOp op, Runnable afterUi) {
        Toast.makeText(this, progressText, Toast.LENGTH_SHORT).show();
        Thread t = new Thread(() -> {
            final CallReliabilityManager.OpResult res = op.run();
            mainHandler.post(() -> {
                if (isActivityGone()) return;
                if (afterUi != null) afterUi.run();
                refreshAll();
                Toast.makeText(this, res.message, Toast.LENGTH_LONG).show();
            });
        }, "MorpheReliabilityOp");
        t.setDaemon(true);
        t.start();
    }

    private void runOneTapReliabilitySetup() {
        if (!ShizukuBridge.isRunning(this) || !ShizukuBridge.isAuthorized(this)) {
            checkShizukuPrompt("One-tap Call Reliability Setup");
            return;
        }
        if (btnRelSetup != null) {
            btnRelSetup.setEnabled(false);
            btnRelSetup.setText("Applying Call Reliability setup...");
        }
        final Context app = getApplicationContext();
        runReliabilityBackgroundOp(
                "Applying Call Reliability exemptions...",
                () -> CallReliabilityManager.applyReliabilitySetupViaShizuku(app, true),
                () -> {
                    if (btnRelSetup != null) {
                        btnRelSetup.setText("One-tap Call Reliability Setup (Shizuku)");
                        btnRelSetup.setEnabled(true);
                    }
                });
    }

    private void confirmRevertExemptions() {
        if (!ShizukuBridge.isRunning(this) || !ShizukuBridge.isAuthorized(this)) {
            checkShizukuPrompt("Reverting reliability exemptions");
            return;
        }
        String extra = PatchSettings.isXiaomiDevice()
                ? ", and surgically removes Patched Voice & Morphe MicroG 8 from HyperOS MILLET, game allowlist, and aurogon lists"
                : "";
        new AlertDialog.Builder(this)
                .setTitle("Revert all reliability exemptions?")
                .setMessage("Stops the Native Watchdog, disables auto-reapply on open, resets Doze/AppOps/standby overrides for both Patched Voice and Morphe MicroG 8, restores Stock Voice defaults"
                        + extra + ".\n\nAll other apps are untouched.")
                .setPositiveButton("Revert", (d, w) -> {
                    final Context app = getApplicationContext();
                    runReliabilityBackgroundOp(
                            "Reverting reliability exemptions...",
                            () -> CallReliabilityManager.revertReliabilityExemptionsViaShizuku(app),
                            null);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmCleanupLegacyExemptions() {
        if (!ShizukuBridge.isRunning(this) || !ShizukuBridge.isAuthorized(this)) {
            checkShizukuPrompt("Cleaning up legacy MicroG 7 exemptions");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Clean up old v1.0.11 / MicroG 7 exemptions?")
                .setMessage("Reverts old Doze whitelists, appops, standby buckets, and Xiaomi HyperOS per-app whitelists for legacy MicroG 7 ("
                        + LEGACY_GMS_PKG + "), and removes old Xiaomi HyperOS keys for " + getPackageName()
                        + " while keeping current Patched Voice & Morphe MicroG 8 exemptions intact.\n\nAll other apps are untouched.")
                .setPositiveButton("Clean up", (d, w) -> {
                    final Context app = getApplicationContext();
                    runReliabilityBackgroundOp(
                            "Cleaning up legacy exemptions...",
                            () -> CallReliabilityManager.cleanupLegacyV1011ExemptionsViaShizuku(app),
                            null);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showWatchdogDiagnosticsDialog() {
        if (!ShizukuBridge.isRunning(this) || !ShizukuBridge.isAuthorized(this)) {
            checkShizukuPrompt("Watchdog diagnostics");
            return;
        }
        Toast.makeText(this, "Reading Watchdog log & package state...", Toast.LENGTH_SHORT).show();
        final Context app = getApplicationContext();
        Thread t = new Thread(() -> {
            final String text = CallReliabilityManager.readWatchdogDiagnosticsViaShizuku(app);
            mainHandler.post(() -> {
                if (isActivityGone()) return;
                ScrollView scroll = new ScrollView(this);
                TextView tv = new TextView(this);
                tv.setText(text);
                tv.setTypeface(Typeface.MONOSPACE);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                tv.setTextColor(colorTextPrimary);
                tv.setTextIsSelectable(true);
                tv.setPadding(dp(16), dp(12), dp(16), dp(12));
                scroll.addView(tv);
                new AlertDialog.Builder(this)
                        .setTitle("Watchdog Log & Package State")
                        .setView(scroll)
                        .setPositiveButton("Copy", (d, w) -> {
                            try {
                                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                                if (cm != null) {
                                    cm.setPrimaryClip(ClipData.newPlainText("Morphe Watchdog Diagnostics", text));
                                    Toast.makeText(this, "Copied watchdog diagnostics", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Throwable tr) {
                                Toast.makeText(this, "Copy failed: " + tr.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Close", null)
                        .show();
            });
        }, "MorpheWatchdogDiag");
        t.setDaemon(true);
        t.start();
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(this, "Visit " + url, Toast.LENGTH_LONG).show();
        }
    }

    private boolean isDefaultDialer() {
        if (Build.VERSION.SDK_INT < 23) return false;
        try {
            TelecomManager tm = (TelecomManager) getSystemService(Context.TELECOM_SERVICE);
            return tm != null && getPackageName().equals(tm.getDefaultDialerPackage());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private List<String> getOtherCallPermissions() {
        List<String> callCore = CallReliabilityManager.getDeclaredRuntimePermissions(this, false);
        Set<String> covered = new LinkedHashSet<>(CallReliabilityManager.getDeclaredPhoneGroupPermissions(this));
        covered.add(Manifest.permission.RECORD_AUDIO);
        covered.add("android.permission.POST_NOTIFICATIONS");
        List<String> others = new ArrayList<>();
        for (String perm : callCore) {
            if (!covered.contains(perm)) {
                others.add(perm);
            }
        }
        return others;
    }

    private List<String> getMissingPermissionsFrom(List<String> perms) {
        List<String> missing = new ArrayList<>();
        if (Build.VERSION.SDK_INT < 23) return missing;
        for (String perm : perms) {
            if (checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED) {
                missing.add(perm);
            }
        }
        return missing;
    }

    private static String joinShortPermNames(List<String> perms) {
        StringBuilder sb = new StringBuilder();
        for (String perm : perms) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(CallReliabilityManager.shortPermName(perm));
        }
        return sb.toString();
    }

    private static String joinPlainStrings(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(item);
        }
        return sb.toString();
    }

    private void refreshPermissionStatuses() {
        CallReliabilityManager.PermissionAudit audit = CallReliabilityManager.auditPermissions(this);
        int coreTotal = CallReliabilityManager.getDeclaredRuntimePermissions(this, false).size();

        if (tvPermAuditSummary != null) {
            GradientDrawable summaryBg = new GradientDrawable();
            summaryBg.setCornerRadius(dp(10));
            if (audit.missingCallCore.isEmpty() && audit.restrictedAppOps.isEmpty()) {
                summaryBg.setColor(colorOkBg);
                tvPermAuditSummary.setTextColor(colorOkText);
                StringBuilder ok = new StringBuilder("All ")
                        .append(coreTotal).append('/').append(coreTotal)
                        .append(" call & Voice permissions verified granted");
                if (!audit.missingRuntime.isEmpty()) {
                    ok.append(" \u2022 Optional not granted: ").append(joinShortPermNames(audit.missingRuntime));
                }
                tvPermAuditSummary.setText(ok.toString());
            } else {
                boolean severe = !audit.missingCriticalCall.isEmpty() || !audit.restrictedAppOps.isEmpty();
                summaryBg.setColor(severe ? colorDangerBg : colorWarnBg);
                tvPermAuditSummary.setTextColor(severe ? colorDangerText : colorWarnText);
                StringBuilder warn = new StringBuilder();
                if (!audit.missingCallCore.isEmpty()) {
                    warn.append("Missing: ").append(joinShortPermNames(audit.missingCallCore));
                }
                if (!audit.restrictedAppOps.isEmpty()) {
                    if (warn.length() > 0) warn.append('\n');
                    warn.append("OS AppOp blocked: ").append(joinPlainStrings(audit.restrictedAppOps));
                }
                if (audit.phoneGroupGranted > 0 && !audit.missingPhoneGroup.isEmpty()) {
                    warn.append("\nAndroid Settings can still show 'Phone: Allow' when only some Phone permissions are granted.");
                }
                tvPermAuditSummary.setText(warn.toString());
            }
            tvPermAuditSummary.setBackground(summaryBg);
        }

        // 1. Default phone app
        boolean defaultDialer = isDefaultDialer();
        styleBadge(tvPermDialerBadge, defaultDialer ? "Active" : "Not default", defaultDialer);
        btnPermDialer.setText(defaultDialer ? "Settings" : "Set default");

        // 2. Full Phone permission group (CALL_PHONE / READ_PHONE_STATE / READ_PHONE_NUMBERS)
        if (audit.missingPhoneGroup.isEmpty()) {
            styleBadge(tvPermCallBadge, "Granted (" + audit.phoneGroupTotal + "/" + audit.phoneGroupTotal + ")", true);
            btnPermCall.setText("App info");
        } else if (audit.phoneGroupGranted > 0) {
            styleBadge(tvPermCallBadge, "Partial (" + audit.phoneGroupGranted + "/" + audit.phoneGroupTotal + ")", false);
            btnPermCall.setText("Grant");
        } else {
            styleBadge(tvPermCallBadge, "Missing (0/" + audit.phoneGroupTotal + ")", false);
            btnPermCall.setText("Grant");
        }

        // 3. Notifications (Android 13+)
        if (tvPermNotifBadge != null && Build.VERSION.SDK_INT >= 33) {
            boolean hasNotif = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
            styleBadge(tvPermNotifBadge, hasNotif ? "Granted" : "Missing", hasNotif);
            btnPermNotif.setText(hasNotif ? "Settings" : "Grant");
        }

        // 4. Microphone (permission + AppOp check)
        boolean hasMic = Build.VERSION.SDK_INT < 23
                || checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        boolean micAppOpBlocked = false;
        for (String op : audit.restrictedAppOps) {
            if (op.startsWith("RECORD_AUDIO")) {
                micAppOpBlocked = true;
                break;
            }
        }
        if (!hasMic) {
            styleBadge(tvPermMicBadge, "Missing", false);
            btnPermMic.setText("Grant");
        } else if (micAppOpBlocked) {
            styleDangerBadge(tvPermMicBadge, "Blocked (AppOp)");
            btnPermMic.setText("App info");
        } else {
            styleBadge(tvPermMicBadge, "Granted", true);
            btnPermMic.setText("App info");
        }

        // 5. Other Voice permissions (Call log / Contacts / Bluetooth)
        if (tvPermOtherBadge != null && btnPermOther != null) {
            List<String> otherPerms = getOtherCallPermissions();
            List<String> missingOthers = getMissingPermissionsFrom(otherPerms);
            if (missingOthers.isEmpty()) {
                styleBadge(tvPermOtherBadge, "Granted (" + otherPerms.size() + "/" + otherPerms.size() + ")", true);
                btnPermOther.setText("App info");
            } else {
                styleBadge(tvPermOtherBadge, "Missing (" + missingOthers.size() + ")", false);
                btnPermOther.setText("Grant");
            }
        }

        // 6. Shizuku
        boolean shizukuRunning = ShizukuBridge.isRunning(this);
        boolean shizukuAuth = shizukuRunning && ShizukuBridge.isAuthorized(this);
        if (shizukuAuth) {
            styleBadge(tvPermShizukuBadge, "Authorized", true);
            btnPermShizuku.setText("Open");
        } else if (shizukuRunning) {
            styleBadge(tvPermShizukuBadge, "Needs auth", false);
            btnPermShizuku.setText("Authorize");
        } else {
            styleBadge(tvPermShizukuBadge, "Not running", false);
            btnPermShizuku.setText("Open");
        }

        // 7. Morphe MicroG 8
        String gmsPkg = PatchSettings.getGmsPackage(this);
        String gmsVersion = CallReliabilityManager.getAppVersionName(this, gmsPkg);
        boolean gmsInstalled = gmsVersion != null;
        boolean gmsRec = gmsInstalled && CallReliabilityManager.isVersionAtLeast(gmsVersion, 8, 0, 2);
        if (!gmsInstalled) {
            styleDangerBadge(tvPermMicroGBadge, "Not installed");
            btnPermMicroG.setText("Download");
        } else if (!gmsRec) {
            styleBadge(tvPermMicroGBadge, "v" + gmsVersion + " (Update!)", false);
            btnPermMicroG.setText("Update");
        } else {
            styleBadge(tvPermMicroGBadge, "v" + gmsVersion, true);
            btnPermMicroG.setText("Open");
        }
    }

    private void runGrantAllPermissionsViaShizuku() {
        boolean shizukuRunning = ShizukuBridge.isRunning(this);
        boolean shizukuAuth = shizukuRunning && ShizukuBridge.isAuthorized(this);
        if (!shizukuRunning || !shizukuAuth) {
            new AlertDialog.Builder(this)
                    .setTitle(shizukuRunning ? "Authorize Shizuku" : "Shizuku is not running")
                    .setMessage(shizukuRunning
                            ? "Shizuku is running \u2014 authorize Voice to grant all permissions in one tap, or request missing permissions through Android directly."
                            : "Start and authorize Shizuku to grant all permissions in one tap, or request missing permissions through Android directly.")
                    .setPositiveButton(shizukuRunning ? "Authorize Shizuku" : "Open Shizuku",
                            (d, w) -> handleShizukuAction())
                    .setNeutralButton("Request via Android", (d, w) -> requestAllMissingViaAndroid())
                    .setNegativeButton("Cancel", null)
                    .show();
            return;
        }

        if (btnPermGrantAll != null) {
            btnPermGrantAll.setEnabled(false);
            btnPermGrantAll.setText("Granting all permissions...");
        }
        Toast.makeText(this, "Granting all permissions via Shizuku...", Toast.LENGTH_SHORT).show();
        final Context app = getApplicationContext();
        Thread t = new Thread(() -> {
            final CallReliabilityManager.OpResult res =
                    CallReliabilityManager.grantAllPermissionsViaShizuku(app, true);
            mainHandler.post(() -> {
                if (isActivityGone()) return;
                if (btnPermGrantAll != null) {
                    btnPermGrantAll.setText("Grant all permissions (Shizuku)");
                    btnPermGrantAll.setEnabled(true);
                }
                refreshAll();
                Toast.makeText(this, res.message, Toast.LENGTH_LONG).show();
                if (!res.success) {
                    List<String> stillMissing =
                            CallReliabilityManager.auditPermissions(this).missingRuntime;
                    if (!stillMissing.isEmpty()) {
                        new AlertDialog.Builder(this)
                                .setTitle("Some permissions still missing")
                                .setMessage(res.message)
                                .setPositiveButton("Request via Android",
                                        (d, w) -> requestAllMissingViaAndroid())
                                .setNegativeButton("Close", null)
                                .show();
                    }
                }
            });
        }, "MorpheGrantAllPerms");
        t.setDaemon(true);
        t.start();
    }

    private void requestAllMissingViaAndroid() {
        List<String> missing = CallReliabilityManager.auditPermissions(this).missingRuntime;
        if (missing.isEmpty()) {
            Toast.makeText(this, "All permissions are already granted", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                requestPermissions(missing.toArray(new String[0]), REQ_ALL_PERMS);
                return;
            } catch (Throwable ignored) {
            }
        }
        openAppDetails(getPackageName());
    }

    private void requestDefaultDialer() {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                RoleManager rm = getSystemService(RoleManager.class);
                if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_DIALER)
                        && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                    startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_DIALER), REQ_ROLE_DIALER);
                    return;
                }
            }
            if (Build.VERSION.SDK_INT >= 23) {
                Intent change = new Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER);
                change.putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, getPackageName());
                if (change.resolveActivity(getPackageManager()) != null) {
                    startActivityForResult(change, REQ_ROLE_DIALER);
                    return;
                }
            }
            startActivity(new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));
        } catch (Throwable t) {
            openAppDetails(getPackageName());
        }
    }

    private void requestPhoneGroupPermissions() {
        List<String> missingPhone = CallReliabilityManager.getMissingPhoneGroupPermissions(this);
        if (Build.VERSION.SDK_INT >= 23 && !missingPhone.isEmpty()) {
            try {
                requestPermissions(missingPhone.toArray(new String[0]), REQ_CALL_PHONE);
                return;
            } catch (Throwable ignored) {
            }
        }
        openAppDetails(getPackageName());
    }

    private void requestOtherCallPermissions() {
        List<String> missingOthers = getMissingPermissionsFrom(getOtherCallPermissions());
        if (Build.VERSION.SDK_INT >= 23 && !missingOthers.isEmpty()) {
            try {
                requestPermissions(missingOthers.toArray(new String[0]), REQ_OTHER_CALL_PERMS);
                return;
            } catch (Throwable ignored) {
            }
        }
        openAppDetails(getPackageName());
    }

    private void requestNotificationsPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            try {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATIONS);
                return;
            } catch (Throwable ignored) {
            }
        }
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                startActivity(intent);
                return;
            }
        } catch (Throwable ignored) {
        }
        openAppDetails(getPackageName());
    }

    private void requestRecordAudioPermission() {
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            try {
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_RECORD_AUDIO);
                return;
            } catch (Throwable ignored) {
            }
        }
        openAppDetails(getPackageName());
    }

    private void handleShizukuAction() {
        if (ShizukuBridge.isRunning(this) && !ShizukuBridge.isAuthorized(this)) {
            boolean requested = ShizukuBridge.requestPermission(this, REQ_SHIZUKU);
            if (requested) return;
        }
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
            if (launch != null) {
                startActivity(launch);
                return;
            }
        } catch (Throwable ignored) {
        }
        Toast.makeText(this, "Shizuku app is not installed or not running", Toast.LENGTH_SHORT).show();
    }

    private void openMicroG() {
        String gmsPkg = PatchSettings.getGmsPackage(this);
        String gmsVer = CallReliabilityManager.getAppVersionName(this, gmsPkg);
        if (gmsVer == null) {
            openUrl(CallReliabilityManager.MICROG_RELEASES_URL);
            return;
        }
        if (!CallReliabilityManager.isVersionAtLeast(gmsVer, 8, 0, 2)) {
            openUrl(CallReliabilityManager.MICROG_RELEASES_URL);
            return;
        }
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(gmsPkg);
            if (launch != null) {
                startActivity(launch);
                return;
            }
        } catch (Throwable ignored) {
        }
        openAppDetails(gmsPkg);
    }

    private void openAppDetails(String pkg) {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + pkg)));
        } catch (Throwable t) {
            Toast.makeText(this, "Could not open app settings", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmResetDefaults() {
        new AlertDialog.Builder(this)
                .setTitle("Reset patch settings?")
                .setMessage("Restores Call Reliability toggles (stops the Native Watchdog), call recording, Debug log, and custom test emergency number back to their patch defaults. System Doze/AppOps exemptions remain applied until you tap 'Revert all reliability exemptions'.")
                .setPositiveButton("Reset", (d, w) -> {
                    final Context app = getApplicationContext();
                    PatchSettings.resetAll(this);
                    if (ShizukuBridge.isRunning(this) && ShizukuBridge.isAuthorized(this)) {
                        Thread stopWd = new Thread(
                                () -> CallReliabilityManager.stopWatchdogViaShizuku(app),
                                "MorpheWatchdogReset");
                        stopWd.setDaemon(true);
                        stopWd.start();
                    }
                    if (PatchSettings.isDebugLogPatchInstalled(this)) {
                        callVoiceLog("setEnabled", "false");
                    }
                    refreshAll();
                    Toast.makeText(this, "Patch settings reset to defaults", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // endregion

    // region UI component builders.

    private LinearLayout createCard(String sectionTitle) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorCard);
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), colorCardStroke);
        card.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        card.setLayoutParams(lp);

        TextView header = new TextView(this);
        header.setText(sectionTitle);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        header.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        header.setTextColor(colorAccent);
        header.setAllCaps(true);
        header.setPadding(0, 0, 0, dp(8));
        card.addView(header);

        return card;
    }

    private Switch addSwitchRow(
            LinearLayout parent,
            String title,
            String summary,
            CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.rightMargin = dp(12);
        textCol.setLayoutParams(textLp);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        tvTitle.setTextColor(colorTextPrimary);
        textCol.addView(tvTitle);

        TextView tvSummary = new TextView(this);
        tvSummary.setText(summary);
        tvSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tvSummary.setTextColor(colorTextSecondary);
        tvSummary.setPadding(0, dp(2), 0, 0);
        textCol.addView(tvSummary);

        Switch sw = new Switch(this);
        sw.setOnCheckedChangeListener(listener);

        row.addView(textCol);
        row.addView(sw);
        row.setOnClickListener(v -> {
            if (sw.isEnabled()) {
                sw.toggle();
            }
        });
        parent.addView(row);
        return sw;
    }

    private PermissionRow createPermissionRow(String label, String actionLabel) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(9), 0, dp(9));

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.rightMargin = dp(8);
        left.setLayoutParams(leftLp);

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        tvLabel.setTextColor(colorTextPrimary);
        left.addView(tvLabel);

        TextView badge = new TextView(this);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        badge.setPadding(dp(8), dp(2), dp(8), dp(2));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.topMargin = dp(4);
        badge.setLayoutParams(badgeLp);
        left.addView(badge);

        Button btn = createActionButton(actionLabel, false);
        row.addView(left);
        row.addView(btn);
        return new PermissionRow(row, badge, btn);
    }

    private void styleBadge(TextView badge, String text, boolean ok) {
        badge.setText(text);
        badge.setTextColor(ok ? colorOkText : colorWarnText);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ok ? colorOkBg : colorWarnBg);
        bg.setCornerRadius(dp(8));
        badge.setBackground(bg);
    }

    private void styleDangerBadge(TextView badge, String text) {
        badge.setText(text);
        badge.setTextColor(colorDangerText);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorDangerBg);
        bg.setCornerRadius(dp(8));
        badge.setBackground(bg);
    }

    private void styleNeutralBadge(TextView badge, String text) {
        badge.setText(text);
        badge.setTextColor(colorTextSecondary);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorTonalBg);
        bg.setCornerRadius(dp(8));
        badge.setBackground(bg);
    }

    private Button createActionButton(String text, boolean primary) {
        return createStyledButton(text, primary ? colorAccent : colorTonalBg, primary ? colorAccentOn : colorTonalText);
    }

    private Button createDangerButton(String text) {
        return createStyledButton(text, colorDangerBg, colorDangerText);
    }

    private Button createStyledButton(String text, int bgColor, int textColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btn.setTextColor(textColor);
        btn.setMinHeight(dp(38));
        btn.setMinimumHeight(dp(38));
        btn.setMinWidth(dp(72));
        btn.setPadding(dp(14), dp(8), dp(14), dp(8));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(12));
        btn.setBackground(bg);
        if (Build.VERSION.SDK_INT >= 21) {
            btn.setStateListAnimator(null);
        }
        return btn;
    }

    private TextView createNote(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTextColor(colorTextSecondary);
        tv.setPadding(0, dp(6), 0, dp(4));
        return tv;
    }

    private TextView createStatusLine() {
        TextView tv = new TextView(this);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTextColor(colorTextSecondary);
        tv.setPadding(0, dp(8), 0, dp(2));
        return tv;
    }

    private View buildDivider() {
        View d = new View(this);
        d.setBackgroundColor(colorDivider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(4);
        d.setLayoutParams(lp);
        return d;
    }

    @SuppressWarnings("deprecation")
    private int getSystemTopInset(WindowInsets insets) {
        if (insets == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) {
            return insets.getInsets(WindowInsets.Type.systemBars()).top;
        }
        return insets.getSystemWindowInsetTop();
    }

    @SuppressWarnings("deprecation")
    private String getAppVersionName(String pkg) {
        try {
            PackageInfo pi = Build.VERSION.SDK_INT >= 33
                    ? getPackageManager().getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                    : getPackageManager().getPackageInfo(pkg, 0);
            return pi != null && pi.versionName != null ? pi.versionName : "installed";
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String formatTime(long epochMs) {
        if (epochMs <= 0L) return "";
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(epochMs));
    }

    private int dp(int value) {
        return PatchSettings.dp(this, value);
    }

    // endregion
}
