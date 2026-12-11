import dev.vtsal.blinkit.extension.OrderCardPolicy;
import dev.vtsal.blinkit.extension.SpendingLedger;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
public final class OrderCardPolicyTest{
    static void ok(boolean b){if(!b)throw new AssertionError();}
    static OrderCardPolicy.Evidence card(String...text){
        OrderCardPolicy.Evidence e=new OrderCardPolicy.Evidence();
        e.action("grofers://widgetized/order_details/123");
        for(String s:text)e.text(s);return e;
    }
    public static void main(String[] args){
        var a=card("Delivered in 8 mins","10 Nov 2025, 12:10 PM · ₹341");
        ok(a.row()!=null&&a.row().amount.compareTo(new BigDecimal("341"))==0&&a.row().date.equals(LocalDate.of(2025,11,10)));
        var b=card("Order delivered","Nov 10, 2025","Order total: INR 341.00","₹341");
        ok(b.row()!=null);
        ok(card("Delivered","10 Nov 2025","₹341","₹100").row()==null);
        ok(card("Delivered","10 Nov 2025","11 Nov 2025","₹341").row()==null);
        ok(card("Delivered","10 Nov","₹341").row()!=null&&card("Delivered","10 Nov","₹341").row().date==null);
        ok(card("Delivered","10 Nov 2025","₹100 saved").row()==null);
        ok(card("Will be delivered","10 Nov 2025","₹341").row()==null);
        ok(card("Delivered","10 Nov 2025","₹341","Partially refunded").row()==null);
        ok(card("Delivered","Cancelled","10 Nov 2025","₹341").row()==null);
        var cancelled=card("Cancelled");
        ok(cancelled.row()!=null&&cancelled.row().amount==null);
        var c=card("Delivered on 10 Nov 2025","Total paid: ₹341");ok(c.row()!=null);
        c.id("456");ok(c.row()==null);
        ok(OrderCardPolicy.detailId("https://example.com/order_details/123")==null);
        ok(OrderCardPolicy.detailId("grofers://widgetized/order_details/0")==null);
        ok(OrderCardPolicy.detailId("grofers://widgetized/order_details/123/extra")==null);
        ok(OrderCardPolicy.detailId("grofers://widgetized/order_details/123?ref=test").equals("123"));
        var noId=new OrderCardPolicy.Evidence();noId.text("Delivered · 10 Nov 2025 · ₹341");ok(noId.row()==null);
        ok(!a.shape().contains("341")&&!a.shape().contains("123")&&!a.shape().contains("2025"));
        SpendingLedger ledger=new SpendingLedger();ledger.merge(Arrays.asList(a.row(),b.row()));ok(ledger.delivered().size()==1);
        ledger.merge(Arrays.asList(cancelled.row()));ok(ledger.delivered().isEmpty());
        ok(card("**Delivered** in 9 mins","10th Nov 2025, 12:10pm · ₹341").row()!=null);
        ok(card("Delivered in 1 hr 10 mins","10 Nov 2025","₹341").row()!=null);
        ok(card("Delivered in 8 mins - 10 Nov 2025","₹341").row()!=null);
        ok(card("Order was delivered.","10 Nov 2025","₹341").row()!=null);
        ok(card("Delivered","Yesterday","₹341").row()!=null);
        ok(card("Delivered","10 Nov, 12:10 PM","₹341").row()!=null&&card("Delivered","10 Nov, 12:10 PM","₹341").row().monthDay.equals(java.time.MonthDay.of(11,10)));
        ok(card("Delivered","10 Nov 2025","₹341","Refund pending").row()==null);
        ok(card("Expected delivery in 8 mins","10 Nov 2025","₹341").row()==null);
        var metadata=card("₹341");metadata.explicitDate("2025-11-10");metadata.explicitStatus("ORDER_DELIVERED");ok(metadata.row()!=null);
        String template=OrderCardPolicy.template("Delivered in 8 mins · 10 Nov 2025 · ₹341 PrivateName 998877");
        ok(template.contains("delivered in # mins")&&template.contains("<month>")&&template.contains("<word>"));
        ok(!template.contains("341")&&!template.contains("2025")&&!template.contains("PrivateName")&&!template.contains("998877"));
        var missing=card("₹341","10 Nov, 12:10 pm");missing.explicitStatus("delivered");
        ok(missing.row()!=null&&missing.row().date==null);
        ok(card("Delivered","30 Feb, 12:10 PM","₹341").row()==null);
        ok(card("Delivered","10 Nov","11 Nov","₹341").row()==null);
        ok(card("Delivered","10 Nov","11 Nov 2025","₹341").row()==null);
        ok(card("Delivered","10 Nov","10 Nov 2025","₹341").row().date.equals(LocalDate.of(2025,11,10)));
        ok(card("Cancelled","10 Nov, 12:10 PM","₹341").row().amount==null);
        System.out.println("Scoped card policy, yearless native dates and redaction cases passed");
    }
}
