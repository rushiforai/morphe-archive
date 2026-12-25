/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.kwgt.pro

import app.morphe.patcher.Fingerprint

internal object LicenseStateIsLicensedFingerprint : Fingerprint(
    definingClass = "Lorg/kustom/billing/LicenseState;",
    name = "isLicensed",
    returnType = "Z",
)

internal object LicenseStateIsValidFingerprint : Fingerprint(
    definingClass = "Lorg/kustom/billing/LicenseState;",
    name = "isValid",
    returnType = "Z",
)
