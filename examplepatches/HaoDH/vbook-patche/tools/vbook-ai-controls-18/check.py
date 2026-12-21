"""Offline host checks; no phone commands or network/provider calls."""
from pathlib import Path
import subprocess,sys,struct
S=Path(__file__).resolve().parent
java,android,out=map(lambda x:Path(x).resolve(),sys.argv[1:])
out.mkdir(parents=True,exist_ok=True)
def run(*args):subprocess.run([str(x) for x in args],check=True)
def group(name,sources,classes):
 target=out/name;target.mkdir(exist_ok=True)
 sources=[s for s in sources if s != t/'cursor/android/util/Log.java']
 run(java/'javac.exe','-encoding','UTF-8','-cp',android,'-d',target,t/'android/util/Log.java',*sources)
 if name=='storage':
  raw=(target/'NativeDbCallback.class').read_bytes();count=struct.unpack_from('>H',raw,8)[0];chunks=[raw[:10]];at=10;index=1
  while index<count:
   tag=raw[at];start=at;at+=1
   if tag==1:
    size=struct.unpack_from('>H',raw,at)[0];at+=2;value=raw[at:at+size];at+=size
    if value==b'NativeDbCallback':value=b'haodh/NativeDbCallback'
    chunks.append(bytes([tag])+struct.pack('>H',len(value))+value)
   else:
    size={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[tag];at+=size;chunks.append(raw[start:at])
    if tag in (5,6):index+=1
   index+=1
  chunks.append(raw[at:]);(target/'haodh/NativeDbCallback.class').write_bytes(b''.join(chunks))
 for cls in classes:run(java/'java.exe','-cp',str(target)+';'+str(android),cls)
t=S/'tests';j=S/'java/haodh';common=[t/'android/os/Handler.java',t/'android/os/Looper.java']
group('speech',[j/'SpeechText.java',t/'SpeechTextTest.java',j/'TtsBuffer.java',t/'TtsBufferTest.java'],['SpeechTextTest','TtsBufferTest'])

group('anchor',[j/'ReaderAnchor.java',j/'ReaderCold.java',t/'AnchorTest.java',t/'ReaderAnchorTest.java'],['AnchorTest','haodh.ReaderAnchorTest'])
group('ui',[j/'QueueUi.java',t/'haodh/NativeAiQueue.java',t/'haodh/NativeAiActions.java',t/'f9d.java',*common,t/'QueueUiTest.java',t/'StatusTest.java',t/'MenuActionTest.java'],['QueueUiTest','StatusTest','MenuActionTest'])
group('core',[j/'NativeAiQueue.java',j/'QueueUi.java',j/'NativeAiActions.java',j/'NativeAiStorage.java',j/'NativeAiForeground.java',j/'ReaderReady.java',j/'SavedReader.java',t/'bmd.java',t/'wqk.java',t/'qxk.java',t/'NativeGetterTest.java',t/'d1k.java',t/'TitleRefreshTest.java',t/'ReaderReadyTest.java',S.parent/'vbook-ai-controls-3/java/haodh/BoundedAiQueue.java',*common,*list((t/'cursor').rglob('*.java')),t/'StatusGenerationTest.java',t/'NativeActionTest.java',t/'ForegroundDecisionTest.java',t/'ForegroundScopeTest.java',t/'NativeLoadedStartupTest.java',t/'GateFixtureTest.java',t/'gate-fixtures/gf0.java',t/'gate-fixtures/qmk.java',t/'gate-fixtures/jdb.java',t/'cfl.java'],['CursorTest','StatusGenerationTest','GateFixtureTest','haodh.NativeActionTest','haodh.ForegroundDecisionTest','haodh.ForegroundScopeTest','haodh.NativeLoadedStartupTest','ReaderReadyTest','NativeGetterTest','TitleRefreshTest'])
group('storage',[j/'NativeAiStorage.java',j/'BoundedAiQueue.java',*list((t/'storage').glob('*.java'))],['StorageTest'])
print('All AI18 host check groups passed')

run(sys.executable,S/'tests/explore-regression.py')
