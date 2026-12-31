/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val PATCH = "Square avatars"
internal const val AVATAR_SHAPE_HOOK = "$EXTENSION_PACKAGE/ui/SquareAvatars;->shape(Ljava/lang/Object;)Ljava/lang/Object;"

/** The frame behind a blog's big avatar, a kept name. Its one `(shape, I)V` draws the backing for a shape. */
internal const val AVATAR_BACKING = "Lcom/tumblr/ui/widget/AvatarBackingFrameLayout;"

/** Fresco's image view, a kept name, which the accessory layer over an avatar keeps. */
internal const val DRAWEE_VIEW = "Lcom/facebook/drawee/view/SimpleDraweeView;"

/** The `R$dimen` field of the corner radius Tumblr draws a square avatar with. */
internal const val AVATAR_CORNER = "avatar_corner_round"

/** The names Tumblr's shape enum gives its constants. `SquareAvatars` swaps CIRCLE for SQUARE by these. */
internal val AVATAR_SHAPE_NAMES = setOf("UNKNOWN", "CIRCLE", "SQUARE")

/** The avatar shape enum's type, and the three methods that take a shape for an avatar, each as its first parameter. */
internal class AvatarShapeSites(val shape: String, val methods: List<Method>)

/**
 * Tumblr draws an avatar in a shape from its own enum, a circle or a rounded square, and the post
 * header and the reblog trail ask for a circle whatever shape the blog picked. Three places take
 * that shape for an avatar: the avatar request builder's setter (read where the request rounds the
 * picture and where it gives the view its outline), the setter of the accessory layer drawn over an
 * avatar, and the frame behind a blog's big avatar. Each hands its shape to [AVATAR_SHAPE_HOOK]
 * first thing and keeps the answer, so while the switch is on a circle comes back as Tumblr's own
 * square, which it draws with rounded corners. A blog's theme, which Tumblr saves to the blog, is
 * never touched.
 *
 * In Tumblr 47.7.0.108 the enum is `ca1`, the builder `com.tumblr.util.a$b.c`, the layer `z81.i`
 * and the frame's method `AvatarBackingFrameLayout.a` (2026-12-30).
 */
@Suppress("unused")
val squareAvatarsPatch = bytecodePatch(
    name = PATCH,
    description = "Draws profile pictures as rounded squares instead of circles, the way older Tumblr versions did." +
        " Your blog's own avatar shape stays as you set it. Starts off. Turn it on in Tumblr settings > HushTumblr >" +
        " Interface.",
    default = true,
) {
    category("Appearance")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("squareAvatars")
        requireStatusMethod("avatarShapes")
        hookAvatarShapes(resolveAvatarShapes())
        enableCapability("avatarShapes")
        enableStatus("squareAvatars")
    }
}

internal fun BytecodePatchContext.resolveAvatarShapes(): AvatarShapeSites {
    requireExtensionHook(PATCH, AVATAR_SHAPE_HOOK)
    val backing = classDefByOrNull(AVATAR_BACKING)?.methods?.filter { method ->
        val types = method.parameterTypes.map(CharSequence::toString)
        !method.isStatic() && method.implementation != null && method.returnType == "V" && types.size == 2 &&
            types[1] == "I" && isAvatarShape(types[0])
    }.orEmpty().only(PATCH, "the avatar backing's shape method")
    val shape = backing.parameterTypes[0].toString()

    val builders = mutableListOf<Method>()
    val layers = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (method in owner.methods) {
            if (method.isStatic() || method.parameterTypes.map(CharSequence::toString) != listOf(shape)) continue
            val field = storedShape(owner, method, shape) ?: continue
            when {
                method.returnType in owner.interfaces && readsBeside(owner, field) -> builders += method
                method.returnType == owner.type && owner.fields.any { it.type == DRAWEE_VIEW } -> layers += method
            }
        }
    }
    val builder = builders.only(PATCH, "the avatar builder's shape setter")
    val layer = layers.only(PATCH, "the avatar accessory layer's shape setter")
    return AvatarShapeSites(shape, listOf(builder, layer, backing))
}

/** Puts the hook into all three, after checking each can take it, so a refusal leaves none of them changed. */
internal fun BytecodePatchContext.hookAvatarShapes(found: AvatarShapeSites) {
    val methods = found.methods.map { mutableOf(it) }
    for (method in methods) {
        requireShape(PATCH, !method.isJumpTarget(0), "Tumblr's code jumps back to the start of ${method.definingClass}->${method.name}")
        requireShape(PATCH, firstParameter(method) <= 15, "${method.definingClass}->${method.name} keeps its shape in a high register")
    }
    for (method in methods) {
        method.addInstructions(
            0,
            """
                invoke-static { p1 }, $AVATAR_SHAPE_HOOK
                move-result-object p1
                check-cast p1, ${found.shape}
            """,
        )
    }
}

/** Whether [type] is an enum whose static initializer names exactly [AVATAR_SHAPE_NAMES]. */
private fun BytecodePatchContext.isAvatarShape(type: String): Boolean {
    val enum = classDefByOrNull(type) ?: return false
    if (enum.superclass != "Ljava/lang/Enum;") return false
    return enum.methods.singleOrNull { it.name == "<clinit>" }?.strings() == AVATAR_SHAPE_NAMES
}

/**
 * The name of [owner]'s own field of [shape] that [method], at most four steps long, stores its one
 * parameter in right before it returns itself, or null for any other method.
 */
private fun storedShape(owner: ClassDef, method: Method, shape: String): String? {
    val body = method.instructionList()
    if (body.size !in 2..4) return null
    val self = firstParameter(method) - 1
    val store = body[body.size - 2]
    val back = body[body.size - 1]
    val field = store.fieldRef() ?: return null
    if (store.opcode != Opcode.IPUT_OBJECT || field.definingClass != owner.type || field.type != shape) return null
    store as TwoRegisterInstruction
    if (store.registerA != self + 1 || store.registerB != self) return null
    if (back.opcode != Opcode.RETURN_OBJECT || (back as OneRegisterInstruction).registerA != self) return null
    return field.name
}

/** Whether a method of [owner] reads its own field [name] beside the [AVATAR_CORNER] radius. */
private fun readsBeside(owner: ClassDef, name: String): Boolean = owner.methods.any { method ->
    val steps = method.instructionList()
    steps.any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.let { f -> f.definingClass == owner.type && f.name == name } == true } &&
        steps.any { it.opcode == Opcode.SGET && it.fieldRef()?.let { f -> f.name == AVATAR_CORNER && f.definingClass.endsWith("R\$dimen;") } == true }
}

/** The register of an instance method's first parameter. */
private fun firstParameter(method: Method): Int {
    val registers = method.implementation?.registerCount ?: return Int.MAX_VALUE
    val slots = method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    return registers - slots
}
