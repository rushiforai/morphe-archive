package app.southstar21.extension.instagram.menu;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.PatchesEntry;
import java.lang.ref.WeakReference;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.PatchRegistry;
import app.southstar21.extension.instagram.liquidglass.InstagramStyle;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.menu.SettingsScreenRow;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The menu's row on Instagram's own Settings and activity screen. Instagram draws that screen in
 * Compose from a list its server sends, so the row can't join the list: it sits above it, in a
 * column that takes the screen's place. HushGram puts its own row there the same way; ours goes
 * right under it, whichever of the two hooks runs first.
 *
 * Called from the settings screen fragment's onCreateView: {@link #creating} when it starts,
 * {@link #withRow} with each view it returns.
 */
public final class SettingsScreenRow {
    /** The key the fragment's arguments keep the screen it shows under, an enum. */
    private static final String SCREEN_ID = "screen_id";
    /** That enum's name for the top screen, Settings and activity. Enum names are kept. */
    private static final String MAIN_SETTINGS_SCREEN = "MAIN_SETTINGS_SCREEN";
    private static final String TAG = "southstar21_settings_row";
    /** HushGram's row on the same screen. */
    private static final String HUSHGRAM_TAG = "hushgram_settings_row";

    /** The fragment whose onCreateView is running. */
    private static WeakReference<Object> creating = new WeakReference<>(null);

    private SettingsScreenRow() {
    }

    @SuppressWarnings("unused")
    public static void creating(Object fragment) {
        creating = new WeakReference<>(fragment);
    }

    /** {@code screen} with the row above it on Settings and activity, else {@code screen}. */
    @SuppressWarnings("unused")
    public static View withRow(View screen) {
        Object fragment = creating.get();
        creating = new WeakReference<>(null);
        try {
            if (screen == null || !isMainScreen(fragment)) return screen;
            return addRow(screen);
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Settings screen row failed", t);
            return screen;
        }
    }

    @SuppressWarnings("deprecation") // The typed getSerializable is Android 13 and newer.
    private static boolean isMainScreen(Object fragment) throws ReflectiveOperationException {
        if (fragment == null) return false;
        Object arguments = fragment.getClass().getMethod("getArguments").invoke(fragment);
        if (!(arguments instanceof Bundle)) return false;
        Object screen = ((Bundle) arguments).getSerializable(SCREEN_ID);
        return screen instanceof Enum && MAIN_SETTINGS_SCREEN.equals(((Enum<?>) screen).name());
    }

    private static View addRow(View screen) {
        Context context = screen.getContext();
        int background = background(context);
        if (screen instanceof LinearLayout) {
            // HushGram's column (its row, a line, then the screen): ours goes in under its line.
            LinearLayout column = (LinearLayout) screen;
            if (column.findViewWithTag(TAG) != null) return screen;
            for (int i = 0; i < column.getChildCount(); i++) {
                if (!HUSHGRAM_TAG.equals(column.getChildAt(i).getTag())) continue;
                column.addView(row(context, background), Math.min(i + 2, column.getChildCount()), new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return screen;
            }
        }
        if (screen.getParent() != null) return screen;
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(background);
        column.addView(row(context, background), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(screen, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return column;
    }

    private static View row(Context context, int background) {
        PatchesEntry row = new PatchesEntry(context);
        row.setTag(TAG);
        row.setColors(0, background, ColorMath.luminance(background) < 0.5f);
        row.setLine(SettingsScreenRow::line);
        row.setOnClickListener(tapped -> {
            Activity activity = activityOf(tapped.getContext());
            if (activity == null) return;
            SettingsMenu.show(activity, icon(row), "Settings");
        });
        return row;
    }

    /**
     * The style of the bar that's on, else how many patches there are. The row asks again each time its
     * window is back in front, so this never throws.
     */
    private static CharSequence line() {
        try {
            if (LiquidGlassNavBarPatch.barActive()) return InstagramStyle.name(InstagramStyle.current());
            int patches = PatchRegistry.includedPatches().size();
            return patches == 0 ? null : Tr.n(patches, "1 patch", "%s patches");
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Settings screen row's line failed", t);
            return null;
        }
    }

    /** The mark on the row's card, which the menu grows out of; the row itself if it isn't there. */
    private static View icon(PatchesEntry row) {
        View card = row.getChildAt(0);
        View mark = card instanceof ViewGroup ? ((ViewGroup) card).getChildAt(0) : null;
        return mark != null ? mark : row;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** The page color of the screen the row joins, from Instagram's theme, or its own when the theme leaves it out. */
    private static int background(Context context) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        TypedArray theme = context.obtainStyledAttributes(new int[]{android.R.attr.colorBackground});
        try {
            return theme.getColor(0, night == Configuration.UI_MODE_NIGHT_YES ? 0xFF000000 : 0xFFFFFFFF);
        } finally {
            theme.recycle();
        }
    }
}
