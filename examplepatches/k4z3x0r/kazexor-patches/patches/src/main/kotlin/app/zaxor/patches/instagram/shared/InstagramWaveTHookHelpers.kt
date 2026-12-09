// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramWaveTHookHelpers.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Idempotent Wave T bytecode hook helpers (zero LX/*, zero 0x7f)

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_T_INNOVATIONS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_T_SUPERSET_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val IGDS_BANNER_DESC = "Lcom/instagram/igds/components/banner/IgdsBanner;"
private const val URL_HANDLER_DESC = "Lcom/instagram/url/UrlHandlerActivity;"
private const val SHARE_HANDLER_DESC = "Lcom/instagram/share/handleractivity/ShareHandlerActivity;"
private const val SAVED_COLLECTION_DESC = "Lcom/instagram/save/model/SavedCollection;"

/**
 * Hooks IgdsBanner.setBody(CharSequence, Boolean)V exactly once per patching session so Wave T
 * surface blockers (Zero-Rating, Schools, Friend Map, Boost, Avatar, GenAI) suppress nag banners
 * right at bind time without any hardcoded resource IDs or Redex class names.
 */
internal fun ensureWaveTIgdsBannerHook() {
    val state = igRunState()
    if (state.waveTIgdsBannerHooked) return
    state.waveTIgdsBannerHooked = true
    val cls = mutableClassDefByOrNull(IGDS_BANNER_DESC) ?: return
    val setBody = cls.methods.firstOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.name == "setBody" &&
            m.returnType == "V" &&
            m.parameterTypes.map(Any::toString) == listOf("Ljava/lang/CharSequence;", "Ljava/lang/Boolean;") &&
            m.implementation != null &&
            0 !in m.igJumpTargets()
    } ?: return
    setBody.addInstructions(
        0,
        "invoke-static/range { p0 .. p1 }, $WAVE_T_SUPERSET_CLASS->onIgdsBannerSetBody(Landroid/view/View;Ljava/lang/CharSequence;)V",
    )
}

/**
 * Hooks UrlHandlerActivity.onCreate(Bundle)V & onNewIntent(Intent)V and ShareHandlerActivity.onCreate(Bundle)V
 * exactly once per patching session for both incoming tracking-param sanitization and DM phishing/lookalike link shielding.
 */
internal fun ensureWaveTUrlHandlerHook() {
    val state = igRunState()
    if (!state.waveTUrlHandlerHooked) {
        state.waveTUrlHandlerHooked = true
        mutableClassDefByOrNull(URL_HANDLER_DESC)?.let { cls ->
            cls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == "onCreate" &&
                    m.returnType == "V" &&
                    m.parameterTypes.map(Any::toString) == listOf("Landroid/os/Bundle;") &&
                    m.implementation != null &&
                    0 !in m.igJumpTargets()
            }?.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $WAVE_T_SUPERSET_CLASS->sanitizeIncomingIntent(Landroid/app/Activity;)V
                    invoke-static/range { p0 .. p0 }, $WAVE_T_INNOVATIONS_CLASS->inspectAndGuardIntent(Landroid/app/Activity;)V
                """.trimIndent(),
            )
            cls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == "onNewIntent" &&
                    m.returnType == "V" &&
                    m.parameterTypes.map(Any::toString) == listOf("Landroid/content/Intent;") &&
                    m.implementation != null &&
                    0 !in m.igJumpTargets()
            }?.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $WAVE_T_SUPERSET_CLASS->sanitizeRawIntent(Landroid/content/Intent;)V
                    invoke-static/range { p0 .. p1 }, $WAVE_T_INNOVATIONS_CLASS->inspectAndGuardIntent(Landroid/app/Activity;Landroid/content/Intent;)V
                """.trimIndent(),
            )
        }
    }
    if (!state.waveTShareHandlerHooked) {
        state.waveTShareHandlerHooked = true
        mutableClassDefByOrNull(SHARE_HANDLER_DESC)?.let { cls ->
            cls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == "onCreate" &&
                    m.returnType == "V" &&
                    m.parameterTypes.map(Any::toString) == listOf("Landroid/os/Bundle;") &&
                    m.implementation != null &&
                    0 !in m.igJumpTargets()
            }?.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $WAVE_T_SUPERSET_CLASS->sanitizeIncomingIntent(Landroid/app/Activity;)V
                    invoke-static/range { p0 .. p0 }, $WAVE_T_INNOVATIONS_CLASS->inspectAndGuardIntent(Landroid/app/Activity;)V
                """.trimIndent(),
            )
        }
    }
}

/**
 * Structurally locates the unique non-constructor, non-static void method on SavedCollection
 * taking a single Media parameter that stores it into a SavedCollection Media field
 * (zero hardcoded Redex method name, strictly excludes <init> to guarantee ART verification).
 */
internal fun ensureWaveTSavedCollectionHook() {
    val state = igRunState()
    if (state.waveTSavedCollectionHooked) return
    state.waveTSavedCollectionHooked = true
    val cls = mutableClassDefByOrNull(SAVED_COLLECTION_DESC) ?: return
    val addMedia = cls.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            !AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
            m.name != "<init>" &&
            m.name != "<clinit>" &&
            m.returnType == "V" &&
            m.parameterTypes.map(Any::toString) == listOf(MEDIA_CLASS_IG) &&
            m.implementation != null &&
            0 !in m.igJumpTargets() &&
            m.implementation!!.instructions.any { ins ->
                ins.opcode == Opcode.IPUT_OBJECT &&
                    (ins as? ReferenceInstruction)?.reference?.let { ref ->
                        ref is FieldReference &&
                            ref.definingClass == SAVED_COLLECTION_DESC &&
                            ref.type == MEDIA_CLASS_IG
                    } == true
            }
    }.singleOrNull() ?: return
    addMedia.addInstructions(
        0,
        "invoke-static/range { p0 .. p1 }, $WAVE_T_INNOVATIONS_CLASS->onSavedCollectionAddMedia(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
}
