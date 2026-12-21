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
import io.github.sabopura.violatv.targets.MEDIA_CHANNEL_MODEL
import io.github.sabopura.violatv.targets.mediaNotificationBanner
import io.github.sabopura.violatv.targets.mediaNotificationCard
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
private const val RN_VIDEO_PRELOADER = "Ltv/twitch/android/feature/discovery/feed/rn/theatre/TwitchRNTheatreVideoPreloader;"
private const val FEED_PLAYER_REGISTRY = "Lcom/twitchrn/player/FeedPlayerRegistry;"
private const val PRELOAD_HOLDER = "Lcom/twitchrn/player/PreloadHolder;"
private const val PRELOAD_OWNER = "Lcom/twitchrn/player/PreloadOwner;"
private const val STATE_OBSERVER = "Ltv/twitch/android/core/mvp/presenter/StateObserver;"
private const val PLAYABLE = "Ltv/twitch/android/models/Playable;"
private const val FALLBACK_STREAM = "Ltv/twitch/android/models/ChannelNameOnlyFallbackStreamModel;"
private const val CONCURRENT_MAP = "Ljava/util/concurrent/ConcurrentHashMap;"
private const val CONCURRENT_MAP_GET = "$CONCURRENT_MAP->get(Ljava/lang/Object;)Ljava/lang/Object;"
private const val BACKGROUND_AUDIO = "Lio/github/sabopura/violatv/playback/BackgroundAudio;"
private const val MEDIA_NOTIFICATION = "Lio/github/sabopura/violatv/playback/MediaNotification;"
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
private const val LIVE_CAPTIONS = "Lio/github/sabopura/violatv/playback/LiveCaptions;"
private const val AUDIO_TRACK_RENDERER = "Lcom/amazonaws/ivs/player/AudioTrackRenderer;"

/** Amazon IVS, the player Twitch plays with, keeps its names. */
private const val IVS_PLAYER = "Lcom/amazonaws/ivs/player/Player;"
private const val IVS_MEDIA_PLAYER = "Lcom/amazonaws/ivs/player/MediaPlayer;"
private const val IVS_QUALITY = "Lcom/amazonaws/ivs/player/Quality;"
private const val IVS_RECOVERY = "Lcom/amazonaws/ivs/player/Player\$NetworkRecoveryMode;"
private const val WEAK_NETWORK = "Lio/github/sabopura/violatv/playback/WeakNetwork;"
/** Twitch's stream model keeps its name and getters. */
private const val STREAM_MODEL = "Ltv/twitch/android/models/streams/StreamModel;"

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
    dependsOn(ledgerPatch, violaTvPatch, captionsManifestPatch)

    execute {
        applyFeature(Registry.nativePlayer) {
            // The decision the function returns first, for a channel that is not live, keeps the
            // Android player. While the switch is on, every channel gets that decision.
            val route = find(theatreRoute)
            bridge(Ext(NATIVE_PLAYER, "refused"), route.firstReturnedConstant())
            hook(route.method, Hook.ReplaceReturn(Ext(NATIVE_PLAYER, "route")))
            part("stream_preload") {
                val rnPreload = mutableClassDefBy(RN_VIDEO_PRELOADER).methods.singleOrNull {
                    it.name == "preload" && it.returnType == "V"
                } ?: throw PatchException("$RN_VIDEO_PRELOADER has no single preload method")
                hook(rnPreload, Hook.SkipIf(Ext(NATIVE_PLAYER, "skipRnPreload"), listOf(), Result.Void))
                bridge(Ext(NATIVE_PLAYER, "feedRegistry"), "$FEED_PLAYER_REGISTRY->INSTANCE:$FEED_PLAYER_REGISTRY")
                bridge(Ext(NATIVE_PLAYER, "pauseFeedPlayer"), "$FEED_PLAYER_REGISTRY->pauseActiveFeedPlayer()V")
                bridge(Ext(NATIVE_PLAYER, "preloadHolder"), "$PRELOAD_HOLDER->INSTANCE:$PRELOAD_HOLDER")
                bridge(Ext(NATIVE_PLAYER, "hostPreloadOwner"), "$PRELOAD_OWNER->Host:$PRELOAD_OWNER")
                bridge(Ext(NATIVE_PLAYER, "surfacePreloadOwner"), "$PRELOAD_OWNER->Surface:$PRELOAD_OWNER")
                bridge(Ext(NATIVE_PLAYER, "cancelPreload"), "$PRELOAD_HOLDER->cancel($PRELOAD_OWNER)V")

                val subjectField = classDefBy(STATE_OBSERVER).fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) }
                    ?: throw PatchException("StateObserver has no single subject field")
                val subjectClass = classDefBy(subjectField.type)
                val onNext = subjectClass.methods.singleOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
                } ?: throw PatchException("StateObserver subject has no single onNext(Object)")
                val subjectValue = subjectClass.methods.singleOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Ljava/lang/Object;" &&
                        it.parameterTypes.isEmpty()
                } ?: throw PatchException("StateObserver subject has no single ()Object value getter")
                val onNextDesc = "${subjectClass.type}->${onNext.name}(Ljava/lang/Object;)V"
                bridge(Ext(NATIVE_PLAYER, "subjectOfObserver"), "$STATE_OBSERVER->${subjectField.name}:${subjectField.type}")
                bridge(Ext(NATIVE_PLAYER, "subjectOnNext"), onNextDesc)
                bridge(Ext(NATIVE_PLAYER, "currentSubjectValue"), "${subjectClass.type}->${subjectValue.name}()Ljava/lang/Object;")

                val fallbackMakers = callersOf("$FALLBACK_STREAM-><init>(Ljava/lang/String;)V").filter {
                    it.definingClass != FALLBACK_STREAM &&
                        it.parameterTypes.map(CharSequence::toString) != listOf("Landroid/os/Parcel;")
                }
                val preloadResponder = fallbackMakers.singleOrNull()
                    ?: throw PatchException("expected 1 preload fallback maker, got ${fallbackMakers.size}")
                val loadedType = preloadResponder.implementation!!.instructions
                    .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }
                    .filter { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") }
                    .map { it.definingClass }
                    .distinct()
                    .singleOrNull { type ->
                        classDefByOrNull(type)?.methods?.any { m ->
                            m.name == "toString" && m.implementation?.instructions?.any { ins ->
                                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains("Loaded(") == true
                            } == true
                        } == true
                    } ?: throw PatchException("preload responder constructs no Loaded wrapper")
                val loadedClass = classDefBy(loadedType)
                val preloadBase = loadedClass.superclass ?: throw PatchException("$loadedType has no base class")
                val loadedField = loadedClass.fields.singleOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/Object;"
                } ?: throw PatchException("$loadedType has no single Object value field")
                val emptyField = preloadResponder.implementation!!.instructions
                    .filter { it.opcode == Opcode.SGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .distinctBy { "${it.definingClass}->${it.name}:${it.type}" }
                    .singleOrNull { classDefByOrNull(it.type)?.superclass == preloadBase }
                    ?: throw PatchException("preload responder reads no Empty preload singleton")
                bridge(Ext(NATIVE_PLAYER, "loadedValueOf"), "$loadedType->${loadedField.name}:Ljava/lang/Object;")
                bridge(Ext(NATIVE_PLAYER, "emptyPreloadState"), "${emptyField.definingClass}->${emptyField.name}:${emptyField.type}")
                hook(preloadResponder, Hook.ReplaceCalls(onNextDesc, Ext(NATIVE_PLAYER, "emitPreloadState")))

                val preloaderType = Fingerprint(
                    filters = listOf(app.morphe.patcher.string("Channel name or id required to fetch an ActiveStreamResponse")),
                    custom = { m, _ -> inTwitch(m.definingClass) },
                ).matchAllOrNull().orEmpty().map { it.method.definingClass }.distinct().singleOrNull()
                    ?: throw PatchException("StreamPreloader class not uniquely found")
                val preloaderClass = mutableClassDefBy(preloaderType)
                val observeStream = preloaderClass.methods.singleOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(PLAYABLE) &&
                        it.implementation?.instructions?.any { ins ->
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == CONCURRENT_MAP_GET
                        } == true
                } ?: throw PatchException("StreamPreloader has no single observeStream(Playable)")
                val streamCacheField = observeStream.implementation!!.instructions
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .filter { it.definingClass == preloaderType }
                    .distinctBy { it.name }
                    .singleOrNull() ?: throw PatchException("observeStream reads no single cache field")
                val cacheType = streamCacheField.type
                val tokenCacheField = preloaderClass.fields.singleOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == cacheType && it.name != streamCacheField.name
                } ?: throw PatchException("StreamPreloader has no single token cache field")
                val disposablesField = classDefBy(cacheType).fields.singleOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && !AccessFlags.FINAL.isSet(it.accessFlags) && it.type == CONCURRENT_MAP
                } ?: throw PatchException("$cacheType has no mutable disposables map")
                val liveType = livePresenters().singleOrNull() ?: throw PatchException("expected 1 live stream presenter")
                val liveClass = mutableClassDefBy(liveType)
                val presenterPreloaderField = liveClass.fields.singleOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == preloaderType
                } ?: throw PatchException("live presenter holds no StreamPreloader")
                val tokenLoader = liveClass.methods.singleOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.implementation?.instructions?.any { ins ->
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == CONCURRENT_MAP_GET
                        } == true
                } ?: throw PatchException("live presenter has no single method reading token preload map")
                val disposableType = liveClass.methods.flatMap { m -> m.implementation?.instructions.orEmpty() }
                    .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }
                    .filter {
                        it.name == "dispose" && it.parameterTypes.isEmpty() && it.returnType == "V" &&
                            it.definingClass.startsWith("Lio/reactivex/disposables/")
                    }
                    .map { it.definingClass }
                    .distinct()
                    .singleOrNull() ?: throw PatchException("live presenter calls no single RxJava Disposable.dispose()")
                bridge(Ext(NATIVE_PLAYER, "streamCacheOf"), "$preloaderType->${streamCacheField.name}:$cacheType")
                bridge(Ext(NATIVE_PLAYER, "tokenCacheOf"), "$preloaderType->${tokenCacheField.name}:$cacheType")
                bridge(Ext(NATIVE_PLAYER, "disposablesOfCache"), "$cacheType->${disposablesField.name}:$CONCURRENT_MAP")
                bridge(Ext(NATIVE_PLAYER, "preloaderOfPresenter"), "$liveType->${presenterPreloaderField.name}:$preloaderType")
                bridge(Ext(NATIVE_PLAYER, "isDisposed"), "$disposableType->isDisposed()Z")
                hook(observeStream, Hook.ReplaceCalls(CONCURRENT_MAP_GET, Ext(NATIVE_PLAYER, "readStreamPreload"), withThis = true))
                hook(tokenLoader, Hook.ReplaceCalls(CONCURRENT_MAP_GET, Ext(NATIVE_PLAYER, "readTokenPreload"), withThis = true))
            }
        }
        applyFeature(Registry.backgroundAudio) {
            // The setting is read as store.read(key, fallback); the fallback is what an unchosen setting gives.
            val setting = find(backgroundAudioSetting)
            val read = setting.firstCall(listOf("Ljava/lang/String;", "Ljava/lang/String;"), "Ljava/lang/String;").descriptor()
            bridge(Ext(BACKGROUND_AUDIO, "stored"), read)
            hook(setting.method, Hook.ReplaceCalls(read, Ext(BACKGROUND_AUDIO, "read")))
        }
        applyFeature(Registry.mediaNotification) {
            // Skip the channel profile banner URL whenever a notification asks for it so Twitch falls back to getLogo().
            val profileBanner = "$MEDIA_CHANNEL_MODEL->getProfileBanner()Ljava/lang/String;"
            val channelLogo = "$MEDIA_CHANNEL_MODEL->getLogo()Ljava/lang/String;"
            val bannerCaller = find(mediaNotificationBanner).method
            val allBannerCallers = (listOf(bannerCaller) + callersOf(profileBanner).filter { caller ->
                caller.definingClass != MEDIA_CHANNEL_MODEL &&
                    caller.implementation?.instructions.orEmpty().any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == channelLogo
                    }
            }).distinctBy { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
            bridge(Ext(MEDIA_NOTIFICATION, "rawProfileBanner"), profileBanner)
            for (caller in allBannerCallers) {
                hook(caller, Hook.ReplaceCalls(profileBanner, Ext(MEDIA_NOTIFICATION, "profileBanner")))
            }

            // Replace R.string.playing_game_uppercase ("PLAYING <GAME>") with the normal-case game name.
            val card = find(mediaNotificationCard)
            val playingGameRes = runCatching { resourceId(ResourceType.STRING, "playing_game_uppercase") }.getOrNull()
            if (playingGameRes != null) {
                bridge(Ext(MEDIA_NOTIFICATION, "playingGameId"), "=${playingGameRes.toInt()}")
                val gameFormatters = Fingerprint(
                    filters = listOf(app.morphe.patcher.resourceLiteral(ResourceType.STRING, "playing_game_uppercase")),
                    custom = { method, _ -> inTwitch(method.definingClass) },
                ).matchAllOrNull().orEmpty().map { it.method }
                    .distinctBy { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
                for (formatter in gameFormatters) {
                    val getStrings = formatter.implementation?.instructions.orEmpty()
                        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                        .filter {
                            it.name == "getString" && it.returnType == "Ljava/lang/String;" &&
                                it.parameterTypes.map(CharSequence::toString) == listOf("I", "[Ljava/lang/Object;")
                        }
                        .map { it.descriptor() }
                        .distinct()
                    for (getString in getStrings) {
                        hook(formatter, Hook.ReplaceCalls(getString, Ext(MEDIA_NOTIFICATION, "playingGame")))
                    }
                }
            }

            // Replace ALBUM_ART bitmaps inside MediaMetadataCompat.Builder.putBitmap (both legacy v4 and Media3)
            // while leaving DISPLAY_ICON and Notification.largeIcon as the crisp square avatar.
            val putParcelable = "Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V"
            val metadataWriters = (listOf(card) + Fingerprint(
                filters = listOf(
                    app.morphe.patcher.string("android.media.metadata.DISPLAY_ICON"),
                    app.morphe.patcher.string("android.media.metadata.ALBUM_ART"),
                ),
                custom = { method, _ -> inTwitch(method.definingClass) },
            ).matchAllOrNull().orEmpty()).map { it.method }
                .distinctBy { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
            val bitmapSetters = metadataWriters.flatMap { writer ->
                writer.implementation?.instructions.orEmpty()
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    .filter { it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Landroid/graphics/Bitmap;") }
            }.distinctBy { it.descriptor() }.map { mutableMethod(it) }
            if (bitmapSetters.isEmpty()) throw PatchException("no MediaMetadataCompat bitmap setter found")
            for (setter in bitmapSetters) {
                hook(setter, Hook.ReplaceCalls(putParcelable, Ext(MEDIA_NOTIFICATION, "putMediaBitmap")))
            }
        }
        applyFeature(Registry.audioOnly) {
            // Works through the player's shared hooks (the player on screen, its tick, its load) and IVS's public
            // quality API, which keeps its names, so it needs no place of its own.
            usesSharedHooks(Registry.playerHooks.id)
            bridge(Ext(AUDIO_ONLY, "qualities"), "$IVS_PLAYER->getQualities()Ljava/util/Set;")
            bridge(Ext(AUDIO_ONLY, "quality"), "$IVS_PLAYER->getQuality()$IVS_QUALITY")
            bridge(Ext(AUDIO_ONLY, "autoQuality"), "$IVS_PLAYER->isAutoQualityMode()Z")
            bridge(Ext(AUDIO_ONLY, "setAutoQuality"), "$IVS_PLAYER->setAutoQualityMode(Z)V")
            bridge(Ext(AUDIO_ONLY, "setQuality"), "$IVS_PLAYER->setQuality(${IVS_QUALITY}Z)V")
            bridge(Ext(AUDIO_ONLY, "name"), "$IVS_QUALITY->getName()Ljava/lang/String;")
            bridge(Ext(AUDIO_ONLY, "width"), "$IVS_QUALITY->getWidth()I")
            bridge(Ext(AUDIO_ONLY, "height"), "$IVS_QUALITY->getHeight()I")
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
        applyFeature(Registry.feedAutoplay) {
            // Twitch's Video Autoplay is left as it is saved: its settings screen reads it (the read, autoplaySetting)
            // to show it. Each place that decides from it whether a preview plays by itself is answered instead.
            val read = find(autoplaySetting)
            val type = read.method.returnType
            if (classDefBy(type).fields.none { it.name == "Never" && it.type == type }) throw PatchException("$type has no Never")
            bridge(Ext(AUTOPLAY, "never"), "$type->Never:$type")
            // The observer of the setting's changes (heard by the Android home's feed and a channel's preview) makes
            // the setting from the saved text with the same static call (text, fallback) -> enum as the read; the
            // read and the observer are its only callers.
            val parse = read.firstStaticCall(listOf("Ljava/lang/String;", type), type).descriptor()
            val observer = callersOf(parse).filterNot {
                it.definingClass == read.originalMethod.definingClass && it.name == read.originalMethod.name &&
                    it.parameterTypes.isEmpty()
            }.singleOrNull() ?: throw PatchException("the observer of $type is not one method")
            val made = observer.implementation!!.instructions.withIndex()
                .filter { ((it.value as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == parse }
                .singleOrNull()?.index ?: throw PatchException("the observer of $type does not make it once")
            if (observer.implementation!!.instructions.elementAtOrNull(made + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("the observer of $type drops the setting it makes")
            }
            hook(observer, Hook.ReplaceResult(made + 1, Ext(AUTOPLAY, "observed")))
            // Twitch before the React Native feed has nothing more that decides.
            if (count(disableAutoplay) > 0) {
                // The React Native feed's "autoplay off?" is the opposite of one static (setting, on Wi-Fi) -> play,
                // which its first props, its updates and the first card fetched ahead ask too.
                val decide = find(disableAutoplay).firstStaticCall(listOf(type, "Z"), "Z")
                hook(mutableMethod(decide), Hook.ReplaceReturn(Ext(AUTOPLAY, "play")))
            }
            // The clips feeds read Auto-Advance as store.read("clips_feed_auto_advance_enabled", true).
            val clipReads = listOf(clipAutoAdvance, nativeClipAutoAdvance).filter { count(it) > 0 }.map { find(it).method }
            val reads = clipReads.map { method ->
                val instructions = method.implementation!!.instructions.toList()
                val key = instructions.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == CLIP_AUTO_ADVANCE }
                instructions.drop(key + 1).firstNotNullOfOrNull { instruction ->
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                        it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z") && it.returnType == "Z"
                    }?.descriptor()
                } ?: throw PatchException("${method.name} does not read $CLIP_AUTO_ADVANCE as a yes/no")
            }
            if (reads.isNotEmpty()) {
                if (reads.distinct().size != 1) throw PatchException("the clips feeds read $CLIP_AUTO_ADVANCE differently: ${reads.distinct()}")
                bridge(Ext(AUTOPLAY, "read"), reads.first())
                clipReads.forEach { hook(it, Hook.ReplaceCalls(reads.first(), Ext(AUTOPLAY, "saved"))) }
            }
            // Twitch before 32.2.0's React Native clips feed has no newer clip options to turn on.
            if (count(clipOptions) > 0) hook(find(clipOptions).method, Hook.ReplaceReturn(Ext(AUTOPLAY, "clipOptions")))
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

        applyFeature(Registry.keepPlace) {
            // Keeps the place through the player's shared hooks (the native load, the tick); tells the video by the id of
            // the one VodModel its presenter holds, and puts it back with the video presenter's own seek, so Twitch's next
            // load of the video starts there too.
            usesSharedHooks(Registry.playerHooks.id)
            bridge(Ext(KEEP_PLACE, "videoOf"), vodVideo())
            bridge(Ext(KEEP_PLACE, "idOf"), "$VOD_MODEL->getId()Ljava/lang/String;")
            bridge(Ext(KEEP_PLACE, "seekTo"), vodSeek())
        }

        applyFeature(Registry.backClosesPlayer) {
            // The player screen shrinks to the mini player in one (source) -> shrank method; back asks it with the source
            // BACK_PRESS. While casting, the same method closes the screen with router.close(activity, tracker), each a
            // field the screen holds once (the mini player's close makes the same call): back closes the screen that way.
            val shrink = find(playerShrink).method
            val screen = classDefBy(shrink.definingClass)
            val source = shrink.parameterTypes.single().toString()
            if (classDefBy(source).fields.none { it.name == "BACK_PRESS" && it.type == source }) throw PatchException("$source has no BACK_PRESS")
            val fields = screen.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
            val once = fields.groupingBy { it.type }.eachCount().filterValues { it == 1 }.keys
            val closes = shrink.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .filter { call ->
                    val parameters = call.parameterTypes.map(CharSequence::toString)
                    call.returnType == "V" && parameters.size == 2 && parameters[0].startsWith("Landroidx/fragment/app/") &&
                        (parameters + call.definingClass).all(once::contains)
                }.distinctBy { it.descriptor() }
            val close = closes.singleOrNull() ?: throw PatchException("the player screen's shrink closes it in ${closes.size} ways")
            val (activity, tracker) = close.parameterTypes.map(CharSequence::toString)
            val router = close.definingClass
            fun held(type: String) = fields.single { it.type == type }.let { "${screen.type}->${it.name}:$type" }
            bridge(Ext(BACK_CLOSE, "backPress"), "$source->BACK_PRESS:$source")
            bridge(Ext(BACK_CLOSE, "routerOf"), held(router))
            bridge(Ext(BACK_CLOSE, "activityOf"), held(activity))
            bridge(Ext(BACK_CLOSE, "trackerOf"), held(tracker))
            bridge(Ext(BACK_CLOSE, "dismiss"), close.descriptor())
            hook(shrink, Hook.ReplaceReturn(Ext(BACK_CLOSE, "shrunk"), listOf(Arg.This, Arg.Param(0), Arg.Value)))
        }

        applyFeature(Registry.ignoreCutout) {
            // Reads the player on screen through the player's shared hooks; the full-screen insets listener pads its
            // view once, with View.setPadding. Fill screen shares this hook so one place takes one hook.
            usesSharedHooks(Registry.playerHooks.id)
            hook(find(fullScreenInsets).method, Hook.ReplaceCalls("Landroid/view/View;->setPadding(IIII)V", Ext(FILL, "pad")))
        }

        applyFeature(Registry.fillScreen) {
            // Reads the player on screen and its view through the player's shared hooks, and removes cutout padding
            // through the cutout feature's hook on the full-screen insets listener when it went in. The native player's
            // view answers its display type from one getter (the feed's card players override it with their own).
            usesSharedHooks(Registry.playerHooks.id)
            usesSharedHooks(Registry.ignoreCutout.id, optional = true)
            val type = find(playerDisplayType).method.definingClass
            val view = classDefBy(find(playerVideoView).method.definingClass)
            val getter = view.methods.singleOrNull { it.returnType == type && it.parameterTypes.isEmpty() && it.implementation != null }
                ?: throw PatchException("the player view has no single display type getter")
            bridge(Ext(FILL, "forceCrop"), "$type->ForceCrop:$type")
            hook(mutableMethod(getter), Hook.ReplaceReturn(Ext(FILL, "mode"), listOf(Arg.Value, Arg.This)))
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

        applyFeature(Registry.weakNetwork) {
            // Works on the player on screen and the native player's loads through the player's shared hooks, with IVS's public
            // API (its names are kept): its network recovery mode, and its qualities.
            usesSharedHooks(Registry.playerHooks.id)
            bridge(Ext(WEAK_NETWORK, "setRecovery"), "$IVS_PLAYER->setNetworkRecoveryMode($IVS_RECOVERY)V")
            bridge(Ext(WEAK_NETWORK, "resume"), "$IVS_RECOVERY->RESUME:$IVS_RECOVERY")
            bridge(Ext(WEAK_NETWORK, "none"), "$IVS_RECOVERY->NONE:$IVS_RECOVERY")
            bridge(Ext(WEAK_NETWORK, "qualities"), "$IVS_PLAYER->getQualities()Ljava/util/Set;")
            bridge(Ext(WEAK_NETWORK, "quality"), "$IVS_PLAYER->getQuality()$IVS_QUALITY")
            bridge(Ext(WEAK_NETWORK, "autoQuality"), "$IVS_PLAYER->isAutoQualityMode()Z")
            bridge(Ext(WEAK_NETWORK, "setAutoQuality"), "$IVS_PLAYER->setAutoQualityMode(Z)V")
            bridge(Ext(WEAK_NETWORK, "setQuality"), "$IVS_PLAYER->setQuality(${IVS_QUALITY}Z)V")
            bridge(Ext(WEAK_NETWORK, "name"), "$IVS_QUALITY->getName()Ljava/lang/String;")
            bridge(Ext(WEAK_NETWORK, "width"), "$IVS_QUALITY->getWidth()I")
            bridge(Ext(WEAK_NETWORK, "height"), "$IVS_QUALITY->getHeight()I")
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

        applyFeature(Registry.evenSound) {
            // Works on the player on screen (the player's shared hooks) through IVS's public audio session, which keeps its name.
            usesSharedHooks(Registry.playerHooks.id)
            bridge(Ext(EVEN_SOUND, "sessionOf"), "$IVS_PLAYER->getAudioSessionId()I")
        }

        applyFeature(Registry.skipMuted) {
            // Watches the video on screen at each tick (the player's shared hooks); tells the video by the one VodModel its
            // presenter holds and jumps with the video presenter's own seek, as the chapters do. Twitch's VodModel has a
            // place for muted parts, but nothing of Twitch's fills it (only a Parcel or a copy makes one), so they are asked for.
            usesSharedHooks(Registry.playerHooks.id)
            bridge(Ext(MUTED_PARTS, "videoOf"), vodVideo())
            bridge(Ext(MUTED_PARTS, "idOf"), "$VOD_MODEL->getId()Ljava/lang/String;")
            bridge(Ext(MUTED_PARTS, "seekTo"), vodSeek())
        }

        applyFeature(Registry.channelMemory) {
            // Works on the player on screen at each tick (the player's shared hooks). The live presenter is the one kind of
            // the player presenters' base class that holds a stream; the video presenter holds its one VodModel. Both
            // models keep their names and their channel's name.
            usesSharedHooks(Registry.playerHooks.id)
            val base = find(playerPresenter).method.definingClass
            bridge(Ext(CHANNEL_MEMORY, "streamOf"), liveStream())
            bridge(Ext(CHANNEL_MEMORY, "streamChannel"), "$STREAM_MODEL->getChannelName()Ljava/lang/String;")
            bridge(Ext(CHANNEL_MEMORY, "vodOf"), vodVideo())
            bridge(Ext(CHANNEL_MEMORY, "vodChannel"), "$VOD_MODEL->getChannelName()Ljava/lang/String;")
            bridge(Ext(CHANNEL_MEMORY, "vodId"), "$VOD_MODEL->getId()Ljava/lang/String;")
            // Twitch's own volume: the one (F)V of the player interface the presenters hold their player as (the native
            // player keeps a level set while muted and gives it back on unmute).
            val native = classDefBy(find(playerCues).method.definingClass)
            val held = classDefBy(base).fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type in native.interfaces }?.type
                ?: throw PatchException("the player presenter holds no single player")
            val volume = classDefBy(held).methods.singleOrNull { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("F") }
                ?: throw PatchException("$held has no single volume")
            bridge(Ext(CHANNEL_MEMORY, "setVolume"), "$held->${volume.name}(F)V")
        }

        applyFeature(Registry.streamRhythm) {
            // Looks at the player on screen as it comes and at each tick (the player's shared hooks); tells a live stream's
            // presenter by its stream, as the channel memory does, and asks the rest of GQL.
            usesSharedHooks(Registry.playerHooks.id)
            bridge(Ext(STREAM_RHYTHM, "streamOf"), liveStream())
            bridge(Ext(STREAM_RHYTHM, "streamChannel"), "$STREAM_MODEL->getChannelName()Ljava/lang/String;")
        }

        applyFeature(Registry.hideLength) {
            // Looks at the video player's views by their resource names at each tick (the player's shared hooks); tells a
            // video's presenter by the one VodModel it holds.
            usesSharedHooks(Registry.playerHooks.id)
            bridge(Ext(HIDE_LENGTH, "videoOf"), vodVideo())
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

        applyFeature(Registry.liveCaptions) {
            // Taps IVS's AudioTrackRenderer PCM stream and matches its AudioTrack session ID against the on-screen player.
            usesSharedHooks(Registry.playerHooks.id)
            val renderer = mutableClassDefBy(AUDIO_TRACK_RENDERER)
            val configure = renderer.methods.singleOrNull {
                it.name == "configure" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/media/MediaFormat;")
            } ?: throw PatchException("$AUDIO_TRACK_RENDERER has no configure(MediaFormat)")
            val render = renderer.methods.singleOrNull {
                it.name == "render" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/nio/ByteBuffer;", "I", "J")
            } ?: throw PatchException("$AUDIO_TRACK_RENDERER has no render(ByteBuffer, int, long)")
            val flush = renderer.methods.singleOrNull {
                it.name == "flush" && it.returnType == "V" && it.parameterTypes.isEmpty()
            } ?: throw PatchException("$AUDIO_TRACK_RENDERER has no flush()")
            val release = renderer.methods.singleOrNull {
                it.name == "release" && it.returnType == "V" && it.parameterTypes.isEmpty()
            } ?: throw PatchException("$AUDIO_TRACK_RENDERER has no release()")
            bridge(Ext(LIVE_CAPTIONS, "sessionOfPlayer"), "$IVS_PLAYER->getAudioSessionId()I")
            hook(configure, Hook.ReplaceCalls("Landroid/media/AudioTrack;->getAudioSessionId()I", Ext(LIVE_CAPTIONS, "onTrackSession"), withThis = true))
            hook(render, Hook.SkipIf(Ext(LIVE_CAPTIONS, "onRender"), listOf(Arg.This, Arg.Param(0), Arg.Param(1), Arg.Param(2)), Result.Void))
            hook(flush, Hook.SkipIf(Ext(LIVE_CAPTIONS, "onFlush"), listOf(Arg.This), Result.Void))
            hook(release, Hook.SkipIf(Ext(LIVE_CAPTIONS, "onRelease"), listOf(Arg.This), Result.Void))
        }
    }
}
