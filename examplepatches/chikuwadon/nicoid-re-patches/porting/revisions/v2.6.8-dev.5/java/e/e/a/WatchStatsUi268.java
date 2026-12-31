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
    static View page(Activity a){
        Page root=new Page(a);root.setOrientation(LinearLayout.VERTICAL);root.setLayoutParams(new LinearLayout.LayoutParams(-1,-1));root.setPadding(dp(a,12),dp(a,4),dp(a,12),0);
        LinearLayout toolbar=new LinearLayout(a);toolbar.setGravity(Gravity.CENTER_VERTICAL);Button period=LocalNgUi268.button(a,"");toolbar.addView(period,new LinearLayout.LayoutParams(-2,-2));toolbar.addView(new View(a),new LinearLayout.LayoutParams(0,1,1));Button menu=NgWidgets269.icon(a,"⋮",tr(a,"その他","More","更多"));LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(LocalNgUi268.dp(a,48),LocalNgUi268.dp(a,48));mp.setMarginStart(LocalNgUi268.dp(a,8));toolbar.addView(menu,mp);root.addView(toolbar);
        period.setMaxLines(2);period.setMaxWidth(Math.max(dp(a,96),a.getResources().getDisplayMetrics().widthPixels-dp(a,100)));String[] options={tr(a,"今日","Today","今天"),tr(a,"今週","This week","本週"),tr(a,"今月","This month","本月"),tr(a,"今年","This year","今年"),tr(a,"全期間","All time","所有期間"),tr(a,"期間指定","Custom range","自訂期間")};
        final int[] selected={Math.max(0,Math.min(5,LocalNgStore268.prefs(a).getInt("nicoid_stats_period_269",4)))},section={0};
        LinearLayout custom=new LinearLayout(a);Button from=LocalNgUi268.button(a,tr(a,"開始日","Start date","開始日期")),to=LocalNgUi268.button(a,tr(a,"終了日","End date","結束日期"));NgWidgets269.group(custom,from,to);root.addView(custom);custom.setVisibility(View.GONE);
        LinearLayout tabs=new LinearLayout(a);root.addView(tabs);
        final String[] range={LocalNgStore268.prefs(a).getString("nicoid_stats_start_269","0000-01-01"),LocalNgStore268.prefs(a).getString("nicoid_stats_end_269",day(Calendar.getInstance()))};ScrollView scroll=new ScrollView(a);LinearLayout content=PanelUi.column(a);scroll.setFillViewport(true);scroll.addView(content,new FrameLayout.LayoutParams(-1,-2));root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        Runnable update=()->{int choice=selected[0];period.setText(options[choice]+"  ▾");LocalNgStore268.prefs(a).edit().putInt("nicoid_stats_period_269",choice).apply();custom.setVisibility(choice==5?View.VISIBLE:View.GONE);Calendar c=Calendar.getInstance();String end=day(c),start="0000-01-01";if(choice==0)start=end;else if(choice==1){c.set(Calendar.DAY_OF_WEEK,c.getFirstDayOfWeek());start=day(c);}else if(choice==2){c.set(Calendar.DAY_OF_MONTH,1);start=day(c);}else if(choice==3){c.set(Calendar.DAY_OF_YEAR,1);start=day(c);}else if(choice==5){start=range[0];end=range[1];}render(a,root,content,start,end,section[0]);};
        period.setOnClickListener(v->NgWidgets269.menu(period,options,i->{selected[0]=i;update.run();NgWidgets269.motion(content);}));
        String[] sections={tr(a,"概要","Overview","總覽"),tr(a,"傾向","Trends","趨勢"),tr(a,"ランキング","Ranking","排行榜")};
        java.util.function.IntConsumer change=new java.util.function.IntConsumer(){public void accept(int i){section[0]=i;NgWidgets269.tabs(tabs,sections,i,this);scroll.scrollTo(0,0);update.run();NgWidgets269.motion(content);}};NgWidgets269.tabs(tabs,sections,0,change);
        if(!range[0].startsWith("0000"))from.setText(range[0]);to.setText(range[1]);from.setOnClickListener(v->pick(a,from,range,0,update));to.setOnClickListener(v->pick(a,to,range,1,update));
        menu.setOnClickListener(v->{boolean on=LocalNgStore268.prefs(a).getBoolean(WatchStats268.ENABLED,true);String[] actions={on?tr(a,"視聴統計の記録を停止","Stop recording","停止記錄"):tr(a,"視聴統計の記録を開始","Start recording","開始記錄"),tr(a,"エクスポート","Export","匯出"),tr(a,"統計を削除","Delete statistics","刪除統計")};NgWidgets269.menu(menu,actions,i->{if(i==0){WatchStats268.enable(a,!on);update.run();}else if(i==1){WatchStats268.entries(a);String data=LocalNgStore268.prefs(a).getString(WatchStats268.KEY,WatchStats268.EMPTY);a.startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("application/json").putExtra(Intent.EXTRA_TEXT,data),actions[1]));}else UiDialogs.show(UiDialogs.builder(a).setTitle(actions[2]).setMessage(tr(a,"記録済みの視聴統計をすべて削除しますか","Delete all recorded viewing statistics?","刪除所有已記錄的觀看統計？")).setNegativeButton(tr(a,"キャンセル","Cancel","取消"),null).setPositiveButton(tr(a,"削除","Delete","刪除"),(d,w)->{WatchStats268.clear(a);update.run();}).create());});});
        NgWidgets269.playerInsets(root,scroll);root.update=update;update.run();scroll.setId(0x17680002);return root;
    }
    static final class Page extends LinearLayout {Runnable update;String lastKey;
        long lastTotal=-1;final Map<String,Map<String,Long>> history=new HashMap<>();
        final Map<String,Integer> positions=new HashMap<>();
        Page(Activity a){super(a);}void refresh(){if(update!=null)update.run();}protected void onVisibilityChanged(View v,int visibility){super.onVisibilityChanged(v,visibility);if(v==this&&visibility==View.VISIBLE)refresh();}}
    private static void pick(Activity a,Button b,String[] range,int index,Runnable update){Calendar c=Calendar.getInstance();try{java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.ROOT);if(!range[index].startsWith("0000"))c.setTime(fmt.parse(range[index]));}catch(Exception ignored){}new DatePickerDialog(a,(v,y,m,d)->{range[index]=String.format(Locale.ROOT,"%04d-%02d-%02d",y,m+1,d);b.setText(range[index]);LocalNgStore268.prefs(a).edit().putString(index==0?"nicoid_stats_start_269":"nicoid_stats_end_269",range[index]).apply();update.run();},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();}
    private static String day(Calendar c){return String.format(Locale.ROOT,"%04d-%02d-%02d",c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH));}
    private static String duration(Activity a,long ms){long seconds=ms/1000;if(ms>0&&seconds==0)return tr(a,"1秒未満","< 1 s","少於 1 秒");if(seconds<60)return seconds+tr(a,"秒"," s"," 秒");long minutes=seconds/60;if(minutes<60)return minutes+tr(a,"分 "," m "," 分 ")+seconds%60+tr(a,"秒"," s"," 秒");return minutes/60+tr(a,"時間 "," h "," 小時 ")+minutes%60+tr(a,"分"," m"," 分");}
    private static void add(Map<String,Long> map,String key,long value){map.put(key,(map.get(key)==null?0L:map.get(key))+value);}
    private static void render(Activity a,Page page,LinearLayout root,String from,String to,int section){
        long ms=0;Set<String> sessions=new HashSet<>(),videos=new HashSet<>();Map<String,Long> daily=new TreeMap<>(),monthly=new TreeMap<>(),hourly=new LinkedHashMap<>(),weekdays=new LinkedHashMap<>(),modes=new TreeMap<>(),types=new TreeMap<>(),creators=new HashMap<>(),genres=new HashMap<>(),repeats=new HashMap<>();Map<String,Set<String>> byVideo=new HashMap<>();Map<String,String> titles=new HashMap<>(),owners=new HashMap<>(),thumbs=new HashMap<>(),avatars=new HashMap<>();Map<String,Long> watched=new HashMap<>();
        for(int i=0;i<24;i++)hourly.put(String.format(Locale.ROOT,"%02d:00",i),null);
        Calendar weekday=Calendar.getInstance();weekday.set(Calendar.DAY_OF_WEEK,weekday.getFirstDayOfWeek());for(int i=0;i<7;i++){weekdays.put(new java.text.SimpleDateFormat("EEE",Locale.getDefault()).format(weekday.getTime()),null);weekday.add(Calendar.DATE,1);}
        for(WatchStats268.Entry e:WatchStats268.entries(a)){if(e.day.compareTo(from)<0||e.day.compareTo(to)>0)continue;ms+=e.ms;add(watched,e.video,e.ms);
            if(!e.creator.isEmpty())owners.put(e.video,e.creator);
            if(!e.thumb.isEmpty())thumbs.put(e.video,e.thumb);
            if(!e.avatar.isEmpty()&&!e.creator.isEmpty())avatars.put(e.creator,e.avatar);
            sessions.add(e.session);videos.add(e.video);add(daily,e.day,e.ms);add(monthly,e.day.substring(0,7),e.ms);add(hourly,String.format(Locale.ROOT,"%02d:00",e.hour),e.ms);try{Calendar c=Calendar.getInstance();c.setTime(new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).parse(e.day));add(weekdays,new java.text.SimpleDateFormat("EEE",Locale.getDefault()).format(c.getTime()),e.ms);}catch(Exception ignored){}add(modes,mode(a,e.mode),e.ms);add(types,e.live?tr(a,"生放送","Live","直播"):tr(a,"動画","Video","影片"),e.ms);if(!e.creator.isEmpty())add(creators,e.creator,e.ms);if(!e.genre.isEmpty())add(genres,e.genre,e.ms);byVideo.computeIfAbsent(e.video,x->new HashSet<>()).add(e.session);if(!e.title.isEmpty())titles.put(e.video,e.title);}
        for(Map.Entry<String,Set<String>> e:byVideo.entrySet())if(e.getValue().size()>1)repeats.put(e.getKey(),(long)e.getValue().size());
        String key=from+"|"+to+"|"+section+"|"+ms+"|"+sessions.size()+"|"+videos.size()+"|"+Objects.hash(daily,hourly,weekdays,modes,types,creators,genres,repeats,titles,watched,owners,thumbs,avatars);
        if(key.equals(page.lastKey))return;page.lastKey=key;root.removeAllViews();
        if(from.compareTo(to)>0){card(a,root,tr(a,"終了日を開始日以降にしてください","End date must follow or equal start date","結束日期不得早於開始日期"));return;}
        if(ms==0){card(a,root,tr(a,"この期間の視聴記録はありません","No viewing records in this period","此期間沒有觀看紀錄"));page.lastTotal=0;return;}
        if(section==0){
            LinearLayout summary=card(a,root,tr(a,"視聴サマリー","Viewing summary","觀看摘要"));
            TextView hero=tile(a,summary,tr(a,"合計視聴時間","Total watch time","總觀看時間"),duration(a,ms),0,true);
            countUp(a,hero,page.lastTotal,ms);page.lastTotal=ms;
            pair(a,summary,tr(a,"再生回数","Plays","播放次數"),plays(a,sessions.size()),tr(a,"視聴コンテンツ数","Unique titles","觀看內容數"),videos.size()+tr(a,"本",""," 部"),0);
            pair(a,summary,tr(a,"平均再生時間","Time per play","平均播放時間"),duration(a,ms/sessions.size()),tr(a,"視聴日数","Days watched","觀看天數"),daily.size()+tr(a,"日",""," 天"),2);
            line(a,summary,tr(a,"本体で計測した実再生時間のみを集計","Only playback measured on this device is included","僅統計此裝置記錄的實際播放時間"),12).setAlpha(.78f);
            chart(a,page,root,tr(a,"再生モード","Playback modes","播放模式"),modes,true);
            chart(a,page,root,tr(a,"コンテンツ内訳","Content mix","內容分布"),types,true);
            ranks(a,page,root,tr(a,"ジャンル","Genres","類型"),genres,ms,null,null,null,null,null);
        }else if(section==1){
            LinearLayout trend=card(a,root,tr(a,"視聴の傾向","Viewing patterns","觀看趨勢"));
            pair(a,trend,tr(a,"視聴日あたり","Per active day","每個觀看日平均"),duration(a,ms/daily.size()),tr(a,"繰り返し視聴した作品","Rewatched titles","重複觀看的作品"),String.valueOf(repeats.size()),0);
            String peak=Collections.max(daily.entrySet(),Map.Entry.comparingByValue()).getKey();
            line(a,trend,tr(a,"最も視聴した日","Most watched day","觀看時間最長的一天")+"  "+peak+" · "+duration(a,daily.get(peak)),13);
            chart(a,page,root,tr(a,"日別の視聴時間","Watch time by day","每日觀看時間"),axis(daily,from,to,false),false);
            chart(a,page,root,tr(a,"月別の視聴時間","Watch time by month","每月觀看時間"),axis(monthly,from,to,true),false);
            chart(a,page,root,tr(a,"曜日別の視聴時間","Watch time by weekday","每週各日觀看時間"),weekdays,false);
            chart(a,page,root,tr(a,"時間帯別の視聴時間","Watch time by hour","各時段觀看時間"),hourly,false);
        }else{
            ranks(a,page,root,tr(a,"視聴時間の長い作品","Most watched titles","觀看時間最長的作品"),watched,ms,titles,owners,byVideo,thumbs,watched);
            ranks(a,page,root,tr(a,"投稿者/配信者","Creators","創作者/直播主"),creators,ms,null,null,null,avatars,null);
            ranks(a,page,root,tr(a,"繰り返し視聴","Repeated viewing","重複觀看"),repeats,ms,titles,owners,byVideo,thumbs,watched);
        }
        NgWidgets269.space(root,16);
    }
    private static Map<String,Long> axis(Map<String,Long> data,String from,String to,boolean month){
        if(data.isEmpty())return data;try{java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat(month?"yyyy-MM":"yyyy-MM-dd",Locale.ROOT);Calendar c=Calendar.getInstance();String first=from.startsWith("0000")?data.keySet().iterator().next():from;c.setTime(fmt.parse(first));String end=to.substring(0,month?7:10);Map<String,Long> out=new LinkedHashMap<>();while(out.size()<370){String k=fmt.format(c.getTime());if(k.compareTo(end)>0)return out;out.put(k,data.get(k));c.add(month?Calendar.MONTH:Calendar.DATE,1);}
            Map<String,Long> grouped=new TreeMap<>();
            for(Map.Entry<String,Long> e:data.entrySet())add(grouped,e.getKey().substring(0,month?4:7),e.getValue());
            return grouped;}catch(Exception ex){return data;}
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
        int tint=color(a,i);LinearLayout tile=surface(a,tint,hero?.22f:.13f,12);
        boolean horizontal=parent.getOrientation()==LinearLayout.HORIZONTAL;
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(horizontal?0:-1,-2,horizontal?1:0);
        if(horizontal&&parent.getChildCount()>0)lp.setMarginStart(dp(a,8));if(!horizontal)lp.bottomMargin=dp(a,8);
        parent.addView(tile,lp);line(a,tile,name,12).setAlpha(.86f);NgWidgets269.space(tile,5);
        TextView t=line(a,tile,value,hero?28:19);t.setTextColor(tint);t.setTypeface(Typeface.DEFAULT_BOLD);return t;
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
        if(!donut&&!data.isEmpty()){
            int length=data.keySet().iterator().next().length();
            if(length==7&&title.equals(tr(a,"日別の視聴時間","Watch time by day","每日觀看時間")))title=tr(a,"長期推移（月別）","Long-term trend by month","長期趨勢（每月）");
            if(length==4&&title.equals(tr(a,"月別の視聴時間","Watch time by month","每月觀看時間")))title=tr(a,"年別の視聴時間","Watch time by year","每年觀看時間");
        }
        LinearLayout box=card(a,root,title);
        if(data.isEmpty()){line(a,box,tr(a,"記録なし","No records","無紀錄"),13);return;}
        Map<String,Long> old=page.history.put(title,data);
        if(data.size()==1){Map.Entry<String,Long> e=data.entrySet().iterator().next();
            line(a,box,e.getKey()+"  ·  "+duration(a,e.getValue())+(donut?"  ·  100%":""),15);
            if(donut)progress(a,box,1,color(a,0));return;}
        Chart v=new Chart(a,data,old,donut);box.addView(v,new LinearLayout.LayoutParams(-1,dp(a,donut?174:156)));
        if(!donut){v.detail=line(a,box,"",13);v.select(v.peak);return;}
        for(int i=0;i<v.labels.length;i++){
            final int n=i;LinearLayout row=surface(a,v.colors[i],.13f,9);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(a,5);box.addView(row,lp);
            row.setMinimumHeight(dp(a,48));row.setGravity(Gravity.CENTER_VERTICAL);
            TextView t=line(a,row,"●  "+v.labels[i]+"   "+duration(a,v.values[i])+"  ·  "+percent(v.values[i],v.total),14);
            t.setTextColor(v.colors[i]);row.setOnClickListener(x->v.select(n));v.legend.add(row);
        }
    }
    static final class Chart extends View{
        final Activity a;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final long[] values,prior;
        final String[] labels,shortNames;final int[] colors;final boolean donut;
        final List<LinearLayout> legend=new ArrayList<>();final int ink,grid;
        final float d,sp;long total,previousTotal,max;int peak,selected=-1;float progress=1,left,step;
        TextView detail;ValueAnimator animator;String center,caption;final String[] ticks=new String[3];
        Chart(Activity a,Map<String,Long> data,Map<String,Long> old,boolean donut){
            super(a);this.a=a;this.donut=donut;ink=PanelUi.ink(a);grid=NgWidgets269.blend(ink,UiDialogs.surface(a),.78f);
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
        void select(int i){
            selected=donut&&selected==i?-1:i;
            if(donut){center=selected<0?duration(a,total):percent(values[selected],total);caption=selected<0?tr(a,"合計","Total","總計"):labels[selected];
                for(int j=0;j<legend.size();j++){View row=legend.get(j);row.setSelected(j==selected);row.setAlpha(selected<0||j==selected?1:.78f);}}
            else detail.setText(labels[i]+"  ·  "+(values[i]<0?tr(a,"記録なし","No records","無紀錄"):duration(a,values[i])));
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
            if(!ExpressiveMotion264.startEnabled(this))return;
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
                float r=Math.min(w,h)*.375f,cx=w/2,cy=h/2,start=-90;
                p.setStyle(Paint.Style.STROKE);
                double sum=previousTotal+(total-previousTotal)*(double)progress;
                for(int i=0;i<values.length;i++){
                    double amount=prior[i]+(values[i]-prior[i])*(double)progress;
                    float angle=(float)(360*amount/Math.max(1,sum))*(previousTotal==0?progress:1);
                    float gap=Math.min(2f,angle*.18f);p.setStrokeWidth((selected==i?25:20)*d);p.setColor(colors[i]);
                    c.drawArc(cx-r,cy-r,cx+r,cy+r,start+gap/2,Math.max(0,angle-gap),false,p);start+=angle;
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
            for(int i=0;i<values.length;i++){
                float x=left+(i+.5f)*step;double amt=prior[i]+(Math.max(0,values[i])-prior[i])*(double)progress;
                if(amt>0){p.setColor(colors[i]);p.setAlpha(i==selected?255:172);float y=(float)(bottom-(bottom-top)*Math.min(1,amt/max));
                    c.drawRoundRect(x-bar/2,y,x+bar/2,bottom,2*d,2*d,p);}
                float half=p.measureText(shortNames[i])/2;float tx=Math.max(left+half,Math.min(w-half,x));
                if(tx-half>=bound&&tx+half<=w){p.setColor(ink);c.drawText(shortNames[i],tx,h-4*d,p);bound=tx+half+8*d;}
            }
        }
    }
    private static void progress(Activity a,LinearLayout root,float part,int tint){
        NgWidgets269.space(root,6);ProgressBar b=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
        b.setMax(1000);b.setProgress(Math.round(1000*part));b.setProgressTintList(android.content.res.ColorStateList.valueOf(tint));
        root.addView(b,new LinearLayout.LayoutParams(-1,dp(a,6)));
    }
    private static void ranks(Activity a,Page page,LinearLayout root,String title,Map<String,Long> data,long total,
            Map<String,String> titles,Map<String,String> owners,Map<String,Set<String>> sessions,
            Map<String,String> images,Map<String,Long> times){
        LinearLayout box=card(a,root,title);
        if(data.isEmpty()){line(a,box,tr(a,"該当する記録はありません","No matching records","沒有符合的紀錄"),13);return;}
        List<String> ids=new ArrayList<>(data.keySet());
        ids.sort((x,y)->{int c=Long.compare(data.get(y),data.get(x));return c==0?x.compareTo(y):c;});
        int i=0;for(String id:ids){
            if(++i>30)break;
            int tint=color(a,(i-1)%4);LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0,dp(a,6),0,dp(a,6));box.addView(row,new LinearLayout.LayoutParams(-1,-2));
            TextView number=NgWidgets269.compactLabel(a,String.valueOf(i),16);number.setTextColor(tint);
            number.setTypeface(Typeface.DEFAULT_BOLD);number.setMinWidth(dp(a,30));row.addView(number);
            ImageView image=new ImageView(a);image.setScaleType(ImageView.ScaleType.CENTER_CROP);image.setVisibility(View.GONE);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(a,titles==null?36:64),dp(a,36));lp.setMarginEnd(dp(a,8));row.addView(image,lp);
            LinearLayout text=PanelUi.column(a);row.addView(text,new LinearLayout.LayoutParams(0,-2,1));
            TextView name=line(a,text,titles==null?id:titles.getOrDefault(id,id),15);
            name.setMaxLines(3);name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            long time=times==null?data.get(id):times.get(id);
            if(owners!=null&&owners.containsKey(id))line(a,text,owners.get(id),12).setAlpha(.8f);
            String count=sessions==null?"":plays(a,sessions.get(id).size())+"  ·  ";
            line(a,text,count+duration(a,time)+"  ·  "+percent(time,total),13).setTextColor(tint);
            progress(a,text,(float)time/total,tint);
            if(images!=null)cached(a,image,name,titles==null?null:id,images.get(id));
            Integer old=page.positions.put(title+"|"+id,i);
            if(old!=null&&old!=i){int delta=Integer.signum(old-i);
                row.post(()->{if(ExpressiveMotion264.startEnabled(row)){row.setTranslationY(dp(a,18)*delta);
                    row.animate().translationY(0).setDuration(280).setInterpolator(ExpressiveMotion264.fastSpatial()).start();}});}
        }
        if(ids.size()>30)line(a,box,tr(a,"上位30件を表示","Showing the top 30","顯示前 30 名"),12);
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
