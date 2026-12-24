// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.layout.christmas

import app.morphe.patcher.Fingerprint

/** The app's Application.onCreate. */
internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/BaconReader;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)
