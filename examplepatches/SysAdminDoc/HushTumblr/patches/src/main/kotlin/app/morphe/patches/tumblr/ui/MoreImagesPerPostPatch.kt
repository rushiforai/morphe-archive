/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "More images per post"
internal const val IMAGE_LIMIT_HOOK = "$EXTENSION_PACKAGE/ui/MoreImages;->imageBlocks(I)I"
internal const val UPLOAD_SPLIT_HOOK = "$EXTENSION_PACKAGE/ui/UploadSplitter;->install(Lokhttp3/OkHttpClient\$Builder;)V"
internal const val CLIENT_BUILDER = "Lokhttp3/OkHttpClient\$Builder;"
private const val OKHTTP = "Lokhttp3/"

/** The message Tumblr shows at the image limit. R8 keeps the resource class, so its name is the anchor. */
internal const val IMAGE_LIMIT_MESSAGE = "canvas_image_blocks_limit"
internal const val TUMBLR_ARRAYS = "Lcom/tumblr/R\$array;"
internal const val SHARE_ACTIVITY = "Lcom/tumblr/creation/receiver/ShareActivity;"
private const val SHARED_LIST = "getParcelableArrayListExtra"

/**
 * Where each limit is raised: before the editor's image limit is built, with the stock number put
 * back in its register once that limit is stored, and before the share screen reads its cap.
 */
internal class ImageLimitPlan(
    val limits: MutableMethod,
    /** The call that builds the image limit: the hook goes in right before it. */
    val buildAt: Int,
    val limitRegister: Int,
    val stock: Int,
    /** Right after the image limit is stored, where the register gets its stock number back. */
    val storedAt: Int,
    val share: MutableMethod,
    /** The share screen's read of the images it was handed: its cap is raised right before it. */
    val readAt: Int,
    val capRegister: Int,
)

/**
 * Tumblr's post editor builds its block limits once (`tn3.<clinit>` in 47.4.1.100): 1000 blocks of
 * any kind, 1000 text blocks, 10 images, 10 links, 10 videos, and so on, each with the message shown
 * at its limit. The image limit's number goes through the extension on its way into its constructor,
 * and the same register then gets 10 back for the link, video and audio limits after it. Adding
 * images, GIFs and camera shots all check this limit, and the gallery picker is told how many are
 * left from it.
 *
 * Sharing several images into Tumblr from another app (`ShareActivity`) cuts the list at its own 10,
 * with the same message. That cap goes through the extension too, on the images-only path. A mixed
 * share of images and videos keeps Tumblr's 10, since its videos are counted against it too.
 *
 * Tumblr's API takes at most 20 new images in one save, so the extension's upload splitter goes in
 * front of every OkHttp client the app builds and sends a save with more in turns.
 */
@Suppress("unused")
val moreImagesPerPostPatch = bytecodePatch(
    name = PATCH,
    description = "Lets you add up to 30 images to a post, as Tumblr's website does, instead of 10." +
        " A post with more than 20 goes up in two saves, since Tumblr takes 20 new images at a time." +
        " Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. Tumblr can see this one.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())
    execute {
        requireStatusMethod("moreImagesPerPost")
        requireStatusMethod("imageLimit")
        val plan = resolveImageLimits()
        val clientBuild = resolveUploadSplit()
        val limit = plan.limitRegister
        // The later insert first, so the earlier index still points where it did.
        plan.limits.addInstructions(plan.storedAt, "const v$limit, ${plan.stock}")
        plan.limits.addInstructions(plan.buildAt, "invoke-static { v$limit }, $IMAGE_LIMIT_HOOK\nmove-result v$limit")
        val cap = plan.capRegister
        plan.share.addInstructions(plan.readAt, "invoke-static { v$cap }, $IMAGE_LIMIT_HOOK\nmove-result v$cap")
        clientBuild.addInstructions(0, "invoke-static { p0 }, $UPLOAD_SPLIT_HOOK")
        enableCapability("imageLimit")
        enableStatus("moreImagesPerPost")
    }
}

private fun Instruction.readsImageLimitMessage(): Boolean =
    opcode == Opcode.SGET && fieldRef()?.let { it.definingClass == TUMBLR_ARRAYS && it.name == IMAGE_LIMIT_MESSAGE } == true

private fun Instruction.literal(): Int? = when (opcode) {
    Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> (this as NarrowLiteralInstruction).narrowLiteral
    else -> null
}

/** Whether any branch in [method] lands on [index]. */
internal fun MutableMethod.branchesOnto(index: Int): Boolean =
    implementation!!.instructions.any { it is BuilderOffsetInstruction && it.target.location.index == index }

internal fun BytecodePatchContext.resolveImageLimits(): ImageLimitPlan {
    requireExtensionHook(PATCH, IMAGE_LIMIT_HOOK)
    val found = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.methods.filter { it.name == "<clinit>" }.forEach { method ->
            if (method.instructionList().any { it.readsImageLimitMessage() }) found += method
        }
    }
    val limits = mutableOf(found.only(PATCH, "the post editor's block limits"))
    val steps = limits.instructionList()
    requireShape(PATCH, steps.none { it is OffsetInstruction }, "the post editor's block limits branch now")
    val message = steps.indices.filter { steps[it].readsImageLimitMessage() }.only(PATCH, "the image limit's message")
    val number = steps.getOrNull(message + 1)
    val build = steps.getOrNull(message + 2) as? FiveRegisterInstruction
    val store = steps.getOrNull(message + 3)
    val stock = number?.literal()
    requireShape(PATCH, stock != null && stock in 1 until MORE_IMAGES_LIMIT, "the image limit isn't a number right after its message")
    val limit = (number as OneRegisterInstruction).registerA
    val made = (build as? Instruction)?.methodRef()
    requireShape(
        PATCH,
        build != null && (build as Instruction).opcode == Opcode.INVOKE_DIRECT && made?.name == "<init>" &&
            made.parameterTypes.map(CharSequence::toString).let { it.size == 3 && it[1] == "I" && it[2] == "I" } &&
            build.registerCount == 4 && build.registerE == limit &&
            build.registerF == (steps[message] as OneRegisterInstruction).registerA,
        "the image limit isn't built from its number and its message",
    )
    requireShape(
        PATCH,
        store?.opcode == Opcode.SPUT_OBJECT && (store as OneRegisterInstruction).registerA == build!!.registerC,
        "the image limit isn't stored right after it's built",
    )
    requireShape(PATCH, limit < 16, "the image limit sits in a register the hook can't name")

    val shareClass = classDefByOrNull(SHARE_ACTIVITY) ?: throw PatchException("$PATCH: Tumblr's share screen isn't in this build")
    val share = mutableOf(shareClass.methods.filter { method -> method.instructionList().any { it.readsImageLimitMessage() } }
        .only(PATCH, "the share screen's image cap"))
    val sharing = share.instructionList()
    val said = sharing.indices.filter { sharing[it].readsImageLimitMessage() }.only(PATCH, "the share screen's image message")
    val boxed = sharing.getOrNull(said + 1)
    requireShape(
        PATCH,
        boxed?.opcode == Opcode.INVOKE_STATIC && boxed.methodRef()?.let {
            it.definingClass == "Ljava/lang/Integer;" && it.name == "valueOf"
        } == true,
        "the share screen doesn't name its cap in the message",
    )
    val cap = (boxed as FiveRegisterInstruction).registerC
    val read = (said downTo 0).firstOrNull { sharing[it].methodRef()?.name == SHARED_LIST }
    requireShape(PATCH, read != null, "the share screen doesn't read the images it was handed before its cap")
    val set = (read!! downTo 0).firstOrNull { at ->
        sharing[at].literal() != null && (sharing[at] as OneRegisterInstruction).registerA == cap
    }
    requireShape(
        PATCH,
        set != null && sharing[set].literal() == stock,
        "the share screen's cap isn't the editor's ${stock} set before it reads the images",
    )
    requireShape(
        PATCH,
        (set!! + 1 until read).none { writesRegister(sharing[it], cap) },
        "the share screen changes its cap before it reads the images",
    )
    requireShape(PATCH, !share.branchesOnto(read), "something jumps onto the share screen's read of its images")
    requireShape(PATCH, cap < 16, "the share screen's cap sits in a register the hook can't name")
    return ImageLimitPlan(limits, message + 2, limit, stock!!, message + 4, share, read, cap)
}

/**
 * #21: OkHttpClient.Builder.build(), where the upload splitter goes in first thing. The extension
 * calls OkHttp by the names Tumblr keeps, so every OkHttp class and member it uses is looked up in
 * this build first: one that was renamed, dropped or changed in kind would otherwise only fail when a
 * post is saved.
 */
internal fun BytecodePatchContext.resolveUploadSplit(): MutableMethod = resolveClientBuild(PATCH, UPLOAD_SPLIT_HOOK, "the upload split")

/**
 * OkHttpClient.Builder.build(), where [patch]'s interceptor [hook] goes in first thing. Every OkHttp
 * class and member the extension uses is looked up in this build too: [what] would otherwise only
 * fail when it's first used.
 */
internal fun BytecodePatchContext.resolveClientBuild(patch: String, hook: String, what: String): MutableMethod {
    requireExtensionHook(patch, hook)
    val builder = classDefByOrNull(CLIENT_BUILDER) ?: throw PatchException("$patch: this build has no $CLIENT_BUILDER")
    val build = builder.methods.filter { method ->
        method.name == "build" && method.hasShape(emptyList(), "Lokhttp3/OkHttpClient;") && !method.isStatic()
    }.only(patch, "OkHttpClient.Builder.build()")
    requireShape(patch, build.implementation != null, "OkHttpClient.Builder.build() has no body")
    val missing = sortedSetOf<String>()
    classDefForEach { owner ->
        if (!owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (type in owner.interfaces) if (type.startsWith(OKHTTP)) missing += unimplemented(owner, type)
        for (method in owner.methods) for (step in method.instructionList()) okHttpGap(step)?.let { missing += it }
    }
    requireShape(patch, missing.isEmpty(), "this build's OkHttp lacks what $what uses: ${missing.joinToString()}")
    val client = mutableOf(build)
    requireShape(patch, !client.branchesOnto(0), "something jumps onto the start of OkHttpClient.Builder.build()")
    requireShape(patch, client.implementation!!.registerCount <= 16, "OkHttpClient.Builder.build() keeps itself in a register the hook can't name")
    return client
}

/** [type] and every class and interface above it that this build holds, nearest first. */
private fun BytecodePatchContext.lineage(type: String): List<ClassDef> {
    val seen = mutableSetOf<String>()
    val found = mutableListOf<ClassDef>()
    val next = ArrayDeque(listOf(type))
    while (next.isNotEmpty()) {
        val at = next.removeFirst()
        if (!seen.add(at)) continue
        val owner = classDefByOrNull(at) ?: continue
        found += owner
        owner.superclass?.let(next::add)
        next.addAll(owner.interfaces)
    }
    return found
}

private fun ClassDef.isInterface(): Boolean = AccessFlags.INTERFACE.isSet(accessFlags)

private fun ClassDef.isPublic(): Boolean = AccessFlags.PUBLIC.isSet(accessFlags)

/** The abstract methods of OkHttp's interface [type] that the extension's [owner] has none of its own for. */
private fun BytecodePatchContext.unimplemented(owner: ClassDef, type: String): List<String> {
    val face = classDefByOrNull(type) ?: return listOf(type)
    if (!face.isInterface() || !face.isPublic()) return listOf("$type as a public interface")
    return face.methods.filter { AccessFlags.ABSTRACT.isSet(it.accessFlags) }.filter { wanted ->
        owner.methods.none { it.name == wanted.name && it.hasShape(wanted.parameterTypes.map(CharSequence::toString), wanted.returnType) }
    }.map { "$type->${it.name}" }
}

private val STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val INTERFACE_CALLS = setOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)
private val CLASS_CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)

/** What [step] needs of OkHttp that this build lacks, or null when it needs nothing or has it. */
private fun BytecodePatchContext.okHttpGap(step: Instruction): String? {
    when (val reference = (step as? ReferenceInstruction)?.reference) {
        is MethodReference -> {
            if (!reference.definingClass.startsWith(OKHTTP)) return null
            val name = "${reference.definingClass}->${reference.name}(${reference.parameterTypes.joinToString("")})${reference.returnType}"
            val owner = classDefByOrNull(reference.definingClass)
            if (owner == null || !owner.isPublic()) return name
            // A constructor is its own class's. Anything else may come from above it.
            val holders = if (reference.name == "<init>") listOf(owner) else lineage(owner.type)
            val parameters = reference.parameterTypes.map(CharSequence::toString)
            val found = holders.firstNotNullOfOrNull { holder ->
                holder.methods.firstOrNull { it.name == reference.name && it.hasShape(parameters, reference.returnType) }
            }
            if (found == null || !AccessFlags.PUBLIC.isSet(found.accessFlags)) return name
            val fits = when (step.opcode) {
                in STATIC_CALLS -> found.isStatic()
                in INTERFACE_CALLS -> owner.isInterface() && !found.isStatic()
                in CLASS_CALLS -> !owner.isInterface() && !found.isStatic()
                else -> false
            }
            return if (fits) null else "$name, which this build declares as another kind of call"
        }
        is FieldReference -> {
            if (!reference.definingClass.startsWith(OKHTTP)) return null
            val found = lineage(reference.definingClass).any { holder ->
                holder.isPublic() && holder.fields.any { it.name == reference.name && it.type == reference.type && AccessFlags.PUBLIC.isSet(it.accessFlags) }
            }
            return if (found) null else "${reference.definingClass}->${reference.name}"
        }
        is TypeReference -> {
            val type = reference.type.trimStart('[')
            if (!type.startsWith(OKHTTP)) return null
            val owner = classDefByOrNull(type)
            val made = step.opcode == Opcode.NEW_INSTANCE
            val fits = owner != null && owner.isPublic() &&
                (!made || !owner.isInterface() && !AccessFlags.ABSTRACT.isSet(owner.accessFlags))
            return if (fits) null else if (made) "$type, made with new-instance" else type
        }
        else -> return null
    }
}

/** What the extension raises the limit to. A stock limit at or past it is left as Tumblr has it. */
internal const val MORE_IMAGES_LIMIT = 30
