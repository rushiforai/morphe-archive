package io.github.sabopura.violatv.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.Result
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.violaTvPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.vodPresenter
import io.github.sabopura.violatv.targets.clipFeedMenu
import io.github.sabopura.violatv.targets.mediaSessionSeek
import io.github.sabopura.violatv.targets.videoSeekTouch
import io.github.sabopura.violatv.targets.fullScreenInsets
import io.github.sabopura.violatv.targets.mutableMethod
import io.github.sabopura.violatv.targets.playerDisplayType
import io.github.sabopura.violatv.targets.playerVideoView
import io.github.sabopura.violatv.targets.videoLongPress
import io.github.sabopura.violatv.targets.videoDebugPanel
import io.github.sabopura.violatv.targets.playerCues
import io.github.sabopura.violatv.targets.playerPresenter
import io.github.sabopura.violatv.targets.livePresenters
import io.github.sabopura.violatv.targets.backgroundAudioSetting
import io.github.sabopura.violatv.targets.constantBefore
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.fieldAfter
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.inTwitch
import io.github.sabopura.violatv.targets.streamDestination
import io.github.sabopura.violatv.targets.firstCall
import io.github.sabopura.violatv.targets.firstStaticCall
import io.github.sabopura.violatv.targets.firstReturnedConstant
import io.github.sabopura.violatv.targets.playerMetadata
import io.github.sabopura.violatv.targets.qualityByName
import io.github.sabopura.violatv.targets.resultAfterLiteral
import io.github.sabopura.violatv.targets.recommendationDispatch
import io.github.sabopura.violatv.targets.autoplaySetting
import io.github.sabopura.violatv.targets.clipAutoAdvance
import io.github.sabopura.violatv.targets.clipOptions
import io.github.sabopura.violatv.targets.disableAutoplay
import io.github.sabopura.violatv.targets.nativeClipAutoAdvance
import io.github.sabopura.violatv.targets.callersOf
import io.github.sabopura.violatv.targets.count
import io.github.sabopura.violatv.targets.savedQuality
import io.github.sabopura.violatv.targets.savedQualityState
import io.github.sabopura.violatv.targets.senderOf
import io.github.sabopura.violatv.targets.streamStats
import io.github.sabopura.violatv.targets.theatreRoute
import io.github.sabopura.violatv.targets.playerShrink

private const val VOD_CHAPTERS = "Lio/github/sabopura/violatv/playback/VodChapters;"
private const val CLIP_DOWNLOAD = "Lio/github/sabopura/violatv/playback/ClipDownload;"

/** Twitch's video and clip models keep their names and getters. */
private const val VOD_MODEL = "Ltv/twitch/android/models/videos/VodModel;"
private const val CLIP_MODEL = "Ltv/twitch/android/models/clips/ClipModel;"
private const val CLIP_ITEM = "Ltv/twitch/android/shared/viewer/pub/FeedItem\$ContentItem\$ClipItem;"
private const val FEED_MENU_ARGUMENTS = "Ltv/twitch/android/feature/discovery/feed/overflow/DiscoveryFeedOverflowMenuFragment\$FragmentArguments;"

private const val GESTURES = "Lio/github/sabopura/violatv/playback/Gestures;"
private const val DRAGGABLE = "Ltv/twitch/android/shared/ui/elements/draggable/DraggableConstraintLayout;"
private const val THEATRE_CONTAINER = "Ltv/twitch/android/shared/ui/elements/draggable/ConstraintTheatreContainerView;"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"
private const val FILL = "Lio/github/sabopura/violatv/playback/Fill;"
private const val RELOAD = "Lio/github/sabopura/violatv/playback/Reload;"
private const val VIDEO_STATS = "Lio/github/sabopura/violatv/playback/VideoStats;"
private const val PLAYER_EVENTS = "Lio/github/sabopura/violatv/playback/PlayerEvents;"
private const val NATIVE_PLAYER = "Lio/github/sabopura/violatv/playback/NativePlayer;"
private const val BACKGROUND_AUDIO = "Lio/github/sabopura/violatv/playback/BackgroundAudio;"
private const val AUDIO_ONLY = "Lio/github/sabopura/violatv/playback/AudioOnly;"
private const val NEXT_VIDEO = "Lio/github/sabopura/violatv/playback/NextVideo;"
private const val AUTOPLAY = "Lio/github/sabopura/violatv/playback/Autoplay;"
private const val CLIP_AUTO_ADVANCE = "clips_feed_auto_advance_enabled"
private const val DEFAULT_QUALITY = "Lio/github/sabopura/violatv/playback/DefaultQuality;"
private const val LATENCY = "Lio/github/sabopura/violatv/playback/Latency;"
private const val RAIDS = "Lio/github/sabopura/violatv/playback/Raids;"
private const val KEEP_PLACE = "Lio/github/sabopura/violatv/playback/KeepPlace;"
private const val BACK_CLOSE = "Lio/github/sabopura/violatv/playback/BackClose;"
private const val EVEN_SOUND = "Lio/github/sabopura/violatv/playback/EvenSound;"
private const val MUTED_PARTS = "Lio/github/sabopura/violatv/playback/MutedParts;"
private const val CHANNEL_MEMORY = "Lio/github/sabopura/violatv/playback/ChannelMemory;"
private const val HIDE_LENGTH = "Lio/github/sabopura/violatv/playback/HideLength;"
private const val STREAM_RHYTHM = "Lio/github/sabopura/violatv/playback/StreamRhythm;"

/** Amazon IVS, the player Twitch plays with, keeps its names. */
private const val IVS_PLAYER = "Lcom/amazonaws/ivs/player/Player;"
private const val IVS_MEDIA_PLAYER = "Lcom/amazonaws/ivs/player/MediaPlayer;"
private const val IVS_QUALITY = "Lcom/amazonaws/ivs/player/Quality;"
private const val IVS_BUILDER = "Lcom/amazonaws/ivs/player/MediaPlayer\$Builder;"
private const val IVS_SESSION_CONFIG = "Lcom/amazonaws/ivs/player/SessionConfig;"
private const val IVS_RECOVERY = "Lcom/amazonaws/ivs/player/Player\$NetworkRecoveryMode;"
private const val WEAK_NETWORK = "Lio/github/sabopura/violatv/playback/WeakNetwork;"
private const val MULTIVIEW_PLAYER = "Lio/github/sabopura/violatv/playback/MultiviewPlayer;"
private const val MULTIVIEW_SCREEN = "Lio/github/sabopura/violatv/playback/MultiviewScreen;"
private const val COLLAB_IVS = "Lio/github/sabopura/violatv/playback/CollabIvs;"
/** Twitch's stream model keeps its name and getters. */
private const val STREAM_MODEL = "Ltv/twitch/android/models/streams/StreamModel;"
private const val STREAM_MODEL_BASE = "Ltv/twitch/android/models/streams/StreamModelBase;"

/** A view's send of an event to its presenter. RxViewDelegate keeps its name; its method is renamed. */
private const val VIEW_EVENT = "Ltv/twitch/android/core/mvp/viewdelegate/RxViewDelegate;"
private const val VIEW_EVENT_TYPE = "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateEvent;"

/** A video presenter's seek to a place in milliseconds: seekTo(I) of the one interface the presenter takes on that has it. */
private fun BytecodePatchContext.vodSeek(): String {
    val presenter = classDefBy(find(vodPresenter).method.definingClass)
    val seeker = presenter.interfaces.map { classDefBy(it) }.singleOrNull { type ->
        type.methods.any { it.name == "seekTo" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I") }
    } ?: throw PatchException("the video presenter has no single interface with seekTo")
    return "${seeker.type}->seekTo(I)V"
}

/**
 * The live presenter's stream: the live presenter is the one kind of the player presenters' base class that holds a
 * stream (StreamModel keeps its name), in its one StreamModel field.
 */
private fun BytecodePatchContext.liveStream(): String {
    val lives = livePresenters()
    val live = lives.singleOrNull() ?: throw PatchException("${lives.size} player presenters hold a stream")
    val stream = classDefBy(live).fields.single { it.type == STREAM_MODEL && !AccessFlags.STATIC.isSet(it.accessFlags) }
    return "$live->${stream.name}:$STREAM_MODEL"
}

/** A video presenter's video: the one VodModel field the presenter holds. */
private fun BytecodePatchContext.vodVideo(): String {
    val presenter = classDefBy(find(vodPresenter).method.definingClass)
    val video = presenter.fields.singleOrNull { it.type == VOD_MODEL && !AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: throw PatchException("the video presenter holds no single video")
    return "${presenter.type}->${video.name}:$VOD_MODEL"
}

@Suppress("unused")
val playbackPatch = bytecodePatch(name = Group.PLAYBACK.patchName, description = Group.PLAYBACK.description) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch, violaTvPatch)

    execute {
        applyFeature(Registry.nativePlayer) {
            // The decision the function returns first, for a channel that is not live, keeps the
            // Android player. While the switch is on, every channel gets that decision.
            val route = find(theatreRoute)
            bridge(Ext(NATIVE_PLAYER, "refused"), route.firstReturnedConstant())
            hook(route.method, Hook.ReplaceReturn(Ext(NATIVE_PLAYER, "route")))
        }
        applyFeature(Registry.backgroundAudio) {
            // The setting is read as store.read(key, fallback); the fallback is what an unchosen setting gives.
            val setting = find(backgroundAudioSetting)
            val read = setting.firstCall(listOf("Ljava/lang/String;", "Ljava/lang/String;"), "Ljava/lang/String;").descriptor()
            bridge(Ext(BACKGROUND_AUDIO, "stored"), read)
            hook(setting.method, Hook.ReplaceCalls(read, Ext(BACKGROUND_AUDIO, "read")))
        }
        applyFeature(Registry.nextVideo) {
            // The player tells the countdown's running out by the case it tests before reporting
            // "player_rec_autoplay"; the one place that sends that case through a view's event send is
            // the countdown's end. Only that send is held back.
            val automatic = find(recommendationDispatch).constantBefore("player_rec_autoplay")
            val emit = classDefBy(VIEW_EVENT).methods.singleOrNull { m ->
                m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf(VIEW_EVENT_TYPE)
            } ?: throw PatchException("RxViewDelegate has no single event send")
            val emitCall = "$VIEW_EVENT->${emit.name}($VIEW_EVENT_TYPE)V"
            val countdownEnd = senderOf(automatic, emitCall)
            // The view hides the card (a LinearLayout field of the view) right before it sends the event.
            val code = countdownEnd.implementation!!.instructions.toList()
            val sent = code.indexOfFirst { it.opcode == Opcode.SGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).let { f -> "${f.definingClass}->${f.name}:${f.type}" == automatic } }
            val card = code.take(sent).asReversed().take(4).firstOrNull { it.opcode == Opcode.IGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == "Landroid/widget/LinearLayout;" }
                ?.let { (it as ReferenceInstruction).reference as FieldReference }
                ?: throw PatchException("the countdown's end hides no card before its event")
            bridge(Ext(NEXT_VIDEO, "card"), "${card.definingClass}->${card.name}:${card.type}")
            bridge(Ext(NEXT_VIDEO, "automatic"), automatic)
            bridge(Ext(NEXT_VIDEO, "emit"), emitCall)
            hook(countdownEnd, Hook.ReplaceCalls(emitCall, Ext(NEXT_VIDEO, "send")))
        }
        applyFeature(Registry.defaultQuality) {
            // The saved quality is read as store.read(key, "auto"); the fallback is what an unsaved
            // quality gives. The player then matches the name against each IVS quality's name.
            val saved = find(savedQuality)
            val read = saved.firstCall(listOf("Ljava/lang/String;", "Ljava/lang/String;"), "Ljava/lang/String;").descriptor()
            bridge(Ext(DEFAULT_QUALITY, "stored"), read)
            hook(saved.method, Hook.ReplaceCalls(read, Ext(DEFAULT_QUALITY, "read")))
            hook(find(savedQualityState).method, Hook.ReplaceCalls(read, Ext(DEFAULT_QUALITY, "read")))
            // The choice by name reads the player from a field of its class; the extension picks the
            // video's real quality name for ViolaTV's default and asks the choice for that one.
            val byName = find(qualityByName)
            val player = byName.method.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { it.type == IVS_MEDIA_PLAYER }
            } ?: throw PatchException("the choice by name reads no IVS player")
            bridge(Ext(DEFAULT_QUALITY, "player"), "${player.definingClass}->${player.name}:${player.type}")
            bridge(Ext(DEFAULT_QUALITY, "select"), "${byName.method.definingClass}->${byName.method.name}(Ljava/lang/String;Z)V")
            bridge(Ext(DEFAULT_QUALITY, "qualities"), "$IVS_PLAYER->getQualities()Ljava/util/Set;")
            bridge(Ext(DEFAULT_QUALITY, "name"), "$IVS_QUALITY->getName()Ljava/lang/String;")
            bridge(Ext(DEFAULT_QUALITY, "height"), "$IVS_QUALITY->getHeight()I")
            bridge(Ext(DEFAULT_QUALITY, "framerate"), "$IVS_QUALITY->getFramerate()F")
            bridge(Ext(DEFAULT_QUALITY, "bitrate"), "$IVS_QUALITY->getBitrate()I")
            hook(byName.method, Hook.SkipIf(Ext(DEFAULT_QUALITY, "pick"), listOf(Arg.This, Arg.Param(0), Arg.Param(1)), Result.Void))
        }
        applyFeature(Registry.latency) {
            // The player that last got a live stream's ID3 metadata is the one playing live; its class
            // also reads the IVS player's live latency, in its one ()J method that asks IVS for it.
            val metadata = find(playerMetadata).method
            val latencyRead = classDefBy(metadata.definingClass).methods.singleOrNull { m ->
                m.returnType == "J" && m.parameterTypes.isEmpty() && m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getLiveLatency"
                } == true
            } ?: throw PatchException("the player has no single read of its live latency")
            bridge(Ext(LATENCY, "latencyOf"), "${metadata.definingClass}->${latencyRead.name}()J")
            hook(metadata, Hook.SkipIf(Ext(LATENCY, "metadata"), listOf(Arg.This), Result.Void))
            // The viewer count's view comes from the player's shared hooks (PlayerEvents.liveControl).
        }

        applyFeature(Registry.raids) {
            // The app moves to a destination through one router: it asks the destination's handler for an
            // Intent and starts it. A stream's destination (the one class whose toString names its raid) holds
            // the raid's ID; the router's second parameter is the interface every destination takes on.
            val destination = find(streamDestination)
            val destinationType = classDefBy(destination.method.definingClass).interfaces.singleOrNull()
                ?: throw PatchException("a stream's destination takes on no single interface")
            val routers = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.returnType == "V" && method.parameterTypes.size == 2 &&
                    method.parameterTypes[1].toString() == destinationType &&
                    method.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "startActivity" } == true
            }).matchAllOrNull().orEmpty()
            val router = routers.singleOrNull()?.method ?: throw PatchException("${routers.size} routers start a destination")
            bridge(Ext(RAIDS, "raidOf"), destination.fieldAfter(", raidId="))
            bridge(Ext(RAIDS, "go"), router.descriptor())
            hook(router, Hook.SkipIf(Ext(RAIDS, "route"), listOf(Arg.This, Arg.Param(0), Arg.Param(1)), Result.Void))
        }

        applyFeature(Registry.normalLatency) {
            // Works through the player's shared hooks (the native load).
            usesSharedHooks(Registry.playerHooks.id)
        }

        applyFeature(Registry.hideButtons) {
            // Works from the app's start on the player's views (layout.ScreenWatch).
            startWithApp()
        }

        applyFeature(Registry.videoStats) {
            hook(find(videoDebugPanel).method, Hook.SkipIf(Ext(VIDEO_STATS, "show"), listOf(), Result.Bool(true)))
        }

        applyFeature(Registry.reload) {
            // Works through the player's shared hooks (the player on screen, its tick, the settings sheet); a long
            // press on the video goes to the one gesture listener that reads where the finger is.
            usesSharedHooks(Registry.playerHooks.id)
            hook(find(videoLongPress).method, Hook.SkipIf(Ext(RELOAD, "longPress"), listOf(Arg.This, Arg.Param(0)), Result.Void))
            // A live stream is told by its presenter through the channel memory's or the stream rhythm's read of it, when
            // one of them is in the app: Reload adds no place of its own, so a Twitch where that read fails keeps Reload.
        }

        // These work through the player's shared hooks alone (the player on screen, its tick, the settings sheet).
        applyFeature(Registry.landscape) { usesSharedHooks(Registry.playerHooks.id) }
        applyFeature(Registry.speed) { usesSharedHooks(Registry.playerHooks.id) }
        applyFeature(Registry.sleepTimer) { usesSharedHooks(Registry.playerHooks.id) }
        applyFeature(Registry.muteLock) { usesSharedHooks(Registry.playerHooks.id) }
        applyFeature(Registry.keepLatency) { usesSharedHooks(Registry.playerHooks.id) }

        applyFeature(Registry.fillScreen) {
            // Reads the player on screen and its view through the player's shared hooks. The native player's view
            // answers its display type from one getter (the feed's card players override it with their own); the
            // full-screen insets listener pads its view once, with View.setPadding.
            usesSharedHooks(Registry.playerHooks.id)
            val type = find(playerDisplayType).method.definingClass
            val view = classDefBy(find(playerVideoView).method.definingClass)
            val getter = view.methods.singleOrNull { it.returnType == type && it.parameterTypes.isEmpty() && it.implementation != null }
                ?: throw PatchException("the player view has no single display type getter")
            bridge(Ext(FILL, "forceCrop"), "$type->ForceCrop:$type")
            hook(mutableMethod(getter), Hook.ReplaceReturn(Ext(FILL, "mode"), listOf(Arg.Value, Arg.This)))
            hook(find(fullScreenInsets).method, Hook.ReplaceCalls("Landroid/view/View;->setPadding(IIII)V", Ext(FILL, "pad")))
        }

        applyFeature(Registry.gestures) {
            // Swipes read the player on screen (the player's shared hooks). Each jump's seconds are boxed once
            // in the overlay's touch; the media session seeks through one (milliseconds, origin) call; the stream
            // screen's container (a kept class) takes touches in its interception and its own touch.
            usesSharedHooks(Registry.playerHooks.id)
            // The seek by an amount is the (I, origin) call right after the 30000: the session also seeks to a place. The
            // rewind's seek is the same call after its -10000, in the fast forward's method or one beside it; each method
            // names its button (FORWARD_BUTTON, BACK_BUTTON) as the seek's origin.
            val forward = find(mediaSessionSeek).method
            fun seeksAfter(method: MutableMethod, origin: String, literal: Long): List<String> {
                val instructions = method.implementation?.instructions?.toList().orEmpty()
                return instructions.indices.filter { (instructions[it] as? WideLiteralInstruction)?.wideLiteral == literal }
                    .mapNotNull { at ->
                        instructions.drop(at).mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                            .firstOrNull { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I", origin) }
                    }
                    .map { it.descriptor() }
            }
            val origin = forward.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .firstOrNull { it.name == "FORWARD_BUTTON" }?.type
                ?: throw PatchException("the media session names no FORWARD_BUTTON")
            val seeks = seeksAfter(forward, origin, 30_000L).distinct()
            val seek = seeks.singleOrNull() ?: throw PatchException("the media session seeks in ${seeks.size} ways")
            fun names(method: MutableMethod, button: String) = method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { field -> field.type == origin && field.name == button } == true
            } == true
            val sessions = mutableClassDefBy(forward.definingClass).methods.filter {
                (names(it, "FORWARD_BUTTON") && seek in seeksAfter(it, origin, 30_000L)) || (names(it, "BACK_BUTTON") && seek in seeksAfter(it, origin, -10_000L))
            }
            if (sessions.none { names(it, "BACK_BUTTON") && seek in seeksAfter(it, origin, -10_000L) }) throw PatchException("the media session has no rewind beside its fast forward")
            if (sessions.size > 2) throw PatchException("the media session seeks by an amount in ${sessions.size} methods")
            bridge(Ext(GESTURES, "seekBy"), seek)
            hook(find(videoSeekTouch).method, Hook.ReplaceCalls("Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;", Ext(GESTURES, "step")))
            for (session in sessions) hook(session, Hook.ReplaceCalls(seek, Ext(GESTURES, "media")))
            val draggable = mutableClassDefBy(DRAGGABLE)
            val theatre = mutableClassDefBy(THEATRE_CONTAINER)
            val intercept = draggable.methods.singleOrNull { it.name == "onInterceptTouchEvent" && it.parameterTypes.map(CharSequence::toString) == listOf(MOTION_EVENT) }
                ?: throw PatchException("$DRAGGABLE has no onInterceptTouchEvent")
            val touch = theatre.methods.singleOrNull { it.name == "onTouchEvent" && it.parameterTypes.map(CharSequence::toString) == listOf(MOTION_EVENT) }
                ?: throw PatchException("$THEATRE_CONTAINER has no onTouchEvent")
            hook(intercept, Hook.SkipIf(Ext(GESTURES, "intercept"), listOf(Arg.This, Arg.Param(0)), Result.Bool(true)))
            hook(touch, Hook.SkipIf(Ext(GESTURES, "touch"), listOf(Arg.This, Arg.Param(0)), Result.Bool(true)))
        }

        applyFeature(Registry.vodChapters) {
            // The row lives in the player's settings sheet and reads the player on screen (shared hooks). A video's
            // presenter holds its video in its one VodModel field and seeks through its video interface's seekTo(ms).
            usesSharedHooks(Registry.playerHooks.id)
            bridge(Ext(VOD_CHAPTERS, "videoOf"), vodVideo())
            bridge(Ext(VOD_CHAPTERS, "idOf"), "$VOD_MODEL->getId()Ljava/lang/String;")
            bridge(Ext(VOD_CHAPTERS, "seekTo"), vodSeek())
            bridge(Ext(VOD_CHAPTERS, "positionOf"), "$IVS_PLAYER->getPosition()J")
        }

        applyFeature(Registry.clipDownload) {
            // The clips feed's menu is built in onCreateView, from the presenter the fragment holds; the presenter
            // holds the menu's arguments, whose feed item is a clip or a stream.
            val menu = find(clipFeedMenu).method
            val fragment = classDefBy(menu.definingClass)
            val holders = fragment.fields.mapNotNull { field ->
                classDefByOrNull(field.type)?.fields?.singleOrNull { it.type == FEED_MENU_ARGUMENTS }?.let { field to it }
            }
            val (presenterField, arguments) = holders.singleOrNull() ?: throw PatchException("the clips feed menu holds ${holders.size} presenters with its arguments")
            bridge(Ext(CLIP_DOWNLOAD, "presenterOf"), "${fragment.type}->${presenterField.name}:${presenterField.type}")
            bridge(Ext(CLIP_DOWNLOAD, "argumentsOf"), "${presenterField.type}->${arguments.name}:$FEED_MENU_ARGUMENTS")
            bridge(Ext(CLIP_DOWNLOAD, "itemOf"), "$FEED_MENU_ARGUMENTS->getFeedItem()Ltv/twitch/android/shared/viewer/pub/FeedItem\$ContentItem;")
            bridge(Ext(CLIP_DOWNLOAD, "clipOf"), "$CLIP_ITEM->getClipModel()$CLIP_MODEL")
            bridge(Ext(CLIP_DOWNLOAD, "slugOf"), "$CLIP_MODEL->getClipSlugId()Ljava/lang/String;")
            bridge(Ext(CLIP_DOWNLOAD, "titleOf"), "$CLIP_MODEL->getTitle()Ljava/lang/String;")
            bridge(Ext(CLIP_DOWNLOAD, "channelOf"), "$CLIP_MODEL->getBroadcasterDisplayName()Ljava/lang/String;")
            hook(menu, Hook.ReplaceReturn(Ext(CLIP_DOWNLOAD, "menu"), listOf(Arg.This, Arg.Value)))
        }
    }
}
