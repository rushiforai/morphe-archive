package dev.jason.gboardpatches.extension.frostedglass;

import android.content.*;
import android.os.Build;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardFrostedGlassSettingsFeature implements Feature {
    private static final String TAG = "GboardPatches";
    private static final String FAQ_NOT_WORKING_URL = "https://github.com/jasonwu1994/Gboard-patches/issues/68";
    private static final String FAQ_FLICKERING_URL = "https://github.com/jasonwu1994/Gboard-patches/issues/58";
    private final Context ctx;
    public GboardFrostedGlassSettingsFeature(Context context) { this.ctx = context; }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_frosted_glass_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_frosted_glass_summary); }
    @Override public boolean isAvailable(Context c) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS);
    }
    @Override public Boolean isEntryActive(Context c) { SharedPreferences p = GboardPatchesSettings.preferencesOrNull(c); return p == null ? null : GboardFrostedGlassSettings.readEnabled(p); }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return errorScreen();
            Context c = host.getContext(); SharedPreferences prefs = GboardPatchesSettings.preferences(c); GboardFrostedGlassSettings.ensureDefaults(prefs);
            boolean en = GboardFrostedGlassSettings.readEnabled(prefs), day = GboardFrostedGlassSettings.readDayOverrideEnabled(prefs);
            int strength = GboardFrostedGlassSettings.readBlurStrength(prefs); String radTitle = t(R.string.gboard_patches_frosted_glass_radius_title);
            List<Row> rows = new ArrayList<>();
            rows.add(new ToggleRow(t(R.string.gboard_patches_frosted_glass_enabled_title), t(R.string.gboard_patches_frosted_glass_enabled_summary),
                    true, en, v -> save(host, GboardFrostedGlassSettings.writeEnabled(c, v), "state")).setRestartRequired(GboardFrostedGlassSettings.PREF_KEY_ENABLED));
            rows.add(new InfoRow(t(R.string.gboard_patches_frosted_glass_transparency_help_title), t(R.string.gboard_patches_frosted_glass_transparency_help_summary), true));
            rows.add(new SelectorRow(radTitle, t(R.string.gboard_patches_frosted_glass_radius_summary), Integer.toString(strength), en,
                    () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(host, radTitle, t(R.string.gboard_patches_frosted_glass_radius_hint),
                            strength, v -> save(host, GboardFrostedGlassSettings.writeBlurStrength(c, v), "radius"))).setRestartRequired(GboardFrostedGlassSettings.PREF_KEY_BLUR_RADIUS_PX));
            addOpacityRows(rows, host, en, GboardFrostedGlassSettings.readTransparencyMode(prefs), GboardFrostedGlassSettings.readCustomOpacity(prefs),
                    R.string.gboard_patches_frosted_glass_transparency_title, R.string.gboard_patches_frosted_glass_transparency_summary,
                    R.string.gboard_patches_frosted_glass_opacity_title, R.string.gboard_patches_frosted_glass_opacity_summary,
                    v -> GboardFrostedGlassSettings.writeTransparencyMode(c, v), v -> GboardFrostedGlassSettings.writeCustomOpacity(c, v));
            addOpacityRows(rows, host, en, GboardFrostedGlassSettings.readKeyTransparencyMode(prefs), GboardFrostedGlassSettings.readKeyCustomOpacity(prefs),
                    R.string.gboard_patches_frosted_glass_key_transparency_title, R.string.gboard_patches_frosted_glass_key_transparency_summary,
                    R.string.gboard_patches_frosted_glass_key_opacity_title, R.string.gboard_patches_frosted_glass_key_opacity_summary,
                    v -> GboardFrostedGlassSettings.writeKeyTransparencyMode(c, v), v -> GboardFrostedGlassSettings.writeKeyCustomOpacity(c, v));
            rows.add(new ToggleRow(t(R.string.gboard_patches_frosted_glass_day_override_title), t(R.string.gboard_patches_frosted_glass_day_override_summary),
                    en, day, v -> save(host, GboardFrostedGlassSettings.writeDayOverrideEnabled(c, v), "day override state")));
            if (day) {
                addOpacityRows(rows, host, en, GboardFrostedGlassSettings.readDayTransparencyMode(prefs), GboardFrostedGlassSettings.readDayCustomOpacity(prefs),
                        R.string.gboard_patches_frosted_glass_day_transparency_title, R.string.gboard_patches_frosted_glass_day_transparency_summary,
                        R.string.gboard_patches_frosted_glass_day_opacity_title, R.string.gboard_patches_frosted_glass_day_opacity_summary,
                        v -> GboardFrostedGlassSettings.writeDayTransparencyMode(c, v), v -> GboardFrostedGlassSettings.writeDayCustomOpacity(c, v));
                addOpacityRows(rows, host, en, GboardFrostedGlassSettings.readDayKeyTransparencyMode(prefs), GboardFrostedGlassSettings.readDayKeyCustomOpacity(prefs),
                        R.string.gboard_patches_frosted_glass_day_key_transparency_title, R.string.gboard_patches_frosted_glass_day_key_transparency_summary,
                        R.string.gboard_patches_frosted_glass_day_key_opacity_title, R.string.gboard_patches_frosted_glass_day_key_opacity_summary,
                        v -> GboardFrostedGlassSettings.writeDayKeyTransparencyMode(c, v), v -> GboardFrostedGlassSettings.writeDayKeyCustomOpacity(c, v));
            }
            rows.add(new ToggleRow(t(R.string.gboard_patches_frosted_glass_seamless_nav_bar_title), t(R.string.gboard_patches_frosted_glass_seamless_nav_bar_summary),
                    en, GboardFrostedGlassSettings.readSeamlessNavBarEnabled(prefs),
                    v -> save(host, GboardFrostedGlassSettings.writeSeamlessNavBarEnabled(c, v), "seamless navigation bar state")).setRestartRequired(GboardFrostedGlassSettings.PREF_KEY_SEAMLESS_NAV_BAR_ENABLED));
            Section faq = new Section(t(R.string.gboard_patches_frosted_glass_faq_section), Arrays.asList(
                    faqRow(host, R.string.gboard_patches_frosted_glass_faq_not_working_title, FAQ_NOT_WORKING_URL),
                    faqRow(host, R.string.gboard_patches_frosted_glass_faq_flickering_title, FAQ_FLICKERING_URL)));
            return new Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(), "", Collections.emptyList(),
                    Arrays.asList(new Section(t(R.string.gboard_patches_frosted_glass_section), rows), faq), RefreshPolicy.none(), PanelStyle.FLAT);
        } catch (Throwable throwable) { Log.w(TAG, "Failed to render frosted glass settings", throwable); return errorScreen(); }
    }

    private static void save(FeatureHost host, boolean ok, String what) { if (!ok) Log.w(TAG, "Failed to persist frosted glass " + what); GboardPatchesSettingsContract.refresh(host); }
    private Row faqRow(FeatureHost host, int titleId, String url) {
        return new ActionRow(t(titleId), "", true, () -> { try { GboardPatchesSettingsContract.openExternalUrl(host, url); } catch (Throwable f) { Log.w(TAG, "Unable to open the frosted glass FAQ", f); } });
    }

    private void addOpacityRows(List<Row> rows, FeatureHost host, boolean en, String mode, int opacity, int tId, int sId, int ctId, int csId,
            StringValueConsumer writeMode, IntValueConsumer writeOpacity) {
        String title = t(tId), theme = t(R.string.gboard_patches_frosted_glass_transparency_theme);
        String custom = t(R.string.gboard_patches_frosted_glass_transparency_custom), hint = t(R.string.gboard_patches_frosted_glass_opacity_hint);
        boolean isCustom = GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM.equals(mode);
        rows.add(new SelectorRow(title, t(sId), isCustom ? custom : theme, en,
                () -> GboardPatchesSettingsContract.showChoiceDialog(host, title, new String[] {theme, custom},
                        new String[] {GboardFrostedGlassSettings.TRANSPARENCY_MODE_THEME, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM},
                        mode, "", () -> {}, v -> { writeMode.accept(v); GboardPatchesSettingsContract.refresh(host); })));
        if (isCustom) {
            String cTitle = t(ctId);
            rows.add(new SelectorRow(cTitle, t(csId), opacity + "%", en,
                    () -> GboardPatchesSettingsContract.showTextInputDialog(host, cTitle, hint, Integer.toString(opacity), v -> {
                        try { writeOpacity.accept(Integer.parseInt(v.trim())); GboardPatchesSettingsContract.refresh(host); }
                        catch (NumberFormatException ignored) { GboardPatchesSettingsContract.showMessage(host, hint); }
                    })));
        }
    }

    private Screen errorScreen() {
        return new Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(), "",
                Collections.singletonList(new StatusBlock(t(R.string.gboard_patches_frosted_glass_error_title),
                        t(R.string.gboard_patches_frosted_glass_error_summary), StatusTone.WARNING)), Collections.emptyList());
    }

    private String t(int id) { return GboardSettingsText.get(ctx, id); }
}
