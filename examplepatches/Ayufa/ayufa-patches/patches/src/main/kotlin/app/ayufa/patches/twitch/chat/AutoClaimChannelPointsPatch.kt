package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_FEATURES
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val POINTS_MODEL = "Ltv/twitch/android/models/communitypoints/CommunityPointsModel;"
private const val CHAT_MODE = "Ltv/twitch/android/shared/one/chat/pub/ChatModeMetadata;"

internal object PointsButtonPresenterFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf(
        "processStateUpdate(Ltv/twitch/android/shared/community/points/presenters/CommunityPointsButtonStateProvider\$State;" +
            "Ltv/twitch/android/shared/community/points/presenters/CommunityPointsButtonStateProvider\$UpdateEvent;)" +
            "Ltv/twitch/android/core/mvp/presenter/StateAndAction;",
    ),
)

private fun pointsUpdateFingerprint(presenter: String) = Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(checkCast(POINTS_MODEL)),
    custom = { _, classDef -> classDef.fields.count { it.type == presenter } == 1 },
)

@Suppress("unused")
val autoClaimChannelPointsPatch = bytecodePatch(
    name = "Auto-claim channel points",
    description = "Automatically claims bonus channel point chests when they appear in chat.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        val presenter = PointsButtonPresenterFingerprint.method.definingClass
        val presenterClass = mutableClassDefBy(presenter)

        val actions = presenterClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.mapNotNull { field ->
            val type = classDefByOrNull(field.type)?.takeIf { AccessFlags.INTERFACE.isSet(it.accessFlags) }
                ?: return@mapNotNull null
            val claim = type.methods.singleOrNull { method ->
                method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", CHAT_MODE)
            } ?: return@mapNotNull null
            field to claim
        }
        val (actionField, claim) = actions.singleOrNull()
            ?: throw PatchException("Twitch: no unique channel points claim action")

        val getClaim = classDefBy(POINTS_MODEL).methods.singleOrNull {
            it.name == "getClaim" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Twitch: no channel points claim getter")
        val claimType = getClaim.returnType
        val claimId = classDefBy(claimType).fields.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/String;"
        } ?: throw PatchException("Twitch: no unique channel points claim ID")

        val helper = "ayufaAutoClaim"
        presenterClass.methods.add(
            ImmutableMethod(
                presenter,
                helper,
                listOf(
                    ImmutableMethodParameter(presenter, null, null),
                    ImmutableMethodParameter(POINTS_MODEL, null, null),
                ),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(4),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-virtual { p1 }, $POINTS_MODEL->getClaim()$claimType
                        move-result-object v0
                        if-eqz v0, :ayufa_done
                        iget-object v0, v0, $claimType->${claimId.name}:Ljava/lang/String;
                        invoke-static { v0 }, $TWITCH_FEATURES->autoClaimPoints(Ljava/lang/String;)Z
                        move-result v1
                        if-eqz v1, :ayufa_done
                        iget-object v1, p0, $presenter->${actionField.name}:${actionField.type}
                        const/4 p1, 0x0
                        invoke-interface { v1, v0, p1 }, ${actionField.type}->${claim.name}(Ljava/lang/String;$CHAT_MODE)V
                        :ayufa_done
                        return-void
                    """,
                )
            },
        )

        val update = pointsUpdateFingerprint(presenter).method
        val instructions = update.implementation!!.instructions.toList()
        val cast = instructions.indices.single {
            instructions[it].opcode == Opcode.CHECK_CAST &&
                ((instructions[it] as ReferenceInstruction).reference as TypeReference).type == POINTS_MODEL
        }
        val model = (instructions[cast] as OneRegisterInstruction).registerA
        var at = cast + 1
        if (((instructions[at] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getClass") at++
        val read = instructions[at]
        if (read.opcode != Opcode.IGET_OBJECT ||
            ((read as ReferenceInstruction).reference as FieldReference).definingClass != presenter
        ) {
            throw PatchException("Twitch: unexpected channel points update")
        }
        val presenterRegister = (read as TwoRegisterInstruction).registerB
        if (model > 15 || presenterRegister > 15) {
            throw PatchException("Twitch: channel points update registers out of range")
        }
        update.addInstructions(
            at,
            "invoke-static { v$presenterRegister, v$model }, $presenter->$helper($presenter$POINTS_MODEL)V",
        )
    }
}
