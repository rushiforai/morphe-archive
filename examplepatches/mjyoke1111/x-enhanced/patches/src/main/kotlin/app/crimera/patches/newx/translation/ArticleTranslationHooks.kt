package app.crimera.patches.newx.translation

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.newx.models.patchBridge
import app.crimera.patches.newx.models.requireBridge
import app.crimera.patches.newx.models.requirePublicFields
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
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
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val ARTICLE_PACKAGE = "Lcom/x/article/content/"
private const val ARTICLE_ROOT_PACKAGE = "Lcom/x/article/"
private const val ARTICLE_MODELS_PACKAGE = "Lcom/x/models/articles/"
private const val ARTICLE_CARDS_PACKAGE = "Lcom/x/cards/impl/article/"
private const val ARTICLE_NAVIGATION_PACKAGE = "Lcom/x/navigation/"
private const val WEBVIEW_PACKAGE = "Lcom/x/webview/"
private const val ESSENTY_LIFECYCLE_PACKAGE = "Lcom/arkivanov/essenty/lifecycle/"
private const val DECOMPOSE_PACKAGE = "Lcom/arkivanov/decompose/"
private const val ARTICLE_TRANSLATOR_DESCRIPTOR =
    "Lapp/morphe/extension/newx/translation/ArticleTranslator;"
private const val ARTICLE_OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val ARTICLE_STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val ARTICLE_LIST_DESCRIPTOR = "Ljava/util/List;"
private const val ARTICLE_ARRAY_LIST_DESCRIPTOR = "Ljava/util/ArrayList;"
private const val ARTICLE_MODIFIER_DESCRIPTOR = "Landroidx/compose/ui/Modifier;"
private const val ARTICLE_COMPOSER_DESCRIPTOR = "Landroidx/compose/runtime/Composer;"
private const val ARTICLE_FUNCTION0_DESCRIPTOR = "Lkotlin/jvm/functions/Function0;"
private const val WEBVIEW_DESCRIPTOR = "Landroid/webkit/WebView;"
private const val WEBVIEW_CLIENT_DESCRIPTOR = "Landroid/webkit/WebViewClient;"
private const val STRING_BUILDER_DESCRIPTOR = "Ljava/lang/StringBuilder;"

private val FIELD_WRITE_OPCODES =
    setOf(
        Opcode.IPUT,
        Opcode.IPUT_WIDE,
        Opcode.IPUT_OBJECT,
        Opcode.IPUT_BOOLEAN,
        Opcode.IPUT_BYTE,
        Opcode.IPUT_CHAR,
        Opcode.IPUT_SHORT,
    )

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

internal sealed interface ToStringToken {
    data class Literal(val value: String) : ToStringToken
    data class Field(val reference: FieldReference) : ToStringToken
    data object Other : ToStringToken
}

private fun Method.stringLiterals(): Set<String> =
    implementation?.instructions?.mapNotNull { ins ->
        ins.getReference<StringReference>()?.string
    }?.toSet().orEmpty()

private object ArticleContentFingerprint : Fingerprint(
    definingClass = ARTICLE_PACKAGE,
    name = "toString",
    returnType = ARTICLE_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("ArticleContent(articleId=")),
    custom = { method, _ ->
        val literals = method.stringLiterals()
        ", title=" in literals && ", summary=" in literals && ", isDraft=" in literals && ", blocks=" in literals
    },
)

private object ArticleSummaryFingerprint : Fingerprint(
    definingClass = ARTICLE_PACKAGE,
    name = "toString",
    returnType = ARTICLE_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("ArticleSummary(text=")),
    custom = { method, _ ->
        val literals = method.stringLiterals()
        ", isExpanded=" in literals && ", revealCount=" in literals
    },
)

private object ArticleTextBlockFingerprint : Fingerprint(
    definingClass = ARTICLE_PACKAGE,
    name = "toString",
    returnType = ARTICLE_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("Text(kind=")),
    custom = { method, _ ->
        val literals = method.stringLiterals()
        ", text=" in literals && ", styles=" in literals && ", links=" in literals
    },
)

private object ArticleMarkdownBlockFingerprint : Fingerprint(
    definingClass = ARTICLE_PACKAGE,
    name = "toString",
    returnType = ARTICLE_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("Markdown(markdown=")),
)

private object ArticleMediaBlockFingerprint : Fingerprint(
    definingClass = ARTICLE_PACKAGE,
    name = "toString",
    returnType = ARTICLE_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("Media(items=")),
    custom = { method, _ ->
        ", caption=" in method.stringLiterals()
    },
)

private object ArticlePreviewModelFingerprint : Fingerprint(
    definingClass = ARTICLE_MODELS_PACKAGE,
    name = "toString",
    returnType = ARTICLE_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("Article(id=")),
    custom = { method, _ ->
        val literals = method.stringLiterals()
        ", title=" in literals && ", previewText=" in literals
    },
)

private object ArticleStateFingerprint : Fingerprint(
    definingClass = ARTICLE_ROOT_PACKAGE,
    name = "toString",
    returnType = ARTICLE_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("ArticleState(webView=")),
    custom = { method, _ ->
        val literals = method.stringLiterals()
        ", isLoading=" in literals && literals.any { it.contains("isPreloaded=") }
    },
)

private object ArticleArgsFingerprint : Fingerprint(
    definingClass = ARTICLE_NAVIGATION_PACKAGE,
    name = "toString",
    returnType = ARTICLE_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("ArticleArgs(articleId=")),
    custom = { method, _ ->
        ", fallbackUrl=" in method.stringLiterals()
    },
)

private object ArticleStateManagerBindFingerprint : Fingerprint(
    definingClass = ARTICLE_ROOT_PACKAGE,
    filters = listOf(string("load-article"), string("article-content-ready")),
    custom = { method, _ ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            WEBVIEW_DESCRIPTOR in method.parameterTypes.map(CharSequence::toString) &&
            method.implementation?.instructions?.any { insn ->
                insn.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
                    insn.getReference<MethodReference>()?.let { ref ->
                        ref.definingClass == WEBVIEW_DESCRIPTOR &&
                            ref.name == "setWebViewClient" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf(WEBVIEW_CLIENT_DESCRIPTOR)
                    } == true
            } == true
    },
)

private object XWebViewClientOnPageFinishedFingerprint : Fingerprint(
    definingClass = WEBVIEW_PACKAGE,
    name = "onPageFinished",
    parameters = listOf(WEBVIEW_DESCRIPTOR, ARTICLE_STRING_DESCRIPTOR),
    returnType = "V",
    custom = { method, classDef ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            classDef.methods.any { m -> "/i/webview-preload" in m.stringLiterals() }
    },
)

internal fun patchArticleAutoTranslation() {
    val contentMatch = ArticleContentFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX article content model", matches)
    }
    val summaryMatch = ArticleSummaryFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX article summary model", matches)
    }
    val textBlockMatch = ArticleTextBlockFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX article text block model", matches)
    }
    val markdownBlockMatch = ArticleMarkdownBlockFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX article markdown block model", matches)
    }
    val mediaBlockMatch = ArticleMediaBlockFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX article media block model", matches)
    }

    val contentClass = mutableClassDefBy(contentMatch.originalClassDef.type)
    val summaryClass = mutableClassDefBy(summaryMatch.originalClassDef.type)
    val textBlockClass = mutableClassDefBy(textBlockMatch.originalClassDef.type)
    val markdownBlockClass = mutableClassDefBy(markdownBlockMatch.originalClassDef.type)
    val mediaBlockClass = mutableClassDefBy(mediaBlockMatch.originalClassDef.type)
    listOf(contentClass, summaryClass, textBlockClass, markdownBlockClass, mediaBlockClass).forEach { klass ->
        if (!AccessFlags.PUBLIC.isSet(klass.accessFlags)) {
            throw PatchException("NewX article model type is not public: ${klass.type}")
        }
    }

    val contentInstanceFields = contentClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val contentToStringTokens = contentMatch.originalMethod.flattenToStringTokens()
    val articleIdField = contentToStringTokens.requireFieldAfterLabel(
        "ArticleContent(articleId=",
        ARTICLE_STRING_DESCRIPTOR,
        "NewX ArticleContent articleId field",
    )
    val titleField = contentToStringTokens.requireFieldAfterLabel(
        ", title=",
        ARTICLE_STRING_DESCRIPTOR,
        "NewX ArticleContent title field",
    )
    val summaryField = contentToStringTokens.requireFieldAfterLabel(
        ", summary=",
        ARTICLE_STRING_DESCRIPTOR,
        "NewX ArticleContent summary field",
    )
    val isDraftField = contentToStringTokens.requireFieldAfterLabel(
        ", isDraft=",
        "Z",
        "NewX ArticleContent isDraft field",
    )
    val postTextField = requireExactlyOne(
        "NewX article content postText field",
        contentInstanceFields.filter { it.type == textBlockClass.type },
    )
    val blocksField = requireExactlyOne(
        "NewX article content blocks field",
        contentInstanceFields.filter { it.type == ARTICLE_ARRAY_LIST_DESCRIPTOR },
    )

    val contentCtor = requireExactlyOne(
        "NewX article content primary constructor",
        contentClass.methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.size == contentInstanceFields.size
        },
    )
    val contentCtorFields = resolveConstructorParameterFields(contentCtor, contentClass.type)
    contentClass.requirePublicFields(
        (contentCtorFields + listOf(articleIdField, titleField, summaryField, isDraftField))
            .distinctBy { it.toString() },
    )

    val summaryInstanceFields = summaryClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val summaryTextField = requireExactlyOne(
        "NewX article summary text field",
        summaryInstanceFields.filter { it.type == ARTICLE_STRING_DESCRIPTOR },
    )
    val summaryExpandedField = requireExactlyOne(
        "NewX article summary isExpanded field",
        summaryInstanceFields.filter { it.type == "Z" },
    )
    val summaryRevealField = requireExactlyOne(
        "NewX article summary revealCount field",
        summaryInstanceFields.filter { it.type == "I" },
    )
    val summaryCtor = requireExactlyOne(
        "NewX article summary constructor",
        summaryClass.methods.filter { method ->
            method.name == "<init>" &&
                method.parameterTypes.map(CharSequence::toString) == listOf(ARTICLE_STRING_DESCRIPTOR, "Z", "I")
        },
    )
    summaryClass.requirePublicFields(listOf(summaryTextField, summaryExpandedField, summaryRevealField))

    val textBlockInstanceFields = textBlockClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val textKindField = requireExactlyOne(
        "NewX article text block kind field",
        textBlockInstanceFields.filter {
            it.type != ARTICLE_STRING_DESCRIPTOR && it.type != ARTICLE_LIST_DESCRIPTOR
        },
    )
    val textValueField = requireExactlyOne(
        "NewX article text block text field",
        textBlockInstanceFields.filter { it.type == ARTICLE_STRING_DESCRIPTOR },
    )
    val textBlockCtor = requireExactlyOne(
        "NewX article text block constructor",
        textBlockClass.methods.filter { method ->
            method.name == "<init>" &&
                method.parameterTypes.map(CharSequence::toString) ==
                listOf(textKindField.type, ARTICLE_STRING_DESCRIPTOR, ARTICLE_LIST_DESCRIPTOR, ARTICLE_LIST_DESCRIPTOR)
        },
    )
    textBlockClass.requirePublicFields(listOf(textKindField, textValueField))

    val markdownTextField = requireExactlyOne(
        "NewX article markdown block text field",
        markdownBlockClass.fields.filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == ARTICLE_STRING_DESCRIPTOR
        },
    )
    val markdownCtor = requireExactlyOne(
        "NewX article markdown block constructor",
        markdownBlockClass.methods.filter { method ->
            method.name == "<init>" &&
                method.parameterTypes.map(CharSequence::toString) == listOf(ARTICLE_STRING_DESCRIPTOR)
        },
    )
    markdownBlockClass.requirePublicFields(listOf(markdownTextField))

    val mediaInstanceFields = mediaBlockClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val mediaItemsField = requireExactlyOne(
        "NewX article media block items field",
        mediaInstanceFields.filter { it.type == ARTICLE_ARRAY_LIST_DESCRIPTOR },
    )
    val mediaCaptionField = requireExactlyOne(
        "NewX article media block caption field",
        mediaInstanceFields.filter { it.type == ARTICLE_STRING_DESCRIPTOR },
    )
    val mediaCtor = requireExactlyOne(
        "NewX article media block constructor",
        mediaBlockClass.methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.size == 2 &&
                method.parameterTypes.map(CharSequence::toString).toSet() ==
                setOf(ARTICLE_STRING_DESCRIPTOR, mediaItemsField.type)
        },
    )
    mediaBlockClass.requirePublicFields(listOf(mediaItemsField, mediaCaptionField))

    val extensionClass = mutableClassDefBy(ARTICLE_TRANSLATOR_DESCRIPTOR)

    fun readFieldBridge(name: String, owner: String, field: FieldReference, returnType: String) {
        val bridge = extensionClass.requireBridge(name, ARTICLE_OBJECT_DESCRIPTOR, returnType)
        bridge.patchBridge {
            val reg = bridge.p0Register
            checkCast(reg, owner)
            iget(reg, reg, field)
            if (returnType == "Z") returnValue(reg) else returnObject(reg)
        }
    }

    readFieldBridge("readArticleId", contentClass.type, articleIdField, ARTICLE_STRING_DESCRIPTOR)
    readFieldBridge("readArticleTitle", contentClass.type, titleField, ARTICLE_STRING_DESCRIPTOR)
    readFieldBridge("readArticleSummary", contentClass.type, summaryField, ARTICLE_STRING_DESCRIPTOR)
    readFieldBridge("isArticleDraft", contentClass.type, isDraftField, "Z")
    readFieldBridge("readArticlePostText", contentClass.type, postTextField, ARTICLE_OBJECT_DESCRIPTOR)
    readFieldBridge("readArticleBlocks", contentClass.type, blocksField, ARTICLE_ARRAY_LIST_DESCRIPTOR)
    readFieldBridge("readSummaryText", summaryClass.type, summaryTextField, ARTICLE_STRING_DESCRIPTOR)
    readFieldBridge("readTextBlockString", textBlockClass.type, textValueField, ARTICLE_STRING_DESCRIPTOR)
    readFieldBridge("readMarkdownText", markdownBlockClass.type, markdownTextField, ARTICLE_STRING_DESCRIPTOR)
    readFieldBridge("readMediaCaption", mediaBlockClass.type, mediaCaptionField, ARTICLE_STRING_DESCRIPTOR)

    fun instanceOfBridge(name: String, targetType: String) {
        val bridge = extensionClass.requireBridge(name, ARTICLE_OBJECT_DESCRIPTOR, "Z")
        bridge.patchBridge {
            val reg = bridge.p0Register
            instanceOf(reg, reg, targetType)
            returnValue(reg)
        }
    }

    instanceOfBridge("isTextBlock", textBlockClass.type)
    instanceOfBridge("isMarkdownBlock", markdownBlockClass.type)
    instanceOfBridge("isMediaBlock", mediaBlockClass.type)

    // copyArticleContent(original, title, summary, postText, blocks) -> Object
    patchCopyArticleContentBridge(
        extensionClass = extensionClass,
        contentClass = contentClass,
        contentCtor = contentCtor,
        contentCtorFields = contentCtorFields,
        titleField = titleField,
        summaryField = summaryField,
        postTextField = postTextField,
        blocksField = blocksField,
    )

    // copyArticleSummary(original, text) -> Object
    val copySummary = extensionClass.requireBridge(
        "copyArticleSummary",
        "$ARTICLE_OBJECT_DESCRIPTOR$ARTICLE_STRING_DESCRIPTOR",
        ARTICLE_OBJECT_DESCRIPTOR,
    ).withWideLocals(extensionClass, 5)
    copySummary.patchBridge {
        val orig = copySummary.p0Register
        val newText = orig + 1
        move(0, orig, ARTICLE_OBJECT_DESCRIPTOR)
        checkCast(0, summaryClass.type)
        newInstance(1, summaryClass.type)
        move(2, newText, ARTICLE_STRING_DESCRIPTOR)
        iget(3, 0, summaryExpandedField)
        iget(4, 0, summaryRevealField)
        invokeDirect(summaryCtor, 1, 2, 3, 4)
        returnObject(1)
    }

    // copyTextBlock(original, text) -> Object
    val copyText = extensionClass.requireBridge(
        "copyTextBlock",
        "$ARTICLE_OBJECT_DESCRIPTOR$ARTICLE_STRING_DESCRIPTOR",
        ARTICLE_OBJECT_DESCRIPTOR,
    ).withWideLocals(extensionClass, 6)
    copyText.patchBridge {
        val orig = copyText.p0Register
        val newText = orig + 1
        move(0, orig, ARTICLE_OBJECT_DESCRIPTOR)
        checkCast(0, textBlockClass.type)
        newInstance(1, textBlockClass.type)
        iget(2, 0, textKindField)
        move(3, newText, ARTICLE_STRING_DESCRIPTOR)
        invokeStatic(methodReference("Ljava/util/Collections;->emptyList()Ljava/util/List;"))
        moveResult(4, ARTICLE_LIST_DESCRIPTOR)
        move(5, 4, ARTICLE_LIST_DESCRIPTOR)
        invokeDirect(textBlockCtor, 1, 2, 3, 4, 5)
        returnObject(1)
    }

    // createMarkdownBlock(text) -> Object
    val createMarkdown = extensionClass.requireBridge(
        "createMarkdownBlock",
        ARTICLE_STRING_DESCRIPTOR,
        ARTICLE_OBJECT_DESCRIPTOR,
    ).withWideLocals(extensionClass, 2)
    createMarkdown.patchBridge {
        val text = createMarkdown.p0Register
        newInstance(0, markdownBlockClass.type)
        move(1, text, ARTICLE_STRING_DESCRIPTOR)
        invokeDirect(markdownCtor, 0, 1)
        returnObject(0)
    }

    // copyMediaBlock(original, caption) -> Object
    val copyMedia = extensionClass.requireBridge(
        "copyMediaBlock",
        "$ARTICLE_OBJECT_DESCRIPTOR$ARTICLE_STRING_DESCRIPTOR",
        ARTICLE_OBJECT_DESCRIPTOR,
    ).withWideLocals(extensionClass, 4)
    val mediaCaptionFirst = mediaCtor.parameterTypes.firstOrNull()?.toString() == ARTICLE_STRING_DESCRIPTOR
    copyMedia.patchBridge {
        val orig = copyMedia.p0Register
        val newCaption = orig + 1
        move(0, orig, ARTICLE_OBJECT_DESCRIPTOR)
        checkCast(0, mediaBlockClass.type)
        newInstance(1, mediaBlockClass.type)
        if (mediaCaptionFirst) {
            move(2, newCaption, ARTICLE_STRING_DESCRIPTOR)
            iget(3, 0, mediaItemsField)
        } else {
            iget(2, 0, mediaItemsField)
            move(3, newCaption, ARTICLE_STRING_DESCRIPTOR)
        }
        invokeDirect(mediaCtor, 1, 2, 3)
        returnObject(1)
    }

    // Hook the native article content composable right after startRestartGroup (and its optional
    // move-result-object) so Compose tracks MutableState reads in this scope and recomposes.
    val articleReaderMethod = resolveArticleReaderComposable(contentClass.type, summaryClass.type)
    hookArticleReaderComposable(articleReaderMethod, contentClass.type, summaryClass.type)

    // Bind the floating per-article Translate / Original toggle chip to the Article Reader's
    // Essenty component lifecycle so it disappears cleanly whenever the screen pauses or closes.
    patchArticleComponentLifecycle(extensionClass)

    // Auto-translate inline Article preview cards (title + previewText) on timeline and chat.
    patchArticlePreviewCards(extensionClass)

    // Translate WebView-fallback articles (SPA preload pool & cold loadUrl) and direct X
    // Article URLs loaded in X's in-app WebView.
    patchArticleWebViewTranslation(extensionClass)
}

private fun patchArticleWebViewTranslation(extensionClass: MutableClass) {
    val argsMatch = ArticleArgsFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX ArticleArgs model", matches)
    }
    val argsClass = mutableClassDefBy(argsMatch.originalClassDef.type)
    requirePublicClass(argsClass.type)
    val argsTokens = argsMatch.originalMethod.flattenToStringTokens()
    val argsIdField = argsTokens.requireFieldAfterLabel(
        "ArticleArgs(articleId=",
        ARTICLE_STRING_DESCRIPTOR,
        "NewX ArticleArgs articleId field",
    )
    val argsFallbackUrlField = argsTokens.requireFieldAfterLabel(
        ", fallbackUrl=",
        ARTICLE_STRING_DESCRIPTOR,
        "NewX ArticleArgs fallbackUrl field",
    )
    argsClass.requirePublicFields(listOf(argsIdField, argsFallbackUrlField))

    fun readArgsStringBridge(name: String, field: FieldReference) {
        val bridge = extensionClass.requireBridge(name, ARTICLE_OBJECT_DESCRIPTOR, ARTICLE_STRING_DESCRIPTOR)
        bridge.patchBridge {
            val reg = bridge.p0Register
            checkCast(reg, argsClass.type)
            iget(reg, reg, field)
            returnObject(reg)
        }
    }
    readArgsStringBridge("readArticleArgsId", argsIdField)
    readArgsStringBridge("readArticleArgsFallbackUrl", argsFallbackUrlField)

    val stateMatch = ArticleStateFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX ArticleState model", matches)
    }
    val stateClass = mutableClassDefBy(stateMatch.originalClassDef.type)
    val stateTokens = stateMatch.originalMethod.flattenToStringTokens()
    val stateWebViewField = stateTokens.requireFieldAfterLabel(
        "ArticleState(webView=",
        WEBVIEW_DESCRIPTOR,
        "NewX ArticleState webView field",
    )
    val stateIsLoadingField = stateTokens.requireFieldAfterLabel(
        ", isLoading=",
        "Z",
        "NewX ArticleState isLoading field",
    )
    val stateCtor = requireExactlyOne(
        "NewX ArticleState constructor",
        stateClass.methods.filter { method ->
            method.name == "<init>" &&
                method.parameterTypes.map(CharSequence::toString) == listOf(WEBVIEW_DESCRIPTOR, "Z", "Z")
        },
    )
    val stateCtorFields = resolveConstructorParameterFields(stateCtor, stateClass.type)
    val stateWebViewParamIndex = requireExactlyOne(
        "NewX ArticleState webView ctor param",
        stateCtorFields.withIndex().filter { it.value.toString() == stateWebViewField.toString() },
    ).index
    val stateIsLoadingParamIndex = requireExactlyOne(
        "NewX ArticleState isLoading ctor param",
        stateCtorFields.withIndex().filter { it.value.toString() == stateIsLoadingField.toString() },
    ).index
    val webViewParamReg = stateCtor.articleParameterRegister(stateWebViewParamIndex)
    val isLoadingParamReg = stateCtor.articleParameterRegister(stateIsLoadingParamIndex)
    val stateReturnIndices = stateCtor.instructions.withIndex()
        .filter { (_, ins) -> ins.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .asReversed()
    for (returnIdx in stateReturnIndices) {
        stateCtor.insertHook(index = returnIdx, relocateBranchTargets = true) {
            val wvScratch = scratchRegister(RegisterLimit.FOUR_BIT)
            val loadingScratch = scratchRegister(RegisterLimit.FOUR_BIT)
            move(wvScratch, webViewParamReg, WEBVIEW_DESCRIPTOR)
            move(loadingScratch, isLoadingParamReg, "Z")
            invokeStatic(
                methodReference(
                    "$ARTICLE_TRANSLATOR_DESCRIPTOR->onArticleWebViewState(" +
                        "${WEBVIEW_DESCRIPTOR}Z)V",
                ),
                wvScratch,
                loadingScratch,
            )
        }
    }

    val bindMatch = ArticleStateManagerBindFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX ArticleStateManager bind method", matches)
    }
    val managerClass = mutableClassDefBy(bindMatch.originalClassDef.type)
    val managerInstanceFields = managerClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val managerArgsField = requireExactlyOne(
        "NewX ArticleStateManager ArticleArgs field",
        managerInstanceFields.filter { it.type == argsClass.type },
    )
    val managerWebViewField = requireExactlyOne(
        "NewX ArticleStateManager WebView field",
        managerInstanceFields.filter { it.type == WEBVIEW_DESCRIPTOR },
    )

    val bindMethod = bindMatch.method
    val setClientCall = requireExactlyOne(
        "NewX ArticleStateManager setWebViewClient call",
        bindMethod.instructions.withIndex().filter { (_, insn) ->
            insn.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
                insn.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass == WEBVIEW_DESCRIPTOR &&
                        ref.name == "setWebViewClient" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf(WEBVIEW_CLIENT_DESCRIPTOR)
                } == true
        },
    )
    val boundWvReg = setClientCall.value.registersUsed.firstOrNull()
        ?: throw PatchException("Missing WebView register in $bindMethod")
    val managerBindSelfReg = bindMethod.p0Register
    bindMethod.insertHook(index = setClientCall.index + 1, relocateBranchTargets = true) {
        val wvScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        val selfScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        val argsScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        move(wvScratch, boundWvReg, WEBVIEW_DESCRIPTOR)
        move(selfScratch, managerBindSelfReg, managerClass.type)
        iget(argsScratch, selfScratch, managerArgsField)
        invokeStatic(
            methodReference(
                "$ARTICLE_TRANSLATOR_DESCRIPTOR->onArticleWebViewBound(" +
                    "$WEBVIEW_DESCRIPTOR$ARTICLE_OBJECT_DESCRIPTOR)V",
            ),
            wvScratch,
            argsScratch,
        )
    }

    val releaseMethod = requireExactlyOne(
        "NewX ArticleStateManager release method",
        managerClass.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                "Releasing WebView back to pool" in method.stringLiterals()
        },
    )
    val managerReleaseSelfReg = releaseMethod.p0Register
    releaseMethod.insertHook(index = 0, relocateBranchTargets = false) {
        val selfScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        val wvScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        move(selfScratch, managerReleaseSelfReg, managerClass.type)
        iget(wvScratch, selfScratch, managerWebViewField)
        invokeStatic(
            methodReference(
                "$ARTICLE_TRANSLATOR_DESCRIPTOR->onArticleWebViewReleased($WEBVIEW_DESCRIPTOR)V",
            ),
            wvScratch,
        )
    }

    val pageFinishedMatch = XWebViewClientOnPageFinishedFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX WebViewClient onPageFinished", matches)
    }
    val pageFinishedMethod = pageFinishedMatch.method
    val pageWvReg = pageFinishedMethod.articleParameterRegister(0)
    val pageUrlReg = pageFinishedMethod.articleParameterRegister(1)
    pageFinishedMethod.insertHook(index = 0, relocateBranchTargets = false) {
        val wvScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        val urlScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        move(wvScratch, pageWvReg, WEBVIEW_DESCRIPTOR)
        move(urlScratch, pageUrlReg, ARTICLE_STRING_DESCRIPTOR)
        invokeStatic(
            methodReference(
                "$ARTICLE_TRANSLATOR_DESCRIPTOR->onWebViewPageFinished(" +
                    "$WEBVIEW_DESCRIPTOR$ARTICLE_STRING_DESCRIPTOR)V",
            ),
            wvScratch,
            urlScratch,
        )
    }
}

private data class ResolvedArticleEssentyLifecycle(
    val lifecycleOwnerInterface: String,
    val getLifecycleMethod: MethodReference,
    val lifecycleInterface: String,
    val callbacksInterface: String,
    val subscribeMethod: MethodReference,
    val callbacksCtor: MethodReference,
    val onResumeParamIndex: Int,
    val onPauseParamIndex: Int,
    val onDestroyParamIndex: Int,
)

private fun patchArticlePreviewCards(extensionClass: MutableClass) {
    val articleMatch = ArticlePreviewModelFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX Article preview card model", matches)
    }
    val articleClass = mutableClassDefBy(articleMatch.originalClassDef.type)
    requirePublicClass(articleClass.type)

    val tokens = articleMatch.originalMethod.flattenToStringTokens()
    val idField = tokens.requireFieldAfterLabel(
        "Article(id=",
        "J",
        "NewX Article preview id field",
    )
    val titleField = tokens.requireFieldAfterLabel(
        ", title=",
        ARTICLE_STRING_DESCRIPTOR,
        "NewX Article preview title field",
    )
    val previewTextField = tokens.requireFieldAfterLabel(
        ", previewText=",
        ARTICLE_STRING_DESCRIPTOR,
        "NewX Article preview previewText field",
    )

    val articleCtor = requireExactlyOne(
        "NewX Article preview primary constructor",
        articleClass.methods.filter { method ->
            method.name == "<init>" &&
                method.parameterTypes.firstOrNull()?.toString() == "J" &&
                method.parameterTypes.count { it.toString() == ARTICLE_STRING_DESCRIPTOR } >= 2
        },
    )
    val articleCtorFields = resolveConstructorParameterFields(articleCtor, articleClass.type)
    articleClass.requirePublicFields(
        (articleCtorFields + listOf(idField, titleField, previewTextField)).distinctBy { it.toString() },
    )
    exposeMethod(articleCtor.toMethodReference())

    // readPreviewArticleId(article) -> long
    val readId = extensionClass.requireBridge(
        "readPreviewArticleId",
        ARTICLE_OBJECT_DESCRIPTOR,
        "J",
    ).withWideLocals(extensionClass, 3)
    readId.patchBridge {
        val orig = readId.p0Register
        move(2, orig, ARTICLE_OBJECT_DESCRIPTOR)
        checkCast(2, articleClass.type)
        iget(0, 2, idField)
        returnWide(0)
    }

    fun readStringBridge(name: String, field: FieldReference) {
        val bridge = extensionClass.requireBridge(name, ARTICLE_OBJECT_DESCRIPTOR, ARTICLE_STRING_DESCRIPTOR)
        bridge.patchBridge {
            val reg = bridge.p0Register
            checkCast(reg, articleClass.type)
            iget(reg, reg, field)
            returnObject(reg)
        }
    }

    readStringBridge("readPreviewArticleTitle", titleField)
    readStringBridge("readPreviewArticlePreviewText", previewTextField)

    // copyPreviewArticle(original, title, previewText) -> Object
    patchCopyPreviewArticleBridge(
        extensionClass = extensionClass,
        articleClass = articleClass,
        articleCtor = articleCtor,
        articleCtorFields = articleCtorFields,
        titleField = titleField,
        previewTextField = previewTextField,
    )

    // Hook every Article card presenter compose method (timeline ArticleCardPresenter and chat
    // ChatArticleCardPresenter) right after it reads its Article model field.
    val presenterMatches =
        Fingerprint(
            definingClass = ARTICLE_CARDS_PACKAGE,
            returnType = ARTICLE_OBJECT_DESCRIPTOR,
            custom = { method, classDef ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.parameterTypes.map(CharSequence::toString) == listOf(ARTICLE_COMPOSER_DESCRIPTOR, "I") &&
                    method.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.IGET_OBJECT &&
                            ins.getReference<FieldReference>()?.let { field ->
                                field.definingClass == classDef.type && field.type == articleClass.type
                            } == true
                    } == true
            },
        ).scopedMatchAllOrNull().orEmpty()
    if (presenterMatches.isEmpty()) {
        throw PatchException("NewX article preview card presenters not found in $ARTICLE_CARDS_PACKAGE")
    }

    for (match in presenterMatches) {
        val presenterMethod = match.method
        val articleRead = requireExactlyOne(
            "NewX article preview card model read in $presenterMethod",
            presenterMethod.instructions.withIndex().filter { (_, ins) ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ins.getReference<FieldReference>()?.let { field ->
                        field.definingClass == presenterMethod.definingClass && field.type == articleClass.type
                    } == true
            },
        )
        val articleReg = (articleRead.value as TwoRegisterInstruction).registerA
        presenterMethod.insertHook(index = articleRead.index + 1, relocateBranchTargets = true) {
            invokeStatic(
                methodReference(
                    "$ARTICLE_TRANSLATOR_DESCRIPTOR->translateArticlePreviewCard(" +
                        "$ARTICLE_OBJECT_DESCRIPTOR)$ARTICLE_OBJECT_DESCRIPTOR",
                ),
                articleReg,
            )
            moveResult(articleReg, ARTICLE_OBJECT_DESCRIPTOR)
            checkCast(articleReg, articleClass.type)
        }
    }
}

private fun patchCopyPreviewArticleBridge(
    extensionClass: MutableClass,
    articleClass: MutableClass,
    articleCtor: Method,
    articleCtorFields: List<FieldReference>,
    titleField: FieldReference,
    previewTextField: FieldReference,
) {
    val ctorWordCount = articleCtor.parameterTypes.sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }
    val rangeStart = 3
    val neededLocals = rangeStart + 1 + ctorWordCount
    val bridge = extensionClass.requireBridge(
        "copyPreviewArticle",
        "$ARTICLE_OBJECT_DESCRIPTOR$ARTICLE_STRING_DESCRIPTOR$ARTICLE_STRING_DESCRIPTOR",
        ARTICLE_OBJECT_DESCRIPTOR,
    ).withWideLocals(extensionClass, neededLocals)

    bridge.patchBridge {
        val origParam = bridge.p0Register
        val titleParam = origParam + 1
        val previewParam = origParam + 2

        move(0, origParam, ARTICLE_OBJECT_DESCRIPTOR)
        checkCast(0, articleClass.type)

        var slot = rangeStart + 1
        articleCtorFields.forEach { field ->
            val descriptor = field.type
            val isWide = descriptor == "J" || descriptor == "D"
            when (field.toString()) {
                titleField.toString() -> move(slot, titleParam, ARTICLE_STRING_DESCRIPTOR)
                previewTextField.toString() -> move(slot, previewParam, ARTICLE_STRING_DESCRIPTOR)
                else -> {
                    iget(1, 0, field)
                    move(slot, 1, descriptor)
                }
            }
            slot += if (isWide) 2 else 1
        }

        newInstance(rangeStart, articleClass.type)
        val invokeRegs = (rangeStart until slot).toList().toIntArray()
        invokeDirect(articleCtor.toMethodReference(), *invokeRegs)
        returnObject(rangeStart)
    }
}

private fun patchArticleComponentLifecycle(extensionClass: MutableClass) {
    val componentMatches =
        Fingerprint(
            definingClass = ARTICLE_ROOT_PACKAGE,
            name = "getLifecycle",
            parameters = emptyList(),
            custom = { method, classDef ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    !AccessFlags.INTERFACE.isSet(classDef.accessFlags) &&
                    !AccessFlags.ABSTRACT.isSet(classDef.accessFlags) &&
                    method.returnType.startsWith(ESSENTY_LIFECYCLE_PACKAGE) &&
                    classDef.interfaces.any { it.toString().startsWith(DECOMPOSE_PACKAGE) } &&
                    classDef.interfaces.any { iface ->
                        val ifaceDef = classDefByOrNull(iface.toString()) ?: return@any false
                        iface.toString().startsWith(ARTICLE_ROOT_PACKAGE) &&
                            ifaceDef.methods.any { it.name == "getBody" && it.parameterTypes.isEmpty() }
                    }
            },
        ).scopedMatchAllOrNull().orEmpty()
    if (componentMatches.isEmpty()) {
        throw PatchException("NewX ArticleComponent implementations not found in $ARTICLE_ROOT_PACKAGE")
    }

    val decomposeInterface = requireExactlyOne(
        "NewX ArticleComponent Decompose ComponentContext interface",
        componentMatches.flatMap { match ->
            match.originalClassDef.interfaces.map(CharSequence::toString).filter { it.startsWith(DECOMPOSE_PACKAGE) }
        }.distinct(),
    )
    val lifecycle = resolveArticleEssentyLifecycle(decomposeInterface)
    patchSubscribeArticleLifecycleBridge(extensionClass, lifecycle)

    val componentClasses = componentMatches.map { it.originalClassDef.type }.distinct()
    for (componentType in componentClasses) {
        val componentClass = mutableClassDefBy(componentType)
        val ctors = componentClass.methods.filter { it.name == "<init>" && it.implementation != null }
        if (ctors.isEmpty()) {
            throw PatchException("NewX ArticleComponent has no constructor: $componentType")
        }
        for (ctor in ctors) {
            val returnVoidIndices = ctor.instructions.withIndex()
                .filter { (_, ins) -> ins.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .asReversed()
            for (returnIdx in returnVoidIndices) {
                ctor.insertHook(index = returnIdx, relocateBranchTargets = true) {
                    val selfReg = scratchRegister(RegisterLimit.FOUR_BIT)
                    move(selfReg, ctor.p0Register, ARTICLE_OBJECT_DESCRIPTOR)
                    invokeStatic(
                        methodReference(
                            "$ARTICLE_TRANSLATOR_DESCRIPTOR->onArticleComponentCreated($ARTICLE_OBJECT_DESCRIPTOR)V",
                        ),
                        selfReg,
                    )
                }
            }
        }
    }
}

private fun resolveArticleEssentyLifecycle(componentContextDescriptor: String): ResolvedArticleEssentyLifecycle {
    val getLifecycleMethod = resolveArticleInterfaceMethod(
        descriptor = componentContextDescriptor,
        name = "getLifecycle",
        parameterTypes = emptyList(),
        expectedReturnType = null,
    ) ?: throw PatchException("NewX ComponentContext $componentContextDescriptor does not expose getLifecycle()")
    val lifecycleOwnerInterface = getLifecycleMethod.definingClass
    val lifecycleInterface = getLifecycleMethod.returnType
    val lifecycleClass = classDefByOrNull(lifecycleInterface)
        ?: throw PatchException("NewX Essenty Lifecycle interface not found: $lifecycleInterface")

    val callbacksInterface = requireExactlyOne(
        "NewX Essenty Lifecycle callbacks parameter type in $lifecycleInterface",
        lifecycleClass.methods.mapNotNull { method ->
            val params = method.parameterTypes.map(CharSequence::toString)
            if (method.returnType == "V" && params.size == 1) params[0] else null
        }.distinct(),
    )

    val subscribeImplMatch = requireExactlyOne(
        "NewX Essenty Lifecycle subscribe implementation for $lifecycleInterface($callbacksInterface)V",
        Fingerprint(
            definingClass = ESSENTY_LIFECYCLE_PACKAGE,
            parameters = listOf(callbacksInterface),
            returnType = "V",
            filters = listOf(
                methodCall(
                    definingClass = callbacksInterface,
                    name = "onCreate",
                    parameters = emptyList(),
                    returnType = "V",
                ),
            ),
            custom = { method, classDef ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    lifecycleInterface in classDef.interfaces &&
                    callbacksInterface in classDef.interfaces
            },
        ).scopedMatchAllOrNull().orEmpty(),
    )
    val subscribeMethod = resolveArticleInterfaceMethod(
        descriptor = lifecycleInterface,
        name = subscribeImplMatch.originalMethod.name,
        parameterTypes = listOf(callbacksInterface),
        expectedReturnType = "V",
    ) ?: throw PatchException(
        "NewX Essenty Lifecycle $lifecycleInterface does not expose ${subscribeImplMatch.originalMethod.name}($callbacksInterface)V",
    )

    val callbacksCtorMatch = requireExactlyOne(
        "NewX Essenty Lifecycle.Callbacks lambda constructor for $callbacksInterface",
        Fingerprint(
            definingClass = ESSENTY_LIFECYCLE_PACKAGE,
            name = "<init>",
            returnType = "V",
            custom = { method, classDef ->
                val params = method.parameterTypes.map(CharSequence::toString)
                callbacksInterface in classDef.interfaces &&
                    params.isNotEmpty() &&
                    params.all { it == ARTICLE_FUNCTION0_DESCRIPTOR }
            },
        ).scopedMatchAllOrNull().orEmpty(),
    )
    val callbacksClass = callbacksCtorMatch.originalClassDef
    val callbacksCtor = callbacksCtorMatch.originalMethod
    val ctorFields = resolveConstructorParameterFields(callbacksCtor, callbacksClass.type)

    fun callbackParamIndex(methodName: String): Int {
        val callbackMethod = requireExactlyOne(
            "NewX Essenty Callbacks $methodName()V in ${callbacksClass.type}",
            callbacksClass.methods.filter { method ->
                method.name == methodName && method.parameterTypes.isEmpty() && method.returnType == "V"
            },
        )
        val callbackField = requireExactlyOne(
            "NewX Essenty Callbacks $methodName field read in $callbackMethod",
            callbackMethod.implementation?.instructions?.toList().orEmpty().mapNotNull { insn ->
                if (insn.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                insn.getReference<FieldReference>()?.takeIf { it.definingClass == callbacksClass.type }
            }.distinctBy(FieldReference::toString),
        )
        return requireExactlyOne(
            "NewX Essenty Callbacks $methodName ctor parameter index in $callbacksCtor",
            ctorFields.withIndex().filter { (_, field) -> field.toString() == callbackField.toString() },
        ).index
    }

    listOf(lifecycleOwnerInterface, lifecycleInterface, callbacksInterface, callbacksClass.type)
        .forEach { requirePublicClass(it) }
    exposeMethod(callbacksCtor.toMethodReference())

    return ResolvedArticleEssentyLifecycle(
        lifecycleOwnerInterface = lifecycleOwnerInterface,
        getLifecycleMethod = getLifecycleMethod,
        lifecycleInterface = lifecycleInterface,
        callbacksInterface = callbacksInterface,
        subscribeMethod = subscribeMethod,
        callbacksCtor = callbacksCtor.toMethodReference(),
        onResumeParamIndex = callbackParamIndex("onResume"),
        onPauseParamIndex = callbackParamIndex("onPause"),
        onDestroyParamIndex = callbackParamIndex("onDestroy"),
    )
}

private fun resolveArticleInterfaceMethod(
    descriptor: String,
    name: String,
    parameterTypes: List<String>,
    expectedReturnType: String?,
    visited: MutableSet<String> = mutableSetOf(),
): MethodReference? {
    if (!visited.add(descriptor)) return null
    val classDef: ClassDef = classDefByOrNull(descriptor) ?: return null
    val matches = classDef.methods.filter { method ->
        method.name == name &&
            method.parameterTypes.map(CharSequence::toString) == parameterTypes &&
            (expectedReturnType == null || method.returnType == expectedReturnType)
    }
    if (matches.isNotEmpty()) {
        val resolved = requireExactlyOne("NewX interface method $descriptor->$name", matches)
        return ImmutableMethodReference(descriptor, name, parameterTypes, resolved.returnType)
    }
    for (iface in classDef.interfaces) {
        resolveArticleInterfaceMethod(iface.toString(), name, parameterTypes, expectedReturnType, visited)
            ?.let { return it }
    }
    return null
}

private fun patchSubscribeArticleLifecycleBridge(
    extensionClass: MutableClass,
    lifecycle: ResolvedArticleEssentyLifecycle,
) {
    val ctorParamCount = lifecycle.callbacksCtor.parameterTypes.size
    val totalCtorWords = 1 + ctorParamCount
    val bridge = extensionClass.requireBridge(
        "subscribeArticleLifecycle",
        "$ARTICLE_OBJECT_DESCRIPTOR$ARTICLE_FUNCTION0_DESCRIPTOR$ARTICLE_FUNCTION0_DESCRIPTOR$ARTICLE_FUNCTION0_DESCRIPTOR",
        "V",
    ).withWideLocals(extensionClass, maxOf(totalCtorWords, 3))

    bridge.patchBridge {
        val componentParam = bridge.p0Register
        val onResumeParam = componentParam + 1
        val onPauseParam = componentParam + 2
        val onDestroyParam = componentParam + 3

        newInstance(0, lifecycle.callbacksCtor.definingClass)
        for (i in 0 until ctorParamCount) {
            val reg = i + 1
            when (i) {
                lifecycle.onResumeParamIndex -> move(reg, onResumeParam, ARTICLE_FUNCTION0_DESCRIPTOR)
                lifecycle.onPauseParamIndex -> move(reg, onPauseParam, ARTICLE_FUNCTION0_DESCRIPTOR)
                lifecycle.onDestroyParamIndex -> move(reg, onDestroyParam, ARTICLE_FUNCTION0_DESCRIPTOR)
                else -> constInt(reg, 0)
            }
        }
        invokeDirect(lifecycle.callbacksCtor, *IntArray(totalCtorWords) { it })

        move(1, componentParam, ARTICLE_OBJECT_DESCRIPTOR)
        checkCast(1, lifecycle.lifecycleOwnerInterface)
        invokeInterface(lifecycle.getLifecycleMethod, 1)
        moveResult(1, lifecycle.lifecycleInterface)
        checkCast(0, lifecycle.callbacksInterface)
        invokeInterface(lifecycle.subscribeMethod, 1, 0)
        returnVoid()
    }
}

/**
 * Flattens both direct `StringBuilder` writes and chained R8-outlined static `StringBuilder`
 * formatter helpers into the exact emission order of literals and instance fields in `toString()`.
 */
internal fun Method.flattenToStringTokens(): List<ToStringToken> {
    val insns = implementation?.instructions?.toList()
        ?: throw PatchException("toString method has no implementation: $this")

    fun tokenForRegister(callIndex: Int, register: Int): ToStringToken {
        var currentRegister = register
        for (index in callIndex - 1 downTo 0) {
            val ins = insns[index]
            if (ins.opcode in MOVE_OPCODES && ins is TwoRegisterInstruction && ins.registerA == currentRegister) {
                currentRegister = ins.registerB
                continue
            }
            if (ins is OneRegisterInstruction && ins.opcode.setsWideRegister() && ins.registerA + 1 == currentRegister) {
                return ToStringToken.Other
            }
            if (ins is OneRegisterInstruction && ins.opcode.setsRegister() && ins.registerA == currentRegister) {
                return when (ins.opcode) {
                    Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO ->
                        ins.getReference<StringReference>()?.string?.let(ToStringToken::Literal)
                            ?: ToStringToken.Other
                    in FIELD_READ_OPCODES ->
                        ins.getReference<FieldReference>()
                            ?.takeIf { it.definingClass == definingClass }
                            ?.let(ToStringToken::Field)
                            ?: ToStringToken.Other
                    else -> ToStringToken.Other
                }
            }
        }
        return ToStringToken.Other
    }

    val tokens = mutableListOf<ToStringToken>()
    for ((callIndex, ins) in insns.withIndex()) {
        val ref = ins.getReference<MethodReference>() ?: continue
        when {
            ref.definingClass == STRING_BUILDER_DESCRIPTOR &&
                ((ref.name == "<init>" && ref.parameterTypes.size == 1) || ref.name == "append") -> {
                val argReg = ins.registersUsed.getOrNull(1) ?: continue
                tokens += tokenForRegister(callIndex, argReg)
            }
            ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) -> {
                val helperOrder = classDefByOrNull(ref.definingClass)?.methods
                    ?.singleOrNull { it.toMethodReference().toString() == ref.toString() }
                    ?.stringBuilderParameterOrder() ?: continue
                val args = ins.registersUsed
                for (slot in helperOrder) {
                    val argReg = args.getOrNull(slot) ?: continue
                    tokens += tokenForRegister(callIndex, argReg)
                }
            }
        }
    }
    return tokens
}

internal fun List<ToStringToken>.requireFieldAfterLabel(
    label: String,
    expectedType: String,
    diagnosticName: String,
): FieldReference {
    val field = requireAnyFieldAfterLabel(label, diagnosticName)
    if (field.type != expectedType) {
        throw PatchException("Unexpected $diagnosticName type: expected $expectedType, found $field")
    }
    return field
}

internal fun List<ToStringToken>.requireAnyFieldAfterLabel(
    label: String,
    diagnosticName: String,
): FieldReference {
    val candidates = zipWithNext().mapNotNull { (prev, next) ->
        if (prev is ToStringToken.Literal && prev.value == label && next is ToStringToken.Field) {
            next.reference
        } else {
            null
        }
    }.distinctBy { it.toString() }
    return requireExactlyOne(diagnosticName, candidates)
}

private fun patchCopyArticleContentBridge(
    extensionClass: MutableClass,
    contentClass: MutableClass,
    contentCtor: Method,
    contentCtorFields: List<FieldReference>,
    titleField: FieldReference,
    summaryField: FieldReference,
    postTextField: FieldReference,
    blocksField: FieldReference,
) {
    val ctorWordCount = contentCtor.parameterTypes.sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }
    // v0 = original (4-bit), v1..v2 = 4-bit scratch (2 slots for wide iget),
    // v3 = newInstance, v4..(3 + ctorWordCount) = constructor arguments.
    val rangeStart = 3
    val neededLocals = rangeStart + 1 + ctorWordCount
    val bridge = extensionClass.requireBridge(
        "copyArticleContent",
        "$ARTICLE_OBJECT_DESCRIPTOR$ARTICLE_STRING_DESCRIPTOR$ARTICLE_STRING_DESCRIPTOR$ARTICLE_OBJECT_DESCRIPTOR$ARTICLE_ARRAY_LIST_DESCRIPTOR",
        ARTICLE_OBJECT_DESCRIPTOR,
    ).withWideLocals(extensionClass, neededLocals)

    bridge.patchBridge {
        val origParam = bridge.p0Register
        val titleParam = origParam + 1
        val summaryParam = origParam + 2
        val postTextParam = origParam + 3
        val blocksParam = origParam + 4

        move(0, origParam, ARTICLE_OBJECT_DESCRIPTOR)
        checkCast(0, contentClass.type)

        var slot = rangeStart + 1
        contentCtorFields.forEach { field ->
            val descriptor = field.type
            val isWide = descriptor == "J" || descriptor == "D"
            when (field.toString()) {
                titleField.toString() -> move(slot, titleParam, ARTICLE_STRING_DESCRIPTOR)
                summaryField.toString() -> move(slot, summaryParam, ARTICLE_STRING_DESCRIPTOR)
                postTextField.toString() -> {
                    move(1, postTextParam, ARTICLE_OBJECT_DESCRIPTOR)
                    checkCast(1, descriptor)
                    move(slot, 1, descriptor)
                }
                blocksField.toString() -> {
                    move(1, blocksParam, ARTICLE_OBJECT_DESCRIPTOR)
                    checkCast(1, descriptor)
                    move(slot, 1, descriptor)
                }
                else -> {
                    iget(1, 0, field)
                    move(slot, 1, descriptor)
                }
            }
            slot += if (isWide) 2 else 1
        }

        newInstance(rangeStart, contentClass.type)
        val invokeRegs = (rangeStart until slot).toList().toIntArray()
        invokeDirect(contentCtor, *invokeRegs)
        returnObject(rangeStart)
    }
}

private fun resolveArticleReaderComposable(
    contentDescriptor: String,
    summaryDescriptor: String,
): MutableMethod {
    val matches =
        Fingerprint(
            definingClass = ARTICLE_PACKAGE,
            returnType = "V",
            custom = { method, _ ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
                val params = method.parameterTypes.map(CharSequence::toString)
                params.contains(contentDescriptor) &&
                    params.contains(summaryDescriptor) &&
                    params.contains(ARTICLE_MODIFIER_DESCRIPTOR) &&
                    params.contains(ARTICLE_COMPOSER_DESCRIPTOR)
            },
        ).scopedMatchAllOrNull().orEmpty()
    return requireExactlyOne("NewX article reader composable", matches).method
}

private fun hookArticleReaderComposable(
    method: MutableMethod,
    contentDescriptor: String,
    summaryDescriptor: String,
) {
    val params = method.parameterTypes.map(CharSequence::toString)
    val contentParamIndex = requireExactlyOne(
        "NewX article reader ArticleContent parameter",
        params.withIndex().filter { it.value == contentDescriptor },
    ).index
    val summaryParamIndex = requireExactlyOne(
        "NewX article reader ArticleSummary parameter",
        params.withIndex().filter { it.value == summaryDescriptor },
    ).index

    val instructions = method.instructions.toList()
    val startRestartIndex = requireExactlyOne(
        "NewX article reader startRestartGroup call",
        instructions.withIndex().filter { (index, instruction) ->
            if (index > 40) return@filter false
            if (instruction.opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)) return@filter false
            val ref = instruction.getReference<MethodReference>() ?: return@filter false
            ref.definingClass.startsWith("Landroidx/compose/runtime/") &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                ref.returnType == ref.definingClass
        },
    ).index

    val hookIndex =
        if (instructions.getOrNull(startRestartIndex + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
            startRestartIndex + 2
        } else {
            startRestartIndex + 1
        }

    val contentReg = method.articleParameterRegister(contentParamIndex)
    val summaryReg = method.articleParameterRegister(summaryParamIndex)

    method.insertHook(index = hookIndex, relocateBranchTargets = true) {
        val contentScratch = scratchRegister(RegisterLimit.FOUR_BIT)
        val summaryScratch = scratchRegister(RegisterLimit.FOUR_BIT)

        move(contentScratch, contentReg, ARTICLE_OBJECT_DESCRIPTOR)
        move(summaryScratch, summaryReg, ARTICLE_OBJECT_DESCRIPTOR)
        invokeStatic(
            methodReference(
                "$ARTICLE_TRANSLATOR_DESCRIPTOR->translateArticleSummary(" +
                    "$ARTICLE_OBJECT_DESCRIPTOR$ARTICLE_OBJECT_DESCRIPTOR)$ARTICLE_OBJECT_DESCRIPTOR",
            ),
            contentScratch,
            summaryScratch,
        )
        moveResult(summaryScratch, ARTICLE_OBJECT_DESCRIPTOR)
        checkCast(summaryScratch, summaryDescriptor)
        move(summaryReg, summaryScratch, summaryDescriptor)

        move(contentScratch, contentReg, ARTICLE_OBJECT_DESCRIPTOR)
        invokeStatic(
            methodReference(
                "$ARTICLE_TRANSLATOR_DESCRIPTOR->translateArticleContent(" +
                    "$ARTICLE_OBJECT_DESCRIPTOR)$ARTICLE_OBJECT_DESCRIPTOR",
            ),
            contentScratch,
        )
        moveResult(contentScratch, ARTICLE_OBJECT_DESCRIPTOR)
        checkCast(contentScratch, contentDescriptor)
        move(contentReg, contentScratch, contentDescriptor)
    }
}

private val MOVE_OPCODES =
    setOf(
        Opcode.MOVE,
        Opcode.MOVE_FROM16,
        Opcode.MOVE_16,
        Opcode.MOVE_WIDE,
        Opcode.MOVE_WIDE_FROM16,
        Opcode.MOVE_WIDE_16,
        Opcode.MOVE_OBJECT,
        Opcode.MOVE_OBJECT_FROM16,
        Opcode.MOVE_OBJECT_16,
    )

internal fun resolveConstructorParameterFields(
    constructor: Method,
    ownerDescriptor: String,
): List<FieldReference> {
    val impl = constructor.implementation
        ?: throw PatchException("Constructor has no implementation: $constructor")
    val instructions = impl.instructions.toList()
    val p0 = impl.registerCount - (1 + constructor.parameterTypes.sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    })
    val regOwner = mutableMapOf<Int, Int>()
    var reg = p0 + 1
    constructor.parameterTypes.forEachIndexed { paramIndex, type ->
        regOwner[reg] = paramIndex
        reg += if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }

    val fieldsByParam = Array(constructor.parameterTypes.size) { mutableListOf<FieldReference>() }
    for (instruction in instructions) {
        when {
            instruction.opcode in MOVE_OPCODES -> {
                val two = instruction as TwoRegisterInstruction
                val owner = regOwner[two.registerB]
                if (owner != null) {
                    regOwner[two.registerA] = owner
                } else {
                    regOwner.remove(two.registerA)
                }
            }
            instruction.opcode in FIELD_WRITE_OPCODES -> {
                val field = instruction.getReference<FieldReference>()
                val two = instruction as? TwoRegisterInstruction
                if (field != null && two != null && field.definingClass == ownerDescriptor) {
                    val owner = regOwner[two.registerA]
                    if (owner != null) {
                        fieldsByParam[owner] += field
                    }
                }
            }
            instruction is OneRegisterInstruction && instruction.opcode.setsRegister() -> {
                regOwner.remove(instruction.registerA)
            }
        }
    }

    return fieldsByParam.mapIndexed { paramIndex, candidates ->
        requireExactlyOne(
            "Constructor parameter #$paramIndex field in $constructor",
            candidates.distinctBy { it.toString() },
        )
    }
}

private fun MutableMethod.withWideLocals(owner: MutableClass, locals: Int): MutableMethod {
    val impl = implementation
        ?: throw PatchException("NewX article bridge has no implementation: $this")
    val currentLocals = impl.registerCount - numberOfParameterRegisters
    if (currentLocals >= locals) return this
    return cloneMutable(additionalRegisters = locals - currentLocals).also { clone ->
        owner.methods.remove(this)
        owner.methods.add(clone)
    }
}

private fun MutableMethod.articleParameterRegister(parameterIndex: Int): Int {
    val parameterStart = p0Register + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return parameterStart + parameterTypes.take(parameterIndex).sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }
}
