package app.ayham.extension.music.addons;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** The switch is on only with a link, whatever blank lines the stored text holds. */
public class AddonSettingsOnTest {
    private final Map<String, Object> stored = new HashMap<>();
    private final Context context = new ContextWrapper(null) {
        @Override
        public SharedPreferences getSharedPreferences(String name, int mode) {
            // getString and getBoolean: the stored value, else the default given
            return (SharedPreferences) Proxy.newProxyInstance(AddonSettingsOnTest.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
                    (proxy, method, args) -> stored.getOrDefault((String) args[0], args[1]));
        }
    };
    private Field field;
    private Object before;

    @Before
    public void useOurSettings() throws Exception {
        field = AddonSettings.class.getDeclaredField("ctx");
        field.setAccessible(true);
        before = field.get(null);
        field.set(null, context);
    }

    @After
    public void putBack() throws Exception {
        field.set(null, before);
    }

    @Test
    public void onExactlyWhenTheListHasALink() {
        stored.put(AddonSettings.KEY_ON, true);
        assertFalse(AddonSettings.on());
        for (String s : new String[]{"", "\n", "  \n \r\n", "a", "\n a \n", "a\nb"}) {
            stored.put(AddonSettings.KEY_LINKS, s);
            assertEquals("[" + s + "]", !AddonSettings.links(context).isEmpty(), AddonSettings.on());
        }
    }

    @Test
    public void offWithTheSwitchOff() {
        stored.put(AddonSettings.KEY_LINKS, "a");
        assertFalse(AddonSettings.on());
    }
}
