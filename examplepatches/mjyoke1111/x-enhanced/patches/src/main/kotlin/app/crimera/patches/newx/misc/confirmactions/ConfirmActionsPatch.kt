package app.crimera.patches.newx.misc.confirmactions

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.declaredParameterRegister
import app.crimera.patches.common.parameterDescriptors
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.models.ResolvedNewXInlineActionModels
import app.crimera.patches.newx.models.ResolvedNewXPostModels
import app.crimera.patches.newx.models.fieldForToStringLabel
import app.crimera.patches.newx.models.newXInlineActionModelResolutionPatch
import app.crimera.patches.newx.models.newXPostModelResolutionPatch
import app.crimera.patches.newx.models.requirePublicFields
import app.crimera.patches.newx.models.resolvedNewXInlineActionModels
import app.crimera.patches.newx.models.resolvedNewXPostModels
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.resolveNewXPostActionDispatch
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.toInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val ENUM_DESCRIPTOR = "Ljava/lang/Enum;"
private const val ACTIVITY_DESCRIPTOR = "Landroid/app/Activity;"
private const val KOTLIN_UNIT_DESCRIPTOR = "Lkotlin/Unit;"
private const val FUNCTION0_DESCRIPTOR = "Lkotlin/jvm/functions/Function0;"
private const val FUNCTION1_DESCRIPTOR = "Lkotlin/jvm/functions/Function1;"
private const val FUNCTION_REF_IMPL_DESCRIPTOR = "Lkotlin/jvm/internal/FunctionReferenceImpl;"
private const val INLINE_ACTION_BAR_SCOPE = "Lcom/x/inlineactionbar/"
private const val FRIENDSHIP_SCOPE = "Lcom/x/subsystem/friendship/"

private const val ACTION_CONFIRM_DIALOG_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/ActionConfirmDialog;"
private const val INTERCEPT_INLINE_EVENT_DESCRIPTOR =
    "$ACTION_CONFIRM_DIALOG_DESCRIPTOR->interceptInlineEvent($OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR)Z"
private const val INTERCEPT_REPOST_DESCRIPTOR =
    "$ACTION_CONFIRM_DIALOG_DESCRIPTOR->interceptRepost($OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR)Z"
private const val INTERCEPT_COMPOSE_FOLLOW_DESCRIPTOR =
    "$ACTION_CONFIRM_DIALOG_DESCRIPTOR->interceptComposeFollow($OBJECT_DESCRIPTOR)Z"
private const val INTERCEPT_DIRECT_FOLLOW_DESCRIPTOR =
    "$ACTION_CONFIRM_DIALOG_DESCRIPTOR->interceptDirectFollow($OBJECT_DESCRIPTOR$ACTIVITY_DESCRIPTOR$OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR)Z"
private const val ENUM_NAME_DESCRIPTOR = "$ENUM_DESCRIPTOR->name()$STRING_DESCRIPTOR"
private const val FUNCTION0_INVOKE_DESCRIPTOR = "$FUNCTION0_DESCRIPTOR->invoke()$OBJECT_DESCRIPTOR"
private const val FUNCTION1_INVOKE_DESCRIPTOR =
    "$FUNCTION1_DESCRIPTOR->invoke($OBJECT_DESCRIPTOR)$OBJECT_DESCRIPTOR"

private val STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

private object DidClickInlineActionEntryToStringFingerprint : Fingerprint(
    definingClass = INLINE_ACTION_BAR_SCOPE,
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("DidClickInlineActionEntry(inlineActionEntry=")),
)

private object InlineActionSinkInvokeFingerprint : Fingerprint(
    definingClass = INLINE_ACTION_BAR_SCOPE,
    name = "invoke",
    returnType = OBJECT_DESCRIPTOR,
    parameters = listOf(OBJECT_DESCRIPTOR),
    custom = { _, classDef ->
        classDef.superclass == FUNCTION_REF_IMPL_DESCRIPTOR
    },
)

private object FriendshipActionDispatchFingerprint : Fingerprint(
    definingClass = FRIENDSHIP_SCOPE,
    filters =
        listOf(
            string("unblock_dialog"),
            string("unfollow"),
            string("follow"),
        ),
)

@Suppress("unused")
val confirmNewXActionsPatch =
    patch(
        name = "NewX: Confirm before like, repost, or follow",
        description = "Shows a confirmation dialog before liking, reposting, or following.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(
            newXExtensionPatch,
            newXPostModelResolutionPatch,
            newXInlineActionModelResolutionPatch,
        )

        newXToggle(
            id = "newx.post_actions_media.confirm_like",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_confirm_like"),
            order = 232,
            defaultValue = false,
        )
        newXToggle(
            id = "newx.post_actions_media.confirm_repost",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_confirm_repost"),
            order = 234,
            defaultValue = false,
        )
        newXToggle(
            id = "newx.post_actions_media.confirm_follow",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_confirm_follow"),
            order = 236,
            defaultValue = false,
        )

        execute {
            val postModels = resolvedNewXPostModels()
            val inlineActionModels = resolvedNewXInlineActionModels()
            val dialogClass = mutableClassDefBy(ACTION_CONFIRM_DIALOG_DESCRIPTOR)

            patchLikeConfirmation(dialogClass, inlineActionModels)
            patchRepostConfirmation(dialogClass, postModels, inlineActionModels)
            patchFollowConfirmation(dialogClass)
        }
    }

private fun patchLikeConfirmation(
    dialogClass: MutableClass,
    inlineActionModels: ResolvedNewXInlineActionModels,
) {
    val didClickMatch =
        requireExactlyOne(
            "NewX DidClickInlineActionEntry toString()",
            DidClickInlineActionEntryToStringFingerprint.scopedMatchAll(),
        )
    val didClickEntryField =
        didClickMatch.originalMethod.fieldForToStringLabel(
            "DidClickInlineActionEntry(inlineActionEntry=",
        )
    if (didClickEntryField.type != inlineActionModels.inlineActionEntryDescriptor) {
        throw PatchException(
            "Expected DidClickInlineActionEntry entry field type ${inlineActionModels.inlineActionEntryDescriptor}, " +
                "got $didClickEntryField",
        )
    }

    mutableClassDefBy(didClickEntryField.definingClass).requirePublicFields(listOf(didClickEntryField))
    mutableClassDefBy(inlineActionModels.inlineActionEntryDescriptor)
        .requirePublicFields(listOf(inlineActionModels.inlineActionTypeField))

    val sinkMatch =
        requireExactlyOne(
            "NewX inline action event sink invoke(Object)",
            InlineActionSinkInvokeFingerprint.scopedMatchAll(),
        )
    val sinkMethod = sinkMatch.method
    val unitInstanceField = resolveUnitInstanceField(sinkMethod)

    patchClickedActionTypeNameBridge(
        dialogClass = dialogClass,
        didClickEntryField = didClickEntryField,
        inlineActionTypeField = inlineActionModels.inlineActionTypeField,
    )
    patchInvokeFunction1Bridge(dialogClass)

    val thisReg = sinkMethod.p0Register
    val eventReg = declaredParameterRegister(sinkMethod, 0)
    sinkMethod.insertHook(
        index = 0,
        relocateBranchTargets = false,
    ) {
        val interceptedReg = scratchRegister(RegisterLimit.BYTE)
        invokeStatic(methodReference(INTERCEPT_INLINE_EVENT_DESCRIPTOR), thisReg, eventReg)
        moveResult(interceptedReg, "Z")
        ifEqz(interceptedReg, Target.Original)
        sget(interceptedReg, unitInstanceField)
        returnObject(interceptedReg)
    }
}

private fun patchRepostConfirmation(
    dialogClass: MutableClass,
    postModels: ResolvedNewXPostModels,
    inlineActionModels: ResolvedNewXInlineActionModels,
) {
    val postActionDispatch = resolveNewXPostActionDispatch(
        postModels,
        inlineActionModels,
        "NewX postActionDispatch call",
    )
    val postActionRepoDescriptor =
        postActionDispatch.parameterTypes.map(CharSequence::toString).firstOrNull()
            ?: throw PatchException("NewX postActionDispatch has no parameters: $postActionDispatch")

    val repostMatch =
        requireExactlyOne(
            "NewX positive repost repository method",
            Fingerprint(
                definingClass = postActionRepoDescriptor,
                returnType = "V",
                filters = listOf(string("REPOST")),
                custom = { method, _ ->
                    val params = method.parameterDescriptors()
                    if (params.size != 2 || params[0] != postModels.contextualPostDescriptor) {
                        return@Fingerprint false
                    }
                    if (params.any { it == "J" || it == "D" }) return@Fingerprint false
                    val insns = method.implementation?.instructions ?: return@Fingerprint false
                    insns.any { insn ->
                        insn.opcode in STATIC_INVOKES &&
                            insn.getReference<MethodReference>()?.toString() == postActionDispatch.toString()
                    }
                },
            ).scopedMatchAll(),
        )
    val repostMethod = repostMatch.method
    ensurePublicMethod(repostMethod)
    val repostParams = repostMethod.parameterDescriptors()
    val thisReg = repostMethod.p0Register
    val postReg = declaredParameterRegister(repostMethod, 0)
    val metadataReg = declaredParameterRegister(repostMethod, 1)

    patchPerformRepostBridge(
        dialogClass = dialogClass,
        repostMethodRef = repostMatch.originalMethod,
        postDescriptor = repostParams[0],
        metadataDescriptor = repostParams[1],
    )

    repostMethod.insertHook(
        index = 0,
        relocateBranchTargets = false,
    ) {
        val interceptedReg = scratchRegister(RegisterLimit.BYTE)
        invokeStatic(methodReference(INTERCEPT_REPOST_DESCRIPTOR), thisReg, postReg, metadataReg)
        moveResult(interceptedReg, "Z")
        ifEqz(interceptedReg, Target.Original)
        returnVoid()
    }
}

private fun patchFollowConfirmation(dialogClass: MutableClass) {
    val friendshipDispatchMatch =
        requireExactlyOne(
            "NewX friendship action dispatch method",
            FriendshipActionDispatchFingerprint.scopedMatchAll(),
        )
    val handlerClass = friendshipDispatchMatch.classDef
    val handlerInterfaceDescriptor =
        requireExactlyOne(
            "NewX friendship handler interface on ${handlerClass.type}",
            handlerClass.interfaces.filter { it.startsWith(FRIENDSHIP_SCOPE) },
        )

    val directFollowMethod =
        requireExactlyOne(
            "NewX direct follow handler method on ${handlerClass.type}",
            handlerClass.methods.filter { method ->
                val params = method.parameterDescriptors()
                method.returnType == "V" &&
                    params.size == 4 &&
                    params[0] == ACTIVITY_DESCRIPTOR &&
                    params.none { it == "J" || it == "D" }
            },
        )
    ensurePublicMethod(directFollowMethod)
    val directParams = directFollowMethod.parameterDescriptors()
    val followButtonStateDescriptor = directParams[2]

    patchPerformDirectFollowBridge(
        dialogClass = dialogClass,
        directFollowRef = directFollowMethod,
        userIdDescriptor = directParams[1],
        followStateDescriptor = followButtonStateDescriptor,
        friendshipDescriptor = directParams[3],
    )

    val handlerThisReg = directFollowMethod.p0Register
    val activityReg = declaredParameterRegister(directFollowMethod, 0)
    val userIdReg = declaredParameterRegister(directFollowMethod, 1)
    val stateReg = declaredParameterRegister(directFollowMethod, 2)
    val friendshipReg = declaredParameterRegister(directFollowMethod, 3)

    directFollowMethod.insertHook(
        index = 0,
        relocateBranchTargets = false,
    ) {
        val interceptedReg = scratchRegister(RegisterLimit.BYTE)
        invokeStatic(
            methodReference(INTERCEPT_DIRECT_FOLLOW_DESCRIPTOR),
            handlerThisReg,
            activityReg,
            userIdReg,
            stateReg,
            friendshipReg,
        )
        moveResult(interceptedReg, "Z")
        ifEqz(interceptedReg, Target.Original)
        returnVoid()
    }

    val composeFollowMatch =
        requireExactlyOne(
            "NewX Compose FollowButton click lambda",
            Fingerprint(
                definingClass = FRIENDSHIP_SCOPE,
                name = "invoke",
                returnType = OBJECT_DESCRIPTOR,
                parameters = emptyList(),
                custom = { _, classDef ->
                    val fieldTypes = classDef.instanceFields.map { it.type }
                    followButtonStateDescriptor in fieldTypes &&
                        handlerInterfaceDescriptor in fieldTypes
                },
            ).scopedMatchAll(),
        )
    val composeFollowClass = composeFollowMatch.classDef
    val composeFollowMethod = composeFollowMatch.method
    val composeStateField =
        requireExactlyOne(
            "NewX Compose FollowButton state field on ${composeFollowClass.type}",
            composeFollowClass.instanceFields.filter { it.type == followButtonStateDescriptor },
        )
    composeFollowClass.requirePublicFields(listOf(composeStateField))
    val unitInstanceField = resolveUnitInstanceField(composeFollowMethod)

    patchComposeFollowStateNameBridge(dialogClass, composeStateField)
    patchInvokeFunction0Bridge(dialogClass)

    val lambdaThisReg = composeFollowMethod.p0Register
    composeFollowMethod.insertHook(
        index = 0,
        relocateBranchTargets = false,
    ) {
        val interceptedReg = scratchRegister(RegisterLimit.BYTE)
        invokeStatic(methodReference(INTERCEPT_COMPOSE_FOLLOW_DESCRIPTOR), lambdaThisReg)
        moveResult(interceptedReg, "Z")
        ifEqz(interceptedReg, Target.Original)
        sget(interceptedReg, unitInstanceField)
        returnObject(interceptedReg)
    }
}

private fun resolveUnitInstanceField(method: MutableMethod): FieldReference {
    val unitFields =
        method.instructions
            .mapNotNull { instruction ->
                if (instruction.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
                val field = instruction.getReference<FieldReference>() ?: return@mapNotNull null
                if (field.definingClass == KOTLIN_UNIT_DESCRIPTOR && field.type == KOTLIN_UNIT_DESCRIPTOR) {
                    field
                } else {
                    null
                }
            }.distinctBy(FieldReference::toString)
    return requireExactlyOne("Kotlin Unit singleton field in $method", unitFields)
}

private fun ensurePublicMethod(method: MutableMethod) {
    if (!AccessFlags.PUBLIC.isSet(method.accessFlags)) {
        method.accessFlags =
            (method.accessFlags and AccessFlags.PRIVATE.value.inv() and AccessFlags.PROTECTED.value.inv()) or
                AccessFlags.PUBLIC.value
    }
}

private fun patchClickedActionTypeNameBridge(
    dialogClass: MutableClass,
    didClickEntryField: FieldReference,
    inlineActionTypeField: FieldReference,
) {
    val bridge =
        replaceBridgeMethod(
            owner = dialogClass,
            name = "clickedActionTypeNameOf",
            parameters = listOf(OBJECT_DESCRIPTOR),
            returnType = STRING_DESCRIPTOR,
            minLocals = 2,
        )
    val eventReg = bridge.p0Register
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        constInt(0, 0)
        instanceOf(1, eventReg, didClickEntryField.definingClass)
        ifEqz(1, Target.Local("ret_null"))
        move(1, eventReg, OBJECT_DESCRIPTOR)
        checkCast(1, didClickEntryField.definingClass)
        iget(1, 1, didClickEntryField)
        ifEqz(1, Target.Local("ret_null"))
        iget(1, 1, inlineActionTypeField)
        ifEqz(1, Target.Local("ret_null"))
        invokeVirtual(methodReference(ENUM_NAME_DESCRIPTOR), 1)
        moveResult(0, STRING_DESCRIPTOR)
        label("ret_null")
        returnObject(0)
    }
}

private fun patchInvokeFunction1Bridge(dialogClass: MutableClass) {
    val bridge =
        replaceBridgeMethod(
            owner = dialogClass,
            name = "invokeFunction1",
            parameters = listOf(OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR),
            returnType = "V",
            minLocals = 1,
        )
    val sinkReg = bridge.p0Register
    val eventReg = bridge.p0Register + 1
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        move(0, sinkReg, OBJECT_DESCRIPTOR)
        checkCast(0, FUNCTION1_DESCRIPTOR)
        invokeInterface(methodReference(FUNCTION1_INVOKE_DESCRIPTOR), 0, eventReg)
        returnVoid()
    }
}

private fun patchPerformRepostBridge(
    dialogClass: MutableClass,
    repostMethodRef: MethodReference,
    postDescriptor: String,
    metadataDescriptor: String,
) {
    val bridge =
        replaceBridgeMethod(
            owner = dialogClass,
            name = "performRepost",
            parameters = listOf(OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR),
            returnType = "V",
            minLocals = 3,
        )
    val repoParam = bridge.p0Register
    val postParam = bridge.p0Register + 1
    val metaParam = bridge.p0Register + 2
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        move(0, repoParam, OBJECT_DESCRIPTOR)
        checkCast(0, repostMethodRef.definingClass)
        move(1, postParam, OBJECT_DESCRIPTOR)
        checkCast(1, postDescriptor)
        move(2, metaParam, OBJECT_DESCRIPTOR)
        checkCast(2, metadataDescriptor)
        invokeVirtual(repostMethodRef, 0, 1, 2)
        returnVoid()
    }
}

private fun patchComposeFollowStateNameBridge(
    dialogClass: MutableClass,
    followStateField: FieldReference,
) {
    val bridge =
        replaceBridgeMethod(
            owner = dialogClass,
            name = "composeFollowStateNameOf",
            parameters = listOf(OBJECT_DESCRIPTOR),
            returnType = STRING_DESCRIPTOR,
            minLocals = 2,
        )
    val lambdaReg = bridge.p0Register
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        constInt(0, 0)
        ifEqz(lambdaReg, Target.Local("ret_null"))
        move(1, lambdaReg, OBJECT_DESCRIPTOR)
        checkCast(1, followStateField.definingClass)
        iget(1, 1, followStateField)
        ifEqz(1, Target.Local("ret_null"))
        invokeVirtual(methodReference(ENUM_NAME_DESCRIPTOR), 1)
        moveResult(0, STRING_DESCRIPTOR)
        label("ret_null")
        returnObject(0)
    }
}

private fun patchInvokeFunction0Bridge(dialogClass: MutableClass) {
    val bridge =
        replaceBridgeMethod(
            owner = dialogClass,
            name = "invokeFunction0",
            parameters = listOf(OBJECT_DESCRIPTOR),
            returnType = "V",
            minLocals = 1,
        )
    val fnReg = bridge.p0Register
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        move(0, fnReg, OBJECT_DESCRIPTOR)
        checkCast(0, FUNCTION0_DESCRIPTOR)
        invokeInterface(methodReference(FUNCTION0_INVOKE_DESCRIPTOR), 0)
        returnVoid()
    }
}

private fun patchPerformDirectFollowBridge(
    dialogClass: MutableClass,
    directFollowRef: MethodReference,
    userIdDescriptor: String,
    followStateDescriptor: String,
    friendshipDescriptor: String,
) {
    val bridge =
        replaceBridgeMethod(
            owner = dialogClass,
            name = "performDirectFollow",
            parameters =
                listOf(
                    OBJECT_DESCRIPTOR,
                    ACTIVITY_DESCRIPTOR,
                    OBJECT_DESCRIPTOR,
                    OBJECT_DESCRIPTOR,
                    OBJECT_DESCRIPTOR,
                ),
            returnType = "V",
            minLocals = 5,
        )
    val handlerParam = bridge.p0Register
    val activityParam = bridge.p0Register + 1
    val userIdParam = bridge.p0Register + 2
    val stateParam = bridge.p0Register + 3
    val friendshipParam = bridge.p0Register + 4
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        move(0, handlerParam, OBJECT_DESCRIPTOR)
        checkCast(0, directFollowRef.definingClass)
        move(1, activityParam, ACTIVITY_DESCRIPTOR)
        move(2, userIdParam, OBJECT_DESCRIPTOR)
        checkCast(2, userIdDescriptor)
        move(3, stateParam, OBJECT_DESCRIPTOR)
        checkCast(3, followStateDescriptor)
        move(4, friendshipParam, OBJECT_DESCRIPTOR)
        checkCast(4, friendshipDescriptor)
        invokeVirtual(directFollowRef, 0, 1, 2, 3, 4)
        returnVoid()
    }
}

private fun replaceBridgeMethod(
    owner: MutableClass,
    name: String,
    parameters: List<String>,
    returnType: String,
    minLocals: Int,
): MutableMethod {
    val placeholder =
        requireExactlyOne(
            "NewX ActionConfirmDialog.$name placeholder",
            owner.methods.filter { method ->
                method.name == name &&
                    method.parameterDescriptors() == parameters &&
                    method.returnType == returnType
            },
        )
    val registerCount = minLocals + parameters.size
    val implementation =
        MethodImplementationBuilder(registerCount).apply {
            addInstruction("return-void".toInstruction())
        }.methodImplementation
    val bridge =
        MutableMethod(
            ImmutableMethod(
                owner.type,
                name,
                parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
                returnType,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                implementation,
            ),
        )
    val bridgeImpl =
        bridge.implementation
            ?: throw PatchException("NewX ActionConfirmDialog.$name bridge has no implementation")
    bridgeImpl.removeInstruction(bridgeImpl.instructions.lastIndex)
    owner.methods.remove(placeholder)
    owner.methods.add(bridge)
    return bridge
}
