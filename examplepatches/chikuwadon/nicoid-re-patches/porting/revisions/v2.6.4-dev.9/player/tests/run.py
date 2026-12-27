"""Execute baseline-pinned compiled class slices. Views/preferences/player transport are test doubles."""
import argparse, tempfile, zipfile, subprocess, sys,re
from pathlib import Path
STUBS={
"android.view.ViewParent":"public interface ViewParent {}",
"android.view.View":"public class View implements ViewParent {public interface OnClickListener{} public View child; public View findViewById(int ignored){return child;} public boolean isAttachedToWindow(){return shown;} public ViewParent parent;public boolean shown=true;public ViewParent getParent(){return parent;}public boolean isShown(){return shown;}}",
"android.widget.Button":"public class Button extends android.view.View {public int icon;}",
"android.content.SharedPreferences":"public interface SharedPreferences {Editor edit();interface Editor {Editor putBoolean(String k,boolean b);void apply();}}",
"android.os.Looper":"public class Looper {public static Looper getMainLooper(){return new Looper();}}",
"android.os.Handler":"public class Handler {public Handler(Looper l){}}",
"android.util.Log":"public class Log {public static int w(String a,String b,Throwable c){return 0;}}",
"com.devbrackets.android.exomedia.ui.widget.VideoView":"public class VideoView extends android.view.View {public long duration;public int repeat,calls;public boolean fail;public void setRepeatMode(int i){if(fail)throw new IllegalStateException();repeat=i;calls++;}public long getDuration(){if(fail)throw new IllegalStateException();return duration;}}",
"com.sauzask.nicoid.NicoidVideoFragment":"public class NicoidVideoFragment {public boolean F0,U0,z0,cast;public android.content.SharedPreferences H1;public com.devbrackets.android.exomedia.ui.widget.VideoView a0=new com.devbrackets.android.exomedia.ui.widget.VideoView();public android.widget.Button p1=new android.widget.Button();public android.view.View x1=new android.view.View();public NicoidVideoFragment(){x1.child=a0;}}",
"e.e.a.CastControls218":"class CastControls218 {static boolean current(Object p){return ((com.sauzask.nicoid.NicoidVideoFragment)p).cast;}}",
"e.e.a.PlayerIcons":"class PlayerIcons {static void background(android.view.View v,int c){((android.widget.Button)v).icon=c;}}",
"e.e.a.Review181":"class Review181 {static Object field(Object p,String k){try{return p.getClass().getField(k).get(p);}catch(Exception x){return null;}}}",
"e.e.a.HistoryRules":'class HistoryRules {public static String id(String u){return u.replace("https://www.nicovideo.jp/watch/","");}}',
"e.e.a.x1":'public class x1 {public final java.util.Map<String,Object> values=new java.util.HashMap<>();public void a(String k,Object v){values.put(k,v);}public Object a(String k){return values.get(k);}}',
"e.e.a.ListActions":'class ListActions {static String value(Object r,String k){Object v=((x1)r).a(k);return v==null?"":String.valueOf(v);}}',
"e.e.a.PlaylistSort219":'class PlaylistSort219 {static void saveCounts(org.json.JSONObject o,Object r){}}',
"e.e.a.PlaylistDates262":'class PlaylistDates262 {static void single(org.json.JSONObject o,Object r) throws Exception {if(!o.has("postedAt")&&((x1)r).a("postedAt")!=null)o.put("postedAt",((x1)r).a("postedAt"));}}',
}
SLICES={
'LocalPlaylists':({'ownsPlayerButton309','currentPlayerRow309','retainMetadata309','lambda$10'},set()),
'LocalPlaylists$Edit':(None,None),
'PlaylistStorage$Edit':(None,None),
'SeriesPlayback':({'<clinit>','canToggleRepeat309','toggleRepeat','syncRepeat309','registerLoop309','unregisterLoop309','applyRepeat'},None),
'SeriesPlayback$QueueState':(None,None),
'PlaylistLength263':({'missing','put'},set()),
'PlaylistSummary262':({'seconds','time'},set()),
'LocalPlaylistData':({'<init>','array','required','object','add','hasFolder','folder','hasGroup'},None),
}
def main():
 p=argparse.ArgumentParser()
 p.add_argument('inputs',type=Path,nargs='+')
 p.add_argument('--enjarify',type=Path,required=True)
 p.add_argument('--ecj',type=Path,required=True)
 p.add_argument('--json',type=Path,required=True)
 a=p.parse_args()
 sys.path.insert(0,str(a.enjarify.resolve()))
 from enjarify.parsedex import DexFile
 from enjarify.mutf8 import decode
 from enjarify.jvm import writeclass
 from enjarify.jvm.optimization import options
 selected={}
 for f in a.inputs:
  if zipfile.is_zipfile(f):
   with zipfile.ZipFile(f) as z: blobs=[z.read(k) for k in z.namelist() if re.fullmatch(r'classes\d*\.dex|nicoid/helpers.mpe',k)]
  else:blobs=[f.read_bytes()]
  for b in blobs:
   for c in DexFile(b).classes:
    n=decode(c.name).removeprefix('e/e/a/')
    if n in SLICES:selected[n]=c
 assert selected.keys()==SLICES.keys(),(selected.keys(),SLICES.keys())
 with tempfile.TemporaryDirectory() as d:
  root=Path(d);src=root/'src';dest=root/'out';dest.joinpath('e/e/a').mkdir(parents=True)
  for n,c in selected.items():
   methods,fields=SLICES[n];c.parseData()
   if methods is not None:c.data.methods=[m for m in c.data.methods if decode(m.id.name) in methods]
   if fields is not None:c.data.fields=[f for f in c.data.fields if decode(f.id.name) in fields]
   dest.joinpath('e/e/a',n+'.class').write_bytes(writeclass.toClassFile(c,options.NONE))
  for n,b in STUBS.items():
   f=src/(n.replace('.','/')+'.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+n.rsplit('.',1)[0]+';\n'+b)
  cp=str(dest)+':'+str(a.json)
  subprocess.run(['java','-jar',str(a.ecj),'-8','-nowarn','-proc:none','-cp',cp,'-d',str(dest),*[str(f) for f in src.rglob('*.java')],str(Path(__file__).with_name('PlayerMenuProbe.java'))],check=True)
  subprocess.run(['java','-Xverify:all','-cp',cp,'e.e.a.PlayerMenuProbe'],check=True)
if __name__=='__main__':main()
