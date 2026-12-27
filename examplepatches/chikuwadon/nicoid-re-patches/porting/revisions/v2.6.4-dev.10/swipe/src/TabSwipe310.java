package e.e.a;

import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;
import java.util.Objects;

/** One gesture's visual ownership. Never retains the Activity past release, drives a Fragment or draws player pixels. */
final class TabSwipe310 {
    private final View body;
    private float initialX,lastX;
    private boolean moving;
    private LinearLayout strip;
    private View fromLine,toLine;
    private SavedTabs227.Tab toTab;
    private GradientDrawable marker;
    private float originalAlpha;
    private final Rect from=new Rect(),to=new Rect();

    private TabSwipe310(TabPager233.Drag d) { body=d.body; }
    static boolean video(SavedTabs227.Tab t){return t!=null && "video".equals(t.screen);}
    static VideoTabHistory248.Entry route(SavedTabs227.Tab t){
        return video(t)&&t.videoHistory248!=null?t.videoHistory248.current():null;
    }
    static boolean sameRoute(VideoTabHistory248.Entry a,VideoTabHistory248.Entry b){
        return a==null?b==null:b!=null&&a.page==b.page&&Objects.equals(a.videoId,b.videoId);
    }
    static boolean info(SavedTabs227.Tab t){VideoTabHistory248.Entry e=route(t);return e!=null&&e.page==1;}
    static String label(SavedTabs227.Tab t){
        if(t==null)return "";
        VideoTabHistory248.Entry e=route(t);
        // Only actual route metadata; never use another tab's artwork/frame or pretend it is playing.
        if(e!=null && e.title!=null && !e.title.isEmpty())return e.title;
        if(t.label!=null && !t.label.isEmpty())return t.label;
        return e==null?"":e.videoId;
    }
    static boolean canLive(TabPager233.Drag d){
        return video(d.origin)&&d.body!=null && d.body.isShown()&&d.body.isAttachedToWindow()&&
               d.body.getWidth()>0&&d.body.getHeight()>0&&d.body==VideoTabInlineController248.swipeBody(d.host.a);
    }
    static void begin(TabPager233.Drag d,boolean live){
        TabSwipe310 s=new TabSwipe310(d);
        d.feedback310=s;
        if(live){s.initialX=s.lastX=s.body.getTranslationX();s.moving=true;}
    }
    static void beforeSelect(TabPager233.Drag d){
        TabSwipe310 s=d.feedback310;
        if(s!=null)s.resetBody();
    }
    private void resetBody(){
        // Another animation/owner may already have taken the property.
        if(moving && body.getTranslationX()==lastX)body.setTranslationX(initialX);
        moving=false;
    }
    static void end(TabPager233.Drag d){
        TabSwipe310 s=d.feedback310;d.feedback310=null;
        if(s!=null){s.resetBody();s.clearMarker();}
    }
    private void clearMarker(){
        if(strip!=null && marker!=null)strip.getOverlay().remove(marker);
        if(fromLine!=null && fromLine.getAlpha()==0f)fromLine.setAlpha(originalAlpha);
        strip=null;marker=null;fromLine=toLine=null;toTab=null;
    }
    static void frame(TabPager233.Drag d,float shift){
        TabSwipe310 s=d.feedback310;
        if(s==null)return;
        if(s.moving){s.lastX=s.initialX+shift;s.body.setTranslationX(s.lastX);}
        LinearLayout strip=d.host.strip;
        if(s.strip!=strip || s.toTab!=d.target){
            s.clearMarker();s.toTab=d.target;s.strip=strip;
            if(strip!=null && strip.isShown() && d.target!=null){
                View a=strip.findViewWithTag(d.origin.id),b=strip.findViewWithTag(d.target.id);
                if(a!=null && b!=null){
                    a=a.findViewWithTag("tab-underline");b=b.findViewWithTag("tab-underline");
                    if(a!=null&&b!=null&&a.getWidth()>0&&b.getWidth()>0&&a.getHeight()>0&&b.getHeight()>0){
                        s.fromLine=a;s.toLine=b;s.originalAlpha=a.getAlpha();
                        a.getDrawingRect(s.from);strip.offsetDescendantRectToMyCoords(a,s.from);
                        b.getDrawingRect(s.to);strip.offsetDescendantRectToMyCoords(b,s.to);
                        int inset=Math.round(6*strip.getResources().getDisplayMetrics().density);
                        s.from.inset(Math.min(inset,s.from.width()/3),0);s.to.inset(Math.min(inset,s.to.width()/3),0);
                        s.marker=new GradientDrawable();s.marker.setColor(UiDialogs.accent(strip.getContext()));
                        s.marker.setCornerRadius(s.from.height()/2f);
                        strip.getOverlay().add(s.marker);a.setAlpha(0f);
                    }
                }
            }
        }
        if(s.marker!=null){
            float p=Math.min(1f,Math.abs(shift)/Math.max(1,d.body.getWidth()));
            s.marker.setBounds(mix(s.from.left,s.to.left,p),mix(s.from.top,s.to.top,p),
                               mix(s.from.right,s.to.right,p),mix(s.from.bottom,s.to.bottom,p));
        }
    }
    private static int mix(int a,int b,float t){return a+Math.round((b-a)*t);}
    static long settle(TabPager233.Drag d,float end){
        float delta=end-d.dx,velocity=d.releasePx310;
        float host=180f*Math.abs(delta)/Math.max(1,d.body.getWidth());
        if(velocity*delta>0f)host=Math.min(host,1000f*Math.abs(delta/velocity));
        return Math.min(220,Math.max(90,Math.round(host)));
    }
}
