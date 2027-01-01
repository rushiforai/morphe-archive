package app.mmukhil.patches.reddit.swipe

import app.mmukhil.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.mmukhil.patches.shared.addField
import app.mmukhil.patches.shared.addStaticMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val STRING_CLASS = "Ljava/lang/String;"

/**
 * The next post is already created off screen while a post is shown, but its comments wait until it is visible.
 *
 * When a post is shown, the next post is allowed to load its comments too. It is the same request
 * that is otherwise made after swiping, so every post still loads its comments once.
 */
@Suppress("unused")
val preloadNextCommentsPatch = patch(
    name = "Preload comments of the next post",
    description = "Loads the comments of the next post in advance, so they show right away when swiping to it.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        fun Instruction.method() = (this as ReferenceInstruction).reference as MethodReference
        fun Instruction.field() = (this as ReferenceInstruction).reference as FieldReference
        fun Method.code() = implementation!!.instructions

        // region Remember which post comes next.

        // Comments of a post. Whether it is visible is a Compose state, so changes of it are noticed.
        val isVisibleMethod = CommentsReadyToLoadFingerprint.instructionMatches[0].instruction.method()
        val screenModelClass = classDefBy(isVisibleMethod.definingClass)
        val getStateMethod = screenModelClass.methods.single {
            it.name == isVisibleMethod.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }.code().first {
            it.opcode == Opcode.INVOKE_VIRTUAL && it.method().name == "getValue"
        }.method()
        val stateType = getStateMethod.definingClass
        val setStateMethod = classDefBy(stateType).methods.single { it.name == "setValue" }
        val createStateMethod = screenModelClass.methods.single { it.name == "<init>" }.code().first {
            it.opcode == Opcode.INVOKE_STATIC &&
                    it.method().definingClass.startsWith("Landroidx/compose/runtime/") &&
                    it.method().parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
        }.method()

        val commentsClass = mutableClassDefBy(COMMENTS_CLASS)
        val nextPostField = commentsClass.addField(
            "nextPost", stateType, AccessFlags.STATIC.value or AccessFlags.FINAL.value
        )
        if (commentsClass.methods.any { it.name == "<clinit>" }) {
            throw PatchException("The comments of a post already have a static initializer")
        }
        commentsClass.addStaticMethod(
            "<clinit>", emptyList(), "V", 1,
            """
                const/4 v0, 0x0
                invoke-static { v0 }, $createStateMethod
                move-result-object v0
                check-cast v0, $stateType
                sput-object v0, $nextPostField
                return-void
            """,
            AccessFlags.CONSTRUCTOR.value
        )

        // Ids can come with or without the prefix of posts.
        val getPostNameMethod = commentsClass.addStaticMethod(
            "getPostName", listOf(STRING_CLASS), STRING_CLASS, 2,
            """
                const-string v0, "t3_"
                invoke-virtual { p0, v0 }, $STRING_CLASS->startsWith($STRING_CLASS)Z
                move-result v1
                if-nez v1, :has_prefix
                invoke-virtual { v0, p0 }, $STRING_CLASS->concat($STRING_CLASS)$STRING_CLASS
                move-result-object p0
                :has_prefix
                return-object p0
            """
        )

        // endregion

        // region Load comments if the post is visible or comes next.

        val postIdField = CommentsParamsToStringFingerprint.instructionMatches[1].instruction.field()
        val paramsField = commentsClass.fields.single { it.type == postIdField.definingClass }

        val canLoadMethod = commentsClass.addStaticMethod(
            "canLoad", listOf(COMMENTS_CLASS), "Z", 2,
            """
                invoke-virtual { p0 }, $isVisibleMethod
                move-result v0
                if-nez v0, :result
                sget-object v1, $nextPostField
                invoke-virtual { v1 }, $getStateMethod
                move-result-object v1
                if-eqz v1, :result
                iget-object p0, p0, $paramsField
                iget-object p0, p0, $postIdField
                invoke-static { p0 }, $getPostNameMethod
                move-result-object p0
                invoke-virtual { v1, p0 }, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
                move-result v0
                :result
                return v0
            """
        )

        // Checked before the steps that have to finish first, and before loading.
        listOf(CommentsReadyToLoadFingerprint, CommentsLoadFingerprint).forEach {
            val match = it.instructionMatches[0]
            val register = match.getInstruction<FiveRegisterInstruction>().registerC
            it.method.replaceInstruction(match.index, "invoke-static { v$register }, $canLoadMethod")
        }

        // endregion

        // region Update the next post when the shown post or the posts change.

        val selectedMatches = PagerPostSelectedFingerprint.instructionMatches
        val shownPostIdField = selectedMatches[0].instruction.field()
        val screenType = shownPostIdField.definingClass
        val getPostsMethod = selectedMatches[1].instruction.method()
        val getPostMethod = selectedMatches[2].instruction.method()
        val listPostIdField = selectedMatches[3].instruction.field()

        val postsType = getPostMethod.definingClass
        val postsClass = classDefBy(postsType)
        val getCountMethod = postsClass.methods.single { it.name == "getCount" }
        val findPostMethod = postsClass.methods.single {
            it.returnType == "I" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING_CLASS, STRING_CLASS)
        }
        if (getPostsMethod.returnType != postsType || listPostIdField.definingClass != getPostMethod.returnType) {
            throw PatchException("Unexpected code for the shown post")
        }

        val postShownMethod = commentsClass.addStaticMethod(
            "postShown", listOf(screenType, "I"), "V", 2,
            """
                invoke-virtual { p0 }, $getPostsMethod
                move-result-object v0
                add-int/lit8 p1, p1, 0x1
                invoke-interface { v0 }, $getCountMethod
                move-result v1
                if-ge p1, v1, :no_next_post
                invoke-interface { v0, p1 }, $getPostMethod
                move-result-object v0
                iget-object v0, v0, $listPostIdField
                if-eqz v0, :no_next_post
                invoke-static { v0 }, $getPostNameMethod
                move-result-object v0
                sget-object v1, $nextPostField
                invoke-virtual { v1, v0 }, $setStateMethod
                :no_next_post
                return-void
            """
        )

        // Not before the first field, because "Volume key navigation" of Morphe looks for it at the start.
        PagerPostSelectedFingerprint.method.addInstructions(
            selectedMatches[0].index + 1,
            "invoke-static { p0, p1 }, $postShownMethod"
        )

        // The posts can arrive after the first post is shown, and more are added while swiping.
        val postsChangedMethod = commentsClass.addStaticMethod(
            "postsChanged", listOf(screenType), "V", 3,
            """
                iget-object v0, p0, $shownPostIdField
                if-eqz v0, :not_shown
                invoke-virtual { p0 }, $getPostsMethod
                move-result-object v1
                const/4 v2, 0x0
                invoke-interface { v1, v0, v2 }, $findPostMethod
                move-result v0
                if-ltz v0, :not_shown
                invoke-static { p0, v0 }, $postShownMethod
                :not_shown
                return-void
            """
        )

        PagerPostsChangedFingerprint.let {
            val (screenMatch, setPostsMatch) = it.instructionMatches
            val screenRegister = screenMatch.getInstruction<TwoRegisterInstruction>().registerB

            it.method.addInstructions(
                setPostsMatch.index + 1,
                "invoke-static { v$screenRegister }, $postsChangedMethod"
            )
        }

        // endregion
    }
}
