package e.e.a;
public final class Gesture239Test {
    private static void eq(int ms,String want){String actual=Gesture239.format239(ms);if(!actual.equals(want))throw new AssertionError(actual+" != "+want);}
    public static void main(String[] args){eq(-1,"00:00");eq(0,"00:00");eq(999,"00:00");eq(1000,"00:01");eq(59999,"00:59");eq(60000,"01:00");eq(3599999,"59:59");eq(3600000,"1:00:00");eq(3723000,"1:02:03");eq(Integer.MAX_VALUE,"596:31:23");System.out.println("PASS 10 timestamp format checks");}
}
