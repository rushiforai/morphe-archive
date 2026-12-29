"""Current-MPP comment policy proofs; deterministic Android boundaries only.

Invocation: python3 -B verify.py BASE_MPP CANDIDATE_MPP PUBLIC_TOOL_CACHE.
Development may pass --donor DEX --donor JAVA_DEX instead of using the
candidate's helper payload, but the final verifier must use the actual MPP.
"""
import argparse
import json
import io
import os
from pathlib import Path
import subprocess
import sys
import tempfile
from zipfile import ZipFile

HERE=Path(__file__).resolve().parent
REPO=HERE.parents[3]
sys.path.insert(0,str(REPO/'porting/tests'))
from current_runtime_regression import test_inputs, CACHE_MANIFEST

STUBS={
    'android/content/Context.java':'package android.content; public class Context {}',
    'android/content/SharedPreferences.java':'''package android.content; public interface SharedPreferences {
       String getString(String key,String fallback); boolean getBoolean(String key,boolean fallback); }''',
    'android/preference/PreferenceManager.java':'''package android.preference; public class PreferenceManager {
       public static String value; public static boolean cast;
       public static android.content.SharedPreferences getDefaultSharedPreferences(android.content.Context c){
       return new android.content.SharedPreferences(){public String getString(String k,String f){return value==null?f:value;}
       public boolean getBoolean(String k,boolean f){return cast;}};}}''',
    'android/view/Display.java':'package android.view; public class Display {public float rate=60;public float getRefreshRate(){return rate;}}',
    'android/view/View.java':'''package android.view; public class View {
      final android.content.Context context;public boolean attached=true,visible=true;public Display display=new Display();
      public View(android.content.Context c){context=c;}public android.content.Context getContext(){return context;}
      public boolean isAttachedToWindow(){return attached;}public boolean isShown(){return visible;}
      public int getWindowVisibility(){return visible?0:8;}public Display getDisplay(){return display;} }''',
    'android/view/TextureView.java':'''package android.view;public class TextureView extends View {
      public TextureView(android.content.Context c){super(c);} public boolean isAvailable(){return true;}}''',
    'android/view/Choreographer.java':'''package android.view; import java.util.*;
      public class Choreographer {public interface FrameCallback {void doFrame(long ns);}
        static final Choreographer ONE=new Choreographer();static final ArrayList<FrameCallback> queue=new ArrayList<>();
        public static Choreographer getInstance(){return ONE;}
        public void postFrameCallback(FrameCallback cb){queue.add(cb);}
        public void removeFrameCallback(FrameCallback cb){queue.removeIf(x->x==cb);}
        public static int pending(){return queue.size();}
        public static void tick(long ns){ArrayList<FrameCallback> due=new ArrayList<>(queue);queue.clear();for(FrameCallback callback:due)callback.doFrame(ns);}
      }''',
    'android/os/Looper.java':'package android.os;public class Looper {public static Looper getMainLooper(){return new Looper();}}',
    'android/os/Handler.java':'''package android.os;import java.util.*;public class Handler {
       static final ArrayList<Runnable> queue=new ArrayList<>();
       public Handler(Looper l){} public boolean post(Runnable r){queue.add(r);return true;}
       public void removeCallbacks(Runnable r){queue.removeIf(x->x==r);}
       public static void drain(){ArrayList<Runnable> due=new ArrayList<>(queue);queue.clear();for(Runnable r:due)r.run();}}''',
    'android/util/Log.java':'package android.util;public class Log {public static int i(String a,String b){return 0;}}',
    'e/e/a/CommentDisplay.java':'package e.e.a;public class CommentDisplay {public static int hint;public static void request(android.view.View v,int n){hint=n;}}',
}


def dex(path):
    with ZipFile(path) as archive:
        return archive.read('nicoid/helpers.mpe')


def project(data,out,owners,include_nested=False):
    from enjarify.parsedex import DexFile
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    found=set()
    for blob in data:
        for c in DexFile(blob).classes:
            n=c.name.decode('ascii','replace')
            if n not in owners and not (include_nested and n.split("$")[0] in owners):continue
            if n in found:raise ValueError('duplicate tested DEX class '+n)
            found.add(n)
            if n.endswith('/CommentMotion'):
                c.parseData()
                c.data.methods=[m for m in c.data.methods if m.id.name in (b'fps',b'legacyRate',b'period')]
            p=out/(n+'.class');p.parent.mkdir(parents=True,exist_ok=True)
            p.write_bytes(writeclass.toClassFile(c,options.NONE))
    if not owners<=found:raise ValueError('missing tested classes '+str(owners-found))


def wiring(candidate,cache,work,donors):
    cp=os.pathsep.join(str(p) for p in sorted((cache/'new').glob('*.jar')))
    folder=work/'smali'
    targets={
        'nicoid/helpers.mpe':{'e/e/a/'+n for n in (
            'Review181','SettingsDisplay216','ScrollingComments267$State','ScrollingComments267','NicoliveCommentsView',
            'CommentMotion','CommentFrames','SettingsBackupData')},
        'nicoid/material-slider.mpe':{'e/e/a/FpsChoice261'},
        'nicoid/method-delta.dex':{'e/e/a/t','e/e/a/u'}}
    from enjarify.parsedex import DexFile
    with ZipFile(candidate) as archive:
        for name,selected in targets.items():
            source=[p.read_bytes() for p in donors] if name.endswith('helpers.mpe') and donors else [archive.read(name)]
            for data in source:
                present={c.name.decode('ascii','replace') for c in DexFile(data).classes}&selected
                if not present:continue
                selected-=present
                d=work/'inspect.dex';d.write_bytes(data)
                subprocess.run(['java','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1',
                                '--classes',','.join('L'+x+';' for x in sorted(present)),'-o',str(folder),str(d)],check=True)
            if selected:raise ValueError('missing current wiring owners '+str(selected))
    def read(n):return (folder/'e/e/a'/(n+'.smali')).read_text()
    def need(ok,label):
        if not ok:raise ValueError(label)
    review=read('Review181')
    need(all('"' + v + '"' in review for v in ['25','30','60','90','120','0']) and
         '\\u7121\\u5236\\u9650' in review and 'const/4 v2, 0x6' in review and
         'CommentFpsSummary211;->set(' in review,'current six-choice localized settings')
    choice=read('FpsChoice261')
    need('const-string p0, "60"' in choice and '->getEntryValues()' in choice and '->getEntries()' in choice,
         'dynamic slider and default 60')
    need('0x81' in read('ScrollingComments267$State') and '0x83' in read('NicoliveCommentsView'),
         'fill and outline flag setup')
    need('CommentMotion;->relativePosition(' in read('ScrollingComments267') and
         'Canvas;->drawText(Ljava/lang/String;FF' in read('ScrollingComments267') and
         'Canvas;->drawText(Ljava/lang/String;FF' in read('NicoliveCommentsView'),
         'relative and fractional draw path')
    motion=read('CommentMotion')
    need('elapsedRealtimeNanos()J' in motion and 'CommentClock;->capture(' in motion and
         'CommentMotionRules;->frameNanos(JIFZZ)V' in motion,'single clock sample wiring')
    for name in ('u','t'):
        text=read(name)
        need('CommentMotion;->fps(' in text and '0x81' in text and '"comment_fps"' in text,
             'preserved native constructor/render path: '+name)
    need('CommentFrames;->start(' in read('u') and 'CommentFrames;->stop(' in read('u') and
         'CommentMotion;->sleepQ16(' in read('t'),'actual texture lifecycle / legacy sleep')
    print('PASS actual settings/paint/clock and native rendering call wiring')


def main():
    p=argparse.ArgumentParser()
    for name in ('base','candidate','cache'):p.add_argument(name,type=Path)
    p.add_argument('--donor',action='append',type=Path)
    a=p.parse_args()
    projector=test_inputs(a.cache,json.loads(CACHE_MANIFEST.read_text()))
    sys.path.insert(0,str(projector))
    from enjarify import dalvikformats
    decode=dalvikformats.decode
    def signed(shorts,pos,opcode):
        end,args=decode(shorts,pos,opcode)
        if opcode==0x17 and 1<<31<=args[-1]<1<<32:args[-1]-=1<<32
        return end,args
    dalvikformats.decode=signed
    with tempfile.TemporaryDirectory(prefix='nicoid-comment-clock-') as folder:
        work=Path(folder);old,new,tests=work/'old',work/'new',work/'test'
        old.mkdir();new.mkdir();tests.mkdir()
        project([dex(a.base)],old,{'e/e/a/CommentMotionRules'})
        blobs=[p.read_bytes() for p in a.donor] if a.donor else [dex(a.candidate)]
        project(blobs,new,{'e/e/a/CommentMotionRules','e/e/a/CommentFrames','e/e/a/CommentMotion'})
        support={'e/e/a/'+n for n in ('SettingsBackupData','MiniGeometry263','FlatUi191','PlaybackPreferences','VideoMiniPlayer$Placement')}
        with ZipFile(a.candidate) as z:
            available=[z.read(n) for n in z.namelist() if n.startswith('nicoid/') and n.endswith('.mpe')]
            with ZipFile(io.BytesIO(z.read('nicoid/cast-sdk.zip'))) as sdk:
                available.extend(sdk.read(n) for n in sdk.namelist() if n.endswith('.dex'))
        project(available,new,support,include_nested=True)
        if a.donor:
            project(blobs,new,{'e/e/a/SettingsBackupData'})
        framework=str(a.cache/'deps/api28.jar')
        for name,text in STUBS.items():
            path=work/'src'/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_text(text,encoding='utf8')
        sources=sorted((work/'src').rglob('*.java'))+sorted((HERE/'qa').glob('*.java'))
        subprocess.run(['java','-jar',str(a.cache/'deps/ecj.jar'),'-8','-nowarn','-proc:none',
            '-cp',str(new)+os.pathsep+framework,'-d',str(tests),*map(str,sources)],check=True)
        for classes,extra in ((old,[]),(new,['actual'])):
            subprocess.run(['java','-Xverify:all','-cp',str(tests)+os.pathsep+str(classes),
                'e.e.a.ClockCases',*extra],check=True)
        subprocess.run(['java','-Xverify:all','-cp',str(tests)+os.pathsep+str(new),'e.e.a.FrameCases'],check=True)
        backup=work/'backup-boundaries';backup.mkdir()
        existing=REPO/'porting/revisions/v2.6.4-dev.6/qa/backup-host/stubs'
        subprocess.run(['java','-jar',str(a.cache/'deps/ecj.jar'),'-8','-nowarn','-proc:none',
            '-cp',str(new)+os.pathsep+framework,'-d',str(backup),
            *map(str,sorted(existing.rglob('*.java')))],check=True)
        subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join(map(str,(backup,tests,new,framework))),'e.e.a.BackupFpsCases'],check=True)
        wiring(a.candidate,a.cache,work,a.donor)
    print('PASS actual comment clock and VSync host behavior; no real Android rendering claimed')

if __name__=='__main__':main()
