import com.android.tools.smali.dexlib2.analysis.*;import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.iface.instruction.*;import com.android.tools.smali.dexlib2.iface.reference.MethodReference;import java.util.*;import java.util.zip.*;import java.nio.file.*;
/** Verify wide register pair and reference types at the direct PageCache adder, plus caller/ABI inventory. */
class CacheReg{
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] as)throws Exception{
 List<byte[]> ds=new ArrayList<>();if(as[0].endsWith(".dex"))ds.add(Files.readAllBytes(Path.of(as[0])));else try(var z=new ZipFile(as[0])){for(var e:Collections.list(z.entries()))if(e.getName().matches("classes[0-9]*\\.dex")&&!as[0].endsWith(".mpp")||e.getName().equals("nicoid/helpers.mpe"))ds.add(z.getInputStream(e).readAllBytes());}
 List<ClassProvider> ps=new ArrayList<>();ClassDef cls=null; String type="Le/e/a/PageCache;";
 for(byte[] raw:ds){var d=new DexBackedDexFile(null,raw);ps.add(new DexClassProvider(d));for(var c:d.getClasses())if(c.getType().equals(type)){ok(cls==null,"duplicate");cls=c;}}
 ok(cls!=null,"missing");int sites=0,methods=0;Set<String> checked=new TreeSet<>();for(var m:cls.getMethods()){
  if(m.getName().equals("fetch")||m.getName().equals("saveFetched317"))throw new AssertionError("old shim remained");
  if(!Set.of("save","input","fetchDiskBridge251").contains(m.getName()))continue;
  methods++;var a=new MethodAnalyzer(new ClassPath(ps),m,null,false);ok(a.getAnalysisException()==null,m.getName()+": "+a.getAnalysisException());
  for(var ins:a.getAnalyzedInstructions()){if(!(ins.getInstruction() instanceof ReferenceInstruction x)||!(x.getReference() instanceof MethodReference r)||!type.equals(r.getDefiningClass())||!r.getName().equals("admit317"))continue;
  sites++;ok(checked.add(m.getName()),"duplicated");var call=(RegisterRangeInstruction)x;int first=call.getStartRegister();ok(call.getRegisterCount()==8,"arg-count");
  var want=List.of("(LongLo)","(LongHi)","(Reference,Ljava/lang/String;)","(Reference,[B)","(LongLo)","(LongHi)","(LongLo)","(LongHi)");
  for(int k=0;k<8;k++){var got=ins.getPreInstructionRegisterType(first+k).toString();ok(got.equals(want.get(k)),m.getName()+" v"+(first+k)+" "+got+" expected "+want.get(k));}
  System.out.println(m.getName()+" @0x"+Integer.toHexString(a.getInstructionAddress(ins))+" checked "+want);
  }
 }
 ok(sites==2&&methods==3&&checked.equals(Set.of("save","input")),"missing caller or bridge");System.out.println("PASS: both direct admit317 calls, all 16 DEX argument register types; fetchDiskBridge251 body analyzed");
 }
}
