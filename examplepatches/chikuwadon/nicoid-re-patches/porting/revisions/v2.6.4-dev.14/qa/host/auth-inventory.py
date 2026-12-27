import sys,zipfile,re
from collections import Counter
from pathlib import Path
sys.path.insert(0,sys.argv[2])
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify import dalvik
app=re.compile(r'^(?:e/e/a(?:/|$)|com/sauzask/nicoid/|app/nicoid/|nicoid/)')
rows=set(); errors=[]; methods=0
def auth_edge(owner,method,desc):
 # Read-only call inventory, not runtime claims.
 if owner in {'e/e/a/SessionCookie','e/e/a/SessionCookies194','e/e/a/LoginSupport','e/e/a/LoginWeb240','com/sauzask/nicoid/ModernLoginActivity','e/e/a/MyPageWebSession299'}:
  return True
 if owner=='e/e/a/VideoDetails' and method in {'cookie','initializeCookies','requireLogin','request','get','json','open','fetch'}:
  return True
 if owner=='e/e/a/v0' and (('CookieStore' in desc) or (method=='h' and desc=='(Landroid/content/Context;)Lorg/apache/http/client/CookieStore;')):
  return True
 return False
with zipfile.ZipFile(sys.argv[1]) as z:
 for k in z.namelist():
  if not re.fullmatch(r'classes\d*\.dex|nicoid/helpers\.mpe',k):continue
  if k=='classes.dex' and sys.argv[1].endswith('.mpp'):continue
  dex=DexFile(z.read(k));mid={}
  def m(i):
   if i not in mid:
    t=dex.method_id(i);mid[i]=(decode(t.cname),decode(t.name),decode(t.desc))
   return mid[i]
  for c in dex.classes:
   name=decode(c.name)
   if not app.search(name):continue
   try:c.parseData()
   except Exception as e:
    errors.append((name,type(e).__name__));continue
   for meth in c.data.methods:
    if not meth.code:continue
    methods+=1; method=decode(meth.id.name);desc=decode(meth.id.desc)
    for ins in meth.code.bytecode:
     if ins.type not in dalvik.INVOKE_TYPES:continue
     owner,call,targetdesc=m(ins.args[0])
     if auth_edge(owner,call,targetdesc):
      rows.add((name,method,desc,owner,call,targetdesc))
assert not errors,errors
p=Path(sys.argv[3])
p.write_text('\n'.join('\t'.join(x) for x in sorted(rows))+'\n')
print('app methods',methods,'distinct auth edges',len(rows),'unique callers',len({x[0]for x in rows}),'parse errors',len(errors))
print(Counter((x[3],x[4]) for x in rows).most_common(18))
