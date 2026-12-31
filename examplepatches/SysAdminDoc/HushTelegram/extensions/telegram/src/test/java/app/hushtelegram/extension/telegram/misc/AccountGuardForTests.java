/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.ArrayList;
import java.util.List;

/** Watches which accounts {@link AccountGuard} reaches for, for tests outside its package. */
public final class AccountGuardForTests {
    private AccountGuardForTests() {}

    /** From now on each account AccountGuard reaches for goes on the list this returns, and none is touched. */
    public static List<Integer> record() {
        List<Integer> asked = new ArrayList<>();
        AccountGuard.connections = account -> {
            asked.add(account);
            return null;
        };
        return asked;
    }

    public static void reset() {
        AccountGuard.connections = Accounts::connections;
    }
}
