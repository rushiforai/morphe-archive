// SPDX-License-Identifier: AGPL-3.0-or-later

package com.google.mlkit.common;

/** Sync 23033's R8 name: {@code a()} is {@code getErrorCode()}. */
public class MlKitException extends Exception {
    public int a() { throw new UnsupportedOperationException(); }
}
