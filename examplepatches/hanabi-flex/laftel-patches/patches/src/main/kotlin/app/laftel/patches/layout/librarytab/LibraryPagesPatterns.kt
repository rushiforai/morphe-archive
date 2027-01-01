package app.laftel.patches.layout.librarytab

/**
 * versionName -> (pattern hex -> same-length replacement hex) that turn the Loop tab slot into a
 * library screen with the tabs 시청 기록, 보고싶다 and 다운로드 directly below the title bar.
 *
 * Nothing in the bundle may grow, so the two new function bodies overwrite MyShortsContent (the
 * Loop list of 나의 보관함) and the large function headers of the functions they replace point at
 * them. MyShortsContent only renders while `useShortsAccess().isAllowed` is true, and Hide Loop
 * makes that always false. **These edits must therefore never be applied without Hide Loop**
 * (`dependsOn(hideLoopPatch)` here, `requires = HIDE_LOOP` in PatchSettings).
 *
 * [W] ShortsStackNavigator, the component of the Loop tab. TabView is the app's own tab kit:
 * ```
 * const T = require(TabView).TabView, loggedIn = useIsLoggedIn()
 * return <T key={loggedIn} routes={[{key, title}, ...]} defaultValue={null} onValueChange={null} lazy>
 *   <T.Content value="시청 기록"><MyHistoryScreen/></T.Content>
 *   {loggedIn && <T.Content value="보고싶다"><MyWishScreen/></T.Content>}
 *   {loggedIn && <T.Content value="다운로드"><DownloadedVideoStackNavigator/></T.Content>}
 * </T>
 * ```
 * The app itself offers 보고싶다 and 다운로드 only to signed-in users (MY and its links require a
 * login). **Keep the `loggedIn` condition**: without it the tab would skip that step. Signed out,
 * the tab has only 시청 기록, which is what it showed before.
 *
 * [H] DeleteModeListHeader, the title bar that the three screens share. Outside a bottom tab
 * (the same screens opened from MY) it does what it did before:
 * ```
 * const deleting = useIsDeleteMode(), inTab = useContext(BottomTabBarHeightContext) !== undefined
 * const bar = <MyListHeader title={inTab ? "보관함" : title} hideBack={inTab || hideBack || deleting}
 *                           right={<DeleteModeHeaderButton/>}/>
 * return inTab ? <>{bar}<LaftelTabBar tabsDisabled={deleting} bordered
 *                                    scrollContentStyle={{paddingHorizontal: 16}}/></> : bar
 * ```
 * `useHasBottomTabBar()` is not used because it is also false while the keyboard is open. 16 is the
 * margin of the lists below (LaftelTabBar's own padding is 18, and 54 on tablets).
 *
 * [C] useSelectedChip keeps the chosen filter chip in component state instead of
 * `route.params.filter`: the three pages share one route here, so they would reset each other.
 * ```
 * const [picked, setChip] = useState(null)
 * return {chip: picked ?? chips.find(c => c.key === deepLinkFilter)?.key ?? fallback, setChip}
 * ```
 *
 * Evidence, disassembly and the list to re-derive for a new release:
 * docs/analysis/findings/2026-12-30-library-tab-switch.md.
 */
internal val LIBRARY_PAGES_PATTERNS: Map<String, Set<Pair<String, String>>> = mapOf(
    "3.126.0" to setOf(
        // MyShortsContent @0x783d63, 641 of 801 bytes: [W] at 0x783d63 (354 bytes), [H] at 0x783ec5 (284 bytes), then padding.
        "34 15 00 41 03 01 00 00 00 3B 05 15 08 3B 08 15 00 3B 07 15 01 5E 04 07 09 93 01 6E 04 08 " +
            "01 04 45 04 04 00 AA BB 6C 04 04 01 5D 04 05 04 45 0B 04 01 A9 80 44 0A 04 02 62 5E 04 07 " +
            "0A 6E 04 08 01 04 45 04 04 03 57 8B 6C 04 04 01 44 12 04 04 72 45 10 04 05 E9 C9 44 06 04 " +
            "06 B1 45 16 04 07 AF 9D 45 11 04 08 C0 9B 5E 04 07 0B 6E 04 08 01 04 45 04 04 09 D7 AD 6C " +
            "14 04 01 5E 04 07 0C 6E 04 08 01 04 45 04 04 0A 92 7E 6C 09 04 01 37 03 00 09 3B 0E 15 02 " +
            "44 05 0E 0B F4 09 04 01 00 5A 04 09 00 84 03 03 A1 93 6F 05 05 01 03 04 5E 03 07 0D 6E 03 " +
            "08 01 03 45 04 03 0C D2 D0 02 03 E1 15 00 00 8B AD 01 00 52 03 0B 00 52 03 0A 01 44 09 12 " +
            "0D 2E 52 03 09 02 52 03 05 03 6E 17 04 01 03 3B 09 15 06 44 05 09 0E AA 5E 03 07 0E 6E 03 " +
            "08 01 03 44 04 03 0F 35 02 03 A7 04 00 00 EA AD 01 00 3B 13 15 0A 45 0C 13 10 52 6C 52 03 " +
            "0C 00 44 0F 09 0E AA 5E 0C 07 0F 6E 0C 08 01 0C 45 0D 0C 11 CC A3 02 0C E2 15 00 00 44 26 " +
            "03 00 52 0C 10 01 6F 0C 0F 01 0D 0C 52 03 0C 01 6F 0C 05 01 04 03 44 05 09 12 AB 3B 03 15 " +
            "04 44 04 03 13 6A 02 03 E3 15 00 00 E4 AF 01 00 09 0D 00 00 52 03 0D 00 44 10 09 0E AA 3B " +
            "0D 15 03 44 0F 0D 13 6A 02 0D 98 09 00 00 9C AC 01 00 6F 0D 10 01 0F 0D B2 31 01 00 00 06 " +
            "09 06 03 00 5A 06 0D 00 44 18 09 0E AA 5E 0F 07 10 6E 0F 08 01 0F 45 10 0F 14 33 82 02 0F " +
            "6F 03 00 00 4B B0 01 00 6F 0F 18 01 10 0F 5A 06 0F 01 45 10 0E 15 97 91 5E 0E 07 12 6E 0E " +
            "08 01 0E 45 0F 0E 16 25 68 05 0E 10 1C 0E 10 1B 17 73 18 2E 03 45 17 17 17 A8 80 56 0E 17 " +
            "00 26 00 56 0E 12 01 25 00 44 18 12 0D 2E 97 00 94 17 D4 07 18 00 10 17 0C 56 0E 17 02 29 " +
            "81 44 19 09 0E AA 5E 17 07 13 6E 17 08 01 17 45 18 17 18 12 B2 01 17 E4 15 2A A1 3B 1A 15 " +
            "07 52 17 1A 00 6F 17 19 01 18 17 56 0E 17 03 23 7E 94 12 B3 19 16 44 17 09 0E AA 3B 15 15 " +
            "05 44 16 15 13 6A 05 15 6F 12 17 01 16 15 56 0E 12 04 F6 83 45 12 13 19 C1 6A 56 0E 12 05 " +
            "F7 83 56 0E 11 06 B2 75 8D 00 00 00 00 00 00 00 E0 3F 56 0E 00 07 B3 75 96 02 56 0E 02 08 " +
            "46 6F 44 12 13 1A 73 09 11 02 00" to
            "34 01 00 93 00 3B 02 01 00 3B 03 01 05 44 05 03 00 AA 8C 04 CC 0E 00 00 6E 04 02 00 04 45 " +
                "04 04 01 0C 70 45 0C 04 02 7B 64 8C 0D 33 09 00 00 6E 0D 02 00 0D 45 0D 0D 03 4D 88 6C 0D " +
                "0D 00 09 06 01 00 09 07 01 00 B3 0B 0D 09 06 03 00 09 07 03 00 02 08 51 25 00 00 EA AD 01 " +
                "00 90 09 BC 5D 52 08 09 00 52 08 09 01 5A 06 08 00 02 08 E4 08 00 00 EA AD 01 00 52 08 09 " +
                "00 8C 0A 75 11 00 00 6E 0A 02 00 0A 44 0A 0A 04 6A 05 0B 6F 0A 05 00 0A 0B 52 08 0A 01 6F " +
                "08 05 00 0C 08 5A 07 08 00 B4 A2 00 00 00 0D 02 08 51 25 00 00 EA AD 01 00 90 09 55 59 52 " +
                "08 09 00 52 08 09 01 5A 06 08 01 02 08 E4 08 00 00 EA AD 01 00 52 08 09 00 8C 0A 83 11 00 " +
                "00 6E 0A 02 00 0A 44 0A 0A 04 6A 05 0B 6F 0A 05 00 0A 0B 52 08 0A 01 6F 08 05 00 0C 08 5A " +
                "07 08 01 02 08 51 25 00 00 EA AD 01 00 90 09 40 58 52 08 09 00 52 08 09 01 5A 06 08 02 02 " +
                "08 E4 08 00 00 EA AD 01 00 52 08 09 00 8C 0A C6 17 00 00 6E 0A 02 00 0A 44 0A 0A 04 6A 05 " +
                "0B 6F 0A 05 00 0A 0B 52 08 0A 01 6F 08 05 00 0C 08 5A 07 08 02 02 08 14 13 00 00 04 AF 01 " +
                "00 52 08 06 00 95 09 52 08 09 03 52 08 07 04 70 00 05 00 04 08 0D 76 00 89 01 01 93 00 34 " +
                "02 00 3B 03 02 00 3B 04 02 02 44 05 04 00 AA 8C 06 20 11 00 00 6E 06 03 00 06 45 06 06 01 " +
                "F2 AE 6C 06 06 00 8C 07 06 00 00 00 6E 07 03 00 07 45 07 07 02 C1 81 8C 09 2C 11 00 00 6E " +
                "09 03 00 09 45 09 09 03 D8 AD 6E 07 07 00 09 19 07 07 00 02 08 6A 15 00 00 8B AD 01 00 44 " +
                "09 01 04 EE B3 07 07 90 09 2E 5B 52 08 09 00 10 09 07 B1 0F 09 45 09 01 05 70 C6 B1 06 09 " +
                "10 09 06 52 08 09 01 8C 09 24 11 00 00 6E 09 03 00 09 45 09 09 06 36 89 05 0A 6F 09 05 00 " +
                "09 0A 52 08 09 02 8C 09 27 11 00 00 6E 09 03 00 09 45 09 09 07 33 82 6F 08 05 00 09 08 B1 " +
                "05 07 76 08 09 09 02 00 5A 09 08 00 05 08 56 08 06 00 2C A5 95 0A 56 08 0A 01 D9 BC 02 0A " +
                "7E 05 00 00 A9 76 02 00 56 08 0A 02 A9 98 8C 0A 50 0F 00 00 6E 0A 03 00 0A 45 0A 0A 08 14 " +
                "74 6F 08 05 00 0A 08 5A 09 08 01 02 08 A6 04 00 00 2A A1 00 00 52 08 09 00 44 0A 04 09 16 " +
                "6F 00 05 00 0A 08 76 00 00 00 00",
        // Large header of ShortsStackNavigator (#28626) @0xb96260: body [W], 25 registers, 5 read caches.
        "49 99 81 00 01 00 00 00 00 00 00 00 8D 00 00 00 80 24 00 00 00 00 00 00 01 00 00 00 13 00 " +
            "00 00 05 00 00 01" to
            "63 3D 78 00 01 00 00 00 00 00 00 00 62 01 00 00 80 24 00 00 00 00 00 00 00 00 00 00 19 00 " +
                "00 00 05 00 00 01",
        // Large header of DeleteModeListHeader (#25709) @0xb7ea1c: body [H], 21 registers, 10 read and 3 write caches.
        "2A BB 77 00 02 00 00 00 00 00 00 00 98 00 00 00 F3 AE 00 00 00 00 00 00 02 00 00 00 16 00 " +
            "00 00 06 00 00 01" to
            "C5 3E 78 00 02 00 00 00 00 00 00 00 1C 01 00 00 F3 AE 00 00 00 00 00 00 00 00 00 00 15 00 " +
                "00 00 0A 03 00 01",
        // useSelectedChip (#25681) @0x77a6ac: [C], 120 of 157 bytes, the rest is unreachable.
        "34 04 00 41 03 02 00 00 00 89 05 01 45 09 05 00 2B 7D 45 06 05 01 A7 61 45 05 05 02 C0 77 " +
            "37 03 00 05 93 00 39 03 01 00 3B 07 04 00 3B 05 04 01 5E 05 05 01 6E 05 07 00 05 45 05 05 " +
            "03 B2 66 6C 07 05 00 37 03 01 07 44 08 09 04 88 84 05 03 38 93 6E 08 08 09 05 94 01 16 02 " +
            "08 01 93 05 B1 08 02 44 05 08 05 26 D2 07 05 01 10 05 06 3B 04 04 02 44 06 04 06 F4 09 04 " +
            "01 00 5A 04 07 00 84 03 03 39 93 6F 04 06 00 03 04 02 03 56 15 00 00 EA AD 01 00 52 03 05 " +
            "00 52 03 04 01 76 03" to
            "34 04 00 41 03 02 00 00 00 89 05 01 45 09 05 00 2B 7D 45 06 05 01 A7 61 45 05 05 02 C0 77 " +
                "37 03 00 05 93 00 3B 04 04 02 44 05 04 03 F9 94 01 6E 04 05 00 01 5E 05 04 00 5E 07 04 01 " +
                "D2 28 05 01 44 08 09 04 88 84 05 03 38 93 6E 08 08 09 05 16 02 08 01 93 05 B1 08 02 44 05 " +
                "08 05 26 D2 07 05 01 10 05 06 02 03 56 15 00 00 EA AD 01 00 52 03 05 00 52 03 07 01 76 03 " +
                "00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 " +
                "00 00 00 00 00 00 00",
    ),
    "3.124.0" to setOf(
        // MyShortsContent @0x77aef3, 642 of 802 bytes: [W] at 0x77aef3 (354 bytes), [H] at 0x77b055 (285 bytes), then padding.
        "34 15 00 41 03 01 00 00 00 3B 05 15 08 3B 08 15 00 3B 07 15 01 5E 04 07 09 93 01 6E 04 08 " +
            "01 04 45 04 04 00 1F A8 6C 04 04 01 5D 04 05 04 45 0B 04 01 9A 7C 44 0A 04 02 5C 5E 04 07 " +
            "0A 6E 04 08 01 04 45 04 04 03 E7 9B 6C 04 04 01 44 12 04 04 6A 45 10 04 05 23 CF 45 06 04 " +
            "06 77 65 45 16 04 07 DD 89 45 11 04 08 B2 AD 5E 04 07 0B 6E 04 08 01 04 45 04 04 09 D7 B1 " +
            "6C 14 04 01 5E 04 07 0C 6E 04 08 01 04 45 04 04 0A 84 7A 6C 09 04 01 37 03 00 09 3B 0E 15 " +
            "02 44 05 0E 0B F4 08 04 01 00 5A 04 09 00 84 03 03 76 94 6F 05 05 01 03 04 5E 03 07 0D 6E " +
            "03 08 01 03 45 04 03 0C 3E D6 02 03 E5 17 00 00 62 BC 01 00 52 03 0B 00 52 03 0A 01 44 09 " +
            "12 0D B7 52 03 09 02 52 03 05 03 6E 17 04 01 03 3B 09 15 06 44 05 09 0E AA 5E 03 07 0E 6E " +
            "03 08 01 03 44 04 03 0F 2C 02 03 65 05 00 00 B1 BC 01 00 3B 13 15 0A 45 0C 13 10 E1 6C 52 " +
            "03 0C 00 44 0F 09 0E AA 5E 0C 07 0F 6E 0C 08 01 0C 45 0D 0C 11 0F 92 02 0C E6 17 00 00 09 " +
            "33 03 00 52 0C 10 01 6F 0C 0F 01 0D 0C 52 03 0C 01 6F 0C 05 01 04 03 44 05 09 12 AB 3B 03 " +
            "15 04 44 04 03 13 64 02 03 C3 13 00 00 B1 BC 01 00 08 0D 00 00 52 03 0D 00 44 10 09 0E AA " +
            "3B 0D 15 03 44 0F 0D 13 64 02 0D DD 0A 00 00 9E BB 01 00 6F 0D 10 01 0F 0D B1 31 01 00 00 " +
            "06 08 06 03 00 5A 06 0D 00 44 18 09 0E AA 5E 0F 07 10 6E 0F 08 01 0F 45 10 0F 14 18 8E 02 " +
            "0F 26 04 00 00 D4 BE 01 00 6F 0F 18 01 10 0F 5A 06 0F 01 45 10 0E 15 0E B9 5E 0E 07 12 6E " +
            "0E 08 01 0E 45 0F 0E 16 39 68 04 0E 10 1C 0E 10 1B 17 73 18 2E 03 45 17 17 17 99 7C 56 0E " +
            "17 00 B0 00 56 0E 12 01 76 00 44 18 12 0D B7 97 00 94 17 D3 07 18 00 10 17 0C 56 0E 17 02 " +
            "2A 7D 44 19 09 0E AA 5E 17 07 13 6E 17 08 01 17 45 18 17 18 E0 B3 01 17 E7 17 BA 9D 3B 1A " +
            "15 07 52 17 1A 00 6F 17 19 01 18 17 56 0E 17 03 1C 76 94 12 B2 19 16 44 17 09 0E AA 3B 15 " +
            "15 05 44 16 15 13 64 04 15 6F 12 17 01 16 15 56 0E 12 04 2A 80 45 12 13 19 EF 67 56 0E 12 " +
            "05 2B 80 56 0E 11 06 04 BB 8D 00 00 00 00 00 00 00 E0 3F 56 0E 00 07 05 BB 96 02 56 0E 02 " +
            "08 AF 9F 44 12 13 1A 6B 08 11 02 00" to
            "34 01 00 93 00 3B 02 01 00 3B 03 01 05 44 05 03 00 AA 8C 04 6B 0E 00 00 6E 04 02 00 04 45 " +
                "04 04 01 07 85 45 0C 04 02 73 64 8C 0D 19 09 00 00 6E 0D 02 00 0D 45 0D 0D 03 95 84 6C 0D " +
                "0D 00 08 06 01 00 08 07 01 00 B2 0B 0D 08 06 03 00 08 07 03 00 02 08 89 29 00 00 B1 BC 01 " +
                "00 90 09 94 5D 52 08 09 00 52 08 09 01 5A 06 08 00 02 08 2C 0A 00 00 B1 BC 01 00 52 08 09 " +
                "00 8C 0A 0C 11 00 00 6E 0A 02 00 0A 44 0A 0A 04 64 04 0B 6F 0A 05 00 0A 0B 52 08 0A 01 6F " +
                "08 05 00 0C 08 5A 07 08 00 B3 A2 00 00 00 0D 02 08 89 29 00 00 B1 BC 01 00 90 09 3B 59 52 " +
                "08 09 00 52 08 09 01 5A 06 08 01 02 08 2C 0A 00 00 B1 BC 01 00 52 08 09 00 8C 0A 1A 11 00 " +
                "00 6E 0A 02 00 0A 44 0A 0A 04 64 04 0B 6F 0A 05 00 0A 0B 52 08 0A 01 6F 08 05 00 0C 08 5A " +
                "07 08 01 02 08 89 29 00 00 B1 BC 01 00 90 09 12 58 52 08 09 00 52 08 09 01 5A 06 08 02 02 " +
                "08 2C 0A 00 00 B1 BC 01 00 52 08 09 00 8C 0A 9E 18 00 00 6E 0A 02 00 0A 44 0A 0A 04 64 04 " +
                "0B 6F 0A 05 00 0A 0B 52 08 0A 01 6F 08 05 00 0C 08 5A 07 08 02 02 08 EF 14 00 00 53 BD 01 " +
                "00 52 08 06 00 95 09 52 08 09 03 52 08 07 04 70 00 05 00 04 08 0D 76 00 89 01 01 93 00 34 " +
                "02 00 3B 03 02 00 3B 04 02 02 44 05 04 00 AA 8C 06 B9 10 00 00 6E 06 03 00 06 45 06 06 01 " +
                "49 B3 6C 06 06 00 8C 07 06 00 00 00 6E 07 03 00 07 45 07 07 02 DE 7D 8C 09 C4 10 00 00 6E " +
                "09 03 00 09 45 09 09 03 D8 B1 6E 07 07 00 09 19 07 07 00 02 08 77 17 00 00 FB BC 01 00 44 " +
                "09 01 04 8F B2 07 07 90 09 07 5B 52 08 09 00 10 09 07 B0 0F 09 45 09 01 05 5A CB B0 06 09 " +
                "10 09 06 52 08 09 01 8C 09 BE 10 00 00 6E 09 03 00 09 45 09 09 06 E0 90 04 0A 6F 09 05 00 " +
                "09 0A 52 08 09 02 8C 09 BD 10 00 00 6E 09 03 00 09 45 09 09 07 18 8E 6F 08 05 00 09 08 B0 " +
                "05 07 76 08 08 09 02 00 5A 09 08 00 04 08 56 08 06 00 6C B9 95 0A 56 08 0A 01 F8 C1 02 0A " +
                "4A 06 00 00 67 80 02 00 56 08 0A 02 36 77 8C 0A EA 0E 00 00 6E 0A 03 00 0A 45 0A 0A 08 E2 " +
                "7D 6F 08 05 00 0A 08 5A 09 08 01 02 08 64 05 00 00 BA 9D 00 00 52 08 09 00 45 0A 04 09 61 " +
                "63 6F 00 05 00 0A 08 76 00 00 00 00",
        // Large header of ShortsStackNavigator (#28312) @0xbc9888: body [W], 25 registers, 5 read caches.
        "31 79 80 00 01 00 00 00 00 00 00 00 8D 00 00 00 C1 1B 00 00 00 00 00 00 01 00 00 00 13 00 " +
            "00 00 05 00 00 00 01 00 00 00" to
            "F3 AE 77 00 01 00 00 00 00 00 00 00 62 01 00 00 C1 1B 00 00 00 00 00 00 00 00 00 00 19 00 " +
                "00 00 05 00 00 00 01 00 00 00",
        // Large header of DeleteModeListHeader (#25457) @0xbafed8: body [H], 21 registers, 10 read and 3 write caches.
        "21 32 77 00 02 00 00 00 00 00 00 00 8C 00 00 00 4A B3 00 00 00 00 00 00 02 00 00 00 15 00 " +
            "00 00 06 00 00 00 01 00 00 00" to
            "55 B0 77 00 02 00 00 00 00 00 00 00 1D 01 00 00 4A B3 00 00 00 00 00 00 00 00 00 00 15 00 " +
                "00 00 0A 03 00 00 01 00 00 00",
        // useSelectedChip (#25430) @0x771da1: [C], 120 of 157 bytes, the rest is unreachable.
        "34 04 00 41 03 02 00 00 00 89 05 01 45 09 05 00 F3 78 45 06 05 01 73 61 45 05 05 02 06 73 " +
            "37 03 00 05 93 00 39 03 01 00 3B 07 04 00 3B 05 04 01 5E 05 05 01 6E 05 07 00 05 45 05 05 " +
            "03 CD 66 6C 07 05 00 37 03 01 07 44 08 09 04 86 84 05 03 0F 94 6E 08 08 09 05 94 01 16 02 " +
            "08 01 93 05 B0 08 02 44 05 08 05 B0 D1 07 05 01 10 05 06 3B 04 04 02 44 06 04 06 F4 08 04 " +
            "01 00 5A 04 07 00 84 03 03 10 94 6F 04 06 00 03 04 02 03 63 17 00 00 B1 BC 01 00 52 03 05 " +
            "00 52 03 04 01 76 03" to
            "34 04 00 41 03 02 00 00 00 89 05 01 45 09 05 00 F3 78 45 06 05 01 73 61 45 05 05 02 06 73 " +
                "37 03 00 05 93 00 3B 04 04 02 44 05 04 03 F9 94 01 6E 04 05 00 01 5E 05 04 00 5E 07 04 01 " +
                "D1 28 05 01 44 08 09 04 86 84 05 03 0F 94 6E 08 08 09 05 16 02 08 01 93 05 B0 08 02 44 05 " +
                "08 05 B0 D1 07 05 01 10 05 06 02 03 63 17 00 00 B1 BC 01 00 52 03 05 00 52 03 07 01 76 03 " +
                "00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 " +
                "00 00 00 00 00 00 00",
    ),
)
