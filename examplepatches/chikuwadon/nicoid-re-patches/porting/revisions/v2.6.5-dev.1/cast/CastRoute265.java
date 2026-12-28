package app.nicoid.patches;

import app.morphe.patcher.patch.*;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import java.io.*;
import java.lang.reflect.*;
import java.security.MessageDigest;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Supplier;
import java.util.zip.*;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

/** Build the two patch phases before the first mutation. Absent public capability = original (audited) pipeline. */
public final class CastRoute265 {
    private static final Method REMOVE = capability();
    private static final String SENDER = "Lcom/sauzask/nicoid/NicoidChormecastSenderService";
    private static final Set<String> RETIRED = names(SENDER+"$b;",SENDER+"$c;",SENDER+"$c$a;",SENDER+"$d;");
    private static final Set<String> REPLACED = names(SENDER+";",SENDER+"$a;","Lcom/sauzask/nicoid/NicoidChromecastReceiverSelect;");
    private static final String[] PART = {"entrypoints.dex","sdk-1.dex","sdk-2.dex","sdk-3.dex"};
    private static final int[] LENGTH = {14804,4308152,4897892,3337348};
    private static final String[] DIGEST = {"7818cb2eb5908e923908263b6c114585a56deea57be5d14f3e2c146ce0dfcf9f","e7e03e25730466da29dd873432709accc72226a924cc199bd09097e8a7a8c329","c597f2ba6c1b6dff524eb25c172287efc57780e3e75b0d190457fa66d807644e","567800b3b7f95c121d75a5cbeb14a9a86f6cfa35f2cb120413f74491aa85fe56"};
    private static final Map<BytecodePatchContext, Set<String>> pending =
        Collections.synchronizedMap(new WeakHashMap<BytecodePatchContext, Set<String>>());
    // Reuse already verified immutable inputs if still reachable; never keep a strong global reference to a DEX.
    private static final List<WeakReference<byte[]>> parts = new ArrayList<WeakReference<byte[]>>(
        Collections.nCopies(4,new WeakReference<byte[]>(null)));
    private CastRoute265() {}
    public static boolean publicRoute() {return REMOVE!=null;}
    private static Set<String> names(String... a) {return Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(a)));}
    private static void require(boolean v,String m) {if(!v)throw new IllegalStateException("Cast migration: "+m);}
    static boolean shape(Method m,Class<?> result,boolean stat) {
        return m.getReturnType()==result && Modifier.isPublic(m.getModifiers()) && Modifier.isStatic(m.getModifiers())==stat;
    }
    private static boolean sig(Class<?> owner,String name,Class<?> result,boolean stat,Class<?>... args) throws NoSuchMethodException {
        return shape(owner.getMethod(name,args),result,stat);
    }
    /** Metadata only: never read an APK or initialize a patching context while the Manager lists patches. */
    private static Method capability() {
        try {
            ClassLoader loader=BytecodePatchContext.class.getClassLoader();
            Class<?> api=Class.forName("app.morphe.patcher.patch.PatchFunctionsKt",false,loader);
            Method m=api.getMethod("removeClasses",Collection.class);
            if(!shape(m,Integer.TYPE,true))return null;
            Class<?> mc=Class.forName("app.morphe.patcher.util.proxy.mutableTypes.MutableClass",false,loader);
            mc.getConstructor(ClassDef.class);
            if(!sig(api,"classDefForEach",Void.TYPE,true,Function1.class) ||
               !sig(api,"classDefByOrNull",ClassDef.class,true,String.class) ||
               !sig(api,"mutableClassDefBy",mc,true,String.class) ||
               !sig(Patch.class,"getCompatibility",List.class,false) ||
               !sig(PatchKt.class,"bytecodePatch",BytecodePatch.class,true,String.class,String.class,Boolean.TYPE,Function1.class) ||
               !sig(BytecodePatchBuilder.class,"extendWith",BytecodePatchBuilder.class,false,Supplier.class) ||
               !sig(BytecodePatchBuilder.class,"dependsOn",Void.TYPE,false,Patch[].class) ||
               !sig(BytecodePatchBuilder.class,"compatibleWith",Void.TYPE,false,Compatibility[].class) ||
               !sig(BytecodePatchBuilder.class,"execute",Void.TYPE,false,Function1.class))return null;
            for(String getter:new String[]{"getAnnotations","getMethods","getFields","getDirectMethods","getVirtualMethods","getStaticFields","getInstanceFields"}){
                Method g=mc.getMethod(getter);
                if(Modifier.isStatic(g.getModifiers()) || !Collection.class.isAssignableFrom(g.getReturnType()))return null;
            }
            // One residual internal accessor is needed by the original-stock identity guard; no value is read here.
            // Distinguish absent APIs from ambiguous reflection/linkage failures (the latter abort).
            Field f=BytecodePatchContext.class.getDeclaredField("config");
            Class<?> cfg=f.getType();
            if(Modifier.isStatic(f.getModifiers()) || !cfg.getName().equals("app.morphe.patcher.PatcherConfig") ||
               !shape(LegacyOkHttpPrune262.patcherMethod(cfg,"getApkFile$morphe_patcher"),File.class,false))return null;
            return m;
        } catch(NoSuchMethodException|NoSuchFieldException|ClassNotFoundException absent) { return null; }
    }
    public static BytecodePatch declare(String name,String description,boolean enabled,
            Function1<? super BytecodePatchBuilder,Unit> original) {
        if(REMOVE==null) return PatchKt.bytecodePatch(name,description,enabled,original);
        final BytecodePatch prepare=PatchKt.bytecodePatch(null,null,false,original);
        return PatchKt.bytecodePatch(name,description,enabled,new Function1<BytecodePatchBuilder,Unit>(){
            public Unit invoke(BytecodePatchBuilder b) {
                b.compatibleWith(prepare.getCompatibility().toArray(new Compatibility[0]));
                b.dependsOn(prepare);
                for(int i=0;i<PART.length;i++) b.extendWith(new Part(i));
                b.execute(new Function1<BytecodePatchContext,Unit>(){
                    public Unit invoke(BytecodePatchContext c) {
                        Set<String> expect=pending.remove(c);
                        require(expect!=null && inventory(c).equals(expect),"standard extension final inventory");
                        // Commons' native caller count must see the installed Cast classes.
                        commons(c); return Unit.INSTANCE;
                    }
                });
                return Unit.INSTANCE;
            }
        });
    }
    private static void commons(Object c) {
        try { LegacyCommonsClosure8.apply(c); } catch(RuntimeException e){throw e;} catch(Exception e){throw new IllegalStateException(e);}
    }
    public static void finishLegacy(Object c) { if(REMOVE==null) commons(c); }
    private static Set<String> inventory(BytecodePatchContext c) {
        final Set<String> r=new HashSet<String>();
        PatchFunctionsKt.classDefForEach(new Function1<ClassDef,Unit>(){
            public Unit invoke(ClassDef v) { require(r.add(v.getType()),"duplicate input type "+v.getType()); return Unit.INSTANCE;}
        });
        return r;
    }
    private static boolean legacy(String t) {return t.startsWith("Le/d/b/b/") || t.startsWith("Lcom/google/android/gms/");}
    private static byte[] readPart(ZipInputStream z, int i) throws Exception {
        ZipEntry e=z.getNextEntry(); require(e!=null && !e.isDirectory() && PART[i].equals(e.getName()),"unexpected payload section "+i);
        byte[] data=new byte[LENGTH[i]]; new DataInputStream(z).readFully(data);
        require(z.read()==-1,"oversize "+PART[i]);
        byte[] digest=MessageDigest.getInstance("SHA-256").digest(data);
        for(int j=0;j<digest.length;j++){
            int expected=(Character.digit(DIGEST[i].charAt(2*j),16)<<4)|Character.digit(DIGEST[i].charAt(2*j+1),16);
            require((digest[j]&255)==expected,"payload integrity "+PART[i]);
        }
        return data;
    }
    private static final class Part implements Supplier<InputStream>{
        final int i; Part(int i){this.i=i;}
        public InputStream get(){
            synchronized(parts){byte[] b=parts.get(i).get();if(b!=null)return new ByteArrayInputStream(b);}
            try(ZipInputStream z=new ZipInputStream(Payload.INSTANCE.open("cast-sdk.zip"))){
                for(int j=0;j<i;j++){ZipEntry e=z.getNextEntry();require(e!=null && PART[j].equals(e.getName()),"section order");z.closeEntry();}
                return new ByteArrayInputStream(readPart(z,i));
            }catch(RuntimeException e){throw e;}catch(Exception e){throw new IllegalStateException(e);}
        }
    }
    public static void install(BytecodePatchContext c,InputStream data) throws Exception {
        if(REMOVE==null){LateCastIntegrationKt.installCastSdk(c,data);return;}
        Set<String> present=inventory(c), payload=new HashSet<String>(), deletion=new HashSet<String>();
        Set<String> payloadRefs=new HashSet<String>();
        Map<String,ClassDef> payloadClasses=new HashMap<String,ClassDef>();
        for(String t:present) if(legacy(t)) deletion.add(t);
        require(deletion.size()==527 && present.containsAll(RETIRED) && present.containsAll(REPLACED),"legacy SDK inventory");
        MessageDigest sdk=MessageDigest.getInstance("SHA-256");
        for(String t:new TreeSet<String>(deletion)){sdk.update(t.getBytes(StandardCharsets.UTF_8));sdk.update((byte)10);}
        byte[] sdkBytes=sdk.digest();
        StringBuilder sdkHash=new StringBuilder(64);for(byte b:sdkBytes)sdkHash.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
        require(sdkHash.toString().equals("24941d20bc7572a651773a05f2aed80404c102d4317fa6cc3833896d86e20be2"),"legacy SDK type names");
        deletion.addAll(RETIRED);deletion.addAll(REPLACED);
        try(ZipInputStream z=new ZipInputStream(data)){
            for(int i=0;i<PART.length;i++){
                byte[] bytes=readPart(z,i);
                synchronized(parts){parts.set(i,new WeakReference<byte[]>(bytes));}
                DexBackedDexFile f=DexBackedDexFile.fromInputStream(Opcodes.getDefault(),new ByteArrayInputStream(bytes));
                payloadRefs.addAll(f.getTypeSection());
                for(ClassDef d:f.getClasses()){
                    String t=d.getType();payloadClasses.put(t,d);
                    require(payload.add(t) && !RETIRED.contains(t) && !t.startsWith("Le/d/b/b/"),"unexpected payload type "+t);
                    require(!present.contains(t) || deletion.contains(t),"extension collision "+t);
                }
                if(i==0) require(payload.equals(REPLACED),"entrypoint inventory");
            }
            require(z.getNextEntry()==null,"extra payload section");
        }
        // The immutable, verified MPP payload and the caller's existing certified source/closure guards
        // bind the reference audit to this plan. No cached mutable definition/fingerprint survives removal.
        require(payload.size()==9018 && pending.get(c)==null,"payload or pending migration");
        Set<String> expected=new HashSet<String>(present); expected.removeAll(deletion); expected.addAll(payload);
        Set<String> ids=Collections.unmodifiableSet(new TreeSet<String>(deletion));
        CastClosure265 audit=new CastClosure265(ids,payload,new CastMembers265(ids,payloadClasses));
        audit.owner="verified Cast payload";for(String t:payloadRefs)audit.type(t);
        PatchFunctionsKt.classDefForEach(audit);
        // No fallback after this call, including on a partial removal or an extension provider failure.
        Object n;
        try { n=REMOVE.invoke(null,ids); }
        catch(InvocationTargetException x){throw new IllegalStateException("Cast public removal failed",x.getCause());}
        require(Integer.valueOf(ids.size()).equals(n),"removal count");
        for(String t:ids) require(PatchFunctionsKt.classDefByOrNull(t)==null,"removed type still visible "+t);
        pending.put(c,Collections.unmodifiableSet(expected));
    }
}
