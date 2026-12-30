package app.crimera.patches.newx.timeline

import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.settings.choice
import app.crimera.patches.settings.multiChoice
import app.crimera.patches.newx.models.ModelFieldAccessor
import app.crimera.patches.newx.models.fieldForBooleanToStringLabel
import app.crimera.patches.newx.models.fieldForToStringLabel
import app.crimera.patches.newx.models.resolvedNewXPostModels
import app.crimera.patches.newx.models.resolveFieldAccessor
import app.crimera.patches.newx.models.resolvedNewXTimelineModels
import app.crimera.patches.newx.models.newXPostModelResolutionPatch
import app.crimera.patches.newx.models.newXTimelineModelAdapterPatch
import app.crimera.patches.newx.timeline.postfilter.fieldForToStringLabelViaBuilderHelper
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.TIMELINE_FILTER_DESCRIPTOR
import app.crimera.bytecode.Block
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.patches.common.scopedMatchAll
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.util.cloneMutable
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.p0Register

@Suppress("unused")
val newXHideAiGeneratedPostsPatch =
    patch(
        name = "NewX: Hide AI-generated posts",
        description = "Hides selected AI-generated posts from NewX timelines.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXTimelineModelAdapterPatch, newXPostModelResolutionPatch, newXTimelineFilterPatch)

        val aiSourcesToHide =
            newXSettings {
                category(Categories.CONTENT) {
                    multiChoice(
                        id = "newx.content.hide_ai_generated_posts",
                        strings = settingStrings("piko_newx_hide_ai_generated_posts"),
                        order = 300,
                        defaultValue = emptySet(),
                        options =
                            listOf(
                                choice("UserMarked", "piko_newx_hide_ai_generated_posts_user_marked"),
                                choice("AutoDetected", "piko_newx_hide_ai_generated_posts_auto_detected"),
                                choice("SourceNotIdentified", "piko_newx_hide_ai_generated_posts_source_not_identified"),
                            ),
                    )
                }
            }

        execute {
            val accessors = resolveAiDisclosureAccessors()
            patchAiDisclosureAccessors(accessors)

        }
    }

private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val CONTENT_DISCLOSURE_HELPER = "getContentDisclosure"
private const val WRAPPER_CONTENT_DISCLOSURE_HELPER = "getWrapperContentDisclosure"
private const val QUOTED_CONTENT_DISCLOSURE_HELPER = "getQuotedContentDisclosure"
private const val HAS_AI_DISCLOSURE_HELPER = "hasAiGeneratedDisclosure"
private const val SOURCE_HELPER = "getAiDetectionSource"
private const val NO_CONTEXTUAL_POST_RESULT_LABEL = "piko_newx_no_contextual_post_result"
private const val USE_DIRECT_CANONICAL_LABEL = "piko_newx_ai_use_direct_canonical"
private const val HAVE_CANONICAL_LABEL = "piko_newx_ai_have_canonical"
private const val CHECK_DIRECT_QUOTED_LABEL = "piko_newx_ai_check_direct_quoted"
private const val CHECK_QUOTED_TYPE_LABEL = "piko_newx_ai_check_quoted_type"
private const val DISCLOSURE_NULL_LABEL = "piko_newx_ai_disclosure_null"

private object ContentDisclosureModelFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/",
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("ContentDisclosure(hasPaidPromotionDisclosure=")),
)

private object ContextualPostToStringFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/",
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("ContextualPost(canonicalPost="), string(", quotedPost=")),
)

private object RepostedPostToStringFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/",
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("RePostedPost(canonicalPost="), string(", quotedPost=")),
)

private data class AiDisclosureAccessors(
    val timelinePostDescriptor: String,
    val timelinePostResult: ModelFieldAccessor,
    val contextualPostDescriptor: String,
    val contextualCanonicalPost: ModelFieldAccessor,
    val contextualRepostedPost: ModelFieldAccessor,
    val contextualQuotedPost: ModelFieldAccessor,
    val repostedPostDescriptor: String,
    val repostedCanonicalPost: ModelFieldAccessor,
    val repostedQuotedPost: ModelFieldAccessor,
    val canonicalPostDescriptor: String,
    val canonicalContentDisclosure: ModelFieldAccessor,
    val contentDisclosureDescriptor: String,
    val hasAiDisclosure: ModelFieldAccessor,
    val source: ModelFieldAccessor,
)

private fun resolveAiDisclosureAccessors(): AiDisclosureAccessors {
    // Disclosure models may expose fields directly or through generated getters.
    val contentDisclosureMatch =
        requireExactlyOne(
            "NewX content disclosure model",
            ContentDisclosureModelFingerprint.scopedMatchAll(),
        )
    val contentDisclosureDescriptor = contentDisclosureMatch.classDef.type
    val contentDisclosureClass = mutableClassDefBy(contentDisclosureDescriptor)
    val hasAiDisclosureField =
        contentDisclosureMatch.originalMethod.fieldForToStringLabelViaBuilderHelper(
            ", hasAIGeneratedDisclosure=",
            ::classDefByOrNull,
        )
            ?: contentDisclosureMatch.originalMethod.fieldForToStringLabelViaBuilderHelper(
                ", hasAiGeneratedDisclosure=",
                ::classDefByOrNull,
            )
            ?: runCatching { contentDisclosureMatch.fieldForBooleanToStringLabel(", hasAIGeneratedDisclosure=") }
                .getOrNull()
            ?: contentDisclosureMatch.fieldForBooleanToStringLabel(", hasAiGeneratedDisclosure=")
    val sourceField =
        requireExactlyOne(
            "NewX content-disclosure source field",
            contentDisclosureClass.fields.filter { field ->
                !AccessFlags.STATIC.isSet(field.accessFlags) &&
                    field.type.startsWith("L") &&
                    field.type.endsWith(";")
            },
        )
    val hasAiDisclosureAccessor =
        contentDisclosureClass.resolveFieldAccessor(hasAiDisclosureField, "AI disclosure")
    val sourceAccessor =
        contentDisclosureClass.resolveFieldAccessor(sourceField, "AI disclosure source")

    val timelineModels = resolvedNewXTimelineModels()
    val timelinePostClass = mutableClassDefBy(timelineModels.postDescriptor)
    val timelinePostResultAccessor =
        timelinePostClass.resolveFieldAccessor(timelineModels.postResultField, "timeline post result")
    val postModels = resolvedNewXPostModels()

    val contextualPostClass = mutableClassDefBy(postModels.contextualPostDescriptor)
    val contextualPostToString =
        requireExactlyOne(
            "NewX contextual post toString",
            ContextualPostToStringFingerprint.scopedMatchAll(),
        )
    val contextualQuotedPostField = contextualPostToString.fieldForToStringLabel(", quotedPost=")

    val repostedPostDescriptor = postModels.contextualRepostedPostField.type
    val repostedPostClass = mutableClassDefBy(repostedPostDescriptor)
    val repostedPostToString =
        requireExactlyOne(
            "NewX reposted post toString",
            RepostedPostToStringFingerprint.scopedMatchAll(),
        )
    val repostedQuotedPostField = repostedPostToString.fieldForToStringLabel(", quotedPost=")

    val canonicalPostClass = mutableClassDefBy(postModels.canonicalPostDescriptor)
    val canonicalContentDisclosureField =
        requireExactlyOne(
            "NewX canonical-post content-disclosure field",
            canonicalPostClass.fields.filter { field ->
                field.type == contentDisclosureDescriptor && !AccessFlags.STATIC.isSet(field.accessFlags)
            },
        )

    val contextualCanonicalPostAccessor =
        contextualPostClass.resolveFieldAccessor(
            postModels.contextualCanonicalPostField,
            "contextual canonical post",
        )
    val contextualRepostedPostAccessor =
        contextualPostClass.resolveFieldAccessor(
            postModels.contextualRepostedPostField,
            "contextual reposted post",
        )
    val contextualQuotedPostAccessor =
        contextualPostClass.resolveFieldAccessor(
            contextualQuotedPostField,
            "contextual quoted post",
        )
    val repostedCanonicalPostAccessor =
        repostedPostClass.resolveFieldAccessor(
            postModels.repostedCanonicalPostField,
            "reposted canonical post",
        )
    val repostedQuotedPostAccessor =
        repostedPostClass.resolveFieldAccessor(
            repostedQuotedPostField,
            "reposted quoted post",
        )
    val canonicalContentDisclosureAccessor =
        canonicalPostClass.resolveFieldAccessor(
            canonicalContentDisclosureField,
            "canonical content disclosure",
        )
    if (!sourceField.type.startsWith("L") || !sourceField.type.endsWith(";")) {
        throw PatchException("NewX content disclosure source is not an object: $sourceField")
    }
    if (hasAiDisclosureField.type != "Z") {
        throw PatchException("NewX AI disclosure field is not a boolean: $hasAiDisclosureField")
    }
    return AiDisclosureAccessors(
        timelinePostDescriptor = timelineModels.postDescriptor,
        timelinePostResult = timelinePostResultAccessor,
        contextualPostDescriptor = postModels.contextualPostDescriptor,
        contextualCanonicalPost = contextualCanonicalPostAccessor,
        contextualRepostedPost = contextualRepostedPostAccessor,
        contextualQuotedPost = contextualQuotedPostAccessor,
        repostedPostDescriptor = repostedPostDescriptor,
        repostedCanonicalPost = repostedCanonicalPostAccessor,
        repostedQuotedPost = repostedQuotedPostAccessor,
        canonicalPostDescriptor = postModels.canonicalPostDescriptor,
        canonicalContentDisclosure = canonicalContentDisclosureAccessor,
        contentDisclosureDescriptor = contentDisclosureDescriptor,
        hasAiDisclosure = hasAiDisclosureAccessor,
        source = sourceAccessor,
    )
}

private fun patchAiDisclosureAccessors(accessors: AiDisclosureAccessors) {
    val filterClass = mutableClassDefBy(TIMELINE_FILTER_DESCRIPTOR)

    /**
     * Resolves the single NewX timeline helper [name] and prepares it for injection: a helper that
     * needs register headroom is cloned with [additionalRegisters] registers added on top of its
     * parameter registers, and [replaceBody] empties the release stub before the injected block.
     */
    fun resolveHelper(
        name: String,
        parameters: String,
        returnType: String,
        additionalRegisters: Int = 0,
        replaceBody: Boolean = false,
    ): MutableMethod {
        val matches =
            filterClass.methods.filter { method ->
                method.name == name &&
                    method.parameterTypes.joinToString("") == parameters &&
                    method.returnType == returnType
            }
        if (matches.size != 1) {
            throw PatchException(
                "Expected one NewX timeline helper $name($parameters)$returnType, found " +
                    "${matches.size}: ${matches.joinToString()}",
            )
        }

        val originalMethod = matches.single()
        val method =
            if (additionalRegisters == 0) {
                originalMethod
            } else {
                val clonedMethod =
                    originalMethod.cloneMutable(
                        additionalRegisters = originalMethod.numberOfParameterRegisters + additionalRegisters,
                    )
                filterClass.methods.remove(originalMethod)
                filterClass.methods.add(clonedMethod)
                clonedMethod
            }
        if (replaceBody) {
            val implementation =
                method.implementation
                    ?: throw PatchException("NewX helper $name has no implementation")
            while (implementation.instructions.isNotEmpty()) {
                implementation.removeInstruction(implementation.instructions.lastIndex)
            }
        }
        return method
    }

    // Effective post disclosure (rePostedPost.canonicalPost ?: canonicalPost), null-checking canonicalPost.
    val contentDisclosureHelper =
        resolveHelper(
            name = CONTENT_DISCLOSURE_HELPER,
            parameters = OBJECT_DESCRIPTOR,
            returnType = OBJECT_DESCRIPTOR,
            additionalRegisters = 2,
            replaceBody = true,
        )
    contentDisclosureHelper.insertHook(0, relocateBranchTargets = false) {
        val workRegister = 0
        val typeCheckRegister = 1
        val contextualRegister = 2
        move(workRegister, contentDisclosureHelper.p0Register, OBJECT_DESCRIPTOR)
        ifEqz(workRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        checkCast(workRegister, accessors.timelinePostDescriptor)
        readModelAccessor(accessors.timelinePostResult, workRegister)
        instanceOf(typeCheckRegister, workRegister, accessors.contextualPostDescriptor)
        ifEqz(typeCheckRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        checkCast(workRegister, accessors.contextualPostDescriptor)
        move(contextualRegister, workRegister, OBJECT_DESCRIPTOR)
        readModelAccessor(accessors.contextualRepostedPost, workRegister)
        ifEqz(workRegister, Target.Local(USE_DIRECT_CANONICAL_LABEL))
        checkCast(workRegister, accessors.repostedPostDescriptor)
        readModelAccessor(accessors.repostedCanonicalPost, workRegister)
        ifNez(workRegister, Target.Local(HAVE_CANONICAL_LABEL))
        label(USE_DIRECT_CANONICAL_LABEL)
        move(workRegister, contextualRegister, OBJECT_DESCRIPTOR)
        readModelAccessor(accessors.contextualCanonicalPost, workRegister)
        ifEqz(workRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        label(HAVE_CANONICAL_LABEL)
        checkCast(workRegister, accessors.canonicalPostDescriptor)
        readModelAccessor(accessors.canonicalContentDisclosure, workRegister)
        returnObject(workRegister)
        label(NO_CONTEXTUAL_POST_RESULT_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    // Outer wrapper disclosure for reposts so reposter-side disclosures are also checked.
    val wrapperContentDisclosureHelper =
        resolveHelper(
            name = WRAPPER_CONTENT_DISCLOSURE_HELPER,
            parameters = OBJECT_DESCRIPTOR,
            returnType = OBJECT_DESCRIPTOR,
            additionalRegisters = 2,
            replaceBody = true,
        )
    wrapperContentDisclosureHelper.insertHook(0, relocateBranchTargets = false) {
        val workRegister = 0
        val typeCheckRegister = 1
        val contextualRegister = 2
        move(workRegister, wrapperContentDisclosureHelper.p0Register, OBJECT_DESCRIPTOR)
        ifEqz(workRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        checkCast(workRegister, accessors.timelinePostDescriptor)
        readModelAccessor(accessors.timelinePostResult, workRegister)
        instanceOf(typeCheckRegister, workRegister, accessors.contextualPostDescriptor)
        ifEqz(typeCheckRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        checkCast(workRegister, accessors.contextualPostDescriptor)
        move(contextualRegister, workRegister, OBJECT_DESCRIPTOR)
        readModelAccessor(accessors.contextualRepostedPost, workRegister)
        ifEqz(workRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        move(workRegister, contextualRegister, OBJECT_DESCRIPTOR)
        readModelAccessor(accessors.contextualCanonicalPost, workRegister)
        ifEqz(workRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        checkCast(workRegister, accessors.canonicalPostDescriptor)
        readModelAccessor(accessors.canonicalContentDisclosure, workRegister)
        returnObject(workRegister)
        label(NO_CONTEXTUAL_POST_RESULT_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    // Quoted post disclosure (checking rePostedPost.quotedPost first, then contextualPost.quotedPost).
    val quotedContentDisclosureHelper =
        resolveHelper(
            name = QUOTED_CONTENT_DISCLOSURE_HELPER,
            parameters = OBJECT_DESCRIPTOR,
            returnType = OBJECT_DESCRIPTOR,
            additionalRegisters = 2,
            replaceBody = true,
        )
    quotedContentDisclosureHelper.insertHook(0, relocateBranchTargets = false) {
        val workRegister = 0
        val typeCheckRegister = 1
        val contextualRegister = 2
        move(workRegister, quotedContentDisclosureHelper.p0Register, OBJECT_DESCRIPTOR)
        ifEqz(workRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        checkCast(workRegister, accessors.timelinePostDescriptor)
        readModelAccessor(accessors.timelinePostResult, workRegister)
        instanceOf(typeCheckRegister, workRegister, accessors.contextualPostDescriptor)
        ifEqz(typeCheckRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        checkCast(workRegister, accessors.contextualPostDescriptor)
        move(contextualRegister, workRegister, OBJECT_DESCRIPTOR)
        readModelAccessor(accessors.contextualRepostedPost, workRegister)
        ifEqz(workRegister, Target.Local(CHECK_DIRECT_QUOTED_LABEL))
        checkCast(workRegister, accessors.repostedPostDescriptor)
        readModelAccessor(accessors.repostedQuotedPost, workRegister)
        ifNez(workRegister, Target.Local(CHECK_QUOTED_TYPE_LABEL))
        label(CHECK_DIRECT_QUOTED_LABEL)
        move(workRegister, contextualRegister, OBJECT_DESCRIPTOR)
        readModelAccessor(accessors.contextualQuotedPost, workRegister)
        ifEqz(workRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        label(CHECK_QUOTED_TYPE_LABEL)
        instanceOf(typeCheckRegister, workRegister, accessors.contextualPostDescriptor)
        ifEqz(typeCheckRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        checkCast(workRegister, accessors.contextualPostDescriptor)
        readModelAccessor(accessors.contextualCanonicalPost, workRegister)
        ifEqz(workRegister, Target.Local(NO_CONTEXTUAL_POST_RESULT_LABEL))
        checkCast(workRegister, accessors.canonicalPostDescriptor)
        readModelAccessor(accessors.canonicalContentDisclosure, workRegister)
        returnObject(workRegister)
        label(NO_CONTEXTUAL_POST_RESULT_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    val hasAiDisclosureHelper =
        resolveHelper(
            name = HAS_AI_DISCLOSURE_HELPER,
            parameters = OBJECT_DESCRIPTOR,
            returnType = "Z",
        )
    hasAiDisclosureHelper.insertHook(0, relocateBranchTargets = false) {
        val parameterRegister = hasAiDisclosureHelper.p0Register
        ifEqz(parameterRegister, Target.Local(DISCLOSURE_NULL_LABEL))
        checkCast(parameterRegister, accessors.contentDisclosureDescriptor)
        readModelAccessor(accessors.hasAiDisclosure, parameterRegister)
        returnValue(parameterRegister)
        label(DISCLOSURE_NULL_LABEL)
        constInt(parameterRegister, 0)
        returnValue(parameterRegister)
    }

    val sourceHelper =
        resolveHelper(
            name = SOURCE_HELPER,
            parameters = OBJECT_DESCRIPTOR,
            returnType = OBJECT_DESCRIPTOR,
        )
    sourceHelper.insertHook(0, relocateBranchTargets = false) {
        val parameterRegister = sourceHelper.p0Register
        ifEqz(parameterRegister, Target.Local(DISCLOSURE_NULL_LABEL))
        checkCast(parameterRegister, accessors.contentDisclosureDescriptor)
        readModelAccessor(accessors.source, parameterRegister)
        returnObject(parameterRegister)
        label(DISCLOSURE_NULL_LABEL)
        constInt(parameterRegister, 0)
        returnObject(parameterRegister)
    }
}

/**
 * Emits the model read the previous smali strings described: the generated getter when the model
 * exposes one, otherwise a direct field access.
 */
private fun Block.readModelAccessor(
    accessor: ModelFieldAccessor,
    register: Int,
) {
    val getter = accessor.getter
    if (getter == null) {
        iget(register, register, accessor.field)
        return
    }
    invokeVirtual(getter, register)
    moveResult(register, accessor.field.type)
}

private fun <T> requireExactlyOne(target: String, matches: List<T>): T {
    if (matches.size == 1) return matches.single()
    throw PatchException("Expected one $target, found ${matches.size}: ${matches.joinToString()}")
}
