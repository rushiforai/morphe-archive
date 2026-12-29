#!/usr/bin/env python3
"""Read-only interoperability gate: identical MPP, verified official Desktop/Patcher JVM hosts.

Test pins describe CI inputs only, never runtime eligibility. No uploads, stock APK download,
public artifact/cache or release operation. An optional ephemeral API credential is isolated to
fixed official metadata requests; it is not inherited by runtime tools. All private outputs remain local.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import runpy
import subprocess
import sys
import tempfile
import time
from pathlib import Path
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
FIXTURE = HERE.parent / 'fixture/run.py'
STOCK = '17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce'
DESK = 'MorpheApp/morphe-desktop'
PATCH = 'MorpheApp/morphe-patcher'
APP = 'chikuwadon/nicoid-re-patches'
VERSION = r'(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)(?:-[0-9A-Za-z]+(?:\.[0-9A-Za-z]+)*)?'
PINS = json.loads((HERE / 'hosts.json').read_text())
PIN_STABLE = '2.9.1'
HASH = r'[0-9a-f]{64}'
CURL = ['curl', '--disable', '--fail', '--silent', '--show-error', '--location',
        '--proto', '=https', '--proto-redir', '=https', '--max-redirs', '5',
        '--retry', '2', '--connect-timeout', '10', '--max-time', '100']
# Optional ephemeral Actions read-only token; remove it before any JVM,
# Gradle, downloaded executable, or other child inherits the environment.
_METADATA_TOKEN = os.environ.pop('NICOID_PATCHER_METADATA_TOKEN', None)


def require(ok, why):
    if not ok:
        raise ValueError(why)


def sha(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def version(text):
    require(isinstance(text, str) and re.fullmatch(VERSION, text), 'unsupported version syntax')
    return text


def digest(text):
    require(isinstance(text, str) and re.fullmatch(HASH, text), 'missing trusted SHA-256')
    return text


def metadata(repo, suffix):
    # Fixed official API host/owner/path only. No redirect and no token in
    # arguments, logs or runtime child environment, even on HTTP failure.
    require(repo in (DESK, PATCH, APP) and suffix in ('latest', '?per_page=100'), 'invalid endpoint')
    url = f'https://api.github.com/repos/{repo}/releases' + ('/latest' if suffix == 'latest' else suffix)
    command = [x for x in CURL if x != '--location'] + ['--max-filesize', '4194304',
                '--write-out', '\n%{http_code}']
    def request(header=None):
        args = command + (['--header', '@-'] if header else []) + [url]
        result = subprocess.run(args, input=header, env={k:v for k,v in os.environ.items()
                                if k != 'NICOID_PATCHER_METADATA_TOKEN'}, stdout=subprocess.PIPE,
                                stderr=subprocess.PIPE, timeout=320)
        body, sep, code = result.stdout.rpartition(b'\n')
        require(sep and re.fullmatch(rb'[0-9]{3}', code), 'UNTESTED: official release metadata transport failed')
        return result.returncode, code, body
    rc, code, body = request()
    if (rc or code != b'200') and code in (b'403', b'429') and _METADATA_TOKEN is not None:
        require(re.fullmatch(r'[A-Za-z0-9_.-]{20,512}', _METADATA_TOKEN), 'invalid ephemeral metadata credential')
        rc, code, body = request(('Authorization: Bearer ' + _METADATA_TOKEN + '\n').encode('ascii'))
    require(not rc and code == b'200', f'UNTESTED: official release metadata HTTP {code.decode("ascii")}')
    return json.loads(body)


def channels(repo, releases=None):
    stable = metadata(repo, 'latest')
    require(not stable['draft'] and not stable['prerelease'], 'unpublished/stale stable')
    # GitHub sorts by creation time, not semantic version. Select the most recently
    # published preview that is ahead of stable; historical prereleases are not a head.
    sv = version(stable['tag_name'].removeprefix('v'))
    require('-' not in sv, 'stable channel points to a prerelease')
    def base(v): return tuple(map(int, v.partition('-')[0].split('.')))
    previews = [r for r in (metadata(repo, '?per_page=100') if releases is None else releases)
                if not r['draft'] and r['prerelease'] and r.get('published_at') and
                base(version(r['tag_name'].removeprefix('v'))) > base(sv)]
    return [stable] + ([max(previews, key=lambda r: r['published_at'])] if previews else [])



def current_targets():
    """Current stable, previous published stable, and active preview; no legacy whitelist."""
    rows = metadata(PATCH, '?per_page=100')
    active = [version(r['tag_name'].removeprefix('v')) for r in channels(PATCH, rows)]
    stable = active[0]
    key = lambda v: tuple(map(int, v.split('.')))
    previous = []
    for row in rows:
        if row['draft'] or row['prerelease'] or not row.get('published_at'):
            continue
        v = version(row['tag_name'].removeprefix('v'))
        if '-' not in v and key(v) < key(stable):
            previous.append(v)
    require(previous, 'UNTESTED: previous official stable release not resolved')
    return list(dict.fromkeys([stable, max(previous, key=key), *active[1:]]))

def targets_for(mode):
    if mode=='baseline': return [PIN_STABLE]
    current=current_targets()
    return list(dict.fromkeys([*PINS,*current])) if mode=='full' else current

def asset(release, repo, name):
    v = version(release['tag_name'].removeprefix('v'))
    url = f'https://github.com/{repo}/releases/download/v{v}/{name}'
    rows = [x for x in release['assets'] if x['name'] == name and x['state'] == 'uploaded']
    require(len(rows) == 1 and rows[0]['browser_download_url'] == url, 'missing or unexpected official asset')
    d = rows[0].get('digest', '')
    require(isinstance(d, str) and d.startswith('sha256:'), 'no upstream release asset SHA-256')
    return url, digest(d[7:])


def fetch(cache, name, url, pin, limit):
    digest(pin)
    require('/' not in name and not name.startswith('.'), 'invalid cache file')
    target = cache / name
    if target.exists():
        require(sha(target) == pin, f'cache digest mismatch: {name}')
        return target
    with tempfile.NamedTemporaryFile(dir=cache, delete=False) as tmp:
        path = Path(tmp.name)
    try:
        subprocess.run(CURL + ['--max-filesize', str(limit), '-o', str(path), url], check=True, timeout=320)
        require(0 < path.stat().st_size <= limit and sha(path) == pin, f'unverified asset: {name}')
        os.replace(path, target)
    finally:
        path.unlink(missing_ok=True)
    return target


def host_version(path):
    with ZipFile(path) as z:
        member = 'app/morphe/patcher/version.properties'
        require(z.namelist().count(member) == 1 and z.getinfo(member).file_size < 4096, 'ambiguous engine metadata')
        m = re.findall(r'^version=([^\r\n]+)$', z.read(member).decode().replace('\r\n', '\n'), re.M)
        require(len(m) == 1, 'ambiguous embedded engine version')
        return version(m[0])


def manifest(mpp):
    with ZipFile(mpp) as z:
        member = 'META-INF/MANIFEST.MF'
        require(z.namelist().count(member) == 1 and z.getinfo(member).file_size < 16384, 'ambiguous MPP manifest')
        lines = z.read(member).decode().splitlines()
    def field(name):
        matches = [line[len(name)+2:] for line in lines if line.startswith(name + ': ')]
        require(len(matches) == 1, f'invalid {name}')
        return version(matches[0])
    return field('Version'), field('Patcher-Version')


def pinned(cache, target):
    desktop, pin = PINS[target]
    version(desktop)
    name = f'morphe-desktop-{desktop}-all.jar'
    path = fetch(cache, name, f'https://github.com/{DESK}/releases/download/v{desktop}/{name}', pin, 150 << 20)
    require(host_version(path) == target, 'pinned Desktop does not embed requested Patcher')
    return path


def resolve_maven(target, cache):
    # Only called for an exact published engine target lacking a verified matching Desktop.
    # No substitute version or unverified/fat-JAR fallback is ever supplied.
    from maven_runtime import resolve
    return resolve(target, cache)


def runtime_paths(runtime):
    if isinstance(runtime, Path):
        return (runtime,)
    paths = tuple(runtime.jars)
    require(paths and paths[0] == runtime.engine_jar and len(set(paths)) == len(paths)
            and all(isinstance(p, Path) and p.is_file() and p.suffix == '.jar' and os.pathsep not in str(p)
                    for p in paths), 'invalid verified Maven runtime classpath')
    # The resolver proves publisher hashes. Recheck its complete ordered receipt
    # against the bytes consumed here, including after an earlier host ran.
    receipt = runtime.receipt
    rows = receipt['classpath']
    require(len(rows) == len(paths) and len(runtime.artifact_hashes) == len(paths)
            and {r['coordinate'] for r in rows} == set(runtime.artifact_hashes),
            'incomplete verified Maven runtime receipt')
    for p, row in zip(paths, rows):
        h = digest(row['sha256'])
        require(row['file'] == p.name and row['bytes'] == p.stat().st_size
                and runtime.artifact_hashes.get(row['coordinate']) == h and sha(p) == h,
                'verified Maven runtime changed: '+p.name)
    identity = {k: receipt[k] for k in ('engine', 'nodes', 'edges', 'classpath', 'metadata')}
    graph_sha = hashlib.sha256(json.dumps(identity, sort_keys=True, separators=(',', ':')).encode()).hexdigest()
    require(graph_sha == runtime.graph_sha256 == receipt['graph_sha256']
            and receipt['root_sha256'] == rows[0]['sha256'], 'verified Maven runtime graph identity mismatch')
    return paths


def hosts(cache, targets):
    out = {v: pinned(cache, v) for v in targets if v in PINS}
    if set(targets) - out.keys():
        # Desktop and Patcher versions do not advance together. A previous Patcher stable
        # may require a historical official Desktop jar even when both active channels exist.
        rows=metadata(DESK, '?per_page=100')
        active=channels(DESK, rows)
        historical=sorted((r for r in rows if not r['draft'] and r.get('published_at')),
                          key=lambda r:r['published_at'],reverse=True)
        if all('-' not in v for v in set(targets)-out.keys()):
            historical.sort(key=lambda r:bool(r['prerelease']))  # keep newest first within each channel
        seen={v[0] for v in PINS.values()}
        extra=0
        for rel in active+historical:
            d = version(rel['tag_name'].removeprefix('v'))
            if d in seen: continue
            seen.add(d)
            name=f'morphe-desktop-{d}-all.jar'
            # An announced release with no matching binary is absence, not an integrity failure.
            # An advertised binary still must pass all existing URL/digest/version checks.
            if not any(a.get('name')==name for a in rel.get('assets',())): continue
            if rel not in active:
                if extra>=3: break  # bounded Desktop search; missing engine needs exact official Maven proof
                extra+=1
            url,pin=asset(rel,DESK,name)
            path=fetch(cache,name,url,pin,150 << 20)
            actual=host_version(path)
            if actual in targets:
                out.setdefault(actual,path)
            if not set(targets)-out.keys(): break
    missing = set(targets) - out.keys()
    for target in sorted(missing):
        try:
            rt = resolve_maven(target, cache)
            require(rt.receipt['source'] == 'official Maven', 'Maven runtime must be publisher-verified')
            require(host_version(rt.engine_jar) == target and rt.receipt['engine'] == target, 'Maven engine embedded version mismatch')
            runtime_paths(rt)
            out[target] = rt
        except (OSError, ValueError, KeyError, TypeError, AttributeError, subprocess.SubprocessError) as exc:
            raise ValueError(f'UNTESTED: upstream Patcher {target} has no matching verified Desktop or verified official Maven runtime: {exc}. Do not substitute an older version.') from exc
    require(set(targets) <= out.keys(), 'UNTESTED: incomplete verified Patcher host matrix')
    return out


def run_host(mpp, stock, runtime, work, prepared, ecj, engine, profile_case=False):
    app, behavior = manifest(mpp)
    classes = work / 'loader'; classes.mkdir()
    paths = runtime_paths(runtime)
    cp = os.pathsep.join(map(str, paths))
    runtime_args = ['--runtime', str(paths[0])]
    for dep in paths[1:]:
        runtime_args.extend(('--dependency', str(dep)))
    compiler = ['java', '-jar', str(ecj), '-8'] if ecj else ['javac']
    def javac(src, output, **kwargs):
        return subprocess.run(compiler + ['-proc:none', '-cp', cp, '-d', str(output), str(src)], **kwargs)
    javac(HERE/'LoadMPP.java', classes, check=True)
    subprocess.run(['java', '-cp', os.pathsep.join((str(classes), cp)),
                    'LoadMPP', str(mpp), app, behavior], check=True)
    fixture = [sys.executable, '-B', str(FIXTURE), *runtime_args, '--work', str(work/'fixture')]
    if engine in PINS:  # prior observations, not a capability rule for future hosts
        fixture += ['--expect', 'legacy' if engine in ('2.5.0', '2.8.2') else 'modern']
    if prepared: fixture += ['--prepared', str(prepared)]
    if ecj: fixture += ['--ecj', str(ecj)]
    fixture_log = subprocess.run(fixture, check=True, text=True, stdout=subprocess.PIPE).stdout
    print(fixture_log, end=''); trace = json.loads(fixture_log.splitlines()[-1])
    result = {'mpp_load': 'pass', 'fixture': 'pass', 'observed_fixture_route': trace['route'],
              'stock_apply': 'not run: no private stock supplied'}
    if profile_case and trace['route'] == 'modern':
        # The real stock has no baseline profile; test valid rebasing and malformed stripping
        # separately with the *same* tiny public-API removal/extension fixture.
        subprocess.run([sys.executable, '-B', str(FIXTURE.parent/'profile.py'), *runtime_args,
                        '--prepared', str(prepared or work/'fixture'), '--work', str(work/'profile')], check=True)
        result['art_profile_fixture'] = 'pass'
    if stock is not None:
        # Use the actual host's default PatcherConfig; old constructor overloads
        # can compile on multiple releases but enforce different engine modes.
        # Never retry an apply after the Patcher begins mutating its workspace.
        cls = work/'apply-host'; cls.mkdir()
        javac(FIXTURE.parent/'Host.java', cls, check=True)
        apk = work/'applied.apk'
        subprocess.run(['java', '-Xmx1200m', '-XX:+UseSerialGC', '-cp', os.pathsep.join((str(cls), cp)),
                        'Host', str(mpp), str(stock), str(work/'engine-work'), str(apk), 'nicoid Re'],
                       check=True, timeout=300)
        with ZipFile(apk) as z: require(z.testzip() is None, 'applied APK contains corrupt ZIP entry')
        inv = runpy.run_path(str(ROOT/'porting/revisions/v2.4.2-dev.4/verify_rebuild.py'))['inventory']
        inv(apk)  # complete output has manifest/ARSC, required classes and no duplicated definitions
        result.update(stock_apply='pass', applied_sha256=sha(apk))
    return result


def witnessed(witness, mpp_digest, targets):
    if not witness.is_file():
        return False
    record = json.loads(witness.read_text())
    return (record.get('mpp_sha256') == mpp_digest and record.get('stock_sha256') == STOCK and
            set(targets) <= record.get('hosts', {}).keys() and
            all(v in PINS and record['hosts'][v].get('host_jar_sha256') == PINS[v][1] and
                re.fullmatch(HASH, record['hosts'][v].get('applied_sha256', '')) and
                record['hosts'][v].get('stock_apply') == 'pass' for v in targets))


def await_ready(marker, pin, *, timeout=900):
    """The same runner publishes a marker only after all actual candidate checks.
    Until then only official public input preparation is allowed.
    """
    require(marker.resolve()==marker,'unsafe local candidate marker')
    start=time.monotonic()
    while not marker.exists():
        require(not marker.is_symlink(),'unsafe local candidate marker')
        require(time.monotonic()-start<timeout,'timed out waiting for checked private candidate')
        time.sleep(.2)
    require(marker.resolve()==marker and marker.is_file() and marker.stat().st_size==65 and
            marker.read_text(encoding='ascii')==pin+'\n','invalid private candidate readiness marker')
    print(f'Patcher local candidate ready after {time.monotonic()-start:.3f}s',flush=True)

def main(args):
    cache = args.cache.resolve(); cache.mkdir(parents=True, exist_ok=True)
    work = args.work.resolve(); work.mkdir(parents=True, exist_ok=False)
    stock = args.stock.resolve() if args.stock else None
    if stock: require(sha(stock) == STOCK, 'stock must be original nicoid 6.49')
    if args.mode == 'watch':
        targets = [version(x['tag_name'].removeprefix('v')) for x in channels(PATCH)]
        release = metadata(APP, 'latest')
        require(not release['draft'] and not release['prerelease'], 'MPP must be public stable')
        app = version(release['tag_name'].removeprefix('v')); name = f'patches-{app}.mpp'
        url, pin = asset(release, APP, name)
        if not args.force and not stock and witnessed(HERE/'public-witness.json', pin, targets):
            print('UNCHANGED: exact published MPP + stable/preview covered by reviewed private stock evidence; no binaries downloaded')
            return
        mpp = fetch(cache, name, url, pin, 48 << 20)
    else:
        require(args.mpp is not None and args.sha256 is not None, 'expected exact same MPP + SHA')
        mpp, pin = args.mpp.resolve(), digest(args.sha256)
        targets=targets_for(args.mode)
    targets = list(dict.fromkeys(targets))
    ready=getattr(args,'ready_file',None)
    if ready:
        require(args.mode=='full' and not stock and ready.resolve()==ready and
                not ready.is_symlink() and args.mpp.absolute()==mpp and
                not ready.is_relative_to(cache) and not mpp.is_relative_to(cache),
                'readiness mode is restricted to a new, locally built private candidate')
    else:
        require(sha(mpp)==pin,'MPP identity mismatch')
    start=time.monotonic()
    matrix = hosts(cache, targets)
    print(f'Patcher official host preparation {time.monotonic()-start:.3f}s',flush=True)
    if ready:await_ready(ready,pin)
    require(sha(mpp) == pin, 'MPP identity mismatch')
    if args.mode == 'full': require(manifest(mpp)[1] in targets, 'MPP behavior target untested by matrix')
    validation_started=time.monotonic()
    report = {'mpp_sha256': pin, 'mode': args.mode, 'hosts': {}}
    # Compile the tiny fixture once on the current stable host, then reuse its
    # exact input bytes. The actual MPP is already one identical hash across all rows.
    prepared = None
    profile_targets = ({PIN_STABLE, '2.9.2-dev.3'} | (set(targets) - PINS.keys()) | (set(targets) if args.mode == 'current' else set()))
    for target in sorted(targets, key=lambda v: v != PIN_STABLE):
        rt = matrix[target]; sub = work/target; sub.mkdir()
        try:
            row = run_host(mpp, stock, rt, sub, prepared, args.ecj, target, target in profile_targets)
            if prepared is None: prepared = sub/'fixture'
            row['fixture_sha256'] = sha(prepared/'fixture.mpp')
        except (OSError, ValueError, subprocess.SubprocessError) as e:
            row = {'error': str(e)}
        paths = runtime_paths(rt)
        row['host_jar_sha256'] = sha(paths[0])
        if isinstance(rt, Path):
            row['runtime_source'] = 'official-desktop'
        else:
            row['runtime_source'] = 'official-maven'
            row['runtime_graph_sha256'] = rt.graph_sha256
            row['runtime_receipt'] = rt.receipt
        report['hosts'][target] = row
    print(f'Patcher candidate load and fixture matrix {time.monotonic()-validation_started:.3f}s',flush=True)
    require(sha(mpp) == pin, 'MPP mutated by a host')
    data = json.dumps(report, indent=2, sort_keys=True)
    print(data); (work/'receipt.json').write_text(data+'\n')
    require(all('error' not in row for row in report['hosts'].values()), 'one or more compatibility lanes failed; see receipt')
    # An upstream update must not silently convert a loading/fixture smoke into
    # a successful released-MPP stock apply. The authorized host performs it.
    if args.mode == 'watch' and not stock and any(t not in PINS for t in targets):
        raise ValueError('NEW UPSTREAM: public MPP smoke passed; real private-stock apply REQUIRED')


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--mode', choices=('baseline', 'current', 'full', 'watch'), required=True)
    p.add_argument('--work', required=True, type=Path)
    p.add_argument('--cache', required=True, type=Path)
    p.add_argument('--force', action='store_true', help='watch: retest even a verified unchanged public tuple')
    p.add_argument('--ecj', type=Path, help='optional pre-verified local ECJ when javac is unavailable')
    p.add_argument('--ready-file', type=Path, help='same-runner checked private candidate marker; full matrix only')
    p.add_argument('--mpp', type=Path); p.add_argument('--sha256'); p.add_argument('--stock', type=Path)
    main(p.parse_args())
