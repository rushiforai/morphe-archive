package e.e.a;
public final class TabMotion241Test {
    public static void main(String[] args){
        if(TabMotion241.sameRefreshAnchor(null,null)||TabMotion241.sameRefreshAnchor("","")||
           TabMotion241.sameRefreshAnchor("sm1",null)||TabMotion241.sameRefreshAnchor("sm1","sm2")||
           !TabMotion241.sameRefreshAnchor("sm1","sm1"))throw new AssertionError("Refresh anchor policy");
        System.out.println("PASS 5 refresh anchor checks");
    }
}
