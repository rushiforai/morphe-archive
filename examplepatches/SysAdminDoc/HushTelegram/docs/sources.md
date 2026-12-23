# Where the Telegram patches come from

HushTelegram started on 2026-09-30. Before writing a patch we went through every public patch source we could find for Telegram (`org.telegram.messenger`, `org.telegram.messenger.web` and `org.telegram.messenger.beta`), the Xposed modules that hook it, and the forks built from its code. This page is what we found and what we took from each.

There are twenty-eight Morphe or ReVanced patch sets for Telegram. Twelve of them come from one family, the Paresh lineage, and three are copies of HushTelegram. Morphe's official bundle and ReVanced ship nothing for Telegram. HushTelegram hasn't adopted Telegram code from any of these sources.

This page is the readable version. The one the scripts hold us to is [sources/telegram-sources.json](../sources/telegram-sources.json), which records every source with its branches and the commits we last read them at, its license and a hash of the license text, the Telegram builds it declares, its features, and what we're allowed to take from it.

A feature list records what a source offers. It doesn't approve every feature for HushTelegram. These repositories are research references, not dependencies that HushTelegram follows automatically. Archived clients can still explain demand for a feature, but they don't establish current maintenance.

## How a source gets in

Each source in the ledger gets one of four answers:

- **adopted** means HushTelegram ships code from it. No Telegram source is adopted today.
- **candidate** means its license lets us port code, and we might, once the checks below pass.
- **behavior-only** means we never port its code. We can read what it does and find the same thing in Telegram's own code, and that's all.
- **rejected** means it's licensed but there's nothing there to take.

A source with no license, or one whose license can't be combined with GPL-3.0, is behavior-only. So is a source whose Telegram code came from one of those. Before code from a source can ship, the ledger needs the commit it came from, a compatible license with its URL and hash, the source's name in [NOTICE](../NOTICE), a rule in [provenance.json](../provenance.json) naming that repository and commit, and a release receipt showing the patches applied to the Telegram builds the bundle declares.

HushTelegram's own code starts from [HushThreads](https://github.com/SysAdminDoc/HushThreads) at commit b141524, the Threads sibling in the same family. The settings screen, the diagnostics, the pause switch, the release check and the patch-time safety checks all come from there, and every file that did says so in its header. That's family code, not a Telegram source, so it's recorded in provenance.json and NOTICE rather than here.

The current source also includes fresh implementations for Firebase push registration and optional API credentials. The Firebase repair targets the [Installations client's certificate header](https://github.com/firebase/firebase-android-sdk/blob/53c7411df8fb5c577b8d898ead74d087c1cc8f2b/firebase-installations/src/main/java/com/google/firebase/installations/remote/FirebaseInstallationServiceClient.java). The ledger pins this official SDK as a maintained reference under Apache-2.0. No SDK code was adopted. Its original-certificate digest and header bindings have fixture coverage, but genuine push registration still needs a device comparison.

The optional Telegram API patch replaces the paired ID and hash only after checking phone authentication, passkey authentication and native connection setup. A separate optional resource patch replaces the Google Maps SDK key. Both preserve the originals when their options are unset. A signed CLI proof with synthetic inputs changed only those two initialization literals and one manifest value. Native binaries and all resource-table values stayed intact. Real authorization requires an application registered through [Telegram's API portal](https://core.telegram.org/api/obtaining_api_id) and a [Google Maps Android SDK key](https://developers.google.com/maps/documentation/android-sdk/get-api-key) authorized for the installed package and signing certificate.

## The Morphe and ReVanced sets

**[MoonShadowKeeper/Telegram-patchesMorphe](https://github.com/MoonShadowKeeper/Telegram-patchesMorphe)** (GPL-3.0) is the oldest. Its Telegram history starts on 2026-04-17, and it has ten patches for telegram.org's 12.8.3: Remove ads, Disable auto update, Download speed boost and Hide typing indicator, plus Premium, integrity, restriction and anti-delete patches. Its folder layout (ads, content, premium) and most of its patch names turn up four months later in rushiranpise's bundle, so we count it as the root of that family.

**[rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches)** (GPL-3.0), called rushiranpise/morphe-patches until December, is a broad set inside a bundle for many apps. At [main d6c4e1d](https://github.com/rushiforai/morphe-patches/tree/d6c4e1d87d88084d9fb6240738fcc57816eaa828), it has **14 patches for standard and web Telegram 12.10.1, and 15 for Plus Messenger**. The ledger's feature list is the union across those packages. Its signature chain plants Telegram's own certificate in the patched app and answers both Telegram's fingerprint check and the certificate hash Firebase sends with it. The certificate format was useful research evidence. HushTelegram implemented its own repair at the Firebase Installations header and adopted no signature-chain code. The Plus count doesn't add Plus to HushTelegram's supported targets.

**[newuser7171/telegram-morphe-patches-](https://github.com/newuser7171/telegram-morphe-patches-)** (GPL-3.0) is rushiranpise's Telegram set carried on under a third name, retargeted to 12.10.4 and hardened so every target has to exist. It earlier lived at cingxcong and rahul9999xda, both gone now. Its Remove ads looks in the same two places our Hide ads found on its own in 12.10.6: the messages controller's sponsored messages request and the video ads loader.

**[vomw/morphe-patches](https://github.com/vomw/morphe-patches)** (GPL-3.0) is a one-time copy of rushiranpise's set from August, taken before the certificate fix. It's rejected, since the live bundle does everything it does, better.

**[Aunali321/ReVancedExperiments](https://github.com/Aunali321/ReVancedExperiments)** (GPL-3.0) was written separately, in the older ReVanced style, and has been quiet since March. Its six Telegram patches declare no build. It reached the same signature and integrity anchors as the Paresh family on its own, which is good evidence those are the right places.

**[Hari-sys786/telegram-patches](https://github.com/Hari-sys786/telegram-patches)** (GPL-3.0) is a separate set verified against 12.10.1, with fingerprints that fail loudly instead of patching the wrong method. Disable story read marking and Remove promo channels are the two ideas worth checking against the current target, which [AppCompatibilities.kt](../patches/src/main/kotlin/app/morphe/patches/shared/compat/AppCompatibilities.kt) declares. Most of its other patches give users paid Premium features without a subscription or bypass content protection.

The October 11 audit found ten more Morphe and ReVanced sources. Nine of them follow what's above and one doesn't.

**[Paresh-Maheshwari/paresh-patches](https://gitlab.com/Paresh-Maheshwari/paresh-patches)** (GPL-3.0) is the GitLab home of the Paresh lineage, with 31 forks. It patches the web build at 12.9.2 and 12.8.3 and Plus Messenger at 12.9.2. The GitHub address that Awesome Morphe lists for it, [paresh-maheshwari/paresh-patches](https://github.com/paresh-maheshwari/paresh-patches), answers 404, so the ledger keeps it only as a copy. GitLab won't list commits without a token, so the ledger can't watch the Telegram folder alone and counts any new commit.

**[rahul9999xda/morphe-patches](https://github.com/rahul9999xda/morphe-patches)** (GPL-3.0) carries rushiranpise's set on to Telegram 13.4.6 for the store and web builds, with forwarding rules and a settings screen of its own since November. It was the first copy of the lineage on 13.x. **[cingxcong/morphe.patches.telegram](https://github.com/cingxcong/morphe.patches.telegram)** (GPL-3.0) ports the same family to 12.10.5 on its dev and port branches, with a bytecode audit and a fingerprint matrix, and adds Disable rich HTML paste, Enable translations and two Stories patches. Its main branch is still the stock Morphe template, which is why the indexes show it with no patches.

Four more copies of the lineage have nothing the others lack. [rushiforai/paresh-patches](https://github.com/rushiforai/paresh-patches) is a May snapshot on 12.6.4. [Joussflls10/Jouss-Patches](https://github.com/joussflls10/jouss-patches) carries the set on 12.8.3 inside a 58-patch bundle. [WZSE/aapam-patches](https://github.com/wzse/aapam-patches) has one patch, Anti-disappearing media. [sam-reza/RevExp](https://github.com/sam-reza/revexp) is an older copy of Aunali321's ReVanced patches.

Three are independent. [SatanMerde/D-moniakPatches](https://github.com/satanmerde/d-moniakpatches) has five experimental Telegram patches in a 457-patch bundle, and its author says AI wrote it. Block ads and hide stories, Disable proximity sensor and the pinned chats limit are worth a look. [ch3thanhs/stylus](https://github.com/ch3thanhs/stylus) is a font bundle with one patch that forces the system font on 12.10.6, an accessibility idea. [mich111discord/MightyMichs-Patches](https://github.com/mich111discord/mightymichs-patches) unlocks Premium, which is out, and gets a patched app past the Play Integrity check at sign-in.

The December 22 audit found nine more.

- [showfor/morphe-tg-bandwidth](https://github.com/showfor/morphe-tg-bandwidth) (GPL-3.0) is the one with a new idea. It holds downloads to a speed you pick for Wi-Fi and for mobile data, and stops videos from loading far ahead or while they're paused.
- [fyfixCOM/fyfix-patches](https://github.com/fyfixCOM/fyfix-patches) (GPL-3.0) brings the archived Paresh set back at 12.9.2 and adds Disable stories. [umo84/umo84-patches](https://github.com/umo84/umo84-patches) (GPL-3.0) is rahul9999xda's set for the store build alone.
- [sofianeO1/euthopiar-patches](https://github.com/sofianeO1/euthopiar-patches) (GPL-3.0) has one Telegram patch, wallpaper colors in every theme.
- [iamwaqargulzar/auto-morphe-apk-builds](https://github.com/iamwaqargulzar/auto-morphe-apk-builds) (MIT) reads your own API ID from its companion app each time Telegram starts.
- [rebel6969/morphe-patches](https://github.com/rebel6969/morphe-patches) (GPL-3.0) is HushTelegram 0.0.29 for Plus Messenger with Premium features added, which are out. [Jonas8274/HushTelegram](https://github.com/Jonas8274/HushTelegram) mirrors our 13.3.1 version unchanged.
- [SatanMerde/D-moniakPatches-dev](https://github.com/SatanMerde/D-moniakPatches-dev) is D-moniakPatches built on every push.
- [10kx/lustx-patches](https://codeberg.org/10kx/lustx-patches) lives on Codeberg and is described further down.

## Xposed modules

**[Nep-Timeline/Re-Telegram](https://github.com/Nep-Timeline/Re-Telegram)** (GPL-3.0) hooks official Telegram and a long list of forks at run time. Hide Stories and Prohibit channel switching are the ideas to rewrite as patches. A port here means writing the idea again against Telegram's code, not copying hooks. hxreborn's Re-Telegram-CherryFork is a fork of it that adds Cherrygram.

**[shatyuka/Killergram](https://github.com/shatyuka/Killergram)** (GPL-3.0) exists mainly to remove sponsored messages, and it's one measure of how much people want them gone.

**[AetherMagee/KillergramNeo](https://github.com/AetherMagee/KillergramNeo)** (GPL-3.0) extends that lineage with camera and UI hooks. At master 663dc422, its [attachment-camera hook](https://github.com/AetherMagee/KillergramNeo/blob/663dc422920ebcc838b48a05ccd69234d908541c/app/src/main/java/aether/killergram/neo/hooks/AttachCameraBlurPreview.kt) demonstrates lazy preview construction. That's a candidate for letting people choose a gallery item without initializing the camera. The Xposed implementation is a pinned reference, not a HushTelegram dependency. Other UI hooks need individual review, and its restricted-content saving is an idea only. HushTelegram's own switch for files and songs is separate code.

[cinit/TMoe](https://github.com/cinit/TMoe) (GPL-3.0) is an Xposed module for third-party Telegram clients. Its hook entry lists the official store, web and beta packages beside Plus Messenger and a long run of forks, which settles the earlier doubt about official Telegram. Showing message IDs, turning off the swipe between channels and hiding sponsored messages are its ideas. Its anti anti-forward and anti anti-copy switches get past a channel's protection, so they could only come back as switches that start off. The [5ec1cff/tmoe](https://github.com/5ec1cff/tmoe) and [pockyneko/tmoe-release](https://github.com/pockyneko/tmoe-release) repositories match it file for file, and [vaginessa/TMoe2024](https://github.com/vaginessa/tmoe2024) is a 2024 copy with an anti-delete hook added.

The audit also recorded a run of small modules that hook official Telegram. Most are old, and only a few are licensed to port.

- Ads and sponsored messages: [NoAdsTelegram](https://github.com/igormsc/ai.noads.noadstelegram) and [TgHooker](https://github.com/recodeliner/tghooker), both unlicensed, and [tgadblocker](https://github.com/Howard20181/io.github.tehcneko.tgadblocker), which Killergram makes redundant.
- Download speed: [TeleSpeed](https://github.com/Xposed-Modules-Repo/io.github.tehcneko.telespeed) and [Telegram Speed Hook](https://github.com/araafroyall/telegram-speed-hook).
- Ghost mode and privacy: [TelePro](https://github.com/SQSh1/TelePro_Module_Lsposed) hides online, seen and typing status. [BlackGram](https://github.com/KunoiSayami/blackgram) hides your phone number and is AGPL-3.0, so it's behavior-only. [DisableTGscreenshot](https://github.com/Xposed-Modules-Repo/io.github.lsposed.disabletgscreenshot) sets the secure window flag everywhere.
- Interface: [TG-Liquid-Glass](https://github.com/YuanhaoBei/TG-Liquid-Glass) restyles the bottom bar, [telegram_reasonable](https://github.com/exzhawk/telegram_reasonable) hides the tabs and changes gestures, [Healergram](https://github.com/droserasprout/healergram) removes the archive button, [TelegramDisableStories](https://github.com/xWTF/TelegramDisableStories) turns Stories off, [DisableTGAnims](https://github.com/frknkrc44/DisableTGAnims) (AGPL-3.0) turns animations off, and [TgEmojiReplacer](https://github.com/thermatk/TgEmojiReplacer) swaps the emoji set.
- Other: [TgPlus](https://github.com/Etherrrr/TgPlus) has an anti-delete hook that marks the message with its own flag, [TGRepeat](https://github.com/kenler/TGRepeat) adds a repeat button, [TelegramBlackList](https://github.com/arition/TelegramBlackList) filters messages from a list, and [TelegramHelper](https://github.com/Bitm-m/TelegramHelper) only fakes Premium and removes forwarding limits.

[JeelsBoobz/Killergram](https://github.com/JeelsBoobz/Killergram) is a repackaged copy of Killergram.

Four more turned up in December. [wgplus](https://github.com/AliHaider704/wgplus) (MIT) runs a WireGuard or AmneziaWG tunnel inside Telegram, so nothing else on the phone goes through it. [telegram-message-filter-lsposed](https://github.com/T8numen/telegram-message-filter-lsposed) (MIT) filters messages by keyword, by the channel they came from and by the username a message's button leads to. [NexFusion-Extras](https://github.com/a092devs/NexFusion-Extras) (GPL-3.0) has a small Telegram part, and [TelegramGlass](https://github.com/cxcjk666-byte/TelegramGlass), unlicensed, only colors the system bars.

## Off GitHub and GitLab

The audit can only read GitHub and GitLab, so a source hosted somewhere else is written down by hand with the version an index last showed. A newer version brings it back up.

- [reseam/patches](https://git.reseam.app/reseam/patches) is a bundle for the ReSeam patch engine, not Morphe, on its own Forgejo server. Its Telegram part (12.10.6, at v1.24.0-dev.1) hides sponsored ads, keeps push working after re-signing by spoofing the signature, and adds screenshots, a download boost, a deleted-message archive, restriction bypasses, message details, folders on the main screen, Unlock Pro and an auto-update switch. Nothing comes from it. The bypasses, the archive and Unlock Pro are on the list below, and the rest is a different engine's code.
- [10kx/lustx-patches](https://codeberg.org/10kx/lustx-patches) (GPL-3.0, at v1.39.0) is a Morphe bundle that moved to Codeberg after GitHub closed its author's account. It has 15 Telegram patches: ads, a download boost, exact message times, a theme and name of its own, Ghost mode, deleted and view-once messages, the usual bypasses and Unlock Premium. HushTelegram has its own version of the ones it wants.

## Forks

Telegram's Android source is public under GPL-2.0-or-later, and a lot of forks build on it: Nekogram, Nagram, NagramX, Nnngram, Cherrygram, OctoGram, Forkgram, Momogram and older ones like exteraGram, AyuGram's Android port and OwlGram. They're whole apps with their own packages, so the ledger treats them as client research rather than patch sources. They're still useful evidence of what people want. Hide Stories, hiding the typing and online status, hiding similar-channel suggestions, opening links in your own browser and a faster downloader all come up again and again.

[NagramX](https://github.com/risin42/NagramX) was **verified archived on 2026-10-01**. Its archive date wasn't established. The ledger pins [dev 2db685af](https://github.com/risin42/NagramX/tree/2db685af00a4352c877ecf96474cbf0494284715), and its paste and transfer reports are historical references. They aren't evidence that the client is still maintained.

Nekogram's local UI features remain research candidates and need the same review as any other source. Several patch sets also target Plus Messenger (`org.telegram.plus`). HushTelegram has patched Plus Messenger beside official Telegram since 0.0.27, with every patch read against Plus's own build, and the recorded third-party Plus write-up supplies no client code to adopt. This ledger makes no claim about either client's account or network behavior.

## Premium and protected content

Premium on the client, getting past a channel's forward or save protection, content Telegram hides for age or legal reasons and a higher account limit are popular, and the sets above ship them. Premium on the client and a higher account limit are out for good since November 24, 2026, so HushTelegram never takes a set's Premium patches. Since December 2, 2026, nothing new that could get an account banned goes in either, new ways past content protection and hidden content included. The switches that already shipped (Bypass integrity check, Bypass channel restrictions with Open restricted channels, and Keep deleted messages) stay. Anything that goes past another person's choice (content protection, self-destructing media, secret chats) is its own switch that starts off.

None of this changes a source's licence or its standing here. Code still comes only from an adopted source, and none of the sets above is adopted.

## Where HushTelegram is listed

Snapshot checked on October 3, 2026, and Awesome Morphe on October 11. All five catalogs list HushTelegram. Verify the links before relying on them.

| Catalog | Verified entry |
|---|---|
| Morphe community directory | [Live catalog](https://morphe-patches.software/data/bundles.json) |
| Jman's Patch Bundle Registry | [HushTelegram import link](https://patch-bundles.api.jmancentral.com/api/v3/bundle?source_url=https%3A%2F%2Fgithub.com%2FSysAdminDoc%2FHushTelegram&version=latest&channel=stable) (the registry was ReVanced Patch Bundles until October 2026; this link answered v0.0.12 on October 11) |
| Morphe Patch Tracker | [Deployed HushTelegram entry](https://drnx64.github.io/morphe-track-patches/data/bundles/hushtelegram_stable.json) |
| Morphe Archive | [Repository list](https://github.com/rushiforai/morphe-archive/blob/main/repos.txt) |
| Awesome Morphe | [Bundle list](https://raw.githubusercontent.com/nvbangg/awesome-morphe/main/data/bundles.json) (lists the web and beta packages; the README doesn't name bundles) |

At the October 3, 2026 check, Jman's metadata and the deployed tracker described v0.0.6 with 18 patches. The community directory read the newer source catalog, which had 22. Those were separate snapshots, and HushTelegram has published newer releases since. Check the README and CHANGELOG for the current release facts.

On that date, the tracker page and its HushTelegram entry both returned HTTP 200. Its catalog uses one file per bundle. A missing generic bundles.json URL didn't show that HushTelegram was absent. The Archive's discovered repository list already included the project, so another custom_repos.txt addition wasn't needed.

