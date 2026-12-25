package e.e.a;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.ViewTreeObserver;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.os.Build;
import android.widget.LinearLayout;

// Keep the shared face (including its stroke, contrast and restoration tags).
// Sample the list through the same renderer as the playback control band.
final class SelectionSurface263 extends InsetDrawable implements ViewTreeObserver.OnScrollChangedListener,
        ViewTreeObserver.OnGlobalLayoutListener, View.OnAttachStateChangeListener {
    private final View row;
    private final RectF bounds = new RectF();
    private static final int HEADER = 0x7e026341;
    private static final int FOOTER = 0x7e026342;
    private static final int SOURCE = 0x7e026345;

    private SelectionSurface263(View row, Drawable face) {
        super(face, 0);
        this.row = row;
    }

    static Drawable wrap(View row, Drawable face) {
        Drawable previous=row.getBackground();
        if(previous instanceof SelectionSurface263)((SelectionSurface263)previous).stop();
        if ("selection-header".equals(row.getTag()) || "nicoid-video-tabs".equals(row.getTag()) || row instanceof SelectionFooter288)
            return new SelectionSurface263(row, face);
        return face;
    }

    private final Rect area=new Rect(),savedArea=new Rect(),visible=new Rect();
    private final int[] xy=new int[2],origin=new int[2],budget=new int[1];
    private final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
    private View src;
    private ViewTreeObserver observer;
    private Bitmap pixels;
    private Canvas tiny;
    private int[] first,second;
    private long last=-1000;
    private boolean dirty=true,resolve=true,ready;
    private static final long PERIOD=140;
    void stop(){
        if(observer!=null&&observer.isAlive()){observer.removeOnScrollChangedListener(this);observer.removeOnGlobalLayoutListener(this);}
        if(observer!=null)row.removeOnAttachStateChangeListener(this);
        observer=null;src=null;pixels=null;tiny=null;first=null;second=null;ready=false;dirty=resolve=true;
    }
    private void track(){
        if(observer!=null)return;
        ViewTreeObserver v=row.getViewTreeObserver();
        if(v.isAlive()){observer=v;v.addOnScrollChangedListener(this);v.addOnGlobalLayoutListener(this);row.addOnAttachStateChangeListener(this);}
    }
    public void onViewAttachedToWindow(View v){}
    public void onViewDetachedFromWindow(View v){stop();}
    private void change(boolean layout){
        if(row.getBackground()!=this){stop();return;}
        dirty=true;resolve|=layout;row.postInvalidateDelayed(Math.max(0,PERIOD-(SystemClock.uptimeMillis()-last)));
    }
    public void onGlobalLayout(){change(true);}
    public void onScrollChanged(){change(false);}
    private View source(){
        Object bound=row.getTag(SOURCE);
        if(bound instanceof View && bound!=row)return (View)bound;
        View body=row.getRootView().findViewById(0x7f0800dd);
        if(body==null)return null;
        // A playlist catalog uses a ScrollView instead of the native ListView.
        Object owner=row.getContext();
        if(owner instanceof android.app.Activity){
            LocalPlaylists.Page page=(LocalPlaylists.Page)LocalPlaylists.PAGES.get(owner);
            if(page!=null&&page.root!=null&&page.root.isShown()&&PlaylistGlassD4.under(page.root,body)){
                View p=page.folder==null&&page.catalog98!=null?page.catalog98.scroll:page.videoList;
                if(p!=null&&p.isShown()&&PlaylistGlassD4.under(p,page.root))return p;
            }
        }
        budget[0]=350;
        return UiDialogs.glassVisibleList25(body,0,budget,visible);
    }
    private boolean list(Canvas canvas){
        if(!canvas.isHardwareAccelerated()||!PageGlass257.allowed(row)
                ||!UiDialogs.glassPref27(row.getContext(),"nicoid_glass_main_bars")
                ||!UiDialogs.glassMaySample24(row.getContext())){if(observer!=null)stop();return false;}
        track();
        if(resolve||src==null||!src.isShown()||!src.isAttachedToWindow()){
            View next=source(); if(src!=next){src=next;ready=false;dirty=true;}
            resolve=false;
        }
        if(src==null||src==row||src.getRootView()!=row.getRootView()||PlaylistGlassD4.under(row,src)
                ||PlaylistGlassD4.under(src,row)||!PageGlass257.allowed(src)||!src.getLocalVisibleRect(visible))return false;
        row.getLocationOnScreen(xy);src.getLocationOnScreen(origin);
        int x=origin[0]-xy[0]-src.getScrollX(),y=origin[1]-xy[1]-src.getScrollY();
        area.set(visible);area.offset(x,y);
        if(!area.intersect(getBounds()))return false; // No pixels are fabricated over a real spacer.
        long now=SystemClock.uptimeMillis();
        boolean moved=!savedArea.equals(area);
        if(moved){ready=false;dirty=true;}
        if(dirty&&now-last>=PERIOD){
            last=now;dirty=false;ready=false;
            budget[0]=450;if(!UiDialogs.glassStatic24(src,0,budget))return false;
            int w=Math.min(144,area.width()),h=Math.max(1,Math.min(48,Math.round((float)w*area.height()/area.width())));
            if(w<=0)return false;
            if(pixels==null||pixels.getWidth()!=w||pixels.getHeight()!=h){
                pixels=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);tiny=new Canvas(pixels);
                first=new int[w*h];second=new int[w*h];
            }
            pixels.eraseColor(UiDialogs.surface(row.getContext())|0xff000000);
            int stamp=tiny.save();
            try{tiny.scale((float)w/area.width(),(float)h/area.height());tiny.translate(x-area.left,y-area.top);
                PageGlass257.drawSource(src,tiny);}
            finally{tiny.restoreToCount(stamp);}
            int strength=UiDialogs.glassStrength22(row.getContext());
            pixels.getPixels(first,0,w,0,0,w,h);
            int radius=Math.max(1,Math.min(8,Math.round((float)w/area.width()*row.getResources().getDisplayMetrics().density*20f*strength*strength*strength/1000000f)));
            PageGlass257.blur(first,second,w,h,radius);
            if(strength<100){pixels.getPixels(second,0,w,0,0,w,h);UiDialogs.glassBlend23(first,second,strength);}
            pixels.setPixels(first,0,w,0,0,w,h);savedArea.set(area);ready=true;
        }else if(dirty){row.postInvalidateDelayed(Math.max(1,PERIOD-(now-last)));}
        if(!ready)return false;
        paint.setAlpha(getAlpha());canvas.drawBitmap(pixels,null,area,paint);return true;
    }
    @Override public void draw(Canvas canvas) {
        // PageGlass257.band samples SurfaceView/TextureView by design, not
        // native result rows; use the common safe static-source + blur pipeline
        // for a physically intersecting list. Keep the standard face and edge.
        try {
            if(!list(canvas) && canvas.isHardwareAccelerated()&&PageGlass257.playback(row.getContext())){
                bounds.set(getBounds());PageGlass257.band(row,canvas,bounds,0f,getAlpha());
            }
        }catch(RuntimeException|LinkageError unsupported){ready=false;}
        super.draw(canvas);
    }

    static void bind(View listHost, View header, View footer) {
        View list = listHost.findViewById(0x7f0800e5);
        if (list == null || !(listHost.getParent() instanceof LinearLayout)
                || listHost.getParent() != header.getParent()) return;
        if (Build.VERSION.SDK_INT < 21) return;
        View previous = (View)list.getTag(HEADER);
        if (previous != null && previous != header) clear(previous);
        if (header.getTag(HEADER) != null && header.getTag(HEADER) != list) clear(header);
        header.setTag(HEADER, list);
        list.setTag(HEADER, header);
        list.setTag(FOOTER, footer);
        header.setTag(SOURCE,list);
        footer.setTag(SOURCE,list);
    }

    // Only overlap the list when the shared inset owner has selected it.
    // The same owner restores padding when leaving selection or changing tabs.
    private static final int OFFSET = 0x7e026343;
    private static final int DEPTH = 0x7e026344;

    private static void margin(View bar, boolean bottom, int height) {
        if (!(bar.getLayoutParams() instanceof LinearLayout.LayoutParams)) return;
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams)bar.getLayoutParams();
        Integer prev = (Integer)bar.getTag(OFFSET);
        if (prev == null && height == 0) return;
        if (prev == null) {
            prev = bottom ? lp.topMargin : lp.bottomMargin;
            bar.setTag(OFFSET, prev);
            bar.setTag(DEPTH, bar.getTranslationZ());
            bar.setTranslationZ(bar.getTranslationZ() + 1f);
        }
        int target = prev - height;
        if ((bottom ? lp.topMargin : lp.bottomMargin) != target) {
            if (bottom) lp.topMargin = target;
            else lp.bottomMargin = target;
            bar.setLayoutParams(lp);
        }
        if (height == 0) {
            bar.setTranslationZ((Float)bar.getTag(DEPTH));
            bar.setTag(OFFSET, null);
            bar.setTag(DEPTH, null);
        }
    }

    static int reserve(View list, boolean bottom) {
        if (list == null) return 0;
        View header = (View)list.getTag(HEADER);
        View footer = (View)list.getTag(FOOTER);
        if (header == null || footer == null) return 0;
        View bar = header;
        if (bottom) {
            if (!(footer.getParent() instanceof View)) return 0;
            bar = (View)footer.getParent();
            if (bar.getParent() != header.getParent()) return 0;
        }
        if (!(bar.getLayoutParams() instanceof LinearLayout.LayoutParams)) return 0;
        View face = bottom ? footer : header;
        int height = bar.getHeight();
        if (!header.isShown() || !face.isShown() || !(face.getBackground() instanceof SelectionSurface263)
                || height * 3 >= list.getHeight()) height = 0;
        margin(bar, bottom, height);
        return height;
    }

    // The native header is a sibling of the scroll view. Padding *inside* the
    // list cannot reserve any space for that sibling. Keep the tab strip's real
    // spacer while a visible header is mounted; the list only owns its own bands.
    static boolean selected(View list) {
        if (list == null || !list.isShown()) return false;
        Object h = list.getTag(HEADER);
        if (h instanceof View && ((View)h).isShown()) return true;
        // Custom playlist and cache layouts may not have the native list id.
        // Inspect only immediate siblings and their container, not other tabs.
        View p = list;
        for (int level=0;level<3 && p.getParent() instanceof android.view.ViewGroup;level++) {
            android.view.ViewGroup group = (android.view.ViewGroup)p.getParent();
            for (int i=0;i<group.getChildCount();i++) {
                View child=group.getChildAt(i);
                if (child != null && "selection-header".equals(child.getTag()) && child.isShown())
                    return true;
            }
            p=group;
        }
        return false;
    }

    static void restore(View list) {
        if (list == null) return;
        View header = (View)list.getTag(HEADER);
        View footer = (View)list.getTag(FOOTER);
        if (header != null) margin(header, false, 0);
        if (footer != null && footer.getParent() instanceof View)
            margin((View)footer.getParent(), true, 0);
    }

    private static void stopSurface(View v){
        Drawable d=v.getBackground();if(d instanceof SelectionSurface263)((SelectionSurface263)d).stop();
    }
    static void clear(View header) {
        View list = (View)header.getTag(HEADER);
        if (list == null || list.getTag(HEADER) != header) return;
        restore(list);
        View foot=(View)list.getTag(FOOTER);
        if(foot!=null&&foot.getTag(SOURCE)==list){foot.setTag(SOURCE,null);stopSurface(foot);}
        if(header.getTag(SOURCE)==list)header.setTag(SOURCE,null);
        stopSurface(header);
        header.setTag(HEADER, null);
        list.setTag(HEADER, null);
        list.setTag(FOOTER, null);
    }
}
