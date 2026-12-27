package e.e.a;
import java.lang.reflect.Method;
class MoveTester {
 public static void main(String... args)throws Exception{
   Method[] ms={Class.forName("e.e.a.MoveOld").getDeclaredMethod("move",TabPager233.Drag.class,float.class),Class.forName("e.e.a.MoveNew").getDeclaredMethod("move",TabPager233.Drag.class,float.class)};
   int[][] paths=new int[2][2];int checks=0;
   for(int k=0;k<2;k++)for(int sp=-1;sp<=1;sp++)for(int dp=-1;dp<=1;dp++)for(int direction:new int[]{-1,1})for(int policy=0;policy<3;policy++){
     ExpressiveMotion264.on=policy!=1;android.preference.PreferenceManager.swipe=policy!=2;
     TabPager233.Drag d=new TabPager233.Drag();d.host=TabPreviewQA9.host;d.host.a=new android.app.Activity();d.body=new android.view.View();d.body.width=320;
     d.origin=SwipeTester.t("s",sp);d.pos=SwipeTester.t("p",dp);d.neg=SwipeTester.t("n",dp);
     boolean animated=policy==0&&(k==1||sp==-1&&dp==-1);
     for(int i:new int[]{96,160,240,-180,-60}){
       int dx=i*direction; ms[k].invoke(null,d,(float)dx);checks++;
       if(d.dx!=dx||d.target!=(dx<0?d.pos:d.neg))throw new AssertionError("target/distance");
       if(animated){
         if(d.stageCreated!=1||d.stage==null||d.outgoing.x!=dx||d.neighbor.x!=dx+(dx<0?320:-320))throw new AssertionError("offset after reversal "+k+" "+dp+" "+sp);
       }else if(d.stageCreated!=0||d.neighborVisibility!=2)throw new AssertionError("disabled!");
     }
     if(policy==0)paths[k][animated?1:0]++;
   }
   System.out.println("Production move() replay "+checks+" drag/direction/reversal/policy samples. Old animated/direct "+paths[0][1]+"/"+paths[0][0]+", new "+paths[1][1]+"/"+paths[1][0]+" (9 ordered pairs x 2 directions); stage/selection/Glass callbacks doubled, no renderer.");
 }
}
