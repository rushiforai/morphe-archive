/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.ultra

import app.mix.patches.reddit.sync.cosmetics.removalMetadataPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.StringComparisonType

val restoreCommentPatch = patch(
    name = "Fix Restore comment",
    description = "Fixes the \"Restore Comment\" feature (requires Sync Ultra) by fetching from an alternative API. Also includes UI changes to make this feature more accessible."
) {
    compatibleWith(COMPATIBILITY_SYNC)

    dependsOn(syncUltraPatch, removalMetadataPatch)

    execute {
        replaceStrings(
            string("https://api.pushshift.io/reddit/comment/search/", StringComparisonType.EQUALS) to
                "https://arctic-shift.photon-reddit.com/api/comments/ids"
        )
        installOkHttpInterceptor(RESTORE_INTERCEPTOR)
        val refs = resolveRestoreRefs()
        installRestoreProfileClick(refs)
        installRestoreProfileSwipe(refs)
        installRestoreProfileIcon(refs)
        installRestoreSwipeIcon(refs)
        installFailedRestoreText()
        installRestoreMenuItem(refs)
    }
}

private const val RESTORE_INTERCEPTOR = "Lapp/mix/extension/syncforreddit/restore/RestoreCommentInterceptor;"
private const val REMOVAL_CLASS = "Lapp/mix/extension/syncforreddit/restore/RemovalIndicator;"
private const val RESTORABLE = "$REMOVAL_CLASS->restorable(Ljava/lang/String;Ljava/lang/String;)Z"

// Sync's own "Restore comment" menu item also gates on the author only.
private fun installRestoreMenuItem(refs: RestoreRefs) {
    CommentMoreMenuFingerprint.method.apply {
        val removed = indexOfFirstInstructionOrThrow {
            getReference<StringReference>()?.string == "[removed]"
        }
        val check = indexOfFirstInstructionOrThrow(removed) {
            getReference<MethodReference>()?.name == "equalsAnyIgnoreCase"
        }
        val result = getInstruction<OneRegisterInstruction>(check + 1).registerA
        val commentField = (check downTo 0).firstNotNullOf { index ->
            getInstruction(index).getReference<FieldReference>()
                ?.takeIf { it.type == refs.commentClassType }
        }

        addInstructions(
            check + 2,
            """
                iget-object t0, p0, $commentField
                invoke-virtual {t0}, ${refs.idGetter}
                move-result-object t0
                invoke-static {t0, v$result}, $REMOVAL_CLASS->restorable(Ljava/lang/String;Z)Z
                move-result v$result
            """.trimIndent(),
        )
    }
}

/** Native method and field descriptors shared by the profile and swipe hooks. */
private data class RestoreRefs(
    val commentClassType: String,
    val holderGetter: String,
    val authorGetter: String,
    val idGetter: String,
    val holderType: String,
    val restoreRequestType: String,
    val swipeType: String,
    val queueMethod: String,
    val restoreIcon: String,
    val profileIcon: String,
    val settingsType: String,
    val settingsGetter: String
)

/** Resolves native holder, request and settings methods before any of the hooks modify them. */
private fun resolveRestoreRefs(): RestoreRefs {
    val commentClassType = CommentHolderBindFingerprint.method.parameters.first().type
    val profileClickReferences = CommentHolderOnProfileClickedFingerprint.method.instructions
        .mapNotNull { it.getReference<MethodReference>() }
    val holderGetter = profileClickReferences.single {
        it.parameterTypes.isEmpty() && it.returnType == commentClassType
    }
    val authorGetter = profileClickReferences.single {
        it.definingClass == commentClassType && it.parameterTypes.isEmpty()
                && it.returnType == "Ljava/lang/String;"
    }
    val idGetter = classDefBy { it.sourceFile == "AutoValue_Post.java" }.methods.single {
        it.returnType == "Landroid/content/ContentValues;" && it.parameters.isEmpty()
    }.implementation!!.instructions.toList().let { instructions ->
        val id = instructions.indexOfFirst { it.getReference<StringReference>()?.string == "_id" }
        (id downTo 0).firstNotNullOf { index ->
            instructions[index].getReference<MethodReference>()
                ?.takeIf { it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }
        }.let { "$commentClassType->${it.name}()Ljava/lang/String;" }
    }
    val holderType = holderGetter.definingClass
    val restoreRequestType = RestoreCommentParseNetworkResponseFingerprint.method.definingClass
    val swipeType = CommentSwipeActionDrawFingerprint.method.definingClass
    val queueMethod = classDefBy { it.sourceFile == "OAuthRequestManager.java" }.methods.single {
        it.parameters.size == 1 && it.parameters.first().type == "Lcom/android/volley/Request;"
                && it.returnType == "V"
    }
    val restoreIcon = "0x%08x".format(resourceId(ResourceType.DRAWABLE, "outline_restore_24"))
    val profileIcon = "0x%08x".format(resourceId(ResourceType.DRAWABLE, "outline_account_circle_24"))
    val settingsType = "Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton\$Settings;"
    val settingsGetter = classDefBy {
        it.type == "Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton;"
    }.methods.single {
        it.returnType == settingsType && it.parameters.isEmpty()
                && AccessFlags.STATIC.isSet(it.accessFlags)
    }
    return RestoreRefs(commentClassType, holderGetter.toString(), authorGetter.toString(), idGetter, holderType, restoreRequestType, swipeType, queueMethod.toString(), restoreIcon, profileIcon, settingsType, settingsGetter.toString())
}

private fun installRestoreProfileClick(refs: RestoreRefs) {
    // replace Profile action bar item with Restore Comment for deleted comments
    CommentHolderOnProfileClickedFingerprint.method.apply {
        val original = getInstruction(0)
        addInstructions(0,
        """
            invoke-virtual {p0}, ${refs.holderGetter}
            move-result-object t0

            invoke-virtual {t0}, ${refs.authorGetter}
            move-result-object t1
            invoke-virtual {t0}, ${refs.idGetter}
            move-result-object t0

            invoke-static {t0, t1}, $RESTORABLE
            move-result t0
            if-eqz t0, :not_removed

            invoke-virtual {p0}, ${refs.holderGetter}
            move-result-object t0
            new-instance t1, ${refs.restoreRequestType}
            invoke-direct {t1, t0}, ${refs.restoreRequestType}-><init>(${refs.commentClassType})V
            invoke-static {t1}, ${refs.queueMethod}
            return-void

        """.trimIndent(), ExternalLabel("not_removed", original))
    }
}

private fun installRestoreProfileSwipe(refs: RestoreRefs) {
    // replace Profile swipe action with Restore Comment for deleted comments
    CommentSwipeActionProfileFingerprint.method.apply {
        val original = getInstruction(0)
        addInstructions(0,
        """
            const/4 t0, 0x4
            if-ne p2, t0, :not_profile_swipe

            invoke-virtual {p1}, ${refs.authorGetter}
            move-result-object t1
            invoke-virtual {p1}, ${refs.idGetter}
            move-result-object t0

            invoke-static {t0, t1}, $RESTORABLE
            move-result t0
            if-eqz t0, :not_profile_swipe

            new-instance t0, ${refs.restoreRequestType}
            invoke-direct {t0, p1}, ${refs.restoreRequestType}-><init>(${refs.commentClassType})V
            invoke-static {t0}, ${refs.queueMethod}
            return-void

        """.trimIndent(), ExternalLabel("not_profile_swipe", original))
    }
}

private fun installRestoreProfileIcon(refs: RestoreRefs) {
    // replace Profile action bar icon with Restore Comment icon for deleted comments
    CommentHolderTFingerprint.method.addInstructions(
        0,
        """
            invoke-virtual {p0}, ${refs.holderGetter}
            move-result-object t0

            invoke-virtual {t0}, ${refs.authorGetter}
            move-result-object t1
            invoke-virtual {t0}, ${refs.idGetter}
            move-result-object t0

            invoke-static {t0, t1}, $RESTORABLE
            move-result t0
            if-eqz t0, :not_deleted

            const t0, ${refs.restoreIcon}
            goto :set_icon

            :not_deleted
            const t0, ${refs.profileIcon}

            :set_icon
            iget-object t1, p0, Lcom/laurencedawson/reddit_sync/ui/viewholders/comments/CommentHolder;->mButtonProfile:Lcom/laurencedawson/reddit_sync/ui/views/buttons/ProfileButton;
            invoke-virtual {t1, t0}, Landroidx/appcompat/widget/AppCompatImageButton;->setImageResource(I)V
        """.trimIndent()
    )
}

private fun installRestoreSwipeIcon(refs: RestoreRefs) {
    // replace Profile swipe action icon with Restore Comment icon for deleted comments
    CommentSwipeActionDrawFingerprint.method.apply {
        val original = getInstruction(0)
        addInstructions(0,
        """
            move-object/from16 t0, p3
            instance-of t1, t0, ${refs.holderType}
            if-eqz t1, :skip_dynamic_icon

            check-cast t0, ${refs.holderType}
            invoke-virtual {t0}, ${refs.holderGetter}
            move-result-object t0

            invoke-virtual {t0}, ${refs.authorGetter}
            move-result-object t1
            invoke-virtual {t0}, ${refs.idGetter}
            move-result-object t0

            invoke-static {t0, t1}, $RESTORABLE
            move-result t0
            if-eqz t0, :not_deleted

            const t0, ${refs.restoreIcon}
            const t4, -0x3af3ec
            goto :update_icons

            :not_deleted
            const t0, ${refs.profileIcon}
            const t4, -0xbb7501

            :update_icons
            move-object/from16 t2, p0

            invoke-static {}, ${refs.settingsGetter}
            move-result-object t1
            iget t1, t1, ${refs.settingsType}->commentNavigationFirst:I
            const/4 t3, 0x4
            if-ne t1, t3, :check_second
            iget-object t1, t2, ${refs.swipeType}->d:Landroid/content/Context;
            invoke-virtual {t1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object t1
            invoke-virtual {t1, t0}, Landroid/content/res/Resources;->getDrawable(I)Landroid/graphics/drawable/Drawable;
            move-result-object t1
            invoke-virtual {t1}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;
            move-result-object t1
            const/4 t3, -0x1
            invoke-virtual {t1, t3}, Landroid/graphics/drawable/Drawable;->setTint(I)V
            iput-object t1, t2, ${refs.swipeType}->i:Landroid/graphics/drawable/Drawable;
            iput t4, t2, ${refs.swipeType}->l:I

            :check_second
            invoke-static {}, ${refs.settingsGetter}
            move-result-object t1
            iget t1, t1, ${refs.settingsType}->commentNavigationSecond:I
            const/4 t3, 0x4
            if-ne t1, t3, :check_third
            iget-object t1, t2, ${refs.swipeType}->d:Landroid/content/Context;
            invoke-virtual {t1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object t1
            invoke-virtual {t1, t0}, Landroid/content/res/Resources;->getDrawable(I)Landroid/graphics/drawable/Drawable;
            move-result-object t1
            invoke-virtual {t1}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;
            move-result-object t1
            const/4 t3, -0x1
            invoke-virtual {t1, t3}, Landroid/graphics/drawable/Drawable;->setTint(I)V
            iput-object t1, t2, ${refs.swipeType}->j:Landroid/graphics/drawable/Drawable;
            iput t4, t2, ${refs.swipeType}->m:I

            :check_third
            invoke-static {}, ${refs.settingsGetter}
            move-result-object t1
            iget t1, t1, ${refs.settingsType}->commentNavigationThird:I
            const/4 t3, 0x4
            if-ne t1, t3, :skip_dynamic_icon
            iget-object t1, t2, ${refs.swipeType}->d:Landroid/content/Context;
            invoke-virtual {t1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object t1
            invoke-virtual {t1, t0}, Landroid/content/res/Resources;->getDrawable(I)Landroid/graphics/drawable/Drawable;
            move-result-object t1
            invoke-virtual {t1}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;
            move-result-object t1
            const/4 t3, -0x1
            invoke-virtual {t1, t3}, Landroid/graphics/drawable/Drawable;->setTint(I)V
            iput-object t1, t2, ${refs.swipeType}->k:Landroid/graphics/drawable/Drawable;
            iput t4, t2, ${refs.swipeType}->n:I

        """.trimIndent(), ExternalLabel("skip_dynamic_icon", original))
    }
}

private fun installFailedRestoreText() {
    // Replace the failed-restore text after Sync decodes the comment body.
    val websafe = classDefBy { it.sourceFile == "WebsafeUtils.java" }.type
    RestoreCommentParseNetworkResponseFingerprint.method.apply {
        val bodyIndex = indexOfFirstInstructionOrThrow {
            getReference<MethodReference>()?.let { reference ->
                reference.definingClass == websafe && reference.parameterTypes == listOf("Ljava/lang/String;")
                        && reference.returnType == "Ljava/lang/String;"
            } == true
        }
        val body = getInstruction<OneRegisterInstruction>(bodyIndex + 1).registerA
        addInstructions(
            bodyIndex + 2,
            """
                invoke-static {v$body}, $REMOVAL_CLASS->failedRestore(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$body
            """.trimIndent(),
        )
    }
}
