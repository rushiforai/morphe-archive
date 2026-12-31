package io.github.sabopura.violatv

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.Result
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.accountSettingsSection
import io.github.sabopura.violatv.targets.applicationCreate
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.firebaseInstallationsConnection
import io.github.sabopura.violatv.targets.FEED_LOCATION_PAGE
import io.github.sabopura.violatv.targets.homeOpeningPage
import io.github.sabopura.violatv.targets.signedInHomeTabs
import io.github.sabopura.violatv.targets.signedOutHomeTabs
import io.github.sabopura.violatv.targets.afterRouting
import io.github.sabopura.violatv.targets.callersOf
import io.github.sabopura.violatv.targets.firstCall
import io.github.sabopura.violatv.targets.firstStaticCall
import io.github.sabopura.violatv.targets.firstStaticCallAfter
import io.github.sabopura.violatv.targets.mutableMethod
import io.github.sabopura.violatv.targets.playUpdateInfo
import io.github.sabopura.violatv.targets.reactNativeBundleFile
import io.github.sabopura.violatv.targets.reactNativeBundleUpdate
import io.github.sabopura.violatv.targets.playerCues
import io.github.sabopura.violatv.targets.theatrePictureInPicture
import io.github.sabopura.violatv.targets.theatreShrink
import io.github.sabopura.violatv.targets.playerPresenter
import io.github.sabopura.violatv.targets.playerSettingsSheet
import io.github.sabopura.violatv.targets.reactNativeResponse
import io.github.sabopura.violatv.targets.streamStats
import io.github.sabopura.violatv.targets.resultOfRead
import io.github.sabopura.violatv.targets.startScreenCreate
import io.github.sabopura.violatv.targets.startScreenRoute
import io.github.sabopura.violatv.targets.webPageSslError

private const val STARTUP = "Lio/github/sabopura/violatv/core/Startup;"
private const val PLAYER_EVENTS = "Lio/github/sabopura/violatv/playback/PlayerEvents;"
private const val IVS_PLAYER = "Lcom/amazonaws/ivs/player/Player;"
private const val IVS_MEDIA_PLAYER = "Lcom/amazonaws/ivs/player/MediaPlayer;"
private const val VIEW_DELEGATE = "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"
private const val VIEW = "Landroid/view/View;"
private const val FIND_VIEW = "Landroid/view/View;->findViewById(I)Landroid/view/View;"
private const val PIP_LINKS = "Lio/github/sabopura/violatv/fix/PipLinks;"
private const val PUSH = "Lio/github/sabopura/violatv/fix/PushNotifications;"
private const val ADD_HEADER = "Ljava/net/URLConnection;->addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V"
private const val SETTINGS_ROW = "Lio/github/sabopura/violatv/ui/SettingsRow;"
private const val OPEN_SETTINGS = "Lio/github/sabopura/violatv/ui/OpenSettings;"
private const val START_SCREEN = "Lio/github/sabopura/violatv/fix/StartScreen;"
private const val WEB_PAGES = "Lio/github/sabopura/violatv/fix/WebPages;"
private const val UPDATE_PROMPTS = "Lio/github/sabopura/violatv/fix/UpdatePrompts;"
private const val SHIPPED_SCREENS = "Lio/github/sabopura/violatv/fix/ShippedScreens;"
private const val HOME_TABS = "Lio/github/sabopura/violatv/layout/HomeTabs;"
private const val REACT_ANSWERS = "Lio/github/sabopura/violatv/layout/ReactAnswers;"
private const val BUNDLE_GET_INT = "Landroid/os/BaseBundle;->getInt(Ljava/lang/String;)I"

@Suppress("unused")
val violaTvPatch = bytecodePatch(name = Group.CORE.patchName, description = Group.CORE.description) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch, settingsScreenPatch)

    execute {
        applyFeature(Registry.selfRepair) {
            val appCreate = find(applicationCreate).method
            hook(appCreate, Hook.SkipIf(Ext(STARTUP, "onCreate"), listOf(Arg.This), Result.Void))
            val appClass = mutableClassDefBy(appCreate.definingClass)
            val skipIsolated = Hook.SkipIf(Ext(STARTUP, "skipInIsolatedAsr"), listOf(), Result.Void)
            appClass.methods.singleOrNull {
                it.name == "onConfigurationChanged" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/res/Configuration;")
            }?.let { hook(it, skipIsolated) }
            appClass.methods.singleOrNull {
                it.name == "onTrimMemory" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("I")
            }?.let { hook(it, skipIsolated) }
        }
        applyFeature(Registry.pushNotifications) {
            hook(find(firebaseInstallationsConnection).method, Hook.ReplaceCalls(ADD_HEADER, Ext(PUSH, "addRequestProperty")))
        }
        applyFeature(Registry.playerHooks) {
            // The native player loads in the one method of its class that calls IVS's load; the live controls
            // look up each of their views with one static (id, root) lookup in their constructor.
            val player = classDefBy(find(playerCues).method.definingClass)
            val load = mutableClassDefBy(player.type).methods.singleOrNull { method ->
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { call ->
                        call.definingClass == "Lcom/amazonaws/ivs/player/MediaPlayer;" && call.name == "load"
                    } == true
                } == true
            } ?: throw PatchException("the player has no single load")
            val controls = find(streamStats).method
            val lookups = controls.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .filter { it.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/view/View;") && it.returnType == "Landroid/view/View;" }
                .map { it.descriptor() }.distinct()
            val lookup = lookups.singleOrNull() ?: throw PatchException("the live controls look their views up in ${lookups.size} ways")
            bridge(Ext(PLAYER_EVENTS, "find"), lookup)
            hook(load, Hook.SkipIf(Ext(PLAYER_EVENTS, "loading"), listOf(Arg.This), Result.Void))
            hook(controls, Hook.ReplaceCalls(lookup, Ext(PLAYER_EVENTS, "liveControl")))

            // A player presenter takes its view in the one method of its base class that adds a layout listener.
            val presenter = classDefBy(find(playerPresenter).method.definingClass)
            val attach = mutableClassDefBy(presenter.type).methods.singleOrNull { method ->
                method.returnType == "V" && method.parameterTypes.size == 1 && method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "addOnLayoutChangeListener"
                } == true
            } ?: throw PatchException("the player presenter has no single attach")
            hook(attach, Hook.SkipIf(Ext(PLAYER_EVENTS, "attached"), listOf(Arg.This, Arg.Param(0)), Result.Void))
            hook(find(playerSettingsSheet).method, Hook.ReplaceCalls(FIND_VIEW, Ext(PLAYER_EVENTS, "sheetView")))

            // What the features reach through these hooks: the view delegate's view, the presenter's player (the
            // native player for live) and its IVS player, the presenter's own calls, and IVS's public API.
            val delegateView = classDefBy(VIEW_DELEGATE).fields.singleOrNull { it.type == VIEW && !AccessFlags.STATIC.isSet(it.accessFlags) }
                ?: throw PatchException("a view delegate holds no single view")
            val wrapper = presenter.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type in player.interfaces }
                ?: throw PatchException("the player presenter holds no single player")
            val media = player.fields.singleOrNull { it.type == IVS_MEDIA_PLAYER && !AccessFlags.STATIC.isSet(it.accessFlags) }
                ?: throw PatchException("the player holds no single IVS player")
            val api = presenter.interfaces.map { classDefBy(it) }.singleOrNull { type -> type.methods.any { it.name == "getPlaybackRate" } }
                ?: throw PatchException("the player presenter has no single interface with a speed")
            fun apiCall(vararg parameters: String) = api.methods.singleOrNull { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == parameters.toList() }
                ?.let { "${api.type}->${it.name}(${parameters.joinToString("")})V" }
                ?: throw PatchException("${api.type} has no single (${parameters.joinToString("")})V")
            bridge(Ext(PLAYER_EVENTS, "viewOf"), "$VIEW_DELEGATE->${delegateView.name}:$VIEW")
            bridge(Ext(PLAYER_EVENTS, "wrapperOf"), "${presenter.type}->${wrapper.name}:${wrapper.type}")
            bridge(Ext(PLAYER_EVENTS, "mediaOf"), "${player.type}->${media.name}:$IVS_MEDIA_PLAYER")
            bridge(Ext(PLAYER_EVENTS, "retry"), apiCall("Ljava/lang/Integer;", "Z"))
            bridge(Ext(PLAYER_EVENTS, "setRate"), apiCall("Ljava/lang/Float;"))
            bridge(Ext(PLAYER_EVENTS, "rateOf"), "${api.type}->getPlaybackRate()Ljava/lang/Float;")
            bridge(Ext(PLAYER_EVENTS, "pause"), "${api.type}->pause()V")
            bridge(Ext(PLAYER_EVENTS, "stateOf"), "$IVS_PLAYER->getState()Lcom/amazonaws/ivs/player/Player\$State;")
            bridge(Ext(PLAYER_EVENTS, "durationOf"), "$IVS_PLAYER->getDuration()J")
            bridge(Ext(PLAYER_EVENTS, "latencyOf"), "$IVS_PLAYER->getLiveLatency()J")
            bridge(Ext(PLAYER_EVENTS, "positionOf"), "$IVS_PLAYER->getPosition()J")
            bridge(Ext(PLAYER_EVENTS, "volumeOf"), "$IVS_PLAYER->getVolume()F")
            bridge(Ext(PLAYER_EVENTS, "setVolume"), "$IVS_PLAYER->setVolume(F)V")
            bridge(Ext(PLAYER_EVENTS, "setSpeed"), "$IVS_PLAYER->setPlaybackRate(F)V")
            bridge(Ext(PLAYER_EVENTS, "setLowLatency"), "$IVS_PLAYER->setLiveLowLatencyEnabled(Z)V")
        }
        applyFeature(Registry.homeTabs) {
            // Home makes its tabs from one of two lists (signed in or out), and when the page it is asked to
            // open on is not in the list it opens the list's fallback page, which the same class names by place.
            for (tabs in listOf(signedInHomeTabs, signedOutHomeTabs)) {
                val pages = find(tabs).method
                val fallback = mutableClassDefBy(pages.definingClass).methods.singleOrNull {
                    it.returnType == "I" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
                } ?: throw PatchException("${pages.definingClass} has no single fallback page")
                hook(pages, Hook.ReplaceReturn(Ext(HOME_TABS, "pages"), listOf(Arg.This, Arg.Value)))
                hook(fallback, Hook.ReplaceReturn(Ext(HOME_TABS, "firstPage"), listOf(Arg.This, Arg.Value)))
            }
            hook(find(homeOpeningPage).method, Hook.ReplaceReturn(Ext(HOME_TABS, "opening")))
            bridge(Ext(HOME_TABS, "locationOf"), "$FEED_LOCATION_PAGE->getFeedLocation()Ltv/twitch/android/models/feed/FeedLocation;")
        }
        applyFeature(Registry.rnAnswers) {
            // The body React Native reads whole for JavaScript's fetch, right before the blob module's handler
            // wraps it, goes through the features that change answers.
            val response = find(reactNativeResponse).method
            val body = response.implementation!!.instructions.toList()
            val handOver = body.indices.filter { i ->
                ((body[i] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.parameterTypes.map(CharSequence::toString) == listOf("[B") && it.returnType == "Lcom/facebook/react/bridge/WritableMap;"
                } == true
            }.singleOrNull() ?: throw PatchException("React Native hands no single body to a response handler")
            val read = (handOver - 1 downTo 1).firstOrNull { i ->
                body[i].opcode == Opcode.MOVE_RESULT_OBJECT && ((body[i - 1] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.parameterTypes.isEmpty() && it.returnType == "[B"
                } == true
            } ?: throw PatchException("React Native reads no body before handing it over")
            val passed = (body[handOver] as FiveRegisterInstruction).registerD
            if ((body[read] as OneRegisterInstruction).registerA != passed) throw PatchException("the body read is not the one handed over")
            hook(response, Hook.ReplaceResult(read, Ext(REACT_ANSWERS, "response")))
        }
        applyFeature(Registry.settingsRow) {
            // The row function is the first call after the Preferences subtitle; its third parameter is
            // the click interface (Kotlin's Function0, renamed), which ViolaTV's click class takes on.
            val section = find(accountSettingsSection)
            val row = section.firstStaticCallAfter(resourceId(ResourceType.STRING, "preferences_description_v2"), returns = "V")
            val click = row.parameterTypes.getOrNull(2)?.toString() ?: throw PatchException("${row.descriptor()} takes no click")
            implement(OPEN_SETTINGS, click)
            bridge(Ext(SETTINGS_ROW, "drawRow"), row.descriptor())
            hook(section.method, Hook.ReplaceCalls(row.descriptor(), Ext(SETTINGS_ROW, "row")))
        }
        // The health list and the new version notice live on ViolaTV's own settings screen: nothing of Twitch's changes.
        applyFeature(Registry.health) { usesSharedHooks(Registry.settingsScreen.id) }
        applyFeature(Registry.updateNotice) { usesSharedHooks(Registry.settingsScreen.id) }
        // The notification check only reads Android's state, from ViolaTV's own settings screen.
        applyFeature(Registry.notificationCheck) { usesSharedHooks(Registry.settingsScreen.id) }
        applyFeature(Registry.startScreen) {
            // The fallback does what Twitch does on Branch's error: drop a Branch link (the routing's
            // own test for one), route, then what Twitch always calls right after routing. Each runs
            // once per start screen, so Branch's late answer changes nothing.
            val routeMatch = find(startScreenRoute)
            val route = routeMatch.method
            val follow = afterRouting(route)
            bridge(Ext(START_SCREEN, "isBranchLink"), routeMatch.firstStaticCall(listOf("Landroid/net/Uri;"), "Z").descriptor())
            bridge(Ext(START_SCREEN, "route"), route.descriptor())
            hook(route, Hook.SkipIf(Ext(START_SCREEN, "alreadyRouted"), listOf(Arg.This), Result.Void))
            if (follow != null) {
                bridge(Ext(START_SCREEN, "afterRoute"), follow.descriptor())
                hook(mutableMethod(follow), Hook.SkipIf(Ext(START_SCREEN, "alreadyFollowed"), listOf(Arg.This), Result.Void))
            }
            hook(find(startScreenCreate).method, Hook.SkipIf(Ext(START_SCREEN, "onCreate"), listOf(Arg.This), Result.Void))
        }
        applyFeature(Registry.pipLinks) {
            // The theatre screen asks its theatre to shrink in one call; the theatre's picture in picture listener
            // sets the theatre's flag, then tells its player in one call.
            val shrinkPlayer = find(theatreShrink).method
            val shrink = shrinkPlayer.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .singleOrNull { it.returnType == "Z" && it.parameterTypes.size == 1 }?.descriptor()
                ?: throw PatchException("the theatre screen shrinks its theatre in no single call")
            val theatre = shrink.substringBefore("->")
            val listener = find(theatrePictureInPicture).method
            val tell = listener.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .single { it.name == "onPictureInPictureModeChanged" }.descriptor()
            val flagged = listener.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .singleOrNull { it.definingClass == theatre && it.type == "Z" }
                ?: throw PatchException("the picture in picture listener sets no single flag of $theatre")
            bridge(Ext(PIP_LINKS, "shrinkTheatre"), shrink)
            bridge(Ext(PIP_LINKS, "inPictureInPicture"), "$theatre->${flagged.name}:Z")
            bridge(Ext(PIP_LINKS, "tell"), tell)
            hook(shrinkPlayer, Hook.ReplaceCalls(shrink, Ext(PIP_LINKS, "shrink")))
            hook(listener, Hook.ReplaceCalls(tell, Ext(PIP_LINKS, "pictureInPictureChanged")))
            startWithApp()
        }
        applyFeature(Registry.updatePrompts) {
            // Play's answer is read once, out of its Bundle; every in-app update prompt starts from it.
            val info = find(playUpdateInfo)
            hook(info.method, Hook.ReplaceResult(info.resultOfRead("update.availability", BUNDLE_GET_INT), Ext(UPDATE_PROMPTS, "availability")))
        }
        applyFeature(Registry.shippedScreens) {
            // React Native's host asks the updater which code to launch when it starts: the one call in the
            // gateway taking nothing and returning a path. The updater's answer is also what JavaScript later reads
            // as the running bundle; JavaScript has new code downloaded, answering the download's promise.
            val file = find(reactNativeBundleFile)
            val launch = file.firstCall(listOf(), "Ljava/lang/String;").descriptor()
            bridge(Ext(SHIPPED_SCREENS, "launch"), launch)
            hook(file.method, Hook.ReplaceCalls(launch, Ext(SHIPPED_SCREENS, "bundle")))
            bridge(Ext(SHIPPED_SCREENS, "reject"), "Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V")
            hook(find(reactNativeBundleUpdate).method, Hook.SkipIf(Ext(SHIPPED_SCREENS, "skipUpdate"), listOf(Arg.Param(1)), Result.Void))
        }
        applyFeature(Registry.webPageErrors) {
            // Each web page client hands a certificate error to the page's listener, which closes the page;
            // the portal's client is found by its log line, and the listener's call from it.
            val sslError = find(webPageSslError)
            val listener = sslError.firstCall(listOf("Landroid/webkit/WebView;", "Landroid/net/http/SslError;"), "V").descriptor()
            bridge(Ext(WEB_PAGES, "close"), listener)
            for (client in callersOf(listener)) hook(client, Hook.ReplaceCalls(listener, Ext(WEB_PAGES, "sslError")))
        }
    }
}
