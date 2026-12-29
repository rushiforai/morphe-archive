/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.exoty

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.belote.game.keepConnection
import app.smtgpm.patches.belote.misc.gms.microGSupport
import app.smtgpm.patches.belote.misc.orientation.rotateLandscape
import app.smtgpm.patches.belote.shared.il2cpp.Arm64
import app.smtgpm.patches.belote.shared.il2cpp.Il2Cpp
import app.smtgpm.patches.shared.AD_ID_PERMISSIONS
import app.smtgpm.patches.shared.FIREBASE_PRIVACY_FLAGS
import app.smtgpm.patches.shared.manifestPrivacyPatch
import java.io.RandomAccessFile

private const val PACKAGE = "com.gampark.belote"
private const val RET = 0xd65f03c0.toInt()
private const val FALSE = 0x2a1f03e0

private val exoty = Compatibility(
    name = "Exoty Belote",
    packageName = PACKAGE,
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x1B5E20,
    signatures = setOf("c1b4eeac87db4fe1fda1c42820084af623f954ce85e09a36dbb6182d2dd4b4bf"),
    targets = listOf(
        AppTarget(version = "7.6.0", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 7823), description = "APKPure arm64-v8a"),
        AppTarget(version = null, isExperimental = true, description = "Untested version. Requires arm64-v8a."),
    ),
)

private class Edits(val game: Il2Cpp) {
    val words = mutableMapOf<Long, Int>()

    fun write(pc: Long, vararg instructions: Int) {
        instructions.forEachIndexed { index, word ->
            val address = pc + index * 4
            check(address in game.elf.text && words.put(address, word) == null) { "Invalid or overlapping edit at $address" }
        }
    }

    fun replace(type: String, name: String, args: Int = 0, vararg instructions: Int = intArrayOf(RET)) {
        val pc = game.method(type, name, args)
        check(game.methodEnd(pc) >= pc + instructions.size * 4) { "$type.$name is too short" }
        write(pc, *instructions)
    }

    // Reuse the body of a disabled analytics method, leaving its entry as a no-op.
    fun space(type: String, name: String, args: Int, size: Int): Long {
        val pc = game.method(type, name, args)
        check(game.methodEnd(pc) >= pc + 4 + size * 4) { "$type.$name has insufficient space" }
        write(pc, RET)
        return pc + 4
    }
}

private fun ResourcePatchContext.edit(block: Edits.() -> Unit) {
    val lib = get("lib/arm64-v8a/libil2cpp.so")
    if (!lib.isFile) throw PatchException("Select the full Exoty XAPK with the arm64-v8a split")
    val game = Il2Cpp(lib.readBytes(), get("assets/bin/Data/Managed/Metadata/global-metadata.dat").readBytes())
    val edits = Edits(game).apply(block)
    RandomAccessFile(lib, "rw").use { file ->
        edits.words.forEach { (pc, word) ->
            file.seek(game.elf.v2o(pc).toLong())
            file.writeInt(Integer.reverseBytes(word))
        }
    }
}

@Suppress("unused")
val dailyPatch = rawResourcePatch(
    name = "Claim daily login automatically",
    description = "Collect the standard daily reward when available, without the video multiplier.",
    default = true,
) {
    compatibleWith(exoty)
    execute {
        edit {
            val type = "Com.Exoty.WebService.DailyLogin.DailyLoginManager"
            val notify = game.method(type, "PushDefaultNotification", 0)
            val receive = game.method(type, "Receive", 0)
            val tail = game.code(game.method(type, "OnLoad", 1)).singleOrNull { (pc, word) ->
                word == Arm64.encodeB(pc, notify)
            }?.first ?: throw PatchException("DailyLoginManager.OnLoad notification tail changed")
            // Reuse the game's getters' field loads, changing only the destination/base registers.
            val info = game.elf.word(game.method(type, "get_Info", 0))
            val available = game.elf.word(game.method("Com.Exoty.WebService.DailyLogin.DailyLoginInfo", "get_CanReceive", 0))
            check(info and 0xffc003ff.toInt() == 0xf9400000.toInt() && available and 0xffc003ff.toInt() == 0x39400000) {
                "Daily login getters changed"
            }
            val stub = space(type, "TrackReceiveReward", 0, 6)
            write(tail, Arm64.encodeB(tail, stub))
            write(
                stub,
                info or 8, // ldr x8, [x0, #Info]
                0xb4000088.toInt(), // cbz x8, fallback
                available or 0x108, // ldrb w8, [x8, #CanReceive]
                0x34000048, // cbz w8, fallback
                Arm64.encodeB(stub + 16, receive),
                Arm64.encodeB(stub + 20, notify),
            )
        }
    }
}

@Suppress("unused")
val questPatch = rawResourcePatch(
    name = "Claim completed quests automatically",
    description = "Collect standard rewards when the game reports a newly completed quest.",
    default = true,
) {
    compatibleWith(exoty)
    execute {
        edit {
            val type = "Com.Exoty.WebService.Quest.QuestManager"
            val complete = game.method(type, "OnComplete", 1)
            val claim = game.method(type, "ClaimReward", 1)
            val start = game.method(type, "CheckQuestComplete", 1)
            val call = game.code(start).singleOrNull { (pc, word) -> Arm64.blTarget(word, pc) == complete }?.first
                ?: throw PatchException("Quest completion event changed")
            // Preserve OnComplete. At its loop back edge x19 still holds the manager and w20 the quest id.
            val back = game.elf.word(call + 4)
            val loop = call + 4 + ((back shl 6) shr 4) // sign-extend imm26 and scale by four
            check(game.elf.word(call - 8) == 0xaa1303e0.toInt() && game.elf.word(call - 4) == 0x2a1403e1 &&
                back ushr 26 == 5 && loop in start until call
            ) { "Quest completion loop changed" }
            val stub = space("GameLogic.Quest.QuestController", "TrackClaimQuest", 2, 5)
            write(call + 4, Arm64.encodeB(call + 4, stub))
            write(
                stub,
                game.elf.word(call - 8), game.elf.word(call - 4),
                0xaa1f03e2.toInt(), // mov x2, xzr (MethodInfo)
                Arm64.encodeB(stub + 12, claim) or Int.MIN_VALUE, // bl
                Arm64.encodeB(stub + 16, loop),
            )
        }
    }
}

@Suppress("unused")
val adsPatch = rawResourcePatch(
    name = "Remove full-screen ads",
    description = "Stop interstitial requests. Optional rewarded videos remain available.",
    default = true,
) {
    compatibleWith(exoty)
    execute {
        edit {
            for (provider in listOf("Max", "PeakBid")) {
                val type = "GameLogic.Plugin.$provider.${provider}Adapter"
                replace(type, "FetchInterstitial")
                replace(type, "IsInterstitialReady", 0, FALSE, RET)
            }
            replace("GameLogic.Plugin.Ads.AdsController", "IsInterstitialReady", 0, FALSE, RET)
        }
    }
}

private val privacy = manifestPrivacyPatch(
    PACKAGE,
    permissions = AD_ID_PERMISSIONS,
    metaData = FIREBASE_PRIVACY_FLAGS + mapOf(
        "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
        "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
    ),
)

@Suppress("unused")
val privacyPatch = rawResourcePatch(
    name = "Disable analytics and tracking",
    description = "Disable Adjust and GameAnalytics startup, Firebase analytics, automatic Facebook events and advertising IDs.",
    default = true,
) {
    compatibleWith(exoty)
    dependsOn(privacy)
    execute {
        edit {
            replace("GameLogic.Plugin.Adjust.AdjustAdapter", "InitializeSDK")
            replace("GameLogic.Plugin.Adjust.AdjustAdapter", "get_IsActive", 0, FALSE, RET)
            replace("GameLogic.Plugin.Adjust.AdjustAdapter", "TrackEvent", 1)
            replace("GameLogic.Plugin.Adjust.AdjustAdapter", "TrackAdRevenue", 4)
            for (name in listOf("TrackBusinessEvent", "TrackResourceSink", "TrackResourceSource")) {
                replace("GameLogic.Plugin.GameAnalytics.GameAnalyticsAdapter", name, 4)
            }
            replace("GameLogic.Plugin.GameAnalytics.GameAnalyticsAdapter", "Initialize")
            for (args in 1..2) replace("GameLogic.Plugin.GameAnalytics.GameAnalyticsAdapter", "TrackEvent", args)
            for (args in 1..3) replace("GameLogic.Plugin.Firebase.FirebaseAdapter", "TrackEvent", args)
        }
    }
}

@Suppress("unused")
val videosPatch = rawResourcePatch(
    name = "Disable rewarded videos",
    description = "Stop loading optional video ads. Video bonuses will be unavailable.",
    default = false,
) {
    compatibleWith(exoty)
    execute {
        edit {
            for (provider in listOf("Max", "PeakBid")) {
                val type = "GameLogic.Plugin.$provider.${provider}Adapter"
                replace(type, "FetchVideo")
                replace(type, "IsVideoReady", 0, FALSE, RET)
            }
            replace("GameLogic.Plugin.Ads.AdsController", "IsVideoReady", 0, FALSE, RET)
        }
    }
}

@Suppress("unused")
val rewardSpeedPatch = rawResourcePatch(
    name = "Speed up reward animations",
    description = "Shorten both reward counters from one second to a quarter second.",
    default = true,
) {
    compatibleWith(exoty)
    execute {
        edit {
            // The third 1.0f is the sequence speed, which must stay unchanged.
            val animation = game.code(game.method("*.AnimatedReward", "StartAnimation", 0))
            val loads = animation.filter { (_, word) -> Arm64.fmovS(word) == (0 to 1f) }
            val tween = game.type("DG.Tweening.DOTween")
            val targets = game.meta.methods(tween).filter { it.name == "To" && it.argc == 4 }.indices.map {
                game.method(tween.fullName, "To", 4, it + 1)
            }
            val durations = loads.filter { (pc, _) ->
                Arm64.blTarget(game.elf.word(pc + 20), pc + 20) in targets
            }
            check(durations.size == 2) { "AnimatedReward DOTween durations changed" }
            for ((pc, _) in durations) write(pc, Arm64.encodeFmovS(0, 0.25f))
        }
    }
}

@Suppress("unused")
val exotyKeepConnectionPatch = keepConnection(exoty)

@Suppress("unused")
val exotyMicroGSupportPatch = microGSupport(exoty, PACKAGE, "935b026ff6cfdeace25ec26af6996bc426da9d9f")

@Suppress("unused")
val exotyRotateLandscapePatch = rotateLandscape(exoty, "Lcom/google/firebase/MessagingUnityPlayerActivity;")

@Suppress("unused")
val skipTutorialPatch = rawResourcePatch(
    name = "Skip first-run tutorial",
    description = "Go straight to the lobby without the welcome cinematic or guided first game.",
    default = true,
) {
    compatibleWith(exoty)
    execute {
        edit {
            val type = "GameLogic.Tutorial.TutorialController"
            val skip = game.method(type, "SkipTutorial", 0)
            val getter = game.method(type, "get_SkippedTutorial", 0)
            val flag = Arm64.ldrb(game.elf.word(getter))
            val store = game.elf.word(skip + 4)
            // Confirm the game's Skip button sets this exact flag, including inlined readers.
            check(flag != null && flag.first == 0 && game.elf.word(skip) == 0x52800028 &&
                store == (0x39000008 or (flag.second shl 10)) && game.elf.word(skip + 8) == RET
            ) { "TutorialController.SkipTutorial changed" }
            val eligible = game.method(type, "get_IsEligible", 0)
            val available = game.method("GameLogic.Tutorial.Validate.TutorialValidateController", "get_IsAvailable", 0)
            for (method in listOf(eligible, available, game.method(type, "get_Stage", 0), game.method(type, "get_IsNew", 0))) {
                check(game.code(method).any { Arm64.ldrb(it.second)?.second == flag.second }) {
                    "Tutorial eligibility no longer checks SkippedTutorial"
                }
            }

            // Preserve all constructor work and the tail call to the base class. The unused
            // getter body holds the two original SkipTutorial instructions and a tail branch.
            val base = game.method("UnityGameDK.Runtime.GameDKController", ".ctor", 0)
            val tail = game.code(game.method(type, ".ctor", 0)).singleOrNull { (pc, word) ->
                word == Arm64.encodeB(pc, base)
            }?.first ?: throw PatchException("TutorialController constructor changed")
            check(game.methodEnd(eligible) >= eligible + 20) { "Tutorial eligibility getter is too short" }
            write(eligible, FALSE, RET, game.elf.word(skip), store, Arm64.encodeB(eligible + 16, base))
            write(tail, Arm64.encodeB(tail, eligible + 8))
        }
    }
}

@Suppress("unused")
val promotionsPatch = rawResourcePatch(
    name = "Hide purchase promotions",
    description = "Hide automatic offers, post-game promotions, lobby sales widgets and the shop promotion badge.",
    default = true,
) {
    compatibleWith(exoty)
    execute {
        edit {
            val promotions = "Com.Exoty.WebService.Promotion.PromotionManager"
            replace(promotions, "ShowPromotionPopup")
            replace(promotions, "GetUnseenShopPromotion", 0, FALSE, RET)
            replace("GameLogic.StarterPack.StarterPackController", "ShowPopup", 1)

            // The one-argument overload rotates ads, scratch cards and slots. The event
            // handler opens a sale. Leave the generic popup dispatcher and shop untouched.
            for (args in 1..2) replace("GameLogic.Popup.PostGamePopupController", "OnShowPopup", args)

            // Use each widget's own Hide path so the initial layout and later refreshes agree.
            for (widget in listOf(
                "PromotionWidget", "SpecialPromotionWidget", "StarterPackWidget",
                "MiniProgressivePromotionWidget", "ProgressivePromotionWidget", "PiggyBankWidget",
            )) {
                val type = "GameLogic.View.$widget"
                val refresh = if (widget == "PiggyBankWidget") "UpdateData" else "CheckPromotion"
                val start = game.method(type, refresh, 0)
                val hide = game.method(type, "Hide", 0)
                check(start != hide) { "$widget refresh and Hide share code" }
                write(start, Arm64.encodeB(start, hide))
            }
        }
    }
}
