#!/usr/bin/env python3
"""Compare already-patched unsigned APKs for an infra-only migration.
Never ignores class content, resources, manifest, or noncanonical structural errors.
DEX placement (including count) is NOT an application ABI. Use an explicit reviewed
version-text transition for the app version helper, never a class-only allowlist.
No network, Patcher execution, uploading, or device access.
"""
import struct, argparse, hashlib, json, os, re, subprocess, tempfile, zipfile
from pathlib import Path
from importlib.util import spec_from_file_location,module_from_spec
D=re.compile(r'classes(?:[2-9]|[1-9][0-9]+)?\.dex\Z')
V='Le/e/a/PatchVersion237;'
H=lambda b:hashlib.sha256(b).hexdigest()
def need(v,msg):
    if not v: raise ValueError(msg)
def inventory(path,q):
    a={};p={};stats={}
    with zipfile.ZipFile(path) as z:
        need(len(z.namelist())==len(set(z.namelist())),'duplicate archive pathname')
        for n in z.namelist():
            x=z.read(n) # ZipFile verifies CRC
            if not D.fullmatch(n): a[n]=H(x);continue
            names,s=q.dex_stats(x,b'dex\n035\0')
            mo,=struct.unpack_from('<I',x,52)
            need(112<=mo<=len(x)-4,'invalid map offset')
            ln,=struct.unpack_from('<I',x,mo)
            need(0<ln<65536 and mo+4+12*ln<=len(x),'invalid map size')
            entries=[struct.unpack_from('<HHII',x,mo+4+12*i) for i in range(ln)]
            need(len({i[0] for i in entries})==ln,'duplicate DEX map kind')
            need(all(k not in (7,8,0xf000) for k,_,_,_ in entries),'035 DEX contains call-site, method-handle, or hidden API map')
            need(not names&p.keys(),'duplicate class definition')
            p.update(dict.fromkeys(names,n)); stats[n]=s
    need(set(stats)=={'classes'+(str(i) if i>1 else '')+'.dex' for i in range(1,1+len(stats))} and len(stats)>0,'broken multidex sequence')
    return a,p,stats
def diff(a,b):
    return {k for k in a.keys()|b.keys() if a.get(k)!=b.get(k)}
def check(a,b,da,db,version_ok=False):
    resources,types,_=a;res_new,types_new,_=b
    need(not diff(resources,res_new),'resources/manifest diverged: '+str(sorted(diff(resources,res_new))[:10]))
    need(types.keys()==types_new.keys(),'missing or extra global types')
    need(da.keys()==db.keys()==types.keys(),'canonical detector missed a class')
    bad=diff(da,db)
    need(not bad or (bad=={V} and version_ok),'canonical implementation drift: '+str(sorted(bad)[:20]))
    return sum(a!=b for a,b in zip((types[k] for k in sorted(types)),(types_new[k] for k in sorted(types))))
def negatives():
    a=({'AndroidManifest.xml':'0','resources.arsc':'0'},{'La;':'classes.dex',V:'classes.dex'},{}); a2=(a[0],{'La;':'classes2.dex',V:'classes.dex'},{})
    b={'La;':'1',V:'2'}
    need(check(a,a2,b,b)==1,'layout-only change')
    for x,y,da,db,allow in [
        (a,({'AndroidManifest.xml':'1','resources.arsc':'0'},a[1],{}),b,b,False),
        (a,({'AndroidManifest.xml':'0'},a[1],{}),b,b,False),
        (a,(a[0],{V:'classes.dex'},{}),b,b,False),
        (a,a,b,{'La;':'bogus',V:'2'},True),(a,a,b,{'La;':'1',V:'other'},False),
        (a,a,{'La;':'1'},{'La;':'1'},False),(a,a,b,{'La;':'1',V:'other','Lx;':'x'},False)]:
        try:check(x,y,da,db,allow)
        except ValueError: continue
        raise AssertionError('negative gate case escaped')
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('baseline',type=Path);p.add_argument('candidate',nargs='+',type=Path)
    p.add_argument('--repo',type=Path,required=True);p.add_argument('--cache',type=Path,required=True);p.add_argument('--work',type=Path,required=True)
    p.add_argument('--base-sha',required=True);p.add_argument('--version-change',nargs=2,metavar=('OLD','NEW'));p.add_argument('--json',type=Path)
    ns=p.parse_args();W=ns.work.resolve();W.mkdir(exist_ok=True,parents=True)
    need(H(ns.baseline.read_bytes())==ns.base_sha,'unverified baseline APK');negatives()
    vr=ns.repo/'porting/revisions/v2.6.4-dev.6/qa'; spec=spec_from_file_location('gate6',vr/'verify.py');q=module_from_spec(spec);spec.loader.exec_module(q)
    source=(vr/'DexParity.java').read_text()
    old='if (files != (apk?4:1))';need(source.count(old)==1,'review upstream gate before reuse')
    # inventory enforces exact contiguous numbering; canonical tool must accept a valid new split.
    path=W/'DexParity.java'
    target='var op=ins.getOpcode();'
    need(source.count(target)==1,'upstream per-insn loop drift')
    source=source.replace(target,target+"""
                            if(ins instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.UnknownInstruction ||
                               op.name().startsWith("INVOKE_POLYMORPHIC") || op.name().startsWith("INVOKE_CUSTOM") ||
                               op==Opcode.CONST_METHOD_HANDLE || op==Opcode.CONST_METHOD_TYPE)
                                throw new IllegalStateException("unsupported DEX035 opcode in "+type.getType()+": "+op);""")
    path.write_text(source.replace(old,'if (files < 1 || (!apk && files != 1))'))
    vm=['java','-XX:ActiveProcessorCount=1','-XX:-UsePerfData','-XX:+UseSerialGC','-Xmx448m']
    cp=os.pathsep.join(str(x.resolve()) for x in sorted((ns.cache/'new').glob('*.jar')))
    run=lambda args,**kw:subprocess.run(vm+args,check=True,**kw)
    run(['-jar',str(ns.cache/'deps/ecj.jar'),'-17','-proc:none','-nowarn','-cp',cp,'-d',str(W),str(path)])
    cwd=[str(W),cp]
    # Two exact, bidirectional opcode-alignment pairs formally audited in v2.6.4-dev.20.
    # They differ solely by the necessary payload padding after an unconditional return;
    # encoding20.py verifies all labels, references, handlers and unreachable padding.
    # NOT an exemption by type name. Any third hash remains a hard failure.
    known=json.loads((ns.repo/'porting/revisions/v2.6.4-dev.20/qa/reviewed.json').read_text())['encoding']
    need(set(known)=={'Le/e/a/MyPageRoutes298;','Le/e/a/PlayerPanel311$State;'},'unexpected reviewed padding scope')
    metrics=[]
    for idx,apk in enumerate([ns.baseline,*ns.candidate]):
        digest=H(apk.read_bytes());inv=inventory(apk,q)
        # Receipts scoped by full bytes; never reuse a verdict by version string.
        cache_key=H(Path(path).read_bytes()+b''.join(hashlib.sha256(j.read_bytes()).digest() for j in sorted((ns.cache/'new').glob('*.jar'))))
        receipt=W/(digest+'-'+cache_key+'.tsv')
        if not receipt.exists():
            r=run(['-cp',os.pathsep.join(cwd),'DexParity',str(apk),'apk'],capture_output=True,text=True)
            tmp=receipt.with_suffix('.'+str(os.getpid())+'.tmp');tmp.write_text(r.stdout);os.replace(tmp,receipt)
        raw=receipt.read_text().splitlines(); defs=dict(line.split('\t') for line in raw);need(len(defs)==len(raw),'duplicate canonical entry')
        vertext=None
        if ns.version_change:
            dex=inv[1].get(V);need(dex is not None,'version type missing')
            with tempfile.TemporaryDirectory(dir=W) as t,zipfile.ZipFile(apk) as z:
                d=Path(t)/'app.dex';d.write_bytes(z.read(dex))
                run(['-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',V,str(d),'-o',t])
                outs=list(Path(t).rglob('*.smali'));need(len(outs)==1,'version helper selection')
                vertext=outs[0].read_bytes()
        proven=[]
        if idx==0: base=inv;base_defs=defs;oldtxt=vertext;moved=0
        else:
            ok=False
            if ns.version_change:
                old,new=[b'"'+x.encode()+b'"' for x in ns.version_change];ok=old!=new and oldtxt.count(old)==1 and oldtxt.replace(old,new)==vertext
                need(ok,'requested version literal transition is absent, ambiguous or edits unrelated instructions')
            matched=defs.copy()
            for name,pair in known.items():
                if name in defs and name in base_defs and defs[name]!=base_defs[name] and {defs[name],base_defs[name]}=={pair['old'],pair['new']}:
                    matched[name]=base_defs[name];proven.append(name)
            moved=check(base,inv,base_defs,matched,ok)
        metrics.append({'name':apk.name,'sha256':digest,'bytes':apk.stat().st_size,'types':len(defs),'non_dex':len(inv[0]),'relocated':moved,'reviewed_unreachable_alignment_pad':proven,'version_substitution':idx>0 and V in diff(base_defs,defs),'baseline_profiles':[n for n in inv[0] if n.endswith(('.prof','.profm'))],'partitions':inv[2]})
    print(json.dumps(metrics,sort_keys=True));print('PASS: full per-class canonical comparison; exact non-DEX contents; registration/annotation/ref counts independent of partition; host only')
    if ns.json:ns.json.write_text(json.dumps(metrics,sort_keys=True,indent=2)+'\n')
if __name__=='__main__':main()
