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

/** `add x0, x22, #0x20`: loads Dart's `true`. */
private const val LOAD_TRUE = 0x910082C0.toInt()

/** `add x0, x22, #0x30`: loads Dart's `false`. */
private const val LOAD_FALSE = 0x9100C2C0.toInt()

/** `hasImported = (json['hasImported'] as bool?) ?? false` in `_$UserPrivateFromJson` and `_$UserPublicFromJson`. */
private val HAS_IMPORTED_FROM_JSON = listOf(
    free("91404f62", 0xFFC003FF), // r2 = "hasImported"
    free("f9474042", 0xFFC003FF),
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
    free("f9409863", 0xFFC003FF), // the pool slot of the bool type, per call site
    free("97fa6957", 0xFC000000), // the type check stub
    exact("f85e83a0"),
    exact("6b16001f"), // cmp w0, w22 (null)
    exact("54000041"), // b.ne +8
    exact("9100c2c0"), // r0 = false
    exact("f85f83a4"),
    exact("f85f03a3"),
    exact("b8023060"), // r3.hasImported = r0
)

/**
 * `'hasImported': user.hasImported` in `_$UserPrivateToJson` and `_$UserPublicToJson`. Every settings change sends the
 * profile to the server (`PUT v1/me`), so [reportServiceImport] replaces the forced value there.
 */
private val HAS_IMPORTED_TO_JSON = listOf(
    free("91404f70", 0xFFC003FF), // r16 = "hasImported"
    free("f9474210", 0xFFC003FF),
    exact("b8047050"),
    exact("b8423060"), // r0 = user.hasImported
    exact("8b1c8000"), // decompress r0
    exact("f9404b50"),
    exact("6b10001f"),
    free("54001d60", 0xFF00001F), // late field not set
    exact("b804b040"), // json value = r0
)

/**
 * `hasRequiredInfo`: `if (user.spotifyAuth.imported) imported = true`. The Stats screen and others ask this function, which
 * reads the flag of the connected service instead of `hasImported`.
 */
private val SERVICE_IMPORTED_CHECK = listOf(
    exact("b842b061"), // r1 = spotifyAuth.imported
    exact("8b1c8021"),
    exact("f9404b50"),
    exact("6b10003f"),
    free("540011e0", 0xFF00001F), // late field not set
    exact("37200041"), // tbnz w1, #4: not imported
    exact("910082c2"), // imported = true
    exact("f85d83a1"),
)

private const val EXPECTED_SITES = 2

/**
 * Rewrites the `hasImported` value at [site], a match of [HAS_IMPORTED_TO_JSON], to
 * `user.spotifyAuth == null ? false : user.spotifyAuth.imported`, which holds what the server said. The null case goes to
 * the "late field not set" error path, which nothing else reaches.
 */
private fun DartAot.reportServiceImport(site: Int) {
    val unsetBranch = read(site + 7 * 4)
    val unsetPath = site + 7 * 4 + (unsetBranch shr 5 and 0x7FFFF) * 4
    val store = site + 8 * 4

    write(site + 3 * 4, 0xB844F060.toInt()) // ldur w0, [x3, #0x4f]: r0 = user.spotifyAuth
    write(site + 4 * 4, 0x8B1C8000.toInt()) // decompress r0
    write(site + 5 * 4, 0x6B16001F) // cmp w0, w22 (null)
    write(site + 6 * 4, unsetBranch + (1 shl 5)) // b.eq to the same target, from one instruction earlier
    write(site + 7 * 4, 0xB842B000.toInt()) // ldur w0, [x0, #0x2b]: r0 = r0.imported
    write(unsetPath, LOAD_FALSE)
    write(unsetPath + 4, 0x14000000 or ((store - unsetPath - 4) / 4 and 0x3FFFFFF)) // b store
}

/**
 * The `week` branch of `getDateRangeStatsfmRange` in `utils.dart`, which turns a range into dates:
 * `if (range == week) return DateTimeRange(DateTime.now().subtract(7 days), DateTime.now())`. For 4 weeks and 6 months the
 * function returns null, so the request only names the range and the server answers a free account with Spotify's list,
 * which has no play counts.
 */
private val WEEK_TO_DATES = listOf(
    exact("9100c2c0"),
    free("9140ab70", 0xFFC003FF), // r16 = SFMRange.week
    free("f941b610", 0xFFC003FF),
    exact("6b10003f"), // cmp w1, w16
    exact("540004c1"), // b.ne to the year branch
    free("97fc67be", 0xFC000000), // DateTime()
    exact("aa0003e1"),
    exact("9100c2c0"),
    exact("f81f83a1"),
    exact("b8007020"),
    free("97ff39c8", 0xFC000000), // DateTime._getCurrentMicros()
    exact("93417c01"),
    exact("36000040"),
    exact("f8407001"),
    exact("f85f83a0"),
    exact("f800b001"),
    exact("aa0003e1"),
    free("91403f62", 0xFFC003FF), // r2 = 7 days
    free("f9454c42", 0xFFC003FF),
    free("97ffc0c6", 0xFC000000), // subtract()
    exact("f81f83a0"),
    free("97fc67ae", 0xFC000000), // DateTime()
    exact("aa0003e1"),
    exact("9100c2c0"),
    exact("f81f03a1"),
    exact("b8007020"),
    free("97ff39b8", 0xFC000000), // DateTime._getCurrentMicros()
    exact("93417c01"),
    exact("36000040"),
    exact("f8407001"),
    exact("f85f03a0"),
    exact("f800b001"),
    free("97ffd180", 0xFC000000), // DateTimeRange()
)

/** `bl` to `DateTime()` in [WEEK_TO_DATES]. */
private const val ALLOCATE_DATE = 5

/** The second `_getCurrentMicros` call in [WEEK_TO_DATES], whose place the second `DateTime()` call takes. */
private const val SECOND_ALLOCATE_DATE = 26

/**
 * Replaces [WEEK_TO_DATES] up to the `DateTimeRange()` call, so week, 4 weeks and 6 months return the last 7, 28 and 182
 * days. A 0 keeps the original instruction. The garbage collector finds the live stack slots by the return address of a
 * call, so every call sits where the original code has one with the same live slots, and only even numbers, which it
 * reads as small integers, are kept on the stack across the second one.
 */
private val RANGE_TO_DATES = intArrayOf(
    0xF8407030.toInt(), // ldur x16, [x1, #7]: range.index
    0xD2800591.toInt(), // mov x17, #0b101100: the bits of week (2), weeks4 (3) and months6 (5)
    0x9AD02631.toInt(), // lsr x17, x17, x16
    0x360004F1, // tbz w17, #0 to the year branch
    0xF81D83B0.toInt(), // stur x16, [fp, #-0x28]
    0, // now = DateTime()
    0x9100C2C1.toInt(), // r1 = false
    0xB8007001.toInt(), // now.isUtc = r1
    0xF81F83A0.toInt(), // stur x0, [fp, #-8]
    0xF81F03A0.toInt(), // stur x0, [fp, #-0x10]: the end of the range
    0, // _getCurrentMicros()
    0xF8407001.toInt(), // r1 = the unboxed microseconds
    0xF85F83A0.toInt(),
    0xF800B001.toInt(), // now.microseconds = r1
    0xF85D83A2.toInt(), // ldur x2, [fp, #-0x28]
    0xD37DF042.toInt(), // lsl x2, x2, #3
    0xD2A380E3.toInt(), // x3 = the days of each range, one byte per index: 7, 28 and 182
    0xF2D6C003.toInt(),
    0x9AC22463.toInt(), // lsr x3, x3, x2
    0x92401C63.toInt(), // and x3, x3, #0xff
    0xD28C0002.toInt(), // x2 = 86,400,000,000, the microseconds of a day
    0xF2A3BAE2.toInt(),
    0xF2C00282.toInt(),
    0x9B028461.toInt(), // msub x1, x3, x2, x1
    0x927FF821.toInt(), // and x1, x1, #~1
    0xF81D83A1.toInt(), // stur x1, [fp, #-0x28]
    0, // start = DateTime(), see SECOND_ALLOCATE_DATE
    0x9100C2C1.toInt(), // r1 = false
    0xB8007001.toInt(), // start.isUtc = r1
    0xF85D83A1.toInt(),
    0xF800B001.toInt(), // start.microseconds = r1
    0xF81F83A0.toInt(), // stur x0, [fp, #-8]: the start of the range
)

/** `QueryOptions.toJson`: `if (dates is DateTimeRange) { before = ...`. */
private val DATES_CHECK = listOf(
    exact("f85f83a4"), // r4 = this
    exact("b8417085"), // r5 = this.dates
    exact("8b1c80a5"),
    exact("f81e83a5"),
    exact("f85ff0a0"),
    exact("d34c7c00"),
    free("f118501f", 0xFFC003FF), // the class id of DateTimeRange
    exact("54000701"), // b.ne to RANGE_NAME
    exact("6b1600bf"),
)

/** `QueryOptions.toJson`: `after = ... } if (range is Range) ...`, which adds the name of the range. */
private val RANGE_NAME = listOf(
    free("91405b62", 0xFFC003FF), // r2 = "after"
    free("f9402842", 0xFFC003FF),
    free("91132c1e", 0xBFC003FF), // the selector of []=, added or subtracted
    exact("f87e7abe"),
    exact("d63f03c0"), // json["after"] = ...
    exact("f85f83a1"), // r1 = this
    exact("b841b022"), // r2 = this.range
    exact("8b1c8042"),
    exact("f81e83a2"),
)

/** Makes the 4 weeks and 6 months lists ask for dates instead of a named range, see [WEEK_TO_DATES]. */
private fun DartAot.requestTopListsByDate() {
    val week = single(WEEK_TO_DATES, "week range")
    val allocateDate = read(week + ALLOCATE_DATE * 4)
    RANGE_TO_DATES.forEachIndexed { index, instruction ->
        if (instruction != 0) write(week + index * 4, instruction)
    }
    // The same target from further down.
    val offset = (allocateDate and 0x3FFFFFF) - (SECOND_ALLOCATE_DATE - ALLOCATE_DATE)
    write(week + SECOND_ALLOCATE_DATE * 4, 0x94000000.toInt() or (offset and 0x3FFFFFF))

    // A request with dates leaves the name of the range out.
    val dates = single(DATES_CHECK, "date range check") + 7 * 4
    val name = single(RANGE_NAME, "range name") + 5 * 4
    if (name - dates != 0xE0) throw PatchException("The range name in libapp.so is not after the date range")
    write(dates, 0x54000721) // b.ne, one instruction further
    write(name, 0x1400004E) // b to orderBy
    write(name + 4, 0xB841B082.toInt()) // r2 = this.range, from r4
}

@Suppress("unused")
val spotistatsUnlockStatsWithoutImportPatch = patch(
    name = "Unlock stats without import",
    description = "Opens the stats, stream and minute sorting, custom date ranges and the plays and minutes in the 4 " +
        "weeks and 6 months lists without an imported streaming history. They only count the streams stats.fm has " +
        "synced, so those lists start short on a new account. Needs \"Unlock top albums\". Warning: stats.fm's server " +
        "can see an account without an import asking for these stats.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTISTATS)
    category("Premium")

    execute {
        DartAot.edit { library ->
            val stores = library.find(HAS_IMPORTED_FROM_JSON)
            val reports = library.find(HAS_IMPORTED_TO_JSON)
            if (stores.size != EXPECTED_SITES || reports.size != EXPECTED_SITES) {
                throw PatchException(
                    "Expected $EXPECTED_SITES hasImported reads and writes in libapp.so, " +
                        "found ${stores.size} and ${reports.size}",
                )
            }
            stores.forEach {
                library.write(it + 22 * 4, NOP)
                library.write(it + 23 * 4, LOAD_TRUE)
            }
            reports.forEach { library.reportServiceImport(it) }

            val check = library.find(SERVICE_IMPORTED_CHECK)
            if (check.size != 1) throw PatchException("Expected 1 imported check in libapp.so, found ${check.size}")
            library.write(check.single() + 5 * 4, NOP)

            library.requestTopListsByDate()
        }
    }
}
