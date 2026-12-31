package e.e.a;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.os.Handler;
import android.os.Looper;
import android.text.*;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;
import java.util.*;
import java.util.concurrent.*;

/** Small views over the official series page and existing local history. No timer or playback recorder. */
final class SeriesProgressUi268 {
    static final int MATCH=-1, WRAP=-2;
    static final Handler MAIN=new Handler(Looper.getMainLooper());
    static final ThreadPoolExecutor IO=new ThreadPoolExecutor(0,1,10,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>());
    static final ThreadPoolExecutor LOCAL=new ThreadPoolExecutor(0,1,10,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>());
    static final WeakHashMap<LinearLayout,Meta> HEADERS=new WeakHashMap<>();
    static final class Meta {
        final String id,title,thumb; final boolean detail;
        Meta(String i,String n,String t,boolean d){id=i;title=n;thumb=t;detail=d;}
    }
    static void header(LinearLayout box,JSONObject data){
        HEADERS.put(box,new Meta(data.optString("id"),data.optString("title"),DetailData.thumbnail(data),false));
    }
    static void named(LinearLayout box,String id,String title){HEADERS.put(box,new Meta(id,title,"",true));}
    static String tr(Context c,String ja,String en,String zh){return PanelUi.tr(c,ja,en,zh);}
    static int dp(Context c,int n){return PanelUi.dp(c,n);}
    static String action(Context c,int i){
        switch(i){
            case 0:return tr(c,"シリーズ一覧","Series episodes","系列影片");
            case 1:return tr(c,"続きから再生","Continue watching","繼續播放");
            case 2:return tr(c,"すべて","All","全部");
            case 3:return tr(c,"未完了","Unfinished","未完成");
            case 4:return tr(c,"視聴済み","Watched","已看完");
            case 5:return tr(c,"未視聴","Unwatched","未觀看");
            case 6:return tr(c,"視聴済みにする","Mark as watched","標示為已看完");
            case 7:return tr(c,"未視聴にする","Mark as unwatched","標示為未觀看");
            case 8:return tr(c,"シリーズを登録","Register series","登錄系列");
            case 9:return tr(c,"登録を解除","Unregister","取消登錄");
            case 10:return tr(c,"さらに読み込む","Load more","載入更多");
            case 11:return tr(c,"進捗未取得","Progress not loaded","尚未取得進度");
            case 12:return tr(c,"読み込みに失敗しました","Could not load series","無法載入系列");
            case 13:return tr(c,"再読み込み","Reload","重新載入");
            case 14:return tr(c,"その他","More options","更多選項");
            case 15:return tr(c,"全話視聴済み","All episodes watched","全數看完");
            case 16:return tr(c,"再生できません","Unavailable","無法播放");
            case 17:return tr(c,"次の再生候補","Next available episode","下一部可播放的影片");
            case 18:return tr(c,"シリーズ名未取得","Series title unavailable","尚未取得系列名稱");
            case 19:return tr(c,"登録したシリーズを検索","Search registered series","搜尋已登錄的系列");
            case 20:return tr(c,"並び替え","Sort","排序");
            case 21:return tr(c,"登録順","Registration order","依登錄順序");
            case 22:return tr(c,"名前順","Title","依系列名稱");
            case 23:return tr(c,"登録したシリーズはありません","No registered series","尚無已登錄的系列");
            case 24:return tr(c,"一致するシリーズはありません","No matching series","沒有相符的系列");
            case 25:return tr(c,"まだ動画はありません","No episodes yet","尚無影片");
            case 26:return tr(c,"取得済みの範囲","Loaded episodes only","僅限已載入部分");
            case 27:return tr(c,"対象の動画はありません","No matching episodes","沒有相符的影片");
            case 28:return tr(c,"再生しますか","Play this episode?","要播放這部影片嗎");
            case 29:return tr(c,"保存できませんでした","Could not save the change","無法儲存變更");
            case 30:return tr(c,"視聴途中","In progress","觀看中");
            case 31:return tr(c,"全話数未確認","Episode count unknown","總集數尚未確認");
            case 32:return tr(c,"動画タイトル未取得","Episode title unavailable","尚未取得影片標題");
            case 33:return tr(c,"一覧を閉じる","Hide episodes","收合清單");
            case 34:return tr(c,"シリーズ","Series","系列");
            case 35:return tr(c,"前のページ","Previous page","上一頁");
            case 36:return tr(c,"次のページ","Next page","下一頁");
            default:throw new IllegalArgumentException();
        }
    }
    static String safe(String s){return s==null?"":s.trim();}
    static String title(Context c,String value,int fallback){return safe(value).isEmpty()?action(c,fallback):value;}
    static TextView label(Context c,String s,int sp){TextView t=PanelUi.text(c,s,sp);t.setIncludeFontPadding(false);return t;}
    static Button button(Context c,String s){Button b=PanelUi.button(c,s);b.setMinWidth(0);b.setMinimumWidth(0);b.setAllCaps(false);b.setMinHeight(dp(c,48));b.setPadding(dp(c,6),0,dp(c,6),0);PressFeedback.apply(b);return b;}
    static void tight(LinearLayout line,View view){line.addView(view,new LinearLayout.LayoutParams(0,WRAP,1));}
    static void icon(LinearLayout line,View v){int d=dp(line.getContext(),48);line.addView(v,new LinearLayout.LayoutParams(d,d));}
    static LinearLayout stack(Context c){return PanelUi.column(c);}
    static LinearLayout line(Context c){LinearLayout l=new LinearLayout(c);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    static Activity activity(Context c){Context a=UiDialogs.owner(c);return a instanceof Activity?(Activity)a:null;}
    static void say(Context c,String s){Toast.makeText(c,s,Toast.LENGTH_SHORT).show();}
    static ProgressBar progress(Context c){ProgressBar p=new ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal);p.setMax(100);p.setIndeterminate(false);p.setProgressTintList(ColorStateList.valueOf(UiDialogs.accent(c)));p.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);return p;}
    static void track(LinearLayout l,ProgressBar p){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(MATCH,dp(l.getContext(),5));lp.topMargin=dp(l.getContext(),3);lp.bottomMargin=dp(l.getContext(),3);l.addView(p,lp);}
    static String clock(long ms){long t=Math.max(0L,ms)/1000,h=t/3600;return h>0?String.format(Locale.ROOT,"%d:%02d:%02d",h,(t/60)%60,t%60):String.format(Locale.ROOT,"%02d:%02d",t/60,t%60);}
    static String rowText(Context c,SeriesProgress268.Row r){
        if(!r.available)return action(c,16);
        if(r.state==SeriesProgress268.DONE)return "✓ "+action(c,4);
        if(r.state==SeriesProgress268.IN_PROGRESS)return r.position>0?clock(r.position)+(r.duration>0?" / "+clock(r.duration):""):action(c,30);
        return "";
    }
    static String count(Context c,SeriesProgress268.ViewState s){
        if(s==null)return action(c,11);
        int n=s.done,total=s.total;
        if(!s.completeList){
            String part=total>=0?s.rows.size()+" / "+total:String.valueOf(s.rows.size());
            return action(c,26)+" "+part+"  ·  "+action(c,4)+" "+n+(total<0?"  ·  "+action(c,31):"");
        }
        if(total==0)return action(c,25);
        if(total<0)return action(c,4)+" "+n+"  ·  "+action(c,31);
        return n+" / "+total+"  "+action(c,4)+"  ·  "+percent(n,total)+"%";
    }
    static int percent(long done,long total){return (int)Math.max(0,Math.min(100,Math.round(100d*done/total)));}
    static String fetchCount(Context c,SeriesProgress268.ViewState s){
        if(s==null)return "";return tr(c,"取得済み ","Fetched ","已取得 ")+s.rows.size()+(s.total>=0?" / "+s.total:"")+(s.total>0?" · "+percent(s.rows.size(),s.total)+"%":"");
    }
    static void metrics(TextView label,ProgressBar bar,SeriesProgress268.ViewState s){
        Context c=label.getContext();
        label.setText(s==null?action(c,11):tr(c,"視聴済み（取得済み動画内） ","Watched (fetched videos) ","已觀看（已取得影片） ")+s.done+" / "+s.rows.size());
        boolean known=s!=null&&!s.rows.isEmpty();
        if(known)bar.setProgress(percent(s.done,s.rows.size()),ExpressiveMotion264.startEnabled(bar));bar.setVisibility(known?View.VISIBLE:View.GONE);
    }
    static void watch(Context c,SeriesProgress268.Catalog cat,SeriesProgress268.ViewState s){
        if(s==null||!SeriesProgress268.fresh(cat))return;
        if(s.first<0){say(c,action(c,s.completeList&&s.total>0?15:10));return;}
        SeriesProgress268.Row target=s.rows.get(s.first);
        if(target.available){launch(c,cat,target);return;}
        if(s.next<0){say(c,action(c,16)+(s.completeList?"":" · "+action(c,10)));return;}
        SeriesProgress268.Row next=s.rows.get(s.next);
        UiDialogs.showBuilder(UiDialogs.builder(c).setTitle(action(c,17))
            .setMessage(title(c,target.title,32)+" · "+action(c,16)+"\n"+title(c,next.title,32)+"\n"+action(c,28))
            .setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(d,w)->launch(c,cat,next)));
    }
    static void launch(Context c,SeriesProgress268.Catalog cat,SeriesProgress268.Row r){
        Activity a=activity(c);
        if(!SeriesProgress268.fresh(cat)||!r.available||a==null||!BookPlayback268.open(a,r.id,r.title,r.state==SeriesProgress268.IN_PROGRESS?Math.max(0,r.position):0))say(c,action(c,16));
    }
    static Section mount(LinearLayout parent,String id,LinearLayout rows,Button more,Button collapse){
        Meta m=HEADERS.remove(parent);if(m==null||!id.equals(m.id))m=new Meta(id,"","",true);
        return new Section(parent,m,rows,more,collapse);
    }
    static final class Section implements View.OnAttachStateChangeListener,SharedPreferences.OnSharedPreferenceChangeListener{
        final Context c;final Meta m;final LinearLayout box,head,rows,filter;final Button list,cont,menu,more,collapse;final static int WINDOW=20;int pageOffset,filteredCount;boolean advance;final TextView caption,author,fetched;final ProgressBar bar;
        NetworkTask task;long revision;boolean expanded,registered;int choice;SeriesProgress268.ViewState state;SeriesProgress268.Catalog catalog;
        Section(LinearLayout box,Meta meta,LinearLayout rows,Button more,Button collapse){
            this.box=box;c=box.getContext();m=meta;this.rows=rows;this.more=more;this.collapse=collapse;expanded=m.detail;
            head=stack(c);head.setPadding(dp(c,8),dp(c,4),dp(c,8),dp(c,4));int idx=box.indexOfChild(rows);box.addView(head,Math.max(0,idx-1));author=label(c,"",12);head.addView(author);caption=label(c,action(c,11),13);head.addView(caption);bar=progress(c);track(head,bar);bar.setVisibility(View.GONE);fetched=label(c,"",12);fetched.setTextColor(DialogColors.muted(ThemeChoice.isNight(c)));head.addView(fetched);
            LinearLayout actions=line(c);head.addView(actions);list=button(c,action(c,0));cont=button(c,action(c,1));NgWidgets269.registerButton(cont,true);menu=NgWidgets269.icon(c,"down",action(c,14));if(!m.detail)tight(actions,list);LinearLayout split=line(c);tight(actions,split);tight(split,cont);icon(split,menu);
            NgWidgets269.connectedAction(cont,menu);list.setOnClickListener(v->{expanded=!expanded;display();if(expanded)NgWidgets269.reveal(rows,true);});cont.setEnabled(false);
            cont.setOnClickListener(v->watch(c,catalog,state));menu.setOnClickListener(v->options());
            filter=line(c);box.addView(filter,box.indexOfChild(rows));rows.addOnAttachStateChangeListener(this);
            more.setOnClickListener(v->{if(state==null){request(0);return;}if(pageOffset+WINDOW<filteredCount){pageOffset+=WINDOW;display();}else{advance=true;request(1);}});
            collapse.setText(action(c,35));collapse.setOnClickListener(v->{pageOffset=Math.max(0,pageOffset-WINDOW);display();});
            display();if(rows.isAttachedToWindow())onViewAttachedToWindow(rows);
        }
        void start(){if(rows.isAttachedToWindow()&&state==null)request(0);}
        void options(){
            final long scope=SeriesProgress268.generation();
            LOCAL.execute(()->{final boolean saved=SeriesProgress268.isRegistered(c,m.id);MAIN.post(()->{if(!rows.isAttachedToWindow()||scope!=SeriesProgress268.generation())return;menuChoices(saved,scope);});});
        }
        void menuChoices(final boolean saved, final long scope){
            NgWidgets269.menu(menu,new String[]{action(c,saved?9:8),action(c,13)},new int[]{saved?android.R.drawable.ic_menu_delete:android.R.drawable.ic_menu_add,android.R.drawable.ic_menu_rotate},i->{
                if(i==1){request(2);return;}
                final String name=titleRaw(),image=imageRaw();
                LOCAL.execute(()->{if(scope!=SeriesProgress268.generation())return;
                    final boolean ok=saved?SeriesProgress268.unregister(c,m.id):SeriesProgress268.register(c,m.id,name,image);
                    MAIN.post(()->{if(scope!=SeriesProgress268.generation()||!rows.isAttachedToWindow())return;
                        if(ok)registered=!saved;say(c,ok?action(c,saved?9:8):action(c,29));});});
            });
        }
        String titleRaw(){return !m.title.isEmpty()?m.title:catalog!=null?safe(catalog.title):"";}
        String imageRaw(){return !safe(m.thumb).isEmpty()?m.thumb:catalog!=null?safe(catalog.thumb):"";}
        void invalidate(){revision++;if(task!=null)task.cancel();task=null;}
        void request(int mode){
            if(task!=null)return;
            final NetworkTask n=new NetworkTask();task=n;long token=++revision;long scope=SeriesProgress268.generation();
            more.setEnabled(false);
            n.start(IO,()->{try{
                SeriesProgress268.Catalog cat=mode==1?SeriesProgress268.more(c,m.id,n):SeriesProgress268.load(c,m.id,mode==2,n);
                if(cat==null)throw new IllegalStateException();SeriesProgress268.ViewState s=SeriesProgress268.view(c,cat);boolean saved=SeriesProgress268.isRegistered(c,m.id);
                MAIN.post(()->{if(!accept(n,token,scope))return;task=null;if(!SeriesProgress268.fresh(cat)){request(0);return;}
                if(advance&&state!=null&&filteredCount>0&&filteredCount%WINDOW==0)pageOffset=filteredCount;advance=false;
                if(mode==2)pageOffset=0;catalog=cat;state=s;registered=saved;display();});
            }catch(Exception e){MAIN.post(()->{if(!accept(n,token,scope))return;task=null;advance=false;display();caption.setText((state==null?"":count(c,state)+"  ·  ")+action(c,12));more.setText(action(c,13));more.setVisibility(View.VISIBLE);});}});
        }
        boolean accept(NetworkTask n,long token,long scope){if(token!=revision||task!=n||n.cancelled()||!rows.isAttachedToWindow())return false;if(scope==SeriesProgress268.generation())return true;task=null;catalog=null;state=null;registered=false;display();request(0);return false;}
        public void onViewAttachedToWindow(View v){android.preference.PreferenceManager.getDefaultSharedPreferences(c).registerOnSharedPreferenceChangeListener(this);request(0);}
        public void onSharedPreferenceChanged(SharedPreferences prefs,String key){if(key!=null&&!key.equals(SeriesProgress268.MARKS))return;
            final SeriesProgress268.Catalog cc=catalog;if(!rows.isAttachedToWindow()||cc==null)return;if(!SeriesProgress268.fresh(cc)){invalidate();state=null;catalog=null;display();request(0);return;}
            LOCAL.execute(()->{SeriesProgress268.ViewState changed=SeriesProgress268.view(c,cc);MAIN.post(()->{if(rows.isAttachedToWindow()&&cc==catalog&&SeriesProgress268.fresh(cc)){state=changed;display();}});});}
        public void onViewDetachedFromWindow(View v){android.preference.PreferenceManager.getDefaultSharedPreferences(c).unregisterOnSharedPreferenceChangeListener(this);invalidate();catalog=null;state=null;rows.removeAllViews();caption.setText(action(c,11));bar.setVisibility(View.GONE);cont.setEnabled(false);}
        void display(){
            author.setText(catalog==null?"":(catalog.owner.isEmpty()?"":catalog.owner+" · ")+(catalog.total>=0?catalog.total+tr(c,"本"," videos"," 部"):""));fetched.setText(fetchCount(c,state));fetched.setVisibility(state==null?View.GONE:View.VISIBLE);author.setVisibility(author.length()==0?View.GONE:View.VISIBLE);metrics(caption,bar,state);
            list.setText(action(c,expanded?33:0));cont.setEnabled(state!=null&&state.first>=0);
            cont.setText(action(c,state!=null&&state.completeList&&state.total>0&&state.first<0?15:1));
            rows.setVisibility(expanded?View.VISIBLE:View.GONE);filter.setVisibility(expanded?View.VISIBLE:View.GONE);
            if(expanded){NgWidgets269.chips(filter,new String[]{action(c,2),action(c,3),action(c,4)},choice,i->{choice=i;pageOffset=0;display();NgWidgets269.motion(rows);});renderRows();}
            boolean hasLocal=pageOffset+WINDOW<filteredCount;
            more.setText(action(c,hasLocal?36:10));more.setEnabled(task==null);
            more.setVisibility(expanded&&(hasLocal||state==null||!state.completeList)?View.VISIBLE:View.GONE);
            collapse.setVisibility(expanded&&pageOffset>0?View.VISIBLE:View.GONE);
        }
        final Map<String,RowUi> visible=new LinkedHashMap<>();SeriesProgress268.Catalog rendered;
        boolean matches(SeriesProgress268.Row r){return choice==0||(choice==2)==(r.state==SeriesProgress268.DONE);}
        void renderRows(){
            if(state==null){rows.removeAllViews();visible.clear();rendered=null;filteredCount=0;return;}
            int n=0;for(SeriesProgress268.Row r:state.rows)if(matches(r))n++;
            filteredCount=n;pageOffset=Math.min(Math.max(0,(n-1)/WINDOW)*WINDOW,pageOffset);
            int idx=-1;Map<String,RowUi> window=new LinkedHashMap<>();ArrayList<SeriesProgress268.Row> slice=new ArrayList<>(WINDOW);
            for(int i=0;i<state.rows.size();i++){
                SeriesProgress268.Row r=state.rows.get(i);if(!matches(r)||++idx<pageOffset)continue;if(idx>=pageOffset+WINDOW)break;
                String key=r.id+"#"+i;RowUi ui=rendered==catalog?visible.get(key):null;if(ui==null)ui=new RowUi(this,r);
                window.put(key,ui);slice.add(r);}
            boolean changed=rendered!=catalog||!visible.keySet().equals(window.keySet())||rows.getChildCount()==0;
            rendered=catalog;if(changed)rows.removeAllViews();
            int i=0;for(RowUi ui:window.values()){ui.bind(slice.get(i++));if(changed)rows.addView(ui.wrap);}
            visible.clear();visible.putAll(window);
            if(n==0&&rows.getChildCount()==0)rows.addView(label(c,action(c,state.completeList&&state.total==0?25:27),14));
        }
        void mark(SeriesProgress268.Row r,boolean done){final SeriesProgress268.Catalog cc=catalog;if(!SeriesProgress268.fresh(cc))return;
            LOCAL.execute(()->{if(!SeriesProgress268.fresh(cc))return;boolean ok=SeriesProgress268.mark(c,r.id,done);
                MAIN.post(()->{if(cc!=catalog||!rows.isAttachedToWindow()||!SeriesProgress268.fresh(cc))return;if(!ok)say(c,action(c,29));});});}
    }
    static final class RowUi{
        final LinearLayout wrap;final Section owner;final TextView status;final ProgressBar progress;final Button more;SeriesProgress268.Row row;
        RowUi(Section s,SeriesProgress268.Row original){
            owner=s;row=original;Context c=s.c;wrap=stack(c);LinearLayout inner=stack(c);
            if(original.available&&original.video!=null){
                VideoDetails.videoRow(inner,original.video,"",()->{if(SeriesProgress268.fresh(s.catalog))SeriesPlayback.open(c,s.m.id,row.video,SeriesPlayback.enabled(c,s.m.id));});
            }
            LinearLayout nativeRow=inner.getChildCount()>0&&inner.getChildAt(0) instanceof LinearLayout?(LinearLayout)inner.getChildAt(0):null;
            if(nativeRow==null){nativeRow=line(c);tight(nativeRow,label(c,title(c,original.title,32),15));inner.addView(nativeRow);}
            nativeRow.setOnLongClickListener(v->{
                if(!SeriesProgress268.fresh(s.catalog)||!row.available||row.video==null)return false;
                Context activity=UiDialogs.owner(c);if(!(activity instanceof Activity)||!FeedVideoMenu266.canUseId(row.id))return false;
                try{JSONObject info=new JSONObject().put("thumbnailUrl",safe(row.thumb));
                    JSONObject video=new JSONObject().put("id",row.id).put("title",row.title).put("duration",row.duration/1000L);
                    FeedVideoMenu266.open((Activity)activity,new FollowFeedData.Item(info,video),v);return true;
                }catch(org.json.JSONException invalid){return false;}
            });
            wrap.addView(inner);
            FrameLayout media=nativeRow.getChildCount()>0&&nativeRow.getChildAt(0) instanceof FrameLayout?(FrameLayout)nativeRow.getChildAt(0):null;
            status=label(c,"",11);
            // Use the existing thumbnail and content columns; the bottom indicator never shades the full video row.
            progress=progress(c);
            if(media!=null){media.addView(progress,new FrameLayout.LayoutParams(MATCH,dp(c,4),Gravity.BOTTOM));status.setTextColor(0xffffffff);status.setTextSize(10);status.setSingleLine(true);status.setEllipsize(TextUtils.TruncateAt.END);status.setPadding(dp(c,3),0,dp(c,3),0);status.setBackgroundColor(0xb3000000);
                media.addView(status,new FrameLayout.LayoutParams(WRAP,WRAP,Gravity.TOP|Gravity.START));}
            else {wrap.addView(status);track(wrap,progress);}
            more=NgWidgets269.icon(c,"⋮",action(c,14));
            // Retain the native title at full content width. Put the action next to metadata,
            // not on its own full-width row and not beside the title.
            LinearLayout content=nativeRow.getChildCount()>1&&nativeRow.getChildAt(1) instanceof LinearLayout?(LinearLayout)nativeRow.getChildAt(1):null;
            if(content!=null&&content.getOrientation()==LinearLayout.VERTICAL&&content.getChildCount()>0){
                View titleView=content.getChildAt(0);if(titleView instanceof TextView){((TextView)titleView).setMaxLines(2);((TextView)titleView).setEllipsize(TextUtils.TruncateAt.END);}icon(nativeRow,more);
            }else icon(nativeRow,more);
            more.setOnClickListener(v->{
                if(!SeriesProgress268.fresh(s.catalog)||safe(row.id).isEmpty())return;
                boolean done=row.state==SeriesProgress268.DONE;
                NgWidgets269.menu(v,new String[]{action(c,done?7:6)},new int[]{android.R.drawable.checkbox_on_background},i->s.mark(row,!done));});
        }
        void bind(SeriesProgress268.Row r){row=r;Context c=wrap.getContext();status.setText(rowText(c,r));status.setVisibility(status.length()==0?View.GONE:View.VISIBLE);more.setEnabled(!safe(r.id).isEmpty());
            boolean known=r.available&&(r.state==SeriesProgress268.DONE||r.state==SeriesProgress268.IN_PROGRESS&&r.position>0&&r.duration>0);
            progress.setVisibility(known?View.VISIBLE:View.GONE);if(known)progress.setProgress(r.state==SeriesProgress268.DONE?100:percent(r.position,r.duration),ExpressiveMotion264.startEnabled(progress));}
    }
    static View global(Activity a){return new SeriesLibraryUi268(a);}
    private SeriesProgressUi268(){}
}
