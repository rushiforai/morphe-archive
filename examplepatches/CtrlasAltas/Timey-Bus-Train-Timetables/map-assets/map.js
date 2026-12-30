'use strict';
const status = document.getElementById('status');
const styles = {light: 'https://tiles.openfreemap.org/styles/liberty', dark:'https://tiles.openfreemap.org/styles/dark'};
const empty = () => ({type:'FeatureCollection',features:[]});
const data = {stops:empty(),vehicles:empty(),lines:empty(),location:empty()};
let map, loaded=false, readySent=false, dark=false, initial=false;
let attaching=false;
const icons=window.aevrynMarkerIcons||{prepare:()=>{},reset:()=>{}};
const reportCache={};
const report=(kind,total,visible=-1)=>{const key=total+":"+visible;if(reportCache[kind]===key)return;reportCache[kind]=key;send("diagnostic",{kind,total,visible});};
function reportVisible(){
 if(!loaded)return;
 for(const [kind,layers] of [["stops",["aevryn-stops","aevryn-stop-icons"]],["vehicles",["aevryn-vehicles","aevryn-vehicle-icons"]],["lines",["aevryn-route"]]]){
  try{const available=layers.filter(l=>map.getLayer(l));const visible=available.length?map.queryRenderedFeatures({layers:available}).length:0;report(kind,data[kind].features.length,visible);}catch(_){}
 }
}
const send = (kind, data={}) => { try { window.AevrynMapEvents.event(JSON.stringify({kind,data})); } catch (_) {} };
send('boot');
window.addEventListener('error',e=>send('error',{message:String(e.message||'Script error').slice(0,120)}));
const fail = e => {status.textContent='Map could not load: '+String(e?.message||e).slice(0,120); send('error',{message:status.textContent});};
const latLng = p => ({latitude:p.lat,longitude:p.lng});
const snapshot = () => { const c=map.getCenter(), b=map.getBounds();return {latitude:c.lat,longitude:c.lng,zoom:map.getZoom()+1,heading:map.getBearing(),pitch:map.getPitch(),latitudeDelta:b.getNorth()-b.getSouth(),longitudeDelta:b.getEast()-b.getWest(),northEast:latLng(b.getNorthEast()),southWest:latLng(b.getSouthWest())};};
const update = name => {
 if(loaded && (name==='stops'||name==='vehicles'))icons.prepare(map,data[name].features);
 const source=map?.getSource('aevryn-'+name);if(source)source.setData(data[name]);
 if(name!=='location')report(name,data[name].features.length);
};
function attachLayers(){
 if(attaching||!map)return;attaching=true;
 try {
 icons.prepare(map,data.stops.features);icons.prepare(map,data.vehicles.features);
 for (const n of Object.keys(data)) {if(!map.getSource('aevryn-'+n))map.addSource('aevryn-'+n,{type:'geojson',data:data[n]});else map.getSource('aevryn-'+n).setData(data[n]);}
 const layer = (name,type,source,paint,layout={},filter=null) => {if(!map.getLayer(name)){const l={id:name,type,source:'aevryn-'+source,paint,layout};if(filter)l.filter=filter;map.addLayer(l);}};
 const fallback=['==',['get','icon'],''];
 const custom=['!=',['get','icon'],''];
 const iconLayout={'icon-image':['get','icon'],'icon-allow-overlap':true,'icon-ignore-placement':true,'icon-rotation-alignment':'viewport','icon-pitch-alignment':'viewport','icon-size':1};
 layer('aevryn-route','line','lines',{'line-color':['get','color'],'line-width':['get','width'],'line-opacity':1},{'line-join':'round','line-cap':'round'});
 layer('aevryn-stops','circle','stops',{'circle-radius':['get','radius'],'circle-color':['get','color'],'circle-stroke-width':['get','strokeWidth'],'circle-stroke-color':'#ffffff'},{},fallback);
 layer('aevryn-stop-labels','symbol','stops',{'text-color':'#fff','text-halo-color':'#222','text-halo-width':1},{'text-field':['get','label'],'text-size':11,'text-offset':[0,1.3],'text-font':['Noto Sans Regular']},fallback);
 layer('aevryn-stop-icons','symbol','stops',{},iconLayout,custom);
 layer('aevryn-vehicles','circle','vehicles',{'circle-radius':11,'circle-color':['get','color'],'circle-stroke-width':2,'circle-stroke-color':'#ffffff'},{},fallback);
 layer('aevryn-vehicle-labels','symbol','vehicles',{'text-color':'#ffffff','text-halo-color':'#222','text-halo-width':0.8},{'text-field':['get','label'],'text-size':11,'text-allow-overlap':true,'text-font':['Noto Sans Regular']},fallback);
 layer('aevryn-vehicle-icons','symbol','vehicles',{},iconLayout,custom);
 layer('aevryn-location','circle','location',{'circle-radius':7,'circle-color':'#2789ff','circle-stroke-width':2,'circle-stroke-color':'#fff'});
 loaded=true;status.textContent='';send('style');
 if(!readySent){readySent=true;send('ready',snapshot());}else send('camera',snapshot());
 }catch(e){fail(e);}finally{attaching=false;}
}
function pos(item){return [Number(item.longitude), Number(item.latitude)];}
function point(item,kind){
 const c=pos(item);if(!c.every(Number.isFinite)||Math.abs(c[1])>90)return null;
 return {type:'Feature',geometry:{type:'Point',coordinates:c},properties:{id:String(item.id||''),markerType:kind,label:String(kind==='vehicle'?(item.label||''):(item.pointCount||'')),color:typeof item.color==='string'&&/^#[a-fA-F0-9]{6}$/.test(item.color)?item.color:(kind==='vehicle'?'#267db5':'#e73b81'),strokeWidth:item.isSelected?3:item.isCluster?2:1.5,radius:item.isSelected?11:item.isCluster?12:7,selected:item.isSelected===true,cluster:item.isCluster===true,isCity:item.isCity===true,markerKind:String(item.markerKind||''),transportType:String(item.transportType||''),icon:''}};
}
window.timeyMap = {
 camera(c,animate){if(!map||!Number.isFinite(c.latitude)||!Number.isFinite(c.longitude))return;let p={center:pos(c)};if(Number.isFinite(c.zoom))p.zoom=Math.max(0,c.zoom-1);if(Number.isFinite(c.heading))p.bearing=c.heading;if(Number.isFinite(c.pitch))p.pitch=Math.min(60,c.pitch);if(animate)map.easeTo({...p,duration:Math.min(2000,Math.max(0,c.duration??300))});else map.jumpTo(p);},
 fit(a,p,animate){if(!map||!a.length)return;const b=new maplibregl.LngLatBounds();for(const x of a)b.extend(pos(x));map.fitBounds(b,{padding:{top:p.top||30,bottom:p.bottom||30,left:p.left||30,right:p.right||30},maxZoom:17,duration:animate?350:0});},
 markers(kind,a){if(!['stops','vehicles'].includes(kind))return;data[kind]={type:'FeatureCollection',features:a.map(i=>point(i,kind==='vehicles'?'vehicle':'stop')).filter(Boolean)};update(kind);},
 lines(a){data.lines={type:'FeatureCollection',features:a.map(i=>({type:'Feature',geometry:{type:'LineString',coordinates:(i.coordinates||[]).map(pos)},properties:{color:typeof i.color==='string'&&/^#[a-fA-F0-9]{6}$/.test(i.color)?i.color:'#ff4081',width:Math.min(20,Math.max(1,Number(i.width)||4))}})).filter(i=>i.geometry.coordinates.length>1&&i.geometry.coordinates.every(c=>c.every(Number.isFinite)))};update('lines');},
 location(c){data.location={type:'FeatureCollection',features:c?[{type:'Feature',geometry:{type:'Point',coordinates:pos(c)},properties:{}}]:[]};update('location');},
 theme(v){if(dark===v||!map)return;dark=v;loaded=false;icons.reset();map.setStyle(styles[v?'dark':'light']);},
 resize(){map?.resize();}
};
try {
 map=new maplibregl.Map({container:'map',style:styles.light,center:[25.2797,54.6872],zoom:12,attributionControl:false,maxPitch:60});
 map.on('style.load',attachLayers);
 map.on('load',()=>{if(!loaded)attachLayers()});
 let tries=0;const timer=setInterval(()=>{if(!loaded&&map.isStyleLoaded())attachLayers();if(++tries>=60||readySent)clearInterval(timer);},1000);
 map.on('error',e=>{if(!loaded)fail(e.error||'style unavailable');else send('error',{message:String(e.error?.message||'MapLibre resource/layer error').slice(0,120)});});
 map.on('idle',reportVisible);
 map.on('moveend',()=>{if(loaded)send('camera',snapshot());});
 map.on('dragstart',()=>send('pan'));
 map.on('click',e=>{const layers=['aevryn-vehicle-icons','aevryn-vehicles','aevryn-stop-icons','aevryn-stops'].filter(l=>map.getLayer(l));const features=layers.length?map.queryRenderedFeatures(e.point,{layers}):[];if(features.length){const p=features[0].properties;send('marker',{id:p.id,markerType:p.markerType});return;}send('press',latLng(e.lngLat));});
} catch(e){fail(e);}
