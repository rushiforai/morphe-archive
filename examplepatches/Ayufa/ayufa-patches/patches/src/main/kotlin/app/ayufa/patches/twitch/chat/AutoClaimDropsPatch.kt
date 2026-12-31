package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_DROPS
import app.ayufa.util.parameterTypeNames
import app.ayufa.util.smaliReference
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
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
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val EVENTS = "Ltv/twitch/android/core/mvp/viewdelegate/EventDispatcher;"
private const val PRESENTER_BASE = "Ltv/twitch/android/core/mvp/presenter/RxPresenter;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val SUBJECT = "Lio/reactivex/subjects/b;"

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

        val claimableMethod = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf("Claimable(dropObjectId=", ", dropInstanceId="),
        ).method
        val claimable = classDefBy(claimableMethod.definingClass)
        val instanceId = printedArgument(claimableMethod.implementation!!.instructions.toList(), "Claimable(dropObjectId=", 3)

        val claimEvent = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf("Claim(claimingState=", ", secondsPassedUntilClaim="),
        ).classDef
        val claimEventInit = claimEvent.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypeNames == listOf(claimable.type, "I")
        } ?: throw PatchException("Twitch: drop claim event constructor changed")

        val presentation = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf("DropPresentation(change=", ", dropObject="),
        ).classDef
        val dropBase = classDefBy(claimable.type).superclass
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
                instance-of v0, p0, ${claimable.type}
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
                check-cast p0, ${claimable.type}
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
                check-cast p1, ${claimable.type}
                invoke-direct { v1, p1, v2 }, $claimEventInit
                invoke-virtual { v0, v1 }, $handlerType->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                return-void
            """,
            locals = 3,
        )

        val campaignId = campaignIdField(claimableMethod, claimable.type)
        replaceDropsStub(
            "campaignIdOf",
            """
                check-cast p0, ${claimable.type}
                iget-object p0, p0, ${campaignId.smaliReference}
                return-object p0
            """,
            locals = 0,
        )

        val access = campaignLinkAccess(presenter, handlerType)
        val queryCtor = access.queryClass.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypeNames == listOf("Ljava/lang/String;")
        } ?: throw PatchException("Twitch: UserDropCampaignQuery constructor changed")
        replaceDropsStub(
            "graphqlOf",
            buildString {
                appendLine("iget-object v0, p0, ${access.repositoryField.smaliReference}")
                appendLine("check-cast v0, ${access.repositoryType}")
                access.steps.forEach { (_, field) -> appendLine("iget-object v0, v0, ${field.smaliReference}") }
                appendLine("return-object v0")
            },
            locals = 1,
        )
        replaceDropsStub(
            "campaignQuery",
            """
                check-cast p0, Ljava/lang/String;
                new-instance v0, ${access.queryClass.type}
                invoke-direct {v0, p0}, ${queryCtor.smaliReference}
                return-object v0
            """,
            locals = 1,
        )
        replaceDropsStub(
            "mapCampaignResponse",
            buildString {
                appendLine("check-cast p0, ${access.responseType}")
                access.responseSteps.forEachIndexed { index, (_, field) ->
                    appendLine("iget-object v0, ${if (index == 0) "p0" else "v0"}, ${field.smaliReference}")
                }
                appendLine("iget-boolean v0, v0, ${access.connectedField.smaliReference}")
                appendLine("invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;")
                appendLine("move-result-object v0")
                appendLine("return-object v0")
            },
            locals = 1,
        )
        replaceDropsStub(
            "campaignLinkFlow",
            """
                check-cast p0, ${access.graphqlMethod.parameterTypeNames[0]}
                check-cast p1, ${access.graphqlMethod.parameterTypeNames[1]}
                check-cast p2, ${access.graphqlMethod.parameterTypeNames[2]}
                move-object v0, p0
                move-object v1, p1
                move-object v2, p2
                const/4 v3, 0x0
                const/4 v4, 0x0
                const/16 v5, 0x3c
                invoke-static/range { v0 .. v5 }, ${access.graphqlMethod.smaliReference}
                move-result-object v0
                return-object v0
            """,
            locals = 6,
        )
        replaceDropsStub(
            "subscribeCampaignLink",
            """
                check-cast p0, ${access.subscribeMethod.parameterTypeNames[0]}
                check-cast p1, ${access.subscribeMethod.parameterTypeNames[1]}
                check-cast p2, ${access.subscribeMethod.parameterTypeNames[2]}
                invoke-static {p0, p1, p2}, ${access.subscribeMethod.smaliReference}
                return-void
            """,
            locals = 0,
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

private fun campaignIdField(claimableToString: Method, claimableType: String): FieldReference {
    val code = claimableToString.implementation!!.instructions.toList()
    val marker = code.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ", campaignId="
    }
    if (marker < 0) throw PatchException("Twitch: claimable drop has no campaign id")
    val read = code.drop(marker + 1).take(16).firstOrNull { instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@firstOrNull false
        val reference = (instruction as ReferenceInstruction).reference as? FieldReference ?: return@firstOrNull false
        reference.definingClass == claimableType
    } ?: throw PatchException("Twitch: claimable drop campaign id isn't a field")
    return (read as ReferenceInstruction).reference as FieldReference
}

private data class CampaignLinkAccess(
    val repositoryField: Field,
    val repositoryType: String,
    val steps: List<Pair<String, Field>>,
    val queryClass: ClassDef,
    val graphqlMethod: Method,
    val responseType: String,
    val responseSteps: List<Pair<String, Field>>,
    val connectedField: Field,
    val subscribeMethod: Method,
)

private fun BytecodePatchContext.campaignLinkAccess(presenter: ClassDef, handlerType: String): CampaignLinkAccess {
    val handler = classDefBy(handlerType)
    val casts = presenterCasts(presenter, handler)
    val repositoryField = presenter.fields.singleOrNull { field ->
        !AccessFlags.STATIC.isSet(field.accessFlags) && casts[field.name]?.let { type ->
            classDefBy(type).fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == SUBJECT }
        } == true
    } ?: throw PatchException("Twitch: no drops repository on the notification presenter")
    val repositoryType = casts.getValue(repositoryField.name)
    val repository = classDefBy(repositoryType)

    val queryClass = classDefByStrings("query UserDropCampaignQuery", StringComparisonType.CONTAINS).singleOrNull()
        ?: throw PatchException("Twitch: no single UserDropCampaignQuery")
    val queryInterface = queryClass.interfaces.singleOrNull()
        ?: throw PatchException("Twitch: UserDropCampaignQuery interface changed")

    val chains = repository.fields.filterNot { AccessFlags.STATIC.isSet(it.accessFlags) }.flatMap { first ->
        val firstClass = classDefByOrNull(first.type) ?: return@flatMap emptyList()
        firstClass.fields.filterNot { AccessFlags.STATIC.isSet(it.accessFlags) }.flatMap { second ->
            val secondClass = classDefByOrNull(second.type) ?: return@flatMap emptyList()
            secondClass.fields.filterNot { AccessFlags.STATIC.isSet(it.accessFlags) }.mapNotNull { third ->
                val thirdClass = classDefByOrNull(third.type) ?: return@mapNotNull null
                val method = thirdClass.methods.singleOrNull { candidate ->
                    AccessFlags.STATIC.isSet(candidate.accessFlags) &&
                        candidate.parameterTypeNames == listOf(thirdClass.type, queryInterface, FUNCTION1, "Z", "Z", "I")
                } ?: return@mapNotNull null
                GraphqlChain(
                    listOf(repositoryType to first, first.type to second, second.type to third),
                    thirdClass.type,
                    method,
                )
            }
        }
    }.distinctBy { it.graphqlType to it.method.name }
    val chain = chains.singleOrNull()
        ?: throw PatchException("Twitch: expected one drops GraphQL query helper, found ${chains.size}")

    val rxHelper = classDefBy("Ltv/twitch/android/util/RxHelperKt;")
    val subscribeMethod = rxHelper.methods.singleOrNull { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypeNames == listOf("Lio/reactivex/u;", FUNCTION1, FUNCTION1)
    } ?: throw PatchException("Twitch: RxHelperKt single subscriber changed")

    val selfClass = classDefByStrings("Self(isAccountConnected=", StringComparisonType.CONTAINS).singleOrNull()
        ?: throw PatchException("Twitch: no single drop campaign self model")
    val connectedField = selfClass.fields.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Z"
    } ?: throw PatchException("Twitch: drop campaign account link field changed")
    val responses = classDefByStrings("Data(currentUser=", StringComparisonType.CONTAINS).mapNotNull { dataClass ->
        val userField = dataClass.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) } ?: return@mapNotNull null
        val userClass = classDefByOrNull(userField.type) ?: return@mapNotNull null
        val campaignField = userClass.fields.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type != "Ljava/lang/String;"
        } ?: return@mapNotNull null
        val campaignClass = classDefByOrNull(campaignField.type) ?: return@mapNotNull null
        val fragmentField = campaignClass.fields.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type != "Ljava/lang/String;" && it.type != "Ljava/util/List;"
        } ?: return@mapNotNull null
        val fragmentClass = classDefByOrNull(fragmentField.type) ?: return@mapNotNull null
        val selfField = fragmentClass.fields.singleOrNull { it.type == selfClass.type } ?: return@mapNotNull null
        ResponseChain(
            dataClass.type,
            listOf(
                dataClass.type to userField,
                userField.type to campaignField,
                campaignField.type to fragmentField,
                fragmentField.type to selfField,
            ),
        )
    }
    val response = responses.singleOrNull()
        ?: throw PatchException("Twitch: expected one drop campaign response model, found ${responses.size}")

    return CampaignLinkAccess(
        repositoryField = repositoryField,
        repositoryType = repositoryType,
        steps = chain.steps,
        queryClass = queryClass,
        graphqlMethod = chain.method,
        responseType = response.type,
        responseSteps = response.steps,
        connectedField = connectedField,
        subscribeMethod = subscribeMethod,
    )
}

private data class ResponseChain(val type: String, val steps: List<Pair<String, Field>>)

private data class GraphqlChain(val steps: List<Pair<String, Field>>, val graphqlType: String, val method: Method)

private fun BytecodePatchContext.presenterCasts(presenter: ClassDef, handler: ClassDef): Map<String, String> {
    val casts = mutableMapOf<String, String>()
    for (method in handler.methods) {
        val code = method.implementation?.instructions?.toList() ?: continue
        for ((index, instruction) in code.withIndex()) {
            if (instruction.opcode != Opcode.IGET_OBJECT) continue
            val field = (instruction as ReferenceInstruction).reference as? FieldReference ?: continue
            if (field.definingClass != presenter.type) continue
            val register = (instruction as TwoRegisterInstruction).registerA
            val cast = code.drop(index + 1).take(8).firstOrNull {
                it.opcode == Opcode.CHECK_CAST && (it as? OneRegisterInstruction)?.registerA == register
            } as? ReferenceInstruction ?: continue
            casts[field.name] = (cast.reference as TypeReference).type
        }
    }
    return casts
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
