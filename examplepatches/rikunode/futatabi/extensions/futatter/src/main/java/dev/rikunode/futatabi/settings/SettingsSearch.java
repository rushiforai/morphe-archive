package dev.rikunode.futatabi.settings;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import dev.rikunode.futatabi.ui.FlutterSemantics;
import java.text.Normalizer;
import java.util.*;

/** Native search controls in real reserved Flutter list space; all preferences
 * and category callbacks remain stock. Search never activates a leaf setting. */
final class SettingsSearch implements AutoCloseable {
    static final class Row {
        final String category,label;
        Row(String category,String label){this.category=category;this.label=label;}
        String display(){return label.equals(category)?category:label+"\n"+category;}
    }
    private final Activity activity;
    private final FrameLayout root;
    private final FlutterSemantics semantics;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final List<Row> index;
    private final Set<String> categories=new HashSet<>();
    private LinearLayout bar;
    private EditText input;
    private ListView results;
    private View highlight;
    private Rect area;
    private Row pending;
    private int tries,stage;
    private boolean closed;
    SettingsSearch(Activity a,List<Row> index){
        activity=a;root=a.findViewById(android.R.id.content);
        semantics=new FlutterSemantics(a,root);this.index=index;
        for(Row r:index)categories.add(r.category);
    }
    void start(){main.post(tick);}
    private int dp(float n){return Math.round(n*activity.getResources().getDisplayMetrics().density);}
    private boolean dark(){
        try{
            long m=activity.getSharedPreferences("FlutterSharedPreferences",0).getLong("flutter.themeMode",1L);
            if(m==0)return false;if(m==1||m==2)return true;
        }catch(RuntimeException ignored){}
        return (activity.getResources().getConfiguration().uiMode&0x30)==0x20;
    }
    private int bg(){return dark()?0xff1c2028:0xfffafafa;}
    private int fg(){return dark()?0xffeeeeee:0xff202124;}
    static String normalize(String s){
        return Normalizer.normalize(s,Normalizer.Form.NFKC).replace("\u200b","").toLowerCase(Locale.ROOT).trim();
    }
    static boolean match(Row r,String query){
        String value=normalize(r.category+" "+r.label);
        for(String term:normalize(query).split("\\s+"))if(!value.contains(term))return false;
        return true;
    }
    private static boolean label(String actual,String expected){
        String a=normalize(actual),e=normalize(expected);
        return a.equals(e)||a.startsWith(e+"\n")||a.startsWith(e+", ")||
                (expected.equals("非表示にしたスレ")&&a.startsWith(e+"("))||
                (expected.equals("二画面にする条件")&&a.startsWith(e+":"));
    }
    private FlutterSemantics.Node title(List<FlutterSemantics.Node> nodes,String t){
        for(FlutterSemantics.Node n:nodes)
            if(n.label.equals(t)&&n.bounds.top>=0&&n.bounds.bottom<=dp(150)&&n.bounds.width()<root.getWidth()*.8f)return n;
        return null;
    }
    private FlutterSemantics.Node row(List<FlutterSemantics.Node> nodes,String text,boolean tap){
        FlutterSemantics.Node found=null;
        for(FlutterSemantics.Node n:nodes){
            if(n.bounds.width()<root.getWidth()*.65f||!label(n.label,text)||(tap&&(n.actions&1)==0))continue;
            if(found!=null)return null; // ambiguous: do not dispatch to either
            found=n;
        }
        return found;
    }
    private boolean rootPage(List<FlutterSemantics.Node> nodes){
        if(title(nodes,"設定")==null)return false;
        int count=0;
        for(String c:categories)if(row(nodes,c,true)!=null&&++count>=2)return true;
        return false;
    }
    private Rect slot(List<FlutterSemantics.Node> nodes){
        FlutterSemantics.Node first=row(nodes,"デザイン",true),back=null;
        for(FlutterSemantics.Node n:nodes)if(n.label.equals("戻る")&&n.bounds.top>=0&&n.bounds.bottom<=dp(150))back=n;
        if(first==null||back==null)return null;
        int top=back.bounds.bottom+dp(2),bottom=first.bounds.top-dp(2);
        if(bottom-top<dp(45)||bottom-top>dp(100))return null;
        return new Rect(first.bounds.left+dp(8),top,first.bounds.right-dp(8),bottom);
    }
    private final Runnable tick=new Runnable(){@Override public void run(){
        if(closed)return;
        try{
            if(root==null||!root.isAttachedToWindow()||!activity.hasWindowFocus()||!semantics.ready()){
                hide();return;
            }
            List<FlutterSemantics.Node> nodes=semantics.snapshot();
            if(pending!=null){navigate(nodes);return;}
            if(!rootPage(nodes)){hide();return;}
            Rect next=slot(nodes);
            if(next==null){hide();return;}
            if(bar==null)show(next);
            else if(!next.equals(area)){area=new Rect(next);bar.setLayoutParams(params(area));positionResults();}
        }catch(Exception|LinkageError e){hide();pending=null;}
        finally{if(!closed)main.postDelayed(this,250);}
    }};
    private FrameLayout.LayoutParams params(Rect r){
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(r.width(),r.height());
        p.leftMargin=r.left;p.topMargin=r.top;return p;
    }
    private GradientDrawable rounded(){
        GradientDrawable d=new GradientDrawable();d.setColor(bg());d.setCornerRadius(dp(12));d.setStroke(dp(1),dark()?0xff56606f:0xffaaaaaa);return d;
    }
    private void show(Rect r){
        area=new Rect(r);
        LinearLayout line=new LinearLayout(activity);line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);line.setBackground(rounded());
        EditText e=new EditText(activity);e.setSingleLine(true);e.setTextColor(fg());e.setHintTextColor(dark()?0xffb4bdca:0xff606060);
        e.setHint("設定を検索");e.setTextSize(16);e.setPadding(dp(12),0,dp(8),0);
        e.setBackgroundColor(Color.TRANSPARENT);e.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        line.addView(e,new LinearLayout.LayoutParams(0,-1,1));
        TextView clear=new TextView(activity);clear.setText("×");clear.setTextSize(22);clear.setGravity(Gravity.CENTER);clear.setTextColor(fg());clear.setContentDescription("検索をクリア");
        clear.setOnClickListener(v->{e.setText("");e.clearFocus();hideKeyboard();});
        line.addView(clear,new LinearLayout.LayoutParams(dp(44),-1));
        root.addView(line,params(r));bar=line;input=e;
        e.addTextChangedListener(new TextWatcher(){
            @Override public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            @Override public void onTextChanged(CharSequence s,int st,int b,int c){render(s.toString());}
            @Override public void afterTextChanged(Editable x){}
        });
    }
    private void positionResults(){
        if(results==null||area==null)return;
        int height=Math.max(dp(80),root.getHeight()-area.bottom);
        results.setLayoutParams(params(new Rect(0,area.bottom,root.getWidth(),area.bottom+height)));
    }
    private void render(String query){
        if(query.trim().isEmpty()){removeResults();return;}
        ArrayList<Row> found=new ArrayList<>();
        ArrayList<String> labels=new ArrayList<>();
        for(Row r:index)if(match(r,query)){found.add(r);labels.add(r.display());}
        if(results==null){
            results=new ListView(activity);results.setBackgroundColor(bg());
            results.setDivider(new android.graphics.drawable.ColorDrawable(dark()?0xff39414d:0xffdddddd));results.setDividerHeight(dp(1));
            root.addView(results);positionResults();
        }
        if(labels.isEmpty())labels.add("一致する設定がありません");
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(activity,android.R.layout.simple_list_item_1,labels){
            @Override public View getView(int p,View v,ViewGroup parent){
                TextView t=(TextView)super.getView(p,v,parent);t.setTextColor(fg());t.setTextSize(16);
                t.setPadding(dp(16),dp(10),dp(16),dp(10));return t;
            }
        };
        results.setAdapter(adapter);
        results.setOnItemClickListener((a,v,p,id)->{
            if(p>=found.size())return;
            pending=found.get(p);tries=0;stage=0;hideKeyboard();hide();
        });
    }
    private void hideKeyboard(){
        if(input!=null){InputMethodManager m=activity.getSystemService(InputMethodManager.class);if(m!=null)m.hideSoftInputFromWindow(input.getWindowToken(),0);}
    }
    private void removeResults(){if(results!=null){root.removeView(results);results=null;}}
    private void hide(){
        removeResults();if(bar!=null){hideKeyboard();root.removeView(bar);bar=null;input=null;}area=null;
    }
    private boolean scroll(List<FlutterSemantics.Node> nodes,boolean forward){
        int bit=forward?16:32;
        FlutterSemantics.Node best=null;
        for(FlutterSemantics.Node n:nodes)
            if((n.actions&bit)!=0&&n.bounds.width()>root.getWidth()*.65f&&n.bounds.height()>dp(120)&&
               (best==null||n.bounds.height()>best.bounds.height()))best=n;
        return semantics.action(best,bit,forward?AccessibilityNodeInfo.ACTION_SCROLL_FORWARD:AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
    }
    private Rect nativeNg(View v){
        if(v instanceof TextView&&((TextView)v).getText().toString().startsWith("NG画像（画像NG）")){
            Rect r=new Rect();if(!v.getGlobalVisibleRect(r))return null;
            int[] p=new int[2];root.getLocationOnScreen(p);r.offset(-p[0],-p[1]);return r;
        }
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){Rect r=nativeNg(g.getChildAt(i));if(r!=null)return r;}}
        return null;
    }
    private void navigate(List<FlutterSemantics.Node> nodes){
        Row r=pending;if(r==null)return;
        if(++tries>20){pending=null;Toast.makeText(activity,"該当項目を表示できませんでした",Toast.LENGTH_SHORT).show();return;}
        if(stage==0){
            if(!rootPage(nodes))return;
            FlutterSemantics.Node target=row(nodes,r.category,true);
            if(target!=null&&semantics.action(target,1,AccessibilityNodeInfo.ACTION_CLICK)){stage=1;tries=0;return;}
            scroll(nodes,true);return;
        }
        if(title(nodes,r.category)==null)return;
        if(r.label.equals(r.category)){pending=null;return;}
        if(r.label.equals("NG画像（画像NG）")){
            Rect rect=nativeNg(root);if(rect!=null){mark(rect);pending=null;return;}
        }
        FlutterSemantics.Node target=row(nodes,r.label,false);
        if(target!=null){
            Rect b=target.bounds;
            if(b.top>=dp(100)&&b.bottom<=root.getHeight()-dp(8)){mark(b);pending=null;return;}
            if((target.actions&256)!=0&&semantics.action(target,256,AccessibilityNodeInfo.AccessibilityAction.ACTION_SHOW_ON_SCREEN.getId()))return;
        }
        if(!scroll(nodes,true)){pending=null;Toast.makeText(activity,"設定カテゴリを開きました",Toast.LENGTH_SHORT).show();}
    }
    private void mark(Rect r){
        if(highlight!=null)root.removeView(highlight);
        View v=new View(activity);GradientDrawable d=new GradientDrawable();d.setColor(Color.TRANSPARENT);
        d.setCornerRadius(dp(8));d.setStroke(dp(2),0xff60a5fa);v.setBackground(d);
        v.setClickable(false);v.setFocusable(false);v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(v,params(r));highlight=v;
        main.postDelayed(()->{if(highlight==v){root.removeView(v);highlight=null;}},1800);
    }
    @Override public void close(){
        closed=true;main.removeCallbacksAndMessages(null);pending=null;hide();
        if(highlight!=null){root.removeView(highlight);highlight=null;}
        semantics.close();
    }
}
