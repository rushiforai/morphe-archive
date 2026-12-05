package dev.rikunode.futatabi.ui;

import android.app.Activity;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeProvider;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

/** Shared, app-local semantics lease for the exact Futatter 3.1.1 Flutter bridge. */
public final class FlutterSemantics implements AutoCloseable {
    private static final Map<Object,Lease> leases=new WeakHashMap<>();
    private static final class Lease {
        final Object channel; int refs; boolean owned;
        Lease(Object channel){this.channel=channel;}
    }
    public static final class Node {
        public final int id,actions; public final String label; public final Rect bounds;
        Node(int id,int actions,String label,Rect bounds){
            this.id=id;this.actions=actions;this.label=label;this.bounds=bounds;
        }
    }
    private final View root;
    private final AccessibilityManager manager;
    private Object provider;
    private Lease lease;
    public FlutterSemantics(Activity a,View root){
        this.root=root;manager=a.getSystemService(AccessibilityManager.class);
    }
    public static Object field(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static Object find(View v)throws Exception{
        if(v==null)return null;
        if("G5.A".equals(v.getClass().getName())){
            Object p=field(v,"p");
            return p instanceof AccessibilityNodeProvider&&"io.flutter.view.h".equals(p.getClass().getName())?p:null;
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
    public Object provider(){return provider;}
    /** All callers run on the main thread. */
    public boolean ready()throws Exception{
        Object p=find(root);
        if(p!=provider){
            close();
            if(p!=null){
                Object channel=field(p,"b");
                if(channel==null||!"Q5.a".equals(channel.getClass().getName()))return false;
                provider=p;
                lease=leases.get(p);
                if(lease==null){lease=new Lease(channel);leases.put(p,lease);}
                lease.refs++;
            }
        }
        if(provider==null||lease==null)return false;
        if(manager!=null&&manager.isEnabled()){lease.owned=false;return true;}
        if(!lease.owned){
            delegate(lease.channel,field(provider,"v"));
            lease.channel.getClass().getMethod("e").invoke(lease.channel);
            lease.owned=true;
        }
        return true;
    }
    @Override public void close(){
        if(lease!=null&&--lease.refs==0){
            if(lease.owned&&(manager==null||!manager.isEnabled())){
                try{lease.channel.getClass().getMethod("d").invoke(lease.channel);delegate(lease.channel,null);}
                catch(Exception ignored){}
            }
            leases.remove(provider);
        }
        provider=null;lease=null;
    }
    private static boolean visible(Object n,Object tree)throws Exception{
        for(int i=0;n!=null&&i<64;i++){
            if((((Number)field(n,"c")).intValue()&8192)!=0)return false;
            if(n==tree)return true;
            n=field(n,"R");
        }
        return false;
    }
    public View hostView()throws Exception{
        return provider==null?null:(View)field(provider,"a");
    }
    public List<Node> snapshot()throws Exception{return snapshot(false);}
    public List<Node> snapshotActiveRoute()throws Exception{return snapshot(true);}
    private List<Node> snapshot(boolean activeRoute)throws Exception{
        List<Node> out=new ArrayList<>();
        if(provider==null||root==null||!root.isAttachedToWindow())return out;
        Object map=field(provider,"g");
        if(!(map instanceof Map))return out;
        Map<?,?> nodes=(Map<?,?>)map;
        Object tree=nodes.get(0);
        if(tree==null||nodes.size()>8192)return out;
        Object route=null;
        if(activeRoute){
            // The Flutter bridge updates this ordered route stack after each semantics frame.
            Object stack=field(provider,"p");
            if(!(stack instanceof List)||((List<?>)stack).isEmpty())return out;
            List<?> ids=(List<?>)stack;
            route=nodes.get(ids.get(ids.size()-1));
            if(route==null||!visible(route,tree))return out;
        }
        View v=(View)field(provider,"a");
        int[] pos=new int[2],rootPos=new int[2];
        v.getLocationOnScreen(pos);root.getLocationOnScreen(rootPos);
        Rect screen=new Rect();root.getGlobalVisibleRect(screen);
        for(Map.Entry<?,?> entry:nodes.entrySet()){
            Object n=entry.getValue();
            if(!(entry.getKey() instanceof Number)||n==null||!visible(n,tree)||
                    (activeRoute&&!visible(n,route)))continue;
            Rect raw=(Rect)field(n,"b0");
            if(raw==null||raw.isEmpty())continue;
            Rect r=new Rect(raw);r.offset(pos[0],pos[1]);
            if(!Rect.intersects(screen,r))continue;
            r.offset(-rootPos[0],-rootPos[1]);
            Object label=field(n,"p");
            out.add(new Node(((Number)entry.getKey()).intValue(),
                    ((Number)field(n,"d")).intValue(),label instanceof String?(String)label:"",r));
        }
        return out;
    }
    public boolean action(Node n,int rawAction,int androidAction){
        return n!=null&&(n.actions&rawAction)!=0&&provider instanceof AccessibilityNodeProvider&&
                ((AccessibilityNodeProvider)provider).performAction(n.id,androidAction,null);
    }
}
