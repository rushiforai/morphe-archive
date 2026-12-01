package dev.rikunode.futatabi.imageng;

import android.app.Activity;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Map;

/** Isolated test of the stock Flutter semantic TAP action, without coordinates. */
public final class NgCatalogRefreshProbe {
    private NgCatalogRefreshProbe() {}

    private static AccessibilityNodeProvider find(View view)throws Exception {
        if(view.getClass().getName().equals("G5.A")){
            Field f=view.getClass().getDeclaredField("p");
            f.setAccessible(true);
            Object p=f.get(view);
            if(p instanceof AccessibilityNodeProvider&&p.getClass().getName().equals("io.flutter.view.h"))
                return (AccessibilityNodeProvider)p;
        }
        AccessibilityNodeProvider p=view.getAccessibilityNodeProvider();
        if(p!=null && p.getClass().getName().equals("io.flutter.view.h"))return p;
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int n=0;n<group.getChildCount();n++){
                p=find(group.getChildAt(n));if(p!=null)return p;
            }
        }
        return null;
    }

    private static Object get(Object target,String name)throws Exception {
        Field f=target.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(target);
    }
    private static void delegate(Object channel,Object listener)throws Exception {
        for(java.lang.reflect.Method m:channel.getClass().getMethods())
            if(m.getName().equals("g")&&m.getParameterTypes().length==1&&
                m.getParameterTypes()[0].getName().equals("Q5.a$b")){
                m.invoke(channel,listener);return;
            }
        throw new IllegalStateException("delegate missing");
    }
    public static final class Lease implements AutoCloseable {
        final Activity activity;final Object channel;final boolean enabledByProbe;
        Lease(Activity a,Object c,boolean enabled){activity=a;channel=c;enabledByProbe=enabled;}
        @Override public void close()throws Exception {
            android.view.accessibility.AccessibilityManager manager=activity.getSystemService(android.view.accessibility.AccessibilityManager.class);
            if(enabledByProbe&&!manager.isEnabled()){
                channel.getClass().getMethod("d").invoke(channel);
                delegate(channel,null);
            }
        }
    }
    public static Lease begin(Activity a)throws Exception {
        if(!"com.nanasaki.ftutter.videogate".equals(a.getPackageName()))throw new IllegalStateException("isolated clone only");
        AccessibilityNodeProvider provider=find(a.getWindow().getDecorView());
        if(provider==null)throw new IllegalStateException("no Flutter bridge");
        Object channel=get(provider,"b");
        if(!channel.getClass().getName().equals("Q5.a"))throw new IllegalStateException("wrong channel");
        android.view.accessibility.AccessibilityManager manager=a.getSystemService(android.view.accessibility.AccessibilityManager.class);
        boolean enable=!manager.isEnabled();
        Lease lease=new Lease(a,channel,enable);
        if(enable){
            try{delegate(channel,get(provider,"v"));channel.getClass().getMethod("e").invoke(channel);}
            catch(Exception e){lease.close();throw e;}
        }
        return lease;
    }

    private static boolean label(CharSequence text) {
        return text!=null&&"更新".contentEquals(text);
    }

    /** Main thread only; never run from a generic background observer. */
    public static boolean refresh(Activity a,android.os.Bundle evidence)throws Exception {
        if(!"com.nanasaki.ftutter.videogate".equals(a.getPackageName())||
                a.isFinishing()||a.isDestroyed()||!a.hasWindowFocus()){
            evidence.putString("refresh_guard","activity");return false;
        }
        AccessibilityNodeProvider provider=find(a.getWindow().getDecorView());
        if(provider==null){evidence.putString("refresh_guard","provider");return false;}
        Field field=provider.getClass().getDeclaredField("g");
        if(!Map.class.isAssignableFrom(field.getType()))return false;
        field.setAccessible(true);
        Object value=field.get(provider);
        if(!(value instanceof Map))return false;
        Map<?,?> map=(Map<?,?>)value;
        evidence.putInt("refresh_semantic_nodes",map.size());
        if(!map.containsKey(0)||map.size()>8192){evidence.putString("refresh_guard","map");return false;}
        Integer selected=null;
        int labels=0,eligible=0;
        Rect bounds=new Rect();
        Rect screen=new Rect();
        a.getWindow().getDecorView().getGlobalVisibleRect(screen);
        for(Object id:new ArrayList<>(map.keySet())){
            if(!(id instanceof Integer)||(Integer)id<0||(Integer)id>=65536)continue;
            AccessibilityNodeInfo node=provider.createAccessibilityNodeInfo((Integer)id);
            if(node==null)continue;
            try{
                node.getBoundsInScreen(bounds);
                if(!label(node.getText())&&!label(node.getContentDescription()))continue;
                labels++;
                if(!node.isVisibleToUser()||!node.isEnabled()||!node.isClickable()||
                   !Rect.intersects(bounds,screen)||
                   !node.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK))continue;
                eligible++;
                selected=(Integer)id;
            }finally{node.recycle();}
        }
        evidence.putInt("refresh_exact_labels",labels);
        evidence.putInt("refresh_eligible_nodes",eligible);
        if(eligible!=1){evidence.putString("refresh_guard","not unique");return false;}
        boolean accepted=provider.performAction(selected,AccessibilityNodeInfo.ACTION_CLICK,null);
        evidence.putString("refresh_guard",accepted?"accepted":"rejected");
        return accepted;
    }
}
