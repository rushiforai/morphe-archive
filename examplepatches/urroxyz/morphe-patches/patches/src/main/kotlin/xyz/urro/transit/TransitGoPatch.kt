package xyz.urro.transit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOOK = "Lxyz/urro/transit/TransitHooks;"
private const val SMART = "Lcom/thetransitapp/droid/shared/model/cpp/SmartString;"
private val app = Fingerprint(definingClass="Lcom/thetransitapp/droid/shared/TransitApp;",name="onCreate",returnType="V",parameters=emptyList())
private val live = Fingerprint(definingClass="Ldjinni/java/src/GOLiveActivityInstruction;",name="getMainInstruction",returnType=SMART,parameters=emptyList())
private val card = Fingerprint(definingClass="Ldjinni/java/src/TripDetailsBigInstructionCard;",name="getMainInstruction",returnType=SMART,parameters=emptyList())
private val goCardRenderer = Fingerprint(definingClass="Lcom/thetransitapp/droid/trip_details/ui/b;",name="e",returnType="V")
private val plain = Fingerprint(definingClass="Lcom/thetransitapp/droid/shared/util/e;",name="e",returnType="Ljava/lang/String;",parameters=listOf(SMART,"Z","Z","Landroid/content/Context;"))
private val styled = Fingerprint(definingClass="Lcom/thetransitapp/droid/shared/util/e;",name="d",returnType="Landroid/text/SpannableString;",parameters=listOf(SMART,"Landroid/widget/TextView;","L"))
private val settings = Fingerprint(definingClass="Ldjinni/java/src/ProfileBottomSheet;",name="getComponents",returnType="Ljava/util/ArrayList;",parameters=emptyList())
private val modelCallback = Fingerprint(definingClass="Lcom/thetransitapp/droid/shared/service/ViperModuleProtocolService\$getModelFlow\$1\$callback\$1;",name="onResponse",returnType="V",parameters=listOf("Ljava/lang/Object;"))
private val goNotification = Fingerprint(definingClass="Lcom/thetransitapp/droid/shared/service/GoService;",name="a",returnType="Landroid/app/Notification;",parameters=listOf("Ldjinni/java/src/GOLiveActivityPlatformData;"))
private val serviceDestroy = Fingerprint(definingClass="Ltr5;",name="onDestroy",returnType="V",parameters=emptyList())
private val goCommand = Fingerprint(definingClass="Lcom/thetransitapp/droid/shared/service/GoService;",name="onStartCommand",returnType="I",parameters=listOf("Landroid/content/Intent;","I","I"))
private val dispatch = Fingerprint(definingClass="Lcom/thetransitapp/droid/shared/view_model/d;",name="f",returnType="V",parameters=listOf("Lcom/thetransitapp/droid/shared/model/cpp/UserAction;","Z"))

internal val transitCompatibility = Compatibility(name="Transit",packageName="com.thetransitapp.droid",apkFileType=ApkFileType.APKM,appIconColor=0x00aa77,
 targets=listOf(AppTarget(version="6.3.5",versionCodes=mapOf(SupportedAbi.ARM64_V8A to 5127740))))

private const val TRANSMITTER = "Lxyz/urro/transit/GoActivityTransmitter;"
private const val REMINDERS = "Lxyz/urro/transit/LiveReminders;"

/** Every class name here belongs to one exact build, so say so instead of dumping a fingerprint. */
private fun unsupported(what:String):Nothing = throw PatchException(
 "Couldn't find $what in this app. These patches only support the original Transit 6.3.5 (5127740, arm64-v8a) from an unmodified APKM.")
private fun BytecodePatchContext.target(fingerprint:Fingerprint,what:String) = fingerprint.methodOrNull ?: unsupported(what)
private fun requireShape(ok:Boolean,what:String) {
 if(!ok)throw PatchException("$what doesn't look like it does in the original Transit 6.3.5. Select the stock APKM and patch it again.")
}

/** Shared, unlisted: startup, settings sheet, action dispatcher and GO live updates. */
internal val transitBasePatch = bytecodePatch {
 compatibleWith(transitCompatibility)
 extendWith("extensions/extension.mpe")
 execute {
  // Check the settings sheet first: it tells an already patched APK apart from an unsupported one.
  val m=target(settings,"the settings sheet")
  val body=m.implementation!!.instructions.toList()
  if(body.any{it.opcode==Opcode.INVOKE_STATIC})throw PatchException("This Transit APK is already patched. Select the stock Transit 6.3.5 APK instead of the installed patched app.")
  requireShape(m.implementation!!.registerCount==1&&body.size==2&&body[0].opcode==Opcode.IGET_OBJECT&&body[1].opcode==Opcode.RETURN_OBJECT,"The settings sheet")
  requireShape(settings.classDef.methods.any{it.name=="component3"&&it.parameterTypes.isEmpty()&&it.returnType=="Ljava/util/ArrayList;"},"The settings list")
  target(app,"the app's startup").addInstructions(0,"invoke-static {p0}, $HOOK->init(Landroid/app/Application;)V")
  target(modelCallback,"the trip model callback").addInstructions(0,"invoke-static/range {p1 .. p1}, $TRANSMITTER->onModel(Ljava/lang/Object;)V")
  target(goNotification,"the GO notification").addInstructions(0,"invoke-static/range {p0 .. p1}, $REMINDERS->notification(Ljava/lang/Object;Ljava/lang/Object;)V")
  target(goCommand,"the GO service").addInstructions(0,"invoke-static/range {p1 .. p1}, $TRANSMITTER->serviceCommand(Landroid/content/Intent;)V")
  // GoService inherits onDestroy, so the hook sits in the lifecycle service and filters by owner.
  target(serviceDestroy,"the GO service shutdown").addInstructions(0,"invoke-static/range {p0 .. p0}, $TRANSMITTER->serviceDestroyed(Ljava/lang/Object;)V")
  // getComponents has one register: p0 is v0 and the original iget overwrites it with the list.
  // Call the hook first, while p0 is still the model, and return its result. Exact shape only.
  m.addInstructions(0,"""
    invoke-static {p0}, $HOOK->decorate(Ljava/lang/Object;)Ljava/util/ArrayList;
    move-result-object v0
    return-object v0
  """)
  m.removeInstructions(3,2)
  // Exact inspected method has existing locals. Fail instead of corrupting a parameter register.
  val action=target(dispatch,"the action dispatcher")
  requireShape(action.implementation!!.registerCount>=4,"The action dispatcher")
  action.addInstructions(0,"""
    invoke-static {p1}, $HOOK->action(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :morphe_original
    return-void
    :morphe_original
    nop
  """)
 }
}

@Suppress("unused")
val transitBikeModePatch = bytecodePatch(
 name="Bike mode",
 description="Bicycle-specific GO reminders (Get bike in N stops / SOON / NOW) with editable templates. Exact stock Transit 6.3.5 build.",
 default=false
){
 compatibleWith(transitCompatibility)
 dependsOn(transitBasePatch)
 execute {
  target(app,"the app's startup").addInstructions(0,"invoke-static {}, $HOOK->enableBike()V")
  for((f,what) in listOf(live to "the GO notification instruction",card to "the GO card instruction")){
   val m=target(f,what)
   val returns=m.implementation!!.instructions.withIndex().filter{it.value.opcode==Opcode.RETURN_OBJECT}
   requireShape(returns.isNotEmpty(),"The GO instruction")
   for((i,insn) in returns.asReversed()){
    val r=(insn as OneRegisterInstruction).registerA
    m.addInstructions(i,"invoke-static/range {v$r .. v$r}, $HOOK->mark(Ljava/lang/Object;)V")
   }
  }
  // The visible Compose text bypasses the plain resolver. Replace only this GO call's argument.
  val renderer = target(goCardRenderer,"the GO card")
  val renderInstructions = renderer.implementation!!.instructions.toList()
  val mainCalls = renderInstructions.withIndex().filter { (_, instruction) ->
   val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
   ref?.definingClass == "Ldjinni/java/src/TripDetailsBigInstructionCard;" && ref.name == "getMainInstruction"
  }
  requireShape(mainCalls.size == 1, "The GO card")
  val resultIndex = mainCalls.single().index + 1
  val result = renderInstructions[resultIndex]
  requireShape(result.opcode == Opcode.MOVE_RESULT_OBJECT, "The GO card instruction")
  val smartRegister = (result as OneRegisterInstruction).registerA
  renderer.addInstructions(resultIndex + 1, """
   invoke-static/range {v$smartRegister .. v$smartRegister}, Lxyz/urro/transit/GoComposeReminders;->instruction(Ljava/lang/Object;)Ljava/lang/Object;
   move-result-object v$smartRegister
   check-cast v$smartRegister, $SMART
  """)
  for((f,method,type) in listOf(Triple(plain,"text","Ljava/lang/String;"),Triple(styled,"styled","Landroid/text/SpannableString;"))){
   val m=target(f,"the reminder text formatter")
   val returns=m.implementation!!.instructions.withIndex().filter{it.value.opcode==Opcode.RETURN_OBJECT}
   requireShape(returns.isNotEmpty(),"The reminder text formatter")
   // v1 to v3 are scratch space below; they must not be parameter registers.
   requireShape(m.implementation!!.registerCount-m.parameterTypes.size-(if(AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1)>=4,"The reminder text formatter")
   for((i,insn) in returns.asReversed()){
    val r=(insn as OneRegisterInstruction).registerA
    val extra=if(method=="styled") "move-object/from16 v3, p1" else ""
    val last=if(method=="styled") "v3" else "v2"
    val signature=if(method=="styled") "Ljava/lang/Object;${type}Landroid/widget/TextView;" else "Ljava/lang/Object;$type"
    // Keep branch labels on this location: inserting before a return lets jumps skip the hook.
    m.replaceInstruction(i,"nop")
    m.addInstructions(i+1,"""
      move-object/from16 v2, v$r
      move-object/from16 v1, p0
      $extra
      invoke-static/range {v1 .. $last}, $HOOK->$method($signature)$type
      move-result-object v$r
      return-object v$r
    """)
   }
  }
 }
}

@Suppress("unused")
val transitMotionCuesPatch = bytecodePatch(
 name="Physical Activity spoof [TRANSMITTER]",
 description="Publishes IN_VEHICLE immediately while GO confirms you are aboard a vehicle. Requires a same-signer app patched with Physical Activity spoof [RECEIVER].",
 default=false
){
 compatibleWith(transitCompatibility)
 dependsOn(transitBasePatch,xyz.urro.activityspoof.transmitterResources)
 extendWith("extensions/activity-spoof.mpe")
 execute {
  target(app,"the app's startup").addInstructions(0,"invoke-static {}, $HOOK->enableActivity()V")
 }
}
