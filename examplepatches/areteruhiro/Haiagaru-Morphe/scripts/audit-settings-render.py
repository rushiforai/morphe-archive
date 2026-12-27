"""Exercise real Japanese settings UI. Clears only the parityaudit test packages."""
import argparse,json,pathlib,re,subprocess,time,xml.etree.ElementTree as ET
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument("serial")
parser.add_argument("--aapt2",default="aapt2")
parser.add_argument("--apk-pattern",default="build/parity-black-final-{version}.apk")
parser.add_argument("--output",default="build/settings-render-audit")
args=parser.parse_args()
A=["adb","-s",args.serial]
OUT=pathlib.Path(args.output);OUT.mkdir(parents=True,exist_ok=True)
REMOTE="/data/local/tmp/haiagaru-parity-settings-audit.xml"
def resource_id(version):
    apk=args.apk_pattern.format(version=version)
    dump=subprocess.check_output([args.aapt2,"dump","resources",apk],encoding="utf8",errors="replace")
    match=re.search(r"resource (0x[0-9a-fA-F]+) (?:[^\s:]+:)?xml/haiagaru_settings_index\b",dump)
    if not match:raise RuntimeError("settings index resource missing: "+apk)
    return match.group(1)
def adb(*args):
    return subprocess.check_output(A+list(args),encoding="utf8",errors="replace",timeout=45).strip()
def nodes():
    subprocess.run(A+["shell","uiautomator","dump",REMOTE],check=True,timeout=45,
                   stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
    xml=adb("exec-out","cat",REMOTE)
    return [n.attrib for n in ET.fromstring(xml[xml.index("<?xml"):]).iter("node")]
def label(n):return n.get("text") or n.get("content-desc") or ""
def tap(rows,s):
    for n in rows:
        if label(n)==s:
            x,y,X,Y=map(int,re.findall(r"\d+",n["bounds"]))
            if X>x and Y>y:
                adb("shell","input","tap",str((x+X)//2),str((y+Y)//2))
                time.sleep(2)
                return True
    return False
def shot(v,stage):
    (OUT/f"settings-direct-{v}-{stage}.png").write_bytes(subprocess.check_output(A+["exec-out","screencap","-p"]))
results=[]
for v in ("191","226","242"):
    pkg="app.haiagaru.verify.parityaudit"+v
    rec={"version":v,"checks":[]}
    try:
        resource=resource_id(v)
        if "package:" not in adb("shell","pm","path",pkg):
            raise RuntimeError("isolated package is not installed")
        adb("shell","am","force-stop",pkg)
        adb("shell","pm","clear",pkg)
        adb("shell","am","start","-n",pkg+"/jp.syoboi.a2chMate.activity.SettingActivity",
            "--ei","preferenceXml",resource)
        time.sleep(5)
        opened=False
        for _ in range(18):
            rows=nodes();words=[label(n) for n in rows]
            if "スレッド・HOME" in words:
                opened=True;break
            if any(tap(rows,b) for b in ("送信しない","今は変更しない","あとで","閉じる","キャンセル")):
                continue
            if tap(rows,"Haiagaru設定"):continue
            time.sleep(2)
        shot(v,"home")
        if not opened:raise AssertionError("settings home missing: "+repr(words[:12]))
        rec["checks"].append("Haiagaru settings rendered from native index")
        if not tap(rows,"スレッド・HOME"):raise AssertionError("thread category not clickable")
        rows=nodes();words=[label(n) for n in rows];shot(v,"thread")
        if not any("表示" in w or "フィルター" in w or "自動リロード" in w for w in words):
            raise AssertionError("thread category missing: "+repr(words[:15]))
        rec["checks"].append("thread category rendered")
        adb("shell","input","keyevent","4");time.sleep(2)
        rows=nodes()
        if "スレッド・HOME" not in [label(n) for n in rows]:raise AssertionError("back did not restore settings")
        rec["checks"].append("back restores settings home")
        rec["status"]="passed"
    except Exception as e:rec.update(status="failed",error=str(e))
    finally:adb("shell","am","force-stop",pkg)
    results.append(rec)
    print(json.dumps(rec,ensure_ascii=False),flush=True)
try:adb("shell","rm",REMOTE)
except Exception:pass
(OUT/"settings-direct.json").write_text(json.dumps(results,ensure_ascii=False,indent=2),encoding="utf8")
