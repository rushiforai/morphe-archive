import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** Executes the shipped class's private inventory methods, not a duplicate model. */
public class RegistryProbe264 {
 static final Set<String> ADDED=Set.of("Le/e/a/DialogEntrance264;","Le/e/a/ExpressiveControl264;","Le/e/a/ExpressiveMotion264$Track;","Le/e/a/ExpressiveMotion264;","Le/e/a/MorphCommand264;");
 static final String ALL="cf64dc9dd7c8905151b5848afa06b1310c3d3096ae4ea4170974a07b63b72928";
 static final String OLD="3aa32037ebf2ed98a6bb194e1292cb4640436fa9e7306c9257d2a139e782e4d1";
 static final String NEW="d5d5274b44f7a75bba6c3eacee30725644ad3afc737394cd7f578cc37cbbbaa7";
 static int assertions=0;
 static void check(boolean x,String detail){assertions++;if(!x)throw new AssertionError(detail);}
 static String digest(Set<String> names)throws Exception{
  return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((String.join("\n",new TreeSet<>(names))+"\n").getBytes(StandardCharsets.UTF_8)));
 }
 static Method count,hash;
 static boolean exact(Set<String> x)throws Exception{
  try{return ((Integer)count.invoke(null,x))==16914&&ALL.equals(hash.invoke(null,x));}
  catch(InvocationTargetException e){
   if(e.getCause() instanceof IllegalStateException)return false;
   throw e;
  }
 }
 static Set<String> mutable(Set<String> x){return new TreeSet<>(x);}
 @SuppressWarnings("unchecked")
 static <E> E field(Class<?> c,String name)throws Exception{Field f=c.getDeclaredField(name);f.setAccessible(true);return (E)f.get(null);}
 public static void main(String[] a)throws Exception{
  Class<?> c=Class.forName("app.nicoid.patches.LegacyOkHttpPrune262");
  boolean newVersion=Boolean.parseBoolean(a[1]);
  count=c.getDeclaredMethod("baseCount",Collection.class);hash=c.getDeclaredMethod("baseHash",Collection.class);
  count.setAccessible(true);hash.setAccessible(true);
  Set<String> req=field(c,"ADDED221"), retired=field(c,"RETIRED223");
  Set<String> old=new TreeSet<>(Files.readAllLines(Path.of(a[0]))), fresh=mutable(old);fresh.addAll(ADDED);
  check(old.size()==18290&&fresh.size()==18295,"fixture exact merged counts");
  check(req.size()==(newVersion?1352:1347)&&digest(req).equals(newVersion?NEW:OLD),"actual runtime required set hash");
  check(exact(old)==!newVersion,"old exact inventory");
  check(exact(fresh)==newVersion,"new exact inventory");
  Set<String> good=newVersion?fresh:old;
  // Wrong hash at precisely the approved total count without disturbing mandatory types.
  Set<String> wrong=mutable(good);String ordinary=good.stream().filter(n->!req.contains(n)&&!retired.contains(n)&&n.startsWith("Lcom/sauzask/")).findFirst().orElseThrow();
  wrong.remove(ordinary);wrong.add("Le/e/a/UnreviewedClass264;");check(wrong.size()==good.size(),"equal-count fixture");check(!exact(wrong),"wrong hash rejected");
  // Required class absent, with and without replacement at the same count.
  for(String name:req.stream().sorted().limit(3).toList()){
   Set<String> missing=mutable(good);missing.remove(name);check(!exact(missing),"old mandatory missing");
   missing.add("Le/e/a/UnreviewedReplacement264;");check(!exact(missing),"old mandatory swapped");
  }
  // Every new type is mandatory individually: test plain omission and equal-count impostor.
  for(String name:ADDED){
   Set<String> missing=mutable(fresh);missing.remove(name);check(!exact(missing),"new mandatory missing");
   missing.add("Le/e/a/UnreviewedReplacement264;");check(!exact(missing),"new mandatory swapped");
  }
  Set<String> extra=mutable(good);extra.add("Le/e/a/ExpressiveMotion264$Other;");check(!exact(extra),"no wildcard/prefix allowance");
  Set<String> dead=mutable(good);dead.remove(ordinary);dead.add(retired.iterator().next());check(!exact(dead),"retired class cannot return at same count");
  System.out.println("PASS "+assertions+" actual inventory assertions ("+(newVersion?"dev.4":"dev.3")+")");
 }
}
