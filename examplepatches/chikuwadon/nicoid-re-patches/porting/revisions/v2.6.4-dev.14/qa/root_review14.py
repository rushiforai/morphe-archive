"""Optional full independent verification of the two executable registry representations.
Never generates a patched class. The five allowed additions come from the reviewed lock,
not from the candidate registry. All old guards and all non-target instructions must match."""
from pathlib import Path
import json,sys,zipfile,re,subprocess,tempfile,os,hashlib
REG='app/nicoid/patches/LegacyOkHttpPrune262'
def need(ok,why):
    if not ok:raise ValueError(why)
def review_root(base,candidate,cache,lock,here, fingerprints):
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
        # Only remove exactly five final descriptor/add instruction pairs immediately before wrapper.
        seq=r'\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->add\(Ljava/lang/Object;\)Z'
        suffix=re.search('('+seq+r'){'+str(len(expected))+r'}\s*$',b[begin:pos])
        need(suffix is not None,'root registry lacks exact new insertion suffix')
        names=set(re.findall(seq,suffix.group(0)))
        need(names==expected,'wrong root registry descriptors')
        # Canonicalize whitespace only at insertion border, never in the old guards.
        split=begin+suffix.start();rest=b[pos:]
        normalized=b[:split].rstrip()+'\n\n'+rest
        pairs=[]
        for f in fingerprints:
            old_hash,new_hash=f['old'],f['new']
            need(re.fullmatch('[0-9a-f]{64}',old_hash) and re.fullmatch('[0-9a-f]{64}',new_hash) and old_hash!=new_hash,'invalid fingerprint pair')
            prefixes=[f['method']+chr(92)+'t',f['method']+chr(92)*2+'t'] if f.get('kind')=='method-prefixed' else ['']
            matches=[x for x in prefixes if a.count('"'+x+old_hash+'"')==1 and normalized.count('"'+x+new_hash+'"')==1]
            need(len(matches)==1,'fingerprint full literal count '+f['method'])
            prefix=matches[0];old_literal='"'+prefix+old_hash+'"';new_literal='"'+prefix+new_hash+'"'
            normalized=normalized.replace(new_literal,old_literal)
            pairs.append(f.get('kind','standalone')+'\t'+f['method']+'\t'+old_hash+'\t'+new_hash)
        (tmp/'fingerprints.tsv').write_text('\n'.join(pairs)+('\n' if pairs else ''))
        need(a==normalized,'unexpected Android registry/fingerprint code/field/debug drift')
        print('PASS: exact Android registry additions/fingerprint reverse, all other register/guard/cleanup instructions unchanged')
        exports=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
        subprocess.run(['java','-XX:-UsePerfData','-jar',str(cache/'deps/ecj.jar'),'-17','-nowarn','-proc:none',*exports,'-d',t,str(Path(__file__).with_name('JvmRegistryAudit14.java'))],check=True)
        subprocess.run(['java','-XX:-UsePerfData',*exports,'-cp',t,'JvmRegistryAudit14',str(tmp/'old.class'),str(tmp/'new.class'),str(tmp/'added.txt'),str(tmp/'fingerprints.tsv')],check=True)
