"""Actual applied backup/playlist bytecode projected to JVM. Android framework classes
are only a compile/link boundary; no data from a real device is used. Pass authorized
local APK/MPP and already available Android/JSON/tools JARs."""
from pathlib import Path
import sys,zipfile,tempfile,subprocess,re,hashlib,io
subject,enjarify,ecj,jsonjar,androidjar=map(lambda s:Path(s).resolve(),sys.argv[1:6])
mode=sys.argv[6]; here=Path(__file__).resolve().parent
sys.path.insert(0,str(enjarify));from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
# Older Enjarify 31i decoding zero-extends 0x17 (const-wide/32), contradicting DEX.
# This made the real SettingsBackupData integer lower bound -2147483648 translate
# to +2147483648. Correct only the interpreter bug; production DEX is not edited.
from enjarify import dalvikformats
old_decode=dalvikformats.decode
def signed_decode(shorts,pos,opcode):
 end,args=old_decode(shorts,pos,opcode)
 if opcode==0x17 and args[-1]>=1<<31 and args[-1]<1<<32:
  args[-1]-=1<<32
 return end,args
dalvikformats.decode=signed_decode
assert signed_decode([0x17,0,0x8000],0,0x17)[1][-1]==-2147483648
assert signed_decode([0x17,0xffff,0x7fff],0,0x17)[1][-1]==2147483647

roots={'PlaylistBackup213','LocalPlaylistData','HistoryRules','PlaylistDates262','PlaylistLength263','PlaylistSummary262','SettingsBackup','SettingsBackupData','FlatUi191','MiniGeometry263','PlaybackPreferences','InertiaDuration262','PlayerSettings','BackupExport262'}; exact={'e/e/a/BulkVideoActions215$Video','e/e/a/LocalPlaylists$Edit','e/e/a/PlaylistStorage$Edit','e/e/a/VideoMiniPlayer$Placement'}
if mode == 'current':
 sys.path.insert(0,str(here.parents[3]/'tests'))
 from current_policy_cases import owners, policy_cases
 from current_live_cases import OWNERS, run_live_cases, select_support_methods
 import current_tap_cases, current_notification_cases as notification, current_player_gap_cases as player_gaps
 from current_interaction_cases import OWNERS as interaction_owners, EXACT as interaction_exact, select_methods, run_interaction_cases
 roots.update(owners | OWNERS | interaction_owners | current_tap_cases.OWNERS | player_gaps.OWNERS)
 exact.update(interaction_exact | notification.EXACT | player_gaps.EXACT)
 roots.update(('WebViewSecurityPolicy','UploaderMenu277','UiStrings','LocalePatch215','ContentFilterRules','HistoryLimit120','SecurityPolicy240','VideoCountRules','ManualCookie','GestureRules','PostingRules','CacheSupport'))
with tempfile.TemporaryDirectory() as folder:
 p=Path(folder);out=p/'classes';out.mkdir()
 with zipfile.ZipFile(subject) as z:
  names=[n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)] if 'nicoid/helpers.mpe' not in z.namelist() else [n for n in z.namelist() if n.startswith('nicoid/') and n.endswith('.mpe')]
  found=set()
  def dex_assets():
   for n in names:
    yield z.read(n), False
   if mode=="current" and "nicoid/method-delta.dex" in z.namelist():
    yield z.read("nicoid/method-delta.dex"), True
   if 'nicoid/cast-sdk.zip' in z.namelist():
    with zipfile.ZipFile(io.BytesIO(z.read('nicoid/cast-sdk.zip'))) as sdk:
     for n in sdk.namelist():
      if n.endswith('.dex'): yield sdk.read(n), False
  requested=set(sys.argv[9].split(',')) if mode=='current' else set()
  disassembled=set()
  # Current feature transport uses a shared actual lock/type router even for
  # pre-existing playlist/FPS settings. Detect the dependency in the emitted
  # definitions, not a version number; legacy non-current fixtures are unchanged.
  current_features=False
  for dex,overlay in dex_assets():
   classes=DexFile(dex).classes
   if mode=='current' and not overlay and any(decode(c.name)=='e/e/a/FeatureBackup272' for c in classes):
    current_features=True
    roots.update(('FeatureBackup272','SeriesProgress268'))
   if requested:
    hits={decode(c.name) for c in classes}&requested
    if overlay:
     hits &= {"com/sauzask/nicoid/NicoidVideoFragment"}
    if hits:
     if hits&disassembled:raise ValueError('duplicate runtime definition '+str(hits&disassembled))
     (p/'input.dex').write_bytes(dex)
     subprocess.run(['java','-cp',sys.argv[8],'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1',
       '--classes',','.join('L'+x+';' for x in sorted(hits)),'-o',sys.argv[7],str(p/'input.dex')],check=True)
     disassembled.update(hits)
   if overlay: continue  # Partial stock method overlay, not a helper library.
   for c in classes:
    name=decode(c.name)
    if (name.startswith('e/e/a/') and name[6:].split('$')[0] in roots) or name in exact:
     if name in found:raise ValueError('duplicate actual class '+name)
     # A method-local test projects only the real sort methods. Other uploader
     # callbacks require the Android activity/network stack, not this fixture.
     if mode=='current' and name=='e/e/a/UploaderMenu277':
      c.parseData()
      c.data.methods=[m for m in c.data.methods if m.id.name in (b'placeInOrder',b'placeAfter')]
     if current_features and name.startswith('e/e/a/SeriesProgress268'):
      # The real restored() runs for successful old settings imports too.
      # Keep that actual state invalidation and its real static initialization,
      # not unrelated fetch/playback endpoints (validated in the feature suite).
      c.parseData()
      c.data.methods=[m for m in c.data.methods if m.id.name in (b'<clinit>',b'restored',b'<init>')]
     if mode=='current':
      select_support_methods(name[6:], c)
      select_methods(name[6:], c)
      notification.select_notification_methods(name,c)
      player_gaps.select_methods(name[6:],c)
     dest=out/(name+'.class');dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(writeclass.toClassFile(c,options.NONE));found.add(name)
 if disassembled!=requested:raise ValueError('actual contract owners missing: '+str(requested-disassembled))
 if not ({'e/e/a/'+x for x in roots}|exact)<=found:raise ValueError(found)
 print('Actual projected types:',sorted(found),flush=True)
 cp=':'.join(map(str,(out,jsonjar,androidjar)))
 java=['java','-XX:-UsePerfData']
 dependencies=[]
 if mode=='current' and current_features:
  # These new feature branches are deliberately outside this legacy fixture.
  # Fail closed if a bookmark or local NG payload reaches them rather than
  # silently accepting an untested feature. Their exact validators and full
  # transport are separately covered by the current feature model/API tests.
  for name,source in {
   'Bookmarks268':'''package e.e.a;
    final class Bookmarks268 {
      static boolean isBackupKey(String key){throw new AssertionError("bookmark key outside generic backup fixture");}
      static void validateBackup(String key,Object v){throw new AssertionError("bookmark data outside generic backup fixture");}
    }''',
   'LocalNgStore268':'''package e.e.a;
    final class LocalNgStore268 {
      static void validateBackup(String key,Object value){
        if ("nicoid_local_ng_rules_268".equals(key))
          throw new AssertionError("local NG data outside generic backup fixture");
      }
    }'''
  }.items():
   f=p/(name+'.java');f.write_text(source,encoding='utf8');dependencies.append(str(f))
 subprocess.run(java+['-jar',str(ecj),'-8','-nowarn','-proc:none','-cp',cp,'-d',str(out),str(here/'SortBackupIndependent.java'),*(str(f) for f in sorted((here/'stubs').rglob('*.java'))),*dependencies],check=True)
 subprocess.run(java+['-Xverify:all','-cp',cp,'e.e.a.SortBackupIndependent',mode],check=True)
 if mode == 'current':
  rev=here.parents[2]
  login=rev/'v2.4.6-dev.10/tests'
  sources=[*(login/'android/webkit').glob('*.java'),login/'e/e/a/WebViewSecurityPolicyTest.java',rev/'v2.4.6-dev.9/UploaderOrderTest.java']
  shared=here.parents[3]/'tests'
  cases=['UiStringsTest','ContentHistoryRulesTest','VideoCountRulesTest','ManualCookieTest','GestureRulesTest','PostingRulesTest','CacheSupportTest']
  sources.extend(shared/(n+'.java') for n in cases)
  policies=policy_cases(rev,p)
  sources.extend(f for f,_ in policies)
  subprocess.run(java+['-jar',str(ecj),'-8','-nowarn','-proc:none','-cp',cp,'-d',str(out),*map(str,sources)],check=True)
  failures=[]
  names=[test if test=='GestureRulesTest' else 'e.e.a.'+test for test in cases]
  for test in names+[name for _,name in policies]:
   if subprocess.run(java+['-Xverify:all','-Dnicoid.test.current=true','-cp',cp,test]).returncode:failures.append(test)
  if failures:raise RuntimeError('current payload regression(s): '+', '.join(failures))
  for name in ('WebViewSecurityPolicyTest','UploaderOrderTest'):
   subprocess.run(java+['-Xverify:all','-cp',cp,'e.e.a.'+name],check=True)
  run_live_cases(rev,p,cp,ecj)
  current_tap_cases.run_cases(shared,p,cp,ecj)
  run_interaction_cases(rev,p,cp)
  notification.run_notification_cases(shared,p,cp,ecj)
  player_gaps.run_cases(rev,p,cp,ecj)
 print('Actual asset SHA-256:',hashlib.sha256(subject.read_bytes()).hexdigest())
