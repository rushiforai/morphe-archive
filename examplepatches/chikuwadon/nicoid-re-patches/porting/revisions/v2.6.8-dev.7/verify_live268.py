"""Can also verify the AndroidManifest and all routing owners of the applied APK."""
import io, importlib.util, struct, sys, tempfile, subprocess
from pathlib import Path
from zipfile import ZipFile
A='e.e.a.NicoliveActivity'
E='e.e.a.LiveLinkEntry268'
R='nicoid/resources.zip'
def need(b,s):
    if not b:raise ValueError(s)
def mod(path):
    spec=importlib.util.spec_from_file_location('xmlliveverify',path)
    m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
def tree(data,root):
    m=mod(root/'porting/revisions/v2.6.3-dev.7/resource/merge_manifest.py')
    strings,_,_,_,nodes=m.parse(data)
    stack=[];sections={};other=[]
    for typ,b in nodes:
        if typ not in (0x102,0x103):
            other.append((typ,b));continue
        tag=strings[m.U32(b,20)]
        if typ==0x102:
            attrs={}
            for i in range(m.U16(b,28)):
                ns,k,raw,sz,pad,kind,value=struct.unpack_from('<IIIHBBI',b,16+m.U16(b,24)+i*m.U16(b,26))
                attrs[(strings[ns] if ns!=0xffffffff else '',strings[k])]=(kind,strings[value] if kind==3 else value)
            if tag=='activity':
                name=attrs[('http://schemas.android.com/apk/res/android','name')][1]
                need(name not in sections,'duplicate activity')
                stack.append(name);sections[name]=[]
            if stack:sections[stack[-1]].append((tag,attrs))
            else:other.append((typ,b))
        else:
            if stack:
                sections[stack[-1]].append(('/'+tag,{}))
                if tag=='activity':stack.pop()
            else:other.append((typ,b))
    return sections,other
def audit_resources(old,new,root):
    with ZipFile(io.BytesIO(old)) as a,ZipFile(io.BytesIO(new)) as b:
        need(a.namelist()==b.namelist(),'nested resource names differ')
        need([i for i in a.namelist() if a.read(i)!=b.read(i)]==['AndroidManifest.xml'],'non-manifest changed')
        orig=a.read('AndroidManifest.xml');data=b.read('AndroidManifest.xml')
    x,r=tree(orig,root);y,t=tree(data,root)
    need(r==t and set(y)==set(x)|{E},'non-activity components/permissions changed')
    for key in set(x)-{A}:need(x[key]==y[key],'other activity/filter changed')
    exp=('http://schemas.android.com/apk/res/android','exported')
    name=('http://schemas.android.com/apk/res/android','name')
    need(x[A][0][1][exp][1]!=0 and y[A][0][1][exp]==(18,0) and y[E][0][1][exp][1]!=0,'export contract')
    need(y[E][1:]==x[A][1:] and len(y[A])==2,'live filters lost, broadened or duplicated')
    need(y[A][0][1]==x[A][0][1]|{exp:(18,0)} and y[E][0][1]==x[A][0][1]|{name:(3,E)},'activity attributes changed')
    # Confirm independent Android attribute reader and PackageParser-sensitive names.
    validator=mod(root/'porting/tests/VerifyManifest.py')
    need(validator.verify(data)>0,'manifest validation')
    ns='http://schemas.android.com/apk/res/android'
    filters=[];current=None
    for tag,attrs in y[E][1:-1]:
        if tag=='intent-filter':current={}
        elif tag in ('action','category','data'):
            current.setdefault(tag,[]).append({k[1]:v[1] for k,v in attrs.items() if k[0]==ns})
        elif tag=='/intent-filter':filters.append(current)
    need(len(filters)==13,'filter count')
    for f in filters:
        need(f['action']==[{'name':'android.intent.action.VIEW'}] and
            {e['name'] for e in f['category']}=={'android.intent.category.DEFAULT','android.intent.category.BROWSABLE'},'not a web VIEW')
    canonical=[f for f in filters if f['data']==[{'scheme':'https','host':'live.nicovideo.jp','pathPrefix':'/watch/'}]]
    need(len(canonical)==1,'canonical filter')
    return data
def audit_dex(helper,native):
    def read(tree,n):return (tree/(n+'.smali')).read_text()
    suf='e/e/a/'
    a=read(helper,suf+'NicoliveActivity');n=read(helper,suf+'NicoliveData')
    e=read(helper,suf+'LiveLinkEntry268');u=read(helper,suf+'LiveLinkUri268')
    a=a[a.index('.method protected onNewIntent('):];a=a.split('.end method')[0]
    need('->fromIntent(' in a and '->activeBroadcast(' in a and '->watch(' in a,'warm route')
    need('LiveLinkUri268;->text(' in n and 'LiveLinkUri268;->uri(' in e and '->setClassName(' in e and '->startActivity(' in e,'native route')
    need('Ljava/net/URI;->getRawPath()' in u and 'Ljava/net/URI;->getRawAuthority()' in u,'raw checks')
    need('Landroid/webkit/WebView;' not in e and '->setSelector(' not in e and '->setData(' not in e,'external payload copied')
    need('LiveLinkEntry268;->fromShare(' in read(native,'com/sauzask/nicoid/intent/NicoidTextShareIntentActivity'),'share')
    for o in ('a','b'):need('LiveLinkEntry268;->fromInput(' in read(native,'com/sauzask/nicoid/NicoidTopActivity$b$'+o),'ID dialog')
def verify_applied(apk,expected_manifest,root,cp,bak):
    """Call with stable-derived manifest and same pinned baksmali as the MPP verifier."""
    import re
    from reproduce import prior
    names={'e/e/a/'+n for n in ('LiveLinkEntry268','LiveLinkUri268','NicoliveActivity','NicoliveData')}
    names.update('com/sauzask/nicoid/'+n for n in ('intent/NicoidTextShareIntentActivity','NicoidTopActivity$b$a','NicoidTopActivity$b$b'))
    remaining={'L'+n+';' for n in names}
    with ZipFile(apk) as z,tempfile.TemporaryDirectory() as td:
        p=Path(td);tree=p/'owners';tree.mkdir()
        need(z.read('AndroidManifest.xml')==expected_manifest,'unexpected applied AndroidManifest')
        seen=set()
        for n in z.namelist():
            if not re.fullmatch(r'classes(?:[2-9]|[1-9][0-9]+)?\.dex',n):continue
            d=z.read(n);types=set(prior.class_types(d))&remaining
            if not types:continue
            need(not seen&types,'duplicate live owner');seen|=types
            inp=p/n;inp.write_bytes(d)
            api={'035':'23','037':'24','038':'26','039':'28'}[d[4:7].decode()]
            subprocess.run(['java','-Xmx280m','-cp',cp,bak,'d','-a',api,'-j','1','--classes',','.join(sorted(types)),str(inp),'-o',str(tree)],check=True)
        need(seen==remaining,'missing applied live owner');audit_dex(tree,tree)
