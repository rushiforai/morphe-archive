// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.botslab;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Index only the string loads used by Botslab UI builders, not all Dart objects.
 * No file offsets, version numbers, class IDs or pool slots are assumed. */
final class DartIndex {
    static final String[] FLAGS = {
        "home_multi_screen_preview", "home_feedback_button", "home_small_view", "home_add_scene",
        "common_aiskills_service", "my_order", "ad_fold_banner", "user_ad_hyper_link",
        "hasAilab", "ailab_tab_default_show", "app_amazon_config", "app_oversea_mall_config",
        "camera_device_abroad_insurance"
    };
    private final ByteBuffer b;
    private final int text;
    private final Map<String,List<Integer>> uses = new HashMap<>();
    private final Map<Integer,String> pool = new HashMap<>();
    private final Set<String> names=new HashSet<>();
    boolean contains(String key) { return names.contains(key); }
    // Filter unrelated pool loads before boxing offsets on the ARM64 scan.
    private final boolean[] usedSlot=new boolean[16384];
    private int pos;
    private DartIndex(ByteBuffer image,int text) {
        this.b=image;
        this.text=text;
    }
    static DartIndex create(ByteBuffer b,int text) {
        DartIndex index=new DartIndex(b,text);
        try {
            index.parse();
        } catch (IllegalArgumentException | IndexOutOfBoundsException unsupported) {
            index.pool.clear();
        }
        return index;
    }
    private int next() {
        if (pos>=text) throw new IllegalArgumentException();
        return b.get(pos++)&255;
    }
    // Dart's snapshot counts are little-endian base 128. Object references are
    // big-endian and both encodings use a high bit on the final byte.
    private int number(boolean ref) {
        int value=0;
        for (int shift=0;shift<=28;shift+=7) {
            int c=next();
            value=ref ? (value<<7)|(c&127) : value|((c&127)<<shift);
            if (c>=128 && value>=0) return value;
        }
        throw new IllegalArgumentException();
    }
    private int count() { return number(false); }
    private int find(byte[] bytes,int start,int end) {
        outer: for (int p=start;p<=end-bytes.length;p++) {
            for (int i=0;i<bytes.length;i++) if (b.get(p+i)!=bytes[i]) continue outer;
            return p;
        }
        return -1;
    }
    private void parse() {
        Set<String> keys=new HashSet<>(Arrays.asList(FLAGS));
        Collections.addAll(keys,"debug_mode","HapticFeedbackType.lightImpact","activity_service",
            "tagList","thirdList","itemList","assets/oversea_drawer/icon_orders.png",
            "assets/oversea_drawer/icon_offer.png","supportMall","supportAITag",
            "tabMall","tabOverSeaMall","tabMessage","EventsNavigatorTab","HomeNavigatorTab",
            "tab_Secure_Plus","tab_Cloud_Intelligence_Home","ConsumerNavigatorTab","support",
            "DynamicH5NavigatorTab","IntelligeNavigatorTab","_BottomNavigationBar build showGuideRedDot=",
            "openOldMemberPurchaseTip","_SecureAdBanner","assets/images/cloud_promo_background.png",
            "AdGuideBanner","home_screen","user_profile_screen","ailab_entry_model",
            "main_entry_model","feature_camera","MessageScreen","tabProfile");
        byte[] end="compressed-pointers\0".getBytes(StandardCharsets.US_ASCII);
        int base, n;
        pos=0;
        while (true) {
            int p=find(end,pos,Math.min(text,0x100000));
            if (p<0) return;
            pos=p+end.length;
            base=count();
            count(); count(); count(); count(); count();
            n=count();
            if (n>=10000 && n<1500000) break;
        }
        int[] sizes=new int[n];
        for (int i=0;i<n;i++) sizes[i]=count();
        // Locate the fill cluster from the lengths in its allocation cluster.
        int first=pos;
        for (int p=first;p<text;p++) {
            if ((b.get(p)&255)!=(sizes[0]<128?128+sizes[0]:sizes[0]&127)) continue;
            pos=p;
            int i=0;
            while (i<12 && count()==sizes[i]) {
                pos+=(sizes[i]>>>1)*(1+(sizes[i]&1));
                i++;
            }
            if (i==12) { first=p; break; }
        }
        pos=first;
        Map<Integer,String> strings=new HashMap<>();
        byte[] tmp=new byte[96];
        for (int i=0;i<n;i++) {
            int size=count();
            if (size!=sizes[i]) return;
            int bytes=(size>>>1)*(1+(size&1));
            if (bytes<0 || bytes>text-pos) return;
            if ((size&1)==0 && bytes>4 && bytes<=tmp.length) {
                int ch=b.get(pos)&255;
                if (ch>=65 && ch<=122) {
                    for (int j=0;j<bytes;j++) tmp[j]=b.get(pos+j);
                    String s=new String(tmp,0,bytes,StandardCharsets.US_ASCII);
                    if (keys.contains(s)) strings.put(base+1+i,s);
                }
            }
            pos+=bytes;
        }
        // The start of the global pool includes consecutive VM references.
        // Derive the base from a run, validate its count and resolve the keys.
        for (int p=pos+3;p<text-32;p++) {
            if (b.get(p)!=17 || b.get(p+3)!=17 || b.get(p+6)!=17 || b.get(p+9)!=17
                    || b.get(p+12)!=17 || b.get(p+2)+1!=b.get(p+5)
                    || b.get(p+5)+1!=b.get(p+8) || b.get(p+8)+1!=b.get(p+11)) continue;
            pos=p-3;
            int slots=count();
            if (pos!=p || slots<20000 || slots>2000000) continue;
            Map<Integer,String> candidate=new HashMap<>();
            for (int i=0;i<slots;i++) {
                int tag=next();
                if (tag==17 || tag==1) {
                    String key=strings.get(number(true));
                    if (key!=null) candidate.put(16+i*8,key);
                } else if (tag==0 || tag==16) { while (next()<128) { /* 64-bit immediate */ } }
                else if ((tag&15)!=0 && (tag&15)!=1 && (tag&15)!=2) break;
            }
            if (candidate.size()>=12) {
                pool.putAll(candidate);
                for (int offset:candidate.keySet()) usedSlot[(offset>>>3)&16383]=true;
                names.addAll(strings.values());
                return;
            }
        }
    }

    void visit(int pc,int op) {
        if (pool.isEmpty()) return;
        int offset;
        if ((op&0xffc003e0)==0x91400360 && pc+8<=b.limit()) {
            int load=b.getInt(pc+4);
            if ((load&0xffc003e0)!=(0xf9400000|((op&31)<<5))) return;
            offset=((op>>>10&4095)<<12)+((load>>>10&4095)<<3);
        } else if ((op&0xffc003e0)==0xf9400360) offset=(op>>>10&4095)<<3;
        else return;
        if (!usedSlot[(offset>>>3)&16383]) return;
        String key=pool.get(offset);
        if (key!=null) uses.computeIfAbsent(key,k->new ArrayList<>()).add(pc);
    }
    List<Integer> sites(String key) { return uses.getOrDefault(key,Collections.emptyList()); }
    int only(String key) { List<Integer> list=sites(key); return list.size()==1?list.get(0):0; }
    boolean near(String key,int start,int end) {
        for (int at:sites(key)) if (at>=start && at<end) return true;
        return false;
    }
}
