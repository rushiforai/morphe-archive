package app.crimera.patches.newx.timeline.postfilter

import app.crimera.patches.newx.models.ModelFieldAccessor
import app.crimera.patches.newx.models.ResolvedNewXPostModels
import app.crimera.patches.newx.models.fieldForBooleanToStringLabel
import app.crimera.patches.newx.models.fieldForToStringLabel
import app.crimera.patches.newx.models.newXPostModelResolutionPatch
import app.crimera.patches.newx.models.newXTimelineModelAdapterPatch
import app.crimera.patches.newx.models.patchBridge
import app.crimera.patches.newx.models.readModelAccessor
import app.crimera.patches.newx.models.requireBridge
import app.crimera.patches.newx.models.requirePublicFields
import app.crimera.patches.newx.models.requireSingle
import app.crimera.patches.newx.models.resolveFieldAccessor
import app.crimera.patches.newx.models.resolvedNewXPostModels
import app.crimera.patches.newx.models.resolvedNewXTimelineModels
import app.crimera.patches.newx.utils.Constants.TIMELINE_FILTER_DESCRIPTOR
import app.crimera.bytecode.Block
import app.crimera.bytecode.Target
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.destinationRegisterOrNull
import app.crimera.patches.common.parameterDescriptors
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.requireAtMostOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.common.valueReachesRegister
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.cloneMutable
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.VariableRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val LIST_DESCRIPTOR = "Ljava/util/List;"
private const val ITERABLE_DESCRIPTOR = "Ljava/lang/Iterable;"
private const val INTEGER_DESCRIPTOR = "I"
private const val LONG_OBJECT_DESCRIPTOR = "Ljava/lang/Long;"
private const val OBJECT_TO_STRING_DESCRIPTOR = "Ljava/lang/Object;->toString()Ljava/lang/String;"
private const val STRING_IS_EMPTY_DESCRIPTOR = "Ljava/lang/String;->isEmpty()Z"

/** Release stubs the timeline filter declares for the post-filter bridges. */
private const val POST_TEXT_BRIDGE = "getPostText"
private const val REPLIED_POST_ID_BRIDGE = "getPostRepliedPostId"
private const val POST_MENTIONS_BRIDGE = "getPostMentions"
private const val MENTION_START_IDX_BRIDGE = "getMentionStartIdx"
private const val MENTION_END_IDX_BRIDGE = "getMentionEndIdx"
private const val MENTION_SCREEN_NAME_BRIDGE = "getMentionScreenName"
private const val POST_AUTHOR_SCREEN_NAME_BRIDGE = "getPostAuthorScreenName"
private const val POST_AUTHOR_VERIFIED_TYPE_BRIDGE = "getPostAuthorVerifiedType"
private const val POST_AUTHOR_ID_BRIDGE = "getPostAuthorId"
private const val EFFECTIVE_CANONICAL_POST_BRIDGE = "getEffectiveCanonicalPost"
private const val WRAPPER_CANONICAL_POST_BRIDGE = "getWrapperCanonicalPost"
private const val QUOTED_CANONICAL_POST_BRIDGE = "getQuotedCanonicalPost"
private const val NESTED_QUOTED_CANONICAL_POST_BRIDGE = "getNestedQuotedCanonicalPost"
private const val CANONICAL_POST_TEXT_BRIDGE = "getCanonicalPostText"
private const val CANONICAL_POST_AUTHOR_SCREEN_NAME_BRIDGE = "getCanonicalPostAuthorScreenName"
private const val CANONICAL_POST_AUTHOR_NAME_BRIDGE = "getCanonicalPostAuthorName"
private const val CANONICAL_POST_AUTHOR_VERIFIED_TYPE_BRIDGE = "getCanonicalPostAuthorVerifiedType"
private const val CANONICAL_POST_AUTHOR_ID_BRIDGE = "getCanonicalPostAuthorId"
private const val CANONICAL_POST_AUTHOR_FOLLOWED_BRIDGE = "isCanonicalPostAuthorFollowed"
private const val CANONICAL_POST_URLS_BRIDGE = "getCanonicalPostUrls"
private const val URL_ENTITY_EXPANDED_URL_BRIDGE = "getUrlEntityExpandedUrl"
private const val URL_ENTITY_DISPLAY_URL_BRIDGE = "getUrlEntityDisplayUrl"
private const val CANONICAL_POST_MEDIA_BRIDGE = "getCanonicalPostMedia"
private const val MEDIA_ITEM_KIND_BRIDGE = "getMediaItemKind"
private const val CANONICAL_POST_LEGACY_CARD_BRIDGE = "hasCanonicalPostLegacyCard"
private const val CANONICAL_POST_LANG_BRIDGE = "getCanonicalPostLang"
private const val CANONICAL_POST_HASHTAGS_BRIDGE = "getCanonicalPostHashtags"
private const val HASHTAG_ENTITY_TEXT_BRIDGE = "getHashtagEntityText"
private const val IS_POST_REPOST_BRIDGE = "isPostRepost"
private const val IS_POST_QUOTE_BRIDGE = "isPostQuote"
private const val IS_POST_SOCIAL_PROOF_BRIDGE = "isPostSocialProof"

private const val REPLIED_POST_ID_NO_CONTEXTUAL_RESULT_LABEL =
    "piko_newx_post_replied_id_no_contextual_result"
private const val POST_MENTIONS_NO_CONTEXTUAL_RESULT_LABEL =
    "piko_newx_post_mentions_no_contextual_result"
private const val POST_MENTIONS_NULL_LABEL = "piko_newx_post_mentions_null"
private const val POST_AUTHOR_NO_CONTEXTUAL_RESULT_LABEL =
    "piko_newx_post_author_no_contextual_result"
private const val POST_AUTHOR_NULL_LABEL = "piko_newx_post_author_null"
private const val POST_AUTHOR_VERIFIED_TYPE_NO_CONTEXTUAL_RESULT_LABEL =
    "piko_newx_post_author_verified_type_no_contextual_result"
private const val POST_AUTHOR_VERIFIED_TYPE_NULL_LABEL =
    "piko_newx_post_author_verified_type_null"
private const val POST_AUTHOR_ID_NO_CONTEXTUAL_RESULT_LABEL =
    "piko_newx_post_author_id_no_contextual_result"
private const val POST_AUTHOR_ID_NULL_LABEL = "piko_newx_post_author_id_null"
private const val EFFECTIVE_USE_DIRECT_LABEL = "piko_newx_effective_use_direct"
private const val EFFECTIVE_HAVE_CANONICAL_LABEL = "piko_newx_effective_have_canonical"
private const val EFFECTIVE_NULL_LABEL = "piko_newx_effective_null"
private const val WRAPPER_NULL_LABEL = "piko_newx_wrapper_null"
private const val QUOTED_CHECK_DIRECT_LABEL = "piko_newx_quoted_check_direct"
private const val QUOTED_CHECK_TYPE_LABEL = "piko_newx_quoted_check_type"
private const val QUOTED_NULL_LABEL = "piko_newx_quoted_null"
private const val NESTED_QUOTED_CHECK_DIRECT_LABEL = "piko_newx_nested_quoted_check_direct"
private const val NESTED_QUOTED_CHECK_TYPE_LABEL = "piko_newx_nested_quoted_check_type"
private const val NESTED_QUOTED_NULL_LABEL = "piko_newx_nested_quoted_null"
private const val TEXT_FALLBACK_CANONICAL_LABEL = "piko_newx_text_fallback_canonical"
private const val TEXT_NULL_LABEL = "piko_newx_text_null"
private const val POST_TEXT_FALLBACK_LABEL = "piko_newx_post_text_fallback"
private const val POST_TEXT_RETURN_LABEL = "piko_newx_post_text_return"
private const val POST_TEXT_NULL_LABEL = "piko_newx_post_text_null"
private const val CANONICAL_NULL_LABEL = "piko_newx_canonical_null"
private const val CANONICAL_FALSE_LABEL = "piko_newx_canonical_false"
private const val FLAG_FALSE_LABEL = "piko_newx_flag_false"
private const val FLAG_TRUE_LABEL = "piko_newx_flag_true"
private const val MEDIA_KIND_CHECK_VIDEO_LABEL = "piko_newx_media_kind_check_video"
private const val MEDIA_KIND_CHECK_IMAGE_LABEL = "piko_newx_media_kind_check_image"
private const val MEDIA_KIND_UNKNOWN_LABEL = "piko_newx_media_kind_unknown"

private val IGET_OPCODES =
    setOf(
        Opcode.IGET,
        Opcode.IGET_WIDE,
        Opcode.IGET_OBJECT,
        Opcode.IGET_BOOLEAN,
        Opcode.IGET_BYTE,
        Opcode.IGET_CHAR,
        Opcode.IGET_SHORT,
    )

private fun toStringFingerprint(
    definingClass: String,
    vararg markers: String,
    superclass: String? = null,
) = Fingerprint(
    superclass = superclass,
    definingClass = definingClass,
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = markers.map(::string),
)

private val ContextualPostToStringFingerprint =
    toStringFingerprint("Lcom/x/models/", "ContextualPost(canonicalPost=", ", quotedPost=")
private val RepostedPostToStringFingerprint =
    toStringFingerprint("Lcom/x/models/", "RePostedPost(canonicalPost=", ", quotedPost=")
private val CanonicalPostModelFingerprint =
    toStringFingerprint("Lcom/x/models/", "CanonicalPost(id=")
private val NotePostContentModelFingerprint =
    toStringFingerprint("Lcom/x/models/", "NotePost(postEntityList=")
private val PostEntityListModelFingerprint =
    toStringFingerprint("Lcom/x/models/text/", "PostEntityList(mentions=")
private val MentionEntityModelFingerprint =
    toStringFingerprint("Lcom/x/models/text/", "MentionEntity(userId=")
private val UrlEntityTextModelFingerprint =
    toStringFingerprint("Lcom/x/models/text/", "UrlEntity(displayUrl=")
private val HashtagEntityModelFingerprint =
    toStringFingerprint("Lcom/x/models/text/", "HashtagEntity(text=")
private val MediaContentImageModelFingerprint =
    toStringFingerprint("Lcom/x/models/", "MediaContentImage(mediaId=")
private val MediaContentVideoModelFingerprint =
    toStringFingerprint("Lcom/x/models/", "MediaContentVideo(mediaId=")
private val MediaContentGifModelFingerprint =
    toStringFingerprint("Lcom/x/models/", "MediaContentGif(mediaId=")
private val MinimalUserModelFingerprint =
    toStringFingerprint("Lcom/x/models/", "MinimalUser(id=")
private val FriendshipModelFingerprint =
    toStringFingerprint("Lcom/x/models/", "Friendship(isFollowedByMe=")
private val UrtTimelinePostToStringFingerprint =
    toStringFingerprint("Lcom/x/models/timelines/items/", "UrtTimelinePost(postResult=")

private val SOCIAL_PROOF_TO_STRING_MARKERS =
    listOf(
        "Like(text=",
        "Follow(text=",
        "Facepile(imageUrls=",
        "Topic(url=",
        "Trending(url=",
    )

/** Post text/mention/author/url/social-proof models resolved for timeline filter bridges. */
private data class ResolvedPostTextModels(
    val postResultField: FieldReference,
    val postSocialContext: ModelFieldAccessor?,
    val socialProofSubclassDescriptors: List<String>,
    val contextualPostDescriptor: String,
    val contextualCanonicalPost: ModelFieldAccessor,
    val contextualRepostedPost: ModelFieldAccessor,
    val contextualQuotedPost: ModelFieldAccessor,
    val repostedPostDescriptor: String,
    val repostedCanonicalPost: ModelFieldAccessor,
    val repostedQuotedPost: ModelFieldAccessor,
    val canonicalPostDescriptor: String,
    val canonicalTextField: FieldReference,
    val notePostField: FieldReference?,
    val notePostDescriptor: String?,
    val noteTweetResultField: FieldReference?,
    val noteContentDescriptor: String?,
    val noteContentTextField: FieldReference?,
    val repliedPostIdField: FieldReference,
    val entityListField: FieldReference,
    val mentionsField: FieldReference,
    val urlsField: FieldReference?,
    val urlEntityDescriptor: String?,
    val urlEntityExpandedUrlField: FieldReference?,
    val urlEntityDisplayUrlField: FieldReference?,
    val mentionDescriptor: String,
    val mentionStartIdxField: FieldReference,
    val mentionEndIdxField: FieldReference,
    val mentionScreenNameField: FieldReference,
    val authorField: FieldReference,
    val authorScreenNameGetter: MethodReference,
    val authorNameGetter: MethodReference,
    val authorVerifiedTypeGetter: MethodReference,
    val authorIdGetter: MethodReference,
    val authorFriendshipGetter: MethodReference?,
    val friendshipDescriptor: String?,
    val friendshipIsFollowedByMe: ModelFieldAccessor?,
    val canonicalMediaAccessor: ModelFieldAccessor?,
    val mediaImageDescriptor: String?,
    val mediaVideoDescriptor: String?,
    val mediaGifDescriptor: String?,
    val canonicalLegacyCardAccessor: ModelFieldAccessor?,
    val canonicalLangAccessor: ModelFieldAccessor?,
    val hashtagsAccessor: ModelFieldAccessor?,
    val hashtagEntityDescriptor: String?,
    val hashtagEntityTextAccessor: ModelFieldAccessor?,
)

internal val newXTimelineTextModelAdapterPatch =
    patch(default = false) {
        dependsOn(newXTimelineModelAdapterPatch, newXPostModelResolutionPatch)

        execute {
            val timelineModels = resolvedNewXTimelineModels()
            val postModels = resolvedNewXPostModels()
            patchPostTextBridges(
                postDescriptor = timelineModels.postDescriptor,
                textGetter = timelineModels.postTextGetter,
                postTextModels = resolvePostTextModels(
                    postDescriptor = timelineModels.postDescriptor,
                    postResultField = timelineModels.postResultField,
                    postModels = postModels,
                ),
            )
        }
    }

private fun Fingerprint.matchAtMostOne(label: String): app.morphe.patcher.Match? =
    requireAtMostOne(label, scopedMatchAllOrNull().orEmpty())

private fun MutableClass.requirePublicClass(semanticName: String): MutableClass {
    if (!AccessFlags.PUBLIC.isSet(accessFlags)) {
        throw PatchException("NewX $semanticName class is not public: $type")
    }
    return this
}

private fun ClassDef.hasPublicField(field: FieldReference): Boolean =
    requireAtMostOne(
        "$type ${field.name} field declaration",
        fields.filter { it.toString() == field.toString() },
    )?.let { AccessFlags.PUBLIC.isSet(it.accessFlags) } == true

private fun Method.resolveOptionalModelAccessor(
    label: String,
    ownerClass: MutableClass,
    semanticName: String,
): ModelFieldAccessor? =
    (fieldForToStringLabelViaBuilderHelper(label, ::classDefByOrNull)
        ?: runCatching { fieldForToStringLabel(label) }.getOrNull())
        ?.takeIf { it.type.startsWith("L") }
        ?.let { field -> runCatching { ownerClass.resolveFieldAccessor(field, semanticName) }.getOrNull() }

private fun resolvePostTextModels(
    postDescriptor: String,
    postResultField: FieldReference,
    postModels: ResolvedNewXPostModels,
): ResolvedPostTextModels {
    val postClass = mutableClassDefBy(postDescriptor).requirePublicClass("timeline post")
    val contextualPostClass =
        mutableClassDefBy(postModels.contextualPostDescriptor).requirePublicClass("contextual post")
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
    val contextualPostToString = ContextualPostToStringFingerprint.requireSingle("contextual post toString")
    val contextualQuotedPostField = contextualPostToString.fieldForToStringLabel(", quotedPost=")
    val contextualQuotedPostAccessor =
        contextualPostClass.resolveFieldAccessor(contextualQuotedPostField, "contextual quoted post")

    val repostedPostDescriptor = postModels.contextualRepostedPostField.type
    val repostedPostClass = mutableClassDefBy(repostedPostDescriptor).requirePublicClass("reposted post")
    val repostedCanonicalPostAccessor =
        repostedPostClass.resolveFieldAccessor(
            postModels.repostedCanonicalPostField,
            "reposted canonical post",
        )
    val repostedPostToString = RepostedPostToStringFingerprint.requireSingle("reposted post toString")
    val repostedQuotedPostField = repostedPostToString.fieldForToStringLabel(", quotedPost=")
    val repostedQuotedPostAccessor =
        repostedPostClass.resolveFieldAccessor(repostedQuotedPostField, "reposted quoted post")

    postClass.requirePublicFields(listOf(postResultField))

    val timelinePostToString = UrtTimelinePostToStringFingerprint.matchAtMostOne("NewX URT timeline post toString")
    val postSocialContextField =
        timelinePostToString?.let { runCatching { it.fieldForToStringLabel(", socialContext=") }.getOrNull() }
    val postSocialContextAccessor =
        postSocialContextField?.let {
            runCatching { postClass.resolveFieldAccessor(it, "timeline post social context") }.getOrNull()
        }
    val socialProofSubclasses =
        postSocialContextField?.type?.let { baseType ->
            SOCIAL_PROOF_TO_STRING_MARKERS.mapNotNull { marker ->
                toStringFingerprint("Lcom/x/models/", marker, superclass = baseType)
                    .matchAtMostOne("NewX social-proof context $marker")
                    ?.originalClassDef?.type
            }
        }.orEmpty()

    val canonicalPostMatch = CanonicalPostModelFingerprint.requireSingle("canonical post model")
    val canonicalPostDescriptor = canonicalPostMatch.originalClassDef.type
    if (canonicalPostDescriptor != postModels.canonicalPostDescriptor) {
        throw PatchException(
            "NewX canonical-post resolution disagrees with the shared post-model resolver: " +
                "timelineText=$canonicalPostDescriptor, shared=${postModels.canonicalPostDescriptor}",
        )
    }
    val canonicalTextField = canonicalPostMatch.fieldForToStringLabel(", text=")
    canonicalTextField.requireType(STRING_DESCRIPTOR, "canonical-post text")
    val entityListField = canonicalPostMatch.fieldForToStringLabel(", entityList=")
    val authorField = canonicalPostMatch.fieldForToStringLabel(", author=")
    val repliedPostIdField = canonicalPostMatch.fieldForToStringLabel(", repliedPostId=")
    repliedPostIdField.requireType(LONG_OBJECT_DESCRIPTOR, "canonical-post replied-post ID")
    val canonicalPostClass = mutableClassDefBy(canonicalPostDescriptor).requirePublicClass("canonical post")
    canonicalPostClass.requirePublicFields(
        listOf(canonicalTextField, entityListField, authorField, repliedPostIdField),
    )

    val notePostField =
        runCatching { canonicalPostMatch.fieldForToStringLabel(", notePost=") }.getOrNull()
    var notePostDescriptor: String? = null
    var noteTweetResultField: FieldReference? = null
    var noteContentDescriptor: String? = null
    var noteContentTextField: FieldReference? = null
    if (notePostField != null && canonicalPostClass.hasPublicField(notePostField)) {
        val notePostClass = classDefByOrNull(notePostField.type)
        val notePostToString =
            notePostClass?.let { klass ->
                requireAtMostOne(
                    "NotePost toString()",
                    klass.methods.filter { it.name == "toString" && it.parameterTypes.isEmpty() },
                )
            }
        val resolvedResultField =
            notePostToString?.let { runCatching { it.fieldForToStringLabel(", noteTweetResult=") }.getOrNull() }
        val noteContentMatch = NotePostContentModelFingerprint.matchAtMostOne("NewX NotePost content model")
        val resolvedContentTextField =
            noteContentMatch?.originalClassDef?.let { contentClass ->
                requireAtMostOne(
                    "NotePost content text field",
                    contentClass.instanceFields.filter { it.type == STRING_DESCRIPTOR },
                )
            }
        if (resolvedResultField != null && noteContentMatch != null && resolvedContentTextField != null &&
            notePostClass.hasPublicField(resolvedResultField) &&
            AccessFlags.PUBLIC.isSet(resolvedContentTextField.accessFlags)
        ) {
            notePostDescriptor = notePostField.type
            noteTweetResultField = resolvedResultField
            noteContentDescriptor = noteContentMatch.originalClassDef.type
            noteContentTextField = resolvedContentTextField
        }
    }

    val canonicalPostToString = canonicalPostMatch.originalMethod
    val canonicalMediaAccessor =
        canonicalPostToString.resolveOptionalModelAccessor(", media=", canonicalPostClass, "canonical-post media")
    val mediaImageDescriptor =
        MediaContentImageModelFingerprint.matchAtMostOne("NewX media image model")?.originalClassDef?.type
    val mediaVideoDescriptor =
        MediaContentVideoModelFingerprint.matchAtMostOne("NewX media video model")?.originalClassDef?.type
    val mediaGifDescriptor =
        MediaContentGifModelFingerprint.matchAtMostOne("NewX media GIF model")?.originalClassDef?.type
    val canonicalLegacyCardAccessor =
        canonicalPostToString.resolveOptionalModelAccessor(", legacyCard=", canonicalPostClass, "canonical-post legacy card")
    val canonicalLangAccessor =
        canonicalPostToString.resolveOptionalModelAccessor(", lang=", canonicalPostClass, "canonical-post lang")

    val entityListMatch = PostEntityListModelFingerprint.requireSingle("post-entity-list model")
    if (entityListMatch.originalClassDef.type != entityListField.type) {
        throw PatchException(
            "NewX canonical-post entity-list field does not point to the matched model: " +
                "field=$entityListField, model=${entityListMatch.originalClassDef.type}",
        )
    }
    val entityListFieldClass = mutableClassDefBy(entityListField.type).requirePublicClass("post-entity-list")
    val mentionsField =
        entityListMatch.originalMethod.fieldForToStringLabelViaBuilderHelper(
            "PostEntityList(mentions=",
            ::classDefByOrNull,
        ) ?: entityListMatch.originalMethod.fieldForHelperToStringValue("PostEntityList(mentions=")
    mentionsField.requireType(LIST_DESCRIPTOR, "post-entity-list mentions")
    entityListFieldClass.requirePublicFields(listOf(mentionsField))

    val urlsField =
        (entityListMatch.originalMethod.fieldForToStringLabelViaBuilderHelper(", urls=", ::classDefByOrNull)
            ?: runCatching { entityListMatch.fieldForToStringLabel(", urls=") }.getOrNull())
            ?.takeIf { it.type == LIST_DESCRIPTOR && entityListFieldClass.hasPublicField(it) }

    val urlEntityMatch = UrlEntityTextModelFingerprint.matchAtMostOne("NewX URL entity model")
    var urlEntityDescriptor: String? = null
    var urlEntityExpandedUrlField: FieldReference? = null
    var urlEntityDisplayUrlField: FieldReference? = null
    if (urlEntityMatch != null) {
        val candidateExpanded =
            urlEntityMatch.originalMethod.fieldForToStringLabelViaBuilderHelper(", expandedUrl=", ::classDefByOrNull)
                ?: runCatching { urlEntityMatch.fieldForToStringLabel(", expandedUrl=") }.getOrNull()
        val candidateDisplay =
            urlEntityMatch.originalMethod.fieldForToStringLabelViaBuilderHelper("UrlEntity(displayUrl=", ::classDefByOrNull)
                ?: runCatching { urlEntityMatch.fieldForToStringLabel("UrlEntity(displayUrl=") }.getOrNull()
        val urlClass = mutableClassDefBy(urlEntityMatch.originalClassDef.type)
        if (candidateExpanded != null && candidateDisplay != null &&
            candidateExpanded.type == STRING_DESCRIPTOR && candidateDisplay.type == STRING_DESCRIPTOR &&
            urlClass.hasPublicField(candidateExpanded) && urlClass.hasPublicField(candidateDisplay)
        ) {
            urlEntityDescriptor = urlEntityMatch.originalClassDef.type
            urlEntityExpandedUrlField = candidateExpanded
            urlEntityDisplayUrlField = candidateDisplay
        }
    }

    val hashtagsAccessor =
        entityListMatch.originalMethod.resolveOptionalModelAccessor(
            ", hashtags=",
            entityListFieldClass,
            "post-entity-list hashtags",
        )

    val hashtagEntityMatch = HashtagEntityModelFingerprint.matchAtMostOne("NewX hashtag entity model")
    var hashtagEntityDescriptor: String? = null
    var hashtagEntityTextAccessor: ModelFieldAccessor? = null
    if (hashtagEntityMatch != null) {
        val candidateText =
            hashtagEntityMatch.originalMethod.fieldForToStringLabelViaBuilderHelper(
                "HashtagEntity(text=",
                ::classDefByOrNull,
            ) ?: runCatching {
                hashtagEntityMatch.fieldForToStringLabel("HashtagEntity(text=")
            }.getOrNull()
        if (candidateText != null && candidateText.type == STRING_DESCRIPTOR) {
            val hashtagClass = mutableClassDefBy(hashtagEntityMatch.originalClassDef.type)
            val accessor =
                runCatching {
                    hashtagClass.resolveFieldAccessor(candidateText, "hashtag entity text")
                }.getOrNull()
            if (accessor != null) {
                hashtagEntityDescriptor = hashtagEntityMatch.originalClassDef.type
                hashtagEntityTextAccessor = accessor
            }
        }
    }

    val mentionMatch = MentionEntityModelFingerprint.requireSingle("mention-entity model")
    val mentionDescriptor = mentionMatch.originalClassDef.type
    val mentionStartIdxField = mentionMatch.fieldForToStringLabel(", startIdx=")
    val mentionEndIdxField = mentionMatch.originalMethod.fieldForToStringLabelThroughAppendHelper(", endIdx=") {
        classDefByOrNull(it)
    } ?: mentionMatch.fieldForToStringLabel(", endIdx=")
    val mentionScreenNameField = mentionMatch.originalMethod.fieldForToStringLabelThroughAppendHelper(", screenName=") {
        classDefByOrNull(it)
    } ?: mentionMatch.fieldForToStringLabel(", screenName=")
    mentionStartIdxField.requireType(INTEGER_DESCRIPTOR, "mention start index")
    mentionEndIdxField.requireType(INTEGER_DESCRIPTOR, "mention end index")
    mentionScreenNameField.requireType(STRING_DESCRIPTOR, "mention screen name")
    mutableClassDefBy(mentionDescriptor)
        .requirePublicClass("mention entity")
        .requirePublicFields(listOf(mentionStartIdxField, mentionEndIdxField, mentionScreenNameField))

    val minimalUserMatch = MinimalUserModelFingerprint.requireSingle("minimal-user model")
    val authorScreenNameGetter =
        resolveAuthorFieldGetter(
            authorDescriptor = authorField.type,
            minimalUserMatch = minimalUserMatch,
            fieldLabel = ", screenName=",
            expectedType = STRING_DESCRIPTOR,
            semanticName = "screen-name",
        )
    val authorNameGetter =
        resolveAuthorMethodGetter(
            authorDescriptor = authorField.type,
            name = "getName",
            semanticName = "author display name",
        )
    val authorVerifiedTypeGetter =
        resolveAuthorFieldGetter(
            authorDescriptor = authorField.type,
            minimalUserMatch = minimalUserMatch,
            fieldLabel = ", verifiedType=",
            expectedType = null,
            semanticName = "verified-type",
        )
    val authorIdGetter =
        resolveAuthorMethodGetter(
            authorDescriptor = authorField.type,
            name = "getId",
            semanticName = "author ID",
        )

    var authorFriendshipGetter: MethodReference? = null
    var friendshipDescriptor: String? = null
    var friendshipIsFollowedByMe: ModelFieldAccessor? = null
    val friendshipMatch = FriendshipModelFingerprint.matchAtMostOne("NewX Friendship model")
    if (friendshipMatch != null) {
        val candidateGetter =
            runCatching {
                resolveAuthorFieldGetter(
                    authorDescriptor = authorField.type,
                    minimalUserMatch = minimalUserMatch,
                    fieldLabel = ", friendship=",
                    expectedType = friendshipMatch.originalClassDef.type,
                    semanticName = "friendship",
                )
            }.getOrNull()
        val isFollowedField =
            friendshipMatch.originalMethod.fieldForToStringLabelViaBuilderHelper(
                "Friendship(isFollowedByMe=",
                ::classDefByOrNull,
            ) ?: runCatching {
                friendshipMatch.fieldForBooleanToStringLabel("Friendship(isFollowedByMe=")
            }.getOrNull()
        if (candidateGetter != null && isFollowedField != null && isFollowedField.type == "Z") {
            val friendshipClass = mutableClassDefBy(friendshipMatch.originalClassDef.type)
            val accessor =
                runCatching {
                    friendshipClass.resolveFieldAccessor(isFollowedField, "friendship isFollowedByMe")
                }.getOrNull()
            if (accessor != null) {
                authorFriendshipGetter = candidateGetter
                friendshipDescriptor = friendshipMatch.originalClassDef.type
                friendshipIsFollowedByMe = accessor
            }
        }
    }

    return ResolvedPostTextModels(
        postResultField = postResultField,
        postSocialContext = postSocialContextAccessor,
        socialProofSubclassDescriptors = socialProofSubclasses,
        contextualPostDescriptor = postModels.contextualPostDescriptor,
        contextualCanonicalPost = contextualCanonicalPostAccessor,
        contextualRepostedPost = contextualRepostedPostAccessor,
        contextualQuotedPost = contextualQuotedPostAccessor,
        repostedPostDescriptor = repostedPostDescriptor,
        repostedCanonicalPost = repostedCanonicalPostAccessor,
        repostedQuotedPost = repostedQuotedPostAccessor,
        canonicalPostDescriptor = canonicalPostDescriptor,
        canonicalTextField = canonicalTextField,
        notePostField = if (noteContentDescriptor != null) notePostField else null,
        notePostDescriptor = notePostDescriptor,
        noteTweetResultField = noteTweetResultField,
        noteContentDescriptor = noteContentDescriptor,
        noteContentTextField = noteContentTextField,
        repliedPostIdField = repliedPostIdField,
        entityListField = entityListField,
        mentionsField = mentionsField,
        urlsField = urlsField,
        urlEntityDescriptor = urlEntityDescriptor,
        urlEntityExpandedUrlField = urlEntityExpandedUrlField,
        urlEntityDisplayUrlField = urlEntityDisplayUrlField,
        mentionDescriptor = mentionDescriptor,
        mentionStartIdxField = mentionStartIdxField,
        mentionEndIdxField = mentionEndIdxField,
        mentionScreenNameField = mentionScreenNameField,
        authorField = authorField,
        authorScreenNameGetter = authorScreenNameGetter,
        authorNameGetter = authorNameGetter,
        authorVerifiedTypeGetter = authorVerifiedTypeGetter,
        authorIdGetter = authorIdGetter,
        authorFriendshipGetter = authorFriendshipGetter,
        friendshipDescriptor = friendshipDescriptor,
        friendshipIsFollowedByMe = friendshipIsFollowedByMe,
        canonicalMediaAccessor = canonicalMediaAccessor,
        mediaImageDescriptor = mediaImageDescriptor,
        mediaVideoDescriptor = mediaVideoDescriptor,
        mediaGifDescriptor = mediaGifDescriptor,
        canonicalLegacyCardAccessor = canonicalLegacyCardAccessor,
        canonicalLangAccessor = canonicalLangAccessor,
        hashtagsAccessor = hashtagsAccessor,
        hashtagEntityDescriptor = hashtagEntityDescriptor,
        hashtagEntityTextAccessor = hashtagEntityTextAccessor,
    )
}

/**
 * Handles model toString helpers that append the builder's next value inside a static formatter.
 * The label-to-value association is proven from the formatter's StringBuilder append order and
 * the call-site field register; no obfuscated helper identity is used.
 */
internal fun Method.fieldForToStringLabelThroughAppendHelper(
    label: String,
    classByType: (String) -> com.android.tools.smali.dexlib2.iface.ClassDef?,
): FieldReference? {
    val methodImplementation = implementation ?: return null
    val code = methodImplementation.instructions.toList()
    // Append order is meaningful only on a single straight-line formatting path.
    if (code.any { it is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction } ||
        methodImplementation.tryBlocks.isNotEmpty()
    ) throw PatchException("NewX model formatter label proof requires a straight-line body: $this")
    val labelIndices = code.indices.filter { index ->
        code[index].getReference<StringReference>()?.string == label
    }
    if (labelIndices.isEmpty()) return null
    val labelIndex = requireExactlyOne("NewX model label '$label' in $this", labelIndices)
    val labelRegister = (code[labelIndex] as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("NewX model label '$label' has no register in $this")

    val directLabelAppends = code.indices.filter { index ->
        if (index <= labelIndex) return@filter false
        val reference = code[index].getReference<MethodReference>() ?: return@filter false
        reference.isStringBuilderAppend("Ljava/lang/String;") &&
            code[index].invokedArgumentRegister(reference, 0)?.let { argument ->
                code.valueReachesRegister(labelIndex, labelRegister, index, argument)
            } == true
    }
    val formatterCalls = code.indices.filter { index ->
        if (index <= labelIndex) return@filter false
        val instruction = code[index]
        if (instruction.opcode !in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) return@filter false
        val reference = instruction.getReference<MethodReference>() ?: return@filter false
        reference.returnType == STRING_DESCRIPTOR &&
            reference.parameterTypes.count { it.toString() == "Ljava/lang/StringBuilder;" } == 1
    }

    val candidateProofs = mutableListOf<String>()
    val fields = formatterCalls.flatMap { formatterIndex ->
        val reference = code[formatterIndex].getReference<MethodReference>()!!
        val formatterClass = classByType(reference.definingClass)
            ?: throw PatchException("NewX model formatter owner was not found: ${reference.definingClass}")
        val formatter = requireExactlyOne(
            "NewX model formatter $reference",
            formatterClass.methods.filter { it.toString() == reference.toString() },
        )
        if (!AccessFlags.STATIC.isSet(formatter.accessFlags)) {
            throw PatchException("NewX model formatter is not static: $formatter")
        }
        val builderParameter = requireExactlyOne(
            "NewX StringBuilder parameter in $formatter",
            reference.parameterTypes.indices.filter { reference.parameterTypes[it].toString() == "Ljava/lang/StringBuilder;" },
        )
        val builderArgument = code[formatterIndex].invokedArgumentRegister(reference, builderParameter)
            ?: throw PatchException("NewX model formatter has no builder argument: $formatter")
        val labelArgumentCandidate = requireAtMostOne("NewX formatter argument for '$label' in $this",
            reference.parameterTypes.indices.filter { parameter ->
            reference.parameterTypes[parameter].toString() == STRING_DESCRIPTOR &&
                code[formatterIndex].invokedArgumentRegister(reference, parameter)?.let { argument ->
                    code.valueReachesRegister(labelIndex, labelRegister, formatterIndex, argument)
                } == true
        })
        val directAppend = requireAtMostOne("NewX direct append for '$label' in $this", directLabelAppends.filter { appendIndex ->
            if (appendIndex >= formatterIndex) return@filter false
            val append = code[appendIndex]
            val builder = append.registersUsed.firstOrNull() ?: return@filter false
                builder == builderArgument &&
                code.subList(appendIndex + 1, formatterIndex).none { it.destinationRegisterOrNull() == builder }
        })
        val labelArgument = labelArgumentCandidate.takeIf { directAppend == null }
        if (labelArgument == null && directAppend == null) return@flatMap emptyList()
        candidateProofs.add("call=$formatterIndex labelArgument=$labelArgument directAppend=$directAppend")

        val formatterCode = formatter.implementation?.instructions?.toList()
            ?: throw PatchException("NewX model formatter has no body: $formatter")
        if (formatterCode.any { it is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction } ||
            formatter.implementation!!.tryBlocks.isNotEmpty()
        ) throw PatchException("NewX append-order proof requires a straight-line formatter: $formatter")
        val builderRegister = formatter.parameterRegister(builderParameter)
            ?: throw PatchException("NewX model formatter builder register is unavailable: $formatter")
        val appends = formatterCode.indices.filter { index ->
            val append = formatterCode[index].getReference<MethodReference>() ?: return@filter false
            append.definingClass == "Ljava/lang/StringBuilder;" && append.name == "append" &&
                append.parameterTypes.size == 1 && append.returnType == "Ljava/lang/StringBuilder;" &&
                formatterCode[index].registersUsed.firstOrNull()?.let { receiver ->
                    formatterCode.valueReachesRegister(-1, builderRegister, index, receiver)
                } == true
        }
        if (appends.isEmpty()) {
            throw PatchException(
                "NewX model formatter has no builder append for '$label' in $formatter " +
                    "(builder=v$builderRegister)",
            )
        }

        val labelAppend = if (labelArgument != null) {
            val labelParameterRegister = formatter.parameterRegister(labelArgument)
                ?: throw PatchException("NewX model formatter label register is unavailable: $formatter")
            requireExactlyOne(
                "NewX formatter append for model label '$label' in $formatter",
                appends.filter { appendIndex ->
                    val append = formatterCode[appendIndex].getReference<MethodReference>()!!
                    append.parameterTypes.single().toString() == STRING_DESCRIPTOR &&
                        formatterCode[appendIndex].invokedArgumentRegister(append, 0)?.let { argument ->
                            formatterCode.valueReachesRegister(-1, labelParameterRegister, appendIndex, argument)
                        } == true
                },
            )
        } else {
            appends.first()
        }
        val valueAppend = if (labelArgument == null) {
            labelAppend
        } else {
            appends.filter { it > labelAppend }.minOrNull()
                ?: throw PatchException("NewX formatter has no value append after '$label' in $formatter")
        }
        val valueReference = formatterCode[valueAppend].getReference<MethodReference>()!!
        val valueRegister = formatterCode[valueAppend].invokedArgumentRegister(valueReference, 0)
            ?: throw PatchException("NewX formatter value append has no value register: $formatter")
        val valueParameter = formatter.parameterIndexForRegister(valueRegister)
            ?: throw PatchException("NewX formatter appends a non-parameter value for '$label': $formatter")
        val callArgument = code[formatterIndex].invokedArgumentRegister(reference, valueParameter)
            ?: throw PatchException("NewX formatter value argument is unavailable for '$label': $formatter")
        val startIndex = if (directAppend != null) directAppend + 1 else labelIndex + 1
        val fieldIndexes = code.indices.filter { fieldIndex ->
            if (fieldIndex !in startIndex until formatterIndex) return@filter false
            val instruction = code[fieldIndex]
            if (instruction.opcode !in setOf(Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT,
                    Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT)
            ) return@filter false
            val field = instruction.getReference<FieldReference>() ?: return@filter false
            val registers = instruction as? TwoRegisterInstruction ?: return@filter false
            val destination = (instruction as? OneRegisterInstruction)?.registerA ?: return@filter false
            val receiverRegister = methodImplementation.registerCount -
                parameterTypes.sumOf { parameter -> if (parameter.toString() in setOf("J", "D")) 2 else 1 } - 1
            field.definingClass == definingClass &&
                code.formatterFieldValueReaches(fieldIndex, destination, formatterIndex, callArgument) &&
                field.type == reference.parameterTypes[valueParameter].toString() &&
                code.valueReachesRegister(-1, receiverRegister, fieldIndex, registers.registerB)
        }
        candidateProofs[candidateProofs.lastIndex] +=
            " valueParameter=$valueParameter callArgument=$callArgument fieldIndexes=$fieldIndexes"
        fieldIndexes.mapNotNull { fieldIndex -> code[fieldIndex].getReference<FieldReference>() }
    }
    if (fields.isEmpty()) {
        if (candidateProofs.isNotEmpty()) {
            throw PatchException(
                "NewX model formatter could not prove a field after '$label' in $this: $candidateProofs",
            )
        }
        return null
    }
    return requireExactlyOne("NewX model field for '$label' in $this", fields.distinctBy(FieldReference::toString))
}

/** Formatting values may move between registers, but must not be overwritten before append. */
private fun List<Instruction>.formatterFieldValueReaches(
    fieldIndex: Int,
    fieldRegister: Int,
    callIndex: Int,
    argumentRegister: Int,
): Boolean {
    val aliases = mutableSetOf(fieldRegister)
    val moves = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
        Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
    for (index in fieldIndex + 1 until callIndex) {
        val instruction = this[index]
        if (instruction.opcode == Opcode.CHECK_CAST) continue
        val sourceIsAlias = instruction.opcode in moves &&
            (instruction as TwoRegisterInstruction).registerB in aliases
        val destination = if (instruction.opcode.setsRegister()) {
            (instruction as OneRegisterInstruction).registerA
        } else null
        destination?.let { dest ->
            aliases.remove(dest)
            if (instruction.opcode.setsWideRegister()) aliases.remove(dest + 1)
            if (sourceIsAlias) aliases.add(dest)
        }
    }
    return argumentRegister in aliases
}

private fun Method.parameterRegister(parameterIndex: Int): Int? {
    if (parameterIndex !in parameterTypes.indices) return null
    val implementation = implementation ?: return null
    var register = implementation.registerCount - parameterTypes.sumOf { parameter ->
        if (parameter.toString() in setOf("J", "D")) 2 else 1
    } - if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    parameterTypes.take(parameterIndex).forEach { parameter ->
        register += if (parameter.toString() in setOf("J", "D")) 2 else 1
    }
    return register
}

private fun Method.parameterIndexForRegister(register: Int): Int? = requireAtMostOne(
    "NewX formatter parameter for v$register in $this",
    parameterTypes.indices.filter { parameterRegister(it) == register },
)

private fun MethodReference.isStringBuilderAppend(valueType: String): Boolean =
    definingClass == "Ljava/lang/StringBuilder;" && name == "append" &&
        parameterTypes.map(CharSequence::toString) == listOf(valueType) &&
        returnType == "Ljava/lang/StringBuilder;"

private fun Instruction.invokedArgumentRegister(reference: MethodReference, parameterIndex: Int): Int? {
    val receiverCount = if (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) 0 else 1
    val argumentIndex = receiverCount + reference.parameterTypes.take(parameterIndex).sumOf { parameter ->
        if (parameter.toString() in setOf("J", "D")) 2 else 1
    }
    return registersUsed.getOrNull(argumentIndex)
}

private fun resolveAuthorFieldGetter(
    authorDescriptor: String,
    minimalUserMatch: app.morphe.patcher.Match,
    fieldLabel: String,
    expectedType: String?,
    semanticName: String,
): MethodReference {
    val field = minimalUserMatch.originalMethod.fieldForHelperToStringValue(fieldLabel)
    if (expectedType != null) {
        field.requireType(expectedType, "minimal-user $semanticName")
    } else if (!field.type.startsWith("L") || !field.type.endsWith(";")) {
        throw PatchException("Expected NewX minimal-user $semanticName field to be an object: $field")
    }
    val userClass = mutableClassDefBy(minimalUserMatch.originalClassDef.type)
    val getter = requireExactlyOne(
        "NewX minimal-user $semanticName accessor in $userClass",
        userClass.methods.filter { it.isDirectFieldGetter(field) },
    )
    return resolveInterfaceMethod(
        descriptor = authorDescriptor,
        name = getter.name,
        parameterTypes = getter.parameterDescriptors(),
        expectedReturnType = getter.returnType,
        semanticName = semanticName,
    ) ?: throw PatchException(
        "NewX author type $authorDescriptor does not expose the minimal-user $semanticName accessor " +
            "${getter.name}()",
    )
}

private fun resolveAuthorMethodGetter(
    authorDescriptor: String,
    name: String,
    semanticName: String,
): MethodReference {
    val getter =
        resolveInterfaceMethod(
            descriptor = authorDescriptor,
            name = name,
            parameterTypes = emptyList(),
            expectedReturnType = null,
            semanticName = semanticName,
        ) ?: throw PatchException(
            "NewX author type $authorDescriptor does not expose the $semanticName accessor $name()",
        )
    if (!getter.returnType.startsWith("L") || !getter.returnType.endsWith(";")) {
        throw PatchException("NewX $semanticName accessor must return an object: $getter")
    }
    return getter
}

private fun resolveInterfaceMethod(
    descriptor: String,
    name: String,
    parameterTypes: List<String>,
    expectedReturnType: String?,
    semanticName: String,
    visited: MutableSet<String> = mutableSetOf(),
): MethodReference? {
    if (!visited.add(descriptor)) return null
    val classDef = classDefByOrNull(descriptor) ?: return null
    val matches = classDef.methods.filter { method ->
        method.name == name &&
            method.parameterDescriptors() == parameterTypes &&
            (expectedReturnType == null || method.returnType == expectedReturnType)
    }
    if (matches.isNotEmpty()) {
        val resolved = requireExactlyOne("NewX author $semanticName ($name) declaration in $classDef", matches)
        return ImmutableMethodReference(descriptor, name, parameterTypes, resolved.returnType)
    }
    for (interfaceDescriptor in classDef.interfaces) {
        resolveInterfaceMethod(
            descriptor = interfaceDescriptor.toString(),
            name = name,
            parameterTypes = parameterTypes,
            expectedReturnType = expectedReturnType,
            semanticName = semanticName,
            visited = visited,
        )?.let { return it }
    }
    return null
}

private fun Method.fieldForHelperToStringValue(label: String): FieldReference {
    val instructions = implementation?.instructions?.toList().orEmpty()
    val labelIndex = instructions.indexOfFirst { instruction ->
        instruction.getReference<StringReference>()?.string == label
    }
    if (labelIndex < 0) {
        throw PatchException("NewX model label '$label' was not found in $this")
    }
    val labelRegister = (instructions[labelIndex] as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("NewX model label '$label' has an unsupported register layout in $this")
    val helper = instructions.withIndex()
        .drop(labelIndex + 1)
        .firstOrNull { (_, instruction) ->
            instruction.getReference<MethodReference>() != null &&
                instruction.argumentRegisters().contains(labelRegister)
        } ?: throw PatchException("NewX model label '$label' has no helper consumer in $this")
    val arguments = helper.value.argumentRegisters()
    val labelArgumentIndex = arguments.indexOf(labelRegister)
    if (labelArgumentIndex < 0) {
        throw PatchException("NewX model label '$label' has an unsupported helper layout in $this")
    }
    val valueRegister = arguments.getOrNull(labelArgumentIndex + 1)
    if (valueRegister != null) {
        instructions.take(helper.index).asReversed().firstNotNullOfOrNull { instruction ->
            if (instruction.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            val field = instruction.getReference<FieldReference>() ?: return@firstNotNullOfOrNull null
            val read = instruction as? TwoRegisterInstruction ?: return@firstNotNullOfOrNull null
            field.takeIf {
                read.registerA == valueRegister && field.definingClass == definingClass
            }
        }?.let { return it }
    }
    instructions.withIndex()
        .drop(labelIndex + 1)
        .firstNotNullOfOrNull { (index, instruction) ->
            if (instruction.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            val field = instruction.getReference<FieldReference>() ?: return@firstNotNullOfOrNull null
            if (field.definingClass != definingClass) return@firstNotNullOfOrNull null
            val read = instruction as? TwoRegisterInstruction ?: return@firstNotNullOfOrNull null
            instructions.drop(index + 1).firstOrNull { consumer ->
                consumer.getReference<MethodReference>()?.name == "append" &&
                    consumer.argumentRegisters().contains(read.registerA)
            }?.let { field }
        }?.let { return it }
    throw PatchException("NewX model field for '$label' was not found in $this")
}

/**
 * Proves the field paired with [label] when R8 outlines `StringBuilder` construction/appending into
 * a static helper returning `StringBuilder`, `String`, or `V` (e.g. `ContentDisclosure`,
 * `Friendship`, `PostEntityList`, `UrlEntity`).
 */
internal fun Method.fieldForToStringLabelViaBuilderHelper(
    label: String,
    classByType: (String) -> com.android.tools.smali.dexlib2.iface.ClassDef?,
): FieldReference? {
    val code = implementation?.instructions?.toList() ?: return null
    val labelIndices = code.indices.filter { idx ->
        code[idx].getReference<StringReference>()?.string == label
    }
    if (labelIndices.size != 1) return null
    val labelIndex = labelIndices[0]
    val labelRegister = (code[labelIndex] as? OneRegisterInstruction)?.registerA ?: return null

    for (callIndex in labelIndex + 1 until code.size) {
        val call = code[callIndex]
        if (call.opcode !in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) continue
        val ref = call.getReference<MethodReference>() ?: continue
        val paramArgRegisters = call.parameterArgumentRegisters(ref)
        val labelParamIdx = paramArgRegisters.indexOf(labelRegister)
        if (labelParamIdx < 0) continue

        val helperClass = classByType(ref.definingClass) ?: continue
        val helperMethod =
            requireAtMostOne(
                "toString helper method $ref",
                helperClass.methods.filter { it.toString() == ref.toString() },
            ) ?: continue
        if (!AccessFlags.STATIC.isSet(helperMethod.accessFlags)) continue
        val helperCode = helperMethod.implementation?.instructions?.toList() ?: continue

        val paramOrder = mutableListOf<Int>()
        for (ins in helperCode) {
            val mref = ins.getReference<MethodReference>() ?: continue
            if (mref.definingClass != "Ljava/lang/StringBuilder;") continue
            val isInitWithArg = mref.name == "<init>" && mref.parameterTypes.size == 1
            val isAppendWithArg = mref.name == "append" && mref.parameterTypes.size == 1
            if (!isInitWithArg && !isAppendWithArg) continue
            val sbArgReg = ins.argumentRegisters().getOrNull(1) ?: continue
            val paramIdx = helperMethod.parameterIndexForRegister(sbArgReg) ?: continue
            paramOrder.add(paramIdx)
        }
        val orderPos = paramOrder.indexOf(labelParamIdx)
        if (orderPos < 0 || orderPos + 1 >= paramOrder.size) continue
        val valueParamIdx = paramOrder[orderPos + 1]
        val valueArgReg = paramArgRegisters.getOrNull(valueParamIdx) ?: continue

        val field = code.take(callIndex).asReversed().firstNotNullOfOrNull { ins ->
            if (ins.opcode !in IGET_OPCODES) return@firstNotNullOfOrNull null
            val fref = ins.getReference<FieldReference>() ?: return@firstNotNullOfOrNull null
            val two = ins as? TwoRegisterInstruction ?: return@firstNotNullOfOrNull null
            fref.takeIf { two.registerA == valueArgReg && fref.definingClass == definingClass }
        }
        if (field != null) return field
    }
    return null
}

private fun Instruction.parameterArgumentRegisters(reference: MethodReference): List<Int> {
    val raw = argumentRegisters()
    val result = ArrayList<Int>(reference.parameterTypes.size)
    var slot = if (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) 0 else 1
    for (param in reference.parameterTypes) {
        if (slot >= raw.size) break
        result.add(raw[slot])
        slot += if (param.toString() == "J" || param.toString() == "D") 2 else 1
    }
    return result
}

private fun Instruction.argumentRegisters(): List<Int> {
    val variable = this as? VariableRegisterInstruction ?: return emptyList()
    val count = variable.registerCount
    if (this is FiveRegisterInstruction) {
        return listOf(registerC, registerD, registerE, registerF, registerG).take(count)
    }
    if (this is RegisterRangeInstruction) {
        return (startRegister until startRegister + count).toList()
    }
    return emptyList()
}

private fun Method.isDirectFieldGetter(field: FieldReference): Boolean {
    val instructions = implementation?.instructions?.toList() ?: return false
    if (instructions.size != 2) return false
    if (instructions[0].opcode != Opcode.IGET_OBJECT) return false
    if (instructions[0].getReference<FieldReference>()?.toString() != field.toString()) {
        return false
    }
    return instructions[1].opcode == Opcode.RETURN_OBJECT
}

private fun FieldReference.requireType(expectedType: String, semanticName: String) {
    if (type == expectedType) return
    throw PatchException(
        "Expected NewX $semanticName field of type $expectedType, found $this",
    )
}

private fun MutableMethod.withLocals(owner: MutableClass, locals: Int): MutableMethod {
    val impl = implementation
        ?: throw PatchException("NewX timeline bridge has no implementation: $this")
    val currentLocals = impl.registerCount - numberOfParameterRegisters
    if (maxOf(currentLocals, locals) + numberOfParameterRegisters > 16) {
        throw PatchException("NewX timeline bridge exceeds 4-bit register limit: $this")
    }
    if (currentLocals >= locals) return this
    return cloneMutable(additionalRegisters = locals - currentLocals).also { clone ->
        owner.methods.remove(this)
        owner.methods.add(clone)
    }
}

private fun MutableClass.patchTimelineBridge(
    name: String,
    returnType: String = OBJECT_DESCRIPTOR,
    locals: Int = 0,
    replaceBody: Boolean = locals > 0,
    block: Block.(receiver: Int) -> Unit,
) {
    val target = requireBridge(name, OBJECT_DESCRIPTOR, returnType).withLocals(this, locals)
    if (replaceBody) {
        val implementation =
            target.implementation
                ?: throw PatchException("NewX timeline bridge $name has no implementation")
        while (implementation.instructions.isNotEmpty()) {
            implementation.removeInstruction(implementation.instructions.lastIndex)
        }
    }
    target.patchBridge { block(target.p0Register) }
}

private fun patchPostTextBridges(
    postDescriptor: String,
    textGetter: MethodReference,
    postTextModels: ResolvedPostTextModels,
) {
    val filterClass = mutableClassDefBy(TIMELINE_FILTER_DESCRIPTOR)

    // Canonical-post text bridge: prefers full NotePost text over 280-char truncated text.
    filterClass.patchTimelineBridge(CANONICAL_POST_TEXT_BRIDGE, STRING_DESCRIPTOR, locals = 3) { p0 ->
        val workRegister = 0
        val checkRegister = 1
        val canonicalRegister = 2
        move(workRegister, p0, OBJECT_DESCRIPTOR)
        ifEqz(workRegister, Target.Local(TEXT_NULL_LABEL))
        checkCast(workRegister, postTextModels.canonicalPostDescriptor)
        move(canonicalRegister, workRegister, OBJECT_DESCRIPTOR)
        if (postTextModels.notePostField != null &&
            postTextModels.notePostDescriptor != null &&
            postTextModels.noteTweetResultField != null &&
            postTextModels.noteContentDescriptor != null &&
            postTextModels.noteContentTextField != null
        ) {
            iget(workRegister, workRegister, postTextModels.notePostField)
            ifEqz(workRegister, Target.Local(TEXT_FALLBACK_CANONICAL_LABEL))
            checkCast(workRegister, postTextModels.notePostDescriptor)
            iget(workRegister, workRegister, postTextModels.noteTweetResultField)
            instanceOf(checkRegister, workRegister, postTextModels.noteContentDescriptor)
            ifEqz(checkRegister, Target.Local(TEXT_FALLBACK_CANONICAL_LABEL))
            checkCast(workRegister, postTextModels.noteContentDescriptor)
            iget(workRegister, workRegister, postTextModels.noteContentTextField)
            ifEqz(workRegister, Target.Local(TEXT_FALLBACK_CANONICAL_LABEL))
            invokeVirtual(methodReference(STRING_IS_EMPTY_DESCRIPTOR), workRegister)
            moveResult(checkRegister, "Z")
            ifNez(checkRegister, Target.Local(TEXT_FALLBACK_CANONICAL_LABEL))
            returnObject(workRegister)
            label(TEXT_FALLBACK_CANONICAL_LABEL)
            move(workRegister, canonicalRegister, OBJECT_DESCRIPTOR)
        }
        iget(workRegister, workRegister, postTextModels.canonicalTextField)
        returnObject(workRegister)
        label(TEXT_NULL_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    // Effective post text: resolves rePostedPost ?: canonicalPost with full NotePost text,
    // falling back to UrtTimelinePost.getText() when no contextual/canonical post is present.
    filterClass.patchTimelineBridge(POST_TEXT_BRIDGE, STRING_DESCRIPTOR, locals = 3) { p0 ->
        val workRegister = 0
        readEffectiveCanonicalPost(
            receiverRegister = p0,
            workRegister = workRegister,
            typeCheckRegister = 1,
            contextualRegister = 2,
            postDescriptor = postDescriptor,
            postTextModels = postTextModels,
            noContextualResultLabel = POST_TEXT_FALLBACK_LABEL,
        )
        invokeStatic(
            methodReference("$TIMELINE_FILTER_DESCRIPTOR->$CANONICAL_POST_TEXT_BRIDGE($OBJECT_DESCRIPTOR)$STRING_DESCRIPTOR"),
            workRegister,
        )
        moveResult(workRegister, STRING_DESCRIPTOR)
        ifNez(workRegister, Target.Local(POST_TEXT_RETURN_LABEL))
        label(POST_TEXT_FALLBACK_LABEL)
        move(workRegister, p0, OBJECT_DESCRIPTOR)
        ifEqz(workRegister, Target.Local(POST_TEXT_NULL_LABEL))
        checkCast(workRegister, postDescriptor)
        invokeVirtual(textGetter, workRegister)
        moveResult(workRegister, STRING_DESCRIPTOR)
        label(POST_TEXT_RETURN_LABEL)
        returnObject(workRegister)
        label(POST_TEXT_NULL_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    listOf(
        Triple(MENTION_START_IDX_BRIDGE, INTEGER_DESCRIPTOR, postTextModels.mentionStartIdxField),
        Triple(MENTION_END_IDX_BRIDGE, INTEGER_DESCRIPTOR, postTextModels.mentionEndIdxField),
        Triple(MENTION_SCREEN_NAME_BRIDGE, STRING_DESCRIPTOR, postTextModels.mentionScreenNameField),
    ).forEach { (bridgeName, returnType, field) ->
        filterClass.patchTimelineBridge(bridgeName, returnType) { p0 ->
            checkCast(p0, postTextModels.mentionDescriptor)
            iget(p0, p0, field)
            if (returnType == INTEGER_DESCRIPTOR) returnValue(p0) else returnObject(p0)
        }
    }

    // The contextual-post bridges resolve the effective post (rePostedPost.canonicalPost ?: canonicalPost)
    // with null guards so reposts cannot bypass author, verified, or keyword filters.
    filterClass.patchTimelineBridge(REPLIED_POST_ID_BRIDGE, OBJECT_DESCRIPTOR, locals = 3) { p0 ->
        val workRegister = 0
        readEffectiveCanonicalPost(
            receiverRegister = p0,
            workRegister = workRegister,
            typeCheckRegister = 1,
            contextualRegister = 2,
            postDescriptor = postDescriptor,
            postTextModels = postTextModels,
            noContextualResultLabel = REPLIED_POST_ID_NO_CONTEXTUAL_RESULT_LABEL,
        )
        iget(workRegister, workRegister, postTextModels.repliedPostIdField)
        returnObject(workRegister)
        label(REPLIED_POST_ID_NO_CONTEXTUAL_RESULT_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    filterClass.patchTimelineBridge(POST_MENTIONS_BRIDGE, LIST_DESCRIPTOR, locals = 3) { p0 ->
        val workRegister = 0
        readEffectiveCanonicalPost(
            receiverRegister = p0,
            workRegister = workRegister,
            typeCheckRegister = 1,
            contextualRegister = 2,
            postDescriptor = postDescriptor,
            postTextModels = postTextModels,
            noContextualResultLabel = POST_MENTIONS_NO_CONTEXTUAL_RESULT_LABEL,
        )
        iget(workRegister, workRegister, postTextModels.entityListField)
        ifEqz(workRegister, Target.Local(POST_MENTIONS_NULL_LABEL))
        checkCast(workRegister, postTextModels.entityListField.type)
        iget(workRegister, workRegister, postTextModels.mentionsField)
        returnObject(workRegister)
        label(POST_MENTIONS_NO_CONTEXTUAL_RESULT_LABEL)
        label(POST_MENTIONS_NULL_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    fun patchEffectiveAuthorBridge(
        bridgeName: String,
        getter: MethodReference,
        returnType: String,
        noContextualLabel: String,
        nullLabel: String,
        convertToString: Boolean = false,
    ) {
        filterClass.patchTimelineBridge(bridgeName, returnType, locals = 3) { p0 ->
            val workRegister = 0
            readEffectiveCanonicalPost(
                receiverRegister = p0,
                workRegister = workRegister,
                typeCheckRegister = 1,
                contextualRegister = 2,
                postDescriptor = postDescriptor,
                postTextModels = postTextModels,
                noContextualResultLabel = noContextualLabel,
            )
            emitAuthorGetter(
                workRegister = workRegister,
                authorField = postTextModels.authorField,
                getter = getter,
                getterReturnType = if (convertToString) OBJECT_DESCRIPTOR else returnType,
                nullLabel = nullLabel,
                convertToString = convertToString,
            )
            returnObject(workRegister)
            label(noContextualLabel)
            label(nullLabel)
            constInt(workRegister, 0)
            returnObject(workRegister)
        }
    }

    patchEffectiveAuthorBridge(
        POST_AUTHOR_SCREEN_NAME_BRIDGE,
        postTextModels.authorScreenNameGetter,
        STRING_DESCRIPTOR,
        POST_AUTHOR_NO_CONTEXTUAL_RESULT_LABEL,
        POST_AUTHOR_NULL_LABEL,
    )
    patchEffectiveAuthorBridge(
        POST_AUTHOR_VERIFIED_TYPE_BRIDGE,
        postTextModels.authorVerifiedTypeGetter,
        OBJECT_DESCRIPTOR,
        POST_AUTHOR_VERIFIED_TYPE_NO_CONTEXTUAL_RESULT_LABEL,
        POST_AUTHOR_VERIFIED_TYPE_NULL_LABEL,
    )
    patchEffectiveAuthorBridge(
        POST_AUTHOR_ID_BRIDGE,
        postTextModels.authorIdGetter,
        STRING_DESCRIPTOR,
        POST_AUTHOR_ID_NO_CONTEXTUAL_RESULT_LABEL,
        POST_AUTHOR_ID_NULL_LABEL,
        convertToString = true,
    )

    // Effective, wrapper, quoted, and nested-quoted canonical-post extractors for filtering.
    filterClass.patchTimelineBridge(EFFECTIVE_CANONICAL_POST_BRIDGE, OBJECT_DESCRIPTOR, locals = 3) { p0 ->
        val workRegister = 0
        readEffectiveCanonicalPost(
            receiverRegister = p0,
            workRegister = workRegister,
            typeCheckRegister = 1,
            contextualRegister = 2,
            postDescriptor = postDescriptor,
            postTextModels = postTextModels,
            noContextualResultLabel = EFFECTIVE_NULL_LABEL,
        )
        returnObject(workRegister)
        label(EFFECTIVE_NULL_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    filterClass.patchTimelineBridge(WRAPPER_CANONICAL_POST_BRIDGE, OBJECT_DESCRIPTOR, locals = 3) { p0 ->
        val workRegister = 0
        val typeCheckRegister = 1
        val contextualRegister = 2
        move(workRegister, p0, OBJECT_DESCRIPTOR)
        ifEqz(workRegister, Target.Local(WRAPPER_NULL_LABEL))
        checkCast(workRegister, postDescriptor)
        iget(workRegister, workRegister, postTextModels.postResultField)
        instanceOf(typeCheckRegister, workRegister, postTextModels.contextualPostDescriptor)
        ifEqz(typeCheckRegister, Target.Local(WRAPPER_NULL_LABEL))
        checkCast(workRegister, postTextModels.contextualPostDescriptor)
        move(contextualRegister, workRegister, OBJECT_DESCRIPTOR)
        readModelAccessor(postTextModels.contextualRepostedPost, workRegister)
        ifEqz(workRegister, Target.Local(WRAPPER_NULL_LABEL))
        move(workRegister, contextualRegister, OBJECT_DESCRIPTOR)
        readModelAccessor(postTextModels.contextualCanonicalPost, workRegister)
        returnObject(workRegister)
        label(WRAPPER_NULL_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    filterClass.patchTimelineBridge(QUOTED_CANONICAL_POST_BRIDGE, OBJECT_DESCRIPTOR, locals = 3) { p0 ->
        val workRegister = 0
        readQuotedContextualPost(
            receiverRegister = p0,
            workRegister = workRegister,
            typeCheckRegister = 1,
            contextualRegister = 2,
            postDescriptor = postDescriptor,
            postTextModels = postTextModels,
            checkDirectLabel = QUOTED_CHECK_DIRECT_LABEL,
            checkTypeLabel = QUOTED_CHECK_TYPE_LABEL,
            nullLabel = QUOTED_NULL_LABEL,
        )
        readModelAccessor(postTextModels.contextualCanonicalPost, workRegister)
        returnObject(workRegister)
        label(QUOTED_NULL_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    filterClass.patchTimelineBridge(NESTED_QUOTED_CANONICAL_POST_BRIDGE, OBJECT_DESCRIPTOR, locals = 3) { p0 ->
        val workRegister = 0
        val typeCheckRegister = 1
        readQuotedContextualPost(
            receiverRegister = p0,
            workRegister = workRegister,
            typeCheckRegister = typeCheckRegister,
            contextualRegister = 2,
            postDescriptor = postDescriptor,
            postTextModels = postTextModels,
            checkDirectLabel = NESTED_QUOTED_CHECK_DIRECT_LABEL,
            checkTypeLabel = NESTED_QUOTED_CHECK_TYPE_LABEL,
            nullLabel = NESTED_QUOTED_NULL_LABEL,
        )
        readModelAccessor(postTextModels.contextualQuotedPost, workRegister)
        ifEqz(workRegister, Target.Local(NESTED_QUOTED_NULL_LABEL))
        instanceOf(typeCheckRegister, workRegister, postTextModels.contextualPostDescriptor)
        ifEqz(typeCheckRegister, Target.Local(NESTED_QUOTED_NULL_LABEL))
        checkCast(workRegister, postTextModels.contextualPostDescriptor)
        readModelAccessor(postTextModels.contextualCanonicalPost, workRegister)
        returnObject(workRegister)
        label(NESTED_QUOTED_NULL_LABEL)
        constInt(workRegister, 0)
        returnObject(workRegister)
    }

    // Per-CanonicalPost field bridges reused across effective, wrapper, and quoted posts.
    fun patchCanonicalAuthorBridge(
        bridgeName: String,
        getter: MethodReference,
        returnType: String,
        convertToString: Boolean = false,
    ) {
        filterClass.patchTimelineBridge(bridgeName, returnType, locals = 1) { p0 ->
            val work = 0
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, postTextModels.canonicalPostDescriptor)
            emitAuthorGetter(
                workRegister = work,
                authorField = postTextModels.authorField,
                getter = getter,
                getterReturnType = if (convertToString) OBJECT_DESCRIPTOR else returnType,
                nullLabel = CANONICAL_NULL_LABEL,
                convertToString = convertToString,
            )
            returnObject(work)
            label(CANONICAL_NULL_LABEL)
            constInt(work, 0)
            returnObject(work)
        }
    }

    patchCanonicalAuthorBridge(
        CANONICAL_POST_AUTHOR_SCREEN_NAME_BRIDGE,
        postTextModels.authorScreenNameGetter,
        STRING_DESCRIPTOR,
    )
    patchCanonicalAuthorBridge(
        CANONICAL_POST_AUTHOR_NAME_BRIDGE,
        postTextModels.authorNameGetter,
        STRING_DESCRIPTOR,
    )
    patchCanonicalAuthorBridge(
        CANONICAL_POST_AUTHOR_VERIFIED_TYPE_BRIDGE,
        postTextModels.authorVerifiedTypeGetter,
        OBJECT_DESCRIPTOR,
    )
    patchCanonicalAuthorBridge(
        CANONICAL_POST_AUTHOR_ID_BRIDGE,
        postTextModels.authorIdGetter,
        STRING_DESCRIPTOR,
        convertToString = true,
    )

    if (postTextModels.authorFriendshipGetter != null &&
        postTextModels.friendshipDescriptor != null &&
        postTextModels.friendshipIsFollowedByMe != null
    ) {
        filterClass.patchTimelineBridge(CANONICAL_POST_AUTHOR_FOLLOWED_BRIDGE, "Z", locals = 1) { p0 ->
            val work = 0
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(CANONICAL_FALSE_LABEL))
            checkCast(work, postTextModels.canonicalPostDescriptor)
            iget(work, work, postTextModels.authorField)
            ifEqz(work, Target.Local(CANONICAL_FALSE_LABEL))
            checkCast(work, postTextModels.authorField.type)
            invokeInterface(postTextModels.authorFriendshipGetter, work)
            moveResult(work, postTextModels.friendshipDescriptor)
            ifEqz(work, Target.Local(CANONICAL_FALSE_LABEL))
            checkCast(work, postTextModels.friendshipDescriptor)
            readModelAccessor(postTextModels.friendshipIsFollowedByMe, work)
            returnValue(work)
            label(CANONICAL_FALSE_LABEL)
            constInt(work, 0)
            returnValue(work)
        }
    }

    if (postTextModels.urlsField != null) {
        filterClass.patchTimelineBridge(CANONICAL_POST_URLS_BRIDGE, LIST_DESCRIPTOR, locals = 1) { p0 ->
            val work = 0
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, postTextModels.canonicalPostDescriptor)
            iget(work, work, postTextModels.entityListField)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, postTextModels.entityListField.type)
            iget(work, work, postTextModels.urlsField)
            returnObject(work)
            label(CANONICAL_NULL_LABEL)
            constInt(work, 0)
            returnObject(work)
        }
    }

    if (postTextModels.urlEntityDescriptor != null &&
        postTextModels.urlEntityExpandedUrlField != null &&
        postTextModels.urlEntityDisplayUrlField != null
    ) {
        listOf(
            URL_ENTITY_EXPANDED_URL_BRIDGE to postTextModels.urlEntityExpandedUrlField,
            URL_ENTITY_DISPLAY_URL_BRIDGE to postTextModels.urlEntityDisplayUrlField,
        ).forEach { (bridgeName, urlField) ->
            filterClass.patchTimelineBridge(bridgeName, STRING_DESCRIPTOR, replaceBody = true) { reg ->
                ifEqz(reg, Target.Local(CANONICAL_NULL_LABEL))
                checkCast(reg, postTextModels.urlEntityDescriptor)
                iget(reg, reg, urlField)
                returnObject(reg)
                label(CANONICAL_NULL_LABEL)
                constInt(reg, 0)
                returnObject(reg)
            }
        }
    }

    if (postTextModels.canonicalMediaAccessor != null) {
        filterClass.patchTimelineBridge(CANONICAL_POST_MEDIA_BRIDGE, ITERABLE_DESCRIPTOR, locals = 2) { p0 ->
            val work = 0
            val check = 1
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, postTextModels.canonicalPostDescriptor)
            readModelAccessor(postTextModels.canonicalMediaAccessor, work)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            instanceOf(check, work, ITERABLE_DESCRIPTOR)
            ifEqz(check, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, ITERABLE_DESCRIPTOR)
            returnObject(work)
            label(CANONICAL_NULL_LABEL)
            constInt(work, 0)
            returnObject(work)
        }
    }

    if (postTextModels.mediaImageDescriptor != null ||
        postTextModels.mediaVideoDescriptor != null ||
        postTextModels.mediaGifDescriptor != null
    ) {
        filterClass.patchTimelineBridge(MEDIA_ITEM_KIND_BRIDGE, INTEGER_DESCRIPTOR, locals = 2) { p0 ->
            val work = 0
            val check = 1
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(MEDIA_KIND_UNKNOWN_LABEL))
            if (postTextModels.mediaGifDescriptor != null) {
                instanceOf(check, work, postTextModels.mediaGifDescriptor)
                ifEqz(check, Target.Local(MEDIA_KIND_CHECK_VIDEO_LABEL))
                constInt(work, 3)
                returnValue(work)
                label(MEDIA_KIND_CHECK_VIDEO_LABEL)
            }
            if (postTextModels.mediaVideoDescriptor != null) {
                instanceOf(check, work, postTextModels.mediaVideoDescriptor)
                ifEqz(check, Target.Local(MEDIA_KIND_CHECK_IMAGE_LABEL))
                constInt(work, 2)
                returnValue(work)
                label(MEDIA_KIND_CHECK_IMAGE_LABEL)
            }
            if (postTextModels.mediaImageDescriptor != null) {
                instanceOf(check, work, postTextModels.mediaImageDescriptor)
                ifEqz(check, Target.Local(MEDIA_KIND_UNKNOWN_LABEL))
                constInt(work, 1)
                returnValue(work)
            }
            label(MEDIA_KIND_UNKNOWN_LABEL)
            constInt(work, 0)
            returnValue(work)
        }
    }

    if (postTextModels.canonicalLegacyCardAccessor != null) {
        filterClass.patchTimelineBridge(CANONICAL_POST_LEGACY_CARD_BRIDGE, "Z", locals = 1) { p0 ->
            val work = 0
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(CANONICAL_FALSE_LABEL))
            checkCast(work, postTextModels.canonicalPostDescriptor)
            readModelAccessor(postTextModels.canonicalLegacyCardAccessor, work)
            ifEqz(work, Target.Local(CANONICAL_FALSE_LABEL))
            constInt(work, 1)
            returnValue(work)
            label(CANONICAL_FALSE_LABEL)
            constInt(work, 0)
            returnValue(work)
        }
    }

    if (postTextModels.canonicalLangAccessor != null) {
        filterClass.patchTimelineBridge(CANONICAL_POST_LANG_BRIDGE, STRING_DESCRIPTOR, locals = 1) { p0 ->
            val work = 0
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, postTextModels.canonicalPostDescriptor)
            readModelAccessor(postTextModels.canonicalLangAccessor, work)
            if (postTextModels.canonicalLangAccessor.field.type == STRING_DESCRIPTOR) {
                returnObject(work)
            } else {
                ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
                invokeVirtual(methodReference(OBJECT_TO_STRING_DESCRIPTOR), work)
                moveResult(work, STRING_DESCRIPTOR)
                returnObject(work)
            }
            label(CANONICAL_NULL_LABEL)
            constInt(work, 0)
            returnObject(work)
        }
    }

    if (postTextModels.hashtagsAccessor != null) {
        filterClass.patchTimelineBridge(CANONICAL_POST_HASHTAGS_BRIDGE, LIST_DESCRIPTOR, locals = 2) { p0 ->
            val work = 0
            val check = 1
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, postTextModels.canonicalPostDescriptor)
            iget(work, work, postTextModels.entityListField)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, postTextModels.entityListField.type)
            readModelAccessor(postTextModels.hashtagsAccessor, work)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            instanceOf(check, work, LIST_DESCRIPTOR)
            ifEqz(check, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, LIST_DESCRIPTOR)
            returnObject(work)
            label(CANONICAL_NULL_LABEL)
            constInt(work, 0)
            returnObject(work)
        }
    }

    if (postTextModels.hashtagEntityDescriptor != null &&
        postTextModels.hashtagEntityTextAccessor != null
    ) {
        filterClass.patchTimelineBridge(HASHTAG_ENTITY_TEXT_BRIDGE, STRING_DESCRIPTOR, locals = 1) { p0 ->
            val work = 0
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(CANONICAL_NULL_LABEL))
            checkCast(work, postTextModels.hashtagEntityDescriptor)
            readModelAccessor(postTextModels.hashtagEntityTextAccessor, work)
            returnObject(work)
            label(CANONICAL_NULL_LABEL)
            constInt(work, 0)
            returnObject(work)
        }
    }

    // Post-type flags: repost, quote tweet, and recommendation social-proof context.
    filterClass.patchTimelineBridge(IS_POST_REPOST_BRIDGE, "Z", locals = 2) { p0 ->
        val work = 0
        val check = 1
        move(work, p0, OBJECT_DESCRIPTOR)
        ifEqz(work, Target.Local(FLAG_FALSE_LABEL))
        checkCast(work, postDescriptor)
        iget(work, work, postTextModels.postResultField)
        instanceOf(check, work, postTextModels.contextualPostDescriptor)
        ifEqz(check, Target.Local(FLAG_FALSE_LABEL))
        checkCast(work, postTextModels.contextualPostDescriptor)
        readModelAccessor(postTextModels.contextualRepostedPost, work)
        ifEqz(work, Target.Local(FLAG_FALSE_LABEL))
        constInt(work, 1)
        returnValue(work)
        label(FLAG_FALSE_LABEL)
        constInt(work, 0)
        returnValue(work)
    }

    filterClass.patchTimelineBridge(IS_POST_QUOTE_BRIDGE, "Z", locals = 3) { p0 ->
        val work = 0
        val check = 1
        val contextual = 2
        move(work, p0, OBJECT_DESCRIPTOR)
        ifEqz(work, Target.Local(FLAG_FALSE_LABEL))
        checkCast(work, postDescriptor)
        iget(work, work, postTextModels.postResultField)
        instanceOf(check, work, postTextModels.contextualPostDescriptor)
        ifEqz(check, Target.Local(FLAG_FALSE_LABEL))
        checkCast(work, postTextModels.contextualPostDescriptor)
        move(contextual, work, OBJECT_DESCRIPTOR)
        readModelAccessor(postTextModels.contextualRepostedPost, work)
        ifEqz(work, Target.Local(QUOTED_CHECK_DIRECT_LABEL))
        checkCast(work, postTextModels.repostedPostDescriptor)
        readModelAccessor(postTextModels.repostedQuotedPost, work)
        ifNez(work, Target.Local(FLAG_TRUE_LABEL))
        label(QUOTED_CHECK_DIRECT_LABEL)
        move(work, contextual, OBJECT_DESCRIPTOR)
        readModelAccessor(postTextModels.contextualQuotedPost, work)
        ifEqz(work, Target.Local(FLAG_FALSE_LABEL))
        label(FLAG_TRUE_LABEL)
        constInt(work, 1)
        returnValue(work)
        label(FLAG_FALSE_LABEL)
        constInt(work, 0)
        returnValue(work)
    }

    if (postTextModels.postSocialContext != null &&
        postTextModels.socialProofSubclassDescriptors.isNotEmpty()
    ) {
        filterClass.patchTimelineBridge(IS_POST_SOCIAL_PROOF_BRIDGE, "Z", locals = 2) { p0 ->
            val work = 0
            val check = 1
            move(work, p0, OBJECT_DESCRIPTOR)
            ifEqz(work, Target.Local(FLAG_FALSE_LABEL))
            checkCast(work, postDescriptor)
            readModelAccessor(postTextModels.postSocialContext, work)
            ifEqz(work, Target.Local(FLAG_FALSE_LABEL))
            for (subclassDesc in postTextModels.socialProofSubclassDescriptors) {
                instanceOf(check, work, subclassDesc)
                ifNez(check, Target.Local(FLAG_TRUE_LABEL))
            }
            label(FLAG_FALSE_LABEL)
            constInt(work, 0)
            returnValue(work)
            label(FLAG_TRUE_LABEL)
            constInt(work, 1)
            returnValue(work)
        }
    }
}

private fun Block.emitAuthorGetter(
    workRegister: Int,
    authorField: FieldReference,
    getter: MethodReference,
    getterReturnType: String,
    nullLabel: String,
    convertToString: Boolean,
) {
    iget(workRegister, workRegister, authorField)
    ifEqz(workRegister, Target.Local(nullLabel))
    checkCast(workRegister, authorField.type)
    invokeInterface(getter, workRegister)
    moveResult(workRegister, getterReturnType)
    if (convertToString) {
        ifEqz(workRegister, Target.Local(nullLabel))
        invokeVirtual(methodReference(OBJECT_TO_STRING_DESCRIPTOR), workRegister)
        moveResult(workRegister, STRING_DESCRIPTOR)
    }
}

/**
 * Unwraps `UrtTimelinePost` through `ContextualPost` (checking `rePostedPost.quotedPost ?:
 * contextualPost.quotedPost`), checks `instance-of ContextualPost`, and leaves the level-1 quoted
 * `ContextualPost` in [workRegister], jumping to [nullLabel] if absent or not `ContextualPost`.
 */
private fun Block.readQuotedContextualPost(
    receiverRegister: Int,
    workRegister: Int,
    typeCheckRegister: Int,
    contextualRegister: Int,
    postDescriptor: String,
    postTextModels: ResolvedPostTextModels,
    checkDirectLabel: String,
    checkTypeLabel: String,
    nullLabel: String,
) {
    move(workRegister, receiverRegister, OBJECT_DESCRIPTOR)
    ifEqz(workRegister, Target.Local(nullLabel))
    checkCast(workRegister, postDescriptor)
    iget(workRegister, workRegister, postTextModels.postResultField)
    instanceOf(typeCheckRegister, workRegister, postTextModels.contextualPostDescriptor)
    ifEqz(typeCheckRegister, Target.Local(nullLabel))
    checkCast(workRegister, postTextModels.contextualPostDescriptor)
    move(contextualRegister, workRegister, OBJECT_DESCRIPTOR)
    readModelAccessor(postTextModels.contextualRepostedPost, workRegister)
    ifEqz(workRegister, Target.Local(checkDirectLabel))
    checkCast(workRegister, postTextModels.repostedPostDescriptor)
    readModelAccessor(postTextModels.repostedQuotedPost, workRegister)
    ifNez(workRegister, Target.Local(checkTypeLabel))
    label(checkDirectLabel)
    move(workRegister, contextualRegister, OBJECT_DESCRIPTOR)
    readModelAccessor(postTextModels.contextualQuotedPost, workRegister)
    ifEqz(workRegister, Target.Local(nullLabel))
    label(checkTypeLabel)
    instanceOf(typeCheckRegister, workRegister, postTextModels.contextualPostDescriptor)
    ifEqz(typeCheckRegister, Target.Local(nullLabel))
    checkCast(workRegister, postTextModels.contextualPostDescriptor)
}

/**
 * Emits the prologue shared by effective-post bridges: copies the timeline post from
 * [receiverRegister] into [workRegister], resolves `rePostedPost.canonicalPost ?: canonicalPost`
 * with null checks, jumps to [noContextualResultLabel] when absent, and leaves the effective
 * `CanonicalPost` in [workRegister].
 */
private fun Block.readEffectiveCanonicalPost(
    receiverRegister: Int,
    workRegister: Int,
    typeCheckRegister: Int,
    contextualRegister: Int,
    postDescriptor: String,
    postTextModels: ResolvedPostTextModels,
    noContextualResultLabel: String,
) {
    move(workRegister, receiverRegister, OBJECT_DESCRIPTOR)
    ifEqz(workRegister, Target.Local(noContextualResultLabel))
    checkCast(workRegister, postDescriptor)
    iget(workRegister, workRegister, postTextModels.postResultField)
    instanceOf(typeCheckRegister, workRegister, postTextModels.contextualPostDescriptor)
    ifEqz(typeCheckRegister, Target.Local(noContextualResultLabel))
    checkCast(workRegister, postTextModels.contextualPostDescriptor)
    move(contextualRegister, workRegister, OBJECT_DESCRIPTOR)
    readModelAccessor(postTextModels.contextualRepostedPost, workRegister)
    ifEqz(workRegister, Target.Local(EFFECTIVE_USE_DIRECT_LABEL))
    checkCast(workRegister, postTextModels.repostedPostDescriptor)
    readModelAccessor(postTextModels.repostedCanonicalPost, workRegister)
    ifNez(workRegister, Target.Local(EFFECTIVE_HAVE_CANONICAL_LABEL))
    label(EFFECTIVE_USE_DIRECT_LABEL)
    move(workRegister, contextualRegister, OBJECT_DESCRIPTOR)
    readModelAccessor(postTextModels.contextualCanonicalPost, workRegister)
    ifEqz(workRegister, Target.Local(noContextualResultLabel))
    label(EFFECTIVE_HAVE_CANONICAL_LABEL)
    checkCast(workRegister, postTextModels.canonicalPostDescriptor)
}
