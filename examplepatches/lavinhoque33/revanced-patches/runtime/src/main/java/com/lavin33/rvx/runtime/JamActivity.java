/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package com.lavin33.rvx.runtime;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.os.ResultReceiver;

import app.morphe.extension.shared.runtime.JamProtocol;
import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** Layer pairs with the package launching its consent UI, not the package hosting the native queue. */
public final class JamActivity extends Activity {
    private static final int LAYER_REQUEST = 1;
    private ResultReceiver receiver;
    private String capability;
    private boolean pairing;

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!RuntimeProtocol.MUSIC.equals(getCallingPackage()) || !RuntimeProtocol.trusted(this, RuntimeProtocol.MUSIC)) {
            finish();
            return;
        }

        Intent request = getIntent();
        String action = request.getAction();
        pairing = JamProtocol.PAIR.equals(action);
        if (pairing) receiver = request.getParcelableExtra("result");
        if (!JamProtocol.trustedLayer(this)) {
            complete(RESULT_FIRST_USER);
            return;
        }

        // Construct a fresh explicit intent: never forward Music's result receiver or arbitrary extras.
        Intent layer = new Intent().setClassName(JamProtocol.LAYER, JamProtocol.LAYER + ".MainActivity");
        if (pairing || JamProtocol.SCAN.equals(action)) {
            capability = request.getStringExtra("cap");
            if (capability == null || capability.length() != 64
                    || (pairing ? receiver == null : !JamRelayService.matches(this, capability))) {
                complete(RESULT_CANCELED);
                return;
            }
            layer.setAction(action).putExtra("cap", capability);
        } else if (!JamProtocol.SETUP.equals(action)) {
            complete(RESULT_CANCELED);
            return;
        }

        if (state != null) return; // Android restores the outstanding result across rotation.
        try {
            startActivityForResult(layer, LAYER_REQUEST);
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            complete(RESULT_FIRST_USER);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != LAYER_REQUEST) return;
        if (resultCode != RESULT_OK || !JamProtocol.trustedLayer(this)) {
            complete(RESULT_CANCELED);
            return;
        }
        if (pairing) JamRelayService.paired(this, capability);
        complete(RESULT_OK);
    }

    private void complete(int result) {
        if (receiver != null) receiver.send(result, null);
        setResult(result);
        finish();
    }
}
