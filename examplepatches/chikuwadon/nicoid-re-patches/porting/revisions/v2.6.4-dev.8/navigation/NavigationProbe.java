package e.e.a;
import android.view.*;import android.widget.*;import android.animation.*;import android.view.animation.*;import android.provider.Settings;
public final class NavigationProbe {
 static final int K=0x7e026478;static int tests;
 static void check(boolean b,String msg){tests++;if(!b)throw new AssertionError(msg);}
 static NavigationEntrance264 owner(ListView v){return (NavigationEntrance264)v.getTag(K);}
 static ValueAnimator open(ListView v,boolean axis,int ms){NavigationEntrance264.list(v,ms,axis);v.observer.draw();return owner(v)==null?null:owner(v).animator;}
 public static void main(String[]args){
 for(int sdk:new int[]{25,26,28,30,32,33,35})for(int dir=0;dir<=1;dir++)for(float scale:new float[]{0,.5f,1,2}){
  android.os.Build.VERSION.SDK_INT=sdk;Settings.Global.scale=scale;ListView v=new ListView();v.dir=dir;
  ValueAnimator a=open(v,true,(int)(160*scale));
  if(sdk<26||scale==0){check(a==null&&v.x==0&&v.alpha==1&&v.hooks.isEmpty(),"disabled");continue;}
  check(a!=null&&a.duration==160&&v.alpha>.85&&v.alpha<1,"8+ public API and single scaling");
  check(dir==1?v.x==-12:v.x==12,"start direction");
  float prev=v.alpha;for(int i=0;i<=12;i++){a.at(i/12f);check(v.alpha>=prev&&v.alpha<=1&&Math.abs(v.x)<=12,"motion bounds");prev=v.alpha;}
  a.end();check(owner(v)==null&&v.hooks.isEmpty()&&v.observer.obs.isEmpty()&&v.x==0&&v.alpha==1,"end restores");
 }
 android.os.Build.VERSION.SDK_INT=33;Settings.Global.scale=1;
 ListView v=new ListView();v.attached=false;NavigationEntrance264.list(v,160,true);
 check(owner(v)!=null&&v.observer.obs.isEmpty(),"pre-attach pending");
 NavigationEntrance264.list(v,160,true);check(v.hooks.size()==1,"coalesce before attach");
 v.attach();check(v.observer.obs.size()==1,"one predraw");v.detach();
 check(owner(v)==null&&v.hooks.isEmpty()&&v.observer.obs.isEmpty(),"detach-before-first-frame");
 v=new ListView();ValueAnimator a=open(v,true,160);a.at(.25f);v.detach();check(v.x==0&&v.alpha==1&&a.canceled,"cancel on detach");
 v=new ListView();a=open(v,false,160);check(v.x==0&&v.alpha<1,"browse opacity only");v.x=2;v.alpha=.6f;a.at(.5f);
 check(owner(v)==null&&v.x==2&&v.alpha==.6f,"foreign props not reset");
 v=new ListView();a=open(v,true,160);v.x=3;a.at(.5f);check(v.x==3&&v.alpha==1,"foreign axis preserved");
 v=new ListView();a=open(v,true,160);ExpressiveMotion264.off=true;a.at(.5f);check(owner(v)==null&&v.x==0&&v.alpha==1,"system off while running");ExpressiveMotion264.off=false;
 for(int i=0;i<9;i++){v=new ListView();v.transientState=i==0;v.shown=i!=1;v.w=i==2?0:480;
  if(i==3)v.animation=new Animation();if(i==4)v.alpha=.7f;if(i==5)v.x=3;
  UiDialogs.glass=UiDialogs.sample=i==6;ExpressiveMotion264.save=i==7;Settings.Global.fail=i==8;
  check(open(v,true,160)==null&&owner(v)==null&&v.hooks.isEmpty(),"skip "+i);
 }
 UiDialogs.glass=UiDialogs.sample=ExpressiveMotion264.save=Settings.Global.fail=false;
 ViewGroup bar=new ViewGroup();TextView t=new TextView(), busy=new TextView(), hidden=new TextView();
 busy.animation=new Animation();hidden.vis=8;View other=new View();bar.children.add(t);bar.children.add(busy);bar.children.add(hidden);bar.children.add(other);
 t.alpha=.4f;bar.x=3;bar.alpha=.7f;NavigationEntrance264.controls(bar);
 check(t.animation instanceof AlphaAnimation&&t.animation.duration==150&&!t.animation.fill&&t.alpha==.4f,"child draw-only; preserve real opacity");
 check(bar.animation==null&&bar.alpha==.7f&&bar.x==3&&!(busy.animation instanceof AlphaAnimation)&&hidden.animation==null&&other.animation==null,"container, busy, invisible, non-text untouched");
 Animation orig=t.animation;NavigationEntrance264.controls(bar);check(t.animation==orig,"no concurrent effects");
 t.animation=null;ExpressiveMotion264.save=true;NavigationEntrance264.controls(bar);check(t.animation==null,"power-save controls off");ExpressiveMotion264.save=false;
 for(int i=0;i<9;i++)bar.children.add(new TextView());NavigationEntrance264.controls(bar);check(t.animation==null,"no unbounded tree walk");
 LocalPlaylists.Page page=new LocalPlaylists.Page();page.root=new LinearLayout();page.catalog98=new CatalogReorder98();
 ScrollView sc=new ScrollView();page.catalog98.scroll=sc;sc.parent=page.root;page.videoList=new ListView();page.videoList.parent=page.root;
 for(boolean forward:new boolean[]{true,false})for(int rtl=0;rtl<2;rtl++)for(boolean detail:new boolean[]{true,false}){
   page.folder=detail?"folder":null;View target=detail?page.videoList:sc;target.dir=rtl;
   NavigationEntrance264.playlist(page,!forward);target.observer.draw();NavigationEntrance264 o=(NavigationEntrance264)target.getTag(K);
   check(o!=null&&o.animator.duration==160,"bound correct destination");
   check(target.x==(rtl==0?1:-1)*(forward?1:-1)*12,"playlist real direction");
   o.animator.end();check(target.x==0&&target.alpha==1&&target.hooks.isEmpty(),"playlist cleanup");
 }
 sc.parent=new ViewGroup();NavigationEntrance264.playlist(page,true);check(sc.hooks.isEmpty(),"foreign hierarchy skipped");
 sc.parent=page.root;Settings.Global.transition=0;NavigationEntrance264.playlist(page,true);check(sc.hooks.isEmpty(),"transition disabled");
 System.out.println("NavigationEntrance264 effective DEX: "+tests+" checks passed; host View/animator doubles, not ART or frames.");
 }}
