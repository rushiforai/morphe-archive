#!/usr/bin/env python3
"""Two exact reviewed types, and only two reviewed alignment NOPs. No general
DEX equivalence relaxation. Input trees must be actual baksmali outputs."""
from pathlib import Path
import re,sys,hashlib,json
spec={
 'MyPageRoutes298': ('.method static label(Landroid/content/Context;I)Ljava/lang/CharSequence;',19,'return-object p0','0x78',
 '1dba33a9094078664bec5e7ae22044c44f83dc2159a9eb92ec518cd47bc159fc','5474aa28db5cd71e25a9598b92993b877421744eafb5f3fc146f54f146af125b'),
 'PlayerPanel311$State': ('.method refresh()V',20,'return-void','0xf',
 '7c9117d2dcff9be3693768e43945b9e73bdc8af0bae980c99ef5096b761faf19','3b1e0462ee5325a1012db400cf05f49c04dd3feace3d9a49369c273701f6d1be')}
label=re.compile(r':[a-z_]+_[0-9a-f]+\b')
method=re.compile(r'^\.method [^\n]*\n.*?^\.end method$',re.M|re.S)
def sha(b):return hashlib.sha256(b).hexdigest()
def normalize(s,what,ver):
 header,side,term,key,*pins=spec[what];stats={'labels':0,'references':0,'catch':0,'switch_payloads':0,'jumbo':0,'reviewed_alignment_nop':0}
 def one(m):
  x=m.group()
  if x.splitlines()[0]==header and ver==side:
   # No arbitrary removal: only this NOP, immediate return then nop then packed switch payload.
   pad=re.compile(r'(?m)^    '+re.escape(term)+r'\n\n    nop\n\n    (:pswitch_data_[0-9a-f]+)\n    \.packed-switch '+re.escape(key)+r'$')
   matches=list(pad.finditer(x));assert len(matches)==1,(what,'padding pattern')
   a=matches[0];npos=x.index('    nop\n',a.start())
   defs={k.group(1):k.start() for k in re.finditer(r'(?m)^    (:[a-z_]+_[0-9a-f]+)$',x)}
   # The instruction has no label. Verify no catch range covers it, and that
   # all references to the after-pad label are switch payload pointers only.
   assert not any(pos==npos for pos in defs.values())
   for c in re.finditer(r'(?m)^    \.catch(?:all| +\S+) \{(:[a-z_]+_[0-9a-f]+) \.\. (:[a-z_]+_[0-9a-f]+)\} (:[a-z_]+_[0-9a-f]+)$',x):
    assert not(defs[c.group(1)]<=npos<defs[c.group(2)]),(what,'try covers pad')
   pl=a.group(1);refs=[l for l in x.splitlines() if pl in l and l.strip()!=pl]
   assert len(refs)==1 and refs[0].strip().startswith('packed-switch '),(what,'payload pointer')
   x=x[:npos-1]+x[npos+len('    nop\n\n')-1:]
   stats['reviewed_alignment_nop']+=1
  # Map the actual branch labels by each definition's ordinal in the full
  # instruction text, NOT by first use. Only labels outside quoted strings.
  defs={};defmatches=list(re.finditer(r'(?m)^    (:[a-z_]+_[0-9a-f]+)$',x))
  for i,k in enumerate(defmatches):assert k.group(1) not in defs;defs[k.group(1)]=':L'+str(i)
  stats['labels']+=len(defs)
  def line(l):
   parts=re.split(r'("(?:[^"\\]|\\.)*")',l)
   for i in range(0,len(parts),2):
    def repl(k):
     old=k.group()
     assert old in defs,(what,'undefined or invalid label',old,l)
     if not (l.startswith('    ') and l.strip()==old):stats['references']+=1
     return defs[old]
    # Smali descriptors and literal field names are retained. Only standalone
    # branch/handler/payload label tokens may match; normal type refs have ->.
    parts[i]=re.sub(r'(?<![\w/;>])'+label.pattern,repl,parts[i])
   line=''.join(parts)
   if line.startswith('    .catch'):stats['catch']+=1
   if line.startswith(('    .packed-switch','    .sparse-switch')):stats['switch_payloads']+=1
   if line.startswith('    const-string/jumbo '):
    stats['jumbo']+=1; line=line.replace('    const-string/jumbo ','    const-string ',1)
   return line
  return '\n'.join(map(line,x.split('\n')))
 out=method.sub(one,s)
 assert stats['reviewed_alignment_nop']==int(ver==side),(what,'expected one pad on specified side')
 return out,stats
def main():
 a,b=map(Path,sys.argv[1:3]);report={}
 for c,sp in spec.items():
  paths=[p/('e/e/a/'+c+'.smali') for p in (a,b)]
  raws=[p.read_bytes() for p in paths]
  hashes=[sha(s) for s in raws]
  assert hashes==list(sp[-2:]),(c,'unexpected input fingerprint',hashes)
  stripped,counts=zip(*(normalize(s.decode(),c,ver) for s,ver in zip(raws,(19,20))))
  if stripped[0]!=stripped[1]:
   import difflib
   raise AssertionError(c+' unexpected differences\n'+''.join(difflib.unified_diff(stripped[0].splitlines(True),stripped[1].splitlines(True))))
  for k in ('labels','references','catch','switch_payloads'):assert counts[0][k]==counts[1][k]
  report[c]={'raw_sha256':hashes,'normalized_sha256':sha(stripped[0].encode()),'counts':counts,'strict_removed_nop':{'version':sp[1],'method':sp[0],'after':sp[2],'before_packed_switch':sp[3]}}
  print(c,'exact match after reviewed encoding-only normalization:',report[c]['normalized_sha256'])
 print(json.dumps(report,indent=2))
if __name__=='__main__':main()
