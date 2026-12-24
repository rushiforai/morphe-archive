// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public final class AppTokenNoteTest {
    private static final String CLIENT = "client";

    private final Map<String, String> stored = new HashMap<>();
    private int writes;

    /** Preferences over {@link #stored} that are their own editor. */
    private final SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            AppTokenNoteTest.class.getClassLoader(),
            new Class<?>[] {SharedPreferences.class, SharedPreferences.Editor.class},
            (self, method, args) -> {
                switch (method.getName()) {
                    case "getString":
                        return stored.containsKey(args[0]) ? stored.get(args[0]) : args[1];
                    case "edit":
                        return self;
                    case "putString":
                        stored.put((String) args[0], (String) args[1]);
                        return self;
                    case "apply":
                        writes++;
                        return null;
                    default:
                        throw new UnsupportedOperationException(method.getName());
                }
            });

    private final Context rif = new ContextWrapper(null) {
        @Override
        public SharedPreferences getSharedPreferences(String name, int mode) {
            assertEquals("app.edbfi.extension.rifisfun", name);
            return preferences;
        }
    };

    @Test
    public void dropsATokenIssuedElsewhere() {
        // A token from before the patch.
        assertEquals(0L, AppTokenNote.expiry(rif, CLIENT, "token", 1234L));
        AppTokenNote.issued(rif, CLIENT, "token");
        assertEquals(1234L, AppTokenNote.expiry(rif, CLIENT, "token", 1234L));
        // Another client's token, or one this client didn't hand out: get a new one.
        assertEquals(0L, AppTokenNote.expiry(rif, "otherClient", "token", 1234L));
        assertEquals(0L, AppTokenNote.expiry(rif, CLIENT, "other-token", 1234L));
        assertEquals(1234L, AppTokenNote.expiry(rif, CLIENT, "token", 1234L));
    }

    @Test
    public void readsTheNoteOfAnInstalledApp() {
        // The client ID and the token's SHA-256, so only rif stores the token.
        stored.put("app_token_client", CLIENT + ":3c469e9d6c5875d37a43f353d4f88e61fcf812c66eee3457465a40b0da4153e0");
        assertEquals(1234L, AppTokenNote.expiry(rif, CLIENT, "token", 1234L));
        AppTokenNote.issued(rif, CLIENT, "token");
        assertEquals(0, writes);
        AppTokenNote.issued(rif, CLIENT, "new-token");
        assertEquals(1, writes);
        assertEquals(Collections.singletonMap("app_token_client", CLIENT + ":348e9df2a42bd6e3c6356ca9c95c5f1fe9a6b3e5cd25f4ae58df0f09049c3209"), stored);
    }

    @Test
    public void hashesATokenOnce() {
        String note = AppTokenNote.note(CLIENT, "token");
        assertSame(note, AppTokenNote.note(new String(CLIENT), new String("token")));
        assertEquals(CLIENT + ":6c67163bbed989f232b31acc4f04df54b31285bfc01bd022c735b71e041a4754", AppTokenNote.note(CLIENT, "other-token"));
        assertEquals("otherClient:6c67163bbed989f232b31acc4f04df54b31285bfc01bd022c735b71e041a4754", AppTokenNote.note("otherClient", "other-token"));
    }

    @Test
    public void keepsTheTokenWithoutPreferencesOrAToken() {
        assertEquals(1234L, AppTokenNote.expiry(null, CLIENT, "token", 1234L));
        assertEquals(1234L, AppTokenNote.expiry(rif, CLIENT, "", 1234L));
        assertEquals(1234L, AppTokenNote.expiry(rif, CLIENT, null, 1234L));
        AppTokenNote.issued(null, CLIENT, "token");
        AppTokenNote.issued(rif, CLIENT, "");
        AppTokenNote.issued(rif, CLIENT, null);
        assertEquals(0, writes);
        // Preferences that don't open must not fail rif's request.
        Context locked = new ContextWrapper(null) {
            @Override
            public SharedPreferences getSharedPreferences(String name, int mode) {
                throw new IllegalStateException("locked");
            }
        };
        assertEquals(1234L, AppTokenNote.expiry(locked, CLIENT, "token", 1234L));
        AppTokenNote.issued(locked, CLIENT, "token");
    }
}
