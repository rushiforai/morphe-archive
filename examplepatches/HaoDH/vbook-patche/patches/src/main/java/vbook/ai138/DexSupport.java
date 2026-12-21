package vbook.ai138;
import java.io.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.writer.pool.*;
import com.android.tools.smali.dexlib2.writer.io.*;
public final class DexSupport {
 public static String key(Method m) { StringBuilder s=new StringBuilder(m.getDefiningClass()).append("->").append(m.getName()).append('('); for(CharSequence p:m.getParameterTypes())s.append(p); return s.append(')').append(m.getReturnType()).toString(); }
 public static byte[] dex(Collection<? extends ClassDef> classes) throws Exception { DexPool p=new DexPool(Opcodes.forApi(28)); for(ClassDef c:classes)p.internClass(c); MemoryDataStore s=new MemoryDataStore(); p.writeTo(s); return s.getData(); }
 public static String hash(Method m) throws Exception { List<MethodParameter> ps=new ArrayList<>();for(MethodParameter p:m.getParameters())ps.add(new ImmutableMethodParameter(p.getType(),p.getAnnotations(),null));MethodImplementation impl=m.getImplementation();m=new ImmutableMethod(m.getDefiningClass(),m.getName(),ps,m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),impl==null?null:new ImmutableMethodImplementation(impl.getRegisterCount(),impl.getInstructions(),impl.getTryBlocks(),Collections.emptyList())); ClassDef c=new ImmutableClassDef(m.getDefiningClass(),1,"Ljava/lang/Object;",Collections.emptyList(),null,Collections.emptySet(),Collections.emptyList(),Collections.singletonList(m)); byte[] h=MessageDigest.getInstance("SHA-256").digest(dex(Collections.singletonList(c))); StringBuilder s=new StringBuilder(); for(byte b:h)s.append(String.format("%02x",b&255)); return s.toString(); }
 public static boolean compat(Method m){return m.getDefiningClass().equals("Lcom/reader/crypto/SourceCryptoNative;")&&(m.getName().equals("v1Decrypt")||m.getName().equals("v2Decrypt"))&&m.getParameterTypes().toString().equals("[Ljava/lang/String;, Ljava/lang/String;, [B]")&&m.getReturnType().equals("[B")&&m.getAccessFlags()==0x111&&m.getImplementation()==null;}
 public static Map<String,ClassDef> apk(File f)throws Exception { Map<String,ClassDef> r=new TreeMap<>(); try(ZipFile z=new ZipFile(f)){ Enumeration<? extends ZipEntry> es=z.entries(); while(es.hasMoreElements()){ZipEntry e=es.nextElement(); if(e.getName().matches("classes[0-9]*\\.dex")){try(InputStream i=z.getInputStream(e)){for(ClassDef c:DexBackedDexFile.fromInputStream(null,new BufferedInputStream(i)).getClasses()){if(r.put(c.getType(),c)!=null)throw new IllegalStateException("Duplicate class "+c.getType());}}}}} return r; }
 public static Map<String,Method> methods(ClassDef c){Map<String,Method> r=new TreeMap<>();for(Method m:c.getMethods())r.put(key(m),m);return r;}
}
