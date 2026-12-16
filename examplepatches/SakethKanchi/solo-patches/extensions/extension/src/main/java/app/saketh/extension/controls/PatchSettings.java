package app.saketh.extension.controls;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import app.saketh.extension.theme.CommunityTheme;

public final class PatchSettings {
    private static final String COMMUNITY_THEME = "community_theme";
    private static final String ICON_PACK = "icon_pack";
    private static volatile SharedPreferences preferences;
    public static volatile Context context;
    private static Bundle features = Bundle.EMPTY;
    private static volatile boolean ads = true, popups = true, featuredWorks = true, materialYou, readerColors;
    private static volatile boolean disableRewardTimer, amoled, giphy;
    private static volatile CommunityTheme communityTheme;
    private static volatile CommunityTheme iconPack;
    private static final SharedPreferences.OnSharedPreferenceChangeListener CHANGED = (prefs, key) -> refresh();

    private PatchSettings() {}

    public static synchronized void initialize(Context supplied) {
        if (preferences != null) return;
        context = supplied.getApplicationContext();
        try {
            Bundle metadata = context.getPackageManager().getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA).metaData;
            if (metadata != null) features = metadata;
        } catch (PackageManager.NameNotFoundException impossible) {
            throw new IllegalStateException("Cannot read this app's patch information", impossible);
        }
        preferences = context.getSharedPreferences("saketh_patch_controls", Context.MODE_PRIVATE);
        preferences.registerOnSharedPreferenceChangeListener(CHANGED);
        refresh();
    }

    private static void refresh() {
        ads = preferences.getBoolean("hide_ads", true);
        popups = preferences.getBoolean("hide_popups", true);
        featuredWorks = preferences.getBoolean("hide_featured_works", true);
        materialYou = installed("material_you") && preferences.getBoolean("material_you", false);
        readerColors = installed("reader_material_you") && preferences.getBoolean("reader_material_you", true);
        disableRewardTimer = installed("disable_reward_timer") && preferences.getBoolean("disable_reward_timer", false);
        amoled = installed("amoled") && preferences.getBoolean("amoled", true);
        giphy = installed("gif_providers") && "giphy".equals(preferences.getString("gif_provider", "klipy"));
        communityTheme = installed("community_themes")
                ? CommunityTheme.fromId(preferences.getString(COMMUNITY_THEME, null)) : null;
        iconPack = installed("community_themes") ? CommunityTheme.forIconPack(iconPackStyle(), communityTheme) : null;
    }

    public static boolean hideAds() { return ads; }
    public static boolean hidePopups() { return popups; }
    public static boolean hideFeaturedWorks() { return featuredWorks; }
    public static boolean materialYou() { return materialYou; }
    public static boolean readerMaterialYou() { return materialYou && readerColors && android.os.Build.VERSION.SDK_INT >= 31; }
    public static boolean disableRewardTimer() { return disableRewardTimer; }
    public static boolean amoled() { return amoled; }
    public static boolean giphy() { return giphy; }
    public static SharedPreferences preferences() { return preferences; }
    public static boolean installed(String name) { return features.getBoolean("saketh.patch." + name, false); }

    public static CommunityTheme communityTheme() { return communityTheme; }

    public static void setCommunityTheme(CommunityTheme theme) {
        SharedPreferences.Editor edit = preferences.edit();
        if (theme == null) edit.remove(COMMUNITY_THEME);
        else edit.putString(COMMUNITY_THEME, theme.id);
        edit.apply();
    }

    public static CommunityTheme iconPack() { return iconPack; }

    public static String iconPackStyle() {
        return preferences.getString(ICON_PACK, "");
    }

    public static void setIconPackStyle(String style) {
        SharedPreferences.Editor edit = preferences.edit();
        if (style.isEmpty()) edit.remove(ICON_PACK);
        else edit.putString(ICON_PACK, style);
        edit.apply();
    }

    public static void bindSettings(Activity activity) {
        initialize(activity);
        int id = activity.getResources().getIdentifier("saketh_patch_controls", "id", activity.getPackageName());
        View row = activity.findViewById(id);
        if (row == null) return;
        row.setOnClickListener(view -> activity.startActivity(new Intent(activity, PatchControlsActivity.class)));
        // WebNovel draws the settings list on a rounded panel at runtime, but does not clip its rows to it.
        // Clip the first ancestor with a shaped background so every row's press highlight keeps the round corners.
        for (android.view.ViewParent parent = row.getParent(); parent instanceof View; parent = parent.getParent()) {
            View panel = (View) parent;
            android.graphics.drawable.Drawable background = panel.getBackground();
            if (background != null && !(background instanceof android.graphics.drawable.ColorDrawable)) {
                panel.setClipToOutline(true);
                break;
            }
        }
    }
}
