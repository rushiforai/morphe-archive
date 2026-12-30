package app.aevryn.timey.runtime

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.ConsoleMessage
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream

private const val HOST = "aevryn-map-v031.invalid"
private const val TILE_HOST = "tiles.openfreemap.org"
private const val TAG = "AevrynMaps"
private val CREDIT_LINKS = setOf(
    "https://openfreemap.org/",
    "https://openmaptiles.org/",
    "https://www.openstreetmap.org/copyright"
)

object MapBridge {
    private fun child(view: ViewGroup) = (0 until view.childCount).map { view.getChildAt(it) }.filterIsInstance<MapSurface>().firstOrNull()
    @JvmStatic fun attach(view: ViewGroup) { if(child(view)==null) view.addView(MapSurface(view), LinearLayout.LayoutParams(-1,-1)) }
    @JvmStatic fun resume(view: ViewGroup) { child(view)?.resumeMap() }
    @JvmStatic fun pause(view: ViewGroup) { child(view)?.pauseMap() }
    @JvmStatic fun destroy(view: ViewGroup) { child(view)?.let { view.removeView(it); it.disposeMap() } }
    @JvmStatic fun layout(view: ViewGroup) { child(view)?.layout(0,0,view.width,view.height) }
    @JvmStatic fun camera(view:ViewGroup,record:Any) { child(view)?.camera(record,true) }
    @JvmStatic fun initial(view:ViewGroup,record:Any) { child(view)?.initial(record) }
    @JvmStatic fun fit(view:ViewGroup,a:List<*>,padding:Any?,animated:Boolean) { child(view)?.fit(a,padding,animated) }
    @JvmStatic fun stops(view:ViewGroup,a:List<*>) { child(view)?.markers("stops",a) }
    @JvmStatic fun vehicles(view:ViewGroup,a:List<*>) { child(view)?.markers("vehicles",a) }
    @JvmStatic fun lines(view:ViewGroup,a:List<*>) { child(view)?.lines(a) }
    @JvmStatic fun dark(view:ViewGroup,value:Boolean) { child(view)?.send("theme",value.toString(),"theme") }
    @JvmStatic fun showsLocation(view:ViewGroup,value:Boolean) { child(view)?.showLocation(value) }
    @JvmStatic fun followsLocation(view:ViewGroup,value:Boolean) { child(view)?.follow=value }
    @JvmStatic fun getCamera(view:ViewGroup):Map<String,Any> = child(view)?.currentCamera() ?: emptyMap()
    @JvmStatic fun getBounds(view:ViewGroup):Map<String,Any> = child(view)?.currentBounds() ?: emptyMap()
}
private fun field(o:Any,name:String):Any? = try { o.javaClass.getMethod(name).invoke(o) } catch(e:Exception) { Log.w(TAG,"Record getter unavailable: $name"); null }
private fun objectFrom(o:Any,fields:Map<String,String>):JSONObject = JSONObject().also { j-> fields.forEach { (k,m)-> field(o,m)?.let{ j.put(k,it) } } }
private val coordFields=mapOf("latitude" to "getLatitude","longitude" to "getLongitude")
private val cameraFields=coordFields+mapOf("zoom" to "getZoom","heading" to "getHeading","pitch" to "getPitch","duration" to "getDuration")
private fun coords(list:List<*>):JSONArray=JSONArray().also{j->list.filterNotNull().forEach{j.put(objectFrom(it,coordFields))}}
private fun JSONObject.toMap(): Map<String,Any> = linkedMapOf<String,Any>().also { m->keys().forEach { k->val v=get(k);if(v!=JSONObject.NULL)m[k]=if(v is JSONObject)v.toMap() else v } }

private class MapSurface(private val owner:ViewGroup):WebView(owner.context),LocationListener {
    private var ready=false;private var dead=false;private var attached=false;private var firstCamera=false
    private var readyEventSent=false;private var lastNativeCounts=mutableMapOf<String,Int>()
    private fun reportCount(kind:String,n:Int) {if(lastNativeCounts[kind]!=n){lastNativeCounts[kind]=n;Log.i(TAG,"Native $kind received: $n")}}
    private val pending=linkedMapOf<String,String>()
    private var lastCamera=mapOf<String,Any>("latitude" to 54.6872,"longitude" to 25.2797,"zoom" to 13.0,"heading" to 0.0,"pitch" to 0.0,"northEast" to mapOf("latitude" to 54.8,"longitude" to 25.5),"southWest" to mapOf("latitude" to 54.5,"longitude" to 25.0))
    private var wantsLocation=false;var follow=false
    private val manager=context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    init {
        setBackgroundColor(Color.rgb(21,21,21)); settings.javaScriptEnabled=true;settings.domStorageEnabled=true
        settings.allowFileAccess=false;settings.allowContentAccess=false;settings.javaScriptCanOpenWindowsAutomatically=false;settings.setSupportMultipleWindows(false)
        settings.mixedContentMode=android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.userAgentString=settings.userAgentString+" AevrynTimeyMaps/0.3.1"
        addJavascriptInterface(Events(),"AevrynMapEvents")
        Log.i(TAG,"WebView initializing 0.3.1")
        webChromeClient=object:WebChromeClient(){
            override fun onConsoleMessage(message:ConsoleMessage):Boolean {
                if(message.messageLevel()==ConsoleMessage.MessageLevel.ERROR) {
                    val msg=message.message().replace(Regex("https?://\\S+"),"[url]").replace(Regex("-?\\d+\\.\\d+"),"[number]").take(150)
                    Log.w(TAG,"WebView console error line ${message.lineNumber()}: $msg")
                }
                return true
            }
        }
        webViewClient=object:WebViewClient(){
            override fun onPageFinished(v:WebView,url:String){
                Log.i(TAG,"Bundled map page finished")
                v.evaluateJavascript("JSON.stringify({bridge:typeof window.AevrynMapEvents,adapter:typeof window.timeyMap,library:typeof window.maplibregl})"){Log.i(TAG,"WebView handshake: $it")}
            }
            override fun onReceivedError(v:WebView,req:WebResourceRequest,error:WebResourceError){
                Log.w(TAG,"WebView resource error: main=${req.isForMainFrame}, code=${error.errorCode}, origin=${if(req.url.host==HOST)"bundle" else "external"}")
                super.onReceivedError(v,req,error)
            }
            override fun shouldOverrideUrlLoading(v:WebView,request:WebResourceRequest):Boolean {if(request.isForMainFrame&&request.hasGesture()&&request.url.toString() in CREDIT_LINKS)try{context.startActivity(Intent(Intent.ACTION_VIEW,request.url))}catch(_:Exception){};return true}
            @Suppress("DEPRECATION") override fun shouldOverrideUrlLoading(v:WebView,url:String):Boolean=true
            override fun shouldInterceptRequest(v:WebView,req:WebResourceRequest):WebResourceResponse? {
                val u=req.url
                if(u.scheme=="https" && u.host==TILE_HOST && !req.isForMainFrame && req.method=="GET")return null
                if(u.scheme=="https" && u.host==HOST && req.method=="GET") {
                    val name=u.path?.removePrefix("/")
                    val mime=when(name){"index.html"->"text/html";"markers.js","map.js","maplibre-gl.js"->"application/javascript";"maplibre-gl.css"->"text/css";else->null}
                    if(mime!=null)try{return WebResourceResponse(mime,"UTF-8",context.assets.open("aevryn-map/$name"))}catch(e:Exception){Log.e(TAG,"Bundled map asset missing",e)}
                }
                return WebResourceResponse("text/plain","UTF-8",403,"Blocked",emptyMap(),ByteArrayInputStream(byteArrayOf()))
            }
        }
        loadUrl("https://$HOST/index.html")
    }
    // Only the bundled local page can navigate, and only tile resources may load remotely.
    inner class Events {
        @JavascriptInterface fun event(raw:String) { if(raw.length>64000)return; post { if(!dead)try { val j=JSONObject(raw);val d=j.optJSONObject("data")?:JSONObject(); when(j.getString("kind")) {
            "boot"->Log.i(TAG,"Map adapter JavaScript booted")
            "style"->Log.i(TAG,"MapLibre style initialized")
            "ready"->{lastCamera=d.toMap();ready=true;Log.i(TAG,"MapLibre renderer ready");val queued=pending.values.toList();pending.clear();queued.forEach{runScript(it)};postDelayed({announceReady()},250L)}
            "camera"->{lastCamera=d.toMap();if(readyEventSent)emit("getOnCameraChange",lastCamera)}
            "press"->emit("getOnMapPress",d.toMap());"marker"->emit("getOnMarkerPress",d.toMap());"pan"->emit("getOnPanDrag",emptyMap())
            "diagnostic"->Log.i(TAG,"Renderer "+d.optString("kind").take(30)+": total="+d.optInt("total")+" visible="+d.optInt("visible"))
            "error"->Log.w(TAG,"Map render error: "+d.optString("message").take(150))
        }}catch(e:Exception){Log.e(TAG,"Map event error",e)} } }
    }
    private fun announceReady(){if(dead||!attached||!ready||readyEventSent)return;readyEventSent=true;emit("getOnCameraChange",lastCamera);emit("getOnMapReady",emptyMap());Log.i(TAG,"Timey map-ready events delivered");postDelayed({if(!dead&&attached)emit("getOnCameraChange",lastCamera)},500L)}
    private fun runScript(code:String){evaluateJavascript("(function(){try{$code;return true;}catch(e){return String(e && e.name || 'ScriptError');}})()") { value-> if(value!="true"&&!dead)Log.w(TAG,"Map script execution: $value") }}
    private fun emit(getter:String, data:Map<String,Any>){try{val cb=owner.javaClass.getMethod(getter).invoke(owner);val cls=Class.forName("expo.modules.kotlin.viewevent.ViewEventCallback");cls.getMethod("invoke",Any::class.java).invoke(cb,data)}catch(e:Exception){Log.e(TAG,"Timey map callback $getter",e)}}
    fun send(name:String,args:String,key:String=name){ val code="window.timeyMap.$name($args);"; if(Looper.myLooper()!=Looper.getMainLooper()){post{send(name,args,key)};return}; if(dead)return; if(ready)runScript(code)else pending[key]=code }
    fun camera(o:Any,animate:Boolean){val c=objectFrom(o,cameraFields);if(c.has("latitude")&&c.has("longitude"))send("camera","$c,$animate","camera")}
    fun initial(o:Any){if(!firstCamera){firstCamera=true;camera(o,false)}}
    fun fit(a:List<*>,p:Any?,animated:Boolean){val pad=if(p==null)JSONObject() else objectFrom(p,mapOf("top" to "getTop","bottom" to "getBottom","left" to "getLeft","right" to "getRight"));send("fit","${coords(a)},$pad,$animated","camera")}
    fun markers(kind:String, a:List<*>){reportCount(kind,a.size);val f=coordFields+mapOf("id" to "getId","color" to "getColor","isSelected" to "isSelected")+(if(kind=="vehicles")mapOf("label" to "getLabel","transportType" to "getTransportType")else mapOf("isCluster" to "isCluster","pointCount" to "getPointCount","size" to "getSize","markerKind" to "getMarkerKind","title" to "getTitle","isCity" to "isCity"));val j=JSONArray();a.filterNotNull().forEach{record->val obj=objectFrom(record,f);if(kind=="stops"&&!obj.has("color")){(field(record,"getColors") as? List<*>)?.firstOrNull()?.let{obj.put("color",it)}};j.put(obj)};send("markers","${JSONObject.quote(kind)},$j",kind)}
    fun lines(a:List<*>){reportCount("lines",a.size);val j=JSONArray();a.filterNotNull().forEach{val o=objectFrom(it,mapOf("color" to "getColor","width" to "getWidth"));o.put("coordinates",coords(field(it,"getCoordinates") as? List<*> ?: emptyList<Any>()));j.put(o)};send("lines",j.toString())}
    fun currentCamera():Map<String,Any> {val c=lastCamera;return mapOf("center" to mapOf("latitude" to (c["latitude"]?:54.6872),"longitude" to (c["longitude"]?:25.2797)),"zoom" to (c["zoom"]?:13),"heading" to (c["heading"]?:0),"pitch" to (c["pitch"]?:0))}
    fun currentBounds():Map<String,Any> =lastCamera.filterKeys{it=="northEast"||it=="southWest"}
    fun resumeMap(){attached=true;onResume();startLocation();if(ready)postDelayed({announceReady()},250L)}
    fun pauseMap(){attached=false;stopLocation();onPause()}
    fun disposeMap(){dead=true;stopLocation();removeJavascriptInterface("AevrynMapEvents");destroy()}
    fun showLocation(v:Boolean){wantsLocation=v;if(v)startLocation()else{stopLocation();send("location","null")}}
    private fun startLocation(){if(!attached||!wantsLocation||dead)return;stopLocation();try{val fine=context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED;val coarse=context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;if(!fine&&!coarse)return;for(p in listOf(LocationManager.NETWORK_PROVIDER,LocationManager.GPS_PROVIDER)){if(p==LocationManager.GPS_PROVIDER&&!fine)continue;if(manager.isProviderEnabled(p)){manager.getLastKnownLocation(p)?.let{onLocationChanged(it)};manager.requestLocationUpdates(p,3000L,5f,this,Looper.getMainLooper())}}}catch(e:Exception){Log.w(TAG,"Location unavailable",e)}}
    private fun stopLocation(){try{manager.removeUpdates(this)}catch(_:Exception){}}
    override fun onLocationChanged(l:Location){if(!wantsLocation||!attached||dead)return;val c=JSONObject().put("latitude",l.latitude).put("longitude",l.longitude);send("location",c.toString());if(follow)send("camera","$c,true","camera")}
    override fun onStatusChanged(provider:String?,status:Int,extras:Bundle?){}
    override fun onProviderEnabled(provider:String){}
    override fun onProviderDisabled(provider:String){}
}
