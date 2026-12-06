package app.southstar21.patches.youtubemusic.misc.litho

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val UPB_MESSAGE = "Lcom/google/android/libraries/elements/adl/UpbMessage;"

/**
 * The Elements converter that turns a component's server data into a Litho component, given
 * the component context, the conversion context (which holds the component's path) and the
 * element (its data).
 */
internal object ComponentCreateFingerprint : Fingerprint(
    returnType = "L",
    strings = listOf("Element missing correct type extension", "Element missing type"),
)

/** The empty Litho component's class: its private constructor names it. */
internal object EmptyComponentClassFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.CONSTRUCTOR),
    parameters = listOf(),
    strings = listOf("EmptyComponent"),
)

/** The empty component's builder, from the component context. */
internal object EmptyComponentBuilderFingerprint : Fingerprint(
    classFingerprint = EmptyComponentClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "L",
    parameters = listOf("L"),
)

/** An element's data, encoded to bytes by the native protobuf code. */
internal object ElementEncodeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "[B",
    parameters = listOf(),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == UPB_MESSAGE && reference.name == "jniEncode"
        } == true
    },
)
