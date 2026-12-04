package app.nicoid.patches;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.CodeSource;
import java.util.*;
import java.util.jar.*;

/** Donor for the exact delivered JVM and DEX host classes. */
final class LegacyOkHttpPrune262 {
    private static boolean supportedModernPatcher(String version) {
        if ("2.7.0".equals(version)||"2.8.1".equals(version)||"2.8.2".equals(version)) return true;
        if (version==null||!version.matches("[0-9]+\\.[0-9]+\\.[0-9]+")) return false;
        try {
            return "@PATCHER_SHA@".equals(compilerFingerprint255(
                "app/morphe/patcher/", new String[]{
                    "app.morphe.patcher.PatcherConfig",
                    "app.morphe.patcher.patch.BytecodePatchContext",
                    "app.morphe.patcher.util.PatchClasses",
                    "app.morphe.patcher.dex.MultidexReadResult",
                    "app.morphe.patcher.dex.MemoryDexFile"
                })) && "@DEXLIB_SHA@".equals(compilerFingerprint255(
                "com/android/tools/smali/dexlib2/", new String[]{
                    "com.android.tools.smali.dexlib2.iface.DexFile",
                    "com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile",
                    "com.android.tools.smali.dexlib2.formatter.DexFormatter"
                }));
        } catch (Exception|LinkageError unavailable) {
            return false;
        }
    }

    private static String compilerFingerprint255(String prefix,String[] anchors) throws Exception {
        File jar=null;
        ClassLoader loader=LegacyOkHttpPrune262.class.getClassLoader();
        for(String name:anchors) {
            Class<?> type=Class.forName(name,false,loader);
            CodeSource source=type.getProtectionDomain().getCodeSource();
            if(source==null)throw new IOException("Unknown compiler code source");
            URL location=source.getLocation();
            if(location==null||!"file".equals(location.getProtocol()))throw new IOException("Not a local compiler JAR");
            File file=new File(location.toURI()).getCanonicalFile();
            if(!file.isFile()||(jar!=null&&!jar.equals(file)))throw new IOException("Split compiler namespace");
            jar=file;
        }
        MessageDigest whole=MessageDigest.getInstance("SHA-256");
        MessageDigest member=MessageDigest.getInstance("SHA-256");
        long total=0;
        byte[] buffer=new byte[16384];
        try(JarFile zip=new JarFile(jar,false)) {
            TreeMap<String,JarEntry> entries=new TreeMap<>();
            Enumeration<JarEntry> all=zip.entries();
            while(all.hasMoreElements()) {
                JarEntry e=all.nextElement();String n=e.getName();
                if(n.startsWith("META-INF/versions/")&&n.contains("/"+prefix))throw new IOException("Versioned compiler class");
                if(!n.startsWith(prefix)||!n.endsWith(".class"))continue;
                if(e.isDirectory()||entries.size()>=5000||entries.put(n,e)!=null)throw new IOException("Ambiguous compiler inventory");
            }
            if(entries.isEmpty())throw new IOException("Empty compiler inventory");
            for(String anchor:anchors)if(!entries.containsKey(anchor.replace('.','/')+".class"))throw new IOException("Missing compiler anchor");
            for(Map.Entry<String,JarEntry> en:entries.entrySet()) {
                long size=0;member.reset();
                try(InputStream in=zip.getInputStream(en.getValue())) {
                    int n;while((n=in.read(buffer))!=-1) {
                        size+=n;total+=n;
                        if(size>4194304L||total>134217728L)throw new IOException("Compiler inventory limit");
                        member.update(buffer,0,n);
                    }
                }
                if(size!=en.getValue().getSize())throw new IOException("Compiler member size mismatch");
                whole.update(en.getKey().getBytes(StandardCharsets.UTF_8));
                whole.update((byte)10);whole.update(member.digest());
            }
        }
        StringBuilder result=new StringBuilder(64);
        for(byte b:whole.digest()){result.append(Character.forDigit((b>>>4)&15,16));result.append(Character.forDigit(b&15,16));}
        return result.toString();
    }
}
