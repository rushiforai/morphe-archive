package app.morphe.extension.chmate;

import android.content.Context;
import java.lang.reflect.Field;
import java.util.*;

/** Display copies only; native STATE_DROP or positively confirmed official archive status. */
public final class HiddenDroppedThreads {
    static final String KEY="hideDroppedHomeThreads";
    static final String DRAFTS="hideDroppedDrafts",SENT="hideDroppedSent";
    // 191/226 use native HOME mode 100; 242 uses 103. Keep the build split
    // here because history, visibility and deletion projections all consult it.
    private static volatile int nativeHistoryModeState;
    private static final Map<String,Boolean> nativeStatus=new LinkedHashMap<>();
    private static final List<Original> originals=new ArrayList<>();
    private static final android.os.Handler MAIN=new android.os.Handler(android.os.Looper.getMainLooper());
    private static final Map<List<?>,FilterPass> passes=new IdentityHashMap<>();
    private static boolean clearPosted;
    private static final class FilterPass {
        final List<?> identities,result;final int mode,flags;
        FilterPass(List<?> source,List<?> result,int mode,int flags){
            identities=new ArrayList<>(source);this.result=result;this.mode=mode;this.flags=flags;
        }
        boolean matches(List<?> source,int m,int f){
            if(mode!=m||flags!=f||identities.size()!=source.size())return false;
            Iterator<?> it=identities.iterator();for(Object row:source)if(row!=it.next())return false;
            return true;
        }
    }
    private static final class Original {
        final java.lang.ref.WeakReference<Object> wrapper;final int mode;List<?> source;
        Original(Object w,List<?> s,int m){wrapper=new java.lang.ref.WeakReference<>(w);source=s;mode=m;}
    }
    static boolean option(String key){Context c=Haiagaru.applicationContextForExtension();return c!=null&&c.getSharedPreferences(WacchoiSearchOptions.PREFS,0).getBoolean(key,false);}
    static boolean enabled(){return option(KEY);}
    static boolean anyEnabled(){return enabled()||option(DRAFTS)||option(SENT);}
    private static int nativeHistoryMode(){
        int state=nativeHistoryModeState;if(state!=0)return state==1?100:state==2?103:0;
        Context context=Haiagaru.applicationContextForExtension();if(context==null)return 0;
        String version=RuntimeVersion.get(context);
        int resolved=version!=null&&(version.startsWith("0.8.10.191")||version.startsWith("0.8.10.226"))?1
                :version!=null&&(version.startsWith("0.8.10.241")||version.startsWith("0.8.10.242"))?2:3;
        synchronized(HiddenDroppedThreads.class){if(nativeHistoryModeState==0)nativeHistoryModeState=resolved;state=nativeHistoryModeState;}
        return state==1?100:state==2?103:0;
    }
    static boolean historyMode(int mode){int nativeMode=nativeHistoryMode();return nativeMode!=0&&Math.abs(mode)==nativeMode;}
    static boolean active(int mode){return Math.abs(mode)==104?option(DRAFTS)||option(SENT):enabled();}
    static boolean target(int mode){int id=Math.abs(mode);return id==101||id==102||id==104||historyMode(mode);}
    static Object postData(Object row)throws Exception{
        if(row==null)return null;String name=row.getClass().getName(),field;
        if(name.equals("o.onAdDisplayed$Keep"))field="b";
        else if(name.equals("o.Yy2$ActivityResult")||name.equals("o.getAvailabilityStatus$read"))field="d";
        else return null;
        Field f=row.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(row);
    }
    static String postUrl(Object post)throws Exception{return (String)post.getClass().getField(post.getClass().getName().equals("o.n7a")?"g":"n").get(post);}
    static boolean sent(Object post)throws Exception{
        return postedAt(post)>0;
    }
    private static long postedAt(Object post)throws ReflectiveOperationException{
        String name=post.getClass().getName();
        return post.getClass().getField(name.equals("o.n7a")?"a":name.equals("o.setBorderWidth")?"g":"j").getLong(post);
    }
    private static final java.util.regex.Pattern THREAD_PATH =
            java.util.regex.Pattern.compile("(/test/read\\.cgi/[^/]+/[0-9]{9,11})(?:/.*)?");
    private static final java.util.regex.Pattern LEGACY_HOST =
            java.util.regex.Pattern.compile("\\.(?:2ch\\.net|5ch\\.net)$");

    static String threadKey(String url){
        if (url == null) return null;
        try {
            java.net.URI u = java.net.URI.create(url);
            String host = u.getHost(), path = u.getPath();
            if (host == null || path == null) return null;
            java.util.regex.Matcher match = THREAD_PATH.matcher(path);
            if (!match.matches()) return null;
            return LEGACY_HOST.matcher(host.toLowerCase(Locale.ROOT)).replaceFirst(".5ch.io") + match.group(1);
        } catch (IllegalArgumentException invalid) { return null; }
    }
    private static boolean knownPostDrop(Object post)throws Exception{
        String url=postUrl(post),key=threadKey(url);Boolean known;
        synchronized(nativeStatus){known=key==null?null:nativeStatus.get(key);}
        return Boolean.TRUE.equals(known)||DroppedThreadStatus.droppedUrl(url);
    }
    private static boolean rememberNativeDrop(String key) {
        synchronized (nativeStatus) {
            if (nativeStatus.containsKey(key)) return false;
            if (nativeStatus.size() >= 4096) nativeStatus.remove(nativeStatus.keySet().iterator().next());
            nativeStatus.put(key, true);
            return true;
        }
    }

    static boolean rememberNativeAlias(String key, String url) {
        String alias = threadKey(url);
        synchronized (nativeStatus) {
            return nativeStatus.containsKey(key) && alias != null && rememberNativeDrop(alias);
        }
    }

    private static boolean knownThreadDrop(String key) {
        synchronized (nativeStatus) { return Boolean.TRUE.equals(nativeStatus.get(key)); }
    }

    private static boolean postHeading(Object row){
        if(row==null)return false;
        String name=row.getClass().getName();
        String method=name.startsWith("o.onAdDisplayed$")?"e":name.startsWith("o.Yy2$")?"d":"b";
        if(!(name.equals("o.onAdDisplayed$write")||name.equals("o.Yy2$ComponentActivity")
                ||name.equals("o.Yy2$write")||name.equals("o.getAvailabilityStatus$IconCompatParcelizer")
                ||name.equals("o.getAvailabilityStatus$RemoteActionCompatParcelizer")))return false;
        try{
            String text=(String)row.getClass().getMethod(method).invoke(row);
            return "下書き".equals(text)||"送信済み".equals(text)||"書き込んだスレ".equals(text)
                    ||"Drafts".equals(text)||"Sent".equals(text)||"Posted threads".equals(text);
        }catch(Exception ignored){return false;}
    }
    static boolean timeHeading(Object row){
        if(row==null)return false;String name=row.getClass().getName();
        return name.equals("o.onAdDisplayed$write")
                ||name.equals("o.Yy2$ComponentActivity")||name.equals("o.getAvailabilityStatus$RemoteActionCompatParcelizer");
    }
    static void removeEmptyTimeHeadings(List<?> rows){
        if(rows==null||rows.isEmpty())return;
        // A ChMate history heading and a user-created category can share the same
        // native row class. Only prune relative-time headings. A section ends at
        // the next heading of any kind: rows below a custom category must not make
        // an empty "N分前" section look populated.
        int write = 0;
        for (int i = 0, size = rows.size(); i < size; i++) {
            Object row = rows.get(i);
            if (relativeTimeHeading(row)) {
                String next = i + 1 < size ? HomeThreadOrder.key(rows.get(i + 1)) : null;
                if (next == null || next.startsWith("board\n")) continue;
            }
            if (write != i) copyRow(rows, write, i);
            write++;
        }
        if (write < rows.size()) rows.subList(write, rows.size()).clear();
    }

    private static <T> void copyRow(List<T> rows, int to, int from) {
        rows.set(to, rows.get(from));
    }

    private static final java.util.regex.Pattern RELATIVE_TIME = java.util.regex.Pattern.compile(
            "(?:[0-9０-９]+|[一二三四五六七八九十]+|数)\\s*(?:秒|分|時間|日|週間|か月|ヶ月|年)前");

    private static boolean relativeTimeHeading(Object row){
        if(!timeHeading(row))return false;
        String text=HomeThreadOrder.label(row).trim();
        return RELATIVE_TIME.matcher(text).matches();
    }
    static boolean dropped(Object row)throws Exception{
        if(row==null)return false;
        if (ManualDroppedThreads.contains(Haiagaru.applicationContextForExtension(), HomeThreadOrder.key(row)))
            return true;
        return nativeDropped(row);
    }
    private static boolean nativeDropped(Object row)throws ReflectiveOperationException{
        if(row==null)return false;
        String name=row.getClass().getName();String field;
        if(name.equals("o.onAdDisplayed$setIcon"))field="o";
        else if(name.equals("o.Yy2$open")||name.equals("o.getAvailabilityStatus$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ"))field="l";
        else return false;
        Field state=NativeFields.find(row.getClass(),field);
        return (state.getInt(row)&1)!=0;
    }
    static List<?> filter(List<?> source,int mode){
        return filter(source,mode,active(mode));
    }
    static List<?> filter(List<?> source,int mode,boolean active){
        if(source==null||!target(mode)||!active)return source;
        if(android.os.Looper.myLooper()!=android.os.Looper.getMainLooper())return filterRows(source,mode);
        int flags=Math.abs(mode)==104?(option(SENT)?1:0)|(option(DRAFTS)?2:0):0;
        FilterPass pass=passes.get(source);
        if(pass!=null&&pass.matches(source,mode,flags))return pass.result;
        List<?> result=filterRows(source,mode);
        if(passes.size()<16)passes.put(source,new FilterPass(source,result,mode,flags));
        if(!clearPosted){clearPosted=true;MAIN.post(()->{passes.clear();clearPosted=false;});}
        return result;
    }
    private static List<?> filterRows(List<?> source,int mode){
        try{
            Context context=Haiagaru.applicationContextForExtension();
            boolean posted = Math.abs(mode) == 104;
            boolean hideSent = posted && option(SENT);
            boolean hideDrafts = posted && option(DRAFTS);
            IdentityHashMap<Object, String> keys = new IdentityHashMap<>();
            // Native evidence from another copy of the same row is available immediately.
            for (Object row : source) {
                String key = HomeThreadOrder.key(row);
                if (key == null || key.startsWith("board\n")) continue;
                keys.put(row, key);
                try {
                    if (nativeDropped(row)) {
                        rememberNativeDrop(key);
                        DroppedThreadStatus.rememberNativeAlias(key, row);
                    }
                } catch (ReflectiveOperationException ignored) { /* Unknown row. */ }
            }
            ArrayList<Object> out = new ArrayList<>(source.size());
            for (Object row : source) {
                boolean hide = false;
                try {
                    Object post = posted ? postData(row) : null;
                    if (post != null) hide = (sent(post) ? hideSent : hideDrafts) && knownPostDrop(post);
                    else if (!posted || hideSent) {
                        String key = keys.get(row);
                        hide = nativeDropped(row) || knownThreadDrop(key) || ManualDroppedThreads.contains(context, key)
                                || DroppedThreadStatus.dropped(row, key);
                    }
                } catch (Exception error) {
                    android.util.Log.w("Haiagaru", "DAT-drop row left unchanged", error);
                }
                if (!hide) out.add(row);
            }
            if(Math.abs(mode)==104&&out.size()!=source.size()){
                removeEmptyPostHeadings(out);
            }
            if(historyMode(mode)&&out.size()!=source.size())removeEmptyTimeHeadings(out);
            return out.size()==source.size()?source:out;
        }
        catch(Exception error){android.util.Log.w("Haiagaru","DAT-drop display filter left unchanged",error);return source;}
    }
    static void removeEmptyPostHeadings(List<?> rows){
        boolean hasPosts=false;
        for(int i=rows.size()-1;i>=0;i--){
            if(postHeading(rows.get(i))){
                if(!hasPosts)rows.remove(i);
                hasPosts=false;
            }else hasPosts=true;
        }
    }

    // Native legacy list wrappers are recreated during sorting. Remember their source to restore OFF.
    static List<?> source(Object wrapper,List<?> fallback){synchronized(originals){for(Original o:originals)if(o.wrapper.get()==wrapper)return o.source;return fallback;}}
    static void removeRememberedHistoryThread(String board,long threadId){
        removeRememberedThread(board,threadId,false,false);
    }
    static void removeRememberedThread(String board,long threadId,boolean fullDeletion,boolean legacy){
        if(board==null||threadId<=0)return;
        synchronized(originals){
            originals.removeIf(o->o.wrapper.get()==null);
            IdentityHashMap<List<?>,List<?>> changed=new IdentityHashMap<>();
            for(Original original:originals){
                List<?> source=original.source;
                if(!(fullDeletion?BrowsingHistory.fullDeleteMode(original.mode,legacy):historyMode(original.mode)))continue;List<?> replacement=changed.get(source);
                if(replacement==null){
                    ArrayList<Object> kept=new ArrayList<>(source.size());boolean removed=false;
                    for(Object row:source){if(historyThread(row,board,threadId))removed=true;else kept.add(row);}
                    if(removed&&HomeThreadOrder.logicalMode(original.mode)==104)removeEmptyPostHeadings(kept);
                    if(removed&&historyMode(original.mode))removeEmptyTimeHeadings(kept);
                    replacement=removed?kept:source;changed.put(source,replacement);
                }
                original.source=replacement;
            }
        }
    }
    /** Remove an already-deleted history row from the live legacy adapter list. */
    static void removeLiveHistoryThread(Object fragment,String board,long threadId)throws Exception{
        if(fragment==null||board==null||threadId<=0)return;
        Field adapterField=fragment.getClass().getDeclaredField("e");adapterField.setAccessible(true);
        Object adapter=adapterField.get(fragment);
        if(adapter==null)return;
        Field rowsField=adapter.getClass().getDeclaredField("j");rowsField.setAccessible(true);
        Object value=rowsField.get(adapter);
        if(!(value instanceof List))return;
        removeHistoryRows((List<?>)value,board,threadId);
        removeEmptyTimeHeadings((List<?>)value);
    }
    public static int removeHistoryRows(List<?> rows,String board,long threadId){
        if(rows==null||threadId<=0)return 0;int removed=0;
        for(int i=rows.size()-1;i>=0;i--)if(historyThread(rows.get(i),board,threadId)){rows.remove(i);removed++;}
        return removed;
    }
    static String uniqueHistoryBoard(Object fragment,long threadId){
        if(threadId<=0)return null;
        HashSet<String> boards=new HashSet<>();
        try{
            Object adapter=field(fragment,"e").get(fragment);
            if(adapter!=null)for(String name:new String[]{"j","i","g"})try{
                Object value=field(adapter,name).get(adapter);if(value instanceof List)collectHistoryBoards((List<?>)value,threadId,boards);
            }catch(Exception ignored){}
        }catch(Exception ignored){}
        synchronized(originals){for(Original original:originals)if(historyMode(original.mode))collectHistoryBoards(original.source,threadId,boards);}
        return boards.size()==1?boards.iterator().next():null;
    }
    private static Field field(Object owner,String name)throws Exception{
        Field value=owner.getClass().getDeclaredField(name);value.setAccessible(true);return value;
    }
    private static void collectHistoryBoards(List<?> rows,long threadId,Set<String> boards){
        if(rows==null)return;
        String suffix="\n"+threadId;
        for(Object row:rows){
            String key=HomeThreadOrder.key(row);
            if(key!=null&&key.endsWith(suffix))boards.add(key.substring(0,key.length()-suffix.length()));
        }
    }
    static void remember(Object wrapper,List<?> source,int mode){
        synchronized(originals){originals.removeIf(o->o.wrapper.get()==null||o.wrapper.get()==wrapper);if(originals.size()>=64)originals.remove(0);originals.add(new Original(wrapper,source,mode));}
    }
    private static boolean historyThread(Object row,String board,long threadId){
        String key=HomeThreadOrder.key(row);
        return key!=null&&key.endsWith("\n"+threadId)
                &&(board==null||key.equals(board+"\n"+threadId));
    }
    private HiddenDroppedThreads(){}
}
