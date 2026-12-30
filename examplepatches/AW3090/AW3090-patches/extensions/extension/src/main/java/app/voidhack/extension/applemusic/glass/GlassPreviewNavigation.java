package app.voidhack.extension.applemusic.glass;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.PopupMenu;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.menus.BottomBarWidth;
import app.voidhack.extension.applemusic.menus.MenuVisibility;

final class GlassPreviewNavigation {
    private GlassPreviewNavigation() {}

    static void install(SettingsPage page, GlassPreview preview, FrameLayout.LayoutParams params) {
        ViewGroup navigation = inflate(page, "navigation");
        Menu menu = configure(navigation);
        GlassController controller = new GlassController(navigation, preview, preview.backdrop(navigation));
        navigation.setBackground(controller.material);
        navigation.addOnAttachStateChangeListener(controller);
        preview.addView(navigation, params);
        int visible = 0;
        for (int i = 0; i < menu.size(); i++) if (menu.getItem(i).isVisible()) visible++;
        BottomBarWidth.fitVisibleTabs(navigation, menu.size(), visible);
    }

    static ViewGroup inflate(SettingsPage page, String name) {
        int layout = page.activity.getResources().getIdentifier(
                "voidhack_glass_" + name, "layout", page.activity.getPackageName());
        ViewGroup navigation = (ViewGroup) page.activity.getLayoutInflater().inflate(layout, null);
        navigation.setOnApplyWindowInsetsListener((view, insets) -> insets);
        navigation.setClipToOutline(false);
        navigation.setElevation(0f);
        navigation.setOutlineProvider(null);
        return navigation;
    }

    static Menu configure(ViewGroup navigation) {
        Menu menu;
        try {
            menu = (Menu) navigation.getClass().getMethod("getMenu").invoke(navigation);
        } catch (ReflectiveOperationException exception) {
            PatchLog.w(LiquidGlass.TAG, "Keeping default preview tabs: navigation API unavailable", exception);
            PopupMenu fallback = new PopupMenu(navigation.getContext(), navigation);
            fallback.inflate(navigation.getResources().getIdentifier("bottom_navigation_menu_multiply",
                    "menu", navigation.getContext().getPackageName()));
            menu = fallback.getMenu();
        }
        MenuItem selected = null;
        for (int index = 0; index < menu.size(); index++) {
            MenuItem item = menu.getItem(index);
            String key = switch (navigation.getResources().getResourceEntryName(item.getItemId())) {
                case "action_listen_now_deprecated" -> "nav_home";
                case "action_browse_deprecated" -> "nav_new";
                case "action_multiply_radio_deprecated" -> "nav_radio";
                case "action_library_deprecated" -> "nav_library";
                case "search_fragment_deprecated" -> "nav_search";
                default -> null;
            };
            if (key != null && MenuVisibility.hidden(key)) item.setVisible(false);
            if (item.isVisible() && (selected == null || "nav_new".equals(key))) selected = item;
        }
        if (selected != null) selected.setCheckable(true).setChecked(true);
        return menu;
    }
}
