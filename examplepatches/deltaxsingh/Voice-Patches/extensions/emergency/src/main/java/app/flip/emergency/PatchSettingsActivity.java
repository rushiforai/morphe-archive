package app.flip.emergency;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.role.RoleManager;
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
import java.util.Date;
import java.util.Locale;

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

    private static final int[] INTERVAL_PRESETS = {1, 2, 3, 5, 10, 15, 30, 60};

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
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

    private Switch swKeepAliveMaster;
    private Switch swKeepAliveHyperOs;
    private TextView tvKeepAliveInterval;
    private TextView tvKeepAliveLast;
    private Button btnRunKeepAlive;
    private Button btnRevertKeepAlive;

    private Switch swCallWake;
    private Switch swCallRecord;

    private Switch swDebugLog;
    private TextView tvDebugLogStatus;

    private TextView tvPermDialerBadge;
    private Button btnPermDialer;
    private TextView tvPermCallBadge;
    private Button btnPermCall;
    private TextView tvPermOverlayBadge;
    private Button btnPermOverlay;
    private TextView tvPermNotifBadge;
    private Button btnPermNotif;
    private TextView tvPermMicBadge;
    private Button btnPermMic;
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

        content.addView(buildEmergencyCard());
        content.addView(buildKeepAliveCard());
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

    private View buildKeepAliveCard() {
        LinearLayout card = createCard("MicroG RE Keep-Alive (Per-App)");
        if (!PatchSettings.isKeepAlivePatchInstalled(this)) {
            card.addView(createNote("MicroG RE keep-alive patch is not installed in this build."));
            return card;
        }

        swKeepAliveMaster = addSwitchRow(card,
                "Keep MicroG RE Cloud Messaging alive",
                "Uses Shizuku to keep only MicroG RE and patched Voice exempt from background freezing and periodically nudges MCS.",
                (btn, checked) -> {
                    if (suppressListeners) return;
                    PatchSettings.setKeepAliveEnabled(this, checked);
                    MicroGKeepAlive.onSettingsChanged(this);
                    updateKeepAliveSubStates();
                    mainHandler.postDelayed(this::refreshKeepAliveStatus, 800);
                    if (checked) {
                        checkShizukuPrompt("MicroG RE keep-alive");
                    }
                });

        card.addView(buildDivider());

        swKeepAliveHyperOs = addSwitchRow(card,
                "HyperOS per-app freeze & network whitelist",
                PatchSettings.isXiaomiDevice()
                        ? "Appends only MicroG RE and patched Voice to Xiaomi HyperOS per-app whitelists."
                        : "Applies on Xiaomi/Redmi/POCO HyperOS devices only (no-op on this device).",
                (btn, checked) -> {
                    if (suppressListeners) return;
                    PatchSettings.setKeepAliveHyperOsEnabled(this, checked);
                    if (PatchSettings.isKeepAliveEnabled(this)) {
                        MicroGKeepAlive.onSettingsChanged(this);
                    }
                    if (checked) {
                        checkShizukuPrompt("HyperOS per-app whitelist");
                    }
                });

        // Heartbeat interval row
        LinearLayout intervalRow = new LinearLayout(this);
        intervalRow.setOrientation(LinearLayout.HORIZONTAL);
        intervalRow.setGravity(Gravity.CENTER_VERTICAL);
        intervalRow.setPadding(0, dp(10), 0, dp(10));

        LinearLayout intervalTextCol = new LinearLayout(this);
        intervalTextCol.setOrientation(LinearLayout.VERTICAL);
        intervalTextCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView intervalLabel = new TextView(this);
        intervalLabel.setText("MicroG RE heartbeat interval");
        intervalLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        intervalLabel.setTextColor(colorTextPrimary);
        intervalTextCol.addView(intervalLabel);

        tvKeepAliveInterval = new TextView(this);
        tvKeepAliveInterval.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tvKeepAliveInterval.setTextColor(colorTextSecondary);
        intervalTextCol.addView(tvKeepAliveInterval);

        Button changeIntervalBtn = createActionButton("Change", false);
        changeIntervalBtn.setOnClickListener(v -> showIntervalPickerDialog());

        intervalRow.addView(intervalTextCol);
        intervalRow.addView(changeIntervalBtn);
        card.addView(intervalRow);

        tvKeepAliveLast = createStatusLine();
        card.addView(tvKeepAliveLast);

        btnRunKeepAlive = createActionButton("Run MicroG RE keep-alive now", true);
        LinearLayout.LayoutParams runLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        runLp.topMargin = dp(8);
        btnRunKeepAlive.setLayoutParams(runLp);
        btnRunKeepAlive.setOnClickListener(v -> runKeepAliveNow());
        card.addView(btnRunKeepAlive);

        btnRevertKeepAlive = createDangerButton("Disable & revert all MicroG RE exemptions");
        LinearLayout.LayoutParams revLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        revLp.topMargin = dp(8);
        btnRevertKeepAlive.setLayoutParams(revLp);
        btnRevertKeepAlive.setOnClickListener(v -> confirmRevertKeepAlive());
        card.addView(btnRevertKeepAlive);

        card.addView(createNote("Use Revert to cleanly clear Doze, appops, standby bucket, and HyperOS per-app whitelists for MicroG RE & Voice (e.g. to test battery drain)."));

        return card;
    }

    private View buildCallsCard() {
        LinearLayout card = createCard("Calls & Notifications");
        boolean hasWake = PatchSettings.isCallWakePatchInstalled(this);
        boolean hasRecord = PatchSettings.isCallRecordPatchInstalled(this);

        if (!hasWake && !hasRecord) {
            card.addView(createNote("Incoming call fix and Call recording patches are not installed in this build."));
            return card;
        }

        if (hasWake) {
            swCallWake = addSwitchRow(card,
                    "Incoming call overlay fix",
                    "Shows a brief invisible 1\u00d71 overlay when an incoming call push arrives so Voice can ring via MicroG RE.",
                    (btn, checked) -> {
                        if (suppressListeners) return;
                        PatchSettings.setCallWakeEnabled(this, checked);
                        if (checked) {
                            checkCallWakePermissionsPrompt();
                        }
                    });
        }

        if (hasWake && hasRecord) {
            card.addView(buildDivider());
        }

        if (hasRecord) {
            swCallRecord = addSwitchRow(card,
                    "Automatic call recording",
                    "Records both sides of Wi-Fi / mobile data Voice calls to Recordings/Voice calls as .m4a.",
                    (btn, checked) -> {
                        if (suppressListeners) return;
                        PatchSettings.setCallRecordEnabled(this, checked);
                        if (checked) {
                            checkCallRecordPermissionsPrompt();
                        }
                    });
        }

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
                "Live-captures this app's own logcat and incoming push payloads to Downloads/morphe-voice-logcat-<time>.txt. Toggle off anytime to flush and stop.",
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

        PermissionRow r1 = createPermissionRow("Default phone app", "Request");
        tvPermDialerBadge = r1.badge;
        btnPermDialer = r1.button;
        btnPermDialer.setOnClickListener(v -> requestDefaultDialer());
        card.addView(r1.view);
        card.addView(buildDivider());

        PermissionRow r2 = createPermissionRow("Phone permission (CALL_PHONE)", "Grant");
        tvPermCallBadge = r2.badge;
        btnPermCall = r2.button;
        btnPermCall.setOnClickListener(v -> requestCallPhonePermission());
        card.addView(r2.view);
        card.addView(buildDivider());

        PermissionRow r3 = createPermissionRow("Appear on top (overlay)", "Open");
        tvPermOverlayBadge = r3.badge;
        btnPermOverlay = r3.button;
        btnPermOverlay.setOnClickListener(v -> openOverlayPermission());
        card.addView(r3.view);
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

        PermissionRow r4 = createPermissionRow("Shizuku", "Authorize");
        tvPermShizukuBadge = r4.badge;
        btnPermShizuku = r4.button;
        btnPermShizuku.setOnClickListener(v -> handleShizukuAction());
        card.addView(r4.view);
        card.addView(buildDivider());

        PermissionRow r5 = createPermissionRow("MicroG RE", "Open");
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

            if (swKeepAliveMaster != null) {
                swKeepAliveMaster.setChecked(PatchSettings.isKeepAliveEnabled(this));
                swKeepAliveHyperOs.setChecked(PatchSettings.isKeepAliveHyperOsEnabled(this));
                int mins = PatchSettings.getKeepAliveIntervalMinutes(this);
                tvKeepAliveInterval.setText("Every " + mins + (mins == 1 ? " minute" : " minutes"));
                updateKeepAliveSubStates();
                refreshKeepAliveStatus();
            }

            if (swCallWake != null) {
                swCallWake.setChecked(PatchSettings.isCallWakeEnabled(this));
            }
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

    private void updateKeepAliveSubStates() {
        if (swKeepAliveMaster == null) return;
        boolean on = swKeepAliveMaster.isChecked();
        swKeepAliveHyperOs.setEnabled(on);
        swKeepAliveHyperOs.setAlpha(on ? 1.0f : 0.45f);
        if (btnRunKeepAlive != null) {
            btnRunKeepAlive.setEnabled(on);
            btnRunKeepAlive.setAlpha(on ? 1.0f : 0.45f);
        }
    }

    private void checkCallWakePermissionsPrompt() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            new AlertDialog.Builder(this)
                    .setTitle("Allow \"Appear on top\"")
                    .setMessage("Incoming call overlay fix requires \"Appear on top\" so Voice can wake and ring when MicroG RE delivers an incoming call push.")
                    .setPositiveButton("Open setting", (d, w) -> openOverlayPermission())
                    .setNegativeButton("Later", null)
                    .show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            new AlertDialog.Builder(this)
                    .setTitle("Allow Notifications")
                    .setMessage("Notifications permission is currently off. Allow it so incoming call and text notifications from MicroG RE can appear.")
                    .setPositiveButton("Allow", (d, w) -> requestNotificationsPermission())
                    .setNegativeButton("Later", null)
                    .show();
        }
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
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            new AlertDialog.Builder(this)
                    .setTitle("Allow Phone permission")
                    .setMessage("Tier 1 direct emergency placement needs CALL_PHONE permission.")
                    .setPositiveButton("Allow", (d, w) -> requestCallPhonePermission())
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

    private void refreshKeepAliveStatus() {
        if (tvKeepAliveLast == null) return;
        String last = PatchSettings.getLastKeepAliveStatus(this);
        long t = PatchSettings.getLastKeepAliveTime(this);
        if (last.isEmpty()) {
            tvKeepAliveLast.setText("Last tick: waiting for first tick");
        } else {
            tvKeepAliveLast.setText("Last tick (" + formatTime(t) + "): " + last);
        }
    }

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
        boolean prev = suppressListeners;
        suppressListeners = true;
        swDebugLog.setChecked(en);
        suppressListeners = prev;

        if (run && fileName != null && !fileName.isEmpty()) {
            tvDebugLogStatus.setText("Recording live \u2192 Downloads/" + fileName);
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

    private void showIntervalPickerDialog() {
        String[] labels = new String[INTERVAL_PRESETS.length];
        int current = PatchSettings.getKeepAliveIntervalMinutes(this);
        int selected = -1;
        for (int i = 0; i < INTERVAL_PRESETS.length; i++) {
            int m = INTERVAL_PRESETS[i];
            labels[i] = m + (m == 1 ? " minute" : " minutes") + (m == 3 ? " (default)" : "");
            if (m == current) selected = i;
        }
        new AlertDialog.Builder(this)
                .setTitle("MicroG RE heartbeat interval")
                .setSingleChoiceItems(labels, selected, (dialog, which) -> {
                    int chosen = INTERVAL_PRESETS[which];
                    PatchSettings.setKeepAliveIntervalMinutes(this, chosen);
                    MicroGKeepAlive.scheduleNextTick(this);
                    dialog.dismiss();
                    refreshAll();
                    Toast.makeText(this, "MicroG RE heartbeat set to " + chosen + " min", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void runKeepAliveNow() {
        if (!ShizukuBridge.isRunning(this) || !ShizukuBridge.isAuthorized(this)) {
            checkShizukuPrompt("MicroG RE keep-alive");
            return;
        }
        if (btnRunKeepAlive != null) {
            btnRunKeepAlive.setEnabled(false);
            btnRunKeepAlive.setText("Running MicroG RE keep-alive...");
        }
        final Context app = getApplicationContext();
        Thread t = new Thread(() -> {
            final String result = MicroGKeepAlive.runTick(app, true);
            mainHandler.post(() -> {
                if (isFinishing()) return;
                if (btnRunKeepAlive != null) {
                    btnRunKeepAlive.setText("Run MicroG RE keep-alive now");
                    btnRunKeepAlive.setEnabled(PatchSettings.isKeepAliveEnabled(this));
                }
                refreshKeepAliveStatus();
                refreshPermissionStatuses();
                Toast.makeText(this, result, Toast.LENGTH_SHORT).show();
            });
        }, "MorpheManualKeepAlive");
        t.setDaemon(true);
        t.start();
    }

    private void confirmRevertKeepAlive() {
        if (!ShizukuBridge.isRunning(this) || !ShizukuBridge.isAuthorized(this)) {
            checkShizukuPrompt("Reverting MicroG RE exemptions");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Revert all MicroG RE exemptions?")
                .setMessage("This will turn OFF MicroG RE keep-alive, cancel scheduled heartbeats, and reset OS Doze whitelists, appops, standby buckets, and Xiaomi HyperOS per-app freeze/network whitelists back to defaults for ONLY MicroG RE and patched Google Voice.\n\nOther apps are untouched. Useful for testing battery drain or rolling back completely.")
                .setPositiveButton("Revert & disable", (d, w) -> executeRevertKeepAlive())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void executeRevertKeepAlive() {
        if (btnRevertKeepAlive != null) {
            btnRevertKeepAlive.setEnabled(false);
            btnRevertKeepAlive.setText("Reverting exemptions...");
        }
        final Context app = getApplicationContext();
        Thread t = new Thread(() -> {
            final MicroGKeepAlive.RevertResult result = MicroGKeepAlive.revertAllExemptions(app);
            mainHandler.post(() -> {
                if (isFinishing()) return;
                if (btnRevertKeepAlive != null) {
                    btnRevertKeepAlive.setText("Disable & revert all MicroG RE exemptions");
                    btnRevertKeepAlive.setEnabled(true);
                }
                refreshAll();
                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
            });
        }, "MorpheRevertKeepAlive");
        t.setDaemon(true);
        t.start();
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

    private void refreshPermissionStatuses() {
        // 1. Default phone app
        boolean defaultDialer = isDefaultDialer();
        styleBadge(tvPermDialerBadge, defaultDialer ? "Active" : "Not default", defaultDialer);
        btnPermDialer.setText(defaultDialer ? "Settings" : "Set default");

        // 2. CALL_PHONE
        boolean hasCallPhone = Build.VERSION.SDK_INT < 23
                || checkSelfPermission(Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED;
        styleBadge(tvPermCallBadge, hasCallPhone ? "Granted" : "Missing", hasCallPhone);
        btnPermCall.setText(hasCallPhone ? "App info" : "Grant");

        // 3. Appear on top
        boolean hasOverlay = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this);
        styleBadge(tvPermOverlayBadge, hasOverlay ? "Granted" : "Missing", hasOverlay);
        btnPermOverlay.setText(hasOverlay ? "Manage" : "Allow");

        // 4. Notifications (Android 13+)
        if (tvPermNotifBadge != null && Build.VERSION.SDK_INT >= 33) {
            boolean hasNotif = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
            styleBadge(tvPermNotifBadge, hasNotif ? "Granted" : "Missing", hasNotif);
            btnPermNotif.setText(hasNotif ? "Settings" : "Grant");
        }

        // 5. Microphone
        boolean hasMic = Build.VERSION.SDK_INT < 23
                || checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        styleBadge(tvPermMicBadge, hasMic ? "Granted" : "Missing", hasMic);
        btnPermMic.setText(hasMic ? "App info" : "Grant");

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

        // 7. MicroG RE
        String gmsPkg = PatchSettings.getGmsPackage(this);
        String gmsVersion = getAppVersionName(gmsPkg);
        boolean gmsInstalled = gmsVersion != null;
        styleBadge(tvPermMicroGBadge, gmsInstalled ? ("v" + gmsVersion) : "Not installed", gmsInstalled);
        btnPermMicroG.setText(gmsInstalled ? "Open" : "Info");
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

    private void requestCallPhonePermission() {
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            try {
                requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, REQ_CALL_PHONE);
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

    private void openOverlayPermission() {
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
                return;
            }
        } catch (Throwable ignored) {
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
                .setMessage("Restores all feature switches, heartbeat interval, and custom test emergency number back to their patch defaults.")
                .setPositiveButton("Reset", (d, w) -> {
                    PatchSettings.resetAll(this);
                    if (PatchSettings.isKeepAlivePatchInstalled(this)) {
                        MicroGKeepAlive.onSettingsChanged(this);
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
