// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.browser

import app.morphe.patcher.Fingerprint

/** The browser's toolbar and menu: "Open in Browser", "Share" and the others. */
internal object BrowserActivityOnOptionsItemSelectedFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/BrowserActivity;",
    name = "onOptionsItemSelected",
    returnType = "Z",
    parameters = listOf("Landroid/view/MenuItem;"),
)
