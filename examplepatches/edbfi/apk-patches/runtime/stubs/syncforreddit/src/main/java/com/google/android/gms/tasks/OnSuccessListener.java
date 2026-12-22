// SPDX-License-Identifier: AGPL-3.0-or-later
package com.google.android.gms.tasks;

/** Compile-only stand-in for the Play services task listener bundled in the app, whose method R8 left unrenamed. */
public interface OnSuccessListener<TResult> {
    void onSuccess(TResult result);
}
