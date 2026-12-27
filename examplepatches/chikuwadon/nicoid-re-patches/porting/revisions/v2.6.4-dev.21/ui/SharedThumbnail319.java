package e.e.a;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.Transformation;
import android.widget.ImageView;
import android.widget.ListView;
import com.sauzask.nicoid.NicoidVideoInfoFragment;
import java.lang.ref.WeakReference;

/** No image transfer or photo capture. Only the actual receiving thumbnail gets a bounded transform. */
public final class SharedThumbnail319 extends Animation implements View.OnAttachStateChangeListener, Runnable {
    private static final int THUMB = 0x7f0801b2;
    private static SharedThumbnail319 pending;
    private final WeakReference<MultiTabs227.Host> host;
    private final WeakReference<ImageView> source;
    private final WeakReference<View> row;
    private WeakReference<Bitmap> bitmap;
    private final WeakReference<Object> data;
    private final WeakReference<b0> adapterAtCapture;
    private final int sourceIndex;
    private int pixels;
    private final int generation;
    private String key;
    private final String id;
    private final long created;
    private final int sx,sy,sw,sh;
    private WeakReference<ImageView> target;
    private String targetTab;
    private float scale,dx,dy;
    private boolean retired;

    private SharedThumbnail319(MultiTabs227.Host h, ImageView image, View r, Bitmap b,
                               Object item,b0 adapter,int position, String k, String videoId, Rect bounds, int g) {
        host = new WeakReference<>(h); source=new WeakReference<>(image); row=new WeakReference<>(r);
        bitmap=new WeakReference<>(b); data=new WeakReference<>(item); adapterAtCapture=new WeakReference<>(adapter); sourceIndex=position; pixels=b.getGenerationId(); key=k; id=videoId;
        sx=bounds.centerX(); sy=bounds.centerY(); sw=bounds.width(); sh=bounds.height(); generation=g;
        created=SystemClock.uptimeMillis();
    }
    private static Bitmap actual(ImageView image) {
        Drawable d=image.getDrawable();
        return d instanceof BitmapDrawable?((BitmapDrawable)d).getBitmap():null;
    }
    private static boolean safeKey(String k) {
        if(k==null || k.length()>512)return false;
        Uri u=Uri.parse(k); String h=u.getHost();
        return "https".equals(u.getScheme()) && u.getUserInfo()==null && u.getPort()==-1
                && ("nicovideo.cdn.nimg.jp".equals(h)||"tn.smilevideo.jp".equals(h))
                && u.getQuery()==null && u.getFragment()==null && u.getPath()!=null;
    }
    // Listing and middle are separate responses, NOT interchangeable bitmaps. Only the
    // already-drawn receiver may settle (no cross-fading or translating the old image).
    private static boolean middlePair(String a,String b,String id) {
        final String prefix="https://nicovideo.cdn.nimg.jp/thumbnails/";
        if(a==null||b==null||id==null||!a.startsWith(prefix)||!b.startsWith(prefix)
            || !safeKey(b)||id.length()<3||id.length()>18)return false;
        int from=2;
        if(!(id.startsWith("sm")||id.startsWith("so")||id.startsWith("nm")))return false;
        for(int n=from;n<id.length();n++){char c=id.charAt(n);if(c<'0'||c>'9')return false;}
        String shortest=a.length()<b.length()?a:b, longest=a.length()<b.length()?b:a;
        if(longest.length()!=shortest.length()+2||!longest.startsWith(shortest)||!longest.endsWith(".M"))return false;
        int pos=prefix.length(),count=id.length()-from;
        if(shortest.length()<=pos+count+1 || !shortest.regionMatches(pos,id,from,count)
            || shortest.charAt(pos+count)!='/')return false;
        // No nested paths, other size qualifiers, percent escapes, dot-segments,
        // version changes or other assets. The CDN's numeric revision is kept verbatim.
        int body=pos+count+1;
        if(shortest.length()<body+count || !shortest.regionMatches(body,id,from,count))return false;
        int tail=body+count;
        if(tail==shortest.length())return true;
        if(shortest.charAt(tail++)!='.'||tail==shortest.length())return false;
        for(;tail<shortest.length();tail++){char c=shortest.charAt(tail);if(c<'0'||c>'9')return false;}
        return true;
    }
    private static boolean allowed(Activity a) {
        return a!=null && !a.isFinishing() && !a.isDestroyed()
            && TabRoutes228.foreground.get()==a
            && (a.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE)==0;
    }
    private static Rect bounds(View v) {
        Rect r=new Rect();
        if(!v.isAttachedToWindow() || !v.isShown() || !v.getGlobalVisibleRect(r)
            || r.width()!=v.getWidth() || r.height()!=v.getHeight() || r.width()<=0 || r.height()<=0)return null;
        return r;
    }
    static void cancel(MultiTabs227.Host h) {
        if(pending!=null&&pending.host.get()==h)pending=null;
    }
    static void capture(MultiTabs227.Host h, VideoTabInlineController248.Request r) {
        if(Looper.myLooper()!=Looper.getMainLooper()||h==null)return;
        try {
            if(!allowed(h.a))return;
            pending=null;
            if(r==null || !r.create || r.selectionOnly || r.page!=1 || r.full
                    || h.body==null || !allowed(h.a)|| !h.body.isShown()
                    || !ExpressiveMotion264.startEnabled(h.body))return;
            // Walk the current body's hierarchy only, never another window or cached page.
            int[] budget={80};
            ListView list=find(h.body,budget);
            if(list==null || budget[0]<0 || !(list.getAdapter() instanceof b0))return;
            b0 adapter=(b0)list.getAdapter();
            if(adapter.d!=h.a||adapter.b==null)return;
            int first=list.getFirstVisiblePosition();
            for(int i=0;i<list.getChildCount() && i<40;i++){
                View row=list.getChildAt(i);int index=first+i;
                if(row==null||!r.id.equals(row.getTag())||index<0||index>=adapter.b.size())continue;
                Object item=adapter.b.get(index);
                if(!(item instanceof x1))continue;
                Object raw=((x1)item).a("videourl"), k=((x1)item).a("thumbnail");
                if(!(k instanceof String)||!(raw instanceof String)
                    || !r.id.equals(VideoRows191.listRowVideoId256((String)raw))||!safeKey((String)k))continue;
                View candidate=row.findViewById(THUMB);
                if(!(candidate instanceof ImageView))continue;
                ImageView image=(ImageView)candidate;
                Bitmap b=actual(image);
                // Native loader clears the URI tag at completion. Its receipt map and
                // exact bitmap-cache entry must both still identify the visible bound item.
                if(!"".equals(image.getTag())||y0.i.get(k)!=image||b==null||b.isMutable()||b.isRecycled()
                    ||y0.f.a(k)!=b)continue;
                Rect rect=bounds(image);
                if(rect==null||image.getAnimation()!=null&&!image.getAnimation().hasEnded())continue;
                if(pending!=null){pending=null;return;} // two indistinguishable visible rows
                pending=new SharedThumbnail319(h,image,row,b,item,adapter,index,(String)k,r.id,rect,r.generation);
            }
        } catch(RuntimeException|LinkageError ignored) {pending=null;}
    }
    private static ListView find(View root,int[] budget){
        if(--budget[0]<0 || !root.isShown())return null;
        if(root instanceof ListView)return (ListView)root;
        if(!(root instanceof ViewGroup))return null;
        ViewGroup g=(ViewGroup)root;
        ListView found=null;
        for(int i=0;i<g.getChildCount()&&budget[0]>=0;i++){
            ListView child=find(g.getChildAt(i),budget);
            if(child!=null){if(found!=null){budget[0]=-1;return null;}found=child;}
        }
        return found;
    }
    public static void loaded(NicoidVideoInfoFragment f, ImageView image, Bitmap displayed, String loadKey) {
        // Invoked after the native handler wrote these pixels, not on network completion.
        if(Looper.myLooper()!=Looper.getMainLooper())return;
        SharedThumbnail319 t=pending;
        if(t==null || f==null || image==null || image.getId()!=THUMB)return;
        try{
            MultiTabs227.Host h=t.host.get();
            if(h==null || h.generation!=t.generation || SystemClock.uptimeMillis()-t.created>800L){pending=null;return;}
            if(h.a!=f.b0 || f.i0==null || loadKey==null || !loadKey.equals(image.getTag())
                || !loadKey.equals(f.i0.getString("thumbImage")) || !t.id.equals(f.i0.getString("videoId")))return;
            if(!VideoTabInlineController248.thumbnailOwner319(h.a,f,t.id,t.generation,image))return;
            pending=null; // one use, even if a subsequent condition rejects the motion
            ImageView src=t.source.get(); View row=t.row.get(); Bitmap b=t.bitmap.get();
            Object item=t.data.get(); b0 adapter=t.adapterAtCapture.get();
            boolean exact=t.key.equals(loadKey) && displayed==b;
            boolean middle=!exact && middlePair(t.key,loadKey,t.id);
            if(src==null||row==null||b==null||item==null||adapter==null||adapter.b==null
                || t.sourceIndex>=adapter.b.size()||adapter.b.get(t.sourceIndex)!=item||b.isRecycled()||b.isMutable()
                || t.pixels!=b.getGenerationId() || (!exact&&!middle) || actual(src)!=b
                || displayed==null||displayed.isMutable()||displayed.isRecycled()||actual(image)!=displayed
                || y0.f.a(t.key)!=b
                || y0.i.get(t.key)!=src || row.findViewById(THUMB)!=src || !"".equals(src.getTag())||!t.id.equals(row.getTag())
                || !(item instanceof x1)||!t.key.equals(((x1)item).a("thumbnail"))
                || !t.id.equals(VideoRows191.listRowVideoId256((String)((x1)item).a("videourl")))||!allowed(h.a)
                || !h.a.hasWindowFocus() || !ExpressiveMotion264.startEnabled(image)
                || image.getAnimation()!=null&&!image.getAnimation().hasEnded())return;
            Rect dest=bounds(image);
            if(dest==null)return;
            // Never show source content in a new overlay or start before the receiver
            // has rendered. Put a small, bounded shared-image motion on its own pixels.
            float d=image.getResources().getDisplayMetrics().density,limit=8*d;
            t.scale=Math.max(.90f,Math.min(1f,Math.min((float)t.sw/dest.width(),(float)t.sh/dest.height())));
            t.dx=Math.max(-limit,Math.min(limit,t.sx-dest.centerX()));
            t.dy=Math.max(-limit,Math.min(limit,t.sy-dest.centerY()));
            if(middle){
                // A different rendition did NOT move from that row. The receiving
                // image settles in place, never shows old pixels, never shifts layout.
                t.dx=t.dy=0f; t.scale=.975f;
                t.bitmap=new WeakReference<>(displayed); t.pixels=displayed.getGenerationId(); t.key=loadKey;
            }
            t.target=new WeakReference<>(image); t.targetTab=h.currentId;
            if(t.scale==1f && t.dx==0f && t.dy==0f)return;
            t.setDuration(ExpressiveMotion264.duration(image,middle?110:140));t.setInterpolator(ExpressiveMotion264.fastSpatial());
            t.setFillAfter(false);t.setFillEnabled(false);
            image.addOnAttachStateChangeListener(t);
            // Android does not guarantee an end event when another animation replaces us.
            // A single owner-bound expiry also releases the listener on a stationary view.
            if(!image.postDelayed(t,t.getDuration()+48L)){t.retire(image);return;}
            image.startAnimation(t);
        }catch(RuntimeException|LinkageError ignored){t.retire(null);}
    }
    private void retire(ImageView image){
        if(retired)return;
        retired=true;
        if(image==null&&target!=null)image=target.get();
        if(image!=null){image.removeOnAttachStateChangeListener(this);image.removeCallbacks(this);}
        cancel();
    }
    @Override public void run(){
        ImageView image=target==null?null:target.get();
        retire(image);
        if(image!=null&&image.getAnimation()==this)image.clearAnimation();
    }
    @Override public boolean getTransformation(long at, Transformation transform){
        ImageView image=target==null?null:target.get();
        MultiTabs227.Host h=host.get(); Bitmap b=bitmap.get();
        if(retired||image==null||image.getAnimation()!=this||h==null||h.generation!=generation||targetTab==null||!targetTab.equals(h.currentId)
            ||!allowed(h.a)||!h.a.hasWindowFocus()||!image.isAttachedToWindow()||!image.isShown()
            ||!ExpressiveMotion264.enabled(image)||b==null||b.isRecycled()||pixels!=b.getGenerationId()
            ||!key.equals(image.getTag())||actual(image)!=b){
            transform.clear();retire(image);return false;
        }
        boolean more=super.getTransformation(at,transform);
        if(!more){transform.clear();retire(image);}
        return more;
    }
    @Override protected void applyTransformation(float progress,Transformation t){
        ImageView image=target.get();if(image==null)return;
        float remain=Math.max(0f,Math.min(1f,1f-progress));
        float s=1f-(1f-scale)*remain;
        t.getMatrix().setScale(s,s,image.getWidth()*.5f,image.getHeight()*.5f);
        t.getMatrix().postTranslate(dx*remain,dy*remain);
    }
    @Override public void onViewAttachedToWindow(View v){}
    @Override public void onViewDetachedFromWindow(View v){
        retire((ImageView)v);
        if(v.getAnimation()==this)v.clearAnimation();
    }
}
