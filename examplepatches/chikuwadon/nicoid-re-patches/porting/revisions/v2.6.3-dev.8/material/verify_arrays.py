"""Execute the actual R8-generated straight-line R$styleable initializers.
Check full arrays against generated linked official symbol table, and verify
control-specific Material 1.14.0 arrays unchanged against previous real DEX."""
import pathlib as P,re,sys
program,base,new=map(P.Path,sys.argv[1:4]);families=sys.argv[4:]
def need(x,msg):
 if not x:raise ValueError(msg)
def num(s):
 return int(s.strip().removesuffix('t').removesuffix('s').removesuffix('L'),0)&0xffffffff
def arrays(s):
 m=re.search(r'(?ms)^\.method [^\n]*<clinit>\(\)V\n(.*?)^\.end method',s);need(m,'missing array init');b=m[1]
 data={n:[num(x) for x in re.findall(r'(?m)^\s+(-?0x[0-9a-fA-F]+|-?\d+)\s*$',v)]for n,v in re.findall(r'(?ms)^\s*(:[\w]+)\s*\n\s*\.array-data 4\n(.*?)\s*\.end array-data',b)}
 regs={};o={};pending=None
 for l in b.splitlines():
  l=l.strip()
  if l.startswith('return-void'):break
  if not l or l.startswith(('.',':','#')):continue
  x=l.split(' #')[0].split('    #')[0]
  if x.startswith(('const/4 ','const/16 ','const ','const/high16 ')):
   r,n=x.split(' ',1)[1].split(', ');regs[r]=num(n)
  elif x.startswith('new-array '):
   r,i,_=x.split(' ',1)[1].split(', ');regs[r]=[None]*regs[i]
  elif x.startswith('fill-array-data '):
   r,label=x.split(' ',1)[1].split(', ');need(len(regs[r])==len(data[label]),'array length mismatch');regs[r]=data[label][:]
  elif x.startswith('filled-new-array '):
   a=re.search(r'\{([^}]*)\}',x)[1];pending=[regs[r.strip()]for r in a.split(',') if r.strip()]
  elif x.startswith('move-result-object '):
   regs[x.split()[-1]]=pending;pending=None
  elif x.startswith('sput-object '):
   r,field=x.split(' ',1)[1].split(', ');n=field.split('->')[1].split(':')[0];need(n not in o,'duplicate array init');o[n]=regs[r][:]
  elif x.startswith('aput '):
   v,a,i=x.split(' ',1)[1].split(', ');regs[a][regs[i]]=regs[v]
  elif x.startswith('move-object '):
   a,v=x.split(' ',1)[1].split(', ');regs[a]=regs[v]
  else:raise ValueError('unexpected R array init '+x)
 return o
count=elems=same=0
for fam in families:
 prefix=P.Path('nicoid/re/material'+fam+'/isolated')
 for fp in sorted((new/prefix).rglob('R$styleable.smali')):
  rel=fp.relative_to(new/prefix);j=program/'r-src'/rel.parent/'R.java';need(j.is_file(),'R Java absent '+str(j))
  exp={n:[num(x)for x in v.split(',')if x]for n,v in re.findall(r'public static int\[\]\s+(\w+)=\{([^}]+)\};',j.read_text())}
  a=arrays(fp.read_text());oldfile=base/prefix/rel
  old=arrays(oldfile.read_text())if oldfile.exists() else {}
  for n,v in a.items():
   need(exp.get(n)==v,('R array mismatch',fam,str(rel),n,v,exp.get(n)));count+=1;elems+=len(v)
   if rel.as_posix().startswith('com/google/android/material/'):
    need(old.get(n)==v,('Material root array changed',fam,n));same+=1
print('PASS compiled R8 arrays',count,'elements',elems,'old Material root arrays unchanged',same)
