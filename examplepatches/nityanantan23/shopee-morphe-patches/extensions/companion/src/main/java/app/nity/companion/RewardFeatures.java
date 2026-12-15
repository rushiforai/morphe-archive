package app.nity.companion;
import android.content.Context;
/** Morphe-selected capabilities are immutable assets, independent of user preferences. */
final class RewardFeatures {
    static final String[] KEYS={"direct_coins","daily","checkin","farm_harvest","farm_plant","farm_rain","farm_water","farm_friends"};
    static boolean strict(Context c){try(java.io.InputStream in=c.getAssets().open("nity-feature-selection")){return true;}catch(Exception e){return RewardsActivity.config(c).optBoolean("featureSelection",false);}}
    static boolean enabled(Context c,String key){
        if(!"com.shopee.my".equals(c.getPackageName())&&!"app.nity.claims".equals(c.getPackageName()))return false;
        if(!strict(c))return true;
        try(java.io.InputStream in=c.getAssets().open("nity-features/"+key)){return in.read()==49;}catch(Exception e){return false;}
    }
    static boolean farm(Context c){return enabled(c,"farm_harvest")||enabled(c,"farm_plant")||enabled(c,"farm_rain")||enabled(c,"farm_water")||enabled(c,"farm_friends");}
    static String summary(Context c){
        String[] labels={"Direct Coins navigation","Automatic daily queue","Check-in assist (experimental)","Farm harvest","Farm 5-coin seed planting","Farm rainwater","Farm watering (up to 3 taps)","Farm visible game friends"};
        StringBuilder out=new StringBuilder();for(int i=0;i<KEYS.length;i++){if(i>0)out.append('\n');out.append(enabled(c,KEYS[i])?"✓ ":"— ").append(labels[i]);}return out.toString();
    }
}
