package twitchster.patches.twitch

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val FOLLOWING_PAGE =
    "Ltv/twitch/android/feature/discovery/feed/following/DiscoveryFeedFollowingPageFragment;"
private const val LIVE_STREAM_MODEL = "Ltv/twitch/android/models/streams/StreamModelWithGuestStarInfoModel;"

internal fun Method.parameters(): List<String> = parameterTypes.map { it.toString() }

internal fun Method.isSpanRule() = returnType == "I" && parameters() == listOf("I")

/**
 * Twitch's obfuscated classes behind the Following page, found by shape (checked on 32.5.0).
 *
 * [spanRule]: decides how many of the grid's 6 units an item takes. The only class whose
 * single field is the Following page fragment and that has an (int)int method.
 * [compactItem]: a live channel as a row with a small thumbnail. The only class constructed
 * from (Context, live stream model, ...).
 * [listBuilder]: the class and method that turn the followed streams into list items, the
 * one method that creates [compactItem]. Its boolean parameter chooses large cards instead.
 * [activityBuilt]: classes constructed from an Activity first; the large card is one of them.
 */
internal class FollowingPage(
    val spanRule: String,
    val compactItem: String,
    val listBuilder: Pair<String, String>,
    val activityBuilt: Set<String>,
)

internal fun findFollowingPage(): FollowingPage {
    val rules = mutableListOf<String>()
    val items = mutableListOf<String>()
    val activityBuilt = mutableSetOf<String>()
    classDefForEach { classDef ->
        val fields = classDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
        if (fields.size == 1 && fields[0].type == FOLLOWING_PAGE && classDef.methods.any { it.isSpanRule() }) {
            rules += classDef.type
        }
        classDef.methods.filter { it.name == "<init>" }.forEach { constructor ->
            val parameters = constructor.parameters()
            if (parameters.firstOrNull() == "Landroid/app/Activity;") activityBuilt += classDef.type
            if (parameters.size >= 2 && parameters[0] == "Landroid/content/Context;" && parameters[1] == LIVE_STREAM_MODEL) {
                if (classDef.type !in items) items += classDef.type
            }
        }
    }
    val rule = rules.singleOrNull() ?: throw PatchException("Following page span rule: ${rules.size} candidates")
    val item = items.singleOrNull() ?: throw PatchException("Live channel item: ${items.size} candidates")

    val builders = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val creates = method.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference as TypeReference).type == item
            } == true
            if (creates) builders += classDef.type to method.name
        }
    }
    val builder = builders.singleOrNull() ?: throw PatchException("Following list builder: ${builders.size} candidates")
    return FollowingPage(rule, item, builder, activityBuilt)
}
