package app.voidhack.patches.applemusic.auto

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusicAutoExtension
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val QUEUE = "Lapp/voidhack/extension/applemusic/auto/FullQueue;"
private const val PREFIX = "Lapp/voidhack/extension/applemusic/auto/FullQueue\$"
private const val SOURCE = "${PREFIX}Source;"
private const val TRACK = "${PREFIX}Track;"
private const val PLAYBACK = "Lcom/apple/android/music/playback/"
private const val CONTROLLER = "${PLAYBACK}controller/MediaPlayerController;"
private const val PLAYER = "${PLAYBACK}player/MediaPlayer;"
private const val MANAGER = "${PLAYBACK}queue/PlaybackQueueManager;"
private const val QUEUE_ITEM = "${PLAYBACK}model/PlayerQueueItem;"
private const val MEDIA_ITEM = "${PLAYBACK}model/PlayerMediaItem;"
private const val MEDIA_SESSION = "Landroid/media/session/MediaSession;"
private const val LIST = "Ljava/util/List;"

private object PlatformQueue : Fingerprint(
    returnType = "V",
    filters = listOf(string("id of each queue item should be unique"),
        methodCall(definingClass = MEDIA_SESSION, name = "setQueue")),
)

internal object QueueSeek : Fingerprint(
    name = "seekToDefaultPosition",
    parameters = listOf("I"),
    returnType = "V",
    filters = listOf(methodCall(definingClass = CONTROLLER, name = "skipToQueueItemWithId")),
)

private object ProjectionConnection : Fingerprint(
    name = "onActive",
    filters = listOf(string("androidx.car.app.connection.action.CAR_CONNECTION_UPDATED")),
)

private fun MutableClass.addQueueMethod(
    name: String, args: List<String>, result: String, body: String, static: Boolean = false,
) {
    val flags = if (static) AccessFlags.PRIVATE.value or AccessFlags.STATIC.value else AccessFlags.PUBLIC.value
    val registers = args.size + (if (static) 0 else 1) + 1
    val method = ImmutableMethod(type, name, args.map { ImmutableMethodParameter(it, null, null) },
        result, flags, null, null, MutableMethodImplementation(registers)).toMutable()
    method.addInstructions(0, body)
    methods.add(method)
}

@Suppress("unused")
val androidAutoQueuePatch = appleMusicBytecodePatch(
    name = "Android Auto full playback queue",
    description = "Show all upcoming tracks in a single scrollable Android Auto playback queue.",
    default = false,
) {
    category("Android Auto")
    dependsOn(appleMusicAutoExtension)

    compatibleWith(appleMusicCompatibility)
    execute {
        val hooks = mutableClassDefBy(QUEUE)
        val connection = mutableClassDefBy(ProjectionConnection.method.definingClass)
        val liveData = mutableClassDefBy(checkNotNull(connection.superclass))
        val observe = liveData.methods.single { it.name == "observeForever" }
        val remove = liveData.methods.single { it.name == "removeObserver" }
        hooks.interfaces.add(observe.parameterTypes.single().toString())
        hooks.methods.remove(hooks.methods.single { it.name == "observe" })
        hooks.addQueueMethod("observe", listOf("Landroid/content/Context;", QUEUE), "Ljava/lang/Object;", """
            new-instance v0, ${connection.type}
            invoke-direct {v0, p0}, ${connection.type}-><init>(Landroid/content/Context;)V
            invoke-virtual {v0, p1}, $observe
            return-object v0
        """, static = true)
        hooks.methods.single { it.name == "unobserve" }.addInstructions(0, """
            check-cast p0, ${liveData.type}
            invoke-virtual {p0, p1}, $remove
        """)
        val service = mutableClassDefBy("Lcom/apple/android/music/player/MediaPlaybackService;")
        service.methods.single { it.name == "onCreate" }.addInstruction(0,
            "invoke-static/range {p0 .. p0}, $QUEUE->attach(Landroid/content/Context;)V")
        service.methods.single { it.name == "onDestroy" }.addInstruction(0, "invoke-static {}, $QUEUE->detach()V")

        val manager = mutableClassDefBy("${PLAYBACK}queue/LocalPlaybackQueueManager;")
        mutableClassDefBy(MEDIA_ITEM).interfaces.add(TRACK)
        manager.interfaces.add(SOURCE)
        manager.addQueueMethod("voidhackTrack", listOf("I"), TRACK, """
            invoke-virtual {p0, p1}, ${manager.type}->getItemAtIndex(I)$QUEUE_ITEM
            move-result-object v0
            if-eqz v0, :done
            invoke-interface {v0}, $QUEUE_ITEM->getItem()$MEDIA_ITEM
            move-result-object v0
            :done
            return-object v0
        """)
        val local = mutableClassDefBy("${PLAYBACK}controller/LocalMediaPlayerController;")
        val cast = mutableClassDefBy("Lcom/apple/android/music/player/mediarouter/cast/CastMediaPlayerController;")
        for (controller in listOf(local, cast)) {
            controller.interfaces.add("${PREFIX}Player;")
            val readManager = if (controller == local) """
                iget-object v0, p0, ${local.fields.single { it.type == PLAYER }}
                invoke-interface {v0}, $PLAYER->getPlaybackQueueManager()$MANAGER
            """ else "invoke-virtual {p0}, ${cast.type}->getPlaybackQueueManager()$MANAGER"
            controller.addQueueMethod("voidhackQueueSource", emptyList(), SOURCE, """
                $readManager
                move-result-object v0
                instance-of p0, v0, $SOURCE
                if-nez p0, :supported
                const/4 v0, 0x0
                :supported
                check-cast v0, $SOURCE
                return-object v0
            """)
        }

        val seek = QueueSeek.method
        val player = mutableClassDefBy(seek.definingClass)
        player.methods.single { it.name == "onPlaybackQueueChanged" && it.parameterTypes == listOf(CONTROLLER, LIST) }
            .addInstruction(0, "invoke-static/range {p1 .. p1}, $QUEUE->bind(Ljava/lang/Object;)V")
        val fields = seek.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        val owner = fields.first { it.definingClass == player.type }
        val controller = fields.distinct().single { it.definingClass == owner.type && it.type == CONTROLLER }
        seek.addInstructionsWithLabels(0, """
            if-gez p1, :native_seek
            iget-object v0, p0, $owner
            iget-object v0, v0, $controller
            invoke-static {p1, v0}, $QUEUE->select(ILjava/lang/Object;)V
            return-void
        """, ExternalLabel("native_seek", seek.instructions.first()))

        val publish = PlatformQueue.method
        val writes = publish.instructions.withIndex().filter { (_, instruction) ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == MEDIA_SESSION && ref.name == "setQueue"
        }
        check(writes.size == 2)
        for ((index, instruction) in writes) {
            val args = instruction as FiveRegisterInstruction
            publish.replaceInstruction(index, "invoke-static {v${args.registerC}, v${args.registerD}}, $QUEUE->setQueue($MEDIA_SESSION$LIST)V")
        }
    }
}
