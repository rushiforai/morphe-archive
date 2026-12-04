import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.util.ReferenceUtil;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import java.security.*;
import java.io.*;

/** Local semantic method diff. Does not execute or modify an APK. */
public class ApkMethodDiff {
 static String q(String s) { return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r").replace("\t","\\t")+"\""; }
 static String hash(String s) throws Exception {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8)));}
 interface Sink {void accept(ClassDef c,Method m) throws Exception;}
 static void each(String apk,Sink sink) throws Exception {
  try(ZipFile z=new ZipFile(apk)) {
   var en=z.entries();
   while(en.hasMoreElements()) {var e=en.nextElement();if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
    var dex=new DexBackedDexFile(Opcodes.getDefault(),java.nio.ByteBuffer.wrap(z.getInputStream(e).readAllBytes()));
    for(ClassDef c:dex.getClasses())for(Method m:c.getMethods())sink.accept(c,m);
   }
  }
 }
 static String desc(Method m) {return ReferenceUtil.getMethodDescriptor(m);}
 static String canonical(Method m) {
  StringBuilder out=new StringBuilder();out.append(m.getAccessFlags()).append('\n');
  var impl=m.getImplementation();if(impl==null)return out.append("NONE").toString();
  List<Instruction> code=new ArrayList<>();impl.getInstructions().forEach(code::add);
  Map<Integer,Integer> addresses=new HashMap<>();int offset=0;
  for(int i=0;i<code.size();i++){addresses.put(offset,i);offset+=code.get(i).getCodeUnits();}addresses.put(offset,code.size());
  out.append("REG ").append(impl.getRegisterCount()).append('\n');offset=0;
  for(int i=0;i<code.size();i++){
   Instruction ins=code.get(i);out.append(ins.getOpcode()).append('|');
   if(ins instanceof FiveRegisterInstruction r){int[] a={r.getRegisterC(),r.getRegisterD(),r.getRegisterE(),r.getRegisterF(),r.getRegisterG()};for(int n=0;n<r.getRegisterCount();n++)out.append(a[n]).append(',');}
   else if(ins instanceof RegisterRangeInstruction r){for(int n=0;n<r.getRegisterCount();n++)out.append(r.getStartRegister()+n).append(',');}
   else if(ins instanceof ThreeRegisterInstruction r)out.append(r.getRegisterA()).append(',').append(r.getRegisterB()).append(',').append(r.getRegisterC());
   else if(ins instanceof TwoRegisterInstruction r)out.append(r.getRegisterA()).append(',').append(r.getRegisterB());
   else if(ins instanceof OneRegisterInstruction r)out.append(r.getRegisterA());
   out.append('|');if(ins instanceof WideLiteralInstruction r)out.append(r.getWideLiteral());
   out.append('|');if(ins instanceof ReferenceInstruction r)out.append(ReferenceUtil.getReferenceString(r.getReference()));
   if(ins instanceof DualReferenceInstruction r)out.append("|REF2:").append(ReferenceUtil.getReferenceString(r.getReference2()));
   out.append('|');if(ins instanceof OffsetInstruction r)out.append(addresses.getOrDefault(offset+r.getCodeOffset(),-1));
   if(ins instanceof SwitchPayload r)for(var x:r.getSwitchElements())out.append("|S:").append(x.getKey()).append(':').append(x.getOffset());
   if(ins instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload r)out.append("|A:").append(r.getElementWidth()).append(':').append(r.getArrayElements());
   out.append('\n');offset+=ins.getCodeUnits();
  }
  for(var t:impl.getTryBlocks()){out.append("TRY:").append(addresses.get(t.getStartCodeAddress())).append(':').append(addresses.get(t.getStartCodeAddress()+t.getCodeUnitCount()));for(var h:t.getExceptionHandlers())out.append('|').append(h.getExceptionType()).append(':').append(addresses.get(h.getHandlerCodeAddress()));out.append('\n');}
  return out.toString();
 }
 public static void main(String[] args) throws Exception {
  Map<String,String> before=new HashMap<>();Set<String> after=new HashSet<>();Map<String,String> changed=new TreeMap<>();Map<String,String> added=new TreeMap<>();
  each(args[0],(c,m)->before.put(desc(m),hash(canonical(m))));
  each(args[1],(c,m)->{String d=desc(m),s=canonical(m);if(!after.add(d))throw new IllegalStateException("Duplicate "+d);String h=before.get(d);if(h==null)added.put(d,s);else if(!h.equals(hash(s)))changed.put(d,s);});
  Set<String> removed=new TreeSet<>(before.keySet());removed.removeAll(after);
  Map<String,String> oldChanged=new TreeMap<>();each(args[0],(c,m)->{String d=desc(m);if(changed.containsKey(d))oldChanged.put(d,canonical(m));});
  try(PrintWriter out=new PrintWriter(args[2])){
   for(var e:changed.entrySet())out.println("{\"kind\":\"changed\",\"method\":"+q(e.getKey())+",\"before\":"+q(oldChanged.get(e.getKey()))+",\"after\":"+q(e.getValue())+"}");
   for(var e:added.entrySet())out.println("{\"kind\":\"added\",\"method\":"+q(e.getKey())+",\"after\":"+q(e.getValue())+"}");
   for(String d:removed)out.println("{\"kind\":\"removed\",\"method\":"+q(d)+"}");
  }
  System.out.println("{\"before_methods\":"+before.size()+",\"after_methods\":"+after.size()+",\"changed\":"+changed.size()+",\"added\":"+added.size()+",\"removed\":"+removed.size()+"}");
 }
}
