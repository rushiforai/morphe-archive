// SPDX-License-Identifier: AGPL-3.0-or-later
package com.google.mlkit.common;

/**
 * Compile-only stand-in for ML Kit's exception bundled in the app. R8 named its {@code getErrorCode()} {@code a()} in
 * Sync 23033; EnableUltraPatch checks it before it changes anything.
 */
public class MlKitException extends Exception {
    public int a() {
        throw new UnsupportedOperationException("stub");
    }
}
