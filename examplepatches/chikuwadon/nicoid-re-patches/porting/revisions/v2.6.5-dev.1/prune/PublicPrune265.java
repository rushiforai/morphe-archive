package app.nicoid.patches;

import com.android.tools.smali.dexlib2.iface.ClassDef;
import java.io.File;
import java.lang.reflect.*;
import java.util.*;
import java.util.logging.Logger;

/** The mutation boundary is explicit: audits work on detached slots, never a Patcher class map.
 * Missing legacy capability is selected at declaration. A public commit failure aborts the patch. */
public final class PublicPrune265 {
    private static final String API = "app.morphe.patcher.patch.PatchFunctionsKt";
    private static final String INITIAL = "cf64dc9dd7c8905151b5848afa06b1310c3d3096ae4ea4170974a07b63b72928";
    private static final String OLD_HTTP = "bbf3d4692e624a89e46f1f168bfce3da029d0699ed17f0bba2bb71f13a68bd92";
    private static final Logger LOG = Logger.getLogger("nicoid.PublicPrune");
    private static void check(boolean valid, String message) {
        if (!valid) throw new IllegalStateException(message);
    }

    /** Same local access protocol as the proven reference scanners, with no host internals. */
    public static final class Slot {
        final ClassDef before;
        private ClassDef current;
        Slot(ClassDef initial) { before = current = initial; }
        public ClassDef getClassDef() { return current; }
        public void setClassDef(ClassDef next) {
            check(next != null && before.getType().equals(next.getType()), "invalid planned descriptor");
            current = next;
        }
    }

    static final class Host {
        final java.lang.reflect.Method iterate, find, remove, mutable;
        final Class<?> fn;
        final Object unit;
        final Constructor<?> copy;
        Host(Object context) throws Exception {
            ClassLoader loader = context.getClass().getClassLoader();
            Class<?> api = Class.forName(API, false, loader);
            fn = Class.forName("kotlin.jvm.functions.Function1", false, loader);
            unit = Class.forName("kotlin.Unit", false, loader).getField("INSTANCE").get(null);
            iterate = signature(api, "classDefForEach", void.class, fn);
            find = signature(api, "classDefByOrNull", ClassDef.class, String.class);
            remove = signature(api, "removeClasses", int.class, Collection.class);
            Class<?> mc = Class.forName("app.morphe.patcher.util.proxy.mutableTypes.MutableClass", false, loader);
            mutable = signature(api, "mutableClassDefBy", mc, String.class);
            copy = mc.getConstructor(ClassDef.class);
        }
        static java.lang.reflect.Method signature(Class<?> owner, String name, Class<?> result, Class<?> arg) throws Exception {
            java.lang.reflect.Method m = owner.getMethod(name, arg);
            check(Modifier.isStatic(m.getModifiers()) && m.getReturnType() == result, "public Patcher contract: " + name);
            return m;
        }
        Map<String,Object> snapshot() throws Exception {
            final Map<String,Object> definitions = new LinkedHashMap<String,Object>();
            Object cb = Proxy.newProxyInstance(fn.getClassLoader(), new Class<?>[]{fn}, new InvocationHandler() { public Object invoke(Object self, java.lang.reflect.Method m, Object[] args) {
                if (m.getDeclaringClass() == Object.class) {
                    if ("hashCode".equals(m.getName())) return System.identityHashCode(self);
                    if ("equals".equals(m.getName())) return self == args[0];
                    return "nicoid readonly inventory";
                }
                check("invoke".equals(m.getName()) && args != null && args.length == 1 && args[0] instanceof ClassDef, "inventory callback");
                ClassDef def = (ClassDef) args[0];
                check(definitions.put(def.getType(), new Slot(def)) == null, "duplicate class: " + def.getType());
                return unit;
            }});
            iterate.invoke(null, cb);
            return definitions;
        }
        ClassDef lookup(String name) throws Exception { return (ClassDef)find.invoke(null, name); }
        // Materialize/check each planned replacement against a private MutableClass before
        // acquiring any live mutable. Direct/virtual and static/instance are independent lazy
        // collections in the upstream writer, not merely views of getMethods/getFields.
        ClassDef prepare(String name, Slot slot) throws Exception {
            ClassDef src=(ClassDef)copy.newInstance(slot.getClassDef()), original=slot.before;
            check(name.equals(src.getType()) && Objects.equals(original.getSuperclass(),src.getSuperclass())
               && original.getInterfaces().equals(src.getInterfaces()) && original.getAccessFlags()==src.getAccessFlags()
               && Objects.equals(original.getSourceFile(),src.getSourceFile()),"unreviewed declaration edit: "+name);
            ClassDef dry=(ClassDef)copy.newInstance(original);
            copyMembers(dry,src);
            return src;
        }
        @SuppressWarnings({"unchecked","rawtypes"})
        void copyMembers(ClassDef dest,ClassDef src) throws Exception {
            for (String n : new String[]{"getAnnotations","getMethods","getFields","getDirectMethods","getVirtualMethods","getStaticFields","getInstanceFields"}) {
                java.lang.reflect.Method getter=copy.getDeclaringClass().getMethod(n);
                Collection target=(Collection)getter.invoke(dest), from=(Collection)getter.invoke(src);
                target.clear();target.addAll(from);
                // Equal signatures are not enough: ensure the exact prepared bodies won.
                check(target.size()==from.size(),"member write count: "+n);
                Set<Object> identities=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());
                identities.addAll(target);
                check(identities.containsAll(from),"member body not installed: "+n);
            }
        }
        void commit(Map<String,Object> baseline, Map<String,Object> planned) throws Exception {
            Set<String> removed = new LinkedHashSet<String>(baseline.keySet()); removed.removeAll(planned.keySet());
            check(baseline.keySet().containsAll(planned.keySet()),"unexpected class addition");
            Map<String,ClassDef> changed = new LinkedHashMap<String,ClassDef>();
            for (Map.Entry<String,Object> e:planned.entrySet()){
                Slot slot=(Slot)e.getValue();
                if(slot.getClassDef()!=slot.before) {
                    check(lookup(e.getKey())==slot.before,"stale edit plan: "+e.getKey());
                    changed.put(e.getKey(),prepare(e.getKey(),slot));
                }
            }
            // All identities/aliases are decided without live writes. Do not switch backends below.
            for (String name:removed) check(lookup(name)==((Slot)baseline.get(name)).before,"stale remove plan: "+name);
            for (Map.Entry<String,ClassDef> edit:changed.entrySet()) {
                ClassDef target=(ClassDef)mutable.invoke(null,edit.getKey());
                copyMembers(target,edit.getValue());
                check(lookup(edit.getKey())==target,"changed owner "+edit.getKey());
            }
            int count=(Integer)remove.invoke(null,removed);
            check(count==removed.size(),"public removeClasses returned "+count+" for "+removed.size());
            Map<String,Object> live=snapshot();
            check(live.keySet().equals(planned.keySet()),"incorrect surviving class set after public removal");
        }
    }

    public static void runAudited(Object context) throws Exception {
        if (!CastRoute265.publicRoute()) { LegacyOkHttpPrune262.legacyRunAudited(context); return; }
        Host host = new Host(context);
        // There is no public source APK File accessor. This isolated, read-only bridge is
        // required for exact original APK/signing-only-repack validation; never accept package name alone.
        Field f=context.getClass().getDeclaredField("config"); f.setAccessible(true); Object config=f.get(context);
        check("app.morphe.patcher.PatcherConfig".equals(config.getClass().getName()) &&
              LegacyOkHttpPrune262.isSupportedOriginalApk((File)LegacyOkHttpPrune262.patcherMethod(config.getClass(),"getApkFile$morphe_patcher").invoke(config)),
              "unverified original APK");
        Map<String,Object> before=host.snapshot(); Map<String,Object> plan=plan(before,false);
        if (plan == null) {
            LOG.info("Optimized plan rejected before commit; planning mandatory Cast cleanup only");
            plan=plan(before,true);
        }
        check(plan!=null,"preflight rejected required Cast inventory; APK not emitted");
        host.commit(before,plan);
        LOG.info("Audited public removeClasses verified: "+before.size()+" -> "+plan.size()+"; removed "+(before.size()-plan.size()));
    }

    private static Map<String,Object> plan(Map<String,Object> initial, boolean requiredOnly) throws Exception {
        Map<String,Object> map=new LinkedHashMap<String,Object>(initial.size()*4/3+1);
        for(Map.Entry<String,Object> e:initial.entrySet()) map.put(e.getKey(), new Slot(((Slot)e.getValue()).before));
        check(LegacyOkHttpPrune262.baseCount(map.keySet())==16914&&INITIAL.equals(LegacyOkHttpPrune262.baseHash(map.keySet())),"unverified merged inventory");
        java.lang.reflect.Method get=Slot.class.getMethod("getClassDef"); Set<String> http=new TreeSet<String>();
        for(String t:map.keySet()) if(t.startsWith("Lokhttp3/"))http.add(t);
        check(http.size()==264&&OLD_HTTP.equals(LegacyOkHttpPrune262.namesHash(http)),"unverified OkHttp inventory");
        Object[] io=LegacyOkHttpPrune262.auditLegacyNetwork(map,get,http);
        if(io==null)return null;
        for(String n:http)map.remove(n);
        check(LegacyOkHttpPrune262.baseCount(map.keySet())==16650,"unexpected OkHttp plan");
        LegacyOkHttpPrune262.pruneIo(map,get,io);
        LegacyOkHttpPrune262.pruneMutations(map,get);
        LegacyOkHttpPrune262.pruneAds(map,get,requiredOnly);
        if(!requiredOnly){
            if(LegacyOkHttpPrune262.baseCount(map.keySet())==16004)LegacyOkHttpPrune262.pruneGoogle91(map,get);
            LegacyOkHttpPrune262.pruneResidual111(map,get);
        }
        int sdk=0;for(String t:map.keySet())if(t.startsWith("Le/d/b/b/")||t.startsWith("Lcom/google/android/gms/"))sdk++;
        return sdk==527&&LegacyOkHttpPrune262.isCastInventory(map.keySet())?map:null;
    }
}
