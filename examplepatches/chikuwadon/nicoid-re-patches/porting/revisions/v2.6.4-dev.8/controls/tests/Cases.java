package e.e.a;
import java.lang.reflect.*; import java.util.*;
import android.view.*; import android.view.animation.*; import android.widget.*;
import android.graphics.*; import android.animation.ValueAnimator;
public class Cases {
 static int checks;static void ok(boolean x){checks++;if(!x)throw new AssertionError("failed #"+checks);}
 static void close(float a,float b){ok(Math.abs(a-b)<.001f);}
 public static void main(String[] args) throws Exception {
  boolean baseline=args[0].equals("baseline");
  Class<?> k=Class.forName("e.e.a.ReorderMotion98");Field f=k.getDeclaredField("sourceIndex"); f.setAccessible(true);
  Method scan=k.getDeclaredMethod("videoTarget",ListView.class,float.class);scan.setAccessible(true);
  Method original=k.getDeclaredMethod("videoTarget",int.class,int.class,float.class,float[].class);original.setAccessible(true);
  int hits=0,reference=0;Random r=new Random(703);
  for(int j=0;j<400;j++){ListView list=new ListView();list.first=r.nextInt(19);int n=r.nextInt(21);list.rows=new View[n];float[] mid=new float[n];int y=-r.nextInt(60);
   for(int i=0;i<n;i++){View v=list.rows[i]=new View(); v.top=y;v.h=r.nextInt(90)+1;mid[i]=y+v.h*.5f;y+=v.h+r.nextInt(4);}
   int src=r.nextInt(49)-1;f.setInt(null,src);
   float[] pos={-10000f,10000f,Float.NaN,0f,r.nextFloat()*y,n>0?mid[r.nextInt(n)]:10f,n>0?Math.nextUp(mid[0]):0f};
   for(float p:pos){int e=(Integer)original.invoke(null,src,list.first,p,mid);ok(e==(Integer)scan.invoke(null,list,p));reference+=n;hits++;}
   counter+=list.visits;
  }
  System.out.println(args[0]+" reorder: "+hits+" paired hits; visited "+counter+"/"+reference+" children");
  if(baseline)return;
  TextView t=new TextView();ListSignal264.changed(t,"zero");ok(t.writes==1&&t.starts==0);
  ListSignal264.changed(t,new String("zero"));ok(t.writes==1&&t.starts==0);
  ListSignal264.changed(t,"one");ok(t.writes==2&&t.starts==1&&t.a.ms==115&&!t.a.fill);
  ListSignal264.changed(t,"two");ok(t.writes==3&&t.starts==1);
  t.allow=false;ListSignal264.changed(t,"3");ok(t.a==null&&"3".contentEquals(t.text));t.allow=true;
  Animation foreign=new Animation();t.a=foreign;ListSignal264.changed(t,"4");ok(t.a==foreign);
  t.a=null;ExpressiveMotion264.scale=.5f;ListSignal264.reveal(t,.8f);ok(t.a.ms==58);t.a=null;ExpressiveMotion264.scale=0;ListSignal264.reveal(t,.8f);ok(t.a==null);ExpressiveMotion264.scale=1;
  View row=new View(); RowShift264.shift(row,0,40,true,150);RowShift264 one=(RowShift264)row.a;one.applyTransformation(.25f,new Transformation());
  RowShift264.shift(row,40,0,true,150);RowShift264 rev=(RowShift264)row.a;close(rev.x1,10);close(rev.x2,0);ok(rev.fill&&row.starts==2);
  RowShift264.shift(row,0,-23,false,0);RowShift264 snap=(RowShift264)row.a;close(snap.y1,-23);close(snap.y2,-23);ok(snap.ms==0);row.clearAnimation();ok(row.a==null);
  SearchSuggestions$CandidateAdapter ad=new SearchSuggestions$CandidateAdapter(null);
  List<String> mutable=new ArrayList<>(Arrays.asList("a","b"));ad.set(mutable);ok(ad.notifications==1);mutable.set(0,"x");ad.set(Arrays.asList("a","b"));ok(ad.notifications==1);ad.set(Arrays.asList("b","a"));ok(ad.notifications==2);ad.set(Collections.emptyList());ad.set(Collections.emptyList());ok(ad.notifications==3);
  ImageButton anchor=new ImageButton(); anchor.rotation=9;InfoSplitLayout265$Chevron g=new InfoSplitLayout265$Chevron(20,0);g.cb=anchor;anchor.icon=g;PopupWindow menu=new PopupWindow();menu.showing=true;
  Canvas c=new Canvas();g.draw(c);ok(c.side<c.mid);InfoSplitLayout265$Chevron.state(anchor,menu);ok(anchor.isActivated()&&anchor.rotation==9);ValueAnimator d=ValueAnimator.last;
  d.tick(.5f);g.draw(c);close(c.side,c.mid);InfoSplitLayout265$Chevron.state(anchor,null);ok(!anchor.isActivated()&&anchor.rotation==9);d.tick(1f);g.draw(c);ok(c.side<c.mid);
  anchor.allow=false;InfoSplitLayout265$Chevron.state(anchor,menu);g.draw(c);ok(c.side>c.mid&&!d.isStarted());
  anchor.allow=true;InfoSplitLayout265$Chevron.state(anchor,null);anchor.visible=false;d.tick(.2f);g.draw(c);ok(c.side<c.mid&&!d.isStarted());
  System.out.println("candidate: "+checks+" assertions incl. same-frame semantics, coalescing, scale, reversal, stale owner and detach");
 }
 static int counter;
}
