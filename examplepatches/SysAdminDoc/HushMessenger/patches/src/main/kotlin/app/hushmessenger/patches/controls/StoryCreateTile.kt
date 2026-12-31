package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

/**
 * #225: the Create story tile at the start of the row of stories and notes above the chats.
 *
 * The inbox's stories unit builds that row in one method, which takes the account's own tile (its story and its note)
 * and only adds the tile when that argument is there. The extension sees the argument first, and with Hide Create story
 * on it hands back null, so the row starts with the first friend's story. Every later read in the method goes through
 * the tiles it built, each one checked for null, so nothing else changes.
 *
 * The builder is the one method that logs "invalid_facebook_user_presence" and ends with five ImmutableLists. The own
 * tile comes two arguments before them: first of seven in 589, second of eight up to 588, whose builder took one more
 * argument ahead of it. That argument's class is the own tile, whose constructor takes the session, the unit's config, a
 * story preview and a note. The argument's own register carries the call.
 *
 * #224: Only your own story and note rides the same hook. Right after the own tile comes back, the extension says
 * whether everyone else's tiles go; while they do, the five lists (friends' stories and notes) become empty lists and
 * the argument between the own tile and them (the unread reels tile, which the builder null-checks before each read)
 * becomes null, so the row keeps only your own tile. The answer lands in v0, which every declared build's builder writes
 * before it reads, and the lists are null-checked on entry, so they get Guava's empty list rather than null.
 */
internal const val STORY_CREATE_TILE = "story_create_tile"
internal const val STORY_CREATE_TILE_CALL = "Lapp/hushmessenger/extension/StoryTray;->ownTile(Ljava/lang/Object;)Ljava/lang/Object;"
internal const val STORY_OTHERS_CALL = "Lapp/hushmessenger/extension/StoryTray;->othersHidden()Z"
internal const val EMPTY_IMMUTABLE_LIST = "Lcom/google/common/collect/ImmutableList;->of()Lcom/google/common/collect/ImmutableList;"
internal const val STORY_TRAY_ANCHOR = "invalid_facebook_user_presence"
internal val OWN_TILE_CONSTRUCTOR = listOf(FB_USER_SESSION, "Lcom/facebook/messaging/inbox/units/StaticUnitConfig;",
    "Lcom/facebook/messaging/montage/model/MontageBucketPreview;", "Lcom/facebook/presence/api/model/NoteWithUserInfo;")

/** The builder's arguments: seven in 589, eight up to 588. */
private val STORY_TRAY_ARGUMENTS = 7..8

/** Where the own tile sits among the builder's [count] arguments: two before the five lists. */
private fun ownTileIndex(count: Int) = count - 7

/** The builder's own-tile register, or null when [this] isn't shaped like the builder. */
internal fun Method.storyCreateTileRegister(): Int? {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != IMMUTABLE_LIST) return null
    val types = parameterTypes.map { it.toString() }
    if (types.size !in STORY_TRAY_ARGUMENTS || types.takeLast(5).any { it != IMMUTABLE_LIST }) return null
    if (types.dropLast(5).any { !it.startsWith("L") || it == IMMUTABLE_LIST }) return null
    if (implementation == null || 0 in jumpTargets()) return null
    return argumentRegister(ownTileIndex(types.size))
}

/** The own tile's class, as the builder names it. */
private fun Method.ownTileType() = parameterTypes[ownTileIndex(parameterTypes.size)].toString()

internal val storyTrayBuilders = MethodCheck {
    val anchor = StringMatch(STORY_TRAY_ANCHOR)
    val test: MethodTest = { _, method ->
        method.returnType == IMMUTABLE_LIST && method.parameterTypes.size in STORY_TRAY_ARGUMENTS && anchor.inCode(method)
    }
    test
}

/** The builder, taken only while exactly one method has its shape and the argument before the lists' one is the own tile. */
internal fun findStoryCreateTile(classes: Iterable<ClassDef>): List<Method> {
    val builder = storyTrayBuilders.methods(classes).singleOrNull { it.storyCreateTileRegister() != null } ?: return emptyList()
    val tile = builder.ownTileType()
    val cls = classes.firstOrNull { it.type == tile } ?: return emptyList()
    if (cls.methods.none { it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == OWN_TILE_CONSTRUCTOR }) return emptyList()
    return listOf(builder)
}

private fun tileChanged(method: Method): Nothing =
    throw PatchException("Messenger controls: the stories row builder ${method.hookId()} no longer matches the tested build")

internal fun Method.validateStoryCreateTile() {
    val register = storyCreateTileRegister() ?: run {
        if (startsWithCall(STORY_CREATE_TILE_CALL)) return
        tileChanged(this)
    }
    // move-result-object, check-cast and move-object/from16 take an eight-bit register, up to the last list.
    if (register + LAST_LIST > 255) tileChanged(this)
    // v0 takes the answer and the empty list, so it has to be a local: `this` sits right before the first argument.
    if ((argumentRegister(0) ?: tileChanged(this)) < 2) tileChanged(this)
}

/** The five lists sit in the registers right after the own tile and the reels tile: own tile + 2 to own tile + 6. */
private const val LAST_LIST = 6

internal fun MutableMethod.injectStoryCreateTile() {
    val register = storyCreateTileRegister() ?: run {
        validateStoryCreateTile()
        return
    }
    if (startsWithCall(STORY_CREATE_TILE_CALL)) return
    validateStoryCreateTile()
    val tile = ownTileType()
    val code = listOf(
        "invoke-static/range {v$register .. v$register}, $STORY_CREATE_TILE_CALL",
        "move-result-object v$register",
        "check-cast v$register, $tile",
        "invoke-static {}, $STORY_OTHERS_CALL",
        "move-result v0",
        "if-eqz v0, :stock_behavior",
        "invoke-static {}, $EMPTY_IMMUTABLE_LIST",
        "move-result-object v0",
    ) + (2..LAST_LIST).map { "move-object/from16 v${register + it}, v0" } + listOf(
        "const/4 v0, 0x0",
        "move-object/from16 v${register + 1}, v0",
    )
    addInstructionsWithLabels(0, code.joinToString("\n"), ExternalLabel("stock_behavior", getInstruction(0)))
}
