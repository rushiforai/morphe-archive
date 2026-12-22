package app.tweakbox.extension.reddit;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/** Settings that only work with another one on, and History's tab without a copy on the device. */
public class SettingsNeedTest {
    private static final String OWNER = "fixture";
    private final Map<String, Object> stored = new HashMap<>();
    private final boolean[] on = new boolean[2];

    private SettingsNeed need(int i) { return new SettingsNeed("Need " + i, () -> on[i], () -> on[i] = true); }

    @Before public void setUp() throws Exception {
        Object[] edit = new Object[1];
        edit[0] = Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{SharedPreferences.Editor.class},
                (proxy, method, args) -> {
                    if (method.getName().startsWith("put")) stored.put((String) args[0], args[1]);
                    if (method.getName().equals("remove")) stored.remove(args[0]);
                    return method.getReturnType() == void.class ? null
                            : method.getReturnType() == boolean.class ? (Object) true : edit[0];
                });
        storage(Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{SharedPreferences.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("edit")) return edit[0];
                    if (method.getName().equals("contains")) return stored.containsKey(args[0]);
                    return stored.containsKey(args[0]) ? stored.get(args[0]) : args[1];
                }));
    }

    @After public void tearDown() throws Exception { storage(null); }

    private static void storage(Object value) throws Exception {
        Field field = PersonalListOptions.class.getDeclaredField("storage");
        field.setAccessible(true);
        field.set(null, value);
    }

    @Test public void onlyWhatIsOffIsAskedForAndTurnedOn() {
        List<SettingsNeed> needs = Arrays.asList(need(0), need(1));
        on[0] = true;
        assertFalse(SettingsNeed.met(needs));
        List<SettingsNeed> missing = SettingsNeed.missing(needs);
        assertEquals(1, missing.size());
        assertEquals("\n• Need 1", SettingsNeed.lines(missing));
        SettingsNeed.turnOnAll(missing);
        assertTrue(SettingsNeed.met(needs));
        assertTrue(SettingsNeed.missing(needs).isEmpty());
    }

    @Test public void archiveAndChatSearchSwitchesNameWhatTheyNeed() {
        for (String key : new String[]{ExtraFeatures.RECOVER_THREADS, ExtraFeatures.DISCOVER, ExtraFeatures.COMMUNITIES})
            assertEquals(ExtraFeatures.ARCHIVE, SettingsNeed.neededBy(key));
        assertEquals(ExtraFeatures.SEARCH, SettingsNeed.neededBy(ExtraFeatures.SLIDE_CHATS));
        // The filters work on whatever Reddit loads.
        for (String key : new String[]{ExtraFeatures.FEED_FILTERS, ExtraFeatures.COMMENT_FILTERS,
                ExtraFeatures.RECOVER_PROFILES, ExtraFeatures.ARCHIVE}) assertNull(SettingsNeed.neededBy(key));
    }

    @Test public void historyShownInTheTabEditorNeedsNoCopyOnTheDevice() {
        assertFalse("nothing chosen: Reddit's default", PersonalListOptions.historyShown(OWNER));

        stored.put(OWNER + ".list_order.enabled", true);
        assertEquals(PersonalListOptions.Mode.LIVE, PersonalListOptions.mode(OWNER, PersonalLists.HISTORY));
        assertFalse(PersonalListOptions.indexed(OWNER, PersonalLists.HISTORY));
        assertTrue(PersonalListOptions.historyShown(OWNER));
        assertFalse("already on", PersonalListOptions.tabNeedsList(OWNER, PersonalLists.HISTORY));
        assertEquals("only History", PersonalListOptions.Mode.OFF, PersonalListOptions.mode(OWNER, PersonalLists.HIDDEN));
        assertTrue(PersonalListOptions.tabNeedsList(OWNER, PersonalLists.HIDDEN));

        stored.put(OWNER + ".list_order.hidden", PersonalLists.HISTORY);
        assertFalse("switched off in the editor", PersonalListOptions.historyShown(OWNER));
        assertFalse("switching it back on needs no question",
                PersonalListOptions.tabNeedsList(OWNER, PersonalLists.HISTORY));
    }

    @Test public void historyTurnedOffStaysOffUnlessRedditSuppliesIt() {
        stored.put(OWNER + ".list_order.enabled", true);
        stored.put(OWNER + ".history_index.mode", "off");
        assertFalse(PersonalListOptions.historyShown(OWNER));
        assertTrue("turning on the tab asks first", PersonalListOptions.tabNeedsList(OWNER, PersonalLists.HISTORY));

        PersonalListOptions.setNativeHistory(OWNER, true);
        assertTrue(PersonalListOptions.historyShown(OWNER));
        assertFalse(PersonalListOptions.tabNeedsList(OWNER, PersonalLists.HISTORY));

        stored.put(OWNER + ".history_index.mode", "index");
        assertTrue("a copy that was asked for stays", PersonalListOptions.indexed(OWNER, PersonalLists.HISTORY));
    }
}
