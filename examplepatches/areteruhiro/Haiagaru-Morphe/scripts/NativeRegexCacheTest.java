package app.morphe.extension.chmate;
import java.util.regex.*;
import java.util.*;
public final class NativeRegexCacheTest {
 public static void main(String[] args) {
  for(String expression:new String[]{"a+","(?i)abc","[あ-ん]+","(?<=x)y","a|b","^.*$"})
   for(int flags:new int[]{0,Pattern.CASE_INSENSITIVE,Pattern.MULTILINE}) {
    Pattern a=Pattern.compile(expression,flags),b=NativeRegexCache.compile(expression,flags);
    if(b!=NativeRegexCache.compile(expression,flags))throw new AssertionError("Not reused");
    for(String text:new String[]{"abc","xY","あいう","a\nb",""})
     if(!a.matcher(text).replaceAll("!").equals(b.matcher(text).replaceAll("!")))throw new AssertionError("Semantics changed");
   }
  try{NativeRegexCache.compile("[");throw new AssertionError("Invalid accepted");}catch(PatternSyntaxException expected){}
  for(int i=0;i<400;i++)NativeRegexCache.compile("pattern"+i);
  var original=new ArrayList<>(List.of("a","b"));var snapshot=NativeListSnapshot.copy(original);original.clear();
  if(!snapshot.equals(List.of("a","b")))throw new AssertionError("Mutable diff input");
  System.out.println("PASS regex flags/replacements/reuse/errors/eviction and asynchronous list isolation");
 }
}
