/*
 * Copyright 2026 MarioZuccon.
 *
 * Bytecode layout follows
 * https://github.com/facebook/hermes/blob/main/include/hermes/BCGen/HBC/BytecodeFileFormat.h
 * and was checked offline against hermes-dec 0.1.7.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches.hbc

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

/**
 * Patch-time patcher for the Hermes v96 bundle shipped by FantaLab 2.11.6. It parses the
 * header, function table and string tables, so functions can be found by name and their bodies
 * replaced in place; the SHA-1 footer is recomputed after each edit.
 *
 * A new body is `LoadConst* r0; Ret r0` over `Unreachable` padding, which keeps the original
 * function size.
 */
internal object HbcV96Patcher {

    private const val HEADER_SIZE = 128
    private const val MAGIC = 0x1f1903c103bc1fc6L
    private const val HERMES_VERSION = 96

    private const val OP_UNREACHABLE = 0x00
    private const val OP_RET = 0x5c
    private const val OP_LOAD_CONST_STRING = 0x73
    private const val OP_LOAD_CONST_TRUE = 0x78
    private const val OP_LOAD_CONST_FALSE = 0x79
    private const val OP_CREATE_CLOSURE = 0x64

    /**
     * The independent HBC transformations. Every flag defaults to off. The premium patch asks
     * for the premium set and the popup patch for the popup families.
     */
    data class HbcOptions(
        val unlockPremium: Boolean = false,
        val blockUpsellPopups: Boolean = false,
        val blockLivePromos: Boolean = false,
        val blockDynamicPopups: Boolean = false,
        val hideManagerButton: Boolean = false,
        val disableAnalytics: Boolean = false,
        val hideMagicAuctionCard: Boolean = false,
        val hideLiveAuctionsCard: Boolean = false,
        val hideNewsCards: Boolean = false,
    )

    private data class Function(
        val id: Int,
        val offset: Int,
        val size: Int,
        val paramCount: Int,
        val nameId: Int,
        val hasExceptionHandler: Boolean,
        val name: String,
    )

    /**
     * Applies [options] to [input] and returns a new bundle. Fails loudly when the bundle is
     * not the expected v96 build or when a target function is missing.
     */
    fun patch(input: ByteArray, options: HbcOptions): ByteArray {
        val data = input.copyOf()
        val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)

        check(buffer.getLong(0) == MAGIC) { "Not a Hermes bytecode file" }
        val version = buffer.getInt(8)
        check(version == HERMES_VERSION) { "Unsupported Hermes bytecode version $version" }
        val fileLength = buffer.getInt(32)
        check(fileLength == data.size) {
            "Hermes fileLength=$fileLength does not match the bundle size ${data.size}"
        }

        val functionCount = buffer.getInt(40)
        val stringKindCount = buffer.getInt(44)
        val identifierCount = buffer.getInt(48)
        val stringCount = buffer.getInt(52)
        val overflowStringCount = buffer.getInt(56)
        val stringStorageSize = buffer.getInt(60)
        check(functionCount > 0 && stringCount > 0) { "Empty Hermes tables" }
        check(HEADER_SIZE + functionCount * 16 <= data.size) { "Truncated function table" }

        // region Function headers

        val rawFunctions = ArrayList<Function>(functionCount)
        var position = HEADER_SIZE
        for (id in 0 until functionCount) {
            val w0 = buffer.getInt(position)
            val w1 = buffer.getInt(position + 4)
            val w2 = buffer.getInt(position + 8)
            val w3 = buffer.getInt(position + 12)
            var offset = w0 and 0x1FFFFFF
            var paramCount = (w0 ushr 25) and 0x7F
            var size = w1 and 0x7FFF
            var nameId = (w1 ushr 15) and 0x1FFFF
            var infoOffset = w2 and 0x1FFFFFF
            // w3 is environmentSize | highestRead << 8 | highestWrite << 16 | flags << 24.
            val flags = (w3 ushr 24) and 0xFF
            val hasExceptionHandler = ((flags ushr 3) and 1) != 0
            val overflowed = ((flags ushr 5) and 1) != 0
            if (overflowed) {
                // v96: the large header is at (infoOffset << 16) | offset.
                val large = (infoOffset shl 16) or offset
                check(large + 31 <= data.size) { "Truncated large function header" }
                offset = buffer.getInt(large)
                paramCount = buffer.getInt(large + 4)
                size = buffer.getInt(large + 8)
                nameId = buffer.getInt(large + 12)
                infoOffset = buffer.getInt(large + 16)
                val largeFlags = data[large + 30].toInt() and 0xFF
                rawFunctions.add(
                    Function(
                        id = id,
                        offset = offset,
                        size = size,
                        paramCount = paramCount,
                        nameId = nameId,
                        hasExceptionHandler = ((largeFlags ushr 3) and 1) != 0,
                        name = "",
                    ),
                )
                position += 16
                continue
            }
            rawFunctions.add(
                Function(
                    id = id,
                    offset = offset,
                    size = size,
                    paramCount = paramCount,
                    nameId = nameId,
                    hasExceptionHandler = hasExceptionHandler,
                    name = "",
                ),
            )
            position += 16
        }

        // endregion

        // region String table

        var p = align4(HEADER_SIZE + functionCount * 16)
        p = align4(p + stringKindCount * 4)
        p = align4(p + identifierCount * 4)
        val smallStringTable = p
        p = align4(p + stringCount * 4)
        val overflowStringTable = p
        p = align4(p + overflowStringCount * 8)
        val stringStorage = p
        check(stringStorage + stringStorageSize <= data.size) { "Truncated string storage" }

        val strings = ArrayList<String>(stringCount)
        for (i in 0 until stringCount) {
            val entry = buffer.getInt(smallStringTable + i * 4)
            val isUtf16 = (entry and 1) != 0
            var offset = (entry ushr 1) and 0x7FFFFF
            var length = (entry ushr 24) and 0xFF
            if (length == 0xFF) {
                check(overflowStringTable + offset * 8 + 8 <= data.size) {
                    "Truncated overflow string table"
                }
                val overflowOffset = buffer.getInt(overflowStringTable + offset * 8)
                length = buffer.getInt(overflowStringTable + offset * 8 + 4)
                offset = overflowOffset
            }
            val bytes = length * (if (isUtf16) 2 else 1)
            check(stringStorage + offset + bytes <= data.size) { "Truncated string $i" }
            strings.add(
                String(
                    data,
                    stringStorage + offset,
                    bytes,
                    if (isUtf16) Charsets.UTF_16LE else Charsets.ISO_8859_1,
                ),
            )
        }

        val functions = rawFunctions.map { function ->
            function.copy(name = strings.getOrElse(function.nameId) { "" })
        }

        // endregion

        // region Patches

        fun find(name: String): Function = functions.firstOrNull { it.name == name }
            ?: error("Function $name was not found in the Hermes bundle")

        fun findAll(name: String): List<Function> = functions.filter { it.name == name }

        /** Popup targets must be unambiguous: a duplicate would mean a different bundle shape. */
        fun findUnique(name: String): Function {
            val matches = findAll(name)
            check(matches.size == 1) {
                "Expected exactly one function named $name, found ${matches.size}"
            }
            return matches.single()
        }

        /** Hermes deduplicates identical bodies; rewriting a shared one would change its sharers. */
        fun findSoleBody(name: String): Function {
            val function = findUnique(name)
            val sharers = functions.count {
                it.offset == function.offset && it.size == function.size
            }
            check(sharers == 1) {
                "${function.name} shares its bytecode with ${sharers - 1} other functions"
            }
            return function
        }

        fun stringId(value: String): Int {
            val id = strings.indexOf(value)
            check(id >= 0) { "String \"$value\" was not found in the Hermes string table" }
            return id
        }

        fun writeReturn(fn: Function, body: ByteArray) {
            check(!fn.hasExceptionHandler) {
                "${fn.name} has an exception handler; refusing to rewrite it"
            }
            check(fn.size >= body.size) {
                "${fn.name} is only ${fn.size} bytes, needs ${body.size}"
            }
            check(fn.offset >= 0 && fn.offset + fn.size <= data.size - 20) {
                "${fn.name} lies outside the bytecode body"
            }
            System.arraycopy(body, 0, data, fn.offset, body.size)
            for (i in fn.offset + body.size until fn.offset + fn.size) {
                data[i] = OP_UNREACHABLE.toByte()
            }
            log(fn, body)
        }

        fun returnTrue(fn: Function) = writeReturn(
            fn,
            byteArrayOf(OP_LOAD_CONST_TRUE.toByte(), 0x00, OP_RET.toByte(), 0x00),
        )

        fun returnFalse(fn: Function) = writeReturn(
            fn,
            byteArrayOf(OP_LOAD_CONST_FALSE.toByte(), 0x00, OP_RET.toByte(), 0x00),
        )

        fun returnNull(fn: Function) = writeReturn(
            fn,
            byteArrayOf(0x77, 0x00, OP_RET.toByte(), 0x00),
        )

        fun returnString(fn: Function, id: Int) = writeReturn(
            fn,
            byteArrayOf(
                OP_LOAD_CONST_STRING.toByte(), 0x00,
                (id and 0xFF).toByte(), ((id ushr 8) and 0xFF).toByte(),
                OP_RET.toByte(), 0x00,
            ),
        )

        fun closureTarget(outer: Function, paramCount: Int): Function {
            val end = outer.offset + outer.size - 5
            for (i in outer.offset..end) {
                if ((data[i].toInt() and 0xFF) != OP_CREATE_CLOSURE) continue
                val id = (data[i + 3].toInt() and 0xFF) or
                    ((data[i + 4].toInt() and 0xFF) shl 8)
                val target = functions.getOrNull(id) ?: continue
                if (target.paramCount == paramCount) return target
            }
            error("No CreateClosure with a $paramCount-parameter target in ${outer.name}")
        }

        check(options.unlockPremium || options.blockUpsellPopups ||
            options.blockLivePromos || options.blockDynamicPopups || options.hideManagerButton ||
            options.disableAnalytics || options.hideMagicAuctionCard ||
            options.hideLiveAuctionsCard || options.hideNewsCards) {
            "No HBC transformation was selected"
        }

        if (options.unlockPremium) {
            // lockState(locks, key): every path returns "open", including a missing locks map.
            returnString(find("lockState"), stringId("open"))

            // Premium selectors.
            returnTrue(find("selectIsPremium"))
            returnTrue(find("selectHasPerpetual"))
            returnTrue(find("selectHasCreatorStrategies"))
            returnTrue(find("selectHasActiveFullPlan"))
            returnFalse(find("selectNeedToRenew"))
            returnString(find("selectCurrentPlan"), stringId("premium_full"))

            // selectHasFeature("x") and selectHasMinPlan("x") return a closure; patch the closure.
            returnTrue(closureTarget(find("selectHasFeature"), 2))
            returnTrue(closureTarget(find("selectHasMinPlan"), 2))

            // "Premium state loaded" must be true for usePremiumLock() to evaluate the feature
            // selectors instead of reporting "pending" (which the UI treats as locked).
            returnTrue(find("selectPremiumHydrated"))

            // selectHasStrategySeason(season) gates creator strategies through the season list.
            // Its closure takes one argument (the redux state), so the HBC param count is 2.
            returnTrue(closureTarget(find("selectHasStrategySeason"), 2))

            // Column-level premium flags (listone advanced stats, ratings indexes/pma, ...) are
            // decided by activeFeatures.includes(column.feature); activeFeatures is empty for a
            // free account, so every premium column stays locked. Force the check open.
            returnTrue(find("hasColumnFeature"))

            // Boolean lock readers. Unlike the *LockState helpers these do not go through
            // lockState(): they read locks["<module>." + key].locked directly. There are three
            // module-local copies (playerPage., guidaAsta. and strategia.) plus the centroDati
            // isLockClosed variant. Patch every copy, and fail if the expected set is missing.
            val isLockOpen = findAll("isLockOpen").filter { it.paramCount == 3 }
            check(isLockOpen.size >= 3) {
                "Expected at least 3 isLockOpen(lockMap, key) functions, found ${isLockOpen.size}"
            }
            isLockOpen.forEach { returnTrue(it) }

            val isLockClosed = findAll("isLockClosed")
            check(isLockClosed.isNotEmpty()) { "Function isLockClosed was not found" }
            isLockClosed.forEach { returnFalse(it) }

            // isLocked(row, key) is the two-argument wrapper around isLockOpen; the zero-argument
            // "isLocked" in the async-lock library is unrelated and must be left alone.
            val isLocked = findAll("isLocked").filter { it.paramCount == 3 }
            check(isLocked.isNotEmpty()) { "Function isLocked(row, key) was not found" }
            isLocked.forEach { returnFalse(it) }
        }

        if (options.blockUpsellPopups) {
            // Manager-mode plan push. MLPromoDialog is the once-a-day full screen dialog
            // ("TRY THE MANAGER MODE"), MLPromoBanner the contextual Asta/home banner
            // (set_lineup / create_roster / magic_free_access), and PremiumUpsellModal the
            // reusable in-app premium dialog. Each is a pure presentation component, so
            // rendering null removes the popup without touching navigation or billing.
            returnNull(findUnique("MLPromoDialog"))
            returnNull(findUnique("MLPromoBanner"))
            returnNull(findUnique("PremiumUpsellModal"))
        }

        if (options.blockLivePromos) {
            // FLMLiveEventFloating is the floating "GO TO THE LIVE" widget shown over the
            // season surface and LiveEventCard is its auction-surface counterpart (both
            // hardcode their LIVE_EVENT_SURFACE). useMLLiveTakeoverOpen opens the Manager-mode
            // live takeover automatically; false keeps the live feature reachable manually.
            // DemoLiveBanner is the demo-mode live banner.
            returnNull(findUnique("FLMLiveEventFloating"))
            returnNull(findUnique("LiveEventCard"))
            returnFalse(findUnique("useMLLiveTakeoverOpen"))
            returnNull(findUnique("DemoLiveBanner"))
        }

        if (options.blockDynamicPopups) {
            // DynamicModal is the server-driven "pending modal" (GET_PENDING_MODAL) rendered
            // for the current page key. Opt-in only: it can carry non-promotional notices.
            returnNull(findUnique("DynamicModal"))
        }

        if (options.hideManagerButton) {
            // FLMNavBarFlmItem is the floating Manager entry in the bottom bar. Returning null
            // removes the button and leaves the four tabs.
            returnNull(findUnique("FLMNavBarFlmItem"))
        }

        if (options.hideMagicAuctionCard) {
            // MagicAstaHomeButton is the Magic Auction tile: it renders the magicAsta variant of
            // FLMHomeButton with the FREE ACCESS badge/countdown and the x/10 lobby counter. It
            // is used only by AstaActionButtons and StagioneActionButtons; the Magic Auction
            // screens and the auction itself do not render it.
            returnNull(findUnique("MagicAstaHomeButton"))
        }

        if (options.hideLiveAuctionsCard) {
            // AsteInCorsoCarousel is the "Live Auctions" section of the Asta dashboard: title,
            // live count and the horizontal strip of live auction cards. Only FLMAstaTabPage
            // renders it, so nulling it removes the bar without touching the auctions.
            returnNull(findUnique("AsteInCorsoCarousel"))
        }

        if (options.hideNewsCards) {
            // HomeNewsPreview is the news section: "All News" header, unread count and the row
            // of card headlines. FLMNewsSection wraps it for the Asta and Stagione tab pages;
            // the full news page uses its own DisplayNewsList and is left alone.
            returnNull(findUnique("HomeNewsPreview"))
        }

        if (options.disableAnalytics) {
            // enqueueEvent is the only writer to the app's usage-event queue. trackEvent and the
            // FLM/ML wrappers funnel into it, and flushEvents posts the queue to the app's
            // collector, so returning undefined leaves the queue empty and nothing is sent.
            // The function is shared with no other code (Hermes deduplicates identical bodies).
            returnNull(findSoleBody("enqueueEvent"))
        }

        // The app's OTA module shows a blocking "Aggiornamento richiesto" dialog when
        // codePush.checkForUpdate() reports a mandatory update. The embedded bundle is older
        // than the live CodePush bundle, so make the check report no update.
        returnNull(find("checkForUpdate"))

        // endregion

        // region SHA-1 footer

        val footer = data.size - 20
        val digest = MessageDigest.getInstance("SHA-1").digest(data.copyOfRange(0, footer))
        System.arraycopy(digest, 0, data, footer, digest.size)

        // endregion

        return data
    }

    private fun align4(value: Int): Int = (value + 3) and 3.inv()

    private fun log(function: Function, body: ByteArray) {
        val bytes = body.joinToString(" ") { "%02x".format(it) }
        println("  [hbc] ${function.name} @ 0x${function.offset.toString(16)} " +
            "(${function.size} B) -> $bytes")
    }
}
