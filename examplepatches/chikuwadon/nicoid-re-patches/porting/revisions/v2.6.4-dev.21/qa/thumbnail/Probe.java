package e.e.a;
import android.app.Activity;import android.graphics.*;import android.graphics.drawable.*;import android.os.*;import android.view.*;import android.widget.*;import android.view.animation.*;import com.sauzask.nicoid.NicoidVideoInfoFragment;import java.lang.ref.WeakReference;
public class Probe{
 static int count;
 static final String KEY="https://nicovideo.cdn.nimg.jp/thumbnails/1";
 static void ck(boolean b){count++;if(!b)throw new AssertionError("assert "+count);}
 static class Fixture{
  MultiTabs227.Host h=new MultiTabs227.Host();VideoTabInlineController248.Request r=new VideoTabInlineController248.Request();
  ListView list=new ListView();b0 adapter=new b0();x1 item=new x1();ViewGroup row=new ViewGroup();
  ImageView source=new ImageView(),dest=new ImageView();Bitmap pixels=new Bitmap();NicoidVideoInfoFragment f=new NicoidVideoInfoFragment();
  Fixture(){
   SharedThumbnail319.cancel(h);SystemClock.now=10;Looper.main=true;VideoTabInlineController248.owner=true;ExpressiveMotion264.enabled=true;
   h.body=list;TabRoutes228.foreground=new WeakReference<>(h.a);adapter.d=h.a;list.adapter=adapter;list.add(row);row.tag="sm1";row.add(source);source.id=dest.id=0x7f0801b2;
   item.put("videourl","sm1");item.put("thumbnail",KEY);adapter.b.add(item);source.tag="";dest.tag=KEY;
   source.d=dest.d=new BitmapDrawable(pixels);dest.w=250;dest.h=180;dest.x=80;dest.y=100;
   y0.i.clear();y0.f.clear();y0.i.put(KEY,source);y0.f.put(KEY,pixels);
   f.b0=h.a;f.i0.put("thumbImage",KEY);f.i0.put("videoId","sm1");
  }
  void capture(){SharedThumbnail319.capture(h,r);}
  void receive(){h.currentId="info";SharedThumbnail319.loaded(f,dest,((BitmapDrawable)dest.d).b,(String)dest.tag);}
 }

 static final String N="https://nicovideo.cdn.nimg.jp/thumbnails/";
 static Fixture variant(String src,String dst){
  Fixture f=new Fixture();f.source.tag="";f.dest.tag=dst;
  f.item.put("thumbnail",src);f.f.i0.put("thumbImage",dst);
  y0.i.clear(); y0.f.clear(); y0.i.put(src,f.source); y0.f.put(src,f.pixels);
  f.dest.d=new BitmapDrawable(new Bitmap());return f;
 }
 static void extra(){
  int before=count;String base=N+"1/1.000017",mid=base+".M";Transformation t=new Transformation();
  for(int i=0;i<2;i++){
   Fixture f=variant(i==0?base:mid,i==0?mid:base);Bitmap dest=((BitmapDrawable)f.dest.d).b;
   f.capture();f.receive();ck(f.dest.anim instanceof SharedThumbnail319);ck(f.dest.anim.getDuration()==110);
   ck(f.dest.anim.getTransformation(0,t)&&t.m.s==.975f&&t.m.x==0&&t.m.y==0);
   ck(((BitmapDrawable)f.dest.d).b==dest&&((BitmapDrawable)f.source.d).b!=dest);
   ck(f.dest.posts==1&&f.dest.queued!=null);ck(f.dest.anim.getTransformation(55,t)&&t.m.s>.975f&&t.m.s<1f);
   ck(!f.dest.anim.getTransformation(110,t)&&t.m.s==1&&t.m.x==0);ck(f.dest.listeners.isEmpty()&&f.dest.queued==null);
  }
  String[][] bad={{base,N+"1/1.18.M"},{base,N+"2/2.000017.M"},{base,mid+"?q=1"},{base,mid+"#t"},
   {N+"2/2",N+"2/2.M"},{N+"1/1.L",N+"1/1.L.M"},{N+"1/1/",N+"1/1/.M"},{N+"1/%31",N+"1/%31.M"},
   {N+"1/1.x",N+"1/1.x.M"},{N+"1/not1",N+"1/not1.M"},{N+"1/1.",N+"1/1..M"},{base,base+".L"},
   {base,base.replace("nicovideo.cdn.nimg.jp","nicovideo.cdn.nimg.jp.example")+".M"},
   {base,base.replace("https:", "http:")+".M"},{base,base.replace("https://", "https://e@")+".M"},{base,base}};
  for(String[] bk:bad){Fixture f=variant(bk[0],bk[1]);f.capture();f.receive();ck(f.dest.anim==null);}
  for(int i=0;i<13;i++){
   Fixture f=variant(base,mid);f.capture();Bitmap b=((BitmapDrawable)f.dest.d).b;
   switch(i){case 0:b.mutable=true;break;case 1:b.recycled=true;break;case 2:f.pixels.gen++;break;
    case 3:ExpressiveMotion264.enabled=false;break;case 4:f.h.a.window.p.flags=8192;break;case 5:f.h.generation++;break;
    case 6:f.adapter.b.set(0,new x1());break;case 7:f.item.put("thumbnail",base+".new");break;
    case 8:f.dest.allowedPost=false;break;case 9:f.f.i0.put("videoId","sm9");break;case 10:y0.i.clear();break;
    case 11:f.row.tag="sm1x";break;case 12:SystemClock.now=811;break;}
    f.receive();ck(f.dest.anim==null&&f.dest.listeners.isEmpty()&&f.dest.queued==null);
  }
  Fixture f=new Fixture();f.capture();Activity original=f.f.b0;f.f.b0=new Activity();f.receive();
  ck(f.dest.anim==null);f.f.b0=original;f.receive();ck(f.dest.anim!=null);
  f=new Fixture();f.capture();String k=(String)f.dest.tag;f.dest.tag=k+".bad";f.receive();ck(f.dest.anim==null);
  f.dest.tag=k;f.receive();ck(f.dest.anim!=null);
  // A previous host's capture should not consume the foreground user's pending request.
  f=new Fixture();f.capture();MultiTabs227.Host old=new MultiTabs227.Host();SharedThumbnail319.capture(old,f.r);
  f.receive();ck(f.dest.anim!=null);
  f=new Fixture();f.capture();f.receive();Animation replaced=f.dest.anim,fresh=new Animation();Runnable expiry=f.dest.queued;
  f.dest.anim=fresh;expiry.run();ck(f.dest.anim==fresh&&f.dest.listeners.isEmpty()&&f.dest.queued==null);
  ck(!replaced.getTransformation(10,t)&&t.m.s==1f);expiry.run();ck(f.dest.anim==fresh);
  f=variant(base,mid);f.capture();f.receive();((BitmapDrawable)f.dest.d).b.gen++;
  ck(!f.dest.anim.getTransformation(50,t)&&t.m.s==1f&&f.dest.queued==null);
  f=variant(base,mid);f.capture();f.receive();f.dest.detach();
  ck(f.dest.anim==null&&f.dest.listeners.isEmpty()&&f.dest.queued==null);
  f=new Fixture();f.capture();f.receive();f.dest.queued.run();
  ck(f.dest.anim==null&&f.dest.listeners.isEmpty()&&f.dest.queued==null);
  System.out.println("dev21 extra checks="+(count-before));
 }
 public static void main(String[] args){
  Fixture f=new Fixture();f.capture();f.receive();ck(f.dest.anim instanceof SharedThumbnail319);Transformation a=new Transformation();ck(f.dest.anim.getTransformation(0,a));ck(a.m.s==.9f&&a.m.x==-8&&a.m.y==-8);ck(f.dest.anim.getTransformation(70,a));ck(a.m.s>.9&&a.m.s<1);ck(!f.dest.anim.getTransformation(140,a));ck(a.m.s==1&&a.m.x==0&&f.dest.listeners.isEmpty());f.dest.anim=null;f.receive();ck(f.dest.anim==null);
  for(int i=0;i<20;i++){
   f=new Fixture();
   switch(i){case 0:f.r.page=0;break;case 1:f.r.full=true;break;case 2:f.r.create=false;break;case 3:f.r.selectionOnly=true;break;case 4:f.source.tag=KEY;break;case 5:f.source.d=new BitmapDrawable(new Bitmap());break;case 6:f.pixels.mutable=true;break;case 7:f.pixels.recycled=true;break;case 8:f.source.full=false;break;case 9:y0.i.clear();break;case 10:y0.f.clear();break;case 11:f.row.tag="other";break;case 12:f.item.put("videourl","other");break;case 13:f.item.put("thumbnail",KEY+"?private=x");break;case 14:ExpressiveMotion264.enabled=false;break;case 15:f.h.a.window.p.flags=8192;break;case 16:f.h.a.alive=false;break;case 17:f.source.attached=false;break;case 18:Looper.main=false;break;case 19:f.source.anim=new Animation();break;}
   f.capture();f.receive();ck(f.dest.anim==null);
  }
  for(int i=0;i<20;i++){
   f=new Fixture();f.capture();
   switch(i){case 0:f.pixels.gen++;break;case 1:f.h.generation++;break;case 2:SystemClock.now=811;break;case 3:f.dest.d=new BitmapDrawable(new Bitmap());break;case 4:f.dest.tag=KEY+".M";break;case 5:f.f.i0.put("videoId","sm2");break;case 6:f.f.i0.put("thumbImage",KEY+".M");break;case 7:f.f.b0=new Activity();break;case 8:VideoTabInlineController248.owner=false;break;case 9:f.row.tag="other";break;case 10:f.source.d=new BitmapDrawable(new Bitmap());break;case 11:f.source.tag="newload";break;case 12:f.h.a.focus=false;break;case 13:f.h.a.window.p.flags=8192;break;case 14:f.dest.attached=false;break;case 15:SharedThumbnail319.cancel(f.h);break;case 16:ExpressiveMotion264.enabled=false;break;case 17:f.dest.anim=new Animation();break;case 18:f.item.put("thumbnail",KEY+"changed");break;case 19:f.adapter.b.set(0,new x1());break;}
   Animation prev=f.dest.anim;f.receive();ck(f.dest.anim==prev);
  }
  for(int i=0;i<7;i++){
   f=new Fixture();f.capture();f.receive();ck(f.dest.anim!=null);a=new Transformation();ck(f.dest.anim.getTransformation(60,a));
   switch(i){case 0:f.h.currentId="other";break;case 1:f.h.generation++;break;case 2:f.dest.d=new BitmapDrawable(new Bitmap());break;case 3:f.dest.tag="changed";break;case 4:f.h.a.window.p.flags=8192;break;case 5:ExpressiveMotion264.enabled=false;break;case 6:f.dest.detach();break;}
   if(f.dest.anim!=null)ck(!f.dest.anim.getTransformation(90,a)&&a.m.s==1&&a.m.x==0);else ck(i==6);
   ck(f.dest.listeners.isEmpty());
  }
  System.out.println("dev20 retained checks="+count); extra(); System.out.println("Actual shared-thumbnail helper host checks="+count);
 }
}
