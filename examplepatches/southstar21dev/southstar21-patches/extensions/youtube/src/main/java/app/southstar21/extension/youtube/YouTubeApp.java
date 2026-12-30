package app.southstar21.extension.youtube;

import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.shared.bar.BarApp;
import app.southstar21.extension.shared.bar.BarIcon;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.community.CommunityApp;
import app.southstar21.extension.shared.menu.MenuApp;
import app.southstar21.extension.shared.menu.MenuCommunity;
import app.southstar21.extension.shared.menu.Overlap;
import app.southstar21.extension.youtube.compat.Compatibility;

/** YouTube, as the bar kit and the settings menu know it. */
public final class YouTubeApp extends BarApp {
    public static final YouTubeApp INSTANCE = new YouTubeApp();

    public static final MenuApp MENU = new MenuApp(INSTANCE, BuildConfig.PATCHES_VERSION) {
        @Override
        protected CommunityApp community() {
            return new MenuCommunity(this, "youtube").looksFor("Morphe Patches", Compatibility::changed); // i18n: skip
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
        public String withoutEffect(Context context, Setting setting) {
            boolean shrinks = BarSettings.SHRINK_ON_SCROLL.get() && BarSettings.SCROLL_ACTION.get() == BarSettings.SCROLL_SHRINK;
            if (setting != BarSettings.SHRINK_ON_SCROLL || !shrinks || BarSettings.floats()) return null;
            return "The Docked bar keeps its size. Hide works on it.";
        }
    };

    private YouTubeApp() {
    }

    @Override
    public String name() {
        return "YouTube";
    }

    @Override
    public char codeLetter() {
        return 'Y';
    }

    @Override
    public List<BarTab> previewTabs(Activity activity) {
        List<BarTab> tabs = new ArrayList<>();
        add(tabs, activity, "home", "home");
        add(tabs, activity, "shorts", "shorts");
        add(tabs, activity, "subscriptions", "subscriptions");
        add(tabs, activity, "gnp_sender_name_you", "person_circle");
        return tabs;
    }

    private static void add(List<BarTab> tabs, Activity activity, String label, String icon) {
        int outline = Res.id(activity, "yt_outline_experimental_" + icon + "_vd_theme_24", "drawable");
        int filled = Res.id(activity, "yt_fill_experimental_" + icon + "_vd_theme_24", "drawable");
        int text = Res.id(activity, label, "string");
        if (outline == 0 || text == 0) return;
        tabs.add(new BarTab(label, activity.getString(text), BarIcon.resource(activity, outline, filled)));
    }

    /** The attribute that holds the background of YouTube's pages, once looked up. */
    private int[] background;

    /** That background, as last seen. */
    private int page;

    /** YouTube has a theme setting of its own: the background it gives this screen tells. */
    @Override
    public boolean dark(Context context) {
        // The bar asks on every frame: nothing new is made for it.
        if (background == null) background = new int[]{Res.id(context, "ytBaseBackground", "attr")};
        if (background[0] != 0) {
            TypedArray values = context.obtainStyledAttributes(background);
            int color = values.getColor(0, 0);
            values.recycle();
            if (color != 0) {
                page = color | 0xFF000000;
                return !Colors.light(color);
            }
        }
        return super.dark(context);
    }

    /** What the pages fade to. */
    @Override
    public int page(boolean dark) {
        return page != 0 && Colors.light(page) != dark ? page : 0;
    }

    /** YouTube's red. */
    @Override
    public int badgeColor(boolean dark) {
        return 0xFFFF0033;
    }

    /**
     * The comments, the description and other panels over a page, with the dimmed page around them. And the
     * mini player: dragging it doesn't scroll the page.
     */
    @Override
    public boolean isSheet(View view) {
        int id = view.getId();
        if (id == View.NO_ID) return false;
        Context context = view.getContext();
        return id == Res.id(context, "app_engagement_panel_wrapper") || id == Res.id(context, "bottom_ui_container")
                || id == Res.id(context, "design_bottom_sheet") || id == Res.id(context, "watch_player");
    }
}
