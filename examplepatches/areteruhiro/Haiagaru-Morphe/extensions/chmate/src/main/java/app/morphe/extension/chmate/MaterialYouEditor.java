
package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.*;
import android.widget.*;
import org.json.*;
import java.util.Arrays;

/** Settings and portable theme data for the optional package. */
final class MaterialYouEditor {
    static final String STYLE = "materialYouResponseStyle";
    static final String COMPOSER = "materialYouComposerStyle";
    static final String ICON = "materialYouReplyIconStyle";
    static final String SETUP = "materialYouSetupDone";
    static final String DETAILS = "materialYouResponseDetails";
    static final String LINE_CHARS = "materialYouResponseLineChars";
    static final String USER_ICONS = "materialYouReplyUserIcons";
    static final int ICON_AUTO = 5;
    static final int[] PERSON_COLORS={
            0xffD32F2F,0xffE65100,0xffF9A825,0xff827717,0xff558B2F,
            0xff2E7D32,0xff00897B,0xff007C91,0xff0288D1,0xff1565C0,
            0xff3949AB,0xff5E35B1,0xff8E24AA,0xffAD1457,0xffC2185B,
            0xff795548,0xff607D8B,0xff546E7A,0xff37474F,0xff6D4C8B
    };
    private static final int PERSON_COLOR_BASE=100;
    private static final String[] PERSON_COLOR_NAMES={"赤","オレンジ","黄","オリーブ","黄緑","緑","青緑","深い青緑","水色","青",
            "藍","紫","赤紫","濃いピンク","ピンク","茶","青灰","灰青","濃い灰","藤色"};
    static final String[] SCREENS = {"home","threads","responses","settings","posting","viewer"};
    static final String[] SCREEN_NAMES = {"HOME","スレ一覧","レス一覧","設定","書き込み","ビューア"};
    static final String[] STYLES = {"従来の表示","カード","チャット（コンパクト）","チャット（吹き出し）"};
    static final String[] COMPOSERS = {"従来の詳細入力","Material You ダイアログ","簡易入力"};
    static final String[] REPLY_ICONS = {"アイコンなし","番号バッジ","人物","吹き出し","星","ユーザーごとに自動"};
    static final int HIDE_NAME=1<<4, HIDE_ID=1<<5, HIDE_TRIP=1<<6, HIDE_DATE=1<<7;
    static final int LARGE_POPUP=1<<8;
    static final int HEADER_VISIBILITY_MASK=HIDE_NAME|HIDE_ID|HIDE_TRIP|HIDE_DATE;
    static final String[] DETAIL_NAMES = {"レスの余白を広くする","引用を強調する","リンクを強調する","投稿者情報を強調する",
            "名前を非表示にする","IDを非表示にする","ﾜｯﾁｮｲ・トリップを非表示にする","日時を非表示にする",
            "投稿一覧のポップアップを広くする"};
    private static final String SAVED = "materialYouSavedThemes";

    private MaterialYouEditor() {}

    static String screenKey(String screen) { return "materialYouScreen_" + screen; }
    static String[] keys() {
        String[] keys = new String[SCREENS.length + 6];
        keys[0] = MaterialYouThemes.PALETTE; keys[1] = STYLE; keys[2] = COMPOSER; keys[3] = DETAILS; keys[4] = ICON; keys[5] = LINE_CHARS;
        for(int i=0;i<SCREENS.length;i++) keys[i+6] = screenKey(SCREENS[i]);
        return keys;
    }
    static Object defaultFor(String key) {
        if (key.equals(MaterialYouThemes.PALETTE) || key.startsWith("materialYouScreen_")) return "";
        return ICON.equals(key) ? ICON_AUTO : 0;
    }
    static boolean valid(String key, Object value) {
        if (!Arrays.asList(keys()).contains(key)) return false;
        Object initial = defaultFor(key);
        if (initial instanceof String) {
            if (!(value instanceof String)) return false;
            String selection = (String)value;
            if (selection.isEmpty() || selection.equals("wallpaper")) return true;
            try { MaterialYouThemes.parse(selection); return true; } catch (IllegalArgumentException e) { return false; }
        }
        if (!(value instanceof Integer)) return false;
        int n = (Integer)value;
        if (LINE_CHARS.equals(key)) return n == 0 || n >= 10 && n <= 100;
        return n >= 0 && n < (STYLE.equals(key) ? STYLES.length : COMPOSER.equals(key) ? COMPOSERS.length : ICON.equals(key) ? REPLY_ICONS.length : 1 << DETAIL_NAMES.length);
    }
    static void open(Activity activity) {
        SharedPreferences prefs = FeatureSwitches.prefs(activity);
        boolean first = !prefs.getBoolean(SETUP,false);
        if(first){MaterialYouSetupUi.show(activity);return;}
        MaterialYouSetupUi.showEditor(activity);
    }
    static void openSection(Activity activity,int index) {
        switch(index) {
            case 0: MaterialYouThemes.choosePalette(activity); break;
            case 1: choose(activity,STYLE,STYLES); break;
            case 2: choose(activity,ICON,REPLY_ICONS); break;
            case 3: details(activity); break;
            case 4: choose(activity,COMPOSER,COMPOSERS); break;
            case 5: screens(activity); break;
            case 6: saved(activity); break;
            case 7: MaterialYouSetupUi.show(activity); break;
        }
    }
    private static void choose(Activity activity, String key, String[] labels) {
        SharedPreferences prefs=FeatureSwitches.prefs(activity);
        if (key.equals(ICON)) { chooseIcon(activity,prefs); return; }
        String title=key.equals(STYLE)?"レスの表示形式":"書き込み画面";
        new HaiagaruDialog.Builder(activity).setTitle(title)
                .setSingleChoiceItems(labels,prefs.getInt(key,0),(dialog,index)->{
                    prefs.edit().putInt(key,index).apply();
                    dialog.dismiss();
                    EmojiFontFallback.refreshVisibleRows();
                }).setNegativeButton("戻る",null).show();
    }
    private static void chooseIcon(Activity activity,SharedPreferences prefs) {
        RadioGroup list=new RadioGroup(activity);list.setOrientation(LinearLayout.VERTICAL);
        int[] palette=MaterialYouThemes.colors(activity,prefs.getString(MaterialYouThemes.PALETTE,""));
        for(int i=0;i<REPLY_ICONS.length;i++) {
            final int selected=i;
            RadioButton item=new RadioButton(activity);item.setText(REPLY_ICONS[i]);
            item.setChecked(prefs.getInt(ICON,ICON_AUTO)==i);
            if(i>0) {
                int previewStyle=i==ICON_AUTO?2:i;
                android.graphics.drawable.Drawable drawable=MaterialYouAppearance.replyIcon(activity,previewStyle,palette[2],"12");
                item.setCompoundDrawablesRelative(drawable,null,null,null);item.setCompoundDrawablePadding(Math.round(12*activity.getResources().getDisplayMetrics().density));
            }
            item.setOnClickListener(view->{prefs.edit().putInt(ICON,selected).apply();EmojiFontFallback.refreshVisibleRows();});
            list.addView(item,new RadioGroup.LayoutParams(-1,Math.round(48*activity.getResources().getDisplayMetrics().density)));
        }
        LinearLayout content=new LinearLayout(activity);content.setOrientation(LinearLayout.VERTICAL);
        content.addView(list);
        TextView title=new TextView(activity);title.setText("人物アイコンの20色");content.addView(title);
        for(int first=0;first<PERSON_COLORS.length;first+=5){
            LinearLayout row=new LinearLayout(activity);
            for(int i=first;i<Math.min(first+5,PERSON_COLORS.length);i++){
                ImageView sample=new ImageView(activity);
                sample.setImageDrawable(MaterialYouAppearance.replyIcon(activity,2,PERSON_COLORS[i],""));
                sample.setContentDescription(PERSON_COLOR_NAMES[i]);
                row.addView(sample,new LinearLayout.LayoutParams(0,Math.round(36*activity.getResources().getDisplayMetrics().density),1));
            }
            content.addView(row);
        }
        ScrollView scroll=new ScrollView(activity);scroll.addView(content);
        new HaiagaruDialog.Builder(activity).setTitle("レスのアイコン").setView(scroll).setNegativeButton("戻る",null).show();
    }
    static void choosePosterIcon(Activity activity,PosterHighlightRules.Poster poster) {
        if(activity==null||poster==null||activity.isFinishing())return;
        String key=poster.iconKey();
        if(key==null){toast(activity,"この投稿者を識別できるID・トリップがありません");return;}
        SharedPreferences prefs=FeatureSwitches.prefs(activity);
        int override=posterIconOverride(prefs,key);
        int selected=override<0?0:override>=PERSON_COLOR_BASE?6+override-PERSON_COLOR_BASE:override+1;
        String[] labels=new String[6+PERSON_COLORS.length];
        String[] common={"共通設定に戻す","アイコンなし","番号バッジ","人物（自動色）","吹き出し","星"};
        System.arraycopy(common,0,labels,0,common.length);
        for(int i=0;i<PERSON_COLORS.length;i++)labels[6+i]="人物："+PERSON_COLOR_NAMES[i];
        new HaiagaruDialog.Builder(activity).setTitle("この投稿者のレスアイコン")
                .setSingleChoiceItems(labels,selected,(dialog,index)->{
                    try {
                        JSONObject values;
                        try{values=new JSONObject(prefs.getString(USER_ICONS,"{}"));}catch(JSONException invalid){values=new JSONObject();}
                        if(index==0)values.remove(key);else values.put(key,index>=6?PERSON_COLOR_BASE+index-6:index-1);
                        prefs.edit().putString(USER_ICONS,values.toString()).apply();
                        dialog.dismiss();EmojiFontFallback.refreshVisibleRows();
                    }catch(JSONException error){toast(activity,"アイコン設定を保存できませんでした");}
                }).setNegativeButton("閉じる",null).show();
    }
    static int posterIconOverride(SharedPreferences prefs,String key) {
        try {
            JSONObject values=new JSONObject(prefs.getString(USER_ICONS,"{}"));
            if(!values.has(key))return -1;
            int value=values.optInt(key,-1);
            return value>=0&&value<ICON_AUTO||value>=PERSON_COLOR_BASE&&value<PERSON_COLOR_BASE+PERSON_COLORS.length?value:-1;
        }catch(Exception ignored){return -1;}
    }
    static int iconStyle(SharedPreferences prefs,PosterHighlightRules.Poster poster) {
        return iconStyle(prefs,poster,null);
    }
    static int iconStyle(SharedPreferences prefs,PosterHighlightRules.Poster poster,CharSequence headerText) {
        String key=poster==null?headerIconKey(headerText):poster.iconKey();
        if(key!=null) { int override=posterIconOverride(prefs,key); if(override>=0)return override>=PERSON_COLOR_BASE?2:override; }
        int selected=prefs.getInt(ICON,ICON_AUTO);
        if(selected!=ICON_AUTO)return selected;
        return 2;
    }
    static int personColor(SharedPreferences prefs,PosterHighlightRules.Poster poster,CharSequence headerText,int fallback) {
        String key=poster==null?headerIconKey(headerText):poster.iconKey();
        if(key==null)return fallback;
        int manual=posterIconOverride(prefs,key);
        if(manual>=PERSON_COLOR_BASE)return PERSON_COLORS[manual-PERSON_COLOR_BASE];
        return PERSON_COLORS[(key.hashCode()&0x7fffffff)%PERSON_COLORS.length];
    }
    static android.graphics.Bitmap customIcon(SharedPreferences prefs,PosterHighlightRules.Poster poster,CharSequence headerText){
        if(prefs.getInt(ICON,ICON_AUTO)!=ICON_AUTO)return null;
        String key=poster==null?headerIconKey(headerText):poster.iconKey();
        if(key==null||posterIconOverride(prefs,key)>=0)return null;
        return MaterialYouIconPack.select(key);
    }
    private static String headerIconKey(CharSequence header) {
        if(header==null)return null;
        String value=header.toString();
        java.util.regex.Matcher trip=java.util.regex.Pattern.compile("◆[\\s\\p{Z}\\p{Cf}\\p{Cc}]*([^\\s\\p{Z}\\p{Cf}\\p{Cc}◆◇()（）<>]+)").matcher(value);
        if(trip.find())return "trip:"+trip.group(1);
        java.util.regex.Matcher id=java.util.regex.Pattern.compile("ID[:：]([^\\s)）]+)").matcher(value);
        if(id.find())return "id:"+id.group(1);
        java.util.regex.Matcher slip=java.util.regex.Pattern.compile("(?<![^\\s()（）\\[\\]<>])([^\\s()（）\\[\\]<>]{4}-[^\\s()（）\\[\\]<>]{4})(?=$|[\\s()（）\\[\\]<>])").matcher(value);
        if(slip.find())return "slip:"+slip.group(1);
        String name=value.replaceFirst("^\\s*\\d{1,4}\\s*","");
        name=name.replaceAll("(?<!\\d)\\d{1,2}:\\d{2}(?::\\d{2})?(?!\\d)","")
                .replaceAll("\\b\\d{4}/\\d{1,2}/\\d{1,2}\\b","").trim();
        if(name.length()>128)name=name.substring(0,128);
        return name.isEmpty()?null:"name:"+name;
    }
    private static void details(Activity activity) {
        SharedPreferences prefs=FeatureSwitches.prefs(activity);
        LinearLayout body=new LinearLayout(activity); body.setOrientation(LinearLayout.VERTICAL);
        CheckBox[] fields=new CheckBox[DETAIL_NAMES.length];
        int mask=prefs.getInt(DETAILS,0);
        for(int i=0;i<fields.length;i++) {
            fields[i]=new CheckBox(activity);fields[i].setText(DETAIL_NAMES[i]);
            fields[i].setChecked((mask&(1<<i))!=0);body.addView(fields[i]);
        }
        TextView lineLabel=new TextView(activity);
        body.addView(lineLabel);
        SeekBar lineWidth=new SeekBar(activity);
        lineWidth.setMax(91);
        int count=prefs.getInt(LINE_CHARS,0);
        lineWidth.setProgress(count==0?0:count-9);
        lineLabel.setText(lineCountLabel(count));
        lineWidth.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar,int progress,boolean fromUser) {
                lineLabel.setText(lineCountLabel(progress==0?0:progress+9));
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        body.addView(lineWidth);
        TextView description=new TextView(activity);
        description.setText("全角文字数の目安です。画面幅・文字サイズで収まる範囲に調整されます。");
        body.addView(description);
        ScrollView scroll=new ScrollView(activity);
        scroll.addView(body);
        new HaiagaruDialog.Builder(activity).setTitle("レスの詳細表示").setView(scroll)
                .setPositiveButton("適用",(dialog,index)->{
                    int next=0;for(int i=0;i<fields.length;i++) if(fields[i].isChecked()) next|=1<<i;
                    prefs.edit().putInt(DETAILS,next).putInt(LINE_CHARS,lineWidth.getProgress()==0?0:lineWidth.getProgress()+9).apply();
                    EmojiFontFallback.refreshVisibleRows();
                }).setNegativeButton("戻る",null).show();
    }
    private static String lineCountLabel(int count) {
        return "1行の文字数：" + (count==0?"自動":count+"文字");
    }
    private static void screens(Activity activity) {
        new HaiagaruDialog.Builder(activity).setTitle("画面別の配色")
                .setItems(SCREEN_NAMES,(dialog,index)->editScreen(activity,SCREENS[index],SCREEN_NAMES[index]))
                .setNegativeButton("戻る",null).show();
    }
    private static void editScreen(Activity activity,String screen,String name) {
        SharedPreferences prefs=FeatureSwitches.prefs(activity);
        String key=screenKey(screen);
        String current=prefs.getString(key,"");
        int[] colors=MaterialYouThemes.colors(activity,current.isEmpty()?prefs.getString(MaterialYouThemes.PALETTE,""):current);
        LinearLayout body=new LinearLayout(activity);body.setOrientation(LinearLayout.VERTICAL);
        EditText[] fields=new EditText[3];String[] labels={"背景色","文字色","アクセント色"};
        for(int i=0;i<3;i++) {
            TextView label=new TextView(activity);label.setText(labels[i]);body.addView(label);
            fields[i]=new EditText(activity);fields[i].setSingleLine();fields[i].setText(MaterialYouThemes.hex(colors[i]));body.addView(fields[i]);
        }
        new HaiagaruDialog.Builder(activity).setTitle(name).setView(body)
                .setPositiveButton("適用",(dialog,index)->{
                    String value=fields[0].getText()+","+fields[1].getText()+","+fields[2].getText();
                    if (valid(key,value)) prefs.edit().putString(key,value).apply(); else toast(activity,"色の形式を確認してください");
                }).setNeutralButton("共通設定に戻す",(dialog,index)->prefs.edit().remove(key).apply())
                .setNegativeButton("戻る",null).show();
    }
    private static void saved(Activity activity) {
        String[] choices={"テーマ全体を保存","配色だけ保存","配置・詳細だけ保存","保存テーマを適用","テーマを共有","テーマのJSONを読み込む","画像付きテーマZIPを読み込む","画像付きテーマZIPを書き出す","画像アイコンを解除"};
        new HaiagaruDialog.Builder(activity).setTitle("テーマの保存・読み込み・共有").setItems(choices,(dialog,index)->{
            if(index<3) save(activity,index);
            else if(index==3) selectSaved(activity);
            else if(index==4) share(activity);
            else if(index==5)importTheme(activity);
            else if(index==6)activity.startActivity(new Intent(activity,ThemeImportActivity.class).putExtra("haiagaru.material.zip",true));
            else if(index==7)activity.startActivity(new Intent(activity,ThemeImportActivity.class).putExtra("haiagaru.material.zip",true).putExtra("haiagaru.material.export",true));
            else {MaterialYouIconPack.clear(activity);EmojiFontFallback.refreshVisibleRows();}
        }).setNegativeButton("戻る",null).show();
    }
    static JSONObject snapshot(SharedPreferences prefs,int part) throws JSONException {
        JSONObject values=new JSONObject();
        for(String key:keys()) {
            boolean palette=defaultFor(key) instanceof String;
            if(part==1&&!palette||part==2&&palette) continue;
            values.put(key,palette?prefs.getString(key,""):prefs.getInt(key,(Integer)defaultFor(key)));
        }
        return new JSONObject().put("version",1).put("values",values);
    }
    static void validateTheme(JSONObject theme) throws JSONException {
        if(theme.optInt("version")!=1) throw new JSONException("非対応のテーマ形式");
        JSONObject values=theme.getJSONObject("values");
        java.util.Iterator<String> iterator=values.keys();
        while(iterator.hasNext()) {
            String key=iterator.next();Object value=values.get(key);
            if(!valid(key,value)) throw new JSONException("無効な設定: "+key);
        }
    }
    static void applyValues(Context context,JSONObject theme) throws JSONException {
        validateTheme(theme);
        JSONObject values=theme.getJSONObject("values");
        SharedPreferences.Editor edit=FeatureSwitches.prefs(context).edit();
        java.util.Iterator<String> iterator=values.keys();
        while(iterator.hasNext()) {
            String key=iterator.next();Object value=values.get(key);
            if(value instanceof String)edit.putString(key,(String)value);else edit.putInt(key,(Integer)value);
        }
        edit.apply();
    }
    static void apply(Activity activity,JSONObject theme) throws JSONException {
        applyValues(activity,theme);
        EmojiFontFallback.refreshVisibleRows();toast(activity,"テーマを適用しました");
    }
    private static JSONObject collection(Activity activity) {
        try { return new JSONObject(FeatureSwitches.prefs(activity).getString(SAVED,"{}")); }
        catch(JSONException e){return new JSONObject();}
    }
    private static void save(Activity activity,int part) {
        EditText name=new EditText(activity);name.setHint("テーマ名");name.setSingleLine();
        new HaiagaruDialog.Builder(activity).setTitle("テーマを保存").setView(name).setPositiveButton("保存",(dialog,index)->{
            String label=name.getText().toString().trim();
            if(label.isEmpty()||label.length()>80){toast(activity,"テーマ名を入力してください");return;}
            JSONObject items=collection(activity);
            try {
                if(items.length()>=100 && !items.has(label)){toast(activity,"テーマは100件まで保存できます");return;}
                items.put(label,snapshot(FeatureSwitches.prefs(activity),part));
                FeatureSwitches.prefs(activity).edit().putString(SAVED,items.toString()).apply();
                toast(activity,"テーマを保存しました");
            }catch(JSONException e){toast(activity,e.getMessage());}
        }).setNegativeButton("戻る",null).show();
    }
    private static void selectSaved(Activity activity) {
        JSONObject items=collection(activity);
        String[] names=new String[items.length()];java.util.Iterator<String> keys=items.keys();
        for(int i=0;i<names.length;i++)names[i]=keys.next();
        Arrays.sort(names);
        if(names.length==0){toast(activity,"保存したテーマがありません");return;}
        new HaiagaruDialog.Builder(activity).setTitle("保存テーマを適用").setItems(names,(dialog,index)->{
            try{apply(activity,items.getJSONObject(names[index]));}catch(JSONException e){toast(activity,e.getMessage());}
        }).setNegativeButton("戻る",null).show();
    }
    private static void share(Activity activity) {
        try {
            Intent intent=new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT,snapshot(FeatureSwitches.prefs(activity),0).toString());
            activity.startActivity(Intent.createChooser(intent,"テーマを共有"));
        }catch(JSONException e){toast(activity,e.getMessage());}
    }
    private static void importTheme(Activity activity) {
        EditText input=new EditText(activity);input.setHint("テーマのJSONを貼り付け");
        new HaiagaruDialog.Builder(activity).setTitle("テーマを読み込む").setView(input).setPositiveButton("適用",(dialog,index)->{
            try {
                String raw=input.getText().toString();
                if(raw.length()>65536)throw new JSONException("テーマが大きすぎます");
                apply(activity,new JSONObject(raw));
            }catch(JSONException error){toast(activity,error.getMessage());}
        }).setNegativeButton("戻る",null).show();
    }
    private static void toast(Activity activity,String message){Toast.makeText(activity,message,Toast.LENGTH_SHORT).show();}
}
