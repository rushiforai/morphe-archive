/*
 * KazeXor Patches - Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/ads/BlockInAppMessagesPatch.kt
// Kotlin / Morphe Patcher / Blocks Spotify's Client Messaging Platform (CMP) in-app messages (upsell popups).
// Own RE of 9.2.8.2987 (dexlib2 over the real APK). The CMP effect handler
// `...clientmessagingplatformsdkimpl.domain.effecthandlers.PrepareMessageViewEffectHandlerImpl$transformer$1$1`
// is an RxJava Function<Effect, Event> whose `apply(Effect): Event` dispatches on `Format`
// (Banner/BottomSheet/Fullscreen/InlineCard/Modal/SnackBar/Tooltip/WebView) and, on failure, builds
// `new <DiscardEvent>(RequestKey, CreativeMessage, DiscardReason)` wrapped in a result event.
// We feed the state machine its OWN discard path: at method entry (when the runtime switch is on) we return that
// same wrapped discard event with DiscardReason.PresentationFailed, so no view is prepared or shown and the
// mobius loop is never left waiting. All obfuscated names (p.sdd, p.hfq0, p.os01, p.med) are resolved
// structurally from the method's own instructions. Static/dexlib2 verified; see the engineering report.
package app.zaxor.patches.spotify.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_ADS
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil

private const val CMP = "Lcom/spotify/messaging/clientmessagingplatform/clientmessagingplatformsdk/"
internal const val CMP_TOKEN = "${CMP}api/models/MessageResponseToken;"
internal const val CMP_REQUEST = "${CMP}api/models/MessageRequest;"
internal const val CMP_CREATIVE = "${CMP}data/models/Message\$CreativeMessage;"
internal const val CMP_DISCARD = "${CMP}api/models/DiscardReason;"
internal const val CMP_PRESENTATION_FAILED = "${CMP}api/models/DiscardReason\$PresentationFailed;"
internal const val CMP_FORMAT_MODAL = "${CMP}api/models/ui/Format\$Modal;"
internal const val CMP_FORMAT_BANNER = "${CMP}api/models/ui/Format\$Banner;"
private const val STRING = "Ljava/lang/String;"
private const val CONTEXT = "Landroid/content/Context;"
private const val OBJECT = "Ljava/lang/Object;"

/** Everything needed to synthesise the SDK's own discard event; all values come from the target's bytecode. */
internal class PresentationHook(
    val paramType: String,
    val ctxField: String,
    val tokenField: String,
    val rfdBuilder: String,
    val rfdType: String,
    val discardEventType: String,
    val wrapperType: String,
    val wrapperParam: String,
)

private fun Instruction.typeRef(op: Opcode): String? =
    if (opcode == op) ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type else null

/** Resolves the hook from `apply(Effect): Event`, or null when [m] is not that method. */
internal fun resolvePresentationHook(m: Method): PresentationHook? {
    if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.size != 1) return null
    val param = m.parameterTypes[0].toString()
    if (m.returnType == OBJECT || param == OBJECT) return null
    val insns = m.implementation?.instructions?.toList() ?: return null
    val instanceOf = insns.mapNotNull { it.typeRef(Opcode.INSTANCE_OF) }.toSet()
    val created = insns.mapNotNull { it.typeRef(Opcode.NEW_INSTANCE) }.toSet()
    if (CMP_FORMAT_MODAL !in instanceOf || CMP_FORMAT_BANNER !in instanceOf || CMP_PRESENTATION_FAILED !in created) return null

    val fields = insns.filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
        .filter { it.definingClass == param }
    val ctx = fields.firstOrNull { it.type == CONTEXT } ?: return null
    val token = fields.firstOrNull { it.type == CMP_TOKEN } ?: return null

    val calls = insns.filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_DIRECT }
        .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
    val builder = calls.firstOrNull {
        it.parameterTypes.map(CharSequence::toString) == listOf(CMP_REQUEST, STRING) && it.returnType != "V"
    } ?: return null
    val discardCtor = calls.firstOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
            listOf(builder.returnType, CMP_CREATIVE, CMP_DISCARD)
    } ?: return null
    val wrapperCtor = calls.lastOrNull {
        it.name == "<init>" && it.parameterTypes.size == 1 && it.definingClass != discardCtor.definingClass &&
            !it.definingClass.startsWith("Ljava/") && !it.definingClass.startsWith(CMP) &&
            it.parameterTypes[0].toString() != STRING
    } ?: return null
    return PresentationHook(
        param, ReferenceUtil.getFieldDescriptor(ctx), ReferenceUtil.getFieldDescriptor(token),
        ReferenceUtil.getMethodDescriptor(builder), builder.returnType, discardCtor.definingClass,
        wrapperCtor.definingClass, wrapperCtor.parameterTypes[0].toString(),
    )
}

internal fun isPresentationApply(m: Method) = resolvePresentationHook(m) != null

internal fun buildBlockSmali(h: PresentationHook): String {
    val ext = "${EXTENSION_PREFIX}SpotifyInAppMessages;->shouldBlock($CONTEXT)Z"
    return """
        move-object/from16 v0, p1
        iget-object v1, v0, ${h.ctxField}
        invoke-static {v1}, $ext
        move-result v1
        if-eqz v1, :zx_pass
        iget-object v0, v0, ${h.tokenField}
        invoke-virtual {v0}, $CMP_TOKEN->getMessageRequest()$CMP_REQUEST
        move-result-object v1
        invoke-virtual {v0}, $CMP_TOKEN->getRequestId()$STRING
        move-result-object v2
        invoke-static {v1, v2}, ${h.rfdBuilder}
        move-result-object v1
        invoke-virtual {v0}, $CMP_TOKEN->getMessageData()$CMP_CREATIVE
        move-result-object v0
        new-instance v2, $CMP_PRESENTATION_FAILED
        const-string v3, "Blocked by KazeXor"
        invoke-direct {v2, v3}, $CMP_PRESENTATION_FAILED-><init>($STRING)V
        new-instance v3, ${h.discardEventType}
        invoke-direct {v3, v1, v0, v2}, ${h.discardEventType}-><init>(${h.rfdType}$CMP_CREATIVE$CMP_DISCARD)V
        new-instance v4, ${h.wrapperType}
        invoke-direct {v4, v3}, ${h.wrapperType}-><init>(${h.wrapperParam})V
        return-object v4
        :zx_pass
        nop
    """.trimIndent()
}

@Suppress("unused")
val blockInAppMessagesPatch = patch(
    name = "Suppress Spotify in-app promo modals",
    description = "Stops Spotify's in-app message platform (upsell/promo popups, banners, bottom sheets) from showing.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.BLOCK_IN_APP_MESSAGES)
        var patched = 0
        classDefForEach { cd ->
            val target = cd.methods.firstOrNull(::isPresentationApply) ?: return@classDefForEach
            val hook = resolvePresentationHook(target)!!
            val locals = (target.implementation?.registerCount ?: 0) - 2
            if (locals < 5) throw PatchException("Not enough free registers in ${cd.type}")
            mutableClassDefBy(cd).methods.first { it == target }.addInstructions(0, buildBlockSmali(hook))
            patched++
        }
        if (patched != 1) throw PatchException("Expected exactly 1 CMP presentation method, found $patched")
    }
}