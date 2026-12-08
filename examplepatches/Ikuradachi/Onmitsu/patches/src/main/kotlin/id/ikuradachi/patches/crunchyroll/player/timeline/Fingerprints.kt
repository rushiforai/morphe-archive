package id.ikuradachi.patches.crunchyroll.player.timeline

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags

object PlayerTimelineLayoutInitFingerprint : Fingerprint(
    definingClass = "Lcom/crunchyroll/player/presentation/controls/timeline/PlayerTimelineLayout;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "layout_player_timeline"),
        resourceLiteral(ResourceType.ID, "current_time"),
        resourceLiteral(ResourceType.ID, "video_duration"),
    ),
)

object PlayerTimelineUpdateTimeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "desc_player_time_progress"),
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "getString",
            parameters = listOf("I", "[Ljava/lang/Object;"),
        ),
    ),
)

object RemainingTimeDefaultFingerprint : Fingerprint(
    definingClass = "Lid/ikuradachi/onmitsu/extension/crunchyroll/RemainingTimeHelper;",
    name = "getDefaultShowRemaining",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
)
