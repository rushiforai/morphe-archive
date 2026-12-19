#!/usr/bin/env python3
"""Import tracker code signatures into patches/src/main/resources/trackers/signatures.tsv.

Source: the Exodus Privacy signature list as bundled in TrackerControl
(res/values/arrays.xml, parallel string-arrays "trackers" and "tname"), GPLv3.

Columns of the output: name, signature (class-name prefix), remove (yes/no).
Trackers named in REMOVE_NAMES get remove=yes; the rest are detected and reported only. Signatures starting with "." match anywhere in a class name.

Usage: import_tracker_signatures.py <tracker-control>/app/src/main/res/values/arrays.xml [out.tsv]
"""
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

# Trackers whose manifest components are removed: analytics, attribution, crash reporting,
# advertising and location data brokers. SDKs an app may need to work (login, share, maps,
# push, payments, consent, support chat, video players) are only reported.
REMOVE_NAMES = {
    # attribution
    "Adjust", "AppsFlyer", "Kochava", "Singular", "Tenjin", "Tune", "Apsalar", "Tapstream",
    "Branch", "Fiksu",
    # analytics
    "Google Firebase Analytics", "Google Analytics", "Google Tag Manager", "Facebook Analytics",
    "Amplitude", "MixPanel", "Segment", "Flurry", "AppMetrica", "ComScore",
    "Adobe Experience Cloud", "Omniture", "Demdex", "Appdynamics", "Dynatrace", "New Relic",
    "Heap", "mParticle", "Snowplow", "Localytics", "CleverTap", "MoEngage",
    "Braze (formerly Appboy)", "Optimizely", "Apptimize", "Taplytics", "UXCam", "fullstory",
    "SmartLook", "AppSee", "Quantcast", "Nielsen", "Chartbeat", "Countly", "Matomo (Piwik)",
    "Sensors Analytics", "Umeng Analytics", "ATInternet", "Webtrekk", "Tealium",
    "Microsoft Visual Studio App Center Analytics", "Kissmetrics", "Keen", "LeanPlum", "Swrve",
    "Upsight", "Baidu Mobile Stat", "Tencent MTA", "Tencent Stats", "TalkingData",
    "GameAnalytics", "deltaDNA", "Amazon Analytics (Amazon insights)", "Treasure Data", "Pyze",
    "Woopra",
    # crash reporting
    "Google CrashLytics", "Sentry", "Bugsnag", "Instabug", "HockeyApp",
    "Microsoft Visual Studio App Center Crashes", "Bugly",
    "Apteligent by VMWare (formerly Crittercism)", "Raygun", "Splunk MINT", "Bugsee", "BugSense",
    "Rollbar",
    # advertising
    "Google AdMob", "Facebook Ads", "Facebook Audience", "AppLovin (MAX and SparkLabs)",
    "Unity3d Ads", "ironSource", "Vungle", "ChartBoost", "Inmobi", "Twitter MoPub", "Criteo",
    "Amazon Advertisement", "AdColony", "Startapp", "Pangle", "Mintegral",
    "IAB Open Measurement", "Moat", "Integral Ad Science", "Smaato", "Yandex Ad", "myTarget",
    "Tapjoy", "Fyber", "Appnext", "Taboola", "OutBrain", "Prebid Mobile", "PubMatic",
    "Verizon Ads", "Ogury Presage", "Appodeal", "Appodeal Stack", "Smart", "Adform", "AppNexus",
    # not in Exodus, see EXTRA_SIGNATURES
    "E-goi Tracker",
    # location data brokers
    "Cuebiq", "X-Mode", "Huq Sourcekit", "OneAudience", "Teemo",
}

# Signatures added to the imported list. Matching stops at name boundaries (so that
# "com.inmobi" does not match the unrelated com.inmobile SDK); these cover Exodus prefixes
# that relied on matching part of a word.
EXTRA_SIGNATURES = [
    ("Google CrashLytics", "com.google.firebase.crashlytics."),  # Exodus: "com.google.firebase.crash"
    # Not in Exodus: E-goi's event tracker (Portuguese marketing automation). Only the
    # tracker package; E-goi's push library delivers notifications.
    ("E-goi Tracker", "com.egoi.egtracker."),
]

DEFAULT_OUT = Path(__file__).resolve().parent.parent / "patches/src/main/resources/trackers/signatures.tsv"


def main():
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    arrays = {a.get("name"): [i.text or "" for i in a] for a in ET.parse(sys.argv[1]).getroot()}
    out = Path(sys.argv[2]) if len(sys.argv) > 2 else DEFAULT_OUT

    rows = []
    for sig, name in zip(arrays["trackers"], arrays["tname"]):
        name = name.lstrip("°²µ?").strip()  # markers ClassyShark3xodus puts in front of some names
        sig = sig.strip()
        if not sig:
            continue
        rows.append((name, sig, "yes" if name in REMOVE_NAMES else "no"))

    for name, sig in EXTRA_SIGNATURES:
        rows.append((name, sig, "yes" if name in REMOVE_NAMES else "no"))

    out.parent.mkdir(parents=True, exist_ok=True)
    with out.open("w") as f:
        f.write("# name\tsignature\tremove\n")
        f.write("# Exodus Privacy tracker signatures (via TrackerControl, GPLv3).\n")
        f.write("# remove=yes: manifest components matching the signature are removed.\n")
        for r in rows:
            f.write("\t".join(r) + "\n")
    missing = REMOVE_NAMES - {r[0] for r in rows}
    if missing:
        sys.exit(f"REMOVE_NAMES not in the source list: {sorted(missing)}")
    print(f"wrote {len(rows)} signatures to {out} ({sum(r[2] == 'yes' for r in rows)} marked remove)")


if __name__ == "__main__":
    main()
