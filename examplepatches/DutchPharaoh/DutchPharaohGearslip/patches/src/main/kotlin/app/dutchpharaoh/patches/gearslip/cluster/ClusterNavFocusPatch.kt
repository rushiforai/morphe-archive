package app.dutchpharaoh.patches.gearslip.cluster

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/ClusterNavFocusPatch;"
private const val CLUSTER_NAV = "Lapp/seb3thehacker/gearslip/car/ClusterNav;"

/** `ClusterNav.tick()`: sends the navigation status (navigating / not navigating / rerouting) to the car. */
internal object ClusterStatusFingerprint : Fingerprint(
    definingClass = CLUSTER_NAV,
    name = "tick",
    filters = listOf(
        literal(0x8003),
        fieldAccess(definingClass = CLUSTER_NAV, name = "sentStatus", type = "I"),
    ),
)

/** `ClusterNav.sendTurn(Step)`: the legacy next-turn event (0x8004). */
internal object ClusterSendTurnFingerprint : Fingerprint(
    definingClass = CLUSTER_NAV,
    name = "sendTurn",
    returnType = "V",
    parameters = listOf("Landroidx/car/app/navigation/model/Step;"),
)

/** `ClusterNav.sendDistance(Distance, Long)`: the legacy next-turn distance event (0x8005). */
internal object ClusterSendDistanceFingerprint : Fingerprint(
    definingClass = CLUSTER_NAV,
    name = "sendDistance",
    returnType = "V",
    parameters = listOf("Landroidx/car/app/model/Distance;", "Ljava/lang/Long;"),
)

@Suppress("unused")
val clusterNavFocusPatch = patch(
    name = "Directions on the car's dashboard",
    description = "Shows the directions on the car's dashboard (instrument cluster), as Android Auto does: claims the " +
        "car's navigation focus while an app navigates, and also sends the turns and distances in the newer " +
        "messages (0x8006/0x8007) that cars on protocol 1.6 and later read.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    extendWith("extensions/extension.mpe")

    execute {
        ClusterStatusFingerprint.let {
            val store = it.instructionMatches.last().index
            val status = it.method.getInstruction<TwoRegisterInstruction>(store).registerA
            val clusterNav = it.method.getInstruction<TwoRegisterInstruction>(store).registerB
            it.method.addInstruction(
                store + 1,
                "invoke-static { v$clusterNav, v$status }, $EXTENSION_CLASS->statusSent(Ljava/lang/Object;I)V",
            )
        }

        // After the car stopped the cluster (end of a route), it only starts it again once it hands over the focus.
        ClusterStatusFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->beforeTick(Ljava/lang/Object;)V",
        )

        ClusterSendTurnFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->sendStep(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        ClusterSendDistanceFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p2 }, " +
                "$EXTENSION_CLASS->sendPosition(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Long;)V",
        )
    }
}
