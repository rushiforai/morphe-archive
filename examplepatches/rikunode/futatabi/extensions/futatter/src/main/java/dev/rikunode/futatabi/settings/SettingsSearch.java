package dev.rikunode.futatabi.settings;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewTreeObserver;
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

/** Native controls hosted by the FlutterView in its reserved list slot.
 * The active Flutter route and pre-dispatch input hooks own their lifetime. */
public final class SettingsSearch implements AutoCloseable {
    private static SettingsSearch current;
    private static final long SETTLE_MS=350;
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
    private Rect area,candidate;
    private FrameLayout host;
    private long notBefore;
    private boolean touching,backGesture;
    private Row pending;
    private int tries,stage;
    private boolean closed;
    SettingsSearch(Activity a,List<Row> index){
        activity=a;root=a.findViewById(android.R.id.content);
        semantics=new FlutterSemantics(a,root);this.index=index;
        for(Row r:index)categories.add(r.category);
    }
    void start(){current=this;if(root!=null)root.getViewTreeObserver().addOnWindowFocusChangeListener(focus);main.post(tick);}
    // Injected into the stock Flutter embedding. Calls occur on its UI thread.
    public static void semanticsUpdated(Object provider){
        SettingsSearch s=current;
        if(s!=null&&s.semantics.provider()==provider)s.refresh();
    }
    public static void flutterTouch(View view,MotionEvent event){
        SettingsSearch s=current;if(s==null||s.host!=view)return;
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){s.touching=true;s.suspend();}
        else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){s.touching=false;s.suspend();s.refresh();}
    }
    public static void backStart(Activity a){SettingsSearch s=current;if(s!=null&&s.activity==a){s.backGesture=true;s.suspend();}}
    public static void backEnd(Activity a){SettingsSearch s=current;if(s!=null&&s.activity==a){s.backGesture=false;s.suspend();s.refresh();}}
    public static void flutterAction(Object provider,int nodeId,int action){
        SettingsSearch s=current;
        if(s!=null&&s.semantics.provider()==provider&&(action==16||action==32||action==4096||action==8192)){
            s.suspend();s.refresh();
        }
    }
    private final ViewTreeObserver.OnWindowFocusChangeListener focus=hasFocus->{
        if(!hasFocus){touching=false;backGesture=false;suspend();}else refresh();
    };
    private void suspend(){
        notBefore=SystemClock.uptimeMillis()+SETTLE_MS;candidate=null;main.removeCallbacks(mount);
        hide();removeHighlight();
    }
    private int dp(float n){return Math.round(n*activity.getResources().getDisplayMetrics().density);}
    private boolean dark(){
        try{
            long m=activity.getSharedPreferences("FlutterSharedPreferences",0).getLong("flutter.themeMode",1L);
            if(m==0)return false;if(m==1||m==2)return true;
        }catch(RuntimeException ignored){}
        return (activity.getResources().getConfiguration().uiMode&0x30)==0x20;
    }
    private int bg(){
        try{if(activity.getSharedPreferences("FlutterSharedPreferences",0).getLong("flutter.themeMode",1L)==2)return Color.BLACK;}catch(RuntimeException ignored){}
        return dark()?0xff111418:0xfff8f9ff;
    }
    private int fg(){return dark()?0xffe1e2e8:0xff191c20;}
    private int dividerColor(){return dark()?0xff43474e:0xffc3c7cf;}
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
        // Two existing 30dp spacers; exclude the toolbar's bottom inset.
        int bottom=first.bounds.top,top=bottom-dp(60);
        if(top<back.bounds.bottom-dp(1)||top>back.bounds.bottom+dp(12)||
                Math.abs(first.bounds.left)>dp(1)||Math.abs(first.bounds.right-root.getWidth())>dp(1)||bottom>root.getHeight())return null;
        return new Rect(first.bounds.left,top,first.bounds.right,bottom);
    }
    private final Runnable tick=new Runnable(){@Override public void run(){
        if(closed)return;
        try{
            if(root==null||!root.isAttachedToWindow()||!activity.hasWindowFocus()){hide();return;}
            Object before=semantics.provider();
            if(!semantics.ready()){hide();return;}
            View view=semantics.hostView();
            if(!(view instanceof FrameLayout)){hide();return;}
            if(host!=view||before!=semantics.provider()){hide();host=(FrameLayout)view;refresh();}
            if(pending!=null){navigate(semantics.snapshotActiveRoute());if(pending==null)refresh();}
        }catch(Exception|LinkageError e){hide();pending=null;}
        finally{if(!closed)main.postDelayed(this,250);}
    }};
    private Rect eligible()throws Exception{
        if(closed||pending!=null||touching||backGesture||host==null||!host.isAttachedToWindow()||!activity.hasWindowFocus())return null;
        List<FlutterSemantics.Node> nodes=semantics.snapshotActiveRoute();
        return rootPage(nodes)?slot(nodes):null;
    }
    private void refresh(){
        if(closed)return;
        try{
            Rect next=eligible();
            if(next==null){candidate=null;main.removeCallbacks(mount);hide();return;}
            if(bar!=null&&next.equals(area))return;
            if(bar!=null)hide();
            if(!next.equals(candidate)){
                candidate=new Rect(next);notBefore=SystemClock.uptimeMillis()+SETTLE_MS;
                main.removeCallbacks(mount);main.postAtTime(mount,notBefore);
            }
        }catch(Exception|LinkageError e){candidate=null;main.removeCallbacks(mount);hide();}
    }
    private final Runnable mount=new Runnable(){@Override public void run(){
        try{
            Rect next=eligible();
            if(next==null||!next.equals(candidate)){candidate=null;hide();refresh();return;}
            if(SystemClock.uptimeMillis()<notBefore){main.postAtTime(this,notBefore);return;}
            if(bar==null)show(next);
        }catch(Exception|LinkageError e){candidate=null;hide();}
    }};
    private FrameLayout.LayoutParams params(Rect r){
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(r.width(),r.height());
        p.leftMargin=r.left;p.topMargin=r.top;return p;
    }
    private FrameLayout.LayoutParams hostParams(Rect r){
        FrameLayout.LayoutParams p=params(r);int[] h=new int[2],o=new int[2];
        host.getLocationOnScreen(h);root.getLocationOnScreen(o);p.leftMargin+=o[0]-h[0];p.topMargin+=o[1]-h[1];return p;
    }
    private LayerDrawable searchRowBackground(){
        // Leave the actual Flutter settings surface visible. Only draw the list separator.
        LayerDrawable d=new LayerDrawable(new android.graphics.drawable.Drawable[]{
                new ColorDrawable(Color.TRANSPARENT),new ColorDrawable(dividerColor())});
        d.setLayerHeight(1,dp(1));d.setLayerGravity(1,Gravity.BOTTOM|Gravity.FILL_HORIZONTAL);
        return d;
    }
    private void show(Rect r){
        area=new Rect(r);
        LinearLayout line=new LinearLayout(activity);line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);line.setBackground(searchRowBackground());
        line.setElevation(0);line.setStateListAnimator(null);line.setPadding(dp(16),0,dp(8),0);
        // Same icon column and label start as the stock settings ListTiles (16 + 24 + 16dp).
        View icon=new View(activity){
            private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas c){
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(dark()?0xffc3c7ce:0xff43474e);
                c.drawCircle(dp(10),dp(10),dp(6),paint);c.drawLine(dp(14.5f),dp(14.5f),dp(20),dp(20),paint);
            }
        };
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconParams=new LinearLayout.LayoutParams(dp(24),dp(24));iconParams.rightMargin=dp(16);
        line.addView(icon,iconParams);
        EditText e=new EditText(activity);e.setSingleLine(true);e.setTextColor(dark()?0xffe1e2e8:0xff191c20);e.setHintTextColor(dark()?0xffc3c7ce:0xff43474e);
        try{e.setTypeface(Typeface.createFromAsset(activity.getAssets(),"flutter_assets/assets/fonts/Noto_Sans_JP/NotoSansJP-Regular.otf"));}catch(RuntimeException ignored){}
        e.setHint("設定を検索");e.setTextSize(16);e.setIncludeFontPadding(false);e.setGravity(Gravity.CENTER_VERTICAL);e.setPadding(0,0,dp(8),0);
        e.setBackground(null);e.setBackgroundTintList(null);e.setElevation(0);e.setStateListAnimator(null);
        e.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        line.addView(e,new LinearLayout.LayoutParams(0,-1,1));
        TextView clear=new TextView(activity);clear.setText("×");clear.setTextSize(22);clear.setGravity(Gravity.CENTER);clear.setTextColor(dark()?0xffc3c7ce:0xff43474e);clear.setContentDescription("検索をクリア");
        clear.setVisibility(View.INVISIBLE);
        clear.setOnClickListener(v->{e.setText("");e.clearFocus();hideKeyboard();});
        line.addView(clear,new LinearLayout.LayoutParams(dp(44),-1));
        host.addView(line,hostParams(r));bar=line;input=e;
        e.addTextChangedListener(new TextWatcher(){
            @Override public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            @Override public void onTextChanged(CharSequence s,int st,int b,int c){clear.setVisibility(s.length()==0?View.INVISIBLE:View.VISIBLE);render(s.toString());}
            @Override public void afterTextChanged(Editable x){}
        });
    }
    private void positionResults(){
        if(results==null||area==null)return;
        int height=Math.max(dp(80),root.getHeight()-area.bottom);
        results.setLayoutParams(hostParams(new Rect(0,area.bottom,root.getWidth(),area.bottom+height)));
    }
    private void render(String query){
        if(query.trim().isEmpty()){removeResults();return;}
        ArrayList<Row> found=new ArrayList<>();
        ArrayList<String> labels=new ArrayList<>();
        for(Row r:index)if(match(r,query)){found.add(r);labels.add(r.display());}
        if(results==null){
            results=new ListView(activity);results.setBackgroundColor(bg());
            results.setDivider(new ColorDrawable(dividerColor()));results.setDividerHeight(dp(1));
            host.addView(results);positionResults();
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
    private static void detach(View v){if(v!=null&&v.getParent() instanceof ViewGroup)((ViewGroup)v.getParent()).removeView(v);}
    private void removeResults(){if(results!=null){detach(results);results=null;}}
    private void hide(){
        removeResults();if(bar!=null){hideKeyboard();detach(bar);bar=null;input=null;}area=null;
    }
    private void removeHighlight(){if(highlight!=null){detach(highlight);highlight=null;}}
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
        removeHighlight();
        View v=new View(activity);GradientDrawable d=new GradientDrawable();d.setColor(Color.TRANSPARENT);
        d.setCornerRadius(dp(8));d.setStroke(dp(2),0xff60a5fa);v.setBackground(d);
        v.setClickable(false);v.setFocusable(false);v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        if(host==null)return;
        host.addView(v,hostParams(r));highlight=v;
        main.postDelayed(()->{if(highlight==v)removeHighlight();},1800);
    }
    @Override public void close(){
        closed=true;if(current==this)current=null;
        if(root!=null&&root.getViewTreeObserver().isAlive())root.getViewTreeObserver().removeOnWindowFocusChangeListener(focus);
        main.removeCallbacksAndMessages(null);pending=null;hide();removeHighlight();
        semantics.close();host=null;
    }
}
