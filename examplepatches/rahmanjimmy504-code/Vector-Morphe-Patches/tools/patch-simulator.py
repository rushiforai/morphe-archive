#!/usr/bin/env python3
"""Simulate all Morphe patches without Android tooling.

Reads assets/www/level.js, assets/www/index.html and assets/www/cheat-gate.js
from a Vector 3.2.0 base.apk, applies exactly the same anchored replacements
the Kotlin patches perform ('Bot menu (legit autoplay)',
'Unlimited coins & hero coins',
'Unlock all heroes, trails, themes & colours' and
'Unlock developer mode (secret cheats)'), writes the patched files to --out,
and verifies:
  * every anchor occurs exactly once in the untouched game files;
  * the patched level.js and cheat-gate.js still parse as valid ES modules;
  * the patched level.js carries the currency/theme replacements (seeded
    wallets, no global-coin deductions left, fullVersion/ownership open);
  * the menu script parses as a classic script and ships byte-identical;
  * the patched cheat gate really unlocks developer mode: importing it with
    stubbed browser globals reports devBuild()/cheatsAllowed() === true,
    editorDevMode() === true and devQuery() reflecting ?bot&try&edit.

Requires: python3 and node. Exit code 0 = all checks passed.

Usage:
    python3 tools/patch-simulator.py <path-to-base.apk> [--out DIR]
"""
import argparse
import json
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

LEVEL_JS = "assets/www/level.js"
INDEX_HTML = "assets/www/index.html"
CHEAT_GATE_JS = "assets/www/cheat-gate.js"
MENU_JS_PATH = "assets/www/vector-bot-menu.js"
MENU_RESOURCE = ROOT / "patches" / "src" / "main" / "resources" / "vector-bot-menu.js"
ROUTES_JS_PATH = "assets/www/vector-bot-routes.js"
ROUTES_RESOURCE = ROOT / "patches" / "src" / "main" / "resources" / "vector-bot-routes.js"

# Mirrors VectorBotMenuPatch.kt exactly.
REPLACEMENTS = [
    (
        LEVEL_JS,
        "da={bonus:25e3,trick:18e3,gate:12e3,ride:12e3,nearRide:10,coin:700,win:6e4,death:45e3,stall:60,trap:3e4,press:25",
        "da={bonus:25e3,trick:40e3,gate:12e3,ride:12e3,nearRide:10,coin:700,win:6e4,death:45e3,stall:60,trap:3e4,press:150",
        "planner trick/press weights",
    ),
    (
        LEVEL_JS,
        'mm=["Up","Down","Left","Right","Trick"];function TW(',
        'mm=["Up","Down","Left","Right"];function TW(',
        "planner base action set (no random Trick)",
    ),
    (
        LEVEL_JS,
        "tries:14,depth:22,commit:5})",
        "tries:14,depth:22,commit:5,...((globalThis.__vectorBotOptions&&globalThis.__vectorBotOptions())||{})})",
        "live bot options",
    ),
    (
        LEVEL_JS,
        "}),Gu.reset(),oo=!1,",
        "}),globalThis.__vectorBotHud&&globalThis.__vectorBotHud(Ju,Ce,Jt,Ie),Gu.reset(),oo=!1,",
        "bot HUD registration",
    ),
    # Mirrors UnlimitedCurrenciesPatch.kt exactly.
    (
        LEVEL_JS,
        "dW=()=>({credits:0,heroes:[]",
        "dW=()=>({credits:999999999,heroes:[]",
        "fresh-state global credits seed",
    ),
    (
        LEVEL_JS,
        "credits:Number.isFinite(B.credits)&&B.credits>0?Math.floor(B.credits):0",
        "credits:999999999",
        "loaded-save global credits seed",
    ),
    (
        LEVEL_JS,
        "{credits:Number.isSafeInteger(He.credits)&&He.credits>0?He.credits:0,shards:",
        "{credits:999999999,shards:",
        "loaded-save hero credits seed",
    ),
    (
        LEVEL_JS,
        "ye=B=>X.heroTrails[B]||{credits:0,shards:0}",
        "ye=B=>X.heroTrails[B]||{credits:999999999,shards:0}",
        "lazy hero wallet default",
    ),
    (
        LEVEL_JS,
        "X.credits-=fe;let ht=He===1?1:Fn(tt)+1",
        "let ht=He===1?1:Fn(tt)+1",
        "global spend site 1 (no deduction)",
    ),
    (
        LEVEL_JS,
        'X.credits-=ht,Q(),be("currency_changed"',
        'Q(),be("currency_changed"',
        "global spend site 2 (no deduction)",
    ),
    (
        LEVEL_JS,
        "let Xt={credits:lt.credits-tt.boxPrice,shards:lt.shards+bt}",
        "let Xt={credits:lt.credits,shards:lt.shards+bt}",
        "hero case spend (no deduction)",
    ),
    # Mirrors UnlockThemesPatch.kt exactly.
    (
        LEVEL_JS,
        'we=()=>Re.has("full")',
        "we=()=>!0",
        "fullVersion() always true",
    ),
    (
        LEVEL_JS,
        "$e=B=>B===m||X.heroes.includes(B)||we()&&ze(B)||k&&C.includes(B)||Ue(`hero:${B}`)||B===O&&X.adHero.done",
        "$e=()=>!0",
        "hasHero ownership always true",
    ),
    (
        LEVEL_JS,
        "He=new Set([0,...(fe.open||[]).filter(ht=>ie.some(lt=>lt.id===ht)&&!qe(B,ht))]);if(we())for(let ht of ie)qe(B,ht.id)&&He.add(ht.id);",
        "He=new Set([0,...ie.map(ht=>ht.id)]);",
        "all trails open in VFX view",
    ),
    (
        LEVEL_JS,
        "filter(ie=>(l||ie?.id===0)&&(Pe()||!qe(B,ie?.id)))",
        "filter(ie=>!0)",
        "trail list filter removed",
    ),
    (
        LEVEL_JS,
        "_e=B=>ee().some(ie=>ie.id===B&&ie.open)",
        "_e=()=>!0",
        "location wear always allowed",
    ),
    (
        INDEX_HTML,
        '<script type="module" src="level.js"></script>',
        '<script src="vector-bot-menu.js"></script>\n    <script src="vector-bot-routes.js"></script>\n    <script type="module" src="level.js"></script>',
        "index.html level.js script tag",
    ),
    # Mirrors UnlockDeveloperModePatch.kt exactly.
    (
        CHEAT_GATE_JS,
        'function a(){return globalThis.VECTOR_BUILD_TYPE==="dev"||E(globalThis.location?.href??"",{built:!!globalThis.VECTOR_BUILD})}',
        "function a(){return!0}",
        "devBuild() always true (developer mode unlock)",
    ),
]


def replace_once(source: str, anchor: str, replacement: str, what: str) -> str:
    count = source.count(anchor)
    if count == 0:
        raise SystemExit(
            f"FAIL: anchor for {what!r} not found — the patch would throw. "
            "This patch is verified against Vector 3.2.0."
        )
    if count > 1:
        raise SystemExit(
            f"FAIL: anchor for {what!r} occurs {count} times — the patch would throw (not unique)."
        )
    return source.replace(anchor, replacement, 1)


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("apk", help="path to Vector 3.2.0 base.apk (from the .apks bundle)")
    ap.add_argument("--out", default="patched-www", help="output directory (default: patched-www)")
    args = ap.parse_args()

    out = Path(args.out)
    out.mkdir(parents=True, exist_ok=True)

    needed_files = (LEVEL_JS, INDEX_HTML, CHEAT_GATE_JS)
    with zipfile.ZipFile(args.apk) as zf:
        names = set(zf.namelist())
        for needed in needed_files:
            if needed not in names:
                raise SystemExit(f"FAIL: {needed} missing from {args.apk}")
        files = {name: zf.read(name).decode("utf-8") for name in needed_files}

    menu_js = MENU_RESOURCE.read_text(encoding="utf-8")
    routes_js = ROUTES_RESOURCE.read_text(encoding="utf-8")

    # Drift guard: the currency/themes anchors exist twice — here (Python)
    # and in the Kotlin patches. A transcription typo in either copy (e.g.
    # a missing backtick in a \uXXXX-escaped Kotlin literal) passes this
    # simulator but fails on device, so verify every such anchor string
    # from REPLACEMENTS appears verbatim among the decoded Kotlin string
    # literals of the two patch files.
    import re as _re
    def _kotlin_strings(path):
        src = Path(path).read_text(encoding="utf-8")
        out = set()
        for m in _re.finditer(r'"(?:\\.|[^"\\])*"', src):
            raw = m.group(0)[1:-1]
            def _dec(mm):
                e = mm.group(1)
                if e.startswith("u"):
                    return chr(int(e[1:], 16))
                return {"n": "\n", "t": "\t", "r": "\r"}.get(e, e)
            out.add(_re.sub(r"\\(u[0-9a-fA-F]{4}|.)", _dec, raw))
        return out
    _kotlin = set()
    for _f in ("currency/UnlimitedCurrenciesPatch.kt", "themes/UnlockThemesPatch.kt"):
        _kotlin |= _kotlin_strings(
            ROOT / "patches/src/main/kotlin/app/vectorbotmenu/patches" / _f)
    _checked = ("fresh-state global credits seed", "loaded-save global credits seed",
                "loaded-save hero credits seed", "lazy hero wallet default",
                "global spend site 1 (no deduction)", "global spend site 2 (no deduction)",
                "hero case spend (no deduction)", "fullVersion() always true",
                "hasHero ownership always true", "all trails open in VFX view",
                "trail list filter removed", "location wear always allowed")
    for _path, _anchor, _repl, _what in REPLACEMENTS:
        if _what in _checked and _anchor not in _kotlin:
            raise SystemExit(
                f"FAIL: anchor for {_what!r} in patch-simulator.py does not match "
                "the Kotlin patch literal (copy drift — check \\uXXXX escapes)")
    print("Kotlin/simulator anchor copies in sync")

    for path, anchor, replacement, what in REPLACEMENTS:
        files[path] = replace_once(files[path], anchor, replacement, what)
        print(f"patched {what} in {path}")

    (out / "level.js").write_text(files[LEVEL_JS], encoding="utf-8")
    (out / "index.html").write_text(files[INDEX_HTML], encoding="utf-8")
    (out / "cheat-gate.js").write_text(files[CHEAT_GATE_JS], encoding="utf-8")
    (out / "vector-bot-menu.js").write_text(menu_js, encoding="utf-8")
    (out / "vector-bot-routes.js").write_text(routes_js, encoding="utf-8")

    # Verify the patched game script still parses as an ES module.
    # vm.SourceTextModule parses without executing (no dependencies needed).
    check = (
        "const vm=require('vm'),fs=require('fs');"
        "new vm.SourceTextModule(fs.readFileSync(process.argv[1],'utf8'));"
        "console.log('level.js parses OK');"
    )
    r = subprocess.run(
        ["node", "--experimental-vm-modules", "-e", check, str(out / "level.js")],
        capture_output=True, text=True)
    if r.returncode != 0:
        raise SystemExit(f"FAIL: patched level.js does not parse:\n{r.stderr[:2000]}")
    print("patched level.js parses OK")

    # Verify the currency/theme replacements landed as intended.
    level_patched = files[LEVEL_JS]
    def expect(cond, what):
        if not cond:
            raise SystemExit(f"FAIL: patched level.js missing {what}")
    expect(level_patched.count("credits:999999999") >= 3,
           "seeded wallets (fresh + loaded global + loaded hero + lazy hero)")
    expect("X.credits-=" not in level_patched, "no global-coin deductions left")
    expect("credits:lt.credits-tt.boxPrice" not in level_patched,
           "no hero-case deduction left")
    expect("we=()=>!0" in level_patched, "fullVersion() always true")
    expect("$e=()=>!0" in level_patched, "hasHero ownership always true")
    expect("He=new Set([0,...ie.map(ht=>ht.id)]);" in level_patched,
           "all trails open in VFX view")
    print("currency/theme replacements verified in patched level.js")

    # Verify the patched cheat gate still parses as an ES module.
    r = subprocess.run(
        ["node", "--experimental-vm-modules", "-e", check.replace("level.js parses OK", "cheat-gate.js parses OK"),
         str(out / "cheat-gate.js")],
        capture_output=True, text=True)
    if r.returncode != 0:
        raise SystemExit(f"FAIL: patched cheat-gate.js does not parse:\n{r.stderr[:2000]}")
    print("patched cheat-gate.js parses OK")

    # Functional check: with production-like globals (built stamp set, remote
    # origin, empty localStorage grants), the patched gate must report dev
    # mode on and devQuery() must reflect ?bot&try&edit.
    gate_check = """
const store = new Map();
globalThis.localStorage = {
  getItem: (k) => (store.has(k) ? store.get(k) : null),
  setItem: (k, v) => store.set(k, String(v)),
  removeItem: (k) => store.delete(k),
};
globalThis.location = { href: 'https://prod.example/index.html?bot&try&edit', search: '?bot&try&edit' };
globalThis.VECTOR_BUILD = 'vector-android-free';
globalThis.dispatchEvent = () => true;
globalThis.addEventListener = () => {};
globalThis.CustomEvent = class { constructor(type) { this.type = type; } };
(async () => {
  const m = await import('file://' + process.argv[1]);
  const q = m.devQuery();
  const exposed = m.exposeDebug('__vector_test_scene', () => ({ level: 'scene-ok' }));
  const result = {
    devBuild: m.devBuild(),
    cheatsAllowed: m.cheatsAllowed(),
    editorDevMode: m.editorDevMode(),
    publishFree: m.publishFree(),
    queryBot: q.has('bot'), queryTry: q.has('try'), queryEdit: q.has('edit'),
    exposeDebugPublished: globalThis.__vector_test_scene?.level === 'scene-ok' && exposed?.level === 'scene-ok',
  };
  console.log(JSON.stringify(result));
  if (!Object.values(result).every(Boolean)) process.exit(3);
})().catch((e) => { console.error(e); process.exit(4); });
"""
    r = subprocess.run(["node", "-e", gate_check, str((out / "cheat-gate.js").resolve())],
                       capture_output=True, text=True)
    if r.returncode != 0:
        raise SystemExit(
            f"FAIL: patched cheat gate did not unlock developer mode "
            f"(exit {r.returncode}):\n{r.stdout[:500]}\n{r.stderr[:1500]}")
    print(f"developer mode unlock verified: {r.stdout.strip()}")

    # Verify the menu script parses.
    check_menu = (
        "const vm=require('vm'),fs=require('fs');"
        "new vm.Script(fs.readFileSync(process.argv[1],'utf8'));"
        "console.log('menu script parses OK');"
    )
    r = subprocess.run(["node", "-e", check_menu, str(out / "vector-bot-menu.js")],
                        capture_output=True, text=True)
    if r.returncode != 0:
        raise SystemExit(f"FAIL: menu script does not parse:\n{r.stderr[:2000]}")
    print("menu script parses OK")
    print(f"would add {MENU_JS_PATH} ({len(menu_js.encode('utf-8'))} bytes)")

    # Verify the trained routes script parses, sets __vectorBotRoutes, and
    # every route delta-decodes sanely (monotonic frames within route length,
    # key indexes in range, totals sane).
    routes_check = """
const fs = require('fs');
const src = fs.readFileSync(process.argv[1], 'utf8');
const sandbox = { globalThis: {} };
sandbox.globalThis = sandbox;
require('vm').runInNewContext(src, sandbox);
const routes = sandbox.__vectorBotRoutes;
if (!routes || typeof routes !== 'object') { console.error('no routes global'); process.exit(3); }
const names = Object.keys(routes);
let perfect = 0;
for (const name of names) {
  const r = routes[name];
  if (!r || !Number.isInteger(r.f) || r.f <= 0 || !Array.isArray(r.s) || r.s.length !== 2 ||
      !Array.isArray(r.t) || r.t.length !== 3 || !Array.isArray(r.g) || r.g.length !== 3 ||
      !Array.isArray(r.i) || !Array.isArray(r.p)) { console.error('bad route shape', name); process.exit(4); }
  let f = 0;
  for (const [df, k] of r.i) {
    f += df;
    if (!Number.isInteger(df) || df < 0 || k < 0 || k > 4) { console.error('bad input', name, df, k); process.exit(5); }
  }
  if (f > r.f) { console.error('inputs beyond route frames', name, f, r.f); process.exit(6); }
  let cf = 0;
  for (const [df] of r.p) { cf += df; if (df < 0) { console.error('bad traj', name); process.exit(7); } }
  if (cf > r.f + 12) { console.error('traj beyond route frames', name, cf, r.f); process.exit(8); }
  if (r.g[0] === r.t[0] && r.g[1] === r.t[1] && r.g[2] === r.t[2]) perfect++;
}
console.log(JSON.stringify({ routes: names.length, perfect }));
if (!names.length) process.exit(9);
"""
    r = subprocess.run(
        ["node", "-e", routes_check, str((out / "vector-bot-routes.js").resolve())],
        capture_output=True, text=True)
    if r.returncode != 0:
        raise SystemExit(f"FAIL: trained routes check failed:\n{r.stdout[:500]}\n{r.stderr[:1500]}")
    print(f"trained routes verified: {r.stdout.strip()}")
    print(f"would add {ROUTES_JS_PATH} ({len(routes_js.encode('utf-8'))} bytes)")

    print(json.dumps({"ok": True, "out": str(out)}))
    return 0


if __name__ == "__main__":
    sys.exit(main())
