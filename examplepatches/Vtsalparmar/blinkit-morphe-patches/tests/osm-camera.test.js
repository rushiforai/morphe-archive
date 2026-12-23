const assert=require('node:assert/strict');
const fs=require('node:fs'),vm=require('node:vm');
let instance,marker;
class MockMarker {
    constructor(options){this.options=options;marker=this;}
    setLngLat(p){this.point=p.slice();return this;}
    addTo(m){this.map=m;return this;}
    remove(){this.map=null;}
}
class MockMap {
    constructor(options){
        this.options=options; this.center=options.center; this.zoom=options.zoom;
        this.callbacks={};this.moving=false;this.tilesLoaded=true;
        const handler=()=>({enable(){},disable(){},disableRotation(){}});
        this.dragPan=handler();this.touchZoomRotate=handler();this.doubleClickZoom=handler();
        instance=this;
    }
    on(name,fn){this.callbacks[name]=fn;}
    getSource(id){return this.sources?.[id];}
    addSource(id,opts){this.sources??={};this.sources[id]={data:opts.data,setData(d){this.data=d;}};}
    addLayer(l){this.layers??={};this.layers[l.id]=l;}
    getLayer(id){return this.layers?.[id];}
    getStyle(){return {layers:[{type:"symbol",id:"example",layout:{"text-field":["get","name"],"text-font":["Noto Sans Regular"],"icon-image":"example"}}]};}
    setLayoutProperty(){}
    queryRenderedFeatures(){return [{},{},{}];}
    querySourceFeatures(id,opts){return this.tileFeatures?.[opts.sourceLayer]||[];}
    project(coords){return {x:coords[0],y:coords[1]};}
    resize(){this.resizeCount=(this.resizeCount||0)+1;}
    jumpTo(c){if(c.center)this.center=c.center;if(c.zoom!==undefined)this.zoom=c.zoom;this.callbacks.moveend?.();}
    easeTo(c){this.easeCount=(this.easeCount||0)+1;this.jumpTo(c);}
    getCenter(){return this.center;}
    getZoom(){return this.zoom;}
    unproject(){return {lng:this.center[0],lat:this.center[1]};}
    isMoving(){return this.moving;}
    isStyleLoaded(){return true;}
    areTilesLoaded(){return this.tilesLoaded;}
}
const win={innerWidth:400,innerHeight:800};
vm.runInNewContext(fs.readFileSync('patches/src/main/resources/blinkit/osm/map.js','utf8'),{window:win,document:{getElementById:()=>({style:{}})},maplibregl:{Map:MockMap}});
const api=win.vtsMap, layout={x:.5,y:.4,locked:false};
assert.equal(api.selection(layout),null);
api.camera({center:[72.8,22.7],zoom:17,bearing:0,x:.5,y:.4,interactive:true,serial:1});
assert.equal(instance.options.interactive,true);
assert.equal(api.selection(layout).ready,false);
instance.callbacks.error({sourceId:'openmaptiles'});
instance.callbacks.sourcedata({sourceId:'vts-data',tile:{state:'loaded'}});
instance.callbacks.sourcedata({sourceId:'openmaptiles',tile:{state:'errored'}});
instance.callbacks.sourcedata({sourceId:'openmaptiles',tile:{state:'loaded',aborted:true}});
instance.callbacks.idle();
assert.equal(api.ready(),false);
assert.equal(api.settled(),false);
instance.tilesLoaded=false;
instance.callbacks.sourcedata({sourceId:'openmaptiles',tile:{state:'loaded'}});
instance.callbacks.idle();
assert.equal(api.ready(),true);
assert.equal(api.settled(),false);
instance.tilesLoaded=true;
let first=api.selection(layout);
instance.callbacks.zoomstart({});
instance.callbacks.zoomstart({originalEvent:{type:'touchmove'}});
assert.equal(api.selection(layout).tapZoom,0);
instance.callbacks.zoomstart({originalEvent:{type:'touchend',changedTouches:[{}],touches:[]}});
assert.equal(api.selection(layout).tapZoom,1);
assert.equal(api.selection(layout).tapZoom,1);
assert.equal(first.ready,true);assert.equal(first.serial,1);
assert.equal(first.lat,22.7);assert.ok(Math.abs(first.lon-72.8)<1e-8);
instance.moving=true;instance.center=[72.9,22.8];
assert.equal(api.selection(layout).moving,true);
instance.moving=false;instance.callbacks.moveend();
let moved=api.selection(layout);
assert.equal(moved.lat,22.8);assert.ok(Math.abs(moved.lon-72.9)<1e-8);
assert.ok(moved.revision>first.revision);
api.camera({center:[73,23],zoom:16,bearing:0,x:.5,y:.4,interactive:true,serial:2});
let searched=api.selection(layout);
assert.equal(searched.tapZoom,0);assert.equal(searched.serial,2);assert.equal(searched.lat,23);assert.equal(searched.lon,73);
// Tiles reloading must not black out a previously rendered map, but
// the selection remains unsettled until the new tiles are loaded.
instance.tilesLoaded=false;
assert.equal(api.ready(),true);
assert.equal(api.selection(layout).ready,true);
assert.equal(api.selection(layout).settled,false);
instance.tilesLoaded=true;
const beforeLayout=api.selection(layout);
const afterLayout=api.selection({x:.5,y:.43,locked:false});
assert.equal(afterLayout.revision,beforeLayout.revision);
assert.equal(afterLayout.settled,true);
instance.callbacks.webglcontextlost();
assert.equal(api.ready(),false);
assert.equal(api.failed(),true);
assert.equal(api.selection(layout).fatal,true);
console.log('Independent camera and visibility/recovery contracts passed (mock renderer)');

// The fixed review must not require a native pin or the selection() API.
// A fresh passive renderer receives the actual marker before style load.
const reviewWindow={innerWidth:400,innerHeight:800};
const attr={style:{}}, reviewPin={style:{},hidden:true}, reviewNote={hidden:true};
const overlay={children:[],replaceChildren(){this.children=[];},appendChild(e){this.children.push(e);}};
vm.runInNewContext(fs.readFileSync('patches/src/main/resources/blinkit/osm/map.js','utf8'),{window:reviewWindow,document:{getElementById:id=>id==='review-label-fallback'?overlay:id==='selection-pin'?reviewPin:id==='review-browse-note'?reviewNote:attr,createElement:()=>({style:{}})},maplibregl:{Map:MockMap,Marker:MockMarker}});
const review=reviewWindow.vtsMap;
review.camera({center:[73,23],zoom:17,bearing:0,x:.5,y:.5,preview:true,interactive:true});
review.features({markers:[[73,23]],lines:[]});
assert.equal(instance.options.interactive,true);
assert.equal(marker,undefined);
assert.equal(reviewPin.hidden,false);
assert.equal(reviewPin.style.left,'50%');
assert.equal(reviewPin.style.top,'50%');
assert.equal(reviewNote.hidden,false);
assert.equal(review.selection({x:.5,y:.5,locked:true}),null);
assert.equal(attr.style.top,'4px');
assert.equal(review.ready(),false);
instance.addSource('openmaptiles',{data:null});
instance.tileFeatures={
 transportation_name:[{properties:{'name:en':'',name:'Local street'}},{properties:{ref:'SH1'}}],
 place:[{properties:{'name:en':'',name:'Local area'},geometry:{type:'Point',coordinates:[170,180]}}],
 poi:[{properties:{'name_en':'',name:'Local shop'},geometry:{type:'Point',coordinates:[180,300]}},{properties:{class:'hospital'},geometry:{type:'Point',coordinates:[180,520]}},{properties:{class:'unknown'},geometry:{type:'Point',coordinates:[180,500]}}],
 housenumber:[{properties:{housenumber:12}}]
};
instance.callbacks.load();
instance.callbacks.sourcedata({sourceId:'openmaptiles',tile:{state:'loaded'}});
instance.callbacks.idle();
assert.equal(review.settled(),true);
assert.equal(review.reviewStats().labels,3);
assert.equal(review.reviewStats().source.roads,2);
assert.equal(review.reviewStats().source.places,1);
assert.equal(review.reviewStats().source.pois,2);
assert.equal(review.reviewStats().source.house,1);
assert.equal(review.reviewStats().fallback,3);
assert.equal(overlay.children.map(e=>e.textContent).join('|'),'Local area|Local shop|Hospital');
assert.equal(review.reviewStats().styleErrors,0);
assert.ok(instance.getLayer('vts-review-houses'));
assert.ok(instance.getLayer('vts-review-water'));
instance.queryRenderedFeatures=()=>Array(12).fill({});
let scans=0;instance.querySourceFeatures=()=>{scans++;return [];};
instance.callbacks.idle();
assert.equal(scans,0);
assert.equal(overlay.children.length,0);
instance.callbacks.error();
assert.equal(review.reviewStats().errors,1);
assert.equal(reviewPin.style.left,'50%');
assert.equal(reviewPin.style.top,'50%');
assert.equal(marker,undefined);
assert.ok(instance.getLayer('vts-review-roads'));
assert.ok(instance.getLayer('vts-review-places'));
assert.ok(instance.getLayer('vts-review-pois'));
instance.center=[73.01,23.01];instance.zoom=18;
instance.callbacks.movestart();
assert.equal(overlay.children.length,0);
assert.equal(review.browsing(),true);
review.resizePreview();
reviewWindow.innerWidth=420;review.resizePreview();
assert.equal(instance.getCenter().join(','),'73.01,23.01');
assert.equal(reviewPin.style.left,'50%');
assert.equal(reviewPin.style.top,'50%');
assert.equal(marker,undefined);
assert.equal(review.selection({x:.5,y:.5,locked:false}),null);
review.resetPreview();
assert.equal(instance.getCenter().join(','),'73,23');
assert.equal(instance.getZoom(),17);
review.camera({center:[74,24],zoom:17,bearing:0,x:.5,y:.5,preview:true,interactive:true});
review.features({markers:[[74,24]],lines:[]});
assert.equal(instance.getCenter().join(','),'74,24');
assert.equal(reviewPin.style.left,'50%');
assert.equal(reviewPin.style.top,'50%');
assert.equal(marker,undefined);
assert.equal(instance.getSource('vts-data').data.features.length,0);
assert.equal(review.selection({x:.5,y:.5,locked:false}),null);
console.log('Review stationary screen pin, browsing, labels, recenter and address-switch contracts passed (mock renderer)');

// Saved address editor: map movement changes the coordinate under a fixed
// screen-space pin. The preview geographic marker must never be used here.
const editWindow={innerWidth:400,innerHeight:800}, fixedPin={style:{},hidden:true};
vm.runInNewContext(fs.readFileSync('patches/src/main/resources/blinkit/osm/map.js','utf8'),{window:editWindow,document:{getElementById:id=>id==='selection-pin'?fixedPin:null},maplibregl:{Map:MockMap,Marker:MockMarker}});
const editor=editWindow.vtsMap;
editor.camera({center:[73,23],zoom:17,bearing:0,x:.5,y:.5,preview:false,fixedSelection:true,interactive:false,serial:10});
assert.equal(instance.options.interactive,true);
editor.selection({x:.5,y:.5,locked:true});
editor.features({markers:[[73,23]],lines:[]});
instance.callbacks.load();
instance.callbacks.sourcedata({sourceId:'openmaptiles',tile:{state:'loaded'}});
instance.callbacks.idle();
assert.equal(fixedPin.hidden,false);
assert.equal(fixedPin.style.left,'50%');
assert.equal(fixedPin.style.top,'50%');
assert.equal(instance.getSource('vts-data').data.features.length,0);
let selected=editor.selection({x:.5,y:.5,locked:false});
assert.equal(selected.lat,23);
instance.center=[73.01,23.02];
instance.callbacks.moveend();
selected=editor.selection({x:.5,y:.5,locked:false});
assert.equal(selected.lat,23.02);
assert.ok(Math.abs(selected.lon-73.01)<1e-8);
assert.equal(fixedPin.style.left,'50%');
assert.equal(fixedPin.style.top,'50%');
console.log('Saved-address fixed screen pin and independent coordinate selection passed');

// Only a typed native rider receives a bike. Route and destination stay
// unchanged; automatic tracking is driven by new native camera targets.
const trackWindow={innerWidth:400,innerHeight:800};
const element=()=>({children:[],style:{},appendChild(e){this.children.push(e);},setAttribute(){},addEventListener(){}});
vm.runInNewContext(fs.readFileSync('patches/src/main/resources/blinkit/osm/map.js','utf8'),{window:trackWindow,document:{getElementById:()=>null,createElement:element},maplibregl:{Map:MockMap,Marker:MockMarker}});
const track=trackWindow.vtsMap;
const tc={center:[73,23],zoom:15,bearing:0,x:.5,y:.5,tracking:true,follow:true};
track.camera(tc);
instance.callbacks.load();
const route=[[73,23],[73.01,23.02]];
track.features({markers:[[73.01,23.02]],lines:[route],rider:[73,23]});
assert.equal(marker.point.join(','),'73,23');
assert.equal(marker.options.draggable,false);
assert.equal(marker.options.element.children[1].src,'rider.png');
assert.equal(instance.getSource('vts-data').data.features.length,2);
track.camera({...tc,center:[73.001,23.002]});
assert.equal(instance.easeCount,1);
track.features({markers:[[73.01,23.02]],lines:[route],rider:[73.002,23.004]});
assert.equal(marker.point.join(','),'73.002,23.004');
track.camera({...tc,center:[73.001,23.002]});
assert.equal(instance.easeCount,1);
track.camera({...tc,center:[73.005,23.006],follow:false});
assert.equal(instance.easeCount,1);
assert.equal(instance.getCenter().join(','),'73.001,23.002');
const firstRider=marker;
track.features({markers:[[73.01,23.02]],lines:[route],riders:[[73.002,23.004],[73.003,23.005]]});
const secondRider=marker;
assert.notEqual(firstRider,secondRider);
assert.equal(firstRider.point.join(','),'73.002,23.004');
assert.equal(secondRider.point.join(','),'73.003,23.005');
assert.equal(instance.getSource('vts-data').data.features.length,2);
track.features({markers:[[73.01,23.02]],lines:[route],riders:[[73.002,23.004],[0,0]]});
assert.equal(secondRider.map,null);
assert.equal(firstRider.map,instance);
track.features({markers:[[73.01,23.02]],lines:[route]});
assert.equal(firstRider.map,null);
assert.equal(track.selection({x:.5,y:.5,locked:false}),null);
console.log('Typed rider artwork, route preservation, automatic tracking and recenter policy checks passed (mock renderer)');

// Deterministic RAF clock: actual locations only, no extrapolation or
// restarting a duplicate sample. User camera survives native tracking updates.
let time=0, id=0, frames=new Map();
const animatedWindow={innerWidth:400,innerHeight:800,performance:{now:()=>time},
 requestAnimationFrame(fn){const handle=++id;frames.set(handle,fn);return handle;},
 cancelAnimationFrame(handle){frames.delete(handle);}};
const resetControl={hidden:true,addEventListener(){}};
function advance(t){time=t;const batch=[...frames.values()];frames.clear();for(const cb of batch)cb(time);}
vm.runInNewContext(fs.readFileSync('patches/src/main/resources/blinkit/osm/map.js','utf8'),{window:animatedWindow,document:{getElementById:key=>key==='tracking-reset'?resetControl:null,createElement:element},maplibregl:{Map:MockMap,Marker:MockMarker}});
const animated=animatedWindow.vtsMap;
animated.camera({...tc,interactive:true});
assert.equal(instance.options.interactive,true);
instance.callbacks.load();
animated.features({markers:[],lines:[],riders:[[73,23]]});
const movingMarker=marker;
time=1000;
animated.features({markers:[],lines:[],riders:[[73.01,23.01]]});
assert.equal(movingMarker.point.join(','),'73,23');
advance(1400);
assert.ok(Math.abs(movingMarker.point[0]-73.005)<1e-8);
animated.features({markers:[],lines:[],riders:[[73.01,23.01]]});
assert.equal(frames.size,1);
advance(1800);
assert.equal(movingMarker.point.join(','),'73.01,23.01');
assert.equal(frames.size,0);
instance.callbacks.dragstart({originalEvent:{type:'touchmove'}});
instance.center=[73.1,23.1];instance.zoom=17;
assert.equal(resetControl.hidden,false);
animated.camera({...tc,interactive:true,center:[73.02,23.02]});
assert.equal(instance.center.join(','),'73.1,23.1');
assert.equal(instance.zoom,17);
animated.resetTracking();
assert.equal(instance.center.join(','),'73.02,23.02');
assert.equal(resetControl.hidden,true);
time=2000;animated.features({markers:[],lines:[],riders:[[73.03,23.03]]});
assert.equal(frames.size,1);
animated.features({markers:[],lines:[],riders:[]});
assert.equal(frames.size,0);
assert.equal(movingMarker.map,null);
console.log('Rider interpolation, duplicate/cancel handling, manual viewport and tracking recenter passed');
