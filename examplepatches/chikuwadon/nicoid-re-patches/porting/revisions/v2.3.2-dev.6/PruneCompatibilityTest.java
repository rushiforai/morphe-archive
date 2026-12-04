import java.lang.reflect.*;
import java.util.*;
import java.io.InputStream;
public final class PruneCompatibilityTest {
    static void require(boolean condition,String message) {
        if(!condition)throw new AssertionError(message);
    }
    static void reject(Method method,Map<String,Integer> expected,Map<String,Integer> observed)throws Exception {
        try {
            method.invoke(null,expected,observed);
            throw new AssertionError("Accepted invalid profile: "+observed);
        } catch(InvocationTargetException e) {
            if(!(e.getCause() instanceof IllegalStateException))throw e;
        }
    }
    public static void main(String[] args)throws Exception {
        Class<?> prune=Class.forName("app.nicoid.patches.LegacyOkHttpPrune262");
        Method version=prune.getDeclaredMethod("supportedModernPatcher",String.class);
        version.setAccessible(true);
        for(String value:new String[]{"2.7.0","2.8.1"})
            require(Boolean.TRUE.equals(version.invoke(null,value)),"Supported version rejected: "+value);
        for(String value:new String[]{null,"","2.6.0","2.8.0","2.8.2","3.0.0","2.8.1-dev.1"})
            require(Boolean.FALSE.equals(version.invoke(null,(Object)value)),"Unknown version accepted: "+value);
        Class<?> config=Class.forName("app.morphe.patcher.PatcherConfig");
        Properties props=new Properties();
        try(InputStream in=config.getResourceAsStream("/app/morphe/patcher/version.properties")){
            require(in!=null,"Missing runtime version resource");props.load(in);
        }
        require(args.length==1&&args[0].equals(props.getProperty("version")),"Unexpected runtime: "+props);
        Class<?> ctx=Class.forName("app.morphe.patcher.patch.BytecodePatchContext");
        Class<?> pc=Class.forName("app.morphe.patcher.util.PatchClasses");
        Class<?> wrapper=Class.forName("app.morphe.patcher.util.PatchClasses$ClassDefWrapper");
        Class<?> def=Class.forName("com.android.tools.smali.dexlib2.iface.ClassDef");
        Class<?> dex=Class.forName("com.android.tools.smali.dexlib2.iface.DexFile");
        for(String field:new String[]{"config","originalDexMappings","readResult","originalClassCount","extensionDexFiles","dexWorkingDir","dexOutputDir"})ctx.getDeclaredField(field);
        for(String getter:new String[]{"getPatchClasses$morphe_patcher","getDexFilesComplete$morphe_patcher","getProfileEntries$morphe_patcher"})ctx.getMethod(getter);
        ctx.getMethod("setDexFilesComplete$morphe_patcher",boolean.class);
        config.getMethod("getApkFile$morphe_patcher");config.getMethod("getBytecodeEnabled$morphe_patcher");
        try{config.getMethod("getBytecodeMode$morphe_patcher");throw new AssertionError("Unexpected legacy mode ABI");}catch(NoSuchMethodException expected){}
        pc.getMethod("getClassMap$morphe_patcher");pc.getMethod("cancelBuildingIndexes$morphe_patcher");
        pc.getMethod("addClass$morphe_patcher",def);
        wrapper.getMethod("getOrdinal$morphe_patcher");wrapper.getMethod("getClassDef");wrapper.getMethod("setClassDef",def);
        Class<?> read=Class.forName("app.morphe.patcher.dex.MultidexReadResult");
        read.getConstructor(dex,Map.class,List.class);read.getMethod("releaseClasses");read.getMethod("getMappedFiles");read.getMethod("getEntryClassCounts");
        Class<?> memory=Class.forName("app.morphe.patcher.dex.MemoryDexFile");
        memory.getMethod("getOriginalFile");memory.getMethod("getBytes");
        prune.getMethod("requireAuditedCastInventory",Object.class);
        prune.getMethod("runAudited",Object.class);
        Class<?> type=Class.forName("app.nicoid.patches.LegacyGoogleServicesKt");
        Method profile=type.getDeclaredMethod("legacySdkReferenceProfile",Map.class,Map.class);
        Map<String,Integer> expected=new LinkedHashMap<>(),unpruned=new LinkedHashMap<>();
        int[] x={58,5,2,2,5,57,23,11,7,91,2,26,5};
        int[] y={98,5,2,2,6,97,89,11,10,146,2,36,25};
        for(int i=0;i<x.length;i++){expected.put("signature"+i,x[i]);unpruned.put("signature"+i,y[i]);}
        require("reviewed".equals(profile.invoke(null,expected,expected)),"Reviewed profile rejected");
        reject(profile,expected,unpruned);
        Map<String,Integer> mixed=new LinkedHashMap<>(expected);mixed.put("signature0",98);reject(profile,expected,mixed);
        Map<String,Integer> missing=new LinkedHashMap<>(expected);missing.remove("signature0");reject(profile,expected,missing);
        Map<String,Integer> extra=new LinkedHashMap<>(expected);extra.put("unknown",1);reject(profile,expected,extra);
        System.out.println("PASS runtime "+args[0]+": explicit version gate, compiler reflection ABI, exact post-prune profile and negative tests");
    }
}
