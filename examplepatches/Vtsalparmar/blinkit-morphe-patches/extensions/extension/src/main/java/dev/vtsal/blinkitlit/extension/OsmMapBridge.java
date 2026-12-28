package dev.vtsal.blinkitlit.extension;

import android.annotation.SuppressLint;
import android.app.Fragment;
import android.graphics.Color;
import android.graphics.Point;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.view.Gravity;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * OSM basemap adapter for the verified Blinkit 18.49.1 map-ready callbacks.
 * Stock map remains the source of truth for gestures, projection, selection,
 * native camera callbacks and application data. Never synthesize an address,
 * order position or success callback.
 */
public final class OsmMapBridge {
    private static final String TAG = "VtsalOsmMap";
    private static final String ORIGIN = "https://blinkit-map.invalid/";
    private static final String TILE_HOST = "tiles.openfreemap.org";
    private static final String MAP_VIEW = "com.google.android.gms.maps.MapView";
    private static final String ADDRESS_VIEW = "com.blinkit.commons.ui.ui.customviews.AddressMapView";
    private static final String ADDRESS_ACTIVITY="com.blinkit.quickdelivery.ui.screens.address.map.views.AddressMapCwActivity";
    private static final String CONFIG_ACTION="com.blinkit.commons.ui.base.action.blinkitaction.models.SetMapConfigAction";
    private static final String MOVE_ACTION="com.blinkit.quickdelivery.base.action.blinkitaction.MoveToMapCoordinateActionData";
    private static final String BMAP_VIEW = "com.blinkit.commons.ui.base.gms.BMapView";
    private static final String LAT_LNG = "com.google.android.gms.maps.model.LatLng";
    private static final String MARKER_DATA = "com.blinkit.commons.ui.base.data.MarkerData";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    // Main-thread only. Weak references and detach listeners prevent retaining activities.
    private static final Map<FrameLayout, WeakReference<Session>> SESSIONS = new WeakHashMap<>();
    private static final Map<FrameLayout, Attachment> ATTACHMENTS = new WeakHashMap<>();
    private static final Map<FrameLayout,Integer> RESTART_COUNTS=new WeakHashMap<>();
    private static final class Attachment implements View.OnAttachStateChangeListener {
        final WeakReference<Object> owner, map;
        final int kind;
        Attachment(Object o,Object m,int k) {owner=new WeakReference<>(o);map=new WeakReference<>(m);kind=k;}
        public void onViewAttachedToWindow(View v) {
            Object o=owner.get(), m=map.get();
            if(o!=null) {RESTART_COUNTS.remove(v);schedule(o,m,kind,0);}
        }
        public void onViewDetachedFromWindow(View v) {}
    }
    private static void watch(FrameLayout frame,Object owner,Object map,int kind) {
        Attachment old=ATTACHMENTS.get(frame);
        if(old!=null && old.owner.get()==owner && old.map.get()==map && old.kind==kind) return;
        if(old!=null) frame.removeOnAttachStateChangeListener(old);
        Attachment next=new Attachment(owner,map,kind);
        ATTACHMENTS.put(frame,next); frame.addOnAttachStateChangeListener(next);
    }
    private static Object modernOwner(Object owner) {
        if(!(owner instanceof View))return null;
        for(View v=(View)owner;v!=null;){
            if(ADDRESS_VIEW.equals(v.getClass().getName()))return v;
            ViewParent parent=v.getParent();v=parent instanceof View?(View)parent:null;
        }
        return null;
    }
    private static final int CHAT = 4;
    public static void attachChat(Object view, Object map) {
        if(view instanceof FrameLayout && map!=null &&
                "com.zomato.chatsdk.location.ui.ChatCustomMapView".equals(view.getClass().getName()))
            schedule(view,map,CHAT,0);
    }
    public static void observeView(Object owner) {
        if(owner==null)return;
        Object modern=modernOwner(owner);
        if(modern!=null)schedule(modern,optionalField(owner,"e"),3,0);
        else schedule(owner,optionalField(owner,"e"),0,0);
    }
    // Capture the actual bind parameters, even when native Maps returns early.
    // Keep models scoped to the bound view; never reuse another address's marker.
    private static final Map<Object, ModelBinding> MODELS=new WeakHashMap<>();
    private static final class ModelBinding {
        final Object data, extra;
        ModelBinding(Object d,Object e){data=d;extra=e;}
    }
    public static void bindMapData(Object owner,Object data) {
        if(owner==null)return;
        ModelBinding old=MODELS.get(owner);
        MODELS.put(owner,new ModelBinding(data,old!=null && old.data==data?old.extra:null));
        observeView(owner);
    }
    public static void bindMapSnippet(Object holder,Object snippet) {
        Object owner=optionalField(holder,"d");
        if(owner==null)return;
        MODELS.put(owner,new ModelBinding(optionalField(snippet,"mapData"),optionalField(snippet,"draggableMarker")));
        observeView(owner);
    }
    public static void observeCrystal(Object owner) { if(owner!=null)schedule(owner,null,1,0); }
    private static FrameLayout findMapView(View v) {
        if(v instanceof FrameLayout && MAP_VIEW.equals(v.getClass().getName()))return (FrameLayout)v;
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){FrameLayout found=findMapView(g.getChildAt(i));if(found!=null)return found;}}
        return null;
    }
    // A legacy fragment's requested and rendered coordinates are distinct.
    // No world-map default, fabricated GPS coordinate or unverified pin is
    // allowed to replace the app's selected address.
    private static final Map<Object, LegacyState> LEGACY = new WeakHashMap<>();
    private static final Map<Object, WeakReference<Object>> MODERN_NATIVE=new WeakHashMap<>();
    private static final class LegacyState {
        double lat, lon, zoom, chosenLat, chosenLon, chosenZoom;
        boolean target, chosen, dispatching, pending = true, touching, announced;
        boolean confirmSearch, pinSent;
        long pinWaitingSince;
        boolean modernListener, modernEnabled=true, pageReadOnly;
        boolean interactionKnown, reviewSurface, reviewHeadingConfirmed, editSurface, pagePolicyKnown;
        int gestureEpoch;
        final OsmGeometry.SelectionGate selectionGate=new OsmGeometry.SelectionGate();
        WeakReference<Object> configFragment, configAction, installedConfig;
        int editBindAttempts;
        WeakReference<Object> pageModel,pageFragment;
        boolean pinLoading,manualMode;
        double markerLat=Double.NaN,markerLon=Double.NaN,explicitLat=Double.NaN,explicitLon=Double.NaN;
        int serial;
        WeakReference<Session> session;
        WeakReference<Object> boundView;
    }
    private static LegacyState legacy(Object owner) {
        LegacyState s = LEGACY.get(owner);
        if (s == null) { s = new LegacyState(); LEGACY.put(owner, s); }
        return s;
    }
    private static boolean actual(double lat, double lon) {
        return OsmGeometry.valid(lat, lon) && !(lat == 0 && lon == 0);
    }
    public static void legacyMove(Object owner, Object point, float zoom) {
        if (owner == null || point == null || Looper.myLooper() != Looper.getMainLooper()) return;
        try {
            JSONArray pair = coordinate(point);
            if (pair == null || !actual(pair.getDouble(1), pair.getDouble(0))) return;
            LegacyState s = legacy(owner);
            double lat=pair.getDouble(1),lon=pair.getDouble(0);
            double z=Float.isFinite(zoom) && zoom >= 3 && zoom <= 24 ? zoom : 18;
            if(s.target && Math.abs(s.lat-lat)<1e-7 && Math.abs(OsmGeometry.wrapLongitude(s.lon-lon))<1e-7 && Math.abs(s.zoom-z)<.01 && s.pending) return;
            if(s.chosen && !s.pending && Math.abs(s.chosenLat-lat)<1e-7 && Math.abs(OsmGeometry.wrapLongitude(s.chosenLon-lon))<1e-7 && Math.abs(s.chosenZoom-z)<.01)return;
            if(!s.target||Math.abs(s.lat-lat)>1e-7||Math.abs(OsmGeometry.wrapLongitude(s.lon-lon))>1e-7){
            s.pinSent=false;s.pinWaitingSince=0;
        }
        s.lat=lat;s.lon=lon;s.zoom=z;
            s.target = true; s.pending = true; s.announced = false; s.serial++;
            Session active=s.session==null?null:s.session.get();
            if(active==null||active.closed)observeLegacy(owner);
        } catch (Exception ignored) { Log.w(TAG, "Invalid native camera target"); }
    }
    // Exact parent fragment / binding / model fields from build 280180491.
    // Read only the initial coordinate and interaction policy, never address text.
    // A response can replace the Java page model without changing its actual
    // delivery location. Keep the painted camera only when the new page's
    // genuine coordinate matches. Always refresh the native binding itself.
    private static boolean samePageTarget(LegacyState s,double lat,double lon){
        return s.target&&!s.touching&&!s.selectionGate.pending()&&
            OsmGeometry.sameCoordinate(s.lat,s.lon,lat,lon);
    }
    public static void bindAddressPage(Object fragment) {
        if(fragment==null)return;

        MAIN.post(()->{
            try {
                Object binding=field(fragment,"K1");
                Object owner=field(binding,"d");
                if(!(owner instanceof View)||!ADDRESS_VIEW.equals(owner.getClass().getName()))return;
                Object model=call(fragment,"X4");
                if(model==null){return;}

                LegacyState s=legacy(owner);
                s.pageFragment=new WeakReference<>(fragment);
            Object old=s.pageModel==null?null:s.pageModel.get();
                if(old!=model){
                    s.pageModel=new WeakReference<>(model);
                    s.pageReadOnly=Boolean.TRUE.equals(field(model,"shouldDisableMapInteraction"));s.pagePolicyKnown=true;
                    // Native model b(ApiParams) can substitute current GPS for
                    // missing query values. A review must never show that fallback.
                    Object api=call(model,"o");
                    double[] explicit=explicitAddress(api);
                    float zoom=(float)number(field(model,"zoomLevel"));
                    if(old!=model && s.target && explicit!=null && samePageTarget(s,explicit[0],explicit[1])){
                        resetEditBinding(s);
                        // The old config marker must not override the matching
                        // explicit coordinate while the new config is arriving.
                        s.markerLat=Double.NaN;s.markerLon=Double.NaN;
                    }else if(old!=null && old!=model){
                        // A new page model must not inherit another saved pin.
                        s.target=false;s.chosen=false;s.pending=true;s.announced=false;s.serial++;
                        s.markerLat=Double.NaN;s.markerLon=Double.NaN;
                        s.explicitLat=Double.NaN;s.explicitLon=Double.NaN;s.reviewSurface=false;
                        resetEditBinding(s);
                        Session active=s.session==null?null:s.session.get();
                        if(active!=null&&!active.closed){active.visible=false;active.web.setAlpha(0f);active.restoreShimmer();active.lastCamera="";active.lastFeatures="";active.sentSerial=-1;}
                    }
                    if(explicit!=null){s.explicitLat=explicit[0];s.explicitLon=explicit[1];}
                    if(readOnly(s)&&actual(s.markerLat,s.markerLon)&&!samePageTarget(s,s.markerLat,s.markerLon))setModernTarget(owner,s.markerLat,s.markerLon,zoom);
                    else if(explicit!=null&&(!s.target||readOnly(s))&&!samePageTarget(s,explicit[0],explicit[1]))setModernTarget(owner,explicit[0],explicit[1],zoom);
                    Log.i(TAG,s.pageReadOnly?"Read-only address page bound":"Interactive address page bound");
                }
                schedule(owner,null,3,0);
            }catch(Exception|LinkageError ignored){Log.w(TAG,"Address page model unavailable");}
        });
    }
    // J4 receives the genuine server action BEFORE Google Maps gates its
    // runnable on BMapView.g. Do not execute that runnable or pretend that
    // Google finished loading. Only mirror the visual coordinate payload.
    public static void captureAddressAction(Object fragment,Object action) {
        if(fragment==null||action==null)return;
        String type=action.getClass().getName();
        if(!CONFIG_ACTION.equals(type)&&!MOVE_ACTION.equals(type))return;
        if(Looper.myLooper()!=Looper.getMainLooper()){
            MAIN.post(()->captureAddressAction(fragment,action));return;
        }

        try{
            Object owner=field(field(fragment,"K1"),"d");
            if(!(owner instanceof FrameLayout)||!ADDRESS_VIEW.equals(owner.getClass().getName()))return;
            Object model=call(fragment,"X4");
            if(model==null)return;
            LegacyState s=legacy(owner);
            s.pageFragment=new WeakReference<>(fragment);
            Object old=s.pageModel==null?null:s.pageModel.get();
            JSONArray incoming=CONFIG_ACTION.equals(type)?marker(optionalField(action,"draggableMarker")):null;
            if(s.pageModel!=null&&old!=model&&incoming!=null&&samePageTarget(s,incoming.optDouble(1),incoming.optDouble(0))){
                resetEditBinding(s);
            }else if(s.pageModel!=null&&old!=model){
                Session active=s.session==null?null:s.session.get();
                if(active!=null&&!active.closed)active.close();
                s.target=false;s.chosen=false;s.pending=true;s.announced=false;
                s.markerLat=Double.NaN;s.markerLon=Double.NaN;s.explicitLat=Double.NaN;s.explicitLon=Double.NaN;s.reviewSurface=false;s.serial++;resetEditBinding(s);
            }
            s.pageModel=new WeakReference<>(model);
            s.pageReadOnly=Boolean.TRUE.equals(field(model,"shouldDisableMapInteraction"));s.pagePolicyKnown=true;
            float zoom=(float)number(field(model,"zoomLevel"));
            if(CONFIG_ACTION.equals(type)){

                s.configFragment=new WeakReference<>(fragment);s.configAction=new WeakReference<>(action);s.editBindAttempts=0;
                // The exact native draggableMarker is authoritative for the
                // delivery pin. Do not guess from unrelated POI markers.
                JSONArray point=marker(field(action,"draggableMarker"));
                if(point!=null){

                    s.markerLat=point.getDouble(1);s.markerLon=point.getDouble(0);
                    if(!samePageTarget(s,s.markerLat,s.markerLon)&&(readOnly(s)||!s.target))setModernTarget(owner,s.markerLat,s.markerLon,zoom);
                    Log.i(TAG,"Address config received before native map gate; marker available");
                }else{
                    double[] explicit=explicitAddress(call(model,"o"));
                    if(explicit!=null){s.explicitLat=explicit[0];s.explicitLon=explicit[1];if(readOnly(s)||!s.target)setModernTarget(owner,explicit[0],explicit[1],zoom);}
                    Log.i(TAG,"Address config received before native map gate; no draggable marker");
                }
            }else{
                double lat=number(field(action,"latitude")),lon=number(field(action,"longitude"));
                if(actual(lat,lon)){setModernTarget(owner,lat,lon,zoom);}
            }
            schedule(owner,null,3,0);
        }catch(Exception|LinkageError ignored){Log.w(TAG,"Address action capture unavailable");}
    }
    private static double[] explicitAddress(Object api) {
        if(api==null)return null;
        for(String method:new String[]{"d","s"}){
            try{
                Object params=call(api,method);
                if(params instanceof Map<?,?>){
                    double[] pair=OsmGeometry.explicitCoordinate((Map<?,?>)params);
                    if(pair!=null)return pair;
                }
            }catch(Exception ignored){}
        }
        return null;
    }
    private static void setModernTarget(Object owner,double lat,double lon,float zoom) {
        if(owner==null||!actual(lat,lon)||Looper.myLooper()!=Looper.getMainLooper())return;
        LegacyState s=legacy(owner);
        double z=Float.isFinite(zoom)&&zoom>=3&&zoom<=24?zoom:18;
        if(s.target&&s.pending&&Math.abs(s.lat-lat)<1e-7&&Math.abs(OsmGeometry.wrapLongitude(s.lon-lon))<1e-7&&Math.abs(s.zoom-z)<.01)return;
        if(s.chosen&&!s.pending&&Math.abs(s.chosenLat-lat)<1e-7&&Math.abs(OsmGeometry.wrapLongitude(s.chosenLon-lon))<1e-7&&Math.abs(s.chosenZoom-z)<.01)return;
        s.lat=lat;s.lon=lon;s.zoom=z;s.target=true;s.pending=true;s.announced=false;s.serial++;
        schedule(owner,null,3,0);
    }
    public static void modernMove(Object owner,Double lat,Double lon,float zoom) {
        setModernTarget(owner,number(lat),number(lon),zoom);
    }
    public static void modernPin(Object owner,Object markerData) {
        if(owner==null)return;
        LegacyState s=legacy(owner);
        JSONArray p=marker(markerData);
        if(p!=null){
            s.markerLat=p.optDouble(1);s.markerLon=p.optDouble(0);
            if((!s.target||readOnly(s))&&!samePageTarget(s,s.markerLat,s.markerLon))setModernTarget(owner,s.markerLat,s.markerLon,s.target?(float)s.zoom:18f);
        }
        schedule(owner,null,3,0);
    }
    public static void modernListener(Object owner,Object listener) {
        if(owner==null)return;
        LegacyState s=legacy(owner);
        boolean was=s.modernListener;s.modernListener=listener!=null;
        if(!was&&s.modernListener){s.pending=true;}
        schedule(owner,null,3,0);
    }
    private static boolean nativeReadOnly(LegacyState s) {
        return s.pageReadOnly || (!manualPicker(s)&&s.interactionKnown && !s.modernEnabled);
    }
    private static boolean manualPicker(LegacyState s){
        return s.manualMode&&s.confirmSearch&&s.pagePolicyKnown&&!s.pageReadOnly&&s.target&&s.pageFragment!=null&&s.pageFragment.get()!=null;
    }
    private static boolean reviewCanSelect(LegacyState s){
        // Heading alone does not grant or remove native editing permission.
        // The native config, marker and parent model must all belong to this page.
        return OsmGeometry.reviewCanSelect(s.reviewHeadingConfirmed,s.pagePolicyKnown,nativeReadOnly(s),
            actual(s.markerLat,s.markerLon),s.configFragment!=null&&s.configFragment.get()!=null&&
            s.configAction!=null&&s.configAction.get()!=null);
    }
    private static boolean readOnly(LegacyState s) {
        return nativeReadOnly(s)||(s.reviewSurface&&!reviewCanSelect(s));
    }
    private static boolean directEditor(LegacyState s){
        return s.pagePolicyKnown&&!nativeReadOnly(s)&&(s.editSurface&&!s.reviewSurface||reviewCanSelect(s));
    }
    private static boolean parentSurface(LegacyState s){return readOnly(s)||directEditor(s);}
    private static ActivityContext addressActivity(View v) {
        android.content.Context ctx=v.getContext();
        for(int i=0;ctx!=null&&i<20;i++){
            if(ctx instanceof android.app.Activity){
                android.app.Activity a=(android.app.Activity)ctx;
                return ADDRESS_ACTIVITY.equals(a.getClass().getName())?new ActivityContext(a.getWindow().getDecorView()):null;
            }
            if(!(ctx instanceof android.content.ContextWrapper))break;
            android.content.Context next=((android.content.ContextWrapper)ctx).getBaseContext();
            if(next==ctx)break;ctx=next;
        }
        return null;
    }
    private static final class ActivityContext {
        final View root;
        ActivityContext(View v){root=v;}
    }
    private static boolean screenHeading(View v,int depth,String title){
        if(v==null||depth>40||!v.isShown())return false;
        if(v instanceof TextView){
            CharSequence t=((TextView)v).getText();
            if(t!=null&&title.equalsIgnoreCase(t.toString().trim()))return true;
        }
        CharSequence d=v.getContentDescription();
        if(d!=null&&title.equalsIgnoreCase(d.toString().trim()))return true;
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++)if(screenHeading(g.getChildAt(i),depth+1,title))return true;
        }
        return false;
    }
    // Runtime trace 12 proved the config marker arrived but the review remained
    // an S3 nested session: Google never ran the native pin/lock configuration.
    // Recognize the actual page independently of that gated interaction flag.
    private static boolean refreshPreviewMode(Object owner,Object nativeMap){
        if(!(owner instanceof View))return false;
        LegacyState s=legacy(owner);
        View view=(View)owner;
        if(!view.isAttachedToWindow()||!view.isShown())return false;
        ActivityContext activity=addressActivity(view);
        if(activity==null)return false;
        boolean heading=screenHeading(activity.root,0,"Review your delivery pin");
        boolean edit=!heading&&(screenHeading(activity.root,0,"Confirm location")||
            screenHeading(activity.root,0,"Edit location")||screenHeading(activity.root,0,"Change location")||
            screenHeading(activity.root,0,"Edit delivery pin")||screenHeading(activity.root,0,"Confirm delivery pin")||
            screenHeading(activity.root,0,"Edit address")||screenHeading(activity.root,0,"Choose delivery location"));
        s.editSurface=edit;
        s.confirmSearch=edit&&screenHeading(activity.root,0,"Confirm location");
        s.pinLoading=s.confirmSearch&&(screenHeading(activity.root,0,"Getting your pin location...")||
            screenHeading(activity.root,0,"Getting your pin location…")||screenHeading(activity.root,0,"Getting your pin location"));
        if(!s.confirmSearch)s.manualMode=false;
        else if(s.pinLoading)s.manualMode=true;
        s.reviewHeadingConfirmed=heading;
        boolean pin=false;
        try{
            Object candidate=call(owner,"getDraggableMarkerView");
            if(candidate instanceof View){
                View p=(View)candidate;
                pin=p.isShown()&&p.getWidth()>0&&p.getHeight()>0;
            }
        }catch(Exception ignored){}
        boolean locked=nativeMap==null||!s.modernListener||!s.modernEnabled;
        boolean marker=actual(s.markerLat,s.markerLon);
        boolean next=OsmGeometry.previewSurface(heading,edit,marker,locked,pin);
        if(next==s.reviewSurface)return false;
        s.reviewSurface=next;
        s.pending=true;s.chosen=false;s.touching=false;s.announced=false;s.selectionGate.cancel();s.serial++;

        return true;
    }
    private static void resetEditBinding(LegacyState s){
        s.manualMode=false;s.pinLoading=false;s.confirmSearch=false;s.pinSent=false;s.pinWaitingSince=0;
        s.configFragment=null;s.configAction=null;s.installedConfig=null;s.editBindAttempts=0;
        s.interactionKnown=false;s.modernEnabled=true;s.modernListener=false;s.editSurface=false;s.reviewHeadingConfirmed=false;s.selectionGate.cancel();
    }
    // The original config runnable installs BOTH setPinMarker and
    // setDragListener only after BMapView.g becomes true. Rebind just those
    // original UI methods on an explicitly editable page with a real config,
    // never invoke the whole queued action or alter native policy/loaded flags.
    private static void prepareModernEdit(Object owner,Object nativeMap){
        LegacyState s=legacy(owner);
        if(!directEditor(s))return;
        Object fragment=s.configFragment==null?null:s.configFragment.get();
        Object action=s.configAction==null?null:s.configAction.get();
        if(fragment==null||action==null||s.editBindAttempts>=3)return;
        if(s.installedConfig!=null&&s.installedConfig.get()==action&&s.modernListener&&optionalField(owner,"d")!=null)return;
        try{
            if(field(field(fragment,"K1"),"d")!=owner)return;
            Object model=call(fragment,"X4");
            if(s.pageModel==null||s.pageModel.get()!=model||Boolean.TRUE.equals(field(model,"shouldDisableMapInteraction")))return;
            Object marker=field(action,"draggableMarker");
            boolean hasMarker=OsmMapBridge.marker(marker)!=null;
            if(!hasMarker&&!(s.confirmSearch&&s.target&&actual(s.lat,s.lon)))return;
            Object currentListener=optionalField(owner,"d");
            if(currentListener!=null&&optionalField(currentListener,"a")==fragment&&optionalField(currentListener,"b")==action){
                s.modernListener=true;s.installedConfig=new WeakReference<>(action);return;
            }
            s.editBindAttempts++;
            ClassLoader loader=owner.getClass().getClassLoader();
            Class<?> markerType=Class.forName(MARKER_DATA,false,loader);
            Class<?> listenerType=Class.forName("com.blinkit.commons.ui.ui.customviews.h",false,loader);
            Class<?> concrete=Class.forName("com.blinkit.quickdelivery.ui.screens.address.map.views.j",false,loader);
            java.lang.reflect.Constructor<?> ctor=concrete.getDeclaredConstructor(fragment.getClass(),action.getClass());
            ctor.setAccessible(true);Object listener=ctor.newInstance(fragment,action);
            Method pin=owner.getClass().getDeclaredMethod("setPinMarker",markerType);
            Method bind=owner.getClass().getDeclaredMethod("setDragListener",listenerType);
            pin.setAccessible(true);bind.setAccessible(true);
            // The original setter stores the listener before its null-safe
            // Google callback registration. The visual overlay is independent.
            bind.invoke(owner,listener);
            if(hasMarker)try{pin.invoke(owner,marker);}catch(Exception|LinkageError ignored){}
            if(optionalField(owner,"d")==listener){
                s.modernListener=true;s.installedConfig=new WeakReference<>(action);
                // A listener replacement is not a camera movement.
                s.pending=true;

            }
        }catch(Exception|LinkageError ignored){}
    }
    public static void modernInteraction(Object owner,boolean enabled) {
        if(owner==null)return;
        LegacyState s=legacy(owner);
        s.modernEnabled=enabled;s.interactionKnown=true;
        if(!enabled&&actual(s.markerLat,s.markerLon))setModernTarget(owner,s.markerLat,s.markerLon,s.target?(float)s.zoom:18f);
        schedule(owner,null,3,0);
    }
    public static boolean suppressModernIdle(Object owner) {
        LegacyState s=LEGACY.get(owner);
        Session active=s==null||s.session==null?null:s.session.get();
        return active!=null&&!active.closed&&active.kind==3&&active.visible&&s.target&&!readOnly(s)&&!s.dispatching;
    }
    // Only the original native idle callback may read the settled independent
    // selection. A missing GoogleMap object is not a missing address target.
    public static Object modernSelectedCamera(Object owner){
        LegacyState s=LEGACY.get(owner);
        Session active=s==null||s.session==null?null:s.session.get();
        if(active==null||active.closed||!active.directEditor||!s.dispatching||
            !s.chosen||s.pending||s.touching||readOnly(s)||!s.modernListener)return null;
        return legacyCamera(owner);
    }
    public static Float modernSelectedZoom(Object owner){
        Object selected=modernSelectedCamera(owner);
        if(selected!=null){
            try{return ((Number)field(selected,"b")).floatValue();}catch(Exception ignored){}
        }
        try{return (Float)call(owner,"getCurrentZoomLevel");}catch(Exception|LinkageError ignored){return null;}
    }
    public static Object modernCameraForMap(Object map) {
        if(map==null)return null;
        WeakReference<Object> ref=MODERN_NATIVE.get(map);
        Object owner=ref==null?null:ref.get();
        LegacyState s=owner==null?null:LEGACY.get(owner);
        if(s!=null&&s.dispatching){
            Object chosen=legacyCamera(owner);
            if(chosen!=null)return chosen;
        }
        try{return call(map,"h");}catch(Exception|LinkageError ignored){return null;}
    }
    public static Object legacyCamera(Object owner) {
        LegacyState s = LEGACY.get(owner);
        if (s == null || !s.chosen) return null;
        Session session = s.session == null ? null : s.session.get();
        if (session == null || session.closed) return null;
        try {
            ClassLoader loader = owner.getClass().getClassLoader();
            Class<?> latLng = Class.forName(LAT_LNG, false, loader);
            Class<?> camera = Class.forName("com.google.android.gms.maps.model.CameraPosition", false, loader);
            Object point = latLng.getConstructor(double.class, double.class).newInstance(s.chosenLat, s.chosenLon);
            return camera.getConstructor(latLng, float.class, float.class, float.class)
                .newInstance(point, (float)s.chosenZoom, 0f, 0f);
        } catch (Exception | LinkageError ignored) { return null; }
    }
    public static boolean suppressLegacyIdle(Object callback) {
        Object owner = optionalField(callback, "a");
        LegacyState s = LEGACY.get(owner);
        Session session=s==null||s.session==null?null:s.session.get();
        return session!=null&&!session.closed&&s.target&&!s.dispatching;
    }
    public static boolean allowLegacyConfirm(Object owner) {
        LegacyState s = LEGACY.get(owner);
        if (s == null) return true;
        Session session = s.session == null ? null : s.session.get();
        if (session == null || session.closed || !s.chosen || s.pending || s.touching || !session.visible) return false;
        // The native address lookup must actually have produced the selected
        // coordinates. Prevent confirming a stale response after a pan/search.
        try {
            Object address = optionalField(owner, "R1");
            if (address == null) return false;
            double lat = number(call(address,"V")), lon = number(call(address,"a0"));
            return actual(lat, lon) &&
                Math.abs(lat-s.chosenLat) <= .0002 &&
                Math.abs(OsmGeometry.wrapLongitude(lon-s.chosenLon)) <= .0002;
        } catch (Exception | LinkageError ignored) { return false; }
    }
    private OsmMapBridge() {}

    public static void attachView(Object owner, Object map) {
        Object modern=modernOwner(owner);
        if(modern!=null)schedule(modern,map,3,0);
        else schedule(owner,map,0,0);
    }

    public static void attachFragment(Object owner, Object map) {
        schedule(owner, map, 1, 0);
    }

    public static void attachLegacy(Object owner, Object map) {
        if (owner != null) legacy(owner);
        schedule(owner, map, 2, 0);
    }

    public static void observeLegacy(Object owner) {
        if (owner != null) legacy(owner);
        schedule(owner, null, 2, 0);
    }

    public static void rebindLegacy(Object owner) {
        if(owner==null)return;
        LegacyState s=legacy(owner);
        Object view=optionalField(owner,"c2");
        Object old=s.boundView==null?null:s.boundView.get();
        if(s.boundView!=null&&view!=null&&old!=view){
            Session active=s.session==null?null:s.session.get();
            if(active!=null)active.close();
            s.target=false;s.chosen=false;s.pending=true;s.touching=false;s.announced=false;s.serial++;
        }
        if(view!=null)s.boundView=new WeakReference<>(view);
        observeLegacy(owner);
    }

    private static void schedule(Object owner, Object map, int kind, int attempt) {
        if (owner == null) return;
        MAIN.postDelayed(() -> {
            try {
                // A queued BMapView bind may run after it joins AddressMapView.
                if(kind==0){
                    Object modern=modernOwner(owner);
                    if(modern!=null){schedule(modern,map,3,0);return;}
                }
                Object current = kind == 2 ? optionalField(owner, "U1") :
                    kind == 0 ? optionalField(owner,"e") : kind==1?optionalField(owner,"b1"):null;
                if(kind==3)try{current=call(owner,"getGoogleMapForProjection");}catch(Exception ignored){}
                if(current==null && kind!=2)current=map;
                Object container = kind == CHAT ? owner : kind == 1 ? ((Fragment) owner).getView() :
                    kind==3&&owner instanceof View?findMapView((View)owner):optionalField(owner, kind == 2 ? "c2" : "d");
                // A locked review is a separate preview, not a GoogleMap overlay.
                // AddressMapView is a verified FrameLayout with the whole map area.
                // Its address details, toolbar and save action are outside it.
                if(kind==3){refreshPreviewMode(owner,current);prepareModernEdit(owner,current);}
                if(kind==3 && owner instanceof FrameLayout && parentSurface(legacy(owner))){
                    container=owner;
                    if(readOnly(legacy(owner)))current=null;
                }
                if(kind==3&&current!=null)MODERN_NATIVE.put(current,new WeakReference<>(owner));
                if(kind==0 && !(container instanceof FrameLayout) && owner instanceof View)container=findMapView((View)owner);
                // Read-only maps may render directly from their models before
                // Google's callback. Legacy address selection retains its guard.
                // Legacy requires a real pin anchor and genuine target, not GoogleMap readiness.
                if (!(container instanceof FrameLayout)) {
                    if (attempt < 40) schedule(owner, map, kind, attempt + 1);
                    else Log.w(TAG, "Native map container unavailable");
                    return;
                }
                FrameLayout frame = (FrameLayout) container;
                if (kind != CHAT && kind != 1 && !MAP_VIEW.equals(frame.getClass().getName()) &&
                    !(kind==3 && frame==owner && parentSurface(legacy(owner)))) return;
                // Attach above the Google MapView, inside the dedicated map slot only.
                if(kind==2&&frame.getParent() instanceof FrameLayout){
                    FrameLayout slot=(FrameLayout)frame.getParent();
                    if(resourceView(slot,"map_view")==slot)frame=slot;
                }
                if(kind==3||kind==2){
                    LegacyState state=legacy(owner);
                    Session active=state.session==null?null:state.session.get();
                    if(active!=null&&!active.closed&&active.frame!=frame){
                        active.close();
                        // Disarm the watcher for an obsolete nested/parent surface.
                        Attachment old=ATTACHMENTS.remove(active.frame);
                        if(old!=null)active.frame.removeOnAttachStateChangeListener(old);
                    }
                }
                watch(frame,owner,current,kind);
                if (!frame.isAttachedToWindow()) return;
                if (frame.getWidth() == 0 || frame.getHeight() == 0) {
                    if (attempt < 40) schedule(owner, map, kind, attempt + 1);
                    else Log.w(TAG, "Native map container unavailable");
                    return;
                }
                WeakReference<Session> ref = SESSIONS.get(frame);
                Session previous = ref == null ? null : ref.get();
                if (previous != null) {
                    if(previous.owner==owner && previous.kind==kind && !previous.closed && previous.web.getParent()==frame &&
                        (kind!=3 || (previous.directEditor==directEditor(legacy(owner)) && previous.directPreview==(frame==owner&&readOnly(legacy(owner))))) &&
                        (previous.map==current || (kind==2 && Double.isFinite(previous.pinX)&&Double.isFinite(previous.pinY))))return;
                    previous.close();
                }
                Session session = new Session(frame, owner, current, kind);
                SESSIONS.put(frame, new WeakReference<>(session));
                session.start();

                Log.i(TAG, "Renderer attached to map kind " + kind);
            } catch (Exception | LinkageError ignored) {

                Log.w(TAG, "Could not attach map renderer");
            }
        }, attempt == 0 ? 0 : 250);
    }

    private static Object field(Object object, String name) throws ReflectiveOperationException {
        if (object == null) return null;
        for(Class<?> type=object.getClass();type!=null;type=type.getSuperclass()){
            try { Field f=type.getDeclaredField(name);f.setAccessible(true);return f.get(object); }
            catch(NoSuchFieldException ignored){}
        }
        throw new NoSuchFieldException(name);
    }
    private static Object optionalField(Object o, String name) {
        try { return field(o, name); } catch (Exception ignored) { return null; }
    }
    private static Object call(Object o, String name) throws ReflectiveOperationException {
        return o.getClass().getMethod(name).invoke(o);
    }
    private static double number(Object n) {
        return n instanceof Number ? ((Number)n).doubleValue() : Double.NaN;
    }
    private static JSONArray coordinate(Object ll) {
        if (ll == null || !LAT_LNG.equals(ll.getClass().getName())) return null;
        return coordinate(number(optionalField(ll, "a")), number(optionalField(ll, "b")));
    }
    private static JSONArray coordinate(double lat, double lon) {
        if (!OsmGeometry.valid(lat, lon)) return null;
        try { return new JSONArray().put(lon).put(lat); }
        catch (Exception ignored) { return null; }
    }
    private static JSONArray marker(Object data) {
        if (data == null || !MARKER_DATA.equals(data.getClass().getName())) return null;
        double lat=number(optionalField(data,"latitude")),lon=number(optionalField(data,"longitude"));
        return actual(lat,lon)?coordinate(lat,lon):null;
    }
    private static View resourceView(View root,String name) {
        int id=root.getResources().getIdentifier(name,"id",root.getContext().getPackageName());
        return id==0?null:root.findViewById(id);
    }
    private static double[] anchor(View pin,View guide,FrameLayout frame) {
        if(pin==null||pin.getWidth()==0||pin.getHeight()==0||frame.getWidth()==0||frame.getHeight()==0)return null;
        int[] p=new int[2],f=new int[2];pin.getLocationInWindow(p);frame.getLocationInWindow(f);
        double x=(p[0]-f[0]+pin.getWidth()/2.0)/frame.getWidth();
        double y=(p[1]-f[1]+pin.getHeight())/(double)frame.getHeight();
        if(guide!=null&&guide.getHeight()>0){int[] g=new int[2];guide.getLocationInWindow(g);y=(g[1]-f[1])/(double)frame.getHeight();}
        return x>=.05&&x<=.95&&y>=.05&&y<=.95?new double[]{x,y}:null;
    }
    private static boolean addressScreen(View view) {
        for (ViewParent p = view.getParent(); p instanceof View; p = p.getParent()) {
            if (ADDRESS_VIEW.equals(p.getClass().getName())) return true;
        }
        return false;
    }
    // MarkerType is the original APK enum. Never infer the rider from
    // marker order, route geometry, colour or the user's location.
    private static boolean isRider(Object data) {
        Object type=optionalField(data,"type");
        return type instanceof Enum<?> && "RIDER".equals(((Enum<?>)type).name());
    }
    private static void appendTyped(JSONArray list,JSONArray riders,Object data) throws Exception {
        JSONArray point=marker(data);
        if(point==null)return;
        if(isRider(data)){
            for(int i=0;i<riders.length();i++){
                JSONArray old=riders.getJSONArray(i);
                if(OsmGeometry.sameCoordinate(old.getDouble(1),old.getDouble(0),point.getDouble(1),point.getDouble(0)))return;
            }
            if(riders.length()<128)riders.put(point);
        }else append(list,point);
    }
    private static void append(JSONArray list, JSONArray point) {
        if (point != null && list.length() < 128) list.put(point);
    }
    private static JSONArray nativeLine(Object line) {
        if (line == null) return null;
        try {
            Object value = call(line, "a");
            if (!(value instanceof List<?>)) return null;
            JSONArray out = new JSONArray();
            for (Object point : (List<?>)value) {
                JSONArray coord = coordinate(point);
                if (coord == null || out.length() >= 10000) return null;
                out.put(coord);
            }
            return out.length() >= 2 ? out : null;
        } catch (Exception ignored) { return null; }
    }
    private static JSONArray modelLine(Object path) {
        if (path == null) return null;
        Object raw = optionalField(path, "polyline");
        double[][] points = raw instanceof String?OsmGeometry.decodePolyline((String)raw):null;
        JSONArray result = new JSONArray();
        if(points!=null){
            for(double[] point:points){
                JSONArray c=coordinate(point[0],point[1]);
                if(c==null)return null;
                result.put(c);
            }
            return result;
        }
        // Original AddressMapView.f consumes this alternate path representation:
        // List<com.zomato.ui.lib.data.map.Coordinates> (latitude, longitude).
        Object list=optionalField(path,"coordinates");
        if(!(list instanceof List<?>))return null;
        for(Object point:(List<?>)list){
            if(point==null||!"com.zomato.ui.lib.data.map.Coordinates".equals(point.getClass().getName())||result.length()>=10000)return null;
            double lat=number(optionalField(point,"latitude")),lon=number(optionalField(point,"longitude"));
            if(!actual(lat,lon))return null;
            result.put(coordinate(lat,lon));
        }
        return result.length()>=2?result:null;
    }

    private static final class PassiveWebView extends WebView {
        final Session session;
        float downX,downY;
        PassiveWebView(FrameLayout frame, Session session) { super(frame.getContext()); this.session = session; }
        @Override public boolean dispatchTouchEvent(MotionEvent event) {
            if(session.tracking && session.visible){
                int action=event.getActionMasked();
                if(action==MotionEvent.ACTION_DOWN&&getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
                boolean handled=super.dispatchTouchEvent(event);
                if((!handled||action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)&&getParent()!=null)
                    getParent().requestDisallowInterceptTouchEvent(false);
                return handled;
            }
            if(session.directPreview && session.visible){
                // Browsing is independent of the delivery pin. Forward the
                // original gesture stream, including multi-touch, to MapLibre.
                int action=event.getActionMasked();
                if(action==MotionEvent.ACTION_DOWN){
                    session.legacyState.touching=true;
                    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
                }
                boolean handled=super.dispatchTouchEvent(event);
                if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){
                    session.legacyState.touching=false;
                    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
                }
                return handled;
            }
            if (session.legacyState==null || !session.visible || session.lockedLegacy()) return false;
            LegacyState s = session.legacyState;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                s.touching = true; s.pending = true;s.gestureEpoch++;
                session.lastChange=android.os.SystemClock.uptimeMillis();
                downX=event.getX();downY=event.getY();
                if((session.kind==2||session.directEditor)&&getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
            }
            boolean handled=super.dispatchTouchEvent(event);
            // Start the genuine native drag action as soon as the user moves
            // beyond touch slop, rather than waiting for the next JS poll.
            if(session.kind==3&&s.touching&&(action==MotionEvent.ACTION_MOVE||action==MotionEvent.ACTION_POINTER_DOWN)){
                int slop=android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop();
                if(action==MotionEvent.ACTION_POINTER_DOWN||Math.hypot(event.getX()-downX,event.getY()-downY)>slop)
                    {if(s.selectionGate.begin())session.announceLegacyMove();}
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL){
                s.touching = false;s.gestureEpoch++;
                if(action==MotionEvent.ACTION_UP)session.taps.release(s.serial);
                if(action==MotionEvent.ACTION_CANCEL){session.taps.cancel();s.selectionGate.cancel();s.announced=false;}
                if((session.kind==2||session.directEditor)&&getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
            }
            return handled;
        }
    }

    private static final class Session implements View.OnAttachStateChangeListener, Runnable {
        final FrameLayout frame;
        final Object owner, map;
        final int kind;
        final boolean directPreview, directEditor;
        final PassiveWebView web;
        final TextView status;
        final long started = android.os.SystemClock.uptimeMillis();
        String phase = "OSM-01";
        final Method getCamera, getProjection;
        final LegacyState legacyState;
        int sentSerial = -1, seenRevision = -1;
        double pinX = Double.NaN, pinY = Double.NaN;
        boolean nativePinVisible;

        boolean closed, loaded, pending, warned, visible, tracking;
        int reloads, evaluation;
        boolean recoveryBlocked;
        long pendingSince, lastHealthy=android.os.SystemClock.uptimeMillis(), lastModeCheck, nextReload, healthySince;
        boolean recovering;
        View hiddenShimmer;
        int originalShimmerVisibility;
        // The exact BMapView loading placeholder sits above MapView. The stock
        // on-map-loaded runnable hides it. Do not fake that callback or set g.
        void updateShimmer(boolean rendered) {
            if(!rendered){restoreShimmer();return;}
            for(ViewParent p=frame.getParent();p instanceof View;p=p.getParent()){
                View v=(View)p;
                if(!BMAP_VIEW.equals(v.getClass().getName()))continue;
                View shimmer=resourceView(v,"shimmer");
                if(shimmer!=null&&shimmer.getParent()==v){
                    if(shimmer.getVisibility()==View.VISIBLE){
                        if(hiddenShimmer!=shimmer){restoreShimmer();hiddenShimmer=shimmer;originalShimmerVisibility=View.VISIBLE;}
                        shimmer.setVisibility(View.INVISIBLE);
                    }
                }
                break;
            }
        }
        void restoreShimmer(){
            if(hiddenShimmer==null)return;
            if(hiddenShimmer.getVisibility()==View.INVISIBLE)hiddenShimmer.setVisibility(originalShimmerVisibility);
            hiddenShimmer=null;
        }
        String lastCamera = "", lastFeatures = "";
        final OsmRouteCamera routeCamera=new OsmRouteCamera();
        final OsmGeometry.TapZoomGate taps=new OsmGeometry.TapZoomGate();
        long featureTime,lastChange;
        String cachedJson="";
        JSONObject cachedFeatures;
        Session(FrameLayout f, Object o, Object m, int type) throws ReflectiveOperationException {
            frame = f; owner = o; map = m; kind = type;
            directPreview=type==3 && f==o && readOnly(legacy(o));
            directEditor=type==3 && f==o && directEditor(legacy(o));
            getCamera = map==null?null:map.getClass().getMethod("h");
            getProjection = map==null?null:map.getClass().getMethod("i");
            legacyState = (type==2 || type==3) ? legacy(o) : null;
            if (legacyState != null) {legacyState.session = new WeakReference<>(this);legacyState.boundView=new WeakReference<>(type==2?optionalField(o,"c2"):f);}
            web = new PassiveWebView(frame, this);
            status = new TextView(frame.getContext());
            status.setTextColor(Color.WHITE);
            status.setTextSize(11);
            status.setBackgroundColor(0xE8333333);
            status.setPadding(10, 5, 10, 5);
            status.setVisibility(View.GONE);
            status.setText("Map unavailable. Tap to retry.");
            status.setOnClickListener(v->{
                if(closed||!frame.isShown()||(legacyState!=null&&legacyState.touching))return;
                // Explicit retry discards an interrupted, uncommitted gesture.
                // The next genuine selection must be made by the user.
                if(legacyState!=null&&kind==3&&legacyState.selectionGate.pending()){
                    legacyState.selectionGate.cancel();
                    legacyState.announced=false;legacyState.pending=true;
                    legacyState.gestureEpoch++;
                }
                nextReload=0;reload();
            });
            status.setFocusable(true);
        }

        @SuppressLint("SetJavaScriptEnabled")
        void start() {
            try {
                web.setBackgroundColor(Color.TRANSPARENT);
                web.setAlpha(0f);
                web.setClickable(legacyState!=null);
                web.setFocusable(false);
                web.setImportantForAccessibility(legacyState!=null ? View.IMPORTANT_FOR_ACCESSIBILITY_AUTO : View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                WebSettings s = web.getSettings();
                s.setJavaScriptEnabled(true);
                s.setAllowFileAccess(false);
                s.setAllowContentAccess(false);
                s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
                s.setJavaScriptCanOpenWindowsAutomatically(false);
                s.setSupportMultipleWindows(false);
                s.setGeolocationEnabled(false);
                s.setDomStorageEnabled(false);
                s.setCacheMode(WebSettings.LOAD_DEFAULT);
                s.setUserAgentString(s.getUserAgentString() + " VtsalBlinkitMap/1.0");
                android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(web, false);
                web.setWebViewClient(new WebViewClient() {
                    @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                        return true;
                    }
                    @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest request) {
                        Uri u = request.getUrl();
                        if (!"https".equals(u.getScheme())) return blocked();
                        if (TILE_HOST.equals(u.getHost())) return null;
                        if (!"blinkit-map.invalid".equals(u.getHost())) return blocked();
                        String path = u.getPath();
                        if("/rider.png".equals(path)&&legacyState==null){
                            // Use Blinkit's own packaged vector drawable, loaded
                            // only when a verified rider marker is displayed.
                            try{
                                android.content.Context ctx=frame.getContext();
                                int id=ctx.getResources().getIdentifier("crystal_rider","drawable",ctx.getPackageName());
                                if(id==0)return blocked();
                                android.graphics.drawable.Drawable icon=ctx.getDrawable(id);
                                if(icon==null)return blocked();
                                android.graphics.Bitmap bmp=android.graphics.Bitmap.createBitmap(144,144,android.graphics.Bitmap.Config.ARGB_8888);
                                try{
                                    icon.setBounds(0,0,144,144);icon.draw(new android.graphics.Canvas(bmp));
                                    java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
                                    if(!bmp.compress(android.graphics.Bitmap.CompressFormat.PNG,100,bytes))return blocked();
                                    return new WebResourceResponse("image/png",null,new ByteArrayInputStream(bytes.toByteArray()));
                                }finally{bmp.recycle();}
                            }catch(RuntimeException|LinkageError ignored){return blocked();}
                        }
                        String mime;
                        if ("/index.html".equals(path)) mime = "text/html";
                        else if ("/map.js".equals(path) || "/maplibre-gl.js".equals(path)) mime = "application/javascript";
                        else if ("/maplibre-gl.css".equals(path)) mime = "text/css";
                        else return blocked();
                        try {
                            return new WebResourceResponse(mime, "UTF-8",
                                frame.getContext().getAssets().open("vtsal_osm" + path));
                        } catch (Exception e) { return blocked(); }
                    }
                    @Override public void onPageFinished(WebView v, String url) {
                        if (!closed && (ORIGIN + "index.html").equals(url)) {
                            loaded = true;
                            lastHealthy=android.os.SystemClock.uptimeMillis();
                            phase = "OSM-02";
                            Log.i(TAG, "Local map document loaded");
                        }
                    }
                    @Override public boolean onRenderProcessGone(WebView v, android.webkit.RenderProcessGoneDetail detail) {
                        restart();
                        return true;
                    }
                });
                frame.addView(web, new FrameLayout.LayoutParams(-1, -1));
                if(kind==2||directPreview||directEditor){
                    // Cover only the map surface. Native address controls are
                    // siblings of AddressMapView and remain unaffected.
                    web.setElevation(16*frame.getResources().getDisplayMetrics().density);
                }
                FrameLayout.LayoutParams badge = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
                badge.setMargins(4, 4, 4, 4);
                if(kind==2)badge.gravity=Gravity.CENTER_VERTICAL|Gravity.END;
                frame.addView(status, badge);
                if(kind==2||directPreview||directEditor)status.setElevation(17*frame.getResources().getDisplayMetrics().density);
                frame.addOnAttachStateChangeListener(this);
                if(kind<2)TrackingCardLayout.watch(frame);
                web.loadUrl(ORIGIN + "index.html");
                frame.post(this);
            } catch (RuntimeException | LinkageError e) {
                close();
            }
        }
        void restart() {
            if(closed) return;
            Integer count=RESTART_COUNTS.get(frame);
            int n=count==null?0:count;
            if(n>=2){close();return;}
            RESTART_COUNTS.put(frame,n+1);
            close();
            if(frame.isAttachedToWindow()) MAIN.postDelayed(()->schedule(owner,map,kind,0),500);
        }
        void reload() {
            long now=android.os.SystemClock.uptimeMillis();
            if(closed||recovering||!frame.isShown()||frame.getWindowVisibility()!=View.VISIBLE)return;
            // Automatic retries do not reset an in-flight selection.
            if(now<nextReload||(legacyState!=null&&(legacyState.touching||legacyState.selectionGate.pending()))){
                recoveryBlocked=true;return;
            }
            recoveryBlocked=false;
            reloads++;nextReload=now+OsmGeometry.recoveryDelay(reloads);healthySince=0;
            recovering=true;loaded=false;pending=false;evaluation++;
            sentSerial=-1;seenRevision=-1;lastCamera="";lastFeatures="";taps.reset();
            if(legacyState!=null){
                if(legacyState.chosen && !legacyState.pending){legacyState.lat=legacyState.chosenLat;legacyState.lon=legacyState.chosenLon;legacyState.zoom=legacyState.chosenZoom;}
                legacyState.pending=true;
            }
            visible=false;web.setAlpha(0f);restoreShimmer();
            lastHealthy=android.os.SystemClock.uptimeMillis();
            try{web.loadUrl(ORIGIN+"index.html");}catch(RuntimeException ignored){restart();}
            recovering=false;
        }
        private WebResourceResponse blocked() {
            return new WebResourceResponse("text/plain", "UTF-8", 403, "Blocked", java.util.Collections.emptyMap(),
                new ByteArrayInputStream(new byte[0]));
        }

        private JSONObject camera() throws Exception {
            if(getCamera==null||getProjection==null)return null;
            Object cam = getCamera.invoke(map);
            Object ll = field(cam, "a");
            JSONArray coord = coordinate(ll);
            if (coord == null) return null;
            double lon = coord.getDouble(0), lat = coord.getDouble(1);
            double zoom = number(field(cam, "b"));
            double tilt = number(field(cam, "c")), bearing = number(field(cam, "d"));
            // Mercator alignment is reliable only for the stock flat camera.
            if (Math.abs(tilt) > 1 || !Double.isFinite(bearing) || !Double.isFinite(zoom)
                    || zoom < 2 || zoom > 24 || (lat == 0 && lon == 0)) return null;
            Object projection = getProjection.invoke(map);
            Method screen = projection.getClass().getMethod("z", ll.getClass());
            Point center = (Point)screen.invoke(projection, ll);
            // Calibrate the MapLibre 512px world scale to Google's actual projection
            // rather than assuming a particular density or Google zoom offset.
            double density = web.getResources().getDisplayMetrics().density;
            double delta = Math.min(2, 360.0 * 64 / (256 * Math.pow(2, zoom)));
            double nextLon = OsmGeometry.wrapLongitude(lon + delta);
            Object test = ll.getClass().getConstructor(double.class, double.class).newInstance(lat, nextLon);
            Point east = (Point)screen.invoke(projection, test);
            double distance = Math.hypot(east.x - center.x, east.y - center.y);
            double mapZoom = OsmGeometry.mapLibreZoom(distance, density, delta);
            if (!Double.isFinite(mapZoom) || mapZoom < 0 || mapZoom > 24
                    || center.x < 0 || center.y < 0 || center.x > frame.getWidth() || center.y > frame.getHeight())
                return null;
            return new JSONObject().put("center", coord).put("zoom", mapZoom).put("bearing", bearing)
                .put("x", (double)center.x / frame.getWidth())
                .put("y", (double)center.y / frame.getHeight())
                .put("width", frame.getWidth()).put("height", frame.getHeight());
        }

        // Read-only maps can use real marker/route bounds without Google's camera.
        // Never use these bounds to choose an interactive delivery address.
        private JSONObject modelCamera(JSONObject features) throws Exception {
            if(legacyState!=null || (kind==0 && addressScreen(frame)))return null;
            if(kind==0){
                ModelBinding binding=MODELS.get(owner);
                JSONArray extra=binding==null?null:marker(binding.extra);
                if(extra!=null){
                    for(ViewParent p=frame.getParent();p instanceof View;p=p.getParent()){
                        View v=(View)p;
                        if("com.blinkit.commons.ui.ui.snippets.mapSnippet.MapSnippetVH".equals(v.getClass().getName())){
                            View pin=resourceView(v,"pin_marker");
                            double[] a=pin!=null&&pin.isShown()?anchor(pin,null,frame):null;
                            if(a!=null){
                                double z=number(optionalField(binding.data,"zoomLevel"));
                                if(!Double.isFinite(z)||z<3||z>24)z=18;
                                return new JSONObject().put("center",extra).put("zoom",z-1).put("bearing",0)
                                    .put("x",a[0]).put("y",a[1]).put("width",frame.getWidth()).put("height",frame.getHeight());
                            }
                            break;
                        }
                    }
                }
            }
            JSONObject camera=routeCamera.fit(features,frame.getWidth(),frame.getHeight(),frame.getResources().getDisplayMetrics().density);
            if(camera==null)return null;
            return camera;
        }

        private JSONObject features() throws Exception {
            JSONArray markers = new JSONArray(), lines = new JSONArray(), riders=new JSONArray();
            if (kind == 1) {
                for (String name : new String[]{"Z","Q0","R0","S0","T0"}) {
                    appendTyped(markers,riders,optionalField(owner,name));
                }
                for (String name : new String[]{"x","y","X","Y"}) {
                    Object m = optionalField(owner, name);
                    // X is the native counterpart of Crystal's S0 marker.
                    // Do not draw its duplicate point when S0 is a typed rider.
                    if("X".equals(name)&&isRider(optionalField(owner,"S0")))continue;
                    if (m != null) try {
                        JSONArray point=coordinate(call(m,"a"));
                        boolean duplicate=false;
                        if(point!=null)for(int i=0;i<riders.length();i++){
                            JSONArray p=riders.getJSONArray(i);
                            if(OsmGeometry.sameCoordinate(p.getDouble(1),p.getDouble(0),point.getDouble(1),point.getDouble(0)))duplicate=true;
                        }
                        if(!duplicate)append(markers,point);
                    } catch (Exception ignored) {}
                }
                for (String name : new String[]{"X0","Y0","Z0"}) {
                    JSONArray line = nativeLine(optionalField(owner, name));
                    if (line != null) lines.put(line);
                }
                if (lines.length() == 0) {
                    JSONArray line = modelLine(optionalField(owner, "a1"));
                    if (line != null) lines.put(line);
                }
            } else if (kind == 0 && !addressScreen(frame)) {
                ModelBinding binding=MODELS.get(owner);
                Object data = binding==null?optionalField(owner,"X0"):binding.data;
                if(binding!=null)appendTyped(markers,riders,binding.extra);
                Object list = optionalField(data, "markers");
                if (list instanceof List<?>) {
                    for (Object m : (List<?>) list) appendTyped(markers,riders,m);
                }
                Object expanded=optionalField(data,"expandedMarkers");
                if(Boolean.TRUE.equals(optionalField(data,"isExpanded")) && expanded instanceof List<?>)
                    for(Object m:(List<?>)expanded)appendTyped(markers,riders,m);
                Object paths = optionalField(data, "paths");
                if (paths instanceof List<?>) for (Object path : (List<?>)paths) {
                    if (lines.length() >= 32) break;
                    JSONArray line = modelLine(path);
                    if (line != null) lines.put(line);
                }
            }
            JSONObject result=new JSONObject();
            // Only genuine typed rider samples can receive a rider icon.
            if(riders.length()>0)result.put("riders",riders);
            return result.put("markers",markers).put("lines",lines);
        }

        boolean lockedLegacy() {
            if(kind==3&&directEditor&&manualPicker(legacyState))return false;
            if(kind==3)return directPreview||readOnly(legacyState)||(!directEditor&&map==null)||!legacyState.modernListener||!legacyState.modernEnabled;
            // This is the first-response flag, not a read-only policy.
            return kind!=2 || !legacyState.target || !actual(legacyState.lat,legacyState.lon);
        }
        private void legacyCallback(boolean idle) {
            LegacyState s = legacyState;
            try {
                if(kind==3&&directEditor&&manualPicker(s)&&idle&&sendSelectedPin(s))return;
                if(kind==3&&(directPreview||readOnly(s)||(!directEditor&&map==null)||!s.modernListener))return;
                Class<?> callback = Class.forName(kind==3?"com.blinkit.commons.ui.ui.customviews.e":"com.blinkit.consumerapp.ui.screens.address.map.f", false, owner.getClass().getClassLoader());
                java.lang.reflect.Constructor<?> constructor=callback.getDeclaredConstructor(owner.getClass());
                constructor.setAccessible(true);
                Object listener = constructor.newInstance(owner);
                if (idle) {
                    s.dispatching = true;
                    try {
                        // On first load the native point getter returns the cached address or
                        // GPS instead of consulting the camera. Scope camera selection to
                        // this synchronous callback, leaving response handling to Blinkit.
                        Field initial=null;
                        if(kind==2&&s.chosen&&!s.pending&&!s.touching&&Boolean.TRUE.equals(optionalField(owner,"S1"))){
                            initial=owner.getClass().getDeclaredField("S1");
                            initial.setAccessible(true);
                            initial.setBoolean(owner,false);
                        }
                        try { Method idleMethod=callback.getDeclaredMethod("f");idleMethod.setAccessible(true);idleMethod.invoke(listener); }
                        finally { if(initial!=null)initial.setBoolean(owner,true); }
                    }
                    finally { s.dispatching = false; }
                } else {
                    Method startMethod=callback.getDeclaredMethod("b",int.class);startMethod.setAccessible(true);startMethod.invoke(listener,1);
                }
            } catch (Exception | LinkageError ignored) {
                s.dispatching = false;
                Log.w(TAG, "Native address callback unavailable");
            }
        }
        // Mirror the native idle action sequence without waiting for GoogleMap or its drag listener.
        private boolean sendSelectedPin(LegacyState s){
            if(s.pending||s.touching||!s.chosen||!actual(s.chosenLat,s.chosenLon))return false;
            Object fragment=s.pageFragment.get();
            boolean dispatched=false;
            try{

                if(fragment==null||field(field(fragment,"K1"),"d")!=owner)return false;
                Object model=call(fragment,"X4");
                if(s.pageModel.get()!=model||Boolean.TRUE.equals(field(model,"shouldDisableMapInteraction"))||call(model,"o")==null)return false;

                Method make=fragment.getClass().getDeclaredMethod("T4",Double.class,Double.class,Float.class);
                Method send=fragment.getClass().getDeclaredMethod("U4",java.util.List.class);
                make.setAccessible(true);send.setAccessible(true);
                Object change=make.invoke(fragment,s.chosenLat,s.chosenLon,(float)s.chosenZoom);
                if(change==null)return false;
                Object config=s.configAction==null?null:s.configAction.get();
                if(config==null){
                    Object listener=optionalField(owner,"d");
                    if(listener!=null&&optionalField(listener,"a")==fragment)config=optionalField(listener,"b");
                }
                Object actions=null;
                if(config!=null){
                    Object maps=call(config,"b");
                    Object drag=maps==null?null:call(maps,"a");
                    if(drag!=null)actions=call(drag,"b");
                }
                int serial=s.serial;

                send.invoke(fragment,java.util.Collections.singletonList(change));
                dispatched=true;
                if(serial!=s.serial||closed||s.touching||s.pageModel.get()!=model)return true;

                if(actions instanceof java.util.List&&!((java.util.List<?>)actions).isEmpty()){
                    send.invoke(fragment,actions);

                }
                return true;
            }catch(Exception|LinkageError ignored){return dispatched;}
        }
        private void resolvePendingPin(long now){
            LegacyState s=legacyState;
            if(!s.pinLoading){s.pinWaitingSince=0;return;}
            if(s.pinWaitingSince==0)s.pinWaitingSince=now;
            if(now-s.pinWaitingSince<850||!directEditor||!manualPicker(s)||!visible||s.pinSent||
               !s.chosen||s.pending||s.touching||s.dispatching||s.selectionGate.pending()||
               sentSerial!=s.serial||!actual(s.chosenLat,s.chosenLon))return;
            s.pinSent=true;
            legacyCallback(true);
        }
        private void announceLegacyMove() {
            if(kind==3&&!legacyState.selectionGate.pending())return;
            if (!legacyState.announced) {
                legacyState.announced = true;
                legacyCallback(false);
            }
        }
        // Use the stock projection only to locate the fixed pin on screen, not
        // to choose its geographic position. Keep the existing UI's padding.
        private boolean legacyAnchor() {
            if(kind==3){
                if(directPreview||directEditor){nativePinVisible=false;pinX=.5;pinY=.5;return true;}
                try{
                    Object pin=call(owner,"getDraggableMarkerView");
                    nativePinVisible=pin instanceof View && ((View)pin).isShown();
                    if(nativePinVisible){
                        double[] a=anchor((View)pin,null,frame);
                        if(a!=null){pinX=a[0];pinY=a[1];return true;}
                    }
                }catch(Exception ignored){}
                // Read-only preview has no draggable pin view by design.
                // Center on the page model coordinate, and draw a map marker.
                if(readOnly(legacyState)){pinX=.5;pinY=.5;return true;}
                return false;
            }
            // map_fragment.xml constrains the fixed pin to the guide view.
            // Use the actual screen anchor rather than frozen Google projection.
            try {
                Object binding=optionalField(owner,"K1");
                Object root=optionalField(binding,"a");
                if(root instanceof View){
                    double[] a=anchor(resourceView((View)root,"pin_marker"),resourceView((View)root,"guide_view"),frame);
                    if(a!=null){pinX=a[0];pinY=a[1];return true;}
                }
            }catch(Exception ignored){}
            try {
                Object cam = getCamera.invoke(map);
                Object ll = field(cam, "a");
                Object projection = getProjection.invoke(map);
                Point p = (Point)projection.getClass().getMethod("z", ll.getClass()).invoke(projection, ll);
                double x = (double)p.x / frame.getWidth(), y = (double)p.y / frame.getHeight();
                if (x >= .05 && x <= .95 && y >= .05 && y <= .95) { pinX=x; pinY=y; }
            } catch (Exception ignored) {}
            return Double.isFinite(pinX) && Double.isFinite(pinY);
        }
        private void seedLegacy() {
            LegacyState s = legacyState;
            if (s.target || kind==3) return;
            // A genuine existing address is a valid seed if the app's i4
            // camera request arrived before this renderer attached.
            try {
                Object address = optionalField(owner, "R1");
                double lat=Double.NaN,lon=Double.NaN;
                if(address!=null){lat=number(call(address,"V"));lon=number(call(address,"a0"));}
                if(!actual(lat,lon)){
                    JSONArray p=coordinate(optionalField(owner,"V1"));
                    if(p==null)return;
                    lat=p.getDouble(1);lon=p.getDouble(0);
                }
                if (!actual(lat, lon)) return;
                s.lat=lat; s.lon=lon; s.zoom=18; s.target=true; s.pending=true; s.serial++;
            } catch (Exception ignored) {}
        }
        // Fixed delivery review uses only the actual config marker or explicit
        // address pair, not the map's stale camera, GPS fallback or selection
        // callbacks. No draggable pin/layout or GoogleMap object is required.
        private void runPreview(){
            LegacyState s=legacyState;
            double lat=s.markerLat,lon=s.markerLon;
            if(!actual(lat,lon)){lat=s.explicitLat;lon=s.explicitLon;}
            if(!actual(lat,lon)){
                phase="OSM-05";visible=false;web.setAlpha(0f);return;
            }
            try{
                // Start at neighbourhood scale; the user can zoom in to the
                // exact pin. Do not include layout dimensions in the target
                // identity, or a sheet resize would recenter a browsed map.
                JSONObject target=new JSONObject().put("center",coordinate(lat,lon))
                    .put("zoom",OsmGeometry.reviewZoom(s.zoom)).put("bearing",0)
                    .put("x",.5).put("y",.5).put("preview",true).put("fixedSelection",true).put("interactive",true);
                String cameraJson=target.toString();
                JSONObject fixed=new JSONObject().put("markers",new JSONArray()).put("lines",new JSONArray());
                String featureJson=fixed.toString();
                boolean changed=!cameraJson.equals(lastCamera)||!featureJson.equals(lastFeatures);
                if(changed){visible=false;web.setAlpha(0f);}
                String command="(function(){if(!window.vtsMap)return 0;";
                if(changed)command+="window.vtsMap.camera("+cameraJson+");window.vtsMap.features("+featureJson+");";
                command+="window.vtsMap.resizePreview();return {status:window.vtsMap.failed()?3:(window.vtsMap.ready()?(window.vtsMap.settled()?2:(window.vtsMap.browsing()?5:4)):1 )};})()";
                final int request=s.serial,token=++evaluation;
                pending=true;pendingSince=android.os.SystemClock.uptimeMillis();
                web.evaluateJavascript(command,raw->{
                    if(closed||token!=evaluation)return;
                    pending=false;
                    if(request!=s.serial)return;
                    try{
                        JSONObject result=new JSONObject(raw);

                        raw=String.valueOf(result.optInt("status",0));
                    }catch(Exception ignored){phase="OSM-03";return;}
                    if("3".equals(raw)){reload();return;}
                    if("1".equals(raw)||"2".equals(raw)||"4".equals(raw)||"5".equals(raw)){
                        lastCamera=cameraJson;lastFeatures=featureJson;phase="OSM-04";
                    }else{lastCamera="";lastFeatures="";phase="OSM-03";return;}
                    // Do not show a previous address while the new preview
                    // tiles load. Once displayed, preserve it during refresh.
                    if("2".equals(raw)||(("4".equals(raw)||"5".equals(raw))&&visible)){
                        if("2".equals(raw)||"5".equals(raw))lastHealthy=android.os.SystemClock.uptimeMillis();
                        visible=true;phase="OSM-READY";web.setAlpha(1f);
                    }
                });
            }catch(Exception|LinkageError ignored){pending=false;phase="OSM-02";visible=false;web.setAlpha(0f);}
        }
        int stillRequest=-1,stillGesture=-1,stillRevision=-1;
        double stillLat,stillLon,stillZoom;
        long stillSince;
        private void runLegacy() {
            LegacyState s = legacyState;
            seedLegacy();
            if(directPreview&&!s.target){phase="OSM-05";return;}
            if (!s.target || !legacyAnchor()) { phase="OSM-02"; return; }
            try {
                String command = "(function(){if(!window.vtsMap)return null;";
                final int request = s.serial, gesture=s.gestureEpoch;
                if (sentSerial != request) {
                    s.pending = true;
                    if(kind!=3)announceLegacyMove();
                    JSONObject target = new JSONObject().put("center", coordinate(s.lat,s.lon))
                        .put("zoom", Math.max(2,s.zoom-1)).put("bearing",0)
                        .put("x",pinX).put("y",pinY).put("interactive",!lockedLegacy())
                        .put("serial",request).put("preview",directPreview).put("fixedSelection",directEditor);
                    command += "window.vtsMap.camera(" + target + ");";
                    if(directEditor){
                        // Never draw a geographic marker on a location picker.
                        command += "window.vtsMap.features({markers:[],lines:[]});";
                    }else if(directPreview||readOnly(s)){
                        JSONObject fixed=new JSONObject().put("markers",nativePinVisible?new JSONArray():new JSONArray().put(coordinate(s.lat,s.lon))).put("lines",new JSONArray());
                        command += "window.vtsMap.features(" + fixed + ");";
                    }
                }
                JSONObject layout = new JSONObject().put("x",pinX).put("y",pinY).put("locked",lockedLegacy());
                command += "return window.vtsMap.selection(" + layout + ");})()";
                pending = true;
                pendingSince=android.os.SystemClock.uptimeMillis();
                final int token=++evaluation;
                web.evaluateJavascript(command, raw -> {
                    if(closed||token!=evaluation)return;
                    pending = false;
                    if (request != s.serial) return;
                    try {
                        if (raw == null || "null".equals(raw)) { phase="OSM-03"; sentSerial=-1; return; }
                        JSONObject result = new JSONObject(raw);
                        if(result.optBoolean("fatal")) {reload();return;}
                        if (result.optInt("serial",-1) != request) { phase="OSM-03";sentSerial=-1; return; }
                        sentSerial = request;
                        // A poll sampled before a new touch/release is stale.
                        // Never deliver it to the native address update.
                        if(gesture!=s.gestureEpoch){s.pending=true;return;}
                        boolean ready = result.optBoolean("ready");
                        boolean moving = result.optBoolean("moving") || s.touching;
                        boolean settled = result.optBoolean("settled",ready);
                        int revision = result.optInt("revision",-1);
                        if (ready) {
                            if(settled || moving)lastHealthy=android.os.SystemClock.uptimeMillis();
                            if(!visible) Log.i(TAG,"Independent address map visible");
                            visible=true;web.setAlpha(1f);updateShimmer(true);
                        } else if(visible) {
                            web.setAlpha(1f);
                        }
                        if(kind==3 && taps.accept(request,result.optInt("tapZoom",0),!lockedLegacy()) && s.selectionGate.begin())announceLegacyMove();
                        if (moving || revision != seenRevision) {
                            s.pending=true;
                            announceLegacyMove();
                        }
                        if (!ready || moving || (kind!=2&&!settled)) { stillRequest=-1;phase="OSM-04"; return; }
                        double lat=result.optDouble("lat",Double.NaN), lon=result.optDouble("lon",Double.NaN);
                        double zoom=result.optDouble("zoom",Double.NaN)+1;
                        if (!actual(lat,lon) || !Double.isFinite(zoom) || zoom<3 || zoom>24) return;
                        // Pin position is independent of outstanding style/glyph/tile requests.
                        if(kind==2){
                            long tick=android.os.SystemClock.uptimeMillis();
                            if(stillRequest!=request||stillGesture!=gesture||stillRevision!=revision||
                               Math.abs(lat-stillLat)>1e-7||Math.abs(lon-stillLon)>1e-7||Math.abs(zoom-stillZoom)>.001){
                                stillRequest=request;stillGesture=gesture;stillRevision=revision;
                                stillLat=lat;stillLon=lon;stillZoom=zoom;stillSince=tick;
                                s.pending=true;return;
                            }
                            if(tick-stillSince<180)return;
                            lastHealthy=tick;
                        }
                        boolean changed = !s.chosen || Math.abs(s.chosenLat-lat)>1e-7 ||
                            Math.abs(OsmGeometry.wrapLongitude(s.chosenLon-lon))>1e-7;
                        boolean notify = kind==3 ? s.selectionGate.pending() : changed || seenRevision != revision || s.announced;
                        s.chosenLat=lat; s.chosenLon=lon; s.chosenZoom=zoom;
                        // A subsequent listener refresh must seed from the
                        // last settled selection, not the first page target.
                        if(!lockedLegacy()){s.lat=lat;s.lon=lon;s.zoom=zoom;}
                        s.chosen=true; s.pending=false; s.announced=false; seenRevision=revision;
                        phase="OSM-READY";
                        if (notify && !directPreview && !readOnly(s) && !lockedLegacy()) {
                            // Consume before the stock callback; server response/rebind
                            // cannot arm another update. Even a drag returning to
                            // its starting point finishes the native loading state.
                            if(kind!=3||s.selectionGate.consume()){s.pinSent=true;legacyCallback(true);}
                        }
                    } catch (Exception ignored) { phase="OSM-03"; sentSerial=-1; }
                });
            } catch (Exception | LinkageError ignored) { pending=false; phase="OSM-02"; }
        }
        @Override public void run() {
            if (closed) return;
            if (!frame.isAttachedToWindow()) { close(); return; }
            if(web.getParent()!=frame){restart();return;}
            if(!frame.isShown()||frame.getWindowVisibility()!=View.VISIBLE){
                // Keep lifecycle cleanup and the selected address state intact.
                frame.postDelayed(this,1000);return;
            }
            long nowTick=android.os.SystemClock.uptimeMillis();
            if(kind==3&&frame.isShown()&&nowTick-lastModeCheck>=900){
                lastModeCheck=nowTick;
                Object nativeMap=null;
                try{nativeMap=call(owner,"getGoogleMapForProjection");}catch(Exception ignored){}
                refreshPreviewMode(owner,nativeMap);
                prepareModernEdit(owner,nativeMap);
                resolvePendingPin(nowTick);
                if(directPreview!=readOnly(legacyState)||directEditor!=directEditor(legacyState)){
                    // Schedule the correct parent/nested surface; do not render
                    // on the obsolete surface while its replacement attaches.
                    visible=false;web.setAlpha(0f);
                    schedule(owner,nativeMap,3,0);frame.postDelayed(this,180);return;
                }
            }
            if(pending && nowTick-pendingSince>5000){pending=false;evaluation++;sentSerial=-1;if(!directPreview||!visible)lastCamera="";}
            // Retain a usable painted map during partial tile outages.
            // Fatal renderer errors still request recovery through reload().
            if(!visible && !pending && nowTick-lastHealthy>25000)reload();
            if(visible&&nowTick-lastHealthy<2000){
                if(healthySince==0)healthySince=nowTick;
                if(nowTick-healthySince>=60000){reloads=0;nextReload=0;RESTART_COUNTS.remove(frame);healthySince=nowTick;}
            }else healthySince=0;
            if (loaded && !pending && frame.isShown() && frame.getWidth() > 0 && frame.getHeight() > 0
                    && frame.getWindowVisibility() == View.VISIBLE) {
                if(directPreview)runPreview();
                else if (legacyState!=null) runLegacy();
                else try {
                    long now=android.os.SystemClock.uptimeMillis();
                    if(cachedFeatures==null||now-featureTime>=500){
                        cachedFeatures=features();featureTime=now;
                        String json=cachedFeatures.toString();
                        if(!json.equals(cachedJson))lastChange=now;
                        cachedJson=json;
                    }
                    JSONArray riders=cachedFeatures.optJSONArray("riders");
                    boolean nextTracking=kind<2&&!addressScreen(frame)&&(DeliveryTrackingUi.isTracking(frame)||(riders!=null&&riders.length()>0));
                    if(nextTracking!=tracking){
                        tracking=nextTracking;web.setClickable(tracking);
                        web.setImportantForAccessibility(tracking?View.IMPORTANT_FOR_ACCESSIBILITY_AUTO:View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                    }
                    JSONObject c=modelCamera(cachedFeatures);
                    if(c==null && !(kind==0 && MODELS.containsKey(owner))){try{c=camera();}catch(Exception|LinkageError ignored){}}
                    if (c == null) {
                        // A missing/recycled model must not keep an unrelated pin visible.
                        phase = "OSM-02";
                        visible = false;
                        web.setAlpha(0f);
                        lastCamera = "";
                    } else {
                        if(tracking){
                            ModelBinding binding=kind==0?MODELS.get(owner):null;
                            Object model=kind==0?(binding==null?optionalField(owner,"X0"):binding.data):null;
                            c.put("tracking",true).put("interactive",true).put("follow",!Boolean.TRUE.equals(optionalField(model,"disableMapRecentering")));
                        }
                        String cameraJson = c.toString();
                        String featureJson = "";
                        String next=cachedJson;
                        if(!next.equals(lastFeatures))featureJson=next;
                        String command = "(function(){if(!window.vtsMap)return 0;";
                        if (!cameraJson.equals(lastCamera)) {
                            lastChange=now;
                            command += "window.vtsMap.camera(" + cameraJson + ");";

                        }
                        if (!featureJson.isEmpty()) command += "window.vtsMap.features(" + featureJson + ");";
                        command += "return window.vtsMap.failed()?3:(window.vtsMap.ready()?(window.vtsMap.settled()?2:4):1);})()";
                        final String sentFeatures = featureJson;
                        pending = true;
                        pendingSince=android.os.SystemClock.uptimeMillis();
                        final int token=++evaluation;
                        web.evaluateJavascript(command, result -> {
                            if(closed||token!=evaluation)return;
                            pending = false;
                            if (!closed) {
                                if("3".equals(result)){reload();return;}
                                boolean ready = "2".equals(result) || "4".equals(result);
                                if (ready || "1".equals(result)) {
                                    lastCamera = cameraJson;
                                    if (!sentFeatures.isEmpty()) lastFeatures = sentFeatures;
                                    phase = "OSM-04";
                                } else {
                                    lastCamera = "";
                                    lastFeatures = "";
                                    phase = "OSM-03";
                                }
                                if(ready){
                                    if("2".equals(result))lastHealthy=android.os.SystemClock.uptimeMillis();
                                    if(!visible) Log.i(TAG,"Independent map visible");
                                    visible=true;web.setAlpha(1f);updateShimmer(true);
                                }
                            }
                        });
                    }
                } catch (Exception | LinkageError e) {
                    pending = false;
                    visible = false;
                    phase = "OSM-02";
                    web.setAlpha(0f);
                    lastCamera = "";
                    if (!warned) { warned = true; Log.w(TAG, "Stock camera unavailable; native map retained"); }
                }
            } // Parent visibility already controls children; do not clear overlay alpha.
            if(visible && frame.isShown())updateShimmer(true);else restoreShimmer();
            // Keep the basemap above any native renderer child added after attach.
            // Only reorder children INSIDE the map container, never app controls.
            if(visible && (kind==CHAT||kind==2||directPreview||directEditor||MAP_VIEW.equals(frame.getClass().getName())) && frame.isShown() && frame.getChildCount()>0){
                View top=frame.getChildAt(frame.getChildCount()-1);
                if(top!=web&&top!=status){web.bringToFront();status.bringToFront();}
            }
            // Visible, non-sensitive test diagnostic only after a prolonged failure.
            boolean interruptedSelection=legacyState!=null&&legacyState.selectionGate.pending()&&!legacyState.touching;
            boolean stalled=nowTick-lastHealthy>25000;
            if(!stalled&&visible)recoveryBlocked=false;
            boolean showFailure = frame.isShown()&&((!visible&&nowTick-started>=10000)||
                (stalled&&(recoveryBlocked||interruptedSelection)));
            if(showFailure){
                String label=interruptedSelection?"Map unavailable. Tap to retry, then select the pin again.":"Map unavailable. Tap to retry.";
                if(!label.contentEquals(status.getText()))status.setText(label);
            }
            status.setVisibility(showFailure ? View.VISIBLE : View.GONE);
            boolean active=legacyState!=null&&(legacyState.touching||(!directPreview&&legacyState.pending)||legacyState.selectionGate.pending());
            frame.postDelayed(this,OsmGeometry.pollDelay(legacyState!=null,visible,active,tracking,nowTick-lastChange));
        }
        @Override public void onViewAttachedToWindow(View v) {}
        @Override public void onViewDetachedFromWindow(View v) { close(); }
        void close() {
            if (closed) return;
            closed = true;
            restoreShimmer();
            frame.removeCallbacks(this);
            frame.removeOnAttachStateChangeListener(this);
            WeakReference<Session> ref = SESSIONS.get(frame);
            if (ref != null && ref.get() == this) SESSIONS.remove(frame);
            if (legacyState != null && legacyState.session != null && legacyState.session.get() == this) {
                if(legacyState.chosen && !legacyState.pending){
                    legacyState.lat=legacyState.chosenLat;legacyState.lon=legacyState.chosenLon;legacyState.zoom=legacyState.chosenZoom;
                }
                legacyState.session = null;
                legacyState.touching = false;
                legacyState.selectionGate.cancel();
                legacyState.chosen = false;
                legacyState.pending = true;
            }
            try {web.stopLoading();}catch(RuntimeException ignored){}
            try {if(status.getParent()==frame)frame.removeView(status);}catch(RuntimeException ignored){}
            try {if(web.getParent()==frame)frame.removeView(web);}catch(RuntimeException ignored){}
            try {web.destroy();}catch(RuntimeException ignored){}
        }
    }
}
