package app.tweakbox.patches.reddit.signedout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.findFreeRegister
import app.tweakbox.patches.reddit.network.enableInterceptor
import app.tweakbox.patches.reddit.network.redditNetworkPatch
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val SESSION_EXT = "Lapp/tweakbox/extension/reddit/SignedOutSession;"
private const val ENTRY = "Lapp/tweakbox/extension/reddit/SignedOutEntry;"

private const val MATURE_CLASSIFICATION =
    "Lcom/reddit/agegating/domain/model/v2/MatureContentClassification;"

private object SignedOutResources

@Suppress("unused")
val signedOutViewPatch = patch(
    name = "View posts signed out",
    description = "Loads eligible mature posts, communities and profiles from Reddit's public signed-out view, view only and inside their normal screens, and hides the mature banner.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch, redditNetworkPatch)

    execute {
        checkNotNull(SignedOutResources::class.java.getResourceAsStream("/reddit/signedout/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
            }
        }

        wireNetworkAndCache()
        wirePostDetailLifecycle()
        wireCommunityScreen()
        ProfileDetailsInitFingerprint.match().method.addInstruction(
            1, "invoke-static {p0, p1}, Lapp/tweakbox/extension/reddit/SignedOutProfile;->created(Ljava/lang/Object;Landroid/os/Bundle;)V",
        )
        wireSessionAndLinks()
        wireMatureBanner()
        wireReplyBar()
    }
}

private fun wireNetworkAndCache() {
    // 1. The shared network patch installs the interceptor on every client. This switches it on.
    enableInterceptor("signedOutInstalled")

    // 3. Skip the Room cache write for a post shown signed out, so the signed-in feed stays untouched.
    val updateCacheMatch = UpdateCachedLinkFingerprint.match()
    val rightType = ((updateCacheMatch.instructionMatches[2].instruction as ReferenceInstruction).reference as TypeReference).type
    updateCacheMatch.method.addInstructions(
        0,
        """
            move-object/from16 v0, p1
            invoke-static {v0}, $SESSION_EXT->skipsCache(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :host_cache_write
            new-instance v0, $rightType
            const/4 v1, 0x0
            invoke-direct {v0, v1}, $rightType-><init>(Ljava/lang/Object;)V
            return-object v0
            :host_cache_write
        """.trimIndent(),
    )
}

private fun wirePostDetailLifecycle() {
    val initMethod = PostDetailPagerInitFingerprint.match().method
    val superInitIndex = initMethod.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT }
    check(superInitIndex >= 0) { "Missing super.<init>(Bundle) in $POST_DETAIL_PAGER_SCREEN" }
    initMethod.addInstruction(
        superInitIndex + 1,
        "invoke-static {p0}, $SESSION_EXT->onScreenCreated(Ljava/lang/Object;)V",
    )

    // Hook attach at index 0 before R8 reuses p0 for a view-tag constant near return-void.
    PostDetailPagerAttachFingerprint.match().method.addInstruction(
        0,
        "invoke-static {p0, p1}, $SESSION_EXT->onScreenAttached(Ljava/lang/Object;Landroid/view/View;)V",
    )

    PostDetailPagerDetachFingerprint.match().method.addInstruction(
        0,
        "invoke-static {p0, p1}, $SESSION_EXT->onScreenDetached(Ljava/lang/Object;Landroid/view/View;)V",
    )
}

private fun wireSessionAndLinks() {
    replaceSignedOutBridge(ENTRY, "isLinkPromoted", locals = 1) {
        """
            check-cast p0, $LINK
            invoke-virtual {p0}, $LINK->getPromoted()Z
            move-result v0
            return v0
        """
    }
    replaceSignedOutBridge(ENTRY, "linkId", locals = 1) {
        """
            check-cast p0, $LINK
            invoke-virtual {p0}, $LINK->getId()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """
    }
}

/** Reports a readable mature post as not mature, so Post Detail does not cover it with its banner. */
private fun wireMatureBanner() {
    val classification = PostDetailMatureInputFingerprint.match()
    val args = PostDetailScreenArgumentsFingerprint.match().classDef
    val argsField = classification.classDef.fields.single { it.type == args.type }
    val linkField = args.fields.single { it.type == LINK }
    // Another class reads these, and ART refuses that for a private field only once it runs.
    listOf(argsField, linkField).forEach {
        check(AccessFlags.PUBLIC.isSet(it.accessFlags)) { "$it is not public" }
    }
    replaceSignedOutBridge(SESSION_EXT, "classifierLink", locals = 1) {
        """
            check-cast p0, ${argsField.definingClass}
            iget-object v0, p0, $argsField
            iget-object v0, v0, $linkField
            return-object v0
        """
    }

    val mature = classification.instructionMatches[1]
    val register = (mature.instruction as OneRegisterInstruction).registerA
    val scratch = classification.method.findFreeRegister(mature.index + 1)
    classification.method.addInstructions(
        mature.index + 1,
        """
            invoke-static/range {p0 .. p0}, $SESSION_EXT->hidesMatureBanner(Ljava/lang/Object;)Z
            move-result v$scratch
            if-eqz v$scratch, :tweakbox_mature_classified
            sget-object v$register, $MATURE_CLASSIFICATION->NOT_MATURE:$MATURE_CLASSIFICATION
            :tweakbox_mature_classified
            nop
        """.trimIndent(),
    )
}

/** Disables the reply bar of a post shown signed out, through the state Reddit uses for promoted posts. */
private fun wireReplyBar() {
    val uiState = CommentComposerUiStateFingerprint.match().classDef.type
    val paramsType = CommentComposerParamsFingerprint.match().classDef.type
    val paramsField = Fingerprint(definingClass = COMMENT_COMPOSER_VIEW_MODEL, name = "<init>")
        .classDef.fields.single { it.type == paramsType }
    check(AccessFlags.PUBLIC.isSet(paramsField.accessFlags)) { "$paramsField is not public" }
    replaceSignedOutBridge(SESSION_EXT, "replyBarParams", locals = 1) {
        """
            check-cast p0, $COMMENT_COMPOSER_VIEW_MODEL
            iget-object v0, p0, $paramsField
            return-object v0
        """
    }

    val build = Fingerprint(
        filters = listOf(
            checkCast(COMMENT_COMPOSER_VIEW_MODEL),
            methodCall(definingClass = uiState, name = "<init>"),
        ),
    ).match()
    val viewModel = build.method.instructions[build.instructionMatches[0].index - 1]
    check(viewModel.opcode == Opcode.IGET_OBJECT) { "Reply bar view model is not read from a field" }
    val construct = build.instructionMatches[1]
    val state = (construct.instruction as RegisterRangeInstruction).startRegister
    // Constructor order: this, isLocked, showSpeedReadForLocked, promotedComposerDisabled, ..., label.
    val disabled = state + 3
    val label = state + 9
    val scratch = build.method.findFreeRegister(construct.index)
    build.method.addInstructions(
        construct.index,
        """
            move-object/from16 v$scratch, p0
            iget-object v$scratch, v$scratch, ${(viewModel as ReferenceInstruction).reference}
            invoke-static/range {v$scratch .. v$scratch}, $SESSION_EXT->replyBarNotice(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v$scratch
            if-eqz v$scratch, :tweakbox_reply_bar_ready
            move-object/from16 v$label, v$scratch
            const/16 v$disabled, 0x1
            :tweakbox_reply_bar_ready
            nop
        """.trimIndent(),
    )
}

internal fun replaceSignedOutBridge(
    owner: String,
    name: String,
    locals: Int,
    smali: () -> String,
) {
    val match = Fingerprint(definingClass = owner, name = name).match()
    val original = match.method
    val replacement = MutableMethod(
        ImmutableMethod(
            owner,
            name,
            original.parameters,
            original.returnType,
            original.accessFlags,
            original.annotations,
            original.hiddenApiRestrictions,
            MutableMethodImplementation(locals + original.parameters.sumOf { if (it.type == "J" || it.type == "D") 2 else 1 }),
        ),
    )
    replacement.addInstructions(0, smali())
    match.classDef.methods.remove(original)
    match.classDef.methods.add(replacement)
}
