"""Official metadata and per-edge adoption evidence, without writing the build or its locks."""
import argparse
import collections
import concurrent.futures
import csv
import json
import re
import subprocess
import time
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path

CENTRAL = "https://repo.maven.apache.org/maven2/"
GOOGLE = "https://dl.google.com/dl/android/maven2/"
NPM = "https://registry.npmjs.org/"
GITHUB = "https://api.github.com/repos/MorpheApp/"
# Numeric GA; known distribution classifiers remain separate. Other labels are not assumed GA.
def stable(version):
    m = re.fullmatch(r"([0-9]+(?:[.][0-9]+)*)(?:[.-](Final|GA|RELEASE|jre|android|[0-9]+))?", version, re.I)
    if not m:
        return None
    suffix = (m[2] or "").lower()
    number = tuple(map(int, m[1].split(".")))
    return (number, int(suffix) if suffix.isdecimal() else 0, suffix if suffix in ("jre", "android") else "")

def fetch(url):
    for attempt in range(2):
        try:
            req = urllib.request.Request(url, headers={"User-Agent":"nicoid-release-toolchain-audit/1"})
            with urllib.request.urlopen(req, timeout=25) as r:
                return r.read(8 * 1024 * 1024), ""
        except urllib.error.HTTPError as error:
            reason = "HTTP " + str(error.code)
            if error.code in (400,401,403,404,410): break
        except OSError as error:
            reason = type(error).__name__
        if not attempt: time.sleep(0.4)
    return b"", reason

def write(path, header, rows):
    with path.open("w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(header)
        w.writerows(rows)

def module_versions(ga):
    g, a = ga
    if g in ("software.morphe.patches", "software.morphe", "app.morphe", "io.github.morpheapp") and ("patch" in a):
        repo = "morphe-patches-gradle-plugin" if "plugin" in a else "morphe-patcher"
        url = GITHUB + repo + ("/tags?per_page=100" if repo.endswith("-plugin") else "/releases/latest")
        data, error = fetch(url)
        if data:
            resp = json.loads(data)
            tags = [r["name"] for r in resp] if isinstance(resp, list) else [resp["tag_name"]]
            return [x.lstrip("v") for x in tags], url, ""
        # Ordinary public Git refs are an independent official route when the
        # anonymous GitHub API rate limit is reached. No pushes/credentials.
        git_url = "https://github.com/MorpheApp/" + repo + ".git"
        try:
            proc = subprocess.run(["git", "-c", "credential.helper=", "-c", "http.extraHeader=",
                                   "ls-remote", "--refs", "--tags", git_url],
                                  capture_output=True, text=True, timeout=35, check=True)
            tags = [line.split("refs/tags/", 1)[1].strip().lstrip("v")
                    for line in proc.stdout.splitlines() if "refs/tags/" in line]
            if tags: return tags, git_url, ""
        except (OSError, subprocess.SubprocessError):
            pass
        return [], url, error or "empty Git refs"
    if ga == ("antlr", "antlr"):
        # Maven also indexes old date-stamped development drops as integers.
        url = "https://www.antlr2.org/"
        data, error = fetch(url)
        m = re.search(rb"Latest version is\s*(?:<[^>]+>\s*)*([0-9]+(?:\.[0-9]+)+)", data, re.I)
        if m: return [m[1].decode()], url, ""
        # Fall back to semantic releases from the actual ANTLR 2 coordinate.
        url = CENTRAL + "antlr/antlr/maven-metadata.xml"
        data, error = fetch(url)
        vs = [x.text for x in ET.fromstring(data).findall("versioning/versions/version")
              if x.text and re.fullmatch(r"2[.][0-9.]+", x.text)] if data else []
        return vs, url, "" if vs else error or "no ANTLR 2 releases"
    if ga == ("net.sf.kxml", "kxml2"):
        # Its old XML omits 2.3.0, but the primary directory lists all shipped versions.
        url = CENTRAL + "net/sf/kxml/kxml2/"
        data, error = fetch(url)
        vs = [v.decode() for v in re.findall(rb'href="([0-9]+(?:[.][0-9]+)+)/"', data)]
        return vs, url, "" if vs else error or "no listed kxml releases"
    if g.startswith("com.github.MorpheApp"):
        owner_repo = "smali" if g == "com.github.MorpheApp.smali" else urllib.parse.quote(a, safe="")
        return [], "https://github.com/MorpheApp/" + owner_repo, "retain the commit selected by Patcher; refresh with its owning release"
    if not re.fullmatch(r"[\w.-]+",g) or not re.fullmatch(r"[\w.-]+",a):
        return [], "", "invalid coordinate"
    path = g.replace(".","/") + "/" + a + "/maven-metadata.xml"
    google = g == "androidx" or g.startswith(("androidx.", "com.android", "com.google.android", "com.google.testing.platform"))
    registries = [GOOGLE, CENTRAL] if google else [CENTRAL, GOOGLE]
    if g == "org.gradle": registries.insert(0,"https://repo.gradle.org/gradle/libs-releases/")
    errors = []
    for base in registries:
        url = base + path
        raw, error = fetch(url)
        if raw:
            try:
                vs = [x.text for x in ET.fromstring(raw).findall("versioning/versions/version") if x.text]
                if vs: return vs, url, ""
            except ET.ParseError: error = "invalid metadata"
        errors.append(url + ": " + (error or "no versions"))
    return [], "", "; ".join(errors)

def maven(a):
    graph = json.loads(a.graph.read_text())
    coords = collections.defaultdict(set)
    for cfg, result in graph["configurations"].items():
        for edge in result.get("edges", []):
            node = edge.get("selected", {})
            if not node.get("group"): continue
            c = (node["group"],node["name"],node["version"])
            p = edge["parent"]
            parent = p.get("project") if "project" in p else ":".join((p["group"],p["name"],p["version"]))
            coords[c].add((cfg,parent,edge["requested"],edge.get("constraint",False)))
    if not coords: raise ValueError("empty dependency inventory")
    keys = sorted({c[:2] for c in coords})
    with concurrent.futures.ThreadPoolExecutor(8) as ex:
        versions = dict(zip(keys, ex.map(module_versions,keys)))
    rows, edges = [], []
    for (g,n,v), parents in sorted(coords.items()):
        vs,url,error = versions[(g,n)]
        st = stable(v)
        lane = st[2] if st else ""
        candidates = [(stable(w),w) for w in vs if stable(w) and stable(w)[2] == lane]
        latest = max(candidates)[1] if candidates else ""
        fork_pins = {
            ("com.github.MorpheApp", "ARSCLib"): ("ARSCLib", "07bc67108bf417ee768a0cb0ecc5eae3217d5dab"),
            ("com.github.MorpheApp.smali", "smali"): ("smali", "a68ae1212f05b36b47c7dd6c2deac2afe55a0958"),
            ("com.github.MorpheApp.smali", "smali-util"): ("smali", "a68ae1212f05b36b47c7dd6c2deac2afe55a0958"),
            ("com.github.MorpheApp.smali", "smali-dexlib2"): ("smali", "a68ae1212f05b36b47c7dd6c2deac2afe55a0958"),
        }
        pin = fork_pins.get((g,n))
        if pin and len(v) >= 10 and pin[1].startswith(v):
            url, error, latest = "https://github.com/MorpheApp/" + pin[0] + "/commit/" + pin[1], "", ""
            decision = "retain Patcher-owned immutable fork commit; not a semver release"
        elif (g,n,v) == ("com.google.guava","listenablefuture","9999.0-empty-to-avoid-conflict-with-guava"):
            url, latest = CENTRAL+"com/google/guava/listenablefuture/"+v+"/listenablefuture-"+v+".pom", ""
            decision = "retain Guava-owned empty conflict sentinel; do not replace with the standalone API"
        elif error or not latest: decision = "retain: upstream pin/metadata unresolved; review upstream"
        elif v == latest or (st and st == stable(latest)): decision = "retain: latest stable on this distribution track"
        elif st and stable(latest)<st: decision = "retain: published metadata does not establish a newer stable version"
        elif g == "org.jetbrains.kotlin": decision = "hold Kotlin family together until CodeQL and Morphe support the newer compiler"
        elif g == "org.jetbrains.kotlinx": decision = "keep compiler/plugin parent's coroutines or serialization family; independent kotlinx release track, not the Kotlin compiler"
        elif g.startswith(("com.android", "androidx.databinding")): decision = "retain AGP graph; update the owning plugin first and rebuild"
        else: decision = "retain resolved version; test an owning dependency upgrade before overriding transitive ABI"
        rows.append([g,n,v,latest,len(parents),decision,url,error])
        edges.extend([g,n,v,*p] for p in sorted(parents))
    write(a.output/"maven-resolved.csv",["group","module","resolved","latestStableCandidate","edgeCount","decision","officialSource","lookupGap"],rows)
    write(a.output/"maven-edges.csv",["group","module","selected","configuration","parent","requested","constraint"],edges)
    print(f"Gradle: {len(rows)} selected module versions; {len(edges)} incoming edges; {sum(bool(r[-1]) for r in rows)} source/pin exceptions.")

def npm(a):
    pkgs = json.loads(a.lock.read_text())["packages"]
    out = json.loads(a.outdated.read_text()); edges = []
    if "error" in out: raise ValueError(out["error"].get("code"))
    def npmname(loc): return loc.rsplit("node_modules/",1)[-1]
    names = sorted({npmname(k) for k,entry in pkgs.items() if "node_modules/" in k and not entry.get('link') and not entry.get("resolved","").startswith("git+")})
    def lookup(n):
        url = NPM+urllib.parse.quote(n,safe="@")+"/latest"
        raw,error = fetch(url)
        return (json.loads(raw)["version"] if raw else "",url,error)
    with concurrent.futures.ThreadPoolExecutor(8) as ex:
        latest = dict(zip(names,ex.map(lookup,names)))
    for n, entries in sorted(out.items()):
        for e in entries if isinstance(entries,list) else [entries]:
            par = e.get("dependedByLocation","")
            source = pkgs.get(par,{})
            ranges = ["%s:%s"%(kind,source[kind][n]) for kind in ("dependencies","optionalDependencies","peerDependencies","devDependencies") if n in source.get(kind,{})]
            current,wanted,lat = e.get("current",""),e.get("wanted",""),e.get("latest","")
            if not current: reason = "optional peer absent; no install required"
            elif current == wanted: reason = "highest allowed by current parent/overrides; update parent first"
            elif n=="marked" and current.startswith("15.") and pkgs.get("node_modules/semantic-release",{}).get("dependencies",{}).get("marked") == "^15.0.0":
                reason = "other parent semantic-release requires ^15.0.0; peer alone permits newer"
            else: reason = "in-range change: review parent and strict npm update"
            edges.append([n,current,wanted,lat,par,source.get("version","root"),";".join(ranges),reason])
    rows = []
    for loc,p in sorted(pkgs.items()):
        if "node_modules/" not in loc: continue
        n = npmname(loc)
        value,url,err = latest.get(n,("","",""))
        if p.get("link"): value,url,reason=pkgs[p["resolved"]]["version"],p["resolved"],"private fail-closed npm publication stub"
        elif p.get("resolved","").startswith("git+"): url,reason=p["resolved"],"reviewed immutable Git commit"
        elif err: reason="registry lookup unresolved"
        elif value == p.get("version"): reason="current npm latest"
        else: reason="see parent edge constraints; no incompatible override"
        rows.append([n,loc,pkgs[p["resolved"]]["version"] if p.get("link") else p.get("version"),value,reason,url,err])
    write(a.output/"npm-locked.csv",["name","lockPath","resolved","registryLatest","decision","source","lookupGap"],rows)
    write(a.output/"npm-parent-differences.csv",["name","current","wanted","latest","parentPath","parentVersion","declaredRange","decision"],edges)
    print(f"npm: {len(rows)} lock locations; {len(out)} outdated names; {len(edges)} differing parent edges; {sum(bool(r[-1]) for r in rows)} lookup gaps.")

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    sub=parser.add_subparsers(dest="kind",required=True)
    m=sub.add_parser("maven"); m.add_argument("graph",type=Path)
    n=sub.add_parser("npm"); n.add_argument("lock",type=Path); n.add_argument("outdated",type=Path)
    for s in (m,n): s.add_argument("output",type=Path)
    args=parser.parse_args(); args.output.mkdir(exist_ok=True,parents=True)
    (maven if args.kind=="maven" else npm)(args)
