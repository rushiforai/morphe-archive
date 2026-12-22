import dev.vtsal.blinkit.extension.CartValuePolicy;
import java.math.BigDecimal;
public final class CartValuePolicyTest {
    private static void equal(Object actual,Object expected){
        if(!java.util.Objects.equals(actual,expected))throw new AssertionError(actual+" != "+expected);
    }
    public static void main(String[] args){
        BigDecimal total=CartValuePolicy.line(CartValuePolicy.line(BigDecimal.ZERO,50),50);
        equal(CartValuePolicy.label("2 items",total),"2 items · ₹100");
        equal(CartValuePolicy.label("2 items · ₹100",BigDecimal.valueOf(50)),"2 items · ₹50");
        equal(CartValuePolicy.label("2 items · ₹100",null),"2 items");
        equal(CartValuePolicy.label("1 item",BigDecimal.valueOf(10.25)),"1 item · ₹10.25");
        equal(CartValuePolicy.label("1 item",BigDecimal.ZERO),"1 item · ₹0");
        equal(CartValuePolicy.label("View cart",total),"View cart");
        equal(CartValuePolicy.label("Checkout",total),"Checkout");
        equal(CartValuePolicy.label("2 items",CartValuePolicy.line(total,Double.NaN)),"2 items");
        equal(CartValuePolicy.label("2 items",CartValuePolicy.line(total,-1)),"2 items");
        equal(CartValuePolicy.label("2 items",CartValuePolicy.line(total,Double.POSITIVE_INFINITY)),"2 items");
        equal(CartValuePolicy.label("2 items",new BigDecimal("10.235")),"2 items · ₹10.24");
        equal(CartValuePolicy.count("3 items · ₹250"),3);
        equal(CartValuePolicy.count(" 3 items "),3);
        equal(CartValuePolicy.count("View cart"),-1);
        equal(CartValuePolicy.label("0 items",total),"0 items");
        // Cart close can rebind a stock count after the decorated label.
        BigDecimal amount=new BigDecimal("341");
        String before=CartValuePolicy.label("5 items",amount);
        equal(before,"5 items · ₹341");
        equal(CartValuePolicy.label("5 items",amount),before);
        equal(CartValuePolicy.label("5 items",null),"5 items");
        equal(CartValuePolicy.label("5 items",new BigDecimal("299")),"5 items · ₹299");
        equal(CartValuePolicy.label("5 items · ₹341",new BigDecimal("299")),"5 items · ₹299");
        equal(CartValuePolicy.label("5 items · ₹341",null),"5 items");
        equal(CartValuePolicy.source(3,true,3,3,true,2,2),1);
        equal(CartValuePolicy.source(3,true,2,2,true,3,3),2);
        equal(CartValuePolicy.source(3,true,5,3,true,2,2),1);
        equal(CartValuePolicy.source(3,true,2,2,true,4,4),0);
        equal(CartValuePolicy.source(0,true,3,3,true,3,3),0);
        equal(CartValuePolicy.source(-1,true,5,3,true,4,3),2);
        equal(CartValuePolicy.source(3,true,3,3,true,3,3),1);
        equal(CartValuePolicy.source(3,false,3,3,true,3,3),2);
        System.out.println("29 live cart value policy cases passed");
    }
}
