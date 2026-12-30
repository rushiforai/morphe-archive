/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.translation

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.crimera.bytecode.Block
import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.isAssignableTo
import app.crimera.patches.common.requireAtMostOne
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.common.valueReachesRegister
import app.crimera.patches.newx.misc.canonicalurls.resolveUrlEntityFields
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.extension.newXInitHook
import app.crimera.patches.newx.misc.postoptions.TRANSLATE_ACTION
import app.crimera.patches.newx.misc.postoptions.newXPostOption
import app.crimera.patches.newx.models.ResolvedNewXPostModels
import app.crimera.patches.newx.models.ResolvedNewXTimelineModels
import app.crimera.patches.newx.models.fieldForToStringLabel
import app.crimera.patches.newx.models.newXPostModelResolutionPatch
import app.crimera.patches.newx.models.newXTimelineModelResolutionPatch
import app.crimera.patches.newx.models.patchBridge
import app.crimera.patches.newx.models.requireBridge
import app.crimera.patches.newx.models.requirePublicFields
import app.crimera.patches.newx.models.resolveFieldAccessor
import app.crimera.patches.newx.models.resolvedNewXPostModels
import app.crimera.patches.newx.models.resolvedNewXTimelineModels
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.Groups
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.timeline.newXTimelineFilterPatch
import app.crimera.patches.newx.timeline.postfilter.newXTimelineTextModelAdapterPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.NewXUrlEntityFingerprint
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.customScreen
import app.crimera.patches.settings.group
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.toggle
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.cloneMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val POST_TRANSLATOR_DESCRIPTOR =
    "Lapp/morphe/extension/newx/translation/PostTranslator;"
private const val POST_ENTITY_SPANNER_DESCRIPTOR =
    "Lapp/morphe/extension/newx/translation/PostEntitySpanner;"
private const val TRANSLATOR_FRAGMENT_DESCRIPTOR =
    "Lapp/morphe/extension/newx/translation/TranslatorFragment;"
private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val LIST_DESCRIPTOR = "Ljava/util/List;"
private const val MAP_DESCRIPTOR = "Ljava/util/Map;"
private const val CONTEXT_DESCRIPTOR = "Landroid/content/Context;"
private const val UNIT_DESCRIPTOR = "Lkotlin/Unit;"
private const val FUNCTION1_DESCRIPTOR = "Lkotlin/jvm/functions/Function1;"
private const val COMPOSER_DESCRIPTOR = "Landroidx/compose/runtime/Composer;"
private const val GROK_PACKAGE = "Lcom/x/urt/items/post/translate/grok/"

private const val INIT_ON_APP_CREATE_METHOD = "initOnAppCreate($CONTEXT_DESCRIPTOR)V"
private const val RESOLVE_DETAIL_INITIAL_METHOD =
    "resolveDetailInitialTranslation($OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR)$OBJECT_DESCRIPTOR"
private const val TRANSLATE_METHOD = "translate(Ljava/lang/Object;Ljava/lang/Object;)Z"
private const val SHOULD_ENABLE_FEATURE_METHOD = "shouldEnableFeature(Z)Z"
private const val SHOULD_ENABLE_POLL_METHOD = "shouldEnablePollTranslation(Z)Z"
private const val SHOULD_SHOW_BUTTON_METHOD = "shouldShowButton(Z)Z"
private const val USE_ORIGINAL_SETTINGS_METHOD = "useOriginalSettings(Z)Z"
private const val USE_TIMELINE_ORIGINAL_SETTINGS_METHOD = "useTimelineOriginalSettings(Z)Z"
private const val SHOULD_CREATE_TIMELINE_TRANSLATOR_METHOD = "shouldCreateTimelineTranslator(Z)Z"
private const val OVERRIDE_SURFACE_FLAG_METHOD = "overrideSurfaceFeatureFlag(Ljava/lang/String;Z)Z"
private const val SHOULD_ENABLE_COMMUNITY_NOTE_AUTO_METHOD = "shouldEnableCommunityNoteAutoTranslate(Z)Z"
private const val SHOULD_ENABLE_BIO_AUTO_METHOD = "shouldEnableBioAutoTranslate(Z)Z"
private const val SHOULD_ENABLE_NOTIFICATIONS_AUTO_METHOD = "shouldEnableNotificationsAutoTranslate(Z)Z"
private const val MARK_NOTIFICATION_PRESENTER_METHOD = "markNotificationPresenter(Ljava/lang/Object;)V"
private const val POLL_CHOICES_METHOD = "pollChoicesFromBindings(Ljava/util/Map;)Ljava/util/List;"

private const val POST_TRANSLATION_FEATURE_FLAG = "grok_translations_post_translation_is_enabled"
private const val POST_AUTO_TRANSLATION_FEATURE_FLAG = "grok_translations_post_auto_translation_is_enabled"
private const val POLL_TRANSLATION_FEATURE_FLAG = "grok_translations_poll_translation_is_enabled"
private const val COMMUNITY_NOTE_AUTO_TRANSLATION_FLAG =
    "grok_translations_community_note_auto_translation_is_enabled"
private const val BIO_TRANSLATION_FLAG = "grok_translations_bio_translation_is_enabled"
private const val BIO_AUTO_TRANSLATION_FLAG = "grok_translations_bio_auto_translation_is_enabled"
private const val NOTIFICATION_AUTO_TRANSLATION_FLAG =
    "grok_translations_notification_auto_translation_is_enabled"
private const val FEATURE_SWITCHES_REPO_DESCRIPTOR = "Lcom/x/featureswitches/FeatureSwitchesRepository;"

private const val NO_POLL_LABEL = "piko_translation_no_poll"
private const val NO_MODEL_POLL_LABEL = "piko_translation_no_model_poll"
private const val NO_CANONICAL_POST_LABEL = "piko_translation_no_canonical_post"
private const val FALLBACK_CANONICAL_POST_LABEL = "piko_translation_fallback_canonical_post"
private const val NO_NOTE_TRANSLATION_TEXT_LABEL = "piko_translation_no_note_text"
private const val NO_NOTE_TRANSLATION_ENTITIES_LABEL = "piko_translation_no_note_entities"

private val FIELD_READ_OPCODES =
    setOf(
        Opcode.IGET,
        Opcode.IGET_WIDE,
        Opcode.IGET_OBJECT,
        Opcode.IGET_BOOLEAN,
        Opcode.IGET_BYTE,
        Opcode.IGET_CHAR,
        Opcode.IGET_SHORT,
    )

private object TranslatedPostFingerprint : Fingerprint(
    definingClass = "Lcom/x/groktranslate/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("TranslatedPost(text=")),
)

private object PostEntityListFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/text/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("PostEntityList(mentions=")),
)

private object DisplayTextRangeFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/text/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("DisplayTextRange(startIdx=")),
)

private object MentionEntityFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/text/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("MentionEntity(userId=")),
)

private object HashtagEntityFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/text/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("HashtagEntity(text=")),
)

private object CashtagEntityFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/text/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("CashtagEntity(text=")),
)

private object NotePostFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/notes/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(
        string("NotePost(isExpandable="),
        string(", noteTweetResult="),
    ),
)

private object NotePostBodyFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/notes/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(
        string("NotePost(postEntityList="),
        string(", text="),
    ),
)

private object GrokTranslateRequestFingerprint : Fingerprint(
    definingClass = "Lcom/x/ai/grok/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("GrokTranslateRequest(id=")),
)

private object LegacyCardFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/cards/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("LegacyCard(cardPlatform=")),
)

private object StringValueFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/cards/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("StringValue(value=")),
)

private object GrokPostStateFingerprint : Fingerprint(
    definingClass = GROK_PACKAGE,
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("GrokTranslatePostState(shouldShowTranslation=")),
)

private object AvailableTranslationFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("Available(translation="), string(", pollTranslations=")),
)

private data class ResolvedGetter(
    val reference: MethodReference,
    val isInterface: Boolean,
)

private data class BooleanResult(
    val resultIndex: Int,
    val resultRegister: Int,
)

private data class ResolvedTranslationPath(
    val fetchMethod: MutableMethod,
    val presenterDescriptor: String,
    val presenterParameterRegister: Int,
    val callbackParameterRegister: Int,
    val presenterModelField: FieldReference,
    val modelIdGetter: ResolvedGetter,
    val modelTextGetter: ResolvedGetter,
    val modelSourceGetter: ResolvedGetter,
    val modelCardGetter: ResolvedGetter,
    val cardBindingsGetter: ResolvedGetter,
    val stringValueClass: String,
    val stringValueField: FieldReference,
    val translatedPostConstructor: MethodReference,
    val postEntityListConstructor: MethodReference,
    val completedConstructor: MethodReference,
    val presenterComposeMethod: MutableMethod,
    val loadingSingleton: FieldReference,
    val errorSingleton: FieldReference,
    val unitSingleton: FieldReference,
    val modelEligibilityGetter: MethodReference,
)

@Suppress("unused")
val newXTranslatorPatch =
    patch(
        name = "NewX: Translator",
        description = "Adds a Translate post-menu option and optional inline/auto translation across timelines, replies, " +
            "quoted posts, nested quoted posts, video captions, X Articles, Community Notes, bios, and notifications " +
            "with free or custom translators (Google, Bing, Lingva, FxTwitter, OpenAI-compatible, Anthropic, Gemini, " +
            "DeepL, DeepLX, LibreTranslate).",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(
            newXExtensionPatch,
            newXTimelineModelResolutionPatch,
            newXPostModelResolutionPatch,
            newXTimelineTextModelAdapterPatch,
            newXTimelineFilterPatch,
        )

        newXSettings {
            category(Categories.CONTENT) {
                group(Groups.TRANSLATION) {
                    toggle(
                        id = "newx.translation.menu_option",
                        strings = settingStrings("piko_newx_translation_menu_option"),
                        order = 100,
                        defaultValue = true,
                    )
                    toggle(
                        id = "newx.translation.force_button",
                        strings = settingStrings("piko_newx_translation_force_button"),
                        order = 200,
                        defaultValue = false,
                    )
                    toggle(
                        id = "newx.translation.inline",
                        strings = settingStrings("piko_newx_translation_inline"),
                        order = 300,
                        defaultValue = false,
                    )
                    toggle(
                        id = "newx.translation.auto_all",
                        strings = settingStrings("piko_newx_translation_auto_all"),
                        order = 340,
                        defaultValue = false,
                    )
                    toggle(
                        id = "newx.translation.auto",
                        strings = settingStrings("piko_newx_translation_auto"),
                        order = 350,
                        defaultValue = false,
                    )
                    toggle(
                        id = "newx.translation.pretranslate_hold",
                        strings = settingStrings("piko_newx_translation_pretranslate_hold"),
                        order = 360,
                        defaultValue = true,
                    )
                    toggle(
                        id = "newx.translation.article_auto",
                        strings = settingStrings("piko_newx_translation_article_auto"),
                        order = 375,
                        defaultValue = false,
                    )
                    toggle(
                        id = "newx.translation.fallback_google",
                        strings = settingStrings("piko_newx_translation_fallback_google"),
                        order = 378,
                        defaultValue = true,
                    )
                    toggle(
                        id = "newx.translation.bilingual",
                        strings = settingStrings("piko_newx_translation_bilingual"),
                        order = 380,
                        defaultValue = false,
                    )
                    toggle(
                        id = "newx.translation.community_notes_auto",
                        strings = settingStrings("piko_newx_translation_community_notes_auto"),
                        order = 385,
                        defaultValue = false,
                    )
                    toggle(
                        id = "newx.translation.bio_auto",
                        strings = settingStrings("piko_newx_translation_bio_auto"),
                        order = 390,
                        defaultValue = false,
                    )
                    toggle(
                        id = "newx.translation.notifications_auto",
                        strings = settingStrings("piko_newx_translation_notifications_auto"),
                        order = 395,
                        defaultValue = false,
                    )
                    toggle(
                        id = "newx.translation.quoted_auto",
                        strings = settingStrings("piko_newx_translation_quoted_auto"),
                        order = 396,
                        defaultValue = true,
                    )
                    toggle(
                        id = "newx.translation.nested_quoted_auto",
                        strings = settingStrings("piko_newx_translation_nested_quoted_auto"),
                        order = 397,
                        defaultValue = true,
                    )
                    toggle(
                        id = "newx.translation.video_auto",
                        strings = settingStrings("piko_newx_translation_video_auto"),
                        order = 399,
                        defaultValue = true,
                    )
                    customScreen(
                        id = "newx.translation.translator",
                        strings = settingStrings("piko_newx_translation_translator"),
                        order = 400,
                        fragmentClassDescriptor = TRANSLATOR_FRAGMENT_DESCRIPTOR,
                    )
                }
            }
        }
        newXPostOption(
            handlerDescriptor = POST_TRANSLATOR_DESCRIPTOR,
            actionName = TRANSLATE_ACTION,
            iconResourceName = "ic_vector_globe_stroke",
            order = 250,
        )

        execute {
            requireExactlyOne(
                "NewX PostTranslator.isPatchEnabled",
                mutableClassDefBy(POST_TRANSLATOR_DESCRIPTOR).methods.filter { method ->
                    method.name == "isPatchEnabled" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "Z"
                },
            ).returnEarly(true)
            val timelineModels = resolvedNewXTimelineModels()
            patchPostMenuBridges(timelineModels)
            patchDisplayTextBridges(timelineModels, resolvedNewXPostModels())
            val path = resolveTranslationPath()
            patchEntitySpannerBridges()
            patchTranslationBridges(path)
            patchComposeStateBridges(path)
            patchInlineRequest(path)
            patchVisibility(path)
            patchAutoTranslation(path)
            val timelineComposeMethod = patchTimelineAutoTranslation(path)
            patchAutoTranslateSurfaces(timelineComposeMethod)
            patchArticleAutoTranslation()
            patchQuotedPostAutoTranslation()
            patchNestedQuotedPostAutoTranslation()
            patchVideoCaptionAutoTranslation()
            hookTranslatorAppInit()
        }
    }

private fun hookTranslatorAppInit() {
    val applicationOnCreate = newXInitHook.fingerprint.method
    val contextReg = applicationOnCreate.p0Register
    applicationOnCreate.insertHook(0, relocateBranchTargets = false) {
        val initRef = methodReference("$POST_TRANSLATOR_DESCRIPTOR->$INIT_ON_APP_CREATE_METHOD")
        if (contextReg < 16) {
            invokeStatic(initRef, contextReg)
        } else {
            val ctx = scratchRegister(RegisterLimit.FOUR_BIT)
            move(ctx, contextReg, CONTEXT_DESCRIPTOR)
            invokeStatic(initRef, ctx)
        }
    }
}

private fun patchPostMenuBridges(timelineModels: ResolvedNewXTimelineModels) {
    val extensionClass = mutableClassDefBy(POST_TRANSLATOR_DESCRIPTOR)
    // The casts throw for a non-post timeline item; the extension treats that as "no post".
    val readPostText = extensionClass.requireBridge("readPostText", OBJECT_DESCRIPTOR, STRING_DESCRIPTOR)
    readPostText.patchBridge {
        val post = readPostText.p0Register
        checkCast(post, timelineModels.postDescriptor)
        invokeVirtual(timelineModels.postTextGetter, post)
        moveResult(post, STRING_DESCRIPTOR)
        returnObject(post)
    }
    val readPostId = extensionClass.requireBridge("readPostId", OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR)
    readPostId.patchBridge {
        val post = readPostId.p0Register
        checkCast(post, timelineModels.postDescriptor)
        invokeVirtual(timelineModels.postIdGetter, post)
        moveResult(post, timelineModels.postIdGetter.returnType)
        returnObject(post)
    }
}

/**
 * Bridges for the text X actually renders: the post's display range (which hides leading reply
 * mentions and trailing media/quote links) and its URL entities (t.co links shown as display URLs).
 * The range and entity getters are resolved on the post interface shared by the canonical post and
 * the inline translation presenter's model.
 */
private fun patchDisplayTextBridges(
    timelineModels: ResolvedNewXTimelineModels,
    postModels: ResolvedNewXPostModels,
) {
    val extensionClass = mutableClassDefBy(POST_TRANSLATOR_DESCRIPTOR)

    val rangeMatch = DisplayTextRangeFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX display text range model", matches)
    }
    val rangeStartField = rangeMatch.toStringField("DisplayTextRange(startIdx=")
    val rangeEndField = rangeMatch.toStringField(", endIdx=")
    val entityListMatch = PostEntityListFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX post entity-list model", matches)
    }
    val urlsField = entityListMatch.toStringField(", urls=")
    val urlEntityMatch = NewXUrlEntityFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX URL entity model", matches)
    }
    val urlEntityFields = resolveUrlEntityFields(urlEntityMatch)
    val urlField = urlEntityFields.url
    val displayUrlField = urlEntityFields.displayUrl
    listOf(rangeStartField, rangeEndField, urlsField, urlField, displayUrlField).forEach { exposeField(it) }
    listOf(rangeMatch, entityListMatch, urlEntityMatch).forEach { requirePublicClass(it.originalClassDef.type) }

    val postMethods = methodsForModel(postModels.canonicalPostDescriptor)
    fun interfaceGetter(label: String, returnType: String): ResolvedGetter =
        requireExactlyOne(
            label,
            postMethods.filter { method ->
                method.parameterTypes.isEmpty() && method.returnType == returnType &&
                    mutableClassDefByOrNull(method.definingClass)
                        ?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } == true
            },
        ).toResolvedGetter().also { exposeGetter(it) }
    val rangeGetter = interfaceGetter("NewX post display-range getter", rangeMatch.originalClassDef.type)
    val entityListGetter = interfaceGetter("NewX post entity-list getter", entityListMatch.originalClassDef.type)

    val notePostMatch =
        NotePostFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
            requireExactlyOne("NewX note post model", matches)
        }
    val notePostDescriptor = notePostMatch.originalClassDef.type
    val noteResultField = notePostMatch.toStringField(", noteTweetResult=")
    exposeField(noteResultField)
    val noteResultBase = mutableClassDefByOrNull(noteResultField.type)
        ?: throw PatchException("NewX note translation result type is unavailable: ${noteResultField.type}")
    requirePublicClass(noteResultField.type)
    if (!AccessFlags.INTERFACE.isSet(noteResultBase.accessFlags) &&
        !AccessFlags.ABSTRACT.isSet(noteResultBase.accessFlags)
    ) {
        throw PatchException("NewX note translation result type is not an interface or abstract class: $noteResultBase")
    }
    val notePostBodyMatch =
        NotePostBodyFingerprint.scopedMatchAllOrNull().orEmpty().filter { match ->
            isAssignableTo(match.originalClassDef.type, noteResultField.type)
        }.let { matches ->
            requireExactlyOne("NewX note translation body model", matches)
        }
    val notePostBodyDescriptor = notePostBodyMatch.originalClassDef.type
    val noteTextField = notePostBodyMatch.method.resolveNotePostBodyTextField()
    val noteEntityListField = notePostBodyMatch.toStringField("NotePost(postEntityList=")
    if (noteTextField.type != STRING_DESCRIPTOR) {
        throw PatchException("NewX note translation body text is not a String: $noteTextField")
    }
    if (noteEntityListField.type != entityListMatch.originalClassDef.type) {
        throw PatchException(
            "NewX note translation entity list does not match the post entity-list model: " +
                "$noteEntityListField vs ${entityListMatch.originalClassDef.type}",
        )
    }
    requirePublicClass(notePostDescriptor)
    requirePublicClass(notePostBodyDescriptor)
    exposeField(noteTextField)
    exposeField(noteEntityListField)
    val notePostGetter = interfaceGetter("NewX post note-body getter", notePostDescriptor)

    val resultAccessor =
        mutableClassDefBy(timelineModels.postDescriptor)
            .resolveFieldAccessor(timelineModels.postResultField, "timeline post result")
    requirePublicClass(postModels.contextualPostDescriptor)
    requirePublicClass(postModels.contextualRepostedPostField.type)
    mutableClassDefBy(postModels.contextualPostDescriptor)
        .requirePublicFields(
            listOf(
                postModels.contextualCanonicalPostField,
                postModels.contextualRepostedPostField,
            ),
        )
    mutableClassDefBy(postModels.contextualRepostedPostField.type)
        .requirePublicFields(listOf(postModels.repostedCanonicalPostField))
    val readCanonicalPost = extensionClass.requireBridge("readCanonicalPost", OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR)
        .withLocals(extensionClass, 1)
    readCanonicalPost.patchBridge {
        val post = readCanonicalPost.p0Register
        val temp = 0
        checkCast(post, timelineModels.postDescriptor)
        val getter = resultAccessor.getter
        if (getter == null) {
            iget(post, post, resultAccessor.field)
        } else {
            invokeVirtual(getter, post)
            moveResult(post, resultAccessor.field.type)
        }
        instanceOf(temp, post, postModels.contextualPostDescriptor)
        ifEqz(temp, Target.Local(NO_CANONICAL_POST_LABEL))
        checkCast(post, postModels.contextualPostDescriptor)
        iget(temp, post, postModels.contextualRepostedPostField)
        ifEqz(temp, Target.Local(FALLBACK_CANONICAL_POST_LABEL))
        iget(temp, temp, postModels.repostedCanonicalPostField)
        ifEqz(temp, Target.Local(FALLBACK_CANONICAL_POST_LABEL))
        returnObject(temp)
        label(FALLBACK_CANONICAL_POST_LABEL)
        iget(post, post, postModels.contextualCanonicalPostField)
        returnObject(post)
        label(NO_CANONICAL_POST_LABEL)
        constInt(temp, 0)
        returnObject(temp)
    }

    fun getterBridge(name: String, getter: ResolvedGetter) {
        val bridge = extensionClass.requireBridge(name, OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR)
        bridge.patchBridge {
            val value = bridge.p0Register
            checkCast(value, getter.reference.definingClass)
            invokeGetter(getter, value)
            moveResult(value, getter.reference.returnType)
            returnObject(value)
        }
    }
    getterBridge("readDisplayTextRange", rangeGetter)
    getterBridge("readEntityList", entityListGetter)

    fun noteFieldBridge(name: String, returnType: String, field: FieldReference, nullLabel: String) {
        val bridge = extensionClass.requireBridge(name, OBJECT_DESCRIPTOR, returnType)
            .withLocals(extensionClass, 1)
        bridge.patchBridge {
            val post = bridge.p0Register
            val isNoteBody = 0
            checkCast(post, notePostGetter.reference.definingClass)
            invokeGetter(notePostGetter, post)
            moveResult(post, notePostGetter.reference.returnType)
            ifEqz(post, Target.Local(nullLabel))
            checkCast(post, notePostDescriptor)
            iget(post, post, noteResultField)
            instanceOf(isNoteBody, post, notePostBodyDescriptor)
            ifEqz(isNoteBody, Target.Local(nullLabel))
            checkCast(post, notePostBodyDescriptor)
            iget(post, post, field)
            returnObject(post)
            label(nullLabel)
            constInt(isNoteBody, 0)
            returnObject(isNoteBody)
        }
    }
    noteFieldBridge(
        "readNoteText",
        STRING_DESCRIPTOR,
        noteTextField,
        NO_NOTE_TRANSLATION_TEXT_LABEL,
    )
    noteFieldBridge(
        "readNoteEntityList",
        OBJECT_DESCRIPTOR,
        noteEntityListField,
        NO_NOTE_TRANSLATION_ENTITIES_LABEL,
    )

    extensionClass.patchFieldBridge("readRangeStart", rangeMatch.originalClassDef.type, rangeStartField, "I")
    extensionClass.patchFieldBridge("readRangeEnd", rangeMatch.originalClassDef.type, rangeEndField, "I")
    extensionClass.patchFieldBridge("readUrlEntities", entityListMatch.originalClassDef.type, urlsField, LIST_DESCRIPTOR)
    extensionClass.patchFieldBridge("readUrlEntityUrl", urlEntityMatch.originalClassDef.type, urlField, STRING_DESCRIPTOR)
    extensionClass.patchFieldBridge("readUrlEntityDisplayUrl", urlEntityMatch.originalClassDef.type, displayUrlField, STRING_DESCRIPTOR)
}

/**
 * The model field printed after [label] in this match's `toString`. R8 may outline small
 * `toString` bodies into a shared static `StringBuilder` helper (e.g. `m(int, String, int, String,
 * String)` building `p1 + p0 + p3 + p2 + p4`); then the field is the argument the helper appends
 * immediately after the label's argument. That trace is exact, so it wins: the generic label lookup
 * pairs labels with reads by instruction order and picked `endIdx` for `startIdx` on 12.38.
 */
private fun Match.toStringField(label: String): FieldReference =
    method.outlinedToStringField(label) ?: fieldForToStringLabel(label)

/**
 * The concrete note body reads its text field after the `, inlineMedia=` label, then passes both
 * values to an outlined formatter. Since the text label is not adjacent to the field read, use the
 * model invariant that text is the only String-typed instance field read in this `toString`.
 */
internal fun Method.resolveNotePostBodyTextField(): FieldReference {
    val candidates =
        instructions.mapNotNull { instruction ->
            if (instruction.opcode !in FIELD_READ_OPCODES) return@mapNotNull null
            instruction.getReference<FieldReference>()
        }.filter { field ->
            field.definingClass == definingClass && field.type == STRING_DESCRIPTOR
        }.distinctBy { field -> field.toString() }
    return requireExactlyOne("NewX note post body text field in $this", candidates)
}

private fun Method.outlinedToStringField(label: String): FieldReference? {
    val instructions = instructions.toList()
    fun definedAt(register: Int, callIndex: Int, matches: (Int) -> Boolean): List<Int> =
        instructions.indices.filter { index ->
            index < callIndex && matches(index) &&
                instructions.valueReachesRegister(
                    index,
                    (instructions[index] as OneRegisterInstruction).registerA,
                    callIndex,
                    register,
                )
        }
    val candidates = instructions.withIndex().flatMap { (callIndex, call) ->
        if (call.opcode !in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) return@flatMap emptyList()
        val helper = call.getReference<MethodReference>() ?: return@flatMap emptyList()
        val appendOrder = classDefByOrNull(helper.definingClass)?.methods
            ?.singleOrNull { it.toReference().toString() == helper.toString() }
            ?.stringBuilderParameterOrder() ?: return@flatMap emptyList()
        val arguments = call.registersUsed
        val labelSlots = arguments.indices.filter { slot ->
            definedAt(arguments[slot], callIndex) { index ->
                instructions[index].getReference<StringReference>()?.string == label
            }.isNotEmpty()
        }
        labelSlots.flatMap { labelSlot ->
            val fieldSlot = appendOrder.getOrNull(appendOrder.indexOf(labelSlot) + 1) ?: return@flatMap emptyList()
            val register = arguments.getOrNull(fieldSlot) ?: return@flatMap emptyList()
            definedAt(register, callIndex) { index ->
                instructions[index].opcode in FIELD_READ_OPCODES &&
                    instructions[index].getReference<FieldReference>()?.definingClass == definingClass
            }.mapNotNull { index -> instructions[index].getReference<FieldReference>() }
        }
    }.distinctBy { it.toString() }
    return requireAtMostOne("NewX outlined toString field for '$label' in $this", candidates)
}

/**
 * Parameter slots of a static `StringBuilder` helper in the order they are written: the
 * `StringBuilder(String)` seed, then each `append`. Null unless every write reads a parameter.
 */
internal fun Method.stringBuilderParameterOrder(): List<Int>? {
    if (!AccessFlags.STATIC.isSet(accessFlags)) return null
    val implementation = implementation ?: return null
    val parameterStart = implementation.registerCount - parameterTypes.sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }
    val order = mutableListOf<Int>()
    for (instruction in implementation.instructions) {
        val reference = instruction.getReference<MethodReference>() ?: continue
        if (reference.definingClass != "Ljava/lang/StringBuilder;") continue
        val isWrite = (reference.name == "<init>" && reference.parameterTypes.size == 1) || reference.name == "append"
        if (!isWrite) continue
        val slot = instruction.registersUsed.getOrNull(1)?.minus(parameterStart) ?: return null
        if (slot < 0) return null
        order += slot
    }
    return order.takeIf { it.isNotEmpty() }
}

private fun resolveTranslationPath(): ResolvedTranslationPath {
    val requestClass =
        GrokTranslateRequestFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
            requireExactlyOne("NewX Grok translation request model", matches).originalClassDef
        }
    val requestConstructor =
        requireExactlyOne(
            "NewX Grok translation request constructor",
            requestClass.methods.filter { method ->
                method.name == "<init>" &&
                    method.parameterTypes.map(CharSequence::toString) ==
                    listOf(STRING_DESCRIPTOR, STRING_DESCRIPTOR, STRING_DESCRIPTOR)
            },
        )
    val directFetchMatches =
        Fingerprint(
            definingClass = GROK_PACKAGE,
            returnType = OBJECT_DESCRIPTOR,
            filters = listOf(string("POST"), methodCall(smali = requestConstructor.toString())),
        ).scopedMatchAllOrNull().orEmpty()
    val delegatedFetchMatches =
        Fingerprint(
            definingClass = "Lcom/x/repositories/",
            filters = listOf(string("POST"), methodCall(smali = requestConstructor.toString())),
        ).scopedMatchAllOrNull().orEmpty().flatMap { repoMatch ->
            Fingerprint(
                definingClass = GROK_PACKAGE,
                returnType = OBJECT_DESCRIPTOR,
                filters = listOf(methodCall(smali = repoMatch.originalMethod.toString())),
            ).scopedMatchAllOrNull().orEmpty()
        }
    val fetchMatches =
        (directFetchMatches + delegatedFetchMatches).distinctBy { it.originalMethod.toString() }
    val fetchMethod = requireExactlyOne("NewX post-specific Grok translation request handler", fetchMatches).method
    val isStatic = AccessFlags.STATIC.isSet(fetchMethod.accessFlags)
    val presenterDescriptor =
        if (isStatic) {
            requireExactlyOne(
                "NewX static post-translation presenter parameter",
                fetchMethod.parameterTypes.withIndex().filter { (_, type) ->
                    type.toString() == fetchMethod.definingClass &&
                        mutableClassDefByOrNull(type.toString())?.methods?.any { candidate ->
                            candidate.parameterTypes.any { it.toString() == COMPOSER_DESCRIPTOR }
                        } == true
                },
            ).value.toString()
        } else {
            fetchMethod.definingClass
        }
    val presenterClass = mutableClassDefBy(presenterDescriptor)
    val presenterParameterRegister =
        if (isStatic) {
            val index =
                requireExactlyOne(
                    "NewX static Grok handler presenter parameter index",
                    fetchMethod.parameterTypes.withIndex().filter { (_, type) -> type.toString() == presenterDescriptor },
                ).index
            fetchMethod.parameterRegister(index)
        } else {
            fetchMethod.p0Register
        }

    val legacyCardClass =
        LegacyCardFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
            requireExactlyOne("NewX legacy card model", matches).originalClassDef
        }
    val presenterModelField =
        requireExactlyOne(
            "NewX Grok post presenter model field",
            presenterClass.fields.filter { field ->
                if (AccessFlags.STATIC.isSet(field.accessFlags)) return@filter false
                val methods = methodsForModel(field.type)
                methods.any { method ->
                    method.name == "getText" && method.parameterTypes.isEmpty() && method.returnType == STRING_DESCRIPTOR
                } && methods.any { method -> method.parameterTypes.isEmpty() && method.returnType == legacyCardClass.type }
            },
        )
    val modelMethods = methodsForModel(presenterModelField.type)
    val modelMethodOwners = modelMethods.map { it.definingClass }.toSet()
    val modelIdGetter =
        requireExactlyOne(
            "NewX post-model id getter",
            modelMethods.filter { method ->
                method.name == "getId" && method.parameterTypes.isEmpty() && method.returnType.startsWith("L")
            }.distinctBy { it.definingClass + "->" + it.name + ":" + it.returnType },
        ).toResolvedGetter()
    val modelTextGetter =
        requireExactlyOne(
            "NewX post-model text getter",
            modelMethods.filter { method ->
                method.name == "getText" && method.parameterTypes.isEmpty() && method.returnType == STRING_DESCRIPTOR
            },
        ).toResolvedGetter()
    val modelCardGetter =
        requireExactlyOne(
            "NewX post-model legacy-card getter",
            modelMethods.filter { method ->
                method.parameterTypes.isEmpty() && method.returnType == legacyCardClass.type
            },
        ).toResolvedGetter()
    val cardBindingsGetter =
        requireExactlyOne(
            "NewX legacy-card bindings getter",
            legacyCardClass.methods.filter { method ->
                method.parameterTypes.isEmpty() && method.returnType == MAP_DESCRIPTOR
            },
        ).toResolvedGetter()
    val modelSourceGetter =
        resolveGoogleSourceLanguageGetter(fetchMethod, presenterModelField, modelMethodOwners::contains)
            .toResolvedGetter()

    val composeMethod =
        requireExactlyOne(
            "NewX Grok post presenter translation Compose method",
            presenterClass.methods.filter { method ->
                method.parameterTypes.any { it.toString() == COMPOSER_DESCRIPTOR } &&
                    method.hasString(POLL_TRANSLATION_FEATURE_FLAG) &&
                    method.hasString(POST_AUTO_TRANSLATION_FEATURE_FLAG) &&
                    method.instructions.any { instruction ->
                        val reference = instruction.getReference<MethodReference>() ?: return@any false
                        reference.returnType == "Z" && reference.parameterTypes.isEmpty() &&
                            reference.definingClass in modelMethodOwners
                    }
            },
        )
    val modelEligibilityGetter = resolveModelEligibilityGetter(composeMethod, modelMethodOwners)

    exposeField(presenterModelField)
    listOf(modelIdGetter, modelTextGetter, modelSourceGetter, modelCardGetter, cardBindingsGetter)
        .forEach { exposeGetter(it) }

    val stringValue =
        StringValueFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
            requireExactlyOne("NewX poll binding StringValue model", matches)
        }
    val stringValueField = stringValue.fieldForToStringLabel("StringValue(value=")
    exposeField(stringValueField)
    requirePublicClass(stringValue.originalClassDef.type)

    val translatedPost =
        TranslatedPostFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
            requireExactlyOne("NewX translated post model", matches).originalClassDef
        }
    val entityList =
        PostEntityListFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
            requireExactlyOne("NewX translated post entity-list model", matches).originalClassDef
        }
    requirePublicClass(translatedPost.type)
    requirePublicClass(entityList.type)
    val translatedPostConstructor =
        requireExactlyOne(
            "NewX translated post constructor",
            translatedPost.methods.filter { method ->
                method.name == "<init>" &&
                    method.parameterTypes.map(CharSequence::toString) ==
                    listOf(STRING_DESCRIPTOR, entityList.type, LIST_DESCRIPTOR)
            },
        ).toReference().also { exposeMethod(it) }
    val postEntityListConstructor =
        requireExactlyOne(
            "NewX empty translated post entity-list constructor",
            entityList.methods.filter { method ->
                method.name == "<init>" && method.parameterTypes.size == 6 &&
                    method.parameterTypes.all { it.toString() == LIST_DESCRIPTOR }
            },
        ).toReference().also { exposeMethod(it) }

    val stateInterface = resolveTranslationStateInterface()
    val completedClass = resolveStateClass("Completed(content=", stateInterface)
    requirePublicClass(completedClass.type)
    val completedConstructor =
        requireExactlyOne(
            "NewX completed translation state constructor",
            completedClass.methods.filter { method ->
                method.name == "<init>" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf(OBJECT_DESCRIPTOR, STRING_DESCRIPTOR)
            },
        ).toReference().also { exposeMethod(it) }
    val loadingSingleton = resolveStateSingleton("Loading", stateInterface)
    val errorSingleton = resolveStateSingleton("Error", stateInterface)

    val callbackParameterIndex =
        requireExactlyOne(
            "NewX Grok translation event callback parameter",
            fetchMethod.parameterTypes.withIndex().filter { (_, type) ->
                isAssignableTo(type.toString(), FUNCTION1_DESCRIPTOR)
            },
        ).index
    val unitSingleton =
        requireExactlyOne(
            "NewX Grok translation handler Unit return singleton",
            fetchMethod.instructions.mapNotNull { instruction ->
                instruction.getReference<FieldReference>()
                    ?.takeIf { it.definingClass == UNIT_DESCRIPTOR && it.type == UNIT_DESCRIPTOR }
            }.distinctBy { it.toString() },
        )

    return ResolvedTranslationPath(
        fetchMethod = fetchMethod,
        presenterDescriptor = presenterDescriptor,
        presenterParameterRegister = presenterParameterRegister,
        callbackParameterRegister = fetchMethod.parameterRegister(callbackParameterIndex),
        presenterModelField = presenterModelField,
        modelIdGetter = modelIdGetter,
        modelTextGetter = modelTextGetter,
        modelSourceGetter = modelSourceGetter,
        modelCardGetter = modelCardGetter,
        cardBindingsGetter = cardBindingsGetter,
        stringValueClass = stringValue.originalClassDef.type,
        stringValueField = stringValueField,
        translatedPostConstructor = translatedPostConstructor,
        postEntityListConstructor = postEntityListConstructor,
        completedConstructor = completedConstructor,
        presenterComposeMethod = composeMethod,
        loadingSingleton = loadingSingleton,
        errorSingleton = errorSingleton,
        unitSingleton = unitSingleton,
        modelEligibilityGetter = modelEligibilityGetter,
    )
}

private fun Method.hasString(value: String): Boolean =
    instructions.any { instruction -> instruction.getReference<StringReference>()?.string == value }

private fun methodsForModel(modelDescriptor: String): List<Method> {
    val classes = mutableListOf<ClassDef>()
    val visited = mutableSetOf<String>()
    fun visit(descriptor: String) {
        if (!visited.add(descriptor)) return
        val classDef = classDefByOrNull(descriptor) ?: return
        classes += classDef
        classDef.interfaces.forEach { visit(it.toString()) }
        classDef.superclass?.let(::visit)
    }
    visit(modelDescriptor)
    return classes.flatMap { it.methods }
}

private fun Method.toResolvedGetter(): ResolvedGetter =
    toReference().toResolvedGetter()

private fun MethodReference.toResolvedGetter(): ResolvedGetter {
    val owner = mutableClassDefByOrNull(definingClass)
        ?: throw PatchException("NewX model getter owner was not found: $this")
    return ResolvedGetter(this, AccessFlags.INTERFACE.isSet(owner.accessFlags))
}

/**
 * The source-language getter is the post-model String getter whose result reaches
 * `Locale.forLanguageTag`, on a receiver read from the presenter's model field. Coroutine resume arms
 * may overwrite the presenter register, so only the local field-read → getter → Locale flow is traced.
 */
internal fun resolveGoogleSourceLanguageGetter(
    method: Method,
    modelField: FieldReference,
    isModelOwner: (String) -> Boolean,
): MethodReference {
    val instructions = method.instructions.toList()
    val localeCalls = instructions.withIndex().filter { (_, instruction) ->
        val reference = instruction.getReference<MethodReference>() ?: return@filter false
        reference.definingClass == "Ljava/util/Locale;" && reference.name == "forLanguageTag" &&
            reference.parameterTypes.map(CharSequence::toString) == listOf(STRING_DESCRIPTOR) &&
            reference.returnType == "Ljava/util/Locale;"
    }
    val candidates = localeCalls.flatMap { (localeIndex, localeInstruction) ->
        val sourceArgument = localeInstruction.registersUsed.singleOrNull() ?: return@flatMap emptyList()
        instructions.withIndex().mapNotNull { (getterIndex, getterInstruction) ->
            val getter = getterInstruction.getReference<MethodReference>() ?: return@mapNotNull null
            if (getterIndex >= localeIndex || getter.parameterTypes.isNotEmpty() || getter.returnType != STRING_DESCRIPTOR ||
                getterInstruction.opcode !in invokeOpcodes() || !isModelOwner(getter.definingClass)
            ) return@mapNotNull null
            val moveResult = instructions.getOrNull(getterIndex + 1)
            if (moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT ||
                !instructions.valueReachesRegister(
                    getterIndex + 1,
                    (moveResult as OneRegisterInstruction).registerA,
                    localeIndex,
                    sourceArgument,
                )
            ) return@mapNotNull null
            val receiver = getterInstruction.registersUsed.firstOrNull() ?: return@mapNotNull null
            val modelFieldRead = instructions.withIndex().any { (fieldIndex, fieldInstruction) ->
                val reference = fieldInstruction.getReference<FieldReference>() ?: return@any false
                val registers = fieldInstruction as? TwoRegisterInstruction ?: return@any false
                fieldInstruction.opcode == Opcode.IGET_OBJECT && reference.toString() == modelField.toString() &&
                    fieldIndex < getterIndex &&
                    instructions.valueReachesRegister(fieldIndex, registers.registerA, getterIndex, receiver)
            }
            getter.takeIf { modelFieldRead }
        }
    }.distinctBy { it.toString() }
    return requireExactlyOne("NewX post-model source-language getter", candidates)
}

private fun resolveModelEligibilityGetter(method: MutableMethod, modelMethodOwners: Set<String>): MethodReference {
    val candidates = method.instructions.withIndex().mapNotNull { (index, instruction) ->
        val reference = instruction.getReference<MethodReference>() ?: return@mapNotNull null
        if (reference.parameterTypes.isNotEmpty() || reference.returnType != "Z" ||
            instruction.opcode !in invokeOpcodes() || reference.definingClass !in modelMethodOwners
        ) return@mapNotNull null
        reference.takeIf { findBooleanResult(method, index) != null }
    }.distinctBy { it.toString() }
    return requireExactlyOne("NewX post-model translation eligibility getter", candidates)
}

private fun invokeOpcodes(): Set<Opcode> =
    setOf(
        Opcode.INVOKE_INTERFACE,
        Opcode.INVOKE_INTERFACE_RANGE,
        Opcode.INVOKE_VIRTUAL,
        Opcode.INVOKE_VIRTUAL_RANGE,
    )

/** A boolean result that feeds exactly one conditional branch. */
private fun findBooleanResult(method: MutableMethod, invokeIndex: Int): BooleanResult? {
    val instructions = method.instructions
    val resultInstruction = instructions.getOrNull(invokeIndex + 1)
    if (resultInstruction?.opcode != Opcode.MOVE_RESULT) return null
    val resultRegister = (resultInstruction as OneRegisterInstruction).registerA
    val consumers = instructions.withIndex().filter { (index, instruction) ->
        index > invokeIndex + 1 && instruction.opcode in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ) &&
            instructions.valueReachesRegister(
                invokeIndex + 1,
                resultRegister,
                index,
                (instruction as OneRegisterInstruction).registerA,
            )
    }
    return if (consumers.size == 1) BooleanResult(invokeIndex + 1, resultRegister) else null
}

private fun resolveTranslationStateInterface(): String {
    val grokStateMatch =
        GrokPostStateFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
            requireExactlyOne("NewX Grok post translation state model", matches)
        }
    val stateInterface = grokStateMatch.fieldForToStringLabel(", translationState=").type
    val stateClass = mutableClassDefByOrNull(stateInterface)
        ?: throw PatchException("NewX Grok translation-state interface type is unavailable: $stateInterface")
    if (!AccessFlags.INTERFACE.isSet(stateClass.accessFlags)) {
        throw PatchException("NewX Grok translation-state contract is not an interface: $stateInterface")
    }
    return stateInterface
}

private fun resolveStateClass(stateLabel: String, stateInterface: String): ClassDef {
    val matches =
        Fingerprint(
            name = "toString",
            returnType = STRING_DESCRIPTOR,
            parameters = emptyList(),
            filters = listOf(string(stateLabel)),
        ).scopedMatchAllOrNull().orEmpty().filter { match ->
            isAssignableTo(match.originalClassDef.type, stateInterface)
        }
    return requireExactlyOne("NewX Grok $stateLabel state model", matches).originalClassDef
}

private fun resolveStateSingleton(stateLabel: String, stateInterface: String): FieldReference {
    val stateClass = resolveStateClass(stateLabel, stateInterface)
    requirePublicClass(stateClass.type)
    val singleton =
        requireExactlyOne(
            "NewX Grok $stateLabel singleton field",
            stateClass.fields.filter { field ->
                AccessFlags.STATIC.isSet(field.accessFlags) && field.type == stateClass.type
            },
        )
    exposeField(singleton)
    return singleton
}

private fun patchInlineRequest(path: ResolvedTranslationPath) {
    val method = path.fetchMethod
    val parameterRegisters =
        (method.p0Register until method.p0Register + method.numberOfParameterRegisters).toSet()
    method.insertHook(
        index = 0,
        excludedRegisters = parameterRegisters,
        relocateBranchTargets = false,
    ) {
        val handled = scratchRegister(RegisterLimit.FOUR_BIT)
        val presenter = scratchRegister(RegisterLimit.FOUR_BIT)
        val callback = scratchRegister(RegisterLimit.FOUR_BIT)
        move(presenter, path.presenterParameterRegister, OBJECT_DESCRIPTOR)
        move(callback, path.callbackParameterRegister, OBJECT_DESCRIPTOR)
        invokeStatic(methodReference("$POST_TRANSLATOR_DESCRIPTOR->$TRANSLATE_METHOD"), presenter, callback)
        moveResult(handled, "Z")
        ifEqz(handled, Target.Original)
        sget(handled, path.unitSingleton)
        returnObject(handled)
    }
}

private fun patchTranslationBridges(path: ResolvedTranslationPath) {
    val extensionClass = mutableClassDefBy(POST_TRANSLATOR_DESCRIPTOR)

    fun modelStringBridge(name: String, getter: ResolvedGetter) {
        val bridge = extensionClass.requireBridge(name, OBJECT_DESCRIPTOR, STRING_DESCRIPTOR)
        bridge.patchBridge {
            val value = bridge.p0Register
            checkCast(value, path.presenterDescriptor)
            iget(value, value, path.presenterModelField)
            invokeGetter(getter, value)
            moveResult(value, STRING_DESCRIPTOR)
            returnObject(value)
        }
    }
    modelStringBridge("readText", path.modelTextGetter)
    extensionClass.patchFieldBridge("readPostModel", path.presenterDescriptor, path.presenterModelField, OBJECT_DESCRIPTOR)
    modelStringBridge("readSourceLanguage", path.modelSourceGetter)

    fun directModelStringBridge(name: String, getter: ResolvedGetter) {
        val bridge = extensionClass.requireBridge(name, OBJECT_DESCRIPTOR, STRING_DESCRIPTOR)
        bridge.patchBridge {
            val value = bridge.p0Register
            checkCast(value, getter.reference.definingClass)
            invokeGetter(getter, value)
            moveResult(value, STRING_DESCRIPTOR)
            returnObject(value)
        }
    }
    directModelStringBridge("readModelText", path.modelTextGetter)
    directModelStringBridge("readModelSourceLanguage", path.modelSourceGetter)

    val readModelId = extensionClass.requireBridge("readModelId", OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR)
    readModelId.patchBridge {
        val value = readModelId.p0Register
        checkCast(value, path.modelIdGetter.reference.definingClass)
        invokeGetter(path.modelIdGetter, value)
        moveResult(value, path.modelIdGetter.reference.returnType)
        returnObject(value)
    }

    fun pollChoicesBridge(name: String, nullLabel: String, fromPresenter: Boolean) {
        val bridge = extensionClass.requireBridge(name, OBJECT_DESCRIPTOR, LIST_DESCRIPTOR)
        bridge.patchBridge {
            val card = bridge.p0Register
            if (fromPresenter) {
                checkCast(card, path.presenterDescriptor)
                iget(card, card, path.presenterModelField)
            } else {
                checkCast(card, path.modelCardGetter.reference.definingClass)
            }
            invokeGetter(path.modelCardGetter, card)
            moveResult(card, path.modelCardGetter.reference.returnType)
            ifEqz(card, Target.Local(nullLabel))
            invokeGetter(path.cardBindingsGetter, card)
            moveResult(card, MAP_DESCRIPTOR)
            invokeStatic(methodReference("$POST_TRANSLATOR_DESCRIPTOR->$POLL_CHOICES_METHOD"), card)
            moveResult(card, LIST_DESCRIPTOR)
            returnObject(card)
            label(nullLabel)
            constInt(card, 0)
            invokeStatic(methodReference("$POST_TRANSLATOR_DESCRIPTOR->$POLL_CHOICES_METHOD"), card)
            moveResult(card, LIST_DESCRIPTOR)
            returnObject(card)
        }
    }
    pollChoicesBridge("readModelPollChoices", NO_MODEL_POLL_LABEL, fromPresenter = false)
    pollChoicesBridge("readPollChoices", NO_POLL_LABEL, fromPresenter = true)

    extensionClass.patchFieldBridge("readBindingString", path.stringValueClass, path.stringValueField, STRING_DESCRIPTOR)

    extensionClass.injectStateBridge(
        extensionClass.requireBridge("publishLoading", OBJECT_DESCRIPTOR, "V"),
        path.loadingSingleton,
    )
    extensionClass.injectStateBridge(
        extensionClass.requireBridge("publishError", OBJECT_DESCRIPTOR, "V"),
        path.errorSingleton,
    )

    val completedBridge =
        extensionClass.requireBridge(
            "publishCompleted",
            "$OBJECT_DESCRIPTOR$STRING_DESCRIPTOR$OBJECT_DESCRIPTOR$LIST_DESCRIPTOR$STRING_DESCRIPTOR",
            "V",
        )
    patchCompletedBridge(extensionClass, completedBridge, path)
}

/**
 * Patches `PostTranslator.publishCompleted(callback, translatedText, entityList, translatedPolls,
 * localizedSource)` to deliver a translated post with re-spanned clickable entities.
 */
private fun patchCompletedBridge(
    extensionClass: MutableClass,
    bridge: MutableMethod,
    path: ResolvedTranslationPath,
) {
    val entityListDescriptor = path.postEntityListConstructor.definingClass
    val translatedPostDescriptor = path.translatedPostConstructor.definingClass
    val completedDescriptor = path.completedConstructor.definingClass
    val expanded = bridge.withLocals(extensionClass, 4)
    expanded.patchBridge {
        val callbackParam = expanded.p0Register
        val textParam = callbackParam + 1
        val entityListParam = callbackParam + 2
        val pollsParam = callbackParam + 3
        val sourceParam = callbackParam + 4

        newInstance(0, translatedPostDescriptor)
        move(1, textParam, STRING_DESCRIPTOR)
        move(2, entityListParam, OBJECT_DESCRIPTOR)
        checkCast(2, entityListDescriptor)
        move(3, pollsParam, LIST_DESCRIPTOR)
        invokeDirect(path.translatedPostConstructor, 0, 1, 2, 3)

        newInstance(1, completedDescriptor)
        move(2, sourceParam, STRING_DESCRIPTOR)
        invokeDirect(path.completedConstructor, 1, 0, 2)

        move(0, callbackParam, OBJECT_DESCRIPTOR)
        checkCast(0, FUNCTION1_DESCRIPTOR)
        invokeInterface(
            methodReference("$FUNCTION1_DESCRIPTOR->invoke($OBJECT_DESCRIPTOR)$OBJECT_DESCRIPTOR"),
            0,
            1,
        )
        returnVoid()
    }
}

/**
 * Resolves X's text entity models (`PostEntityList`, `MentionEntity`, `HashtagEntity`,
 * `CashtagEntity`, `UrlEntity`) semantically via their `toString()` tokens and constructor field
 * writes, then patches `PostEntitySpanner`'s typed reader and constructor bridges.
 */
private fun patchEntitySpannerBridges() {
    val entityListMatch = PostEntityListFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX PostEntityList model for entity spanner", matches)
    }
    val mentionMatch = MentionEntityFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX MentionEntity model", matches)
    }
    val hashtagMatch = HashtagEntityFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX HashtagEntity model", matches)
    }
    val cashtagMatch = CashtagEntityFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX CashtagEntity model", matches)
    }
    val urlMatch = NewXUrlEntityFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX UrlEntity model for entity spanner", matches)
    }

    val entityListClass = mutableClassDefBy(entityListMatch.originalClassDef.type)
    val mentionClass = mutableClassDefBy(mentionMatch.originalClassDef.type)
    val hashtagClass = mutableClassDefBy(hashtagMatch.originalClassDef.type)
    val cashtagClass = mutableClassDefBy(cashtagMatch.originalClassDef.type)
    val urlClass = mutableClassDefBy(urlMatch.originalClassDef.type)
    listOf(entityListClass, mentionClass, hashtagClass, cashtagClass, urlClass)
        .forEach { requirePublicClass(it.type) }

    // 1. PostEntityList fields & 6-List primary constructor.
    val entityListTokens = entityListMatch.originalMethod.flattenToStringTokens()
    val mentionsListField = entityListTokens.requireFieldAfterLabel(
        "PostEntityList(mentions=",
        LIST_DESCRIPTOR,
        "NewX PostEntityList mentions field",
    )
    val urlsListField = entityListTokens.requireFieldAfterLabel(
        ", urls=",
        LIST_DESCRIPTOR,
        "NewX PostEntityList urls field",
    )
    val hashtagsListField = entityListTokens.requireFieldAfterLabel(
        ", hashtags=",
        LIST_DESCRIPTOR,
        "NewX PostEntityList hashtags field",
    )
    val cashtagsListField = entityListTokens.requireFieldAfterLabel(
        ", cashtags=",
        LIST_DESCRIPTOR,
        "NewX PostEntityList cashtags field",
    )
    val entityListCtor = requireExactlyOne(
        "NewX PostEntityList 6-list primary constructor",
        entityListClass.methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.size == 6 &&
                method.parameterTypes.all { it.toString() == LIST_DESCRIPTOR }
        },
    )
    val entityListCtorFields = resolveConstructorParameterFields(entityListCtor, entityListClass.type)
    listOf(mentionsListField, urlsListField, hashtagsListField, cashtagsListField).forEach { exposeField(it) }
    exposeMethod(entityListCtor.toReference())

    // 2. MentionEntity fields & primary constructor.
    val mentionTokens = mentionMatch.originalMethod.flattenToStringTokens()
    val mentionUserIdField = mentionTokens.requireAnyFieldAfterLabel(
        "MentionEntity(userId=",
        "NewX MentionEntity userId field",
    )
    val mentionStartField = mentionTokens.requireFieldAfterLabel(
        ", startIdx=",
        "I",
        "NewX MentionEntity startIdx field",
    )
    val mentionEndField = mentionTokens.requireFieldAfterLabel(
        ", endIdx=",
        "I",
        "NewX MentionEntity endIdx field",
    )
    val mentionScreenNameField = mentionTokens.requireFieldAfterLabel(
        ", screenName=",
        STRING_DESCRIPTOR,
        "NewX MentionEntity screenName field",
    )
    val mentionCtor = requireExactlyOne(
        "NewX MentionEntity primary constructor",
        mentionClass.methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.size == 4 &&
                method.parameterTypes.map(CharSequence::toString).contains(mentionUserIdField.type) &&
                method.parameterTypes.map(CharSequence::toString).contains(STRING_DESCRIPTOR)
        },
    )
    val mentionCtorFields = resolveConstructorParameterFields(mentionCtor, mentionClass.type)
    requirePublicClass(mentionUserIdField.type)
    listOf(mentionUserIdField, mentionStartField, mentionEndField, mentionScreenNameField).forEach { exposeField(it) }
    exposeMethod(mentionCtor.toReference())

    // 3. HashtagEntity fields & primary constructor.
    val hashtagTokens = hashtagMatch.originalMethod.flattenToStringTokens()
    val hashtagTextField = hashtagTokens.requireFieldAfterLabel(
        "HashtagEntity(text=",
        STRING_DESCRIPTOR,
        "NewX HashtagEntity text field",
    )
    val hashtagStartField = hashtagTokens.requireFieldAfterLabel(
        ", startIdx=",
        "I",
        "NewX HashtagEntity startIdx field",
    )
    val hashtagEndField = hashtagTokens.requireFieldAfterLabel(
        ", endIdx=",
        "I",
        "NewX HashtagEntity endIdx field",
    )
    val hashtagCtor = requireExactlyOne(
        "NewX HashtagEntity primary constructor",
        hashtagClass.methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.size == 3 &&
                method.parameterTypes.map(CharSequence::toString).contains(STRING_DESCRIPTOR)
        },
    )
    val hashtagCtorFields = resolveConstructorParameterFields(hashtagCtor, hashtagClass.type)
    listOf(hashtagTextField, hashtagStartField, hashtagEndField).forEach { exposeField(it) }
    exposeMethod(hashtagCtor.toReference())

    // 4. CashtagEntity fields & 4-arg primary constructor.
    val cashtagTokens = cashtagMatch.originalMethod.flattenToStringTokens()
    val cashtagTextField = cashtagTokens.requireFieldAfterLabel(
        "CashtagEntity(text=",
        STRING_DESCRIPTOR,
        "NewX CashtagEntity text field",
    )
    val cashtagStartField = cashtagTokens.requireFieldAfterLabel(
        ", startIdx=",
        "I",
        "NewX CashtagEntity startIdx field",
    )
    val cashtagEndField = cashtagTokens.requireFieldAfterLabel(
        ", endIdx=",
        "I",
        "NewX CashtagEntity endIdx field",
    )
    val cashtagSmartDataField = cashtagTokens.requireAnyFieldAfterLabel(
        ", smartTagData=",
        "NewX CashtagEntity smartTagData field",
    )
    val cashtagCtor = requireExactlyOne(
        "NewX CashtagEntity primary constructor",
        cashtagClass.methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.size == 4 &&
                method.parameterTypes.map(CharSequence::toString).contains(cashtagSmartDataField.type) &&
                method.parameterTypes.map(CharSequence::toString).contains(STRING_DESCRIPTOR)
        },
    )
    val cashtagCtorFields = resolveConstructorParameterFields(cashtagCtor, cashtagClass.type)
    requirePublicClass(cashtagSmartDataField.type)
    listOf(cashtagTextField, cashtagStartField, cashtagEndField, cashtagSmartDataField).forEach { exposeField(it) }
    exposeMethod(cashtagCtor.toReference())

    // 5. UrlEntity fields & 5-arg primary constructor.
    val urlTokens = urlMatch.originalMethod.flattenToStringTokens()
    val urlDisplayField = urlTokens.requireFieldAfterLabel(
        "UrlEntity(displayUrl=",
        STRING_DESCRIPTOR,
        "NewX UrlEntity displayUrl field",
    )
    val urlExpandedField = urlTokens.requireFieldAfterLabel(
        ", expandedUrl=",
        STRING_DESCRIPTOR,
        "NewX UrlEntity expandedUrl field",
    )
    val urlShortField = urlTokens.requireFieldAfterLabel(
        ", url=",
        STRING_DESCRIPTOR,
        "NewX UrlEntity url field",
    )
    val urlStartField = urlTokens.requireFieldAfterLabel(
        ", startIdx=",
        "I",
        "NewX UrlEntity startIdx field",
    )
    val urlEndField = urlTokens.requireFieldAfterLabel(
        ", endIdx=",
        "I",
        "NewX UrlEntity endIdx field",
    )
    val urlCtor = requireExactlyOne(
        "NewX UrlEntity primary constructor",
        urlClass.methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.size == 5 &&
                method.parameterTypes.count { it.toString() == STRING_DESCRIPTOR } == 3 &&
                method.parameterTypes.count { it.toString() == "I" } == 2
        },
    )
    val urlCtorFields = resolveConstructorParameterFields(urlCtor, urlClass.type)
    listOf(urlDisplayField, urlExpandedField, urlShortField, urlStartField, urlEndField).forEach { exposeField(it) }
    exposeMethod(urlCtor.toReference())

    val spannerClass = mutableClassDefBy(POST_ENTITY_SPANNER_DESCRIPTOR)

    spannerClass.patchFieldBridge("readMentionEntities", entityListClass.type, mentionsListField, LIST_DESCRIPTOR)
    spannerClass.patchFieldBridge("readUrlEntities", entityListClass.type, urlsListField, LIST_DESCRIPTOR)
    spannerClass.patchFieldBridge("readCashtagEntities", entityListClass.type, cashtagsListField, LIST_DESCRIPTOR)
    spannerClass.patchFieldBridge("readMentionScreenName", mentionClass.type, mentionScreenNameField, STRING_DESCRIPTOR)
    spannerClass.patchFieldBridge("readMentionUserId", mentionClass.type, mentionUserIdField, OBJECT_DESCRIPTOR)
    spannerClass.patchFieldBridge("readUrlDisplayUrl", urlClass.type, urlDisplayField, STRING_DESCRIPTOR)
    spannerClass.patchFieldBridge("readUrlExpandedUrl", urlClass.type, urlExpandedField, STRING_DESCRIPTOR)
    spannerClass.patchFieldBridge("readUrlShortUrl", urlClass.type, urlShortField, STRING_DESCRIPTOR)
    spannerClass.patchFieldBridge("readCashtagText", cashtagClass.type, cashtagTextField, STRING_DESCRIPTOR)
    spannerClass.patchFieldBridge("readCashtagSmartTagData", cashtagClass.type, cashtagSmartDataField, OBJECT_DESCRIPTOR)

    // createMentionEntity(userId, startIdx, endIdx, screenName) -> Object
    val createMention = spannerClass.requireBridge(
        "createMentionEntity",
        "${OBJECT_DESCRIPTOR}II$STRING_DESCRIPTOR",
        OBJECT_DESCRIPTOR,
    ).withLocals(spannerClass, 5)
    createMention.patchBridge {
        val userIdParam = createMention.p0Register
        val startParam = userIdParam + 1
        val endParam = userIdParam + 2
        val screenNameParam = userIdParam + 3
        newInstance(0, mentionClass.type)
        mentionCtorFields.forEachIndexed { idx, field ->
            val reg = idx + 1
            when (field.toString()) {
                mentionUserIdField.toString() -> {
                    move(reg, userIdParam, OBJECT_DESCRIPTOR)
                    checkCast(reg, field.type)
                }
                mentionStartField.toString() -> move(reg, startParam, "I")
                mentionEndField.toString() -> move(reg, endParam, "I")
                mentionScreenNameField.toString() -> move(reg, screenNameParam, STRING_DESCRIPTOR)
                else -> throw PatchException("Unexpected MentionEntity constructor field: $field")
            }
        }
        invokeDirect(mentionCtor.toReference(), 0, 1, 2, 3, 4)
        returnObject(0)
    }

    // createHashtagEntity(text, startIdx, endIdx) -> Object
    val createHashtag = spannerClass.requireBridge(
        "createHashtagEntity",
        "${STRING_DESCRIPTOR}II",
        OBJECT_DESCRIPTOR,
    ).withLocals(spannerClass, 4)
    createHashtag.patchBridge {
        val textParam = createHashtag.p0Register
        val startParam = textParam + 1
        val endParam = textParam + 2
        newInstance(0, hashtagClass.type)
        hashtagCtorFields.forEachIndexed { idx, field ->
            val reg = idx + 1
            when (field.toString()) {
                hashtagTextField.toString() -> move(reg, textParam, STRING_DESCRIPTOR)
                hashtagStartField.toString() -> move(reg, startParam, "I")
                hashtagEndField.toString() -> move(reg, endParam, "I")
                else -> throw PatchException("Unexpected HashtagEntity constructor field: $field")
            }
        }
        invokeDirect(hashtagCtor.toReference(), 0, 1, 2, 3)
        returnObject(0)
    }

    // createCashtagEntity(text, startIdx, endIdx, smartTagData) -> Object
    val createCashtag = spannerClass.requireBridge(
        "createCashtagEntity",
        "${STRING_DESCRIPTOR}II$OBJECT_DESCRIPTOR",
        OBJECT_DESCRIPTOR,
    ).withLocals(spannerClass, 5)
    createCashtag.patchBridge {
        val textParam = createCashtag.p0Register
        val startParam = textParam + 1
        val endParam = textParam + 2
        val smartDataParam = textParam + 3
        newInstance(0, cashtagClass.type)
        cashtagCtorFields.forEachIndexed { idx, field ->
            val reg = idx + 1
            when (field.toString()) {
                cashtagTextField.toString() -> move(reg, textParam, STRING_DESCRIPTOR)
                cashtagStartField.toString() -> move(reg, startParam, "I")
                cashtagEndField.toString() -> move(reg, endParam, "I")
                cashtagSmartDataField.toString() -> {
                    move(reg, smartDataParam, OBJECT_DESCRIPTOR)
                    checkCast(reg, field.type)
                }
                else -> throw PatchException("Unexpected CashtagEntity constructor field: $field")
            }
        }
        invokeDirect(cashtagCtor.toReference(), 0, 1, 2, 3, 4)
        returnObject(0)
    }

    // createUrlEntity(displayUrl, expandedUrl, url, startIdx, endIdx) -> Object
    val createUrl = spannerClass.requireBridge(
        "createUrlEntity",
        "$STRING_DESCRIPTOR$STRING_DESCRIPTOR${STRING_DESCRIPTOR}II",
        OBJECT_DESCRIPTOR,
    ).withLocals(spannerClass, 6)
    createUrl.patchBridge {
        val displayParam = createUrl.p0Register
        val expandedParam = displayParam + 1
        val shortParam = displayParam + 2
        val startParam = displayParam + 3
        val endParam = displayParam + 4
        newInstance(0, urlClass.type)
        urlCtorFields.forEachIndexed { idx, field ->
            val reg = idx + 1
            when (field.toString()) {
                urlDisplayField.toString() -> move(reg, displayParam, STRING_DESCRIPTOR)
                urlExpandedField.toString() -> move(reg, expandedParam, STRING_DESCRIPTOR)
                urlShortField.toString() -> move(reg, shortParam, STRING_DESCRIPTOR)
                urlStartField.toString() -> move(reg, startParam, "I")
                urlEndField.toString() -> move(reg, endParam, "I")
                else -> throw PatchException("Unexpected UrlEntity constructor field: $field")
            }
        }
        invokeDirect(urlCtor.toReference(), 0, 1, 2, 3, 4, 5)
        returnObject(0)
    }

    // createPostEntityList(mentions, urls, hashtags, cashtags) -> Object
    val createEntityList = spannerClass.requireBridge(
        "createPostEntityList",
        "$LIST_DESCRIPTOR$LIST_DESCRIPTOR$LIST_DESCRIPTOR$LIST_DESCRIPTOR",
        OBJECT_DESCRIPTOR,
    ).withLocals(spannerClass, 8)
    createEntityList.patchBridge {
        val mentionsParam = createEntityList.p0Register
        val urlsParam = mentionsParam + 1
        val hashtagsParam = mentionsParam + 2
        val cashtagsParam = mentionsParam + 3
        val emptyListGetter = methodReference("Ljava/util/Collections;->emptyList()Ljava/util/List;")

        invokeStatic(emptyListGetter)
        moveResult(7, LIST_DESCRIPTOR)
        newInstance(0, entityListClass.type)
        entityListCtorFields.forEachIndexed { idx, field ->
            val reg = idx + 1
            when (field.toString()) {
                mentionsListField.toString() -> move(reg, mentionsParam, LIST_DESCRIPTOR)
                urlsListField.toString() -> move(reg, urlsParam, LIST_DESCRIPTOR)
                hashtagsListField.toString() -> move(reg, hashtagsParam, LIST_DESCRIPTOR)
                cashtagsListField.toString() -> move(reg, cashtagsParam, LIST_DESCRIPTOR)
                else -> move(reg, 7, LIST_DESCRIPTOR)
            }
        }
        invokeDirect(entityListCtor.toReference(), 0, 1, 2, 3, 4, 5, 6)
        returnObject(0)
    }
}

private fun Block.invokeGetter(getter: ResolvedGetter, receiver: Int) {
    if (getter.isInterface) {
        invokeInterface(getter.reference, receiver)
    } else {
        invokeVirtual(getter.reference, receiver)
    }
}

/** Returns the bridge with at least [locals] low local registers, replacing it with a widened clone if needed. */
private fun MutableMethod.withLocals(owner: MutableClass, locals: Int): MutableMethod {
    val implementation = implementation
        ?: throw PatchException("NewX translation bridge has no implementation: $this")
    val currentLocals = implementation.registerCount - numberOfParameterRegisters
    if (maxOf(currentLocals, locals) + numberOfParameterRegisters > 16) {
        throw PatchException("NewX translation bridge has no low-register headroom: $this")
    }
    if (currentLocals >= locals) return this
    return cloneMutable(additionalRegisters = locals - currentLocals).also { clone ->
        owner.methods.remove(this)
        owner.methods.add(clone)
    }
}

private fun MutableClass.injectStateBridge(bridge: MutableMethod, singleton: FieldReference) {
    if (!AccessFlags.STATIC.isSet(bridge.accessFlags)) {
        throw PatchException("NewX translation state bridge must be static: $bridge")
    }
    val expanded = bridge.withLocals(this, 2)
    expanded.patchBridge {
        val callbackLocal = 0
        val stateLocal = 1
        move(callbackLocal, expanded.p0Register, OBJECT_DESCRIPTOR)
        sget(stateLocal, singleton)
        checkCast(callbackLocal, FUNCTION1_DESCRIPTOR)
        invokeInterface(
            methodReference("$FUNCTION1_DESCRIPTOR->invoke(Ljava/lang/Object;)Ljava/lang/Object;"),
            callbackLocal,
            stateLocal,
        )
        returnVoid()
    }
}


/**
 * Wires the shared post translation UI's auto-translate state to our translator. X's own
 * `grok_translations_post_auto_translation_is_enabled` flag only populates the UI state; it does
 * not start a request on the focused post/reply surfaces. When the setting is enabled, the post
 * language differs from the target language and the translation state is idle, posting the same
 * RequestTranslation event that the translate button sends starts our provider-backed request.
 */
private fun patchAutoTranslation(path: ResolvedTranslationPath) {
    val extensionClass = mutableClassDefBy(POST_TRANSLATOR_DESCRIPTOR)
    val stateInterface = resolveTranslationStateInterface()
    val stateClass = mutableClassDefBy(path.presenterComposeMethod.returnType)
    val stateField =
        requireExactlyOne(
            "NewX translation state field",
            stateClass.fields.filter { field ->
                !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == stateInterface
            },
        )
    val handlerField =
        requireExactlyOne(
            "NewX translation event sink field",
            stateClass.fields.filter { field ->
                !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == FUNCTION1_DESCRIPTOR
            },
        )
    val eventMatch =
        Fingerprint(
            definingClass = GROK_PACKAGE,
            name = "toString",
            returnType = STRING_DESCRIPTOR,
            parameters = emptyList(),
            filters = listOf(string("RequestTranslation")),
        ).scopedMatchAllOrNull().orEmpty().let { matches ->
            requireExactlyOne("NewX RequestTranslation event class", matches)
        }
    val eventClass = eventMatch.originalClassDef
    val eventSingleton = requireExactlyOne(
        "NewX RequestTranslation event singleton",
        eventClass.fields.filter { field ->
            AccessFlags.STATIC.isSet(field.accessFlags) && field.type == eventClass.type
        },
    )
    val idleClass = resolveStateClass("Idle", stateInterface)

    requirePublicClass(stateClass.type)
    exposeField(stateField)
    exposeField(handlerField)
    requirePublicClass(eventClass.type)
    exposeField(eventSingleton)
    requirePublicClass(idleClass.type)

    extensionClass.patchFieldBridge("readAutoTranslateState", stateClass.type, stateField, OBJECT_DESCRIPTOR)
    extensionClass.patchFieldBridge("readAutoEventHandler", stateClass.type, handlerField, OBJECT_DESCRIPTOR)
    val requestEvent = extensionClass.requireBridge("autoTranslationRequestEvent", OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR)
    requestEvent.patchBridge {
        val value = requestEvent.p0Register
        sget(value, eventSingleton)
        returnObject(value)
    }
    val isIdle = extensionClass.requireBridge("isIdleAutoState", OBJECT_DESCRIPTOR, "Z")
    isIdle.patchBridge {
        val value = isIdle.p0Register
        instanceOf(value, value, idleClass.type)
        returnValue(value)
    }
    val invokeHandler = extensionClass.requireBridge(
        "invokeEventHandler",
        "$OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR",
        "V",
    ).withLocals(extensionClass, 2)
    invokeHandler.patchBridge {
        move(0, invokeHandler.p0Register, OBJECT_DESCRIPTOR)
        move(1, invokeHandler.p0Register + 1, OBJECT_DESCRIPTOR)
        checkCast(0, FUNCTION1_DESCRIPTOR)
        invokeInterface(
            methodReference("$FUNCTION1_DESCRIPTOR->invoke($OBJECT_DESCRIPTOR)$OBJECT_DESCRIPTOR"),
            0,
            1,
        )
        returnVoid()
    }

    val composeMethod = path.presenterComposeMethod
    val instructions = composeMethod.instructions.toList()
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    if (returnIndex < 0) throw PatchException("NewX translation presenter has no object return: $composeMethod")
    val stateRegister = (instructions[returnIndex] as OneRegisterInstruction).registerA
    composeMethod.insertHook(index = returnIndex, relocateBranchTargets = true) {
        val presenter = scratchRegister(RegisterLimit.FOUR_BIT)
        val state = scratchRegister(RegisterLimit.FOUR_BIT)
        move(presenter, composeMethod.p0Register, OBJECT_DESCRIPTOR)
        move(state, stateRegister, OBJECT_DESCRIPTOR)
        invokeStatic(
            methodReference(
                "$POST_TRANSLATOR_DESCRIPTOR->maybeAutoTranslate($OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR)V",
            ),
            presenter,
            state,
        )
    }
}


private fun patchComposeStateBridges(path: ResolvedTranslationPath) {
    val presenterClass = mutableClassDefBy(path.presenterDescriptor)
    val stateHolderCandidates = buildList {
        for (field in presenterClass.fields) {
            if (AccessFlags.STATIC.isSet(field.accessFlags) || !field.type.startsWith(GROK_PACKAGE)) {
                continue
            }
            val holderClass = classDefByOrNull(field.type) ?: continue
            val inits = holderClass.methods.filter { m ->
                m.name == "<init>" && m.parameterTypes.isEmpty() && m.implementation != null
            }
            for (init in inits) {
                val instructions = init.implementation!!.instructions.toList()
                for ((idx, ins) in instructions.withIndex()) {
                    if (ins.opcode !in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)) continue
                    val ref = ins.getReference<MethodReference>() ?: continue
                    if (ref.name != "<init>" || !ref.definingClass.startsWith("Landroidx/compose/runtime/")) {
                        continue
                    }
                    val params = ref.parameterTypes.map(CharSequence::toString)
                    if (params.size != 2 || params[0] != OBJECT_DESCRIPTOR ||
                        !params[1].startsWith("Landroidx/compose/runtime/")
                    ) {
                        continue
                    }
                    val stateClassDef = classDefByOrNull(ref.definingClass) ?: continue
                    val hasGetSet = stateClassDef.methods.any {
                        it.name == "getValue" && it.parameterTypes.isEmpty() && it.returnType == OBJECT_DESCRIPTOR
                    } && stateClassDef.methods.any {
                        it.name == "setValue" &&
                            it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT_DESCRIPTOR) &&
                            it.returnType == "V"
                    }
                    if (!hasGetSet) continue
                    val policyArgReg = ins.registersUsed.getOrNull(2) ?: continue
                    val policyFields = buildList {
                        for ((sgetIdx, sgetIns) in instructions.withIndex()) {
                            if (sgetIdx >= idx || sgetIns.opcode != Opcode.SGET_OBJECT) continue
                            val sgetReg = (sgetIns as OneRegisterInstruction).registerA
                            val fRef = sgetIns.getReference<FieldReference>() ?: continue
                            if (!fRef.definingClass.startsWith("Landroidx/compose/runtime/")) continue
                            if (instructions.valueReachesRegister(sgetIdx, sgetReg, idx, policyArgReg)) {
                                add(fRef)
                            }
                        }
                    }.distinctBy { it.toString() }
                    for (policyField in policyFields) {
                        add(Triple(ref, policyField, stateClassDef))
                    }
                }
            }
        }
    }.distinctBy { "${it.first}|${it.second}" }

    val (stateCtor, policyField, stateClassDef) = requireExactlyOne(
        "NewX Compose MutableState constructor and policy",
        stateHolderCandidates,
    )
    val stateClass = stateClassDef.type
    requirePublicClass(stateClass)
    exposeField(policyField)
    exposeMethod(stateCtor)
    val getValueMethod = requireExactlyOne(
        "NewX Compose MutableState getValue",
        stateClassDef.methods.filter {
            it.name == "getValue" && it.parameterTypes.isEmpty() && it.returnType == OBJECT_DESCRIPTOR
        },
    ).toReference().also { exposeMethod(it) }
    val setValueMethod = requireExactlyOne(
        "NewX Compose MutableState setValue",
        stateClassDef.methods.filter {
            it.name == "setValue" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT_DESCRIPTOR) &&
                it.returnType == "V"
        },
    ).toReference().also { exposeMethod(it) }

    val extensionClass = mutableClassDefBy(POST_TRANSLATOR_DESCRIPTOR)

    val createState = extensionClass.requireBridge(
        "createComposeState",
        OBJECT_DESCRIPTOR,
        OBJECT_DESCRIPTOR,
    ).withLocals(extensionClass, 3)
    createState.patchBridge {
        newInstance(0, stateClass)
        move(1, createState.p0Register, OBJECT_DESCRIPTOR)
        sget(2, policyField)
        invokeDirect(stateCtor, 0, 1, 2)
        returnObject(0)
    }

    val readState = extensionClass.requireBridge(
        "readComposeState",
        OBJECT_DESCRIPTOR,
        OBJECT_DESCRIPTOR,
    )
    readState.patchBridge {
        val reg = readState.p0Register
        checkCast(reg, stateClass)
        invokeVirtual(getValueMethod, reg)
        moveResult(reg, OBJECT_DESCRIPTOR)
        returnObject(reg)
    }

    val writeState = extensionClass.requireBridge(
        "writeComposeState",
        "$OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR",
        "V",
    ).withLocals(extensionClass, 2)
    writeState.patchBridge {
        move(0, writeState.p0Register, OBJECT_DESCRIPTOR)
        move(1, writeState.p0Register + 1, OBJECT_DESCRIPTOR)
        checkCast(0, stateClass)
        invokeVirtual(setValueMethod, 0, 1)
        returnVoid()
    }
}

/**
 * Hooks X's timeline & stacked comment-list translation presenter (`grok/c`), X 12.51's
 * off-composition timeline fast-path (`i6::s`), and the focused presenter (`grok/r`) constructor so
 * posts and replies are translated automatically by the user's selected provider without server
 * Grok payloads bypassing it or being misattributed.
 */
private fun patchTimelineAutoTranslation(path: ResolvedTranslationPath): Method {
    val availableClass = AvailableTranslationFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX Available server translation model", matches).originalClassDef
    }
    requirePublicClass(availableClass.type)
    val entityListDescriptor = path.postEntityListConstructor.definingClass
    val availableCtor = requireExactlyOne(
        "NewX Available translation constructor",
        availableClass.methods.filter { method ->
            method.name == "<init>" &&
                method.parameterTypes.map(CharSequence::toString) ==
                listOf(STRING_DESCRIPTOR, STRING_DESCRIPTOR, entityListDescriptor, LIST_DESCRIPTOR)
        },
    ).toReference().also { exposeMethod(it) }

    // Prevent grok/r from locking into server Grok's pre-translated Available when inline/auto is active.
    patchDetailServerAvailableOverride(path, availableClass.type)

    val stateReturnType = path.presenterComposeMethod.returnType
    val timelineComposeMatch =
        Fingerprint(
            definingClass = GROK_PACKAGE,
            returnType = stateReturnType,
            filters = listOf(
                string(POLL_TRANSLATION_FEATURE_FLAG),
                string(POST_AUTO_TRANSLATION_FEATURE_FLAG),
            ),
            custom = { method, classDef ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    classDef.type != path.presenterDescriptor &&
                    method.parameterTypes.any { it.toString() == COMPOSER_DESCRIPTOR }
            },
        ).scopedMatchAllOrNull().orEmpty().let { matches ->
            requireExactlyOne("NewX timeline/reply Grok translation presenter compose method", matches)
        }

    // Hook X 12.51's `home_timeline_post_state_off_composition_enabled` fast-path guard in `i6::s`
    // so `grok/c` is always constructed when auto-translate is enabled.
    patchTimelineFastPathGuard(timelineComposeMatch.originalMethod, availableClass.type)

    val timelinePresenterClass = mutableClassDefBy(timelineComposeMatch.originalClassDef.type)
    requirePublicClass(timelinePresenterClass.type)
    val timelineModelField = requireExactlyOne(
        "NewX timeline Grok presenter post model field",
        timelinePresenterClass.fields.filter { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == path.presenterModelField.type
        },
    ).also { exposeField(it) }

    val extensionClass = mutableClassDefBy(POST_TRANSLATOR_DESCRIPTOR)

    extensionClass.patchFieldBridge("readTimelinePostModel", timelinePresenterClass.type, timelineModelField, OBJECT_DESCRIPTOR)

    val createAvailable = extensionClass.requireBridge(
        "createAvailableTranslation",
        "$STRING_DESCRIPTOR$OBJECT_DESCRIPTOR$LIST_DESCRIPTOR",
        OBJECT_DESCRIPTOR,
    ).withLocals(extensionClass, 5)
    createAvailable.patchBridge {
        val translatedText = createAvailable.p0Register
        val entityList = translatedText + 1
        val translatedPolls = translatedText + 2

        newInstance(0, availableClass.type)
        move(1, translatedText, STRING_DESCRIPTOR)
        constInt(2, 0)
        move(3, entityList, OBJECT_DESCRIPTOR)
        checkCast(3, entityListDescriptor)
        move(4, translatedPolls, LIST_DESCRIPTOR)
        invokeDirect(availableCtor, 0, 1, 2, 3, 4)
        returnObject(0)
    }

    val timelineCompose = timelineComposeMatch.method

    // 1. Intercept the post's server translation right before `instance-of Available`.
    val instanceOfMatch = requireExactlyOne(
        "NewX timeline Available instance-of check in $timelineCompose",
        timelineCompose.instructions.withIndex().filter { (_, ins) ->
            ins.opcode == Opcode.INSTANCE_OF &&
                ins.getReference<TypeReference>()?.type == availableClass.type
        },
    )
    val rawTranslationRegister = (instanceOfMatch.value as TwoRegisterInstruction).registerB
    timelineCompose.insertHook(index = instanceOfMatch.index, relocateBranchTargets = true) {
        val presenter = scratchRegister(RegisterLimit.FOUR_BIT)
        val original = scratchRegister(RegisterLimit.FOUR_BIT)
        move(presenter, timelineCompose.p0Register, OBJECT_DESCRIPTOR)
        move(original, rawTranslationRegister, OBJECT_DESCRIPTOR)
        invokeStatic(
            methodReference(
                "$POST_TRANSLATOR_DESCRIPTOR->resolveTimelineTranslation(" +
                    "$OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR)$OBJECT_DESCRIPTOR",
            ),
            presenter,
            original,
        )
        moveResult(original, OBJECT_DESCRIPTOR)
        move(rawTranslationRegister, original, OBJECT_DESCRIPTOR)
    }

    // 2. Append the producing provider name ONLY when Piko synthesized this Available instance.
    val timelineInstructions = timelineCompose.instructions.toList()
    val completedCall = requireExactlyOne(
        "NewX timeline Completed constructor call in $timelineCompose",
        timelineInstructions.withIndex().filter { (_, ins) ->
            ins.opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) &&
                ins.getReference<MethodReference>()?.toString() == path.completedConstructor.toString()
        },
    )
    val availableMapperCall = requireExactlyOne(
        "NewX timeline Available-to-TranslatedPost mapper call in $timelineCompose",
        timelineInstructions.withIndex().filter { (index, ins) ->
            index < completedCall.index &&
                ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                ins.getReference<MethodReference>()?.let { ref ->
                    ref.parameterTypes.map(CharSequence::toString) == listOf(availableClass.type) &&
                        ref.returnType == path.translatedPostConstructor.definingClass
                } == true
        },
    )
    val availableRegister = requireExactlyOne(
        "NewX timeline Available register at mapper call in $timelineCompose",
        availableMapperCall.value.registersUsed,
    )
    val availableClobberedBeforeCompleted =
        (availableMapperCall.index + 1 until completedCall.index).any { index ->
            val ins = timelineInstructions[index]
            ins is OneRegisterInstruction && ins.opcode.setsRegister() && ins.registerA == availableRegister
        }
    if (availableClobberedBeforeCompleted) {
        throw PatchException("NewX timeline Available register v$availableRegister is overwritten before Completed.<init>")
    }
    val labelRegister = completedCall.value.registersUsed[2]
    timelineCompose.insertHook(index = completedCall.index, relocateBranchTargets = true) {
        val formatRef = methodReference(
            "$POST_TRANSLATOR_DESCRIPTOR->formatTimelineSourceLabel(" +
                "$STRING_DESCRIPTOR$OBJECT_DESCRIPTOR)$STRING_DESCRIPTOR",
        )
        if (labelRegister < 16 && availableRegister < 16) {
            invokeStatic(formatRef, labelRegister, availableRegister)
            moveResult(labelRegister, STRING_DESCRIPTOR)
        } else {
            val label = scratchRegister(RegisterLimit.FOUR_BIT)
            val available = scratchRegister(RegisterLimit.FOUR_BIT)
            move(label, labelRegister, STRING_DESCRIPTOR)
            move(available, availableRegister, OBJECT_DESCRIPTOR)
            invokeStatic(formatRef, label, available)
            moveResult(label, STRING_DESCRIPTOR)
            move(labelRegister, label, STRING_DESCRIPTOR)
        }
    }

    // 3. Enable poll translation and hide X's remote Grok settings gear when replaced.
    patchFlagResult(timelineCompose, POLL_TRANSLATION_FEATURE_FLAG, SHOULD_ENABLE_POLL_METHOD)
    patchFlagResult(timelineCompose, POST_AUTO_TRANSLATION_FEATURE_FLAG, USE_TIMELINE_ORIGINAL_SETTINGS_METHOD)
    return timelineComposeMatch.originalMethod
}

private fun patchDetailServerAvailableOverride(
    path: ResolvedTranslationPath,
    availableDescriptor: String,
) {
    val presenterClass = mutableClassDefBy(path.presenterDescriptor)
    val ctor = requireAtMostOne(
        "NewX focused Grok presenter constructor checking Available",
        presenterClass.methods.filter { method ->
            method.name == "<init>" &&
                method.instructions.any { ins ->
                    ins.opcode == Opcode.INSTANCE_OF &&
                        ins.getReference<TypeReference>()?.type == availableDescriptor
                }
        },
    ) ?: return

    val ctorInstructions = ctor.instructions.toList()
    val checkIndices = ctorInstructions.withIndex().filter { (_, ins) ->
        ins.opcode == Opcode.INSTANCE_OF &&
            ins.getReference<TypeReference>()?.type == availableDescriptor
    }.map { it.index }.asReversed()

    val completedCall = requireAtMostOne(
        "NewX focused Grok constructor Completed call in $ctor",
        ctorInstructions.withIndex().filter { (_, ins) ->
            ins.opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) &&
                ins.getReference<MethodReference>()?.toString() == path.completedConstructor.toString()
        },
    )
    val availableMapperCall = completedCall?.let { completed ->
        requireAtMostOne(
            "NewX focused Grok constructor Available-to-TranslatedPost mapper in $ctor",
            ctorInstructions.withIndex().filter { (index, ins) ->
                index < completed.index &&
                    ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ins.getReference<MethodReference>()?.let { ref ->
                        ref.parameterTypes.map(CharSequence::toString) == listOf(availableDescriptor) &&
                            ref.returnType == path.translatedPostConstructor.definingClass
                    } == true
            },
        )
    }

    if (availableMapperCall != null && completedCall != null) {
        val availableRegister = requireExactlyOne(
            "NewX focused Grok Available register at mapper call in $ctor",
            availableMapperCall.value.registersUsed,
        )
        val labelRegister = completedCall.value.registersUsed[2]
        if (availableRegister == labelRegister) {
            throw PatchException(
                "NewX focused Grok label register v$labelRegister aliases Available register in $ctor",
            )
        }
        val labelClobbered =
            (availableMapperCall.index until completedCall.index).any { idx ->
                val ins = ctorInstructions[idx]
                ins is OneRegisterInstruction && ins.opcode.setsRegister() && ins.registerA == labelRegister
            }
        if (labelClobbered) {
            throw PatchException(
                "NewX focused Grok label register v$labelRegister is overwritten before Completed.<init> in $ctor",
            )
        }
        if (checkIndices.any { it >= availableMapperCall.index }) {
            throw PatchException(
                "NewX focused Grok Available check appears at or after mapper call in $ctor",
            )
        }
        ctor.insertHook(index = availableMapperCall.index, relocateBranchTargets = true) {
            val formatRef = methodReference(
                "$POST_TRANSLATOR_DESCRIPTOR->formatTimelineSourceLabel(" +
                    "$STRING_DESCRIPTOR$OBJECT_DESCRIPTOR)$STRING_DESCRIPTOR",
            )
            if (labelRegister < 16 && availableRegister < 16) {
                invokeStatic(formatRef, labelRegister, availableRegister)
                moveResult(labelRegister, STRING_DESCRIPTOR)
            } else {
                val label = scratchRegister(RegisterLimit.FOUR_BIT)
                val available = scratchRegister(RegisterLimit.FOUR_BIT)
                move(label, labelRegister, STRING_DESCRIPTOR)
                move(available, availableRegister, OBJECT_DESCRIPTOR)
                invokeStatic(formatRef, label, available)
                moveResult(label, STRING_DESCRIPTOR)
                move(labelRegister, label, STRING_DESCRIPTOR)
            }
        }
    }

    for (index in checkIndices) {
        val rawReg = (ctorInstructions[index] as TwoRegisterInstruction).registerB
        if (rawReg == ctor.p0Register) {
            throw PatchException(
                "NewX focused Grok raw translation register v$rawReg aliases presenter parameter in $ctor",
            )
        }
        ctor.insertHook(index = index, relocateBranchTargets = true) {
            val resolveRef = methodReference("$POST_TRANSLATOR_DESCRIPTOR->$RESOLVE_DETAIL_INITIAL_METHOD")
            if (ctor.p0Register < 16 && rawReg < 16) {
                invokeStatic(resolveRef, ctor.p0Register, rawReg)
                moveResult(rawReg, OBJECT_DESCRIPTOR)
            } else {
                val presenter = scratchRegister(RegisterLimit.FOUR_BIT)
                val original = scratchRegister(RegisterLimit.FOUR_BIT)
                move(presenter, ctor.p0Register, OBJECT_DESCRIPTOR)
                move(original, rawReg, OBJECT_DESCRIPTOR)
                invokeStatic(resolveRef, presenter, original)
                moveResult(original, OBJECT_DESCRIPTOR)
                move(rawReg, original, OBJECT_DESCRIPTOR)
            }
        }
    }
}

private fun patchTimelineFastPathGuard(
    timelineComposeOriginal: Method,
    availableDescriptor: String,
) {
    val fastPathMatch =
        Fingerprint(
            definingClass = "Lcom/x/urt/items/post/",
            filters = listOf(
                string("grok_auto_translation"),
                methodCall(smali = timelineComposeOriginal.toString()),
            ),
        ).scopedMatchAllOrNull().orEmpty().filter { match ->
            match.originalMethod.instructions.any { ins ->
                ins.opcode == Opcode.INSTANCE_OF &&
                    ins.getReference<TypeReference>()?.type == availableDescriptor
            }
        }.let { matches ->
            requireAtMostOne("NewX timeline post translator fast-path guard", matches)
        } ?: return

    val method = fastPathMatch.method
    val instructions = method.instructions.toList()
    val instanceOfEntry = requireExactlyOne(
        "NewX timeline fast-path Available check in $method",
        instructions.withIndex().filter { (_, ins) ->
            ins.opcode == Opcode.INSTANCE_OF &&
                ins.getReference<TypeReference>()?.type == availableDescriptor
        },
    )
    val resultRegister = (instanceOfEntry.value as TwoRegisterInstruction).registerA
    val hasConditionalConsumer = instructions.withIndex().any { (index, ins) ->
        index > instanceOfEntry.index &&
            ins.opcode in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ) &&
            instructions.valueReachesRegister(
                instanceOfEntry.index,
                resultRegister,
                index,
                (ins as OneRegisterInstruction).registerA,
            )
    }
    if (!hasConditionalConsumer) {
        throw PatchException("NewX timeline fast-path Available check does not feed a branch in $method")
    }
    method.insertHook(index = instanceOfEntry.index + 1, relocateBranchTargets = true) {
        val reg = scratchRegister(RegisterLimit.FOUR_BIT)
        move(reg, resultRegister, "Z")
        invokeStatic(methodReference("$POST_TRANSLATOR_DESCRIPTOR->$SHOULD_CREATE_TIMELINE_TRANSLATOR_METHOD"), reg)
        moveResult(reg, "Z")
        move(resultRegister, reg, "Z")
    }
}

/**
 * Wires individual X 12.51 auto-translate surfaces (Community Notes, Profile Bio, Notifications)
 * through both the GraphQL feature-flag reader (`com/x/android/operations/b`) and each surface's
 * presenter feature checks.
 */
private fun patchAutoTranslateSurfaces(timelineComposeOriginal: Method) {
    // 1. GraphQL operation flag reader (`peekBoolean`) for Community Notes & Android Bio queries.
    val graphqlFlagReader =
        Fingerprint(
            definingClass = "Lcom/x/android/operations/",
            parameters = listOf(STRING_DESCRIPTOR),
            returnType = "Z",
            custom = { method, _ ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.instructions.any { ins ->
                        val ref = ins.getReference<MethodReference>() ?: return@any false
                        ref.definingClass == FEATURE_SWITCHES_REPO_DESCRIPTOR &&
                            ref.name == "peekBoolean" &&
                            ref.returnType == "Z"
                    }
            },
        ).scopedMatchAllOrNull().orEmpty().let { matches ->
            requireAtMostOne("NewX GraphQL translation feature-flag reader", matches)
        }
    if (graphqlFlagReader != null) {
        val method = graphqlFlagReader.method
        val returnEntry = requireExactlyOne(
            "NewX GraphQL feature-flag return in $method",
            method.instructions.withIndex().filter { (_, ins) -> ins.opcode == Opcode.RETURN },
        )
        val returnReg = (returnEntry.value as OneRegisterInstruction).registerA
        val keyParamReg = method.p0Register + 1
        val instructions = method.instructions.toList()
        val keyClobbered = (0 until returnEntry.index).any { idx ->
            val ins = instructions[idx]
            ins is OneRegisterInstruction && ins.opcode.setsRegister() && ins.registerA == keyParamReg
        }
        if (keyClobbered) {
            throw PatchException("NewX GraphQL feature-flag key register v$keyParamReg is overwritten before return in $method")
        }
        method.insertHook(index = returnEntry.index, relocateBranchTargets = true) {
            val keyReg = scratchRegister(RegisterLimit.FOUR_BIT)
            val valReg = scratchRegister(RegisterLimit.FOUR_BIT)
            move(keyReg, keyParamReg, STRING_DESCRIPTOR)
            move(valReg, returnReg, "Z")
            invokeStatic(methodReference("$POST_TRANSLATOR_DESCRIPTOR->$OVERRIDE_SURFACE_FLAG_METHOD"), keyReg, valReg)
            moveResult(valReg, "Z")
            move(returnReg, valReg, "Z")
        }
    }

    // 2. Community Notes presenter (`com/x/urt/items/post/communitynote/m::a`).
    val communityNotePresenter =
        Fingerprint(
            definingClass = "Lcom/x/urt/items/post/communitynote/",
            filters = listOf(string(COMMUNITY_NOTE_AUTO_TRANSLATION_FLAG)),
            custom = { method, _ ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.parameterTypes.any { it.toString() == COMPOSER_DESCRIPTOR }
            },
        ).scopedMatchAllOrNull().orEmpty().let { matches ->
            requireAtMostOne("NewX community note auto-translation presenter", matches)
        }
    if (communityNotePresenter != null) {
        patchFlagResult(
            communityNotePresenter.method,
            COMMUNITY_NOTE_AUTO_TRANSLATION_FLAG,
            SHOULD_ENABLE_COMMUNITY_NOTE_AUTO_METHOD,
        )
    }

    // 3. Profile Bio presenter (`com/x/profile/header/y::b` and `y::d`).
    val bioEligibilityMethod =
        Fingerprint(
            definingClass = "Lcom/x/profile/header/",
            filters = listOf(string(BIO_TRANSLATION_FLAG)),
            custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) },
        ).scopedMatchAllOrNull().orEmpty().let { matches ->
            requireAtMostOne("NewX profile bio translation eligibility method", matches)
        }
    if (bioEligibilityMethod != null) {
        patchFlagResult(bioEligibilityMethod.method, BIO_TRANSLATION_FLAG, SHOULD_ENABLE_BIO_AUTO_METHOD)
    }

    val bioAutoMethod =
        Fingerprint(
            definingClass = "Lcom/x/profile/header/",
            filters = listOf(string(BIO_AUTO_TRANSLATION_FLAG)),
            custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) },
        ).scopedMatchAllOrNull().orEmpty().let { matches ->
            requireAtMostOne("NewX profile bio auto-translation state method", matches)
        }
    if (bioAutoMethod != null) {
        patchFlagResult(bioAutoMethod.method, BIO_AUTO_TRANSLATION_FLAG, SHOULD_ENABLE_BIO_AUTO_METHOD)
    }

    // 4. Notifications presenter (`com/x/urt/items/notification/v::b`) — enables grok/c construction
    //    and tags the created presenter so `notifications_auto` drives provider translation too.
    val notificationPresenter =
        Fingerprint(
            definingClass = "Lcom/x/urt/items/notification/",
            filters = listOf(
                string(NOTIFICATION_AUTO_TRANSLATION_FLAG),
                methodCall(smali = timelineComposeOriginal.toString()),
            ),
            custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) },
        ).scopedMatchAllOrNull().orEmpty().let { matches ->
            requireAtMostOne("NewX notification auto-translation presenter", matches)
        }
    if (notificationPresenter != null) {
        val method = notificationPresenter.method
        patchFlagResult(method, NOTIFICATION_AUTO_TRANSLATION_FLAG, SHOULD_ENABLE_NOTIFICATIONS_AUTO_METHOD)

        val instructions = method.instructions.toList()
        val timelineComposeCall = requireExactlyOne(
            "NewX notification grok/c compose call in $method",
            instructions.withIndex().filter { (_, ins) ->
                ins.opcode in invokeOpcodes() &&
                    ins.getReference<MethodReference>()?.toString() == timelineComposeOriginal.toString()
            },
        )
        val presenterReg = timelineComposeCall.value.registersUsed.first()
        method.insertHook(index = timelineComposeCall.index, relocateBranchTargets = true) {
            val reg = scratchRegister(RegisterLimit.FOUR_BIT)
            move(reg, presenterReg, OBJECT_DESCRIPTOR)
            invokeStatic(methodReference("$POST_TRANSLATOR_DESCRIPTOR->$MARK_NOTIFICATION_PRESENTER_METHOD"), reg)
        }
    }
}

private fun patchVisibility(path: ResolvedTranslationPath) {
    val factory =
        requireExactlyOne(
            "NewX Grok translate-button presenter factory",
            Fingerprint(filters = listOf(string(POST_TRANSLATION_FEATURE_FLAG)))
                .scopedMatchAllOrNull().orEmpty()
                .filter { match -> match.constructsPresenter(path.presenterDescriptor) },
        ).method

    patchFlagResult(factory, POST_TRANSLATION_FEATURE_FLAG, SHOULD_ENABLE_FEATURE_METHOD)
    patchEligibilityResult(factory, path.modelEligibilityGetter)
    patchFlagResult(path.presenterComposeMethod, POLL_TRANSLATION_FEATURE_FLAG, SHOULD_ENABLE_POLL_METHOD)
    patchFlagResult(path.presenterComposeMethod, POST_AUTO_TRANSLATION_FEATURE_FLAG, USE_ORIGINAL_SETTINGS_METHOD)
    patchEligibilityResult(path.presenterComposeMethod, path.modelEligibilityGetter)
}

private fun Match.constructsPresenter(presenterDescriptor: String): Boolean {
    val instructions = method.instructions
    val related = instructions.withIndex().filter { (constructorIndex, instruction) ->
        val reference = instruction.getReference<MethodReference>() ?: return@filter false
        if (instruction.opcode !in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) ||
            reference.name != "<init>" || !isAssignableTo(reference.definingClass, presenterDescriptor)
        ) return@filter false
        val receiver = instruction.registersUsed.firstOrNull() ?: return@filter false
        instructions.withIndex().any { (newIndex, candidate) ->
            newIndex < constructorIndex && candidate.opcode == Opcode.NEW_INSTANCE &&
                candidate.getReference<TypeReference>()?.type == reference.definingClass &&
                instructions.valueReachesRegister(
                    newIndex,
                    (candidate as OneRegisterInstruction).registerA,
                    constructorIndex,
                    receiver,
                )
        }
    }
    return related.size == 1
}

private fun patchEligibilityResult(method: MutableMethod, getter: MethodReference) {
    val call =
        requireExactlyOne(
            "NewX model translation eligibility call in $method",
            method.instructions.withIndex().filter { (_, instruction) ->
                instruction.getReference<MethodReference>()?.toString() == getter.toString()
            },
        )
    val result = findBooleanResult(method, call.index)
        ?: throw PatchException("NewX eligibility result is not consumed by one conditional for $getter in $method")
    method.patchBooleanResult(result, SHOULD_SHOW_BUTTON_METHOD)
}

private fun patchFlagResult(method: MutableMethod, flag: String, bridgeMethod: String) {
    val instructions = method.instructions
    val results = instructions.withIndex().flatMap { (stringIndex, instruction) ->
        if (instruction.getReference<StringReference>()?.string != flag) return@flatMap emptyList()
        val literal = (instruction as? OneRegisterInstruction)?.registerA ?: return@flatMap emptyList()
        instructions.withIndex().mapNotNull { (invokeIndex, invoke) ->
            val reference = invoke.getReference<MethodReference>() ?: return@mapNotNull null
            if (reference.name != "getBoolean" || reference.returnType != "Z" ||
                invoke.opcode !in setOf(
                    Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE,
                    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
                    Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
                )
            ) return@mapNotNull null
            val keyRegister = invoke.registersUsed.getOrNull(reference.stringParameterRegisterIndex(invoke.opcode))
                ?: return@mapNotNull null
            if (invokeIndex <= stringIndex ||
                !instructions.valueReachesRegister(stringIndex, literal, invokeIndex, keyRegister)
            ) return@mapNotNull null
            val resultInstruction = instructions.getOrNull(invokeIndex + 1)
            if (resultInstruction?.opcode != Opcode.MOVE_RESULT) return@mapNotNull null
            BooleanResult(invokeIndex + 1, (resultInstruction as OneRegisterInstruction).registerA)
        }
    }
    val result = requireExactlyOne("NewX translation feature flag '$flag' result in $method", results)
    method.patchBooleanResult(result, bridgeMethod)
}

private fun MethodReference.stringParameterRegisterIndex(opcode: Opcode): Int {
    val parameters = parameterTypes.map(CharSequence::toString)
    val parameterIndex = parameters.indexOf(STRING_DESCRIPTOR)
    if (parameterIndex < 0) return -1
    val receiverRegisters = if (opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) 0 else 1
    return receiverRegisters + parameters.take(parameterIndex).sumOf { descriptor ->
        if (descriptor == "J" || descriptor == "D") 2 else 1
    }
}

private fun MutableMethod.patchBooleanResult(result: BooleanResult, bridgeMethod: String) {
    insertHook(index = result.resultIndex + 1, relocateBranchTargets = true) {
        val reg = scratchRegister(RegisterLimit.FOUR_BIT)
        move(reg, result.resultRegister, "Z")
        invokeStatic(methodReference("$POST_TRANSLATOR_DESCRIPTOR->$bridgeMethod"), reg)
        moveResult(reg, "Z")
        move(result.resultRegister, reg, "Z")
    }
}

internal fun exposeField(reference: FieldReference) {
    val owner = mutableClassDefBy(reference.definingClass)
    val field =
        requireExactlyOne(
            "NewX translation field declaration $reference",
            owner.fields.filter { it.toString() == reference.toString() },
        )
    if (!AccessFlags.PUBLIC.isSet(field.accessFlags)) {
        throw PatchException("NewX translation field is not public: $reference")
    }
    owner.requirePublicFields(listOf(reference))
}

private fun exposeGetter(getter: ResolvedGetter) {
    exposeMethod(getter.reference)
    requirePublicClass(getter.reference.definingClass)
}

internal fun exposeMethod(reference: MethodReference) {
    val owner = mutableClassDefBy(reference.definingClass)
    val method =
        requireExactlyOne(
            "NewX translation method declaration $reference",
            owner.methods.filter { candidate ->
                candidate.name == reference.name &&
                    candidate.parameterTypes.map(CharSequence::toString) ==
                    reference.parameterTypes.map(CharSequence::toString) &&
                    candidate.returnType == reference.returnType
            },
        )
    if (!AccessFlags.PUBLIC.isSet(method.accessFlags)) {
        throw PatchException("NewX translation method is not public: $reference")
    }
}

internal fun requirePublicClass(descriptor: String) {
    if (!AccessFlags.PUBLIC.isSet(mutableClassDefBy(descriptor).accessFlags)) {
        throw PatchException("NewX translation model type is not public: $descriptor")
    }
}

internal fun Method.toMethodReference(): MethodReference = toReference()

private fun Method.toReference(): MethodReference =
    ImmutableMethodReference(
        definingClass,
        name,
        parameterTypes.map(CharSequence::toString),
        returnType,
    )

private fun MutableClass.patchFieldBridge(
    name: String,
    owner: String,
    field: FieldReference,
    returnType: String,
) {
    val bridge = requireBridge(name, OBJECT_DESCRIPTOR, returnType)
    bridge.patchBridge {
        val value = bridge.p0Register
        checkCast(value, owner)
        iget(value, value, field)
        if (returnType == "I") returnValue(value) else returnObject(value)
    }
}

private fun MutableMethod.parameterRegister(parameterIndex: Int): Int {
    val parameterStart = p0Register + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return parameterStart + parameterTypes.take(parameterIndex).sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }
}
