package app.southstar21.extension.pinterest;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import app.southstar21.extension.pinterest.bar.PinterestApp;
import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.menu.PatchesMenu;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.PatchesEntry;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's entry on Pinterest's own Settings page, over its list and under the page's title. */
final class SettingsRow {
    private static final String TAG = "southstar21_settings_row";
    private static final int RED = 0xFFE60023;

    private SettingsRow() {
    }

    static void add(View page, Activity activity) {
        if (activity == null || page.findViewWithTag(TAG) != null) return;
        View sheet = Res.find(page, "bottom_sheet_view");
        if (!(sheet instanceof RelativeLayout) || !addTo((RelativeLayout) sheet, activity)) {
            Log.w(PinterestHooks.TAG, "No place for the row on this Settings page: " + outline(page));
        }
    }

    /** A sheet with its title at the top and the list placed below that. The list moves down by the entry. */
    private static boolean addTo(RelativeLayout sheet, Activity activity) {
        View title = Res.find(sheet, "header_view"), list = Res.find(sheet, "p_recycler_view");
        if (title == null || list == null || title.getParent() != sheet || list.getParent() != sheet) return false;
        View entry = entry(activity, behind(list, activity));
        entry.setId(View.generateViewId());
        RelativeLayout.LayoutParams place = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        place.addRule(RelativeLayout.BELOW, title.getId());
        sheet.addView(entry, sheet.indexOfChild(list), place);
        RelativeLayout.LayoutParams under = (RelativeLayout.LayoutParams) list.getLayoutParams();
        under.addRule(RelativeLayout.BELOW, entry.getId());
        list.setLayoutParams(under);
        return true;
    }

    private static View entry(Activity activity, int page) {
        PatchesEntry entry = new PatchesEntry(activity);
        entry.setTag(TAG);
        entry.setBackgroundColor(page);
        entry.setColors(RED, page, ColorMath.luminance(page) < 0.5f);
        entry.setFonts(font(activity, "boldFont"), font(activity, "regularFont"));
        entry.setLine(() -> Tr.t("Navigation bar") + ": "
                + Tr.t(BarSettings.ON.get() ? BarMenu.STYLES[BarMenu.style()] : "Off"));
        entry.setOnClickListener(v -> PatchesMenu.open(activity, PinterestApp.MENU, v));
        return entry;
    }

    /** What the list stands on. Pinterest colors it by how the page is shown, before this. */
    private static int behind(View list, Activity activity) {
        for (View v : new View[]{Res.find(list, "recycler_adapter_view"), list}) {
            Drawable own = v == null ? null : v.getBackground();
            if (own instanceof ColorDrawable && ((ColorDrawable) own).getAlpha() == 255) return ((ColorDrawable) own).getColor();
        }
        return color(activity, "sema_color_background_default", android.R.attr.colorBackground);
    }

    /** The names of the views near the top of a page, for the log. */
    private static String outline(View page) {
        StringBuilder out = new StringBuilder();
        name(page, 0, out);
        return out.toString();
    }

    private static void name(View view, int depth, StringBuilder out) {
        String id = "-";
        try {
            if (view.getId() != View.NO_ID) id = view.getResources().getResourceEntryName(view.getId());
        } catch (RuntimeException ignored) {
            // Made in code: it has no name.
        }
        out.append(view.getClass().getSimpleName()).append('/').append(id);
        if (depth == 3 || !(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        out.append('[');
        for (int i = 0; i < group.getChildCount(); i++) {
            if (i > 0) out.append(' ');
            name(group.getChildAt(i), depth + 1, out);
        }
        out.append(']');
    }

    /** One of Pinterest's fonts, by the name its theme has for it, or null. */
    private static Typeface font(Activity activity, String own) {
        TypedValue value = new TypedValue();
        int id = Res.id(activity, own, "attr");
        try {
            if (id != 0 && activity.getTheme().resolveAttribute(id, value, true) && value.resourceId != 0) {
                return activity.getResources().getFont(value.resourceId);
            }
        } catch (RuntimeException e) {
            Log.w(PinterestHooks.TAG, "Pinterest's font isn't there", e);
        }
        return null;
    }

    private static int color(Context context, String own, int android) {
        TypedValue value = new TypedValue();
        int id = Res.id(context, own, "attr");
        if ((id == 0 || !context.getTheme().resolveAttribute(id, value, true)) && !context.getTheme().resolveAttribute(android, value, true)) {
            return 0xFF808080;
        }
        return value.resourceId != 0 ? context.getColor(value.resourceId) : value.data;
    }
}
