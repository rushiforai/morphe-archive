package app.badfella.patches.boldvoice

import app.badfella.patches.util.hexBytes
import java.security.MessageDigest

private const val MAGIC = 0x1f1903c103bc1fc6L
private const val EXPECTED_VERSION = 99

private data class Gate(
    val offset: Int,
    val size: Int,
    val before: ByteArray,
    val after: ByteArray,
)

private data class BundleProfile(
    val label: String,
    val gates: List<Gate>,
)

// BoldVoice 5.1.3 (build 470)
private val PROFILE_470 = BundleProfile(
    label = "5.1.3",
    gates = listOf(
        Gate(
            0x1a6b1ad, 72,
            hexBytes("8902014503020080b3130003130000b10f0045030201c3cb130103130001b128004505020253619401160105019302b1110144040503e690032c746e020405031301021300017600"),
            hexBytes("9500" + "7600".repeat(35)),
        ),
        Gate(0x1b07808, 16, hexBytes("89000144000000f94500000180b37600"), hexBytes("9500" + "7600".repeat(7))),
        Gate(0x1b1c281, 16, hexBytes("89000144000000f9450000011be67600"), hexBytes("9500" + "7600".repeat(7))),
        // Paywall navigation callback.
        Gate(0x1b1c2bf, 100, hexBytes("3401003b0301009002e415d44003023b040101b12b043b0701029400d04407004506070027a29105949601000202773100006e070d006f0206070502af244502040027a26e02020403af173b0201029400d00f02004501020027a26e0101020393007600"), hexBytes("93007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600")),
        // Server-refusal paywall subscription.
        Gate(0x1c021b0, 60, hexBytes("4001038503016d850100370101033402013b0402003b0202015e02020593006e0204000245020200b66a6e02020003370102028501016e8501007601"), hexBytes("930076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600")),
        // Keep the Redux paywall flag off.
        Gate(0x1941c10, 2, hexBytes("9500"), hexBytes("9600")),
        // Finish onboarding on Tabs.
        Gate(0x1e9acb4, 3, hexBytes("b11b09"), hexBytes("af1b00")),
        // Continue sound practice through its subscriber branch.
        Gate(0x1b34fd1, 6, hexBytes("4507010280b3"), hexBytes("9507af040000")),
        // Ignore a cached paywall flag when reading subscription UI state.
        Gate(0x152ee2e, 30, hexBytes("3401003b0201003b0101025e01010293006e0102000145010100be897601"), hexBytes("960076007600760076007600760076007600760076007600760076007600")),
        // Ignore a cached paywall flag when reading subscription UI state.
        Gate(0x1b0442f, 16, hexBytes("89000144000000f945000001be897600"), hexBytes("96007600760076007600760076007600")),
    ),
)

// BoldVoice 5.4.0 (build 503)
private val PROFILE_503 = BundleProfile(
    label = "5.4.0",
    gates = listOf(
        Gate(
            0x1c3cc9a, 72,
            hexBytes("890201450302004cf0130003130000b10f0045030201c6fc130103130001b12800450502027c659401160105019302b1110144040503e5900369646e020405031301021300017600"),
            hexBytes("9500" + "7600".repeat(35)),
        ),
        Gate(0x1cdba68, 16, hexBytes("89000144000000f9450000014cf07600"), hexBytes("9500" + "7600".repeat(7))),
        Gate(0x1cec1e7, 16, hexBytes("89000144000000f94500000173e87600"), hexBytes("9500" + "7600".repeat(7))),
        // Paywall navigation callback.
        Gate(0x1cec225, 100, hexBytes("3401003b03010090028317d44003023b040101b12b043b0701029400d0440700450607002c769105a5a201000202e81d00008a3111006f0206070502af24450204002c766e02020403af173b0201029400d00f0200450102002c766e0101020393007600"), hexBytes("93007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600")),
        // Server-refusal paywall subscription.
        Gate(0x1e40ec0, 60, hexBytes("400103850301c8a50100370101033402013b0402003b0202015e02020593006e0204000245020200b3a76e0202000337010202850101c9a501007601"), hexBytes("930076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600")),
        // Keep the Redux paywall flag off.
        Gate(0x1af9f68, 2, hexBytes("9500"), hexBytes("9600")),
        // Finish onboarding on Tabs.
        Gate(0x20ec6a8, 3, hexBytes("b11b09"), hexBytes("af1b00")),
        // Continue sound practice through its subscriber branch.
        Gate(0x1d0ab97, 6, hexBytes("450407034cf0"), hexBytes("9504af040000")),
        // Ignore a cached paywall flag when reading subscription UI state.
        Gate(0x15e45e6, 30, hexBytes("3401003b0201003b0101025e01010293006e01020001450101001cd47601"), hexBytes("960076007600760076007600760076007600760076007600760076007600")),
        // Ignore a cached paywall flag when reading subscription UI state.
        Gate(0x1cdaaf2, 16, hexBytes("89000144000000f9450000011cd47600"), hexBytes("96007600760076007600760076007600")),
    ),
)

// RootContainer force-update gate (5.1.3 build 470)
private val FORCE_UPDATE_470 = BundleProfile(
    label = "5.1.3",
    gates = listOf(
        Gate(
            0x147a32c, 96,
            hexBytes("5e080b416e080c00084508081fdc4ab309084508170c0b47b315083b1805176c18180045181820e7f519081803b32f083b1805206c18180044221803854520222144884418170edb3b1705176c17170045171720e7f56f082022181737061a08"),
            // Set the update flag to false and jump from 0x563 to its original store at 0x5bd.
            hexBytes("9608af5a"),
        ),
    ),
)

// RootContainer force-update gate (5.4.0 build 503)
private val FORCE_UPDATE_503 = BundleProfile(
    label = "5.4.0",
    gates = listOf(
        Gate(
            0x15cb404, 92,
            hexBytes("5e080b446e080c0008450808223252b309084508180fcd49b315083b1905176c19190045191923207b19081903b32f083b1905206c191900442319047d452123246c8d44191811da3b1805176c18180045181823207b6f0821231918"),
            // Set the update flag to false and jump from 0x582 to its original store at 0x5dc.
            hexBytes("9608af5a"),
        ),
    ),
)

internal val T1_OFFSET = PROFILE_470.gates[0].offset
internal val T1_SIZE = PROFILE_470.gates[0].size
internal val T1_BEFORE = PROFILE_470.gates[0].before
internal val T1_AFTER = PROFILE_470.gates[0].after

internal val T2_OFFSET = PROFILE_470.gates[1].offset
internal val T2_SIZE = PROFILE_470.gates[1].size
internal val T2_BEFORE = PROFILE_470.gates[1].before
internal val T2_AFTER = PROFILE_470.gates[1].after

internal val T3_OFFSET = PROFILE_470.gates[2].offset
internal val T3_SIZE = PROFILE_470.gates[2].size
internal val T3_BEFORE = PROFILE_470.gates[2].before
internal val T3_AFTER = PROFILE_470.gates[2].after

internal val T4_OFFSET = FORCE_UPDATE_470.gates[0].offset
internal val T4_SIZE = FORCE_UPDATE_470.gates[0].size
internal val T4_BEFORE = FORCE_UPDATE_470.gates[0].before
internal val T4_AFTER = FORCE_UPDATE_470.gates[0].after

private fun selectProfile(stock: ByteArray, profiles: List<BundleProfile>): BundleProfile {
    for (profile in profiles) {
        if (profile.gates.all { gate ->
                stock.copyOfRange(gate.offset, gate.offset + gate.size).contentEquals(gate.before)
            }) {
            return profile
        }
    }
    error("BoldVoice Hermes gates changed; this app needs review")
}

private fun applyBundleProfile(stock: ByteArray, profiles: List<BundleProfile>): ByteArray {
    check(stock.size in 148..(128 * 1024 * 1024)) { "Hermes bundle size is invalid or exceeds 128 MiB" }
    check(longAt(stock, 0) == MAGIC) { "Hermes bytecode magic changed" }
    check(intAt(stock, 8) == EXPECTED_VERSION) { "Hermes bytecode version changed; this app needs review" }
    check(intAt(stock, 32) == stock.size) { "Hermes bundle length is invalid" }

    val footer = stock.size - 20
    check(sha1(stock, 0, footer).contentEquals(stock.copyOfRange(footer, stock.size))) {
        "Hermes bytecode footer checksum is invalid"
    }

    val profile = selectProfile(stock, profiles)
    for (gate in profile.gates) {
        check(gate.offset + gate.size <= footer) { "Hermes gate at ${gate.offset.toString(16)} is out of bounds" }
        check(stock.copyOfRange(gate.offset, gate.offset + gate.size).contentEquals(gate.before)) {
            "BoldVoice Hermes anchor at ${gate.offset.toString(16)} changed (${profile.label})"
        }
    }

    val result = stock.copyOf()
    for (gate in profile.gates) {
        gate.after.copyInto(result, gate.offset)
    }
    sha1(result, 0, footer).copyInto(result, footer)
    return result
}

/**
 * Patches the Hermes 99 subscription gates for BoldVoice 5.1.3 (470) and 5.4.0 (503).
 */
internal fun patchBoldVoiceBundle(stock: ByteArray): ByteArray =
    applyBundleProfile(stock, listOf(PROFILE_470, PROFILE_503))

/**
 * Disables the RootContainer force-update screen in BoldVoice 5.1.3 (470) and 5.4.0 (503).
 */
internal fun patchBoldVoiceForceUpdate(stock: ByteArray): ByteArray =
    applyBundleProfile(stock, listOf(FORCE_UPDATE_470, FORCE_UPDATE_503))

private fun intAt(bytes: ByteArray, offset: Int): Int {
    check(offset >= 0 && offset + 4 <= bytes.size) { "Hermes read is out of bounds" }
    return (bytes[offset].toInt() and 0xff) or
        ((bytes[offset + 1].toInt() and 0xff) shl 8) or
        ((bytes[offset + 2].toInt() and 0xff) shl 16) or
        ((bytes[offset + 3].toInt() and 0xff) shl 24)
}

private fun longAt(bytes: ByteArray, offset: Int): Long {
    check(offset >= 0 && offset + 8 <= bytes.size) { "Hermes read is out of bounds" }
    return (intAt(bytes, offset).toLong() and 0xffffffffL) or (intAt(bytes, offset + 4).toLong() shl 32)
}

private fun sha1(bytes: ByteArray, offset: Int, length: Int): ByteArray =
    MessageDigest.getInstance("SHA-1").apply { update(bytes, offset, length) }.digest()
