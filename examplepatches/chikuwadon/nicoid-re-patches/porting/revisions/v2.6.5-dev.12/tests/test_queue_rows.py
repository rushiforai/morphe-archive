"""Run the actual candidate adapter getView()/recycle path with lightweight substitute widgets.
Usage: python test_queue_rows.py path/to/ecj.jar path/to/candidate/QueueDialog265.java path/to/SessionOrder265.java
No Android graphics, touch routing, or device claims.
"""
from pathlib import Path
import subprocess,sys,tempfile
tmp=tempfile.TemporaryDirectory();d=Path(tmp.name)
def put(path,s):
    p=d/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s);return p
def add(pkg,name,s):return put(pkg.replace('.','/')+'/'+name+'.java','package '+pkg+';'+s)
add('android.content','Context','public class Context {public android.content.res.Resources getResources(){return new android.content.res.Resources();}}')
add('android.content.res','Resources','public class Resources {public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}')
add('android.util','DisplayMetrics','public class DisplayMetrics{public float density=1;}')
add('android.graphics','Typeface','public class Typeface{public static final int BOLD=1,NORMAL=0;}')
add('android.text','TextUtils','public class TextUtils{public enum TruncateAt {END} public static boolean isEmpty(CharSequence s){return s==null||s.length()==0;}}')
add('android.content','ClipData','public class ClipData {public static ClipData newPlainText(String a,String b){return null;}}')
add('android.view','DragEvent','public class DragEvent{public static final int ACTION_DRAG_LOCATION=2,ACTION_DROP=3;public int getAction(){return 0;} public Object getLocalState(){return null;}public float getX(){return 0;} public float getY(){return 0;}}')
add('android.view','Gravity','public class Gravity {public static final int CENTER_VERTICAL=16,CENTER=17,BOTTOM=80,END=8388613;}')
add('android.view','View','''public class View {public static final int VISIBLE=0,GONE=8; public static class DragShadowBuilder{public DragShadowBuilder(View v){}}
 public interface Click{void onClick(View v);}public interface LongClick{boolean onLongClick(View v);}public interface Drag{boolean onDrag(View v,DragEvent e);}
 public Object tag; public CharSequence desc; public int vis;
 public Object getTag(){return tag;}public void setTag(Object t){tag=t;}public void setVisibility(int i){vis=i;}public void setContentDescription(CharSequence d){desc=d;}
 public void setPadding(int a,int b,int c,int d){} public void setFocusable(boolean b){}public void setBackground(Object b){}public void setBackgroundColor(int i){}
 public void setOnClickListener(Click c){}public void setOnLongClickListener(LongClick c){}public void setOnDragListener(Drag d){}
 public boolean startDragAndDrop(android.content.ClipData data,DragShadowBuilder b,Object s,int flags){return true;}}
''')
add('android.view','ViewGroup','public class ViewGroup extends View{public void addView(View v){}public void addView(View v,Object p){}}')
add('android.widget','LinearLayout','public class LinearLayout extends android.view.ViewGroup {public static class LayoutParams{public LayoutParams(int w,int h){} public LayoutParams(int w,int h,float f){}}public LinearLayout(android.content.Context c){}public void setGravity(int g){}public void setOrientation(int i){}}')
add('android.widget','FrameLayout','public class FrameLayout extends android.view.ViewGroup {public static class LayoutParams{public LayoutParams(int w,int h){}public LayoutParams(int w,int h,int g){}public void setMargins(int a,int b,int c,int d){}}public FrameLayout(android.content.Context c){}}')
add('android.widget','TextView','public class TextView extends android.view.View {public CharSequence text;public int type; public TextView(android.content.Context c){}public void setGravity(int i){} public void setMaxLines(int i){}public void setSingleLine(boolean b){}public void setEllipsize(android.text.TextUtils.TruncateAt e){}public void setTextSize(float n){}public void setTextColor(int n){}public void setText(CharSequence s){text=s;}public void setTypeface(android.graphics.Typeface f,int i){type=i;}}')
add('android.widget','ImageView','public class ImageView extends android.view.View {public enum ScaleType{CENTER_CROP} public ImageView(android.content.Context c){}public void setScaleType(ScaleType s){}public void setImageDrawable(Object d){}}')
add('android.widget','BaseAdapter','public class BaseAdapter{public void notifyDataSetChanged(){}public void notifyDataSetInvalidated(){}}')
add('android.widget','ListView','public class ListView extends android.view.ViewGroup {public interface Click{void go(Object p,android.view.View v,int position,long key);}public ListView(android.content.Context c){}public void setEmptyView(android.view.View v){}public void setAdapter(BaseAdapter a){}public void setDivider(Object o){}public void setOnItemClickListener(Click c){}public void setSelection(int i){} public int pointToPosition(int x,int y){return 0;}public int getHeight(){return 0;} public boolean canScrollVertically(int d){return false;}public void smoothScrollBy(int dy,int t){}}')
add('android.app','Activity','public class Activity extends android.content.Context{}')
add('android','R','public class R{public static class string{public static final int ok=1,cancel=2;}}')
add('android.app','AlertDialog','public class AlertDialog {public interface Dismiss{void on(Object v);}public interface Click{void on(Object d,int j);}public static class Builder{public android.content.Context getContext(){return null;}public Builder setTitle(String s){return this;}public Builder setView(android.view.View v){return this;}public Builder setPositiveButton(int i,Object o){return this;}public Builder setNeutralButton(String s,Object o){return this;}public Builder setNegativeButton(int i,Object o){return this;} public Builder setItems(String[] opts,Click c){return this;}public AlertDialog create(){return null;}} public void setOnDismissListener(Dismiss d){}public android.view.View getButton(int i){return null;}}')
add('e.e.a','Fixtures','''import android.app.*;import android.content.*;import android.view.*;import android.widget.*;class Row{String title,id,thumb,owner,length;Row(String i,String t,String u,String o,String l){id=i;title=t;thumb=u;owner=o;length=l;}}
class QueueSession265 {static final State s=new State();static class State {final SessionOrder265 order=new SessionOrder265();boolean playing;}static State displayed(){return s;}static boolean editable(State s){return true;}static void reorder(State s,long a,long b){}static void play(State s,long key){}static void remove(State s,long key){}static Object field(Object row,String key){return null;}static String title(SessionOrder265.Item i){return ((Row)i.row).title;}}
class MenuOptions119{static String queueTitleD11(Context c){return "queue";}}class LocalPlaylists{static String tr(Context c,String j,String e,String z){return e;}}class UiDialogs {static void insetContent(View v){}static AlertDialog.Builder builder(Context c){return null;}static void show(AlertDialog a){}}
class ExpressiveControl264{static Object action(Context c,int s,int n){return null;}}class PlayingRows265{static String id;static View thumb;static void bind(View r,View t,View title,String id0){id=id0;thumb=t;}}
class ListActions{static String value(Object o,String key){return ((Row)o).length;}} class ThumbnailCorners{static void apply(View v){}} class ShortImages{static int loads;static String url;static void load(String u,ImageView v,TextView t){url=u;loads++;}}class PanelUi{static TextView text(Context c,String s,int sp){return new TextView(c);}}class VideoRows191{static String owner(Object r){return ((Row)r).owner;}}class QueueUi120{static String first(Object r,String... k){return ((Row)r).thumb;}}
''')
add('e.e.a','RowScenario','''import android.view.*;import android.app.*;import java.util.*;public class RowScenario{
 static int n;static void check(boolean ok,String why){n++;if(!ok)throw new AssertionError(why);}
 public static void main(String[] args){Row a=new Row("sm1","first","","",""),b=new Row("sm1","second","http://one","creator","10:21"),z=new Row("sm2","third","https://other","uploader","05:26");
 List<Row> rows=Arrays.asList(a,b,z);QueueSession265.State s=QueueSession265.s;s.order.start(rows,Arrays.asList("sm1","sm1","sm2"),0,false);s.playing=true;Activity c=new Activity();QueueDialog265 u=new QueueDialog265(c,c,s);
 View v=u.getView(0,null,null);QueueDialog265.Holder h=(QueueDialog265.Holder)v.getTag();check("sm1".equals(PlayingRows265.id)&&PlayingRows265.thumb==h.image,"current occurrence projected on original thumbnail");check(h.title.desc.toString().contains("Playing")&&h.title.type==1,"current spoken and visual");check(h.owner.vis==8&&h.duration.vis==8,"missing meta hidden");
 check(u.getView(1,v,null)==v&&PlayingRows265.id==null,"next duplicate not shown playing");check(h.title.desc.toString().contains("Up next")&&h.title.type==0,"separate upcoming occurrence");check("10:21".contentEquals(h.duration.text)&&"creator".contentEquals(h.owner.text)&&h.duration.vis==0,"original owner and duration");check("https://one".equals(ShortImages.url),"same loader HTTPS");
 int loads=ShortImages.loads;u.getView(1,v,null);check(ShortImages.loads==loads,"same visible row not fetched again");s.order.accept(s.order.generation(),s.order.select(s.order.generation(),s.order.item(1).occurrence));s.playing=false;u.getView(1,v,null);check("sm1".equals(PlayingRows265.id)&&h.title.desc.toString().contains("Paused"),"paused second occurrence");u.getView(0,v,null);check(PlayingRows265.id==null&&!h.title.desc.toString().contains("Played"),"past duplicate not falsely marked as played");check(h.duration.vis==8&&h.owner.vis==8&&"".equals(ShortImages.url),"recycle clears old metadata/image");System.out.println("PASS "+n+" production adapter row/recycle assertions (substitute widgets, not device)");}}
''')
cmd=['java','-jar',sys.argv[1],'-8','-nowarn','-proc:none','-d',str(d/'out')]+[str(f) for f in d.rglob('*.java')]+sys.argv[2:4]
subprocess.run(cmd,check=True);subprocess.run(['java','-cp',str(d/'out'),'e.e.a.RowScenario'],check=True)
