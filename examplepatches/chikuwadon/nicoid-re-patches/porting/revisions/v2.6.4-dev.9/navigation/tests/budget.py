#!/usr/bin/env python3
"""Projected real DEX warm-screen budgeting with host Android doubles (not device memory/FPS)."""
import argparse,subprocess,sys
from pathlib import Path
from zipfile import ZipFile
p=argparse.ArgumentParser()
for name in ('subject','enjarify','ecj','out'):p.add_argument(name,type=Path)
a=p.parse_args();sys.path.insert(0,str(a.enjarify))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
src=a.out/'src';cls=a.out/'classes';cls.mkdir(parents=True)
raw=a.subject.read_bytes() if a.subject.suffix=='.dex' else ZipFile(a.subject).read('nicoid/helpers.mpe')
found=0
for c in DexFile(raw).classes:
 if decode(c.name)=='e/e/a/TabWarmBudget309':
  path=cls/'e/e/a/TabWarmBudget309.class';path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(writeclass.toClassFile(c,options.NONE));found+=1
assert found==1
stubs={
'android/content/Context':'public class Context {public static String ACTIVITY_SERVICE="activity";public Object getSystemService(String s){return null;}}',
'android/app/Activity':'public class Activity extends android.content.Context {}',
'android/app/ActivityManager':'public class ActivityManager {public static class MemoryInfo {public boolean lowMemory;}public void getMemoryInfo(MemoryInfo i){}public boolean isLowRamDevice(){return false;}}',
'e/e/a/Models':'''class SavedTabs227 {static class Tab{String id;VideoTabHistory248 videoHistory248=new VideoTabHistory248();Tab(String i,int p){id=i;videoHistory248.e=new VideoTabHistory248.Entry(p);}}}
class VideoTabHistory248 {Entry e;Entry current(){return e;}static class Entry{int page;Entry(int p){page=p;}}}
class VideoTabInlineController248 {static class Parked{VideoTabHistory248.Entry entry;Parked(int p){entry=new VideoTabHistory248.Entry(p);}}}
class TabKeepD7 {static Held h;static boolean live(Held a){return a!=null;}static class Held{java.lang.ref.WeakReference<SavedTabs227.Tab> tab;}}''',
'e/e/a/Probe':'''import java.util.*;
class Probe{
 static int checks;
 static final long M=1048576;
 static void ok(boolean c){checks++;if(!c)throw new AssertionError("check "+checks);}
 static SavedTabs227.Tab t(String s,int p){return new SavedTabs227.Tab(s,p);}
 public static void main(String[] z){
  for(int n=0;n<=160;n++){
   int expected=n<24?2:n<48?3:n<80?4:6;
   ok(TabWarmBudget309.limit(false,false,n*M)==expected);
   ok(TabWarmBudget309.limit(true,false,n*M)==2);
   ok(TabWarmBudget309.limit(false,true,n*M)==2);
  }
  LinkedHashMap<String,VideoTabInlineController248.Parked> m=new LinkedHashMap<>(8,.75f,true);
  String v;
  for(int n=0;n<6;n++){
   m.put("i"+n,new VideoTabInlineController248.Parked(1));
  }
  ok(TabWarmBudget309.victimAt(m,null,1,6,null).equals("i0"));
  m.get("i0");ok(TabWarmBudget309.victimAt(m,null,1,6,null).equals("i1"));
  ok(TabWarmBudget309.victimAt(m,null,1,6,"i1").equals("i2"));
  m.clear();m.put("playA",new VideoTabInlineController248.Parked(0));m.put("i1",new VideoTabInlineController248.Parked(1));
  ok(TabWarmBudget309.victimAt(m,t("playB",0),0,6,null).equals("playA"));
  ok(TabWarmBudget309.victimAt(m,t("playB",0),1,6,null)==null);
  ok(TabWarmBudget309.victimAt(m,t("playB",0),0,6,"playA")==null);
  m.put("playC",new VideoTabInlineController248.Parked(0));
  ok(TabWarmBudget309.victimAt(m,null,0,6,"playA").equals("playC"));
  // A/B: alternating 6 info pages twice. Exactly demand created: no speculative screens.
  for(int cap:new int[]{2,6}){
   m.clear();String active=null;int fetch=0,hits=0;
   for(int round=0;round<2;round++)for(int k=0;k<6;k++){
    String id="t"+k;
    if(id.equals(active)){hits++;continue;}
    VideoTabInlineController248.Parked warm=m.remove(id);
    if(warm!=null){hits++;}
    else{fetch++;while((v=TabWarmBudget309.victimAt(m,active==null?null:t(active,1),1,cap,null))!=null)m.remove(v);}
    if(active!=null)m.put(active,new VideoTabInlineController248.Parked(1));active=id;
    ok(m.size()+1<=cap);
   }
   ok(fetch==(cap==2?12:6));ok(hits==(cap==2?0:6));
   System.out.printf("cap=%d coldMounts=%d warmHits=%d retained=%d%n",cap,fetch,hits,m.size()+1);
  }
  System.out.println("Budget projected DEX PASS "+checks+" checks");
 }
}
'''
}
for k,v in stubs.items():
 q=src/(k+'.java');q.parent.mkdir(parents=True,exist_ok=True);q.write_text('package '+k.rsplit('/',1)[0].replace('/','.')+';\n'+v)
subprocess.run(['java','-jar',str(a.ecj),'-1.8','-nowarn','-proc:none','-cp',str(cls),'-d',str(cls),*map(str,src.rglob('*.java'))],check=True)
subprocess.run(['java','-Xverify:all','-cp',str(cls),'e.e.a.Probe'],check=True)
