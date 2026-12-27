package e.e.a;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import java.lang.reflect.Method;

public final class SwipeGlassProbe {
 static int checks;
 static void require(boolean b,String name){checks++;if(!b)throw new AssertionError(name);}
 static void call(Method m,Object... args)throws Exception{if(m!=null)m.invoke(null,args);}
 public static void main(String[] a)throws Exception {
   boolean candidate=a[0].equals("candidate");
   Method move=null,commit=null;
   try{move=SelectionSurface263.class.getDeclaredMethod("swipe",View.class,View.class);commit=SelectionSurface263.class.getDeclaredMethod("refresh",View.class);}
   catch(NoSuchMethodException expected){}
   require((move!=null)==candidate && (commit!=null)==candidate,"gesture hook presence");
   int baselineStale=0,afterStale=0,totalFrames=0;
   for(int hz:new int[]{60,90,120}){
     GlassFrameIndependent.Trial t=new GlassFrameIndependent.Trial("nicoid-video-tabs",true);
     FrameLayout stage=new FrameLayout();stage.tag="nicoid-media-overlay";stage.root=t.root;stage.w=t.list.w;stage.h=t.list.h;
     int before=PageGlass257.captures,startAlloc=Bitmap.allocations,requests=t.row.invalidations;
     for(int i=0;i<2*hz;i++){
       SystemClock.now+=Math.round(1000f/hz);
       PageGlass257.solid=0xff000000|(i+200)*1713; // represents new composed preview content
       for(int touch=0;touch<6;touch++)call(move,t.row,stage);
       t.draw();totalFrames++;
       boolean current=t.current()&&PageGlass257.lastSource==stage;
       if(!current){if(candidate)afterStale++;else baselineStale++;}
       if(candidate)require(current,"actual latest preview per gesture frame");
       for(int j=0;j<2;j++)t.draw(); // clean repeated traversal
     }
     if(candidate){
       require(PageGlass257.captures-before==2*hz,"once per dirty traversal");
       require(t.row.invalidations-requests==2*hz,"coalesced dirty requests");
       require(Bitmap.allocations==startAlloc,"unchanged buffer dimensions reuse");
       ListView next=new ListView();next.root=t.root;next.w=t.list.w;next.h=t.list.h;
       t.row.setTag(0x7e026345,next);
       call(move,t.row,null);call(commit,t.row);t.draw();
       require(PageGlass257.lastSource==next,"commit switches source immediately");
       int captures=PageGlass257.captures;
       for(int i=0;i<8;i++){call(move,t.row,null);t.draw();}
       require(PageGlass257.captures==captures,"empty clear should not recapture");
       stage.root=new View(); call(move,t.row,stage);t.draw();
       require(PageGlass257.captures==captures,"other-window preview rejected");
       stage.root=t.root;stage.tag="unrecognized";call(move,t.row,stage);t.draw();
       require(PageGlass257.captures==captures,"unauthorized source rejected");
       stage.tag="nicoid-media-overlay";stage.allowed=false;call(move,t.row,stage);t.draw();
       require(PageGlass257.captures==captures,"secure preview rejected");
       stage.allowed=true;UiDialogs.tree=false;call(move,t.row,stage);t.draw();
       require(PageGlass257.captures==captures,"unsafe surface/WebView tree rejected");
       UiDialogs.tree=true;call(move,t.row,stage);t.draw();
       require(PageGlass257.lastSource==stage,"valid reentry");
       stage.shown=false;t.draw();require(PageGlass257.lastSource==next,"detached preview fallback");
       UiDialogs.pref=false;call(move,t.row,stage);t.draw();captures=PageGlass257.captures;
       for(int i=0;i<10;i++){call(move,t.row,stage);t.draw();}
       require(PageGlass257.captures==captures,"Glass OFF does not sample");
       UiDialogs.pref=true;stage.shown=true;call(commit,t.row);t.draw();
     }
   }
   if(candidate)require(afterStale==0,"no stale under direct projected gesture");
   else require(baselineStale==totalFrames,"old listener-only stale path reproduced");
   System.out.printf("%s synthetic frames=%d stale=%d checks=%d%n",a[0],totalFrames,candidate?afterStale:baselineStale,checks);
 }
}
