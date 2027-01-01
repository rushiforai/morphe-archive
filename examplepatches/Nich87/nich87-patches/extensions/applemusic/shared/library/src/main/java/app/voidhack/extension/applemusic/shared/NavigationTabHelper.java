package app.voidhack.extension.applemusic.shared;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.voidhack.extension.applemusic.appearance.ChoiceSettingsPage;
import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.settings.PatchSettings;

import java.util.ArrayList;
import java.util.List;

/** Shared navigation state and layout helpers used by phone and tablet surfaces. */
public final class NavigationTabHelper {
    public static final String[][] NAVIGATION = {
            {"nav_home", "listen_now", "top_level_home_page"},
            {"nav_new", "new_tab_name", "top_level_new_page"},
            {"nav_radio", "radio", "top_level_radio_page"},
            {"nav_library", "setting_library", "top_level_library_page"},
            {"nav_search", "search", "top_level_search_page"}
    };
    private static volatile SharedPreferences preferences;

    private NavigationTabHelper() {}

    public static void initialize(Context context) {
        if (context != null) preferences = context.getSharedPreferences(
                "voidhack_menu_visibility", Context.MODE_PRIVATE);
    }

    public static boolean isTabHidden(String key) {
        SharedPreferences store = preferences;
        if (store == null || key == null) return false;
        String normalized = key.startsWith("nav_") ? key : "nav_" + key;
        return store.getBoolean(normalized, false);
    }

    public static boolean hidden(String key) { return isTabHidden(key); }

    public static void fitVisibleTabs(View bar, int originalCount, int visibleCount) {
        if (bar == null || !(bar.getParent() instanceof View parent)
                || !(bar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)
                || bar.getId() == View.NO_ID) return;
        Object tag = bar.getTag(bar.getId());
        if (tag != null && !(tag instanceof FitState)) return;
        FitState state = (FitState) tag;
        if (visibleCount <= 0 || visibleCount >= originalCount) {
            if (state != null) {
                parent.removeOnLayoutChangeListener(state);
                setWidth(bar, state.stockLayoutWidth);
                bar.setTag(bar.getId(), null);
            }
            return;
        }
        if (state == null) {
            state = new FitState(bar);
            bar.setTag(bar.getId(), state);
            parent.addOnLayoutChangeListener(state);
        }
        state.originalCount = originalCount;
        state.visibleCount = visibleCount;
        state.fit(parent);
    }

    public static void addMinimizedLeftTabRow(SettingsPage page, LinearLayout group, Runnable refresh) {
        Activity activity = page.activity;
        SharedPreferences store = PatchSettings.appearancePreferences(activity);
        String title = PatchSettings.label(activity, "minimized_left_tab");
        List<String> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        entries.add("");
        labels.add(PatchSettings.label(activity, "current_tab"));
        for (String[] tab : NAVIGATION) {
            if (hidden(tab[0])) continue;
            entries.add(tab[2]);
            labels.add(activity.getString(LibraryStrings.id(activity, "string", tab[1])));
        }
        String saved = store.getString(PatchSettings.MINIMIZED_LEFT_TAB, "");
        int selected = Math.max(0, entries.indexOf(saved));
        page.addActionRow(group, title, labels.get(selected), () -> {
            ChoiceSettingsPage picker = new ChoiceSettingsPage(activity, title, PatchSettings.backLabel(activity),
                    labels, selected, PatchSettings.label(activity, "minimized_left_tab_hint"),
                    index -> store.edit().putString(PatchSettings.MINIMIZED_LEFT_TAB, entries.get(index)).apply());
            picker.dialog.setOnDismissListener(dialog -> refresh.run());
        });
    }

    private static void setWidth(View view, int width) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params.width != width) {
            params.width = width;
            view.setLayoutParams(params);
        }
    }

    private static final class FitState implements View.OnLayoutChangeListener {
        final View bar;
        final int stockLayoutWidth;
        int originalCount;
        int visibleCount;

        FitState(View bar) {
            this.bar = bar;
            this.stockLayoutWidth = bar.getLayoutParams().width;
        }

        @Override public void onLayoutChange(View parent, int left, int top, int right, int bottom,
                                             int oldLeft, int oldTop, int oldRight, int oldBottom) {
            fit(parent);
        }

        void fit(View parent) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
            int stockWidth = parent.getWidth() - parent.getPaddingLeft() - parent.getPaddingRight()
                    - params.getMarginStart() - params.getMarginEnd();
            int padding = bar.getPaddingLeft() + bar.getPaddingRight();
            if (stockWidth <= padding || originalCount <= 0) return;
            int menuWidth = Math.round((stockWidth - padding) * ((float) visibleCount / originalCount));
            setWidth(bar, padding + menuWidth);
        }
    }
}
