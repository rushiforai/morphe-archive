package com.rov3r.extension.vsco;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.preference.PreferenceManager;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Shared runtime preferences and the in-app settings entry for the VSCO patches. */
@SuppressWarnings({"unused", "deprecation", "JavaReflectionMemberAccess"})
public final class PatchSettings {
    static final String PREFERENCES = "rov3r_morphe_vsco";
    static final String DESTINATION_KEY = "download_destination";

    static final String DOWNLOAD_TOOLS = "download_tools";
    static final String ORGANIZE_BY_USERNAME = "organize_by_username";
    static final String INCLUDE_TIMESTAMP = "include_timestamp";
    static final String FILE_NAME_TEMPLATE = "file_name_template";
    static final String COPY_LINK_BUTTON = "copy_link_button";
    static final String SHARE_LINK_BUTTON = "share_link_button";
    static final String HIDE_ACTION_FAVORITE = "hide_action_favorite";
    static final String HIDE_ACTION_REPOST = "hide_action_repost";
    static final String HIDE_ACTION_MESSAGE = "hide_action_message";
    static final String PROFILE_PHOTO_VIEWER = "profile_photo_viewer";
    static final String HIDE_PROFILE_FOLLOW = "hide_profile_follow";
    static final String HIDE_PROFILE_MESSAGE = "hide_profile_message";
    static final String HIDE_MEMBER_BADGE = "hide_member_badge";
    static final String HIDE_SUGGESTED_USERS = "hide_suggested_users";
    static final String HIDE_MEMBERSHIP_PROMOTIONS = "hide_membership_promotions";
    static final String HIDE_PROMOTIONAL_CARDS = "hide_promotional_cards";
    static final String FORCE_FULL_RESOLUTION = "force_full_resolution";
    static final String DISABLE_VIDEO_AUTOPLAY = "disable_video_autoplay";
    static final String ALWAYS_UNMUTE_VIDEO = "always_unmute_video";
    static final String BLOCK_USAGE_ANALYTICS = "block_usage_analytics";
    static final String BLOCK_MARKETING_ATTRIBUTION = "block_marketing_attribution";

    static final String DEFAULT_FILE_NAME_TEMPLATE = "vsco_{id}";

    private static final Set<String> FEATURE_KEYS = setOf(
        DOWNLOAD_TOOLS, COPY_LINK_BUTTON, SHARE_LINK_BUTTON, PROFILE_PHOTO_VIEWER,
        HIDE_ACTION_FAVORITE, HIDE_ACTION_REPOST, HIDE_ACTION_MESSAGE,
        HIDE_PROFILE_FOLLOW, HIDE_PROFILE_MESSAGE, HIDE_MEMBER_BADGE,
        HIDE_SUGGESTED_USERS, HIDE_MEMBERSHIP_PROMOTIONS, HIDE_PROMOTIONAL_CARDS,
        FORCE_FULL_RESOLUTION, DISABLE_VIDEO_AUTOPLAY, ALWAYS_UNMUTE_VIDEO, BLOCK_USAGE_ANALYTICS,
        BLOCK_MARKETING_ATTRIBUTION
    );

    private static final String MENU_TAG = "rov3r_morphe_patch_settings";
    private static final long FALLBACK_SCAN_INTERVAL_MS = 1000L;
    private static final Set<String> SUGGESTED_USER_IDS = setOf(
        "suggested_users",
        "suggested_users_bookstack_view",
        "suggested_users_carousel",
        "suggested_users_carousel_indicator",
        "suggested_users_text_holder",
        "suggestions_from_follow_caption",
        "suggestions_from_follow_item",
        "suggestions_from_follow_list",
        "suggestions_from_follow_title"
    );

    private static final Set<String> MEMBERSHIP_PROMOTION_IDS = setOf(
        "upgrade",
        "member_hub",
        // "Make more with VSCO One" card in the side menu (issue #5).
        "global_menu_vsco_one_card",
        "btn_start_membership",
        "carousel_and_banner",
        "subscription_message",
        "upsell_banner_cta_button",
        "upsell_banner_text"
    );

    private static final Set<String> PROMOTIONAL_CARD_IDS = setOf(
        "edit_upsell_banner",
        "import_view_video_upsell_cta",
        "preset_promo_button",
        "preset_promo_description",
        "preset_promo_image_slider",
        "recipes_manager_upsell_layout",
        "studio_upsell_background",
        "upsell_description",
        "upsell_icon",
        "upsell_title"
    );

    private static final Set<String> FAVORITE_ACTION_IDS = setOf(
        "detail_view_favorite_button"
    );

    private static final Set<String> REPOST_ACTION_IDS = setOf(
        "detail_view_republish_button"
    );

    private static final Set<String> MESSAGE_ACTION_IDS = setOf(
        "detail_view_forward_button"
    );

    private static final Map<View, Integer> ORIGINAL_VISIBILITY =
        Collections.synchronizedMap(new WeakHashMap<>());
    /**
     * Views currently hidden by a toggle. VSCO's data binding can make some of them
     * visible again (e.g. the side menu's VSCO One card on every menu refresh), so
     * these are re-hidden on every layout pass, not only on the throttled full scan.
     */
    private static final Map<View, Boolean> ENFORCED_HIDDEN =
        Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, WeakReference<ViewTreeObserver.OnGlobalLayoutListener>> OBSERVERS =
        Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<String, Object> REMOVED_ANALYTICS = new HashMap<>();

    private PatchSettings() {
    }

    /** Called at the beginning of LithiumActivity.onCreate. */
    public static void install(Activity activity) {
        if (activity == null) {
            return;
        }
        installBeforeContentView(activity);
    }

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    static boolean enabled(Context context, String key, boolean defaultValue) {
        if (FEATURE_KEYS.contains(key)) {
            if (!available(context, key)) {
                return false;
            }
            // Optional features are opt-in in the patch installer. Once selected,
            // they start enabled unless the user already saved a preference.
            // Copy/share always have menu actions; their row shortcuts stay opt-in.
            defaultValue = !COPY_LINK_BUTTON.equals(key) && !SHARE_LINK_BUTTON.equals(key);
        }
        return preferences(context).getBoolean(key, defaultValue);
    }

    static boolean available(Context context, String key) {
        return !FEATURE_KEYS.contains(key) || context.getResources().getIdentifier(
            "rov3r_vsco_feature_" + key, "bool", context.getPackageName()
        ) != 0;
    }

    private static boolean anyAvailable(Context context, String... keys) {
        for (String key : keys) {
            if (available(context, key)) return true;
        }
        return false;
    }

    static String text(Context context, String key, String defaultValue) {
        return preferences(context).getString(key, defaultValue);
    }

    private static void installBeforeContentView(Activity activity) {
        View decor = activity.getWindow().getDecorView();
        attachMenuEntry(activity, decor);
        applyPreferences(activity, decor);
        // Restore a prior backup when the autoplay patch is deselected on update.
        applyAutoplayPreference(activity, enabled(activity, DISABLE_VIDEO_AUTOPLAY, false));
        applyAnalyticsPreferences();

        WeakReference<ViewTreeObserver.OnGlobalLayoutListener> existing = OBSERVERS.get(activity);
        if (existing != null && existing.get() != null) {
            return;
        }
        final long[] lastFallbackScan = {0L};
        final long[] lastAnalyticsScan = {0L};
        ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
            reapplyHidden();
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastFallbackScan[0] >= FALLBACK_SCAN_INTERVAL_MS) {
                lastFallbackScan[0] = now;
                attachMenuEntry(activity, decor);
                applyPreferences(activity, decor);
            }
            if (now - lastAnalyticsScan[0] >= 5000L
                && (enabled(activity, BLOCK_USAGE_ANALYTICS, false)
                    || enabled(activity, BLOCK_MARKETING_ATTRIBUTION, false))) {
                lastAnalyticsScan[0] = now;
                applyAnalyticsPreferences();
            }
        };
        OBSERVERS.put(activity, new WeakReference<>(listener));
        decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }

    private static void attachMenuEntry(Activity activity, View decor) {
        int patchSettingsId = resourceId(activity, "id", "morphe_patch_settings");
        if (patchSettingsId == 0) {
            return;
        }
        View patchSettings = decor.findViewById(patchSettingsId);
        if (!(patchSettings instanceof TextView) || MENU_TAG.equals(patchSettings.getTag())) {
            return;
        }
        patchSettings.setTag(MENU_TAG);
        patchSettings.setClickable(true);
        patchSettings.setFocusable(true);
        patchSettings.setOnClickListener(view -> show(activity));
    }

    private static void show(Activity activity) {
        SharedPreferences prefs = preferences(activity);
        int padding = dp(activity, 20);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(padding, dp(activity, 8), padding, dp(activity, 8));

        boolean hasDownloads = anyAvailable(activity, DOWNLOAD_TOOLS, PROFILE_PHOTO_VIEWER);
        EditText template = new EditText(activity);
        if (hasDownloads) {
            addSection(content, "Download organization");
            addSwitch(content, prefs, "Enable download tools", DOWNLOAD_TOOLS, true, null);
            addSwitch(content, prefs, "Organize downloads by username", ORGANIZE_BY_USERNAME, true, null);
            addSwitch(content, prefs, "Include timestamps in filenames", INCLUDE_TIMESTAMP, true, null);

            TextView templateLabel = label(activity, "Filename template");
            content.addView(templateLabel);
            template.setSingleLine(true);
            template.setInputType(InputType.TYPE_CLASS_TEXT);
            template.setText(text(activity, FILE_NAME_TEMPLATE, DEFAULT_FILE_NAME_TEMPLATE));
            template.setHint("vsco_{id}");
            template.setContentDescription("Filename template. Available fields: id, username, type, timestamp");
            content.addView(template, matchWrap());
            TextView templateHelp = label(
                activity,
                "Fields: {id}, {username}, {type}, {timestamp}. Location is never included."
            );
            templateHelp.setTextSize(12f);
            content.addView(templateHelp);

            Button chooseFolder = new Button(activity);
            chooseFolder.setText("Choose download folder");
            chooseFolder.setOnClickListener(view -> DownloadPostsPatch.chooseDownloadDestination(activity));
            content.addView(chooseFolder, matchWrap());

            TextView diagnosticsHelp = label(
                activity,
                "Download diagnostics keep the last 20 completed attempts locally. "
                    + "They contain no media links, usernames, filenames or account credentials."
            );
            diagnosticsHelp.setTextSize(12f);
            content.addView(diagnosticsHelp);
            Button copyDiagnostics = new Button(activity);
            copyDiagnostics.setText("Copy download diagnostics");
            copyDiagnostics.setOnClickListener(view -> {
                ClipboardManager clipboard =
                    (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText(
                        "Download diagnostics", DownloadDiagnostics.report(activity)
                    ));
                    Toast.makeText(activity, "Download diagnostics copied", Toast.LENGTH_SHORT).show();
                }
            });
            content.addView(copyDiagnostics, matchWrap());

            Button clearDiagnostics = new Button(activity);
            clearDiagnostics.setText("Clear download diagnostics");
            clearDiagnostics.setOnClickListener(view -> {
                DownloadDiagnostics.clear(activity);
                Toast.makeText(activity, "Download diagnostics cleared", Toast.LENGTH_SHORT).show();
            });
            content.addView(clearDiagnostics, matchWrap());
        }

        addFeatureSection(
            content, "Post action row", HIDE_ACTION_FAVORITE, HIDE_ACTION_REPOST,
            HIDE_ACTION_MESSAGE, COPY_LINK_BUTTON, SHARE_LINK_BUTTON
        );
        addSwitch(content, prefs, "Hide Favorite action", HIDE_ACTION_FAVORITE, false, null);
        addSwitch(content, prefs, "Hide Repost action", HIDE_ACTION_REPOST, false, null);
        addSwitch(content, prefs, "Hide Message action", HIDE_ACTION_MESSAGE, false, null);
        addSwitch(content, prefs, "Show Copy direct-link action", COPY_LINK_BUTTON, false, null);
        addSwitch(content, prefs, "Show Share direct-link action", SHARE_LINK_BUTTON, false, null);
        if (anyAvailable(activity, COPY_LINK_BUTTON, SHARE_LINK_BUTTON)) {
            TextView actionHelp = label(
                activity,
                "Installed link actions are available in the post's three-dot menu. Row shortcuts use space freed by hidden native actions."
            );
            actionHelp.setTextSize(12f);
            content.addView(actionHelp);
        }

        addFeatureSection(
            content, "Profile controls", PROFILE_PHOTO_VIEWER, HIDE_PROFILE_FOLLOW,
            HIDE_PROFILE_MESSAGE, HIDE_MEMBER_BADGE
        );
        addSwitch(content, prefs, "Full-quality profile photo viewer", PROFILE_PHOTO_VIEWER, true, null);
        addSwitch(content, prefs, "Hide Follow/Following button", HIDE_PROFILE_FOLLOW, false, null);
        addSwitch(content, prefs, "Hide Message button", HIDE_PROFILE_MESSAGE, false, null);
        addSwitch(content, prefs, "Hide membership badge", HIDE_MEMBER_BADGE, false, null);

        addFeatureSection(
            content, "Feed cleanup", HIDE_SUGGESTED_USERS, HIDE_MEMBERSHIP_PROMOTIONS,
            HIDE_PROMOTIONAL_CARDS
        );
        addSwitch(content, prefs, "Hide suggested-user carousels", HIDE_SUGGESTED_USERS, false, null);
        addSwitch(content, prefs, "Hide membership promotions", HIDE_MEMBERSHIP_PROMOTIONS, false, null);
        addSwitch(content, prefs, "Hide promotional cards", HIDE_PROMOTIONAL_CARDS, false, null);

        addFeatureSection(
            content, "Media controls", FORCE_FULL_RESOLUTION, DISABLE_VIDEO_AUTOPLAY, ALWAYS_UNMUTE_VIDEO
        );
        addSwitch(content, prefs, "Force full-resolution photos", FORCE_FULL_RESOLUTION, false, null);
        addSwitch(
            content,
            prefs,
            "Disable video autoplay",
            DISABLE_VIDEO_AUTOPLAY,
            false,
            checked -> applyAutoplayPreference(activity, checked)
        );
        addSwitch(content, prefs, "Always unmute videos", ALWAYS_UNMUTE_VIDEO, false, null);

        addFeatureSection(content, "Privacy controls", BLOCK_USAGE_ANALYTICS, BLOCK_MARKETING_ATTRIBUTION);
        addSwitch(
            content,
            prefs,
            "Block usage analytics",
            BLOCK_USAGE_ANALYTICS,
            false,
            checked -> applyAnalyticsPreferences()
        );
        addSwitch(
            content,
            prefs,
            "Block marketing attribution",
            BLOCK_MARKETING_ATTRIBUTION,
            false,
            checked -> applyAnalyticsPreferences()
        );
        if (anyAvailable(activity, BLOCK_USAGE_ANALYTICS, BLOCK_MARKETING_ATTRIBUTION)) {
            TextView privacyHelp = label(
                activity,
                "These controls leave account, network, messaging, and crash-handling components intact."
            );
            privacyHelp.setTextSize(12f);
            content.addView(privacyHelp);
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(content);
        AlertDialog dialog = new AlertDialog.Builder(activity)
            .setTitle("Patch Settings")
            .setView(scroll)
            .setPositiveButton("Done", null)
            .setNegativeButton("Restore defaults", null)
            .create();
        dialog.setOnShowListener(ignored -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                if (hasDownloads) {
                    String value = template.getText().toString().trim();
                    prefs.edit()
                        .putString(
                            FILE_NAME_TEMPLATE,
                            value.isEmpty() ? DEFAULT_FILE_NAME_TEMPLATE : value
                        )
                        .apply();
                }
                applyPreferences(activity, activity.getWindow().getDecorView());
                dialog.dismiss();
            });
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(view -> {
                applyAutoplayPreference(activity, false);
                SharedPreferences.Editor editor = prefs.edit();
                for (String key : FEATURE_KEYS) {
                    if (available(activity, key)) editor.remove(key);
                }
                if (hasDownloads) {
                    editor.remove(ORGANIZE_BY_USERNAME).remove(INCLUDE_TIMESTAMP)
                        .remove(FILE_NAME_TEMPLATE).remove(DESTINATION_KEY);
                }
                editor.apply();
                if (hasDownloads) DownloadDiagnostics.clear(activity);
                applyAutoplayPreference(activity, enabled(activity, DISABLE_VIDEO_AUTOPLAY, false));
                applyAnalyticsPreferences();
                applyPreferences(activity, activity.getWindow().getDecorView());
                Toast.makeText(activity, "Patch settings restored", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                show(activity);
            });
        });
        dialog.show();
    }

    private interface ToggleListener {
        void changed(boolean checked);
    }

    private static void addSwitch(
        LinearLayout parent,
        SharedPreferences prefs,
        String title,
        String key,
        boolean defaultValue,
        ToggleListener listener
    ) {
        if (!available(parent.getContext(), key)) {
            return;
        }
        Switch toggle = new Switch(parent.getContext());
        toggle.setText(title);
        toggle.setChecked(enabled(parent.getContext(), key, defaultValue));
        toggle.setPadding(0, dp(parent.getContext(), 8), 0, dp(parent.getContext(), 8));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            prefs.edit().putBoolean(key, checked).apply();
            if (listener != null) {
                listener.changed(checked);
            }
        });
        parent.addView(toggle, matchWrap());
    }

    private static void addFeatureSection(LinearLayout parent, String title, String... keys) {
        if (anyAvailable(parent.getContext(), keys)) {
            addSection(parent, title);
        }
    }

    private static void addSection(LinearLayout parent, String title) {
        TextView heading = label(parent.getContext(), title);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setTextSize(17f);
        heading.setPadding(0, dp(parent.getContext(), 20), 0, dp(parent.getContext(), 8));
        parent.addView(heading, matchWrap());
    }

    private static TextView label(Context context, String value) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setPadding(0, dp(context, 4), 0, dp(context, 4));
        return view;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
    }

    private static void applyPreferences(Activity activity, View root) {
        DownloadPostsPatch.attachFeedButtons(root);
        applyBeforeDraw(activity, root);
    }

    /** Applies layout-local preferences synchronously during view attachment. */
    static void applyBeforeDraw(Context context, View root) {
        Activity activity = findActivity(context);
        if (activity != null) {
            attachMenuEntry(activity, root);
        }
        applyVisibility(
            root,
            FAVORITE_ACTION_IDS,
            enabled(context, HIDE_ACTION_FAVORITE, false)
        );
        applyVisibility(
            root,
            REPOST_ACTION_IDS,
            enabled(context, HIDE_ACTION_REPOST, false)
        );
        applyVisibility(
            root,
            MESSAGE_ACTION_IDS,
            enabled(context, HIDE_ACTION_MESSAGE, false)
        );
        applyVisibility(root, "user_profile_follow_button", enabled(context, HIDE_PROFILE_FOLLOW, false));
        boolean hideMessage = enabled(context, HIDE_PROFILE_MESSAGE, false);
        applyVisibility(root, "user_profile_message_button", hideMessage);
        applyVisibility(root, "message_bullet_divider", hideMessage);
        applyVisibility(root, "membership_badge", enabled(context, HIDE_MEMBER_BADGE, false));
        applyVisibility(root, "member_badge", enabled(context, HIDE_MEMBER_BADGE, false));
        applyVisibility(root, SUGGESTED_USER_IDS, enabled(context, HIDE_SUGGESTED_USERS, false));
        applyVisibility(
            root,
            MEMBERSHIP_PROMOTION_IDS,
            enabled(context, HIDE_MEMBERSHIP_PROMOTIONS, false)
        );
        applyVisibility(
            root,
            PROMOTIONAL_CARD_IDS,
            enabled(context, HIDE_PROMOTIONAL_CARDS, false)
        );
        DownloadPostsPatch.applyButtonPreferences(root);
        if (enabled(context, ALWAYS_UNMUTE_VIDEO, false)) {
            forceUnmuted(root);
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == current) {
                break;
            }
            current = base;
        }
        return current instanceof Activity ? (Activity) current : null;
    }

    private static void reapplyHidden() {
        View[] views;
        synchronized (ENFORCED_HIDDEN) {
            views = ENFORCED_HIDDEN.keySet().toArray(new View[0]);
        }
        for (View view : views) {
            if (view != null && view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
            }
        }
    }

    private static void applyVisibility(View root, String name, boolean hidden) {
        applyVisibility(root, Collections.singleton(name), hidden);
    }

    private static void applyVisibility(View root, Set<String> names, boolean hidden) {
        if (root.getId() != View.NO_ID) {
            try {
                String name = root.getResources().getResourceEntryName(root.getId());
                if (names.contains(name)) {
                    if (hidden) {
                        if (!ORIGINAL_VISIBILITY.containsKey(root)) {
                            ORIGINAL_VISIBILITY.put(root, root.getVisibility());
                        }
                        root.setVisibility(View.GONE);
                        ENFORCED_HIDDEN.put(root, Boolean.TRUE);
                    } else {
                        ENFORCED_HIDDEN.remove(root);
                        Integer original = ORIGINAL_VISIBILITY.remove(root);
                        if (original != null) {
                            root.setVisibility(original);
                        }
                    }
                }
            } catch (RuntimeException ignored) {
                // Views without application resource IDs are irrelevant here.
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyVisibility(group.getChildAt(i), names, hidden);
            }
        }
    }

    private static void forceUnmuted(View root) {
        String className = root.getClass().getName();
        if (className.contains("video.consumption") && className.endsWith("VideoView")) {
            try {
                Method getPlayer = root.getClass().getMethod("getPlayer");
                Object player = getPlayer.invoke(root);
                if (player != null) {
                    player.getClass().getMethod("setVolume", float.class).invoke(player, 1.0f);
                }
            } catch (Exception ignored) {
                // Some specialized video views do not expose a player yet.
            }
            try {
                // 508 renames the field, INSTANCE and setGlobalVolumeMuteState, so
                // each lookup falls back to matching by type / signature.
                Object repository = Reflect.read(
                    root,
                    "videoAudioConsumptionRepository",
                    ".VideoAudioConsumptionRepository"
                );
                Class<?> volumeOnClass = Class.forName("com.vsco.cam.video.consumption.VolumeOn");
                Object volumeOn = Reflect.singleton(volumeOnClass);
                if (repository != null && volumeOn != null) {
                    setVolumeOn(repository, volumeOn);
                }
            } catch (Exception ignored) {
                // Player volume above is still sufficient for implementations without the repository field.
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                forceUnmuted(group.getChildAt(i));
            }
        }
    }

    private static void setVolumeOn(Object repository, Object volumeOn) throws Exception {
        try {
            findCompatibleMethod(repository.getClass(), "setGlobalVolumeMuteState", volumeOn)
                .invoke(repository, volumeOn);
            return;
        } catch (NoSuchMethodException ignored) {
            // Obfuscated build: find the setter by its signature instead.
        }
        for (Method method : repository.getClass().getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (method.getReturnType() != void.class || parameters.length == 0
                || !parameters[0].isInstance(volumeOn)
                || parameters[0] == Object.class) {
                continue;
            }
            if (parameters.length == 1) {
                method.invoke(repository, volumeOn);
                return;
            }
            // 508: (VolumeMuteState state, String playerId).
            if (parameters.length == 2 && parameters[1] == String.class) {
                method.invoke(repository, volumeOn, "");
                return;
            }
        }
    }

    private static void applyAutoplayPreference(Context context, boolean disabled) {
        SharedPreferences nativePrefs = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences ours = preferences(context);
        String key = "key_video_autoplay_enabled_state";
        String backupKey = "native_autoplay_backup";
        if (disabled) {
            if (!ours.contains(backupKey)) {
                ours.edit().putString(backupKey, nativePrefs.getString(key, "WIFI_ONLY")).apply();
            }
            nativePrefs.edit().putString(key, "NEVER").apply();
        } else if (ours.contains(backupKey)) {
            nativePrefs.edit().putString(key, ours.getString(backupKey, "WIFI_ONLY")).apply();
            ours.edit().remove(backupKey).apply();
        }
    }

    @SuppressWarnings("unchecked")
    private static synchronized void applyAnalyticsPreferences() {
        Context context = currentContext();
        if (context == null || (!anyAvailable(context, BLOCK_USAGE_ANALYTICS, BLOCK_MARKETING_ATTRIBUTION)
            && REMOVED_ANALYTICS.isEmpty())) {
            return;
        }
        try {
            Class<?> analyticsClass = Class.forName("com.vsco.cam.analytics.A");
            Object analytics;
            try {
                analytics = analyticsClass.getMethod("get").invoke(null);
            } catch (NoSuchMethodException obfuscated) {
                // 508: A.get() is renamed; the singleton is a static field of type A.
                analytics = Reflect.singleton(analyticsClass);
            }
            if (analytics == null) {
                return;
            }
            Object integrations;
            try {
                integrations = analyticsClass.getMethod("getIntegrations").invoke(analytics);
            } catch (NoSuchMethodException obfuscated) {
                integrations = Reflect.read(analytics, "integrations", ".Integrations");
            }
            if (integrations == null) {
                return;
            }
            Object mapObject = Reflect.read(integrations, "integrations", ".LinkedHashMap");
            if (mapObject == null) {
                mapObject = Reflect.read(integrations, null, "Map");
            }
            if (!(mapObject instanceof Map)) {
                return;
            }
            Map<String, Object> map = (Map<String, Object>) mapObject;
            // Keys up to 489.x, then the *_key names used from 508 on.
            toggleIntegrations(
                map,
                enabled(context, BLOCK_USAGE_ANALYTICS, false),
                "cantor",
                "cantorlite",
                "firebase",
                "rudderstack",
                "firebase_key",
                "rudderstack_key"
            );
            toggleIntegrations(
                map,
                enabled(context, BLOCK_MARKETING_ATTRIBUTION, false),
                "appsflyer",
                "appsflyer_key",
                "customer_io_key"
            );
        } catch (Exception ignored) {
            // Analytics internals are optional and must never interfere with VSCO startup.
        }
    }

    private static void toggleIntegrations(Map<String, Object> map, boolean blocked, String... keys) {
        for (String key : keys) {
            if (blocked) {
                Object removed = map.remove(key);
                if (removed != null) {
                    REMOVED_ANALYTICS.put(key, removed);
                }
            } else {
                Object removed = REMOVED_ANALYTICS.remove(key);
                if (removed != null) {
                    map.put(key, removed);
                }
            }
        }
    }

    private static WeakReference<Context> lastContext = new WeakReference<>(null);

    private static Context currentContext() {
        return lastContext.get();
    }

    private static int resourceId(Context context, String type, String name) {
        lastContext = new WeakReference<>(context.getApplicationContext());
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Method findCompatibleMethod(Class<?> type, String name, Object argument)
        throws NoSuchMethodException {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)
                && method.getParameterTypes().length == 1
                && method.getParameterTypes()[0].isInstance(argument)) {
                return method;
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static Set<String> setOf(String... values) {
        java.util.HashSet<String> set = new java.util.HashSet<>();
        Collections.addAll(set, values);
        return Collections.unmodifiableSet(set);
    }
}
