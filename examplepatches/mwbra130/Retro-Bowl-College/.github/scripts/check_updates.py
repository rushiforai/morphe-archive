#!/usr/bin/env python3
"""Track app versions from Google Play only; third-party APK mirrors are not version fallbacks."""
import datetime,json,os,re,time,urllib.request
from pathlib import Path
from google_play_scraper import app as play_app
API=os.environ.get("GITHUB_API_URL","https://api.github.com").rstrip("/")
PUBLIC=os.environ["PUBLIC_REPO"].strip(); PRIVATE=os.environ["PRIVATE_REPO"].strip()
TOKEN=os.environ["GITHUB_TOKEN"].strip(); PRIVATE_TOKEN=os.environ["PRIVATE_TOKEN"].strip()

def numbers(v): return [int(x) for x in re.findall(r"\d+",str(v).lstrip("vV"))]
def date_version(ns):
    if len(ns)!=1 or not 20200101<=ns[0]<=20991231:return None
    s=str(ns[0])
    try:return datetime.date(int(s[:4]),int(s[4:6]),int(s[6:8]))
    except ValueError:return None
def compare(old,new):
    a,b=numbers(old),numbers(new)
    if not a or not b:return 0
    da,db=date_version(a),date_version(b)
    if da and db:return (db>da)-(db<da)
    n=max(len(a),len(b));a=tuple(a+[0]*(n-len(a)));b=tuple(b+[0]*(n-len(b)))
    return (b>a)-(b<a)
def size_label(old,new):
    a,b=numbers(old),numbers(new);da,db=date_version(a),date_version(b)
    if da and db:
        days=(db-da).days
        return "update: huge" if days>=365 else "update: large" if days>=180 else "update: medium" if days>=60 else "update: small"
    if len(a)==len(b)==1:
        jump=b[0]-a[0]
        return "update: huge" if jump>=500 else "update: large" if jump>=100 else "update: medium" if jump>=25 else "update: small"
    return "update: large" if b[0]>a[0] else "update: medium" if len(a)>1 and len(b)>1 and b[1]>a[1] else "update: small"
def latest_play(package):
    last=None
    for attempt in range(3):
        try:
            result=play_app(package,lang="en",country="us")
            version=str(result.get("version","")).strip()
            if not version or "varies" in version.lower() or not re.search(r"\d",version):raise ValueError("Play Store returned no usable version")
            return version
        except Exception as exc:
            last=exc
            if attempt<2:time.sleep(2*(attempt+1))
    raise RuntimeError(f"Google Play lookup failed after three attempts: {last}")
def github(repo,token,path,method="GET",body=None):
    raw=json.dumps(body).encode() if body is not None else None
    req=urllib.request.Request(API+"/repos/"+repo+path,data=raw,method=method,headers={
      "Authorization":"Bearer "+token,"Accept":"application/vnd.github+json","Content-Type":"application/json",
      "User-Agent":"morphe-play-store-checker","X-GitHub-Api-Version":"2022-11-28"})
    with urllib.request.urlopen(req,timeout=25) as response:
        raw=response.read();return json.loads(raw) if raw else {}
def load_metadata():
    local=Path("patches-list.json")
    if local.exists():data=json.loads(local.read_text(encoding="utf-8"))
    else:
        release=github(PUBLIC,TOKEN,"/releases/latest");data=None
        for asset in release.get("assets",[]):
            if asset.get("name")=="patches-list.json":
                with urllib.request.urlopen(asset["browser_download_url"],timeout=30) as response:data=json.loads(response.read())
                break
        if data is None:raise RuntimeError("patches-list.json missing from checkout and latest release assets")
    if not isinstance(data,dict) or not isinstance(data.get("patches"),list):raise ValueError("Invalid patches-list.json structure")
    return data
def collect_apps(data):
    apps={}
    for patch in data["patches"]:
        for cp in patch.get("compatiblePackages") or []:
            package=cp.get("packageName");versions=[t.get("version") for t in cp.get("targets") or [] if t.get("version")]
            if not package or not versions:continue
            supported=max(versions,key=lambda v:tuple(numbers(v)))
            name=cp.get("name") or package
            if package not in apps or compare(apps[package][1],supported)<0:apps[package]=(name,supported)
    return apps
def main():
    apps=collect_apps(load_metadata())
    open_issues=github(PRIVATE,PRIVATE_TOKEN,"/issues?state=open&per_page=100")
    verified=failed=created=0
    for package,(name,supported) in apps.items():
        try:latest=latest_play(package);verified+=1
        except Exception as exc:
            failed+=1;print(f"UNVERIFIED {name} ({package}): {exc}");continue
        store=f"https://play.google.com/store/apps/details?id={package}"
        print(f"{name}: supported={supported}; Play Store={latest}")
        if compare(supported,latest)>=1:continue
        if any(f"({package})" in item.get("title","") for item in open_issues):continue
        label=size_label(supported,latest)
        issue=github(PRIVATE,PRIVATE_TOKEN,"/issues","POST",{
          "title":f"Update {name} ({package}) to v{latest}","labels":["app-update",label],
          "body":f"### Google Play update detected\n\n- **App:** {name}\n- **Package:** {package}\n- **Currently supported:** {supported}\n- **Play Store version:** {latest}\n- **Source:** [Google Play listing]({store})\n- **Update size:** {label}\n\nGoogle Play is the sole version source. Apps unavailable there are reported as unverified; third-party APK sites are not used as substitutes."})
        open_issues.append(issue);created+=1;print(f"Created private tracker issue #{issue.get('number')}")
    print(f"Summary: {verified} verified, {failed} unverified, {created} update issues created, {len(apps)} apps.")
    if verified==0:raise SystemExit("No app versions could be verified from Google Play.")
if __name__=="__main__":main()
