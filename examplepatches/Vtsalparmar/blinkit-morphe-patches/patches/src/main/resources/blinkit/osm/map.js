/* Locally bundled MapLibre renderer. No native bridge exposed to JavaScript. */
(function () {
    'use strict';
    let map = null, data = {markers:[],lines:[]}, hasTiles = false, fatal = false;
    let tapZoom=0;
    let independent=false, serial=-1, revision=0, lastLayout='', layoutOnly=false, preview=false, fixedSelection=false;
    let reviewHome=null, reviewSize='', lastBrowse=0, labelCount=-1, assetErrors=0, sourceCounts={roads:0,places:0,pois:0,house:0,other:0}, styleErrors=0, fallbackCount=0;
    function placeSelectionPin(c){
        const pin=document.getElementById('selection-pin');
        if(!pin)return;
        pin.hidden=!fixedSelection;
        if(fixedSelection){pin.style.left=(c.x*100)+'%';pin.style.top=(c.y*100)+'%';}
    }
    let riderMarkers=[], trackingCamera=null, tracking=false, trackingManual=false, trackingSize='';
    const clock=()=>window.performance?.now?.()??Date.now();
    function stopRider(r){if(r.frame!=null)window.cancelAnimationFrame?.(r.frame);r.frame=null;}
    function riderPosition(r,point){
        r.current=point.slice();r.marker.setLngLat(point);
    }
    function animateRider(r,point){
        if(r.target[0]===point[0]&&r.target[1]===point[1])return;
        stopRider(r);
        const now=clock(),duration=Math.max(350,Math.min(1400,(now-r.sample)*.8));
        r.sample=now;r.target=point.slice();
        if(!window.requestAnimationFrame||window.matchMedia?.('(prefers-reduced-motion: reduce)').matches){
            riderPosition(r,point);return;
        }
        const from=r.current.slice(),dx=((point[0]-from[0]+540)%360)-180;
        function step(time){
            const t=Math.max(0,Math.min(1,(time-now)/duration)),e=t*t*(3-2*t);
            riderPosition(r,t===1?point:[((from[0]+dx*e+540)%360)-180,from[1]+(point[1]-from[1])*e]);
            r.frame=t<1?window.requestAnimationFrame(step):null;
        }
        r.frame=window.requestAnimationFrame(step);
    }
    function showTrackingReset(){
        const b=document.getElementById('tracking-reset');if(b)b.hidden=!tracking||!trackingManual;
    }
    function browseTracking(e){
        if(tracking&&e?.originalEvent){trackingManual=true;showTrackingReset();}
    }
    function resetTracking(){
        if(!tracking||!map||!trackingCamera)return;
        trackingManual=false;showTrackingReset();
        map.jumpTo(trackingCamera);
    }
    function validRider(point){
        return Array.isArray(point)&&point.length===2&&point.every(Number.isFinite)&&
            Math.abs(point[0])<=180&&Math.abs(point[1])<=85.05112878&&!(point[0]===0&&point[1]===0);
    }
    function updateRider(){
        const points=!map||preview||independent?[]:(Array.isArray(data.riders)?data.riders:[data.rider]).filter(validRider);
        while(riderMarkers.length>points.length){const r=riderMarkers.pop();stopRider(r);r.marker.remove();}
        for(let i=0;i<points.length;i++){
            if(!riderMarkers[i]){
                const el=document.createElement('div');
                el.className='tracking-rider';
                const fallback=document.createElement('span');
                fallback.textContent='🛵';fallback.setAttribute('aria-hidden','true');
                const img=document.createElement('img');
                img.alt='';img.addEventListener('load',()=>{fallback.hidden=true;});
                img.addEventListener('error',()=>{img.hidden=true;fallback.hidden=false;});
                img.src='rider.png';el.appendChild(fallback);el.appendChild(img);
                const marker=new maplibregl.Marker({element:el,anchor:'center',draggable:false});
                marker.setLngLat(points[i]).addTo(map);
                riderMarkers[i]={marker,current:points[i].slice(),target:points[i].slice(),sample:clock(),frame:null};
            }else animateRider(riderMarkers[i],points[i]);
        }
    }
    function applyFeatures() {
        updateRider();
        if (!map || !map.getSource('vts-data')) return;
        const features = [];
        for (const line of data.lines) if (Array.isArray(line) && line.length >= 2) {
            features.push({type:'Feature',properties:{kind:'route'},geometry:{type:'LineString',coordinates:line}});
        }
        for (const point of (preview||fixedSelection)?[]:data.markers) if (Array.isArray(point) && point.length === 2) {
            features.push({type:'Feature',properties:{kind:'marker'},geometry:{type:'Point',coordinates:point}});
        }
        map.getSource('vts-data').setData({type:'FeatureCollection',features});
    }
    function padding(c) {
        const x=(c.x-.5)*window.innerWidth*2, y=(c.y-.5)*window.innerHeight*2;
        return {left:Math.max(0,x),right:Math.max(0,-x),top:Math.max(0,y),bottom:Math.max(0,-y)};
    }
    function placeAttribution(c) {
        const a=document.getElementById('attribution');
        if(!a)return;
        a.style.top=preview?'4px':'auto';
        a.style.bottom=preview?'auto':(padding(c).bottom+4)+'px';
    }
    // Empty strings occur in optional language fields. coalesce alone
    // does not skip them; prefer actual non-empty source names.
    const nameKeys=['name:en','name_en','name:latin','name','name:nonlatin','name_int'];
    const categories={school:'School',college:'College',university:'University',hospital:'Hospital',clinic:'Clinic',pharmacy:'Pharmacy',supermarket:'Supermarket',convenience:'Convenience store',restaurant:'Restaurant',cafe:'Cafe',fast_food:'Food outlet',fuel:'Fuel station',bank:'Bank',atm:'ATM',bus_stop:'Bus stop',railway_station:'Railway station',station:'Station',place_of_worship:'Place of worship',police:'Police station',post_office:'Post office',park:'Park',playground:'Playground',toilets:'Toilets',shop:'Shop',marketplace:'Market'};
    function nonempty(keys){
        const expr=['case'];
        for(const key of keys){
            const value=['to-string',['coalesce',['get',key],'']];
            expr.push(['!=',value,''],value);
        }
        expr.push('');return expr;
    }
    function categoryExpr(){
        const expr=['match',['coalesce',['get','subclass'],'']];
        for(const [key,value] of Object.entries(categories))expr.push(key,value);
        const fallback=['match',['coalesce',['get','class'],'']];
        for(const [key,value] of Object.entries(categories))fallback.push(key,value);
        fallback.push('');expr.push(fallback);return expr;
    }
    function actualName(p,keys=nameKeys){
        for(const k of keys){const v=p?.[k];if((typeof v==='string'||typeof v==='number')&&String(v).trim())return String(v).trim();}
        return '';
    }
    function poiText(p){return actualName(p)||(Object.hasOwn(categories,p?.subclass)?categories[p.subclass]:'')||(Object.hasOwn(categories,p?.class)?categories[p.class]:'');}
    function reviewLabels(){
        if(!(preview||independent)||!map.getSource('openmaptiles'))return;
        const style=map.getStyle();
        const named=nonempty(nameKeys);
        const poi=['case',['!=',named,''],named,categoryExpr()];
        const fontLayer=style.layers.find(l=>l.type==='symbol'&&Array.isArray(l.layout?.['text-font'])&&l.layout['text-font'].every(x=>typeof x==='string'));
        const font=fontLayer?fontLayer.layout['text-font']:['Noto Sans Regular'];
        for(const l of style.layers){
            if(l.type==='symbol'&&l.layout?.['text-field']&&l.layout?.['icon-image']){
                try{map.setLayoutProperty(l.id,'icon-optional',true);}catch(e){styleErrors++;}
            }
        }
        for(const item of [
            {id:'vts-review-roads',layer:'transportation_name',min:12,placement:'line',color:'#44403b',size:12,text:nonempty([...nameKeys,'ref'])},
            {id:'vts-review-places',layer:'place',min:10,placement:'point',color:'#36332f',size:13,text:named},
            {id:'vts-review-pois',layer:'poi',min:14,placement:'point',color:'#275d4d',size:12,text:poi},
            {id:'vts-review-houses',layer:'housenumber',min:17,placement:'point',color:'#60564f',size:10,text:nonempty(['housenumber'])},
            {id:'vts-review-water',layer:'water_name',min:13,placement:'point',color:'#376da4',size:12,text:named},
            {id:'vts-review-parks',layer:'park',min:13,placement:'point',color:'#3b6740',size:12,text:named}
        ]){
            try{
                if(!map.getLayer(item.id))map.addLayer({id:item.id,type:'symbol',source:'openmaptiles','source-layer':item.layer,minzoom:item.min,
                    filter:['!=',item.text,''],
                    layout:{'symbol-placement':item.placement,'text-field':item.text,'text-font':font,'text-size':item.size,'text-padding':1,'text-max-width':10},
                    paint:{'text-color':item.color,'text-halo-color':'#ffffff','text-halo-width':1.3}});
            }catch(e){styleErrors++;}
        }
    }
    // Inspect already loaded tiles locally. Counts include tile duplicates and
    // may include off-screen features; they distinguish source data from style.
    // No new network requests, place names or coordinates in diagnostics.
    function sourceFeatures(layer){
        try{return map.querySourceFeatures('openmaptiles',{sourceLayer:layer})||[];}catch(e){return [];}
    }
    function clearFallback(){
        const root=document.getElementById('review-label-fallback');
        if(root&&root.replaceChildren)root.replaceChildren();
        fallbackCount=0;
    }
    function inspectReviewData(){
        clearFallback();
        if(labelCount>4||map.getZoom()<13)return;
        const roads=sourceFeatures('transportation_name'), places=sourceFeatures('place'), pois=sourceFeatures('poi'), houses=sourceFeatures('housenumber');
        const water=sourceFeatures('water_name'), parks=sourceFeatures('park');
        sourceCounts={
            roads:roads.filter(f=>actualName(f.properties,[...nameKeys,'ref'])).length,
            places:places.filter(f=>actualName(f.properties)).length,
            pois:pois.filter(f=>poiText(f.properties)).length,
            house:houses.filter(f=>actualName(f.properties,['housenumber'])).length,
            other:[...water,...parks].filter(f=>actualName(f.properties)).length
        };
        const root=document.getElementById('review-label-fallback');
        if(!root||!root.appendChild||!document.createElement||!map.project)return;
        // If the style/glyph placement is sparse, show a few real point
        // features using local system fonts. Avoid overlap and the pin area.
        const occupied=[],seen=new Set();
        const w=window.innerWidth,h=window.innerHeight;
        let pin=null;
        try{if(fixedSelection)pin={x:w/2,y:h/2};else if(data.markers.length)pin=map.project(data.markers[0]);}catch(e){}
        const points=[...places.map(f=>[f,actualName(f.properties)]),...pois.map(f=>[f,poiText(f.properties)])];
        for(const [f,name] of points){
            if(fallbackCount>=12)break;
            if(!name||f.geometry?.type!=='Point')continue;
            let p;try{p=map.project(f.geometry.coordinates);}catch(e){continue;}
            if(!Number.isFinite(p.x)||!Number.isFinite(p.y)||p.x<65||p.x>w-85||p.y<44||p.y>h-30||(pin&&Math.abs(pin.x-p.x)<70&&Math.abs(pin.y-p.y)<50))continue;
            const key=name+'|'+Math.round(p.x/16)+'|'+Math.round(p.y/16);
            if(seen.has(key)||occupied.some(q=>Math.abs(q.x-p.x)<100&&Math.abs(q.y-p.y)<32))continue;
            const el=document.createElement('span');el.textContent=name.slice(0,64);
            el.style.left=p.x+'px';el.style.top=p.y+'px';
            root.appendChild(el);seen.add(key);occupied.push(p);fallbackCount++;
        }
    }
    function resetPreview(){
        if(!preview||!map||!reviewHome)return;
        map.jumpTo({center:reviewHome.center,zoom:reviewHome.zoom,bearing:0,pitch:0});
    }
    function resizePreview(){
        if(!preview||!map)return;
        const size=window.innerWidth+'/'+window.innerHeight;
        if(size!==reviewSize){reviewSize=size;map.resize();}
    }
    function camera(c) {
        if (fatal || !Array.isArray(c.center) || !Number.isFinite(c.zoom)) return;
        preview=c.preview===true;
        // Review and selection both use a screen-space overlay, never a map marker.
        fixedSelection=preview||(c.fixedSelection===true&&Number.isInteger(c.serial));
        placeSelectionPin(c);
        placeAttribution(c);
        const options={center:c.center,zoom:Math.max(0,Math.min(24,c.zoom)),bearing:c.bearing,pitch:0,padding:padding(c)};
        if(preview)reviewHome={center:c.center.slice(),zoom:options.zoom};
        const controls=document.getElementById('review-controls');
        if(controls)controls.hidden=!preview;
        const notice=document.getElementById('review-browse-note');
        if(notice)notice.hidden=!preview;
        independent = Number.isInteger(c.serial);
        if (independent) { if(serial!==c.serial)tapZoom=0; serial=c.serial; }
        const wasTracking=tracking;
        tracking=c.tracking===true&&!independent&&!preview;
        if(!tracking){trackingManual=false;trackingCamera=null;}
        showTrackingReset();
        if (!map) {
            try {
                map=new maplibregl.Map(Object.assign({
                    container:'map',style:'https://tiles.openfreemap.org/styles/liberty',
                    interactive:(independent && !preview && c.fixedSelection===true) || ((independent || preview || tracking) && c.interactive),attributionControl:false,renderWorldCopies:false,
                    dragRotate:false,pitchWithRotate:false,touchPitch:false,
                    maxZoom:24,fadeDuration:0
                },options));
                if(!preview&&!independent){
                    map.on('movestart',browseTracking);
                    map.on('dragstart',browseTracking);
                    map.on('zoomstart',browseTracking);
                }
                if(tracking)map.touchZoomRotate.disableRotation();
                if(preview){
                    map.touchZoomRotate.disableRotation();
                    map.on('movestart',function(){lastBrowse=Date.now();clearFallback();});
                    map.on('moveend',function(){lastBrowse=Date.now();});
                }
                if (independent) {
                    map.on('movestart',clearFallback);
                    // MapLibre 5.24.1 TapZoomHandler animates around the tap.
                    // Programmatic zoom, resize and pinch must not arm a tap.
                    map.on('zoomstart',function(e){
                        const event=e.originalEvent;
                        if(!layoutOnly && event?.type==='touchend' &&
                            event.changedTouches?.length===1 && !event.touches?.length)tapZoom++;
                    });
                    map.touchZoomRotate.disableRotation();
                    map.on('moveend',function(){if(!layoutOnly)revision++;});
                }
                map.on('load',function(){
                    map.addSource('vts-data',{type:'geojson',data:{type:'FeatureCollection',features:[]}});
                    map.addLayer({id:'vts-route',type:'line',source:'vts-data',filter:['==',['geometry-type'],'LineString'],layout:{'line-cap':'round','line-join':'round'},paint:{'line-color':'#278548','line-width':4}});
                    map.addLayer({id:'vts-marker',type:'circle',source:'vts-data',filter:['==',['geometry-type'],'Point'],paint:{'circle-radius':7,'circle-color':'#258449','circle-stroke-width':2,'circle-stroke-color':'#ffffff'}});
                    reviewLabels();
                    applyFeatures();
                });
                // MapLibre counts errored tiles as finished. Only an actual
                // basemap tile can make a fresh renderer visible.
                map.on('sourcedata',function(e){
                    if(e.sourceId==='openmaptiles' && e.tile?.state==='loaded' && !e.tile.aborted)hasTiles=true;
                });
                map.on('idle',function(){
                    if(preview||independent)try{
                        const ids=map.getStyle().layers.filter(l=>l.type==='symbol'&&l.layout?.['text-field']).map(l=>l.id);
                        labelCount=ids.length?map.queryRenderedFeatures({layers:ids}).length:0;
                        inspectReviewData();
                    }catch(e){}
                });
                map.on('error',function(){if(preview||independent)assetErrors=Math.min(999,assetErrors+1);});
                map.on('webglcontextlost',function(){fatal=true;hasTiles=false;});
            } catch(e) { fatal=true; }
        } else {
            try {
                if(tracking!==wasTracking&&!preview&&!independent){
                    for(const h of [map.dragPan,map.touchZoomRotate,map.doubleClickZoom,map.scrollZoom])if(h){if(tracking)h.enable();else h.disable();}
                    if(tracking)map.touchZoomRotate.disableRotation();
                }
                const size=window.innerWidth+'/'+window.innerHeight;
                if(!tracking||size!==trackingSize){map.resize();trackingSize=size;}
                if(tracking){
                    const previous=trackingCamera;
                    const same=previous&&Math.abs(previous.center[0]-options.center[0])<1e-7&&
                        Math.abs(previous.center[1]-options.center[1])<1e-7&&Math.abs(previous.zoom-options.zoom)<.005;
                    if(c.follow!==false&&!trackingManual&&!same){
                        // Only fresh native tracking bounds may move the camera.
                        if(previous&&typeof map.easeTo==='function')map.easeTo({...options,duration:450});
                        else map.jumpTo(options);
                    }
                }else map.jumpTo(options);
            } catch(e) { fatal=true; }
        }
        if(tracking){trackingCamera=options;trackingSize=window.innerWidth+'/'+window.innerHeight;}
    }
    function selection(c) {
        if(fatal) return {fatal:true};
        if (!independent || !map) return null;
        placeSelectionPin(c);
        const key=[c.x,c.y,window.innerWidth,window.innerHeight,c.locked].join('/');
        if(key!==lastLayout) {
            placeAttribution(c);
            layoutOnly=true;
            try {
            map.resize();
            // Preserve the coordinate under the existing native pin when the
            // sheet changes size; never recenter on the old Google camera.
            map.jumpTo({center:map.getCenter(),padding:padding(c)});
            if(c.locked) {map.dragPan.disable();map.touchZoomRotate.disable();map.doubleClickZoom.disable();}
            else {map.dragPan.enable();map.touchZoomRotate.enable();map.touchZoomRotate.disableRotation();map.doubleClickZoom.enable();}
            lastLayout=key;
            } finally { layoutOnly=false; }
        }
        const point=map.unproject([window.innerWidth*c.x,window.innerHeight*c.y]);
        return {serial:serial,revision:revision,tapZoom:tapZoom,lat:point.lat,lon:((point.lng+180)%360+360)%360-180,zoom:map.getZoom(),
            moving:map.isMoving(),ready:ready(),settled:settled()};
    }
    // A transient tile request must not hide an already painted map.
    function ready(){return !!(map && hasTiles && !fatal);}
    function settled(){return ready() && map.isStyleLoaded() && map.areTilesLoaded();}
    const trackingReset=document.getElementById('tracking-reset');
    if(trackingReset&&trackingReset.addEventListener)trackingReset.addEventListener('click',resetTracking);
    const reset=document.getElementById('review-reset');
    if(reset&&reset.addEventListener)reset.addEventListener('click',resetPreview);
    const plus=document.getElementById('review-plus'),minus=document.getElementById('review-minus');
    if(plus&&plus.addEventListener)plus.addEventListener('click',()=>{if(preview&&map)map.zoomIn();});
    if(minus&&minus.addEventListener)minus.addEventListener('click',()=>{if(preview&&map)map.zoomOut();});
    window.vtsMap = {
        camera:camera,
        features:function(f){data=f;applyFeatures();},
        ready:ready, settled:settled, selection:selection, failed:function(){return fatal;},
        resetTracking:resetTracking, resizePreview:resizePreview, reviewStats:function(){return {labels:labelCount,errors:assetErrors,styleErrors:styleErrors,source:sourceCounts,fallback:fallbackCount};}, browsing:function(){return !!(preview&&map&&(map.isMoving()||Date.now()-lastBrowse<8000));}, resetPreview:resetPreview
    };
})();
