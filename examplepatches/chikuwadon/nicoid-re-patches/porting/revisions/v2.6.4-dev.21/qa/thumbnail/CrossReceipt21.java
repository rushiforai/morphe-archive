package e.e.a;
import android.graphics.*;import android.graphics.drawable.*;import android.view.*;import android.view.animation.*;import android.widget.*;import com.sauzask.nicoid.NicoidVideoInfoFragment;import java.util.*;
public class CrossReceipt21{
 static int checks;static void ck(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
 static void load(NicoidVideoInfoFragment f, ImageView view, Bitmap bitmap,String key)throws Exception{
  Class<?> c=Class.forName("com.sauzask.nicoid.NicoidVideoInfoFragment$k"); Object r=c.getConstructor(NicoidVideoInfoFragment.class,Bitmap.class,ImageView.class).newInstance(f,bitmap,view);
  c.getField("imageKey319").set(r,key);((Runnable)r).run();
 }
 public static void main(String[] args)throws Exception{
  String u="https://nicovideo.cdn.nimg.jp/thumbnails/1/1.77"; Random rand=new Random(321);
  for(int i=0;i<300;i++){
   String s=(i%2==0?u:u+".M"),d=(i%2==0?u+".M":u);Probe.Fixture f=Probe.variant(s,d);
   Bitmap wanted=((BitmapDrawable)f.dest.d).getBitmap(); f.capture(); f.h.currentId="info";
   String[] keys={s,d+"q",d+"?expired",d};
   List<String> order=Arrays.asList(keys);Collections.shuffle(order,rand);
   Bitmap old=new Bitmap();f.dest.setImageBitmap(old);f.dest.visibility=4;
   boolean got=false;Animation owned=null;
   for(String k:order){
    boolean valid=k.equals(d);
    load(f.f,f.dest,valid?wanted:new Bitmap(),k);
    got=got||valid;
    ck(((BitmapDrawable)f.dest.d).getBitmap()==(got?wanted:old),"stale native pixel overwrite "+i);
    ck(f.dest.visibility==(got?0:4),"stale visibility"); ck((f.dest.anim!=null)==got,"wrong motion owner");
    if(valid)owned=f.dest.anim; else if(got)ck(f.dest.anim==owned,"new motion replaced by stale");
   }
   ck(owned!=null&&owned.getDuration()==110,"actual native receiver-only motion");
   Transformation transform=new Transformation();
   ck(owned.getTransformation(0,transform)&&transform.m.x==0&&transform.m.y==0&&transform.m.s==.975f,"nonshared in place");
   f.dest.detach(); ck(f.dest.anim==null&&f.dest.queued==null,"detach must retire");
  }
  System.out.println("actual native callback + helper independent shuffled sequences=300, assertions="+checks);
 }
}
