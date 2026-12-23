package io.github.jordanwoodson.patches.twitch.raids

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

private const val RAID = "Ltv/twitch/android/shared/raids/pubsub/RaidEventInfo;"

// The classic theatre's raid presenter, which keeps its property delegate's Kotlin name.
internal object RaidPresenterFingerprint : Fingerprint(
    name = "<clinit>", strings = listOf("raidPubSubDisposable", "getRaidPubSubDisposable()Lio/reactivex/disposables/Disposable;"),
)

// The vertical theatre's view model for raids, by the same kind of name.
internal object VerticalRaidsFingerprint : Fingerprint(
    name = "<clinit>", strings = listOf("observeRaidsJob", "getObserveRaidsJob()Lkotlinx/coroutines/Job;"),
)

/** In [presenter]: joins a raid that was just announced, once, unless the viewer started it or has joined already. */
internal fun raidAutoJoin(presenter: String) = Fingerprint(
    definingClass = presenter, returnType = "V", parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "this", type = "Z", opcode = Opcode.IGET_BOOLEAN),
        fieldAccess(name = "JOINING", opcode = Opcode.SGET_OBJECT),
        fieldAccess(name = "JOINED", opcode = Opcode.SGET_OBJECT),
        fieldAccess(definingClass = "this", type = "Z", opcode = Opcode.IPUT_BOOLEAN),
    ),
)

/** In [model]: the same for the vertical theatre. */
internal fun verticalRaidAutoJoin(model: String) = Fingerprint(
    definingClass = model, returnType = "V", parameters = listOf(RAID),
)

/** In [model]: its state before any raid, which Twitch sets to joined. */
internal fun verticalRaidStart(model: String) = Fingerprint(
    definingClass = model, name = "<init>", returnType = "V",
    filters = listOf(fieldAccess(name = "JOINED", opcode = Opcode.SGET_OBJECT)),
)
