package app.template.patches.heesay.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val removeDiscoverVoiceRoomsPatch = bytecodePatch(
    name = "Remove Discover Voice Rooms",
    description = "Filters out chatroom/voice-room recommendations from the Discover feed.",
) {
    compatibleWith(
        Compatibility(
            packageName = "com.blued.international",
            name = "HeeSay",
        )
    )

    execute {
        val fragmentClass = mutableClassDefByOrNull(
            "Lcom/blued/international/ui/feed/fragment/FeedRecommendFragment;"
        ) ?: throw PatchException("FeedRecommendFragment not found")

        val showDataMethod = fragmentClass.methods.firstOrNull {
            it.name == "showDataToUI" &&
                it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/util/List;")
        } ?: throw PatchException("FeedRecommendFragment.showDataToUI not found")

        // Filter p2 in-place (if mutable) or replace p2 with a filtered ArrayList
        // before invoke-super so both FEED_DATA_REFRESH and pagination get cleaned items.
        showDataMethod.addInstructions(
            0,
            """
            if-eqz p2, :skip_filter
            new-instance v0, Ljava/util/ArrayList;
            invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
            invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;
            move-result-object v1
            :loop
            invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :done
            invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            instance-of v3, v2, Lcom/blued/international/ui/feed/model/BluedIngSelfFeed;
            if-eqz v3, :keep
            move-object v3, v2
            check-cast v3, Lcom/blued/international/ui/feed/model/BluedIngSelfFeed;
            iget-object v3, v3, Lcom/blued/international/ui/feed/model/BluedIngSelfFeed;->rec_type:Ljava/lang/String;
            const-string v4, "chatroom"
            invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v3
            if-eqz v3, :keep
            goto :loop
            :keep
            invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            goto :loop
            :done
            move-object p2, v0
            :skip_filter
            """.trimIndent(),
        )
    }
}
