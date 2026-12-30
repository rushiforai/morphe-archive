/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.translation

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.Groups
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.group
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.toggle
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DM_UI_CHAT_PACKAGE = "Lcom/x/dm/ui/chat/"
private const val DM_CHAT_COMPOSABLES_PACKAGE = "Lcom/x/dm/chat/composables/"
private const val DM_COMPOSE_TEXT_PACKAGE = "Landroidx/compose/ui/text/"
private const val DM_TRANSLATOR_DESCRIPTOR =
    "Lapp/morphe/extension/newx/translation/DmTranslator;"
private const val DM_STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val DM_LIST_DESCRIPTOR = "Ljava/util/List;"
private const val DM_FUNCTION1_DESCRIPTOR = "Lkotlin/jvm/functions/Function1;"
private const val DM_MODIFIER_DESCRIPTOR = "Landroidx/compose/ui/Modifier;"
private const val DM_COMPOSER_DESCRIPTOR = "Landroidx/compose/runtime/Composer;"

private val DM_START_RESTART_OPCODES =
    setOf(
        Opcode.INVOKE_VIRTUAL,
        Opcode.INVOKE_VIRTUAL_RANGE,
        Opcode.INVOKE_INTERFACE,
        Opcode.INVOKE_INTERFACE_RANGE,
    )

@Suppress("unused")
val newXDmTranslationPatch =
    patch(
        name = "NewX: DM translator",
        description = "Automatically translates incoming Direct Messages using the configured NewX translator.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXTranslatorPatch, newXExtensionPatch)

        newXSettings {
            category(Categories.CONTENT) {
                group(Groups.TRANSLATION) {
                    toggle(
                        id = "newx.translation.dm_auto",
                        strings = settingStrings("piko_newx_translation_dm_auto"),
                        order = 398,
                        defaultValue = false,
                    )
                }
            }
        }

        execute {
            val dmTextMethod = resolveDmChatTextComposable()
            hookDmChatTextComposable(dmTextMethod)
        }
    }

private fun resolveDmChatTextComposable(): MutableMethod {
    val candidates =
        Fingerprint(
            definingClass = DM_UI_CHAT_PACKAGE,
            returnType = "V",
            custom = { method, _ ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
                val params = method.parameterTypes.map(CharSequence::toString)
                params.size >= 10 &&
                    params[0] == DM_STRING_DESCRIPTOR &&
                    params[1] == DM_FUNCTION1_DESCRIPTOR &&
                    params[2] == DM_LIST_DESCRIPTOR &&
                    params[3] == DM_MODIFIER_DESCRIPTOR &&
                    params.any { it.startsWith(DM_COMPOSE_TEXT_PACKAGE) } &&
                    params.contains(DM_COMPOSER_DESCRIPTOR)
            },
        ).scopedMatchAllOrNull().orEmpty()

    val narrowed =
        if (candidates.size > 1) {
            candidates.filter { candidate ->
                Fingerprint(
                    definingClass = DM_CHAT_COMPOSABLES_PACKAGE,
                    filters = listOf(methodCall(smali = candidate.originalMethod.toString())),
                ).scopedMatchAllOrNull().orEmpty().isNotEmpty()
            }.ifEmpty { candidates }
        } else {
            candidates
        }

    return requireExactlyOne("NewX DM chat text composable", narrowed).method
}

private fun hookDmChatTextComposable(method: MutableMethod) {
    val instructions = method.instructions.toList()
    val startRestartIndex = requireExactlyOne(
        "NewX DM chat text startRestartGroup call",
        instructions.withIndex().filter { (index, instruction) ->
            if (index > 40) return@filter false
            if (instruction.opcode !in DM_START_RESTART_OPCODES) return@filter false
            val ref = instruction.getReference<MethodReference>() ?: return@filter false
            ref.definingClass.startsWith("Landroidx/compose/runtime/") &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                (ref.returnType == ref.definingClass || ref.returnType == DM_COMPOSER_DESCRIPTOR)
        },
    ).index

    val hookIndex =
        if (instructions.getOrNull(startRestartIndex + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
            startRestartIndex + 2
        } else {
            startRestartIndex + 1
        }

    val textReg = method.dmParameterRegister(0)
    val entitiesReg = method.dmParameterRegister(2)

    method.insertHook(
        index = hookIndex,
        excludedRegisters = setOf(textReg, entitiesReg),
        relocateBranchTargets = true,
    ) {
        val originalTextScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        val translatedTextScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        val entitiesScratch = scratchRegister(RegisterLimit.FOUR_BIT)

        move(originalTextScratch, textReg, DM_STRING_DESCRIPTOR)
        invokeStatic(
            methodReference(
                "$DM_TRANSLATOR_DESCRIPTOR->translateDmText($DM_STRING_DESCRIPTOR)$DM_STRING_DESCRIPTOR",
            ),
            originalTextScratch,
        )
        moveResult(translatedTextScratch, DM_STRING_DESCRIPTOR)

        move(entitiesScratch, entitiesReg, DM_LIST_DESCRIPTOR)
        invokeStatic(
            methodReference(
                "$DM_TRANSLATOR_DESCRIPTOR->resolveDmEntities(" +
                    "$DM_STRING_DESCRIPTOR$DM_STRING_DESCRIPTOR$DM_LIST_DESCRIPTOR)$DM_LIST_DESCRIPTOR",
            ),
            originalTextScratch,
            translatedTextScratch,
            entitiesScratch,
        )
        moveResult(entitiesScratch, DM_LIST_DESCRIPTOR)

        move(textReg, translatedTextScratch, DM_STRING_DESCRIPTOR)
        move(entitiesReg, entitiesScratch, DM_LIST_DESCRIPTOR)
    }
}

private fun MutableMethod.dmParameterRegister(parameterIndex: Int): Int {
    val parameterStart = p0Register + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return parameterStart + parameterTypes.take(parameterIndex).sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }
}
