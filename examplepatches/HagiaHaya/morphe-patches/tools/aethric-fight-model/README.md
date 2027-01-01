# Aethric fight model

`train.py` trains the **Win Chance** model shown on the battle screen by Quick Hacks
(Filters > Show Win Chance) from Battle Log exports.

```bash
uv run --with numpy --with scikit-learn python tools/aethric-fight-model/train.py \
    my-hero.json other-hero.csv            # report only
uv run --with numpy --with scikit-learn python tools/aethric-fight-model/train.py \
    my-hero.json other-hero.csv --write    # also write the model into giga-quickhacks.js
```

- **Inputs:** the receiver's `rows.jsonl` per hero (Send To Server, `tools/aethric-log-server`), or Battle Log exports from Filters > Battle Log: Download JSON / CSV, or the parts from **Prepare Copy** pasted into one text file (Compressed `GIGALOG1` lines, CSV parts with repeated headers, or JSON arrays one after another; parts may be in any order). Use one file per hero, because monster-kind history is kept per file.
- **Training data:** single-foe world, boss and dungeon fights. Raids, arena fights and fights with several foes are not used.
- **Label cleanup:** fights logged as `fled` with a dead foe were 1-turn wins dropped by the old tracker, so they count as wins. Rows whose "hero" stats equal the monster's were logged from the foe's turn before the hero-snapshot fix, and are skipped. `fled` rows where nothing happened (no hero turn, no hit, no HP lost, under 1.5 s; a battle that closed as the next one opened) are not fights and are skipped: 9 in the test hero's first 4,590 fights, 4 in its first 160 Edge Fights.
- **Model:** logistic regression over 14 features (the 14th, `kind_hit_frac`, is the hardest hit this monster kind dealt before, from `gigaFoeHits`). Each feature must also be computable from the live battle screen, so the chance can update every turn. The live code is `fightFeatures()` in `giga-quickhacks.js`, and its feature list must stay in the same order as `FEATURES`.
- **Features left out of the fit (`UNFIT`, weight 0):** `hero_ward_frac` (full at the start of almost every fight, so its weight only traded off against the intercept; it came out at -1.01, which would make the live chance rise as the ward is lost) and `foe_vs_hero_hp` (at the start it measures the foe's size, as `hits_to_kill` does; fitted together `hits_to_kill` came out positive, so the live chance would fall as the foe loses HP).
- **Sign limits (`SIGNS`):** level gap, `hits_to_kill`, `foe_vs_hero_hp` and `kind_hit_frac` can only lower the chance; hero HP, mana and the kind's win rate can only raise it. `fit()` is scikit-learn's L2 logistic objective solved with SciPy's L-BFGS-B under those bounds.
- A test (`aethric-winchance.test.cjs`) fails the shipped model if losing HP, ward or mana could raise the chance, or hurting the foe lower it.
- **Report:** a time split (last 25% held out), with AUC, Brier score and accuracy. It compares the model against the base win rate and against a "this monster's win rate only" baseline, and shows calibration bins.
- **Output:** `--write` replaces the JSON between `// FIGHT_MODEL:BEGIN` and `// FIGHT_MODEL:END` in the script. Each Battle Log row also stores `win_chance` (the prediction at the fight's start), so a later export can check the shipped model against real outcomes.

## Gear and hits (for gear and damage models)

Newer rows also carry what the win-chance model does not use yet (older rows have no `gear` / `hits`):

- **`gear`**: the loadout as the fight opened, per slot (`weapon`, `ward`, `head`, `torso`, `legs`, `acc`, `acc2`; `null` = empty): item `id` (language-independent; names follow the game's language), `name`, `quality`, `level`, `element`, and the non-zero `power` and bonuses (`attack`, `magic`, `defense`, `magic_defense`, `hp`, `mana`, `ward`, `dex`, `crit`, `foresight`; the item's `*_bonus` fields).
- **`hits`**: every hit in order, at most 80 per fight: `by` (`me`, `ally` = party member or follower, `foe` = a hit on the hero), `dmg`, and when set `ward` (ward damage), `crit`, `miss`, `weak` / `strong` / `immune` (element), `heal`, `act` (the action's name, e.g. a spell). A dungeon run's hits are split per foe. `dmg` is the whole hit as the game reports it, overkill included. On the test warrior, physical hits killed foes without breaking their ward (1,100 HP + 550 ward, killed by one 1,648 hit), so compare `dmg` with the foe's `hp`, not `hp` + ward. Monsters' status moves (Poison, Defend) show up as `foe` hits with `dmg` 0.
- **CSV** has `gear_<slot>` columns (`Name +level [element]`) and a `hits` column (`me:626cw/100 foe:238`: c crit, m miss, w weak, s strong, i immune, hN healed, /N ward damage). JSON and Compressed copies carry the full fields.

XP per minute for a loadout comes from `exp` over the time between fights (`ts` of one row to the next), so it counts searching and healing as well as fighting (`ms`).

## Edge Fights (more close fights and losses)

Filters > Battle Log > **Edge Fights**, for a test hero: Auto Battle picks monsters the model rates 35-85% *before* the fight (50-85% until the retrain on 17,819 fights left only 9 of 91 tier-8 monsters in that band) (from the map's level and flags, with HP + ward estimated from the kind's last fight or, for a new kind, from its level) and fights them to the end, with no Auto Exit. Those rows have `edge: true`. Pair it with XP Region **One tier up**: at his own tier nearly every monster is rated 85%+.

First run (test warrior, level 169, Lakes of Lyonesse, tier 8, 10.5 min): 161 fights, 79 of them edge picks. Edge picks were 51 won, 23 lost, 5 fled (4 of those were ghost rows); the 150 fights just before (6.7 min at tier 7) were all wins. Fights the model rated 0.50-0.70 at the start were won 48% (mean prediction 0.58), 0.70-0.85 were won 86% (0.78). XP per minute was 1.97M against 0.99M in that tier-7 window (deaths cost no gold); one short window each, so not yet a reason to farm a tier up.

## Training runs

| Shipped | Data | Held-out (last 25% by time) | Notes |
|---|---|---|---|
| 5,212 fights | test warrior (4,590) + player's mage (572) | AUC 0.928-0.966 in earlier runs | Berserk weight -1.44 from 8 berserk fights |
| 17,819 fights | test warrior's whole bed log (14,470, incl. ~300 edge fights) + player's mage (3,349: copy sets `c3z235`, `fpky2n` and the first CSV paste, in one file so kind history stays per hero) | AUC 0.976, Brier 0.0291 (shipped model on the same fights: 0.965, 0.0358). Mage: Brier 0.0704 (shipped 0.0956). Warrior edge fights: AUC 0.836 (shipped 0.714) | The mage met 172 berserk monsters in one day and won 30%; the shipped model rated them 82% on average, the retrained one 32% (berserk weight -4.15). `hero_ward_frac` held at 0 |
| 47,798 fights | the receiver's files (`tools/aethric-log-server`): test warrior 41,802 (levels 153-194, 6,225 edge fights, mostly tier 8-9) + player's mage 5,996 | AUC 0.964, Brier 0.0504 (shipped: 0.935, 0.0728). Warrior: 0.965 / 0.0507 (shipped 0.932 / 0.0745). Mage: 0.953 / 0.0467 (shipped 0.952 / 0.0470). Warrior edge fights: AUC 0.845 (shipped 0.572) | Fit with sign limits (`SIGNS`, L-BFGS-B); `foe_vs_hero_hp` held at 0 as well, so `hits_to_kill` carries the foe's size (-0.46) and the live chance follows the foe's HP. Berserk (124 held-out fights, won 45%) rated 30% (shipped 38%) |

The held-out quarter is the warrior's first day at tier 9, harder than anything before it: ratings of 0.70-0.85 were won 64% (shipped model: 47%), 0.85-0.95 won 86%.

Retrain checked 2026-12-30, **not shipped**: 57,065 fights after the ghost-row fix (test warrior 42,653 + player's mage 14,412, incl. its first 262 tier-8 fights). Held-out last 25%: shipped AUC 0.956 / Brier 0.0419, retrained 0.954 / 0.0436; on the mage's fights since 12-29 12:00 (5,650) both AUC 0.90 / Brier 0.0267. The new data adds nothing these 14 features can use, so the 47,798-fight weights stay. Both models rate the mage's tier-8 fights 0.75 and it won 0.86 (262 fights): too few to fit yet.

Retrain checked 2026-12-31, **not shipped**: 64,929 fights, held out the player's mage's tier-8 fights from 12-30 15:00 (8,193). Shipped AUC 0.965 / Brier 0.0269, retrained 0.966 / 0.0275. Both underrate the mage's hard tier-8 fights the same way (rated 0.24 won 0.52, rated 0.43 won 0.64; 337 fights), a per-hero bias these 14 features cannot carry. Few fights are decided there: fleeing a 65% fight still beats fighting it for XP per second (a loss costs ~18 s).

Ghost rows: `load` drops a "fled" row in which nothing happened (no hit dealt damage or broke ward, hero HP unchanged, foe not dead, under 1.5 s) also when it was logged with 1 turn, and with a hit log whatever it lasted (96 such 0-mana flees took 1.5-4 s). The old filter only knew rows with no turn and no hit log, and let 258 such rows through as losses (120 warrior, 138 mage). With them the shipped model looked much worse on the mage than it is (AUC 0.854; without them 0.933). Tests: `test_train.py`.

Earlier note (17,819-fight run): still overconfident in the 0.50-0.70 bin (rated 0.60, won 0.37 on the held-out fights: 164 fights, 117 of them edge picks, 92 lost and 12 fled) and under 0.50 (0.33 against 0.16: 146 fights, 73 lost, 49 fled, 30 berserk). Edge Fights picks monsters by this very rating, which favours the ones the model overrates, so this bin will look worse than the model's average error.
