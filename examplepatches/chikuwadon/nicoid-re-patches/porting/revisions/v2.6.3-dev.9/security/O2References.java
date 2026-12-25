import java.io.*;import java.util.*;import java.util.zip.*;import com.android.tools.smali.dexlib2.*;import com.android.tools.smali.dexlib2.dexbacked.*;import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.iface.reference.*;import com.android.tools.smali.dexlib2.iface.instruction.*;import com.android.tools.smali.dexlib2.formatter.*;
public class O2References{
 public static void main(String[]a)throws Exception{
 var fmt=DexFormatter.INSTANCE;var rows=new TreeSet<String>();try(var zip=new ZipFile(a[0])){
 for(var e:Collections.list(zip.entries()))if(e.getName().matches("classes[0-9]*\\.dex")){
 var d=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new BufferedInputStream(zip.getInputStream(e)));
 for(var c:d.getClasses())for(var m:c.getMethods()){
 var b=m.getImplementation();if(b==null)continue;
 for(var i:b.getInstructions())if(i instanceof ReferenceInstruction ri){
 String target=ri.getReference() instanceof MethodReference mr?fmt.getMethodDescriptor(mr):ri.getReference() instanceof FieldReference fr?fmt.getFieldDescriptor(fr):null;
 if(target!=null&&(target.startsWith("Le/e/a/o2;->")||target.startsWith("Lcom/google/android/gms/cast/CastDevice;->")))rows.add(e.getName()+"\t"+i.getOpcode().name+"\t"+fmt.getMethodDescriptor(m)+"\t"+target);}
 }}
 }for(var row:rows)System.out.println(row);
 }
}
