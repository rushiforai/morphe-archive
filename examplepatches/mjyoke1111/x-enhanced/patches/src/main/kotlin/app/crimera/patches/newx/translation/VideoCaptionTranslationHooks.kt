package app.crimera.patches.newx.translation

import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.isAssignableTo
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.newx.models.patchBridge
import app.crimera.patches.newx.models.requireBridge
import app.crimera.patches.newx.utils.expandRegistersOnOwner
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMMON_TEXT_PACKAGE = "Lcom/x/ui/common/text/"
private const val VIDEO_TAB_PACKAGE = "Lcom/x/video/tab/"
private const val MEDIA_GALLERY_PACKAGE = "Lcom/x/media/"
private const val MINIPROFILE_PACKAGE = "Lcom/x/profile/miniprofile/"
private const val PROFILE_PACKAGE = "Lcom/x/profile/"
private const val ARTICLE_CONTENT_PACKAGE = "Lcom/x/article/content/"
private const val VIDEO_TRANSLATOR_DESCRIPTOR =
    "Lapp/morphe/extension/newx/translation/VideoCaptionTranslator;"
private const val POST_ENTITY_SPANNER_DESCRIPTOR =
    "Lapp/morphe/extension/newx/translation/PostEntitySpanner;"
private const val VIDEO_OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val VIDEO_STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val VIDEO_LIST_DESCRIPTOR = "Ljava/util/List;"
private const val VIDEO_FUNCTION1_DESCRIPTOR = "Lkotlin/jvm/functions/Function1;"
private const val VIDEO_MODIFIER_DESCRIPTOR = "Landroidx/compose/ui/Modifier;"
private const val VIDEO_COMPOSER_DESCRIPTOR = "Landroidx/compose/runtime/Composer;"

/**
 * Hooks X's fullscreen immersive video player ({@code com.x.video.tab}), fullscreen photo/media
 * gallery viewer ({@code com.x.media}), and Compose bio cards ({@code com.x.profile.miniprofile},
 * {@code com.x.profile}, {@code com.x.article.content}) right before their flat-entity text
 * composable calls ({@code com.x.ui.common.text}) so captions and bios translate inline with
 * re-spanned clickable entities and synchronized {@code DisplayTextRange}.
 */
internal fun patchVideoCaptionAutoTranslation() {
    val (rangeDescriptor, entityListDescriptor) = resolveQuoteDisplayAndEntityModels()

    val flatTextMatch = Fingerprint(
        definingClass = COMMON_TEXT_PACKAGE,
        returnType = "V",
        custom = { method, _ ->
            if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
            val params = method.parameterTypes.map(CharSequence::toString)
            params.size >= 20 &&
                params[0] == VIDEO_STRING_DESCRIPTOR &&
                params[1] == VIDEO_FUNCTION1_DESCRIPTOR &&
                isAssignableTo(params[2], VIDEO_LIST_DESCRIPTOR) &&
                params[3] == VIDEO_MODIFIER_DESCRIPTOR &&
                params[4] == rangeDescriptor &&
                params.contains(VIDEO_COMPOSER_DESCRIPTOR)
        },
    ).scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX flat-entity text composable", matches)
    }
    val flatTextSmali = flatTextMatch.originalMethod.toMethodReference().toString()

    val videoTabMatches = Fingerprint(
        definingClass = VIDEO_TAB_PACKAGE,
        filters = listOf(methodCall(smali = flatTextSmali)),
    ).scopedMatchAllOrNull().orEmpty()
    if (videoTabMatches.isEmpty()) {
        throw PatchException("NewX video-tab caption callers not found in $VIDEO_TAB_PACKAGE")
    }

    val mediaGalleryMatches = Fingerprint(
        definingClass = MEDIA_GALLERY_PACKAGE,
        filters = listOf(methodCall(smali = flatTextSmali)),
    ).scopedMatchAllOrNull().orEmpty()
    if (mediaGalleryMatches.isEmpty()) {
        throw PatchException("NewX media gallery caption callers not found in $MEDIA_GALLERY_PACKAGE")
    }

    val bioMatches = buildList {
        addAll(
            Fingerprint(
                definingClass = MINIPROFILE_PACKAGE,
                filters = listOf(methodCall(smali = flatTextSmali)),
            ).scopedMatchAllOrNull().orEmpty(),
        )
        addAll(
            Fingerprint(
                definingClass = PROFILE_PACKAGE,
                filters = listOf(methodCall(smali = flatTextSmali)),
                custom = { _, classDef ->
                    classDef.type.removePrefix(PROFILE_PACKAGE).indexOf('/') < 0
                },
            ).scopedMatchAllOrNull().orEmpty(),
        )
        addAll(
            Fingerprint(
                definingClass = ARTICLE_CONTENT_PACKAGE,
                filters = listOf(methodCall(smali = flatTextSmali)),
            ).scopedMatchAllOrNull().orEmpty(),
        )
    }
    if (bioMatches.isEmpty()) {
        throw PatchException("NewX bio caption callers not found")
    }

    val allEntitiesField = requireExactlyOne(
        "NewX PostEntityList allEntities field in $VIDEO_TAB_PACKAGE",
        buildList {
            for (match in videoTabMatches) {
                for (ins in match.originalMethod.implementation?.instructions ?: emptyList()) {
                    if (ins.opcode != Opcode.IGET_OBJECT) continue
                    val field = ins.getReference<FieldReference>() ?: continue
                    if (field.definingClass == entityListDescriptor &&
                        isAssignableTo(field.type, VIDEO_LIST_DESCRIPTOR)
                    ) {
                        add(field)
                    }
                }
            }
        }.distinctBy { it.toString() },
    )
    exposeField(allEntitiesField)

    val spannerClass = mutableClassDefBy(POST_ENTITY_SPANNER_DESCRIPTOR)
    val readAllBridge = spannerClass.requireBridge(
        "readAllEntities",
        VIDEO_OBJECT_DESCRIPTOR,
        VIDEO_LIST_DESCRIPTOR,
    )
    readAllBridge.patchBridge {
        val reg = readAllBridge.p0Register
        checkCast(reg, entityListDescriptor)
        iget(reg, reg, allEntitiesField)
        returnObject(reg)
    }

    val videoHooked = hookFlatEntityTextCallers(
        matches = videoTabMatches,
        flatTextSmali = flatTextSmali,
        rangeDescriptor = rangeDescriptor,
        translatorMethodName = "translateVideoCaption",
        label = "video-tab caption",
    )
    if (videoHooked < 3) {
        throw PatchException("Expected at least 3 video-tab caption sites, found $videoHooked")
    }

    val mediaHooked = hookFlatEntityTextCallers(
        matches = mediaGalleryMatches,
        flatTextSmali = flatTextSmali,
        rangeDescriptor = rangeDescriptor,
        translatorMethodName = "translateVideoCaption",
        label = "media-gallery caption",
    )
    if (mediaHooked < 1) {
        throw PatchException("Expected at least 1 media-gallery caption site, found $mediaHooked")
    }

    val bioHooked = hookFlatEntityTextCallers(
        matches = bioMatches,
        flatTextSmali = flatTextSmali,
        rangeDescriptor = rangeDescriptor,
        translatorMethodName = "translateBioCaption",
        label = "bio caption",
    )
    if (bioHooked < 3) {
        throw PatchException("Expected at least 3 bio caption sites, found $bioHooked")
    }
}

private fun hookFlatEntityTextCallers(
    matches: List<Match>,
    flatTextSmali: String,
    rangeDescriptor: String,
    translatorMethodName: String,
    label: String,
): Int {
    var hookedSites = 0
    for (match in matches) {
        val originalMethod = match.method
        val preCloneCallCount = originalMethod.instructions.count { ins ->
            ins.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ins.getReference<MethodReference>()?.toString() == flatTextSmali
        }
        if (preCloneCallCount == 0) continue

        val originalRegisterCount = originalMethod.implementation?.registerCount
            ?: throw PatchException("NewX $label method has no implementation: $originalMethod")
        val resReg = originalRegisterCount
        val scratch1 = originalRegisterCount + 1
        val scratch2 = originalRegisterCount + 2
        if (scratch2 > 255) {
            throw PatchException(
                "NewX $label scratch register exceeds 8-bit Dalvik limit: v$scratch2",
            )
        }

        // Expand registers with 3 contiguous scratch locals below the shifted parameter block so
        // invokeStatic emits invoke-static/range directly without needing 4-bit registers.
        val method = originalMethod.expandRegistersOnOwner(
            mutableClassDefBy(originalMethod.definingClass),
            originalMethod.numberOfParameterRegisters + 3,
        )
        val callIndices = method.instructions.withIndex()
            .filter { (_, ins) ->
                ins.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ins.getReference<MethodReference>()?.toString() == flatTextSmali
            }
            .map { it.index }
            .asReversed()
        if (callIndices.size != preCloneCallCount) {
            throw PatchException(
                "Expected $preCloneCallCount $label call(s) after clone in $method, found ${callIndices.size}",
            )
        }

        for (callIndex in callIndices) {
            val startReg = (method.instructions[callIndex] as RegisterRangeInstruction).startRegister
            val textReg = startReg
            val entitiesReg = startReg + 2
            val rangeReg = startReg + 4
            method.insertHook(
                index = callIndex,
                relocateBranchTargets = true,
            ) {
                move(resReg, textReg, VIDEO_STRING_DESCRIPTOR)
                move(scratch1, rangeReg, VIDEO_OBJECT_DESCRIPTOR)
                move(scratch2, entitiesReg, VIDEO_LIST_DESCRIPTOR)
                invokeStatic(
                    methodReference(
                        "$VIDEO_TRANSLATOR_DESCRIPTOR->$translatorMethodName(" +
                            "$VIDEO_STRING_DESCRIPTOR$VIDEO_OBJECT_DESCRIPTOR$VIDEO_LIST_DESCRIPTOR)$VIDEO_OBJECT_DESCRIPTOR",
                    ),
                    resReg,
                    scratch1,
                    scratch2,
                )
                moveResult(resReg, VIDEO_OBJECT_DESCRIPTOR)
                ifEqz(resReg, Target.Original)

                invokeStatic(
                    methodReference(
                        "$VIDEO_TRANSLATOR_DESCRIPTOR->resultText($VIDEO_OBJECT_DESCRIPTOR)$VIDEO_STRING_DESCRIPTOR",
                    ),
                    resReg,
                )
                moveResult(scratch1, VIDEO_STRING_DESCRIPTOR)
                move(textReg, scratch1, VIDEO_STRING_DESCRIPTOR)

                invokeStatic(
                    methodReference(
                        "$VIDEO_TRANSLATOR_DESCRIPTOR->resultEntities($VIDEO_OBJECT_DESCRIPTOR)$VIDEO_LIST_DESCRIPTOR",
                    ),
                    resReg,
                )
                moveResult(scratch1, VIDEO_LIST_DESCRIPTOR)
                checkCast(scratch1, VIDEO_LIST_DESCRIPTOR)
                move(entitiesReg, scratch1, VIDEO_LIST_DESCRIPTOR)

                // Guard rangeReg with ifEqz so const/4 0 (null DisplayTextRange) is never overwritten.
                move(scratch1, rangeReg, VIDEO_OBJECT_DESCRIPTOR)
                ifEqz(scratch1, Target.Original)
                invokeStatic(
                    methodReference(
                        "$VIDEO_TRANSLATOR_DESCRIPTOR->resultDisplayTextRange($VIDEO_OBJECT_DESCRIPTOR)$VIDEO_OBJECT_DESCRIPTOR",
                    ),
                    resReg,
                )
                moveResult(scratch1, VIDEO_OBJECT_DESCRIPTOR)
                checkCast(scratch1, rangeDescriptor)
                move(rangeReg, scratch1, rangeDescriptor)
            }
            hookedSites++
        }
    }
    return hookedSites
}
