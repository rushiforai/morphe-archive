import java.lang.reflect.*;
import java.io.InputStream;
import java.util.Properties;
public class Policy255Test {
    static void require(boolean x,String s){if(!x)throw new AssertionError(s);}
    public static void main(String[] args)throws Exception {
        Class<?> p=Class.forName("app.nicoid.patches.LegacyOkHttpPrune262");
        Method m=p.getDeclaredMethod("supportedModernPatcher",String.class);m.setAccessible(true);
        for(String v:new String[]{"2.7.0","2.8.1","2.8.2"})require(Boolean.TRUE.equals(m.invoke(null,v)),v);
        for(String v:new String[]{null,"","2.8.2-dev.1"})require(Boolean.FALSE.equals(m.invoke(null,(Object)v)),String.valueOf(v));
        require(args.length==1,"Expected future-version result");
        boolean expected=Boolean.parseBoolean(args[0]);
        require(Boolean.valueOf(expected).equals(m.invoke(null,"2.8.99")),"Future-version fingerprint mismatch");
        Class<?> ctx=Class.forName("app.morphe.patcher.patch.BytecodePatchContext");
        Class<?> cfg=Class.forName("app.morphe.patcher.PatcherConfig");
        Class<?> pc=Class.forName("app.morphe.patcher.util.PatchClasses");
        Class<?> wrapper=Class.forName("app.morphe.patcher.util.PatchClasses$ClassDefWrapper");
        Class<?> def=Class.forName("com.android.tools.smali.dexlib2.iface.ClassDef");
        Class<?> dex=Class.forName("com.android.tools.smali.dexlib2.iface.DexFile");
        Class<?> read=Class.forName("app.morphe.patcher.dex.MultidexReadResult");
        Class<?> mem=Class.forName("app.morphe.patcher.dex.MemoryDexFile");
        for(String field:new String[]{"config","originalDexMappings","readResult","originalClassCount","extensionDexFiles","dexWorkingDir","dexOutputDir"})ctx.getDeclaredField(field);
        for(String getter:new String[]{"getPatchClasses$morphe_patcher","getDexFilesComplete$morphe_patcher","getProfileEntries$morphe_patcher"})ctx.getMethod(getter);
        ctx.getMethod("setDexFilesComplete$morphe_patcher",boolean.class);
        cfg.getMethod("getApkFile$morphe_patcher");cfg.getMethod("getBytecodeEnabled$morphe_patcher");
        pc.getMethod("getClassMap$morphe_patcher");pc.getMethod("cancelBuildingIndexes$morphe_patcher");pc.getMethod("addClass$morphe_patcher",def);
        wrapper.getMethod("getOrdinal$morphe_patcher");wrapper.getMethod("getClassDef");wrapper.getMethod("setClassDef",def);
        read.getConstructor(dex,java.util.Map.class,java.util.List.class);read.getMethod("releaseClasses");read.getMethod("getMappedFiles");read.getMethod("getEntryClassCounts");
        mem.getMethod("getOriginalFile");mem.getMethod("getBytes");
        Properties props=new Properties();try(InputStream in=cfg.getResourceAsStream("/app/morphe/patcher/version.properties")){require(in!=null,"Missing version");props.load(in);}
        require("2.8.2".equals(props.getProperty("version")),"Unexpected runtime "+props);
        System.out.println("PASS known versions, future-version fingerprint, and 2.8.2 ABI");
    }
}
