package com.nth.patches.duolingo.premium

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint matching com.duolingo.data.user.SubscriberLevel#hasSubscription
 */
object DuolingoSubscriberLevelFingerprint : Fingerprint(
    definingClass = "Lcom/duolingo/data/user/SubscriberLevel;",
    name = "hasSubscription",
    returnType = "Z",
    parameters = emptyList()
)
