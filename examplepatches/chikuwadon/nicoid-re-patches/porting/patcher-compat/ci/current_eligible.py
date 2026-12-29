"""Fail closed: a new *actual app-only* bundle may use the current Patcher matrix."""
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile
from zipfile import BadZipFile, ZipFile

HERE=Path(__file__).resolve().parent
VERSION=r'((?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*))-dev\.([1-9][0-9]{0,2})'
PIN=r'[0-9a-f]{64}'
HELPER='nicoid/helpers.mpe'
MF='META-INF/MANIFEST.MF'

def git(*args):
    return subprocess.check_output(['git', *args], stderr=subprocess.DEVNULL)

def sha(path):
    with path.open('rb') as f:
        return hashlib.file_digest(f,'sha256').hexdigest()

def protected_helpers(a, b, cache):
    if a[:8]!=b'dex\n039\0' or b[:8]!=a[:8]:
        return False
    # Pinning build tools is an input integrity check, not an installed-Patcher version gate.
    pins=json.loads((HERE.parents[2]/'porting/revisions/v2.6.3-dev.4/inputs.json').read_text())
    entries=['new/smali-dexlib2.jar','new/guava.jar','deps/ecj.jar']
    if any(sha(cache/n)!=pins[n]['sha256'] for n in entries):
        return False
    cp=os.pathsep.join(str((cache/n).resolve()) for n in entries[:2])
    with tempfile.TemporaryDirectory() as d:
        work=Path(d);(work/'old.dex').write_bytes(a);(work/'new.dex').write_bytes(b)
        subprocess.run(['java','-jar',str(cache/entries[2]),'-17','-nowarn','-proc:none','-cp',cp,
                        '-d',d,str(HERE/'AppOnlyProjection.java')],check=True,timeout=60)
        subprocess.run(['java','-Xmx640m','-cp',d+os.pathsep+cp,'AppOnlyProjection',d],check=True,timeout=100)
    return True

def bundle_scope(parent,candidate,old,new,cache):
    with ZipFile(parent) as a, ZipFile(candidate) as b:
        names=a.namelist()
        if (len(names)>4096 or len(names)!=len(set(names)) or set(names)!=set(b.namelist())
                or len(names)!=len(b.namelist()) or MF not in names or HELPER not in names):
            return False
        if any(sum(i.file_size for i in z.infolist())>128<<20 for z in (a,b)):
            return False
        # Compare full payload bytes, ignoring only ZIP order/DEFLATE encoding.
        # Patcher classes/root DEX, all other extensions, assets and nested payloads are protected.
        for name in names:
            x,y=a.read(name),b.read(name)
            if name==MF:
                needle=b'\r\nVersion: '+old.encode()+b'\r\n'
                if x.count(needle)!=1 or x.replace(needle,b'\r\nVersion: '+new.encode()+b'\r\n')!=y:
                    return False
            elif x!=y and (name!=HELPER or not protected_helpers(x,y,cache)):
                return False
        return True

def eligible(before,after,version,bundle=None,cache=None):
    if not all(re.fullmatch('[0-9a-f]{40}', x) for x in (before,after)): return False
    m=re.fullmatch(VERSION,version)
    if not m or int(m[2])<2 or bundle is None or cache is None: return False
    old=m[1]+'-dev.'+str(int(m[2])-1)
    folder='porting/revisions/v'+version
    if git('ls-tree',before,'--',folder): return False
    paths=git('diff','--name-only','-z',before,after).decode().strip('\0').split('\0')
    if not any(p.startswith(folder+'/') for p in paths): return False
    if not all(p in ('AGENTS.md','gradle.properties','porting/current-build.json') or p.startswith(folder+'/') or
               p.startswith('porting/canonical/'+version+'/') or
               re.fullmatch(r'porting/quality-audit/[^/]+\.md',p) for p in paths): return False
    def properties(sha,v):
        raw=git('show',sha+':gradle.properties')
        ms=re.findall(rb'(?m)^version[ \t]*=[ \t]*([^\s]+)[ \t]*\r?$',raw)
        if ms!=[v.encode()]: raise ValueError('version mismatch')
        return re.sub(rb'(?m)^version[ \t]*=[^\r\n]+$',b'version=<checked>',raw)
    if properties(before,old)!=properties(after,version): return False
    def pin(rev,v):
        h=json.loads(git('show',rev+':porting/revisions/v'+v+'/candidate.json'))['mpp']
        if not isinstance(h,str) or not re.fullmatch(PIN,h): raise ValueError('no exact candidate pin')
        return h
    if not git('ls-tree',after,'--',folder+'/reproduce.py'):return False
    cache=Path(cache); bundle=Path(bundle); parent=cache/('verified-'+old+'.mpp')
    return (sha(parent)==pin(before,old) and sha(bundle)==pin(after,version)
            and bundle_scope(parent,bundle,old,version,cache))

if __name__=='__main__':
    try: ok=eligible(*sys.argv[1:])
    except (ValueError, OSError, subprocess.SubprocessError, UnicodeError, TypeError, KeyError, RuntimeError, BadZipFile):
        ok=False
    sys.exit(0 if ok else 1)
