package app.morphe.extension.chmate;
import android.app.Activity;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
/** Display-only options, independent of native filter states. */
final class QuickFilterOptions {
    static final String HANDLE="bottomQuickFilterResizeHandle",HEIGHT="bottomQuickFilterHeightDp";
    static final String TRANSPARENT="bottomQuickFilterTransparent";
    static final String BLACK="bottomQuickFilterBlack";
    static boolean resizeHandle(){return FeatureSwitches.enabled(HANDLE,true);}
    static boolean counts(){return FeatureSwitches.enabled("quickFilterCounts",false);}
    static boolean extras(){
        android.content.Context context=Haiagaru.applicationContextForExtension();
        return context!=null&&extras(FeatureSwitches.prefs(context));
    }
    static boolean extras(android.content.SharedPreferences preferences){
        return preferences!=null&&preferences.getBoolean("quickFilterExtras",false);
    }
    static boolean bottom(){return FeatureSwitches.enabled("bottomQuickFilterPanel",false);}
    static boolean pinned(){return FeatureSwitches.enabled("persistentBottomQuickFilters",false);}
    static boolean visible(int index){return index>=0&&index<7&&(index<4 || extras()&&FeatureSwitches.enabled(new String[]{"quickFilterAA","quickFilterMine","quickFilterReplies"}[index-4],true));}
    static void addSettings(LinearLayout root,Activity activity){
        add(root,activity,"quickFilterCounts","フィルターに件数を表示",false);
        add(root,activity,ExtraQuickFilters.OPTIMIZATION,"フィルターの抽出・位置保持・件数集計を最適化",false);
        Switch extra=add(root,activity,"quickFilterExtras","フィルターにAA・自分・返信を追加",false);
        SettingsSection kinds=SettingsSection.add(root,"追加するフィルターの種類","AA・自分・返信を個別に選択",true);
        kinds.available=extra::isChecked;kinds.unavailableMessage="上の「AA・自分・返信を追加」をオンにすると変更できます。";
        add(kinds,activity,"quickFilterAA","AAフィルターを追加",true);
        add(kinds,activity,"quickFilterMine","自分フィルターを追加",true);
        add(kinds,activity,"quickFilterReplies","返信フィルターを追加",true);
        SettingsSection bottom=SettingsSection.add(root,"下部フィルターパネル","表示方法",true);
        add(bottom,activity,"bottomQuickFilterPanel","下部フィルターパネルを使う（外側タップで閉じる）",false);
        add(bottom,activity,"persistentBottomQuickFilters","下部フィルターを常に表示",false);
        add(bottom,activity,TRANSPARENT,"下部フィルターの背景を透過する",false);
        add(bottom,activity,BLACK,"下部フィルターの背景を黒にする",false);
        TextView backgroundHelp=new TextView(activity);backgroundHelp.setText("黒背景は透過がオフのときに適用します。両方オフではテーマの背景色を使います。");bottom.addView(backgroundHelp);
        add(bottom,activity,HANDLE,"下部フィルターの高さ変更ハンドルを表示",true);
        android.widget.Button resetHeight=new android.widget.Button(activity);
        resetHeight.setText("下部フィルターの高さを初期値に戻す");
        resetHeight.setOnClickListener(v->{activity.getSharedPreferences(WacchoiSearchOptions.PREFS,0)
                .edit().remove(HEIGHT).apply();ExtraQuickFilters.updateOptions(activity);});
        bottom.addView(resetHeight);
        TextView pinnedHelp=new TextView(activity);pinnedHelp.setText("スレ本文の下端にフィルターを固定します。外側をタップしても閉じず、上部フィルターとも併用できます。オフにすると固定表示を解除します。");bottom.addView(pinnedHelp);
        add(root,activity,"floatingQuickFilterButton","フィルターのフローティングボタンを表示",false);
        TextView help=new TextView(activity);help.setText("件数表示をオンにすると、レスの抽出後に件数を集計します。包括的な最適化は初期OFFです。上部フィルターと下部パネルは個別に表示できます。下部パネルは上部フィルターを隠しません。長押ししてドラッグすると位置を変更できます。必死チェッカーの表示領域は「同じIDの投稿を調べる」設定で上部タイトルを省略して広げられます。");root.addView(help);
    }
    static void showToolbarSettings(Activity activity){showToolbarSettings(activity,"");}
    static void showToolbarSettings(Activity activity,String highlight){
        LinearLayout panel=new LinearLayout(activity);panel.setOrientation(1);addSettings(panel,activity);
        new HaiagaruDialog.Builder(activity).setTitle("ツールバーとフィルターの設定").setSettingHighlight(highlight).setView(panel).setPositiveButton("閉じる",null).show();
    }
    static void addToolbarEntry(LinearLayout root,Activity activity){android.widget.Button button=new android.widget.Button(activity);button.setText("ツールバーとフィルターの設定");button.setOnClickListener(v->showToolbarSettings(activity));root.addView(button);
        SettingsSection.searchForm(button,()->{LinearLayout form=new LinearLayout(activity);addSettings(form,activity);return form;},label->showToolbarSettings(activity,label));
        android.widget.TextView help=new android.widget.TextView(activity);help.setText("件数は読み込み済みの全レスです。AA・自分・返信は既存のフィルターに重ねて絞り込みます。画像の長押しで画像一覧を開きます。");root.addView(help);}
    private static Switch add(LinearLayout root,Activity activity,String key,String label,boolean initial){
        Switch toggle=new Switch(activity);toggle.setText(label);
        toggle.setTag(SettingLinkEntry.KEY_TAG,key);
        android.content.SharedPreferences prefs=activity.getSharedPreferences(WacchoiSearchOptions.PREFS,0);
        toggle.setChecked(prefs.getBoolean(key,initial));root.addView(toggle);
        toggle.setOnCheckedChangeListener((button,on)->{
            prefs.edit().putBoolean(key,on).apply();
            if(on&&"quickFilterCounts".equals(key))ExtraQuickFilters.refreshPopularity();
            ExtraQuickFilters.updateOptions(activity);
        });
        return toggle;
    }
    private QuickFilterOptions(){}
}
