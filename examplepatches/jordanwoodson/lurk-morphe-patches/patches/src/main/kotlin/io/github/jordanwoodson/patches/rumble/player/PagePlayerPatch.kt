package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.rumble.playback.QualitySwitchFingerprint
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.EXO_PLAYER
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_REMOTE
import io.github.jordanwoodson.patches.rumble.shared.enumConstant
import io.github.jordanwoodson.patches.rumble.shared.enumWith
import io.github.jordanwoodson.patches.rumble.shared.media3Player
import io.github.jordanwoodson.patches.rumble.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.rumble.shared.singleMethod
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.compose.constStrings
import io.github.jordanwoodson.patches.shared.compose.parameters
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegisters
import io.github.jordanwoodson.patches.shared.thisRegister

private const val FRAME = "Landroidx/media3/ui/AspectRatioFrameLayout;"

// The keys of Rumble's TV handler whose branches name the player's methods (see TvRemoteKeysFingerprint).
internal const val MEDIA_PLAY = 126
internal const val MEDIA_PAUSE = 127
internal const val MEDIA_PLAY_PAUSE = 85
internal const val MEDIA_FAST_FORWARD = 90
internal const val MEDIA_REWIND = 89
private val MEDIA_KEYS = setOf(MEDIA_PLAY, MEDIA_PAUSE, MEDIA_PLAY_PAUSE, MEDIA_FAST_FORWARD, MEDIA_REWIND)

/** What the patches that act on the video page's player build on: set when [pagePlayerPatch] has run. */
internal class PagePlayer(
    /** Rumble's player class. */
    val type: MutableClass,
    val playerView: String,
    val viewPlayer: String,
    val media3Player: String,
    private val keyCalls: Map<Pair<Int, String>, MethodReference>,
) {
    /** The first method of this shape that the TV key handler calls on the player for a media key. */
    fun call(key: Int, shape: String, what: String): MethodReference =
        keyCalls[key to shape] ?: throw PatchException("Rumble: the TV key handler's $key branch has no $what call")

    val isPlaying get() = call(MEDIA_PLAY_PAUSE, "()Z", "is playing")
    val canSeek get() = call(MEDIA_FAST_FORWARD, "()Z", "can seek")

    /** The descriptor of a method the extension calls through a bridged stub, so it must be the player's and public. */
    fun ref(method: MethodReference): String {
        val parameters = method.parameterTypes.map(CharSequence::toString)
        val target = type.methods.single {
            it.name == method.name && it.parameters() == parameters && it.returnType == method.returnType
        }
        if (!AccessFlags.PUBLIC.isSet(target.accessFlags)) throw PatchException("Rumble: player ${method.name} isn't public")
        return "${type.type}->${method.name}(${parameters.joinToString("")})${method.returnType}"
    }
}

internal var pagePlayer: PagePlayer? = null
    private set

/**
 * Lets RumbleRemote.pagePlayer find the video page's player on screen, and RumbleRemote.sheetOpen say whether one of
 * Rumble's sheets lies over it. Shared by Remote control and Hold for 2x speed.
 */
internal val pagePlayerPatch = bytecodePatch(
    description = "Lets the Rumble patches find the video page's player.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        val player = QualitySwitchFingerprint.single("player quality switch").classDef

        // Rumble's TV player answers the remote in one handler; each media key's branch calls the player's own
        // method for it. The patch takes the first call of each shape in each branch (up to its return).
        val handler = TvRemoteKeysFingerprint.single("TV remote key handler").method
        val calls = mutableMapOf<Pair<Int, String>, MethodReference>()
        var key: Int? = null
        handler.implementation!!.instructions.forEach { instruction ->
            val literal = (instruction as? NarrowLiteralInstruction)?.narrowLiteral
            when {
                literal != null && literal in MEDIA_KEYS -> key = literal
                instruction.opcode == Opcode.RETURN -> key = null
                instruction.opcode == Opcode.INVOKE_VIRTUAL -> {
                    val call = (instruction as ReferenceInstruction).reference as MethodReference
                    val branch = key
                    if (branch != null && call.definingClass == player.type) {
                        calls.putIfAbsent(branch to "(${call.parameterTypes.joinToString("")})${call.returnType}", call)
                    }
                }
            }
        }

        // The player's screen type (feed, video page, full screen, mini player), set through one setter whose
        // null check names its parameter.
        val screenType = enumWith("EMBEDDED", "FULL_SCREEN_LANDSCAPE", "FULL_SCREEN_PORTRAIT", "MINIMIZED").type
        val typeSetter = player.singleMethod("player screen type setter") {
            it.parameters() == listOf(screenType) && it.returnType == "V" && "type" in it.constStrings()
        }
        typeSetter.requireNoBranchTo(0, "the start of the player's screen type setter")
        typeSetter.addInstructions(
            0,
            invokeStatic("$RUMBLE_REMOTE->onPlayerType(Ljava/lang/Object;Ljava/lang/Object;)V", *typeSetter.parameterRegisters().toIntArray()),
        )

        // The video on screen is a Media3 PlayerView (a FrameLayout around the video frame, the type of one of the
        // player's fields) showing one of the player's ExoPlayers (content and ads, each with a public getter).
        val playerViews = player.fields.map { it.type }.distinct().filter { type ->
            classDefByOrNull(type)?.let { it.superclass == "Landroid/widget/FrameLayout;" && it.fields.any { field -> field.type == FRAME } } == true
        }
        val playerView = playerViews.singleOrNull()
            ?: throw PatchException("Rumble: expected one Media3 player view in the player, found ${playerViews.size}")
        val media3Player = media3Player()
        val viewPlayer = classDefBy(playerView).methods.singleOrNull {
            AccessFlags.PUBLIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == media3Player
        } ?: throw PatchException("Rumble: the player view has no unique player getter")
        val exoPlayers = player.methods.filter {
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.isEmpty() && it.returnType == EXO_PLAYER
        }
        if (exoPlayers.isEmpty()) throw PatchException("Rumble: the player has no ExoPlayer getter")
        val match = PagePlayer(player, playerView, viewPlayer.name, media3Player, calls)
        val isPlaying = match.isPlaying

        bridge(
            RUMBLE_REMOTE,
            "viewPlayer",
            """
                instance-of v0, p0, $playerView
                if-eqz v0, :none
                check-cast p0, $playerView
                invoke-virtual { p0 }, $playerView->${viewPlayer.name}()$media3Player
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
            locals = 1,
        )
        bridge(
            RUMBLE_REMOTE,
            "plays",
            "check-cast p0, ${player.type}\n" + exoPlayers.joinToString("\n") {
                "invoke-virtual { p0 }, ${player.type}->${it.name}()$EXO_PLAYER\nmove-result-object v0\nif-eq v0, p1, :yes"
            } + "\nconst/4 v0, 0x0\nreturn v0\n:yes\nconst/4 v0, 0x1\nreturn v0",
            locals = 1,
        )
        bridge(
            RUMBLE_REMOTE,
            "isPlaying",
            "check-cast p0, ${player.type}\ninvoke-virtual { p0 }, ${match.ref(isPlaying)}\nmove-result v0\nreturn v0",
            locals = 1,
        )

        // Rumble's menus open as Compose Material sheets in the activity's own window, so their keys pass the
        // activity too. Each sheet has a state object; the extension keeps the ones that were made and asks each
        // whether its sheet is up (isVisible: the only ()Z that compares the current value with Hidden), and then
        // leaves OK, left and right to the sheet's focused switch or slider.
        val sheetInit = SheetStateInitFingerprint.single("modal bottom sheet state").method
        val sheetState = mutableClassDefBy(sheetInit.definingClass)
        val hidden = classDefBy(sheetInit.parameterTypes.first().toString()).enumConstant("Hidden")
        val sheetVisible = sheetState.singleMethod("sheet state isVisible") { method ->
            AccessFlags.PUBLIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.returnType == "Z" &&
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == hidden
                } == true
        }
        val superInit = sheetInit.implementation!!.instructions.first()
        if (superInit.opcode != Opcode.INVOKE_DIRECT ||
            ((superInit as ReferenceInstruction).reference as MethodReference).name != "<init>"
        ) {
            throw RUMBLE.error("the sheet state's constructor doesn't start with its superclass's")
        }
        sheetInit.requireNoBranchTo(1, "the sheet state's constructor after its superclass's")
        sheetInit.addInstructions(1, invokeStatic("$RUMBLE_REMOTE->onSheet(Ljava/lang/Object;)V", sheetInit.thisRegister()))
        bridge(
            RUMBLE_REMOTE,
            "sheetVisible",
            "check-cast p0, ${sheetState.type}\ninvoke-virtual { p0 }, ${sheetState.type}->${sheetVisible.name}()Z\nmove-result v0\nreturn v0",
            locals = 1,
        )
        Locators.record("rumble.remote_keys.sheet_visible", "${sheetState.type}->${sheetVisible.name}()Z")

        Locators.record("rumble.remote_keys.tv_key_handler", handler)
        Locators.record("rumble.remote_keys.is_playing", isPlaying)
        Locators.record("rumble.remote_keys.type_setter", typeSetter)
        Locators.record("rumble.remote_keys.player_view", playerView)
        Locators.record("rumble.remote_keys.view_player", "$playerView->${viewPlayer.name}()$media3Player")
        exoPlayers.forEachIndexed { i, getter -> Locators.record("rumble.remote_keys.exo_player_$i", getter) }
        pagePlayer = match
    }
}
