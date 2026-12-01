package dev.rikunode.futatabi.imageng;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Native controls occupy actual spacers in the stock Flutter lists. Only
 * recognized, adjacent, visible stock rows are anchors. No input dispatch to
 * stock actions and no system accessibility setting changes.
 */
final class ImageNgInlineRows {
    private final Activity activity;
    private final FrameLayout root;
    private Object provider,channel;
    private boolean leased;
    private LinearLayout rows;
    private Rect current;
    private int kind,count=-1;
    private final Runnable register,manage;
    private final AccessibilityManager manager;
    ImageNgInlineRows(Activity a,Runnable register,Runnable manage){
        activity=a;this.register=register;this.manage=manage;
        root=a.findViewById(android.R.id.content);
        manager=a.getSystemService(AccessibilityManager.class);
    }
    private static Object field(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static Object find(View v)throws Exception{
        if("G5.A".equals(v.getClass().getName())){
            Object p=field(v,"p");
            return p!=null&&"io.flutter.view.h".equals(p.getClass().getName())?p:null;
        }
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++){
                Object p=find(g.getChildAt(i));if(p!=null)return p;
            }
        }
        return null;
    }
    private static void delegate(Object c,Object listener)throws Exception{
        for(Method m:c.getClass().getMethods()){
            if(m.getName().equals("g")&&m.getParameterTypes().length==1&&
                    m.getParameterTypes()[0].getName().equals("Q5.a$b")){
                m.invoke(c,listener);return;
            }
        }
        throw new IllegalStateException("Flutter semantics delegate unavailable");
    }
    private void release(){
        if(leased&&channel!=null&&(manager==null||!manager.isEnabled())){
            try{channel.getClass().getMethod("d").invoke(channel);delegate(channel,null);}
            catch(Exception ignored){}
        }
        leased=false;provider=null;channel=null;
    }
    private boolean ready()throws Exception{
        Object p=find(root);
        if(p!=provider){
            release();provider=p;
            if(p!=null)channel=field(p,"b");
        }
        if(provider==null||channel==null||!"Q5.a".equals(channel.getClass().getName()))return false;
        if(manager!=null&&manager.isEnabled()){leased=false;return true;}
        if(!leased){
            delegate(channel,field(provider,"v"));
            channel.getClass().getMethod("e").invoke(channel);
            leased=true;
        }
        return true;
    }
    private static final String[] ANCHORS={"スレッドを非表示","NGタイトルに追加","履歴から削除","タブに追加",
        "NGタイトル","NGワード","NGID・IP","NGの設定"};
    private static String anchor(Object label){
        if(!(label instanceof String))return null;
        String s=(String)label;
        for(String a:ANCHORS)if(s.equals(a)||s.startsWith(a+"\n")||s.startsWith(a+", "))return a;
        return null;
    }
    private static boolean visible(Object n,Object root)throws Exception{
        for(int i=0;n!=null&&i<64;i++){
            // Flutter SemanticsFlag.isHidden = 8192. Inspect all ancestors.
            if((((Number)field(n,"c")).intValue()&8192)!=0)return false;
            if(n==root)return true;
            n=field(n,"R");
        }
        return false;
    }
    private Map<String,Rect> anchors()throws Exception{
        Map<String,Rect> out=new HashMap<>();
        Object map=field(provider,"g");
        if(!(map instanceof Map))return out;
        Map<?,?> nodes=(Map<?,?>)map;
        Object tree=nodes.get(0);
        if(tree==null||nodes.size()>8192)return out;
        View view=(View)field(provider,"a");
        int[] pos=new int[2];view.getLocationOnScreen(pos);
        Rect screen=new Rect();root.getGlobalVisibleRect(screen);
        int[] rootPos=new int[2];root.getLocationOnScreen(rootPos);
        java.util.HashSet<String> duplicates=new java.util.HashSet<>();
        for(Object n:nodes.values()){
            String a=anchor(field(n,"p"));
            if(a==null||!visible(n,tree))continue;
            Rect raw=(Rect)field(n,"b0");
            if(raw==null||raw.isEmpty())continue;
            Rect r=new Rect(raw);r.offset(pos[0],pos[1]);
            if(!Rect.intersects(screen,r))continue;
            if(out.containsKey(a)){duplicates.add(a);continue;}
            r.offset(-rootPos[0],-rootPos[1]);out.put(a,r);
        }
        for(String a:duplicates)out.remove(a);
        return out;
    }
    private int dp(float n){return Math.round(n*activity.getResources().getDisplayMetrics().density);}
    private Rect gap(Rect before,Rect after,int minimum,boolean menu){
        if(before==null||after==null||before.width()<dp(160))return null;
        int height=after.top-before.bottom;
        if(height<dp(minimum)||height>dp(300))return null;
        if(menu&&(Math.abs(before.left-after.left)>dp(4)||Math.abs(before.right-after.right)>dp(4)))return null;
        Rect r=new Rect(before.left,before.bottom,before.right,after.top);
        return r.left>=0&&r.top>=0&&r.right<=root.getWidth()&&r.bottom<=root.getHeight()?r:null;
    }
    /** 1: menu; 2: settings; 0: neither. Main thread only. */
    int update(int ruleCount){
        if(root==null||!root.isAttachedToWindow()||!activity.hasWindowFocus()){
            hide();return 0;
        }
        try{
            if(!ready()){hide();return 0;}
            Map<String,Rect> a=anchors();
            Rect menu=a.containsKey("スレッドを非表示")&&a.containsKey("タブに追加")?
                gap(a.get("NGタイトルに追加"),a.get("履歴から削除"),76,true):null;
            if(menu!=null){show(1,menu,ruleCount);return 1;}
            Rect setting=a.containsKey("NGタイトル")&&a.containsKey("NGワード")?
                gap(a.get("NGID・IP"),a.get("NGの設定"),38,false):null;
            if(setting!=null){show(2,setting,ruleCount);return 2;}
        }catch(Exception|LinkageError ignored){}
        hide();return 0;
    }
    private boolean dark(){
        try{
            long mode=activity.getSharedPreferences("FlutterSharedPreferences",Context.MODE_PRIVATE).getLong("flutter.themeMode",1L);
            if(mode==1)return true;
            if(mode==0)return false;
        }catch(RuntimeException ignored){}
        return (activity.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
    }
    private TextView row(String label,Runnable click){
        TextView v=new TextView(activity);
        v.setText(label);v.setTextSize(TypedValue.COMPLEX_UNIT_SP,16);
        v.setTextColor(dark()?0xffeeeeee:0xff202124);
        v.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        v.setPadding(dp(16),0,dp(16),0);
        v.setClickable(true);v.setFocusable(true);
        TypedValue value=new TypedValue();
        if(activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground,value,true))
            v.setBackgroundResource(value.resourceId);
        v.setOnClickListener(x->{hide();click.run();});
        return v;
    }
    private void show(int type,Rect area,int ruleCount){
        if(rows!=null&&type==kind&&area.equals(current)&&count==ruleCount)return;
        hide();
        LinearLayout column=new LinearLayout(activity);column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(Color.TRANSPARENT);
        if(type==1){
            column.addView(row("画像NG登録",register),new LinearLayout.LayoutParams(-1,0,1));
            column.addView(row("画像NG管理",manage),new LinearLayout.LayoutParams(-1,0,1));
        }else{
            String label="NG画像（画像NG）"+(ruleCount>=0?"　"+ruleCount+"件":"");
            column.addView(row(label,manage),new LinearLayout.LayoutParams(-1,-1));
        }
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(area.width(),area.height());
        lp.leftMargin=area.left;lp.topMargin=area.top;
        root.addView(column,lp);rows=column;current=new Rect(area);kind=type;count=ruleCount;
    }
    void hide(){
        if(rows!=null){root.removeView(rows);rows=null;}
        current=null;kind=0;
    }
    void close(){hide();release();}
}
