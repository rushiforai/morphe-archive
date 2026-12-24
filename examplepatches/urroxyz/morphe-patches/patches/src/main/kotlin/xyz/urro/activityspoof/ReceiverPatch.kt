package xyz.urro.activityspoof

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val API = "Lxyz/urro/activityspoof/ApiHooks;"
private const val PI = "Landroid/app/PendingIntent;"
private const val INTENT = "Landroid/content/Intent;"
private const val STRING = "Ljava/lang/String;"
private const val PARCEL = "Landroid/os/Parcel;"
private const val RESULT = "com.google.android.location.internal.EXTRA_ACTIVITY"
// These names cross into Play services, so no optimizer can rename, merge or drop them.
private val RESULTS = setOf("${RESULT}_RESULT", "${RESULT}_RESULT_LIST", "${RESULT}_TRANSITION_RESULT")
private const val SERVICE = "com.google.android.gms.location.internal.IGoogleLocationManagerService"
private val PERMISSIONS = setOf("android.permission.ACTIVITY_RECOGNITION", "com.google.android.gms.permission.ACTIVITY_RECOGNITION")

private enum class Kind { SUBSCRIPTION, RESULT, CALLBACK }
private data class Adapter(val kind:Kind,val name:String,val signature:String,val result:String,val owner:String=API)

/** Only Android framework calls are adapted; the app's own copy of the Google SDK may look like anything. */
private fun adapter(ref:MethodReference,readsResult:Boolean):Adapter? {
 val parameters=ref.parameterTypes.map{it.toString()}
 if(ref.definingClass=="Landroid/os/IBinder;"&&ref.name=="transact"&&parameters==listOf("I",PARCEL,PARCEL,"I"))
  return Adapter(Kind.SUBSCRIPTION,"transact","Landroid/os/IBinder;I$PARCEL${PARCEL}I","Z")
 if(ref.definingClass==PI&&ref.returnType==PI){
  val plain=listOf("Landroid/content/Context;","I",INTENT,"I")
  val multiple=listOf("Landroid/content/Context;","I","[$INTENT","I")
  val name=when {
   ref.name=="getBroadcast"&&parameters==plain->"broadcast"
   ref.name=="getService"&&parameters==plain->"service"
   ref.name=="getForegroundService"&&parameters==plain->"foregroundService"
   ref.name=="getActivity"&&parameters==plain->"activity"
   ref.name=="getActivity"&&parameters==plain+"Landroid/os/Bundle;"->"activityOptions"
   ref.name=="getActivities"&&parameters==multiple->"activities"
   ref.name=="getActivities"&&parameters==multiple+"Landroid/os/Bundle;"->"activitiesOptions"
   else->return null
  }
  return Adapter(Kind.CALLBACK,name,parameters.joinToString(""),PI,"Lxyz/urro/activityspoof/CallbackFactories;")
 }
 if(ref.definingClass!=INTENT)return null
 // The SDK reads the payload in a shared helper that receives the name, so that one is adapted everywhere.
 return when {
  ref.name=="getByteArrayExtra"&&parameters==listOf(STRING)->Adapter(Kind.RESULT,ref.name,"$INTENT$STRING","[B")
  ref.name=="getSerializableExtra"&&parameters==listOf(STRING)->Adapter(Kind.RESULT,ref.name,"$INTENT$STRING","Ljava/io/Serializable;")
  readsResult&&ref.name=="hasExtra"&&parameters==listOf(STRING)->Adapter(Kind.RESULT,ref.name,"$INTENT$STRING","Z")
  readsResult&&ref.name=="getExtras"&&parameters.isEmpty()->Adapter(Kind.RESULT,ref.name,INTENT,"Landroid/os/Bundle;")
  else->null
 }
}
internal fun addEndpoint(root:Element,receiver:Boolean){
 val d=root.ownerDocument;val android="http://schemas.android.com/apk/res/android"
 fun Element.attr(key:String,value:String){setAttributeNS(android,"android:$key",value)}
 val app=d.getElementsByTagName("application").item(0) as Element
 val services=d.getElementsByTagName("service")
 // One app can be both ends. They share the endpoint, which must be declared only once.
 val service=(0 until services.length).map{services.item(it) as Element}.firstOrNull{it.getAttributeNS(android,"name")=="xyz.urro.activityspoof.Endpoint"}
  ?:d.createElement("service").also{it.attr("name","xyz.urro.activityspoof.Endpoint");it.attr("exported","true");app.appendChild(it)}
 val filter=d.createElement("intent-filter");val action=d.createElement("action");action.attr("name",if(receiver)"xyz.urro.activityspoof.RECEIVER" else "xyz.urro.activityspoof.TRANSMITTER");filter.appendChild(action);service.appendChild(filter)
 var queries=d.getElementsByTagName("queries").item(0) as? Element
 if(queries==null){queries=d.createElement("queries");root.appendChild(queries)}
 val intent=d.createElement("intent");val query=d.createElement("action");query.attr("name",if(receiver)"xyz.urro.activityspoof.TRANSMITTER" else "xyz.urro.activityspoof.RECEIVER");intent.appendChild(query);queries.appendChild(intent)
 if(receiver){
  val provider=d.createElement("provider");provider.attr("name","xyz.urro.activityspoof.ReceiverInit");provider.attr("exported","false");provider.attr("initOrder","2147483646");provider.attr("authorities",root.getAttribute("package")+".morphe.activityspoof.init");app.appendChild(provider)
  val recovery=d.createElement("receiver");recovery.attr("name","xyz.urro.activityspoof.RecoveryReceiver");recovery.attr("exported","false");app.appendChild(recovery)
 }
}
private val receiverResources=resourcePatch {
 execute { document("AndroidManifest.xml").use { d ->
  val android="http://schemas.android.com/apk/res/android"
  fun names(tag:String)=d.getElementsByTagName(tag).let{list->(0 until list.length).map{(list.item(it) as Element).getAttributeNS(android,"name")}}
  check("xyz.urro.activityspoof.ReceiverInit" !in names("provider")){"This app is already patched as a receiver. Select its original APK."}
  check((names("uses-permission")+names("uses-permission-sdk-23")).any{it in PERMISSIONS}){"This app never asks for the Physical Activity permission, so it can't detect activities and there is nothing to override."}
  addEndpoint(d.documentElement,true)
 } }
}

@Suppress("unused")
val physicalActivityReceiverPatch=bytecodePatch(
 name="Physical Activity spoof [RECEIVER]",
 description="Receives activity overrides from same-signer transmitters through standard Google Activity Recognition subscriptions. Supports sampling, transitions and legacy sampling, including optimized apps; no app-specific hooks.",
 default=false
){
 dependsOn(receiverResources)
 extendWith("extensions/activity-spoof.mpe")
 execute {
  val counts=IntArray(Kind.entries.size);var service=false;var results=0
  val targets=mutableListOf<Triple<String,String,Boolean>>()
  classDefForEach { c ->
   if(!c.type.startsWith("Lxyz/urro/activityspoof/"))for(m in c.methods){
    val references=(m.implementation?.instructions ?: continue).mapNotNull{(it as? ReferenceInstruction)?.reference}
    val strings=references.mapNotNull{(it as? StringReference)?.string}
    if(SERVICE in strings)service=true
    val readsResult=strings.any{it in RESULTS}
    if(readsResult)results++
    if(references.any{it is MethodReference&&adapter(it,readsResult)!=null})targets+=Triple(c.type,m.toString(),readsResult)
   }
  }
  check(results>0){"This app doesn't read Google Activity Recognition results. Apps that classify motion with their own sensors or native code aren't supported."}
  check(service){"This app reads Activity Recognition results but never talks to Play services for them, so there is no subscription to override."}
  for((type,signature,readsResult) in targets){
   val method=mutableClassDefBy(type).methods.single{it.toString()==signature}
   for((index,i) in method.implementation!!.instructions.toList().withIndex()){
    val ref=(i as? ReferenceInstruction)?.reference as? MethodReference ?: continue
    val match=adapter(ref,readsResult) ?: continue
    val range=i is RegisterRangeInstruction
    val registers=when(i){
     is RegisterRangeInstruction -> "{v${i.startRegister} .. v${i.startRegister+i.registerCount-1}}"
     is FiveRegisterInstruction -> listOf(i.registerC,i.registerD,i.registerE,i.registerF,i.registerG).take(i.registerCount).joinToString(", ","{","}"){"v$it"}
     else -> continue
    }
    // Same arguments and result type, so the surrounding code and its branch targets stay valid.
    method.replaceInstruction(index,"invoke-static${if(range)"/range" else ""} $registers, ${match.owner}->${match.name}(${match.signature})${match.result}")
    counts[match.kind.ordinal]++
   }
  }
  check(counts[Kind.SUBSCRIPTION.ordinal]>0&&counts[Kind.RESULT.ordinal]>0){"Found Activity Recognition in this app, but no call that could be adapted: ${Kind.entries.joinToString{"${it.name.lowercase()} ${counts[it.ordinal]}"}}"}
  println("Activity receiver: "+Kind.entries.joinToString{"${counts[it.ordinal]} ${it.name.lowercase()}"}+" call sites adapted")
 }
}

internal val transmitterResources=resourcePatch { execute { document("AndroidManifest.xml").use { addEndpoint(it.documentElement,false) } } }
