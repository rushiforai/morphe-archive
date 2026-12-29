package app.template.patches.way2news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_WAY2NEWS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NEWS_NORMAL_VIEW_HOLDER =
    "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/viewholders/NewsNormalViewHolder;"
private const val NEWSPAPER_MODEL = "Lsun/way2sms/hyd/com/way2news/pojo/NewspaperModel;"
private val imageCardWriterBlockFingerprint = Fingerprint(
    definingClass = "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/viewholders/TitleImageViewHolder;",
    name = "bindWriterOrPaginationBlock",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        NEWSPAPER_MODEL,
        "I",
        "Landroid/widget/RelativeLayout;",
        "Landroid/widget/TextView;",
        "Landroid/widget/TextView;",
        "Landroid/widget/ImageView;",
        "Landroid/widget/TextView;",
    ),
)

private val normalFeedAppLogoFingerprint = Fingerprint(
    definingClass = NEWS_NORMAL_VIEW_HOLDER,
    name = "bindNewsNormalPostIdAndAppLogo",
    returnType = "V",
    parameters = listOf(NEWSPAPER_MODEL, "Ljava/lang/String;"),
)

private val hasInlineVideoContentFingerprint = Fingerprint(
    definingClass = NEWS_NORMAL_VIEW_HOLDER,
    name = "hasInlineVideoContent",
    returnType = "Z",
    parameters = listOf(NEWSPAPER_MODEL),
)

private val hideFeedLogoOption = booleanOption(
    key = "hideFeedLogo",
    default = true,
    title = "Hide logo from feed",
    description = "Hides the Way2News app logo on regular feed cards, while leaving video posters to their own option.",
)

private val hideVideoLogoOption = booleanOption(
    key = "hideVideoLogo",
    default = true,
    title = "Hide logo from videos",
    description = "Hides the Way2News app logo on normal-feed video poster overlays.",
)

private val hideImageCardLogoOption = booleanOption(
    key = "hideImageCardLogo",
    default = true,
    title = "Hide logo from image cards",
    description = "Hides only the Way2News fallback mark in the image-card writer block.",
)

private val stopScreenshotPromptOption = booleanOption(
    key = "stopScreenshotSharePrompt",
    default = true,
    title = "Disable automatic screenshot sharing",
    description = "Prevents Way2News from opening its share dialog when a screenshot is taken.",
)

private val hideSharedBrandingOption = booleanOption(
    key = "hideShareBranding",
    default = true,
    title = "Hide branding in shared cards",
    description = "Removes the Way2News share strip and watermark while keeping manual sharing.",
)

/** Combines the three independently configurable Way2News logo removals. */
@Suppress("unused")
val cleanWay2NewsFeedPatch = bytecodePatch(
    name = "Clean the feed",
    description = "Hide feed logos and share branding, and prevent automatic screenshot sharing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAY2NEWS)

    val hideFeedLogo by hideFeedLogoOption()
    val hideVideoLogo by hideVideoLogoOption()
    val hideImageCardLogo by hideImageCardLogoOption()
    val stopScreenshotPrompt by stopScreenshotPromptOption()
    val hideSharedBranding by hideSharedBrandingOption()

    execute {
        if (hideFeedLogo == true || hideVideoLogo == true) {
            hideWay2NewsNormalCardLogo(hideFeedLogo == true, hideVideoLogo == true)
        }
        if (hideImageCardLogo == true) hideWay2NewsImageCardLogo()
        if (hideFeedLogo == true || hideVideoLogo == true) {
            hideWay2NewsLogoAfterShare(hideFeedLogo == true, hideVideoLogo == true)
        }
        if (stopScreenshotPrompt == true) disableWay2NewsScreenshotPrompt()
        if (hideSharedBranding == true) hideWay2NewsShareBranding()
    }
}

private fun hideWay2NewsNormalCardLogo(hideFeedLogo: Boolean, hideVideoLogo: Boolean) {
    val source = normalFeedAppLogoFingerprint.method
    val owner = normalFeedAppLogoFingerprint.classDef
    val method = mutableMethod(normalFeedAppLogoFingerprint)
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("Way2News normal-feed logo binder has no implementation")
    val logoCalls = instructions.count { instruction ->
        val ref = methodReference(instruction)
        instruction.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Landroid/widget/ImageView;" &&
            ref.name == "setImageResource" && ref.parameterTypes == listOf("I") && ref.returnType == "V"
    }
    if (logoCalls != 2) throw PatchException("Way2News normal-feed logo binder changed")
    val savedName = "ginOriginal_bindNewsNormalPostIdAndAppLogo"
    if (owner.methods.any { it.name == savedName }) throw PatchException("Way2News: start with the stock APK")
    val original = ImmutableMethod(source.definingClass, savedName, method.parameters, method.returnType,
        method.accessFlags, emptySet(), method.hiddenApiRestrictions, method.implementation).toMutable()
    val wrapper = ImmutableMethod(source.definingClass, method.name, method.parameters, method.returnType,
        method.accessFlags, method.annotations, method.hiddenApiRestrictions, MutableMethodImplementation(5)).toMutable()
    val classify = if (hideFeedLogo && hideVideoLogo) "" else """
        invoke-direct {p0, p1}, $NEWS_NORMAL_VIEW_HOLDER->hasInlineVideoContent($NEWSPAPER_MODEL)Z
        move-result v1
        ${if (hideFeedLogo) "if-nez v1, :done" else "if-eqz v1, :done"}
    """.trimIndent()
    wrapper.addInstructions(0, """
        invoke-direct {p0, p1, p2}, $NEWS_NORMAL_VIEW_HOLDER->$savedName($NEWSPAPER_MODEL Ljava/lang/String;)V
        iget-object v0, p0, $NEWS_NORMAL_VIEW_HOLDER->iv_app_logo:Landroid/widget/ImageView;
        if-eqz v0, :done
        $classify
        const/16 v1, 0x8
        invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
        :done
        return-void
    """.trimIndent())
    owner.methods.remove(method)
    owner.methods.add(original)
    owner.methods.add(wrapper)
    println("Way2News: applied independent feed and video logo settings.")
}

private fun hideWay2NewsImageCardLogo() {
    val method = mutableMethod(imageCardWriterBlockFingerprint)
    val implementation = method.implementation
        ?: throw PatchException("Way2News image-card writer block has no implementation")
    val instructions = implementation.instructions.toList()
    val setLogoIndex = instructions.indices.filter { index ->
        val reference = methodReference(instructions[index])
        instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
            reference?.definingClass == "Landroid/widget/ImageView;" &&
            reference.name == "setImageResource" && reference.parameterTypes == listOf("I") &&
            reference.returnType == "V"
    }.singleOrNull() ?: throw PatchException(
        "Way2News image-card logo binder no longer has the single audited setImageResource call; refusing to patch.",
    )

    val receiver = (instructions[setLogoIndex] as? FiveRegisterInstruction)?.registerC
        ?: throw PatchException("Could not identify the image-card logo ImageView register")
    if (receiver != 11 || setLogoIndex + 1 >= instructions.size) {
        throw PatchException("Way2News image-card writer block has an unexpected register/control-flow shape")
    }

    val alreadyHidden = instructions.getOrNull(setLogoIndex + 2)?.let(::methodReference)?.let {
        it.definingClass == "Landroid/view/View;" && it.name == "setVisibility" &&
            it.parameterTypes == listOf("I") && it.returnType == "V"
    } == true
    if (alreadyHidden) {
        println("Way2News: image-card fallback logo is already hidden.")
        return
    }
    if (instructions[setLogoIndex + 1].opcode != Opcode.GOTO) {
        throw PatchException("Way2News image-card logo branch changed; refusing to inject visibility code")
    }

    // The view holder is recycled. Restore visibility when a real writer image
    // replaces the fallback logo, otherwise the previous card keeps it hidden.
    val realImageIndex = instructions.indices.filter { index ->
        val ref = methodReference(instructions[index])
        instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
            ref?.definingClass == "Lcom/squareup/picasso/v;" && ref.name == "g" &&
            ref.parameterTypes == listOf("Landroid/widget/ImageView;") && ref.returnType == "V" &&
            (instructions[index] as? FiveRegisterInstruction)?.registerD == receiver
    }.singleOrNull() ?: throw PatchException("Way2News image-card writer image branch changed")
    if (realImageIndex <= setLogoIndex) throw PatchException("Way2News image-card branch order changed")
    method.addInstructions(realImageIndex + 1, """
        const/4 v0, 0x0
        invoke-virtual {v$receiver, v0}, Landroid/view/View;->setVisibility(I)V
    """.trimIndent())

    method.addInstructions(setLogoIndex + 1, """
        const/16 v0, 0x8
        invoke-virtual {v$receiver, v0}, Landroid/view/View;->setVisibility(I)V
    """.trimIndent())
    println("Way2News: hid the fallback logo only in the image-card writer block.")
}

private fun mutableMethod(fingerprint: Fingerprint): MutableMethod {
    val owner = fingerprint.classDef
    val source = fingerprint.method
    return owner.methods.singleOrNull { method ->
        method.name == source.name &&
            method.returnType == source.returnType &&
            method.parameterTypes == source.parameterTypes
    } ?: throw PatchException("Could not obtain the mutable Way2News target method ${source.name}")
}

private fun methodReference(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): MethodReference? =
    (instruction as? ReferenceInstruction)?.reference as? MethodReference
