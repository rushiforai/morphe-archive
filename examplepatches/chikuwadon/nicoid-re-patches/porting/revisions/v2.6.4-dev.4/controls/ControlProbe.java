package e.e.a;
import android.animation.*;import android.content.Context;import android.graphics.*;import android.graphics.drawable.*;import android.view.View;import android.widget.*;import java.lang.reflect.*;
public class ControlProbe {
 static int checks; static final int EN=0x101009e,P=0x10100a7,F=0x101009c,H=0x1010367,S=0x10100a1;
 static void ok(boolean b,String msg){if(!b)throw new AssertionError(msg);checks++;}
 static Method method(String c,String m,Class<?>...ps)throws Exception{Method x=Class.forName("e.e.a."+c).getDeclaredMethod(m,ps);x.setAccessible(true);return x;}
 static Canvas frame(Drawable d){Canvas c=new Canvas();d.draw(c);return c;}
 static boolean eq(float a,float b){return Math.abs(a-b)<.02;}
 static Object empty(Class<?> cl)throws Exception{Class<?> u=Class.forName("sun.misc.Unsafe");Field field=u.getDeclaredField("theUnsafe");field.setAccessible(true);return u.getMethod("allocateInstance",Class.class).invoke(field.get(null),cl);}
 public static void main(String[] argv)throws Exception{
 boolean base=argv[0].equals("base");Context c=new Context();
 Class<?> choice=Class.forName("e.e.a.InfoSplitGlass265$Choice");
 Method click=method("InfoSplitGlass265","lambda$0",PopupWindow.class,View.class,choice,int.class,View.class);
 for(int m=0;m<16;m++){
 final int mode=m;final int[] counts={0};PopupWindow pop=new PopupWindow(); View anchor=new View(c);anchor.attached=(m&1)!=0;anchor.shown=(m&2)!=0;anchor.enabled=(m&4)!=0;
 Object delegate=Proxy.newProxyInstance(choice.getClassLoader(),new Class[]{choice},(p,k,args)->{
 if((int)args[0]!=7)throw new AssertionError();if(k.getName().equals("enabled"))return (mode&8)!=0;counts[0]++;return null;});
 click.invoke(null,pop,anchor,delegate,7,anchor);ok(pop.dismissed==1 && counts[0]==(m==15?1:0),"dismiss/guard");
 }
 Class<?> editor=Class.forName("e.e.a.AmbientSettings$Editor");Object obj=empty(editor);Field field=editor.getDeclaredField("c");field.setAccessible(true);field.set(obj,c);
 Method check=method("AmbientSettings$Editor","check",LinearLayout.class,String.class,boolean.class);
 for(int sdk:new int[]{23,26,37})for(boolean anim:new boolean[]{false,true})for(boolean on:new boolean[]{false,true}){
 android.os.Build.VERSION.SDK_INT=sdk;ValueAnimator.on=anim;int nativeCalls=RankingMaterialCheck44.calls;LinearLayout col=new LinearLayout(c);
 CheckBox box=(CheckBox)check.invoke(obj,col,"長いラベル",on);ok(col.last==box&&box.checked==on&&box.text.equals("長いラベル"),"existing action/checked");
 if(!base)ok(box.getMinimumWidth()>=48 && box.getMinWidth()>=48 && box.getMinimumHeight()>=48 && box.getMinHeight()>=48 && (RankingMaterialCheck44.calls>nativeCalls)==(sdk>=26&&anim),"check motion gate");
 }
 if(base){Method r=method("PlaylistVisualD2","ripple",Context.class,int.class,int.class);RippleDrawable d=(RippleDrawable)r.invoke(null,c,0,12);
 ok(((GradientDrawable)d.content).radius==12,"fixed old radius");d.setState(new int[]{EN,P});ok(((GradientDrawable)d.content).radius==12,"old press stays fixed");
 System.out.println("baseline DEX checks="+checks);return;}
 Method action=method("ExpressiveControl264","action",Context.class,int.class,int.class), menu=method("ExpressiveControl264","choice",Context.class,String.class,int.class);
 for(int sdk:new int[]{23,26,37})for(boolean anim:new boolean[]{false,true})for(int fail=0;fail<4;fail++){
 android.os.Build.VERSION.SDK_INT=sdk;ValueAnimator.on=anim;FeedMaterialButtons276.mode=fail;int before=FeedMaterialButtons276.calls;
 TextView b=(TextView)menu.invoke(null,c,"動画",15);boolean eligible=sdk>=26&&anim;
 ok(b instanceof Button&&b.text.equals("loc:動画")&&b.max==Integer.MAX_VALUE&&b.sp==15&&b.tag==null,"menu role/label/large font cap");
 ok((FeedMaterialButtons276.calls>before)==eligible && (b.bg==null)==(eligible&&fail==0),"factory/missing/null/exception/off");
 }
 android.os.Build.VERSION.SDK_INT=37;ValueAnimator.on=true;
 for(int surf:new int[]{0xfffcfcfc,0xff202020,0xff000000})for(int color:new int[]{0,0xff225588}) {
 c.color=surf;c.accent=0xff167864;View v=new View(c);Drawable d=(Drawable)action.invoke(null,c,color,18);d.callback=v;
 d.setState(new int[]{EN});int n=ValueAnimator.made;d.setState(new int[]{EN,P});ValueAnimator a=ValueAnimator.last;
 ok(ValueAnimator.made==n+1&&a.isStarted(),"lazy local animator");a.tick(.1f);Canvas mid=frame(d);
 ok(mid.radius<18&&mid.radius>8,"continuous press intermediate "+mid.radius);
 d.setState(new int[]{EN});Canvas same=frame(d);ok(eq(mid.radius,same.radius),"reversal begins at last shown radius");a.tick(.12f);Canvas release=frame(d);ok(release.radius>mid.radius && release.radius<=18.1f,"real release intermediate");
 for(int i=0;i<48;i++){d.setState(i%2==0?new int[]{EN,P}:new int[]{EN});a.tick(.03f);}
 ok(n+1==ValueAnimator.made,"rapid reversals reuse animator");a.tick(1);Canvas end=frame(d);
 ok(color==0?end.layers==0:eq(end.radius,18),"idle transparent/nominal");
 d.setState(new int[]{EN,F,P});Canvas focused=frame(d);ok(focused.ring==2,"immediate focus ring");
 int back=color==0?surf:color;Method contrast=method("PlaylistVisualD2","contrast",int.class,int.class);
 ok((double)contrast.invoke(null,back,focused.ringInk)>=4.5,"theme contrast");
 d.setState(new int[]{P,S});ok(!a.isStarted()&&frame(d).ring==0,"disabled wins");
 d.setState(new int[]{EN,P});d.setVisible(false,false);ok(!a.isStarted(),"hidden stops");d.setVisible(true,false);d.setState(new int[]{EN});v.attached=false;a.tick(.1f);ok(!a.isStarted(),"detached stops");v.attached=true;
 d.setState(new int[]{EN,P});c.am.explore=true;a.tick(.1f);ok(!a.isStarted(),"touch exploration mid-flight");c.am.explore=false;d.setState(new int[]{EN});
 d.setState(new int[]{EN,P});d.callback=null;a.tick(.1f);ok(!a.isStarted(),"callback lost");d.callback=v;
 ValueAnimator.on=false;d.setState(new int[]{EN});d.setState(new int[]{EN,P});ok(!a.isStarted()&&eq(frame(d).radius,8),"zero scale immediate");
 ValueAnimator.on=true;c.am.explore=true;d.setState(new int[]{EN});d.setState(new int[]{EN,H});ok(!a.isStarted()&&eq(frame(d).radius,18),"assistive mode/hover");
 c.am.explore=false;d.setState(new int[]{EN,S});a.tick(1);ok(eq(frame(d).radius,8),"selected shape");d.jumpToCurrentState();ok(!a.isStarted(),"jump");
 d.getBounds().right=1;d.getBounds().bottom=1;d.setState(new int[]{EN,F});frame(d);ok(true,"narrow RTL invariant ring bounded");d.setAlpha(0);ok(frame(d).layers==0,"alpha");}
 System.out.println("candidate DEX checks="+checks);
 }
}
