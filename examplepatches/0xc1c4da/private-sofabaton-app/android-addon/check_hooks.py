#!/usr/bin/env python3
"""Static integration checks for the decoded 4.1.6 X2 and its Java add-on.

Check dispatch sites, not the mere presence of stock URLs/classes. In particular,
the privacy patches deliberately retain dead instructions after gotos and returns.
This is a regression test of known entry points, not a whole-program call graph.
"""
from functools import lru_cache
import os
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET


ROOT = Path(__file__).resolve().parent.parent
DECODED = Path(os.environ.get("X2_STAGE", ROOT)) / "decoded"
RES = DECODED / "res"
SMALI = DECODED / "smali_classes4"
JAVA = ROOT / "android-addon/src/org/local/x2"
ANDROID = "{http://schemas.android.com/apk/res/android}"
APP = "www/romateck/com/"
X = APP + "x/"
UI = X + "ui/activity/"
SETTINGS = UI + "x2setting/"
ADD = UI + "device/add/"
IR = ADD + "ir/"
WIFI = ADD + "wifi/"
POLICY = "Lorg/local/x2/FeaturePolicy;->"
CAT = "org/local/x2/Catalogue"
SET = SETTINGS + "X2SettingActivity"
CHOOSE = APP + "u1/ChooseProductActivity"
START = APP + "u1/SofabatonApp"
ERRORS = []


def check(condition, message):
    if not condition:
        ERRORS.append(message)


def ordered(where, text, *parts):
    pos = 0
    for part in parts:
        pos = text.find(part, pos)
        if pos < 0:
            ERRORS.append(f"{where}: missing or misplaced {part!r}")
            return
        pos += len(part)


def forbid(where, text, pattern):
    match = re.search(pattern, text)
    if match:
        ERRORS.append(f"{where}: unexpected {match.group()!r}")


class Method:
    """Walk both arms of normal branches, switches and reachable try handlers.

    A policy result can be forced false at its consuming branch. A protected
    operation must be reachable normally and unreachable with that key off.
    """
    def __init__(self, where, body):
        self.where = where
        self.ops = []
        self.labels = {}
        self.switches = {}
        self.handlers = {}
        catches = []
        payload = None
        for line in body.splitlines():
            line = line.split(" #", 1)[0].strip()
            if not line or line.startswith("#"):
                continue
            if payload is not None:
                if line.startswith(".end "):
                    payload = None
                elif ":" in line:
                    payload.append(line.split()[-1])
            elif line.startswith((".packed-switch", ".sparse-switch", ".array-data")):
                payload = self.switches[label] = []
            elif line.startswith(":"):
                label = line
                self.labels[line] = len(self.ops)
            elif line.startswith(".catch"):
                catches.append(re.findall(r":\w+", line))
            elif not line.startswith("."):
                self.ops.append(line)
        for start, end, target in catches:
            for i in range(self.labels[start], self.labels[end]):
                self.handlers.setdefault(i, []).append(self.labels[target])
        self.live = self.walk()

    def walk(self, forced=None):
        seen = set()
        todo = [0]
        while todo:
            i = todo.pop()
            if i in seen or i >= len(self.ops):
                continue
            seen.add(i)
            line = self.ops[i]
            todo.extend(self.handlers.get(i, ()))
            if line.startswith(("return", "throw")):
                continue
            if line.startswith(("goto", "if-")):
                take = forced.get(i) if forced else None
                if take is not False:
                    todo.append(self.labels[line.split()[-1]])
                if line.startswith("goto") or take is True:
                    continue
            elif line.startswith(("packed-switch ", "sparse-switch ")):
                todo.extend(self.labels[t] for t in self.switches[line.split()[-1]])
            todo.append(i + 1)
        return "\n".join(self.ops[i] for i in sorted(seen))

    def guarded(self, key, *sites):
        # Match the register supplying the key and the register tested after
        # move-result. A nearby unrelated guard is not sufficient (R8 switches).
        forced = {}
        for i, op in enumerate(self.ops[:-2]):
            if not op.startswith("invoke-static ") or not re.search(
                    r"Lorg/local/x2/(FeaturePolicy;->(enabled|allow)|Catalogue;->active)\(", op):
                continue
            reg = op.split("}")[0].split("{")[-1].split(", ")[-1]
            if key is not None and (not i or self.ops[i - 1] != f'const-string {reg}, "{key}"'):
                continue
            result = self.ops[i + 1].split()
            if len(result) != 2 or result[0] != "move-result":
                continue
            branch = self.ops[i + 2]
            if branch.startswith((f"if-nez {result[1]},", f"if-eqz {result[1]},")):
                forced[i + 2] = branch.startswith("if-eqz")
        off = self.walk(forced)
        on = self.walk({i: not taken for i, taken in forced.items()})
        for site in sites:
            check(site in on and site not in off,
                  f"{self.where}: missing or unguarded {site} ({key or 'dynamic key'})")
        return off

    def require(self, *parts):
        ordered(self.where, self.live, *parts)

    def reject(self, pattern):
        forbid(self.where, self.live, pattern)


@lru_cache(None)
def methods(cls):
    body = (SMALI / (cls + ".smali")).read_text()
    parsed = {signature: Method(cls + "." + signature.split("(")[0], code)
              for signature, code in re.findall(r"^\.method [^\n]*?(\S+\(\S*\)\S+)\n(.*?)^\.end method",
                                                 body, re.M | re.S)}
    check(parsed and len(parsed) == body.count("\n.method "), f"{cls}: missing or duplicate methods")
    return parsed


def method(cls, name):
    found = [m for sig, m in methods(cls).items() if sig.startswith(name + "(")]
    if len(found) != 1:
        raise ValueError(f"{cls}: expected one method {name}, got {len(found)}")
    return found[0]


def code(cls):
    return "\n".join(m.live for m in methods(cls).values())


def java_sources():
    # Preserve string contents (including https://), but not commented-out hooks.
    tokens = re.compile(r'"(?:\\.|[^"\\])*"|//[^\n]*|/\*.*?\*/', re.S)
    return {p.stem: tokens.sub(lambda m: m[0] if m[0].startswith('"') else "", p.read_text())
            for p in JAVA.rglob("*.java")}


def preferences(src):
    policy = src["FeaturePolicy"]
    ui = src["PreferencesActivity"]
    expected = dict(ir=True, bt=True, app=True, firmware=True, hue=False,
                    govee=False, lifx=False, backup=True)
    entries = re.findall(r'\b([A-Z_]+)\("(\w+)",\s*(true|false),', policy)
    check(sorted(entries) == sorted((k.upper(), k, str(v).lower()) for k, v in expected.items()),
          "FeaturePolicy: wrong feature set, key or default")
    for key in expected:
        control = "updateMode" if key in ("app", "firmware") else "toggle"
        check(re.search(rf'\b{control}\([^\n]*, Feature\.{key.upper()}\);', ui),
              f"PreferencesActivity: missing {control} for {key}")
    ordered("FeaturePolicy", policy, '"org.local.x2.preferences"', '"schema_version"',
            "public static synchronized void init(Context context)",
            "getSharedPreferences(FILE, Context.MODE_PRIVATE)", "applyDefaults(store, false)", "preferences = store;",
            "editor.putInt(VERSION, SCHEMA)", "if (reset || !(saved.get(feature.key) instanceof Boolean))",
            "editor.putBoolean(feature.key, feature.initial)", "editor.apply()", "static void reset()",
            "applyDefaults(preferences, true)", "putBoolean(feature.key, value).apply()",
            "public static boolean enabled(String key)", "Feature.find(key)",
            "return store != null && feature != null && store.getBoolean(key, feature.initial);",
            'getIdentifier(name, "string", context.getPackageName())', "context.getString(id)",
            "public static String genericName(Context context)", "public static boolean allow(Context context, String key)",
            "if (enabled(key)) return true", '"x2_feature_disabled"', "return false;",
            "PreferencesActivity.class", "public static void attach(Activity activity)",
            'findViewWithTag("x2.preferences")', "setOnClickListener(view -> open(activity))")
    forbid("FeaturePolicy", policy, r"\.clear\(|deleteSharedPreferences|\.remove\(")
    ordered("PreferencesActivity", ui, "FeaturePolicy.init(this)", 'card("x2_always_off",',
            "reset.setOnClickListener(view -> confirmReset())", "onResume()", "refreshControls()",
            "private void confirmReset()", "setPositiveButton(", "FeaturePolicy.reset()", "refreshControls()",
            "control.setOnCheckedChangeListener(", "FeaturePolicy.set(feature, checked)",
            "control.setChecked(FeaturePolicy.enabled(feature.key))", '"x2_manual"', '"x2_off"',
            "modes.setOnCheckedChangeListener(", "enabled = id == manual.getId()",
            "FeaturePolicy.set(feature, enabled)", "modes.check(FeaturePolicy.enabled(feature.key)")
    method(START, "onCreate").require("Application;->onCreate()V", POLICY + "init(Landroid/content/Context;)V")
    for cls, name in ((CHOOSE, "bindEvent"), (SET, "bindUI")):
        method(cls, name).require("invoke-static {p0}, " + POLICY + "attach(Landroid/app/Activity;)V")


def resources(src):
    manifest = ET.parse(DECODED / "AndroidManifest.xml").getroot()
    check(manifest.get("package") == "www.romateck.com.u1", "Unexpected package name")
    app = manifest.find("application")
    if app is None:
        raise ValueError("Missing manifest application")
    check(app.get(ANDROID + "name") == START.replace("/", "."), "Missing application init hook")
    check(any(p.get(ANDROID + "name") == "android.permission.INTERNET"
              for p in manifest.findall("uses-permission")), "Missing INTERNET permission")
    for node in app:
        name = node.get(ANDROID + "name", "")
        forbid("Manifest", name, r"(?i)firebase|easemob|hyphenate|AppMeasurement")
    for name, label in (("PreferencesActivity", "x2_preferences_title"), ("BackupActivity", "x2_local_backup")):
        nodes = [n for n in app.findall("activity") if n.get(ANDROID + "name") == "org.local.x2." + name]
        check(len(nodes) == 1 and nodes[0].get(ANDROID + "exported") == "false"
              and nodes[0].get(ANDROID + "label") == "@string/" + label,
              f"Manifest: missing, exported or mislabeled {name}")
    # getIdentifier() is invisible to aapt. Include indirect names passed through
    # cards, enum labels, notices, etc., not just literal text(...) arguments.
    source = "\n".join(src.values())
    names = set(re.findall(r'"(x2_\w+)"', source))
    # A misspelled prefix at a direct lookup must not disappear from the set.
    names.update(re.findall(r'\b(?:text|notice|getIdentifier)\(\s*"(\w+)"', source))
    for cls in ("FeaturePolicy", "PreferencesActivity", "BackupActivity"):
        names.update(re.findall(r'\b(?:text|card|description)\(\w+,\s*"(\w+)"', src[cls]))
    for layout in ("activity_choose_product", "x_activity_x2_setting"):
        root = ET.parse(RES / "layout" / (layout + ".xml")).getroot()
        actions = [v for v in root.iter() if v.get(ANDROID + "tag") == "x2.preferences"]
        check(len(actions) == 1 and actions[0].get(ANDROID + "text") == "@string/x2_preferences_title"
              and actions[0].get(ANDROID + "visibility", "visible") == "visible",
              f"{layout}: missing visible, labeled preferences action")
        for v in root.iter():
            names.update(s[8:] for s in v.attrib.values() if s.startswith("@string/x2_"))
    rows = {v.get(ANDROID + "id"): v for v in root.iter()}
    for row in ("tv_check", "tv_hubgujian", "tv_backup"):
        check("@id/" + row in rows, f"Settings layout: missing {row}")
        method(SET, "bindUI").require("->" + row + ":I")
    if "@id/tv_backup" in rows:
        check(rows["@id/tv_backup"].get(ANDROID + "text") == "@string/x2_local_backup", "Stock backup label")
    for suffix in ("", "-en-rUS", "-de", "-fr", "-ja-rJP", "-zh-rCN", "-zh-rTW"):
        folder = RES / ("values" + suffix)
        strings = set()
        for path in folder.glob("x2_*.xml"):
            for node in ET.parse(path).findall("string"):
                key = node.get("name")
                check(key not in strings and "".join(node.itertext()).strip(), f"{path.name}: empty or duplicate {key}")
                strings.add(key)
        missing = names - strings
        if missing:
            examples = ", ".join(sorted(missing)[:4])
            check(False, f"{folder.name}: missing {len(missing)} string(s): {examples}")


def privacy():
    personal = X + "ui/fragment/PersonalCenterFragment"
    ids = set(re.findall(r"R\$id;->(\w+):", code(personal)))
    layout = ET.parse(RES / "layout/x_fragment_personal_center.xml").getroot()
    ids.update(n.get(ANDROID + "id")[4:] for n in layout.iter() if n.get(ANDROID + "id"))
    allowed = set("llt_title iv_more tv_title iv_setting tv_api tv_share tv_num llt_setting tv_hub_name "
                  "v_mqtt_line tv_mqtt tv_home_assistant tv_qiehuan tv_shipin tv_danhang tv_yinsizhengce "
                  "tv_terms_of_use tv_guanyuwomen v_matter".split())
    check(ids <= allowed, f"Personal center: unexpected actions {sorted(ids - allowed)}")
    method(personal, "onClick").require("/X2SettingActivity;")
    forbid(personal, code(personal), r"(?i)survey|feedback|contact|udesk|chat|toTroubleshooting|/OkGo;->")
    for cls, name in ((X + "utils/IntentUtils", "toTroubleshooting"),
                      ("www/thl/mvp/base/BConfig", "toAfterSales"), (UI + "AboutUsActivity", "onClick")):
        check(method(cls, name).live == "return-void", f"{cls}: support route {name} re-enabled")
    receiver = APP + "u1/EasemobReceiver"
    for name in ("onNotificationClick", "onNotifyMessageArrived"):
        check(method(receiver, name).live == "return-void", f"{receiver}: active {name}")
    for cls, name in (("../smali_classes2/m1", "onComplete"), ("c00", "onComplete"),
                      ("../smali_classes3/" + APP + "u1/MyFirebaseMessagingService", "onNewToken")):
        check(method(cls, name).live == "return-void", f"{cls}: push callback re-enabled")
    for screen in ("FqaActivity", "WebViewActivity", "survey/CompletedActivity0", "survey/StartActivity",
                   "survey/SubmitActivity"):
        method(UI + screen, "bindUI" if screen == "FqaActivity" else "initData").require("->finish()V")
        forbid(screen, code(UI + screen), r"->loadUrl\(|->go\(|OkGo;->|->toTroubleshooting\(")
    # Despite their names, customer_support6 and customer_support_tip6 are
    # the local IP connection instructions. Keep them reachable.
    support = r"(?:x_customer_support|customer_support(?:1|_tip2?)?|devicetroubleshooting_tip10)\b"
    for layout in ("setup_zero", "survey_completed0", "test_fail", "troubleshooting", "troubleshooting_ac",
                   "troubleshooting_device"):
        path = RES / "layout" / f"x_activity_{layout}.xml"
        attributes = "\n".join(value for v in ET.parse(path).iter() for value in v.attrib.values())
        forbid(path.name, attributes, r"@id/tv_contact|customer support|@string/" + support)
    method(UI + "net/SetupHubZeroActivity", "bindUI").require("->customer_support_tip6:", "->customer_support6:")
    for cls in ("gj", "jm0", "oOo00o00", "oO00Oo00", "tk", UI + "device/edit/input/SourceConfigurationActivity",
                "am", "c8", "d50", "o0000O00", "o000000", UI + "net/SetupHubZeroActivity",
                UI + "net/NetTroubleshootingActivity", UI + "device/DeviceControlTroubleshootingActivity",
                UI + "ac/AcControlTroubleshootingActivity", IR + "IrTestFailActivity"):
        forbid(cls, code(cls), r"EMClient;->|Urls;->(?:GETPUSHLOGINMSG|SETREAD|SHAREINPUTCONFIG):|"
               r"/x/utils/IntentUtils;->toTroubleshooting\(|->tv_contact:|->" + support)
    # Legacy login isn't the X2 activation path. Test just the removed hooks.
    forbid("Legacy MainActivity", code(APP + "u/ui/activity/MainActivity"),
           r"->GETUNREADNUM:|->ISSURVEY:|Lcom/google/firebase/")
    for cls in (START, CHOOSE, APP + "u1/WelcomeActivity", UI + "ScanActivity", X + "XMainActivity",
                APP + "u1/ui/UMainActivity", personal, "g3",
                UI + "net/ReportChannelActivity", ADD + "rf/RfLearnFillDeviceMsgActivity",
                APP + "u/ui/activity/add/learn/LearnThirdStepActivity",
                *(WIFI + v + "SetDeviceMsgActivity" for v in ("Hue", "Sonos", "Roku"))):
        forbid(cls, code(cls), r"Urls;->(LOGIN|GETUNREADNUM|ADDLOG|ISSURVEY|SYSTEMMESSAGE|SETAPISTATE|REPORTCHANNEL|"
               r"APPUPDATELOG|CHECKFIRMWAREUPGRADE|GETFIRMWARES):|Lcom/(hyphenate|google/firebase)/|"
               r"(?:RemoteTec|KookongSDK|Catalogue);->|CheckUpgradeX2?Utils;->check\(")
    for cls in (START, CHOOSE, APP + "u1/WelcomeActivity", UI + "ScanActivity", X + "XMainActivity",
                APP + "u1/ui/UMainActivity", "g3", UI + "net/ReportChannelActivity"):
        forbid(cls, code(cls), r"OkGo;->(?:get|post)\(|Request;->execute\(")
    for cls in (START, "l5"):
        ordered(cls, code(cls), "HttpLoggingInterceptor$Level;->NONE:", "->setPrintLevel(")
    connected = method("io", "onAccept")
    connected.require("CheckUpgradeX2Utils;->setListener(", "Lj20;->ok()V",
                      "CheckUpgradeXUtils;->setListener(", "Lk20;->ok()V")
    connected.reject(r"Upgrade\w*;->check\(|OkGo;->(?:get|post)\(|(?:Catalogue|KookongSDK|RemoteTec);->")


def api_hooks():
    # javac and smali assemble separately. A misspelled descriptor can build
    # successfully but fail with NoSuchMethodError on a user's first click.
    api = {
        "FeaturePolicy": {"init(Landroid/content/Context;)V", "attach(Landroid/app/Activity;)V",
                          "allow(Landroid/content/Context;Ljava/lang/String;)Z", "enabled(Ljava/lang/String;)Z",
                          "genericName(Landroid/content/Context;)Ljava/lang/String;"},
        "BackupActivity": {"open(Landroid/app/Activity;)V"},
        "HubPort$Reply": {"done(Ljava/lang/String;)V", "failed(Ljava/lang/String;)V"},
        "X2Frames": {"edit(Ljava/util/List;Z)Ljava/util/List;",
                     "input(Ljava/util/List;Ljava/lang/String;)Ljava/util/List;"},
    }
    for path in (SMALI / "org/local/x2").glob("*.smali"):
        api[path.stem] = methods("org/local/x2/" + path.stem)
    # Include R8 listeners in the default package. Internal utility calls in
    # the disconnected stock upgrade chain are not user entry points.
    paths = list(SMALI.glob("*.smali"))
    for folder in (X, APP + "u1", "www/thl/mvp", "org/local/x2"):
        paths.extend((SMALI / folder).rglob("*.smali"))
    for path in sorted(paths):
        raw = path.read_bytes()
        if not (b"Lorg/local/x2/" in raw or (b"/utils/upgrade2/Check" in raw and b";->check" in raw)):
            continue
        cls = path.relative_to(SMALI).with_suffix("").as_posix()
        if cls.startswith(X + "utils/upgrade2/"):
            continue
        calls = code(cls)
        forbid(cls + " (automatic firmware check)", calls, r"/utils/upgrade2/Check\w+;->check\w*\(")
        for owner, sig in re.findall(r"invoke-\S+ .*?, Lorg/local/x2/([\w$]+);->(\S+)", calls):
            check(sig in api.get(owner, ()), f"{cls}: unknown hook {owner}.{sig}")


def updates():
    # ScanActivity can still deliver a result to the never-started checker.
    auto = X + "utils/upgrade2/CheckUpgradeX2Utils"
    method(auto, "<init>").require("const/4 v0, 0x1\niput-boolean v0, p0,", "->isStop:Z")
    method(auto, "continueUpdate").require("->isStop:Z", "if-eqz v0,", "return-void", "->checkRemoteAndRepeater(")
    click = method(SET, "onClick")
    click.require("->tv_check:I", '"app"', "->APPUPDATELOG:", "->execute(", "->tv_backup:I",
                  "->tv_hubgujian:I", '"firmware"', "/FirmwaresActivity;")
    click.guarded("app", "->APPUPDATELOG:", "->execute(")
    click.guarded("firmware", "/FirmwaresActivity;")
    method(SET, "onResume").reject(r"OkGo;->|->check\(")
    method(X + "ui/dialog/AppUpdateLogDialog", "onViewCreated").require("->btn_queding:", "LoO00OO0O;-><init>")
    dismiss = method("oO00OO0O", "onClick")
    dismiss.require("->dismiss()V")
    dismiss.reject(r"startActivity|market:|install|download|OkGo;")
    hub = UI + "FirmwaresActivity"
    method(hub, "bindManualCheck").require("->tv_check:I", "->setId(", "->setOnClickListener(", "->addView(")
    for cls in (hub, SETTINGS + "remote/RemoteFirmwaresActivity", SETTINGS + "repeater/RepeaterFirmwaresActivity",
                SETTINGS + "wb/WbFirmwaresActivity"):
        init = method(cls, "initData")
        init.reject(r"OkGo;->|->requestReleases\(|->check\(|->execute\(")
        if cls == hub:
            init.require("->OooOoO0()V")
            init = method(cls, "OooOoO0")
        init.require("->bindManualCheck(")
        check(code(cls).count("->requestReleases()V") == 1, f"{cls}: release lookup outside check button")
        method(cls, "onClick").require("->tv_check:I", "->requestReleases()V", '"firmware"')
        for name in ("onClick", "requestReleases"):
            method(cls, name).guarded("firmware", "->GETFIRMWARES:", "OkGo;->post(", "Request;->execute(")
    for cls, target in (("cv", "RemoteFirmwaresActivity"), ("dv", "RepeaterFirmwaresActivity"),
                        ("ev", "WbFirmwaresActivity"), (UI + "upgrade/X2RemoteTipActivity", "X2RemoteUpgradeActivity"),
                        (SETTINGS + "wb/ota/WbUpradeTipActivity", "WbUpradeActivity")):
        method(cls, "onClick").guarded("firmware", "/" + target + ";")
    for cls, target in (("so", "/X2RepeaterUpradeActivity;"), ("so", "->CHECKFIRMWAREUPGRADE:"),
                        ("u2", "/X2HubUpgradeActivity;"), ("i20", "/WbUpradeTipActivity;")):
        method(cls, "OooO0Oo").guarded("firmware", target)
    method(hub, "OooOoO").guarded("firmware", "OkGo;->get(", "Request;->execute(")
    remote = SETTINGS + "remote/RemoteFirmwaresActivity"
    method(remote, "OooOoO").guarded("firmware", "->CHECKFIRMWAREUPGRADE:", "Request;->execute(")
    method(remote, "OooOoO0").guarded("firmware", "/X2RemoteTipActivity;")


def vendors():
    for cls, local in ((WIFI + "WfDevicesActivity", "onResume"), (UI + "device/edit/SetIpActivity", "initData")):
        method(cls, "initData").guarded("hue", "https://discovery.meethue.com/", "OkGo;->get(", "->execute(")
        check("->discoverServices(" in method(cls, local).guarded("hue"), f"{cls}: LAN discovery disabled")
        method(cls, "handleEvent").require("OkGo;->get(", "->execute(")
    method("q40", "onSuccess").guarded("hue", '"http://"')
    method("qj0", "onClick").guarded("govee", "/GoveeActivity;")
    method("qj0", "onClick").guarded("lifx", "/LifxActivity;")
    method("ng", "onClick").guarded("govee", "developer-api.govee.com", "->execute(", "->startActivity(")
    method("ng", "onClick").require("const/4 v2, 0x0", "->followRedirects(", "->client(", "->headers(")
    for cls, name, key in (("og", "onSuccess", "govee"), ("kp", "onClick", "lifx")):
        action = method(cls, name)
        action.guarded(key, '"vendorSetup"', "/LightMsgActivity;")
        action.require('"vendorSetup"', f'"{key}"', "/LightMsgActivity;")
    method("kp", "onClick").guarded("lifx", "https://cloud.lifx.com", "->startActivity(")
    for cls in ("ng", "og", "kp", WIFI + "GoveeActivity", WIFI + "LifxActivity"):
        forbid(cls, code(cls), r"android/util/Log;->|PrintStream;->print|Lll0;->OooO\(")
    for cls in ("GoveeActivity", "LifxActivity"):
        method(WIFI + cls, "bindUI").require("0x81", "->setInputType(", "const/4 v0, 0x0", "->setSaveEnabled(")
    save = method(WIFI + "LightMsgActivity", "onClick")
    save.require('"vendorSetup"', "->getStringExtra(", "if-eqz", POLICY + "allow(")
    save.guarded(None, "/IrSynCodeMsgActivity;")


def catalogues():
    method(CAT, "active").require("{p1}, " + POLICY + "enabled(", "if-nez v0,", "->finish()V", "return v0")
    method(CAT, "ensureKookong").require("KookongSDK;->init(")
    method(CAT, "execute").require("->newBuilder()", "{v1, p2}, Lorg/local/x2/Catalogue;-><init>(",
                                   "->addInterceptor(", "->build()", "Request;->client(", "Request;->execute(")
    method(CAT, "<init>").require("iput-object p1, p0,", "->feature:")
    retry = method(CAT, "intercept")
    retry.require("iget-object v0, p0, Lorg/local/x2/Catalogue;->feature:", "{v0}, " + POLICY + "enabled(",
                  "Ljava/io/IOException;", "throw ", "->proceed(")
    retry.guarded(None, "->proceed(")
    for key in ("ir", "bt"):
        method(CAT, "execute" + key.title()).require(f'const-string v0, "{key}"',
                                                     "{p0, p1, v0}, Lorg/local/x2/Catalogue;->execute(")
    for cls in ("SelectDeviceMethodActivity", "SelectDeviceMethod2Activity"):
        off = method(IR + cls, "onClick").guarded("ir", "/SelectBrandActivity;", "/ChooseRegionActivity;")
        check("/LearnChooseTypeActivity;" in off, f"{cls}: offline learning inaccessible")
    method(ADD + "SelectDeviceTypeActivity", "onClick").guarded("bt", "/BtBrandsActivity;", "/BtDeviceActivity;")
    bt = ADD + "bt/BtBrandsActivity"
    learn = ADD + "learn/LearnChooseTypeActivity"
    for cls, name, key, sites, count in (
            (bt, "initData", "bt", ["->GETBRANDSBYTYPE:"], 1),
            (ADD + "bt/x2/BtDeviceActivity", "initData", "bt", ["->GETBT:"], 1),
            ("oOOO00Oo", "OooO00o", "bt", ["->GETBTCODEID:"], 1),
            ("d30", "OooO00o", "ir", ["->GETALLBRANDS:", "->GETALLXBRANDS:"], 1),
            (IR + "SelectModelActivity", "initData", "ir", ["->GETALLMODELS:"], 1),
            (IR + "IrTestChooseTypeActivity", "initData", "ir", ["->GETTYPESBYBRANDID:"], 1),
            (IR + "IrCheckCodeActivity", "initData", "ir", ["api/decode_keys/", "->GETCODEMSG:"], 2),
            (learn, "initData", "ir", ["->GETTYPES:"], 1),
            (X + "utils/DialogUtils", "showTypesDialog", "ir", ["->GETTYPES:"], 1),
            (UI + "share/ShareCodeActivity", "initData", "ir", ["->GETTYPES:", "->GETALLBRANDS:"], 2)):
        load = method(cls, name)
        wrapper = "Catalogue;->execute" + key.title() + "("
        load.guarded(key, *sites, wrapper)
        check(load.live.count(wrapper) == count, f"{load.where}: expected {count} {key} retry guards")
        load.reject(r"Request;->execute\(")
    off = method(learn, "initData").guarded("ir")
    ordered(learn, off, '"1"', POLICY + "genericName(", "/TypeBean;-><init>(", "/LearnPowerActivity;",
            '"TypeBean"', "Ls00;->OooO0oO(", "Ls00;->OooO0O0()V", "->finish()V")
    forbid(learn, off, r"OkGo;->|cacheMode\(|Catalogue;->execute")
    method(ADD + "learn/LearnListActivity", "onClick").require("/TypeBean;", '"1"')
    method(IR + "IrTestKeyActivity", "initData").guarded("ir", "Catalogue;->ensureKookong(")
    # Each R8 listener contains a separate legacy U-series match path.
    for cls, call in (("ee", "KookongSDK;->getAllRemoteIds("), ("ee", "KKSingleMatchManager;->groupKeyNotWork("),
                      ("fe", "KKSingleMatchManager;->keyIsWorking(")):
        match = method(cls, "onClick")
        check(match.live.count(call) - match.guarded("ir").count(call) == 1,
              f"{cls}: missing X2 match guard for {call}")
    tec = ADD + "remotetec/"
    method(tec + "ChooseRegionActivity", "initData").guarded("ir", "RemoteTec;->init(", "->GetSupportedRegion(")
    method(tec + "ChooseDeviceTypeActivity", "initData").guarded("ir", "->GetSupportedDevice(")
    method(tec + "ChooseBrandActivity", "initData").guarded("ir", "->GetSupportedBrand(")
    for cls, name in ((tec + "TecTestActivity", "initData"), (tec + "TecTestActivity", "onClick"), ("aa0", "onClick")):
        method(cls, name).guarded("ir", "RemoteTec;->InteractiveSearch(")
    method("o50", "onClick").guarded("ir", "RemoteTec;->PrepareInteractiveSearch(")
    method("o000O00O", "onClick").guarded("ir", "RemoteTec;->GetMasterKey(")
    method("i20", "onSuccess").guarded("ir", "RemoteTec;->GetMasterKey(")
    method("h50", "onClick").guarded("ir", "const-class p1, L" + UI + "share/ShareCodeActivity;")
    for name in ("GetMasterKey", "GetServerTimestamp", "GetSupportedBrand", "GetSupportedDevice",
                 "GetSupportedRegion", "InteractiveSearch", "PrepareInteractiveSearch", "UserRegister"):
        request = method("www/thl/mvp/remotetec/RemoteTec", name)
        request.require("Catalogue;->executeIr(")
        request.reject(r"Request;->execute\(")


def origins():
    # The shared download must preserve the producer's codeType (1 IR, 3 BT)
    # for both the inline decode endpoint and the legacy URL, including retries.
    for cls, name, value in (("oOOO00o0", "OooO0O0", "3"), (ADD + "bt/BtBrandsActivity", "OooOoO0", "3"),
                             (IR + "IrCheckCodeActivity", "onClick", "1"),
                             (IR + "IREmitterSettingsEActivity", "onClick", "1")):
        route = method(cls, name)
        route.require("/IrFillDeviceMsgActivity;", '"codeType"', "Ls00;->OooO0o0(Ljava/lang/String;I)V")
        if name != "OooOoO0":
            route.guarded("ir" if value == "1" else "bt", "/IrFillDeviceMsgActivity;")
        # The emitter reuses v4=1 from the beginning of its click handler.
        extra = re.search(r'const-string (\w+), "codeType"\n(?:const/4 .*\n)?'
                          r'invoke-virtual \{\w+, \1, (\w+)\}, Ls00;->OooO0o0', route.live)
        constants = re.findall(rf"const/4 {extra[2]}, (0x\w+)", route.live[:extra.end()]) if extra else []
        check(constants and constants[-1] == "0x" + value,
              f"{cls}: wrong codeType (expected {value})")
    fill = IR + "IrFillDeviceMsgActivity"
    method(fill, "initData").require('"codeType"', "->getIntExtra(", "->OooO:I")
    click = method(fill, "onClick")
    click.require("->OooO:I", "const/4 v0, 0x3", "if-eq p1, v0, :catalogue_bt", "const/4 v0, 0x1",
                  "if-ne p1, v0, :catalogue_unknown", 'const-string v0, "ir"', "goto :catalogue_check",
                  'const-string v0, "bt"', "move-object v9, v0", "{p0, v0}, " + POLICY + "allow(")
    # Force the two codeType comparisons and inspect which key reaches allow.
    # A swapped label, missing jump or fall-through on unknown input must fail.
    is_bt = click.ops.index("if-eq p1, v0, :catalogue_bt")
    not_ir = click.ops.index("if-ne p1, v0, :catalogue_unknown")
    for origin, expected in ((1, ["ir"]), (3, ["bt"]), (-1, [])):
        path = click.walk({is_bt: origin == 3, not_ir: origin != 1})
        keys = re.findall(r'const-string v0, "(ir|bt)"', path)
        check(keys == expected and (POLICY + "allow(" in path) == bool(expected),
              f"{fill}: codeType {origin} reaches {keys}, expected {expected}")
    click.guarded(None, "api/decode_keys/", "->GETCODEMSG:", "Catalogue;->execute(")
    check(click.live.count("v9}, Lorg/local/x2/Catalogue;->execute(") == 2, "Lost IR/BT retry origin")
    click.reject(r"Request;->execute\(")
    edit = UI + "device/edit/key/"
    repair = method(edit + "KeyEditActivity", "onClick")
    repair.require("->codeType:I", "0x3", "if-ne ", '"bt"', '"ir"', POLICY + "allow(", "->catalogue:")
    repair.guarded(None, "/FixKeyDialog;-><init>")
    for cls, name, site in ((edit + "FixKeyDialog", "onViewCreated", "->FILTERFIXCODE:"),
                            ("ee", "onClick", "->GETFIXCODE:")):
        action = method(cls, name)
        action.require("->catalogue:", POLICY, site, "Catalogue;->execute(")
        action.guarded(None, site, "Catalogue;->execute(")


def backup(src):
    method(SET, "onClick").require("->tv_backup:I", "if-ne ", "{p0}, Lorg/local/x2/BackupActivity;->open(Landroid/app/Activity;)V")
    ordered("BackupActivity", src["BackupActivity"], "public static void open(Activity activity)",
            'if (!FeaturePolicy.allow(activity, "backup")) return;', "if (!new BackupSession().connected())",
            "activity.startActivity(", 'FeaturePolicy.allow(this, "backup")')
    ordered("BackupSession", src["BackupSession"], '"org.local.x2.StockHub"', "port.identity() != null",
            'FeaturePolicy.enabled("backup")')
    hub = "org/local/x2/StockHub"
    reply = "Lorg/local/x2/HubPort$Reply;"
    check(".implements Lorg/local/x2/HubPort;" in (SMALI / (hub + ".smali")).read_text().splitlines(),
          "StockHub must implement HubPort")
    for sig in ("identity()Ljava/lang/String;", f"read(Ljava/lang/String;I{reply})V",
                f"write(Ljava/lang/String;Ljava/lang/String;{reply})V", f"sync({reply})V", "cancel()V"):
        check(sig in methods(hub), f"StockHub: missing HubPort method {sig}")
    method(hub, "identity").require("Lq90;->OooO0Oo:Z", "if-eqz", "Ls10;->OooOOOO()Z", "if-eqz", "->mac:")
    for name in ("read", "write", "sync"):
        method(hub, name).require("StockHub;->begin(")
    ordered("X2Frames", src["X2Frames"], "public static List<byte[]> edit(List<byte[]> frames, boolean ",
            "public static List<byte[]> input(List<byte[]> frames, String ")
    method(hub + "$Sets", "encode").require("X2Frames;->edit(", "X2Frames;->input(")
    # Do not scan the unused stock backup activities themselves. The new bridge
    # may use local serializers/getters/setters but never the server/UI path.
    for path in (SMALI / "org/local/x2").glob("StockHub*.smali"):
        cls = path.relative_to(SMALI).with_suffix("").as_posix()
        forbid(cls, code(cls), r"(?i)restoreFactoryModel|CheckCanAdd|/backup/ui/|/Urls;->|okgo/|okhttp|https?://")
    forbid(SET, code(SET), r"/backup/ui/|CheckCanAdd")
    for name, body in src.items():
        forbid(name, body, r"(?i)restoreFactoryModel|CheckCanAdd|backup[./]ui[./]|www[./]romateck|okgo[./]|okhttp")


def main():
    src = java_sources()
    for test in (preferences, resources, privacy, api_hooks, updates, vendors, catalogues, origins, backup):
        try:
            if test in (preferences, resources, backup):
                test(src)
            else:
                test()
        except (OSError, KeyError, ValueError, ET.ParseError) as error:
            ERRORS.append(f"{test.__name__}: {error}")
    if ERRORS:
        for message in ERRORS:
            print("error:", message, file=sys.stderr)
        return 1
    print("Verified X2 policy, resources, privacy, manual updates, vendors, IR/BT dispatch and local backup hooks")
    return 0


if __name__ == "__main__":
    sys.exit(main())
