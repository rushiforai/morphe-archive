package app.voidhack.extension.applemusic.library;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.LibraryStrings;
import app.voidhack.extension.applemusic.settings.PatchSettings;

import android.app.Activity;
import android.content.Context;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public final class LibraryMenu {
    private static final int MENU_ID = 0x766f6964;
    private static final String COMPOSE_MENU_ITEM = MusicReflection.binding("Aa.C$d", "Ba.C$d", "mn0$a", "pn0$a");

    private LibraryMenu() {}

    private static final class MenuEntries extends ArrayList<Object> {
        final Object state;
        MenuEntries(Object state, List<?> entries) {
            if (entries != null) addAll(entries);
            this.state = state;
        }
    }

    public static List<?> withMenuState(Object state, List<?> entries) { return new MenuEntries(state, entries); }

    public static void addMenu(Object host, Menu menu) {
        if (menu.findItem(MENU_ID) != null) return;
        try {
            Activity activity = (Activity) MusicReflection.call(host, "getActivity");
            if (activity == null) return;
            menu.add(Menu.NONE, MENU_ID, 90, LibraryStrings.text(activity, "download_all")).setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            menu.findItem(MENU_ID).setOnMenuItemClickListener(item -> { LibraryTools.open(activity, 3); return true; });
        } catch (ReflectiveOperationException | RuntimeException exception) {
            PatchLog.w("AppleMusicLibraryTools", "Could not attach library menu", exception);
        }
    }

    private static boolean isLibrarySelected(Activity activity) throws ReflectiveOperationException {
        var resources = activity.getResources();
        String pkg = activity.getPackageName();
        int libraryId = resources.getIdentifier("top_level_library_page", "id", pkg);
        if (libraryId == 0) return false;
        if (PatchSettings.usesNavigationDrawer(activity)) {
            View drawer = activity.findViewById(resources.getIdentifier("drawer_nav_view", "id", pkg));
            if (drawer == null) return false;
            MenuItem checked = (MenuItem) MusicReflection.call(drawer, "getCheckedItem");
            return checked != null && checked.getItemId() == libraryId;
        }
        View tab = activity.findViewById(libraryId);
        return tab != null && tab.isSelected();
    }

    public static List<?> withTools(List<?> items, Context context) {
        if (!(context instanceof Activity activity)) return items;
        try {
            if (!isLibrarySelected(activity)) return items;
            Object menuState = items instanceof MenuEntries ? ((MenuEntries) items).state : null;
            WeakReference<Activity> owner = new WeakReference<>(activity);
            Object callback = MusicReflection.action(() -> {
                Activity current = owner.get();
                if (current != null && !current.isFinishing()) {
                    if (menuState != null) MusicReflection.call(menuState, "setValue", false);
                    LibraryTools.open(current, 3);
                }
            });
            List<Object> result = items == null ? new ArrayList<>() : new ArrayList<>(items);
            int icon = context.getResources().getIdentifier("ic_actionsheet_download", "drawable", context.getPackageName());
            if (icon == 0) throw new IllegalStateException("Library menu icon is unavailable");
            result.add(MusicReflection.create(COMPOSE_MENU_ITEM, LibraryStrings.text(activity, "download_all"), icon, null, null, callback));
            return result;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            PatchLog.w("AppleMusicLibraryTools", "Could not attach library menu", exception);
            return items;
        }
    }
}
