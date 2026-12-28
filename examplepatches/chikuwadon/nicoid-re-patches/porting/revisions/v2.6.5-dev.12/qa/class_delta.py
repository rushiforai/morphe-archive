"""All-class semantic comparison on actual applied APKs, using the known complete Baksmali canonicalizer.
Usage: class_delta.py repo cache work applied.apk [base-table.tsv candidate-table.tsv inputs.json]
Produces hash-named TSV (case 1), or strictly compares (case 2). No Android/network access.
"""
import hashlib,json,os,re,subprocess,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
H=lambda x:hashlib.sha256(x).hexdigest()
repo,cache,work=map(lambda y:Path(y).resolve(),sys.argv[1:4])
def require(test,message):
    if not test:raise ValueError(message)
def repo_blob(path):
    target=repo/path
    return target.read_bytes() if target.is_file() else subprocess.check_output(['git','-C',repo,'show','HEAD:'+path])
def table(path):
    lines=path.read_text().splitlines()
    t=dict(s.split('\t') for s in lines)
    require(len(t)==len(lines) and len(t)>10000 and all(re.fullmatch('[a-f0-9]{64}',v) for v in t.values()),'invalid class inventory')
    return t
if len(sys.argv)==8:
    a,b,j=map(Path,sys.argv[5:8]); apk=Path(sys.argv[4])
    require(a.name.startswith('0011e710f82f76c25204fe0fa4f3fbf97b3c0602d3c06b30af6f68269a6b0a3d-'),'wrong 2.9.1 dev.11 baseline table')
    require(b.name.startswith(H(apk.read_bytes())+'-') and a.name[65:]==b.name[65:],'APK or canonicalizer receipt mismatch')
    a,b=table(a),table(b); contract=json.loads(j.read_text()); oldtypes=a.keys(); newtypes=b.keys()
    require(not (oldtypes-newtypes) and newtypes-oldtypes==set(contract['added']),'added or removed type mismatch')
    diff={k for k in a.keys()&b.keys() if a[k]!=b[k]}
    allowed=set(contract['native']+contract['helper'])
    known=json.loads(repo_blob('porting/revisions/v2.6.4-dev.20/qa/reviewed.json'))['encoding']
    require(set(known)=={'Le/e/a/MyPageRoutes298;','Le/e/a/PlayerPanel311$State;'},'reviewed historical range drift')
    enc=set()
    for k in diff-allowed:
        if k in known and {known[k]['old'],known[k]['new']}=={a[k],b[k]}:enc.add(k)
    require(diff==allowed|enc,'class contract differs '+repr(sorted(diff.symmetric_difference(allowed|enc))))
    print(f'PASS: defs old={len(a)} new={len(b)} changed={len(allowed)} added={len(contract["added"])} reviewedEncoding={sorted(enc)} identical={len(a)-len(diff)}')
else:
    require(len(sys.argv)==5,'wrong args')
    apk=Path(sys.argv[4]).resolve(); work.mkdir(parents=True,exist_ok=True)
    src=repo_blob('porting/revisions/v2.6.4-dev.6/qa/DexParity.java')
    require(H(src)=='0db8f14140c53c4990ef25236c97e39abcd698dacbceca6e9661f914c80fd8ca','review historical canonicalizer before reuse')
    src=src.decode(); pos='if (files != (apk?4:1))'; ins='var op=ins.getOpcode();'
    require(src.count(pos)==src.count(ins)==1,'source anchors changed')
    src=src.replace(pos,'if (files < 1 || (!apk && files != 1))').replace(ins, ins+'''
        if(ins instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.UnknownInstruction ||
           op.name().startsWith("INVOKE_POLYMORPHIC") || op.name().startsWith("INVOKE_CUSTOM") ||
           op==Opcode.CONST_METHOD_HANDLE || op==Opcode.CONST_METHOD_TYPE)
           throw new IllegalStateException("not legal in DEX035: "+op);''')
    jars=sorted((cache/'new').glob('*.jar')); ecj=cache/'deps/ecj.jar'; cp=os.pathsep.join(map(str,jars))
    require(len(jars)>=6 and ecj.is_file(),'use pinned compiled QA cache')
    key=H(src.encode()+b''.join(hashlib.sha256(p.read_bytes()).digest() for p in [ecj,*jars]))
    with ZipFile(apk) as z:
        dexes=[n for n in z.namelist() if re.fullmatch(r'classes(?:[2-9]|[1-9][0-9]+)?\.dex',n)]
        require(len(dexes)>0 and set(dexes)=={'classes'+(str(i) if i>1 else '')+'.dex' for i in range(1,1+len(dexes))},'broken contiguous multidex')
        for n in dexes:
            with z.open(n) as f:require(f.read(8)==b'dex\n035\x00','unexpected dex format')
    dst=work/(H(apk.read_bytes())+'-'+key+'.tsv')
    if not dst.exists():
        vm=['java','-XX:ActiveProcessorCount=2','-XX:+UseSerialGC','-XX:-UsePerfData','-Xmx448m']
        with tempfile.TemporaryDirectory(dir=work) as t:
            folder=Path(t); f=folder/'DexParity.java'; f.write_text(src); result=folder/'out.tsv'
            subprocess.run([*vm,'-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',cp,'-d',str(folder),str(f)],check=True)
            with result.open('w') as out:
                subprocess.run([*vm,'-cp',str(folder)+os.pathsep+cp,'DexParity',str(apk),'apk'],stdout=out,check=True)
            table(result);os.replace(result,dst)
    print(dst)
