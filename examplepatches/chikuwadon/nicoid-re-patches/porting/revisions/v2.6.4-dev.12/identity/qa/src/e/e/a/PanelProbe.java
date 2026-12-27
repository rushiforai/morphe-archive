package e.e.a;
import android.app.Activity;
import android.os.IBinder;
import android.view.*;
import android.widget.*;
public class PanelProbe {
    int n;
    void check(boolean ok,String s){n++;if(!ok)throw new AssertionError(s);}
    static final class Host {
        Activity owner=new Activity();FrameLayout root=new FrameLayout(owner), content=new FrameLayout(owner);
        FrameLayout source=new FrameLayout(owner);View chrome=new View(owner),tabs=new View(owner),mini=new View(owner);
        IBinder token=new IBinder(){};
        Host(){
            owner.root=root;owner.toolbar=chrome;
            root.token=token;root.x=10;root.y=30;root.w=480;root.h=900;
            root.addView(content,0,new ViewGroup.LayoutParams(480,900));
            content.addView(source,0,new ViewGroup.LayoutParams(480,900));
            content.addView(tabs,1,new ViewGroup.LayoutParams(480,60));
            root.addView(mini,1,new ViewGroup.LayoutParams(100,80));
            source.x=10;source.y=30;tabs.y=30+840;chrome.x=10;chrome.y=30;chrome.w=480;chrome.h=90;chrome.token=token;
            source.a11y=2;
        }
        InfoPending312 show(String title){
            return (InfoPending312)InfoPending312.show(owner,source,tabs,title,"sm1");
        }
    }
    FrameLayout.LayoutParams lp(InfoPending312 p){return (FrameLayout.LayoutParams)p.getLayoutParams();}
    void verify(){
        for(boolean top:new boolean[]{true,false})
          for(boolean toolbarTop:new boolean[]{true,false})
            for(int trans:new int[]{-40,0,40}){
                Host h=new Host();
                h.tabs.y=h.root.y+(top?90:840);h.chrome.y=h.root.y+(toolbarTop?0:750);h.tabs.translationY=trans;
                InfoPending312 p=h.show("known");
                check(p!=null,"mount");
                check(h.root.indexOfChild(p)==1&&h.root.indexOfChild(h.mini)==2,"mini preserved");
                check(h.source.parent==h.content && h.source.visibilityChanges==0,"source untouched");
                check(h.source.a11y==4,"source hidden solely from accessibility");
                check(p.visible312()&&p.text.contains("known")&&p.text.contains("Loading video information"),"honest pending state");
                check((p.background>>>24)==255&&(p.background&0xffffff)==0x222324&&p.color==0xffdddddd,"theme");
                check(p.onTouchEvent(new MotionEvent())&&!p.focusable,"noninteractive but shields taps");
                FrameLayout.LayoutParams layout=lp(p);
                int tt=h.tabs.y-h.root.y+Math.min(0,trans);
                int tb=h.tabs.y-h.root.y+Math.max(0,trans)+h.tabs.h;
                int ct=h.chrome.y-h.root.y,cb=ct+h.chrome.h;
                check(layout.topMargin>=tb||layout.topMargin+layout.height<=tt,"tab bounds and resting");
                check(layout.topMargin>=cb||layout.topMargin+layout.height<=ct,"toolbar bounds");
                check(layout.width==480&&layout.height>0,"viewport");
                p.release();p.release();
                check(h.root.children.size()==2&&h.source.a11y==2&&!p.visible312(),"restore exactly once");
                check(h.source.layout.isEmpty()&&h.root.layout.isEmpty()&&h.source.attach.isEmpty()&&h.tabs.layout.isEmpty()&&h.chrome.layout.isEmpty(),"listeners released");
            }
        Host h=new Host();
        h.tabs.visibility=8;h.chrome.visibility=8;
        InfoPending312 p=h.show("");
        check(p.text.contains("sm1")&&lp(p).height==900,"id fallback, full body");
        h.source.w=300;h.source.x=120;h.source.change();
        check(lp(p).leftMargin==110&&lp(p).width==300,"viewport geometry follow");
        h.source.detached();
        check(!p.visible312()&&h.source.a11y==2&&p.parent==null,"anchor detach");
        h=new Host();p=h.show("a");h.source.a11y=1;p.release();
        check(h.source.a11y==1,"no overwrite changed accessibility owner");
        h=new Host();h.owner.finishing=true;check(h.show("a")==null&&h.source.a11y==2,"finishing");
        h=new Host();h.owner.destroyed=true;check(h.show("a")==null,"destroyed");
        h=new Host();h.source.w=0;check(h.show("a")==null&&h.source.a11y==2,"zero geometry");
        h=new Host();h.source.parent=null;check(h.show("a")==null&&h.source.a11y==2,"foreign root");
        h=new Host();h.source.attached=false;check(h.show("a")==null,"detached source");
        h=new Host();h.root.failAdd=true;check(h.show("a")==null&&h.source.a11y==2&&h.root.layout.isEmpty(),"attachment failure cleanup");
        h=new Host();h.root.failRemove=true;p=h.show("a");p.release();
        check(p.visibility==8&&!p.visible312()&&h.source.a11y==2,"remove exception fallback hides");
        h=new Host();p=h.show("a");h.source.w=0;h.source.change();
        check(!p.visible312()&&p.parent==null&&h.source.a11y==2,"invalid viewport hides");
        h=new Host();h.tabs.token=new IBinder(){};p=h.show("a");
        check(lp(p).topMargin+lp(p).height==900,"foreign-window chrome ignored");p.release();
        h=new Host();String longTitle=new String(new char[200]).replace('\0','x');p=h.show(longTitle);
        check(p.text.length()<200&&p.text.contains("Loading video information"),"bounded title");
        p.release();
        System.out.println("Pending viewport actual DEX: "+n+" assertions; geometry, attach/detach, accessibility, failure, chrome and mini z-order (host doubles)");
    }
    public static void main(String[] args){new PanelProbe().verify();}
}
