package e.e.a;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import com.sauzask.nicoid.NicoidVideoFragment;
import java.util.*;
import java.util.concurrent.*;

/** Player and library share one virtualized editor. Nothing is collected while watching. */
public final class BookmarkUi268 {
    private static final Set<Pane> PANES=Collections.newSetFromMap(new WeakHashMap<Pane,Boolean>());
    static void changed(String video){for(Pane p:new ArrayList<>(PANES))if(p!=null&&(p.global||video==null||p.video.equals(video))){p.dirty=true;if(p.isShown()){p.removeCallbacks(p.reload);p.post(p.reload);}}}
    static String tr(Context c,String j,String e,String z){return PanelUi.tr(c,j,e,z);}
    public static String title(Context c){return tr(c,"ブックマーク","Bookmarks","書籤");}
    public static String subtitle(Context c){return tr(c,"動画内の再生位置を保存","Save positions within videos","儲存影片中的播放位置");}
    public static View global(Activity a){return new Pane(a,true);}
    public static void refreshGlobal(View v){if(v instanceof Pane)((Pane)v).load();}
    static int d(Context c,int n){return PanelUi.dp(c,n);}
    static String ts(long ms){long sec=ms/1000,m=(sec/60)%60,t=sec%60;StringBuilder b=new StringBuilder(10);if(sec>=3600)b.append(sec/3600).append(':');if(m<10)b.append('0');b.append(m).append(':');if(t<10)b.append('0');return b.append(t).toString();}
    static String n(String s){return s==null?"":s;}
    static String norm(String s){s=java.text.Normalizer.normalize(n(s),java.text.Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);StringBuilder b=new StringBuilder(s.length());for(int i=0;i<s.length();i++){char c=s.charAt(i);b.append(c>=0x30a1&&c<=0x30f6?(char)(c-0x60):c);}return b.toString();}
    static final class Row {final Bookmarks268.Group group;final Bookmarks268.Mark mark;final boolean open;Row(Bookmarks268.Group g,Bookmarks268.Mark m,boolean open){group=g;mark=m;this.open=open;}}
    static final ExecutorService FILTER=new ThreadPoolExecutor(0,1,8,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>());
    static final android.os.Handler MAIN=new android.os.Handler(android.os.Looper.getMainLooper());
    static List<Row> project(List<Bookmarks268.Group> input,boolean global,int order,String q,Set<String> expanded,Set<String> searchCollapsed){
        List<Bookmarks268.Group> ordered=new ArrayList<>(input);
        if(global){Comparator<Bookmarks268.Group> cmp=Comparator.comparing(g->n(g.title).isEmpty()?g.video:n(g.title),String.CASE_INSENSITIVE_ORDER);
            if(order==1){HashMap<String,Long> latest=new HashMap<>();for(Bookmarks268.Group g:ordered){long time=0;for(Bookmarks268.Mark m:g.rows)time=Math.max(time,m.created);latest.put(g.video,time);}cmp=Comparator.<Bookmarks268.Group>comparingLong(g->latest.get(g.video)).reversed().thenComparing(cmp);}ordered.sort(cmp.thenComparing(g->g.video));}
        List<Row> out=new ArrayList<>();q=norm(q).trim();
        boolean timeQuery=!q.isEmpty();for(int i=0;i<q.length()&&timeQuery;i++){char ch=q.charAt(i);timeQuery=ch==':'||(ch>='0'&&ch<='9');}
        for(Bookmarks268.Group g:ordered){
            if(Thread.currentThread().isInterrupted())return Collections.emptyList();
            boolean match=q.isEmpty()||norm(g.title).contains(q)||norm(g.video).contains(q);
            boolean open=!global||(q.isEmpty()?expanded.contains(g.video):!searchCollapsed.contains(g.video));
            if(global&&match)out.add(new Row(g,null,open));
            if(!open&&match)continue;
            boolean groupAdded=match;
            List<Bookmarks268.Mark> marks=g.rows;
            if(!global&&order==1){marks=new ArrayList<>(marks);marks.sort(Comparator.<Bookmarks268.Mark>comparingLong(m->m.created).reversed().thenComparingLong(m->m.ms));}
            for(Bookmarks268.Mark m:marks)if(match||norm(m.name).contains(q)||norm(m.memo).contains(q)||(timeQuery&&ts(m.ms).contains(q))){
                if(global&&!groupAdded){out.add(new Row(g,null,open));groupAdded=true;}if(open)out.add(new Row(g,m,false));else break;}
        }return out;
    }

    static void countGlyph(TextView text,String kind){ControlChrome270.Glyph g=new ControlChrome270.Glyph(text.getContext(),kind);g.p.setColor(text.getCurrentTextColor());int size=d(text.getContext(),16);g.setBounds(0,0,size,size);text.setCompoundDrawablesRelative(g,null,null,null);text.setCompoundDrawablePadding(d(text.getContext(),4));}
    static final class Pane extends LinearLayout {
        final Activity a;final boolean global;final LinearLayout head,searchHolder;final EditText query;
        final TextView count;final Button add,search,clear,more,remove;final ListView list;final TextView empty;final Rows rows;
        NicoidVideoFragment owner;String video="";int order,gen,projection;boolean selecting,busy,attached,dirty;
        List<Bookmarks268.Group> groups=Collections.emptyList();
        final Set<String> expanded=new HashSet<>(), searchCollapsed=new HashSet<>();
        final Map<String,Set<Long>> selected=new LinkedHashMap<>();
        Future<?> filterTask;
        final Runnable reproject=()->display(),reload=()->load();
        Pane(Activity a,boolean global){super(a);this.a=a;this.global=global;setOrientation(VERTICAL);setLayoutParams(new FrameLayout.LayoutParams(-1,-1));setPadding(0,d(a,4),0,0);
            head=new LinearLayout(a);head.setGravity(Gravity.CENTER_VERTICAL);head.setPadding(d(a,12),0,d(a,8),0);addView(head,new LayoutParams(-1,-2));
            add=PanelUi.button(a,tr(a,"＋ 現在位置を登録","+ Save position","＋ 儲存目前位置"));add.setSingleLine(false);add.setPadding(d(a,10),0,d(a,10),0);NgWidgets269.registerButton(add,true);head.addView(add,new LayoutParams(-2,-2));
            count=PanelUi.text(a,"",13);count.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);count.setPaddingRelative(d(a,12),0,d(a,4),0);head.addView(count,new LayoutParams(0,-2,1));
            search=icon("⌕",tr(a,"ブックマークを検索","Search bookmarks","搜尋書籤"));clear=PanelUi.button(a,tr(a,"完了","Done","完成"));NgWidgets269.dialogAction(clear,false);head.addView(clear,new LayoutParams(-2,-2));remove=icon("trash",tr(a,"削除","Delete","刪除"));remove.setOnClickListener(v->confirmDelete(selected,false));more=icon("⋮",tr(a,"その他","More","更多"));
            
            searchHolder=PanelUi.column(a);addView(searchHolder);query=new EditText(a);query.setSingleLine(true);query.setHint(search.getContentDescription());NgWidgets269.searchField(searchHolder,query);searchHolder.setVisibility(GONE);
            FrameLayout frame=new FrameLayout(a);addView(frame,new LayoutParams(-1,0,1));list=new ListView(a);list.setClipToPadding(false);list.setDivider(new android.graphics.drawable.ColorDrawable((PanelUi.ink(a)&0xffffff)|0x20000000));list.setDividerHeight(d(a,1));frame.addView(list,new FrameLayout.LayoutParams(-1,-1));
            empty=PanelUi.text(a,"",14);empty.setGravity(Gravity.CENTER);empty.setPadding(d(a,12),d(a,8),d(a,12),d(a,8));empty.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);frame.addView(empty,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));
            rows=new Rows();list.setAdapter(rows);NgWidgets269.playerInsets(this,this);
            add.setOnClickListener(v->save());search.setOnClickListener(v->NgWidgets269.searchToggle(search,query,searchHolder));
            clear.setOnClickListener(v->select(false));more.setOnClickListener(v->menu());
            query.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int n,int f){}public void afterTextChanged(Editable e){}public void onTextChanged(CharSequence s,int st,int b,int n){searchCollapsed.clear();removeCallbacks(reproject);postDelayed(reproject,90);}});
            chrome();
        }
        Button icon(String glyph,String desc){Button b=NgWidgets269.icon(a,glyph,desc);LayoutParams lp=new LayoutParams(d(a,48),d(a,48));lp.setMarginStart(d(a,8));head.addView(b,lp);return b;}
        void bind(NicoidVideoFragment player){String id=player==null?"":n(HistoryRules.id(player.b0));if(owner==player&&id.equals(video))return;owner=player;video=id;gen++;projection++;busy=false;groups=Collections.emptyList();selected.clear();selecting=false;rows.items=Collections.emptyList();rows.notifyDataSetChanged();chrome();if(attached)load();}
        protected void onAttachedToWindow(){super.onAttachedToWindow();attached=true;PANES.add(this);load();}
        protected void onDetachedFromWindow(){PANES.remove(this);removeCallbacks(reload);attached=false;gen++;projection++;if(filterTask!=null)filterTask.cancel(true);removeCallbacks(reproject);busy=false;super.onDetachedFromWindow();}
        String current(){return owner==null?"":n(HistoryRules.id(owner.b0));}
        protected void onMeasure(int width,int height){
            if(add!=null&&add.getVisibility()==VISIBLE&&MeasureSpec.getMode(width)!=MeasureSpec.UNSPECIFIED){
                int rest=MeasureSpec.getSize(width)-getPaddingLeft()-getPaddingRight()-d(a,92)-(int)Math.ceil(count.getPaint().measureText(count.getText().toString()))-d(a,12);
                int max=Math.max(d(a,48),rest);if(add.getMaxWidth()!=max)add.setMaxWidth(max);}
            super.onMeasure(width,height);}
        protected void onVisibilityChanged(View view,int visibility){super.onVisibilityChanged(view,visibility);if(visibility==VISIBLE&&attached&&dirty&&isShown()){removeCallbacks(reload);post(reload);}}
        void load(){removeCallbacks(reload);if(!attached)return;dirty=false;if(!global&&!video.equals(current())){bind(owner);return;}if(!global&&video.isEmpty()){display();return;}int token=++gen;Bookmarks268.Result result=(data,status)->{if(!attached||token!=gen)return;if("ok".equals(status)){groups=data;display();}else{notice(status);}};if(global)Bookmarks268.all(a,result);else Bookmarks268.load(a,video,result);}
        String label(int x){return tr(a,x==1?"名前":x==2?"メモ":x==3?"編集":x==4?"削除":x==5?"キャンセル":x==6?"複数選択":x==7?"登録日時順":x==8?"再生時間順":x==9?"タイトル順":"保存",x==1?"Name":x==2?"Note":x==3?"Edit":x==4?"Delete":x==5?"Cancel":x==6?"Select multiple":x==7?"Date added":x==8?"Playback position":x==9?"Title":"Save",x==1?"名稱":x==2?"備註":x==3?"編輯":x==4?"刪除":x==5?"取消":x==6?"多選":x==7?"依新增時間":x==8?"依播放位置":x==9?"依標題":"儲存");}
        String quantity(int n){return tr(a,n+"件",n+(n==1?" bookmark":" bookmarks"),n+" 個書籤");}
        void chrome(){int n=0;for(Bookmarks268.Group g:groups)n+=g.rows.size();int chosen=0;for(Set<Long>s:selected.values())chosen+=s.size();count.setText(selecting?tr(a,chosen+"件選択",chosen+" selected","已選 "+chosen+" 個"):global?tr(a,groups.size()+"動画 / "+n+"件",groups.size()+" videos / "+n+" bookmarks",groups.size()+" 部影片 / "+n+" 個書籤"):quantity(n));count.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);countGlyph(count,selecting?"✓":"bookmark");
            add.setVisibility(!global&&!selecting?VISIBLE:GONE);add.setEnabled(!busy&&!video.isEmpty());search.setVisibility(global&&!selecting?VISIBLE:GONE);clear.setVisibility(selecting?VISIBLE:GONE);remove.setVisibility(selecting?VISIBLE:GONE);remove.setEnabled(!selected.isEmpty());more.setEnabled(!busy);empty.setText(!query.getText().toString().isEmpty()?tr(a,"一致するブックマークはありません","No matching bookmarks","沒有相符書籤"):global?tr(a,"動画の再生画面でブックマークを登録できます","Save a position from a video’s Bookmarks tab","可在影片播放畫面的書籤分頁儲存位置"):tr(a,"残したい場面で「現在位置を登録」をタップ","Tap Save position at a moment you want to keep","在想保留的畫面點選「儲存目前位置」"));empty.setVisibility(rows.items.isEmpty()?VISIBLE:GONE);}
        void display(){final int token=++projection;if(filterTask!=null)filterTask.cancel(true);final List<Bookmarks268.Group> input=groups;final Set<String> ex=new HashSet<>(expanded);final Set<String> sc=new HashSet<>(searchCollapsed);final String text=query.getText().toString();final int sort=order;
            int size=0;for(Bookmarks268.Group g:input){size+=g.rows.size();if(size>=200)break;}
            if(size<200){render(project(input,global,sort,text,ex,sc));return;}filterTask=FILTER.submit(()->{List<Row> result=project(input,global,sort,text,ex,sc);MAIN.post(()->{if(attached&&token==projection)render(result);});});}
        void render(List<Row> result){rows.items=result;rows.notifyDataSetChanged();chrome();}
        void notice(String s){String msg="duplicate".equals(s)?tr(a,"この位置は登録済みです","This position is already saved","此位置已儲存"):"missing".equals(s)?tr(a,"項目が見つかりません","Item not found","找不到項目"):"invalid".equals(s)?tr(a,"この再生位置は利用できません","This playback position is unavailable","目前無法使用此播放位置"):tr(a,"ブックマークを読み書きできませんでした","Could not read or save bookmarks","無法讀取或儲存書籤");Toast.makeText(a,msg,Toast.LENGTH_SHORT).show();}
        void save(){if(busy||owner==null||video.isEmpty()||!video.equals(current())){notice("invalid");return;}long ms=BookPlayback268.position(owner,video);if(ms<0){notice("invalid");return;}busy=true;chrome();final String id=video;Bookmarks268.add(a,id,BookPlayback268.title(owner,id),BookPlayback268.thumb(owner,id),ms,(data,status)->{if(!attached||!id.equals(video))return;busy=false;chrome();if("ok".equals(status)){NgWidgets269.motion(count);Toast.makeText(a,tr(a,ts(ms)+" を登録しました","Saved "+ts(ms),"已儲存 "+ts(ms)),Toast.LENGTH_SHORT).show();}else notice(status);load();});}
        void menu(){if(selecting){NgWidgets269.menu(more,new String[]{tr(a,"すべて選択","Select all","全選"),tr(a,"選択を解除","Clear selection","清除選取"),label(4)},i->{if(i==2){confirmDelete(selected,false);return;}selected.clear();if(i==0)for(Row r:rows.items){if(r.mark!=null)bucket(r.group.video).add(r.mark.ms);else if(query.length()==0)for(Bookmarks268.Mark m:r.group.rows)bucket(r.group.video).add(m.ms);}rows.notifyDataSetChanged();chrome();});return;}
            ArrayList<String> labels=new ArrayList<>();labels.add(label(global?9:8));labels.add(label(7));labels.add(label(6));if(!global)labels.add(tr(a,"この動画のブックマークを全削除","Delete all bookmarks for this video","刪除此影片的所有書籤"));NgWidgets269.menu(more,labels.toArray(new String[0]),null,order,i->{if(i<2){order=i;display();}else if(i==2)select(true);else{Map<String,Set<Long>> del=new HashMap<>();for(Bookmarks268.Group g:groups)if(g.video.equals(video)){Set<Long> ids=new HashSet<>();for(Bookmarks268.Mark m:g.rows)ids.add(m.ms);del.put(video,ids);}confirmDelete(del,true);}});}
        Set<Long> bucket(String id){Set<Long> ids=selected.get(id);if(ids==null){ids=new HashSet<>();selected.put(id,ids);}return ids;}
        boolean checked(Row r){Set<Long> ids=selected.get(r.group.video);if(ids==null)return false;if(r.mark!=null)return ids.contains(r.mark.ms);for(Bookmarks268.Mark m:r.group.rows)if(!ids.contains(m.ms))return false;return !r.group.rows.isEmpty();}
        void toggle(Row r){Set<Long> ids=bucket(r.group.video);if(r.mark==null){if(checked(r))ids.clear();else for(Bookmarks268.Mark m:r.group.rows)ids.add(m.ms);}else if(!ids.add(r.mark.ms))ids.remove(r.mark.ms);if(ids.isEmpty())selected.remove(r.group.video);rows.notifyDataSetChanged();chrome();}
        void select(boolean on){selecting=on;if(!on){selected.clear();head.setBackground(null);}else{NgWidgets269.motion(head);SelectionGlass291.apply(head,false);}rows.notifyDataSetChanged();chrome();}
        void tap(Row r){if(selecting){toggle(r);return;}if(r.mark==null){Set<String> set=norm(query.getText().toString()).trim().isEmpty()?expanded:searchCollapsed;if(!set.add(r.group.video))set.remove(r.group.video);display();return;}boolean ok=global?BookPlayback268.open(a,r.group.video,r.group.title,r.mark.ms):BookPlayback268.seek(owner,r.group.video,r.mark.ms);if(!ok)notice("invalid");}
        void edit(Row r){LinearLayout form=NgWidgets269.form(a);EditText name=field(form,label(1),r.mark.name,true);EditText memo=field(form,label(2),r.mark.memo,false);ScrollView scroll=new ScrollView(a);scroll.addView(form);
            AlertDialog dialog=UiDialogs.builder(a).setTitle(label(3)+" · "+ts(r.mark.ms)).setView(scroll).setNegativeButton(label(5),null).setPositiveButton(label(10),null).create();NgWidgets269.showForm(dialog);NgWidgets269.frame(dialog,a,520);dialog.getButton(-1).setOnClickListener(v->{v.setEnabled(false);Bookmarks268.edit(a,r.group.video,r.mark.ms,name.getText().toString(),memo.getText().toString(),(data,status)->{if(!dialog.isShowing())return;if("ok".equals(status)){dialog.dismiss();load();}else{v.setEnabled(true);notice(status);}});});}
        EditText field(LinearLayout parent,String hint,String val,boolean single){parent.addView(PanelUi.text(a,hint,13));EditText e=new EditText(a);e.setHint(hint);e.setSingleLine(single);e.setMaxLines(single?1:4);e.setText(n(val));NgWidgets269.field(parent,e);return e;}
        void confirmDelete(Map<String,Set<Long>> selected,boolean whole){Map<String,long[]> del=new LinkedHashMap<>();int count=0;for(Map.Entry<String,Set<Long>> e:selected.entrySet()){long[] ids=new long[e.getValue().size()];int i=0;for(Long l:e.getValue())ids[i++]=l;if(ids.length>0){del.put(e.getKey(),ids);count+=ids.length;}}if(count==0)return;
            String what=whole?tr(a,"この動画のブックマークをすべて削除しますか","Delete all bookmarks for this video?","要刪除此影片的所有書籤嗎"):tr(a,"選択したブックマークを削除しますか","Delete the selected bookmarks?","要刪除選取的書籤嗎");
            AlertDialog dialog=UiDialogs.builder(a).setTitle(what).setMessage(quantity(count)).setNegativeButton(label(5),null).setPositiveButton(label(4),(d,w)->Bookmarks268.deleteBatch(a,del,(data,status)->{if(!attached)return;if("ok".equals(status)){this.selected.clear();chrome();}else notice(status);load();})).create();UiDialogs.show(dialog);}
        final class Rows extends BaseAdapter{
            List<Row> items=Collections.emptyList();public int getCount(){return items.size();}public Row getItem(int i){return items.get(i);}public long getItemId(int p){return p;}
            public View getView(int pos,View convert,ViewGroup parent){Cell cell=convert instanceof Cell?(Cell)convert:new Cell(a);cell.bindRow(getItem(pos));return cell;}
        }
        final class Cell extends LinearLayout{
            final LinearLayout info,foot;final TextView line,sub,markCount,duration,timeLabel;final ImageView picture;final FrameLayout media;final CheckBox check;final Button overflow;Row bound;
            Cell(Context c){super(c);setLayoutParams(new AbsListView.LayoutParams(-1,-2));setOrientation(HORIZONTAL);setGravity(Gravity.CENTER_VERTICAL);setMinimumHeight(d(c,48));setPadding(d(c,12),d(c,4),d(c,8),d(c,4));check=new CheckBox(c);PanelUi.tint(check);check.setClickable(false);check.setFocusable(false);check.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);addView(check,new LayoutParams(-2,-2));picture=new ImageView(c);picture.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);picture.setScaleType(ImageView.ScaleType.CENTER_INSIDE);media=new FrameLayout(c);media.addView(picture,new FrameLayout.LayoutParams(-1,-1));
            duration=PanelUi.text(c,"",11);duration.setTextColor(Color.WHITE);duration.setBackground(PanelUi.round(c,0xc9000000,4));duration.setPadding(d(c,3),0,d(c,3),0);FrameLayout.LayoutParams dur=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.END);dur.setMargins(0,0,d(c,3),d(c,3));media.addView(duration,dur);timeLabel=PanelUi.text(c,"",13);timeLabel.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);timeLabel.setTextColor(UiDialogs.accent(c));timeLabel.setTypeface(timeLabel.getTypeface(),Typeface.NORMAL);timeLabel.setPadding(0,0,0,0);timeLabel.setMaxLines(1);timeLabel.setHorizontallyScrolling(false);timeLabel.setBackground(null);timeLabel.setVisibility(GONE);addView(media,new LayoutParams(d(c,40),d(c,40)));addView(timeLabel,new LayoutParams(d(c,56),-2));info=PanelUi.column(c);info.setGravity(Gravity.CENTER_VERTICAL);info.setPaddingRelative(d(c,8),0,0,0);line=PanelUi.text(c,"",15);line.setPadding(0,0,0,0);line.setIncludeFontPadding(false);line.setMaxLines(2);line.setEllipsize(TextUtils.TruncateAt.END);sub=PanelUi.text(c,"",12);sub.setPadding(0,0,0,0);sub.setIncludeFontPadding(false);sub.setMaxLines(2);sub.setEllipsize(TextUtils.TruncateAt.END);sub.setTextColor(DialogColors.muted(ThemeChoice.isNight(c)));info.addView(line);foot=new LinearLayout(c);foot.setGravity(Gravity.CENTER_VERTICAL);foot.addView(sub,new LayoutParams(0,-2,1));markCount=PanelUi.text(c,"",12);markCount.setPadding(0,0,0,0);markCount.setIncludeFontPadding(false);markCount.setTextColor(UiDialogs.accent(c));foot.addView(markCount,new LayoutParams(-2,-2));LayoutParams footSlot=new LayoutParams(-1,-2);footSlot.topMargin=d(c,3);info.addView(foot,footSlot);addView(info,new LayoutParams(0,-2,1));overflow=NgWidgets269.icon(c,"⋮",tr(c,"その他","More","更多"));LayoutParams p=new LayoutParams(d(c,48),d(c,48));p.setMarginStart(d(c,8));p.gravity=Gravity.CENTER_VERTICAL;addView(overflow,p);NgWidgets269.feedback(this,0);setFocusable(true);}
            void metadata(Row r,QueueMetadata265.Meta m){
                sub.setText(m.owner);sub.setVisibility(m.owner.isEmpty()?GONE:VISIBLE);
                markCount.setText(quantity(r.group.rows.size()));countGlyph(markCount,"bookmark");markCount.setVisibility(VISIBLE);
                duration.setText(m.seconds>0?ts(m.seconds*1000):"");duration.setVisibility(m.seconds>0?VISIBLE:GONE);
                String url=m.thumb.isEmpty()?r.group.thumb:m.thumb;
                if(!url.isEmpty())ThumbnailCorners.load(url,picture,null);
                else{ShortImages.load("",picture,null);picture.setImageDrawable(new BookmarkThumb268.Icon(a,true));}
            }
            void bindRow(Row r){boolean group=r.mark==null;boolean memo=!group&&!n(r.mark.memo).isEmpty();int inset=d(a,memo?8:4);setPadding(d(a,12),inset,d(a,8),inset);sub.setMaxLines(group?2:4);sub.setLineSpacing(d(a,memo?2:0),1f);((LayoutParams)foot.getLayoutParams()).topMargin=d(a,memo?4:3);int gravity=group?Gravity.TOP:Gravity.CENTER_VERTICAL;((LayoutParams)overflow.getLayoutParams()).gravity=gravity;((LayoutParams)media.getLayoutParams()).gravity=gravity;((LayoutParams)check.getLayoutParams()).gravity=gravity;boolean sel=checked(r);setSelected(selecting&&sel);setBackground(selecting&&sel?new android.graphics.drawable.ColorDrawable(ControlChrome270.neutral(a,0x26)):new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));check.setVisibility(selecting?VISIBLE:GONE);check.setChecked(sel);media.setVisibility(group&&!selecting?VISIBLE:GONE);picture.setTag(null);picture.setImageDrawable(null);
                boolean same=bound!=null&&bound.mark==null&&group&&bound.group.video.equals(r.group.video);
                boolean changed=same&&bound.open!=r.open;bound=r;overflow.animate().cancel();overflow.setVisibility(selecting?GONE:VISIBLE);
                if(group){
                    timeLabel.setVisibility(GONE);picture.setVisibility(VISIBLE);line.setText(n(r.group.title).isEmpty()?r.group.video:r.group.title);sub.setVisibility(VISIBLE);
                    media.getLayoutParams().width=d(a,112);media.getLayoutParams().height=d(a,63);media.setBackground(null);picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    boolean open=r.open;line.setMaxLines(open?Integer.MAX_VALUE:3);line.setEllipsize(open?null:TextUtils.TruncateAt.END);foot.setVisibility(VISIBLE);
                    if(!same)NgWidgets269.glyph(overflow,false);
                    overflow.setContentDescription(open?tr(a,"折りたたむ","Collapse","收合"):tr(a,"展開","Expand","展開"));
                    float angle=open?180:0;
                    if(changed&&ExpressiveMotion264.startEnabled(overflow))overflow.animate().rotation(angle).setDuration(250).setInterpolator(ExpressiveMotion264.fastSpatial()).start();
                    else overflow.setRotation(angle);
                    overflow.setOnClickListener(v->tap(r));metadata(r,BookmarkMeta269.cached(r.group.video));
                    post(()->{if(bound==r&&isAttachedToWindow()&&isShown())BookmarkMeta269.load(a,r.group.video,m->{if(bound==r&&isAttachedToWindow())metadata(r,m);});});
                }
                else{line.setMaxLines(2);line.setEllipsize(TextUtils.TruncateAt.END);foot.setVisibility(n(r.mark.memo).isEmpty()?GONE:VISIBLE);overflow.setRotation(0);ControlChrome270.glyph(overflow,"⋮");markCount.setVisibility(GONE);duration.setVisibility(GONE);
                    media.setBackground(null);picture.setVisibility(GONE);timeLabel.setVisibility(selecting?GONE:VISIBLE);String stamp="▶ "+ts(r.mark.ms);timeLabel.setText(stamp);timeLabel.getLayoutParams().width=Math.max(d(a,56),(int)Math.ceil(timeLabel.getPaint().measureText(stamp))+d(a,2));timeLabel.requestLayout();
                    picture.setScaleType(ImageView.ScaleType.CENTER_INSIDE);ShortImages.load("",picture,null);
                    String time=ts(r.mark.ms),name=n(r.mark.name);android.text.SpannableString str=new android.text.SpannableString(time+(name.isEmpty()?"":"   "+name));str.setSpan(new android.text.style.ForegroundColorSpan(UiDialogs.accent(a)),0,time.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);str.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),0,time.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);line.setText(selecting?str:(name.isEmpty()?tr(a,"ブックマーク","Bookmark","書籤"):name));sub.setText(r.mark.memo);sub.setVisibility(n(r.mark.memo).isEmpty()?GONE:VISIBLE);picture.setImageDrawable(null);}
                media.requestLayout();setOnClickListener(v->tap(r));setOnLongClickListener(v->{if(!selecting)select(true);toggle(r);return true;});if(group)return;overflow.setContentDescription(tr(a,"その他","More","更多")+" · "+line.getText());overflow.setOnClickListener(v->NgWidgets269.menu(v,new String[]{label(3),label(4)},new int[]{android.R.drawable.ic_menu_edit,android.R.drawable.ic_menu_delete},i->{if(i==0)edit(r);else{Map<String,Set<Long>> x=Collections.singletonMap(r.group.video,Collections.singleton(r.mark.ms));confirmDelete(x,false);}}));}
        }
    }
}
