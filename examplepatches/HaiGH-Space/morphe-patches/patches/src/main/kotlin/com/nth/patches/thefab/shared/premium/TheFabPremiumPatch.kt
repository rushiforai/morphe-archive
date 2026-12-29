/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.thefab.shared.premium

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch

internal val theFabBasePremiumPatch = patch {
    dependsOn(bypassPairipIntegrityPatch)

    execute {
        // 1. Dynamically resolve UserStorage.isPremium() (called by SubscriptionNamespace.isIsPremium())
        //    and force it to return true — covers 86+ call sites across the app, including Journeys.
        val userStorageIsPremiumRef = SubscriptionNamespaceIsPremiumFingerprint.originalMethod
            .implementation
            ?.instructions
            ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            ?.firstOrNull { it.returnType == "Z" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("Failed to resolve UserStorage.isPremium() from SubscriptionNamespace.isIsPremium()")

        val userStorageIsPremiumMethod = mutableClassDefBy(userStorageIsPremiumRef.definingClass)
            .methods
            .firstOrNull {
                it.name == userStorageIsPremiumRef.name &&
                    it.returnType == userStorageIsPremiumRef.returnType &&
                    it.parameterTypes == userStorageIsPremiumRef.parameterTypes
            }
            ?: throw PatchException("Failed to find mutable method for $userStorageIsPremiumRef")

        userStorageIsPremiumMethod.returnEarly(true)

        // 2. Force SubscriptionNamespace.isIsLifetime() to return true
        //    (also makes isHasActiveInAppSubscription() evaluate to true when !isWebSubscription()).
        SubscriptionNamespaceIsLifetimeFingerprint.method.returnEarly(true)
    }
}

/**
 * Factory function for co.thefab / co.thefabulous apps sharing the same
 * SubscriptionNamespace premium entitlement mechanism.
 */
fun theFabPremiumPatch(
    compatibility: Compatibility,
    name: String = "Unlock Premium",
    description: String = "Unlocks premium status and lifetime entitlement across the app and rule engine, and bypasses PairIP integrity and virtualization.",
    default: Boolean = true
): Patch = patch(
    name = name,
    description = description,
    default = default
) {
    compatibleWith(compatibility)
    dependsOn(theFabBasePremiumPatch)
}
