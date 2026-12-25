// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later
/*
 * Copyright (C) 2026 HaiGH-Space
 */
package com.nth.patches.shared.misc.pairip.vmintegrity

import app.morphe.patcher.Fingerprint

internal const val LICENSE_CLIENT_CLASS = "Lcom/pairip/licensecheck/LicenseClient;"
internal const val CORE_COMPONENT_FACTORY_CLASS = "Landroidx/core/app/CoreComponentFactory;"
internal const val KEYSTORE_MANAGER_CLASS = "Lcom/pairip/vmencryption/KeyStoreManager;"

internal object CoreComponentFactoryFingerprint : Fingerprint(
    definingClass = CORE_COMPONENT_FACTORY_CLASS,
    name = "<clinit>",
)

internal object PairipCoreLoadFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "<clinit>",
)

internal object PairipKeyStoreEncryptionFingerprint : Fingerprint(
    definingClass = KEYSTORE_MANAGER_CLASS,
    name = "isEncryptionKeyPresent",
    returnType = "Z",
)
