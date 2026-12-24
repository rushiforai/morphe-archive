/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.spotistats

import app.fakh.patches.spotistats.shared.Constants.COMPATIBILITY_SPOTISTATS
import app.fakh.patches.spotistats.shared.DartAot
import app.fakh.patches.spotistats.shared.exact
import app.fakh.patches.spotistats.shared.free
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private const val NOP = 0xD503201F.toInt()

/** `add x0, x22, #0x20`: loads `true` (x22 holds Dart's null, and `true` sits 0x20 after it). */
private const val LOAD_TRUE = 0x910082C0.toInt()

/**
 * The stats.fm UI and its Plus check are Dart, compiled to `libapp.so`. The server sends `isPlus` in the user
 * JSON, and `_$UserPrivateFromJson` and `_$UserPublicFromJson` store it in the user model:
 *
 * ```
 * isPlus = (json['isPlus'] as bool?) ?? false      // cmp w0, w22 ; b.ne ; add x0, x22, #0x30 ; ... ; stur w0, [x3, #0x1b]
 * ```
 *
 * `MeState.fromUser` copies that field, and `EntitlementRepository.isPlus` and `showAds` read it, so the Plus screens
 * and the ad slots all follow it. The pattern runs from the pool load of the "isPlus" key to the field store, so
 * `_$AppleMusicAuthFromJson`, which ends the same way for another field, does not match. The field offset in the store
 * tells it from the other flags, since the pool slots are free.
 */
private val IS_PLUS_FROM_JSON = listOf(
    free("91404f62", 0xFFC003FF), // r2 = "isPlus"
    free("f946cc42", 0xFFC003FF),
    free("d104ec1e", 0xBFC003FF), // the selector of [], added or subtracted
    exact("f87e7abe"),
    exact("d63f03c0"), // json[key]
    exact("aa0003e3"),
    exact("aa1603e2"),
    exact("aa1603e1"),
    exact("f81e83a3"),
    exact("d2800784"),
    exact("36000060"),
    exact("f85ff004"),
    exact("d34c7c84"),
    exact("f100fc9f"),
    exact("540000c0"),
    exact("91402b68"),
    free("f9405108", 0xFFC003FF),
    free("91405363", 0xFFC003FF),
    free("f9408463", 0xFFC003FF), // the pool slot of the bool type, per call site
    free("97fa6993", 0xFC000000), // the type check stub
    exact("f85e83a0"),
    exact("6b16001f"), // cmp w0, w22 (null)
    exact("54000041"), // b.ne +8
    exact("9100c2c0"), // r0 = false
    exact("f85f83a4"),
    exact("f85f03a3"),
    exact("b801b060"), // StoreField: r3->field_1b = r0
)

/**
 * `'isPlus': user.isPlus` in `_$UserPrivateToJson` and `_$UserPublicToJson`. Every settings change sends the profile to
 * the server (`PUT v1/me`), so [REPORT_REAL_PLUS] replaces the forced value there.
 */
private val IS_PLUS_TO_JSON = listOf(
    free("91404f70", 0xFFC003FF), // r16 = "isPlus"
    free("f946ce10", 0xFFC003FF),
    exact("b8037050"),
    exact("b841b060"), // r0 = user.isPlus
    exact("8b1c8000"), // decompress r0
    exact("f9404b50"),
    exact("6b10001f"),
    free("54001ee0", 0xFF00001F), // late field not set
    exact("b803b040"), // json value = r0
)

private const val LOAD_FIELD = 3

/** `user.plusSinceAt != null`, the start date of Plus as the server sent it. Replaces the load of the field and its check. */
private val REPORT_REAL_PLUS = intArrayOf(
    0xB842F060.toInt(), // ldur w0, [x3, #0x2f]: r0 = user.plusSinceAt
    0x6B16001F, // cmp w0, w22 (null)
    0x910082D0.toInt(), // r16 = true
    0x9100C2D1.toInt(), // r17 = false
    0x9A911200.toInt(), // csel x0, x16, x17, ne
)

private const val BRANCH_IF_NOT_NULL = 22
private const val LOAD_DEFAULT = 23
private const val EXPECTED_SITES = 2

@Suppress("unused")
val spotistatsUnlockTopAlbumsPatch = patch(
    name = "Unlock top albums",
    description = "Unlocks the top albums list. Until you import your streaming history, albums only " +
        "count the streams stats.fm has synced, and Spotify's top tracks stay at 50. Warning: stats.fm's " +
        "server can see a free account asking for top albums.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTISTATS)
    category("Premium")

    execute {
        DartAot.edit { library ->
            val sites = library.find(IS_PLUS_FROM_JSON)
            if (sites.size != EXPECTED_SITES) {
                throw PatchException("Expected $EXPECTED_SITES isPlus stores in libapp.so, found ${sites.size}")
            }
            sites.forEach {
                library.write(it + BRANCH_IF_NOT_NULL * 4, NOP)
                library.write(it + LOAD_DEFAULT * 4, LOAD_TRUE)
            }

            val reports = library.find(IS_PLUS_TO_JSON)
            if (reports.size != EXPECTED_SITES) {
                throw PatchException("Expected $EXPECTED_SITES isPlus reports in libapp.so, found ${reports.size}")
            }
            reports.forEach { site ->
                REPORT_REAL_PLUS.forEachIndexed { index, instruction ->
                    library.write(site + (LOAD_FIELD + index) * 4, instruction)
                }
            }
        }
    }
}
