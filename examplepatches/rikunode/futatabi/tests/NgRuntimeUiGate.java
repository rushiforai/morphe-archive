package dev.rikunode.futatabi.imageng;

import android.app.Activity;
import android.app.Instrumentation;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.PopupWindow;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongSupplier;

/** Test-only UI path; never attaches to the user's real app. */
public final class NgRuntimeUiGate {
    private static void stage(Instrumentation i,String name) {
        Bundle b=new Bundle(); b.putString("stage",name); i.sendStatus(1,b);
    }
    private static void waitChange(AtomicInteger n,int expected) {
        long deadline=SystemClock.uptimeMillis()+45000;
        while(n.get()<expected&&SystemClock.uptimeMillis()<deadline)SystemClock.sleep(100);
        if(n.get()!=expected)throw new IllegalStateException("UI mutation not observed: "+expected);
    }
    public static void run(Instrumentation i,Activity a,ImageNgCatalogIndex.Key key,
            ImageNgFeatures f,byte[] identities,ImageNgRuntimeSession.Publisher pub,
            LongSupplier counters,Bundle result)throws Exception {
        if(!"com.nanasaki.ftutter.videogate".equals(a.getPackageName())||
                !"img".equals(key.board)||key.variant!=ImageNgCatalogIndex.Variant.THUMB)
            throw new IllegalStateException("isolated img THUMB required");
        ImageNgStore store=ImageNgStore.open(a);
        if(!store.list().isEmpty())throw new IllegalStateException("test rule store not empty");
        List<ImageNgCatalogIndex.Key> keys=new ArrayList<>();
        keys.add(key);
        for(int j=0;j+24<=identities.length;j+=24){
            int n=identities[j+2]&255;
            if(identities[j]!=1||identities[j+1]!=1||n<10||n>20)continue;
            keys.add(ImageNgCatalogIndex.key("https://img.2chan.net/b/",
                new String(identities,j+3,n,StandardCharsets.US_ASCII),key.variant));
        }
        final int[] rowCount={0};
        ImageNgRuntimeSession session=new ImageNgRuntimeSession(a,rows->{
            rowCount[0]=rows.length/24;return pub.publish(rows);
        });
        result.putInt("decoded",session.replaceSnapshot(keys));
        if(session.feature(key)==null)throw new IllegalStateException("selection not indexed");
        AtomicInteger changes=new AtomicInteger();
        PopupWindow[] menu={null};
        try{
            i.runOnMainSync(()->menu[0]=ImageNgMenuOverlay.show(a,
                ()->ImageNgDialogs.showRegistration(a,key.board,f,session.candidates(key.board,key.variant),changes::incrementAndGet),
                ()->ImageNgDialogs.showManagement(a,changes::incrementAndGet)));
            if(menu[0]==null)throw new IllegalStateException("supplemental menu unavailable");
            stage(i,"MENU_SHOWN");
            waitChange(changes,1);
            List<ImageNgStore.Rule> rules=store.list();
            if(rules.size()!=1||rules.get(0).matchMode!=ImageNgStore.Mode.EXACT||
                    !rules.get(0).scope.equals("img")||!rules.get(0).features.sha256.equals(f.sha256))
                throw new IllegalStateException("registered rule mismatch");
            long before=counters.getAsLong();
            if(!session.publishRules()||rowCount[0]<1)throw new IllegalStateException("registration publication failed");
            result.putInt("registered_rows",rowCount[0]);
            stage(i,"RULE_REGISTERED");
            i.runOnMainSync(a::onBackPressed);
            SystemClock.sleep(600);
            boolean[] accepted={false};
            NgCatalogRefreshProbe.Lease[] lease={null};
            try{
                i.runOnMainSync(()->{
                    try{lease[0]=NgCatalogRefreshProbe.begin(a);}
                    catch(Exception e){result.putString("automatic_refresh_error",e.getClass().getSimpleName()+": "+e.getMessage());}
                });
                SystemClock.sleep(1000);
                if(lease[0]!=null)i.runOnMainSync(()->{
                    try{accepted[0]=NgCatalogRefreshProbe.refresh(a,result);}
                    catch(Exception e){result.putString("automatic_refresh_error",e.getClass().getSimpleName()+": "+e.getMessage());}
                });
                result.putBoolean("automatic_refresh_accepted",accepted[0]);
                SystemClock.sleep(3500);
            }finally{
                if(lease[0]!=null)i.runOnMainSync(()->{
                    try{lease[0].close();}
                    catch(Exception e){result.putString("semantics_restore_error",e.getClass().getSimpleName());}
                });
            }
            long after=counters.getAsLong();
            result.putLong("automatic_predicate_visits",(after>>>32)-(before>>>32));
            result.putLong("automatic_predicate_matches",(after&0xffffffffL)-(before&0xffffffffL));
            stage(i,"WAITING_FOR_MANUAL_REFRESH");
            SystemClock.sleep(3000);
            long refreshed=counters.getAsLong();
            result.putLong("refresh_predicate_visits",(refreshed>>>32)-(after>>>32));
            result.putLong("refresh_predicate_matches",(refreshed&0xffffffffL)-(after&0xffffffffL));
            i.runOnMainSync(()->ImageNgDialogs.showManagement(a,changes::incrementAndGet));
            stage(i,"MANAGEMENT_SHOWN");
            waitChange(changes,2);
            if(!store.list().isEmpty())throw new IllegalStateException("rule not deleted by UI");
            if(!session.publishRules()||rowCount[0]!=0)throw new IllegalStateException("clear publication failed");
            result.putBoolean("ui_registration_and_deletion",true);
            result.putString("gate","REAL_UI_RULE_ROUNDTRIP_PASS");
        }finally{
            i.runOnMainSync(()->{if(menu[0]!=null)menu[0].dismiss();});
            session.clear();
            for(ImageNgStore.Rule r:store.list())store.remove(r.id);
        }
    }
}
