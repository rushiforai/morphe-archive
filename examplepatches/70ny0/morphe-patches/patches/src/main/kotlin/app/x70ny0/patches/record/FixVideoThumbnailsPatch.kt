package app.x70ny0.patches.record

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.x70ny0.patches.shared.callsMethod
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// The match video banner takes the first video's ImageUrl. The server often sends a null ImageUrl
// for the first video, and when it does send one it is relative to the image CDN. Pick the first
// video that has an image and prepend the CDN prefix.
private const val ADAPTER = "Lcom/mobinteg/record/adapters/ResumosAdapter;"
private const val VIDEO = "Lcom/mobinteg/record/models/VideosResumo;"
private const val CLICK_LISTENER = "Lcom/mobinteg/record/adapters/ResumosAdapter\$2;"
private const val ROW_LISTENER = "Lcom/mobinteg/record/adapters/ResumosAdapter\$3;"

private val RESOLVE_URL =
    """
            if-eqz p0, :none
            invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
            move-result-object v0
            :loop
            invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
            move-result v1
            if-eqz v1, :none
            invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v1
            check-cast v1, $VIDEO
            invoke-virtual {v1}, $VIDEO->getImageUrl()Ljava/lang/String;
            move-result-object v1
            if-eqz v1, :loop
            invoke-virtual {v1}, Ljava/lang/String;->length()I
            move-result v2
            if-eqz v2, :loop
            const-string v2, "http"
            invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result v2
            if-nez v2, :absolute
            new-instance v2, Ljava/lang/StringBuilder;
            invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V
            invoke-static {}, Lcom/mobinteg/record/storage/DbOps;->getImagePrefix()Ljava/lang/String;
            move-result-object v3
            invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v1
            :absolute
            return-object v1
            :none
            const/4 v1, 0x0
            return-object v1
    """.trimIndent()


private val RESOLVE_CLICK_URL =
    """
        const/4 v3, 0x0
        if-eqz p0, :done
        invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
        move-result-object v0
        :loop
        invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
        move-result v1
        if-eqz v1, :done
        invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
        move-result-object v5
        check-cast v5, $VIDEO
        invoke-virtual {v5}, $VIDEO->getVideoUrl()Ljava/lang/String;
        move-result-object v1
        if-eqz v1, :loop
        invoke-virtual {v1}, Ljava/lang/String;->length()I
        move-result v2
        if-eqz v2, :loop
        const-string v2, "claranet.pt"
        invoke-virtual {v1, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
        move-result v2
        if-nez v2, :loop
        if-eqz v3, :no_fallback
        goto :check_image
        :no_fallback
        move-object v3, v1
        :check_image
        invoke-virtual {v5}, $VIDEO->getImageUrl()Ljava/lang/String;
        move-result-object v4
        if-eqz v4, :loop
        invoke-virtual {v4}, Ljava/lang/String;->length()I
        move-result v2
        if-eqz v2, :loop
        return-object v1
        :done
        return-object v3
    """.trimIndent()


private val PLAYABLE_CHECK =
    """
        if-eqz p0, :bad
        invoke-virtual {p0}, Ljava/lang/String;->length()I
        move-result v0
        if-eqz v0, :bad
        const-string v0, "claranet.pt"
        invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
        move-result v0
        if-nez v0, :bad
        const/4 v0, 0x1
        return v0
        :bad
        const/4 v0, 0x0
        return v0
    """.trimIndent()

@Suppress("unused")
val fixVideoThumbnailsPatch = patch(
    name = "Fix video thumbnails",
    description = "Shows the match video banner image when the first video has no image and adds " +
        "the image CDN prefix to relative image paths.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECORD)

    execute {
        val adapter = Fingerprint(
            definingClass = ADAPTER,
            name = "onBindViewHolder",
            returnType = "V",
            parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;", "I"),
        ).classDef
        adapter.addMethod(
            "resolveVideoImageUrl",
            listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            "Ljava/lang/String;",
            listOf("Ljava/util/List;"),
            RESOLVE_URL,
        )
        adapter.addMethod(
            "resolveVideoUrl",
            listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            "Ljava/lang/String;",
            listOf("Ljava/util/List;"),
            RESOLVE_CLICK_URL,
        )
        adapter.addMethod(
            "isVideoPlayable",
            listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            "Z",
            listOf("Ljava/lang/String;"),
            PLAYABLE_CHECK,
        )

        val bind = method(
            ADAPTER,
            "onBindViewHolder",
            "V",
            "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;",
            "I",
        )
        val urlCall = bind.indexOfOnly("Video ImageUrl read") {
            it.callsMethod("getImageUrl", VIDEO)
        }
        // invoke getVideos, move-result, const/4, invoke get, move-result, check-cast,
        // invoke getImageUrl, move-result, iget image, invoke loadImage.
        val start = urlCall - 6
        bind.removeInstructions(start, 10)
        bind.addInstructions(
            start,
                """
                    invoke-virtual {v0}, Lcom/mobinteg/record/models/Matches;->getVideos()Lio/realm/RealmList;
                    move-result-object v1
                    invoke-static {v1}, $ADAPTER->resolveVideoImageUrl(Ljava/util/List;)Ljava/lang/String;
                    move-result-object v1
                    iget-object v2, p1, Lcom/mobinteg/record/views/ViewHolderResumos;->image:Landroid/widget/ImageView;
                    invoke-static {v1, v2}, Lcom/mobinteg/record/utils/Img;->loadImage(Ljava/lang/String;Landroid/widget/ImageView;)V
            """.trimIndent(),
        )

        // Hero banner click: open the first video URL that does not point at the dead legacy
        // claranet host, falling back to the first non-empty URL.
        val click = method(CLICK_LISTENER, "onClick", "V", "Landroid/view/View;")
        val videoCall = click.indexOfOnly("Video VideoUrl read") {
            it.callsMethod("getVideoUrl", VIDEO)
        }
        val clickStart = videoCall - 7
        click.removeInstructions(clickStart, 9)
        click.addInstructions(
            clickStart,
            """
                iget-object v0, p0, $CLICK_LISTENER->val${'$'}object:Lcom/mobinteg/record/models/Matches;
                invoke-virtual {v0}, Lcom/mobinteg/record/models/Matches;->getVideos()Lio/realm/RealmList;
                move-result-object v0
                invoke-static {v0}, $ADAPTER->resolveVideoUrl(Ljava/util/List;)Ljava/lang/String;
                move-result-object v0
            """.trimIndent(),
        )

        // Video list rows: a row with no URL or a dead legacy claranet URL shows a short message
        // instead of doing nothing or opening an error page.
        method(ROW_LISTENER, "onClick", "V", "Landroid/view/View;").addInstructions(
            0,
            """
                iget-object v0, p0, $ROW_LISTENER->val${'$'}resumosObj:$VIDEO
                invoke-virtual {v0}, $VIDEO->getVideoUrl()Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, $ADAPTER->isVideoPlayable(Ljava/lang/String;)Z
                move-result v0
                if-nez v0, :playable
                const-string v1, "Não foi possível reproduzir este vídeo. Tente novamente mais tarde."
                invoke-static {v1}, Lcom/blankj/utilcode/util/ToastUtils;->showShort(Ljava/lang/CharSequence;)V
                return-void
                :playable
            """.trimIndent(),
        )
    }
}
