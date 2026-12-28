package app.schweizerle.extension.beeper;

import android.app.Application;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import app.schweizerle.extension.beeper.settings.PatchSettingsActivity;

import java.lang.reflect.Proxy;

/** Stored options of the patches, and the entry point the patched settings row calls. */
@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String KEY_FINISH = "bubble_finish";
    public static final String KEY_DEPTH = "bubble_depth";
    public static final float DEFAULT_DEPTH = .58f;
    public static final String KEY_BUBBLE_TINT = "bubble_tint";
    public static final String KEY_CHAT_SCENE = "chat_scene";
    public static final String KEY_DAY_STYLE = "chat_date_style";
    public static final String KEY_DAY_TICK = "chat_date_tick";
    public static final String KEY_REPLY = "chat_reply_glass";
    public static final String KEY_REACTIONS = "chat_reactions";
    public static final String KEY_TYPING = "chat_typing";
    public static final String KEY_REPLY_LINE = "chat_reply_line";
    public static final String KEY_VOICE = "chat_voice";
    public static final String KEY_LINKS = "chat_link_glass";
    public static final String KEY_VEIL = "chat_hold_light";
    public static final String KEY_GRAIN = "paper_grain";
    public static final String KEY_PRINT_OPACITY = "print_opacity";
    public static final float DEFAULT_GRAIN = 0.55f;
    public static final float DEFAULT_PRINT_OPACITY = 0.65f;
    public static final String KEY_LIST_OPACITY = "list_scene_opacity";
    public static final float DEFAULT_LIST_OPACITY = 0.6f;
    public static final String KEY_WAVES = "chat_waves";
    public static final String DEFAULT_WAVES = ChatMotion.WAVES_MESSAGES;
    public static final String KEY_BACKDROP = "avatar_backdrop";
    public static final String KEY_BACKDROP_STRENGTH = "backdrop_strength";
    public static final String KEY_BACKDROP_SATURATION = "backdrop_saturation";
    public static final String KEY_BACKDROP_BRIGHTNESS = "backdrop_brightness";
    public static final String KEY_BACKDROP_BLUR = "backdrop_blur";
    public static final String KEY_TILES = "preference_tiles";
    public static final String KEY_POPUP = "dropdown_style";
    public static final String KEY_MENU_TINT = "menu_tint";
    public static final float DEFAULT_MENU_TINT = .60f;
    public static final String KEY_PARTICLES = "inbox_particles";
    public static final String KEY_DENSITY = "particle_density";
    public static final String KEY_FORCE = "particle_force";
    public static final float DEFAULT_DENSITY = .40f, DEFAULT_FORCE = .60f;
    public static final String KEY_LINK_FINISH = "inbox_link_finish";
    public static final String KEY_HEADER_FINISH = "inbox_header_finish";
    public static final String KEY_HEADER_DETAIL = "inbox_header_detail";
    public static final String KEY_INBOX_FINISH = "inbox_finish";
    public static final String KEY_INBOX_DETAIL = "inbox_detail";
    public static final String KEY_HEADER_LIGHT = "inbox_light";
    public static final String KEY_HEADER_REACH = "inbox_reach";
    public static final float DEFAULT_LIGHT = .60f;
    public static final float DEFAULT_REACH = .65f;
    public static final float DEFAULT_DETAIL = .65f;
    public static final String KEY_PROFILE_MIX = "inbox_profile_mix";
    public static final float DEFAULT_PROFILE_MIX = .85f;
    public static final String KEY_LIST_TINT_STRENGTH = "list_glass_strength";
    public static final String KEY_BACKDROP_DRIFT = "backdrop_drift";
    public static final String KEY_GLASS_BARS = "glass_bars";
    public static final String KEY_BADGE_STYLE = "badge_style";
    public static final String KEY_BAR_STYLE = "bar_style";
    public static final String KEY_LIST_STYLE = "list_style";
    public static final String KEY_LIST_BACKGROUND = "list_background";
    public static final String KEY_MATERIAL = "material";

    public static final String KEY_CORNER_SCALE = "corner_scale";
    public static final String KEY_OWN_BUBBLE_OPACITY = "own_bubble_opacity";
    public static final String KEY_SURFACE_OPACITY = "surface_opacity";

    public static final float DEFAULT_CORNER_SCALE = 1.0f;
    public static final float DEFAULT_OWN_BUBBLE_OPACITY = 0.45f;
    public static final float DEFAULT_SURFACE_OPACITY = 0.55f;
    public static final float DEFAULT_BACKDROP_STRENGTH = 0.9f;
    public static final float DEFAULT_LIST_TINT_STRENGTH = 0.5f;
    public static final float DEFAULT_BACKDROP_BLUR = 1.0f;
    public static final float DEFAULT_BACKDROP_BRIGHTNESS = 0.5f;
    public static final float DEFAULT_BACKDROP_SATURATION = 1.2f;
    public static final String DEFAULT_BADGE_STYLE = Badges.STYLE_GLASS;
    public static final String DEFAULT_BAR_STYLE = Surfaces.BARS_FADE;
    public static final String DEFAULT_LIST_STYLE = RowGlass.LIST_SHEET;
    public static final String DEFAULT_LIST_BACKGROUND = ScenePainter.AURORA;
    public static final String DEFAULT_MATERIAL = Surfaces.MATERIAL_GLASS;

    private static final String PREFERENCES_NAME = "schweizerle_patches";

    private static Object clickHandler;

    private PatchSettings() {
    }

    /**
     * Returns an object implementing the app's obfuscated click callback interface that opens the
     * patch settings. The same instance is returned every time so Compose sees an unchanged argument.
     */
    public static synchronized Object clickHandler(Class<?> callbackInterface) {
        if (clickHandler == null) {
            clickHandler = Proxy.newProxyInstance(
                    callbackInterface.getClassLoader(),
                    new Class<?>[]{callbackInterface},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "equals":
                                return proxy == args[0];
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "toString":
                                return "SchweizerlePatchSettingsClick";
                            default:
                                openSettings();
                                return null;
                        }
                    });
        }
        return clickHandler;
    }

    private static final String ICON_NAME = "schweizerle_mark";

    private static int iconId = -1;

    /** Resource id of the icon the patch added for the settings row, or 0 if it is missing. */
    public static synchronized int iconId() {
        if (iconId < 0) {
            Context context = application();
            iconId = context == null ? 0
                    : context.getResources().getIdentifier(ICON_NAME, "drawable", context.getPackageName());
        }
        return iconId;
    }

    static void openSettings() {
        Host.ensureTracking();
        Activity owner = Host.resumedActivity();
        Context context = owner != null ? owner : application();
        if (context == null) return;
        Intent intent = new Intent(context, PatchSettingsActivity.class);
        if (owner == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Host.editing(owner);
        context.startActivity(intent);
    }

    /** Invalidate patch state together, before Compose builds the new activity tree. */
    static void reload() {
        InboxFlow.reset();
        AvatarBackdrop.resetSettings();
        ChatMotion.resetSettings();
        BubbleGlass.resetSettings();
        SchemeColors.resetSettings();
        Surfaces.resetSettings();
        MenuSurface.reset();
        Bubbles.resetSettings();
        Optics.resetSettings();
        Corners.resetSettings();
        RowTint.resetSettings();
        RowGlass.resetSettings();
        Badges.resetSettings();
        ChatMoments.resetSettings();
    }

    public static void applyToHost() {
        Host.refreshAfterStudio();
    }

    /** Before independent backgrounds the avatar switch implicitly disabled glass. */
    static boolean glassBars(SharedPreferences preferences) {
        return android.os.Build.VERSION.SDK_INT >= 33 && preferences.getBoolean(KEY_GLASS_BARS, true)
                && (preferences.contains(KEY_CHAT_SCENE) || preferences.getBoolean(KEY_BACKDROP, true));
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    /** Preferences for code that runs without a Context at hand, or null very early at startup. */
    static SharedPreferences preferences() {
        Context context = application();
        return context == null ? null : preferences(context);
    }

    /** The running Application, read from ActivityThread because patched code has no Context here. */
    static Application application() {
        try {
            return (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
