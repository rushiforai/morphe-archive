package app.nity.inapp
import app.morphe.patcher.patch.*
import app.nity.generated.rewards_dashboardPatch
class InAppResource
@Suppress("unused")
val inAppEnginePatch=patch(name="In-app reward runner",description="Run inside Shopee using its live native views and Farm game controls. No Accessibility or screen recognition. Foreground only; opt-in daily execution.",default=true){
 compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
 dependsOn(rewards_dashboardPatch)
 execute {
  resourceFile("assets/nity-inapp-enabled").writeText("1")
  resourceFile("assets/nity-farm-runner.js").writeBytes(InAppResource::class.java.getResourceAsStream("/nity-farm-runner.js")!!.readBytes())
 }
}
@Suppress("unused")
val inAppCheckinPatch=patch(name="In-app daily check-in",description="Use the live Coins view to press an available check-in control once. Skip unavailable controls; no screenshots or Accessibility. Unclaimed-day payout testing pending.",default=true){
 compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
 dependsOn(inAppEnginePatch)
 execute { resourceFile("assets/nity-inapp-checkin").writeText("1") }
}
@Suppress("unused")
val inAppFarmPatch=patch(name="In-app Farm harvest and watering",description="Use named Egret game controls to harvest, select the highest available free coin seed and water up to three times. Unknown dialogs stop. No private reward API calls or Accessibility.",default=true){
 compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
 dependsOn(inAppEnginePatch)
 execute { resourceFile("assets/nity-inapp-farm").writeText("1") }
}

@Suppress("unused")
val inAppDrawPatch=patch(name="In-app Tap & Win free taps",description="Free taps on the manually joined Trip.com campaign through 12 Dec 2026. Start from its visible page; waits for counter and prize confirmation. Other campaigns stop. Opt-in, no purchases.",default=false){
 compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
 dependsOn(inAppEnginePatch)
 execute {
  resourceFile("assets/nity-inapp-draw").writeText("1")
  resourceFile("assets/nity-draw-runner.js").writeBytes(InAppResource::class.java.getResourceAsStream("/nity-draw-runner.js")!!.readBytes())
 }
}
