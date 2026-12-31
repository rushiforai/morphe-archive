package e.e.a;
import android.app.Activity;
import android.content.*;
import android.preference.*;
import android.view.*;
import java.util.*;
import com.sauzask.nicoid.NicoidNicorepoActivity;


/** Native page route, independent of whether the recorder is enabled. */
final class WatchStatsRoute269 {
 static final String KEY="show_watch_stats_menu", EXTRA="nicoid_watch_stats_page", SCREEN="watchstats";
 static String title(Context c){return PanelUi.tr(c,"視聴統計","Viewing statistics","觀看統計");}
 static boolean active(Intent i){return i!=null&&i.getBooleanExtra(EXTRA,false);}
 static boolean active(Activity a){return active(a.getIntent());}
 static Intent intent(Context c){return new Intent(Intent.ACTION_VIEW).setClassName(c,"com.sauzask.nicoid.NicoidNicorepoActivity").putExtra(EXTRA,true).putExtra("name",title(c));}
 static void restore(Intent i,SavedTabs227.Tab t){if(SCREEN.equals(t.screen))i.putExtra(EXTRA,true);}
 static String[] labels(Activity a,String[] labels){if(!PreferenceManager.getDefaultSharedPreferences(a).getBoolean(KEY,true))return labels;String[] out=Arrays.copyOf(labels,labels.length+1);out[labels.length]=title(a);return out;}
 static boolean label(Activity a,SavedTabs227.Tab t){if(!SCREEN.equals(t.screen))return false;t.label=title(a);return true;}
 static boolean page(Activity a){if(!active(a))return false;NicoidNicorepoActivity host=(NicoidNicorepoActivity)a;if(host.y instanceof WatchStatsUi268.Page&&host.y.getParent()!=null){((WatchStatsUi268.Page)host.y).refresh();return true;}View view=WatchStatsUi268.page(a);view.setTag(EXTRA);ThemeChoice.background(view);host.y=view;host.H=false;host.I=true;a.setTitle(title(a));Object bar=MultiTabs227.get(a,"O");TabChrome228.bar(bar,"b",title(a));TabChrome228.bar(bar,"a","");return true;}
 @SuppressWarnings({"rawtypes","unchecked"}) static void drawer(Context c,ArrayList rows){
  int index=-1;for(int n=rows.size()-1;n>=0;n--){Object row=rows.get(n);if(!(row instanceof Map))continue;Map m=(Map)row;Object v=m.get("intent");if(!(v instanceof Intent))continue;Intent i=(Intent)v;if(active(i)){rows.remove(n);if(index>n)index--;continue;}if(i.getIntExtra("type",0)==8)index=n;}
  if(index<0||!PreferenceManager.getDefaultSharedPreferences(c).getBoolean(KEY,true))return;
  Map row=new HashMap((Map)rows.get(index));row.put("title",title(c));row.put("subtitle",PanelUi.tr(c,"視聴時間や再生回数、よく見る動画を確認できます","See watch time, play counts and frequently watched videos","查看觀看時間、播放次數和常看影片"));row.put("intent",intent(c));row.put("id",SCREEN);rows.add(index+1,row);
 }
 static void settings(PreferenceActivity a,PreferenceGroup group){if(group==null||a.findPreference(KEY)!=null)return;CheckBoxPreference p=new CheckBoxPreference(a);p.setKey(KEY);p.setTitle(PanelUi.tr(a,"サイドバーに視聴統計を表示","Show viewing statistics in the sidebar","在側邊欄顯示觀看統計"));p.setSummary(PanelUi.tr(a,"視聴統計の入口を表示します","Show the viewing statistics entry","顯示觀看統計入口"));SettingsValueStyle246.setDefault(p,Boolean.TRUE);group.addPreference(p);}
}
