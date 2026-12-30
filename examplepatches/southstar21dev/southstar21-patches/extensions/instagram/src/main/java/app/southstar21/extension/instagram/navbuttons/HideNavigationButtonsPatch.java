package app.southstar21.extension.instagram.navbuttons;

import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import app.southstar21.extension.shared.settings.SystemColors;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.instagram.tabs.TabsHook;
import app.southstar21.extension.instagram.Health;

/**
 * Hide navigation buttons patch. The tabs are removed by {@link TabsHook}, which filters the
 * tab list Instagram builds when the main activity starts. The heart at the top of the home
 * page isn't a tab, so it's hidden by {@link #onActivityButton}.
 */
public final class HideNavigationButtonsPatch {
    /** Where it records that it stopped working. */
    private static final Health.Feature ACTIVITY = Health.feature("Navigation buttons", "Activity");

    static final BooleanSetting HIDE_SEARCH = new BooleanSetting("nav_buttons_hide_search",
            "Search", "The Search and Explore tab.", true, false)
            .help("Takes the Search tab out of the bar, and with it the Explore grid of posts picked for you. "
                    + "Like every change here, it shows after Instagram restarts.");
    static final BooleanSetting HIDE_REELS = new BooleanSetting("nav_buttons_hide_reels",
            "Reels", "The Reels tab.", true, false)
            .help("Takes the Reels tab out of the bar, so the endless reels feed is no longer one tap away. "
                    + "Reels in the home feed, in Explore and in chats are in Disable Reels.");
    static final BooleanSetting HIDE_CREATE = new BooleanSetting("nav_buttons_hide_create",
            "Create", "The + button for new posts, shown in the bar on some accounts.", true, false)
            .help("Some accounts have a + button in the bar for new posts. This takes it out; you can still "
                    + "post with the + at the top of your profile.");
    static final BooleanSetting HIDE_MESSAGES = new BooleanSetting("nav_buttons_hide_messages",
            "Messages", "Direct messages are still reachable from the home page.", true, false)
            .help("Takes Messages out of the bar. Your chats stay close: the messages button at the top of Home "
                    + "still opens them.");
    static final BooleanSetting HIDE_ACTIVITY = new BooleanSetting("nav_buttons_hide_activity",
            "Activity", "The heart, at the top of the home page or in the bar.", true, false)
            .help("Hides the heart that opens your likes, comments and new followers, at the top of Home or, on "
                    + "some accounts, in the bar.");
    static final BooleanSetting HIDE_DYNAMIC = new BooleanSetting("nav_buttons_hide_dynamic",
            "Rotating tab", "The tab Instagram swaps between features on some accounts.", true, false)
            .help("On some accounts Instagram fills one tab with whatever it is trying out, and swaps it now "
                    + "and then. This takes that tab away.");

    public static final PatchSettings SETTINGS = new PatchSettings("nav_buttons",
            "Navigation buttons",
            "Choose which tabs to hide from the bottom bar.",
            HideNavigationButtonsPatch::isIncluded,
            new SettingsGroup("Hide",
                    "Home and Profile always stay: the southstar21 Patches menu lives on Profile.",
                    HIDE_REELS, HIDE_MESSAGES, HIDE_SEARCH, HIDE_CREATE, HIDE_ACTIVITY, HIDE_DYNAMIC))
            .scenes(NavButtonsScene::create)
            .heroes(NavHero::create, "Only the tabs you want")
            .icon(Icons.Glyph.TABS, SystemColors.GREEN_LIGHT)
            .about("Hides the tabs you pick from the bottom bar: Search and Explore, Reels, Create, Messages, "
                    + "Activity and the tab Instagram rotates between features. Home and Profile always stay. "
                    + "Messages are still reachable from the home page. Changes apply after Instagram restarts.",
                    "Fewer buttons means fewer ways to drift into something you didn't open Instagram for. Hide "
                    + "Reels and Search, and the bar is just your feed, your messages and your profile.");

    /** The heart buttons a layout listener already keeps hidden. */
    private static final Set<View> KEPT_HIDDEN = Collections.newSetFromMap(new WeakHashMap<>());

    /** The patch makes this return true, so the menu only shows patches that were applied. */
    @SuppressWarnings("unused")
    public static boolean isIncluded() {
        return false;
    }

    /**
     * Called when the home page's action bar sets up its heart button. Hides it and keeps it
     * hidden, since Instagram shows it again when it changes the bar.
     */
    @SuppressWarnings("unused")
    public static void onActivityButton(View button) {
        try {
            if (button == null || !SETTINGS.isActive() || !HIDE_ACTIVITY.get()) return;
            button.setVisibility(View.GONE);
            // One keeper per button: the heart is set up again each time the bar changes.
            if (!KEPT_HIDDEN.add(button)) return;
            ViewTreeObserver.OnGlobalLayoutListener keeper = () -> {
                if (button.getVisibility() != View.GONE) button.setVisibility(View.GONE);
            };
            // Only while it's in a window, on that window's own observer: the one a view has before
            // that is dropped as it's attached, and couldn't be used to stop listening.
            button.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    v.getViewTreeObserver().addOnGlobalLayoutListener(keeper);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    v.getViewTreeObserver().removeOnGlobalLayoutListener(keeper);
                }
            });
            if (button.isAttachedToWindow()) button.getViewTreeObserver().addOnGlobalLayoutListener(keeper);
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Failed to hide activity button", t);
            Health.report(ACTIVITY, t);
        }
    }

    /**
     * @param tab name of Instagram's IgTab enum constant, e.g. "CLIPS"
     */
    public static boolean hides(String tab) {
        if (!SETTINGS.isActive()) return false;
        switch (tab) {
            case "SEARCH":
                return HIDE_SEARCH.get();
            case "CLIPS":
                return HIDE_REELS.get();
            case "CREATION":
            case "SHARE":
                return HIDE_CREATE.get();
            case "DIRECT":
                return HIDE_MESSAGES.get();
            case "NEWS":
                return HIDE_ACTIVITY.get();
            case "DYNAMIC_TAB":
                return HIDE_DYNAMIC.get();
            default:
                return false;
        }
    }
}
