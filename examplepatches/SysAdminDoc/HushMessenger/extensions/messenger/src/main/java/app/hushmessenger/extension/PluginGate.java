package app.hushmessenger.extension;

import android.util.Log;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Messenger's plugin gate (#207). Each plugin holder asks one overrider, by the plugin's full class name, whether the
 * plugin may be built, before it asks the server's kill switch. A yes skips the kill switch, a no means no plugin. The
 * patch asks {@link #answer} first: 1 lets the plugin in, -1 keeps it out and 0 leaves the question to Messenger.
 * Show People tab lets the People tab's content in on accounts whose kill switch took it away, so the tab Hush adds
 * isn't dropped again. Show Search tab lets the Search tab's content in and keeps the top bar's search icon out, so
 * search has one way in (#435). Hide QR code keeps the QR code plugins out, and Hide the Get started tip keeps out the plugin that
 * writes the empty chat list's prompt. Holders build their plugin once, so every answer is held for the run like the
 * bottom tabs are, and the switches take effect after a restart.
 * Public, since the calls come from Messenger's own classes in other packages.
 */
public final class PluginGate {
    static final String QR_CODE = "qr_code";
    static final String GET_STARTED_TIP = "get_started_tip";
    static final String PEOPLE_TAB_CONTENT = "com.facebook.messaging.peopletab.plugins.tab.tabcontent.PeopleTabContentImplementation";
    static final String EMPTY_CHAT_LIST = "com.facebook.messaging.neue.plugins.nullstate.inboxtabemptyview.MessengerInboxTabEmptyViewImplementation";
    /** The Search tab's plugin: its button opens Messenger's search screen, and the bar throws for a tab without it. */
    static final String SEARCH_TAB_CONTENT = "com.facebook.messaging.search.plugins.tab.tabcontent.SearchTabContentImplementation";
    /** The search icon in the chat list's top bar, which Messenger gives the accounts that get no Search tab. */
    static final String SEARCH_BUTTON = "com.facebook.messaging.search.plugins.toolbarbutton.searchbutton.InboxSearchToolbarButtonImplementation";
    /** Each plugin a switch answers for, by its full class name, and that switch. */
    static final Map<String, String> SWITCHES = Map.of(
        PEOPLE_TAB_CONTENT, Settings.SHOW_PEOPLE_TAB,
        SEARCH_TAB_CONTENT, Settings.SHOW_SEARCH_TAB,
        SEARCH_BUTTON, Settings.SHOW_SEARCH_TAB,
        "com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.qrcodebutton.qrcodetoolbarbutton.QrCodeToolBarButtonImplementation", QR_CODE,
        "com.facebook.messaging.navigation.plugins.qrcodefolder.folderitem.QrCodeFolderItem", QR_CODE,
        "com.facebook.messaging.qrcode.plugins.mesettings.QrCodeSetting", QR_CODE,
        EMPTY_CHAT_LIST, GET_STARTED_TIP);
    /** First answer this run for the switches that keep plugins out, by key, once Messenger asked. */
    static final ConcurrentHashMap<String, Boolean> held = new ConcurrentHashMap<>();
    private static final String TAG = "HushMessenger";
    /** Each plugin and place said once a run. */
    private static final Set<String> said = ConcurrentHashMap.newKeySet();

    private PluginGate() {}

    /**
     * The answer for the plugin named [implementation]: 1 to let it in, -1 to keep it out, 0 for Messenger's own gate.
     * A plugin no switch answers for, settings that aren't up yet and a failure all answer 0. Never throws.
     */
    public static int answer(String implementation) {
        String key = implementation != null ? SWITCHES.get(implementation) : null;
        if (key == null) return 0;
        try {
            if (!HostScreens.started) HostScreens.initializeLate();
            if (Settings.preferences == null) return 0;
            if (Settings.SHOW_PEOPLE_TAB.equals(key)) {
                // The same held answers the tab list uses, so the content is there exactly when the tab is.
                if (!Settings.heldBottomTab(key) || Settings.heldBottomTab("tab_people")) return 0;
                used(key, "the People tab's content is let through");
                return 1;
            }
            if (Settings.SHOW_SEARCH_TAB.equals(key)) {
                // Search moves to the bar, so its tab's plugin is let in and the top bar's search icon stays out.
                if (!Settings.heldBottomTab(key)) return 0;
                boolean tab = SEARCH_TAB_CONTENT.equals(implementation);
                used(key, tab ? "the Search tab's content is let through" : "kept the top bar's search icon out");
                return tab ? 1 : -1;
            }
            if (!held(key)) return 0;
            used(key, "kept Messenger's plugin out: " + implementation.substring(implementation.lastIndexOf('.') + 1));
            return -1;
        } catch (Throwable error) {
            Settings.hookFailed(key, "Can't answer Messenger's plugin gate", error);
            return 0;
        }
    }

    /**
     * Whether the QR code button stays out of the chat list's search bar, asked by the search bar's own check on every
     * draw. Held with the QR code plugins' answer, so the search bar, the top bar, the side menu and the profile screen
     * agree until a restart. Never throws.
     */
    public static boolean hideSearchQr() {
        try {
            if (!HostScreens.started) HostScreens.initializeLate();
            if (Settings.preferences == null || !held(QR_CODE)) return false;
            used(QR_CODE, "took the QR code out of the search bar");
            return true;
        } catch (Throwable error) {
            Settings.hookFailed(QR_CODE, "Can't take the QR code out of the search bar", error);
            return false;
        }
    }

    /** The first answer this run for [key]. putIfAbsent keeps whichever landed first, like the bottom tabs. */
    private static boolean held(String key) {
        Boolean answer = held.get(key);
        if (answer == null) {
            boolean now = Settings.wouldUse(key);
            answer = held.putIfAbsent(key, now);
            if (answer == null) answer = now;
        }
        return answer;
    }

    private static void used(String key, String what) {
        Settings.activeAt.put(key, System.currentTimeMillis());
        if (said.add(key + "|" + what)) Log.i(TAG, key + ": " + what);
    }

    /** Forgets the held answers and what was said, for the tests. */
    static void resetForTests() {
        held.clear();
        said.clear();
    }
}
