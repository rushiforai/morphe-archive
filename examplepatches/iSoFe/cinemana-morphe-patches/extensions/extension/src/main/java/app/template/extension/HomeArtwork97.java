package app.template.extension;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import java.util.concurrent.Future;

/** At most one low-priority shelf worker, only for on-screen cards. */
final class HomeArtwork97 implements View.OnAttachStateChangeListener,ViewTreeObserver.OnPreDrawListener {
    private static final ArtworkQueue81 QUEUE=new ArtworkQueue81(1,12);
    private final ImageView view;
    private final TmdbImages.Media media;
    private final int season,episode;
    private final Rect rect=new Rect();
    private ViewTreeObserver observer;
    private Future<?> task;
    private boolean complete;
    private int generation;
    HomeArtwork97(ImageView v,TmdbImages.Media m,int s,int e){
        view=v;media=m;season=s;episode=e;
        v.addOnAttachStateChangeListener(this);
        if(v.isAttachedToWindow())onViewAttachedToWindow(v);
    }
    private void stop(){
        if(observer!=null&&observer.isAlive())observer.removeOnPreDrawListener(this);
        observer=null;
    }
    @Override public void onViewAttachedToWindow(View v){
        if(!complete&&observer==null){observer=v.getViewTreeObserver();observer.addOnPreDrawListener(this);}
    }
    @Override public void onViewDetachedFromWindow(View v){
        stop();generation++;
        ArtworkQueue81.cancel(task);task=null;
    }
    @Override public boolean onPreDraw(){
        if(complete){stop();return true;}
        if(task!=null||!VisibleWork96.visible(view)||!view.getGlobalVisibleRect(rect))return true;
        stop();
        final int token=++generation;
        Context c=view.getContext().getApplicationContext();
        task=QUEUE.submit(()->{
            try{android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);}catch(Exception ignored){}
            Bitmap bitmap=null;
            try{bitmap=TmdbImages.shelfArtwork97(c,media,season,episode);}catch(Exception ignored){}
            final Bitmap result=bitmap;
            view.post(()->{
                if(generation!=token||!view.isAttachedToWindow())return;
                task=null;complete=true;
                if(result!=null){view.setImageBitmap(result);view.setAlpha(1f);}
            });
        });
        if(task==null)complete=true; // native uncut poster remains; no retry storm
        return true;
    }
}
