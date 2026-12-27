/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.notebloc.pro

import app.morphe.patcher.Fingerprint

internal object NoteblocIsProVersionFingerprint : Fingerprint(
    definingClass = "Lcom/notebloc/app/PSSettings;",
    name = "isProVersion",
    returnType = "Z",
)
