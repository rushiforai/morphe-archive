package io.github.sabopura.violatv.layout

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.Result
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.hooks.shared
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.violaTvPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.callersOf
import io.github.sabopura.violatv.targets.chatHeaderButtons
import io.github.sabopura.violatv.targets.chatHeaderEligibility
import io.github.sabopura.violatv.targets.compactCount
import io.github.sabopura.violatv.targets.contentLabel
import io.github.sabopura.violatv.targets.fieldAfter
import io.github.sabopura.violatv.targets.matureContentState
import io.github.sabopura.violatv.targets.matureWarningSeen
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.destinationRoute
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.homeStoriesFlag
import io.github.sabopura.violatv.targets.homeRecapsShelf
import io.github.sabopura.violatv.targets.followingResumeWatching
import io.github.sabopura.violatv.targets.followingRecommended
import io.github.sabopura.violatv.targets.followingOffline
import io.github.sabopura.violatv.targets.feedRecap
import io.github.sabopura.violatv.targets.channelTabNames
import io.github.sabopura.violatv.targets.feedPreload
import io.github.sabopura.violatv.targets.feedPreloadAwait
import io.github.sabopura.violatv.targets.count
import io.github.sabopura.violatv.targets.channelRecapsShelf
import io.github.sabopura.violatv.targets.firstCall
import io.github.sabopura.violatv.targets.firstUseOf
import io.github.sabopura.violatv.targets.mainScreenForm
import io.github.sabopura.violatv.targets.makerOf
import io.github.sabopura.violatv.targets.mutableMethod
import io.github.sabopura.violatv.targets.streamButtons
import io.github.sabopura.violatv.targets.turboRow
import io.github.sabopura.violatv.targets.turboStartRoute
import io.github.sabopura.violatv.targets.turboSignupOffer
import io.github.sabopura.violatv.targets.streamSponsored
import io.github.sabopura.violatv.targets.videoSponsored
import io.github.sabopura.violatv.targets.expoHapticsNotices
import io.github.sabopura.violatv.targets.expoHapticsPlay
import io.github.sabopura.violatv.targets.reactNativeVibrate
import io.github.sabopura.violatv.targets.reactNativeVibratePattern

private const val QUIET_HAPTICS = "Lio/github/sabopura/violatv/layout/QuietHaptics;"
private const val UPSELLS = "Lio/github/sabopura/violatv/layout/Upsells;"
private const val BITS = "Lio/github/sabopura/violatv/layout/Bits;"
private const val PAID_PROMOTION = "Lio/github/sabopura/violatv/layout/PaidPromotion;"
private const val TURBO_SCREEN = "Ltv/twitch/android/models/commerce/TurboPurchaseScreen;"
private const val SIGNED_OUT = "Lio/github/sabopura/violatv/layout/SignedOut;"
private const val EXACT_COUNTS = "Lio/github/sabopura/violatv/layout/ExactCounts;"
private const val MATURE = "Lio/github/sabopura/violatv/layout/MatureContent;"
private const val START_TAB = "Lio/github/sabopura/violatv/layout/StartTab;"
private const val ENUM_ORDINAL = "Ljava/lang/Enum;->ordinal()I"
private const val HOME_SECTIONS = "Lio/github/sabopura/violatv/layout/HomeSections;"
private const val CLIPS = "Lio/github/sabopura/violatv/layout/Clips;"
private const val RECOMMENDATIONS = "Lio/github/sabopura/violatv/layout/Recommendations;"
private const val BUNDLE_GET_BOOLEAN = "Landroid/os/BaseBundle;->getBoolean(Ljava/lang/String;)Z"
private const val ENUM_ENTRIES = "Lkotlin/enums/EnumEntries;"
private const val BASE_VIEW_DELEGATE = "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"

@Suppress("unused")
val layoutPatch = bytecodePatch(name = Group.INTERFACE.patchName, description = Group.INTERFACE.description) {
    compatibleWith(TWITCH)
    // Hide parts of Home and Hide Clips work through Home's shared hooks, a core feature. The favorite channels' job is
    // declared in the manifest.
    dependsOn(ledgerPatch, violaTvPatch, watchManifestPatch)

    execute {
        // Read before any feature hooks the routing (G1 replaces its "signed in?" call); each feature that needs it fails alone.
        val routing = shared { routing() }

        applyFeature(Registry.upsells) {
            // The Turbo offers of React Native's screens come in their answers, through React Native's shared
            // hooks; without them, the rest of this feature still works.
            usesSharedHooks(Registry.rnAnswers.id, optional = true)
            // The Turbo offers of the Android screens (your profile, above Following, the player during an ad) are views,
            // hidden from the app's start by their resource names.
            startWithApp()
            // Twitch puts Subscribe and Gift a Sub beside Follow in two places: the chat's header and the
            // stream's info. In each, the one method that makes the buttons' state puts them in as the
            // channel's subscription status allows; the status is an enum whose methods keep their names.
            val builders = listOf(streamButtons, chatHeaderButtons).map { makerOf(find(it).method.definingClass) }
            fun ask(name: String) = builders.map { builder ->
                builder.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    .singleOrNull { it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
                    ?: throw PatchException("${builder.definingClass} does not ask $name once")
            }.map { it.descriptor() }.distinct().singleOrNull() ?: throw PatchException("the buttons ask different $name")
            val subscribe = ask("isSubscriptionEnabled")
            val gift = ask("isGiftingEnabled")
            bridge(Ext(UPSELLS, "subscribable"), subscribe)
            bridge(Ext(UPSELLS, "giftable"), gift)
            bridge(Ext(UPSELLS, "subscribed"), subscribe.substringBefore("->") + "->isSubscribed()Z")
            for (builder in builders) {
                hook(builder, Hook.ReplaceCalls(subscribe, Ext(UPSELLS, "subscribe")))
                hook(builder, Hook.ReplaceCalls(gift, Ext(UPSELLS, "gift")))
            }

            // When the app starts, the landing screen opens the Turbo offer by handing its route (a constant
            // read nowhere else) to the navigator.
            val route = find(turboStartRoute).method.definingClass
            val constant = classDefBy(route).fields.singleOrNull { it.type == route && AccessFlags.STATIC.isSet(it.accessFlags) }
                ?: throw PatchException("the Turbo offer's route has no single constant")
            val (landing, open) = firstUseOf("$route->${constant.name}:$route")
            if (open.returnType != "V" || open.parameterTypes.size != 2) throw PatchException("the Turbo offer is not opened by a navigator's call")
            bridge(Ext(UPSELLS, "turboStart"), "$route->${constant.name}:$route")
            bridge(Ext(UPSELLS, "navigate"), open.descriptor())
            hook(landing, Hook.ReplaceCalls(open.descriptor(), Ext(UPSELLS, "open")))

            // Settings' Turbo row draws its "Ad-free viewing" label when its first argument is true, as it is
            // for anyone without Turbo; it is drawn from the screen and from the scope that redraws it.
            val row = find(turboRow).method
            if (row.parameterTypes.size != 6 || row.parameterTypes[0].toString() != "Z" || row.parameterTypes[5].toString() != "I") {
                throw PatchException("Settings' Turbo row does not take (Z...I)")
            }
            val rowCall = row.descriptor()
            bridge(Ext(UPSELLS, "drawTurboRow"), rowCall)
            for (caller in callersOf(rowCall)) hook(caller, Hook.ReplaceCalls(rowCall, Ext(UPSELLS, "turboRow")))
        }
        applyFeature(Registry.signedOut) {
            // The routing first records the destination (its third argument, an enum that keeps its names and its
            // getRequiresLogin()) with a call of its own class, then asks the account manager whether you are
            // signed in (its first call returning a bare boolean) and sends you to the login screen when you are not.
            val route = find(destinationRoute)
            val method = route.method
            if (method.parameterTypes.size != 3) throw PatchException("the routing does not take three arguments")
            val destination = method.parameterTypes[2].toString()
            val record = route.firstCall(listOf(destination), "V")
            if (record.definingClass != method.definingClass) throw PatchException("the routing does not record its destination first")
            val signedIn = route.firstCall(listOf(), "Z").descriptor()
            bridge(Ext(SIGNED_OUT, "signedIn"), signedIn)
            bridge(Ext(SIGNED_OUT, "requiresLogin"), "$destination->getRequiresLogin()Z")
            hook(mutableMethod(record), Hook.SkipIf(Ext(SIGNED_OUT, "routing"), listOf(Arg.Param(0)), Result.Void))
            hook(method, Hook.ReplaceCalls(signedIn, Ext(SIGNED_OUT, "asSignedIn")))
            // Once routed, the main screen asks the same question to choose between its tabs and the login wall: the
            // one time it asks before it makes the wall's route. Its tabs have Twitch's own signed-out mode. On 32.1.0
            // the choice sits in the screen's onCreate, which asks again later for other things (its profile button).
            val form = find(mainScreenForm)
            val code = form.method.implementation!!.instructions.toList()
            val wall = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "navigation_controller" }
            val asks = code.indices.filter { it < wall && ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == signedIn }
            val ask = asks.singleOrNull() ?: throw PatchException("the main screen asks whether you are signed in ${asks.size} times before its login wall")
            // The call itself is replaced, so the extension also learns the account manager there: a main screen opened
            // without the routing (the app's process made again) still tells multiview's swap whether links go to login.
            hook(form.method, Hook.ReplaceCalls(signedIn, Ext(SIGNED_OUT, "showTabs"), at = ask))
        }

        // These work from the app's start (the core start hook calls them) on the screens' views.
        applyFeature(Registry.amoled) { startWithApp() }
        // Right after signing up, the landing screen offers Turbo once more, handing the offer to the Turbo router (the
        // call that takes the offer's screen). A part of its own because it needs a target.
        applyFeature(Registry.upsellsSignup) {
            val offer = find(turboSignupOffer).method
            val open = offer.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .filter { call -> call.returnType == "V" && call.parameterTypes.any { it.toString() == TURBO_SCREEN } }
                .map { it.descriptor() }.distinct().singleOrNull() ?: throw PatchException("the offer after signing up is not one call of the Turbo router")
            bridge(Ext(UPSELLS, "offerTurbo"), open)
            hook(offer, Hook.ReplaceCalls(open, Ext(UPSELLS, "signup")))
        }
        applyFeature(Registry.hideBits) { startWithApp() }
        // Get Bits above the chat is a Compose button of the chat's header, put in as the buttons' eligibility (one
        // class, made by one lambda R8 merged with others) allows. A feature of its own because it needs a target: when
        // Twitch moves it, only Get Bits above the chat comes back. Its constructor takes what its toString prints, in
        // that order, and stores each where the toString reads it.
        applyFeature(Registry.hideBitsHeader) {
            val eligibility = find(chatHeaderEligibility)
            val type = eligibility.method.definingClass
            val fields = listOf("ButtonsEligibilityState(followState=", ", subscriptionState=", ", promoDiscount=", ", isBitsButtonEnabled=", ", canShowUpgradeButton=")
                .map(eligibility::fieldAfter)
            val types = fields.map { it.substringAfter(':') }
            if (types[3] != "Z" || types[4] != "Z") throw PatchException("the chat header's eligibility lost its switches")
            val constructor = classDefBy(type).methods.singleOrNull { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == types }
                ?: throw PatchException("the chat header's eligibility is not made from what it prints")
            val code = constructor.implementation ?: throw PatchException("the chat header's eligibility has no constructor code")
            val first = code.registerCount - types.size
            val stored = code.instructions.filter { it.opcode.name.startsWith("iput") }.associate { put ->
                val reference = (put as ReferenceInstruction).reference as FieldReference
                "${reference.definingClass}->${reference.name}:${reference.type}" to (put as TwoRegisterInstruction).registerA - first
            }
            if (fields.indices.any { stored[fields[it]] != it }) throw PatchException("the chat header's eligibility stores its parameters elsewhere")
            listOf("followOf", "subscriptionOf", "promotionOf", "bitsOf", "upgradeOf").zip(fields).forEach { (stub, field) -> bridge(Ext(BITS, stub), field) }
            bridge(Ext(BITS, "eligibility"), "$type-><init>(${types.joinToString("")})V")
            hook(makerOf(type), Hook.ReplaceReturn(Ext(BITS, "header")))
        }
        // Follow above the chat is drawn by the same Compose chat header from ButtonsEligibilityState.followState
        // (ChannelFollowState, whose canFollow controls whether Follow shows). Uses hideBitsHeader's hook without
        // adding any target to it (T2); its bridges are read from ChannelFollowState's toString and constructor.
        applyFeature(Registry.hideChatFollow) {
            usesSharedHooks(Registry.hideBitsHeader.id)
            val eligibility = find(chatHeaderEligibility)
            val followType = eligibility.fieldAfter("ButtonsEligibilityState(followState=").substringAfter(':')
            val followClass = classDefBy(followType)
            val toString = followClass.methods.singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }
                ?: throw PatchException("the chat header's follow state has no toString")
            val followFields = listOf("ChannelFollowState(canFollow=", ", isFollowing=", ", channelNotificationsEnabled=", ", notificationsSettingsState=", ", channelId=")
                .map { fieldAfter(toString, it, ::classDefByOrNull) }
            val followTypes = followFields.map { it.substringAfter(':') }
            if (followTypes[0] != "Z" || followTypes[1] != "Z" || followTypes[2] != "Z") {
                throw PatchException("the chat header's follow state lost its switches")
            }
            val constructor = followClass.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == followTypes }
                ?: throw PatchException("the chat header's follow state is not made from what it prints")
            val code = constructor.implementation ?: throw PatchException("the chat header's follow state has no constructor code")
            val first = code.registerCount - followTypes.size
            val stored = code.instructions.filter { it.opcode.name.startsWith("iput") }.associate { put ->
                val reference = (put as ReferenceInstruction).reference as FieldReference
                "${reference.definingClass}->${reference.name}:${reference.type}" to (put as TwoRegisterInstruction).registerA - first
            }
            if (followFields.indices.any { stored[followFields[it]] != it }) {
                throw PatchException("the chat header's follow state stores its parameters elsewhere")
            }
            listOf("canFollowOf", "isFollowingOf", "notificationsOf", "notificationsStateOf", "channelIdOf")
                .zip(followFields).forEach { (stub, field) -> bridge(Ext(BITS, stub), field) }
            bridge(Ext(BITS, "followState"), "$followType-><init>(${followTypes.joinToString("")})V")
        }
        // The paid promotion banner under the player is a view, hidden from the app's start by its resource name.
        applyFeature(Registry.hidePaidPromotion) { startWithApp() }
        // The same words among a stream's or video's details are drawn when its model says it is sponsored. Each model
        // answers through its getter and a data class's componentN() that R8 may have kept beside it: every no-argument
        // method of the model that returns the field the getter reads, and nothing else. A part of its own because it
        // needs targets.
        applyFeature(Registry.hidePaidPromotionLabel) {
            for (target in listOf(streamSponsored, videoSponsored)) {
                val getter = find(target).method
                val field = getter.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .singleOrNull() ?: throw PatchException("${getter.definingClass}'s getter reads no single field")
                val reads = classDefBy(getter.definingClass).methods.filter { method ->
                    method.parameterTypes.isEmpty() && method.returnType == getter.returnType && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.implementation?.instructions?.map { it.opcode }?.let { it == listOf(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT) } == true &&
                        ((method.implementation!!.instructions.first() as ReferenceInstruction).reference as FieldReference).let {
                            it.definingClass == field.definingClass && it.name == field.name
                        }
                }
                if (reads.none { it.name == getter.name }) throw PatchException("${getter.definingClass}'s getter does more than read its field")
                for (read in reads) hook(mutableClassDefBy(getter.definingClass).methods.single { it.name == read.name && it.parameterTypes.isEmpty() },
                    Hook.ReplaceReturn(Ext(PAID_PROMOTION, "label")))
            }
        }
        applyFeature(Registry.navBar) { startWithApp() }
        // The channels on the app icon are Android's shortcuts, published from the app's start and the settings screen.
        applyFeature(Registry.appShortcuts) { startWithApp() }
        // The favorite channels are looked at by a job of ViolaTV's own (watchManifestPatch), scheduled from the app's start.
        applyFeature(Registry.watch) { startWithApp() }
        applyFeature(Registry.quietHaptics) {
            // Through 32.2.0 (Expo V1), one void method plays every pattern and a static map holds the notice types.
            // From 32.3.0 (Expo V2), HapticsModule splits notices (notificationAsync) and taps (impactAsync,
            // selectionAsync, performHapticsAsync) into suspend functions whose coroutine callers ignore the
            // non-SUSPENDED result and return Unit.INSTANCE.
            val play = find(expoHapticsPlay).method
            if (play.returnType == "V") {
                val table = find(expoHapticsNotices).method.definingClass
                val notices = classDefBy(table).fields.singleOrNull { it.type == "Ljava/util/Map;" && AccessFlags.STATIC.isSet(it.accessFlags) }
                    ?: throw PatchException("Expo's notice types are not one static map")
                bridge(Ext(QUIET_HAPTICS, "noticeTypes"), "$table->${notices.name}:Ljava/util/Map;")
                hook(play, Hook.SkipIf(Ext(QUIET_HAPTICS, "expo"), listOf(Arg.Param(0)), Result.Void))
            } else {
                val methods = mutableClassDefBy(play.definingClass).methods
                val impact = methods.singleOrNull { it.name == "impactAsync" && it.returnType == "Ljava/lang/Object;" && it.parameterTypes.size == 2 }
                    ?: throw PatchException("Expo HapticsModule has no single impactAsync")
                val selection = methods.singleOrNull { it.name == "selectionAsync" && it.returnType == "Ljava/lang/Object;" && it.parameterTypes.size == 1 }
                    ?: throw PatchException("Expo HapticsModule has no single selectionAsync")
                val perform = methods.singleOrNull { it.name == "performHapticsAsync" && it.returnType == "Ljava/lang/Object;" && it.parameterTypes.size == 2 }
                    ?: throw PatchException("Expo HapticsModule has no single performHapticsAsync")
                hook(play, Hook.SkipIf(Ext(QUIET_HAPTICS, "expo"), listOf(Arg.Param(0)), Result.Null))
                hook(impact, Hook.SkipIf(Ext(QUIET_HAPTICS, "vibration"), listOf(), Result.Null))
                hook(selection, Hook.SkipIf(Ext(QUIET_HAPTICS, "vibration"), listOf(), Result.Null))
                hook(perform, Hook.SkipIf(Ext(QUIET_HAPTICS, "vibration"), listOf(), Result.Null))
            }
            for (vibrate in listOf(reactNativeVibrate, reactNativeVibratePattern)) {
                hook(find(vibrate).method, Hook.SkipIf(Ext(QUIET_HAPTICS, "vibration"), listOf(), Result.Void))
            }
        }

        applyFeature(Registry.startTab) {
            // The routing turns its destination (an enum, Default for "nowhere in particular") into the number it hands
            // the main screen, with the only Enum.ordinal() call in it; before that it records the destination with a
            // call of its own class, which notes whether you are signed in (signed out, Home has no Following). The
            // routing's calls were read before feature G1 replaced its "signed in?" call.
            val route = routing.get()
            bridge(Ext(START_TAB, "managerOf"), route.manager)
            bridge(Ext(START_TAB, "signedIn"), route.signedIn)
            bridge(Ext(START_TAB, "recordAt"), route.record)
            hook(route.method, Hook.ReplaceCalls(route.record, Ext(START_TAB, "record")))
            hook(route.method, Hook.ReplaceCalls(ENUM_ORDINAL, Ext(START_TAB, "ordinal")))
        }

        applyFeature(Registry.exactCounts) {
            // Every count of the Android screens goes through one shortener: an ICU compact format, or for
            // German its own "%.1f Tsd." (two String.format calls, the only ones in it).
            val shortener = find(compactCount).method
            hook(shortener, Hook.ReplaceCalls("Landroid/icu/text/NumberFormat;->format(J)Ljava/lang/String;", Ext(EXACT_COUNTS, "compact")))
            hook(shortener, Hook.ReplaceCalls("Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;", Ext(EXACT_COUNTS, "german")))
        }

        applyFeature(Registry.matureWarning) {
            hook(find(matureWarningSeen).method, Hook.SkipIf(Ext(MATURE, "seen"), listOf(), Result.Bool(true)))
            bridge(Ext(MATURE, "tagsOf"), find(matureContentState).fieldAfter("MatureContent(matureContentTagNames="))
            bridge(Ext(MATURE, "rootOf"), "$BASE_VIEW_DELEGATE->b:Landroid/view/View;")
            hook(find(contentLabel).method, Hook.SkipIf(Ext(MATURE, "label"), listOf(Arg.This, Arg.Param(0)), Result.Void))
        }

        applyFeature(Registry.hideHomeSections) {
            // The Live tab goes through Home's shared hooks.
            usesSharedHooks(Registry.homeTabs.id)
            hook(find(homeStoriesFlag).method, Hook.ReplaceCalls(BUNDLE_GET_BOOLEAN, Ext(HOME_SECTIONS, "flag")))
            // A section of Following holds its items in its single (List) constructor; emptying the list hides both its
            // header (which checks isEmpty()) and its items (which tablet Following draws straight from the list: Q21-6).
            for ((section, ext) in listOf(followingResumeWatching to "resumeWatching", followingOffline to "offline", followingRecommended to "recommended")) {
                val type = find(section).method.definingClass
                val ctor = mutableClassDefBy(type).methods.singleOrNull {
                    it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
                } ?: throw PatchException("$type has no single (List) constructor")
                hook(ctor, Hook.ReplaceParam(0, Ext(HOME_SECTIONS, ext)))
            }

            // Recaps: a feed item's recap (removed from FeedItems in 32.5.0), the shelf in front of the Live feed, a channel page's shelf.
            if (count(feedRecap) > 0) {
                val recapType = find(feedRecap).method.definingClass
                val recap = makerOf(recapType)
                if (recap.returnType != recapType) throw PatchException("the recap's maker does not return it")
                hook(recap, Hook.ReplaceReturn(Ext(HOME_SECTIONS, "recap")))
            }
            val shelf = find(homeRecapsShelf).method
            val join = shelf.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.filter {
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Collection;", "Ljava/lang/Iterable;") && it.returnType == "Ljava/util/ArrayList;"
            }.map { it.descriptor() }.distinct().singleOrNull() ?: throw PatchException("the Live feed has no single join of its items")
            bridge(Ext(HOME_SECTIONS, "join"), join)
            hook(shelf, Hook.ReplaceCalls(join, Ext(HOME_SECTIONS, "feedItems")))
            val channel = find(channelRecapsShelf).method
            val instructions = channel.implementation!!.instructions.toList()
            val key = instructions.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "streamRecapsShelfKey" }
            val draw = instructions.drop(key + 1).asSequence().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .firstOrNull { it.returnType == "V" && it.parameterTypes.take(2).map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/util/List;") }
                ?.descriptor() ?: throw PatchException("the channel page draws no shelf after its recaps key")
            bridge(Ext(HOME_SECTIONS, "shelf"), draw)
            hook(channel, Hook.ReplaceCalls(draw, Ext(HOME_SECTIONS, "channelShelf")))

            // The React Native home's answers come through React Native's shared hooks.
            usesSharedHooks(Registry.rnAnswers.id)
        }

        applyFeature(Registry.hideRecommended) {
            // The feed's later pages and a category's pages come through React Native's shared hooks; the feed's
            // first page, fetched ahead by the app, is handed to the feed as text, either as the feed is made (ready
            // by then) or when it comes (the feed waits for it). Both ways go.
            usesSharedHooks(Registry.rnAnswers.id)
            // Twitch before 30.9.1 fetches no page ahead.
            if (count(feedPreload) > 0) {
                hook(find(feedPreload).method, Hook.ReplaceReturn(Ext(RECOMMENDATIONS, "preload")))
                hook(find(feedPreloadAwait).method, Hook.ReplaceReturn(Ext(RECOMMENDATIONS, "preload")))
            }
        }

        applyFeature(Registry.followingOrder) {
            // The live channels you follow come in answers through React Native's shared hooks, and nowhere else.
            usesSharedHooks(Registry.rnAnswers.id)
        }

        applyFeature(Registry.continueWatching) {
            // Continue Watching comes in answers through React Native's shared hooks, and nowhere else.
            usesSharedHooks(Registry.rnAnswers.id)
        }

        applyFeature(Registry.hideClips) {
            // Home's Clips tab goes through Home's shared hooks.
            usesSharedHooks(Registry.homeTabs.id)
            // A channel page's tabs are the entries of its tab enum, taken once in the constructor of the class
            // that names the tabs, which also keeps the page's arguments.
            val owner = find(channelTabNames).method.definingClass
            val made = mutableClassDefBy(owner).methods.singleOrNull { it.name == "<init>" } ?: throw PatchException("$owner has no single constructor")
            val bundle = made.parameterTypes.map(CharSequence::toString).let { params ->
                params.indexOf("Landroid/os/Bundle;").takeIf { it >= 0 && params.lastIndexOf("Landroid/os/Bundle;") == it }
            } ?: throw PatchException("$owner is not made with one Bundle")
            val entries = made.implementation!!.instructions.toList().let { code ->
                code.indices.singleOrNull { i ->
                    ((code[i] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.name == "getEntries" && it.parameterTypes.isEmpty() && it.returnType == ENUM_ENTRIES
                    } == true
                }?.plus(1)?.takeIf { code.getOrNull(it)?.opcode == Opcode.MOVE_RESULT_OBJECT }
            } ?: throw PatchException("$owner does not take its tabs from one getEntries()")
            hook(made, Hook.ReplaceResult(entries, Ext(CLIPS, "channelTabs"), listOf(Arg.Value, Arg.Param(bundle))))
        }
    }
}


/**
 * The routing to a destination, as feature G8 reads it: the method, its record of the destination (a call of its own
 * class taking the destination), its account manager's "signed in?" and the field of its own it reads the manager
 * from. Its Enum.ordinal() call, which numbers the destination, is the only one in it.
 */
private class Routing(val method: MutableMethod, val record: String, val signedIn: String, val manager: String)

private fun BytecodePatchContext.routing(): Routing {
    val route = find(destinationRoute)
    val code = route.method.implementation!!.instructions.toList()
    val ordinals = code.count { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == ENUM_ORDINAL }
    if (ordinals != 1) throw PatchException("the routing numbers its destination $ordinals times")
    val destination = route.method.parameterTypes.lastOrNull()?.toString() ?: throw PatchException("the routing takes no destination")
    val record = route.firstCall(listOf(destination), "V")
    if (record.definingClass != route.method.definingClass) throw PatchException("the routing does not record its destination first")
    val signedIn = route.firstCall(listOf(), "Z")
    val ask = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? MethodReference) == signedIn }
    val receiver = (code[ask] as FiveRegisterInstruction).registerC
    val read = (ask - 1 downTo 0).firstOrNull {
        code[it].opcode == Opcode.IGET_OBJECT && (code[it] as TwoRegisterInstruction).registerA == receiver
    } ?: throw PatchException("the routing reads its account manager from no field of its own")
    val manager = (code[read] as ReferenceInstruction).reference as FieldReference
    if (manager.definingClass != route.method.definingClass) throw PatchException("the routing's account manager is not its own field")
    return Routing(route.method, record.descriptor(), signedIn.descriptor(), "${manager.definingClass}->${manager.name}:${manager.type}")
}
