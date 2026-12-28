#!/usr/bin/env python3
"""Inventory only the code the two Morphe loaders execute; no disassembly of app data.

A constant pool or DEX symbol is evidence of a dependency in the artifact, not
evidence that a particular branch executed. Reflection by construction cannot
always be enumerated statically. Test actual runtimes in addition to this audit.
"""
from __future__ import annotations
import argparse, hashlib, json, struct, zipfile
from pathlib import Path

OWN = 'app/nicoid/patches/'
MORPHE = 'app/morphe/patcher/'
FIELDS = frozenset(('originalDexMappings','originalClassCount','extensionDexFiles','readResult',
                    'dexWorkingDir','dexOutputDir','config','setAccessible','getDeclaredField',
                    'getDeclaredMethod','ordinal','removedOriginalClassTypes','releaseClasses',
                    'setClassDef','removeClasses','setDexFilesComplete','getPatchClasses',
                    'getClassMap','addClass','getOrdinal','getApkFile','getBytecodeEnabled',
                    'setDexFilesComplete','getDexFilesComplete','getProfileEntries','flatten',
                    'prepare270','commit270','cancelBuildingIndexes','getBytecodeMode'))


def sha(data): return hashlib.sha256(data).hexdigest()
def checked(ok, why):
    if not ok: raise ValueError(why)


def classify(strings):
    return sorted({s for s in strings if s in FIELDS or s.endswith('$morphe_patcher')
                   or (s.endswith('$morphe_patcher;') and len(s)<120)})


def jvm(data):
    checked(data[:4] == b'\xca\xfe\xba\xbe', 'class magic')
    n=struct.unpack_from('>H',data,8)[0]; cp=[None]*n; i=1; p=10
    while i<n:
        tag=data[p]; p+=1
        if tag==1:
            a=struct.unpack_from('>H',data,p)[0];p+=2
            cp[i]=(tag,data[p:p+a].decode('utf-8','replace'));p+=a
        elif tag in (7,8,16,19,20):
            cp[i]=(tag,struct.unpack_from('>H',data,p)[0]);p+=2
        elif tag in (9,10,11,12,17,18):
            cp[i]=(tag,*struct.unpack_from('>HH',data,p));p+=4
        elif tag in (3,4):p+=4
        elif tag in (5,6):p+=8;i+=1
        elif tag==15:p+=3
        else:raise ValueError(f'unknown constant pool tag {tag}')
        checked(p<=len(data),'class bounds');i+=1
    refs=set()
    for row in cp:
        if row and row[0] in (9,10,11):
            owner=cp[cp[row[1]][1]][1]; ntype=cp[row[2]]; name=cp[ntype[1]][1];desc=cp[ntype[2]][1]
            if owner.startswith(MORPHE):refs.add(owner+'.'+name+desc)
    ss=[v[1] for v in cp if v and v[0]==1]
    return sorted(refs), classify(ss)


def dex(b):
    checked(b[:8]==b'dex\n038\0', 'expected Manager DEX 038')
    def u32(p):return struct.unpack_from('<I',b,p)[0]
    size,off=u32(56),u32(60);ss=[]
    for i in range(size):
        p=u32(off+4*i)
        for _ in range(5):
            v=b[p];p+=1
            if not(v&128):break
        else:raise ValueError('DEX string size')
        end=b.index(0,p)
        ss.append(b[p:end].decode('utf-8','replace'))
    ty=[ss[u32(u32(68)+4*i)] for i in range(u32(64))]
    protos=[]
    for i in range(u32(72)):
        _,r,off=struct.unpack_from('<III',b,u32(76)+12*i); cnt=u32(off) if off else 0
        pars=''.join(ty[struct.unpack_from('<H',b,off+4+2*j)[0]] for j in range(cnt))
        protos.append('('+pars+')'+ty[r])
    refs=set()
    for i in range(u32(88)):
        t,p,n=struct.unpack_from('<HHI',b,u32(92)+8*i)
        owner=ty[t]
        if owner.startswith('L'+MORPHE):
            refs.add(owner[1:-1]+'.'+ss[n]+protos[p])
    classes=[ty[u32(u32(100)+32*i)] for i in range(u32(96))]
    return sorted(refs),classify(ss),sorted(classes)


def inventory(p):
    with zipfile.ZipFile(p) as z:
        entries=list(z.namelist());checked(len(entries)==len(set(entries)), 'duplicate member')
        rows={};all_methods=set();symbols=set()
        for n in sorted(x for x in entries if x.startswith(OWN) and x.endswith('.class')):
            methods,names=jvm(z.read(n)); all_methods.update(methods);symbols.update(names)
            rows[n]={'sha256':sha(z.read(n)), 'morphe_refs':methods, 'inspected_names':names}
        methods,names,owners=dex(z.read('classes.dex'))
        checked({ 'L'+n[:-6]+';' for n in rows}.issubset(owners), 'host/Manager patch owners differ')
    return {'jvm':{'patch_owner_count':len(rows),'morphe_member_refs':len(all_methods),'inspected_names':sorted(symbols),'owners':rows},
            'manager_dex':{'all_classes':len(owners),'morphe_method_refs':methods,'inspected_names':names,'owners':owners}}


if __name__=='__main__':
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('mpp',type=Path)
    ap.add_argument('--full',action='store_true')
    a=ap.parse_args();result=inventory(a.mpp)
    if not a.full:
        result['jvm'].pop('owners');result['manager_dex'].pop('owners')
        result['manager_dex']['morphe_method_refs']=len(result['manager_dex']['morphe_method_refs'])
    print(json.dumps(result,sort_keys=True,indent=2))
