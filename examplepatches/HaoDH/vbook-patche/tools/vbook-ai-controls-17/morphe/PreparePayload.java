package vbook.ai138;
import java.io.*;import java.nio.file.*;import java.util.*;
import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.immutable.*;
public final class PreparePayload {
 public static void main(String[] a)throws Exception {
  if(a.length!=5)throw new IllegalArgumentException("stock.apk desired.apk method-allowlist.txt helper-type-prefix output-dir");
  Map<String,ClassDef> stock=DexSupport.apk(new File(a[0])), desired=DexSupport.apk(new File(a[1]));
  List<String> allow=new ArrayList<>();for(String l:Files.readAllLines(Paths.get(a[2]))){l=l.trim();if(!l.isEmpty()&&!l.startsWith("#"))allow.add(l);}if(allow.isEmpty()||new HashSet<>(allow).size()!=allow.size())throw new IllegalArgumentException("Empty/duplicate method allowlist");
  Map<String,List<Method>> grouped=new TreeMap<>();Properties guards=new Properties();StringBuilder report=new StringBuilder();
  for(String k:allow){int split=k.indexOf("->");if(split<1)throw new IllegalArgumentException(k);String type=k.substring(0,split);ClassDef old=stock.get(type), now=desired.get(type);if(old==null||now==null)throw new IllegalStateException("Missing native class "+type);Method m=DexSupport.methods(old).get(k), n=DexSupport.methods(now).get(k);if(n==null||(m==null&&!DexSupport.compat(n)))throw new IllegalStateException("Missing method "+k);String before=m==null?"absent":DexSupport.hash(m),after=DexSupport.hash(n);if(before.equals(after))throw new IllegalStateException("Allowlisted method unchanged "+k);guards.setProperty(k,before);grouped.computeIfAbsent(type,x->new ArrayList<>()).add(n);report.append(k).append('\t').append(before).append('\t').append(after).append('\n');}
  List<ClassDef> methods=new ArrayList<>(),helpers=new ArrayList<>();for(Map.Entry<String,List<Method>> e:grouped.entrySet())methods.add(new ImmutableClassDef(e.getKey(),1,"Ljava/lang/Object;",Collections.emptyList(),null,Collections.emptySet(),Collections.emptyList(),e.getValue()));
  if(!a[3].startsWith("L")||a[3].length()<7)throw new IllegalArgumentException("Helper prefix too broad");for(ClassDef c:desired.values())if(!stock.containsKey(c.getType())){if(!c.getType().startsWith(a[3]))throw new IllegalStateException("Unexpected new class "+c.getType());helpers.add(c);}if(helpers.isEmpty())throw new IllegalStateException("No helpers");
  Path out=Paths.get(a[4]);Files.createDirectories(out);Files.write(out.resolve("methods.dex"),DexSupport.dex(methods));Files.write(out.resolve("helpers.dex"),DexSupport.dex(helpers));try(OutputStream o=Files.newOutputStream(out.resolve("guards.properties"))){guards.store(o,"Canonical single-method DEX SHA-256; stock vBook 1.3.8 (42)");}Files.write(out.resolve("method-hashes.tsv"),report.toString().getBytes("UTF-8"));System.out.println("Prepared "+allow.size()+" native methods, "+helpers.size()+" helper classes");
 }
}
