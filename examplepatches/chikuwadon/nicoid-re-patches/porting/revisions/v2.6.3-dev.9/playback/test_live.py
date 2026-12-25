#!/usr/bin/env python3
"""Run established live/HLS suite on actual applied DEX, not source builds."""
from pathlib import Path
from zipfile import ZipFile
import re,sys,subprocess as sp
apk,repo,tools,ej,out=map(Path,sys.argv[1:])
sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
out.mkdir(parents=True,exist_ok=True)
prefix='e/e/a/'
types=('LiveRecoveryPolicy','LiveStreamUpdatePolicy','HlsKeyRefreshPolicy','HlsFullSegmentPolicy','HlsFullSegmentPolicy$Result','HlsBlankSegmentPolicy','HlsBlankSegmentPolicy$Result','LiveWindowRecovery')
found=set()
with ZipFile(apk) as z:
 for n in z.namelist():
  if re.fullmatch(r'classes\d*\.dex',n):
   for c in DexFile(z.read(n)).classes:
    name=c.name.decode('ascii',errors='ignore')
    if name in {prefix+x for x in types}:
     f=out/(name+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE));found.add(name)
assert len(found)==len(types),found
src=repo/'porting/revisions/v2.0.0-dev.1/tests'
# Existing production policy tests converted only as needed for enjarify's absent inner-class annotations.
sources=[]
for x in types:
 f=src/(x+'Test.java')
 if f.exists():
  dest=out/f.name;dest.write_text(f.read_text().replace('HlsFullSegmentPolicy.Result','HlsFullSegmentPolicy$Result').replace('HlsBlankSegmentPolicy.Result','HlsBlankSegmentPolicy$Result'));sources.append(dest)
probe=out/'LiveWindowProbe.java';probe.write_text('''package e.e.a;
public class LiveWindowProbe {
 static void ok(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[]a){LiveWindowRecovery r=new LiveWindowRecovery();ok(r.claimAttempt(0));for(long t:new long[]{0,1,1000,29999})ok(!r.claimAttempt(t));ok(r.claimAttempt(30000));ok(!r.claimAttempt(59999));ok(r.claimAttempt(60000));r.reset();ok(r.claimAttempt(60000));System.out.println("PASS: app live-window recovery initial, 30s throttle, reset");}}
''');sources.append(probe)
sp.run(['java','-jar',str(tools/'deps/ecj.jar'),'-nowarn','-proc:none','-1.8','-cp',str(out),'-d',str(out),*map(str,sources)],check=True)
for f in sources:sp.run(['java','-ea','-Xverify:all','-cp',str(out),prefix.replace('/','.')+f.stem],check=True)
