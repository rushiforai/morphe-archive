/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import app.morphe.patches.reddit.shared.allClasses
import app.morphe.patches.reddit.shared.mutable
import app.morphe.patches.reddit.shared.params
import app.morphe.patches.reddit.shared.singleMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val AUTOPLAY_PREVIEWS_OPTION = "Lcom/reddit/accessibility/AutoplayVideoPreviewsOption;"
internal const val VIDEO_AUTOPLAY_FLAG = "Lcom/reddit/domain/media/model/VideoAutoPlaySettingsFlag;"
internal const val MEDIA_AUTOPLAY_USECASE = "Lcom/reddit/domain/media/usecase/f;"
internal const val DOMAIN_LINK = "Lcom/reddit/domain/model/Link;"
internal const val AUTOPLAY_SETTINGS = "Lapp/morphe/extension/reddit/RedditPatchSettings;"

// Returns the forced value only while the "Disable video & GIF autoplay" switch is on; otherwise falls through to
// Reddit's own code. It writes v0, which execute() checks is a local (not a parameter) in each target.
private fun forcedReturn(type: String, value: String) = """
    invoke-static {}, $AUTOPLAY_SETTINGS->isDisableAutoplayEnabled()Z
    move-result v0
    if-eqz v0, :reddit_autoplay
    sget-object v0, $type->$value:$type
    return-object v0
    :reddit_autoplay
    nop
""".trimIndent()

internal data class DisableAutoplayTargets(
    val mediaAutoplayGetter: Method,
    val previewAutoplayGetter: Method,
    val linkPdpAutoplay: Method,
)

internal fun resolveDisableAutoplayTargets(classes: Collection<ClassDef>): DisableAutoplayTargets {
    val byType = classes.associateBy { it.type }

    val useCaseCls = byType[MEDIA_AUTOPLAY_USECASE]
        ?: throw PatchException("Missing media autoplay use-case: $MEDIA_AUTOPLAY_USECASE")
    val mediaAutoplayGetter = useCaseCls.methods.singleOrNull {
        it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == VIDEO_AUTOPLAY_FLAG
    } ?: throw PatchException("Expected unique a()VideoAutoPlaySettingsFlag in $MEDIA_AUTOPLAY_USECASE")

    // The getter lives in an obfuscated grab-bag class (yed0 in build 2649050, joo in 2649001), so find it by
    // signature: the only (String)AutoplayVideoPreviewsOption method besides the enum's own valueOf.
    val previewAutoplayGetter = classes.singleMethod("preview autoplay getter (String)AutoplayVideoPreviewsOption") { cls, m ->
        cls.type != AUTOPLAY_PREVIEWS_OPTION && m.params == listOf("Ljava/lang/String;") &&
            m.returnType == AUTOPLAY_PREVIEWS_OPTION
    }

    val linkCls = byType[DOMAIN_LINK]
        ?: throw PatchException("Missing domain Link model: $DOMAIN_LINK")
    val linkPdpAutoplay = linkCls.methods.singleOrNull {
        it.name == "isPdpAutoplayAllowed" && it.parameterTypes.isEmpty() && it.returnType == "Z"
    } ?: throw PatchException("Expected unique isPdpAutoplayAllowed()Z in $DOMAIN_LINK")

    return DisableAutoplayTargets(mediaAutoplayGetter, previewAutoplayGetter, linkPdpAutoplay)
}

@Suppress("unused")
val disableAutoplayPatch = patch(
    name = "Disable video autoplay",
    description = "Stops videos and GIF previews playing by themselves in feeds and on post pages. Can be switched off " +
        "in redditpatch settings.",
    default = true,
) {
    category("Feed")
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    execute {
        val targets = resolveDisableAutoplayTargets(allClasses())
        for (target in listOf(targets.mediaAutoplayGetter, targets.previewAutoplayGetter)) {
            // forcedReturn() writes v0, so it must be a local register, not a parameter.
            val impl = target.implementation ?: throw PatchException("${target.name} has no body")
            val thisReg = if (AccessFlags.STATIC.isSet(target.accessFlags)) 0 else 1
            val paramRegs = target.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } + thisReg
            if (impl.registerCount <= paramRegs) {
                throw PatchException("${target.definingClass}.${target.name} has no free local register")
            }
        }
        mutable(targets.mediaAutoplayGetter).addInstructions(0, forcedReturn(VIDEO_AUTOPLAY_FLAG, "NEVER"))
        mutable(targets.previewAutoplayGetter).addInstructions(0, forcedReturn(AUTOPLAY_PREVIEWS_OPTION, "Never"))

        val linkMethod = mutable(targets.linkPdpAutoplay)
        // isPdpAutoplayAllowed() is just `iget-boolean v0, p0, ...; return v0` with v0 == p0 (one register), so
        // there is no spare register: filter the value right before it is returned instead.
        val linkInsns = linkMethod.instructions.toList()
        if (linkInsns.size != 2 || linkInsns[0].opcode != Opcode.IGET_BOOLEAN || linkInsns[1].opcode != Opcode.RETURN) {
            throw PatchException("Unexpected isPdpAutoplayAllowed()Z body in $DOMAIN_LINK")
        }
        val resultReg = (linkInsns[1] as OneRegisterInstruction).registerA
        linkMethod.addInstructions(
            1,
            """
                invoke-static { v$resultReg }, $AUTOPLAY_SETTINGS->filterPdpAutoplay(Z)Z
                move-result v$resultReg
            """.trimIndent(),
        )
    }
}
