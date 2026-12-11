package dev.vtsal.blinkit.extension;
import com.blinkit.commonwidgetized.core.models.snippet.CwBaseSnippetModel;
import com.blinkit.quickdelivery.ui.snippets.data.VerticalRvContainerData;
import com.blinkit.commons.ui.ui.snippets.type2.CrystalSnippetDataType2;
import com.blinkit.commons.ui.ui.snippets.typeheader.BImageTextSnippetHeaderType;
import com.blinkit.analytics.consumer.models.common.TrackingData;
import com.zomato.ui.atomiclib.data.text.TextData;
import com.zomato.ui.atomiclib.snippets.AccessibilityVoiceOverData;
import java.util.*;
public final class OrderCardReaderTest {
    static void ok(boolean b){if(!b)throw new AssertionError();}
    static TextData text(String s){TextData t=new TextData();t.text=s;return t;}
    static CwBaseSnippetModel wrap(String type,Object data){CwBaseSnippetModel w=new CwBaseSnippetModel();w.type=type;w.data=data;return w;}
    public static void main(String[] args){
        var header=new BImageTextSnippetHeaderType();
        TextData status=text("in 8 mins");status.prefixText="Delivered";header.titleData=status;
        TextData date=text("10 Nov");date.suffixText="2025";header.subtitleData=date;
        var crystal=new CrystalSnippetDataType2();crystal.subtitle=text("₹341");
        var container=new VerticalRvContainerData();
        container.items=Arrays.asList(wrap("header",header),wrap("crystal",crystal));
        var order=wrap("order_history_container_vr",container);
        var tracking=new TrackingData();tracking.commonAttributes=new HashMap<>();tracking.commonAttributes.put("order_id","123");order.tracking=tracking;
        var result=OrderCardReader.read(order);ok(result.claimed&&result.row!=null);
        ok(result.row.amount.toPlainString().equals("341"));
        ok(result.fields.stream().anyMatch(s->s.contains("Header.titleData.joined")));
        ok(result.fields.stream().noneMatch(s->s.contains("341")||s.contains("2025")));
        date.suffixText=null;ok(OrderCardReader.read(order).row!=null&&OrderCardReader.read(order).row.date==null);
        tracking.commonAttributes.put("checkout_time","2025-11-10");ok(OrderCardReader.read(order).row!=null);
        status.prefixText=null;ok(OrderCardReader.read(order).row==null);
        var accessible=new AccessibilityVoiceOverData();accessible.accessibilityTextToRead="Order delivered";status.contentDescription=accessible;
        ok(OrderCardReader.read(order).row!=null);
        crystal.subtitle2=text("Refund pending");ok(OrderCardReader.read(order).row==null);
        ok(!OrderCardReader.read(wrap("generic",container)).claimed);
        // Device-reported format, with status provided only by tracking.
        tracking.commonAttributes.remove("checkout_time");
        tracking.commonAttributes.put("order_status","delivered");
        status.contentDescription=null;header.titleData=text("Arrived in 12 minutes");
        header.subtitleData=text("10 Nov, 12:10 pm");header.leftUnderlinedSubtitleData=text("₹341");
        crystal.subtitle2=null;crystal.subtitle=null;
        var nativeCard=OrderCardReader.read(order);
        ok(nativeCard.row!=null&&nativeCard.row.date==null&&nativeCard.row.monthDay.equals(java.time.MonthDay.of(11,10)));
        ok(nativeCard.row.amount.compareTo(new java.math.BigDecimal("341"))==0);
        System.out.println("Native-shaped nested card fixtures and observed yearless format passed");
    }
}
