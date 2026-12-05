package dev.rikunode.futatabi.imageng;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.Rect;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import dev.rikunode.futatabi.ui.FlutterSemantics;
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
    private Object provider;
    private final FlutterSemantics semantics;
    private LinearLayout rows;
    private Rect current;
    private int kind,count=-1;
    private final Runnable register,manage;
    ImageNgInlineRows(Activity a,Runnable register,Runnable manage){
        activity=a;this.register=register;this.manage=manage;
        root=a.findViewById(android.R.id.content);
        semantics=new FlutterSemantics(a,root);
    }
    private static Object field(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private void release(){semantics.close();provider=null;}
    private boolean ready()throws Exception{
        boolean ready=semantics.ready();provider=semantics.provider();return ready;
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
    // Material-style 24dp monochrome glyphs. Draw in the stock secondary icon color,
    // without adding a separate focus target or altering the click handler.
    private static final class MenuIcon extends Drawable {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path=new Path();
        private final boolean manage;
        MenuIcon(boolean manage,int color){this.manage=manage;paint.setColor(color);}
        @Override public void draw(Canvas c){
            int save=c.save();
            c.translate(getBounds().left,getBounds().top);
            c.scale(getBounds().width()/24f,getBounds().height()/24f);
            path.reset();
            paint.setStyle(Paint.Style.FILL);
            // Image frame with mountains; registration has a plus, management
            // uses a second stacked frame. Negative space matches Material icons.
            if(manage){
                path.moveTo(2,6);path.lineTo(4,6);path.lineTo(4,20);
                path.lineTo(18,20);path.lineTo(18,22);path.lineTo(2,22);path.close();
                c.drawPath(path,paint);
            }
            path.reset();path.setFillType(Path.FillType.EVEN_ODD);
            if(manage){
                path.addRoundRect(6,2,22,18,2,2,Path.Direction.CW);
                path.moveTo(8,15);path.lineTo(12,10);path.lineTo(15,13);
                path.lineTo(17,11);path.lineTo(20,15);path.close();
                path.addCircle(17,6,1.5f,Path.Direction.CW);
            }else{
                path.addRoundRect(2,3,17,16,2,2,Path.Direction.CW);
                path.moveTo(4,14);path.lineTo(8,9);path.lineTo(11,12);
                path.lineTo(13,10);path.lineTo(15,14);path.close();
                path.addCircle(13,7,1.5f,Path.Direction.CW);
            }
            c.drawPath(path,paint);
            if(!manage){
                c.drawRect(18,14,20,22,paint);
                c.drawRect(15,17,23,19,paint);
            }
            c.restoreToCount(save);
        }
        @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    private TextView row(String label,Runnable click,int icon){
        TextView v=new TextView(activity);
        v.setText(label);v.setTextSize(TypedValue.COMPLEX_UNIT_SP,16);
        ImageNgStyle style=new ImageNgStyle(activity);
        style.text(v,16,style.foreground,true);
        v.setIncludeFontPadding(false);
        v.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        v.setPadding(dp(16),0,dp(16),0);
        if(icon!=0){
            Drawable d=new MenuIcon(icon==2,style.secondary);
            d.setBounds(0,0,dp(24),dp(24));
            v.setCompoundDrawablesRelative(d,null,null,null);
            v.setCompoundDrawablePadding(dp(16));
        }
        v.setClickable(true);v.setFocusable(true);
        v.setBackground(style.ripple());
        v.setOnClickListener(x->{hide();click.run();});
        return v;
    }
    private void show(int type,Rect area,int ruleCount){
        if(rows!=null&&type==kind&&area.equals(current)&&count==ruleCount)return;
        hide();
        LinearLayout column=new LinearLayout(activity);column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(Color.TRANSPARENT);
        if(type==1){
            column.addView(row("画像NG登録",register,1),new LinearLayout.LayoutParams(-1,0,1));
            column.addView(row("画像NG管理",manage,2),new LinearLayout.LayoutParams(-1,0,1));
        }else{
            String label="NG画像（画像NG）"+(ruleCount>=0?"　"+ruleCount+"件":"");
            column.addView(row(label,manage,0),new LinearLayout.LayoutParams(-1,-1));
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
