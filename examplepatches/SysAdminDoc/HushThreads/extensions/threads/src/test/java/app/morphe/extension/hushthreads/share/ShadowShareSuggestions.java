/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.share;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

/**
 * Stands in for the check the patch writes into {@link ShareSuggestions}. Unpatched it answers no,
 * so nobody on the sheet is ever a suggestion.
 *
 * <p>A test that uses it names this class in its Config's shadows and ShareSuggestions' package in
 * its instrumentedPackages.
 */
@Implements(ShareSuggestions.class)
public class ShadowShareSuggestions {
    /** One person on the share sheet. */
    public static final class Person { }

    /** An entry the check throws on. */
    public static final Object BROKEN = new Object();

    @Implementation
    protected static boolean isPerson(Object entry) {
        if (entry == BROKEN) throw new IllegalStateException("no entry to check");
        return entry instanceof Person;
    }
}
