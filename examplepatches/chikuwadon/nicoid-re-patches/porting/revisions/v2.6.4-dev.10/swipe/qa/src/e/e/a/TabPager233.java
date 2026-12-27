package e.e.a;public class TabPager233{
 static java.util.WeakHashMap<android.app.Activity,Object> states=new java.util.WeakHashMap<>();
 static class Drag{android.view.View body,outgoing,neighbor;SavedTabs227.Tab origin,target,pos,neg;MultiTabs227.Host host;TabSwipe310 feedback310;float dx,releasePx310;boolean released;int neighborVisibility,stageCreated,clear;android.widget.FrameLayout stage;}
 static boolean binding(Drag d,SavedTabs227.Tab t){return true;}
 static SavedTabs227.Tab next(Drag d,int sign){return sign>0?d.pos:d.neg;}
 static void clearStage(Drag d){d.clear++;d.stage=null;}
 static void stage(Drag d){if(d.stage==null){d.stageCreated++;d.stage=new android.widget.FrameLayout();d.outgoing=new android.view.View();}}
 static void neighbor(Drag d,SavedTabs227.Tab t){d.target=t;if(t!=null&&d.neighbor==null)d.neighbor=new android.view.View();}
}
