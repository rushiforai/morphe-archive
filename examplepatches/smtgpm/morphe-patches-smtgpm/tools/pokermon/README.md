# Pokermon for Balatro 1.9

1. In Morphe Manager, select a [supported Balatro APK](../../docs/balatro.md) and enable **Pokermon**. If the patch is hidden, check **Settings → Expert mode**.
2. Patch and install. Morphe applies cleanup, **Offline sandbox** and **In-game mods** automatically. **Skip intro animation** is optional.
3. On the title screen, open **Mods → Cards & packs → Pokermon**. Turn on **Enable**, then close the menu to reload.
4. Reopen Pokermon for [all six settings groups and screenshots](../../docs/balatro-mods.md#pokermon).

The first patch downloads about 55 MB from GitHub. Morphe verifies and caches Pokermon and Steamodded. No ZIP selection or Python setup is needed. The game stays offline.

## Settings

Each mode has three profiles with separate collections and checkpoints. Switch back to resume your previous run. Changes made during a run that require a reload wait until the next launch.

## Troubleshooting

- **Downloads again** — Clearing Manager’s cache or updating a mod version can trigger another download.
- **Download failed** — Check your connection and free storage. If verification keeps failing, check for a newer patch bundle.
- **Normal menu after a failed launch** — The game returns to normal mode to avoid a restart loop.
- **No title screen on first launch** — Finish the tutorial first.

## Compatibility

Pokermon is experimental. Some card effects and shaders may behave differently on Android.

<details>
<summary>Maintainers · Compatibility and build instructions</summary>

The adapter supports a subset of Lovely 0.9. In the combined test build, some desktop rules had no matches. One shiny shader used a fallback on the emulator.

Maintainers need Python 3.11 or newer. Put Pokermon 3.9.2-1221a and Steamodded 26.1223.0
in one directory as `Pokermon-main.zip` and `smods-26.1223.0.zip`. Match the revisions in
`PokermonSources.kt`. Build two APKs with cleanup, Offline sandbox and In-game mods.
Leave Pokermon off and enable Skip intro animation only for the second build.

```sh
python3 tools/pokermon/plan.py /path/to/balatroMods patches/src/main/resources/balatro/pokermon.plan.gz catalog.apk skip-intro.apk
python3 -m unittest discover -s tools/pokermon
(cd tools/pokermon && texlua tests.lua)
```

For the [Play Store experiment](../../docs/balatro.md#play-store-experiment), build the same
two variants using only the Play Store catalog and optional intro patch. Generate
`patches/src/main/resources/balatro/pokermon-play.plan.gz` separately from those two APKs.
The Play Store plan retains the offline warning and omits the native reload command.
For fixture checks, put the original base APK in the fixture directory as `playstore.apk`
and use `-Ppatch=playstore`.

After rebuilding, apply Pokermon to both variants and run
`texlua tools/pokermon/test_progress.lua /path/to/patched.apk` on each trusted local build.
This executes Lua from the APK. It exercises collection restoration and the save and load workers
with in-memory storage and compression disabled. It checks all three slots across two reloads.

Run `texlua tools/pokermon/test_mult.lua /path/to/patched.apk` on both trusted builds too.
It checks Houndoom’s permanent Mult through the card evaluator and scoring parameter,
including repeated discards, Lucky Cards, the scoring popup and the English tooltip.

Regenerate the plan whenever the affected Lua files, adapter or mod versions change.
The plan stores copy instructions, inserted text and hashes for both input and output.
Keep the APKs private and preserve upstream licenses.

</details>

## Credits

[Pokermon](https://github.com/InertSteak/Pokermon) and [Steamodded](https://github.com/Steamodded/smods) include GPLv3 license files.
The build tool reads manifests in the format defined by [Lovely](https://github.com/ethangreen-dev/lovely-injector) by Ethan Green and contributors (MIT).
Pokermon also acknowledges [Cryptid](https://github.com/SpectralPack/Cryptid) and [Betmma’s mods](https://github.com/betmma/my_balatro_mods).

The following credits come from Pokermon 3.9.2-1221a. See the in-game Credits tab for guest artists and the [upstream credits](https://github.com/InertSteak/Pokermon#credits) for updates.

| Role | Contributors |
|---|---|
| Lead developer | InertSteak |
| Developers | SDM0, Jevonnissocoolman, Ishtech, Fem, MathIsFun_, Kek, Eternalnacho, Emma |
| Graphic design | GayCoonie, Joey J. Jester, Larantula, The Kuro, Lemmanade, Yamper, MyDude, Numbuh 214, SMG9000, Sonfive, PrincessRoxie, Catzzadilla, bt, KatRoman |
| Game design | Xilande, Lemmanade, PrincessRoxie, Catzzadilla, bt, Emma |
| Sound | Dread |
| QA | Lemmanade, drspectred |
| Localization | Rafael, PainKiller, FlamingRok, Mr. Onyx, PIPIKAI, PanbimboGD, HuyCorn, IlPastaio, heyctf |
| Community management | Astra, Kaethela |
| Special thanks | Marie\|Tsunami, CBMX, 64x64 Pokémon Sprite Resource and the community |
