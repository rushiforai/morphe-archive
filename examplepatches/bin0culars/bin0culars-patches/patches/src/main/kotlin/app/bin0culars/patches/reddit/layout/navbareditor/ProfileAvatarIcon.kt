package app.bin0culars.patches.reddit.layout.navbareditor

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_AVATAR_ICON_FACTORY_INTERFACE =
    "Lapp/bin0culars/extension/reddit/NavigationProfileButtonPatch\$AvatarIconFactory;"

private const val COMPOSABLE_LAMBDA_TYPE = "Landroidx/compose/runtime/internal/a;"

private val CONST_OPCODES = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

internal data class AvatarTargets(
    val iconField: Field,
    val avatarFactoryClass: MutableClass,
    val sessionModeField: FieldReference,
    val signedInMethod: MethodReference,
    val iconConstructor: MethodReference,
    val rememberMethod: MethodReference,
    val iconCase: Int,
    val rememberKey: Int,
    val constructorReturnVoidIndices: List<Pair<MutableMethod, Int>>,
)

private fun literalBefore(method: MutableMethod, index: Int): Int? =
    index.takeIf { it > 0 }
        ?.let { method.instructions.elementAtOrNull(it - 1) }
        ?.takeIf { it.opcode in CONST_OPCODES }
        ?.let { it as? NarrowLiteralInstruction }
        ?.narrowLiteral

private fun findConstructorReturnVoidIndices(
    avatarFactoryClass: MutableClass,
): List<Pair<MutableMethod, Int>>? =
    avatarFactoryClass.methods
        .filter { method -> method.name == "<init>" }
        .map { constructor ->
            val returnVoidIndex = constructor.instructions.indexOfLast { inst ->
                inst.opcode == Opcode.RETURN_VOID
            }
            if (returnVoidIndex < 0) {
                return null
            }
            constructor to returnVoidIndex
        }

internal fun resolveAvatarTargets(tabModelType: String, avatarIconMatch: Match): AvatarTargets? {
    val iconField = mutableClassDefBy(tabModelType).instanceFields
        .firstOrNull { field -> field.type == COMPOSABLE_LAMBDA_TYPE }
        ?: return null

    val sessionModeField = avatarIconMatch.instructionMatches[1].fieldReference
    val iconConstructorMatch = avatarIconMatch.instructionMatches[3]
    val rememberMatch = avatarIconMatch.instructionMatches[4]
    val iconCase = literalBefore(avatarIconMatch.method, iconConstructorMatch.index)
    val rememberKey = literalBefore(avatarIconMatch.method, rememberMatch.index)
    val avatarFactoryClass = mutableClassDefBy(sessionModeField.definingClass)
    val constructorReturnVoidIndices = findConstructorReturnVoidIndices(avatarFactoryClass)

    return if (iconCase != null && rememberKey != null && constructorReturnVoidIndices != null) {
        AvatarTargets(
            iconField = iconField,
            avatarFactoryClass = avatarFactoryClass,
            sessionModeField = sessionModeField,
            signedInMethod = avatarIconMatch.instructionMatches[2].methodReference,
            iconConstructor = iconConstructorMatch.methodReference,
            rememberMethod = rememberMatch.methodReference,
            iconCase = iconCase,
            rememberKey = rememberKey,
            constructorReturnVoidIndices = constructorReturnVoidIndices,
        )
    } else {
        null
    }
}

internal fun addAvatarIconFactory(targets: AvatarTargets) {
    targets.avatarFactoryClass.apply {
        ImmutableMethod(
            type,
            "bin0_createAvatarIcon",
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable().apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, ${targets.sessionModeField}
                    invoke-static { v0 }, ${targets.signedInMethod}
                    move-result v0
                    if-eqz v0, :signed_out
                    new-instance v0, ${targets.iconConstructor.definingClass}
                    const/4 v1, 0x0
                    const v2, ${targets.iconCase}
                    invoke-direct { v0, p0, v1, v2 }, ${targets.iconConstructor}
                    const v1, ${targets.rememberKey}
                    check-cast p1, ${targets.rememberMethod.parameterTypes[2]}
                    invoke-static { v1, v0, p1 }, ${targets.rememberMethod}
                    move-result-object v0
                    return-object v0
                    :signed_out
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }.also(methods::add)

        interfaces.add(EXTENSION_AVATAR_ICON_FACTORY_INTERFACE)

        targets.constructorReturnVoidIndices.forEach { (constructor, returnVoidIndex) ->
            constructor.addInstructions(
                returnVoidIndex,
                "invoke-static { p0 }, $EXTENSION_PROFILE_BUTTON_CLASS->setAvatarIconFactory(Ljava/lang/Object;)V",
            )
        }
    }
}
