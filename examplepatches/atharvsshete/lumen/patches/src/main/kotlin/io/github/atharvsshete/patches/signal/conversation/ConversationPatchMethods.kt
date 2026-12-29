package io.github.atharvsshete.patches.signal.conversation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val MESSAGE_RECORD = "Lorg/thoughtcrime/securesms/database/model/MessageRecord;"
internal const val REACTION_RECORD = "Lorg/thoughtcrime/securesms/database/model/ReactionRecord;"
internal const val RECIPIENT = "Lorg/thoughtcrime/securesms/recipients/Recipient;"

internal fun MutableClass.addSmaliMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    accessFlags: Int,
    registerCount: Int,
    instructions: String,
): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            type,
            name,
            parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            accessFlags,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registerCount, emptyList(), emptyList(), emptyList())
        )
    )
    method.addInstructions(0, instructions)
    methods.add(method)
    return method
}
