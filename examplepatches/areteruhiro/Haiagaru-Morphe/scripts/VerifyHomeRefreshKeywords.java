import app.morphe.extension.chmate.HomeRefreshKeywords;
import java.util.*;

public final class VerifyHomeRefreshKeywords {
 static int checks;
 static void equal(Object expected,Object actual,String label){checks++;if(!Objects.equals(expected,actual))throw new AssertionError(label+": "+expected+" != "+actual);}
 public static void main(String[] args){
  Object first=new Object(),second=new Object();
  equal(null,HomeRefreshKeywords.refresh(first,101),"no snapshot leaves null unchanged");
  ArrayList<String> keywords=new ArrayList<>(Arrays.asList("ChMate","Android"));
  HomeRefreshKeywords.observe(first,101,keywords);
  equal(keywords,HomeRefreshKeywords.refresh(first,101),"normal native list preserved");
  keywords.clear();
  equal(Arrays.asList("ChMate","Android"),HomeRefreshKeywords.refresh(first,101),"refresh keeps defensive snapshot");
  equal(null,HomeRefreshKeywords.refresh(second,101),"separate HOME model does not inherit keywords");
  List<?> copy=HomeRefreshKeywords.refresh(first,101);copy.clear();
  equal(Arrays.asList("ChMate","Android"),HomeRefreshKeywords.refresh(first,101),"consumer mutation does not corrupt snapshot");
  for(int i=0;i<10;i++){List<?> current=HomeRefreshKeywords.refresh(first,101);HomeRefreshKeywords.observe(first,101,current);equal(Arrays.asList("ChMate","Android"),current,"repeated refresh "+i);}
  HomeRefreshKeywords.update(first,101,Collections.emptyList());
  equal(Collections.emptyList(),HomeRefreshKeywords.refresh(first,101),"all keywords removed stays empty");
  HomeRefreshKeywords.update(first,101,Arrays.asList("New"));
  equal(Arrays.asList("New"),HomeRefreshKeywords.refresh(first,101),"edited keywords replace snapshot");
  HomeRefreshKeywords.update(first,101,null);equal(null,HomeRefreshKeywords.refresh(first,101),"native null when all keywords removed invalidates snapshot");
  HomeRefreshKeywords.update(null,101,null);
  System.out.println("PASS "+checks+" HOME refresh keyword snapshot checks");
 }
}
