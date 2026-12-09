import dev.vtsal.blinkit.extension.HistoryHintPolicy;
import java.util.Arrays;
import java.util.Collections;
public class HistoryHintPolicyTest {
    private static void check(boolean value){if(!value)throw new AssertionError("hint policy");}
    public static void main(String[] args){
        check(HistoryHintPolicy.matches("Search your",Arrays.asList("grocery orders","e-gift cards")));
        check(HistoryHintPolicy.matches("Search your",Arrays.asList(" E-Gift Cards ","Grocery  Orders")));
        check(HistoryHintPolicy.matches(null,Arrays.asList("Search your grocery orders","Search your e-gift cards")));
        check(!HistoryHintPolicy.matches("Search",Arrays.asList("stationery","pooja thali")));
        check(!HistoryHintPolicy.matches(null,Arrays.asList("grocery orders","e-gift cards")));
        check(!HistoryHintPolicy.matches("Search your",Arrays.asList("grocery orders","e-gift cards","other")));
        check(!HistoryHintPolicy.matches("Search your",Collections.singletonList("e-gift cards")));
        check(!HistoryHintPolicy.matches("Search your",null));
        System.out.println("Eight order-history hint policy checks passed");
    }
}
