package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.clearFieldRead
import app.sjshb57.patches.tieba.feedComponentParser
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import app.sjshb57.patches.tieba.skipHomeThreadsWhen
import app.sjshb57.patches.tieba.skipOptionalField
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val hideLiveRecommendationsPatch = patch(
    name = "Hide Live Recommendations",
    description = "Hides live stream and voice room recommendations in feeds, forums and media viewers.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Feed")

    execute {
        skipHomeThreadsWhen("isLiveThread")
        mutableClassDefBy(classDefByStrings("liveFollow").single()).methods.single {
            it.returnType == "V" && it.hasString("ala_live_attention") &&
                "Ltbclient/Userlike/UserFollowLive;" in it.parameterTypes
        }.returnEarly()

        val parse = feedComponentParser("feed_live")
        parse.clearFieldRead("Ltbclient/ComponentFactory;->feed_live:Ltbclient/FeedLiveComponent;")
        parse.clearFieldRead("Ltbclient/ComponentFactory;->feed_link_voice_room:Ltbclient/FeedLinkVoiceRoomComponent;")

        val forum = "Ltbclient/FrsPage/DataRes;"
        val marker = "frs_service_version_"
        classDefByStrings(marker).flatMap { it.methods }.single {
            it.parameterTypes == listOf(forum) && it.returnType == "V" && it.hasString(marker)
        }.getMutableMethod().apply {
            skipOptionalField(forum, "ala_live_insert")
            skipOptionalField(forum, "ala_stage_list")
        }

        val keys = listOf("recom_live_list", "recom_ala_info")
        val images = classDefByStrings(keys.first()).map { candidate ->
            candidate.methods.filter { it.returnType == "V" && it.parameterTypes.firstOrNull() == "Lorg/json/JSONObject;" }
        }.single { methods -> keys.all { key -> methods.any { it.hasString(key) } } }
        for (key in keys) {
            images.single { it.hasString(key) }.getMutableMethod().returnEarly()
        }

        val sideway = "Lcom/baidu/tieba/feed/data/protobuf/SidewayListComponentExtensionKt;"
        val cards = mutableClassDefBy(sideway).methods.single {
            it.returnType == "Ljava/lang/Object;" && it.hasString("voice_room_id") &&
                it.hasString("local://icon/card_voice_room_bg")
        }
        val body = checkNotNull(cards.implementation).instructions
        val room = cards.referenceIndex(Opcode.CONST_STRING, "voice_room_id")
        val guard = (0 until room).single { index ->
            val branch = body[index] as? BuilderOffsetInstruction
            branch?.opcode == Opcode.IF_NEZ && branch.target.location.index > room &&
                branch.target.location.instruction?.opcode == Opcode.RETURN_OBJECT
        }
        val skip = (body[guard] as BuilderOffsetInstruction).target
        cards.replaceInstruction(guard, BuilderInstruction20t(Opcode.GOTO_16, skip))

        val response = "Lcom/baidu/tieba/videoplay/ResponseGetNaniVideoMessage;"
        val item = "Lcom/baidu/tieba/video/VideoItemData;"
        val livePage = classDefBy(item).methods.single {
            it.parameterTypes.isEmpty() && it.returnType == "Lcom/baidu/tbadk/core/data/AlaInfoData;"
        }
        val videos = mutableClassDefBy(response).methods.single {
            it.hasString("live_config") && it.hasString("list")
        }
        val add = videos.referenceIndex(Opcode.INVOKE_INTERFACE, "Ljava/util/List;->add(Ljava/lang/Object;)Z")
        val instructions = checkNotNull(videos.implementation).instructions
        check(instructions[add + 1].opcode == Opcode.ADD_INT_LIT8)
        val video = videos.registerName((instructions[add] as FiveRegisterInstruction).registerD)
        videos.addInstructions(
            add,
            """
                invoke-virtual {$video}, $livePage
                move-result-object t0
                if-nez t0, :next
            """,
            ExternalLabel("next", add + 1)
        )
    }
}
