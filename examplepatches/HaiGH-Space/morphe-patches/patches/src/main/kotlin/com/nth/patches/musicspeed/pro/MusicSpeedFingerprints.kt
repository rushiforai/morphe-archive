/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.musicspeed.pro

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for Music Speed Changer (com.smp.musicspeed).
 */
internal object MusicSpeedAppPrefsIsProFingerprint : Fingerprint(
    definingClass = "Lcom/smp/musicspeed/utils/AppPrefs;",
    name = "P",
    returnType = "Z",
    parameters = emptyList()
)
