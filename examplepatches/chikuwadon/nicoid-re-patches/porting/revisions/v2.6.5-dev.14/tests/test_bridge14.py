"""Executes actual production bridge Java with small event/transport fakes; no physical/ART claims."""
from pathlib import Path
import subprocess,sys,tempfile
here=Path(__file__).resolve().parent
tmp=tempfile.TemporaryDirectory();work=Path(tmp.name)
def write(path,s):
 f=work/path;f.parent.mkdir(parents=True,exist_ok=True);f.write_text(s);return f
def k(pkg,cl,body):
 return write(pkg.replace('.','/')+'/'+cl+'.java','package '+pkg+';'+body)
k('android.content','Context','public class Context {}')
k('android.app','Activity','public class Activity extends android.content.Context {}')
k('android.os','Bundle','public class Bundle extends java.util.HashMap<String,String>{public void putString(String k,String s){put(k,s);}public String getString(String k){return get(k);}}')
k('android.content','Intent','public class Intent {android.os.Bundle b=new android.os.Bundle();public android.os.Bundle getExtras(){return b;}public String getDataString(){return null;}public String getStringExtra(String k){return b.get(k);}public boolean hasExtra(String k){return b.containsKey(k);}public Intent putExtra(String k,String v){b.put(k,v);return this;}}')
k('android.os','Handler','public class Handler {public static Runnable timeout;public Handler(Looper l){} public boolean postDelayed(Runnable r,long ms){timeout=r;return true;}}')
k('android.os','Looper','public class Looper {public static Looper getMainLooper(){return null;}}')
k('android.os','SystemClock','public class SystemClock {public static long uptimeMillis(){return 10;}}')
k('android.widget','Toast','public class Toast {public static final int LENGTH_SHORT=0;public static Toast makeText(android.content.Context c,String txt,int t){return new Toast();}public void show(){}}')
k('android.util','Log','public class Log {public static int w(String a,String b,Throwable e){return 0;}}')
k('com.sauzask.nicoid','NicoidVideoFragment',"""public class NicoidVideoFragment{
 public String b0;public java.util.ArrayList C1;public int D1;public boolean U0;public Object a0;public android.app.Activity A1=new android.app.Activity();}""")
k('e.e.a','Src',"""import java.util.*;import android.app.Activity;
class x1 {String id,title;public Boolean j=Boolean.FALSE;x1(String i,String t){id=i;title=t;}}
class HistoryRules{static String id(String s){return s==null?null:s.substring(s.lastIndexOf('/')+1);}}
class ManualQueue119{static ArrayList pending=new ArrayList();static String id(Object row){return HistoryRules.id(((x1)row).id);}}
class ListActions{static String value(Object row,String k){return ((x1)row).title;}}
class VideoTabHistory248{static boolean isVideoId(String s){return s!=null&&s.matches("(sm|so|ss|nm)?[0-9]+");}}
class UiStrings{static String translate(String s){return s;}}
class TabPlayback110{static Object get(Object o,String f)throws Exception{return o.getClass().getField(f).get(o);}static void set(Object o,String f,Object v)throws Exception{o.getClass().getField(f).set(o,v);}}
class PlayingRows265{static String video;static boolean playing;static void update(String id,boolean p){video=id;playing=p;}}
class QueueDialog265{static void changed(){}}
class SavedTabs227 {static class Tab {}}
class TabKeepD7 {static WeakHashMap<Object,SavedTabs227.Tab> parked=new WeakHashMap<>();static SavedTabs227.Tab owner(Object o){return parked.get(o);}static boolean retired(Object o){return false;}}
class VideoTabInlineController248 {static boolean ok=true;static String next;static WeakHashMap<Object,SavedTabs227.Tab> live=new WeakHashMap<>();static SavedTabs227.Tab ownerD5(Activity a,Object o){return live.get(o);}static boolean advanceD5(Activity a,Object o,String id,String title){next=id;return ok;}static Media3VideoPlayer engineD7(Object view){return view instanceof Media3VideoPlayer?(Media3VideoPlayer)view:null;}}
class Media3VideoPlayer{boolean isPlaying(){return true;}}
class PlaylistQueueD6{static class Frame{ArrayList rows;int at;String key;}static WeakHashMap owners=new WeakHashMap();static Frame frame(ArrayList a,int n){Frame f=new Frame();f.rows=a;f.at=n;f.key=UUID.randomUUID().toString();return f;}static x1 row(String id,String title){return new x1(id,title);}}
class PlaylistTabD5{static class Session{ArrayList ids=new ArrayList(),titles=new ArrayList();int at;boolean more;}static WeakHashMap pages=new WeakHashMap(),tabs=new WeakHashMap();}
// The metadata projection itself is exercised using actual QueueMetadata265 in test_queue_ui14.py. Here isolate the transport contract.
class QueueMetadata265{static int calls;static ArrayList rows(PlaylistTabD5.Session t,ArrayList source){calls++;ArrayList out=new ArrayList();for(int i=0;i<t.ids.size();i++)out.add(PlaylistQueueD6.row("https://www.nicovideo.jp/watch/"+t.ids.get(i),(String)t.titles.get(i)));return out;}}
class TabQueueD7{static class Plan{com.sauzask.nicoid.NicoidVideoFragment old;SavedTabs227.Tab tab;Object fresh;boolean forward,continuous,manualOwner;String id,title;ArrayList rows;int sourceAt,slot;PlaylistTabD5.Session s;}}
class CastControls218{static Object target;static boolean current(Object o){return target==o;}}
""")
k('e.e.a','BridgeScenario',"""import java.util.*;import com.sauzask.nicoid.NicoidVideoFragment;import android.content.Intent;
public class BridgeScenario{
 static int checks;static void ok(boolean c,String why){checks++;if(!c)throw new AssertionError(why);}
 static NicoidVideoFragment f(String id,ArrayList rows,int p){NicoidVideoFragment f=new NicoidVideoFragment();f.b0=id;f.C1=rows;f.D1=p;f.U0=rows.size()>1;f.a0=new Media3VideoPlayer();return f;}
 public static class Cast{public boolean D=true,G;public int H;public String I;public ArrayList F;}
 public static class Popup{public String f;public ArrayList O;public int P;public static boolean j0;public Object e=new Media3VideoPlayer();}
 public static void main(String[] args){
 ArrayList rows=new ArrayList();for(int n=1;n<=4;n++)rows.add(new x1("sm"+n,"song"+n));
 NicoidVideoFragment b=f("sm2",rows,1);QueueSession265.prepared(b,false); QueueSession265.State s=QueueSession265.displayed();
 ok(s.order.size()==4&&s.order.currentPosition()==1,"import");ok("sm2".equals(PlayingRows265.video),"binding");
 ok(QueueSession265.reorder(s,s.order.item(3).occurrence,s.order.item(2).occurrence),"reorder");
 ok(QueueSession265.move(b,true,false)==-2,"real native route");ok("sm4".equals(ManualQueue119.id(b.C1.get(b.D1+1))),"target");
 ok("sm3".equals(ManualQueue119.id(rows.get(2))),"source intact");ok(QueueSession265.move(b,true,false)==1,"duplicate event protected");
 NicoidVideoFragment four=f("sm4",b.C1,b.D1+1); PlaylistQueueD6.owners.put(four,PlaylistQueueD6.owners.get(b));QueueSession265.prepared(four,false);
 ok(QueueSession265.displayed()==s&&s.order.currentPosition()==2,"stock handoff");ok(QueueSession265.move(b,true,false)==0,"old owner");
 QueueSession265.state(b.a0,false,3);ok(s.playing,"stale player");QueueSession265.state(four.a0,false,3);ok(!s.playing,"pause");
 x1 m=new x1("sm5","manual");QueueSession265.add(four.A1,m,true);ok(s.order.size()==5&&s.order.item(3).manual,"manual");
 Intent hand=new Intent();QueueSession265.carry(four,hand);Popup p=new Popup();p.f="sm4";p.O=new ArrayList();QueueSession265.arrivingService(p,hand);QueueSession265.prepared(p,true);
 ok(s==QueueSession265.displayed()&&s.popup,"popup token");ok(QueueSession265.move(four,true,false)==0,"old foreground");
 ok(QueueSession265.move(p,true,true)==-2&&"sm5".equals(ManualQueue119.id(p.O.get(p.P+1))),"popup source/manual");
 Popup p2=new Popup();p2.f="sm5";p2.O=p.O;PlaylistQueueD6.owners.put(p2,PlaylistQueueD6.owners.get(p));QueueSession265.prepared(p2,true);ok(s.order.currentPosition()==3,"manual accepted");
 Intent back=new Intent();QueueSession265.carry(p2,back);NicoidVideoFragment n=f("sm5",p2.O,3);SavedTabs227.Tab tab=new SavedTabs227.Tab();VideoTabInlineController248.live.put(n,tab);android.os.Bundle copy=new android.os.Bundle();QueueSession265.copy(back,copy);QueueSession265.arriving(n,copy);QueueSession265.prepared(n,false);ok(s==QueueSession265.displayed(),"return token");
 VideoTabInlineController248.ok=false;ok(QueueSession265.move(n,true,false)==0&&s.order.pending()==null,"synchronous reject");VideoTabInlineController248.ok=true;
 ok(QueueSession265.move(n,false,false)==1&&"sm4".equals(VideoTabInlineController248.next),"inline selects common order");
 NicoidVideoFragment parked=f("sm4",rows,1);VideoTabInlineController248.live.put(parked,tab);QueueSession265.prepared(parked,false);ok(s.order.currentPosition()==2,"inline commit");
 TabKeepD7.parked.put(parked,tab);PlaylistTabD5.Session ds=new PlaylistTabD5.Session();ds.ids.add("old");PlaylistTabD5.tabs.put(tab,ds);
 TabQueueD7.Plan plan=new TabQueueD7.Plan();plan.s=ds;plan.tab=tab;plan.old=parked;plan.forward=true;
 ok(QueueSession265.choose(plan)==1&&"sm5".equals(plan.id)&&ds.ids.size()==1,"parked not mutated until commit");
 PlaylistTabD5.tabs.remove(tab);ok(QueueSession265.valid(plan)==0,"superseded tab");QueueSession265.finished(plan);ok(s.order.pending()==null,"abort");PlaylistTabD5.tabs.put(tab,ds);
 ok(QueueSession265.choose(plan)==1&&QueueSession265.valid(plan)==1,"parked retry");QueueSession265.commitProjection(plan);ok(ds.ids.size()==5,"projection");
 NicoidVideoFragment fresh=f("sm5",p2.O,3);plan.fresh=fresh;QueueSession265.success(plan);ok(s.owner.get()==fresh&&s.order.currentPosition()==3,"parked success");
 Cast cs=new Cast();cs.I="sm5";cs.F=rows;cs.H=0;cs.G=true;CastControls218.target=fresh;Object old=new Object(),fn=new Object();CastQueue265.listener(cs,old);CastQueue265.listener(cs,fn);CastQueue265.loading(cs);
 ok(CastQueue265.active(s)&&!CastQueue265.accepts(cs,old),"cast ownership");CastQueue265.status(cs,old,true);ok(!s.playing,"old listener");CastQueue265.status(cs,fn,true);ok(s.playing,"remote status");
 ok(CastQueue265.ended(cs,fn)&&!CastQueue265.ended(cs,fn),"duplicate end");ok(CastQueue265.prepareMove(cs,true)==QueueSession265.UNMANAGED&&s.order.pending()!=null,"stock cast dispatch");
 String target=ManualQueue119.id(cs.F.get((cs.H+1)%cs.F.size()));ok("sm3".equals(target),"cast edit order");cs.I=target;CastQueue265.loading(cs);ok(s.order.pending()!=null&&!target.equals(s.order.currentVideo()),"no sender-side success");
 CastQueue265.status(cs,fn,true);ok(s.order.pending()!=null,"status before new descriptor ignored");CastQueue265.described(cs,fn,"sm999");CastQueue265.status(cs,fn,true);ok(s.order.pending()!=null,"wrong receiver media refused");
 CastQueue265.described(cs,fn,target);CastQueue265.status(cs,fn,true);ok(s.order.pending()==null&&target.equals(s.order.currentVideo()),"receiver commit");
 CastQueue265.stopped(cs);ok(PlayingRows265.video==null&&!CastQueue265.accepts(cs,fn),"disconnect clears without resume");
 // A mutable source grows only if its entire consumed sequence still matches; never resurrect edited entries.
 ArrayList raw=new ArrayList();for(int j=0;j<4;j++)raw.add(new x1("sm"+(j+10),"raw"));
 NicoidVideoFragment ar=f("sm10",raw,0);QueueSession265.prepared(ar,false);QueueSession265.State order=QueueSession265.displayed();
 ok(QueueSession265.remove(order,order.order.item(2).occurrence),"remove source occurrence");
 raw.add(new x1("sm11","duplicate but new occurrence"));QueueSession265.refill(order);
 ok(order.order.size()==4&&order.order.sourceRead()==5&&order.order.item(3).occurrence!=order.order.item(1).occurrence,"genuine append preserves repeated ID");
 java.util.Collections.swap(raw,1,2);raw.add(new x1("sm12","formerly deleted"));QueueSession265.refill(order);
 ok(order.order.size()==4&&order.sourceIds==null&&order.source.get()==null,"same identity reordered/grown feed detaches");ok(order.order.item(2).video.equals("sm13"),"session remains intact");
 java.util.Collections.swap(raw,1,2);raw.add(new x1("sm14","later"));QueueSession265.refill(order);ok(order.order.size()==4,"superseded feed stays detached");
 ArrayList shorter=new ArrayList(raw);NicoidVideoFragment sh=f("sm10",shorter,0);QueueSession265.prepared(sh,false);QueueSession265.State cut=QueueSession265.displayed();
 shorter.remove(0);QueueSession265.refill(cut);ok(cut.sourceIds==null&&cut.order.size()==7,"observed truncation detaches");
 NicoidVideoFragment d5=f("sm80",new ArrayList(),0);PlaylistTabD5.Session restored=new PlaylistTabD5.Session();restored.more=true;restored.at=1;restored.ids.addAll(Arrays.asList("sm81","sm80","sm80"));restored.titles.addAll(Arrays.asList("other","current","duplicate"));PlaylistTabD5.pages.put(d5,restored);
 QueueSession265.prepared(d5,false);QueueSession265.State loaded=QueueSession265.displayed();ok(QueueMetadata265.calls==1&&loaded.order.size()==3&&loaded.order.currentPosition()==1,"real prepared calls metadata projection with authoritative D5 index");ok(loaded.order.item(1).occurrence!=loaded.order.item(2).occurrence&&restored.ids.size()==3,"duplicate uniqueness and source preservation");
 System.out.println("PASS "+checks+" actual adapter/transport scenario assertions (test doubles; no ART or receiver)");
 }}
""")
cmd=['java','-jar',sys.argv[1],'-8','-nowarn','-proc:none','-d',str(work/'out')]+[str(f) for f in work.rglob('*.java')]+sys.argv[2:5]
subprocess.run(cmd,check=True);subprocess.run(['java','-cp',str(work/'out'),'e.e.a.BridgeScenario'],check=True)
