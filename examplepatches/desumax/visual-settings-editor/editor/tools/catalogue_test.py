#!/usr/bin/env python3
"""Checks extract_catalogue.py on a tiny made-up Morphe checkout: one small setting per thing it once misread.

Usage: catalogue_test.py [<extract_catalogue.py to test>]
"""
import json, os, subprocess, sys, tempfile
from pathlib import Path

TOOL = Path(sys.argv[1] if len(sys.argv) > 1 else Path(__file__).with_name("extract_catalogue.py")).resolve()

JAVA = "extensions/youtube/src/main/java/app/morphe/extension/youtube/"
KOTLIN = "patches/src/main/kotlin/app/morphe/patches/youtube/"
VALUES = "patches/src/main/resources/addresources/values/youtube/"
FILES = {
    JAVA + "settings/Settings.java": """
    public static final EnumSetting<DownloadMode> DOWNLOAD_MODE = new EnumSetting<>("morphe_download_mode", DownloadMode.IN_APP);
    public static final BooleanSetting SHORTS_DOWNLOAD = new BooleanSetting("morphe_shorts_download", FALSE, new ShortsDownloadAvailability());
    public static final IntegerSetting MAX_LENGTH = new IntegerSetting("morphe_max_length", 100);
    public static final IntegerSetting MAX_AGE = new IntegerSetting("morphe_max_age", 0);
    public static final BooleanSetting CAST_CLEAN = new BooleanSetting("morphe_cast_clean", FALSE);
    static {
        SeekBarPreference.register(new SeekBarConfig(MAX_LENGTH, 10, 100, 10, "", 1, StringRef.sf("morphe_no_limit")));
        SeekBarPreference.register(new SeekBarConfig(MAX_AGE, 0, 30, 1, " d", 1, StringRef.sf("morphe_off"), null));
    }
""",
    JAVA + "patches/ShortsPatch.java": """
    public static final class ShortsDownloadAvailability implements Setting.Availability {
        private final Setting.Availability downloadMode = Settings.DOWNLOAD_MODE.availability(DownloadMode.EXTERNAL, DownloadMode.IN_APP);
        @Override public boolean isAvailable() {
            return isPatchIncluded() && ShortsDownloadButton.isPatchIncluded() && downloadMode.isAvailable();
        }
    }
    static boolean isPatchIncluded() { return false; }
""",
    KOTLIN + "misc/TestPatch.kt": """
val testPatch = bytecodePatch(name = "Test", description = "Test") {
    execute {
        val castClean = is_21_23_or_greater
        PreferenceScreen.PLAYER.addPreferences(
            ListPreference("morphe_download_mode"),
            SwitchPreference("morphe_shorts_download"),
            TextPreference("morphe_max_length"),
            TextPreference("morphe_max_age"),
        )
        if (castClean) {
            PreferenceScreen.PLAYER.addPreferences(SwitchPreference("morphe_cast_clean"))
        }
    }
}
""",
    KOTLIN + "shared/Constants.kt": 'AppTarget(version = "21.51.370")\n',
    VALUES + "strings.xml": """<resources>
    <string name="morphe_download_mode_title">Download mode \u2014 caf\u00e9</string>
    <string name="morphe_no_limit">No limit</string>
    <string name="morphe_off">Off</string>
</resources>""",
}
def arrays(*modes):
    items = lambda f: "".join("<item>%s</item>" % f(m) for m in modes)
    return ('<resources><string-array name="morphe_download_mode_entries">%s</string-array>'
            '<string-array name="morphe_download_mode_entry_values">%s</string-array></resources>') % (items(str.title), items(str))

def put(root, files):
    for name, text in files.items():
        (root / name).parent.mkdir(parents=True, exist_ok=True)
        (root / name).write_text(text, encoding="utf-8")
    for args in (["init", "-q"], ["add", "-A"], ["-c", "user.name=t", "-c", "user.email=t@t", "commit", "-q", "-m", "caf\u00e9"]):
        subprocess.run(["git", "-C", str(root), *args], check=True)

# the system's own encoding is not UTF-8 here (as on Windows)
ENV = {**{k: v for k, v in os.environ.items() if k != "PYTHONIOENCODING"}, "PYTHONUTF8": "0", "PYTHONCOERCECLOCALE": "0", "LC_ALL": "C"}
def run(*args, code=None):
    return subprocess.run([sys.executable, *(["-c", code] if code else []), *map(str, args)], env=ENV, capture_output=True, encoding="utf-8", errors="replace")

with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as tmp:
    morphe, out, reviewed, bad = Path(tmp, "morphe"), Path(tmp, "catalogue.json"), Path(tmp, "reviewed.json"), []
    def check(name, got, want):
        if got != want: bad.append(f"{name}: {got!r}, not {want!r}")
    def extract(*since):
        r = run(TOOL, morphe, out, *since)
        if r.returncode: sys.exit("extract_catalogue.py failed: " + r.stderr[-1500:])
        cat = json.loads(out.read_text(encoding="utf-8")); return cat, {p["key"]: p for p in cat["preferences"]}

    put(morphe, {**FILES, VALUES + "arrays.xml": arrays("DEFAULT", "IN_APP")})
    cat, rows = extract()
    check("a title keeps its letters", rows["morphe_download_mode"]["title"], "Download mode \u2014 caf\u00e9")
    check("the label at a slider's top", rows["morphe_max_length"]["range"].get("maxLabel"), "No limit")
    check("the label at a slider's bottom", [rows["morphe_max_age"]["range"].get(x) for x in ("minLabel", "maxLabel")], ["Off", None])
    check("a rule kept in a field, and isPatchIncluded()", rows["morphe_shorts_download"].get("availability"),
          '(true && true && (S("morphe_download_mode") === "EXTERNAL" || S("morphe_download_mode") === "IN_APP"))')
    check("a version check given a name first", "V(21,23)" in (rows["morphe_cast_clean"].get("when") or ""), True)
    check("a row without a version check", rows["morphe_shorts_download"].get("when"), None)

    # reviewed with two choices; Morphe adds a third
    reviewed.write_text(json.dumps(cat), encoding="utf-8")
    cat["newSince"] = {"source": cat["source"], "keys": [], "values": {}, "reviewed": ["morphe_download_mode"]}
    out.write_text(json.dumps(cat), encoding="utf-8")
    put(morphe, {VALUES + "arrays.xml": arrays("DEFAULT", "IN_APP", "EXPORT")})
    for time in ("the release that adds it", "the next extraction"):
        check("a choice added after the review is New, " + time, extract(reviewed)[0]["newSince"]["values"], {"morphe_download_mode": ["EXPORT"]})
    # approved since: gone from New, and not back with an older baseline
    cat = json.loads(out.read_text(encoding="utf-8")); cat["newSince"]["values"] = {}
    out.write_text(json.dumps(cat), encoding="utf-8")
    check("an approved choice stays approved", extract(reviewed)[0]["newSince"]["values"], {})

    # a run that stops while it writes
    before = out.read_bytes()
    stop = ("import runpy, sys, pathlib; w = pathlib.Path.write_text\n"
            "def half(self, text, *a, **k): w(self, text[:99], *a, **k); raise OSError('disk full')\n"
            "pathlib.Path.write_text = half; sys.argv = sys.argv[1:]; runpy.run_path(sys.argv[0], run_name='__main__')")
    r = run(TOOL, morphe, out, reviewed, code=stop)
    check("the run that stops says so", "disk full" in r.stderr, True)
    check("a run that stops while writing leaves the old catalogue", out.read_bytes() == before, True)

if bad: sys.exit("extract_catalogue.py:\n- " + "\n- ".join(bad))
print("extract_catalogue.py: self-test passed")
