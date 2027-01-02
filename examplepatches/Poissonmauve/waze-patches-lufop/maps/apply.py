"""Adds Radarbot, Lufop and the alerts of our Waze to a checkout of v1rtu0s/morphe-googlemaps-blitzer (argument: its folder).

Copies our Java files next to that project's, and changes its lines listed in EDITS. Each of them must be found
exactly as many times as expected: otherwise nothing is written, the missing ones are named, and the exit code is 1,
so an incomplete Google Maps is never published.
"""
import os, pathlib, re, sys

here = pathlib.Path(__file__).parent
up = pathlib.Path(sys.argv[1])
app = up / "extensions/extension/src/main/java/org/ungoogled/ui"
tests = up / "extensions/extension/src/test/java/org/ungoogled/ui"

CAMERAS, BLITZER, SETTINGS = "MobileSpeedCameras.java", "BlitzerApiClient.java", "CustomizationActivity.java"

# file, what it is for, the project's line (regular expression), ours
EDITS = [
    (BLITZER, "cameras: ours join the others, wherever Maps asks for them",
     r"^    static (List<MobileSpeedCameras\.MobileCamera>) withLiveExternalSources\(\n",
     r"""    static \1 withLiveExternalSources(
            \1 base, double refLat, double refLng) {
        return MoreCameras.addTo(withTheirSources(base, refLat, refLng), refLat, refLng);
    }

    private static \1 withTheirSources(
"""),
    (BLITZER, "Blitzer.de: not asked in the countries of exceptions.txt",
     r"^    private static AtudoParseResult requestAndParseBox\(double lat1, double lng1, double lat2, double lng2,[^{]*\{\n",
     r"\g<0>        if (NoWarnZones.contains((lat1 + lat2) / 2, (lng1 + lng2) / 2)) return null;\n"),

    (CAMERAS, "cameras: fixed ones too, whatever Blitzer.de is asked for",
     r"cam\.kind == KIND_FIXED_SPEED && \(MOBILE_ONLY \|\| SOURCE_MODE < SOURCE_BLITZER_ALL\)\)",
     "cam.kind == KIND_FIXED_SPEED && (MOBILE_ONLY || SOURCE_MODE < SOURCE_BLITZER_ALL && !MoreCameras.ours(cam)))"),
    (CAMERAS, "map: redrawn on the road even without a Blitzer.de camera",
     r"\(MAP \|\| WATCHER\) && !BlitzerApiClient\.cached\.isEmpty\(\)", "(MAP || WATCHER)"),
    (CAMERAS, "free driving: our cameras count when it chooses how often to look at the position",
     r"boolean near = speedMs >= 22\.0f \|\| BlitzerApiClient\.cached\.isEmpty\(\);\n( *)if \(!near\) \{\n( *)"
     r"List<MobileCamera> snap = BlitzerApiClient\.cached;",
     r"boolean near = speedMs >= 22.0f || BlitzerApiClient.cached.isEmpty();\n\1if (!near) {\n\2"
     r"List<MobileCamera> snap = BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, lat, lng);"),
    (CAMERAS, "words: what one of ours is",
     r"^    static String label\(MobileCamera cam\) \{\n", r"\g<0>        if (MoreCameras.ours(cam)) return MoreCameras.label(cam);\n"),
    (CAMERAS, "words: under it",
     r"^    static String subtitle\(MobileCamera cam, long nowMs\) \{\n",
     r"\g<0>        if (MoreCameras.ours(cam)) return MoreCameras.name(cam);\n"),

    (CAMERAS, "alert on a route: only for the driver's direction",
     r"^( *)if \(directDist > camWarnReachM \+ 260\.0\) continue;\n", r"\g<0>\1if (!MoreCameras.facing(cam, drivenHeading)) continue;\n"),
    (CAMERAS, "alert without a route: only for the driver's direction",
     r"^( *)if \(!drivingNow && directD > 250\.0\) continue;\n", r"\g<0>\1if (!MoreCameras.facing(cam, drivenHeading)) continue;\n"),
    (CAMERAS, "alert on a route: the first beep",
     r"^( *)Chime\.mobileCamera\(\);\n( *)MobileCameraOverlay\.triggerRedFlash\(\);\n", r"\g<0>\1OverLimit.started(bestCam, bestAlertDistM, false);\n"),
    (CAMERAS, "alert on a route: beeps over the limit until it is passed",
     r"^( *)MobileCameraOverlay\.showOrUpdateNavAlert\(cam, displayDist, onRoute, false\);\n",
     r"\g<0>\1if (approaching) OverLimit.tick(cam, displayDist, speedMs, false);\n"),
    (CAMERAS, "alert without a route: the first beep",
     r"^( *)Chime\.mobileCamera\(true\);\n( *)boolean aaPosted = false;\n", r"\1Chime.mobileCamera(true);\n\1OverLimit.started(bestCam, bestDistM, true);\n\2boolean aaPosted = false;\n"),
    (CAMERAS, "alert without a route: beeps over the limit until it is passed",
     r"^( *)watcherWakeDistM = curDist;\n", r"\g<0>\1OverLimit.tickAhead(curWake, curDist, speedMs, lat, lng, headingDeg);\n"),
    (CAMERAS, "alert without a route: it lasts while the camera is ahead, not 24 seconds",
     r"\(SystemClock\.elapsedRealtime\(\) - watcherWakeElapsed\) < 24_000L;",
     "(SystemClock.elapsedRealtime() - Math.max(watcherWakeElapsed, OverLimit.aheadAt)) < 24_000L;"),
    (CAMERAS, "alert without a route: a position every second, as on a route",
     r"^( *)if \(navigating\) return LISTEN_NAV;\n",
     r"\g<0>\1if (WATCHER && !watcherSleeping && hasFreshWatcherWake()) return LISTEN_NAV;\n"),
    (CAMERAS, "alert without a route: that pace taken up when it starts, dropped when it ends",
     r"^( *)MobileCamera curWake = activeWatcherWakeCam\(\);\n",
     r"\g<0>\1if ((curWake != null) != (listenMode == LISTEN_NAV)) listen();\n"),
    ("MobileCameraOverlay.java", "alert card: ours, large, in place of theirs",
     r"^( *)float inset = 4\.0f \* d;\n( *)cardRect\.set\(inset, inset \* 0\.5f, w - inset, h - inset \* 1\.25f\);\n",
     r"""\1if (BigAlert.draw(canvas, this, d, cam, liveDistM, railScaleM, speedMs, !watcherAlertMode, showPassed, dark)) return;
\g<0>"""),
    ("MobileCameraOverlay.java", "alert card: its height, on a route",
     r"\(land \? 74f : 82f\) \* d\)", "BigAlert.height(land) * d)"),
    ("MobileCameraOverlay.java", "alert card: its height, without a route",
     r"\(land \? 74f : 82f\) \* dd\)", "BigAlert.height(land) * dd)"),
    ("MobileCameraOverlay.java", "alert card: on a route in landscape, narrower",
     r"^( *)int maxW = Math\.round\(\(land \? 432f : 404f\) \* d\);\n", r"\1int maxW = Math.round((land ? 300f : 404f) * d);\n"),
    ("MobileCameraOverlay.java", "alert card: on a route in landscape, clear of the directions at the left",
     r"^( *)decor\.addView\(navAlertView, lp\);\n(?=(?:.*\n){2}.*-14f \* d\))", r"\1BigAlert.place(lp, land, d, in[2]);\n\g<0>"),
    ("MobileCameraOverlay.java", "alert card: the same when the phone is turned",
     r"^( *)navAlertView\.setLayoutParams\(lp\);\n(?=(?: *\}\n)+ *try \{ decor)", r"\1BigAlert.place(lp, land, d, in[2]);\n\g<0>"),
    ("MobileWatcherService.java", "alert notification: in French, and no long number, which Android hides from other apps",
     r"String bodyText = body\.toString\(\);", "String bodyText = AlertCard.body(cam, distM, reason);"),
    ("MobileWatcherService.java", "alert notification: in French, its button",
     r'I18n\.tr\("Dismiss", "Verwerfen"\)', 'AlertCard.text("Dismiss", "Verwerfen", "Fermer")'),
    ("MobileCameraOverlay.java", "alert card: no second, smaller distance at the left, which touched Maps' buttons",
     r"^( *)try \{ decor\.bringChildToFront\(navRailView\); \} catch \(Throwable ignored\) \{\}\n",
     r"\1navRailView.setVisibility(View.GONE);\n"),
    ("MobileCameraOverlay.java", "alert card: the frame round the screen is not Maps' own",
     r"^( *)static boolean isOurOverlayView\(View v\) \{\n", r"\g<0>        if (BigAlert.isFrame(v)) return true;\n"),
    ("Chime.java", "sound: our beeps instead of the double beep, the first of the choices",
     r"^    static void mobileCamera\(boolean forceAudio\) \{\n( *)int sound = MobileSpeedCameras\.MOBILE_SOUND;\n",
     r"""    static void beeps(int times, boolean forceAudio) {
        play(new float[]{times}, 0, 0, SOUND_BLITZER_BEEP, forceAudio);
    }

\g<0>\1if (sound == SOUND_BLITZER_BEEP) {
\1    beeps(3, forceAudio);
\1    return;
\1}
"""),
    ("Chime.java", "sound: our beeps, and a lead for headsets at rest",
     r"^( *)short\[\] pcm = mode == MODE_BELL\n( *)\? synthBell\(notes, noteMs, gapMs\)\n( *): synthMobileSound\(mode\);\n",
     r"""\1short[] pcm = Loud.lead(mode == MODE_BELL
\2? synthBell(notes, noteMs, gapMs)
\3: mode == SOUND_BLITZER_BEEP ? Loud.beeps(notes == null ? 3 : (int) notes[0]) : synthMobileSound(mode));
"""),
    ("Chime.java", "sound: the music stays low between two beeps",
     r"^( *)try \{ am\.abandonAudioFocusRequest\(focus\); \} catch \(Throwable ignored\) \{\}\n",
     r"\1if (mode != MODE_BELL) Loud.hold();\n\g<0>"),
    ("MobileWatcherService.java", "alert notification: the distance first",
     r"^( *)String senderTitle = !speedNum\.isEmpty\(\)\n.*\n.*;\n", r"\1String senderTitle = AlertCard.title(cam, distM);\n"),
    ("MobileCameraOverlay.java", "alert notification: its permission, when Watcher is switched on",
     r"^( *)MobileSpeedCameras\.setWatcher\(ctx, true\);\n", r"\g<0>\1AlertCard.ask(ctx, true);\n"),
    ("MobileCameraOverlay.java", "alert notification: its permission, once, if Watcher was on already",
     r"^( *)foregroundMaps = new WeakReference<>\(a\);\n", r"\g<0>\1AlertCard.ask(a, false);\n"),
    ("MobileWatcherService.java", "alert notification: written again without popping up",
     r"\.setOnlyAlertOnce\(false\)", ".setOnlyAlertOnce(AlertCard.updating)"),
    ("MobileWatcherService.java", "alert notification: written again in place",
     r"^( *)nm\.cancel\(NOTIF_AA_ALERT_ID\);\n(?= *nm\.notify)", r"\1if (!AlertCard.updating) nm.cancel(NOTIF_AA_ALERT_ID);\n"),
    ("MobileWatcherService.java", "alert notification: the number AlertCard looks for",
     r"^    private static final int NOTIF_AA_ALERT_ID = 41008;\n", r"\g<0>"),
    ("SpeedAlerts.java", "alert: the road's limit when the camera has none",
     r"^    public static void onSpeedometer\(Object speedometer\) \{\n",
     r"""\g<0>        try {
            OverLimit.road(speedometer == null ? 0 : limit(speedometer), speedometer == null || kmh(speedometer));
        } catch (Throwable ignored) {
        }
"""),

    (SETTINGS, "settings: a row for each source, under Data sources",
     r"^( *)body\.addView\(sourceRow\);\n",
     r"""\g<0>
            LinearLayout radarbotRow = rowBase("Radarbot", MoreCameras.radarbotStatus());
            TextView radarbotSub = (TextView) ((LinearLayout) radarbotRow.getChildAt(0)).getChildAt(1);
            radarbotRow.setOnClickListener(v -> {
                MoreCameras.toggleRadarbot(this);
                radarbotSub.setText(MoreCameras.radarbotStatus());
            });
            body.addView(radarbotRow);
            live(() -> radarbotSub.setText(MoreCameras.radarbotStatus()));

            LinearLayout lufopRow = rowBase("Lufop", MoreCameras.lufopStatus());
            TextView lufopSub = (TextView) ((LinearLayout) lufopRow.getChildAt(0)).getChildAt(1);
            lufopRow.setOnClickListener(v -> MoreCameras.askLufop(this));
            body.addView(lufopRow);
            live(() -> lufopSub.setText(MoreCameras.lufopStatus()));

            LinearLayout updateRow = rowBase(MoreCameras.text("Update", "Mise à jour"), MoreCameras.updateStatus());
            TextView updateSub = (TextView) ((LinearLayout) updateRow.getChildAt(0)).getChildAt(1);
            updateRow.setOnClickListener(v -> Updates.open(this));
            body.addView(updateRow);
            live(() -> updateSub.setText(MoreCameras.updateStatus()));
"""),
    (SETTINGS, "settings: the Lufop file chosen there",
     r"^    @Override protected void onResume\(\) \{\n",
     r"""    @Override protected void onActivityResult(int request, int result, android.content.Intent data) {
        super.onActivityResult(request, result, data);
        if (request == MoreCameras.PICK_LUFOP && result == RESULT_OK) MoreCameras.picked(this, data);
    }

\g<0>"""),

    ("/extensions/extension/src/test/java/org/ungoogled/ui/AllTests.java", "tests: ours run with theirs",
     r'^( *)runSuite\("BlitzerApiClientTest", 1\);\n', r'\1MoreCamerasTest.runAll();\n\g<0>'),
    ("/extensions/extension/src/test/java/org/ungoogled/ui/AllTests.java",
     "tests: theirs really ask Blitzer.de once, and a slow answer failed the next ones",
     r"^( *)case 3: TransitAndNavLifecycleTest\.runAll\(\); break;\n",
     r"\1case 3: TransitAndNavLifecycleTest.runAll(); MoreCamerasTest.waitForBlitzer(); break;\n"),
    ("/extensions/extension/src/test/java/org/ungoogled/ui/TestHarness.java",
     "tests: a request of the test before could end in the middle of the clean-up",
     r"^( *)SystemClock\.resetTestClock\(\);\n( *)Looper\.clearMainLooper\(\);\n", r"\1MoreCamerasTest.waitForBlitzer();\n\g<0>"),
    ("/extensions/extension/src/test/java/org/ungoogled/ui/TestHarness.java",
     "tests: theirs wait for the end of a sound, and our first one is longer",
     r"^( *)long deadline = System\.currentTimeMillis\(\) \+ timeoutMs;\n(?=.*\n.*getTestPlayCount)",
     r"\1long deadline = System.currentTimeMillis() + 2 * timeoutMs;\n"),
    ("/scripts/build-v6-bundle.sh", "bundle: a name of its own in Morphe Manager",
     r"'Name: Google Maps \+ Android Auto \+ Live Blitzer\.de'", "'Name: Google Maps + Radarbot + Lufop + Blitzer.de'"),
]


def fail(lines):
    sys.exit("NOT APPLIED\n" + "\n".join("- " + line for line in lines))


# The countries where Blitzer.de is paused, the same file and the same outlines as for Waze.
codes = list(dict.fromkeys(re.findall(r"[A-Z]+", re.sub(r"#.*", "", (here / "../lufop/exceptions.txt").read_text(encoding="utf-8")).upper())))
zones = (here / "../lufop/NoWarnZones.java").read_text(encoding="utf-8")
unknown = [c for c in codes if f'            "{c}",\n' not in zones]
if unknown:
    fail(["exceptions.txt: unknown country code " + c for c in unknown])
for old, new in (("package io.github.forsigh.waze.extension.audioapps.radars;", "package org.ungoogled.ui;"),
                 ("BlitzerSettings.split(COUNTRIES)", 'java.util.Arrays.asList(COUNTRIES.split(" "))'),
                 ("@COUNTRIES@", " ".join(codes)),
                 ("    private NoWarnZones() {\n    }\n",
                  "    private NoWarnZones() {\n    }\n\n    static boolean none() {\n        return polygons.isEmpty();\n    }\n")):
    if zones.count(old) != 1:
        fail(["NoWarnZones.java: " + old.strip().splitlines()[0]])
    zones = zones.replace(old, new)

out, missing = {}, []
for name, what, old, new in EDITS:
    path = up / name[1:] if name[0] == "/" else app / name
    code = out.get(path) or (path.read_text(encoding="utf-8") if path.exists() else "")
    out[path], n = re.subn(old, new, code, flags=re.M)
    if n != 1:
        missing.append(f"{name}: {what} (found {n} times)")
if missing:
    fail(missing)

out[app / "NoWarnZones.java"] = zones
# The Lufop page and the update row, the same files as for Waze.
for name in ("LufopPage.java", "Updates.java"):
    code = (here / "../lufop" / name).read_text(encoding="utf-8")
    for old, new in (("package io.github.forsigh.waze.extension.audioapps.radars;", "package org.ungoogled.ui;"),
                     ("BlitzerSettings.text(", "MoreCameras.text("),
                     ("@VERSION@", os.environ.get("BUNDLE_VERSION", "0")),
                     ("@POINTER@", "https://raw.githubusercontent.com/Poissonmauve/waze-patches-lufop/main/maps/patches-bundle.json")):
        code = code.replace(old, new)
    out[app / name] = code
for file in here.glob("*.java"):
    out[app / file.name] = file.read_text(encoding="utf-8")
out[tests / "MoreCamerasTest.java"] = (here / "test/MoreCamerasTest.java").read_text(encoding="utf-8")
for path, code in out.items():
    path.write_text(code, encoding="utf-8")
print(f"applied: {len(EDITS)} changes, Blitzer.de paused in: " + (" ".join(codes) or "no country"))
