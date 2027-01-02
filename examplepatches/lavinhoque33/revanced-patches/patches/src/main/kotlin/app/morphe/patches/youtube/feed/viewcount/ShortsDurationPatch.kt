/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7249
 * Copyright (C) 2026 lavin33
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.feed.viewcount

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.FEED_PATH
import app.morphe.patches.youtube.utils.extension.Constants.UTILS_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.feedcards.FeedCardComponentHostLayoutFingerprint
import app.morphe.patches.youtube.utils.feedcards.ImagePaintUnitDrawFingerprint
import app.morphe.patches.youtube.utils.feedcards.PaintUnitDrawFingerprint
import app.morphe.patches.youtube.utils.feedcards.TextPaintUnitGetTextFingerprint
import app.morphe.patches.youtube.utils.feedcards.feedVideoCardsHookPatch
import app.morphe.patches.youtube.utils.patch.PatchList.SHORTS_DURATION
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val PROOF = "$FEED_PATH/ShortsImageProof"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val BITMAP = "Landroid/graphics/Bitmap;"

// Verified on 21.49.128 only. The target also handles errors, placeholders and reuse, so neither its
// creation nor the paint unit's drawable setter is a delivery. Check every bridge before changing dex.
private fun BytecodePatchContext.hookSearchImages(): Boolean {
    if (packageMetadata.versionName != "21.49.128") return false
    val target = "Lymx;"
    val shader = "Lymn;"
    val selected = "$target->q:Lbtuv;"
    val description = "$target->i:Lbtur;"
    val bitmap = "$shader->t:$BITMAP"
    val source = "Lbtuv;->F()Ljava/lang/String;"
    val count = "Lbtur;->F()I"
    val processor = "Lbtur;->H()Z"
    val service = "Lcom/google/android/libraries/multiplatform/elements/ElementsServices;"
    val process = "Lxcd;->c(${DRAWABLE}Lbtur;${service}Z)$DRAWABLE"
    val select = classDefByOrNull("Lymz;")?.methods?.singleOrNull {
        it.toString() == "Lymz;->d(Landroid/content/Context;Lbtur;Lbtur;Lbtur;Lyac;II)Lymy;"
    }?.implementation?.instructions ?: return false
    val calls = select.mapNotNull { it.getReference<MethodReference>()?.toString() }
    if (source !in calls || count !in calls || processor !in calls) return false
    if (classDefByOrNull(shader)?.fields?.none { it.toString() == bitmap } != false) return false
    val fields = classDefByOrNull(target)?.fields?.map { it.toString() } ?: return false
    if (selected !in fields || description !in fields) return false
    val receiver = mutableClassDefBy(target)
    val delivery = receiver.methods.singleOrNull {
        it.toString() == "$target->b(Ljava/lang/Object;Lgzq;)V"
    } ?: return false
    val body = delivery.implementation ?: return false
    val code = body.instructions
    val index = code.indexOfFirst { it.getReference<MethodReference>()?.toString() == process }
    if (body.registerCount != 13 || index < 0 || code[index].opcode != Opcode.INVOKE_STATIC
        || (code[index] as? FiveRegisterInstruction)?.registerC != 11
        || code.getOrNull(index + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT
        || (code[index + 1] as? OneRegisterInstruction)?.registerA != 11
    ) return false
    val join = index + 2
    val transition = code.getOrNull(join) as? BuilderInstruction21t ?: return false
    if (transition.opcode != Opcode.IF_EQZ || transition.registerA != 12
        || code.count { it is BuilderInstruction21t && it.target.location.index == join } != 3
        || code.getOrNull(join + 2)?.getReference<MethodReference>()?.toString() != "Lgzq;->a(Ljava/lang/Object;Lgzp;)Z"
        || code.none { it.getReference<FieldReference>()?.toString() == bitmap }
        || code.none { it.getReference<FieldReference>()?.toString() == selected }
        || code.none { it.getReference<FieldReference>()?.toString() == description }
    ) return false

    receiver.interfaces.add("$PROOF\$Target;")
    receiver.addBridge("rvxSource", emptyList(), "Ljava/lang/String;", 2, """
        iget-object v0, p0, $selected
        if-eqz v0, :absent
        invoke-virtual {v0}, $source
        move-result-object v0
        return-object v0
        :absent
        const/4 v0, 0x0
        return-object v0
    """)
    receiver.addBridge("rvxProcessorOnly", emptyList(), "Z", 3, """
        iget-object v0, p0, $selected
        if-nez v0, :remote
        iget-object v0, p0, $description
        if-eqz v0, :remote
        invoke-virtual {v0}, $count
        move-result v1
        if-nez v1, :remote
        invoke-virtual {v0}, $processor
        move-result v1
        return v1
        :remote
        const/4 v1, 0x0
        return v1
    """)
    mutableClassDefBy(shader).apply {
        interfaces.add("$PROOF\$Pixels;")
        addBridge("rvxBitmap", emptyList(), BITMAP, 2, "iget-object v0, p0, $bitmap\nreturn-object v0")
    }
    // All three unprocessed branches and processor fallthrough enter the transition check here.
    delivery.addInstructionsAtControlFlowLabel(
        join, "invoke-static {v10, v11}, $PROOF;->onDelivered(Ljava/lang/Object;$DRAWABLE)V"
    )
    return true
}

// The successful target can install a persistent two-child Glide transition instead of the delivered
// image itself. Keep the original array, start, cross-fade flag and target handoff intact.
private fun BytecodePatchContext.hookSearchCrossfade(): Boolean {
    val fade = "Landroid/graphics/drawable/TransitionDrawable;"
    val owner = "Lgzm;"
    if (classDefByOrNull(owner) == null) return false
    val method = mutableClassDefBy(owner).methods.singleOrNull {
        it.toString() == "$owner->a(Ljava/lang/Object;Lgzp;)Z"
    } ?: return false
    val body = method.implementation ?: return false
    val code = body.instructions
    val init = code.indexOfFirst { it.getReference<MethodReference>()?.toString() == "$fade-><init>([$DRAWABLE)V" }
    if (body.registerCount != 7 || init < 6) return false
    val allocation = code[init - 6]
    val incoming = code[init - 1] as? ThreeRegisterInstruction ?: return false
    val constructor = code[init] as? FiveRegisterInstruction ?: return false
    fun call(offset: Int) = code.getOrNull(init + offset)?.getReference<MethodReference>()?.toString()
    if (allocation.opcode != Opcode.NEW_INSTANCE || (allocation as? OneRegisterInstruction)?.registerA != 2
        || allocation.getReference<TypeReference>()?.type != fade || incoming.opcode != Opcode.APUT_OBJECT
        || incoming.registerA != 5 || incoming.registerB != 3 || constructor.opcode != Opcode.INVOKE_DIRECT
        || constructor.registerC != 2 || constructor.registerD != 3
        || call(2) != "$fade->setCrossFadeEnabled(Z)V" || call(4) != "$fade->startTransition(I)V"
        || call(5) != "Lgzp;->k($DRAWABLE)V"
    ) return false
    val factory = "$PROOF;->transition([${DRAWABLE}Ljava/lang/Object;)$fade"
    method.replaceInstruction(init, "invoke-static {v3, v6}, $factory")
    method.addInstruction(init + 1, "move-result-object v2")
    method.removeInstruction(init - 6)
    return true
}

private data class LithoDelivery(
    val transition: String,
    val sourceType: String,
    val field: String,
    val shader: String,
    val hasUrl: String = "q",
    val url: String = "k",
)

// The successful callback passes the post-processor result to Glide, not necessarily the incoming
// bitmap. Match the selected source paired with this request, never the first URL in a source list.
private fun BytecodePatchContext.hookLithoSuccess(target: String, parent: String): Boolean {
    val delivery = when (target) {
        "Lsff;" -> LithoDelivery("Levi;", "Lrvn;", "rvxLithoSelection", "Lrat;")
        "Lurl;" -> LithoDelivery("Lfzl;", "Luen;", "i", "Ltis;")
        "Lwin;" -> LithoDelivery("Lgyj;", "Lvuv;", "h", "Luxq;")
        "Lwxc;" -> LithoDelivery("Lhch;", "Lwjh;", "h", "Lvlz;")
        "Lxaa;" -> LithoDelivery("Lgzq;", "Lwmt;", "h", "Lvub;", "g", "b")
        else -> return false
    }
    val source = delivery.sourceType
    val selected = "$target->${delivery.field}:$source"
    val hasUrl = "$source->${delivery.hasUrl}()Z"
    val url = "$source->${delivery.url}()Ljava/lang/String;"
    val methods = classDefByOrNull(source)?.methods?.map { it.toString() } ?: return false
    if (hasUrl !in methods || url !in methods) return false
    val bitmap = "${delivery.shader}->e:$BITMAP"
    if (classDefByOrNull(delivery.shader)?.fields?.none { it.toString() == bitmap } != false) return false
    val receiver = mutableClassDefBy(target)
    val signature = "b(Ljava/lang/Object;${delivery.transition})V"
    val success = receiver.methods.singleOrNull { it.toString() == "$target->$signature" } ?: return false
    val code = success.implementation?.instructions ?: return false
    val join = code.indexOfFirst { it.getReference<MethodReference>()?.toString() == "$parent->$signature" }
    if (join < 2 || success.implementation?.registerCount != 10) return false
    val call = code[join] as? FiveRegisterInstruction ?: return false
    if (call.opcode != Opcode.INVOKE_SUPER || call.registerCount != 3 || call.registerC != 7
        || call.registerD != 8 || call.registerE != 9 || code.first().opcode != Opcode.CHECK_CAST
        || code.first().getReference<TypeReference>()?.type != DRAWABLE
        || (code.first() as? OneRegisterInstruction)?.registerA != 8
        || code.none { it is BuilderInstruction21t && it.target.location.index == join }
    ) return false
    val processed = (1 until join).singleOrNull { index ->
        val ref = code[index].getReference<MethodReference>() ?: return@singleOrNull false
        ref.definingClass == target && ref.returnType == DRAWABLE
                && ref.parameterTypes.firstOrNull()?.toString() == DRAWABLE
    } ?: return false
    if (code[processed + 1].opcode != Opcode.MOVE_RESULT_OBJECT
        || (code[processed + 1] as? OneRegisterInstruction)?.registerA != 8
    ) return false
    if (target == "Lsff;") {
        // 20.05 drops the selected source when unpacking (requestBuilder, source). Preserve the pair
        // in dead v16 across construction; v2 is overwritten by new-instance immediately afterwards.
        val owner = "Lsfb;"
        if (classDefByOrNull(owner) == null || receiver.fields.any { it.name == delivery.field }) return false
        val mount = mutableClassDefBy(owner).methods.singleOrNull {
            it.toString() == "$owner->P(Lezx;Ljava/lang/Object;Lfce;)V"
        } ?: return false
        val body = mount.implementation ?: return false
        val ops = body.instructions
        val builder = "Lsfi;->a:Lejg;"
        val request = "Lsfi;->b:$source"
        if (classDefByOrNull("Lsfi;")?.fields?.none { it.toString() == request } != false) return false
        val at = ops.indexOfFirst { it.getReference<FieldReference>()?.toString() == builder }
        if (at < 0 || at + 5 >= ops.size || body.registerCount != 22) return false
        val load = ops[at] as? TwoRegisterInstruction ?: return false
        val init = ops[at + 4] as? RegisterRangeInstruction ?: return false
        if (load.opcode != Opcode.IGET_OBJECT || load.registerA != 0 || load.registerB != 2
            || ops[at + 1].opcode != Opcode.MOVE_OBJECT || ops[at + 2].opcode != Opcode.NEW_INSTANCE
            || ops[at + 3].opcode != Opcode.CHECK_CAST || init.opcode != Opcode.INVOKE_DIRECT_RANGE
            || init.startRegister != 1 || init.registerCount != 13
            || init.getReference<MethodReference>()?.definingClass != target
            || init.getReference<MethodReference>()?.name != "<init>" || ops[at + 5].opcode != Opcode.NEW_INSTANCE
            || (ops[at + 5] as? OneRegisterInstruction)?.registerA != 2
        ) return false
        receiver.fields.add(
            ImmutableField(target, delivery.field, source, AccessFlags.PUBLIC.value, null, null, null).toMutable()
        )
        mount.addInstructions(at + 5, """
            move-object/from16 v2, v16
            iget-object v2, v2, $request
            iput-object v2, v1, $selected
        """)
        mount.addInstruction(at + 1, "move-object/from16 v16, v2")
    } else if (receiver.fields.none { it.toString() == selected }) return false

    receiver.interfaces.add("$PROOF\$LithoTarget;")
    receiver.addBridge("rvxLithoSource", emptyList(), "Ljava/lang/String;", 3, """
        iget-object v0, p0, $selected
        if-eqz v0, :absent
        invoke-interface {v0}, $hasUrl
        move-result v1
        if-eqz v1, :absent
        invoke-interface {v0}, $url
        move-result-object v0
        return-object v0
        :absent
        const/4 v0, 0x0
        return-object v0
    """)
    mutableClassDefBy(delivery.shader).apply {
        interfaces.add("$PROOF\$Pixels;")
        addBridge("rvxBitmap", emptyList(), BITMAP, 2, "iget-object v0, p0, $bitmap\nreturn-object v0")
    }
    success.addInstructionsAtControlFlowLabel(
        join, "invoke-static {v7, v8}, $PROOF;->onLithoDelivered(Ljava/lang/Object;$DRAWABLE)V"
    )
    return true
}

// The processed Glide target writes the image directly in i(Object); placeholder, transition and
// clear dispatch go through its parent. Equal-size deliveries invalidate without another layout.
private fun BytecodePatchContext.hookLithoImages(): Boolean {
    val (target, parent, setter) = when (packageMetadata.versionName) {
        "20.05.46" -> Triple("Lsff;", "Leux;", "n")
        "21.13.164" -> Triple("Lurl;", "Lfyz;", "n")
        "21.39.525" -> Triple("Lwin;", "Lgxx;", "k")
        "21.45.90" -> Triple("Lwxc;", "Lhbv;", "k")
        "21.49.128" -> Triple("Lxaa;", "Lgze;", "k")
        else -> return false
    }
    if (classDefByOrNull(target)?.superclass != parent || classDefByOrNull(parent) == null) return false
    val processed = mutableClassDefBy(target).methods.singleOrNull {
        it.toString() == "$target->i(Ljava/lang/Object;)V"
    } ?: return false
    val fallback = mutableClassDefBy(parent).methods.singleOrNull {
        it.toString() == "$parent->$setter($DRAWABLE)V"
    } ?: return false
    val image = "Landroid/widget/ImageView;"
    val methods = listOf(processed, fallback)
    for (method in methods) {
        val body = method.implementation ?: return false
        val code = body.instructions
        val index = if (method === processed) 3 else 2
        if (code.size != index + 2 || code[0].opcode != Opcode.IGET_OBJECT
            || code[index - 1].opcode != Opcode.CHECK_CAST
            || code[index - 1].getReference<TypeReference>()?.type != image
            || (code[index - 1] as? OneRegisterInstruction)?.registerA != 0
            || code[index].getReference<MethodReference>()?.toString() != "$image->setImageDrawable($DRAWABLE)V"
            || code.last().opcode != Opcode.RETURN_VOID
        ) return false
        val set = code[index] as? FiveRegisterInstruction ?: return false
        if (set.opcode != Opcode.INVOKE_VIRTUAL || set.registerCount != 2 || set.registerC != 0
            || set.registerD != body.registerCount - 1
        ) return false
    }
    if (!hookLithoSuccess(target, parent)) {
        printWarn("Shorts duration: selected Litho image proof unavailable; using mounted generations.")
    }
    val hook = "$FEED_PATH/ShortsDurationPatch;->onLithoImageChanged($image)V"
    for (method in methods) {
        method.addInstruction(method.implementation!!.instructions.lastIndex, "invoke-static {v0}, $hook")
    }
    return true
}

@Suppress("unused")
val shortsDurationPatch = bytecodePatch(
    name = SHORTS_DURATION.title,
    description = SHORTS_DURATION.summary,
) {
    dependsOn(sharedExtensionPatch, settingsPatch, feedVideoCardsHookPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        if (FeedCardComponentHostLayoutFingerprint.methodOrNull == null) {
            printWarn("Shorts duration: feed card layout hook unavailable; skipping.")
            return@execute
        }
        if (!hookLithoImages()) {
            printWarn("Shorts duration: Litho image delivery unavailable; using layout checks.")
        }
        if (is_21_49_or_greater) {
            if (!hookSearchImages()) {
                printWarn("Shorts duration: successful Search image delivery unavailable; using mount checks.")
            } else if (!hookSearchCrossfade()) {
                printWarn("Shorts duration: Search image crossfade hook unavailable; skipping transition ownership.")
            }
            // Observe the actual painted generation even if a worker replaces its model before layout runs.
            val paint = "$UTILS_PATH/NativeFeedCard;->onShortsImageDraw(Ljava/lang/Object;)V"
            ImagePaintUnitDrawFingerprint.matchAll().forEach {
                it.method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $paint")
            }
            // The text unit can invalidate its own layer without relaying out or repainting the image.
            // Use the same receiver and draw contract as the native card's rvxText and rvxDraw bridges.
            val draw = PaintUnitDrawFingerprint.method
            val text = mutableClassDefBy(TextPaintUnitGetTextFingerprint.method.definingClass).methods.singleOrNull {
                it.name == draw.name && it.returnType == draw.returnType && it.parameterTypes == draw.parameterTypes &&
                    it.implementation != null
            }
            if (text == null) {
                printWarn("Shorts duration: native text paint hook unavailable; skipping late title detection.")
            } else {
                val label = "$UTILS_PATH/NativeFeedCard;->onShortsTextDraw(Ljava/lang/Object;)V"
                text.addInstruction(0, "invoke-static/range { p0 .. p0 }, $label")
            }
        }
        setExtensionIsPatchIncluded("$FEED_PATH/ShortsDurationPatch;")
        addPreference(arrayOf("PREFERENCE_SCREEN: FEED", "SETTINGS: SHORTS_DURATION"), SHORTS_DURATION)
    }
}
