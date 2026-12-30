// Optional exact marker-art preview, rendered using the shipped marker generator.
const fs=require('fs');const {createCanvas}=require('@napi-rs/canvas');const make=require('./map-assets/markers.js');
const renderer=make(()=>createCanvas(1,1));
const c=createCanvas(1200,500);const ctx=c.getContext('2d');ctx.scale(2,2);
ctx.fillStyle='#11191e';ctx.fillRect(0,0,600,250);
ctx.font='700 18px sans-serif';ctx.fillStyle='#f6f7f8';ctx.fillText('Aevryn Timey 0.3.1 — marker preview',22,28);
ctx.font='10px sans-serif';ctx.fillStyle='#a0b0b9';ctx.fillText('Original icons · sample route data and colors · actual size × 2',22,44);
const examples=[
 ['Bus',{markerType:'vehicle',transportType:'bus',label:'120',color:'#087ca7'}],
 ['Trolleybus',{markerType:'vehicle',transportType:'trolleybus',label:'2',color:'#883ba3'}],
 ['Bus stop',{markerType:'stop',color:'#087ca7'}],
 ['Selected stop',{markerType:'stop',selected:true,color:'#087ca7'}],
 ['Stop cluster',{markerType:'stop',cluster:true,label:'5',color:'#087ca7'}]
];
function row(y,bg,line,text){
 ctx.fillStyle=bg;ctx.fillRect(22,y,556,89);
 ctx.strokeStyle=line;ctx.lineWidth=1.5;
 for(let i=0;i<5;i++){ctx.beginPath();ctx.moveTo(22+i*142,y+89);ctx.lineTo(22+i*142+123,y);ctx.stroke()}
 examples.forEach(([label,p],i)=>{
  let x=22+556*(i+.5)/examples.length;
  const pic=renderer.picture(renderer.spec(p));
  ctx.drawImage(pic.canvas,x-pic.width,y+34-pic.height,pic.width*2,pic.height*2);
  ctx.font='600 11px sans-serif';ctx.fillStyle=text;ctx.textAlign='center';ctx.fillText(label,x,y+76);
 });
 ctx.textAlign='left';
}
row(56,'#151c21','#29333b','#d4e0e5');row(151,'#e3e7e8','#c0cbd0','#22333b');
fs.writeFileSync(process.argv[2]||'marker-preview.png',c.toBuffer('image/png'));
