package app.aevryn.timey

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val VIEW = "Lnet/xtactic/timey/map/TimeyMapView;"
private const val SUPER = "Lexpo/modules/kotlin/views/ExpoView;"
private const val BRIDGE = "Lapp/aevryn/timey/runtime/MapBridge;"
private const val GROUP = "Landroid/view/ViewGroup;"
private const val OBJECT = "Ljava/lang/Object;"
private const val LIST = "Ljava/util/List;"
private const val MAP = "Ljava/util/Map;"
private const val CAMERA = "Lnet/xtactic/timey/map/CameraOptionsRecord;"
private const val PAD = "Lnet/xtactic/timey/map/EdgePaddingRecord;"
private const val EVENT = "Landroid/view/MotionEvent;"
private fun method(name:String,ret:String,vararg params:String)=Fingerprint(definingClass=VIEW,name=name,returnType=ret,parameters=params.toList())

@Suppress("unused")
val openMapPatch=patch(name="OpenFreeMap",description="Replaces Timey's Google map view with bundled MapLibre and OpenFreeMap, with custom transit and stop icons, routes, camera and location. Android WebView/WebGL required.",default=true){
    compatibleWith(Compatibility(name="Timey",packageName="com.ntacticsoftware.rigapublictransport",apkFileType=ApkFileType.XAPK,targets=listOf(AppTarget(version="4.4.3",versionCodes=mapOf(SupportedAbi.ARM64_V8A to 357)))))
    extendWith("aevryn-map.mpe")
    val resources=object{}.javaClass.classLoader
    execute {
        val ctor=method("<init>","V","Landroid/content/Context;","Lexpo/modules/kotlin/AppContext;").method
        val orig=ctor.implementation!!.instructions.toList()
        fun ref(i:Int)=(orig[i] as? ReferenceInstruction)?.reference?.toString()
        check(ctor.implementation!!.registerCount==6&&ref(5)=="Lcom/google/android/gms/maps/MapView;"&&ref(6)?.contains("MapView;-><init>")==true){"Unexpected Timey MapView constructor"}
        val tail=orig.indexOfFirst{(it as? ReferenceInstruction)?.reference?.toString()=="Landroid/widget/LinearLayout\$LayoutParams;"}
        check(tail>6){"Unexpected Timey MapView layout constructor"}
        // Bypass Google MapView creation; keep original Expo event delegate initialization.
        ctor.replaceInstructions(5,"const/4 v5, 0x0\nnop")
        ctor.addInstructions(tail,"""
            invoke-static/range {p0 .. p0}, $BRIDGE->attach($GROUP)V
            return-void
        """)
        fun call(name:String,bridge:String,ret:String="V",params:List<String> = emptyList(),bridgeParams:List<String> = params){
            val m=method(name,ret,*params.toTypedArray()).method
            val end=params.size
            val code="invoke-static/range {p0 .. p$end}, $BRIDGE->$bridge($GROUP${bridgeParams.joinToString("")})$ret\n"+if(ret=="V")"return-void" else "move-result-object p0\nreturn-object p0"
            m.addInstructions(0,code)
        }
        call("animateCamera","camera",params=listOf(CAMERA),bridgeParams=listOf(OBJECT))
        call("setInitialCamera","initial",params=listOf(CAMERA),bridgeParams=listOf(OBJECT))
        call("fitToCoordinates","fit",params=listOf(LIST,PAD,"Z"),bridgeParams=listOf(LIST,OBJECT,"Z"))
        call("setStopMarkers","stops",params=listOf(LIST))
        call("setVehicleMarkers","vehicles",params=listOf(LIST))
        call("setPolylines","lines",params=listOf(LIST))
        call("setIsDark","dark",params=listOf("Z"))
        call("setFollowsUserLocation","followsLocation",params=listOf("Z"))
        call("setShowsUserLocation","showsLocation",params=listOf("Z"))
        call("getCamera","getCamera",MAP)
        call("getMapBoundaries","getBounds",MAP)
        call("onDestroy","destroy")
        method("onAttachedToWindow","V").method.addInstructions(0,"""
            invoke-super/range {p0 .. p0}, $SUPER->onAttachedToWindow()V
            invoke-static/range {p0 .. p0}, $BRIDGE->resume($GROUP)V
            return-void
        """)
        method("onDetachedFromWindow","V").method.addInstructions(0,"""
            invoke-static/range {p0 .. p0}, $BRIDGE->pause($GROUP)V
            invoke-super/range {p0 .. p0}, $SUPER->onDetachedFromWindow()V
            return-void
        """)
        method("onLayout","V","Z","I","I","I","I").method.addInstructions(0,"""
            invoke-super/range {p0 .. p5}, $SUPER->onLayout(ZIIII)V
            invoke-static/range {p0 .. p0}, $BRIDGE->layout($GROUP)V
            return-void
        """)
        method("dispatchTouchEvent","Z",EVENT).method.addInstructions(0,"""
            invoke-super/range {p0 .. p1}, $SUPER->dispatchTouchEvent($EVENT)Z
            move-result p0
            return p0
        """)
        for (f in listOf("index.html","markers.js","map.js","maplibre-gl.js","maplibre-gl.css","MAPLIBRE-LICENSE.txt")){
            val dst=resourceFile("assets/aevryn-map/$f",copy=false)
            dst.parentFile.mkdirs()
            resources.getResourceAsStream("map-assets/$f")!!.use{input->dst.outputStream().use{output->input.copyTo(output)}}
        }
    }
}

