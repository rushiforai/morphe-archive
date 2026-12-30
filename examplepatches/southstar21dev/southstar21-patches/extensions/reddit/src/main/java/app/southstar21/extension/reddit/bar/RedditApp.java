package app.southstar21.extension.reddit.bar;

import android.app.Activity;
import android.content.Context;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.reddit.BuildConfig;
import app.southstar21.extension.reddit.compat.Compatibility;
import app.southstar21.extension.shared.bar.BarApp;
import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.shared.community.CommunityApp;
import app.southstar21.extension.shared.menu.MenuApp;
import app.southstar21.extension.shared.menu.MenuCommunity;
import app.southstar21.extension.shared.menu.MenuRow;
import app.southstar21.extension.shared.menu.Overlap;
import app.southstar21.extension.shared.menu.PatchesMenu;

/** Reddit, as the bar kit and the settings menu know it. */
public final class RedditApp extends BarApp {
    public static final RedditApp INSTANCE = new RedditApp();
    public static final MenuApp MENU = new MenuApp(INSTANCE, BuildConfig.PATCHES_VERSION) {
        @Override
        protected CommunityApp community() {
            return new MenuCommunity(this, "reddit").looksFor("Morphe Patches", Compatibility::changed); // i18n: skip
        }

        @Override
        public List<Overlap> overlaps(Context context) {
            return Compatibility.overlaps(context);
        }

        @Override
        public String checkedWith() {
            return Compatibility.CHECKED_WITH;
        }

        @Override
        public List<MenuRow> rows() {
            List<MenuRow> rows = new ArrayList<>();
            String line = CrashGuard.line();
            if (line != null) rows.add(MenuRow.opening("warning", "The bar is resting", line, RedditApp::tryAgain));
            return rows;
        }
    };

    private RedditApp() {
    }

    private static void tryAgain(Activity activity) {
        CrashGuard.forget(activity);
        PatchesMenu.restart(activity, MENU);
    }

    @Override
    public String name() {
        return "Reddit";
    }

    @Override
    public char codeLetter() {
        return 'R';
    }

    @Override
    public List<BarTab> previewTabs(Activity activity) {
        return TabIcons.preview(activity);
    }

    /** Reddit has a theme setting of its own: the color of its bar tells. */
    @Override
    public boolean dark(Context context) {
        Boolean seen = BarHooks.dark();
        return seen != null ? seen : super.dark(context);
    }

    /** The bar's own: its themes differ in more than dark and light. */
    @Override
    public int page(boolean dark) {
        return BarHooks.page();
    }

    /** Reddit's orange. */
    @Override
    public int badgeColor(boolean dark) {
        return 0xFFFF4500;
    }
}
