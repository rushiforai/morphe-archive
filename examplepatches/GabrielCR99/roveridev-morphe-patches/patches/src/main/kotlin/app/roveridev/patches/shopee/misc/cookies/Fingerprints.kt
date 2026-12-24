/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.misc.cookies

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * The LGPD cookie handler's loader, run at launch: reads the cookie flags from
 * CookieManagerDataStore and configures Shopee's cookie manager.
 */
internal object CookiePrefsLoaderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("CookiePrefsHandler; Read values from CookieManagerDataStore; cookiePrefsValue: "),
)

internal object RejectAllCookiesInteractorFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("RejectAllCookiesInteractor"),
)

/**
 * The interactor's work method:
 *
 *   version = CookieManagerDataStore.prefs().getInt("KEY_RN_CONFIG_VALUE", 0)
 *   result = CookiesManager.INSTANCE.manager().rejectAll(version)   // POST api/v4/account/cookie_reject_all
 */
internal object RejectAllCookiesRequestFingerprint : Fingerprint(
    classFingerprint = RejectAllCookiesInteractorFingerprint,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        // CookieManagerDataStore.INSTANCE
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        // .prefs()
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), location = MatchAfterImmediately()),
        string("KEY_RN_CONFIG_VALUE"),
        methodCall(name = "getInt", parameters = listOf("Ljava/lang/String;", "I"), returnType = "I"),
        // CookiesManager.INSTANCE
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(2)),
        // .manager()
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), location = MatchAfterImmediately()),
        // .rejectAll(version)
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("I"), location = MatchAfterWithin(2)),
    ),
)
