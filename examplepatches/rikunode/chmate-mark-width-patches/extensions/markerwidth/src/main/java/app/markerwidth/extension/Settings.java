package app.markerwidth.extension;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;

/** Adds a real Preference to the host model, not a view spliced into a recycled row. */
public final class Settings {
    private Settings() {}
    private static final String TITLE="Haiagaru追加パッチ", SUMMARY="左帯の太さ";
    private static final WeakHashMap<View,Observer> active=new WeakHashMap<>();
    private static String adder(){ return "unbound"; } // Resolved at patch time from stock AndroidX, independently of Haiagaru.
    public static void bind(Activity a) { try {
        View decor=a.getWindow().getDecorView(); if(active.containsKey(decor))return;
        Observer o=new Observer(a,decor); active.put(decor,o); decor.getViewTreeObserver().addOnGlobalLayoutListener(o); o.onGlobalLayout();
    } catch(RuntimeException | LinkageError ignored) {} }
    public static void unbind(Activity a){ try {View d=a.getWindow().getDecorView(); Observer o=active.remove(d);
        if(o!=null) {d.removeCallbacks(o); if(d.getViewTreeObserver().isAlive())d.getViewTreeObserver().removeOnGlobalLayoutListener(o);}
    }catch(RuntimeException | LinkageError ignored){} }
    private static String norm(Object v){return v instanceof CharSequence ? v.toString().replace(" ","").replace("　","") : "";}
    private static boolean anchor(Object value){String x=norm(value);return "Haiagaru設定".equals(x)||"HaiagaruSettings".equalsIgnoreCase(x);}
    private static View findVisible(View v){if(v.getVisibility()!=View.VISIBLE)return null;
        if(v instanceof TextView&&anchor(((TextView)v).getText()))return v;
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int j=0;j<g.getChildCount();j++){View r=findVisible(g.getChildAt(j));if(r!=null)return r;}}return null; }
    private static final class Observer implements Runnable,ViewTreeObserver.OnGlobalLayoutListener {
        final WeakReference<Activity> a; final WeakReference<View>d; boolean queued; WeakReference<Object> attempted=new WeakReference<>(null);
        Observer(Activity a,View d){this.a=new WeakReference<>(a);this.d=new WeakReference<>(d);}
        public void onGlobalLayout(){try{View root=d.get(); if(root!=null&&!queued){queued=true;root.post(this);}}catch(RuntimeException ignored){}}
        public void run(){ queued=false;Activity host=a.get();View root=d.get(); if(host==null||root==null||host.isFinishing()||host.isDestroyed()||active.get(root)!=this)return;
            try {View tv=findVisible(root); if(tv==null)return; ClassLoader cl=host.getClassLoader(); Class<?> pref=cl.loadClass("androidx.preference.Preference"), group=cl.loadClass("androidx.preference.PreferenceGroup"),rv=cl.loadClass("androidx.recyclerview.widget.RecyclerView");
                for(View v=tv; v.getParent() instanceof View;) {v=(View)v.getParent();if(!rv.isInstance(v))continue;
                    Object model=findGroup(v,rv,group);
                    if(model!=null&&attempted.get()!=model && insert(model,pref,group,host))attempted=new WeakReference<>(model); return;}
            }catch(ReflectiveOperationException | RuntimeException | LinkageError ignored){} }
    }
    private static List<Field> fields(Class<?> type,Class<?> exclusive){ArrayList<Field> out=new ArrayList<>();for(Class<?> c=type;c!=null&&c!=exclusive;c=c.getSuperclass())for(Field f:c.getDeclaredFields())if(!Modifier.isStatic(f.getModifiers()))out.add(f);return out;}
    private static Object read(Field f,Object o)throws IllegalAccessException {f.setAccessible(true); return f.get(o);}
    private static Object findGroup(View recycler,Class<?> rv,Class<?> group)throws ReflectiveOperationException{
        // R8 can remove an adapter's EnclosingClass annotation. Match the immutable
        // structure instead: a direct RecyclerView collaborator holding a typed
        // PreferenceGroup. Don't follow arbitrary references or modify other adapters.
        Set<Object> possible=Collections.newSetFromMap(new IdentityHashMap<>());
        for(Field f:fields(rv,ViewGroup.class)) {
            Class<?> t=f.getType(); if(t.isArray()||t.isPrimitive()||t.getClassLoader()==null||View.class.isAssignableFrom(t))continue;
            Object holder=read(f,recycler);if(holder==null)continue;
            for(Field g:fields(holder.getClass(), Object.class))if(group.isAssignableFrom(g.getType())) {
                Object model=read(g,holder);if(model!=null)possible.add(model);
            }
        } return possible.size()==1?possible.iterator().next():null;
    }
    private static List<?> rows(Object model,Class<?> group,Class<?> pref)throws ReflectiveOperationException{for(Field f:fields(group,pref)){
        if(!List.class.isAssignableFrom(f.getType()))continue;Object v=read(f,model);
        if(v instanceof List && !((List<?>)v).isEmpty()){List<?> xs=(List<?>)v;boolean all=true;for(Object x:xs){if(!pref.isInstance(x)){all=false;break;}}if(all)return new ArrayList<Object>(xs);}
    }return Collections.emptyList();}
    private static boolean hasTitle(Object row,Class<?> pref,boolean our)throws ReflectiveOperationException {
        for(Field f:pref.getDeclaredFields())if(!Modifier.isStatic(f.getModifiers()) && CharSequence.class.isAssignableFrom(f.getType())){Object text=read(f,row); if(our?TITLE.equals(text):anchor(text))return true;}return false;
    }
    @SuppressWarnings({"unchecked","rawtypes"})
    private static int compare(Object a,Object b){return ((Comparable)a).compareTo(b);}
    private static Object fresh(Class<?> p,Context c)throws ReflectiveOperationException{return p.getConstructor(Context.class).newInstance(c);}
    private static boolean insert(Object root,Class<?> pref,Class<?> group,Activity host)throws ReflectiveOperationException{
        ArrayDeque<Object> q=new ArrayDeque<>();Set<Object> seen=Collections.newSetFromMap(new IdentityHashMap<>());
        q.add(root); List<?> siblings=null; Object container=null;int index=-1;
        while(!q.isEmpty()){Object parent=q.remove();if(!seen.add(parent))continue; List<?> all=rows(parent,group,pref);for(int i=0;i<all.size();i++){Object x=all.get(i);
            if(hasTitle(x,pref,true))return true;
            if(hasTitle(x,pref,false)){if(container!=null)return false;container=parent;siblings=all;index=i;}
            if(group.isInstance(x))q.add(x);
        }}if(container==null)return false;
        Object blank=fresh(pref,host), row=fresh(pref,host),mark=siblings.get(index);
        List<Method> setters=new ArrayList<>();for(Method m:pref.getDeclaredMethods())if(Modifier.isPublic(m.getModifiers())&&!Modifier.isStatic(m.getModifiers())&&m.getReturnType()==void.class&&Arrays.equals(m.getParameterTypes(),new Class<?>[]{CharSequence.class}))setters.add(m);
        if(setters.size()!=2)return false; Method title=null, summary=null;
        for(Method m:setters){Object probe=fresh(pref,host);m.invoke(probe,"row");if(compare(probe,blank)!=0){if(title!=null)return false;title=m;}else{if(summary!=null)return false;summary=m;}}
        if(title==null||summary==null)return false;title.invoke(row,TITLE);summary.invoke(row,SUMMARY);
        Field order=null;
        for(Field f:pref.getDeclaredFields())if(!Modifier.isStatic(f.getModifiers())&&f.getType()==Integer.TYPE){
            Object probe=fresh(pref,host);f.setAccessible(true);int v=f.getInt(probe);f.setInt(probe,v==7?8:7);
            if(compare(probe,blank)!=0){if(order!=null)return false;order=f;}
        }
        if(order==null)return false;int base=order.getInt(mark);order.setInt(row,base);
        Object next=index+1<siblings.size()?siblings.get(index+1):null;
        if(compare(mark,row)>=0 && base<Integer.MAX_VALUE)order.setInt(row,base+1);
        // Never re-order existing preferences, even if a third party has changed the model.
        if(compare(mark,row)>=0||(next!=null&&compare(row,next)>=0))return false;
        Method clicked=null;Class<?> cb=null;
        for(Method m:pref.getDeclaredMethods()){Class<?>[] sig=m.getParameterTypes(); if(!Modifier.isPublic(m.getModifiers())||m.getReturnType()!=void.class||sig.length!=1||!sig[0].isInterface())continue;
            Method[] f=sig[0].getDeclaredMethods(); if(f.length==1&&f[0].getReturnType()==Boolean.TYPE&&Arrays.equals(f[0].getParameterTypes(),new Class<?>[]{pref})){if(clicked!=null)return false;clicked=m;cb=sig[0];}}
        if(clicked==null)return false;
        Object listener=Proxy.newProxyInstance(host.getClassLoader(),new Class<?>[]{cb},(o,m,args)->{
            switch(m.getName()){case "hashCode":return System.identityHashCode(o);case "equals":return o==args[0];case "toString":return TITLE;default:try{show(host);}catch(RuntimeException ignored){}return true;}});
        clicked.invoke(row,listener); Method add=group.getDeclaredMethod(adder(),pref);add.setAccessible(true);
        return Boolean.TRUE.equals(add.invoke(container,row));
    }
    private static void show(Activity a){if(a.isFinishing()||a.isDestroyed())return;
        int chosen=Width.selected(a); int initial=chosen==0?Width.buildFactor():chosen;
        float density=a.getResources().getDisplayMetrics().density; int pad=Math.round(24*density);
        LinearLayout box=new LinearLayout(a); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(pad,pad/2,pad,0);
        TextView hint=new TextView(a);
        hint.setText("\u500d\u7387\u30921.0\u301c4.0\u306e\u7bc4\u56f2\u3067\u30010.1\u523b\u307f\u3067\u81ea\u7531\u306b\u6307\u5b9a\u3067\u304d\u307e\u3059\u3002\u73fe\u5728\u306e\u6307\u5b9a: "+(chosen==0?"\u30d1\u30c3\u30c1\u6307\u5b9a\uff08"+Width.label(Width.buildFactor())+"\uff09":Width.label(chosen)));
        box.addView(hint);
        LinearLayout row=new LinearLayout(a); row.setOrientation(LinearLayout.HORIZONTAL);
        final EditText input=new EditText(a);
        input.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(String.valueOf(initial/10f)); input.setSelectAllOnFocus(true);
        input.setLayoutParams(new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f));
        row.addView(input);
        TextView unit=new TextView(a); unit.setText("\u500d"); unit.setPadding(pad/3,0,0,0); row.addView(unit);
        box.addView(row);
        final SeekBar bar=new SeekBar(a); bar.setMax(30); bar.setProgress(initial-10); box.addView(bar);
        LinearLayout presets=new LinearLayout(a); presets.setOrientation(LinearLayout.HORIZONTAL);
        for(final int preset:new int[]{15,20,30,40}){Button b=new Button(a); b.setText(Width.label(preset));
            b.setLayoutParams(new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f));
            b.setOnClickListener(v->{input.setText(String.valueOf(preset/10f)); bar.setProgress(preset-10);});
            presets.addView(b);}
        box.addView(presets);
        final boolean[] syncing={false};
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar sb,int progress,boolean fromUser){if(fromUser&&!syncing[0]){syncing[0]=true;input.setText(String.valueOf((progress+10)/10f));syncing[0]=false;}}
            public void onStartTrackingTouch(SeekBar sb){}
            public void onStopTrackingTouch(SeekBar sb){}
        });
        input.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(Editable e){if(syncing[0])return; try{float v=Float.parseFloat(e.toString().trim());
                if(v>=1f&&v<=4f){syncing[0]=true;bar.setProgress(Math.round(v*10f)-10);syncing[0]=false;}}catch(NumberFormatException ignored){}}
        });
        final AlertDialog dialog=new AlertDialog.Builder(a)
            .setTitle("\u5de6\u5e2f\u306e\u592a\u3055\uff08\u518d\u8d77\u52d5\u5f8c\u306b\u53cd\u6620\uff09")
            .setView(box)
            .setPositiveButton("\u4fdd\u5b58",null)
            .setNeutralButton("\u30d1\u30c3\u30c1\u6307\u5b9a\u306b\u623b\u3059",(d,w)->Width.save(a,0))
            .setNegativeButton(android.R.string.cancel,null)
            .create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            float value; try{value=Float.parseFloat(input.getText().toString().trim().replace("\u500d",""));}
            catch(NumberFormatException e){value=Float.NaN;}
            if(Float.isNaN(value)||Float.isInfinite(value)||value<1f||value>4f){
                Toast.makeText(a,"1.0\u301c4.0\u306e\u6570\u5024\u3092\u5165\u529b\u3057\u3066\u304f\u3060\u3055\u3044",Toast.LENGTH_SHORT).show(); return;}
            Width.save(a,Math.round(value*10f)); dialog.dismiss();
        }));
        dialog.show();
    }
}