const assert=require('node:assert/strict');
const fs=require('node:fs'),vm=require('node:vm'),path=require('node:path');
const assets=path.resolve(process.argv[2]||'patches/src/main/resources/blinkit/osm');
const ml=require(path.join(assets,'maplibre-gl.js'));
// Real pinned MapLibre coordinate conversion; entirely synthetic locations.
let maxError=0;
for(let i=0;i<1000;i++){
    const lat=-80+160*(i+.123456789)/1000;
    const lon=-179.9+359.8*((i*617)%1000+.123456789)/1000;
    const roundTrip=ml.MercatorCoordinate.fromLngLat([lon,lat]).toLngLat();
    const error=Math.max(Math.abs(roundTrip.lat-lat),Math.abs(roundTrip.lng-lon));
    maxError=Math.max(maxError,error);
    assert.ok(error<1e-7);
}
// Exercise the bundled adapter with a mock map container that uses real
// MapLibre Mercator math. This is not a WebGL/device or server test.
let map;
const win={innerWidth:400,innerHeight:800},pin={style:{}};
class MockMap{
    constructor(c){
        this.c=c;this.handlers={};
        this.touchZoomRotate=this.dragPan=this.doubleClickZoom={enable(){},disable(){},disableRotation(){}};
        map=this;
    }
    on(k,f){this.handlers[k]=f;}
    resize(){}
    getCenter(){return this.c.center;}
    getZoom(){return this.c.zoom;}
    jumpTo(c){Object.assign(this.c,c);}
    isMoving(){return false;}
    isStyleLoaded(){return true;}
    areTilesLoaded(){return true;}
    unproject(p){
        const a=ml.MercatorCoordinate.fromLngLat(this.c.center);
        const pad=this.c.padding||{left:0,right:0,top:0,bottom:0};
        const x=(win.innerWidth+pad.left-pad.right)/2,y=(win.innerHeight+pad.top-pad.bottom)/2;
        const scale=512*2**this.c.zoom;
        this.lastPoint=p;
        return new ml.MercatorCoordinate(a.x+(p[0]-x)/scale,a.y+(p[1]-y)/scale,0).toLngLat();
    }
}
vm.runInNewContext(fs.readFileSync(path.join(assets,'map.js'),'utf8'),{
    window:win,document:{getElementById:id=>id==='selection-pin'?pin:null},maplibregl:{Map:MockMap}
});
const api=win.vtsMap;
for(const [i,lat,lon,x,y] of [[1,22.123456789,73.987654321,.5,.5],[2,-33.123456789,151.987654321,.4,.6],[3,37.123456789,-122.987654321,.5,.4]]){
    api.camera({center:[lon,lat],zoom:17,bearing:0,x,y,serial:i,interactive:true,fixedSelection:true});
    const s=api.selection({x,y,locked:false});
    assert.ok(Math.abs(s.lat-lat)<1e-7);
    assert.ok(Math.abs(s.lon-lon)<1e-7);
    assert.equal(map.lastPoint[0],x*win.innerWidth);
    assert.equal(map.lastPoint[1],y*win.innerHeight);
    assert.equal(pin.style.left,(x*100)+'%');
    assert.equal(pin.style.top,(y*100)+'%');
    const moved=[lon+.000312345,lat-.000456789];
    map.c.center=moved;
    const m=api.selection({x,y,locked:false});
    assert.ok(Math.abs(m.lat-moved[1])<1e-7);
    assert.ok(Math.abs(m.lon-moved[0])<1e-7);
    win.innerWidth+=40;win.innerHeight-=20;
    const resized=api.selection({x,y,locked:false});
    assert.ok(Math.abs(resized.lat-m.lat)<1e-7);
    assert.ok(Math.abs(resized.lon-m.lon)<1e-7);
}
console.log('MapLibre '+ml.getVersion()+': 1000 Mercator round trips and 3 mock pin/pan/resize checks passed; max angular error '+maxError);
