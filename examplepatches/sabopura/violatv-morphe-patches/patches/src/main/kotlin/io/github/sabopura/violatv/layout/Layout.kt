package io.github.sabopura.violatv.layout

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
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
import io.github.sabopura.violatv.targets.callersOf
import io.github.sabopura.violatv.targets.chatHeaderButtons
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
import io.github.sabopura.violatv.targets.channelRecapsShelf
import io.github.sabopura.violatv.targets.firstCall
import io.github.sabopura.violatv.targets.firstUseOf
import io.github.sabopura.violatv.targets.mainScreenForm
import io.github.sabopura.violatv.targets.makerOf
import io.github.sabopura.violatv.targets.mutableMethod
import io.github.sabopura.violatv.targets.streamButtons
import io.github.sabopura.violatv.targets.turboRow
import io.github.sabopura.violatv.targets.turboStartRoute

private const val UPSELLS = "Lio/github/sabopura/violatv/layout/Upsells;"
private const val SIGNED_OUT = "Lio/github/sabopura/violatv/layout/SignedOut;"
private const val EXACT_COUNTS = "Lio/github/sabopura/violatv/layout/ExactCounts;"
private const val MATURE = "Lio/github/sabopura/violatv/layout/MatureContent;"
private const val START_TAB = "Lio/github/sabopura/violatv/layout/StartTab;"
private const val ENUM_ORDINAL = "Ljava/lang/Enum;->ordinal()I"
private const val HOME_SECTIONS = "Lio/github/sabopura/violatv/layout/HomeSections;"
private const val CLIPS = "Lio/github/sabopura/violatv/layout/Clips;"
private const val BUNDLE_GET_BOOLEAN = "Landroid/os/BaseBundle;->getBoolean(Ljava/lang/String;)Z"
private const val ENUM_ENTRIES = "Lkotlin/enums/EnumEntries;"
private const val BASE_VIEW_DELEGATE = "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"

@Suppress("unused")
val layoutPatch = bytecodePatch(name = Group.INTERFACE.patchName, description = Group.INTERFACE.description) {
    compatibleWith(TWITCH)
    // Hide parts of Home and Hide Clips work through Home's shared hooks, a core feature.
    dependsOn(ledgerPatch, violaTvPatch)

    execute {
        applyFeature(Registry.upsells) {
            // The Turbo offers of React Native's screens come in their answers, through React Native's shared
            // hooks; without them, the rest of this feature still works.
            usesSharedHooks(Registry.rnAnswers.id, optional = true)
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
            // Once routed, the main screen asks the same question to choose between its tabs and the login wall;
            // its tabs have Twitch's own signed-out mode.
            val form = find(mainScreenForm)
            if (form.firstCall(listOf(), "Z").descriptor() != signedIn) throw PatchException("the main screen does not ask whether you are signed in first")
            hook(form.method, Hook.ReplaceCalls(signedIn, Ext(SIGNED_OUT, "showTabs")))
        }

        // These work from the app's start (the core start hook calls them) on the screens' views.
        applyFeature(Registry.amoled) { startWithApp() }
        applyFeature(Registry.hideBits) { startWithApp() }
        applyFeature(Registry.navBar) { startWithApp() }

        applyFeature(Registry.startTab) {
            // The routing turns its destination (an enum, Default for "nowhere in particular") into the number
            // it hands the main screen, with the only Enum.ordinal() call in it.
            val route = find(destinationRoute)
            val ordinals = route.method.implementation!!.instructions.count {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == ENUM_ORDINAL
            }
            if (ordinals != 1) throw PatchException("the routing numbers its destination $ordinals times")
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
            // A section of Following answers "am I empty?" with its one ()Z method; Following leaves out an empty one.
            for ((section, ext) in listOf(followingResumeWatching to "resumeWatching", followingOffline to "offline", followingRecommended to "recommended")) {
                val type = find(section).method.definingClass
                val empty = mutableClassDefBy(type).methods.singleOrNull {
                    it.returnType == "Z" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
                } ?: throw PatchException("$type has no single ()Z")
                hook(empty, Hook.SkipIf(Ext(HOME_SECTIONS, ext), listOf(), Result.Bool(true)))
            }

            // Recaps: a feed item's recap (made by its one maker), the shelf in front of the Live feed, a channel page's shelf.
            val recapType = find(feedRecap).method.definingClass
            val recap = makerOf(recapType)
            if (recap.returnType != recapType) throw PatchException("the recap's maker does not return it")
            hook(recap, Hook.ReplaceReturn(Ext(HOME_SECTIONS, "recap")))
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
