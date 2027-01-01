#!/usr/bin/env python3
"""Train the Hero of Aethric win-chance model from a Quick Hacks Battle Log export.

Usage:
    uv run --with numpy --with scikit-learn python tools/aethric-fight-model/train.py \
        aethric-battles.json [other-hero.csv ...] [--write]

Input: one or more Battle Log exports, each from one hero: the JSON (Download JSON or the raw
IndexedDB rows), the CSV, or text pasted from Prepare Copy parts (compressed "GIGALOG1" lines, CSV
parts with repeated headers or JSON arrays one after another). Monster-kind history is kept per file.
Output: a report (time-split evaluation against simple baselines) and, with --write, the model
coefficients written into giga-quickhacks.js between the FIGHT_MODEL markers.

The features must stay computable in the battle screen at any turn (see fightFeatures() in
giga-quickhacks.js); keep both lists in the same order.
"""
import json
import math
import re
import sys
from pathlib import Path

import numpy as np
from scipy.optimize import minimize
from scipy.special import expit
from sklearn.metrics import brier_score_loss, roc_auc_score

FEATURES = [
    "level_gap",        # foe level - hero level, / 50
    "hits_to_kill",     # log(1 + (foe HP + ward) / max(hero attack, magic)); at the start: total HP + ward
    "foe_vs_hero_hp",   # log((foe total HP + ward) / (hero total HP + ward))
    "hero_hp_frac",     # hero HP / max HP
    "hero_ward_frac",   # hero ward / max ward
    "hero_mana_frac",   # hero mana / max mana
    "kind_win_rate",    # smoothed win rate of this monster kind (leave-one-out in training)
    "kind_known",       # log(1 + fights against this kind)
    "is_boss",
    "is_berserk",
    "is_arisen",
    "is_gleaming",
    "dungeon",
    "kind_hit_frac",    # hardest hit this kind dealt in an earlier fight / (hero total HP + ward)
]
PRIOR_WINS, PRIOR_N = 4.0, 5.0  # kind win rate smoothing: (wins + 4) / (fights + 5)
# Features the start-of-fight snapshots cannot teach (weight 0):
# - hero_ward_frac: the hero's ward is full at the start in 17,794 of 17,819 logged fights, so its
#   weight only traded off against the intercept (came out at -1.01: the live chance would rise as
#   the ward is lost).
# - foe_vs_hero_hp: at the start it measures the foe's size, as hits_to_kill does; fitted together,
#   hits_to_kill came out at +1.06 on 47,780 fights (the live chance would FALL as the foe loses HP)
#   or at 0 with SIGNS (the chance would not follow the foe's HP at all). With foe_vs_hero_hp at 0,
#   hits_to_kill carries the size (-0.41) and the chance rises as the foe is worn down; held-out
#   Brier 0.0504 against 0.0511 with both.
UNFIT = ("hero_ward_frac", "foe_vs_hero_hp")
# Directions physics fixes (-1: can only lower the chance, +1: only raise it); the fit keeps these
# weights on their side of 0.
SIGNS = {
    "level_gap": -1, "hits_to_kill": -1, "foe_vs_hero_hp": -1, "kind_hit_frac": -1,
    "hero_hp_frac": 1, "hero_mana_frac": 1, "kind_win_rate": 1,
}

JS = Path(__file__).resolve().parents[2] / "patches/src/main/resources/aethric/giga-quickhacks.js"


def frac(a, b):
    try:
        return max(0.0, min(1.0, float(a) / float(b))) if b else 1.0
    except (TypeError, ValueError):
        return 1.0


def _num(v):
    try:
        return float(v)
    except (TypeError, ValueError):
        return None


def _bool(v):
    return v is True or str(v).lower() == "true"


def _contact(r):
    """Did anything happen in the fight? With per-hit logs: any hit that dealt damage or broke
    ward. Rows logged before per-hit logs (no "hits" key): any turn counts, as before."""
    hits = r.get("hits")
    if hits is None:
        return bool(r.get("turns"))
    return any(h.get("by") in ("me", "foe", "ally") and ((_num(h.get("dmg")) or 0) > 0 or (_num(h.get("ward")) or 0) > 0)
               for h in hits if isinstance(h, dict))


def csv_rows(path, text=None):
    """Copy CSV / Download CSV: flat hero_* / foe1_* columns back into the JSON row shape."""
    import csv
    import io
    from datetime import datetime
    out = []
    fh = io.StringIO(text) if text is not None else open(path, newline="")
    with fh:
        for c in csv.DictReader(fh):
            # Pasted parts repeat the header line.
            if not c.get("time") or c.get("time") == "time" or c.get("type") == "reward":
                continue
            hero = {k[5:]: _num(v) if k[5:] not in ("job", "subjob") else v for k, v in c.items() if k and k.startswith("hero_") and not k.endswith("_end")}
            foe = {k[5:]: v for k, v in c.items() if k and k.startswith("foe1_") and k != "foe1_hp_end"}
            for k in ("level", "hp", "total_hp", "current_ward", "total_ward", "ward_factor"):
                foe[k] = _num(foe.get(k))
            for k in ("is_boss", "is_superboss", "is_berserk", "is_gleaming", "is_arisen", "is_flying", "is_raid"):
                foe[k] = _bool(foe.get(k))
            end = _num(c.get("foe1_hp_end"))
            try:
                ts = datetime.fromisoformat(c["time"].replace("Z", "+00:00")).timestamp() * 1000
            except ValueError:
                continue
            out.append({"ts": ts, "type": c["type"], "boss": _bool(c.get("boss")), "outcome": c["outcome"],
                        "hero": hero, "foes": [foe] if int(_num(c.get("foe_count")) or 0) == 1 else [foe, foe],
                        "foes_hp_end": [end] if end is not None else [], "turns": _num(c.get("turns")),
                        "max_hit": _num(c.get("max_hit"))})
    return out


def gigalog_rows(text):
    """Prepare Copy "Compressed" parts: lines 'GIGALOG1 k/n set base64', any order, several sets."""
    import base64
    import gzip
    sets = {}
    for m in re.finditer(r"GIGALOG1 (\d+)/(\d+) (\w+) ([A-Za-z0-9+/=]+)", text):
        sets.setdefault(m.group(3), {"n": int(m.group(2)), "parts": {}})["parts"][int(m.group(1))] = m.group(4)
    rows = []
    for name, st in sets.items():
        missing = [k for k in range(1, st["n"] + 1) if k not in st["parts"]]
        if missing:
            print(f"set {name}: parts {missing} of {st['n']} missing, skipped")
            continue
        data = "".join(st["parts"][k] for k in range(1, st["n"] + 1))
        rows += json.loads(gzip.decompress(base64.b64decode(data)).decode("utf-8"))
    return rows


def json_arrays(text):
    """One JSON value, or several pasted one after another (JSON parts)."""
    dec, i, rows = json.JSONDecoder(), 0, []
    while True:
        while i < len(text) and text[i].isspace():
            i += 1
        if i >= len(text):
            return rows
        val, i = dec.raw_decode(text, i)
        if isinstance(val, dict) and "rows" in val:
            val = val["rows"]
        rows += val if isinstance(val, list) else [val]


def load(path):
    text = Path(path).read_text()
    if "GIGALOG1 " in text:
        rows = gigalog_rows(text)
    elif text.lstrip().startswith(("[", "{")):
        rows = json_arrays(text)
    else:
        rows = csv_rows(path, text)
    fights = []
    for r in rows:
        if r.get("type") not in ("world:monster", "world:boss", "gauntlet") or not r.get("foes"):
            continue
        if len(r["foes"]) != 1 or r.get("outcome") not in ("won", "lost", "fled"):
            continue
        h, f = r["hero"], r["foes"][0]
        # Logged before the hero-snapshot fix: the battle's actor (the foe on its turn) as the hero.
        if h.get("total_hp") and h.get("total_hp") == f.get("total_hp") and h.get("total_ward") == f.get("total_ward"):
            continue
        # Snapshotted after the fight (before the battle-start hook): the hero "started" dead.
        if not _num(h.get("hp")):
            continue
        won = r["outcome"] == "won"
        end = r.get("foes_hp_end") or []
        # A battle that closed before anything happened (no damage either way, no HP lost, under
        # 1.5 s; the next fight opened at once) is not a fight: seen live as "fled" rows of ~0.3 s
        # with no turn, and in the receiver's files (2026-12-30) as 258 rows with 1 turn and only
        # misses or no hits at all.
        # With a hit log the time does not matter (2026-12-31: 96 such flees at 0 mana took 1.5-4 s).
        quick = r.get("hits") is not None or (_num(r.get("ms")) or 0) < 1500
        if r["outcome"] == "fled" and not (end and end[0] == 0) and not _contact(r) and \
                _num(r.get("hero_hp_end")) == _num(h.get("hp")) and quick:
            continue
        # Before the quick-fight fix a 1-turn kill could be logged as fled: the foe was dead.
        if r["outcome"] == "fled" and end and end[0] == 0:
            won = True
        fights.append((r, won))
    fights.sort(key=lambda x: float(x[0]["ts"]))
    return fights


def features(r, kind_wins, kind_n, kind_hit=0.0):
    h, f = r["hero"], r["foes"][0]
    attack = max(1.0, float(h.get("attack") or 1), float(h.get("magic") or 1))
    # At the start of a fight the foe has all its HP and ward (the log may have looked a turn late).
    foe_ehp = float(f.get("total_hp") or 0) + float(f.get("total_ward") or 0)
    foe_tot = float(f.get("total_hp") or 1) + float(f.get("total_ward") or 0)
    hero_tot = float(h.get("total_hp") or 1) + float(h.get("total_ward") or 0)
    rate = (kind_wins + PRIOR_WINS) / (kind_n + PRIOR_N)
    return [
        (float(f.get("level") or 0) - float(h.get("level") or 0)) / 50.0,
        math.log1p(foe_ehp / attack),
        math.log(max(1.0, foe_tot) / max(1.0, hero_tot)),
        frac(h.get("hp"), h.get("total_hp")),
        frac(h.get("ward"), h.get("total_ward")),
        frac(h.get("mana"), h.get("total_mana")),
        rate,
        math.log1p(kind_n),
        float(bool(f.get("is_boss") or r.get("boss"))),
        float(bool(f.get("is_berserk"))),
        float(bool(f.get("is_arisen"))),
        float(bool(f.get("is_gleaming"))),
        float(r.get("type") == "gauntlet"),
        float(kind_hit or 0) / max(1.0, hero_tot),
    ]


def matrix(fights):
    """Kind history only from earlier fights (what the game knew at the time): no label leak.
    fights: (row, won, source) with the history kept per source (hero)."""
    seen, hits = {}, {}
    X, y = [], []
    for r, won, src in fights:
        name = (src, r["foes"][0].get("name") or "?")
        kind = (src, r["foes"][0].get("type_id") or name[1])
        w, n = seen.get(name, (0, 0))
        X.append(features(r, w, n, hits.get(kind, 0)))
        y.append(1 if won else 0)
        seen[name] = (w + (1 if won else 0), n + 1)
        # Like gigaFoeHits in the game: the latest fight's hardest hit of this kind.
        if _num(r.get("max_hit")):
            hits[kind] = _num(r.get("max_hit"))
    return np.array(X), np.array(y)


class Model:
    """A fitted logistic model with scikit-learn's coef_ / intercept_ / predict_proba."""

    def __init__(self, w, b):
        self.coef_ = np.array([w], dtype=float)
        self.intercept_ = np.array([b], dtype=float)

    def predict_proba(self, X):
        p = expit(np.asarray(X, dtype=float) @ self.coef_[0] + self.intercept_[0])
        return np.column_stack([1 - p, p])


def fit(X, y, C=1.0, signs=True):
    """L2 logistic regression (scikit-learn's default objective: 0.5 |w|^2 + C * log loss, intercept
    not penalised) solved with L-BFGS-B: UNFIT weights held at 0, SIGNS weights kept on their side."""
    X = np.asarray(X, dtype=float)
    y = np.asarray(y, dtype=float)
    n = X.shape[1]
    bounds = []
    for f in FEATURES:
        s = SIGNS.get(f) if signs else None
        bounds.append((0.0, 0.0) if f in UNFIT else (0.0, None) if s == 1 else (None, 0.0) if s == -1 else (None, None))
    bounds.append((None, None))

    def objective(theta):
        w, b = theta[:n], theta[n]
        z = X @ w + b
        d = expit(z) - y
        loss = 0.5 * w @ w + C * float(np.sum(np.logaddexp(0.0, z) - y * z))
        return loss, np.concatenate([C * (X.T @ d) + w, [C * d.sum()]])

    res = minimize(objective, np.zeros(n + 1), jac=True, method="L-BFGS-B", bounds=bounds,
                   options={"maxiter": 10000, "maxfun": 20000})
    return Model(res.x[:n], res.x[n])


def evaluate(X, y):
    cut = int(len(y) * 0.75)
    m = fit(X[:cut], y[:cut])
    Xt = np.array(X[cut:], dtype=float)
    for f in UNFIT:
        Xt[:, FEATURES.index(f)] = 0.0
    p = m.predict_proba(Xt)[:, 1]
    base = np.full(len(p), y[:cut].mean())
    kind = X[cut:, FEATURES.index("kind_win_rate")]
    out = {"train": cut, "test": len(y) - cut, "test_win_rate": round(float(y[cut:].mean()), 3)}
    for name, q in (("model", p), ("always_base_rate", base), ("kind_win_rate_only", kind)):
        out[name] = {
            "auc": round(float(roc_auc_score(y[cut:], q)), 3) if len(set(y[cut:])) > 1 else None,
            "brier": round(float(brier_score_loss(y[cut:], q)), 4),
            "accuracy": round(float(((q >= 0.5) == y[cut:]).mean()), 3),
        }
    # Calibration in 5 bins
    bins = []
    for lo in (0, 0.5, 0.7, 0.85, 0.95):
        hi = {0: 0.5, 0.5: 0.7, 0.7: 0.85, 0.85: 0.95, 0.95: 1.01}[lo]
        sel = (p >= lo) & (p < hi)
        if sel.sum():
            bins.append(f"{lo:.2f}-{min(hi, 1):.2f}: n={int(sel.sum())} predicted={p[sel].mean():.2f} actual={y[cut:][sel].mean():.2f}")
    out["calibration"] = bins
    return out


def main():
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    paths = [a for a in sys.argv[1:] if not a.startswith("--")]
    fights = []
    for i, p in enumerate(paths):
        part = load(p)
        print(f"{p}: {len(part)} fights")
        fights += [(r, won, i) for r, won in part]
    fights.sort(key=lambda x: float(x[0]["ts"]))
    X, y = matrix(fights)
    print(f"{len(y)} fights, won {y.mean():.1%}")
    print(json.dumps(evaluate(X, y), indent=1))
    model = fit(X, y)
    coef = dict(zip(FEATURES, (round(float(c), 4) + 0.0 for c in model.coef_[0])))  # + 0.0: no "-0.0"
    print("coefficients:", json.dumps(coef, indent=1))
    spec = {"version": 1, "trained_on": len(y), "intercept": round(float(model.intercept_[0]), 4),
            "features": FEATURES, "weights": [coef[f] for f in FEATURES],
            "prior": [PRIOR_WINS, PRIOR_N]}
    if "--write" in sys.argv:
        src = JS.read_text()
        block = "    var FIGHT_MODEL = " + json.dumps(spec) + ";"
        new, n = re.subn(r"(// FIGHT_MODEL:BEGIN[^\n]*\n).*?(\n\s*// FIGHT_MODEL:END)", lambda m: m.group(1) + block + m.group(2), src, flags=re.S)
        if n != 1:
            sys.exit("FIGHT_MODEL markers not found in " + str(JS))
        JS.write_text(new)
        print("written to", JS)
    else:
        print(json.dumps(spec))


if __name__ == "__main__":
    main()
