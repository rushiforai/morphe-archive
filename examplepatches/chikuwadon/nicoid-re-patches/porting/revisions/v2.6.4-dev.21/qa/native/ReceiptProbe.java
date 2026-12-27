package e.e.a;
import android.app.Activity;import android.graphics.*;import android.graphics.drawable.*;import android.os.*;import android.view.*;import android.widget.*;import android.view.animation.*;import com.sauzask.nicoid.NicoidVideoInfoFragment;import java.lang.ref.WeakReference;import java.lang.reflect.*;
public class ReceiptProbe {
 static int count,hits;static String key="https://nicovideo.cdn.nimg.jp/thumbnails/918",id="sm918";
 static void ck(boolean b,String n){count++;if(!b)throw new AssertionError(n);}
 static void fill(Object cache,Object k,Object v)throws Exception{cache.getClass().getMethod("a",Object.class,Object.class).invoke(cache,k,v);}
 static void callback(String cls,Class<?>[] types,Object...args)throws Exception{
   Class<?> c=Class.forName(cls);Object r=c.getConstructor(types).newInstance(args);((Runnable)r).run();
 }
 static void receive(NicoidVideoInfoFragment f,ImageView image,Bitmap bitmap,String loadingKey)throws Exception{
   Class<?> c=Class.forName("com.sauzask.nicoid.NicoidVideoInfoFragment$k");
   Object r=c.getConstructor(NicoidVideoInfoFragment.class,Bitmap.class,ImageView.class).newInstance(f,bitmap,image);
   c.getField("imageKey319").set(r,loadingKey);((Runnable)r).run();
 }
 static class Trace{
  MultiTabs227.Host h=new MultiTabs227.Host();VideoTabInlineController248.Request r=new VideoTabInlineController248.Request();
  ListView list=new ListView();b0 adapter=new b0();x1 item=new x1();ViewGroup row=new ViewGroup();
  ImageView source=new ImageView(),dest=new ImageView();Bitmap pixels=new Bitmap();NicoidVideoInfoFragment f=new NicoidVideoInfoFragment();
  Trace()throws Exception{
   SharedThumbnail319.cancel(h);SystemClock.now=10;Looper.main=true;VideoTabInlineController248.owner=true;ExpressiveMotion264.enabled=true;
   h.body=list;TabRoutes228.foreground=new WeakReference<>(h.a);adapter.d=h.a;list.adapter=adapter;list.add(row);row.tag=id;row.add(source);source.id=dest.id=0x7f0801b2;
   r.id=id;item.put("videourl",id);item.put("thumbnail",key);adapter.b.add(item);source.tag=dest.tag=key;dest.w=250;dest.h=180;
   y0.i.clear();
   // Real old LRU and eviction class, not a synthetic map.
   y0.f=new y0.a(200);
   fill(y0.f,key,pixels);
   callback("e.e.a.y0$d",new Class<?>[]{y0.class,Bitmap.class,ImageView.class,String.class},new y0(),pixels,source,key);
   ck(y0.i.get(key)==source&&"".equals(source.tag)&&((BitmapDrawable)source.d).getBitmap()==pixels,"native completed receipt");
   f.b0=h.a;f.i0.put("thumbImage",key);f.i0.put("videoId",id);
   ck(y0.f.a(key)==pixels,"exact native LRU get identity");
  }
  void capture(){SharedThumbnail319.capture(h,r);}
  void load(Bitmap b,String loadKey)throws Exception{h.currentId="info";receive(f,dest,b,loadKey);ck(((BitmapDrawable)dest.d).getBitmap()==b&&dest.visibility==0,"old actual handler labels/pixels preserved");}
 }
 public static void main(String[] args)throws Exception{

  boolean fixed=args.length>0&&"fixed".equals(args[0]);
  // Actual native "$k.run" must not paint an old Hero into a rebound view.
  for(int i=0;i<6;i++){
   Trace t=new Trace();t.capture();Bitmap old=t.pixels, live=new Bitmap();
   t.dest.setImageBitmap(live);t.dest.visibility=4;
   String bound=(i==0?key+".M":i==1?null:i==2?"":i==3?key:i==4?key+".M":"legacy");
   t.dest.tag=bound;
   String captured=i==5?null:key; if(i==4)t.dest.id=0x7f080010;
   receive(t.f,t.dest,old,captured);
   boolean stale=i<=2;
   boolean accept=!stale||!fixed;
   ck(((BitmapDrawable)t.dest.d).getBitmap()==(accept?old:live),"native delayed key, pixels "+i);
   ck(t.dest.visibility==(accept?0:4),"native delayed key, visibility "+i);
   if(stale&&i==0){receive(t.f,t.dest,live,bound);ck(((BitmapDrawable)t.dest.d).getBitmap()==live&&t.dest.visibility==0,"legitimate completion after stale");}
  }
  // Independent stale-key completions in all six orders; only the final bind C may paint.
  int[][] orders={{0,1,2},{0,2,1},{1,0,2},{1,2,0},{2,0,1},{2,1,0}};
  for(int[] order:orders){
   Trace t=new Trace();Bitmap[] values={new Bitmap(),new Bitmap(),new Bitmap()};
   t.dest.tag=key+"/2";
   for(int idx:order)receive(t.f,t.dest,values[idx],key+"/"+idx);
   ck(((BitmapDrawable)t.dest.d).getBitmap()==values[fixed?2:order[2]],"final holder key retained");
  }

  if(args.length>1&&"integrated".equals(args[1])){
    // A stale Activity (even the same video id) must neither animate nor consume this owner's ticket.
    Trace t=new Trace();t.capture();NicoidVideoInfoFragment other=new NicoidVideoInfoFragment();other.b0=new Activity();other.i0.put("thumbImage",key);other.i0.put("videoId",id);
    ImageView old=new ImageView();old.id=0x7f0801b2;old.tag=key;
    receive(other,old,t.pixels,key);ck(old.anim==null,"foreign handler never animated");
    t.load(t.pixels,key);ck(t.dest.anim instanceof SharedThumbnail319,"real handler preserved owner ticket");
    ck(t.dest.queued!=null&&t.dest.expiry>0&&t.dest.expiry<=200,"bounded cleanup");
    Animation replacement=new Animation();t.dest.anim=replacement;
    t.dest.queued.run();ck(t.dest.anim==replacement&&t.dest.listeners.isEmpty()&&t.dest.queued==null,"cleanup cannot clear replacement");
    // Stale notification from this fragment with its old URL must never bind pixels OR consume the current token.
    t=new Trace();t.capture(); receive(t.f,t.dest,new Bitmap(),key+"?stale");ck(t.dest.d==null&&t.dest.anim==null,"stale ignored");
    t.load(t.pixels,key);ck(t.dest.anim instanceof SharedThumbnail319,"rebound correct receipt animates");t.dest.detach();
    ck(t.dest.anim==null&&t.dest.listeners.isEmpty()&&t.dest.queued==null,"detached clears cleanup");
  }
  System.out.println("Actual native stale-key protection: "+(fixed?"fixed":"baseline reproduced")+"; index/URL, blank, null, unkeyed, avatar, all delivery orders; "+count+" assertions.");
  for(int i=0;i<20;i++){
   Trace t=new Trace();t.capture();Bitmap b=(Bitmap)y0.f.a(key);String k=key;
   switch(i){
    case 1: t.f.i0.put("thumbImage",key+".M");t.dest.tag=key+".M";k=key+".M";break;
    case 2: t.f.i0.put("videoId","sm919");break;
    case 3: t.h.generation++;break;
    case 4: SystemClock.now=811;break;
    case 5: t.pixels.gen++;break;
    case 6: t.source.tag=key;break;
    case 7: b=new Bitmap();break;
    case 8: fill(y0.f,key,new Bitmap());break;
    case 9: t.source.id=0;break;
    case 10:t.dest.id=0;break;
    case 11:t.dest.full=false;break;
    case 12:t.dest.anim=new Animation();break;
    case 13:t.f.b0=new Activity();break;
    case 14:VideoTabInlineController248.owner=false;break;
    case 15:SharedThumbnail319.cancel(t.h);break;
    case 16:t.adapter.b.set(0,new x1());break;
    case 17:t.dest.w=0;break;
    case 18:t.source.d=new BitmapDrawable(new Bitmap());break;
    case 19:t.dest.tag=key+"?x=old";break;
   }
   Animation old=t.dest.anim;
   if(i==19 && fixed){Bitmap original=new Bitmap(); t.dest.setImageBitmap(original);t.dest.visibility=4;receive(t.f,t.dest,b,k);ck(((BitmapDrawable)t.dest.d).getBitmap()==original&&t.dest.visibility==4,"nonmatching URL not painted");}
   else t.load(b,k);
   boolean animated=t.dest.anim instanceof SharedThumbnail319;
   ck(animated==(i==0),"motion receipt case "+i);if(animated)hits++;
   if(i==12)ck(t.dest.anim==old,"existing animation ownership");
   if(animated){
    t.dest.anim=null;t.load(b,k);ck(t.dest.anim==null,"consumed at most once");
   }
  }
  System.out.println("Actual previous LRU and completion + new native completion host checks="+count+" positive="+hits);
 }
}
