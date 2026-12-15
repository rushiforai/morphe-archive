"""Draws the light in front of the BYD Destroyer 05's headlights (headlights.png): needs Python with Pillow.

Every point of a lamp's front edge shines forward; the light starts a little ahead of the car. Run it after changing
the car's BODY or HEADLIGHTS in Destroyer05.kt. A picture, as Android 10 can't blur a drawing."""
from math import *
import pathlib, random, re
from PIL import Image, ImageDraw

MAIN = pathlib.Path(__file__).parent / "app/src/main"
BODY = re.search(r'val BODY = path\("(.*?)"', (MAIN / "java/app/mapsvoice/cards/Destroyer05.kt").read_text(encoding="utf-8")).group(1)
Y0,H,K=-54,90,4                      # drawing units, pixels per unit (140 x 90 units)
P=[(111,27),(108.5,17),(101,10),(91,5.6)]   # just inside the lamp's front edge
N=32; R=78; S=radians(15); EM=[]
for k in range(N):
    t=k/(N-1); b=((1-t)**3,3*(1-t)**2*t,3*(1-t)*t*t,t**3)
    EM.append((sum(c*p[0] for c,p in zip(b,P)),sum(c*p[1] for c,p in zip(b,P)),radians(9*(1-t)-3)))
# the light starts a little ahead of the car: distance from the body's outline
def flat(d):
    t=re.findall(r"[MCLHVZ]|-?\d*\.?\d+",d); o=[];i=0;cur=(0,0);c=None
    while i<len(t):
        if t[i].isalpha(): c=t[i]; i+=1
        if c=="Z": continue
        if c=="H": cur=(float(t[i]),cur[1]); i+=1; o.append(cur); continue
        if c=="V": cur=(cur[0],float(t[i])); i+=1; o.append(cur); continue
        n=3 if c=="C" else 1; q=[(float(t[i+2*m]),float(t[i+2*m+1])) for m in range(n)]; i+=2*n
        if n==1: cur=q[0]; o.append(cur); continue
        for m in range(1,25):
            u=m/24; a=((1-u)**3,3*(1-u)**2*u,3*(1-u)*u*u,u**3); o.append(tuple(sum(a[z]*([cur]+q)[z][h] for z in range(4)) for h in (0,1)))
        cur=q[2]
    return o
OUT=[p for p in flat(BODY) if p[0]>=68 and p[1]<75]; GAP=4
def away(x,y):
    b=1e9
    for (x1,y1),(x2,y2) in zip(OUT,OUT[1:]):
        dx=x2-x1; dy=y2-y1; l=dx*dx+dy*dy
        u=0 if l==0 else max(0,min(1,((x-x1)*dx+(y-y1)*dy)/l)); b=min(b,hypot(x-x1-u*dx,y-y1-u*dy))
    return b
INB=Image.new("L",(140*K,H*K)); ImageDraw.Draw(INB).polygon([(p[0]*K,(p[1]-Y0)*K) for p in flat(BODY)],fill=255); INB=INB.load()
random.seed(1)
im=Image.new("RGBA",(140*K,H*K)); px=im.load()
for j in range(H*K):
    y=Y0+(j+.5)/K; u=min(1,(y-Y0)/34); edge=u*u*(3-2*u)
    for i in range(70*K):
        x=70+(i+.5)/K; I=0
        for ex,ey,tl in EM:
            dx=x-ex; dy=ey-y; r=hypot(dx,dy)
            if r>=R: continue
            a=atan2(dx,dy)-tl
            if abs(a)>1: continue
            I+=exp(-(a/S)**2)*(1-r/R)**1.5/(r+6)*min(1,r/1.2)
        A=(1-exp(-105*I/N))*edge
        if A<.004: continue
        if INB[70*K+i,j]: continue
        A*=max(0,min(1,(away(x,y)-GAP)/1.6))
        if A<.004: continue
        for q in (70*K+i,70*K-1-i):
            al=int(max(0,min(255,A*225+random.random())))
            px[q,j]=(255,int(196+26*A),int(52+68*A),al)
im.save(MAIN / "res/drawable-nodpi/headlights.png", optimize=True)
