package e.e.a;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.util.LruCache;
import android.widget.ImageView;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;

/** Read only existing thumbnail bytes, never start a network job. Async, coalesced by visible source. */
final class BookmarkThumb268 {
    private static final ExecutorService WORK=new ThreadPoolExecutor(0,1,8,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>());
    private static final Handler UI=new Handler(Looper.getMainLooper());
    private static final LruCache<String,Bitmap> MEMORY=new LruCache<String,Bitmap>(768*1024){
        protected int sizeOf(String k,Bitmap b){return b.getAllocationByteCount();}};
    private static final LruCache<String,Long> MISS=new LruCache<>(48);
    private static final HashMap<String,ArrayList<WeakReference<ImageView>>> REQUEST=new HashMap<>();
    static void bind(ImageView view,String url){
        view.setTag(null);view.setImageDrawable(new Icon(view.getContext(),true));if(url==null||url.isEmpty())return;view.setTag(url);
        Bitmap cached=MEMORY.get(url);if(cached!=null){view.setImageBitmap(cached);return;}
        Long last=MISS.get(url);if(last!=null&&SystemClock.uptimeMillis()-last<5000)return;
        ArrayList<WeakReference<ImageView>> subscribers=REQUEST.get(url);
        if(subscribers!=null){for(WeakReference<ImageView> ref:subscribers)if(ref.get()==view)return;subscribers.add(new WeakReference<>(view));return;}
        subscribers=new ArrayList<>();subscribers.add(new WeakReference<>(view));REQUEST.put(url,subscribers);
        Context app=view.getContext().getApplicationContext();WORK.execute(()->{
            Bitmap bmp=null;
            try{byte[] bytes=ShortImages.cacheForCleanup(app).get(url);if(bytes!=null){
                BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);
                if(o.outWidth>0&&o.outHeight>0){o.inJustDecodeBounds=false;o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>192)o.inSampleSize*=2;bmp=BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);}}}catch(Exception ignored){}
            Bitmap result=bmp;UI.post(()->{ArrayList<WeakReference<ImageView>> pending=REQUEST.remove(url);if(result==null){MISS.put(url,SystemClock.uptimeMillis());return;}
                MEMORY.put(url,result);if(pending!=null)for(WeakReference<ImageView> ref:pending){ImageView v=ref.get();if(v!=null&&url.equals(v.getTag()))v.setImageBitmap(result);}});
        });
    }
    static final class Icon extends Drawable{
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final Path path=new Path();final int size;final boolean film;
        Icon(Context c,boolean film){this.film=film;size=PanelUi.dp(c,film?32:20);p.setColor(film?DialogColors.muted(ThemeChoice.isNight(c)):UiDialogs.accent(c));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);}
        public int getIntrinsicWidth(){return size;}public int getIntrinsicHeight(){return size;}
        public void draw(Canvas c){Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);path.rewind();
            if(film){c.drawRoundRect(2,5,22,19,3,3,p);path.moveTo(10,9);path.lineTo(15,12);path.lineTo(10,15);path.close();}
            else{path.moveTo(6,3);path.lineTo(18,3);path.lineTo(18,21);path.lineTo(12,17);path.lineTo(6,21);path.close();}
            c.drawPath(path,p);c.restore();}
        public void setAlpha(int alpha){p.setAlpha(alpha);invalidateSelf();}
        public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
        public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
    }
}
