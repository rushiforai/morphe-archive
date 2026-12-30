package app.crimera.patches.newx.misc.navbar

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireAtMostOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.newx.misc.inlineactions.provesParameterValue
import app.crimera.patches.settings.SettingsRegistrationState
import app.crimera.patches.newx.settings.resolveDrawableIconConstructor
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val DEVICE_FOLLOW_ICON = "ic_vector_notifications_following"
private const val DEVICE_FOLLOW_PATH = "/2/notifications/device_follow.json"
private const val REPLACEMENT = "Lapp/morphe/extension/newx/misc/NavBarReplacement;"
private const val CATALOG = "Lapp/morphe/extension/newx/misc/NavBarCatalog;"

private data class DeviceFollowRoute(
    val constructor: MethodReference,
    val allNotifications: FieldReference,
    val navigate: MethodReference,
)

private data class NavigatorCapture(
    val constructor: MutableMethod,
    val insertionIndex: Int,
    val receiverRegister: Int,
    val navigatorRegister: Int,
)

internal fun installDeviceFollowPostsDestination(
    tabChanges: List<MutableMethod>,
    icon: FieldReference,
    drawableId: Int,
) {
    val route = resolveDeviceFollowRoute() ?: return
    val navigatorType = route.navigate.definingClass
    val owners = tabChanges.groupBy { it.definingClass }
    val captures = owners.keys.associateWith { resolveNavigatorCapture(it, navigatorType) ?: return }
    val bellDrawable = if (hasResourceId(ResourceType.DRAWABLE, DEVICE_FOLLOW_ICON)) {
        resourceId(ResourceType.DRAWABLE, DEVICE_FOLLOW_ICON).toInt()
    } else drawableId
    val bellIconConstructor = if (bellDrawable != drawableId) resolveDrawableIconConstructor(icon.type) else null

    for ((owner, methods) in owners) {
        val capture = captures.getValue(owner)
        val navigator = ImmutableField(
            owner, "pikoDeviceFollowNavigator", navigatorType,
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value or AccessFlags.SYNTHETIC.value,
            null, emptySet(), emptySet(),
        ).toMutable()
        mutableClassDefBy(owner).fields.add(navigator)
        capture.constructor.insertHook(
            index = capture.insertionIndex,
            relocateBranchTargets = false,
        ) {
            val receiver = scratchRegister(RegisterLimit.FOUR_BIT)
            val value = scratchRegister(RegisterLimit.FOUR_BIT)
            move(receiver, capture.receiverRegister, owner)
            move(value, capture.navigatorRegister, navigatorType)
            iput(value, receiver, navigator)
        }
        methods.forEach { it.injectDeviceFollowOpen(route, navigator) }
    }

    SettingsRegistrationState.inject {
        constInt(1, bellDrawable)
        if (bellIconConstructor == null) {
            sget(0, icon)
        } else {
            newInstance(0, icon.type)
            invokeDirect(bellIconConstructor, 0, 1)
        }
        invokeStatic(methodReference("$CATALOG->registerDeviceFollowPosts(Ljava/lang/Object;I)V"), 0, 1)
    }
}

/** Resolves the native ALL variant by tracing the notification path to its route and dispatch. */
private fun resolveDeviceFollowRoute(): DeviceFollowRoute? {
    val matches = Fingerprint(
        definingClass = "Lcom/x/navigation/",
        filters = listOf(string(DEVICE_FOLLOW_PATH)),
    ).scopedMatchAllOrNull().orEmpty()
    val method = requireAtMostOne("NewX device follow route method", matches)?.originalMethod ?: return null
    val code = method.implementation?.instructions?.toList() ?: return null
    val anchor = requireAtMostOne(
        "NewX device follow path string",
        code.indices.filter {
            code[it].getReference<StringReference>()?.string == DEVICE_FOLLOW_PATH
        },
    ) ?: return null
    if (code.getOrNull(anchor + 3)?.opcode != Opcode.IF_EQZ) return null
    val allocation = code.getOrNull(anchor + 4)?.takeIf { it.opcode == Opcode.NEW_INSTANCE } ?: return null
    val all = code.getOrNull(anchor + 5)?.takeIf { it.opcode == Opcode.SGET_OBJECT } ?: return null
    val create = code.getOrNull(anchor + 6)?.takeIf { it.opcode == Opcode.INVOKE_DIRECT } ?: return null
    val dispatch = code.getOrNull(anchor + 7)?.takeIf { it.opcode == Opcode.INVOKE_INTERFACE } ?: return null
    val routeType = allocation.getReference<TypeReference>()?.type ?: return null
    val allField = all.getReference<FieldReference>()?.takeIf { it.name == "ALL" } ?: return null
    val constructor = create.getReference<MethodReference>() ?: return null
    val navigate = dispatch.getReference<MethodReference>() ?: return null

    if (constructor.name != "<init>" || constructor.definingClass != routeType ||
        constructor.parameterTypes.map(CharSequence::toString) != listOf(allField.type) ||
        navigate.returnType != "V" || navigate.parameterTypes.size != 2 || navigate.parameterTypes[1] != "Z"
    ) return null

    val routeRegister = (allocation as? OneRegisterInstruction)?.registerA ?: return null
    val allRegister = (all as? OneRegisterInstruction)?.registerA ?: return null
    if (create.registersUsed != listOf(routeRegister, allRegister) ||
        dispatch.registersUsed.getOrNull(1) != routeRegister
    ) return null
    return DeviceFollowRoute(constructor, allField, navigate)
}

/** Captures the navigator passed by X to the same component that owns the bottom tab click. */
private fun resolveNavigatorCapture(owner: String, navigatorType: String): NavigatorCapture? {
    val component = mutableClassDefBy(owner)
    val constructor = requireAtMostOne(
        "NewX device follow navigator constructor",
        component.methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.count { it == navigatorType } == 1
        },
    ) ?: return null
    val precedingParams = constructor.parameterTypes.takeWhile { it != navigatorType }
    val navigator = constructor.p0Register + 1 + precedingParams.sumOf { type ->
        if (type == "J" || type == "D") 2 else 1
    }
    val code = constructor.instructions
    val superCall = code.withIndex().singleOrNull { (index, instruction) ->
        val reference = instruction.getReference<MethodReference>()
        if (instruction.opcode != Opcode.INVOKE_DIRECT && instruction.opcode != Opcode.INVOKE_DIRECT_RANGE) {
            return@singleOrNull false
        }
        if (reference?.name != "<init>" || reference.definingClass != component.superclass) {
            return@singleOrNull false
        }
        // R8 may inline other object constructions into this method. Only the superclass call
        // whose receiver is this component marks the point where the new field can be assigned.
        val receiver = instruction.registersUsed.firstOrNull() ?: return@singleOrNull false
        constructor.provesParameterValue(index, receiver, constructor.p0Register)
    } ?: return null
    if (code.take(superCall.index + 1).any { navigator in it.registersUsed }) return null
    val receiver = superCall.value.registersUsed.firstOrNull() ?: return null
    return NavigatorCapture(constructor, superCall.index + 1, receiver, navigator)
}

private fun MutableMethod.injectDeviceFollowOpen(route: DeviceFollowRoute, navigator: FieldReference) {
    val receiver = p0Register
    insertHook(index = 0, relocateBranchTargets = false) {
        val target = scratchRegister(RegisterLimit.FOUR_BIT)
        val destination = scratchRegister(RegisterLimit.FOUR_BIT)
        val argument = scratchRegister(RegisterLimit.FOUR_BIT)
        invokeStatic(methodReference("$REPLACEMENT->opensDeviceFollowPosts(Ljava/lang/Object;)Z"), receiver + 1)
        moveResult(target, "Z")
        ifEqz(target, Target.Original)
        move(target, receiver, definingClass)
        iget(target, target, navigator)
        ifEqz(target, Target.Original)
        newInstance(destination, route.constructor.definingClass)
        sget(argument, route.allNotifications)
        invokeDirect(route.constructor, destination, argument)
        constInt(argument, 0)
        invokeInterface(route.navigate, target, destination, argument)
        returnVoid()
    }
}
