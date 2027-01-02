## [1.5.1](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.5.0...v1.5.1) (2027-01-01)

BlueIT 1.5.1 fixes dark theme rendering on TikTok 48.4.2 and keeps all 43 patches available for both 48.4.2 and 46.7.3.

- Watch history preserves the original thumbnail colors, including cached covers. The header, date filter and loading placeholders follow the dark theme.
- Repost bubbles and the repost list have readable text, including reply labels and newly loaded rows.
- The bottom navigation keeps its glass styling across feed changes. The status bar covers the previous video after a swipe.
- Feed menus, share controls and Shop order cards pick up theme colors earlier. The account guard label stays clear of recipients in the Friends share sheet.

Refresh the BlueIT source in Morphe Manager or import `patches-1.5.1.mpp` locally. Repatch the original global TikTok APK to apply the fixes.

[Compatibility and device tests](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/blob/v1.5.1/docs/tiktok-48.4.2.md)

## [1.5.0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.4.1...v1.5.0) (2026-12-29)

BlueIT 1.5.0 adds six optional tools to the 43-patch catalog for TikTok 48.4.2 and 46.7.3.

- **Account guard** shows the active account next to supported actions. The label moves from the comment header to the toolbar when the keyboard opens.
- **Smart share history** shows when you last shared a video with a recipient and asks before a repeat send.
- **In-video search** jumps to a phrase in timed subtitles. **Automatic part finder** finds related parts by the same creator among posts TikTok has loaded.
- **Comment update tracker** highlights new comments and replies and lets you save discussions.
- **Interactive theme editor** lets you select and style individual interface elements. Creator names and posting dates can be selected separately.

Dark themes now cover the comment panel in search results, the expanded input area, voice replies and their transcripts.

Refresh the BlueIT source in Morphe Manager or import `patches-1.5.0.mpp`. Select the tools you want when patching the original global TikTok APK, then enable them in **BlueIT Service → BlueIT tools**. All six start disabled. See the [tools guide](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/blob/v1.5.0/docs/blueit-tools.md) for setup and limitations.

## [1.4.1](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.4.0...v1.4.1) (2026-12-29)

Theme engine fixes

## [1.4.0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.2...v1.4.0) (2026-12-28)

- All 37 BlueIT patches now support the global TikTok 48.4.2 single APK. TikTok 46.7.3 remains supported.
- Fixed a crash when the first video starts and updated the playback, feed, gesture, download and settings hooks for 48.4.2.
- Improved video captions, Friends, LIVE search, comments, profiles and messaging. Activity center and its ad reviews tab now follow the selected dark theme.
- Built with Morphe Patcher 2.9.1. The 38-patch configuration on a Galaxy A56 completed without patch warnings.

Refresh the BlueIT source in Morphe Manager or import `patches-1.4.0.mpp` locally. Select an unmodified global APK for `com.zhiliaoapp.musically`. The 38-patch phone test included Morphe's separate **Disable Play Store updates** patch.

The [device report](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/blob/v1.4.0/docs/theme-48.4.2-audit.md) and [coverage table](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/blob/v1.4.0/docs/tiktok-48.4.2.md) describe the checks and remaining visual limitations.

## [1.2.2](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.1...v1.2.2) (2026-10-26)


### Bug Fixes

* **tiktok:** adapt CAPTCHA fingerprints for Morphe Patcher 2.x ([0790a3f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0790a3f04ef66880973dbadf3b6f012fb93c33ed))





## 1.2.2

## [1.2.1](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0...v1.2.1) (2026-10-26)


### Bug Fixes

* **tiktok:** restore feed filter matching with Morphe Patcher 2.x ([19ca8fe](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/19ca8fe1d328aceada4f565bac4ff6d3f9406d16))





## 1.2.1

# [1.2.0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.1...v1.2.0) (2026-09-24)


### Bug Fixes

* **ci:** pin TikTok acceptance APK version ([b6958b8](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b6958b870e44094df960b1f85e76e3581c132e2e))
* **ci:** pin TikTok discovery APK version ([73f4497](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/73f44977a3e6c7aa8124bdfd6917a9e47c1ae888))
* **clear-display:** activate controller on first frame ([cc17bb3](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cc17bb33f99573feb3fe7084a75330bbe9eb8f9a))
* **clear-display:** fall back safely on TikTok 46.7.3 ([f67a4d6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/f67a4d69ddd986c3457fbb0edfe44efc3fb5f0d7))
* **clear-display:** hook exact 46.7.3 reset lifecycle ([5811977](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/581197743fbf673e122b6607e5b7e5d6a72081e4))
* **clear-display:** keep release commit semantic ([6bc69d9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6bc69d97dff7d23f65f2763817cb139735e18a23))
* **clear-display:** remove verifier-risky automatic render fallback ([7b34ac0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/7b34ac08473504855f6339e96e224e0c7ee805f6))
* **clear-display:** restore automatic event semantics ([bbe805f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/bbe805f51cb4a052d884475993107fd2e9152d86))
* **clear-display:** trigger from native panel reset ([2d4c95d](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2d4c95d3b0dc20757b796c4a64809cfe4c2538db))
* **clear-display:** use pinch source for automatic fallback ([fb8e46b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/fb8e46b4a786575aca5e9e85c6980c7e9d6634b7))
* **dev:** publish activity and drawer corrections ([6fbb6d5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6fbb6d5869d25ef23f950211d9a565edcdf8adb2))
* **dev:** publish activity and drawer V2 plus pinned 46.7.3 CI ([956f728](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/956f728360b31b59f42926e65cc28e24327544bb))
* **dev:** publish clear display trigger and sidebar overlay guard ([0aeec66](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0aeec66c3b1973dfed70b8f1839ac47ea2603d4f))
* **dev:** publish dynamic list and profile overlay V3 ([db61518](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/db615181171dd6610ba1e357481e3fb2c47f752e))
* **dev:** publish final Compose theme coverage ([b696452](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b696452379560bc0cd58da8dfed4693edf0a415a))
* **dev:** publish live inbox, activity and profile overlay corrections ([e42245b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e42245b8267490439af4f05d562fdb635af690db))
* **dev:** publish native clear display and Compose theme fixes ([cf4d9e2](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cf4d9e2d81b8f95a97ae26f97424276b0cb02e55))
* **dev:** publish native profile menu and pager draw corrections ([a792458](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a792458261d7d2facd113ef938c631e489d3ea99)), closes [#6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/issues/6)
* **dev:** publish obfuscated TUX color mapping ([a88aab6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a88aab68795c822cd769b082e1f4db04640f5af7))
* **dev:** publish realtime theme guard ([c1bb5ff](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c1bb5ffd4723199bcea7611bc98b1dee99639f1b))
* **dev:** publish startup recovery defaults ([6a1b709](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6a1b7091d443ce63ddeb01310794edaad69e55c6))
* **dev:** publish Theme Engine and settings placement fixes ([9ec0fd7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9ec0fd7dc28816ced1bbcf85f65633a288a0444c))
* **dev:** publish Theme Engine persistence and TUX coverage ([6329899](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/632989934bad08ba76ce88966821b79587bb3c5e))
* **dev:** publish Theme Engine runtime and Interface crash fixes ([a6e5aa7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a6e5aa7fc1c5b2297b9bbaf3083937eaf4f9514d))
* **dev:** publish Theme Engine startup crash guard ([45a9693](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/45a96932dbaabfc1c1fc3ce9ad63589fa67d7f1d))
* **dev:** publish themed settings and verifier-safe clear display ([5e7b7b9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/5e7b7b9b3476765fc5e5b0aa10070984a4fa9fa1))
* **dev:** publish TikTok TUX Theme Engine coverage ([09236d4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/09236d4b6a5f015b7dcf9da74cc845a3a9c90a08))
* **dev:** publish verified classic profile and drawer hook corrections ([3018e64](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/3018e64e608473d98b6886d0eac67977ae960a9e))
* **dev:** publish verified native theme targets and reusable hook discovery ([37fb9b0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/37fb9b0dbb58be078915cd71cebbe0462602a285))
* **dev:** publish verified profile drawer and native tab bar corrections ([94786d4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/94786d44dac176410eb7ea1fa06eafd119266ea5))
* **dev:** publish verified search, inbox and profile theme corrections ([2ee1cff](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2ee1cffa1204954870ea29dd758864945405f8fb))
* **dev:** trigger confirmed theme release ([76e922c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/76e922c8a79fa7ab5aa1c541fa60140b2c58eba2))
* **discovery:** handle DEX Unicode and smali field opcodes ([0fd9af5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0fd9af543dc4e3b30ad1600b7c6bc8bf954cf023))
* **discovery:** preserve original APK methods before patch mutations ([f588f03](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/f588f03157be6cf6875ef2c5b4f29c155ec9530a))
* **recovery:** make automatic clear display opt-in ([6384c7b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6384c7b4a62238519451432306af752769d6f48e))
* **recovery:** make Theme Engine opt-in temporarily ([f424f01](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/f424f01cd0a237b9164970816aaf4873130c526e))
* scope feed filters and use TikTok native clear display ([a87eadc](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a87eadcce013498e73d46f3b493519119c3cfcf8))
* **settings:** keep Interface section visible for Theme Engine ([200f8e3](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/200f8e3950846bf72795907810b865b47b14f237))
* **settings:** resolve 46.7.3 compose settings rows semantically ([a9c5951](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a9c59514daa100f665f8854b173cb317e27aafeb))
* **settings:** restore proven app-private preference backend ([c45a7be](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c45a7be140066074c00128f9f1ae8f982341eaf9))
* **theme,clear-display:** finish settings hooks and verifier-safe auto clear ([a44d39f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a44d39f1ef1e82351c9851b70bafb197437c81dc))
* **theme:** add fail-open runtime bootstrap ([bfec347](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/bfec347d8eb84bbd60ef4396b0d014757ec93ce8))
* **theme:** apply dynamic surfaces before draw ([edd6501](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/edd650108bb036be93b1c5e56bc9811c85b59c16))
* **theme:** arm profile overlay guard on live profile labels ([ffac7b4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/ffac7b473d9ba21872b674820cad8e1efb7e0ec5))
* **theme:** bind Compose injection to renderer method ([9cd375b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9cd375b65c1544a50f5ec0cd68d7c78b9caacbe8))
* **theme:** bind native surface roots and add reusable hook discovery ([e51abe2](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e51abe2cf1d69f7c01fdf47ccdd395e7e039259d))
* **theme:** broaden TUX semantic color resolution ([2f7c402](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2f7c40273614e095ca3b105d60948e013c0f4f5c))
* **theme:** classify Compose colors by app mode ([4e85cd9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4e85cd90c3b9163c1b3c93ec09e2be392b46f5e7))
* **theme:** classify obfuscated TUX colors by stock value ([83a6001](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/83a6001d908b601b825ed884434280b8cc31979b))
* **theme:** compensate profile shift without drawer detection ([cd92c77](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cd92c779062c7c542f55a78d496c2c8d909dcad1))
* **theme:** compile runtime apply logging ([14509e0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/14509e0011bd54c06fb96c6964008c2209a80bb2))
* **theme:** compile runtime theme logging ([105ad95](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/105ad95ec79b3799a3a9cf46b95e3a0d7ff829e0))
* **theme:** complete navigation transparency and validated hook discovery ([71492a7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/71492a7990477b6f0dc21cb32077850363c8497a))
* **theme:** confine surface colors to themed TikTok UI ([392a60a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/392a60aad78af1035b379d58871a039ffd057239))
* **theme:** correct search backgrounds and live inbox drawer hooks ([d64bf1f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/d64bf1f712f99cfa8dc1ca700a0f3596d7fc36e5))
* **theme:** cover native profile menu and late pager scrolling ([232bf9c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/232bf9c28134db0b9bf2f9e8cf4a3f8021681667))
* **theme:** derive dynamic list surfaces from live rows ([b1b0df0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b1b0df04ab773fc25347933d03336d37d7e7bde3))
* **theme:** distinguish inbox dispatcher from base row binding ([9fb58ff](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9fb58ff7a689a98e55ba81e35edea59c0ebdbef2))
* **theme:** drive BlueIT settings from active palette ([41e9a92](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/41e9a9256e83c5b62d99ce9079d09eecb7faedfa))
* **theme:** expose Theme Engine status in BlueIT ([cac012c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cac012c42aaba6698d5a21d160980f2163ee74f2))
* **theme:** hook actual profile sidebar fragment ([cac23c0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cac23c0087869e5d18031a5dc8a690cf8c7cc634))
* **theme:** hook bottom navigation and profile sidebar ([c59a1a6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c59a1a614cfd930553b0d9531b4d4a51045a3015))
* **theme:** hook complete TUX color resolver path ([b8735bb](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b8735bbb69f82bb3e86dba75c5c054418e95fac3))
* **theme:** hook native Compose palette provider ([47f3e12](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/47f3e126997ec7460a2e808556fde9660e35f1d6))
* **theme:** hook TikTok 46.7.3 TUX colors ([0a198ab](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0a198abb7a12c76908becc70fd05c05df1759bbc))
* **theme:** initialize runtime after context hook ([61fc20a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/61fc20ad4b434f209d1e046bc851fca0d5598bdb))
* **theme:** install activity and profile overlay guards ([ddeafbe](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/ddeafbe480a0e2bd6b1c51b5e405106d4292ebec))
* **theme:** install activity surface guard ([530ee67](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/530ee673daa719a17fdaf4b15424e9f2bc096d93))
* **theme:** install realtime UI guard ([4f8a1da](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4f8a1da3099385e4559c371a84d67cd25531cf4b))
* **theme:** keep BlueIT theme across navigation ([1389e27](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/1389e27f97b54ca7711c83553e5d3771717ff190))
* **theme:** keep dynamic inbox and activity surfaces themed ([b2f6346](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b2f634635ad58b11feeff680bc7aa157655564f6))
* **theme:** keep profile drawer as overlay ([027402a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/027402a6c4a7514505bf9e280bd699f7e8a33c2c))
* **theme:** keep profile stationary by screen position ([9b8690f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9b8690f9270369227319af5706b241da2d7e87d4))
* **theme:** keep profile underlay stationary ([e7b1d54](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e7b1d54c378b2e933b44b8cf31c63198bda734d5))
* **theme:** keep runtime styling attached to TikTok surfaces ([2405ee0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2405ee0bc9e2c0484938d556380841260c5d4783))
* **theme:** make bootstrap register-safe ([05f9d56](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/05f9d563a715dfa53b6b0893a40946509df7083f))
* **theme:** make preset selection single-source ([34a46f7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/34a46f7c564e2e1897f8fbd878ed9b2b641b1fdb))
* **theme:** make surface styling bounded and fail-open ([c62a596](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c62a5961e176e5ffb17136deaec81b058016ce35))
* **theme:** map native settings Compose colors ([3142096](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/314209685bb20bf2f58b248f05df086c887a5ea3))
* **theme:** match TUX resolver class descriptor ([ecac8f2](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/ecac8f28b8ea809dc7d4efbda49f9026ba925b47))
* **theme:** paint complete activity recommendation section ([0c09aa5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0c09aa54f77a984adbe01f24a871ccc67eb0e858))
* **theme:** persist runtime preset independently ([c7f3971](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c7f3971a2183f5846a2efbbcc130fe145338302d))
* **theme:** preserve direct-message bubble layouts ([be5543c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/be5543c8340d1202166c87c9f1868049df775e55))
* **theme:** preserve patch seed until bootstrap ([a836209](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a8362094ba5cb03d4401bc89d9c256eb458dd535))
* **theme:** preserve TUX generic converter types ([2554ccb](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2554ccbc5f177ae7f91f24aa1706d7e3b886c6fa))
* **theme:** publish confirmed inbox activity and drawer fixes ([fac197e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/fac197eb0788cb7ea92a1af70b0caca26cccc55b))
* **theme:** recover dev1 preset initialization ([48f0e31](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/48f0e311b2137c60beb2e534e0b49ee61e3d4eaa))
* **theme:** refresh BlueIT UI when preset changes ([9c9f68e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9c9f68e09608999b7c5fce976cfecc23d44150ff))
* **theme:** remap native Compose palette ([be78bb5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/be78bb596b46762524b083942a6602919de723b7))
* **theme:** remove missing color-picker resource dependency ([f62822d](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/f62822d48c2b12e2b21fb6f5ace65d6c890948af))
* **theme:** remove startup layout feedback loop ([77b370a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/77b370af8bc0ad4e43b3054ea2ea9e30bb9bd20b))
* **theme:** replace failed activity and drawer heuristics ([55e8685](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/55e8685e7fce6fd35464a99ae3a225e334ab6e74))
* **theme:** restore classic profile and protect drawer hook entry paths ([a47b9d0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a47b9d0040ce96d8e8ba745fa44d142193382fa6))
* **theme:** route generic TUX colors through converter ([d5d83c3](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/d5d83c32bbba97fb4eac15b869a94c7ece8c814e))
* **theme:** route startup through fail-open bootstrap ([dc31b53](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/dc31b53df2c9ec1ea0ff8babc33a4aa270599c65))
* **theme:** show Theme Engine controls by patch status ([4089c69](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4089c69c7aec523dedd341b6f8becfefffc45975))
* **theme:** stop generic sidebar root push ([2fb44ef](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2fb44ef776850a2253a22f1c8bc60c9f8bd51b7d))
* **theme:** stop patch default from overriding runtime choice ([890378d](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/890378dc52747853d64df140d18dd3448d1ad022))
* **theme:** style activity recommendations before draw ([11bbb59](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/11bbb59a11885273a3886e863b31049dfc069d5f))
* **theme:** style live inbox cells and activity hierarchy ([309556a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/309556ad6a39aa01c37ae0a768430cedcf2b990a))
* **theme:** target actual tab bar and preserve profile behind drawer ([d925835](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/d925835a58d6d71bb95ebb4b565f45e2847914cb))
* **theme:** theme BlueIT menu cards and icons ([7db0927](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/7db09277a69fbcd5ac959955faf979c49ed511b6))
* **theme:** theme BlueIT settings header accent ([ec92338](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/ec923380ef5f81e6450fcfd397dadc33c1701313))
* **theme:** theme settings Compose and stop profile push ([4ccb797](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4ccb79750eaf80245f176554c04c86fc73e9da6f))
* **theme:** use range-safe bootstrap calls ([927684c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/927684c5aa3429db66693e00c36c7c8c25d0180c))
* **tiktok:** correct 46.7.3 emoji experiment owner ([448a86d](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/448a86dad6ca5585fb267253360de6da16a2350b))
* **tiktok:** migrate 46.7.3 captcha callback ([3bb3757](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/3bb37575491fee8f5ae0c7bda90216ec012af777))
* **tiktok:** migrate 46.7.3 feed fingerprints ([1ce22d7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/1ce22d79bcdc8a7cf8c64dc3fd34d2275aad36cc))
* **tiktok:** migrate 46.7.3 offline option writes ([1851759](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/18517594099ba64b418bdf3deff31468486b3e54))
* **tiktok:** migrate 46.7.3 quick-action fingerprints ([4390bf9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4390bf93083b50d81e6d1a7ae7bbaec24da90199))
* **tiktok:** migrate clear display reset fingerprint ([185ae6c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/185ae6c9ed788c0636fc134f20b6a34431edaf9f))
* **tiktok:** migrate comment translation completion fingerprint ([e989b2e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e989b2ed689854dc2df9a0c2208782da52d3d7a1))
* **tiktok:** migrate offline option config fingerprint ([2d8c4a6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2d8c4a6cec2feeb36b58c921e165e9c3ca863b87))
* **tiktok:** patch 46.7.3 long-press quick-share provider ([6398d97](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6398d97510c407b108c0b345d1a134fb98c4edcb))
* **tiktok:** patch 46.7.3 quick-comment emoji gate ([0cc977f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0cc977f061b9c434a044af9cec6e300451bfbd77))
* **tiktok:** publish accepted 46.4.3 feed fixes ([a8f7102](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a8f7102b1e2338ec1e43fb1a93362f96b1b5a684))
* **tiktok:** publish final 46.4.3 FYP UI handoff filter to dev ([3ea32d8](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/3ea32d87edbc1adad9cd61731e34495d17a30a28))
* **tiktok:** publish views-per-like ratio correction to dev ([c2bcd5b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c2bcd5bc1c9780d49ab99da5faaf5bf416088faf))
* update BlueIT settings placement and automatic clear display ([5cc12ee](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/5cc12eeb124ace2b88b89c4141ce7fe63961f438))


### Features

* **dev:** publish AI filter and ratio feed fix ([e946561](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e9465613fb632e72aff5db6967556ffbcec2d3c7))
* **dev:** publish expanded Theme Engine and clear display fixes ([dc53ba4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/dc53ba4b78d770ebcc4f45f2bd80c05041ee015b))
* **dev:** publish TikTok 46.7.3 and BlueIT Theme Engine ([8654062](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/86540627a7b753a7cc039a19de7db9c1273ce2f7))
* **theme:** add BlueIT theme settings ([6a8413b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6a8413b820c5ea936f3f96b2b2a68aba5e626c05))
* **theme:** add custom theme color picker ([8e24f62](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/8e24f62547754297fbde70d7ae5afbd9b44744eb))
* **theme:** add theme preset selector ([fda1b24](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/fda1b24e77c089c0e5aaa0bac4e5bec44419ca07))
* **theme:** add TikTok runtime theme engine ([37901da](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/37901da18b4fcfee83540dfb8b6cebb6cd98b046))
* **theme:** expand BlueIT theming and local settings persistence ([7d4c484](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/7d4c484302547021d0052dd54438b4dce92f9f72))
* **theme:** expose BlueIT theme controls ([0027472](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/00274720c2a42341d20078d7900218096678708e))
* **theme:** hook BlueIT theme engine into TikTok ([2c55f5e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2c55f5e79d5ed242823ef7495a52da3dd46ff2e5))
* **tiktok:** target exact 46.7.3 release ([06af705](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/06af705ae5f9078d3752c72c72d7b9bf199a9914))





## 1.2.0

# [1.2.0-dev.24](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.23...v1.2.0-dev.24) (2026-09-14)


### Bug Fixes

* **dev:** publish native profile menu and pager draw corrections ([a792458](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a792458261d7d2facd113ef938c631e489d3ea99)), closes [#6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/issues/6)
* **theme:** cover native profile menu and late pager scrolling ([232bf9c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/232bf9c28134db0b9bf2f9e8cf4a3f8021681667))





## 1.2.0-dev.24

# [1.2.0-dev.23](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.22...v1.2.0-dev.23) (2026-09-11)


### Bug Fixes

* **dev:** publish verified classic profile and drawer hook corrections ([3018e64](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/3018e64e608473d98b6886d0eac67977ae960a9e))
* **theme:** restore classic profile and protect drawer hook entry paths ([a47b9d0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a47b9d0040ce96d8e8ba745fa44d142193382fa6))





## 1.2.0-dev.23

# [1.2.0-dev.22](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.21...v1.2.0-dev.22) (2026-09-10)


### Bug Fixes

* **dev:** publish verified profile drawer and native tab bar corrections ([94786d4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/94786d44dac176410eb7ea1fa06eafd119266ea5))
* **theme:** target actual tab bar and preserve profile behind drawer ([d925835](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/d925835a58d6d71bb95ebb4b565f45e2847914cb))





## 1.2.0-dev.22

# [1.2.0-dev.21](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.20...v1.2.0-dev.21) (2026-09-10)


### Bug Fixes

* **dev:** publish verified native theme targets and reusable hook discovery ([37fb9b0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/37fb9b0dbb58be078915cd71cebbe0462602a285))
* **discovery:** handle DEX Unicode and smali field opcodes ([0fd9af5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0fd9af543dc4e3b30ad1600b7c6bc8bf954cf023))
* **discovery:** preserve original APK methods before patch mutations ([f588f03](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/f588f03157be6cf6875ef2c5b4f29c155ec9530a))
* **theme:** bind native surface roots and add reusable hook discovery ([e51abe2](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e51abe2cf1d69f7c01fdf47ccdd395e7e039259d))
* **theme:** complete navigation transparency and validated hook discovery ([71492a7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/71492a7990477b6f0dc21cb32077850363c8497a))
* **theme:** distinguish inbox dispatcher from base row binding ([9fb58ff](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9fb58ff7a689a98e55ba81e35edea59c0ebdbef2))





## 1.2.0-dev.21

# [1.2.0-dev.20](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.19...v1.2.0-dev.20) (2026-09-09)


### Bug Fixes

* **dev:** publish verified search, inbox and profile theme corrections ([2ee1cff](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2ee1cffa1204954870ea29dd758864945405f8fb))
* **theme:** correct search backgrounds and live inbox drawer hooks ([d64bf1f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/d64bf1f712f99cfa8dc1ca700a0f3596d7fc36e5))





## 1.2.0-dev.20

# [1.2.0-dev.19](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.18...v1.2.0-dev.19) (2026-09-03)


### Bug Fixes

* **ci:** pin TikTok acceptance APK version ([b6958b8](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b6958b870e44094df960b1f85e76e3581c132e2e))
* **ci:** pin TikTok discovery APK version ([73f4497](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/73f44977a3e6c7aa8124bdfd6917a9e47c1ae888))
* **dev:** publish live inbox, activity and profile overlay corrections ([e42245b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e42245b8267490439af4f05d562fdb635af690db))
* **theme:** arm profile overlay guard on live profile labels ([ffac7b4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/ffac7b473d9ba21872b674820cad8e1efb7e0ec5))
* **theme:** compensate profile shift without drawer detection ([cd92c77](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cd92c779062c7c542f55a78d496c2c8d909dcad1))
* **theme:** derive dynamic list surfaces from live rows ([b1b0df0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b1b0df04ab773fc25347933d03336d37d7e7bde3))
* **theme:** install activity and profile overlay guards ([ddeafbe](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/ddeafbe480a0e2bd6b1c51b5e405106d4292ebec))
* **theme:** keep profile stationary by screen position ([9b8690f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9b8690f9270369227319af5706b241da2d7e87d4))
* **theme:** paint complete activity recommendation section ([0c09aa5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0c09aa54f77a984adbe01f24a871ccc67eb0e858))
* **theme:** replace failed activity and drawer heuristics ([55e8685](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/55e8685e7fce6fd35464a99ae3a225e334ab6e74))
* **theme:** style live inbox cells and activity hierarchy ([309556a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/309556ad6a39aa01c37ae0a768430cedcf2b990a))





## 1.2.0-dev.19

# [1.2.0-dev.18](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.17...v1.2.0-dev.18) (2026-09-03)


### Bug Fixes

* **dev:** publish dynamic list and profile overlay V3 ([db61518](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/db615181171dd6610ba1e357481e3fb2c47f752e))





## 1.2.0-dev.18

# [1.2.0-dev.17](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.16...v1.2.0-dev.17) (2026-09-03)


### Bug Fixes

* **dev:** publish activity and drawer V2 plus pinned 46.7.3 CI ([956f728](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/956f728360b31b59f42926e65cc28e24327544bb))





## 1.2.0-dev.17

# [1.2.0-dev.16](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.15...v1.2.0-dev.16) (2026-09-02)


### Bug Fixes

* **dev:** publish activity and drawer corrections ([6fbb6d5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6fbb6d5869d25ef23f950211d9a565edcdf8adb2))
* **theme:** apply dynamic surfaces before draw ([edd6501](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/edd650108bb036be93b1c5e56bc9811c85b59c16))
* **theme:** install activity surface guard ([530ee67](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/530ee673daa719a17fdaf4b15424e9f2bc096d93))
* **theme:** install realtime UI guard ([4f8a1da](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4f8a1da3099385e4559c371a84d67cd25531cf4b))
* **theme:** stop generic sidebar root push ([2fb44ef](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2fb44ef776850a2253a22f1c8bc60c9f8bd51b7d))
* **theme:** style activity recommendations before draw ([11bbb59](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/11bbb59a11885273a3886e863b31049dfc069d5f))





## 1.2.0-dev.16

# [1.2.0-dev.15](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.14...v1.2.0-dev.15) (2026-09-02)


### Bug Fixes

* **dev:** publish realtime theme guard ([c1bb5ff](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c1bb5ffd4723199bcea7611bc98b1dee99639f1b))





## 1.2.0-dev.15

# [1.2.0-dev.14](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.13...v1.2.0-dev.14) (2026-09-02)


### Bug Fixes

* **dev:** trigger confirmed theme release ([76e922c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/76e922c8a79fa7ab5aa1c541fa60140b2c58eba2))
* **theme:** keep dynamic inbox and activity surfaces themed ([b2f6346](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b2f634635ad58b11feeff680bc7aa157655564f6))
* **theme:** keep profile underlay stationary ([e7b1d54](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e7b1d54c378b2e933b44b8cf31c63198bda734d5))
* **theme:** publish confirmed inbox activity and drawer fixes ([fac197e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/fac197eb0788cb7ea92a1af70b0caca26cccc55b))





## 1.2.0-dev.14

# [1.2.0-dev.13](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.12...v1.2.0-dev.13) (2026-09-02)


### Bug Fixes

* **dev:** publish final Compose theme coverage ([b696452](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b696452379560bc0cd58da8dfed4693edf0a415a))
* **theme:** hook native Compose palette provider ([47f3e12](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/47f3e126997ec7460a2e808556fde9660e35f1d6))
* **theme:** remap native Compose palette ([be78bb5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/be78bb596b46762524b083942a6602919de723b7))





## 1.2.0-dev.13

# [1.2.0-dev.12](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.11...v1.2.0-dev.12) (2026-09-02)


### Bug Fixes

* **clear-display:** hook exact 46.7.3 reset lifecycle ([5811977](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/581197743fbf673e122b6607e5b7e5d6a72081e4))
* **clear-display:** trigger from native panel reset ([2d4c95d](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2d4c95d3b0dc20757b796c4a64809cfe4c2538db))
* **dev:** publish native clear display and Compose theme fixes ([cf4d9e2](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cf4d9e2d81b8f95a97ae26f97424276b0cb02e55))
* **theme:** bind Compose injection to renderer method ([9cd375b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9cd375b65c1544a50f5ec0cd68d7c78b9caacbe8))
* **theme:** classify Compose colors by app mode ([4e85cd9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4e85cd90c3b9163c1b3c93ec09e2be392b46f5e7))
* **theme:** hook actual profile sidebar fragment ([cac23c0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cac23c0087869e5d18031a5dc8a690cf8c7cc634))
* **theme:** map native settings Compose colors ([3142096](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/314209685bb20bf2f58b248f05df086c887a5ea3))
* **theme:** theme settings Compose and stop profile push ([4ccb797](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4ccb79750eaf80245f176554c04c86fc73e9da6f))





## 1.2.0-dev.12

# [1.2.0-dev.11](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.10...v1.2.0-dev.11) (2026-09-02)


### Bug Fixes

* **clear-display:** activate controller on first frame ([cc17bb3](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cc17bb33f99573feb3fe7084a75330bbe9eb8f9a))
* **clear-display:** restore automatic event semantics ([bbe805f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/bbe805f51cb4a052d884475993107fd2e9152d86))
* **dev:** publish clear display trigger and sidebar overlay guard ([0aeec66](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0aeec66c3b1973dfed70b8f1839ac47ea2603d4f))
* **theme:** keep profile drawer as overlay ([027402a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/027402a6c4a7514505bf9e280bd699f7e8a33c2c))





## 1.2.0-dev.11

# [1.2.0-dev.10](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.9...v1.2.0-dev.10) (2026-09-02)


### Bug Fixes

* **dev:** publish themed settings and verifier-safe clear display ([5e7b7b9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/5e7b7b9b3476765fc5e5b0aa10070984a4fa9fa1))
* **theme,clear-display:** finish settings hooks and verifier-safe auto clear ([a44d39f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a44d39f1ef1e82351c9851b70bafb197437c81dc))
* **theme:** hook bottom navigation and profile sidebar ([c59a1a6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c59a1a614cfd930553b0d9531b4d4a51045a3015))





## 1.2.0-dev.10

# [1.2.0-dev.9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.8...v1.2.0-dev.9) (2026-09-02)


### Bug Fixes

* **dev:** publish obfuscated TUX color mapping ([a88aab6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a88aab68795c822cd769b082e1f4db04640f5af7))
* **theme:** classify obfuscated TUX colors by stock value ([83a6001](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/83a6001d908b601b825ed884434280b8cc31979b))





## 1.2.0-dev.9

# [1.2.0-dev.8](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.7...v1.2.0-dev.8) (2026-09-02)


### Bug Fixes

* **dev:** publish Theme Engine persistence and TUX coverage ([6329899](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/632989934bad08ba76ce88966821b79587bb3c5e))
* **theme:** broaden TUX semantic color resolution ([2f7c402](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2f7c40273614e095ca3b105d60948e013c0f4f5c))
* **theme:** drive BlueIT settings from active palette ([41e9a92](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/41e9a9256e83c5b62d99ce9079d09eecb7faedfa))
* **theme:** hook complete TUX color resolver path ([b8735bb](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b8735bbb69f82bb3e86dba75c5c054418e95fac3))
* **theme:** keep BlueIT theme across navigation ([1389e27](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/1389e27f97b54ca7711c83553e5d3771717ff190))
* **theme:** make preset selection single-source ([34a46f7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/34a46f7c564e2e1897f8fbd878ed9b2b641b1fdb))
* **theme:** persist runtime preset independently ([c7f3971](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c7f3971a2183f5846a2efbbcc130fe145338302d))
* **theme:** preserve patch seed until bootstrap ([a836209](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a8362094ba5cb03d4401bc89d9c256eb458dd535))
* **theme:** preserve TUX generic converter types ([2554ccb](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2554ccbc5f177ae7f91f24aa1706d7e3b886c6fa))
* **theme:** refresh BlueIT UI when preset changes ([9c9f68e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9c9f68e09608999b7c5fce976cfecc23d44150ff))
* **theme:** route generic TUX colors through converter ([d5d83c3](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/d5d83c32bbba97fb4eac15b869a94c7ece8c814e))
* **theme:** stop patch default from overriding runtime choice ([890378d](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/890378dc52747853d64df140d18dd3448d1ad022))
* **theme:** theme BlueIT menu cards and icons ([7db0927](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/7db09277a69fbcd5ac959955faf979c49ed511b6))
* **theme:** theme BlueIT settings header accent ([ec92338](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/ec923380ef5f81e6450fcfd397dadc33c1701313))





## 1.2.0-dev.8

# [1.2.0-dev.7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.6...v1.2.0-dev.7) (2026-09-02)


### Bug Fixes

* **clear-display:** remove verifier-risky automatic render fallback ([7b34ac0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/7b34ac08473504855f6339e96e224e0c7ee805f6))
* **dev:** publish TikTok TUX Theme Engine coverage ([09236d4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/09236d4b6a5f015b7dcf9da74cc845a3a9c90a08))
* **recovery:** make automatic clear display opt-in ([6384c7b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6384c7b4a62238519451432306af752769d6f48e))
* **recovery:** make Theme Engine opt-in temporarily ([f424f01](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/f424f01cd0a237b9164970816aaf4873130c526e))
* **settings:** restore proven app-private preference backend ([c45a7be](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c45a7be140066074c00128f9f1ae8f982341eaf9))
* **theme:** hook TikTok 46.7.3 TUX colors ([0a198ab](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0a198abb7a12c76908becc70fd05c05df1759bbc))
* **theme:** match TUX resolver class descriptor ([ecac8f2](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/ecac8f28b8ea809dc7d4efbda49f9026ba925b47))





## 1.2.0-dev.7

# [1.2.0-dev.6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.5...v1.2.0-dev.6) (2026-09-02)


### Bug Fixes

* **dev:** publish startup recovery defaults ([6a1b709](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6a1b7091d443ce63ddeb01310794edaad69e55c6))





## 1.2.0-dev.6

# [1.2.0-dev.5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.4...v1.2.0-dev.5) (2026-09-02)


### Bug Fixes

* **dev:** publish Theme Engine startup crash guard ([45a9693](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/45a96932dbaabfc1c1fc3ce9ad63589fa67d7f1d))
* **theme:** add fail-open runtime bootstrap ([bfec347](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/bfec347d8eb84bbd60ef4396b0d014757ec93ce8))
* **theme:** make bootstrap register-safe ([05f9d56](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/05f9d563a715dfa53b6b0893a40946509df7083f))
* **theme:** make surface styling bounded and fail-open ([c62a596](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c62a5961e176e5ffb17136deaec81b058016ce35))
* **theme:** remove startup layout feedback loop ([77b370a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/77b370af8bc0ad4e43b3054ea2ea9e30bb9bd20b))
* **theme:** route startup through fail-open bootstrap ([dc31b53](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/dc31b53df2c9ec1ea0ff8babc33a4aa270599c65))
* **theme:** use range-safe bootstrap calls ([927684c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/927684c5aa3429db66693e00c36c7c8c25d0180c))





## 1.2.0-dev.5

# [1.2.0-dev.4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.3...v1.2.0-dev.4) (2026-09-02)


### Bug Fixes

* **clear-display:** fall back safely on TikTok 46.7.3 ([f67a4d6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/f67a4d69ddd986c3457fbb0edfe44efc3fb5f0d7))
* **clear-display:** keep release commit semantic ([6bc69d9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6bc69d97dff7d23f65f2763817cb139735e18a23))
* **clear-display:** use pinch source for automatic fallback ([fb8e46b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/fb8e46b4a786575aca5e9e85c6980c7e9d6634b7))
* **theme:** confine surface colors to themed TikTok UI ([392a60a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/392a60aad78af1035b379d58871a039ffd057239))
* **theme:** preserve direct-message bubble layouts ([be5543c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/be5543c8340d1202166c87c9f1868049df775e55))


### Features

* **dev:** publish expanded Theme Engine and clear display fixes ([dc53ba4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/dc53ba4b78d770ebcc4f45f2bd80c05041ee015b))
* **theme:** expand BlueIT theming and local settings persistence ([7d4c484](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/7d4c484302547021d0052dd54438b4dce92f9f72))





## 1.2.0-dev.4

# [1.2.0-dev.3](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.2...v1.2.0-dev.3) (2026-09-01)


### Bug Fixes

* **dev:** publish Theme Engine runtime and Interface crash fixes ([a6e5aa7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a6e5aa7fc1c5b2297b9bbaf3083937eaf4f9514d))
* **theme:** compile runtime apply logging ([14509e0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/14509e0011bd54c06fb96c6964008c2209a80bb2))
* **theme:** keep runtime styling attached to TikTok surfaces ([2405ee0](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2405ee0bc9e2c0484938d556380841260c5d4783))
* **theme:** remove missing color-picker resource dependency ([f62822d](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/f62822d48c2b12e2b21fb6f5ace65d6c890948af))





## 1.2.0-dev.3

# [1.2.0-dev.2](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-09-01)


### Bug Fixes

* **dev:** publish Theme Engine and settings placement fixes ([9ec0fd7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9ec0fd7dc28816ced1bbcf85f65633a288a0444c))
* **settings:** keep Interface section visible for Theme Engine ([200f8e3](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/200f8e3950846bf72795907810b865b47b14f237))
* **settings:** resolve 46.7.3 compose settings rows semantically ([a9c5951](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a9c59514daa100f665f8854b173cb317e27aafeb))
* **theme:** expose Theme Engine status in BlueIT ([cac012c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/cac012c42aaba6698d5a21d160980f2163ee74f2))
* **theme:** initialize runtime after context hook ([61fc20a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/61fc20ad4b434f209d1e046bc851fca0d5598bdb))
* **theme:** recover dev1 preset initialization ([48f0e31](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/48f0e311b2137c60beb2e534e0b49ee61e3d4eaa))
* **theme:** show Theme Engine controls by patch status ([4089c69](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4089c69c7aec523dedd341b6f8becfefffc45975))





## 1.2.0-dev.2

# [1.2.0-dev.1](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.1...v1.2.0-dev.1) (2026-09-01)


### Bug Fixes

* scope feed filters and use TikTok native clear display ([a87eadc](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a87eadcce013498e73d46f3b493519119c3cfcf8))
* **theme:** compile runtime theme logging ([105ad95](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/105ad95ec79b3799a3a9cf46b95e3a0d7ff829e0))
* **tiktok:** correct 46.7.3 emoji experiment owner ([448a86d](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/448a86dad6ca5585fb267253360de6da16a2350b))
* **tiktok:** migrate 46.7.3 captcha callback ([3bb3757](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/3bb37575491fee8f5ae0c7bda90216ec012af777))
* **tiktok:** migrate 46.7.3 feed fingerprints ([1ce22d7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/1ce22d79bcdc8a7cf8c64dc3fd34d2275aad36cc))
* **tiktok:** migrate 46.7.3 offline option writes ([1851759](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/18517594099ba64b418bdf3deff31468486b3e54))
* **tiktok:** migrate 46.7.3 quick-action fingerprints ([4390bf9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4390bf93083b50d81e6d1a7ae7bbaec24da90199))
* **tiktok:** migrate clear display reset fingerprint ([185ae6c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/185ae6c9ed788c0636fc134f20b6a34431edaf9f))
* **tiktok:** migrate comment translation completion fingerprint ([e989b2e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e989b2ed689854dc2df9a0c2208782da52d3d7a1))
* **tiktok:** migrate offline option config fingerprint ([2d8c4a6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2d8c4a6cec2feeb36b58c921e165e9c3ca863b87))
* **tiktok:** patch 46.7.3 long-press quick-share provider ([6398d97](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6398d97510c407b108c0b345d1a134fb98c4edcb))
* **tiktok:** patch 46.7.3 quick-comment emoji gate ([0cc977f](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0cc977f061b9c434a044af9cec6e300451bfbd77))
* **tiktok:** publish accepted 46.4.3 feed fixes ([a8f7102](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a8f7102b1e2338ec1e43fb1a93362f96b1b5a684))
* **tiktok:** publish final 46.4.3 FYP UI handoff filter to dev ([3ea32d8](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/3ea32d87edbc1adad9cd61731e34495d17a30a28))
* **tiktok:** publish views-per-like ratio correction to dev ([c2bcd5b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c2bcd5bc1c9780d49ab99da5faaf5bf416088faf))
* update BlueIT settings placement and automatic clear display ([5cc12ee](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/5cc12eeb124ace2b88b89c4141ce7fe63961f438))


### Features

* **dev:** publish AI filter and ratio feed fix ([e946561](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e9465613fb632e72aff5db6967556ffbcec2d3c7))
* **dev:** publish TikTok 46.7.3 and BlueIT Theme Engine ([8654062](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/86540627a7b753a7cc039a19de7db9c1273ce2f7))
* **theme:** add BlueIT theme settings ([6a8413b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6a8413b820c5ea936f3f96b2b2a68aba5e626c05))
* **theme:** add custom theme color picker ([8e24f62](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/8e24f62547754297fbde70d7ae5afbd9b44744eb))
* **theme:** add theme preset selector ([fda1b24](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/fda1b24e77c089c0e5aaa0bac4e5bec44419ca07))
* **theme:** add TikTok runtime theme engine ([37901da](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/37901da18b4fcfee83540dfb8b6cebb6cd98b046))
* **theme:** expose BlueIT theme controls ([0027472](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/00274720c2a42341d20078d7900218096678708e))
* **theme:** hook BlueIT theme engine into TikTok ([2c55f5e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/2c55f5e79d5ed242823ef7495a52da3dd46ff2e5))
* **tiktok:** target exact 46.7.3 release ([06af705](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/06af705ae5f9078d3752c72c72d7b9bf199a9914))





## 1.2.0-dev.1

# [1.1.0-dev.12](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.11...v1.1.0-dev.12) (2026-08-22)


### Bug Fixes

* **tiktok:** define views-per-like feed threshold ([b03e08e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b03e08ebec77e8ca5dec07ef1914985629cb3e4c))
* **tiktok:** expose views-per-like ratio semantics ([3449c92](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/3449c92cbda1e1ded19c2445d36a439033d65236))
* **tiktok:** publish views-per-like ratio correction to dev ([c2bcd5b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c2bcd5bc1c9780d49ab99da5faaf5bf416088faf))
* **tiktok:** reset views-per-like profile setting ([1204435](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/1204435254fcfcef69a91d628785b7202d00ff83))
* **tiktok:** use views-per-like ratio semantics ([d5504d6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/d5504d63f5f97c7f681d0e708b8823707b89db12))





## 1.1.0-dev.12

# [1.1.0-dev.11](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.10...v1.1.0-dev.11) (2026-08-22)


### Bug Fixes

* **tiktok:** keep hard feed blocks ahead of quantitative fallback ([111f73a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/111f73a1125cbd342f6c3af93c29eb137d5abcfa))
* **tiktok:** prevent empty like-view-ratio feed pages ([c55919e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/c55919eadbe93b37c6045f6af0b8b8634a5869f7))


### Features

* **dev:** publish AI filter and ratio feed fix ([e946561](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/e9465613fb632e72aff5db6967556ffbcec2d3c7))
* **tiktok:** add AI-generated content filter setting ([aca486c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/aca486c5a578646671398740231ecddeca433e0d))
* **tiktok:** expose AI-generated content filter ([8227f9c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/8227f9c81a5644ce17142a1378859f3f7a186683))
* **tiktok:** filter TikTok-labeled AI content ([0ce4565](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0ce4565247803a54e4af6668c3a035ea78a78e1f))





## 1.1.0-dev.11

# [1.1.0-dev.10](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.9...v1.1.0-dev.10) (2026-08-22)


### Bug Fixes

* **diagnostics:** use BlueIT export branding ([d133240](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/d13324038feb94c747ea05f36c6e83aacbc15874))
* **tiktok:** avoid empty duration batches and use pilot duration ([4e25192](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4e2519289e9f23acbf9f1b4be37951e119136934))





## 1.1.0-dev.10

# [1.1.0-dev.9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.8...v1.1.0-dev.9) (2026-08-22)


### Bug Fixes

* **branding:** remove legacy Metra source icon ([8524195](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/85241957abb94493c727a5d66320baa223ba5985))
* **release:** guard dev metadata history ([406176e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/406176eaaa8dbeebccb93a81c2fd0563b5117ab6))
* **tiktok:** keep feed diagnostics observational ([8d3fc9e](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/8d3fc9ee4a27c65b257633eb2f46bb2aafc34d0e))
* **tiktok:** stop classifying normal videos as ads ([375d724](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/375d7249cdff206c35638da65e35dc2e5e198532))





## 1.1.0-dev.9

# [1.1.0-dev.8](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.7...v1.1.0-dev.8) (2026-08-22)

### Bug Fixes

* **tiktok:** anchor final 46.4.3 FYP commit ([6fe766a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6fe766ab0848c9361a2c1305c5e9d31c151f749d))
* **tiktok:** enforce filters in final 46.4.3 FYP commit ([3e7178c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/3e7178c43f7e4ff10b4355cc3dc73f0f64d6abcb))
* **tiktok:** guard final FYP UI handoff ([3e962b9](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/3e962b945e69f4f7b337f548d094f1bddcb06246))
* **tiktok:** re-filter final FYP before UI post ([8271719](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/82717193dc1a7278e94b9b5540348c3bc4cca941))

## 1.1.0-dev.8

# [1.1.0-dev.7](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.6...v1.1.0-dev.7) (2026-08-21)

### Bug Fixes

* **diagnostics:** classify all download logs correctly ([4201d1c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/4201d1c5c6f406acce6baaa112f6b7e0f9b9be6e))
* **tiktok:** bound download diagnostics ([b4ec80b](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/b4ec80b710d9291b62e5137a2266eb026d0fb7f9))
* **tiktok:** filter exact 46.4.3 cached For You feed ([1d1fc7d](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/1d1fc7d55336e5077f15c1c1774f9e94dfcc35a1))
* **tiktok:** stop quality selector log flooding ([a7bd597](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a7bd597c10b01b1113e15be9ff097e89078c91a2))

## 1.1.0-dev.7

# [1.1.0-dev.6](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.5...v1.1.0-dev.6) (2026-08-21)

### Bug Fixes

* **tiktok:** add targeted 46.4.3 feed runtime diagnostics ([0175dad](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0175dad094049aefae333bbc06bd7fb7e3ad694e))
* **tiktok:** trace 46.4.3 ad filter decisions ([7b9ba20](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/7b9ba2010af29c1aab0c7acc67a5fd5bb2fd683a))
* **tiktok:** trace marked and bypassed FYP list reads ([ddec85a](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/ddec85a2db757be9d6ba45a62fa5932541df7c84))

## 1.1.0-dev.6

# [1.1.0-dev.5](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.4...v1.1.0-dev.5) (2026-08-21)

### Bug Fixes

* **tiktok:** detect paid and late 46.4.3 ads ([6980708](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6980708b9a20f157cd3740b3f1e786681e23f1e0))
* **tiktok:** keep filtering late For You mutations ([0503c3c](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/0503c3c3b4bf27cd16b92d88d33efadd646e5011))
* **tiktok:** re-filter marked For You lists after late inserts ([5f600dc](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/5f600dc6e905f84bfc87ecf4da1649e8a529df32))

## 1.1.0-dev.5

# [1.1.0-dev.4](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.3...v1.1.0-dev.4) (2026-08-21)

### Bug Fixes

* keep feed filters out of profile/detail lists
* bind Automatic Clear Display to TikTok's native panel
* **settings:** place BlueIT before TikTok activity group
* **tiktok:** detect raw 46.4.3 feed ads ([56e3cb8](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/56e3cb865c31a0d806576040808630d55b0854e5))
* use exact 46.4.3 duration metadata ([9e401cf](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/9e401cfaf913664651aaef03805534ffab81f0b5))

## 1.1.0-dev.4

# [1.1.0-dev.3](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.2...v1.1.0-dev.3) (2026-08-21)

### Bug Fixes

* scope feed filters and use TikTok native clear display ([a87eadc](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a87eadcce013498e73d46f3b493519119c3cfcf8))

## 1.1.0-dev.3

# [1.1.0-dev.2](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.1.0-dev.1...v1.1.0-dev.2) (2026-08-21)

### Bug Fixes

* update BlueIT settings placement and automatic clear display ([5cc12ee](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/5cc12eeb124ace2b88b89c4141ce7fe63961f438))

## 1.1.0-dev.2

# [1.1.0-dev.1](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.0.1...v1.1.0-dev.1) (2026-08-21)

### Bug Fixes

* **build:** preserve patch build config with BlueIT metadata ([a334977](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/a3349775386aa8fd6803c1db74a7317451ca6534))
* enable full 46.4.3 catalog with Morphe CLI ([5105fbe](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/5105fbe77bb1b6cb7d52c7e9f804f00be2ae4571))

### Features

* add BlueIT advanced feed rules and settings
* add Hide already seen videos with local history
* add startup feed selector
* add gesture remapper
* add Automatic Clear Display
* add original Photo Mode downloader
* add download quality/source controls
* add Feature Gate Recorder / Learn Mode
* add BlueIT profiles UI

## 1.1.0-dev.1

## [1.0.1](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/compare/v1.0.0...v1.0.1) (2026-08-18)

### Bug Fixes

* **tiktok:** remove stale 46.4.3 runtime references ([6584bd1](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/commit/6584bd1f3928f68a41bedfa93703843019616a84))

## 1.0.1
