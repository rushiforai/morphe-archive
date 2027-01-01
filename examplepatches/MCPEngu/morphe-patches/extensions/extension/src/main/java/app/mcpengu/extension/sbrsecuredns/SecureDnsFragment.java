package app.mcpengu.extension.sbrsecuredns;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Browser;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.sec.android.app.sbrowser.common.settings.PreferenceFragmentCustom;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * Full Chromium-style {@code "Use secure DNS"} settings sub-screen hosted inside Samsung Internet's
 * {@code SettingsActivity} ({@code More menu -> Settings -> Security and privacy -> Use secure DNS}).
 *
 * <p>Mirrors Chromium Android's {@code org.chromium.chrome.browser.privacy.secure_dns.SecureDnsSettings}
 * while rendering 100% with Samsung One UI / SESL preference widgets:
 * <ul>
 *   <li>{@code MainSwitchPreference} On / Off bar</li>
 *   <li>{@code DescriptionPreference} Secure DNS explanation</li>
 *   <li>{@code CheckBoxPreferenceRadio} mode selector:
 *       {@code "Use your current service provider"} ({@code automatic}) vs
 *       {@code "Choose another provider"} ({@code secure})</li>
 *   <li>{@code "DNS provider"} picker with all 10 built-in Chromium 148 DoH providers +
 *       {@code "Custom"}, {@code "View privacy policy"}, and {@code "Custom provider URL"} with
 *       RFC 8484 template validation and live DoH server reachability probing.</li>
 * </ul>
 */
public class SecureDnsFragment extends PreferenceFragmentCustom {

    private static final String KEY_SWITCH = "pref_secure_dns_enabled_switch";
    private static final String KEY_TOP_SPACER = "pref_secure_dns_top_spacer";
    private static final String KEY_DESC = "pref_secure_dns_description";
    private static final String KEY_MODE_SPACER = "pref_secure_dns_mode_spacer";
    private static final String KEY_RADIO_AUTOMATIC = "pref_secure_dns_mode_automatic";
    private static final String KEY_RADIO_SECURE = "pref_secure_dns_mode_secure";
    private static final String KEY_PROVIDER_HEADER = "pref_secure_dns_provider_header";
    private static final String KEY_PROVIDER_PICKER = "pref_secure_dns_provider_picker";
    private static final String KEY_PRIVACY_POLICY = "pref_secure_dns_privacy_policy";
    private static final String KEY_CUSTOM_URL = "pref_secure_dns_custom_url";

    private View mRootView;
    private Object mMainSwitch;
    private Object mRadioAutomatic;
    private Object mRadioSecure;
    private Object mProviderHeader;
    private Object mProviderPicker;
    private Object mPrivacyPolicyRow;
    private Object mCustomUrlRow;

    private boolean mSuppressSwitchCallback;
    private int mProbeGeneration;
    /** Null = not probed / probing, Boolean.TRUE = reachable, Boolean.FALSE = unreachable. */
    private Boolean mCustomProbeReachable;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Activity activity = SecureDnsPrivacyRow.activityOf(this);
        if (activity == null) return;

        int emptyXml = SecureDnsPrivacyRow.resolveResId(activity, "empty_preference_screen", "xml");
        if (emptyXml != 0) {
            SecureDnsPrivacyRow.invoke(this, "addPreferencesFromResource", emptyXml);
        }

        Object screen = SecureDnsPrivacyRow.invoke(this, "getPreferenceScreen");
        if (screen == null) return;

        buildPreferences(activity, screen);
        refreshUiFromState(activity, screen, true);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    }

    @Override
    public void onViewCreated(final View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mRootView = view;
        updateToolbarAndAppBar();
        if (view != null) {
            view.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (view.getViewTreeObserver().isAlive()) {
                        view.getViewTreeObserver().removeOnPreDrawListener(this);
                    }
                    return !fixMainSwitchChrome(view);
                }
            });
            view.post(() -> {
                updateToolbarAndAppBar();
                fixMainSwitchChrome(view);
            });
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        updateToolbarAndAppBar();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateToolbarAndAppBar();
        Activity activity = SecureDnsPrivacyRow.activityOf(this);
        Object screen = SecureDnsPrivacyRow.invoke(this, "getPreferenceScreen");
        if (activity != null && screen != null) {
            ensureFillerAtBottom(screen);
            refreshUiFromState(activity, screen, false);
        }
        fixMainSwitchChrome(mRootView);
    }

    @Override
    public void onDestroy() {
        mRootView = null;
        super.onDestroy();
    }

    @Override
    public String getScreenID() {
        return "510";
    }

    @Override
    public String getNavigateUpID() {
        return "";
    }

    private void updateToolbarAndAppBar() {
        Activity activity = SecureDnsPrivacyRow.activityOf(this);
        if (activity == null) return;
        activity.setTitle("Use secure DNS");
        try {
            Object appBar = null;
            try {
                appBar = activity.getClass().getMethod("getAppbarLayout").invoke(activity);
            } catch (Throwable ignored) {
                appBar = activity.getClass().getMethod("getAppBarLayout").invoke(activity);
            }
            if (appBar instanceof View) {
                appBar.getClass().getMethod("seslSetAllowStateToHide", boolean.class)
                        .invoke(appBar, false);
            }
        } catch (Throwable ignored) {
        }
    }

    private void buildPreferences(final Activity activity, final Object screen) {
        Context prefCtx = SecureDnsPrivacyRow.contextFromScreen(screen, activity);
        SecureDnsManager.Config initialCfg = SecureDnsManager.load(activity);

        // IMPORTANT: Do NOT set explicit small order numbers on preferences here!
        // PreferenceGroup.addPreference() only increments mCurrentPreferenceOrder when
        // preference.getOrder() == Integer.MAX_VALUE. Leaving default ordering assigns 0..9 in
        // insertion order so SettingsActivity.onResume -> FragmentCommonHelper.addFillerPref()
        // places settings_filler_category (135px bottom inset) at order 10 (the bottom of the
        // screen) instead of order 0 (between the toolbar and MainSwitchPreference).

        // 1. Top One UI MainSwitchPreference bar
        try {
            mMainSwitch = Class.forName(
                            "com.sec.android.app.sbrowser.common.settings.MainSwitchPreference")
                    .getConstructor(Context.class)
                    .newInstance(prefCtx);
            SecureDnsPrivacyRow.invoke(mMainSwitch, "setKey", (Object) KEY_SWITCH);
            SecureDnsPrivacyRow.invoke(mMainSwitch, "setTitle", (Object) "Use secure DNS");
            SecureDnsPrivacyRow.invoke(screen, "addPreference", mMainSwitch);
            // Set initial persisted boolean AFTER adding to screen so PreferenceManager's
            // SharedPreferences backs MainSwitchPreference.onBindViewHolder().
            SecureDnsPrivacyRow.invoke(mMainSwitch, "setChecked", initialCfg.isEnabled());
            SecureDnsPrivacyRow.invoke(mMainSwitch, "updateSwitchState", initialCfg.isEnabled());
            setChangeListener(mMainSwitch, newValue -> {
                if (mSuppressSwitchCallback) return true;
                boolean on = Boolean.TRUE.equals(newValue);
                onMainSwitchToggled(activity, screen, on);
                return true;
            });
        } catch (Throwable t) {
            SecureDnsManager.log("MainSwitchPreference creation failed: " + t);
        }

        // Spacer between MainSwitchPreference and DescriptionPreference (matches
        // shopping_assistant_preferences.xml so description starts at the exact One UI offset).
        Object topSpacer = newPreferenceCategory(prefCtx);
        if (topSpacer != null) {
            SecureDnsPrivacyRow.invoke(topSpacer, "setKey", (Object) KEY_TOP_SPACER);
            SecureDnsPrivacyRow.invoke(topSpacer, "setPersistent", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(topSpacer, "setSelectable", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(topSpacer, "setTitle", (Object) "");
            SecureDnsPrivacyRow.invoke(screen, "addPreference", topSpacer);
        }

        // 2. DescriptionPreference (Chromium's exact Secure DNS description)
        try {
            Object desc = Class.forName(
                            "com.sec.android.app.sbrowser.common.settings.DescriptionPreference")
                    .getConstructor(Context.class)
                    .newInstance(prefCtx);
            SecureDnsPrivacyRow.invoke(desc, "setKey", (Object) KEY_DESC);
            SecureDnsPrivacyRow.invoke(desc, "setPersistent", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(desc, "setTitle", (Object)
                    "Make it harder for people with access to your internet traffic to see which "
                            + "sites you visit. Samsung Browser uses a secure connection to look "
                            + "up a site's IP address in the DNS (Domain Name System).");
            SecureDnsPrivacyRow.invoke(screen, "addPreference", desc);
        } catch (Throwable t) {
            SecureDnsManager.log("DescriptionPreference creation failed: " + t);
        }

        // 3. Mode selection card: Automatic vs Secure
        Object modeSpacer = newPreferenceCategory(prefCtx);
        if (modeSpacer != null) {
            SecureDnsPrivacyRow.invoke(modeSpacer, "setKey", (Object) KEY_MODE_SPACER);
            SecureDnsPrivacyRow.invoke(modeSpacer, "setPersistent", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(modeSpacer, "setSelectable", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(modeSpacer, "setTitle", (Object) "");
            SecureDnsPrivacyRow.invoke(screen, "addPreference", modeSpacer);
        }

        try {
            Class<?> radioCls = Class.forName(
                    "com.sec.android.app.sbrowser.settings.CheckBoxPreferenceRadio");
            mRadioAutomatic = radioCls
                    .getConstructor(Context.class, String.class, String.class, Class.class)
                    .newInstance(prefCtx, "Use your current service provider",
                            KEY_RADIO_AUTOMATIC, SecureDnsFragment.class);
            SecureDnsPrivacyRow.invoke(mRadioAutomatic, "setPersistent", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(mRadioAutomatic, "setPreferenceSummary",
                    (Object) "Secure DNS might not be available all the time");
            SecureDnsPrivacyRow.invoke(mRadioAutomatic, "setDivideVisibility", Boolean.TRUE);
            SecureDnsPrivacyRow.setClickListener(mRadioAutomatic,
                    () -> onModeSelected(activity, screen, SecureDnsManager.MODE_AUTOMATIC));
            SecureDnsPrivacyRow.invoke(screen, "addPreference", mRadioAutomatic);

            mRadioSecure = radioCls
                    .getConstructor(Context.class, String.class, String.class, Class.class)
                    .newInstance(prefCtx, "Choose another provider",
                            KEY_RADIO_SECURE, SecureDnsFragment.class);
            SecureDnsPrivacyRow.invoke(mRadioSecure, "setPersistent", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(mRadioSecure, "setDivideVisibility", Boolean.FALSE);
            SecureDnsPrivacyRow.setClickListener(mRadioSecure,
                    () -> onModeSelected(activity, screen, SecureDnsManager.MODE_SECURE));
            SecureDnsPrivacyRow.invoke(screen, "addPreference", mRadioSecure);
        } catch (Throwable t) {
            SecureDnsManager.log("CheckBoxPreferenceRadio creation failed: " + t);
        }

        // 4. Provider configuration card (shown when "Choose another provider" is selected)
        mProviderHeader = newPreferenceCategory(prefCtx);
        if (mProviderHeader != null) {
            SecureDnsPrivacyRow.invoke(mProviderHeader, "setKey", (Object) KEY_PROVIDER_HEADER);
            SecureDnsPrivacyRow.invoke(mProviderHeader, "setPersistent", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(mProviderHeader, "setSelectable", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(mProviderHeader, "setTitle", (Object) "Provider");
            SecureDnsPrivacyRow.invoke(mProviderHeader, "seslSetSubheaderRoundedBackground", 15);
            SecureDnsPrivacyRow.invoke(screen, "addPreference", mProviderHeader);
        }

        try {
            mProviderPicker = SecureDnsPrivacyRow.newPreferenceCustom(prefCtx);
            SecureDnsPrivacyRow.invoke(mProviderPicker, "setKey", (Object) KEY_PROVIDER_PICKER);
            SecureDnsPrivacyRow.invoke(mProviderPicker, "setPersistent", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(mProviderPicker, "setTitle", (Object) "DNS provider");
            SecureDnsPrivacyRow.setClickListener(mProviderPicker,
                    () -> showProviderPickerDialog(activity, screen));
            SecureDnsPrivacyRow.invoke(screen, "addPreference", mProviderPicker);

            mPrivacyPolicyRow = SecureDnsPrivacyRow.newPreferenceCustom(prefCtx);
            SecureDnsPrivacyRow.invoke(mPrivacyPolicyRow, "setKey", (Object) KEY_PRIVACY_POLICY);
            SecureDnsPrivacyRow.invoke(mPrivacyPolicyRow, "setPersistent", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(mPrivacyPolicyRow, "setTitle", (Object) "View privacy policy");
            SecureDnsPrivacyRow.setClickListener(mPrivacyPolicyRow,
                    () -> openCurrentProviderPrivacyPolicy(activity));
            SecureDnsPrivacyRow.invoke(screen, "addPreference", mPrivacyPolicyRow);

            mCustomUrlRow = SecureDnsPrivacyRow.newPreferenceCustom(prefCtx);
            SecureDnsPrivacyRow.invoke(mCustomUrlRow, "setKey", (Object) KEY_CUSTOM_URL);
            SecureDnsPrivacyRow.invoke(mCustomUrlRow, "setPersistent", Boolean.FALSE);
            SecureDnsPrivacyRow.invoke(mCustomUrlRow, "setTitle", (Object) "Custom provider URL");
            SecureDnsPrivacyRow.setClickListener(mCustomUrlRow,
                    () -> showCustomUrlDialog(activity, screen));
            SecureDnsPrivacyRow.invoke(screen, "addPreference", mCustomUrlRow);
        } catch (Throwable t) {
            SecureDnsManager.log("Provider preference rows failed: " + t);
        }
    }

    private void onMainSwitchToggled(Activity activity, Object screen, boolean enabled) {
        SecureDnsManager.Config cfg = SecureDnsManager.load(activity);
        if (enabled) {
            cfg.mode = SecureDnsManager.MODE_SECURE.equals(cfg.lastOnMode)
                    ? SecureDnsManager.MODE_SECURE
                    : SecureDnsManager.MODE_AUTOMATIC;
        } else {
            cfg.mode = SecureDnsManager.MODE_OFF;
        }
        SecureDnsManager.saveAndApply(activity, cfg);
        refreshUiFromState(activity, screen, true);
    }

    private void onModeSelected(Activity activity, Object screen, String targetMode) {
        SecureDnsManager.Config cfg = SecureDnsManager.load(activity);
        if (!cfg.isEnabled()) return;
        cfg.mode = targetMode;
        cfg.lastOnMode = targetMode;
        SecureDnsManager.saveAndApply(activity, cfg);
        refreshUiFromState(activity, screen, true);
        if (SecureDnsManager.MODE_SECURE.equals(targetMode)
                && cfg.providerIndex < 0
                && SecureDnsProviders.validateTemplates(cfg.customTemplate) == null) {
            showCustomUrlDialog(activity, screen);
        }
    }

    private void refreshUiFromState(final Activity activity, final Object screen, boolean runProbe) {
        SecureDnsManager.Config cfg = SecureDnsManager.load(activity);
        boolean enabled = cfg.isEnabled();
        boolean isSecure = enabled && SecureDnsManager.MODE_SECURE.equals(cfg.mode);
        boolean isAutomatic = enabled && !isSecure;

        if (mMainSwitch != null) {
            mSuppressSwitchCallback = true;
            SecureDnsPrivacyRow.invoke(mMainSwitch, "setChecked", enabled);
            SecureDnsPrivacyRow.invoke(mMainSwitch, "updateSwitchState", enabled);
            mSuppressSwitchCallback = false;
        }

        if (mRadioAutomatic != null) {
            SecureDnsPrivacyRow.invoke(mRadioAutomatic, "setEnabled", enabled);
            SecureDnsPrivacyRow.invoke(mRadioAutomatic, "setChecked", isAutomatic);
            SecureDnsPrivacyRow.invoke(mRadioAutomatic, "notifyChanged");
        }
        if (mRadioSecure != null) {
            SecureDnsPrivacyRow.invoke(mRadioSecure, "setEnabled", enabled);
            SecureDnsPrivacyRow.invoke(mRadioSecure, "setChecked", isSecure);
            SecureDnsPrivacyRow.invoke(mRadioSecure, "notifyChanged");
        }

        boolean showProviderSection = SecureDnsManager.MODE_SECURE.equals(cfg.mode)
                || (!enabled && SecureDnsManager.MODE_SECURE.equals(cfg.lastOnMode));
        boolean isCustom = cfg.providerIndex < 0
                || cfg.providerIndex >= SecureDnsProviders.PROVIDERS.length;

        if (mProviderHeader != null) {
            SecureDnsPrivacyRow.invoke(mProviderHeader, "setVisible", showProviderSection);
        }
        if (mProviderPicker != null) {
            SecureDnsPrivacyRow.invoke(mProviderPicker, "setVisible", showProviderSection);
            SecureDnsPrivacyRow.invoke(mProviderPicker, "setEnabled", enabled);
            String providerLabel = isCustom
                    ? "Custom"
                    : SecureDnsProviders.PROVIDERS[cfg.providerIndex].name;
            SecureDnsPrivacyRow.invoke(mProviderPicker, "setSummary",
                    SecureDnsPrivacyRow.buildBlueSummary(activity, providerLabel));
        }

        if (mPrivacyPolicyRow != null) {
            boolean showPolicy = showProviderSection && !isCustom;
            SecureDnsPrivacyRow.invoke(mPrivacyPolicyRow, "setVisible", showPolicy);
            SecureDnsPrivacyRow.invoke(mPrivacyPolicyRow, "setEnabled", enabled);
            if (showPolicy) {
                SecureDnsPrivacyRow.invoke(mPrivacyPolicyRow, "setSummary",
                        (Object) SecureDnsProviders.PROVIDERS[cfg.providerIndex].template);
            }
        }

        if (mCustomUrlRow != null) {
            boolean showCustom = showProviderSection && isCustom;
            SecureDnsPrivacyRow.invoke(mCustomUrlRow, "setVisible", showCustom);
            SecureDnsPrivacyRow.invoke(mCustomUrlRow, "setEnabled", enabled);
            if (showCustom) {
                String valid = SecureDnsProviders.validateTemplates(cfg.customTemplate);
                if (valid == null) {
                    mCustomProbeReachable = null;
                    SecureDnsPrivacyRow.invoke(mCustomUrlRow, "setSummary",
                            (Object) "Enter a valid https:// DNS-over-HTTPS URL template");
                } else {
                    if (runProbe && enabled) {
                        startCustomServerProbe(activity, valid);
                    }
                    updateCustomUrlSummaryText(valid);
                }
            }
        }

        applyCardCorners(screen);
        fixMainSwitchChrome(mRootView);
    }

    private static void ensureFillerAtBottom(Object screen) {
        try {
            Object filler = SecureDnsPrivacyRow.invoke(
                    screen, "findPreference", (Object) "settings_filler_category");
            if (filler != null) {
                Object ord = SecureDnsPrivacyRow.invoke(filler, "getOrder");
                if (ord instanceof Integer && (Integer) ord < 100) {
                    SecureDnsPrivacyRow.invoke(filler, "setOrder", 9999);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Removes {@code preference_main_switch.xml}'s extra 10dp top padding and outer
     * {@code selectableItemBackground} foreground so the {@code On/Off} pill sits flush below the
     * {@code < Use secure DNS} toolbar (matching {@code Security and privacy}'s sibling sub-screens
     * at {@code y = 273}) and never draws an overhanging hover/focus rectangle above the pill.
     */
    private boolean fixMainSwitchChrome(View root) {
        if (root == null) return false;
        Activity activity = SecureDnsPrivacyRow.activityOf(this);
        if (activity == null) return false;
        int mainSwitchId = SecureDnsPrivacyRow.resolveResId(activity, "main_switch", "id");
        if (mainSwitchId == 0) return false;
        View ms = root.findViewById(mainSwitchId);
        if (ms == null) return false;
        boolean relayoutNeeded = false;
        if (ms.getPaddingTop() != 0) {
            ms.setPadding(ms.getPaddingLeft(), 0, ms.getPaddingRight(), ms.getPaddingBottom());
            relayoutNeeded = true;
        }
        if (ms.getParent() instanceof View) {
            View itemView = (View) ms.getParent();
            if (itemView.getForeground() != null) {
                itemView.setForeground(null);
            }
        }
        return relayoutNeeded;
    }

    private void updateCustomUrlSummaryText(String validTemplate) {
        if (mCustomUrlRow == null) return;
        String summary;
        if (Boolean.FALSE.equals(mCustomProbeReachable)) {
            summary = validTemplate + "\nPlease verify that this is a valid provider or try again later";
        } else {
            summary = validTemplate;
        }
        SecureDnsPrivacyRow.invoke(mCustomUrlRow, "setSummary", (Object) summary);
    }

    private void startCustomServerProbe(final Activity activity, final String validTemplate) {
        final int gen = ++mProbeGeneration;
        mCustomProbeReachable = null;
        SecureDnsProviders.probeTemplatesAsync(validTemplate, reachable -> {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            activity.runOnUiThread(() -> {
                if (gen != mProbeGeneration) return;
                mCustomProbeReachable = reachable;
                updateCustomUrlSummaryText(validTemplate);
            });
        });
    }

    private void showProviderPickerDialog(final Activity activity, final Object screen) {
        if (activity == null || activity.isFinishing()) return;
        final SecureDnsManager.Config cfg = SecureDnsManager.load(activity);
        final int customIdx = SecureDnsProviders.PROVIDERS.length;
        String[] labels = new String[customIdx + 1];
        for (int i = 0; i < customIdx; i++) {
            labels[i] = SecureDnsProviders.PROVIDERS[i].name;
        }
        labels[customIdx] = "Custom";

        int checked = (cfg.providerIndex >= 0 && cfg.providerIndex < customIdx)
                ? cfg.providerIndex
                : customIdx;

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("DNS provider");
        builder.setSingleChoiceItems(labels, checked, (dialog, which) -> {
            dialog.dismiss();
            SecureDnsManager.Config updated = SecureDnsManager.load(activity);
            updated.mode = SecureDnsManager.MODE_SECURE;
            updated.lastOnMode = SecureDnsManager.MODE_SECURE;
            if (which == customIdx) {
                updated.providerIndex = -1;
                SecureDnsManager.saveAndApply(activity, updated);
                refreshUiFromState(activity, screen, false);
                showCustomUrlDialog(activity, screen);
            } else {
                updated.providerIndex = which;
                SecureDnsManager.saveAndApply(activity, updated);
                refreshUiFromState(activity, screen, false);
            }
        });
        builder.setNegativeButton("Cancel", null);
        showSep10Dialog(builder.create());
    }

    private void showCustomUrlDialog(final Activity activity, final Object screen) {
        if (activity == null || activity.isFinishing()) return;
        final SecureDnsManager.Config cfg = SecureDnsManager.load(activity);

        float density = activity.getResources().getDisplayMetrics().density;
        int padH = Math.round(24f * density);
        int padTop = Math.round(12f * density);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padH, padTop, padH, 0);

        final EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_URI
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint("https://dns.example.com/dns-query");
        if (cfg.customTemplate != null && !cfg.customTemplate.isEmpty()) {
            input.setText(cfg.customTemplate);
            input.setSelection(cfg.customTemplate.length());
        }
        container.addView(input);

        final TextView helper = new TextView(activity);
        helper.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        helper.setPadding(Math.round(4f * density), Math.round(6f * density), Math.round(4f * density), 0);
        helper.setText("Enter a valid https:// DNS-over-HTTPS URL template (RFC 8484). "
                + "Separate multiple fallback servers with spaces.");
        container.addView(helper);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Custom provider URL");
        builder.setView(container);
        builder.setPositiveButton("Save", null);
        builder.setNegativeButton("Cancel", null);

        final AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            View pos = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
            if (pos != null) {
                pos.setOnClickListener(v -> {
                    String raw = input.getText() != null ? input.getText().toString().trim() : "";
                    String normalized = SecureDnsProviders.validateTemplates(raw);
                    if (normalized == null) {
                        helper.setText("Enter a valid https:// URL template "
                                + "(for example: https://dns.example.com/dns-query)");
                        helper.setTextColor(0xFFD93025);
                        return;
                    }
                    // If the user typed one of the built-in templates verbatim, keep Custom mode
                    // with their exact template so their explicit choice is respected.
                    SecureDnsManager.Config updated = SecureDnsManager.load(activity);
                    updated.mode = SecureDnsManager.MODE_SECURE;
                    updated.lastOnMode = SecureDnsManager.MODE_SECURE;
                    updated.providerIndex = -1;
                    updated.customTemplate = normalized;
                    SecureDnsManager.saveAndApply(activity, updated);
                    dialog.dismiss();
                    refreshUiFromState(activity, screen, true);
                });
            }
        });
        showSep10Dialog(dialog);
    }

    private void openCurrentProviderPrivacyPolicy(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        SecureDnsManager.Config cfg = SecureDnsManager.load(activity);
        if (cfg.providerIndex < 0 || cfg.providerIndex >= SecureDnsProviders.PROVIDERS.length) {
            return;
        }
        String url = SecureDnsProviders.PROVIDERS[cfg.providerIndex].privacyPolicyUrl;
        if (url == null || url.isEmpty()) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setClassName(activity.getPackageName(),
                    "com.sec.android.app.sbrowser.SBrowserMainActivity");
            intent.putExtra(Browser.EXTRA_APPLICATION_ID, activity.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
        } catch (Throwable t) {
            try {
                Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                fallback.setPackage(activity.getPackageName());
                activity.startActivity(fallback);
            } catch (Throwable t2) {
                Toast.makeText(activity, url, Toast.LENGTH_LONG).show();
            }
        }
    }

    private static void showSep10Dialog(Dialog dialog) {
        if (dialog == null) return;
        try {
            Class.forName("com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil")
                    .getMethod("setSEP10Dialog", Dialog.class)
                    .invoke(null, dialog);
        } catch (Throwable ignored) {
        }
        dialog.show();
    }

    // ---- One UI card rounding (mirrors SbxDetailsRows.applyCardCorners) ------------------

    private static void applyCardCorners(Object screen) {
        try {
            Object cntObj = SecureDnsPrivacyRow.invoke(screen, "getPreferenceCount");
            int count = cntObj instanceof Integer ? (Integer) cntObj : 0;
            List<Object> visible = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                Object pref = SecureDnsPrivacyRow.invoke(screen, "getPreference", i);
                if (pref == null) continue;
                if (!Boolean.TRUE.equals(SecureDnsPrivacyRow.invoke(pref, "isVisible"))) continue;
                visible.add(pref);
            }
            int visCount = visible.size();
            final java.util.IdentityHashMap<Object, Integer> orders = new java.util.IdentityHashMap<>(visCount);
            for (int i = 0; i < visCount; i++) {
                Object pref = visible.get(i);
                Object ord = SecureDnsPrivacyRow.invoke(pref, "getOrder");
                orders.put(pref, ord instanceof Integer ? (Integer) ord : Integer.MAX_VALUE);
            }
            visible.sort((a, b) -> Integer.compare(orders.get(a), orders.get(b)));

            List<Object> cardRun = new ArrayList<>();
            for (Object pref : visible) {
                if (isStandaloneOrDelimiter(pref)) {
                    closeCardRun(cardRun);
                } else {
                    cardRun.add(pref);
                }
            }
            closeCardRun(cardRun);
        } catch (Throwable t) {
            SecureDnsManager.log("applyCardCorners failed: " + t);
        }
    }

    private static boolean isStandaloneOrDelimiter(Object pref) {
        for (Class<?> c = pref.getClass(); c != null; c = c.getSuperclass()) {
            String n = c.getName();
            if (n.endsWith(".PreferenceCategory")
                    || n.endsWith(".FillerPreferenceCategory")
                    || n.endsWith(".MainSwitchPreference")
                    || n.endsWith(".DescriptionPreference")) {
                return true;
            }
        }
        return false;
    }

    private static void closeCardRun(List<Object> run) {
        if (run.isEmpty()) return;
        try {
            if (run.size() == 1) {
                SecureDnsPrivacyRow.invoke(run.get(0), "seslSetRoundedBg", 15);
                setAllowDividerBelow(run.get(0), false);
            } else {
                for (int i = 0; i < run.size(); i++) {
                    Object row = run.get(i);
                    if (i == 0) {
                        SecureDnsPrivacyRow.invoke(row, "seslSetRoundedBg", 3);
                        setAllowDividerBelow(row, true);
                    } else if (i == run.size() - 1) {
                        SecureDnsPrivacyRow.invoke(row, "seslSetRoundedBg", 12);
                        setAllowDividerBelow(row, false);
                    } else {
                        SecureDnsPrivacyRow.invoke(row, "seslSetRoundedBg", 0);
                        setAllowDividerBelow(row, true);
                    }
                }
            }
        } finally {
            run.clear();
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Field> DIVIDER_FIELD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static void setAllowDividerBelow(Object pref, boolean allow) {
        Class<?> cls = pref.getClass();
        Field cached = DIVIDER_FIELD_CACHE.get(cls);
        if (cached != null) {
            try {
                cached.setBoolean(pref, allow);
            } catch (Throwable ignored) {
            }
            return;
        }
        Class<?> type = cls;
        while (type != null) {
            try {
                Field f = type.getDeclaredField("mAllowDividerBelow");
                f.setAccessible(true);
                DIVIDER_FIELD_CACHE.putIfAbsent(cls, f);
                f.setBoolean(pref, allow);
                return;
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (Throwable t) {
                return;
            }
        }
    }

    private static Object newPreferenceCategory(Context context) {
        try {
            return Class.forName("androidx.preference.PreferenceCategory")
                    .getConstructor(Context.class)
                    .newInstance(context);
        } catch (Throwable t) {
            return null;
        }
    }

    private interface ChangeHandler {
        boolean apply(Object newValue);
    }

    private static void setChangeListener(Object pref, final ChangeHandler handler) {
        Class<?> listener = SecureDnsPrivacyRow.setterInterfaceType(
                pref.getClass(), "setOnPreferenceChangeListener");
        if (listener == null) return;
        Object proxy = Proxy.newProxyInstance(
                listener.getClassLoader(),
                new Class<?>[]{listener},
                (p, m, a) -> {
                    if (m.getDeclaringClass() == Object.class) {
                        switch (m.getName()) {
                            case "equals":
                                return p == a[0];
                            case "hashCode":
                                return System.identityHashCode(p);
                            case "toString":
                                return "sbr_dns_change_listener";
                            default:
                                return null;
                        }
                    }
                    if (m.getName().endsWith("PreferenceChange") && a != null && a.length == 2) {
                        return handler.apply(a[1]);
                    }
                    return null;
                });
        SecureDnsPrivacyRow.invoke(pref, "setOnPreferenceChangeListener", proxy);
    }
}
