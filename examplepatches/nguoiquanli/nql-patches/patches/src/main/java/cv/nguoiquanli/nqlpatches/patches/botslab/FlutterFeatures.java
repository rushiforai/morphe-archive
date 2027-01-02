// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.botslab;

import java.nio.ByteBuffer;
import java.util.*;

/** Independent discovery rules shared by different Flutter layout generations. */
final class FlutterFeatures {
    private final ByteBuffer b;
    private final DartIndex d;
    private final Map<String,Integer> landmarks;
    private final Map<String,String> found;
    private int empty;
    private static final int NOP=0xd503201f;
    private static final String BAR="_BottomNavigationBar build showGuideRedDot=";
    FlutterFeatures(ByteBuffer b,DartIndex d,Map<String,Integer> landmarks,Map<String,String> found) {
        this.b=b; this.d=d; this.landmarks=landmarks; this.found=found;
    }
    private int at(String key) { return Math.max(0,landmarks.getOrDefault(key,0)); }
    private int op(int a) { return a>0 && a<=b.limit()-4?b.getInt(a):0; }
    private static int jump(int a,int target) { return 0x14000000 | (((target-a)>>2)&0x3ffffff); }
    private static int eq(int a,int target) { return 0x54000000 | (((target-a)>>2&0x7ffff)<<5); }
    private int testTarget(int p) { return p+((op(p)<<13)>>16); }
    private int call(int p) { return p+((op(p)<<6)>>4); }
    private static String word(int pc,int old,int code) {
        if (old==code) return "";
        return Integer.toHexString(pc)+" "+Integer.toHexString(old)+" "+Integer.toHexString(code)+"\n";
    }
    private String edit(int pc,int... code) {
        StringBuilder s=new StringBuilder();
        for(int x:code) { s.append(word(pc,op(pc),x)); pc+=4; }
        return s.toString();
    }
    private void add(String id,String edits) {
        if (!edits.isEmpty()) found.putIfAbsent(id,edits);
    }
    private int between(String key,int start,int end) {
        int result=0;
        for(int p:d.sites(key)) if(p>=start && p<end) {
            if(result!=0) return 0;
            result=p;
        }
        return result;
    }

    // Read the original YAML and JSON normally. At the typed map read replace only
    // the value spilled to the selected UI field. Restoring this word restores the
    // real application default even when the configuration comes from a cache.
    private void group(String primary,String secondary) {
        String additional=found.remove(secondary);
        if (additional!=null) found.merge(primary,additional,String::concat);
    }
    private void config() {
        int home=d.only("home_multi_screen_preview");
        if(home>0) for(String key:DartIndex.FLAGS) {
            int site=between(key,home-0x2000,home+0xa000);
            if(site==0 || op(site+8)!=0xa90001f0 || op(site+12)!=0xd2800004) continue;
            int call=site+28;
            if(op(call)!=0xd63f03c0) call+=4;
            if(op(call)!=0xd63f03c0 || op(call+4)!=0xaa0003e3 || op(call+8)!=0xaa1603e2 ||
                    op(call+12)!=0xaa1603e1) continue;
            boolean spill=(op(call+16)&0xffe00fff)==0xf80003a3 ||
                    ((op(call+16)&0xffe0001f)==0x92800011 && op(call+20)==0xf8316ba3);
            if (spill) add(key,edit(call+4,0x9100c2c3)); // x3 = Dart false
        }
        group("ad_fold_banner","user_ad_hyper_link");
        group("app_amazon_config","app_oversea_mall_config");
        group("hasAilab","ailab_tab_default_show");
        for(int site:d.sites("supportMall")) {
            int p=site+16;
            if(op(p)==0xd63f03c0 && op(p+4)==0x6b16001f && op(p+8)==0x54000061 &&
                    op(p+12)==0x910082c4 && op(p+20)==0xaa0003e4 &&
                    d.near("supportAITag",p+24,p+88))
                add("AI_STORE",edit(p+12,0x9100c2c4)+edit(p+20,0x9100c2c4));
        }
    }

    // Branch only to the original skip target of a typed boolean gate that
    // encloses the named tab. Store has several constructors sharing one join.
    private void tab(String key,String label,int base,int end) {
        int site=between(label,base,end);
        if (site<=0) return;
        for(int p=site-256;p<site;p+=4) {
            if((op(p)&0xfef80000)!=0x36200000) continue;
            int target=testTarget(p);
            if (target>site+240 && target<site+1200 && target<=end) {
                add(key,edit(p,jump(p,target)));
                return;
            }
        }
    }
    private void navigation() {
        for(int cloud:d.sites("tab_Cloud_Intelligence_Home")) {
            int secure=between("tab_Secure_Plus",cloud-1900,cloud);
            int message=between("tabMessage",cloud-3000,cloud-1000);
            if (secure==0 || message==0 || !d.near("EventsNavigatorTab",message,secure)
                    || !d.near("HomeNavigatorTab",message-500,message)) continue;
            tab("ACTIVITY","tabMessage",message-240,secure);
            tab("SECURE_TAB","tab_Secure_Plus",secure-240,cloud);
            tab("INTELLIGENCE","tab_Cloud_Intelligence_Home",cloud-180,cloud+960);
            int start=0,last=0,count=0;
            for(int p:d.sites("tabMall")) if(p>cloud && p<cloud+4200) {
                if (start==0) start=p;
                last=p; count++;
            }
            if(count!=3 || !d.near("tabOverSeaMall",start,last)) continue;
            int from=0,to=0;
            for(int p=start-180;p<start;p+=4) if ((op(p)&0xffe00fff)==0xf84003a0 &&
                    (op(p+4)&0xffe00fff)==0xb8400001 && op(p+8)==0x8b1c8021 &&
                    op(p+12)==0x6b16003f && (op(p+16)&0xff00001f)==0x54000000 &&
                    (op(p+24)&0xfff8001f)==0x37200000) from=p;
            int dynamic=between("DynamicH5NavigatorTab",last,last+800);
            if(dynamic==0) continue;
            for(int p=dynamic+40;p<dynamic+220;p+=4) if((op(p)>>>26)==37 &&
                    (op(p+4)&0xffe00fff)==0xf84003a0 && (op(p+8)&0xfff8001f)==0x36200000) to=p+4;
            if (from!=0 && to!=0) add("STORE",edit(from,jump(from,to)));
            if (d.near("ConsumerNavigatorTab",last,last+3000)) tab("SUPPORT","support",last,last+3000);
            break;
        }
    }

    private void compactBar() {
        int p=d.only(BAR);
        // Early builds omit the empty-list guard. Reuse the debug log body; the
        // state is already saved. Leave the allocator and all later call PCs alone.
        if(p==0 || p!=at("BAR_DEBUG") || op(p-180)!=0xf81e83a4 || op(p+0x108)!=0xb8443004 ||
                op(p+0x208)!=0xaa1d03ef || op(p+0x210)!=0xd65f03c0) return;
        add("SINGLE_TAB",edit(p,0xf85e83a0,0xb8443000,0x8b1c8000,0xb840b001,0x7100083f,
                0x54000008|((p+76-(p+20))<<3),empty,jump(p+28,p+0x208)));
    }

    private void compactDrawer(int tag) {
        int second=tag+0x214, tail=tag+0x304, shared=tag+0x98;
        int offer=d.only("activity_service"), order=offer-44;
        if (tag!=at("TWO_LISTS") || !d.near("itemList",second,second+4)
                || !d.near("my_order",order,order+4) || !d.near("assets/oversea_drawer/icon_orders.png",order+24,order+28)
                || !d.near("assets/oversea_drawer/icon_offer.png",offer+24,offer+28)
                || op(tag-24)!=0xf81f03a3 || op(second-24)!=0xf81f03a3 || op(tag-48)!=0x5400062a
                || op(tag-184)!=0xd10101ef || op(second-152)!=0xd10101ef) return;
        // The original two builders use identical 64-byte frames and identical
        // card tails. Share the tail only when every word and call destination agree.
        for(int i=0;i<44*4;i+=4) {
            if(op(tail+i)==op(shared+i)) continue;
            if(op(tail+i)>>>26!=37 || call(tail+i)!=call(shared+i)) return;
        }
        int check=tail+4, pred=tail+16, orders=pred+16, offers=pred+28;
        int miss=pred+32, first=pred+40, secondKey=pred+64, hit=pred+112;
        // x3 is the row, x2 the input index. Save the original spill on a miss.
        // A match increments only the input and returns to this loop's own header.
        String s=edit(tail,jump(tail,shared),0xb840b001,0x34000001|(((tag-128-check-4)>>2&0x7ffff)<<5),
                jump(check+8,tag+148));
        s+=edit(pred,0xb841b061,0x8b1c8021,0xf8407024,0xf100409f, NOP,NOP,0xf100809f,NOP,
                0xf81f03a3,0xd65f03c0);
        s+=edit(first,op(order),op(order+4),0xf840f024,0xf840f205,0xeb05009f,eq(first+20,hit));
        // Failed order comparisons must return before the longer 16-byte read.
        s+=edit(secondKey,jump(secondKey,miss),op(offer),op(offer+4),0xf840f024,0xf840f205,0xeb05009f,
                eq(secondKey+24,miss)|1,0xf8417024,0xf8417205);
        s+=edit(pred+100,0xeb05009f,eq(pred+104,miss)|1,NOP,0x91000442,0xf85e03a0,0xd10113de,0xd65f03c0);
        for(int t:new int[]{tag,second}) s+=edit(t-24,0x94000000|((pred-(t-24))>>2));
        s+=edit(tag-48,eq(tag-48,check)|10);
        add("ROW_LOOP",s);
        add("ORDERS",word(orders,NOP,eq(orders,first)));
        add("OFFERS",word(offers,NOP,eq(offers,secondKey+4)));
    }

    private void banners() {
        int p=at("SLIVERS");
        if (p==0 || !d.near("_SecureAdBanner",p,p+1024) || op(p)!=0xd28002c2 || op(p+232)!=0xd28002c0) return;
        // Preserve Header, spacer, QuickMenu, spacer, Settings, Logout, footer.
        int[] fields={128,140,152,164,176,188};
        String edits=edit(p,0xd28001c2)+edit(p+24,jump(p+24,p+132))+edit(p+232,0xd28001c0);
        for(int i=0;i<fields.length;i++) {
            int site=p+fields[i]+12;
            if(op(site)!=(0xb8000010|((35+4*i)<<12))) return;
            edits+=edit(site,op(site)-(16<<12));
        }
        add("BANNERS",edits);
    }

    private String shrink(int p) {
        return p>0 && op(p)==0xa9bf79fd && op(p+4)==0xaa0f03fd ? edit(p,empty,0xd65f03c0) : "";
    }
    private void boxes(String key,int start,int end) {
        String result="";
        for(int i=start;i<end;i++) {
            String patch=shrink(at("BOX"+i));
            if(patch.isEmpty()) return;
            result+=patch;
        }
        if(start==0) {
            int p=at("LIVE_SLIVER");
            if(p==0 || op(p)!=0x37200381) return;
            result+=edit(p,empty,0xf81f03a0,jump(p+8,p+236));
        }
        add(key,result);
    }
    private void recorder() {
        int site=at("STACK");
        if (site==0 || op(site)>>>26!=37) return;
        int alloc=call(site), count=0;
        String s="";
        // Validate all three callers against the same floating-widget allocator.
        for (int p=site;p<Math.min(b.limit()-32,site+0x300000);p+=4) {
            if (op(p)>>>26!=37 || call(p)!=alloc || op(p+4)!=0xaa0003e3 ||
                    op(p+16)!=0xb800b060 || op(p+24)!=0xb8007060) continue;
            int spill=op(p+12);
            if ((spill&0xffe00fff)!=0xf80003a3) continue;
            s+=edit(p,empty,spill&~31,jump(p+8,p+28));
            count++;
        }
        if(count==3) add("RECORDER",s);
    }
    private void ads() {
        int p=at("HOME_A"), q=at("HOME_B");
        String home=shrink(at("HOME_C"));
        if (p>0 && q>0 && op(p)==0x54000580 && op(q)==0x37200140 && !home.isEmpty())
            add("HOME_ADS",edit(p,jump(p,p+176))+edit(q,jump(q,q+232))+home);
        String a=shrink(at("PROFILE_A")), c=shrink(at("PROFILE_B")), e=shrink(at("PROFILE_C"));
        if(!a.isEmpty() && !c.isEmpty() && !e.isEmpty() && at("PROFILE_C")==at("PROFILE_B")+60
                && d.near("AdGuideBanner",at("PROFILE_C"),at("PROFILE_C")+80))
            add("PROFILE_BANNERS",a+c+e);
        p=at("CAM_SLIVER");
        String camera=shrink(at("CAM_BOX"));
        if (p>0 && op(p)==0x37200421 && !camera.isEmpty())
            add("CAMERA",edit(p,empty,0xf81f03a0,jump(p+8,p+296))+camera);
        p=at("BELL_SLIVER");
        if (p>0 && op(p+8)==0x37200401) add("DOORBELL",edit(p,empty,0xf81a03a0,jump(p+8,p+428)));
        boxes("LIVE_BANNERS",0,5);
        boxes("FLOATING",5,9);
        recorder();
    }
    private void reminders() {
        int a=at("REMIND_A"), b=at("REMIND_B"), c=at("REMIND_C");
        if(a==0 || b==0 || c==0) return;
        String s="";
        for(int p:new int[]{a,a+52,a+104,b,c,c+68,c+136,c+296}) {
            if(op(p)!=0x54000061 && op(p)!=0x54000041) return;
            s+=edit(p,NOP);
            if(p<c) {
                if((op(p+4)&~1)!=0x910082c0) return;
                s+=edit(p+4,op(p+4)+0x4000);
            }
        }
        for(int site:d.sites("openOldMemberPurchaseTip")) {
            int p=site+28,dest=testTarget(p);
            if ((op(p)&0xfff8001f)==0x37200000 && op(dest)==0xaa1603e0 &&
                    d.near("openOldMemberPurchaseTip",site+4,dest)) {
                add("REMINDERS",s+edit(p,jump(p,dest)));
                return;
            }
        }
    }
    void resolve() {
        config();
        navigation();
        reminders();
        int toolbar=at("TOOLBAR");
        if(toolbar>0 && op(toolbar+84)==0xf85c03a4 && op(toolbar+160)==0x372002c1) {
            add("SHIELD",edit(toolbar,op(toolbar+84),0xd2800025,0xf81a03a5,jump(toolbar+12,toolbar+152)));
            add("INBOX",edit(toolbar+160,jump(toolbar+160,testTarget(toolbar+160))));
        }
        banners();
        for(int tag:d.sites("tagList")) {
            for (int a=tag-384;a<tag-12;a+=4) {
                if ((op(a)&0xffc003ff)!=0xf9400360 || op(a+4)!=0xaa1d03ef ||
                        op(a+8)!=0xa8c179fd || op(a+12)!=0xd65f03c0) continue;
                if (!d.near("itemList",tag+320,tag+1024)) continue;
                empty=op(a);
                compactDrawer(tag);
                break;
            }
        }
        if (empty!=0) {
            compactBar();
            ads();
        }
        // The two-list UI predates these placements. Distinguish a known absence
        // (empty recipe, no switch) from a builder we failed to identify (null).
        if (at("TWO_LISTS")>0 && d.contains("DynamicH5NavigatorTab") && found.containsKey("STORE")) {
            if (!d.contains("ConsumerNavigatorTab")) found.putIfAbsent("SUPPORT","");
            if (!d.contains("assets/images/cloud_promo_background.png")) found.putIfAbsent("HOMEBASE","");
        }
    }
}
