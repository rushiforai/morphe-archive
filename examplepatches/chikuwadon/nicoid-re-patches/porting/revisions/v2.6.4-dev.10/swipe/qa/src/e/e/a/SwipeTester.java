package e.e.a;
import android.view.*;import android.widget.*;import android.graphics.*;
class SwipeTester {
 static int n;
 static void ok(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 static SavedTabs227.Tab t(String id,int page){SavedTabs227.Tab t=TabPreviewQA9.tab(id);t.label=id;if(page>=0){t.screen="video";t.videoHistory248=new VideoTabHistory248();t.videoHistory248.e=new VideoTabHistory248.Entry(page);t.videoHistory248.e.videoId="sm7";t.videoHistory248.e.title="Actual content";}return t;}
 static View line(LinearLayout strip,String id,int x){ViewGroup g=new ViewGroup();g.tag=id;strip.children.add(g);View l=new View();l.width=100;l.height=4;l.x=x;l.tag="tab-underline";g.children.add(l);return l;}
 public static void main(String[] args){
 TabPreviewQA9.main(args);
 for(int page=-1;page<=1;page++)for(int other=-1;other<=1;other++){
 TabPreviewQA9.fresh();MultiTabs227.Host h=TabPreviewQA9.host;h.strip=new LinearLayout();View a=line(h.strip,"a",0),b=line(h.strip,"b",100),c=line(h.strip,"c",200);
 SavedTabs227.Tab src=t("b",page),left=t("a",other),right=t("c",other);h.currentId=src.id;
 TabPager233.Drag d=new TabPager233.Drag();h.body=d.body=new View();d.body.width=100;d.body.x=9;VideoTabInlineController248.owner=d.body;d.host=h;d.origin=src;d.target=right;
 ok(TabSwipe310.canLive(d)==(page>=0));TabSwipe310.begin(d,page>=0);for(int i=0;i<=100;i++){TabSwipe310.frame(d,-i);ok(Math.abs(d.body.x-(page>=0?9-i:9))<.001f);ok(h.strip.overlay.active.left==106+i);}ok(h.strip.overlay.adds==1);
 d.target=left;TabSwipe310.frame(d,25);ok(h.strip.overlay.active.left==81);ok(b.getAlpha()==0&&h.strip.overlay.adds==2&&h.strip.overlay.removes==1);
 d.dx=30;d.releasePx310=0;ok(TabSwipe310.settle(d,100)==126);d.releasePx310=2400;ok(TabSwipe310.settle(d,100)==90);d.releasePx310=-2400;ok(TabSwipe310.settle(d,100)==126);
 TabSwipe310.beforeSelect(d);ok(d.body.x==9);TabSwipe310.end(d);ok(b.getAlpha()==1&&h.strip.overlay.active==null&&d.feedback310==null);
 TabSwipe310.begin(d,true);TabSwipe310.frame(d,25);d.body.x=71;TabSwipe310.end(d);ok(d.body.x==71);
 }
 TabPreviewQA9.fresh();MultiTabs227.Host h=TabPreviewQA9.host;SavedTabs227.Tab info=t("i",1);h.currentId=info.id;LinearLayout v=new LinearLayout();int count=TabFrame220.captures;
 TabPreview309.rememberInfo(h,info,v);ok(TabFrame220.captures==count+1);ok(TabPreviewQA9.get(info)!=null);VideoTabHistory248.Entry p=new VideoTabHistory248.Entry(0);p.videoId="sm7";info.videoHistory248.e=p;ok(TabPreviewQA9.get(info)==null);TabPreview309.rememberInfo(h,info,v);ok(TabFrame220.captures==count+1);
 info.videoHistory248.e=new VideoTabHistory248.Entry(1);info.videoHistory248.e.videoId="sm8";TabPreview309.rememberInfo(h,info,v);info.videoHistory248.e=new VideoTabHistory248.Entry(1);info.videoHistory248.e.videoId="sm9";ok(TabPreviewQA9.get(info)==null);
 count=TabFrame220.captures;for(View bad:new View[]{new SurfaceView(),new TextureView(),new android.webkit.WebView()}){ViewGroup g=new ViewGroup();g.shown=false;g.children.add(bad);v.children.add(g);TabPreview309.rememberInfo(h,info,v);ok(TabFrame220.captures==count);ok(TabPreviewQA9.get(info)==null);v.children.clear();}
 h.a.w.a.flags=8192;TabPreview309.rememberInfo(h,info,v);ok(TabFrame220.captures==count);h.a.w.a.flags=0;
 TabPreview309.rememberInfo(h,info,v);ok(TabPreviewQA9.get(info)!=null);TabPreview309.destroy(h);ok(TabPreviewQA9.get(info)==null);
 System.out.println("Swipe/indicator/ownership/route/security actual-DEX checks="+n);
 }
}
