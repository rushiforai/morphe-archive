"""Preserve original APK resources; verify only the two intended DEX files change."""
from pathlib import Path
import hashlib,json,re,sys,zipfile

def signature(n):
    return n=='stamp-cert-sha256' or n.startswith('META-INF/') and (n.endswith(('.RSA','.DSA','.EC','.SF')) or n=='META-INF/MANIFEST.MF')

def repack(original,rebuilt,out):
    assert out.resolve() not in (original.resolve(),rebuilt.resolve())
    with zipfile.ZipFile(original) as src,zipfile.ZipFile(rebuilt) as build,zipfile.ZipFile(out,'w') as dst:
        for info in src.infolist():
            if not signature(info.filename):dst.writestr(info,build.read(info.filename) if info.filename in ('classes.dex','classes3.dex') else src.read(info.filename))

def verify(original,signed,expected,decoded,report):
    with zipfile.ZipFile(original) as src,zipfile.ZipFile(signed) as dst:
        assert dst.testzip() is None
        names=lambda z:{n for n in z.namelist() if not n.endswith('/') and not signature(n)}
        assert names(src)==names(dst)
        changed=sorted(n for n in names(src) if src.read(n)!=dst.read(n))
        assert changed==['classes.dex','classes3.dex'],changed
    def normal(p):
        s=p.read_text(encoding='utf-8')
        s=re.sub(r'(?m)^(\.field [^\n]*\bstatic\b[^\n]*?) = (?:false|null|0x0t)$',r'\1',s)
        if p.name in ('agj.smali','rkj.smali','EditingGate.smali','bui.smali','ReaderPreview.smali'):
            def method(m):
                labels=re.findall(r'^\s*(:[a-zA-Z0-9_]+)\s*$',m[0],re.M)
                ids={label:':label_'+str(i) for i,label in enumerate(labels)}
                return re.sub(r':[a-zA-Z0-9_]+',lambda x:ids.get(x[0],x[0]),m[0])
            s=re.sub(r'\.method .*?\.end method',method,s,flags=re.S)
            s='\n'.join(line.strip() for line in s.splitlines() if line.strip() and not line.strip().startswith(('.line ','#')))
        return s
    checked=0
    for folder in ['smali','smali_classes3']:
        a={p.relative_to(expected/folder):p for p in (expected/folder).rglob('*.smali')}
        b={p.relative_to(decoded/folder):p for p in (decoded/folder).rglob('*.smali')}
        assert a.keys()==b.keys(),folder
        differences=[str(k) for k in a if normal(a[k])!=normal(b[k])]
        assert not differences,(folder,differences)
        checked+=len(a)
    for folder,name in [('smali','agj'),('smali_classes3','rkj')]:
        text=(decoded/folder/(name+'.smali')).read_text(encoding='utf-8')
        assert text.count('Lhaodh/EditingGate;->allow(')==1
    helper=(decoded/'smali/haodh/EditingGate.smali').read_text(encoding='utf-8')
    for identity in ['197de470c37763badfff4eac96dd2e1b','6910cba463b7d84ec5281da0045facb2']:
        assert helper.count(identity)==1
    data={'version':'1.3.1-ai.2','versionCode':33,'abi':'arm64-v8a','sha256':hashlib.sha256(signed.read_bytes()).hexdigest(),'bytes':signed.stat().st_size,'changedEntries':changed,'checkedClassInventory':checked,'deviceTested':False,'features':['local AI controls and prepare-next action through extension 1.5.1','scoped Vietnamese editing gate','experimental original preview while waiting for editing'],'notIncluded':['automatic AI prefetch queue'],'runtimeValidation':'preview publication observed with USB mock; anchor and cancellation validation deferred at user request'}
    report.write_text(json.dumps(data,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(data,indent=2))

if __name__=='__main__':
    command,*args=sys.argv[1:]
    (repack if command=='repack' else verify)(*map(Path,args))
