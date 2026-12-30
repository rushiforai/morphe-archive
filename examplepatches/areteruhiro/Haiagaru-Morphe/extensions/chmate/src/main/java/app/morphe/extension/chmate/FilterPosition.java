package app.morphe.extension.chmate;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ListAdapter;
import android.widget.ListView;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/** One bounded, filter-specific anchor restoration; never changes filtering or network requests. */
public final class FilterPosition {
    static final String DELAYED_SNAPSHOT="filterDelayedPositionSnapshot";
    static boolean delayedSnapshot(){return FeatureSwitches.enabled(DELAYED_SNAPSHOT,true);}
    private static final ArrayList<WeakReference<Object>> fragments = new ArrayList<>();
    private static final WeakHashMap<View, Pending> pending = new WeakHashMap<>();
    private static final WeakHashMap<View, Origin> unfiltered = new WeakHashMap<>();
    private static final class Origin {
        final List<Object> rows;
        final int anchor, offset;
        final String thread;
        Origin(Pending pending) throws Exception { rows=pending.lazySnapshot ? pending.rows() : pending.before; anchor=pending.anchor; offset=pending.offset; thread=pending.thread; }
    }
    private static final java.util.HashMap<Class<?>, Field> responseFields = new java.util.HashMap<>();
    private FilterPosition() {}

    public static void register(Object fragment) {
        PopularReplies.register(fragment);
        fragments.removeIf(ref -> ref.get() == null || ref.get() == fragment);
        fragments.add(new WeakReference<>(fragment));
    }

    static Object currentThread(android.app.Activity activity,String url){
        for(int i=fragments.size()-1;i>=0;i--){Object fragment=fragments.get(i).get();if(fragment==null)continue;
            try{if(Haiagaru.toolbarActivity(fragment)!=activity)continue;
                String version=activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionName;
                if(url.equals(NativeThreadContext.url(NativeThreadContext.board(fragment,version),version,1)))return fragment;
            }catch(Exception ignored){}
        }return null;
    }
    static void dismissPostingPopups(String url, View editor) {
        String target = HiddenNgUnread.key(url);
        if (target == null) return;
        try {
            android.content.Context context = editor.getContext();
            String version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            for (int i = fragments.size() - 1; i >= 0; i--) {
                Object fragment = fragments.get(i).get();
                if (fragment == null) continue;
                View root = (View) fragment.getClass().getMethod("getView").invoke(fragment);
                if (root == null || !root.isAttachedToWindow()) continue;
                Object board = NativeThreadContext.board(fragment, version);
                if (!target.equals(HiddenNgUnread.key(NativeThreadContext.url(board, version, 1)))) continue;
                dismissPopups(fragment, version);
                return;
            }
        } catch (Exception error) {
            Log.w("Haiagaru", "Unable to close reply popups before posting", error);
        }
    }

    static int dismissPopups(Object fragment, String version) throws ReflectiveOperationException {
        String field, method;
        switch (version) {
            case "0.8.10.191 dev": field = "ag"; method = "d"; break;
            case "0.8.10.226 dev": field = "ac"; method = "a"; break;
            case "0.8.10.242 dev": field = "s"; method = "b"; break;
            default: return 0;
        }
        Object stack = NativeFields.find(fragment.getClass(), field).get(fragment);
        if (stack == null) return 0;
        Method dismiss = stack.getClass().getMethod(method);
        dismiss.setAccessible(true);
        int dismissed = 0;
        while (dismissed < 64 && Boolean.TRUE.equals(dismiss.invoke(stack))) dismissed++;
        return dismissed;
    }

    static ThreadTarget currentVisibleThread(){
        for(int i=fragments.size()-1;i>=0;i--){Object fragment=fragments.get(i).get();if(fragment==null)continue;
            try{
                View root=(View)fragment.getClass().getMethod("getView").invoke(fragment);
                if(root==null||!root.isShown())continue;
                android.app.Activity activity=Haiagaru.toolbarActivity(fragment);if(activity==null||activity.isFinishing())continue;
                String version=activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionName;
                Object board=NativeThreadContext.board(fragment,version);if(board==null)continue;
                String url=NativeThreadContext.url(board,version,1);if(url==null)continue;
                java.util.regex.Matcher id=java.util.regex.Pattern.compile("(?:/|=)([0-9]{6,24})(?:/|\\?|#|&|$)").matcher(url);
                long threadId=-1;while(id.find())threadId=Long.parseLong(id.group(1));
                if(threadId>0)return new ThreadTarget(fragment,activity,board.toString(),threadId,HiddenNgUnread.key(url));
            }catch(Exception ignored){}
        }
        return null;
    }
    static final class ThreadTarget{
        final Object fragment;
        final android.app.Activity activity;final String board;final long threadId;final String ngKey;
        ThreadTarget(Object fragment,android.app.Activity activity,String board,long threadId,String ngKey){
            this.fragment=fragment;this.activity=activity;this.board=board;this.threadId=threadId;this.ngKey=ngKey;
        }

        void refreshNgAfterRegistration() {
            if (!"0.8.10.226 dev".equals(RuntimeVersion.get(activity))) return;
            ThreadTarget visible = currentVisibleThread();
            if (visible == null || visible.fragment != fragment || threadId != visible.threadId
                    || !board.equals(visible.board)) return;
            try {
                Object adapter = NativeFields.find(fragment.getClass(), "h").get(fragment);
                if (adapter == null || !adapter.getClass().getName().equals("o.listener")) return;
                // The 226 ID popup recompiles its native NG matchers with b(true).
                Method rebuild = adapter.getClass().getMethod("b", boolean.class);
                rebuild.invoke(adapter, true);
            } catch (ReflectiveOperationException | RuntimeException error) {
                Log.w("Haiagaru", "Unable to rebuild the response list after NG registration", error);
            }
        }
    }
    private static final ThreadLocal<Integer> CAPTURED_ACTION=new ThreadLocal<>();
    static void beginCapturedAction(){Integer depth=CAPTURED_ACTION.get();CAPTURED_ACTION.set(depth==null?1:depth+1);}
    static void endCapturedAction(){Integer depth=CAPTURED_ACTION.get();if(depth==null||depth<=1)CAPTURED_ACTION.remove();else CAPTURED_ACTION.set(depth-1);}
    public static void beforeModel(Object model) {
        if(CAPTURED_ACTION.get()!=null)return;
        for (WeakReference<Object> ref : new ArrayList<>(fragments)) {
            Object fragment = ref.get();
            if (fragment == null) continue;
            try {
                if (QuickFilterToolbar.findResponseViewModel(fragment) == model) beforeFragment(fragment);
            } catch (Exception error) { Log.w("Haiagaru", "Filter model unavailable", error); }
        }
    }

    public static void beforeFragment(Object fragment) {
        beforeFragment(fragment, false);
    }

    static void beforeFragment(Object fragment, boolean required) {
        try {
            View root = (View) fragment.getClass().getMethod("getView").invoke(fragment);
            View list = findList(root);
            if (list == null || !list.isShown()) return;
            XPostPreviewPosition.cancel(list);
            if (!required && !Haiagaru.keepQuickFilterPosition()) return;
            Pending previous = pending.remove(list);
            if (previous != null) previous.close();
            Pending next = new Pending(list, required);
            next.owner = new WeakReference<>(fragment);
            Object activity = fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (activity instanceof android.app.Activity) {
                String version = RuntimeVersion.get((android.app.Activity) activity);
                next.thread = NativeThreadContext.url(NativeThreadContext.board(fragment, version), version, 1);
            }
            Origin origin = unfiltered.get(list);
            if (origin != null && !java.util.Objects.equals(origin.thread, next.thread)) unfiltered.remove(list);
            if (next.anchor < 0) return;
            if (!ExtraQuickFilters.filtering(fragment)) unfiltered.put(list, new Origin(next));
            pending.put(list, next);
            if (next.adapter instanceof ListAdapter) ((ListAdapter) next.adapter).registerDataSetObserver(next.observer);
            list.getViewTreeObserver().addOnPreDrawListener(next);
            list.addOnAttachStateChangeListener(next);
            next.handler.postDelayed(next.timeout, 3000);
        } catch (Exception error) { Log.w("Haiagaru", "Unable to retain filter position", error); }
    }

    static boolean changing(View list){return pending.containsKey(list);}

    static View findList(View root) {
        return findList(root,true);
    }
    /** Fragment binding may run before its response list becomes visible. */
    static View findListForBinding(View root) {
        return findList(root,false);
    }
    private static View findList(View root,boolean visibleOnly) {
        if (root == null) return null;
        if (root instanceof ListView) return root;
        for (Class<?> type = root.getClass(); type != null; type = type.getSuperclass())
            if (type.getName().equals("androidx.recyclerview.widget.RecyclerView")) return root;
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findList(group.getChildAt(i),visibleOnly);
                if (found != null && (!visibleOnly||found.isShown())) return found;
            }
        }
        return null;
    }

    /** Explicit user-requested navigation only; never used when simply closing a popup. */
    static boolean responseVisible(ListView list,int number) throws Exception {
        ListAdapter adapter=list.getAdapter();if(adapter==null)return false;
        int start=Math.max(0,list.getFirstVisiblePosition()),end=Math.min(adapter.getCount()-1,list.getLastVisiblePosition());
        for(int i=start;i<=end;i++){
            View child=list.getChildAt(i-start);
            if(child==null||child.getBottom()<=list.getPaddingTop()||child.getTop()>=list.getHeight()-list.getPaddingBottom())continue;
            if(responseNumber(adapter.getItem(i))==number)return true;
        }
        return false;
    }

    static boolean responseVisible(View list,int number) throws Exception {
        if(list instanceof ListView)return responseVisible((ListView)list,number);
        if(!(list instanceof ViewGroup))return false;
        Object adapter=call(list,"getAdapter",new Class<?>[0]);
        if(adapter==null)return false;
        Method item=findItem(adapter);item.setAccessible(true);
        int count=((Number)call(adapter,"getItemCount",new Class<?>[0])).intValue();
        ViewGroup children=(ViewGroup)list;
        for(int i=0;i<children.getChildCount();i++){
            View child=children.getChildAt(i);
            if(child.getBottom()<=list.getPaddingTop()||child.getTop()>=list.getHeight()-list.getPaddingBottom())continue;
            int index=((Number)call(list,"getChildAdapterPosition",new Class<?>[]{View.class},child)).intValue();
            if(index>=0&&index<count&&responseNumber(item.invoke(adapter,index))==number)return true;
        }
        return false;
    }

    private static int responseNumber(Object row) throws Exception {
        if(row==null)return -1;
        for(Class<?> type=row.getClass();type!=null;type=type.getSuperclass())for(Field field:type.getDeclaredFields()){
            String name=field.getType().getName();
            if(!name.equals("o.processAdDisplayErrorPostbackForUserError")&&!name.equals("o.BouncyCastleSocketAdapterCompanion")
                    &&!name.equals("o.KeJ11"))continue;
            field.setAccessible(true);Object response=field.get(row);if(response==null)continue;
            return ((Number)ResponseArchiveEntry.field(response,name.equals("o.BouncyCastleSocketAdapterCompanion")?"l":"o")).intValue();
        }
        return -1;
    }

    static boolean jumpToMediaResponse(String thread,int number){
        if(thread==null)return false;
        for(int i=fragments.size()-1;i>=0;i--){
            Object fragment=fragments.get(i).get();if(fragment==null)continue;
            try{
                android.app.Activity activity=Haiagaru.toolbarActivity(fragment);
                if(activity==null||activity.isFinishing()||activity.isDestroyed())continue;
                String version=RuntimeVersion.get(activity);
                if(!thread.equals(NativeThreadContext.url(NativeThreadContext.board(fragment,version),version,1)))continue;
                View root=(View)fragment.getClass().getMethod("getView").invoke(fragment);
                if(root==null||!root.isAttachedToWindow())continue;
                View list=findListForBinding(root);
                if(jumpToResponse(list,number,0)){
                    if(!root.hasWindowFocus())deferMediaJump(fragment,root,thread,number);
                    return true;
                }
            }catch(Exception ignored){}
        }
        return false;
    }

    private static void deferMediaJump(Object fragment,View root,String thread,int number){
        WeakReference<Object> owner=new WeakReference<>(fragment);
        WeakReference<View> surface=new WeakReference<>(root);
        Handler handler=new Handler(Looper.getMainLooper());
        long deadline=android.os.SystemClock.uptimeMillis()+2400;
        handler.postDelayed(new Runnable(){
            boolean applied;
            @Override public void run(){
                Object current=owner.get();View view=surface.get();
                if(current==null||view==null||!view.isAttachedToWindow()
                        ||android.os.SystemClock.uptimeMillis()>deadline)return;
                if(!view.hasWindowFocus()||!view.isShown()){
                    handler.postDelayed(this,100);return;
                }
                try{
                    android.app.Activity activity=Haiagaru.toolbarActivity(current);
                    if(activity==null||activity.isFinishing()||activity.isDestroyed())return;
                    String version=RuntimeVersion.get(activity);
                    if(!thread.equals(NativeThreadContext.url(NativeThreadContext.board(current,version),version,1)))return;
                    View list=findList(view);
                    if(list==null)return;
                    // ChMate restores its pre-viewer reading position on resume.
                    // Apply the requested response after that restoration has finished.
                    if(!applied){
                        applied=true;
                        jumpToResponse(list,number,0);
                        handler.postDelayed(this,250);
                    }else if(!responseVisible(list,number)){
                        jumpToResponse(list,number,0);
                    }
                }catch(Exception error){Log.w("Haiagaru","Return to media response",error);}
            }
        },300);
    }

    static boolean jumpToResponse(Object fragment,int number) throws Exception {
        return jumpToResponse(fragment, number, 0);
    }

    static boolean jumpToResponse(Object fragment,int number,int offset) throws Exception {
        View root=(View)fragment.getClass().getMethod("getView").invoke(fragment);
        return jumpToResponse(findList(root),number,offset);
    }

    static boolean jumpToResponse(View list,int number,int offset) throws Exception {
        if(list==null)return false;
        Object adapter=call(list,"getAdapter",new Class<?>[0]);
        if(adapter==null)return false;
        Method item=list instanceof ListView?adapter.getClass().getMethod("getItem",int.class):findItem(adapter);
        item.setAccessible(true);
        int count=((Number)call(adapter,list instanceof ListView?"getCount":"getItemCount",new Class<?>[0])).intValue();
        for(int i=0;i<count;i++) {
            Object row=item.invoke(adapter,i);
            if(row==null)continue;
            if(responseNumber(row)==number) {
                return jumpToAdapterPosition(list,i,offset,item.getReturnType());
            }
        }
        return false;
    }

    /** Scroll an existing adapter row to a pixel offset, including non-response rows. */
    static boolean jumpToAdapterPosition(View list,int position,int offset) throws Exception {
        if(list==null)return false;
        Object adapter=call(list,"getAdapter",new Class<?>[0]);
        if(adapter==null)return false;
        Method item=list instanceof ListView?adapter.getClass().getMethod("getItem",int.class):findItem(adapter);
        item.setAccessible(true);
        return jumpToAdapterPosition(list,position,offset,item.getReturnType());
    }

    private static boolean jumpToAdapterPosition(View list,int position,int offset,Class<?> itemType) throws Exception {
        Object adapter=call(list,"getAdapter",new Class<?>[0]);
        if(adapter==null)return false;
        int count=((Number)call(adapter,list instanceof ListView?"getCount":"getItemCount",new Class<?>[0])).intValue();
        if(position<0||position>=count)return false;
        XPostPreviewPosition.cancel(list);
        if(list instanceof ListView)((ListView)list).setSelectionFromTop(position,offset);
        else {
            Object manager=call(list,"getLayoutManager",new Class<?>[0]);
            if(itemType.getName().equals("o.zzadi")) {
                call(list,"scrollToPosition",new Class<?>[]{int.class},position);
                Field pendingOffset=inheritedField(manager.getClass(),"k");
                pendingOffset.setAccessible(true);pendingOffset.setInt(manager,offset);list.requestLayout();
            } else call(manager,"c",new Class<?>[]{int.class,int.class},position,offset);
        }
        return true;
    }

    private static Object call(Object target, String name, Class<?>[] types, Object... args) throws Exception {
        Method method = target.getClass().getMethod(name, types);
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    private static Field inheritedField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try { return current.getDeclaredField(name); }
            catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }

    private static final class Pending implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        final View list;
        final Object adapter;
        final boolean required;
        final Method item, count;
        final List<Object> before;
        final Object firstRow;
        final Object presentation;
        final boolean lazySnapshot;
        final int anchor, offset;
        final Object anchorKey;
        final int anchorResponse;
        final Handler handler = new Handler(Looper.getMainLooper());
        final Runnable timeout = this::close;
        WeakReference<Object> owner;
        String thread;
        boolean closed;
        boolean changed;
        final android.database.DataSetObserver observer = new android.database.DataSetObserver() {
            @Override public void onChanged() { changed = true; }
            @Override public void onInvalidated() { close(); }
        };

        Pending(View list, boolean required) throws Exception {
            this.required = required;
            this.list = list;
            adapter = call(list, "getAdapter", new Class<?>[0]);
            if (adapter == null) throw new IllegalStateException("Response adapter missing");
            boolean legacy = list instanceof ListView;
            count = adapter.getClass().getMethod(legacy ? "getCount" : "getItemCount");
            item = legacy ? adapter.getClass().getMethod("getItem", int.class) : findItem(adapter);
            count.setAccessible(true);
            item.setAccessible(true);
            presentation=presentation(adapter);
            lazySnapshot=delayedSnapshot()&&presentation!=null&&!unfiltered.containsKey(list);
            before = lazySnapshot ? java.util.Collections.emptyList() : rows();
            firstRow = ((Number)count.invoke(adapter)).intValue()==0 ? null : item.invoke(adapter, 0);
            ViewGroup group = (ViewGroup) list;
            int position = -1, top = 0;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getBottom() <= list.getPaddingTop()) continue;
                int index = legacy ? ((ListView) list).getPositionForView(child)
                        : (Integer) call(list, "getChildAdapterPosition", new Class<?>[]{View.class}, child);
                if (index >= 0 && index < (lazySnapshot?(Integer)count.invoke(adapter):before.size())
                        && (lazySnapshot||before.get(index) != null)) {
                    position = index;
                    top = child.getTop() - list.getPaddingTop();
                    break;
                }
            }
            anchor = position;
            offset = top;
            anchorKey=position>=0?responseKey(item.invoke(adapter,position)):null;
            anchorResponse=position>=0?responseNumber(item.invoke(adapter,position)):-1;
        }

        private static Object presentation(Object adapter){
            if(!adapter.getClass().getName().equals("o.zzacr"))return null;
            try{Object differ=NativeFields.find(adapter.getClass(),"b").get(adapter);return call(differ,"c",new Class<?>[0]);}catch(Exception unavailable){return null;}
        }
        private List<Object> rows() throws Exception {
            int size = (Integer) count.invoke(adapter);
            ArrayList<Object> result = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                if (adapter instanceof ListAdapter) {
                    long id = ((ListAdapter) adapter).getItemId(i);
                    result.add(id > 0 ? Long.valueOf(id) : null);
                } else result.add(responseKey(item.invoke(adapter, i)));
            }
            return result;
        }

        @Override public boolean onPreDraw() {
            if (closed) return true;
            if ((!required && !Haiagaru.keepQuickFilterPosition()) || !list.isShown()) { close(); return true; }
            try {
                if (call(list, "getAdapter", new Class<?>[0]) != adapter) { close(); return true; }
                // ListView notifies at commit; 242 publishes an immutable current list.
                // Do not scan every response on every frame while native work is pending.
                Object currentPresentation=presentation==null?null:presentation(adapter);
                if(lazySnapshot&&!changed&&presentation!=null&&currentPresentation==presentation)return true;
                if(lazySnapshot&&presentation!=null&&currentPresentation!=presentation){
                    List<Object> after=rows();int target=-1;boolean exact=false;
                    for(int i=0;i<after.size();i++)if(anchorKey!=null&&anchorKey==after.get(i)){target=i;exact=true;break;}
                    if(target<0&&anchorResponse>0){int closest=Integer.MAX_VALUE;for(int i=0;i<after.size();i++){int number=responseNumber(item.invoke(adapter,i));if(number>0&&Math.abs(number-anchorResponse)<closest){closest=Math.abs(number-anchorResponse);target=i;}}}
                    close();if(target<0)return true;
                    if(target==anchor)return true;
                    int top=exact?offset:0;
                    if(list instanceof ListView)((ListView)list).setSelectionFromTop(target,top);
                    else{Object manager=call(list,"getLayoutManager",new Class<?>[0]);call(list,"scrollToPosition",new Class<?>[]{int.class},target);Field pendingOffset=inheritedField(manager.getClass(),"k");pendingOffset.setAccessible(true);pendingOffset.setInt(manager,top);list.requestLayout();}
                    return false;
                }
                List<Object> after = rows();
                if (!changed && before.equals(after) && (after.isEmpty() || item.invoke(adapter, 0) == firstRow))
                    return true; // Wait for the asynchronous native list commit.
                Origin origin = unfiltered.get(list);
                Object fragment = owner == null ? null : owner.get();
                boolean returning = origin != null && fragment != null
                        && !ExtraQuickFilters.filtering(fragment);
                List<Object> sourceRows = returning ? origin.rows : before;
                int sourceAnchor = returning ? origin.anchor : anchor;
                int sourceOffset = returning ? origin.offset : offset;
                int target = FilterPositionAnchor.nearest(sourceRows, after, sourceAnchor);
                if (returning) unfiltered.remove(list);
                close();
                if (target < 0) return true; // No responses remain; leave the native empty state alone.
                int top = sourceRows.get(sourceAnchor).equals(after.get(target)) ? sourceOffset : 0;
                if (list instanceof ListView) ((ListView) list).setSelectionFromTop(target, top);
                else {
                    Object manager = call(list, "getLayoutManager", new Class<?>[0]);
                    if (item.getReturnType().getName().equals("o.zzadi")) {
                        // 242 inlined scrollToPositionWithOffset. The native scroll call
                        // invalidates saved state; k is its verified pending offset field.
                        call(list, "scrollToPosition", new Class<?>[]{int.class}, target);
                        Field pendingOffset = inheritedField(manager.getClass(), "k");
                        pendingOffset.setAccessible(true);
                        pendingOffset.setInt(manager, top);
                        list.requestLayout();
                    } else {
                        call(manager, "c", new Class<?>[]{int.class, int.class}, target, top);
                    }
                }
                return false; // Apply the new anchor before displaying a frame at response 1.
            } catch (Exception error) {
                close();
                Log.w("Haiagaru", "Unable to restore filter position", error);
                return true;
            }
        }

        void close() {
            if (closed) return;
            closed = true;
            handler.removeCallbacks(timeout);
            if (adapter instanceof ListAdapter) ((ListAdapter) adapter).unregisterDataSetObserver(observer);
            if (list.getViewTreeObserver().isAlive()) list.getViewTreeObserver().removeOnPreDrawListener(this);
            list.removeOnAttachStateChangeListener(this);
            if (pending.get(list) == this) pending.remove(list);
        }
        @Override public void onViewDetachedFromWindow(View view) { close(); }
        @Override public void onViewAttachedToWindow(View view) {}
    }

    static Method findItem(Object adapter) throws Exception {
        // Exact typed accessors verified against the supported original APKs.
        for (Method method : adapter.getClass().getDeclaredMethods()) {
            if (method.getParameterTypes().length == 1 && method.getParameterTypes()[0] == int.class
                    && !method.getReturnType().isPrimitive() && method.getReturnType() != Object.class
                    && !method.getReturnType().getName().startsWith("java.")) {
                String type = method.getReturnType().getName();
                if (type.equals("o.Scopes") || type.equals("o.zzadi")) return method;
            }
        }
        throw new IllegalStateException("Native response-list item accessor missing");
    }

    /** A row's response object is shared across filtering; header/ad rows have no such field. */
    private static Object responseKey(Object row) {
        if (row == null) return null;
        Class<?> type = row.getClass();
        if (!responseFields.containsKey(type)) {
            Field response = null;
            for (Field field : type.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                String name = field.getType().getName();
                if (!name.equals("o.setDislikeWidth") && !name.equals("o.KeJ11")) continue;
                field.setAccessible(true);
                response = field;
                break;
            }
            responseFields.put(type, response);
        }
        Field field = responseFields.get(type);
        try { return field == null ? null : field.get(row); }
        catch (IllegalAccessException ignored) {}
        return null;
    }

}
