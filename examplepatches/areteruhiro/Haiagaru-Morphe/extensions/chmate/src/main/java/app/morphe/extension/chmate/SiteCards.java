package app.morphe.extension.chmate;

import android.graphics.Bitmap;
import android.os.*;
import android.text.*;
import android.widget.*;
import android.view.View;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

/** Shares native response binding with X previews, using a separate metadata/cache policy. */
final class SiteCards {
    static final String MAX_PER_RESPONSE_KEY="siteCardsMaxPerResponse";
    static final String CACHE_HOURS_KEY="siteCardsCacheHours";
    static final String EXPLICIT_ONLY="siteCardsExplicitUrlsOnly", COMPACT="siteCardsCompact", LONG_PRESS="siteCardsLongPressMenu";
    static final String RESERVE_SPACE="siteCardsReserveSpace";
    static boolean option(String key,boolean fallback){android.content.Context c=Haiagaru.applicationContextForExtension();return c==null?fallback:SettingsProfiles.prefs(c).getBoolean(key,fallback);}
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final ThreadPoolExecutor WORKER=new ThreadPoolExecutor(2,2,30,TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(32),new ThreadPoolExecutor.AbortPolicy());
    private static final LinkedHashMap<String,Entry> CACHE=new LinkedHashMap<>(128,.75f,true);
    private static final android.util.LruCache<String,Bitmap> IMAGES=new android.util.LruCache<String,Bitmap>(8*1024*1024){
        @Override protected int sizeOf(String key,Bitmap value){return value.getAllocationByteCount();}
    };
    private static final java.util.WeakHashMap<TextView,Boolean> VIEWS=new java.util.WeakHashMap<>();
    private static final WeakHashMap<TextView, VisibleBind> PENDING_VIEWS=new WeakHashMap<>();
    private static final ThreadLocal<TextView> WRITING=new ThreadLocal<>();
    private static int revision;
    private static volatile int generation;
    private static String exclusionsSource;
    private static List<SiteCardExclusions.Rule> exclusions=Collections.emptyList();
    private static final Object DISK = new Object();
    private static final class Entry {
        SiteCardMetadata.Data data; boolean pending,imageTried,imageLoaded; long expiry,retry;
        final ArrayList<WeakReference<TextView>> waiting=new ArrayList<>();
    }
    private static final class Marker {
        final int revision,width,sourceHash; final boolean images,reserveSpace;
        Marker(TextView view,CharSequence source){revision=SiteCards.revision;width=width(view);images=Haiagaru.siteCardImages();
            reserveSpace=option(RESERVE_SPACE,false);
            sourceHash=XPostPreview.originalText(source).hashCode();}
        boolean current(TextView view){return revision==SiteCards.revision&&width==width(view)&&images==Haiagaru.siteCardImages()
                &&reserveSpace==option(RESERVE_SPACE,false)
                &&sourceHash==XPostPreview.originalText(strip(view.getText())).hashCode();}
    }
    static boolean writing(Object object){return object==WRITING.get();}
    static int width(TextView view){
        float density=view.getResources().getDisplayMetrics().density;
        int available=view.getWidth()-view.getCompoundPaddingLeft()-view.getCompoundPaddingRight();
        if(available<=0)available=view.getResources().getDisplayMetrics().widthPixels-Math.round(40*density);
        return Math.max(1,Math.min(available,Math.round(680*density)));
    }
    static CharSequence strip(CharSequence source){
        if(source instanceof Spanned){Spanned s=(Spanned)source;Marker[] markers=s.getSpans(0,s.length(),Marker.class);
            if(markers.length>0)return source.subSequence(0,s.getSpanStart(markers[0]));}
        return source;
    }
    private static List<String> urls(CharSequence source){
        LinkedHashSet<String> result=new LinkedHashSet<>();
        int maximum=Haiagaru.siteCardMaxPerResponse();
        List<SiteCardExclusions.Rule> ignored=excludedRules();
        CharSequence unwrapped=strip(source);
        ArrayList<String> searchText=new ArrayList<>(2);
        String preview=XPostPreview.appendedPreviewText(unwrapped);
        if(!preview.isEmpty())searchText.add(preview);
        searchText.add(XPostPreview.originalText(unwrapped));
        for(String text:searchText){
            for(String candidate:PreviewUrls.extract(text,32,option(EXPLICIT_ONLY,true))){
                String url=SiteCardMetadata.safeUrl(candidate);
                if(url==null||SiteCardExclusions.excluded(ignored,url))continue;
                android.net.Uri uri=android.net.Uri.parse(url);String host=uri.getHost().toLowerCase(Locale.ROOT),path=uri.getPath();
                if(host.equals("x.com")||host.endsWith(".x.com")||host.equals("twitter.com")||host.endsWith(".twitter.com")
                        ||host.endsWith("5ch.io")||host.endsWith("5ch.net")
                        ||path!=null&&path.matches("(?i).+\\.(gif|jpe?g|png|webp|mp4|webm|mp3|pdf|zip|apk)(/.*)?"))continue;
                result.add(url);
                if(result.size()>=maximum)break;
            }
            if(result.size()>=maximum)break;
        }return new ArrayList<>(result);
    }
    static List<String> noteUrls(String body) {
        return urls(body);
    }

    static SiteCardMetadata.Data noteCard(String address) {
        String url = SiteCardMetadata.safeUrl(address);
        if (url == null || SiteCardExclusions.excluded(excludedRules(), url)) return null;
        try {
            SiteCardMetadata.Data data = SiteCardMetadata.cached(url);
            if (data != null || !MobileMediaPolicy.allowed(MobileMediaPolicy.WEB)) return data;
            int token = generation;
            data = SiteCardMetadata.fetch(url);
            if (data != null) synchronized (DISK) {
                if (token == generation) SiteCardMetadata.store(data);
            }
            return data;
        } catch (Exception unavailable) {
            return null;
        }
    }

    private static synchronized List<SiteCardExclusions.Rule> excludedRules(){
        String source=Haiagaru.siteCardExcludedUrls();
        if(!source.equals(exclusionsSource)){
            try{exclusions=SiteCardExclusions.parse(source);}
            catch(IllegalArgumentException invalid){exclusions=SiteCardExclusions.parse(SiteCardExclusions.DEFAULT);}
            exclusionsSource=source;
        }
        return exclusions;
    }
    private static Marker marker(CharSequence text) {
        if (!(text instanceof Spanned)) return null;
        Marker[] markers=((Spanned)text).getSpans(0,text.length(),Marker.class);
        return markers.length == 0 ? null : markers[0];
    }

    /** Native rows may receive their text before the view is attached or shown. */
    private static final class VisibleBind implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<TextView> view;
        private ViewTreeObserver observer;

        VisibleBind(TextView view) {
            this.view=new WeakReference<>(view);
            view.addOnAttachStateChangeListener(this);
            if (view.isAttachedToWindow()) onViewAttachedToWindow(view);
        }

        @Override public void onViewAttachedToWindow(View attached) {
            observer=attached.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View detached) {
            stopObserving();
        }

        private void stopObserving() {
            if (observer!=null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer=null;
        }

        void dispose(TextView owner) {
            stopObserving();
            owner.removeOnAttachStateChangeListener(this);
        }

        @Override public boolean onPreDraw() {
            TextView owner=view.get();
            if (owner==null) stopObserving();
            else if (owner.isShown() && owner.getWindowVisibility()==View.VISIBLE) {
                cancelVisibleBind(owner);
                owner.post(() -> onBound(owner));
            }
            return true;
        }
    }

    private static void cancelVisibleBind(TextView view) {
        VisibleBind bind=PENDING_VIEWS.remove(view);
        if (bind!=null) bind.dispose(view);
    }

    static void onBound(Object object){
        if(!DirectBodySelection.isBody(object)||writing(object)||Looper.myLooper()!=Looper.getMainLooper())return;
        TextView view=(TextView)object;
        CharSequence text=view.getText();
        if(text instanceof Editable||text.length()>100000||!Haiagaru.siteCardsEnabled()){
            cancelVisibleBind(view);
            if(!(text instanceof Editable)&&strip(text)!=text)write(view,strip(text));
            return;
        }
        CharSequence raw=strip(text);
        List<String> urls=urls(raw);
        if(urls.isEmpty()){
            cancelVisibleBind(view);
            if(raw!=text)write(view,raw);
            return;
        }
        VIEWS.put(view,true);
        Marker existing=marker(text);
        boolean visible=view.isShown()&&view.getWindowVisibility()==View.VISIBLE;
        if(visible){
            cancelVisibleBind(view);
            for(String url:urls)lookup(url,view);
        }else if(!PENDING_VIEWS.containsKey(view)){
            PENDING_VIEWS.put(view,new VisibleBind(view));
        }
        if(existing!=null&&existing.current(view))return;
        CharSequence rendered=decorate(raw,view,urls);
        if(rendered!=text&&(existing!=null||rendered!=raw))write(view,rendered);
    }

    static CharSequence decorate(CharSequence source,TextView view){
        source=strip(source);if(!DirectBodySelection.isBody(view)||!Haiagaru.siteCardsEnabled())return source;
        return decorate(source,view,urls(source));
    }

    private static CharSequence decorate(CharSequence source,TextView view,List<String> urls) {
        SpannableStringBuilder result=null;
        boolean reserveSpace=option(RESERVE_SPACE,false);
        for(String url:urls) {
            Entry entry=CACHE.get(url);
            SiteCardMetadata.Data data=entry==null?null:entry.data;
            if(data!=null&&System.currentTimeMillis()>data.savedAt+Haiagaru.siteCardCacheDurationMillis()+600_000)data=null;
            if(data==null&&!reserveSpace)continue;
            if(result==null)result=new SpannableStringBuilder(source);
            String host=android.net.Uri.parse(url).getHost();
            result.append("\n\n");int start=result.length();
            if(data==null)result.append(host);
            else result.append(data.title).append(" — ").append(data.description).append(" · ").append(host);
            result.setSpan(new SiteCardSpan(data,data!=null&&Haiagaru.siteCardImages()?IMAGES.get(url):null,view),start,result.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            result.setSpan(new SiteLink(url),start,result.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if(result==null)return source;
        result.setSpan(new Marker(view,source),source.length(),result.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);return result;
    }
    static final class SiteLink extends XPostPreviewTouch.PostLink {
        SiteLink(String url){super(url);}
        void showMenu(android.view.View view){
            Entry entry=CACHE.get(getURL());if(entry==null||entry.data==null)return;
            SiteCardMetadata.Data data=entry.data;
            android.app.Activity activity=NativeToolTabs.activity(view.getContext());if(activity==null)return;
            java.util.ArrayList<String> actions=new java.util.ArrayList<>();
            actions.add("カードのタイトルをコピー");actions.add("URLをコピー");
            if(!data.image.isEmpty()){actions.add("サムネイルをビューアで表示");actions.add("サムネイルを端末に保存");actions.add("サムネイルのURLをコピー");}
            new HaiagaruDialog.Builder(activity).setTitle(data.title).setItems(actions.toArray(new String[0]),(dialog,which)->{
                if(which<2){android.content.ClipboardManager clipboard=(android.content.ClipboardManager)activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                    if(clipboard!=null)clipboard.setPrimaryClip(android.content.ClipData.newPlainText("リンクカード",which==0?data.title:getURL()));
                }else if(which==2){
                    java.util.ArrayList<String> links=new java.util.ArrayList<>();links.add(data.image);
                    activity.startActivity(new android.content.Intent().setClassName(activity,"jp.syoboi.a2chMate.activity.ImagesViewer2Activity").putStringArrayListExtra("links",links).putExtra("index",0));
                }else if(which==4){
                    android.content.ClipboardManager clipboard=(android.content.ClipboardManager)activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                    if(clipboard!=null)clipboard.setPrimaryClip(android.content.ClipData.newPlainText("サムネイルのURL",data.image));
                }else try{
                    String image=SiteCardMetadata.safeUrl(data.image);if(image==null)return;
                    android.app.DownloadManager manager=(android.app.DownloadManager)activity.getSystemService(android.content.Context.DOWNLOAD_SERVICE);
                    android.app.DownloadManager.Request request=new android.app.DownloadManager.Request(android.net.Uri.parse(image));
                    request.setTitle(data.title).setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    manager.enqueue(request);Toast.makeText(activity,"サムネイルのダウンロードを開始しました",Toast.LENGTH_SHORT).show();
                }catch(RuntimeException error){Toast.makeText(activity,"画像を保存できませんでした",Toast.LENGTH_SHORT).show();}
            }).setNegativeButton("閉じる",null).show();
        }
        @Override public void onClick(android.view.View view){
            if(!Haiagaru.siteCardsEnabled() || GigaFilePosting.openLink(view.getContext(),getURL()))return;
            try{view.getContext().startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(getURL()))
                    .addCategory(android.content.Intent.CATEGORY_BROWSABLE).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));}
            catch(RuntimeException missing){Toast.makeText(view.getContext(),"リンクを開けるアプリがありません",Toast.LENGTH_SHORT).show();}
        }
    }
    private static void write(TextView view,CharSequence text){
        WRITING.set(view);try{XPostPreviewPosition.beforeChange(view);view.setText(text,TextView.BufferType.SPANNABLE);}finally{WRITING.remove();}
    }
    private static void lookup(String url,TextView view){
        Entry entry=CACHE.get(url);
        if(entry==null){
            if(CACHE.size()>=128){String remove=null;for(Map.Entry<String,Entry> e:CACHE.entrySet())if(!e.getValue().pending){remove=e.getKey();break;}
                if(remove==null)return;CACHE.remove(remove);}
            entry=new Entry();CACHE.put(url,entry);
        }
        long now=System.currentTimeMillis();
        if(!entry.pending&&now<entry.retry)return;
        boolean image=Haiagaru.siteCardImages();
        if(!entry.pending&&entry.expiry>now&&(entry.data==null||!image
                ||entry.imageTried&&(!entry.imageLoaded||IMAGES.get(url)!=null)))return;
        entry.waiting.removeIf(v->v.get()==null);
        boolean found=false;for(WeakReference<TextView> v:entry.waiting)if(v.get()==view)found=true;
        if(!found&&entry.waiting.size()<32)entry.waiting.add(new WeakReference<>(view));
        if(entry.pending)return;
        entry.pending=true;Entry target=entry;int token=generation;
        try{WORKER.execute(()->{
            if(token!=generation)return;
            if(SiteCardExclusions.excluded(excludedRules(),url)){
                MAIN.post(()->{if(CACHE.get(url)==target){target.pending=false;target.waiting.clear();}});
                return;
            }
            SiteCardMetadata.Data data=target.data,previous=data;Bitmap bitmap=null;
            try{
                if(data==null||target.expiry<=System.currentTimeMillis()){
                    data=SiteCardMetadata.cached(url);
                    if(data==null&&Haiagaru.siteCardsEnabled()&&!SiteCardExclusions.excluded(excludedRules(),url)){
                        data=SiteCardMetadata.fetch(url);
                        if(data!=null)synchronized(DISK){if(token==generation)SiteCardMetadata.store(data);}
                    }
                }
                if(data==null&&previous!=null&&System.currentTimeMillis()<=previous.savedAt+Haiagaru.siteCardCacheDurationMillis()+600_000)data=previous;
                if(data!=null&&image&&Haiagaru.siteCardsEnabled()&&Haiagaru.siteCardImages()&&!data.image.isEmpty()
                        &&!SiteCardExclusions.excluded(excludedRules(),url))
                    bitmap=SiteCardMetadata.image(data.image,data.tunnel||ImageVpnController.protectedPreview(url));
            }catch(Exception|OutOfMemoryError ignored){
                if(data==null&&previous!=null&&System.currentTimeMillis()<=previous.savedAt+Haiagaru.siteCardCacheDurationMillis()+600_000)data=previous;
            }
            SiteCardMetadata.Data resolved=data;Bitmap thumbnail=bitmap;
            MAIN.post(()->{
                if(token!=generation||CACHE.get(url)!=target)return;
                target.pending=false;target.data=resolved;target.imageTried=image;
                target.imageLoaded=thumbnail!=null;
                target.expiry=resolved==null?System.currentTimeMillis()+300000:resolved.savedAt+Haiagaru.siteCardCacheDurationMillis();
                target.retry=target.expiry<=System.currentTimeMillis()?System.currentTimeMillis()+10_000:0;
                if(thumbnail!=null)IMAGES.put(url,thumbnail);
                revision++;ArrayList<WeakReference<TextView>> waiting=new ArrayList<>(target.waiting);target.waiting.clear();
                for(WeakReference<TextView> v:waiting){TextView current=v.get();if(current!=null)onBound(current);}
            });
        });}catch(RejectedExecutionException full){entry.pending=false;entry.expiry=now+10000;}
    }
    static void changed(){
        MAIN.post(()->{revision++;long maxAge=Haiagaru.siteCardCacheDurationMillis();
            for(Entry entry:CACHE.values())if(entry.data!=null)entry.expiry=entry.data.savedAt+maxAge;
            for(TextView view:new ArrayList<>(VIEWS.keySet()))if(view!=null)onBound(view);
            EmojiFontFallback.refreshVisibleRows();});
    }
    static void clear(Runnable completed){
        generation++;revision++;CACHE.clear();IMAGES.evictAll();
        new Thread(()->{synchronized(DISK){SiteCardMetadata.clear();}MAIN.post(()->{changed();completed.run();});},"Haiagaru-site-cache-clear").start();
    }
    private SiteCards(){}
}
