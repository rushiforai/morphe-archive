"""Validate the historical and current Manager registry and independently rebind desktop/Manager."""
import re,subprocess,zipfile,json,hashlib
from pathlib import Path as P
HERE=P(__file__).resolve().parent
REG='app/nicoid/patches/LegacyOkHttpPrune262'
ANCHOR='    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;'
CTOR='    invoke-direct {v0, v2}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V'
def must(ok,m):
 if not ok:raise ValueError(m)
def inspect(s):
 begin=s.index('.method static constructor <clinit>()V');ctor=s.index(CTOR,begin);gate=s.index(ANCHOR,ctor);end=s.index('->ADDED221:Ljava/util/Set;',gate)
 must(begin<ctor<gate<end,'registry boundaries')
 initial=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v\d+, "(L[^;]+;)"',s[begin:ctor])
 must(len(initial)==1362 and len(set(initial))==1362,'historical registry inventory')
 delta=s[ctor+len(CTOR):gate]
 pat=r'\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->(add|remove)\(Ljava/lang/Object;\)Z'
 entries=re.findall(pat,delta)
 must(not re.sub(pat,'',delta).strip(),'unexpected registry instructions')
 current=set(initial)
 for d,op in entries:
  if op=='add':must(d not in current,'existing insertion');current.add(d)
  else:must(d in current,'existing removal');current.remove(d)
 return initial,current,gate
def apply(base,tree,tools,out,additions):
 f=tree/(REG+'.smali');s=f.read_text();initial,current,gate=inspect(s)
 must(len(current)==1345 and not current&set(additions) and len(additions)==len(set(additions)),'effective registry additions')
 new=''.join('    const-string v3, "'+d+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for d in sorted(additions))
 f.write_text(s[:gate]+new+s[gate:]);must(inspect(f.read_text())[1]==current|set(additions),'Manager exact effective set')
 c=out/'registry';c.mkdir()
 with zipfile.ZipFile(base) as z:(c/'old.class').write_bytes(z.read(REG+'.class'))
 for n,rows in [('initial',initial),('effective',sorted(current)),('additions',sorted(additions))]:(c/n).write_text('\n'.join(rows)+'\n')
 exp=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
 subprocess.run(['java','-XX:ActiveProcessorCount=1','-Xmx160m','-jar',str(tools/'deps/ecj.jar'),'-17','-nowarn','-proc:none',*exp,'-d',str(c),str(HERE/'Registry9.java')],check=True)
 result=c/'new.class'
 subprocess.run(['java','-XX:ActiveProcessorCount=1','-Xmx160m',*exp,'-cp',str(c),'Registry9',str(c/'old.class'),str(result),str(c/'initial'),str(c/'effective'),str(c/'additions')],check=True)
 return result.read_bytes()
