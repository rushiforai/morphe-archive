/*
 * Copyright (C) 2026 rex <https://github.com/xboyrex/rex-ig-lite>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.patches.instagram.watchhistory

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.getReference
import app.morphe.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val INTEGER_DESCRIPTOR = "Ljava/lang/Integer;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val VIEW_DESCRIPTOR = "Landroid/view/View;"
private const val MEDIA_DESCRIPTOR = "Lcom/instagram/feed/media/Media;"

/** The UFI renderer selector is only overridden for the main feed module. */
private const val MAIN_FEED_MODULE = "feed_timeline"
private const val LITHO_UFI_VARIANT = "litho"
private const val VIEW_UFI_VARIANT = "view"

/**
 * Finds the feed row view holder through the `row_feed_button_save` literal, finds the method that binds
 * it to its row state, and hands the row's `Media` to [recordMethod] (a static `(Object)V`) every time
 * a row is bound. Ads reach the same binder; the extension drops them.
 */
context(patchContext: BytecodePatchContext)
internal fun hookFeedMediaBind(saveButtonId: Long, recordMethod: String) {
    val holderMatch = Fingerprint(
        name = "<init>",
        returnType = "V",
        parameters = listOf(VIEW_DESCRIPTOR),
        filters = listOf(literal(saveButtonId)),
    ).matchSingle()
    val holderClass = holderMatch.classDef
    val holderType = holderClass.type

    val stateType = requireOne(
        "feed UFI state type of $holderType",
        holderClass.fields
            .map { it.type }
            .filter { type ->
                patchContext.classDefByOrNull(type)?.fields?.count { it.type == MEDIA_DESCRIPTOR } == 1
            }.distinct(),
    )
    val stateClass = patchContext.classDefBy(stateType)
    val mediaField = requireOne("Media field of $stateType", stateClass.fields.filter { it.type == MEDIA_DESCRIPTOR })

    val bindCandidates = mutableListOf<MethodReference>()
    patchContext.classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val parameters = method.parameterTypes.map { it.toString() }
            if (method.returnType == "V" && holderType in parameters && stateType in parameters) {
                bindCandidates.add(method)
            }
        }
    }
    val bindReference = requireOne("feed UFI bind method", bindCandidates)
    val bindClass = patchContext.mutableClassDefBy(bindReference.definingClass)
    val bind = bindClass.methods.first {
        it.name == bindReference.name && it.returnType == bindReference.returnType &&
            it.parameterTypes.map { p -> p.toString() } == bindReference.parameterTypes.map { p -> p.toString() }
    }

    val stateRegister = bind.parameterRegister(stateType)
    val (media, state) = bind.reserveFreeRegisters(0, 2, maximum = 15)

    // 4-bit `iget` cannot address the argument registers of a method with many locals, so the state is
    // moved into a low scratch register first.
    bind.addInstructions(
        0,
        """
            ${moveObject(state, stateRegister)}
            iget-object v$media, v$state, $mediaField
            invoke-static {v$media}, $recordMethod
        """.trimIndent(),
    )
}

/**
 * Only the view UFI renderer creates the holder [hookFeedMediaBind] hooks, so the main feed is pinned to
 * it; other modules keep the original selector result. 439 has a static and an instance selector, and
 * both are pinned.
 */
context(patchContext: BytecodePatchContext)
internal fun pinMainFeedToViewUfi() {
    val selectors = Fingerprint(
        returnType = INTEGER_DESCRIPTOR,
        strings = listOf(MAIN_FEED_MODULE, LITHO_UFI_VARIANT, VIEW_UFI_VARIANT),
    ).matchAll(1..2)

    // The selector returns the static `Integer` that follows the "view" string constant.
    val viewVariantField = requireOne(
        "view UFI variant field",
        selectors
            .map { selector ->
                val instructions = selector.method.implementation?.instructions.orEmpty()
                val viewStringIndex =
                    instructions.indexOfFirst { it.getReference<StringReference>()?.string == VIEW_UFI_VARIANT }
                if (viewStringIndex < 0) throw PatchException("No \"$VIEW_UFI_VARIANT\" case in ${selector.method}")
                requireOne(
                    "view UFI variant field of ${selector.method}",
                    instructions
                        .drop(viewStringIndex + 1)
                        .take(8)
                        .mapNotNull { instruction ->
                            if (instruction.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
                            instruction.getReference<FieldReference>()?.takeIf { it.type == INTEGER_DESCRIPTOR }
                        }.distinctBy { it.toString() },
                )
            }.distinctBy { it.toString() },
    )

    selectors.forEach { selector ->
        val method = selector.method
        val moduleRegister = method.parameterRegister(STRING_DESCRIPTOR)
        val (expected, module) = method.reserveFreeRegisters(0, 2, maximum = 15)

        method.addInstructionsWithLabels(
            0,
            """
                const-string v$expected, "$MAIN_FEED_MODULE"
                ${moveObject(module, moduleRegister)}
                invoke-virtual {v$expected, v$module}, $STRING_DESCRIPTOR->equals($OBJECT_DESCRIPTOR)Z
                move-result v$expected
                if-eqz v$expected, :original
                sget-object v$expected, $viewVariantField
                return-object v$expected
            """.trimIndent(),
            ExternalLabel("original", method.getInstruction(0)),
        )
    }
}
