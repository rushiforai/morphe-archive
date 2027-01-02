"""Writes World.java from Natural Earth's ne_50m_admin_0_boundary_lines_land and ne_50m_admin_0_countries
(JSON, in the current folder). Usage: borders.py <World.java>"""
import json,base64,sys
b=json.load(open('ne_50m_admin_0_boundary_lines_land.json'))['features']; out=bytearray(); n=0
def vi(v):
    v=(v<<1)^(v>>31) if v>=0 else ((-v)<<1)-1
    while v>127: out.append(v&127|128); v>>=7
    out.append(v)
def uv(v):
    while v>127: out.append(v&127|128); v>>=7
    out.append(v)
lines=[l for f in b for l in ([f['geometry']['coordinates']] if f['geometry']['type']=='LineString' else f['geometry']['coordinates'])]
for l in lines:
    q=[]
    for p in l:
        z=(round(p[0]*100),round(p[1]*100))
        if not q or z!=q[-1]: q.append(z)
    if len(q)<2: continue
    uv(len(q)); a=c=0
    for x,y in q: vi(x-a); vi(y-c); a,c=x,y
    n+=len(q)-1
s=base64.b64encode(bytes(out)).decode(); print(len(out),len(s),n)
cs=[]
for f in json.load(open('ne_50m_admin_0_countries.json'))['features']:
    p=f['properties']; iso=p['ISO_A2_EH']
    if len(iso)!=2 or not iso.isalpha(): print('zonder code',p['NAME'],iso); continue
    cs.append((round(p['MIN_LABEL'],1),-p['POP_EST'],iso,round(p['LABEL_Y'],1),round(p['LABEL_X'],1)))
cs.sort(); cs=[(c[0],)+c[2:] for c in cs]; seen=set(); cs=[c for c in cs if not(c[1] in seen or seen.add(c[1]))]; print(len(cs),cs[:12])
ch=[s[i:i+60000] for i in range(0,len(s),60000)]
sea=[(1.5,'Atlantische Oceaan','Atlantic Ocean',28,-42),(1.5,'Atlantische Oceaan','Atlantic Ocean',-25,-15),(1.5,'Grote Oceaan','Pacific Ocean',15,-150),(1.5,'Grote Oceaan','Pacific Ocean',-30,-125),(1.5,'Grote Oceaan','Pacific Ocean',22,160),(1.5,'Indische Oceaan','Indian Ocean',-22,80),(1.5,'Noordelijke IJszee','Arctic Ocean',84,-160),(1.5,'Zuidelijke Oceaan','Southern Ocean',-61,100),(1.5,'Zuidelijke Oceaan','Southern Ocean',-61,-100),(3.4,'Middellandse Zee','Mediterranean Sea',34.5,18.5),(4.2,'Noordzee','North Sea',56.3,3),(4.2,'Zwarte Zee','Black Sea',43.2,34.5),(3.4,'Caraïbische Zee','Caribbean Sea',15,-75),(3.4,'Golf van Mexico','Gulf of Mexico',25,-90),(3.4,'Arabische Zee','Arabian Sea',14,64),(3.4,'Golf van Bengalen','Bay of Bengal',14,88),(3.4,'Zuid-Chinese Zee','South China Sea',13,114),(4.2,'Rode Zee','Red Sea',20.5,38.3),(4.2,'Kaspische Zee','Caspian Sea',42,50.5),(4.2,'Japanse Zee','Sea of Japan',40,135),(3.4,'Tasmanzee','Tasman Sea',-38,161),(3.4,'Koraalzee','Coral Sea',-17,155),(4.2,'Hudsonbaai','Hudson Bay',60,-85.5)]
j='package app.dutchpharaoh.extension.maps;\n\n/** Borders and label places from Natural Earth (public domain), made by docs/maps/borders.py. */\nfinal class World {\n    /** Per line: number of points, then steps in 1/100 degree (longitude, latitude), as varints in base64. */\n    static final String[] BORDERS = {\n'+',\n'.join('            "'+c+'"' for c in ch)+'\n    };\n\n    /** zoom to appear at, ISO code, latitude, longitude; the most important first */\n    static final String COUNTRIES = ""\n'+'\n'.join('            + "'+';'.join(','.join(map(str,c)) for c in cs[i:i+6])+';"' for i in range(0,len(cs),6))+';\n\n    /** zoom to appear at, Dutch, English, latitude, longitude */\n    static final String SEAS = ""\n'+'\n'.join('            + "'+','.join(map(str,c))+';"' for c in sea)+';\n\n    private World() {}\n}\n'
j=j.replace('ï','\\u00ef'); open(sys.argv[1],'w').write(j)
