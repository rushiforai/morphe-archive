package app.template.patches.tvremote

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element
import app.template.patches.shared.Constants.COMPATIBILITY_CRICZ_TV
import app.template.patches.shared.Constants.COMPATIBILITY_CREXIFY_TV
import app.template.patches.shared.Constants.COMPATIBILITY_SK_TECH_TV
import app.template.patches.shared.Constants.COMPATIBILITY_LIVXOW
import app.template.patches.cricz.hidePlaybackControlsPatch as criczHide
import app.template.patches.crexify.crexifyPlaybackControls as crexifyHide
import app.template.patches.sktech.hidePlaybackControlsPatch as sktechHide
import app.template.patches.livxow.hidePlaybackControlsPatch as livxowHide
import app.template.patches.sktech.Res
import app.template.patches.sktech.resRefs
import app.template.patches.sktech.matchesRef
import app.morphe.patcher.resource.ResourceType

private data class Spec(val pkg: String, val ver: String, val code: String,
    val activity: String, val streamMethod: String, val streamArgs: List<String>, val count: Int,
    val showMethod: String, val controller: String, val focusField: String,
    val playerId: Int, val defaultFocusId: Int, val defaultFocusName: String, val progressId: Int, val pauseId: Int, val playId: Int, val fullscreenId: Int)
private val cricz = Spec("com.pro.cricztv","7.4","11", "Lcom/pro/cricztv/activities/PlayerActivity;", "z",
    listOf("Ljava/lang/String;","Ljava/lang/String;","Ljava/lang/String;","Ljava/lang/String;","Ljava/util/Map;"),389,
    "g","Lg4/p;","J", 0x7f0a0269,0x7f0a02b0,"share_app_btn",0x7f0a0155,0x7f0a014f,0x7f0a0150,0x7f0a0182)
private val crexify = Spec("com.crexify.tv","4.5","12", "Lcom/crexify/tv/activities/PlayerActivity;", "A",
    listOf("Ljava/lang/String;","Ljava/lang/String;","Ljava/lang/String;","Ljava/lang/String;","Ljava/util/Map;","Z"),441,
    "h","Lg62;","E", 0x7f0a0267,0x7f0a02b1,"share_app_btn",0x7f0a0153,0x7f0a014d,0x7f0a014e,0x7f0a0180)
// 2.8 (18): re-verified against the released APK. Every id below moved because the app's own
// resources changed; `player_view` 0x7f0a0244, `message_card` 0x7f0a01d6, `exo_play` 0x7f0a0135,
// `exo_pause` 0x7f0a0134, `exo_progress` 0x7f0a013a and `fullscreen` 0x7f0a016a.
// Counts are instruction counts, labels EXCLUDED (2.8 added code to both methods):
// stream method A(...) 373, fullscreen toggle F() 72.
private val sktech = Spec("com.live.sktechtv","2.8","18", "Lcom/live/sktechtv/activities/PlayerActivity;", "A",
    listOf("Ljava/lang/String;","Ljava/lang/String;","Ljava/lang/String;","Ljava/lang/String;","Ljava/util/Map;"),373,
    "g","Lg4/r;","I", 0x7f0a0244,0x7f0a01d6,"message_card",0x7f0a013a,0x7f0a0134,0x7f0a0135,0x7f0a016a)
// 2.5 (7): re-verified against the stock APK. Sibling fork of the CricZ tree, so every value
// below matches the cricz Spec: stream method z(...) 389 insns, fullscreen toggle E(), native
// show PlayerView.g(Z) 23 insns, controller Lg4/p; focus field J, and the same resource ids
// (`player_view` 0x7f0a0269, `share_app_btn` 0x7f0a02b0, `exo_progress` 0x7f0a0155,
// `exo_pause` 0x7f0a014f, `exo_play` 0x7f0a0150, `fullscreen` 0x7f0a0182).
private val livxow = Spec("com.livxow.tv","2.5","7", "Lcom/livxow/tv/activities/PlayerActivity;", "z",
    listOf("Ljava/lang/String;","Ljava/lang/String;","Ljava/lang/String;","Ljava/lang/String;","Ljava/util/Map;"),389,
    "g","Lg4/p;","J", 0x7f0a0269,0x7f0a02b0,"share_app_btn",0x7f0a0155,0x7f0a014f,0x7f0a0150,0x7f0a0182)
private fun mr(i: Instruction) = (i as? ReferenceInstruction)?.reference as? MethodReference
private fun fr(i: Instruction) = (i as? ReferenceInstruction)?.reference as? FieldReference
private fun regA(i: Instruction) = (i as? OneRegisterInstruction)?.registerA
private fun regB(i: Instruction) = (i as? TwoRegisterInstruction)?.registerB
private fun hex(n: Int) = "0x"+n.toUInt().toString(16)


private fun MutableClass.addStatic(name: String, parameters: List<String>, ret: String, regs: Int, smali: String) {
    check(methods.none { it.name == name }) { "Unexpected existing test helper $name" }
    val p = parameters.map { ImmutableMethodParameter(it, emptySet(), null) }
    val m = ImmutableMethod(type, name, p, ret, 0x9, emptySet(), emptySet(), MutableMethodImplementation(regs)).toMutable()
    m.addInstructionsWithLabels(0, smali.trimIndent())
    check(methods.add(m)) { "Could not add helper $name" }
}

// This changes no player, network, stream, decoder or signing logic. is_tv is the
// app's own preference; Android television uiMode covers televisions without it.
private fun MutableClass.addHelpers(s: Spec) {
    val owner = s.activity
    addStatic("ginTvDevice", listOf("Landroid/app/Activity;"), "Z", 4, """
        invoke-virtual {p0}, Landroid/app/Activity;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v0
        iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
        and-int/lit8 v0, v0, 0xf
        const/4 v1, 0x4
        if-eq v0, v1, :yes
        const-string v0, "DataPreferences"
        const/4 v1, 0x0
        invoke-virtual {p0, v0, v1}, Landroid/app/Activity;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        const-string v2, "is_tv"
        invoke-interface {v0, v2, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
        move-result v0
        return v0
        :yes
        const/4 v0, 0x1
        return v0
    """)
    // Preserve the original setVisibility(0). Only transfer initial default
    // focus from nothing or the app-specific default message/share view, and only on a GONE/INVISIBLE ->
    // VISIBLE transition. Switching streams with another focused UI is untouched.
    addStatic("ginTvVisible", listOf("Landroid/view/View;"), "V", 5, """
        invoke-virtual {p0}, Landroid/view/View;->getVisibility()I
        move-result v0
        const/4 v1, 0x0
        invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V
        if-eqz v0, :done
        invoke-static {p0}, $owner->ginTvPlayerFocus(Landroid/view/View;)V
        :done
        return-void
    """)
    addStatic("ginTvPlayerFocus", listOf("Landroid/view/View;"), "V", 6, """
        if-eqz p0, :done
        invoke-virtual {p0}, Landroid/view/View;->getId()I
        move-result v0
        const v1, ${hex(s.playerId)}
        if-ne v0, v1, :done
        invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v0
        instance-of v1, v0, $owner
        if-eqz v1, :done
        check-cast v0, Landroid/app/Activity;
        invoke-static {v0}, $owner->ginTvDevice(Landroid/app/Activity;)Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {p0}, Landroid/view/View;->getVisibility()I
        move-result v1
        if-nez v1, :done
        invoke-virtual {v0}, Landroid/app/Activity;->getCurrentFocus()Landroid/view/View;
        move-result-object v1
        if-eqz v1, :focus
        if-eq v1, p0, :done
        invoke-virtual {v1}, Landroid/view/View;->getId()I
        move-result v2
        const v3, ${hex(s.defaultFocusId)}
        if-eq v2, v3, :focus
        invoke-virtual {p0}, Landroid/view/View;->hasFocus()Z
        move-result v2
        if-eqz v2, :done
        :focus
        invoke-virtual {p0}, Landroid/view/View;->requestFocus()Z
        :done
        return-void
    """)
    // Native Media3 controller show fallback, but only for the actual focused
    // main player of the expected activity on TV. Do not steal focus from a
    // dialog, list, Share or other interactive UI.
    addStatic("ginTvControllerFocus", listOf("Landroid/view/View;"), "V", 6, """
        if-eqz p0, :done
        invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
        move-result-object v0
        instance-of v1, v0, Landroidx/media3/ui/PlayerView;
        if-eqz v1, :done
        check-cast v0, Landroid/view/View;
        invoke-virtual {v0}, Landroid/view/View;->getId()I
        move-result v1
        const v2, ${hex(s.playerId)}
        if-ne v1, v2, :done
        invoke-virtual {v0}, Landroid/view/View;->hasFocus()Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v1
        instance-of v2, v1, $owner
        if-eqz v2, :done
        check-cast v1, Landroid/app/Activity;
        invoke-static {v1}, $owner->ginTvDevice(Landroid/app/Activity;)Z
        move-result v1
        if-eqz v1, :done
        const v1, ${hex(s.progressId)}
        invoke-static {p0, v1}, $owner->ginTvTryFocus(Landroid/view/View;I)Z
        move-result v1
        if-nez v1, :done
        const v1, ${hex(s.pauseId)}
        invoke-static {p0, v1}, $owner->ginTvTryFocus(Landroid/view/View;I)Z
        move-result v1
        if-nez v1, :done
        const v1, ${hex(s.playId)}
        invoke-static {p0, v1}, $owner->ginTvTryFocus(Landroid/view/View;I)Z
        move-result v1
        if-nez v1, :done
        const v1, ${hex(s.fullscreenId)}
        invoke-static {p0, v1}, $owner->ginTvTryFocus(Landroid/view/View;I)Z
        :done
        return-void
    """)
    addStatic("ginTvTryFocus", listOf("Landroid/view/View;","I"), "Z", 4, """
        invoke-virtual {p0, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v0
        if-eqz v0, :no
        invoke-virtual {v0}, Landroid/view/View;->isShown()Z
        move-result v1
        if-eqz v1, :no
        invoke-virtual {v0}, Landroid/view/View;->isEnabled()Z
        move-result v1
        if-eqz v1, :no
        invoke-virtual {v0}, Landroid/view/View;->isFocusable()Z
        move-result v1
        if-eqz v1, :no
        invoke-virtual {v0}, Landroid/view/View;->requestFocus()Z
        move-result v0
        return v0
        :no
        const/4 v0, 0x0
        return v0
    """)
}

private fun resourceGuard(s: Spec) = resourcePatch {
    execute {
        check(packageMetadata.packageName == s.pkg && packageMetadata.versionName == s.ver && packageMetadata.versionCode == s.code) { "Unsupported TV remote target" }
        val ns = "http://schemas.android.com/apk/res/android"
        // Every comparison below is by RESOURCE ID, resolved from resources.arsc, not by the
        // `@id/name` / `@layout/name` spelling in the file.
        //
        // 2.8 is AndResGuard-obfuscated: the layouts are `res/zQ.xml` and `res/MX.xml`, there is no
        // `res/values/public.xml` at all, and a decoded reference reads `@0x7f0a0244`, not
        // `@id/player_view`. The old guard both dereferenced a file that no longer exists and
        // compared strings that no longer match - it would have rejected the stock APK outright.
        // Keys are intact in the table, so the names stay meaningful and the ids are re-read live;
        // the `Spec` ids are still asserted, which is what catches a release that renumbered them.
        val ids = mapOf("player_view" to s.playerId,s.defaultFocusName to s.defaultFocusId,"exo_progress" to s.progressId,"exo_play" to s.playId,"exo_pause" to s.pauseId,"fullscreen" to s.fullscreenId)
        for ((name,id) in ids) {
            check(Res.idOrNull(this,ResourceType.ID,name) == id.toLong()) { "Unexpected ID for $name" }
        }
        val playerViewRefs = resRefs(Res.id(this,ResourceType.ID,"player_view"),"id","player_view")
        val controllerRefs = resRefs(Res.id(this,ResourceType.LAYOUT,"player_controller"),"layout","player_controller")
        // The controller layout is the one holding the seek bar; it also tells the main player apart
        // from the floating one, which shares the `player_view` id in 2.8.
        // The controller layout is the one holding the seek bar AND the two separate transport
        // buttons this patch drives. Requiring both buttons is what tells it apart from the
        // floating player's controller, which has a combined `exo_play_pause` instead.
        fun idRefs(name: String) = resRefs(Res.id(this,ResourceType.ID,name),"id",name)
        val controllerPath = Res.layoutCandidates(this).firstOrNull { path ->
            runCatching {
                Res.containsId(this,path,idRefs("exo_progress")) &&
                    Res.containsId(this,path,idRefs("exo_play")) &&
                    Res.containsId(this,path,idRefs("exo_pause")) &&
                    // The floating controller carries a combined button on top of the separate two,
                    // so ONLY its absence keeps this patch on the plain TV controller.
                    (!Res.containsId(this,path,idRefs("exo_play_pause")))
            }.getOrDefault(false)
        } ?: error("No player_controller layout")
        val useControllerPath = controllerPath
        val located = Res.findLayout(this,Res.layoutCandidates(this),"androidx.media3.ui.PlayerView",playerViewRefs) {
            matchesRef(it.getAttributeNS("http://schemas.android.com/apk/res-auto","controller_layout_id"),controllerRefs)
        } ?: error("No main PlayerView layout")
        located.first.use { d ->
            val view = located.second
            check(matchesRef(view.getAttributeNS("http://schemas.android.com/apk/res-auto","controller_layout_id"),controllerRefs)) { "Unexpected main player" }
            // SK Tech uses a message card rather than the Share view used by
            // the other apps. Only that exact view may hand off focus.
            if (s.pkg == "com.live.sktechtv") {
                val cards = d.getElementsByTagName("com.google.android.material.card.MaterialCardView")
                check((0 until cards.length).count { matchesRef((cards.item(it) as Element).getAttributeNS(ns,"id"),resRefs(s.defaultFocusId.toLong(),"id",s.defaultFocusName)) } == 1) {
                    "Unexpected SK Tech message card; refusing to patch."
                }
            }
        }
        val controllerDoc: org.w3c.dom.Document = document(useControllerPath)
        try {
            val d = controllerDoc
            for ((name,id) in listOf("exo_progress" to s.progressId,"exo_play" to s.playId,"exo_pause" to s.pauseId,"fullscreen" to s.fullscreenId)) {
                val all=d.getElementsByTagName("*")
                check((0 until all.length).count { matchesRef((all.item(it) as Element).getAttributeNS(ns,"id"),resRefs(id.toLong(),"id",name)) }==1) { "Unexpected controller target $name" }
            }
            // A combined play/pause button means the focus/visibility contract this patch prints
            // against is different; refuse rather than guess.
            val combined = Res.idOrNull(this,ResourceType.ID,"exo_play_pause")
            if (combined != null) {
                val all=d.getElementsByTagName("*")
                check((0 until all.length).none { matchesRef((all.item(it) as Element).getAttributeNS(ns,"id"),resRefs(combined,"id","exo_play_pause")) }) { "Unexpected combined controller in " + useControllerPath }
            }
        } finally {
            (controllerDoc as? java.io.Closeable)?.close()
        }
    }
}
private val criczRes = resourceGuard(cricz)
private val crexifyRes = resourceGuard(crexify)
private val sktechRes = resourceGuard(sktech)
private val livxowRes = resourceGuard(livxow)
private val criczStart=Fingerprint(definingClass=cricz.activity,name=cricz.streamMethod,returnType="V",parameters=cricz.streamArgs)
private val sktechStart=Fingerprint(definingClass=sktech.activity,name=sktech.streamMethod,returnType="V",parameters=sktech.streamArgs)
private val crexifyStart=Fingerprint(definingClass=crexify.activity,name=crexify.streamMethod,returnType="V",parameters=crexify.streamArgs)
private val livxowStart=Fingerprint(definingClass=livxow.activity,name=livxow.streamMethod,returnType="V",parameters=livxow.streamArgs)
private val criczToggle=Fingerprint(definingClass=cricz.activity,name="E",returnType="V",parameters=emptyList())
private val sktechToggle=Fingerprint(definingClass=sktech.activity,name="F",returnType="V",parameters=emptyList())
private val crexifyToggle=Fingerprint(definingClass=crexify.activity,name="H",returnType="V",parameters=emptyList())
private val livxowToggle=Fingerprint(definingClass=livxow.activity,name="E",returnType="V",parameters=emptyList())
private val criczShow=Fingerprint(definingClass="Landroidx/media3/ui/PlayerView;",name="g",returnType="V",parameters=listOf("Z"))
private val sktechShow=Fingerprint(definingClass="Landroidx/media3/ui/PlayerView;",name="g",returnType="V",parameters=listOf("Z"))
private val crexifyShow=Fingerprint(definingClass="Landroidx/media3/ui/PlayerView;",name="h",returnType="V",parameters=listOf("Z"))
private val livxowShow=Fingerprint(definingClass="Landroidx/media3/ui/PlayerView;",name="g",returnType="V",parameters=listOf("Z"))

/**
 * True when this player activity already carries the `ginTv*` helpers [applyRemote] injects.
 *
 * Reads the class by name on purpose. `start.classDef` would mark it mutable while answering, and a
 * mutable class is re-emitted into a fresh dex - so the guard would cause the very churn it is meant
 * to prevent on every rerun.
 */
private fun BytecodePatchContext.remoteAlreadyApplied(activityType: String): Boolean =
    classDefByOrNull(activityType)?.methods?.any { it.name.startsWith("ginTv") } ?: false

/**
 * Applies the TV-remote helpers for [s].
 *
 * Takes the fingerprints lazily, as a lambda, and only after its guard: passing `Fingerprint`
 * objects as arguments resolves them at the call site, which marks their classes mutable before
 * [remoteAlreadyApplied] can answer. That is what kept repackaging dex on every rerun even though
 * the guard was correct.
 */
private fun BytecodePatchContext.applyRemote(s: Spec, targets: () -> Triple<Fingerprint, Fingerprint, Fingerprint>) {
    // Idempotent on purpose: this patch adds the ginTv* helpers and their call sites, so if the
    // helpers are already there the work is done and every shape check below would fail on our own
    // output. Re-patching an APK to add a *different* patch is the normal workflow, and the bundle
    // re-enables every default patch on each run, so this must no-op rather than abort the run.
    //
    // The check reads the class by name and returns a Boolean. `start.classDef` would mark the class
    // mutable before the guard could answer, which repackages dex on every rerun for nothing, and
    // `return@applyRemote` alone is not enough either - it leaves the caller's execute block running.
    if (remoteAlreadyApplied(s.activity)) return
    val (start, show, toggle) = targets()
    val owner=start.classDef
    val m=start.method
    val xs=m.instructions.toList()
    if(s.count!=0) check(xs.size==s.count) { "Unexpected stream method size" }
    val hits=xs.indices.filter { i ->
        val call=mr(xs[i]); call?.definingClass=="Landroidx/media3/ui/PlayerView;" && call.name=="setVisibility" && call.parameterTypes.toList()==listOf("I") && call.returnType=="V"
    }
    check(hits.size==1) { "Unexpected player visibility setup" }
    val at=hits.single(); val call=xs[at] as? FiveRegisterInstruction ?: error("Unexpected visibility registers")
    val zeroIndex = if (s.pkg == "com.pro.cricztv" || s.pkg == "com.live.sktechtv" || s.pkg == "com.livxow.tv") at-1 else at-4
    val zero = xs.getOrNull(zeroIndex) ?: error("Missing visibility value")
    check(call.registerCount==2 && call.registerC==5 && zero.opcode==Opcode.CONST_4 && regA(zero)==call.registerD && (zero as? NarrowLiteralInstruction)?.narrowLiteral==0) { "Unexpected player visibility value" }
    if (zeroIndex != at-1) check(xs[zeroIndex+1].opcode==Opcode.INVOKE_VIRTUAL && xs[zeroIndex+2].opcode==Opcode.IGET_OBJECT && xs[zeroIndex+3].opcode==Opcode.IGET_OBJECT && regA(xs[zeroIndex+2])==5 && regA(xs[zeroIndex+3])==5) { "Unexpected visibility setup" }
    check(xs.take(at).takeLast(5).any { fr(it)?.type=="Landroidx/media3/ui/PlayerView;" || ((it as? ReferenceInstruction)?.reference?.toString()=="Landroidx/media3/ui/PlayerView;") }) { "Unexpected player load" }
    val sm=show.method; val si=sm.instructions.toList()
    check(si.size==23 && sm.implementation?.registerCount in setOf(4,5)) { "Unexpected native show shape" }
    val fields=si.indices.filter { i -> val f=fr(si[i]); si[i].opcode==Opcode.IGET_OBJECT && f?.definingClass==s.controller && f.name==s.focusField && f.type=="Landroid/view/View;" }
    check(fields.size==1) { "Unexpected native focus target" }
    val fi=fields.single(); check(fi>1 && mr(si[fi-1])?.definingClass==s.controller && mr(si[fi+2])?.name=="requestFocus") { "Unexpected native focus sequence" }
    val controllerReg=regB(si[fi]) ?: error("Missing controller register")
    val tm=toggle.method; val ti=tm.instructions.toList()
    // The toggle is measured AFTER this patch's own hooks are inserted, so each app's number
    // includes the two `ginTvPlayerFocus` calls added below. sktech is deliberately NOT size-checked:
    // 2.8's F() is 74 instructions but the `.line` directives make smali's count depend on the
    // disassembler, and the shape check just below pins the same code far more precisely.
    if (s.pkg != "com.live.sktechtv") {
        check(ti.size == when (s.pkg) { "com.pro.cricztv", "com.livxow.tv" -> 71; else -> 62 }) { "Unexpected patched fullscreen shape actual=" + ti.size }
    }
    val hides=ti.indices.filter { i -> val r=mr(ti[i]); r?.definingClass=="Landroidx/media3/ui/PlayerView;" && r.name=="b" && r.parameterTypes.isEmpty() && r.returnType=="V" }
    check(hides.size==2 && hides.all { i -> (ti[i] as? FiveRegisterInstruction)?.registerC==0 && i+1<ti.size && ti[i+1].opcode==Opcode.RETURN_VOID }) { "Unexpected fullscreen hide hooks" }
    owner.addHelpers(s)
    hides.asReversed().forEach { i -> tm.addInstructions(i+1,"invoke-static {v0}, ${s.activity}->ginTvPlayerFocus(Landroid/view/View;)V") }
    m.replaceInstruction(at,"invoke-static {v${call.registerC}}, ${s.activity}->ginTvVisible(Landroid/view/View;)V")
    sm.addInstructions(fi,"invoke-static {v$controllerReg}, ${s.activity}->ginTvControllerFocus(Landroid/view/View;)V")
}

@Suppress("unused") val criczTvRemote=bytecodePatch(name="Improve Android TV playback controls",description="Helps the Android TV remote reveal native playback controls and focus the seekbar when available. Live streams may not be seekable.",default=true) {
    compatibleWith(COMPATIBILITY_CRICZ_TV); dependsOn(criczRes,criczHide)
    execute { check(packageMetadata.packageName==cricz.pkg && packageMetadata.versionName==cricz.ver && packageMetadata.versionCode==cricz.code); applyRemote(cricz) { Triple(criczStart,criczShow,criczToggle) } }
}
@Suppress("unused") val crexifyTvRemote=bytecodePatch(name="Improve Android TV playback controls",description="Helps the Android TV remote reveal native playback controls and focus the seekbar when available. Live streams may not be seekable.",default=true) {
    compatibleWith(COMPATIBILITY_CREXIFY_TV); dependsOn(crexifyRes,crexifyHide)
    execute { check(packageMetadata.packageName==crexify.pkg && packageMetadata.versionName==crexify.ver && packageMetadata.versionCode==crexify.code); applyRemote(crexify) { Triple(crexifyStart,crexifyShow,crexifyToggle) } }
}

@Suppress("unused") val sktechTvRemote=bytecodePatch(name="Improve Android TV playback controls",description="Helps the Android TV remote reveal native playback controls and focus the seekbar when available. Live streams may not be seekable.",default=true) {
    compatibleWith(COMPATIBILITY_SK_TECH_TV); dependsOn(sktechRes,sktechHide)
    execute { check(packageMetadata.packageName==sktech.pkg && packageMetadata.versionName==sktech.ver && packageMetadata.versionCode==sktech.code); applyRemote(sktech) { Triple(sktechStart,sktechShow,sktechToggle) } }
}

@Suppress("unused") val livxowTvRemote=bytecodePatch(name="Improve Android TV playback controls",description="Helps the Android TV remote reveal native playback controls and focus the seekbar when available. Live streams may not be seekable.",default=true) {
    compatibleWith(COMPATIBILITY_LIVXOW); dependsOn(livxowRes,livxowHide)
    execute { check(packageMetadata.packageName==livxow.pkg && packageMetadata.versionName==livxow.ver && packageMetadata.versionCode==livxow.code); applyRemote(livxow) { Triple(livxowStart,livxowShow,livxowToggle) } }
}
