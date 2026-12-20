package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_DROPS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val EVENTS = "Ltv/twitch/android/core/mvp/viewdelegate/EventDispatcher;"
private const val PRESENTER_BASE = "Ltv/twitch/android/core/mvp/presenter/RxPresenter;"

@Suppress("unused")
val autoClaimDropsPatch = bytecodePatch(
    name = "Auto-claim Drops",
    description = "Automatically claims eligible Drops from channel notifications.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        val presenter = Fingerprint(
            strings = listOf("translateChannelAvailableDropsResponse", "translateAvailableDrops"),
        ).classDef

        val claimable = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf("Claimable(dropObjectId=", ", dropInstanceId="),
        ).method
        val instanceId = printedArgument(claimable.implementation!!.instructions.toList(), "Claimable(dropObjectId=", 3)

        val claimEvent = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf("Claim(claimingState=", ", secondsPassedUntilClaim="),
        ).classDef
        val claimEventInit = claimEvent.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(claimable.definingClass, "I")
        } ?: throw PatchException("Twitch: drop claim event constructor changed")

        val presentation = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf("DropPresentation(change=", ", dropObject="),
        ).classDef
        val dropBase = classDefBy(claimable.definingClass).superclass
        val change = presentation.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == dropBase }
            ?: throw PatchException("Twitch: drop presentation has no single drop field")

        val handler = viewEventHandler(presenter, claimEvent.type)
        val (handlerType, handlerCase) = handler

        val stateFp = Fingerprint(
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;"),
            filters = listOf(
                checkCast(presenter.type),
                methodCall(name = "<init>", parameters = listOf(presentation.type, "Ljava/lang/String;", "Z")),
                methodCall(definingClass = PRESENTER_BASE, returnType = "V"),
            ),
        )
        stateFp.method.apply {
            val init = stateFp.instructionMatches[1].instruction as FiveRegisterInstruction
            val push = stateFp.instructionMatches[2]
            val pushed = push.instruction as FiveRegisterInstruction
            if (push.index != stateFp.instructionMatches[1].index + 1 ||
                pushed.registerCount != 2 || init.registerCount != 4 ||
                pushed.registerD != init.registerC
            ) {
                throw PatchException("Twitch: drops notification state flow changed")
            }
            val presenterReg = pushed.registerC
            val presentationReg = init.registerD
            addInstructions(
                push.index + 1,
                "invoke-static { v$presenterReg, v$presentationReg }, $TWITCH_DROPS->presented(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        replaceDropsStub(
            "claimableOf",
            """
                check-cast p0, ${presentation.type}
                iget-object p0, p0, ${presentation.type}->${change.name}:$dropBase
                instance-of v0, p0, ${claimable.definingClass}
                if-nez v0, :ayufa_claimable
                const/4 p0, 0x0
                :ayufa_claimable
                return-object p0
            """,
            locals = 1,
        )
        replaceDropsStub(
            "dropInstanceId",
            """
                check-cast p0, ${claimable.definingClass}
                iget-object p0, p0, $instanceId
                return-object p0
            """,
            locals = 0,
        )
        replaceDropsStub(
            "tapClaim",
            """
                new-instance v0, $handlerType
                const v1, $handlerCase
                check-cast p0, ${handler.owner}
                invoke-direct { v0, p0, v1 }, $handlerType-><init>(${handler.owner}I)V
                new-instance v1, ${claimEvent.type}
                const/4 v2, 0x0
                check-cast p1, ${claimable.definingClass}
                invoke-direct { v1, p1, v2 }, $claimEventInit
                invoke-virtual { v0, v1 }, $handlerType->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                return-void
            """,
            locals = 3,
        )
    }
}

private fun BytecodePatchContext.replaceDropsStub(name: String, smali: String, locals: Int) {
    val classDef = mutableClassDefBy(TWITCH_DROPS)
    val stub = classDef.methods.singleOrNull { it.name == name }
        ?: throw PatchException("Twitch: missing $name stub in TwitchDrops")
    val paramRegs = stub.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val replacement = ImmutableMethod(
        stub.definingClass,
        stub.name,
        stub.parameters,
        stub.returnType,
        stub.accessFlags,
        stub.annotations,
        stub.hiddenApiRestrictions,
        MutableMethodImplementation(locals + paramRegs),
    ).toMutable().apply {
        addInstructions(0, smali)
    }
    classDef.methods.remove(stub)
    classDef.methods.add(replacement)
}

private fun printedArgument(code: List<Instruction>, first: String, argument: Int): String {
    val constant = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == first }
    if (constant < 0) throw PatchException("Twitch: no \"$first\"")
    val register = (code[constant] as OneRegisterInstruction).registerA
    val call = code.drop(constant + 1).firstOrNull {
        it.opcode == Opcode.INVOKE_STATIC && (it as FiveRegisterInstruction).registerC == register
    } as? FiveRegisterInstruction ?: throw PatchException("Twitch: \"$first\" isn't built in one call")
    val target = listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)[argument]
    val read = code.subList(constant, code.indexOf(call as Instruction))
        .lastOrNull { it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerA == target }
        ?: throw PatchException("Twitch: argument $argument of \"$first\" isn't a field")
    return (read as ReferenceInstruction).reference.toString()
}

private data class DropEventHandler(val type: String, val case: Int, val owner: String)

private fun BytecodePatchContext.viewEventHandler(presenter: ClassDef, claimEvent: String): DropEventHandler {
    val found = presenter.methods.flatMap { method ->
        val code = method.implementation?.instructions?.toList() ?: return@flatMap emptyList()
        if (code.none {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == EVENTS && ref.parameterTypes.isEmpty()
                } == true
            }
        ) {
            return@flatMap emptyList()
        }
        code.indices.mapNotNull { i ->
            val init = code[i]
            val ref = (init as? ReferenceInstruction)?.reference as? MethodReference
            val parameters = ref?.parameterTypes?.map(CharSequence::toString)
            if (init.opcode != Opcode.INVOKE_DIRECT || ref?.name != "<init>" || parameters?.size != 2 || parameters[1] != "I" ||
                parameters[0] !in listOf("Ljava/lang/Object;", presenter.type)
            ) {
                return@mapNotNull null
            }
            val made = code.getOrNull(i - 2)
            val case = code.getOrNull(i - 1)
            if (made?.opcode != Opcode.NEW_INSTANCE ||
                ((made as ReferenceInstruction).reference as TypeReference).type != ref.definingClass ||
                case !is NarrowLiteralInstruction
            ) {
                return@mapNotNull null
            }
            DropEventHandler(ref.definingClass, case.narrowLiteral, parameters[0])
        }
    }.distinct()
    val claims = { handler: DropEventHandler ->
        classDefBy(handler.type).methods.any { method ->
            method.name == "invoke" && method.implementation?.instructions?.any {
                it.opcode == Opcode.INSTANCE_OF && ((it as ReferenceInstruction).reference as TypeReference).type == claimEvent
            } == true
        }
    }
    return (found.singleOrNull() ?: found.filter(claims).singleOrNull())
        ?: throw PatchException("Twitch: no single view-event handler in drops notification presenter")
}
