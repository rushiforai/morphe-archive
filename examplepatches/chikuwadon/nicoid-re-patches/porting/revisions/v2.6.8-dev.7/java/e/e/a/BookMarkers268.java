package e.e.a;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.SeekBar;
import java.lang.ref.WeakReference;
import java.util.*;

/** Current-video-only, touch-transparent overlay. Never changes the native track, thumb or hit area. */
final class BookMarkers268 extends Drawable implements View.OnLayoutChangeListener,View.OnAttachStateChangeListener {
    private static final WeakHashMap<SeekBar,BookMarkers268> BARS=new WeakHashMap<>();
    private static final long[] NONE=new long[0];
    private static WeakReference<Object> current=new WeakReference<>(null);
    private static String video="";private static long duration;private static int gen;private static boolean loaded,ready;
    private static long[] marks=NONE;
    private final WeakReference<SeekBar> bar;private WeakReference<Object> engine;
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);private int[] pixels=new int[0];
    private int used,lo,hi,direction;private long d;private long[] last;
    private final int halfH,step,thick;private boolean added;
    private BookMarkers268(SeekBar b,Object e){bar=new WeakReference<>(b);engine=new WeakReference<>(e);
        float dp=b.getResources().getDisplayMetrics().density;halfH=Math.max(2,Math.round(3*dp));thick=Math.max(1,Math.round(dp));step=thick+Math.max(2,Math.round(2*dp));
        b.addOnLayoutChangeListener(this);b.addOnAttachStateChangeListener(this);}
    static void bind(Media3VideoPlayer e,SeekBar b){if(b==null)return;BookMarkers268 m=BARS.get(b);
        if(m==null){m=new BookMarkers268(b,e);BARS.put(b,m);}else if(m.engine.get()!=e)m.engine=new WeakReference<Object>(e);
        m.update();if(current.get()==e)load(false);}
    static void bound(QueueSession265.State s){
        String id=s==null?null:s.order.currentVideo();Object e=s==null?null:s.engine.get();
        if(!(e instanceof Media3VideoPlayer)||!VideoTabHistory248.isVideoId(id)||CastQueue265.active(s)){clear();return;}
        if(current.get()!=e||!id.equals(video)){gen++;video=id;current=new WeakReference<>(e);marks=NONE;loaded=false;ready=false;}
        duration=((Media3VideoPlayer)e).getDuration();paintBars();load(false);
    }
    static void changed(String id){if(id==null||id.equals(video))load(true);}
    private static void load(boolean force){if((loaded&&!force)||video.isEmpty()||current.get()==null)return;
        Context c=null;
        for(Map.Entry<SeekBar,BookMarkers268> entry:BARS.entrySet())if(entry.getValue().engine.get()==current.get()){c=entry.getKey().getContext();break;}
        if(c==null)return;final int g=++gen;loaded=true;
        Bookmarks268.load(c,video,(groups,status)->{if(g!=gen)return;long[] next=NONE;
            if("ok".equals(status)&&!groups.isEmpty()){List<Bookmarks268.Mark> rows=groups.get(0).rows;
                if(!rows.isEmpty()){next=new long[rows.size()];for(int i=0;i<next.length;i++)next[i]=rows.get(i).ms;}}
            loaded="ok".equals(status);marks=next;paintBars();});}
    static void state(Object e,int p){if(e==null||e!=current.get())return;if(p!=3){ready=false;return;}if(ready&&duration>0)return;ready=true;
        long length=((Media3VideoPlayer)e).getDuration();if(length!=duration){duration=length;paintBars();}}
    static void release(Object e){if(current.get()==e)clear();}
    private static void clear(){if(video.isEmpty()&&current.get()==null)return;gen++;video="";marks=NONE;loaded=false;ready=false;current.clear();duration=0;paintBars();}
    private static void paintBars(){for(BookMarkers268 m:BARS.values())m.update();}
    private void update(){SeekBar b=bar.get();if(b==null)return;
        boolean visible=b.isAttachedToWindow()&&marks.length!=0&&duration>0&&current.get()!=null&&engine.get()==current.get();
        if(visible){setBounds(0,0,b.getWidth(),b.getHeight());if(!added){b.getOverlay().add(this);added=true;}invalidateSelf();}
        else if(added){b.getOverlay().remove(this);added=false;last=null;pixels=new int[0];used=0;}}
    public void onViewAttachedToWindow(View v){update();if(engine.get()==current.get())load(false);}
    public void onViewDetachedFromWindow(View v){if(added&&v instanceof SeekBar){v.getOverlay().remove(this);added=false;last=null;pixels=new int[0];used=0;}}
    public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){if(added)update();}
    // Inverse of framework AbsSeekBar thumb placement, including native thumb offsets and RTL.
    static int cluster(long[] times,long length,int left,int right,int minGap,boolean rtl,int[] out){
        if(length<=0||right<=left)return 0;int n=0,prev=-minGap;
        for(long ms:times){if(ms<0||ms>length)continue;
            int dx=(int)Math.round(ms/(double)length*(right-left));
            if(dx-prev<minGap)continue;out[n++]=rtl?right-dx:left+dx;prev=dx;}
        return n;
    }
    @Override public void draw(Canvas canvas){SeekBar b=bar.get();
        if(b==null||engine.get()!=current.get()||duration<=0||marks.length==0)return;
        Drawable thumb=b.getThumb();int tw=thumb==null?0:thumb.getIntrinsicWidth(),off=b.getThumbOffset();
        int left=b.getPaddingLeft()-off+tw/2,right=b.getWidth()-b.getPaddingRight()+off-tw/2,rtl=b.getLayoutDirection();
        if(last!=marks||d!=duration||lo!=left||hi!=right||direction!=rtl){last=marks;d=duration;lo=left;hi=right;direction=rtl;
            int count=Math.min(marks.length,Math.max(0,(right-left)/step+2));if(pixels.length<count)pixels=new int[count];
            used=cluster(marks,duration,left,right,step,rtl==View.LAYOUT_DIRECTION_RTL,pixels);}
        int y=(b.getHeight()+b.getPaddingTop()-b.getPaddingBottom())/2;
        int min=b.getMin(),max=b.getMax();float frac=max<=min?0:(b.getProgress()-min)/(float)(max-min);
        int cx=Math.round(rtl==View.LAYOUT_DIRECTION_RTL?right-frac*(right-left):left+frac*(right-left));
        for(int i=0;i<used;i++){int x=pixels[i];if(Math.abs(x-cx)<=tw/2+1)continue;
            // Dual neutral contrast, not a highlight or new thumb. Static pixels, no allocations.
            ink.setColor(0xb0000000);canvas.drawRect(x-thick,y-halfH,x+thick,y+halfH,ink);
            ink.setColor(0xf5ffffff);canvas.drawRect(x-thick*.5f,y-halfH,x+thick*.5f,y+halfH,ink);}
    }
    @Override public void setAlpha(int ignored){}
    @Override public void setColorFilter(ColorFilter ignored){}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
