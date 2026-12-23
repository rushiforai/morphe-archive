import dev.vtsal.blinkit.extension.DeliveryPromotionPolicy;
import com.blinkit.commons.ui.ui.snippets.type2.CrystalSnippetDataType2;
import com.zomato.ui.atomiclib.data.text.TextData;
import java.util.List;
import java.util.Map;
import com.blinkit.commons.ui.ui.customviews.qdzviewpagerv2.BViewPagerData;
import com.blinkit.commons.ui.ui.snippets.type68.BVImageTextSnippetType68Data;
import com.blinkit.commons.ui.ui.crystal.monetCarousel.CrystalCarouselData;
import com.blinkit.commons.ui.ui.crystal.monetCarousel.BV2ImageTextSnippetType68Data;
import com.blinkit.commons.ui.models.OverlayBadgeData;
import com.blinkit.commons.ui.base.data.MapData;
import com.zomato.ui.atomiclib.data.TagData;
import com.zomato.ui.atomiclib.data.button.ButtonData;
import com.blinkit.commonwidgetized.core.models.snippet.CwBaseSnippetModel;
import com.blinkit.commonwidgetized.core.models.page.response.pagelevel.CwPageLevelComponents;
import com.blinkit.commonwidgetized.core.models.page.response.pagelevel.sticky.CwPageLevelStickyDetails;
import com.blinkit.commonwidgetized.core.models.page.response.pagelevel.sticky.snippet.CwStickySnippetModel;
import com.blinkit.commonwidgetized.ui.models.page.response.CwPageResponse;
import com.blinkit.commonwidgetized.ui.models.response.CwResponse;
import com.blinkit.quickdelivery.quickDeliveryCrystalPage.view.cwtrackorder.viewmodel.CwTrackOrderViewModel;
public final class DeliveryPromotionPolicyTest {
    static CrystalSnippetDataType2 row(String title,String subtitle){
        CrystalSnippetDataType2 r=new CrystalSnippetDataType2();
        TextData t=new TextData();t.text=title;r.title=t;
        TextData s=new TextData();s.text=subtitle;r.subtitle=s;return r;
    }
    static TextData text(String value){TextData t=new TextData();t.text=value;return t;}
    static BVImageTextSnippetType68Data card(String badge,String cta){
        BVImageTextSnippetType68Data card=new BVImageTextSnippetType68Data();
        if(badge!=null){OverlayBadgeData overlay=new OverlayBadgeData();overlay.text=text(badge);card.overlayBadgesData=Map.of("bottom_right",List.of(overlay));}
        if(cta!=null){ButtonData b=new ButtonData();b.text=cta;card.bottomOverlayButton=b;}
        return card;
    }
    static BViewPagerData pager(Object... cards){BViewPagerData p=new BViewPagerData();p.items=List.of(cards);return p;}
    static CwBaseSnippetModel wrap(Object data){CwBaseSnippetModel r=new CwBaseSnippetModel();r.data=data;return r;}
    static void expect(boolean b,String message){if(!b)throw new AssertionError(message);}
    public static void main(String[] args){
        Object voucher=row("Your Free Zomato Voucher is unlocked!","Flat ₹300 OFF on your first order on Zomato");
        Object status=row("Packing your order","Arriving in 12 minutes");
        Object partner=row("Your delivery partner","Add a tip");
        Object mixed=row("Your Free Zomato Voucher is unlocked!","Contact support");
        Object other=row("Zomato","Order details");
        List<?> original=List.of(status,voucher,partner,mixed,other);
        List<?> result=DeliveryPromotionPolicy.filter(original);
        if(!result.equals(List.of(status,partner,mixed,other))||original.size()!=5)throw new AssertionError("Unsafe tracking filter");
        List<?> safe=List.of(status,partner,mixed,other);
        if(DeliveryPromotionPolicy.filter(safe)!=safe)throw new AssertionError("Unexpected list replacement");
        // Reproduce the user-visible "Ad" badge in an overlay map and Apply now.
        BVImageTextSnippetType68Data tata=card("Ad","Apply now");
        BVImageTextSnippetType68Data promo=card("Sponsored","Shop now");
        BVImageTextSnippetType68Data plain=card(null,null);
        BVImageTextSnippetType68Data unknown=card(null,"See information");
        BVImageTextSnippetType68Data control=card("Ad","Add more items");
        BVImageTextSnippetType68Data toggle=card("Ad",null);toggle.rightToggleButton=new Object();
        // Unbadged rotating shop and scratch-card slides on the tracking screen.
        BViewPagerData shopScratch=pager(card(null,"Shop now"),card(null,"Scratch now"));
        Object trackingStatus=row("Packing your order","Arriving in 12 minutes");
        expect(DeliveryPromotionPolicy.filterHeader(List.of(shopScratch,trackingStatus)).equals(List.of(trackingStatus)),"Tracking ad and scratch carousel");
        expect(DeliveryPromotionPolicy.filterHeader(List.of(pager(card(null,"Scratch now"),control),trackingStatus)).size()==2,"Keep order controls");
        expect(DeliveryPromotionPolicy.filterHeader(List.of(pager(card(null,"Shop now"),unknown),trackingStatus)).size()==2,"Keep unknown actions");
        BViewPagerData adPager=pager(tata,promo);
        BViewPagerData mixedPager=pager(tata,status);
        BViewPagerData promoAndControl=pager(tata,control);
        BViewPagerData promoAndToggle=pager(tata,toggle);
        BViewPagerData promoAndUnknown=pager(tata,unknown);
        BViewPagerData unlabelled=pager(plain);
        MapData map=new MapData();
        Object more=row("Forgot to add something?","Add more items");
        Object support=row("Contact support","Cancel order");
        Object tip=row("Delivery partner","Add a tip");
        List<?> rows=List.of(adPager,status,map,more,tip,support,mixedPager,promoAndControl,promoAndToggle,promoAndUnknown,unlabelled);
        List<?> expected=rows.subList(1,rows.size());
        expect(DeliveryPromotionPolicy.filterHeader(rows).equals(expected),"Only standalone ad pager removed");
        BViewPagerData required=pager(tata,promo);required.mandatoryItemIds=List.of("required");
        expect(DeliveryPromotionPolicy.filterHeader(List.of(required,map)).size()==2,"Mandatory items survive");
        expect(adPager.items.size()==2&&rows.size()==11,"No nested pager or input list mutation");
        expect(DeliveryPromotionPolicy.filterHeader(expected)==expected,"Protect ordinary/mixed cards");
        expect(DeliveryPromotionPolicy.filterHeader(List.of(pager(tata,plain),map)).equals(List.of(map)),"Ad header with passive media");
        BViewPagerData groupBadge=pager(plain,plain);OverlayBadgeData adOverlay=new OverlayBadgeData();adOverlay.text=text("Ad");groupBadge.overlayBadgeData=List.of(adOverlay);
        expect(DeliveryPromotionPolicy.filter(List.of(groupBadge,map)).equals(List.of(map)),"Pager-wide ad badge evidence");
        expect(DeliveryPromotionPolicy.filter(List.of(pager(tata,plain),map)).size()==2,"Do not infer ad-only outside header");
        CrystalCarouselData monet=new CrystalCarouselData();monet.items=List.of(new BV2ImageTextSnippetType68Data());
        expect(DeliveryPromotionPolicy.filter(List.of(monet,status)).equals(List.of(status)),"Dedicated monetization carousel");
        monet.items=List.of(new BV2ImageTextSnippetType68Data(),map);
        expect(DeliveryPromotionPolicy.filter(List.of(monet,status)).size()==2,"Dedicated mixed map carousel survives");
        TagData tag=new TagData();tag.tagText=text("Ad");BVImageTextSnippetType68Data tagged=card(null,null);tagged.tag=tag;
        expect(DeliveryPromotionPolicy.filter(List.of(tagged,status)).equals(List.of(status)),"Standalone tagged ad card");
        // New CW response path: exact tracking ViewModel only, header and body rows.
        CwPageResponse page=new CwPageResponse();CwResponse response=new CwResponse();page.response=response;
        CwBaseSnippetModel adRow=wrap(adPager), statusRow=wrap(status), mapRow=wrap(map), moreRow=wrap(more);
        response.snippets=List.of(adRow,statusRow,mapRow,moreRow);
        CwPageLevelComponents components=new CwPageLevelComponents();response.pageLevelComponents=components;
        CwPageLevelStickyDetails sticky=new CwPageLevelStickyDetails();components.sticky=sticky;
        CwStickySnippetModel adSticky=new CwStickySnippetModel();adSticky.snippet=adRow;
        CwStickySnippetModel statusSticky=new CwStickySnippetModel();statusSticky.snippet=statusRow;
        sticky.stickyHeaderSnippets=List.of(adSticky,statusSticky);sticky.stickyFooterSnippets=List.of(adSticky);
        List<?> originalCw=response.snippets,footer=sticky.stickyFooterSnippets,actions=List.of(new Object());
        response.pageActions=actions;
        Object toolbar=new Object();components.toolbarConfig=toolbar;
        DeliveryPromotionPolicy.filterCwPage(new Object(),page);
        expect(response.snippets==originalCw&&sticky.stickyHeaderSnippets.size()==2,"Non-tracking page untouched");
        DeliveryPromotionPolicy.filterCwPage(new CwTrackOrderViewModel(),page);
        expect(response.snippets.equals(List.of(statusRow,mapRow,moreRow))&&sticky.stickyHeaderSnippets.equals(List.of(statusSticky)),"CW tracking ad rows removed");
        expect(sticky.stickyFooterSnippets==footer&&response.pageActions==actions&&components.toolbarConfig==toolbar,"Footer, toolbar and actions untouched");
        List<?> filtered=response.snippets;
        DeliveryPromotionPolicy.filterCwPage(new CwTrackOrderViewModel(),page);
        expect(response.snippets==filtered,"Repeated refresh is idempotent");
        System.out.println("Tracking header ads, CW scope, mixed galleries and essential order controls passed");
    }
}
