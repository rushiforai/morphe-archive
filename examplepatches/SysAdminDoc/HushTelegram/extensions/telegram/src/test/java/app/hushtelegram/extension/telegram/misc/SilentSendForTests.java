/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.SharedPreferences;

import java.lang.reflect.Proxy;

/** Asks {@link SilentSend} about a message to a person, with no flag saved and no Telegram around it. */
public final class SilentSendForTests {
    private SilentSendForTests() {}

    /** Whether a message sent now would go out without a sound. */
    public static boolean quiets() {
        SharedPreferences empty = (SharedPreferences) Proxy.newProxyInstance(SilentSendForTests.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.class}, (proxy, method, arguments) -> {
                    if (method.getName().equals("getBoolean")) return arguments[1];
                    if (method.getName().equals("contains")) return false;
                    throw new UnsupportedOperationException(method.getName());
                });
        return SilentSend.send(empty, "silent_5", 0);
    }
}
