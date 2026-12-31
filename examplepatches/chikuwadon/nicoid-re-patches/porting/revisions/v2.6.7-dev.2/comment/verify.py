"""Execute current MPP clock, scheduler and migration regressions.

Actual MPP verification: BASE_DEV1_RAW_OR_MPP CANDIDATE_MPP CACHE.
Only for local development, --helper / --native permit selected assembled DEX
overrides while reusing unchanged parent definitions. No device FPS claim.
"""
import argparse, importlib.util, io, json, os, re, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile

HERE=Path(__file__).resolve().parent
REPO=HERE.parents[3]
OLD=REPO/'porting/revisions/v2.6.7-dev.1/comment'
spec=importlib.util.spec_from_file_location('comment_dev1',OLD/'verify.py')
legacy=importlib.util.module_from_spec(spec);spec.loader.exec_module(legacy)

STUBS=dict(legacy.STUBS)
STUBS['android/content/SharedPreferences.java']=STUBS['android/content/SharedPreferences.java'].replace(
    'String getString','default int getInt(String k,int f){return f;} String getString')
STUBS['android/preference/PreferenceManager.java']=STUBS['android/preference/PreferenceManager.java'].replace('public static String value;public static boolean cast;','public static volatile String value;public static volatile boolean cast;')
STUBS['android/view/Display.java']=STUBS['android/view/Display.java'].replace('public float rate','public volatile float rate')
STUBS['e/e/a/CommentDisplay.java']=STUBS['e/e/a/CommentDisplay.java'].replace('public static int hint','public static volatile int hint')
STUBS['android/view/View.java']=STUBS['android/view/View.java'].replace(
    'public Display getDisplay(){return display;}',
    '''public Display getDisplay(){return display;}
    public int draws;
    static final java.util.ArrayList<Runnable> frames=new java.util.ArrayList<>();
    public void postOnAnimation(Runnable r){frames.add(r);}
    public boolean removeCallbacks(Runnable r){return frames.removeIf(x->x==r);}
    public void invalidate(){draws++;}
    public static int pending(){return frames.size();}
    public static void tick(){java.util.ArrayList<Runnable> copy=new java.util.ArrayList<>(frames);frames.clear();
      for(Runnable r:copy)r.run();}
    protected void onAttachedToWindow(){}
    protected void onDetachedFromWindow(){}
    protected void onWindowVisibilityChanged(int v){}
    protected void onVisibilityChanged(View v,int n){}
    ''')
STUBS.update({
    'android/view/SurfaceView.java':'package android.view; public class SurfaceView extends View{public SurfaceView(android.content.Context c){super(c);}}',
    'android/view/SurfaceHolder.java':'package android.view; public interface SurfaceHolder{interface Callback{} android.graphics.Canvas lockCanvas(); void unlockCanvasAndPost(android.graphics.Canvas c);}',
    'android/graphics/Canvas.java':'package android.graphics; public class Canvas{public void drawColor(int value,PorterDuff.Mode mode){}}',
    'android/graphics/PorterDuff.java':'package android.graphics; public class PorterDuff{public enum Mode{CLEAR,SCREEN}}' ,
    'android/os/SystemClock.java':'package android.os; public class SystemClock{public static long uptimeMillis(){return 10000;} public static long elapsedRealtimeNanos(){return System.nanoTime();}}',
    'e/e/a/l3/b.java':'package e.e.a.l3; public interface b {}',
    'e/e/a/NicoliveService.java':'package e.e.a; public class NicoliveService{public boolean playing=true;public boolean commentPlaying(){return playing;}}',
})
METHODS={
 'CommentMotionRules':None, 'CommentFrames':None,
 'CommentMotion':{'fps','legacyRate','period','adaptiveSurface','surfaceFps','requestSurfaceRate','surfacePeriod','surfacePeriodFor','configuredFps','nowQ16','sleepQ16'},
 'ScrollingTimeline267$Entry':None,
 'ScrollingTimeline267':set(), 'ScrollingComments267$Channel':set(),
 'ScrollingComments267$State':{'rebase','shiftOwners'},
 'NicoliveCommentsView':{'commentVisible','scheduleComments','removePendingFrame','cancelCommentFrame','run','commentDrawn',
                         'onAttachedToWindow','onDetachedFromWindow','onWindowVisibilityChanged','onVisibilityChanged','clear','refreshSettings'},
 't':{'ownsCommentSurface','stopCommentWorker','markCommentWorkerFailed','surfaceDestroyed','d','run'},
}
FIELDS={
 'ScrollingTimeline267':{'active','started','origin'},
 'ScrollingComments267$Channel':{'batchVisual','batchVideo'},
 'ScrollingComments267$State':{'generation','visualBase','timeline','waiting','channels'},
 'NicoliveCommentsView':{'enabled','items','nextLane','prefs','service','settingsAt','rows','percent','opacity','shadow',
                           'durationMs','pacedFps','nextCommentNs','framePending'},
 't':{'u','v','t','w','D','b','r','B','G'},
}
# Slice only dependent host-inaccessible boundaries. Effective tested method
# bodies and selected fields are unchanged; no counterfeit implementation.
def project(blobs,out,wanted):
    from enjarify.parsedex import DexFile
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    remaining=set(wanted)
    for blob in blobs:
        for c in DexFile(blob).classes:
            name=c.name.decode('ascii','replace')
            if not name.startswith('e/e/a/') or name[6:] not in remaining:continue
            short=name[6:];remaining.remove(short)
            c.parseData()
            if METHODS[short] is not None:
                c.data.methods=[m for m in c.data.methods if m.id.name.decode() in METHODS[short]]
            if short in FIELDS:
                c.data.fields=[f for f in c.data.fields if f.id.name.decode() in FIELDS[short]]
            p=out/(name+'.class');p.parent.mkdir(parents=True,exist_ok=True)
            p.write_bytes(writeclass.toClassFile(c,options.NONE))
    if remaining:raise ValueError('missing tested current class '+str(remaining))

def inspect(blobs,cache,work,owners):
    from enjarify.parsedex import DexFile
    cp=os.pathsep.join(str(p) for p in sorted((cache/'new').glob('*.jar')))
    folder=work/'smali';remaining={'e/e/a/'+n for n in owners}
    for blob in blobs:
        present={c.name.decode('ascii','replace') for c in DexFile(blob).classes}&remaining
        if not present:continue
        remaining-=present
        d=work/'inspect.dex';d.write_bytes(blob)
        subprocess.run(['java','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1',
                       '--classes',','.join('L'+x+';' for x in sorted(present)),'-o',str(folder),str(d)],check=True)
    if remaining:raise ValueError('missing real wiring '+str(remaining))
    return lambda n:(folder/'e/e/a'/(n+'.smali')).read_text()

def wiring(blobs,cache,work,summary_no_period=False):
    owners=['Review181','SettingsDisplay216','FpsChoice261','ScrollingComments267$State','ScrollingComments267',
            'ScrollingTimeline267$Entry','NicoliveCommentsView','CommentMotion','CommentFrames','SettingsBackupData','t','u']
    read=inspect(blobs,cache,work,owners)
    def need(v,l):
        if not v:raise ValueError(l)
    review=read('Review181');choice=read('FpsChoice261')
    need(all('"'+v+'"' in review for v in ('25','30','60','90','120','0')) and
        '\\u7121\\u5236\\u9650' in review and 'const/4 v2, 0x6' in review and
        'CommentFpsSummary211;->set(' in review,'six current localized choices')
    need('const-string p0, "60"' in choice and '->getEntryValues()' in choice and '->getEntries()' in choice,
        'dynamic slider and default 60')
    desc='コメントの描画フレームレートを選択します。無制限の場合は、ディスプレイのリフレッシュレートに合わせて描画します。'.encode('unicode_escape').decode()
    if summary_no_period:desc=desc.removesuffix(r'\u3002')
    need(desc+'"' in review and desc+'"' in read('SettingsDisplay216'),'exact requested Japanese text')
    state=read('ScrollingComments267$State');scroll=read('ScrollingComments267');live=read('NicoliveCommentsView')
    need('0x81' in state and '0x83' in live,'fill and outline flags retained')
    need('ScrollingComments267$State;->visual(' in scroll and
         'CommentMotion;->relativePositionPrecise(' in state and
         '->shiftOwners(F)V' in state and '->shiftClock(F)V' in state and
         'Canvas;->drawText(Ljava/lang/String;FF' in scroll and
         'Canvas;->drawText(Ljava/lang/String;FF' in live,'precise relative clock and fractional draw')
    motion=read('CommentMotion')
    need('elapsedRealtimeNanos()J' in motion and 'CommentClock;->capture(' in motion and
         'CommentMotionRules;->frameNanos(JIFZZ)V' in motion,'single clock sample wiring')
    for n in ('u','t'):
        t=read(n)
        selected='CommentMotion;->surfaceFps(' if n=='t' else 'CommentMotion;->fps('
        need(selected in t and '0x81' in t and '"comment_fps"' in t,'native paths '+n)
    u=read('u');t=read('t')
    need('CommentFrames;->start(' in u and 'CommentFrames;->stop(' in u and 'CommentMotion;->sleepQ16(' in t,
         'actual texture lifecycle / legacy sleep retained')
    need('volatile u:Ljava/lang/Thread;' in t and 'volatile v:Z' in t and
         t.count('->ownsCommentSurface()Z')>=4 and '->surfacePeriodFor(' in t and t.count('->surfaceFps(')==2 and t.count('->requestSurfaceRate(')==2 and
         '->markCommentWorkerFailed()V' in t and '->unlockCanvasAndPost(' in t and
         t.count('->stopCommentWorker()V')==3,'surface owner/cancellation/probe/unlock actual path')
    need('->scheduleComments()V' in live and '->refreshSettings()V' in live and '->commentDrawn()V' in live and
         'onDetachedFromWindow()V' in live and 'onWindowVisibilityChanged(I)V' in live and
         '->postOnAnimation(Ljava/lang/Runnable;)V' in live and
         '->removeCallbacks(Ljava/lang/Runnable;)Z' in live and
         '->postInvalidateOnAnimation()V' not in live,'live scheduler actual route')
    print('PASS retained dev.1 wiring plus current relative-clock, Surface and live lifecycle wiring')

def main():
    p=argparse.ArgumentParser()
    for n in ('base','candidate','cache'):p.add_argument(n,type=Path)
    p.add_argument('--summary-no-period',action='store_true',help='v2.6.8 or later approved description punctuation')
    p.add_argument('--helper',action='append',type=Path,default=[])
    p.add_argument('--native',action='append',type=Path,default=[])
    a=p.parse_args()
    sys.path.insert(0,str(legacy.test_inputs(a.cache,json.loads(legacy.CACHE_MANIFEST.read_text()))))
    from enjarify import dalvikformats
    decode=dalvikformats.decode
    def signed(shorts,pos,opcode):
        end,args=decode(shorts,pos,opcode)
        if opcode==0x17 and 1<<31<=args[-1]<1<<32:args[-1]-=1<<32
        return end,args
    dalvikformats.decode=signed
    with ZipFile(a.candidate) as z:
        hblobs=[x.read_bytes() for x in a.helper]+[z.read('nicoid/helpers.mpe')]
        nblobs=[x.read_bytes() for x in a.native]+[z.read('nicoid/method-delta.dex')]
        available=[z.read(n) for n in z.namelist() if n.startswith('nicoid/') and n.endswith('.mpe')]
        with ZipFile(io.BytesIO(z.read('nicoid/cast-sdk.zip'))) as sdk:
            available.extend(sdk.read(n) for n in sdk.namelist() if n.endswith('.dex'))
        material=z.read('nicoid/material-slider.mpe')
    with tempfile.TemporaryDirectory(prefix='nicoid-comment-long-') as folder:
        work=Path(folder);new,tests,old=work/'new',work/'test',work/'old';new.mkdir();tests.mkdir();old.mkdir()
        project([legacy.dex(a.base)],old,{'ScrollingTimeline267$Entry'})
        project(hblobs+nblobs,new,set(METHODS))
        legacy.project(available,new,{'e/e/a/'+n for n in (
           'SettingsBackupData','MiniGeometry263','FlatUi191','PlaybackPreferences','VideoMiniPlayer$Placement')},include_nested=True)
        framework=str(a.cache/'deps/api28.jar')
        for name,body in STUBS.items():
            f=work/'src'/name;f.parent.mkdir(parents=True,exist_ok=True);f.write_text(body)
        sources=sorted((work/'src').rglob('*.java'))+sorted((OLD/'qa').glob('*.java'))+sorted((HERE/'qa').glob('*.java'))
        subprocess.run(['java','-jar',str(a.cache/'deps/ecj.jar'),'-8','-nowarn','-proc:none','-cp',str(new)+os.pathsep+framework,
                        '-d',str(tests),*map(str,sources)],check=True)
        cp=os.pathsep.join(map(str,(tests,new,framework)))
        subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join(map(str,(old,tests,new,framework))),'e.e.a.FollowupCases','baseline'],check=True)
        for name,extra in (('ClockCases',['actual']),('FrameCases',[]),('FollowupCases',[])):
            subprocess.run(['java','-Xverify:all','-cp',cp,'e.e.a.'+name,*extra],check=True)
        backup=work/'backup-boundaries';backup.mkdir()
        subprocess.run(['java','-jar',str(a.cache/'deps/ecj.jar'),'-8','-nowarn','-proc:none',
            '-cp',str(new)+os.pathsep+framework,'-d',str(backup),
            *map(str,sorted((REPO/'porting/revisions/v2.6.4-dev.6/qa/backup-host/stubs').rglob('*.java')))],check=True)
        subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join(map(str,(backup,tests,new,framework))),
            'e.e.a.BackupFpsCases'],check=True)
        wiring(hblobs+nblobs+[material],a.cache,work,a.summary_no_period)
    print('PASS actual current comment regressions; no physical device rendering claim')

if __name__=='__main__':main()
