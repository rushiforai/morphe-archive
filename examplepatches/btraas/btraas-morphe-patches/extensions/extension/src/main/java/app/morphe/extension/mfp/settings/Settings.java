package app.morphe.extension.mfp.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.StringSetting;

public class Settings extends BaseSettings {
    // Ads
    public static final BooleanSetting HIDE_ADS = new BooleanSetting("morphe_mfp_hide_ads", TRUE, true);

    // Premium
    public static final BooleanSetting HIDE_PREMIUM_PROMOTIONS = new BooleanSetting("morphe_mfp_hide_premium_promotions", TRUE, true);
    public static final BooleanSetting HIDE_PREMIUM_FEATURES = new BooleanSetting("morphe_mfp_hide_premium_features", TRUE, true);

    // Layout
    public static final BooleanSetting HIDE_RECIPE_SUGGESTIONS = new BooleanSetting("morphe_mfp_hide_recipe_suggestions", TRUE, true);

    // Tab bar
    public static final BooleanSetting CLASSIC_DASHBOARD = new BooleanSetting("morphe_mfp_classic_dashboard", FALSE, true);
    // Classic dashboard edit mode choices, not shown in settings.
    public static final StringSetting CLASSIC_DASHBOARD_TOP_CARD = new StringSetting("morphe_mfp_classic_dashboard_top_card", "energy_breakdown");
    public static final BooleanSetting CLASSIC_DASHBOARD_LOGGING_CARD = new BooleanSetting("morphe_mfp_classic_dashboard_logging_card", TRUE);
    public static final StringSetting CLASSIC_DASHBOARD_GOAL_CARDS = new StringSetting("morphe_mfp_classic_dashboard_goal_cards", "");
    public static final BooleanSetting CLASSIC_DIARY = new BooleanSetting("morphe_mfp_classic_diary", FALSE, true);
    public static final BooleanSetting TAB_BAR_SHOW_DIARY = new BooleanSetting("morphe_mfp_tab_bar_show_diary", TRUE, true);
    public static final BooleanSetting TAB_BAR_SHOW_PLAN = new BooleanSetting("morphe_mfp_tab_bar_show_plan", TRUE, true);
    public static final BooleanSetting TAB_BAR_SHOW_PROGRESS = new BooleanSetting("morphe_mfp_tab_bar_show_progress", TRUE, true);
    public static final BooleanSetting TAB_BAR_SHOW_ADD_BUTTON = new BooleanSetting("morphe_mfp_tab_bar_show_add_button", TRUE, true);

    // Logging
    public static final BooleanSetting PREVENT_DOUBLE_LOGGING = new BooleanSetting("morphe_mfp_prevent_double_logging", TRUE);
    public static final BooleanSetting QUICK_LOG_UNDO = new BooleanSetting("morphe_mfp_quick_log_undo", TRUE);

    // Goals
    public static final BooleanSetting CUSTOM_WEEKLY_GOAL_OPTIONS = new BooleanSetting("morphe_mfp_custom_weekly_goal_options", TRUE);

    // Profile weight unit, "lb" or "kg", detected from the app. Not shown in settings.
    public static final StringSetting WEIGHT_UNIT_DETECTED = new StringSetting("morphe_mfp_weight_unit_detected", "lb");

    // Today tab. Comma separated section ids.
    public static final StringSetting TODAY_SECTION_ORDER = new StringSetting("morphe_mfp_today_section_order", "");
    public static final StringSetting TODAY_HIDDEN_SECTIONS = new StringSetting("morphe_mfp_today_hidden_sections", "");
}
