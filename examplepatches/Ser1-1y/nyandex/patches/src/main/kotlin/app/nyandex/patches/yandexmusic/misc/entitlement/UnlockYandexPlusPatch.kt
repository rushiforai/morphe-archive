/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.entitlement

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.nyandex.patches.yandexmusic.shared.Constants.COMPATIBILITY_YANDEX_MUSIC
import app.nyandex.patches.yandexmusic.util.booleanFieldPrintedAfter
import app.nyandex.patches.yandexmusic.util.findMusicSessionClass
import app.nyandex.patches.yandexmusic.util.forceBooleanField
import app.nyandex.patches.yandexmusic.util.hasStringConstant
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicUnlockPlus")

private const val PASSPORT_PACKAGE = "Lcom/yandex/passport/"

/** Printed name of a flag in `toString()` and the value it is forced to. */
private enum class Flag(val label: String, val value: Boolean) {
    HAS_PLUS(", hasPlus=", true),
    HAS_MUSIC_SUBSCRIPTION(", hasMusicSubscription=", true),
    IS_CHILD(", isChild=", false),
}

/**
 * Passport DTOs that carry the same flags independently of the music session, by the literal
 * their `toString()` starts with. Their class names differ between builds, this literal does not.
 */
private val PASSPORT_FLAGS = mapOf(
    "Member(uid=" to listOf(Flag.HAS_PLUS),
    "ChildRow(uid=" to listOf(Flag.IS_CHILD, Flag.HAS_PLUS),
    "UserInfo(body=" to listOf(Flag.HAS_PLUS, Flag.HAS_MUSIC_SUBSCRIPTION, Flag.IS_CHILD),
    "UserInfoData(body=" to listOf(Flag.HAS_PLUS, Flag.HAS_MUSIC_SUBSCRIPTION, Flag.IS_CHILD),
    "PassportAccountImpl(uid=" to listOf(Flag.HAS_PLUS),
    "MemberAccount(uid=" to listOf(Flag.HAS_PLUS),
    "DefaultAccount(modernAccount=" to listOf(Flag.HAS_PLUS),
    "MasterMember(uid=" to listOf(Flag.HAS_PLUS),
)

private data class BooleanOverride(
    val classType: String,
    val fieldName: String,
    val value: Boolean,
)

/**
 * Client-side entitlement flags. Yandex Music receives these values from the server and
 * then trusts them for UI and playback gates, so the constructors of the DTOs are the
 * narrowest place to make the rest of the app see an active subscription.
 */
private fun entitlementOverrides(): List<BooleanOverride> {
    // ru.yandex.music user session DTO, resolved by shape.
    val sessionClass = findMusicSessionClass()
    val session = listOf(
        BooleanOverride(sessionClass, "d", true), // serviceAvailable
        BooleanOverride(sessionClass, "f", false), // isKid
        BooleanOverride(sessionClass, "g", true), // hasPlus
        BooleanOverride(sessionClass, "h", true), // hasMusicSubscription
    )

    val passport = PASSPORT_FLAGS.flatMap { (prefix, flags) ->
        val classDef = classDefByStrings(prefix)
            .singleOrNull { candidate ->
                candidate.type.startsWith(PASSPORT_PACKAGE) &&
                    flags.all { candidate.hasStringConstant(it.label) }
            }
            ?: throw PatchException("Expected exactly one Passport class that prints '$prefix' and $flags")
        flags.map { BooleanOverride(classDef.type, classDef.booleanFieldPrintedAfter(it.label), it.value) }
    }

    return session + passport
}

val unlockYandexPlusPatch = patch(
    name = "Разблокировать Яндекс Плюс",
    description = "Разблокирует клиентский код, включающий подписку Plus. Может привести к бану прослушивания путём замены треков рекламой.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_MUSIC)
	category("Главные")

    execute {
        val overrides = entitlementOverrides()
        overrides.forEach { forceBooleanField(it.classType, it.fieldName, it.value) }

        logger.info("Forced ${overrides.size} entitlement flags")
    }
}
