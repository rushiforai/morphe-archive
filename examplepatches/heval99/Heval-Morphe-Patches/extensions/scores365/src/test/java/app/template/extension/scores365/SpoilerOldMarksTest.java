package app.template.extension.scores365;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.After;
import org.junit.Test;

import app.template.extension.hevalcontrols.TestSettings;

/** The marks saved before they became Patch settings lists: moved once, never lost, never missing in between. */
public class SpoilerOldMarksTest {
    private static final Set<String> MATCHES = new HashSet<>(Arrays.asList("1", "2"));

    /** The old file: what SpoilerFree reads and removes. */
    private final Map<String, Object> file = new HashMap<>();
    private int saves;

    private final SharedPreferences prefs = (SharedPreferences) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{SharedPreferences.class},
            new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] arguments) {
                    if (method.getName().equals("getStringSet")) return file.get(arguments[0]);
                    if (method.getName().equals("edit")) return editor;
                    throw new UnsupportedOperationException(method.getName());
                }
            });

    private final SharedPreferences.Editor editor = (SharedPreferences.Editor) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{SharedPreferences.Editor.class}, new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] arguments) {
                    if (method.getName().equals("remove")) {
                        file.remove(arguments[0]);
                        return proxy;
                    }
                    if (method.getName().equals("apply")) return null;
                    throw new UnsupportedOperationException(method.getName());
                }
            });

    private void appStarts(final TestSettings.OnSave onSave) {
        TestSettings.start(new String[]{SpoilerFree.FEATURE_MASTER}, new String[]{SpoilerFree.MATCHES, SpoilerFree.COMPETITIONS}, new TestSettings.OnSave() {
            @Override
            public boolean save() {
                saves++;
                return onSave == null || onSave.save();
            }
        });
        SpoilerFree.useOldMarks(prefs);
    }

    @After
    public void restore() {
        SpoilerFree.useOldMarks(null);
        TestSettings.reset();
        SpoilerFailures.reset();
    }

    @Test
    public void oldMarksMoveOnce() {
        file.put("matches", MATCHES);
        file.put("competitions", Collections.singleton("7"));
        appStarts(null);
        assertEquals(MATCHES, SpoilerFree.markedMatches());
        assertTrue(SpoilerFree.isSpoilerComp(7));
        assertTrue("the old file is empty afterwards", file.isEmpty());
        assertEquals("one save for each list", 2, saves);
        SpoilerFree.markedMatches();
        assertEquals(2, saves);
    }

    @Test
    public void withoutOldMarksNothingIsSaved() {
        appStarts(null);
        assertTrue(SpoilerFree.markedMatches().isEmpty());
        assertFalse(SpoilerFree.anyMarks());
        assertEquals(0, saves);
    }

    @Test
    public void aFailedMoveIsTriedAgainAtTheNextStartOnly() {
        file.put("matches", MATCHES);
        file.put("competitions", Collections.singleton("7"));
        appStarts(new TestSettings.OnSave() {
            @Override
            public boolean save() {
                return false;
            }
        });
        for (int i = 0; i < 3; i++) assertTrue(SpoilerFree.markedMatches().isEmpty());
        assertEquals("not once per read", 2, saves);
        assertEquals("the marks are still in the old file", MATCHES, file.get("matches"));
        appStarts(null);
        assertEquals(MATCHES, SpoilerFree.markedMatches());
        assertNull(file.get("matches"));
    }

    @Test
    public void anotherThreadNeverSeesTheListHalfMoved() throws Exception {
        file.put("matches", MATCHES);
        final AtomicReference<Set<String>> seen = new AtomicReference<>();
        final AtomicReference<Set<String>> seenDuringTheMove = new AtomicReference<>();
        final Thread other = new Thread(new Runnable() {
            @Override
            public void run() {
                seen.set(SpoilerFree.markedMatches());
            }
        });
        appStarts(new TestSettings.OnSave() {
            @Override
            public boolean save() {
                other.start();
                try {
                    // It has to wait for the move, so it cannot be done yet.
                    other.join(300);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
                seenDuringTheMove.set(seen.get());
                return true;
            }
        });
        assertEquals(MATCHES, SpoilerFree.markedMatches());
        other.join(5_000);
        assertNull("an empty list was handed out", seenDuringTheMove.get());
        assertEquals(MATCHES, seen.get());
    }
}
