#!/usr/bin/env python3
"""Project authentic APK DEX methods to JVM, only Android/ExoPlayer and renderer boundary doubles.
Usage: old.apk new.apk_or_partial.dex tools enjarify out
"""
from pathlib import Path
from zipfile import ZipFile
import sys,re,subprocess as sp
old,new,tools,ej,out=map(Path,sys.argv[1:])
sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
here=Path(__file__).resolve().parent
prefix='com/devbrackets/android/exomedia/'
E=prefix+'core/video/exo/'
V=prefix+'ui/widget/VideoView'
M='e/e/a/Media3VideoPlayer'
select={M:('refreshClock','getCurrentPosition','getPlaybackSpeed','isPlaying','commentPlaying9','pauseForHandoff','release','clearNetworkRecovery','releaseSurface'),
'e/e/a/n0':('a','c'),V:('getCurrentPosition','isPlaying','getPlaybackSpeed'),
**{E+n:('getCurrentPosition','isPlaying','getPlaybackSpeed') for n in ('ExoTextureVideoView','ExoSurfaceVideoView','ExoVideoDelegate')}}
full={'e/e/a/CommentClock','e/e/a/CommentClock$Sample','e/e/a/CommentClock$State','e/e/a/CommentClockRules'}
def pool(p):
    if p.suffix=='.dex': ds=[p.read_bytes()]
    else:
      with ZipFile(p) as z:ds=[z.read(n) for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
    return {c.name.decode('ascii',errors='ignore'):c for blob in ds for c in DexFile(blob).classes if c.name.decode('ascii',errors='ignore') in set(select)|full}
for name in ('old','new'):
    cls=out/name/'classes';java=out/name/'java';cls.mkdir(parents=True,exist_ok=True);java.mkdir(parents=True,exist_ok=True)
    items=pool(old)
    if name=='new': items.update(pool(new))
    assert set(items)==set(select)|full, set(items)^(set(select)|full)
    for t,c in items.items():
      if t in select:
       c.parseData()
       c.super=b'java/lang/Object'
       c.interfaces=[(prefix+'core/api/VideoViewApi').encode()] if t in (E+'ExoTextureVideoView',E+'ExoSurfaceVideoView') else ([b'androidx/media3/common/Player$Listener'] if t==M else [])
       c.data.methods=[m for m in c.data.methods if m.id.name.decode() in select[t] and (t!='e/e/a/n0' or m.id.name!=b'a' or m.id.desc==b'()I')]
       allowed={M:['released','listeners','player','completedReturn','sampledPosition','sampledDuration','sampledPlaying','sampledActuallyPlaying','sampledSpeed','sampledBuffer','main','retryNetwork','networkBuffering','networkAttempts','requestedSeek','updateBuffer','sampleWhilePlaying','popupReadyTimeout','popupReady','surface','ownsCurrentSurface','renderedOutput','completedFrameSurface','handoffOutput'],V:['videoViewImpl','overridePosition','positionOffset','overriddenPositionStopWatch'],'e/e/a/n0':['a','b'],E+'ExoTextureVideoView':['delegate'],E+'ExoSurfaceVideoView':['delegate'],E+'ExoVideoDelegate':['media3Player']}
       c.data.fields=[f for f in c.data.fields if f.id.name.decode() in allowed[t]]
      f=cls/(t+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
    stubs={
      'android.os.Looper':'public class @name {static final Looper MAIN=new Looper();public static boolean worker;public static Looper getMainLooper(){return MAIN;} public static Looper myLooper(){return worker?null:MAIN;}}',
      'android.os.SystemClock':'public class @name {public static long now;public static long elapsedRealtime(){return now;}}',
      'android.os.Handler':'public class @name {public void removeCallbacks(Runnable r){}}',
      'android.media.MediaPlayer':'public class @name {public boolean running;public int position;public boolean isPlaying(){return running;} public int getCurrentPosition(){return position;}}',
      'android.view.Surface':'public class @name {public void release(){}}',
      'androidx.media3.common.Player':'public interface @name {interface Listener{}}',
      'androidx.media3.common.PlaybackParameters':'public class @name {public final float speed; public PlaybackParameters(float s){speed=s;}}',
      'androidx.media3.exoplayer.ExoPlayer':'public interface @name extends androidx.media3.common.Player{boolean getPlayWhenReady();boolean isPlaying();long getCurrentPosition();long getDuration();int getBufferedPercentage();androidx.media3.common.PlaybackParameters getPlaybackParameters();android.os.Looper getApplicationLooper();void pause();void removeListener(androidx.media3.common.Player.Listener l);void release();}',
      'com.devbrackets.android.exomedia.core.ListenerMux':'public class @name {public boolean isPrepared(){return true;}}',
      'com.devbrackets.android.exomedia.core.api.VideoViewApi':'public interface @name {boolean isPlaying();long getCurrentPosition();float getPlaybackSpeed();}',
      'com.devbrackets.android.exomedia.util.StopWatch':'public class @name {public long getTime(){return 0;}}',
      'e.e.a.Media3Diagnostics276':'public class @name {public static void onHandoffPause(Object o){}}',
      'e.e.a.u':'public class @name {public n0 D;}','e.e.a.t':'public class @name {public n0 E;}'}
    for n,b in stubs.items():
      pkg,t=n.rsplit('.',1);f=java/(n.replace('.','/')+'.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+pkg+';'+b.replace('@name',t))
    sp.run(['java','-jar',str(tools/'deps/ecj.jar'),'-nowarn','-proc:none','-1.8','-cp',str(cls)+':'+str(tools/'deps/api28.jar'),'-d',str(cls),*map(str,java.rglob('*.java')),str(here/'ClockProbe.java')],check=True)
    sp.run(['java','-ea','-Xverify:all','-cp',str(cls),'e.e.a.ClockProbe',name],check=True)
