"""Exercise actual QueueDialog265 and QueueMetadata265 via user entry show(), including queue edits,
recycled row binding, batching, close lifecycle and stale drag validation.
Widget/duration/image doubles are deliberately not Android geometry/rendering proof.
Usage: python test_queue_ui15.py ecj.jar QueueDialog265.java SessionOrder265.java QueueMetadata265.java NeutralHighlight265.java
"""
from pathlib import Path
import subprocess,sys,tempfile
with tempfile.TemporaryDirectory(prefix="queue-ui15-") as tmp:
 d=Path(tmp)
 def add(pkg,name,s):
    p=d/pkg.replace(".","/")/(name+".java");p.parent.mkdir(parents=True,exist_ok=True);p.write_text("package "+pkg+";"+s)
 add("android.content","Context","public class Context{public Context getApplicationContext(){return this;}public android.content.res.Resources getResources(){return new android.content.res.Resources();}}")
 add("android.content.res","Resources","public class Resources{public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}")
 add("android.util","DisplayMetrics","public class DisplayMetrics{public float density=1;}")
 add("android.os","SystemClock","public class SystemClock{public static long now=500;public static long uptimeMillis(){return now;}public static long elapsedRealtime(){return now;}}")
 add("android.os","Looper","public class Looper{public static Looper getMainLooper(){return new Looper();}}")
 add("android.os","Handler","""public class Handler{public static java.util.ArrayList<Runnable> pending=new java.util.ArrayList<>();public Handler(Looper l){}public boolean post(Runnable r){pending.add(r);return true;}public boolean postDelayed(Runnable r,long d){pending.add(r);return true;}public void removeCallbacks(Runnable r){pending.remove(r);}public static void step(){if(!pending.isEmpty()){SystemClock.now+=500;pending.remove(0).run();}}}""")
 add("android.text","Spanned","public interface Spanned extends CharSequence{}")
 add("android.text","SpannableString","public class SpannableString implements Spanned{final String s;public SpannableString(CharSequence x){s=x.toString();}public int length(){return s.length();}public char charAt(int i){return s.charAt(i);}public CharSequence subSequence(int a,int b){return s.subSequence(a,b);}public String toString(){return s;}}")
 add("org.json","JSONObject","""public class JSONObject{public static final java.util.Map<String,JSONObject> saved=new java.util.HashMap<>();public JSONObject(){}public JSONObject(String text){JSONObject prior=saved.get(text);if(prior!=null)values.putAll(prior.values);}final java.util.Map<String,Object> values=new java.util.HashMap<>();public JSONObject put(String k,Object v){values.put(k,v);return this;}public String optString(String k,String d){Object x=values.get(k);return x==null?d:x.toString();}public long optLong(String k,long d){try{return Long.parseLong(optString(k,""));}catch(Exception e){return d;}}public JSONObject optJSONObject(String k){Object x=values.get(k);return x instanceof JSONObject?(JSONObject)x:null;}}""")
 add("org.json","JSONArray","public class JSONArray{final java.util.ArrayList<JSONObject> rows=new java.util.ArrayList<>();public JSONArray put(JSONObject v){rows.add(v);return this;}public int length(){return rows.size();}public JSONObject optJSONObject(int i){return rows.get(i);}}")
 add("android.graphics","Typeface","public class Typeface{public static final int NORMAL=0,BOLD=1;}")
 add("android.graphics","Color","public class Color{public static final int TRANSPARENT=0,WHITE=-1;}")
 add("android.os","Build","public class Build{public static class VERSION{public static int SDK_INT=28;}}")
 add("android.content.res","ColorStateList","public class ColorStateList{public final int color;private ColorStateList(int c){color=c;}public static ColorStateList valueOf(int c){return new ColorStateList(c);}}")
 add("android.graphics.drawable","Drawable","public class Drawable{}")
 add("android.graphics.drawable","ColorDrawable","public class ColorDrawable extends Drawable{public final int color;public ColorDrawable(int c){color=c;}}")
 add("android.graphics.drawable","RippleDrawable","public class RippleDrawable extends Drawable{public android.content.res.ColorStateList color;public RippleDrawable(android.content.res.ColorStateList c,Drawable content,Drawable mask){color=c;}public void setColor(android.content.res.ColorStateList c){color=c;}}")
 add("android.graphics.drawable","StateListDrawable","public class StateListDrawable extends Drawable{public java.util.List<Drawable> colors=new java.util.ArrayList<>();public java.util.List<int[]> states=new java.util.ArrayList<>();public void addState(int[] s,Drawable d){colors.add(d);states.add(s);}public Drawable forActivated(boolean yes){for(int i=0;i<states.size();i++){int[] a=states.get(i);if(a.length==0||(a.length==1&&a[0]==android.R.attr.state_activated&&yes))return colors.get(i);}return null;}}")
 add("android.text","TextUtils","public class TextUtils{public enum TruncateAt{END}public static boolean isEmpty(CharSequence s){return s==null||s.length()==0;}public static boolean equals(CharSequence a,CharSequence b){return java.util.Objects.equals(a,b);}}")
 add("android.content","ClipData","public class ClipData{public static ClipData newPlainText(String a,String b){return null;}}")
 add("android.view","DragEvent","""public class DragEvent{public static final int ACTION_DRAG_LOCATION=2,ACTION_DROP=3,ACTION_DRAG_ENDED=4; final int action,position;final Object local;
 public DragEvent(int a,Object token,int p){action=a;local=token;position=p;} public int getAction(){return action;}public Object getLocalState(){return local;}public float getX(){return 0;}public float getY(){return position;}}""")
 add("android.view","Gravity","public class Gravity{public static final int CENTER_VERTICAL=16,CENTER=17,BOTTOM=80,END=8388613;}")
 add("android.view","View","""public class View{
 public static final int VISIBLE=0,GONE=8,IMPORTANT_FOR_ACCESSIBILITY_NO=2;
 public static class DragShadowBuilder{public final View source; public DragShadowBuilder(View v){source=v;}}
 public interface Click{void onClick(View v);}public interface LongClick{boolean onLongClick(View v);}public interface Drag{boolean onDrag(View v,DragEvent e);}
 public Object tag,bg,dragToken,params;public View dragShadow;public CharSequence desc;public int vis,color,padL,padT,padR,padB,minH,animationsCleared;public boolean activated,enabled=true;
 public Click click;public LongClick hold;public Drag drag;public java.util.ArrayList<Runnable> tasks=new java.util.ArrayList<>();
 public Object getTag(){return tag;}public void setTag(Object t){tag=t;}public void setVisibility(int i){vis=i;}public void setContentDescription(CharSequence d){desc=d;}
 public boolean relativePadding;public void setPadding(int a,int b,int c,int d){padL=a;padT=b;padR=c;padB=d;relativePadding=false;}public void setPaddingRelative(int a,int b,int c,int d){setPadding(a,b,c,d);relativePadding=true;}public boolean isPaddingRelative(){return relativePadding;}public int getPaddingStart(){return padL;}public int getPaddingEnd(){return padR;}public int getPaddingLeft(){return padL;}public int getPaddingRight(){return padR;}public int getPaddingTop(){return padT;}public int getPaddingBottom(){return padB;}
 public void setFocusable(boolean b){}public void setForeground(android.graphics.drawable.Drawable f){}public void setBackground(Object b){bg=b;}public android.graphics.drawable.Drawable getBackground(){return (android.graphics.drawable.Drawable)bg;}public android.content.Context getContext(){return new android.content.Context();}public void setBackgroundColor(int i){color=i;}public void setBackgroundTintList(Object t){}public void setEnabled(boolean v){enabled=v;}
 public void setOnClickListener(Click c){click=c;}public void setOnLongClickListener(LongClick c){hold=c;}public void setOnDragListener(Drag d){drag=d;}
 public boolean startDragAndDrop(android.content.ClipData data,DragShadowBuilder b,Object s,int flags){dragToken=s;dragShadow=b.source;return true;}
 public void setMinimumHeight(int n){minH=n;} public void setImportantForAccessibility(int a){}public void setActivated(boolean a){activated=a;}
 public void postOnAnimation(Runnable r){tasks.add(r);}public boolean removeCallbacks(Runnable r){return tasks.remove(r);}
 public void frame(){if(!tasks.isEmpty())tasks.remove(0).run();} public void clearAnimation(){animationsCleared++;}public boolean isAttachedToWindow(){return true;}public boolean isShown(){return true;}
 }""")
 add("android.view","ViewGroup","""public class ViewGroup extends View{
 public final java.util.ArrayList<View> children=new java.util.ArrayList<>();
 public void addView(View v){addView(v,null);}public void addView(View v,Object p){v.params=p;children.add(v);}
 }""")
 add("android.widget","LinearLayout","""public class LinearLayout extends android.view.ViewGroup{public static final int VERTICAL=1;
 public static class LayoutParams{public int w,h;public float weight;public LayoutParams(int w,int h){this(w,h,0);}public LayoutParams(int w,int h,float f){this.w=w;this.h=h;weight=f;}}
 public LinearLayout(android.content.Context c){}public void setGravity(int g){}public void setOrientation(int i){}
 }""")
 add("android.widget","FrameLayout","""public class FrameLayout extends android.view.ViewGroup {public static class LayoutParams{public int bottomMargin,endMargin,w,h,g; public LayoutParams(int w,int h){this(w,h,0);}public LayoutParams(int w,int h,int g){this.w=w;this.h=h;this.g=g;}public void setMarginEnd(int n){endMargin=n;}}public FrameLayout(android.content.Context c){}}
 """)
 add("android.widget","TextView","""public class TextView extends android.view.View{public CharSequence text="";public int type,ems,textColor,maxLines; public TextView(android.content.Context c){}
 public void setGravity(int i){}public void setMaxLines(int i){maxLines=i;}public void setSingleLine(boolean b){}public void setEllipsize(android.text.TextUtils.TruncateAt e){}public void setTextSize(float n){}
 public void setTextColor(int n){textColor=n;}public void setText(CharSequence s){text=s;}public CharSequence getText(){return text;}public void setTypeface(android.graphics.Typeface f,int i){type=i;} public void setMinWidth(int n){ems=n;}public static class Paint{public float measureText(String s){return 7;}} public Paint getPaint(){return new Paint();}
 }""")
 add("android.widget","ImageView","public class ImageView extends android.view.View{public enum ScaleType{CENTER_CROP}public ImageView(android.content.Context c){}public void setScaleType(ScaleType s){}public void setImageDrawable(Object d){}}")
 add("android.widget","BaseAdapter","public class BaseAdapter{public int changes,invalid;public void notifyDataSetChanged(){changes++;}public void notifyDataSetInvalidated(){invalid++;}}")
 add("android.widget","ListView","""public class ListView extends android.view.ViewGroup{public interface Click{void go(Object p,android.view.View v,int position,long key);}
 public int selection=-1;public Click itemClick;public BaseAdapter adapter;public ListView(android.content.Context c){}public void setEmptyView(android.view.View v){}public void setAdapter(BaseAdapter a){adapter=a;}public void setDivider(Object o){}
 public void setOnItemClickListener(Click c){itemClick=c;}public void setSelection(int i){selection=i;} public int pointToPosition(int x,int y){return y;}public int getHeight(){return 600;} public boolean canScrollVertically(int d){return false;}public void smoothScrollBy(int dy,int t){} public void setCacheColorHint(int c){}
 public int getFirstVisiblePosition(){return Math.max(0,selection);}public int getLastVisiblePosition(){return Math.max(0,selection)+4;}public int getChildCount(){return 5;}
 protected void onLayout(boolean c,int l,int t,int r,int b){} protected void onScrollChanged(int l,int t,int a,int b){}
 }""")
 add("android.widget","Button","public class Button extends TextView{public Button(android.content.Context c){super(c);}}")
 add("android.app","Activity","public class Activity extends android.content.Context{}")
 add("android","R","public class R{public static class attr{public static final int state_activated=1,state_enabled=2,state_selected=3;}public static class string{public static final int cancel=2;}}")
 add("android.app","AlertDialog","""public class AlertDialog{
 public interface Dismiss{void on(Object v);}public interface Click{void on(Object d,int j);}public Dismiss dismiss;public Click itemsClick;
 public final android.widget.Button neutral,positive; public android.view.View view; public CharSequence title;public String[] items;
 public AlertDialog(android.content.Context c){neutral=new android.widget.Button(c);positive=new android.widget.Button(c);positive.setOnClickListener(v->dismiss());}
 public static class Builder{final android.content.Context c;final AlertDialog d;public Builder(android.content.Context c0){c=c0;d=new AlertDialog(c);}
 public android.content.Context getContext(){return c;}public Builder setTitle(String s){d.title=s;return this;}public Builder setView(android.view.View v){d.view=v;return this;}
 public Builder setPositiveButton(String s,Object o){d.positive.setText(s);return this;}public Builder setNeutralButton(String s,Object o){d.neutral.setText(s);return this;}
 public Builder setNegativeButton(int i,Object o){return this;} public Builder setItems(String[] opts,Click c){d.items=opts;d.itemsClick=c;return this;}public AlertDialog create(){return d;}
 } public void setOnDismissListener(Dismiss d){dismiss=d;}public android.widget.Button getButton(int i){return i==-3?neutral:positive;}
 public void dismiss(){if(dismiss!=null)dismiss.on(this);}
 }""")
 add("e.e.a","Fixtures",'''import android.app.*;import android.content.*;import android.view.*;import android.widget.*;import java.util.*;
 class x1 {android.text.Spanned d;String c="",y="",id="",title="";public void a(String k,Object v){if(k.equals("length"))d=(android.text.Spanned)v;else if(k.equals("title"))title=(String)v;}}

 class Row extends x1 {String thumb,owner,length;Row(String i,String t,String u,String o,String l){id=i;title=t;thumb=u;c=u;owner=o;y=o;length=l;d=l==null?null:new android.text.SpannableString(l);}}
 class QueueSession265 {
 static State s=new State();static class State {final SessionOrder265 order=new SessionOrder265();boolean playing;}
 static State displayed(){return s;}static boolean editable(State s0){return s==s0&&s.order.pending()==null;}
 static boolean reorder(State s0,long a,long b){if(!editable(s0)||!s.order.move(a,b))return false;QueueDialog265.changed();return true;}
 static boolean play(State s0,long key){if(!editable(s0))return false;boolean ok=s.order.accept(s.order.generation(),s.order.select(s.order.generation(),key));if(ok)QueueDialog265.changed();return ok;}
 static boolean remove(State s0,long key){if(!editable(s0)||!s.order.remove(key))return false;QueueDialog265.changed();return true;}
 static Object field(Object row,String key){return null;}static String title(SessionOrder265.Item i){return ((x1)i.row).title;}static String id(Object row){return row instanceof x1?((x1)row).id:null;}
 }
 class MenuOptions119{static String queueTitleD11(Context c){return "queue";}}
 class UiDialogs {static AlertDialog dialog;static boolean glass=true;static int accentColor=0xff126743;static boolean glassPref27(Context c,String key){return glass;}static int glassTabSelection36(Context c,int v){return (v&0xffffff)|0x48000000;}static void insetContent(View v){v.setPadding(24,0,24,0);}static AlertDialog.Builder builder(Context c){return new AlertDialog.Builder(c);}static void show(AlertDialog a){dialog=a;if(a.view instanceof android.widget.LinearLayout){android.widget.LinearLayout box=(android.widget.LinearLayout)a.view;for(View v:box.children)if(v instanceof ListView)v.setBackgroundColor(0xffeeeeee);}}static int accent(Context c){return accentColor;}static int actionTextAccent(Context c){return accent(c);}}
 class ExpressiveControl264{static Object action(Context c,int s,int n){return s;}}
 class PressFeedback{static boolean night;static int neutral(Context c){return night?0x2a2a2a:0xffffff;}}
 class MorphCommand264 extends android.graphics.drawable.Drawable{final int fill,radius;final boolean neutral;MorphCommand264(Context c,int f,int r,boolean n){fill=f;radius=r;neutral=n;}}
 class PlaylistVisualD2{static int surface(Context c){return PressFeedback.night?0xff202124:0xffeeeeee;}static int mix(int a,int b,int p){int r=0xff000000;for(int sh=0;sh<=16;sh+=8){int ac=(a>>>sh)&255,bc=(b>>>sh)&255;r|=((ac*(100-p)+bc*p+50)/100)<<sh;}return r;}static android.graphics.drawable.Drawable shape(Context c,int col,int radius){return new android.graphics.drawable.ColorDrawable(col);}}
 class PlayingRows265{static String id;static View thumb;static void bind(View r,View t,View title,String id0){id=id0;thumb=t;}}
 class ListActions{static int reads;static String value(Object o,String key){reads++;return o instanceof Row?((Row)o).length:"";}}
 // Existing shared helpers stand in for API calls; independent native linker validates their exact ABI.
 class PlaylistSummary262{static long seconds(String s){if(s==null||s.isEmpty())return -1;try{long n=0;int i=0;for(String x:s.split(":",-1)){long v=Long.parseLong(x);if(v<0||(i++>0&&v>59))return -1;n=n*60+v;}return n>0&&n<=Integer.MAX_VALUE?n:-1;}catch(Exception e){return -1;}}
 static String time(long n){return n>=3600?String.format("%d:%02d:%02d",n/3600,n/60%60,n%60):String.format("%d:%02d",n/60,n%60);}}
 class ThumbnailCorners{static void apply(View v){}}
 class ShortImages{static int loads;static String url;static void load(String u,ImageView v,TextView t){url=u;loads++;}}
 class PanelUi{static TextView text(Context c,String s,int sp){TextView v=new TextView(c);v.setPadding(8,8,8,8);return v;}static int ink(Context c){return 0xffeeeeee;}}
 class VideoRows191{static String owner(Object r){return r instanceof x1?((x1)r).y:"";}}
 class QueueUi120{static String first(Object r,String... k){return r instanceof x1?((x1)r).c:"";}}
 class PlaylistQueueD6{static x1 row(String url,String title){x1 r=new x1();r.id=HistoryRules.id(url);r.title=title;return r;}}
 class PlaylistTabD5{static class Session{final ArrayList<String> ids=new ArrayList<>(),titles=new ArrayList<>();}}
 class VideoTabHistory248{static boolean isVideoId(String id){return id!=null&&id.matches("(sm|nm|so|ss)?[0-9]+");}}
 class HistoryRules{static String id(String url){if(url==null)return "";int i=url.lastIndexOf('/');return i<0?url:url.substring(i+1);}}
 class MediaArtwork248{static boolean validCdn(String url){return url!=null&&url.startsWith("https://")&&url.substring(8).split("/")[0].endsWith(".nimg.jp");}}
 class SessionCookies194{static long generation=1;static long generation314(Context c){return generation;}static boolean same314(long e){return generation==e;}}
 class DetailData{static boolean matchesWatch(org.json.JSONObject j,String id){return j!=null&&j.optJSONObject("video")!=null&&id.equals(j.optJSONObject("video").optString("id",""));}}
 class LocalPlaylistData{final org.json.JSONArray videos=new org.json.JSONArray();}
 class LocalPlaylists{static String tr(Context c,String j,String e,String z){return e;}static LocalPlaylistData data=new LocalPlaylistData();static int reads;static LocalPlaylistData read(Context c){reads++;return data;}}
 class NetworkTask{static final ArrayList<Runnable> jobs=new ArrayList<>();boolean cancelled;void start(java.util.concurrent.ExecutorService e,Runnable r){jobs.add(()->{if(!cancelled)r.run();});}void cancel(){cancelled=true;}boolean cancelled(){return cancelled;}static void step(){if(!jobs.isEmpty())jobs.remove(0).run();}}
 class Review181{static org.json.JSONObject latest(){return null;}}
 class SeriesMetadata215{static org.json.JSONObject cached(String id){return null;}}
 class VideoDetails{static String cacheId="",cacheKey;static String queueMetadataCache265(String id,long e){return SessionCookies194.same314(e)&&id.equals(cacheId)?cacheKey:null;}static String thumbnail(org.json.JSONObject j){return j.optString("thumbnailUrl","");}}
 class VideoMetadata192{static int gets;static org.json.JSONObject response;static org.json.JSONObject watch(String id,NetworkTask t){gets++;return response;}}

 class ReorderMotion98{static int drops;static void grip(TextView v){v.setText("material drag");}
 static View.DragShadowBuilder shadow(View v){return new View.DragShadowBuilder(v);}static int videoDropPosition(ListView v,int x,int y){drops++;return v.pointToPosition(x,y);}
 static void installVideo(View v,View.Drag drag){v.setOnDragListener(drag);}}
 ''')
 add("e.e.a","QueueScenario",'''import android.view.*;import android.widget.*;import android.app.*;import java.util.*;
 public class QueueScenario{
 static int n;static void check(boolean ok,String why){n++;if(!ok)throw new AssertionError(why);}
 static Row row(String id,String title,String len){return new Row(id,title,"","",len);}
 static QueueDialog265 open(Activity a){check(QueueDialog265.show(a),"user entry");return QueueDialog265.opened.get();}
 public static void main(String[] args){
 Activity c=new Activity();QueueSession265.State s=QueueSession265.s;Row a=row("sm1","first",""),b=new Row("sm1","second","http://one","creator","10:21"),z=new Row("sm2","third","https://other","uploader","05:26");
 List<Row> rows=Arrays.asList(a,b,z);List<String> ids=Arrays.asList("sm1","sm1","sm2");s.order.start(rows,ids,0,false);s.playing=true;
 QueueDialog265 u=open(c);AlertDialog q=UiDialogs.dialog;check("Close".contentEquals(q.positive.text)&&"Current".contentEquals(q.neutral.text),"immediate close, current position");
 check(u.panel.padL==24&&u.panel.padR==24,"one standard inset");
 check(u.list.color==0,"common dialog restyle cannot re-cover glass");u.list.setBackgroundColor(0xff123456);check(u.list.color==0,"repeated restyle keeps glass surface");
 check(u.panel.children.get(0)==u.summary&&u.panel.children.get(2)==u.list,"summary fixed outside bounded list");
 check(((LinearLayout.LayoutParams)u.list.params).weight==1,"list can fit constrained landscape/dialog");
 check(u.summary.text.toString().contains("1 / 3 videos")&&u.summary.text.toString().contains("Known 15:47")&&u.summary.text.toString().contains("1 with unknown"),"only available duration subtotal counted");
 int reads=ListActions.reads;QueueDialog265.changed();check(ListActions.reads==reads,"play state refresh not recompute aggregate");
 View v=u.getView(0,null,null);QueueDialog265.Holder h=(QueueDialog265.Holder)v.getTag();
 check("1".contentEquals(h.number.text)&&h.line.activated&&"sm1".equals(PlayingRows265.id)&&PlayingRows265.thumb==h.image,"actual occurrence + left ordinal");
 check(h.title.desc.toString().contains("Current position")&&h.title.type==1,"current spoken and visual");
 check(h.owner.vis==8&&h.duration.vis==8,"missing meta hidden");
 check(h.line.minH==72&&h.title.padL==0&&h.owner.padT==0&&h.title.maxLines==3,"preserve baseline minimum row and remove duplicate label insets");
 LinearLayout.LayoutParams media=(LinearLayout.LayoutParams)h.line.children.get(1).params;
 check(media.w==100&&media.h==56&&((LinearLayout.LayoutParams)h.handle.params).w==48,"thumbnail dimensions and independent grab touch width unchanged");
 check("material drag".contentEquals(h.handle.text),"common Material-style grip");
 android.graphics.drawable.StateListDrawable layers=(android.graphics.drawable.StateListDrawable)h.line.bg;
 MorphCommand264 selected=(MorphCommand264)layers.forActivated(true),idle=(MorphCommand264)layers.forActivated(false),grab=(MorphCommand264)h.handle.bg;
 check(selected.fill==0x48ffffff&&idle.fill==0&&selected.neutral&&idle.neutral,"only active row gets theme-neutral translucent face");
 check(selected.radius==8&&grab.radius==20&&grab.neutral&&grab.fill==0,"existing row/grip shape with neutral motion opt-in");
 check(layers.states.get(0).length==1&&layers.states.get(0)[0]==android.R.attr.state_activated&&layers.states.get(1).length==0,"activated face only, transparent fallback");
 check(h.number.textColor==UiDialogs.accentColor,"active ordinal keeps accent color, not neutral");

 check(u.getView(1,v,null)==v&&PlayingRows265.id==null&&!h.line.activated&&"2".contentEquals(h.number.text),"next duplicate not marked current, recycling reset");
 check(((MorphCommand264)layers.forActivated(h.line.activated)).fill==0&&h.number.textColor==PanelUi.ink(c),"recycled upcoming row clears neutral face and accent ordinal");
 check(h.title.desc.toString().contains("Up next")&&h.title.type==0,"upcoming occurrence");
 check("10:21".contentEquals(h.duration.text)&&"creator".contentEquals(h.owner.text)&&h.duration.vis==0,"existing duration and owner");
 check("https://one".equals(ShortImages.url),"same loader HTTPS");int loads=ShortImages.loads;
 u.getView(1,v,null);check(ShortImages.loads==loads,"same row no thumbnail reload");
 check(h.handle.hold.onLongClick(h.handle)&&h.handle.dragShadow==h.line,"drag from grip, whole row shadow");
 int drops=ReorderMotion98.drops;long second=s.order.item(1).occurrence;
 u.list.drag.onDrag(u.list,new DragEvent(DragEvent.ACTION_DROP,h.handle.dragToken,2));
 check(s.order.item(2).occurrence==second&&ReorderMotion98.drops==drops+1,"same shared preview target commits stable occurrence");
 check(rows.get(1)==b&&rows.get(2)==z,"source playlist never edited");
 q.neutral.click.onClick(q.neutral);check(u.list.selection==0,"current stays reachable after reorder");
 u.getView(2,v,null);h.handle.hold.onLongClick(h.handle);Object stale=h.handle.dragToken;QueueSession265.remove(s,s.order.item(1).occurrence);
 u.list.drag.onDrag(u.list,new DragEvent(DragEvent.ACTION_DROP,stale,0));check(s.order.item(1).occurrence==second,"old order generation cannot reorder a different row");
 s.playing=false;u.getView(1,v,null);u.actions(second);UiDialogs.dialog.itemsClick.on(null,0);
 u.getView(1,v,null);check("sm1".equals(PlayingRows265.id)&&h.line.activated&&h.title.desc.toString().contains("Current position"),"play menu changes one occurrence and paused state");
 u.getView(0,v,null);check(PlayingRows265.id==null&&!h.title.desc.toString().contains("Played"),"prior duplicate not falsely active/history");
 check(h.duration.vis==8&&h.owner.vis==8&&"".equals(ShortImages.url),"recycled row clears metadata/image");
 QueueSession265.remove(s,second);check(!q.neutral.enabled&&u.summary.text.toString().contains("– / 1 videos"),"removed current position absent, not silently mapped");
 q.positive.click.onClick(q.positive);check(QueueDialog265.opened.get()==null&&u.panel.tasks.isEmpty(),"close does not undo edits and cleans callbacks");

 // Independently exercise both source modes and existing duration/ordering constraints.
 for(boolean shuffled:new boolean[]{false,true}){
  UiDialogs.glass=shuffled;
  s=new QueueSession265.State();QueueSession265.s=s;ArrayList<Row> many=new ArrayList<>();ArrayList<String> vids=new ArrayList<>();
  for(int i=0;i<300;i++){many.add(row("sm"+i,"v"+i,"1:00"));vids.add("sm"+i);}s.order.start(many,vids,299,shuffled);
  int before=ListActions.reads;u=open(c);q=UiDialogs.dialog;
  check(ListActions.reads-before==0&&u.panel.tasks.size()==1&&u.summary.text.toString().contains("Checking duration"),"large list bounded first batch");
  check(u.list.selection==299,"initial current lookup");
  check(u.list.color==(shuffled?0:0xffeeeeee),"solid fallback not suppressed");
  QueueDialog265.changed();check(ListActions.reads-before==0&&u.panel.tasks.size()==1,"coalesce repeated callbacks");
  u.panel.frame();check(ListActions.reads-before==0&&u.panel.tasks.size()==1,"bounded one frame batch");
  u.panel.frame();check(ListActions.reads-before==0&&u.panel.tasks.isEmpty()&&u.summary.text.toString().contains("Total 5:00:00"),"accurate total after complete batch");
  u.getView(299,null,null);check(s.order.currentPosition()==299,"last item retained");
  QueueSession265.remove(s,s.order.item(0).occurrence);check(u.panel.tasks.size()==1,"order change schedules summary refresh");
  q.dismiss();int prior=ListActions.reads;u.panel.frame();check(ListActions.reads==prior,"dismiss cancels pending scans");
 }
 // An old dialog must not edit a newly displayed player.
 s=new QueueSession265.State();QueueSession265.s=s;Row f=row("sm7","one","invalid");f.d=new android.text.SpannableString("1:02");s.order.start(Arrays.asList(f),Arrays.asList("sm7"),0,false);u=open(c);q=UiDialogs.dialog;check(u.summary.text.toString().contains("Total 1:02"),"actual legacy duration fallback");
 h=(QueueDialog265.Holder)u.getView(0,null,null).getTag();h.handle.hold.onLongClick(h.handle);Object token=h.handle.dragToken;
 QueueSession265.s=new QueueSession265.State();QueueDialog265.changed();
 check(u.getCount()==0&&u.invalid>0&&!q.neutral.enabled&&!u.list.drag.onDrag(u.list,new DragEvent(DragEvent.ACTION_DROP,token,0)),"owner change invalidates data and old edits");
 q.dismiss();
 // Real native-like sparse row construction, preserving D6 JSON -> D5 metadata -> canonical rows.
 org.json.JSONObject local=new org.json.JSONObject().put("videoId","sm901").put("url","https://www.nicovideo.jp/watch/sm901").put("thumbnail","https://nicovideo.cdn.nimg.jp/thumbnails/901").put("length","4:07").put("owner","owner");
 x1 nativeRow=QueueMetadata265.playlistRow("https://www.nicovideo.jp/watch/sm901","one",local);
 check(nativeRow.d!=null&&"4:07".equals(nativeRow.d.toString())&&nativeRow.c.endsWith("/901")&&"owner".equals(nativeRow.y),"exact x1.c/Spanned d metadata carried from stored source");
 PlaylistTabD5.Session tab=new PlaylistTabD5.Session();tab.ids.addAll(Arrays.asList("sm902","sm901","sm901"));tab.titles.addAll(Arrays.asList("two","one","one duplicate"));
 QueueMetadata265.captureTab(tab,nativeRow,"sm901");
 ArrayList source=new ArrayList();source.add(PlaylistQueueD6.row("https://www.nicovideo.jp/watch/sm902","two"));ArrayList out=QueueMetadata265.rows(tab,source);
 check(out.size()==3&&"sm902".equals(((x1)out.get(0)).id)&&"sm901".equals(((x1)out.get(1)).id),"D5 order untouched");
 check(((x1)out.get(1)).d.toString().equals("4:07")&&((x1)out.get(2)).c.endsWith("/901")&&out.get(1)!=out.get(2),"duplicate occurrence fields preserved");
 check(((x1)out.get(0)).d==null&&((x1)source.get(0)).d==null,"unavailable source remains unknown, original row unchanged");
 check(QueueMetadata265.playlistRow("https://www.nicovideo.jp/watch/sm999","wrong",local).d==null,"metadata ID mismatch refused");
 check(QueueMetadata265.safeThumb("https://evil.example/a").isEmpty()&&QueueMetadata265.safeThumb("https://x.nimg.jp.evil.example/a").isEmpty(),"external image blocked");
 QueueMetadata265.Meta partial=new QueueMetadata265.Meta("https://x.nimg.jp/a",-1,"");
 check(QueueMetadata265.merge(partial,new QueueMetadata265.Meta(partial.thumb,-1,""))==partial,"identical partial cache not repaint loop");
 // Open queue with all x1 metadata missing, as in reported screenshot: recover from real-key local store, no watch call.
 android.os.Handler.pending.clear();NetworkTask.jobs.clear();LocalPlaylists.data=new LocalPlaylistData();LocalPlaylists.data.videos.put(local);
 s=new QueueSession265.State();QueueSession265.s=s;
 x1 sparse=PlaylistQueueD6.row("https://www.nicovideo.jp/watch/sm901","one");
 s.order.start(Arrays.asList(sparse,sparse),Arrays.asList("sm901","sm901"),0,false);u=open(c);q=UiDialogs.dialog;
 check(u.summary.text.toString().contains("Total unknown")&&NetworkTask.jobs.size()==1,"sparse actual-shaped row invokes asynchronous local lookup");
 View sv=u.getView(0,null,null);QueueDialog265.Holder sh=(QueueDialog265.Holder)sv.getTag();
 check(sh.duration.vis==8&&"".equals(ShortImages.url),"no invented duration/artwork");
 NetworkTask.step();android.os.Handler.step();
 u.getView(0,sv,null);check(sh.duration.vis==0&&"4:07".contentEquals(sh.duration.text)&&ShortImages.url.endsWith("/901"),"same recycled holder refreshed after local metadata");
 check(u.summary.text.toString().contains("Total 8:14")&&sparse.d==null&&sparse.c.isEmpty(),"duplicate aggregate filled once, original unchanged");
 android.os.Handler.step();check(VideoMetadata192.gets==0,"complete local result no watch request");
 q.dismiss();
 // Unknown local metadata -> visible current guest lookup, exact reply ID, account/owner guarded.
 android.os.Handler.pending.clear();NetworkTask.jobs.clear();LocalPlaylists.data=new LocalPlaylistData();
 s=new QueueSession265.State();QueueSession265.s=s;
 x1 unknown=PlaylistQueueD6.row("https://www.nicovideo.jp/watch/sm902","two");
 s.order.start(Arrays.asList(unknown),Arrays.asList("sm902"),0,false);u=open(c);q=UiDialogs.dialog;
 VideoMetadata192.response=new org.json.JSONObject().put("video",new org.json.JSONObject().put("id","sm902").put("duration",255).put("thumbnailUrl","https://nicovideo.cdn.nimg.jp/thumbnails/902"));
 NetworkTask.step();android.os.Handler.step();android.os.Handler.step();check(NetworkTask.jobs.size()==1,"one visible public metadata request reserved");
 NetworkTask.step();android.os.Handler.step();check(u.summary.text.toString().contains("Total 4:15")&&VideoMetadata192.gets==1,"valid public metadata updates total");
 android.os.Handler.step();check(VideoMetadata192.gets==1,"complete result no duplicate request");
 q.dismiss();
 // Old result cannot update another owner or new account; cache ID mismatch not accepted.
 check(!QueueMetadata265.fromWatch("sm999",VideoMetadata192.response).present(),"mismatched public reply refused");
 android.os.Handler.pending.clear();NetworkTask.jobs.clear();s=new QueueSession265.State();QueueSession265.s=s;
 x1 late=PlaylistQueueD6.row("https://www.nicovideo.jp/watch/sm903","late");
 s.order.start(Arrays.asList(late),Arrays.asList("sm903"),0,false);u=open(c);q=UiDialogs.dialog;NetworkTask.step();SessionCookies194.generation++;android.os.Handler.step();check(u.summary.text.toString().contains("Total unknown")&&NetworkTask.jobs.isEmpty(),"new auth generation rejects stale local lookup");
 q.dismiss();
 // A completion can arrive after 128 rows were scanned or after reorder reset the scan generation.
 android.os.Handler.pending.clear();NetworkTask.jobs.clear();s=new QueueSession265.State();QueueSession265.s=s;
 ArrayList<x1> repeated=new ArrayList<>();ArrayList<String> repeatedIds=new ArrayList<>();
 for(int i=0;i<300;i++){String id=i%2==0?"sm777":"sm778";repeated.add(PlaylistQueueD6.row("https://www.nicovideo.jp/watch/"+id,id));repeatedIds.add(id);}
 s.order.start(repeated,repeatedIds,0,false);u=open(c);q=UiDialogs.dialog;
 check(u.panel.tasks.size()==1&&u.summary.text.toString().contains("Checking duration"),"300 sparse rows aggregate is bounded");
 u.metadata.apply(Collections.singletonMap("sm777",new QueueMetadata265.Meta("https://x.nimg.jp/777",60,"")));
 check(QueueSession265.reorder(s,s.order.item(0).occurrence,s.order.item(299).occurrence),"reorder while async aggregate unfinished");
 u.metadata.apply(Collections.singletonMap("sm778",new QueueMetadata265.Meta("https://x.nimg.jp/778",120,"")));
 while(!u.panel.tasks.isEmpty())u.panel.frame();
 check(u.summary.text.toString().contains("Total 7:30:00"),"scan reset plus late completion totals all 300 occurrences, not only two IDs");
 QueueSession265.remove(s,s.order.item(299).occurrence);
 while(!u.panel.tasks.isEmpty())u.panel.frame();
 check(u.summary.text.toString().contains("Total 7:29:00"),"removed one duplicate is subtracted once");
 q.dismiss();NetworkTask.jobs.clear();android.os.Handler.pending.clear();
 // Safe current-generation detail cache reuse requires no guest communication.
 s=new QueueSession265.State();QueueSession265.s=s;
 x1 metadataOnly=PlaylistQueueD6.row("https://www.nicovideo.jp/watch/sm970","known cache");
 s.order.start(Arrays.asList(metadataOnly),Arrays.asList("sm970"),0,false);
 VideoDetails.cacheId="sm970";VideoDetails.cacheKey="metadata-key";
 org.json.JSONObject.saved.put("metadata-key",new org.json.JSONObject().put("video",new org.json.JSONObject().put("id","sm970").put("duration",900).put("thumbnailUrl","https://x.nimg.jp/970")));
 u=open(c);q=UiDialogs.dialog;int gets=VideoMetadata192.gets;NetworkTask.step();android.os.Handler.step();android.os.Handler.step();
 check(u.summary.text.toString().contains("Total 15:00")&&VideoMetadata192.gets==gets,"existing verified details cache used before guest");
 q.dismiss();VideoDetails.cacheId="";
 // Repeated identical partial result must not provoke notifyDataSetChanged/onLayout loops.
 android.os.Handler.pending.clear();NetworkTask.jobs.clear();s=new QueueSession265.State();QueueSession265.s=s;
 x1 partialRow=PlaylistQueueD6.row("https://www.nicovideo.jp/watch/sm971","partial");
 s.order.start(Arrays.asList(partialRow),Arrays.asList("sm971"),0,false);
 QueueMetadata265.remember("sm971",new QueueMetadata265.Meta("https://x.nimg.jp/971",-1,""),60000);
 u=open(c);q=UiDialogs.dialog;NetworkTask.step();android.os.Handler.step();int redraws=u.changes;
 for(int k=0;k<10;k++){u.metadata.schedule();android.os.Handler.step();}
 check(u.changes==redraws&&u.summary.text.toString().contains("Total unknown")&&VideoMetadata192.gets==gets,"incomplete identical cache does not invalidate or re-fetch");
 q.dismiss();
 // Valid response finishes before auth changes but posts afterward: never alter old displayed model.
 android.os.Handler.pending.clear();NetworkTask.jobs.clear();s=new QueueSession265.State();QueueSession265.s=s;
 x1 remoteLate=PlaylistQueueD6.row("https://www.nicovideo.jp/watch/sm972","stale owner");
 s.order.start(Arrays.asList(remoteLate),Arrays.asList("sm972"),0,false);
 VideoMetadata192.response=new org.json.JSONObject().put("video",new org.json.JSONObject().put("id","sm972").put("duration",42).put("thumbnailUrl","https://x.nimg.jp/972"));
 u=open(c);q=UiDialogs.dialog;NetworkTask.step();android.os.Handler.step();android.os.Handler.step();NetworkTask.step();SessionCookies194.generation++;android.os.Handler.step();
 check(u.summary.text.toString().contains("Total unknown")&&u.metadata.meta("sm972").seconds<0,"stale guest result rejected by UI epoch");
 q.dismiss();
 // Actual revised helper and queue adapter; cross-theme selection tone independent of accent.
 android.os.Handler.pending.clear();NetworkTask.jobs.clear();
 for(boolean night:new boolean[]{false,true})for(boolean glass:new boolean[]{false,true})for(int accent:new int[]{0xff126743,0xffd07828}){
  PressFeedback.night=night;UiDialogs.glass=glass;UiDialogs.accentColor=accent;
  s=new QueueSession265.State();QueueSession265.s=s;
  Row one=new Row("sm1501","One","https://cdn.nimg.jp/1501","owner","1:00"),two=new Row("sm1502","Two","https://cdn.nimg.jp/1502","owner","2:00");
  s.order.start(Arrays.asList(one,two),Arrays.asList("sm1501","sm1502"),0,false);
  u=open(c);q=UiDialogs.dialog;
  h=(QueueDialog265.Holder)u.getView(0,null,null).getTag();
  android.graphics.drawable.StateListDrawable faces=(android.graphics.drawable.StateListDrawable)h.line.bg;
  int expected=glass?(night?0x482a2a2a:0x48ffffff):(night?0xff212225:0xfff0f0f0);
  MorphCommand264 face=(MorphCommand264)faces.forActivated(h.line.activated);
  check(face.fill==expected&&face.neutral&&h.number.textColor==accent,"neutral selected row, unchanged ordinal accent; day/night and Glass");
  check("sm1501".equals(PlayingRows265.id)&&h.duration.vis==0&&"1:00".contentEquals(h.duration.text),"highlight does not cover shared badge/duration model");
  h=(QueueDialog265.Holder)u.getView(1,h.line,null).getTag();
  check(((MorphCommand264)faces.forActivated(h.line.activated)).fill==0&&PlayingRows265.id==null,"inactive face remains clear on recycle");
  q.dismiss();
 }
 android.os.Build.VERSION.SDK_INT=20;
 android.graphics.drawable.Drawable old=NeutralHighlight265.action(c,0x44123456,8);
 check(old instanceof android.graphics.drawable.ColorDrawable&&((android.graphics.drawable.ColorDrawable)old).color==0x44123456,"legacy API uses plain fallback");
 android.os.Build.VERSION.SDK_INT=28;
 System.out.println("PASS "+n+" queue UI entry/adapter/summary/reorder/neutral-state assertions (host substitute widgets; no Android renderer)");
 }}''')
 cmd=["java","-jar",sys.argv[1],"-8","-nowarn","-proc:none","-d",str(d/"out")]+[str(f) for f in d.rglob("*.java")]+sys.argv[2:6]
 subprocess.run(cmd,check=True);subprocess.run(["java","-cp",str(d/"out"),"e.e.a.QueueScenario"],check=True)
