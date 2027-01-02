"""Adds Lufop and Blitzer.de live to a checkout of Forsigh/waze-patches (arguments: its folder, our version).

Copies our Java files next to Forsigh's speed cameras, adds the Morphe row of the Lufop import, and changes the
lines of Forsigh's code listed in EDITS. Each of them must be found exactly once: otherwise nothing is written,
the missing ones are named, and the exit code is 1, so an incomplete Waze is never published.
"""
import pathlib, re, sys

import blitzer

here = pathlib.Path(__file__).parent
up = pathlib.Path(sys.argv[1])
app = up / "extensions/waze/audio-apps/src/main/java/io/github/forsigh/waze/extension/audioapps"
kotlin = up / "patches/src/main/kotlin/io/github/forsigh/waze"
RADARS = "io.github.forsigh.waze.extension.audioapps.radars."
REPO = "https://github.com/Poissonmauve/waze-patches-lufop"

# file (from the extension's code, or from the top with a / first), what it is for, Forsigh's line (regular
# expression), ours
EDITS = [
    ("/patches/build.gradle.kts", "bundle: a name of its own in Morphe Manager",
     r'name = "Forsigh Waze Patches"', 'name = "Forsigh + Lufop + Blitzer.de"'),
    ("/patches/build.gradle.kts", "bundle: what it is",
     r'description = "Morphe patches for Waze\."', 'description = "Forsigh\'s patches for Waze, with Lufop and Blitzer.de cameras."'),
    ("/patches/build.gradle.kts", "bundle: where it comes from",
     r'source = "https://github\.com/Forsigh/waze-patches\.git"', f'source = "{REPO}.git"'),
    ("/patches/build.gradle.kts", "bundle: by whom", r'author = "Forsigh"', 'author = "Forsigh, Poissonmauve"'),

    ("radars/Radars.java", "cameras: Lufop's and Blitzer.de's join Radarbot's",
     r"^( *)rb = new HashMap<>\(rbRows\);\n", r"\g<0>\1BlitzerLive.addTo(rb);\n\1LufopImportActivity.addTo(rb);\n"),
    ("radars/Radars.java", "cameras: Lufop's are enough at start-up",
     r"^( *)if \(any\) rebuild\(\);$", r"\1if (any || LufopImportActivity.hasPoints()) rebuild();"),
    ("radars/Radars.java", "cameras: redrawn when ours change, and one at a time: the older of two could finish last and take a country out",
     r"private static void rebuild\(\)", "static synchronized void rebuild()"),
    ("radars/Radars.java", "Blitzer.de: refreshed on the road",
     r"^( *)countryCheckAt = now;\n", r"\g<0>\1BlitzerLive.onFix(fix);\n"),
    ("radars/Radars.java", "Blitzer.de: first position before the satellites are found",
     r"^( *)lm\.requestLocationUpdates\(p, 1000, 0, l, Looper\.getMainLooper\(\)\);\n",
     r"\g<0>\1BlitzerLive.begin(lm);\n"),
    ("settings/ForsighSettingsActivity.java", "settings: a row for each source in Forsigh Patches -> Alerts",
     r'^( *)(list\.addView\(|addRow\("alerts", )unitsRow\(\)\);\n',
     r"\g<0>" + "".join(rf'\1\2linkRow("{title}", {RADARS}{summary}, {RADARS}{opener}(this)));\n' for title, summary, opener in (
         ("Radarbot", "SourceRows.radarbot()", "SourceRows.radarbotOpener"),
         ("Lufop", "SourceRows.lufop()", "SourceRows.lufopOpener"),
         ("Blitzer.de", "BlitzerSettings.summary()", "BlitzerSettings.opener"),
         ("Mise à jour / Update", "SourceRows.update()", "SourceRows.updateOpener")))),
    ("radars/Radars.java", "settings: the rows count the cameras", r"private static int\[\]\[\] cams =", "static volatile int[][] cams ="),
    ("settings/ForsighSettingsActivity.java", "settings: problems are reported here, not to Forsigh",
     r'"https://github\.com/Forsigh/waze-patches/issues"', f'"{REPO}/issues"'),

    ("radars/Radars.java", "alert: the road's limit when the camera has none",
     r"private static void show\(int\[\] cam, (int distance, float speedMs, int warn, boolean fresh\) \{\n)",
     r"private static void show(int[] found, \1        int[] cam = RadarExtras.withLimit(found);\n"),
    ("radars/Radars.java", "alert: the camera shown stays the same one",
     r"shownCam = cam;", "shownCam = found;"),
    ("radars/Radars.java", "alert: the title of a camera without a limit",
     r"Texts\.cameraTitle\(typeOf\(cam\), cam\[2\]\)", "Texts.cameraTitle(typeOf(cam), RadarExtras.ownLimit(cam))"),
    ("radars/Radars.java", "alert: the source in the log",
     r'"alert: " \+ title\(cam\) \+ " type="', '"alert: " + title(cam) + " (" + RadarExtras.name(cam) + ") type="'),
    ("radars/Radars.java", "card: the source, under the title (large card)",
     r"String sourceText = Texts\.sourceRadarbot\(\);",
     "String sourceText = RadarExtras.source(cam, Texts.sourceRadarbot());"),
    ("radars/Radars.java", "card: ours instead of the small one", r"^( *)drawCompact\(c\);",
     r"\1AlertCard.draw(c, this, cam, distance, speed, warn);"),
    ("radars/Radars.java", "card: its size", r"COMPACT_W = 176, COMPACT_H = 124;",
     "COMPACT_W = AlertCard.WIDTH, COMPACT_H = AlertCard.HEIGHT;"),
    ("radars/Radars.java", "card: a frame around the screen",
     r"^( *removeCallbacks\(flashTick\);\n            \}\n)( *)invalidate\(\);\n",
     r"\1\2AlertCard.frame(this, flashing, flashWhite);\n\2invalidate();\n"),
    ("radars/Radars.java", "card: the frame flashes over the limit", r"^( *)flashWhite = !flashWhite;\n",
     r"\g<0>\1AlertCard.frame(Card.this, true, flashWhite);\n"),
    ("radars/Radars.java", "card: the frame goes with it", r"^( *)super\.onDetachedFromWindow\(\);\n",
     r"\1AlertCard.unframe();\n\g<0>"),

    ("radars/Radars.java", "alert: our beeps instead of Forsigh's (to the end of the method)",
     r'(\(lastRouteMode \? "on the route" : "free driving"\)\);\n)[\s\S]*?^    \}\n',
     r"\1        }\n        AlertSound.onFix(cam, distance, Math.round(speedMs * 3.6f), fresh);\n    }\n"),
    ("drive/DriveConfig.java", "alert: three beeps close to a camera, unless the driver switches them off",
     r"if \(CAM_BEEP\.equals\(key\)\)", 'if (CAM_BEEP.equals(key) || "drv_cam_always".equals(key))'),
    ("drive/Sound.java", "sound: higher, above the wind in a helmet (first note)", r"n1, 1050\.0, sr, 0\.85", "n1, 2000.0, sr, 0.9"),
    ("drive/Sound.java", "sound: higher, above the wind in a helmet (second note)", r"n2, 1400\.0, sr, 0\.85", "n2, 2600.0, sr, 0.9"),
    ("drive/Sound.java", "sound: the music is lowered, unless the driver switches that off",
     r"return DriveConfig\.on\(DriveConfig\.DUCK\) && DriveConfig\.on\(DriveConfig\.DUCK_PREFIX \+ category\);",
     "return ducks(category);"),
    ("drive/Sound.java", "sound: the music stays low between two beeps, up to 3 s apart",
     r"FOCUS_HOLD_MS = 1500;", "FOCUS_HOLD_MS = 3500;"),
    ("drive/Sound.java", "sound: a Bluetooth headset is woken first", r"playPcm\(context, pcm, duck, car\);",
     f"playPcm(context, {RADARS}AlertSound.wake(pcm), duck, car);"),

    # Forsigh keeps one sign per grid cell: two at a cell's edge overlap while others with room are hidden.
    ("radars/MapIcons.java", "map: a real distance between two signs",
     r"java\.util\.HashSet<Long> taken = new java\.util\.HashSet<>\(\);", "List<int[]> taken = new ArrayList<>();"),
    ("radars/MapIcons.java", "map: which distance", r"double cell = box\[4\] / SPACING_DIV;", "double cell = box[4] / 20;"),
    ("radars/MapIcons.java", "map: no sign too close to another",
     r"^( *)if \(!taken\.add\(spotOf\(cam\[0\] / 1e6, cam\[1\] / 1e6, cell\)\)\) continue;\n",
     r"\1if (RadarExtras.crowded(cam, taken, cell)) continue;\n\1taken.add(cam);\n"),
    ("radars/MapIcons.java", "map: live cameras first, and more than the 800 nearest looked at",
     r"for \(int\[\] cam : (Radars\.inBox\([^;{]*?), CAP \* 4\)\) \{",
     r"for (int[] cam : RadarExtras.liveFirst(\1, CAP * 40))) {"),
    ("radars/MapIcons.java", "map: live cameras are never hidden",
     r"!WazeCameras\.missingInWaze\(cam\)", "!RadarExtras.onMap(cam)"),
    ("radars/MapIcons.java", "map: red-light cameras are told apart",
     r"badge\(cam\[2\]\)", "badge(RadarExtras.sign(cam))"),
    ("radars/MapIcons.java", "map: their sign keeps the limit",
     r"int label = limitKmh > 0 \? Texts\.speed\(limitKmh\) : 0;",
     "boolean light = limitKmh >= RadarExtras.LIGHT;\n            int limit = limitKmh % RadarExtras.LIGHT;\n"
     "            int label = limit > 0 ? Texts.speed(limit) : 0;"),
    ("radars/MapIcons.java", "map: their sign is another picture",
     r"int key = label \* 1000 \+ Math\.round\(density \* 100\);",
     "int key = (light ? -1 : 1) * (label * 1000 + Math.round(density * 100));"),
    ("radars/MapIcons.java", "map: a traffic light on their sign",
     r"b = drawBadge\(context, label\);", "b = drawBadge(context, label);\n                if (light) RadarExtras.drawLight(b);"),
    ("radars/MapIcons.java", "map: the source of a tapped sign",
     r"Texts\.mapIconSource\(\)", "RadarExtras.source(cam, Texts.mapIconSource())"),
]

# The same for code that differs between the Forsigh versions of our two channels: the first way whose lines are all
# there is used. A way goes once no channel needs it any more.
WAYS = [
    [  # after 0.30.81
        ("settings/ForsighSettingsActivity.java", "settings: the beeps close to a camera are shown as on",
         r"DriveConfig\.CAM_ALWAYS, false, false\)", "DriveConfig.CAM_ALWAYS, true, false)"),
    ],
    [],  # up to 0.30.81
]


def fail(lines):
    sys.exit("NOT APPLIED\n" + "\n".join("- " + line for line in lines))


# The countries of exceptions.txt: codes separated by anything, # starts a comment.
text = re.sub(r"#.*", "", (here / "exceptions.txt").read_text(encoding="utf-8"))
codes = list(dict.fromkeys(re.findall(r"[A-Z]+", text.upper())))
zones = (here / "NoWarnZones.java").read_text(encoding="utf-8")
unknown = [c for c in codes if f'            "{c}",\n' not in zones]
if unknown:
    fail(["exceptions.txt: unknown country code " + c for c in unknown])
request = blitzer.read()
fill = {"COUNTRIES": " ".join(codes)}
for key in ("api", "agent", "referer"):
    if not re.fullmatch(blitzer.VALID[key], request.get(key, "")):
        fail(["blitzer.txt: unexpected " + key])
    fill[key.upper()] = request[key]

version = sys.argv[2] if len(sys.argv) > 2 else "0"
fill["VERSION"] = version
fill["POINTER"] = ("https://raw.githubusercontent.com/Poissonmauve/waze-patches-lufop/"
                   + ("dev" if version.endswith("-dev") else "main") + "/patches-bundle.json")
if len(sys.argv) > 2:
    EDITS += [
        ("/gradle.properties", "bundle: our version", r"^version *=.*", "version = " + version),
        ("/patches/src/main/kotlin/io/github/forsigh/waze/Version.kt", "Waze: both versions in its settings",
         r'VALUE = "([^"]+)"', rf'VALUE = "{version} · Forsigh \1"'),
    ]

def fits(way):
    return all((app / name).exists() and len(re.findall(old, (app / name).read_text(encoding="utf-8"), re.M)) == 1
               for name, _, old, _ in way)


EDITS += next((way for way in WAYS if fits(way)))
out, missing = {}, []
for name, what, old, new in EDITS:
    path = up / name[1:] if name[0] == "/" else app / name
    code = out.get(path) or (path.read_text(encoding="utf-8") if path.exists() else "")
    out[path], n = re.subn(old, new, code, flags=re.M)
    if n != 1:
        missing.append(f"{name}: {what} (found {n} times)")

# The Morphe row works on the same Waze versions as Forsigh's speed cameras.
radarbot = kotlin / "RadarbotPatch.kt"
compat = re.search(r"compatibleWith\((\w+)\)", radarbot.read_text(encoding="utf-8") if radarbot.exists() else "")
if not compat:
    missing.append("RadarbotPatch.kt: compatibleWith(...)")
if missing:
    fail(missing)
out[kotlin / "LufopPatch.kt"] = (here / "LufopPatch.kt").read_text(encoding="utf-8").replace(
    "COMPATIBILITY_WAZE_529", compat.group(1))

# Not needed for the rest: map icons on Waze 5.29.5. Forsigh tries the 5.30 class name first, which also exists
# (as another class) on 5.29.5, so the older name is never reached. Try each name against the constructor itself.
icons = app / "radars/MapIcons.java"
for var, ctor, cls, new, old in (
        ("screenCb", "kAs", "cAs", "com.waze.main_screen.l.b.b", "com.waze.main_screen.r.a.b"),
        ("markerOptions", "kBv", "cBv", "com.waze.map.main.cc", "com.waze.design_components.d")):
    block = re.search(r"^([ \t]*)Class<\?> " + var + r" = null;.*?" + ctor + r" = " + cls
                      + r"\.getConstructor\((.*?)\);\n", out[icons], re.M | re.S)
    if not block:
        print("map icons on 5.29.5: " + var + " not found, skipped")
        continue
    pad, args = block.group(1), block.group(2).replace(var, "Class.forName(name)")
    out[icons] = out[icons][:block.start()] + (
        f'{pad}{ctor} = null;\n'
        f'{pad}for (String name : new String[] {{"{new}", "{old}"}}) {{\n'
        f'{pad}    try {{\n'
        f'{pad}        {ctor} = {cls}.getConstructor({args});\n'
        f'{pad}        break;\n'
        f'{pad}    }} catch (ClassNotFoundException | NoSuchMethodException ignored) {{\n'
        f'{pad}    }}\n'
        f'{pad}}}\n'
        f'{pad}if ({ctor} == null) throw new NoSuchMethodException("{ctor}");\n') + out[icons][block.end():]

for file in here.glob("*.java"):
    out[app / "radars" / file.name] = re.sub("@([A-Z]+)@", lambda m: fill[m.group(1)], file.read_text(encoding="utf-8"))
for path, code in out.items():
    path.write_text(code, encoding="utf-8")
print(f"applied: {len(EDITS)} changes, Blitzer.de paused in: " + (fill["COUNTRIES"] or "no country"))
