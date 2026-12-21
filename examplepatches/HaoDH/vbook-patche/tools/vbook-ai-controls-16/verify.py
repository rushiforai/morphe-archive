from pathlib import Path
import re,zipfile,hashlib,json,sys
original,signed,expected,decoded,report=map(Path,sys.argv[1:])
def sig(n):return n=='stamp-cert-sha256' or n.startswith('META-INF/') and (n.endswith(('.RSA','.DSA','.EC','.SF')) or n=='META-INF/MANIFEST.MF')
with zipfile.ZipFile(original) as a,zipfile.ZipFile(signed) as b:
    assert b.testzip() is None
    names=lambda z:{n for n in z.namelist() if not n.endswith('/') and not sig(n)}
    assert names(b)-names(a)=={'lib/arm64-v8a/libvbcrypto_compat.so'}
    assert not names(a)-names(b)
    assert hashlib.sha256(b.read('lib/arm64-v8a/libvbcrypto_compat.so')).hexdigest()=='ba6668868b1900b2d615aa26d3430894c5e555dbf116896c0be899c42e7e78bb'
    changed=sorted(n for n in names(a) if a.read(n)!=b.read(n));assert changed==['classes.dex','classes2.dex','classes3.dex'],changed
    for dex in ['classes.dex','classes2.dex','classes3.dex','classes4.dex']:
        for marker in [b'3e8c1d89a3115ef035d69d75018c6219',b'HaoDHCompat134',b'HaoDHSource134']:assert marker not in b.read(dex)
def canonical(p):
    s=p.read_text(encoding='utf-8')
    s=re.sub(r'(?m)^(\.field [^\n]*\bstatic\b[^\n]*?) = (?:false|null|0x0|0x0t|0x0L)$',r'\1',s)
    def method(m):
        lines=[x.strip() for x in m[0].splitlines() if x.strip() and x.strip()!='nop' and not x.strip().startswith(('.line ','#'))]
        ids={};offset=0
        for line in lines:
            if re.fullmatch(r':[a-zA-Z0-9_]+',line):ids[line]=':label_'+str(offset)
            elif not line.startswith(('.catch ','.catchall ')):offset+=1
        return re.sub(r':[a-zA-Z0-9_]+',lambda x:ids.get(x[0],x[0]),'\n'.join(lines))
    matches=list(re.finditer(r'\.method .*?\.end method',s,re.S))
    methods=sorted(method(m) for m in matches)
    head=re.sub(r'\.method .*?\.end method','',s,flags=re.S)
    head='\n'.join(line.strip() for line in head.splitlines() if line.strip() and not line.strip().startswith(('.line ','#')))
    s=head+'\n'+'\n'.join(methods)
    return re.sub(r'(?m)^goto/(?:16|32) ', 'goto ',s)
count=0
for folder in ['smali','smali_classes2','smali_classes3','smali_classes4']:
    a={p.relative_to(expected/folder):p for p in (expected/folder).rglob('*.smali')};b={p.relative_to(decoded/folder):p for p in (decoded/folder).rglob('*.smali')};assert a.keys()==b.keys()
    differences=[str(k) for k in a if canonical(a[k])!=canonical(b[k])];assert not differences,differences
    count+=len(a)
data={'version':'1.3.7-ai.16','versionCode':41,'abi':'arm64-v8a','sha256':hashlib.sha256(signed.read_bytes()).hexdigest(),'bytes':signed.stat().st_size,'changedEntries':changed,'verifiedClasses':count,'testEngineExcluded':True,'signature':'v2/v3 and zipalign verified separately; existing HaoDH certificate','runtime':'Ported AI15 features to official1.3.7 ARM64; no connected phone for runtime validation. All original libraries/resources retained; verified compatibility decoder added alongside libscript.so. No extension or API key changes.','knownLimitations':['Other books/devices and provider failures need broader runtime coverage','Full paraphrase may still use approximate position mapping','Daily API limits remain local best-effort, not billing caps']}
report.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8');print(json.dumps(data,ensure_ascii=False,indent=2))
