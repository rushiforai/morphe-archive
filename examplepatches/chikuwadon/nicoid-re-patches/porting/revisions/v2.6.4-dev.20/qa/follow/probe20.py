from pathlib import Path
import os,sys,subprocess,tempfile,re,zipfile
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
D=Path(__file__).parent
rules= {
'CommentListExtras$Follow':{'<init>','run','items','cancelTap','sort','stop','lambda$sort$2$e-e-a-CommentListExtras$Follow'},
'CommentListExtras':{'<clinit>','time','count','lambda$install$4'},
'CommentPlayback264':{'changed','scroll','position'},
'CommentListExtras$Meta':None,'CommentListExtras$3':None,'CommentListExtras$4':None,'CommentListExtras$2':None,
'CommentListExtras$Follow$$ExternalSyntheticLambda1':None,'CommentFollowRules':None,'CommentFollow219':None,'CommentListRules':None}
stub={
'android/view/View':'''public class View { public static int generateViewId(){return 12345;} public boolean attached=true,shown=true; public boolean isAttachedToWindow(){return attached;} public boolean isShown(){return shown;} public java.util.Set<Runnable> queued=new java.util.HashSet<>(); public boolean post(Runnable r){queued.add(r);return true;} public boolean postDelayed(Runnable r,long d){if(d!=500)throw new AssertionError("tick");queued.add(r);return true;} public boolean removeCallbacks(Runnable r){return queued.remove(r);} public interface OnAttachStateChangeListener {} }''',
'android/content/Context':'public class Context {}',
'android/content/SharedPreferences':'public interface SharedPreferences { boolean getBoolean(String n,boolean d);Editor edit(); interface Editor{Editor putBoolean(String n,boolean b);void apply();}}',
'android/preference/PreferenceManager':'''public class PreferenceManager {public static final java.util.Map<String,Boolean> values=new java.util.HashMap<>(); static android.content.SharedPreferences prefs=new android.content.SharedPreferences(){public boolean getBoolean(String k,boolean d){return values.getOrDefault(k,d);}public Editor edit(){return new Editor(){public Editor putBoolean(String k,boolean b){values.put(k,b);return this;}public void apply(){}};}};public static android.content.SharedPreferences getDefaultSharedPreferences(android.content.Context c){return prefs;}}''',
'android/widget/AbsListView':'public class AbsListView extends android.view.View {public interface OnScrollListener {}}',
'android/widget/AdapterView':'public class AdapterView extends android.view.View {public interface OnItemSelectedListener {}}',
'android/widget/ListView':'public class ListView extends AbsListView {public int target=-1,alignments=0,headers=2;public int getHeaderViewsCount(){return headers;}}',
'android/widget/CompoundButton':'public class CompoundButton extends android.view.View{public boolean checked;public android.content.Context context=new android.content.Context();public java.util.function.Consumer<Boolean> changed;public android.content.Context getContext(){return context;}public boolean isChecked(){return checked;} public void setChecked(boolean b){if(checked==b)return;checked=b;if(changed!=null)changed.accept(b);}}',
'android/widget/CheckBox':'public class CheckBox extends CompoundButton {}',
'android/widget/Spinner':'public class Spinner{public int selected=0;public void setSelection(int i){selected=i;}}',
'android/widget/BaseAdapter':'public class BaseAdapter {public int updates;public java.util.ArrayList<Object> b=new java.util.ArrayList<>();public void notifyDataSetChanged(){updates++;}}',
'android/media/MediaPlayer':'public class MediaPlayer {public int position;public int getCurrentPosition(){return position;}}',
'com/devbrackets/android/exomedia/ui/widget/VideoView':'public class VideoView {public long position;public long getCurrentPosition(){return position;}}',
'e/e/a/l3/g':'public interface g{}',
'e/e/a/f0':'public class f0 extends android.media.MediaPlayer {}',
'e/e/a/a3':'public class a3 implements e.e.a.l3.g {public f0 c0=new f0();}',
'com/sauzask/nicoid/NicoidVideoFragment':'public class NicoidVideoFragment implements e.e.a.l3.g {public com.devbrackets.android.exomedia.ui.widget.VideoView a0=new com.devbrackets.android.exomedia.ui.widget.VideoView();}',
'com/sauzask/nicoid/NicoidCommentListFragment':'public class NicoidCommentListFragment {public e.e.a.l3.g b0; public java.util.ArrayList<Object> e0=new java.util.ArrayList<>(); public android.widget.BaseAdapter g0=new android.widget.BaseAdapter();}',
'e/e/a/CastControls218':'public class CastControls218 {public static boolean active=false;public static long remotePosition;public static boolean current(Object x){return active;} }',
'e/e/a/CastControls218$Clock':'public class CastControls218$Clock{public CastControls218$Clock(Object x){}public long getCurrentPosition(){return CastControls218.remotePosition;}}',
'e/e/a/FeedbackFixes':'public class FeedbackFixes {public static Object get(Object x,String field)throws Exception{return x.getClass().getField(field).get(x);}public static void log(Exception x){throw new AssertionError(x);}}',
'e/e/a/Followup173':'public class Followup173 {public static void followBottom(android.widget.ListView l,int i){l.target=i;l.alignments++;}}',
}
def project(data,p,needed):
 for c in DexFile(data).classes:
  n=c.name.decode(errors='ignore')
  if n not in needed:continue
  methods=rules[n.split('/')[-1]]
  if methods is not None:
   c.parseData();c.data.methods=[m for m in c.data.methods if m.id.name.decode() in methods]
   assert {m.id.name.decode() for m in c.data.methods}==methods
  file=p/(n+'.class');file.parent.mkdir(parents=True,exist_ok=True);file.write_bytes(writeclass.toClassFile(c,options.NONE));needed.remove(n)
def packs(inp):
 if inp.suffix=='.dex':yield inp.read_bytes()
 else:
  with zipfile.ZipFile(inp) as z:
   for n in z.namelist():
    if n=='nicoid/helpers.mpe' or re.fullmatch(r'classes\d*\.dex',n):yield z.read(n)
j=['java','-XX:-UsePerfData','-Xmx256m'];ecj=os.environ['NICOID_ECJ_JAR']
with tempfile.TemporaryDirectory() as tmp:
 root=Path(tmp);lanes=[root/'base',root/'next'];base=Path(sys.argv[1]);donor=Path(sys.argv[2])
 for i,out in enumerate(lanes):
  needed={'e/e/a/'+n for n in rules}
  for f in ([donor,base] if i else [base]):
   for data in packs(f):project(data,out,needed)
  assert not needed,needed
  src=root/'src'
  for n,s in stub.items():
   p=src/(n+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+n.rsplit('/',1)[0].replace('/','.')+'; '+s)
  subprocess.run(j+['-jar',ecj,'-17','-proc:none','-nowarn','-cp',str(out),'-d',str(out),*map(str,src.rglob('*.java')),str(D/'FollowTraces20.java')],check=True)
  subprocess.run(j+['-Xverify:all','-cp',str(out),'e.e.a.FollowTraces20'],check=True)
 if len(sys.argv)>3:
  subprocess.run(j+['-jar',ecj,'-17','-proc:none','-nowarn','-d',str(root),str(D/'Paired20.java')],check=True)
  subprocess.run(['taskset','-c',str(min(os.sched_getaffinity(0)))]+j+['-Xms180m','-cp',str(root),'Paired20',*map(str,lanes)],check=True)
