import java.util.*;import java.io.*;import java.util.zip.*;import java.nio.file.*;import com.android.tools.smali.dexlib2.*;import com.android.tools.smali.dexlib2.dexbacked.*;import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.iface.instruction.*;import com.android.tools.smali.dexlib2.iface.reference.*;import com.android.tools.smali.dexlib2.formatter.*;
public class CallerAudit{
 public static void main(String[]a)throws Exception{
  var ids=new HashSet<>(Files.readAllLines(Path.of(a[1])));var f=DexFormatter.INSTANCE;List<String> names=new ArrayList<>();
  for(String id:ids){int ix=id.indexOf("->")+2;String s=id.substring(ix);int end=s.indexOf('(');if(end<0)end=s.indexOf(':');String name=s.substring(0,end);if(!name.equals("<init>"))names.add(name);}
  Set<String> edges=new TreeSet<>();
  List<byte[]> inputs=new ArrayList<>();try(var zip=new ZipFile(a[0])){for(var it=zip.entries();it.hasMoreElements();){var e=it.nextElement();String n=e.getName();
   if(n.equals("nicoid/cast-sdk.zip")){try(var inner=new ZipInputStream(zip.getInputStream(e))){while(inner.getNextEntry()!=null)inputs.add(inner.readAllBytes());}}
   else if(n.matches("classes[0-9]*\\.dex")||n.startsWith("nicoid/")&&(n.endsWith(".mpe")||n.endsWith(".dex")))inputs.add(zip.getInputStream(e).readAllBytes());}}
  for(byte[] raw:inputs){
   for(var c:DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new ByteArrayInputStream(raw)).getClasses())for(var m:c.getMethods()){var b=m.getImplementation();if(b==null)continue;
    for(var op:b.getInstructions())if(op instanceof ReferenceInstruction ref){
     var rr=ref.getReference();var s=rr instanceof FieldReference fld?f.getFieldDescriptor(fld):rr instanceof MethodReference mm?f.getMethodDescriptor(mm):rr instanceof StringReference str?str.getString():"";
     if(ids.contains(s)||names.contains(s))edges.add((rr instanceof StringReference?"literal":"direct")+"\t"+s+"\t"+f.getMethodDescriptor(m));}
   }
  }System.out.println("kind\ttarget\tcaller");for(var s:edges)System.out.println(s);
 }
}
