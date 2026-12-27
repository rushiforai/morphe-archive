"""Get the reviewed official build-only ZIP compressor into a cache.
No pip resolver, no global install or app-side code. CPython 3.10+ ABI3
wheels for supported Linux, Windows, macOS; exact output SHA remains required
on every host. Only a fixed hash-checked wheel is ever imported.
"""
from __future__ import annotations
import argparse, hashlib, io, json, os, pathlib, platform, re, stat, sys, sysconfig, tempfile, urllib.request, zipfile
LOCK=pathlib.Path(__file__).resolve().with_name('zopfli-inputs.json')
def sha(b):return hashlib.sha256(b).hexdigest()
def need(ok,msg):
    if not ok:raise ValueError(msg)
def version_tuple(v):
    m=re.match(r'(\d+)\.(\d+)',v)
    return tuple(map(int,m.groups())) if m else ()
def select(system,machine,python_platform,libc,libc_version,host):
    machine=machine.lower();p=python_platform.lower()
    if system=='Windows':
        return p if p in ('win32','win-amd64','win-arm64') else None
    if system=='Darwin':
        return 'mac-universal2' if machine in ('x86_64','amd64','arm64','aarch64') else None
    if system=='Linux':
        arch='x86_64' if machine in ('x86_64','amd64') else 'arm64' if machine in ('aarch64','arm64') else None
        if not arch:return None
        if libc=='glibc':
            need(version_tuple(libc_version)>=(2,17 if arch=='x86_64' else 24),'glibc too old for reviewed wheel')
            return 'linux-'+arch+'-glibc'
        # Some musl builds do not report libc through platform.libc_ver().
        if libc=='musl' or (not libc and 'musl' in host):
            need(not libc_version or version_tuple(libc_version)>=(1,2),'musl too old')
            return 'linux-'+arch+'-musl'
    return None
def pinned_wheels():
    lock=json.loads(LOCK.read_text(encoding='utf-8'))
    need(lock['version']=='0.4.3' and lock['license']=='Apache-2.0' and len(lock['wheels'])==8,'unknown tool lock')
    for p in lock['wheels'].values():
        need(set(p)=={'file','size','sha256','url'} and re.fullmatch(r'\w[\w.\-]+\.whl',p['file']) and
             p['url'].startswith('https://files.pythonhosted.org/packages/') and p['url'].endswith('/'+p['file']) and
             0<p['size']<=2*1024*1024 and re.fullmatch('[0-9a-f]{64}',p['sha256']),'invalid wheel pin')
    return lock['wheels']
def current_pin():
    need(sys.implementation.name=='cpython' and sys.version_info>=(3,10),'reviewed compressor needs CPython 3.10+')
    name=select(platform.system(),platform.machine(),sysconfig.get_platform(),*platform.libc_ver(),
                str(sysconfig.get_config_var('HOST_GNU_TYPE') or ''))
    wheels=pinned_wheels()
    need(name in wheels,f'No official reviewed wheel for {platform.system()} {sysconfig.get_platform()}')
    return wheels[name]
def prepare(cache):
    pin=current_pin()
    cache=pathlib.Path(cache).resolve();cache.mkdir(parents=True,exist_ok=True)
    wheel=cache/pin['file']
    if not wheel.exists():
        with urllib.request.urlopen(pin['url'],timeout=45) as response:raw=response.read(pin['size']+1)
        need(len(raw)==pin['size'] and sha(raw)==pin['sha256'],'official wheel hash mismatch')
        with tempfile.NamedTemporaryFile(dir=cache,delete=False) as f:f.write(raw);tmp=f.name
        os.replace(tmp,wheel)
    raw=wheel.read_bytes()
    need(len(raw)==pin['size'] and sha(raw)==pin['sha256'],'cached wheel hash mismatch')
    return pin,raw
def extract_verified(pin,raw,dest):
    dest=pathlib.Path(dest)
    need(dest.is_dir() and not any(dest.iterdir()),'extraction directory not empty')
    need(pin in pinned_wheels().values() and len(raw)==pin['size'] and sha(raw)==pin['sha256'],'wheel hash mismatch')
    with zipfile.ZipFile(io.BytesIO(raw)) as z:
        infos=z.infolist()
        need(z.testzip() is None and len(infos)==len({i.filename for i in infos}),'wheel CRC/duplicate path')
        roots={'zopfli','zopfli-0.4.3.dist-info'}
        # Official musllinux and Windows wheels carry relocated native runtimes.
        # Only accept that exact top-level directory for those pinned artifacts.
        if '-win' in pin['file'] or '-musllinux_' in pin['file']:roots.add('zopfli.libs')
        for i in infos:
            p=i.filename.rstrip('/')
            need(not any(x in ('','.','..') for x in p.split('/')) and '\\' not in p and
                 p.split('/')[0] in roots and
                 stat.S_IFMT(i.external_attr>>16) in (0,stat.S_IFREG,stat.S_IFDIR),'unsafe wheel path')
            need(i.file_size<=8*1024*1024,'large wheel entry')
            out=dest/p
            if i.is_dir():out.mkdir(parents=True,exist_ok=True)
            else:out.parent.mkdir(parents=True,exist_ok=True);out.write_bytes(z.read(i))
    ext=[i for i in (dest/'zopfli').iterdir() if i.name.startswith('zopfli.') and i.suffix in ('.so','.pyd')]
    need(len(ext)==1 and (dest/'zopfli-0.4.3.dist-info/licenses/COPYING').is_file(),'unexpected wheel inventory')
    return dest
if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--cache',required=True);p.add_argument('--extract',required=True)
    a=p.parse_args();print(extract_verified(*prepare(a.cache),a.extract))
