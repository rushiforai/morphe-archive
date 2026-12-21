package app.southstar21.patches.instagram.layout.look

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.southstar21.patches.instagram.shared.isOwnCode
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val POST_SHAPES = "Lapp/southstar21/extension/instagram/look/PostShapes;"
private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"
private const val COMPONENT_HOST = "Lcom/facebook/litho/ComponentHost;"
private const val OUTLINE_PROVIDER = "Landroid/view/ViewOutlineProvider;"
private const val OUTLINE_HOOK =
    "$POST_SHAPES->outlineProvider(Landroid/view/View;$OUTLINE_PROVIDER)$OUTLINE_PROVIDER"

/** Litho's host view lays out (and mounts) its content here. Every Litho row of a list is one. */
internal val ComponentHostOnLayoutFingerprint = Fingerprint(
    definingClass = COMPONENT_HOST,
    name = "onLayout",
    returnType = "V",
    parameters = listOf("Z", "I", "I", "I", "I"),
)

/**
 * Adds a one-parameter void method [name] to [this] with [body] (registers p0 and p1). Fails if
 * the class already has one, so nothing of Instagram's is replaced.
 */
private fun MutableClass.addOverride(name: String, parameter: String, body: String) {
    val exists = methods.any {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == listOf(parameter)
    }
    if (exists) {
        throw IllegalStateException("$type already has $name")
    }
    val method = ImmutableMethod(
        type,
        name,
        listOf(ImmutableMethodParameter(parameter, null, null)),
        "V",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(2),
    ).toMutable()
    method.addInstructions(0, body)
    methods.add(method)
}

/** Adds onViewAdded(View) to [this], which calls the super method and then [hook] with the group and the view. */
private fun MutableClass.addOnViewAdded(hook: String) = addOverride(
    "onViewAdded",
    "Landroid/view/View;",
    """
        invoke-super { p0, p1 }, Landroid/view/ViewGroup;->onViewAdded(Landroid/view/View;)V
        invoke-static { p0, p1 }, $hook
        return-void
    """,
)

private const val INTEGER_VALUE_OF = "Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;"
private val TEXT_FIRST_PARAMETERS = listOf("Landroid/graphics/Typeface;", "Landroid/text/TextUtils\$TruncateAt;")

/**
 * The feed post header's name is a Litho component that tags its host with the name's view id and
 * makes its Text from two int fields: one boxed (its style), the other passed on as is, the line
 * limit (two lines unless Instagram says otherwise). That field's read goes through
 * PostShapes.headerNameLines. Returns how many reads were changed.
 */
private fun BytecodePatchContext.hookHeaderNameLines(): Int {
    val name = "row_feed_photo_profile_name"
    if (!hasResourceId(ResourceType.ID, name)) throw IllegalStateException("no id $name")
    val id = resourceId(ResourceType.ID, name).toInt()
    val targets = mutableListOf<Pair<String, String>>()
    classDefForEach { cls ->
        if (isOwnCode(cls.type)) return@classDefForEach
        for (m in cls.methods) {
            val list = m.implementation?.instructions ?: continue
            val tagged = list.any { it.opcode in NARROW_CONSTS && (it as NarrowLiteralInstruction).narrowLiteral == id }
            if (!tagged) continue
            val makesText = list.any { ins ->
                ins is RegisterRangeInstruction && ins.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((ins as ReferenceInstruction).reference as MethodReference).parameterTypes.take(2)
                        .map(CharSequence::toString) == TEXT_FIRST_PARAMETERS
            }
            if (makesText) targets += cls.type to m.name + m.parameterTypes.joinToString("") + m.returnType
        }
    }
    if (targets.size != 1) throw IllegalStateException("${targets.size} name components")
    val (type, signature) = targets.single()
    val method = mutableClassDefBy(type).methods.first {
        it.name + it.parameterTypes.joinToString("") + it.returnType == signature
    }
    val list = method.instructions.toList()
    // The int fields of the component read from this; the boxed one is the style.
    val reads = list.indices.filter { i ->
        val ins = list[i]
        if (ins.opcode != Opcode.IGET || ins !is TwoRegisterInstruction) return@filter false
        val field = (ins as ReferenceInstruction).reference as FieldReference
        if (field.definingClass != type || field.type != "I") return@filter false
        val reg = ins.registerA
        val boxed = (i + 1..minOf(i + 3, list.size - 1)).any { k ->
            val next = list[k]
            (next as? ReferenceInstruction)?.reference?.toString() == INTEGER_VALUE_OF &&
                (next as FiveRegisterInstruction).registerC == reg
        }
        !boxed
    }
    if (reads.size != 1) throw IllegalStateException("${reads.size} line limit reads in $type")
    val at = reads.single()
    val reg = (list[at] as TwoRegisterInstruction).registerA
    method.addInstructions(
        at + 1,
        """
            invoke-static/range { v$reg .. v$reg }, $POST_SHAPES->headerNameLines(I)I
            move-result v$reg
        """,
    )
    return 1
}

/**
 * Rounded media, cards and the glow's rows for the posts of the feed, and soft tiles in the grids.
 * Most feed rows are Litho views whose content mounts after the list adds them, so three points
 * are hooked: the list adding a row, a Litho row's layout, and Litho mounting a view.
 */
internal val lookPostsPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(sharedExtensionPatch)

    execute {
        // Each hook is optional: a build where one doesn't match keeps the others and the rest of Look.
        // RecyclerView's own onChildAttachedToWindow is gone from Instagram's build (it was empty
        // and got removed), so the row comes from ViewGroup.onViewAdded, which every added row hits.
        optionalHook(LOOK_PATCH, "post rows") {
            mutableClassDefBy(RECYCLER_VIEW).addOnViewAdded("$POST_SHAPES->onRow(Landroid/view/View;Landroid/view/View;)V")
        }
        optionalHook(LOOK_PATCH, "post mounts") {
            mutableClassDefBy(COMPONENT_HOST).addOnViewAdded("$POST_SHAPES->onMount(Landroid/view/View;Landroid/view/View;)V")
        }
        // Litho sets a row's own outline again each time the post renders again, with no
        // layout: what the row is clipped to goes through the extension first. Both or neither.
        optionalHook(LOOK_PATCH, "post outlines") {
            mutableClassDefBy(COMPONENT_HOST).apply {
                if (methods.any { it.name == "setOutlineProvider" || it.name == "setClipToOutline" }) {
                    throw IllegalStateException("$type already has an outline method")
                }
                addOverride(
                    "setOutlineProvider",
                    OUTLINE_PROVIDER,
                    """
                        invoke-static { p0, p1 }, $OUTLINE_HOOK
                        move-result-object p1
                        invoke-super { p0, p1 }, Landroid/view/View;->setOutlineProvider($OUTLINE_PROVIDER)V
                        return-void
                    """,
                )
                addOverride(
                    "setClipToOutline",
                    "Z",
                    """
                        invoke-static { p0, p1 }, $POST_SHAPES->clipToOutline(Landroid/view/View;Z)Z
                        move-result p1
                        invoke-super { p0, p1 }, Landroid/view/View;->setClipToOutline(Z)V
                        return-void
                    """,
                )
            }
        }

        // Optional: with cards or a Look font a long name keeps to one line in the post header.
        optionalHook(LOOK_PATCH, "post header name lines") {
            println("Look: post header name lines hooked ${hookHeaderNameLines()} read(s)")
        }

        optionalHook(LOOK_PATCH, "post row layout") {
            ComponentHostOnLayoutFingerprint.method.apply {
                val end = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                // v0 is free at the end. Only the rows of a list go to the extension.
                addInstructionsWithLabels(
                    end,
                    """
                        invoke-virtual { p0 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                        move-result-object v0
                        instance-of v0, v0, $RECYCLER_VIEW
                        if-eqz v0, :done
                        invoke-static { p0 }, $POST_SHAPES->onRowLayout(Landroid/view/View;)V
                    """,
                    ExternalLabel("done", instructions[end]),
                )
            }
        }
    }
}
