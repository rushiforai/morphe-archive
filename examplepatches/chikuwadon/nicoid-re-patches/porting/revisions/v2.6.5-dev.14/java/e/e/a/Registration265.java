package e.e.a;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import org.json.*;
import java.util.*;

/** Shared destination picker. Data mutations go through the existing validated owners.
 * No Activity, View, response or cookie is stored statically. */
public final class Registration265 {
    final Context host,c;
    final DestinationIndex265 index;
    final boolean account,glass;
    final long generation;
    final ArrayList<String> pending=new ArrayList<>();
    final Handler main=new Handler(Looper.getMainLooper());
    final Set<String> requested=new HashSet<>();
    String chosen,group,lockedDestination;
    String sourceUrl,title,owner,image;
    Object row;
    ArrayList<?> bulk;
    EditText search,note;
    ListView list;
    AlertDialog dialog;
    ProgressBar progress;
    TextView section,empty;
    Adapter adapter;
    Button add;
    ArrayList<DestinationIndex265.Item> visible;
    java.util.function.Consumer<String> picker;String exclude;
    int rootIndex,rootOffset,searchIndex,searchOffset; boolean busy,hadQuery;
    Registration265(Context host,boolean account){
        this.host=host;this.c=PlaybackSession.dialogContext(host);this.account=account;
        glass=UiDialogs.glassPref27(c,"nicoid_glass_choice_dialogs");index=new DestinationIndex265(account);generation=account?SessionCookies194.generation314(host):-1;
    }
    String t(String ja,String en,String zh){return PanelUi.tr(c,ja,en,zh);}
    int dp(int n){return PanelUi.dp(c,n);}
    boolean alive(){Activity a=FeedbackHud219.activity(host);return a!=null&&!a.isFinishing()&&!a.isDestroyed();}
    boolean current(){return !account||generation==SessionCookies194.generation314(host);}
    void notify(String m){if(alive())FeedbackHud219.makeText(host,m,Toast.LENGTH_SHORT).show();}
    String noSession(){return t("アカウントが変更されました。開き直してください","Account changed. Reopen the chooser","帳號已變更，請重新開啟");}
    static boolean validId(String id){return id!=null&&!id.isEmpty()&&android.text.TextUtils.isDigitsOnly(id);}
    public static void local(Context host,String url,String title,String owner,String image,Object row){
        Registration265 p=new Registration265(host,false);p.sourceUrl=url;p.title=title;p.owner=owner;p.image=image;p.row=row;
        String id=HistoryRules.id(url);if(id!=null)p.requested.add(id);p.loadLocal();
    }
    public static void choose(Context host,String exclude,java.util.function.Consumer<String> callback){Registration265 p=new Registration265(host,false);p.picker=callback;p.exclude=exclude;p.loadLocal();}
    public static void bulkLocal(Activity a,ArrayList<?> videos){
        if(videos==null||videos.isEmpty())return;Registration265 p=new Registration265(a,false);p.bulk=new ArrayList<Object>(videos);
        for(Object x:videos)if(x instanceof BulkVideoActions215.Video)p.requested.add(((BulkVideoActions215.Video)x).id);
        p.loadLocal();
    }
    // Native callers can hand in an authenticated list with no account provenance. Request a
    // verified list on that cold path. Our normal load path bypasses it and sends exactly one GET.
    public static void account(Object owner,ArrayList<?> unverified,String video){
        try{Activity a=(Activity)Review181.field(owner,"b");fetchSingle(owner,a,video);}
        catch(Exception e){android.util.Log.w("nicoid-mylist","Unable to prepare mylists",e);}
    }
    public static void fetchSingle(Object owner,Activity a,String video){
        Registration265 p=new Registration265(a,true);String id=HistoryRules.id(video);if(id!=null&&!id.isEmpty())p.pending.add(id);p.fetch(owner,false);
    }
    public static void fetchBulk(Activity a,ArrayList<?> videos){
        Registration265 p=new Registration265(a,true);
        LinkedHashSet<String> distinct=new LinkedHashSet<>();
        for(Object o:videos)if(o instanceof BulkVideoActions215.Video){String id=((BulkVideoActions215.Video)o).id;if(id!=null&&!id.isEmpty())distinct.add(id);}
        p.pending.addAll(distinct);p.fetch(null,true);
    }
    void fetch(Object owner,boolean bulk){
        Activity a=FeedbackHud219.activity(host);
        AccountLists.runOnWorker265(()->{boolean success=false;try{
            if(current())VideoDetails.initializeCookies(a);
            if(current()&&!pending.isEmpty()){
                JSONArray raw=VideoDetails.request("https://nvapi.nicovideo.jp/v1/users/me/mylists?sampleItemCount=3","GET",true,new NetworkTask()).getJSONObject("data").getJSONArray("mylists");
                for(int n=0;n<raw.length();n++){JSONObject o=raw.getJSONObject(n);addAccount(o.opt("id"),o.opt("name"),o.opt("itemsCount"));}
                success=true;
            }
        }catch(Exception e){android.util.Log.w("nicoid-mylist","Unable to read mylists: "+e.getClass().getSimpleName());}
        boolean ok=success;main.post(()->{
            if(bulk)BulkVideoActions215.finish(a);else if(owner!=null){try{owner.getClass().getField("f").setBoolean(owner,false);}catch(Exception ignored){}}
            if(!alive())return;if(!current()){notify(noSession());return;}if(ok)show();else notify(t("マイリストを取得できませんでした","Unable to read mylists","無法讀取我的清單"));});});
    }
    private static final Map<AlertDialog,Long> creationEpoch=Collections.synchronizedMap(new WeakHashMap<AlertDialog,Long>());
    public static void bindCreation(Activity a, AlertDialog d){creationEpoch.put(d,SessionCookies194.generation314(a));}
    public static boolean allowCreation(Activity a, AlertDialog d){Long e=creationEpoch.get(d);return e!=null&&e.longValue()==SessionCookies194.generation314(a);}
    void addAccount(Object id,Object title,Object count){
        if(id==null||title==null||!validId(id.toString()))return;
        int num=count instanceof Number?((Number)count).intValue():-1;
        DestinationIndex265.Item i=index.list(id.toString(),null,title.toString(),num);
        if(chosen==null)chosen=i.id;
    }
    void loadLocal(){
        // Use the established serial playlist writer for a coherent snapshot; read/scan off the UI thread.
        LocalPlaylists.readOnWorker265(()->{
            try{
                LocalPlaylistData d=LocalPlaylists.read(host); index.group("",t("フォルダー未分類","Unfiled","未分類"));
                for(int i=0;i<d.groups.length();i++){JSONObject g=d.groups.getJSONObject(i);index.group(g.getString("id"),g.getString("name"));}
                index.list("","",t("未分類の動画","Unfiled videos","未分類影片"),0);
                for(int i=0;i<d.folders.length();i++){JSONObject f=d.folders.getJSONObject(i);index.list(f.getString("id"),f.optString("group",""),f.getString("name"),0);}
                HashMap<String,HashSet<String>> matches=new HashMap<>();ContentFilter.Rules rules=ContentFilter.rules(host);
                for(int i=0;i<d.videos.length();i++){JSONObject v=d.videos.getJSONObject(i);DestinationIndex265.Item item=index.lists.get(v.optString("folder",""));if(item==null)continue;
                    if(rules!=null&&item.cover.isEmpty()&&!rules.blocked(v.optString("title"),v.optString("owner"))){String cover=PlaylistCatalogD2.normalize(v.optString("thumbnail"));if(cover==null||cover.isEmpty())cover=PlaylistCatalogD2.normalize(v.optString("thumbnailUrl"));if(cover==null||cover.isEmpty())cover=PlaylistCatalogD2.normalize(v.optString("thumbnail_url"));item.cover=cover==null?"":cover;}
                    item.addVideo(PlaylistSummary262.seconds(v.optString("length","")));
                    String vid=v.optString("videoId");if(requested.contains(vid)){HashSet<String> ids=matches.get(item.id);if(ids==null){ids=new HashSet<>();matches.put(item.id,ids);}ids.add(vid);}}
                for(Map.Entry<String,HashSet<String>> e:matches.entrySet())index.lists.get(e.getKey()).registered=DestinationIndex265.includesAll(requested,e.getValue());
                main.post(()->{if(alive())show();});
            }catch(Exception e){main.post(()->notify(t("プレイリストを読み込めませんでした","Unable to read playlists","無法讀取播放清單")));}
        });
    }
    EditText input(String hint,boolean memo){
        EditText e=new EditText(c);
        if(memo){e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            e.setSingleLine(false);e.setMinLines(2);e.setMaxLines(3);e.setGravity(Gravity.START|Gravity.TOP);e.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI|EditorInfo.IME_ACTION_NONE);}
        else{e.setSingleLine(true);e.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI|EditorInfo.IME_ACTION_SEARCH);}
        e.setHint(hint);
        e.setTag("nicoid-managed-input");e.setTextSize(16);e.setMinimumHeight(dp(48));e.setPaddingRelative(dp(12),dp(8),dp(12),dp(8));
        int panel=PlaylistVisualD2.surface(c),ink=PlaylistVisualD2.ink(panel);
        // Use the existing Glass accent/surface translucency policy, not a second backdrop.
        int idle=PlaylistVisualD2.mix(panel,ink,8),focused=PlaylistVisualD2.mix(panel,UiDialogs.accent(c),16);
        StateListDrawable field=new StateListDrawable();
        field.addState(new int[]{-android.R.attr.state_enabled},fieldShape(panel));
        field.addState(new int[]{android.R.attr.state_focused},fieldShape(focused));
        field.addState(new int[]{},fieldShape(idle));e.setBackgroundTintList(null);e.setBackground(field);e.setTextColor(ink);e.setHintTextColor(PlaylistVisualD2.mix(panel,ink,72));
        e.setSelectAllOnFocus(false);e.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);return e;
    }
    Drawable fieldShape(int color){return PlaylistVisualD2.shape(c,glass?UiDialogs.glassTabSelection36(c,color):color,12);}
    // The standard dialog painter temporarily fills AbsListView during each style pass.
    // Keep this registered chooser transparent even if that pass happens after Glass applies.
    void show(){
        if(!alive())return;
        LinearLayout box=PanelUi.column(c);UiDialogs.insetContent(box);
        // The standard footer already has its own padding. Keep the shared side/top inset,
        // without stacking an additional 12dp beneath an adjacent create/memo control.
        box.setPaddingRelative(box.getPaddingStart(),box.getPaddingTop(),box.getPaddingEnd(),dp(account?8:4));
        box.setFocusableInTouchMode(true);
        search=input(account?t("マイリストを検索","Search mylists","搜尋我的清單"):t("プレイリストを検索","Search playlists","搜尋播放清單"),false);
        search.setCompoundDrawablesRelativeWithIntrinsicBounds(new PlaylistVisualD2.Glyph(c,PlaylistVisualD2.SEARCH,UiDialogs.actionTextAccent(c),20),null,null,null);search.setCompoundDrawablePadding(dp(8));box.addView(search);
        section=PanelUi.text(c,"",13);section.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);section.setPaddingRelative(dp(8),0,dp(8),0);section.setBackground(rowRipple(Color.TRANSPARENT));box.addView(section);
        FrameLayout area=new FrameLayout(c);LinearLayout.LayoutParams rows=new LinearLayout.LayoutParams(-1,-2,1f);
        rows.topMargin=account?dp(8):0;box.addView(area,rows);
        list=new ListView(c){
            @Override public void setBackgroundColor(int color){super.setBackgroundColor(glass?Color.TRANSPARENT:color);}
            @Override protected void onMeasure(int w,int h){int limit=getResources().getDisplayMetrics().heightPixels*(account?32:40)/100;
                int heightMode=MeasureSpec.getMode(h);int avail=heightMode==MeasureSpec.EXACTLY?MeasureSpec.getSize(h):heightMode==MeasureSpec.UNSPECIFIED?limit:Math.min(limit,MeasureSpec.getSize(h));// AT_MOST lets ListView measure its real children rather than reserving the cap
                // for every dialog, including a two-item list. Honor an exact parent contract
                // only when it is explicitly supplied. The containing FrameLayout uses wrap.
                int mode=MeasureSpec.getMode(h)==MeasureSpec.EXACTLY?MeasureSpec.EXACTLY:MeasureSpec.AT_MOST;
                super.onMeasure(w,MeasureSpec.makeMeasureSpec(Math.max(0,avail),mode));}};
        if(glass){list.setBackgroundTintList(null);list.setBackgroundColor(Color.TRANSPARENT);list.setCacheColorHint(Color.TRANSPARENT);}
        list.setDivider(null);list.setItemsCanFocus(false);list.setFastScrollEnabled(false);
        list.setSelector(rowRipple(Color.TRANSPARENT));list.setDrawSelectorOnTop(true);area.addView(list,new FrameLayout.LayoutParams(-1,-2));
        empty=PanelUi.text(c,t("該当する項目はありません","No destinations found","沒有符合的項目"),14);empty.setMinHeight(dp(48));empty.setGravity(Gravity.CENTER);
        area.addView(empty,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));empty.setVisibility(View.GONE);
        progress=LoadingMotion314.create(c);progress.setContentDescription(t("処理中","Working","處理中"));progress.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        progress.setVisibility(View.GONE);area.addView(progress,new FrameLayout.LayoutParams(dp(32),dp(32),Gravity.CENTER));
        adapter=new Adapter();visible=new ArrayList<>();refresh();list.setAdapter(adapter);
        add=PanelUi.button(c,account?t("マイリストを作成","Create mylist","建立我的清單"):t("プレイリストを作成","Create playlist","建立播放清單")); styleCreateButton(add);add.setText("+ "+add.getText());LinearLayout.LayoutParams action=new LinearLayout.LayoutParams(-1,-2);action.topMargin=dp(4);box.addView(add,action);
        if(account){note=input(t("メモ（任意）","Memo (optional)","備註（選填）"),true);LinearLayout.LayoutParams memo=new LinearLayout.LayoutParams(-1,-2);memo.topMargin=dp(4);box.addView(note,memo);}
        AlertDialog.Builder builder=UiDialogs.builder(c).setTitle(account?t("マイリスト登録","Add to mylist","登錄我的清單"):t("プレイリストに追加","Add to playlist","加入播放清單")).setView(box)
            .setNegativeButton(t("キャンセル","Cancel","取消"),null);
        if(account)builder.setPositiveButton(t("登録","Add","登錄"),null);
        dialog=builder.create();PlaybackSession.showForm(dialog);
        // Common form passes can install a second press foreground. Keep one rounded mask.
        add.setForeground(null);box.requestFocus();
        if(dialog.getWindow()!=null)dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        add.setOnClickListener(v->create());section.setOnClickListener(v->{if(!busy&&group!=null&&search.length()==0)backFolder();});
        dialog.setOnKeyListener((d,key,e)->{if(key!=KeyEvent.KEYCODE_BACK||busy||account||group==null&&search.length()==0)return false;
            if(e.getAction()==KeyEvent.ACTION_UP){if(search.length()>0)search.setText("");else backFolder();}return true;});
        if(account)dialog.getButton(-1).setOnClickListener(v->remoteSave());
        list.setOnItemClickListener((parent,v,pos,id)->{if(busy||pos<0||pos>=visible.size())return;DestinationIndex265.Item i=visible.get(pos);
            if(i.group){rootIndex=list.getFirstVisiblePosition();rootOffset=offset();group=i.id;refresh();list.setSelection(0);motion(true);return;}
            if(account){if(lockedDestination!=null&&!lockedDestination.equals(i.id))return;chosen=i.id;adapter.notifyDataSetChanged();buttons();}else localSave(i.id);});
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int n,int f){} public void onTextChanged(CharSequence s,int start,int before,int count){} public void afterTextChanged(Editable e){
            boolean has=e.length()>0;if(has&&!hadQuery){searchIndex=list.getFirstVisiblePosition();searchOffset=offset();}refresh();if(!has&&hadQuery)list.setSelectionFromTop(searchIndex,searchOffset);else list.setSelection(0);hadQuery=has;}});
        buttons();
    }
    static void styleCreateButton(Button b){
        // actionButton already supplies the correctly bounded rounded ripple and focus state.
        // PressFeedback.force adds a RECTANGULAR foreground; never stack it here.
        UiDialogs.actionButton(b,false);b.setForeground(null);b.setSingleLine(false);b.setMaxLines(2);
    }
    int offset(){return list.getChildCount()==0?0:list.getChildAt(0).getTop()-list.getPaddingTop();}
    void motion(boolean entering){long ms=ExpressiveMotion264.duration(list,130);list.animate().cancel();if(ms<=0){list.setTranslationX(0f);return;}
        list.setTranslationX((list.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL?-1:1)*(entering?1:-1)*dp(8));list.animate().translationX(0f).setDuration(ms).setInterpolator(ExpressiveMotion264.fastSpatial()).start();}
    void backFolder(){group=null;refresh();list.setSelectionFromTop(rootIndex,rootOffset);motion(false);}
    void refresh(){String q=search.getText().toString();visible=index.visible(group,q,exclude);
        section.setVisibility(account?View.GONE:View.VISIBLE);section.setEnabled(group!=null&&q.isEmpty());section.setMinimumHeight(dp(section.isEnabled()?48:28));
        section.setContentDescription(group!=null&&q.isEmpty()?t("フォルダー一覧へ戻る","Back to folders","返回資料夾"):null);
        section.setText(!q.isEmpty()?t("検索結果","Results","搜尋結果"):group==null?t("フォルダー","Folders","資料夾"):"‹  "+index.groups.get(group).title+"  /  "+t("プレイリスト","Playlists","播放清單"));
        if(visible.isEmpty())empty.setText(q.isEmpty()?t("登録先がありません","No destinations","沒有登錄位置"):t("該当する項目はありません","No destinations found","沒有符合的項目"));empty.setVisibility(visible.isEmpty()?View.VISIBLE:View.GONE);adapter.notifyDataSetChanged();}
    void buttons(){if(account){Button b=dialog.getButton(-1);b.setEnabled(chosen!=null&&!busy);}add.setEnabled(!busy&&lockedDestination==null);}
    void setBusy(boolean value){busy=value;dialog.setCancelable(!value);search.setEnabled(!value);list.setEnabled(!value);if(note!=null)note.setEnabled(!value);
        dialog.getButton(-2).setEnabled(!value);progress.setVisibility(value?View.VISIBLE:View.GONE);buttons();}
    void create(){
        if(busy||lockedDestination!=null)return;
        Activity a=FeedbackHud219.activity(host);
        if(account){if(!current()){notify(noSession());return;}AccountLists.create(a,new AccountLists.Created(){public void done(String id,String name){if(!dialog.isShowing()||!alive()||!current())return;addAccount(id,name,0);chosen=id;search.setText("");refresh();buttons();}});return;}
        LinearLayout f=PanelUi.column(c);UiDialogs.insetContent(f);EditText name=input(t("プレイリスト名","Playlist name","播放清單名稱"),false);name.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI|EditorInfo.IME_ACTION_DONE);f.addView(name);
        AlertDialog child=UiDialogs.builder(c).setTitle(t("プレイリストを作成","Create playlist","建立播放清單")).setView(f).setPositiveButton(t("作成","Create","建立"),null).setNegativeButton(t("キャンセル","Cancel","取消"),null).create();PlaybackSession.showForm(child);
        child.getButton(-1).setOnClickListener(v->{String n=name.getText().toString().trim();if(n.isEmpty()){name.setError(t("名前を入力してください","Enter a name","請輸入名稱"));return;}
            child.setCancelable(false);child.getButton(-1).setEnabled(false);child.getButton(-2).setEnabled(false);
            String parent=group==null?"":group;String[] id=new String[1];
            LocalPlaylists.change(host,new LocalPlaylists.Edit(){public void apply(LocalPlaylistData d){if(!d.hasGroup(parent))throw new IllegalArgumentException("Missing group");id[0]=d.folder(n);if(!parent.isEmpty())d.movePlaylist(id[0],parent);}},
              ok->{if(!alive())return;if(Boolean.TRUE.equals(ok)){child.dismiss();if(!dialog.isShowing())return;index.list(id[0],parent,n,0);group=parent;search.setText("");refresh();localSave(id[0]);}
                   else{child.setCancelable(true);child.getButton(-1).setEnabled(true);child.getButton(-2).setEnabled(true);}});
        });
    }
    void localSave(String id){
        if(busy)return;if(picker!=null){dialog.dismiss();picker.accept(id);return;}Activity a=FeedbackHud219.activity(host);
        if(bulk!=null&&!BulkVideoActions215.begin(a))return;setBusy(true);int[] counts=new int[2];
        LocalPlaylists.change(host,new LocalPlaylists.Edit(){public void apply(LocalPlaylistData d){if(bulk!=null)PlaylistDates262.bulk(bulk,id,counts,d);else{int before=d.videos.length();LocalPlaylists.editForRegistration265(id,sourceUrl,title,owner,image,row,d);counts[1]=d.videos.length()==before?1:0;}}},
            ok->{if(bulk!=null)BulkVideoActions215.finish(a);if(!alive()||!dialog.isShowing())return;
                 if(Boolean.TRUE.equals(ok)){dialog.dismiss();if(bulk!=null)BulkVideoActions215.toastResult(a,counts[0],counts[1],0);else if(counts[1]!=0)notify(t("登録済みです","Already added","已登錄"));else notify(t("プレイリストに追加しました","Added to playlist","已加入播放清單"));}
                 else setBusy(false);});
    }
    void remoteSave(){
        if(busy||chosen==null||pending.isEmpty())return;if(!current()){notify(noSession());return;}
        final String id=chosen,memo=note.getText().toString();final ArrayList<String> batch=new ArrayList<>(pending);setBusy(true);
        AccountLists.runOnWorker265(()->{ArrayList<String> done=new ArrayList<>();for(String vid:batch){if(!current()||Thread.currentThread().isInterrupted())break;
                if(AccountLists.post265(id,vid,memo))done.add(vid);}
            main.post(()->{if(!alive()||!dialog.isShowing())return;pending.removeAll(done);setBusy(false);
                if(!current()){notify(noSession());dialog.dismiss();return;}
                if(pending.isEmpty()){dialog.dismiss();notify(t("登録しました","Added","已新增"));return;}
                if(!done.isEmpty()){lockedDestination=id;adapter.notifyDataSetChanged();buttons();}
                notify(done.isEmpty()?t("登録できませんでした","Unable to add","無法新增"):t("未登録: ","Not added: ","未登錄：")+pending.size());});});
    }
    final class Adapter extends BaseAdapter {
        public int getCount(){return visible.size();} public DestinationIndex265.Item getItem(int n){return visible.get(n);}public long getItemId(int n){return n;}
        @Override public boolean areAllItemsEnabled(){return false;}
        @Override public boolean isEnabled(int n){return lockedDestination==null||lockedDestination.equals(getItem(n).id);}
        public View getView(int n,View recycled,ViewGroup parent){
            Tile r=recycled instanceof Tile?(Tile)recycled:new Tile();DestinationIndex265.Item i=getItem(n);
            boolean selected=account&&i.id.equals(chosen);r.glyph.setImageDrawable(i.group?r.folderGlyph:r.playlistGlyph);
            r.cover(i.cover);r.name.setText(i.title);String path="";if(!account&&!i.group&&search.length()>0){DestinationIndex265.Item g=index.groups.get(i.parent);path=g==null?"":g.title+"  ·  ";}
            if(i.ambiguous)path+=i.id+"  ·  ";String meta=i.count<0?"":i.count+(i.group?t("件のプレイリスト"," playlists","個播放清單"):t("本"," videos","部影片"));
            if(!account&&!i.group&&i.count>0){
                if(i.complete)meta+="  ·  "+PlaylistSummary262.time(i.seconds);
                else if(i.knownTimes>0)meta+="  ·  "+t("取得分 ","Known ","已知 ")+PlaylistSummary262.time(i.seconds);
                else meta+="  ·  "+t("時間未取得","Duration unavailable","時長未取得");
            }
            if(i.registered)meta+="  ·  "+t("登録済み","Already added","已登錄");r.detail.setText(path+meta);r.detail.setVisibility(path.isEmpty()&&meta.isEmpty()?View.GONE:View.VISIBLE);
            r.radio.setVisibility(account?View.VISIBLE:View.GONE);r.radio.setChecked(selected);r.end.setVisibility(account?View.GONE:View.VISIBLE);r.end.setText(i.group?(r.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL?"‹":"›"):i.registered?"✓":"+");
            boolean enabled=isEnabled(n);
            r.setEnabled(enabled);r.setAlpha(enabled?1f:0.5f);r.radio.setEnabled(enabled);
            r.setActivated(selected);r.setSelected(selected);r.setContentDescription(null);return r;
        }
    }
    Drawable rowRipple(int color){
        // An explicit rounded mask makes the ripple visible on a fully transparent idle
        // shape, instead of trying to clip the ripple to zero-alpha content.
        int accent=UiDialogs.actionTextAccent(c);int pressed=(accent&0xffffff)|0x33000000;
        return new RippleDrawable(ColorStateList.valueOf(pressed),color==Color.TRANSPARENT?null:PlaylistVisualD2.shape(c,color,12),PlaylistVisualD2.shape(c,Color.WHITE,12));
    }
    static void compactLabel(TextView label,int top){
        // PanelUi.text is also used for form controls and contributes 8dp on every side.
        // Child labels in a selectable row share its outer touch region, not two padded rows.
        label.setPaddingRelative(0,top,0,0);label.setMinHeight(0);label.setMinimumHeight(0);
        label.setMaxLines(2);label.setIncludeFontPadding(false);label.setEllipsize(TextUtils.TruncateAt.END);
    }
    final class Tile extends LinearLayout {
        final TextView name,detail,end;final ImageView glyph;final FrameLayout icon;ImageView photo;String url="";final RadioButton radio;final Drawable folderGlyph,playlistGlyph;
        Tile(){super(c);setGravity(Gravity.CENTER_VERTICAL);setMinimumHeight(dp(56));int ink=UiDialogs.actionTextAccent(c);
            int panel=PlaylistVisualD2.surface(c);Drawable idle=rowRipple(Color.TRANSPARENT),active=rowRipple(glass?UiDialogs.glassTabSelection36(c,ink):PlaylistVisualD2.mix(panel,ink,12));
            StateListDrawable state=new StateListDrawable();state.addState(new int[]{android.R.attr.state_activated},active);state.addState(new int[]{},idle);setBackground(state);setPaddingRelative(dp(8),dp(4),dp(8),dp(4));
            folderGlyph=new PlaylistVisualD2.Glyph(c,PlaylistVisualD2.FOLDER,ink,22);playlistGlyph=new PlaylistVisualD2.Glyph(c,PlaylistVisualD2.LIST,ink,22);
            icon=new FrameLayout(c);addView(icon,new LayoutParams(dp(40),dp(32)));glyph=new ImageView(c);glyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);icon.addView(glyph,new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));
            LinearLayout labels=PanelUi.column(c);labels.setPaddingRelative(dp(12),0,dp(8),0);addView(labels,new LayoutParams(0,-2,1));
            name=PanelUi.text(c,"",16);compactLabel(name,0);
            detail=PanelUi.text(c,"",13);compactLabel(detail,dp(2));labels.addView(name);labels.addView(detail);
            end=PanelUi.text(c,"",18);end.setPaddingRelative(0,0,dp(4),0);end.setTextColor(ink);end.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);addView(end);
            radio=new RadioButton(c);PanelUi.tint(radio);radio.setClickable(false);radio.setFocusable(false);radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);addView(radio);}
        void cover(String next){if(url.equals(next))return;url=next;if(photo!=null){icon.removeView(photo);photo=null;}if(next.isEmpty())return;
            photo=new PlaylistCatalogD2.Cover(c,next);photo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);icon.addView(photo,new FrameLayout.LayoutParams(-1,-1));}
        @Override public void onInitializeAccessibilityNodeInfo(android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(info);
            if(account){info.setClassName("android.widget.RadioButton");info.setCheckable(true);info.setChecked(isActivated());}}
    }
}
