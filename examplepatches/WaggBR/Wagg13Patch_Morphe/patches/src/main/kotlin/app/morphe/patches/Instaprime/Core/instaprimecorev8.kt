package app.morphe.patches.instaprime.premium

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.resourcePatch

/*
 * InstaPrime V8.1 (base 451.0.0.53.80, arm64 Clone): o codigo do mod vive no core_23
 * cifrado em assets/fonts/roboto_core_23.ttf. Os cores do proprio APK sao decifrados,
 * editados e recifrados em patch time (ver InstaPrimeCoreDex.kt).
 *
 * Edicoes: Premium local, update/ads/analytics off, crash report off, mensagem propria nas
 * telas de bloqueio do servidor, About/links Wagg13, W13CrashLog, clogs.txt, en.json e
 * banner (patch oculto via dependsOn). Assinaturas e cifra medidas no APK fixado.
 */


private const val CORE23_ASSET = "assets/fonts/roboto_core_23.ttf"
private const val EN_ASSET = "assets/translations/en.json"


private const val CLOGS_ASSET = "assets/clogs.txt"

private const val CLOGS =
    "Release Date: 3/12/2026\nCracked Date: 8/12/2026\nBase: 451.0.0.53.80\nVersion: 8.1 (Stable Release PREMIUM-W13)\n\"If Kiwi protection were perfect, we wouldn't be seeing this message 👻\"\n\nCrackRemoved: All Paywall\nCrackRemoved: Forced Updates\nCrackRemoved: Fucking trackers\nCrackAdded: Bypass\nRefuted: There is no such thing as \"Anti-Ban Protection\" in this APK; that’s a lie from InstaPrime.\n\n\nFixed: App Crashes on some devices.\nFixed: App Lag issues.\n\n\nRelease Date: 27/11/2026\nBase: 451.0.0.53.80\nVersion: 8.0 (Stable Release)\n\n\nAdded: Anti-Disappearing Messages — Prevents messages from automatically disappearing from your chats, even after the timer expires. (Premium)\nAdded: Anti-Ban Protection — Removed all the Mod detections completely from InstaPrime App. (FAKE)\nAdded: Download All Stories at Once — download multiple stories in a single tap instead of downloading them one by one.\nAdded: Long-Press Search to Open Profile — Copy an Instagram username or profile URL → Long-press the Search tab → InstaPrime instantly opens the profile. Supports username with or without @.\nAdded: Auto Mark as Seen for specific users in DMs — No need to manually mark DMs as seen.\nAdded: Ability to view Last Seen status with the exact date and time in DMs.\nAdded: Anti-Delete Messages. (Realtime)\nAdded: Mark as Seen on Reaction.\nAdded: Quick Settings Shortcut — Added a home screen shortcut to access InstaPrime Settings quickly.\nAdded: Reel Download icon directly in the reels section for quicker and easier access.\nAdded: Download and InstaPrime Options icons directly in the feed for quicker and easier access.\nAdded: Enable or disable the Download and InstaPrime Options icons directly in the feed.\nAdded: Saved Profiles.\nAdded: Filter Stories (Based on types).\nFixed: View Blocked Profiles Secretly crashes.\nFixed: Audio to Voice Note issue causing robotic or distorted voice output.\nFixed: Carousel Download Issues.\nFixed: Chat Fonts issues (DMs).\nFixed: Some random crashes.\nFixed: Hide Chats Issues.\nFixed: Anti-View Once. (Now works 100% accurately)\nFixed: Story Download issues.\nFixed: Instant Download Quality issues — Instant Download with Highest Quality.\nFixed: Flag names issues.\nImproved: Filter Notifications (Now works 100% accurately)\nRemoved: All the experimental options.\nRemoved: Built-in backup file for better experience.\n\n\n\nRelease Date: 7/11/2026\nCracked Date: 12/11/2026\nBase: 451.0.0.53.80\nVersion: 8.0 (Beta2 Release PREMIUM-W13)\nCracked: By Wagg13 - 3x\" -\"had a good laugh at the team's insults hidden in the code lol\"\n\nCrackRemoved: All Paywall\nCrackRemoved: Forced Updates\nCrackAdded: Bypass\nAdded: Long-Press Search to Open Profile — Copy an Instagram username or profile URL → Long-press the Search tab → InstaPrime instantly opens the profile. Supports username with or without @.\nFixed: App Open Crashes.\nFixed: Buttons overlapping issues in reels.\nFixed: Liquid Glass.\nFixed: Hide Chats. \nFixed: Anti-View Once.\nFixed: Story Download issues. \nFixed: Instant Download Quality issues — Instant Download with Highest Quality.\nFixed: Flag names issues.\n\n\nRelease Date: 31/10/2026\nCracked Date: 29/10/2026 - early access\nBase: 451.0.0.53.80\nVersion: 8.0 (Beta Release)\nCracked: By Wagg13 - 2x\"\n\nCrackRemoved: All Paywall\nCrackRemoved: Forced Updates\nCrackAdded: Bypass\nAdded: Auto Mark as Seen for specific users in DMs — No need to manually mark DMs as seen.\nAdded: Ability to view Last Seen status with the exact date and time in DMs.\nAdded: Anti-Delete Messages. (Realtime)\nAdded: Mark as Seen on Reaction.\nAdded: Quick Settings Shortcut — Added a home screen shortcut to access InstaPrime Settings quickly.\nAdded: Reel Download icon directly in the reels section for quicker and easier access.\nAdded: Download and InstaPrime Options icons directly in the feed for quicker and easier access.\nAdded: Enable or disable the Download and InstaPrime Options icons directly in the feed.\nAdded: Saved Profiles.\nAdded: Liquid Glass Customizations.\nAdded: Filter Stories (Based on types).\nFixed: View Blocked Profiles Secretly crashes.\nFixed: Audio to Voice Note issue causing robotic or distorted voice output.\nFixed: Liquid Glass crashes.\nFixed: Liquid Glass lag and stuttering on some devices.\nFixed: Some random crashes.\nFixed: Missing language strings in some settings.\nImproved: Filter Notifications (Now works 100% accurately)\nImproved: Liquid Glass performance and stability.\nRemoved: All the experimental options.\nRemoved: Built-in backup file for better experience.\n\n\nRelease Date: 29/08/2026\nCracked Date: 18/09/2026\nBase: 435.0.0.37.76\nVersion: 7.2 (Bugs Fixed)\nCracked: By Wagg13 - 1x\"\n\nAdded: Pick Instants from Gallery. (Premium)\nAdded: Download Photo/Video from Instants. (Premium)\nAdded: Send Audio as Voice Note — Pick any audio file from local storage and send as voice note in DMs. (Premium)\nAdded: Liquid Glass UI in Navigation Tabs.\nAdded: Change Like Animation Styles.\nAdded: Option to Download GIF / Image in Comments.\nAdded: Image to Text (OCR) in Comments — Extracts text from any images instantly with highest accuracy. (Premium)\nFixed: Mark as Seen.\nFixed: Hide Chat.\nFixed: Fonts and Emojis in Chats.\nFixed: Story looping issues (Not going to next).\nFixed: Reels Overflow menu issues.\nFixed: Search tab icon.\nFixed: Explore tab icon.\nImproved: Some flags issues.\n\n\nRelease Date: 12/7/2026\nBase: 435.0.0.37.76\nVersion: 7.1 (Beta 1)\n\n\nAdded: InstaPrime Options icon in Stories.\nAdded: Option to Hide 'InstaPrime Options' icon from stories.\nAdded: Option to Hide 'Mark as Seen' icon from stories.\nAdded: Long Press for InstaPrime Options – Simply long press on any post to quickly access InstaPrime options menu.\nAdded: Long Press for InstaPrime Options (Beta) – Simply long press on any story to quickly access InstaPrime options menu.\nAdded: Option to Enable / Disable Long Press for InstaPrime Options in Post / Stories.\nFixed: Enhance Photo Quality Crashes.\nFixed: Reels Crashes.\nFixed: DMs Crashes.\nFixed: Some Random Crashes.\n\n\nRelease Date: 7/7/2026\nBase: 435.0.0.37.76\nVersion: 7.0 (Base Updated)\n\n\nAdded: Image to Text (OCR) — Extracts text from any images instantly with highest accuracy. (Premium)\nAdded: DND Mode (Reels) — DND Mode automatically turns on when you start watching Reels and turns off when you leave. Enjoy your Reels without calls, notifications, or other distractions. (Premium)\nAdded: Add Custom Story Fonts — You can now add unlimited custom story fonts.\nAdded: Separate \"Mark as Seen\" option for stories — You can now manually mark specific stories as seen, when Ghost Mode is enabled.\nAdded: Voice Note Downloader — You can now download voice notes directly from DMs.\nAdded: Watch History. (Post, Story, Reel, Profile)\nAdded: App Language Support (English, Arabic, Hindi, Turkish, Portuguese (Brazil), Indonesian, Russian, Spanish).\nAdded: Detailed Profile Stats — Shows exact follower and following numbers and lets you know whether an account is Public or Private.\nAdded: Download Cover Photo.\nAdded: Disable Chat List Options — Hides long-press options from the chat list (Hide Filter Notification, Hide Chats, Mark as Seen, etc).\nAdded: Option to Download Update from Telegram and Official Website, instead of just Telegram.\nFixed: Login Issues (Incorrect password, The password that you've entered is incorrect. Please try again.)\nFixed: Show Follow Indicator in User Profiles, Now works accurately.\nFixed: Multiple Direct icons from top action bar and bottom navigation tabs.\nFixed: Carousel Downloader (Slides) — You can download the exact photo or video you want from a carousel instead of always getting the first item.\nFixed: Enhance Photo / Story Upload Quality.\nFixed: Disable Reel Scrolling.\nFixed: Ghost Mode was not working in menu toggle.\nFixed: Export Developer Configs bugs.\nFixed: Download Failed issues in some devices.\nFixed: Minor UI Glitches in InstaPrime Settings.\nFixed: Storage permission is no longer requested at startup — storage permission is requested only when you use a feature that needs it.\nFixed: Hidden Mention UI glitches.\nFixed: Random Crashes.\nFixed: Minor heating issues.\nRemoved: The \"Long Press to access InstaPrime Settings\" tooltip message from Home screen.\nFree: Show Follow Indicator in User Profiles (Mutual, Following, Follower).\n\n\nRelease Date: 1/5/2026\nBase: 422.0.0.44.64\nVersion: 6.2 (Bugs Fixed)\n\nAdded: Set Story Ring Size.\nAdded: New Downloads Options — Disable Subfolders, Skip Downloaded Media, Clear Download List.\nFixed: App Open Crashes (All Samsung Fold Phones, Xiaomi, Realme, Oppo, Vivo, OnePlus etc).\nFixed: Premium Activation on some devices.\nFixed: Story Crashes.\nFixed: Download Crash issues.\nFixed: Change Download Path issues.\nImproved: UI/UX.\nImproved: Performance.\nMisc: Enabled Pitch Black Theme.\nFree: Disable Group Creation When Sharing — Prevents from showing the 'Create Group' option when sharing posts, reels, or messages with multiple people.\n\n\nRelease Date: 3/4/2026\nBase: 422.0.0.44.64\nVersion: 6.1 (Base Updated)\n\nAdded: Creative Fonts for DMs — You can send stylish text using cool fonts in your DMs, It makes your messages look unique and stand out from others. (Premium)\nAdded: App Startup Tab — Choose which tab should open automatically when you start the app.\nAdded: Reorder Navigation Tabs — Long Press and Drag to reorder navigation tabs. Toggle to show/hide tabs.\nAdded: Choose WhatsApp Type — You can choose WhatsApp or WhatsApp Business based on what you need. Note: This option is only for reposting to your WhatsApp Story.\nAdded: New iOS 26.4 Emoji.\nFixed: Fonts and Emojis — Now you'll able to load .ttf file from Local Storage.\nFixed: Random Crashes.\nFixed: Story Crashes.\nFixed: Hidden Mentions.\nFixed: Hide Chats.\nFixed: Copy Comments issues.\nFixed: Download issues.\nFixed: UI/UX.\nImproved: Ghost Mode.\nImproved: Performance.\n\n\nRelease Date: 20/2/2026\nBase: 416.0.0.47.66\nVersion: 6.0 (Base Updated)\n\nAdded: View Blocked Profiles Secretly. (Premium)\n       — Posts: View and Download.\n       — Stories: View, Download and See Hidden Mentions.\n       — Highlights: View, Download and See Hidden Mentions.\n       — Much more: Coming Soon.\nAdded: Mark as Seen after Reply (DMs) — The sender will see 'seen' only after you reply. (Premium)\nAdded: Private Screen Mode — Prevent people around you from seeing your screen, only you can see your content clearly. (Premium)\nAdded: Show Follow Indicator in User Profiles (Mutual, Following, Follower). (Premium)\nAdded: Disable Group Creation When Sharing — Prevents from showing the 'Create Group' option when sharing posts, reels, or messages with multiple people. (Premium)\nAdded: Mark as Seen (DMs) — You can manually mark a message as seen.\nAdded: Hide Chats — You can now hide chats.\nAdded: Filter Feed by Following.\nAdded: Remove Bottom Space (Beta) — It removes bottom space from navigation bar.\nAdded: Add Accounts without Limits.\nFixed: Photos/Videos was not Showing in Gallery.\nFixed: Follow Indicator bugs.\nFixed: Mention Indicator bugs.\nFixed: Add to Story Crashes.\nFixed: Random Crash issues.\nFixed: Some Random UI glitches.\nImproved: View Once Media Downloader in DMs — No need to enable Anti-View Once to download.\nImproved: Set Story Upload Time Format.\nImproved: Performance (2x faster).\nImproved: Pinch-to-Zoom in View Profile Picture.\nMisc: Re-arranged Filter Notifications from DMs to Long Press on Chat List.\nMisc: Re-arranged View Saved Bio and Caption from Main Settings to Miscellaneous.\n\n\nRelease Date: 24/11/2025\nBase: 406.0.0.58.159\nVersion: 5.1 (Bugs Fixed)\n\nFixed: Popup Issues.\nFixed: Developer Options — Now you'll see all flags instead of numbers.\nFixed: Reels Download issues.\nFixed: Profile Options not showing previously.\nFixed: DM Load issues.\nFixed: Fonts and Emojis — Now you'll able to load .ttf file from Local Storage.\nFixed: Carousel Issues.\nFixed: Some UI related bugs.\nFixed: App Crashes.\nImproved: App Performance.\n\n\nRelease Date: 21/11/2025\nBase: 406.0.0.58.159\nVersion: 5.0 (Base Updated)\n\nAdded: Option to Set Story Upload Time Format in different time formats like '5hrs left', '12:34:56 am/pm', 'Customize time format' etc.\nAdded: Open by Phone Apps — Open video in your favorite video player.\nAdded: Option to Show Follow Indicator in Hidden Mentions List.\nAdded: Option to Enable/Disable Follow Indicator from Hidden Mentions List — InstaPrime Settings > Feed and Stories > Disable Follow Indicator in Mentions.\nAdded: Option to Hide Profile Options Icon — InstaPrime Settings > UI Tweaks > Hide Profile Options Icon.\nAdded: Option to Show progress while downloading Fonts or Emojis with Cancel Button.\nFixed: Crash issues in 'Repost to WhatsApp Story'.\nFixed: Crash issues in 'Repost to IG Post'.\nFixed: Crash issues in 'Repost to IG Story'.\nFixed: Crash issues related to Notifications.\nFixed: Crash issues in Downloader.\nFixed: Randomly Crashing in some devices.\nMisc: Re-arranged Option to Disable Follow Indicator \"Follows You\" — InstaPrime Settings > UI Tweaks > Hide Follow Indicator \"Follows You\".\nMisc: Re-arranged Option to Change Mention Indicator Style — InstaPrime Settings > Feed and Stories > Change Mention Indicator Style.\nMisc: Re-arranged Option to Disable Story Upload Time Tracker — InstaPrime Settings > Feed and Stories > Set Story Upload Time Format.\nMisc: Re-arranged Filter Notifications Options.\n\n\nRelease Date: 2/11/2025\nBase: 402.0.0.49.70\nVersion: 4.1 (Bugs Fixed)\n\nAdded: View Once Media Downloader in DMs.\nAdded: Option to Disable Filter Notifications Icon from DMs — InstaPrime Settings > UI Tweaks > Hide Filter Notifications Icon.\nFixed: iOS Emojis related bugs.\nFixed: Anti-View Once.\nFixed: Disable Double Tap to Like (Post).\nFixed: Some UI Glitches bugs.\nFixed: App Crashes in some devices.\n\n\nRelease Date: 20/10/2025\nBase: 402.0.0.49.70\nVersion: 4.0 (Base Updated)\n\nAdded: Filter Notifications — You can block specific notifications based on message types and keywords (Sent Text Message, Photo, Video, Post, Reel, Sticker, Gif, Story, Profile).\nAdded: Download Audio (.mp3).\nAdded: Pinch-to-Zoom in View Profile Picture.\nAdded: Option to Change Mention Indicator Style (InstaPrime Settings > Miscellaneous > Change Mention Indicator Style).\nAdded: Option to 'Restart App' in Menu.\nAdded: Copy Selected Comment in Comment Section.\nImproved: iOS Emojis in Comments, Now iOS Emoji works on whole app.\nImproved: Set Background Image Performance.\nFixed: Some UI related bugs.\nFixed: App Crashes.\n\n\nRelease Date: 14/09/2025\nBase: 396.0.0.46.242\nVersion: 3.0 (Base Updated)\n\nAdded: Story Upload Time Tracker — You can view the exact upload time of stories in HH:MM:SS format (Hours:Minutes:Seconds).\nAdded: Option to Single Tap on (Hidden Mention) in stories to view all Mentions.\nAdded: '.json' Support in Developer Options.\nAdded: Focus Mode (Hide Stories, Feeds, Reels, Explore and all Comments).\nAdded: Disable Storage Permission.\nAdded: Long Press on Top Left corner (InstaPrime Logo) to get all the Settings.\nAdded: Option to Hide 'InstaPrime Options' icon from Reels.\nImproved: Disable Ads.\nImproved: App Performance.\nFixed: iOS Emojis in some parts of app.\nFixed: App Icon (Now Supports Material You Theme).\nFixed: Some UI related bugs.\nFixed: App Crashes.\n\n\nRelease Date: 7/08/2025\nBase: 391.0.0.42.82\nVersion: 2.0 (Base Updated)\n\nAdded: Hide all Home Options Icon from Home Screen (To access Home Options — Long Press on Home Button in Home Screen — InstaPrime Settings, Ghost Mode, Long Video Splitter, Dark Mode, Developer Options).\nAdded: Disable Suggested Reels.\nImproved: Emoji and Fonts.\nImproved: Ghost Modes.\nFixed: Calling issues.\nFixed: Some UI glitches.\nFixed: Major bugs like randomly crashing in some devices.\n\n\nRelease Date: 15/07/2025\nBase: 384.0.0.46.83\nVersion: 1.1 (Bugs Fixed)\n\nAdded: Dark/Light Mode.\nAdded: Options to Hide Home icons like (Video Splitter, Ghost Mode, Dark/Light Mode).\nAdded: Option to Enable Default Story Fonts.\nAdded: Option to Enable Replay Story.\nFixed: Emoji and Fonts.\nFixed: Repost to IG Post, IG Story and WhatsApp Story.\nFixed: Developer Options also Improved Import/Export Backup files. (Only Supports '.zip' file instead of '.json' file).\nFixed: Some UI related bugs.\nFixed: Photo/Video was not sending in DMs.\nFixed: Major bugs like randomly crashing in some devices.\n\t\t\n\nRelease Date: 1/07/2025\nBase: 384.0.0.46.83\nVersion: 1.0 (First Release)\n\nGhost Mode:\nAdded: Secret View Story\nAdded: Secret Read Messages\nAdded: Secret Typing...\nAdded: Secret View Live Stream\nAdded: Secret Screenshot\nAdded: Listen Voice Note Secretly\nAdded: Anti-Reply Image\nAdded: Anti-View Once\nAdded: Anti-Replay Photo/Video Secretly\nAdded: Hide Media in Chats\n\nPrivacy:\nAdded: Disable Ads\nAdded: Disable Analytics Tracker\n\nGestures:\nAdded: Disable Reels Scrolling\nAdded: Disable Accidental Swipe-to-Refresh Reels\nAdded: Disable Double Tap to Like (Post)\nAdded: Disable Double Tap to Like (Comment)\nAdded: Disable Double Tap to Like (Reels)\nAdded: Disable Swipe to Navigate\n\nFeed and Stories:\nAdded: Copy Caption Without Hashtags\nAdded: Repost With Caption in WhatsApp\nAdded: Disable Comments Options\nAdded: Disable Split Video in WhatsApp\nAdded: Disable Auto Play Next Story\nAdded: Force to Play Sound in Stories\nAdded: Disable Auto Play Video\nAdded: Enhance Story Upload Quality\nAdded: Enhance Photo Quality\n\nUI Tweaks:\nAdded: Set Background Image in Chats\nAdded: Set iOS Emoji across the app\nAdded: Set Custom Font across the app\n\nMiscellaneous:\nAdded: Change Translator Language\nAdded: Change Split Video Duration\nAdded: Disable Follow Indicator \"Follows You\"\nAdded: Disable Mention Indicator (Hidden Mentions)\nAdded: Remove '... more' from User's Bio\n\nDownloads:\nAdded: Change Download Path\nAdded: Split Download Media by Username\nAdded: Show Notification on Download\n\nDeveloper Options:\nAdded: Import - Replace Existing Developer Settings\nAdded: Import - Merge Developer Settings with Overwrite\nAdded: Import - Merge Developer Settings without Overwrite\nAdded: Export - Export Edited Developer Settings\nAdded: Disable Developer Options\nAdded: Reset Developer Settings\n\nComment Options:\nAdded: Copy Comments\nAdded: Translate Comments\nAdded: View Profile\nAdded: Copy Username\n\nUser Profile Options:\nAdded: Copy Bio\nAdded: View and Download Profile Pic\nAdded: Save Bio\nAdded: Translate Bio\nAdded: Copy Links from Bio\nAdded: Copy Username\n\nExtra features:\nEnabled: Developer Options\nAdded: View Saved Bio\nAdded: View Saved Captions\nAdded: Long Video Splitter (This feature automatically cuts your long video into parts, It makes easier to upload full video as story.)\nAdded: See Follow Indicator\nAdded: See Hidden Mention with Indicator (Hidden Mention)\nAdded: Download Post, Highlights, Reels, Stories etc\nAdded: Repost as IG Post\nAdded: Repost as IG Story\nAdded: Repost as WhatsApp Story\nAdded: Copy Caption\nAdded: Save Caption\nAdded: Translate Caption\nAdded: Copy Hashtags\n"


@Suppress("unused")
val instaPrimeV8CorePatch = resourcePatch(
    name = "InstaPrime v8 full mod (beta 2)",
    description = "Full InstaPrime V8.1 mod (base 451.0.0.53.80, arm64): local Premium, ads/analytics/update off",
) {
    compatibleWith(
        Compatibility(
            name = "InstaPrime",
            packageName = "com.instaprime.android",
            targets = listOf(
                AppTarget(
                    version = "451.0.0.53.80",
                    versionCodes = mapOf(SupportedAbi.ARM64_V8A to 2147483647),
                    description = "arm64-v8a InstaPrime V8.1 Clone only (SHA-256 1226331FC74FFDCCC21A5C62F2E65A16F9B3B14A2C4CAEA514E32FF94AD4D97D)",
                ),
            ),
        ),
    )

    availability(
        AvailabilityResolver { _, arch ->
            if (arch != ApkArchitecture.ARM64_V8A) {
                PatchAvailability.UNAVAILABLE
            } else {
                PatchAvailability.ENABLED
            }
        },
    )

    // Banner Wagg13 (assets/resources/drawables/*.enc): patch oculto, sempre junto deste.
    dependsOn(instaPrimeBannerPatch)

    execute {
        // Edita os cores do proprio APK em patch time (decifra -> smali -> recifra).
        // Nada de blob pre-compilado de outra base: o core editado e o do APK alvo.
        rewriteCoreAsset(
            get(CORE23_ASSET), 23,
            core23Swaps(), core23Extras(), listOf(W13_CRASHLOG_SMALI),
        )
        rewriteCoreAsset(get("assets/fonts/roboto_core_0.ttf"), 0, analyticsCore0Swaps())
        rewriteCoreAsset(get("assets/fonts/roboto_core_1.ttf"), 1, analyticsCore1Swaps())

        // Changelog fixo (sem consultar o servidor).
        get(CLOGS_ASSET).writeText(CLOGS)

        val en = get(EN_ASSET)
        var text = en.readText()

        text = text.replace(
            "\"social_category\": \"Follow us for latest updates\"",
            "\"social_category\": \"Wagg13 Mods\"",
        )
        text = text.replace(
            "\"clone_label\": \"Clone\"",
            "\"clone_label\": \"Clone PREMIUM\"",
        )
        text = text.replace(
            "Made with \u2764 by Ravi Varma",
            "Cracked by Wagg13 \u2014 t.me/wagg13mods",
        )

        en.writeText(text)
    }
}


private fun voidSmali(declaration: String, registers: Int): String =
    ".method $declaration\n    .registers $registers\n\n    return-void\n.end method"

private fun boolSmali(declaration: String, flag: Int, registers: Int = 1): String =
    ".method $declaration\n    .registers $registers\n\n    const/4 v0, 0x$flag\n\n    return v0\n.end method"

private fun core23Swaps(): List<MethodSwap> = listOf(
    // Premium local (corpos do nosso core V8.0 patcheado; assinaturas reconfirmadas no V8.1).
    MethodSwap("Lcom/primemods/module/subscription/SubscriptionManager;", boolSmali("public static A36()Z", 0, 1)),
    MethodSwap("Lcom/primemods/module/subscription/SubscriptionManager;", boolSmali("public static A38(Landroid/content/Context;)Z", 1, 2)),
    MethodSwap("Lcom/primemods/utils/SPUtils;", """.method public static getLong(Ljava/lang/String;)J
    .registers 4

    if-eqz p0, :cond_10

    const-string v0, "unlock_expiry"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_10

    const-wide v0, 0x3bb2cc3d800L

    return-wide v0

    :cond_10
    invoke-static {}, Lcom/primemods/utils/SPUtils;->getPreferences()Landroid/content/SharedPreferences;

    move-result-object v2

    const-wide/16 v0, 0x0

    invoke-interface {v2, p0, v0, v1}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method"""),
    MethodSwap("Lcom/primemods/utils/SPUtils;", """.method public static getLong(Ljava/lang/String;J)J
    .registers 6

    if-eqz p0, :cond_10

    const-string v0, "unlock_expiry"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_10

    const-wide v0, 0x3bb2cc3d800L

    return-wide v0

    :cond_10
    invoke-static {}, Lcom/primemods/utils/SPUtils;->getPreferences()Landroid/content/SharedPreferences;

    move-result-object v2

    invoke-interface {v2, p0, p1, p2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method"""),
    MethodSwap("Lcom/primemods/utils/IGUtils;", """.method private static isPrivate(Ljava/lang/String;Lcom/primemods/presenter/PrivateCallback;)V
    .registers 3

    const/4 v0, 0x0

    invoke-interface {p1, v0}, Lcom/primemods/presenter/PrivateCallback;->onResult(Z)V

    return-void
.end method"""),
    MethodSwap("Lcom/primemods/utils/IGUtils;", """.method public static getIgObject()Ljava/lang/Object;
    .registers 1

    const-string v0, "welcometoinstaprime"

    return-object v0
.end method"""),
    // Update check: A09 da nossa base + checkUpdate.
    MethodSwap("Lcom/primemods/utils/Globals;", boolSmali("public static A09(Ljava/lang/String;Ljava/lang/String;)Z", 0, 3)),
    MethodSwap(
        "Lcom/primemods/module/notification/UpdateNotification;",
        voidSmali("public checkUpdate()V", 1),
    ),
    // Ads: flag ad-free ligada + init do SDK pulado.
    MethodSwap(
        "Lcom/primemods/module/subscription/SubscriptionManager;",
        voidSmali("private static initAds(Landroid/content/Context;Ljava/lang/String;)V", 2),
    ),
    MethodSwap(
        "Lcom/primemods/InstaPrime;",
        boolSmali("public static disableAds()Z", 1, 1),
    ),
    // Crash report ao desenvolvedor desligado (o W13CrashLog local continua ativo).
    MethodSwap(
        "Lcom/primemods/module/CrashHandler;",
        voidSmali("public static sendCrashToDeveloper(Ljava/lang/String;)V", 2),
    ),
    // Mensagem propria nas 4 telas de bloqueio do servidor (corpos do nosso core patcheado).
    MethodSwap("Lcom/primemods/utils/IGUtils\$1;", """.method static synthetic lambda${'$'}onResponse${'$'}0(Ljava/lang/String;)V
    .registers 2

    const-string v0, "Feature blocked by the InstaPrime server."

    invoke-static {v0}, Lcom/primemods/utils/UIUtils;->showToast(Ljava/lang/String;)V

    return-void
.end method"""),
    MethodSwap(
        "Lcom/primemods/module/profile/activity/HighlightCoverListActivity\$1;",
        """.method synthetic lambda${'$'}onResponse${'$'}0${'$'}com-primemods-module-profile-activity-HighlightCoverListActivity${'$'}1(Ljava/lang/String;)V
    .registers 3

    invoke-static {}, Lcom/primemods/utils/UIUtils;->hideProgressDialog()V

    const-string v0, "Feature blocked by the InstaPrime server."

    invoke-static {v0}, Lcom/primemods/utils/UIUtils;->showToast(Ljava/lang/String;)V

    iget-object v0, p0, Lcom/primemods/module/profile/activity/HighlightCoverListActivity${'$'}1;->this${'$'}0:Lcom/primemods/module/profile/activity/HighlightCoverListActivity;

    invoke-virtual {v0}, Lcom/primemods/module/profile/activity/HighlightCoverListActivity;->finish()V

    return-void
.end method""",
    ),
    MethodSwap(
        "Lcom/primemods/module/profile/activity/PostListActivity\$2;",
        """.method synthetic lambda${'$'}onResponse${'$'}1${'$'}com-primemods-module-profile-activity-PostListActivity${'$'}2(Ljava/lang/String;)V
    .registers 3

    invoke-static {}, Lcom/primemods/utils/UIUtils;->hideProgressDialog()V

    const-string v0, "Feature blocked by the InstaPrime server."

    invoke-static {v0}, Lcom/primemods/utils/UIUtils;->showToast(Ljava/lang/String;)V

    iget-object v0, p0, Lcom/primemods/module/profile/activity/PostListActivity${'$'}2;->this${'$'}0:Lcom/primemods/module/profile/activity/PostListActivity;

    invoke-virtual {v0}, Lcom/primemods/module/profile/activity/PostListActivity;->finish()V

    return-void
.end method""",
    ),
    MethodSwap(
        "Lcom/primemods/module/profile/activity/StoryListActivity\$2;",
        """.method synthetic lambda${'$'}onResponse${'$'}0${'$'}com-primemods-module-profile-activity-StoryListActivity${'$'}2(Ljava/lang/String;)V
    .registers 3

    invoke-static {}, Lcom/primemods/utils/UIUtils;->hideProgressDialog()V

    const-string v0, "Feature blocked by the InstaPrime server."

    invoke-static {v0}, Lcom/primemods/utils/UIUtils;->showToast(Ljava/lang/String;)V

    iget-object v0, p0, Lcom/primemods/module/profile/activity/StoryListActivity${'$'}2;->this${'$'}0:Lcom/primemods/module/profile/activity/StoryListActivity;

    invoke-virtual {v0}, Lcom/primemods/module/profile/activity/StoryListActivity;->finish()V

    return-void
.end method""",
    ),
)

private fun core23Extras(): List<MethodAdd> = listOf(
    // Tela Sobre customizada (links Wagg13), corpos literais do nosso core patcheado.
    MethodAdd(
        "Lcom/primemods/ui/preferences/base/BasePreferenceCategory;",
        """.method public static w13get(Landroid/preference/Preference;Ljava/lang/String;)Ljava/lang/String;
    .registers 4

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    move-result-object v0

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Ljava/lang/reflect/Field;->setAccessible(Z)V

    invoke-virtual {v0, p0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    return-object v0
.end method""",
    ),
    MethodAdd(
        "Lcom/primemods/ui/preferences/base/BasePreferenceCategory;",
        """.method public static w13set(Landroid/preference/Preference;Ljava/lang/String;Ljava/lang/String;)V
    .registers 5

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    move-result-object v0

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Ljava/lang/reflect/Field;->setAccessible(Z)V

    invoke-virtual {v0, p0, p2}, Ljava/lang/reflect/Field;->set(Ljava/lang/Object;Ljava/lang/Object;)V

    return-void
.end method""",
    ),
    MethodAdd(
        "Lcom/primemods/ui/preferences/base/BasePreferenceCategory;",
        """.method public addPreference(Landroid/preference/Preference;)Z
    .registers 6

    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object v0

    const-string v1, "com.primemods.ui.preferences.base.BaseInfoPreference"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_23

    const-string v0, "mSummary"

    invoke-static {p1, v0}, Lcom/primemods/ui/preferences/base/BasePreferenceCategory;->w13get(Landroid/preference/Preference;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_23

    const-string v2, "Clone)"

    const-string v3, "Clone PREMIUM)"

    invoke-virtual {v1, v2, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v1

    invoke-static {p1, v0, v1}, Lcom/primemods/ui/preferences/base/BasePreferenceCategory;->w13set(Landroid/preference/Preference;Ljava/lang/String;Ljava/lang/String;)V

    :cond_23
    invoke-virtual {p1}, Landroid/preference/Preference;->getKey()Ljava/lang/String;

    move-result-object v0

    if-eqz v0, :cond_8c

    const-string v1, "ig_page"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_91

    const-string v1, "official_site"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_91

    const-string v1, "wa_channel"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_91

    const-string v1, "tg_group"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_91

    const-string v1, "yt_channel"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_91

    const-string v1, "changelogs"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_61

    const-string v1, "mSummary"

    const-string v2, "Do yourselves a favor and buy a real obfuscator next update. 0x4 to WAGG13"

    invoke-static {p1, v1, v2}, Lcom/primemods/ui/preferences/base/BasePreferenceCategory;->w13set(Landroid/preference/Preference;Ljava/lang/String;Ljava/lang/String;)V

    goto :goto_8c

    :cond_61
    const-string v1, "tg_channel"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_8c

    const-string v1, "mTitle"

    const-string v2, "Mod Crack by Wagg13"

    invoke-static {p1, v1, v2}, Lcom/primemods/ui/preferences/base/BasePreferenceCategory;->w13set(Landroid/preference/Preference;Ljava/lang/String;Ljava/lang/String;)V

    const-string v1, "mSummary"

    const-string v2, "A thief who gets angry about being robbed isn't mourning an injustice, he's just tasting his own medicine."

    invoke-static {p1, v1, v2}, Lcom/primemods/ui/preferences/base/BasePreferenceCategory;->w13set(Landroid/preference/Preference;Ljava/lang/String;Ljava/lang/String;)V

    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.intent.action.VIEW"

    const-string v3, "https://t.me/wagg13mods"

    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v3

    invoke-direct {v1, v2, v3}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p1, v1}, Landroid/preference/Preference;->setIntent(Landroid/content/Intent;)V

    const-string v1, "wagg13_tg"

    invoke-virtual {p1, v1}, Landroid/preference/Preference;->setKey(Ljava/lang/String;)V

    :cond_8c
    :goto_8c
    invoke-super {p0, p1}, Landroid/preference/PreferenceCategory;->addPreference(Landroid/preference/Preference;)Z

    move-result v0

    return v0

    :cond_91
    const/4 v0, 0x1

    return v0
.end method""",
    ),
    MethodAdd(
        "Lcom/primemods/ui/preferences/base/BasePreferenceCategory;",
        """.method public findPreference(Ljava/lang/CharSequence;)Landroid/preference/Preference;
    .registers 5

    invoke-super {p0, p1}, Landroid/preference/PreferenceCategory;->findPreference(Ljava/lang/CharSequence;)Landroid/preference/Preference;

    move-result-object v0

    if-nez v0, :cond_3c

    if-eqz p1, :cond_3c

    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v2, "ig_page"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_3d

    const-string v2, "official_site"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_3d

    const-string v2, "wa_channel"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_3d

    const-string v2, "tg_group"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_3d

    const-string v2, "yt_channel"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_3d

    const-string v2, "tg_channel"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_3d

    :cond_3c
    return-object v0

    :cond_3d
    new-instance v0, Landroid/preference/Preference;

    invoke-virtual {p0}, Landroid/preference/Preference;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/preference/Preference;-><init>(Landroid/content/Context;)V

    return-object v0
.end method""",
    ),
    // Instala o crash log local W13 na inicializacao da classe do mod.
    MethodAdd(
        "Lcom/primemods/InstaPrime;",
        """
.method static constructor <clinit>()V
    .registers 0

    invoke-static {}, Lcom/primemods/w13/W13CrashLog;->install()V

    return-void
.end method
""",
    ),
)

private fun analyticsCore0Swaps(): List<MethodSwap> = listOf(
    MethodSwap(
        "Lcom/instagram/analytics/analytics2/IGAnalytics2SimpleUploader;",
        voidSmali("public final HqE(LX/0oLZ;LX/0T6O;LX/09Oh;)V", 4),
    ),
    MethodSwap(
        "Lcom/instagram/analytics/analytics2/IgAnalytics2TaskBasedUploader;",
        voidSmali("public final HqE(LX/0oLZ;LX/0T6O;LX/09Oh;)V", 4),
    ),
    MethodSwap(
        "Lcom/instagram/service/tigon/TigonUnexpectedErrorReporter;",
        voidSmali("public final report(Ljava/lang/String;Ljava/lang/String;)V", 3),
    ),
)

private fun analyticsCore1Swaps(): List<MethodSwap> = listOf(
    MethodSwap(
        "Lcom/instagram/analytics/uploadscheduler/AnalyticsUploadAlarmReceiver;",
        voidSmali("public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V", 3),
    ),
)

// Classe nossa (crash log local em Download/InstaPrimeCrashlogs), transplantada do core patcheado.
private const val W13_CRASHLOG_SMALI = """
.class public final Lcom/primemods/w13/W13CrashLog;
.super Ljava/lang/Object;

# interfaces
.implements Ljava/lang/Thread${'$'}UncaughtExceptionHandler;


# static fields
.field private static final FOLDER:Ljava/lang/String; = "InstaPrimeCrashlogs"


# instance fields
.field private final previous:Ljava/lang/Thread${'$'}UncaughtExceptionHandler;


# direct methods
.method private constructor <init>(Ljava/lang/Thread${'$'}UncaughtExceptionHandler;)V
    .registers 2

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcom/primemods/w13/W13CrashLog;->previous:Ljava/lang/Thread${'$'}UncaughtExceptionHandler;

    return-void
.end method

.method private static appContext()Landroid/content/Context;
    .registers 5

    :try_start_0
    sget-object v0, Lcom/primemods/InstaPrime;->ctx:Landroid/content/Context;
    :try_end_2
    .catchall {:try_start_0 .. :try_end_2} :catchall_6

    if-eqz v0, :cond_5

    return-object v0

    :cond_5
    goto :goto_7

    :catchall_6
    move-exception v0

    :goto_7
    const/4 v0, 0x0

    :try_start_8
    const-string v1, "android.app.ActivityThread"

    invoke-static {v1}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v1

    const-string v2, "currentApplication"

    const/4 v3, 0x0

    new-array v4, v3, [Ljava/lang/Class;

    invoke-virtual {v1, v2, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v1

    new-array v2, v3, [Ljava/lang/Object;

    invoke-virtual {v1, v0, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    instance-of v2, v1, Landroid/content/Context;

    if-eqz v2, :cond_24

    check-cast v1, Landroid/content/Context;
    :try_end_23
    .catchall {:try_start_8 .. :try_end_23} :catchall_25

    return-object v1

    :cond_24
    goto :goto_26

    :catchall_25
    move-exception v1

    :goto_26
    return-object v0
.end method

.method private static fileName()Ljava/lang/String;
    .registers 3

    new-instance v0, Ljava/text/SimpleDateFormat;

    const-string v1, "yyyy-MM-dd_HH-mm-ss"

    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    invoke-direct {v0, v1, v2}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v1, Ljava/util/Date;

    invoke-direct {v1}, Ljava/util/Date;-><init>()V

    invoke-virtual {v0, v1}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "crash_"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, ".txt"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method public static install()V
    .registers 2

    :try_start_0
    invoke-static {}, Ljava/lang/Thread;->getDefaultUncaughtExceptionHandler()Ljava/lang/Thread${'$'}UncaughtExceptionHandler;

    move-result-object v0

    instance-of v1, v0, Lcom/primemods/w13/W13CrashLog;

    if-eqz v1, :cond_9

    return-void

    :cond_9
    new-instance v1, Lcom/primemods/w13/W13CrashLog;

    invoke-direct {v1, v0}, Lcom/primemods/w13/W13CrashLog;-><init>(Ljava/lang/Thread${'$'}UncaughtExceptionHandler;)V

    invoke-static {v1}, Ljava/lang/Thread;->setDefaultUncaughtExceptionHandler(Ljava/lang/Thread${'$'}UncaughtExceptionHandler;)V
    :try_end_11
    .catchall {:try_start_0 .. :try_end_11} :catchall_12

    goto :goto_13

    :catchall_12
    move-exception v0

    :goto_13
    return-void
.end method

.method private static report(Ljava/lang/Thread;Ljava/lang/Throwable;)Ljava/lang/String;
    .registers 6

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "--- Device Info ---\n"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, "Brand: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget-object v2, Landroid/os/Build;->BRAND:Ljava/lang/String;

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const/16 v2, 0xa

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    const-string v1, "Model: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    const-string v1, "Android: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget-object v3, Landroid/os/Build${'$'}VERSION;->RELEASE:Ljava/lang/String;

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, " (SDK "

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget v3, Landroid/os/Build${'$'}VERSION;->SDK_INT:I

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, ")\n\n"

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, "--- Thread ---\n"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {p0}, Ljava/lang/Thread;->getName()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    const-string p0, "--- Stack Trace ---\n"

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-static {p1}, Landroid/util/Log;->getStackTraceString(Ljava/lang/Throwable;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private static save(Ljava/lang/Thread;Ljava/lang/Throwable;)V
    .registers 8

    invoke-static {}, Lcom/primemods/w13/W13CrashLog;->appContext()Landroid/content/Context;

    move-result-object v0

    if-nez v0, :cond_7

    return-void

    :cond_7
    invoke-static {p0, p1}, Lcom/primemods/w13/W13CrashLog;->report(Ljava/lang/Thread;Ljava/lang/Throwable;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/String;->getBytes()[B

    move-result-object p0

    invoke-static {}, Lcom/primemods/w13/W13CrashLog;->fileName()Ljava/lang/String;

    move-result-object p1

    nop

    sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I

    const/16 v2, 0x1d

    const/4 v3, 0x0

    if-lt v1, v2, :cond_79

    :try_start_1b
    new-instance v1, Landroid/content/ContentValues;

    invoke-direct {v1}, Landroid/content/ContentValues;-><init>()V

    const-string v2, "_display_name"

    invoke-virtual {v1, v2, p1}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    const-string v2, "mime_type"

    const-string v4, "text/plain"

    invoke-virtual {v1, v2, v4}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    const-string v2, "relative_path"

    sget-object v4, Landroid/os/Environment;->DIRECTORY_DOWNLOADS:Ljava/lang/String;

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v5, "/InstaPrimeCrashlogs"

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v1, v2, v4}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    invoke-virtual {v0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v2

    sget-object v4, Landroid/provider/MediaStore${'$'}Downloads;->EXTERNAL_CONTENT_URI:Landroid/net/Uri;

    invoke-virtual {v2, v4, v1}, Landroid/content/ContentResolver;->insert(Landroid/net/Uri;Landroid/content/ContentValues;)Landroid/net/Uri;

    move-result-object v1

    if-eqz v1, :cond_76

    invoke-virtual {v0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v2

    invoke-virtual {v2, v1}, Landroid/content/ContentResolver;->openOutputStream(Landroid/net/Uri;)Ljava/io/OutputStream;

    move-result-object v1

    if-eqz v1, :cond_76

    invoke-virtual {v1, p0}, Ljava/io/OutputStream;->write([B)V

    invoke-virtual {v1}, Ljava/io/OutputStream;->close()V

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "/Download/InstaPrimeCrashlogs/"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1
    :try_end_75
    .catchall {:try_start_1b .. :try_end_75} :catchall_77

    move-object v3, v1

    :cond_76
    :goto_76
    goto :goto_9f

    :catchall_77
    move-exception v1

    goto :goto_76

    :cond_79
    :try_start_79
    new-instance v1, Ljava/io/File;

    sget-object v2, Landroid/os/Environment;->DIRECTORY_DOWNLOADS:Ljava/lang/String;

    invoke-static {v2}, Landroid/os/Environment;->getExternalStoragePublicDirectory(Ljava/lang/String;)Ljava/io/File;

    move-result-object v2

    const-string v4, "InstaPrimeCrashlogs"

    invoke-direct {v1, v2, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-virtual {v1}, Ljava/io/File;->mkdirs()Z

    new-instance v2, Ljava/io/File;

    invoke-direct {v2, v1, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    new-instance v1, Ljava/io/FileOutputStream;

    invoke-direct {v1, v2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    invoke-virtual {v1, p0}, Ljava/io/FileOutputStream;->write([B)V

    invoke-virtual {v1}, Ljava/io/FileOutputStream;->close()V

    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v3
    :try_end_9d
    .catchall {:try_start_79 .. :try_end_9d} :catchall_9e

    goto :goto_9f

    :catchall_9e
    move-exception v1

    :goto_9f
    if-nez v3, :cond_c6

    :try_start_a1
    const-string v1, "crashlogs"

    invoke-virtual {v0, v1}, Landroid/content/Context;->getExternalFilesDir(Ljava/lang/String;)Ljava/io/File;

    move-result-object v1

    if-nez v1, :cond_ad

    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object v1

    :cond_ad
    invoke-virtual {v1}, Ljava/io/File;->mkdirs()Z

    new-instance v2, Ljava/io/File;

    invoke-direct {v2, v1, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    new-instance p1, Ljava/io/FileOutputStream;

    invoke-direct {p1, v2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    invoke-virtual {p1, p0}, Ljava/io/FileOutputStream;->write([B)V

    invoke-virtual {p1}, Ljava/io/FileOutputStream;->close()V

    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v3
    :try_end_c4
    .catchall {:try_start_a1 .. :try_end_c4} :catchall_c5

    goto :goto_c6

    :catchall_c5
    move-exception p0

    :cond_c6
    :goto_c6
    if-eqz v3, :cond_e5

    :try_start_c8
    new-instance p0, Ljava/lang/StringBuilder;

    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    const-string p1, "Crash log: "

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    const/4 p1, 0x1

    invoke-static {v0, p0, p1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V
    :try_end_e3
    .catchall {:try_start_c8 .. :try_end_e3} :catchall_e4

    goto :goto_e5

    :catchall_e4
    move-exception p0

    :cond_e5
    :goto_e5
    return-void
.end method


# virtual methods
.method public uncaughtException(Ljava/lang/Thread;Ljava/lang/Throwable;)V
    .registers 4

    :try_start_0
    invoke-static {p1, p2}, Lcom/primemods/w13/W13CrashLog;->save(Ljava/lang/Thread;Ljava/lang/Throwable;)V
    :try_end_3
    .catchall {:try_start_0 .. :try_end_3} :catchall_4

    goto :goto_5

    :catchall_4
    move-exception v0

    :goto_5
    iget-object v0, p0, Lcom/primemods/w13/W13CrashLog;->previous:Ljava/lang/Thread${'$'}UncaughtExceptionHandler;

    if-eqz v0, :cond_c

    invoke-interface {v0, p1, p2}, Ljava/lang/Thread${'$'}UncaughtExceptionHandler;->uncaughtException(Ljava/lang/Thread;Ljava/lang/Throwable;)V

    :cond_c
    return-void
.end method
"""
