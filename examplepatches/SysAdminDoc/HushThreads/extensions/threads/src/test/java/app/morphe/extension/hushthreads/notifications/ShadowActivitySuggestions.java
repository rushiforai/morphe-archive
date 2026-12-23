/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.notifications;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

/**
 * Stands in for the read the patch writes into {@link ActivitySuggestions}. Unpatched it answers
 * nothing, so no entry is ever a suggestion.
 *
 * <p>A test that uses it names this class in its Config's shadows and ActivitySuggestions' package
 * in its instrumentedPackages.
 */
@Implements(ActivitySuggestions.class)
public class ShadowActivitySuggestions {
    /** One entry of Activity, known by the name of its kind. */
    public static final class Entry {
        final String name;

        public Entry(String name) {
            this.name = name;
        }
    }

    /** An entry the read throws on. */
    public static final Object BROKEN = new Object();

    @Implementation
    protected static String entryName(Object entry) {
        if (entry == BROKEN) throw new IllegalStateException("no name to read");
        return entry instanceof Entry ? ((Entry) entry).name : null;
    }
}
