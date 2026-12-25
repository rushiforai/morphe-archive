/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.fabulous.premium

import app.morphe.patcher.Fingerprint

/**
 * Fingerprints matching Fabulous rule engine subscription namespace methods
 * used to unlock premium status and lifetime entitlement without hardcoding
 * obfuscated UserStorage class/method names.
 */
internal object SubscriptionNamespaceIsPremiumFingerprint : Fingerprint(
    definingClass = "Lco/thefabulous/shared/ruleengine/namespaces/SubscriptionNamespace;",
    name = "isIsPremium",
    returnType = "Z",
    parameters = emptyList()
)

internal object SubscriptionNamespaceIsLifetimeFingerprint : Fingerprint(
    definingClass = "Lco/thefabulous/shared/ruleengine/namespaces/SubscriptionNamespace;",
    name = "isIsLifetime",
    returnType = "Z",
    parameters = emptyList()
)
