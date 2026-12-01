// Ported from Dutch App Patches' native Android Auto navigation (JohninNL, GPLv3), as fixed for
// Maps 26.44 in shuili1013/Maps-AA-AnyMode-Morphe and shipped in Homie-7/AA_Max (GPLv3).
package app.danielthemaniel.patches.googlemaps.extension.car;

import android.content.Context;
import android.os.Handler;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Subscribes to the same immutable native navigation snapshots as Maps' car provider. */
public final class NativeGuidance implements AutoCloseable {
    static final class Snapshot {
        final boolean guiding;
        final String cue;
        final int meters,seconds;
        Snapshot(boolean guiding,String cue,int meters,int seconds){this.guiding=guiding;this.cue=cue;this.meters=meters;this.seconds=seconds;}
    }
    private final Object source,listener;
    private final Class<?> marker;
    private boolean closed;

    NativeGuidance(Context context,Handler main,Consumer<Snapshot> callback,Consumer<Throwable> failure)throws Exception{
        this(acquire(),context.getClassLoader().loadClass(MapsAbi.n("blra")),context.getClassLoader().loadClass(MapsAbi.n("blrb")),
                command->main.post(command),callback,failure);
    }
    NativeGuidance(Object source,Class<?> listenerType,Class<?> marker,Executor executor,Consumer<Snapshot> callback,Consumer<Throwable> failure)throws Exception{
        this.source=source;this.marker=marker;
        listener=Proxy.newProxyInstance(listenerType.getClassLoader(),new Class<?>[]{listenerType},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class){
                if("hashCode".equals(method.getName()))return System.identityHashCode(proxy);
                if("equals".equals(method.getName()))return proxy==args[0];
                return "Maps CAL guidance listener";
            }
            if(MapsAbi.n("blra.se").equals(method.getName())&&!closed){
                try{callback.accept(snapshot(args[0]));}catch(Exception error){failure.accept(error);}
            }
            return null;
        });
        method(source,MapsAbi.n("blrr.a"),marker,Executor.class).invoke(source,listener,executor);
        try{callback.accept(snapshot(field(source,MapsAbi.n("blrr.b"))));}
        catch(Exception error){close();throw error;}
    }
    /** Maps' guidance state holder, handed over by the patch when Maps creates it. */
    private static volatile Object current;
    public static void source(Object holder){current=holder;}
    private static Object acquire(){
        Object holder=current;
        if(holder==null)throw new IllegalStateException("Maps guidance is not running yet");
        return holder;
    }
    static Snapshot snapshot(Object value)throws Exception{
        Object mode=field(value,MapsAbi.n("blqy.c"));
        if(!(mode instanceof Enum))throw new IllegalStateException("Maps native guidance mode changed");
        boolean guiding="GUIDING".equals(((Enum<?>)mode).name());
        if(!guiding)return new Snapshot(false,null,0,0);
        Object route=field(value,MapsAbi.n("blqy.b"));
        Object model=route==null?null:field(route,MapsAbi.n("blrn.a"));
        if(model==null)return new Snapshot(true,null,0,0);
        Object progress=method(model,MapsAbi.n("bmgp.e")).invoke(model);
        Object step=field(progress,MapsAbi.n("blvb.d"));
        Object cue=step==null?null:field(step,MapsAbi.n("ycx.q"));
        if(cue!=null&&!(cue instanceof CharSequence))throw new IllegalStateException("Maps instruction text ABI changed");
        return new Snapshot(true,cue==null?null:cue.toString(),((Number)field(progress,MapsAbi.n("blvb.i"))).intValue(),((Number)field(progress,MapsAbi.n("blvb.j"))).intValue());
    }
    @Override public void close()throws Exception{
        if(closed)return;closed=true;method(source,MapsAbi.n("blrr.c"),marker).invoke(source,listener);
    }
    private static Object field(Object value,String name)throws Exception{Field field=value.getClass().getField(name);field.setAccessible(true);return field.get(value);}
    private static Method method(Object value,String name,Class<?>...parameters)throws Exception{Method method=value.getClass().getMethod(name,parameters);method.setAccessible(true);return method;}
}
