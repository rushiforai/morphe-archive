/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

/** Reaches Hide pins from people you've blocked's package-level parts from other packages' tests. */
public final class BlockedPeopleForTests {
    private BlockedPeopleForTests() {}

    /** Nobody known, nothing forgotten, no Blocked accounts list being read. */
    public static void clear() {
        BlockedPeople.clearForTests();
    }
}
