"""Deterministic host fixture for actual SocialActions265 + SocialGlyph265. No real HTTP.
The Android/project stubs expose effects, order, visibility, and capture actual geometry."""
import argparse,tempfile,subprocess
from pathlib import Path
S={
'android/content/Context':'public class Context {}',
'android/os/Bundle':'''public class Bundle extends java.util.HashMap<String,Object>{public void putString(String k,String v){put(k,v);}public String getString(String k){return (String)get(k);}public void putBoolean(String k,boolean v){put(k,v);}}''',
'android/os/Looper':'public class Looper{public static Looper getMainLooper(){return new Looper();}}',
'android/os/Handler':'''public class Handler{public static java.util.ArrayDeque<Runnable> q=new java.util.ArrayDeque<>();public Handler(Looper l){} public boolean post(Runnable r){q.add(r);return true;}public static void drain(){while(!q.isEmpty())q.remove().run();}}''',
'android/view/View':'''public class View{public static int VISIBLE=0;public boolean attached=true,shown=true,enabled=true;public CharSequence desc;public View child,parent,stats;public View getParent(){return parent;}public View findViewById(int id){return stats;}public int w=64,h=64;private android.content.Context c=new android.content.Context();public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}public interface OnClickListener{void onClick(View v);}java.util.ArrayList<OnAttachStateChangeListener> al=new java.util.ArrayList<>();OnClickListener click;
public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){al.add(l);}public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l){al.remove(l);}public void detach(){attached=false;for(OnAttachStateChangeListener l:new java.util.ArrayList<OnAttachStateChangeListener>(al))l.onViewDetachedFromWindow(this);}public void attach(){attached=true;for(OnAttachStateChangeListener l:new java.util.ArrayList<OnAttachStateChangeListener>(al))l.onViewAttachedToWindow(this);}
public void setOnClickListener(OnClickListener c){click=c;}public void click(){if(click!=null)click.onClick(this);}public boolean isAttachedToWindow(){return attached;}public boolean isShown(){return shown;}public int getWindowVisibility(){return shown?0:4;}public boolean isEnabled(){return enabled;}public void setEnabled(boolean v){enabled=v;}public android.content.Context getContext(){return c;}public View findViewWithTag(Object t){return child;}public void setContentDescription(CharSequence d){desc=d;}public int getWidth(){return w;}public int getHeight(){return h;}
}''',
'android/widget/TextView':'public class TextView extends android.view.View{public CharSequence text;public long[] rendered;public void setText(CharSequence s){text=s;} }',
'android/widget/Button':'public class Button extends TextView{}',
'android/widget/Toast':'public class Toast{public void show(){} }',
'org/json/JSONObject':'''public class JSONObject extends java.util.HashMap<String,Object>{public JSONObject put(String k,Object v){super.put(k,v);return this;}public JSONObject optJSONObject(String k){return get(k) instanceof JSONObject?(JSONObject)get(k):null;}public boolean optBoolean(String k,boolean f){return get(k) instanceof Boolean?(Boolean)get(k):f;}public boolean optBoolean(String k){return optBoolean(k,false);}public boolean has(String k){return containsKey(k);}public Object opt(String k){return get(k);}public String optString(String k,String f){return get(k) instanceof String?(String)get(k):f;} }''',
'android/graphics/Path':'public class Path{}',
'android/graphics/Paint':'''public class Paint{public enum Style{FILL,STROKE}public enum Cap{ROUND}public Style style;public int alpha,color;public void setColor(int x){color=x;}public void setStrokeWidth(float x){}public void setStyle(Style s){style=s;}public void setAlpha(int x){alpha=x;}public void setStrokeCap(Cap s){}}''',
'android/graphics/Canvas':'''public class Canvas{public int paths,lines,arcs,circles,fill,stroke;public int fillAlpha,strokeAlpha;public float[] l1=new float[4],l2=new float[4];public float e=1f;public void save(){}public void restore(){}public void scale(float x,float y){}public void scale(float x,float y,float p,float q){e=x;}public void translate(float x,float y){}public void drawPath(Path path,Paint p){paths++;if(p.style==Paint.Style.FILL){fill++;fillAlpha=p.alpha;}else{stroke++;strokeAlpha=p.alpha;}}public void drawArc(float l,float t,float r,float b,float s,float e,boolean use,Paint p){arcs++;}public void drawCircle(float x,float y,float r,Paint p){circles++;}public void drawLine(float a,float b,float c,float d,Paint p){float[] z=lines++==0?l1:l2;z[0]=a;z[1]=b;z[2]=c;z[3]=d;}}''',
'e/e/a/SessionCookies194':'class SessionCookies194{static long epoch=1;static long generation314(android.content.Context c){return epoch;}static boolean same314(long e){return e==epoch;}}',
'e/e/a/NetworkTask':'class NetworkTask{boolean canceled;void cancel(){canceled=true;}boolean cancelled(){return canceled;}}',
'e/e/a/FeedbackFixes':'class FeedbackFixes{static String tr(String s){return s;}static void log(Exception e){}}',
'e/e/a/FeedbackHud219':'class FeedbackHud219{static int messages;static android.widget.Toast makeText(android.content.Context c,CharSequence s,int n){messages++;return new android.widget.Toast();}}',
'e/e/a/PanelUi':'class PanelUi{static String tr(android.content.Context c,String ja,String en,String zh){return en;}static int ink(android.content.Context c){return 0xffe0e0e0;}}',
'e/e/a/UiDialogs':'class UiDialogs{static int accent(android.content.Context c){return 0xff5599cc;}}',
'e/e/a/Revision196':'class Revision196{static int followTint(android.content.Context c,boolean b,boolean sh){return sh?0xffffffff:b?UiDialogs.accent(c):PanelUi.ink(c);}}',
'e/e/a/PressFeedback':'class PressFeedback{static void apply(android.view.View v){}}',
'e/e/a/LikeState219':'class LikeState219{static boolean readBoolean(android.os.Bundle b,String s,boolean def){Object v=b.get(s);return v instanceof Boolean?(Boolean)v:def;}}',
'e/e/a/IconMotion265':'''class IconMotion265{static int states,pulses,stops,baselines;static float f,e=1;static void baseline(android.view.View v,int role,int value){baselines++;}static void state(android.view.View v,int role,int value){if(!v.isEnabled()||!v.isAttachedToWindow()||!v.isShown())throw new AssertionError("state animation on invalid owner");states++;}
static float fraction(android.view.View v,int role,int actual){return f;}static float emphasis(android.view.View v,int role){return e;}static void pulse(android.view.View v,int r,int event){if(!v.isEnabled())throw new AssertionError("press disabled");pulses++;}static void stop(android.view.View v){stops++;}}''',
'e/e/a/VideoCountRules':'class VideoCountRules{static boolean validGrouping(String s){return s.matches("[0-9]+|[0-9]{1,3}(,[0-9]{3})+");}}',
'e/e/a/VideoCounts':'class VideoCounts{static void render(android.widget.TextView t,long[] v){t.rendered=v.clone();}}',
'e/e/a/VideoExtras':'''class VideoExtras {static final SocialSpec.Worker workers=new SocialSpec.Worker();static String cookie(){return SocialSpec.signed?"user_session=fixture":"";}static String idFrom(android.os.Bundle b){return b.getString("videoId");}
static org.json.JSONObject request(String id,String method,String cookie)throws Exception{SocialSpec.writes++;if(!SocialSpec.ok)throw new java.io.IOException();return new org.json.JSONObject().put("data",new org.json.JSONObject().put("thanksMessage","thanks"));}static void style(android.widget.Button b,boolean v){b.setText(v?"Liked":"Like");}
static Object fragmentForBundle(android.os.Bundle b,android.view.View v){return b;}}''',
'e/e/a/VideoDetails':'''class VideoDetails{static String cookie(){return VideoExtras.cookie();}static void label(android.widget.Button b,String s,boolean v){b.setText(s);b.setContentDescription(s);}static org.json.JSONObject request(String url,String method,boolean auth,NetworkTask t)throws Exception{if(SocialSpec.race){SessionCookies194.epoch++;SocialSpec.race=false;}SocialActions265.requireEpoch(t);if(method.equals("GET"))SocialSpec.reads++;else SocialSpec.writes++;if(!SocialSpec.ok)throw new java.io.IOException();return new org.json.JSONObject().put("data",new org.json.JSONObject().put("following",SocialSpec.followed));}}''',
'e/e/a/ModernPosting':'''class ModernPosting{static org.json.JSONObject jsonPost(String url,org.json.JSONObject body,NetworkTask t)throws Exception{return VideoDetails.request(url,"POST",true,t);}}''',
'e/e/a/SocialSpec':'''import android.widget.*;import android.view.View;import android.os.*;import android.graphics.*;import org.json.JSONObject;import java.util.*;import java.util.concurrent.*;
public class SocialSpec {
 static int n,writes,reads;static boolean signed=true,ok=true,race=false,followed=false;
 static void ck(boolean v,String text){n++;if(!v)throw new AssertionError(text);}
 static class Worker implements ExecutorService{
   ArrayDeque<Runnable> q=new ArrayDeque<>();public void execute(Runnable r){q.add(r);}void step(){q.remove().run();}void all(){while(!q.isEmpty())step();}public void shutdown(){}public java.util.List<Runnable> shutdownNow(){return null;}public boolean isShutdown(){return false;}public boolean isTerminated(){return false;}public boolean awaitTermination(long n,TimeUnit u){return false;}public <T>Future<T>submit(Callable<T> t){return null;}public <T>Future<T>submit(Runnable t,T result){return null;}public Future<?>submit(Runnable t){return null;}public <T>List<Future<T>>invokeAll(Collection<? extends Callable<T>> t){return null;}public <T>List<Future<T>>invokeAll(Collection<? extends Callable<T>> t,long n,TimeUnit u){return null;}public <T>T invokeAny(Collection<? extends Callable<T>> t){return null;}public <T>T invokeAny(Collection<? extends Callable<T>> t,long n,TimeUnit u){return null;}
 }
 static class L {final Button b=new Button();final View r=new View();final Bundle d;L(String id){this(data(id));}L(Bundle data){d=data;r.child=b;SocialActions265.bindLike(b,d,r,id());}String id(){return d.getString("videoId");}void click(){SocialActions265.like(b,d,r,id());}boolean on(){return (Boolean)d.get("nicoid_liked");}String count(){return d.getString("likeCount");}}
 static Bundle data(String id){Bundle d=new Bundle();d.putString("videoId",id);d.putBoolean("nicoid_liked",false);d.putBoolean("nicoid_like_known",true);d.putString("likeCount","10");return d;}
 static void run(Worker w){w.all();Handler.drain();}
 static Button follow(Worker w,String id,boolean channel,boolean value){
   Button b=new Button();JSONObject json=new JSONObject().put("isFollowing",value).put("viewer",new JSONObject().put("follow",new JSONObject().put("isBookmarked",value)));
   SocialActions265.follow(b,id,json,channel,w);return b;
 }
 public static void main(String[] args)throws Exception{
   Worker lw=VideoExtras.workers,fw=new Worker();
   L a=new L("sm1"),b=new L("sm1"),shared=new L(a.d);int st=IconMotion265.states;
   a.click();a.click();b.click();ck(lw.q.size()==1&&!a.b.isEnabled()&&!a.on(),"like in-flight dedup/no optimism");
   lw.step();ck(writes==1&&!a.on(),"no premature before main completion");
   Handler.drain();ck(a.on()&&b.on()&&shared.on()&&a.count().equals("11")&&b.count().equals("11"),"same target/shared bundle count once");
   ck(IconMotion265.states==st+3&&a.b.isEnabled(),"all visible accepted state transitions after enable");
   ok=false;st=IconMotion265.states;a.click();run(lw);ck(a.on()&&a.count().equals("11")&&IconMotion265.states==st&&a.b.isEnabled(),"failure rollback no success");
   ok=true;b.click();run(lw);ck(!a.on()&&!b.on()&&a.count().equals("10")&&b.count().equals("10"),"reverse actual");
   st=IconMotion265.states;a.click();a.b.shown=false;run(lw);ck(a.on()&&IconMotion265.states==st+2,"hidden owner baseline only duplicates visible");a.b.shown=true;
   L bad=new L("sm2");bad.click();SessionCookies194.epoch++;int wc=writes;run(lw);ck(!bad.on()&&bad.count().equals("10")&&writes==wc&&!bad.b.isEnabled(),"epoch changed before request");
   L late=new L("sm3");late.click();lw.step();SessionCookies194.epoch++;st=IconMotion265.states;Handler.drain();ck(!late.on()&&late.count().equals("10")&&IconMotion265.states==st,"epoch changed after request");
   L replaced=new L("sm4");replaced.click();Bundle next=data("sm5");SocialActions265.bindLike(replaced.b,next,replaced.r,"sm5");run(lw);ck(!replaced.on()&&next.getString("likeCount").equals("10"),"rebound bundle untouched");
   L max=new L("sm6");max.d.putString("likeCount",Long.toString(Long.MAX_VALUE));max.click();run(lw);ck(max.count().equals(Long.toString(Long.MAX_VALUE)),"count no overflow");
   L external=new L("sm60");View parent=new View();parent.child=external.b;external.r.parent=parent;TextView stat=new TextView();stat.parent=parent;
   SocialActions265.attachStatistics(parent,stat,new long[]{20,30,10,40});
   external.click();lw.step();external.d.putBoolean("nicoid_liked",true);external.d.putString("likeCount","11");
   Handler.drain();ck(external.count().equals("11")&&Arrays.equals(stat.rendered,new long[]{20,30,11,40}),"external refresh count once, inline exact other counts");
   external.d.putBoolean("nicoid_liked",false);external.d.putString("likeCount","10");st=IconMotion265.states;
   SocialActions265.bindLike(external.b,external.d,external.r,"sm60");
   ck(IconMotion265.states==st&&external.b.desc.toString().equals("いいね")&&stat.rendered[2]==10,"same binding external baseline refresh");
   L nativeLike=new L("sm61");TextView nativeStat=new TextView();nativeLike.r.stats=nativeStat;
   nativeLike.d.putString("viewCount","1,000");nativeLike.d.putString("commentCount","3");nativeLike.d.putString("mylistCount","8");
   nativeLike.click();run(lw);ck(Arrays.equals(nativeStat.rendered,new long[]{1000,3,11,8}),"native count renderer");
   L grouped=new L("sm62");grouped.d.putString("likeCount","1,000");grouped.click();run(lw);ck(grouped.count().equals("1001"),"grouped known count updated canonically");

   signed=false;L guest=new L("sm7");guest.click();ck(lw.q.isEmpty()&&guest.b.isEnabled(),"guest no write");signed=true;
   Button f=follow(fw,"128",false,false);ck(!f.isEnabled()&&fw.q.size()==1,"initial read only");
   st=IconMotion265.states;run(fw);ck(reads==1&&IconMotion265.states==st&&f.isEnabled()&&"Follow".equals(f.text),"initial baseline no success");
   f.click();f.click();ck(fw.q.size()==1&&!f.isEnabled(),"follow dedup");
   run(fw);ck("Following".equals(f.text)&&f.isEnabled()&&IconMotion265.states==st+1,"success before motion");
   ok=false;st=IconMotion265.states;f.click();run(fw);ck("Following".equals(f.text)&&f.isEnabled()&&IconMotion265.states==st,"failure retains");ok=true;
   Button old=follow(fw,"200",false,false);old.detach();old.attach();ck(old.isEnabled()&&"Retry".equals(old.text),"detached GET requires retry");
   old.click();ck(fw.q.size()==2,"fresh GET separate from cancelled queued");
   int rc=reads;run(fw);ck(reads==rc+1&&"Follow".equals(old.text)&&old.isEnabled(),"old canceled GET not sent");
   old.click();old.detach();old.attach();ck(!old.isEnabled(),"cancel pending still locked");wc=writes;run(fw);ck(writes==wc&&old.isEnabled()&&"Retry".equals(old.text),"cancelled mutation drained no success");
   old.click();run(fw);ck("Follow".equals(old.text),"recheck before mutation");
   Button unknown=new Button();SocialActions265.follow(unknown,"301",new JSONObject(),true,fw);
   ck(!unknown.isEnabled()&&fw.q.size()==1,"unknown channel state cannot mutate");run(fw);ck(unknown.isEnabled()&&"Follow".equals(unknown.text),"channel state check baseline");
   Button ch=follow(fw,"300",true,false);ck(ch.isEnabled()&&fw.q.isEmpty(),"channel init known");ch.click();race=true;wc=writes;st=IconMotion265.states;run(fw);
   ck(writes==wc&&!ch.isEnabled()&&IconMotion265.states==st,"channel header epoch race blocked");
   Button same=follow(fw,"400",false,false);run(fw);same.click();Button same2=follow(fw,"400",false,false);ck(fw.q.size()==2,"mutation and check independent");
   rc=reads;fw.step();Handler.drain();run(fw);ck(reads==rc&&"Following".equals(same.text)&&"Following".equals(same2.text),"superseded GET cannot overwrite commit");
   Button c=follow(fw,"500",true,false);IconMotion265.e=1.07f;Paint paint=new Paint();Path path=new Path();
   for(float frac:new float[]{0,.25f,.5f,.75f,1}){
     IconMotion265.f=frac;Canvas h=new Canvas();SocialGlyph265.detailHeart(c,h,paint,path,frac==1);
     ck(h.fill==(frac>0?1:0)&&h.stroke==(frac<1?1:0)&&h.e==1.07f,"heart fraction "+frac);
     Canvas g=new Canvas();SocialGlyph265.follow(c,g,paint,frac==1,false);ck(g.lines==2&&g.circles==1&&g.arcs==1&&g.e==1.07f,"follow geometry "+frac);
     if(frac==0)ck(g.l1[0]==32&&g.l1[1]==26&&g.l1[2]==40&&g.l1[3]==26&&g.l2[0]==36&&g.l2[1]==22,"original plus endpoints");
     if(frac==1)ck(g.l1[0]==32&&g.l1[1]==27&&g.l1[2]==35&&g.l1[3]==30&&g.l2[0]==35&&g.l2[1]==30&&g.l2[2]==41&&g.l2[3]==23,"original check endpoints");
   }
   for(float e:new float[]{.82f,1f,1.16f,1.25f,1.45f}){
     IconMotion265.e=e;Canvas h24=new Canvas(),h48=new Canvas();
     SocialGlyph265.heart(c,c.getContext(),h24,paint,path,true,24,true);
     SocialGlyph265.heart(c,c.getContext(),h48,paint,path,true,48,true);
     ck(h24.e==Math.min(e,1.16f),"24-unit safe end "+e);
     ck(h48.e==e,"48-unit retains expression "+e);
   }
   System.out.println("PASS "+n+" production behavior/geometry assertions; writes="+writes+", reads="+reads+" (mocked transport, not device)");
 }
}'''
}
def main():
    a=argparse.ArgumentParser();a.add_argument('--cache',type=Path,required=True);a.add_argument('--sources',type=Path);args=a.parse_args()
    src=(args.sources or Path(__file__).resolve().parents[1]/'java/e/e/a').resolve()
    with tempfile.TemporaryDirectory() as td:
        t=Path(td);paths=[]
        for n,s in S.items():
            f=t/(n+".java");f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+n.rsplit('/',1)[0].replace('/','.')+';\n'+s);paths.append(f)
        cls=t/'classes';cls.mkdir()
        subprocess.run(['java','-jar',str(args.cache.resolve()/'ecj.jar'),'-8','-nowarn','-proc:none','-encoding','UTF-8','-d',str(cls),str(src.parents[4]/'v2.6.5-dev.16/java/e/e/a/SocialActions265.java'),str(src/'SocialGlyph265.java'),*map(str,paths)],check=True)
        subprocess.run(['java','-cp',str(cls),'e.e.a.SocialSpec'],check=True)
if __name__=='__main__':main()
