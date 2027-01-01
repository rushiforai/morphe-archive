package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Rect;
import android.net.Uri;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;

/** One current viewer Activity; moving media does not grow the Android back stack. */
public final class MediaViewerNavigation {
    static final String EXTRA="haiagaru.media.links";
    static final String THREAD_EXTRA="haiagaru.media.thread";
    private static final String ORIGIN_THREAD="haiagaru.media.originThread";
    private static final String ORIGIN_URLS="haiagaru.media.originUrls";
    private static final String ORIGIN_NUMBERS="haiagaru.media.originNumbers";
    private static final String ORIGIN_DIRECT="haiagaru.media.originDirect";
    static final int JUMP_MENU=0x48415258;
    private static final WeakHashMap<Activity,Swipe> SWIPES=new WeakHashMap<>();
    private static final WeakHashMap<Intent,ThreadGallery> THREAD_GALLERIES=new WeakHashMap<>();
    public static final class NativeSelection {
        public final ArrayList<String> links; public final int index;
        NativeSelection(ArrayList<String> links,int index){this.links=links;this.index=index;}
    }
    private static int nativeViewerType(android.content.Context context) {
        android.content.SharedPreferences prefs=android.preference.PreferenceManager.getDefaultSharedPreferences(context);
        try{return prefs.getInt("imageViewerType",0);}
        catch(ClassCastException mismatch){try{return Integer.parseInt(prefs.getString("imageViewerType","0"));}catch(RuntimeException invalid){return 0;}}
    }
    /** Expand before native's size/type decision, so its own viewer and first-page policy remain authoritative. */
    public static NativeSelection wholeThreadSelection(Activity activity,ArrayList<String> original,int index) {
        if(activity==null||original==null||index<0||index>=original.size()||!Haiagaru.mediaViewerAvailable()
                ||!VideoViewerSettings.prefs(activity).getBoolean(VideoViewerSettings.THREAD_MEDIA,false))return null;
        int mode=nativeViewerType(activity);if(mode!=1&&mode!=2)return null;
        // Tapping inside the continuous viewer keeps its current scope/page.
        if(activity.getClass().getName().equals("jp.syoboi.a2chMate.activity.ImageListActivity"))return null;
        String selected=original.get(index),video=XMediaAttachments.sourceVideo(selected);
        if(video!=null)selected=video;
        ArrayList<String> all=ExtraQuickFilters.threadMedia(activity,selected);
        if(all==null||all.size()<2)return null;
        all=threadVideoLinks(activity,all,selected);
        int position=all.indexOf(PreviewUrls.normalize(selected));
        return position<0?null:new NativeSelection(all,position);
    }
    private static final class ThreadGallery {
        final ArrayList<String> source,links;final String selected;
        ThreadGallery(ArrayList<String> source,String selected,ArrayList<String> links){this.source=source;this.selected=selected;this.links=links;}
    }
    private static ArrayList<String> threadVideoLinks(android.content.Context context,ArrayList<String> links,String selected){
        if(VideoViewerSettings.threadVideoPolicy(context)!=VideoViewerSettings.THREAD_VIDEO_SKIP)return links;
        ArrayList<String> filtered=new ArrayList<>(links);
        filtered.removeIf(url->DirectVideoUrls.supported(url)&&!Objects.equals(url,selected));
        return filtered;
    }
    private static WeakReference<TextView> body=new WeakReference<>(null);
    private static long touched;
    private static final class Swipe {float x,y;boolean dragging,blocked,cancelling;int next,previous;boolean custom,canPage,horizontalPriority,splitAxes;String selected;MediaViewerBackGesture back;}
    private static final WeakHashMap<Activity,WeakReference<Object>> MODELS=new WeakHashMap<>();

    static void rememberBody(TextView view,MotionEvent event) {
        if(event.getActionMasked()!=MotionEvent.ACTION_UP||!Haiagaru.mediaViewerAvailable()||!DirectBodySelection.isBody(view))return;
        body=new WeakReference<>(view);touched=SystemClock.uptimeMillis();
    }
    static void prepare(Intent intent) {
        if(intent.getData()==null||intent.getBooleanExtra(THREAD_EXTRA,false))return;
        // Video thumbnails may dispatch ACTION_VIEW without touching a body TextView.
        // Resolve only a focused source thread containing this exact URL.
        android.content.Context context=Haiagaru.applicationContextForExtension();
        if(context!=null&&prepareThread(intent,context,intent.getDataString()))return;
        if(intent.hasExtra(EXTRA))return;
        TextView view=body.get();body.clear();
        if(view==null||!view.isShown()||!view.hasWindowFocus()||SystemClock.uptimeMillis()-touched>5000)return;
        if(prepareThread(intent,view.getContext(),intent.getDataString()))return;
        ArrayList<String> links=MediaGallery.links(bodyLinks(view.getText()),intent.getDataString());
        if(links.size()>1)intent.putStringArrayListExtra(EXTRA,links);
    }
    /** Invoked at ChMate's original thumbnail Intent factory, while its source pane is still visible. */
    public static void prepareNativeIntent(Intent intent,android.content.Context context) {
        if(intent==null||context==null||!Haiagaru.mediaViewerAvailable())return;
        ArrayList<String> nativeLinks=intent.getStringArrayListExtra("links");int index=intent.getIntExtra("index",0);
        if(nativeLinks==null||index<0||index>=nativeLinks.size())return;
        if(VideoViewerSettings.prefs(context).getBoolean(VideoViewerSettings.THREAD_MEDIA,false)||nativeLinks.get(index).contains("/video-error-")){
            String video=XMediaAttachments.sourceVideo(nativeLinks.get(index));
            if(video!=null){nativeLinks=new ArrayList<>(nativeLinks);nativeLinks.set(index,video);intent.putStringArrayListExtra("links",nativeLinks);}
        }
        Activity source=sourceActivity(context);
        if(source!=null&&source.getClass().getName().equals("jp.syoboi.a2chMate.activity.ImageListActivity")
                &&VideoViewerSettings.prefs(context).getBoolean(VideoViewerSettings.THREAD_MEDIA,false)){
            String selected=nativeLinks.get(index);
            ArrayList<String> gallery=threadVideoLinks(context,MediaGallery.links(nativeLinks,selected,4096),selected);
            int position=gallery.indexOf(PreviewUrls.normalize(selected));
            if(position>=0&&VideoViewerSettings.threadVideoPolicy(context)==VideoViewerSettings.THREAD_VIDEO_SKIP)
                intent.putStringArrayListExtra("links",gallery).putExtra("index",position);
            intent.putStringArrayListExtra(EXTRA,gallery).putExtra(THREAD_EXTRA,true);
            if(!copyOrigin(source.getIntent(),intent)){
                attachOrigin(intent,ExtraQuickFilters.threadMediaSelection(source,nativeLinks.get(index)),false);
            }
            return;
        }
        prepareThread(intent,context,nativeLinks.get(index));
    }
    /** 242 normally opens an embedded image Fragment, bypassing the Activity Intent factory. */
    static boolean openThreadThumbnail(android.content.Context context,String selected){
        if(context==null||!Haiagaru.mediaViewerAvailable()||!VideoViewerSettings.prefs(context).getBoolean(VideoViewerSettings.THREAD_MEDIA,false))return false;
        int mode=nativeViewerType(context);if(mode==1||mode==2)return false;
        String video=XMediaAttachments.sourceVideo(selected);if(video!=null)selected=video;
        android.content.Context base=context;
        for(int depth=0;depth<16&&base instanceof android.content.ContextWrapper&&!(base instanceof Activity);depth++)base=((android.content.ContextWrapper)base).getBaseContext();
        if(!(base instanceof Activity))return false;
        Activity activity=(Activity)base;if(activity.isFinishing()||activity.isDestroyed())return false;
        // Match the 191/226 native thumbnail entry: keep the clicked native page
        // separate from the mixed-media snapshot, then let redirectNative select
        // the configured GIF/video viewer. Do not invent a second launch scope.
        ArrayList<String> nativeLinks=new ArrayList<>();nativeLinks.add(selected);
        Intent incoming=new Intent().setClassName(activity,"jp.syoboi.a2chMate.activity.ImagesViewer2Activity")
                .putStringArrayListExtra("links",nativeLinks).putExtra("index",0).putExtra("forwardTabletHome",false);
        prepareNativeIntent(incoming,context);
        if(!incoming.getBooleanExtra(THREAD_EXTRA,false))return false;
        activity.startActivity(incoming);return true;
    }
    private static Activity sourceActivity(android.content.Context context){
        for(int depth=0;depth<16&&context instanceof android.content.ContextWrapper&&!(context instanceof Activity);depth++){
            android.content.Context next=((android.content.ContextWrapper)context).getBaseContext();
            if(next==context)break;context=next;
        }
        return context instanceof Activity?(Activity)context:null;
    }
    /** Image-list launch keeps the originating response map even after its source pane is hidden. */
    public static void prepareImageListIntent(Intent intent,android.content.Context context){
        if(intent==null||context==null||!VideoViewerSettings.prefs(context).getBoolean(VideoViewerSettings.THREAD_MEDIA,false))return;
        ArrayList<String> links=intent.getStringArrayListExtra("links");
        int position=intent.getIntExtra("index",0);
        if(links==null||position<0||position>=links.size())return;
        attachOrigin(intent,ExtraQuickFilters.threadMediaSelection(context,links.get(position)),false);
    }
    private static boolean copyOrigin(Intent source,Intent destination){
        if(source==null||!source.hasExtra(ORIGIN_NUMBERS))return false;
        destination.putExtra(ORIGIN_THREAD,source.getStringExtra(ORIGIN_THREAD))
                .putExtra(ORIGIN_URLS,source.getStringArrayExtra(ORIGIN_URLS))
                .putExtra(ORIGIN_NUMBERS,source.getIntArrayExtra(ORIGIN_NUMBERS)).putExtra(ORIGIN_DIRECT,false);
        return true;
    }
    /** 242's image-list overlay has no Activity Intent of its own. Use the full viewer for the thread-media path. */
    public static boolean openImageListMedia(Activity activity,ArrayList<String> links,int index){
        if(activity==null||links==null||index<0||index>=links.size()
                ||!Haiagaru.mediaViewerAvailable()||!VideoViewerSettings.prefs(activity).getBoolean(VideoViewerSettings.THREAD_MEDIA,false))return false;
        Intent incoming=new Intent().setClassName(activity,"jp.syoboi.a2chMate.activity.ImagesViewer2Activity")
                .putStringArrayListExtra("links",links).putExtra("index",index).putExtra("forwardTabletHome",false);
        prepareNativeIntent(incoming,activity);
        String selected=PreviewUrls.normalize(links.get(index));
        String[] urls=incoming.getStringArrayExtra(ORIGIN_URLS);
        if(urls==null||!Arrays.asList(urls).contains(selected))return false;
        activity.startActivity(incoming);return true;
    }
    private static boolean prepareThread(Intent intent,android.content.Context context,String selected) {
        if(!VideoViewerSettings.prefs(context).getBoolean(VideoViewerSettings.THREAD_MEDIA,false))return false;
        ExtraQuickFilters.ThreadMediaSelection selection=ExtraQuickFilters.threadMediaSelection(context,selected);
        if(selection==null)return false;
        attachOrigin(intent,selection,true);
        ArrayList<String> original=selection.links();
        if(original.size()<2)return false;
        ArrayList<String> links=threadVideoLinks(context,original,PreviewUrls.normalize(selected));
        intent.putStringArrayListExtra(EXTRA,links).putExtra(THREAD_EXTRA,true);return true;
    }
    private static void attachOrigin(Intent intent,ExtraQuickFilters.ThreadMediaSelection selection,boolean direct){
        if(selection==null)return;
        String[] urls=selection.responses.keySet().toArray(new String[0]);
        int[] numbers=new int[urls.length];
        for(int i=0;i<urls.length;i++)numbers[i]=selection.responses.get(urls[i]);
        intent.putExtra(ORIGIN_THREAD,selection.thread).putExtra(ORIGIN_URLS,urls)
                .putExtra(ORIGIN_NUMBERS,numbers).putExtra(ORIGIN_DIRECT,direct);
    }
    static int originNumber(Activity activity){
        Intent intent=activity.getIntent();
        if(intent==null||intent.getStringExtra(ORIGIN_THREAD)==null)return 0;
        String selected=current(activity);
        String[] urls=intent.getStringArrayExtra(ORIGIN_URLS);
        int[] numbers=intent.getIntArrayExtra(ORIGIN_NUMBERS);
        if(selected==null||urls==null||numbers==null||urls.length!=numbers.length)return 0;
        for(int i=0;i<urls.length;i++)if(selected.equals(urls[i]))return numbers[i];
        return 0;
    }
    static boolean hasOrigin(Activity activity){
        Intent intent=activity.getIntent();
        String version=RuntimeVersion.get(activity);
        return ("0.8.10.191 dev".equals(version)||"0.8.10.242 dev".equals(version))
                &&intent!=null&&intent.getStringExtra(ORIGIN_THREAD)!=null&&intent.hasExtra(ORIGIN_NUMBERS);
    }
    static void addJumpMenu(Activity activity,Menu menu){
        if(!hasOrigin(activity))return;
        MenuItem item=menu.findItem(JUMP_MENU);
        if(item==null){item=menu.add(Menu.NONE,JUMP_MENU,Menu.NONE,"この画像のレスに移動");
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            item.setOnMenuItemClickListener(selected->jumpToOrigin(activity));}
        item.setVisible(originNumber(activity)>0);
    }
    static boolean handleJumpMenu(Activity activity,MenuItem item){
        if(item==null||item.getItemId()!=JUMP_MENU)return false;
        return jumpToOrigin(activity);
    }
    static boolean jumpToOrigin(Activity activity){
        Intent intent=activity.getIntent();
        int number=originNumber(activity);
        if(number<=0)return false;
        String thread=intent.getStringExtra(ORIGIN_THREAD);
        if(intent.getBooleanExtra(ORIGIN_DIRECT,false)&&FilterPosition.jumpToMediaResponse(thread,number)){
            activity.finish();return true;
        }
        // Native BBSUrlInfo produces a permalink ending in /1 for the first response.
        // Preserve its host/board/thread and replace only that response component.
        String url=thread.replaceFirst("/1(/?)(?=\\?|#|$)","/"+number+"$1");
        if(url.equals(thread)&&number!=1){
            Toast.makeText(activity,"元のレスのURLを取得できませんでした",Toast.LENGTH_SHORT).show();return true;
        }
        try{
            Intent open=new Intent(Intent.ACTION_VIEW,Uri.parse(url))
                    .setClassName(activity,"jp.syoboi.a2chMate.activity.ResListActivity");
            activity.startActivity(open);activity.finish();
        }catch(RuntimeException failure){
            Toast.makeText(activity,"元のレスを開けませんでした",Toast.LENGTH_SHORT).show();
        }
        return true;
    }
    static java.util.List<String> bodyLinks(CharSequence source) {
        StringBuilder text=new StringBuilder(XPostPreview.originalText(source));
        if(source instanceof android.text.Spanned){
            android.text.Spanned spans=(android.text.Spanned)source;
            android.text.style.URLSpan[] urls=spans.getSpans(0,text.length(),android.text.style.URLSpan.class);
            if(urls.length<=256){
                java.util.Arrays.sort(urls,(a,b)->Integer.compare(spans.getSpanStart(b),spans.getSpanStart(a)));
                int end=text.length();
                for(android.text.style.URLSpan span:urls){int from=spans.getSpanStart(span),to=spans.getSpanEnd(span);String url=span.getURL();
                    if(from>=0&&from<to&&to<=end&&url!=null&&url.length()<=8192){text.replace(from,to,url);end=from;}}
            }
        }
        return PreviewUrls.extract(text,128);
    }
    static ArrayList<String> links(Activity activity) {
        Intent intent=activity.getIntent();ArrayList<String> links=intent.getStringArrayListExtra(EXTRA);
        if(links==null)links=intent.getStringArrayListExtra("links");
        String selected=current(activity);boolean thread=intent.getBooleanExtra(THREAD_EXTRA,false);
        if(thread){
            // Our launch snapshot is immutable. Do not normalize thousands of URLs
            // again on every tap, gesture DOWN, or position counter update.
            ThreadGallery cached=THREAD_GALLERIES.get(intent);
            if(cached!=null&&cached.source==links&&Objects.equals(cached.selected,selected))return cached.links;
            ArrayList<String> result=MediaGallery.links(links,selected,4096);
            THREAD_GALLERIES.put(intent,new ThreadGallery(links,selected,result));return result;
        }
        return MediaGallery.links(links,selected);
    }
    static String current(Activity activity) {
        Intent intent=activity.getIntent();
        if(intent.getData()!=null)return PreviewUrls.normalize(intent.getDataString());
        ArrayList<String> links=intent.getStringArrayListExtra("links");int index=intent.getIntExtra("index",0);
        if(activity.getClass().getName().equals("jp.syoboi.a2chMate.activity.ImagesViewer2Activity")){
            Integer displayed=nativeIndex(activity);if(displayed!=null&&displayed>=0)index=displayed;
        }
        return links!=null&&index>=0&&index<links.size()?PreviewUrls.normalize(links.get(index)):null;
    }
    private static WeakReference<Activity> nativeOpening=new WeakReference<>(null);
    static void nativeOpening(Activity activity){nativeOpening=new WeakReference<>(activity);}
    /** Compose's screen-local ViewModelStore is separate from the Activity store. */
    public static void registerNativeModel(Object model){
        Activity activity=nativeOpening.get();
        if(activity==null||activity.isFinishing()||activity.isDestroyed()||model==null)return;
        try{
            java.lang.reflect.Field field=model.getClass().getDeclaredField("h");field.setAccessible(true);
            ArrayList<String> links=activity.getIntent().getStringArrayListExtra("links");
            if(links!=null&&links.equals(field.get(model)))MODELS.put(activity,new WeakReference<>(model));
        }catch(ReflectiveOperationException|RuntimeException ignored){}
    }
    private static Integer nativeIndex(Activity activity){
        // 191/226 keep their current page on the Activity. 242 uses a Compose
        // SavedStateHandle flow; the Intent and ViewModel.j are launch values.
        for(String name:new String[]{"f","o"})try{
            java.lang.reflect.Field field=activity.getClass().getDeclaredField(name);
            if(field.getType()==int.class){field.setAccessible(true);return field.getInt(activity);}
        }catch(ReflectiveOperationException ignored){}
        try{
            WeakReference<Object> cached=MODELS.get(activity);Object model=cached==null?null:cached.get();
            if(model==null){
                Object store=activity.getClass().getMethod("getViewModelStore").invoke(activity);
                for(java.lang.reflect.Field field:store.getClass().getDeclaredFields()){
                    if(!Map.class.isAssignableFrom(field.getType()))continue;
                    field.setAccessible(true);Object value=field.get(store);if(!(value instanceof Map))continue;
                    for(Object candidate:((Map<?,?>)value).values())if(candidate!=null&&candidate.getClass().getName().equals("jp.syoboi.a2chMate.activity.ImagesViewerViewModel")){model=candidate;break;}
                    if(model!=null)break;
                }
                if(model!=null)MODELS.put(activity,new WeakReference<>(model));
            }
            if(model!=null){
                java.lang.reflect.Field field=model.getClass().getDeclaredField("f");field.setAccessible(true);Object flow=field.get(model);
                java.lang.reflect.Method get=flow.getClass().getMethod("d");get.setAccessible(true);
                Object value=get.invoke(flow);if(value instanceof Number)return ((Number)value).intValue();
            }
        }catch(ReflectiveOperationException|RuntimeException ignored){}
        return pagerIndex(activity.getWindow().getDecorView());
    }
    private static Integer pagerIndex(View view){
        if(!view.isShown())return null;
        for(Class<?> type=view.getClass();type!=null;type=type.getSuperclass())
            if(type.getName().equals("androidx.viewpager.widget.ViewPager")||type.getName().equals("androidx.viewpager2.widget.ViewPager2"))
                try{return ((Number)view.getClass().getMethod("getCurrentItem").invoke(view)).intValue();}catch(Exception ignored){}
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){Integer found=pagerIndex(group.getChildAt(i));if(found!=null)return found;}}
        return null;
    }
    static Intent destination(Activity activity,ArrayList<String> links,int index) {
        String url=links.get(index);Intent intent=new Intent();ArrayList<String> nativeLinks=new ArrayList<>(links);int nativeIndex=index;
        if(activity.getIntent().getExtras()!=null)intent.putExtras(activity.getIntent().getExtras());
        // Shared-element names belong to the original thumbnail row, not this
        // new page or its expanded/reindexed native image list.
        intent.removeExtra("sharedElements");
        if(GifAutoFetchPolicy.supported(url)&&!VideoViewerSettings.nativeGif(activity))intent.setClass(activity,GifViewerActivity.class).setData(Uri.parse(url));
        else if(DirectVideoUrls.supported(url)&&!VideoViewerSettings.nativeVideo(activity)) {
            intent.setData(Uri.parse(url));
            boolean internal=intent.getBooleanExtra(THREAD_EXTRA,false)
                    &&VideoViewerSettings.threadVideoPolicy(activity)==VideoViewerSettings.THREAD_VIDEO_INTERNAL;
            if (VideoPlaybackDestination.supported(activity) && VideoPlaybackDestination.external(activity)&&!internal) VideoPlaybackDestination.route(intent, activity);
            else intent.setClass(activity,VideoViewerActivity.class);
        }
        else {
            intent.setClassName(activity,"jp.syoboi.a2chMate.activity.ImagesViewer2Activity");
            // The native pager eagerly loads neighbours. Give it only still images;
            // our separate list keeps GIF/video neighbours without duplicate transfers.
            nativeLinks.clear();for(String item:links)
                if((!GifAutoFetchPolicy.supported(item)||VideoViewerSettings.nativeGif(activity))
                        &&(!DirectVideoUrls.supported(item)||VideoViewerSettings.nativeVideo(activity)))nativeLinks.add(item);
            nativeIndex=nativeLinks.indexOf(url);
        }
        return intent.putStringArrayListExtra(EXTRA,new ArrayList<>(links))
                .putStringArrayListExtra("links",nativeLinks).putExtra("index",nativeIndex);
    }
    /** Native pager contains only media ChMate can load. Its label must still
     * index the complete mixed-media gallery used by our swipe gesture. */
    public static void setNativeCounter(TextView view,CharSequence nativeLabel){
        CharSequence label=nativeLabel;
        try{
            android.content.Context context=view.getContext();
            for(int depth=0;depth<16&&context instanceof android.content.ContextWrapper&&!(context instanceof Activity);depth++){
                android.content.Context base=((android.content.ContextWrapper)context).getBaseContext();if(base==context)break;context=base;
            }
            if(context instanceof Activity){
                Activity activity=(Activity)context;Intent intent=activity.getIntent();
                ArrayList<String> gallery=intent.getStringArrayListExtra(EXTRA),nativeLinks=intent.getStringArrayListExtra("links");
                if(gallery!=null&&nativeLinks!=null&&nativeLabel!=null){
                    java.util.regex.Matcher page=java.util.regex.Pattern.compile("^\\s*([0-9]+)\\s*/\\s*[0-9]+\\s*$").matcher(nativeLabel);
                    if(page.matches()){
                        // The native callback formats the next page before updating
                        // its Activity field / pager; use the label's own index.
                        int index=Integer.parseInt(page.group(1))-1;
                        if(index>=0&&index<nativeLinks.size()){
                            String selected=PreviewUrls.normalize(nativeLinks.get(index));
                            ArrayList<String> all=MediaGallery.links(gallery,selected,intent.getBooleanExtra(THREAD_EXTRA,false)?4096:128);
                            int position=all.indexOf(selected);
                            if(position>=0)label=(position+1)+"/"+all.size();
                        }
                    }
                }
            }
        }catch(RuntimeException ignored){/* Leave native count intact for unknown media. */}
        view.setText(label);
    }
    static String counter(Activity activity) {
        ArrayList<String> links=links(activity);return links.size()>1?" · "+(links.indexOf(current(activity))+1)+"/"+links.size():"";
    }
    static boolean move(Activity activity,int step) {
        return move(activity,step,current(activity),false);
    }
    static int adjacentMediaIndex(ArrayList<String> links,int current,int step,boolean skipVideo){
        int next=current+step;
        if(step!=0&&skipVideo)
            while(next>=0&&next<links.size()&&DirectVideoUrls.supported(links.get(next)))next+=step;
        return next;
    }
    private static boolean move(Activity activity,int step,String selected,boolean closeAtEdge){
        return move(activity,step,selected,closeAtEdge,false);
    }
    private static boolean move(Activity activity,int step,String selected,boolean closeAtEdge,boolean sameResponse){
        ArrayList<String> links=links(activity);int current=links.indexOf(selected);
        if(current<0)return false;
        boolean skipVideo=activity.getIntent().getBooleanExtra(THREAD_EXTRA,false)
                &&VideoViewerSettings.threadVideoPolicy(activity)==VideoViewerSettings.THREAD_VIDEO_SKIP;
        int next=adjacentMediaIndex(links,current,step,skipVideo);
        if(sameResponse){
            Intent origin=activity.getIntent();
            String[] urls=origin.getStringArrayExtra(ORIGIN_URLS);
            int[] numbers=origin.getIntArrayExtra(ORIGIN_NUMBERS);
            int response=responseFor(urls,numbers,selected);
            if(response<=0)return false;
            java.util.HashSet<String> sameResponseUrls=new java.util.HashSet<>();
            for(int i=0;i<urls.length;i++)if(numbers[i]==response)sameResponseUrls.add(urls[i]);
            while(next>=0&&next<links.size()&&!sameResponseUrls.contains(links.get(next)))
                next=adjacentMediaIndex(links,next,step,skipVideo);
        }
        if(next<0||next>=links.size()){
            if(closeAtEdge)activity.finish();
            return closeAtEdge;
        }
        Intent target=destination(activity,links,next);
        activity.startActivity(target);
        if(target.getComponent()==null||!ExternalVideoPlaybackActivity.class.getName().equals(target.getComponent().getClassName()))activity.finish();
        activity.overridePendingTransition(0,0);return true;
    }
    private static int responseFor(String[] urls,int[] numbers,String url){
        if(url==null||urls==null||numbers==null||urls.length!=numbers.length)return 0;
        for(int i=0;i<urls.length;i++)if(url.equals(urls[i]))return numbers[i];
        return 0;
    }
    private static final java.util.Map<Activity,MediaViewerBackGesture> STILL_BACK=new java.util.WeakHashMap<>();
    public static boolean onNativeTouch(Activity activity,MotionEvent event) {
        if(event.getActionMasked()==MotionEvent.ACTION_DOWN)STILL_BACK.remove(activity);
        if(event.getActionMasked()==MotionEvent.ACTION_DOWN&&NativeImagePaging.enabled(activity)&&!NativeImagePaging.mixed(activity)
                &&!activity.getIntent().getBooleanExtra(THREAD_EXTRA,false)){
            SWIPES.remove(activity);return false; // The native-only hook turns the page in place.
        }
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                && !activity.getIntent().getBooleanExtra(THREAD_EXTRA,false)) {
            Intent intent = activity.getIntent();
            ArrayList<String> gallery = intent.getStringArrayListExtra(EXTRA);
            if (gallery == null) gallery = intent.getStringArrayListExtra("links");
            if (!MediaGallery.needsExternalPaging(gallery,VideoViewerSettings.nativeGif(activity),VideoViewerSettings.nativeVideo(activity))) {
                // Legacy 191/226 also own their still-image paging and close gestures.
                // The mixed-media handler must not cancel their native drag-to-close.
                SWIPES.remove(activity);
                if(!zoomed(activity.getWindow().getDecorView())&&!controlAt(activity.getWindow().getDecorView(),event.getRawX(),event.getRawY())){
                    MediaViewerBackGesture back=new MediaViewerBackGesture(activity);
                    STILL_BACK.put(activity,back);back.dispatch(event);
                }
                return false;
            }
        }
        MediaViewerBackGesture back=STILL_BACK.get(activity);
        if(back!=null){
            boolean handled=back.dispatch(event);
            int action=event.getActionMasked();
            if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL||event.getPointerCount()>1)STILL_BACK.remove(activity);
            return handled;
        }
        return onTouch(activity,event,null);
    }
    private static boolean hasNativeStillPager(Activity activity) {
        try {
            Class.forName("jp.syoboi.a2chMate.activity.ImagesViewerViewModel",false,activity.getClassLoader());
            return true;
        } catch (ClassNotFoundException legacy) { return false; }
    }
    static boolean onTouch(Activity activity,MotionEvent event,View surface) {
        int action=event.getActionMasked();Swipe swipe=SWIPES.get(activity);
        // Validate installation/version once per gesture, not on every MOVE frame.
        if(action!=MotionEvent.ACTION_DOWN&&swipe==null)return false;
        boolean dedicated=activity instanceof VideoViewerActivity||activity instanceof GifViewerActivity;
        boolean doubleBack=dedicated&&VideoViewerSettings.prefs(activity).getBoolean(MediaViewerBackGesture.DOUBLE_BACK,false);
        boolean paging=!NativeImagePaging.disabled(activity)&&Haiagaru.mediaViewerAvailable()
                &&VideoViewerSettings.prefs(activity).getBoolean(activity.getIntent().getBooleanExtra(THREAD_EXTRA,false)
                        ?VideoViewerSettings.THREAD_MEDIA:VideoViewerSettings.MEDIA_SWIPE,!activity.getIntent().getBooleanExtra(THREAD_EXTRA,false));
        if(!paging&&!doubleBack){
            SWIPES.remove(activity);return false;
        }
        if(swipe!=null&&swipe.cancelling)return false;
        if(action==MotionEvent.ACTION_DOWN){
            boolean canPage=paging&&links(activity).size()>=2;
            if(!canPage&&!doubleBack)return false;
            swipe=new Swipe();swipe.canPage=canPage;swipe.selected=current(activity);swipe.x=event.getRawX();swipe.y=event.getRawY();
            swipe.splitAxes=activity.getIntent().getBooleanExtra(THREAD_EXTRA,false)
                    &&OptionalRuntimeAssets.supported(activity)
                    &&VideoViewerSettings.prefs(activity).getBoolean(VideoViewerSettings.THREAD_SPLIT_AXES,false);
            swipe.custom=!swipe.splitAxes&&NativeImagePaging.enabled(activity);
            if(swipe.custom){
                android.content.SharedPreferences prefs=VideoViewerSettings.prefs(activity);
                swipe.next=NativeImagePaging.direction(prefs,NativeImagePaging.NEXT);
                swipe.previous=NativeImagePaging.direction(prefs,NativeImagePaging.PREVIOUS);
                swipe.horizontalPriority=true;
            }
            Rect bounds=new Rect();View area=surface!=null?surface:activity.getWindow().getDecorView();
            swipe.blocked=!area.getGlobalVisibleRect(bounds)||!bounds.contains((int)swipe.x,(int)swipe.y)
                    ||controlAt(activity.getWindow().getDecorView(),swipe.x,swipe.y)
                    ||activity instanceof VideoViewerActivity&&((VideoViewerActivity)activity).isVideoToolbarTouch(swipe.x,swipe.y)
                    ||surface==null&&zoomed(activity.getWindow().getDecorView());
            if(!swipe.blocked){swipe.back=new MediaViewerBackGesture(activity,activity::finish,dedicated);swipe.back.dispatch(event);}
            SWIPES.put(activity,swipe);return false;
        }
        if(swipe==null)return false;
        if(event.getPointerCount()>1||action==MotionEvent.ACTION_POINTER_DOWN){swipe.blocked=true;return swipe.dragging;}
        if(action==MotionEvent.ACTION_CANCEL){SWIPES.remove(activity);return false;}
        if(swipe.blocked){if(action==MotionEvent.ACTION_UP)SWIPES.remove(activity);return swipe.dragging;}
        float dx=event.getRawX()-swipe.x,dy=event.getRawY()-swipe.y;
        float threshold=Math.max(48,48*activity.getResources().getDisplayMetrics().density);
        int axis=NativeImagePaging.axis(dx,dy,ViewConfiguration.get(activity).getScaledTouchSlop());
        boolean pageFlick=swipe.canPage&&(swipe.splitAxes&&axis!=0
                ||swipe.horizontalPriority&&NativeImagePaging.step(axis,swipe.next,swipe.previous)!=0);
        if(!pageFlick&&swipe.back!=null&&swipe.back.dispatch(event)){SWIPES.remove(activity);return true;}
        if(!swipe.canPage){if(action==MotionEvent.ACTION_UP)SWIPES.remove(activity);return false;}
        boolean backPriority=!pageFlick&&swipe.back!=null&&swipe.back.active();
        // Whole-thread paging has the same four directions in every version.
        // The configured native Back recognizer above still gets first refusal.
        int step=swipe.custom?NativeImagePaging.step(NativeImagePaging.axis(dx,dy,threshold),swipe.next,swipe.previous)
                :MediaGallery.gestureStep(dx,dy,threshold,
                activity.getIntent().getBooleanExtra(THREAD_EXTRA,false));
        boolean sameResponse=swipe.splitAxes&&(axis==NativeImagePaging.LEFT||axis==NativeImagePaging.RIGHT);
        // The Back recognizer has its own event stream. Cancel the native canvas
        // even while it is active, or 242 may dismiss before a non-Back swipe can
        // page. Keep forwarding events to Back above until its result is known.
        boolean claim=swipe.custom?NativeImagePaging.axis(dx,dy,ViewConfiguration.get(activity).getScaledTouchSlop())!=0:step!=0;
        if(action==MotionEvent.ACTION_MOVE&&claim&&!swipe.dragging){
            swipe.dragging=true;swipe.cancelling=true;MotionEvent cancel=MotionEvent.obtain(event);cancel.setAction(MotionEvent.ACTION_CANCEL);
            try{activity.dispatchTouchEvent(cancel);}finally{cancel.recycle();swipe.cancelling=false;}
        }
        if(action==MotionEvent.ACTION_UP){
            SWIPES.remove(activity);if(swipe.dragging||backPriority&&step!=0){
                if(step!=0){
                    if(backPriority){
                        final Swipe completed=swipe;
                        // Native recognizers post completion to the main Handler.
                        activity.getWindow().getDecorView().post(()->{
                            if(!completed.back.returned()&&!activity.isFinishing()&&!activity.isDestroyed())move(activity,step,completed.selected,completed.custom,sameResponse);
                        });
                    }else move(activity,step,swipe.selected,swipe.custom,sameResponse);
                }return true;}
        }
        return swipe.dragging;
    }
    static boolean controlAt(View view,float x,float y) {
        Rect rect=new Rect();if(!view.isShown()||!view.getGlobalVisibleRect(rect)||!rect.contains((int)x,(int)y))return false;
        if(view instanceof Button||view instanceof ImageButton||view instanceof SeekBar||view instanceof EditText)return true;
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)if(controlAt(group.getChildAt(i),x,y))return true;}
        return false;
    }
    static boolean zoomed(View view) {
        if(!view.isShown())return false;
        // All three native canvases are FrameLayouts, so the ImageView API below
        // cannot detect their zoom. Field bindings differ; the policy is shared.
        String type=view.getClass().getName();
        boolean v191=type.equals("o.qhbExternalSyntheticLambda0"),v226=type.equals("o.TTVideoLandingPageActivity4"),v242=type.equals("o.zzbfo");
        if(v191||v226||v242)try{
            java.lang.reflect.Field current=NativeFields.find(view.getClass(),v242?"mScale":v191?"C":"D"),
                    minimum=NativeFields.find(view.getClass(),v242?"startScale":v191?"B":"C"),
                    fit=NativeFields.find(view.getClass(),v242?"mFitScale":"aa");
            // Fitting a small image to the window may enlarge it automatically.
            if(ImageZoomState.zoomed(current.getFloat(view),minimum.getFloat(view),fit.getFloat(view)))return true;
        }catch(ReflectiveOperationException ignored){}
        if(view instanceof ImageView)try{
            java.lang.reflect.Method scale=view.getClass().getMethod("getScale");
            java.lang.reflect.Method minimum=view.getClass().getMethod("getMinimumScale");
            if(((Number)scale.invoke(view)).floatValue()>((Number)minimum.invoke(view)).floatValue()+0.01f)return true;
        }catch(ReflectiveOperationException ignored){}
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)if(zoomed(group.getChildAt(i)))return true;}
        return false;
    }
    private MediaViewerNavigation(){}
}
