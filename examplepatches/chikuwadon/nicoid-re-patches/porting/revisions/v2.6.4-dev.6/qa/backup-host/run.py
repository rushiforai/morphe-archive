"""Actual applied backup/playlist bytecode projected to JVM. Android framework classes
are only a compile/link boundary; no data from a real device is used. Pass authorized
local APK/MPP and already available Android/JSON/tools JARs."""
from pathlib import Path
import sys,zipfile,tempfile,subprocess,re,hashlib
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
with tempfile.TemporaryDirectory() as folder:
 p=Path(folder);out=p/'classes';out.mkdir()
 with zipfile.ZipFile(subject) as z:
  names=[n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)] if 'nicoid/helpers.mpe' not in z.namelist() else ['nicoid/helpers.mpe','nicoid/material-slider.mpe']
  found=set()
  for n in names:
   for c in DexFile(z.read(n)).classes:
    name=decode(c.name)
    if (name.startswith('e/e/a/') and name[6:].split('$')[0] in roots) or name in exact:
     if name in found:raise ValueError('duplicate actual class '+name)
     dest=out/(name+'.class');dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(writeclass.toClassFile(c,options.NONE));found.add(name)
 if not ({'e/e/a/'+x for x in roots}|exact)<=found:raise ValueError(found)
 print('Actual projected types:',sorted(found),flush=True)
 cp=':'.join(map(str,(out,jsonjar,androidjar)))
 java=['java','-XX:-UsePerfData']
 subprocess.run(java+['-jar',str(ecj),'-8','-nowarn','-proc:none','-cp',cp,'-d',str(out),str(here/'SortBackupIndependent.java'),*(str(f) for f in sorted((here/'stubs').rglob('*.java')))],check=True)
 subprocess.run(java+['-Xverify:all','-cp',cp,'e.e.a.SortBackupIndependent',mode],check=True)
 print('Actual asset SHA-256:',hashlib.sha256(subject.read_bytes()).hexdigest())
