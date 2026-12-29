"""Produce the host-side Maven version-candidate CSV. A candidate is not a compatibility decision."""
import csv
import json
import re
import sys
import urllib.request
import xml.etree.ElementTree as ET
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from urllib.parse import unquote

CENTRAL = 'https://repo.maven.apache.org/maven2'
GOOGLE = 'https://dl.google.com/dl/android/maven2'
PRERELEASE = re.compile(r'(alpha|beta|rc|snapshot|preview|milestone|dev|eap|nightly|[-.]m[0-9])', re.I)
NUMERIC = re.compile(r'\d+(?:\.\d+)*\Z')
COMPONENT = re.compile(r'[A-Za-z0-9_][A-Za-z0-9_.-]*\Z')
GOOGLE_GROUPS = ('androidx', 'android.arch', 'com.android', 'com.google.android.material',
                 'com.google.android.gms', 'com.google.android.play', 'com.google.firebase',
                 'com.google.gms', 'com.google.mlkit')
# Older ANTLR2 dated build is not a major version (upstream released 2.7.7 in 2006).
# Match that withdrawn-as-an-upgrade identifier only, not dates used legitimately by other GAs.
# Source: https://www.antlr3.org/download (ANTLR v2)
LEGACY_DATED_CANDIDATES = {('antlr', 'antlr'): {'20030911'}}
FIELDS = ('group','artifact','resolved','latest_stable_candidate','source','error')

def registries(group):
    first_google = any(group == prefix or group.startswith(prefix + '.') for prefix in GOOGLE_GROUPS)
    return (GOOGLE, CENTRAL) if first_google else (CENTRAL, GOOGLE)

def latest(data, ga=None):
    tree = ET.fromstring(data)
    stable = [s.strip() for e in tree.findall('./versioning/versions/version')
              if (s := e.text) and s.strip() and not PRERELEASE.search(s)]
    legacy = LEGACY_DATED_CANDIDATES.get(ga)
    if legacy:
        # If the registry reports only the old build, report that evidence rather than invent a release.
        stable = [s for s in stable if s not in legacy] or stable
    if not stable:
        return ''
    # Numeric Android/Gradle versions are orderable even if metadata republishes an older release.
    if all(NUMERIC.fullmatch(s) for s in stable):
        return max(stable, key=lambda s: tuple(int(i) for i in s.split('.')))
    release = (tree.findtext('./versioning/release') or '').strip()
    return release if release in stable else stable[-1]

def fetch(url):
    with urllib.request.urlopen(url, timeout=12) as src:
        data = src.read(2**20 + 1)
    if len(data) > 2**20:
        raise ValueError('metadata too large')
    return data

def lookup(ga, read=fetch):
    group, artifact = ga
    if any(not COMPONENT.fullmatch(x) for x in (group, artifact)) or '..' in group:
        raise ValueError('unexpected Maven group:artifact syntax')
    path = f'{group.replace(".", "/")}/{artifact}/maven-metadata.xml'
    errors = []
    for base in registries(group):
        url = f'{base}/{path}'
        try:
            candidate = latest(read(url), ga)
            if candidate:
                return candidate, url, '; '.join(errors) if errors else ''
            errors.append(f'{base}: no stable versions listed')
        except (OSError, ValueError, ET.ParseError) as ex:
            errors.append(f'{base}: {type(ex).__name__} {getattr(ex, "code", "")}'.strip())
    return '', '', '; '.join(errors)

# Never upload raw Gradle graph/request strings: these can include local paths.
# The published CSV contains only logical names and resolved module coordinates.
CONFIG = re.compile(r'(?:settings-buildscript/plugins/classpath|(?:project|buildscript):[A-Za-z0-9_:.@-]*/[A-Za-z0-9_.@-]+)\Z')
MODULE_PART = re.compile(r'[A-Za-z0-9_][A-Za-z0-9_.+@#-]{0,299}\Z')

def configuration_versions(path, output, expected_patcher):
    graph = json.loads(path.read_text())
    if graph.get('failures') != []:
        raise ValueError('Incomplete Gradle configuration inventory')
    rows, coords, compiled = set(), set(), set()
    def public_label(s, pattern):
        if not isinstance(s, str) or not pattern.fullmatch(s) or '..' in s:
            raise ValueError('Unexpected identifier in configuration inventory')
        return s
    def module(node):
        return tuple(public_label(node[k], MODULE_PART) for k in ('group','name','version'))
    for label, record in graph['configurations'].items():
        public_label(label, CONFIG)
        status=record['status']
        if status not in ('resolved','not-resolvable'):
            raise ValueError('Incomplete configuration '+label)
        rows.add((label,status,'','','','',''))
        for edge in record.get('edges',[]):
            selected=edge.get('selected',{})
            if 'group' not in selected: continue
            g,a,v=module(selected)
            coords.add((g,a,v))
            parent=edge['parent']
            # Non-module roots/projects are represented by the configuration itself,
            # never their display names or file-system paths.
            owner=':'.join(module(parent)) if 'group' in parent else '(project)'
            rows.add((label,status,owner,g,a,v,'constraint' if edge['constraint'] else 'dependency'))
            if label=='project:patches/compileClasspath' and (g,a)==('io.github.morpheapp','morphe-patcher'):
                compiled.add(v)
    if compiled != {expected_patcher}:
        raise ValueError('Compile classpath does not match the Patcher catalog')
    with output.open('w',encoding='utf-8',newline='') as f:
        w=csv.writer(f);w.writerow(('configuration','status','owner','group','artifact','selected','kind'));w.writerows(sorted(rows))
    return coords

def report(root, read=fetch, graph=None, expected_patcher=None):
    coords=set()
    for p in root.glob('*.json'):
        for m in json.loads(p.read_text())['manifests'].values():
            for x in m['resolved'].values():
                u=x.get('package_url','')
                if u.startswith('pkg:maven/'):
                    ga,v=unquote(u[10:]).split('@',1)
                    g,a=ga.split('/',1)
                    coords.add((g,a,v.split('?')[0]))
    if not coords:
        raise ValueError('No Maven coordinates resolved')
    if graph is not None:
        coords |= configuration_versions(graph, root/'configuration-versions.csv',expected_patcher)
    keys=sorted({(g,a) for g,a,_ in coords})
    with ThreadPoolExecutor(max_workers=8) as pool:
        metadata=dict(zip(keys,pool.map(lambda ga: lookup(ga,read),keys)))
    rows=[(*c,*metadata[c[:2]]) for c in sorted(coords)]
    with (root/'maven-version-audit.csv').open('w',encoding='utf-8',newline='') as stream:
        writer=csv.writer(stream);writer.writerow(FIELDS);writer.writerows(rows)
    print('Resolved coordinates:',len(rows),'Metadata found:',sum(bool(r[3]) for r in rows))
    return rows

if __name__ == '__main__':
    graph=Path(sys.argv[2]) if len(sys.argv)>2 else None
    if graph:
        import tomllib
        catalog=tomllib.loads(Path('gradle/libs.versions.toml').read_text())
        expected=catalog['versions']['morphe-patcher']
    else:
        expected=None
    report(Path(sys.argv[1]) if len(sys.argv)>1 else Path('dependency-graph-reports'),graph=graph,expected_patcher=expected)
