"""Current checked-in recipe. No arbitrary paths, flags, URLs or shell commands in metadata."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[3]
REPO = 'https://github.com/chikuwadon/nicoid-re-patches/releases/download'
VERSION = r'(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)'
PIN = r'[0-9a-f]{64}'
PY = [sys.executable, '-B']


def need(ok, message):
    if not ok:
        raise ValueError(message)


def digest(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def checked(root, rel, directory=False):
    path = root / rel
    need(path.resolve() == path and path.is_relative_to(root) and
         (path.is_dir() if directory else path.is_file()), 'unsafe/missing input: '+str(rel))
    return path


def unique(pairs):
    obj = dict(pairs)
    need(len(obj) == len(pairs), 'duplicate contract key')
    return obj


def load(root):
    c = json.loads(checked(root, 'porting/current-build.json').read_text(), object_pairs_hook=unique)
    need(set(c) == {'schema','version','sha256','public_parent','source_owner','published_output_bytes'} and
         type(c['schema']) is int and c['schema'] == 1, 'unknown build contract')
    public=c['published_output_bytes']
    need(public is None or (type(public) is int and 0<public<=128*1024*1024 and '-' not in c['version']),
         'only an already published stable can use detached verification')
    p, v, owner = c['public_parent'], c['version'], c['source_owner']
    for name in (v,owner):
        need(type(name) is str and re.fullmatch(VERSION+r'(?:-(?:dev|rc)\.[1-9]\d*)?',name,re.ASCII),
             'invalid version key')
    need(v.split('-')[0] == owner.split('-')[0], 'source family mismatch')
    props = checked(root,'gradle.properties').read_text()
    need(re.findall(r'(?m)^version[ \t]*=[ \t]*(\S+)[ \t]*$',props) == [v], 'checkout/version mismatch')
    need(set(p) == {'version','bytes','sha256'} and re.fullmatch(VERSION,p['version'],re.ASCII) and
         tuple(map(int,p['version'].split('.'))) < tuple(map(int,v.split('-')[0].split('.'))) and
         type(p['bytes']) is int and 0<p['bytes']<=128*1024*1024 and
         re.fullmatch(PIN,p['sha256']) and re.fullmatch(PIN,c['sha256']) and
         p['sha256'] != c['sha256'], 'invalid immutable input/output')
    recipe = checked(root, 'porting/canonical/'+v, True)
    owner_file=checked(root,(recipe/'source-owner.txt').relative_to(root))
    need(owner_file.read_text()==owner+'\n','trace owner differs from canonical source owner')
    for name in ('build.py','verify.py'):
        checked(root, (recipe / name).relative_to(root))
    ownerdir = checked(root, 'porting/revisions/v'+owner, True)
    for name in ('trace_current.py','test_current.sh'):
        checked(root, (ownerdir/name).relative_to(root))
    return c, recipe, ownerdir


def published_input(c, api=None):
    """Detached host tests may only consume a real, already-public stable release."""
    need(c['published_output_bytes'] is not None and '-' not in c['version'], 'unpublished target')
    v=c['version']
    name='patches-'+v+'.mpp'
    if api is None:
        def api(path):
            env=os.environ.copy()
            token=env.get('NICOID_PATCHER_METADATA_TOKEN')
            if token: env['GH_TOKEN']=token
            return json.loads(subprocess.check_output(['gh','api','--hostname','github.com','--method','GET',path],
                env=env, timeout=30))
    meta=api('repos/chikuwadon/nicoid-re-patches/releases/tags/v'+v)
    need(meta.get('draft') is False and meta.get('prerelease') is False and
         meta.get('tag_name')=='v'+v and bool(meta.get('published_at')), 'not a published stable')
    assets=[a for a in meta.get('assets',[]) if a.get('name')==name]
    need(len(assets)==1 and assets[0].get('state')=='uploaded' and
         assets[0].get('size')==c['published_output_bytes'] and
         assets[0].get('browser_download_url')==f'{REPO}/v{v}/{name}' and
         assets[0].get('digest') in (None,'sha256:'+c['sha256']), 'published asset provenance mismatch')
    # An older publisher may omit digest metadata; downloaded bytes always require the exact pinned SHA.
    return {'version':v,'bytes':c['published_output_bytes'],'sha256':c['sha256']}


def fetch(cache, p):
    version=p['version']
    name=f'patches-{version}.mpp'
    url=f'{REPO}/v{version}/{name}'
    need(cache.resolve()==cache, 'symlink in cache path')
    cache.mkdir(parents=True, exist_ok=True)
    dest=cache/name
    def verify(path):
        need(path.resolve()==path and path.is_file() and path.stat().st_size==p['bytes'] and
             digest(path)==p['sha256'], 'public parent size/digest mismatch')
    if dest.exists() or dest.is_symlink():
        verify(dest)
    else:
        with tempfile.TemporaryDirectory(dir=cache) as tmp:
            part=Path(tmp)/name
            subprocess.run(['curl','--disable','-fsSL','--proto','=https','--proto-redir','=https',
                '--max-filesize',str(p['bytes']),'--connect-timeout','10','--max-time','120',
                '--retry','2','-o',str(part),url],check=True)
            verify(part)
            os.replace(part,dest)
    return dest


def build(root,cache,dest):
    c,recipe,owner=load(root)
    v=c['version']
    need(dest.resolve()==dest and not dest.exists() and not dest.is_symlink(), 'refuse previous candidate')
    base=fetch(cache,c['public_parent'])
    dest.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=dest.parent) as tmp:
        out=Path(tmp)/dest.name
        def run(*args):
            subprocess.run(args,cwd=root,check=True)
        def output_ok():
            need(out.is_file() and out.resolve()==out and digest(out)==c['sha256'], 'source reproduction mismatch')
        run(*PY, recipe/'build.py', base, cache, out)
        output_ok()
        run(*PY, root/'.github/scripts/verify_android_mpp.py', out,v)
        run(*PY, root/'porting/tests/test_mpp_archive_checks.py',out,v)
        run(*PY, recipe/'verify.py',base,cache,out)
        run('bash',owner/'test_current.sh',cache)
        for t in ('test_canary.py','test_maven_runtime.py','test_current_eligible.py'):
            run(*PY, Path(__file__).parent/t)
        output_ok()
        need(digest(base)==c['public_parent']['sha256'],'parent changed during build')
        os.replace(out,dest)


def main():
    p=argparse.ArgumentParser(description=__doc__)
    g=p.add_mutually_exclusive_group(required=True)
    for flag in ('trace-owner','pin','version','published'):
        g.add_argument('--'+flag,action='store_true')
    g.add_argument('--get-published',metavar='CACHE',type=Path)
    g.add_argument('--build',metavar='CACHE',type=Path)
    g.add_argument('--rebuild',metavar='CACHE',type=Path)
    a=p.parse_args()
    c,recipe,owner=load(ROOT)
    if a.trace_owner: print(owner)
    elif a.published: print(str(c['published_output_bytes'] is not None).lower())
    elif a.get_published:
        print(fetch(a.get_published.absolute(), published_input(c)))
    elif a.pin: print(c['sha256'])
    elif a.version: print(c['version'])
    else:
        dest=ROOT/'patches/build/libs'/('patches-'+c['version']+'.mpp')
        if not a.rebuild or not dest.exists():
            build(ROOT,(a.build or a.rebuild).absolute(),dest)
            return
        need(dest.resolve()==dest and dest.is_file() and digest(dest)==c['sha256'],
             'refuse to replace unknown prior output: use a clean worktree')
        with tempfile.TemporaryDirectory(dir=dest.parent) as tmp:
            candidate=Path(tmp)/dest.name
            build(ROOT,a.rebuild.absolute(),candidate)
            os.replace(candidate,dest)


if __name__=='__main__': main()
