package app.template.patches.way2news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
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

/** Combines the three independently configurable Way2News logo removals. */
@Suppress("unused")
val cleanWay2NewsFeedPatch = bytecodePatch(
    name = "Clean the feed",
    description = "Choose whether to hide the Way2News logo on regular feed cards, video posters, and image cards.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAY2NEWS)

    val hideFeedLogo by hideFeedLogoOption()
    val hideVideoLogo by hideVideoLogoOption()
    val hideImageCardLogo by hideImageCardLogoOption()

    execute {
        if (hideFeedLogo == true || hideVideoLogo == true) {
            hideWay2NewsNormalCardLogo(hideFeedLogo == true, hideVideoLogo == true)
        }
        if (hideImageCardLogo == true) hideWay2NewsImageCardLogo()
    }
}

private fun hideWay2NewsNormalCardLogo(hideFeedLogo: Boolean, hideVideoLogo: Boolean) {
    val method = mutableMethod(normalFeedAppLogoFingerprint)
    val implementation = method.implementation
        ?: throw PatchException("Way2News normal-feed logo binder has no implementation")
    val instructions = implementation.instructions.toList()
    val logoCalls = instructions.indices.filter { index ->
        val reference = methodReference(instructions[index])
        instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
            reference?.definingClass == "Landroid/widget/ImageView;" &&
            reference.name == "setImageResource" && reference.parameterTypes == listOf("I") &&
            reference.returnType == "V"
    }
    if (logoCalls.size != 2) {
        throw PatchException(
            "Way2News normal-feed logo binder no longer has the two audited resource branches; refusing to patch.",
        )
    }

    val videoContentMethod = hasInlineVideoContentFingerprint.method
    val alreadyInstalled = logoCalls.count { index ->
        val next = instructions.getOrNull(index + 1)
        val reference = next?.let(::methodReference)
        (next?.opcode == Opcode.INVOKE_DIRECT &&
            reference?.definingClass == NEWS_NORMAL_VIEW_HOLDER &&
            reference.name == videoContentMethod.name &&
            reference.parameterTypes == videoContentMethod.parameterTypes &&
            reference.returnType == videoContentMethod.returnType) ||
            (next?.opcode == Opcode.CONST_16 &&
                methodReference(instructions.getOrNull(index + 2)
                    ?: return@count false)?.let { setVisibility ->
                    setVisibility.definingClass == "Landroid/view/View;" &&
                        setVisibility.name == "setVisibility" &&
                        setVisibility.parameterTypes == listOf("I") &&
                        setVisibility.returnType == "V"
                } == true)
    }
    if (alreadyInstalled == logoCalls.size) {
        println("Way2News: normal feed/video logo hook is already installed.")
        return
    }
    if (alreadyInstalled != 0) {
        throw PatchException("Way2News normal-feed logo branches are only partially patched; refusing to continue")
    }

    for ((branchNumber, index) in logoCalls.withIndex().reversed()) {
        val receiver = (instructions[index] as? FiveRegisterInstruction)?.registerC
            ?: throw PatchException("Could not identify the normal-feed logo ImageView register")
        if (receiver != 7) {
            throw PatchException("Way2News normal-feed logo register changed; refusing to patch")
        }
        if (instructions.getOrNull(index + 1)?.opcode != Opcode.RETURN_VOID) {
            throw PatchException("Way2News normal-feed logo branch changed; refusing to inject visibility code")
        }

        if (hideFeedLogo && hideVideoLogo) {
            method.addInstructions(index + 1, """
                const/16 v0, 0x8
                invoke-virtual {v$receiver, v0}, Landroid/view/View;->setVisibility(I)V
            """.trimIndent())
        } else {
            val returnTarget = method.getInstruction(index + 1)
            val skipCondition = if (hideFeedLogo) "if-nez" else "if-eqz"
            val skipLabel = "way2news_logo_skip_$branchNumber"
            method.addInstructionsWithLabels(index + 1, """
                invoke-direct {p0, p1}, $NEWS_NORMAL_VIEW_HOLDER->${videoContentMethod.name}($NEWSPAPER_MODEL)Z
                move-result v0
                $skipCondition v0, :$skipLabel
                const/16 v0, 0x8
                invoke-virtual {v$receiver, v0}, Landroid/view/View;->setVisibility(I)V
            """.trimIndent(), ExternalLabel(skipLabel, returnTarget))
        }
    }

    println(
        when {
            hideFeedLogo && hideVideoLogo -> "Way2News: hid the normal feed and video-card logos."
            hideFeedLogo -> "Way2News: hid the regular feed logo, leaving video posters unchanged."
            else -> "Way2News: hid the video-card logo, leaving regular feed cards unchanged."
        },
    )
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

    method.addInstructions(setLogoIndex + 1, """
        const/16 v0, 0x8
        invoke-virtual {v$receiver}, Landroid/view/View;->setVisibility(I)V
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
