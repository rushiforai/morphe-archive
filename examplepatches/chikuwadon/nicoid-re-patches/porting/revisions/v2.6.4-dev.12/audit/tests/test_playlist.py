"""Check the catalog callsite and project the actual count/index + containsKey query onto Java. Android Views excluded."""
from pathlib import Path
import os,re,sys,subprocess,tempfile,zipfile
p,c,cache,en=map(Path,sys.argv[1:]);sys.path.insert(0,str(en))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
cp=os.pathsep.join(map(str,sorted((cache/'new').glob('*.jar'))))
cl='LocalPlaylists$Page';summ='PlaylistSummary262'
def run(*args):subprocess.run(args,check=True)
def method(t,n):return re.search(r"^\.method (?:[^\n]* )?"+re.escape(n)+r"\([^\n]*\n.*?^\.end method$",t,re.M|re.S).group()
def dex(f):return f.read_bytes() if f.suffix=='.dex' else zipfile.ZipFile(f).read('nicoid/helpers.mpe')
with tempfile.TemporaryDirectory() as d:
 w=Path(d); out=w/'classes';out.mkdir(); src=w/'src';src.mkdir()
 for label,file in [('parent',p),('candidate',c)]:
  disk=w/(label+'.dex');disk.write_bytes(dex(file)); tree=w/label
  run('java','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes','Le/e/a/'+cl+';,Le/e/a/'+summ+';',disk,'-o',tree)
  f=tree/'e/e/a'; cat=method((f/(cl+'.smali')).read_text(),'catalog')
  assert cat.index('->index(')<cat.index('->summary262:')
  if label=='parent':
   assert cat.count('->videos:Lorg/json/JSONArray;')==5 and cat.count('Ljava/util/HashMap;->containsKey(')==0
   beforecat=cat
   s=(f/(summ+'.smali')).read_text()
   (src/'Summary.smali').write_text('.class public Le/e/a/PlaylistSummary262;\n.super Ljava/lang/Object;\n'+method(s,'index')+'\n'+method(s,'seconds')+'\n')
  else:
   # The old two scans used optString("folder").isEmpty(); new v15 boolean feeds EXACTLY the original consumers.
   assert cat.count('->videos:Lorg/json/JSONArray;')==1 and cat.count('->containsKey(')==1
   q=re.search(r'iget-object v4, v0, Le/e/a/LocalPlaylists\$Page;->summary262:Ljava/util/HashMap;\s+const-string v15, ""\s+(invoke-virtual \{v4, v15\}, Ljava/util/HashMap;->containsKey\(Ljava/lang/Object;\)Z)\s+move-result v15',cat)
   assert q
   assert len(re.findall(r'if-eqz v15, :\w+',cat))==2
   assert re.search(r'const-string v15, "folder"',beforecat) and beforecat.count('->optString(Ljava/lang/String;)Ljava/lang/String;')==cat.count('->optString(Ljava/lang/String;)Ljava/lang/String;')+2
   assert re.search(r'if-lez v4, :\w+\s+move v1, v13',beforecat) and re.search(r'if-eqz v15, :\w+\s+move v1, v13',cat)
   assert re.search(r'if-eqz v1, :([^\s]+)\s+if-eqz v3, :\1',beforecat) and re.search(r'if-eqz v1, :([^\s]+)\s+if-eqz v15, :\1',cat)
   (src/'Query.smali').write_text('.class public Le/e/a/Query312;\n.super Ljava/lang/Object;\n.method public static from(Ljava/util/HashMap;)Z\n.registers 3\nmove-object v0,p0\nconst-string v1,""\n'+q[1].replace('{v4, v15}','{v0, v1}')+'\nmove-result v0\nreturn v0\n.end method\n')
 tiny=w/'project.dex';run('java','-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','1',src,'-o',tiny)
 for cls in DexFile(tiny.read_bytes()).classes:
  cls.parseData(); f=out/(decode(cls.name)+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(cls,options.NONE))
 java=w/'java';java.mkdir()
 files={'JSONObject.java':'package org.json; public class JSONObject extends java.util.HashMap<String,Object> {public String optString(String k){Object v=get(k);return v==null?"":String.valueOf(v);}}',
 'JSONArray.java':'package org.json; public class JSONArray extends java.util.ArrayList<Object>{public int reads;public int length(){return size();}public JSONObject optJSONObject(int i){reads++;Object v=get(i);return v instanceof JSONObject?(JSONObject)v:null;}}'}
 for name,data in files.items():(java/name).write_text(data)
 run('java','-jar',cache/'deps/ecj.jar','-8','-nowarn','-cp',out,'-d',out,*java.glob('*.java'),Path(__file__).with_name('PlaylistProbe312.java'));run('java','-Xverify:all','-cp',out,'e.e.a.PlaylistProbe312')
