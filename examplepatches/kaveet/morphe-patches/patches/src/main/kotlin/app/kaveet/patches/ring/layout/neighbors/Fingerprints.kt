package app.kaveet.patches.ring.layout.neighbors

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Resolves the state of the Neighbors shortcut tile on the dashboard. The app hides the tile
 * itself when the profile feature `showCommunityAtForYou` is on:
 *
 * ```
 * if (profileFeatures.getShowCommunityAtForYou()) return Observable.just(Hidden("NH moved to For You screen"))
 * ```
 */
internal object NeighborsShortcutStateFingerprint : Fingerprint(
    definingClass = "Lcom/ringapp/maindashboard/service/resolvers/NeighborsShortcutStateResolver;",
    returnType = "Lio/reactivex/Observable;",
    parameters = listOf("Lcom/ring/secure/foundation/model/location/LocationScope;"),
    filters = listOf(
        methodCall(name = "getShowCommunityAtForYou", returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    )
)

/**
 * Chooses the Invite Neighbors toolbar button, in an obfuscated lambda:
 *
 * ```
 * if (enabled.booleanValue()) {
 *     return prefs.getBoolean("invite_icon_Tapped", false) ? InviteNeighbour.EnabledTapped : InviteNeighbour.Enabled
 * }
 * return ActionMenuItem.Hidden
 * ```
 */
internal object InviteNeighborsActionFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        fieldAccess(
            definingClass = "Lcom/ringapp/maindashboard/ui/devices/viewmodels/ActionMenuItem\$Hidden;",
            name = "INSTANCE",
            location = MatchAfterImmediately()
        ),
        string("invite_icon_Tapped", MatchAfterWithin(5)),
    )
)
