"""Keep the exact reverse-comparison on JDK 25+, using verified public ASM rather than JDK internals."""
from pathlib import Path
import json,sys,zipfile,re,subprocess,tempfile,os,hashlib
REG='app/nicoid/patches/LegacyOkHttpPrune262'
def need(ok,why):
    if not ok:raise ValueError(why)
def review_root(base,candidate,cache,lock,here):
    tool_pins=json.loads((here.parents[1]/'v2.6.3-dev.4/inputs.json').read_text())
    pins=[k for k in sorted(tool_pins) if k.startswith('new/') or k=='deps/ecj.jar']
    for k in pins:
        need(hashlib.sha256((cache/k).read_bytes()).hexdigest()==tool_pins[k]['sha256'],'wrong cached tool:'+k)
    cp=os.pathsep.join(str(cache/k) for k in pins if k.startswith('new/'))
    with tempfile.TemporaryDirectory() as t:
        tmp=Path(t)
        expected=set(lock['added'])
        need(bool(expected),'expected exact new helper descriptors')
        (tmp/'added.txt').write_text('\n'.join(sorted(expected))+'\n')
        for label,file in [('old',base),('new',candidate)]:
            with zipfile.ZipFile(file) as z:
                (tmp/(label+'.class')).write_bytes(z.read(REG+'.class'))
                dex=tmp/(label+'.dex');dex.write_bytes(z.read('classes.dex'))
            subprocess.run(['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx280m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','26','-j','1','--classes','L'+REG+';',str(dex),'-o',str(tmp/label)],check=True)
        a=(tmp/'old'/(REG+'.smali')).read_text();b=(tmp/'new'/(REG+'.smali')).read_text()
        wrap='    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;'
        begin=b.index('.method static constructor <clinit>()V')
        pos=b.index(wrap,begin)
        # Only remove the exact reviewed final descriptor/add instruction pairs immediately before wrapper.
        seq=r'\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->add\(Ljava/lang/Object;\)Z'
        suffix=re.search('('+seq+r'){'+str(len(expected))+r'}\s*$',b[begin:pos])
        need(suffix is not None,'root registry lacks exact new insertion suffix')
        names=set(re.findall(seq,suffix.group(0)))
        need(names==expected,'wrong root registry descriptors')
        # Canonicalize whitespace only at insertion border, never in the old guards.
        split=begin+suffix.start();rest=b[pos:]
        normalized=b[:split].rstrip()+'\n\n'+rest
        need(a==normalized,'unexpected Android registry code/field/debug drift')
        print('PASS: exact Android registry additions, all other register/guard/cleanup instructions unchanged')
        import importlib.util
        asm=Path(__file__).resolve().parents[1]/'registry_asm.py'
        spec=importlib.util.spec_from_file_location('verified_registry_asm',asm);module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module)
        def run(*args):subprocess.run(['java','-XX:-UsePerfData',*map(str,args)],check=True)
        toolcp=module.compile_tool(here/'JvmRegistryAudit.java',cache,tmp,run)
        run('-cp',toolcp,'JvmRegistryAudit',tmp/'old.class',tmp/'new.class',tmp/'added.txt')
