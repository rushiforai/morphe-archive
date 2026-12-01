package dev.rikunode.futatabi.imageng;

import android.content.Context;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Isolated live-cache gate: compute a real exact-match rule in memory only. */
public final class NgRuntimeFeatureRows {
    public static final class Result {
        public final byte[] rows;
        public final int decoded;
        Result(byte[] rows, int decoded) { this.rows=rows; this.decoded=decoded; }
    }
    public static Result build(Context c, byte[] identities) throws Exception {
        if (!"com.nanasaki.ftutter.videogate".equals(c.getPackageName()))
            throw new IllegalStateException("isolated clone required");
        if (identities.length%24!=0) throw new IllegalArgumentException("row length");
        List<ImageNgCatalogIndex.Key> keys=new ArrayList<>();
        for(int at=0;at<identities.length;at+=24) {
            int n=identities[at+2]&255;
            if(identities[at]!=1||identities[at+1]!=1||n<10||n>20)
                throw new IllegalArgumentException("img/THUMB fixture required");
            ImageNgCatalogIndex.Key key=ImageNgCatalogIndex.key("https://img.2chan.net/b/",
                new String(identities,at+3,n,StandardCharsets.US_ASCII),ImageNgCatalogIndex.Variant.THUMB);
            if(key!=null)keys.add(key);
        }
        final byte[][] published={null};
        ImageNgRuntimeSession session=new ImageNgRuntimeSession(c,rows->{published[0]=rows;return true;});
        int decoded=session.replaceSnapshot(keys);
        if(decoded==0)throw new IllegalStateException("no real thumbnail features");
        ImageNgFeatures selected=null;
        for(ImageNgCatalogIndex.Key key:keys) {
            selected=session.feature(key);
            if(selected!=null)break;
        }
        if(selected==null)throw new IllegalStateException("selected thumbnail missing");
        ImageNgStore.Rule rule=new ImageNgStore.Rule(UUID.randomUUID().toString(),selected,
            ImageNgStore.Mode.EXACT,"img","",System.currentTimeMillis(),true);
        if(!session.publishRules(Collections.singletonList(rule))||published[0]==null||published[0].length==0)
            throw new IllegalStateException("real rule produced no decision");
        byte[] result=published[0];
        if(!session.publishRules(Collections.emptyList())||published[0].length!=0)
            throw new IllegalStateException("removed rule still matches");
        return new Result(result,decoded);
    }
}
