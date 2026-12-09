package app.nity.generated
import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import java.security.MessageDigest
private fun sha(bytes: ByteArray)=MessageDigest.getInstance("SHA-256").digest(bytes).joinToString(""){"%02x".format(it)}

@Suppress("unused")
val rewards_dashboardPatch=patch(name="Nity rewards dashboard",description="Add the Coin rewards shortcut, local reminders and manual coin journal. This dashboard does not change account balances.",default=true){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    
    extendWith("extensions/companion.mpe")
    execute {
var applicationName=""
var packageName=""
document("AndroidManifest.xml").use { manifest ->
    val root=manifest.documentElement
    packageName=root.getAttribute("package")
    val application=manifest.getElementsByTagName("application").item(0) as org.w3c.dom.Element
    applicationName=application.getAttribute("android:name")
    if(applicationName.isEmpty()) {
        applicationName="app.nity.companion.StudioApplication"
        application.setAttribute("android:name",applicationName)
    }
    fun permission(name:String) {
        val nodes=manifest.getElementsByTagName("uses-permission")
        if((0 until nodes.length).any { (nodes.item(it) as org.w3c.dom.Element).getAttribute("android:name")==name })return
        val node=manifest.createElement("uses-permission");node.setAttribute("android:name",name);root.appendChild(node)
    }
    permission("android.permission.POST_NOTIFICATIONS")
    permission("android.permission.RECEIVE_BOOT_COMPLETED")
    val activity=manifest.createElement("activity")
    activity.setAttribute("android:name","app.nity.companion.RewardsActivity")
    activity.setAttribute("android:exported","true")
    activity.setAttribute("android:label","Coin rewards")
    activity.setAttribute("android:theme","@android:style/Theme.Material.Light.NoActionBar")
    application.appendChild(activity)
    val receiver=manifest.createElement("receiver")
    receiver.setAttribute("android:name","app.nity.companion.RewardsReceiver")
    receiver.setAttribute("android:exported","false")
    val filter=manifest.createElement("intent-filter")
    listOf("android.intent.action.BOOT_COMPLETED","android.intent.action.TIME_SET","android.intent.action.TIMEZONE_CHANGED","android.intent.action.MY_PACKAGE_REPLACED").forEach { name ->
        val action=manifest.createElement("action");action.setAttribute("android:name",name);filter.appendChild(action)
    }
    receiver.appendChild(filter);application.appendChild(receiver)
}
if(applicationName!="app.nity.companion.StudioApplication") {
    val name=when { applicationName.startsWith(".")->packageName+applicationName; !applicationName.contains(".")->"$packageName.$applicationName";else->applicationName }
    val clazz=mutableClassDefBy("L"+name.replace('.','/')+";")
    val original=clazz.methods.singleOrNull { it.name=="onCreate" && it.parameterTypes.isEmpty() && it.returnType=="V" }
    val hook="invoke-static {p0}, Lapp/nity/companion/RewardsActivity;->install(Landroid/content/Context;)V"
    if(original!=null) {
        require(original.implementation!=null) { "Application onCreate is native; review this target manually" }
        original.addInstructions(0,hook)
    } else {
        val method=MutableMethod(ImmutableMethod(clazz.type,"onCreate",emptyList(),"V",1,emptySet(),emptySet(),ImmutableMethodImplementation(1,emptyList(),emptyList(),emptyList())))
        method.addInstructions(0,"invoke-super {p0}, ${clazz.superclass}->onCreate()V\n"+hook+"\nreturn-void")
        clazz.methods.add(method)
    }
}
resourceFile("assets/nity-rewards.json").writeBytes(RewardsConfigMarker::class.java.getResourceAsStream("/nity-rewards.json")!!.readBytes())

resourceFile("assets/nity-feature-selection").writeText("1")

    }
}

@Suppress("unused")
val reward_enginePatch=patch(name="Accessibility reward engine (legacy)",description="Add the opt-in Accessibility runner and Stop control. Only separately selected claim features can act. Screenshots stay in memory. Requires manually enabling Accessibility.",default=false){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    dependsOn(rewards_dashboardPatch)
    
    execute {
val serviceName="app.nity.companion.ClaimService"
document("AndroidManifest.xml").use { manifest ->
    val application=manifest.getElementsByTagName("application").item(0) as org.w3c.dom.Element
    val service=manifest.createElement("service")
    service.setAttribute("android:name",serviceName)
    service.setAttribute("android:exported","true")
    service.setAttribute("android:permission","android.permission.BIND_ACCESSIBILITY_SERVICE")
    service.setAttribute("android:label","Nity reward claim assistant")
    val filter=manifest.createElement("intent-filter")
    val action=manifest.createElement("action");action.setAttribute("android:name","android.accessibilityservice.AccessibilityService");filter.appendChild(action);service.appendChild(filter)
    val meta=manifest.createElement("meta-data");meta.setAttribute("android:name","android.accessibilityservice");meta.setAttribute("android:resource","@xml/nity_claim_service");service.appendChild(meta)
    application.appendChild(service)
}
val xml=resourceFile("res/xml/nity_claim_service.xml");xml.parentFile.mkdirs()
xml.writeText(ClaimSetupMarker::class.java.getResourceAsStream("/nity_claim_service.xml")!!.bufferedReader().readText())
ClaimSetupMarker::class.java.getResourceAsStream("/nity-claims/index.txt")!!.bufferedReader().readLines().filter { it.isNotBlank() }.forEach { name ->
    val file=resourceFile("assets/nity-claims/$name");file.parentFile.mkdirs()
    file.writeBytes(ClaimSetupMarker::class.java.getResourceAsStream("/nity-claims/$name")!!.readBytes())
}
resourceFile("assets/nity-claim-enabled").writeText("1")

    }
}

@Suppress("unused")
val direct_coinsPatch=patch(name="Direct Coins navigation",description="Open the registered /shopee-coins page directly. Validated in the installed 3.86.41 app; the route module is identical in this 3.87.12 package.",default=true){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    dependsOn(rewards_dashboardPatch)
    
    execute {
val flag=resourceFile("assets/nity-features/direct_coins")
flag.parentFile.mkdirs()
flag.writeText("1")
    }
}

@Suppress("unused")
val dailyPatch=patch(name="Daily reward queue (Malaysia time)",description="Run once daily after the time chosen in Nity Mods, in Malaysia time. Shopee must be visible and unlocked. Default 09:00.",default=true){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    dependsOn(app.nity.inapp.inAppEnginePatch)
    
    execute {
val flag=resourceFile("assets/nity-features/daily")
flag.parentFile.mkdirs()
flag.writeText("1")
    }
}

@Suppress("unused")
val checkinPatch=patch(name="Daily check-in assist (experimental)",description="Attempt an explicitly labelled check-in control on the recognized Coins screen. Unclaimed-day runtime testing is still pending.",default=false){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    dependsOn(reward_enginePatch)
    
    execute {
val flag=resourceFile("assets/nity-features/checkin")
flag.parentFile.mkdirs()
flag.writeText("1")
    }
}

@Suppress("unused")
val farm_harvestPatch=patch(name="Farm harvest assist",description="Tap Harvest Now only when the inspected Farm artwork and harvest control match. End on the reward confirmation. Requires the supported portrait layout.",default=false){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    dependsOn(reward_enginePatch)
    
    execute {
val flag=resourceFile("assets/nity-features/farm_harvest")
flag.parentFile.mkdirs()
flag.writeText("1")
    }
}

@Suppress("unused")
val farm_plantPatch=patch(name="Farm 5-coin seed assist",description="Select and plant the available 5-coin seed on the recognized seed picker. Does not purchase seeds or guarantee a harvest time.",default=false){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    dependsOn(reward_enginePatch)
    
    execute {
val flag=resourceFile("assets/nity-features/farm_plant")
flag.parentFile.mkdirs()
flag.writeText("1")
    }
}

@Suppress("unused")
val farm_rainPatch=patch(name="Farm rainwater assist",description="Collect the recognized free rainwater prompt. Unknown follow-up screens stop the runner.",default=false){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    dependsOn(reward_enginePatch)
    
    execute {
val flag=resourceFile("assets/nity-features/farm_rain")
flag.parentFile.mkdirs()
flag.writeText("1")
    }
}

@Suppress("unused")
val farm_waterPatch=patch(name="Farm watering assist",description="Allow up to three watering-control taps per session on the recognized own 5-coin plant. Stops on unknown or purchase prompts.",default=false){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    dependsOn(reward_enginePatch)
    
    execute {
val flag=resourceFile("assets/nity-features/farm_water")
flag.parentFile.mkdirs()
flag.writeText("1")
    }
}

@Suppress("unused")
val farm_friendsPatch=patch(name="Farm visible-friends assist",description="Give water only to recognized eligible game-friend controls visible on the first friends page. Does not sync contacts or send invitations. Scrolled layouts may stop the runner.",default=false){
    compatibleWith(Compatibility(packageName="com.shopee.my",name="Shopee",targets=listOf(AppTarget(version="3.87.12",versionCode=38712))))
    dependsOn(reward_enginePatch)
    
    execute {
val flag=resourceFile("assets/nity-features/farm_friends")
flag.parentFile.mkdirs()
flag.writeText("1")
    }
}

private object ClaimSetupMarker

private object RewardsConfigMarker
