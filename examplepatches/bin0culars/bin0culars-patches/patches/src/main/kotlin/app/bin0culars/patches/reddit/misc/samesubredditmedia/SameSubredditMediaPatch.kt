package app.bin0culars.patches.reddit.misc.samesubredditmedia

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.MEDIA_VIEWER
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/SameSubredditMediaPatch;"

private fun inferredPdpGetterSmali(hasInferredPdp: Boolean): String? =
    if (hasInferredPdp) {
        """
        invoke-virtual/range { p2 .. p2 }, Lcom/reddit/domain/model/media/MediaContext;->getInferredPdpListingType()Lcom/reddit/listing/common/ListingType;
        move-result-object v11
        """.trimIndent()
    } else {
        null
    }

private fun relabelSmali(constructorParams: List<String>): String {
    val hasPodcast = constructorParams.size >= 9
    val hasInferredPdp = constructorParams.size == 10
    val podcastGetter =
        if (hasPodcast) {
            """
            invoke-virtual/range { p2 .. p2 }, Lcom/reddit/domain/model/media/MediaContext;->isPodcastFeedEntry()Z
            move-result v8
            """.trimIndent()
        } else {
            null
        }

    val crossPostReg = if (hasPodcast) "v9" else "v8"
    val markReadReg = if (hasPodcast) "v10" else "v9"
    val lastReg = if (hasInferredPdp) "v11" else markReadReg
    val descriptor = "(${constructorParams.joinToString("")})V"

    val parts =
        listOfNotNull(
            """
            invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->shouldRelabel(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :keep
            invoke-virtual/range { p2 .. p2 }, Lcom/reddit/domain/model/media/MediaContext;->getSeedSubredditIds()Ljava/util/List;
            move-result-object v2
            sget-object v3, Lcom/reddit/listing/common/ListingType;->SUBREDDIT:Lcom/reddit/listing/common/ListingType;
            invoke-virtual/range { p2 .. p2 }, Lcom/reddit/domain/model/media/MediaContext;->getLinkKindWithId()Ljava/lang/String;
            move-result-object v4
            invoke-virtual/range { p2 .. p2 }, Lcom/reddit/domain/model/media/MediaContext;->getOnboardingCategories()Ljava/util/List;
            move-result-object v5
            invoke-virtual/range { p2 .. p2 }, Lcom/reddit/domain/model/media/MediaContext;->isImage()Z
            move-result v6
            invoke-virtual/range { p2 .. p2 }, Lcom/reddit/domain/model/media/MediaContext;->isArticleLink()Z
            move-result v7
            """.trimIndent(),
            podcastGetter,
            """
            invoke-virtual/range { p2 .. p2 }, Lcom/reddit/domain/model/media/MediaContext;->getCrossPostSeedId()Ljava/lang/String;
            move-result-object $crossPostReg
            invoke-virtual/range { p2 .. p2 }, Lcom/reddit/domain/model/media/MediaContext;->getMarkArticleAsRead()Z
            move-result $markReadReg
            """.trimIndent(),
            inferredPdpGetterSmali(hasInferredPdp),
            """
            new-instance v1, Lcom/reddit/domain/model/media/MediaContext;
            invoke-direct/range { v1 .. $lastReg }, Lcom/reddit/domain/model/media/MediaContext;-><init>$descriptor
            move-object/16 p2, v1
            :keep
            nop
            """.trimIndent(),
        )

    return parts.joinToString("\n")
}

private fun fillBridge(name: String, smali: String) {
    Fingerprint(definingClass = EXTENSION_CLASS, name = name).method.addInstructions(0, smali)
}

@Suppress("unused")
val sameSubredditMediaPatch =
    patch(
        name = "Same-subreddit full-screen media",
        description = "Lets full-screen videos and images show only posts from the subreddit you opened. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.MEDIA)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "fullscreen_same_subreddit",
                    section = BinocularsModsSection.MEDIA,
                    title = "Keep full-screen media in one subreddit",
                    summary = "When you swipe through full-screen videos and images, only show posts from the subreddit of the post you opened. In small subreddits the list may end sooner.",
                    aiHint = "Stop swiping into unrelated recommendations from other communities in the media viewer",
                    default = false,
                    group = MEDIA_VIEWER,
                ),
            )

            val mediaContextClass = classDefByOrNull("Lcom/reddit/domain/model/media/MediaContext;")
                ?: throw PatchException("Could not find class Lcom/reddit/domain/model/media/MediaContext;")

            val expectedConstructorParams8 = listOf(
                "Ljava/util/List;",
                "Lcom/reddit/listing/common/ListingType;",
                "Ljava/lang/String;",
                "Ljava/util/List;",
                "Z",
                "Z",
                "Ljava/lang/String;",
                "Z",
            )
            val expectedConstructorParams9 = listOf(
                "Ljava/util/List;",
                "Lcom/reddit/listing/common/ListingType;",
                "Ljava/lang/String;",
                "Ljava/util/List;",
                "Z",
                "Z",
                "Z",
                "Ljava/lang/String;",
                "Z",
            )

            val expectedConstructorParams10 = expectedConstructorParams9 + "Lcom/reddit/listing/common/ListingType;"

            val matchedConstructorParams = listOf(
                expectedConstructorParams10,
                expectedConstructorParams9,
                expectedConstructorParams8,
            ).firstOrNull { expected ->
                mediaContextClass.methods.any { method ->
                    method.name == "<init>" &&
                        method.returnType == "V" &&
                        method.parameterTypes.map { it.toString() } == expected
                }
            } ?: throw PatchException("MediaContext has no supported constructor")

            val requiredMethods = listOf(
                "getLinkKindWithId",
                "getOnboardingCategories",
                "isImage",
                "isArticleLink",
                "getCrossPostSeedId",
                "getMarkArticleAsRead",
            ) +
                (if (matchedConstructorParams.size >= 9) listOf("isPodcastFeedEntry") else emptyList()) +
                (if (matchedConstructorParams.size == 10) listOf("getInferredPdpListingType") else emptyList())

            for (methodName in requiredMethods) {
                if (mediaContextClass.methods.none { it.name == methodName }) {
                    throw PatchException("MediaContext missing required method: $methodName")
                }
            }

            val targetFingerprints = listOf(
                RecommendedMediaRequestFingerprint,
                RecommendedVideosRequestFingerprint,
            )

            val relabelSmali = relabelSmali(matchedConstructorParams)

            for (fingerprint in targetFingerprints) {
                val method = fingerprint.method
                val listingIndex = fingerprint.instructionMatches.last().index
                val listingInstruction = method.getInstruction(listingIndex)
                val rangeInstruction = listingInstruction as? RegisterRangeInstruction
                    ?: throw PatchException("Listing constructor in ${method.name} is not a RegisterRangeInstruction")
                val listingRef = (listingInstruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: throw PatchException("Listing constructor in ${method.name} has no MethodReference")
                val regs = listingInstruction.registersUsed
                if (regs.size < 3 || regs[2] != regs[1] + 1) {
                    throw PatchException("Unexpected Listing constructor registers in ${method.name}: $regs")
                }
                val postsRegister = regs[1]
                val afterRegister = regs[2]
                val firstRegister = rangeInstruction.startRegister
                val lastRegister = firstRegister + rangeInstruction.registerCount - 1

                // Replace in place so any branch label on the Listing constructor runs endIfNoneMatch first.
                method.replaceInstruction(
                    listingIndex,
                    "invoke-static/range { v$postsRegister .. v$afterRegister }, " +
                        "$EXTENSION_CLASS->endIfNoneMatch(Ljava/util/List;Ljava/lang/String;)Ljava/lang/String;",
                )
                method.addInstructions(
                    listingIndex + 1,
                    """
                        move-result-object v$afterRegister
                        invoke-direct/range { v$firstRegister .. v$lastRegister }, $listingRef
                    """.trimIndent(),
                )

                val instructions = method.instructions.toList()
                val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                if (returnIndex == -1) {
                    throw PatchException("Could not find RETURN_OBJECT instruction in ${method.name}")
                }
                val returnInstruction = instructions[returnIndex] as? OneRegisterInstruction
                    ?: throw PatchException("RETURN_OBJECT instruction in ${method.name} is not a OneRegisterInstruction")
                val returnRegister = returnInstruction.registerA

                method.addInstructions(
                    returnIndex,
                    "invoke-static/range { v$returnRegister .. v$returnRegister }, $EXTENSION_CLASS->filterResults(Ljava/lang/Object;)V",
                )

                method.addInstructionsWithLabels(0, relabelSmali)
            }

            fillBridge(
                "seedsOf",
                """
                    check-cast p0, Lcom/reddit/domain/model/media/MediaContext;
                    invoke-virtual {p0}, Lcom/reddit/domain/model/media/MediaContext;->getSeedSubredditIds()Ljava/util/List;
                    move-result-object p0
                    return-object p0
                """.trimIndent(),
            )

            fillBridge(
                "listingTypeOf",
                """
                    check-cast p0, Lcom/reddit/domain/model/media/MediaContext;
                    invoke-virtual {p0}, Lcom/reddit/domain/model/media/MediaContext;->getListingType()Lcom/reddit/listing/common/ListingType;
                    move-result-object p0
                    return-object p0
                """.trimIndent(),
            )

            fillBridge(
                "childrenOf",
                """
                    check-cast p0, Lcom/reddit/domain/model/listing/Listing;
                    invoke-virtual {p0}, Lcom/reddit/domain/model/listing/Listing;->getChildren()Ljava/util/List;
                    move-result-object p0
                    return-object p0
                """.trimIndent(),
            )

            fillBridge(
                "subredditIdOf",
                """
                    check-cast p0, Lcom/reddit/domain/model/Link;
                    invoke-virtual {p0}, Lcom/reddit/domain/model/Link;->getSubredditId()Ljava/lang/String;
                    move-result-object p0
                    return-object p0
                """.trimIndent(),
            )
        }
    }
