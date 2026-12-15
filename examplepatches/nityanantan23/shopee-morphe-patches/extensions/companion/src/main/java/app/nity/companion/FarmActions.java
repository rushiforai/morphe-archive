package app.nity.companion;
import android.graphics.Bitmap;
/** Screen-bound Farm actions. No contacts sync, invitations, purchases or paid tasks. */
final class FarmActions {
    static boolean handle(ClaimService s,Bitmap frame){
        if(RewardFeatures.enabled(s,"farm_plant")&&s.matches(frame,"seed-title",120,178)&&s.matches(frame,"seed-reward",81,505)&&s.matches(frame,"seed-choose",116,717)){
            if(s.matches(frame,"seed-selected",29,419)){
                if(!s.attempted.contains("plant")){s.gesture(.5f,728f/780,"plant","Planted the available 5-coin seed; checking Farm");return true;}
            }else if(!s.attempted.contains("selectseed")){s.gesture(105f/360,510f/780,"selectseed","Selected the available 5-coin seed");return true;}
            return false;
        }
        if(RewardFeatures.enabled(s,"farm_friends")&&s.matches(frame,"friend-header",90,64)){
            for(int y=350;y<740;y++)if(s.matches(frame,"friend-give",281,y)){
                String key="friend:"+(y/10);if(!s.attempted.contains(key)){s.gesture(301f/360,(y+8f)/780,key,"Gave water to an eligible game friend");return true;}
            }
            if(!s.attempted.contains("friendsback")){s.gesture(26f/360,74f/780,"friendsback","Finished eligible friends visible on this page");return true;}
            return false;
        }
        if(RewardFeatures.enabled(s,"farm_rain")&&s.matches(frame,"rain-text",50,626)&&s.matches(frame,"rain-collect",125,697)&&!s.attempted.contains("rain")){
            s.gesture(.5f,706f/780,"rain","Collecting available free rainwater");return true;
        }
        if(s.matches(frame,"farm-banner",124,215)&&s.matches(frame,"farm-watercan",289,708)&&s.matches(frame,"farm-five-label",149,610)){
            if(RewardFeatures.enabled(s,"farm_friends")&&!s.attempted.contains("friends")&&!s.attempted.contains("friendsback")){
                s.gesture(227f/360,728f/780,"friends","Checking game friends who can receive water");return true;
            }
            for(int i=0;i<3;i++)if(RewardFeatures.enabled(s,"farm_water")&&!s.attempted.contains("water:"+i)){
                s.gesture(307f/360,726f/780,"water:"+i,"Watering your 5-coin plant (maximum three taps per session)");return true;
            }
            s.finish("Farm session finished. Check plant progress in Shopee.");return true;
        }
        return false;
    }
}
