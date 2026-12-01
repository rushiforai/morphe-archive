#!/usr/bin/env python3
import re
import subprocess
import sys

if len(sys.argv) != 4 or sys.argv[3] not in ("29.9", "30.0", "30.1"):
    raise SystemExit("Usage: check-meesho-apk.py /path/to/dexdump /path/to/patched.apk 29.9|30.0|30.1")

profile_method, constructors_regex, finalize_regex, price_method, transition_method = {
    "29.9": ("v7.k", r"L(?:b5a|q5a);\.<init>:", r"Lk39;\.g:", "sih.d", "awi.a"),
    "30.0": ("ti.a0.l", r"Lvi/(?:i|j);\.<init>:", r"Li11/d;\.i:", "wz.d6.d", "w8.z.a"),
    "30.1": ("ri.z.k", r"Lti/(?:i|j);\.<init>:", r"Lkotlin/collections/y;\.a:", "vz.c6.d", "w8.x.a"),
}[sys.argv[3]]

process = subprocess.Popen(
    [sys.argv[1], "-d", sys.argv[2]],
    stdout=subprocess.PIPE,
    text=True,
    encoding="utf-8",
    errors="replace",
)
methods = {}
current = None
hooks = {name: [] for name in (
    "replayEnabled", "pauseProductVideo", "hideScreenshotNudge", "showUrgency", "allowVoiceNudges",
)}
native_method = None
native_code = []
native_hooks = set()
for line in process.stdout:
    header = re.search(r"\] ([^:]+):(\(.*)", line)
    instruction = re.search(r"\|\w{4}:", line)
    if header:
        native_method = header.group(1)
        native_code = []
        native_hooks = set()
    elif instruction and native_method:
        native_code.append(line)
        helper = re.search(r"Lapp/windowshopper/extension/meesho/(?:Settings|Telemetry);\.([^:]+):", line)
        if helper and helper.group(1) in hooks:
            native_hooks.add(helper.group(1))
    elif "catches       :" in line and native_method:
        if not native_method.startswith("app.windowshopper."):
            for helper in native_hooks:
                hooks[helper].append((native_method, native_code))
        native_method = None
    if f"] {price_method}:" in line:
        current = "price"
        methods[current] = []
    elif f"] {profile_method}:" in line:
        current = "profile"
        methods[current] = []
    elif "] com.meesho.supply.catalog.search.RealSearchResultsFragment.onResume:()V" in line:
        current = "resume"
        methods[current] = []
    elif "] com.meesho.supply.catalog.search.RealSearchResultsFragment.onPause:()V" in line:
        current = "pause"
        methods[current] = []
    elif "] com.meesho.supply.main.SupplyApplication.onCreate:()V" in line:
        current = "initialize"
        methods[current] = []
    elif f"] {transition_method}:" in line:
        current = "transition"
        methods[current] = []
    elif current and "catches       :" in line:
        current = None
    elif current and instruction:
        methods[current].append(line)

if process.wait():
    raise SystemExit("dexdump failed")
price = methods["price"]
assert "Settings;.showPayLaterPrice:" in price[0] and "move-result" in price[1], "Pay Later display gate missing"
profile = methods["profile"]
constructors = [
    i for i, line in enumerate(profile)
    if re.search(constructors_regex, line)
]
assert len(constructors) == 3, "unexpected profile constructors"
assert ["addPayLaterProfile:" in profile[constructors[0] + 1],
        "addLoanProfile:" in profile[constructors[1] + 1],
        "addPayLaterProfile:" in profile[constructors[2] + 1]] == [True] * 3, "profile runtime gates missing"
entry = [i for i, line in enumerate(profile) if "Settings;.addProfileEntry:" in line]
assert len(entry) == 1 and re.search(finalize_regex, profile[entry[0] + 1]), "Morphe row not added before list finalization"
assert "Settings;.initialize:" in methods["initialize"][0], "settings not initialized before app startup"
resume = methods["resume"]
returns = [i for i, line in enumerate(resume) if "return-void" in line]
assert returns and all("LoadedSort;.show:" in resume[i - 1] for i in returns), "sort button not shown"
assert "LoadedSort;.hide:" in methods["pause"][0], "sort button not removed"
transition = methods["transition"]
assert "Settings;.skipTabTransition:" in transition[0], "scoped tab animation gate missing"
assert "move-result v0" in transition[1] and "if-eqz v0," in transition[2], "tab animation gate missing"
assert "return-void" in transition[3], "custom tab animation not skipped"
target = re.search(r"if-eqz v0, ([0-9a-f]+)", transition[2]).group(1)
assert int(target, 16) == int(re.search(r"\|([0-9a-f]+):", transition[4]).group(1), 16), "original transition not reachable"
for helper in ("showUrgency", "allowVoiceNudges"):
    assert len(hooks[helper]) == 1, f"expected one native {helper} gate"
    code = hooks[helper][0][1]
    returns = [i for i, line in enumerate(code) if re.search(r"\breturn v", line)]
    assert returns and all(f";.{helper}:" in code[i - 2] and "move-result " in code[i - 1]
                           for i in returns), f"{helper} misses an enabled/disabled return"
assert len(hooks["replayEnabled"]) == (1 if sys.argv[3] == "30.1" else 0), "unexpected replay gate"
if sys.argv[3] == "30.1":
    owner, code = hooks["replayEnabled"][0]
    assert owner.startswith("com.meesho.core.impl.domain."), "replay hook outside native config gate"
    returns = [i for i, line in enumerate(code) if "return-object" in line]
    assert returns and all(";.replayEnabled:" in code[i - 2] and "move-result-object " in code[i - 1]
                           for i in returns), "replay gate misses a return"
assert hooks["pauseProductVideo"], "product video initialization not gated"
for owner, code in hooks["pauseProductVideo"]:
    assert owner.endswith(".<init>"), "manual playback must not be gated"
    gates = [i for i, line in enumerate(code) if ";.pauseProductVideo:" in line]
    assert len(gates) == 1 and "iput-boolean " in code[gates[0] + 2], "initial paused flag not updated"
assert len(hooks["hideScreenshotNudge"]) == 1, "screenshot nudge gate missing"
owner, code = hooks["hideScreenshotNudge"][0]
assert owner.startswith("com.meesho.discovery.pdp.impl.SingleProductActivity."), "screenshot hook outside product UI"
assert ";.hideScreenshotNudge:" in code[0] and "if-eqz v0," in code[2] and "return-void" in code[3], "screenshot UI not gated"
print("PASS: settings/profile, Pay Later, sorting, tab transitions, replay privacy and all four new native UI hooks")
