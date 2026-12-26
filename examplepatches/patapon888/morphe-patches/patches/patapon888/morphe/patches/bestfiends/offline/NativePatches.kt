package patapon888.morphe.patches.bestfiends.offline

import java.util.Base64

private const val ARM64 = "lib/arm64-v8a/libil2cpp.so"
private const val ARMV7 = "lib/armeabi-v7a/libil2cpp.so"

private const val RETURN_0_ARM64 = "00 00 80 52 C0 03 5F D6" // mov w0, #0; ret
private const val RETURN_0_ARMV7 = "00 00 A0 E3 1E FF 2F E1" // mov r0, #0; bx lr

internal val NATIVE_PATCHES = listOf(
    // UnityEngine.Application.get_internetReachability(): NotReachable (0).
    // All connectivity checks of the game use it.
    NativeFunctionPatch(ARM64, 0x3468ad8, "F3 7B BF A9 D3 AB 00 D0 60 5A 43 F9 A0 00 00 B5", RETURN_0_ARM64),
    NativeFunctionPatch(ARMV7, 0x35f68ac, "00 48 2D E9 30 00 9F E5 00 00 9F E7 00 00 50 E3", RETURN_0_ARMV7),

    // MultiLoginPopup.IsAvailable(): false. Hides the account button of the world map, "My Account" in the
    // settings and "Ask Friends for Energy!" in the energy shop.
    NativeFunctionPatch(ARM64, 0x33ef3b0, "F3 7B BF A9 93 AF 00 D0 68 EE 7D 39 88 01 00 37", RETURN_0_ARM64),
    NativeFunctionPatch(ARMV7, 0x355d5f8, "10 40 2D E9 28 41 9F E5 04 40 8F E0 00 00 D4 E5", RETURN_0_ARMV7),

    // MultiLoginPopup.HaveEditableProfile(): false. The other condition that shows "My Account".
    NativeFunctionPatch(ARM64, 0x33ebde8, "FF 03 01 D1 F7 5B 01 A9 F5 53 02 A9 F3 7B 03 A9", RETURN_0_ARM64),
    NativeFunctionPatch(ARMV7, 0x3559238, "F0 41 2D E9 08 D0 4D E2 E0 45 9F E5 06 10 CD E5", RETURN_0_ARMV7),

    // LiveOpsEventManager.CanStartNextEvent(): events from level 5 instead of 120.
    NativeFunctionPatch(ARM64, 0x35364b0, "1F E0 01 71", "1F 14 00 71"),
    NativeFunctionPatch(ARMV7, 0x36fe770, "78 00 50 E3", "05 00 50 E3"),

    // LiveOpsEventLogic.IsUserEligibleForConfig(): the lowest accepted level requirement is 5 instead of 120.
    NativeFunctionPatch(ARM64, 0x352b5ec, "9F E2 01 71 09 0F 80 52", "9F 16 00 71 A9 00 80 52"),
    NativeFunctionPatch(ARMV7, 0x36effc4, "78 00 55 E3 78 50 A0 D3", "05 00 55 E3 05 50 A0 D3"),

    // EventHeroSpotContainer.UpdateState(): the event button of the world map shows from level 5 instead of 10.
    NativeFunctionPatch(ARM64, 0x3060c9c, "1F 24 00 71", "1F 10 00 71"),
    NativeFunctionPatch(ARMV7, 0x30df2fc, "09 00 50 E3", "04 00 50 E3"),

    // GoldShopBundleContainer.GetBundleData(): the price of every row of the gold shop is 0. The game then shows its
    // own "free" button, which adds the gold without a Google Play purchase.
    NativeFunctionPatch(ARM64, 0x2f8b888, "B6 43 5A B8", "16 00 80 52"),
    NativeFunctionPatch(ARMV7, 0x2fcdc58, "E0 B0 9D E5", "00 B0 A0 E3"),

    // VIPSaleContainer.AllowedToUseVIP(): VIP from the shop counts without the time of the server.
    NativeFunctionPatch(ARM64, 0x307dc88, "F4 0F 1E F8 F3 7B 01 A9", "20 00 80 52 C0 03 5F D6"),
    NativeFunctionPatch(ARMV7, 0x3104c24, "70 40 2D E9 AC 41 9F E5", "01 00 A0 E3 1E FF 2F E1"),

    // VIPSaleContainer.UpdateUI(): "Unlimited play with VIP time!" instead of the text about ad-free spins.
    NativeFunctionPatch(ARM64, 0x308c4c4, "A0 AE 00 D0 00 94 45 F9", "40 AE 00 F0 00 38 42 F9"),
    NativeFunctionPatch(ARM64, 0x308c844, "A8 AE 00 D0 08 95 45 F9", "48 AE 00 F0 08 39 42 F9"),
    NativeFunctionPatch(ARMV7, 0x311accc, "34 B1 F2 00", "30 A7 F1 00"),
    NativeFunctionPatch(ARMV7, 0x311ad20, "94 AC F2 00", "90 A2 F1 00"),

    // Fortune wheel, see events.c. All patches jump to the table at the start of the event code.
    // AdWheel.IsFreeFiendOfFortune(): one free spin per day without VIP.
    NativeFunctionPatch(ARM64, 0x25d298c, "F4 0F 1E F8 F3 7B 01 A9", "7E BA 2F 14"),
    NativeFunctionPatch(ARMV7, 0x23d70d0, "F0 41 2D E9 10 D0 4D E2", "02 FE 3A EA"),

    // AdWheel.SpinButtonPressed(): remembers the day of the free spin.
    NativeFunctionPatch(ARM64, 0x25d1148, "E3 FC FF 97", "90 C0 2F 94"),
    NativeFunctionPatch(ARMV7, 0x23d4ff4, "0D FC FF EB", "3A 06 3B EB"),

    // AdWheel.IsAdWheelInCooldown() and AdWheelButton.UpdateUI(): cooldown until the next day after the free spin.
    NativeFunctionPatch(ARM64, 0x25d2d28, "D3 E5 39 14", "99 B9 2F 14"),
    NativeFunctionPatch(ARM64, 0x24aefe8, "23 75 3E 94", "E9 48 34 94"),
    NativeFunctionPatch(ARMV7, 0x23d768c, "47 E6 47 EA", "95 FC 3A EA"),
    NativeFunctionPatch(ARMV7, 0x2257368, "10 E7 4D EB", "5E FD 40 EB"),

    // AdWheel.GetTimeUntilAdAvailable(), which is inlined in the countdown of the wheel on armv7: time until the next day.
    NativeFunctionPatch(ARM64, 0x25d20fc, "29 E9 39 14", "A5 BC 2F 14"),
    NativeFunctionPatch(ARMV7, 0x23d6500, "36 EB 47 EB", "F9 00 3B EB"),
    NativeFunctionPatch(ARMV7, 0x23d7d04, "35 E5 47 EB", "F8 FA 3A EB"),

    // AdWheelButton.UpdateUI() and AdWheel.StartTimer(): the countdowns show hours and minutes instead of minutes and
    // seconds from one hour on.
    NativeFunctionPatch(ARM64, 0x24af0b0, "5F 75 EC 97", "B9 48 34 94"),
    NativeFunctionPatch(ARM64, 0x25d3228, "01 E5 E7 97", "5B B8 2F 94"),
    NativeFunctionPatch(ARM64, 0x24af0d4, "68 75 EC 97", "B1 48 34 94"),
    NativeFunctionPatch(ARM64, 0x25d324c, "0A E5 E7 97", "53 B8 2F 94"),
    NativeFunctionPatch(ARMV7, 0x2257490, "D2 FF E7 EB", "16 FD 40 EB"),
    NativeFunctionPatch(ARMV7, 0x23d7d24, "AD FD E1 EB", "F1 FA 3A EB"),
    NativeFunctionPatch(ARMV7, 0x22574c0, "D1 FF E7 EB", "0B FD 40 EB"),
    NativeFunctionPatch(ARMV7, 0x23d7d54, "AC FD E1 EB", "E6 FA 3A EB"),

    // AdWheelButton.IsWheelReady(), which is also inlined in ShouldWeShowWheelButton() on armv7: the button of the world
    // map stays visible with the countdown.
    NativeFunctionPatch(ARM64, 0x24af71c, "7B 49 04 14", "20 47 34 14"),
    NativeFunctionPatch(ARMV7, 0x2257d24, "49 A1 05 EB", "F3 FA 40 EB"),
    NativeFunctionPatch(ARMV7, 0x2257e0c, "0F A1 05 EB", "B9 FA 40 EB"),

    // AdWheel.IsDoubleSpin() and AdWheel.Start(): the texts for two free spins only with VIP.
    NativeFunctionPatch(ARM64, 0x25ce9d8, "20 00 80 52 C0 03 5F D6", "72 CA 2F 14"),
    NativeFunctionPatch(ARM64, 0x25ceb80, "AF B7 1E 94", "09 CA 2F 94"),
    NativeFunctionPatch(ARMV7, 0x23d1bc8, "01 00 A0 E3 1E FF 2F E1", "4B 13 3B EA"),
    NativeFunctionPatch(ARMV7, 0x23d1db4, "41 88 25 EB", "D1 12 3B EB"),

    // AdWheelCustomDataSet.SetSpeechBubble(): "New wheel - new rewards!" instead of the texts about videos and ad-free
    // spins.
    NativeFunctionPatch(ARM64, 0x24b28a0, "0D 77 04 94", "00 00 80 52"),
    NativeFunctionPatch(ARM64, 0x24b2970, "AD 0E 00 54", "2D 05 00 54"),
    NativeFunctionPatch(ARM64, 0x24b2a3c, "0D 0B 00 54", "1F 20 03 D5"),
    NativeFunctionPatch(ARMV7, 0x225c570, "AE DE 05 EB", "00 00 A0 E3"),
    NativeFunctionPatch(ARMV7, 0x225c674, "87 00 00 DA", "2B 00 00 DA"),
    NativeFunctionPatch(ARMV7, 0x225c750, "72 00 00 DA", "00 F0 20 E3"),

    // AdWheelButton.UpdateUI(): no "AD-FREE" on the button.
    NativeFunctionPatch(ARM64, 0x24af440, "BF 16 41 94", "00 00 80 D2"),
    NativeFunctionPatch(ARMV7, 0x2257860, "47 50 51 EB", "00 00 A0 E3"),

    // LiveOpsEventManager.UpdateActiveEventState(), which runs whenever the world map opens: calls the event code
    // below instead of GetActiveEvent(). The event code ends with a call of GetActiveEvent().
    NativeFunctionPatch(ARM64, 0x3537ec4, "BE F1 FF 97", "2F 25 F2 97"),
    NativeFunctionPatch(ARMV7, 0x370092c, "84 ED FF EB", "EA 57 EE EB"),

    // PSFConfigurationManager.StartFetchingData(): false. The download coroutine must never start, because the
    // event code takes its place.
    NativeFunctionPatch(ARM64, 0x31b3ca0, "F3 7B BF A9 73 C1 00 B0 68 BE 5F 39 28 01 00 37", RETURN_0_ARM64),
    NativeFunctionPatch(ARMV7, 0x3285898, "70 40 2D E9 90 41 9F E5 04 40 8F E0 00 00 D4 E5", RETURN_0_ARMV7),

    // PSFConfigurationManager.<FetchDataOnceCoroutine>d__109.MoveNext(): overwritten by the event code, which
    // builds the event calendar from the date instead of downloading it, see events.c.
    NativeFunctionPatch(ARM64, 0x31c1380, "FF C3 01 D1 FC 6F 01 A9 FA 67 02 A9 F8 5F 03 A9", EVENT_CODE_ARM64.decode()),
    NativeFunctionPatch(ARMV7, 0x32968dc, "F0 4F 2D E9 1C D0 4D E2 B8 4F 9F E5 00 A0 A0 E1", EVENT_CODE_ARMV7.decode()),
)

private fun String.decode() = Base64.getDecoder().decode(this)
