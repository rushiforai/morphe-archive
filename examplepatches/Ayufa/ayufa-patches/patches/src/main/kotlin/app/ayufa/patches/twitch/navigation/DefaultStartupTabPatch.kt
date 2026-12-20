package app.ayufa.patches.twitch.navigation

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_FEATURES
import app.ayufa.patches.twitch.shared.TWITCH_SETTINGS
import app.ayufa.util.parameterRegister
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val HOME_PAGE = "Ltv/twitch/android/models/feed/DiscoveryFeedPage;"

internal object PatchedStartupTabFingerprint : Fingerprint(
    definingClass = TWITCH_SETTINGS,
    name = "patchedStartupTab",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object DestinationRouterFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("destinationOrdinal", "intent_router"),
    custom = { method, _ -> method.parameterTypes.size == 3 && method.parameterTypes[1].toString() == "Landroid/os/Bundle;" },
)

internal object FeedInitialPropsFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/feature/discovery/feed/rn/feed/DiscoveryFeedRNInitialPropsBuilder;",
    name = "buildFeedMountProps",
    returnType = "Ltv/twitch/android/feature/discovery/feed/rn/runtime/TwitchRNMountProps;",
    strings = listOf("discovery-feed"),
    custom = { method, _ ->
        method.parameterTypes.size == 11 &&
            method.parameterTypes[0].toString() == "Z" &&
            (1..3).all { method.parameterTypes[it].toString() == "Ljava/lang/String;" }
    },
)

internal object NativeHomeDestinationFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("DiscoveryFeedHome(location=", ", isFromPushNotif="),
)

@Suppress("unused")
val defaultStartupTabPatch = bytecodePatch(
    name = "Startup tab",
    description = "Lets you choose which screen opens when launching Twitch (Home, Browse, Following, or Activity) via patch options and in-app settings.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    val startupTab by stringOption(
        key = "startupTab",
        default = "following",
        values = mapOf(
            "Home" to "home",
            "Browse" to "browse",
            "Following" to "following",
            "Activity" to "activity",
        ),
        title = "Startup Tab",
        description = "Default tab opened when launching Twitch. Can also be changed anytime in Ayufa Settings.",
    )

    execute {
        val tabCode = when (startupTab?.lowercase()) {
            "browse" -> "1"
            "following" -> "2"
            "activity" -> "3"
            else -> "0"
        }
        PatchedStartupTabFingerprint.method.apply {
            val first = implementation!!.instructions.firstOrNull()
            if (first?.opcode == Opcode.CONST_4 && implementation!!.registerCount == 1) {
                replaceInstruction(0, BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(tabCode)))
            }
        }

        val router = DestinationRouterFingerprint.method
        val destination = router.parameterTypes[2].toString()
        router.addInstructions(
            0,
            """
                invoke-static/range { p3 .. p3 }, $TWITCH_FEATURES->startDestination(Ljava/lang/Enum;)Ljava/lang/Enum;
                move-result-object p3
                check-cast p3, $destination
            """,
        )

        FeedInitialPropsFingerprint.method.apply {
            val r1 = parameterRegister(0)
            val r2 = parameterRegister(1)
            val r3 = parameterRegister(2)
            val r4 = parameterRegister(3)
            addInstructions(
                0,
                """
                    invoke-static/range { v$r1 .. v$r4 }, $TWITCH_FEATURES->feedTab(ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$r4
                """,
            )
        }

        val homeClass = mutableClassDefBy(NativeHomeDestinationFingerprint.classDef.type)
        val constructor = homeClass.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map { t -> t.toString() } ==
                listOf(HOME_PAGE, "Z", "Z", "Z", "Ljava/lang/String;", "Ljava/lang/String;")
        } ?: throw PatchException("Twitch: native Home destination constructor changed")
        constructor.apply {
            val page = parameterRegister(0)
            val deeplink = parameterRegister(2)
            val push = parameterRegister(3)
            val callSmali = if (page <= 15 && deeplink <= 15 && push <= 15) {
                """
                    invoke-static { v$page, v$deeplink, v$push }, $TWITCH_FEATURES->homePage(Ljava/lang/Object;ZZ)Ljava/lang/Object;
                    move-result-object v$page
                    check-cast v$page, $HOME_PAGE
                """
            } else {
                val regs = getFreeRegisterProvider(0, 3, page, deeplink, push)
                val r0 = regs.getFreeRegister4Bit()
                val r1 = regs.getFreeRegister4Bit()
                val r2 = regs.getFreeRegister4Bit()
                """
                    move-object/from16 v$r0, v$page
                    move/from16 v$r1, v$deeplink
                    move/from16 v$r2, v$push
                    invoke-static { v$r0, v$r1, v$r2 }, $TWITCH_FEATURES->homePage(Ljava/lang/Object;ZZ)Ljava/lang/Object;
                    move-result-object v$r0
                    check-cast v$r0, $HOME_PAGE
                    move-object/from16 v$page, v$r0
                """
            }
            addInstructions(0, callSmali)
        }
    }
}
