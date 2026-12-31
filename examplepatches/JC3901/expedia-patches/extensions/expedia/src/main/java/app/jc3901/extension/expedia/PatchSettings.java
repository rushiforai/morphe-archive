package app.jc3901.extension.expedia;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The switches behind the patches, and the "Patch settings" screen that sets them.
 *
 * Every patch that can be switched off in the app asks {@link #on(String)} before it does
 * anything. The answers are read once per run of the app, so a change applies after a restart:
 * the trackers and start-up checks the patches hold off have already run by the time you open
 * the settings.
 */
@SuppressWarnings("unused")
public final class PatchSettings {
    private static final String TAG = "ExpediaPatches";
    private static final String PREFERENCES = "jc3901_expedia_patches";

    /** Switches, in the order the settings screen lists them. Filled by {@link #addPatches}. */
    private static final List<String> KEYS = new ArrayList<>();
    private static final Map<String, Boolean> CACHE = new HashMap<>();
    private static Context context;

    /** The order of the switches on the screen. */
    private static final List<String> ORDER = java.util.Arrays.asList("block_tracking", "block_expedia_analytics", "decline_marketing",
            "hide_sponsored", "hide_home_promos", "hide_insurance", "hide_lto_deals", "hide_ai_banner", "start_nags", "disable_live_updates", "allow_screenshots",
            "disable_prompts", "hide_surveys");

    static {
        addPatches(KEYS, null);
        java.util.Collections.sort(KEYS, (a, b) -> Integer.compare(rank(a), rank(b)));
    }

    private static int rank(String key) {
        int index = ORDER.indexOf(key);
        return index < 0 ? ORDER.size() : index;
    }

    private PatchSettings() {
    }

    /**
     * The patches added to this app, by key. Each switchable patch adds its key at the start of
     * this method when it is applied, so the settings screen shows only the patches you picked.
     * The second parameter is only a spare register for that code.
     */
    static void addPatches(List<String> keys, String spare) {
    }

    // ----- What the patched code calls -----

    /**
     * Whether the patch [key] is on: it was picked when patching, and isn't switched off.
     * Patches are on until you switch them off.
     */
    public static boolean on(String key) {
        if (!KEYS.contains(key)) return false;
        synchronized (CACHE) {
            Boolean cached = CACHE.get(key);
            if (cached != null) return cached;
            boolean value = true;
            SharedPreferences preferences = preferences();
            if (preferences != null) value = preferences.getBoolean(key, true);
            // Without a context (very early start-up) the default answer isn't kept, so the
            // saved answer is used as soon as it can be read.
            if (preferences != null) CACHE.put(key, value);
            return value;
        }
    }

    /** The Window flags to set, without FLAG_SECURE when "Allow screenshots" is on. */
    public static int windowFlags(int flags) {
        return on("allow_screenshots") ? flags & ~0x2000 : flags;
    }

    /** The Facebook SDK's consent: always "no" while "Block tracking" is on. */
    public static boolean facebookConsent(boolean granted) {
        return !on("block_tracking") && granted;
    }

    /** Whether an ad component may show: never while "Hide sponsored content" is on. */
    public static boolean showSponsored(boolean enabled) {
        return !on("hide_sponsored") && enabled;
    }

    /** Whether a survey may show: never while "Hide surveys" is on. */
    public static boolean showSurveys(boolean show) {
        return !on("hide_surveys") && show;
    }

    /** Whether an AI assistant component may show: never while "Hide AI assistant" is on. */
    public static boolean showAi(boolean enabled) {
        return !on("hide_ai_banner") && enabled;
    }

    /** Whether a prompt may show: never while "Disable prompts" is on. */
    public static boolean allowPrompt(boolean show) {
        return !on("disable_prompts") && show;
    }

    /** Whether a start-up screen or prompt may show: never while "Fewer start-up nags" is on. */
    public static boolean allowStartNag(boolean show) {
        return !on("start_nags") && show;
    }

    /** Whether the home screen's incentive offer was shown already: always, with "Hide home promos". */
    public static boolean incentivesShown(boolean shown) {
        return on("hide_home_promos") || shown;
    }

    /** Home screen cards that are promotions for Expedia's own products. */
    private static final List<String> HOME_PROMOS = java.util.Arrays.asList(
            "CreditCardPlacementItem", "ReferFriendCardItem", "OneKeyLoyaltyBannerItem", "ValuePropCarouselItem",
            "OneIdentityPreAnnouncementBannerItem", "SignInPromptItem");
    /** Home screen cards with advertisers' ads. */
    private static final List<String> HOME_SPONSORED = java.util.Arrays.asList(
            "SponsoredContentMultiListingAdItem", "SponsoredContentPartnerGalleryItem", "HomeVideoShowcaseItem",
            "MarqueeItem");
    /** The home screen's travel insurance carousel. */
    private static final List<String> HOME_INSURANCE = java.util.Collections.singletonList(
            "InsuranceProductCollectionCarousel");

    /** The home screen's AI trip assistant banner. */
    private static final List<String> HOME_AI = java.util.Collections.singletonList("AIAgentEntryItem");

    /** The home screen's cards, without the ones the patches hide. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List filterHome(List items) {
        if (items == null) return null;
        boolean promos = on("hide_home_promos");
        boolean sponsored = on("hide_sponsored");
        boolean insurance = on("hide_insurance");
        boolean ai = on("hide_ai_banner");
        if (!promos && !sponsored && !insurance && !ai) return items;
        List kept = new ArrayList(items.size());
        for (Object item : items) {
            String name = item == null ? "" : item.getClass().getSimpleName();
            if (promos && HOME_PROMOS.contains(name)) continue;
            if (sponsored && HOME_SPONSORED.contains(name)) continue;
            if (insurance && HOME_INSURANCE.contains(name)) continue;
            if (ai && HOME_AI.contains(name)) continue;
            kept.add(item);
        }
        return kept;
    }

    /** Called when Expedia's Settings screen opens: adds the "Patch settings" button to it. */
    public static void onSettingsScreen(Activity activity) {
        rememberContext(activity);
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                addButton(activity);
            } catch (Throwable e) {
                Log.e(TAG, "Couldn't add the Patch settings button", e);
            }
        });
    }

    // ----- Stored settings -----

    private static void rememberContext(Context any) {
        if (context == null && any != null) context = any.getApplicationContext();
    }

    private static SharedPreferences preferences() {
        if (context == null) {
            // Before any screen opens (trackers start with the app): the app is already created.
            try {
                Application application = (Application) Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                rememberContext(application);
            } catch (Throwable e) {
                Log.w(TAG, "No context yet", e);
            }
        }
        return context == null ? null : context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static void set(String key, boolean value) {
        SharedPreferences preferences = preferences();
        if (preferences != null) preferences.edit().putBoolean(key, value).apply();
    }

    /** The saved value, which may differ from {@link #on} (the value of this run) until a restart. */
    private static boolean saved(String key) {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(key, true);
    }

    // ----- Settings screen -----

    private static final class Texts {
        final String title, description;

        Texts(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    private static Texts texts(String key) {
        switch (key) {
            case "block_tracking":
                return new Texts("Block tracking",
                        "AppsFlyer, Quantum Metric, Datadog, Facebook app events and Google Engage, and \"no\" to the "
                                + "performance and social media cookie questions. Firebase and Google Analytics stay "
                                + "off either way.");
            case "decline_marketing":
                return new Texts("Decline marketing consent",
                        "\"No\" to the marketing (targeting) cookie question. Push notifications may stop.");
            case "hide_sponsored":
                return new Texts("Hide sponsored content",
                        "Ads on the home screen, on hotel and other product pages, in the Trips list and in trip details.");
            case "hide_home_promos":
                return new Texts("Hide home promos",
                        "Expedia's own promotions on the home screen: credit card offers, refer a friend, One Key "
                                + "and app benefit banners, the sign-in card and the incentive offer.");
            case "hide_insurance":
                return new Texts("Hide insurance offers", "The travel insurance carousel on the home screen.");
            case "hide_lto_deals":
                return new Texts("Hide limited-time deals",
                        "The limited-time deals carousel on the home screen (Black Friday and other sales).");
            case "hide_ai_banner":
                return new Texts("Hide AI assistant",
                        "The AI trip planner banners, and the AI \"property expert\" on hotel pages and in trip "
                                + "details. Customer support chat stays.");
            case "block_expedia_analytics":
                return new Texts("Block Expedia analytics",
                        "Expedia's own analytics (clickstream events for every screen, search and tap) and its "
                                + "remote logs.");
            case "disable_live_updates":
                return new Texts("Disable Live Updates",
                        "No check-in Live Updates notification pinned to the lock screen and status bar.");
            case "start_nags":
                return new Texts("Fewer start-up nags",
                        "No onboarding screens, no location and notification permission prompts at start, and no "
                                + "\"complete your profile\" sheet.");
            case "allow_screenshots":
                return new Texts("Allow screenshots",
                        "Screenshots and screen recording on checkout, payment and car rental pages.");
            case "disable_prompts":
                return new Texts("Disable prompts",
                        "No \"Rate this app\" prompts, no Play Store update prompt or banner and no \"Turn on "
                                + "notifications\" banner.");
            case "hide_surveys":
                return new Texts("Hide surveys", "No Qualtrics feedback surveys.");
            default:
                return new Texts(key, "");
        }
    }

    private static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    private static void addButton(Activity activity) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null || content.findViewWithTag(TAG) != null) return;
        boolean dark = isDark(activity);

        TextView button = new TextView(activity);
        button.setTag(TAG);
        button.setText("⚙  Patch settings");
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setTextColor(dark ? Color.parseColor("#191E3B") : Color.WHITE);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 12));
        GradientDrawable background = new GradientDrawable();
        background.setColor(dark ? Color.parseColor("#FDDB32") : Color.parseColor("#191E3B"));
        background.setCornerRadius(dp(activity, 24));
        button.setBackground(background);
        button.setElevation(dp(activity, 6));
        button.setContentDescription("Patch settings");
        button.setOnClickListener(v -> showDialog(activity));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        int margin = dp(activity, 16);
        params.setMargins(margin, margin, margin, margin);
        // Stay above the navigation bar.
        button.setOnApplyWindowInsetsListener((view, insets) -> {
            int bottom = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.systemBars()).bottom
                    : insets.getSystemWindowInsetBottom();
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) view.getLayoutParams();
            lp.bottomMargin = margin + bottom;
            view.setLayoutParams(lp);
            return insets;
        });
        content.addView(button, params);
        button.requestApplyInsets();
    }

    private static void showDialog(Activity activity) {
        boolean dark = isDark(activity);
        int text = dark ? Color.WHITE : Color.parseColor("#191E3B");
        int secondary = dark ? Color.parseColor("#B0B3C0") : Color.parseColor("#5C6070");

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(activity, 20);
        list.setPadding(padding, dp(activity, 8), padding, dp(activity, 8));

        if (KEYS.isEmpty()) {
            TextView none = new TextView(activity);
            none.setText("None of the patches you picked can be switched in the app.");
            none.setTextColor(secondary);
            list.addView(none);
        }
        for (String key : KEYS) {
            Texts texts = texts(key);
            Switch toggle = new Switch(activity);
            toggle.setText(texts.title);
            toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            toggle.setTextColor(text);
            toggle.setChecked(saved(key));
            toggle.setPadding(0, dp(activity, 12), 0, 0);
            toggle.setOnCheckedChangeListener((view, checked) -> set(key, checked));
            list.addView(toggle, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView description = new TextView(activity);
            description.setText(texts.description);
            description.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            description.setTextColor(secondary);
            description.setPadding(0, dp(activity, 2), dp(activity, 48), dp(activity, 8));
            list.addView(description);
        }

        TextView note = new TextView(activity);
        note.setText("Changes apply after you restart the app. Patches you left out when patching, and the "
                + "permissions the patches removed, can only be changed by patching again.");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setTextColor(secondary);
        note.setPadding(0, dp(activity, 12), 0, 0);
        list.addView(note);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);

        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        new AlertDialog.Builder(activity, theme)
                .setTitle("Patch settings")
                .setView(scroll)
                .setPositiveButton("Restart app", (dialog, which) -> restart(activity))
                .setNegativeButton("Close", null)
                .show();
    }

    private static void restart(Activity activity) {
        Intent intent = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (intent == null) return;
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.finishAffinity();
        activity.startActivity(intent);
        Runtime.getRuntime().exit(0);
    }
}
