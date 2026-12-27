package com.nth.patches.wikiloc.premium

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint matching LoggedUserDbExtsKt.a(LoggedUserDb) which determines if the logged user is premium.
 */
object WikilocLoggedUserIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/wikiloc/wikilocandroid/utils/extensions/realm/LoggedUserDbExtsKt;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Lcom/wikiloc/realm/entity/LoggedUserDb;")
)

/**
 * Fingerprint matching UserDb.getPremium().
 */
object WikilocUserDbGetPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/wikiloc/realm/entity/UserDb;",
    name = "getPremium",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching OwnUserRepositoryImpl.o().
 */
object WikilocOwnUserRepositoryIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/wikiloc/wikilocandroid/data/repository/OwnUserRepositoryImpl;",
    name = "o",
    returnType = "Z",
    parameters = emptyList()
)
