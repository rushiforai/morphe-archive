package e.e.a;
import android.app.*;
import android.animation.ValueAnimator;
import android.graphics.*;
import android.os.Bundle;
import android.content.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class WatchStatsUi268 {
    private static String tr(Activity a,String j,String e,String z){return LocalNgUi268.tr(a,j,e,z);}
    static void show(Activity a){a.startActivity(WatchStatsRoute269.intent(a));}
    static View page(Activity a){Page page=new Page(a);page.build();return page;}
    private static final String[] JA={"概要","視聴傾向","コンテンツ","再生分析","ランキング"},EN={"Overview","Trends","Content","Playback","Rankings"},ZH={"總覽","觀看趨勢","內容","播放分析","排行榜"};
    static final class Page extends LinearLayout implements WatchStatsPager270.Screens{
        final Activity a;String from,to;int period,section,trend=0,rank=0;long prevFrom=Long.MIN_VALUE,prevTo=Long.MIN_VALUE,month=Long.MIN_VALUE;long lastTotal=-1;
        final Map<String,Map<String,Long>> history=new HashMap<>();final Map<String,Integer> positions=new HashMap<>();final Map<String,String> selected=new HashMap<>();
        LinearLayout tabs,custom; Button periodButton,startButton,endButton;String[] options,range,sections;
        WatchStatsReport270 report;WatchStatsPager270 pager;int serial;long lastRevision=-1;String lastRange="";
        Page(Activity a){super(a);this.a=a;}
        void build(){
            setId(0x17680002);setOrientation(VERTICAL);setLayoutParams(new LayoutParams(-1,-1));setPadding(dp(a,10),0,dp(a,10),0);
            android.content.SharedPreferences prefs=LocalNgStore268.prefs(a);
            section=bound(prefs.getInt("nicoid_stats_section_270",0),4);period=bound(prefs.getInt("nicoid_stats_period_269",4),5);
            range=new String[]{prefs.getString("nicoid_stats_start_269",java.time.LocalDate.now().minusDays(6).toString()),prefs.getString("nicoid_stats_end_269",java.time.LocalDate.now().toString())};
            if(WatchStatsReport270.day(range[0])==Long.MIN_VALUE||range[0].startsWith("0000"))range[0]=java.time.LocalDate.now().minusDays(6).toString();
            if(WatchStatsReport270.day(range[1])==Long.MIN_VALUE)range[1]=java.time.LocalDate.now().toString();
            options=new String[]{tr(a,"今日","Today","今天"),tr(a,"今週","This week","本週"),tr(a,"今月","This month","本月"),tr(a,"今年","This year","今年"),tr(a,"全期間","All time","所有期間"),tr(a,"期間指定","Custom range","自訂期間")};
            sections=new String[5];for(int i=0;i<5;i++)sections[i]=tr(a,JA[i],EN[i],ZH[i]);
            LinearLayout bar=new LinearLayout(a);bar.setGravity(Gravity.CENTER_VERTICAL);addView(bar);
            periodButton=LocalNgUi268.button(a,"");bar.addView(periodButton,-2,-2);bar.addView(new View(a),new LayoutParams(0,1,1));
            Button menu=NgWidgets269.icon(a,"⋮",tr(a,"統計メニュー","Statistics menu","統計選單"));bar.addView(menu,dp(a,48),dp(a,48));menu.setOnClickListener(v->menu(menu));
            periodButton.setOnClickListener(v->NgWidgets269.menu(periodButton,options,i->{if(i!=period){period=i;prefs.edit().putInt("nicoid_stats_period_269",i).apply();refreshData(true);}}));
            custom=new LinearLayout(a);startButton=LocalNgUi268.button(a,"");endButton=LocalNgUi268.button(a,"");NgWidgets269.group(custom,startButton,endButton);addView(custom);
            startButton.setOnClickListener(v->pick(0));endButton.setOnClickListener(v->pick(1));
            tabs=new LinearLayout(a);addView(tabs);NgWidgets269.tabs(tabs,sections,section,i->{if(pager!=null)pager.tap(i);});
            pager=new WatchStatsPager270(a,section,this);addView(pager,new LayoutParams(-1,0,1));NgWidgets269.playerInsets(this,pager);
            refreshData(true);
        }
        protected android.os.Parcelable onSaveInstanceState(){
            Bundle b=new Bundle();b.putParcelable("root",super.onSaveInstanceState());b.putInt("section",section);b.putInt("rank",rank);b.putInt("trend",trend);b.putLong("month",month);
            if(pager!=null&&pager.current!=null){pager.scroll[section]=pager.current.getScrollY();b.putIntArray("scroll",pager.scroll.clone());}Bundle marks=new Bundle();int count=0;for(Map.Entry<String,String> e:selected.entrySet())if(count++<100)marks.putString(e.getKey(),e.getValue());b.putBundle("marks",marks);return b;}
        protected void onRestoreInstanceState(android.os.Parcelable state){if(!(state instanceof Bundle)){super.onRestoreInstanceState(state);return;}Bundle b=(Bundle)state;super.onRestoreInstanceState(b.getParcelable("root"));section=bound(b.getInt("section"),4);rank=bound(b.getInt("rank"),5);trend=bound(b.getInt("trend"),4);month=b.getLong("month",Long.MIN_VALUE);Bundle marks=b.getBundle("marks");if(marks!=null)for(String k:marks.keySet())selected.put(k,marks.getString(k));
            if(pager!=null){pager.reset();if(pager.current!=null){pager.removeView(pager.current);pager.current=null;}pager.index=section;int[] y=b.getIntArray("scroll");if(y!=null)System.arraycopy(y,0,pager.scroll,0,Math.min(y.length,5));pager.mount();selected(section);}}
        void menu(View button){String[] choices={tr(a,"記録設定","Recording settings","記錄設定"),tr(a,"集計方法","How statistics work","統計方式"),tr(a,"エクスポート","Export","匯出"),tr(a,"統計を削除","Delete statistics","刪除統計")};
            NgWidgets269.menu(button,choices,i->{if(i==0){boolean on=LocalNgStore268.prefs(a).getBoolean(WatchStats268.ENABLED,true);
                LinearLayout field=NgWidgets269.form(a);CheckBox cb=NgWidgets269.check(a,tr(a,"視聴統計を記録","Record viewing statistics","記錄觀看統計"),on);field.addView(cb);
                AlertDialog d=UiDialogs.builder(a).setTitle(choices[0]).setView(field).setNegativeButton(tr(a,"キャンセル","Cancel","取消"),null).setPositiveButton("OK",(x,w)->{WatchStats268.enable(a,cb.isChecked());refresh();}).create();UiDialogs.show(d);NgWidgets269.glass(d,field);
            }else if(i==1){UiDialogs.show(UiDialogs.builder(a).setTitle(choices[1]).setMessage(tr(a,"本体での実再生時間を集計し、停止・読み込み・シーク中は除外します。再生回数は期間内に視聴したセッション数で、同一セッションのモード切替は1回です。再視聴は保存記録で2回目以降のセッション、視聴率は総尺の分かる動画で重複を除く実視聴区間の割合です。記録のない期間の比較や未計測値は未算出です","Only measured playback counts; pauses, buffering and seeks are excluded. Plays are distinct sessions in the period. Switching modes in a session is not another play. Rewatches are subsequent recorded sessions. Coverage uses observed, nonoverlapping positions in videos of known length. Missing observations and comparisons without a baseline are unavailable","僅計算本機實際播放時間，不含暫停、載入及跳轉。播放次數依時段內獨立工作階段計算，切換模式不重複計數。第二次以後的記錄為重看。觀看涵蓋率只統計已知片長影片的實際觀看區段並排除重疊，無基準或未量測的資料不估算")).setPositiveButton("OK",null).create());
            }else if(i==2){WatchStatsExport270.open(a);}
            else UiDialogs.show(UiDialogs.builder(a).setTitle(choices[i]).setMessage(tr(a,"記録済みの視聴統計をすべて削除しますか","Delete all recorded viewing statistics?","刪除所有已記錄的觀看統計？")).setNegativeButton(tr(a,"キャンセル","Cancel","取消"),null).setPositiveButton(tr(a,"削除","Delete","刪除"),(d,w)->{WatchStats268.clear(a);history.clear();positions.clear();selected.clear();refreshData(true);}).create());});}
        void pick(int i){java.time.ZoneId tz=java.time.ZoneId.of("Asia/Tokyo");long seed=java.time.LocalDate.parse(range[i]).atStartOfDay(tz).toInstant().toEpochMilli();
            SearchRange.picker(a,seed,t->{range[i]=java.time.Instant.ofEpochMilli(t).atZone(tz).toLocalDate().toString();LocalNgStore268.prefs(a).edit().putString(i==0?"nicoid_stats_start_269":"nicoid_stats_end_269",range[i]).apply();refreshData(true);});}
        void refresh(){if(pager!=null)refreshData(false);}final Runnable ready=()->{if(aIsAlive())refreshData(false);};boolean aIsAlive(){return !a.isDestroyed()&&!a.isFinishing();}
        void refreshData(boolean reset){
            java.time.LocalDate end=java.time.LocalDate.now(),start=end,prev=null,pe=null;
            if(period==1){start=end.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.temporal.WeekFields.of(Locale.getDefault()).getFirstDayOfWeek()));prev=start.minusWeeks(1);pe=end.minusWeeks(1);}
            else if(period==2){start=end.withDayOfMonth(1);prev=start.minusMonths(1);pe=end.minusMonths(1);}
            else if(period==3){start=end.withDayOfYear(1);prev=start.minusYears(1);pe=end.minusYears(1);}
            from=period==4?"0000-01-01":period==5?range[0]:start.toString();to=period==5?range[1]:end.toString();
            prevFrom=prev==null?Long.MIN_VALUE:prev.toEpochDay();prevTo=pe==null?Long.MIN_VALUE:pe.toEpochDay();
            periodButton.setText(options[period]+"  ▾");custom.setVisibility(period==5?VISIBLE:GONE);startButton.setText(range[0]);endButton.setText(range[1]);
            final List<WatchStats268.Entry> records=WatchStats268.entries(a);
            if(WatchStats268.loading()){report=null;if(pager.current==null)pager.mount();WatchStats268.whenReady(a,ready);return;}
            if(WatchStats268.unreadable()){serial++;report=null;pager.reload(false);return;}
            String filter=from+"|"+to+"|"+period;long rev=WatchStats268.contentVersion();if(!reset&&lastRevision==rev&&filter.equals(lastRange))return;lastRevision=rev;lastRange=filter;int ticket=++serial;String lo=from,hi=to;long pf=prevFrom,pt=prevTo;
            if(reset){month=Long.MIN_VALUE;selected.clear();}
            if(records.size()<240){report=new WatchStatsReport270(records,lo,hi,pf,pt);pager.reload(reset);}
            else {if(pager.current==null)pager.mount();LOOKUP.execute(()->{WatchStatsReport270 next=new WatchStatsReport270(records,lo,hi,pf,pt);post(()->{if(serial!=ticket)return;report=next;pager.reload(reset);});});}
        }
        public ScrollView page(int i){ScrollView s=new ScrollView(a);s.setFillViewport(true);LinearLayout body=PanelUi.column(a);s.addView(body,new FrameLayout.LayoutParams(-1,-2));if(report!=null)dashboard(a,this,body,report,i);else if(WatchStats268.unreadable())card(a,body,tr(a,"保存した統計を読み込めません","Saved statistics could not be read","無法讀取已儲存的統計"));else body.addView(new ProgressBar(a),-1,dp(a,48));return s;}
        public void selected(int i){section=i;LocalNgStore268.prefs(a).edit().putInt("nicoid_stats_section_270",i).apply();NgWidgets269.tabs(tabs,sections,i,n->pager.tap(n));revealSelected(true);}
        // The selected tab must be visible after restore/rotation as well as after a tap/swipe.
        void revealSelected(boolean animated){if(tabs==null||!(tabs.getTag() instanceof NgWidgets269.Strip))return;NgWidgets269.Strip strip=(NgWidgets269.Strip)tabs.getTag();if(!(strip.getParent() instanceof HorizontalScrollView))return;
            HorizontalScrollView viewport=(HorizontalScrollView)strip.getParent();View cell=strip.cells[section];if(viewport.getWidth()<=0||cell.getWidth()<=0)return;
            int x=viewport.getScrollX(),w=viewport.getWidth()-viewport.getPaddingStart()-viewport.getPaddingEnd(),left=cell.getLeft(),right=cell.getRight();int target=left<x?left:right>x+w?right-w:x;
            if(target!=x){if(animated&&ExpressiveMotion264.startEnabled(viewport))viewport.smoothScrollTo(target,0);else viewport.scrollTo(target,0);}}
        protected void onLayout(boolean changed,int l,int t,int r,int b){super.onLayout(changed,l,t,r,b);if(changed)revealSelected(false);}
        public void position(int to,float f){if(!(tabs.getTag() instanceof NgWidgets269.Strip))return;NgWidgets269.Strip strip=(NgWidgets269.Strip)tabs.getTag();if(strip.indicator!=null)strip.indicator.cancel();View u=strip.cells[section],v=strip.cells[to];float bump=Math.abs(v.getLeft()-u.getLeft())*.12f*(float)Math.sin(Math.PI*f);strip.x=u.getLeft()+(v.getLeft()-u.getLeft())*f-bump;strip.w=u.getWidth()+(v.getWidth()-u.getWidth())*f+2*bump;strip.invalidate();}
    }
    private static int bound(int n,int max){return Math.max(0,Math.min(n,max));}
    private static String duration(Activity a,long ms){if(ms<0)return na(a);long s=ms/1000;if(ms<60000)return String.format(Locale.getDefault(),ms%1000==0?"%.0f":"%.1f",ms/1000d)+tr(a,"秒"," s"," 秒");long m=s/60;if(m<60)return m+tr(a,"分 "," m "," 分 ")+s%60+tr(a,"秒"," s"," 秒");return m/60+tr(a,"時間 "," h "," 小時 ")+m%60+tr(a,"分"," m"," 分");}
    private static String na(Activity a){return tr(a,"未算出","Unavailable","無法計算");}
    static void dashboard(Activity a,Page p,LinearLayout body,WatchStatsReport270 r,int section){
        if(r.from>r.to){card(a,body,tr(a,"終了日を開始日以降にしてください","End date must follow or equal start date","結束日期不得早於開始日期"));return;}
        if(r.ms==0){LinearLayout empty=card(a,body,tr(a,"この期間の視聴記録はありません","No viewing records in this period","此期間沒有觀看記錄"));line(a,empty,tr(a,"別の期間を選ぶか、再生後に確認してください","Choose another period or return after playback","請選擇其他期間或播放後再查看"),14);return;}
        String days=tr(a,"日"," d"," 天");String u=tr(a,"不明/未分類","Unknown / unclassified","不明/未分類");
        if(section==0){
            LinearLayout summary=card(a,body,tr(a,"視聴サマリー","Viewing summary","觀看摘要"));
            TextView t=tile(a,summary,tr(a,"合計視聴時間","Total watch time","總觀看時間"),duration(a,r.ms),0,true);
            countUp(a,t,p.lastTotal,r.ms);p.lastTotal=r.ms;
            line(a,summary,tr(a,"本体で計測した視聴時間","Playback measured on this device","本機量測的觀看時間"),12);
            if(WatchStats268.retainedAfter()>0)line(a,summary,tr(a,"保存中の期間のみを集計","Includes retained records only","僅統計保留中的記錄"),12);String delta=r.prior>0?String.format(Locale.getDefault(),"%+.1f%%",(r.ms/(double)r.prior-1)*100):na(a);
            pair(a,summary,tr(a,"再生回数","Plays","播放次數"),plays(a,r.sessions.size()),tr(a,"ユニークコンテンツ","Unique titles","不重複內容"),String.valueOf(r.watched.size()),1);
            pair(a,summary,tr(a,"平均再生時間","Per play","平均播放時間"),duration(a,r.ms/r.sessions.size()),tr(a,"視聴日あたり","Per active day","每個觀看日"),duration(a,r.ms/r.days),3);
            pair(a,summary,tr(a,"視聴日数","Active days","觀看天數"),r.days+days,tr(a,"連続視聴日数","Current streak","連續觀看天數"),r.streak+days,0);
            pair(a,summary,tr(a,"最長連続日数","Longest streak","最長連續天數"),r.longest+days,tr(a,"最多視聴日","Peak day","觀看最多日"),r.peak,2);
            pair(a,summary,tr(a,"再視聴率","Repeat plays","重看率"),percent(r.rewatches,r.sessions.size()),tr(a,"前期間比","Prior period","較前期"),delta,4);
            chart(a,p,body,tr(a,"最近7日間","Last 7 days","最近 7 天"),r.axis(0,Math.max(r.from,r.to-6),r.to,false),false);
        }else if(section==1){
            String[] sel={tr(a,"日","Day","日"),tr(a,"週","Week","週"),tr(a,"月","Month","月"),tr(a,"年","Year","年"),tr(a,"累積","Cumulative","累計")};
            LinearLayout choose=new LinearLayout(a);body.addView(choose);NgWidgets269.segments(choose,sel,p.trend,i->{p.trend=i;p.pager.reload(false);});
            chart(a,p,body,tr(a,"視聴時間の推移","Watch time over time","觀看時間趨勢")+" · "+sel[p.trend],r.axis(p.trend==4?0:p.trend,r.from,r.to,p.trend==4),false);
            Map<String,Long> week=new LinkedHashMap<>(),hours=new LinkedHashMap<>();for(int d=0;d<7;d++){long m=0;for(int h=0;h<24;h++)m+=r.heat[d][h];week.put(weekday(a,d),m==0?null:m);}
            for(int h=0;h<24;h++){long m=0;for(int d=0;d<7;d++)m+=r.heat[d][h];hours.put(String.format(Locale.getDefault(),"%02d:00",h),m==0?null:m);}
            chart(a,p,body,tr(a,"曜日別","By weekday","各星期"),week,false);chart(a,p,body,tr(a,"時間帯別","By hour","各時段"),hours,false);
            heat(a,p,body,r,false);heat(a,p,body,r,true);
        }else if(section==2){
            dim(a,p,body,tr(a,"コンテンツの種類","Content type","內容類型"),r.type,0,r,u);
            dim(a,p,body,tr(a,"ジャンル","Genres","類型"),r.genre,1,r,u);
            dim(a,p,body,tr(a,"動画の長さ","Video length","影片長度"),r.length,2,r,u);
            dim(a,p,body,tr(a,"新規/再視聴","First / repeat viewing","首次/重看"),r.firstRepeat,3,r,u);
            dim(a,p,body,tr(a,"投稿者/配信者","Creators","創作者/直播主"),r.creator,4,r,u);
            dim(a,p,body,tr(a,"チャンネル","Channels","頻道"),r.channel,5,r,u);
        }else if(section==3){
            dim(a,p,body,tr(a,"再生モード","Playback modes","播放模式"),r.mode,6,r,u);
            dim(a,p,body,tr(a,"再生速度","Playback speed","播放速度"),r.speed,7,r,u);
            dim(a,p,body,tr(a,"画質","Video quality","畫質"),r.quality,8,r,u);
            dim(a,p,body,tr(a,"キャッシュ/オンライン","Playback source","播放來源"),r.source,9,r,u);
            LinearLayout analysis=card(a,body,tr(a,"実視聴区間","Observed playback","實際播放區段"));
            pair(a,analysis,tr(a,"視聴完了率","Watched coverage","觀看涵蓋率"),r.eligible>0?percent(r.covered,r.eligible):na(a),tr(a,"最長連続再生","Longest continuous run","最長連續播放"),r.maxRun>0?duration(a,r.maxRun):na(a),2);
            line(a,analysis,tr(a,"総尺と実視聴区間が判明した動画のみ","Only videos with measured coverage and known length","僅計入已知片長及實際觀看區段的影片"),12);pair(a,analysis,tr(a,"平均セッション長","Average session","平均工作階段"),duration(a,r.ms/r.sessions.size()),tr(a,"最長セッション","Longest session","最長工作階段"),duration(a,r.maxSession),0);
            histogram(a,p,body,tr(a,"セッション長の分布","Session duration","工作階段長度分布"),r.sessionHist);
            histogram(a,p,body,tr(a,"連続再生時間の分布","Uninterrupted playback duration","連續播放時間分布"),r.runHist);
            Map<String,Long> speedDays=new LinkedHashMap<>();for(String d:r.speedTime.keySet())speedDays.put(d,r.speedWeighted.get(d)/r.speedTime.get(d));
            measuredChart(a,p,body,tr(a,"速度利用傾向","Average speed over time","平均速度趨勢"),speedDays,2);
        }else{
            String[] labels={tr(a,"視聴時間","Watch time","觀看時間"),tr(a,"再生回数","Plays","播放次數"),tr(a,"繰り返し視聴","Rewatches","重看"),tr(a,"投稿者/配信者","Creators","創作者/直播主"),tr(a,"チャンネル","Channels","頻道"),tr(a,"ジャンル","Genres","類型")};
            LinearLayout choices=new LinearLayout(a);body.addView(choices);NgWidgets269.chips(choices,labels,p.rank,i->{p.rank=i;p.pager.reload(false);});
            Map<String,Long> values=p.rank==0?r.watched:p.rank==1?r.counts:p.rank==2?r.repeat:p.rank==3?r.creator:p.rank==4?r.channel:r.genre;
            ranking(a,p,body,labels[p.rank],values,r,p.rank,u);
        }
        NgWidgets269.space(body,12);
    }
    static String weekday(Activity a,int i){return java.time.DayOfWeek.of(i+1).getDisplayName(java.time.format.TextStyle.SHORT,Locale.getDefault());}
    static String bin(Activity a,String k){String[] bins={"<1","1–5","5–15","15–30","30–60","60+"};return bins[bound(Integer.parseInt(k),5)]+tr(a,"分"," min"," 分");}
    static void dim(Activity a,Page p,LinearLayout body,String title,Map<String,Long> raw,int kind,WatchStatsReport270 r,String unknown){
        Map<String,Long> out=new LinkedHashMap<>();int n=0;long other=0;
        for(String k:WatchStatsReport270.sorted(raw)){String label=k;
            if(WatchStatsReport270.UNKNOWN.equals(k))label=unknown;
            else {switch(kind){
                case 0:label=k.equals("live")?tr(a,"ニコ生","Live","直播"):tr(a,"動画","Video","影片");break;
                case 2:label=k.equals("live")?tr(a,"ニコ生/対象外","Live / not applicable","直播/不適用"):bin(a,k);break;
                case 3:label=k.equals("first")?tr(a,"初回","First recorded play","首次觀看"):tr(a,"再視聴","Repeat viewing","重看");break;
                case 4:label=r.creatorNames.getOrDefault(k,k.substring(k.indexOf(':')+1));break;
                case 5:label=r.channelNames.getOrDefault(k,k.substring(k.indexOf(':')+1));break;
                case 6:label=mode(a,k);break;case 7:label=String.format(Locale.getDefault(),"%s×",new java.math.BigDecimal(k).movePointLeft(3).stripTrailingZeros().toPlainString());break;
                case 8:label=k+"p";break;case 9:label=k.equals("cache")?tr(a,"キャッシュ","Cache","快取"):k.equals("online")?tr(a,"オンライン","Online","線上"):unknown;break;}
            }
            if(n++>4&&!WatchStatsReport270.UNKNOWN.equals(k)){other+=raw.get(k);continue;}
            if(out.containsKey(label))label=label+" · "+k.substring(k.indexOf(':')+1);
            out.put(label,raw.get(k));}
        if(other>0)out.put(tr(a,"その他","Other","其他"),other);chart(a,p,body,title,out,true);
    }
    static void histogram(Activity a,Page p,LinearLayout root,String title,Map<String,Long> data){Map<String,Long> m=new LinkedHashMap<>();if(!data.isEmpty())for(int k=0;k<6;k++)m.put(bin(a,String.valueOf(k)),data.getOrDefault(String.valueOf(k),0L));measuredChart(a,p,root,title,m,1);}
    static void measuredChart(Activity a,Page page,LinearLayout root,String title,Map<String,Long> m,int metric){
        LinearLayout box=card(a,root,title);if(m.isEmpty()){line(a,box,na(a),14);return;}
        if(m.size()>120){Map<String,Long> limited=new LinkedHashMap<>();int n=0;for(String k:m.keySet())if(++n>m.size()-120)limited.put(k,m.get(k));m=limited;line(a,box,tr(a,"直近120観測日","Latest 120 observed days","最近 120 個觀測日"),12);}
        Chart c=new Chart(a,m,page.history.put(title,m),false);c.metric=metric;c.syncTicks();c.page=page;c.key=title;box.addView(c,new LinearLayout.LayoutParams(-1,dp(a,148)));c.detail=line(a,box,"",13);int pos=Arrays.asList(c.labels).indexOf(page.selected.get(title));c.select(pos>=0?pos:c.peak);
    }
    static void heat(Activity a,Page p,LinearLayout root,WatchStatsReport270 r,boolean calendar){
        String title=calendar?tr(a,"視聴日カレンダー","Viewing calendar","觀看日曆"):tr(a,"曜日×時間帯","Weekday × hour","星期 × 時段");
        LinearLayout box=card(a,root,title);LinearLayout bar=new LinearLayout(a);box.addView(bar);
        TextView detail=NgWidgets269.compactLabel(a,"",13);Heat grid=new Heat(a,p,r,calendar,title,detail);
        if(calendar){long earliest=r.from==Long.MIN_VALUE?r.daily.keySet().iterator().next():r.from;long min=WatchStatsReport270.bucket(earliest,2),max=WatchStatsReport270.bucket(r.to,2);
            if(p.month<min||p.month>max)p.month=max;Button prev=NgWidgets269.icon(a,"‹",tr(a,"前月","Previous month","上個月")),next=NgWidgets269.icon(a,"›",tr(a,"翌月","Next month","下個月"));
            TextView m=NgWidgets269.compactLabel(a,"",15);m.setGravity(Gravity.CENTER);bar.addView(prev,dp(a,48),dp(a,48));bar.addView(m,new LinearLayout.LayoutParams(0,-2,1));bar.addView(next,dp(a,48),dp(a,48));
            Runnable show=()->{m.setText(WatchStatsReport270.iso(p.month).substring(0,7));prev.setEnabled(p.month>min);next.setEnabled(p.month<max);grid.bind();};
            prev.setOnClickListener(v->{p.month=java.time.LocalDate.ofEpochDay(p.month).minusMonths(1).toEpochDay();show.run();});next.setOnClickListener(v->{p.month=java.time.LocalDate.ofEpochDay(p.month).plusMonths(1).toEpochDay();show.run();});show.run();
        }else grid.bind();
        box.addView(grid,new LinearLayout.LayoutParams(-1,dp(a,calendar?178:166)));box.addView(detail,-1,-2);
    }
    static final class Heat extends View{
        final Activity a;final Page page;final WatchStatsReport270 r;final boolean calendar;final String title;final TextView detail;final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
        int n,cols,rows,selected;float left,top,cw,ch;long[] values;String[] names;long max;int fore,base,accent;
        Heat(Activity a,Page p,WatchStatsReport270 r,boolean c,String t,TextView d){super(a);this.a=a;page=p;this.r=r;calendar=c;title=t;detail=d;setClickable(true);setFocusable(true);setOnClickListener(v->{int i=selected;do{i=(i+1)%n;}while(names[i]==null&&i!=selected);choose(i,true);});}
        String key(){return title+(calendar?page.month:"");}
        void choose(int i,boolean announce){if(i<0||i>=n||names[i]==null)return;selected=i;page.selected.put(key(),names[i]);String text=names[i]+" · "+(values[i]<0?tr(a,"記録なし","No record","無記錄"):duration(a,values[i]));detail.setText(text);setContentDescription(title+" · "+text);if(announce)announceForAccessibility(text);invalidate();}
        void bind(){cols=calendar?7:24;rows=calendar?6:7;n=cols*rows;values=new long[n];Arrays.fill(values,-1);names=new String[n];max=0;int best=-1;
            for(int i=0;i<n;i++){long v;if(calendar){long d=page.month+i-WatchStatsReport270.dow(page.month);if(d<page.month||d>r.to||d<r.from||WatchStatsReport270.bucket(d,2)!=page.month)continue;names[i]=WatchStatsReport270.iso(d);v=r.daily.getOrDefault(d,-1L);}
                else{int day=i/24,h=i%24;names[i]=weekday(a,day)+" "+String.format(Locale.getDefault(),"%02d:00",h);v=r.heat[day][h];if(v==0)v=-1;}
                values[i]=v;if(best<0||v>max)best=i;max=Math.max(max,v);
            }
            fore=PanelUi.ink(a);base=NgWidgets269.blend(UiDialogs.surface(a),fore,.09f);accent=color(a,0);
            int ix=Arrays.asList(names).indexOf(page.selected.get(key()));if(ix<0||names[ix]==null)ix=best;if(ix>=0)choose(ix,false);
        }
        protected void onDraw(Canvas c){super.onDraw(c);float d=getResources().getDisplayMetrics().density;float f=getResources().getDisplayMetrics().scaledDensity;
            top=18*d;left=calendar?0:Math.min(getWidth()*.18f,36*f);cw=(getWidth()-left)/cols;ch=(getHeight()-top)/rows;
            ink.setTextAlign(Paint.Align.CENTER);ink.setTextSize(Math.min((calendar?12:10)*f,(calendar?cw*.75f:cw*1.2f)));ink.setColor(fore);
            for(int i=0;i<cols;i++){if(calendar||i%4==0)c.drawText(calendar?weekday(a,i):String.valueOf(i),left+(i+.5f)*cw,top-3*d,ink);}
            for(int i=0;i<n;i++){float x=left+(i%cols)*cw,y=top+(i/cols)*ch;if(!calendar&&i%cols==0){ink.setColor(fore);c.drawText(weekday(a,i/cols),left*.48f,y+ch*.65f,ink);}if(names[i]==null)continue;
                ink.setColor(values[i]<0?base:NgWidgets269.blend(base,accent,(float)(.23+.77*Math.sqrt(values[i]/(double)Math.max(max,1)))));
                float inset=Math.min(1.3f*d,cw*.1f);c.drawRoundRect(x+inset,y+inset,x+cw-inset,y+ch-inset,2*d,2*d,ink);
                if(calendar){int cell=ink.getColor();ink.setColor(relativeL(cell)>.38?Color.BLACK:Color.WHITE);c.drawText(String.valueOf(Integer.parseInt(names[i].substring(8))),x+cw/2,y+ch*.66f,ink);}
                if(selected==i){ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(2*d);ink.setColor(fore);c.drawRoundRect(x+2*d,y+2*d,x+cw-2*d,y+ch-2*d,2*d,2*d,ink);ink.setStyle(Paint.Style.FILL);}
            }}
        public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()!=MotionEvent.ACTION_UP)return super.onTouchEvent(e);setPressed(false);
            if(cw>0&&ch>0&&e.getX()>=left&&e.getY()>=top){int col=(int)((e.getX()-left)/cw),row=(int)((e.getY()-top)/ch);if(col<cols&&row<rows)choose(row*cols+col,true);}sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED);return true;}
    }
    static double relativeL(int c){return .2126*Math.pow(Color.red(c)/255d,2.2)+.7152*Math.pow(Color.green(c)/255d,2.2)+.0722*Math.pow(Color.blue(c)/255d,2.2);}
    static void ranking(Activity a,Page p,LinearLayout root,String title,Map<String,Long> data,WatchStatsReport270 r,int kind,String unk){
        LinearLayout box=card(a,root,title);if(data.isEmpty()){line(a,box,tr(a,"該当する記録はありません","No matching records","沒有符合的記錄"),14);return;}
        boolean counts=kind==1||kind==2;long total=counts?(kind==2?r.rewatches:r.sessions.size()):r.ms;int idx=0;
        for(String key:WatchStatsReport270.sorted(data)){if(idx>=30)break;int pos=++idx;boolean video=kind<3;
            String label=key.equals(WatchStatsReport270.UNKNOWN)?unk:video?r.titles.getOrDefault(key,key):kind==3?r.creatorNames.getOrDefault(key,key.substring(key.indexOf(':')+1)):kind==4?r.channelNames.getOrDefault(key,key.substring(key.indexOf(':')+1)):key;
            LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(a,4),dp(a,6),dp(a,4),dp(a,6));row.setMinimumHeight(dp(a,52));box.addView(row,-1,-2);
            int tint=color(a,(pos-1)%5);TextView rank=NgWidgets269.compactLabel(a,String.valueOf(pos),16);rank.setTextColor(tint);rank.setMinWidth(dp(a,26));row.addView(rank);
            ImageView image=new ImageView(a);image.setVisibility(View.GONE);image.setScaleType(ImageView.ScaleType.CENTER_CROP);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(a,video?58:36),dp(a,36));lp.setMarginEnd(dp(a,6));row.addView(image,lp);
            LinearLayout body=PanelUi.column(a);row.addView(body,new LinearLayout.LayoutParams(0,-2,1));TextView name=line(a,body,label,15);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            long v=data.get(key);String unit=counts?plays(a,(int)v):duration(a,v);String owner=video?r.owners.get(key):null;
            TextView sub=line(a,body,(owner==null?"":owner+" · ")+unit+" · "+percent(v,total),12);VideoRows191.metadata(sub,tint);progress(a,body,(float)(v/(double)Math.max(1,total)),tint);
            if(video||kind==3)cached(a,image,name,video?key:null,video?r.thumbs.get(key):r.avatars.get(key));
            if(video&&key.matches("(sm|nm|so)[0-9]+"))row.setOnClickListener(x->a.startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.nicovideo.jp/watch/"+key)).setClassName(a,"com.sauzask.nicoid.NicoidVideoInfoActivity")));
            else if(video&&key.matches("lv[0-9]+"))row.setOnClickListener(x->LiveLinkEntry268.fromInput(a,key));
            else if(kind==3&&key.matches("id:[0-9]+"))row.setOnClickListener(x->VideoDetails.open(a,"https://www.nicovideo.jp/user/"+key.substring(3)));
            else if(kind==4&&key.matches("id:(ch)?[0-9]+"))row.setOnClickListener(x->{try{ChannelPage.launch(a,new org.json.JSONObject().put("id","ch"+key.substring(3).replaceFirst("^ch","")).put("name",label));}catch(org.json.JSONException ignored){}});
            if(row.hasOnClickListeners()){row.setFocusable(true);PressFeedback.apply(row);}
            Integer old=p.positions.put(title+"|"+key,pos);if(old!=null&&old!=pos){row.post(()->{if(ExpressiveMotion264.startEnabled(row)){row.setTranslationY(dp(a,12)*Integer.signum(old-pos));row.animate().translationY(0).setDuration(230).setInterpolator(ExpressiveMotion264.fastSpatial()).start();}});}
        }if(data.size()>30)line(a,box,tr(a,"上位30件を表示","Top 30 shown","顯示前 30 名"),12);
    }
    private static String mode(Activity a,String v){switch(v){case "FULL_SCREEN":return tr(a,"全画面","Full screen","全螢幕");case "POPUP":return tr(a,"ポップアップ","Popup","彈出視窗");case "MINI":return tr(a,"ミニプレイヤー","Mini player","迷你播放器");case "BACKGROUND":return tr(a,"バックグラウンド","Background","背景");case "CAST":return "Cast";default:return tr(a,"通常","Normal","一般");}}
    private static int dp(Context a,int n){return NgWidgets269.dp(a,n);}
    private static String plays(Activity a,int n){return n+tr(a,"回",n==1?" play":" plays"," 次");}
    private static String percent(long n,long total){return String.format(Locale.getDefault(),"%.1f%%",100d*n/Math.max(1,total));}
    private static int color(Activity a,int i){
        boolean dark=Color.green(UiDialogs.surface(a))<130;
        int[] palette=dark?new int[]{0xff68d9c3,0xff91caff,0xffffcf74,0xffacdca1,0xffffa86e,0xffb4cbd5}
            :new int[]{0xff006957,0xff155a96,0xff825400,0xff39682c,0xff994216,0xff415c6b};
        int accent=UiDialogs.accent(a);
        float[] hsv=new float[3];Color.colorToHSV(accent,hsv);
        if(i==0&&(!dark||hsv[0]<245||hsv[0]>350)&&Math.abs(Color.green(accent)-Color.green(UiDialogs.surface(a)))>85)return accent;
        return palette[i%palette.length];
    }
    private static LinearLayout surface(Activity a,int ink,float tint,int inset){
        LinearLayout v=PanelUi.column(a);int pad=dp(a,inset);v.setPadding(pad,pad,pad,pad);
        int base=UiDialogs.surface(a);
        v.setBackground(PanelUi.round(a,NgWidgets269.blend(base,ink,tint),inset+5));return v;
    }
    private static TextView line(Activity a,LinearLayout parent,String text,int size){
        TextView t=NgWidgets269.compactLabel(a,text,size);t.setLineSpacing(dp(a,1),1);parent.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;
    }
    private static LinearLayout card(Activity a,LinearLayout parent,String title){
        NgWidgets269.space(parent,12);LinearLayout box=surface(a,color(a,1),.085f,12);
        parent.addView(box,new LinearLayout.LayoutParams(-1,-2));TextView heading=line(a,box,title,16);
        heading.setTypeface(Typeface.DEFAULT_BOLD);heading.setTextColor(color(a,0));NgWidgets269.space(box,10);return box;
    }
    private static TextView tile(Activity a,LinearLayout parent,String name,String value,int i,boolean hero){
        int tint=color(a,i);LinearLayout tile=surface(a,tint,hero?.29f:.18f,12);
        boolean horizontal=parent.getOrientation()==LinearLayout.HORIZONTAL;
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(horizontal?0:-1,-2,horizontal?1:0);
        if(horizontal&&parent.getChildCount()>0)lp.setMarginStart(dp(a,8));if(!horizontal)lp.bottomMargin=dp(a,8);
        parent.addView(tile,lp);TextView heading=line(a,tile,name,12);heading.setAlpha(.86f);if(hero){Badge icon=new Badge(tint,dp(a,16));icon.setBounds(0,0,dp(a,16),dp(a,16));heading.setCompoundDrawablesRelative(icon,null,null,null);heading.setCompoundDrawablePadding(dp(a,5));}NgWidgets269.space(tile,5);
        TextView t=line(a,tile,value,hero?28:19);t.setTextColor(tint);t.setTypeface(Typeface.DEFAULT_BOLD);return t;
    }
    static final class Badge extends android.graphics.drawable.Drawable{
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final int size;
        Badge(int c,int s){size=s;p.setColor(c);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,s/9f));p.setStrokeCap(Paint.Cap.ROUND);}
        public void draw(Canvas c){float h=size/2f;c.drawCircle(h,h,h*.8f,p);c.drawLine(h,h,h,h*.48f,p);c.drawLine(h,h,h*1.38f,h*1.18f,p);}
        public void setAlpha(int a){p.setAlpha(a);}public void setColorFilter(ColorFilter f){p.setColorFilter(f);}public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
    }
    static final class Pair extends LinearLayout{
        Pair(Activity a){super(a);setBaselineAligned(false);}
        protected void onMeasure(int ws,int hs){
            int n=MeasureSpec.getSize(ws);boolean stack=n<dp(getContext(),258)*getResources().getConfiguration().fontScale;
            int orientation=stack?VERTICAL:HORIZONTAL;
            if(getOrientation()!=orientation){setOrientation(orientation);
                for(int i=0;i<getChildCount();i++){LayoutParams l=(LayoutParams)getChildAt(i).getLayoutParams();
                    l.width=stack?-1:0;l.weight=stack?0:1;l.setMarginStart(i==1&&!stack?dp(getContext(),8):0);l.topMargin=i==1&&stack?dp(getContext(),8):0;}}
            super.onMeasure(ws,hs);
        }
    }
    private static void pair(Activity a,LinearLayout root,String one,String v1,String two,String v2,int i){
        Pair row=new Pair(a);root.addView(row,new LinearLayout.LayoutParams(-1,-2));
        tile(a,row,one,v1,i,false);tile(a,row,two,v2,i+1,false);NgWidgets269.space(root,8);
    }
    private static void countUp(Activity a,TextView t,long before,long now){
        if(before<0||before==now)return;
        t.post(()->{if(!ExpressiveMotion264.startEnabled(t))return;
            ValueAnimator anim=ValueAnimator.ofFloat(0,1);anim.setDuration(320);anim.setInterpolator(ExpressiveMotion264.effects());
            anim.addUpdateListener(v->{if(!t.isShown()){v.cancel();t.setText(duration(a,now));return;}
                t.setText(duration(a,before+Math.round((now-before)*(double)(Float)v.getAnimatedValue())));});anim.start();});
    }
    private static void chart(Activity a,Page page,LinearLayout root,String title,Map<String,Long> data,boolean donut){
        LinearLayout box=card(a,root,title);
        if(data.isEmpty()){line(a,box,tr(a,"記録なし","No records","無紀錄"),13);return;}
        Map<String,Long> old=page.history.put(title,data);
        Chart v=new Chart(a,data,old,donut);v.key=title;v.page=page;v.linear=!donut&&title.contains(" · ");box.addView(v,new LinearLayout.LayoutParams(-1,donut?-2:dp(a,150)));
        if(!donut){v.detail=line(a,box,"",13);int i=Arrays.asList(v.labels).indexOf(page.selected.get(title));v.select(i>=0?i:v.peak);return;}
        for(int i=0;i<v.labels.length;i++){
            final int n=i;LinearLayout row=surface(a,v.colors[i],.13f,9);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(a,5);box.addView(row,lp);
            row.setMinimumHeight(dp(a,48));row.setGravity(Gravity.CENTER_VERTICAL);
            TextView t=line(a,row,"●  "+v.labels[i]+"   "+duration(a,v.values[i])+"  ·  "+percent(v.values[i],v.total),14);
            t.setTextColor(v.colors[i]);row.setOnClickListener(x->v.select(n));v.legend.add(row);
        }int i=Arrays.asList(v.labels).indexOf(page.selected.get(title));if(i>=0)v.select(i);
    }
    static final class Chart extends View{
        final Activity a;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final long[] values,prior;
        final String[] labels,shortNames;final int[] colors;final boolean donut;
        final List<LinearLayout> legend=new ArrayList<>();final int ink,grid;
        final float d,sp;long total,previousTotal,max;final Path area=new Path();int peak,selected=-1;float progress=1,left,step;
        Page page;String key;int metric;boolean linear;boolean animate;TextView detail;ValueAnimator animator;String center,caption;final String[] ticks=new String[3];
        Chart(Activity a,Map<String,Long> data,Map<String,Long> old,boolean donut){
            super(a);this.a=a;this.donut=donut;this.animate=old==null||!old.equals(data);ink=PanelUi.ink(a);grid=NgWidgets269.blend(ink,UiDialogs.surface(a),.78f);
            d=getResources().getDisplayMetrics().density;sp=getResources().getDisplayMetrics().scaledDensity;
            int n=data.size();labels=new String[n];shortNames=new String[n];values=new long[n];prior=new long[n];colors=new int[n];
            int i=0;StringBuilder desc=new StringBuilder();
            for(Map.Entry<String,Long> e:data.entrySet()){
                String k=e.getKey();labels[i]=k;shortNames[i]=k.length()==10?k.substring(5):k;
                Long past=old==null?null:old.get(k);prior[i]=past==null?0:past;previousTotal+=prior[i];
                long v=e.getValue()==null?-1:e.getValue();values[i]=v;
                if(v>max){peak=i;max=v;}total+=Math.max(0,v);colors[i]=color(a,donut?i:0);
                desc.append(k).append(" ").append(v<0?"—":duration(a,v)).append("; ");i++;
            }
            max=Math.max(1,max);for(i=0;i<3;i++)ticks[i]=duration(a,max*i/2);
            center=duration(a,total);caption=tr(a,"合計","Total","總計");setContentDescription(desc);
            setClickable(true);setFocusable(true);setOnClickListener(v->select((selected+1)%values.length));
        }
        String value(long n){return metric==1?String.valueOf(n):metric==2?String.format(Locale.getDefault(),"%.2f×",n/1000d):duration(a,n);}
        void syncTicks(){for(int i=0;i<3;i++)ticks[i]=value(max*i/2);StringBuilder d=new StringBuilder();for(int i=0;i<labels.length;i++)d.append(labels[i]).append(" ").append(values[i]<0?"—":value(values[i])).append("; ");setContentDescription(d.toString());}
        protected void onMeasure(int ws,int hs){if(donut){int side=Math.min(MeasureSpec.getSize(ws),dp(a,360));super.onMeasure(ws,MeasureSpec.makeMeasureSpec(side,MeasureSpec.EXACTLY));}else super.onMeasure(ws,hs);}
        void select(int i){
            selected=donut&&selected==i?-1:i;
            if(page!=null&&key!=null){if(selected>=0)page.selected.put(key,labels[selected]);else page.selected.remove(key);}
            if(donut){center=selected<0?duration(a,total):percent(values[selected],total);caption=selected<0?tr(a,"合計","Total","總計"):labels[selected];
                for(int j=0;j<legend.size();j++){View row=legend.get(j);row.setSelected(j==selected);row.setAlpha(selected<0||j==selected?1:.78f);}}
            else detail.setText(labels[i]+"  ·  "+(values[i]<0?tr(a,"記録なし","No records","無紀錄"):value(values[i])));
            invalidate();
        }
        public boolean onTouchEvent(MotionEvent event){
            if(event.getActionMasked()!=MotionEvent.ACTION_UP)return super.onTouchEvent(event);
            setPressed(false);float x=event.getX(),y=event.getY();
            if(!donut&&step>0)select(Math.max(0,Math.min(values.length-1,(int)((x-left)/step))));
            if(donut){if(Math.hypot(x-getWidth()/2f,y-getHeight()/2f)<Math.min(getWidth(),getHeight())*.26f){if(selected>=0)select(selected);return true;}double angle=(Math.toDegrees(Math.atan2(y-getHeight()/2f,x-getWidth()/2f))+450)%360;
                for(int i=0;i<values.length;i++){angle-=360d*values[i]/total;if(angle<0){select(i);break;}}}
            sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED);return true;
        }
        protected void onAttachedToWindow(){super.onAttachedToWindow();post(()->{
            if(!animate||!ExpressiveMotion264.startEnabled(this))return;animate=false;
            animator=ValueAnimator.ofFloat(0,1);animator.setDuration(360);animator.setInterpolator(ExpressiveMotion264.effects());
            animator.addUpdateListener(v->{progress=(Float)v.getAnimatedValue();invalidate();});animator.start();});}
        protected void onVisibilityChanged(View v,int visibility){super.onVisibilityChanged(v,visibility);if(visibility!=VISIBLE&&animator!=null)animator.end();}
        protected void onDetachedFromWindow(){if(animator!=null)animator.cancel();progress=1;super.onDetachedFromWindow();}
        void centerText(Canvas c,String s,float size,float y,float available){
            p.setTextSize(size);float w=p.measureText(s);if(w>available)p.setTextSize(size*available/w);
            c.drawText(s,getWidth()/2f,y-(p.ascent()+p.descent())/2,p);
        }
        protected void onDraw(Canvas c){
            super.onDraw(c);float w=getWidth(),h=getHeight();if(w<=0)return;
            p.setTextAlign(Paint.Align.CENTER);p.setStyle(Paint.Style.FILL);
            if(donut){
                float r=Math.max(1,(Math.min(w,h)-Math.min(30*d,Math.min(w,h)*.16f)-4*d)/2f),cx=w/2,cy=h/2,start=-90;
                p.setStyle(Paint.Style.STROKE);
                double sum=previousTotal+(total-previousTotal)*(double)progress;
                for(int i=0;i<values.length;i++){
                    double amount=prior[i]+(values[i]-prior[i])*(double)progress;
                    float angle=(float)(360*amount/Math.max(1,sum))*(previousTotal==0?progress:1);
                    float gap=values.length==1?0:Math.min(2f,angle*.18f);p.setStrokeWidth(Math.min((selected==i?27:23)*d,Math.min(w,h)*.15f));p.setColor(colors[i]);
                    if(angle>=359.995f&&gap==0)c.drawCircle(cx,cy,r,p);else c.drawArc(cx-r,cy-r,cx+r,cy+r,start+gap/2,Math.max(0,angle-gap),false,p);start+=angle;
                }
                p.setStyle(Paint.Style.FILL);p.setColor(ink);float scale=Math.min(sp,Math.min(1.45f*d,r/42f));
                centerText(c,caption,12*scale,cy-13*scale,r*1.42f);
                p.setFakeBoldText(true);centerText(c,center,20*scale,cy+10*scale,r*1.45f);p.setFakeBoldText(false);return;
            }
            p.setTextSize(10*sp);left=0;for(String t:ticks)left=Math.max(left,p.measureText(t)+6*d);
            left=Math.min(left,w*.4f);step=(w-left)/values.length;float bottom=h-20*sp,top=10*sp;
            p.setStrokeWidth(d);p.setTextAlign(Paint.Align.RIGHT);
            for(int i=0;i<3;i++){float y=bottom-(bottom-top)*i/2;p.setColor(grid);c.drawLine(left,y,w,y,p);p.setColor(ink);
                p.setTextSize(10*sp);if(p.measureText(ticks[i])>left-4*d)p.setTextSize(10*sp*(left-4*d)/p.measureText(ticks[i]));c.drawText(ticks[i],left-4*d,y-p.ascent()/3,p);}
            p.setTextSize(10*sp);p.setTextAlign(Paint.Align.CENTER);float bound=left,bar=Math.min(step*.65f,18*d);
            float previousX=Float.NaN,previousY=0;for(int i=0;i<values.length;i++){
                float x=left+(i+.5f)*step;double amt=prior[i]+(Math.max(0,values[i])-prior[i])*(double)progress;
                if(amt>0){p.setColor(colors[i]);p.setAlpha(i==selected?255:172);float y=(float)(bottom-(bottom-top)*Math.min(1,amt/max));
                    if(linear){if(!Float.isNaN(previousX)){p.setAlpha(40);area.reset();area.moveTo(previousX,bottom);area.lineTo(previousX,previousY);area.lineTo(x,y);area.lineTo(x,bottom);area.close();c.drawPath(area,p);p.setAlpha(230);p.setStrokeWidth(2*d);c.drawLine(previousX,previousY,x,y,p);}c.drawCircle(x,y,2.5f*d,p);previousX=x;previousY=y;}else c.drawRoundRect(x-bar/2,y,x+bar/2,bottom,2*d,2*d,p);}
                if(values[i]<0)previousX=Float.NaN;float half=p.measureText(shortNames[i])/2;float tx=Math.max(left+half,Math.min(w-half,x));
                if(tx-half>=bound&&tx+half<=w){p.setColor(ink);c.drawText(shortNames[i],tx,h-4*d,p);bound=tx+half+8*d;}
            }
        }
    }
    private static void progress(Activity a,LinearLayout root,float part,int tint){
        NgWidgets269.space(root,6);ProgressBar b=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
        b.setMax(1000);b.setProgress(Math.round(1000*part));b.setProgressTintList(android.content.res.ColorStateList.valueOf(tint));
        root.addView(b,new LinearLayout.LayoutParams(-1,dp(a,6)));
    }
    private static final java.util.concurrent.ExecutorService LOOKUP=java.util.concurrent.Executors.newSingleThreadExecutor();
    private static void cached(Activity a,ImageView view,TextView name,String id,String url){
        if(url==null&&id==null)return;
        java.lang.ref.WeakReference<TextView> label=new java.lang.ref.WeakReference<>(name);
        java.lang.ref.WeakReference<ImageView> image=new java.lang.ref.WeakReference<>(view);
        Context app=a.getApplicationContext();android.os.Handler main=new android.os.Handler(android.os.Looper.getMainLooper());
        LOOKUP.execute(()->{
            if(label.get()==null)return;String link=url;Bundle b=null;
            if(id!=null&&id.matches("(sm|nm|so|lv)[0-9]+"))try{b=CachedPlayback.metadata(app,id);}catch(Exception ignored){}
            String text=b==null?null:b.getString("title");
            if(link==null&&b!=null)link=b.getString("thumbnailUrl");
            Bitmap bitmap=null;
            if(link!=null&&!link.isEmpty())try{
                byte[] bytes=ShortImages.cacheForCleanup(app).get(link);
                if(bytes!=null){BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
                    BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);o.inSampleSize=1;
                    while(Math.max(o.outHeight,o.outWidth)/o.inSampleSize>384)o.inSampleSize*=2;
                    o.inJustDecodeBounds=false;bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);}
            }catch(Exception ignored){}
            final Bitmap result=bitmap;
            main.post(()->{TextView t=label.get();ImageView v=image.get();if(t==null||v==null||!t.isAttachedToWindow())return;
                if(id!=null&&id.contentEquals(t.getText())&&text!=null&&!text.isEmpty())t.setText(text);
                if(result!=null){v.setImageBitmap(result);v.setVisibility(View.VISIBLE);}});
        });
    }
}
