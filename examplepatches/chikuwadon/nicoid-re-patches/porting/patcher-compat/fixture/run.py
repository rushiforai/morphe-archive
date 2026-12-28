#!/usr/bin/env python3
"""Real offline Patcher JVM fixture. No real application, keys, downloads or private assets required."""
import argparse, hashlib, json, os, re, shutil, struct, subprocess as sp, zipfile
from pathlib import Path
if not __debug__: raise RuntimeError('validation requires enabled Python assertions')
H=Path(__file__).resolve().parent
def command(cmd,**kwargs):
    return sp.run([str(x) for x in cmd],check=True,**kwargs)
def runtime_classpath(engine, dependencies):
    """The engine JAR is first; dependencies are the verified runtime variant, not a merged archive."""
    jars = [Path(x).resolve() for x in (engine, *dependencies)]
    if len(set(jars)) != len(jars) or any(not x.is_file() or x.suffix != '.jar'
                                        or os.pathsep in str(x) for x in jars):
        raise ValueError('invalid/duplicate runtime JAR path')
    return os.pathsep.join(map(str, jars))

def sha(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()
def binary_manifest():
    # Minimal binary Android XML, no Android SDK, credentials, or vendor artifact needed.
    p=lambda fmt,*xs:struct.pack('<'+fmt,*xs)
    chunk=lambda k,h,b:p('HHI',k,8+len(h),8+len(h)+len(b))+h+b
    names=['minSdkVersion','versionCode','versionName','targetSdkVersion','manifest','package','fixture.test','application','1.0','android','http://schemas.android.com/apk/res/android','uses-sdk']; data=b''; offsets=[]
    for n in names:
        a=n.encode();offsets.append(len(data));data+=bytes([len(a),len(a)])+a+b'\0'
    data+=b'\0'*((-len(data))%4)
    pool=chunk(1,p('IIIII',len(names),0,256,28+len(names)*4,0),p('I'*len(names),*offsets)+data)
    N=0xffffffff
    def start(n,attrs=b''):
        return chunk(0x102,p('II',1,N),p('IIHHHHHH',N,n,20,20,len(attrs)//20,0,0,0)+attrs)
    def end(n):
        return chunk(0x103,p('II',1,N),p('II',N,n))
    attrs=lambda ns,key,raw,typ,val:p('IIIHBBI',ns,key,raw,8,0,typ,val)
    ids=chunk(0x180,b'',p('IIII',0x0101020c,0x0101021b,0x0101021c,0x01010270))
    ns=lambda ty:chunk(ty,p('II',1,N),p('II',9,10))
    body=(pool+ids+ns(0x100)+start(4,attrs(N,5,6,3,6)+attrs(10,1,N,16,1)+attrs(10,2,8,3,8))
          +start(11,attrs(10,0,N,16,26)+attrs(10,3,N,16,33))+end(11)+start(7)+end(7)+end(4)+ns(0x101))
    return chunk(3,b'',body)
def zwrite(z,n,b):
    i=zipfile.ZipInfo(n,(2024,1,1,0,0,0));i.compress_type=zipfile.ZIP_DEFLATED;z.writestr(i,b)
def build(a,w):
    cls=w/'classes';cls.mkdir();src=[H/'Probe.java',H/'Host.java']
    compiler=['java','-jar',a.ecj,'-source','8','-target','8','-nowarn'] if a.ecj else ['javac','--release','8']
    command(compiler+['-cp',a.classpath,'-d',cls,*src])
    decl=lambda key,field:'.class public Lfixture/'+key+';\n.super Ljava/lang/Object;\n.field public '+field+':I\n'
    (w/'host').mkdir();shutil.copy2(cls/'Host.class',w/'host'/'Host.class')
    for name,items in [('original',[('A','oldMarker'),('B','keepMarker')]),('collision',[('A','oldMarker'),('B','keepMarker'),('C','intruderMarker')]),('replacement',[('A','newMarker'),('C','addedMarker')]),('addition',[('C','addedMarker')])]:
        d=w/name;d.mkdir()
        for k,f in items:(d/(k+'.smali')).write_text(decl(k,f))
        command(['java','-cp',a.classpath,'com.android.tools.smali.smali.Main','assemble','-o',w/(name+'.dex'),d])
    for name in ('original','collision'):
        with zipfile.ZipFile(w/(name+'.apk'),'x') as z:
            zwrite(z,'AndroidManifest.xml',binary_manifest());zwrite(z,'classes.dex',(w/(name+'.dex')).read_bytes())
    with zipfile.ZipFile(w/'fixture.mpp','x') as z:
        zwrite(z,'META-INF/MANIFEST.MF',b'Manifest-Version: 1.0\r\nName: Compatibility fixture\r\nVersion: 1.0.0\r\nPatcher-Version: 2.5.0\r\n\r\n')
        if a.index: zwrite(z,'META-INF/morphe/patch-classes',b'version=1\nmax-class-file-version=52\nfixture.Probe\n')
        for f in sorted((cls/'fixture').rglob('*.class')):zwrite(z,f.relative_to(cls).as_posix(),f.read_bytes())
        for name in ('addition.dex','replacement.dex'):zwrite(z,name,(w/name).read_bytes())
def inventory(apk):
    by={}
    with zipfile.ZipFile(apk) as z:
        for n in z.namelist():
            if not re.fullmatch(r'classes(?:[2-9]|[1-9]\d+)?\.dex',n):continue
            d=z.read(n);u=lambda i:struct.unpack_from('<I',d,i)[0]
            def string(i):
                p=u(u(60)+i*4)
                while d[p]&128:p+=1
                return d[p+1:d.index(b'\0',p+1)].decode('ascii')
            for i in range(u(96)):
                o=u(100)+32*i;t=string(u(u(68)+4*u(o)));assert t not in by,(t,'duplicate')
                # Report the declared field whose defining type is this class (tiny synthetic files only).
                fields=[string(u(u(84)+8*j+4)) for j in range(u(80)) if struct.unpack_from('<H',d,u(84)+8*j)[0]==u(o)]
                by[t]=fields
    return by
def apply(a,w,src):
    prefix=['java','-Xmx560m','-XX:ActiveProcessorCount=2']
    with zipfile.ZipFile(a.runtime) as z:
        v=z.read('app/morphe/patcher/version.properties').decode().strip()
        # Select expected result from a real invocation, independent of filename.
    rows=[]
    for case,marker in [('normal',None),('collision','planned extension collision'),('preflight','preflight-veto'),('merge-order','proved-default-merge-not-replacement'),('final-veto','final-veto'),('fail-after-remove','post-remove-veto')]:
        output=w/(case+'-out.apk');log=w/(case+'.log')
        cp=os.pathsep.join([str(src/'host'),a.classpath])
        args=prefix+['-Dfixture.mode='+case,'-cp',cp,'Host',src/'fixture.mpp',src/(('collision' if case=='collision' else 'original')+'.apk'),w/('work-'+case),output,'Fixture']
        with log.open('wb') as f:r=sp.run([str(x) for x in args],stdout=f,stderr=sp.STDOUT)
        txt=log.read_text(errors='replace')
        if case=='normal':
            if r.returncode:raise RuntimeError(txt[-5500:])
            modern='route=public-remove-extend' in txt;assert modern or 'route=legacy-add' in txt
            if a.expect is not None:assert modern==(a.expect=='modern'),f'unexpected route on {v}'
        # An old Patcher has no removal to veto; the fallback fixture legitimately remains unaffected.
        if case=='fail-after-remove' and not modern:marker=None
        if marker:
            if not(r.returncode and marker in txt and not output.exists()):raise RuntimeError(f'{case} did not fail closed: '+txt[-3000:])
        else:
            assert not r.returncode and output.exists(),txt[-1000:]
            expected={'Lfixture/A;':['newMarker' if modern else 'oldMarker'],'Lfixture/B;':['keepMarker'],'Lfixture/C;':['addedMarker']}
            assert inventory(output)==expected,inventory(output)
        rows.append(case)
    print(json.dumps(dict(patcher=v,mpp_sha256=sha(src/'fixture.mpp'),route='modern' if modern else 'legacy-fixture',scenarios=rows,host='Maven/JVM' if a.dependency else 'Desktop/JVM',android_tested=False)))
if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--runtime',required=True,type=lambda x:Path(x).resolve());p.add_argument('--dependency',type=Path,action='append',default=[],help='verified official runtime dependency JAR, in classpath order');p.add_argument('--work',required=True,type=lambda x:Path(x).resolve());p.add_argument('--ecj');p.add_argument('--index',action='store_true',help='build with official optional patch class index');p.add_argument('--prepared',type=lambda x:Path(x).resolve(),help='previous build dir; runs exact same MPP, without recompiling');p.add_argument('--expect',choices=['modern','legacy']);a=p.parse_args()
    a.classpath=runtime_classpath(a.runtime,a.dependency)
    a.work.mkdir(parents=True,exist_ok=False);source=a.prepared or a.work
    if not a.prepared:build(a,a.work)
    apply(a,a.work,source)
