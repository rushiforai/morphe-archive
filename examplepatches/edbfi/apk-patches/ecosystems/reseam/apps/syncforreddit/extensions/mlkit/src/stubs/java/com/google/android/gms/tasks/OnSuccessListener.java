// SPDX-License-Identifier: AGPL-3.0-or-later

package com.google.android.gms.tasks;

/** R8 left its method's name in Sync 23033. */
public interface OnSuccessListener<TResult> {
    void onSuccess(TResult result);
}
