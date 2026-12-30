/*
 * Aevryn 0.3.1 original vector-style transit markers, rendered into small canvas images.
 * No external icon/font requests and no copied app artwork. A bounded image cache
 * is reset for each map style. Return an empty icon id to keep the circle fallback.
 */
(function(root,factory){
  if (typeof module === 'object' && module.exports) module.exports=factory;
  else root.aevrynMarkerIcons=factory(()=>document.createElement('canvas'));
})(typeof window !== 'undefined' ? window : this,function(createCanvas){
  'use strict';
  const PIXELS=2, MAX_ICONS=384;
  const keys=new Set();
  const hex=v=>typeof v==='string' && /^#[a-fA-F0-9]{6}$/.test(v);
  function typeFor(value) {
    const t=String(value||'').toLowerCase().replace(/[\s_-]+/g,'');
    if(['bus','coach','minibus','autobus'].includes(t))return 'bus';
    if(['trolley','trolleybus','troleibusas'].includes(t))return 'trolley';
    if(['tram','streetcar','lightrail'].includes(t))return 'tram';
    if(['train','rail','railway','subway','metro'].includes(t))return 'rail';
    if(['ferry','boat','ship'].includes(t))return 'ferry';
    return 'transit';  // Do not infer a transport type from a route number.
  }
  function spec(p){
    if (!p || (p.markerType!=='vehicle'&&p.markerType!=='stop'))return null;
    const vehicle=p.markerType==='vehicle', selected=!!p.selected;
    const label=String(p.label||'');
    if(label.length>10||/[\x00-\x1f\x7f]/.test(label))return null;
    if(!vehicle && (p.isCity||['city','country'].includes(String(p.markerKind))))return null;
    const kind=vehicle?typeFor(p.transportType):(p.cluster?'cluster':'stop');
    // Keep an unknown non-numeric cluster label in the existing marker instead.
    if(kind==='cluster'&&!/^[0-9]{1,6}$/.test(label))return null;
    const color=(hex(p.color)?p.color:vehicle?'#267db5':'#e73b81').toLowerCase();
    const labelToDraw=vehicle||kind==='cluster'?label:'';
    const id='aevryn-v031-'+kind+'-'+color.slice(1)+'-'+(selected?1:0)+'-'+encodeURIComponent(labelToDraw);
    return {id,kind,color,selected,label:labelToDraw,vehicle};
  }
  function rounded(ctx,x,y,w,h,r){
    r=Math.min(r,w/2,h/2);
    ctx.beginPath();ctx.moveTo(x+r,y);ctx.lineTo(x+w-r,y);ctx.quadraticCurveTo(x+w,y,x+w,y+r);
    ctx.lineTo(x+w,y+h-r);ctx.quadraticCurveTo(x+w,y+h,x+w-r,y+h);ctx.lineTo(x+r,y+h);
    ctx.quadraticCurveTo(x,y+h,x,y+h-r);ctx.lineTo(x,y+r);ctx.quadraticCurveTo(x,y,x+r,y);ctx.closePath();
  }
  function circle(ctx,x,y,r){ctx.beginPath();ctx.arc(x,y,r,0,Math.PI*2);ctx.fill();}
  function line(ctx,pts){ctx.beginPath();ctx.moveTo(...pts[0]);for(const p of pts.slice(1))ctx.lineTo(...p);ctx.stroke();}
  function foreground(hexColor){
    const c=[1,3,5].map(i=>parseInt(hexColor.slice(i,i+2),16)/255).map(v=>v<=.04045?v/12.92:((v+.055)/1.055)**2.4);
    return c[0]*.2126+c[1]*.7152+c[2]*.0722>.35?'#10252f':'#ffffff';
  }
  // Coordinates use a 16x16 design grid in CSS pixels.
  function glyph(ctx,kind,x,y,fg,bg){
    ctx.save();ctx.translate(x,y);ctx.fillStyle=fg;ctx.strokeStyle=fg;ctx.lineWidth=1.5;ctx.lineCap='round';ctx.lineJoin='round';
    if(kind==='stop'){
      // Bus-stop sign and pole, visibly different from a moving vehicle.
      rounded(ctx,3,1,10,7,1.3);ctx.fill();
      ctx.fillStyle=bg;ctx.fillRect(5,3,6,2.2);ctx.fillStyle=fg;
      line(ctx,[[8,8],[8,14]]);line(ctx,[[5.5,14],[10.5,14]]);
    }else if(kind==='ferry'){
      ctx.fillRect(5,4,6,4);ctx.fillRect(7,2,2,2);
      ctx.beginPath();ctx.moveTo(1,8);ctx.lineTo(15,8);ctx.lineTo(12,13);ctx.lineTo(4,13);ctx.closePath();ctx.fill();
      line(ctx,[[1,15],[4,14],[8,15],[12,14],[15,15]]);
    }else{
      const rail=kind==='rail'||kind==='tram';
      const trolley=kind==='trolley';
      const top=trolley||kind==='tram'?3:1.5;
      if(trolley){line(ctx,[[5,3],[8,0.8]]);line(ctx,[[10,3],[13,0.8]]);}
      if(kind==='tram'){line(ctx,[[5,3],[8,.5],[12,3]]);}
      rounded(ctx,2,top,12,11,2.4);ctx.fill();
      ctx.fillStyle=bg;rounded(ctx,4,top+2,8,4,1);ctx.fill();
      circle(ctx,5,top+8.5,.9);circle(ctx,11,top+8.5,.9);
      ctx.fillStyle=fg;
      if(rail){line(ctx,[[5,14],[3,15.5]]);line(ctx,[[11,14],[13,15.5]]);}
      else{rounded(ctx,3,top+10,2.6,2.7,.7);ctx.fill();rounded(ctx,10.4,top+10,2.6,2.7,.7);ctx.fill();}
    }
    ctx.restore();
  }
  function picture(s){
    const canvas=createCanvas();
    const probe=canvas.getContext('2d');if(!probe)throw new Error('Canvas 2D unavailable');
    const font='700 12px sans-serif';probe.font=font;
    const labelWidth=s.label?Math.ceil(probe.measureText(s.label).width):0;
    const width=s.vehicle?(s.label?Math.max(43,Math.min(96,labelWidth+29)):27):s.kind==='cluster'?Math.max(25,labelWidth+12):s.selected?27:21;
    const height=s.vehicle?26:s.kind==='cluster'?25:s.selected?27:21;
    canvas.width=width*PIXELS;canvas.height=height*PIXELS;
    const ctx=canvas.getContext('2d');if(!ctx)throw new Error('Canvas 2D unavailable');
    ctx.scale(PIXELS,PIXELS);
    const fg=foreground(s.color);
    // Outer charcoal rim keeps the original marker legible against light and dark tiles.
    rounded(ctx,1,1,width-2,height-2,s.vehicle?7:5);ctx.fillStyle='#19252b';ctx.fill();
    rounded(ctx,2,2,width-4,height-4,s.vehicle?6:4);ctx.fillStyle=s.color;ctx.fill();
    ctx.strokeStyle=s.selected?'#ffe08a':'#ffffff';ctx.lineWidth=s.selected?2.5:1.4;ctx.stroke();
    if(s.kind==='cluster'){
      ctx.fillStyle=fg;ctx.font=font;ctx.textAlign='center';ctx.textBaseline='middle';
      ctx.fillText(s.label,width/2,height/2+.5,Math.max(1,width-8));
    }else{
      const gx=s.vehicle&&s.label?5:(width-16)/2;
      glyph(ctx,s.kind,gx,(height-16)/2,fg,s.color);
      if(s.vehicle&&s.label){
        ctx.strokeStyle=fg;ctx.globalAlpha=.45;ctx.lineWidth=.8;line(ctx,[[23,6],[23,height-6]]);ctx.globalAlpha=1;
        ctx.fillStyle=fg;ctx.font=font;ctx.textAlign='center';ctx.textBaseline='middle';
        ctx.fillText(s.label,(23+width-3)/2,height/2+.5,Math.max(1,width-27));
      }
    }
    return {image:ctx.getImageData(0,0,canvas.width,canvas.height),canvas,width,height};
  }
  function prepare(map,features){
    for(const f of features){
      const p=f.properties;p.icon='';
      try{
        const s=spec(p);if(!s)continue;
        if(!map.hasImage(s.id)){
          if(keys.size>=MAX_ICONS)continue;
          const rendered=picture(s);
          map.addImage(s.id,rendered.image,{pixelRatio:PIXELS});
          if(!map.hasImage(s.id))continue;
        }
        keys.add(s.id);p.icon=s.id;
      }catch(_){ /* Safe fallback to the original circle and route label. */ }
    }
  }
  return {prepare,reset:()=>keys.clear(),spec,picture,typeFor,MAX_ICONS};
});
