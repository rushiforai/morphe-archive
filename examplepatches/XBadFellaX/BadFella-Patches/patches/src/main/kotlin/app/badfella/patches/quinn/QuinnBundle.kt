package app.badfella.patches.quinn

import app.badfella.patches.util.Hermes98Bundle
import app.badfella.patches.util.Hermes98Edit
import app.badfella.patches.util.Hermes98Role
import app.badfella.patches.util.Hermes98Variant
import app.badfella.patches.util.hexBytes

/*
 * Reviewed Quinn HBC96 contracts (4.5.12 build 799). Every entry binds a whole-function SHA-256
 * fingerprint to edit offsets relative to the function start. Builds that move or change these
 * bodies fail closed instead of writing at a guessed absolute offset.
 */
private val roles = listOf(
    Hermes98Role("ProfileStore.isSubscribed", "get", listOf(
        Hermes98Variant(39, "502058cf91e3fdb0b950b8ad51df1c175673f3f02472ad2dfd2823cf2c030e27", listOf(
            // Keep null-profile check (login required); when profile != null, return true.
            Hermes98Edit(19, hexBytes("37010202b688"), hexBytes("78005c000000")),
        )),
    )),
    Hermes98Role("PlayerStore.isBlockedByRecording", "isBlockedByRecording", listOf(
        Hermes98Variant(84, "05297548e7d72cf850185fae1a2faeadb37c2954f55518020bee40de77610467", listOf(
            // Return false immediately without showing recording alert or sending analytics.
            Hermes98Edit(0, hexBytes("6c000037"), hexBytes("79005c00")),
        )),
    )),
    Hermes98Role("PlayerStore.updateRecordActive", "updateRecordActive", listOf(
        Hermes98Variant(489, "5029c0c09ed7e78f034f193faf3d371e584f4d2d4bf0b23d8043ca3bfcd4bedd", listOf(
            // Return undefined immediately so recording detection never sets recordActive or pauses.
            Hermes98Edit(0, hexBytes("6c010029"), hexBytes("76005c00")),
        )),
    )),
)

internal fun patchQuinnBundle(stock: ByteArray): ByteArray {
    val bundle = Hermes98Bundle.parse(stock, expectedVersion = 96)
    val result = bundle.patchRoles(roles)
    bundle.seal(result)
    return result
}
