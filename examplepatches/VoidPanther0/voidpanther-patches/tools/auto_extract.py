#!/usr/bin/env python3
"""All-in-one APK extraction and multi-category target scanner (stdlib only).

    python tools/auto_extract.py app.apk --out workspace/app/targets.md
    python tools/auto_extract.py app.apkm --app app --out workspace/app/targets.md
    python tools/auto_extract.py --decoded workspace/app/smali_tree --out workspace/app/targets.md

One process does unpack (APK/APKM/XAPK/APKS), apktool decode, architecture detection,
and a 7-surface smali/manifest/resource/native scan, then writes a compact ranked
`targets.md` for @patch-coder. No jadx and no manual grep loops are needed.
"""

from __future__ import annotations

import argparse
import bisect
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile
from dataclasses import dataclass, field
from pathlib import Path
from xml.etree import ElementTree as ET

# --------------------------------------------------------------------------------------
# Rules
# --------------------------------------------------------------------------------------

CATEGORIES = (
    "Ads",
    "Entitlements",
    "Telemetry",
    "UI/Theme",
    "Nags",
    "Privacy",
    "Integrity",
    "Native",
)


@dataclass
class Rule:
    id: str
    category: str
    label: str
    needles: tuple[str, ...]
    pattern: re.Pattern
    weight: int = 10
    hook: str = "stub the deciding method or returnEarly with a safe constant"
    guard: tuple[str, ...] = ()
    server: bool = False
    fake_request: bool = False
    scope: str = "smali"


def _r(
    id: str,
    category: str,
    label: str,
    needles: tuple[str, ...],
    pattern: str,
    *,
    weight: int = 10,
    hook: str = "stub the deciding method or returnEarly with a safe constant",
    guard: tuple[str, ...] = (),
    server: bool = False,
    fake_request: bool = False,
    scope: str = "smali",
) -> Rule:
    return Rule(
        id=id,
        category=category,
        label=label,
        needles=tuple(n.lower() for n in needles),
        pattern=re.compile(pattern, re.IGNORECASE | re.MULTILINE),
        weight=weight,
        hook=hook,
        guard=tuple(g.lower() for g in guard),
        server=server,
        fake_request=fake_request,
        scope=scope,
    )


SMALI_RULES: list[Rule] = [
    # ---------------- 1. Ads ----------------
    _r(
        "ads_gms_core", "Ads", "Google Mobile Ads SDK",
        ("com/google/android/gms/ads",),
        r"Lcom/google/android/gms/ads/[A-Za-z0-9_$/]+;",
        weight=14, hook="gate loadAd/show call sites; returnEarly on the ad request or gate",
    ),
    _r(
        "ads_gms_show", "Ads", "Google Mobile Ads load/show call",
        ("com/google/android/gms/ads", "->loadad", "->show("),
        r"Lcom/google/android/gms/ads/[A-Za-z0-9_$/]+;->(?:loadAd|show|loadAdForOutstream|showAd)[^ \n]*",
        weight=15, hook="remove/skip the ad load or show call at the matched index",
        guard=("com/google/android/gms/ads",),
    ),
    _r(
        "ads_rewarded", "Ads", "Rewarded ad listener",
        ("onyuserearnedreward", "opedreward", "rewarded"),
        r"(?:OnUserEarnedReward(?:Listener)?|->onUserEarnedReward\()[^\n]{0,80}",
        weight=15, hook="auto-grant reward by calling the reward callback or skip the ad gate",
    ),
    _r(
        "ads_interstitial", "Ads", "Interstitial / AppOpen ad",
        ("interstitialad", "appopenad", "interstitials"),
        r"L[^;\n]*(?:InterstitialAd|AppOpenAd|InterstitialAdLoadCallback|AppOpenAdLoadCallback)[^;\n]*;",
        weight=14, hook="stub show/load call; prevent interstitial/app-open scheduling",
    ),
    _r(
        "ads_native", "Ads", "Native / Sponsored ad",
        ("nativead", "adloader", "nativetemplate", "sponsored"),
        r"L[^;\n]*(?:NativeAd|AdLoader|NativeTemplateStyle|NativeAdView)[^;\n]*;|->(?:loadNativeAd|loadAds)\([^\n]*",
        weight=12, hook="skip native ad request or hide sponsored view container",
    ),
    _r(
        "ads_ump", "Ads", "UMP / GDPR consent",
        ("com/google/android/ump", "usermessagingplatform", "consentinformation", "consentform"),
        r"Lcom/google/android/ump/[A-Za-z0-9_$/]+;|->(?:requestConsentInfoUpdate|loadAndShowConsentFormIfRequired|showConsentForm|canRequestAds|getConsentStatus)\b[^\n]*",
        weight=15, hook="skip consent flow or force canRequestAds/consent status to granted",
    ),
    _r(
        "ads_thirdparty", "Ads", "Third-party ad SDK",
        ("applovin", "unity3d/ads", "ironsource", "mintegral", "mbridge", "bytedance/sdk/openadsdk",
         "pangle", "vungle", "startapp", "adcolony", "fyber", "inmobi", "tapjoy", "chartboost",
         "amazon/device/ads"),
        r"L(?:com/applovin|com/unity3d/ads|com/ironsource|com/mbridge/msdk|com/mtg|com/bytedance/sdk/openadsdk|com/vungle|com/startapp|com/adcolony|com/fyber|com/inmobi|com/tapjoy|com/chartboost|com/amazon/device/ads)/[A-Za-z0-9_$/]+;",
        weight=13, hook="find SDK init/load/show boundary and stub it; keep mediation callbacks safe",
    ),
    _r(
        "ads_methods", "Ads", "Ad load/show method",
        ("->loadad", "->showad", "->show("),
        r"->(?:loadAd|showAd|showInterstitial|showRewardedVideo|loadRewardedVideo|loadInterstitial|playAd)\b[^\n]*",
        weight=11, hook="skip the ad call or returnEarly on the enclosing gate",
        guard=("ad", "ads", "applovin", "ironsource", "vungle", "unity3d"),
    ),

    # ---------------- 2. Entitlements & Paywalls ----------------
    _r(
        "ent_boolean_getters", "Entitlements", "Boolean entitlement getter",
        ("ispro", "ispremium", "isvip", "isplay", "issubscribed", "ispaid", "haspurchased"),
        r"(?:->|\s)(?:is(?:Pro|Premium|Vip|Plus|Subscribed|Paid|Purchased)|has(?:Purchased|Premium|Subscription|Pro|ProAccess|Paid|ActiveSubscription)[A-Za-z0-9_]*)\([^)]*\)Z",
        weight=16, hook="returnEarly(true) on the boolean entitlement getter",
    ),
    _r(
        "ent_billing", "Entitlements", "Google Play Billing",
        ("billingclient", "android/billingclient", "querypurchases"),
        r"Lcom/android/billingclient/api/[A-Za-z0-9_$/]+;|->(?:queryPurchasesAsync|queryPurchaseHistoryAsync|acknowledgePurchase|launchBillingFlow)\b[^\n]*",
        weight=14, hook="treat local purchases as entitled or stub billing availability",
    ),
    _r(
        "ent_revenuecat", "Entitlements", "RevenueCat",
        ("revenuecat", "customerinfo", "purchases;"),
        r"Lcom/revenuecat/purchases/[A-Za-z0-9_$/]+;|->(?:getCustomerInfo|hasActiveEntitlement|purchasePackage)\b[^\n]*",
        weight=14, hook="force active entitlement / stub CustomerInfo entitlement lookup",
    ),
    _r(
        "ent_adapty_qonversion", "Entitlements", "Adapty / Qonversion",
        ("adapty", "qonversion"),
        r"L(?:com/adapty|io/qonversion)/[A-Za-z0-9_$/]+;",
        weight=13, hook="stub profile/entitlement accessor to premium",
    ),
    _r(
        "ent_paywall", "Entitlements", "Paywall / upsell activity",
        ("paywall", "upsell", "subscriptionactivity", "purchaseactivity", "premiumactivity"),
        r"L[^;\n]*(?:Paywall|Upsell|SubscriptionActivity|PurchaseActivity|PremiumActivity|ProActivity)[^;\n]*;",
        weight=12, hook="skip paywall launch or returnEarly on the entitlement gate",
    ),
    _r(
        "ent_server", "Entitlements", "Server receipt/entitlement validation",
        ("verifyreceipt", "validatereceipt", "verifypurchase", "validatepurchase", "verifyentitlement", "entitlement/verify"),
        r"->(?:verifyReceipt|validateReceipt|verifyPurchase|validatePurchase|verifyEntitlement|checkEntitlementOnServer)[^ \n]*|L[^;\n]*(?:ReceiptValidator|ServerEntitlement|EntitlementApi)[^;\n]*;",
        weight=15, server=True,
        hook="do NOT client-stub: server verdict must be reproduced by server or root-mount setup; patch local gate only if proven local",
    ),

    # ---------------- 3. Telemetry & Trackers ----------------
    _r(
        "tel_firebase", "Telemetry", "Firebase Analytics/Crashlytics/Performance",
        ("com/google/firebase/analytics", "com/google/firebase/crashlytics", "com/google/firebase/perf"),
        r"Lcom/google/firebase/(?:analytics|crashlytics|perf)/[A-Za-z0-9_$/]+;",
        weight=14, hook="no-op SDK init and log/trace calls; keep consent-free local startup",
    ),
    _r(
        "tel_sentry", "Telemetry", "Sentry crash reporting",
        ("io/sentry", "ingest.sentry.io", "sentry.io", "sentry.init"),
        r"Lio/sentry/[A-Za-z0-9_$/]+;|https://[A-Za-z0-9.@/_-]*sentry\.io[^\s\"']*",
        weight=14, hook="skip Sentry.init or returnEarly on captureException/event send",
    ),
    _r(
        "tel_attribution", "Telemetry", "AppsFlyer / Adjust / Branch",
        ("appsflyer", "com/adjust", "adjust.com", "io/branch", "branch.io"),
        r"L(?:com/appsflyer|com/adjust|io/branch)/[A-Za-z0-9_$/]+;",
        weight=14, hook="disable SDK init/start and event calls",
    ),
    _r(
        "tel_analytics", "Telemetry", "Mixpanel / Amplitude / OneSignal / Segment",
        ("mixpanel", "amplitude", "onesignal", "segment/analytics", "braze", "com/facebook/appevents"),
        r"L(?:com/mixpanel|com/amplitude|com/onesignal|com/segment|com/braze|com/facebook/appevents)/[A-Za-z0-9_$/]+;",
        weight=13, hook="stub init/identify/track calls",
    ),
    _r(
        "tel_track_calls", "Telemetry", "Analytics track/event call",
        ("logevent", "setuserproperty", "captureexception", "recordexception", "trackevent", "track("),
        r"->(?:logEvent|logPurchase|trackEvent|track|setUserProperty|setUserId|captureException|recordException|identify|recordScreen)\b[^\n]*",
        weight=10, hook="returnEarly on the tracker call or remove the call at the matched index",
        guard=("firebase", "sentry", "appsflyer", "adjust", "mixpanel", "amplitude", "onesignal", "analytics", "segment", "braze"),
    ),

    # ---------------- 4. UI / Theme / Visuals ----------------
    _r(
        "ui_flag_secure", "UI/Theme", "FLAG_SECURE screenshot/recording block",
        ("flag_secure", "0x2000", "setflags", "addflags"),
        r"FLAG_SECURE|const/(?:4|16)\s+[vp]\d+,\s*0x2000\b|->(?:setFlags|addFlags)\([^\n]*0x2000",
        weight=15, hook="clear the 0x2000 FLAG_SECURE bit or force addFlags/setFlags mask without it",
    ),
    _r(
        "ui_refresh_rate", "UI/Theme", "Refresh-rate / display mode lock",
        ("setframerate", "preferreddisplaymodeid", "preferredrefreshrate"),
        r"Landroid/view/Surface;->setFrameRate[^\n]*|preferredDisplayModeId|preferredRefreshRate|Landroid/view/Display\$Mode;",
        weight=12, hook="set highest display mode/refresh rate or remove the caller cap",
    ),
    _r(
        "ui_watermark", "UI/Theme", "Watermark / capture overlay text",
        ("watermark", "screen capture", "protected content", "sample"),
        r"const-string(?:/jumbo)?\s+[vp]\d+,\s*\"[^\"]*(?:watermark|screen capture|protected content|sample)[^\"]*\"",
        weight=12, hook="remove or replace the watermark string / hide overlay view",
    ),
    _r(
        "ui_promo_clutter", "UI/Theme", "Promo / upsell / tab clutter",
        ("promo", "upsell", "premium_tab", "upgrade_banner", "no_ads"),
        r"L[^;\n]*(?:Promo|Upsell|PremiumTab|UpgradeBanner|AdFreeBanner)[^;\n]*;|const-string(?:/jumbo)?\s+[vp]\d+,\s*\"[^\"]*(?:promo|upgrade now|remove ads|go premium)[^\"]*\"",
        weight=10, hook="hide promo container or suppress banner visibility",
    ),

    # ---------------- 5. Nags, Popups & Friction ----------------
    _r(
        "nag_review", "Nags", "In-app review / rate dialog",
        ("reviewmanager", "requestreviewflow", "launchreviewflow", "rateus", "ratedialog"),
        r"L[^;\n]*(?:ReviewManager|InAppReview|RateUs|RateDialog)[^;\n]*;|->(?:requestReviewFlow|launchReviewFlow)\b[^\n]*",
        weight=15, hook="skip review flow launch / returnEarly on rate-dialog gate",
    ),
    _r(
        "nag_update", "Nags", "Forced update check",
        ("appupdatemanager", "forceupdate", "getappupdateinfo", "startupdateflow", "updateavailable"),
        r"L[^;\n]*(?:AppUpdateManager|ForceUpdate|UpdateAvailable)[^;\n]*;|->(?:getAppUpdateInfo|startUpdateFlow|startImmediateUpdateFlow)\b[^\n]*",
        weight=15, hook="returnEarly on forced-update gate or suppress update dialog launch",
    ),
    _r(
        "nag_splash", "Nags", "Splash screen delay",
        ("splash", "->postdelayed"),
        r"L[^;\n]*Splash[^;\n]*;|->postDelayed\([^\n]*",
        weight=12, hook="remove splash postDelayed handoff or skip SplashActivity",
        guard=("splash",),
    ),
    _r(
        "nag_onboarding_login", "Nags", "Onboarding / login friction",
        ("onboarding", "tutorial", "walkthrough", "loginactivity", "registeractivity", "signupactivity"),
        r"L[^;\n]*(?:Onboarding|Tutorial|Walkthrough|LoginActivity|RegisterActivity|SignUpActivity)[^;\n]*;",
        weight=11, hook="skip onboarding flow or bypass guest/login gate only where local",
    ),

    # ---------------- 6. Privacy & Hardening ----------------
    _r(
        "privacy_tracking_params", "Privacy", "Tracking URL query params",
        ("utm_", "fbclid", "gclid", "campaign="),
        r"const-string(?:/jumbo)?\s+[vp]\d+,\s*\"[^\"]*(?:utm_|fbclid|gclid|campaign=)[^\"]*\"|[?&](?:utm_[a-z]+|fbclid|gclid)=[^\s\"']*",
        weight=11, hook="strip tracking query params before network request",
    ),
    _r(
        "privacy_vpn", "Privacy", "VPN detection",
        ("transport_vpn", "vpnservice", "isvpnactive", "isvpnenabled", "isvpnconnected"),
        r"->isVpn(?:Active|Enabled|Connected|Running)\b[^\n]*|TRANSPORT_VPN|Landroid/net/VpnService;",
        weight=13, hook="returnEarly(false) on local VPN detection gate",
    ),
    _r(
        "privacy_root_emulator", "Privacy", "Root / emulator detection",
        ("/system/xbin/su", "/system/bin/su", "rootbeer", "isrooted", "ro.debuggable",
         "isemulator", "goldfish", "generic_x86", "qemu"),
        r"const-string(?:/jumbo)?\s+[vp]\d+,\s*\"(?:/system/(?:xbin|bin)/su|ro\.debuggable|ro\.secure|goldfish|qemu|generic_x86[^\"]*)\"|->(?:isRooted|isDeviceRooted|isEmulator|checkRoot|detectRoot|isRootAvailable)\b[^\n]*|Lcom/scottyab/rootbeer/[A-Za-z0-9_$/]+;",
        weight=14, hook="returnEarly(false) on local root/emulator check; keep server-sent flags in mind",
    ),
    _r(
        "privacy_play_services", "Privacy", "GMS / microG availability",
        ("isgoogleplayservicesavailable", "googleapiavailability", "com/google/android/gms/common/"),
        r"Lcom/google/android/gms/common/[A-Za-z0-9_$/]+;|->isGooglePlayServicesAvailable\b[^\n]*",
        weight=11, hook="returnEarly(0) on availability check or remap GMS vendor/package",
    ),
    _r(
        "privacy_screenshot_observer", "Privacy", "Screenshot/capture listener",
        ("contentsobserver", "fileobserver", "onclipboardchanged", "screenshot"),
        r"->(?:onClipboardChanged|onPrimaryClipChanged|onChange|onEvent)\b[^\n]*",
        weight=9, hook="stub observer callback only after confirming it is a capture watcher",
        guard=("screenshot", "capture", "clipboard", "contentsobserver"),
    ),

    # ---------------- 7. Re-signing & Integrity ----------------
    _r(
        "int_signature", "Integrity", "APK signature/certificate check",
        ("get_signatures", "get_signing_certificates", "getsigatures", "getpackageinfo",
         "packageparser$signingdetails", "signinginfo"),
        r"GET_SIGNATURES|GET_SIGNING_CERTIFICATES|Landroid/content/pm/Signature;|->getSigningCertificateHistory\b[^\n]*",
        weight=15, hook="return original digest / patch local cert comparison; verify client-side first",
    ),
    _r(
        "int_cert_hash", "Integrity", "Certificate digest comparison",
        ("messageDigest", "sha-1", "sha-256", "signtur", "signature"),
        r"Landroid/content/pm/PackageParser\$SigningDetails;|->(?:getPackageInfo|getPackageArchiveInfo)\([^\n]*|MessageDigest;->getInstance\([^\n]*(?:SHA-1|SHA-256)[^\n]*",
        weight=12, hook="stub local digest/comparison after verifying it is not a server verdict",
        guard=("signature", "GET_SIGNATURES", "GET_SIGNING_CERTIFICATES", "signingInfo", "sha-1", "sha-256", "signature"),
    ),
    _r(
        "int_licensing", "Integrity", "LVL / ILicensingService",
        ("ilicensingservice", "licensechecker", "checklicense", "android/vending/licensing"),
        r"Lcom/android/vending/licensing/[A-Za-z0-9_$/]+;|->(?:checkLicense|verifyLicense|allowAccess)\b[^\n]*",
        weight=15, hook="returnEarly(allow) on local LVL check",
    ),
    _r(
        "int_pairip", "Integrity", "PairIP license/VM guard",
        ("com/pairip", "pairip"),
        r"Lcom/pairip/[A-Za-z0-9_$/]+;|const-string(?:/jumbo)?\s+[vp]\d+,\s*\"[^\"]*pairip[^\"]*\"",
        weight=16, server=True,
        hook="do NOT blindly client-stub: PairIP uses VM/native/signature checks; inspect native/VM evidence first",
    ),
    _r(
        "int_play_integrity", "Integrity", "Play Integrity / SafetyNet verdict",
        ("integritymanager", "requestintegritytoken", "standardintegrity", "attestation"),
        r"Lcom/google/android/play/core/integrity/[A-Za-z0-9_$/]+;|Lcom/google/android/gms/safetynet/[A-Za-z0-9_$/]+;|->(?:requestIntegrityToken|requestStandardIntegrityToken|attest)\b[^\n]*",
        weight=16, server=True,
        hook="do NOT client-stub: token is verified by server; use root-mount/original-cert strategy instead",
    ),
    _r(
        "int_cert_header", "Integrity", "X-Android-Cert / header cert",
        ("x-android-cert", "x-android-package"),
        r"const-string(?:/jumbo)?\s+[vp]\d+,\s*\"X-Android-(?:Cert|Package)\"",
        weight=13, hook="override header value to original cert SHA-1 if app accepts it locally",
    ),

    # ---------------- 8. Native / Cross-Platform ----------------
    _r(
        "native_jni_method", "Native", "JNI native method declaration",
        (".method", " native "),
        r"^\.method[^\n]*\bnative\b[^\n]*$",
        weight=10, hook="inspect matching native .so implementation before patching",
    ),
    _r(
        "native_load_library", "Native", "System.loadLibrary",
        ("loadlibrary", "system;->load"),
        r"L(?:java/lang/)?System;->load(?:Library|Library0)?\([^\n]*|L(?:java/lang/)?System;->load\([^\n]*",
        weight=10, hook="hook library load or patch the loaded .so/native symbol",
    ),
    _r(
        "native_rn_js", "Native", "React Native JS module/bridge",
        ("com/facebook/react", "reactnative", "index.android.bundle"),
        r"Lcom/facebook/react/[A-Za-z0-9_$/]+;|index\.android\.bundle",
        weight=12, hook="hook JS bridge/storage boundary; do not patch minified bundle unless verified",
    ),
]

# Methods/classes that make the surrounding class worth reading without parsing Java.
SCAN_EXTRA_NEEDLES = (
    "allowbackup", "exported", "flag_secure", "postdelayed", "splash", "paywall",
)


@dataclass
class MethodInfo:
    name: str
    params: str
    ret: str
    flags: str
    start_line: int
    end_line: int
    descriptor: str

    @property
    def signature(self) -> str:
        return f"{self.descriptor}"


@dataclass
class Target:
    category: str
    key: str
    label: str
    weight: int
    confidence: str
    descriptor: str = ""
    method: str = ""
    file: str = ""
    resource: str = ""
    evidence: list[str] = field(default_factory=list)
    context: list[str] = field(default_factory=list)
    hooks: list[str] = field(default_factory=list)
    hits: int = 0
    server: bool = False
    fake_request: bool = False
    rules: set[str] = field(default_factory=set)

    @property
    def score(self) -> int:
        bonus = {"high": 8, "medium": 4, "low": 0}.get(self.confidence, 0)
        return self.weight + bonus + min(self.hits, 8) * 2

    @property
    def feasibility(self) -> str:
        if self.server:
            return "SERVER-SIDE ONLY"
        if self.fake_request:
            return "FAKE-REQUEST / MOCK-RESPONSE"
        return "CLIENT-SIDE"

    def add(self, rule: Rule, snippet: str, context: str, hit_line: int | None = None) -> None:
        self.hits += 1
        self.weight = max(self.weight, rule.weight)
        self.server = self.server or rule.server
        self.fake_request = self.fake_request or rule.fake_request
        if rule.id not in self.rules and rule.label != self.label.split(" / ")[0] and rule.label not in self.label:
            if len(self.label) < 90:
                self.label = f"{self.label} / {rule.label}"
        self.rules.add(rule.id)
        if rule.hook not in self.hooks and len(self.hooks) < 3:
            self.hooks.append(rule.hook)
        if snippet and snippet not in self.evidence and len(self.evidence) < 4:
            self.evidence.append(snippet)
        if context and context not in self.context and len(self.context) < 3:
            self.context.append(context)
        if rule.weight >= 13 or self.hits >= 3:
            self.confidence = "high"
        elif rule.weight >= 10 or self.hits >= 1:
            if self.confidence != "high":
                self.confidence = "medium"
        else:
            self.confidence = self.confidence or "low"


# --------------------------------------------------------------------------------------
# Smali parsing / scanning
# --------------------------------------------------------------------------------------

_CLASS_RE = re.compile(r"^\s*\.class\b[^\n]*?(L[^;\s]+;)\s*$", re.MULTILINE)
_METHOD_RE = re.compile(
    r"^\s*\.method\s+(?:(?P<flags>[^\n(]*?)\s+)?(?P<name>[^\s(]+)\((?P<params>[^)]*)\)(?P<ret>\S+)\s*$"
)


def _clean(text: str, limit: int = 180) -> str:
    s = re.sub(r"\s+", " ", text.strip())
    return s if len(s) <= limit else s[: limit - 3] + "..."


def _parse_methods(lines: list[str], descriptor: str) -> list[MethodInfo]:
    methods: list[MethodInfo] = []
    current: dict | None = None
    for idx, line in enumerate(lines):
        if line.startswith(".method"):
            m = _METHOD_RE.match(line)
            if not m:
                current = None
                continue
            current = {
                "name": m.group("name"),
                "params": m.group("params"),
                "ret": m.group("ret"),
                "flags": (m.group("flags") or "").strip(),
                "start": idx,
            }
        elif line.startswith(".end method") and current is not None:
            sig = f"{descriptor}->{current['name']}({current['params']}){current['ret']}"
            methods.append(
                MethodInfo(
                    current["name"], current["params"], current["ret"],
                    current["flags"], current["start"], idx, sig,
                )
            )
            current = None
    return methods


def _method_at(methods: list[MethodInfo], line_no: int) -> MethodInfo | None:
    for m in methods:
        if m.start_line <= line_no <= m.end_line:
            return m
    return None


def _line_snippet(lines: list[str], line_no: int) -> tuple[str, str]:
    snippet = _clean(lines[line_no]) if 0 <= line_no < len(lines) else ""
    lo, hi = max(0, line_no - 1), min(len(lines), line_no + 2)
    context = " | ".join(_clean(lines[i], 110) for i in range(lo, hi) if lines[i].strip())
    return snippet, context


def _smali_roots(root: Path) -> list[Path]:
    if root.name.startswith("smali") and root.is_dir():
        return [root]
    dirs = [p for p in root.iterdir() if p.is_dir() and p.name.startswith("smali")]
    dirs.sort(key=lambda p: (p.name != "smali", p.name))
    if dirs:
        return dirs
    # A direct decoded tree may already be a smali folder root elsewhere.
    return [p.parent for p in root.rglob("*.smali")][:1]


def scan_smali(root: Path, targets: dict[tuple[str, str], Target], app_prefix: str) -> int:
    files_seen = 0
    roots = _smali_roots(root)
    if not roots:
        return 0
    for base in roots:
        for path in sorted(base.rglob("*.smali")):
            try:
                text = path.read_text(encoding="utf-8", errors="replace")
            except OSError:
                continue
            files_seen += 1
            lower = text.lower()
            lines = text.splitlines()
            class_match = _CLASS_RE.search(text)
            descriptor = class_match.group(1) if class_match else ""
            methods = _parse_methods(lines, descriptor)
            line_offsets: list[int] = []
            offset = 0
            for line in text.splitlines(keepends=True):
                line_offsets.append(offset)
                offset += len(line)
            rel = str(path.relative_to(root)) if path.is_relative_to(root) else str(path)
            rel = f"{app_prefix}{rel}" if app_prefix else rel

            for rule in SMALI_RULES:
                if not any(n in lower for n in rule.needles):
                    continue
                if rule.guard and not any(g in lower for g in rule.guard):
                    continue
                count = 0
                for match in rule.pattern.finditer(text):
                    if count >= 24:
                        break
                    count += 1
                    line_idx = bisect.bisect_right(line_offsets, match.start()) - 1
                    line_idx = max(0, min(line_idx, len(lines) - 1))
                    # Class headers identify classes, not hookable instructions.
                    if lines[line_idx].lstrip().startswith((".class", ".super", ".source")):
                        continue
                    method = _method_at(methods, line_idx)
                    method_sig = method.signature if method else ""
                    name = method.name if method else ""
                    key_name = method_sig or descriptor or f"{rel}:{line_idx + 1}"
                    key = (rule.category, ("server::" if rule.server else "") + key_name)
                    target = targets.get(key)
                    if target is None:
                        target = Target(
                            category=rule.category,
                            key=key_name,
                            label=rule.label,
                            weight=rule.weight,
                            confidence="medium",
                            descriptor=descriptor,
                            method=(f"{name}({method.params}){method.ret}" if method else ""),
                            file=rel,
                        )
                        targets[key] = target
                    snippet, context = _line_snippet(lines, line_idx)
                    if not snippet:
                        snippet = _clean(match.group(0))
                    target.add(rule, snippet, context, line_idx + 1)
    return files_seen


# --------------------------------------------------------------------------------------
# Manifest / resources
# --------------------------------------------------------------------------------------

def _local(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def _attr(el: ET.Element, name: str, default: str = "") -> str:
    for key, val in el.attrib.items():
        if _local(key) == name:
            return val
    return default


def _resource_target(
    targets: dict[tuple[str, str], Target], category: str, key: str, label: str,
    resource: str, evidence: str, weight: int, hook: str, confidence: str = "high",
) -> None:
    k = (category, resource)
    t = targets.get(k)
    if t is None:
        t = Target(
            category=category, key=resource, label=label, weight=weight,
            confidence=confidence, resource=resource, file=resource.split("#", 1)[0],
        )
        targets[k] = t
    t.hits += 1
    if evidence and evidence not in t.evidence and len(t.evidence) < 3:
        t.evidence.append(_clean(evidence))
    if hook not in t.hooks:
        t.hooks.append(hook)


def _dark_color(value: str) -> bool:
    v = value.strip().upper()
    if not v.startswith("#"):
        return False
    hexpart = v[1:]
    if len(hexpart) == 8:
        hexpart = hexpart[2:]  # drop AA
    if len(hexpart) not in (3, 6) or not re.fullmatch(r"[0-9A-F]+", hexpart):
        return False
    if len(hexpart) == 3:
        hexpart = "".join(c * 2 for c in hexpart)
    r, g, b = int(hexpart[0:2], 16), int(hexpart[2:4], 16), int(hexpart[4:6], 16)
    return max(r, g, b) <= 0x30


def scan_manifest_and_resources(
    root: Path, targets: dict[tuple[str, str], Target],
) -> dict:
    meta: dict = {}
    manifest_path = root / "AndroidManifest.xml"
    if manifest_path.is_file():
        try:
            tree = ET.parse(manifest_path)
            mroot = tree.getroot()
        except (ET.ParseError, OSError):
            mroot = None
        if mroot is not None:
            pkg = _attr(mroot, "package")
            version_name = _attr(mroot, "versionName")
            version_code = _attr(mroot, "versionCode")
            meta.update(package=pkg, versionName=version_name, versionCode=version_code)
            min_sdk = target_sdk = ""
            for child in mroot.iter():
                tag = _local(child.tag)
                if tag == "uses-sdk":
                    min_sdk = _attr(child, "minSdkVersion")
                    target_sdk = _attr(child, "targetSdkVersion")
                elif tag == "uses-permission" or tag == "uses-permission-sdk-23":
                    perm = _attr(child, "name")
                    low = perm.lower()
                    if "ad_id" in low or "access_adservices_ad_id" in low:
                        _resource_target(
                            targets, "Ads", f"perm:{perm}", f"Manifest ad permission {perm}",
                            f"AndroidManifest.xml#permission/{perm}", f'uses-permission "{perm}"',
                            12, "remove ad-id permission / strip ATTRIBUTION permission if safe",
                        )
                    elif "access_adservices" in low or "advertising_id" in low or "apps" in low and "com.google.android.gms.permission" in low:
                        _resource_target(
                            targets, "Telemetry", f"perm:{perm}", f"Manifest tracking permission {perm}",
                            f"AndroidManifest.xml#permission/{perm}", f'uses-permission "{perm}"',
                            10, "remove tracking/ad-services permission when feature opt-in",
                        )
                elif tag == "application":
                    backup = _attr(child, "allowBackup")
                    if backup.lower() == "true":
                        _resource_target(
                            targets, "Privacy", "manifest:allowBackup",
                            "Manifest allowBackup=true", "AndroidManifest.xml@android:allowBackup",
                            'android:allowBackup="true"', 11, "set android:allowBackup=false",
                        )
                    debuggable = _attr(child, "debuggable")
                    if debuggable.lower() == "true":
                        _resource_target(
                            targets, "Privacy", "manifest:debuggable",
                            "Manifest debuggable=true", "AndroidManifest.xml@android:debuggable",
                            'android:debuggable="true"', 12, "set android:debuggable=false",
                        )
                    _attr(child, "theme") and meta.update(theme=_attr(child, "theme"))
                elif tag in ("activity", "activity-alias", "service", "receiver", "provider"):
                    exported = _attr(child, "exported")
                    name = _attr(child, "name")
                    has_filter = any(_local(x.tag) in ("intent-filter", "data") for x in child.iter())
                    if exported.lower() == "true" or (not exported and has_filter):
                        _resource_target(
                            targets, "Privacy", f"manifest:exported:{name}",
                            f"Exported {tag} {name}", f"AndroidManifest.xml#{tag}/{name}",
                            f'<{tag} android:name="{name}" android:exported="{exported or "implicit"}">',
                            8, "restrict exported=false or remove intent-filter after verifying callers",
                            confidence="medium",
                        )
            meta.update(minSdk=min_sdk, targetSdk=target_sdk)

    res_root = root / "res"
    if res_root.is_dir():
        color_files = sorted(res_root.glob("values*/colors.xml"))
        dark_colors: list[tuple[str, str, str]] = []
        for cf in color_files:
            try:
                tree = ET.parse(cf)
            except (ET.ParseError, OSError):
                continue
            rel = str(cf.relative_to(root)).replace("\\", "/")
            for el in tree.getroot():
                if _local(el.tag) != "color":
                    continue
                name = _attr(el, "name")
                value = (el.text or "").strip()
                if name and _dark_color(value):
                    dark_colors.append((name, value, rel))
                elif name and re.search(r"(bg|background|surface|card|window|black|dark|primary)", name, re.I):
                    dark_colors.append((name, value, rel))
            if dark_colors:
                for name, value, relpath in dark_colors[:12]:
                    _resource_target(
                        targets, "UI/Theme", f"color:{name}", f"Dark/AMOLED surface color {name}",
                        f"{relpath}#color/{name}", f"<color name=\"{name}\">{value}</color>",
                        12, "remap dark/surface color to #FF000000 / AMOLED palette in resource patch",
                    )
                dark_colors.clear()

        style_files = sorted(res_root.glob("values*/styles.xml"))
        style_count = 0
        for sf in style_files:
            try:
                tree = ET.parse(sf)
            except (ET.ParseError, OSError):
                continue
            rel = str(sf.relative_to(root)).replace("\\", "/")
            for el in tree.getroot():
                if _local(el.tag) != "style" or style_count >= 8:
                    continue
                name = _attr(el, "name")
                if not name or not re.search(r"(Theme|AppTheme|BaseTheme|DayNight|Window)", name, re.I):
                    continue
                style_count += 1
                parent = _attr(el, "parent")
                _resource_target(
                    targets, "UI/Theme", f"style:{name}", f"Theme style {name}",
                    f"{rel}#style/{name}", f"<style name=\"{name}\" parent=\"{parent}\">",
                    9, "override theme/colors in res/values/styles.xml for dark/AMOLED",
                    confidence="medium",
                )

        string_files = sorted(res_root.glob("values*/strings.xml"))
        for sf in string_files:
            try:
                tree = ET.parse(sf)
            except (ET.ParseError, OSError):
                continue
            rel = str(sf.relative_to(root)).replace("\\", "/")
            for el in tree.getroot():
                if _local(el.tag) != "string":
                    continue
                name = _attr(el, "name")
                text = "".join(el.itertext())
                low = text.lower()
                if re.search(r"(watermark|screen capture|protected content)", low):
                    _resource_target(
                        targets, "UI/Theme", f"string:{name}", f"Watermark string {name}",
                        f"{rel}#string/{name}", f'<string name="{name}">{text}</string>',
                        12, "replace or hide watermark drawable/text",
                    )
                elif re.search(r"(rate us|rate this app|update now|new version|force update)", low):
                    _resource_target(
                        targets, "Nags", f"string:{name}", f"Nag/update string {name}",
                        f"{rel}#string/{name}", f'<string name="{name}">{text}</string>',
                        10, "suppress rate/update dialog or remove prompt",
                    )
                elif re.search(r"(upgrade to premium|remove ads|go premium|subscribe now)", low):
                    _resource_target(
                        targets, "UI/Theme", f"string:{name}", f"Promo/upsell string {name}",
                        f"{rel}#string/{name}", f'<string name="{name}">{text}</string>',
                        8, "hide promo/upsell banner if desired", confidence="medium",
                    )
    return meta


# --------------------------------------------------------------------------------------
# Native / cross-platform detection
# --------------------------------------------------------------------------------------

def scan_native_and_assets(
    root: Path, targets: dict[tuple[str, str], Target], apk_names: list[str],
) -> list[str]:
    arch: list[str] = ["Java/Kotlin"]
    native_libs: list[str] = []
    lib_dirs = [p for p in root.rglob("lib") if p.is_dir()] if root.is_dir() else []
    for lib_dir in lib_dirs:
        for so in sorted(lib_dir.rglob("*.so")):
            rel = str(so.relative_to(root)).replace("\\", "/")
            native_libs.append(rel)
            name = so.name
            if name in ("libapp.so", "libflutter.so"):
                if "Flutter" not in arch:
                    arch.append("Flutter")
                magic = ""
                if name == "libapp.so":
                    try:
                        data = so.read_bytes()
                        idx = data.find(bytes.fromhex("f5f5dcdc"))
                        magic = f" AOT magic 0xdcdcf5f5 at offset {hex(idx)}" if idx >= 0 else " AOT magic NOT FOUND"
                    except OSError:
                        pass
                _resource_target(
                    targets, "Native", f"native:{rel}", f"Flutter native {name}",
                    rel, f"{name} ({so.stat().st_size} bytes){magic}",
                    14, "use rawResourcePatch on libapp.so after Blutter/symbol analysis; length-preserving edits only",
                )
            elif name == "libil2cpp.so":
                if "Unity IL2CPP" not in arch:
                    arch.append("Unity IL2CPP")
                _resource_target(
                    targets, "Native", f"native:{rel}", "Unity IL2CPP libil2cpp.so",
                    rel, f"{name} ({so.stat().st_size} bytes)",
                    13, "inspect global-metadata.dat and libil2cpp.so symbols; prefer managed/DEX hooks first",
                )
            elif name in ("libmono.so", "libmonodroid.so"):
                if "Xamarin" not in arch:
                    arch.append("Xamarin")
            elif "reactnative" in name.lower() or "hermes" in name.lower():
                if "React Native" not in arch:
                    arch.append("React Native")
            elif name not in ("libapp.so", "libflutter.so", "libil2cpp.so"):
                if "Native JNI" not in arch and len(native_libs) <= 30:
                    arch.append("Native JNI")

    # Native libs seen only in raw APK names (when lib/ was not decoded).
    for apk_name in apk_names:
        low = apk_name.lower()
        if "libapp.so" in low or "libflutter.so" in low:
            if "Flutter" not in arch:
                arch.append("Flutter")
        if "libil2cpp.so" in low and "Unity IL2CPP" not in arch:
            arch.append("Unity IL2CPP")
        if "index.android.bundle" in low and "React Native" not in arch:
            arch.append("React Native")

    assets_root = root / "assets"
    if assets_root.is_dir():
        for asset in sorted(assets_root.rglob("*")):
            if not asset.is_file():
                continue
            rel = str(asset.relative_to(root)).replace("\\", "/")
            name = asset.name.lower()
            if name == "index.android.bundle" or name == "main.jsbundle":
                if "React Native" not in arch:
                    arch.append("React Native")
                _resource_target(
                    targets, "Native", f"asset:{rel}", "React Native JS bundle",
                    rel, f"{rel} ({asset.stat().st_size} bytes)",
                    12, "hook JS bridge/native modules or verified JS strings; avoid blind bundle patches",
                )
            elif "flutter_assets" in rel.lower() or name in ("isolate_snapshot_data", "kernel_blob.bin"):
                if "Flutter" not in arch:
                    arch.append("Flutter")
                _resource_target(
                    targets, "Native", f"asset:{rel}", "Flutter assets",
                    rel, f"{rel} ({asset.stat().st_size} bytes)",
                    10, "inspect with Flutter/Blutter workflow; release AOT is in libapp.so",
                )
    if root.is_dir():
        for meta_name in ("global-metadata.dat",):
            for p in root.rglob(meta_name):
                rel = str(p.relative_to(root)).replace("\\", "/")
                if "Unity IL2CPP" not in arch:
                    arch.append("Unity IL2CPP")
                _resource_target(
                    targets, "Native", f"asset:{rel}", "Unity metadata",
                    rel, f"{rel} ({p.stat().st_size} bytes)",
                    12, "match metadata with libil2cpp.so before native patching",
                )
    # A few native lib paths are useful even without specialized handling.
    for rel in native_libs[:6]:
        if not any(t.key == rel for t in targets.values()):
            _resource_target(
                targets, "Native", f"native:{rel}", "Native library",
                rel, f"{rel}", 6, "inspect ELF/JNI exports only when Java hooks are insufficient",
                confidence="low",
            )
    return arch


# --------------------------------------------------------------------------------------
# Unpack / decode
# --------------------------------------------------------------------------------------

def _zip_names(path: Path) -> list[str]:
    with zipfile.ZipFile(path) as z:
        return z.namelist()


def _is_apk(path: Path) -> bool:
    try:
        return "AndroidManifest.xml" in _zip_names(path)
    except (zipfile.BadZipFile, OSError):
        return False


def _bundle_meta(bundle: Path) -> dict:
    try:
        with zipfile.ZipFile(bundle) as z:
            for name in ("manifest.json", "info.json"):
                if name in z.namelist():
                    try:
                        data = json.loads(z.read(name).decode("utf-8", "replace"))
                    except (ValueError, UnicodeDecodeError):
                        continue
                    if isinstance(data, dict):
                        pkg = (
                            data.get("package_name") or data.get("packageName")
                            or data.get("package") or data.get("package_id")
                        )
                        return {
                            "package": pkg or "",
                            "versionName": data.get("version_name") or data.get("versionName") or "",
                            "versionCode": data.get("version_code") or data.get("versionCode") or "",
                        }
    except (zipfile.BadZipFile, OSError):
        pass
    return {}


def _unpack_bundle(bundle: Path, tmp: Path) -> tuple[list[Path], list[str]]:
    inner = tmp / "bundled_apks"
    inner.mkdir(parents=True, exist_ok=True)
    apks: list[Path] = []
    with zipfile.ZipFile(bundle) as z:
        for info in z.infolist():
            if info.is_dir() or not info.filename.lower().endswith(".apk"):
                continue
            safe = Path(info.filename).name
            dest = inner / safe
            dest.write_bytes(z.read(info.filename))
            apks.append(dest)
    # base APK: carries classes.dex and manifest; prefer base.apk / largest
    def rank(p: Path):
        try:
            names = _zip_names(p)
        except zipfile.BadZipFile:
            return (0, 0, 0)
        has_dex = any(n.startswith("classes") and n.endswith(".dex") for n in names)
        has_manifest = "AndroidManifest.xml" in names
        base_bonus = 1 if p.name.lower() == "base.apk" or p.name.lower().startswith("base-") else 0
        return (int(has_manifest and has_dex), base_bonus, p.stat().st_size)

    apks.sort(key=rank, reverse=True)
    with_dex: list[Path] = []
    for apk in apks:
        try:
            names = _zip_names(apk)
        except zipfile.BadZipFile:
            continue
        if "AndroidManifest.xml" in names and (any(n.startswith("classes") and n.endswith(".dex") for n in names) or not with_dex):
            with_dex.append(apk)
    if not with_dex:
        raise RuntimeError("bundle has no APK with AndroidManifest.xml")
    all_names: list[str] = []
    for apk in apks:
        try:
            all_names.extend(_zip_names(apk))
        except zipfile.BadZipFile:
            pass
    return with_dex, all_names


def _apktool_argv() -> list[str]:
    on_path = shutil.which("apktool")
    if on_path:
        return [on_path]
    for cand in (
        Path.home() / "Downloads" / "apktool.jar",
        Path.home() / "apktool.jar",
        Path("/usr/local/share/apktool/apktool.jar"),
        Path("/usr/share/apktool/apktool.jar"),
    ):
        if cand.exists():
            return ["java", "-jar", str(cand)]
    raise RuntimeError(
        "apktool not found. Put apktool on PATH or place apktool.jar in ~/Downloads/apktool.jar. "
        "To scan an existing decoded tree, pass --decoded <dir>."
    )


def _decode(apk: Path, out: Path) -> None:
    out.mkdir(parents=True, exist_ok=True)
    env = dict(os.environ)
    # Prefer Android Studio's JBR if present so old apktool works on newer JDK hosts.
    for jbr in (
        Path(r"C:\Program Files\Android\Android Studio\jbr"),
        Path("/opt/android-studio/jbr"),
        Path("/Applications/Android Studio.app/Contents/jbr/Contents/Home"),
    ):
        if jbr.is_dir():
            env["JAVA_HOME"] = str(jbr)
            env["PATH"] = str(jbr / "bin") + os.pathsep + env.get("PATH", "")
            break
    proc = subprocess.run(
        [*_apktool_argv(), "d", "-f", "-o", str(out), str(apk)],
        capture_output=True, text=True, encoding="utf-8", errors="replace",
        stdin=subprocess.DEVNULL, env=env, timeout=1800,
    )
    if proc.returncode != 0:
        tail = "\n".join((proc.stderr or proc.stdout or "").strip().splitlines()[-12:])
        raise RuntimeError(f"apktool failed for {apk.name} ({proc.returncode}):\n{tail}")


# --------------------------------------------------------------------------------------
# Rendering
# --------------------------------------------------------------------------------------

def _fmt_target(t: Target) -> list[str]:
    marker = f" [{t.feasibility}]" if t.feasibility != "CLIENT-SIDE" else ""
    out = [f"- **[{t.confidence.upper()}] [{t.feasibility}] {t.label}{marker}**"]
    if t.descriptor:
        out.append(f"  - class: `{t.descriptor}`")
    if t.method:
        out.append(f"  - method: `{t.method}`")
    if t.descriptor and t.method:
        out.append(f"  - descriptor: `{t.descriptor}->{t.method}`")
    if t.resource:
        out.append(f"  - resource: `{t.resource}`")
    if t.file and not t.resource:
        out.append(f"  - file: `{t.file}`")
    if t.evidence:
        out.append(f"  - evidence: `{' ; '.join(_clean(e, 130) for e in t.evidence[:2])}`")
    if t.context:
        out.append(f"  - context: `{' || '.join(_clean(c, 130) for c in t.context[:2])}`")
    if t.hooks:
        out.append(f"  - hook: {t.hooks[0]}")
    out.append(f"  - feasibility: [{t.feasibility}]")
    return out


def render_markdown(
    app: str, meta: dict, arch: list[str], created: list[Target], *,
    source: str, scanned_files: int, max_targets: int, per_category: int,
    decoded_trees: int, blutter_available: bool,
) -> str:
    by_cat: dict[str, list[Target]] = {c: [] for c in CATEGORIES}
    for t in created:
        by_cat.setdefault(t.category, []).append(t)
    for cat in by_cat:
        by_cat[cat].sort(key=lambda t: (t.score, t.weight, t.hits, t.label), reverse=True)

    # Select capped patchable targets first, then keep server-only clearly separate.
    selected: list[Target] = []
    server_selected: list[Target] = []
    for cat in CATEGORIES:
        client = [t for t in by_cat.get(cat, []) if not t.server][:per_category]
        server = [t for t in by_cat.get(cat, []) if t.server][: max(2, per_category // 3)]
        selected.extend(client)
        server_selected.extend(server)
    selected.sort(key=lambda t: (t.score, t.hits), reverse=True)
    selected = selected[:max_targets]
    server_selected = sorted(server_selected, key=lambda t: t.score, reverse=True)[:20]

    by_cat = {c: [] for c in CATEGORIES}
    for t in selected:
        by_cat.setdefault(t.category, []).append(t)

    fake_count = sum(1 for t in selected if t.fake_request)
    client_count = len(selected) - fake_count
    lines = [
        f"# Target Scan - {app}",
        "",
        "Generated by `tools/auto_extract.py` (single-pass). Review before patching. "
        "Every candidate carries a feasibility tag: [CLIENT-SIDE], [FAKE-REQUEST / MOCK-RESPONSE], or [SERVER-SIDE ONLY].",
        "",
        "## Summary",
        f"- Package: `{meta.get('package', '') or 'unknown'}`",
        f"- Version: `{meta.get('versionName', '') or 'unknown'}` (code `{meta.get('versionCode', '') or 'unknown'}`)",
        f"- minSdk/targetSdk: `{meta.get('minSdk', '') or '?'}` / `{meta.get('targetSdk', '') or '?'}`",
        f"- App key: `{app}`",
        f"- Architecture: `{', '.join(arch)}`",
        f"- Source: `{source}` (decoded trees: {decoded_trees})",
        f"- Smali files scanned: {scanned_files}",
        f"- Blutter: {'installed (staged hint; run blutter on libapp.so dir)' if blutter_available else 'not found (install Blutter for Flutter AOT symbol mapping)'}",
        f"- Patchable targets emitted: {len(selected)} (cap {max_targets}, {per_category}/category; client-side {client_count}, fake-request/mock-response {fake_count})",
        f"- Server-side-only targets: {len(server_selected)} (do not client-patch)",
        "",
        "## Ranked targets",
    ]
    for cat in CATEGORIES:
        items = by_cat.get(cat, [])
        if not items:
            continue
        lines += ["", f"### {cat} ({len(items)})"]
        for t in items:
            lines.extend(_fmt_target(t))

    if server_selected:
        lines += [
            "",
            "## Server-side only / not client-patchable",
            "These checks depend on a server/native verdict. A client stub or fake response will not unlock them; "
            "flag clearly and use a local-only/root-mount/original-cert strategy only when evidence supports it.",
        ]
        for t in server_selected:
            lines.extend(_fmt_target(t))

    if not selected and not server_selected:
        lines += ["", "No high-confidence targets found. Inspect the decoded tree or check the framework."]
    return "\n".join(lines) + "\n"


# --------------------------------------------------------------------------------------
# CLI
# --------------------------------------------------------------------------------------

def analyze(
    src: Path | None,
    out: Path,
    *,
    app: str | None = None,
    decoded: Path | None = None,
    max_targets: int = 80,
    per_category: int = 12,
    keep_tmp: bool = False,
) -> tuple[str, int, int]:
    """Run the scan and write out. Returns (app_key, patchable_count, server_count)."""
    if src is None and decoded is None:
        raise RuntimeError("provide an APK/bundle path or --decoded <dir>")
    if decoded is not None and not decoded.is_dir():
        raise RuntimeError(f"decoded directory not found: {decoded}")
    if src is not None and not src.exists():
        raise RuntimeError(f"input not found: {src}")
    key = app or (src.stem if src is not None else decoded.name)
    key = re.sub(r"[^A-Za-z0-9_.-]+", "-", key).strip("-") or "app"
    if src is not None and src.is_dir() and decoded is None:
        decoded = src

    tmp_base = out.resolve().parent
    tmp_base.mkdir(parents=True, exist_ok=True)
    tmp = Path(tempfile.mkdtemp(prefix=f".{key}-autoextract-", dir=str(tmp_base)))
    trees: list[Path] = []
    apk_names: list[str] = []
    bundle_meta: dict = {}
    source_label = str(decoded or src)
    try:
        if decoded is not None:
            trees = [decoded]
            source_label = str(decoded)
            # Collect native/asset names directly from decoded tree in scanner.
        else:
            assert src is not None
            apks: list[Path] = []
            if src.suffix.lower() == ".apk" and _is_apk(src):
                apks = [src]
                apk_names = _zip_names(src)
            else:
                bundle_meta = _bundle_meta(src)
                try:
                    apks, apk_names = _unpack_bundle(src, tmp)
                except (zipfile.BadZipFile, RuntimeError):
                    if _is_apk(src):
                        apks = [src]
                        apk_names = _zip_names(src)
                    else:
                        raise RuntimeError(f"not an APK or recognized APK bundle: {src}")
            base = apks[0]
            decode_dirs = [tmp / "decoded"] + [tmp / f"decoded_split_{i}" for i in range(1, len(apks))]
            total_dex = 0
            for idx, apk in enumerate(apks):
                d = decode_dirs[idx]
                names = _zip_names(apk)
                has_dex = any(n.startswith("classes") and n.endswith(".dex") for n in names)
                if idx > 0 and not has_dex:
                    continue
                _decode(apk, d)
                trees.append(d)
                total_dex += int(has_dex)
        targets: dict[tuple[str, str], Target] = {}
        scanned_files = 0
        meta: dict = dict(bundle_meta)
        arch = ["Java/Kotlin"]
        # Native/asset scan across every decoded tree; manifest/resources from base tree.
        for idx, tree in enumerate(trees):
            if idx == 0:
                meta.update({k: v for k, v in scan_manifest_and_resources(tree, targets).items() if v})
            else:
                scan_manifest_and_resources(tree, {})  # no duplicate manifest targets
            scanned_files += scan_smali(tree, targets, f"tree{idx}/" if idx else "")
        native_arch = scan_native_and_assets(trees[0], targets, apk_names)
        if any("native_jni_method" in t.rules or "native_load_library" in t.rules for t in targets.values()):
            if "Native JNI" not in native_arch:
                native_arch.append("Native JNI")
        for a in native_arch:
            if a != "Java/Kotlin" and a not in arch:
                arch.append(a)
        blutter = shutil.which("blutter") is not None or shutil.which("blutter.py") is not None
        created = list(targets.values())
        md = render_markdown(
            key, meta, arch, created, source=source_label, scanned_files=scanned_files,
            max_targets=max_targets, per_category=per_category, decoded_trees=len(trees),
            blutter_available=blutter,
        )
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(md, encoding="utf-8")
        patchable = len([t for t in created if not t.server])
        server = len([t for t in created if t.server])
        return key, patchable, server
    finally:
        if not keep_tmp:
            shutil.rmtree(tmp, ignore_errors=True)


def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("source", nargs="?", type=Path, help="APK, APKM, XAPK, APKS, or decoded tree")
    ap.add_argument("--out", required=True, type=Path, help="output targets.md path")
    ap.add_argument("--app", help="app key (default: input stem or output parent)")
    ap.add_argument("--decoded", type=Path, help="scan an existing apktool/decoded tree instead of decoding")
    ap.add_argument("--max-targets", type=int, default=80)
    ap.add_argument("--per-category", type=int, default=12)
    ap.add_argument("--keep-temp", action="store_true", help="keep decoded temp tree")
    args = ap.parse_args(argv)
    try:
        key, patchable, server = analyze(
            args.source, args.out, app=args.app, decoded=args.decoded,
            max_targets=args.max_targets, per_category=args.per_category,
            keep_tmp=args.keep_temp,
        )
    except Exception as exc:  # CLI error surface
        print(f"auto_extract: {exc}", file=sys.stderr)
        return 2
    print(f"auto_extract: {key}: {patchable} patchable target(s), {server} server-validated -> {args.out}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
