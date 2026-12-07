# Prototype of SpeedHooks.kt: finds the TimeStretcher speed vtable slots in liborbit-jni-spotify.so.
# Usage: python3 find_speed_hooks.py liborbit-jni-spotify.so (needs pyelftools)
import sys, struct
from elftools.elf.elffile import ELFFile
from elftools.elf.relocation import RelocationSection
p=sys.argv[1]; d=open(p,'rb').read(); e=ELFFile(open(p,'rb'))
loads=[(s['p_vaddr'],s['p_offset'],s['p_filesz']) for s in e.iter_segments() if s['p_type']=='PT_LOAD']
def v2o(v):
    for va,of,sz in loads:
        if va<=v<va+sz: return v-va+of
def o2v(o):
    for va,of,sz in loads:
        if of<=o<of+sz: return o-of+va
t=e.get_section_by_name('.text'); tlo,thi=t['sh_addr'],t['sh_addr']+t['sh_size']
rel={}
for s in e.iter_sections():
    if isinstance(s,RelocationSection):
        for r in s.iter_relocations():
            if r['r_info_type']==1027: rel[r['r_offset']]=r['r_addend']
print("relr sections:", [s.name for s in e.iter_sections() if s['sh_type'] in ('SHT_RELR',19, 0x6fffff00)])
def w(v,i=0): return struct.unpack_from('<I',d,v2o(v)+4*i)[0]
def adrp_add_to(fn, target):
    w0=w(fn)
    if (w0&0x9F000000)!=0x90000000: return False
    rd=w0&31; imm=((w0>>5)&0x7FFFF)<<2|((w0>>29)&3)
    if imm&(1<<20): imm-=1<<21
    page=(fn&~0xFFF)+(imm<<12)
    for j in range(1,4):
        w2=w(fn,j)
        if (w2&0xFFC00000)==0x91000000 and ((w2>>5)&31)==rd: return page+((w2>>10)&0xFFF)==target
    return False
def stub(f):
    if (w(f)&0xFFC003FF)!=0xF9400000: return False
    return any(((w(f,j)&0xFFFFFC1F)==0xD61F0000) or ((w(f,j)&0xFC000000)==0x14000000) for j in range(1,4))
def uses_d0(f,n): return any((w(f,j)&0xFFFFFFE0) in (0x1E604000,0x1E624000) for j in range(n))
def movx1(f,n): return any((w(f,j)&0xFFFFFFE0)==0xAA0103E0 for j in range(n))
def is_speed(f): return stub(f) or uses_d0(f,16)
def is_auto(f): return stub(f) or (movx1(f,12) and not uses_d0(f,8))
targets=sorted(set(a for a in rel.values() if tlo<=a<thi))
slots_of={}
for s,a in rel.items(): slots_of.setdefault(a,[]).append(s)
anchors=[]
for name in ["TimeStretcherAdvancedSetupImpl","TimeStretcherChipmunkSetupImpl","TimeStretcherSetupImpl"]:
    i=d.find(b'\0'+name.encode()+b'\0'); sv=o2v(i+1)
    fns=[f for f in targets if adrp_add_to(f,sv)]
    sl=[s for f in fns for s in slots_of.get(f,[])]
    print(name, [hex(f) for f in fns], [hex(s) for s in sl]); anchors.append(sl)
def ok(s,da,ds):
    a=rel.get(s+da); b=rel.get(s+ds)
    return a is not None and b is not None and tlo<=a<thi and tlo<=b<thi and a!=b and is_auto(a) and is_speed(b)
found=[]
for da in range(8,0x400,8):
    for gap in (8,16,24):
        if all(len(sl)==1 and ok(sl[0],da,da+gap) for sl in anchors): found.append((da,gap))
print("valid (auto delta, gap):", [(hex(a),g) for a,g in found])

def strings_in(f, n=120):
    out=[]
    for j in range(n):
        w0=w(f,j)
        if (w0&0x9F000000)!=0x90000000: continue
        rd=w0&31; imm=((w0>>5)&0x7FFFF)<<2|((w0>>29)&3)
        if imm&(1<<20): imm-=1<<21
        pc=f+4*j; page=(pc&~0xFFF)+(imm<<12)
        for k in range(1,4):
            w2=w(f,j+k)
            if (w2&0xFFC00000)==0x91000000 and ((w2>>5)&31)==rd:
                a=page+((w2>>10)&0xFFF); o=v2o(a)
                if o:
                    s=d[o:d.find(b'\0',o)][:70]
                    if s and all(32<=c<127 for c in s): out.append(s.decode())
                break
        if (w(f,j)&0xFFFFFFFF)==0xD65F03C0: break  # ret
    return out
if len(sys.argv)>2:
    for a in sys.argv[2:]:
        f=int(a,16); print(hex(f), strings_in(f))

# ---- final algorithm ----
import bisect
def straddrs(s):
    b=s.encode()+b'\0'; out=[]; i=d.find(b)
    while i>=0: out.append(o2v(i)); i=d.find(b,i+1)
    return set(out)
want={}
for key,s in [("auto","Setting speed automation with %zu changes"),("spd1","setPlaybackSpeed called with speed %f while speed automation is active"),("spd2","speed > 0: ")]:
    for a in straddrs(s): want[a]=key
toff=t['sh_offset']; n=t['sh_size']//4; words=struct.unpack_from('<%dI'%n,d,toff)
refs={}  # fn -> set(keys)
for i in range(n):
    w0=words[i]
    if (w0&0x9F000000)!=0x90000000: continue
    rd=w0&31; imm=((w0>>5)&0x7FFFF)<<2|((w0>>29)&3)
    if imm&(1<<20): imm-=1<<21
    pc=tlo+4*i; page=(pc&~0xFFF)+(imm<<12)
    for k in range(1,4):
        if i+k>=n: break
        w2=words[i+k]
        if (w2&0xFFC00000)==0x91000000 and ((w2>>5)&31)==rd:
            a=page+((w2>>10)&0xFFF)
            if a in want:
                j=bisect.bisect_right(targets,pc)-1
                if j>=0 and pc-targets[j]<0x800: refs.setdefault(targets[j],set()).add(want[a])
            break
autoF=[f for f,k in refs.items() if "auto" in k]; spdF=[f for f,k in refs.items() if {"spd1","spd2"}<=k]
print("auto fns", [hex(x) for x in autoF], "speed fns", [hex(x) for x in spdF])
adv=anchors[0][0]
def near(fn): return [s for s in slots_of.get(fn,[]) if 0<s-adv<0x400]
da=near(autoF[0])[0]-adv; ds=near(spdF[0])[0]-adv
print("deltas auto %#x speed %#x"%(da,ds))
for name,sl in zip(["Adv","Chip","TS"],anchors):
    s=sl[0]; a=rel.get(s+da); b=rel.get(s+ds)
    print(name, "auto slot %#x -> %#x %s"%(s+da,a,is_auto(a)), " speed slot %#x -> %#x %s"%(s+ds,b,is_speed(b)))
