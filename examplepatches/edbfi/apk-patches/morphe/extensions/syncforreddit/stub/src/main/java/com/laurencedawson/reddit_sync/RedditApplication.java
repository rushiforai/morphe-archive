// SPDX-License-Identifier: AGPL-3.0-or-later
package com.laurencedawson.reddit_sync;

import android.content.Context;

/**
 * Compile-only stand-in for the app's Application class. R8 named its getter of the application context {@code f()}
 * in Sync 23033; EnableUltraPatch checks it before it changes anything.
 */
public class RedditApplication {
    public static Context f() {
        throw new UnsupportedOperationException("stub");
    }
}
