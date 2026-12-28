"""Independent exact applied-APK comparison for the two reviewed app changes.
No private input or output is uploaded. Reuse only receipts of identical APK
and tool/source hashes. DEX packing can change; no resources may change."""
from pathlib import Path
from importlib.util import spec_from_file_location,module_from_spec
import argparse, hashlib, json, os, re, subprocess, tempfile, zipfile

HERE=Path(__file__).resolve().parent
REPO=HERE.parents[2]
H=lambda b:hashlib.sha256(b).hexdigest()
def need(v,msg):
    if not v:raise ValueError(msg)
def load(n,p):
    s=spec_from_file_location(n,p);m=module_from_spec(s);s.loader.exec_module(m);return m

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('baseline',type=Path)
    p.add_argument('candidate',nargs='*',type=Path)
    p.add_argument('--cache',type=Path,required=True)
    p.add_argument('--work',type=Path,required=True)
    p.add_argument('--expected',nargs='+',default=['Le/e/a/SelectionSurface263;','Le/e/a/PatchVersion237;'],
                   help='exact set of reviewed changed class descriptors (default: dev.7)')
    a=p.parse_args();a.work.mkdir(parents=True,exist_ok=True)
    need(len(set(a.expected))==len(a.expected) and all(re.fullmatch(r'L[^;]+;',t) for t in a.expected),'invalid expected class descriptors')
    vr=HERE.parent/'v2.6.4-dev.6/qa'
    q=load('gate6',vr/'verify.py')
    infra=load('infra',REPO/'porting/patcher-compat/qa/verify_semantics.py')
    pins=json.loads((HERE.parent/'v2.6.3-dev.4/inputs.json').read_text())
    js=sorted(k for k in pins if k.startswith('new/'))
    for k in js+['deps/ecj.jar']:
        need(H((a.cache/k).read_bytes())==pins[k]['sha256'],'unexpected tool '+k)
    source=(vr/'DexParity.java').read_text()
    anchor='if (files != (apk?4:1))';need(source.count(anchor)==1,'upstream parity count check')
    source=source.replace(anchor,'if (files < 1 || (!apk && files != 1))')
    target='var op=ins.getOpcode();';need(source.count(target)==1,'opcode anchor')
    source=source.replace(target,target+'''
                            if(ins instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.UnknownInstruction ||
                               op.name().startsWith("INVOKE_POLYMORPHIC") || op.name().startsWith("INVOKE_CUSTOM") ||
                               op==Opcode.CONST_METHOD_HANDLE || op==Opcode.CONST_METHOD_TYPE)
                                throw new IllegalStateException("unsupported DEX035 opcode in "+type.getType()+": "+op);''')
    path=a.work/'DexParity.java';path.write_text(source)
    cp=os.pathsep.join(str(a.cache/k) for k in js)
    vm=['java','-XX:ActiveProcessorCount=2','-XX:+UseSerialGC','-Xmx640m']
    run=lambda args,**kw:subprocess.run(vm+list(map(str,args)),check=True,**kw)
    run(['-jar',a.cache/'deps/ecj.jar','-17','-proc:none','-nowarn','-cp',cp,'-d',a.work,path])
    key=H(source.encode()+''.join(pins[k]['sha256'] for k in js+['deps/ecj.jar']).encode())
    def inspect(apk):
        inv=infra.inventory(apk,q)
        digest=H(apk.read_bytes());receipt=a.work/(digest+'-'+key+'.tsv')
        if not receipt.exists():
            r=run(['-cp',str(a.work)+os.pathsep+cp,'DexParity',apk,'apk'],capture_output=True,text=True)
            print(r.stderr,end='')
            tmp=receipt.with_suffix('.tmp');tmp.write_text(r.stdout);os.replace(tmp,receipt)
        rows=receipt.read_text().splitlines();defs=dict(r.split('\t') for r in rows)
        need(len(defs)==len(rows)==21251 and defs.keys()==inv[1].keys(),'full class census')
        return inv,defs,digest
    base,old,base_hash=inspect(a.baseline)
    result={'baseline':{'sha256':base_hash,'bytes':a.baseline.stat().st_size,'classes':len(old),'non_dex':len(base[0]),'dex':base[2]},'candidates':[]}
    expected=set(a.expected)
    for apk in a.candidate:
        now,new,digest=inspect(apk)
        need(now[0]==base[0],'non-DEX resources diverged')
        need(new.keys()==old.keys(),'missing or extra type')
        changed={t for t in old if old[t]!=new[t]}
        need(changed==expected,'unexpected class definition delta '+str(sorted(changed)))
        result['candidates'].append({'sha256':digest,'bytes':apk.stat().st_size,'classes':len(new),'non_dex':len(now[0]),'changed':sorted(changed),'dex':now[2]})
        print(f'PASS {apk}: exact non-DEX, 21251 definitions, only {len(changed)} expected changes')
    print(json.dumps(result,indent=2,sort_keys=True))
    if a.candidate:(a.work/'result.json').write_text(json.dumps(result,indent=2,sort_keys=True)+'\n')
if __name__=='__main__':main()
