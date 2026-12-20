package dev.jason.gboardpatches.extension.spacebarlogo;

import android.content.*;
import android.graphics.drawable.Drawable;
import android.util.Log;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;
import static dev.jason.gboardpatches.extension.spacebarlogo.GboardSpacebarLogoSettings.*;

public final class GboardSpacebarLogoSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private static final String[] ICON_VALUES = {ICON_GOOGLE_G, ICON_GOOGLE_G_COLOR, ICON_HEART, ICON_EMOJI, ICON_CUSTOM_IMAGE},
            ICON_FALLBACKS = {"Google G", "Google G (color)", "Heart", "Emoji", "Custom image"},
            COLOR_VALUES = {COLOR_VALUE_AUTO, GOOGLE_BLUE, GOOGLE_RED, GOOGLE_YELLOW, GOOGLE_GREEN, BLACK, WHITE, COLOR_SELECTION_CUSTOM},
            COLOR_FALLBACKS = {"Automatic", "Blue", "Red", "Yellow", "Green", "Black", "White", "Custom"};
    private static final int[] ICON_LABEL_RES = {
            R.string.gboard_patches_spacebar_logo_icon_google_g, R.string.gboard_patches_spacebar_logo_icon_google_color,
            R.string.gboard_patches_spacebar_logo_icon_heart, R.string.gboard_patches_spacebar_logo_icon_emoji,
            R.string.gboard_patches_spacebar_logo_icon_image
    }, ICON_DRAWABLE_IDS = GboardSpacebarLogoAdapter.iconDrawableResourceIds(), COLOR_LABEL_RES = {
            R.string.gboard_patches_spacebar_logo_color_automatic, R.string.gboard_patches_spacebar_logo_color_google_blue,
            R.string.gboard_patches_spacebar_logo_color_google_red, R.string.gboard_patches_spacebar_logo_color_google_yellow,
            R.string.gboard_patches_spacebar_logo_color_google_green, R.string.gboard_patches_spacebar_logo_color_black,
            R.string.gboard_patches_spacebar_logo_color_white, R.string.gboard_patches_spacebar_logo_color_custom
    };
    private final Context context;
    public GboardSpacebarLogoSettingsFeature(Context context) { this.context = context; }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_spacebar_logo_title, "Spacebar Logo"); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_spacebar_logo_summary, ""); }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_SPACEBAR_LOGO);
    }
    @Override public Boolean isEntryActive(Context ctx) {
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(ctx); return prefs == null ? null : readEnabled(prefs);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context hostCtx = host == null ? null : host.getContext();
            if (hostCtx == null) return errorScreen();
            SharedPreferences prefs = GboardPatchesSettings.preferences(hostCtx); ensureDefaults(prefs);
            boolean enabled = readEnabled(prefs), hasImage = !readImage(prefs).isEmpty(), tintImg = readImageTint(prefs);
            String color = readColorHex(prefs), selection = readColorSelection(prefs), custom = readCustomColorHex(prefs), icon = readIcon(prefs);
            boolean imageSelected = ICON_CUSTOM_IMAGE.equals(icon), colorEnabled = !ICON_GOOGLE_G_COLOR.equals(icon) && (!imageSelected || tintImg);
            String[] iconLabels = labels(ICON_LABEL_RES, ICON_FALLBACKS), colorLabels = labels(COLOR_LABEL_RES, COLOR_FALLBACKS);

            List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
            rows.add(new GboardPatchesSettingsContract.ToggleRow(getEntryTitle(), getEntrySummary(), true, enabled,
                    v -> runAndRefresh(host, "update enabled state", () -> writeEnabled(hostCtx, v))).setMasterToggle(true));
            rows.add(new GboardPatchesSettingsContract.SelectorRow(
                    t(R.string.gboard_patches_spacebar_logo_icon_title, "Spacebar icon"),
                    t(R.string.gboard_patches_spacebar_logo_icon_summary, ""), displayIcon(icon, iconLabels), true,
                    () -> showIconDialog(host, hostCtx, icon, prefs, iconLabels)));
            rows.add(new GboardPatchesSettingsContract.SelectorRow(
                    t(R.string.gboard_patches_spacebar_logo_color_title, "Logo color"),
                    colorEnabled ? t(R.string.gboard_patches_spacebar_logo_color_summary, "")
                            : t(R.string.gboard_patches_spacebar_image_original_summary, "This image keeps its original colors."),
                    colorEnabled ? (isAutomaticColor(color) ? colorLabels[0] : color)
                            : t(R.string.gboard_patches_spacebar_image_original, "Original colors"),
                    colorEnabled, () -> showColorDialog(host, hostCtx, color, selection, custom, colorLabels)));
            rows.add(new GboardPatchesSettingsContract.ActionRow(
                    t(hasImage ? R.string.gboard_patches_spacebar_image_replace : R.string.gboard_patches_spacebar_image_import, "Import image"),
                    t(R.string.gboard_patches_spacebar_image_import_summary, "PNG, WebP or JPEG, up to 8 MB."), true,
                    () -> runSafely("import spacebar image", () -> importImage(host, hostCtx))));
            if (imageSelected && hasImage) {
                rows.add(new GboardPatchesSettingsContract.ToggleRow(
                        t(R.string.gboard_patches_spacebar_image_tint, "Apply a single color"),
                        t(R.string.gboard_patches_spacebar_image_tint_summary, ""), true, tintImg,
                        v -> runAndRefresh(host, "change image color mode", () -> writeImageTint(hostCtx, v))));
            }
            if (hasImage) {
                rows.add(new GboardPatchesSettingsContract.ActionRow(
                        t(R.string.gboard_patches_spacebar_image_remove, "Remove imported image"), "", true,
                        () -> runAndRefresh(host, "remove spacebar image", () -> removeImage(hostCtx))));
            }
            int sizePercent = readSizePercent(prefs);
            rows.add(new GboardPatchesSettingsContract.SelectorRow(
                    t(R.string.gboard_patches_spacebar_logo_size_title, "Icon size"),
                    t(R.string.gboard_patches_spacebar_logo_size_summary, ""), sizePercent + "%", true,
                    () -> runSafely("choose spacebar image size", () -> showSizeDialog(host, hostCtx, sizePercent, colorLabels))));

            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), t(R.string.gboard_patches_header_badge, "Rambler Bangla"), getEntryTitle(), "", Collections.emptyList(),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section(
                            t(R.string.gboard_patches_spacebar_logo_section_appearance, "Appearance"), rows)),
                    GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable t) { Log.w(TAG, "Failed to render spacebar logo settings", t); return errorScreen(); }
    }

    private void showIconDialog(GboardPatchesSettingsContract.FeatureHost host, Context hostCtx,
            String current, SharedPreferences prefs, String[] iconLabels) {
        runSafely("show icon dialog", () -> {
            Drawable[] previews = new Drawable[ICON_VALUES.length]; int[] stockPositions = {0, 2, 3};
            for (int i = 0; i < ICON_DRAWABLE_IDS.length; i++) { try { previews[stockPositions[i]] = hostCtx.getDrawable(ICON_DRAWABLE_IDS[i]); } catch (Throwable ignored) {} }
            previews[1] = GboardSpacebarLogoImages.googleDrawable(hostCtx.getResources());
            previews[4] = GboardSpacebarLogoImages.customDrawable(hostCtx.getResources(), readImage(prefs));
            GboardPatchesSettingsContract.showManagedDialog(host, GboardSpacebarLogoDialogs.iconDialog(hostCtx,
                    t(R.string.gboard_patches_spacebar_logo_icon_dialog_title, "Spacebar icon"),
                    iconLabels, ICON_VALUES, previews, current, value -> runSafely("update icon", () -> {
                        if (ICON_CUSTOM_IMAGE.equals(value) && readImage(prefs).isEmpty()) importImage(host, hostCtx);
                        else { writeIcon(hostCtx, value); GboardPatchesSettingsContract.refresh(host); }
                    })));
        });
    }

    private void importImage(GboardPatchesSettingsContract.FeatureHost host, Context hostCtx) {
        GboardPatchesSettingsContract.openBinaryDocument(host,
                new String[] {"image/png", "image/webp", "image/jpeg"}, GboardSpacebarLogoImages.MAX_IMPORT_BYTES, doc -> {
                    try {
                        if (!writeImage(hostCtx, GboardSpacebarLogoImages.importImage(doc.getData()))) throw new java.io.IOException("Image setting could not be saved");
                        GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_spacebar_image_imported, "Image imported."));
                        GboardPatchesSettingsContract.refresh(host);
                    } catch (Throwable failure) {
                        Log.w(TAG, "Failed to import spacebar image", failure);
                        GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_spacebar_image_failed, "Could not import this image."));
                    }
                });
    }

    private void showSizeDialog(GboardPatchesSettingsContract.FeatureHost host, Context hostCtx, int curSize, String[] colorLabels) {
        String title = t(R.string.gboard_patches_spacebar_logo_size_title, "Icon size");
        String[] values = {"30", "60", "80", "100", "CUSTOM"}, labels = {"30%",
                t(R.string.gboard_patches_spacebar_logo_size_default, "60% (default)"), "80%",
                t(R.string.gboard_patches_spacebar_logo_size_max, "100% (largest)"), colorLabels[colorLabels.length - 1]};
        java.util.function.IntConsumer save = v -> runSafely("save image size", () -> {
            if (!GboardSpacebarLogoContract.isValidSizePercent(v)) {
                GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_spacebar_logo_size_invalid, "Enter a size between 10 and 100%."));
            } else if (writeSizePercent(hostCtx, v)) GboardPatchesSettingsContract.refresh(host);
        });
        GboardPatchesSettingsContract.showChoiceDialog(host, title, labels, values, Integer.toString(curSize), "CUSTOM",
                () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(host, title,
                        t(R.string.gboard_patches_spacebar_logo_size_hint, "10–100% (default: 60)"), curSize, save::accept),
                v -> save.accept(Integer.parseInt(v)));
    }

    private void showColorDialog(GboardPatchesSettingsContract.FeatureHost host, Context hostCtx,
            String curColor, String curSel, String customColor, String[] colorLabels) {
        String[] summaries = {t(R.string.gboard_patches_spacebar_logo_color_automatic_summary, ""),
                COLOR_VALUES[1], COLOR_VALUES[2], COLOR_VALUES[3], COLOR_VALUES[4],
                COLOR_VALUES[5], COLOR_VALUES[6], customColor == null ? "" : customColor};
        String title = t(R.string.gboard_patches_spacebar_logo_color_dialog_title, "Logo color");
        runSafely("show color dialog", () -> GboardPatchesSettingsContract.showManagedDialog(host,
                GboardSpacebarLogoDialogs.paletteDialog(hostCtx, title, colorLabels.clone(), summaries,
                        COLOR_VALUES.clone(), curSel, COLOR_SELECTION_CUSTOM,
                        () -> showCustomColorDialog(host, hostCtx, title, curColor, customColor),
                        v -> runAndRefresh(host, "update color", () -> writeColorHex(hostCtx, v)))));
    }

    private void showCustomColorDialog(GboardPatchesSettingsContract.FeatureHost host, Context hostCtx,
            String title, String curColor, String customColor) {
        String init = customColor != null ? customColor : isAutomaticColor(curColor) ? DEFAULT_COLOR_HEX : curColor;
        runSafely("show custom color dialog", () -> GboardPatchesSettingsContract.showManagedDialog(host,
                GboardSpacebarLogoDialogs.colorPickerDialog(hostCtx, title,
                        t(R.string.gboard_patches_spacebar_logo_color_opacity, "Opacity"),
                        t(R.string.gboard_patches_spacebar_logo_color_code, "Color code"),
                        t(R.string.gboard_patches_spacebar_logo_color_code_hint, "#RRGGBB"),
                        t(R.string.gboard_patches_spacebar_logo_color_code_invalid, "Invalid color code"),
                        init, v -> runAndRefresh(host, "update custom color", () -> writeCustomColor(hostCtx, v)))));
    }

    private String[] labels(int[] resIds, String[] fallbacks) {
        String[] out = new String[resIds.length]; for (int i = 0; i < resIds.length; i++) out[i] = t(resIds[i], fallbacks[i]); return out;
    }
    private static String displayIcon(String icon, String[] iconLabels) {
        for (int i = 0; i < ICON_VALUES.length; i++) if (ICON_VALUES[i].equals(icon)) return iconLabels[i]; return iconLabels[0];
    }
    private GboardPatchesSettingsContract.Screen errorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), t(R.string.gboard_patches_header_badge, "Rambler Bangla"), getEntryTitle(), "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        t(R.string.gboard_patches_spacebar_logo_error_title, "Spacebar Logo unavailable"),
                        t(R.string.gboard_patches_spacebar_logo_error_summary, ""), GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }
    private String t(int resId, String fallback) {
        try { return GboardSettingsText.get(context, resId); }
        catch (Throwable t) { try { Log.w(TAG, "Failed to resolve spacebar logo settings text", t); } catch (Throwable ignored) {} return fallback; }
    }
    private static void runAndRefresh(GboardPatchesSettingsContract.FeatureHost host, String op, Runnable action) {
        runSafely(op, () -> { action.run(); GboardPatchesSettingsContract.refresh(host); });
    }
    private static void runSafely(String op, Runnable action) {
        if (action == null) return; try { action.run(); } catch (Throwable t) { try { Log.w(TAG, "Failed to " + op, t); } catch (Throwable ignored) {} }
    }
}
