/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-13.
 */

package com.lavin33.rvx.runtime;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import app.morphe.extension.shared.runtime.MusicTargetProtocol;

public final class MusicTargetService extends Service {
    private final MusicTargetProtocol.Endpoint endpoint = new MusicTargetProtocol.Endpoint(this);

    @Override
    public IBinder onBind(Intent intent) {
        return endpoint;
    }
}
