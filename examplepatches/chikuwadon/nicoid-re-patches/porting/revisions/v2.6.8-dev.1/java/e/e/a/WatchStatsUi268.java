package e.e.a;
import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class WatchStatsUi268 {
    private static String tr(Activity a,String j,String e,String z){return LocalNgUi268.tr(a,j,e,z);}
    static void show(Activity a){
        LinearLayout root=PanelUi.column(a);UiDialogs.insetContent(root);
        Switch enabled=new Switch(a);enabled.setText(tr(a,"視聴統計を記録","Record viewing statistics","記錄觀看統計"));enabled.setChecked(LocalNgStore268.prefs(a).getBoolean(WatchStats268.ENABLED,true));root.addView(enabled);enabled.setOnCheckedChangeListener((b,v)->WatchStats268.enable(a,v));
        TextView note=LocalNgUi268.label(a,tr(a,"計測開始以降の実再生時間のみを本体に記録","Only measured playback time since recording began is stored on this device","僅在本機記錄開始記錄後測量的實際播放時間"),12);root.addView(note);
        Spinner period=new Spinner(a);String[] options={tr(a,"今日","Today","今天"),tr(a,"今週","This week","本週"),tr(a,"今月","This month","本月"),tr(a,"今年","This year","今年"),tr(a,"全期間","All time","所有期間"),tr(a,"期間指定","Custom range","自訂期間")};period.setAdapter(new ArrayAdapter<>(a,android.R.layout.simple_spinner_dropdown_item,options));period.setSelection(4);root.addView(period);
        LinearLayout custom=new LinearLayout(a);Button from=LocalNgUi268.button(a,tr(a,"開始日","Start date","開始日期")),to=LocalNgUi268.button(a,tr(a,"終了日","End date","結束日期"));custom.addView(from,new LinearLayout.LayoutParams(0,-2,1));custom.addView(to,new LinearLayout.LayoutParams(0,-2,1));root.addView(custom);custom.setVisibility(View.GONE);
        final String[] range={"0000-01-01",day(Calendar.getInstance())};ScrollView scroll=new ScrollView(a);LinearLayout content=PanelUi.column(a);scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(LocalNgUi268.dp(a,480),a.getResources().getDisplayMetrics().heightPixels/2)));
        Runnable update=()->{int choice=period.getSelectedItemPosition();custom.setVisibility(choice==5?View.VISIBLE:View.GONE);Calendar c=Calendar.getInstance();String end=day(c),start="0000-01-01";if(choice==0)start=end;else if(choice==1){c.set(Calendar.DAY_OF_WEEK,c.getFirstDayOfWeek());start=day(c);}else if(choice==2){c.set(Calendar.DAY_OF_MONTH,1);start=day(c);}else if(choice==3){c.set(Calendar.DAY_OF_YEAR,1);start=day(c);}else if(choice==5){start=range[0];end=range[1];}render(a,content,start,end);};
        period.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int i,long id){update.run();}public void onNothingSelected(AdapterView<?> p){}});
        from.setOnClickListener(v->pick(a,from,range,0,update));to.setOnClickListener(v->pick(a,to,range,1,update));
        Button clear=LocalNgUi268.button(a,tr(a,"統計を削除","Delete statistics","刪除統計"));root.addView(clear);clear.setOnClickListener(v->UiDialogs.show(UiDialogs.builder(a).setTitle(tr(a,"視聴統計を削除","Delete viewing statistics","刪除觀看統計")).setMessage(tr(a,"記録済みの視聴統計をすべて削除しますか","Delete all recorded viewing statistics?","刪除所有已記錄的觀看統計？")).setNegativeButton(tr(a,"キャンセル","Cancel","取消"),null).setPositiveButton(tr(a,"削除","Delete","刪除"),(d,w)->{WatchStats268.clear(a);update.run();}).create()));
        update.run();UiDialogs.show(UiDialogs.builder(a).setTitle(tr(a,"視聴統計","Viewing statistics","觀看統計")).setView(root).setNegativeButton(tr(a,"閉じる","Close","關閉"),null).create());
    }
    private static void pick(Activity a,Button b,String[] range,int index,Runnable update){Calendar c=Calendar.getInstance();new DatePickerDialog(a,(v,y,m,d)->{range[index]=String.format(Locale.ROOT,"%04d-%02d-%02d",y,m+1,d);b.setText(range[index]);update.run();},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();}
    private static String day(Calendar c){return String.format(Locale.ROOT,"%04d-%02d-%02d",c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH));}
    private static String duration(long ms){long minutes=ms/60000;return String.format(Locale.ROOT,"%d h %02d m",minutes/60,minutes%60);}
    private static void add(Map<String,Long> map,String key,long value){map.put(key,map.getOrDefault(key,0L)+value);}
    private static void render(Activity a,LinearLayout root,String from,String to){
        root.removeAllViews();long ms=0;Set<String> sessions=new HashSet<>(),videos=new HashSet<>();Map<String,Long> daily=new TreeMap<>(),monthly=new TreeMap<>(),hourly=new TreeMap<>(),weekdays=new TreeMap<>(),modes=new TreeMap<>(),types=new TreeMap<>(),creators=new HashMap<>(),genres=new HashMap<>(),repeats=new HashMap<>();Map<String,Set<String>> byVideo=new HashMap<>();
        for(WatchStats268.Entry e:WatchStats268.entries(a)){if(e.day.compareTo(from)<0||e.day.compareTo(to)>0)continue;ms+=e.ms;sessions.add(e.session);videos.add(e.video);add(daily,e.day,e.ms);add(monthly,e.day.substring(0,7),e.ms);add(hourly,String.format(Locale.ROOT,"%02d:00",e.hour),e.ms);try{Calendar c=Calendar.getInstance();c.setTime(new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).parse(e.day));add(weekdays,new java.text.SimpleDateFormat("EEE",Locale.getDefault()).format(c.getTime()),e.ms);}catch(Exception ignored){}add(modes,mode(a,e.mode),e.ms);add(types,e.live?tr(a,"生放送","Live","直播"):tr(a,"動画","Video","影片"),e.ms);if(!e.creator.isEmpty())add(creators,e.creator,e.ms);if(!e.genre.isEmpty())add(genres,e.genre,e.ms);byVideo.computeIfAbsent(e.video,x->new HashSet<>()).add(e.session);}
        for(Map.Entry<String,Set<String>> e:byVideo.entrySet())if(e.getValue().size()>1)repeats.put(e.getKey(),(long)e.getValue().size());
        root.addView(LocalNgUi268.label(a,duration(ms),28));root.addView(LocalNgUi268.label(a,tr(a,"再生回数","Play count","播放次數")+"  "+sessions.size()+"    "+tr(a,"ユニーク","Unique","不重複")+"  "+videos.size(),15));root.addView(LocalNgUi268.label(a,tr(a,"平均再生時間","Average playback time","平均播放時間")+"  "+duration(sessions.isEmpty()?0:ms/sessions.size()),15));
        bars(a,root,tr(a,"日別","By day","按日"),daily,false);bars(a,root,tr(a,"曜日別","By weekday","按星期"),weekdays,false);bars(a,root,tr(a,"時間帯","By hour","按時段"),hourly,false);bars(a,root,tr(a,"月別","By month","按月"),monthly,false);bars(a,root,tr(a,"再生モード","Playback mode","播放模式"),modes,false);bars(a,root,tr(a,"コンテンツ","Content type","內容類型"),types,false);bars(a,root,tr(a,"投稿者/配信者","Creators","創作者/直播主"),creators,false);bars(a,root,tr(a,"ジャンル","Genres","類型"),genres,false);bars(a,root,tr(a,"繰り返し視聴","Repeated viewing","重複觀看"),repeats,true);
    }
    private static String mode(Activity a,String v){switch(v){case "FULL_SCREEN":return tr(a,"全画面","Full screen","全螢幕");case "POPUP":return tr(a,"ポップアップ","Popup","彈出視窗");case "MINI":return tr(a,"ミニプレイヤー","Mini player","迷你播放器");case "BACKGROUND":return tr(a,"バックグラウンド","Background","背景");case "CAST":return "Cast";default:return tr(a,"通常","Normal","一般");}}
    private static void bars(Activity a,LinearLayout root,String title,Map<String,Long> data,boolean count){
        PanelUi.divider(root);root.addView(LocalNgUi268.label(a,title,16));if(data.isEmpty()){root.addView(LocalNgUi268.label(a,tr(a,"記録なし","No records","無記錄"),12));return;}
        long max=Collections.max(data.values());for(Map.Entry<String,Long> e:data.entrySet()){root.addView(LocalNgUi268.label(a,e.getKey()+"  "+(count?String.valueOf(e.getValue()):duration(e.getValue())),12));ProgressBar bar=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setProgress((int)(1000d*e.getValue()/max));bar.setProgressTintList(android.content.res.ColorStateList.valueOf(UiDialogs.accent(a)));root.addView(bar,new LinearLayout.LayoutParams(-1,LocalNgUi268.dp(a,8)));}
    }
}
