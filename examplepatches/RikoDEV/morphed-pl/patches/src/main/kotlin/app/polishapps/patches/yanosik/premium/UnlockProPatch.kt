package app.polishapps.patches.yanosik.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.polishapps.patches.shared.Constants.COMPATIBILITY_YANOSIK
import app.polishapps.patches.shared.Constants.YANOSIK_26_10_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_11_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_8_1
import app.polishapps.patches.shared.Constants.YANOSIK_26_9_0
import app.polishapps.patches.shared.MethodTarget
import app.polishapps.patches.shared.methodFingerprint
import app.polishapps.patches.shared.replaceBody
import app.polishapps.patches.shared.targetsFor
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/polishapps/extension/yanosik/YanosikPatch;"

private data class ProStateTargets(
    val constructor: MethodTarget,
    val type: String,
    val detailsType: String,
)

private data class OverlayStateTargets(
    val constructor: MethodTarget,
    val type: String,
    val subscriptionType: String,
    val detailsType: String,
)

/** A feature-flag flow method that reads [flagClass] -> [flagName]. */
private data class VisibleFlowTarget(
    val method: MethodTarget,
    val flagClass: String,
    val flagName: String,
)

/**
 * Obfuscated names for the premium entitlement flow.
 *
 * - [mapperClass] owns the two RevenueCat entitlement mappers (`b` phone, `c` web).
 * - [premiumClass] implements the active entitlement interface returned by them.
 * - [entitlementStateType] is the enum that provides `ACTIVE`.
 * - [seedConstructor]/[seedStateClass] locate the initial (non-premium) state assigned to the
 *   subscription StateFlow in the premium repository constructor: either a static field
 *   ([seedStateField]) or a new instance built with [seedStateConstructor].
 * - [premiumStateMethod] is the extension factory that builds the seeded active state.
 * - [proState]/[overlayState] are the immutable state holders for the PRO-only settings.
 * - [proVisibleFlow], when present, is the flow reading the PRO visibility flag. Forcing it
 *   true keeps the PRO-only overlay settings visible.
 */
private data class ProTargets(
    val mapperClass: String,
    val premiumClass: String,
    val entitlementStateType: String,
    val seedConstructor: MethodTarget,
    val seedStateClass: String,
    val premiumStateMethod: String,
    val seedStateField: String? = null,
    val seedStateConstructor: MethodTarget? = null,
    val proState: ProStateTargets? = null,
    val overlayState: OverlayStateTargets? = null,
    val proVisibleFlow: VisibleFlowTarget? = null,
)

private val targetsByVersion = mapOf(
    YANOSIK_26_8_1 to ProTargets(
        mapperClass = "Libe;",
        premiumClass = "Ljbe;",
        entitlementStateType = "Lxae;",
        seedConstructor = MethodTarget(
            "Libe;",
            "<init>",
            listOf("Lff3;", "Landroid/content/Context;"),
            "V",
        ),
        seedStateClass = "Lmbe;",
        seedStateConstructor = MethodTarget("Lmbe;", "<init>", listOf("Ljava/util/Date;"), "V"),
        premiumStateMethod = "premiumStateV2681",
        proVisibleFlow = VisibleFlowTarget(
            method = MethodTarget("Lkn;", "invokeSuspend", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;"),
            flagClass = "Ltgf;",
            flagName = "YANOSIK_PRO_VISIBLE",
        ),
    ),
    YANOSIK_26_9_0 to ProTargets(
        mapperClass = "Lr5f;",
        premiumClass = "Lb6f;",
        entitlementStateType = "Lh4f;",
        seedConstructor = MethodTarget(
            "Lr5f;",
            "<init>",
            listOf("L", "Landroid/content/Context;"),
            "V",
        ),
        seedStateClass = "Lwwb;",
        seedStateField = "L",
        premiumStateMethod = "premiumState",
        proState = ProStateTargets(
            constructor = MethodTarget("Ll9f;", "<init>", listOf("Z", "Z", "L"), "V"),
            type = "Ll9f;",
            detailsType = "Lh9f;",
        ),
        overlayState = OverlayStateTargets(
            constructor = MethodTarget("Ltmd;", "<init>", listOf("L", "Z", "Z", "L"), "V"),
            type = "Ltmd;",
            subscriptionType = "Limd;",
            detailsType = "Lh9f;",
        ),
    ),
    YANOSIK_26_10_0 to ProTargets(
        mapperClass = "Lraf;",
        premiumClass = "Lebf;",
        entitlementStateType = "Lz8f;",
        seedConstructor = MethodTarget(
            "Lraf;",
            "<init>",
            listOf("Landroid/content/Context;", "L", "L", "L"),
            "V",
        ),
        seedStateClass = "Ltll;",
        seedStateField = "A",
        premiumStateMethod = "premiumStateV2610",
        proState = ProStateTargets(
            constructor = MethodTarget("Lkef;", "<init>", listOf("Z", "Z", "L"), "V"),
            type = "Lkef;",
            detailsType = "Lgef;",
        ),
        overlayState = OverlayStateTargets(
            constructor = MethodTarget("Luqd;", "<init>", listOf("L", "Z", "Z", "L"), "V"),
            type = "Luqd;",
            subscriptionType = "Lhqd;",
            detailsType = "Lgef;",
        ),
    ),
    YANOSIK_26_11_0 to ProTargets(
        mapperClass = "Lq5g;",
        premiumClass = "Ld6g;",
        entitlementStateType = "Ld4g;",
        seedConstructor = MethodTarget(
            "Lq5g;",
            "<init>",
            listOf("Landroid/content/Context;", "L", "L", "L"),
            "V",
        ),
        seedStateClass = "Lpo9;",
        seedStateField = "y",
        premiumStateMethod = "premiumStateV2611",
        proState = ProStateTargets(
            constructor = MethodTarget("Lu9g;", "<init>", listOf("Z", "Z", "L"), "V"),
            type = "Lu9g;",
            detailsType = "Ln9g;",
        ),
        overlayState = OverlayStateTargets(
            constructor = MethodTarget("Lc6g;", "<init>", listOf("L", "Z", "Z", "L"), "V"),
            type = "Lc6g;",
            subscriptionType = "Lj6g;",
            detailsType = "Ln9g;",
        ),
    ),
)

private fun premiumBody(targets: ProTargets) = """
    new-instance v0, ${targets.premiumClass}
    sget-object v1, ${targets.entitlementStateType}->ACTIVE:${targets.entitlementStateType}
    new-instance v2, Ljava/util/Date;
    invoke-direct {v2}, Ljava/util/Date;-><init>()V
    const/4 v3, 0x1
    invoke-direct {v0, v1, v2, v3}, ${targets.premiumClass}-><init>(${targets.entitlementStateType}Ljava/util/Date;Z)V
    return-object v0
"""

private fun proStateBody(targets: ProStateTargets) = """
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p3, p0, ${targets.type}->c:${targets.detailsType}
    const/4 p1, 0x1
    iput-boolean p1, p0, ${targets.type}->a:Z
    iput-boolean p1, p0, ${targets.type}->b:Z
    iput-boolean p1, p0, ${targets.type}->d:Z
    iput-boolean p1, p0, ${targets.type}->e:Z
    return-void
"""

private fun overlayStateBody(targets: OverlayStateTargets) = """
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, ${targets.type}->a:${targets.subscriptionType}
    iput-object p4, p0, ${targets.type}->d:${targets.detailsType}
    const/4 p2, 0x1
    const/4 p3, 0x1
    iput-boolean p2, p0, ${targets.type}->b:Z
    iput-boolean p3, p0, ${targets.type}->c:Z
    return-void
"""

private fun MethodReference.matches(target: MethodTarget): Boolean =
    definingClass == target.definingClass &&
        name == target.name &&
        parameterTypes.map { it.toString() } == target.parameters &&
        (target.returnType == null || returnType == target.returnType)

private fun seedWithExtension(method: MutableMethod, targets: ProTargets) {
    val instructions = method.instructions.toList()
    val seedField = targets.seedStateField
    val seedIndex: Int
    val seedEnd: Int
    if (seedField != null) {
        seedIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference.let { reference ->
                    reference is FieldReference &&
                        reference.definingClass == targets.seedStateClass &&
                        reference.name == seedField
                }
        }
        seedEnd = seedIndex
    } else {
        val seedConstructor = targets.seedStateConstructor
            ?: throw PatchException("${targets.seedConstructor.definingClass}<init>: no seed target")
        seedIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                (instruction as? ReferenceInstruction)?.reference.let { reference ->
                    reference is TypeReference && reference.type == targets.seedStateClass
                }
        }
        seedEnd = if (seedIndex < 0) {
            -1
        } else {
            instructions.withIndex().firstOrNull { (index, instruction) ->
                index > seedIndex &&
                    instruction.opcode == Opcode.INVOKE_DIRECT &&
                    (instruction as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.matches(seedConstructor)
                    }
            }?.index ?: -1
        }
    }
    if (seedIndex < 0 || seedEnd < 0) {
        throw PatchException("${targets.seedConstructor.definingClass}<init>: entitlement seed instruction not found")
    }

    val resultRegister = (instructions[seedIndex] as BuilderInstruction21c).registerA

    method.removeInstructions(seedIndex, seedEnd - seedIndex + 1)
    method.addInstructions(
        seedIndex,
        """
            invoke-static {}, $EXTENSION_CLASS->${targets.premiumStateMethod}()Ljava/lang/Object;
            move-result-object v$resultRegister
        """.trimIndent(),
    )
}

private fun forceFlagTrue(targets: VisibleFlowTarget, method: MutableMethod) {
    val instructions = method.instructions.toList()
    val flagIndex = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.SGET_OBJECT &&
            (instruction as? ReferenceInstruction)?.reference.let { reference ->
                reference is FieldReference &&
                    reference.definingClass == targets.flagClass &&
                    reference.name == targets.flagName
            }
    }
    if (flagIndex < 0) {
        throw PatchException(
            "${targets.method.definingClass}->${targets.method.name}: ${targets.flagClass}->${targets.flagName} not found",
        )
    }
    val getterIndex = flagIndex + 1
    val resultIndex = flagIndex + 2
    val getter = instructions.getOrNull(getterIndex)
    val result = instructions.getOrNull(resultIndex)
    if (getter?.opcode != Opcode.INVOKE_VIRTUAL || result?.opcode != Opcode.MOVE_RESULT) {
        throw PatchException(
            "${targets.method.definingClass}->${targets.method.name}: unexpected flag read at $flagIndex",
        )
    }
    val register = (result as BuilderInstruction11x).registerA
    method.removeInstructions(getterIndex, 2)
    method.addInstructions(getterIndex, "const/4 v$register, 0x1")
}

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Yanosik PRO",
    description = "Reports an active premium entitlement and unlocks the PRO-only settings " +
        "(view after launch, floating icon).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YANOSIK)

    extendWith("extensions/extension.mpe")

    execute {
        val targets = targetsFor(targetsByVersion)

        // RevenueCat entitlement mappers (phone + web) -> always active premium.
        val premium = premiumBody(targets)
        methodFingerprint(
            targets.mapperClass,
            "b",
            parameters = listOf("L", "Lcom/revenuecat/purchases/EntitlementInfos;"),
            returnType = "L",
        ).method.replaceBody(premium)

        methodFingerprint(
            targets.mapperClass,
            "c",
            parameters = listOf("L", "Lcom/revenuecat/purchases/EntitlementInfos;"),
            returnType = "L",
        ).method.replaceBody(premium)

        // Seed the subscription StateFlow with an active premium entitlement, so isPro is true
        // before (and even without) a RevenueCat round-trip. Mirrors the manual build, which
        // replaced the initial non-premium value in the premium repository constructor.
        seedWithExtension(targets.seedConstructor.fingerprint().method, targets)

        // AppPreferenceActivity ProState -> full PRO (view after launch).
        targets.proState?.let { state ->
            state.constructor.fingerprint().method.replaceBody(proStateBody(state))
        }

        // OverlaySettingsActivity state -> full PRO (floating icon).
        targets.overlayState?.let { state ->
            state.constructor.fingerprint().method.replaceBody(overlayStateBody(state))
        }

        // On 26.8.1 both overlay state builders derive PRO visibility from the shared flag flow.
        targets.proVisibleFlow?.let { flow ->
            forceFlagTrue(flow, flow.method.fingerprint().method)
        }
    }
}
