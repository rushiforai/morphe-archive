#!/usr/bin/env python3
from pathlib import Path
from zipfile import ZipFile
import hashlib,sys,json
r=Path(__file__).resolve().parents[1];mode=sys.argv[1];candidate=Path(sys.argv[2]);expected=(r/'MPP-SHA256').read_text().strip()
sys.path.insert(0,str(r.parents[1]/'history'))
from archive import archived_file
with archived_file('porting/revisions/v2.3.0-release/reviewed/patches-2.3.0.mpp') as ref, ZipFile(ref) as a, ZipFile(candidate) as b:
    assert hashlib.sha256(ref.read_bytes()).hexdigest()==expected,'reviewed MPP digest differs'
    assert a.testzip() is None and b.testzip() is None
    assert len(a.namelist())==len(set(a.namelist()))==87 and len(b.namelist())==len(set(b.namelist()))
    if mode=='independent':
        assert set(a.namelist())==set(b.namelist()),'member sets differ: '+str(set(a.namelist())^set(b.namelist()))
        names=a.namelist()
    elif mode=='gradle':
        names=[n for n in a.namelist() if n.startswith(('nicoid/','META-INF/nicoid-cast/')) or n=='META-INF/java-lame-3.98.4-LGPL-3.0.txt']
        assert b'Version: 2.3.0' in b.read('META-INF/MANIFEST.MF')
        assert b.read('classes.dex').startswith(b'dex\n')
    else: raise ValueError(mode)
    bad=[n for n in names if n not in b.namelist() or a.read(n)!=b.read(n)]
    if bad:raise SystemExit('Reviewed entry mismatch: '+str(bad))
    print('PASS',mode,len(names),'reviewed member bytes')
