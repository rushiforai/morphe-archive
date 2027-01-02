import sys,pathlib,io
from zipfile import ZipFile
sys.path.insert(0,sys.argv[2])
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
from enjarify import dalvikformats
old=dalvikformats.decode
def signed(shorts,pos,opcode):
 end,args=old(shorts,pos,opcode)
 if opcode==0x17 and args[-1]>=1<<31:args[-1]-=1<<32
 return end,args
dalvikformats.decode=signed
roots=set('SettingsBackupData SettingsBackup FeatureBackup272 LocalNgStore268 LocalNgRules268 Bookmarks268 SeriesProgress268 PlaylistBackup213 LocalPlaylistData HistoryRules PlaybackPreferences FlatUi191 MiniGeometry263 PlayerSettings InertiaDuration262 NgCommentSettings CommentAppearance192 VideoTabHistory248 PlaylistDates262 PlaylistLength263 QueueMetadata265 SeriesMetadata215 VideoMiniPlayer NicoliveNg NicoliveService NicoliveData MediaArtwork248'.split())
def payloads():
 with ZipFile(sys.argv[1]) as z:
  for n in z.namelist():
   if n.startswith('nicoid/') and n.endswith('.mpe'):
    yield z.read(n)
  with ZipFile(io.BytesIO(z.read('nicoid/cast-sdk.zip'))) as cast:
   for n in cast.namelist():
    if n.endswith('.dex'):
     yield cast.read(n)
for dex in payloads():
 for c in DexFile(dex).classes:
  name=c.name.decode('ascii',errors='replace')
  if (name.startswith('e/e/a/') and name[6:].split('$')[0] in roots) or name.startswith('com/google/re2j/'):
   f=pathlib.Path(sys.argv[3])/(name+'.class');f.parent.mkdir(parents=True,exist_ok=True)
   if name=='e/e/a/QueueMetadata265':
    c.parseData();c.data.methods=[m for m in c.data.methods if m.id.name.decode() in {'safeThumb'}]
   if name=='e/e/a/MediaArtwork248':
    c.parseData();c.data.methods=[m for m in c.data.methods if m.id.name.decode() in {'validCdn','valid','<clinit>'}]
   if name=='e/e/a/SeriesProgress268':
    c.parseData();c.data.methods=[m for m in c.data.methods if m.id.name.decode() in {'<clinit>','<init>','validateBackup','shelves','marks','sid','vid','digits','artwork','saneString','isBackupKey','reader','check','string','name'}]
   if name in ('e/e/a/FlatUi191','e/e/a/PlayerSettings','e/e/a/SettingsBackup','e/e/a/NgCommentSettings','e/e/a/InertiaDuration262','e/e/a/MiniGeometry263'):
    selected={'FlatUi191':{'seekBackup240','<clinit>'},'PlayerSettings':{'registerBackupTypes','<clinit>'},'SettingsBackup':{'known','<clinit>'},'NgCommentSettings':{'lengthValues','<clinit>'},'InertiaDuration262':{'register','<clinit>'},'MiniGeometry263':{'register','<clinit>'}}[name.split('/')[-1]]
    c.parseData();c.data.methods=[m for m in c.data.methods if m.id.name.decode() in selected]
   f.write_bytes(writeclass.toClassFile(c,options.NONE))
print('projected')
