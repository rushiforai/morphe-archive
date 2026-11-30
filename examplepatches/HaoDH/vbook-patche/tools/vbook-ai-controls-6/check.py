"""Offline host checks; no phone commands or network/provider calls."""
from pathlib import Path
import subprocess,sys
S=Path(__file__).resolve().parent
java,android,out=map(lambda x:Path(x).resolve(),sys.argv[1:])
out.mkdir(parents=True,exist_ok=True)
def run(*args):subprocess.run([str(x) for x in args],check=True)
def group(name,sources,classes):
 target=out/name;target.mkdir(exist_ok=True)
 sources=[s for s in sources if s != t/'cursor/android/util/Log.java']
 run(java/'javac.exe','-encoding','UTF-8','-cp',android,'-d',target,t/'android/util/Log.java',*sources)
 for cls in classes:run(java/'java.exe','-cp',str(target)+';'+str(android),cls)
t=S/'tests';j=S/'java/haodh';common=[t/'android/os/Handler.java',t/'android/os/Looper.java']
group('anchor',[j/'ReaderAnchor.java',j/'ReaderCold.java',t/'AnchorTest.java',t/'ReaderAnchorTest.java'],['AnchorTest','haodh.ReaderAnchorTest'])
group('ui',[j/'QueueUi.java',t/'haodh/NativeAiQueue.java',t/'x2c.java',*common,t/'QueueUiTest.java',t/'StatusTest.java'],['QueueUiTest','StatusTest'])
group('core',[j/'NativeAiQueue.java',j/'QueueUi.java',S.parent/'vbook-ai-controls-3/java/haodh/BoundedAiQueue.java',*common,*list((t/'cursor').rglob('*.java')),t/'StatusGenerationTest.java',t/'GateFixtureTest.java',t/'gate-fixtures/hd0.java',t/'gate-fixtures/dqi.java'],['CursorTest','StatusGenerationTest','GateFixtureTest'])
print('All AI6 host check groups passed')
