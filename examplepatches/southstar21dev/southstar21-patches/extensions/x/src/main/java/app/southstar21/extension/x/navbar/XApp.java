package app.southstar21.extension.x.navbar;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.Toast;

import java.util.Collections;
import java.util.List;

import app.southstar21.extension.shared.bar.BarApp;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.BarSide;
import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.community.CommunityApp;
import app.southstar21.extension.shared.menu.MenuApp;
import app.southstar21.extension.shared.menu.MenuCommunity;
import app.southstar21.extension.shared.menu.MenuRow;
import app.southstar21.extension.shared.menu.Overlap;
import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.x.BuildConfig;
import app.southstar21.extension.x.XHooks;
import app.southstar21.extension.x.compat.Compatibility;

/** X, as the bar kit and the settings menu know it. */
public final class XApp extends BarApp {
    public static final XApp INSTANCE = new XApp();
    public static final MenuApp MENU = new MenuApp(INSTANCE, BuildConfig.PATCHES_VERSION) {
        @Override
        protected CommunityApp community() {
            return new MenuCommunity(this, "x").looksFor("Piko", context -> Compatibility.changed());
        }

        @Override
        public List<Overlap> overlaps(Context context) {
            return Compatibility.overlaps(INSTANCE.count);
        }

        @Override
        public String checkedWith() {
            return Compatibility.CHECKED_WITH;
        }

        @Override
        public String withoutEffect(Context context, Setting setting) {
            if (setting != BarSettings.SHRINK_ON_SCROLL) return null;
            if (!BarSettings.floats()) return "The docked bar always stays.";
            return staysWhole(context) ? "While TalkBack is on, the bar stays whole." : null;
        }

        @Override
        public List<MenuRow> rows() {
            String line = LastRun.line();
            if (line == null) return Collections.emptyList();
            return Collections.singletonList(MenuRow.opening("warning", "The bar is resting", line, XApp::tryAgain));
        }
    };

    /** The last look at X's bar: its tabs and its colors. */
    private volatile BarState seen;
    /** How many tabs X has in its bar now, ours or its own. Below 0 before the first. */
    private volatile int count = -1;

    private XApp() {
    }

    /** With TalkBack on, tabs are found by where they are. */
    static boolean staysWhole(Context context) {
        AccessibilityManager accessibility = context.getSystemService(AccessibilityManager.class);
        return accessibility != null && accessibility.isTouchExplorationEnabled();
    }

    private static void tryAgain(Activity activity) {
        LastRun.forget(activity);
        Toast.makeText(activity, Tr.t("It's back the next time X starts"), Toast.LENGTH_LONG).show();
    }

    void count(int tabs) {
        count = tabs;
    }

    /** What X's bar is like now. True when its colors are others than before. */
    boolean colors(BarState now) {
        BarState before = seen;
        seen = now;
        return before == null || before.light != now.light || before.ink != now.ink
                || before.background != now.background || before.accent != now.accent;
    }

    /** X's tabs as last seen, empty before that. */
    List<XTab> tabs() {
        BarState now = seen;
        return now == null ? Collections.emptyList() : now.tabs;
    }

    @Override
    public String name() {
        return "X";
    }

    @Override
    public char codeLetter() {
        return 'X';
    }

    @Override
    public List<BarTab> previewTabs(Activity activity) {
        List<XTab> now = tabs();
        // X without its glass layout never showed us its tabs.
        return TabLooks.preview(activity, now.size() >= XTab.FEWEST ? now : XTab.usual(Bridge.allTabs()));
    }

    @Override
    public BarSide previewSide(Activity activity) {
        return PostButton.preview(activity);
    }

    @Override
    public List<Setting> ownBehavior() {
        return Collections.singletonList(PostButton.IN_BAR);
    }

    /** X has a theme setting of its own. */
    @Override
    public boolean dark(Context context) {
        BarState now = seen;
        return now != null ? !now.light : super.dark(context);
    }

    /** X's pages scroll inside one view, which doesn't say whether what is under the finger can. */
    @Override
    public boolean canScroll(View view) {
        return true;
    }

    /** X keeps its bar's place clear of the navigation area. */
    @Override
    public boolean padsBelow() {
        return true;
    }

    @Override
    public int badgeColor(boolean dark) {
        BarState now = seen;
        return now != null ? now.accent | 0xFF000000 : 0xFF1D9BF0;
    }

    /** The page's color, if it has one: on black and white the bar is the usual near black and near white. */
    @Override
    public int surface(boolean dark) {
        BarState now = seen;
        if (now == null || now.light == dark) return 0;
        return surface(now.background, now.ink);
    }

    /** X's own page color, Dim's blue among them. */
    @Override
    public int page(boolean dark) {
        BarState now = seen;
        return now == null || now.light == dark ? 0 : now.background | 0xFF000000;
    }

    /** A little of the ink in the page's color, so the bar stands out from the page. */
    static int surface(int background, int ink) {
        int rgb = background & 0xFFFFFF;
        if (rgb == 0 || rgb == 0xFFFFFF) return 0;
        return 0xFF000000 | mix(background >> 16, ink >> 16) << 16 | mix(background >> 8, ink >> 8) << 8 | mix(background, ink);
    }

    /** What X's upload line stands on above the bar: always a little off the page's color. */
    int stripColor() {
        BarState now = seen;
        if (now == null) return 0;
        return 0xFF000000 | mix(now.background >> 16, now.ink >> 16) << 16
                | mix(now.background >> 8, now.ink >> 8) << 8 | mix(now.background, now.ink);
    }

    private static int mix(int page, int ink) {
        return Math.round((page & 0xFF) * 0.94f + (ink & 0xFF) * 0.06f);
    }

    @Override
    public int ink(boolean dark, boolean selected) {
        BarState now = seen;
        return now == null || now.light == dark ? 0 : now.ink | 0xFF000000;
    }

    @Override
    public void report(String part, Throwable error) {
        Log.e(XHooks.TAG, part + " stopped", error);
    }
}
