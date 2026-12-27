package e.e.a;
import android.os.SystemClock;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ListView;
import java.util.ArrayList;
import java.util.Arrays;

public final class GlassFrameIndependent {
 static int checks, failures;
 static void require(boolean ok,String why){checks++;if(!ok){failures++;if(failures<20)System.out.println("FAIL "+why);}}
 static class Row extends View {
   static class Pending{Runnable r;long due;Pending(Runnable r,long t){this.r=r;due=t;}}
   ArrayList<Pending> queue=new ArrayList<>();
   int invalidations,posts;boolean attached=true;
   public boolean isAttachedToWindow(){return attached;}
   public boolean postDelayed(Runnable r,long d){posts++;queue.add(new Pending(r,SystemClock.now+d));return true;}
   public boolean removeCallbacks(Runnable r){return queue.removeIf(p->p.r==r);}
   public void postInvalidateDelayed(long d){postDelayed(()->invalidate(),d);}
   public void invalidate(){invalidations++;}
   void dispatch(){for(int i=0;i<queue.size();){Pending p=queue.get(i);if(p.due<=SystemClock.now){queue.remove(i);p.r.run();}else i++;}}
 }
 static class List extends ListView {
   boolean attached=true;
   public boolean isAttachedToWindow(){return attached;}
 }
 static class Trial {
   Row row=new Row();List list=new List();View root=new View();Canvas canvas=new Canvas();Drawable base=new Drawable();
   SelectionSurface263 surface;
   Trial(String tag,boolean bottom){
     SystemClock.now=1000;PageGlass257.captures=0;PageGlass257.lastSource=null;PageGlass257.solidEnabled=true;PageGlass257.solid=0xffa07633;
     UiDialogs.allow=UiDialogs.pref=UiDialogs.tree=true;
     row.tag=tag;row.root=list.root=root;root.child=list;
     list.w=row.w=1080;list.h=720;list.x=row.x=0;list.y=0;row.y=bottom?624:0;row.h=96;
     row.setTag(0x7e026345,list);
     surface=(SelectionSurface263)SelectionSurface263.wrap(row,base);row.bg=surface;
     surface.getBounds().set(0,0,row.w,row.h);
     surface.draw(canvas);
     require(PageGlass257.captures==1,"initial sample");
     require(canvas.w<=144&&canvas.h<=48,"bounded sample");
   }
   void draw(){surface.draw(canvas);}
   boolean current(){
     if(canvas.sampled==null)return false;
     int rgb=PageGlass257.solid&0xffffff;
     for(int c:canvas.sampled)if((c&0xffffff)!=rgb)return false;
     return true;
   }
   void event(boolean layout){if(layout)surface.onGlobalLayout();else surface.onScrollChanged();}
 }
 static int color(int frame){return 0xff000000|((frame*67&255)<<16)|((frame*29+42&255)<<8)|(frame*97+16&255);}
 static void motion(String tag,boolean bottom,int hz,boolean base){
   Trial t=new Trial(tag,bottom);
   int frames=hz*2,stale=0,extra=0,maxInvalid=0;
   for(int i=1;i<=frames;i++){
     SystemClock.now=1000+(1000L*i+hz/2)/hz;
     int before=PageGlass257.captures,requests=t.row.invalidations;
     // Simulate repeated observer notifications while one traversal is pending.
     PageGlass257.solid=color(i);
     for(int j=0;j<8;j++){t.event(false);t.event(j%2==0);}
     t.row.dispatch();
     t.draw();
     if(!t.current())stale++;
     for(int j=0;j<3;j++)t.draw(); // clean repeated draw must not repeatedly capture
     if(PageGlass257.captures-before>1)extra++;
     maxInvalid=Math.max(maxInvalid,t.row.invalidations-requests);
     if(!base){
       require(PageGlass257.captures==before+1,"one fresh sample at dirty frame "+hz);
       require(t.current(),"new pixel not stale "+hz);
       require(t.row.posts==0,"no delayed callback "+hz);
       require(t.row.invalidations-requests==1,"one invalidation per dirty frame "+hz);
     }
   }
   require(extra==0,"no repeated sample when clean");
   if(base)require(stale>frames/2,"baseline visible hold period reproduced");
   System.out.printf("%s %s %dhz frames=%d captures=%d stale=%d posts=%d maxInvalidationsPerFrame=%d%n",base?"baseline":"candidate",tag,hz,frames,PageGlass257.captures-1,stale,t.row.posts,maxInvalid);
   // When settled, time alone is not a reason to waste a new blur capture.
   int old=PageGlass257.captures;SystemClock.now+=5000;t.draw();t.draw();
   if(!base)require(PageGlass257.captures==old,"idle clean no sample");
 }
 static void safety(){
   Trial t=new Trial("nicoid-video-tabs",true);
   int n=PageGlass257.captures,draws=t.canvas.draws;
   t.list.shown=false;t.event(true);t.draw();
   require(PageGlass257.captures==n&&t.canvas.draws==draws,"hidden bound list does not repaint stale data");
   t.list.shown=true;t.event(true);t.draw();require(PageGlass257.captures==++n&&t.current(),"visible list restored");
   List swapped=new List();swapped.root=t.root;swapped.w=t.list.w;swapped.h=t.list.h;
   t.row.setTag(0x7e026345,swapped);t.event(true);t.draw();require(PageGlass257.captures==++n&&PageGlass257.lastSource==swapped,"bound source replaced");
   swapped.root=new View();t.event(true);draws=t.canvas.draws;t.draw();require(PageGlass257.captures==n&&t.canvas.draws==draws,"foreign root rejected");
   swapped.root=t.root;swapped.allowed=false;t.event(true);draws=t.canvas.draws;t.draw();require(PageGlass257.captures==n&&t.canvas.draws==draws,"secure bound source rejected");
   swapped.allowed=true;swapped.alpha=0f;t.event(true);draws=t.canvas.draws;t.draw();require(PageGlass257.captures==n&&t.canvas.draws==draws,"zero-alpha source rejected");
   swapped.alpha=1f;swapped.attached=false;t.event(true);draws=t.canvas.draws;t.draw();require(PageGlass257.captures==n&&t.canvas.draws==draws,"detached source rejected");
   swapped.attached=true;t.row.allowed=false;t.event(true);draws=t.canvas.draws;t.draw();require(PageGlass257.captures==n&&t.canvas.draws==draws,"secure host rejected");
   t.row.allowed=true;UiDialogs.allow=false;t.event(true);draws=t.canvas.draws;t.draw();require(PageGlass257.captures==n&&t.canvas.draws==draws,"low-power/API guard");
   UiDialogs.allow=true;UiDialogs.pref=false;t.event(true);t.draw();require(PageGlass257.captures==n&&t.row.tree.linked==0,"Glass OFF cancels work");
   UiDialogs.pref=true;t.draw();require(PageGlass257.captures==++n,"Glass reenabled");
   UiDialogs.tree=false;t.event(true);draws=t.canvas.draws;t.draw();require(PageGlass257.captures==n&&t.canvas.draws==draws,"unsafe subtree rejected");
   UiDialogs.tree=true;swapped.y=900;t.event(true);draws=t.canvas.draws;t.draw();require(PageGlass257.captures==n&&t.canvas.draws==draws,"nonintersecting source rejected");
   swapped.y=0;t.event(true);t.draw();require(PageGlass257.captures==++n,"bounds recovered");
   t.row.h=120;t.row.y=600;t.surface.getBounds().set(0,0,t.row.w,t.row.h);t.event(true);t.draw();require(PageGlass257.captures==++n&&t.canvas.h<=48,"resize recaptures under same cap");
   // Offset-only changes with the same clipped area and no scroll callback must still refresh.
   swapped.sy=2;PageGlass257.solid=0xff135ace;t.draw();require(PageGlass257.captures==++n&&t.current(),"offset-only refresh");
   int invalid=t.row.invalidations;t.row.shown=false;t.event(false);require(t.row.invalidations==invalid,"hidden row no invalidation");
   t.row.shown=true;t.row.bg=t.base;t.event(true);require(t.row.invalidations==invalid&&t.row.tree.linked==0,"replaced background no old invalidation");
   t.row.bg=t.surface;t.surface.onViewAttachedToWindow(t.row);t.draw();
   t.row.attached=false;t.surface.onViewDetachedFromWindow(t.row);require(t.row.tree.linked==0&&t.row.queue.isEmpty(),"detach removes observers/no pending");
 }
 public static void main(String[] args){
   boolean base=args.length>0&&args[0].equals("baseline");
   for(int hz:new int[]{60,90,120}){
     motion("nicoid-video-tabs",false,hz,base);
     motion("nicoid-video-tabs",true,hz,base);
     motion("selection-header",false,hz,base);
     // Footer's actual type handled by the previously retained fixture's BandProbe.
   }
   if(!base)safety();
   System.out.println("checks="+checks+" failures="+failures);
   if(failures!=0)throw new AssertionError("independent synchronization regression");
 }
}
