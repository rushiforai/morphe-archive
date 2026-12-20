// Self-contained adaptive drawables. No new IDs are allocated in the target APK.
import { mkdirSync, writeFileSync } from 'node:fs'
import { join } from 'node:path'

const out = process.argv[2]
mkdirSync(out, { recursive: true })
const rect = 'M0,0H108V108H0Z'
const star = 'M54,24 C58,43 65,50 84,54 C65,58 58,65 54,84 C50,65 43,58 24,54 C43,50 50,43 54,24Z'
const inner = 'M54,41 Q56,52 67,54 Q56,56 54,67 Q52,56 41,54 Q52,52 54,41Z'
const g = 'M81.3,49 C81.7,51 82,53.1 82,55.5 C82,71.9 70.8,83 54.5,83 A29,29 0,1 1,74.8,33.3 L66.4,41.6 A17.4,17.4 0,1 0,54.5,71.4 C62.6,71.4 68,67.5 69.9,60.1 H54.4 V49Z'
const round = n => Number(n.toFixed(2))
const circle = (x,y,r) => `M${round(x-r)},${y}a${r},${r} 0,1 0 ${2*r},0a${r},${r} 0,1 0 -${2*r},0Z`
const path = (d, color='ffffff', alpha=1) =>
  `<path android:pathData="${d}" android:fillColor="#${color}" android:fillType="evenOdd" android:fillAlpha="${alpha}"/>`
const clip = (d, content) => `<group><clip-path android:pathData="${d}"/>${content}</group>`
const offset = (d,scale,x,y) =>
  `<group android:pivotX="54" android:pivotY="54" android:scaleX="${scale}" android:scaleY="${scale}" android:translateX="${x}" android:translateY="${y}">${d}</group>`
const vector = body => `<vector android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">${body}</vector>`
const mix = (from,to,t) => from.match(/../g).map((v,i) =>
  Math.round(parseInt(v,16)*(1-t)+parseInt(to.slice(i*2,i*2+2),16)*t).toString(16).padStart(2,'0')).join('')

// Overlap adjacent fills so tiny launchers cannot show seams. Inline paths also
// work on split installs even when all density-specific bitmaps live in a split.
function ramp(a,b,start,end,diagonal=false) {
  let result=path(rect,a)
  for(let i=1;i<=64;i++) {
    const x=round(start+(end-start)*i/64)
    result+=path(diagonal ? `M${x},0H216V216H0V${x}Z` : `M${x},0H108V108H${x}Z`,mix(a,b,i/64))
  }
  return result
}
function glow(x,y,color) {
  let result=''
  for(let i=0;i<27;i++) result+=path(circle(x,y,round(35-i)),color,round(1/(28-i)))
  return result
}
function mesh(shape,classic) {
  const [left,right,top,bottom]=classic?['1485ff','ffc407','ff3643','00c977']:['03dafa','ff30ce','6324ff','ff8240']
  return clip(shape,ramp(left,right,classic?47:34,classic?62:74)+glow(54,28,top)+glow(54,80,bottom))
}
const badge = offset(path(circle(71,71,12),'ffffff')+path(circle(71,71,10.6),'121318')+
  path('M65,76V66H68L71,70L74,66H77V76H74V70.6L71,74.2L68,70.6V76Z'),1,-1,-1)
for (const [name, shape] of [['gemini',star],['google',g]]) {
  const split = name==='gemini'
    ? 'M55.7,77 C58,65 65,58 77,55.7 Q66,64 55.7,77Z'
    : 'M62,62L61,62L46,86H54Z'
  const hollow = name==='gemini' ? inner : 'M31.4,46 Q32.6,52.7 36.6,54 Q32.6,55.3 31.4,62 Q30.2,55.3 26.2,54 Q30.2,52.7 31.4,46Z'
  const line = name==='gemini' ? path(shape+split) : clip(shape,path(rect+split))
  const green = name==='gemini' ? path(shape+hollow,'064628') : clip(shape,path(rect+hollow,'064628'))
  const m = offset(path(shape),0.83,-3,-3)
  const designs = {
    a: [path(rect,'090e2c'),mesh(shape,false),path(shape)],
    b: [ramp('087dff','9600ff',43,173,true),line,line],
    c: [path(rect),offset(mesh(shape,true),0.83,-3,-3)+badge,
      m+offset(path(circle(71,71,10.6)+'M65,76V66H68L71,70L74,66H77V76H74V70.6L71,74.2L68,70.6V76Z'),1,-1,-1)],
    e: [path(rect,'caffe0'),green,green]
  }
  for (const [key,[bg,fg,mono]] of Object.entries(designs)) {
    const xml = `<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
<background>${vector(bg)}</background>
<foreground>${vector(fg)}</foreground>
<monochrome>${vector(mono)}</monochrome>
</adaptive-icon>\n`
    writeFileSync(join(out,`${name}_${key}.xml`),xml)
  }
}
