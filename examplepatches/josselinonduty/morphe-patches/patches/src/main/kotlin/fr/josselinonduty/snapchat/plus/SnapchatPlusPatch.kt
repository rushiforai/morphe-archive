package fr.josselinonduty.snapchat.plus

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import fr.josselinonduty.shared.prependIf
import fr.josselinonduty.snapchat.ads.BlizzardUploadFingerprint
import fr.josselinonduty.snapchat.core.FEATURES
import fr.josselinonduty.snapchat.core.featureFlagPatch
import fr.josselinonduty.snapchat.core.grpcEntryPoints
import fr.josselinonduty.snapchat.snapBytecodePatch

private const val PLUS = "Lfr/josselinonduty/snapchat/Plus;"
private const val ENUM = "Ljava/lang/Enum;"

// Nothing here depends on an obfuscated name: the classes are found by the enum constants
// they hold, and the subscription state by the types of its constructor.

// The plan enum: NO_ACCESS, SNAPCHAT_PLUS, SNAPCHAT_PLUS_LENS_PASS, ... (14.37.0.56: Lps21;).
object PlanEnumFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("NO_ACCESS", "SNAPCHAT_PLUS", "SNAPCHAT_PLUS_LENS_PASS"),
    custom = { method, _ -> method.name == "<clinit>" },
)

// The billing status enum (a lookalike has UNSET instead of UNKNOWN): ACTIVE, BILLING_GRACE_PERIOD, ON_HOLD, ... (14.37.0.56: Los21;).
object BillingStatusEnumFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("UNKNOWN", "ACTIVE", "BILLING_GRACE_PERIOD", "ON_HOLD"),
    custom = { method, _ -> method.name == "<clinit>" },
)

// The immutable subscription state (14.37.0.56: Lqs21;), built from the server's reply. It is
// the only constructor taking the plan then the billing status. Every "is subscribed" flag the
// app derives (its wrapper, the state holder, the object handed to the JS modules) reads it.
object SubscriptionStateFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.name == "<init>" &&
            method.parameterTypes.size >= 2 &&
            method.parameterTypes[0].toString() == PlanEnumFingerprint.classDef.type &&
            method.parameterTypes[1].toString() == BillingStatusEnumFingerprint.classDef.type
    },
)

private const val OBSERVABLE = "Lio/reactivex/rxjava3/core/Observable;"

// The provider that feeds the app its subscription state (14.37.0.56: Loeh;). It is driven by the
// server's config: a phone that never got a Snapchat+ config has no state, so the settings
// section, the profile card and the subscribe page never even start.
object ConfigStateProviderFingerprint : Fingerprint(
    returnType = OBSERVABLE,
    custom = { method, classDef ->
        method.parameters.size == 1 &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "putIfAbsent"
            } == true &&
            classDef.methods.any { init ->
                init.name == "<init>" && init.implementation?.instructions?.any {
                    (it as? ReferenceInstruction)?.reference?.toString() == "ConfigDrivenPlus"
                } == true
            }
    },
)

// The offline twin of that provider (14.37.0.56: Lj1x0;): same interface, a singleton, and it
// answers with the default state without asking anyone.
object OfflineStateProviderFingerprint : Fingerprint(
    returnType = OBSERVABLE,
    custom = { method, classDef ->
        method.parameters.size == 1 &&
            method.parameterTypes[0].toString() == ConfigStateProviderFingerprint.method.parameterTypes[0].toString() &&
            classDef.type != ConfigStateProviderFingerprint.classDef.type &&
            classDef.interfaces.any { it in ConfigStateProviderFingerprint.classDef.interfaces } &&
            classDef.staticFields.any { it.type == classDef.type } &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>" &&
                    ((it as ReferenceInstruction).reference as MethodReference).definingClass.endsWith("ObservableJust;")
            } == true
    },
)

@Suppress("unused")
val snapchatPlusPatch = snapBytecodePatch(
    name = "Unlock Snapchat+ locally",
    description = "Unlocks the Snapchat+ features that only run on the phone, without telling Snapchat's " +
        "servers: subscription requests and analytics are blocked while it is switched on.",
) {
    dependsOn(featureFlagPatch("snapchat_plus"))

    execute {
        // After the super constructor call, so the swapped parameters are never read before.
        SubscriptionStateFingerprint.method.addInstructions(
            1,
            """
                invoke-static {p1}, $PLUS->tier($ENUM)$ENUM
                move-result-object p1
                check-cast p1, ${PlanEnumFingerprint.classDef.type}
                invoke-static {p2}, $PLUS->status($ENUM)$ENUM
                move-result-object p2
                check-cast p2, ${BillingStatusEnumFingerprint.classDef.type}
            """,
        )

        // The state only exists when the server sent a Snapchat+ config. Hand out the offline
        // provider's default state instead (the constructor hook above makes it an active plan).
        val offline = OfflineStateProviderFingerprint
        val field = offline.classDef.staticFields.first { it.type == offline.classDef.type }
        ConfigStateProviderFingerprint.method.prependIf(
            "$FEATURES->plusState()Z",
            """
                sget-object v0, ${offline.classDef.type}->${field.name}:${field.type}
                invoke-virtual {v0, p1}, ${offline.method.definingClass}->${offline.method.name}(${offline.method.parameterTypes[0]})$OBSERVABLE
                move-result-object v0
                return-object v0
            """,
        )

        // Calls about the subscription are stopped where every gRPC call passes. A denied call
        // gets no handle back and its handler an error.
        for (method in grpcEntryPoints()) {
            val handler = if (method.name == "bidiStreamingCall") "p3" else "p4"
            check(method.implementation!!.registerCount > 1 + method.parameterTypes.size) {
                "No free local register in $method"
            }
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1, $handler}, $PLUS->denied(Ljava/lang/String;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :original
                    const/4 v0, 0x0
                    return-object v0
                """,
                ExternalLabel("original", method.getInstruction(0)),
            )
        }

        // The tier travels in analytics events (has_active_snapchat_plus, ...): keep them off.
        BlizzardUploadFingerprint.method.prependIf(
            "$FEATURES->blockAnalytics()Z",
            """
                new-instance v0, Lio/reactivex/rxjava3/internal/operators/single/SingleJust;
                invoke-direct {v0, p1}, Lio/reactivex/rxjava3/internal/operators/single/SingleJust;-><init>(Ljava/lang/Object;)V
                return-object v0
            """,
        )
    }
}
