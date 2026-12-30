// Real Canvas 2D icon rasterization plus mocked map engine and bridge callbacks.
// Run with Node.js and @napi-rs/canvas; the APK itself uses the standard WebView canvas.
const vm=require('vm'),fs=require('fs'),assert=require('assert');
const {createCanvas}=require('@napi-rs/canvas');
const createMarkerRenderer=require('./map-assets/markers.js');
const iconRenderer=createMarkerRenderer(()=>createCanvas(1,1));
const sent=[],status={textContent:''};
class MockMap {
  constructor(){this.handlers={};this.sources={};this.layers={};this.images={};this.center={lat:54.68,lng:25.28};this.zoom=12;this.hit=[];this.failImages=false;}
  on(k,v){this.handlers[k]=v;}
  getCenter(){return this.center;}
  getBounds(){return{getNorth:()=>55,getSouth:()=>54,getEast:()=>26,getWest:()=>25,getNorthEast:()=>({lat:55,lng:26}),getSouthWest:()=>({lat:54,lng:25})}}
  getZoom(){return this.zoom;}getBearing(){return 0;}getPitch(){return 0;}
  getSource(n){return this.sources[n]}
  addSource(n,s){this.sources[n]={data:s.data,setData(d){this.data=d}}}
  getLayer(n){return this.layers[n]}addLayer(l){this.layers[l.id]=l}
  hasImage(n){return Object.hasOwn(this.images,n)}
  addImage(n,data,opts){if(this.failImages)throw Error('simulated unavailable GPU image');assert(!this.hasImage(n));assert(data.width>0&&data.height>0&&data.data.length===data.width*data.height*4);assert.equal(opts.pixelRatio,2);this.images[n]=data}
  jumpTo(p){this.center={lng:p.center[0],lat:p.center[1]};if(p.zoom!==undefined)this.zoom=p.zoom;this.handlers.moveend()}
  easeTo(p){this.jumpTo(p)}resize(){}
  setStyle(url){this.style=url;this.sources={};this.layers={};this.images={};}
  queryRenderedFeatures(...args){this.query=args;return this.hit}
}
const ctx=vm.createContext({document:{getElementById:()=>status},setInterval:()=>0,clearInterval:()=>{},window:{aevrynMarkerIcons:iconRenderer,addEventListener:()=>{},AevrynMapEvents:{event:s=>sent.push(JSON.parse(s))}},maplibregl:{Map:MockMap},console});
const run=s=>vm.runInContext(s,ctx);
run(fs.readFileSync(__dirname+'/map-assets/map.js','utf8'));run("map.handlers['style.load']()");
assert(sent.some(x=>x.kind==='ready'));
run(`window.timeyMap.markers('stops',[
{id:'s1',latitude:54.6,longitude:25.2,color:'#12ab34'},
{id:'s2',latitude:54.7,longitude:25.2,isSelected:true},
{id:'s3',latitude:54.7,longitude:25.3,isCluster:true,pointCount:5},
{id:'city',latitude:54.7,longitude:25.4,markerKind:'city',isCity:true}
]);window.timeyMap.markers('vehicles',[
{id:'b1',latitude:54.6,longitude:25.3,label:'120',color:'#123456',transportType:'bus'},
{id:'b2',latitude:54.7,longitude:25.3,label:'2',color:'#087ca7',transportType:'Trolley Bus'},
{id:'b3',latitude:54.7,longitude:25.4,label:'76',color:'#087ca7',transportType:'bus'},
{id:'b4',latitude:54.7,longitude:25.4,label:'76',color:'#087ca7',transportType:'bus'},
{id:'long',latitude:54.6,longitude:25.25,label:'ABCDEFGHIJKLMNOP',color:'#123456',transportType:'bus'}
]);window.timeyMap.lines([{color:'#123456',width:4,coordinates:[{latitude:54.6,longitude:25.3},{latitude:54.7,longitude:25.4}]}]);
window.timeyMap.camera({latitude:54.7,longitude:25.3,zoom:15},false);
window.timeyMap.location({latitude:54.6,longitude:25.2});`);
assert.equal(run("map.sources['aevryn-stops'].data.features[0].properties.id"),'s1');
assert.deepEqual(Array.from(run("map.sources['aevryn-stops'].data.features.map(f=>f.properties.radius)")),[7,11,12,7]);
let stops=run("map.sources['aevryn-stops'].data.features.map(f=>f.properties.icon)");
assert(stops[0].includes('-stop-'));assert(stops[1].includes('-1-'));assert(stops[2].includes('-cluster-'));assert(!stops[3]);
let vehicles=run("map.sources['aevryn-vehicles'].data.features.map(f=>f.properties.icon)");
assert(vehicles[0].includes('-bus-'));assert(vehicles[1].includes('-trolley-'));assert.equal(vehicles[2],vehicles[3]);assert(!vehicles[4]);
assert.equal(run("Object.keys(map.images).length"),6);  // shared bitmap for identical route/color/type
assert.deepEqual(JSON.parse(run("JSON.stringify(map.layers['aevryn-stop-icons'].filter)")),['!=',['get','icon'],'']);
assert.deepEqual(JSON.parse(run("JSON.stringify(map.layers['aevryn-stops'].filter)")),['==',['get','icon'],'']);
assert.equal(run("map.sources['aevryn-vehicles'].data.features[0].properties.label"),'120');
assert.equal(run("map.sources['aevryn-lines'].data.features[0].geometry.coordinates.length"),2);
assert.equal(run("map.sources['aevryn-location'].data.features.length"),1);
assert.equal(sent.find(x=>x.kind==='camera').data.zoom,15);
run("map.hit=[{properties:{id:'b1',markerType:'vehicle'}}];map.handlers.click({point:{},lngLat:{lat:54.6,lng:25.3}});");
assert(run("map.query[1].layers.includes('aevryn-vehicle-icons')"));
run("map.hit=[{properties:{id:'s2',markerType:'stop'}}];map.handlers.click({point:{},lngLat:{lat:54.7,lng:25.2}});");
assert(run("map.query[1].layers.includes('aevryn-stop-icons')"));
assert.deepEqual(sent.filter(x=>x.kind==='marker').map(x=>x.data),[{id:'b1',markerType:'vehicle'},{id:'s2',markerType:'stop'}]);
run("window.timeyMap.theme(true);map.handlers['style.load']();");
assert(run('map.style').endsWith('/dark'));
assert.equal(run("Object.keys(map.images).length"),6);
assert.equal(run("map.sources['aevryn-stops'].data.features[0].properties.id"),'s1');
assert.equal(run("map.sources['aevryn-lines'].data.features.length"),1);
assert.equal(sent.filter(x=>x.kind==='ready').length,1);
run("map.failImages=true;window.timeyMap.markers('vehicles',[{id:'failed',latitude:54.6,longitude:25.2,label:'999',color:'#123456',transportType:'bus'}]);");
assert.equal(run("map.sources['aevryn-vehicles'].data.features[0].properties.icon"),''); // retained circle & label
assert.equal(run("map.sources['aevryn-vehicles'].data.features[0].properties.label"),'999');
assert.equal(iconRenderer.typeFor('not-recognized'),'transit');
const limited=createMarkerRenderer(()=>createCanvas(1,1)),imgMap=new MockMap();
const features=Array.from({length:limited.MAX_ICONS+3},(_,i)=>({properties:{markerType:'vehicle',transportType:'bus',label:String(i),color:'#087ca7'}}));
limited.prepare(imgMap,features);assert.equal(Object.keys(imgMap.images).length,limited.MAX_ICONS);assert(features.slice(-3).every(f=>!f.properties.icon));
const html=fs.readFileSync(__dirname+'/map-assets/index.html','utf8'),bridge=fs.readFileSync(__dirname+'/runtime/MapBridge.kt','utf8');
const links=Array.from(html.matchAll(/<a href="([^"]+)"/g),m=>m[1]);
assert.deepEqual(links,['https://openfreemap.org/','https://openmaptiles.org/','https://www.openstreetmap.org/copyright']);
for(const link of links)assert(bridge.includes('"'+link+'"'));
assert(bridge.includes('"markers.js","map.js","maplibre-gl.js"'));
assert(html.indexOf('src="markers.js"')<html.indexOf('src="map.js"'));
assert(!/judu/i.test(bridge+html+fs.readFileSync(__dirname+'/map-assets/map.js','utf8')));
console.log('PASS: real icon rasterization, native transport types, selected & cluster icons, image deduplication/cap, city/long-label/failed-image circle fallback, tap IDs, route lines, camera, theme rebuild, attribution; no fallback feed');
